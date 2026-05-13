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

/************************************************************************
 *                                                                       
 * @work- This form create sales order       
 * 
 * @author	Rifatul Islam Him											
 * 
 * @Sysnova Information Systems Limited									
 * 
 * @version v 1.0        jan 03 2017
 * 
**************************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPaymentTerm;
import org.adempiere.exceptions.DBException;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Combobox;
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
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.C_BP_Discounts;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.KfgDiscountCalc;
import org.compiere.model.Lookup;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPGroup;
import org.compiere.model.MBPartner;
import org.compiere.model.MBpGrDiscounts;
import org.compiere.model.MClient;
import org.compiere.model.MDiscountSchema;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MInvoiceTax;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MNote;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrderTax;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.MTable;
import org.compiere.model.MTax;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.compiere.model.X_T_EmailBox;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Language;
import org.compiere.util.Msg;
import org.compiere.util.NamePair;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.util.ValueNamePair;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.webui.factory.OrgProductMovement;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.compiere.process.ProcessInfo;

public class WChickVaccinationForm extends OrgProductMovement
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	/** Product to create BOMs from */
	private Textbox descriptn = new Textbox();
	private Label Desc = new Label("00");
	private MProduct m_product;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WChickVaccinationForm.class);
	/** List of all selectors */
	private ArrayList cb_deleteList = new ArrayList();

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
	private Label bplocationLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label prodLabel = new Label();
	private Label QuantityonHandLabel = new Label();
	private Label QuantityonHand = new Label();
	private Label serialNolabel = new Label();
	private Label Quantity = new Label();
	private Label EnteredAmt = new Label();
	private Label ListAmt = new Label();
	private Label ListAmtLbl = new Label();
	private Label blank = new Label();
	private Label blank1 = new Label("00");
	private Label blank2 = new Label();
	private Label blank3 = new Label();
	private Listbox ProductListField = new Listbox();
	private Listbox VaxListField = new Listbox();
	private Listbox AttributeListField = new Listbox();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel allProductPanel = new Panel();
	private Groupbox grptotalPanel = new Groupbox();
	private Groupbox discountPanel = new Groupbox();
	private Groupbox pictur = new Groupbox();
	private Button newOrder = new Button();
	private Label sysnova = new Label("sysnova");
	private Button shipment = new Button();
	private Label pic = new Label("Powered By: ");
	private int AD_Org_ID = 0;
	private Label vat = new Label();
	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName2 = Trx.createTrxName("WSalesOrder");
	/// String trxName=Trx.createTrxName("WShipment");
	/// String trxName1=Trx.createTrxName("WShipmentPrint");
	String trxName4 = Trx.createTrxName("WSsalesOrderPrint");
	MAttributeInstance mAttributeInstance = null;
	/** List of all m_attributesetInsList */

	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int M_Locator_ID = 0;
	private int C_BPartner_Location_ID = 0;
	/** Line Counter */
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> shipmentQtyList = new ArrayList<Textbox>();
	private ArrayList<Integer> m_productIDList = new ArrayList<Integer>();
	private ArrayList SQtyList = new ArrayList();

	private String info = "";

	private Listbox customerField = new Listbox();
	private Listbox salesRepField = new Listbox();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox bP_ShipmentlocatorField = new Listbox();
	// private WSearchEditor productSearch = null;
	private WTableDirEditor productSearch = null;

	private WSearchEditor orderSearch = null;
	private WSearchEditor userSearch = null;
	private WNumberEditor productAmount = new WNumberEditor();
	private WNumberEditor productEnteredAmt = new WNumberEditor();
	private WNumberEditor productfrightAmt = new WNumberEditor();
	private Listbox priceListField = new Listbox();
	private WTableDirEditor salesRepField1; // Listbox = new Listbox();

	ArrayList productList = new ArrayList();

	Grid productLayout = new Grid();

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;
	private Label dateLabel = new Label();
	private Label depotLabel = new Label("Warehouse");
	private Label vacProdLabel = new Label("🐥❌💉 Non-Vaccinated Chick");
	private Label vaxQtyLabel = new Label("❌💉Non-Vaccinated Qty");
	private Label vaxQtyValLabel = new Label("-- Pcs");
	private Label VaccineLabel = new Label("💉 Vaccine");
	private Label attributeLabel = new Label("Flock");
	private Label depotNameLabel = new Label("");
	private Label salesRepLabel = new Label("Officer"); // Sales Representative
	private WDateEditor dateField = null;
	int statusID = 0;
	boolean isSave = false;
	String versionNo = "v 1.2 2013/12/15-Updated By Rifat";
	int orgID = 0;
	boolean isEntered = false;
	private String description;
	int m_C_BPartner_ID = 0;
	int Sales_Rep_ID = 0;
	int m_M_Product_ID = 0;
	int ship_C_Order_ID = 0;
	int m_C_Order_ID = 0;
	private boolean isSalseOrder = false;
	private boolean isShipment = false;

	// ==========added by Shusmita on 16-02-17 to allow selected bpgroup discount
	private Label discountCashLabel = new Label("Discount BP Group");
	Listbox discountCashField = new Listbox();
	private int C_BP_Group_ID = 0;
	BigDecimal totalVATDiscount = Env.ZERO;

	private Label vatdisLabel = new Label();
	private Label totVATDisLabel = new Label();

	// ==========added by priyanka on 29-03-17 to add extra totamt beside
	// description
	private Label totAmtLabel = new Label();
	private Label totValueAmtLabel = new Label();

	// ==========Added on 02-08-2017 by shusmita for discount====

	private Label cashdiscountLabel = new Label("Cash");
	Checkbox cashdiscountField = new Checkbox();

	// private Label prvLabel = new Label("Price Version"); //PriceList Version
	// Label prvField=new Label();

	private Label openingLabel = new Label("Customer Balance");
	Label openingField = new Label();

	private Label custNoLabel = new Label("Customer"); // Customer Search
	private Textbox custNoField = new Textbox();

	private Label prodNoLabel = new Label("Product Search");
	private Textbox prodNoField = new Textbox();

	private Label discountChoiceLabel = new Label("Cash/Special Discount");
	private Listbox discountChoiceField = new Listbox();

	private Label stripQtyLabel = new Label("Strip Order Qty");
	private WNumberEditor stripQtyField = new WNumberEditor();

	private Label stripQtyLabel1 = new Label("Strip Qty");
	private Label stripQtyField1 = new Label();

	private Button confirmButton = new Button("Confirm Login Info");

	// ==================== Added on 2019-10-15 by Shusmita =========

	private Label typeLabel = new Label("Type");
	private Listbox typeField = new Listbox();
	int type_ID = 0;

	// ==================== End on 2019-10-15

	// ======

	int AD_Client_ID = 0;
	int loginUser_ID = 0;
	int salesrepBP_ID = 0;

	private Label loginUserLabel = new Label("User");
	private Label loginUserNameLabel = new Label("");

	// ==== Newly Added on 19-01-2019 by Shusmita
	private Groupbox grpConfirmLoginInfoPanel = new Groupbox();
	Panel confirmLoginInfoPanel = new Panel();

	Boolean confirmLoginInfo = false;

	/////////////////////////////////////////////////////////////
	ArrayList<Label> vatList = new <Label>ArrayList();
	BigDecimal Allvatamt = Env.ZERO;
	DecimalFormat df = new DecimalFormat("#,###.##");
	private Label totsalepriceAmtLabel = new Label();
	private Label totvatLabel = new Label();
	private Label totorderqtyLabel = new Label();
	private Label totalAmtLabel = new Label();

	BigDecimal Allproductprice = Env.ZERO;
	BigDecimal allqty = Env.ZERO;

	ArrayList<Label> tamtList = new <Label>ArrayList();
	BigDecimal AllTotalproductprice = Env.ZERO;

	HashMap QtyMap = new HashMap();
	private Label totValueAmtLabelm = new Label();

	private WTableDirEditor bpartnerSearch = null;

	Label salesRegionLabel = new Label("Territory");
	// private Listbox salesRegionField = new Listbox();
	private WTableDirEditor salesRegionField = null;

	int terr_ID = 0;
	int level_ID = 0;

	private Label creditdiscountLabel = new Label("Credit");
	Checkbox creditdiscountField = new Checkbox();
	////////////////////////////////////////////////////////////
	private Label creditLimitLabel = new Label("Credit Limit");
	private Textbox creditLimitField = new Textbox();

	private Label creditDayLabel = new Label("Credit Days");
	private Textbox creditDayField = new Textbox();

	ArrayList segmentList = new ArrayList();
	ArrayList functionList = new ArrayList();

	private Label locationLabel = new Label("Location");
	private Listbox locationField = new Listbox();
	int location_ID = 0;

	int AD_User_ID = 0;

	private Label activityLabel1 = new Label("Segment");
	private Label functionLabel = new Label("Function");
	private Listbox activityField1 = new Listbox();
	private Listbox functionField = new Listbox();

	int Segment_ID = 0;
	int function_ID = 0;

	boolean isApproval = false;

	private Button dueButton = new Button("Due List");
	private Button ODButton = new Button("OD Approval");

	private int CashC_PaymentTerm_ID = 0;
	private boolean isbpCash = false;
	////////////////////////// by ayesha @08May2024@ combined
	////////////////////////// discount/////////////////////////////
	private String so_product_list = "";
	// private String discount_schemaBreak_list ="";
	int disc_break_ID = 0;
	private Button combinedDiscountBtn = new Button("Select Combined Discount");
	private ArrayList combineBonusProductList = new ArrayList();
	private Label totalWeight = new Label();
	////////////////////// 01jun2024/////////////////////////////////
	private Label pricelistLabel = new Label("Price List"); // PriceList
	private Listbox pricelistField = new Listbox();
	///////////////////////////////////////////////////////

	public WChickVaccinationForm() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			loginUser_ID = Env.getAD_User_ID(Env.getCtx());
			ad_warehouse_id = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			if (StatusID == 0) {
				String sms = "Dont Login with * Organization";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;

			} else {
				createSelectionPanel();
			}
			// Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		productAmount = new WNumberEditor("productAmount", false, false, true, DisplayType.Quantity, "");
		productAmount.addValueChangeListener(this);

		productEnteredAmt = new WNumberEditor("productEtrAmt", false, false, true, DisplayType.Amount, "");
		productEnteredAmt.addValueChangeListener(this);
		dateField = new WDateEditor("dateField", false, false, true, "dateField");
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		

		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {

				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}

			}
		}
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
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

		confirmLoginInfo = true;
		df.setMinimumFractionDigits(2);

	} // dynParameter

	private Grid productgrid = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label PNAME = new Label();
	private Label UOM = new Label();
	private Label UPRO = new Label();
	private Label UPROEntered = new Label();
	private Label AVLQTY = new Label();
	private Label remQty = new Label();
	private Label QTYONHAND = new Label();
	private Label ODRQTY = new Label();
	private Label SHPQTY = new Label();
	private Label SHPNOW = new Label();
	private Label TOT = new Label();
	private Label pname = new Label();
	private Label CNL = new Label();

	private void shipmentproductDisplay(Vector productLine) {

	}

	// New order Panel
	private void newOrderPanel() {// 1rifat

		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		if (allProductPanel != null)
			allProductPanel.getChildren().clear();
//		if (grpSelectProd != null)
//			grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(allProductPanel);
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:90%; width:98%;  position:absolute;  overflow:auto");
		cb_deleteList.clear();

		SN.setValue("Serial No");
		PVALUE.setValue("Code");
		PNAME.setValue("Product");
		//PNAME.setValue("Flock");
		UOM.setValue("Qty Vaccinated Now");
		ODRQTY.setValue("Name of Vaccine");
		CNL.setValue("Delete ❌");
		// pRODUCT lINE WITH All Information

		topRow = prows.newRow();
		// topRow.setStyle("border-width:0.1px;background:#F0F8FF");
		topRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		SN.setStyle("font-weight:bold ");

		Label t = new Label("Segment");
		// topRow.appendCellChild(t,2);
		t.setStyle("font-weight:bold ");

		t = new Label("Flock");
		// topRow.appendCellChild(t,2);
		t.setStyle("font-weight:bold ");

		topRow.appendCellChild(SN, 1);
		PVALUE.setStyle("font-weight:bold ");
		topRow.appendCellChild(PVALUE, 2);
		PVALUE.setStyle("font-weight:bold ");
		topRow.appendCellChild(PNAME, 4);
		PNAME.setStyle("font-weight:bold ");
		topRow.appendCellChild(t, 2);
		PNAME.setStyle("font-weight:bold ");
		topRow.appendCellChild(UOM, 2);
		UOM.setStyle("font-weight:bold ");
		ODRQTY.setStyle(" font-weight:bold");
		topRow.appendCellChild(ODRQTY, 3);
		CNL.setStyle("font-weight:bold ");
		topRow.appendCellChild(CNL, 1);
		// topRow.appendChild(AVLQTY);

	}

	Rows prows = productgrid.newRows();
	Row topRow = null;
	private int rcount = 1;

	private void neworderproductDisplay(Vector productLine) {

	}

	/*
	 * productEntryPanel For entry product name
	 * 
	 */
	Grid parameterLayout1 = new Grid();
	Grid parameterLayout2 = new Grid();

	private void productEntryPanel() {

		newOrder.setDisabled(true);
		shipment.setDisabled(true);
		/*
		 * newOrder.setVisible(false); shipment.setVisible(false);
		 * parameterLayout1.setVisible(true); parameterLayout2.setVisible(true);
		 */

		// =========Added by Shusmita on 19-01-2019
		newOrder.setVisible(confirmLoginInfo);
		shipment.setVisible(confirmLoginInfo);
		parameterLayout1.setVisible(confirmLoginInfo);
		parameterLayout2.setVisible(confirmLoginInfo);
		parameterLayout.setVisible(confirmLoginInfo);
		dateLabel.setVisible(confirmLoginInfo);
		dateField.setVisible(confirmLoginInfo);

	}

	/**************************************************************************
	 * Create Selection Panel
	 */
	Grid confirmLoginInfoLayout = new Grid();
	Grid parameterLayout = new Grid();

	private void createSelectionPanel() {
		orgLabel.setValue("Hatchery"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		bpartnerLabel.setValue("Customer");
		dateLabel.setText("Vaccination Date");
		priceListLabel.setValue("PriceList");
		vat.setValue("Tax (%)");

		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		//
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout1.setHeight("100%");
		parameterLayout1.setHeight("100%");

		parameterPanel.appendChild(confirmLoginInfoLayout);
		confirmLoginInfoLayout.setVisible(true);
		Rows cnrows = null;
		Row cnrow1 = null;
		cnrows = confirmLoginInfoLayout.newRows();
		cnrow1 = cnrows.newRow();
		// cnrow1.setStyle("background: #e0ffff ");// #afeeee "); // #e0ffff

		parameterPanel.appendChild(parameterLayout);
		parameterLayout1.setVisible(false);
		//
		Rows rows = null;
		Row row1 = null;

		// grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(false);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		cnrow1.setStyle("background:   #d7ecff");// #b0e0e6 ");

		orgLabel.setStyle("font-weight:bold;");
		cnrow1.appendCellChild(orgLabel, 1);
		cnrow1.appendCellChild(orgField.getComponent(), 2);
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		// cnrow1.appendCellChild(loginUserLabel,1);
		loginUserLabel.setStyle("font-weight:bold;");
		// cnrow1.appendCellChild(loginUserNameLabel,2);
		if (loginUser_ID == 0) {
			loginUserNameLabel.setValue("System");
		}
		if (loginUser_ID > 0) {
			MUser usr = new MUser(Env.getCtx(), loginUser_ID, null);
			loginUserNameLabel.setValue("" + usr.getName());
		}

		MWarehouse wh = new MWarehouse(Env.getCtx(), ad_warehouse_id, null);
		cnrow1.appendCellChild(depotLabel, 1);
		depotLabel.setStyle("font-weight:bold;");
		depotNameLabel.setValue("" + wh.getName());
		cnrow1.appendCellChild(depotNameLabel, 2);
		// depotNameLabel.setStyle("font-weight:bold;");//color:blue");

		cnrow1.appendCellChild(locationLabel, 1);
		locationLabel.setStyle("font-weight:bold");
		locationField.setRows(1);
		locationField.setMold("select");
		locationField.setName("type");
		KeyNamePair[] locationKeyNamePair = getLocators("" + ad_warehouse_id);
		locationField.setRows(1);
		locationField.setMold("select");
		// locationField.setWidth("98%");
		ZKUpdateUtil.setWidth(locationField, "100%");
		for (int i = 1; i < locationKeyNamePair.length; i++) {
			locationField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);

			if (locationKeyNamePair != null && locationKeyNamePair.length == 2 && locationKeyNamePair[i].getKey() > 0) {
				location_ID = locationKeyNamePair[i].getKey();
			}
		}
		if (locationKeyNamePair != null && locationKeyNamePair.length == 2) {
			locationField.setSelectedIndex(0);
		}

		locationField.setEnabled(true);
		locationField.addActionListener(this);
		cnrow1.appendCellChild(locationField, 2);

		cnrow1 = cnrows.newRow();
		dateLabel.setStyle("font-weight:bold;");
		cnrow1.appendCellChild(dateLabel, 1);
		cnrow1.appendCellChild(dateField.getComponent(), 2);
		dateField.setValue(new Date(System.currentTimeMillis()));
		dateField.addValueChangeListener(this);
		// dateField.setReadWrite(false);

		Desc.setValue("Description:");
		Desc.setStyle("");
		Desc.setMultiline(true);
		cnrow1.appendCellChild(Desc, 1);
		Desc.setStyle("font-weight:bold;");
		descriptn.setMultiline(true);
		cnrow1.appendCellChild(descriptn, 5);
		descriptn.setStyle("width:100%;left:10%;Height:40px");

		// cnrow1.appendChild(confirmButton);
		// confirmButton.addActionListener(this);
		confirmButton.setStyle("font-weight:bold;color:red");

		parameterLayout2.setHeight("100%");
		parameterLayout2.setHeight("100%");

		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();

		row1.setStyle("background:   #f0f8ff ");// #afeeee "); // #e0ffff
		// Quantity.setStyle("font-weight:bold");
		vacProdLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(vacProdLabel, 1);

		ProductListField.removeAllItems();
		KeyNamePair[] taxListKeyNamePair = getNonVaxProductlist();
		// ProductListField.setRows(1);
		ProductListField.setMold("select");
		//if(taxListKeyNamePair!=null) 
		{
			for (int i = 0; i < taxListKeyNamePair.length; i++) {
				ProductListField.appendItem(taxListKeyNamePair[i].getName(), taxListKeyNamePair[i]);
			}
		}
		
//		if (taxListKeyNamePair != null && taxListKeyNamePair.length > 1) {
//			ProductListField.setSelectedIndex(taxList_index);
//		}
		ProductListField.setStyle("width:250px");
		row1.appendCellChild(ProductListField, 4);
		ProductListField.addEventListener(Events.ON_SELECT, this);

		attributeLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(attributeLabel, 1);
		AttributeListField.removeAllItems();
		KeyNamePair[] attListKeyNamePair = getattributeList(0);
		// VaxListField.setRows(1);
		AttributeListField.setMold("select");
		for (int i = 0; i < attListKeyNamePair.length; i++) {
			AttributeListField.appendItem(attListKeyNamePair[i].getName(), attListKeyNamePair[i]);
		}
		AttributeListField.setStyle("width:150px");
		row1.appendCellChild(AttributeListField, 4);
		AttributeListField.addEventListener(Events.ON_SELECT, this);
		
		vaxQtyLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(vaxQtyLabel, 1);
		vaxQtyValLabel.setStyle("font-weight:bold;font-size: 25px;color:green");
		row1.appendCellChild(vaxQtyValLabel, 2);
		
		VaccineLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(VaccineLabel, 1);
		VaxListField.removeAllItems();
		KeyNamePair[] vaxListKeyNamePair = getVaccineList(0);
		// VaxListField.setRows(1);
		VaxListField.setMold("select");
		for (int i = 0; i < vaxListKeyNamePair.length; i++) {
			VaxListField.appendItem(vaxListKeyNamePair[i].getName(), vaxListKeyNamePair[i]);
		}
		VaxListField.setStyle("width:250px");
		row1.appendCellChild(VaxListField, 4);
		VaxListField.addEventListener(Events.ON_SELECT, this);

		Quantity.setValue("Qty Vaccinated Now 💉");
		Quantity.setStyle("font-weight:bold;");
		row1.appendCellChild(Quantity, 1);
		productAmount.setValue(null);
		productAmount.setReadWrite(false);
		row1.appendCellChild(productAmount.getComponent(), 2);
		productAmount.setValue(null);
		parameterLayout2.setVisible(false);

		grpSelectionPanel.appendChild(selectionPanel);
		parameterLayout1.setVisible(false);
		// mainLayout
		// Enabled in ActionPerformed
		product_discounts.clear();
		discountDisplay();
		confirmPanel.setEnabled("Ok", false);

	} // createSelectionPanel

	private KeyNamePair[] getVaccineList(int m_product_category_id) {

		String sql = "SELECT t_vaccination_map_ID,vv.vaxshortname from t_vaccination_map vv"
				+ " WHERE vv.ad_org_ID in (0," + AD_Org_ID + ")" + " and  vv.m_product_category_id="
				+ m_product_category_id + " and vv.isactive ='Y'\n" + "";// 17 June 09
		//// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses
	private KeyNamePair[] getattributeList(int m_product_id) {
		Timestamp dateTrx = (Timestamp) dateField.getValue();
		LocalDate onlyDate = dateTrx.toLocalDateTime().toLocalDate();
        String onlyDd = onlyDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		String sql = "SELECT 1, ma.description    "
				+ "	FROM m_storageonhand s  "
				+ "	JOIN m_attributesetinstance ma ON s.m_attributesetinstance_id = ma.m_attributesetinstance_id  "
				+ "	WHERE s.m_locator_id =   " + location_ID
				+ "	and s.m_product_id="+m_product_id
				+ " AND (length(ma.description) - length(replace(ma.description, '_', '')) < 2) "
				+ " AND split_part(ma.description, '_', 2)='"+onlyDd+"'"
				+ "	GROUP BY ma.description "
				+ "	having coalesce(sum(s.qtyonhand) ,0)>0 ORDER BY ma.description  ";// 17 June 09
		//// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses

	HashMap<Integer, HashMap<String, BigDecimal>> productSingleMap = new HashMap<>();
	HashMap<Integer, HashMap<String, BigDecimal>> productVaxMap = new HashMap<>();
	//HashMap productVaxMap = new HashMap();

	private KeyNamePair[] getNonVaxProductlist() {
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		allProductdata.clear();
		productSingleMap.clear();
		productVaxMap.clear();
		Timestamp dateTrx = (Timestamp) dateField.getValue();
		if (dateTrx==null) {
			ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
			KeyNamePair[] retValue = new KeyNamePair[list.size()];
			list.toArray(retValue);
			return retValue;
		}
		LocalDate onlyDate = dateTrx.toLocalDateTime().toLocalDate();
        String onlyDd = onlyDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		{
			list.add(new KeyNamePair(-1, "-Select-"));
			Boolean firstTaxID = true;
			String sql = "";
			try {

				sql = (" SELECT p.m_Product_ID, p.value||'-'||p.name, " + " SUM(s.qtyonhand) AS nonvaxProduct , ma.description   "
						+ " FROM m_storageonhand s  " + " JOIN m_product p ON s.m_product_id = p.m_product_id  "
						+ " JOIN m_attributesetinstance ma ON s.m_attributesetinstance_id = ma.m_attributesetinstance_id "
						+ " WHERE s.m_locator_id =   " + location_ID
						+ " AND (length(ma.description) - length(replace(ma.description, '_', '')) < 2) "
						+ " AND split_part(ma.description, '_', 2)='"+onlyDd+"'"
						+ " GROUP BY p.m_product_id, p.value, p.name, ma.description "
						+ " having coalesce(sum(s.qtyonhand) ,0)>0 ORDER BY p.value  ");
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
//					if (rs.getBigDecimal(3).signum() == 1) {
//						if (!productSingleMap.containsKey(rs.getInt(1))) {
//							productSingleMap.put(rs.getInt(1), rs.getBigDecimal(3));// nonvaxProduct
//							KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));
//							list.add(pp);
//						} else {
//							BigDecimal qty1 = (BigDecimal) productSingleMap.get(rs.getInt(1));
//							qty1 = qty1.add(rs.getBigDecimal(3));// vaxProduct
//							productSingleMap.put(rs.getInt(1), qty1);
//						}
//					}
					String attrKey =rs.getString(4);
					if (productSingleMap.containsKey(rs.getInt(1))) {
					    HashMap<String, BigDecimal> existingAttMap = productSingleMap.get(rs.getInt(1));
					    
					    if (existingAttMap.containsKey(attrKey)) {
					        // already has same string (attrKey)
					        BigDecimal oldValue = existingAttMap.get(attrKey);
					        oldValue = oldValue.add(rs.getBigDecimal(3));// vaxProduct
					        existingAttMap.put(attrKey, oldValue);
					    } else {
					        // new string, add to existing map
					        existingAttMap.put(attrKey, rs.getBigDecimal(3));
					    }
					} else {
					    // first time productId, create new attMap
					    HashMap<String, BigDecimal> attMap = new HashMap<>();
					    attMap.put(attrKey, rs.getBigDecimal(3));
					    productSingleMap.put(rs.getInt(1), attMap);
					    KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));
						list.add(pp);
					}
					
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		return retValue;

	}

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ " ORDER BY Value";// 17 June 09
		//// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		String sql = "" + "SELECT M_Locator_ID,Value  FROM  M_Locator  "
				+ "WHERE  lower(value) like lower('%ChicksDeliveryArea%') and isActive='Y' and M_Warehouse_ID="
				+ wareHouseId + " ORDER BY Value"; // 17 June 09

		//// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	boolean isOrderLineEnter = false;

	private void createMainPanel() {

		log.config(": " + m_product);
		form.getChildren().clear();

		cb_deleteList.clear();//
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; overflow:auto");
		form.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		// form.setTooltiptext("www.sysnova.com");

		grpSelectProd.setStyle("height:59%; width:70%; position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);

		// discountPanel.setStyle("height:30%; width:35%; position:absolute;
		// top:63%;right:0%; overflow:auto");
		discountPanel.setStyle("height:60%; width:30%; position:absolute; right:0%; overflow:auto");
		form.appendChild(discountPanel);

		grptotalPanel.setStyle("height:30%; width:35%; position:absolute; right:0%; overflow:auto");
		// form.appendChild(grptotalPanel);
		// grptotalPanel.setStyle("background-color:#F5FFFA");

		pictur.setStyle(
				"height:6%; width:25%;top:65%;position:absolute; background: #ccffff;right:2.5%; overflow:auto");
		// this.appendChild(pictur);//not showing sysnova tag
		pic.setStyle(" width:100%; position:absolute;top:20%;font-size: 12px");
		pictur.appendChild(pic);
		sysnova.setStyle(" width:100%; position:absolute;top:10%; left:43%; font-size: 18px");
		pictur.appendChild(sysnova);
		form.appendChild(confirmPanel);

		if (isOrderLineEnter == false) {
			confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:12.5%;top:92.5%; overflow:auto");
			form.appendChild(confirmPanel);

			Grid parameterLayout1 = GridFactory.newGridLayout();

			// grpSelectionPanel.appendChild(parameterPanel);

			parameterPanel.setVisible(true);
			parameterLayout1.setHeight("100%");
			parameterLayout1.setHeight("100%");

			confirmPanel.appendChild(parameterLayout1);
			parameterLayout1.setVisible(true);
			parameterLayout2.setVisible(false); // true
			Rows rows = parameterLayout1.newRows();
			Row row1 = rows.newRow();

			confirmPanel.setEnabled("Ok", true);
			cb_deleteList.clear();
			shipmentQtyList.clear();
			productList.clear();
			prod.clear();
			data.clear();
			segmentList.clear();
			functionList.clear();
			productfrightAmt.setReadWrite(true);

			productEntryPanel();

		}
		// this.setBorder("normal");

		// Caption title = new Caption("Products In Location");
		grpSelectProd.getChildren().clear();
		// grpSelectProd.appendChild(title);
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && M_Locator_ID > 0) {
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
		productEntryPanel();
	} // createMainPanel

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox) {
			cmd_selectionOrder(source);

		} else if (source == locatorField) {
			// dispose(); //23 Mar 10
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
		}
		// ====================
		// ======================
		else if (source == locationField) {
			location_ID = 0;
			ListItem listitemWareHouse = locationField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				location_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
		} else if (source == wareHouseField) {
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			locatorField.removeAllItems();
			// dispose();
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
		} else if (source == ProductListField) {
			Timestamp dateTrx = (Timestamp) dateField.getValue();
			if (dateTrx==null) {
				FDialog.info(m_WindowNo, form, "Select Vaccination Date" );
				return ;
			}
			ListItem listitemtax = ProductListField.getSelectedItem();
			KeyNamePair taxFieldKeyNamePair = null;
			Object taxFieldvalue = null;
			productAmount.setReadWrite(false);
			// dispose();
			vaxQtyValLabel.setValue("-- Pcs");
			if (listitemtax != null) {
				taxFieldKeyNamePair = (KeyNamePair) listitemtax.getValue();
				taxFieldvalue = taxFieldKeyNamePair.getKey();
				Product_select_ID = Integer.valueOf(taxFieldvalue + "").intValue();
				if (Product_select_ID > 1) {
					if (productSingleMap.containsKey(Product_select_ID)) {
//						BigDecimal qty1 = (BigDecimal) productSingleMap.get(Product_select_ID);
//						if (qty1.signum() == 1) {
//							if (productVaxMap.containsKey(Product_select_ID)) {
//								BigDecimal qtyVax = (BigDecimal) productVaxMap.get(Product_select_ID);
//								qty1 = qty1.subtract(qtyVax);
//							}
//						}
//						vaxQtyValLabel.setValue("" + qty1.setScale(0, BigDecimal.ROUND_HALF_UP) + "  Pcs");

						MProduct mp = new MProduct(Env.getCtx(), Product_select_ID, null);
						VaxListField.removeAllItems();
						AttributeListField.removeAllItems();

						KeyNamePair[] vaxListKeyNamePair = getattributeList(Product_select_ID);
						// VaxListField.setRows(1);
						AttributeListField.setMold("select");
						for (int i = 0; i < vaxListKeyNamePair.length; i++) {
							AttributeListField.appendItem(vaxListKeyNamePair[i].getName(), vaxListKeyNamePair[i]);
						}
						productAmount.setValue(null);
						productAmount.setReadWrite(true);
					}

				}
				// getTaxRate(Product_select_ID);
			}
		}else if (source == AttributeListField) {

			m_attributesetInsNow_ID = 0;
			batchName = "";
			VaxListField.removeAllItems();
			vaxQtyValLabel.setValue("-- Pcs");
			ListItem listitemWareHouse = AttributeListField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			// dispose();
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				m_attributesetInsNow_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
				batchName = String.valueOf(wareHouseFieldKeyNamePair.getName());
				//BigDecimal qtyVaxRem =Env.ZERO;
				if (Product_select_ID > 1) {
					if (productSingleMap.containsKey(Product_select_ID)) {
						HashMap<String, BigDecimal> existingAttMap = productSingleMap.get(Product_select_ID);
						if (existingAttMap.containsKey(batchName)) {
							BigDecimal qtyVaxRem = existingAttMap.get(batchName);
							if (productVaxMap.containsKey(Product_select_ID)) {
								HashMap<String, BigDecimal> VAXAttMap = productVaxMap.get(Product_select_ID);
								 if (VAXAttMap.containsKey(batchName)) {
								        // already has same string (attrKey)
								        BigDecimal vaxValue = VAXAttMap.get(batchName);
								        qtyVaxRem=qtyVaxRem.subtract(vaxValue);
								    }
							}
					        vaxQtyValLabel.setValue("" + qtyVaxRem.setScale(0, BigDecimal.ROUND_HALF_UP) + "  Pcs");

					    }
					}
				}
				
				MProduct mp = new MProduct(Env.getCtx(), Product_select_ID, null);
				KeyNamePair[] vaxListKeyNamePair = getVaccineList(mp.getM_Product_Category_ID());
				// VaxListField.setRows(1);
				VaxListField.setMold("select");
				for (int i = 0; i < vaxListKeyNamePair.length; i++) {
					VaxListField.appendItem(vaxListKeyNamePair[i].getName(), vaxListKeyNamePair[i]);
				}
				productAmount.setValue(null);
				productAmount.setReadWrite(true);
			}

		} 
		else if (source == VaxListField) {

			T_Vaccination_Map = 0;
			VaxName = "";
			ListItem listitemWareHouse = VaxListField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			// dispose();
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				T_Vaccination_Map = Integer.valueOf(wareHouseFieldvalue + "").intValue();
				VaxName = String.valueOf(wareHouseFieldKeyNamePair.getName());
			}

		}

		// OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (productList.size() != 0) {
				salesOrder_isCheck();
			} else {

				FDialog.error(m_WindowNo, form, "Error", "Qty Vaccinated Line Not Found.");
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			try {
				FDialog.ask(m_WindowNo, form, "Do you want to Cancel this Form?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							SessionManager.getAppDesktop().closeActiveWindow();
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}

	} // actionPerformed

	int T_Vaccination_Map = 0;
	String VaxName = "";
	int p_M_InOut_ID = 0;
	int p_M_PriceList_ID = 0;
	int m_attributesetInsNow_ID = 0;
	String batchName = "";
	private void salesOrder_isCheck() throws Exception {

		String isPeriodOpen = isPeriodOpen();
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Vaccination date is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			confirmPanel.setEnabled("Ok", true);
			return;
		}
		if (location_ID <= 0)// less than or equl
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select locator");
			confirmPanel.setEnabled("Ok", true);
			return;
		}
		// shyamal on 02-06-2024
		BigDecimal odAmt = Env.ZERO;
		// end
		String givenMovementList_msg = "\n<b><font size=2> Do you want to complete this Vaccination order? </font></b>"
				+ "\n<b><font size=1></font></b>";
		givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='2'>" + "<tr BGCOLOR='#C0C0C0'>"
				+ "<td><font size=2>Product</font></td>" + "<td><font size=1><b>Qty Vaccinated Now</b></font></td>"
				+ "<td><font size=2><b>Name of Vaccine</b></font></td>" + "</tr>";
		BigDecimal total = Env.ZERO;
		for (int ii = 0; ii < productList.size(); ii++) {
			Vector productLine = (Vector) productList.get(ii);

			int prodId = (Integer) productLine.get(0);
			String BatchName = String.valueOf(productLine.get(4));
			BigDecimal avlQtyNow = getavailableQty( prodId,location_ID,BatchName);
			BigDecimal avlQty = (BigDecimal) (productLine.get(1));
			MProduct mp = new MProduct(Env.getCtx(), prodId, null);
			
			if ((avlQtyNow.compareTo(avlQty) < 0)) {
				FDialog.error(m_WindowNo, form, "Error",
						"Product :" + mp.getValue() + "-" + mp.getName()
								+ "<br> Sufficient quantity not available in inventory.<br> Shortage Qty: "
								+ avlQtyNow.subtract(avlQty));
				return;
			}

			String VaxNamepre = String.valueOf(productLine.get(3));
			givenMovementList_msg = givenMovementList_msg + "<tr>" + "<td ><font size=2>" + mp.getValue() + "-"
					+ mp.getName() + "</font></td>" + "<td  style=\"text-align: right\" ><font size=2><b>"
					+ avlQty.setScale(0, BigDecimal.ROUND_FLOOR) + "</b></font></td>"
					+ "<td style=\"text-align: right\"  ><font size=2>" + VaxNamepre + "</font></td>";
			total = total.add(avlQty);
		}
		givenMovementList_msg = givenMovementList_msg + "<tr>"
				+ "<td style=\"background-color: #d4edda; color: #155724;\"><font size=3> Total Vaccinated Now </font></td>"
				+ "<td style=\"text-align: right; background-color: #cce5ff; color: #004085;\"><font size=3><b> "
				+ total.setScale(0, BigDecimal.ROUND_FLOOR) + "</b></font></td>"
				+ "<td style=\"text-align: right; background-color: #f8d7da; color: #721c24;\"><font size=1> </font></td>";
		givenMovementList_msg = givenMovementList_msg + "</table>";
		givenMovementList_msg = givenMovementList_msg + "<table>";
		try {
			{
				FDialog.ask(m_WindowNo, form, "" + givenMovementList_msg
				// + "Do you want to complete this sales order?"
						, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									cmd_save();
									confirmPanel.setEnabled("Ok", true);

								}

							}
						});
			}

		} catch (Exception e2) {
			// TODO: handle exception
		}

	}

	// =============End by shusmita

	/*
	 * cmd_save
	 * 
	 * @ Rifat -Sysnova Information System Limited
	 */

	int mSalesOrderId = 0;
	int print_ID = 0;

	private void cmd_save() {
		try {

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Vaccination date is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			if (location_ID <= 0)// less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select locator");
				confirmPanel.setEnabled("Ok", true);
				return;
			}
			BigDecimal total = Env.ZERO;
			for (int ii = 0; ii < productList.size(); ii++) {
				Vector productLine = (Vector) productList.get(ii);

				int prodId = (Integer) productLine.get(0);
				String BatchName = String.valueOf(productLine.get(4));
				BigDecimal avlQtyNow = getavailableQty( prodId,location_ID,BatchName);
				BigDecimal avlQty = (BigDecimal) (productLine.get(1));
				MProduct mp = new MProduct(Env.getCtx(), prodId, null);
				if ((avlQtyNow.compareTo(avlQty) < 0)) {
					FDialog.error(m_WindowNo, form, "Error",
							"Product :" + mp.getValue() + "-" + mp.getName()
									+ "<br> Sufficient quantity not available in inventory.<br> Shortage Qty: "
									+ avlQtyNow.subtract(avlQty));
					return;
				}
			}
			MMovement mMovement = null;
			MMovement umMovement = null;
			// PriceList
			int priceList_ID = 0;
			boolean isSalesOrderCreated = false;
			boolean icommit = true;
			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;
			String productName = "";
			MProduct product1 = null;
			Savepoint sp1 = null;
			boolean isMovementCreated = false;
			int M_Movement_ID=0;
			try {

				trx = null;
				trx = Trx.get(Trx.createTrxName("Vaccine"), true);
				trx.start();
				System.out.println("IsTransaction Active: " + trx.isActive());
				boolean is_save = true;
				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
				} else { // Transaction is not active
					info = info + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info + "<br>" + "Shipment Not Save");
					return;
				}
				ArrayList attributeset =new ArrayList();
				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
					// validations
					for (int i = 0; i < productList.size() && is_save; i++) {
						//if (isSelectionSelected(m_selectionList.get(i))) 
						{
							
							Vector productLine = (Vector) productList.get(i);
							BigDecimal MovementQty = (BigDecimal) (productLine.get(1));
							int M_Product_ID = (Integer) productLine.get(0);
							int T_Vaccination_Map_ID = (Integer) productLine.get(2);
							String VaxNamepre = String.valueOf(productLine.get(3));
							String BatchName = String.valueOf(productLine.get(4));
							//int M_AttributeSetInstance_ID =0;// ((Integer) m_attributesetInsList.get(i)).intValue();
							String DocumentNo = null;
							String descriptnn = "";
							descriptnn = (String) descriptn.getValue();
							int C_DocType_ID = 0;
							if (!isMovementCreated) 
							{
								mMovement = new MMovement(Env.getCtx(), 0, get_TrxName());
								mMovement.setDescription(descriptnn);
								C_DocType_ID = 1000022;// Material Movement
								mMovement.setMovementDate(DateTrx);
								mMovement.setC_DocType_ID(C_DocType_ID);
								mMovement.setApprovalAmt(Env.ZERO);
								mMovement.setAD_Org_ID(AD_Org_ID);

								boolean isSavemMovement = mMovement.save();
								if (!isSavemMovement) {
									info = info +"Movement not saved";
									is_save = false;
								} else {
									// 01 Sep 09
									attributeset =getavailableQtyWithm_attributesetinstance_id(location_ID);
									M_Movement_ID = mMovement.get_ID();
									DocumentNo = mMovement.getDocumentNo();
								}
								
								isMovementCreated = true;
							}
							BigDecimal setqty=Env.ZERO;
							BigDecimal remqty=MovementQty;
							Boolean isEnter=true;
							boolean isdelete=false;
							int M_AttributeSetInstanceTo_ID=0;
							int PreLIneProduct_ID=0;
							for (int j = 0; (j < attributeset.size())&&(isEnter==true) && is_save; j++)
							{
								isdelete=false;
								Vector attributesetLine=(Vector)attributeset.get(j);
								int M_AttributeSetInstance_ID= (Integer) attributesetLine.get(0);
								BigDecimal lineqty = (BigDecimal) (attributesetLine.get(2));
								int M_Product_IDLine = (Integer) attributesetLine.get(1);
								String attName = String.valueOf(attributesetLine.get(3));
								if(M_Product_IDLine!=M_Product_ID || BatchName.compareTo(attName)!=0) continue;
								if(remqty.compareTo(lineqty)==1){
									isEnter=true;
									setqty= lineqty;
									remqty=remqty.subtract(lineqty);
									isdelete=true;
								}//
								else{
									isEnter=false;
									setqty= remqty;
									BigDecimal res=lineqty.subtract(remqty);
									if(res.compareTo(Env.ZERO)<1){
										isdelete=true;
									}
									remqty=Env.ZERO;
									attributesetLine.set(2, res);
								}//
								if(PreLIneProduct_ID!=M_Product_ID) {
									MAttributeSetInstance attr = new MAttributeSetInstance(Env.getCtx(), M_AttributeSetInstance_ID, get_TrxName());
									M_AttributeSetInstanceTo_ID = getAttribSetInstanceId(M_Product_ID, attr.getDescription()
											 , DateTrx, M_AttributeSetInstance_ID,VaxNamepre);
								}
								MMovementLine mMovementLine = null;
								mMovementLine = new MMovementLine(mMovement);
								mMovementLine.setM_Product_ID(M_Product_ID);
								mMovementLine.setM_Locator_ID(location_ID);
								mMovementLine.setM_LocatorTo_ID(location_ID);
								mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
								mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
								mMovementLine.setMovementQty(setqty);
								mMovementLine.setAD_Org_ID(AD_Org_ID);
								mMovementLine.setTargetQty(Env.ZERO);
								mMovementLine.setConfirmedQty(Env.ZERO);
								boolean isSavemMovementLine = mMovementLine.save();
								if (!isSavemMovementLine) {
									info = info +"MovementLine not saved";
									is_save = false;
								} 
								if(isdelete){
									attributeset.remove(j);
									j--;
								}
							}
							if(remqty.compareTo(Env.ZERO)!=0) {
								MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
								info = info +" Quantity mismatch: Stock on hand does not match with vaccination quantity. Product: "+bproduct.getValue();
								is_save = false;
							}
						} // for all bom lines
					}

					if (isMovementCreated && is_save) {
						String status = mMovement.completeIt();
						mMovement.setDocStatus(status);
						if (!mMovement.save()) {
							is_save = false;
						}
						else {
							info = info + "[Vaccine MovementRef:" + mMovement.getDocumentNo() + "] \n";
						}
					}

					if (is_save == true) {

						// trx.getConnection().commit();
						trx.commit();
						SessionManager.getAppDesktop().closeActiveWindow();
						FDialog.info(m_WindowNo, form, "Vaccination Order complete Successfully. <br>" + info);

						isSalseOrder = false;
					} else {
						try {
							// trx.getConnection().rollback(sp1);
							trx.rollback();
						} catch (Exception e1) {
							// System.out.println("Excep111"+e1.getMessage());
						}
						FDialog.info(m_WindowNo, form, "Rolled Back. " + info);
					}
				} else { // Transaction is not active
					isSave = false;
					try {
						// trx.getConnection().rollback(sp1);
						trx.rollback();
					} catch (Exception e1) {
						// System.out.println("Excep111"+e1.getMessage());
					}
					info = info + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again.</font>";
					FDialog.info(m_WindowNo, form, info+"");
				}
			} catch (Exception ex) {
				try {
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					// System.out.println("Excep111"+e1.getMessage());
				}
				isSave = false;
				System.out.println("Excep" + ex.getMessage());
				FDialog.info(m_WindowNo, form, info+"Excep" + ex.getMessage());
			}
			// Added on 19-02-14

			finally {
				if (trx != null) {
					trx.close();
					trx = null;
					// sp1=null;
				}
			}
			// isSave=true;
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Sales Order not saved");
		}

		// Added on 19-02-14
		finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}

	}
	
	public int getAttribSetInstanceId(int M_Product_ID, String attributesetInstanceFrom, Timestamp DateTrx,
			int M_AttributeSetInstance_ID,String Vax) {

		int M_AttributeSet_ID = 0;
		int MAttributeSetInstance_ID = 0;
		ArrayList attribUse = new ArrayList();
		MProduct bproduct = new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
		String firstVal = "";
		String anotherVal = "";
		MAttributeSet mAttributeSet1 = bproduct.getAttributeSet();

		if (mAttributeSet1 != null && M_AttributeSetInstance_ID > 0 && mAttributeSet1.isGuaranteeDate()) {

			String desc = attributesetInstanceFrom+"_"+Vax;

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
		}
		return MAttributeSetInstance_ID;
	}// getAttributeSetInstaceToId end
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

	// ======================End

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;



	int orderInvoice = 0;
	String global_Info = "";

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

	private void cmd_selectionShipment(Object source) {

		for (int i = 0; i < cb_deleteList.size(); i++) {
			if (source == cb_deleteList.get(i)) {
				boolean selected = isSelectionSelected(source);

				Textbox salesQty = (Textbox) shipmentQtyList.get(i);
				salesQty.setEnabled(selected);
				return;

			}
		}
		log.log(Level.SEVERE, "not found - " + source);

	}

	/**
	 * for Delete Seals order
	 * 
	 * @param source JCheckBox
	 */
	int count = 0;

	private void cmd_selectionOrder(Object source) {
		count = 0;
		for (int i = 0; i < cb_deleteList.size(); i++) {
			if (source == cb_deleteList.get(i)) {
				count = i;
				try {
					FDialog.ask(m_WindowNo, form, " Are you sure you want to delete this record?",
							new Callback<Boolean>() {

								@Override
								public void onCallback(Boolean result) {
									if (result) {
										Vector productLine = (Vector) productList.get(count);
										String BatchName = String.valueOf(productLine.get(4));
										int prodId = (Integer) productLine.get(0);
										BigDecimal vaxNow = (BigDecimal) (productLine.get(1));
										HashMap<String, BigDecimal> vaxMap = productVaxMap.get(prodId);
									    if (vaxMap.containsKey(BatchName)) {
									    	 BigDecimal qtyVax = vaxMap.get(BatchName);
									    	vaxMap.put(batchName, qtyVax.subtract(vaxNow));
									    }
									    productList.remove(count);
										newOrderPanel();
										for (int ii = 0; ii < productList.size(); ii++) {
											Vector productLine1 = (Vector) productList.get(ii);
											neworderproductDisplay(productLine1, ii + 1);
										}
										discountDisplay();
									}
									else {
										Checkbox cb = (Checkbox) source;
										cb.setSelected(false);
									}
								}
							});
				} catch (Exception e2) {
					// TODO: handle exception
				}
			}

		}

		log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selectionOrder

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
	 * Property Listener
	 * 
	 * @param e event
	 */

	Boolean is_cashDiscount = false;
	Boolean is_specialDiscount = false;

	public void valueChange(ValueChangeEvent e) {

		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object value1 = e.getNewValue();
		if ((value != null)) {
			
			
			if (name.equals("dateField")) {
				System.out.println();
				
				
				product_discounts.clear();
				ProductListField.removeAllItems();
				KeyNamePair[] taxListKeyNamePair = getNonVaxProductlist();
				// ProductListField.setRows(1);
				ProductListField.setMold("select");
				for (int i = 0; i < taxListKeyNamePair.length; i++) {
					ProductListField.appendItem(taxListKeyNamePair[i].getName(), taxListKeyNamePair[i]);
				}
				productList.remove(count);
				newOrderPanel();
				for (int ii = 0; ii < productList.size(); ii++) {
					Vector productLine1 = (Vector) productList.get(ii);
					neworderproductDisplay(productLine1, ii + 1);
				}
				
				discountDisplay();
			}

			if (name.equals("productAmount")) // discount calculation
			{
				// bpartnerSearch.setValue(value);////
				productAmount.setValue(value);

				if (value != null) {
					// Product mp = new MProduct(Env.getCtx(), Product_select_ID, null);
					BigDecimal qty = (BigDecimal) productAmount.getValue();

					if (qty.signum() == 1) {
						if (productVaxMap.containsKey(Product_select_ID)) {
							 HashMap<String, BigDecimal> vaxMap = productVaxMap.get(Product_select_ID);
							    
							    if (vaxMap.containsKey(batchName)) {
							        // already has same string (attrKey)
							        BigDecimal qtyVax = vaxMap.get(batchName);
							        if (productSingleMap.containsKey(Product_select_ID)) {
										HashMap<String, BigDecimal> existingAttMap = productSingleMap.get(Product_select_ID);
										if (existingAttMap.containsKey(batchName)) {
											BigDecimal qtynonVax = existingAttMap.get(batchName);
											if (qtynonVax.compareTo(qtyVax.add(qty)) < 0) {
												FDialog.error(m_WindowNo, form, "Error",
														"Chick Vaccination quantity must not exceed the total Non-Vaccinated quantity ");
												return;
											}

									    }
									}
							        vaxMap.put(batchName, qty.add(qtyVax));
							    } else {
							        // new string, add to existing map
									HashMap<String, BigDecimal> existingAttMap = productSingleMap.get(Product_select_ID);
									if (existingAttMap.containsKey(batchName)) {
										BigDecimal qtynonVax = existingAttMap.get(batchName);
										if (qtynonVax.compareTo(qty) < 0) {
											FDialog.error(m_WindowNo, form, "Error",
													"Chick Vaccination quantity must not exceed the total Non-Vaccinated quantity ");
											return;
										}

								    }
							    	vaxMap.put(batchName, qty);
							    }
							//productVaxMap.put(Product_select_ID, qtyVax);
						} else {
							 if (productSingleMap.containsKey(Product_select_ID)) {
									HashMap<String, BigDecimal> existingAttMap = productSingleMap.get(Product_select_ID);
									if (existingAttMap.containsKey(batchName)) {
										BigDecimal qtynonVax = existingAttMap.get(batchName);
										if (qtynonVax.compareTo(qty) < 0) {
											FDialog.error(m_WindowNo, form, "Error",
													"Chick Vaccination quantity must not exceed the total Non-Vaccinated quantity ");
											return;
										}

								    }
								}
							HashMap<String, BigDecimal> attMap = new HashMap<>();
						    attMap.put(batchName, qty);
						    productVaxMap.put(Product_select_ID, attMap);
						}
					}

					newOrderPanel();
					Boolean ifFound = false;
					for (int ii = 0; ii < productList.size(); ii++) {
						Vector productLine = (Vector) productList.get(ii);

						int prodId = (Integer) productLine.get(0);
						String VaxNamepre = String.valueOf(productLine.get(3));
						String BatchName = String.valueOf(productLine.get(4));
						if (Product_select_ID == prodId && VaxName.compareTo(VaxNamepre) == 0 && BatchName.compareTo(batchName) == 0 ) {
							BigDecimal preqty = (BigDecimal) (productLine.get(1));
							productLine.set(1, preqty.add(qty));
							ifFound = true;

						}
						neworderproductDisplay(productLine, ii + 1);
					}
					if (!ifFound) {
						Vector<Object> line = new Vector<Object>();
						line.add(Product_select_ID);
						line.add(qty);
						line.add(T_Vaccination_Map);
						line.add(VaxName);
						line.add(batchName);
						productList.add(line);
						neworderproductDisplay(line, productList.size());
					}
					// totamountvalueDisplay();
					discountDisplay();

				}

				productAmount.setValue(null);
				productAmount.setReadWrite(false);
				ProductListField.setFocus(true);
				ProductListField.setSelectedIndex(0);
				VaxListField.setSelectedIndex(0);
				vaxQtyValLabel.setValue("-- Pcs");
				AttributeListField.removeAllItems();
			}

		}
	} // vetoableChange

	ArrayList product_discounts = new ArrayList();
	BigDecimal totalDiscount = Env.ZERO;
	private Label totLabel = new Label();
	private Label gndtotLabel = new Label();
	private Label frightLabel = new Label();
	private Label totaldisLabel = new Label();
	private Label taxLabel = new Label();
	private Label totValueLabel = new Label();
	private Label gndValueLabel = new Label();
	private Label gndtotValueLabel = new Label();
	private Label taxValueLabel = new Label();
	private Label lLabel = new Label();
	private Textbox frightValueLabel = new Textbox();
	int Product_select_ID = 0;

	/*
	 * Display Grand total with out value
	 * 
	 * 
	 */
	private void discountDisplay() {// 2rifat
		discountPanel.getChildren().clear();
		Rows rows = null;
		Row row1 = null;
		// Grid grptotalPanelLayout = new Grid();
		Grid grptotalPanelLayout = new Grid();
		discountPanel.appendChild(grptotalPanelLayout);

		// discountPanel.setStyle("height:90%; width:98%; position:absolute;
		// overflow:auto");
		grptotalPanelLayout.setStyle("height:90%; width:98%;  position:absolute;  overflow:auto");

		rows = grptotalPanelLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#FFC4C4");

		Label t = new Label("Product Code");
		t.setStyle("font-weight: bold");
		row1.appendCellChild(t, 2);
		t = new Label("❌💉 Non Vaccinated");
		t.setStyle("font-weight: bold;");
		row1.appendCellChild(t, 2);
		t = new Label("💉 Vaccinated Now");
		t.setStyle("font-weight: bold;");
		row1.appendCellChild(t, 2);
		product_discounts.clear();
		Set entries = productSingleMap.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Vector discount_v = new Vector();
			Map.Entry entry = (Map.Entry) it.next();
			int M_ProducID = (int) entry.getKey();
			HashMap<String, BigDecimal> existingAttMap =(HashMap) entry.getValue();
			
			Set entries1 = existingAttMap.entrySet();
			Iterator it1 = entries1.iterator();
			BigDecimal qtynonVax =Env.ZERO;
			while (it1.hasNext()) {
				Map.Entry entry1 = (Map.Entry) it1.next();
				//int M_ProducID = (int) entry.getKey();
				qtynonVax = qtynonVax.add((BigDecimal) entry1.getValue());
				
			}
			discount_v.add(M_ProducID);
			// .setScale(2, BigDecimal.ROUND_HALF_UP)

			if (productVaxMap.containsKey(M_ProducID)) {
				HashMap<String, BigDecimal> VAXAttMap = productVaxMap.get(M_ProducID);
				Set entries2 = VAXAttMap.entrySet();
				Iterator it2 = entries2.iterator();
				BigDecimal qtyVax =Env.ZERO;
				while (it2.hasNext()) {
					Map.Entry entry2 = (Map.Entry) it2.next();
					//int M_ProducID = (int) entry.getKey();
					qtyVax = qtyVax.add((BigDecimal) entry2.getValue());
					
				}
				discount_v.add("" + qtynonVax.subtract(qtyVax).setScale(0, BigDecimal.ROUND_HALF_UP));
				discount_v.add("" + qtyVax.setScale(0, BigDecimal.ROUND_HALF_UP));
			}
			else {
				discount_v.add("" + qtynonVax.setScale(0, BigDecimal.ROUND_HALF_UP));
				discount_v.add("0");
			}
			product_discounts.add(discount_v);

		}

		for (int ii = 0; ii < product_discounts.size(); ii++) {
			Vector productLine = (Vector) product_discounts.get(ii);

			row1 = rows.newRow();

			if (ii % 2 == 0)
				row1.setStyle("border-width:0.1px;background-color :  #ace5ee; font-size:12px; color:green;  ");
			else
				row1.setStyle("border-width:0.1px;background-color :  #e6e8fa; font-size:10px; color:green;    ");

			int M_Product_ID = (Integer) productLine.get(0);
			String nonVaxQty = (String) (productLine.get(1));
			String VaxQty = (String) (productLine.get(2));
			MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
			// row1.appendCellChild(new Label("" + mp.getValue() + "-" + mp.getName()), 2);
			row1.appendCellChild(new Label("" + mp.getValue()), 2);

			row1.appendCellChild(new Label("" + nonVaxQty), 2);
			row1.appendCellChild(new Label("" + VaxQty), 2);
		}
	}

	private GridWindow m_mWindow = null;

	private Boolean controlPB = true;

	// productList=this.getProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);
	int pid = 0;
	String uomp;
	String ppname = "";
	String pval = "";
	BigDecimal dbListprice = Env.ZERO;
	BigDecimal dbLimitprice = Env.ZERO;
	BigDecimal dbodrqty = Env.ZERO;
	BigDecimal EtrAmtprice = Env.ZERO;
	BigDecimal pavlqty = Env.ZERO;
	BigDecimal odrqty = Env.ONE;
	BigDecimal alreadyShipqty = Env.ONE;
	BigDecimal totamt = Env.ZERO;
	BigDecimal Allproducttot = Env.ZERO;
	BigDecimal AllproductAmttot = Env.ZERO;
	BigDecimal qty = Env.ZERO;
	BigDecimal amt = Env.ZERO;
	ArrayList prod = new ArrayList();
	int ArrayProdCount = 0;
	ArrayList data = new ArrayList();
	ArrayList allProductdata = new ArrayList();

	/*************************************
	 * for find product all info
	 * 
	 * @param AD_Org_ID
	 * @param M_Locator_ID
	 * @return
	 */

	BigDecimal totPrice = Env.ZERO;

	private BigDecimal rem = Env.ZERO;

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
	 */
	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	public int getStatusID() {
		return statusID;
	}

	/*
	 *
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	public int getOrgID() {
		return orgID;
	}

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String desc) {
		description = desc;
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
	private String m_trxName = null;

	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	private void neworderproductDisplay(Vector productLine, int loc) {

		topRow = prows.newRow();
		if (loc % 2 == 0)
			topRow.setStyle("border-width:0.1px;background-color :  #e6e8fa  ");
		else
			topRow.setStyle("border-width:0.1px;background-color :  #F8F8FF    ");

		topRow.appendCellChild(new Label("" + loc), 1);

		String aa = "";

		int prodId = (Integer) productLine.get(0);
		MProduct mp = new MProduct(Env.getCtx(), prodId, null);

		topRow.appendCellChild(new Label("" + mp.getValue()), 2);
		topRow.appendCellChild(new Label("" + mp.getName()), 4);
		
		aa = String.valueOf(productLine.get(4));
		topRow.appendCellChild(new Label(aa), 2);

		aa = String.valueOf(productLine.get(1));
		topRow.appendCellChild(new Label(aa), 2);

		aa = String.valueOf(productLine.get(3));
		topRow.appendCellChild(new Label(aa), 3);

		Checkbox cb = new Checkbox();
		// cb.setImage("❌");
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		cb_deleteList.add(cb);
		topRow.appendCellChild(cb, 1);

	}

	private BigDecimal getavailableQty(int m_pro_ID, int m_locator_id, String BatchName) {

		StringBuffer sql = new StringBuffer("");

		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable FROM M_StorageOnhand s"
				+ " JOIN m_attributesetinstance ma ON s.m_attributesetinstance_id = ma.m_attributesetinstance_id "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND s.m_locator_id=" + m_locator_id
				+ "  AND (length(ma.description) - length(replace(ma.description, '_', '')) < 2) "
				+ " AND ma.description='"+BatchName
				+ "' HAVING SUM(s.qtyonhand) > 0 ");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					qty = rs.getBigDecimal(1).setScale(0, BigDecimal.ROUND_FLOOR);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;
	}
	
	private ArrayList getavailableQtyWithm_attributesetinstance_id(int m_locator_id) {
		Timestamp dateTrx = (Timestamp) dateField.getValue();
		LocalDate onlyDate = dateTrx.toLocalDateTime().toLocalDate();
        String onlyDd = onlyDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
		StringBuffer sql = new StringBuffer("");
		ArrayList attributeset=new ArrayList();
		sql.append("SELECT s.m_attributesetinstance_id,s.M_Product_ID,coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable,ma.description FROM M_StorageOnhand s"
				+ " JOIN m_attributesetinstance ma ON s.m_attributesetinstance_id = ma.m_attributesetinstance_id "
				+ " WHERE  s.m_locator_id=" + m_locator_id
				+ "  AND (length(ma.description) - length(replace(ma.description, '_', '')) < 2) "
				+ " AND split_part(ma.description, '_', 2)='"+onlyDd+"'"
				+ " Group by s.m_attributesetinstance_id,s.M_Product_ID,ma.description "
				+ " having coalesce(sum(s.qtyonhand) ,0)>0");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if((rs.getBigDecimal(2)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));
					line.add(rs.getString(4));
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

	// ====End by Shusmita

}
