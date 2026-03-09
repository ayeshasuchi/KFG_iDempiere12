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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog1;
import org.compiere.model.CBFCalculateFeedQty;
import org.compiere.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.I_AD_Org;
import org.compiere.model.KfgDiscountCalc;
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
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

public class WFeedForecastEntry extends CBFSalesOrderForm
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFeedForecastEntry.class);

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	////////////////////////////////////////////////////////////////////////
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WFeedMillAssign"; // 16 Nov 13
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
	HtmlNativeComponent Componentstyle = null;
	//
	Panel h_ProductDataListPanel = new Panel();
	Grid h_ProductLayout = new Grid();
	Rows h_ProductRows = h_ProductLayout.newRows();
	Row h_ProductColRow = null;

	// =============================
	private Groupbox grpRightPanel = new Groupbox();
	Panel RightDataListPanel = new Panel();
	Grid RightProductLayout = new Grid();
	Rows RightProductRows = RightProductLayout.newRows();
	Row RightProductColRow = null;

	Panel h_RightDataListPanel = new Panel();
	Grid h_RightProductLayout = new Grid();
	Rows h_RightProductRows = h_RightProductLayout.newRows();
	Row h_RightProductColRow = null;
	// =============================
	private Groupbox grpMiddlePanel = new Groupbox();
	Panel MiddleDataListPanel = new Panel();
	Grid MiddleProductLayout = new Grid();
	Rows MiddleProductRows = MiddleProductLayout.newRows();
	Row MiddleProductColRow = null;
	// =============================
	private Groupbox BtnGroupbox = new Groupbox();
	// =============================
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label periodFromLabel = new Label("Period From");
	private Listbox periodFromField = new Listbox();
	private int periodFrom_ID = 0;

	private Label periodToLabel = new Label("Period To");
	private Listbox periodToField = new Listbox();
	private int periodTo_ID = 0;

	private Label typeLabel = new Label("Type");
	private Listbox typeField = new Listbox();
	int type_ID = 0;

	private Label prodCatLabel = new Label("Product Category");
	private Listbox prodCatField = new Listbox();
	private int M_Product_Category_ID = 0;

	private Label descLabel = new Label();
	private Textbox desc;
	private String description;// 18 Aug 09

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	//
	private WSearchEditor mProductSearch = null;
	int M_Product_ID = 0;

	/** List of all selectors */
	private ArrayList m_selectionProductList = new ArrayList();
	private ArrayList m_selectionRightList = new ArrayList();
	//
	ArrayList ProductDataList = new ArrayList();
	ArrayList rowProductDataList = new ArrayList();
	ArrayList PeriodList = new ArrayList();

	HashMap ProductQtyList = new HashMap();
	Vector vector_cbf_qtyList = new Vector();
	// =============================
	boolean isEntered = false; // 29 July 09
	int AD_Client_ID = 0;// 10 Aug 09
	// =============================
	GridFieldVO vo_1 = new GridFieldVO(Env.getCtx(), m_WindowNo, 0, 0, 0, false);
	GridField gf_1 = new GridField(vo_1);
	private GridTab m_mTab_1 = null;
	// =============================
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
	public WFeedForecastEntry() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true, false, false, false, false, false, true); // withText
			// confirmPanel = new ConfirmPanel(true); //withText
			confirmPanel.addButton("Save", "Save16.png");
			dynParameter();
			//
			createSelectionPanel();
			createMainPanel();

			addProductPanel();
			// addRightPanel();
			//

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	//
	boolean isShowNote = false;

	private void addProductPanel() {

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
		m_selectionProductList.clear();
		//

		ProductDataList.clear();
		rowProductDataList.clear();
		getProductData();
		makeProductQtyList();
		//
		isShowNote = false;
		if (ProductDataList.size() > 0 && periodFrom_ID > 0 && periodTo_ID > 0) { // header
			//
			h_ProductColRow = h_ProductRows.newRow();
			h_ProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			//
			if (type_ID > 0) {

				MRefList rf = new MRefList(Env.getCtx(), type_ID, null);

				if (rf.getValue().equals("C")) {
					cbf_ProductColRow = cbf_ProductRows.newRow();
				}
				// cbf_ProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
			}

			//
			Label t = new Label("Select");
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
			h_ProductColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold;color: blue;");

			if (type_ID > 0) {

				MRefList rf = new MRefList(Env.getCtx(), type_ID, null);

				if (rf.getValue().equals("C")) {
					t = new Label("CBF Bird Qty");
					cbf_ProductColRow.appendCellChild(t.rightAlign(), 6);
					t.setStyle("font-weight:bold;color: blue;");
				}
			}

			// period name
			for (int i = 0; i < PeriodList.size(); i++) {
				Vector line = (Vector) PeriodList.get(i);
				t = new Label("" + line.get(1) + " (MT)");
				h_ProductColRow.appendCellChild(t, 2);
				t.setStyle("font-weight:bold;color: blue;");

				//

				if (type_ID > 0) {

					MRefList rf = new MRefList(Env.getCtx(), type_ID, null);

					if (rf.getValue().equals("C")) {
						Textbox cbf_qtyField = (Textbox) vector_cbf_qtyList.get(i);
						cbf_ProductColRow.appendCellChild(cbf_qtyField, 2);
						cbf_qtyField.addEventListener(Events.ON_CHANGE, this);
						ZKUpdateUtil.setWidth(cbf_qtyField, "100%");

						if (i % 2 == 0)
							cbf_qtyField.setStyle("font-weight:bold; background-color: #EDF4F2;text-align:right");
						else
							cbf_qtyField.setStyle("font-weight:bold; background-color: #f4edef;text-align:right");
					}
				}

				//
			}

			for (int i = 0; i < ProductDataList.size(); i++) {
				Integer product_ID = (Integer) ProductDataList.get(i);
				displayProductRow(i, product_ID);
				//
			}
			//

			//

			if (PeriodList.size() > 12) {
				/*
				 * h_ProductDataListPanel.
				 * setStyle("height:10%  ;top:8%;  width:200%; position:absolute;");
				 * cbf_ProductDataListPanel.
				 * setStyle("height:10%  ;top:18%;  width:200%; position:absolute;");
				 * ProductDataListPanel.
				 * setStyle("height:80%; top:28%; width:200%;  overflow-y:scroll;position:absolute;"
				 * ); grpProductPanel
				 * .setStyle("height:65%;overflow-y: hidden;overflow-x: scroll;position:absolute;width:99%;"
				 * );
				 */
			} else {
				h_ProductDataListPanel.setStyle("height:10% ; top:8%;  width:99%; position:absolute;");
				cbf_ProductDataListPanel.setStyle("height:10%  ;top:18%;  width:99%; position:absolute;");
				ProductDataListPanel.setStyle("height:80%; top:28%; width:99%; overflow:auto;position:absolute;");
				grpProductPanel.setStyle("height:65%;position:absolute;width:99%;");
			}

			//

			if (type_ID > 0) {

				MRefList rf = new MRefList(Env.getCtx(), type_ID, null);

				if (!rf.getValue().equals("C")) {
					ProductDataListPanel.setTop("18%");
				} else {
					ProductDataListPanel.setTop("28%");
				}
			}
			//
			// color panel
			if (isShowNote) {
				leftBottom_ProductDataListPanel.appendChild(leftBottom_ProductLayout);
				leftBottom_grpProductPanel.appendChild(leftBottom_ProductDataListPanel);

				leftBottom_ProductColRow = leftBottom_ProductRows.newRow();
				leftBottom_ProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
				//
				t = new Label("Red: Waiting For Approval");
				leftBottom_ProductColRow.appendCellChild(t, 5);
				t.setStyle("font-weight:bold;color: red;");
				
				t = new Label("Green: Approved");
				leftBottom_ProductColRow.appendCellChild(t, 5);
				t.setStyle("font-weight:bold;color: green;");
			}
			//
		}
	}

	private void displayProductRow(int i, Integer product_ID) {

		MProduct mp = new MProduct(Env.getCtx(), product_ID, null);

		//
		ProductColRow = ProductRows.newRow();
		if (i % 2 == 0)
			ProductColRow.setStyle("border-width:0.1px;background:#cfe0e8");
		else
			ProductColRow.setStyle("border-width:0.1px;background: #BBD9E8");

		rowProductDataList.add(ProductColRow);

		String aa = "";
		Label t = new Label(aa);
		//
		Checkbox cb = new Checkbox();
		cb.addActionListener(this);
		ProductColRow.appendCellChild(cb, 1);
		m_selectionProductList.add(cb);
		//
		t = new Label(mp.getValue());
		ProductColRow.appendCellChild(t, 2);

		t = new Label(mp.getName());
		ProductColRow.appendCellChild(t, 3);
		//

		// Executions.getCurrent().setAttribute("zk.suspendUpdate", Boolean.TRUE);

		ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);
		for (int j = 0; j < qtyListByProduct.size(); j++) {
			Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
			Textbox qtyField = (Textbox) qtyListByProductln.get(1);
			boolean isWaitingForVetting = (boolean) qtyListByProductln.get(2);
			int T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
			//
			ProductColRow.appendCellChild(qtyField, 2);
			ZKUpdateUtil.setWidth(qtyField, "100%");
			// qtyField.setStyle("font-weight:bold; color: green; background-color:
			// #EDF4F2;");

			qtyField.setReadonly(true);

			if (j % 2 == 0)
				qtyField.setStyle("font-weight:bold; background-color: #EDF4F2;text-align:right");
			else
				qtyField.setStyle("font-weight:bold; background-color: #f4edef;text-align:right");

			if (isWaitingForVetting) {
				qtyField.setStyle("font-weight:bold; background-color: #f4edef;text-align:right; color: red;");
				qtyField.setReadonly(true);

				isShowNote = true;
			}else {
				if (T_FeedRequest_ID > 0) {
					X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);
					if(feedReq.isApproved()) {
						qtyField.setStyle("font-weight:bold; background-color: #f4edef;text-align:right; color: green;");
						isShowNote = true;
					}										
				}
			}
			
			//
			MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
			if (rf.getValue().equals("C")) {
				qtyField.setReadonly(true);
			}
			//
		}
		// Executions.getCurrent().removeAttribute("zk.suspendUpdate");

	}

	private void makeProductQtyList() {

		ProductQtyList.clear();
		//
		int T_FeedRequest_ID = 0;
		for (int i = 0; i < ProductDataList.size(); i++) {
			Integer product_ID = (Integer) ProductDataList.get(i);
			//
			ArrayList qtyListByProduct = new ArrayList();

			//
			for (int j = 0; j < PeriodList.size(); j++) {
				//
				Vector line = (Vector) PeriodList.get(j);
				int period_ID = (Integer) line.get(0);
				boolean isWaitingForVetting = false;
				//
				MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
				//
				String sql = " select feedr.T_FeedRequest_ID from T_FeedRequest feedr where feedr.AD_Org_ID = "
						+ AD_Org_ID + " and feedr.m_product_ID =" + product_ID + " and  feedr.C_Period_ID = "
						+ period_ID + " and feedr.FeedReqType = '" + rf.getValue() + "' " + "  ";
				T_FeedRequest_ID = DB.getSQLValue(null, sql);

				Vector qtyListByProduct_v = new Vector();
				qtyListByProduct_v.add(T_FeedRequest_ID); // pick existing ID //0

				Textbox qtyField = new Textbox(); // calculator take more space

				Textbox current_qtyField = new Textbox();
				current_qtyField.setValue("" + Env.ZERO);
				//
				if (T_FeedRequest_ID > 0) {
					X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);
					qtyField.setValue("" + feedReq.getTargetQty());
					current_qtyField.setValue("" + feedReq.getTargetQty());

					Textbox cbf_qtyField = (Textbox) vector_cbf_qtyList.get(j);
					cbf_qtyField.setValue("" + feedReq.getbird_qty());

					isWaitingForVetting = feedReq.isWaitingForVetting();

				} else {

				}
				qtyListByProduct_v.add(qtyField); // 1
				qtyListByProduct_v.add(isWaitingForVetting); // 2

				qtyListByProduct_v.add(current_qtyField); // 3

				qtyListByProduct.add(qtyListByProduct_v);
				//
			}
			//
			ProductQtyList.put(product_ID, qtyListByProduct);
		}
		//
	}

	private void addMiddlePanel() {

		if (grpMiddlePanel != null)
			grpMiddlePanel.getChildren().clear();
		if (MiddleDataListPanel != null)
			MiddleDataListPanel.getChildren().clear();
		if (MiddleProductRows != null) {
			MiddleProductRows.getChildren().clear();
		}
		if (MiddleProductColRow != null) {
			MiddleProductColRow.getChildren().clear();
		}
		//

		grpMiddlePanel.getChildren().clear();

		MiddleDataListPanel.setStyle("width:100%; height:100%;  overflow:auto");
		MiddleDataListPanel.appendChild(MiddleProductLayout);
		grpMiddlePanel.appendChild(MiddleDataListPanel);

		MiddleProductColRow = MiddleProductRows.newRow();
		MiddleProductColRow.appendCellChild(addbtn, 2);
		addbtn.addActionListener(this);
		addbtn.setStyle("background: #B0E0E6; font-weight: bold; color: blue;");
	}

	private void addRightPanel() {
		if (grpRightPanel != null)
			grpRightPanel.getChildren().clear();
		if (RightDataListPanel != null)
			RightDataListPanel.getChildren().clear();
		if (RightProductRows != null) {
			RightProductRows.getChildren().clear();
		}
		if (RightProductColRow != null) {
			RightProductColRow.getChildren().clear();
		}
		//
		if (h_RightDataListPanel != null)
			h_RightDataListPanel.getChildren().clear();
		if (h_RightProductRows != null) {
			h_RightProductRows.getChildren().clear();
		}
		if (h_RightProductColRow != null) {
			h_RightProductColRow.getChildren().clear();
		}
		//

		Caption title1 = new Caption("Move Product");
		grpRightPanel.getChildren().clear();
		grpRightPanel.appendChild(title1);

		//
		grpRightPanel.appendChild(h_RightDataListPanel);
		h_RightDataListPanel.appendChild(h_RightProductLayout);
		//
		RightDataListPanel.setStyle("width:100%; height:90%;  overflow:auto");
		RightDataListPanel.appendChild(RightProductLayout);
		grpRightPanel.appendChild(RightDataListPanel);
		//
		m_selectionRightList.clear();
		//
		if (moveEntryList.size() > 0) {
			h_RightProductColRow = h_RightProductRows.newRow();
			h_RightProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			Label t = new Label("Select");
			h_RightProductColRow.appendCellChild(t, 1);

			t = new Label("Product");
			h_RightProductColRow.appendCellChild(t, 2);

			t = new Label("New Attribute");
			h_RightProductColRow.appendCellChild(t, 2);

			t = new Label("Move Qty");
			h_RightProductColRow.appendCellChild(t, 2);

		}

		for (int i = 0; i < moveEntryList.size(); i++) {
			Vector line = (Vector) moveEntryList.get(i);
			displayRightExistingData(line, i);
		}
		//
	}

	private void displayRightExistingData(Vector line, int loc) {
		int attr_ID = (Integer) line.get(0);
		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);

		BigDecimal qtyOnHand = (BigDecimal) line.get(1);

		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
		WPAttributeEditor_custom productAttribute_1 = (WPAttributeEditor_custom) line.get(2);

		WNumberEditor moveQtyField = (WNumberEditor) line.get(3);

		//
		RightProductColRow = RightProductRows.newRow();
		if (loc % 2 == 0)
			RightProductColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			RightProductColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		String aa = "";

		Label t = new Label(aa);

		Checkbox cb = new Checkbox();
		cb.addActionListener(this);
		RightProductColRow.appendCellChild(cb, 1);
		m_selectionRightList.add(cb);
		cb.setSelected(true);

		aa = mp.getName();
		t = new Label(aa);
		RightProductColRow.appendCellChild(t, 2);

		aa = attr.getDescription();
		t = new Label(aa);
		// RightProductColRow.appendCellChild(t, 2);

		aa = "" + qtyOnHand;
		t = new Label(aa);
		// RightProductColRow.appendCellChild(t, 1);

		t = new Label("New Attribute");
		RightProductColRow.appendCellChild(productAttribute_1.getComponent(), 2);
		ZKUpdateUtil.setWidth(productAttribute_1.getComponent(), "100%");
		productAttribute_1.setReadWrite(false);

		t = new Label("Move Qty");
		RightProductColRow.appendCellChild(moveQtyField.getComponent(), 2);
		ZKUpdateUtil.setWidth(moveQtyField.getComponent(), "100%");
	}

	private void displayLeftExistingData(Vector line, int loc) {

		int attr_ID = (Integer) line.get(0);
		MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), attr_ID, null);

		BigDecimal qtyOnHand = (BigDecimal) line.get(1);

		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
		WPAttributeEditor_custom productAttribute_1 = (WPAttributeEditor_custom) line.get(2);

		WNumberEditor moveQtyField = (WNumberEditor) line.get(3);

		//
		ProductColRow = ProductRows.newRow();
		if (loc % 2 == 0)
			ProductColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			ProductColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		String aa = "";

		Label t = new Label(aa);

		Checkbox cb = new Checkbox();
		cb.addActionListener(this);
		ProductColRow.appendCellChild(cb, 1);
		m_selectionProductList.add(cb);

		aa = mp.getName();
		t = new Label(aa);
		ProductColRow.appendCellChild(t, 2);

		aa = attr.getDescription();
		t = new Label(aa);
		ProductColRow.appendCellChild(t, 2);

		if (mp.getC_UOM().getName().equals("Each")) {
			qtyOnHand = qtyOnHand.setScale(0, BigDecimal.ROUND_HALF_EVEN);
		} else {
			qtyOnHand = qtyOnHand.setScale(2, BigDecimal.ROUND_HALF_EVEN);
		}
		aa = "" + qtyOnHand;
		t = new Label(aa);
		ProductColRow.appendCellChild(t.rightAlign(), 1);

		t = new Label("New Attribute");
		ProductColRow.appendCellChild(productAttribute_1.getComponent(), 2);
		ZKUpdateUtil.setWidth(productAttribute_1.getComponent(), "100%");

		t = new Label("Move Qty");
		ProductColRow.appendCellChild(moveQtyField.getComponent(), 2);
		ZKUpdateUtil.setWidth(moveQtyField.getComponent(), "100%");

		if (attr_ID <= 0 && mp.getM_AttributeSet_ID() > 0) {
			cb.setSelected(false);
			productAttribute_1.setReadWrite(false);
			moveQtyField.setReadWrite(false);
		}
	}

	private void getProductData() {
		ProductDataList.clear();

		//
		String sql = "select mp.m_product_ID from m_product mp  " 
				+ " where"
				+ " coalesce(mp.ref_m_product_id,0) <= 0\n"
				//+ "      and length( coalesce(mp.reference_m_product,'') )  <= 0\n "
				+ "		and mp.M_Product_Category_ID = " + M_Product_Category_ID 
				+" and isstocked='N' and isbom='N'  "
				/*
				+ "      and exists "
				+ "  (select m_product_category_ID from m_product_category mpc where "
				+ " 		mp.M_Product_Category_ID = mpc.M_Product_Category_ID "
				+ "			and mpc.m_product_category_id in(WITH RECURSIVE "
				+ "				 included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "
				+ "						SELECT m_product_category_id, m_product_category_parent_id FROM "
				+ "						m_product_category WHERE name = 'Feed' and ad_client_id = " + AD_Client_ID
				+ "						 UNION "
				+ "					SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
				+ "						FROM included_m_product_category pcr, m_product_category pc "
				+ "						WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
				+ "						SELECT m_product_category_id "
				+ "						FROM included_m_product_category)" + ") "
				*/
				// + " fetch first 50 row only "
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

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		//

		String ValidationCode = "AD_Org.AD_Org_ID in"
				+ " (  select aoi.AD_Org_ID from AD_OrgInfo aoi where aoi.type = '@type@' " + " )" + " ";

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2163, DisplayType.TableDir,
				Env.getLanguage(Env.getCtx()), "AD_Org_ID", 0, false, ValidationCode);

		// MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163,
		// DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//
		int AD_Column_ID = COLUMN_FACT_ACCT_M_PRODUCT_ID; // COLUMN_C_INVOICELINE_M_PRODUCT_ID = 3840;
		MLookup lookupProduct = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID,
				DisplayType.Search);
		mProductSearch = new WSearchEditor("M_Product_ID", false, false, true, lookupProduct);
		mProductSearch.addValueChangeListener(this);

		//
		feedmethod = new CBFCalculateFeedQty();
		//
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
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
		orgLabel.setStyle("font-weight:bold; color: blue;");
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		// orgField.setValue(AD_Org_ID);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgField.addValueChangeListener(this);
		//
		KeyNamePair[] periodKeyNamePair = getPeriod();
		periodFromField.setRows(1);
		periodFromField.setMold("select");
		periodFromField.setName("selectionLocator");

		for (int i = 0; i < periodKeyNamePair.length; i++) {
			periodFromField.appendItem(periodKeyNamePair[i].getName(), periodKeyNamePair[i]);
		}
		row1.appendCellChild(periodFromLabel, 1);
		row1.appendCellChild(periodFromField, 3);
		periodFromField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(periodFromField, "100%");
		periodFromLabel.setStyle("font-weight:bold; color: blue;");
		//
		periodToField.setRows(1);
		periodToField.setMold("select");
		periodToField.setName("selectionLocator");

		for (int i = 0; i < periodKeyNamePair.length; i++) {
			periodToField.appendItem(periodKeyNamePair[i].getName(), periodKeyNamePair[i]);
		}
		// row1.appendCellChild(periodToLabel, 1);
		// row1.appendCellChild(periodToField, 3);
		periodToField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(periodToField, "100%");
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
		String sql = "select arl.ad_ref_list_ID , arl.name\n"
				+ "from ad_reference ar join ad_ref_list arl on (arl.ad_reference_id = ar.ad_reference_id)\n"
				+ "where ar.name = 'FeedReqType' " + " ";
		return DB.getKeyNamePairs(sql, true);
	}

	//
	private KeyNamePair[] getPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Period_ID,name from C_Period where isActive='Y' " + " and ad_client_id=" + AD_Client_ID
		// + " and startdate::date >= '2025-01-01'::date and enddate::date <=
		// '2025-12-31'::date "
				+ " and startdate::date >= (DATE_TRUNC('month', CURRENT_DATE))"
				+ " order by C_year_ID desc,periodNo desc ";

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
		String sql = "" + "SELECT M_Product_Category_ID,Name  FROM  M_Product_Category  " + "WHERE  AD_Client_ID="
				+ AD_Client_ID + " AND IsActive = 'Y' " + "  and  m_product_category_id in(WITH RECURSIVE "
				+ "				 included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "
				+ "						SELECT m_product_category_id, m_product_category_parent_id FROM "
				+ "						m_product_category WHERE name = 'Feed' and ad_client_id = " + AD_Client_ID
				+ "						 UNION "
				+ "					SELECT pc.m_product_category_id, pc.m_product_category_parent_id "
				+ "						FROM included_m_product_category pcr, m_product_category pc "
				+ "						WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "
				+ "						SELECT m_product_category_id "
				+ "						FROM included_m_product_category)" + " " + "  ORDER BY Name";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		m_selectionProductList.clear();

		grpMiddlePanel.setStyle(
				"height:10%; width:15%; left:35%; top:85%; position:absolute;overflow:auto;background:#F5F5F5");
		grpRightPanel
				.setStyle("height: 60%; width:45%; left:56%;  position:absolute;overflow:auto;background: #c7d8ed");
		//
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpProductPanel);
		//
		Componentstyle = new HtmlNativeComponent("style");
		Componentstyle.setPrologContent(
				".no-border-groupbox .z-groupbox-header, .no-border-groupbox .z-groupbox-content {width: 202% !important;}");

		form.appendChild(leftBottom_grpProductPanel);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		confirmPanel.setStyle("border: normal;position:absolute; top:90%;left: 70%; right:1%;overflow:auto");
		leftBottom_grpProductPanel
				.setStyle("height: 10%; width:45%; top:90%; left:0%;  position:absolute;overflow:auto; ");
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
			addProductData();

		} else if (source == periodFromField || source == periodToField) {
			makePeriodList();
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
			if (type_ID > 0) {
				MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
				Env.setContext(Env.getCtx(), m_WindowNo, "type", rf.getValue());
			}
			//
			orgField.setValue(null);
			AD_Org_ID = 0;
			orgField.actionRefresh();
			//

			addProductPanel();
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();

			//
			if (btnName != null && btnName.equals("btnOk")) {
				isCheck_approval();
			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else if (btnName != null && btnName.equals("btnSave")) {
				isCheck_Save();
			}
		} else if (vector_cbf_qtyList.contains(source)) {
			//
			int loc = vector_cbf_qtyList.indexOf(source);
			//
			Textbox cbf_qtyField = (Textbox) source;
			BigDecimal cbf_birdQty = Env.ZERO;
			if (cbf_qtyField.getValue() != null) {
				try {
					cbf_birdQty = new BigDecimal(cbf_qtyField.getValue());
				} catch (Exception e1) {
					cbf_birdQty = Env.ZERO;
				}
			}
			//

			//
			for (int i = 0; i < ProductDataList.size(); i++) {
				Integer product_ID = (Integer) ProductDataList.get(i);

				MProduct mp = new MProduct(Env.getCtx(), product_ID, null);
				BigDecimal calculateFeedQty = Env.ZERO;
				if (mp.getName().contains("Starter")) {
					calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "Starter", 0);
				} else if (mp.getName().contains("Pellet")) {
					calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "GrowerPellet", 0);
				} else if (mp.getName().contains("Crumble")) {
					calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "GrowerCrumble", 0);
				} else if (mp.getName().contains("Grower")) {
					calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "GrowerCrumble", 0);
				} else if (mp.getName().contains("Finisher")) {
					calculateFeedQty = feedmethod.getFeedQty(get_TrxName(), cbf_birdQty, "Finisher", 32);
				}
				
				if(calculateFeedQty != null && calculateFeedQty.signum() != 0) {
					calculateFeedQty = calculateFeedQty.divide(new BigDecimal(1000),2,BigDecimal.ROUND_HALF_UP); // in MT
				}
				
				ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);
				Vector qtyListByProductln = (Vector) qtyListByProduct.get(loc);
				Textbox qtyField = (Textbox) qtyListByProductln.get(1);
				qtyField.setValue("" + calculateFeedQty);
				//
			}
		}

		else {

		}
	} // actionPerformed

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
		m_selectionProductList.clear();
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
			orgFieldvalue = orgField.getValue();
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
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
					+ "";

			givenMovementList_msg = givenMovementList_msg + "<td><font size=1>Product</font></td>";
			// period
			for (int i = 0; i < PeriodList.size(); i++) {
				Vector line = (Vector) PeriodList.get(i);
				givenMovementList_msg = givenMovementList_msg + "<td><font size=1>" + line.get(1) + "</font></td>";
			}
			//
			givenMovementList_msg = givenMovementList_msg + "</tr>";

			String productName = "";
			MProduct product1 = null;
			int M_Product_ID = 0;
			BigDecimal requestQty = Env.ZERO;
			BigDecimal old_requestQty = Env.ZERO;

			HashMap hm = new HashMap();
			moveMap.clear();
			//
			int T_FeedRequest_ID = 0;
			boolean isAtLeastOneSelected = false;
			boolean isQtyAtLeastOneSelected = false;
			int new_attr_ID = 0;
			for (int i = 0; i < m_selectionProductList.size(); i++) {
				if (isSelectionSelected(m_selectionProductList.get(i))) {
					//
					isAtLeastOneSelected = true;
					//
					M_Product_ID = 0;
					product1 = null;
					requestQty = Env.ZERO;
					old_requestQty = Env.ZERO;
					//
					M_Product_ID = (Integer) ProductDataList.get(i);
					product1 = new MProduct(Env.getCtx(), M_Product_ID, null);

					givenMovementList_msg = givenMovementList_msg + "<tr>" + "<td BGCOLOR='#4E9258'><font size=-2>"
							+ product1.getValue() + "</font></td>";

					//
					ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(M_Product_ID);
					for (int j = 0; j < qtyListByProduct.size(); j++) {
						Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
						T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
						Textbox qtyField = (Textbox) qtyListByProductln.get(1);

						Textbox old_qtyField = (Textbox) qtyListByProductln.get(3);

						if (qtyField.getValue() != null) {
							try {
								requestQty = new BigDecimal(qtyField.getValue());
								old_requestQty = new BigDecimal(old_qtyField.getValue());
								//
								if (T_FeedRequest_ID > 0) {
									X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);
									if (!feedReq.isWaitingForVetting() && old_requestQty.compareTo(requestQty) != 0) {
										isQtyAtLeastOneSelected = true;
									}
								} else {// new record
									isQtyAtLeastOneSelected = true;
								}
							} catch (Exception e) {
								requestQty = Env.ZERO;
							}
						}
						//
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#66FFCC'><font size=-2>"
								+ requestQty + "</font></td>";
						//
					}
					givenMovementList_msg = givenMovementList_msg + "</tr>";
					//
				}
			}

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

			BigDecimal qty3 = Env.ZERO;
			Set entries = moveMap.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Map.Entry entry = (Map.Entry) it.next();
				Vector v1 = new Vector();
				v1 = (Vector) entry.getValue();
				String prodVal = (String) v1.get(0);
				BigDecimal qty1 = (BigDecimal) v1.get(1);
				String str = prodVal + ":" + qty1;
				qty3 = qty3.add(qty1);
			}

			givenMovementList_msg = givenMovementList_msg + "</td></tr>";
			// givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
			// + "<td BGCOLOR='#00CC99'><font size=-2>Total Product:</font></td>"
			// + "<td BGCOLOR='#33FF00'colspan=2><font size=-2>" + qty3 + "</font></td>" +
			// "</tr>" + "";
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
		makePeriodList();
		addProductPanel();
	}

	private void makePeriodList() {

		PeriodList.clear();
		vector_cbf_qtyList.clear();

		//
		periodFrom_ID = 0;
		ListItem listitemproduct = periodFromField.getSelectedItem();
		Object productFieldvalue = null;
		KeyNamePair productFieldKeyNamePair = null;
		if (listitemproduct != null) {
			productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
			productFieldvalue = productFieldKeyNamePair.getKey();
			periodFrom_ID = Integer.valueOf(productFieldvalue + "").intValue();
		}
		//
		periodTo_ID = 0;
		listitemproduct = periodToField.getSelectedItem();
		productFieldvalue = null;
		productFieldKeyNamePair = null;
		if (listitemproduct != null) {
			productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
			productFieldvalue = productFieldKeyNamePair.getKey();
			periodTo_ID = Integer.valueOf(productFieldvalue + "").intValue();
		}
		//
		String sql = "select cp.C_Period_ID, cp.name" + "  from c_period cp where cp.C_period_ID between "
				+ periodFrom_ID + " and " + (periodFrom_ID + 11)
				// + periodTo_ID
				+ " order by  cp.C_Period_ID ";
		//
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				//
				PeriodList.add(line);
				//

				Textbox cbf_qtyField = new Textbox(); // calculator take more space
				vector_cbf_qtyList.add(cbf_qtyField);

				//
				periodTo_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

	private void addSelectedLineForMove() {

		boolean isOkay = checkingSelectedLineForMove();
		if (!isOkay)
			return;

		int M_AttributeSetInstance_ID = 0;
		int M_Product_ID = 0;
		//
		for (int i = 0; i < ProductDataList.size(); i++) {

			if (isSelectionSelected(m_selectionProductList.get(i))) {
				Vector line = (Vector) ProductDataList.get(i);
				WPAttributeEditor_custom productAttribute_old = (WPAttributeEditor_custom) line.get(2);
				WNumberEditor moveQtyField_old = (WNumberEditor) line.get(3);
				//
				M_AttributeSetInstance_ID = 0;

				Object m_attributesetInsValue1 = (Object) (productAttribute_old).getValue();
				if (m_attributesetInsValue1 != null) {
					M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue1 + "").intValue();
				}

				if (M_AttributeSetInstance_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Attribute");
					return;
				}

				BigDecimal moveQty = Env.ZERO;
				if (moveQtyField_old.getValue() != null) {
					moveQty = (BigDecimal) moveQtyField_old.getValue();
				}
				//
				if (moveQty.compareTo(Env.ZERO) != 1) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Move Qty");
					return;
				}
				//
				Vector eline = new Vector();
				eline.add((Integer) line.get(0)); // 0
				eline.add((BigDecimal) line.get(1)); // 1
				//

				WPAttributeEditor_custom productAttribute_1 = new WPAttributeEditor_custom(m_mTab_1, gf_1,
						(Integer) line.get(0), 0, 0);
				productAttribute_1.setValue(M_AttributeSetInstance_ID);
				productAttribute_1.getComponent().setText(productAttribute_old.getComponent().getText());
				productAttribute_1.addValueChangeListener(this);
				// productAttribute_1.setM_Product_ID((Integer) line.get(0));
				eline.add(productAttribute_1); // 2
				//
				WNumberEditor moveQtyField = new WNumberEditor();
				eline.add(moveQtyField); // 3
				if (moveQtyField_old != null) {
					moveQtyField.setValue(moveQtyField_old.getValue());
				}
				//
				M_Product_ID = (Integer) line.get(4);
				eline.add(M_Product_ID); // 4
				//
				moveEntryList.add(eline);
			}
		}

		addRightPanel();

		clearLeftPanel();
	}

	private boolean checkingSelectedLineForMove() {
		//
		int M_AttributeSetInstance_ID = 0;
		int M_Product_ID = 0;
		//
		for (int i = 0; i < ProductDataList.size(); i++) {
			if (isSelectionSelected(m_selectionProductList.get(i))) {
				Vector line = (Vector) ProductDataList.get(i);
				WPAttributeEditor_custom productAttribute_old = (WPAttributeEditor_custom) line.get(2);
				WNumberEditor moveQtyField_old = (WNumberEditor) line.get(3);
				//
				M_AttributeSetInstance_ID = 0;

				Object m_attributesetInsValue1 = (Object) (productAttribute_old).getValue();
				if (m_attributesetInsValue1 != null) {
					M_AttributeSetInstance_ID = Integer.valueOf(m_attributesetInsValue1 + "").intValue();
				}

				if (M_AttributeSetInstance_ID <= 0) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Attribute");
					return false;
				}

				BigDecimal moveQty = Env.ZERO;
				if (moveQtyField_old.getValue() != null) {
					moveQty = (BigDecimal) moveQtyField_old.getValue();
				}
				//
				if (moveQty.compareTo(Env.ZERO) != 1) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Move Qty");
					return false;
				}
			}
		}

		return true;
	}

	private void clearLeftPanel() {

		for (int i = 0; i < ProductDataList.size(); i++) {

			if (isSelectionSelected(m_selectionProductList.get(i))) {
				Vector line = (Vector) ProductDataList.get(i);
				WPAttributeEditor_custom productAttribute_old = (WPAttributeEditor_custom) line.get(2);
				WNumberEditor moveQtyField_old = (WNumberEditor) line.get(3);

				Checkbox cb = (Checkbox) m_selectionProductList.get(i);
				cb.setSelected(false);
				//
				productAttribute_old.setValue(null);
				//
				moveQtyField_old.setValue(null);
				//
			}
		}
	}

	HashMap moveMap = new HashMap(); // 12 Oct 09
	boolean isSave = false;

	private void isCheck_approval() {

		if (isEntered) {
			return;
		} else {
			isEntered = true;
		}

		try {

			Timestamp dateRequested = (Timestamp) dateField.getValue();

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;// 29 July 09
				return;
			}

			//
			Object orgFieldvalue = null;
			orgFieldvalue = orgField.getValue();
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
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
					+ "";

			givenMovementList_msg = givenMovementList_msg + "<td><font size=1>Product</font></td>";
			// period
			for (int i = 0; i < PeriodList.size(); i++) {
				Vector line = (Vector) PeriodList.get(i);
				givenMovementList_msg = givenMovementList_msg + "<td><font size=1>" + line.get(1) + "</font></td>";
			}
			//
			givenMovementList_msg = givenMovementList_msg + "</tr>";

			String productName = "";
			MProduct product1 = null;
			int M_Product_ID = 0;
			BigDecimal requestQty = Env.ZERO;
			BigDecimal old_requestQty = Env.ZERO;

			HashMap hm = new HashMap();
			moveMap.clear();
			//
			int T_FeedRequest_ID = 0;
			boolean isAtLeastOneSelected = false;
			boolean isQtyAtLeastOneSelected = false;
			int new_attr_ID = 0;
			for (int i = 0; i < m_selectionProductList.size(); i++) {
				if (isSelectionSelected(m_selectionProductList.get(i))) {
					//
					isAtLeastOneSelected = true;
					//
					M_Product_ID = 0;
					product1 = null;
					requestQty = Env.ZERO;
					old_requestQty = Env.ZERO;
					//
					M_Product_ID = (Integer) ProductDataList.get(i);
					product1 = new MProduct(Env.getCtx(), M_Product_ID, null);

					givenMovementList_msg = givenMovementList_msg + "<tr>" + "<td BGCOLOR='#4E9258'><font size=-2>"
							+ product1.getValue() + "</font></td>";

					//
					ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(M_Product_ID);
					for (int j = 0; j < qtyListByProduct.size(); j++) {
						Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
						T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
						Textbox qtyField = (Textbox) qtyListByProductln.get(1);

						Textbox old_qtyField = (Textbox) qtyListByProductln.get(3);

						if (qtyField.getValue() != null) {
							try {
								requestQty = new BigDecimal(qtyField.getValue());
								old_requestQty = new BigDecimal(old_qtyField.getValue());
								//
								if (T_FeedRequest_ID > 0) {
									X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);
									//
									if (feedReq.isWaitingForVetting()) {

										givenMovementList_msg = givenMovementList_msg
												+ "<td BGCOLOR='#66FFCC'><font size=-2>" + requestQty + "</font></td>";

										continue;
									}
									//
									if (feedReq.getChecked_By_ID() > 0 && old_requestQty.equals(requestQty)) {

										givenMovementList_msg = givenMovementList_msg
												+ "<td BGCOLOR='#66FFCC'><font size=-2>" + requestQty + "</font></td>";
										continue;
									}
									isQtyAtLeastOneSelected = true;

								} else {// new record
									isQtyAtLeastOneSelected = true;
								}
							} catch (Exception e) {
								requestQty = Env.ZERO;
							}
						}
						//
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#66FFCC'><font size=-2>"
								+ requestQty + "</font></td>";
						//
					}
					givenMovementList_msg = givenMovementList_msg + "</tr>";
					//
				}
			}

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

			BigDecimal qty3 = Env.ZERO;
			Set entries = moveMap.entrySet();
			Iterator it = entries.iterator();
			while (it.hasNext()) {
				Map.Entry entry = (Map.Entry) it.next();
				Vector v1 = new Vector();
				v1 = (Vector) entry.getValue();
				String prodVal = (String) v1.get(0);
				BigDecimal qty1 = (BigDecimal) v1.get(1);
				String str = prodVal + ":" + qty1;
				qty3 = qty3.add(qty1);
			}

			givenMovementList_msg = givenMovementList_msg + "</td></tr>";
			// givenMovementList_msg = givenMovementList_msg + "" + "<tr>"
			// + "<td BGCOLOR='#00CC99'><font size=-2>Total Product:</font></td>"
			// + "<td BGCOLOR='#33FF00'colspan=2><font size=-2>" + qty3 + "</font></td>" +
			// "</tr>" + "";
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							try {
								cmd_save_approval();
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
									info = ""
											// + "<font color=blue face=verdana>Make sure your printer is
											// ready.</font><br>"
											+ "<font size=2 face=verdana>" + info + "</n>";

									try {
										FDialog.ask(m_WindowNo, form, info, new Callback<Boolean>() {

											@Override
											public void onCallback(Boolean result) {
												if (result) {
												} else {
												}
											}
										});
									} catch (Exception e2) {
										// TODO: handle exception
									}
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
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		if (source == allselectField) {
			for (int i = 0; i < m_selectionProductList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionProductList.get(i);
				cb.setSelected(isSelectionSelected(source));				
				//
				updateSelection(i,source);				
			}
		} else {
			for (int i = 0; i < m_selectionProductList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionProductList.get(i);

				if (source == cb) {
					updateSelection(i,source);
				}
			}
			//
		}
	} // cmd_selection

	private void updateSelection(int i, Object source) {
		
		Integer product_ID = (Integer) ProductDataList.get(i);
		ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(product_ID);
		for (int j = 0; j < qtyListByProduct.size(); j++) {
			Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
			Textbox qtyField = (Textbox) qtyListByProductln.get(1);
			boolean isWaitingForVetting = (boolean) qtyListByProductln.get(2);
			//

			if (isSelectionSelected(source)) {

				if (i % 2 == 0) {
					if (j % 2 == 0)
						qtyField.setStyle(
								"font-weight:bold; background-color: #EDF4F2;text-align:right; border: 2px solid #6a1976; ");
					else
						qtyField.setStyle(
								"font-weight:bold; background-color: #f4edef;text-align:right;border: 2px solid #6a1976; ");
				} else {

					if (j % 2 == 0)
						qtyField.setStyle(
								"font-weight:bold; background-color: #EDF4F2;text-align:right; border: 2px solid #e75a23; ");
					else
						qtyField.setStyle(
								"font-weight:bold; background-color: #f4edef;text-align:right;border: 2px solid #e75a23; ");
				}

				qtyField.setReadonly(false);

				/*
				Row ProductColRow1 = (Row) rowProductDataList.get(i);
				// ProductColRow1.setStyle("border: solid #b56576 ;border-width:0.1px;");
				if (i % 2 == 0)
					ProductColRow1.setStyle("border: solid #b56576 ;border-width:0.1px;background:#98c1d9");
				else
					ProductColRow1
							.setStyle("border: solid #b56576 ;border-width:0.1px;background: #e0fbfc");
				*/

			} else {
				if (j % 2 == 0)
					qtyField.setStyle("font-weight:bold; background-color: #EDF4F2;text-align:right; ");
				else
					qtyField.setStyle("font-weight:bold; background-color: #f4edef;text-align:right;");

				qtyField.setReadonly(true);

				/*
				Row ProductColRow1 = (Row) rowProductDataList.get(i);
				if (i % 2 == 0)
					ProductColRow1.setStyle("border-width:0.1px;background:#cfe0e8");
				else
					ProductColRow1.setStyle("border-width:0.1px;background: #87bdd8");
				*/
			}

			//
			if (isWaitingForVetting) {
				qtyField.setStyle(
						"font-weight:bold; background-color: #f4edef;text-align:right; color: red;");
				qtyField.setReadonly(true);
			}
			//
			
			MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
			if (rf.getValue().equals("C")) {
				qtyField.setReadonly(true);
			}
		}
		//		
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

	private void cmd_save_approval() throws Exception {
		save_request_approval();
	}

	//
	private void save_request() throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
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

				save_request_data(false);

				//
				if (isSave != false) {
					trx.commit();
					FDialog.error(m_WindowNo, form, "Message", "Saved Successfully");
					addProductPanel();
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

	private void save_request_data(boolean approval) {

		int M_Product_ID = 0;
		BigDecimal requestQty = Env.ZERO;
		BigDecimal cbf_birdQty = Env.ZERO;
		int T_FeedRequest_ID = 0;
		MProduct product1 = null;
		String name = "";

		// Description
		String description = "";
		description = new String(desc.getValue());
		//
		MRefList rf = new MRefList(Env.getCtx(), type_ID, null);
		BigDecimal old_requestQty = Env.ZERO;
		//
		for (int i = 0; i < m_selectionProductList.size(); i++) {
			if (isSelectionSelected(m_selectionProductList.get(i))) {
				//
				M_Product_ID = 0;
				requestQty = Env.ZERO;
				old_requestQty = Env.ZERO;
				name = "";
				//
				M_Product_ID = (Integer) ProductDataList.get(i);
				product1 = new MProduct(Env.getCtx(), M_Product_ID, null);
				//
				ArrayList qtyListByProduct = (ArrayList) ProductQtyList.get(M_Product_ID);
				//
				for (int j = 0; j < qtyListByProduct.size(); j++) {
					Vector qtyListByProductln = (Vector) qtyListByProduct.get(j);
					T_FeedRequest_ID = (Integer) qtyListByProductln.get(0);
					Textbox qtyField = (Textbox) qtyListByProductln.get(1);
					//
					old_requestQty  = Env.ZERO;
					requestQty= Env.ZERO;
 					//
					Vector pline = (Vector) PeriodList.get(j);
					int period_ID = (Integer) pline.get(0);
					MPeriod pr = new MPeriod(Env.getCtx(), period_ID, null);
					//
					Textbox cbf_qtyField = (Textbox) vector_cbf_qtyList.get(j);
					if (cbf_qtyField.getValue() != null) {
						try {
							cbf_birdQty = new BigDecimal(cbf_qtyField.getValue());
						} catch (Exception e) {
							cbf_birdQty = Env.ZERO;
						}
					}
					//
					if (qtyField.getValue() != null) {
						try {
							requestQty = new BigDecimal(qtyField.getValue());
						} catch (Exception e) {
							requestQty = Env.ZERO;
						}

						//
						if (T_FeedRequest_ID > 0) {
							X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);

							Textbox old_qtyField = (Textbox) qtyListByProductln.get(3);
							old_requestQty = new BigDecimal(old_qtyField.getValue());
							//
							if (feedReq.isWaitingForVetting()) {
								continue;
							}
							//
							if (approval) {
								if (feedReq.getChecked_By_ID() > 0 && old_requestQty.equals(requestQty)) {
									continue;
								}
							} else {
								if (old_requestQty.compareTo(requestQty) == 0) {
									continue;
								}
							}
						}

						//

						if (requestQty.compareTo(Env.ZERO) == 1 || ( old_requestQty.signum() == 1 && requestQty.signum() == 0 )) {

							name = "Request Entry; Period:" + pr.getName() + ";Product:" + product1.getValue();
							X_T_FeedRequest feedreq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID,
									get_TrxName());
							feedreq.setAD_Org_ID(AD_Org_ID);
							feedreq.setFeedReqType("" + rf.getValue());
							feedreq.setC_Period_ID(period_ID);
							feedreq.setM_Product_ID(M_Product_ID);
							feedreq.setTargetQty(requestQty);
							feedreq.setbird_qty(cbf_birdQty);
							feedreq.setName(name);
							feedreq.setIsWaitingForVetting(approval);
							feedreq.setDescription(description);
							//
							if (!feedreq.save()) {
								isSave = false;
								info = info + "<font color=red>Error : Record not saved for Product "
										+ product1.getValue() + ".</font>";
							}
						}
					}
				}
			}
		}
	}

	private void save_request_approval() throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

		// Description
		String description = "";
		description = new String(desc.getValue());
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

				save_request_data(true);

				//
				if (isSave != false) {
					trx.commit();
					info = "Saved Successfully";
					// FDialog.error(m_WindowNo, form, "Message", "Saved Successfully");
					// addProductPanel();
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
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
		}

		if (("" + name).equals("M_Product_ID")) {
			M_Product_ID = 0;
			if (value != null) {
				M_Product_ID = Integer.parseInt(("" + value));
			}
		}
		//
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

		sql.append(" SELECT coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + // 2 19 Nov 09
				" 	FROM M_StorageOnhand s" + " WHERE " + " 	s.M_Locator_ID=" + M_Locator_ID
				+ " 	AND s.M_Product_ID=" + m_M_Product_ID + extq);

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

		return avalQty;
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

}
