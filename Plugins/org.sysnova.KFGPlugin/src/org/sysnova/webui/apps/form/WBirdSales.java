
package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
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
//import org.compiere.apps.ProcessCtl;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog1;

import org.compiere.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MRole;
import org.compiere.model.X_T_ProductionData;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.ASyncProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.libero.model.MPPOrder;
import org.sysnova.webui.factory.BirdSales;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * @Ayesha
 * This WBirdSales is for Bird Sale Std Cost

 */

public class WBirdSales  extends BirdSales implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}
	
	private String			m_trxName = null;	
	private MProduct m_product;
	private BigDecimal m_qty = Env.ONE;
	private static CLogger log = CLogger.getCLogger(WIntercompanyBirdSales.class);	
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_selectionList1 = new ArrayList();
	private ArrayList m_qtyList = new ArrayList();
	private ArrayList m_attrList = new ArrayList();
	private ArrayList <Integer> Day = new ArrayList <Integer>();
	private ArrayList<String> FlockList = new ArrayList<String>();	
	//private ArrayList SalesData = new ArrayList();	
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<Integer> orderList = new ArrayList<Integer>();
	private ArrayList<Integer> attributesetInstanceIdList= new ArrayList<Integer>();	
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label chargeLabel = new Label();
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();
	private WSearchEditor bpartnerSearch = null;
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private int 		    m_AD_Process_ID;
	private String		    m_Name = null;
	private StringBuffer	m_messageText = new StringBuffer();
	private String          m_ShowHelp = null; // Determine if a Help Process Window is shown
	private boolean m_valid = true;
	private ProcessInfo m_pi = null;
	private int m_tableId;
	private int m_recordId;
	//private ProcessParameterPanel parameterPanel1 = null;
	private ASyncProcess m_ASyncProcess = null;
	Checkbox isDefault = new Checkbox();
	////////////////////////////////////////////////////////////////////////
	Trx trx = null;
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	
	GridField m_gridField=null;
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int m_C_BPartner_ID=0;
	private int Charge_ID=0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList<Textbox> m_SalesQtyList = new ArrayList<Textbox>();
	private String info="";	
	private HashMap<Checkbox, Vector > SalesData=new HashMap<Checkbox, Vector >();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();	
	private Listbox chargeField = new Listbox();
	private Listbox pricelistField = new Listbox();
	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Row summaryRow=null;	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	private int ad_warehouse_id=0;	
	private Label dateLabel = new Label();
	private Label pricelistLabel = new Label("Default PriceList");
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; 
	boolean isSave=false; 
	boolean isSave1=false;
	String versionNo="v 1";
    int AD_Client_ID=0;
	int orgID=0;
	boolean isEntered=false; 
	private String description;
	private HashMap summaryMap=new HashMap();
	Grid summaryLayout = GridFactory.newGridLayout();
	Rows summaryRows = summaryLayout.newRows();
	/////////////////////////////////////////////////////////////
	private ArrayList<Textbox> m_totalweightList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_priceList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_totalpriceList = new ArrayList<Textbox>();
	
	//////////////////////////////////////////
	
	public WBirdSales()
	{
	
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 int StatusID =getStatusID();
			 if(StatusID==0)
			 {	 
				 createSelectionPanel();
			 }
			 else if(StatusID==1)
			 {
				 createSelectionPanel1();	 
			 }
			 else if(StatusID==2)
			 {
				 createSelectionPanel2();
			 }
			//	Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init

	
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		
		if (m_selectionList != null)
			m_selectionList.clear();
		
		
		if (m_selectionList1 != null)
			m_selectionList1.clear();
		
		if (m_productList != null)
			m_productList.clear();
		
		if (m_qtyList != null)
			m_qtyList.clear();
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();		

		if (productList != null)
			productList.clear();

		if (orderList != null)
			orderList.clear();

		if (FlockList != null)
			FlockList.clear();

		if (Day != null)
			Day.clear();
		
		if (m_attrList != null)
			m_attrList.clear();
		
		if (m_SalesQtyList != null)
			m_SalesQtyList.clear();
		
		if (SalesData != null)
			SalesData.clear();
		
		
		
	}	//	dispose

	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		int AD_Column_ID = 1001321; //AD_Column_ID=1001321;
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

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
              else
              {
              	//System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
              }
          }
	     }
		 
		 if(AD_Org_ID>0) 
		 {
				KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
				if(keyNamePair!=null && keyNamePair.length==2)
				{
					status_id=2;
				}
				else
				{
					status_id=1;
				}
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);
	}   //  dynParameter



	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization"); 
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		chargeLabel.setValue("Charge");
		wareHouseLabel.setValue("WareHouse");
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));		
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
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
	
		KeyNamePair[] wareHouseKeyNamePair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, ""));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        wareHouseKeyNamePair=retValue;

		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("200px");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
				
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);				
		//row1 = rows.newRow();

		KeyNamePair[] locatorKeyNamePair = null ;
		ArrayList<KeyNamePair> locatorlist = new ArrayList<KeyNamePair>();
		locatorlist.add (new KeyNamePair(-1, ""));
        KeyNamePair[] locatorRetValue = new KeyNamePair[locatorlist.size()];
        locatorlist.toArray(locatorRetValue);
        locatorKeyNamePair=locatorRetValue;

		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		locatorField.setWidth("200px");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(bpartnerLabel,1);		
		row1.appendCellChild(bpartnerSearch.getComponent(),2);
		bpartnerSearch.addValueChangeListener(this);		
		
		KeyNamePair[] chargeKeyNamePair = getcharges();
		chargeField.setRows(1);
		chargeField.setMold("select");
		
		for (int i = 0; i < chargeKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeKeyNamePair[i].getName(), chargeKeyNamePair[i]);
		}
		row1.appendCellChild(chargeLabel,1);
		row1.appendCellChild(chargeField,2);
		chargeField.setWidth("150px");
		chargeField.addEventListener(Events.ON_SELECT, this);
	
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);	
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	private void createSelectionPanel1()
	{
		orgLabel.setValue("Org"); 
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		chargeLabel.setValue("Charge");
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		wareHouseLabel.setValue("WareHouse");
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
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
					
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("200px");
		
		int wareHouseId=0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
			}

		}		
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);	
		
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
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
			
		row1 = rows.newRow();

		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),2);
		bpartnerSearch.addValueChangeListener(this);
		
		KeyNamePair[] chargeKeyNamePair = getcharges();
		chargeField.setRows(1);
		chargeField.setMold("select");
//		chargeField.setName("selectionLicator");
		
		for (int i = 0; i < chargeKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeKeyNamePair[i].getName(), chargeKeyNamePair[i]);
		}
		row1.appendCellChild(chargeLabel,1);
		row1.appendCellChild(chargeField,2);
		chargeField.setWidth("150px");
		chargeField.addEventListener(Events.ON_SELECT, this);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel1

	
	
	private void createSelectionPanel2()
	{
		orgLabel.setValue("Org"); 
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		chargeLabel.setValue("Charge");
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);		
		wareHouseLabel.setValue("WareHouse");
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
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("300px");
		
		int wareHouseId=0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				ad_warehouse_id=wareHouseId;
			}
		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);		
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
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
		
		/*row1.appendCellChild(dateLabel);
		row1.appendCellChild(dateField.getComponent()); */
		
		row1 = rows.newRow();
		
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),2);
		bpartnerSearch.addValueChangeListener(this);
		
		KeyNamePair[] chargeKeyNamePair = getcharges();
		chargeField.setRows(1);
		chargeField.setMold("select");
//		chargeField.setName("selectionLicator");		
		for (int i = 0; i < chargeKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeKeyNamePair[i].getName(), chargeKeyNamePair[i]);
		}
		row1.appendCellChild(chargeLabel,1);
		row1.appendCellChild(chargeField,2);
		chargeField.setWidth("150px");
		chargeField.addEventListener(Events.ON_SELECT, this);		

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel2
	
	
	private KeyNamePair[] getcharges() 
	{
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); 
		String sql = "select c_charge_id, name from c_charge where ad_client_id="+AD_Client_ID
				+" and name = 'Other Income - Others' "
				+ "  order by name";
			System.out.println("sql: "+sql);
			return DB.getKeyNamePairs(sql, true);
	}
	/*	private KeyNamePair[] getpricelist()
		{
			AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); 
			String sql = ""
				+"SELECT M_PriceList_ID,Name  FROM  M_PriceList  " +
						"WHERE  AD_Client_ID="+AD_Client_ID
						+" AND Name='IC Transfer - Commercial Rate' AND isActive='Y' ";
			//System.out.println("sql"+sql);
			return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
				sql, "M_PriceList", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
		}	//	getpricelist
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
	
	
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); 
		
		String sql =  
				" select distinct( p.M_Locator_ID), l.value "
				+" from t_productiondata t join pp_order p "
				+" on(t.pp_order_id= p.pp_order_id) "
				+" join m_locator l on(l.m_locator_id=p.m_locator_id) "
				+" where  p.docstatus='CO' and p.ad_client_id="+AD_Client_ID+" and  l.M_Warehouse_ID="+wareHouseId
				+" order by l.value";				/*""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value";	*/					
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	

	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_selectionList1.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();
		m_attributesetInsList.clear();  
		summaryMap.clear();
		productList.clear();
		orderList.clear();
		FlockList.clear();
		Day.clear();
		m_attrList.clear();
		SalesData.clear();
		
		m_totalweightList.clear();
		m_priceList.clear();
		m_totalpriceList.clear();
		
		
		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:38%; width:97%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		confirmPanel.setStyle("position:absolute; top:80%;left: 80%; overflow:auto");
		form.appendChild(confirmPanel);
		//this.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				addProductLines(m_product, m_qty);
				//confirmPanel.setEnabled("Ok", true);
			}
			else
			{
				//confirmPanel.setEnabled("Ok", true);
			}
		}		
		else
		{
			//confirmPanel.setEnabled("Ok", true);
		}
	}	//	createMainPanel

	
	public void addProductLines (MProduct product, BigDecimal qty)
	{
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}

	/*	if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}
		*/
		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
		productList.clear();
		productList=this.getProductList(AD_Org_ID,M_Locator_ID,ad_warehouse_id);
		
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			Label t=new Label("Select");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Manufacturing order");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Product");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Flock");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Day");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Batch No.");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,4);
			
			t=new Label("AvailableQty");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Bird Sales Qty");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Total Bird weight(KG)");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Price Per KG");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Total Price");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:98%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);

			/*	Label m_AvlQty_str= (Label)m_qtyList.get(i);
				String m_AvlQty= m_AvlQty_str.getValue();
				 BigDecimal AvlQty=new BigDecimal(m_AvlQty);
				 if(AvlQty.signum()>-1)
				 {	
					 total_AvlQty=total_AvlQty.add(AvlQty);
				 }*/
			}

			/*summaryRow =summaryRows.newRow();
			Label a=new Label("GrandTotal:"+total_AvlQty);
			a.setStyle("color:green;font-size:10pt");
			summaryRow.appendChild(a);
			if(summaryMap !=null && summaryMap.size()>0)
			{	
				summaryRow=summaryRows.newRow();
				t=new Label("Total");
				t.setStyle("font-weight:bold");
				summaryRow.appendChild(t);
				
				Set entries = summaryMap.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      Vector v1=new Vector();
			      v1=(Vector)entry.getValue();
			      String prodVal=(String)v1.get(0);
			      BigDecimal qty1=(BigDecimal)v1.get(1);
			      summaryRow=summaryRows.newRow();
			      t=new Label(prodVal+"="+qty1+"");
			      t.setStyle("color:blue;font-size:10pt");
			      summaryRow.appendChild(t);
			    }
			}
			productListPanel.appendChild(summaryLayout);*/
			//log.fine("#" + productList.size());
		}
	}	//	

	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID, int ad_warehouse_id)
	{
		ArrayList data=new ArrayList();
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); 
		
		String sql = "select  t.m_product_id, t.pp_order_id, t.flock, t.m_attributesetinstance_id, "
				+"	t.t_productiondata_id, (select max(day) from  t_productiondata  "
				+"	where flock= t.flock and m_product_id =  t.m_product_id and pp_order_id= t.pp_order_id) as day"
				+"	from pp_order p join t_productiondata t on(p.pp_order_id=t.pp_order_id)  "
				+"	join  m_attributesetinstance m on( t.m_attributesetinstance_id= m.m_attributesetinstance_id) "
				+"	where p.m_warehouse_id ="+ad_warehouse_id
				+"	and p.docstatus ='CO' "
				+"	and p.ad_client_id= "+AD_Client_ID
				+"	and p.AD_Org_ID= "+AD_Org_ID
				+"	and p.m_locator_id= "+M_Locator_ID
				+"	and  t.description='FlockInitialization'  and t.isprocessed='N' "
				+"	group by t.flock, p.pp_order_id, p.m_product_id, p.qtyordered,t.t_productiondata_id "
				+"	order by t.flock,t.m_product_id ";

			System.out.println("getProductList sql.toString()$$$$$$$$$$$$::"+sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1)); //m_prouct_id	
					line.add(rs.getInt(2));//order_id
					line.add(rs.getInt(6));//day
					line.add(rs.getString(3));//flock
					line.add(rs.getInt(4));//m_attributesetinstance_id
					line.add(rs.getInt(5));//t_productiondata_id												
					data.add(line);	
				}
				rs.close();
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		System.out.println("data::"+data);
		return data;
	}

	
	
	private void addProductLine (Vector productLine)
	{
		int productId=Integer.valueOf( productLine.get(0)+"").intValue();	
		MProduct product = new MProduct(Env.getCtx(),productId,null);		
		int order_id=Integer.valueOf( productLine.get(1)+"").intValue();	
		MPPOrder order = new MPPOrder(Env.getCtx(),order_id, get_TrxName());
		int production_id= Integer.valueOf( productLine.get(5)+"").intValue();
		String flock = productLine.get(3)+"";
		BigDecimal availableQty= executeQuantityQuery(M_Locator_ID,ad_warehouse_id,AD_Org_ID,order_id,production_id,flock,productId);
		//BigDecimal availableQty=(BigDecimal)productLine.get(2);		
		int day=Integer.valueOf( productLine.get(2)+"").intValue();			
		int attributesetInstanceId=Integer.valueOf( productLine.get(4)+"").intValue();	
		attributesetInstanceIdList.add(attributesetInstanceId);		
		MAttributeSetInstance mAttributeInstance=new MAttributeSetInstance(ctx,attributesetInstanceId,null);
		if (product == null)
			return;
		addDisplay (product,order,availableQty,day,flock,mAttributeInstance);
	}	//	addProductLine
	
	private BigDecimal executeQuantityQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID, int orderID, int production_id, String flock, int prod_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal Qty= Env.ZERO;
		
		String sql = "	select COALESCE(issue.qty,0),COALESCE(t.mortalityqty,0) "
					+"	from pp_order p "
					+"	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
					+"	join t_product_issue issue on(issue.t_productiondata_id=t.t_productiondata_id) "
					+"	where p.m_warehouse_id ="+ad_warehouse_id  
					+"	and p.ad_client_id="+AD_Client_ID+" and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id="+m_Locator_ID +" and t.description='FlockInitialization' " 
					+"	and p.pp_order_id= "+orderID+"	and t.isprocessed='N' and t.flock ='"+flock+ "' and t.m_product_id = "+prod_id
					+" 	and issue.description = 'FlockInitialization'";
		
		System.out.println("sql"+sql);		
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Qty= rs.getBigDecimal(1).subtract(rs.getBigDecimal(2));
			}			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		/******************** other quantity ,mortalityqty,saleQty, moveQty*************************/
		String sql2 =" select COALESCE(sum(mortalityqty),0), COALESCE(sum(saleqty),0), COALESCE(sum(movementqty),0) "
					+"	from pp_order p "
					+"	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
					+"	where p.m_warehouse_id ="+ad_warehouse_id  
					+"	and p.ad_client_id="+AD_Client_ID+" and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id= "+m_Locator_ID 
					+"	and p.pp_order_id="+ orderID 
					+"  and t.isprocessed='Y' "
					+"  and t.description != 'FlockInitialization' "
					+"  and t.flock ='"+flock+"' and t.m_product_id = "+prod_id;
				
		System.out.println("sql"+sql2);		
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql2.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(3).signum()<0 )
				{
					Qty =Qty.add(rs.getBigDecimal(3));
					Qty=Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2)));
				}
				else
				{
					Qty =Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2))).add(rs.getBigDecimal(3));
				}
			}			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}		
		return Qty;		
	}

	
	private void addDisplay (MProduct product,MPPOrder order,BigDecimal availableQty,int day,String flock,MAttributeSetInstance mAttributeInstance)
	{
		productRow =productRows.newRow();
		//select 
		boolean selected = false;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		cb.addEventListener(Events.ON_CLICK, this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);

		Label labelorder = new Label(order.getDocumentNo());
		//labelorder.setWidth("20px");
		productRow.appendCellChild(labelorder,2); // from mo
		orderList.add(order.getPP_Order_ID());
				
		String pvalue = product.getValue().substring(0, (product.getValue().length()) - 3);
		String str = String.format("%03d", day);					
		Label labelprod = new Label(pvalue+str);
		//labelprod.setWidth("30px");
		productRow.appendCellChild(labelprod,2); // product
		m_productList.add(product.getM_Product_ID());
			
		Label labelf = new Label(flock);
		//labelf.setWidth("30px");
		productRow.appendCellChild(labelf,1); // flock
		FlockList.add(flock);
		
		Label labelday = new Label(day+"" );
		//labelday.setWidth("30px");
		productRow.appendCellChild(labelday,1); // day
		Day.add(day);
								
		Label m_attr = new Label();
		m_attr.setValue(mAttributeInstance.getDescription());
		//m_attr.setWidth("30px");
		productRow.appendCellChild(m_attr,4); //attribute
		m_attrList.add(m_attr);
		
		Label m_qty = new Label();
		m_qty.setValue(availableQty+"");
		//m_qty.setWidth("30px");
		productRow.appendCellChild(m_qty,2); //available qty
		//m_qty.setReadonly(true);
		m_qtyList.add(m_qty);
	
		Textbox salesQty = new Textbox();
		salesQty.setValue("0");
		//salesQty.setWidth("70px");
		salesQty.setEnabled(selected);
		productRow.appendCellChild(salesQty,2);
		m_SalesQtyList.add(salesQty); //salesQty
		salesQty.addEventListener(Events.ON_CHANGE, this);
		if(availableQty.signum()!=1)
		{
			cb.setEnabled(false);
			salesQty.setEnabled(false);
		}
		/*	else
		{
			Vector v=new Vector();
			BigDecimal sumQty=Env.ZERO;
			BigDecimal qty2=availableQty;
			if(summaryMap.containsKey(""+product.getM_Product_ID()))
			{
				v=(Vector)summaryMap.get(""+product.getM_Product_ID());
				BigDecimal qty1=Env.ZERO;
				qty1=(BigDecimal)v.get(1);
				sumQty=qty1.add(qty2);
				v.set(1,sumQty);
			}
			else
			{
				sumQty=qty2;
				v.add(0, product.getValue());
				v.add(1,sumQty);
				summaryMap.put(""+product.getM_Product_ID(), v);
			}
		}*/
		
		Textbox totaweightQty = new Textbox();
		totaweightQty.setValue("0");
		//salesQty.setWidth("70px");
		totaweightQty.setEnabled(selected);
		productRow.appendCellChild(totaweightQty,2);
		m_totalweightList.add(totaweightQty); //salesQty
		totaweightQty.addEventListener(Events.ON_CHANGE, this);
		
		Textbox price = new Textbox();
		price.setValue("0");
		//salesQty.setWidth("70px");
		price.setEnabled(selected);
		productRow.appendCellChild(price,2);
		price.addEventListener(Events.ON_CHANGE, this);

		m_priceList.add(price); //salesQty
		
		Textbox totalpricebox = new Textbox();
		totalpricebox.setValue("0");
		//salesQty.setWidth("70px");
		totalpricebox.setReadonly(true);
		productRow.appendCellChild(totalpricebox,2);
		m_totalpriceList.add(totalpricebox); //salesQty
	}	//	addDisplay

	
	@SuppressWarnings("unchecked")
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
		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);		
			enableOK();			
		}	//	JCheckBox or JRadioButton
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
				createMainPanel();
				enableOK();
			}
		}		
		else if (source == chargeField)
		{
			ListItem listitemcharge = chargeField.getSelectedItem();
			Object chargeFieldvalue =null;
			KeyNamePair chargeFieldKeyNamePair = null;
			if (listitemcharge != null)
			{
				chargeFieldKeyNamePair = (KeyNamePair)listitemcharge.getValue();
				chargeFieldvalue= chargeFieldKeyNamePair.getKey();
				Charge_ID=Integer.valueOf( chargeFieldvalue+"").intValue();
				//createMainPanel();
				enableOK();
			}
		}
		else if (source == wareHouseField)
		{
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorField.removeAllItems();
			dispose();
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();				
				if(ad_warehouse_id >0)
				{
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouse_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		}		
		else if (source instanceof Textbox) 
		{						
			for (int i = 0; i < m_SalesQtyList.size(); i++)
			{
				if(source == m_SalesQtyList.get(i))
				{
					Checkbox cb= (Checkbox)m_selectionList.get(i);
					int order_id = orderList.get(i);
					int prod_id= m_productList.get(i);					
					Label m_qty= (Label) m_qtyList.get(i);
					BigDecimal avlQty= new BigDecimal(m_qty.getValue());					
					String fl =FlockList.get(i);
					int day = Day.get(i);
					int attributeset_id= attributesetInstanceIdList.get(i);
					Textbox qty= (Textbox) m_SalesQtyList.get(i);
					BigDecimal saleQty= new BigDecimal(qty.getValue());
					
					Textbox weightbox= (Textbox) m_totalweightList.get(i);
					BigDecimal weight= new BigDecimal(weightbox.getValue());
					
					Textbox pricebox= (Textbox) m_priceList.get(i);
					BigDecimal price= new BigDecimal(pricebox.getValue());
					
					Textbox totalpricebox= (Textbox) m_totalpriceList.get(i);
					//BigDecimal totalprice= new BigDecimal(totalpricebox.getValue());
					
					if(saleQty.compareTo(avlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "SalesQty should not be greater than available Qty");
						return;
					}	
					
					BigDecimal totalprice = saleQty.multiply(price);
					totalpricebox.setValue(totalprice+"");
					m_totalpriceList.set(i, totalpricebox);
					
					Vector<Object> line = new Vector<Object>();
					line.add(order_id);
					line.add(prod_id);
					line.add(avlQty);
					line.add(fl);
					line.add(day);
					line.add(attributeset_id);
					line.add(saleQty);	
					line.add(weight);	
					line.add(price);	
					line.add(totalprice);	
					SalesData.put(cb, line);
				}
				
				if(source == m_priceList.get(i))
				{
					Textbox totalpricebox= (Textbox) m_totalpriceList.get(i);
					Textbox qty= (Textbox) m_SalesQtyList.get(i);
					BigDecimal saleQty= new BigDecimal(qty.getValue());
					
					Textbox pricebox= (Textbox) m_priceList.get(i);
					BigDecimal price= new BigDecimal(pricebox.getValue());
					
					BigDecimal totprice = saleQty.multiply(price);
					totalpricebox.setValue(totprice+"");
					m_totalpriceList.set(i, totalpricebox);
					
					Checkbox cb= (Checkbox)m_selectionList.get(i);
					
					if(SalesData.containsKey(cb))
					{
						Vector data = (Vector)  SalesData.get(cb);	
						data.set(9, totprice);
						data.set(8,price);
						SalesData.put(cb, data);
					}
				}
				
				if(source == m_totalweightList.get(i))
				{
					Textbox weightbox= (Textbox) m_totalweightList.get(i);
					BigDecimal weight= new BigDecimal(weightbox.getValue());
					
					Checkbox cb= (Checkbox)m_selectionList.get(i);
					
					if(SalesData.containsKey(cb))
					{
						Vector data = (Vector)  SalesData.get(cb);	
						data.set(7, weight);					
						SalesData.put(cb, data);
					}
					
				}
			}		
		}	
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
			//if(isEntered==false) {
				//isEntered=true;	
				check();
			//}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				enableOK();
			}
		}
	}	//	actionPerformed
	
	private void check() throws Exception 
	{		
		boolean isAtleastoneselected=false;
		for (int i=0;i<m_selectionList.size();i++) 
		{
			//check available qty  SalesData			
			Checkbox cb= (Checkbox)m_selectionList.get(i);
			
			if(SalesData.containsKey(cb))
			{
				isAtleastoneselected= true;
				Vector data = (Vector)  SalesData.get(cb);							
				BigDecimal saleQty= (BigDecimal) data.get(6);				
				BigDecimal avlQty= (BigDecimal) data.get(2);
				
				BigDecimal weight= (BigDecimal) data.get(7);
				BigDecimal price= (BigDecimal) data.get(8);

				if( saleQty.signum()<0 || saleQty.compareTo(avlQty)==1 ){
					FDialog.error(m_WindowNo, form, "SalesQty should not be greater than available Qty or 0");
					//isEntered=false;	
					return;
				}
				
				if( weight.compareTo(Env.ZERO)<=0 ){
					FDialog.error(m_WindowNo, form, "Total Bird weight(KG) should not be zero");
					//isEntered=false;	
					return;
				}
				
				if( price.compareTo(Env.ZERO)<=0 ){
					FDialog.error(m_WindowNo, form, "Price Per KG should not be zero");
					//isEntered=false;	
					return;
				}
			}
		}
		
		
		if(m_C_BPartner_ID <=0) {
			FDialog.error(m_WindowNo, form, "Select Business Partner");
			//isEntered=false;	
			return;
		}
		
		if(Charge_ID <=0) {
			FDialog.error(m_WindowNo, form, "Select Charge");
			//isEntered=false;	
			return;
		}
		
		if(isAtleastoneselected==false) {
			FDialog.error(m_WindowNo, form, "No record selected");
			//isEntered=false;	
			return;
		}
			
		
		
		try {
			FDialog.ask(m_WindowNo, form," Do you want to sale ?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								save_Sales();
								//isEntered=false;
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
	   	if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && 
			   (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)     )
	   	{
		   	OK=true;
	   	}
	   	else
	   	{
		   	OK=false;
	   	}
	   	confirmPanel.setEnabled("Ok", OK);
	}

	private void cmd_selection (Object source)
	{
		if ( m_selectionList.contains(source))
		{
			int i=m_selectionList.indexOf(source);
			boolean selected = isSelectionSelected(source);
			Textbox salesQty = (Textbox)m_SalesQtyList.get(i);
			
			Textbox weight = (Textbox)m_totalweightList.get(i);
			Textbox price = (Textbox)m_priceList.get(i);
			
			
			if(selected)
			{
				//m_selectionList1.add(source);
				salesQty.setEnabled(selected);	
				weight.setEnabled(selected);
				price.setEnabled(selected);
			}								
			else
			{
									
				salesQty.setValue("0");
				salesQty.setEnabled(selected);
				weight.setValue("0");
				weight.setEnabled(selected);
				price.setValue("0");
				price.setEnabled(selected);
			}				
			return;
		}
	}	//	cmd_selection

	
	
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


	private void save_Sales() throws Exception
	{
		//Timestamp now = new Timestamp(System.currentTimeMillis());
		//get dated timestamp
		Timestamp DateTrx = (Timestamp)dateField.getValue();		
		//  Organization
		Object orgFieldvalue  = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
		//  Locator
		Object locatorFieldvalue =null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		int M_Locator_ID=0;
		String locatorName_from="";
		if (listitem != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			locatorName_from=locatorFieldKeyNamePair.getName();
		}
		if(locatorFieldvalue!=null)
		{
			M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
		}
		
		//WareHouse
		Object wareHouseFieldvalue =null;
		ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		int M_Warehouse_ID=0;
		if (wareHouse_listitem != null)
		{
			wareHouseFieldKeyNamePair = (KeyNamePair)wareHouse_listitem.getValue();
			wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
		}
		if(wareHouseFieldvalue!=null)
		{
			M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue+"").intValue();
		}

		boolean isSalesOrderCreated=false;
		BigDecimal TotalQty=Env.ZERO;
		BigDecimal TotalSalesQty=Env.ZERO;
		String productName="";
		MProduct product1=null;
		int mSalesOrderId=0;
		Savepoint sp1=null;
		String salesOrderDocNo_str="";
		//validations
		boolean isAtLeastOneSelected=false;
		HashMap priceMap=new HashMap(); 
		MOrder mOrder=null;
		try
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("--Bird Sales---"), true);		      	
	      	trx.start();
	      	if (trx.isActive())
	      	{
				set_TrxName(trx.getTrxName());
	      	}
	      	else
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Data Not Save");
				return;
			}
								
		    if(trx.isActive())
		    {
		    	boolean isCommit= true; 		    	
		    	BigDecimal QtyInternalUse=Env.ZERO;
		    	int C_DocType_ID=0;
		    	boolean IsSOTrx=true;
		    	String docNo = null;		    	
		    	String description= "Bird Sale_"+DateTrx;
		  		    	
		    	MInvoice mInvoice=new MInvoice(Env.getCtx(), 0, get_TrxName());
		      	mInvoice.setDescription(description);
		      	mInvoice.setIsSOTrx(IsSOTrx);
		      	MBPartner partner = new MBPartner(Env.getCtx(), m_C_BPartner_ID, get_TrxName()); 
		      	
		      	mInvoice.setBPartner(partner);//Gazipur Lab Customer;
		      	mInvoice.setDocStatus(mInvoice.DOCSTATUS_Drafted);
		      	mInvoice.setDocAction(mInvoice.DOCACTION_Complete);
		      	mInvoice.setC_DocTypeTarget_ID(1000002);//AR Invoice
		      	mInvoice.setIsApproved(true);
		      	mInvoice.setPaymentRule("P");
		      	mInvoice.setC_DocType_ID(0);//new
		      	mInvoice.setAD_Org_ID(AD_Org_ID);
		      	mInvoice.setDateOrdered(DateTrx);
		      	mInvoice.setDateAcct(DateTrx);
		      	//mInvoice.setPOReference(global_Info);
		      	//mInvoice.setM_PriceList_ID(p_M_PriceList_ID); //kg_Sales
		        docNo = mInvoice.getDocumentNo();
				if(!mInvoice.save()) {
					isCommit =false;
					isSave=false;
					info=info+"\n<font color=red size=3>Error : Invoice Not Save.\n"+"" +
							"\n Role BackPlease Contact System Admin\n";
					//System.out.println("Sales Order not saved");
				}
				else
				{
					int LineNo=10;
					int createdLine=0;
					BigDecimal lineNetAmt=Env.ZERO;
					BigDecimal setqty=Env.ONE;
					
					for (int i = 0; i < m_selectionList.size() && isCommit; i++)
					{
						if(isSelectionSelected(m_selectionList.get(i)))
						{
							Object source= m_selectionList.get(i);
							//MInvoiceLine mInvoiceLine=null;
							int inv_product_id = 0;
							BigDecimal totprice = Env.ZERO;
							
							if(SalesData.containsKey(source) )
							{
								Vector productline= SalesData.get(source);
					    		int order_id = Integer.valueOf(productline.get(0)+"").intValue();		
					    		int M_Product_ID = Integer.valueOf(productline.get(1)+"").intValue();
					    		MProduct product = new MProduct(Env.getCtx(),M_Product_ID,null);		

					    		inv_product_id=M_Product_ID;
					    		BigDecimal avalQty= (BigDecimal) productline.get(2);					    		
					    		String flock= productline.get(3)+"";
					    		int day = Integer.valueOf(productline.get(4)+"").intValue();					    		
					    		int M_AttributeSetInstance_ID = Integer.valueOf(productline.get(5)+"").intValue();					    		
					    		BigDecimal saleQty= (BigDecimal) productline.get(6);	
					    		totprice= (BigDecimal) productline.get(9);	
					    		
					    		BigDecimal price= (BigDecimal) productline.get(8);	
					    		BigDecimal weight= (BigDecimal) productline.get(7);	
					    		
					    		String Desc = "Product: "+product.getValue()+"-"+product.getName()+"; SaleQty: "+saleQty+"; Price: "+ price;
					    		/***********price=???*************/					    		
					    		setqty=saleQty;
					    		
					    		if(saleQty.compareTo(Env.ZERO)==1)
								{						    			
					    			MInvoiceLine mInvoiceLine=new MInvoiceLine(mInvoice);
									mInvoiceLine.setAD_Org_ID(AD_Org_ID);
									//mInvoiceLine.setM_Product_ID(inv_product_id);
									mInvoiceLine.setQty(1);
									mInvoiceLine.setLine(LineNo);
									mInvoiceLine.setAD_Org_ID(AD_Org_ID);
									mInvoiceLine.setC_Tax_ID(1000001);//Standard
									mInvoiceLine.setPrice(totprice);
									mInvoiceLine.setPriceActual(totprice);
									mInvoiceLine.setPriceList(totprice);
									mInvoiceLine.setPriceLimit(totprice);
									mInvoiceLine.setC_Activity_ID(1000002); //========others
									mInvoiceLine.setC_Charge_ID(Charge_ID);
									//mInvoiceLine.setDescription(Desc);
									if(!mInvoiceLine.save()) {
										isCommit=false;
										info=info+"\n<font color=red size=3>Error : Invoice line Not Save.\n"+"" +
												"\n Role BackPlease Contact System Admin\n";
									}									
									else
									{
										//Get LineNetAmt for Header Update
										lineNetAmt=mInvoiceLine.getLineNetAmt();
										//grandTotal=grandTotal.add(lineNetAmt);
										LineNo +=10;
										createdLine +=1;
										mInvoiceLine.setDescription("Invoice ID:"+mInvoice.getC_Invoice_ID()+"- line:"+mInvoiceLine.get_ID()+"; "+Desc);
										if(!mInvoiceLine.save()) {
											isCommit=false;
											info=info+"\n<font color=red size=3>Error : Invoice line Not Save.\n"+"" +
													"\n Role BackPlease Contact System Admin\n";
										}
									}																	
													    		
					    		/***************entry into temporary table*************/
					    		X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(), 0,	get_TrxName());
					    		Production.setM_Product_ID(M_Product_ID);
					    		Production.setPP_Order_ID(order_id);
								Production.setQty(avalQty.subtract(saleQty));
								Production.setMortalityQty(Env.ZERO);
								Production.setSaleQty(saleQty);
								Production.setFlock(flock);
								Production.setDay(day);
								Production.setPrice(price);
								Production.setWeight(weight);
								Production.setDescription("Sale at DAY: "+day+" _ "+DateTrx+"_SaleQty: "+saleQty+". C_Invoice_ID ="+mInvoice.getC_Invoice_ID() );
								Production.setisProcessed(true);//mayBE false???????
								if(!Production.save()){
									isCommit=false;
									info=info+"\n<font color=red size=3>Error : Production data Not Save.\n"+"" +
											"\n Role BackPlease Contact System Admin\n";
								}
								
								}
							}							
						}						
					}	//	for all bom lines
					
					if(isCommit == true)
					{	
						mInvoice.setDocAction(mInvoice.DOCACTION_Complete);
						boolean isProcessed=false;
						isProcessed=mInvoice.processIt(mInvoice.DOCACTION_Complete);
						if(isProcessed == false)
						{
							//isSave=false;
							isCommit=false;
						}
						if(isCommit == true )//&& isSave == true)
						{
							mInvoice.setDocStatus(mInvoice.DOCSTATUS_Completed);
							if(!mInvoice.save())
							{
								//isSave=false;
								isCommit=false;
							}
							if(isCommit == true )//&& isSave == true)
							{
								//makePayment();
								//makeSampleRegistration();
							}
						}
					}
				}
				if (isCommit == true) 
				{
					trx.commit();
					info=info+"Invoice Number:" +mInvoice.getDocumentNo();
					FDialog.info(m_WindowNo, form, "info", info);
					SessionManager.getAppDesktop().closeActiveWindow();
				}
				else
				{
					isCommit = false;
					try {
					trx.rollback();
					} catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
					FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					FDialog.info(m_WindowNo, form, "info", info);
				}
		  	}
		    else // Tranasaction is not active
			{
			    System.out.println("Error :Transaction "+trx.getTrxName()+" is unable to Active.Please try again.");
			    isSave1=false;
			    info="<font color=red >Error :Transaction: "+trx.getTrxName()+" is unable to Active.Please try again.</font>";	
			}
		}
		catch(Exception e)
		{
			isSave1=false;
			System.out.println("Intercompany bird sales Excep"+e.getMessage());
			System.out.println("mSalesOrderId::"+mSalesOrderId);
			try
			{
				trx.rollback();
			}
			catch(Exception e1)
			{
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");				
			info="\n<font color=red >Error: SalesOrder "+salesOrderDocNo_str+" Not Saved & Not Completed.</font>\n"+"";			
		}//catch end
		finally
		{
			if(trx !=null)
			{
				trx.close();				
				set_TrxName(null);
			}
			trx = null;   
		}
	}	

	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
			
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
				
				KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
				wareHouseField.removeAllItems();
				locatorField.removeAllItems();
				dispose();
				for (int i = 0; i < keyNamePair.length; i++)
				{
					wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
			}
			else
			{
				AD_Org_ID=0;
			}
		}
		if((""+name).equals("M_Locator_ID"))
		{
			M_Locator_ID=Integer.parseInt((""+value));
		}
		
		
		if (name.equals("C_BPartner_ID"))
		{
			bpartnerSearch.setValue(value);
			m_C_BPartner_ID = ((Integer)value).intValue();			
		}		
	}   //  vetoableChange
	
		
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI
	
	
	private String isPeriodOpen() throws Exception
	{		
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_SalesOrder))
		{
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}
		
	public int getStatusID()
	{
		return statusID;
	}
		
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	public int getOrgID()
	{
		return orgID;
	}
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
	public BigDecimal priceCalculation(int M_Product_ID,int M_AttributeSetInstance_ID)
	{
		BigDecimal totalPrice=Env.ZERO;
		BigDecimal productCost=Env.ZERO;
		productCost=getProductCost(M_Product_ID,M_AttributeSetInstance_ID);
		C_KFG_org_parameters cKFG_org_parameters=new C_KFG_org_parameters(ctx, null,null);
		BigDecimal orgMarkup=cKFG_org_parameters.getOrg_markup(AD_Org_ID, AD_Client_ID);
		BigDecimal percentedVal=Env.ZERO;
		if(orgMarkup !=null)
		{
			percentedVal=getPercentValue(productCost,orgMarkup);
			if(percentedVal !=null)
			{
				totalPrice=productCost.add(percentedVal);
			}
			else
			{
				totalPrice=productCost;
			}
		}
		else
		{
			totalPrice=productCost;
		}
		return totalPrice;
	}
	
	public BigDecimal getProductCost(int M_Product_ID,int M_AttributeSetInstance_ID)
	{
		BigDecimal currentCost=Env.ZERO;
		MProduct product=new MProduct(ctx,M_Product_ID,null);
		String C_AcctSchema_ID_str =Msg.translate(Env.getCtx(), "$C_AcctSchema_ID");
		int C_AcctSchema_ID=Integer.parseInt(C_AcctSchema_ID_str);
		MAcctSchema as =new MAcctSchema(ctx,C_AcctSchema_ID,null);
		String costingMethod=null;
		boolean zeroCostsOK=true;
		MCost mCost=new MCost(ctx,0,null);
		currentCost=mCost.getCurrentCost (product,M_AttributeSetInstance_ID,as, AD_Org_ID, costingMethod,Env.ONE, 0,zeroCostsOK, null,"",0);
		return currentCost;
	}

		
	public BigDecimal getPercentValue(BigDecimal value,BigDecimal percent)
	{
		BigDecimal percentedVal=Env.ZERO;
		BigDecimal onehundred = new BigDecimal(100);
		BigDecimal multiplier=Env.ZERO;
		if(value.compareTo(Env.ZERO)>0)
		{	
			multiplier=percent;
			multiplier = multiplier.divide(onehundred, 6, BigDecimal.ROUND_HALF_DOWN);
		}
		percentedVal= multiplier.multiply(value);
		percentedVal=percentedVal.divide(Env.ONE, 2, BigDecimal.ROUND_HALF_UP);
		return percentedVal;
	}
	
	
	public void printShipment() 
	{
		//String b="Shipment/Receipt: 552234 ( - Counter Document: Shipment/Receipt=1004180) - Invoice: 101796 (- Counter Document: Invoice=1002882) - Counter Document: Order=803497";
		int firstPosition=0;
		int secondPosition=0;
		String documentNo="0";
		int M_InOut_ID = 0;
		StringBuffer sql = new StringBuffer("");
		String str=getDescription();
		//System.out.println("str::"+str);
		//String str=b;
		try
		{
			firstPosition=str.indexOf(":");
			secondPosition=str.indexOf("(");
			documentNo=str.substring(firstPosition+1,secondPosition);
			documentNo=documentNo.trim();
			sql.append(
			"SELECT"+ 
			//-- M_InOut_ID
			" M_InOut_ID"+  //1
			" FROM M_InOut "+
			//get documentNo
			" WHERE " +
			" documentno = '"+documentNo+"' " +
			 "");
			//System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
			//log.fine("SQL=" + sql.toString());
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				M_InOut_ID=rs.getInt(1);
			}
			//25 Aug 09
			String sql1="";
			sql1=	"UPDATE M_InOut " +
					"SET Description='"+str+"'" +
					" WHERE " +
					"M_InOut_ID="+M_InOut_ID+"";
			//System.out.println("sql1::"+sql1);
			int no = DB.executeUpdate(sql1, null);
			//System.out.println("no::"+no);
			rs.close();
			pstmt.close();
			//System.out.println("M_InOut_ID::"+M_InOut_ID);			
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("M_InOut_ID="+M_InOut_ID);
					
		if(M_InOut_ID !=0)
		{
			//System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.SHIPMENT, M_InOut_ID, false);
		}
		else
		{
			System.out.println("#######################################################Not printed");
		}
	}
	
	
	public String getDescription()
	{
		return description;
	}
	
	
	public void setDescription(String desc)
	{
		description=desc;
	}
	
		
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;
	    try {
	        bd.toBigIntegerExact();
	        ret = true;
	    } catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx
	
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
}