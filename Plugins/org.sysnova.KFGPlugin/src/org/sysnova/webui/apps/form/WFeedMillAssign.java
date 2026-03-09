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
import java.text.DecimalFormat;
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
import org.adempiere.webui.event.DialogEvents;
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

public class WFeedMillAssign extends CBFSalesOrderForm
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFeedMillAssign.class);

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
	Panel LocationDataListPanel = new Panel();
	Grid ProductLayout = new Grid();
	Rows ProductRows = ProductLayout.newRows();
	Row ProductColRow = null;
	//
	//
	Panel h_LocationDataListPanel = new Panel();
	Grid h_ProductLayout = new Grid();
	Rows h_ProductRows = h_ProductLayout.newRows();
	Row h_ProductColRow = null;

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label periodFromLabel = new Label("Period");
	private Listbox periodFromField = new Listbox();
	private int periodFrom_ID = 0;

	private Label prodCatLabel = new Label("Product Category");
	private Listbox prodCatField = new Listbox();
	private int M_Product_Category_ID = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	/** List of all selectors */
	private ArrayList m_selectionProductList = new ArrayList();
	private ArrayList reqLabelList = new ArrayList();
	//
	ArrayList LocationDataList = new ArrayList();
	ArrayList rowLocationDataList = new ArrayList();
	// =============================
	boolean isEntered = false; // 29 July 09
	int AD_Client_ID = 0;// 10 Aug 09
	//
	private Checkbox allselectField = new Checkbox();

	//
	public WFeedMillAssign() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true, false, false, false, false, false, true); // withText
			dynParameter();
			//
			createSelectionPanel();
			createMainPanel();
			addProductPanel();
			//
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	//
	private void addProductPanel() {

		if (grpProductPanel != null)
			grpProductPanel.getChildren().clear();
		if (LocationDataListPanel != null)
			LocationDataListPanel.getChildren().clear();
		if (ProductRows != null) {
			ProductRows.getChildren().clear();
		}
		if (ProductColRow != null) {
			ProductColRow.getChildren().clear();
		}
		//
		if (h_LocationDataListPanel != null)
			h_LocationDataListPanel.getChildren().clear();
		if (h_ProductRows != null) {
			h_ProductRows.getChildren().clear();
		}
		if (h_ProductColRow != null) {
			h_ProductColRow.getChildren().clear();
		}

		Caption title1 = new Caption("Location");
		grpProductPanel.getChildren().clear();
		grpProductPanel.appendChild(title1);

		//
		h_LocationDataListPanel.appendChild(h_ProductLayout);
		grpProductPanel.appendChild(h_LocationDataListPanel);

		LocationDataListPanel.appendChild(ProductLayout);
		grpProductPanel.appendChild(LocationDataListPanel);
		//
		h_LocationDataListPanel.setStyle("height:10% ; top:0%;  width:99%; position:absolute;");
		LocationDataListPanel.setStyle("height:80%; top:10%; width:99%; overflow:auto;position:absolute;");
		grpProductPanel.setStyle("height:65%;position:absolute;width:99%;");
		//
		m_selectionProductList.clear();
		reqLabelList.clear();
		//

		LocationDataList.clear();
		rowLocationDataList.clear();
		getLocationData();

		//
		if (LocationDataList.size() > 0 && periodFrom_ID > 0) { // header
			//
			h_ProductColRow = h_ProductRows.newRow();
			h_ProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			//
			h_ProductColRow.appendCellChild(new Label(), 3);

			Label t = new Label("Select");
			// h_ProductColRow.appendCellChild(t, 1);
			allselectField.setLabel("ALL");
			allselectField.setSelected(false);
			allselectField.addActionListener(this);
			h_ProductColRow.appendCellChild(allselectField, 1);
			t.setStyle("font-weight:bold;color: blue;");
			allselectField.setStyle("font-weight:bold;color: blue;");

			t = new Label("Location");
			h_ProductColRow.appendCellChild(t, 4);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Total Demand (MT)");
			h_ProductColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("FeedMill");
			h_ProductColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Assignment Status");
			h_ProductColRow.appendCellChild(t, 4);
			t.setStyle("font-weight:bold;color: blue;");

			h_ProductColRow.appendCellChild(new Label(), 3);

			// period name
			for (int i = 0; i < LocationDataList.size(); i++) {
				Vector line = (Vector) LocationDataList.get(i);
				
				LocationDataList.set(i, line);
				//
				addLocationLine(i, line);
				//
			}
		}
		
		enableOK();
	}

	DecimalFormat df = new DecimalFormat("#,###");
	private void addLocationLine(int i, Vector line) {

		String orgName = "" + line.get(1);
		BigDecimal qty = (BigDecimal) line.get(2);
		WTableDirEditor orgField = (WTableDirEditor) line.get(5);
		int totalNo = (Integer) line.get(3);
		int assignNo = (Integer) line.get(4);
		//
		ProductColRow = ProductRows.newRow();
		if (i % 2 == 0)
			ProductColRow.setStyle("border-width:0.1px;background: #F3F6F0");
		else
			ProductColRow.setStyle("border-width:0.1px;background:  #cfe0e8");

		rowLocationDataList.add(ProductColRow);

		String aa = "";
		Label t = new Label(aa);
		//
		ProductColRow.appendCellChild(new Label(), 3);
		//
		Checkbox cb = new Checkbox();
		cb.addActionListener(this);
		ProductColRow.appendCellChild(cb, 1);
		m_selectionProductList.add(cb);
		//
		t = new Label(orgName);
		ProductColRow.appendCellChild(t, 4);

		t = new Label("" + df.format(qty) );
		ProductColRow.appendCellChild(t.rightAlign(), 3);
		t.addEventListener(Events.ON_CLICK, this);
		t.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
		reqLabelList.add(t);

		ProductColRow.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
		t = new Label(assignNo+" Product Production assigned from  "+totalNo+" Demand.");
		ProductColRow.appendCellChild(t, 4);

		ProductColRow.appendCellChild(new Label(), 3);
	}

	private void getLocationData() {
		LocationDataList.clear();
		//
		String sql = "select "
				+ "	tfr.AD_org_ID,(select name from AD_org org where org.AD_org_ID = tfr.AD_org_ID) orgName "
				+ ", coalesce(sum(tfr.TargetQty),0) demandQty"
				+ ", count(1) totalNo " 
				+ ", sum(case when tfr.AD_OrgTo_ID > 0 then 1 else 0 end) assignNo "
				+ ", max(tfr.AD_OrgTo_ID) " 				
				+ " from " 
				+ "    T_FeedRequest tfr " + " where "
				+ "   exists ( " + " select 1 from m_product mp where tfr.m_product_ID = mp.m_product_ID  "
				+ " 	and mp.M_Product_Category_ID = " + M_Product_Category_ID + " )   " + " and tfr.C_Period_ID = "
				+ periodFrom_ID + " and tfr.IsWaitingForVetting ='N' and tfr.IsApproved ='Y' "
				+ " group by tfr.AD_org_ID,orgName	 " + " order by orgName	 ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				//
				WTableDirEditor orgField = new WTableDirEditor("AD_Org_ID", false, false, true, g_orgL);
				if(rs.getInt(6) > 0) {
					orgField.setValue(rs.getInt(6));
				}	
				//
				Vector line = new Vector();
				line.add(rs.getInt(1)); //0
				line.add(rs.getString(2)); //1
				line.add(rs.getBigDecimal(3)); //2
				line.add(rs.getInt(4)); //3
				line.add(rs.getInt(5)); //4
							
				line.add(orgField); // 5
				line.add(rs.getInt(6)); //6
				LocationDataList.add(line);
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

	MLookup g_orgL = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		//

		String ValidationCode = "AD_Org.isactive ='Y' and AD_Org.name like '%Feed Mill%' ";

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2163, DisplayType.TableDir,
				Env.getLanguage(Env.getCtx()), "AD_Org_ID", 0, false, ValidationCode);

		g_orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 2163, DisplayType.TableDir, Env.getLanguage(Env.getCtx()),
				"AD_Org_ID", 0, false, ValidationCode);

		// MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163,
		// DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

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
		row1.appendCellChild(new Label(), 2);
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

		row1.appendCellChild(new Label(), 2);

		grpSelectionPanel.appendChild(caption);

		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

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
		//
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpProductPanel);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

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
		} else if (source == periodFromField) {

			periodFrom_ID = 0;
			ListItem listitemproduct = periodFromField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				periodFrom_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}

			clearViewPanel();
			addProductData();
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();
			//
			if (btnName != null && btnName.equals("btnOk")) {
				isCheck();
			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			}
		} else if (source instanceof Label) {

			int i = reqLabelList.indexOf(source);
			if (!isSelectionSelected(m_selectionProductList.get(i))) {
				FDialog.error(m_WindowNo, form, "FillMandatory", " Line Not Selected ");
				return;
			}
			Vector line = (Vector) LocationDataList.get(i);

			//
			int location_ID = (Integer) line.get(0);
			int feedMill_ID = 0;
			WFeedReqLineView ss = new WFeedReqLineView(m_WindowNo, location_ID, feedMill_ID, periodFrom_ID,
					M_Product_Category_ID);
			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
				@Override
				public void onEvent(Event event) throws Exception {
				}
			});
			//
		} else {
		}
	} // actionPerformed

	private void clearViewPanel() {

		if (grpProductPanel != null)
			grpProductPanel.getChildren().clear();
		if (LocationDataListPanel != null)
			LocationDataListPanel.getChildren().clear();
		if (ProductRows != null) {
			ProductRows.getChildren().clear();
		}
		if (ProductColRow != null) {
			ProductColRow.getChildren().clear();
		}
		//
		if (h_LocationDataListPanel != null)
			h_LocationDataListPanel.getChildren().clear();
		if (h_ProductRows != null) {
			h_ProductRows.getChildren().clear();
		}
		if (h_ProductColRow != null) {
			h_ProductColRow.getChildren().clear();
		}

		//
		Caption title1 = new Caption("Location");
		grpProductPanel.getChildren().clear();
		grpProductPanel.appendChild(title1);

		//
		h_LocationDataListPanel.appendChild(h_ProductLayout);
		grpProductPanel.appendChild(h_LocationDataListPanel);

		LocationDataListPanel.appendChild(ProductLayout);
		grpProductPanel.appendChild(LocationDataListPanel);

		//
		m_selectionProductList.clear();
		LocationDataList.clear();
		reqLabelList.clear();

	}

	private void addProductData() {
		addProductPanel();
	}

	HashMap locationWiseMap = new HashMap(); // 12 Oct 09
	boolean isSave = false;

	private void isCheck() {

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
			 
			// 04 June 09
			String givenMovementList_msg = "<b><font size=1>Confirm Assignment.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" 
					+ "<tr BGCOLOR='#C0C0C0'> "
					+"<td><font size=-2>Location</font></td>" 
					+"<td><font size=-2>Demand Qty</font></td>" 
					+"<td><font size=-2>Feedmill</font></td>" 
					+ "</tr>";

     
 			locationWiseMap.clear();
			//
			int T_FeedRequest_ID = 0;
			boolean isAtLeastOneSelected = false;
			boolean isQtyAtLeastOneSelected = false;
			int feedMill_ID = 0;
			for (int i = 0; i < m_selectionProductList.size(); i++) {
				if (isSelectionSelected(m_selectionProductList.get(i))) {
					//
					isAtLeastOneSelected = true;
					feedMill_ID = 0;
					//
					Vector line = (Vector) LocationDataList.get(i);
					int location_ID = (Integer) line.get(0);
					String orgName = "" + line.get(1);
					BigDecimal qty = (BigDecimal) line.get(2);
				
					WTableDirEditor orgField = (WTableDirEditor) line.get(5);
					
					if(orgField.getValue() != null) {
						feedMill_ID = Integer.parseInt(("" + orgField.getValue()));
					}

					if(feedMill_ID <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Select FeedMill for Location - "+orgName);
						isEntered = false;// 29 July 09
						return;
					}
					MOrg feedMill = new MOrg(Env.getCtx(), feedMill_ID, null);
										
					//pick data for save
					ArrayList data = getRequestLine(location_ID);	
					
					if(data.size() <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "No product exists for Location - "+orgName);
						isEntered = false;// 29 July 09
						return;
					}
					locationWiseMap.put(location_ID, data);
					//
					
					givenMovementList_msg = givenMovementList_msg + "<tr>" 
							+ "<td><font size=-2>" + orgName + "</font></td>"
							+ "<td><font size=-2>" + qty + "</font></td>"
							+ "<td><font size=-2>" + feedMill.getName() + "</font></td>"
									+ "</tr>";
					//
				}
			}

			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}			 
			//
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

		OK = true;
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
			}
		} else {
			for (int i = 0; i < m_selectionProductList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionProductList.get(i);

				if (source == cb) {
				}
			}
			//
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

	private void cmd_save() throws Exception {
		save_request();
	}

	//
	private void save_request() throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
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

				int feedMill_ID = 0;
				for (int i = 0; i < m_selectionProductList.size(); i++) {
					if (isSelectionSelected(m_selectionProductList.get(i))) {
						//
 						feedMill_ID = 0;
						//
						Vector line = (Vector) LocationDataList.get(i);
						int location_ID = (Integer) line.get(0);
						String orgName = "" + line.get(1);
						BigDecimal qty = (BigDecimal) line.get(2);
					
						WTableDirEditor orgField = (WTableDirEditor) line.get(5);					
						if(orgField.getValue() != null) {
							feedMill_ID = Integer.parseInt(("" + orgField.getValue()));
						}
				
						//pick data for save
						ArrayList requestData = (ArrayList) locationWiseMap.get(location_ID);	
						for (int j = 0; j < requestData.size(); j++) {
							int  T_FeedRequest_ID = (Integer) requestData.get(j);
							
							X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, get_TrxName());
							feedReq.setAD_OrgTo_ID(feedMill_ID);
							if(!feedReq.save()) {
								isSave = false;
								info = info+" FeedMill not asigned for Location: "+orgName;
							}
						}
						//
					}
				}
				 
				//
				if (isSave != false) {
					trx.commit();
					FDialog.error(m_WindowNo, form, "Message", "Saved Successfully");
					SessionManager.getAppDesktop().closeActiveWindow();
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
		//
		BigDecimal old_requestQty = Env.ZERO;
		//
		for (int i = 0; i < m_selectionProductList.size(); i++) {
			if (isSelectionSelected(m_selectionProductList.get(i))) {
				X_T_FeedRequest feedreq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, get_TrxName());
				feedreq.setAD_Org_ID(AD_Org_ID);

				feedreq.setDescription(description);
				//
				if (!feedreq.save()) {
					isSave = false;
					info = info + "<font color=red>Error : Record not saved for Product " + product1.getValue()
							+ ".</font>";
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
		Object source = e.getSource();
		//
		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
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

	private ArrayList getRequestLine(int m_location_ID) {
		ArrayList data1 = new ArrayList();

		String sql = "Select tfr.T_FeedRequest_ID "
				+ " from T_FeedRequest tfr "
				+ " join m_product mp on (mp.m_product_ID = tfr.m_product_ID )"
				+ " where tfr.AD_Org_ID = " + m_location_ID
					+ " and tfr.isActive='Y' "
					+ "  and tfr.IsWaitingForVetting ='N' and tfr.IsApproved ='Y'  "
					+ " and tfr.C_Period_ID = "+periodFrom_ID 
					+" and mp.M_Product_Category_ID = "+M_Product_Category_ID
					//+" and coalesce(tfr.AD_OrgTo_ID,0) <= 0"
				+ " order by mp.value ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data1;
	}
}
