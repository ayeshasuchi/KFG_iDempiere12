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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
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
import org.sysnova.webui.window.FDialog1;
import org.sysnova.model.CBFCalculateFeedQty;
import org.sysnova.model.CBFFeedScheduleQty;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.I_AD_Org;
import org.sysnova.model.KfgDiscountCalc;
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
import org.compiere.model.MRefList;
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
import org.sysnova.model.X_T_FeedReqCBFWeek;
import org.sysnova.model.X_T_FeedRequest;
import org.sysnova.webui.editor.WPAttributeEditor_custom;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.HtmlNativeComponent;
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
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

public class WFeedForecastApprovalV2 extends CBFSalesOrderForm
		implements IFormController, EventListener<Event>, ValueChangeListener {
	//
	private static final long serialVersionUID = 1L;
	//
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFeedForecastApprovalV2.class);

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	////////////////////////////////////////////////////////////////////////
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WFeedForecastApprovalV2"; // 16 Nov 13
	//
	private String info = "";
	String versionNo = "v 1.1.4beta 2010/05/23"; // 23 May 10 11.38 AM

	// =============================
	private Groupbox grpProductPanel = new Groupbox();
	Panel ProductDataListPanel = new Panel();
	Grid ProductLayout = new Grid();
	Rows ProductRows = ProductLayout.newRows();
	Row ProductColRow = null;
	//
	Panel h_ProductDataListPanel = new Panel();
	Grid h_ProductLayout = new Grid();
	Rows h_ProductRows = h_ProductLayout.newRows();
	Row h_ProductColRow = null;

	private Groupbox BtnGroupbox = new Groupbox();
	// =============================
	private Label login_orgLabel = new Label();
	private WTableDirEditor login_orgField;
	private int AD_Org_ID = 0;

	private Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();
	private int period_ID = 0;

	private Label typeLabel = new Label("Type");
	private Listbox typeField = new Listbox();
	int type_ID = 0;
	boolean isCBF = false;

	private Label prodCatLabel = new Label("Product Category");
	private Listbox prodCatField = new Listbox();
	private int M_Product_Category_ID = 0;

	private Label descLabel = new Label();
	private Textbox desc;
	private String description;// 18 Aug 09

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	//
	/** List of all selectors */
	ArrayList ProductDataList = new ArrayList();

	HashMap ProductQtyList = new HashMap();
	Vector vector_cbf_qtyList = new Vector();
	// =============================
	boolean isEntered = false; // 29 July 09
	int AD_Client_ID = 0;// 10 Aug 09

	private Button addbtn = new Button("Add Move Product");
	// =============================
	ArrayList moveEntryList = new ArrayList();
	//
	Panel cbf_ProductDataListPanel = new Panel();
	Grid cbf_ProductLayout = new Grid();
	Rows cbf_ProductRows = cbf_ProductLayout.newRows();
	Row cbf_ProductColRow = null;
	//
	CBFCalculateFeedQty feedmethod = null;
	private Checkbox allselectField = new Checkbox();
	//
	private Groupbox leftBottom_grpProductPanel = new Groupbox();
	Panel leftBottom_ProductDataListPanel = new Panel();
	Grid leftBottom_ProductLayout = new Grid();
	Rows leftBottom_ProductRows = leftBottom_ProductLayout.newRows();
	Row leftBottom_ProductColRow = null;
	//
	HashMap productWiseQtyMap = new HashMap();
	Listbox feedMill_orgField = null;
	private int usr_feedMill_ID = 0;
	int T_FeedReqCBFWeek_ID = 0;
	boolean isHide5th = false;
	//
	private Label totalQtyLabel = new Label("0");
	private Label totalW1Label = new Label("0");
	private Label totalW2Label = new Label("0");
	private Label totalW3Label = new Label("0");
	private Label totalW4Label = new Label("0");
	private Label totalW5Label = new Label("0");
	private Label totalApprovedQtyLabel = new Label("0");
	
	BigDecimal totalQty = Env.ZERO;
	BigDecimal totalW1 = Env.ZERO;
	BigDecimal totalW2 = Env.ZERO;
	BigDecimal totalW3 = Env.ZERO;
	BigDecimal totalW4 = Env.ZERO;
	BigDecimal totalW5 = Env.ZERO;
	BigDecimal totalApprovedQty = Env.ZERO;
	//
	Button searchBtn = new Button("Search");

	boolean isBlockUpdate = false;
	
	//
	CBFFeedScheduleQty feedScheduleMethod = null; //@03Aug2026@ resolves Starter/Grower/Finisher products+qty from T_CBFFeedSchedule, no hardcoded feed codes

	//
	public WFeedForecastApprovalV2() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true, false, false, false, false, false, true); // withText
			dynParameter();
			//
			createSelectionPanel();
			createMainPanel();

			//addProductPanel(true);

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	//
	boolean isShowNote = false;

	private void addProductPanel(boolean reloadProductData) {

		if (grpProductPanel != null)
			grpProductPanel.getChildren().clear();
		if (ProductDataListPanel != null)
			ProductDataListPanel.getChildren().clear();
		if (ProductRows != null) {
			ProductRows.getChildren().clear();
		}
		if (ProductColRow != null) {
			ProductColRow.getChildren().clear();
		}
		//
		if (h_ProductDataListPanel != null)
			h_ProductDataListPanel.getChildren().clear();
		if (h_ProductRows != null) {
			h_ProductRows.getChildren().clear();
		}
		if (h_ProductColRow != null) {
			h_ProductColRow.getChildren().clear();
		}
		//
		if (cbf_ProductDataListPanel != null)
			cbf_ProductDataListPanel.getChildren().clear();
		if (cbf_ProductRows != null) {
			cbf_ProductRows.getChildren().clear();
		}
		if (cbf_ProductColRow != null) {
			cbf_ProductColRow.getChildren().clear();
		}

		leftBottom_grpProductPanel.getChildren().clear();
		if (leftBottom_ProductDataListPanel != null)
			leftBottom_ProductDataListPanel.getChildren().clear();
		if (leftBottom_ProductRows != null) {
			leftBottom_ProductRows.getChildren().clear();
		}
		if (leftBottom_ProductColRow != null) {
			leftBottom_ProductColRow.getChildren().clear();
		}
		//
		Caption title1 = new Caption("Product");
		grpProductPanel.getChildren().clear();
		grpProductPanel.appendChild(title1);

		//
		h_ProductDataListPanel.appendChild(h_ProductLayout);
		grpProductPanel.appendChild(h_ProductDataListPanel);

		cbf_ProductDataListPanel.appendChild(cbf_ProductLayout);
		grpProductPanel.appendChild(cbf_ProductDataListPanel);

		ProductDataListPanel.appendChild(ProductLayout);
		grpProductPanel.appendChild(ProductDataListPanel);

		//
		if (reloadProductData) {
			ProductDataList.clear();
			getProductData();
			makeProductQtyList();

			//
			feedMill_orgField.setValue(null);
			usr_feedMill_ID = 0;
			//
		}
		//
		isShowNote = false;
		if (ProductDataList.size() > 0 && period_ID > 0) { // header
			//
			h_ProductColRow = h_ProductRows.newRow();
			h_ProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
			//
			Label t = new Label("");
			h_ProductColRow.appendCellChild(t, 3);
			//
			t = new Label("Select");
			// h_ProductColRow.appendCellChild(t, 1);
			allselectField.setLabel("ALL");
			allselectField.setSelected(false);
			allselectField.addActionListener(this);
			h_ProductColRow.appendCellChild(allselectField, 1);
			t.setStyle("font-weight:bold;color: blue;");
			allselectField.setStyle("font-weight:bold;color: blue;");

			t = new Label("Code");
			h_ProductColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Name");
			h_ProductColRow.appendCellChild(t, 4);
			t.setStyle("font-weight:bold;color: blue;");

			if (isCBF) {
				cbf_ProductColRow = cbf_ProductRows.newRow();
				// cbf bird data
				t = new Label("CBF Bird Qty");
				cbf_ProductColRow.appendCellChild(t.rightAlign(), 10);
				t.setStyle("font-weight:bold;color: blue;");

				// request data
				for (int i = 0; i < 5; i++) {
					// cbf bird data
					t = new Label("Week " + (i + 1) + "  (MT)");
					h_ProductColRow.appendCellChild(t.rightAlign(), 3);
					t.setStyle("font-weight:bold;color: blue;");
				}
			}
			//
			t = new Label("Request Qty (MT)");
			h_ProductColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Approved Qty (MT)");
			h_ProductColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Request From FeedMill");
			h_ProductColRow.appendCellChild(t, 5);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Add Another FeedMill");
			h_ProductColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			//
			t = new Label("");
			h_ProductColRow.appendCellChild(t, 3);
			//

			if (isCBF) { // 5 box
				for (int i = 0; i < 5; i++) {
					Textbox cbf_qtyField = (Textbox) vector_cbf_qtyList.get(i);
					cbf_ProductColRow.appendCellChild(cbf_qtyField, 3);
					cbf_qtyField.addEventListener(Events.ON_CHANGE, this);
					ZKUpdateUtil.setWidth(cbf_qtyField, "100%");

					StringBuilder style = new StringBuilder("font-weight:bold; text-align:right;");
					if (i % 2 == 0)
						style.append("background-color:#EDF4F2;");
					else
						style.append("background-color:#f4edef;");
					// apply once
					cbf_qtyField.setStyle(style.toString());

					if (i == 4 && isHide5th) {
						cbf_qtyField.setEnabled(false);
					}
				}

				t = new Label("");
				cbf_ProductColRow.appendCellChild(t, 16);
			}

			clearTotalLine();
			rowCnt = 0;
			for (int i = 0; i < ProductDataList.size(); i++) {
				Integer product_ID = (Integer) ProductDataList.get(i);
				displayProductRow(i, product_ID);
				//
			}
			//
			addTotalLine();
			//

			if (type_ID > 0) {
				if (!isCBF) {
					ProductDataListPanel.setTop("18%");
				} else {
					ProductDataListPanel.setTop("28%");
				}
			}
			//
			// color panel
			// if (isShowNote)
			{
				leftBottom_ProductDataListPanel.appendChild(leftBottom_ProductLayout);
				leftBottom_grpProductPanel.appendChild(leftBottom_ProductDataListPanel);

				leftBottom_ProductColRow = leftBottom_ProductRows.newRow();
				leftBottom_ProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
				//
				t = new Label("Black: Unsubmitted Record");
				leftBottom_ProductColRow.appendCellChild(t, 5);
				t.setStyle("font-weight:bold;");
				//
				t = new Label("Orange: Waiting For Approval");
				leftBottom_ProductColRow.appendCellChild(t, 5);
				t.setStyle("font-weight:bold;color: #CC5500;");

				t = new Label("Green: Approved");
				leftBottom_ProductColRow.appendCellChild(t, 5);
				t.setStyle("font-weight:bold;color: green;");
			}
			//
		}
		h_ProductDataListPanel.setStyle("height:10% ; top:8%;  width:99%; position:absolute;");
		cbf_ProductDataListPanel.setStyle("height:10%  ;top:18%;  width:99%; position:absolute;");
		ProductDataListPanel.setStyle("height:80%; top:28%; width:99%; overflow:auto;position:absolute;");
		grpProductPanel.setStyle("height:62%;position:absolute;width:99%;");
	}

	private void clearTotalLine() {
		totalQty = Env.ZERO;
		totalW1 = Env.ZERO;
		totalW2 = Env.ZERO;
		totalW3 = Env.ZERO;
		totalW4 = Env.ZERO;
		totalW5 = Env.ZERO;
		totalApprovedQty = Env.ZERO; 
	}

	private void addTotalLine() {// ================= TOTAL ROW =================
		Row totalRow = ProductRows.newRow();
		totalRow.setStyle("font-weight:bold;background:#d9edf7;");

		// empty cell
		totalRow.appendCellChild(new Label(""), 3);

		// checkbox empty
		totalRow.appendCellChild(new Label(""), 1);

		// Product code empty
		totalRow.appendCellChild(new Label(""), 2);

		// TOTAL label
		Label t = new Label("TOTAL");
		t.setStyle("font-weight:bold;");
		totalRow.appendCellChild(t, 4);

		// Week totals (if CBF)
		if (isCBF) {

			totalW1Label.setStyle("color:blue;font-weight:bold;text-align:right;");
			totalRow.appendCellChild(totalW1Label, 3);

			totalW2Label.setStyle("color:blue;font-weight:bold;text-align:right;");
			totalRow.appendCellChild(totalW2Label, 3);

			totalW3Label.setStyle("color:blue;font-weight:bold;text-align:right;");
			totalRow.appendCellChild(totalW3Label, 3);

			totalW4Label.setStyle("color:blue;font-weight:bold;text-align:right;");
			totalRow.appendCellChild(totalW4Label, 3);

			totalW5Label.setStyle("color:blue;font-weight:bold;text-align:right;");
			totalRow.appendCellChild(totalW5Label, 3);
		}

		// Main Qty total
		totalQtyLabel.setStyle("color:blue;font-weight:bold;text-align:right;");
		totalRow.appendCellChild(totalQtyLabel, 3);
		
		totalApprovedQtyLabel.setStyle("color:blue;font-weight:bold;text-align:right;");
		totalRow.appendCellChild(totalApprovedQtyLabel, 3);

		// FeedMill empty
		totalRow.appendCellChild(new Label(""), 5);

		// Add button empty
		totalRow.appendCellChild(new Label(""), 2);

		// last empty cell
		totalRow.appendCellChild(new Label(""), 3);

		totalQtyLabel.setValue(totalQty.toString());
	    totalW1Label.setValue(totalW1.toString());
	    totalW2Label.setValue(totalW2.toString());
	    totalW3Label.setValue(totalW3.toString());
	    totalW4Label.setValue(totalW4.toString());
	    totalW5Label.setValue(totalW5.toString());
	    totalApprovedQtyLabel.setValue(totalApprovedQty.toString());
	}

	int rowCnt = 0;

	private void displayProductRow(int i, Integer product_ID) {

		MProduct mp = new MProduct(Env.getCtx(), product_ID, null);

		ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);
		for (int j = 0; j < qtyListByProduct.size(); j++) {
			Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
			int T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
			Textbox qtyField = (Textbox) qtyListByProductln.get(1);
			Listbox feedMillField = (Listbox) qtyListByProductln.get(3);
			Button addbtn = (Button) qtyListByProductln.get(4);
			Checkbox cb = (Checkbox) qtyListByProductln.get(5);

			//
			Textbox week1qtyField = (Textbox) qtyListByProductln.get(6);
			Textbox week2qtyField = (Textbox) qtyListByProductln.get(7);
			Textbox week3qtyField = (Textbox) qtyListByProductln.get(8);
			Textbox week4qtyField = (Textbox) qtyListByProductln.get(9);
			Textbox week5qtyField = (Textbox) qtyListByProductln.get(10);
			//
			Textbox approved_qtyField = (Textbox) qtyListByProductln.get(12);
			//
			ProductColRow = ProductRows.newRow();
			if (rowCnt % 2 == 0)
				ProductColRow.setStyle("border-width:0.1px;background:#cfe0e8");
			else
				ProductColRow.setStyle("border-width:0.1px;background: #BBD9E8");

			String aa = "";
			Label t = new Label(aa);

			t = new Label("");
			ProductColRow.appendCellChild(t, 3);

			//
			cb.addActionListener(this);
			ProductColRow.appendCellChild(cb, 1);
			//
			t = new Label(mp.getValue());
			ProductColRow.appendCellChild(t, 2);

			t = new Label(mp.getName());
			ProductColRow.appendCellChild(t, 4);
			//
			if (isCBF) {
				ProductColRow.appendCellChild(week1qtyField, 3);
				ZKUpdateUtil.setWidth(week1qtyField, "100%");

				ProductColRow.appendCellChild(week2qtyField, 3);
				ZKUpdateUtil.setWidth(week2qtyField, "100%");

				ProductColRow.appendCellChild(week3qtyField, 3);
				ZKUpdateUtil.setWidth(week3qtyField, "100%");

				ProductColRow.appendCellChild(week4qtyField, 3);
				ZKUpdateUtil.setWidth(week4qtyField, "100%");

				ProductColRow.appendCellChild(week5qtyField, 3);
				ZKUpdateUtil.setWidth(week5qtyField, "100%");

				//
				week1qtyField.addEventListener(Events.ON_CHANGE, this);
				week2qtyField.addEventListener(Events.ON_CHANGE, this);
				week3qtyField.addEventListener(Events.ON_CHANGE, this);
				week4qtyField.addEventListener(Events.ON_CHANGE, this);
				week5qtyField.addEventListener(Events.ON_CHANGE, this);
				//
			}

			ProductColRow.appendCellChild(qtyField, 3);
			ZKUpdateUtil.setWidth(qtyField, "100%");
			qtyField.addEventListener(Events.ON_CHANGE, this);
			//
			ProductColRow.appendCellChild(approved_qtyField, 3);
			ZKUpdateUtil.setWidth(approved_qtyField, "100%");
			approved_qtyField.addEventListener(Events.ON_CHANGE, this);
			approved_qtyField.setReadonly(true);
			//
			
			ProductColRow.appendCellChild(feedMillField, 5);
			ZKUpdateUtil.setWidth(feedMillField, "100%");

			ProductColRow.appendCellChild(addbtn, 2);
			addbtn.addActionListener(this);
			ZKUpdateUtil.setWidth(addbtn, "60%");
			addbtn.setStyle("align-items: center;\n" + "    background: #fee6e3;\n" + "    border: 2px solid #111;\n"
					+ "    border-radius: 8px;\n" + "    box-sizing: border-box;\n"
					// + " color: #111;\n"
					+ "    color: blue;\n" + "    cursor: pointer;\n" + "    display: flex;\n"
					+ "    font-weight:bold;\n" + "    font-family: Inter, sans-serif;\n"
					+ "    justify-content: center;\n" + "    line-height: 24px;\n" + "    max-width: 100%;\n"
					+ "    padding: 0 25px;\n" + "    position: relative;\n" + "    text-align: center;\n"
					+ "    text-decoration: none;\n" + "    user-select: none;\n" + "    -webkit-user-select\n"
					+ "Controls the appearance of selection.\n" + ": none;\n" + "    touch-action: manipulation;");
			addbtn.setName("btnADD");

			addbtn.setAttribute("product_ID", product_ID);
			addbtn.setAttribute("rowIndex", j);
			addbtn.setAttribute("feedRequestID", T_FeedRequest_ID);

			t = new Label("");
			ProductColRow.appendCellChild(t, 3);

			StringBuilder style = new StringBuilder("font-weight:bold; text-align:right;");

			// row-based background
			if (rowCnt % 2 == 0)
				style.append("background-color:#EDF4F2;");
			else
				style.append("background-color:#f4edef;");

			// status-based style
			boolean lockFields = false;
			if (T_FeedRequest_ID > 0) {
				X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);

				if (feedReq.isApproved()) {
					style.append("color:green;");
					isShowNote = true;
				}

				if (feedReq.isWaitingForVetting()) {
					style.append("color: #CC5500;");
					//lockFields = true;
					isShowNote = true;
				}
			}

			// apply once
			qtyField.setStyle(style.toString());
			week1qtyField.setStyle(style.toString());
			week2qtyField.setStyle(style.toString());
			week3qtyField.setStyle(style.toString());
			week4qtyField.setStyle(style.toString());
			week5qtyField.setStyle(style.toString());
			
			approved_qtyField.setStyle(style.toString());
			//
			// ================= Readonly / Disable =================
			// Business rule: all qty fields are readonly
			qtyField.setReadonly(true);
			week1qtyField.setReadonly(true);
			week2qtyField.setReadonly(true);
			week3qtyField.setReadonly(true);
			week4qtyField.setReadonly(true);
			week5qtyField.setReadonly(true);
			feedMillField.setEnabled(false);

			/*
			 * // Extra lock when waiting for vetting if (lockFields) {
			 * feedMillField.setEnabled(false); cb.setEnabled(false); }
			 */
			if (lockFields || (isBlockUpdate)) {
			    feedMillField.setEnabled(false);
			    cb.setEnabled(false);
			    
			    if(isBlockUpdate) {
			    	addbtn.setEnabled(false);
			    }
			}
			//
			rowCnt++;

			try {
			    if (qtyField.getValue() != null && !qtyField.getValue().isEmpty())
			        totalQty = totalQty.add(new BigDecimal(qtyField.getValue()));
			    if (approved_qtyField.getValue() != null && !approved_qtyField.getValue().isEmpty())
			    	totalApprovedQty = totalApprovedQty.add(new BigDecimal(approved_qtyField.getValue()));
			    if (isCBF) {
			        if (!week1qtyField.getValue().isEmpty())
			            totalW1 = totalW1.add(new BigDecimal(week1qtyField.getValue()));

					if (!week2qtyField.getValue().isEmpty())
						totalW2 = totalW2.add(new BigDecimal(week2qtyField.getValue()));

					if (!week3qtyField.getValue().isEmpty())
						totalW3 = totalW3.add(new BigDecimal(week3qtyField.getValue()));

					if (!week4qtyField.getValue().isEmpty())
						totalW4 = totalW4.add(new BigDecimal(week4qtyField.getValue()));

					if (!week5qtyField.getValue().isEmpty())
						totalW5 = totalW5.add(new BigDecimal(week5qtyField.getValue()));
				}
			} catch (Exception e) {
				// ignore invalid numbers
			}
			
			//till next month record will be blocked if approved.
			if (T_FeedRequest_ID > 0) {
				X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);
				MPeriod pr = new MPeriod(Env.getCtx(), feedReq.getC_Period_ID(), null);
				// ================= Block Until End of Next Month =================
				if (feedReq != null && feedReq.isApproved()) {

				    Timestamp reqDate = pr.getEndDate(); // use actual field

				    if (reqDate != null) {

				        LocalDate today = LocalDate.now();
				        LocalDate checkingDate = pr.getStartDate().toLocalDateTime().toLocalDate();
				        
				        /*
				         * mail: Regarding not updated ERP Feed demand Forecast for the month October'26 of hybrid farm.
				         * Dear Rifat,
								Temporarily allow revision of forecast data only for the next month and onward.
								Users will not be allowed to update forecast data for the previous or current month.
								Ayesha@03Sep2026@ 
				         */
				        LocalDate blockUntilDate = today
				                .withDayOfMonth(1)
				                .plusMonths(1) //.plusMonths(2)
				                .minusDays(1);

				        // Block till next month ends
				        if (!checkingDate.isAfter(blockUntilDate)) {

				            lockFields = true;
				            isBlockUpdate = true;

				            cb.setEnabled(false);
				            feedMillField.setEnabled(false);

				            qtyField.setReadonly(true);
				            week1qtyField.setReadonly(true);
				            week2qtyField.setReadonly(true);
				            week3qtyField.setReadonly(true);
				            week4qtyField.setReadonly(true);
				            week5qtyField.setReadonly(true);

				            approved_qtyField.setReadonly(true);

				            style.append("border:2px solid red;");
				        }
				    }
				}
			}
		}
	}

	private void makeProductQtyList() {

		ProductQtyList.clear();
		MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
		//
		boolean isFound = false;
		int T_FeedRequest_ID = 0;
		for (int i = 0; i < ProductDataList.size(); i++) {
			Integer product_ID = (Integer) ProductDataList.get(i);
			MProduct mp = new MProduct(Env.getCtx(), product_ID, null);
			isFound = false;
			//
			ArrayList qtyListByProduct = new ArrayList();

			String sql = " select feedr.T_FeedRequest_ID from T_FeedRequest feedr where feedr.AD_Org_ID = " + AD_Org_ID
					+ " and feedr.m_product_ID =" + product_ID + " and  feedr.C_Period_ID = " + period_ID
					+ " and feedr.FeedReqType = '" + rf.getValue() + "' " + " and feedr.iswaitingforvetting = 'Y' "
					+ "  ";

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					isFound = true;
					T_FeedRequest_ID = rs.getInt(1);
					Textbox qtyField = new Textbox(); // calculator take more space
					Textbox current_qtyField = new Textbox();
					Textbox approved_qtyField = new Textbox(); // calculator take more space
					
					Listbox feedMillField = new Listbox();
					feedMillField.setRows(1);
					feedMillField.setMold("select");
					feedMillField.setName("selectionfeedMill");
					for (int j = 0; j < feedMillKeyNamePair.length; j++) {
						feedMillField.appendItem(feedMillKeyNamePair[j].getName(), feedMillKeyNamePair[j]);
					}
					//
					X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, get_TrxName());
					qtyField.setValue("" + feedReq.getRequest_Qty());
					current_qtyField.setValue("" + feedReq.getRequest_Qty());
					approved_qtyField.setValue("" + feedReq.getApprovedQty());
					//
					if (feedReq.getAD_OrgTo_ID() > 0) {						
						for (int k = 0; k < feedMillField.getItemCount(); k++) {
							ListItem listitem = feedMillField.getItemAtIndex(k);
							KeyNamePair compare = (KeyNamePair) listitem.getValue();

							if (compare.getKey() == feedReq.getAD_OrgTo_ID()) {
								feedMillField.setSelectedIndex(k);
								break;
							}
						}
					}
					//
					Vector line = new Vector();
					line.add(T_FeedRequest_ID);// 0
					line.add(qtyField); // 1
					line.add(current_qtyField); // 2
					line.add(feedMillField); // 3
					line.add(new Button("ADD")); // 4
					line.add(new Checkbox()); // 5

					// 5 week data box for cbf

					qtyField = new Textbox();
					qtyField.setValue("" + feedReq.getWeek1Qty());
					line.add(qtyField); // 6

					//
					qtyField = new Textbox();
					qtyField.setValue("" + feedReq.getWeek2Qty());
					line.add(qtyField); // 7

					//
					qtyField = new Textbox();
					qtyField.setValue("" + feedReq.getWeek3Qty());
					line.add(qtyField); // 8

					//
					qtyField = new Textbox();
					qtyField.setValue("" + feedReq.getWeek4Qty());
					line.add(qtyField); // 9

					//
					qtyField = new Textbox();
					qtyField.setValue("" + feedReq.getWeek5Qty());
					line.add(qtyField); // 10

					line.add("Y"); // 11
					//
					line.add(approved_qtyField ); //12
					//
					qtyListByProduct.add(line);
				}
			} // try
			catch (SQLException ex) {
				throw new DBException(ex);
			} finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}

			if (!isFound) {

				Textbox qtyField = new Textbox(); // calculator take more space
				Textbox current_qtyField = new Textbox();
				Textbox approved_qtyField = new Textbox();
				
				Listbox feedMillField = new Listbox();
				feedMillField.setRows(1);
				feedMillField.setMold("select");
				feedMillField.setName("selectionfeedMill");
				for (int j = 0; j < feedMillKeyNamePair.length; j++) {
					feedMillField.appendItem(feedMillKeyNamePair[j].getName(), feedMillKeyNamePair[j]);
				}

				Vector line = new Vector();
				line.add(0);// 0
				line.add(qtyField); // 1
				line.add(current_qtyField); // 2
				line.add(feedMillField); // 3
				line.add(new Button("ADD")); // 4
				line.add(new Checkbox()); // 5

				qtyField = new Textbox();
				line.add(qtyField); // 6

				//
				qtyField = new Textbox();
				line.add(qtyField); // 7

				//
				qtyField = new Textbox();
				line.add(qtyField); // 8

				//
				qtyField = new Textbox();
				line.add(qtyField); // 9

				//
				qtyField = new Textbox();
				line.add(qtyField); // 10
				//
				line.add("Y"); //11
				//
				line.add(approved_qtyField ); //12
				//
				qtyListByProduct.add(line);
			}

			ProductQtyList.put(product_ID, qtyListByProduct);
		}

		// cbf data
		vector_cbf_qtyList.clear();
		T_FeedReqCBFWeek_ID = 0;
		if (isCBF) {

			isFound = false;
			String sql = " select tfcw.T_FeedReqCBFWeek_ID from T_FeedReqCBFWeek tfcw where tfcw.AD_Org_ID = "
					+ AD_Org_ID + " and  tfcw.C_Period_ID = " + period_ID;

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try {
				pstmt = DB.prepareStatement(sql, get_TrxName());
				rs = pstmt.executeQuery();
				while (rs.next()) {
					isFound = true;
					T_FeedReqCBFWeek_ID = rs.getInt(1);

					X_T_FeedReqCBFWeek tfcw = new X_T_FeedReqCBFWeek(Env.getCtx(), T_FeedReqCBFWeek_ID, null);

					Textbox qtyField = new Textbox();
					qtyField.setValue("" + tfcw.getWeek1Qty());
					vector_cbf_qtyList.add(qtyField);

					//
					qtyField = new Textbox();
					qtyField.setValue("" + tfcw.getWeek2Qty());
					vector_cbf_qtyList.add(qtyField);

					//
					qtyField = new Textbox();
					qtyField.setValue("" + tfcw.getWeek3Qty());
					vector_cbf_qtyList.add(qtyField);

					//
					qtyField = new Textbox();
					qtyField.setValue("" + tfcw.getWeek4Qty());
					vector_cbf_qtyList.add(qtyField);

					//
					qtyField = new Textbox();
					qtyField.setValue("" + tfcw.getWeek5Qty());
					vector_cbf_qtyList.add(qtyField);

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
			if (!isFound) {
				Textbox qtyField = new Textbox();
				vector_cbf_qtyList.add(qtyField);

				//
				qtyField = new Textbox();
				vector_cbf_qtyList.add(qtyField);

				//
				qtyField = new Textbox();
				vector_cbf_qtyList.add(qtyField);

				//
				qtyField = new Textbox();
				vector_cbf_qtyList.add(qtyField);

				//
				qtyField = new Textbox();
				vector_cbf_qtyList.add(qtyField);
			}
		}

		//
	}

	private void getProductData() {
		ProductDataList.clear();
		//
		String type = "";
		String extq = "";
		if (type_ID > 0) {
			MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
			type = rf.getValue();
		}
		if (M_Product_Category_ID > 0) {
			extq = extq + "		and mp.M_Product_Category_ID = " + M_Product_Category_ID + " ";
		}
		//
		String sql = "select mp.m_product_ID from m_product mp"
				+ " where exists (  select 1 from T_FeedRequest feedr where feedr.AD_Org_ID = " + AD_Org_ID
				+ " and feedr.m_product_ID = mp.m_product_ID  and  feedr.C_Period_ID = " + period_ID
				+ " and feedr.FeedReqType = '" + type + "' " + " and feedr.iswaitingforvetting = 'Y' ) " + extq
				+ " order by mp.value ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ProductDataList.add(rs.getInt(1));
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
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */
	KeyNamePair[] feedMillKeyNamePair = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		//
		Env.setContext(Env.getCtx(), m_WindowNo, "periodID", period_ID);
		//
		String ValidationCode = "AD_Org.AD_Org_ID in"
				+ " (  select tfr.AD_Org_ID from T_FeedRequest tfr where tfr.IsWaitingForVetting ='Y' "
				+ " and ( case when coalesce(@periodID@,0) > 0 then tfr.C_Period_ID = @periodID@ else true end )" + " )"
				+ " and AD_Org.AD_Org_ID in  (  select aoi.AD_Org_ID from AD_OrgInfo aoi where aoi.type = '@type@' "
				+ " )" + ""

				+ " ";

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2163, DisplayType.TableDir,
				Env.getLanguage(Env.getCtx()), "AD_Org_ID", 0, false, ValidationCode);
		login_orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		login_orgField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//
		//feedmethod = new CBFCalculateFeedQty();
		feedScheduleMethod = new CBFFeedScheduleQty(); //@03Aug2026@
		
		feedMillKeyNamePair = getfeedMill();

		//
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		login_orgLabel.setValue("Org"); // 17 June 09
		login_orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		dateLabel.setText("Request Date");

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
		//
		KeyNamePair[] typeKeyNamePair = getType();
		typeField.setRows(1);
		typeField.setMold("select");

		for (int i = 0; i < typeKeyNamePair.length; i++) {
			typeField.appendItem(typeKeyNamePair[i].getName(), typeKeyNamePair[i]);

		}
		typeLabel.setStyle("font-weight:bold; color: blue;");
		row1.appendCellChild(typeLabel, 1);
		row1.appendCellChild(typeField, 3);
		typeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(typeField, "100%");
		//
		KeyNamePair[] periodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setName("selectionLocator");

		for (int i = 0; i < periodKeyNamePair.length; i++) {
			periodField.appendItem(periodKeyNamePair[i].getName(), periodKeyNamePair[i]);
		}
		row1.appendCellChild(periodLabel, 1);
		row1.appendCellChild(periodField, 2);
		periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(periodField, "100%");
		periodLabel.setStyle("font-weight:bold; color: blue;");
		//
		login_orgLabel.setStyle("font-weight:bold; color: blue;");
		row1.appendCellChild(login_orgLabel, 1);
		row1.appendCellChild(login_orgField.getComponent(), 3);
		// orgField.setValue(AD_Org_ID);
		ZKUpdateUtil.setWidth(login_orgField.getComponent(), "100%");
		login_orgField.addValueChangeListener(this);

		//
		row1.appendCellChild(prodCatLabel, 1);
		prodCatLabel.setStyle("font-weight:bold; color: blue;");
		row1.appendCellChild(prodCatField, 3);
		prodCatField.addActionListener(this);
		prodCatField.setWidth("98%");

		KeyNamePair[] prodCatFieldKeyNamePair = getProductCategory();
		prodCatField.setRows(1);
		prodCatField.setMold("select");

		for (int i = 0; i < prodCatFieldKeyNamePair.length; i++) {
			prodCatField.appendItem(prodCatFieldKeyNamePair[i].getName(), prodCatFieldKeyNamePair[i]);

		}
		//
		row1.appendCellChild(searchBtn, 1);
		searchBtn.addActionListener(this);
		searchBtn.setStyle("align-items: center;\n" + "    background: #fee6e3;\n" + "    border: 2px solid #111;\n"
				+ "    border-radius: 8px;\n" + "    box-sizing: border-box;\n"
				// + " color: #111;\n"
				+ "    color: blue;\n" + "    cursor: pointer;\n" + "    display: flex;\n" + "    font-weight:bold; font-size: 13px;\n"
				+ "    font-family: Inter, sans-serif;\n" + "    justify-content: center;\n"
				//+ "    line-height: 24px;\n" 
				+ "    max-width: 100%;\n" + "    padding: 0 25px;\n"
				+ "    position: relative;\n" + "    text-align: center;\n" + "    text-decoration: none;\n"
				+ "    user-select: none;\n" + "    -webkit-user-select\n" + "Controls the appearance of selection.\n"
				+ ": none;\n" + "    touch-action: manipulation;");
		//
		row1 = rows.newRow();
		row1.setStyle("background-color: #eaf0ff");

		Label t = new Label("From FeedMill");
		t.setStyle("font-weight:bold; color: blue;");
		row1.appendCellChild(t, 1);
		// row1.appendCellChild(feedMill_orgField.getComponent(), 3);
		// ZKUpdateUtil.setWidth(feedMill_orgField.getComponent(), "100%");

		feedMill_orgField = new Listbox();
		feedMill_orgField.setRows(1);
		feedMill_orgField.setMold("select");
		feedMill_orgField.setName("selectionfeedMill");
		for (int j = 0; j < feedMillKeyNamePair.length; j++) {
			feedMill_orgField.appendItem(feedMillKeyNamePair[j].getName(), feedMillKeyNamePair[j]);
		}
		row1.appendCellChild(feedMill_orgField, 4);
		ZKUpdateUtil.setWidth(feedMill_orgField, "100%");
		feedMill_orgField.addActionListener(this);

		row1.appendCellChild(new Label(), 11);

		// Date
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
		row1.appendCellChild(desc, 11);
		descLabel.setStyle("font-weight:bold; color: blue;");

		grpSelectionPanel.appendChild(caption);

		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private KeyNamePair[] getType() {
		String sql = "select	arl.ad_ref_list_ID , arl.name\n"
				+ " from ad_reference ar join ad_ref_list arl on (arl.ad_reference_id = ar.ad_reference_id)\n"
				+ " where ar.name = 'FeedReqType' " + " and exists (  select 1 from T_FeedRequest tfr "
				+ " where tfr.IsWaitingForVetting ='Y' and arl.value = tfr.FeedReqType )" + " ";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getfeedMill() {
		String sql = "select AD_Org_ID , name\n" + " from AD_Org \n" + " where isactive ='Y' "
				+ " and name like '%Feed Mill%'  " + " order by name " + " ";
		return DB.getKeyNamePairs(sql, true);
	}

	//
	private KeyNamePair[] getPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String esql = "";
		if (AD_Org_ID > 0) {
			esql = esql + "  and tfr.AD_Org_ID = " + AD_Org_ID + " ";
		}
		if (type_ID > 0) {
			MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
			esql = esql + "  and tfr.FeedReqType = '" + rf.getValue() + "' ";
		}
		String sql = " Select C_Period_ID,name from C_Period cp where isActive='Y'  and ad_client_id=" + AD_Client_ID
				+ "  and exists ( select 1 from T_FeedRequest tfr where  tfr.C_Period_ID = cp.C_Period_ID "
				+ " and tfr.IsWaitingForVetting ='Y'  " + esql + ") " + " order by C_year_ID,periodNo  ";

		return DB.getKeyNamePairs(sql, true);
	}
	//

	/*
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
		//
		String esql = "";
		
		if (AD_Org_ID > 0) {
			esql = esql + "  and tfr.AD_Org_ID = " + AD_Org_ID + " ";
		}
		
		if (type_ID > 0) {
			MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
			esql = esql + "  and tfr.FeedReqType = '" + rf.getValue() + "' ";
		}
		
		
		//
		String sql = "" + "SELECT M_Product_Category_ID,Name  FROM  M_Product_Category mpc " + "WHERE  AD_Client_ID="
				+ AD_Client_ID + " AND IsActive = 'Y' " + "  and  m_product_category_id in(WITH RECURSIVE "
				+ "				 included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "
				+ "						SELECT m_product_category_id, m_product_category_parent_id FROM "
				+ "						m_product_category WHERE name = 'Feed' and ad_client_id = " + AD_Client_ID
				+ "						 UNION "
				+ "					SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
				+ "						FROM included_m_product_category pcr, m_product_category pc "
				+ "						WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
				+ "						SELECT m_product_category_id "
				+ "						FROM included_m_product_category)" + "  and exists ( select 1 "
				+ "					FROM  T_FeedRequest tfr "
				+ " 				join M_product mp on (mp.M_product_ID = tfr.M_product_ID)"
				+ "				 where  tfr.IsWaitingForVetting ='Y' " + esql
				+ " and mp.M_Product_Category_ID =  mpc.M_Product_Category_ID  ) " + " " + "  ORDER BY Name";
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		productWiseQtyMap.clear();
		//
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpProductPanel);
		form.appendChild(leftBottom_grpProductPanel);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		//
		leftBottom_grpProductPanel
				.setStyle("height: 10%; width:45%; top:90%; left:0%;  position:absolute;overflow:auto; ");

		confirmPanel.setStyle("border: normal;position:absolute; top:90%;left: 70%; right:1%;overflow:auto");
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
			//
		else if (source == feedMill_orgField) {
			usr_feedMill_ID = 0;
			ListItem listitemproduct = feedMill_orgField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				usr_feedMill_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
			updateFeedMill();
		}

		else if (source == prodCatField) {
			M_Product_Category_ID = 0;
			ListItem listitemproduct = prodCatField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				M_Product_Category_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}

			clearViewPanel();
			//addProductData();

		} else if (source == periodField) {

			period_ID = 0;
			ListItem listitemproduct = periodField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				period_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
			// makePeriodList();
			isHide5th = false;
			if (period_ID > 0) {
				MPeriod pr = new MPeriod(Env.getCtx(), period_ID, null);
				Calendar cal = Calendar.getInstance();
				cal.set(cal.MONTH, pr.getPeriodNo() - 1);
				int daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH);

				if (daysInMonth == 28) {
					isHide5th = true;
				}
				
				// First day of the month after next month
		        Calendar limit = Calendar.getInstance();
		        limit.set(Calendar.DAY_OF_MONTH, 1);
		        limit.set(Calendar.HOUR_OF_DAY, 0);
		        limit.set(Calendar.MINUTE, 0);
		        limit.set(Calendar.SECOND, 0);
		        limit.set(Calendar.MILLISECOND, 0);
		        /*
		         * mail: Regarding not updated ERP Feed demand Forecast for the month October'26 of hybrid farm.
		         * Dear Rifat,
						Temporarily allow revision of forecast data only for the next month and onward.
						Users will not be allowed to update forecast data for the previous or current month.
						Ayesha@03Sep2026@ 
		         */
		        //limit.add(Calendar.MONTH, 2);
		        limit.add(Calendar.MONTH, 1);

		        Timestamp limitMonthStart = new Timestamp(limit.getTimeInMillis());

		        // Period start date
		        Timestamp periodStart = pr.getStartDate();

		        // Block current month and next month (and all previous months)
		        isBlockUpdate = periodStart.before(limitMonthStart);
			}

			//
			Env.setContext(Env.getCtx(), m_WindowNo, "periodID", period_ID);
			login_orgField.setValue(null);
			AD_Org_ID = 0;
			login_orgField.actionRefresh();
			//
			clearViewPanel();
			addProductData();
		} else if (source == typeField) {
			ListItem listitemWareHouse = typeField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue = null;
			if (listitemWareHouse != null) {
				typeFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				typeFieldvalue = typeFieldKeyNamePair.getKey();
				type_ID = Integer.valueOf(typeFieldvalue + "").intValue();

			}
			//
			isCBF = false;
			if (type_ID > 0) {
				MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
				Env.setContext(Env.getCtx(), m_WindowNo, "type", rf.getValue());

				if (rf.getValue().equals("C")) {
					isCBF = true;
				}
			}
			//
			//
			AD_Org_ID = 0;
			login_orgField.setValue(null);
			//
			//
			period_ID = 0;
			KeyNamePair[] periodKeyNamePair = getPeriod();
			periodField.removeAllItems();
			for (int i = 0; i < periodKeyNamePair.length; i++) {
				periodField.appendItem(periodKeyNamePair[i].getName(), periodKeyNamePair[i]);
			}
			
			addProductPanel(true);
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();

			//
			if (btnName != null && btnName.equals("btnOk")) {
				isCheck_Save();
			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else if (btnName != null && btnName.equals("btnADD")) {
				addExtraLineForSelectedProduct(btn);
			}else if (source == searchBtn) {
				addProductData();
			}
		} else if (vector_cbf_qtyList.contains(source)) {
			int loc = vector_cbf_qtyList.indexOf(source);
			updateCBFBirdFeedQtyAll(loc);

			recalculateTotals();
		} else if (source instanceof Textbox) {
			if (isCBF) {

				int foundloc = -1;
				for (int i = 0; i < ProductDataList.size(); i++) {
					Integer product_ID = (Integer) ProductDataList.get(i);
					MProduct mp = new MProduct(Env.getCtx(), product_ID, null);
					ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);

					for (int j = 0; j < qtyListByProduct.size(); j++) {
						Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
						Textbox qtyField = (Textbox) qtyListByProductln.get(1);
						//
						int weekStartIndex = 6;
						int weekCount = 5;

						BigDecimal totalQty = BigDecimal.ZERO;
						//
						for (int l = 0; l < weekCount; l++) {
							Textbox weekField = (Textbox) qtyListByProductln.get(weekStartIndex + l);

							if (weekField == source) {
								foundloc = j;
								break;
							}
						}

						//
						if (foundloc > -1) {
							for (int l = 0; l < weekCount; l++) {
								Textbox weekField = (Textbox) qtyListByProductln.get(weekStartIndex + l);

								// calculate total
								try {
									if (weekField.getValue() != null && !weekField.getValue().isEmpty()) {
										totalQty = totalQty.add(new BigDecimal(weekField.getValue()));
									}
								} catch (Exception e1) {
									System.out.println("llll");
								}

							}
							// update total field
							qtyField.setValue(totalQty.toString());
							break;
						}
						//
					}

					if (foundloc >= 0)
						break;
				}
			}

			recalculateTotals();
		}
	} // actionPerformed

	private void updateCBFBirdFeedQtyAll(int loc) {

		for (int i = 0; i < ProductDataList.size(); i++) {
			Integer product_ID = (Integer) ProductDataList.get(i);
			MProduct mp = new MProduct(Env.getCtx(), product_ID, null);
			ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);

			for (int j = 0; j < qtyListByProduct.size(); j++) {
				Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
				//
				Textbox qtyField = (Textbox) qtyListByProductln.get(1);
				Checkbox cb = (Checkbox) qtyListByProductln.get(5);

				int T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
				// if (isSelectionSelected(cb)) {
				//
				if (mp.getName().contains("Broiler")) {
					updateCBFBirdFeedQty(qtyListByProductln, qtyField, mp, T_FeedRequest_ID, true, loc);
				}
				// }
			}
		}
	}

	/**
	 * Trial Feed products (code contains "-", e.g. 10-1040; name starts with "TF",
	 * e.g. "TF Broiler Starter Gold Feed") are entered manually - CBF auto feed
	 * calculation must not touch their quantities.
	 */
	private boolean isTrialFeedProduct(MProduct mp) {
		String value = mp.getValue();
		String name = mp.getName();
		return value != null && value.contains("-") && name != null && name.startsWith("TF");
	}

	
	//@03Aug2026@ phase resolution: name-based against T_CBFFeedScheduleLine, no hardcoded product codes
	private static final String PRESTARTER_NAME_LIKE = "pre-starter";
	private static final String STARTER_NAME_LIKE = "starter";
	private static final String STARTER_EXCLUDE_LIKE = "pre-starter"; //"Starter" also matches "Pre-Starter"
	private static final String GROWER_NAME_LIKE = "grower";
	private static final String FINISHER_NAME_LIKE = "finisher";
	//
	private BigDecimal getCBFFeedQty(MProduct mp, BigDecimal cbf_birdQty) {
		BigDecimal calculateFeedQty = Env.ZERO;
		
		if (mp.getName().toLowerCase().contains(FINISHER_NAME_LIKE)) {
			calculateFeedQty = feedScheduleMethod.getFeedQty(trxName, cbf_birdQty, mp.get_ID(), 35,0);
		}else {
			calculateFeedQty = feedScheduleMethod.getFeedQty(trxName, cbf_birdQty, mp.get_ID(),0);
		}
				
		/*
		if (mp.getName().contains("Starter")) {
			calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "Starter", 0);
		} else if (mp.getName().contains("Pellet")) {
			calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "GrowerPellet", 0);
		} else if (mp.getName().contains("Crumble")) {
			calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "GrowerCrumble", 0);
		} else if (mp.getName().contains("Grower")) {
			calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "GrowerCrumble", 0);
		} else if (mp.getName().contains("Finisher")) {
			calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "Finisher", 35); // 32 changed
																									// @07Mar2026@
		}
		*/

		if (calculateFeedQty != null && calculateFeedQty.signum() != 0) {
			calculateFeedQty = calculateFeedQty.divide(new BigDecimal(1000), 2, BigDecimal.ROUND_HALF_UP); // in // MT
		}

		if (calculateFeedQty == null)
			calculateFeedQty = Env.ZERO;
		//
		return calculateFeedQty;
	}

	private void addExtraLineForSelectedProduct(Button btn) {

		Integer productID = (Integer) btn.getAttribute("product_ID");
		Integer rowIndex = (Integer) btn.getAttribute("rowIndex");
		Integer feedReqID = (Integer) btn.getAttribute("feedRequestID");

		Textbox qtyField = new Textbox(); // calculator take more space
		Textbox current_qtyField = new Textbox();

		Listbox feedMillField = new Listbox();
		feedMillField.setRows(1);
		feedMillField.setMold("select");
		feedMillField.setName("selectionfeedMill");
		for (int j = 0; j < feedMillKeyNamePair.length; j++) {
			feedMillField.appendItem(feedMillKeyNamePair[j].getName(), feedMillKeyNamePair[j]);
		}

		Vector line = new Vector();
		line.add(0);// 0
		line.add(qtyField); // 1
		line.add(current_qtyField); // 2
		line.add(feedMillField); // 3
		line.add(new Button("ADD")); // 4
		line.add(new Checkbox()); // 5

		// 5 week data box for cbf

		qtyField = new Textbox();
		line.add(qtyField); // 6

		//
		qtyField = new Textbox();
		line.add(qtyField); // 7

		//
		qtyField = new Textbox();
		line.add(qtyField); // 8

		//
		qtyField = new Textbox();
		line.add(qtyField); // 9

		//
		qtyField = new Textbox();
		line.add(qtyField); // 10

		line.add("N"); // 11
		
		Textbox approved_qtyField = new Textbox();
		line.add(approved_qtyField); //12

		ArrayList qtyListByProduct = new ArrayList();
		if (ProductQtyList.containsKey(productID)) {
			qtyListByProduct = (ArrayList) ProductQtyList.get(productID);
			qtyListByProduct.add(line);
		} else {
			qtyListByProduct.add(line);
			ProductQtyList.put(productID, qtyListByProduct);
		}

		addProductPanel(false);

	}

	private void clearViewPanel() {

		if (grpProductPanel != null)
			grpProductPanel.getChildren().clear();
		if (ProductDataListPanel != null)
			ProductDataListPanel.getChildren().clear();
		if (ProductRows != null) {
			ProductRows.getChildren().clear();
		}
		if (ProductColRow != null) {
			ProductColRow.getChildren().clear();
		}
		//
		if (h_ProductDataListPanel != null)
			h_ProductDataListPanel.getChildren().clear();
		if (h_ProductRows != null) {
			h_ProductRows.getChildren().clear();
		}
		if (h_ProductColRow != null) {
			h_ProductColRow.getChildren().clear();
		}
		//
		if (cbf_ProductDataListPanel != null)
			cbf_ProductDataListPanel.getChildren().clear();
		if (cbf_ProductRows != null) {
			cbf_ProductRows.getChildren().clear();
		}
		if (cbf_ProductColRow != null) {
			cbf_ProductColRow.getChildren().clear();
		}
		//
		Caption title1 = new Caption("Product");
		grpProductPanel.getChildren().clear();
		grpProductPanel.appendChild(title1);

		//
		h_ProductDataListPanel.appendChild(h_ProductLayout);
		grpProductPanel.appendChild(h_ProductDataListPanel);

		cbf_ProductDataListPanel.appendChild(cbf_ProductLayout);
		grpProductPanel.appendChild(cbf_ProductDataListPanel);

		ProductDataListPanel.appendChild(ProductLayout);
		grpProductPanel.appendChild(ProductDataListPanel);

		//
		ProductDataList.clear();
		ProductQtyList.clear();

	}

	private void isCheck_Save() {

		try {

			Timestamp dateRequested = (Timestamp) dateField.getValue();

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;// 29 July 09
				return;
			}

			Object orgFieldvalue = null;
			orgFieldvalue = login_orgField.getValue();
			AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Select Org.");
				isEntered = false;// 29 July 09
				return;
			}

			if (type_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Select Type");
				isEntered = false;// 29 July 09
				return;
			}

			// 04 June 09
			String givenMovementList_msg = "<b><font size=1>Confirm Request Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>"
					+ "<tr BGCOLOR='#C0C0C0'> <td><font size=1>Product</font></td>"
					+ "<td><font size=1>Request Qty</font></td> " + "<td><font size=1>FeedMill</font></td> " + "</tr>";

			String productName = "";
			MProduct product1 = null;
			BigDecimal requestQty = Env.ZERO;
			BigDecimal old_requestQty = Env.ZERO;

			HashMap hm = new HashMap();
			//
			int T_FeedRequest_ID = 0;
			boolean isAtLeastOneSelected = false;
			boolean isQtyAtLeastOneSelected = false;
			int feedMill_ID = 0;

			ArrayList dataSelectionMap = new ArrayList();

			for (int i = 0; i < ProductDataList.size(); i++) {
				Integer product_ID = (Integer) ProductDataList.get(i);
				product1 = new MProduct(Env.getCtx(), product_ID, null);

				ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);
				for (int j = 0; j < qtyListByProduct.size(); j++) {
					Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
					Checkbox cb = (Checkbox) qtyListByProductln.get(5);
					if (cb.isSelected()) {
						isAtLeastOneSelected = true;
						//
						requestQty = Env.ZERO;
						old_requestQty = Env.ZERO;
						feedMill_ID = 0;
						//
						givenMovementList_msg = givenMovementList_msg + "<tr>" + "<td BGCOLOR='#4E9258'><font size=-2>"
								+ product1.getValue() + "</font></td>";

						//
						T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
						Textbox qtyField = (Textbox) qtyListByProductln.get(1);
						Textbox old_qtyField = (Textbox) qtyListByProductln.get(2);
						Listbox feedMillField = (Listbox) qtyListByProductln.get(3);

						ListItem listitem = feedMillField.getSelectedItem();
						Object Fieldvalue = null;
						KeyNamePair FieldKeyNamePair = null;
						if (listitem != null) {
							FieldKeyNamePair = (KeyNamePair) listitem.getValue();
							Fieldvalue = FieldKeyNamePair.getKey();
							feedMill_ID = Integer.valueOf(Fieldvalue + "").intValue();
						}

						if (feedMill_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "FeedMill not found for " + product1.getValue());
							isEntered = false;// 29 July 09
							return;
						}

						MOrg feedMillOrg = new MOrg(Env.getCtx(), feedMill_ID, null);

						if (qtyField.getValue() != null) {
							try {
								requestQty = new BigDecimal(qtyField.getValue());

								if (old_qtyField.getValue() != null && !old_qtyField.getValue().isEmpty())
									old_requestQty = new BigDecimal(old_qtyField.getValue());
								//
								if (T_FeedRequest_ID > 0) {
									X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);

									if (feedReq.isWaitingForVetting()) {
										isQtyAtLeastOneSelected = true;
									}
								} else {// new record
									isQtyAtLeastOneSelected = true;
								}
							} catch (Exception e) {
								requestQty = Env.ZERO;
							}
						}
						
						if(requestQty.signum() < 0) {
							FDialog.error(m_WindowNo, form, "Error",
									"Qty should not be negative for Product: " + product1.getValue()+", FeedMill: "+feedMillOrg.getName());
							isEntered = false;// 29 July 09
							return;
						}
						
						//
						String key = product_ID + "_" + feedMill_ID;

						if (dataSelectionMap.contains(key)) {

							FDialog.error(m_WindowNo, form, "Error", "FeedMill already Exists for Product: "
									+ product1.getValue() + ", FeedMill: " + feedMillOrg.getName());
							isEntered = false;// 29 July 09
							return;
						} else {
							dataSelectionMap.add(key);
						}

						//
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#66FFCC'><font size=-2>"
								+ requestQty + "</font></td>" + "<td BGCOLOR='#66FFCC'><font size=-2>"
								+ feedMillOrg.getName() + "</font></td>" + "";
						//
					}
				}
				//
			}
			/////////////////////////////////////////////////////////////////////////////////
			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}
			//
			if (!isQtyAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error",
						"No qty has been found to save.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}
			//

			givenMovementList_msg = givenMovementList_msg + "</td></tr>";
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							try {
								cmd_save();
							} catch (Exception e) {
								e.printStackTrace();
							}

						} else {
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
	}

	private void addProductData() {
		// makePeriodList();
		addProductPanel(true);
	}

	boolean isSave = false;

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = login_orgField.getValue();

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

		//
		int T_FeedRequest_ID = 0;
		for (int i = 0; i < ProductDataList.size(); i++) {
			Integer product_ID = (Integer) ProductDataList.get(i);
			MProduct mp = new MProduct(Env.getCtx(), product_ID, null);
			ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);

			for (int j = 0; j < qtyListByProduct.size(); j++) {
				Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
				T_FeedRequest_ID = 0;
				//
				Textbox qtyField = (Textbox) qtyListByProductln.get(1);
				Listbox feedMillField = (Listbox) qtyListByProductln.get(3);
				Checkbox cb = (Checkbox) qtyListByProductln.get(5);

				T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
				X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);

				if(isBlockUpdate)
					continue;
				
				// active options
				if (source == allselectField) {
					cb.setSelected(isSelectionSelected(source));
				}

				//if(T_FeedRequest_ID > 0 && isBlockUpdate)
				
				
				//
				// System.out.println(i+","+j+","+mp.getName()+" , "+cb.isSelected());
				//
				feedMillField.setEnabled(isSelectionSelected(cb));
				if (!isCBF) {
					qtyField.setReadonly(!isSelectionSelected(cb));
				} else {
					//
					// if (isSelectionSelected(cb)) {
					//
					Textbox week1qtyField = (Textbox) qtyListByProductln.get(6);
					Textbox week2qtyField = (Textbox) qtyListByProductln.get(7);
					Textbox week3qtyField = (Textbox) qtyListByProductln.get(8);
					Textbox week4qtyField = (Textbox) qtyListByProductln.get(9);
					Textbox week5qtyField = (Textbox) qtyListByProductln.get(10);
					//
					week1qtyField.setReadonly(!isSelectionSelected(cb));
					week2qtyField.setReadonly(!isSelectionSelected(cb));
					week3qtyField.setReadonly(!isSelectionSelected(cb));
					week4qtyField.setReadonly(!isSelectionSelected(cb));
					week5qtyField.setReadonly(!isSelectionSelected(cb));

					if (isHide5th) {
						week5qtyField.setEnabled(false);
					}

					//
					if (isSelectionSelected(cb)) {
						if (mp.getName().contains("Broiler")) {
							updateCBFBirdFeedQty(qtyListByProductln, qtyField, mp, T_FeedRequest_ID, false, -1);
						}
					}
					// }
					//
				}

				if (isSelectionSelected(cb)) {
					updateFeedMillbyLoc(feedMillField);
				}
			}
		}

	} // cmd_selection

	private void updateFeedMillbyLoc(Listbox feedMillField) {

		if (feedMillField.getSelectedIndex() <= 0) {
			for (int k = 0; k < feedMillField.getItemCount(); k++) {
				ListItem listitem = feedMillField.getItemAtIndex(k);
				KeyNamePair compare = (KeyNamePair) listitem.getValue();

				if (compare.getKey() == usr_feedMill_ID) {
					feedMillField.setSelectedIndex(k);
					break;
				}
			}
		}
	}

	BigDecimal weekQty = Env.ZERO;

	private void updateCBFBirdFeedQty(Vector qtyListByProductln, Textbox qtyField, MProduct mp, int T_FeedRequest_ID,
			boolean forceUpdate, int uloc) {
		// collect week fields
		int weekStartIndex = 6;
		int weekCount = 5;

		BigDecimal totalQty = BigDecimal.ZERO;

		String isOld = "" + qtyListByProductln.get(11);

		for (int l = 0; l < weekCount; l++) {
			Textbox weekField = (Textbox) qtyListByProductln.get(weekStartIndex + l);

			if (weekField.getValue() != null && !weekField.getValue().isEmpty()) {
				weekQty = Env.ZERO;
				try {
					weekQty = new BigDecimal(weekField.getValue());
				} catch (Exception e1) {
					weekQty = Env.ZERO;
				}

				if (weekQty.signum() != 0 && !forceUpdate)
					return;
			}

			if (!isTrialFeedProduct(mp) && isOld.equals("Y") && (T_FeedRequest_ID <= 0 || (forceUpdate && uloc == l))) {
				// set value only for current loc
				Textbox cbf_qtyField = (Textbox) vector_cbf_qtyList.get(l);
				BigDecimal cbf_birdQty = Env.ZERO;
				if (cbf_qtyField.getValue() != null) {
					try {
						cbf_birdQty = new BigDecimal(cbf_qtyField.getValue());
					} catch (Exception e1) {
						cbf_birdQty = Env.ZERO;
					}
				}
				BigDecimal calculateFeedQty = getCBFFeedQty(mp, cbf_birdQty);
				weekField.setValue(String.valueOf(calculateFeedQty));
			}

			// calculate total
			if (weekField.getValue() != null && !weekField.getValue().isEmpty()) {
				totalQty = totalQty.add(new BigDecimal(weekField.getValue()));
			}
		}
		// update total field
		qtyField.setValue(totalQty.toString());
	}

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
		save_request();
	}

	//
	private void save_request() throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Object orgFieldvalue = null;
		orgFieldvalue = login_orgField.getValue();
		int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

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
				save_request_data();
				//
				if (isSave != false) {
					trx.commit();
					FDialog.error(m_WindowNo, form, "Message", "Saved Successfully");
					addProductPanel(true);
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

	private void save_request_data() {

		BigDecimal requestQty = Env.ZERO;
		BigDecimal cbf_birdQty = Env.ZERO;
		int T_FeedRequest_ID = 0;
		MProduct product1 = null;
		String name = "";
		int feedMill_ID = 0;

		// Description
		String description = "";
		description = new String(desc.getValue());
		//
		MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
		BigDecimal old_requestQty = Env.ZERO;
		MPeriod pr = new MPeriod(Env.getCtx(), period_ID, null);

		////////////////////////////////////////////////////////////////////////////
		for (int i = 0; i < ProductDataList.size(); i++) {
			Integer product_ID = (Integer) ProductDataList.get(i);
			product1 = new MProduct(Env.getCtx(), product_ID, null);

			ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);
			for (int j = 0; j < qtyListByProduct.size(); j++) {
				Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
				Checkbox cb = (Checkbox) qtyListByProductln.get(5);
				if (cb.isSelected()) {
					//
					requestQty = Env.ZERO;
					old_requestQty = Env.ZERO;
					feedMill_ID = 0;
					//
					T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
					Textbox qtyField = (Textbox) qtyListByProductln.get(1);
					Textbox old_qtyField = (Textbox) qtyListByProductln.get(2);
					Listbox feedMillField = (Listbox) qtyListByProductln.get(3);

					ListItem listitem = feedMillField.getSelectedItem();
					Object Fieldvalue = null;
					KeyNamePair FieldKeyNamePair = null;
					if (listitem != null) {
						FieldKeyNamePair = (KeyNamePair) listitem.getValue();
						Fieldvalue = FieldKeyNamePair.getKey();
						feedMill_ID = Integer.valueOf(Fieldvalue + "").intValue();
					}
					//
					requestQty = new BigDecimal(qtyField.getValue());

					if (old_qtyField.getValue() != null && !old_qtyField.getValue().isEmpty())
						old_requestQty = new BigDecimal(old_qtyField.getValue());
					//
					X_T_FeedRequest feedreq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, get_TrxName());
					name = "Request Entry; Period:" + pr.getName() + ";Product:" + product1.getValue();
					//
					if(feedreq.getTargetQty() == null )
						feedreq.setTargetQty(requestQty);
					feedreq.setRequest_Qty(requestQty);
					//
					if(feedreq.getApprovedQty() != null && feedreq.getApprovedQty().signum() != 0
							 && (feedreq.getApprovedQty().compareTo(requestQty) != 0) ){
						feedreq.setIsPlanUpdated(true);
					}
					//
					feedreq.setApprovedQty(requestQty);
					//
					feedreq.setAD_OrgTo_ID(feedMill_ID);
					//
					feedreq.setIsWaitingForVetting(false);
					feedreq.setChecked_By_ID(Env.getAD_User_ID(Env.getCtx()));
					feedreq.setCheckingDate(new Timestamp(System.currentTimeMillis()));
					feedreq.setIsApproved(true);

					if (isCBF) {
						Textbox week1qtyField = (Textbox) qtyListByProductln.get(6);
						Textbox week2qtyField = (Textbox) qtyListByProductln.get(7);
						Textbox week3qtyField = (Textbox) qtyListByProductln.get(8);
						Textbox week4qtyField = (Textbox) qtyListByProductln.get(9);
						Textbox week5qtyField = (Textbox) qtyListByProductln.get(10);

						if (week1qtyField.getValue() != null && !week1qtyField.getValue().isEmpty())
							feedreq.setWeek1Qty(new BigDecimal(week1qtyField.getValue()));

						if (week2qtyField.getValue() != null && !week2qtyField.getValue().isEmpty())
							feedreq.setWeek2Qty(new BigDecimal(week2qtyField.getValue()));

						if (week3qtyField.getValue() != null && !week3qtyField.getValue().isEmpty())
							feedreq.setWeek3Qty(new BigDecimal(week3qtyField.getValue()));

						if (week4qtyField.getValue() != null && !week4qtyField.getValue().isEmpty())
							feedreq.setWeek4Qty(new BigDecimal(week4qtyField.getValue()));

						if (week5qtyField.getValue() != null && !week5qtyField.getValue().isEmpty())
							feedreq.setWeek5Qty(new BigDecimal(week5qtyField.getValue()));
					}

					//
					if (T_FeedRequest_ID <= 0) {
						feedreq.setAD_Org_ID(AD_Org_ID);
						feedreq.setFeedReqType("" + rf.getValue());
						feedreq.setC_Period_ID(period_ID);
						feedreq.setM_Product_ID(product_ID);
						feedreq.setName(name);
						feedreq.setDescription(description);
					}
					//
					if (!feedreq.save()) {
						isSave = false;
						info = info + "<font color=red>Error : Record not saved for Product " + product1.getValue()
								+ ".</font>";
					}

				}
			}
			//
		}

		//
		if (isCBF && isSave) {
			//
			X_T_FeedReqCBFWeek tfcw = new X_T_FeedReqCBFWeek(Env.getCtx(), T_FeedReqCBFWeek_ID, get_TrxName());
			tfcw.setC_Period_ID(period_ID);
			tfcw.setAD_Org_ID(AD_Org_ID);
			//
			for (int i = 0; i < 5; i++) {
				Textbox cbf_qtyField = (Textbox) vector_cbf_qtyList.get(i);

				if (cbf_qtyField.getValue() != null && !cbf_qtyField.getValue().isEmpty()) {
					BigDecimal qty = new BigDecimal(cbf_qtyField.getValue());

					switch (i) {
					case 0:
						tfcw.setWeek1Qty(qty);
						break;
					case 1:
						tfcw.setWeek2Qty(qty);
						break;
					case 2:
						tfcw.setWeek3Qty(qty);
						break;
					case 3:
						tfcw.setWeek4Qty(qty);
						break;
					case 4:
						tfcw.setWeek5Qty(qty);
						break;
					}
				}
			}
			if (!tfcw.save()) {
				isSave = false;
				info = info + "<font color=red>Error : Record not saved for Product " + product1.getValue()
						+ ".</font>";
			}
		}
		//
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
			if (source == login_orgField) {
				AD_Org_ID = 0;
				if (value != null) {
					AD_Org_ID = Integer.parseInt(("" + value));
				}

				//
				M_Product_Category_ID = 0;
				KeyNamePair[] prodCatFieldKeyNamePair = getProductCategory();
				prodCatField.removeAllItems();
				for (int i = 0; i < prodCatFieldKeyNamePair.length; i++) {
					prodCatField.appendItem(prodCatFieldKeyNamePair[i].getName(), prodCatFieldKeyNamePair[i]);
				}
				//
				clearViewPanel();
 				//addProductPanel(true);

			} else if (source == feedMill_orgField) {
				usr_feedMill_ID = 0;
				if (value != null) {
					usr_feedMill_ID = Integer.parseInt(("" + value));
				}
				//
				updateFeedMill();
				//
			}
		}
		//
	} // vetoableChange

	private void updateFeedMill() {

		for (int i = 0; i < ProductDataList.size(); i++) {
			Integer product_ID = (Integer) ProductDataList.get(i);

			ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);
			for (int j = 0; j < qtyListByProduct.size(); j++) {
				Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
				Checkbox cb = (Checkbox) qtyListByProductln.get(5);
				if (cb.isSelected()) {

					Listbox feedMillField = (Listbox) qtyListByProductln.get(3);
					updateFeedMillbyLoc(feedMillField);
				}
			}
			//
		}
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

	private void recalculateTotals() {

		totalQty = Env.ZERO;
		totalW1 = Env.ZERO;
		totalW2 = Env.ZERO;
		totalW3 = Env.ZERO;
		totalW4 = Env.ZERO;
		totalW5 = Env.ZERO;

		for (Object key : ProductQtyList.keySet()) {

			ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(key);

			for (int j = 0; j < qtyListByProduct.size(); j++) {

				Vector row = (Vector) qtyListByProduct.get(j);

				Textbox qtyField = (Textbox) row.get(1);
				Textbox w1 = (Textbox) row.get(6);
				Textbox w2 = (Textbox) row.get(7);
				Textbox w3 = (Textbox) row.get(8);
				Textbox w4 = (Textbox) row.get(9);
				Textbox w5 = (Textbox) row.get(10);

				try {
					if (!qtyField.getValue().isEmpty())
						totalQty = totalQty.add(new BigDecimal(qtyField.getValue()));

					if (!w1.getValue().isEmpty())
						totalW1 = totalW1.add(new BigDecimal(w1.getValue()));

					if (!w2.getValue().isEmpty())
						totalW2 = totalW2.add(new BigDecimal(w2.getValue()));

					if (!w3.getValue().isEmpty())
						totalW3 = totalW3.add(new BigDecimal(w3.getValue()));

					if (!w4.getValue().isEmpty())
						totalW4 = totalW4.add(new BigDecimal(w4.getValue()));

					if (!w5.getValue().isEmpty())
						totalW5 = totalW5.add(new BigDecimal(w5.getValue()));

				} catch (Exception e) {
					// ignore invalid number
				}
			}
		}

		totalQtyLabel.setValue(totalQty.toString());
		totalW1Label.setValue(totalW1.toString());
		totalW2Label.setValue(totalW2.toString());
		totalW3Label.setValue(totalW3.toString());
		totalW4Label.setValue(totalW4.toString());
		totalW5Label.setValue(totalW5.toString());
	}
}
