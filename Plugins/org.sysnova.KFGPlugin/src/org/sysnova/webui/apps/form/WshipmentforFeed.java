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
 * @work- This form use to shipment full / partial for Feed				*	
 * 		  																*
 * 																		*
 * @author Rifatul Islam Him											*
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       jan 23 , 2013									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.model.MInOutExt;
import org.sysnova.webui.factory.ShipmentforFeed;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

//##################### Start: T20 ##################
///unused packages
/*
import org.compiere.process.InOutCreateInvoice;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.zkoss.zhtml.Messagebox;
import org.zkoss.zk.ui.Component;
import org.zkoss.zul.Caption;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MCost;
import org.apache.ecs.xhtml.button;
import org.adempiere.webui.editor.WSearchEditor;
*/
//##################### End: T20 ####################



public class WshipmentforFeed extends ShipmentforFeed implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WshipmentforFeed.class);
	/**	List of all selectors		*/
	private ArrayList m_SelectList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<Integer> deleteLineList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Listbox wareHouseField = new Listbox();
	private WNumberEditor Qtyenter = new WNumberEditor();
	private WNumberEditor productQty = new WNumberEditor();
	private Label QtyLabel = new Label("Qty:");
	private Label barCodeSearchLabel = new Label("BarCode:");
	private Label movementSearchLabel = new Label("Sales Order Document No:");
	
	private Label locatorLabel = new Label("Locator");
	private Label wareHouseLabel = new Label("WareHouse");
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label blank = new Label();
	private Label blank1 = new Label();
	private Label blank2 = new Label();
	private Label blank3 = new Label();
	private Label blank4 = new Label();
	private Label Desc = new Label();
	//private WSearchEditor movementSearch = null;
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectProd1 = new Groupbox();
	Panel allProductPanel = new Panel();
	Panel allProductPanel1 = new Panel();
	private Groupbox grptotalPanel = new Groupbox();
	private Groupbox bpPanel = new Groupbox();
	private Button newOrder = new Button();
	private Button shipment = new Button("Shipment");
	private int AD_Org_ID=0;
	private int m_Movement_ID=0;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName=Trx.createTrxName("KAgntSl5");
	String trxName=Trx.createTrxName("WshipmentforFeed");
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int M_Locator_ID=0;			
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/**	List of Sales quantities		*/
	private ArrayList<Textbox>		m_SalesQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox>		shipmentQtyList = new ArrayList<Textbox>();

	private String info="";
	private Listbox locatorField = new Listbox();
	ArrayList productList =new ArrayList();
	ArrayList totalqty =new ArrayList();
	ArrayList attributeset =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private Label bpLabel = new Label("Customer Name:");
	private Label bpLabelname = new Label("");
	private Label dd1Label = new Label("");
	private Label dd2Label = new Label("");
	private Button srcbtn = new Button();
	private Button voidbtn = new Button("Void");
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="Sysnova Information System Limited."; 
	int AD_Client_ID=0;
	int orgID=0; 
	boolean isEntered=false;
	int m_C_BPartner_ID=0;
	private String description;
	private Textbox textboxdescription = new Textbox();
	private HashMap summaryMap=new HashMap(); 
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	private StatusBarPanel statusBar = new StatusBarPanel(); 
	private boolean isSalseOrder=false;
	private boolean isShipment=false;
	
	/////////////////////////////////////////////////////////////
	
	private Date movementDate =new Date();
	private Button finfShipment = new Button(); 
	private ArrayList<WDateEditor>		enterDateList = new ArrayList<WDateEditor>();
	private ArrayList<Listbox>		shiftList = new ArrayList<Listbox>();
	Textbox movementSearch = new Textbox();
	
	//2024-07-07
	private Label VtypeLabel = new Label("Vehicle Type");
	private Label RegNoLabel = new Label("Vehicle Reg. No.");
	Textbox RegNoSearch = new Textbox();
	private Listbox VtypeSearch = new Listbox();; //2024-07-04
	private Label BPlLabel = new Label("Load Unload BP");
//	private WSearchEditor bpSearch = null;
	private Listbox bpSearchField = new Listbox();
	int LoadUnload_ID = 0;
	String Vtype_id="";
	
	public WshipmentforFeed()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 int StatusID =getStatusID();
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 if(StatusID==0)
			 {
				 String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }
			 else{
				 createSelectionPanel();

			 }
			//	Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}
	
		//	init

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		//Doc num
	//	int AD_Column_ID =3590;
	//	MLookup lookuporder = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
	//	movementSearch = new WSearchEditor("M_Movement_ID", true, false, true, lookuporder);
	//	movementSearch.addValueChangeListener(this);
		
		//movementSearch = new WNumberEditor ("M_Movement_ID", false, false, true, DisplayType.ID, "tyry");
		//movementSearch.addValueChangeListener(this);
		
		
		
		 int status_id=0;
		 for (int i = 0; i < orgL.getSize(); i++)
	     {
          Object obj = orgL.getElementAt(i);
          if (obj instanceof KeyNamePair)
          {
          	
              KeyNamePair lookupKNPair = (KeyNamePair) obj;
              int y=lookupKNPair.getKey();
              if(orgL.getSize()==2 && y!=-1)
              {
              	AD_Org_ID=lookupKNPair.getKey();
              }
          }
	     }
		 
		 //if(AD_Org_ID!=0)
		 if(AD_Org_ID > 0 )
		 {
			 status_id=2;
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);// 11 Aug 09
	}   //  dynParameter
	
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

	
	private void shipMentPanel (){

		Sel.setValue("Select Line");
		SN.setValue("Line No");
		PVALUE.setValue("Product");
		ODRQTY.setValue("Order Qty");
		lotLabel.setValue("Delivered Qty");
		lineamt.setValue(" Now shipment Qty");
		
	    //pRODUCT lINE WITH All Information
       
		//topRow = new Row();
		topRow = prows.newRow();

        topRow.appendCellChild(Sel,1);
        Sel.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(SN,2);
        SN.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(PVALUE,2);
        PVALUE.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(ODRQTY,2);
        ODRQTY.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(lotLabel,2);
        lotLabel.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(lineamt,2);
        lineamt.setStyle("font-weight: bold;color:#666699");


	}
	private ArrayList m_selectionList = new ArrayList();
	Checkbox cb = new Checkbox();
	private ArrayList numberBox = new ArrayList();
	private void movementproductDisplay(Vector productLine )
	{
		topRow = prows.newRow();
		boolean selected = true;
		String title = "";
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		topRow.appendCellChild(cb,1);
		
		int lineno=(Integer) productLine.get(0);
		//lineno/=100;
		String line=String.valueOf(lineno);
		topRow.appendCellChild(new Label(line),2);
		String prod=String.valueOf(productLine.get(1));
		topRow.appendCellChild(new Label(prod),2);
		
		BigDecimal qqty=(BigDecimal) productLine.get(3);
		qqty=qqty.setScale( BigDecimal.ROUND_HALF_UP);
		String qty=String.valueOf(qqty);
		topRow.appendCellChild(new Label(qty),2);
		
		BigDecimal dqty=(BigDecimal) productLine.get(4);
		dqty=dqty.setScale( BigDecimal.ROUND_HALF_UP);
		String dqtyy=String.valueOf(dqty);
		topRow.appendCellChild(new Label(dqtyy),2);
		
		BigDecimal odrqty=qqty.subtract(dqty);
		Qtyenter = new WNumberEditor ("barCodeAmt", false, false, true, DisplayType.Quantity, "");
		Qtyenter.addValueChangeListener(this);
		Qtyenter.setValue(odrqty);
		//topRow.appendCellChild(Qtyenter,2);
		Qtyenter.setReadWrite(false);
		numberBox.add(Qtyenter);
		topRow.appendCellChild(Qtyenter.getComponent(),2);

	}
	private void findSalesOrder(){
	
		//createMainPanel();
		m_SalesQtyList.clear();
		grpSelectProd.getChildren().clear();
		grpSelectProd1.getChildren().clear();
		if(prows!=null)
			prows.getChildren().clear();
		if(prows1!=null)
			prows1.getChildren().clear();
		if(topRow!=null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		allProductPanel1.getChildren().clear();
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:96%; width:96%;  position:absolute;  overflow:auto");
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
		productdata=new ArrayList();
		productdata.clear();
		productList=getProductForShipment();
		boolean conf=false;
		
		for (int i = 0; i < productList.size(); i++)
		{
			conf=true;
			Vector productLine=(Vector)productList.get(i);
			System.out.println(productLine);
			movementproductDisplay(productLine);
			
		}	
		if(conf==false){
			totValueLabel.setValue("0.00");
			taxValueLabel.setValue("0.00");
			gndtotValueLabel.setValue("0.00");
			bpLabelname.setValue("");
			FDialog.error(m_WindowNo, form, "Error", "No Drafted Sales Order Found ");
		}
		else{
			
			Vector productLine=(Vector)productList.get(0);
			
			String bpname=String.valueOf(productLine.get(9));
			bpLabelname.setValue(bpname);
			
		}
		
	}
		
	ArrayList data=new ArrayList();	
	String documentno="";
	public ArrayList getProductForShipment()
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		documentno =movementSearch.getValue();
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append("select ml.line,(p.value||'-'||p.name) as prod ,p.m_product_ID,ml.qtyordered,ml.qtydelivered,ml.linenetamt,t.taxamt," +
				"m.totallines,m.grandtotal,bp.name,bp.c_bpartner_ID,ml.c_orderline_ID from c_orderline ml" +
				" JOIN c_order m ON (m.c_order_ID=ml.c_order_ID) JOIN m_product p ON (ml.m_product_ID=p.m_product_ID)" +
				" JOIN C_OrderTax t ON (m.c_order_ID=t.c_order_ID) JOIN c_bpartner bp ON ( bp.c_bpartner_ID=m.c_bpartner_ID)   and m.AD_Client_ID= "+AD_Client_ID +
				" and m.docstatus='CO' and m.issotrx='Y'and ml.qtyordered>ml.qtydelivered and" +
				" m.documentno='"+documentno+
				"' and m.m_warehouse_ID="+loginWarHouse+
				" order by line");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getString(2));
					line.add(rs.getInt(3));
					line.add(rs.getBigDecimal(4));
					line.add(rs.getBigDecimal(5));
					line.add(rs.getBigDecimal(6));
					line.add(rs.getBigDecimal(7));
					line.add(rs.getBigDecimal(8));
					line.add(rs.getBigDecimal(9));
					line.add(rs.getString(10));
					line.add(rs.getInt(11));
					line.add(rs.getInt(12));
					System.out.println("order Product----------------------"+line);
					data.add(line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
			return data;
		
	}

	Rows prows = productgrid.newRows();
	Rows prows1 = productgrid1.newRows();
	Row topRow = null;
	Row topRow1 = null;
	String tooltiptextvoid="Enter movement Document number & Void Here.";
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Orgnization");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText("Shipment Date :");
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout =new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		
		
		//wareHouse
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select=0;
		int wareHouseId=0;
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				if(loginWarHouse==wareHouseId){
					ad_warehouse_id=wareHouseId;
					select=i;
				}
			}

		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(select);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		//wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		//dateField.addValueChangeListener(this);
		row1 = rows.newRow();

		KeyNamePair[] locatorKeyNamePair = getLocators(""+loginWarHouse);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1.appendCellChild(movementSearchLabel,1);
		row1.appendCellChild(movementSearch,2);
		
		String tooltiptext="Enter Sales order Document number & Press Here.";
		srcbtn.setTooltiptext(tooltiptext);
		srcbtn.setStyle("height: 30px; width:50px; right:10px ");
		srcbtn.setImage(ThemeManager.getThemeResource("images/Find24.png"));
		row1.appendCellChild(srcbtn,2);
		srcbtn.setVisible(true); 
		srcbtn.addEventListener(Events.ON_CLICK, this);		
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		

		row1.appendCellChild(bpLabel,1);
		row1.appendCellChild(bpLabelname,2);
		
		//2024-07-06 shanzida
		row1 = rows.newRow();
		KeyNamePair[] VtypeKeyNamePair = getTransportMode();
		VtypeSearch.setRows(1);
		VtypeSearch.setMold("select");
		
		for (int i = 0; i < VtypeKeyNamePair.length; i++)
		{
			VtypeSearch.appendItem(VtypeKeyNamePair[i].getName(), VtypeKeyNamePair[i]);
		}
		
		row1.appendCellChild(VtypeLabel,1);
		row1.appendCellChild(VtypeSearch,2);
		//VtypeLabel.setStyle("font-weight:bold;");
		//VtypeSearch.setEnabled(false);
		VtypeSearch.addEventListener(Events.ON_SELECT, this);
			
		//RegNoLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(RegNoLabel,1);
		row1.appendCellChild(RegNoSearch,2);

		//BPlLabel.setStyle("font-weight:bold;");
//		row1.appendCellChild(BPlLabel,1);
//		row1.appendCellChild(bpSearch.getComponent(),2);
		//2024-07-06
		//2024-09-23
		KeyNamePair[] bpSearchKeyNamePair = getLoadUnloadBP_ID();
		bpSearchField.setRows(1);
		bpSearchField.setMold("select");
		
		for (int i = 0; i < bpSearchKeyNamePair.length; i++)
		{
			bpSearchField.appendItem(bpSearchKeyNamePair[i].getName(), bpSearchKeyNamePair[i]);
		}
		
		row1.appendCellChild(BPlLabel,1);
		row1.appendCellChild(bpSearchField,2);
		//BPlLabel.setStyle("font-weight:bold;");
		bpSearchField.addEventListener(Events.ON_SELECT, this);
		//2024-09-23


		
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//barCodeSearchLabel
		
		//descrption
		//Description
		//Grid parameterLayout2 = new Grid();
		Grid parameterLayout2 = GridFactory.newGridLayout();
		parameterLayout2.setHeight("100%");
		parameterPanel.appendChild(parameterLayout2);
		
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1 = rows.newRow();
		Label Desc =new Label();
		Desc.setValue("Description:");
		Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		textboxdescription.setMultiline(true);
		row1.appendCellChild(textboxdescription,7);
		textboxdescription.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);

		grpSelectionPanel.appendChild(selectionPanel);
		//grandtotDisplay();
		grandtotDisplay();
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value";	//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getLocators
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	//2024-07-07 added by Shanzida
	private KeyNamePair[] getTransportMode() {
		//int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		ArrayList data = new ArrayList();
		String sql= 
				"Select rl.ad_ref_list_ID,rl.value "
				+ " from AD_Reference r "
				+ " join ad_ref_list rl on (rl.ad_reference_id = r.ad_reference_id) "
				+ "  where r.name='Transport_Mode' " ;
				System.out.println("TransportModeSql sql.toString()$$$$$$$$$$$$::"+sql.toString());
				log.fine("TransportModeSQL=" + sql.toString());
				return DB.getKeyNamePairs(sql,true);
	}
	//2024-07-07
	//2024-09-23
	private KeyNamePair[] getLoadUnloadBP_ID()
	{
		String sql = "Select distinct tl.c_bpartner_id,cb.value||'-'||cb.name bp "
			+ " from t_loadunload tl  "
			+ " join c_bpartner cb on (tl.c_bpartner_id=cb.c_bpartner_id) "
			+ " WHERE tl.isactive ='Y' and cb.isactive ='Y' " +
			" and  tl.ad_client_id="+AD_Client_ID
			+" ORDER BY bp";
			
		return DB.getKeyNamePairs(sql, true);
	}	//	getLoadUnloadBP
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private void createMainPanel ()
	{
		
		form.getChildren().clear();
		
		m_SelectList.clear();//
		m_productList.clear();
		
		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);
		//this.setTooltiptext("www.sysnova.com");
		
		grpSelectProd.setStyle("height:69%; width:65%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		//grpSelectProd1.setStyle("height:70%; width:24%; left:74%; position:absolute;  overflow:auto");
		//bpPanel.setStyle(" width:28%;  position:absolute; right:1%; overflow:auto");
		//this.appendChild(bpPanel);
		
		grptotalPanel.setStyle(" width:28%;  position:absolute; right:1%; overflow:auto");
		//this.appendChild(grptotalPanel);
		
		confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		Grid parameterLayout1 = new Grid();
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
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				confirmPanel.setEnabled("Ok", true);
			}
			else
			{
				confirmPanel.setEnabled("Ok", true);
			}
		}		
		else
		{
			confirmPanel.setEnabled("Ok", true);
		}
		confirmPanel.setEnabled("Ok", true);
	}	//	createMainPanel
	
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
	
	private void grandtotDisplay(){
		
		grptotalPanel.getChildren().clear();
		Rows rows = null;
		Row row1 = null;
		//Grid grptotalPanelLayout = new Grid();
		Grid grptotalPanelLayout = GridFactory.newGridLayout();
		grptotalPanel.appendChild(grptotalPanelLayout);
		rows = grptotalPanelLayout.newRows();
		row1 = rows.newRow();
		
		totLabel.setValue("Sub Total");
		totLabel.setStyle("font-size: 12px;color:#666699;font-weight: bold;");
		row1.setStyle("background: white");
		row1.appendCellChild(totLabel,1);
		totValueLabel.setValue("0.00");
		totValueLabel.setStyle("font-size: 18px");
		row1.appendCellChild(totValueLabel.rightAlign(),2);
		
		row1 = rows.newRow();
		taxLabel.setValue("Total Tax");
		taxLabel.setStyle("font-size: 12px;color:#666699;font-weight: bold;");
		row1.setStyle("background: white");
		row1.appendCellChild(taxLabel,1);
		taxValueLabel.setValue("0.00");
		taxValueLabel.setStyle("font-size: 18px");
		row1.appendCellChild(taxValueLabel.rightAlign(),2);
			
		row1 = rows.newRow();
		gndtotLabel.setValue("Grand Total");
		gndtotLabel.setStyle("font-size: 12px;color:#666699;font-weight: bold;");
		row1.setStyle("background: white");
		row1.appendCellChild(gndtotLabel,1);
		gndtotValueLabel.setValue("0.00");
		gndtotValueLabel.setStyle("font-size: 18px");//;color:#666699;font-weight: bold;
		row1.appendCellChild(gndtotValueLabel.rightAlign(),2);
		
		
	}
	


	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		Object orgFieldValue = orgField.getValue();
		if(orgFieldValue !=null)
		{
			AD_Org_ID=Integer.valueOf( orgFieldValue+"").intValue();
			setOrgID(AD_Org_ID);
		}
		if (source instanceof Checkbox)
		{
			//confirmPanel.setEnabled("Ok", true);
				cmd_selectLine(source);
			
		}	//	JCheckBox or JRadioButton

		//	OK
		else if (source == srcbtn)
		{
			findSalesOrder();
		}
		else if (source == locatorField)
		{
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();

			}
		}
		//2024-07-06 shanzida
		else if (source == VtypeSearch)
		{	
			ListItem listVtype = VtypeSearch.getSelectedItem();
			KeyNamePair VtypeFieldKeyNamePair = null;
			Object VtypeFieldvalue=null;
			if (listVtype != null)
			{
				VtypeFieldKeyNamePair = (KeyNamePair)listVtype.getValue();
				VtypeFieldvalue= VtypeFieldKeyNamePair.getKey();
				Vtype_id = String.valueOf(VtypeFieldKeyNamePair+""); //Integer.valueOf(VtypeFieldvalue+"").intValue();
				System.out.println(Vtype_id);

			}
		}

		//2024-09-23
		else if (source == bpSearchField)
		{	
			ListItem listbpSearchField = bpSearchField.getSelectedItem();
			KeyNamePair bpSearchFieldKeyNamePair = null;
			Object bpSearchFieldvalue=null;
			if (listbpSearchField != null)
			{
				bpSearchFieldKeyNamePair = (KeyNamePair)listbpSearchField.getValue();
				bpSearchFieldvalue= bpSearchFieldKeyNamePair.getKey();
				LoadUnload_ID = Integer.valueOf(bpSearchFieldvalue+"").intValue();
				System.out.println(LoadUnload_ID);

			}
		}
		//2024-09-23
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(productList.size()!=0)
				shipment_isCheck();	
			else{
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
			}
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
			System.out.println("AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");
			
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				enableOK();
			}
		}
	}	
	int p_M_InOut_ID=0;
	int p_M_PriceList_ID=0;
	HashMap  totMap=new HashMap ();
	private Boolean check_avala_product(int m_pro_ID,BigDecimal qty){
		
		
		//MProduct bproduct=new MProduct(Env.getCtx(),m_product,null);
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		Boolean is_Ok=false;
		//attributeset
		sql = new StringBuffer("");
	//	sql.append("SELECT coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end) ,0)  AS QtyAvailable "
		sql.append( "SELECT " +
				"coalesce(sum( s.qtyonhand ) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID)" +
				" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				//" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +loginWarHouse +
				" AND l.M_Locator_ID=" + M_Locator_ID +
				//" and asi.M_AttributeSetInstance_ID!=0"+
				//"  and s.qtyonhand!=0 "+
				" group by s.M_Product_ID " +
				" ");

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
					if((cQty.compareTo(Env.ZERO)==1)||(cQty.compareTo(qty)>-1)){
						if(qty.compareTo(cQty)!=1)
							is_Ok=true;
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//return cQty;
	
		
		return is_Ok;
		
	}
	
	
	private Boolean product_AttributeIns_ID(int m_pro_ID,BigDecimal qty){

		attributeset.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		documentno =movementSearch.getValue();
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,s.M_AttributeSetInstance_ID, " +
				"coalesce(sum( s.qtyonhand ) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				//" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +loginWarHouse +
				" AND l.M_Locator_ID=" +M_Locator_ID +
				" and s.M_AttributeSetInstance_ID!=0"+
			//	" and asi.M_AttributeSetInstance_ID!=0"+
			//	"  and s.qtyonhand!=0 "+
				" group by s.M_Locator_ID,s.M_AttributeSetInstance_ID " +
				"order by s.M_AttributeSetInstance_ID");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if((rs.getBigDecimal(3)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));
			
					System.out.println("order Product----------------------"+line);
					attributeset.add(line);
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return true;
	
	}
	
	private void shipment_isCheck() {


		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered=false;
			return ;
		}

		if(c_order_ID()==0){
			FDialog.error(m_WindowNo, form, "Error", "No Document found.");
			isEntered=false;
			return ;
		}
		
		//====== Shipment and invoice date must be greater or equal to sales order date
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		MOrder mOrder = new MOrder(Env.getCtx(), c_order_ID, null);// added 080713 for activity--By
		Timestamp orderDate  = mOrder.getDateOrdered();
		orderDate= Util.removeTime(orderDate);
		DateTrx= Util.removeTime(DateTrx);
		
		if(DateTrx.before(orderDate)) {			
			FDialog.error(m_WindowNo, form, "Error", "Shipment and Invoice date must be greater or equal to Sales Order date.");
			isEntered = false;
			return;			
		}
		
		if(M_Locator_ID<1){
			FDialog.error(m_WindowNo, form, "Error", "select Locator name");
			isEntered=false;
			return ;
		}
		totalqty.clear();
		for(int i=0;i<productList.size();i++){
			boolean found=false;
			Vector ProductLine=(Vector)productList.get(i);
			for(int ii=0;ii<totalqty.size();ii++){
				Vector ProductLine1=(Vector)totalqty.get(ii);
				int p1=(Integer) ProductLine.get(2);
				int p0=(Integer) ProductLine1.get(0);
				if(p1==p0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Not valid Sales Order.");
					isEntered=false;
					return ;
				}
				
			}
			if(found==false){
				Vector<Object> line = new Vector<Object>();
				
				line.add((Integer) ProductLine.get(2));
				line.add((BigDecimal)ProductLine.get(3));
				totalqty.add(line);
			}	
		}
		
		for (int i = 0; i < productList.size(); i++)
		{
			Vector ProductLine=(Vector)productList.get(i);

			if (isSelectionSelected(m_selectionList.get(i))){
				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				BigDecimal shipqty= (BigDecimal)movQty.getValue();
				if(!(shipqty.compareTo(Env.ZERO)==1)){
					FDialog.error(m_WindowNo, form, "Error", "Shipment Qty Must be Grater Then Zero.<br>Product :  "+String.valueOf(ProductLine.get(1)));
					return ;
				}
				BigDecimal ordqty=(BigDecimal) ProductLine.get(3);
				BigDecimal alrshipqty=(BigDecimal) ProductLine.get(4);
				ordqty=ordqty.subtract(alrshipqty);
				if(shipqty.compareTo(ordqty)==1){
					FDialog.error(m_WindowNo, form, "Error", "Shipment Qty Must be less Than or Equal Remaining (Order Qty-Delivered Qty).<br>Product :  "+String.valueOf(ProductLine.get(1)));
					return ;
				}
					
			}
		}
		
		for(int i=0;i<productList.size();i++)
		{
			Vector ProductLine=(Vector)productList.get(i);
			if (isSelectionSelected(m_selectionList.get(i))){
				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				BigDecimal shipqty= (BigDecimal)movQty.getValue();
				boolean is_avl= check_avala_product( (Integer) ProductLine.get(2),shipqty);
				if(is_avl==false){
					FDialog.error(m_WindowNo, form, "Error", "Product:"  +ProductLine.get(1)+"<br> not Available.");
					isEntered=false;
					return ;
				}
				
			}
		}

		
		if(productList.size()!=0){
			System.out.println("");
			Vector ProductLine1=(Vector)productList.get(0);
			documentno =movementSearch.getValue();
			BigDecimal totalQty=Env.ZERO;
			String givenProductList_msg="<br><b><font size=2>Confirm Request Qty.</font></b><br><table border='1'>" +
					"<tr BGCOLOR='#FFFF00'><td><font size=1> "+"Document No:"+"</font></td><td colspan=2><font size=1>"+documentno+"</font></td></tr>" +
					"<tr BGCOLOR='#FFFF00'><td><font size=1> "+"Customer:"+"</font></td><td colspan=2><font size=1>"+String.valueOf(ProductLine1.get(9))+"</font></td></tr>" +
					"<tr tr BGCOLOR='#87AFC7'><td><font size=1>Product Code</font></td><td><font size=1>ProductName</font></td><td><font size=1>Qty</font></td></tr>";
			try 
			{
			for(int i=0;i<productList.size();i++)
			{
				if (isSelectionSelected(m_selectionList.get(i))){
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal shipqty= (BigDecimal)movQty.getValue();
					
					Vector ProductLine=(Vector)productList.get(i);
					String string=String.valueOf(ProductLine.get(1));
					String[] parts = string.split("-");
					String part1 = parts[0]; 
					String part2 = parts[1];
					totalQty=totalQty.add(shipqty);
					givenProductList_msg=givenProductList_msg+"<tr><td><font size=-2>"+part1+"</font></td><td><font size=-2>"+part2+"</font></td><td><font size=-2>"+shipqty+"</font></td></tr>";
					
				}
			}
			givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"+totalQty+"</font></td></tr>";
			givenProductList_msg=givenProductList_msg+"</table>";
		}
			catch (Exception e11) 
			{
				e11.printStackTrace();
				System.out.println("e11"+e11.getMessage());
			}
			
			if(totalQty.compareTo(Env.ZERO)!=1){
				FDialog.error(m_WindowNo, form, "Error", "Total Qty zero not allow .");
				return;
			}
			
	
			try {
				FDialog.ask(m_WindowNo, form,givenProductList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									completeShipment();
								} 
								catch (Exception e) {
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
	int c_order_ID=0;
	private int c_order_ID(){

		c_order_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append(
				"select C_order_ID from  C_order where documentno='"+documentno+
				"' and docstatus='CO'"+  
				"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				c_order_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		

		return c_order_ID;
	
	}
	String mInoutDocNo_str="";
	private void completeShipment(){
		

		try
		{
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;
				return ;
			}
			int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			if(M_Locator_ID<1){
				FDialog.error(m_WindowNo, form, "Error", "select Locator name");
				isEntered=false;
				return ;
			}
			
			totalqty.clear();
			for(int i=0;i<productList.size();i++){
				boolean found=false;
				Vector ProductLine=(Vector)productList.get(i);
				for(int ii=0;ii<totalqty.size();ii++){
					Vector ProductLine1=(Vector)totalqty.get(ii);
					int p1=(Integer) ProductLine.get(2);
					int p0=(Integer) ProductLine1.get(0);
					if(p1==p0){
						FDialog.error(m_WindowNo, form, "Error", "Not valid Sales Order.");
						isEntered=false;
						return ;
					}
				}
				if(found==false){
					Vector<Object> line = new Vector<Object>();
					
					line.add((Integer) ProductLine.get(2));
					line.add((BigDecimal)ProductLine.get(3));
					totalqty.add(line);
				}
				
				
			}
			
			
			for(int i=0;i<productList.size();i++)
			{
				Vector ProductLine=(Vector)productList.get(i);
				if (isSelectionSelected(m_selectionList.get(i))){
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal shipqty= (BigDecimal)movQty.getValue();
					boolean is_avl= check_avala_product( (Integer) ProductLine.get(2),shipqty);
					if(is_avl==false){
						FDialog.error(m_WindowNo, form, "Error", "product not Available.");
						isEntered=false;
						return ;
					}
					
				}
			}
			
			
			MBPartner mBPartner=null;
			Vector ProductLine=(Vector)productList.get(0);
			mBPartner=new MBPartner(ctx, (Integer) ProductLine.get(10), null);
			//  Organization
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 
			 if(c_order_ID()==0){
					FDialog.error(m_WindowNo, form, "Error", "No Document found.");
					isEntered=false;
					return ;
				}
			//===============================Save=============================
			 	mInoutDocNo_str="";
				boolean isSalesOrderCreated=false;
				BigDecimal TotalQty=Env.ZERO;
				BigDecimal TotalSalesQty=Env.ZERO;
				
				String productName="";
				MProduct product1=null;
				
				int minoutId=0;
				Savepoint sp1=null;
			try{

				boolean isAtLeastOneSelected=false;
				String description="";
				MOrder mOrder=null;
				MInOutExt mInout=null;
				
				BigDecimal grandTotal=Env.ZERO;

				String m_attributesetInsFromId_str="";
				int M_AttributeSetInstance_ID =0;					
				BigDecimal salesQty=Env.ZERO;
				int M_Product_ID = 0;
				boolean IsSOTrx=true;
				if(productList!=null)
				{
			      	trx=null;
			      	trx = Trx.get(Trx.createTrxName(trxName), true);
			      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			      	trx.getConnection().setAutoCommit(false);
			      	sp1=trx.setSavepoint("sp1");
			      	
			      	mInout=new MInOutExt(Env.getCtx(), 0, trx.getTrxName());
					if(description !=null && (description.equals("null") || description.equals("")))
					{
						description=description+"";
					}
					else
					{
						description=description+"\n";
					}
					mInout.setIsSOTrx(IsSOTrx);
					String descriptn="";
					String regNo=  RegNoSearch.getValue();
					descriptn= (String)textboxdescription.getValue();
					mInout.setDescription("Feed Shipment Customization: "+descriptn);
					
					//mInout.setDescription(description);
					mInout.setBPartner(mBPartner);
					mInout.setDocAction(mInout.DOCACTION_Complete);
					mInout.setIsApproved(true);
					mInout.setDeliveryRule(mOrder.DELIVERYRULE_Availability);
					mInout.setC_Order_ID(c_order_ID);
					mInout.setSendEMail(false);
					mInout.setAD_Org_ID(AD_Org_ID);
					mInout.setM_Warehouse_ID(loginWarHouse);
					mInout.setDateAcct(DateTrx);
					mInout.setMovementDate(DateTrx);
					mInout.setMovementType("C-");
					mInout.setC_DocType_ID(1000011);//3.5+3.6 same MMShipment
					mInout.setDeliveryRule("A");
					mInout.setDeliveryViaRule("P");
					//mInout.setDocStatus("CO");
					mInout.setFreightCostRule("I");
					mInout.setIsInDispute(false);
					mInout.setIsInTransit(false);
					mInout.setIsPrinted(false);
					mInout.setPriorityRule("5");
					mInout.setProcessed(false);
					//2024-07-07 added by shanzida
					mInout.setVehicle_Reg_No(regNo);
					mInout.setVehicle_Type(Vtype_id);
					if(LoadUnload_ID>1){
						mInout.setLoadUnLoad_BP_ID(LoadUnload_ID);
					}
					//2024-07-07
					
					boolean isSaveSO=mInout.save();
					minoutId=mInout.get_ID();

					if(!isSaveSO)
					{
						System.out.println("Sales Order not saved");
					}
					else
					{
						isSalesOrderCreated=true;
						minoutId=mInout.get_ID();
						mInoutDocNo_str=mInout.getDocumentNo();
						global_Info="Shipment Document No: "+mInoutDocNo_str+" ";
						//global_Info=" Shipment R: "+mInoutDocNo_str;
						
					}
				}
				System.out.println("mSalesOrderId::"+minoutId);
				int LineNo=10;
				int createdLine=0;
				BigDecimal lineNetAmt=Env.ZERO;
				
				for (int i = 0; i < productList.size(); i++)
				{	
					if (isSelectionSelected(m_selectionList.get(i))){
						WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
						BigDecimal shipqty= (BigDecimal)movQty.getValue();
						
						attributeset.clear();
						Vector ProductLinen=(Vector)productList.get(i);
						product_AttributeIns_ID( (Integer) ProductLinen.get(2),shipqty);
						BigDecimal setqty=Env.ZERO;
						BigDecimal remqty=shipqty;
						Boolean isEnter=true;
						//BigDecimal qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
						//remqty=new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
						//if (isSelectionSelected(cb_deleteList.get(i)))
						for (int j = 0; (j < attributeset.size())&&(isEnter==true); j++)
						{
							Vector attributesetLine=(Vector)attributeset.get(j);
							BigDecimal lineqty=(BigDecimal)attributesetLine.get(2);
							if(remqty.compareTo(lineqty)==1){
								isEnter=true;
								setqty= lineqty;
								remqty=remqty.subtract(lineqty);
							}//
							else{
								isEnter=false;
								setqty= remqty;
							}//
						
						
							
							Vector shipmentlineProductLine=(Vector)productList.get(i);
							MOrderLine mOrderLine=null;
							MInOutLine mInoutLine=null;
							boolean isSave_mInoutLineLine=false;
							
							mInoutLine=new MInOutLine(mInout);
							String aaa= String.valueOf(shipmentlineProductLine.get(11));
							mInoutLine.setC_OrderLine_ID(Integer.parseInt(aaa));
							mInoutLine.setAD_Org_ID(AD_Org_ID);
							aaa= String.valueOf(shipmentlineProductLine.get(2));
							mInoutLine.setM_Product_ID(Integer.parseInt(aaa));
							//mInoutLine.setM_AttributeSetInstance_ID((Integer) attributesetLine.get(1));
							mInoutLine.setM_AttributeSetInstance_ID(0);
							
							//BigDecimal salesQty1 =Env.ZERO;
							//salesQty1 = new BigDecimal(((Textbox)shipmentQtyList.get(i)).getValue());
							mInoutLine.setQtyEntered(setqty);
							mInoutLine.setMovementQty(setqty);
							mInoutLine.setLine(LineNo);
							//mInoutLine.setC_UOM_ID(1000000);
							mInoutLine.setIsInvoiced(false);
							mInoutLine.setIsDescription(false);
							mInoutLine.setM_Locator_ID(M_Locator_ID);
							mInoutLine.setProcessed(false);
							isSave_mInoutLineLine=mInoutLine.save();
							info="";
							if(!isSave_mInoutLineLine)
							{
								isSalesOrderCreated=false;
								System.out.println("SO Line not saved yyy");
								info=info+"\n<font color=red size=3>Error : SalesOrder :"+mInoutDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
								"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
							}//
							else
							{
								LineNo +=10;
								createdLine +=1;
							}//
	
	
							if(!isSave_mInoutLineLine)
							{
								isSalesOrderCreated=false;
								System.out.println("SO Line not saved");
								info=info+"\n<font color=red size=3>Error : SalesOrder :"+mInoutDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
								"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
							}//
						}//
							
					}//
				}
				//start processes
				System.out.println("WShipment run process 1 start");
				boolean isUpdateSO=false;
				
				if(minoutId >0)
				{
					//m_C_Order_ID=minoutId;

						if(!info.contains("Error"))
						{	
							mInout.setDocAction(mInout.DOCACTION_Complete);
							//mInout.setC_BPartner_Location_ID(C_BPartner_Location_ID);
							boolean isProcessed=false;
							isProcessed=mInout.processIt(mInout.DOCACTION_Complete);
							//all process
							if(!mInout.save())
							{	
								System.out.println("Shipment Order not Updated.");
								info=info+"\n<font color=red size=3>Error : Shipment :"+mInoutDocNo_str+" Not Saved & Not Completed.\n"+"" +
								"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
							}
							else
							{
								isUpdateSO=mInout.save();
								if(!isUpdateSO)
								{
									System.out.println("Sales Order not Updated.");
									info=info+"\n<font color=red size=3>Error : Shipment :"+mInoutDocNo_str+" Not Saved & Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
								}
								
		
							}
						}
						else
						{
							System.out.println("Error");
							isSave=false;
						}
				}
				System.out.println("Shipment run process 1 end\n\n\n\n\n\n======================================");
				trx.getConnection().commit();
				p_M_InOut_ID=minoutId;
				if(p_M_InOut_ID!=0){
					createInvoice();
					if(!info.contains("Error")){
						FDialog.info(m_WindowNo, form, global_Info);
						clearAll();
					}
					//p_M_InOut_ID=0;
				}

				


		
			}//try
			catch (Exception e)
			  {

				isSave=false;
				System.out.println("Excep"+e.getMessage());

				if(sp1 !=null)
				{
					System.out.println("Role backing ");
					try
					{
						trx.getConnection().rollback(sp1);
					}
					catch(Exception e1)
					{
						System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(m_WindowNo, form, info);
					System.out.println("Role backed ");
					//return;
				}
			
			  }
			finally{
				if(trx != null)
					  trx.close();
				if(info.contains("Error")){
					FDialog.info(m_WindowNo, form, "Shipment Not Save");
				}
				
			 }
			
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Shipment Not Save");
		}
		
	}
/*
 * createInvoice
 */
	String global_Info="";
	private void createInvoice(){

		
		if (p_M_InOut_ID == 0)
			throw new IllegalArgumentException("No Shipment");
		MInOut ship = new MInOut (Env.getCtx(), p_M_InOut_ID, null);
		if (ship.get_ID() == 0)
			throw new IllegalArgumentException("Shipment not found");
		if (!MInOut.DOCSTATUS_Completed.equals(ship.getDocStatus()))
			throw new IllegalArgumentException("Shipment not completed");
		
		MInvoice invoice = new MInvoice (ship, null);
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		// Should not override pricelist for RMA
		if (p_M_PriceList_ID != 0 && ship.getM_RMA_ID() != 0)
			invoice.setM_PriceList_ID(p_M_PriceList_ID);

		//if (p_InvoiceDocumentNo != null && p_InvoiceDocumentNo.length() > 0)
		//	invoice.setDocumentNo(p_InvoiceDocumentNo);
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		if (!invoice.save())
			throw new IllegalArgumentException("Cannot save Invoice");
		MInOutLine[] shipLines = ship.getLines(false);
		for (int i = 0; i < shipLines.length; i++)
		{
			MInOutLine sLine = shipLines[i];
			MInvoiceLine line = new MInvoiceLine(invoice);
			line.setShipLine(sLine);
			if (sLine.sameOrderLineUOM())
				line.setQtyEntered(sLine.getQtyEntered());
			else
				line.setQtyEntered(sLine.getMovementQty());
			line.setQtyInvoiced(sLine.getMovementQty());
			if (!line.save())
				throw new IllegalArgumentException("Cannot save Invoice Line");
		}
		String inv= invoice.getDocumentNo();
		invoice.setDocAction(invoice.DOCACTION_Complete);
		
		
		boolean isProcessed=false;
		trx=null;
		Savepoint sp1=null;
		try{
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			trx.getConnection().setAutoCommit(false);
			sp1=trx.setSavepoint("sp1");
			//invoice.save();
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			if(isProcessed){
				//String inv= invoice.getDocumentNo();
				invoice.setDocStatus("CO");
				invoice.save();
				System.out.println("invoice no---------------------  "+inv);
				String sms="";
				trx.getConnection().commit();
				sms=" OrderId: "+p_M_InOut_ID +"   Invoice: "+inv;
				global_Info=global_Info+"<br> Invoice Document No : "+inv;
				//FDialog.info(m_WindowNo, this, global_Info);
				System.out.println("invoice no---------------------  "+global_Info);
				isShipment=false;
				isSalseOrder=false;
				clearAll();
			}
		}
		catch (Exception ex) {
		isSave=false;
		
			if(sp1 !=null)
			{
				System.out.println("Role backing ");
				try
				{
					trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Excep111"+e1.getMessage());
				}
				System.out.println("Role backed ");
				//return;
			}
		
		}

	
	}
	
	/**
	 * release M_Storage() reserved Qty
	 */
	
	private void clearAll(){
		createMainPanel();
		enterDateList.clear();
		shiftList.clear();
		m_SelectList.clear();
		productList.clear();
		confirmPanel.setEnabled("Ok", true);
		movementSearch.setValue("");
	}
	boolean IsSOTrx=false;
	String MovementType="";

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();
		
		Object locatorFieldvalue =null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
		}

		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   }
		confirmPanel.setEnabled("Ok", OK);
	}
	

	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selectLine (Object source){
		

		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				movQty.setReadWrite(selected);	
				return;
			}
		}
		
	
	}

	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected

	/*
	 * 
	 * getProduct
	 */
	int M_Product_ID=0;
	String pname="";
	int line_No=0;
	int m_locator_id=0;
	/*
	 * 
	 * 
	 */
	ArrayList productdata=new ArrayList();

	/*
	 * 
	 * Display Product
	 */
	
	private int getBarcode_Num=0;	
	BigDecimal prodenterQty=Env.ZERO;
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value != null)
		{	
		}
			
			
		
		}   //  
	/*
	 * Display Grand total 
	 * 
	 */
	
	private GridWindow m_mWindow = null;
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * 
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	

	/*
	 *
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	private String isPeriodOpen() //throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	/*
	 * 
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}

	
	/*
	 * Get description
	 */
	public String getDescription()
	{
		return description;
	}
	
	/*
	 * set description
	 */
	public void setDescription(String desc)
	{
		description=desc;
	}

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	

}
