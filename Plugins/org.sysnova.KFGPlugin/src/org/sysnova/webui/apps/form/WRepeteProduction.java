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
 * 	WProduction
 *  * This class represents the Production Form 
 *
 * The form is comprised of two parts.
 * The upper portion is used for design view
 * The lower portion is used for different functinalities.
 * 		1.Save m_production
 * 		2.Save m_productionplan
 * 		3.Save m_productionline
 * 		4.Run M_Production_Run process
 * 
 * 
 * @author	Muntasim Munim
 * @date	May 25 , 2008
 * method call by shyamal on: 24-02-16
*/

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
import java.util.Properties;
import java.util.TreeMap;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.editor.WAddProductEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WRepeteProductionEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.minigrid.IDColumn;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.ProductCost;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.wf.MWorkflow;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.libero.model.MPPOrder;
import org.libero.process.CreatePPOrderIssueAndReceipt;
import org.sysnova.webui.factory.RepeteProduction;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;


import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.Callback;

/*
 * 
 * @version v 1.4.1 2010/12/21 07:00 PM priyanka@Sysnova
 */
public class WRepeteProduction extends RepeteProduction implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WRepeteProduction.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MWindow                 */
	private GridWindow m_mWindow = null;
	
	/** GridController          */
//	private ADTabpanel  m_gridController = null;
	/** MTab pointer            */
	private GridTab m_mTab = null;

	private MQuery m_staticQuery = null;
	
	/** Other parameters   */
	//10 may change
//	Trx trx = null;
//	String trxName="ProductionTrx";
	
	///////////////////////////////////////////////////////////////////////////////
	//String trxName="FeedProductionTrx";
	String trxName="KFdPrd"; // 18 Nov 09
	//Trx trx = Trx.get(Trx.createTrxName(trxName), true);
	Trx trx = null;// 29 July 09
	
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	
	GridField m_gridField=null;
	
	private Groupbox xtaProdMainPanel = new Groupbox();
	//private VerticalBox xtaProdSubPanel = new VerticalBox();//22-03-09
	private Groupbox xtaProdSubPanel = new Groupbox();//22-03-09
    /** Button to add extra product*/
    private Button addbtn = new Button("AddProduct");
    ArrayList extraProductList=new ArrayList();
    
    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Label wareHouseLabel = new Label();
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	int ad_warehouse_id=0;
	int M_Product_ID = 0;
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	private String info="";
	int M_Production_ID=0;
	//private Splitter splitPane	= new Splitter();
	HashMap givenProductList_hm=new HashMap();
	int statusID=0; //17 june 09
	boolean isSave=false; // 12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 1.0 2009/08/04"; //04 Aug 09
	String versionNo="v 1.4.1 2010/12/21"; //21 Dec 10 07:00 PM
	HashMap  totalQtyMap=new HashMap ();// 03 Sep 09
	private Combobox shift = new Combobox();
	private String 			m_Shift = null;
	ArrayList data=new ArrayList();
	TreeMap<Integer, Vector> selections = new TreeMap<Integer, Vector>();
	TreeMap<Integer, Vector> productMap = new TreeMap<Integer, Vector>();
	private boolean			m_selectionActive = true;
	ArrayList issueData=new ArrayList();
	ArrayList issueData1=new ArrayList();

	/////////////////////////////////////////////////////////////
	
	public WRepeteProduction()
	{
		log.info("");
		try
		{
			 Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			//createSelectionPanel(true, true, true);
			 //17 June 09
			 int StatusID =getStatusID();
			 System.out.println("StatusID::"+StatusID);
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
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	/*
	protected void initForm()
	{
		log.info("");
		try
		{
			 Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			//createSelectionPanel(true, true, true);
			 //17 June 09
			 int StatusID =getStatusID();
			 System.out.println("StatusID::"+StatusID);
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
		//sizeIt();
	}*/	//	init

	
	
	/**
	 * 	addXtraProductPanel
	 */
	public void addXtraProductPanel()
	{
		xtaProdMainPanel.getChildren().clear();
		String tooltiptext="Add the extra products that is needed for the production for this line.";
		addbtn.setTooltiptext(tooltiptext);
		addbtn.setStyle("height: 3px; color: blue; font-style: oblique;background:#99ffff");//rifat
		xtaProdMainPanel.appendChild(addbtn);
		addbtn.addEventListener(Events.ON_CLICK, this);
		
		form.appendChild(xtaProdMainPanel); //top:25%;
		xtaProdMainPanel.setStyle("height:302px; width:100%; color: red; font-style: oblique;position:absolute; top:27% ;left:49%; overflow:auto;");//rifat
		//"height:67%; width:45%;
		///form.appendChild(confirmPanel);//rifat off

		reloadXtraProduct();
	}

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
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
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Organization
		
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		
	//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//dateField.addValueChangeListener(this); //17 June 09
		//17 June 09
		 int status_id=0;
		 for (int i = 0; i < orgLookup.getSize(); i++)
	     {
          Object obj = orgLookup.getElementAt(i);
          if (obj instanceof KeyNamePair)
          {
          	
              KeyNamePair lookupKNPair = (KeyNamePair) obj;
              int y=lookupKNPair.getKey();
              if(orgLookup.getSize()==2 && y!=-1)
              {
              	AD_Org_ID=lookupKNPair.getKey();
              }
              else
              {
              	//System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
              }
          }
	     }
		 
		 if(AD_Org_ID!=0)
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
				KeyNamePair[] productPair  = getProducts(AD_Org_ID);
				productField.removeAllItems();				
				for(int i=0; i<productPair.length; i++)
				{
					productField.appendItem(productPair[i].getName(), productPair[i]);
				}	
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);

	}   //  dynParameter
	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	//private void createSelectionPanel (boolean order, boolean invoice, boolean project) //17 June 09
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Selection"));
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		//parameterLayout.setHeight("100%");
		
		
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		//==============org==============
		row1 = rows.newRow();
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setWidth("200px");
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
//		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts(0);
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setTooltiptext("Produced Product");
		productField.setWidth("200px");

		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this);
		
		
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.setReadonly(true);
		productQty.addEventListener(Events.ON_CHANGE, this);
		productQty.setTooltiptext("Tons");
		
		
		row1 = rows.newRow();
		Label lblshift = new Label(Msg.translate(Env.getCtx(), "Shift"));
		shift.appendItem("A (6 AM-2 PM)");shift.appendItem("B (2 PM-10 PM)");shift.appendItem("C (10 PM-6 AM)");
		shift.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(lblshift,1);
		row1.appendCellChild(shift,2);

//		parameterPanel.setStyle("collapsible='true'");
//		selectionPanel.appendChild(splitPane);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	/*
	 * @date 17 June 09
	 */
	
	private void createSelectionPanel1()
	{
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Selection"));
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		//parameterLayout.setHeight("100%");
		
		
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		//==============org==============
		row1 = rows.newRow();
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		int wareHouseId=0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		//
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
			//01 Aug 09
			if(wareHouseKeyNamePair[1].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[1].getKey();
			}
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setWidth("200px");
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
//		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts(0);
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setTooltiptext("Produced Product");
		productField.setWidth("200px");
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this);
		
		
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.setReadonly(true);
		productQty.addEventListener(Events.ON_CHANGE, this);
		productQty.setTooltiptext("Tons");
		
		
		row1 = rows.newRow();
		Label lblshift = new Label(Msg.translate(Env.getCtx(), "Shift"));
		shift.appendItem("A (6 AM-2 PM)");shift.appendItem("B (2 PM-10 PM)");shift.appendItem("C (10 PM-6 AM)");
		shift.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(lblshift,1);
		row1.appendCellChild(shift,2);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel1

	
	/*
	 * @date 17 June 09
	 */
	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	private void createSelectionPanel2()
	{

		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Selection"));
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		//parameterLayout.setHeight("100%");
		
		
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		//==============org==============
		row1 = rows.newRow();
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),1);
		
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		int wareHouseId=0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				ad_warehouse_id=wareHouseId;//17 June 09
			}

		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel);
		row1.appendCellChild(wareHouseField,1);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setWidth("200px");
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
//		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,1);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts(0);
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,1);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setTooltiptext("Produced Product");
		productField.setWidth("200px");
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),1);
		dateField.addValueChangeListener(this);
		
		
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,1);
		productQty.setReadonly(true);
		productQty.addEventListener(Events.ON_CHANGE, this);
		productQty.setTooltiptext("Tons");
		
		
		row1 = rows.newRow();
		Label lblshift = new Label(Msg.translate(Env.getCtx(), "Shift"));
		shift.appendItem("A (6 AM-2 PM)");shift.appendItem("B (2 PM-10 PM)");shift.appendItem("C (10 PM-6 AM)");
		shift.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(lblshift,1);
		row1.appendCellChild(shift,1);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel2

	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	

	private KeyNamePair[] getProducts(int AD_Org_ID)
	{
		String sql=
		       " SELECT Distinct p.M_Product_ID,p.Value||'-'||p.name "
		      +" FROM "
		      +" T_Run r "
		      +" JOIN M_Product p on (r.m_product_id = p.m_product_id) "
		      +" WHERE r.processed = 'N' and r.ad_org_id="+AD_Org_ID+" ORDER BY 2 "
		      +"";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getProducts

	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" AND value not like '%Godown%'"  // 13 June 10
					+" ORDER BY Value";//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					//+" AND value like '%-RawMaterials%'" //std cost
					+" ORDER BY Value";	//17 June 09
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		totalQtyMap.clear();//03 Sep 09
		givenProductList_hm.clear();//03 Sep 09
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(grpSelectProd);//rifat
		grpSelectProd.setWidth("46%");//rifat
		addXtraProductPanel();    //===============================22 march
		//form.setBorder("normal");
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute;left: 80%; top:93%; overflow:auto");
		Caption title = new Caption("Select Product");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		grpSelectProd.setStyle("height:75%;");
		
		if (m_product != null && m_product.get_ID() > 0)
		{
			title.setLabel(m_product.getName());
			
			if (m_product.getDescription() != null && m_product.getDescription().length() > 0)
				;//form.setsetToolTipText(m_product.getDescription());
			
			addBOMLines(m_product, m_qty);
			enableOK();///////////18 june
		}
	}	//	createMainPanel

	/**
	 * 	Add BOM Lines to form.
	 * 	Called recursively
	 * 	@param product product
	 * 	@param qty quantity
	 */
	
	private void addBOMLines (MProduct product, BigDecimal qty)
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
		if(data.size() > 0)
		{
			data.clear();
		}
		
		grpSelectProd.appendChild(productListPanel);
		///productListPanel.setStyle("height:40px; width:100%; overflow:auto");
		productListPanel.setStyle("height:400px; width:100%; overflow:auto");//rifat
		productListPanel.appendChild(productLayout);
		
		
		executeQuery();
		if(data != null && data.size() > 0)
		{
			for (int i = 0; i < data.size(); i++)
			{
				Vector productLine=(Vector)data.get(i);
				addDisplay(productLine);
				//addDisplay(parentM_Product_ID, M_Product_ID, bomType, name, lineQty, M_ProductBOM_ID, mAttributeInstance)
				
			}
		}
		
		
	}	//	addBOMLines
	
	
	
	/**
	 *  Query Info
	 */
	private void executeQuery()
	{
		issueData.clear();//std cost
		Timestamp Date = (Timestamp)dateField.getValue();
		Date= Util.removeTime(Date);//=========Ayesha 20/06/2020
		
		BigDecimal productionQty =  Env.ZERO;
		
		String sql = 
			 " SELECT mp.m_product_id,mp.value||'-'||mp.name as product,round(sum(i.movementqty),4) as movementqty," 
			+" max(producedqty.productionqty) as productionqty "
			+" FROM "
			+" T_Run r "
			+" JOIN T_RunIngredient i on (r.t_run_id = i.t_run_id) "
			+" JOIN M_Product mp on (i.m_product_id = mp.m_product_id) "
			+" JOIN "
			+" (select round(sum(r.productionqty),4) as productionqty "
			+" FROM "
			+" T_Run r "
			+" WHERE "
			+" r.m_product_id = '"+m_product.get_ID()+"' "
			+" and r.movementdate = '"+Date+"' "
			+" and r.shift = '"+m_Shift+"' "
			+" and r.processed='N' and r.ad_org_id="+AD_Org_ID+") as producedqty on(1=1) "
			+" WHERE "
			+" r.m_product_id = '"+m_product.get_ID()+"' "
			+" and r.movementdate = '"+Date+"' "
			+" and r.shift = '"+m_Shift+"' "
			+" and r.processed='N' "
			+" and r.ad_org_id= "+AD_Org_ID+" "  
			+" group by mp.m_product_id,product "
			+" order by product"
		    +" ";
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(true));
				KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2)); //product_id,name
				line.add(pp); 
				line.add(rs.getBigDecimal(3));									 //movementqty
				productionQty = rs.getBigDecimal(4);
				data.add(line);
				
				//===========+Added by Shusmita=========
				Vector<Object> line1 = new Vector<Object>();
				line1.add(rs.getInt(1));
				line1.add(rs.getBigDecimal(3));									
				issueData.add(line1);
				//===========+Added by Shusmita=========
			}
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		productQty.setValue(productionQty+"");
	}
	

	
	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */
	
	private void addDisplay (Vector productLine)
	{
		int productId=0;
		String name = null;
		int parentM_Product_ID = 0;
		BigDecimal lineQty = Env.ZERO;
		
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		name = pp.getName();
		MProduct product = new MProduct(Env.getCtx(),productId,null);
		parentM_Product_ID = m_product.get_ID();
		lineQty = (BigDecimal)productLine.get(2);
		lineQty=lineQty.setScale(8, BigDecimal.ROUND_HALF_EVEN);//==============Ayesha 23/06/2020
		
		productRow =productRows.newRow();
				
		boolean selected = true;
		

			Checkbox cb = new Checkbox();
			//b.setLabel(title);
			String groupName = String.valueOf(parentM_Product_ID);
			Radiogroup group = (Radiogroup)m_buttonGroups.get(groupName);
			
			if (group == null)
			{
				log.fine("ButtonGroup=" + groupName);
				group = new Radiogroup();
				m_buttonGroups.put(groupName, group);
				cb.setChecked(true);
				group.appendChild(cb);
				cb.setEnabled(false);		//	select first one
			}
			else
			{
				cb.setChecked(true);
				group.appendChild(cb);
				cb.setEnabled(false);
				selected = false;
			}
			cb.addEventListener(Events.ON_CLICK, this);
			m_selectionList.add(cb);
			productRow.appendCellChild(cb,1);
		
			
		m_productList.add (new Integer(productId));
		Textbox qty = new Textbox();
		qty.setValue(lineQty.toString());
		qty.setEnabled(false);
		m_qtyList.add(qty);
		
		MProduct bproduct=new MProduct(Env.getCtx(),productId,null);
				
		Label label = new Label(name);
		productRow.appendCellChild(label,5);
		productRow.appendCellChild(qty,3);
		qty.setWidth("150px");
		
	}	//	addDisplay

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();

		//System.out.println("Event::"+source);
		
		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			if (source instanceof Radio)
			{
				//	find Button Group
				Iterator it = m_buttonGroups.values().iterator();
				
				while (it.hasNext())
				{
					Radiogroup group = (Radiogroup)it.next();
					Enumeration en = (Enumeration) group.getChildren();
				
					while (en.hasMoreElements())
					{
						//	We found the group
						if (source == en.nextElement())
						{
							Enumeration info = (Enumeration) group.getChildren();
							
							while (info.hasMoreElements())
							{
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}
			
			////////////////////////////////my enable okk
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
		//	Product / Qty
		else if (source == productField || source == productQty || e.getTarget() == shift )
		{
			//13 June 10
			if(shift.getSelectedIndex() >= 0)
				  m_Shift = shift.getSelectedItem().getLabel().substring(0,1);
			try
			{
				m_qty = new BigDecimal(productQty.getValue());
			}
			catch(Exception e1)
			{
				//NumberFormatException
				System.out.println("Exception:"+e1.getMessage());
				FDialog.error(m_WindowNo, form, "Error", "Give correct Qty Entry");
				isEntered=false;// 29 July 09
				return;
			}

			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			
			//std cost
			if (m_product.getM_AttributeSet_ID()<=0)
			{
				String msg= "Product: "+m_product.getValue()+"-"+m_product.getName()+"is not an Attribute Product";
				FDialog.error(m_WindowNo, form, "Error", msg);
				isEntered=false;// 29 July 09
				return;
			}
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
            MAcctSchema as = acctschemas[0];
            if(m_product.get_ID()>1) {
                String costingMethod = m_product.getCostingMethod(as);
                if (costingMethod == null)
                {
                    throw new AdempiereException("No Costing Method For Product: "+m_product.getValue()+"-"+m_product.getName());
                }
                if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
                    throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+m_product.getValue()+"-"+m_product.getName());
                }
                int M_AttributeSet_ID=m_product.getM_AttributeSet_ID();
                if(M_AttributeSet_ID<1) {
                    throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+m_product.getValue()+"-"+m_product.getName()+" <br> Please contact with IT dept.");
                }
                if(m_product != null && m_product.get_ID()>1 && m_product.isItem()){
                    BigDecimal cost=getCurrentcost(m_product,null);
                    if(cost.signum()!=1 ){
                        throw new AdempiereException("Product Standard Cost (Cost Element=Material) Not found. Product: " + m_product.getValue() + "-"+m_product.getName());
                    }
                }
            }
            //Rifat End 
			
			//std cost
			
			createMainPanel();
			clearXtaProdSubPanel();
			////////////////////////////////my enable okk
			enableOK();
		}
		if (source == addbtn)
		{
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
		   {
				int M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
				//WAddProductEditor WAddProductEditor=new WAddProductEditor(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList,null,false,"",M_Locator_ID);
				//WAddProductEditor1 WAddProductEditor=new WAddProductEditor1(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList,null,false,"",M_Locator_ID);
				//WAddProductEditor1 WAddProductEditor=new WAddProductEditor1(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList,null,false,"",M_Locator_ID);
				WRepeteProductionEditor WAddProductEditor=new WRepeteProductionEditor(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList,null,false,"",M_Locator_ID,AD_Org_ID);//05 Dec 10
				
				//====================Ayesha 21/06/2020
 				WAddProductEditor.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

					@Override
					public void onEvent(Event event) throws Exception {
						addXtraProductPanel();
					}
				});
 				//====================Ayesha 21/06/2020
				
		   }
		}
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			checkingStart();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed
	
	
	
	
	private void checkingStart() throws Exception 
	{
		boolean isOpen=isPeriodOpen();
         
		if(!isOpen){
		 Messagebox.show("Period is not opened yet,Can not continue.", "Error", Messagebox.OK, Messagebox.ERROR);		
		 return;
	     }
		
		Object org = orgField.getValue(); 
		if(org == null)
		{
			 Messagebox.show("Select Organization.", "Mandatory", Messagebox.OK, Messagebox.EXCLAMATION);
			 return;			
		}

		ListItem wareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		if(wareHouse != null) 
		{
			wareHouseFieldKeyNamePair = (KeyNamePair)wareHouse.getValue();
			ad_warehouse_id = wareHouseFieldKeyNamePair.getKey();
		}
		if(ad_warehouse_id == -1){
			 Messagebox.show("Select Warehosue.", "Mandatory", Messagebox.OK, Messagebox.EXCLAMATION);
			 return;
		}
		
		ListItem locator = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if(locator != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)locator.getValue();
			M_Locator_ID = locatorFieldKeyNamePair.getKey();
		}
		if(M_Locator_ID == -1){
			 Messagebox.show("Select Locator.", "Mandatory", Messagebox.OK, Messagebox.EXCLAMATION);
			 return;
		}
		
		ListItem product = productField.getSelectedItem();
		KeyNamePair productFieldKeyNamePair = null;
		if(product != null)
		{
			productFieldKeyNamePair = (KeyNamePair)product.getValue();
			M_Product_ID = productFieldKeyNamePair.getKey();
		}
		
		if(M_Product_ID == -1){
			 Messagebox.show("Select Product.", "Mandatory", Messagebox.OK, Messagebox.EXCLAMATION);
			 return;
		}
			
	
		if(shift.getSelectedIndex() >= 0)
		  m_Shift = shift.getSelectedItem().getLabel().substring(0,1);
		else {
			Messagebox.show("Select shift.", "Mandatory", Messagebox.OK, Messagebox.EXCLAMATION);
			return;
		}
			

		
		saveSelection();
		String shortage_msg = "";
		shortage_msg=isAvailableProducts();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		if(shortage_msg!=null && !shortage_msg.equals(""))
		{
			shortage_msg="<font size=-1 color='green'>Insufficient inventory,Can not continue.</font> <br>"+shortage_msg;
			FDialog.error(m_WindowNo, form, "<font color='red'>Error</font>", shortage_msg);
			return ;
		} 
		
		//Std cost
	/*	BigDecimal totalQty=Env.ZERO;
		String givenProductList_msg="<br><b><font size=2>Confirm Production Qty.</font></b><br><table border='1'>" +
				"<tr BGCOLOR='#FFFF00'><td><font size=2>"+productField.getSelectedItem().getValue()+"</font></td><td colspan=2><font size=2>"+productQty.getValue()+" Tons</font></td></tr>";
				
//		givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"+totalQty+"</font></td></tr>";
		givenProductList_msg=givenProductList_msg+"</table>";
		
		*/
		
		issueData1.clear();		
		BigDecimal quantity = new BigDecimal(productQty.getValue());
		BigDecimal totalQty=Env.ZERO;
		String givenProductList_msg="<br><b><font size=2>Confirm Production Qty.</font></b><br><table border='1'>" +
				"<tr BGCOLOR='#FFFF00'><td><font size=1>Feed:"+m_product.getValue()+"</font></td><td colspan=2><font size=1>Qty:"+quantity+"</font></td></tr>" +
				"<tr tr BGCOLOR='#87AFC7'><td><font size=1>ProductVal</font></td><td><font size=1>ProductName</font></td><td><font size=1>Qty</font></td></tr>";
		Iterator iterator = totalQtyMap.keySet().iterator();
		while( iterator. hasNext() )
		{
			String key=(String)iterator.next();
			int mProdId=Integer.parseInt(key);
			MProduct prod=new MProduct(Env.getCtx(),mProdId,null);						
		     /*  checking attribute product 
		     *  @Date 09 Dec 2019
		     *  Sysnova @ Ayesha
		     */
			if(prod.getM_AttributeSet_ID()<=0)
			 {
				 String msg= "Product : "+ prod.getValue()+"- "+prod.getName() +" is not an Attribute Product";
				 
				 FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered=false;// 29 July 09
					return;
			 } //Ayesha end checking attribute product
			
			String prodValue=prod.getValue();
			String prodName=prod.getName();
			String qtyStr=(String)totalQtyMap.get(key);
			BigDecimal givenQty=new BigDecimal(qtyStr);
			totalQty=totalQty.add(givenQty);
			
			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
            MAcctSchema as = acctschemas[0];
            if(prod.get_ID()>1) {
                String costingMethod = prod.getCostingMethod(as);
                if (costingMethod == null)
                {
                    throw new AdempiereException("No Costing Method For Product: "+prod.getValue()+"-"+prod.getName());
                }
                if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
                    throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+prod.getValue()+"-"+prod.getName());
                }
                int M_AttributeSet_ID=prod.getM_AttributeSet_ID();
                if(M_AttributeSet_ID<1) {
                    throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+prod.getValue()+"-"+prod.getName()+" <br> Please contact with IT dept.");
                }
                if(prod != null && prod.get_ID()>1 && prod.isItem()){
                    BigDecimal cost=getCurrentcost(prod,null);
                    if(cost.signum()!=1 ){
                        throw new AdempiereException("Product Standard Cost (Cost Element=Material) Not found. Product: " + prod.getValue() + "-"+prod.getName());
                    }
                }
            }
            //Rifat End 
			
			
			
			 /* get the bomline Products & its quantity with extra product
		     *  @Date 09 Oct 2019
		     *  Sysnova @ Ayesha
		     *  Request From ----(shusmita apu)
		     */	
			Vector<Object> line1 = new Vector<Object>();
			line1.add(mProdId);
			line1.add(givenQty);									
			issueData1.add(line1);
			//Ayesha end get the bomline Products & its quantity with extra product
			
			givenProductList_msg=givenProductList_msg+"<tr><td><font size=-2>"+prodValue+"</font></td><td><font size=-2>"+prodName+"</font></td><td><font size=-2>"+givenQty+"</font></td></tr>";
		}
		givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"+totalQty+"</font></td></tr>";
		givenProductList_msg=givenProductList_msg+"</table>";
		
		//std cost
		
		try {
			FDialog.ask(m_WindowNo, form,givenProductList_msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							
							if (selections != null && selections.size() > 0 && m_selectionActive){
								generateProduction();	
							}
							else
								dispose();
						
						}
						else {
							return ;
						}
						
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		
//		else
//			dispose();
	
		//generateProduction(); 

		
	}
	
	
	
	
	/**************************************************************************
	 *	Generate Production
	 */
	private void generateProduction ()
    {		
         String shortage_msg;
		try {
			shortage_msg = isAvailableProducts();			
			if(shortage_msg!=null && !shortage_msg.equals(""))
			{
				shortage_msg="<font size=-1 color='green'>Insufficient inventory,Can not continue.</font> <br>"+shortage_msg;
				FDialog.error(m_WindowNo, form, "<font color='red'>Error</font>", shortage_msg);
				return ;
			}
		} catch (Exception e) {			
			e.printStackTrace();
		}
				
		m_selectionActive = false;  //  prevents from being called twice
		//statusBar.setStatusLine(Msg.getMsg(Env.getCtx(), "Production start"));
		//statusBar.setStatusDB(String.valueOf(selections.size())); 
		//get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		//Data extract stating...
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		
		int AD_Org_ID = Integer.valueOf( orgField.getValue()+"").intValue();
		
		ListItem listitemLocator = locatorField.getSelectedItem();
		Object locatorFieldvalue =null;
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitemLocator != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
		}
		
		//Get product id
		ListItem product1 = productField.getSelectedItem();
		KeyNamePair productFieldKeyNamePair = null;
		if(product1 != null)
		{
			productFieldKeyNamePair = (KeyNamePair)product1.getValue();
			M_Product_ID = productFieldKeyNamePair.getKey();
		}		
		//Data Extract END.
		
		// Persistance Start...
		try
		{
			//==============Ayesha 22/06/2020
			boolean isCommit= true;
			/*String trxName  = Trx.createTrxName("RepeteProd");
			trx = Trx.get(trxName, true);
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			System.out.println("IsTransaction Active: "+trx.isActive());
			*/
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("RepeteProd"), true);
			System.out.println("WRepeteProduction.java=====trx.getTrxName()::"+get_TrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());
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
				return ;
			}
			//==============Ayesha 22/06/2020
			
		    if(trx.isActive())
		    {
		    	//std cost
		    	BigDecimal Order_Qty=new BigDecimal(productQty.getValue()).multiply(new BigDecimal(1000));//m_qty;
		    	info="";
				int S_Resource_ID=0;
				
				if(S_Resource_ID == 0)
					S_Resource_ID=get_S_Resource_ID(AD_Org_ID,M_Product_ID);
				
				MProduct product = MProduct.get(Env.getCtx(), M_Product_ID);
				
				MPPProductPlanning m_product_planning = null;
				m_product_planning = MPPProductPlanning.find(Env.getCtx() ,0,
						0, S_Resource_ID, 
						product.getM_Product_ID(), trxName);
				if(m_product_planning==null){
					isCommit=false;
					info= "MRP Error while Checking For <br>Product ("+product.getValue()+") "+product.getName()+
							". Product Planning Not Found";
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (m_product_planning.getPP_Product_BOM_ID() <= 0 )
				{
					isCommit=false;
					info=" Product Planning BOM Formula Not Found For <br>Product ("+product.getValue()+") "+product.getName();
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}      
				if (m_product_planning.getAD_Workflow_ID() <= 0 )
				{
					isCommit=false;
					info = " Product Planning Workflow Not Found For <br>Product ("+product.getValue()+") "+product.getName();
					
					FDialog.error(m_WindowNo, "Error", info);
					return;
				} 
				MWorkflow wf= new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(),trxName);
				if (!wf.isValid())
				{
					isCommit=false;
					info = " Product Workflow Not Valid For <br>Product ("+product.getValue()+") "+product.getName();
					FDialog.error(m_WindowNo, "Error", info);
					return; 
				}
				if (m_product_planning.getPlanner_ID() <= 0)
				{
					isCommit=false;
					info = " Product Planning Planner Not Found For <br>Product ("+product.getValue()+") "+product.getName();
					
					FDialog.error(m_WindowNo, "Error", info);
					return; 
				}
			/*	if(m_product_planning.getM_Warehouse_ID() <= 0)
				{
					isCommit=false;
					info = " Product Planning M_Warehouse_ID Not Found For <br>Product ("+product.getValue()+") "+product.getName();
					return 0;
				} */
				if (m_product_planning.getS_Resource_ID() <= 0)
				{
					info = " Product Planning getS_Resource_ID Not Found For <br>Product ("+product.getValue()+") "+product.getName();
					isCommit=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (m_product_planning.getOrder_Policy() == null)
				{
					info = " Product Planning Order_Policy Not Fond For <br>Product ("+product.getValue()+") "+product.getName();
					isCommit=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;	
				}
				if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity))
				{
					info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("+product.getValue()+") "+product.getName();
					isCommit=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (Order_Qty.compareTo(Env.ZERO)!=1)
				{
					info = " Product Planning OrderQty Should be Grater than Zero"
							+ "For <br>Product ("+product.getValue()+") "+product.getName();
					isCommit=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
							

		    	CreatePPOrderIssueAndReceipt crt=new CreatePPOrderIssueAndReceipt();
		    	int PP_Order_ID=crt.createPPOrder(get_TrxName(),M_Product_ID,AD_Org_ID,ad_warehouse_id
		    			,0,Order_Qty,DateTrx,M_Locator_ID);//Ayesha locator
		    	if(PP_Order_ID > 0 && isCommit){
					MPPOrder order = new MPPOrder(Env.getCtx(),PP_Order_ID, get_TrxName());
					info="Manufacturing Order No : "+order.getDocumentNo();
					
					//isCommit=crt.saveIssue(get_TrxName(),order,M_Product_ID,M_Locator_ID,ad_warehouse_id,Order_Qty,DateTrx,issueData);
					
					isCommit=crt.saveIssue(get_TrxName(),order,M_Product_ID,M_Locator_ID,ad_warehouse_id,Order_Qty,DateTrx,issueData1); //all data from issueData1

					if(isCommit){
						isCommit=crt.createReceipt(get_TrxName(),order,M_Locator_ID,M_Product_ID,0
								,Order_Qty,DateTrx);
						if( isCommit==false) {
							info="Manufacturing Order Not closed.";
						}
						
					}else {
						info= "Products not issued";
					}
					
		    	}
		    	else{
					info="Manufacturing Order Not Saved.";
					isCommit=false;
		    	}
		    	
		    	if (isCommit==true)
	    		{
					String sf  = shift.getSelectedItem().getLabel().substring(0,1);
					DateTrx= Util.removeTime(DateTrx);//=========Ayesha 20/06/2020
						//Update Run ID to Processed
					String sql = "Update T_Run set processed='Y' "
                                 +" Where M_Product_ID='"+M_Product_ID+"' "
                                 +" AND Movementdate='"+DateTrx+"' "
                                 +" AND shift='"+sf+"' "		
                                 +"";	
					int no = DB.executeUpdate(sql,trx.getTrxName());
					
					//====Added by shusmita on 2020-06-22

					//trx.commit(true);
					//isSave=true;		
					if(no<= 0)
						isCommit=false;
					
					if(isCommit) {
						trx.commit();
						isSave=true;
					}
					else {
						try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					//====End
						
				}else 
				{
					isCommit=false;  String error="";
					try {
						//trx.getConnection().rollback(sp1);
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"
								+ e1.getMessage());  
						error=e1.getMessage();
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg =info+lastError+"<br><font color=red><br>Error: Plan Document Not Saved. Please try again.</font>";
					FDialog.error(m_WindowNo,  "Error", ""+retMsg+"<br>"+error);
				}
		    	
		    	
		    	/*
		    	//MProduction mp = new MProduction(Env.getCtx(), 0 , trx.getTrxName());
		    	MProduction mp = new MProduction(Env.getCtx(), 0 , get_TrxName());//==============Ayesha 22/06/2020
		    	mp.setName("production-"+now);
		    	mp.setMovementDate(DateTrx);
		    	mp.setIsCreated(true);
		    	mp.setAD_Org_ID(AD_Org_ID);
		    	boolean isSaveProduction=mp.save();
				M_Production_ID=mp.getM_Production_ID();
				//==============shusmita 22/06/2020
				if(!isSaveProduction)
				{
					info="Error :Not Saved Production";
					isCommit=false;//==============Ayesha 22/06/2020
				}
				else
				{
					mp.setDescription(M_Production_ID+"[Feed("+productField.getSelectedItem().getValue()+")"+"] Shift-"+shift.getSelectedItem().getLabel().substring(0,1));
					//mp.save();
					if(!mp.save())
					{
						info=info+"Error :Not Updated Production description";
						isCommit= false;
					}
				}
				info=M_Production_ID+"["+"production-"+now+"]";
				
				//save MProductionPlan
				int M_ProductionPlan_ID=0;
				int productionPlanLine=0;  //Ayesha--19/06/2020
				//MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), 0, trx.getTrxName());
				MProductionPlan mprodPlan = new MProductionPlan(Env.getCtx(), 0, get_TrxName());
				mprodPlan.setM_Production_ID(M_Production_ID);
				mprodPlan.setM_Product_ID(M_Product_ID);
				mprodPlan.setM_Locator_ID(M_Locator_ID);
				mprodPlan.setAD_Org_ID(AD_Org_ID);
				mprodPlan.setDescription(""); 
				//start Ayesha--19/06/2020
				productionPlanLine=productionPlanLine+10;
				mprodPlan.setLine(productionPlanLine);
				//end ayesha--19/06/2020
				m_qty = new BigDecimal(productQty.getValue()).multiply(new BigDecimal(1000));
				mprodPlan.setProductionQty(m_qty);
				boolean isSaveProductionPlan=mprodPlan.save();
				//==============Ayesha 22/06/2020
				if(isSaveProductionPlan ==false) {
					isCommit=false;
					info=info+"Error :Not saved Production plan";
				}//==============Ayesha 22/06/2020
				M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();				
				
				//save MProductionLine
				int lineCount = 0;
				int Line=0;
				//Inser product to be produced
				int M_ProductionLine_ID=0;
				MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName()); //13 Oct 10
				mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
				mprodLine.setM_Product_ID(M_Product_ID);
				mprodLine.setM_Locator_ID(M_Locator_ID);
				mprodLine.setAD_Org_ID(AD_Org_ID);
				mprodLine.setDescription("M_Production_ID="+M_Production_ID); 
				mprodLine.setMovementQty(m_qty);
				mprodLine.setProcessed(false);
				Line=Line+100;
				mprodLine.setLine(Line);
				///mprodLine.save();
				if(!mprodLine.save()) {//==============Ayesha 20/06/2020
					info=info+"Error :Not Saved Production Line";
					isCommit=false;
				}
				
//				//	Get selected entries
				int rows = data.size();
				int productId = 0;
				String name = null;
				for (int i = 0; i < rows && isCommit; i++)
				{
					Vector productLine=(Vector)data.get(i);
					KeyNamePair pp=(KeyNamePair)productLine.get(1);
					productId=pp.getKey();
					name = pp.getName();
					BigDecimal qty = (BigDecimal)productLine.get(2);	
					   //	Create Line
						M_ProductionLine_ID=0;
						if(qty.compareTo(Env.ZERO)> 0)//05 July 09
						{	
							mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName());
							mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
							mprodLine.setM_Product_ID(productId);
							mprodLine.setM_Locator_ID(M_Locator_ID);
							mprodLine.setAD_Org_ID(AD_Org_ID);
							mprodLine.setDescription("M_Production_ID="+M_Production_ID); 
							mprodLine.setMovementQty(qty.negate());
							mprodLine.setProcessed(false);
							//mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							Line=Line+100;
							mprodLine.setLine(Line);
							
							if (mprodLine.save())
							{	
								lineCount++;
							}
							else
							{
								isCommit= false;//==============Ayesha 22/06/2020
								info=info+"Error :Not Saved Production Line";

								log.log(Level.SEVERE, "Line not saved");
								System.out.println("Line not saved");
								//info= info+ "Line not saved";
							}
						}
					}	//	line selected
				boolean isSaveXraProduct=save_extraProduct(M_ProductionPlan_ID,M_Locator_ID,AD_Org_ID,Line);
				//=====Added by shusmita on 2020-06-22
				if(!isSaveXraProduct) {
					isCommit=false;//==============Ayesha 20/06/2020
					info=info+"Error :Not Saved Production Line for extra product.";
				}
				//10 MAy code Added
				//if(mp !=null)
				if(mp !=null && isCommit)//==============Ayesha 22/06/2020
				{	
					System.out.println("Repete Production run process 1 start");
					String retMsg="";
					KFGProductionProcess productionProcess=new KFGProductionProcess();
					retMsg=productionProcess.productionProcess(mp.get_ID(), trx);
					System.out.println("retMsg::"+retMsg); 
					if(retMsg !=null && !retMsg.equals("OK"))
					{
						info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
					    //
						System.out.println("Repete production order not saved");
						info=info+"<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
						isSave=false;
						isCommit=false;
						try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					else
					{
		    		
						String sf  = shift.getSelectedItem().getLabel().substring(0,1);
						DateTrx= Util.removeTime(DateTrx);//=========Ayesha 20/06/2020
 						//Update Run ID to Processed
						String sql = "Update T_Run set processed='Y' "
                                     +" Where M_Product_ID='"+M_Product_ID+"' "
                                     +" AND Movementdate='"+DateTrx+"' "
                                     +" AND shift='"+sf+"' "		
                                     +"";	
						int no = DB.executeUpdate(sql,trx.getTrxName());
						
						//====Added by shusmita on 2020-06-22

						//trx.commit(true);
						//isSave=true;		
						if(no<= 0)
							isCommit=false;
						
						if(isCommit) {
							trx.commit();
							isSave=true;
						}
						else {
							try
							{
								trx.rollback();
							}
							catch(Exception e1)
							{
								System.out.println("trx Rollback Excep"+e1.getMessage());
							}
						}
						//====End
							
					}
		    		
					System.out.println("Repete Production  run process 1 end\n\n\n\n\n\n======================================");
				} // End Process
				//==============Ayesha 22/06/2020
				else {
					info="<br><font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
					isSave=false;
					try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
				}
				//==============Ayesha 22/06/2020
				 
				 */
					
		    }
		    else {
				System.out.println("Error :Transaction "+trx.getTrxName()+ " is unable to Active.Please try again.");
				info=info+"<font color=red>Error :Transaction: "+trx.getTrxName()+" is unable to Active.Please try again.</font>";	
				isSave = false;
				}
			
		}catch(Exception ex)
		{
			System.out.println("Repete production order exception "+ex.getMessage());
			if(info.contains("Manufacturing Order No :")) {
				info="";
			}
			/*else {
				info=info+ex.getMessage()+".";
			}
			*/
			info=info+ex.getMessage()+".";
			//info=info+"<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
			info=info+"\n<font color=red> Error :Production Not Saved.Plese Give entry Again.</font>";
			isSave=false;
			try
			{
				trx.rollback();
			}
			catch(Exception e1)
			{
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			
		}
		finally
		{
			if(trx != null)
			  trx.close();
		}
		//////////////////////////////
	    dispose();
		if(isSave)
		{	
			if(info !=null && !info.equals(""))
			{								
				FDialog.info(m_WindowNo, form, info);	
			}
		}
		else{
			if(info !=null && !info.equals(""))
			{  
				FDialog.error(m_WindowNo, form, "<font color='green'>Rollbacked:</font>",info);												
			}
		}
		
    }
	
	
	
	/**
	 *	Save Selection
	 */
	private void saveSelection()
	{
		log.info("");
		//  Array of Integers		
		productMap.clear();
		selections = null;
		int productId = 0;
		String name = null;

		//	Get selected entries
		int rows = data.size();
		for (int i = 0; i < rows; i++)
		{
			Vector productLine=(Vector)data.get(i);
			KeyNamePair pp=(KeyNamePair)productLine.get(1);
			productId=pp.getKey();
			name = pp.getName();
			
			
			//IDColumn id = (IDColumn)miniTable.getValueAt(i, 0);     //  ID in column 0
			BigDecimal qty = (BigDecimal)productLine.get(2);
			
			if (productId !=0 && qty.compareTo(Env.ZERO) == 1 )
			{
				Vector v = new Vector();				
				v.add(name); //Product Name
				v.add(qty); // Given qty
				v.add(Env.ZERO);   // Storage Qty
				v.add(qty.negate());   // Shortage Qty
				v.add("Y"); 	// "Y" / "N"			
				productMap.put(productId, v);     
			}
				
		}

		if (productMap.size() == 0) 
			return; 

		selections = productMap;
	}	//	saveSelection

	
	

	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = m_product != null;
		if (OK)
		{
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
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
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	
	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				Textbox qty = (Textbox)m_qtyList.get(i);
				qty.setEnabled(selected);
				return;
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
	}	//	cmd_selection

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

	
	public void reloadXtraProduct()
	{
		//System.out.println("extraProductList::"+extraProductList);
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			xtaProdMainPanel.appendChild(xtaProdSubPanel);
		}
	}
	
	private boolean save_extraProduct(int M_ProductionPlan_ID,int M_Locator_ID,int AD_Org_ID,int Line)
	{
		int Line1=Line;
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			for(int i=0;i<extraProductList.size();i++ )
			{
				Vector v_m=(Vector)extraProductList.get(i);
				if(v_m !=null)
				{
					String s="";
					String productName="";
					int productId=0;
					BigDecimal extraQnty=Env.ZERO;
					Object productAttribute1Value=null;
					int M_AttributeSetInstance_ID=0;
					for (int k=0;k<v_m.size();k++)
					{
						if(k==2)
						{
							Textbox extraproductQty=(Textbox)v_m.get(k);
							String extraQnty_str=extraproductQty.getValue(); 
							extraQnty=new BigDecimal(extraQnty_str);
						}
						else if(k==3)
						{
							productAttribute1Value=(Object)v_m.get(k);
							M_AttributeSetInstance_ID= Integer.valueOf( productAttribute1Value+"").intValue();
						}
						else if(k==4)
						{
							productId=Integer.parseInt((String)v_m.get(k));
						}
						else
						{
							s=(String)v_m.get(k);
						}
					}//v_m.size() for loop end
					
					//	Create Line for extra product
					int M_ProductionLine_ID=0;
					
					if(extraQnty.compareTo(Env.ZERO)>0)//05 July 09
					{	
						
						MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName()); //13 Oct 10
						mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,trx.getTrxName());
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Product_ID(productId);
						mprodLine.setM_Locator_ID(M_Locator_ID);
						mprodLine.setMovementQty(extraQnty.negate());
						mprodLine.setAD_Org_ID(AD_Org_ID);
						mprodLine.setDescription("M_Production_ID="+M_Production_ID); 
						
						Line1=Line1+100;
						mprodLine.setLine(Line1);
						//====Added by shusmita on 2020-6-22
						if(!mprodLine.save())
							return false;
					}
					//System.out.println("saveExtraProduct :::s="+s+"-----extraQnty::"+extraQnty+"---productAttribute1Value::"+productAttribute1Value+"--------");
				}//v_m !=null if loop end
			}//extraProductList.size() for loop end
		}//extraProductList !=null if loop end
		return true;
	}	// save_extraProduct

	/**************************************************************************
	 * 	clear XtaProdSubPanel
	 * 	Called when changing Product
	 */
	private void clearXtaProdSubPanel ()
	{
		//remove view
		xtaProdSubPanel.getChildren().clear();
		xtaProdSubPanel.invalidate();
		//remove elements of extraProductList 
		extraProductList.clear();
		enableOK();
	}	//	clearXtaProdSubPanel
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
		//System.out.println("value Change::"+value);
		
		if (value == null)
		{
			AD_Org_ID=0;
		}
		else if(((String)name).equals("AD_Org_ID"))
		{	
			//if(((String)name).equals("AD_Org_ID"))
			//{
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
					
				}
				else
				{
					AD_Org_ID=0;
				}
				
				KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
				wareHouseField.removeAllItems();
				locatorField.removeAllItems();
				dispose();
				for (int i = 0; i < keyNamePair.length; i++)
				{
					wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				
				KeyNamePair[] productPair  = getProducts(AD_Org_ID);
				productField.removeAllItems();				
				for(int i=0; i<productPair.length; i++)
				{
					productField.appendItem(productPair[i].getName(), productPair[i]);
				}
			
		}
		else if((""+name).equals("M_Locator_ID"))
		{
			M_Locator_ID=Integer.parseInt((""+value));
		}
		else if(name.equals("Date"))
		{
			createMainPanel();
			
		}
		else
		{
			if(shift.getSelectedIndex() >= 0)
				m_Shift = shift.getSelectedItem().getLabel().substring(0,1);
				createMainPanel();
		}

		//System.out.println("AD_Org_ID::"+AD_Org_ID+"M_Locator_ID::"+M_Locator_ID);
		
			

	}   //  vetoableChange

	
	private boolean isPeriodOpen() throws Exception
	{
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if(!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction)){
			return false;
		}
		else if(!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingCostCollector)){
			return false;
		}
		else if(!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ManufacturingOrder)){
			return false;
		}
		else 
			return true;
	}
	
	private String isAvailableProducts() throws Exception
	{
		BigDecimal qty1=Env.ZERO;
		boolean isAvailable=true;
		//HashMap hm=new HashMap();
		HashMap hm=new HashMap();
		Vector v=new Vector();
		String isShortage="N";
		String productIdStr="";
		//HashMap totalQtyMap=new HashMap(); // 02 July 09 -----03 Sep 09
		totalQtyMap=new HashMap(); // 03 sep 
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				BigDecimal qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
				int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
				MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID_For_BOM,null);
				productIdStr=productIdStr+M_Product_ID_For_BOM+",";
					v=new Vector();
					v.add(0,bproduct.getValue());
					v.add(1,bproduct.getName());
					v.add(2,qty);
					
					v.add(3,Env.ZERO);//avl qty
					//v.add(4,""+Env.ZERO);//shortage qty
					//v.add(5,"N"); //is shortage

					v.add(4,""+qty.negate());//shortage qty
					
					//code change 10 May
					BigDecimal avlQty=Env.ZERO;
					BigDecimal givenQty=qty;
					BigDecimal shortageQty=avlQty.subtract(givenQty);
					if(shortageQty.compareTo(Env.ZERO)==-1)
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######if################----");
						isShortage="Y";
						//isAvailable=false;
					}
					else
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"#######else###############----");
						isShortage="N";
					}
					v.add(5,isShortage); //is shortage

				hm.put(""+M_Product_ID_For_BOM, v);
				
				// 02 July 09
			///	BigDecimal qty1=Env.ZERO;
				if(totalQtyMap.containsKey(""+M_Product_ID_For_BOM))
				{
				    String qtyStr=(String)totalQtyMap.get(""+M_Product_ID_For_BOM);
				    qty1=new BigDecimal(qtyStr);
				    qty1=qty.add(qty);
				}
				else
				{
					 qty1=qty;
				}
				totalQtyMap.put(""+M_Product_ID_For_BOM,""+qty1);								
			}
			//09 Aug 10
		}
		/* blocked by ayesha for std cost
		///method call by shyamal on: 24-02-16
		String isPriceTolerenced=isPriceTolerenced(totalQtyMap,m_product,(new BigDecimal(productQty.getValue()).multiply(new BigDecimal(1000))));
		if(isPriceTolerenced!=null && !isPriceTolerenced.equals(""))
		{
			FDialog.error(m_WindowNo, form, "Error", isPriceTolerenced);
			isEntered=false;// 29 July 09
			return isPriceTolerenced;
		}
		//end method call by shyamal on: 24-02-16
		 */ 
		
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			for(int i=0;i<extraProductList.size();i++ )
			{
				Vector v_m=(Vector)extraProductList.get(i);
				if(v_m !=null)
				{
					String s="";
					BigDecimal extraQnty=Env.ZERO;
					Object productAttribute1Value=null;
					int productId=0;
					for (int k=0;k<v_m.size();k++)
					{
						if(k==2)
						{
							Textbox extraproductQty2 = new Textbox();
							extraproductQty2=(Textbox)v_m.get(k);
							extraQnty =new BigDecimal(extraproductQty2.getValue());
						}
						else if(k==4)
						{
							productId=Integer.parseInt((String)v_m.get(k));
						}
					}
					productIdStr=productIdStr+productId+",";
					MProduct bproduct=new MProduct(Env.getCtx(),productId,null);
					v=new Vector();
					v.add(0,bproduct.getValue());
					v.add(1,bproduct.getName());
					v.add(2,extraQnty);
					
					v.add(3,Env.ZERO); //avl qty
//					v.add(4,""+Env.ZERO); //shortage qty 
//					v.add(5,"N"); // is shortage
					//12 april code change
					v.add(4,""+extraQnty.negate()); //shortage qty
					
					//code change 10 May
					//v.add(5,"Y"); // is shortage
					BigDecimal avlQty=Env.ZERO;
					BigDecimal givenQty=extraQnty;
					BigDecimal shortageQty=avlQty.subtract(givenQty);
					if(shortageQty.compareTo(Env.ZERO)==-1)
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######if################----");
						isShortage="Y";
						//isAvailable=false;
					}
					else
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"#######else###############----");
						isShortage="N";
					}
					v.add(5,isShortage); //is shortage
					

				hm.put(""+productId, v);

				// 02 July 09
				BigDecimal qty=Env.ZERO;
				if(totalQtyMap.containsKey(""+productId))
				{
				    String qtyStr=(String)totalQtyMap.get(""+productId);
				    qty=new BigDecimal(qtyStr);
				    qty=qty.add(extraQnty);
				}
				else
				{
					 qty=extraQnty;
				}
				totalQtyMap.put(""+productId,""+qty);								
					//System.out.println("s="+s+"-----extraQnty::"+extraQnty+"---productAttribute1Value::"+productAttribute1Value+"-----productId::---"+productId);
				}
			}
		}
		
		
		if(!productIdStr.equals(""))
		{
			productIdStr=productIdStr.substring(0, productIdStr.length()-1);
		}
		
		//System.out.println("hm1############################################::"+hm);
		
		int count=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");		
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,"+  //1
				//-- Storage
				//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable" + //2
				" sum(coalesce(s.qtyonhand ,0)) AS QtyAvailable" + //2  19 Nov 09
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				" AND s.M_Product_ID in ("+productIdStr+") "
				+ " AND s.M_AttributeSetinstance_ID > 0 " +
				//" group by p.M_Product_ID,s.M_Product_ID" 
				" group by p.M_Product_ID,s.M_Product_ID   " //, s.M_AttributeSetinstance_ID "
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					count++;
					int product_id=rs.getInt(1);
					String avlQty_str=rs.getString(2);
					if(hm.containsKey(""+product_id))
					{
						//System.out.println("--match###############################----");
					    v=(Vector)hm.get(""+product_id);
					    BigDecimal avlQty=new BigDecimal(avlQty_str);
					    BigDecimal givenQty=(BigDecimal)v.get(2);
					    shortageQty=avlQty.subtract(givenQty);
						//v.add(3,productQty);
//					    v.add(3,avlQty);
//						v.add(4,""+shortageQty);
//					    v.add(5,isShortage);						
					    
					  //code change 10 May
					    v.set(3,avlQty);
						v.set(4,""+shortageQty);

						
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######################----");
						if(shortageQty.compareTo(Env.ZERO)==-1)
						{
							//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######if################----");
							isShortage="Y";
							//isAvailable=false;
						}
						else
						{
							//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"#######else###############----");
							isShortage="N";
						}
						v.set(5,isShortage);						
						hm.put(""+product_id, v);
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("isAvailable1::"+isAvailable);
		
		if(count==0)
		{
			isAvailable=false;
		}
		
		//System.out.println("isAvailable2::"+isAvailable);
		
		Iterator iterator = hm.keySet().iterator();
		while( iterator. hasNext() )
		{
			String key=(String)iterator.next();
			v=(Vector)hm.get(key);
			isShortage=(String)v.get(5);
			if(isShortage.equals("Y"))
			{
				isAvailable=false;
				break;
			}
		}
		
		//System.out.println("isAvailable3::"+isAvailable);
		//System.out.println("hm@@@@@@@@@@@@@@@@@@@@@@@@@@@@@::"+hm);
		
		String shortage_msg="";

		if(!isAvailable)
		{
			shortage_msg="<table border='1'><tr><td><font size=1>Product</font></td><td><font size=1>ShortageQty</font></td></tr>";
			//Iterator iterator = hm.keySet().iterator();
			iterator = hm.keySet().iterator();
			while( iterator. hasNext() )
			{
				String key=(String)iterator.next();
				v=(Vector)hm.get(key);
				isShortage=(String)v.get(5);
				if(isShortage.equals("Y"))
				{
					String prodValue=(String)v.get(0);
					String prodName=(String)v.get(1);
					BigDecimal givenQty=(BigDecimal)v.get(2); // 13 June 10
					String shortageQty_str=(String)v.get(4);
					if(shortageQty_str.equals("0"))
					{
						continue;
					}
					// 13 June 10
					if(givenQty.compareTo(Env.ZERO)==0)
					{
						System.out.println("givenQty.compareTo(Env.ZERO):::"+givenQty.compareTo(Env.ZERO));
						continue;
					}
					else
					{
						System.out.println("ELSEEE givenQty.compareTo(Env.ZERO):::"+givenQty.compareTo(Env.ZERO));
					}
					shortage_msg=shortage_msg+"<tr><td><font size=-2>"+prodValue+"["+prodName+"]</font></td><td><font size=-2>"+shortageQty_str+"</font></td></tr>";
				}
			}
			shortage_msg=shortage_msg+"</table>";
		}	
		//System.out.println("shortage_msg::"+shortage_msg);
		//return isAvailable;
		givenProductList_hm=hm;
		
		// 02 July 09
		if(shortage_msg.equals(""))
		{
			//System.out.println("IF shortage_msg.equals::"+shortage_msg.equals(""));
			shortage_msg=checkTotalQty(totalQtyMap);	
		}
		else
		{
			//System.out.println("ELSE shortage_msg.equals::"+shortage_msg.equals(""));
			// 13 June 10
			if(shortage_msg.equals("<table border='1'><tr><td><font size=1>Product</font></td><td><font size=1>ShortageQty</font></td></tr></table>"))
			{
				shortage_msg="";
			}

		}

		return shortage_msg;
	}	//
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	/*
	 *  @author Muntasim 
	 *  @date: 01 July 09
	 */
	private String checkTotalQty(HashMap hm) throws Exception
	{
		//System.out.println("checkTotalQty:hm::"+hm);
		String shortage_msg="";
		String productIdStr="";
		Iterator iterator = hm.keySet().iterator();
		while( iterator. hasNext() )
		{
			productIdStr=productIdStr+iterator.next()+",";
		}
		
		if(!productIdStr.equals("") && productIdStr.endsWith(","))
		{
			productIdStr=productIdStr.substring(0, productIdStr.length()-1);
		}
		if(!productIdStr.equals(""))
		{
			int count=0;
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(
					"SELECT"+ 
					//-- Product
					" s.M_Product_ID,"+  //1
					//-- Storage
					//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable" + //2
					" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable" + //2  19 Nov 09
					" FROM M_StorageOnhand s"+
					" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
					" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
					" WHERE " +
					"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
					" AND s.M_Product_ID in ("+productIdStr+") "
					+ " AND s.M_AttributeSetinstance_ID > 0 " +
					//" group by p.M_Product_ID,s.M_Product_ID "
					" group by p.M_Product_ID,s.M_Product_ID " //, s.M_AttributeSetinstance_ID
					);
			System.out.println("checkTotalQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("InvSQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					BigDecimal shortageQty=Env.ZERO;
					shortage_msg="<table border='1'><tr BGCOLOR='#87AFC7'><td><font size=1>Product<font></td><td><font size=1>TotalRequiredQty</font></td><td><font size=1>ShortageQty</font></td></tr>";
					while (rs.next())
					{
						count++;
						int product_id=rs.getInt(1);
						String avlQty_str=rs.getString(2);
						//System.out.println("--avlQty_str::----"+avlQty_str);
						BigDecimal reqQty=Env.ZERO;
						BigDecimal avlQty=new BigDecimal(avlQty_str);
						if(hm.containsKey(""+product_id))
						{
							String reqQty_str=(String)hm.get(""+product_id);
						    reqQty=new BigDecimal(reqQty_str);
						}
						//13 June 10
						if(reqQty.compareTo(Env.ZERO)==1)
						{	
						    shortageQty=avlQty.subtract(reqQty);
							if(shortageQty.compareTo(Env.ZERO)==-1)
							{
								MProduct product=new MProduct(Env.getCtx(),product_id,null);
								String productValue=product.getValue();
								String prodName=product.getName();
								shortage_msg=shortage_msg+"<tr><td><font size=-2>"+productValue+"["+prodName+"]</font></td><td><font size=-2>"+reqQty+"</font></td><td><font size=-2>"+shortageQty+"</font></td></tr>";
							}
						}
					}
				rs.close();
				pstmt.close();
				shortage_msg=shortage_msg+"</table>";
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		
		if(shortage_msg.equals("<table border='1'><tr BGCOLOR='#87AFC7'><td><font size=1>Product<font></td><td><font size=1>TotalRequiredQty</font></td><td><font size=1>ShortageQty</font></td></tr></table>"))
		{
			shortage_msg="";
		}
		//System.out.println("shortage_msg::"+shortage_msg);
		return shortage_msg;
	}	//
	
	/*
	 * isPriceTolerenced
	 * @author Muntasim
	 * @date 09 Aug 10
	 * method added by shyamal on: 24-02-16
	 */
	private String isPriceTolerenced(HashMap hm,MProduct m_product,BigDecimal m_qty) throws Exception
	{
		String  retMsg="";
		String productIdStr="";
		BigDecimal totalprice=Env.ZERO;
		BigDecimal unitprice=Env.ZERO;
		Iterator iterator = hm.keySet().iterator();
		while( iterator. hasNext() )
		{
			productIdStr=productIdStr+iterator.next()+",";
		}
		if(!productIdStr.equals("") && productIdStr.endsWith(","))
		{
			productIdStr=productIdStr.substring(0, productIdStr.length()-1);
		}
		if(!productIdStr.equals(""))
		{
			int count=0;
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(
					"SELECT"+ 
					//-- Product
					" currentcostprice,m_product_id"+  //1,2
					" FROM M_Cost"+
					" WHERE " +
					"   AD_Client_ID=1000000 AND AD_Org_ID="+AD_Org_ID+" " +
					" AND M_Product_ID in ("+productIdStr+")" +
					" AND M_CostType_ID=1000000 " +
					" AND C_AcctSchema_ID=1000000 " +
					" AND M_CostElement_ID=1000001 " +
					" AND M_AttributeSetInstance_ID=0 " +
					"" 
					);
			System.out.println("isReasonablePrice sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("SQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					BigDecimal currentcostprice=Env.ZERO;
					BigDecimal lineprice=Env.ZERO;
					
					while (rs.next())
					{
						count++;
						int product_id=rs.getInt(2);
						currentcostprice=rs.getBigDecimal(1);
						BigDecimal reqQty=Env.ZERO;
						if(hm.containsKey(""+product_id))
						{
							String	reqQty1=(String)hm.get(""+product_id);
							reqQty=new BigDecimal(reqQty1);
						}
						if(reqQty.compareTo(Env.ZERO)==1)
						{	
							lineprice=currentcostprice.multiply(reqQty);
							totalprice=totalprice.add(lineprice);
							System.out.println("product_id:"+product_id+"currentcostprice: "+currentcostprice+"reqQty:"+reqQty+"   lineprice:"+lineprice);
						}
					}
				rs.close();
				pstmt.close();
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		if(m_qty.compareTo(Env.ZERO)!=0)
		{	
			unitprice=totalprice.divide(m_qty, 10, BigDecimal.ROUND_HALF_UP);
		}
		BigDecimal costTolerance=Env.ZERO;
//		String cost_tolerance_str=m_product.getGroup1();
//		System.out.println("cost_tolerance_str::"+cost_tolerance_str+"m_product::"+m_product.getValue());
//		if(cost_tolerance_str !=null && !cost_tolerance_str.equals(""))
//		{
//			costTolerance=new BigDecimal(cost_tolerance_str);
//		}
		
		//Getting the production list price for the produced product 
		BigDecimal list_price=Env.ZERO;
		BigDecimal limit_price=Env.ZERO;
		//int m_pricelist_version_id=1001401;    //masud pc
		//int m_pricelist_version_id=1003883; //test server
		int m_pricelist_version_id=1004244; //live server

		String sql = "SELECT "
			+ " pricelist,pricelimit"
			+ " FROM m_productprice "
			+ " WHERE " 
			+ " m_pricelist_version_id="+m_pricelist_version_id
			+ " AND m_product_id="+m_product.getM_Product_ID();
		System.out.println(" sql"+sql);
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				limit_price= rs.getBigDecimal(2);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		costTolerance=list_price;
		System.out.println("unitprice::"+unitprice+"costTolerance::"+costTolerance);
		if(costTolerance.compareTo(Env.ZERO)== 0)
		{
			retMsg="Cost Tolerance Value is missing.";
			return retMsg;
		}
		if(costTolerance.compareTo(Env.ZERO)< 0)
		{
			retMsg="Cost Tolerance Value can tot be negative";
			return retMsg;
		}
		if(unitprice.compareTo(costTolerance)> 0)
		{
			retMsg="Production cost exceeds  cost tolerance value.\nPlz check your raw material prices & contact with System Admin.";
			return retMsg;
		}
		if(unitprice.compareTo(limit_price)<=0)
		{
			retMsg="Production cost is less than minimum cost tolerance value.\nPlz check your raw material prices & contact with System Admin.";
			return retMsg;
		}

		System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
		return retMsg;
	}
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	
	private int get_S_Resource_ID(int AD_Org_ID,int M_Product_ID) {//() {
		
		int resource_id=0;


		String sql = "select s_resource_id from pp_product_planning where m_product_id= "+M_Product_ID;
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				resource_id = rs.getInt(1);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		return resource_id;
	}	
	public  BigDecimal getCurrentcost(MProduct mp, String trxName) {
        //
        int M_CostElement_ID = DB.getSQLValue(trxName,
                "SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="+mp.getAD_Client_ID());
        if(M_CostElement_ID<1) {
            throw new AdempiereException(Msg.getMsg(trxName, "Cost Element Material Not Found") );
        }
        BigDecimal cost=Env.ZERO;
        String sql = "select coalesce((currentcostprice+currentcostpricell),0) from M_cost"
                + " where  ad_client_id = "+mp.getAD_Client_ID()
                + " and ad_org_id="+ AD_Org_ID
                + " and m_product_id= "+mp.getM_Product_ID()
                + " and M_CostElement_ID="+M_CostElement_ID;

        try {
            PreparedStatement pstmt = DB.prepareStatement(sql, trxName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next())
            {
                cost=rs.getBigDecimal(1);
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            log.log(Level.SEVERE, sql, e);
        }
        return cost;
    } 
}
