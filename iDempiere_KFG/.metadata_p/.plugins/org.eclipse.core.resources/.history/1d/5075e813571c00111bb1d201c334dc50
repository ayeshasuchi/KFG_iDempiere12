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
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;

import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;

import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;

import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_M_BID;
import org.compiere.model.X_M_BIDLine;
import org.compiere.model.X_M_BID_Reply;
import org.compiere.model.X_M_Bid_Delivery;
import org.compiere.model.X_T_EmailBox;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.ReceiveSmsByType;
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
import org.adempiere.util.Callback;

/*
 * 
 * This form is to Confirm Purchase Bid 
 * @version v 1.0   2025-02-18  rifat
 * 
 */
public class WConfirmPurchaseBid extends ReceiveSmsByType
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	// private final String URL = "jdbc:postgresql://172.16.253.240:5432/sms";
	// private final String URL =
	// "jdbc:postgresql://172.16.253.240:5432/sms_31aug2016";

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WConfirmPurchaseBid.class);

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

	// private Label orgLabel = new Label();
	// private WEditor orgField;
	private Label auctionInfoLabel = new Label();
	// private Label wareHouseLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;
	/** Other parameters */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	// String trxName="InternalProductMovement";
	String trxName = Trx.createTrxName("KRsms"); // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute = null;
	GridField m_gridField = null;
	//////////////////////////////////////////////
	// private int AD_Org_ID=0;
	private int M_Auction_ID = 0;
	private int productCategory_ID = 0;
	private String productType = "";
	private String smsTextForDesc = "";

	/** Line Counter */
	private int m_productLine = 0;
	// private ArrayList<String> m_attributesetInsFromList = new
	// ArrayList<String>();
	private ArrayList<String> m_BidlineIdList = new ArrayList<String>();
	private ArrayList<Textbox> m_order_id_List = new ArrayList<Textbox>();
	private ArrayList<NumberBox> m_bid_record_list = new ArrayList<NumberBox>();
	private ArrayList<Textbox> remarks_List = new ArrayList<Textbox>();
	private ArrayList<Textbox> kfg_remarks_List = new ArrayList<Textbox>();
	private HashMap m_order_id_map = new HashMap();
	private ArrayList<NumberBox> additional_List = new ArrayList<NumberBox>();
	private ArrayList<NumberBox> price_List = new ArrayList<NumberBox>();
	private ArrayList bp_List = new ArrayList();
	private ArrayList m_negotiate_price_list = new ArrayList();

	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList m_locatorList = new ArrayList();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	private String info = "";

	private Listbox auctionInfoField = new Listbox();

	ArrayList bidDetailsList = new ArrayList();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	KeyNamePair[] bidKeyNamePair;
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isBeforeSave = false;
	boolean isEntered = false; // 29 July 09
	String versionNo = "v 1.1.0 2011/10/06"; // 06 Oct 11 12.32 PM
	int M_Movement_ID = 0; // 01 Sep 09
	private Listbox locatorField1 = new Listbox();// 08 Nov 09
	private Listbox productTypeField = new Listbox();// 08 Nov 09

	Grid summaryLayout = new Grid();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();
	private Textbox order_no; // 12 Aug 09
	private Textbox remarks;
	String dbserver_ip = "";
	java.sql.Connection con = null;
	private Button addButton = new Button("Add");
	private Button sendButton = new Button("Send");
	private Button bidCountCheckerBtn = new Button("Bid Checker");

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	// private Listbox orgField = new Listbox();
	private int AD_Org_ID = 0;

	private Label numberLabel = new Label();
	private NumberBox number_box = new NumberBox(true);
	private String m_trxName1 = null;
	public String m_bid_value = null;

	private NumberBox additional_box = new NumberBox(true);
	private NumberBox price_box = new NumberBox(true);
	// private NumberBox negotiateprice_box=new NumberBox(true);
	private NumberBox negotiateprice_box = new NumberBox(false);
	private Map<Integer, BigDecimal> negotiatedPriceMap = new HashMap<>(); // added by Khalid

	private WNumberEditor negotiateprice = new WNumberEditor();

	private Label reqNOLabel = new Label();
	private Textbox reqNO = new Textbox();
	private Textbox desc_textBox = new Textbox("");

	// ==========Added by rifat on 05-11-2017===============

	private WNumberEditor approvedRate = new WNumberEditor();
	private WNumberEditor salableQty = new WNumberEditor();

	private Label farm_orgLabel = new Label("Farm Name");
	private Label farm_orgField = new Label();

	// ===========End by rifat

	
	// ====Added by rifat on 2024-05-18
	/*
//	// -- Test Need to open
	private final String AppDB_URL = "jdbc:postgresql://172.16.253.22:5433/golocdb_08nov2023";
	private final String AppDB_user = "auctionapp";
	private final String AppDB_password = "auctionapp";
	private final String URL = "jdbc:postgresql://172.16.253.22:5433/sms_15nov2022"; // test[have to be open]
	*/
	
	
	//	 -- Live Need to open	
	private final String AppDB_URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String AppDB_user = "appuser1"; 
	private final String AppDB_password = "kfg@app@2022";
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms";  
	
	
	/*
	 * private final String AppDB_URL =
	 * "jdbc:postgresql://172.16.253.10:5432/golocdb"; private final String
	 * AppDB_user = "auctionapp"; private final String AppDB_password =
	 * "auctionapp10";
	 */

	boolean isCommit = true;

	boolean isConfirmed = false;

	// private WDateEditor dateField = new WDateEditor();
	/////////////////////////////////////////////////////////////

	public WConfirmPurchaseBid() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");

		confirmPanel = new ConfirmPanel(true);
		try {
			dynParameter();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		// Top Selection Panel
		createSelectionPanel();
		// Center
		createMainPanel();
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */
	/*
	 * protected void initForm() { log.info(""); Env.setContext(Env.getCtx(),
	 * m_WindowNo, "", "");
	 * 
	 * confirmPanel = new ConfirmPanel(true); try { dynParameter(); } catch
	 * (Exception e) { // TODO Auto-generated catch block e.printStackTrace(); } //
	 * Top Selection Panel createSelectionPanel(); // Center createMainPanel();
	 * confirmPanel.addActionListener(Events.ON_CLICK, this); }
	 */
	// init

	/**
	 * Dispose
	 */
	public void dispose() {
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();

		if (m_selectionList != null)
			m_selectionList.clear();

		if (m_negotiate_price_list != null)
			m_negotiate_price_list.clear();

		if (m_productList != null)
			m_productList.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_BidlineIdList != null)
			m_BidlineIdList.clear();

		if (m_order_id_List != null)
			m_order_id_List.clear();

		if (additional_List != null)
			additional_List.clear();

		if (m_bid_record_list != null)
			m_bid_record_list.clear();

		if (m_order_id_map != null)
			m_order_id_map.clear();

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
		/*
		 * for (int i = 0; i < orgL.getSize(); i++) { Object obj = orgL.getElementAt(i);
		 * if (obj instanceof KeyNamePair) {
		 * 
		 * KeyNamePair lookupKNPair = (KeyNamePair) obj; int y=lookupKNPair.getKey();
		 * if(orgL.getSize()==2 && y!=-1) { AD_Org_ID=lookupKNPair.getKey(); } else {
		 * //System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y); } } }
		 */
		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		auctionInfoLabel.setValue("Auction Info");
		String tooltiptext = "Auction Name [Auction ID-Processed/NonProcessed ]";
		auctionInfoLabel.setTooltiptext(tooltiptext);
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		orgLabel.setText("Organization");
		Caption caption = new Caption("Auction Selection"); // 01 Aug 09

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
		// row1.setSpans("1,2,1,3");

		// product category
		Label productCategoryLabel = new Label("ProductType:");
		productTypeField.setRows(1);
		productTypeField.setMold("select");
		productTypeField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = getProductTypes("0");
		for (int i = 0; i < productCategoryPair.length; i++) {
			productTypeField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel.rightAlign(), 2);
		row1.appendCellChild(productTypeField, 4);
		productTypeField.addActionListener(this);
		productTypeField.addEventListener(Events.ON_SELECT, this);
		productTypeField.setWidth("50%");

		// Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Promise Date"));
		dateField.setReadWrite(false);

		orgField.getComponent().setWidth("50%");
		KeyNamePair[] locatorKeyNamePair = getBidInfo("0", "");
		auctionInfoField.setRows(1);
		auctionInfoField.setMold("select");
		auctionInfoField.setName("selectionLicator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			auctionInfoField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(auctionInfoLabel.rightAlign(), 2);
		row1.appendCellChild(auctionInfoField, 2);
		auctionInfoField.setWidth("98%");
		auctionInfoField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();

		Label textLabel = new Label("Auction Parameter \n (Description)");
		desc_textBox = new Textbox("");
		desc_textBox.setWidth("400px");
		desc_textBox.setHeight("50px");
		desc_textBox.setMultiline(true);
		row1.appendCellChild(textLabel.rightAlign(), 2);
		row1.appendCellChild(desc_textBox, 4);
		desc_textBox.setReadonly(true);

		reqNOLabel.setText(Msg.getMsg(Env.getCtx(), "Requsition No"));
		reqNO.setWidth("200px");
		reqNO.setHeight("50px");
		reqNO.setMultiline(true);
		row1.appendCellChild(reqNOLabel.rightAlign(), 2);
		row1.appendCellChild(reqNO, 2);
		reqNO.setReadonly(true);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getProductTypes(String wareHouseId) {
		String sql = " Select t.T_purauctionProd_ID, p.Value||'-'||p.name from T_purauctionProd t"
				+ " join M_Product p on (p.M_Product_id=t.M_Product_id)" + " WHERE t.isActive='Y' AND p.isActive='Y'";
//		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getBidInfo(String orgId, String productType) {
		String ext = "";
		MProduct aucProd = new MProduct(Env.getCtx(), auction_M_Product_ID, null);
		// if (productType != null && !productType.equals(""))
		ext = " m_product_type='" + aucProd.getValue() + "'";
		String sql = "" + " SELECT " +
		// " M_BID_ID,name || '['|| value ||'-' || processed ||']' " +
				" M_BID_ID, decisiondate || ' ['|| value ||'-' || processed ||']'   " +
				// " value || ' [ '|| decisiondate ||' - ' || processed ||' ]' "
				" FROM  M_BID " + " WHERE " + // AD_Org_ID=" + orgId +
				// " and (processed='N' or (processed='Y' and decisiondate between now()-30 and
				// now()+2)) "+ //==Added by rifat on 2024-07-01
				ext + " ORDER BY M_BID_ID DESC";
		// " ORDER BY decisiondate";
//		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
//		System.out.println("createmainpanel()");
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_order_id_List.clear();
		additional_List.clear();
		m_bid_record_list.clear();
		m_BidlineIdList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();

		String btnText = "ConfSMSButton";
		sendButton = new Button("Send Confirmation SMS");
		sendButton.setName(btnText);
		String tooltiptext1 = "Send SMS to biddders";
		sendButton.setTooltiptext(tooltiptext1);
		sendButton.setEnabled(false);
		sendButton.addActionListener(this);
		
		//Added By Khalid || 09-oct-2005
		btnText = "BidderCountBtn";
		bidCountCheckerBtn = new Button("Show Perticipient Number");
		bidCountCheckerBtn.setName(btnText);
		// row1.appendCellChild(addButton,2);
		tooltiptext1 = "Process the  biddder count to Bid reply table with m_bid_id";
		bidCountCheckerBtn.setTooltiptext(tooltiptext1);
		bidCountCheckerBtn.setEnabled(true);
		bidCountCheckerBtn.addActionListener(this);
		
		
		btnText = "AuctionCloseButton";
		addButton = new Button("Close Auction");
		addButton.setName(btnText);
		// row1.appendCellChild(addButton,2);
		tooltiptext1 = "Process the Received SMS from biddders to  Bid table with recieve date and rate";
		addButton.setTooltiptext(tooltiptext1);
		addButton.setEnabled(false);
		addButton.addActionListener(this);

		// grpSelectProd.setStyle("height:60%; width:100%;overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		form.appendChild(addButton);
		form.appendChild(sendButton);
		form.appendChild(bidCountCheckerBtn);
		confirmPanel.setEnabled("Ok", false);
		grpSelectProd.getChildren().clear();
		if (M_Auction_ID > 0) {
			Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Received SMS Information"));
			grpSelectProd.appendChild(title);
		}
		m_productLine = 0;

		if (M_Auction_ID > 0) {
			addProductLines(m_product, m_qty);
		} else {
			confirmPanel.setEnabled("Ok", false);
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

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:65%; width:99%; overflow:auto");
		productListPanel.appendChild(productLayout);

		if (M_Auction_ID > 0) {
			bidDetailsList = getBidList(M_Auction_ID);
		}

		if (bidDetailsList != null && bidDetailsList.size() > 0) {
			productColRow = productRows.newRow();
			productColRow
					.setStyle("background-color: #BBD2FC ;color:white; font-weight:bold;height:20px;border-bottom:none");
			Label t = new Label("Sl.");
			// t.setStyle("font-weight:bold;color:white");
			// productColRow.appendCellChild(t, 1);

			t = new Label("Select");
			t.setStyle("font-weight:bold;color:yollow");
			productColRow.appendCellChild(t, 1);

			t = new Label("BP Name");
			t.setStyle("font-weight:bold;color:yollow");
			productColRow.appendCellChild(t, 3);

//			t = new Label("Delivery Location");
//			t.setStyle("font-weight:bold;color:white");
			// productColRow.appendCellChild(t, 2);

			t = new Label("Receive Date");
			t.setStyle("font-weight:bold;color:yollow");
			productColRow.appendCellChild(t, 2);

			t = new Label("Bid Qty");
			t.setStyle("font-weight:bold;color:yollow");
			productColRow.appendCellChild(t, 1);
			
			t = new Label("Bid Price");
			t.setStyle("font-weight:bold; color:yollow");
			productColRow.appendCellChild(t, 1);
			
			t = new Label("Approved Qty");
			t.setStyle("font-weight:bold;color:yollow");
			productColRow.appendCellChild(t, 2);

			t = new Label("Negotiated Price");
			t.setStyle("font-weight:bold;color:yollow");
			productColRow.appendCellChild(t, 2);

			t = new Label("BP Comments");
			t.setStyle("font-weight:bold; color:yollow");
			productColRow.appendCellChild(t, 4);
			
			t = new Label("KFG Remarks");
			t.setStyle("font-weight:bold; color:yollow");
			productColRow.appendCellChild(t, 4);
			
			//
			t = new Label("Cost Break Down");
			t.setStyle("font-weight:bold; color:yollow");
			productColRow.appendCellChild(t, 3);
			
			t = new Label("Remarks");
			t.setStyle("font-weight:bold; color:yollow");
			productColRow.appendCellChild(t, 2);
			//

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:90%; width:99%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty = Env.ZERO;

			X_M_BID mbd = new X_M_BID(Env.getCtx(), M_Auction_ID, null);

			if (!mbd.IsConfirmed()) {
				sendButton.setEnabled(true);
			}
			// sendButton.setEnabled(true);
			deliveryOrgNow = "0";
			for (int i = 0; i < bidDetailsList.size(); i++) {
				Vector productLine = (Vector) bidDetailsList.get(i);
				int bpId = 0;
				String bpName = "";
				String m_bidline_id_str = "";
				String receivedate = "";
				String bidQty = "";
				String approvedQty = "";
				String bidRate = "";
				String negotiatedPrice = "";
				String m_bid_reply_id = "";
				String requiredQty = "";

				KeyNamePair pp = (KeyNamePair) productLine.get(1);
				bpId = pp.getKey();
				X_C_BPartner CBPartner = new X_C_BPartner(Env.getCtx(), bpId, get_TrxName1());
				bpName = CBPartner.getValue() + " " + pp.getName();

				m_bidline_id_str = (String) productLine.get(2);
				if ((String) productLine.get(11) != null) {
					receivedate = (String) productLine.get(11);

					Timestamp receivedateTS = Timestamp.valueOf(receivedate);
					receivedate = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(receivedateTS);
				}

				requiredQty = (String) productLine.get(15);// Added by Khalid 21 September, 2025
				bidQty = "" + (String) productLine.get(5); // Updated by Khalid 24 Aug, 20025
				bidRate = "" + (String) productLine.get(6);
				String help = (String) productLine.get(7);// Updated by Khalid 24 Aug, 2025
				int sent_outbox_id = (Integer) productLine.get(10);// Updated by Khalid 24 Aug, 2025
				approvedQty = "" + (String) productLine.get(16); // Updated by Khalid, 5 Oct, 2025

				int c_order_id = 0;
				if (productLine.get(10) != null || (Integer) productLine.get(10) != 0) {
					c_order_id = (Integer) productLine.get(10);
				}

				negotiatedPrice = "" + (String) productLine.get(13);

				String rowNo = (String) productLine.get(12);
				int ad_org_id = 0;
				if (productLine.get(4) != null)
					ad_org_id = Integer.parseInt((String) productLine.get(4));
				MOrg deliveryOrg = new MOrg(Env.getCtx(), ad_org_id, null);

				m_bid_reply_id = (String) productLine.get(14);
				
				String costdetails = (String) productLine.get(17); 
				String service_remarks = (String) productLine.get(18); 

				addDisplay(m_bidline_id_str, bpName, receivedate, requiredQty, bidQty, bidRate, help, sent_outbox_id,
						approvedQty, bpId, c_order_id, negotiatedPrice, rowNo, deliveryOrg.getName(), m_bid_reply_id,costdetails,service_remarks);
			}
		}
	} // addBOMLines

	/**
	 * Add Line to Display
	 */
	String deliveryOrgNow = "0";

	private void addDisplay(String m_bidline_id_str, String bpName, String receivedate, String requireQty,
			String bidQty, String bidRate, String help, int sent_outbox_id, String approvedQty, int bpId,
			int c_order_id, String negotiatedPrice, String rowNo, String deliveryOrg, String m_bid_reply_id, String costdetails, String service_remarks) {
//		Price
//		Remarks
//		int bid_reply_id = Integer.parseInt(m_bid_reply_id);
		productRow = productRows.newRow();
		if (deliveryOrgNow.compareTo(deliveryOrg) != 0) {
			deliveryOrgNow = deliveryOrg;
			Label label = new Label("Delivery Location: " + deliveryOrg + " Required Qty: " + requireQty);
			label.setTooltiptext(deliveryOrg);
			label.setStyle("font-weight:bold");
//			dataRow.setStyle( "background-color: #f5f0e6 ;color:#e6e8fa; border:1%");
//			else if(i%3==1)
//				dataRow.setStyle("background-color: #f8f4ff ;color:#fafafa; border:1%" );
//			else 
//				dataRow.setStyle("background-color: #f1f8e9 ;color:#fafafa; border:1%" );

			productRow.appendCellChild(label, 6);
			productRow.setStyle("background-color: #f1f8e9 ;color:#fafafa; border:2%; font-weight:bold");

			productRow = productRows.newRow();
		}
		// select
		boolean selected = true;
		String title = "";

//		Sl. row
		Label label = new Label(rowNo);
		label.setTooltiptext(rowNo);
		// productRow.appendCellChild(label, 1);

//		Select checkbox row
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

//		BP Name row || row 2
		label = new Label(bpName);
		label.setTooltiptext(bpName);
		productRow.appendCellChild(label, 3);
		bp_List.add(bpId);

//		Delivery Location || row
//		label = new Label(deliveryOrg);
//		label.setTooltiptext(deliveryOrg);
		// productRow.appendCellChild(label, 2);

//		Receive Date row || row 3
		label = new Label(receivedate);
		label.setTooltiptext(receivedate);
		productRow.appendCellChild(label, 2);

//		//Required Qty || row 4
//		label = new Label(requireQty);
//		label.setTooltiptext(requireQty);
//		productRow.appendCellChild(label, 2);

//		Bid Qty row || row 5
		label = new Label("" + bidQty);
		productRow.appendCellChild(label, 1);

//		Bid Price || row 6
		label = new Label("" + bidRate);
		productRow.appendCellChild(label, 1);

//		Approved Qty || row 7
		NumberBox localNumberBox = new NumberBox(false);
		localNumberBox.setValue(approvedQty);
		localNumberBox.setStyle("color: blue;font-weight:bold;");
		localNumberBox.setTooltiptext("Ordered Qty");
		localNumberBox.setEnabled(false);
		m_bid_record_list.add(localNumberBox);
		productRow.appendCellChild(localNumberBox, 2);
		m_BidlineIdList.add(m_bidline_id_str);

		/********* Newly added additional box ***********/
		NumberBox localAdditionalBox = new NumberBox(false);
		localAdditionalBox.setValue(approvedQty);
		localAdditionalBox.setStyle("color: blue;font-weight:bold;");
		localAdditionalBox.setTooltiptext("Additional Qty");
		additional_List.add(localAdditionalBox);

//		if (!productType.equals("MZ")) {
//			// productRow.appendCellChild(additional_box,1);
//		}

//		Negotiated Price || row 8
		if (negotiatedPrice == null) {
			negotiatedPrice = BigDecimal.ZERO.toString();
		}
		NumberBox localNegotiateBox = new NumberBox(false);
		localNegotiateBox.setValue(negotiatedPrice);
		localNegotiateBox.setStyle("color: blue;font-weight:bold;");
		localNegotiateBox.setTooltiptext("Negotiated Price");
		localNegotiateBox.setEnabled(false);
		m_negotiate_price_list.add(localNegotiateBox);
		productRow.appendCellChild(localNegotiateBox, 2);

		if (help == null)
			help = "";

//		Remarks || row 9
		remarks = new Textbox();
		remarks.setValue(help);
		remarks.setWidth("98%");
		remarks.setEnabled(false);
		remarks.setStyle("color: blue;font-weight:bold;");
		remarks.setTooltiptext("Remarks");
		remarks_List.add(remarks);
		productRow.appendCellChild(remarks, 4);
		

		Textbox Kfg_remarks = new Textbox();
		Kfg_remarks.setValue("");
		Kfg_remarks.setWidth("98%");
		Kfg_remarks.setEnabled(false);
		Kfg_remarks.setStyle("color: gray;font-weight:bold;");
		Kfg_remarks.setTooltiptext("Kfg_remarks");
		kfg_remarks_List.add(Kfg_remarks);
		productRow.appendCellChild(Kfg_remarks, 4);
		
		//
		Textbox costDetailsBox = new Textbox();
		costDetailsBox.setValue("");
		costDetailsBox.setWidth("98%");
		costDetailsBox.setReadonly(true);
		costDetailsBox.setStyle("color: gray;font-weight:bold;");
		costDetailsBox.setTooltiptext("costDetails");
		costDetailsBox.setMultiline(true);
		costDetailsBox.setValue(costdetails);
 		productRow.appendCellChild(costDetailsBox, 3);
		
 		Textbox service_remarksBox = new Textbox();
 		service_remarksBox.setValue("");
 		service_remarksBox.setWidth("98%");
 		service_remarksBox.setReadonly(true);
 		service_remarksBox.setStyle("color: gray;font-weight:bold;");
 		service_remarksBox.setTooltiptext("service_remarks");
 		service_remarksBox.setMultiline(true);
 		service_remarksBox.setValue(service_remarks);
 		productRow.appendCellChild(service_remarksBox, 2);
		//
		
		if (receivedate == null || (receivedate != null && receivedate.equals(""))
				|| (receivedate != null && receivedate.equals("null"))) // 06 Oct 11
		{
			// ========added by rifat on 07-11-2017

			X_M_BIDLine bidline = new X_M_BIDLine(Env.getCtx(), Integer.parseInt(m_bidline_id_str), null);
			String bptype = getBidListBP_type(M_Auction_ID, Integer.parseInt(m_bidline_id_str));

			if (bptype != null && !bptype.equals("1")) {

			} else {
				if (bidline.getDescription() != null && !bidline.getDescription().equals("")) {

				} else {
					// ========End by rifat on 07-11-2017
					cb.setEnabled(false);
					number_box.setEnabled(false);
					order_no.setEnabled(false);
					remarks.setEnabled(false);
				}
			}
		} else {
			cb.setEnabled(true);
		}

		if (c_order_id != 0) {
			cb.setEnabled(false);
			order_no.setReadonly(true);
			number_box.setEnabled(false);
			price_box.setEnabled(false);
			remarks.setEnabled(false);
			additional_box.setEnabled(false);
			negotiateprice_box.setEnabled(false);

		}

		if (sent_outbox_id != 0) {
			// cb.setEnabled(false);
			number_box.setEnabled(false);
			remarks.setEnabled(false);
			order_no.setEnabled(true);
		}

		int bidLine_ID = Integer.parseInt(m_bidline_id_str);
		X_M_BIDLine bdl = new X_M_BIDLine(Env.getCtx(), bidLine_ID, null);

		if (bdl.getsent_outbox_id() > 0) {
			// cb.setEnabled(false);
			approvedRate.setReadWrite(false);
			salableQty.setReadWrite(false);
			// sendButton.setEnabled(false);
			confirmPanel.setEnabled("Ok", false);
		}

		X_M_BID mbd = new X_M_BID(Env.getCtx(), bdl.getM_BID_ID(), null);
		if (mbd.IsConfirmed()) {
			cb.setEnabled(false);
			sendButton.setEnabled(false);
		}
		// as we have cmd_selection method this is enabling other textbox.
//		cb.addEventListener(Events.ON_CHECK, e -> {
//			boolean isSelected = cb.isSelected();
//			negotiateprice_box.setEnabled(isSelected);
//			number_box.setEnabled(isSelected);
//
//			try {
//				if (!isSelected) {
//					// de-selection logic - remove entry
//					negotiatedPriceMap.remove(bid_reply_id);
//				}
//				if (negotiateprice_box.getValue() != null && !negotiateprice_box.getValue().toString().isEmpty()) {
//	                try {
//	                    BigDecimal price = new BigDecimal(negotiateprice_box.getValue().toString());
//	                    negotiatedPriceMap.put(bid_reply_id, price);
//	                    System.out.println("Negotiated price updated for bidReplyId " + bid_reply_id + ": " + price);
//	                } catch (NumberFormatException exc) {
//	                	exc.printStackTrace();
//	                    System.out.println("Invalid number format: " + negotiateprice_box.getValue());
//	                }
//	            }
//			} catch (Exception ex) {
//				FDialog.error(m_WindowNo, form, "Error", "Failed to update quantity: " + ex.getMessage());
//				ex.printStackTrace();
//			}
//		});

	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	int auction_M_Product_ID = 0;

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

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
			enableOK();

		} // JCheckBox or JRadioButton
		else if (source == productTypeField) {
			dispose();
			auction_M_Product_ID = 0;
			auctionInfoField.removeAllItems();
			ListItem listitemProductCategory = productTypeField.getSelectedItem();
			Object productCategoryFieldvalue = null;
			Object productCategoryFieldName = null;
			KeyNamePair productCategoryFieldKeyNamePair = null;
			if (listitemProductCategory != null) {
				productCategoryFieldKeyNamePair = (KeyNamePair) listitemProductCategory.getValue();
				productCategoryFieldvalue = productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName = productCategoryFieldKeyNamePair.getName();
				productCategory_ID = Integer.valueOf(productCategoryFieldvalue + "").intValue();
				productType = (String) productCategoryFieldName;
				String sql = "SELECT M_Product_ID " + "FROM T_purauctionProd " + "WHERE T_purauctionProd_ID=?";
				auction_M_Product_ID = DB.getSQLValue(null, sql, productCategory_ID);
			}

			if (productCategory_ID > 0) {

				auctionInfoField.removeAllItems();
				if (productCategory_ID > 0) {

					bidKeyNamePair = getBidInfo("" + AD_Org_ID, productType);
					KeyNamePair[] keyNamePair = bidKeyNamePair;
					auctionInfoField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						auctionInfoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					auctionInfoField.renderAll();
				}
			}
			negotiateprice.setValue(Env.ZERO);
		}

		else if (source == auctionInfoField) {
			ListItem auctionInfoListItem = auctionInfoField.getSelectedItem();

			Object auctionInfoFieldvalue = null;
			Object auctionInfoFieldName = null;
			KeyNamePair auctionInfoFieldKeyNamePair = null;
			desc_textBox.setValue(null);
			reqNO.setValue(null);

			if (auctionInfoListItem != null) {
				auctionInfoFieldKeyNamePair = (KeyNamePair) auctionInfoListItem.getValue();

				auctionInfoFieldvalue = auctionInfoFieldKeyNamePair.getKey();

				auctionInfoFieldName = auctionInfoFieldKeyNamePair.getName();

				M_Auction_ID = Integer.valueOf(auctionInfoFieldvalue + "").intValue();
				if (M_Auction_ID > 0) {
					// Reset all the field when new auction record is slected.
					m_selectionList.clear();
					m_bid_record_list.clear();
					m_negotiate_price_list.clear();
					remarks_List.clear();
					kfg_remarks_List.clear();

					X_M_BID mbd = new X_M_BID(Env.getCtx(), M_Auction_ID, null);
					desc_textBox.setValue(mbd.getDescription());
					reqNO.setValue(mbd.getReq_DocumentNo());
					if (mbd.getfarm_org_ID() > 0) {
						MOrg forg = new MOrg(Env.getCtx(), mbd.getfarm_org_ID(), null);
						farm_orgField.setValue("" + forg.getName());
					}

					if (!mbd.isProcessed()) {
						salableQty.setReadWrite(false);
						approvedRate.setReadWrite(false);
						confirmPanel.setEnabled("Ok", false);
						sendButton.setEnabled(false);
					} else {
						salableQty.setReadWrite(true);
						approvedRate.setReadWrite(true);
						confirmPanel.setEnabled("Ok", true);
						sendButton.setEnabled(true);

					}

					if (mbd.IsConfirmed()) {
						salableQty.setReadWrite(false);
						approvedRate.setReadWrite(false);
						confirmPanel.setEnabled("Ok", false);
						sendButton.setEnabled(false);
					}
					salableQty.setValue(mbd.getsalableQty());
					approvedRate.setValue(mbd.getapprovedRate());

					// =========End

					String isProcessed = "";
					try {
						int token_count = 0;
						String part2 = "";
						StringTokenizer st1 = new StringTokenizer("" + auctionInfoFieldName, "[");
						while (st1.hasMoreElements()) {
							String token = st1.nextToken();
							if (token_count == 1)
								part2 = token;
//							System.out.println("Token1 = " + token + "token_count:" + token_count);
							token_count++;
						}
						token_count = 0;

						if (part2 != null && !part2.equals("")) {
							st1 = new StringTokenizer("" + part2, "-");
							while (st1.hasMoreElements()) {
								String token = st1.nextToken();
								if (token_count == 0)
									m_bid_value = token;
								if (token_count == 1)
									isProcessed = token;
//								System.out.println("Token2 = " + token + "token_count:" + token_count);
								token_count++;
							}
//							System.out.println("isProcessed::" + isProcessed);
							if (isProcessed != null && !isProcessed.equals("") && isProcessed.endsWith("]")) {
								isProcessed = isProcessed.substring(0, 1);
//								System.out.println("isProcessed::" + isProcessed);
							}
						}
					} catch (Exception e1) {
						System.out.println("Exception e1::Finding isProcessed is not found" + e1.getMessage());
					}

					if (isProcessed != null && isProcessed.equals("Y")) {
						createMainPanel();
						// enableOK();
						addButton.setEnabled(false);
						// sendButton.setEnabled(true);
						/*
						 * if(!productType.equals("MZ")) { sendButton.setEnabled(true); }
						 * if(productType.equals("MZ")) { POButton.setEnabled(true);
						 * sendButton.setEnabled(false); }
						 */
					} else if (isProcessed != null && isProcessed.equals("N")) {

						addButton.setEnabled(true);
						bidCountCheckerBtn.setEnabled(true);
						dispose();
					}
					// createMainPanel();
				} else {
					dispose();
				}
			}
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();
//			System.out.println("Button Name: "+btnName);
			// ----------------priyanka------------------------//
			/*************** send msg,Sep 7 *******************/
			if (btnName != null && btnName.equals("ConfSMSButton")) {
				try {
					boolean isAtLeastOneSelected = false;
					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							isAtLeastOneSelected = true;
							NumberBox qtyToOrderNumberBox = (NumberBox) m_bid_record_list.get(i);
							BigDecimal Approved_Qty = (BigDecimal) qtyToOrderNumberBox.getValue();
							// NumberBox n2 = (NumberBox) additional_List.get(i);
							if (Approved_Qty.signum() != 1) {
								Vector productLine = (Vector) bidDetailsList.get(i);
								int ad_org_id = Integer.parseInt((String) productLine.get(4));
								MOrg deliveryOrg = new MOrg(Env.getCtx(), ad_org_id, null);
								KeyNamePair pp = (KeyNamePair) productLine.get(1);
								int bpId = pp.getKey();
								X_C_BPartner CBPartner = new X_C_BPartner(Env.getCtx(), bpId, get_TrxName1());
								String bpName = CBPartner.getValue() + " " + pp.getName();

								FDialog.error(m_WindowNo, form, " Error", " Provide Approved Qty . Delivery Location"
										+ deliveryOrg.getName() + "  BP Name: " + bpName);
								isEntered = false;
								return;
							}

							NumberBox negotiatePriceBox = (NumberBox) m_negotiate_price_list.get(i);
							BigDecimal negprice = (BigDecimal) negotiatePriceBox.getValue();
							if (negprice.signum() != 1) {
								Vector productLine = (Vector) bidDetailsList.get(i);
								int ad_org_id = Integer.parseInt((String) productLine.get(4));
								MOrg deliveryOrg = new MOrg(Env.getCtx(), ad_org_id, null);
								KeyNamePair pp = (KeyNamePair) productLine.get(1);
								int bpId = pp.getKey();

									X_C_BPartner CBPartner = new X_C_BPartner(Env.getCtx(), bpId, get_TrxName1());
								String bpName = CBPartner.getValue() + " " + pp.getName();

								FDialog.error(m_WindowNo, form, " Error", " Provide Negotiated Price. Delivery Location"
										+ deliveryOrg.getName() + "  BP Name: " + bpName);
								isEntered = false;
								return;
							}
						}
					}
					// if no row selected
					if (!isAtLeastOneSelected) {
						FDialog.error(m_WindowNo, form, "Error",
								"No record has been selected.Please click on Cancel to exit.");
						return;
					}

					isConfirmed = true;

					try {
						FDialog.ask(m_WindowNo, form, "Do u want to send confirmation notification?", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
//									if (isBeforeSave == true) {
//										if (isSave == true) {
//											try {
//												cmd_save();
//											} catch (Exception e) {
//												// TODO Auto-generated catch block
//												e.printStackTrace();
//											}
//											if (isSave == true) {
//												try {
//													// send_message();
//												} catch (Exception e) {
//													// TODO Auto-generated catch block
//													e.printStackTrace();
//												}
//											}
//										}
//									} else {
//										if (!isSave) {
//											try {
//												cmd_save();
//											} catch (Exception e) {
//												// TODO Auto-generated catch block
//												e.printStackTrace();
//											}
//											if (isSave == true && isBeforeSave == true) {
//												try {
//													send_message();
//												} catch (Exception e) {
//													// TODO Auto-generated catch block
//													e.printStackTrace();
//												}
//											}
//										}

//									}
									//Added by Khalid || 08-Oct-2025
									try {
									    // Attempt to save first
									    cmd_save();
									    if (isSave) { // cmd_save() sets this flag on success
									        send_message();
									    } else {
									        FDialog.error(m_WindowNo, form, "Error", "Save failed. Message not sent.");
									    }
									} catch (Exception e) {
									    e.printStackTrace();
									    FDialog.error(m_WindowNo, form, "Error", "An unexpected error occurred: " + e.getMessage());
									}

									if (info != null && !info.equals("")) {
										// 01 Sep 09
										if (info.contains("Error")) {

										}
										try {
											SessionManager.getAppDesktop().closeActiveWindow();
										} catch (Exception e3) {
											System.out.println(
													"Active Desktop closing exception e3:::" + e3.getMessage());
										} finally {
											if (trx != null)
												trx.close();
										}
										FDialog.info(m_WindowNo, form, info);
									}

								} else {
									return;
								}

								if (isSave) {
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

			/******** end *************/

			if (btnName != null && btnName.equals("AuctionCloseButton")) {

				try {
					FDialog.ask(m_WindowNo, form, "Are You sure you want to close this tender?", new Callback<Boolean>() {   

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								insert_data();

							}

							if (info != null && !info.equals("")) {
								// 01 Sep 09
								if (info.contains("Error")) {

								}
								try {
									SessionManager.getAppDesktop().closeActiveWindow();
								} catch (Exception e3) {
									System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
								} finally {
									if (trx != null)
										trx.close();
								}
								FDialog.info(m_WindowNo, form, info);
							}
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}

			}
			
			if (btnName != null && btnName.equals("BidderCountBtn")) {
//				try {
//					FDialog.ask(m_WindowNo, form, "Are You sure you want to close this tender?", new Callback<Boolean>() {
//
//						@Override
//						public void onCallback(Boolean result) {
//							if (result) {
								info ="Total Participient number is "+ bidReplyCount();
//							}
								FDialog.info(m_WindowNo, form, info);
//							}
//				} catch (Exception e2) {
//					e2.printStackTrace();
//				}
//			}
			}
			
			if (btnName != null && btnName.equals("btnOk")) {
				// 29 July 09
				if (isEntered) {
					return;
				} else {
					isEntered = true;
				}
				isConfirmed = false;
				try {
					boolean isAtLeastOneSelected = false;
					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							isAtLeastOneSelected = true;

							isAtLeastOneSelected = true;
							NumberBox n1 = (NumberBox) m_bid_record_list.get(i);
							BigDecimal Approved_Qty = (BigDecimal) n1.getValue();
							// NumberBox n2 = (NumberBox) additional_List.get(i);
							if (Approved_Qty.signum() != 1) {
								Vector productLine = (Vector) bidDetailsList.get(i);
								int ad_org_id = Integer.parseInt((String) productLine.get(4));
								MOrg deliveryOrg = new MOrg(Env.getCtx(), ad_org_id, null);
								KeyNamePair pp = (KeyNamePair) productLine.get(1);
								int bpId = pp.getKey();
								X_C_BPartner CBPartner = new X_C_BPartner(Env.getCtx(), bpId, get_TrxName1());
								String bpName = CBPartner.getValue() + " " + pp.getName();

								FDialog.error(m_WindowNo, form, " Error", " Provide Approved Qty .Delivery Location "
										+ deliveryOrg.getName() + "  BP Name: " + bpName);
								isEntered = false;
								return;
							}

							NumberBox price = (NumberBox) m_negotiate_price_list.get(i);
							BigDecimal negprice = (BigDecimal) price.getValue();
							if (negprice.signum() != 1) {
								Vector productLine = (Vector) bidDetailsList.get(i);
								int ad_org_id = Integer.parseInt((String) productLine.get(4));
								MOrg deliveryOrg = new MOrg(Env.getCtx(), ad_org_id, null);
								KeyNamePair pp = (KeyNamePair) productLine.get(1);
								int bpId = pp.getKey();
								X_C_BPartner CBPartner = new X_C_BPartner(Env.getCtx(), bpId, get_TrxName1());
								String bpName = CBPartner.getValue() + " " + pp.getName();

								FDialog.error(m_WindowNo, form, " Error", " Provide Negotiated Price. Delivery Location"
										+ deliveryOrg.getName() + " BP Name: " + bpName);
								isEntered = false;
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

					try {
						FDialog.ask(m_WindowNo, form, "Do u want to save?", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {

									// 12 July 09
									isSave = false;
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
										isEntered = false;
										return;

									}

									if (info != null && !info.equals("")) {
										// 01 Sep 09
										if (info.contains("Error")) {

										}
										try {
											// SessionManager.getAppDesktop().closeActiveWindow();
										} catch (Exception e3) {
											System.out.println(
													"Active Desktop closing exception e3:::" + e3.getMessage());
										} finally {
											if (trx != null)
												trx.close();
										}
										FDialog.info(m_WindowNo, form, info);
									}
									isEntered = false;// 29 July 09

								} else {
									isEntered = false;// 29 July 09
									return;
								}

								if (isSave) {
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

			else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			}
		} else if (source == auctionInfoField) {
			ListItem listitemLocator = auctionInfoField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Auction_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
				createMainPanel();
				enableOK();
			}
		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			// 29 July 09
			if (isEntered) {
				return;
			} else {
				isEntered = true;
			}
			try {

				try {
					FDialog.ask(m_WindowNo, form, "", "Do You Want To Save ?", new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									// 7 sep 2016
									isSave = false;
									if (!isSave) {
										cmd_save();
									} else {
										info = "Record Already Saved.";
										FDialog.info(m_WindowNo, form, info);
										isEntered = false;
										return;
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
				} catch (Exception e1) {

				}

				/*
				 * boolean ask=FDialog.ask(m_WindowNo, form, "Do u want to save?"); if(ask) { //
				 * 7 sep 2016 isSave = false; if(!isSave) { cmd_save(); } else {
				 * info="Record Already Saved."; FDialog.info(m_WindowNo, form, info);
				 * isEntered=false; return; } isEntered=false;// 29 July 09 } else {
				 * isEntered=false;// 29 July 09 return; }
				 */

				if (isSave) {
				}
			} catch (Exception e1) {
				e1.printStackTrace();
			}
			if (info != null && !info.equals("")) {
				// 01 Sep 09
				if (info.contains("Error")) {

				}
				try {
					SessionManager.getAppDesktop().closeActiveWindow();
				} catch (Exception e3) {
					System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
				} finally {
					if (trx != null)
						trx.close();
				}
				FDialog.info(m_WindowNo, form, info);
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			createMainPanel();
			enableOK();
		}
	} // actionPerformed

	// ----------------priyanka-----------------//

	private Integer getC_BPartner_Location_ID(int C_BPartner_ID) throws SQLException {
		Integer C_BPartner_Location_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT C_BPartner_Location_ID From C_BPartner_Location " + " Where C_BPartner_ID = " + C_BPartner_ID
				+ "");

		PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName1()); // ====Added by rifat on
																						// 23-05-2019 get_TrxName1()
																						// instead of null
		ResultSet rset = pstmt.executeQuery();
		if (rset.next()) {
			C_BPartner_Location_ID = rset.getInt(1);
		}
		rset.close();
		pstmt.close();

		return C_BPartner_Location_ID;

	}

	private Integer getWarehouseID(int AD_Org_ID) throws SQLException {
		int M_Warehouse_ID = 0;
		StringBuffer sql = new StringBuffer("");

		sql.append("SELECT M_Warehouse_ID From  M_Warehouse WHERE AD_Org_ID = " + AD_Org_ID + ""
		// + " where name like '%WH%' "
				+ "");

		PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
		ResultSet rset = pstmt.executeQuery();
		if (rset.next()) {
			M_Warehouse_ID = rset.getInt(1);
		}
		rset.close();
		pstmt.close();

		return M_Warehouse_ID;

	}
	
	private void send_message() throws Exception {

		try {
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			boolean newmsg = false;
			boolean isCommit = true;
			if (trx.isActive()) {
				set_TrxName1(trx.getTrxName());
				// start saving
				// for all product lines
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						String bidline_id_str = (String) m_BidlineIdList.get(i);
						int bidline_id = Integer.parseInt(bidline_id_str);
						X_M_BIDLine bidLine = new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());

						if (bidLine.getsent_outbox_id() <= 0) {
							int C_BPartner_ID = bidLine.getC_BPartner_ID();
							String Ph_NO = getBP_Mobile(productType, C_BPartner_ID);
							// ===Ayesha for rate in message
							X_M_BID mbid = new X_M_BID(Env.getCtx(), bidLine.getM_BID_ID(), get_TrxName1());
							BigDecimal approved_rate = Env.ZERO;
							String tenderConfirmation_sms_text = "";
							if (approvedRate.getValue() != null) {
								approved_rate = (BigDecimal) approvedRate.getValue();
							}

							if (approved_rate.compareTo(Env.ZERO) == 1) {
								tenderConfirmation_sms_text = "Confirmed " + bidLine.getQtyToOrder() + "@" + approved_rate +
								// " against " +bidLine.getM_BID_ID();
										" against " + mbid.getValue();
							} else {
								tenderConfirmation_sms_text = "Confirmed " + bidLine.getQtyToOrder() +
								// end
								// String sms_text="Confirmed " +bidLine.getQtyToOrder() +
								// " against " +bidLine.getM_BID_ID();
										" against " + mbid.getValue();
							}

//							String email_msg = "You are selected in purchase auction " + mbid.getValue() + ".</br>"
//									+ " Purchase Qty : " + bidLine.getQtyToOrder() + "<br>" + " Rate : "
//									+ bidLine.getNegotiatePrice() + " <br> Kazi Farms.";
							Vector productLine = (Vector) bidDetailsList.get(i);
							int ad_org_id = Integer.parseInt((String) productLine.get(4));
							MOrg deliveryOrg = new MOrg(Env.getCtx(), ad_org_id, get_TrxName1());
							KeyNamePair pp = (KeyNamePair) productLine.get(1);
							int bpId = pp.getKey();
							X_C_BPartner CBPartner = new X_C_BPartner(Env.getCtx(), bpId, get_TrxName1());
							
//							//Confrimation E-Mail
//							String email_msg = " <!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>e-Tender Notification</title><style>body{margin:0;padding:0;font-family:Arial,sans-serif;line-height:1.6;color:#333;background-color:#f5f7f9}.container{max-width:600px;margin:20px auto;background:#fff;border-radius:5px;overflow:hidden;box-shadow:0 0 15px rgba(0,0,0,0.1)}.header{background:#1a5276;padding:20px;text-align:center}.header h1{color:#fff;margin:0;font-size:22px}.content{padding:25px}.footer{background:#f2f2f2;text-align:center;padding:15px;font-size:12px;color:#666}.highlight{background:#eaf2f8;padding:15px;border-left:4px solid #1a5276;margin:20px 0}.signature{margin-top:25px;color:#555}@media (max-width:620px){.container{margin:10px;width:auto}}</style></head><body><div class=\"container\"><div class=\"header\"><h1>Kazi Farms Group</h1></div><div class=\"content\"><p>Dear "
//									+ CBPartner.getName()
//									+ ",</p><p>We are pleased to inform you that your company has been selected as the winner of our purchase e-tender <strong>[e-Tender No: "
//									+ mbid.getValue()
//									+ "]</strong>.</p><div class=\"highlight\"><p>Based on the evaluation of bids, the award details are as follows:</p><p><strong>Product:</strong> ["
//									+ product_type
//									+ "]</p></div><p>Our procurement team will issue the formal Purchase Order/Contract shortly.</p><p>Thank you for your participation, and we look forward to a successful partnership.</p><div class=\"signature\"><p>Best regards,<br><strong>Procurement Department</strong><br>Kazi Farms Group</p></div>"
//									+ "</div><div class=\"footer\"><p>©Kazi Farms Group. "
//									+ "All rights reserved.</p><p>This email contains confidential information intended only for the named recipient.</p></div></div></body></html>";
//
//							
//							//Confrimation SMS
//							tenderConfirmation_sms_text = "You are selected in Purchase Tender " + mbid.getValue() + ".\n"
//									+ " Purchase Qty : " + bidLine.getQtyToOrder() + "\n" + " Kazi Farms.";
//							tenderConfirmation_sms_text = "Dear Supplier,\n"
//									+ "Congratulations! Your company has been awarded Purchase e-Tender [No: "
//									+ mbid.getValue() + "]. The Purchase Order will follow shortly." + "\n"
//									+ " Kazi Farms.";

							// Build dynamic email content with delivery locations
	                        String email_msg = buildConfirmationEmailContent(mbid, CBPartner, bidline_id, bidLine.getM_BID_ID());
//	                        System.out.println("Email Content: \n"+email_msg+"\n\n");
	                        
	                        // Updated SMS with delivery details
	                        tenderConfirmation_sms_text = buildConfirmationSMSText(mbid, bidline_id, bidLine.getM_BID_ID());
//	                        System.out.println("Sms Content: \n"+tenderConfirmation_sms_text+"\n\n");
	                        
							String type = "EAuction";
							DateFormat df = new SimpleDateFormat("dd/MM/yy HH:mm:ss");
							Date dNow = new Date();

							java.sql.Connection conn = null;
							java.sql.Statement st = null;
							int ID = -1;

							java.sql.Connection myRemote = null;

							try {
								myRemote = java.sql.DriverManager.getConnection(URL, "adempiere", "adempiere"); 

								if (myRemote != null) { // =======added by rifat on 23-05-2019
									String sql = "SELECT nextval('outbox_id_seq')";

									// String sql = "select nextval('public.outbox_id_seq'::regclass)";

									java.sql.Statement stmt = myRemote.createStatement();
									java.sql.ResultSet rset = stmt.executeQuery(sql);
									while (rset.next()) {
										ID = rset.getInt(1);
									}
									stmt = null;
									rset = null;

									int no = -1;
									if (myRemote != null)
										st = myRemote.createStatement();

									sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\",\"language\") "
											+ "VALUES (" + ID + ",'" + Ph_NO + "','" + tenderConfirmation_sms_text + "',TO_DATE('"
											+ df.format(dNow) + "','YYYY-MM-DD'),'" + type + "','3')";
//									System.out.println("Confirmation SMS:::"+ sql);
									if (st != null)
										no = st.executeUpdate(sql);

									if (no < 1) {
										isCommit = false;
									} else {
//										System.out.println("Outbox ID::"+ ID);
										bidLine.setsent_outbox_id(ID);
										if (!bidLine.save()) {
											isCommit = false;
										}
										// customerMobNO= customerMobNO+" , "+mobile_number;
									} // end SL1001
									newmsg = true;
								} // =======added by rifat on 23-05-2019
							} // try
							catch (Exception ex) {
								log.warning(ex.getMessage());
								System.out.println("insert outbox exception :" + ex.getMessage());
							}

							// =======added by rifat on 23-05-2019
							finally {
								if (st != null) {
									st.close();
									st = null;
								}
								if (myRemote != null) {
									myRemote.close();
									myRemote = null;
								}
							}
							// =======End by rifat on 23-05-2019

							// ====Send Email====

							MBPartner bp = new MBPartner(Env.getCtx(), bidLine.getC_BPartner_ID(), get_TrxName1());
							X_T_EmailBox email = new X_T_EmailBox(Env.getCtx(), 0, get_TrxName1());
							email.setRecord_ID(bidLine.getM_BIDLine_ID());
							email.setEMail((String) bp.get_Value("Email"));
							email.setSubject(" Successful Bidder Notification. e-Tender No:" + mbid.getValue());
							email.setIsHtml(true);
							email.setType(type);
							email.setText(email_msg);
							email.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
							email.set_ValueOfColumn("Description", "Supplier : " + bp.getValue() + "-" + bp.getName());
							if(!email.save())
								System.out.println("Email data not saved properly.");

							// ===End Email
						}
					}
				}
			}
			if (newmsg == true) {
				info = "Message Sent.";
			} else {
				info = "No New Message to Send.";
			}
			if (isCommit == true)
				isSave = true;
			if (isCommit == true & isSave == true) {
				trx.commit(true);

			}
		} catch (Exception e) {
			System.out.println("exp" + e.getMessage() + "" + e.getStackTrace());
			isSave = false;
			trx.rollback();
			info = " No Message Sent.";
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			set_TrxName1(null);
		}

	}
	
	// Helper method to build confirmation email content
	private String buildConfirmationEmailContent(X_M_BID mbid, X_C_BPartner cbPartner, int bidlineId, int bidId) {
	    StringBuilder emailContent = new StringBuilder();
	    
	    // Query to get delivery locations with approved quantities
	    String query = "SELECT org_name, approvedqty, negotiateprice, " +
	                  "(SELECT lastdeliverydate FROM m_bid_delivery mbd WHERE mbd.m_bid_delivery_id = mbr.m_bid_delivery_id) as lastdeliverydate"
	                  + ", kfg_remarks  " +
	                  "FROM m_bid_reply mbr " +
	                  "WHERE mbr.m_bid_id = ? AND mbr.m_bidline_id = ? AND approvedqty > 0";
	    
	    StringBuilder deliveryTable = new StringBuilder();
	    boolean hasDeliveryData = false;
	    
	    try (PreparedStatement pstmt = DB.prepareStatement(query, get_TrxName1())) {
	        pstmt.setInt(1, bidId);
	        pstmt.setInt(2, bidlineId);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if(mbid.getM_Product_Type().contains("C&F")) {
		        deliveryTable.append("<table style='width: 100%; border-collapse: collapse; margin: 15px 0; border: 1px solid #ddd;'>")
		                    .append("<tr style='background-color: #f2f2f2;'>")
 		                    .append("<th style='padding: 8px; border: 1px solid #ddd; text-align: left;'>Approved Rate</th>")
		                    .append("<th style='padding: 8px; border: 1px solid #ddd; text-align: left;'>Delivery Timeline</th>")
		                    .append("<th style='padding: 8px; border: 1px solid #ddd; text-align: left;'>Remarks</th>")
		                    .append("</tr>");
	        }else {
	        	deliveryTable.append("<table style='width: 100%; border-collapse: collapse; margin: 15px 0; border: 1px solid #ddd;'>")
                .append("<tr style='background-color: #f2f2f2;'>")
                .append("<th style='padding: 8px; border: 1px solid #ddd; text-align: left;'>Delivery Location</th>")
                .append("<th style='padding: 8px; border: 1px solid #ddd; text-align: left;'>Quantity</th>")
                .append("<th style='padding: 8px; border: 1px solid #ddd; text-align: left;'>Rate</th>")
                .append("<th style='padding: 8px; border: 1px solid #ddd; text-align: left;'>Delivery Timeline</th>")
                .append("</tr>");
	        }
	        
	        while (rs.next()) {
	            hasDeliveryData = true;
	            String orgName = rs.getString("org_name");
	            BigDecimal approvedQty = rs.getBigDecimal("approvedqty");
	            BigDecimal negotiatePrice = rs.getBigDecimal("negotiateprice");
	            Timestamp lastDeliveryDate = rs.getTimestamp("lastdeliverydate");
	            String deliveryTimeline = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(lastDeliveryDate);
	            String kfg_remarks = rs.getString("kfg_remarks");
	            
	            if(mbid.getM_Product_Type().contains("C&F")) {
		            deliveryTable.append("<tr>")
 		                        .append("<td style='padding: 8px; border: 1px solid #ddd;'>").append(negotiatePrice).append(" BDT</td>")
		                        .append("<td style='padding: 8px; border: 1px solid #ddd;'>").append("As pr terms & Conditions").append("</td>")
		                        .append("<td style='padding: 8px; border: 1px solid #ddd;'>").append(kfg_remarks).append("</td>")
		                        .append("</tr>");
	            }else {
	            	 deliveryTable.append("<tr>")
                     .append("<td style='padding: 8px; border: 1px solid #ddd;'>").append(orgName).append("</td>")
                     .append("<td style='padding: 8px; border: 1px solid #ddd;'>").append(approvedQty).append("</td>")
                     .append("<td style='padding: 8px; border: 1px solid #ddd;'>").append(negotiatePrice).append(" BDT</td>")
                     .append("<td style='padding: 8px; border: 1px solid #ddd;'>").append(deliveryTimeline).append("</td>")
                     .append("</tr>");
	            }
	        }
	        
	        deliveryTable.append("</table>");
	        
	    } catch (SQLException e) {
	        System.out.println("Error building delivery table: " + e.getMessage());
	        deliveryTable.append("<p>Delivery details will be confirmed shortly.</p>");
	    }
	    
	    
	    String type = "";
	    if(mbid.getM_Product_Type().contains("C&F")) {
	    	type = "service";
	    }
	    else {
	    	type = "purchase";
	    }
	    
	    // Build the complete email
	    emailContent.append("<!DOCTYPE html>")
	               .append("<html lang=\"en\">")
	               .append("<head>")
	               .append("<meta charset=\"UTF-8\">")
	               .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
	               .append("<title>e-Tender Award Notification</title>")
	               .append("<style>")
	               .append("body {margin:0;padding:0;font-family:Arial,sans-serif;line-height:1.6;color:#333;background-color:#f5f7f9}")
	               .append(".container {max-width:600px;margin:20px auto;background:#fff;border-radius:5px;overflow:hidden;box-shadow:0 0 15px rgba(0,0,0,0.1)}")
	               .append(".header {background:#1a5276;padding:20px;text-align:center}")
	               .append(".header h1 {color:#fff;margin:0;font-size:22px}")
	               .append(".content {padding:25px}")
	               .append(".footer {background:#f2f2f2;text-align:center;padding:15px;font-size:12px;color:#666}")
	               .append(".highlight {background:#eaf2f8;padding:15px;border-left:4px solid #1a5276;margin:20px 0}")
	               .append(".signature {margin-top:25px;color:#555}")
	               .append("table {width:100%;border-collapse:collapse;margin:15px 0}")
	               .append("th,td {padding:8px;text-align:left;border:1px solid #ddd}")
	               .append("th {background-color:#f2f2f2}")
	               .append("@media (max-width:620px){.container{margin:10px;width:auto}}")
	               .append("</style>")
	               .append("</head>")
	               .append("<body>")
	               .append("<div class=\"container\">")
	               .append("<div class=\"header\"><h1>Kazi Farms Group</h1></div>")
	               .append("<div class=\"content\">")
	               .append("<p>Dear ").append(cbPartner.getName()).append(",</p>")
	               .append("<p>We are pleased to inform you that your company has been selected as the winner of our "+type+" e-tender <strong>[e-Tender No: ").append(mbid.getValue()).append("]</strong>.</p>")
	               .append("<div class=\"highlight\">")
	               .append("<p><strong>AWARD DETAILS:</strong></p>");
	    
	    if (hasDeliveryData) {
	        emailContent.append("<p>Based on the evaluation of bids, the award details are as follows:</p>")
	                   .append(deliveryTable.toString());
	    } else {
	        emailContent.append("<p>Award details will be confirmed in the formal Purchase Order.</p>");
	    }
	    
	        
           if(!mbid.getM_Product_Type().contains("C&F")) {
        	   emailContent.append("</div>")
               .append("<p>Our procurement team will issue the formal Purchase Order/Contract shortly.</p>");
               
          
           }
           emailContent.append("<p>Thank you for your participation, and we look forward to a successful partnership.</p>")
	               .append("<div class=\"signature\">");
	               
           if(mbid.getM_Product_Type().contains("C&F")) {
        	   emailContent.append("<p>Best regards,<br><strong>Supply Chain- Commercial</strong><br>Kazi Farms</p>");
           }else {
        	   emailContent.append("<p>Best regards,<br><strong>Procurement Department</strong><br>Kazi Farms</p>");
           }
	               
           emailContent    .append("</div>")
	               .append("</div>")
	               .append("<div class=\"footer\">")
	               .append("<p>©Kazi Farms. All rights reserved.</p>")
	               .append("<p>This email contains confidential information intended only for the named recipient.</p>")
	               .append("</div>")
	               .append("</div>")
	               .append("</body>")
	               .append("</html>");
	    
	    return emailContent.toString();
	}

	// Helper method to build confirmation SMS text
	private String buildConfirmationSMSText(X_M_BID mbid, int bidlineId, int bidId) {
	    StringBuilder smsText = new StringBuilder();
	    
	    // Query to get delivery locations with approved quantities for SMS
	    
	    String query = "SELECT org_name, approvedqty, negotiateprice, " +
	                  "(SELECT lastdeliverydate FROM m_bid_delivery mbd WHERE mbd.m_bid_delivery_id = mbr.m_bid_delivery_id) as lastdeliverydate " +
	                  "FROM m_bid_reply mbr " +
	                  "WHERE mbr.m_bid_id = ? AND mbr.m_bidline_id = ? AND approvedqty > 0 " ;
	    try (PreparedStatement pstmt = DB.prepareStatement(query, get_TrxName1())) {
	        pstmt.setInt(1, bidId);
	        pstmt.setInt(2, bidlineId);
//	        System.out.println("sms conf query: :"+ query);
	        ResultSet rs = pstmt.executeQuery();
	        
	        smsText.append("Dear Supplier,\n")
	               .append("Congratulations! Your company has been awarded Purchase e-Tender [No: ").append(mbid.getValue()).append("].\n");
	        
	        if (rs.next()) {
	            String orgName = rs.getString("org_name");
	            BigDecimal approvedQty = rs.getBigDecimal("approvedqty");
	            BigDecimal negotiatePrice = rs.getBigDecimal("negotiateprice");
	            Timestamp lastDeliveryDate = rs.getTimestamp("lastdeliverydate");
	            
	            String deliveryTimeline = new SimpleDateFormat("dd/MM/yyyy").format(lastDeliveryDate);
	            
	            smsText.append("Quantity: ").append(approvedQty).append("\n")
	                   .append("Rate: ").append(negotiatePrice).append(" BDT\n")
	                   .append("Delivery Location: ").append(orgName).append("\n")
	                   .append("Delivery By: ").append(deliveryTimeline).append("\n");
	        } else {
	            smsText.append("Details will be provided in the Purchase Order.\n");
	        }
	        
	        smsText.append("The Purchase Order will follow shortly.\n")
	               .append("Kazi Farms.");
	        
	    } catch (SQLException e) {
	        System.out.println("Error building SMS text: " + e.getMessage());
	        smsText.append("Dear Supplier,\n")
	               .append("Congratulations! Your company has been awarded Purchase e-Tender [No: ").append(mbid.getValue()).append("].\n")
	               .append("The Purchase Order will follow shortly.\n")
	               .append("Kazi Farms.");
	        if (get_TrxName1() != null) {
	            Trx.get(get_TrxName1(), false).rollback();
	        }
	        isCommit = false;
	    }
	    
	    return smsText.toString();
	}


	public String getBP_Mobile(String product_type, int C_BPartner_ID) {
//		HashMap data = new HashMap();
		StringBuffer sql = new StringBuffer("");

		String ph_no = "";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		/*
		 * sql.append( "SELECT"+ " bp.c_bpartner_id,phone"+ //1,2,3 " FROM " +
		 * " M_BP_BID_Product pro" +
		 * " JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)" +
		 * " JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id) "+
		 * " WHERE " + " m_producttype='"+product_type+"' " +
		 * " AND bp.c_bpartner_id = "+C_BPartner_ID+" " + " AND pro.isActive='Y'" + //06
		 * Oct 11 "");
		 */

		sql.append("SELECT" + " distinct bp.c_bpartner_id, phone" + // 1,2,3
				" FROM " + " T_BIDBP pro" + " JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)"
				+ " JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id and bploc.isactive='Y') "
				+ " WHERE " + " m_producttype='" + product_type + "' and pro.AD_Org_ID=" + AD_Org_ID
				+ " AND bp.c_bpartner_id = " + C_BPartner_ID + " " + " AND pro.isActive='Y' and phone is not null" + // 06
																														// Oct
																														// 11
				"");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String c_bpartner_id = rs.getString(1);
				ph_no = rs.getString(2);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return ph_no;
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;

		Object locatorFieldvalue = null;
		ListItem listitem = auctionInfoField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
		}

		if (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0) {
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
				boolean selectionBoolValue = isSelectionSelected(source);
				NumberBox approvedQty = (NumberBox) m_bid_record_list.get(i);
				approvedQty.setEnabled(selectionBoolValue);

				NumberBox negotiated_price = (NumberBox) m_negotiate_price_list.get(i);
				negotiated_price.setEnabled(selectionBoolValue);

//				Textbox remarkField = (Textbox) remarks_List.get(i);
//				remarkField.setEnabled(selectionBoolValue);

				Textbox kfg_remarks = (Textbox) kfg_remarks_List.get(i);
//				System.out.println("Remarks: " + kfg_remarks.getValue());
				kfg_remarks.setEnabled(selectionBoolValue);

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
		
		save_message(); 
	} // cmd_save

	String product_type = null;

	private void save_message() throws Exception {
		//
		int mobile_count = 0;
		Object product_typeName = null;
		ListItem listitem = productTypeField.getSelectedItem();
		KeyNamePair product_typeKeyNamePair = null;
		product_type = "";
		int M_Locator_ID = 0;
		boolean isCommit = true;

		Connection app_conn = null; // java.sql.DriverManager.getConnection(AppDB_URL,AppDB_user,AppDB_password);
		Statement pstmt = null;

		try {

			app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
			app_conn.setAutoCommit(false);
			pstmt = app_conn.createStatement();

		} catch (Exception e) {
			System.out.println("Exception::" + e.getMessage());
			try {
				app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
				app_conn.setAutoCommit(false);
				pstmt = app_conn.createStatement();
			} catch (Exception e1) {
				System.out.println("Exception::" + e1.getMessage());
			}
		}

		if (listitem != null) {
			product_typeKeyNamePair = (KeyNamePair) listitem.getValue();
			product_typeName = product_typeKeyNamePair.getName();
		}
		if (product_typeName != null) {
			product_type = product_typeName + "";
			if (product_type.contains(" [")) {
				String[] tt = product_type.split("\\[");
				product_type = tt[0].split("\\ ")[0];
			}
		}
		try {
			trx = Trx.get(Trx.createTrxName(trxName), true); // 30 Dec 10 Masud@Sysnova
			trx.start();
			if (trx.isActive()) {
				set_TrxName1(trx.getTrxName());
				// start saving
				// for all product lines

				// =========Added by rifat on 05-11-2017

//				BigDecimal approved_rate = Env.ZERO;
//				BigDecimal salable_Qty = Env.ZERO;

//				if (approvedRate.getValue() != null) {
//					approved_rate = (BigDecimal) approvedRate.getValue();
//				}
//
//				if (salableQty.getValue() != null) {
//					salable_Qty = (BigDecimal) salableQty.getValue();
//				}

				X_M_BID mbid = new X_M_BID(Env.getCtx(), M_Auction_ID, get_TrxName1());
				// As there are multiple bid, turned off, 6 Oct, 2025
//				mbid.setsalableQty(salable_Qty);
//				mbid.setapprovedRate(approved_rate);
				mbid.setIsConfirmed(isConfirmed);
				if (!mbid.save()) {
					System.out.println("bid Not Saved.");
					isCommit = false;
				} else {
					// === Added by rifat to insert into server-10 (golocdb) database for bidding
					// App =====
					if (isConfirmed && isCommit) {
						try {
							if (app_conn == null) {
								isCommit = false;
								info = info + "\n Not Connected with the Server-10 database";
							}
							pstmt = app_conn.createStatement();
							if (isCommit != false) {
								app_conn.setAutoCommit(false);

								String confirmed = "N";
								if (isConfirmed == true)
									confirmed = "Y";

								// As there are multiple bid, turned off salable_Qty & approvedRate, 6 Oct, 2025
								String sql = " Update M_BID set "
//										+ "salableQty = " + salable_Qty + ",approvedRate=" + approved_rate + ", "
										+ "IsConfirmed='" + confirmed + "'" + " where M_BID_ID = " + M_Auction_ID;
//								System.out.println("Update M_BID:: " + sql);
								int isSave = pstmt.executeUpdate(sql);
								if (isSave < 1) {
									isCommit = false;
									info = info + "\n Not inserted in APP Server-10 database.";
								}
							}

						} catch (SQLException e) {
							isCommit = false;
							System.out.println("exp::" + e.getMessage());
						}

					}

					// === End by rifat
				}
				// =========Added by rifat on 05-11-2017
				int saveCount = 0;
				for (int i = 0; i < m_selectionList.size() && (isCommit != false); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						String bidline_id_str = (String) m_BidlineIdList.get(i);
						int bidline_id = Integer.parseInt(bidline_id_str);
						X_M_BIDLine bidLine = new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());

//						Textbox t1 = (Textbox) m_order_id_List.get(i); //turned off for m_order_id_List is empty || 5, Oct, 2025

						BigDecimal Approved_Qty = null;
						NumberBox qtyToOrderNumberBox = null;
						if (m_bid_record_list.size() != 0) {
							qtyToOrderNumberBox = (NumberBox) m_bid_record_list.get(i);
							Approved_Qty = (BigDecimal) qtyToOrderNumberBox.getValue();
//							System.out.println("Bid Line ID: " + bidline_id + "  Approved_Qty: " + Approved_Qty);
						}

						NumberBox price = (NumberBox) m_negotiate_price_list.get(i);
						BigDecimal negprice = (BigDecimal) price.getValue();
//						System.out.println("  negotiate_price: " + negprice);

						String order_str = "";
//						order_str = t1.getValue(); //turned off for m_order_id_List is empty || 5, Oct, 2025
						NumberBox addtionalQtyNumberBox = null;
						if (additional_List.size() != 0) {
							addtionalQtyNumberBox = (NumberBox) additional_List.get(i);
							bidLine.setAdditionalQty(addtionalQtyNumberBox.getValue());
						}

						// -----------remarks save-------------//
						Textbox r1 = (Textbox) remarks_List.get(i);
						String remarks = r1.getValue();
						// ------------------------------------//
//						System.out.println(order_str);
						if (order_str != "") {
							int orderId = Integer.parseInt(order_str);
							bidLine.setC_Order_ID(orderId);
						}
						
						bidLine.setHelp(remarks);
						bidLine.setQtyToOrder(Approved_Qty);// 06 Oct 11
						bidLine.setNegotiatePrice(price.getValue());

//						System.out.println("BidlineID: " + bidLine.getM_BIDLine_ID());
//						System.out.println("Qty To order: " + bidLine.getQtyToOrder());
//						System.out.println("Negotiate Price: " + bidLine.getNegotiatePrice());
						if (!bidLine.save()) {
							System.out.println("bidline Not Saved.");
							isCommit = false;
						} else {
							// update m_bid_replay data
							Vector productLine = (Vector) bidDetailsList.get(i);
							int m_bid_reply_id = Integer.valueOf(productLine.get(14) + "").intValue();
							X_M_BID_Reply reply = new X_M_BID_Reply(Env.getCtx(), m_bid_reply_id, get_TrxName1());
							reply.setNegotiatePrice(negprice);
							reply.setApprovedQty(Approved_Qty);
							
							Textbox kfg_remarks = (Textbox) kfg_remarks_List.get(i);
							String kfg_remarks_str = kfg_remarks.getValue();
							
//							System.out.println("BP Comment: "+ remarks);
//							System.out.println("KFG Remarks: "+ kfg_remarks_str);
							reply.setbp_comments(remarks);
							reply.setkfg_remarks(kfg_remarks_str);

//							System.out.println("m_bid_reply_id: " + m_bid_reply_id + "  Approved_Qty: " + Approved_Qty
//									+ "  negotiate_price: " + negprice);
							
							//
							String CostDetails = ""+productLine.get(17);
							reply.set_ValueOfColumn("CostDetails", CostDetails);
							//
							
							//
							if (!reply.save()) {
								System.out.println("bidline Not Saved.");
								isCommit = false;
							} else {
								saveCount++;
							}
							// === Added by rifat to insert into server-10 database for bidding App =====
							if (isConfirmed == true && isCommit != false) {
								try {
									if (app_conn == null) {
										isCommit = false;
										info = info + "\n Not Connected with the APP Server-10 database";
									}
									// pstmt = app_conn.createStatement();
									if (isCommit != false) {
										// app_conn.setAutoCommit(false);

										String sql = " Update M_BIDLine set Help = '" + remarks 
//												+"',QtyToOrder=" + Approved_Qty + ",AdditionalQty=" + addtionalQtyNumberBox.getValue()
//												+ ",NegotiatePrice=" + price.getValue() 
												+ "' where M_BIDLine_ID = "
												+ bidLine.getM_BIDLine_ID();
//										System.out.println("update bidline statement::" + sql);
										int isSave = pstmt.executeUpdate(sql);
										if (isSave < 1) {
											isCommit = false;
											info = info + "\n Not inserted in App Server-10 database.";
										}
									}
								} catch (SQLException e) {
									isCommit = false;
									System.out.println("exp::" + e.getMessage());
								}

							}

							// === End by rifat
						}
					}
				}
			}

			if (isCommit != false) {
				isSave = true;
				info = "data updated.";
				trx.commit(true);
				app_conn.commit();
				isBeforeSave = true;
			} else {
				isSave = false;
				trx.rollback();
				info = " Rolled Back. No data inserted.";
			}

		} catch (Exception e) {
			System.out.println("exp" + e.getMessage() + "" + e.getStackTrace());
			isSave = false;
			trx.rollback();
			info = " No data inserted.";
		} finally {
			if (trx != null)
				trx.close();
			if (app_conn != null)
				app_conn.close();
			if (pstmt != null)
				pstmt.close();
			trx = null;
			set_TrxName1(null);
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
//		System.out.println("name::" + name);
		if (value == null) {
			AD_Org_ID = 0;
		} else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
				dispose();

				auctionInfoField.removeAllItems();
				if (productCategory_ID > 0) {

					bidKeyNamePair = getBidInfo("" + AD_Org_ID, productType);
					KeyNamePair[] keyNamePair = bidKeyNamePair;
					auctionInfoField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++) {
						auctionInfoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					auctionInfoField.renderAll();
				}
			}

			if (("" + name).equals("M_Locator_ID")) {
				M_Auction_ID = Integer.parseInt(("" + value));
			}

			if (("" + name).equals("Number")) {
				BigDecimal price = (BigDecimal) value;
				// negotiateprice_box.setValue(price);
				for (int i = 0; i < m_negotiate_price_list.size(); i++) {
					NumberBox nm = (NumberBox) m_negotiate_price_list.get(i);
					Textbox Order = (Textbox) m_order_id_List.get(i);
					System.out.println(Order.getValue());
					if (Order.getValue() == "")
						nm.setValue(price);
					// price_List.set(i, price);

				}
				// addProductLines(m_product, m_qty);
			}

//			KeyNamePair[] keyNamePair = getBidInfo(""+AD_Org_ID);
//			locatorField.removeAllItems();
//			dispose();
//			for (int i = 0; i < keyNamePair.length; i++)
//			{
//				locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
//			}
//			productLayout.renderAll();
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

	public Connection getConnection(boolean isAutoCommit) {

		dbserver_ip = "192.168.152.181";
//		System.out.println("-------- PostgreSQL " + "JDBC Connection Testing ------------");
		try {
			Class.forName("org.postgresql.Driver");

		} catch (ClassNotFoundException e) {

			System.out.println("Where is your PostgreSQL JDBC Driver? " + "Include in your library path!");
			log.info("Where is your PostgreSQL JDBC Driver? " + "Include in your library path!");
			e.printStackTrace();
			return con;
		}
		System.out.println("PostgreSQL JDBC Driver Registered!");
		try {
			// String database_name = "smsd";
			// String database_user = "smsd";
			// String database_password = "smsd";

			String database_name = "adempiere";
			String database_user = "adempiere";
			String database_password = "adempiere";

			String url = "jdbc:postgresql://" + dbserver_ip + ":5432/" + database_name;
			con = DriverManager.getConnection(url, database_user, database_password);

//            con = DriverManager.getConnection(
//                    "jdbc:postgresql://192.168.152.181:5432/adempiere","adempiere", "adempiere");
			con.setAutoCommit(isAutoCommit);
		} catch (Exception e) {

			System.out.println("Connection Failed! Check output console");
			log.info("Connection Failed! Check output console");
			// logger.info("Connection Failed! Check output console");
			e.printStackTrace();
			return con;
		}
		if (con != null) {
			System.out.println("You made it, take control your database now!");
		} else {
			System.out.println("Failed to make connection!");
			log.info("Failed to make connection!");
			// logger.info("Failed to make connection!");
		}
		return con;
	}

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public HashMap getBP_Mobile_List(String product_type) {
		HashMap data = new HashMap();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
//				"SELECT"+ 
//				" mobilenumber,pro.c_bpartner_id"+  //1,2,3
//				" FROM " +
//				" M_BP_BID_Product pro" +
//				" JOIN M_BID_BP bp on (bp.c_bpartner_id=pro.c_bpartner_id)"+
//				" WHERE " +
//				" m_producttype='"+product_type+"'" +
//				"");
				"SELECT" + " phone,bp.c_bpartner_id" + // 1,2,3
						" FROM " + " M_BP_BID_Product pro"
						+ " JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)"
						+ " JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id) " + " WHERE "
						+ " pro.isactive='Y' " + " AND m_producttype='" + product_type + "'" + "");
		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String ph_no = rs.getString(1);
				String c_bpartner_id = rs.getString(2);
				data.put(ph_no, c_bpartner_id);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	public void insert_data() {
		// HashMap bidLine_List = getBidLine_List(M_Bid_ID);
		// Timestamp closing_date = get_ClosingDate(M_Bid_ID); // 06 Oct 11
		ArrayList data = new ArrayList();
		ResultSet rs = null;
		PreparedStatement pstmt = null;
		java.sql.Connection conn = null;
		java.sql.Statement statement = null;
		java.sql.Connection myRemote = null;

		Connection app_conn = null;
		Statement app_stmt = null;

		try {

			app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
			app_conn.setAutoCommit(false);
			app_stmt = app_conn.createStatement();
		} catch (Exception e) {
			System.out.println("Exception::" + e.getMessage());
			try {
				app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
				app_conn.setAutoCommit(false);
				app_stmt = app_conn.createStatement();
			} catch (Exception e1) {
				System.out.println("Exception::" + e1.getMessage());
			}
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				if (conn != null)
					conn = null;
				if (myRemote != null)
					myRemote.close();
				myRemote = null;

			} catch (Exception e) {
				System.out.println("SQL Exception::" + e.getMessage());
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		// =====Added by rifat on 2024-05-23 ====

		// HashMap app_map=new HashMap();
		ArrayList app_reply = new ArrayList();

//		String app_query = " SELECT  P_AuctionReply_ID,bid_qty,bid_rate,bp_comments,created_at,BidLine_ID "
//				+ " from T_P_AuctionReply br\n" + 
//				"  where BID_ID="+M_Bid_ID+" \n"
//				+ " and created_at = (Select max(created_at) from T_P_AuctionReply br1 where BID_ID="+M_Bid_ID
//				+"  and br.BidLine_ID=br1.BidLine_ID "
//				+"  AND created_at <= '" +closing_date+ "') \n"
//				+" order by BidLine_ID,created_at";

		String app_query = "SELECT p_auctionreply_id, bid_id, bidline_id, auction_no, org_name, "
				+ "product, description, required_qty, bid_qty, bid_rate, bp_comments, "
				+ "created_at, m_bid_delivery_id "
				+ " , costdetails,portdays,depotdays,shippingdays, service_remarks "
				+ " " + "FROM " + "m_bid_reply where bid_id=" + M_Auction_ID;
//		System.out.println("app_query::" + app_query);
		Statement app_stmt_1 = null;
		ResultSet app_rs = null;

		try {

			if (app_conn != null) {
				app_stmt_1 = app_conn.createStatement();
				app_rs = app_stmt_1.executeQuery(app_query);

				while (app_rs.next()) {
					Vector line = new Vector();

					line.add(app_rs.getInt(1)); // p_auctionreply_id
					line.add(app_rs.getInt(2)); // bid_id
					line.add(app_rs.getInt(3)); // bidline_id
					line.add(app_rs.getString(4)); // auction_no
					line.add(app_rs.getString(5)); // org_name
					line.add(app_rs.getString(6)); // auction_no
					line.add(app_rs.getString(7)); // auction_no
					line.add(app_rs.getBigDecimal(8)); // Created
					line.add(app_rs.getBigDecimal(9));
					line.add(app_rs.getBigDecimal(10));
					line.add(app_rs.getString(11));
					line.add(app_rs.getTimestamp(12));
					line.add(app_rs.getInt(13));
					//costdetails,portdays,depotdays,shippingdays
					line.add(app_rs.getString(14)); //costdetails
					line.add(app_rs.getBigDecimal(15)); // portdays
					line.add(app_rs.getBigDecimal(16)); // depotdays
					line.add(app_rs.getBigDecimal(17)); // shippingdays
					line.add(app_rs.getString(18)); //service_remarks
					//
					app_reply.add(line);
					// app_map.put(app_rs.getInt(6),line);
				}
			}
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, app_query.toString(), e);
		} finally {
			try {
				if (app_rs != null)
					app_rs.close();
				if (app_stmt_1 != null)
					app_stmt_1.close();
			} catch (SQLException e) {
				System.out.println("exp::" + e.getMessage());
			}
		}

		// ===En by rifat

		try {
			trxName = "KFGPrcessSMS";
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName1(trx.getTrxName());
				// String product_type="C";
				// HashMap hm=getBP_Mobile_List(productType);
				int count_insert = 0;
				int count_insert1 = 0;
				int app_insert = 0;
				String inbox_id_str = "", ph_no = "", sms_text = "";
				Timestamp receive_date = null;
				int m_bid_id = M_Auction_ID;

				if (app_reply != null) {
					for (int a = 0; a < app_reply.size() && isCommit; a++) {
						Vector line = (Vector) app_reply.get(a);
						int p_auctionreply_id = (Integer) line.get(0);
						int bid_id = (Integer) line.get(1);
						int bidline_id = (Integer) line.get(2);
						String auction_no = (String) line.get(3);
						String org_name = (String) line.get(4);
						String product = (String) line.get(5);
						String description = (String) line.get(6);
						BigDecimal required_qty = (BigDecimal) line.get(7);
						BigDecimal bid_qty = (BigDecimal) line.get(8);
						BigDecimal bid_rate = (BigDecimal) line.get(9);
						String bp_comments = (String) line.get(10);
						Timestamp created_at = (Timestamp) line.get(11);
						int m_bid_delivery_id = (Integer) line.get(12);
						
						//costdetails,portdays,depotdays,shippingdays (13-16)
						String costdetails = (String) line.get(13);
						BigDecimal portdays = (BigDecimal) line.get(14);
						BigDecimal depotdays = (BigDecimal) line.get(15);
						BigDecimal shippingdays = (BigDecimal) line.get(16);
						String service_remarks = (String) line.get(17);
						//

						X_M_BID_Reply reply = new X_M_BID_Reply(Env.getCtx(), 0, get_TrxName1());
						reply.setp_auctionreply_id(p_auctionreply_id);
						reply.setM_BID_ID(m_bid_id);
						reply.setM_BIDLine_ID(bidline_id);
						reply.setauction_no(auction_no);
						reply.setorg_name(org_name);
						reply.setProduct(product);
						reply.setDescription(description);
						reply.setrequired_qty(required_qty);
						reply.setBID_Qty(bid_qty);
						reply.setbid_rate(bid_rate);
						reply.setbp_comments(bp_comments);
						reply.setcreated_at(created_at);
						reply.setM_Bid_Delivery_ID(m_bid_delivery_id);
						//
						reply.set_ValueOfColumn("costdetails", costdetails);
						reply.set_ValueOfColumn("portdays", portdays);
						reply.set_ValueOfColumn("depotdays", depotdays);
						reply.set_ValueOfColumn("shippingdays",shippingdays);
						reply.set_ValueOfColumn("service_remarks",service_remarks);
						//
						if (!reply.save()) {
							System.out.println("Not Saved.");
							isCommit = false;
						} else {
							app_insert++;
						}

					} // For loop end
				}
				// ====End by rifat

				if (m_bid_id > 0 && isCommit) // && (count_insert >0 || app_insert > 0)
				{
					X_M_BID bid = new X_M_BID(Env.getCtx(), m_bid_id, get_TrxName1());
					bid.setProcessed(true);
					if (!bid.save()) {
						isCommit = false;
						System.out.println("bid Not Saved.");
					} else {
						// === Added by rifat to insert into server-10 database for bidding App =====
						if (isCommit != false) {
							try {
								if (app_conn == null) {
									isCommit = false;
									info = info + "\n Not Connected with the Server-10 database";
								}
								if (isCommit != false) {

									String SQL = " Update M_BID set Processed='Y' where M_BID_ID = " + M_Auction_ID;

									int isSave = app_stmt.executeUpdate(SQL);
									if (isSave < 1) {
										isCommit = false;
										info = info + "\n Not inserted in Server-10 database.";
									}
								}

							} catch (SQLException e) {
								isCommit = false;
								System.out.println("exp::" + e.getMessage());
							}

						}

						// === End by rifat
					}
				}
				info = " Total bid rate inserted From APP : " + app_insert;
				System.out.println("Total invalid bid rate inserted: " + count_insert1);

				isSave = true;
				trx.commit(true);
				app_conn.commit();
			} // if(trx.isActive())
		} catch (Exception e) {
			System.out.println("exp" + e.getMessage() + "" + e.getStackTrace());
			isSave = false;
			trx.rollback();
			info = " No data inserted.";
		} finally {
			if (trx != null)
				trx.close();

			try {
				if (app_conn != null)
					app_conn.close();
				if (pstmt != null)
					pstmt.close();
			} catch (SQLException e) {
				System.out.println("exp::" + e.getMessage());
			}
			trx = null;
			set_TrxName1(null);
		}
	}
	
	//Added by Khalid || 09-Oct-2025
	public int bidReplyCount() {
		ResultSet rs = null;
		PreparedStatement pstmt = null;
		java.sql.Connection conn = null;
		java.sql.Connection myRemote = null;

		Connection app_conn = null;
		Statement app_stmt = null;

		try {

			app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
			app_conn.setAutoCommit(false);
			app_stmt = app_conn.createStatement();
		} catch (Exception e) {
			System.out.println("Exception::" + e.getMessage());
			try {
				app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
				app_conn.setAutoCommit(false);
				app_stmt = app_conn.createStatement();
			} catch (Exception e1) {
				System.out.println("Exception::" + e1.getMessage());
			}
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				if (conn != null)
					conn = null;
				if (myRemote != null)
					myRemote.close();
				myRemote = null;

			} catch (Exception e) {
				System.out.println("SQL Exception::" + e.getMessage());
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}

		// =====Added by rifat on 2024-05-23 ====

		// HashMap app_map=new HashMap();
		ArrayList app_reply = new ArrayList();
		
		String bid_reply_count_query = "SELECT COUNT(DISTINCT bidline_id) AS participant_count "
				+ "FROM m_bid_reply mbr where bid_id=" + M_Auction_ID;
//		System.out.println("bid_reply_count_query::" + bid_reply_count_query);
		Statement app_stmt_1 = null;
		ResultSet app_rs = null;
		int bidderCount = 0; 
		try {

			if (app_conn != null) {
				app_stmt_1 = app_conn.createStatement();
				app_rs = app_stmt_1.executeQuery(bid_reply_count_query);

				while (app_rs.next()) {
					bidderCount = app_rs.getInt(1); // bid_count
				}
			}
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, bid_reply_count_query.toString(), e);
		} finally {
			try {
				if (app_rs != null)
					app_rs.close();
				if (app_stmt_1 != null)
					app_stmt_1.close();
			} catch (SQLException e) {
				System.out.println("exp::" + e.getMessage());
			}
		}
		return bidderCount;
	}

	public ArrayList getBidList(int M_Bid_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
//		sql.append(
//		"SELECT"+ 
//		//-- Product
//		" a.c_bpartner_id,bp.name,m_bidline_id,receivedate," +
//		" COALESCE(qtytoorder,0) as qtytoorder,rate" +
//		" ,help,sent_outbox_id,COALESCE(additionalqty,0) as additionalqty,a.c_order_id"
//		+ " ,COALESCE(negotiateprice,0) as negotiateprice "  //1,2,3
//		+ " ,ROW_NUMBER() over(order by rate) " +
//		" FROM m_bidline a"+
//		" join c_bpartner bp on(a.c_bpartner_id=bp.c_bpartner_id)"+
//		" WHERE " +
//		" m_bid_id="+M_Bid_ID+" AND a.AD_Client_ID="+AD_Client_ID+"" +
//		" Order by rate desc "+
//		"");
		// Added by Khalid 24 aug || for multiple bid data
		sql.append("SELECT bl.c_bpartner_id, bp.name, bidr.m_bidline_id, "
//				+ "bl.receivedate, " turned off by khalid 25 aug
				+ "bidr.p_auctionreply_id, bd.ad_org_id, bidr.bid_qty, bidr.bid_rate, "
				+ "bidr.bp_comments, bl.help, bl.sent_outbox_id, bl.c_order_id, bidr.created_at, "
				+ " ROW_NUMBER() over(order by bidr.bid_rate) as row_number ,  coalesce(bidr.negotiateprice, 0) as negotiateprice, "
				+ "bidr.m_bid_reply_id, bd.qtyrequired as requiredQty, coalesce(bidr.approvedqty, 0) as approvedqty"
				+ " , bidr.CostDetails , bidr.service_remarks  "
				+ " FROM M_BID b " + "JOIN M_Bid_Delivery bd on(b.M_BID_ID = bd.M_BID_ID) "
				+ "JOIN M_BIDLine bl on(b.M_BID_ID = bl.M_BID_ID) "
				+ "JOIN C_BPartner bp on(bl.C_BPartner_ID = bp.C_BPartner_ID) "
				+ "JOIN m_bid_reply bidr on(bidr.m_bidline_id  = bl.M_BIDLine_ID and bidr.M_Bid_Delivery_ID = bd.M_Bid_Delivery_ID) "
				+ "WHERE b.m_bid_id = " + M_Bid_ID + " ORDER BY bd.ad_org_id, bidr.bid_rate ASC " + "");
//		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0; // 23 Feb 10
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				// Added by Khalid || 24Aug, 2025
				line.add(new Boolean(false)); // 0-Selection
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2)); // 1-partner id, 2-name
				line.add(pp);
				line.add(rs.getString(3)); // 3-bidline_id
				line.add(rs.getString(4)); // 4-p_auctionreply_id
				line.add(rs.getString(5)); // 5-ad_org_id
				line.add(rs.getString(6)); // 6-bid_qty
				line.add(rs.getString(7)); // 7-bid_rate
				line.add(rs.getString(8)); // 8-bp_comments
				line.add(rs.getString(9)); // 9-help
				line.add(rs.getInt(10)); // 10-sent_outbox_id
				line.add(rs.getInt(11)); // 11-c_order_id
				line.add(rs.getString(12)); // 12-created_at
//				line.add(rs.getString(13)); // 14-BidLine_ID
				line.add(rs.getString(13)); // 13-ROW_NUMBER
				line.add(rs.getString(14)); // 14 -negotiate price
				line.add(rs.getString(15)); // 15 - m_bid_reply_id
				line.add(rs.getString(16)); // 16 - required qty
				line.add(rs.getString(17)); // 17 -approvedQty
				line.add(rs.getString(18)); // 17 - CostDetails
				line.add(rs.getString(19)); //18- service_remarks
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

//		System.out.println("data::" + data);
		return data;
	}

	public String getBidListBP_type(int M_Bid_ID, int M_BidLine_ID) {
		StringBuffer sql = new StringBuffer("");
		String bp_type = "1";

		sql = new StringBuffer("");
		sql.append(" Select bidBp.partner_type from m_bid bid" + " join m_bidline bidl on (bid.m_bid_id=bidl.m_bid_id) "
				+ " join c_bpartner bp on (bp.c_bpartner_id=bidl.c_bpartner_id)"
				+ " join T_BIDBP bidBp on (bidBp.c_bpartner_id=bidl.c_bpartner_id and bidBp.m_producttype=bid.m_product_type)"
				+ " where	bid.m_bid_id=" + M_Bid_ID + " and bidl.m_bidline_ID=" + M_BidLine_ID + "");
		// System.out.println("getBidListBP_type
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				bp_type = rs.getString(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return bp_type;
	}

	public void set_TrxName1(String trxName1) {
		m_trxName1 = trxName1;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName1() {
		return m_trxName1;
	} // getTrx

	/*
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public HashMap getBidLine_List(int bid_id) {
		HashMap data = new HashMap();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" + " c_bpartner_id,m_bidline_id,c_order_id" + // 1,2,3
				" FROM " + " m_bidline" + " WHERE " + " m_bid_id=" + bid_id + "");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String c_bpartner_id = rs.getString(1);
				String bidline_id = rs.getString(2);
				String c_order_id = rs.getString(3);
				data.put(c_bpartner_id, bidline_id);
				if (c_order_id != null && c_order_id.equals(""))
					m_order_id_map.put(bidline_id, c_order_id);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	public Timestamp get_ClosingDate(int M_Bid_ID) {
		Timestamp closing_date = null;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" SELECT " + " decisiondate   " + " FROM  M_BID " + " WHERE M_BID_ID=" + M_Bid_ID + "");
//		System.out.println("decisiondate sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				closing_date = rs.getTimestamp(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return closing_date;
	}

	public Timestamp get_reqdaterequired(String reqNo) {
		Timestamp closing_date = null;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(
				" SELECT " + " daterequired   " + " FROM M_Requisition " + " WHERE documentno= '" + reqNo + "'" + "");
//		System.out.println("get_reqdaterequired sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				closing_date = rs.getTimestamp(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return closing_date;
	}

	public ArrayList getBidReplyList(int M_Bid_ID, int M_BIDLine_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");

		// Added by Khalid 25 aug || for multiple bid data
		sql.append("SELECT bidr.m_bid_reply_id FROM m_bid_reply bidr " + "WHERE m_bid_id = " + M_Bid_ID
				+ " and m_bidline_id=" + M_BIDLine_ID);
//		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::" + sql.toString());
		// log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName1());
			ResultSet rs = pstmt.executeQuery();
			int count = 0; // 23 Feb 10
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getString(1)); // 0- m_bid_reply_id
				data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
//		System.out.println("data::" + data);
		;
		return data;
	}
}
