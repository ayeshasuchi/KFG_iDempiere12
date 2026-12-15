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

/***********************************************************************
 * 																		*
 * @work- This form use to shipment full / partial for ice cream		*	
 * 		  																*
 * 																		*
 * @author Rifatul Islam Him											*
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       jan 23 , 2013									*
 * @version v 1.0       apr 06 , 2014									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.StringTokenizer;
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
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
//import org.adempiere.webui.editor.WShipmentreverseEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.I_C_InvoiceLine;
import org.compiere.model.MActivity;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCurrency;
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
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MWarehouse;
import org.compiere.model.Query;
import org.sysnova.model.MInOutExt;
import org.sysnova.model.MInOutLineExt;
import org.sysnova.model.X_T_Vat;
import org.sysnova.model.X_T_VatLine;
import org.compiere.model.validation;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.sysnova.webui.factory.SundrySales;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
//import com.sysnova.webui.factory.shipment;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;

public class WFeedShipmentCommonProduct extends SundrySales
		implements IFormController, EventListener, ValueChangeListener
//public class WIcecreamShipment extends ADForm implements EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFeedShipmentCommonProduct.class);
	/** List of all selectors */
	private ArrayList m_SelectList = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<Integer> deleteLineList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Listbox wareHouseField = new Listbox();
	private WNumberEditor Qtyenter = new WNumberEditor();
	private WNumberEditor productQty = new WNumberEditor();
	private Label QtyLabel = new Label("Qty");
	private Label barCodeSearchLabel = new Label("BarCode");
	private Label movementSearchLabel = new Label("Sales Order Document No");

	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label("WareHouse");
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label blank = new Label();
	private Label blank1 = new Label();
	private Label blank2 = new Label();
	private Label blank3 = new Label();
	private Label blank4 = new Label();
	private Label Desc = new Label();
	// private WSearchEditor movementSearch = null;
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectProd1 = new Groupbox();
	Panel allProductPanel = new Panel();
	Panel allProductPanel1 = new Panel();
	private Groupbox grptotalPanel = new Groupbox();
	private Groupbox bpPanel = new Groupbox();
	private Button newOrder = new Button();
	private Button shipment = new Button("Shipment");
	private int AD_Org_ID = 0;
	private int m_Movement_ID = 0;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;
	Trx trx1 = null;
	Trx trx2 = null;
	Trx trx3 = null;
	private ProcessInfo m_pi = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	// String trxName=Trx.createTrxName("ShipRif");
	String trxName = "ShipRif";
	// String trxNamePrint=Trx.createTrxName("IceShipmentPrint");
	String trxNamePrint = "IceShipmentPrint";
	// String trxNamePrintmusok11ka=Trx.createTrxName("IceShipmentPrintmusok11ka");
	String trxNamePrintmusok11ka = "IceShipmentPrintmusok11ka";
	// String trxNamePrintInvoice=Trx.createTrxName("IceShipmentPrintInvoice");
	String trxNamePrintInvoice = "IceShipmentPrintInvoice";
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */

	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int M_Locator_ID = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> shipmentQtyList = new ArrayList<Textbox>();

	private String info = "";
	private Listbox locatorField = new Listbox();
	ArrayList productList = new ArrayList();
	ArrayList totalqty = new ArrayList();
	ArrayList attributeset = new ArrayList();

	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;

	private Label dateLabel = new Label();
	private Label bpLabel = new Label("Customer Name");
	private Label bpLabelname = new Label("");
	private Label dd1Label = new Label("");
	private Label dd2Label = new Label("");
	private Button srcbtn = new Button();
	private Button voidbtn = new Button("Reverse Shipment");
	private WDateEditor dateField = new WDateEditor();
	int statusID = 0;
	boolean isSave = false;
	// String versionNo="Sysnova Information Systems Limited.versionNo -2.0.
	// Rifat-Him 06-04-2014";
	String versionNo = "Sysnova Information Systems Limited.versionNo -1.0. Rifat 23 Mar 2023.";
	int AD_Client_ID = 0;
	int orgID = 0;
	boolean isEntered = false;
	int m_C_BPartner_ID = 0;
	private String description;
	private HashMap summaryMap = new HashMap();
	Grid summaryLayout = GridFactory.newGridLayout();
	Rows summaryRows = summaryLayout.newRows();
	private StatusBarPanel statusBar = new StatusBarPanel();
	private boolean isSalseOrder = false;
	private boolean isShipment = false;

	private Label deleverydateLabel = new Label();
	private WDatetimeEditor deleverdateField = new WDatetimeEditor();
	/////////////////////////////////////////////////////////////

	private Date movementDate = new Date();
	private Button finfShipment = new Button();
	private ArrayList<WDateEditor> enterDateList = new ArrayList<WDateEditor>();
	private ArrayList<Listbox> shiftList = new ArrayList<Listbox>();
	Textbox movementSearch = new Textbox();

	private Label VehicleSearchLabel = new Label("Vehicle No:");
	Textbox VehicleTxt = new Textbox();

	private Label tankcapacityLabel = new Label("Vehicle Capacity");
	private Label tankcapacityvalLabel = new Label("0");

	private Label vehicle_reg_noLabel = new Label("Vehicle Trip Doc");
	private Label vehicle_reg_novalLabel = new Label("--");

	private Label OwnVehicleSearchLabel = new Label("Own Vehicle");
	Checkbox OwnVehiclecb = new Checkbox();

	private Textbox descriptionBox = new Textbox();

	// 2024-07-07
	private Label VtypeLabel = new Label("Vehicle Type");
	private Label RegNoLabel = new Label("Vehicle Reg. No.");
	Textbox RegNoSearch = new Textbox();
	private Listbox VtypeSearch = new Listbox();; // 2024-07-04
	private Label BPlLabel = new Label("Load Unload BP");
//	private WSearchEditor bpSearch = null;
	private Listbox bpSearchField = new Listbox();
	int LoadUnload_ID = 0;
	String Vtype_id = "";

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public WFeedShipmentCommonProduct() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			if (StatusID == 0) {
				// String sms="Don't Login with * Organization";
				// FDialog.warn(m_WindowNo,sms, "Error");
				// return ;

			} else {
				// createSelectionPanel();

			}
			createSelectionPanel();
			// Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Dispose
	 */
	public void dispose() {

	} // dispose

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
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		deleverdateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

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

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);// 11 Aug 09
	} // dynParameter

	private Grid productgrid = new Grid();
	private Grid productgrid1 = new Grid();
	private Label SN = new Label();
	private Label Sel = new Label();
	private Label PVALUE = new Label();
	private Label doclabel = new Label();
	private Label ODRQTY = new Label();
	private Label locatLabel = new Label();
	private Label CNL = new Label();
	private Label lotLabel = new Label();
	private Label lineamt = new Label();
	private Label shihtLabel = new Label();
	private Label AvlQTY = new Label();

	private void shipMentPanel() {

		Sel.setValue("Select Line");
		SN.setValue("Line No");
		PVALUE.setValue("Product");
		ODRQTY.setValue("Order Qty");
		lotLabel.setValue("Delivered Qty");
		lineamt.setValue(" Now shipment Qty");
		AvlQTY.setValue(" Available Qty");
		// pRODUCT lINE WITH All Information

		// topRow = new Row();
		topRow = prows.newRow();

		topRow.appendCellChild(Sel, 1);
		Sel.setStyle("font-weight: bold;color:#666699");
		topRow.appendCellChild(SN, 1);
		SN.setStyle("font-weight: bold;color:#666699");
		topRow.appendCellChild(PVALUE, 5);
		PVALUE.setStyle("font-weight: bold;color:#666699");
		topRow.appendCellChild(AvlQTY, 2);
		AvlQTY.setStyle("font-weight: bold;color:#666699");
		topRow.appendCellChild(ODRQTY, 2);
		ODRQTY.setStyle("font-weight: bold;color:#666699");
		topRow.appendCellChild(lotLabel, 2);
		lotLabel.setStyle("font-weight: bold;color:#666699");
		topRow.appendCellChild(lineamt, 2);
		lineamt.setStyle("font-weight: bold;color:#666699");

	}

	private ArrayList m_selectionList = new ArrayList();
	Checkbox cb = new Checkbox();
	private ArrayList numberBox = new ArrayList();

	private void movementproductDisplay(Vector productLine) {
		topRow = prows.newRow();
		boolean selected = true;
		String title = "";
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		topRow.appendCellChild(cb, 1);

		int lineno = (Integer) productLine.get(0);
		// lineno/=100;
		String line = String.valueOf(lineno);
		topRow.appendCellChild(new Label(line), 1);
		String prod = String.valueOf(productLine.get(1));
		topRow.appendCellChild(new Label(prod), 5);

		int p_ID = (Integer) productLine.get(2);
		BigDecimal aqqty = avala_product(p_ID, ad_warehouse_id);
		aqqty = aqqty.setScale(2, BigDecimal.ROUND_HALF_UP);
		String aqty = String.valueOf(aqqty);
		topRow.appendCellChild(new Label(aqty), 2);

		BigDecimal qqty = (BigDecimal) productLine.get(3);
		qqty = qqty.setScale(5, BigDecimal.ROUND_HALF_UP);
		String qty = String.valueOf(qqty);
		topRow.appendCellChild(new Label(qty), 2);

		BigDecimal dqty = (BigDecimal) productLine.get(4);
		dqty = dqty.setScale(2, BigDecimal.ROUND_HALF_UP);
		String dqtyy = String.valueOf(dqty);
		topRow.appendCellChild(new Label(dqtyy), 2);

		BigDecimal odrqty = qqty.subtract(dqty);
		Qtyenter = new WNumberEditor("barCodeAmt", false, false, true, DisplayType.Quantity, "");
		Qtyenter.addValueChangeListener(this);
		Qtyenter.setValue(odrqty);
		// topRow.appendChild(Qtyenter);
		Qtyenter.setReadWrite(true);
		numberBox.add(Qtyenter);
		topRow.appendCellChild(Qtyenter.getComponent(), 2);

	}

	private void findSalesOrder() {

		// createMainPanel();
		m_SalesQtyList.clear();
		grpSelectProd.getChildren().clear();
		grpSelectProd1.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (prows1 != null)
			prows1.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		allProductPanel1.getChildren().clear();
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:96%; width:99%;  position:absolute;  overflow:auto");
		grpSelectProd.appendChild(allProductPanel);
		shipMentPanel();
		m_selectionList.clear();
		numberBox.clear();
		enterDateList.clear();
		shiftList.clear();
		m_SelectList.clear();
		shipmentQtyList.clear();
		data.clear();
		productList.clear();
		productdata = new ArrayList();
		productdata.clear();
		productList = getProductForShipment();
		boolean conf = false;

		// ====================org and warehouse
		c_order_ID();
		AD_Org_ID = 0;
		ad_warehouse_id = 0;

		if (c_order_ID > 0) {
			MOrder order = new MOrder(Env.getCtx(), c_order_ID, null);
			AD_Org_ID = order.getAD_Org_ID();
			ad_warehouse_id = order.getM_Warehouse_ID();

			orgField.setValue(AD_Org_ID);
			wareHouseField.removeAllItems();
			KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
			for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
				wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			}

			for (int l = 0; l < wareHouseField.getItemCount(); l++) {
				ListItem listitem = wareHouseField.getItemAtIndex(l);
				KeyNamePair compare = (KeyNamePair) listitem.getValue();

				if (compare.getKey() == ad_warehouse_id) {
					wareHouseField.setSelectedIndex(l);
					break;
				}
			}
			descriptionBox.setValue("");
			if (order.getDescription() != null) {
				descriptionBox.setValue(order.getDescription());
			}
		}
		// =======================

		for (int i = 0; i < productList.size(); i++) {
			conf = true;
			Vector productLine = (Vector) productList.get(i);
			//// System.out.println(productLine);
			movementproductDisplay(productLine);

		}
		if (conf == false) {
			totValueLabel.setValue("0.00");
			taxValueLabel.setValue("0.00");
			gndtotValueLabel.setValue("0.00");
			bpLabelname.setValue("");
			FDialog.error(m_WindowNo, form, "Error", "No Completed Sales Order Found ");
		} else {

			Vector productLine = (Vector) productList.get(0);

			String bpname = String.valueOf(productLine.get(9));
			bpLabelname.setValue(bpname);

		}

	}

	ArrayList data = new ArrayList();
	String documentno = "";

	public ArrayList getProductForShipment() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1 = "";
		documentno = movementSearch.getValue();
		BigDecimal zero = Env.ZERO;
		sql = new StringBuffer("");
		sql.append("select "
				+ "	ml.line,(p.value||'-'||p.name) as prod ,p.m_product_ID,ml.qtyordered,ml.qtydelivered,ml.linenetamt,ml.line,"
				+ "m.totallines,m.grandtotal,bp.name,bp.c_bpartner_ID,ml.c_orderline_ID,ml.priceactual " + " from "
				+ " c_order m " + " JOIN c_orderline ml ON (m.c_order_ID=ml.c_order_ID) "
				+ " JOIN m_product p ON (ml.m_product_ID=p.m_product_ID)"
				+ " JOIN c_bpartner bp ON ( bp.c_bpartner_ID=m.c_bpartner_ID)  " + "  where " + "	m.AD_Client_ID= "
				+ AD_Client_ID + " and m.Processed = 'Y' and m.docstatus='CO' and m.issotrx='Y'"
				+ " and ml.qtyordered>ml.qtydelivered" + "  and  ml.isActive='Y' AND UPPER(m.documentno)='" + documentno
				+ "' " + " order by line" + "");

		//// System.out.println("getProductinfo
		//// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();

				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getInt(3));
				line.add(rs.getBigDecimal(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getBigDecimal(6));
				line.add(0);
				line.add(rs.getBigDecimal(8));
				line.add(rs.getBigDecimal(9));
				line.add(rs.getString(10));
				line.add(rs.getInt(11));
				line.add(rs.getInt(12));
				line.add(rs.getBigDecimal(13));
				//// System.out.println("order Product----------------------"+line);
				data.add(line);
			}
			// rs.close();
			// pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;

	}

	Rows prows = productgrid.newRows();
	Rows prows1 = productgrid1.newRows();
	Row topRow = null;
	Row topRow1 = null;
	String tooltiptextvoid = "Enter movement Document number & Void Here.";

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Cost Center");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText("Shipment Date");
		deleverydateLabel.setText(Msg.getMsg(Env.getCtx(), "Departure Date,Time"));
		String AD_Role_Name = Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color: #faeaea");

		row1.appendCellChild(movementSearchLabel, 2);
		row1.appendCellChild(movementSearch, 3);
		ZKUpdateUtil.setWidth(movementSearch, "100%");
		movementSearchLabel.setStyle("font-weight: bold");

		String tooltiptext = "Enter Sales order Document number & Press Here.";
		srcbtn.setTooltiptext(tooltiptext);
		srcbtn.setStyle("height: 30px; width:100px ");
		srcbtn.setImage(ThemeManager.getThemeResource("images/Find24.png"));
		row1.appendCellChild(srcbtn, 2);
		srcbtn.setVisible(true);
		srcbtn.addEventListener(Events.ON_CLICK, this);

		row1.appendCellChild(new Label(), 9);

		row1 = rows.newRow();
		row1.setStyle("background-color: #f4f7ff");

		row1.appendCellChild(bpLabel, 1);
		row1.appendCellChild(bpLabelname, 3);
		ZKUpdateUtil.setWidth(bpLabelname, "100%");

		orgField.setReadWrite(false);
		// orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		// wareHouse
		// KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + 0);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select = 0;
		int wareHouseId = 0;
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair[i].getKey() != -1) {
				wareHouseId = wareHouseKeyNamePair[i].getKey();
				if (loginWarHouse == wareHouseId) {
					ad_warehouse_id = wareHouseId;
					select = i;
				}
			}

		}
		if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length > 1) {
			wareHouseField.setSelectedIndex(select);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel, 1);
		row1.appendCellChild(wareHouseField, 3);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(wareHouseField, "100%");

		// dateField.addValueChangeListener(this);
		row1.appendCellChild(dateLabel, 1);
		row1.appendCellChild(dateField.getComponent(), 3);

		row1 = rows.newRow();
		row1.setStyle("background-color: #eaf0ff");
		// 2024-07-06 shanzida
		KeyNamePair[] VtypeKeyNamePair = getTransportMode();
		VtypeSearch.setRows(1);
		VtypeSearch.setMold("select");

		for (int i = 0; i < VtypeKeyNamePair.length; i++) {
			VtypeSearch.appendItem(VtypeKeyNamePair[i].getName(), VtypeKeyNamePair[i]);
		}

		row1.appendCellChild(VtypeLabel, 1);
		row1.appendCellChild(VtypeSearch, 3);
		// VtypeLabel.setStyle("font-weight:bold;");
		// VtypeSearch.setEnabled(false);
		VtypeSearch.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(VtypeSearch, "100%");

		// RegNoLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(RegNoLabel, 1);
		row1.appendCellChild(RegNoSearch, 3);
		ZKUpdateUtil.setWidth(RegNoSearch, "100%");

		// BPlLabel.setStyle("font-weight:bold;");
//	row1.appendCellChild(BPlLabel,1);
//	row1.appendCellChild(bpSearch.getComponent(),2);
		// 2024-07-06
		// 2024-09-23
		KeyNamePair[] bpSearchKeyNamePair = getLoadUnloadBP_ID();
		bpSearchField.setRows(1);
		bpSearchField.setMold("select");

		for (int i = 0; i < bpSearchKeyNamePair.length; i++) {
			bpSearchField.appendItem(bpSearchKeyNamePair[i].getName(), bpSearchKeyNamePair[i]);
		}

		row1.appendCellChild(BPlLabel, 1);
		row1.appendCellChild(bpSearchField, 3);
		// BPlLabel.setStyle("font-weight:bold;");
		bpSearchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(bpSearchField, "100%");
		// 2024-09-23

		row1.appendCellChild(new Label(), 4);

		row1 = rows.newRow();
		row1.setStyle("background-color: #f4f7ff");

		Label Desc = new Label();
		Desc.setValue("Description");
		// Desc.setStyle("");
		row1.appendCellChild(Desc, 1);
		descriptionBox.setMultiline(true);
		row1.appendCellChild(descriptionBox, 15);
		// Desc.setStyle("font-weight:bold;");
		descriptionBox.setStyle("width:100%;height:100%;left:0%");

		// row1.appendCellChild(OwnVehicleSearchLabel,);
		OwnVehiclecb.setText("Own Vehicle");
		// row1.appendCellChild(OwnVehiclecb,2);
		OwnVehiclecb.addActionListener(this);

		/*
		 * row1 = rows.newRow(); row1.appendCellChild(VehicleSearchLabel,2);
		 * row1.appendCellChild(VehicleTxt,3); VehicleTxt.setStyle("font-weight: bold");
		 * VehicleTxt.addEventListener(Events.ON_CHANGE, this);
		 * 
		 * row1.appendCellChild(vehicle_reg_noLabel,2);
		 * row1.appendCellChild(vehicle_reg_novalLabel,3);
		 * 
		 * row1.appendCellChild(tankcapacityLabel,2);
		 * row1.appendCellChild(tankcapacityvalLabel,2);
		 * 
		 * row1 = rows.newRow(); row1.appendCellChild(bpLabel,3);
		 * row1.appendCellChild(bpLabelname,5);
		 */
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// barCodeSearchLabel

		grpSelectionPanel.appendChild(selectionPanel);
		// grandtotDisplay();
		grandtotDisplay();
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " + "WHERE  AD_Org_ID=" + orgId
				+ " and isactive ='Y' " + " ORDER BY Value";

		////// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses
		// 2024-07-07 added by Shanzida

	private KeyNamePair[] getTransportMode() {
		// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		ArrayList data = new ArrayList();
		String sql = "Select rl.ad_ref_list_ID,rl.value " + " from AD_Reference r "
				+ " join ad_ref_list rl on (rl.ad_reference_id = r.ad_reference_id) "
				+ "  where r.name='Transport_Mode' ";
		System.out.println("TransportModeSql sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("TransportModeSQL=" + sql.toString());
		return DB.getKeyNamePairs(sql, true);
	}

	// 2024-07-07
	// 2024-09-23
	private KeyNamePair[] getLoadUnloadBP_ID() {
		String sql = "" + "select distinct tl.c_bpartner_id,cb.value||'-'||cb.name bp " + "from t_loadunload tl  "
				+ "join c_bpartner cb on (tl.c_bpartner_id=cb.c_bpartner_id) "
				+ "WHERE tl.isactive ='Y' and cb.isactive ='Y' " + " and  tl.ad_client_id=" + AD_Client_ID
				+ " ORDER BY bp";

		return DB.getKeyNamePairs(sql, true);
	} // getLoadUnloadBP

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
	private void createMainPanel() {

		form.getChildren().clear();

		m_SelectList.clear();//
		m_productList.clear();

		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);
		// form.setTooltiptext("www.sysnova.com");

		grpSelectProd.setStyle("height:65%; width:100%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);

		voidbtn.setTooltiptext(tooltiptextvoid);
		voidbtn.setStyle("height: 33px; width:200px; position:absolute");
		// voidbtn.setImage("/images/mProcess.png");
		voidbtn.setImage(ThemeManager.getThemeResource("mProcess.png"));
		validation valid = new validation();
		Boolean isrevresrs = valid.validate("CO");
		if (isrevresrs) {
			// voidbtn.setVisible(true);
			// voidbtn.setEnabled(true);
		} else {
			// voidbtn.setVisible(false);
			// voidbtn.setEnabled(false);
		}
		voidbtn.setVisible(false);

		voidbtn.addEventListener(Events.ON_CLICK, this);
		grptotalPanel.setStyle(" width:28%;  position:absolute; right:1%; overflow:auto");
		// form.appendChild(grptotalPanel);

		confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
		confirmPanel.appendChild(voidbtn);
		// form.setBorder("normal");
		Grid parameterLayout1 = GridFactory.newGridLayout();
		parameterPanel.setVisible(true);
		parameterLayout1.setHeight("100%");
		parameterLayout1.setHeight("100%");
		confirmPanel.appendChild(parameterLayout1);
		parameterLayout1.setVisible(true);
		Rows rows = parameterLayout1.newRows();
		Row row1 = rows.newRow();
		grpSelectProd.getChildren().clear();
		grpSelectProd1.getChildren().clear();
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
	} // createMainPanel

	/*
	 * Display Grand total with out value
	 * 
	 * 
	 */
	private Label totLabel = new Label();
	private Label gndtotLabel = new Label();
	private Label frightLabel = new Label();
	private Label taxLabel = new Label();
	private Label totValueLabel = new Label();
	private Label gndValueLabel = new Label();
	private Label gndtotValueLabel = new Label();
	private Label taxValueLabel = new Label();
	private Label lLabel = new Label();

	private void grandtotDisplay() {

		grptotalPanel.getChildren().clear();
		Rows rows = null;
		Row row1 = null;
		// Grid grptotalPanelLayout = new Grid();
		Grid grptotalPanelLayout = GridFactory.newGridLayout();
		grptotalPanel.appendChild(grptotalPanelLayout);
		rows = grptotalPanelLayout.newRows();
		row1 = rows.newRow();

		totLabel.setValue("Sub Total");
		totLabel.setStyle("font-size: 12px;color:#666699;font-weight: bold;");
		row1.setStyle("background: white");
		row1.appendChild(totLabel);
		totValueLabel.setValue("0.00");
		totValueLabel.setStyle("font-size: 18px");
		row1.appendChild(totValueLabel.rightAlign());

		row1 = rows.newRow();
		taxLabel.setValue("Total Tax");
		taxLabel.setStyle("font-size: 12px;color:#666699;font-weight: bold;");
		row1.setStyle("background: white");
		row1.appendChild(taxLabel);
		taxValueLabel.setValue("0.00");
		taxValueLabel.setStyle("font-size: 18px");
		row1.appendChild(taxValueLabel.rightAlign());

		row1 = rows.newRow();
		gndtotLabel.setValue("Grand Total");
		gndtotLabel.setStyle("font-size: 12px;color:#666699;font-weight: bold;");
		row1.setStyle("background: white");
		row1.appendChild(gndtotLabel);
		gndtotValueLabel.setValue("0.00");
		gndtotValueLabel.setStyle("font-size: 18px");// ;color:#666699;font-weight: bold;
		row1.appendChild(gndtotValueLabel.rightAlign());

	}

	int Vehicle_Trip_id = 0;

	private int getVehicleInfo(String docNo) {
		vehicle_reg_novalLabel.setValue("--");
		tankcapacityvalLabel.setValue("--");
		Vehicle_Trip_id = 0;

		String sql = null;
		int C_Order_ID = 0;
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = "  SELECT vehiclecapacity,t.value,t.Vehicle_Trip_id from Vehicle_Trip t"
				+ " Join Vehicle_info v on (v.Vehicle_info_id=t.Vehicle_info_id)" + " where process='N' and v.value='"
				+ docNo + "'";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				tankcapacityvalLabel.setValue("" + rs.getBigDecimal(1) + " Lt");
				vehicle_reg_novalLabel.setValue("" + rs.getString(2));
				Vehicle_Trip_id = rs.getInt(3);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return C_Order_ID;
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
		if (source instanceof Checkbox) {
			// confirmPanel.setEnabled("Ok", true);
			cmd_selectLine(source);

		} // JCheckBox or JRadioButton
		else if (source == wareHouseField) {
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;
			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			// clearAll();
			findSalesOrder();
		}
		// 2024-07-06 shanzida
		else if (source == VtypeSearch) {
			ListItem listVtype = VtypeSearch.getSelectedItem();
			KeyNamePair VtypeFieldKeyNamePair = null;
			Object VtypeFieldvalue = null;
			if (listVtype != null) {
				VtypeFieldKeyNamePair = (KeyNamePair) listVtype.getValue();
				VtypeFieldvalue = VtypeFieldKeyNamePair.getKey();
				Vtype_id = String.valueOf(VtypeFieldKeyNamePair + ""); // Integer.valueOf(VtypeFieldvalue+"").intValue();
				System.out.println(Vtype_id);

			}
		}
		// 2024-07-06
		// 2024-09-23
		else if (source == bpSearchField) {
			ListItem listbpSearchField = bpSearchField.getSelectedItem();
			KeyNamePair bpSearchFieldKeyNamePair = null;
			Object bpSearchFieldvalue = null;
			if (listbpSearchField != null) {
				bpSearchFieldKeyNamePair = (KeyNamePair) listbpSearchField.getValue();
				bpSearchFieldvalue = bpSearchFieldKeyNamePair.getKey();
				LoadUnload_ID = Integer.valueOf(bpSearchFieldvalue + "").intValue();
				System.out.println(LoadUnload_ID);

			}
		}
		// 2024-09-23

		// OK
		else if (source == srcbtn) {
			findSalesOrder();
		} else if (source == VehicleTxt) {

			String docNo = VehicleTxt.getValue();
			getVehicleInfo(docNo);
		} else if (source == voidbtn) {
			// boolean ask=FDialog.ask(m_WindowNo, form, "Confirm Delete. Document no:
			// "+documentno);
			// WShipmentreverseEditor WShipmentreverseEditor1 =new
			// WShipmentreverseEditor(m_mWindow,m_WindowNo,AD_Org_ID);

		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (productList.size() != 0)
				shipment_isCheck();
			else {
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
			}

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			//// System.out.println("AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing
			//// ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing
			//// ELSEAnyThing ELSEAnyThing ELSE");

			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	}

	int p_M_InOut_ID = 0;
	int p_M_PriceList_ID = 0;
	HashMap totMap = new HashMap();
	int p_C_Invoice_ID = 0;

	private Boolean check_avala_product(int m_pro_ID, BigDecimal qty) {

		// MProduct bproduct=new MProduct(Env.getCtx(),m_product,null);
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		Boolean is_Ok = false;
		// attributeset
		sql = new StringBuffer("");
		/*
		 * sql.append("SELECT " + "coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
		 * "FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)"
		 * +
		 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
		 * + "WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID
		 * + " AND s.M_Product_ID =" + m_pro_ID + // " AND l.m_warehouse_id="
		 * +loginWarHouse + " AND l.m_warehouse_id=" + ad_warehouse_id +
		 * " and asi.M_AttributeSetInstance_ID!=0" + "  and s.qtyonhand>0 " +
		 * " AND l.isintransit = 'N' " + " group by asi.guaranteedate " + // " having
		 * sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else // s.qtyonhand
		 * end,0)) > 0" + " order by asi.guaranteedate");
		 * 
		 * sql.
		 * append(" SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable   FROM  M_Storage s"
		 * + " JOIN M_Locator l ON (l.M_Locator_ID=s.M_Locator_ID)  " +
		 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
		 * + " join m_product mp on (s.m_product_id=mp.m_product_id)" +
		 * " WHERE  s.AD_Client_ID= "+AD_Client_ID + " AND s.AD_Org_ID= "+AD_Org_ID +
		 * " and mp.ref_m_product_id = "+m_pro_ID +
		 * " AND l.m_warehouse_id= "+ad_warehouse_id +
		 * " AND l.isintransit = 'N' and asi.M_AttributeSetInstance_ID!=0  and s.qtyonhand>=0 "
		 * );
		 */
		sql.append("SELECT\n" + "    coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable\n" + " FROM\n"
				+ "    M_StorageOnhand s\n" + " WHERE\n" + "    s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID= "
				+ AD_Org_ID + "\n"
				+ "    AND s.m_locator_id in(select m_locator_id from m_locator l where l.m_warehouse_id = "
				+ ad_warehouse_id + " AND l.isintransit = 'N')\n"
				+ "    and s.m_product_id in(select m_product_id from m_product p where p.m_product_id=" + m_pro_ID
				+ " OR p.ref_m_product_id = " + m_pro_ID + ")\n"
				+ "    and s.M_AttributeSetInstance_ID > 0 and s.qtyonhand != 0 ");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty = Env.ZERO;
			while (rs.next()) {
				cQty = cQty.add(rs.getBigDecimal(1));

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// return cQty;

		if ((cQty.compareTo(Env.ZERO) == 1) || (cQty.compareTo(qty) > -1)) {
			if (qty.compareTo(cQty) != 1)
				is_Ok = true;
		}
		if (!is_Ok) {
			MProduct bproduct = new MProduct(Env.getCtx(), m_pro_ID, null);
			FDialog.error(m_WindowNo, form, "Error", "Product code:" + bproduct.getValue()
					+ "<br> not Available in inventory.<br> Shortage Qty: " + qty.subtract(cQty));
		}
		return is_Ok;

	}

	private Boolean product_AttributeIns_ID(int M_Product_ID, String get_TrxName) {

		attributeset.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		documentno = movementSearch.getValue();
		BigDecimal zero = Env.ZERO;
		sql = new StringBuffer("");
		/*
		 * sql.
		 * append("SELECT s.M_Product_ID,s.M_Locator_ID,asi.M_AttributeSetInstance_ID, "
		 * + " coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
		 * " FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)"
		 * +
		 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
		 * + " WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID
		 * + " AND s.M_Product_ID IN ( " + productID + // " ) AND l.m_warehouse_id="
		 * +loginWarHouse + " ) AND l.m_warehouse_id=" + ad_warehouse_id +
		 * " and asi.M_AttributeSetInstance_ID!=0" + " and s.qtyonhand>0 " +
		 * " AND l.isintransit = 'N' " +
		 * " group by s.M_Product_ID,s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate "
		 * + " order by s.M_Product_ID,asi.guaranteedate");
		 * 
		 * sql.
		 * append("  SELECT s.m_product_id,s.M_AttributeSetInstance_ID,s.M_Locator_ID,coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable   FROM  M_Storage s"
		 * + " JOIN M_Locator l ON (l.M_Locator_ID=s.M_Locator_ID)  " +
		 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
		 * + " join m_product mp on (s.m_product_id=mp.m_product_id) " +
		 * " WHERE  s.AD_Client_ID= "+AD_Client_ID + " AND s.AD_Org_ID= "+AD_Org_ID +
		 * " and mp.ref_m_product_id = "+M_Product_ID +
		 * " AND l.m_warehouse_id="+ad_warehouse_id +
		 * " AND l.isintransit = 'N' and asi.M_AttributeSetInstance_ID!=0  and s.qtyonhand>0  "
		 * +
		 * " group by s.m_product_id,s.M_AttributeSetInstance_ID,asi.guaranteedate,s.M_Locator_ID  order by asi.guaranteedate "
		 * );
		 */

		sql.append("select\n"
				+ "    s.m_product_id,s.M_AttributeSetInstance_ID,s.M_Locator_ID,coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable,\n"
				+ "    (select guaranteedate from M_AttributeSetInstance att where att.M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID) as guaranteedate\n"
				+ " FROM  \n" + "    M_StorageOnhand s\n" + " WHERE\n" + "    s.AD_Client_ID= " + AD_Client_ID
				+ " AND s.AD_Org_ID= " + AD_Org_ID + "\n"
				+ "    AND s.m_locator_id in(select m_locator_id from m_locator l where l.m_warehouse_id = "
				+ ad_warehouse_id + " AND l.isintransit = 'N')\n"
				+ "    and s.m_product_id in(select m_product_id from m_product p where p.m_product_id=" + M_Product_ID
				+ " OR p.ref_m_product_id = " + M_Product_ID + ")\n"
				+ "    and s.M_AttributeSetInstance_ID > 0 and s.qtyonhand != 0\n"
				+ " group by s.M_Locator_ID, s.m_product_id,s.M_AttributeSetInstance_ID\n" + " order by guaranteedate");

		//// System.out.println("getProductinfo
		//// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if ((rs.getBigDecimal(2)).compareTo(Env.ZERO) == 1) {
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getInt(3));
					line.add(rs.getBigDecimal(4));

					//// System.out.println("order Product----------------------"+line);
					attributeset.add(line);
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return true;

	}

	/**
	 * Rifat added for finding depot wise next doc number Aug 30 2014
	 */
	int C_DocType_ID = 0;

	private void findC_DocType_ID() {

		C_DocType_ID = 0;
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("  select  C_DocType_ID from C_DocType"
				+ " where gl_category_ID=1000005 and docbasetype='MMS' and issotrx='Y' and isactive='Y'"
				+ " and AD_client_ID=" + AD_Client_ID + " and AD_Org_ID=" + AD_Org_ID);

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				C_DocType_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
	}
	// end rifat

	private void shipment_isCheck() {

		/**
		 * Rifat added for requesting MR.Nasir for shipment date Date 25 sep 2014
		 */
		Timestamp shipDateTrx = (Timestamp) deleverdateField.getValue();
		if (shipDateTrx == null) {
			FDialog.error(m_WindowNo, form, "Error", "Provide Shipment date");
			isEntered = false;// 29 July 09
			return;
		}
		// end Rifat
		String isPeriodOpen = isPeriodOpen();
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered = false;
			return;
		}

		C_DocType_ID = 0;
		C_DocType_ID = 1000011;
		// findC_DocType_ID();
		if (C_DocType_ID < 1) {
			FDialog.error(m_WindowNo, form, "Error",
					" No Musok11Ka Shipment Doctype found for this Organization.<br> Contact with System Admin/IT");
			return;
		}
		Vector productLine = (Vector) productList.get(0);
		int c_BPartner_ID = (Integer) productLine.get(10);
		if (c_order_ID() == 0) {
			FDialog.error(m_WindowNo, form, "Error", "No order Document found.");
			isEntered = false;
			return;
		}

		// ====== Shipment and invoice date must be greater or equal to sales order date
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		MOrder mOrder = new MOrder(Env.getCtx(), c_order_ID, get_TrxName());// added 080713 for activity--By
		Timestamp orderDate = mOrder.getDateOrdered();
		orderDate = Util.removeTime(orderDate);
		DateTrx = Util.removeTime(DateTrx);

		if (DateTrx.before(orderDate)) {
			FDialog.error(m_WindowNo, form, "Error",
					"Shipment and Invoice date must be greater or equal to Sales Order date.");
			isEntered = false;
			return;
		}

		// =======================

		// BigDecimal totalShimpmentAmt = Env.ZERO; // shyamal
		HashMap prodtotalQtymap = new HashMap();
		for (int i = 0; i < productList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector ProductLine = (Vector) productList.get(i);
				int lineNO = (Integer) ProductLine.get(0);
				int pid = (Integer) ProductLine.get(2);
				Boolean isfound = false;
				BigDecimal shimpmentAmt = Env.ZERO;// Shohorab
				if (prodtotalQtymap.containsKey("" + pid)) {
					String qtyStr = (String) prodtotalQtymap.get("" + pid);
					BigDecimal qtySum = new BigDecimal(qtyStr);
					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					BigDecimal shipqty = (BigDecimal) movQty.getValue();
					/**
					 * Date 10may2016 Added Rifat for ignore dicountline during Actual rate
					 * calculation
					 */
					// if (lineNO < 9000000)
					// shimpmentAmt = (getActualRate(c_order_ID, pid)).multiply(shipqty);
					// totalShimpmentAmt = totalShimpmentAmt.add(shimpmentAmt);
					// end Rifat
					shipqty = shipqty.add(qtySum);
					prodtotalQtymap.put("" + pid, "" + shipqty);
				} else {
					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					BigDecimal shipqty = (BigDecimal) movQty.getValue();
					/**
					 * Date 10may2016 Added Rifat for ignore dicountline during Actual rate
					 * calculation
					 */
					// if (lineNO < 9000000)
					// shimpmentAmt = (getActualRate(c_order_ID, pid)).multiply(shipqty);
					// totalShimpmentAmt = totalShimpmentAmt.add(shimpmentAmt);
					// end Rifat
					prodtotalQtymap.put("" + pid, "" + shipqty);
				}
			}
		}
		/**
		 * Date 10may2016 Added Shyamal for ignore dicountline during Actual rate
		 * calculation
		 */
		Date dateShipment = (Date) dateField.getValue();
		DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		String dateMovement = sdf.format(dateShipment);

		if (c_order_ID() > 0) {
			// BigDecimal partnersaleslimit=partnerSalesLimit(c_order_ID,dateMovement);

			// if(totalShimpmentAmt.compareTo(partnersaleslimit)==1){
			// FDialog.error(m_WindowNo, form, "Msg: ", "Partner maximum limit Tk.
			// "+partnersaleslimit+" is not enough to complete this transaction.");
			// isEntered=false;
			// return ;
		}
		// }// end Shyamal

		if (prodtotalQtymap != null && prodtotalQtymap.size() > 0) {
			// boolean isDiscount = false;
			// String sql = select 1 from c_orderline where c_order_id = c_order_ID and line
			// >= 9000000 //If discount line exists for this order.
			Iterator iterator = prodtotalQtymap.keySet().iterator();
			while (iterator.hasNext()) {
				String prdctid_str = (String) iterator.next();
				String qty_str = (String) prodtotalQtymap.get(prdctid_str);
				int prdctid = Integer.parseInt(prdctid_str);
				BigDecimal shipqty = new BigDecimal(qty_str);

				// Shyamal
				// BigDecimal shimpmentAmt = (getActualRate(c_order_ID,
				// prdctid)).multiply(shipqty);
				// totalShimpmentAmt = totalShimpmentAmt.add(shimpmentAmt);
				// end Shyamal
				boolean is_avl = check_avala_product(prdctid, shipqty);
				MProduct bproduct = new MProduct(Env.getCtx(), prdctid, null);
				if (is_avl == false) {
					isEntered = false;
					return;
				}

			} // while
		} // if
		for (int i = 0; i < productList.size(); i++) {
			Vector ProductLine = (Vector) productList.get(i);

			if (isSelectionSelected(m_selectionList.get(i))) {
				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				BigDecimal shipqty = (BigDecimal) movQty.getValue();
				if (!(shipqty.compareTo(Env.ZERO) == 1)) {
					FDialog.error(m_WindowNo, form, "Error", "Shipment Qty Must be Grater Then Zero.<br>Product :  "
							+ String.valueOf(ProductLine.get(1)));
					return;
				}
				BigDecimal ordqty = (BigDecimal) ProductLine.get(3);
				BigDecimal alrshipqty = (BigDecimal) ProductLine.get(4);
				ordqty = ordqty.subtract(alrshipqty);
				if (shipqty.compareTo(ordqty) == 1) {
					FDialog.error(m_WindowNo, form, "Error",
							"Shipment Qty Must be less Than or Equal (Order Qty-Delivered Qty).<br>Product :  "
									+ String.valueOf(ProductLine.get(1)));
					return;
				}
			}
		}

		if (productList.size() != 0) {
			//// System.out.println("");
			Vector ProductLine1 = (Vector) productList.get(0);
			documentno = movementSearch.getValue();
			BigDecimal totalQty = Env.ZERO;
			String givenProductList_msg = "<br><b><font size=2>Confirm Request Qty.</font></b><br><table border='1'>"
					+ "<tr BGCOLOR='#FFFF00'><td><font size=1> " + "Document No:"
					+ "</font></td><td colspan=2><font size=1>" + documentno + "</font></td></tr>"
					+ "<tr BGCOLOR='#FFFF00'><td><font size=1> " + "Customer:"
					+ "</font></td><td colspan=2><font size=1>" + String.valueOf(ProductLine1.get(9))
					+ "</font></td></tr>"
					+ "<tr tr BGCOLOR='#87AFC7'><td><font size=1>Product Code</font></td><td><font size=1>ProductName</font></td><td><font size=1>Qty</font></td></tr>";
			try {
				for (int i = 0; i < productList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
						BigDecimal shipqty = (BigDecimal) movQty.getValue();

						Vector ProductLine = (Vector) productList.get(i);
						String string = String.valueOf(ProductLine.get(1));
						String[] parts = string.split("-");
						String part1 = parts[0];
						String part2 = parts[1];
						totalQty = totalQty.add(shipqty);
						givenProductList_msg = givenProductList_msg + "<tr><td><font size=-2>" + part1
								+ "</font></td><td><font size=-2>" + part2 + "</font></td><td><font size=-2>" + shipqty
								+ "</font></td></tr>";

					}
				}
				givenProductList_msg = givenProductList_msg
						+ "<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"
						+ totalQty + "</font></td></tr>";
				givenProductList_msg = givenProductList_msg + "</table>";
			} catch (Exception e11) {
				e11.printStackTrace();
				//// System.out.println("e11"+e11.getMessage());
			}

			if (totalQty.compareTo(Env.ZERO) != 1) {
				FDialog.error(m_WindowNo, form, "Error", "Total Qty zero not allow .");
				return;
			}

			try {
				FDialog.ask(m_WindowNo, form, "Confirm Qty", "" + givenProductList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								complete_movelent();
							} catch (Exception e) {
								// TODO: handle exception
							}
						}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
		}

	}

	/*
	 * 
	 */
	int c_order_ID = 0;

	private int c_order_ID() {

		c_order_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("select C_order_ID from  C_order where documentno='" + documentno + "' and docstatus='CO'" + "");

		//// System.out.println("getProductinfo
		//// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				c_order_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}

		return c_order_ID;

	}

	public int findMosok11() {

		int tax_ID = 0;

		StringBuffer sql = new StringBuffer("");
		sql.append("select C_tax_ID from C_tax where name like '%VAT-11%' and isactive='Y' ");
		////// System.out.println("isLineCreated sql::"+sql.toString());
		// log.fine("isLineCreated SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				tax_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return tax_ID;

	}

	public BigDecimal findMosok11rate() {

		BigDecimal rate = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		sql.append("select rate from C_tax where name like '%VAT-11%' and isactive='Y' ");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				rate = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return rate;

	}

	public BigDecimal findVATrate(int m_Product_ID) {

		BigDecimal rate = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"select coalesce(VATRate,0) from M_product where m_Product_ID=" + m_Product_ID + " and isactive='Y' ");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				rate = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return rate;

	}

	public BigDecimal findSDrate(int m_Product_ID) {

		BigDecimal rate = Env.ZERO;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"select coalesce(SDRate,0) from M_product where m_Product_ID=" + m_Product_ID + " and isactive='Y' ");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				rate = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return rate;

	}

	public int findM_PriceList() {

		int PriceList_ID = 0;

		StringBuffer sql = new StringBuffer("");
		sql.append(" select M_PriceList_ID from M_PriceList where name='KaziFoods VAT-11' and isactive='Y'");
		////// System.out.println("isLineCreated sql::"+sql.toString());
		// log.fine("isLineCreated SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				PriceList_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return PriceList_ID;

	}

	public int findM_PriceList_Version(Timestamp date, int M_PriceList_ID) {

		int PriceList_Version_ID = 0;
		// Date dd1=date;
		StringBuffer sql = new StringBuffer("");
		sql.append(
				" SELECT plv.M_PriceList_Version_ID,plv.ValidFrom FROM M_PriceList pl,C_Currency c,M_PriceList_Version plv "
						+ " WHERE pl.C_Currency_ID=c.C_Currency_ID AND pl.M_PriceList_ID=plv.M_PriceList_ID"
						+ " AND pl.M_PriceList_ID=" + M_PriceList_ID + " and plv.isactive='Y' and plv.ValidFrom <= '"
						+ date + "'  ORDER BY plv.ValidFrom DESC");
		////// System.out.println("isLineCreated sql::"+sql.toString());
		// log.fine("isLineCreated SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				PriceList_Version_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return PriceList_Version_ID;

	}

	String mInoutDocNo_str = "";
	ArrayList moveline = new ArrayList();
	ArrayList discountData = new ArrayList();

	private int findDrShipment(int c_order_ID) {
		int m_inout_id = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append(" select m_inout_Id from m_inout where c_order_id=" + c_order_ID + " and docstatus in ('IN','DR')");
		////// System.out.println("isLineCreated sql::"+sql.toString());
		// log.fine("isLineCreated SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_inout_id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return m_inout_id;
	}

	private int findreferenceProduct_ID(int m_Product_ID) {
		int referenceProduct_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append(" select coalesce(ref_m_product_id, m_product_id) from m_product mp where m_product_id ="
				+ m_Product_ID);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				referenceProduct_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return referenceProduct_ID;
	}

	private int findInvoice(int c_order_ID) {
		int C_Invoice_Id = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append(" select C_Invoice_Id from C_Invoice where c_order_id=" + c_order_ID + " and docstatus in ('CO')");
		////// System.out.println("isLineCreated sql::"+sql.toString());
		// log.fine("isLineCreated SQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				C_Invoice_Id = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return C_Invoice_Id;
	}

	private void complete_movelent() {

		int client_ID = getClientId(AD_Org_ID);
		/**
		 * Rifat added for musok 11 Ka 07 sep 2014
		 */
		boolean isexpsales = false;
		MOrder order = new MOrder(Env.getCtx(), c_order_ID, null);
		if (order.getC_BPartner().getC_BP_Group().getName().compareTo("Export Sales") == 0
				|| order.getC_BPartner().getC_BP_Group_ID() == 0) {
			// isexpsales=true;
		}
		if (order.getC_Activity_ID() == 1000042) {// 1000042=Branded Egg
			// isexpsales=true;// whens sales branded egg then vat will be calculated with
			// zero value.
		}
		MOrg org1 = new MOrg(Env.getCtx(), order.getAD_Org_ID(), null);
		if (org1.getName().startsWith("Slaughtering Plant")) {
			// isexpsales=true;// whens sales from slautering house (by product) then vat
			// will be calculated with zero value.
		}

		Boolean isMusok = false;
		Timestamp DateTrx1 = (Timestamp) dateField.getValue();
		Timestamp ts2 = Timestamp.valueOf("2014-08-31 00:00:00");
		if (DateTrx1.compareTo(ts2) == 1) {
			// isMusok=true;

		} // end Rifat
		Vector productLine = (Vector) productList.get(0);
		int c_BPartner_ID = (Integer) productLine.get(10);
		MBPartner BPartner = new MBPartner(Env.getCtx(), c_BPartner_ID, null);
		if (BPartner.getC_BP_Group_ID() != 1000034 && BPartner.getC_BP_Group_ID() != 1000008
				&& BPartner.getC_BP_Group_ID() != 1000023) { // trolley,employee
			if (Vehicle_Trip_id < 1) {
				boolean selected = isSelectionSelected(OwnVehiclecb);
				if (!selected) {
					// FDialog.error(m_WindowNo, "Error", " No Vehicle Trip Document found.");
					// return ;
				}
			}
		}
		/**
		 * Rifat added for requesting MR.Nasir for shipment date Date 25 sep 2014
		 */
		Timestamp shipDateTrx = (Timestamp) deleverdateField.getValue();
		// end Rifat

		int C_Tax_ID = findMosok11();
		int M_PriceList_ID = 0;
		int M_PriceList_Version_ID = 0;
		boolean iscommit = false;
		MInOutExt mInout = null;
		try {
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}

			// int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			// getlocator(loginWarHouse);
			getlocator(order.getM_Warehouse_ID());
			if (M_Locator_ID < 1) {
				FDialog.error(m_WindowNo, form, "Error", "No Locator Found");
				isEntered = false;
				return;
			}

			HashMap prodtotalQtymap = new HashMap();
			for (int i = 0; i < productList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector ProductLine = (Vector) productList.get(i);
					int pid = (Integer) ProductLine.get(2);
					Boolean isfound = false;
					if (prodtotalQtymap.containsKey("" + pid)) {
						String qtyStr = (String) prodtotalQtymap.get("" + pid);
						BigDecimal qtySum = new BigDecimal(qtyStr);
						WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
						BigDecimal shipqty = (BigDecimal) movQty.getValue();
						shipqty = shipqty.add(qtySum);
						prodtotalQtymap.put("" + pid, "" + shipqty);
					} else {
						WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
						BigDecimal shipqty = (BigDecimal) movQty.getValue();
						prodtotalQtymap.put("" + pid, "" + shipqty);
					}
				}
			}
			if (prodtotalQtymap != null && prodtotalQtymap.size() > 0) {

				Iterator iterator = prodtotalQtymap.keySet().iterator();
				while (iterator.hasNext()) {
					String prdctid_str = (String) iterator.next();
					String qty_str = (String) prodtotalQtymap.get(prdctid_str);
					int prdctid = Integer.parseInt(prdctid_str);
					BigDecimal shipqty = new BigDecimal(qty_str);
					boolean is_avl = check_avala_product(prdctid, shipqty);
					MProduct bproduct = new MProduct(Env.getCtx(), prdctid, null);
					if (is_avl == false) {
						isEntered = false;
						return;
					}

				} // while
			} // if

			moveline.clear();
			int MOrderLineWH_ID = 0;
			for (int i = 0; i < productList.size(); i++) {
				Vector ProductLine = (Vector) productList.get(i);
				if (isSelectionSelected(m_selectionList.get(i))) {
					WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
					BigDecimal shipqty = (BigDecimal) movQty.getValue();
					int MOrderLine_ID = (Integer) ProductLine.get(11);
					MOrderLine m_orderLine = new MOrderLine(Env.getCtx(), MOrderLine_ID, null);
					MOrderLineWH_ID = m_orderLine.getM_Warehouse_ID();
					BigDecimal qtyordered = m_orderLine.getQtyOrdered();
					BigDecimal qtydelivered = m_orderLine.getQtyDelivered();
					BigDecimal remqty = qtyordered.subtract(qtydelivered.add(shipqty));
					if (remqty.compareTo(Env.ZERO) == -1) {
						FDialog.error(m_WindowNo, form, "Error", "Another User works  with Same Shipment Document."
								+ "<br> Open Shipment window Again." + "<br> Line No: " + (i + 1));
						isEntered = false;
						SessionManager.getAppDesktop().closeActiveWindow();
						return;
					}
				}
			}

			MBPartner mBPartner = null;
			Vector ProductLine = (Vector) productList.get(0);
			mBPartner = new MBPartner(ctx, (Integer) ProductLine.get(10), null);
			// Organization
			int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");

			if (c_order_ID() == 0) {
				FDialog.error(m_WindowNo, form, "Error", "No Document found.");
				isEntered = false;
				return;
			}
			// ===============================Save=============================
			mInoutDocNo_str = "";

			BigDecimal TotalQty = Env.ZERO;
			BigDecimal TotalSalesQty = Env.ZERO;

			String productName = "";
			MProduct product1 = null;

			minoutId = 0;
			// Savepoint sp1=null;
			try {
				info = "";
				boolean isAtLeastOneSelected = false;
				String description = "";
				MOrder mOrder = null;

				BigDecimal grandTotal = Env.ZERO;

				String m_attributesetInsFromId_str = "";
				int M_AttributeSetInstance_ID = 0;
				BigDecimal salesQty = Env.ZERO;
				int M_Product_ID = 0;
				boolean IsSOTrx = true;
				if (productList != null) {
					/*
					 * trx=null; trx = Trx.get(Trx.createTrxName(trxName), true);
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
						FDialog.info(m_WindowNo, form, info + "<br>" + "Shipment Not Save");
						return;
					}

					if (trx.isActive()) {
						set_TrxName(trx.getTrxName());
						mOrder = new MOrder(Env.getCtx(), c_order_ID, get_TrxName());// added 080713 for activity--By
																						// rifat

						ArrayList reservedset = new ArrayList(); // by ayesh @28edec2023@

						// Rifat added exiting Shipment Void. Requested by Shohorab Bhai,
						int m_inout_id = findDrShipment(c_order_ID);
						if (m_inout_id > 1) {
							MInOut mInoutpre = new MInOut(Env.getCtx(), m_inout_id, get_TrxName());
							mInoutpre.setDocAction(mInout.DOCACTION_Void);
							boolean isProcessed = false;
							isProcessed = mInoutpre.processIt(mInoutpre.DOCACTION_Void);
							if (!mInoutpre.save() || isProcessed == false) {
								iscommit = false;
								info = info + "<br> Previous Shipment Document not Void. DocumentNo: "
										+ mInoutpre.getDocumentNo();
							}
						}
						int C_InvoicePre_ID = 0;// findInvoice(c_order_ID);
						// findDrShipment(c_order_ID);

						mInout = new MInOutExt(Env.getCtx(), 0, get_TrxName());

						description = descriptionBox.getValue();
						String regNo = RegNoSearch.getValue();
						mInout.setIsSOTrx(IsSOTrx);
						/**
						 * Rifat added for requesting MR.Nasir for shipment date Date 25 sep 2014
						 */
						mInout.setShipDate(DateTrx);// shipDateTrx);

						// end Rifat
						if (description != null) {
							mInout.setDescription(description);
						}
						mInout.setBPartner(mBPartner);
						mInout.setDocAction(mInout.DOCACTION_Complete);
						mInout.setIsApproved(true);
						mInout.setDeliveryRule(mOrder.DELIVERYRULE_Availability);
						mInout.setC_Order_ID(c_order_ID);
						mInout.setSendEMail(false);
						mInout.setAD_Org_ID(AD_Org_ID);
						// mInout.setM_Warehouse_ID(loginWarHouse);
						mInout.setM_Warehouse_ID(ad_warehouse_id);
						mInout.setDateAcct(DateTrx);
						mInout.setMovementDate(DateTrx);
						mInout.setMovementType("C-");
						if (mOrder.getM_Shipper_ID() > 0)
							mInout.setM_Shipper_ID(mOrder.getM_Shipper_ID());

						boolean selected = isSelectionSelected(OwnVehiclecb);
						if (!selected) {
							mInout.setTrackingNo("" + Vehicle_Trip_id);
						} else {
							mInout.setTrackingNo("Own Vehicle");
						}
						mInout.setC_BPartner_Location_ID(mOrder.getBill_Location_ID()); // added by shyamal on: 09-02-16
						/**
						 * Rifat block and added for finding depot wise next doc number Aug 30 2014
						 */
						if (!isMusok)// added 07 sep 2014
							mInout.setC_DocType_ID(1000011);// 3.5+3.6 same MMShipment
						else
							mInout.setC_DocType_ID(C_DocType_ID);// 3.5+3.6 same MMShipment
						// end rifat
						mInout.setDeliveryRule("A");
						mInout.setDeliveryViaRule("P");
						mInout.setSalesRep_ID(mOrder.getSalesRep_ID());// added 080713 for getSalesRep_ID --By rifat
						mInout.setC_Activity_ID(mOrder.getC_Activity_ID());// added 080713 for activity--By rifat
						mInout.setFreightCostRule("I");
						mInout.setIsInDispute(false);
						mInout.setIsInTransit(false);
						mInout.setIsPrinted(false);
						mInout.setPriorityRule("5");
						mInout.setProcessed(false);
						mInout.setPOReference(mOrder.getPOReference());
						// 2024-07-07 added by shanzida
						mInout.setVehicle_Reg_No(regNo);
						mInout.setVehicle_Type(Vtype_id);
						if (LoadUnload_ID > 1) {
							mInout.setLoadUnLoad_BP_ID(LoadUnload_ID);
						}
						// 2024-07-07

						boolean isSaveSO = mInout.save();
						minoutId = mInout.get_ID();

						if (!isSaveSO) {
							iscommit = false;
							info = info + "<br>" + "\n<font color=red size=3>Error : Shipment :" + mInoutDocNo_str
									+ "(Not Saved) Not Completed.\n" + "" + "The reason May be:"
									+ Msg.translate(ctx, mInout.getProcessMsg()) + "\n Please Contact System Admin\n";
							//// System.out.println("Sales Order not saved");
						} else {
							iscommit = true;
							minoutId = mInout.get_ID();
							mInoutDocNo_str = mInout.getDocumentNo();
							info = info + "<br>" + "Shipment Document No: " + mInoutDocNo_str + " ";

							// global_Info=" Shipment R: "+mInoutDocNo_str;

						}
						/**
						 * Rifat Added for checking AD_Org & Ad_client
						 */
						MWarehouse Mware = new MWarehouse(Env.getCtx(), MOrderLineWH_ID, get_TrxName());
						MOrg oog = new MOrg(Env.getCtx(), Mware.getAD_Org_ID(), get_TrxName());

						if (oog.get_ID() != mInout.getAD_Org_ID()) {
							info = info + " AD_Org_ID Error. Try Sometimes later";
							iscommit = false;
						}
						if (MOrderLineWH_ID != mInout.getM_Warehouse_ID()) {
							info = info + " M_Warehouse_ID Error. Try Sometimes later";
							iscommit = false;
						}
						if (client_ID != mInout.getAD_Client_ID() || AD_Org_ID != mInout.getAD_Org_ID()) {
							int no = updateClientID("M_InOut", "M_InOut_ID", mInout.get_ID(), get_TrxName(), client_ID,
									AD_Org_ID);
							if (no < 1) {
								info = info + " AD_Client_ID / AD_Org_ID Error. Try Sometimes later";
								iscommit = false;
							}
						}
						// End Rifat

						//// System.out.println("mSalesOrderId::"+minoutId);
						int LineNo = 10;
						int createdLine = 0;
						BigDecimal lineNetAmt = Env.ZERO;

						for (int i = 0; i < productList.size() && iscommit; i++) {
							if (isSelectionSelected(m_selectionList.get(i))) {
								WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
								BigDecimal shipqty = (BigDecimal) movQty.getValue();
								attributeset.clear();
								Vector ProductLine1 = (Vector) productList.get(i);
								int pid = (Integer) ProductLine1.get(2);
								product_AttributeIns_ID(pid, get_TrxName());
								// s.m_product_id,s.M_AttributeSetInstance_ID,s.M_Locator_ID,coalesce(sum(s.qtyonhand)
								// ,0)
								Vector ProductLinen = (Vector) productList.get(i);
								BigDecimal setqty = Env.ZERO;
								BigDecimal remqty = shipqty;
								Boolean isEnter = true;
								// boolean isdelete = false;
								for (int j = 0; (j < attributeset.size()) && (isEnter == true) && iscommit; j++) {
									Vector attributesetLine = (Vector) attributeset.get(j);
									String listProduct = String.valueOf(attributesetLine.get(0));
									int listProduct_ID = Integer.parseInt(listProduct);
									// isdelete = false;
									Vector shipmentlineProductLine1 = (Vector) productList.get(i);
									String pid1 = String.valueOf(shipmentlineProductLine1.get(2));
									int pid11 = Integer.parseInt(pid1);
									// if (listProduct_ID != pid11)
									// continue;

									BigDecimal lineqty = (BigDecimal) attributesetLine.get(3);

									/*
									 * 28 dec 2023 ayesha same product inventory issue
									 */
									BigDecimal reservedQty = Env.ZERO;
									for (int l = 0; (l < reservedset.size()) && (isEnter == true)
											&& iscommit == true; l++) {
										Vector reservedLine = (Vector) reservedset.get(l);
										int productID = (Integer) reservedLine.get(3);
										int attributeID = (Integer) reservedLine.get(1);
										if (listProduct_ID == productID
												&& (Integer) attributesetLine.get(1) == attributeID) {
											reservedQty = reservedQty.add((BigDecimal) reservedLine.get(2));
										}

									}

									if (reservedQty.compareTo(Env.ZERO) == 1) {
										lineqty = lineqty.subtract(reservedQty);
									}
									if (lineqty.compareTo(Env.ZERO) <= 0) {
										continue;
									}
									// end

									if (remqty.compareTo(lineqty) == 1) {
										isEnter = true;
										setqty = lineqty;
										remqty = remqty.subtract(lineqty);
										// isdelete = true;
									} //
									else {
										isEnter = false;
										setqty = remqty;
										BigDecimal res = lineqty.subtract(remqty);
										if (res.compareTo(Env.ZERO) < 1) {
											// isdelete = true;
										}
										// attributesetLine.set(3, res);
									} //

									/*
									 * 28 dec 2023 ayesha
									 */
									Vector<Object> line_r = new Vector<Object>();

									line_r.add((Integer) attributesetLine.get(2));
									line_r.add((Integer) attributesetLine.get(1));
									line_r.add(setqty);
									line_r.add(listProduct_ID);

									System.out.println("order Product----------------------" + line_r);
									reservedset.add(line_r);
									// end

									if (setqty.compareTo(Env.ZERO) == 1) {
										Vector shipmentlineProductLine = (Vector) productList.get(i);
										MOrderLine mOrderLine = null;
										MInOutLineExt mInoutLine = null;
										boolean isSave_mInoutLineLine = false;
										mInoutLine = new MInOutLineExt(mInout);
										String aaa = String.valueOf(shipmentlineProductLine.get(11));
										mInoutLine.setC_OrderLine_ID(Integer.parseInt(aaa));
										mInoutLine.setAD_Org_ID(AD_Org_ID);
										String pid2 = String.valueOf(shipmentlineProductLine.get(2));
										mInoutLine.setM_Product_ID(listProduct_ID);
										mInoutLine.setM_AttributeSetInstance_ID((Integer) attributesetLine.get(1));
										mInoutLine.setQtyEntered(setqty);
										mInoutLine.setMovementQty(setqty);
										mInoutLine.setLine(LineNo);
										mInoutLine.setIsInvoiced(false);
										mInoutLine.setIsDescription(false);
										mInoutLine.setM_Locator_ID((Integer) attributesetLine.get(2));
										mInoutLine.setProcessed(false);
										mInoutLine.setisBatchclosing(true);
										isSave_mInoutLineLine = mInoutLine.save();
										if (!isSave_mInoutLineLine) {
											iscommit = false;
											//// System.out.println("SO Line not saved yyy");
											String lastError = CLogger.retrieveError().getValue();
											System.out.println(" print"+ lastError);
											info = info+ ""
													+ " <br>" + "\n<font color=red size=4> " +lastError ;
											
											info = info + "<br>" + "\n<font color=red size=3>Error : SalesOrder :"
													+ mInoutDocNo_str + "(Line Not Saved) Not Completed.\n" + ""
													+ "The reason May be:" + Msg.translate(ctx, mInout.getProcessMsg())
													+ "\n Please Contact System Admin\n";
											
											
											
											
										} //
										else {
											LineNo += 10;
											createdLine += 1;
										}
										/*
										 * else { Vector<Object> line = new Vector<Object>();
										 * line.add(mInoutLine.get_ID()); //line.add(Integer.parseInt(pid));
										 * line.add(setqty); BigDecimal linerate = (BigDecimal)
										 * shipmentlineProductLine.get(12); line.add(linerate); moveline.add(line);
										 * 
										 * 
										 * } //
										 */
										/**
										 * Rifat Added for checking AD_Org & Ad_client
										 */
										if (oog.get_ID() != mInoutLine.getAD_Org_ID()) {
											info = info + " AD_Org_ID Error. Try Sometimes later";
											iscommit = false;
										}
										if (client_ID != mInoutLine.getAD_Client_ID()
												|| AD_Org_ID != mInoutLine.getAD_Org_ID()) {
											int no = updateClientID("M_InOutLine", "M_InOutLine_ID",
													mInoutLine.get_ID(), get_TrxName(), client_ID, AD_Org_ID);
											if (no < 1) {
												info = info + " AD_Client_ID / AD_Org_ID Error. Try Sometimes later";
												iscommit = false;
											}
										}
										// End Rifat

										if (!isSave_mInoutLineLine) {
											iscommit = false;
											//// System.out.println("SO Line not saved");
											info = info + "<br>" + "\n<font color=red size=3>Error : SalesOrder :"
													+ mInoutDocNo_str + "(Line Not Saved) Not Completed.\n" + ""
													+ " Line N0 " + (LineNo - 10) + "The reason May be:"
													+ Msg.translate(ctx, mInout.getProcessMsg())
													+ "\n Please Contact System Admin\n";
										} //
									} //
									else {
										iscommit = false;
										info = info + "<br>" + "Zero Qty found when Shipment line saved.";
									}
									/*
									 * if (isdelete) { attributeset.remove(j); j--; }
									 */
								} // for
							}
						}
						// start processes
						//// System.out.println("mInout run process 1 start");
						boolean isUpdateSO = false;
						if (minoutId > 0 && iscommit) {
							// m_C_Order_ID=minoutId;
							if (!info.contains("Error")) {
								mInout.setDocAction(mInout.DOCACTION_Complete);
								// mInout.setC_BPartner_Location_ID(C_BPartner_Location_ID);
								boolean isProcessed = false;
								isProcessed = mInout.processIt(mInout.DOCACTION_Complete);
								// all process
								if (!mInout.save() || isProcessed == false) {
									//// System.out.println("Shipment Order not Updated.");
									iscommit = false;
									info = info + "<br>" + "\n<font color=red size=3>Error : Shipment :"
											+ mInoutDocNo_str + " Not Saved & Not Completed.\n" + ""
											+ "The reason May be:" + Msg.translate(ctx, mInout.getProcessMsg())
											+ "\n Please Contact System Admin\n";
								} else {
									MActivity ac = new MActivity(Env.getCtx(), mOrder.getC_Activity_ID(),
											get_TrxName());
									String mess = "";
									mess = mInout.getDescription() + ";" + ac.getName() + " Shipment"; // descriptn
									setDescription(mess); // For Print 17 Aug 09
									// mInout.setDescription(mess);
									isUpdateSO = mInout.save();
									if (!isUpdateSO) {
										//// System.out.println("Sales Order not Updated.");
										iscommit = false;
										info = info + "<br>" + "\n<font color=red size=3>Error : Shipment :"
												+ mInoutDocNo_str + " Not Saved & Not Completed.\n" + ""
												+ "The reason May be:" + Msg.translate(ctx, mInout.getProcessMsg())
												+ "\n Please Contact System Admin\n";
									}
								}

								if (oog.get_ID() != mInout.getAD_Org_ID()) {
									info = info + " AD_Org_ID Error. Try Sometimes later";
									iscommit = false;
								}
								if (MOrderLineWH_ID != mInout.getM_Warehouse_ID()) {
									info = info + " M_Warehouse_ID Error. Try Sometimes later";
									iscommit = false;
								}

							} else {
								iscommit = false;
								isSave = false;
							}
						}
						//// System.out.println("WSalesToAgent run process 1
						//// end\n\n\n\n\n\n======================================");

						p_M_InOut_ID = minoutId;
						if (p_M_InOut_ID != 0 && iscommit) {
							if (p_M_InOut_ID == 0) {
								info = info + "<br>" + "\n<font color=red size=3>Error : No Shipment found";
							}
							if (C_InvoicePre_ID < 1) {
								// mInout=new MInOut(Env.getCtx(), 0, get_TrxName());
								MInOut ship = new MInOut(Env.getCtx(), p_M_InOut_ID, get_TrxName());
								if (ship.get_ID() == 0) {
									info = info + "<br>" + "Error : No Shipment found";
								}
								if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus())) {
									info = info + "<br>" + "Error : Shipment :" + mInoutDocNo_str
											+ " Not Saved & Not Completed.\n" + "" + "The reason May be:"
											+ Msg.translate(ctx, ship.getProcessMsg())
											+ "\n Please Contact System Admin\n";
								}
								MInvoice invoice = new MInvoice(ship, null);
								invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
								invoice.setDocAction(invoice.DOCACTION_Complete);
								invoice.setDateInvoiced(DateTrx);
								invoice.setDateAcct(DateTrx);
								invoice.setPOReference(mOrder.getPOReference());
								invoice.setDescription(ship.getDescription());
								// Should not override pricelist for RMA
								if (p_M_PriceList_ID != 0 && ship.getM_RMA_ID() != 0)
									invoice.setM_PriceList_ID(p_M_PriceList_ID);

								// if (p_InvoiceDocumentNo != null && p_InvoiceDocumentNo.length() > 0)
								// invoice.setDocumentNo(p_InvoiceDocumentNo);
								if (!invoice.save()) {
									iscommit = false;
									info = info + "<br>"
											+ "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n"
											+ "" + "The reason May be:" + Msg.translate(ctx, invoice.getProcessMsg())
											+ "\n Please Contact System Admin\n";
								}
								/**
								 * Rifat Added for checking AD_Org & Ad_client
								 */

								if (oog.get_ID() != invoice.getAD_Org_ID()) {
									info = info + "invoice AD_Org_ID Error. Try Sometimes later";
									iscommit = false;
								}
								if (client_ID != invoice.getAD_Client_ID() || AD_Org_ID != invoice.getAD_Org_ID()) {
									int no = updateClientID("C_Invoice", "C_Invoice_ID", invoice.get_ID(),
											get_TrxName(), client_ID, AD_Org_ID);
									if (no < 1) {
										info = info + " AD_Client_ID / AD_Org_ID Error. Try Sometimes later";
										iscommit = false;
									}
								}
								// End Rifat
								MInOutLine[] shipLines = ship.getLines(false);
								for (int i = 0; i < shipLines.length && iscommit; i++) {
									MInOutLine sLine = shipLines[i];
									MInvoiceLine line = new MInvoiceLine(invoice);
									line.setShipLine(sLine);
									if (sLine.sameOrderLineUOM())
										line.setQtyEntered(sLine.getQtyEntered());
									else
										line.setQtyEntered(sLine.getMovementQty());
									line.setQtyInvoiced(sLine.getMovementQty());
									if (!line.save()) {
										iscommit = false;
										info = info + "<br>"
												+ "\n<font color=red size=3>Error : Cannot save Invoice Line.\n"
												+ " Line N0 " + (i + 1) + "The reason May be:"
												+ Msg.translate(ctx, invoice.getProcessMsg())
												+ "\n Please Contact System Admin\n";
									}
									/**
									 * Rifat Added for checking AD_Org & Ad_client
									 */
									if (oog.get_ID() != line.getAD_Org_ID()) {
										info = info + "invoice AD_Org_ID Error. Try Sometimes later";
										iscommit = false;
									}
									if (client_ID != line.getAD_Client_ID() || AD_Org_ID != line.getAD_Org_ID()) {
										int no = updateClientID("C_InvoiceLine", "C_InvoiceLine_ID", line.get_ID(),
												get_TrxName(), client_ID, AD_Org_ID);
										if (no < 1) {
											info = info + " AD_Client_ID / AD_Org_ID Error. Try Sometimes later";
											iscommit = false;
										}
									}
									// End Rifat

								}
								/*
								 * Rifat added for partial invoice for Discount
								 */
								try {

									ArrayList proddata = new ArrayList();
									for (int i = 0; i < shipLines.length && iscommit; i++) {

										MProduct mProduct = shipLines[i].getProduct();
										BigDecimal shipmentQty = shipLines[i].getMovementQty();
										try {
											int c_OrderLine_ID = shipLines[i].getC_OrderLine_ID();
											MOrderLine m_OrderLine = new MOrderLine(Env.getCtx(), c_OrderLine_ID,
													get_TrxName());
											if (m_OrderLine.getM_Product_ID() > 1 && m_OrderLine.getLine() >= 9000000) { // if
																															// product
																															// discount,
																															// then
																															// ignore
												continue;
											}
										} catch (Exception e) {
											// TODO: handle exception
										}
										int m_Product_ID = findreferenceProduct_ID(mProduct.get_ID());// mProduct.get_ID();
										// getReferenceProductData
										if (m_Product_ID == 0) {
											info = info + "reference Product_ID not Found for Product: "
													+ mProduct.getValue() + "-" + mProduct.getName();
											iscommit = false;
										}
										MOrderLine mOrderLine = new MOrderLine(mOrder);
										MOrderLine[] orderLines = mOrder.getLines();
										for (int j = 0; j < orderLines.length && iscommit; j++) {
											// MInOutLine sLine = shipLines[i];
											if (!orderLines[j].isActive()) {
												continue;
											}
											int lineno = orderLines[j].getLine();
											int prod_id = orderLines[j].getM_Product_ID();
											if (lineno < 9000000) { // discount, some discount lines may be created with
																	// line >= 9000000
												continue;
											}
											if (prod_id > 1000) {// Rifat added 28-04-2014 for product base discount
												continue;
											}
											try {
												String Des = orderLines[j].getDescription();
												// String[] part1=Des.split("=");
												if (Des == null) {
													continue;
												}
												BigDecimal finalamt = Env.ZERO;
												if (Des.contains("=")) {
													StringTokenizer s5 = new StringTokenizer(Des, "=");
													String r1 = s5.nextToken();
													String r = s5.nextToken();
													int pid = Integer.parseInt(r.substring(0, 7));

													String[] result = Des.split("=" + pid);
													String des1 = result[0];
													String des2 = result[1];
													if (m_Product_ID == pid || pid == mProduct.get_ID()) {
														BigDecimal disountamt = orderLines[j].getPriceActual();
														if (disountamt.signum() == 0) {
															continue;
														}
														MOrderLine[] lines1 = mOrder.getLines();
														for (int k = 0; k < lines1.length; k++) {
															int lineno1 = lines1[k].getLine();
															MCurrency as = new MCurrency(Env.getCtx(), 322, null);
															if (lineno1 < 8000000 && lines1[k].isActive()) { // discount,
																												// some
																												// discount
																												// lines
																// may be created with line >=
																// 8000000
																int prodid = lines1[k].getProduct().get_ID();
																if (prodid != pid)
																	continue;
																/*
																 * if (lines1[k].getQtyReserved().signum() == 0) { if
																 * (lines1[k].getQtyInvoiced().signum() == 0) { finalamt
																 * = disountamt; } else { BigDecimal qtynow =
																 * lines1[k].getQtyDelivered()
																 * .subtract(lines1[k].getQtyInvoiced()); BigDecimal
																 * perunitamt = disountamt.divide(
																 * lines1[k].getQtyOrdered(), as.getCostingPrecision(),
																 * BigDecimal.ROUND_HALF_UP); finalamt =
																 * perunitamt.multiply(qtynow); } } else { BigDecimal
																 * qtynow = lines1[k].getQtyDelivered()
																 * .subtract(lines1[k].getQtyInvoiced()); BigDecimal
																 * perunitamt = disountamt.divide(
																 * lines1[k].getQtyOrdered(), as.getCostingPrecision(),
																 * BigDecimal.ROUND_HALF_UP); finalamt =
																 * perunitamt.multiply(qtynow); }
																 */
																// BigDecimal qtynow =
																// lines1[k].getQtyOrdered().subtract(shipmentQty);
																BigDecimal perunitamt = disountamt.divide(
																		lines1[k].getQtyOrdered(),
																		as.getCostingPrecision(),
																		BigDecimal.ROUND_HALF_UP);
																finalamt = perunitamt.multiply(shipmentQty);

																MInvoiceLine line = new MInvoiceLine(invoice);
																line.setQtyEntered(Env.ONE);
																line.setQtyInvoiced(Env.ONE);
																line.setC_Charge_ID(orderLines[j].getC_Charge_ID());
																line.setPriceActual(finalamt);
																line.setPriceEntered(finalamt);
																line.setLine(lineno);
																line.setLineNetAmt(finalamt);
																line.setLineNetAmt();
																line.setLineTotalAmt(finalamt);

																//////////////////////
																line.setC_OrderLine_ID(orderLines[j].get_ID());
																line.setC_Tax_ID(orderLines[j].getC_Tax_ID());
																line.setM_AttributeSetInstance_ID(0);
																line.setPrice(finalamt);
																// line.setDescription(orderLines[j].getDescription());
																line.setC_Charge_ID(orderLines[j].getC_Charge_ID());
																line.setUser2_ID(mProduct.get_ID());// gj1040
																line.setDescription(
																		r1 + "=" + mProduct.get_ID() + des2);
																if (!line.save()) {
																	iscommit = false;
																	info = info + "<br>"
																			+ "\n<font color=red size=3>Error : Cannot save Invoice discount Line.\n"
																			+ " Line N0 " + (lineno) + " amount: "
																			+ finalamt + "discount Description: "
																			+ orderLines[j].getDescription()
																			+ " The reason May be:"
																			+ Msg.translate(ctx,
																					invoice.getProcessMsg())
																			+ "\n Please Contact System Admin\n";
																}
																/**
																 * Rifat Added for checking AD_Org & Ad_client
																 */
																if (oog.get_ID() != line.getAD_Org_ID()) {
																	info = info
																			+ "invoice AD_Org_ID Error. Try Sometimes later";
																	iscommit = false;
																}
																if (client_ID != line.getAD_Client_ID()
																		|| AD_Org_ID != line.getAD_Org_ID()) {
																	int no = updateClientID("C_InvoiceLine",
																			"C_InvoiceLine_ID", line.get_ID(),
																			get_TrxName(), client_ID, AD_Org_ID);
																	if (no < 1) {
																		info = info
																				+ " AD_Client_ID / AD_Org_ID Error. Try Sometimes later";
																		iscommit = false;
																	}
																}
																// End Rifat
															}
														}
													}
												}
											} catch (Exception e) {
												iscommit = false;
												info = info + "<br>" + " Invoice Discount line not saved.";
											}
										}
									}
								} catch (Exception e) {
									iscommit = false;
									info = info + "<br>" + "Discount error";
								} // end Rifat added for Flatdiscount
								invDocumentNo = invoice.getDocumentNo();
								String inv = invoice.getDocumentNo();
								invoice.setDocAction(invoice.DOCACTION_Complete);
								boolean isProcessed = false;
								isProcessed = invoice.processIt(invoice.DOCACTION_Complete);
								if (isProcessed) {
									invoice.setDocStatus("CO");
									if (!invoice.save()) {
										iscommit = false;
										info = info + "<br>"
												+ "\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n"
												+ "" + "The reason May be:"
												+ Msg.translate(ctx, invoice.getProcessMsg())
												+ "\n Please Contact System Admin\n";
									} else {
										String sms = "";
										sms = " OrderId: " + p_M_InOut_ID + "   Invoice: " + inv;
										info = info + "<br>" + " Invoice Document No : " + inv;
										isShipment = false;
										isSalseOrder = false;
										p_C_Invoice_ID = invoice.getC_Invoice_ID();
									}
									if (oog.get_ID() != invoice.getAD_Org_ID()) {
										info = info + "invoice AD_Org_ID Error. Try Sometimes later";
										iscommit = false;
									}
								} else {
									iscommit = false;
									info = info + "<br>"
											+ "\n<font color=red size=3>Error : Cannot Processed Invoice.\n"
											+ "The reason May be:" + Msg.translate(ctx, invoice.getProcessMsg())
											+ "\n Please Contact System Admin\n";
								}
								/**
								 * Mail: Fwd: Re: Record SD & VAT for specific Invoice price in lieu of declare
								 * price in our ERP system as per New VAT Act-2012. Rifat @ 08 jun 2020
								 * Calculate product price without Discount
								 */
								discountData.clear();
								if (invoice.get_ID() > 1) {
									MInvoice invoiceVat = new MInvoice(Env.getCtx(), invoice.get_ID(), get_TrxName());
									MInvoiceLine[] lines = invoiceVat.getLines(false);
									for (int i = 0; i < lines.length; i++) {
										MInvoiceLine m_line = lines[i];

										if (m_line.getLine() < 9000000) { // discount, some discount lines may be
																			// created with line >= 9000000
											continue;
										}
										if (m_line.getM_Product_ID() > 1) { // Product discount not calculated
											continue;
										}
										try {
											String Des = m_line.getDescription();
											// String[] part1=Des.split("=");
											if (Des == null) {
												continue;
											}
											BigDecimal finalamt = Env.ZERO;
											if (Des.contains("=")) {
												StringTokenizer s5 = new StringTokenizer(Des, "=");
												String r1 = s5.nextToken();
												String r = s5.nextToken();
												int m_Product_ID = Integer.parseInt(r);
												/*
												 * if(discountmap.containsKey(m_Product_ID)) { BigDecimal
												 * preAmt=(BigDecimal)discountmap.get(m_Product_ID);
												 * discountmap.put(m_Product_ID, preAmt.add(m_line.getLineTotalAmt()));
												 * } else { discountmap.put(m_Product_ID,m_line.getLineTotalAmt()); }
												 */
												Vector<Object> line = new Vector<Object>();
												line.add(m_Product_ID);
												line.add(m_line.getLineTotalAmt());
												discountData.add(line);
											}
										} catch (Exception e) {
											continue;
										}
									}
								}
								if (invoice.get_ID() > 1 && iscommit)
									clearAll();
							}

							// Calculate product price without Discount END

							// if(invoice.get_ID()>1 && AD_Org_ID==1000002){//rifat blocked for Musok11ka
							// 19/10/2014

							if (C_InvoicePre_ID < 1)
								clearAll();

							if (iscommit) {
								// trx.getConnection().commit();
								trx.commit();
								SessionManager.getAppDesktop().closeActiveWindow();
								if (C_InvoicePre_ID < 1)
									printARinvoice(p_C_Invoice_ID);
								else
									printARinvoice(C_InvoicePre_ID);
								// printinvoice();
								// printpicklist();
								// printmusok11ka(mInout.getDocumentNo());
							} else {
								try {
									// trx.getConnection().rollback(sp1);
									trx.rollback();
								} catch (Exception e1) {
									//// System.out.println("Excep111"+e1.getMessage());
								}
								info = info + "<br>" + " Error : Cannot Saved Shipment,Invoice and rollback. ";
							}
							FDialog.info(m_WindowNo, form, info);

						} else {
							// if(sp1 !=null)
							{
								//// System.out.println("Role backing ");
								try {
									// trx.getConnection().rollback(sp1);
									trx.rollback();
								} catch (Exception e1) {
									//// System.out.println("Excep111"+e1.getMessage());
								}
							}
							info = info + "<br>" + " Error : Cannot Saved Shipment,Invoice and rollback. ";
						}
						// FDialog.info(m_WindowNo, form, info);
					} else { // Transaction is not active
						isSave = false;
						info = info + "<font color=red>Error :Transaction: " + get_TrxName()
								+ " is unable to Active.Please try again.</font>";
					}
				} else {
					info = "NO Product List Found.";
					FDialog.info(m_WindowNo, form, info);

				}

			} // try
			catch (Exception e) {

				isSave = false;
				//// System.out.println("Excep"+e.getMessage());
				info = info + "<font color=red><br>" + "Cannot Saved Shipment,Invoice and rollback. <br> "
						+ e.getMessage() + " </font>";
				// if(sp1 !=null)
				{
					//// System.out.println("Role backing ");
					try {
						// trx.getConnection().rollback(sp1);
						trx.rollback();
					} catch (Exception e1) {
						//// System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(m_WindowNo, form, info);
					//// System.out.println("Role backed ");
					// return;
				}

			} finally {
				if (trx != null)
					trx.close();
				if (info.contains("Error")) {
					FDialog.info(m_WindowNo, form, info + "<br>" + "Shipment Not Save");
				}
			}

		} catch (Exception e1) {
			e1.printStackTrace();
		}
		if (iscommit) {
			String info1 = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
					+ info + "<br>" + "</n>";

		}

	}

	private boolean IsVatCalculationNeeded(int product_ID, Timestamp shipDateTrx) {
		boolean vatCalculation = true;
		StringBuffer sql = new StringBuffer("");
		sql.append(" Select M_Product_ID from T_ProductVatExempted where validto::date >= '" + shipDateTrx + "'::Date"
				+ " and M_Product_ID=" + product_ID + " and isactive='Y'");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				vatCalculation = false;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return vatCalculation;
	}

	private BigDecimal getProductPriceWithDiscount(int M_Product_ID1, BigDecimal movelinerate, BigDecimal movelineqty) {
		BigDecimal productprice = Env.ONE;
		productprice = movelinerate;
		MCurrency as = new MCurrency(Env.getCtx(), 322, get_TrxName());
		for (int i = discountData.size() - 1; i >= 0; i--)// discount calculated in reverse order line no 30,20,10
		{
			Vector discline = (Vector) discountData.get(i);
			int product_ID = (Integer) discline.get(0);
			BigDecimal amt = (BigDecimal) discline.get(1);
			if (product_ID == M_Product_ID1) {
				BigDecimal movelinerate1 = movelinerate.multiply(movelineqty);
				productprice = (movelinerate1.add(amt)).divide(movelineqty, as.getCostingPrecision(),
						BigDecimal.ROUND_HALF_UP);
				discountData.remove(i);
				break;
			}
		}

		return productprice;
	}

	String invDocumentNo = "";

	private BigDecimal getProductPriceinPriceList(int M_Product_ID1, int M_PriceList_Version_ID) {

		// BigDecimal productprice=Env.ZERO;
		BigDecimal productprice = Env.ONE;
		productprice = productprice.negate();
		StringBuffer sql = new StringBuffer("");
		sql.append(" Select pricestd from M_ProductPrice where M_PriceList_Version_ID=" + M_PriceList_Version_ID
				+ " and M_Product_ID=" + M_Product_ID1 + " and isactive='Y'");
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				productprice = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return productprice;

	}

	/*
	 * createInvoice
	 */
	String global_Info = "";

	public void getlocator(int wareHouseId) {
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");

		sql.append("SELECT M_Locator_ID,Value  " + " FROM  M_Locator  " + "" + " WHERE  M_Warehouse_ID=" + wareHouseId
				+ " and isActive ='Y' " + " and isintransit ='N' " + " ORDER BY Value");

		//// System.out.println("checkTotalQty
		//// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty = Env.ZERO;
			while (rs.next()) {

				M_Locator_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	/**
	 * release M_Storage() reserved Qty
	 */

	private void clearAll() {
		createMainPanel();
		enterDateList.clear();
		shiftList.clear();
		m_SelectList.clear();
		productList.clear();
		confirmPanel.setEnabled("Ok", true);
		movementSearch.setValue("");
	}

	boolean IsSOTrx = false;
	String MovementType = "";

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

	private void cmd_selectLine(Object source) {

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				movQty.setReadWrite(selected);
				return;
			}
		}
		if (source == OwnVehiclecb) {
			boolean selected = isSelectionSelected(source);
			if (selected) {
				selected = false;
			} else {
				selected = true;
			}
			VehicleSearchLabel.setVisible(selected);
			VehicleTxt.setVisible(selected);
			vehicle_reg_noLabel.setVisible(selected);
			vehicle_reg_novalLabel.setVisible(selected);
			tankcapacityLabel.setVisible(selected);
			tankcapacityvalLabel.setVisible(selected);
		}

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

	/*
	 * 
	 * getProduct
	 */
	int M_Product_ID = 0;
	String pname = "";
	int line_No = 0;
	int m_locator_id = 0;
	/*
	 * 
	 * 
	 */
	ArrayList productdata = new ArrayList();

	/*
	 * 
	 * Display Product
	 */

	private int getBarcode_Num = 0;
	BigDecimal prodenterQty = Env.ZERO;

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {

		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value != null) {
		}

	} //
	/*
	 * Display Grand total
	 * 
	 */

	private GridWindow m_mWindow = null;

	public int getStatusID() {
		return statusID;
	}

	/*
	 * 
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 *
	 */
	public int getOrgID() {
		return orgID;
	}

	private String isPeriodOpen() // throws Exception
	{
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	/*
	 * 
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/*
	 * Get description
	 */
	public String getDescription() {
		return description;
	}

	/*
	 * set description
	 */
	public void setDescription(String desc) {
		description = desc;
	}

	public boolean printinvoice() {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='Invoice (IceCream)' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 1);
			para.setParameterName("DocumentNo");
			para.setP_String(invDocumentNo);
			para.setInfo(invDocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		try {
			trx1 = Trx.get(Trx.createTrxName(trxNamePrint), true);
			pp.startProcess(ctx, m_pi, trx1);
			trx1.commit();
			trx1.close();
		} catch (Exception e) {
			// TODO: handle exception
		} finally {
			if (trx1 != null)
				trx1.close();
		}

		return true;
	}

	/** Optional Transaction */
	private String m_trxName = null;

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

	private int m_AD_Process_ID;
	private String m_Name = null;
	int minoutId = 0;

	public boolean printmusok11ka(String mMovemenDocumentNo) {
		m_AD_Process_ID = 0;
		m_Name = null;
		//
		String sql = " SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + " FROM AD_Process "
				+ " WHERE Name='Mushak 6.3 (Mushak11Ka_EN) 2019-20' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocumentNo");
			para.setP_String(mMovemenDocumentNo);
			para.setInfo(mMovemenDocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		ReportStarter pp = new ReportStarter();
		trx2 = null;
		try {
			trx2 = Trx.get(Trx.createTrxName(trxNamePrintmusok11ka), true);
			pp.startProcess(ctx, m_pi, trx2);
			trx2.commit();
			trx2.close();
		} catch (Exception e) {
			// TODO: handle exception
		} finally {
			if (trx2 != null)
				trx2.close();
		}

		return true;
	} // init

	public boolean printpicklist() {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='Shipment Picklist (IceCream)' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 1);
			para.setParameterName("DocumentNo");
			para.setP_String(mInoutDocNo_str);
			para.setInfo(mInoutDocNo_str);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		ReportStarter pp = new ReportStarter();
		trx3 = null;
		try {
			trx3 = Trx.get(Trx.createTrxName(trxNamePrintInvoice), true);
			pp.startProcess(ctx, m_pi, trx3);
			trx3.commit();
			trx3.close();
		} catch (Exception e) {
			// TODO: handle exception
		} finally {
			if (trx3 != null)
				trx3.close();
		}

		return true;
	} // init

	/**
	 * Method added by shyamal@sysnova.com on 05-04-16 If sales amount cross the
	 * sales limit th
	 * 
	 * @param C_Order_ID
	 * @return
	 */
	private BigDecimal partnerSalesLimit(int C_Order_ID, String dateMovement) {
		MOrder order = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
		BigDecimal BPCreditAmt = Env.ZERO;
		String sql = "Select * from partner_sales_limit(" + order.getC_BPartner_ID() + ",'" + dateMovement + "',"
				+ order.getC_Activity_ID() + ")";
		BPCreditAmt = DB.getSQLValueBD(get_TrxName(), sql);
		if (BPCreditAmt == null)
			BPCreditAmt = Env.ZERO;
		return BPCreditAmt;
	}

	private BigDecimal getActualRate(int C_Order_ID, int productID) {
		BigDecimal netAmt = Env.ZERO;
		String sql = "select coalesce(sum(linenetamt),0)/(CASE when coalesce(sum(CASE when (line<9000000) then qtyordered else 0 END), 0)=0 then 1 else coalesce(sum(CASE when (line<9000000) then qtyordered else 0 END), 0) END) from c_orderline where C_Order_ID="
				+ C_Order_ID + " " + " and isactive = 'Y' " + " and (m_product_id=" + productID + " or "
				// + "('0'||split_part(description,'=',2))::numeric(10)"
				// + ""
				+ "to_number('0'||substring(description from position('M_Product_ID=' in description)+13 for 10),'999999999999')="
				+ productID + ")";
		return netAmt = DB.getSQLValueBD(get_TrxName(), sql);
	}

	/**
	 * Method added by Shyamal on 13-101-5:it will call when org clientID and
	 * production saved client will mismatch
	 */
	int getClientId(int orgID) {
		String sql = "Select AD_Client_ID from AD_Org where ad_org_id=" + orgID + "";
		return DB.getSQLValue(null, sql);
	}

	private int updateClientID(String tablename, String tableID, int recordID, String trxName, int ad_client_id,
			int ad_org_ID) {
		String sql = "update " + tablename + " set ad_client_id=" + ad_client_id + ",ad_Org_id=" + ad_org_ID + " where "
				+ tableID + "=" + recordID + "";
		return DB.executeUpdate(sql, trxName);
	}

	@Override
	public ADForm getForm() {
		// TODO Auto-generated method stub
		return form;
	}

	private BigDecimal avala_product(int m_pro_ID, int wh_ID) {

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		// attributeset
		sql = new StringBuffer("");
		/*
		 * sql.append(" SELECT " + "coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
		 * " FROM  m_warehouse w " +
		 * " JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID)" +
		 * " JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
		 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
		 * + " WHERE w.AD_Org_ID= " + AD_Org_ID + " AND w.AD_Client_ID= " + AD_Client_ID
		 * + " AND s.M_Product_ID ="+ m_pro_ID + " AND l.m_warehouse_id=" + wh_ID +
		 * " and asi.M_AttributeSetInstance_ID!=0" + "  and s.qtyonhand>0 " +
		 * " AND l.isintransit = 'N' " + " group by asi.guaranteedate " +
		 * " order by asi.guaranteedate");.
		 * 
		 * sql.
		 * append(" SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable   FROM  M_StorageOnhand s"
		 * + " JOIN M_Locator l ON (l.M_Locator_ID=s.M_Locator_ID)  " +
		 * " JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "
		 * + " join m_product mp on (s.m_product_id=mp.m_product_id)" +
		 * " WHERE  s.AD_Client_ID= "+AD_Client_ID + " AND s.AD_Org_ID= "+AD_Org_ID +
		 * " and mp.ref_m_product_id = "+m_pro_ID + " AND l.m_warehouse_id= "+wh_ID +
		 * " AND l.isintransit = 'N' and asi.M_AttributeSetInstance_ID!=0  and s.qtyonhand>=0 "
		 * );
		 */

		sql.append("SELECT\n" + "    coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable\n" + "FROM\n"
				+ "    M_StorageOnhand s\n" + "WHERE\n" + "    s.AD_Client_ID= " + AD_Client_ID + " AND s.AD_Org_ID= "
				+ AD_Org_ID + "\n"
				+ "    AND s.m_locator_id in(select m_locator_id from m_locator l where l.m_warehouse_id = " + wh_ID
				+ " AND l.isintransit = 'N')\n"
				+ "    and s.m_product_id in(select m_product_id from m_product p where p.m_product_id=" + m_pro_ID
				+ " OR p.ref_m_product_id = " + m_pro_ID + ")\n"
				+ "    and s.M_AttributeSetInstance_ID > 0 and s.qtyonhand != 0 ");

		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty = Env.ZERO;
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					cQty = cQty.add(rs.getBigDecimal(1));

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;
	}

	public boolean printARinvoice(int record_ID) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='ARInvoice' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 1);
			para.setParameterName("DocumentNo");
			// para.setP_String(invDocumentNo);
			// para.setInfo(invDocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(record_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		try {
			trx1 = Trx.get(Trx.createTrxName(trxNamePrint), true);
			pp.startProcess(ctx, m_pi, trx1);
			trx1.commit();
			trx1.close();
		} catch (Exception e) {
			// TODO: handle exception
		} finally {
			if (trx1 != null)
				trx1.close();
		}

		return true;
	}

}
