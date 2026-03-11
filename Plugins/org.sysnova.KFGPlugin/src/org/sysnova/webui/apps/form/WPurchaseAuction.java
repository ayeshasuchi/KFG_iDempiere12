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

/*
 * 
 * Send SMS / Email to Supplier for Purchase Auction
 * @version v 1.0   2025-02-12 by rifat Nahid
 * 
 */

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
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
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.sysnova.model.X_M_BID;
import org.sysnova.model.X_M_BIDLine;
import org.sysnova.model.X_M_Bid_Delivery;
import org.sysnova.model.X_T_ChallanLine;
import org.sysnova.model.X_T_EmailBox;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.SendSmsByType;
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

public class WPurchaseAuction extends SendSmsByType
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/*
	// test[have to be open]
	private final String URL = "jdbc:postgresql://172.16.253.22:5433/sms_15nov2022";
	private final String AppDB_URL = "jdbc:postgresql://172.16.253.22:5433/golocdb_08nov2023";
	private final String web_Link_IP = "172.16.9.52:8080"; 
	private final String AppDB_user = "auctionapp";
	private final String AppDB_password = "auctionapp";
	// test[have to be open]
*/
	
	// live[have to be open]
	private final String web_Link_IP = "auction.kazifarms.net";
	private final String AppDB_URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; 
	private final String AppDB_user = "appuser1"; 
	private final String AppDB_password = "kfg@app@2022";
	// live[have to be open]
	 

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
	private static CLogger log = CLogger.getCLogger(WPurchaseAuction.class);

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
	private Label locatorLabel = new Label();
	// private Label wareHouseLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
//	private Groupbox grpDelivaryDetailsPanel = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;
	/** Other parameters */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = Trx.createTrxName("Auctionsms"); // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute = null;
	GridField m_gridField = null;
	//////////////////////////////////////////////
	// private int AD_Org_ID=0;
	private int M_Locator_ID = 0;
	private int productCategory_ID = 0;
	private String productType = null;

	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList m_locatorList = new ArrayList();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	private String info = "";

	// private Listbox locatorField = new Listbox();

	// ArrayList productList =new ArrayList();

	Grid productLayout = new Grid();
	Grid deliveryLayout = new Grid();// Added by Khalid
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Panel deliveryDetailsPanel = new Panel(); // Added by Khalid
	int ad_warehouse_id = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	private Label dateLabel1 = new Label();
	// private WDateEditor dateField1 = new WDateEditor();
	private WDatetimeEditor dateField1 = new WDatetimeEditor(); // 06 Oct 11 Muntasim

	KeyNamePair[] locatorKeyNamePair;
	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	boolean isEntered = false; // 29 July 09
	String versionNo = "v 1.1.0 2011/10/06"; // 06 Oct 11 10.04 AM
	int M_Movement_ID = 0; // 01 Sep 09
	private Listbox locatorField1 = new Listbox();// 08 Nov 09
	private Listbox productCategoryField = new Listbox();// 08 Nov 09

	Grid summaryLayout = new Grid();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();
	// private Textbox desc; // 12 Aug 09
	private Textbox sms_textBox; // 12 Aug 09
	private Textbox desc_textBox; // 12 Aug 09
	private Textbox Requisition_No_textBox; // 12 Aug 09
	
	String dbserver_ip = "";
	java.sql.Connection con = null;

	private Label orgLabel = new Label();
	private WEditor orgField;
	private int AD_Org_ID = 0;

	private Label dl_orgLabel = new Label();
	private WEditor dl_orgField;
	private int dl_AD_Org_ID = 0;

	private Label farm_orgLabel = new Label();
	private WEditor farm_orgField;
	private int farm_AD_Org_ID = 0;

	private Label numberLabel = new Label();
	private NumberBox number_box = new NumberBox(false);
	private NumberBox number_box1 = new NumberBox(false);
	private String m_trxName1 = null;
	BigDecimal bid_offer_rate = Env.ZERO;

	// ====Added by rifat on 2024-05-18

	/*
	 * private final String AppDB_URL =
	 * "jdbc:postgresql://172.16.253.10:5432/golocdb"; private final String
	 * AppDB_user = "auctionapp"; private final String AppDB_password =
	 * "auctionapp10";
	 */
	boolean isCommit = true;

	ArrayList bidBPList = new ArrayList();

	// Added By Khalid
	private Button addbtn = new Button();
	private ArrayList<Vector> deliveryDetailsList = new ArrayList<Vector>();
	private Textbox remarksField;
	private Label remarksLabel;
	private Label lastDelivaryDateLabel;
	private WDateEditor lastDeliveryDateField = new WDateEditor();

	// Constants for Vector indices
	private static final int ORG_ID = 0;
	private static final int ORG_NAME = 1;
	private static final int REQUIRED_QTY = 2;
	private static final int REMARKS = 3;
	private static final int LAST_DELIVERY_DATE = 4;
	
	String descriptionText = null; //to save description
	// End Khalid
	
	private Textbox linkField = new Textbox();

	/////////////////////////////////////////////////////////////

	public WPurchaseAuction() {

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

		if (m_productList != null)
			m_productList.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();

		// Added By Khalid
		if (deliveryDetailsList != null) {
			deliveryDetailsList.clear();
		}

		if (deliveryLayout != null) {
			deliveryLayout.getChildren().clear();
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

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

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
		// Date set to Login Date
		// dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// dateField1.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// dateField1.getComponent().getTimebox().setStyle("placeholder:hrs:mins");

		/*
		 * DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm"); Timestamp
		 * dd=new Timestamp(System.currentTimeMillis());
		 * System.out.println(dateFormat.format(dd)); dateField1.setValue(dd);
		 * dateField1.getComponent().getTimebox().setPlaceholder("HH:mm");
		 */

		LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
		Timestamp ts = Timestamp.valueOf(now);
		dateField1.setValue(ts);
		
		dateField.setValue(new Timestamp(System.currentTimeMillis()));
		//dateField1.setValue(new Timestamp(System.currentTimeMillis()));
		lastDeliveryDateField.setValue(new Timestamp(System.currentTimeMillis()));

		MLookup dorgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		dl_orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		dl_orgField.addValueChangeListener(this);

		MLookup forgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		farm_orgField = new WTableDirEditor("AD_Org_ID", false, false, true, forgL);
		farm_orgField.addValueChangeListener(this);
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		Caption caption = new Caption("BID Creation"); // 01 Aug 09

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

		// product category
		Label productCategoryLabel = new Label("Product Type");
		productCategoryLabel.setWidth("40px");
		productCategoryField.setStyle("width: 90%");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = getProductTypes("0");
		for (int i = 0; i < productCategoryPair.length; i++) {
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel.rightAlign(), 1);
		row1.appendCellChild(productCategoryField, 3);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);

		//Turned off by Khalid - 18-Aug, 2025
//		// Auction Date
//		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Auction Date"));
//		dateLabel.setStyle("left:0%; width:40%");
//		row1.appendCellChild(dateLabel.rightAlign(), 1);
//		row1.appendCellChild(dateField.getComponent(), 1);

		// Auction Closing Date Time
		dateLabel1.setText(Msg.getMsg(Env.getCtx(), "Auction Closing Time"));
		row1.appendCellChild(dateLabel1.rightAlign(), 1);
		row1.appendCellChild(dateField1.getComponent(), 3);

		row1 = rows.newRow();

		dl_orgLabel.setValue("Receiving Location");
		dl_orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		// row1.appendCellChild(dl_orgLabel.rightAlign(),1);
		// row1.appendCellChild(dl_orgField.getComponent(),3);
		dl_orgField.setReadWrite(false);

		farm_orgLabel.setValue("Farm Name");
		// farm_orgLabel.setTooltiptext("Egg Farm"); // 04 Aug 09
		// row1.appendCellChild(farm_orgLabel.rightAlign(),1);
		// row1.appendCellChild(farm_orgField.getComponent(),3);

		row1 = rows.newRow();
		numberLabel = new Label("Offer Price");
		number_box1.setValue("0");
		// row1.appendCellChild(numberLabel.rightAlign(),1);
		// row1.appendCellChild(number_box1,3);
		number_box1.setVisible(false);

		numberLabel = new Label("Required Qty");
		number_box.setValue(Env.ZERO);

//		row1.appendCellChild(numberLabel.rightAlign(),1);
//		row1.appendCellChild(number_box,3);
//		number_box.setVisible(false);

		Label textLabel = new Label("SMS Text");
		// You Are Invited for BID.Return SMS As:BidNumber<space>Type<space>Rate
		sms_textBox = new Textbox("");
		sms_textBox.setWidth("98%");
		sms_textBox.setHeight("50px");
		int maxLength = 200;
		sms_textBox.setMaxlength(maxLength);
		// sms_textBox.addEventListener(Events.ON_CHANGE, this);
		// row1.appendCellChild(textLabel.rightAlign(),1);
		// row1.appendCellChild(sms_textBox,6);

		// Relocated by Khalid
		row1 = rows.newRow();
		row1.setStyle("background :#d7ecff");
		

		row1 = rows.newRow();
		textLabel = new Label("Auction Parameter \n (Description)");
		desc_textBox = new Textbox("");
		desc_textBox.setWidth("90%");
		desc_textBox.setHeight("50px");
		desc_textBox.setMultiline(true);
		row1.appendCellChild(textLabel.rightAlign(), 1);
		row1.appendCellChild(desc_textBox, 5);
		
		Label textLabel1 = new Label(" ");
		textLabel1 = new Label("Requisition No*");
		Requisition_No_textBox = new Textbox("");
		Requisition_No_textBox.setWidth("90%");
		Requisition_No_textBox.setHeight("50px");
		Requisition_No_textBox.setMultiline(true);
		Requisition_No_textBox.setPlaceholder("Enter all Requisition Numbers, separated by commas (,)");
		row1.appendCellChild(textLabel1.rightAlign(), 1);
		row1.appendCellChild(Requisition_No_textBox, 1);	
		
		row1 = rows.newRow();
		row1.setStyle("background :#d7ecff");
		orgLabel.setValue("Delivery Location");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 4);

		// Require Quantity
		numberLabel = new Label("Required Qty");
		number_box.setValue(Env.ZERO);
		numberLabel.setStyle("width:60%");
		row1.appendCellChild(numberLabel.rightAlign(), 1);
		row1.appendCellChild(number_box, 2);
		number_box.setVisible(false);

		row1 = rows.newRow();
		row1.setStyle("background :#E8E8E8");
				
		Label t = new Label("Attachment Link");
		row1.appendCellChild(t.rightAlign(), 1);
		row1.appendCellChild(linkField, 7);
		ZKUpdateUtil.setWidth(linkField, "100%");
		
		// Added by Khalid
		row1 = rows.newRow();
		row1.setStyle("background :#E8E8E8");
		
		// Last Delivery Date
		lastDelivaryDateLabel = new Label();
		lastDelivaryDateLabel.setText(Msg.getMsg(Env.getCtx(), "Last Delivery Date"));
		row1.appendCellChild(lastDelivaryDateLabel.rightAlign(), 1);
		row1.appendCellChild(lastDeliveryDateField.getComponent(), 2);

		// Remarks.
		remarksLabel = new Label("Remarks*");
		remarksField = new Textbox();
		remarksField.setValue("");
		remarksField.setStyle("width:99%");
		row1.appendCellChild(remarksLabel.rightAlign(), 1);
		row1.appendCellChild(remarksField, 3);
		
		

		// Add Button--Khalid
		addbtn.setLabel("Add New Line");
		addbtn.addEventListener(Events.ON_CLICK, this); // Add click handler
		addbtn.setStyle("background: #45a049;\n"
				+ "            color: white;\n"
				+ "            padding: 8px 24px;\n"
				+ "            font-size: 16px;\n"
				+ "            cursor: pointer;");;
		row1.appendCellChild(addbtn, 1);
		// End Khalid

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setStyle("position: absolute; bottom: 2%; right: 1%; border: normal; overflow: auto;");
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getProductTypes(String wareHouseId) {
//		String sql = ""+
//					" SELECT " +
//					//" rl.name || '['|| rl.value ||']',AD_Ref_List_ID   " +
//					" AD_Ref_List_ID ,rl.value||' ['||rl.name||']'  " +
//					" FROM  AD_Reference r  " +
//					" join AD_Ref_List rl on (rl.AD_Reference_id=r.AD_Reference_id)" +
//					" WHERE  " +
//					" r.name ='Auction_ProductType_Purchase'" +
//					//" r.AD_Reference_ID=279"+
//					" ORDER BY rl.name";	//17 June 09
		String sql = " Select t.T_purauctionProd_ID, p.Value||'-'||p.name from T_purauctionProd t"
				+ " join M_Product p on (p.M_Product_id=t.M_Product_id)" + " WHERE t.isActive='Y' AND p.isActive='Y'";
//		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		// System.out.println("createmainpanel()");
		form.getChildren().clear();

		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		confirmPanel.setEnabled("Ok", true);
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
		grpSelectProd.appendChild(deliveryDetailsPanel);
		deliveryDetailsPanel.setStyle("height:35%; width:99%; overflow:auto");
		grpSelectProd.appendChild(productListPanel);
		grpSelectProd.setStyle(AppDB_URL);
		grpSelectProd.setHeight("97%");
		productLayout.setStyle("overflow:auto;");
		productListPanel.appendChild(productLayout);
		productListPanel.setStyle("height:30%; width:99%; overflow:auto");
		productColRow = productRows.newRow();

		productColRow.setStyle(
				"background-color: #555 ;color:white; font-weight:bold;height:20px;border-bottom:none");
		Label t = new Label("SL");
		t.setStyle("font-weight:bold;color:white");
		productColRow.appendCellChild(t, 1);

		t = new Label("Supplier Code");
		t.setStyle("font-weight:bold;color:white");
		productColRow.appendCellChild(t, 2);

		t = new Label("Supplier Name");
		t.setStyle("font-weight:bold;color:white");
		productColRow.appendCellChild(t, 3);

		t = new Label("Mobile No");
		t.setStyle("font-weight:bold;color:white");
		productColRow.appendCellChild(t, 3);

		t = new Label("Email ID");
		t.setStyle("font-weight:bold;color:white");
		productColRow.appendCellChild(t, 3);

		int mobile_count = 0;
		Object product_typeName = null;
		ListItem listitem = productCategoryField.getSelectedItem();
		KeyNamePair product_typeKeyNamePair = null;
		String product_type = "";
		String product_type_1 = "";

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
			product_type_1 = product_typeName + "";
		}

		bidBPList = getPurchaseAuctionBP_List(product_type);

		for (int i = 0; i < bidBPList.size(); i++) {
			Vector line = (Vector) bidBPList.get(i);
			addDisplay((i + 1), line);
		}

	} // addBOMLines

	// Added By Khalid for delivery details main panel
	private void updateDeliveryDetailsDisplay() {
		if (deliveryDetailsPanel != null) {
			deliveryDetailsPanel.getChildren().clear();
		}

		if (deliveryLayout != null) {
			deliveryLayout.getChildren().clear();
		}

		//deliveryLayout.setStyle("overflow:auto; height:98%");
		deliveryDetailsPanel.appendChild(deliveryLayout);

		// Create header row
		Rows productRows = deliveryLayout.newRows();
		Row headerRow = productRows.newRow();
		headerRow.setStyle(
				"background-color: #555 ;color:white; font-weight:bold;height:20px;border-bottom:none");

		Label orgHeader = new Label("Organization");
		orgHeader.setStyle("font-weight:bold;color:white");
		headerRow.appendCellChild(orgHeader,3);

		Label qtyHeader = new Label("Required Qty");
		qtyHeader.setStyle("font-weight:bold;color:white");
		headerRow.appendCellChild(qtyHeader,2);

		Label deliveryDateHeader = new Label("Last Delivery Date");
		deliveryDateHeader.setStyle("font-weight:bold;color:white");
		headerRow.appendCellChild(deliveryDateHeader,2);

		Label remarksHeader = new Label("Remarks");
		remarksHeader.setStyle("font-weight:bold;color:white");
		headerRow.appendCellChild(remarksHeader,4);
		
		Label rm = new Label("Remove Line");
		rm.setStyle("font-weight:bold;color:white");
		headerRow.appendCellChild(rm,2);

		// Add data rows
		for (int i = 0; i < deliveryDetailsList.size(); i++) {
			Vector detail = deliveryDetailsList.get(i);
			Row dataRow = productRows.newRow();
			if(i%3==0)
				dataRow.setStyle( "background-color: #f5f0e6 ;color:#e6e8fa; border:1%");
			else if(i%3==1)
				dataRow.setStyle("background-color: #f8f4ff ;color:#fafafa; border:1%" );
			else 
				dataRow.setStyle("background-color: #f1f8e9 ;color:#fafafa; border:1%" );

			// Organization
			dataRow.appendCellChild(new Label(detail.get(ORG_NAME).toString()),3);

			// Required Qty
			dataRow.appendCellChild(new Label(detail.get(REQUIRED_QTY).toString()),2);

			// Last Delivery Date
			dataRow.appendCellChild(new Label(detail.get(LAST_DELIVERY_DATE).toString()),2);

			// Remarks (editable)
			Textbox remarksBox = new Textbox();
			remarksBox.setWidth("300px");
			remarksBox.setValue(detail.get(REMARKS).toString());

			final int rowIndex = i; // needed for inner class
			remarksBox.addEventListener(Events.ON_CHANGE, e -> {
				detail.set(REMARKS, remarksBox.getValue());
				deliveryDetailsList.set(rowIndex, detail);
			});
			dataRow.appendCellChild(remarksBox,4);

			// Add remove button
			Button removeBtn = new Button("Remove Line");
			removeBtn.setStyle("background: linear-gradient(to right, #e74c3c, #c0392b);\n"
					+ "            color: white;\n"
					+ "            border: none;\n"
					+ "            padding: 5px 25px;\n"
					+ "            font-size: 18px;\n"
					+ "            border-radius: 50px;\n"
					+ "            cursor: pointer;\n"
					+ "            transition: all 0.3s ease;\n"
					+ "            box-shadow: 0 4px 15px rgba(231, 76, 60, 0.3);\n"
					+ "            font-weight: 200;");
			//removeBtn.setWidth("120px");
			removeBtn.addEventListener(Events.ON_CLICK, e -> {
				deliveryDetailsList.remove(rowIndex);
				updateDeliveryDetailsDisplay();
			});
			dataRow.appendCellChild(removeBtn,2);
		}
	}
	// End --khalid

	public ArrayList getPurchaseAuctionBP_List(String product_type) {
		ArrayList bp_data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		sql = new StringBuffer("");

		sql.append("SELECT bp.c_bpartner_id,bp.value,bp.name,email "
				+ "	,(Select phone from c_bpartner_location bploc where bp.c_bpartner_id=bploc.c_bpartner_id and bploc.isactive='Y' and coalesce(phone,'') != '' FETCH FIRST ROW ONLY) as phone"
				+ " " + " FROM 	T_purauctionBP pro " + "	JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)"
				+ " WHERE "
				// + "m_producttype='"+product_type+"' and"
				+ " pro.T_purauctionProd_ID=" + productCategory_ID + "	AND pro.isActive='Y'" + "");

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();

				line.add(rs.getInt(1)); // c_bpartner_id
				line.add(rs.getString(2)); // bp code
				line.add(rs.getString(3)); // bp name
				line.add(rs.getString(4)); // bp email
				line.add(rs.getString(5)); // bp phone

				bp_data.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return bp_data;
	}

	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */

	private void addDisplay(int sl, Vector line) {
		int c_bpartner_id = (Integer) line.get(0);
		String bp_code = (String) line.get(1);
		String bp_name = (String) line.get(2);
		String bp_email = (String) line.get(3);
		String bp_phone = (String) line.get(4);

		productRow = productRows.newRow();

		if (sl % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		Label lineLabel = new Label("" + sl);
		productRow.appendCellChild(lineLabel, 1);
		productRow.appendCellChild(new Label(bp_code), 2);
		productRow.appendCellChild(new Label(bp_name), 3);
		productRow.appendCellChild(new Label(bp_phone), 3);
		productRow.appendCellChild(new Label(bp_email), 3);

		Label label = new Label("Text");
		sms_textBox = new Textbox();
		sms_textBox.setWidth("250px");
		sms_textBox.setHeight("100px");
		// productRow.appendCellChild(label.rightAlign(),1);
		sms_textBox = new Textbox();
		// productRow.appendCellChild(sms_textBox,1);

	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	int auction_M_Product_ID = 0;
	String conditions = "";

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == productCategoryField) {
			
			conditions = "";
			
			ListItem listitemProductCategory = productCategoryField.getSelectedItem();
			Object productCategoryFieldvalue = null;
			KeyNamePair productCategoryFieldKeyNamePair = null;
			Object productCategoryFieldName = null;
			if (listitemProductCategory != null) {
				auction_M_Product_ID = 0;
				productCategoryFieldKeyNamePair = (KeyNamePair) listitemProductCategory.getValue();
				productCategoryFieldvalue = productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName = productCategoryFieldKeyNamePair.getName();
				productCategory_ID = Integer.valueOf(productCategoryFieldvalue + "").intValue();
				productType = (String) productCategoryFieldName;

				String sql = "SELECT ParameterValue " + "FROM T_purauctionProd " + "WHERE T_purauctionProd_ID=?";
				descriptionText = DB.getSQLValueString(null, sql, productCategory_ID);
				desc_textBox.setValue(descriptionText);
				sql = "SELECT M_Product_ID " + "FROM T_purauctionProd " + "WHERE T_purauctionProd_ID=?";
				auction_M_Product_ID = DB.getSQLValue(null, sql, productCategory_ID);
				
				//
				sql = "SELECT shipcondition FROM T_purauctionProd WHERE T_purauctionProd_ID=?";
				conditions = DB.getSQLValueString(null, sql, productCategory_ID);
				//

				// if(productType.contains(" [")) {
				// String[] tt=productType.split("\\[");
				// productType=tt[0].split("\\ ")[0];
				// }

				if (auction_M_Product_ID != 11)// corn
				{
					number_box.setVisible(true);
					number_box1.setVisible(true);
				} else {
					number_box.setVisible(false);
					number_box1.setVisible(false);

				}
				// clear delivery details when product category get changed
				deliveryLayout.getChildren().clear();
				deliveryDetailsList.clear();
			}
		} 
		else if (source == orgField) {
			
		}
		else if (source == addbtn) {
			onAddButtonClick(e);
		}
		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			try {
				// 26 Sep 11
				String desc_text = new String(desc_textBox.getValue());
				String sms_text = "";
				sms_text = new String(sms_textBox.getValue());
				BigDecimal bid_qty = number_box.getValue();
//				if(bid_qty.signum()!=1) {
//					FDialog.error(m_WindowNo, form, "Error", "Enter BID Qty");
//					isEntered=false;// 29 July 09
//					return ;
//				}
				bid_offer_rate = Env.ZERO;
				bid_offer_rate = number_box1.getValue();
				Timestamp DateTrx1 = (Timestamp) dateField1.getValue();

				String closing_date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(DateTrx1); // 2011-10-06
																									// 09:51:12.0 as
																									// 06102011 09:51
				Timestamp sendingdate = new Timestamp(System.currentTimeMillis());

				// System.out.println("sendingdate::"+sendingdate);
				long sendingsec = sendingdate.getTime();
				long closingsec = DateTrx1.getTime();
				long diffsecondinMinutes = (closingsec - sendingsec) / (1000 * 60);
				BigDecimal minutes = new BigDecimal(diffsecondinMinutes);
				BigDecimal number30 = new BigDecimal(30);

				// added by khalid --to check description is not null
				String desc = desc_textBox.getValue().toString();
				// End Khalid
				String Requisition_No = Requisition_No_textBox.getValue().toString();
				if(Requisition_No.length()<1) {
					FDialog.error(m_WindowNo, form, "Error",
							"Requisition No is not entered.");
					isEntered = false;// 29 July 09
					return;
				}
				String[] parts = Requisition_No.split(",");
		        for (String part : parts) {
		            // Step 2: Remove non-digits
		            String numbersOnly = part.replaceAll("\\D", ""); 
		            if (!numbersOnly.isEmpty()) {
		            	int ii = DB.getSQLValue(null,
		        				"SELECT M_requisition_ID FROM M_requisition Where Docstatus='CO' AND documentNO=? AND IsActive=?"
		        				+ " ", numbersOnly, true);
		            	if(ii<11) {
		            		FDialog.error(m_WindowNo, form, "Error",
									"No completed requisition document found. Requisition No = "+numbersOnly);
							isEntered = false;// 29 July 09
							return;
		            	}
		            }
		        }

				if (minutes.compareTo(number30) <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"The closing time of the bid should be at least 30 minutes later than the starting time of the bid.");
					isEntered = false;// 29 July 09
					return;
				}

				sms_text = "XXXXXX" + " " + bid_qty + " " + " " + bid_offer_rate + " " + " " + closing_date + " "
						+ sms_text;
				int maxLength = 300;
				if (sms_text != null && sms_text.length() > maxLength) {
					FDialog.error(m_WindowNo, form, "Error", "SMS length is greater than 300");
					isEntered = false;// 29 July 09
					return;
				}
				// Start SL10001
				if (sms_text.contains("'")) {
					FDialog.error(m_WindowNo, form, "Apostrophe Error",
							" Please remove Apostrophe symbol (') from your Sms ");
					isEntered = false;
					return;
				}
				// End SL10001
				if (productCategory_ID <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Product Type");
					isEntered = false;// 29 July 09
					return;
				}
				if (AD_Org_ID <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Purchase Location.");
					isEntered = false;// 29 July 09
					return;
				}
				if (dl_AD_Org_ID <= 0)// less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Purchase Location.");
					isEntered = false;// 29 July 09
					return;
				}
				// Added by Khalid
				if (desc == null || desc.isEmpty()) // description is null
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter auction description.");
					isEntered = false;
					return;
				}
				if(deliveryDetailsList.size()==0)
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Delivary Details.");
					isEntered = false;
					return;
				}
				// End Khalid
				try {
					FDialog.ask(m_WindowNo, form, "", "Do You Want To Save ?", new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									// 12 July 09
									if (!isSave) {
										cmd_save();
									} else {
										info = "Record Already Saved.";
										FDialog.info(m_WindowNo, form, info);
									}
									isEntered = false;// 29 July 09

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
			} catch (Exception e1) {
				e1.printStackTrace();
			}

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			createMainPanel();
			enableOK();
		}
	} // actionPerformed

	private void onAddButtonClick(Event event) {
		// 1. Get organization details
		Object orgValue = orgField.getValue();
		if (orgValue == null) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "Org Field can not be blank.");
			return;
		}

		int orgId = Integer.parseInt(orgValue.toString());
		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, get_TrxName1());
		String orgName = org.getName();

		// 2. Check quantity
		BigDecimal reqQty = number_box.getValue();
		if (reqQty == null || reqQty.compareTo(Env.ZERO) == 0) {

			FDialog.error(m_WindowNo, form, "FillMandatory", "Required Qty Field can not be blank.");
			return;
		}

		// 3. Check last delivery date > auction closing time
		Timestamp auctionClosingDate = (Timestamp) dateField1.getValue();
		Timestamp lastDelDate = (Timestamp) lastDeliveryDateField.getValue();

		LocalDate closingDate = auctionClosingDate.toLocalDateTime().toLocalDate();
		LocalDate deliveryDate = lastDelDate.toLocalDateTime().toLocalDate();

		if (!deliveryDate.isAfter(closingDate)) { // If NOT after
			FDialog.error(m_WindowNo, form, "FillMandatory", "Last Delivery Date must be after Auction Closing Date.");
			return;
		}

		// 4. Create new delivery detail record
		Vector newDetail = new Vector();
		newDetail.add(ORG_ID, orgId);
		newDetail.add(ORG_NAME, orgName);
		newDetail.add(REQUIRED_QTY, reqQty);
		String remark = remarksField.getValue().toString();
		newDetail.add(REMARKS, remark); // Initialize remarks as empty
		newDetail.add(LAST_DELIVERY_DATE, deliveryDate);
		// Add to list and refresh display
		deliveryDetailsList.add(newDetail);
		updateDeliveryDetailsDisplay();

		// reset org, req qty, lastDeliveryDate, remarks field
		orgField.setValue(null);
		number_box.setValue(Env.ZERO);
		//lastDeliveryDateField.setValue(new Timestamp(System.currentTimeMillis()));
		remarksField.setValue("");
		
		//Reset description
		desc_textBox.setValue(descriptionText);
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		boolean OK = true;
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

				Textbox movQty = (Textbox) m_MovQtyList.get(i);
				movQty.setEnabled(selected);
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
		// save_Move();
		save_message();
		// return isSave;
	} // cmd_save

	private void save_message() throws Exception {
		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());

		//
		int mobile_count = 0;
		Object product_typeName = null;
		ListItem listitem = productCategoryField.getSelectedItem();
		KeyNamePair product_typeKeyNamePair = null;
		HashMap mobileList = getBP_Mobile_List();
		// Description
		String sms_text = "";
		sms_text = new String(sms_textBox.getValue());
		String desc_text = "";
		desc_text = new String(desc_textBox.getValue());
		BigDecimal bid_qty = number_box.getValue();
		BigDecimal bid_offer_rate = number_box1.getValue();
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		Timestamp DateTrx1 = (Timestamp) dateField1.getValue();
		String closing_date = new SimpleDateFormat("dd-MMM-yyyy hh:mm a").format(DateTrx1); // === Added by rifat to
																							// change date & time format
																							// on 03-09-2015
//		System.out.println("closing_date::" + closing_date);

		java.sql.Connection myRemote = null;
		boolean isCommit = true;
		// ===Added by rifat
		Connection app_conn = null;
		Statement pstmt = null;
		// ==End
		MProduct aucProd = new MProduct(Env.getCtx(), auction_M_Product_ID, null);
		String error = "";

		try {
			myRemote = java.sql.DriverManager.getConnection(URL, "adempiere", "adempiere");
			app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
		} catch (Exception e) {
			error = error + "" + e.getMessage();
			System.out.println("Connection Exception : " + e.getStackTrace());
			if (myRemote != null)
				myRemote.close();
			if (app_conn != null)
				app_conn.close();
			try {
				myRemote = java.sql.DriverManager.getConnection(URL, "adempiere", "adempiere");
				app_conn = java.sql.DriverManager.getConnection(AppDB_URL, AppDB_user, AppDB_password);
			} catch (Exception e1) {
				isCommit = false;
				error = error + "" + e1.getMessage();
			}
		}
		if (app_conn == null) {
			isCommit = false;
			info = info + "\n 172.16.253.10:5432/golocdb Not Connected with the Ad Schedule database" + error;
		}
		if (myRemote == null) {
			isCommit = false;
			info = info + "\n 172.16.253.1:5432/sms Not Connected with the Ad Schedule database" + error;
		}
		
		conditions  = convertToHtmlList(conditions);
		
		try {
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName1(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName1()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName1(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}
			if (!isCommit) {
				FDialog.error(m_WindowNo, form, "Error", " " + info + error);
			}
			if (trx.isActive() && isCommit) {
				set_TrxName1(trx.getTrxName());
				String query = "";
				// FDialog.error(m_WindowNo, form, "FillMandatory", "mobileList ssss:
				// "+mobileList.size());
				// FDialog.error(m_WindowNo, form, "FillMandatory", "mobileList: "+mobileList);
				if (mobileList != null && mobileList.size() > 0 && isCommit) {
					Boolean emailFound = true;
					// Bid
					String Requisition_No = Requisition_No_textBox.getValue().toString();
					
					X_M_BID bid = new X_M_BID(Env.getCtx(), 0, get_TrxName1());
					bid.setName("" + now);
					bid.setAD_Org_ID(AD_Org_ID);
					bid.setDescription(desc_text);
					bid.setM_Product_Type("" + aucProd.getValue());
					bid.setDecisionDate(DateTrx1);
					bid.setQty(bid_qty);
					bid.setPriceoffer(bid_offer_rate);
					bid.setfarm_org_ID(farm_AD_Org_ID);
					bid.setdelivery_org_ID(dl_AD_Org_ID);
					bid.setReq_DocumentNo(Requisition_No);
					//
					if(linkField.getValue() != null && !linkField.getValue().equals("null") && linkField.getValue().length() > 0 ) {
						bid.set_ValueOfColumn("Link", linkField.getValue());
					}
					
					//
					if (!bid.save()) {
						isCommit = false;
						System.out.println("bid Not Saved.");
						info = info + "\n Nbid Not Saved.";
					} else {
						bid.setName(bid.getValue() + "(" + bid.getName() + ")");
						// if(productType.contains("MZ"))
						if (auction_M_Product_ID != 11)// corn
						{
							// bid.setMZBid_ID(bid.getValue().substring(4,7) + "MZ");
						}
						if (!bid.save()) {
							isCommit = false;
							info = info + "\n Nbid Not Saved.";
						}
						bid.getValue();

						
						MOrg sc = new MOrg(Env.getCtx(), AD_Org_ID, get_TrxName1());

						// === Added by rifat to insert into server-10 database for bidding App =====
						if (isCommit != false) {
							try {

								pstmt = app_conn.createStatement();
								if (isCommit != false) {
									app_conn.setAutoCommit(false);

									String SQL = " INSERT INTO M_BID ( AD_Client_ID,M_BID_ID, AD_Org_ID,name,description"
											+ " ,M_Product_Type,DecisionDate,Qty,Priceoffer" // ,BID_Partner_Location,MZBid_ID
											+ ",createdby,created,updatedby,updated,value,Processed,farm_org_ID,delivery_org_ID) "
											+ " VALUES (" + bid.getAD_Client_ID() + ", " + bid.getM_BID_ID() + ", "
											+ bid.getAD_Org_ID() + ", '" + bid.getName() + "'" + ", '"
											+ bid.getDescription() + "'" +
											// ", '" + bid.getM_Product_Type()+"'"+
											",'" + "" + aucProd.getName() + "'" + ", '" + bid.getDecisionDate() + "'"
											+ ", " + bid.getQty() + ", '" + bid.getPriceoffer() + "'" +
											// ", '" +bid.getBID_Partner_Location()+"'"+
											// ", '" +bid.getMZBid_ID()+"'"+
											"," + bid.getCreatedBy() + ",'" + bid.getCreated() + "'" + ","
											+ bid.getUpdatedBy() + ",'" + bid.getUpdated() + "','" + bid.getValue()
											+ "','N'" + "," + bid.getfarm_org_ID() + "," + bid.getdelivery_org_ID()
											+ ")";

									// pstmt=app_conn.prepareStatement(SQL);
//									System.out.println("SQL::" + SQL);
									int isSave = pstmt.executeUpdate(SQL);
									if (isSave < 1) {
										isCommit = false;
										info = info + "\n Not inserted in Server-10 database.";
									}
								}

							} catch (SQLException e) {
								isCommit = false;
								info = info + "\n  Not Saved." + e.getMessage();
								System.out.println("exp::" + e.getMessage());
							}
						}
						// === End by rifat
					}
					
					// Added By Khalid to save m_bid_delivery

					//Added by Khalid 17 Aug, 2025
					StringBuilder deliveryRow = new StringBuilder();
					for (int j = 0; j < deliveryDetailsList.size() && isCommit; j++) {
						Vector deliveryLine = deliveryDetailsList.get(j);
						SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
				        Date date = sdf.parse(""+deliveryLine.get(LAST_DELIVERY_DATE)); // parse string to java.util.Date
				        Timestamp timestamp = new Timestamp(date.getTime()); // convert to Timestamp
				        
						X_M_Bid_Delivery delivery = new X_M_Bid_Delivery(Env.getCtx(), 0, get_TrxName1());

						delivery.setAD_Org_ID((Integer) deliveryLine.get(ORG_ID));
						delivery.setM_BID_ID(bid.getM_BID_ID());
						BigDecimal requiredQty = (BigDecimal) deliveryLine.get(REQUIRED_QTY);
						delivery.setQtyRequired(requiredQty);
						delivery.setremarks((String) deliveryLine.get(REMARKS));
						delivery.setLastDeliveryDate(timestamp);
						
						// Save the record
						if (!delivery.save()) {
							isCommit = false;
							info = info + "\n Failed to save delivery record for org: "
									+ deliveryLine.get(ORG_NAME);
						}

						// Add row to delivery table
						MOrg org = MOrg.get(Env.getCtx(), delivery.getAD_Org_ID());
						 
						
						if (isCommit) {
							try {

								pstmt = app_conn.createStatement();
								if (isCommit != false) {
									app_conn.setAutoCommit(false);
//									System.out.println("Bid ID in delivery: " + delivery.getM_BID_ID());
//									System.out.println("Bid ID in bid: " + bid.getM_BID_ID());
//									System.out.println("Bid Delivery ID: " + delivery.getM_Bid_Delivery_ID());
									String SQL = " INSERT INTO m_bid_delivery ("
											+ "ad_client_id, ad_org_id,m_bid_delivery_id, remarks, qtyrequired, lastdeliverydate ,m_bid_id,createdby,created,updatedby,updated) VALUES (" +
											delivery.getAD_Client_ID() + ", " + delivery.getAD_Org_ID() + ", " +
											delivery.getM_Bid_Delivery_ID() + ", '" + (delivery.getremarks() != null ? delivery.getremarks() : "") + "', "+
											delivery.getQtyRequired() +", '" +delivery.getLastDeliveryDate() + "', " +
											delivery.getM_BID_ID() + ", "+  delivery.getCreatedBy() +", '"  +
											delivery.getCreated() +"', "  + delivery.getUpdatedBy() +", '"  +
											delivery.getUpdated() +"') ";

//									System.out.println("golocdb insert m_bid_delivery: " + SQL);
									int isSave = pstmt.executeUpdate(SQL);
									if (isSave < 1) {
										isCommit = false;
										info = info + "\n Not inserted in Server-10 database.";
										break;
									}
								}

							} catch (SQLException e) {
								isCommit = false;
								info = info + "\n  Not Saved." + e.getMessage();
								System.out.println("exp::" + e.getMessage());
							}
							
						}
					}
					// End --khalid
					
					mobile_count = mobileList.size();
					// FDialog.info(m_WindowNo, form, info + "<bid ID"+bid.get_ID()+"
					// mobile_count"+mobile_count);

					Set set = mobileList.entrySet();
					// Get an iterator
					Iterator i = set.iterator();
					String customerMobNO = null;
					int count = 0;
					if(m_product==null) {
						m_product = new MProduct(Env.getCtx(), auction_M_Product_ID, get_TrxName1());
						}
					while (isCommit != false && i.hasNext()) {

						int len = 6;
						String numbers = "123456789"; // Removed 0 by Khalid so that it always skips 0
						StringBuilder otp = new StringBuilder();

						SecureRandom secureRandom = new SecureRandom();

						for (int a = 0; a < len; a++) {
							int index = secureRandom.nextInt(numbers.length());
							otp.append(numbers.charAt(index));
						}
						if (otp.length() != len) {
							otp = new StringBuilder();
							for (int a = 0; a < len; a++) {
								int index = secureRandom.nextInt(numbers.length());
								otp.append(numbers.charAt(index));
							}
						}
						// ==End

						Map.Entry me = (Map.Entry) i.next();
//						System.out.print(me.getKey() + ": ");
//						System.out.println(me.getValue());
						String bp_id_str = (String) me.getKey();
						int bp_id = Integer.parseInt(bp_id_str);
						String mobile_number = (String) me.getValue();
						// FDialog.error(m_WindowNo, form, "FillMandatory", "mobile_number found:
						// "+mobile_number);
						String type = "EAuction";
						java.sql.Connection conn = null;
						java.sql.Statement st = null;
						int ID = -1;
						if (isCommit) {
							X_M_BIDLine bidLine = new X_M_BIDLine(Env.getCtx(), 0, get_TrxName1());
							bidLine.setAD_Org_ID(AD_Org_ID);
							bidLine.setM_BID_ID(bid.get_ID());
							bidLine.setC_BPartner_ID(bp_id);
							bidLine.setRate(Env.ZERO);
							bidLine.setoutbox_id(ID);
							bidLine.setSendDate(DateTrx);
							bidLine.setOTP("" + otp);
							bidLine.setUOMSymbol(m_product.getUOMSymbol());
							bidLine.setDescription("" + desc_text);
							if (!bidLine.save()) {
								isCommit = false;
								info = info + "\n bidLine not save";
								customerMobNO = customerMobNO + " , " + mobile_number;
								String sql = "Delete from outbox where id= " + ID;
								st.executeUpdate(sql);
							}

							// === Added by rifat to insert into server-10 database for bidding App =====
							if (isCommit != false) {
								String smsURL = "http://" + web_Link_IP + "/auction/index.html?bid_id="
										+ bidLine.getM_BID_ID() + "&bidline_ID=" + bidLine.getM_BIDLine_ID();
//					            String webURL = "<a href=\""+"http://"+web_Link_IP+"/auction/index.php?bid_id=" + bidLine.getM_BID_ID() + "&bidline_ID="+bidLine.getM_BIDLine_ID()+"\">"
//								+ "http://"+web_Link_IP+"" + "</a>";
								String webURL = "<a href=\"http://" + web_Link_IP + "/auction/index.html?bid_id="
										+ bidLine.getM_BID_ID() + "&bidline_ID=" + bidLine.getM_BIDLine_ID()
										+ "\" class='link'>Click Here</a>";

								try {
									if (app_conn == null) {
										isCommit = false;
										info = info + "\n Not Connected with the Ad Schedule database";
									}

									if (isCommit != false) {
										// app_conn.setAutoCommit(false);

										String SQL = " INSERT INTO M_BIDLine ( AD_Client_ID,M_BIDLine_ID, AD_Org_ID,M_BID_ID"
												+ " ,C_BPartner_ID,Rate,outbox_id,SendDate,Description"
												+ ",createdby,created,updatedby,updated,OTP, uomsymbol) VALUES (" + " "
												+ bidLine.getAD_Client_ID() + ", " + bidLine.getM_BIDLine_ID() + ", "
												+ bidLine.getAD_Org_ID() + ", " + bidLine.getM_BID_ID() + ", "
												+ bidLine.getC_BPartner_ID() + "" + ", " + bidLine.getRate() + "" + ", "
												+ bidLine.getoutbox_id() + "" + ", '" + bidLine.getSendDate() + "'"
												+ ", '" + bid.getDescription() + "'" + "," + bidLine.getCreatedBy()
												+ ",'" + bidLine.getCreated() + "'" + "," + bidLine.getUpdatedBy()
												+ ",'" + bidLine.getUpdated() + "'" + "," + otp + ", '"+bidLine.getUOMSymbol()+ "')";

										// pstmt=app_conn.prepareStatement(SQL);

										int isSave = pstmt.executeUpdate(SQL);
										if (isSave < 1) {
											isCommit = false;
											info = info + "\n Not inserted in Server-10 database.";
										}
									}
								} catch (SQLException e) {
									isCommit = false;
									System.out.println("exp::" + e.getMessage());
								}

								// =====Send SMS===
								try {
									MBPartner bp = new MBPartner(Env.getCtx(), bidLine.getC_BPartner_ID(),
											get_TrxName1());
									try {
										String emailadd = (String) bp.get_Value("Email");
										if (emailadd.length() > 1) {
											emailFound = true;
											sms_text = "You are invited to participate in Purchase Tender "
													+ bid.getValue() + ".\n Please click the below link : \n" + smsURL
													+ "\n" + " Your OTP : " + otp + "\n"
													+ " \nPlease check your email at " + (String) bp.get_Value("Email")
													+ " for detailed T&C.\nKazi Farms.";
										} else {
											emailFound = false;
											sms_text = "You are invited to participate in Purchase Tender "
													+ bid.getValue() + ".\n Please click the below link : \n" + smsURL
													+ "\n" + " Your OTP : " + otp + "\n" + " \nKazi Farms.";
										}
									} catch (Exception e) {
										// TODO: handle exception
										emailFound = false;
										sms_text = "You are invited to participate in Purchase Tender "
												+ bid.getValue() + ".\n Please click the below link : \n" + smsURL
												+ "\n" + " Your OTP : " + otp + "\n" + " \nKazi Farms.";
									}

									String sql = "SELECT nextval('outbox_id_seq')";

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
											+ "VALUES (" + ID + ",'" + mobile_number + "','" + sms_text + "',TO_DATE('"
											+ DateTrx + "','YYYY-MM-DD'),'" + type + "','1')";
									if (st != null)
										no = st.executeUpdate(sql);
									// Start SL10001
									if (no < 1) {
										isCommit = false;
										info = info + "\n Not save outbox. mobile_number: " + mobile_number;
										// FDialog.error(m_WindowNo, form, "FillMandatory", "ot save outbox.
										// mobile_number: "+info);
									} else {
										customerMobNO = customerMobNO + " , " + mobile_number;
										// FDialog.error(m_WindowNo, form, "FillMandatory", "INSERT INTO outbox :
										// "+mobile_number);
									} // end SL1001
								} // try
								catch (Exception ex) {
									log.warning(ex.getMessage());
									System.out.println("insert outbox exception :" + ex.getMessage());
								}
								// ===End SMS

								// ====Send Email====
//								String msg = "You are invited to participate in purchase auction "+bid.getValue()+". Please click the below link : </br>"+webURL
//										+"</br>"+" Your OTP : "+otp+"</br>"
//										+"Kazi Farms.";
//								String terms = "<p><strong>Terms & Conditions for the Auction:</strong></p><ul style='padding-left: 20px; color: #555;'><li>Bids submitted are final and cannot be modified once confirmed.</li><li>Only authorized representatives may participate in the auction.</li><li>The auction may be closed or extended at the discretion of Kazi Farms Group.</li><li>All official communication regarding auction results and updates will be sent via email and SMS.</li><li>Kazi Farms reserves the right to cancel or reject any bid without prior notice.</li></ul>";


								// Added By Khalid
								LocalDate currentDate = LocalDate.now();
								String currentDateStr = currentDate.toString();

								MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, get_TrxName1());
								String productName;
								if (m_product != null) {
									productName = m_product.getName();
								} else {
									m_product = new MProduct(Env.getCtx(), auction_M_Product_ID, get_TrxName1());
									productName = m_product.getName();
								}
								String desc = desc_textBox.getValue().toString();
								
								//Added By Khalid
								// To build the complete outer table

								// Build delivery details table HTML
								StringBuilder deliveryTable = new StringBuilder();
								deliveryTable.append("<table class='no-border-table'>")
							    .append("<tr><th>Quantity</th><th>Destination</th><th>Last Delivery Date</th></tr>");
								
								for (int j = 0; j < deliveryDetailsList.size() && isCommit; j++) {
									Vector deliveryLine = deliveryDetailsList.get(j);
									MOrg org1 = new MOrg(Env.getCtx(), (Integer) deliveryLine.get(ORG_ID), get_TrxName1());
									BigDecimal requiredQty = (BigDecimal) deliveryLine.get(REQUIRED_QTY);
									SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
							        Date date = sdf.parse(""+deliveryLine.get(LAST_DELIVERY_DATE)); // parse string to java.util.Date
									Timestamp lastDeliDateOnly = new Timestamp(date.getTime());
									String lastDeliDateOnlyStr = new SimpleDateFormat("dd/MM/yyyy").format(lastDeliDateOnly);
									deliveryTable.append("<tr>")
									.append("<td>").append(requiredQty).append(" ").append(m_product.getUOMSymbol()).append("</td>")
							        .append("<td>").append(org1.getName()).append("</td>")
							        .append("<td>").append(lastDeliDateOnlyStr).append("</td>")
							        .append("</tr>");
								}
								deliveryTable.append("</table>");
								
								String tableHtml = "<table border='1'>"
								    + "<tr><td>eTender No.</td><td>" + bid.getValue() + "</td></tr>"
								    + "<tr><td>Closing Date & Time</td><td>" + closing_date + "</td></tr>"
								    + "<tr><td>Particulars of Purchase</td><td>" + productName + "</td></tr>"
								    + "<tr><td>Quality Parameters</td><td>" + desc + "</td></tr>"
								    + "<tr><td>Quantity & Supply</td><td>" + deliveryTable.toString() + "</td></tr>";
								
								if(linkField.getValue() != null && !linkField.getValue().equals("null") && linkField.getValue().length() > 0 ) {
									
									String AttachmentURL = "<a href=\""+linkField.getValue() + "\" class='link'>Click Here</a>";									
									tableHtml = tableHtml+ "<tr><td>Attached Document</td><td>" + AttachmentURL + "</td></tr>";
								}
								    
								tableHtml = tableHtml + "</table>";
								//End
								
								
								
								String msg = "<!DOCTYPE html><html><head><style>"
										+ "body {font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; line-height: 1.6; color: #333333; max-width: 600px; padding: 20px; text-align: left;}"
										+ ".header {text-align: center; color: #2c5e1a; font-size: 24px; font-weight: bold; margin-bottom: 20px; border-bottom: 2px solid #e0e0e0; padding-bottom: 10px;}"
										+ ".content {background-color: #f9f9f9; padding: 20px; border-radius: 5px; margin-bottom: 20px;}"
										+ ".otp {font-size: 18px; font-weight: bold; color: #d35400; margin: 15px 0; padding: 10px; background-color: #fef5e7; border-left: 4px solid #e67e22;line-height: 1.3;}"
										+ ".link {display: inline-block; padding: 10px 15px; background-color: #3498db; color: white; text-decoration: none; border-radius: 4px; font-weight: bold;}" // removed link margin to reduce line space
										+ ".footer {font-size: 14px; color: #7f8c8d; text-align: center; margin-top: 20px; border-top: 1px solid #e0e0e0; padding-top: 10px;}"
										+ ".highlight {font-weight: bold; color: #2c5e1a;}"
										+ "table {width: 100%; border-collapse: collapse; margin: 15px 0;}"
										+ "table, th, td {border: 1px solid #ddd;}"
										+ "th, td {padding: 8px; text-align: left;}" + "th {background-color: #f2f2f2;}"
										+ ".conditions {margin-top: 20px; padding-left: 20px; color: #555;}"
										+ ".no-border-table, .no-border-table td, .no-border-table th {border: none; padding: 4px;}"
										+ "</style></head><body>" + "<div class=\"header\">eTender Invitation</div>"
										+ "<div class=\"content\" style=\"overflow: auto;\">" + "<p>Date: "
										+ currentDateStr + "</p>" + "<p>Dear Valued Partner,</p>"
										+ "<p>Kazi Farms Limited is inviting best price offer from your organization for the procurement of the following:</p>"
						//to send table details
										+tableHtml
										+ "<div class=\"conditions\">" + "<p><strong>CONDITIONS:</strong></p>" 
										//+ "<ul>"
										+ conditions
										/*
										+ "<li>This is an online tender where on e-Tender will be accepted in our e-Tender portal only. No offline hard copies will be accepted.</li>"
										+ "<li>Products having limited shelf life, must have more than 6(Six) months shelf life on the date delivery.</li>"
										+ "<li>Price offer should include delivering the product to the destination mentioned above.</li>"
										+ "<li>Payment will be made within 30 days of delivery of full quantity and subject to receiving all necessary documents related to the purchase.</li>"
										+ "<li>All payments will be made through Crossed Cheque / BEFTN / RTGS, as applicable.</li>"
										+ "<li>Necessary TDS & VDS, as applicable, will be deducted from the supply price.</li>"
										+ "<li>Kazi Farms Limited has every right to cancel / revise the tender without assigning any reason whatsoever.</li>"
										*/
										//+ "</ul>" 
										+ "</div>" + "<p></p>"
										+ "<p style=\"color: #3498db;\">Please click the button below to access the eTender:</p>"
										+ webURL + "<p>Your one-time verification code:</p>" + "<div class='otp'>" + otp
										+ "</div>" + "<p>Your OTP expires on " + closing_date
										+ ". Please do not share it with anyone.</p>" + "</div>"
										+ "<div class=\"footer\">" + "<p>Kazi Farms Limited</p>"
										+ "<p>This is an automated message - please do not reply directly to this email</p>"
										+ "</div>" + "</body></html>";

								// End

								if (emailFound) {
									MBPartner bp = new MBPartner(Env.getCtx(), bidLine.getC_BPartner_ID(),
											get_TrxName1());

									X_T_EmailBox email = new X_T_EmailBox(Env.getCtx(), 0, get_TrxName1());
									email.setRecord_ID(bidLine.getM_BIDLine_ID());
									email.setEMail((String) bp.get_Value("Email"));
									email.setSubject(
											"Invitation to Participate in Kazi Farms Purchase e-tender. Tender No :"
													+ bid.getValue());
									email.setIsHtml(true);
									email.setType("Auction");
									email.setText(msg);
									email.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
									email.set_ValueOfColumn("Description",
											"Supplier : " + bp.getValue() + "-" + bp.getName());

									if (!email.save()) {
										isCommit = false;
										info = info + "\n email not Save and Sent.";
									}
								}

								// ===End Email
							}

							// === End by rifat
							isSave = true;
						}
						if (isCommit) {
							count++;
						}

						if (isCommit) {
							trx.commit(true);
							app_conn.commit();
						}
						// trx.commit(true);
					}
					if (bid != null)
						info = "Bid ID:" + bid.getValue() + "\n";
						info = info + count + " data inserted.";
						
					// Start SL10001
					if (customerMobNO == null)
						info = info + " And sms failer mobileNo list :" + customerMobNO;
					// end SL10001

					// while(i.hasNext()) end
				} // if(mobileList !=null && mobileList.size()>0) end
			} // if(trx.isActive()) end
		}

		catch (Exception e) {
			System.out.println("exp" + e.getMessage() + "" + e.getStackTrace());
			isSave = false;
			trx.rollback();
			info = " No data inserted."+e.getMessage();
		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			if (myRemote != null)
				myRemote.close();
			if (app_conn != null)
				app_conn.close();
			if (pstmt != null)
				pstmt.close();
			myRemote = null;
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

		if (e.getSource() == orgField) {
			if (value != "") {
				AD_Org_ID = Integer.parseInt(("" + value));
				dl_AD_Org_ID = AD_Org_ID;
				dl_orgField.setValue(dl_AD_Org_ID);

			} else {
				AD_Org_ID = 0;
			}

			addProductLines();
		} else if (e.getSource() == dl_orgField) {
			if (value != "") {
				dl_AD_Org_ID = Integer.parseInt(("" + value));
			} else {
				dl_AD_Org_ID = 0;
			}
		} else if (e.getSource() == farm_orgField) {
			if (value != "") {
				farm_AD_Org_ID = Integer.parseInt(("" + value));
			} else {
				farm_AD_Org_ID = 0;
			}
		}
//		System.out.println("AD_Org_ID : " + AD_Org_ID + "<br> dl_AD_Org_ID : " + dl_AD_Org_ID);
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
	 * 19 Aug 09 get all products with attribute set instance id and qty with zeros
	 */

	public HashMap getBP_Mobile_List() {
		HashMap data = new HashMap();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT bp.c_bpartner_id "
				+ "	,(Select phone from c_bpartner_location bploc where bp.c_bpartner_id=bploc.c_bpartner_id and bploc.isactive='Y' and coalesce(phone,'') != '' FETCH FIRST ROW ONLY) as phone"
				+ " " + " FROM 	T_purauctionBP pro " + "	JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)"
				+ " WHERE " + " pro.T_purauctionProd_ID=" + productCategory_ID + "	AND pro.isActive='Y'" + "");

//		sql.append(
//				"SELECT"+ 
//				" distinct bp.c_bpartner_id, phone"+  //1,2,3
//				" FROM " +
//				" T_BIDBP pro" +
//				" JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)" +
//				" JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id and bploc.isactive='Y') "+
//				" WHERE " +
//				" m_producttype='"+product_type+"' "+
//				// " and pro.AD_Org_ID=" +AD_Org_ID+
//				" AND pro.isActive='Y'" + //06 Oct 11
//				"");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String c_bpartner_id = rs.getString(1);
				String ph_no = rs.getString(2);
				if (ph_no != null && !ph_no.equals(""))
					data.put(c_bpartner_id, ph_no);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	public int getStatusID() {
		return statusID;
	}

	public void setStatusID(int status_id) {
		statusID = status_id;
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
	
	//
	public static String convertToHtmlList(String text) {
        // Split text into lines
        String[] lines = text.split("\\r?\\n");

        StringBuilder html = new StringBuilder();
        html.append("<ul>\n");

        for (String line : lines) {
            line = line.trim();
            if (!line.isEmpty()) {
                // Remove leading '*', '-', or bullet characters
                //line = line.replaceFirst("^[\\*\\-•]\\s*", "");
                html.append("  <li>").append(escapeHtml(line)).append("</li>\n");
            }
        }

        html.append("</ul>");
        return html.toString();
    }

    // Simple HTML escape for &, <, >, " characters
    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;");
    }
    //
}
