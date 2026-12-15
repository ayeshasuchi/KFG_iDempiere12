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
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
import org.sysnova.model.CBFFeedScheduleQty;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.sysnova.model.KfgDiscountCalc;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MBPartner;
import org.compiere.model.MColumn;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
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
import org.compiere.model.X_AD_User;
import org.compiere.model.X_C_ElementValue;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.sysnova.model.X_T_Requisition;
import org.sysnova.model.X_T_RequisitionLine;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;
import org.compiere.util.Trx;
import org.sysnova.model.MHREmployee;
import org.sysnova.webui.factory.CBFSalesOrderForm;
import org.sysnova.webui.factory.SundrySales;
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

public class WCBFCreateBatchForm extends CBFSalesOrderForm implements IFormController, EventListener<Event>, ValueChangeListener {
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
	private static CLogger log = CLogger.getCLogger(WCBFCreateBatchForm.class);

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
	private Label activityLabel = new Label(); // 09 Oct 13
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label descLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	// String trxName=Trx.createTrxName("KAgntsundrySalesbyShusmita"); // 16 Nov 13
	String trxName = "KAgntsundrySalesbyShusmita"; // 16 Nov 13
	Boolean isSaveAll = true; // 16 Nov 13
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
	/** Line Counter */
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList m_SalesQtyList = new ArrayList();
	// private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	// private ArrayList<Textbox> m_SalesPriceList = new ArrayList<Textbox>();
	private ArrayList m_SalesPriceList = new ArrayList();

	private String info = "";

	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox activityField = new Listbox(); // 09 Oct 13
	private WSearchEditor bpartnerSearch = null;
	private Listbox priceListField = new Listbox(); // 06 Aug 09

	ArrayList productList = new ArrayList();
	
	ArrayList saveList = new ArrayList();
	ArrayList TechnicalOfficerist = new ArrayList();

	// Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;
	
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
	/////////////////////////////////////////////////////////////

	BigDecimal markupValueforchicken = new BigDecimal(.15);
	BigDecimal markupValuefortray = new BigDecimal(.10);
	
	
	//=====Ayesha
	private Label BatchLabel = new Label("Batch");
	private Listbox BatchField = new Listbox();
	int M_Batch_ID=0;
	int m_farmer_ID=0;
	private WSearchEditor bpartnerSearch1 = null;
	private Label farmerLabel = new Label("Farmer");
	private ArrayList<Integer> MBatchLineList = new ArrayList<Integer>();
		
	private Label BirdQtyLabel = new Label("Bird Qty");
	protected WNumberEditor birdQtyField = null;
	private ArrayList m_BirdQtyList = new ArrayList();
	
	Button showEmptyFarmerButton = new Button("Show All Empty Farmer List");
	protected Label dateFromLabel = new Label("Start Date");
	protected WDateEditor dateFromField = new WDateEditor("DateFrom", false, false, true, Msg.translate(Env.getCtx(), "DateFrom"));
	protected Label dateToLabel = new Label("End Date");
	protected WDateEditor dateToField = new WDateEditor("DateTo", false, false, true, Msg.translate(Env.getCtx(), "DateTo"));
	
	private Label BranchLabel = new Label("Branch");
	private Textbox BranchField = new Textbox(); 
	
	private ArrayList m_bplist = new ArrayList();
	
	Button AddFarmerButton = new Button("Add Farmer");
	
	private ArrayList m_StartDateList = new ArrayList();
	private ArrayList m_EndDateList = new ArrayList();

	int cnt =0;
	
	/////////////////
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	
	private HashMap shedsizeData = new HashMap();
	
	//========== No. of bird placable 
	private BigDecimal minRange = new BigDecimal(1.1);
	private BigDecimal maxRange = new BigDecimal(1.5);
	private HashMap whMapData = new HashMap();
	
	private String cbf_chickCode = "399000";
	private int cbf_chick_ID  =0;
	CBFFeedScheduleQty feedScheduleMethod = null; //@12jul2026@ resolves batch-opening feed(s) from T_CBFFeedSchedule
	private Label scheduleLabel = new Label("Feed Schedule"); //@14jul2026@
	private Listbox scheduleField = new Listbox(); //@14jul2026@
	private int selectedScheduleID = 0; //@14jul2026@
	//////////////////
	
	public WCBFCreateBatchForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();			
			int StatusID = getStatusID();			
			createSelectionPanel();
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

		// BPartner		
		int AD_Column_ID = 2893;
		MLookup lookupbp = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), 
				AD_Column_ID, DisplayType.Search, Env.getLanguage(Env.getCtx()), 
				"C_BPartner_ID", 0, true, 
				" C_BPartner.IsActive='Y' "
				//+ " AND C_BPartner.value like 'cbf%' "
				+ " AND exists(select 1 from T_Cbflinebp "
				+ " where c_bpartner_id = C_BPartner.C_BPartner_ID ) " 
				);
		
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupbp);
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
		
		feedScheduleMethod = new CBFFeedScheduleQty(); //@12jul2026@
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Organization");  
		orgLabel.setTooltiptext(versionNo);  
		bpartnerLabel.setValue("Bussiness Partner");
		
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

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 4);
		ZKUpdateUtil.setHflex(orgField.getComponent(), "true");
		
		row1.appendCellChild(dateFromLabel, 1);
		row1.appendCellChild(dateFromField.getComponent(), 3);
								
		row1.appendCellChild(showEmptyFarmerButton,3);
		showEmptyFarmerButton.addActionListener(this);
		
		row1 = rows.newRow();
		row1.appendCellChild(bpartnerLabel, 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 4);

		row1.appendCellChild(AddFarmerButton,7);
		AddFarmerButton.addActionListener(this);

		row1 = rows.newRow(); //@14jul2026@
		row1.appendCellChild(scheduleLabel, 1);
		row1.appendCellChild(scheduleField, 4);
		populateScheduleField();
		scheduleField.addActionListener(this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/**
	 * Populate the Feed Schedule dropdown from T_CBFFeedSchedule (latest ValidFrom first) and
	 * default-select the latest one. @14jul2026@
	 */
	private void populateScheduleField() {

		scheduleField.setRows(1);
		scheduleField.setMold("select");

		java.util.List<KeyNamePair> schedules = feedScheduleMethod.getSchedules(get_TrxName());
		for (KeyNamePair schedule : schedules) {
			scheduleField.appendItem(schedule.getName(), schedule);
		}

		if (!schedules.isEmpty()) {
			scheduleField.setSelectedIndex(0); //latest ValidFrom
			selectedScheduleID = schedules.get(0).getKey();
		}
	} // populateScheduleField

	/**
	 * Recompute and redisplay the batch-opening feed qty (against the currently selected
	 * schedule) for every farmer/batch row already added to the panel, so changing the Feed
	 * Schedule updates rows that were entered before the change, not just new ones. @14jul2026@
	 */
	private void refreshBatchOpeningFeedQtyForAllRows() {
		for (int i = 0; i < saveList.size(); i++) {
			Vector productLine = (Vector) saveList.get(i);
			WNumberEditor BirdQtyBox = (WNumberEditor) productLine.get(21);
			BigDecimal requestBirdQty = (BigDecimal) BirdQtyBox.getValue();
			if (requestBirdQty == null)
				requestBirdQty = Env.ZERO;
			BigDecimal batchOpeningFeedQty = feedScheduleMethod.getBatchOpeningFeedQty(get_TrxName(), requestBirdQty, selectedScheduleID);
			if (batchOpeningFeedQty == null)
				batchOpeningFeedQty = Env.ZERO;
			WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(24);
			feedQtyBox.setValue("" + batchOpeningFeedQty);
		}
	} // refreshBatchOpeningFeedQtyForAllRows

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ " ORDER BY Value";// 17 June 09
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
		m_SalesPriceList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();
		MBatchLineList.clear();
		
		m_BirdQtyList.clear();
		m_bplist.clear();
		m_StartDateList.clear();
		m_EndDateList.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		grpSelectProd.setStyle("height:50%; width:100%;position:absolute; overflow:auto");

		form.appendChild(confirmPanel);
		confirmPanel.setStyle("top:52%;right:4%");
		//form.appendChild(statusBar);
		form.setBorder("normal");

		Caption title = new Caption("BP In Location");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 ) {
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
		
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		
		//productList.clear();
		//productList = 
		saveList.clear();
		m_selectionList.clear();
		TechnicalOfficerist.clear();
		
		if (productList != null && productList.size() > 0) {
			productColRow = productRows1.newRow();

			Label t = new Label("Delete");
			productColRow.appendCellChild(t, 1);

			t = new Label("Farmer");
			productColRow.appendCellChild(t, 3);
			
			t = new Label("Branch");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Last Batch");
			productColRow.appendCellChild(t, 2);
						
			t = new Label("New Batch");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Technical Officer");
			//productColRow.appendCellChild(t, 2);
			
			t = new Label("Batch Start Date");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Batch End Date");
			//productColRow.appendCellChild(t, 2);
			
			t = new Label("Standard GC Cost");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("Standard GC Charge");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward1");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward2");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward3");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward4");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("penalty1");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("penalty2");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("penalty3");
			//productColRow.appendCellChild(t, 1);
						
			t = new Label("Farmer Shed");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Shed Size (Sq. Ft.)");
			productColRow.appendCellChild(t, 2);
						
			t = new Label("No. of Bird Placable");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("No. of Bird");
			productColRow.appendCellChild(t,2);
			
			t = new Label("Feed Qty");
			productColRow.appendCellChild(t,2);
			
			t = new Label("Rearing Period");
			productColRow.appendCellChild(t,2);
			
			
			
			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:33px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end
						
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:80%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
//			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				//addProductLine(productLine, i);
				
				addDisplay(productLine, i);
			
			}
			log.fine("#" + productList.size());
		}
	} // addBOMLines

	private ArrayList getMeatfromBatch(int m_Batch_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append("select max(ln.M_Product_ID) , coalesce(sum(ln.QtyOnHand),0), max(ln.M_BatchLine_ID)" + 
				" from M_BatchLine ln " + 
				" join M_Batch b on(b.M_Batch_ID = ln.M_Batch_ID) " + 
				" where b.M_Batch_ID =  " + M_Batch_ID+" and b.AD_Client_ID = "+AD_Client_ID+ " and ln.MoveProductType = 'Meat' "+
				" group by ln.M_Product_ID " + 
				" having sum(ln.QtyOnHand) > 0 ");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false)); // line0-Selection===================0
				//KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));// --product id,name
				line.add(rs.getInt(1)); // ===========line1[product key pair]
				line.add(rs.getString(2)); // ===========line2[available qty]
				line.add("0"); // ===========line3[reserved qty]
				line.add(rs.getInt(3)); // ===========line3[reserved qty]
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

	public ArrayList getProductListWithAttribute(int AD_Org_ID, int M_Locator_ID, int productCategory_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS avlQty , "+ //4
				" sum(coalesce(s.qtyonhand,0)) AS avlQty , " + // 4 01 Dec 13
				" sum (s.qtyonhand) as qtyReseved " + // 5
				" FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " + // AND
																												// pc.m_product_category_parent_id
																												// in
																												// (1000058,1000059))
																												// "+
																												// //Bird,Egg
				" WHERE " + "  s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  pc.m_product_category_id    = " + productCategory_ID
				+ " AND  p.M_Attributeset_id is null " + // ======= Added by Shusmita on 2015-03-09 to filter non
															// attribute product
				" group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 " +
				" having sum (s.qtyonhand) <> 0 " + // 01 dec 13
				" order by max (p.Value)" + "");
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

	public ArrayList getProductListForAllCategory(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name),"
				+ " sum(coalesce(s.qtyonhand,0)) AS avlQty , " + " sum (s.qtyonhand) as qtyReseved "
				+ " FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) "
				+ " WHERE  " + " s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  p.M_Attributeset_id is null " + // ======= Added by
																									// Shusmita on
																									// 2015-03-09 to
																									// filter non
																									// attribute product
				" group by s.M_Product_ID " + " having sum (s.qtyonhand) <> 0 " + " order by max (p.Value)" + "");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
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

	/*
	 * 11 Nov 09
	 */
	public ArrayList getProductListWithOutAttribute(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS avlQty , "+ //4
				" sum(coalesce(s.qtyonhand,0)) AS avlQty , " + // 4 01 Dec 13
				" sum (s.qtyonhand) as qtyReseved " + // 5
				" FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) "
				+ // Feed
				" WHERE   " + " s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  p.isBom='Y'  " + " group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 " +
				" having sum (s.qtyonhand) <> 0 " + // 01 Dec 13
				" order by max (p.Value)" + "");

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

	/**
	 * Add ProductLine to form. Calls addProductLines if added product
	 * 
	 * @param Vector ProductLine
	 * 
	 */
	private void addProductLine(Vector productLine, int i) {
		int productId = 0;
		String availableQty = "";
		String reservedQty = "";
		//KeyNamePair pp = (KeyNamePair) productLine.get(1);
		productId = Integer.valueOf(productLine.get(1)+"").intValue(); //pp.getKey();
		MProduct product = new MProduct(Env.getCtx(), productId, null);
		availableQty = (String) productLine.get(2);
		reservedQty = (String) productLine.get(3);
		int M_BatchLine_ID = Integer.valueOf(productLine.get(4)+"").intValue();
		if (product == null)
			return;
		//addDisplay(product, availableQty, reservedQty, i,M_BatchLine_ID);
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
	String branchname="";
	int Org_ID=0;
	//private void addDisplay(MProduct product, String availableQty, String reservedQty, int i, int M_BatchLine_ID) {
	private void addDisplay(Vector productLine, int i) {

		branchname="";
		Org_ID=0;
		
		int bp_ID = Integer.valueOf(productLine.get(0)+"").intValue();  
		MBPartner bp = new MBPartner(Env.getCtx(), bp_ID, null);
		getbranch(bp_ID);
		int lastBatch_ID = Integer.valueOf(productLine.get(1)+"").intValue();  
		X_M_Batch prevBatch = new X_M_Batch(Env.getCtx(), lastBatch_ID, null);
		
		productRow = productRows.newRow();
		
		boolean selected = true;
		// String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		Label t = new Label(bp.getValue()+"-"+bp.getName());
		productRow.appendCellChild(t,3);
		
		t = new Label(branchname);
		productRow.appendCellChild(t,2);
		
		t = new Label(prevBatch.getValue());
		productRow.appendCellChild(t,2);
		
		String maxSL = getMaxBatchNo(bp_ID);
		int max_slno=0;
		String batchno="";
		try {
			max_slno=Integer.parseInt(maxSL);
			batchno= ""+max_slno;
		}
		catch(Exception e) {
			max_slno=0;
			batchno= ""+max_slno;
		}
		
		//System.out.println("===Max Parent Batch Code : "+maxSL);
		int next_slNo=max_slno+1;
		
		String batchvalue= "";
		String pre_zero="";
		if(batchno.length() ==1) {					
			
			for(int j=0;j<(2-batchno.length());j++) {
				pre_zero="0"+pre_zero;
			}
		}
		batchvalue = bp.getValue()+"-"+pre_zero+next_slNo;
		
		t = new Label(""+batchvalue);
		productRow.appendCellChild(t,2);
		
		String sqlcol = "select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID = DB.getSQLValue(get_TrxName(), sqlcol);
		// end shyamal

		int AD_Column_ID = columnID;
		//MLookup lookupbp = null;
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		WSearchEditor techOffSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
	//	productRow.appendCellChild(techOffSearch.getComponent(),2);
		
		WDateEditor SdateField = new WDateEditor("SDate", false, false, true, Msg.translate(Env.getCtx(), "SDate"));
		if(dateFromField.getValue() != null) {
			SdateField.setValue(dateFromField.getValue());
		}else {
			
		}
		productRow.appendCellChild(SdateField.getComponent(),2);
		SdateField.addValueChangeListener(this);
		m_StartDateList.add(SdateField);
		
		WDateEditor EdateField = new WDateEditor("EDate", false, false, true, Msg.translate(Env.getCtx(), "EDate"));
		if(dateFromField.getValue() != null) {			
			Timestamp Datefrom = (Timestamp)dateFromField.getValue();
			Timestamp next30date= TimeUtil.addDays(TimeUtil.getDayBorder(Datefrom, null, false), 30);			
			EdateField.setValue(next30date);			
		}else {
			if(SdateField.getValue() != null) {			
				Timestamp Datefrom = (Timestamp)SdateField.getValue();
				Timestamp next30date= TimeUtil.addDays(TimeUtil.getDayBorder(Datefrom, null, false), 30);			
				EdateField.setValue(next30date);				
			}
		}
		//EdateField.setReadWrite(false);
		//productRow.appendCellChild(EdateField.getComponent(),2);
		EdateField.addValueChangeListener(this);
		m_EndDateList.add(EdateField);
		
		WNumberEditor SGCCostTextBox = new WNumberEditor("SGCCostTextBox", false, false, false, 
										DisplayType.Amount, "SGCCostTextBox");
		//productRow.appendCellChild(SGCCostTextBox.getComponent(),1);
	//	SGCCostTextBox.setValue(prevBatch.getStdGCCost());
	//	SGCCostTextBox.setValue("102.67");
	//	SGCCostTextBox.setValue("112.61");  // from 1 jun 2022 changed on 14jul22
		SGCCostTextBox.setValue("119.80");  // @30Nov2022
		
		WNumberEditor SGCChargeTextBox = new WNumberEditor("SGCChargeTextBox", false, false, false, 
				DisplayType.Amount, "SGCChargeTextBox");
		//productRow.appendCellChild(SGCChargeTextBox.getComponent(),1);
		SGCChargeTextBox.setValue(prevBatch.getStdGCCharge());
		
		WNumberEditor reward1TextBox = new WNumberEditor("reward1TextBox", false, false, false, 
				DisplayType.Amount, "reward1TextBox");
		//productRow.appendCellChild(reward1TextBox.getComponent(),1);
		reward1TextBox.setValue(prevBatch.getreward1());
		
		WNumberEditor reward2TextBox = new WNumberEditor("reward2TextBox", false, false, false, 
				DisplayType.Amount, "reward2TextBox");
		//productRow.appendCellChild(reward2TextBox.getComponent(),1);
		reward2TextBox.setValue(prevBatch.getreward2());
		
		WNumberEditor reward3TextBox = new WNumberEditor("reward3TextBox", false, false, false, 
				DisplayType.Amount, "reward3TextBox");
		//productRow.appendCellChild(reward3TextBox.getComponent(),1);
		reward3TextBox.setValue(prevBatch.getreward3());
		
		WNumberEditor reward4TextBox = new WNumberEditor("reward4TextBox", false, false, false, 
				DisplayType.Amount, "reward4TextBox");
		//productRow.appendCellChild(reward4TextBox.getComponent(),1);
		reward4TextBox.setValue(prevBatch.getreward4());
		
		WNumberEditor penalty1TextBox = new WNumberEditor("penalty1TextBox", false, false, false, 
				DisplayType.Amount, "penalty1TextBox");
		//productRow.appendCellChild(penalty1TextBox.getComponent(),1);
		penalty1TextBox.setValue(prevBatch.getpenalty1());
		
		WNumberEditor penalty2TextBox = new WNumberEditor("penalty2TextBox", false, false, false, 
				DisplayType.Amount, "penalty2TextBox");
		//productRow.appendCellChild(penalty2TextBox.getComponent(),1);
		penalty2TextBox.setValue(prevBatch.getpenalty2());
		
		WNumberEditor penalty3TextBox = new WNumberEditor("penalty3TextBox", false, false, false, 
				DisplayType.Amount, "penalty3TextBox");
		//productRow.appendCellChild(penalty3TextBox.getComponent(),1);
		penalty3TextBox.setValue(prevBatch.getpenalty3());
		
		if(lastBatch_ID <= 0)
		{
			SGCChargeTextBox.setValue("10.0");
			reward1TextBox.setValue("0.30");
			reward2TextBox.setValue("0.35");	
			reward3TextBox.setValue("0.40");
			reward4TextBox.setValue("0.45");
			penalty1TextBox.setValue("0.30");
			penalty2TextBox.setValue("0.35");
			penalty3TextBox.setValue("0.40");			
		}
		
		Listbox shedField = new Listbox();
		shedField.setRows(1);
		shedField.setStyle("width: 100%");
		shedField.setMold("select");
		KeyNamePair[] wareHouseKeyNamePair = getshedDetails(bp_ID);
		for (int ii = 0; ii < wareHouseKeyNamePair.length; ii++) {
			shedField.appendItem(wareHouseKeyNamePair[ii].getName(), wareHouseKeyNamePair[ii]);
		}
		productRow.appendCellChild(shedField, 2);
		shedField.addEventListener(Events.ON_SELECT, this);
		
		Label shedsizeLbl = new Label();
		productRow.appendCellChild(shedsizeLbl, 2);
		
		Label minBirdLbl = new Label();
		productRow.appendCellChild(minBirdLbl, 2);
		
		Label maxBirdLbl = new Label();
		//productRow.appendCellChild(maxBirdLbl, 2);
		
		WNumberEditor BirdQtyBox = new WNumberEditor("BirdQtyBox", false, false, false, DisplayType.Integer, "BirdQtyBox");
		productRow.appendCellChild(BirdQtyBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(BirdQtyBox.getComponent()	,"100%");
		BirdQtyBox.addValueChangeListener(this);
		
		WDateEditor placedateField = new WDateEditor("placedateField", false, false, true, Msg.translate(Env.getCtx(), "placedateField"));
		//productRow.appendCellChild(placedateField.getComponent(),2);
		ZKUpdateUtil.setWidth(placedateField.getComponent(),"100%");
		
		WNumberEditor feedQtyBox = new WNumberEditor("feedQtyBox", false, false, false, DisplayType.Quantity, "feedQtyBox");
		productRow.appendCellChild(feedQtyBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(feedQtyBox.getComponent()	,"100%");
		feedQtyBox.setReadWrite(false);
		
		
		WNumberEditor daysBox = new WNumberEditor("daysBox", false, false, false, DisplayType.Integer, "daysBox");
		productRow.appendCellChild(daysBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(daysBox.getComponent(),"100%");
		daysBox.setValue("35"); //30 changed @07Mar2026@
		
		Org_ID=AD_Org_ID;
		Vector line = new Vector();
		line.add(bp_ID);
		line.add(techOffSearch);
		line.add(SdateField);
		line.add(EdateField);
		line.add(SGCCostTextBox);		
		line.add(SGCChargeTextBox);
		line.add(reward1TextBox);
		line.add(reward2TextBox);
		line.add(reward3TextBox);
		line.add(reward4TextBox);
		line.add(penalty1TextBox);
		line.add(penalty2TextBox);
		line.add(penalty3TextBox);	
		line.add(prevBatch.getValue());
		line.add(batchvalue);
		line.add(Org_ID);
		line.add(branchname);
		
		line.add(shedField); //17 
		line.add(shedsizeLbl); //18 
		line.add(minBirdLbl); //19
		line.add(maxBirdLbl); //20
		line.add(BirdQtyBox); //21
		line.add(placedateField);// 22
		line.add(daysBox); // 23
		line.add(feedQtyBox); // 24
		
		saveList.add(line);
		
		m_bplist.add(bp_ID);
		
		branchname="";
		Org_ID=0;
		
		ZKUpdateUtil.setWidth(SdateField.getComponent(),"100%");
		ZKUpdateUtil.setWidth(EdateField.getComponent(),"100%");
		
	} // addDisplay
	

	//private void addDisplay(MProduct product, String availableQty, String reservedQty, int i, int M_BatchLine_ID) {
	int lastBatch_ID=0;
	private void addDisplaynewBp(int bp_ID, int sl) {
		lastBatch_ID=0;
		branchname="";
		Org_ID=0;
		
		MBPartner bp = new MBPartner(Env.getCtx(), bp_ID, null);
		getbranch(bp_ID);
		productRow = productRows.newRow();
		
		boolean selected = true;
		// String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		Label t = new Label(bp.getValue()+"-"+bp.getName());
		productRow.appendCellChild(t,3);
		
		t = new Label(""+branchname);
		productRow.appendCellChild(t,2);		
		
		String lastbatch = getMaxBatchNoOpen(bp_ID);
		t = new Label(""+lastbatch);
		productRow.appendCellChild(t,2);
			
		int lastBatch_ID = getMaxBatchIDOpen(lastbatch);
		
		String maxSL = getMaxBatchNo(bp_ID);
		int max_slno=0;
		String batchno="";
		try {
			max_slno=Integer.parseInt(maxSL);
			//batchno= ""+max_slno;
		}
		catch(Exception e) {
			max_slno=0;
			//batchno= ""+max_slno;
		}
		
		//System.out.println("===Max Parent Batch Code : "+maxSL);
		int next_slNo=max_slno+1;
		batchno= ""+next_slNo;
		
		String batchvalue= "";
		String pre_zero="";
		if(batchno.length() ==1) {					
			
			for(int j=0;j<(2-batchno.length());j++) {
				pre_zero="0"+pre_zero;
			}
		}
		batchvalue = bp.getValue()+"-"+pre_zero+next_slNo;
		
		t = new Label(""+batchvalue);
		productRow.appendCellChild(t,2);
		
		String sqlcol = "select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID = DB.getSQLValue(get_TrxName(), sqlcol);
		// end shyamal

		int AD_Column_ID = columnID;
		//MLookup lookupbp = null;
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		WSearchEditor techOffSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
		//productRow.appendCellChild(techOffSearch.getComponent(),2);
		
		
		WDateEditor SdateField = new WDateEditor("SDate", false, false, true, Msg.translate(Env.getCtx(), "SDate"));
		productRow.appendCellChild(SdateField.getComponent(),2);
		if(dateFromField.getValue() != null)
			SdateField.setValue( ( Timestamp)dateFromField.getValue()  );
		else
			SdateField.setValue(new Timestamp(System.currentTimeMillis()));
		SdateField.addValueChangeListener(this);
		m_StartDateList.add(SdateField);
		
		WDateEditor EdateField = new WDateEditor("EDate", false, false, true, Msg.translate(Env.getCtx(), "EDate"));
		//EdateField.setReadWrite(false);
		//productRow.appendCellChild(EdateField.getComponent(),2);
		if(dateFromField.getValue() != null) {			
			Timestamp Datefrom = (Timestamp)dateFromField.getValue();
			Timestamp next30date= TimeUtil.addDays(TimeUtil.getDayBorder(Datefrom, null, false), 30);			
			EdateField.setValue(next30date);			
		}
		else {
			EdateField.setValue(new Timestamp(System.currentTimeMillis()));
		}
		EdateField.addValueChangeListener(this);
		m_EndDateList.add(EdateField);
		
		WNumberEditor SGCCostTextBox = new WNumberEditor("SGCCostTextBox", false, false, false, 
										DisplayType.Amount, "SGCCostTextBox");
		//productRow.appendCellChild(SGCCostTextBox.getComponent(),1);
		//SGCCostTextBox.setValue("90.42");
		//SGCCostTextBox.setValue("102.67");  // from 1 march 2022 changed on 28 feb 22
		//SGCCostTextBox.setValue("112.61");  // from 1 jun 2022 changed on 14jul22
		SGCCostTextBox.setValue("119.80");  // @30Nov2022
		
		WNumberEditor SGCChargeTextBox = new WNumberEditor("SGCChargeTextBox", false, false, false, 
				DisplayType.Amount, "SGCChargeTextBox");
		//productRow.appendCellChild(SGCChargeTextBox.getComponent(),1);
		SGCChargeTextBox.setValue("10.0");
		
		WNumberEditor reward1TextBox = new WNumberEditor("reward1TextBox", false, false, false, 
				DisplayType.Amount, "reward1TextBox");
		//productRow.appendCellChild(reward1TextBox.getComponent(),1);
		reward1TextBox.setValue("0.30");
		
		WNumberEditor reward2TextBox = new WNumberEditor("reward2TextBox", false, false, false, 
				DisplayType.Amount, "reward2TextBox");
		//productRow.appendCellChild(reward2TextBox.getComponent(),1);
		reward2TextBox.setValue("0.35");
		
		WNumberEditor reward3TextBox = new WNumberEditor("reward3TextBox", false, false, false, 
				DisplayType.Amount, "reward3TextBox");
		//productRow.appendCellChild(reward3TextBox.getComponent(),1);
		reward3TextBox.setValue("0.40");
		
		WNumberEditor reward4TextBox = new WNumberEditor("reward4TextBox", false, false, false, 
				DisplayType.Amount, "reward4TextBox");
		//productRow.appendCellChild(reward4TextBox.getComponent(),1);
		reward4TextBox.setValue("0.45");
		
		WNumberEditor penalty1TextBox = new WNumberEditor("penalty1TextBox", false, false, false, 
				DisplayType.Amount, "penalty1TextBox");
		//productRow.appendCellChild(penalty1TextBox.getComponent(),1);
		penalty1TextBox.setValue("0.30");
		
		WNumberEditor penalty2TextBox = new WNumberEditor("penalty2TextBox", false, false, false, 
				DisplayType.Amount, "penalty2TextBox");
		//productRow.appendCellChild(penalty2TextBox.getComponent(),1);
		penalty2TextBox.setValue("0.35");
		
		WNumberEditor penalty3TextBox = new WNumberEditor("penalty3TextBox", false, false, false, 
				DisplayType.Amount, "penalty3TextBox");
		//productRow.appendCellChild(penalty3TextBox.getComponent(),1);
		penalty3TextBox.setValue("0.40");
						
		Listbox shedField = new Listbox();
		shedField.setRows(1);
		shedField.setStyle("width: 100%");
		shedField.setMold("select");
		KeyNamePair[] wareHouseKeyNamePair = getshedDetails(bp_ID);
		for (int ii = 0; ii < wareHouseKeyNamePair.length; ii++) {
			shedField.appendItem(wareHouseKeyNamePair[ii].getName(), wareHouseKeyNamePair[ii]);
		}
		productRow.appendCellChild(shedField, 2);
		shedField.addEventListener(Events.ON_SELECT, this);
		
		Label shedsizeLbl = new Label();
		productRow.appendCellChild(shedsizeLbl, 2);
		
		Label minBirdLbl = new Label();
		productRow.appendCellChild(minBirdLbl, 2);
		
		Label maxBirdLbl = new Label();
		//productRow.appendCellChild(maxBirdLbl, 2);
		
		WNumberEditor BirdQtyBox = new WNumberEditor("BirdQtyBox", false, false, false, DisplayType.Integer, "BirdQtyBox");
		productRow.appendCellChild(BirdQtyBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(BirdQtyBox.getComponent()	,"100%");
		BirdQtyBox.addValueChangeListener(this);
		
		WDateEditor placedateField = new WDateEditor("placedateField", false, false, true, Msg.translate(Env.getCtx(), "placedateField"));
		//productRow.appendCellChild(placedateField.getComponent(),2);
		ZKUpdateUtil.setWidth(placedateField.getComponent(),"100%");
		
		WNumberEditor feedQtyBox = new WNumberEditor("feedQtyBox", false, false, false, DisplayType.Quantity, "feedQtyBox");
		productRow.appendCellChild(feedQtyBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(feedQtyBox.getComponent()	,"100%");
		feedQtyBox.setReadWrite(false);
		
		WNumberEditor daysBox = new WNumberEditor("daysBox", false, false, false, DisplayType.Integer, "daysBox");
		productRow.appendCellChild(daysBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(daysBox.getComponent(),"100%");
		daysBox.setValue("35"); //30 changed @07Mar2026@
				
				
		Vector line = new Vector();
		line.add(bp_ID);
		line.add(techOffSearch);
		line.add(SdateField);
		line.add(EdateField);
		line.add(SGCCostTextBox);		
		line.add(SGCChargeTextBox);
		line.add(reward1TextBox);
		line.add(reward2TextBox);
		line.add(reward3TextBox);
		line.add(reward4TextBox);
		line.add(penalty1TextBox);
		line.add(penalty2TextBox);
		line.add(penalty3TextBox);	
		line.add(lastbatch);
		line.add(batchvalue);
		line.add(Org_ID);
		line.add(branchname);
		
		line.add(shedField); //17 
		line.add(shedsizeLbl); //18 
		line.add(minBirdLbl); //19
		line.add(maxBirdLbl); //20
		line.add(BirdQtyBox); //21
		line.add(placedateField);// 22
		line.add(daysBox); // 23
		line.add(feedQtyBox); // 24
		
		saveList.add(line);
		
		
		Vector line2=new Vector();
		line2.add(bp_ID);
		line2.add(lastBatch_ID);
		line2.add(Org_ID);
		productList.add(line2);
		
		m_bplist.add(bp_ID);
		
		branchname="";
		Org_ID=0;
		
		ZKUpdateUtil.setWidth(SdateField.getComponent(),"100%");
		ZKUpdateUtil.setWidth(EdateField.getComponent(),"100%");
		
		
	} // addDisplay
	private void getbranch(int bp_ID) {
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int batch_ID=0;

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
				branchname = rs.getString(2);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}	
		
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
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}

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
		
		else if( source == showEmptyFarmerButton ) {
			
			if(AD_Org_ID <=0) {
				FDialog.error(m_WindowNo, form, "Error", "Org Not found");
				return;
			}
		/*	if(BranchField.getValue() == null &&
					 ! BranchField.getValue().equals("null")) {
				
				FDialog.error(m_WindowNo, form, "Error", "Enter Branch");
				isEntered = false;// 29 July 09
				return;
			}
			*/
			String BPIDList = "";
			
			for(int i=0;i<m_bplist.size();i++) {
				BPIDList=BPIDList+(Integer)m_bplist.get(i)+",";
			}
			if(BPIDList != null && BPIDList.length() > 2 )
				BPIDList =BPIDList.substring(0,BPIDList.length()-1);
			
			
			WCBFBPListClosed ss=new WCBFBPListClosed(m_WindowNo, AD_Org_ID, BPIDList);
			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					if(ss.getList().size() >0) {						
						ArrayList newdata = (ArrayList)ss.getList();
						/*for( int i=0; i<newdata.size(); i++) {
							Vector line = (Vector) newdata.get(i);
							productList.add(newdata);							
						}*/
						productList.addAll(newdata);
						cnt ++;
					}
					if(cnt <=1) {
						createMainPanel();	
					}else {
						createMainPanelALL();	
					}
									
				}

							
			});



		}
		else if( source == scheduleField ) { //@14jul2026@
			ListItem selected = scheduleField.getSelectedItem();
			if (selected != null) {
				KeyNamePair schedule = (KeyNamePair) selected.getValue();
				selectedScheduleID = schedule.getKey();
			}
			refreshBatchOpeningFeedQtyForAllRows(); //recompute feed qty for rows already in the panel
		}
		else if( source == AddFarmerButton ) {
			
			if(AD_Org_ID <=0) {
				FDialog.error(m_WindowNo, form, "Error", "Org Not found");
				return;
			}
								
			if(bpartnerSearch.getValue() != null) {
				int newbp_ID = (Integer)bpartnerSearch.getValue();
				MBPartner bp = new MBPartner(Env.getCtx(), newbp_ID, null);
				if( m_bplist.contains(newbp_ID)) {
					bpartnerSearch.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Farmer already selected");
					return;				
				}
								
				int bp_Org_ID = getbranch2(newbp_ID);				
				if(AD_Org_ID != bp_Org_ID) {
					bpartnerSearch.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Org not matched for selected bp");
					isEntered = false;// 29 July 09
					return;
				}
				
				String sql =" select distinct C_Bpartner_ID "
						+ " from M_Batch "
						+ " where C_Bpartner_ID = "+newbp_ID
						+" and isclosed ='N' ";
				int exist_rec_ID = DB.getSQLValue(null, sql);
				
				if(exist_rec_ID > 0) {
					/*
					 * bpartnerSearch.setValue(null); FDialog.error(m_WindowNo, form, "Error",
					 * "Batch already exists for Farmer "+bp.getValue() +"_"+bp.getName());
					 * isEntered = false;// 29 July 09 return;
					 */
				}
				
				
				int maxSl = saveList.size();
				
				if(maxSl <=0 ) {				
					adddisplaydelete();
				}			
				addDisplaynewBp(newbp_ID, maxSl+1);	
				
				bpartnerSearch.setValue(null);
			}
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			
			try {
				
				if(saveList.size() <=0) {
					
					FDialog.error(m_WindowNo, form, "Error", "No record found");
					isEntered = false;// 29 July 09
					return;
				}
				
				if(AD_Org_ID <=0 ) {
					
					FDialog.error(m_WindowNo, form, "Error", "Select organization");
					isEntered = false;// 29 July 09
					return;
				}
				/*if(BranchField.getValue() != null &&
						 ! BranchField.getValue().equals("null")) {
					
					FDialog.error(m_WindowNo, form, "Error", "Enter Branch");
					isEntered = false;// 29 July 09
					return;
				}
				*/	
				
				
				String givenMovementList_msg =  "";
				givenMovementList_msg=givenMovementList_msg+"" +
						"<table border='1'>"+
						"<tr>" 
						+ "<td BGCOLOR='#E6F4F7' > Farmer </td>"
						+ "<td BGCOLOR='#E6F4F7' > Last Batch </td>"
						+ "<td BGCOLOR='#E6F4F7' > New Batch </td>"
						+ "<td BGCOLOR='#E6F4F7' > No. Of Birds </td>"
						+ "<td BGCOLOR='#E6F4F7' > Feed Qty </td>"
						+ "<td BGCOLOR='#E6F4F7' > Rearing Period </td>"
						+"</tr>";
						
				whMapData.clear();
				boolean isAtLeastOneSelected = false;
				for (int i = 0; i < saveList.size(); i++) {
					isAtLeastOneSelected = true;
					
					Vector line = (Vector) saveList.get(i);
					int bp_ID = (Integer)line.get(0);
					MBPartner bp = new MBPartner(Env.getCtx(), bp_ID, null);
					WSearchEditor  techOffSearch = (WSearchEditor)line.get(1);
					
					Listbox shedField = (Listbox) line.get(17);		
					int shed_ID =0;
					ListItem listitemLocator = shedField.getSelectedItem();
					Object locatorFieldvalue = null;
					KeyNamePair locatorFieldKeyNamePair = null;
					if (listitemLocator != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
						shed_ID = Integer.valueOf(locatorFieldvalue + "").intValue();						
					}
					
					if(shed_ID <= 0)
					{
						
						FDialog.error(m_WindowNo, form, "Error",  "Shed not found for Farmer "+bp.getValue());
						isEntered = false; 
						return;
						
					}else {
					
						//=------------ if empty batch exists in Shed then not allowed to create new batch in same shed
						String sql =" select distinct mb.C_Bpartner_ID \n"
								+ "from m_batch mb \n"
								+ "where \n"
								+ "	mb.isclosed ='N' and mb.isactive ='Y'	 \n"
								+ "	and  mb.C_Bpartner_ID = "+bp_ID+" and mb.T_CBF_Shed_ID = "+shed_ID+"\n"
								+ "	and mb.m_batch_id not in \n"
								+ "	(select \n"
								+ "		mb2.m_batch_id \n"
								+ "	from m_batch mb2\n"
								+ "		join m_batchline mb3 on (mb3.m_batch_id = mb2.m_batch_id)\n"
								+ "	where  mb2.C_Bpartner_ID = "+bp_ID+" and mb2.T_CBF_Shed_ID = "+shed_ID
										+ " and isclosed ='N' and mb2.isactive ='Y'\n"
								+ "		and mb3.moveproducttype ='Bird' and mb3.isactive ='Y'\n"
								+ "	 ) ";
						int exist_rec_ID = DB.getSQLValue(null, sql);
						
						if(exist_rec_ID > 0) {
							FDialog.error(m_WindowNo, form, "Error",  "Empty Batch may exists for Farmer "+bp.getValue()
								+"_"+bp.getName());
							isEntered = false;// 29 July 09
							return;
						}
					}
										
					/*if(techOffSearch.getValue() == null ) {
						FDialog.error(m_WindowNo, form, "Error", 
								"tech officer not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					
					int techoff_ID = (Integer)techOffSearch.getValue();
					
					MHREmployee emp = new MHREmployee(Env.getCtx(), techoff_ID, null);
					*/
					
					WDateEditor SdateField = (WDateEditor)line.get(2);
					WDateEditor EdateField = (WDateEditor)line.get(3);
					WNumberEditor SGCCostTextBox = (WNumberEditor)line.get(4);
					WNumberEditor SGCChargeTextBox = (WNumberEditor)line.get(5);
					WNumberEditor reward1TextBox = (WNumberEditor)line.get(6);
					WNumberEditor reward2TextBox = (WNumberEditor)line.get(7);
					WNumberEditor reward3TextBox = (WNumberEditor)line.get(8);
					WNumberEditor reward4TextBox =(WNumberEditor)line.get(9);
					WNumberEditor penalty1TextBox = ( WNumberEditor)line.get(10);
					WNumberEditor penalty2TextBox = ( WNumberEditor)line.get(11);
					WNumberEditor penalty3TextBox = ( WNumberEditor)line.get(12);
					
					int org_ID = (Integer)line.get(15);
					String branchname = ""+line.get(16);
									
					if ( ((Timestamp)SdateField.getValue()) == null ) {
						FDialog.error(m_WindowNo, form, "Error", 
								"Start date not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					if ( ((Timestamp)EdateField.getValue()) == null ) {
						FDialog.error(m_WindowNo, form, "Error", 
								"Start date not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					
					if ( ((BigDecimal)SGCCostTextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"Standard GC Cost not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}					
					if ( ((BigDecimal)SGCChargeTextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"Standard GC Charge not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					if ( ((BigDecimal)reward1TextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"reward1 not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					if ( ((BigDecimal)reward2TextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"reward2 not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					if ( ((BigDecimal)reward3TextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"reward3 not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					
					if ( ((BigDecimal)reward4TextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"reward3 not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					
					if ( ((BigDecimal)penalty1TextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"penalty1 not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					
					if ( ((BigDecimal)penalty2TextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"penalty2 not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}
					
					if ( ((BigDecimal)penalty3TextBox.getValue()).compareTo(Env.ZERO) <= 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								"penalty3 not found for Farmer "+bp.getValue());
						isEntered = false;// 29 July 09
						return;
					}

					
					/* block some farmers so that they can not start new batch @10Sep2023@ */
					String sql1 =" select c_bpartner_id from t_cbflinebp where c_bpartner_id = "+bp_ID+" and blocked = 'Y' and isactive ='Y' ";
					int existBP_ID = DB.getSQLValue(null, sql1);
					
					if(existBP_ID > 0) {
						FDialog.error(m_WindowNo, form, "Error", 
								" Farmer "+bp.getValue()+"'s status is blocked. Please contact with CBF Operation Authority.");
						isEntered = false;// 29 July 09
						return;
					}
					//end
					
					
					Label shedsizeLbl = ( Label ) line.get(18);		
					Label minBirdLbl = ( Label ) line.get(19);	
					Label maxBirdLbl =  ( Label ) line.get(20);
					WNumberEditor BirdQtyBox = ( WNumberEditor) line.get(21)  ;
					BigDecimal requestBirdQty = (BigDecimal)  BirdQtyBox.getValue();
					WDateEditor placedateField = ( WDateEditor) line.get(22)  ;
					Timestamp placeDate = (Timestamp ) placedateField.getValue();
					WNumberEditor daysBox = ( WNumberEditor) line.get(23)  ;
					BigDecimal days = (BigDecimal)  daysBox.getValue();

					
					
					if(requestBirdQty == null || requestBirdQty.compareTo(Env.ZERO) != 1) {
						FDialog.error(m_WindowNo, form, "Error",  "No. of Bird not found for Farmer "+bp.getValue());
						isEntered = false; 
						return;
					}
					
					/*
					if(placeDate == null) {
						FDialog.error(m_WindowNo, form, "Error",  "Placing Date not found for Farmer "+bp.getValue());
						isEntered = false; 
						return;
					}
					*/
					
					WNumberEditor feedQtyBox = (WNumberEditor) line.get(24) ;
					BigDecimal feedQty = (BigDecimal)  feedQtyBox.getValue();
					if(feedQty == null || feedQty.compareTo(Env.ZERO) != 1) {
						FDialog.error(m_WindowNo, form, "Error",  "Feed Qty found for Farmer "+bp.getValue());
						isEntered = false; 
						return;
					}
					
					
					if(days == null || days.compareTo(Env.ZERO) != 1 ) {
						FDialog.error(m_WindowNo, form, "Error",  "Rearing Period not found for Farmer "+bp.getValue());
						isEntered = false; 
						return;
					}
					
					int wh_ID = getFarmerWH(org_ID);
					whMapData.put(org_ID,wh_ID);

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
							+ "<td BGCOLOR='#C9EEF6' > " + bp.getName() + " </td>" 
							+ "<td BGCOLOR='#C9EEF6'>"+line.get(13)+"  </td>"
							+ "<td BGCOLOR='#C9EEF6'>"+line.get(14)+"  </td>"
							+ "<td BGCOLOR='#C9EEF6'>"+requestBirdQty+"  </td>"
							+ "<td BGCOLOR='#C9EEF6'>"+feedQty+"  </td>"
							+ "<td BGCOLOR='#C9EEF6'>"+days.intValue()+"  </td>"
							+ "</tr>";					
				}
				
				if (!isAtLeastOneSelected) {
					FDialog.error(m_WindowNo, form, "Error",
							"No record has been selected.Please click on Cancel to exit.");
					isEntered = false;// 29 July 09
					return;
				}				
				givenMovementList_msg = givenMovementList_msg + "</table>";
				givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09
				
				
				cbf_chick_ID = getProductID(cbf_chickCode);
				
				if(cbf_chick_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error",  "CBF Chick Product Not found");
					isEntered = false; 
					return;
				}	
				
				if(selectedScheduleID <= 0) { //@14jul2026@
					FDialog.error(m_WindowNo, form, "Error",  "Select Feed Schedule");
					isEntered = false;
					return;
				}

				if(feedScheduleMethod.getBatchOpeningFeedProductDays(get_TrxName(), selectedScheduleID).isEmpty()) { //@14jul2026@
					FDialog.error(m_WindowNo, form, "Error",  "Batch Opening Feed Product not found in selected Feed Schedule");
					isEntered = false;
					return;
				}

				try {
					FDialog.ask(m_WindowNo, form, "Confirm Batch\n "+givenMovementList_msg, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {

								try {
										cmd_save();
								} catch (Exception e) {
									e.printStackTrace();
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
										FDialog.info(m_WindowNo, form,  info);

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
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 
		else {
			//===========shed action
			
			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				Listbox shedField = (Listbox) productLine.get(17);
				
				if(source == shedField) {
					
					int shed_ID =0;
					Label shedsizeLbl = ( Label ) productLine.get(18);		
					Label minBirdLbl = ( Label ) productLine.get(19);	
					Label maxBirdLbl =  ( Label ) productLine.get(20);
					
					ListItem listitemLocator = shedField.getSelectedItem();
					Object locatorFieldvalue = null;
					KeyNamePair locatorFieldKeyNamePair = null;
					if (listitemLocator != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
						shed_ID = Integer.valueOf(locatorFieldvalue + "").intValue();						
					}
					
					shedsizeLbl.setValue("");
					minBirdLbl.setValue("");
					maxBirdLbl.setValue("");
					
					if(shed_ID > 0) {
						BigDecimal farmsize = (BigDecimal) shedsizeData.get(shed_ID);
						if(farmsize ==null)
							farmsize = Env.ZERO;
						BigDecimal min_birdQty = farmsize.divide(maxRange,10,BigDecimal.ROUND_HALF_EVEN).setScale(0,BigDecimal.ROUND_HALF_EVEN);
						BigDecimal max_birdQty = farmsize.divide(minRange,10,BigDecimal.ROUND_HALF_EVEN).setScale(0,BigDecimal.ROUND_HALF_EVEN);
						
						shedsizeLbl.setValue(""+farmsize);
						minBirdLbl.setValue(""+min_birdQty+"-"+max_birdQty);
						//maxBirdLbl.setValue(""+max_birdQty);
						
						
					}					
				}				
			}			
		}
	} // actionPerformed

	



	private BigDecimal getCost(int m_Product_ID) {
		BigDecimal unitprice = Env.ZERO;
		// Getting the IC Transfer Pricelist price for the produced product
		BigDecimal list_price = Env.ZERO;
		BigDecimal limit_price = Env.ZERO;
		StringBuffer sql = new StringBuffer("");

		sql.append("select currentcostprice from m_cost price  " + " where price.m_product_id=" + m_Product_ID
				+ " and price.AD_Org_ID = " + AD_Org_ID + " AND price.m_costelement_ID = 1000001 ");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				list_price = rs.getBigDecimal(1);
				unitprice = list_price;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return unitprice;

	}

	private BigDecimal getICCost(int m_Product_ID) {
		BigDecimal unitprice = Env.ZERO;
		// Getting the IC Transfer Pricelist price for the produced product
		BigDecimal list_price = Env.ZERO;
		BigDecimal limit_price = Env.ZERO;
		StringBuffer sql = new StringBuffer("");

		sql.append("select pricelist from m_productprice price  "
				+ "join m_product mp on(mp.m_product_id=price.m_product_id) "
				+ "join m_pricelist_version plv on(price.m_pricelist_version_id=plv.m_pricelist_version_id) "
				+ "join m_pricelist pl on(pl.m_pricelist_id=plv.m_pricelist_id) " + " where mp.m_product_id="
				+ m_Product_ID + " and pl.Name='IC Transfer - Commercial Rate' ");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				list_price = rs.getBigDecimal(1);
				unitprice = list_price;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return unitprice;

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
				
				if(selected){
					int loc= i;
					try {
						FDialog.ask(m_WindowNo, form, "Do You want to delete? ", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {

									saveList.remove(loc);
									productList.remove(loc);
									m_selectionList.remove(loc);
									m_bplist.remove(loc);
									m_StartDateList.remove(loc);
									m_EndDateList.remove(loc);
									adddisplaydelete();
									for (int i = 0; i < saveList.size(); i++) {
										Vector productLine = (Vector) saveList.get(i);
										addDisplay1(productLine, i);									
									}									

								} else {
									Checkbox db = (Checkbox)  m_selectionList.get(loc);
									db.setSelected(false);
								}
								
								confirmPanel.setEnabled("Ok", true);
								
							}
							
						});
					} catch (Exception e2) {
						// TODO: handle exception
					}
				}else {
					Checkbox db = (Checkbox)  m_selectionList.get(i);
					db.setSelected(false);					
				}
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

	private void save_Sales() throws Exception {
		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// get dated timestamp
		//Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
		
		// Description
		isSaveAll = true;
		// for all product lines
		
		String requisitionData = "";
		int batch_ID =0;
		int T_requisition_ID =0;
		
		String givenMovementList_msg =  "";
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>"+
				"<tr>" 
				+ "<td BGCOLOR='#E6F4F7' > Farmer </td>"
				+ "<td BGCOLOR='#E6F4F7' > Batch </td>"
				+ "<td BGCOLOR='#E6F4F7' > Requisition No </td>"
				+"</tr>";
		
		try {  

			
			trx = null;
			trx = Trx.get(Trx.createTrxName("CBFBatchCreate"), true);
			System.out.println("WCBFBatchCreate.java=====trx.getTrxName()::"+get_TrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());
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
			
		    if(trx.isActive())
		    {
						
			for (int i = 0; i < saveList.size() && isSaveAll ; i++) {
				
				Vector line = (Vector) saveList.get(i);
				int bp_ID = (Integer)line.get(0);
				MBPartner bp = new MBPartner(Env.getCtx(), bp_ID, null);
				//WSearchEditor  techOffSearch = (WSearchEditor)line.get(1);
				//int HR_Employee_ID = (Integer)techOffSearch.getValue();
				WDateEditor SdateField = (WDateEditor)line.get(2);
				WDateEditor EdateField = (WDateEditor)line.get(3);
				WNumberEditor SGCCostTextBox = (WNumberEditor)line.get(4);
				WNumberEditor SGCChargeTextBox = (WNumberEditor)line.get(5);
				WNumberEditor reward1TextBox = (WNumberEditor)line.get(6);
				WNumberEditor reward2TextBox = (WNumberEditor)line.get(7);
				WNumberEditor reward3TextBox = (WNumberEditor)line.get(8);
				WNumberEditor reward4TextBox =(WNumberEditor)line.get(9);
				WNumberEditor penalty1TextBox = ( WNumberEditor)line.get(10);
				WNumberEditor penalty2TextBox = ( WNumberEditor)line.get(11);
				WNumberEditor penalty3TextBox = ( WNumberEditor)line.get(12);
				
				int org_ID = (Integer)line.get(15);
				String branchname = ""+line.get(16);

				
				Timestamp startDate = (Timestamp)SdateField.getValue();

				if ( startDate == null ) {
					info = "Start date not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				
				Timestamp endDate = (Timestamp)EdateField.getValue();
				if ( endDate == null ) {
					info = "Start date not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				
				BigDecimal SGCCost = (BigDecimal)SGCCostTextBox.getValue();
				if ( SGCCost.compareTo(Env.ZERO) <= 0) {
					info ="Standard GC Cost not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}				
				
				BigDecimal SGCCharge = (BigDecimal)SGCChargeTextBox.getValue();
				if ( SGCCharge.compareTo(Env.ZERO) <= 0) {
					info ="Standard GC Charge not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				
				BigDecimal reward1 = (BigDecimal)reward1TextBox.getValue();
				if ( reward1.compareTo(Env.ZERO) <= 0) {
					info ="reward1 not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				BigDecimal reward2 = (BigDecimal)reward2TextBox.getValue();
				if ( reward2.compareTo(Env.ZERO) <= 0) {
					info ="reward2 not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				BigDecimal reward3 = (BigDecimal)reward3TextBox.getValue();
				if ( reward3.compareTo(Env.ZERO) <= 0) {
					info ="reward3 not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				BigDecimal reward4 = (BigDecimal)reward4TextBox.getValue();
				if ( reward4.compareTo(Env.ZERO) <= 0) {
					info ="reward3 not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				BigDecimal penalty1 = (BigDecimal)penalty1TextBox.getValue();

				if ( penalty1.compareTo(Env.ZERO) <= 0) {
					info ="penalty1 not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				BigDecimal penalty2 = (BigDecimal)penalty2TextBox.getValue();

				if ( penalty2.compareTo(Env.ZERO) <= 0) {
					info ="penalty2 not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				BigDecimal penalty3 = (BigDecimal)penalty3TextBox.getValue();

				if ( penalty3.compareTo(Env.ZERO) <= 0) {
					info ="penalty3 not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				
				
				Listbox shedField = (Listbox) line.get(17);		
				Label shedsizeLbl = ( Label ) line.get(18);		
				Label minBirdLbl = ( Label ) line.get(19);	
				Label maxBirdLbl =  ( Label ) line.get(20);
				WNumberEditor BirdQtyBox = ( WNumberEditor) line.get(21)  ;
				BigDecimal requestBirdQty = (BigDecimal)  BirdQtyBox.getValue();
				WDateEditor placedateField = ( WDateEditor) line.get(22)  ;
				//Timestamp placeDate = (Timestamp ) placedateField.getValue();
				WNumberEditor daysBox = ( WNumberEditor) line.get(23)  ;
				BigDecimal days = (BigDecimal)  daysBox.getValue();
				
				WNumberEditor feedQtyBox = (WNumberEditor) line.get(24) ;
				BigDecimal feedQty = (BigDecimal)  feedQtyBox.getValue();

				int shed_ID =0;
				ListItem listitemLocator = shedField.getSelectedItem();
				Object locatorFieldvalue = null;
				KeyNamePair locatorFieldKeyNamePair = null;
				if (listitemLocator != null) {
					locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
					locatorFieldvalue = locatorFieldKeyNamePair.getKey();
					shed_ID = Integer.valueOf(locatorFieldvalue + "").intValue();						
				}
				
				if(shed_ID <= 0)
				{
					//info = "Shed not found for Farmer "+bp.getValue();
					//isSaveAll=false;
				}
				
				if(requestBirdQty == null || requestBirdQty.compareTo(Env.ZERO) != 1) {
					info = "No. of Bird not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				
				//if(placeDate == null) {
					//info = "Placing Date not found for Farmer "+bp.getValue();
					//isSaveAll=false;
			//	}
				
				if(feedQty == null || feedQty.compareTo(Env.ZERO) != 1) {
					info = "Feed Qty not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				
				if(days == null || days.compareTo(Env.ZERO) != 1 ) {
					info ="Rearing Period not found for Farmer "+bp.getValue();
					isSaveAll=false;
				}
				
				String maxSL = getMaxBatchNo(bp_ID);
				int max_slno=0;
				String batchno="";
				try {
					max_slno=Integer.parseInt(maxSL);
					batchno= ""+max_slno;
				}
				catch(Exception e) {
					max_slno=0;
					batchno= ""+max_slno;
				}
				
				//System.out.println("===Max Parent Batch Code : "+maxSL);
				int next_slNo=max_slno+1;
				
				String batchvalue= "";
				String pre_zero="";
				if(batchno.length() ==1) {					
					
					for(int j=0;j<(2-batchno.length());j++) {
						pre_zero="0"+pre_zero;
					}
				}
				batchvalue = bp.getValue()+"-"+pre_zero+next_slNo;
					
				//============save batch
				X_M_Batch newBatch = new X_M_Batch(Env.getCtx(), 0, get_TrxName());
				newBatch.setValue(batchvalue);
				newBatch.setC_BPartner_ID(bp_ID);
				newBatch.setStartDate(startDate);
				newBatch.setEndDate(endDate);
				newBatch.setStdGCCharge(SGCCharge);
				newBatch.setStdGCCost(SGCCost);
				newBatch.setreward1(reward1);
				newBatch.setreward2(reward2);
				newBatch.setreward3(reward3);
				newBatch.setreward4(reward4);
				newBatch.setpenalty1(penalty1);
				newBatch.setpenalty2(penalty2);
				newBatch.setpenalty3(penalty3);
				newBatch.setBPCode(bp.getValue());
				newBatch.setAD_Org_ID(org_ID);
				//newBatch.setFeedRate(new BigDecimal(50));
				newBatch.setFeedRate(new BigDecimal(55)); //@30Nov2022
				newBatch.setChickRate(new BigDecimal(35));
				//newBatch.setHR_Employee_ID(HR_Employee_ID);
				if(branchname  != null )
					newBatch.setBranch( branchname );
								
				//======
				if(shed_ID > 0)
					newBatch.setT_CBF_Shed_ID(shed_ID);
				if(selectedScheduleID > 0) //@14jul2026@
					newBatch.setT_CBFFeedSchedule_ID(selectedScheduleID);
				newBatch.setDay(days.intValue());
				//newBatch.setDateRequired(startDate);
				newBatch.setQty(requestBirdQty);
				String description = "Farm Size: "+shedsizeLbl.getValue()
									+";Range:"+minBirdLbl.getValue();
				newBatch.setDescription(description);
				//===
				
				if(!newBatch.save()) {
					info ="Batch not saved for Farmer "+bp.getValue();
					isSaveAll=false;					
				}else {
					info =info+"\n"+newBatch.getValue()+", ";
					batch_ID = newBatch.get_ID();
				}	
				
				/*
				 * 06 nov 2023 create Requisition for chick & Starter feed
				 */
				if(isSaveAll) {
					
					T_requisition_ID =0;
					
					if(requestBirdQty != null && requestBirdQty.compareTo(Env.ZERO) == 1 ) {
						
						int warehouse_id =0;
						if(whMapData.containsKey(org_ID)) {
							warehouse_id = (Integer) whMapData.get(org_ID);
						}
												
												
						X_T_Requisition requisition = new X_T_Requisition (Env.getCtx(), 0,get_TrxName());
						requisition.setDescription("Requisition for ContractFarm. From Create Batch");
						requisition.setMovementDate(startDate);
						requisition.setAD_Org_ID(org_ID);
						requisition.setM_Warehouse_ID(warehouse_id);
						requisition.setRecord_Type("Requisition");
						requisition.setDocStatus(requisition.DOCSTATUS_Drafted);
						requisition.setProcessed(false);
						requisition.setM_Batch_ID(batch_ID);
						requisition.setPriorityRule("1"); ///PRIORITYRULE_Urgent
						requisition.setDateRequired(startDate);
						boolean isSaverequisition=requisition.save();
						if(!isSaverequisition)
						{
							info=info+"Requisition not saved";
							isSaveAll= false;
						}else {
							T_requisition_ID= requisition.get_ID();
														
							//chick
							X_T_RequisitionLine requisitionLine= new X_T_RequisitionLine (Env.getCtx(), 0,get_TrxName());
							requisitionLine.setT_Requisition_ID(T_requisition_ID);
							requisitionLine.setM_Product_ID(cbf_chick_ID);
							requisitionLine.setMovementQty(requestBirdQty);
							requisitionLine.setAD_Org_ID(org_ID);
							requisitionLine.setProcessed(false);
							requisitionLine.setTransferQty(Env.ZERO);
							requisitionLine.setDescription("From Create Batch");
							boolean isSaverequisitionLine=requisitionLine.save();
							if(!isSaverequisitionLine)
							{	
								isSaveAll= false;
								info=info+"RequisitionLine not saved."+bp.getValue();
							}
							
							// batch opening feed(s) @12jul2026@ from T_CBFFeedSchedule, was hardcoded starter 1040 / pre-starter 1035
							if(isSaveAll) {
								java.util.List<CBFFeedScheduleQty.BatchOpeningFeedLine> openingFeedLines
										= feedScheduleMethod.getBatchOpeningFeedLines(get_TrxName(), requestBirdQty, selectedScheduleID); //@14jul2026@
								for (CBFFeedScheduleQty.BatchOpeningFeedLine openingFeedLine : openingFeedLines) {
									requisitionLine= new X_T_RequisitionLine (Env.getCtx(), 0,get_TrxName());
									requisitionLine.setT_Requisition_ID(T_requisition_ID);
									requisitionLine.setM_Product_ID(openingFeedLine.productID);
									requisitionLine.setMovementQty(openingFeedLine.qty);
									requisitionLine.setAD_Org_ID(org_ID);
									requisitionLine.setProcessed(false);
									requisitionLine.setTransferQty(Env.ZERO);
									requisitionLine.setDescription("From Create Batch");
									isSaverequisitionLine=requisitionLine.save();
									if(!isSaverequisitionLine)
									{
										isSaveAll= false;
										info=info+"RequisitionLine not saved."+bp.getValue();
									}
								}
							}
							
							
						}
						
						if(isSaveAll) {
							
							newBatch.setIsPreStarterFeed(true); //@12jul2026@ was setIsStarterFeed(true)
							if(!newBatch.save()) {
								info ="Batch not saved for Farmer "+bp.getValue();
								isSaveAll=false;					
							}else {
								
								givenMovementList_msg=givenMovementList_msg+"" +
										"<tr>" 
										+ "<td BGCOLOR='#E6F4F7' > "+bp.getValue()+" </td>"
										+ "<td BGCOLOR='#E6F4F7' > "+newBatch.getValue()+" </td>"
										+ "<td BGCOLOR='#E6F4F7' > "+requisition.getDocumentNo()+" </td>"
										+"</tr>";
							}
							
							if(requisitionData.length() > 1) {
								requisitionData = requisitionData+"<br>Farmer: "+bp.getValue()+"; "+requisition.getDocumentNo();

							}else {
								requisitionData = "<br>Farmer: "+bp.getValue()+"; Requsition "+requisition.getDocumentNo();								
							}
						}
					}					
				}
				
			}
			
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; 
			
			if(isSaveAll)
			{
				trx.commit();// 01 July 10
				info="";
				info= saveList.size()+"  Batch Created\n"+info+givenMovementList_msg;
			    //info=info+"Completed \n";
				
				
			}else
			{
				 isSave=false;
				 isSaveAll= false;
				try
				{
					trx.rollback();//trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Save point Exception:"+e1.getMessage());
					info=info+" Save point Exception:"+e1.getMessage();
				}
				System.out.println("Role backed ");
				info=info+"\n<font color=red>Error : Batch   Not Saved & Not Completed.</font>\n"+"";							
		
			}	
		  }
		  else // Tranasaction is not active
		   {
		    System.out.println("Error :Transaction "+get_TrxName()+" is unable to Active.Please try again.");
		    isSave=false;
		    isSaveAll= false;
		    info="<font color=red >Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
		   }
		}
		catch(Exception e)
		{
			isSave=false;
			// isCommit= false;
			System.out.println("Intercompany bird sales Excep"+e.getMessage());
			info=info+"Intercompany bird sales Excep"+e.getMessage();
			try
			{
				trx.rollback();
			}
			catch(Exception e1)
			{
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");				
			info=info+"\n<font color=red >Error: Batch  Not Saved & Not Completed.</font>\n"+"";			
			
		}//catch end
		finally
		{
			if(trx !=null)
			{
				trx.close();				
				//set_TrxName(null);
			}
			trx = null;    // 22 Feb 11
		}
		isSave = true;
	}

	private String getMaxBatchNo(int bp_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String max_value="";

		sql.append( "SELECT max(split_part(value, '-',2)::int) "
				+ " FROM  M_Batch "
				+ " where C_BPartner_ID = "+bp_ID
				);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				max_value=rs.getString(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return max_value;
	}
	private String getMaxBatchNoOpen(int bp_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String max_value="";

		/*
		 * sql.append( "SELECT max(split_part(value,'-',2)::int) " //+ "max(value) " +
		 * " FROM  M_Batch " + " where C_BPartner_ID = "+bp_ID );
		 */
		
		sql.append( "SELECT value "
				//+ "max(value) "
				+ " FROM  M_Batch "
				+ " where C_BPartner_ID = "+bp_ID
				+ " and (split_part(value,'-',2)::int) = (SELECT max(split_part(value,'-',2)::int) "
							+ " FROM  M_Batch "
							+ " where C_BPartner_ID = "+bp_ID+") "
				);
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				max_value=rs.getString(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return max_value;
	}
	private int getMaxBatchIDOpen(String  Value) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int batch_ID=0;

		sql.append( "SELECT coalesce(M_Batch_ID,0) "
				+ " FROM  M_Batch "
				+ " where value = '"+Value+"' "
				);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				batch_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return batch_ID;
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
				BranchField.setValue("");
				
			}
			if (("" + name).equals("M_Locator_ID")) {
				M_Locator_ID = Integer.parseInt(("" + value));
			}

		}
		if (name.equals("C_BPartner_ID")) {
			// bpartnerSearch.setValue(value);
			
			
			if (value != null) {
				
				if(source == bpartnerSearch) {
					m_C_BPartner_ID = ((Integer) value).intValue();
				}
				// end
			}else {
				m_C_BPartner_ID=0;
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
		
		if( name.equals("bQty")) {
			
			if(value !=null)
			{
				BigDecimal bQty= (BigDecimal)value;
				
				int loc = m_BirdQtyList.indexOf(source);
				WNumberEditor bQtyfield = (WNumberEditor)  m_BirdQtyList.get(loc);

				if(!isIntegerValue(bQty)) {					
					FDialog.error(m_WindowNo, form, "Error", " Bird Qty should be an integer number");
					bQtyfield.setValue(null);
					return ;					
				}				
			}			
		}
		
		if (name.equals("DateFrom")) {
			
			if (value != null) {
				
				Timestamp startdate = (Timestamp)dateFromField.getValue();
				for (int i = 0; i < saveList.size() && isSaveAll ; i++) {
					Vector line = (Vector) saveList.get(i);
					WDateEditor SdateField = (WDateEditor)line.get(2);
					SdateField.setValue(startdate);	
					
					//=====================
					WDateEditor EdateField = (WDateEditor)line.get(3);
					Timestamp Datefrom = (Timestamp)SdateField.getValue();
					Timestamp next30date= TimeUtil.addDays(TimeUtil.getDayBorder(Datefrom, null, false), 30);			
					EdateField.setValue(next30date);					
					//===================
				}								
			}
		}
		
		if (name.equals("DateTo")) {
			if (value != null) {
				Timestamp enddate = (Timestamp)dateToField.getValue();
				
				for (int i = 0; i < saveList.size() && isSaveAll ; i++) {
					
					Vector line = (Vector) saveList.get(i);
					WDateEditor EdateField = (WDateEditor)line.get(3);
					EdateField.setValue(enddate);	
				}
			}
		}
		
		if(m_StartDateList.contains(source)) {
			
			int loc = m_StartDateList.indexOf(source);
			WDateEditor SdateField = (WDateEditor)m_StartDateList.get(loc);
			Vector line = (Vector) saveList.get(loc);
			WDateEditor EdateField = (WDateEditor)line.get(3);
			
			Timestamp Datefrom = (Timestamp)SdateField.getValue();
			Timestamp next30date= TimeUtil.addDays(TimeUtil.getDayBorder(Datefrom, null, false), 30);			
			EdateField.setValue(next30date);
		}
		
		if(m_EndDateList.contains(source)) {
			
			int loc = m_EndDateList.indexOf(source);
			WDateEditor EdateField = (WDateEditor)m_EndDateList.get(loc);
			Vector line = (Vector) saveList.get(loc);

			WDateEditor SdateField = (WDateEditor)line.get(2);
			Timestamp Datefrom = (Timestamp)SdateField.getValue();
			Timestamp endate = (Timestamp)EdateField.getValue();			
			if(endate.before(Datefrom)) {
				FDialog.error(m_WindowNo, form, "Error", " End date should be after start date");
				return ;				
			}
		}
		
		/*
		 * 
		 */
		
		for (int i = 0; i < saveList.size() && isSaveAll ; i++) {
			
			Vector productLine = (Vector) saveList.get(i);
			WNumberEditor BirdQtyBox = ( WNumberEditor) productLine.get(21)  ;
			
			if(source  ==  BirdQtyBox) {
				BigDecimal requestBirdQty = (BigDecimal)  BirdQtyBox.getValue();
				BigDecimal batchOpeningFeedQty = feedScheduleMethod.getBatchOpeningFeedQty(get_TrxName(), requestBirdQty, selectedScheduleID); //@14jul2026@ combined total across every batch-opening product in the selected schedule
				if(batchOpeningFeedQty == null)
					batchOpeningFeedQty= Env.ZERO;
				WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(24) ;
				feedQtyBox.setValue(""+batchOpeningFeedQty);
			}			
		}
		
		//end
		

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

	public ArrayList getProductList1(int AD_Org_ID, int M_Locator_ID, int productCategory_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 01 Dec 13
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " + // AND
																												// 10
				// get data by organization and location
				" WHERE  " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " AND  pc.m_product_category_id = " + productCategory_ID
				+ " AND  p.M_Attributeset_id is null " + // ======= Added by Shusmita on 2015-03-09 to filter non
															// attribute product
				" group by s.M_Product_ID " + " having sum (s.qtyonhand) <> 0" + // 01 Dec 13
				"");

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

	// Added by Shusmita for getting all product
	public ArrayList getProductListForAll1(int AD_Org_ID, int M_Locator_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" +
		// -- Product
				" s.M_Product_ID,max(p.Value),max(p.Name)," + // 1,2,3
				// -- Storage
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 01 Dec 13
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " +
				// get data by organization and location
				" WHERE " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " AND  p.M_Attributeset_id is null " + // ======= Added by
																								// Shusmita on
																								// 2015-03-09 to filter
																								// non attribute product
				" group by s.M_Product_ID " + " having sum (s.qtyonhand) <> 0" + // 01 Dec 13
				"");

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
		ArrayList productList = null;
		/*if (productCategory_ID != 1)
			productList = getProductList1(AD_Org_ID, M_Locator_ID, productCategory_ID);
		else*/
			productList = getProductListForAll1(AD_Org_ID, M_Locator_ID);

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

	public Boolean getProductInPricelist(int pricelist_id, int productID) {
		Boolean isExist = false;
		StringBuffer sql = new StringBuffer("");

		sql.append("select * from m_productprice price  " + "join m_product mp on(mp.m_product_id=price.m_product_id) "
				+ "join m_pricelist_version plv on(price.m_pricelist_version_id=plv.m_pricelist_version_id) "
				+ "join m_pricelist pl on(pl.m_pricelist_id=plv.m_pricelist_id) " + "where mp.m_product_id=" + productID
				+ " and pl.m_pricelist_id=" + pricelist_id);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				isExist = true;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return isExist;
	}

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
		ArrayList productList = getProductList2(AD_Org_ID, M_Locator_ID);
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
				// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
				// - s.qtyreserved end,0)) AS QtyAvailable" + //5 19 Nov 09
				" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + // 5 02 Dec 13
				" FROM M_StorageOnhand s" + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001)"
				+ // 05 May 10
					// get data by organization and location
				" WHERE  " + " s.M_Locator_ID=" + M_Locator_ID + " AND s.AD_Client_ID=" + AD_Client_ID
				+ " AND s.AD_Org_ID=" + AD_Org_ID + "" + " AND  p.M_Attributeset_id is null " + // ======= Added by
																								// Shusmita on
																								// 2015-03-09 to filter
																								// non attribute product

				" group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0" +
				" having sum (s.qtyonhand) <> 0" + // 02 Dec 13
				"");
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

	public BigDecimal getSlaughteringPlant_ProductPrice(int M_Product_ID, int orgID) {
		BigDecimal price = Env.ZERO;

		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql.append(" Select currentcostprice from M_Cost " + " where AD_Client_ID=" + AD_Client_ID
				+ " and M_Product_ID=" + M_Product_ID + " and ad_org_id=" + orgID
				+ " and M_CostElement_ID=1000001 and C_AcctSchema_ID=1000000");
		System.out.println("getSlaughteringPlant_ProductPrice sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("getSlaughteringPlant_ProductPrice =" + sql.toString());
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

		return price;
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
	
	private void loadBatch() {
		BatchField.removeAllItems();
		M_Batch_ID=0;
		KeyNamePair[] BatchKeyNamePair = getBatch(m_farmer_ID);
		BatchField.setRows(1);
		BatchField.setMold("select");
		BatchField.setStyle("width:220px");
		
		for (int i = 0; i < BatchKeyNamePair.length; i++)
		{
			BatchField.appendItem(BatchKeyNamePair[i].getName(), BatchKeyNamePair[i]);
		}
		//===============
		if(BatchKeyNamePair.length<2) {
			FDialog.error(m_WindowNo, form,"No Active Batch Found");
			isEntered=false;
			return;
			
		}
		
	}
	private KeyNamePair[] getBatch(int m_C_BPartner_ID) {
		
		String sql = ""
			+"SELECT b.M_Batch_ID,b.Value "//||'-' ||bp.name||'-'||  b.district ||'-'||b.line|| '[' || split_part(b.startdate::text,' ',1)||']'  ) as value "
			+ "   FROM  M_Batch  b"
			+ " join C_BPartner bp on(bp.C_BPartner_ID =b.C_BPartner_ID) " +
					" WHERE b.C_BPartner_ID="+m_C_BPartner_ID +""
							+ "  and b.M_batch_ID in ( select b.M_Batch_ID " + 
							"				from M_BatchLine ln   " + 
							"				join M_Batch b on(b.M_Batch_ID = ln.M_Batch_ID)  " + 
							"				where  ln.MoveProductType = 'Meat' " + 
							"				and b.c_bpartner_ID=  " + m_C_BPartner_ID+
							"				and ln.QtyOnHand > 0 ) "
							//+ " AND b.isclosed ='N' "					
					+" ORDER BY b.Value";	//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	public ArrayList getMeatfromBatch1(int M_Batch_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" SELECT  " + " s.M_Product_ID,max(p.Value),max(p.Name)," + // 1.2.3
		// " sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand
		// - s.qtyreserved end,0)) AS avlQty , "+ //4
				" sum(coalesce(s.qtyonhand,0)) AS avlQty , " + // 4 01 Dec 13
				" sum (s.qtyonhand) as qtyReseved " + // 5
				" FROM M_StorageOnhand s   " + " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "
				+ " INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) " + // AND
																												// pc.m_product_category_parent_id
																												// in
																												// (1000058,1000059))
																												// "+
																												// //Bird,Egg
				" WHERE " + "  s.M_Locator_ID = " + M_Locator_ID + " AND  s.AD_Client_ID =" + AD_Client_ID
				+ " AND  s.AD_Org_ID    = " + AD_Org_ID + " AND  pc.m_product_category_id    = " + productCategory_ID
				+ " AND  p.M_Attributeset_id is null " + // ======= Added by Shusmita on 2015-03-09 to filter non
															// attribute product
				" group by s.M_Product_ID " +
				// " having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else
				// s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 " +
				" having sum (s.qtyonhand) <> 0 " + // 01 dec 13
				" order by max (p.Value)" + "");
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
	
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	private ArrayList getAllEmptyFarmerList(int org_ID) {

		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" select distinct batch.C_Bpartner_ID" + 
				" from  M_Batch batch" + 
				" where batch.C_Bpartner_ID not in" + 
					"( select C_Bpartner_ID " + 
					"  from m_batch where isClosed='N' " + 
					")"
				+ " and batch.AD_Org_ID = "+org_ID
				+ " order by batch.C_Bpartner_ID "
				);
		System.out.println("getfarmer  sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				data.add(rs.getInt(1));				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;	
	}
	private void adddisplaydelete() {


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
		
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		
		
		
		//if (productList != null && productList.size() > 0) {
			productColRow = productRows1.newRow();

			Label t = new Label("Delete");
			productColRow.appendCellChild(t, 1);

			t = new Label("Farmer");
			productColRow.appendCellChild(t, 3);
			
			t = new Label("Branch");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Last Batch");
			productColRow.appendCellChild(t, 2);
						
			t = new Label("New Batch");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Technical Officer");
			//productColRow.appendCellChild(t, 2);
			
			t = new Label("Batch Start Date");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Batch End Date");
			//productColRow.appendCellChild(t, 2);
			
			t = new Label("Standard GC Cost");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("Standard GC Charge");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward1");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward2");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward3");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("reward4");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("penalty1");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("penalty2");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("penalty3");
			//productColRow.appendCellChild(t, 1);
			
			t = new Label("Farmer Shed");
			productColRow.appendCellChild(t, 2);
			
			t = new Label("Shed Size (Sq. Ft.)");
			productColRow.appendCellChild(t, 2);
						
			t = new Label("No. of Bird Placable");
			productColRow.appendCellChild(t, 2);
			
			
			t = new Label("No. of Bird");
			productColRow.appendCellChild(t,2);
			
			t = new Label("Feed Qty");
			productColRow.appendCellChild(t,2);
			
			t = new Label("Rearing Period");
			productColRow.appendCellChild(t,2);
			

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:33px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end
						
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:80%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
//			
		//}		
	}
	

	private void addDisplay1(Vector productLine, int i) {
		
		branchname="";
		Org_ID=0;
		
		int bp_ID = (Integer)productLine.get(0);
		MBPartner bp = new MBPartner(Env.getCtx(), bp_ID, null);
		WDateEditor SdateField = (WDateEditor)productLine.get(2);
		WDateEditor EdateField = (WDateEditor)productLine.get(3);		
		String lastbatch = ""+productLine.get(13);	
		String newbatch = ""+productLine.get(14);
		
		Listbox shedField = (Listbox) productLine.get(17);		
		Label shedsizeLbl = ( Label ) productLine.get(18);		
		Label minBirdLbl = ( Label ) productLine.get(19);	
		Label maxBirdLbl =  ( Label ) productLine.get(20);
		WNumberEditor BirdQtyBox = ( WNumberEditor) productLine.get(21)  ;
		WDateEditor placedateField = ( WDateEditor) productLine.get(22)  ;
		WNumberEditor daysBox = ( WNumberEditor) productLine.get(23)  ;
		WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(24) ;
		
				
		getbranch(bp_ID);
		productRow = productRows.newRow();
		
		Checkbox cb = (Checkbox) m_selectionList.get(i);
		productRow.appendCellChild(cb, 1);

		Label t = new Label(bp.getValue()+"-"+bp.getName());
		productRow.appendCellChild(t,3);
		
		t = new Label(branchname);
		productRow.appendCellChild(t,2);
		
		t = new Label(lastbatch);
		productRow.appendCellChild(t,2);
		
		t = new Label(""+newbatch);
		productRow.appendCellChild(t,2);		
		
		productRow.appendCellChild(SdateField.getComponent(),2);
		//productRow.appendCellChild(EdateField.getComponent(),2);	
		
		shedField.setStyle("width: 100%");
		productRow.appendCellChild(shedField, 2);
		//shedField.addEventListener(Events.ON_SELECT, this);
		productRow.appendCellChild(shedsizeLbl, 2);
		productRow.appendCellChild(minBirdLbl, 2);
		//productRow.appendCellChild(maxBirdLbl, 2);
		productRow.appendCellChild(BirdQtyBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(BirdQtyBox.getComponent()	,"100%");
		//productRow.appendCellChild(placedateField.getComponent(),2);
		productRow.appendCellChild(feedQtyBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(feedQtyBox.getComponent()	,"100%");		
		ZKUpdateUtil.setWidth(placedateField.getComponent(),"100%");
		productRow.appendCellChild(daysBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(daysBox.getComponent(),"100%");
		
		ZKUpdateUtil.setWidth(SdateField.getComponent(),"100%");
		ZKUpdateUtil.setWidth(EdateField.getComponent(),"100%");
		
		feedQtyBox.setReadWrite(false);
	}
	
	private void createMainPanelALL() {
		
		adddisplaydelete();
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);	
			int bp_ID = Integer.valueOf(productLine.get(0)+"").intValue();  

			if(m_bplist.contains(bp_ID)){
				int loc = m_bplist.indexOf(bp_ID);
				Vector productLine2 = (Vector) saveList.get(loc);
				addDisplay1(productLine2, loc);
			}else {
				addDisplay(productLine, i);
			}		
		}	
	}
	
	/*
	 * 
	 */
	
	private KeyNamePair[] getshedDetails(int bp_ID) {
		
		//shedsizeData.clear();
		
		String sql =  " select \n"
				+ "distinct T_CBF_Shed_ID ,	shedno||'_'||coalesce (description,'') shed "
				+ " , coalesce(farmsize,0) farmsize ,created \n"
				+ "from\n"
				+ "	T_CBF_Shed\n"
				+ "where \n"
				+ "	c_bpartner_id = "+bp_ID+"\n"
				+ "	and isactive ='Y'\n"
				+ "order by \n"
				+ "	created  "
				+ " ";
		 
		
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
        list.add (new KeyNamePair(-1, ""));
        
        try
        {
            pstmt = DB.prepareStatement(sql, null);
            rs = pstmt.executeQuery();
            while (rs.next())
            {
                list.add(new KeyNamePair(rs.getInt(1), rs.getString(2)));
                shedsizeData.put(rs.getInt(1), rs.getBigDecimal(3));
            }
        }
        catch (Exception e)
        {
            log.log(Level.SEVERE, sql, e);
        }
        finally
        {
        	DB.close(rs, pstmt);
            rs= null;
            pstmt = null;
        }
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        return retValue;	       
	}
	
	
	private int getFarmerWH(int org_ID) {
		
		int rec_ID = 0;
		String sql = " select \n"
				+ "		mw.m_warehouse_id \n"
				+ "	from \n"
				+ "		m_warehouse mw\n"
				+ "		join m_locator ml on (ml.m_warehouse_id= mw.m_warehouse_id)\n"
				+ "	where \n"
				+ "		mw.ad_org_id ="+org_ID+"\n"
				+ "		and ml.value like '%FarmerStore%'";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            if (rs.next()) {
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
	
	
	private int getProductID(String cbf_chickCode) {
		
		int rec_ID = 0;
		String sql = " select \n"
				+ "		m_product_ID \n"
				+ "	from \n"
				+ "		m_product \n"
				+ "	where \n"
				+ "		isactive ='Y' "
				+ "		and value like '"+cbf_chickCode+"'";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            if (rs.next()) {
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
	
	private int  getbranch2(int bp_ID) {
		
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
	//end
	
}
