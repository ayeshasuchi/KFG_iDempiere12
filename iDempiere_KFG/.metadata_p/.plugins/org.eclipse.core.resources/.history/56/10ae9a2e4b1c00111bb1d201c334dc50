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
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import org.adempiere.webui.component.Datebox;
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
//import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.editor.WViewExtraProductEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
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
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAsset;
import org.compiere.model.MAssetAddition;
import org.compiere.model.MAssetGroup;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDepreciationExp;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.X_A_Asset_Addition;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;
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
 * by ayesha
 */

public class WAssetAdditionCO extends CBFGCClosing
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	/** Product to create BOMs from */
	private MProduct m_product;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WAssetAdditionCO.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label locatorLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;

	/** Other parameters */
	String trxName = "WAssetServiceDate"; // 18 Nov 09
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private String info = "";

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	Row productColRow = null;
	Panel parameterPanel = new Panel();

	Panel productListPanel = new Panel();
	ArrayList productList = new ArrayList();
	////////////////////////////

	HashMap isProductionOrderCreated = new HashMap();
	ArrayList productionOrderIDList = new ArrayList();
	HashSet flockIDList = new HashSet();
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String versionNo = "v 3.0.0 beta 2010/07/04"; // 04 July 10 10.20 AM
	private WDateEditor dateField = new WDateEditor();
	private Label dateLabel = new Label("Document Date");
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

	private ArrayList assetAditionList = new ArrayList();

	private Groupbox grpSelectProd1 = new Groupbox();
	////////////////////////////////////////////////////////////////
	private Label assetGroupLabel = new Label("Asset Group");
	private WTableDirEditor assetGroupField;
	int A_Asset_Group_ID = 0;

	private Label assetLabel = new Label("Asset");
	private WTableDirEditor assetField;
	int A_Asset_ID = 0;

	private Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();
	int C_Period_ID = 0;

	private Button addButton = new Button("ADD");
	private ArrayList m_deleteList = new ArrayList();

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	SimpleDateFormat dateformatter = new SimpleDateFormat("yyyy-MM-dd");
	int C_DocType_ID = 0;
	int AD_Client_ID = 0;
	////////////////////////////////////////////////////////////////
	String temp_document_no = "";

	private Label createdQLabel = new Label("Date Range");
	private Datebox createdQFrom = new Datebox();
	private Datebox createdQTo = new Datebox();
	DecimalFormat dcformat = DisplayType.getNumberFormat(DisplayType.Amount);
	int M_Product_ID =0;
	
	public WAssetAdditionCO() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			clearData();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void clearData() {
		m_selectionList.clear();
		assetAditionList.clear();
		m_deleteList.clear();
	}

	/**
	 * Dispose
	 */
	public void dispose() {

		if (m_selectionList != null)
			m_selectionList.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		if (adjustmentEntry.size() > 0) {
			adjustmentEntry.clear();
		}

		m_selectionList.clear();
		assetAditionList.clear();
		m_deleteList.clear();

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
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		MLookup assetGroupL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 8114, DisplayType.TableDir);
		assetGroupField = new WTableDirEditor("A_Asset_Group_ID", false, false, true, assetGroupL);
		assetGroupField.addValueChangeListener(this);

		String ValidationCode = " A_Asset.isActive = 'Y' and A_Asset.A_Asset_Group_ID = @A_Asset_Group_ID@ ";
		MLookup assetL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 8070, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "A_Asset_ID", 0, false, ValidationCode);
		assetField = new WTableDirEditor("A_Asset_ID", false, false, true, assetL);
		assetField.addValueChangeListener(this);

		C_DocType_ID = getDoctype("Assets Depreciation");

		int AD_Column_ID = 1402;   
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		addproductSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		addproductSearch.addValueChangeListener(this);
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09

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

		row1.appendCellChild(createdQLabel.rightAlign(), 2);
		Hbox hbox = new Hbox();
		hbox.appendChild(createdQFrom);
		hbox.appendChild(createdQTo);
		row1.appendCellChild(hbox, 2);
		createdQFrom.addEventListener(Events.ON_CHANGE, this);
		createdQTo.addEventListener(Events.ON_CHANGE, this);

		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 3);

		productSearchlbl1.setValue("Add Product");
		row1.appendCellChild(productSearchlbl1,1);
		row1.appendCellChild(addproductSearch.getComponent(),2);
		ZKUpdateUtil.setWidth(addproductSearch.getComponent(), "100%");	
		productSearchlbl1.setStyle("font-weight: bold");
		// row1.appendCellChild(dateLabel, 2);
		// row1.appendCellChild(dateField.getComponent(), 2);

		// row1.appendCellChild(addButton, 3);
		addButton.addActionListener(this);

		// row1.appendCellChild(new Label(), 5);
		////////////////////////////////////////////

		grpSelectionPanel.appendChild(caption);

		orgLabel.setStyle("font-weight:bold;");
		createdQLabel.setStyle("font-weight:bold;");
		assetGroupLabel.setStyle("font-weight:bold;");
		assetLabel.setStyle("font-weight:bold;");
		periodLabel.setStyle("font-weight:bold;");
		addButton.setStyle("font-weight:bold;color:green");

		ZKUpdateUtil.setWidth(orgField.getComponent(), "60%");
		ZKUpdateUtil.setWidth(assetGroupField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(assetField.getComponent(), "100%");

		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		log.config(": " + m_product);
		form.getChildren().clear();

		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:65%; width:100%;  position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpSelectProd);

		confirmPanel.setStyle("height:15%; width:20%; position:absolute; left:65%; top:93%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		Caption title = new Caption("Entry"); // new Caption("Products In Location");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			addProductLines();
			confirmPanel.setEnabled("Ok", true);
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

		if (productColRow1 != null)
			productColRow1.getChildren().clear();

		m_selectionList.clear();
		assetAditionList = getassetAditionList();

		if (assetAditionList != null && assetAditionList.size() > 0) {

			productColRow = productRows1.newRow();
			productColRow.setStyle("background-color: #D0ECE7");

			Label t = new Label("Select");
			productColRow.appendCellChild(t, 1);
			t.setStyle("font-weight:bold");

			t = new Label("Addition ID");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold");

			t = new Label("Org");
			productColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold");

			t = new Label("Asset Group");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold");

			t = new Label("Asset ID");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold");

			t = new Label("Asset");
			productColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold");

			t = new Label("Document Date");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold");

			t = new Label("Service Date");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold");

			t = new Label("Asset value");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold");

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:33px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:90%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);

			for (int i = 0; i < assetAditionList.size(); i++) {
				Vector productLine = (Vector) assetAditionList.get(i);
				addDisplay(productLine, i);
			}
			log.fine("#" + productList.size());
		}
	} // addBOMLines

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

	private void addDisplay(Vector productLine, int sl) {

		int a_asset_addition_ID = (Integer) productLine.get(0);
		String docno = "" + productLine.get(1);
		int A_Asset_ID = (Integer) productLine.get(2);
		MAsset asset = new MAsset(Env.getCtx(), A_Asset_ID, null);
		String assetinfo = "" + productLine.get(3);
		int A_Asset_Group_ID = asset.getA_Asset_Group_ID();
		Timestamp dateDoc = (Timestamp) productLine.get(4);
		String orgName = "" + productLine.get(5);
		WDateEditor dateAcctf = (WDateEditor) productLine.get(6);
		MAssetAddition addition = new MAssetAddition(Env.getCtx(), a_asset_addition_ID, null);

		productRow = productRows.newRow();

		Checkbox cb = new Checkbox();
		// cb.setSelected(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		Label t = new Label("" + a_asset_addition_ID);
		productRow.appendCellChild(t, 2);

		t = new Label(orgName);
		productRow.appendCellChild(t, 3);

		String aa = "";
		if (A_Asset_Group_ID > 0) {
			MAssetGroup obj = new MAssetGroup(Env.getCtx(), A_Asset_Group_ID, null);
			aa = obj.getName();
		}
		t = new Label(aa);
		productRow.appendCellChild(t, 2);

		t = new Label("" + A_Asset_ID);
		productRow.appendCellChild(t, 2);

		t = new Label(assetinfo);
		productRow.appendCellChild(t, 3);

		aa = "" + dateformatter.format(dateDoc);
		t = new Label(aa);
		productRow.appendCellChild(t, 2);

		productRow.appendCellChild(dateAcctf.getComponent(), 2);
		dateAcctf.addValueChangeListener(this);

		if (addition.getDateAcct() != null) {
			dateAcctf.setValue(addition.getDateAcct());
		}
		// dateAcctf.setReadWrite(false);
		ZKUpdateUtil.setWidth(dateAcctf.getComponent(), "100%");

		t = new Label(dcformat.format(addition.getAssetValueAmt()));
		productRow.appendCellChild(t.rightAlign(), 2);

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

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();

		} else if (source == periodField) {
			C_Period_ID = 0;
			ListItem listPeriod = periodField.getSelectedItem();
			Object periodFieldValue = null;
			KeyNamePair periodFieldKeyNamePair = null;

			if (listPeriod != null) {
				periodFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				periodFieldValue = periodFieldKeyNamePair.getKey();
				C_Period_ID = Integer.valueOf(periodFieldValue + "").intValue();
			}
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();

			if (btnName != null && btnName.equals("btnOk")) {
				if (isEntered) {
				} else {
					isEntered = true;
				}
				isCheck();

			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			// ===========================
			else if (source == addButton) {

				if (C_Period_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Select Period");
					isEntered = false;// 29 July 09
					return;
				}

				if (AD_Org_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Select Organization");
					isEntered = false;// 29 July 09
					return;
				}
				Timestamp dateDoc = (Timestamp) dateField.getValue();
				if (dateDoc == null) {
					FDialog.error(m_WindowNo, form, "Error", "Select Document Date");
					isEntered = false;// 29 July 09
					return;
				}

				for (int i = 0; i < assetAditionList.size(); i++) {
					Vector productLine = (Vector) assetAditionList.get(i);
					int list_C_Period_ID = (Integer) productLine.get(0);
					int list_AD_Org_ID = (Integer) productLine.get(1);
					int list_A_Asset_Group_ID = (Integer) productLine.get(2);
					int list_A_Asset_ID = (Integer) productLine.get(3);

					if (AD_Org_ID == list_AD_Org_ID && C_Period_ID == list_C_Period_ID
							&& A_Asset_Group_ID == list_A_Asset_Group_ID && A_Asset_ID == list_A_Asset_ID) {
						FDialog.error(m_WindowNo, form, "Error", "Record already exists in selected line");
						isEntered = false;// 29 July 09
						return;
					}
				}

				/*
				String sql = " select T_DepreciationEntryUsr_ID from T_DepreciationEntryUsr " + " where AD_Org_ID =  "
						+ AD_Org_ID + " and C_Period_ID = " + C_Period_ID + " and coalesce(A_Asset_Group_ID,0) = "
						+ A_Asset_Group_ID + " and coalesce(A_Asset_ID,0) = " + A_Asset_ID + " and isactive ='Y' ";
				int T_DepreciationEntryUsr_ID = DB.getSQLValue(get_TrxName(), sql);
				if (T_DepreciationEntryUsr_ID > 0) {
					FDialog.error(m_WindowNo, form, "Error", "Record already exists.");
					isEntered = false;// 29 July 09
					return;
				}
				*/

				String sql = " select A_Depreciation_Entry_ID from A_Depreciation_Entry " + " where AD_Org_ID =  " + AD_Org_ID
						+ " and C_Period_ID = " + C_Period_ID + " and coalesce(A_Asset_Group_ID,0) = "
						+ A_Asset_Group_ID + " and coalesce(A_Asset_ID,0) = " + A_Asset_ID + " and isactive ='Y' ";
				int A_Depreciation_Entry_ID = DB.getSQLValue(get_TrxName(), sql);
				if (A_Depreciation_Entry_ID > 0) {
					FDialog.error(m_WindowNo, form, "Error", "Record already exists.");
					isEntered = false;// 29 July 09
					return;
				}

				// =============================
				MPeriod period = new MPeriod(Env.getCtx(), C_Period_ID, null);
				Timestamp dateAcct = TimeUtil.trunc(period.getEndDate(), TimeUtil.TRUNC_MONTH);
				MAcctSchema as = MAcctSchema.get(Env.getCtx(), 1000000);

				sql = "select distinct A_Depreciation_Exp_ID from A_Depreciation_Exp "
						+ " WHERE  A_Depreciation_Entry_ID IS NULL" + " AND TRUNC(DateAcct,'MONTH') =  '" + dateAcct
						+ "' " + " AND AD_Client_ID=" + AD_Client_ID + " AND AD_Org_ID= " + AD_Org_ID
						+ " AND C_AcctSchema_ID  = " + as.get_ID();

				int A_Depreciation_Exp_ID = DB.getSQLValue(get_TrxName(), sql);
				if (A_Depreciation_Exp_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Post Depreciation entry- Records not found");
					isEntered = false;// 29 July 09
					return;
				}
				//

				// add in list

				Checkbox cb = new Checkbox();
				cb.setSelected(true);
				m_selectionList.add(cb);

				Checkbox db = new Checkbox();
				db.setSelected(false);
				m_deleteList.add(db);

				Vector list = new Vector();
				list.add(C_Period_ID); // 0
				list.add(AD_Org_ID); // 1
				list.add(A_Asset_Group_ID); // 2
				list.add(A_Asset_ID); // 3
				list.add(dateDoc); // 4
				// list.add(cb); //5
				// list.add(db); //6
				assetAditionList.add(list);

				createMainPanel();
				enableOK();

				// clear()
				AD_Org_ID = 0;
				A_Asset_Group_ID = 0;
				A_Asset_ID = 0;

				orgField.setValue(null);
				assetGroupField.setValue(null);
				assetField.setValue(null);
			}
		} else if (source == createdQFrom || source == createdQTo) {
			createMainPanel();
			enableOK();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private void isCheck() throws Exception {

		if (assetAditionList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Record exists");
			isEntered = false;// 29 July 09
			return;
		}

		String givenMovementList_msg = "<br><b><font size=1>Confirm Entry.</font></b>";
		givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
				+ "<td><font size=1>Document No</font></td>" + "<td><font size=1>Organization</font></td>"
				+ "<td><font size=1>Asset</font></td>" + "<td><font size=1>Service Date</font></td>" + "</tr>";

		Timestamp now = new Timestamp(System.currentTimeMillis());
		boolean isSelected = false;
		for (int i = 0; i < assetAditionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector productLine = (Vector) assetAditionList.get(i);
				int a_asset_addition_ID = (Integer) productLine.get(0);
				String docno = "" + productLine.get(1);
				int A_Asset_ID = (Integer) productLine.get(2);
				MAsset asset = new MAsset(Env.getCtx(), A_Asset_ID, null);
				String assetinfo = "" + productLine.get(3);
				int A_Asset_Group_ID = asset.getA_Asset_Group_ID();
				Timestamp dateDoc = (Timestamp) productLine.get(4);
				String orgName = "" + productLine.get(5);
				WDateEditor dateAcctf = (WDateEditor) productLine.get(6);
				Timestamp dateAcct = (Timestamp) dateAcctf.getValue();
				MAssetAddition addition = new MAssetAddition(Env.getCtx(), a_asset_addition_ID, null);
				
				isSelected = true;
				if (dateAcctf.getValue() == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"Select Service Date for " + assetinfo + " [" + orgName + "]");
					isEntered = false;// 29 July 09
					return;
				}
				
				if(dateAcct.after(now)) {
					FDialog.error(m_WindowNo, form, "Error",
							"Service Date not correct for " + assetinfo + " [" + orgName + "]"+"<br> Addition ID: "+a_asset_addition_ID);
					isEntered = false;// 29 July 09
					return;
				}
				
				String isPeriodOpen1= isPeriodOpen(dateAcct);
				if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
				{
					isPeriodOpen1="Period is not opened yet,Can not continue. <br>"+isPeriodOpen1+"<br> Addition ID: "+a_asset_addition_ID;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
					isEntered = false;
					return ;
				}
				
				if(addition.getM_InOutLine_ID() > 0) {
					Timestamp mrdate = (Timestamp) addition.getM_InOutLine().getM_InOut().getDateAcct();
					if(dateAcct.before(mrdate)) {
						FDialog.error(m_WindowNo, form, "Error",
								"Service Date not correct for " + assetinfo + " [" + orgName + "]"+"<br>Check MR date. Addition ID: "+a_asset_addition_ID);
						isEntered = false;// 29 July 09
						return;
					}
					
					
				}

				givenMovementList_msg = givenMovementList_msg + "<tr BGCOLOR='#C0C0C0'>" + "<td><font size=1>" + docno
						+ "</font></td>" + "<td><font size=1>" + orgName + "</font></td>" + "<td><font size=1>"
						+ assetinfo + "</font></td>" + "<td><font size=1 >" + dateformatter.format(dateAcct)
						+ "</font></td>" + "</tr>";
			}
		}

		givenMovementList_msg = givenMovementList_msg + "</table>";
		givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

		if (!isSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record selected.");
			isEntered = false;// 29 July 09
			return;
		}

		try {
			FDialog.ask(m_WindowNo, form, "Do you want to complete selected Document?" + givenMovementList_msg,
					new Callback<Boolean>() {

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

	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		OK = true;
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {

		if (m_deleteList.contains(source)) {

			int loc = m_deleteList.indexOf(source);

			if (isSelectionSelected(source)) {

				FDialog.ask(m_WindowNo, form, "", "Do You Want To Delete?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								m_deleteList.remove(loc);
								m_selectionList.remove(loc);
								assetAditionList.remove(loc);

								// if (saveList.size() > 0) {
								addProductLines();
								confirmPanel.setEnabled("Ok", true);
								// }

							} catch (Exception e) {
								System.out.println(e.getMessage());
							}
						} else {
							Checkbox cb = (Checkbox) m_deleteList.get(loc);
							cb.setSelected(false);
						}
					}
				});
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
		Boolean isCommit = true;
		info = "";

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
				isCommit = false;
				return;
			}

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				for (int i = 0; i < assetAditionList.size() && isCommit; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						Vector productLine = (Vector) assetAditionList.get(i);
						int a_asset_addition_ID = (Integer) productLine.get(0);
						WDateEditor dateAcctf = (WDateEditor) productLine.get(6);
						Timestamp dateAcct = (Timestamp) dateAcctf.getValue();
						String docno = "" + productLine.get(1);

						MAssetAddition addition = new MAssetAddition(Env.getCtx(), a_asset_addition_ID, get_TrxName());
						
						if( dateAcct != addition.getDateAcct() ) {
							addition.setDateAcct(dateAcct);
							if(!addition.save()) {
								isCommit = false;
								info = info + " AssetAddition [" + docno + "] not updated .";
							}
						}
						
						boolean isProcessed = addition.processIt(DocAction.ACTION_Complete);
						if (!isProcessed) {
							isCommit = false;
							info = info + " AssetAddition [" + docno + "] not completed .";
						} else {
							if (!addition.save()) {
								isCommit = false;
								info = info + " AssetAddition [" + docno + "] not completed .";
							}
						}
					}
				}

				// =============commit
				if (isCommit) {
					trx.commit();
					isSave = true;
					info = "Record Completed Successfully.";
				} else {
					info = "<font color=red>Error : AssetAddition Not Saved.Plese Give entry Again.</font>" + "<br>"
							+ info;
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

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		// ==================
		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}

			createMainPanel();
			enableOK();
		}

		if (((String) name).equals("A_Asset_Group_ID")) {
			if (value == null) {
				A_Asset_Group_ID = 0;
			} else {
				A_Asset_Group_ID = Integer.parseInt(("" + value));
			}

			Env.setContext(Env.getCtx(), m_WindowNo, "A_Asset_Group_ID", A_Asset_Group_ID);
			assetField.actionRefresh();
			Env.setContext(Env.getCtx(), m_WindowNo, "A_Asset_Group_ID", 0);
		}

		if (((String) name).equals("A_Asset_ID")) {
			if (value == null) {
				A_Asset_ID = 0;
			} else {
				A_Asset_ID = Integer.parseInt(("" + value));
			}
		}
		
		if (((String) name).equals("M_Product_ID")) {
			if (value == null) {
				M_Product_ID = 0;
			} else {
				M_Product_ID = Integer.parseInt(("" + value));
			}
			createMainPanel();
			enableOK();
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

	private String isPeriodOpen(Timestamp nextMoveDate) throws Exception {
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), nextMoveDate, MDocType.DOCBASETYPE_MaterialProduction)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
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

	// ===========================
	private KeyNamePair[] getPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select cp.C_Period_ID,cp.name " + " from C_Period cp "
				+ " join C_Year cy on(cy.c_year_ID = cp.c_year_ID )  "
				+ " where cp.isActive='Y' and cy.fiscalyear::int >= 2022 " + " and cp.ad_client_id=" + AD_Client_ID
				+ " order by cp.c_year_ID,cp.periodno ";

		return DB.getKeyNamePairs(sql, true);
	}

	private int getDoctype(String string) {

		int C_DocType_ID = 0;
		String sql = " SELECT C_DocType_ID FROM C_DocType WHERE name = '" + string + "'";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_DocType_ID = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
		return C_DocType_ID;
	}
	// end

	private ArrayList getassetAditionList() {

		ArrayList dataList = new ArrayList();
		String sql = " select  " + " 	aaa.a_asset_addition_id ,aaa.documentno, aaa.a_asset_id  "
				+ " 	, (select aa.value||'_'|| aa.name from a_asset aa where aa.a_asset_ID = aaa.a_asset_id ) asset "
				+ " 	, aaa.datedoc::date "
				+ " 	, (select aa.name from ad_org aa where aa.ad_org_ID = aaa.ad_org_id ) org " + " from  "
				+ " 	a_asset_addition aaa  " + " where  " + " 	aaa.isactive ='Y'  "
				+ " 	and aaa.dateacct is not null " + " 	and aaa.docstatus ='DR' "
						+ "  and aaa.a_sourcetype != 'IMP'   " + " ";

		if (AD_Org_ID > 0) {
			sql = sql + " and aaa.AD_Org_ID in "
					+ " (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
					+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = " + AD_Org_ID + " UNION "
					+ " SELECT org.ad_org_id, org.parent_org_id " + " FROM included_ad_orginfo orgr, ad_orginfo org "
					+ " WHERE orgr.ad_org_id = org.parent_org_id) " + " SELECT ad_org_id "
					+ " FROM included_ad_orginfo) ";
		}
		
		if(M_Product_ID > 0) {
			sql = sql + " and exists (select  1 from a_asset ass where  ass.M_Product_ID= "+M_Product_ID
					+"  and  ass.a_asset_ID = aaa.a_asset_id        ) ";
		}

		Date date = null;
		Date dateto = null;
		Timestamp createdFrom = null;
		Timestamp createdTo = null;
		if (createdQFrom.getValue() != null && createdQTo.getValue() != null) {
			date = createdQFrom.getValue();
			createdFrom = new Timestamp(date.getTime());
			date = createdQTo.getValue();
			createdTo = new Timestamp(date.getTime());
			sql = sql + " and aaa.DateAcct::date  between '" + createdFrom + "'::date and '" + createdTo + "'::date  ";
		}
		sql = sql + " order by documentno  fetch first 250 row  only  ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // a_asset_addition_id
				line.add(rs.getString(2));// documentno
				line.add(rs.getInt(3));// a_asset_id
				line.add(rs.getString(4));// asset
				line.add(rs.getTimestamp(5));// datedoc
				line.add(rs.getString(6));// org
				WDateEditor dateAcctf = new WDateEditor();
				line.add(dateAcctf);// dateAcctf
				dataList.add(line);

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return dataList;
	}

}
