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
import java.text.DecimalFormat;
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
import org.sysnova.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.sysnova.webui.editor.WViewExtraProductEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.model.CBFSendSMS;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.webui.factory.CBFConvertToKg;
import org.sysnova.webui.factory.CBFGCClosing;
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
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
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
 */
public class WCBFGCClosingv2 extends CBFGCClosing
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCBFGCClosingv2.class);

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
	ArrayList OtherproductList = new ArrayList();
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
	private Label dateLabel = new Label("GC Closing Date");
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
	int Meat_Product_ID = 0;
	BigDecimal meatqty = Env.ZERO;

	BigDecimal birdQty = Env.ZERO;

	BigDecimal totalAmnt = Env.ZERO;
	BigDecimal payableAmnt = Env.ZERO;
	BigDecimal finalpayableAmnt = Env.ZERO;
	int C_Charge_ID = 0;
	int C_Activity_ID = 0;
	BigDecimal transitMortalityQty = Env.ZERO;

	BigDecimal subTotal = Env.ZERO;

	// BigDecimal meatSubprice=Env.ZERO;
	BigDecimal FeedAdjQty = Env.ZERO;

	BigDecimal number2 = new BigDecimal(2);

	private ArrayList saveList = new ArrayList();

	BigDecimal bsubTotal = Env.ZERO;
	BigDecimal fsubTotal = Env.ZERO;

	BigDecimal p15 = new BigDecimal(0.15);
	private Groupbox grpSelectProd1 = new Groupbox();

	BigDecimal totalPerKG = Env.ZERO;
	BigDecimal MortalityQty = Env.ZERO;
	BigDecimal shortageQty = Env.ZERO;
	BigDecimal excessQty = Env.ZERO;

	BigDecimal basicCharge = Env.ZERO;
	BigDecimal standardGCCost = Env.ZERO;

	BigDecimal penalty1 = Env.ZERO;
	BigDecimal penalty2 = Env.ZERO;
	BigDecimal penalty3 = Env.ZERO;

	BigDecimal reward1 = Env.ZERO;
	BigDecimal reward2 = Env.ZERO;
	BigDecimal reward3 = Env.ZERO;
	BigDecimal reward4 = Env.ZERO;

	private ArrayList saveList1 = new ArrayList();
	// =====================

	////////////////////////////////////////////////////////////////
	// -------------------- Variable---------06 may 2023----------------------------
	private BigDecimal regressionAmt = Env.ZERO;
	private BigDecimal constant1 = new BigDecimal(16.932);
	private BigDecimal constant2 = new BigDecimal(0.20009);
	private BigDecimal constant3 = new BigDecimal(3.20);
	private BigDecimal StandardWeight = new BigDecimal(2);
	private BigDecimal FCR = Env.ZERO;
	private BigDecimal ActualWeight = Env.ZERO;
	private BigDecimal cFCR = Env.ZERO;
	private BigDecimal Livability = Env.ZERO;
	private BigDecimal growingCharge = Env.ZERO;
	private BigDecimal finalgrowingCharge = Env.ZERO;
	private BigDecimal grossGCAmt = Env.ZERO;
	private BigDecimal minimumGCCharge = new BigDecimal(6);

	// -------------------- GC formula toggle & standard/variance parameters --------------------
	// All loaded from T_GC_structure (via T_GC_structureLine, keyed by the batch's
	// M_Batch.T_CBFFeedSchedule_ID) by loadGCConstants(); the literal defaults above/below are
	// only a fallback if no matching row is found for the GC Closing date.
	/** T_GC_structure.Name of the row these GC constants were loaded from, for display only. */
	private String gcStructureName = "";
	/** 'Y' = existing regression/cFCR formula (constant1-3 + getregressionAmt). 'N' = standard+variance formula below. */
	private String useRegression = "Y";
	private BigDecimal stdFCR = new BigDecimal(1.50);
	private BigDecimal stdMortalityPct = new BigDecimal(5);
	private BigDecimal feedAllocationKg = new BigDecimal(3.00);
	private BigDecimal stdPriceFrom = new BigDecimal(120);
	private BigDecimal stdGCPerKG = new BigDecimal(16.57);
	private BigDecimal fcrVariationStep = new BigDecimal(0.01);
	private BigDecimal fcrVariationAmt = new BigDecimal(0.25);
	private BigDecimal weightVariationStep = new BigDecimal(0.1);
	private BigDecimal weightVariationAmt = new BigDecimal(0.53);
	private BigDecimal mortalityVariationStep = Env.ONE;
	private BigDecimal mortalityVariationAmt = new BigDecimal(0.13);
	private BigDecimal priceVariationStep = new BigDecimal(10);
	private BigDecimal priceVariationAmt = Env.ONE;
	/** 100 - Livability, computed by adddisplay() for the standard+variance formula. */
	private BigDecimal MortalityPct = Env.ZERO;
	private BigDecimal fcrVarianceAmt = Env.ZERO;
	private BigDecimal weightVarianceAmt = Env.ZERO;
	private BigDecimal mortalityVarianceAmt = Env.ZERO;
	private BigDecimal priceVarianceAmt = Env.ZERO;

	private String AntibioticsList = " '50598', '50600' " + " ";
	private BigDecimal AntibioticsCost = Env.ZERO;

	BigDecimal selling_price = Env.ZERO;
	BigDecimal feedConsumedQty = Env.ZERO;
	BigDecimal avgWeight = Env.ZERO;
	BigDecimal convertQty = Env.ZERO;
	// BigDecimal actualWeight = Env.ZERO;

	int Bird_Product_ID = 0;
//	BigDecimal birdmoveqty = Env.ZERO;
	private BigDecimal shortageAmt = Env.ZERO;
	private BigDecimal IFTPaidAmt = Env.ZERO;
	private BigDecimal totalDeductionAmt = Env.ZERO;
	private BigDecimal finalGCAmount = Env.ZERO;
	private BigDecimal shortageFeedQty = Env.ZERO;
	private BigDecimal shortageFeedPrice = Env.ZERO;
	private BigDecimal shortageFeedAmt = Env.ZERO;
	
	int shorageBirdSP_ID = 0;
	int shorageFeedSP_ID = 0;
	////////////////////////////////////////////////////////////////
	
	/*
	 * by ayesha @30jun2024 For adjusting or recovering negative GC, CBF will be used for only sale, AR invoice 
	 */
	int othres_C_Activity_ID = 0;
	//end
	
	private BigDecimal stdPriceTo = new BigDecimal(130);
	//
	private boolean isSetupFound = false; 
	//
	
	public WCBFGCClosingv2() {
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
			// addAdjustmentPanel();

			// ============
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void addAdjustmentPanel() {

		AdjustmentOrderList.clear();

		Caption title1 = new Caption("Adjustment Entry");
		grpIssuePanel.getChildren().clear();
		grpIssuePanel.appendChild(title1);

		grpIssuePanel.appendChild(issueDataListPanel);
		// grpIssuePanel.setStyle("height:88%; width:100%; overflow:auto");
		grpIssuePanel.appendChild(issueProductLayout);
		grpIssuePanel.setStyle("height:15%; width:98%;  position:absolute; top:40%; overflow:auto;");
		issueProductColRow = issueProductRows.newRow();

		productSearchlbl1.setValue("Product");
		issueProductColRow.appendCellChild(productSearchlbl1, 1);
		issueProductColRow.appendCellChild(addproductSearch.getComponent(), 2);

		// availLblValue.setValue("0.00");
		EnterQty.setValue("Adjustment Qty");
		issueProductColRow.appendCellChild(EnterQty, 1);
		productAmt = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		productAmt.addValueChangeListener(this);
		issueProductColRow.appendCellChild(productAmt.getComponent(), 3);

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

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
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

		/////////////////////////////////////////////////////
		// row1 = rows.newRow();
		bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);

		BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		////////////////////////////////////////////

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		orgLabel.setStyle("font-weight:bold;");
		dateLabel.setStyle("font-weight:bold;");
		wareHouseLabel.setStyle("font-weight:bold;");
		locatorLabel.setStyle("font-weight:bold;");

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
		ZKUpdateUtil.setWidth(BatchField, "100%");

		// mainLayout
		// Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private void createSelectionPanel1() {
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
		//
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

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

		/////////////////////////////////////////////////////
		row1 = rows.newRow();
		bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);

		BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		////////////////////////////////////////////

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		orgLabel.setStyle("font-weight:bold;");
		dateLabel.setStyle("font-weight:bold;");
		wareHouseLabel.setStyle("font-weight:bold;");
		locatorLabel.setStyle("font-weight:bold;");

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
		ZKUpdateUtil.setWidth(BatchField, "100%");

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
		orgLabel.setValue("Organization");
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

		/////////////////////////////////////////////////////
		row1 = rows.newRow();
		bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 2);

		BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel, 1);
		row1.appendCellChild(BatchField, 2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		////////////////////////////////////////////

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		orgLabel.setStyle("font-weight:bold;");
		dateLabel.setStyle("font-weight:bold;");
		wareHouseLabel.setStyle("font-weight:bold;");
		locatorLabel.setStyle("font-weight:bold;");

		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(bpartnerSearch.getComponent(), "100%");
		ZKUpdateUtil.setWidth(BatchField, "100%");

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
		saveList.clear();
		m_attributesetInsFromList.clear();
		extraproduct_hm.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		productionOrderIDList.clear();// 21 June 09

		form.appendChild(grpSelectionPanel);
		// grpSelectProd.setStyle("height:74%; width:100%; position:absolute;
		// overflow:auto;background:#F5F5F5");
		grpSelectProd.setStyle("height:74%; width:100%;  position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpSelectProd);
		// form.appendChild(grpIssuePanel);
		// form.appendChild(grpIssuePanel);
		// form.appendChild(grpAdjustmentPanel);

		// this.appendChild(confirmPanel);
		confirmPanel.setStyle("height:15%; width:20%; position:absolute; left:65%; top:93%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption("COST DETAILS:"); // new Caption("Products In Location");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0 && M_Batch_ID > 0) {
				// addProductLines(m_product, m_qty);
				addcbfInfo(m_product, m_qty);
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	private void addcbfInfo(MProduct m_product, BigDecimal m_qty) {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		meatqty = Env.ZERO;
		feedConsumedQty = Env.ZERO;
		convertQty = Env.ZERO;
		birdQty = Env.ZERO;
		shortageFeedQty = Env.ZERO;
		shortageFeedPrice = Env.ZERO;
		shortageFeedAmt = Env.ZERO;
		shortageQty = Env.ZERO;
		shortageAmt= Env.ZERO;
		AntibioticsCost= Env.ZERO;
		selling_price= Env.ZERO;
		transitMortalityQty= Env.ZERO;
		MortalityQty= Env.ZERO;
		avgWeight = Env.ZERO;
		IFTPaidAmt =  Env.ZERO;
		regressionAmt =  Env.ZERO;		
		totalDeductionAmt =  Env.ZERO;
		finalGCAmount =  Env.ZERO;
		ActualWeight = Env.ZERO;
		FCR = Env.ZERO;
		cFCR = Env.ZERO;
		Livability = Env.ZERO;
		growingCharge = Env.ZERO;
		finalgrowingCharge = Env.ZERO;
		grossGCAmt = Env.ZERO;
		gcStructureName = "";
		
		if (M_Batch_ID > 0) {
			//
			isSetupFound = false; 
			//
			X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, get_TrxName());

			meatqty = getMeatQty();
			selling_price = getSellingPrice() ; //getavgSellingPrice();
			selling_price = selling_price.setScale(5, BigDecimal.ROUND_HALF_EVEN);
			transitMortalityQty = getTransitMortalityQty();
			MortalityQty = getMortalityQty();
			//MortalityQty=MortalityQty.subtract(transitMortalityQty); //@28apr2024
			feedConsumedQty = getfeedConsumedQty();
			avgWeight = getavgWeightfrombatch();
			productList = this.getProductList(AD_Org_ID, M_Locator_ID); // also sets Bird_Product_ID

			// Load the GC formula toggle + all standard/variance parameters for this batch, via
			// T_GC_structureLine (M_Batch.T_CBFFeedSchedule_ID -> T_GC_structure), as of the GC
			// Closing Date, so a batch closed today keeps today's values even if they change later.
			loadGCConstants(batch.getT_CBFFeedSchedule_ID(), (Timestamp) dateField.getValue());
			
			if(!isSetupFound) {
				FDialog.error(m_WindowNo, form, "Error", "GC Structure - Setup not found.");
				return;
			}

			shortageQty = getShortageQty();
			IFTPaidAmt = getIFTPaidAmt();

			shortageFeed();
			shortageFeedPrice = batch.getFeedRate();

			if (shortageFeedQty.compareTo(Env.ZERO) == 1) {
				shortageFeedAmt = shortageFeedQty.multiply(shortageFeedPrice).setScale(5, BigDecimal.ROUND_HALF_EVEN);
			}

			if ("Y".equals(useRegression)) {
				regressionAmt = getregressionAmt(selling_price);
			}

			//if (AntibioticsList != null && AntibioticsList.length() > 1) {
				AntibioticsCost = getAntibioticCost(batch.getAD_Org_ID());
			//}

		}

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);

		adddisplay();
		addDiductionPanel();

		productRow = productRows.newRow();

		Label t = new Label("GC Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		finalGCAmount = grossGCAmt.subtract(totalDeductionAmt);
		finalGCAmount = finalGCAmount.setScale(0, BigDecimal.ROUND_HALF_EVEN);
		DecimalFormat df = new DecimalFormat("#,###");
		String net_payable = df.format(finalGCAmount.setScale(0, BigDecimal.ROUND_HALF_EVEN));
		t = new Label(net_payable.toString());
		productRow.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight: bold;color:blue");

		t = new Label("");
		productRow.appendCellChild(t, 12);
	}

	/**
	 * Load the GC formula toggle (regressionequation) and every formula constant/parameter for
	 * this batch from T_GC_structure, resolved via T_GC_structureLine: the batch's
	 * M_Batch.T_CBFFeedSchedule_ID selects the active line, which points at the T_GC_structure
	 * row to use (the one with the latest ValidFrom on/before asOf, the GC Closing Date, in case
	 * more than one line/version is ever active for the same feed schedule). Falls back to the
	 * current field values (see field declarations) if no matching line/structure is found, so
	 * the form still works for a feed schedule that hasn't been mapped yet.
	 *
	 * T_GC_structure has no Weight Variation columns (Sasso's KPI sheet never had one; Broiler's
	 * did), so weightVariationAmt is always reset to 0 here - the weight term simply drops out of
	 * the standard+variance formula for every structure read through this table.
	 */
	private void loadGCConstants(int t_CBFFeedSchedule_ID, Timestamp asOf) {

		if (asOf == null) {
			asOf = new Timestamp(System.currentTimeMillis());
		}

		weightVariationStep = Env.ONE;
		weightVariationAmt = Env.ZERO;

		if (t_CBFFeedSchedule_ID <= 0) {
			log.warning("Batch has no T_CBFFeedSchedule_ID - cannot resolve a GC structure, using built-in fallback values");
			return;
		}

		String sql = "SELECT s.Name, s.regressionequation, s.constraint1, s.constraint2, s.constraint3, "
				+ " s.StandardWeight, s.MinimumGC, s.FCR, s.mortality, s.FeedAllocation, s.AveragePriceFrom, s.StandardGC, "
				+ " s.FCRVariation, s.FCRCommission, s.MortalityVariation, s.MortalityCommission, s.PriceVariation, s.PriceCommission"
				+ ", s.AveragePriceTo "
				+ " FROM T_GC_structureLine l "
				+ " JOIN T_GC_structure s ON s.T_GC_structure_ID = l.T_GC_structure_ID "
				+ " WHERE l.IsActive='Y' AND s.IsActive='Y' AND l.T_CBFFeedSchedule_ID = ? "
				+ " AND (s.ValidFrom IS NULL OR s.ValidFrom <= ?) "
				+ " ORDER BY s.ValidFrom DESC NULLS LAST ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			pstmt.setInt(1, t_CBFFeedSchedule_ID);
			pstmt.setTimestamp(2, asOf);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				
				isSetupFound = true;
				
				gcStructureName = rs.getString(1);
				String reg = rs.getString(2);
				if (reg != null && reg.length() > 0) {
					useRegression = reg;
				}
				constant1 = nz(rs.getBigDecimal(3), constant1);
				constant2 = nz(rs.getBigDecimal(4), constant2);
				constant3 = nz(rs.getBigDecimal(5), constant3);
				StandardWeight = nz(rs.getBigDecimal(6), StandardWeight);
				minimumGCCharge = nz(rs.getBigDecimal(7), minimumGCCharge);
				stdFCR = nz(rs.getBigDecimal(8), stdFCR);
				stdMortalityPct = nz(rs.getBigDecimal(9), stdMortalityPct);
				feedAllocationKg = nz(rs.getBigDecimal(10), feedAllocationKg);
				stdPriceFrom = nz(rs.getBigDecimal(11), stdPriceFrom);
				stdGCPerKG = nz(rs.getBigDecimal(12), stdGCPerKG);
				fcrVariationStep = nz(rs.getBigDecimal(13), fcrVariationStep);
				fcrVariationAmt = nz(rs.getBigDecimal(14), fcrVariationAmt);
				mortalityVariationStep = nz(rs.getBigDecimal(15), mortalityVariationStep);
				mortalityVariationAmt = nz(rs.getBigDecimal(16), mortalityVariationAmt);
				priceVariationStep = nz(rs.getBigDecimal(17), priceVariationStep);
				priceVariationAmt = nz(rs.getBigDecimal(18), priceVariationAmt);
				stdPriceTo  = nz(rs.getBigDecimal(19), stdPriceTo);
			} else {
				log.warning("No active T_GC_structureLine found for T_CBFFeedSchedule_ID=" + t_CBFFeedSchedule_ID
						+ " (ValidFrom <= " + asOf + ") - using built-in fallback values");
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
		}
	}

	/** Returns v, or fallback if v is null - used when reading nullable T_GC_structure columns. */
	private static BigDecimal nz(BigDecimal v, BigDecimal fallback) {
		return v != null ? v : fallback;
	}

	/**
	 * One term of the standard+variance formula: (delta / step) * amt, e.g. FCR/Weight/Mortality/
	 * Price variance. T_GC_structure's *Variation columns are user-editable and can be entered as
	 * 0 (or left blank, defaulting to 0 via the column's NUMERIC type) before someone fills in a
	 * real step - dividing by that would throw ArithmeticException and crash the whole GC Closing
	 * screen, so a zero/null step is treated as "no variance configured yet" (contributes 0)
	 * rather than a fatal error.
	 */
	private static BigDecimal variance(BigDecimal delta, BigDecimal step, BigDecimal amt) {
		if (step == null || step.compareTo(Env.ZERO) == 0) {
			return Env.ZERO;
		}
		return delta.divide(step, 10, BigDecimal.ROUND_HALF_EVEN).multiply(amt).setScale(5, BigDecimal.ROUND_HALF_EVEN);
	}

	private void shortageFeed() {

		shortageFeedQty = Env.ZERO;
		shortageFeedPrice = Env.ZERO;
		shortageFeedAmt = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");

		sql.append(" select coalesce(sum(s.shortageqty),0) " + "		 FROM M_BatchLine s  "
				+ "		 join M_Batch batch on(s.M_Batch_ID = batch.M_Batch_ID) " + "		 AND s.AD_Client_ID = "
				+ AD_Client_ID + "	AND s.M_Batch_ID = " + M_Batch_ID + "		 where s.MoveProductType = 'Feed'"
				+ " ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				shortageFeedQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private void addDiductionPanel() {

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #A2D9CE ");

		Label t = new Label("Antibiotic Cost");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(AntibioticsCost.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Shortage Bird");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Less Shortage Bird Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		if (shortageQty.compareTo(Env.ZERO) == 1) {
			shortageAmt = (shortageQty.multiply(avgWeight).multiply(selling_price)).setScale(5,
					BigDecimal.ROUND_HALF_EVEN);
		}

		t = new Label(shortageAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("IFT");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(IFTPaidAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #A2D9CE ");

		t = new Label("Shortage Feed");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageFeedQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Feed Rate");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageFeedPrice.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Less Shortage Feed Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageFeedAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("");
		productRow.appendCellChild(t, 4);

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #EBF5FB");

		t = new Label("Deduction");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		totalDeductionAmt= (AntibioticsCost.add(shortageAmt).add(shortageFeedAmt)).subtract(IFTPaidAmt);
		
		//IFTPaidAmt.subtract((AntibioticsCost.add(shortageAmt).add(shortageFeedAmt)));
				
		t = new Label(totalDeductionAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight: bold;");

		t = new Label("");
		productRow.appendCellChild(t, 12);

	}

	private BigDecimal getAntibioticCost(int ad_Org_ID) {

		BigDecimal price = Env.ZERO;

		String sql = "select coalesce(sum(movementqty*currentcostprice),0)  " + "	from " + "	( " + "	select   "
				+ "		coalesce (mb.movementqty,0) movementqty "
				+ "		,case when (pca.costingmethod is null or pca.costingmethod = 'S' )  "
				+ "				then ( select sum(currentcostprice + currentcostpricell) "
				+ "					from M_Cost m where m.ad_org_id = " + ad_Org_ID
				+ " and m.m_product_id = mp.m_Product_ID and exists( select costingmethod "
				+ "																			from M_CostElement "
				+ "																			where M_CostElement.M_CostElement_ID = m.M_CostElement_ID "
				+ "																				and ( costingmethod is null or costingmethod != 'I' "
				+ "																				) ) "
				+ "				)* 1.15 "
				+ "			when ( pca.costingmethod is not null and pca.costingmethod != 'S' )  "
				+ "				then ( select sum(currentcostprice)  "
				+ "					from M_Cost m where m.ad_org_id = " + ad_Org_ID
				+ " and m.m_product_id = mp.m_Product_ID and M_CostElement_ID = 1000001 "
				+ "					)* 1.15 " + "			else 0 " + "		end currentcostprice "
				+ "	from m_batchline mb   " + "	join m_product mp on(mp.m_product_id = mb.m_product_id) "
				+ "	join m_product_category mpc on ( mpc.m_product_category_id = mp.m_product_category_id ) "
				+ "	join M_Product_Category_Acct pca on ( mpc.M_Product_Category_ID = pca.M_Product_Category_ID ) "
				+ "	where mb.m_batch_id  = " + M_Batch_ID + "  "
				// + " and mp.value in ( '50598', '50600' ) "
				+ " and mpc.name in ('Antibiotic')  " + ") as main " + "	";

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				price = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (price == null) {
			price = Env.ZERO;
		}
		return price.setScale(5, BigDecimal.ROUND_HALF_EVEN);
	}

	private BigDecimal getfeedConsumedQty() {

		BigDecimal qty = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(" select coalesce(sum(movementqty),0)- coalesce (sum(shortageqty),0) "
				+ "from m_batchline mb  "
				+ "join m_batch mb2  on (mb2.m_batch_id = mb.m_batch_id) "
				+ "where mb2.m_batch_id ="+M_Batch_ID+"  "
				+ "and moveproducttype in('Feed','IFT')"
				+ ""
				+ ""
				+ ""
		/*
		 * + "select coalesce (sum(movementqty),0) - coalesce (sum(qtyonhand),0) " +
		 * "	from " + "		m_batchline mb  " + "	where  " +
		 * "		m_batch_id = " + M_Batch_ID + "  " +
		 * "		and moveproducttype in ('Feed', 'ADJ','IFT')"
		 */
				
				);

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qty == null) {
			qty = Env.ZERO;
		}
		return qty.setScale(5, BigDecimal.ROUND_HALF_EVEN);

	}

	private void adddisplay() {

		productRow = productRows.newRow();

		Label t = new Label("GC Structure");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px");

		String structureLabel = (gcStructureName == null || gcStructureName.length() == 0) ? "(not found)" : gcStructureName;
		t = new Label(structureLabel + (("Y".equals(useRegression)) ? " (Regression)" : " (Standard+Variance)"));
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("");
		productRow.appendCellChild(t, 12);

		productRow = productRows.newRow();

		t = new Label("Bird");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px");

		MProduct prod = new MProduct(Env.getCtx(), Bird_Product_ID, get_TrxName());
		t = new Label(prod.getValue());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Movement Qty");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		birdQty = birdQty.setScale(5, BigDecimal.ROUND_HALF_EVEN);
		t = new Label(birdQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Transit Mortality");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px");

		t = new Label(transitMortalityQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Mortality");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px");

		t = new Label(MortalityQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();

		prod = new MProduct(Env.getCtx(), Meat_Product_ID, get_TrxName());
		t = new Label("Meat Product");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(prod.getValue());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Total MeatQty");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(meatqty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Convert Qty");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(convertQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Avg. Sales Price");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(selling_price.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();

		t = new Label("Total Feed Conusmption");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(feedConsumedQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Average Weight");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(avgWeight.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Actual Weight");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		if (convertQty.compareTo(Env.ZERO) > 0)
			ActualWeight = (meatqty.divide(convertQty, 10, BigDecimal.ROUND_HALF_EVEN)).setScale(5,
					BigDecimal.ROUND_HALF_EVEN);

		t = new Label(ActualWeight.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		// Livability = ((birdMove - totalMortality)/birdMove)*100

		t = new Label("Livability");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		if (birdQty.compareTo(Env.ZERO) == 1) {
			Livability = (((birdQty.subtract((transitMortalityQty.add(MortalityQty)))).divide(birdQty, 10,
					BigDecimal.ROUND_HALF_EVEN)).multiply(Env.ONEHUNDRED)).setScale(5, BigDecimal.ROUND_HALF_EVEN);
		}

		t = new Label(Livability.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();

		t = new Label("Standard Weight");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(StandardWeight.setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		if (meatqty.compareTo(Env.ZERO) > 0)
			FCR = (feedConsumedQty.divide(meatqty, 10, BigDecimal.ROUND_HALF_EVEN)).setScale(5,
					BigDecimal.ROUND_HALF_EVEN);

		t = new Label("FCR");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(FCR.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("cFCR");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		// cFCR = (Standar weight - Actual weight) / 3.20 + FCR (Note: Standard weight
		// is 2 Kg)
		// Constant3 comes from T_GC_structure.constraint3 and is 0 for any structure that doesn't
		// use the regression formula (e.g. Sasso) - cFCR is still shown here for every batch as a
		// diagnostic, so treat that term as 0 rather than divide by zero when constant3 isn't set.
		constant3 = constant3.setScale(2, BigDecimal.ROUND_HALF_EVEN);
		cFCR = variance(StandardWeight.subtract(ActualWeight), constant3, Env.ONE).add(FCR)
				.setScale(5, BigDecimal.ROUND_HALF_EVEN);

		t = new Label(cFCR.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		if ("Y".equals(useRegression)) {

			t = new Label("Regression");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

			regressionAmt = regressionAmt.setScale(3, BigDecimal.ROUND_HALF_EVEN);
			t = new Label(regressionAmt.toString());
			productRow.appendCellChild(t.rightAlign(), 2);

			productRow = productRows.newRow();

			// Growing Charge tk./Kg = Regression – (Constant1 * cFCR) + Constant2 * (Livability /
			// FCR)

			t = new Label("Growing Charge tk./Kg");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

			BigDecimal LivabilityRatio = Env.ZERO;
			if (FCR.compareTo(Env.ZERO) == 1) {
				LivabilityRatio = (Livability.divide(FCR, 10, BigDecimal.ROUND_HALF_EVEN)).setScale(5,
						BigDecimal.ROUND_HALF_EVEN);
			}

			growingCharge = ((regressionAmt.subtract(constant1.multiply(cFCR))).add(constant2.multiply(LivabilityRatio)))
					.setScale(5, BigDecimal.ROUND_HALF_EVEN);

			t = new Label(growingCharge.toString());
			productRow.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight: bold");

		} else {

			// Standard + variance formula (see loadGCConstants()/T_GC_structure):
			// GrowingCharge = StdGCPerKG + FCR variance + Weight variance + Mortality variance + Price variance
			// Lower-than-standard FCR/Mortality, a heavier bird, and a higher price all favour the farmer.

			productRow = productRows.newRow();

			MortalityPct = Env.ONEHUNDRED.subtract(Livability);

			t = new Label("Std. GC tk./Kg");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
			t = new Label(stdGCPerKG.toString());
			productRow.appendCellChild(t.rightAlign(), 2);

			fcrVarianceAmt = variance(stdFCR.subtract(FCR), fcrVariationStep, fcrVariationAmt);
			t = new Label("FCR Variance");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
			t = new Label(fcrVarianceAmt.toString());
			productRow.appendCellChild(t.rightAlign(), 2);

			weightVarianceAmt = variance(ActualWeight.subtract(StandardWeight), weightVariationStep, weightVariationAmt);
			t = new Label("Weight Variance");
			//productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
			t = new Label(weightVarianceAmt.toString());
			//productRow.appendCellChild(t.rightAlign(), 2);

			//productRow = productRows.newRow();
			//@23sept02026//
			BigDecimal consideredMortalityPct =
			        getConsideredMortalityPct(
			                MortalityPct,
			                stdMortalityPct
			        );

			mortalityVarianceAmt = variance(
			        stdMortalityPct.subtract(consideredMortalityPct),
			        mortalityVariationStep,
			        mortalityVariationAmt
			);

			//mortalityVarianceAmt = variance(stdMortalityPct.subtract(MortalityPct), mortalityVariationStep, mortalityVariationAmt);
			t = new Label("Mortality Variance");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
			t = new Label(mortalityVarianceAmt.toString());
			productRow.appendCellChild(t.rightAlign(), 2);

			priceVarianceAmt = calculatePriceVariance(
			        selling_price,
			        stdPriceFrom,
			        stdPriceTo,
			        priceVariationStep,
			        priceVariationAmt
			);
					//variance(selling_price.subtract(stdPriceFrom), priceVariationStep, priceVariationAmt);
			t = new Label("Price Variance");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
			t = new Label(priceVarianceAmt.toString());
			productRow.appendCellChild(t.rightAlign(), 2);

			growingCharge = stdGCPerKG.add(fcrVarianceAmt).add(weightVarianceAmt).add(mortalityVarianceAmt)
					.add(priceVarianceAmt).setScale(5, BigDecimal.ROUND_HALF_EVEN);

			productRow = productRows.newRow();

			t = new Label("Growing Charge tk./Kg");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
			t = new Label(growingCharge.toString());
			productRow.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight: bold");
		}

		if (growingCharge != null
				// && growingCharge.compareTo(Env.ZERO) == 1
				&& growingCharge.compareTo(minimumGCCharge) < 0) {
			finalgrowingCharge = minimumGCCharge;

			t = new Label("Final Growing Charge tk./Kg");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

			t = new Label(finalgrowingCharge.toString());
			productRow.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight: bold");

			t = new Label("");
			productRow.appendCellChild(t, 8);

		} else {
			finalgrowingCharge = growingCharge;

			t = new Label("");
			productRow.appendCellChild(t, 12);

		}

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #EBF5FB");

		t = new Label("Gross GC Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		grossGCAmt = finalgrowingCharge.multiply(meatqty);
		t = new Label(grossGCAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight: bold");

		t = new Label("");
		productRow.appendCellChild(t, 12);

	}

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
		meatqty = Env.ZERO;
		productList.clear();
		OtherproductList.clear();
		totalAmnt = Env.ZERO;
		birdQty = Env.ZERO;
		subTotal = Env.ZERO;
		totalPerKG = Env.ZERO;
		saveList.clear();
		saveList1.clear();

		if (M_Batch_ID > 0) {

			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
					Env.getAD_Client_ID(Env.getCtx()));
			MAcctSchema as = acctschemas[0];

			productList = this.getProductList(AD_Org_ID, M_Locator_ID);
			transitMortalityQty = getTransitMortalityQty();
			MortalityQty = getMortalityQty();
			excessQty = getExcessQty();
			shortageQty = getShortageQty();
			// end
			meatqty = getMeatQty();
			// =========feed, medicine,chemical,vaccine
			OtherproductList = this.getotherProductList(AD_Org_ID, M_Locator_ID);

			BigDecimal IFTPaidAmt = getIFTPaidAmt();

			/*
			 * if( meatqty.compareTo(Env.ZERO)>0) {
			 * 
			 * Vector<Object> line = new Vector<Object>(); BigDecimal fcr = new
			 * BigDecimal(1.75);
			 * 
			 * line.add(meatqty.multiply(fcr) ); line.add("Feed"); line.add(0);
			 * 
			 * productList.add(line); }
			 */
			basicCharge = Env.ZERO;
			standardGCCost = Env.ZERO;
			penalty1 = Env.ZERO;
			penalty2 = Env.ZERO;
			penalty3 = Env.ZERO;

			reward1 = Env.ZERO;
			reward2 = Env.ZERO;
			reward3 = Env.ZERO;
			reward4 = Env.ZERO;

			getbatchDataStd();

			if (basicCharge.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Basic GC Charge  not found ");
				return;
			}
			if (standardGCCost.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Basic GC Cost  not found ");
				return;
			}
			if (penalty1.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Penalty Amt1  not found ");
				return;
			}
			if (penalty2.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Penalty Amt2  not found ");
				return;
			}
			if (penalty3.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Penalty Amt3  not found ");
				return;
			}

			if (reward1.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt1  not found ");
				return;
			}
			if (reward2.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt2  not found ");
				return;
			}
			if (reward3.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt3  not found ");
				return;
			}
			if (reward4.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt4  not found ");
				return;
			}

			if (productList != null && productList.size() > 0 && meatqty.compareTo(Env.ZERO) == 1) {
				productColRow = productRows.newRow();
				productColRow.setStyle("text-align: center;");
				Label t = new Label("Product");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Particulars");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Quantity");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Unit Price");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				// t=new Label("Sub Total");
				// t.setStyle("font-weight: bold;color:#666699");
				// productColRow.appendCellChild(t,2);
				t = new Label("Total");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Per KG");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);

				grpSelectProd.appendChild(productListPanel);
				productListPanel.setStyle("height:98%; width:100%; overflow:auto");
				productListPanel.appendChild(productLayout);

				// ===meat entry
				productRow = productRows.newRow();
				MProduct prod = new MProduct(Env.getCtx(), Meat_Product_ID, get_TrxName());
				Label label = new Label(prod.getValue());
				productRow.appendCellChild(label, 2);
				label = new Label("Total MeatQty");
				productRow.appendCellChild(label, 2);
				label.setStyle("font-weight:bold");
				label = new Label(meatqty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				label = new Label("0");// birdQty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				BigDecimal up = Env.ZERO;// meatqty.divide(birdQty,2,BigDecimal.ROUND_HALF_EVEN);
				label = new Label(up.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				// meatSubprice = meatqty;
				label = new Label(meatqty.toString());
				// productRow.appendCellChild(label.rightAlign(),2);
				label = new Label(meatqty.toString());
				// productRow.appendCellChild(label.rightAlign(),2);

				// ===entry for batchLine (Meatqty)
				Vector<Object> line = new Vector<Object>();
				line.add("Total MeatQty");
				line.add(meatqty);
				line.add("0");// birdQty);
				line.add("0");// up);
				// line.add(meatqty);
				line.add("GC");
				line.add("0");
				line.add(Meat_Product_ID);
				saveList.add(line);
				// end entry

				// ===entry for batchLine (Meatqty)

				productRow = productRows.newRow();
				label = new Label("");
				productRow.appendCellChild(label, 2);
				label = new Label("Transit Mortality");
				productRow.appendCellChild(label, 2);
				label.setStyle("font-weight:bold");
				label = new Label(transitMortalityQty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				label = new Label("0");// birdQty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				up = Env.ZERO;// meatqty.divide(birdQty,2,BigDecimal.ROUND_HALF_EVEN);
				label = new Label(up.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				line = new Vector<Object>();
				line.add("Transit Mortality");
				line.add(transitMortalityQty);// birdQty);
				line.add("0");// up);
				line.add("0");
				line.add("GC");
				line.add("0");
				line.add("0");
				saveList.add(line);

				// ===entry for batchLine (Meatqty)
				line = new Vector<Object>();
				line.add("Mortality");
				line.add(MortalityQty);
				line.add("0");// birdQty);
				line.add("0");// up);
				// line.add(MortalityQty);
				line.add("GC");
				line.add("0");
				line.add("0");
				saveList.add(line);
				// end entry

				productRow = productRows.newRow();

				label = new Label(" ");
				productRow.appendCellChild(label, 12);

				// end

				for (int i = 0; i < productList.size(); i++) {
					Vector productLine = (Vector) productList.get(i);
					productLine.set(1, birdQty);
					productList.set(i, productLine);
					addProductLine(productLine, as);
				}

				for (int j = 0; j < OtherproductList.size(); j++) {

					Vector productLine = (Vector) OtherproductList.get(j);
					addProductLine(productLine, as);

				}

				productRow = productRows.newRow();

				// ===========Admin cost

				label = new Label("");
				productRow.appendCellChild(label, 2);
				label = new Label("Admin Cost");
				productRow.appendCellChild(label, 2);
				label = new Label(birdQty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				BigDecimal unitPrice = new BigDecimal(3.5);

				label = new Label(unitPrice.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				subTotal = Env.ZERO;
				subTotal = unitPrice.multiply(birdQty);
				subTotal = subTotal.setScale(2, BigDecimal.ROUND_HALF_EVEN);
				DecimalFormat df = new DecimalFormat("#,###");
				String net_payable = df.format(subTotal.setScale(0, BigDecimal.ROUND_HALF_EVEN));
				label = new Label(net_payable);// subTotal.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				totalAmnt = totalAmnt.add(subTotal);
				// totalAmnt = totalAmnt.setScale(2,BigDecimal.ROUND_HALF_EVEN);
				// label = new Label(totalAmnt.toString());
				// productRow.appendCellChild(label.rightAlign(),2);

				// BigDecimal perKg =
				// totalAmnt.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN);
				BigDecimal perKg = subTotal.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
				label = new Label(perKg.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				// ===entry for batchLine (Meatqty)
				line = new Vector<Object>();
				line.add("Admin Cost");
				line.add(birdQty);// birdQty);
				line.add(unitPrice);// up);
				line.add(subTotal);
				line.add("GC");
				line.add(perKg);
				line.add("0");
				saveList.add(line);
				// ===============end Admin Cost===================

				productRow = productRows.newRow();
				label = new Label(" ");
				// productRow.appendCellChild(label,10);

				// ===================total ammount=======
				productRow = productRows.newRow();
				// productRow.setStyle("");
				productRow.setStyle("background-color:  #eaecee;text-align: center; ");
				label = new Label("Total Production Cost ");
				productRow.appendCellChild(label, 8);
				label.setStyle("font-weight:bold; left:50%");

				net_payable = df.format(totalAmnt.setScale(0, BigDecimal.ROUND_HALF_EVEN));

				label = new Label(net_payable);// totalAmnt.toString());
				label.setStyle("font-weight:bold;");
				productRow.appendCellChild(label.rightAlign(), 2);

				// perKg = totalAmnt.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN);
				perKg = totalAmnt.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
				label = new Label(perKg.toString());
				label.setStyle("font-weight:bold;");
				productRow.appendCellChild(label.rightAlign(), 2);

				BigDecimal ProductionCostPerKG = perKg;
				// ===entry for batchLine (Meatqty)
				line = new Vector<Object>();
				line.add("Total Production Cost");
				line.add("0");// birdQty);
				line.add("0");// up);
				line.add(totalAmnt);
				line.add("GC");
				line.add(perKg);
				line.add("0");
				saveList.add(line);

				// ==============GROWING CHARGES:=======================

				productRow = productRows.newRow();
				label = new Label(" ");
				productRow.appendCellChild(label, 12);

				productRow = productRows.newRow();
				label = new Label("GROWING CHARGES ");
				label.setStyle("font-weight:bold");
				productRow.appendCellChild(label, 12);

				// ==================================

				productRow = productRows.newRow();
				label = new Label(" ");
				productRow.appendCellChild(label, 2);
				label = new Label("Growing Charge-Standard");
				label.setStyle("font-weight:bold");
				productRow.appendCellChild(label, 2);
				label = new Label(meatqty + "");
				productRow.appendCellChild(label.rightAlign(), 2);
				// BigDecimal basicCharge = new BigDecimal(10);
				label = new Label(basicCharge + "");
				productRow.appendCellChild(label.rightAlign(), 2);

				// BigDecimal taka = meatSubprice.multiply(basicCharge);
				BigDecimal taka = meatqty.multiply(basicCharge);
				net_payable = df.format(taka.setScale(0, BigDecimal.ROUND_HALF_EVEN));
				label = new Label(net_payable);// taka.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				// perKg = taka.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN);
				perKg = taka.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
				label = new Label(perKg.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				// ===entry for batchLine (Meatqty)
				line = new Vector<Object>();
				line.add("Growing Charge-Standard");
				line.add(meatqty);// birdQty);
				line.add(basicCharge);// up);
				line.add(taka);
				line.add("GC");
				line.add(perKg);
				line.add("0");
				saveList.add(line);

				BigDecimal expectedCost = taka;
				// =======================================

				// BigDecimal standardGCCost =new BigDecimal(90); //change @10apr2021
				// BigDecimal standardGCCost =new BigDecimal(90.42);

				// =============incentive/penalties calculation

				// CalculateIncentiveOrPenalties();

				// ==========================
				String desc = "";
				BigDecimal diff = ProductionCostPerKG.subtract(standardGCCost);

				int count = diff.intValue();
				count = Math.abs(count);
				// BigDecimal percent30 = new BigDecimal(0.3);
				// BigDecimal percent35 = new BigDecimal(0.35);
				// BigDecimal percent40 = new BigDecimal(0.4);
				// BigDecimal percent45 = new BigDecimal(0.45);

				BigDecimal IPAmt = Env.ZERO;
				finalpayableAmnt = Env.ZERO;

				// BigDecimal number1 = Env.ZERO;
				BigDecimal basicChargeIncentivePenalties = Env.ZERO;
				BigDecimal calculatepercentCharge = Env.ZERO;

				BigDecimal number2 = new BigDecimal(2);
				BigDecimal number3 = new BigDecimal(3);

				// ===penalty
				if (diff.compareTo(Env.ZERO) == 1) {

					label = new Label("Growing Charge-Penalty");

					BigDecimal remainingCharge = diff;
					calculatepercentCharge = Env.ZERO;
					IPAmt = Env.ZERO;
					finalpayableAmnt = Env.ZERO;
					boolean calculationdone = false;

					// penalties1
					if (remainingCharge.compareTo(Env.ONE) == 1) {

						calculatepercentCharge = calculatepercentCharge.add((Env.ONE.multiply(penalty1)));
						remainingCharge = remainingCharge.subtract(Env.ONE);
					} else {
						calculatepercentCharge = calculatepercentCharge.add((remainingCharge.multiply(penalty1)));
						BigDecimal newcalculatepercentCharge = basicCharge.subtract(calculatepercentCharge);
						finalpayableAmnt = newcalculatepercentCharge.multiply(meatqty);
						IPAmt = expectedCost.subtract(finalpayableAmnt);
						calculationdone = true;
					}

					// penalties2
					if (!calculationdone) {
						if (remainingCharge.compareTo(Env.ONE) == 1) {

							calculatepercentCharge = calculatepercentCharge.add((Env.ONE.multiply(penalty2)));
							remainingCharge = remainingCharge.subtract(Env.ONE);
						} else {
							calculatepercentCharge = calculatepercentCharge.add((remainingCharge.multiply(penalty2)));
							BigDecimal newcalculatepercentCharge = basicCharge.subtract(calculatepercentCharge);
							finalpayableAmnt = newcalculatepercentCharge.multiply(meatqty);
							IPAmt = expectedCost.subtract(finalpayableAmnt);
							calculationdone = true;
						}
					}

					// penalties3
					if (!calculationdone) {
						if (remainingCharge.compareTo(Env.ZERO) == 1) {

							calculatepercentCharge = calculatepercentCharge.add((remainingCharge.multiply(penalty3)));
							BigDecimal newcalculatepercentCharge = basicCharge.subtract(calculatepercentCharge);
							finalpayableAmnt = newcalculatepercentCharge.multiply(meatqty);
							IPAmt = expectedCost.subtract(finalpayableAmnt);

						} /*
							 * else { BigDecimal newcalculatepercentCharge=
							 * basicCharge.subtract(calculatepercentCharge); finalpayableAmnt =
							 * newcalculatepercentCharge.multiply(meatqty); IPAmt
							 * =expectedCost.subtract(finalpayableAmnt); }
							 */
					}
					desc = "Growing Charge-Penalty";

				}
				// ======incentive
				else if (diff.compareTo(Env.ZERO) < 0) {
					diff = diff.abs();
					label = new Label("Growing Charge-Incentive");

					BigDecimal remainingCharge = diff;
					calculatepercentCharge = Env.ZERO;
					IPAmt = Env.ZERO;
					finalpayableAmnt = Env.ZERO;

					boolean calculationdone = false;

					// reward1
					if (remainingCharge.compareTo(Env.ONE) == 1) {
						calculatepercentCharge = calculatepercentCharge.add((Env.ONE.multiply(reward1)));
						remainingCharge = remainingCharge.subtract(Env.ONE);
					} else {
						calculatepercentCharge = calculatepercentCharge.add((remainingCharge.multiply(reward1)));
						// remainingCharge=Env.ZERO;

						BigDecimal newcalculatepercentCharge = basicCharge.add(calculatepercentCharge);
						finalpayableAmnt = newcalculatepercentCharge.multiply(meatqty);
						IPAmt = finalpayableAmnt.subtract(expectedCost);
						calculationdone = true;
					}

					// reward2
					if (!calculationdone) {
						if (remainingCharge.compareTo(Env.ONE) == 1) {
							calculatepercentCharge = calculatepercentCharge.add((Env.ONE.multiply(reward2)));
							remainingCharge = remainingCharge.subtract(Env.ONE);
						} else {
							calculatepercentCharge = calculatepercentCharge.add((remainingCharge.multiply(reward2)));
							BigDecimal newcalculatepercentCharge = basicCharge.add(calculatepercentCharge);
							finalpayableAmnt = newcalculatepercentCharge.multiply(meatqty);
							IPAmt = finalpayableAmnt.subtract(expectedCost);
							calculationdone = true;
						}
					}

					// reward3
					if (!calculationdone) {
						if (remainingCharge.compareTo(Env.ONE) == 1) {
							calculatepercentCharge = calculatepercentCharge.add((Env.ONE.multiply(reward3)));
							remainingCharge = remainingCharge.subtract(Env.ONE);
						} else {
							calculatepercentCharge = calculatepercentCharge.add((remainingCharge.multiply(reward3)));
							BigDecimal newcalculatepercentCharge = basicCharge.add(calculatepercentCharge);
							finalpayableAmnt = newcalculatepercentCharge.multiply(meatqty);
							IPAmt = finalpayableAmnt.subtract(expectedCost);
							calculationdone = true;
						}

					}

					// reward4
					if (!calculationdone) {
						if (remainingCharge.compareTo(Env.ZERO) == 1) {
							calculatepercentCharge = calculatepercentCharge.add((remainingCharge.multiply(reward4)));
							BigDecimal newcalculatepercentCharge = basicCharge.add(calculatepercentCharge);
							finalpayableAmnt = newcalculatepercentCharge.multiply(meatqty);
							IPAmt = finalpayableAmnt.subtract(expectedCost);
						} /*
							 * else {
							 * 
							 * BigDecimal newcalculatepercentCharge=
							 * basicCharge.add(calculatepercentCharge); finalpayableAmnt =
							 * newcalculatepercentCharge.multiply(meatqty); IPAmt
							 * =finalpayableAmnt.subtract(expectedCost); }
							 */
					}
					desc = "Growing Charge-Incentive";

				} else {
					label = new Label("Growing Charge-Payable");
					IPAmt = Env.ZERO;
					finalpayableAmnt = expectedCost;

					desc = "Growing Charge-Payable";
				}

				finalpayableAmnt = finalpayableAmnt.setScale(2, BigDecimal.ROUND_HALF_EVEN);

				// =====Minimum 6/- penaties
				boolean isminpenalties = false;
				BigDecimal number6 = new BigDecimal(6);
				BigDecimal perkg = finalpayableAmnt.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
				if (desc.equals("Growing Charge-Penalty")) {

					if (perkg.compareTo(number6) < 0) {

						IPAmt = number6;
						finalpayableAmnt = number6.multiply(meatqty);
						perkg = finalpayableAmnt.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
						desc = "Growing Charge-Payable";
						isminpenalties = true;
					}
				}

				// ===============================================
				productRow = productRows.newRow();
				Label label2 = new Label("");
				productRow.appendCellChild(label2, 2);
				// label = new Label("Actual Payable Cost");
				productRow.appendCellChild(label, 2);
				label.setStyle("font-weight:bold");
				label2 = new Label("");
				if (isminpenalties) {
					label2 = new Label(meatqty + "");
				}
				productRow.appendCellChild(label2.rightAlign(), 2);

				// label = new Label("");
				// productRow.appendCellChild(label.rightAlign(),2);

				net_payable = df.format(IPAmt.setScale(0, BigDecimal.ROUND_HALF_EVEN));
				label2 = new Label(net_payable);// IPAmt.setScale(2,BigDecimal.ROUND_HALF_EVEN).toString());
				productRow.appendCellChild(label2.rightAlign(), 2);
				net_payable = df.format(finalpayableAmnt.setScale(0, BigDecimal.ROUND_HALF_EVEN));

				label = new Label(net_payable);// finalpayableAmnt.toString());
				// label = new Label("");
				productRow.appendCellChild(label.rightAlign(), 2);

				label = new Label(perkg.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				// =============incentive/penalties
				line = new Vector<Object>();
				line.add(desc);
				if (isminpenalties) {
					line.add(meatqty);// birdQty);
				} else {
					line.add("0");// birdQty);
				}
				line.add(IPAmt);// up);
				line.add(finalpayableAmnt);
				line.add("GC");
				line.add(perkg);
				line.add("0");
				saveList.add(line);

				// ===============shoratge qty ===================

				if (shortageQty.compareTo(Env.ZERO) == 1) {

					// BigDecimal currentcost = getcurrentcost(Meat_Product_ID);
					// BigDecimal selling_price = getMaxSellingPrice();
					BigDecimal selling_price =getSellingPrice();// getavgSellingPrice();
					BigDecimal rate = ProductionCostPerKG.max(selling_price);// currentcost.max(selling_price);
					rate = rate.setScale(2, BigDecimal.ROUND_HALF_EVEN);
					BigDecimal avgWeight = getavgWeightfrombatch();

					BigDecimal KG = avgWeight.multiply(shortageQty);

					IPAmt = KG.multiply(rate);
					finalpayableAmnt = finalpayableAmnt.subtract(IPAmt);
					finalpayableAmnt = finalpayableAmnt.setScale(2, BigDecimal.ROUND_HALF_EVEN);

					productRow = productRows.newRow();
					label2 = new Label("");
					productRow.appendCellChild(label2, 2);
					label = new Label("Less Shortage Bird(Shorage qty: " + shortageQty + ")");
					productRow.appendCellChild(label, 2);
					label.setStyle("font-weight:bold");
					label2 = new Label(KG.setScale(2, BigDecimal.ROUND_HALF_EVEN) + "");// shortageQty+"");
					productRow.appendCellChild(label2.rightAlign(), 2);

					label = new Label(rate + "");
					productRow.appendCellChild(label.rightAlign(), 2);
					net_payable = df.format(IPAmt.setScale(0, BigDecimal.ROUND_HALF_EVEN));
					label2 = new Label(net_payable);// IPAmt.setScale(2,BigDecimal.ROUND_HALF_EVEN).toString());
					productRow.appendCellChild(label2.rightAlign(), 2);
					// label = new Label(finalpayableAmnt.toString());
					// productRow.appendCellChild(label.rightAlign(),2);
					// perkg = finalpayableAmnt.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
					// label = new Label(perkg.toString());
					// productRow.appendCellChild(label.rightAlign(),2);

					// =============
					line = new Vector<Object>();
					line.add("Less Shortage Bird");
					line.add(KG);// birdQty);
					line.add(rate);// up);
					line.add(IPAmt);
					line.add("GC");
					line.add("0");
					line.add("0");
					line.add(shortageQty);
					saveList.add(line);

				}

				/*
				 * if(isminpenalties) { perkg = finalpayableAmnt.divide(meatqty, 2,
				 * BigDecimal.ROUND_HALF_EVEN);
				 * 
				 * //BigDecimal number6 = new BigDecimal(6); if( perkg.compareTo(number6) < 0) {
				 * 
				 * IPAmt =number6; finalpayableAmnt = number6.multiply(meatqty); perkg =
				 * finalpayableAmnt.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN); //desc=
				 * "Growing Charge-Payable"; //isminpenalties=true; } }
				 */

				// ==================IFTPaidAmt
				if (IFTPaidAmt.compareTo(Env.ZERO) == 1) {
					productRow = productRows.newRow();
					label2 = new Label("");
					productRow.appendCellChild(label2, 2);
					label = new Label("IFT paid amount ");
					productRow.appendCellChild(label, 2);

					label.setStyle("font-weight:bold");
					label2 = new Label("");
					productRow.appendCellChild(label2, 2);

					net_payable = df.format(IFTPaidAmt.setScale(0, BigDecimal.ROUND_HALF_EVEN));
					label2 = new Label(net_payable);
					productRow.appendCellChild(label2.rightAlign(), 2);

					finalpayableAmnt = finalpayableAmnt.add(IFTPaidAmt);
					// finalpayableAmnt = finalpayableAmnt.subtract(IFTPaidAmt);
					net_payable = df.format(finalpayableAmnt.setScale(0, BigDecimal.ROUND_HALF_EVEN));

					label = new Label(net_payable);
					productRow.appendCellChild(label.rightAlign(), 2);

					perkg = finalpayableAmnt.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
					label = new Label(perkg.toString());
					productRow.appendCellChild(label.rightAlign(), 2);

					// =============
					line = new Vector<Object>();
					line.add("IFT PaidAmt");
					line.add("0");// birdQty);
					line.add(IFTPaidAmt);// up);
					line.add(finalpayableAmnt);
					line.add("GC");
					line.add(perkg);
					line.add("0");
					saveList.add(line);

				}

				// ==========net Amount payable=======================
				productRow = productRows.newRow();
				label2 = new Label("");
				productRow.appendCellChild(label2, 2);
				label = new Label("Net Amount Payable");
				productRow.appendCellChild(label, 2);
				label.setStyle("font-weight:bold");
				label2 = new Label("");
				productRow.appendCellChild(label2.rightAlign(), 2);
				label2 = new Label("");
				productRow.appendCellChild(label2.rightAlign(), 2);
				net_payable = df.format(finalpayableAmnt.setScale(0, BigDecimal.ROUND_HALF_EVEN));
				label = new Label(net_payable);// finalpayableAmnt.toString());
				label.setStyle("font-weight:bold");
				productRow.appendCellChild(label.rightAlign(), 2);
				perkg = finalpayableAmnt.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
				label = new Label(perkg.toString());
				label.setStyle("font-weight:bold");
				productRow.appendCellChild(label.rightAlign(), 2);

				// =============
				line = new Vector<Object>();
				line.add("Net Amount Payable");
				line.add(finalpayableAmnt);
				line.add(perkg);
				saveList1.add(line);
				// ===============================

				// =====================
				log.fine("#" + productList.size());
			}
		}
	} // addBOMLines

	private void getbatchDataStd() {
		basicCharge = Env.ZERO;
		standardGCCost = Env.ZERO;
		penalty1 = Env.ZERO;
		penalty2 = Env.ZERO;
		penalty3 = Env.ZERO;

		reward1 = Env.ZERO;
		reward2 = Env.ZERO;
		reward3 = Env.ZERO;
		reward4 = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");

		sql.append(" select  coalesce(StdGCCost,0),  coalesce(StdGCCharge,0) ,  coalesce(penalty1,0), "
				+ "  coalesce(penalty2,0),  coalesce(penalty3,0),  coalesce(reward1,0),  coalesce(reward2,0), "
				+ "  coalesce(reward3,0),  coalesce(reward4,0) " + "		 FROM   M_Batch where AD_Client_ID = "
				+ AD_Client_ID + "	AND M_Batch_ID = " + M_Batch_ID + " ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				basicCharge = rs.getBigDecimal(2);
				standardGCCost = rs.getBigDecimal(1);
				penalty1 = rs.getBigDecimal(3);
				penalty2 = rs.getBigDecimal(4);
				penalty3 = rs.getBigDecimal(5);
				reward1 = rs.getBigDecimal(6);
				reward2 = rs.getBigDecimal(7);
				reward3 = rs.getBigDecimal(8);
				reward4 = rs.getBigDecimal(9);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

	}

	private void CalculateIncentiveOrPenalties() {
		Caption title1 = new Caption("Incentive/Penalty");
		grpIssuePanel.getChildren().clear();
		grpIssuePanel.appendChild(title1);

		grpIssuePanel.appendChild(issueDataListPanel);
		// grpIssuePanel.setStyle("height:88%; width:100%; overflow:auto");
		grpIssuePanel.appendChild(issueProductLayout);
		grpIssuePanel.setStyle("height:15%; width:98%;  position:absolute; top:66%; overflow:auto;");
		issueProductColRow = issueProductRows.newRow();

		Label label = new Label("Cost increase/decrease");
		// issueProductColRow.appendCellChild(label,2);

	}

	private BigDecimal getMeatQty() {

		BigDecimal qty = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");

		sql.append(" select coalesce(sum(s.MovementQty),0), max(s.M_Product_ID) " + "		 FROM M_BatchLine s  "
				+ "		 join M_Batch batch on(s.M_Batch_ID = batch.M_Batch_ID) " + "		 AND s.AD_Client_ID = "
				+ AD_Client_ID + "	AND s.M_Batch_ID = " + M_Batch_ID + "		 where s.MoveProductType = 'Meat'"
				+ " ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
				Meat_Product_ID = rs.getInt(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qty == null) {
			qty = Env.ZERO;
		}
		return qty;
	}

	private BigDecimal getIFTPaidAmt() {

		BigDecimal amt = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");

		sql.append(" select coalesce(sum(s.PaidAmt),0) " + "		 FROM M_BatchLine s  "
				+ "		 join M_Batch batch on(s.M_Batch_ID = batch.M_Batch_ID) " + "		 AND s.AD_Client_ID = "
				+ AD_Client_ID + "	AND s.M_Batch_ID = " + M_Batch_ID + "		 where s.MoveProductType = 'IFT' ");

	//	System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				amt = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (amt == null) {
			amt = Env.ZERO;
		}
		return amt;
	}

	private BigDecimal getTransitMortalityQty() {

		BigDecimal qty = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(" select coalesce(sum(transitmortality),0) from t_cbfdailydata where batch ='" + M_Batch_ID + "'"+ " and processed ='Y' ");
		//sql.append(" select coalesce(sum(transitmortality),0) from M_BatchLine where M_Batch_ID ='" + M_Batch_ID + "'"+ " and moveproducttype = 'Bird' ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qty == null) {
			qty = Env.ZERO;
		} else {
			birdQty = birdQty.subtract(qty);
		}
		return qty;
	}

	private BigDecimal getFeedAdjQty() {

		BigDecimal qty = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(" select coalesce(sum(transitmortality),0) from t_cbfdailydata where batch ='" + M_Batch_ID + "'"
				+ " and processed ='Y' ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = Env.ZERO;// rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qty == null) {
			qty = Env.ZERO;
		}
		return qty;
	}

	public ArrayList getProductList(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				/*
				 * "	SELECT coalesce(sum(movementqty),0), max(s.moveproducttype)"
				 * +"	FROM M_BatchLine s  "
				 * +"	join M_Batch batch on(s.M_Batch_ID = batch.M_Batch_ID) " +
				 * " AND s.AD_Client_ID = "+AD_Client_ID +"	AND s.M_Batch_ID = "+M_Batch_ID
				 * +"	group by s.moveproducttype "
				 */
				" SELECT coalesce(sum(movementqty),0), max(s.moveproducttype), max(s.M_Product_ID) "
						+ " FROM M_BatchLine s " + " join M_Batch batch on(s.M_Batch_ID = batch.M_Batch_ID) "
						+ " AND s.AD_Client_ID =  " + AD_Client_ID + " AND s.M_Batch_ID = " + M_Batch_ID
						+ " AND moveproducttype ='Bird' ");

	//	System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(3));
				line.add(rs.getBigDecimal(1));
				line.add(rs.getString(2));

				data.add(line);
				birdQty = rs.getBigDecimal(1);
				Bird_Product_ID = rs.getInt(3);
				// meatqty = rs.getBigDecimal(1).multiply(number2);
				productIDList.add("" + rs.getInt(3));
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
		sql.append(" SELECT" + " 	coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + // 2 19 Nov 09
				" 	FROM M_StorageOnhand s" + " WHERE " + " 	s.M_Locator_ID=" + M_Locator_ID
				+ " 	AND s.M_Product_ID=" + m_M_Product_ID + " 	AND s.M_AttributeSetInstance_ID ="
				+ M_AttributeSetInstance_ID1);

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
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
	 * @param as
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine, MAcctSchema as) {

		BigDecimal avlQty = new BigDecimal(productLine.get(1) + "");
		int M_Product_ID = Integer.valueOf(productLine.get(0) + "").intValue();
		MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);

		// int M_Product_category_ID =
		// Integer.valueOf(productLine.get(3)+"").intValue();
		String category = "";

		if (product.getM_Product_Category().getName().equals("Vaccine")
				|| product.getM_Product_Category().getName().equals("Medicine")
				|| product.getM_Product_Category().getName().equals("Chemical")) {
			category = product.getM_Product_Category().getName();
		} else {
			if (product.getM_Product_Category().getM_Product_Category_Parent_ID() > 0) {
				category = (product.getM_Product_Category().getM_Product_Category_Parent()).getName();
			} else {
				category = product.getM_Product_Category().getName();
			}
// for std cost
			if (category.equals("DOC")) {
				category = "Bird";
			}
//end
		}
		String type = category;// productLine.get(1)+"";

		addDisplay(product, avlQty, type, as);
	} // addProductLine

	private int getProductionAttribute(int M_Batch_ID, int productId) {

		int M_AttributeSetInstance_ID = 0;

		String sql = "select prod.value,ln.m_attributesetinstance_ID,prod.M_product_ID  " + "from m_production mp "
				+ "join m_productionplan pl on(mp.m_production_ID = pl.m_production_ID) "
				+ "join M_ProductionLine ln on(ln.m_productionplan_ID = pl.m_productionplan_ID) "
				+ "join m_product prod on(prod.m_product_ID = pl.m_product_ID) " + "where mp.m_batch_id =" + M_Batch_ID
				+ " and ln.movementqty >0 and mp.description like '%ContractBroilerFarmProduction%' "
				+ "order by prod.value desc ";

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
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
	 * @param as
	 * @paramm AttributeInstance
	 */

	private void addDisplay(MProduct product, BigDecimal availableQty, String type, MAcctSchema as) {
		String description = "";

		productRow = productRows.newRow();

		// select
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(true);

		cb.addActionListener(this);
		m_selectionList.add(cb);
		// productRow.appendCellChild(cb,1);

		int M_Product_ID = 0;
		if (product != null) {
			M_Product_ID = product.get_ID();
			String productName = product.getValue();
			m_productList.add(new Integer(M_Product_ID));
			MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
			Label label = new Label(productName);
			label.setTooltiptext(product.getName());
			productRow.appendCellChild(label, 2);
		} else {
			Label label = new Label("");
			productRow.appendCellChild(label, 2);
		}

		Label label = null;
		/*
		 * if(type.equals("TransitMortality")) { label = new Label(
		 * "Add/(Less):Adjustment"); }else {
		 */
		label = new Label(type);
		description = type;
		// }

		productRow.appendCellChild(label, 2);

		if (type.equals("Bird")) {
			availableQty = birdQty;
		}

		Label labelAvailableQty = new Label(availableQty.setScale(2, BigDecimal.ROUND_HALF_EVEN).toString());
		productRow.appendCellChild(labelAvailableQty.rightAlign(), 2);
		m_AvlQtyList.add(availableQty.toString());

		BigDecimal unitPrice = Env.ZERO;
		BigDecimal total = Env.ZERO;

		X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, get_TrxName());

		if (type.equals("Bird")) {
			unitPrice = batch.getChickRate().setScale(2, BigDecimal.ROUND_HALF_EVEN);
			// new BigDecimal(35);
			// birdQty =birdQty.add(availableQty);

		}
		// else if(type.equals("TransitMortality")) {
		// unitPrice= new BigDecimal(35);
		// }
		else if (type.equals("Feed")) {
			// unitPrice= new BigDecimal(38); //// from 1 march 2022 changed on 28 feb 22
			unitPrice = batch.getFeedRate().setScale(2, BigDecimal.ROUND_HALF_EVEN);
			// new BigDecimal(45);
		} else {

			if (product != null) {
				String costingMethod_issue = product.getCostingMethod(as);
				if (MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod_issue)) {
					unitPrice = getcurrentcostSTD(M_Product_ID);
					BigDecimal percent15 = unitPrice.multiply(p15);
					unitPrice = (unitPrice.add(percent15)).setScale(2, BigDecimal.ROUND_HALF_EVEN);
				} else {
					unitPrice = getcurrentcost(M_Product_ID);

					BigDecimal percent15 = unitPrice.multiply(p15);
					unitPrice = (unitPrice.add(percent15)).setScale(2, BigDecimal.ROUND_HALF_EVEN);
				}
			}
		}

		label = new Label(unitPrice.toString());
		productRow.appendCellChild(label.rightAlign(), 2);

		subTotal = unitPrice.multiply(availableQty);
		subTotal = subTotal.setScale(2, BigDecimal.ROUND_HALF_EVEN);
		DecimalFormat df = new DecimalFormat("#,###");
		String net_payable = df.format(subTotal.setScale(0, BigDecimal.ROUND_HALF_EVEN));
		label = new Label(net_payable);// subTotal.toString());
		productRow.appendCellChild(label.rightAlign(), 2);

		BigDecimal perKg = Env.ZERO;

		totalAmnt = totalAmnt.add(subTotal);
		// label = new Label(totalAmnt.toString());
		// productRow.appendCellChild(label.rightAlign(),2);

		// perKg = totalAmnt.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN);
		// perKg = totalAmnt.divide(meatqty,2,BigDecimal.ROUND_HALF_EVEN);
		perKg = subTotal.divide(meatqty, 2, BigDecimal.ROUND_HALF_EVEN);
		label = new Label(perKg.toString());
		productRow.appendCellChild(label.rightAlign(), 2);
		totalPerKG = totalPerKG.add(perKg);

		/*
		 * 
		 * if(type.equals("TransitMortality")) {
		 * 
		 * totalAmnt=totalAmnt.subtract(subTotal); label = new
		 * Label(totalAmnt.toString());
		 * productRow.appendCellChild(label.rightAlign(),2);
		 * 
		 * perKg = totalAmnt.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN); label =
		 * new Label(perKg.toString());
		 * productRow.appendCellChild(label.rightAlign(),2);
		 * 
		 * 
		 * Vector<Object> line = new Vector<Object>(); line.add("TransitMortality");
		 * line.add(birdQty); line.add(perKg); line.add(totalAmnt); saveList.add(line);
		 * 
		 * }else if( type.equals("FeedAdjustment")) {
		 * totalAmnt=totalAmnt.subtract(subTotal ); label = new
		 * Label(totalAmnt.toString());
		 * productRow.appendCellChild(label.rightAlign(),2); perKg =
		 * totalAmnt.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN); label = new
		 * Label(perKg.toString()); productRow.appendCellChild(label.rightAlign(),2); }
		 * 
		 * 
		 * if(type.equals("Bird")) { //===transit mortality transitMortalityQty=
		 * getTransitMortalityQty();
		 * 
		 * if( transitMortalityQty.compareTo(Env.ZERO)>0) {
		 * 
		 * Vector<Object> line = new Vector<Object>(); line.add(transitMortalityQty );
		 * line.add("TransitMortality"); line.add(0); totalAmnt =
		 * totalAmnt.add(subTotal); //productList.add(line);
		 * 
		 * addProductLine(line); }else {
		 * 
		 * totalAmnt=totalAmnt.add(subTotal); label = new Label(totalAmnt.toString());
		 * productRow.appendCellChild(label.rightAlign(),2); perKg =
		 * totalAmnt.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN); label = new
		 * Label(perKg.toString()); productRow.appendCellChild(label.rightAlign(),2); }
		 * }else if(type.equals("Feed")) { //===transit mortality FeedAdjQty=
		 * getFeedAdjQty();
		 * 
		 * if( FeedAdjQty.compareTo(Env.ZERO)>0) {
		 * 
		 * Vector<Object> line = new Vector<Object>(); line.add(FeedAdjQty );
		 * line.add("FeedAdjustment"); line.add(0); totalAmnt = totalAmnt.add(subTotal);
		 * // productList.add(line); addProductLine(line); }else {
		 * 
		 * totalAmnt=totalAmnt.add(subTotal); label = new Label(totalAmnt.toString());
		 * productRow.appendCellChild(label.rightAlign(),2); perKg =
		 * totalAmnt.divide(meatSubprice,2,BigDecimal.ROUND_HALF_EVEN); label = new
		 * Label(perKg.toString()); productRow.appendCellChild(label.rightAlign(),2); }
		 * }else { subTotal =Env.ZERO; }
		 */

		// =====================
		Vector<Object> line = new Vector<Object>();
		line.add(description);
		line.add(availableQty);
		line.add(unitPrice);
		line.add(subTotal);
		line.add("GC");
		line.add(perKg);
		line.add(M_Product_ID);
		saveList.add(line);
		// ======================

	} // addDisplay

	private BigDecimal getcurrentcost(int m_Product_ID) {

		BigDecimal cost = Env.ZERO;

		/*
		 * String sql =" select currentcostprice " + "	 from M_Cost " +
		 * "	 where M_Product_ID = " + m_Product_ID+ "	 and AD_Org_ID= " +
		 * AD_Org_ID+ "	 and m_costelement_ID = 1000001 " ;
		 */

		String sql = " select currentcostprice " + "	 from M_Cost " + "	 where AD_Org_ID= " + AD_Org_ID
				+ " and M_Product_ID = " + m_Product_ID + " and m_costelement_ID = 1000001 ";

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cost;
	}

	private BigDecimal getcurrentcostSTD(int m_Product_ID) {

		BigDecimal cost = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT   round(sum(coalesce(currentcostprice+currentcostpricell,0)),4) " + " FROM M_Cost"
				+ " WHERE AD_Client_ID=" + AD_Client_ID + "     	AND AD_Org_ID=" + AD_Org_ID + " "
				+ " 		AND M_Product_ID =" + m_Product_ID + " 		AND M_AttributeSetInstance_ID=0 "
				+ " 		AND C_AcctSchema_ID=1000000 " + " 		AND M_CostType_ID=1000000 "
				+ " 		AND M_CostElement_ID not in (1000001,1000005)";

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				cost = rs.getBigDecimal(1);
			}
		} catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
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
					// return;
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
				if (M_Batch_ID <= 0) {

					FDialog.error(m_WindowNo, form, "Error", "Select Batch");
					isEntered = false;// 29 July 09
					return;

				}

				boolean isExist = checkGCExist();

				if (isExist) {
					FDialog.error(m_WindowNo, form, "Error", "GC closing done for selected batch");
					isEntered = false;// 29 July 09
					return;

				}

				/*
				 * isExist = checkGCExistInvoice();
				 * 
				 * if (isExist) { FDialog.error(m_WindowNo, form, "Error",
				 * "GC closing done for selected batch"); isEntered = false;// 29 July 09
				 * return;
				 * 
				 * }
				 */

				String selectedMsg = "";

				if (finalGCAmount == null) {
					FDialog.error(m_WindowNo, form, "Error", "Payable Amount not found");
					isEntered = false;// 29 July 09
					return;
				}

				if (finalGCAmount.signum() == 0) {
					FDialog.error(m_WindowNo, form, "Error", "Payable Amount not found");
					isEntered = false;// 29 July 09
					return;
				}
				
				/*
				 * if (finalGCAmount.compareTo(Env.ZERO) != 1) { FDialog.error(m_WindowNo, form,
				 * "Error", "Payable Amount not found"); isEntered = false;// 29 July 09 return;
				 * }
				 */

 				if("Y".equals(useRegression) && regressionAmt.compareTo(Env.ZERO) != 1) {
					FDialog.error(m_WindowNo, form, "Error", "Regression Amount not found");
					isEntered = false;// 29 July 09
					return;
					
				}
				// if (finalpayableAmnt.compareTo(Env.ZERO) == 1) {
				selectedMsg = "Do you want to save?";

				C_Charge_ID = getCharge("Growing Expenses");// Growing Charge Expenses //Growing Charges //Growing Expenses@2jan2023@

				C_Activity_ID = getC_Activity_ID("CBF");// Live Broiler");
				othres_C_Activity_ID = getC_Activity_ID("Others");
								
				if (C_Charge_ID <= 0) {

					FDialog.error(m_WindowNo, form, "Error", "'Growing Expenses' charge not found ");
					isEntered = false;// 29 July 09
					return;

				}

				if (C_Activity_ID <= 0) {

					FDialog.error(m_WindowNo, form, "Error", "'CBF' Activity not found ");
					isEntered = false;// 29 July 09
					return;

				}
				
				if (othres_C_Activity_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "'Others' Activity not found ");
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
				

				int AD_Org_ID = 0;
				Object orgFieldvalue = null;
				orgFieldvalue = orgField.getValue();
				if (orgFieldvalue != null) {
					AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
				} else {
				}
				int bp_Org_ID = getbranch(m_C_BPartner_ID);

				if (AD_Org_ID != bp_Org_ID) {
					FDialog.error(m_WindowNo, form, "Error", "Org not matched for selected bp");
					isEntered = false;// 29 July 09
					return;
				}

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
														trx.rollback();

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
												 * errMsg="\n Error .Production order is not complete [SQLException]." ;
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
											errMsg = "Error Invoice is not complete[Exception].";
											if (trx != null)
												trx.rollback();
										} catch (Error err) {
											System.out.println("err" + err.getMessage());
											errMsg = "Error Invoice is not complete [Exception].";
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
										info = "Invoice Already Saved.";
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
				/*
				 * } else { FDialog.error(m_WindowNo, form, "Error",
				 * "Payable Amount not found"); isEntered = false;// 29 July 09 return; }
				 */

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

				if (enter_qty.compareTo(Env.ZERO) != 0) {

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

						Vector line = new Vector();
						line.add(M_Batch_ID);
						line.add(add_M_Product_ID);
						line.add(productReqAmt);
						line.add(description);
						AdjustmentOrderList.add(line);

					}

				} else {
					FDialog.error(m_WindowNo, "Error", " Enter Correct Adjustment Qty");
					return;
				}
				addAdjustmentDisplay();
				productAmt.setValue(null);
				addproductSearch.setValue(null);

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

			}

			m_C_BPartner_ID = 0;
			bpartnerSearch.setValue(null);
			M_Batch_ID = 0;
			BatchField.removeAllItems();
			saveList.clear();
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

			m_C_BPartner_ID = 0;
			bpartnerSearch.setValue(null);
			M_Batch_ID = 0;
			BatchField.removeAllItems();
			saveList.clear();
			createMainPanel();
			enableOK();
		}
		// =========================
		else if (source == BatchField) {
			
			M_Batch_ID = 0;
			
			ListItem listitemBatch = BatchField.getSelectedItem();
			KeyNamePair BatchFieldKeyNamePair = null;
			Object BatchFieldvalue = null;

			if (listitemBatch != null) {
				BatchFieldKeyNamePair = (KeyNamePair) listitemBatch.getValue();
				BatchFieldvalue = BatchFieldKeyNamePair.getKey();
				M_Batch_ID = Integer.valueOf(BatchFieldvalue + "").intValue();

			}
			// ==moveData
			if (M_Batch_ID > 0) {

				X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, null);

				/* if(batch.isClosed()) { */

				BatchFeedList.clear();
				BatchFeedList = getBatchdata(M_Batch_ID);
				// createMainPanel();
				// enableOK();
				/*
				 * }else { FDialog.error(m_WindowNo, "Error"," Batch is not closed yet.");
				 * return; }
				 */

			}

			boolean isExist = checkGCExist();

			if (isExist) {

				createMainPanelWithExitingBatchEntry();
				boolean OK = false;
				confirmPanel.setEnabled("Ok", OK);
			} else {

				createMainPanel();
				enableOK();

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

	private void createMainPanelWithExitingBatchEntry() {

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
		saveList.clear();
		m_attributesetInsFromList.clear();
		extraproduct_hm.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		productionOrderIDList.clear();// 21 June 09

		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:74%; width:100%;  position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpSelectProd);
		// form.appendChild(grpIssuePanel);
		// form.appendChild(grpIssuePanel);
		// form.appendChild(grpAdjustmentPanel);

		// this.appendChild(confirmPanel);
		confirmPanel.setStyle("height:15%; width:20%; position:absolute; left:35%; top:93%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption("COST DETAILS:"); // new Caption("Products In Location");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0 && M_Batch_ID > 0) {
				// addProductLines(m_product, m_qty);
				
				String sql =" Select M_BatchLine_ID from M_BatchLine "
						+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
								//+ " and coalesce( stdweight ,0) > 0 "
								+ "   and GCType ='Standard Weight' "
								+ "";
				int batchline_ID = DB.getSQLValue(null, sql);
				if(batchline_ID > 0) {
					addProductLinesExists1(m_product, m_qty);
				}else {
					addProductLinesExists(m_product, m_qty);

				}	
				
				confirmPanel.setEnabled("Ok", false);
			} else {
				confirmPanel.setEnabled("Ok", false);
			}
		} else {
			confirmPanel.setEnabled("Ok", false);
		}

	}

	private void addProductLinesExists1(MProduct m_product2, BigDecimal m_qty2) {
		

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		meatqty = Env.ZERO;
		feedConsumedQty = Env.ZERO;
		convertQty = Env.ZERO;
		birdQty = Env.ZERO;
		shortageFeedQty = Env.ZERO;
		shortageFeedPrice = Env.ZERO;
		shortageFeedAmt = Env.ZERO;
		shortageQty = Env.ZERO;
		shortageAmt= Env.ZERO;
		AntibioticsCost= Env.ZERO;
		selling_price= Env.ZERO;
		transitMortalityQty= Env.ZERO;
		MortalityQty= Env.ZERO;
		avgWeight = Env.ZERO;
		IFTPaidAmt =  Env.ZERO;
		regressionAmt =  Env.ZERO;		
		totalDeductionAmt =  Env.ZERO;
		finalGCAmount =  Env.ZERO;
		ActualWeight = Env.ZERO;
		FCR = Env.ZERO;
		cFCR = Env.ZERO;
		Livability = Env.ZERO;
		growingCharge = Env.ZERO;
		finalgrowingCharge = Env.ZERO;
		grossGCAmt = Env.ZERO;
		

		if (M_Batch_ID > 0) {
			X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, get_TrxName());
			
			String sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " ";
			int batchline_ID = DB.getSQLValue(null, sql);
			if(batchline_ID <=0)
				return;
			
			X_M_BatchLine bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			
			meatqty = getMeatQty();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Average Sales Price' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			selling_price = bline.getTotalAmt();
			
			//selling_price = selling_price.setScale(5, BigDecimal.ROUND_HALF_EVEN);
			transitMortalityQty = getTransitMortalityQty();
			
			MortalityQty = getMortalityQty();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Total Feed Conusmption' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			feedConsumedQty = bline.getMovementQty();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Average Weight' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			avgWeight = bline.getaverageweight();
						
			productList = this.getProductList(AD_Org_ID, M_Locator_ID);
			shortageQty = getShortageQty();
			IFTPaidAmt = getIFTPaidAmt();
			
			shortageFeedQty = Env.ZERO;
			shortageFeed();
			
			shortageFeedPrice = batch.getFeedRate();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Less Shortage Feed Amount' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			shortageFeedAmt = bline.getTotalAmt();
			
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Regression' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			regressionAmt = bline.getTotalAmt();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Antibiotic Cost' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			AntibioticsCost= bline.getTotalAmt();
			
			convertQty =  Env.ZERO;
			getavgWeightfrombatch();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Actual Weight' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			ActualWeight = bline.getaverageweight();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Livability' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);
			Livability =bline.getTotalAmt();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='Standard Weight' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);			
			StandardWeight =bline.getTotalAmt();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='FCR' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);			
			FCR = bline.getTotalAmt();
						
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype ='cFCR' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);			
			cFCR = bline.getTotalAmt();		
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype like 'Growing Charge%' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);			
			growingCharge = bline.getTotalAmt();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype like 'Final Growing Charge%' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);			
			finalgrowingCharge = bline.getTotalAmt();
			
			if(growingCharge.compareTo(Env.ZERO) == 1) {
				//finalgrowingCharge  =growingCharge;
			}

			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype = 'Gross GC Amount' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);			
			grossGCAmt = bline.getTotalAmt();


			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype = 'Less Shortage Bird Amount' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);	
			shortageAmt = bline.getTotalAmt();
						
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype = 'Deduction' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);	
			totalDeductionAmt = bline.getTotalAmt();
			
			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype = 'GC Amount' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);	
			finalGCAmount = bline.getTotalAmt();

			sql =" Select M_BatchLine_ID from M_Batchline "
					+ " where isactive ='Y' and M_Batch_ID = "+M_Batch_ID+" and moveproducttype ='GC' "
							+ " and gctype = 'Less Shortage Feed Amount' "
							+ " ";
			batchline_ID = DB.getSQLValue(null, sql);
			bline= new X_M_BatchLine(Env.getCtx(), batchline_ID, null);	
			shortageFeedPrice = bline.getTotalAmt();
			
			
		}

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);

		adddisplay1();
		addDiductionPanel1();

		productRow = productRows.newRow();

		Label t = new Label("GC Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		finalGCAmount = grossGCAmt.subtract(totalDeductionAmt);
		finalGCAmount = finalGCAmount.setScale(0, BigDecimal.ROUND_HALF_EVEN);
		DecimalFormat df = new DecimalFormat("#,###");
		String net_payable = df.format(finalGCAmount.setScale(0, BigDecimal.ROUND_HALF_EVEN));
		t = new Label(net_payable.toString());
		productRow.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight: bold;color: blue");

		t = new Label("");
		productRow.appendCellChild(t, 12);
	
		
	}

	private void addProductLinesExists(MProduct m_product2, BigDecimal m_qty2) {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		meatqty = Env.ZERO;
		productList.clear();
		OtherproductList.clear();
		totalAmnt = Env.ZERO;
		birdQty = Env.ZERO;
		subTotal = Env.ZERO;
		totalPerKG = Env.ZERO;
		saveList.clear();
		saveList1.clear();

		if (M_Batch_ID > 0) {

			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(),
					Env.getAD_Client_ID(Env.getCtx()));
			MAcctSchema as = acctschemas[0];

			productList = this.getProductList(AD_Org_ID, M_Locator_ID);
			transitMortalityQty = getTransitMortalityQty();
			MortalityQty = getMortalityQty();
			excessQty = getExcessQty();
			shortageQty = getShortageQty();
			// end
			meatqty = getMeatQty();
			// =========feed, medicine,chemical,vaccine
			OtherproductList = this.getotherProductList(AD_Org_ID, M_Locator_ID);

			BigDecimal IFTPaidAmt = getIFTPaidAmt();

			basicCharge = Env.ZERO;
			standardGCCost = Env.ZERO;
			penalty1 = Env.ZERO;
			penalty2 = Env.ZERO;
			penalty3 = Env.ZERO;

			reward1 = Env.ZERO;
			reward2 = Env.ZERO;
			reward3 = Env.ZERO;
			reward4 = Env.ZERO;

			getbatchDataStd();

			if (basicCharge.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Basic GC Charge  not found ");
				return;
			}
			if (standardGCCost.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Basic GC Cost  not found ");
				return;
			}
			if (penalty1.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Penalty Amt1  not found ");
				return;
			}
			if (penalty2.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Penalty Amt2  not found ");
				return;
			}
			if (penalty3.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Penalty Amt3  not found ");
				return;
			}

			if (reward1.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt1  not found ");
				return;
			}
			if (reward2.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt2  not found ");
				return;
			}
			if (reward3.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt3  not found ");
				return;
			}
			if (reward4.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Reward Amt4  not found ");
				return;
			}

			if (productList != null && productList.size() > 0 && meatqty.compareTo(Env.ZERO) == 1) {

				productColRow = productRows.newRow();

				productColRow.setStyle("text-align: center;");
				Label t = new Label("Product");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Particulars");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Quantity");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Unit Price");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				// t=new Label("Sub Total");
				// t.setStyle("font-weight: bold;color:#666699");
				// productColRow.appendCellChild(t,2);
				t = new Label("Total");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);
				t = new Label("Per KG");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t, 2);

				grpSelectProd.appendChild(productListPanel);
				productListPanel.setStyle("height:98%; width:100%; overflow:auto");
				productListPanel.appendChild(productLayout);

				// ===meat entry
				productRow = productRows.newRow();
				MProduct prod = new MProduct(Env.getCtx(), Meat_Product_ID, get_TrxName());
				Label label = new Label(prod.getValue());
				productRow.appendCellChild(label, 2);
				label = new Label("Total MeatQty");
				productRow.appendCellChild(label, 2);
				label.setStyle("font-weight:bold");
				label = new Label(meatqty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				label = new Label("0");// birdQty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				BigDecimal up = Env.ZERO;// meatqty.divide(birdQty,2,BigDecimal.ROUND_HALF_EVEN);
				label = new Label(up.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				label = new Label(meatqty.toString());
				label = new Label(meatqty.toString());

				// ===entry for batchLine (Meatqty)
				productRow = productRows.newRow();
				label = new Label("");
				productRow.appendCellChild(label, 2);
				label = new Label("Transit Mortality");
				productRow.appendCellChild(label, 2);
				label.setStyle("font-weight:bold");
				label = new Label(transitMortalityQty.toString());
				productRow.appendCellChild(label.rightAlign(), 2);
				label = new Label("0");
				productRow.appendCellChild(label.rightAlign(), 2);
				up = Env.ZERO;
				label = new Label(up.toString());
				productRow.appendCellChild(label.rightAlign(), 2);

				productRow = productRows.newRow();

				label = new Label(" ");
				productRow.appendCellChild(label, 12);

				ArrayList productListFromBatch = new ArrayList();
				DecimalFormat df = new DecimalFormat("#,###");
				productListFromBatch = getProductLinesromBatch();

				for (int i = 0; i < productListFromBatch.size(); i++) {
					Vector productLine = (Vector) productListFromBatch.get(i);

					String aa = "" + productLine.get(7);

					if (aa.contains("1")) {
						addproductlinefromBatch(productLine);

					} else {
						productRow = productRows.newRow();
						productRow.setStyle("background-color:  #eaecee;text-align: center; ");

						aa = "";
						t = new Label();

						aa = "" + productLine.get(1);
						if (aa.contains("null"))
							aa = "";
						t.setValue(aa);
						productRow.appendCellChild(t, 8);
						t.setStyle("font-weight:bold;");

						aa = "" + productLine.get(4);
						BigDecimal amount = new BigDecimal(aa);

						String net_payable = df.format(amount.setScale(0, BigDecimal.ROUND_HALF_EVEN));

						t = new Label(net_payable);// totalAmnt.toString());
						t.setStyle("font-weight:bold;");
						productRow.appendCellChild(t.rightAlign(), 2);

						aa = "" + productLine.get(5);
						t = new Label();
						if (aa.contains("null"))
							aa = "";
						t.setValue(aa);
						productRow.appendCellChild(t.rightAlign(), 2);
						t.setStyle("font-weight:bold;");
					}

				}

				// ==============GROWING CHARGES:=======================

				productRow = productRows.newRow();
				label = new Label(" ");
				productRow.appendCellChild(label, 12);

				productRow = productRows.newRow();
				label = new Label("GROWING CHARGES ");
				label.setStyle("font-weight:bold");
				productRow.appendCellChild(label, 12);

				// ==================================

				ArrayList summaryLineFromBatch = new ArrayList();
				summaryLineFromBatch = getsummaryLineFromBatch();

				for (int j = 0; j < summaryLineFromBatch.size(); j++) {

					Vector productLine = (Vector) summaryLineFromBatch.get(j);
					addsummaryLine(productLine);

				}

				// ==========net Amount payable=======================
				productRow = productRows.newRow();
				t = new Label("");
				productRow.appendCellChild(t, 2);
				label = new Label("Net Amount Payable");
				productRow.appendCellChild(label, 2);
				label.setStyle("font-weight:bold");
				t = new Label("");
				productRow.appendCellChild(t.rightAlign(), 2);
				t = new Label("");
				productRow.appendCellChild(t.rightAlign(), 2);
				X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, get_TrxName());
				String net_payable = df.format(batch.getTotalAmt().setScale(0, BigDecimal.ROUND_HALF_EVEN));
				label = new Label(net_payable);// finalpayableAmnt.toString());
				label.setStyle("font-weight:bold");
				productRow.appendCellChild(label.rightAlign(), 2);
				label = new Label(batch.getperKG().toString());
				label.setStyle("font-weight:bold");
				productRow.appendCellChild(label.rightAlign(), 2);
			}
		}
	}

	private ArrayList getsummaryLineFromBatch() {

		ArrayList data = new ArrayList();

		String sql = "  SELECT\n" + "     '', bln.description, bln.gcqty,   bln.price, bln.totalamt, bln.perkg, ''\n"
				+ "	 ,case when bln.description ='Total Production Cost' then '2' else '1' end\n" + "FROM\n"
				+ "      m_batchline bln\n" + "WHERE\n" + "     moveproducttype = 'GC'\n" + "     and bln.M_batch_ID= "
				+ M_Batch_ID + "\n" + "and bln.description not in ('Mortality', 'Total MeatQty', 'Transit Mortality')\n"
				+ " and M_batchLine_ID >  (select M_batchLine_ID from M_batchLine where M_batch_ID= " + M_Batch_ID
				+ " and description ='Total Production Cost')\n" + "ORDER BY\n" + "     M_batchLine_ID ASC";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {

				Vector line = new Vector();
				line.add(rs.getString(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				line.add(rs.getString(6));
				line.add(rs.getString(7));
				line.add(rs.getString(8));

				data.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data;

	}

	private void addsummaryLine(Vector productLine) {

		productRow = productRows.newRow();

		String aa = "";
		Label t = new Label();

		aa = "" + productLine.get(0);
		if (aa.contains("null"))
			aa = "";
		t.setValue(aa);
		productRow.appendCellChild(t, 2);

		aa = "" + productLine.get(1);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t, 2);

		aa = "" + productLine.get(2);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t.rightAlign(), 2);

		aa = "" + productLine.get(3);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t.rightAlign(), 2);

		aa = "" + productLine.get(4);
		BigDecimal amount = new BigDecimal(aa);

		DecimalFormat df = new DecimalFormat("#,###");
		String net_payable = df.format(amount.setScale(0, BigDecimal.ROUND_HALF_EVEN));
		t = new Label(net_payable);// totalAmnt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		aa = "" + productLine.get(5);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t.rightAlign(), 2);

	}

	private void addproductlinefromBatch(Vector productLine) {

		productRow = productRows.newRow();

		String aa = "";
		Label t = new Label();

		aa = "" + productLine.get(0);
		if (aa.contains("null"))
			aa = "";
		t.setValue(aa);
		productRow.appendCellChild(t, 2);

		aa = "" + productLine.get(1);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t, 2);

		aa = "" + productLine.get(2);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t.rightAlign(), 2);

		aa = "" + productLine.get(3);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t.rightAlign(), 2);

		aa = "" + productLine.get(4);
		BigDecimal amount = new BigDecimal(aa);

		DecimalFormat df = new DecimalFormat("#,###");
		String net_payable = df.format(amount.setScale(0, BigDecimal.ROUND_HALF_EVEN));
		t = new Label(net_payable);// totalAmnt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		aa = "" + productLine.get(5);
		t = new Label();
		t.setValue(aa);
		productRow.appendCellChild(t.rightAlign(), 2);

	}

	private ArrayList getProductLinesromBatch() {

		ArrayList data = new ArrayList();

		String sql = " SELECT\n"
				+ "	 p.value, bln.description, bln.gcqty,   bln.price, bln.totalamt, bln.perkg, p.name\n"
				+ "	 ,case when bln.description ='Total Production Cost' then '2' else '1' end\n" + "FROM\n"
				+ "      m_batchline bln\n" + " left join m_product p on(p.m_product_ID= bln.m_product_ID)\n"
				+ "WHERE\n" + "     moveproducttype = 'GC'\n" + "     and bln.M_batch_ID= " + M_Batch_ID + "\n"
				+ "and bln.description not in ('Mortality', 'Total MeatQty', 'Transit Mortality')\n"
				+ " and M_batchLine_ID <=  (select M_batchLine_ID from M_batchLine where M_batch_ID=" + M_Batch_ID
				+ " and description ='Total Production Cost')\n" + "ORDER BY\n" + "     M_batchLine_ID ASC";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {

				Vector line = new Vector();
				line.add(rs.getString(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				line.add(rs.getString(6));
				line.add(rs.getString(7));
				line.add(rs.getString(8));

				data.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data;
	}

	private boolean checkGCExistInvoice() {

		boolean exists = false;
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(" select c_invoice_ID\n" + " from	c_invoice \n"
				+ " where	description like 'GC Closing for batch_ID :%' " + " and m_batch_ID = " + M_Batch_ID
				+ " and AD_Client_ID = " + AD_Client_ID + " and docstatus in ('CO','CL')");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getString(1).equals("GC")) {
					exists = true;
					break;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return exists;

	}

	private boolean checkGCExist() {

		boolean exists = false;
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("	SELECT moveproducttype from M_Batchline " + " where M_Batch_ID = " + M_Batch_ID
				+ " and AD_Client_ID = " + AD_Client_ID + " and moveproducttype ='GC' " + " and isactive ='Y' " + "");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getString(1).equals("GC")) {
					exists = true;
					break;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return exists;

	}

	private int getC_Activity_ID(String name) {
		int C_Activity_ID = 0;
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("	SELECT C_Activity_ID from C_Activity where name ='" + name + "' and AD_Client_ID = "
				+ AD_Client_ID);

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Activity_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return C_Activity_ID;
	}

	private int getCharge(String charge) {

		int charge_ID = 0;
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"	SELECT C_Charge_ID from C_Charge where name ='" + charge + "' and AD_Client_ID = " + AD_Client_ID);// Growing
																														// Charges'
																														// ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				charge_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return charge_ID;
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
						+ " where s.moveproducttype != 'Bird' " + " AND s.AD_Client_ID = " + AD_Client_ID
						+ "	AND s.M_Batch_ID = " + M_Batch_ID);

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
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
		grpAdjustmentPanel.appendChild(title1);
		grpAdjustmentPanel
				.setStyle("height:30%; width:98%;  position:absolute; top:56%; overflow:auto;background:#F5F5F5");

		AdjustDataListPanel.setStyle("width:100%; height:100%;  overflow:auto");
		AdjustDataListPanel.appendChild(AdjustProductLayout);
		grpAdjustmentPanel.appendChild(AdjustDataListPanel);

		// grpSelectProd.appendChild(productListPanel);
		// productListPanel.setStyle("width:100%; height:60%;top:27%; right:1%;"
		// + " position:absolute; overflow:auto");
		// productListPanel.appendChild(productLayout);

		AdjustProductColRow = AdjustProductRows.newRow();

		Label hdr = new Label("Select");
		hdr.setStyle("font-weight: bold;color:#666699");
		AdjustProductColRow.appendCellChild(hdr, 1);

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
			AdjustProductColRow.appendCellChild(cb, 1);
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
		
		//for sms
		String invDocNo = "";
		//end
		 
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

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				int minvoiceId = 0;
				int M_PriceList_ID = 1000001;
				X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, get_TrxName());
				MBPartner mBPartner = new MBPartner(Env.getCtx(), m_C_BPartner_ID, null);

				if (finalGCAmount.signum() == 1) {
					// AP
					MInvoice mInvoice = new MInvoice(Env.getCtx(), 0, get_TrxName());
					mInvoice.setIsSOTrx(false);
					mInvoice.setDescription(
							"GC Closing for batch_ID :" + M_Batch_ID + " || batch: " + batch.getValue());
					mInvoice.setBPartner(mBPartner);
					// mInout.setDocAction(mInout.DOCACTION_Complete);
					mInvoice.setIsApproved(true);
					// mInout.setDeliveryRule(order.DELIVERYRULE_Availability);
					// mInvoice.setC_Order_ID(order_ID);
					mInvoice.setSendEMail(false);

					mInvoice.setAD_Org_ID(AD_Org_ID);
					// mInvoice.setM_Warehouse_ID(m_order.getM_Warehouse_ID());
					mInvoice.setDateAcct(DateTrx);
					mInvoice.setDateInvoiced(DateTrx);
					mInvoice.setM_PriceList_ID(M_PriceList_ID);
					// mInout.setMovementType("C-");
					mInvoice.setC_DocType_ID(1000005);// 3.5+3.6 same AR Credit Memo
					mInvoice.setC_DocTypeTarget_ID(1000005);
					mInvoice.setProcessed(false);
					//mInvoice.setC_Activity_ID(C_Activity_ID);// 1000005); //====== Broiler
					// mInvoice.setC_Activity_ID(m_order.getC_Activity_ID());
					mInvoice.setDocStatus(mInvoice.DOCSTATUS_Drafted);
					mInvoice.setDocAction(mInvoice.DOCACTION_Complete);
					mInvoice.set_ValueOfColumn("M_Batch_ID", M_Batch_ID); //mInvoice.setM_Batch_ID(M_Batch_ID);
					boolean isSaveSO = mInvoice.save();
					if (isSaveSO) {
						minvoiceId = mInvoice.get_ID();
					} else {

						System.out.println("Invoice Not Saved .");
						// info=info+"\n<font color=red size=3>Error : Shipment
						// :"+mInout.getDocumentNo()+" Not Saved.\n";
						isCommit = false;
						info = info + "<br>" + "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n"
								+ "" + "The reason May be:" + Msg.translate(ctx, mInvoice.getProcessMsg())
								+ "\n Please Contact System Admin\n";

					}

					// System.out.println("mSalesOrderId::"+minoutId);
					BigDecimal rate = Env.ZERO;// remaining
					if (minvoiceId > 0 && isCommit) {
						int LineNo = 10;
						int createdLine = 0;
						MInvoiceLineExt mInvoiceLine = null;
						boolean isSave_mInoutLineLine = false;
						mInvoiceLine = new MInvoiceLineExt(mInvoice);

						mInvoiceLine.setAD_Org_ID(AD_Org_ID);
						mInvoiceLine.setC_Charge_ID(C_Charge_ID);// Replacement/Damage for Chicks
						mInvoiceLine.setM_AttributeSetInstance_ID(0);
						mInvoiceLine.setQtyEntered(Env.ONE);
						mInvoiceLine.setQtyInvoiced(Env.ONE);
						mInvoiceLine.setLine(LineNo);
						mInvoiceLine.setPriceActual(finalGCAmount);
						mInvoiceLine.setPriceEntered(finalGCAmount);
						mInvoiceLine.setPriceLimit(finalGCAmount);
						mInvoiceLine.setC_Tax_ID(1000001);

						mInvoiceLine.setTDSexempted(true);
						mInvoiceLine.setVDSexempted(true);

						isSave_mInoutLineLine = mInvoiceLine.save();
						if (!isSave_mInoutLineLine) {
							// info=info+"\n<font color=red size=3>Error : Shipment Line of
							// :"+mInout.getDocumentNo()+" Not Saved.\n";
							isCommit = false;
						} else {
							LineNo += 10;
							createdLine += 1;
						}
						// }
						// }

					}

					if (mInvoice.get_ID() > 0 && isCommit) {

						mInvoice.setDocAction(mInvoice.DOCACTION_Complete);
						boolean isProcessed = false;
						isProcessed = mInvoice.processIt(mInvoice.DOCACTION_Complete);
						if (isProcessed) {
							mInvoice.setDocStatus("CO");
							if (!mInvoice.save()) {
								info = info + "<br>"
										+ "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n" + ""
										+ "The reason May be:" + Msg.translate(ctx, mInvoice.getProcessMsg())
										+ "\n Please Contact System Admin\n";
								isCommit = false;
							} else {
								info = "Invoice :" + mInvoice.getDocumentNo();
								invDocNo = mInvoice.getDocumentNo();
							}

						} else {
							isCommit = false;
						}

					}

					// =================entry into batchline

					if (isCommit) {
						
						boolean isGccreated = createGC( mInvoice.get_ID(),M_Batch_ID ,DateTrx);

						if(isGccreated) {
							batch.setTotalAmt(finalGCAmount);
							if (!batch.save()) {
								isCommit = false;
								System.out.println("GC info not saved in batch");
								info = info + " GC info not saved batch ";
							}
						}else {
							isCommit = false;
							System.out.println("GC info not saved in batch");
							info = info + " GC info not saved batch ";
						}												
					}
				} else {
					info = "";

					// ==============AR

					MInvoice mInvoice2 = new MInvoice(Env.getCtx(), 0, get_TrxName());
					mInvoice2.setIsSOTrx(true);
					mInvoice2.setDescription(
							"GC Closing for batch_ID :" + M_Batch_ID + " || batch: " + batch.getValue());
					mInvoice2.setBPartner(mBPartner);
					// mInout.setDocAction(mInout.DOCACTION_Complete);
					mInvoice2.setIsApproved(true);
					// mInout.setDeliveryRule(order.DELIVERYRULE_Availability);
					// mInvoice.setC_Order_ID(order_ID);
					mInvoice2.setSendEMail(false);

					mInvoice2.setAD_Org_ID(AD_Org_ID);
					// mInvoice.setM_Warehouse_ID(m_order.getM_Warehouse_ID());
					mInvoice2.setDateAcct(DateTrx);
					mInvoice2.setDateAcct(DateTrx);
					mInvoice2.setM_PriceList_ID(M_PriceList_ID);
					// mInout.setMovementType("C-");
					mInvoice2.setC_DocType_ID(1000002);// 3.5+3.6 same AR Credit Memo
					mInvoice2.setC_DocTypeTarget_ID(1000002);
					mInvoice2.setProcessed(false);
					mInvoice2.setC_Activity_ID(othres_C_Activity_ID) ;//C_Activity_ID);// 1000005); //====== Broiler
					// mInvoice.setC_Activity_ID(m_order.getC_Activity_ID());
					mInvoice2.setDocStatus(mInvoice2.DOCSTATUS_Drafted);
					mInvoice2.setDocAction(mInvoice2.DOCACTION_Complete);
					mInvoice2.set_ValueOfColumn("M_Batch_ID", M_Batch_ID); //mInvoice2.setM_Batch_ID(M_Batch_ID);
					boolean isSaveSO = mInvoice2.save();
					if (isSaveSO) {
						minvoiceId = mInvoice2.get_ID();
					} else {

						System.out.println("Invoice Not Saved .");
						// info=info+"\n<font color=red size=3>Error : Shipment
						// :"+mInout.getDocumentNo()+" Not Saved.\n";
						isCommit = false;
						info = info + "<br>" + "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n"
								+ "" + "The reason May be:" + Msg.translate(ctx, mInvoice2.getProcessMsg())
								+ "\n Please Contact System Admin\n";

					}

					// System.out.println("mSalesOrderId::"+minoutId);
					BigDecimal rate = Env.ZERO;// remaining
					if (minvoiceId > 0 && isCommit && shortageAmt.compareTo(Env.ZERO) == 1) {
						int LineNo = 10;
						int createdLine = 0;
						MInvoiceLineExt mInvoiceLine = null;
						boolean isSave_mInoutLineLine = false;
						mInvoiceLine = new MInvoiceLineExt(mInvoice2);

						mInvoiceLine.setAD_Org_ID(AD_Org_ID);
						mInvoiceLine.setM_Product_ID(shorageBirdSP_ID);
						mInvoiceLine.setM_AttributeSetInstance_ID(0);
						mInvoiceLine.setQtyEntered(Env.ONE);
						mInvoiceLine.setQtyInvoiced(Env.ONE);
						mInvoiceLine.setLine(LineNo);
						mInvoiceLine.setPriceActual(shortageAmt);
						mInvoiceLine.setPriceEntered(shortageAmt);
						mInvoiceLine.setPriceLimit(shortageAmt);
						mInvoiceLine.setC_Tax_ID(1000001);
						mInvoiceLine.setDescription("Less Shortage Bird Amount");

						mInvoiceLine.setTDSexempted(true);
						mInvoiceLine.setVDSexempted(true);

						isSave_mInoutLineLine = mInvoiceLine.save();
						if (!isSave_mInoutLineLine) {
							// info=info+"\n<font color=red size=3>Error : Shipment Line of
							// :"+mInout.getDocumentNo()+" Not Saved.\n";
							isCommit = false;
						} else {
							LineNo += 10;
							createdLine += 1;
						}
						// }
						// }

					}

					if (minvoiceId > 0 && isCommit && shortageFeedAmt.compareTo(Env.ZERO) == 1) {
						int LineNo = 10;
						int createdLine = 0;
						MInvoiceLineExt mInvoiceLine = null;
						boolean isSave_mInoutLineLine = false;
						mInvoiceLine = new MInvoiceLineExt(mInvoice2);

						mInvoiceLine.setAD_Org_ID(AD_Org_ID);
						mInvoiceLine.setM_Product_ID(shorageFeedSP_ID);
						mInvoiceLine.setM_AttributeSetInstance_ID(0);
						mInvoiceLine.setQtyEntered(Env.ONE);
						mInvoiceLine.setQtyInvoiced(Env.ONE);
						mInvoiceLine.setLine(LineNo);
						mInvoiceLine.setPriceActual(shortageFeedAmt);
						mInvoiceLine.setPriceEntered(shortageFeedAmt);
						mInvoiceLine.setPriceLimit(shortageFeedAmt);
						mInvoiceLine.setC_Tax_ID(1000001);
						mInvoiceLine.setDescription("Less Shortage Feed Amount");

						mInvoiceLine.setTDSexempted(true);
						mInvoiceLine.setVDSexempted(true);

						isSave_mInoutLineLine = mInvoiceLine.save();
						if (!isSave_mInoutLineLine) {
							// info=info+"\n<font color=red size=3>Error : Shipment Line of
							// :"+mInout.getDocumentNo()+" Not Saved.\n";
							isCommit = false;
						} else {
							LineNo += 10;
							createdLine += 1;
						}
						// }
						// }

					}
					
					//1st Jan 2024
					if (minvoiceId > 0 && isCommit && AntibioticsCost.compareTo(Env.ZERO) == 1) {
						int LineNo = 10;
						int createdLine = 0;
						MInvoiceLineExt mInvoiceLine = null;
						boolean isSave_mInoutLineLine = false;
						mInvoiceLine = new MInvoiceLineExt(mInvoice2);

						mInvoiceLine.setAD_Org_ID(AD_Org_ID);
						mInvoiceLine.setM_Product_ID(shorageFeedSP_ID);
						mInvoiceLine.setM_AttributeSetInstance_ID(0);
						mInvoiceLine.setQtyEntered(Env.ONE);
						mInvoiceLine.setQtyInvoiced(Env.ONE);
						mInvoiceLine.setLine(LineNo);
						mInvoiceLine.setPriceActual(AntibioticsCost);
						mInvoiceLine.setPriceEntered(AntibioticsCost);
						mInvoiceLine.setPriceLimit(AntibioticsCost);
						mInvoiceLine.setC_Tax_ID(1000001);
						mInvoiceLine.setDescription("Less Antibiotics Cost");

						mInvoiceLine.setTDSexempted(true);
						mInvoiceLine.setVDSexempted(true);

						isSave_mInoutLineLine = mInvoiceLine.save();
						if (!isSave_mInoutLineLine) {
							// info=info+"\n<font color=red size=3>Error : Shipment Line of
							// :"+mInout.getDocumentNo()+" Not Saved.\n";
							isCommit = false;
						} else {
							LineNo += 10;
							createdLine += 1;
						}
						// }
						// }

					}
					

					if (mInvoice2.get_ID() > 0 && isCommit) {

						mInvoice2.setDocAction(mInvoice2.DOCACTION_Complete);
						boolean isProcessed = false;
						isProcessed = mInvoice2.processIt(mInvoice2.DOCACTION_Complete);
						if (isProcessed) {
							mInvoice2.setDocStatus("CO");
							if (!mInvoice2.save()) {
								info = info + "<br>"
										+ "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n" + ""
										+ "The reason May be:" + Msg.translate(ctx, mInvoice2.getProcessMsg())
										+ "\n Please Contact System Admin\n";
								isCommit = false;
							} else {
								info = info+"AR Invoice :" + mInvoice2.getDocumentNo();
								invDocNo = mInvoice2.getDocumentNo();
							}

						} else {
							isCommit = false;
						}

					}

					minvoiceId = 0;
					
					// AP
					MInvoice mInvoice1 = new MInvoice(Env.getCtx(), 0, get_TrxName());
					mInvoice1.setIsSOTrx(false);
					mInvoice1.setDescription(
							"GC Closing for batch_ID :" + M_Batch_ID + " || batch: " + batch.getValue());
					mInvoice1.setBPartner(mBPartner);
					// mInout.setDocAction(mInout.DOCACTION_Complete);
					mInvoice1.setIsApproved(true);
					// mInout.setDeliveryRule(order.DELIVERYRULE_Availability);
					// mInvoice.setC_Order_ID(order_ID);
					mInvoice1.setSendEMail(false);

					mInvoice1.setAD_Org_ID(AD_Org_ID);
					// mInvoice.setM_Warehouse_ID(m_order.getM_Warehouse_ID());
					mInvoice1.setDateAcct(DateTrx);
					mInvoice1.setDateAcct(DateTrx);
					mInvoice1.setM_PriceList_ID(M_PriceList_ID);
					// mInout.setMovementType("C-");
					mInvoice1.setC_DocType_ID(1000005);// 3.5+3.6 same AR Credit Memo
					mInvoice1.setC_DocTypeTarget_ID(1000005);
					mInvoice1.setProcessed(false);
					//mInvoice1.setC_Activity_ID(C_Activity_ID);// 1000005); //====== Broiler
					// mInvoice.setC_Activity_ID(m_order.getC_Activity_ID());
					mInvoice1.setDocStatus(mInvoice1.DOCSTATUS_Drafted);
					mInvoice1.setDocAction(mInvoice1.DOCACTION_Complete);
					mInvoice1.set_ValueOfColumn("M_Batch_ID", M_Batch_ID); //mInvoice1.setM_Batch_ID(M_Batch_ID);
					isSaveSO = mInvoice1.save();
					if (isSaveSO) {
						minvoiceId = mInvoice1.get_ID();
					} else {

						System.out.println("Invoice Not Saved .");
						// info=info+"\n<font color=red size=3>Error : Shipment
						// :"+mInout.getDocumentNo()+" Not Saved.\n";
						isCommit = false;
						info = info + "<br>" + "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n"
								+ "" + "The reason May be:" + Msg.translate(ctx, mInvoice1.getProcessMsg())
								+ "\n Please Contact System Admin\n";

					}

					if (minvoiceId > 0 && isCommit) {
						
						//BigDecimal finalPayAmt = (grossGCAmt.add(IFTPaidAmt)).subtract(AntibioticsCost);
						BigDecimal finalPayAmt = (grossGCAmt.add(IFTPaidAmt)); //1st Jan 2024
						
						
						int LineNo = 10;
						int createdLine = 0;
						MInvoiceLineExt mInvoiceLine = null;
						boolean isSave_mInoutLineLine = false;
						mInvoiceLine = new MInvoiceLineExt(mInvoice1);

						mInvoiceLine.setAD_Org_ID(AD_Org_ID);
						mInvoiceLine.setC_Charge_ID(C_Charge_ID);
						mInvoiceLine.setM_AttributeSetInstance_ID(0);
						mInvoiceLine.setQtyEntered(Env.ONE);
						mInvoiceLine.setQtyInvoiced(Env.ONE);
						mInvoiceLine.setLine(LineNo);
						mInvoiceLine.setPriceActual(finalPayAmt); //grossGCAmt
						mInvoiceLine.setPriceEntered(finalPayAmt); //grossGCAmt
						mInvoiceLine.setPriceLimit(finalPayAmt); //grossGCAmt
						mInvoiceLine.setC_Tax_ID(1000001);
						mInvoiceLine.setDescription("Gross GC Amount");

						mInvoiceLine.setTDSexempted(true);
						mInvoiceLine.setVDSexempted(true);

						isSave_mInoutLineLine = mInvoiceLine.save();
						if (!isSave_mInoutLineLine) {
							// info=info+"\n<font color=red size=3>Error : Shipment Line of
							// :"+mInout.getDocumentNo()+" Not Saved.\n";
							isCommit = false;
						} else {
							LineNo += 10;
							createdLine += 1;
						}
						// }
						// }

					}

					/*
					if (minvoiceId > 0 && isCommit && IFTPaidAmt.compareTo(Env.ZERO) == 1) {
						int LineNo = 10;
						int createdLine = 0;
						MInvoiceLine mInvoiceLine = null;
						boolean isSave_mInoutLineLine = false;
						mInvoiceLine = new MInvoiceLine(mInvoice1);

						mInvoiceLine.setAD_Org_ID(AD_Org_ID);
						mInvoiceLine.setC_Charge_ID(C_Charge_ID);
						mInvoiceLine.setM_AttributeSetInstance_ID(0);
						mInvoiceLine.setQtyEntered(Env.ONE);
						mInvoiceLine.setQtyInvoiced(Env.ONE);
						mInvoiceLine.setLine(LineNo);
						mInvoiceLine.setPriceActual(IFTPaidAmt);
						mInvoiceLine.setPriceEntered(IFTPaidAmt);
						mInvoiceLine.setPriceLimit(IFTPaidAmt);
						mInvoiceLine.setC_Tax_ID(1000001);
						mInvoiceLine.setDescription("IFT");

						mInvoiceLine.setTDSexempted(true);
						mInvoiceLine.setVDSexempted(true);

						isSave_mInoutLineLine = mInvoiceLine.save();
						if (!isSave_mInoutLineLine) {
							// info=info+"\n<font color=red size=3>Error : Shipment Line of
							// :"+mInout.getDocumentNo()+" Not Saved.\n";
							isCommit = false;
						} else {
							LineNo += 10;
							createdLine += 1;
						}
						// }
						// }

					}
					*/

					if (mInvoice1.get_ID() > 0 && isCommit) {

						mInvoice1.setDocAction(mInvoice1.DOCACTION_Complete);
						boolean isProcessed = false;
						isProcessed = mInvoice1.processIt(mInvoice1.DOCACTION_Complete);
						if (isProcessed) {
							mInvoice1.setDocStatus("CO");
							if (!mInvoice1.save()) {
								info = info + "<br>"
										+ "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n" + ""
										+ "The reason May be:" + Msg.translate(ctx, mInvoice1.getProcessMsg())
										+ "\n Please Contact System Admin\n";
								isCommit = false;
							} else {
								info = info+"\nAP Invoice :" + mInvoice1.getDocumentNo();
								invDocNo = invDocNo+","+mInvoice2.getDocumentNo();
							}

						} else {
							isCommit = false;
						}

					}

					if(isCommit) {
					// ========+++Allocation					
						BigDecimal allocAmt = mInvoice1.getGrandTotal().min(mInvoice2.getGrandTotal());
						allocAmt=allocAmt.abs();				
						
						MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
						alloc.setAD_Org_ID(AD_Org_ID);
						alloc.setC_Currency_ID(322); //BDT
						alloc.setDateAcct(DateTrx);
						alloc.setDateTrx(DateTrx);
						boolean isAllocSave=alloc.save();
						if(!isAllocSave){
							
							info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
							isCommit=false;
						}else {
							//========AP
							MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
							aLine.setAD_Org_ID(AD_Org_ID);
							aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
							aLine.setC_BPartner_ID(mInvoice1.getC_BPartner_ID());
							aLine.setC_Invoice_ID(mInvoice1.getC_Invoice_ID());
							aLine.setDateTrx(DateTrx);							
							aLine.setAmount(allocAmt.negate());
	
							if(!aLine.save()){
								info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+mInvoice1.getDocumentNo()+"</font>";
								isCommit=false;
							}
							else {
								
								//========AR
								aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
								aLine.setAD_Org_ID(AD_Org_ID);
								aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
								aLine.setC_BPartner_ID(mInvoice2.getC_BPartner_ID());
								aLine.setC_Invoice_ID(mInvoice2.getC_Invoice_ID());
								aLine.setDateTrx(DateTrx);							
								aLine.setAmount(allocAmt);
	
								if(!aLine.save()){
									info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+mInvoice2.getDocumentNo()+"</font>";
									isCommit=false;
								}
							}
						}
						
						if(alloc != null && isCommit) {
							
							String docstatus=alloc.completeIt();
							if(docstatus.equals(alloc.DOCSTATUS_Completed)){
								alloc.setDocStatus(docstatus);
								if(!alloc.save()){
									info=info+"Allocation header not saved";
									isCommit=false;
								}else {
									info=info+"\nAllocation: "+alloc.getDocumentNo();
								}
							}
							else{
								info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
								isCommit=false;
							}
						}
					}
					//=============entry into batchline

					if (isCommit) {

						
						boolean isGccreated = createGC( mInvoice1.get_ID(),M_Batch_ID ,DateTrx);

						if(isGccreated) {
							batch.setTotalAmt(finalGCAmount);
							if (!batch.save()) {
								isCommit = false;
								System.out.println("GC info not saved in batch");
								info = info + " GC info not saved batch ";
							}
						}else {
							isCommit = false;
							System.out.println("GC info not saved in batch");
							info = info + " GC info not saved batch ";
						}							
					}
				}

				// ==============================
				//for sms
				if(isCommit) {
					//send sms
					CBFSendSMS cbfsms = new CBFSendSMS();
					boolean iscommit = cbfsms.CBFSMS(get_TrxName(),DateTrx,M_Batch_ID, invDocNo
							,Env.ZERO,Env.ZERO,Env.ZERO,Env.ZERO,Env.ZERO,finalGCAmount							
							,null);	
					
					if (!iscommit) {
						isCommit = false;
						info = " SMS not send.\n";
					}
				}
				//end
				
				// =============commit
				if (isCommit) {
					trx.commit();
					isSave = true;
				} else {
					info = "<font color=red>Error : Invoice Not Saved.Plese Give entry Again.</font>" + "<br>" + info;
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
			info = "<font color=red>Error : invoice Not Saved.Plese Give entry Again.</font>";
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
		// }//sufficient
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
				return;
			} else {
				// error
			}
		}

		// ==================
		 
			if (((String) name).equals("AD_Org_ID")) {
				if (value != null) {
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

				m_C_BPartner_ID = 0;
				bpartnerSearch.setValue(null);

				M_Batch_ID = 0;
				BatchField.removeAllItems();
				saveList.clear();

				createMainPanel();
				enableOK();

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
					} else {
						addbtn.setEnabled(false);
						addproductSearch.setValue(null);
						add_M_Product_ID = 0;
						FDialog.error(m_WindowNo, "Error", "Enter product from selected Batch");
					}

				}
			}

			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			} else {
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
				 * 
				 * if(subStr2IntVal == 999) {
				 */
				paddingString = "333";
				newProductName = subStr1 + paddingString + subStr3;
				/*
				 * } else if(subStr2IntVal > 22) { paddingString="444";
				 * newProductName=subStr1+paddingString+subStr3; } else {
				 * newProductName="youngBird"; }
				 */
				/**
				 * Rifat Blocked Dec 13 2014
				 *
				 * if(subStr2IntVal > 23) { paddingString="333";
				 * newProductName=subStr1+paddingString+subStr3; } else {
				 * newProductName="youngBird"; }
				 */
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

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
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
		saveList.clear();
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
			FDialog.error(m_WindowNo, form, "No Close Batch Found");
			isEntered = false;
			return;

		}

	}

	private KeyNamePair[] getBatch(int m_C_BPartner_ID) {

		String sql = "" + "SELECT b.M_Batch_ID,b.Value "// ||'-' ||bp.name||'-'|| b.district ||'-'||b.line|| '[' ||
														// split_part(b.startdate::text,' ',1)||']' ) as value "
				+ "   FROM  M_Batch  b" + " join C_BPartner bp on(bp.C_BPartner_ID =b.C_BPartner_ID) "
				+ "WHERE b.C_BPartner_ID=" + m_C_BPartner_ID + " AND b.isclosed ='Y' "
				// + " and NOT Exists(select 1 from m_batchline where moveproducttype='GC' and
				// isactive='Y' and m_batch_ID = "
				// + "b.M_Batch_ID ) " +
				// ""
				/*
				 * +
				 * " and b.M_Batch_ID not in( select  m_batch_id from c_invoice where   m_batch_ID =b.M_Batch_ID and "
				 * + //>0 and " + " docstatus ='CO' ) "
				 */
				+ " ORDER BY b.Value"; // 17 June 09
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

	public ArrayList getotherProductList(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				/*
				 * "	SELECT coalesce(sum(movementqty),0), max(s.moveproducttype)"
				 * +"	FROM M_BatchLine s  "
				 * +"	join M_Batch batch on(s.M_Batch_ID = batch.M_Batch_ID) " +
				 * " AND s.AD_Client_ID = "+AD_Client_ID +"	AND s.M_Batch_ID = "+M_Batch_ID
				 * +"	group by s.moveproducttype "
				 * " SELECT coalesce(sum(movementqty),0), max(s.moveproducttype)  " +
				 * " FROM M_BatchLine s " +
				 * " join M_Batch batch on(s.M_Batch_ID = batch.M_Batch_ID) " +
				 * " AND s.AD_Client_ID =  " + AD_Client_ID+ " AND s.M_Batch_ID = " +M_Batch_ID+
				 * // " AND moveproducttype not in ('Bird', 'Feed') "
				 * " AND moveproducttype not in ('Bird' ) " +" group by moveproducttype "//,
				 * s.M_Product_ID "
				 */

				/*
				 * " select max(ln.M_Product_ID), sum(ln.movementqty) ,max(p.value) ,max( pc.m_product_category_id) from "
				 * + " m_productionline ln " +
				 * " join m_productionplan plan on(plan.m_productionplan_ID = ln.m_productionplan_ID) "
				 * + " join m_production pr on(pr.m_production_ID =plan.m_production_ID) " +
				 * " INNER JOIN M_Product p ON (ln.M_Product_ID=p.M_Product_ID) " +
				 * " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id  AND pc.m_product_category_parent_id !=1000058)  "
				 * + " where pr.M_Batch_ID =   " + M_Batch_ID+ " and ln.movementqty < 0 " +
				 * " group by ln.M_Product_ID " + " order by ln.M_Product_ID " );
				 * 
				 */

				"select  max(bl.M_Product_ID) ,sum(bl.movementqty) ,max(p.value) ,max( pc.m_product_category_id)  from "
						+ "		m_batch b " + "		join m_batchline bl on(b.m_batch_ID = bl.m_batch_ID) " +

						" INNER JOIN M_Product p ON (bl.M_Product_ID=p.M_Product_ID) "
						+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id  "
						// + "AND pc.m_product_category_parent_id !=1000058"
						+ ")  " +
						// " and bl.moveproducttype in('Feed','Medicine','Vaccine','Chemical')
						// "+//,'Bird')\n" +
						"		where b.m_batch_ID = " + M_Batch_ID
						+ "		and bl.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove','Challan' ) "
						+ // ,'Bird')\n"
						// +
						// " group by bl.moveproducttype, bl.M_Product_ID "
						"		group by  bl.M_Product_ID,p.value " + "   order by p.value ");// bl.M_Product_ID " );

	//	System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));// .negate());
				line.add(rs.getString(3));
				line.add(rs.getInt(4));
				// line.add(0);

				data.add(line);

				// productIDList.add(""+rs.getInt(3));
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
	// end

	private BigDecimal getMortalityQty() {

		BigDecimal qty = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(" select coalesce(sum(MortalityQty),0) from M_BatchLine where M_Batch_ID ='" + M_Batch_ID + "'"
				+ " and moveproducttype = 'Bird' ");

	//	System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qty == null) {
			qty = Env.ZERO;
		}
		return qty;
	}

	private BigDecimal getShortageQty() {

		BigDecimal qty = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(" select coalesce(sum(shortageqty),0) from M_BatchLine where M_Batch_ID ='" + M_Batch_ID + "'"
				+ " and moveproducttype = 'Bird' ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qty == null) {
			qty = Env.ZERO;
		}
		return qty;
	}

	private BigDecimal getExcessQty() {

		BigDecimal qty = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(" select coalesce(sum(excessqty),0) from M_BatchLine where M_Batch_ID ='" + M_Batch_ID + "'"
				+ " and moveproducttype = 'Bird' ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (qty == null) {
			qty = Env.ZERO;
		}
		return qty;
	}

	//renamed 13feb2024 for inter-company issue
	private BigDecimal getavgSellingPrice_old() {

		BigDecimal price = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		// sql.append(" select coalesce(avg(price),0) from M_BatchLine where M_Batch_ID
		// ='" + M_Batch_ID + "'"
		// + " and moveproducttype= 'Sale' ");
//					select coalesce(max(price),0) from M_BatchLine where M_Batch_ID ='"+M_Batch_ID+"' "

		sql.append(" select coalesce(sum(price),0), coalesce(sum(sold_qty),0), coalesce( sum(price*sold_qty) ,0)  "
				+ " from M_BatchLine where M_Batch_ID ='" + M_Batch_ID + "'" + " and moveproducttype= 'Sale'  ");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				// price = rs.getBigDecimal(1);

				BigDecimal totalSalePrice = rs.getBigDecimal(1);
				BigDecimal totalSaleQty = rs.getBigDecimal(2);

				BigDecimal totalSaleAmount = rs.getBigDecimal(3);

				if (totalSaleQty.compareTo(Env.ZERO) == 1) {
					price = (totalSaleAmount.divide(totalSaleQty, 10, BigDecimal.ROUND_HALF_EVEN)).setScale(5,
							BigDecimal.ROUND_HALF_EVEN);
				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if (price == null) {
			price = Env.ZERO;
		}
		return price;
	}

	private BigDecimal getavgWeightfrombatch() {

		BigDecimal avgWeight = Env.ZERO;
		BigDecimal count = Env.ZERO;
		BigDecimal sumWeight = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append( /*
					 * " select convertqty ,averageweight " +
					 * " from M_BatchLine where M_Batch_ID ='"+M_Batch_ID+"' " +
					 * " and moveproducttype ='Meat' "
					 */

				"  select coalesce(sum(averageweight) ,0), coalesce(sum(convertqty),0) from M_BatchLine where M_Batch_ID " + " =  " + M_Batch_ID
						+ "  and moveproducttype ='Meat' " + "");

		//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				BigDecimal convertqty = rs.getBigDecimal(2);
				BigDecimal averageweight = rs.getBigDecimal(1);

				convertQty = convertQty.add(rs.getBigDecimal(2));

				if (convertqty.compareTo(Env.ZERO) == 1 && averageweight.compareTo(Env.ZERO) == 1) {

					avgWeight = averageweight.divide(convertqty, 2, BigDecimal.ROUND_HALF_EVEN);
					// sumWeight=sumWeight.add(weight);
					// count=count.add(Env.ONE);

				}

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		// avgWeight = sumWeight.divide(count,2,BigDecimal.ROUND_FLOOR);
		return avgWeight;
	}

	private int getbranch(int bp_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int Org_ID = 0;

		sql.append("select l.AD_Org_ID, l.branch from  " + " t_cbfline l "
				+ " join t_cbflinebp lbp on(lbp.t_cbfline_ID= l.t_cbfline_ID)  " + " where lbp.C_Bpartner_ID =   "
				+ bp_ID);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Org_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return Org_ID;
	}

//---------------- 06 may 2023
	/**
	 * Computes the Avg. Sales Price -> Regression amount (was a hardcoded 23-band if/else-if
	 * ladder, then a T_GCRegressionBand table lookup) - used only when the resolved
	 * T_GC_structure row has regressionequation='Y'. Now computed directly from that same
	 * structure row's own price fields, continuous from the lower bound of its Average Price
	 * band - the same shape as the standard+variance formula's own price variance term:
	 *
	 *   regressionAmt = (price - AveragePriceFrom) / PriceVariation * PriceCommission
	 *
	 * stdPrice/priceVariationStep/priceVariationAmt are AveragePriceFrom/PriceVariation/
	 * PriceCommission as loaded by loadGCConstants() - AveragePriceTo is not used here.
	 */
	private BigDecimal getregressionAmt(BigDecimal price) {

		regressionAmt = Env.ZERO;

		if (price == null) {
			return regressionAmt;
		}

		regressionAmt = calculatePriceVariance(
		        selling_price,
		        stdPriceFrom,
		        stdPriceTo,
		        priceVariationStep,
		        priceVariationAmt
		); 
				
				//variance(price.subtract(stdPriceFrom), priceVariationStep, priceVariationAmt);

		regressionAmt = regressionAmt.setScale(0, BigDecimal.ROUND_CEILING);
		
		regressionAmt = stdGCPerKG.add(regressionAmt);
		
		System.out.println("regressionAmt: " + regressionAmt);

		return regressionAmt;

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

	private void adddisplay1() {

		productRow = productRows.newRow();

		Label t = new Label("Bird");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px");

		MProduct prod = new MProduct(Env.getCtx(), Bird_Product_ID, get_TrxName());
		t = new Label(prod.getValue());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Movement Qty");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		birdQty = birdQty.setScale(5, BigDecimal.ROUND_HALF_EVEN);
		t = new Label(birdQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Transit Mortality");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px");

		t = new Label(transitMortalityQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Mortality");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px");

		t = new Label(MortalityQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();

		prod = new MProduct(Env.getCtx(), Meat_Product_ID, get_TrxName());
		t = new Label("Meat Product");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(prod.getValue());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Total MeatQty");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(meatqty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Convert Qty");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(convertQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Avg. Sales Price");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(selling_price.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();

		t = new Label("Total Feed Conusmption");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(feedConsumedQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Average Weight");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(avgWeight.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Actual Weight");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(ActualWeight.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		// Livability = ((birdMove - totalMortality)/birdMove)*100

		t = new Label("Livability");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(Livability.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();

		t = new Label("Standard Weight");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(StandardWeight.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("FCR");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(FCR.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("cFCR");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
		
		t = new Label(cFCR.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Regression");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(regressionAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();

		t = new Label("Growing Charge tk./Kg");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(growingCharge.toString());
		productRow.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight: bold");

		if (finalgrowingCharge != null
				// && growingCharge.compareTo(Env.ZERO) == 1
				&& finalgrowingCharge.compareTo(Env.ZERO)  == 1) {
			//finalgrowingCharge = minimumGCCharge;

			t = new Label("Final Growing Charge tk./Kg");
			productRow.appendCellChild(t, 2);
			t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

			t = new Label(finalgrowingCharge.toString());
			productRow.appendCellChild(t.rightAlign(), 2);
			t.setStyle("font-weight: bold");

			t = new Label("");
			productRow.appendCellChild(t, 8);

		} else {
			//finalgrowingCharge = growingCharge;

			t = new Label("");
			productRow.appendCellChild(t, 12);

		}

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #EBF5FB");

		t = new Label("Gross GC Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(grossGCAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight: bold");

		t = new Label("");
		productRow.appendCellChild(t, 12);

	}
	
	private void addDiductionPanel1() {

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #A2D9CE ");

		Label t = new Label("Antibiotic Cost");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(AntibioticsCost.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Shortage Bird");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Less Shortage Bird Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("IFT");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(IFTPaidAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #A2D9CE ");

		t = new Label("Shortage Feed");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageFeedQty.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Feed Rate");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageFeedPrice.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("Less Shortage Feed Amount");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");

		t = new Label(shortageFeedAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);

		t = new Label("");
		productRow.appendCellChild(t, 4);

		productRow = productRows.newRow();
		productRow.setStyle("background-color: #EBF5FB");

		t = new Label("Deduction");
		productRow.appendCellChild(t, 2);
		t.setStyle("font-weight: bold;color:#666699;padding-left: 10px;");
				
		t = new Label(totalDeductionAmt.toString());
		productRow.appendCellChild(t.rightAlign(), 2);
		t.setStyle("font-weight: bold;");

		t = new Label("");
		productRow.appendCellChild(t, 12);

	}
	
	

	private boolean createGC(int inv_ID, int m_Batch_ID, Timestamp DateTrx) {
		
		boolean  isCommit = true;
		
		//Avg. Sales Price	
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Average Sales Price");	
			batchln.setTotalAmt(selling_price);		
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Total Feed Conusmption
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Total Feed Conusmption");	
			batchln.setMovementQty(feedConsumedQty);		
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Average Weight
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Average Weight");	
			batchln.setaverageweight(avgWeight);		
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Actual Weight
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Actual Weight");	
			batchln.setaverageweight(ActualWeight);		
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Livability
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Livability");	
			batchln.setTotalAmt(Livability);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Standard Weight
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Standard Weight");	
			batchln.setTotalAmt(StandardWeight);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//FCR
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("FCR");	
			batchln.setTotalAmt(FCR);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//cFCR
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("cFCR");	
			batchln.setTotalAmt(cFCR);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Regression
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Regression");	
			batchln.setTotalAmt(regressionAmt);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Growing Charge tk./Kg
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Growing Charge tk./Kg");	
			batchln.setTotalAmt(growingCharge);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
				
		//Final Growing Charge tk./Kg
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Final Growing Charge tk./Kg");	
			batchln.setTotalAmt(finalgrowingCharge);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
	
		//Gross GC Amount
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Gross GC Amount");	
			batchln.setTotalAmt(grossGCAmt);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Antibiotic Cost
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Antibiotic Cost");	
			batchln.setTotalAmt(AntibioticsCost);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		
		//Less Shortage Bird Amount
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Less Shortage Bird Amount");	
			batchln.setTotalAmt(shortageAmt);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Less Shortage Feed Amount
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Less Shortage Feed Amount");	
			batchln.setTotalAmt(shortageFeedAmt);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//Deduction
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("Deduction");	
			batchln.setTotalAmt(totalDeductionAmt);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//GC Amount
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("GC Amount");	
			batchln.setTotalAmt(finalGCAmount);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		
		//constant1
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("constant1");	
			batchln.setTotalAmt(constant1);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//constant2
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("constant2");	
			batchln.setTotalAmt(constant2);	
			
			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}
		
		//constant3
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);
			
			batchln.setGCType("constant3");
			batchln.setTotalAmt(constant3);

			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}

		//UseRegression - which GC formula produced this closing (1 = regression/cFCR, 0 = standard+variance)
		if(isCommit) {
			X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
			batchln.setM_Batch_ID(m_Batch_ID);
			batchln.setDescription("C_Invoice_ID:" +inv_ID);
			batchln.setMoveProductType("GC");
			batchln.setMovementDate(DateTrx);

			batchln.setGCType("UseRegression");
			batchln.setTotalAmt("Y".equals(useRegression) ? Env.ONE : Env.ZERO);

			if(!batchln.save()) {
				isCommit = false;
				System.out.println("GC info not saved batchline");
				info = info + " GC info not saved batchline ";
			}
		}

		//Standard+variance scheme breakdown (only meaningful when UseRegression = 'N')
		if(isCommit && !"Y".equals(useRegression)) {

			String[] varianceTypes = { "Std GC Per KG", "FCR Variance", "Weight Variance", "Mortality Variance", "Price Variance" };
			BigDecimal[] varianceAmts = { stdGCPerKG, fcrVarianceAmt, weightVarianceAmt, mortalityVarianceAmt, priceVarianceAmt };

			for (int i = 0; i < varianceTypes.length && isCommit; i++) {
				X_M_BatchLine batchln = new X_M_BatchLine(Env.getCtx(), 0, get_TrxName());
				batchln.setM_Batch_ID(m_Batch_ID);
				batchln.setDescription("C_Invoice_ID:" +inv_ID);
				batchln.setMoveProductType("GC");
				batchln.setMovementDate(DateTrx);

				batchln.setGCType(varianceTypes[i]);
				batchln.setTotalAmt(varianceAmts[i]);

				if(!batchln.save()) {
					isCommit = false;
					System.out.println("GC info not saved batchline");
					info = info + " GC info not saved batchline ";
				}
			}
		}

		//========================================

		return isCommit;
	}

	/*
	 * by ayesha @13feb2024
	 * # Pick challan record having order ref.
	 * # Exclude BP group 'KFG Organization' like 'Slaughtering Plant - Ausnara (KFIL)' and trading 
	 * # After that if no price found then pick price using existing BID 
	 * # if challan not exists then old way 
	 */

	private BigDecimal getSellingPrice() {

		BigDecimal price = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		 /* 
		  * # Pick challan record having order ref.
		  * # Exclude BP group 'KFG Organization' like 'Slaughtering Plant - Ausnara (KFIL)' and trading
		  */ 
		sql = new StringBuffer("");
		sql.append("SELECT "
				+ "    sum(mb.price * mb.sold_qty) "
				+ "    ,sum(mb.sold_qty) "
				+ "    ,coalesce (CASE WHEN sum(mb.sold_qty) > 0 THEN "
				+ "        round( (sum(mb.price * mb.sold_qty) / sum(mb.sold_qty)),2) "
				+ "    ELSE "
				+ "        0 "
				+ "    end,0) selling_price "
				+ "FROM "
				+ "    m_batchline mb "
				+ "    JOIN c_bpartner cb ON (cb.c_bpartner_id = mb.c_bpartner_id) "
				+ "WHERE "
				+ "    m_batch_id = "+M_Batch_ID+" "
				+ "    AND mb.moveproducttype = 'Challan' "
				+ "    AND mb.c_order_id > 0 "
				+ "    AND C_BP_Group_ID != 1000083");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				price = rs.getBigDecimal(3);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		if (price.compareTo(Env.ZERO) <= 0){
			price = Env.ZERO;
			
			sql = new StringBuffer("");
			sql.append("SELECT "
					+ "    sum(mb2.approvedrate * mb.sold_qty) "
					+ "    ,sum(mb.sold_qty) "
					+ "    ,coalesce (CASE WHEN sum(mb.sold_qty) > 0 THEN "
					+ "        round( (sum(mb2.approvedrate * mb.sold_qty) / sum(mb.sold_qty)),2) "
					+ "    ELSE "
					+ "        0 "
					+ "    end,0) selling_price "
					+ "FROM "
					+ "    m_batchline mb "
					+ "    JOIN m_bid mb2 on (mb2.m_bid_id = mb.m_bid_id) "
					+ "WHERE "
					+ "    m_batch_id = "+M_Batch_ID+" "
					+ "    AND mb.moveproducttype = 'Challan'");

			log.fine("InvSQL=" + sql.toString());
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					price = rs.getBigDecimal(3);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}			
		}
		
		//===== if challan not exists then old way from Sale record
		if (price.compareTo(Env.ZERO) <= 0){
				price = Env.ZERO;
				
			sql = new StringBuffer("");
			sql.append(" select coalesce(sum(price),0), coalesce(sum(sold_qty),0), coalesce( sum(price*sold_qty) ,0)  "
					+ " from M_BatchLine where M_Batch_ID ='" + M_Batch_ID + "'" + " and moveproducttype= 'Sale'  ");
		
			log.fine("InvSQL=" + sql.toString());
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {		
					BigDecimal totalSalePrice = rs.getBigDecimal(1);
					BigDecimal totalSaleQty = rs.getBigDecimal(2);		
					BigDecimal totalSaleAmount = rs.getBigDecimal(3);
		
					if (totalSaleQty.compareTo(Env.ZERO) == 1) {
						price = (totalSaleAmount.divide(totalSaleQty, 10, BigDecimal.ROUND_HALF_EVEN)).setScale(5,
								BigDecimal.ROUND_HALF_EVEN);
					}
		
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
			
		if (price == null)			
			price = Env.ZERO;
		
		return price;
	}
	//end
	
	private static BigDecimal calculatePriceVariance(
	        BigDecimal sellingPrice,
	        BigDecimal priceFrom,
	        BigDecimal priceTo,
	        BigDecimal variationStep,
	        BigDecimal variationAmt) {

	    if (sellingPrice == null
	            || priceFrom == null
	            || priceTo == null
	            || variationStep == null
	            || variationAmt == null
	            || variationStep.compareTo(Env.ZERO) == 0) {
	        return Env.ZERO;
	    }

	    BigDecimal delta;

	    if (sellingPrice.compareTo(priceFrom) < 0) {
	        // Below target range
	        delta = sellingPrice.subtract(priceFrom);

	    } else if (sellingPrice.compareTo(priceTo) > 0) {
	        // Above target range
	        delta = sellingPrice.subtract(priceTo);

	    } else {
	        // Inside target range
	        return Env.ZERO;
	    }

	    return delta
	            .divide(variationStep, 10, BigDecimal.ROUND_HALF_EVEN)
	            .multiply(variationAmt)
	            .setScale(5, BigDecimal.ROUND_HALF_EVEN);
	}
	
	//
	private BigDecimal getConsideredMortalityPct(BigDecimal mortalityPct, BigDecimal stdMortalityPct) {

		if (mortalityPct == null || stdMortalityPct == null) {
			return BigDecimal.ZERO;
		}

		BigDecimal integerPart = mortalityPct.setScale(0, RoundingMode.FLOOR);

		// Below standard: move to the next whole-number point
		if (mortalityPct.compareTo(stdMortalityPct) < 0) {
			return integerPart.add(BigDecimal.ONE);
		}

		// At or above standard: keep the whole-number point
		return integerPart;
	}
	
}