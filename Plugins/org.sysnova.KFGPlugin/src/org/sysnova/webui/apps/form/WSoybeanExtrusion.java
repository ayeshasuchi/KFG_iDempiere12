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
import org.sysnova.webui.editor.WAddProductEditor1;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.process.KFGProductionProcess;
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
import org.compiere.model.MOrg;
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
import org.compiere.wf.MWorkflow;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.libero.model.MPPOrder;
import org.libero.process.CreatePPOrderIssueAndReceipt;
import org.sysnova.webui.factory.SoybeanExtrusion;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.Callback;


/*
 * 
 * This WFeedProduction is for feed production
 * @version v 1.0   2009/08/04 10:27 AM  Muntasim@Sysnova
 * @version v 1.1   2009/09/09 12:39 PM
 * @version v 1.1.1 2009/11/19 03:24 PM
 * @version v 1.2.1 2010/06/13 13:30 PM
 * @version v 1.2.2 2010/07/18 10:08 AM
 * @version v 1.2.3 2010/08/14 09:26 AM
 * @version v 1.2.4 2010/10/19 03:07 PM
 * @version v 1.3.1 2010/12/05 03:53 PM
 * @version v 1.4.1 2010/12/21 07:00 PM Masud@Sysnova
 */
public class WSoybeanExtrusion extends SoybeanExtrusion implements IFormController, EventListener<Event> , ValueChangeListener 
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
	private static CLogger log = CLogger.getCLogger(WFeedProduction.class);
	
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
	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	private String info="";
	int M_Production_ID=0;
	int PP_Order_ID =0;
	//private Splitter splitPane	= new Splitter();
	HashMap givenProductList_hm=new HashMap();
	int statusID=0; //17 june 09
	boolean isSave=false; // 12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 1.0 2009/08/04"; //04 Aug 09
	String versionNo="v 1.4.1 2010/12/21"; //21 Dec 10 07:00 PM
	HashMap  totalQtyMap=new HashMap ();// 03 Sep 09
	
	ArrayList issueData1=new ArrayList();

	/////////////////////////////////////////////////////////////
	
	public WSoybeanExtrusion()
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
		xtaProdMainPanel.appendChild(addbtn);
		addbtn.addEventListener(Events.ON_CLICK, this);
		
		form.appendChild(xtaProdMainPanel);
		form.appendChild(confirmPanel);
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
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Selection"));
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = GridFactory.newGridLayout();
		
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		//parameterLayout.setHeight("100%");
		
		
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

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
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);

		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.addEventListener(Events.ON_CHANGE, this);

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
		
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Shed Selection"));
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = GridFactory.newGridLayout();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		row1 = rows.newRow();
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);

		row1 = rows.newRow();		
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
		
		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		// 01 Aug 09
		if(locatorKeyNamePair!=null && locatorKeyNamePair.length >1)
		{	
			locatorField.setSelectedIndex(0);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		//17 June 09
		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);

		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.addEventListener(Events.ON_CHANGE, this);

		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		//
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
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		wareHouseLabel.setValue("WareHouse");
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Location Selection"));
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = GridFactory.newGridLayout();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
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
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		
		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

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
		
		// 17 June 09 
		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);

		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.addEventListener(Events.ON_CHANGE, this);

		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel2

	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	

	private KeyNamePair[] getProducts()
	{
		String sql ="" 
			+ " SELECT M_Product_ID, p.value||' '|| '['|| p.Name||'/'||uom.uomsymbol ||']' " 
			+ " from m_product p,m_product_category pc ,c_uom uom"
			+ " WHERE p.IsActive='Y' "
			+ " and p.value like '%126L' "
			+ " and p.value != '126L' "
		//	+ " and p.M_Product_ID=1003020 "
			+ " and  "
			+ " p.m_product_category_id =pc.m_product_category_id "
			+ " and  "
			+ " p.c_uom_id=uom.c_uom_id " 
			+ " and "
			+ " pc.m_product_category_id in "
			+ " ( "
			+ " select m_product_category_id " 
			+ " from m_product_category  "
			+ " where  "
			+ " name like 'Breeder Feed' " 
			+ " or name like 'Broiler Feed' "
			+ " or name like 'Commercial Layer Feed' or name like 'Feed RM-Base' " //18 July 10
			+ " ) "
			+ " ORDER BY p.m_product_category_id,p.value ";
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
					+" AND value like '%-RawMaterials%'"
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
	///	addXtraProductPanel();    //===============================22 march
	 	form.setBorder("normal");
		
		Caption title = new Caption("Select Product");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		
		if (m_product != null && m_product.get_ID() > 0)
		{
			title.setLabel(m_product.getName());
			
			if (m_product.getDescription() != null && m_product.getDescription().length() > 0)
				;//form.setsetToolTipText(m_product.getDescription());
			
			addBOMLines(m_product, m_qty);
			enableOK();///////////18 june
		}
		form.appendChild(confirmPanel);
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
		
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:80px; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);
		
		//MProductBOM[] bomLines = MProductBOM.getBOMLines(product);
		int bomID=MPPProductBOM.getBOMSearchKey(product);
		MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, get_TrxName());
		MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
		
		for (int i = 0; i < bomLines.length; i++)
		{
			addBOMLine (bomLines[i], qty);
		}
		
		log.fine("#" + bomLines.length);
	}	//	addBOMLines

	/**
	 * 	Add BOM Line to form.
	 * 	Calls addBOMLines if added product is a BOM
	 * 	@param line BOM Line
	 * 	@param qty quantity
	 */
	
	private void addBOMLine (MPPProductBOMLine line, BigDecimal qty)
	{
		log.fine(line.toString());
		int BomID = line.getPP_Product_BOM_ID();
		MPPProductBOM bom=new MPPProductBOM(line.getCtx(), BomID, line.get_TrxName());
				
		String bomType = bom.getBOMType();
		
		if (bomType == null)
			bomType = MProductBOM.BOMTYPE_StandardPart;
		//
		BigDecimal lineQty =line.getQtyBOM().multiply(qty);
		MProduct product = line.getProduct();
		
		if (product == null)
			return;
		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		 }
		addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getPP_Product_BOMLine_ID(),mAttributeInstance);
	}	//	addBOMLine

	/**
	 * 	Add BOM Line to form.
	 * 	Calls addBOMLines if added product is a BOM
	 * 	@param line BOM Line
	 * 	@param qty quantity
	 */
	
	private void addBOMLine (MProductBOM line, BigDecimal qty)
	{
		log.fine(line.toString());
		String bomType = line.getBOMType();
		
		if (bomType == null)
			bomType = MProductBOM.BOMTYPE_StandardPart;
		//
		BigDecimal lineQty = line.getBOMQty().multiply(qty);
		MProduct product = line.getProduct();
		
		if (product == null)
			return;
		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		 }
		addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getM_ProductBOM_ID(),mAttributeInstance);
	}	//	addBOMLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */
	
	private void addDisplay (int parentM_Product_ID,
			int M_Product_ID, String bomType, String name, BigDecimal lineQty,int M_ProductBOM_ID,MAttributeInstance mAttributeInstance)
	{
		log.fine("M_Product_ID=" + M_Product_ID + ",Type=" + bomType + ",Name=" + name + ",Qty=" + lineQty);
		
		productRow =productRows.newRow();
		
		//System.out.println("addDisplay=====M_Product_ID=" + M_Product_ID + ",Type=" + bomType + ",Name=" + name + ",Qty=" + lineQty);
		
		boolean selected = true;
		
//		Hbox boxQty = new Hbox();
//		boxQty.setWidth("100%");
//		boxQty.setWidths("10%, 40%, 50%");
		
		if (MProductBOM.BOMTYPE_StandardPart.equals(bomType))
		{
			String title = "";
			Checkbox cb = new Checkbox();
			cb.setLabel(title);
			cb.setChecked(true);
			cb.setEnabled(false);

			m_selectionList.add(cb);
			//boxQty.appendChild(cb);
			productRow.appendCellChild(cb,1);
		}
		else if (MProductBOM.BOMTYPE_OptionalPart.equals(bomType))
		{
			String title = Msg.getMsg(Env.getCtx(), "Optional");
			Checkbox cb = new Checkbox();
			cb.setLabel(title);
			cb.setChecked(false);
			selected = false;
			cb.addEventListener(Events.ON_CHECK, this);
			
			m_selectionList.add(cb);
			//boxQty.appendChild(cb);
			productRow.appendCellChild(cb,1);
		}
		else	//	Alternative
		{
			String title = Msg.getMsg(Env.getCtx(), "Alternative") + " " + bomType;
			Radio b = new Radio();
			b.setLabel(title);
			String groupName = String.valueOf(parentM_Product_ID) + "_" + bomType;
			Radiogroup group = (Radiogroup)m_buttonGroups.get(groupName);
			
			if (group == null)
			{
				log.fine("ButtonGroup=" + groupName);
				group = new Radiogroup();
				m_buttonGroups.put(groupName, group);
				group.appendChild(b);
				b.setSelected(true);		//	select first one
			}
			else
			{
				group.appendChild(b);
				b.setSelected(false);
				selected = false;
			}
			b.addEventListener(Events.ON_CLICK, this);
			m_selectionList.add(b);
			//boxQty.appendChild(b);
			productRow.appendCellChild(b,1);
		}
		
		//	Add to List & display
		m_productList.add (new Integer(M_Product_ID));
		Textbox qty = new Textbox();
		qty.setValue(lineQty.toString());
		qty.setEnabled(selected);
		m_qtyList.add(qty);
		
		MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		try {
			name=name+"/"+bproduct.getC_UOM().getName();
		} catch (Exception e) 
		{
			e.printStackTrace();
		}
		

		Label label = new Label(name);
		Label productVal_label = new Label(bproduct.getValue());
		
		productRow.appendCellChild(productVal_label,1);
		productRow.appendCellChild(label,2);
		productRow.appendCellChild(qty,1);
		
		 //Get product for the attribute set
		 //MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		 //System.out.println("bproductName"+bproduct.getName());
		 MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		 WPAttributeEditor1 productAttribute=null;
		 
		 int M_AttributeSet_ID=0;
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute())
		 {
			 M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID();
			 if(M_AttributeSet_ID !=0)
			 {	 
				 if(mAttributeInstance !=null)
				 {
					 M_AttributeSetInstance_ID=mAttributeInstance.getM_AttributeSetInstance_ID();
					 //System.out.println("M_AttributeSet_ID:::"+M_AttributeSet_ID+"M_Product_ID:::"+M_Product_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);

					 boolean mandatory=mAttributeSet1.isMandatory();
					 mAttributeSet1.getMAttributes(true);
					 boolean isReadOnly=false;
					 boolean isUpdateable=true;
					 MPAttributeLookup lookup=null;
					 lookup=new MPAttributeLookup(ctx,m_WindowNo);

					 m_WindowNo=2;
					 int tabNo=0;
					 int ad_Window_ID=8418;
					 int ad_Tab_ID=0;
					 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, tabNo,ad_Window_ID,ad_Tab_ID, true);
					 GridField gf=new GridField(vo);
					 productAttribute=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,M_AttributeSetInstance_ID);
					 //my codee 7 aug
					 //System.out.println("ffdssd"+productAttribute.getValue());
					 int x=0;  //28 aug  opennnn 
					 productAttribute.setValue(x); 
					 //System.out.println("ffdssd2222");
				 }
			 }
		 }
		 else
		 {
			 int x=0;
			 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, 0, 0, 0, false);
			 GridField gf=new GridField(vo);;
			 productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0);
			 
			 productAttribute.setValue(x); 
		 }
		 //form.add(label);
		 
		 //System.out.println("productAttribute.getValue():::"+productAttribute.getValue());
		 
		 m_attributesetInsList.add(productAttribute);
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute() && M_AttributeSet_ID !=0)
		 {	 
			 productRow.appendCellChild(productAttribute.getComponent(),1);
		 }
		 else
		 {
			 productRow.appendCellChild(new Label(""),1);
		 }
		 productRow.appendCellChild(qty,1);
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
		else if (source == productField || source == productQty)
		{
			//13 June 10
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
						
			int bomID=MPPProductBOM.getBOMSearchKey(m_product);
			if(bomID <=0 ) {
				FDialog.error(m_WindowNo, form, "Error", "Product Bom Not found");
				isEntered=false;// 29 July 09
				return;
			}
			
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
				WAddProductEditor1 WAddProductEditor=new WAddProductEditor1(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList,null,false,"",M_Locator_ID,AD_Org_ID);//05 Dec 10
		///		addXtraProductPanel();
		   }
		}
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			//29 July 09
			if(isEntered)
			{
			  return;	
			}
			else
			{
				isEntered=true;	
			}
			
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;// 29 July 09
				return ;
			}

			//boolean isSave=false; // 12 July 09
			Object orgFieldValue = orgField.getValue();

			//18 June 09
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			
			int M_Locator_ID =0;
			if(locatorFieldvalue !=null)
			{	
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			if(M_Locator_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Locator.");
				isEntered=false;// 29 July 09
				return;
			}
			
			//18 June 09
			ListItem productListitem = productField.getSelectedItem();
			KeyNamePair  productKeyNamePair= null;
			Object productFieldvalue =null;
			if (productListitem != null)
			{
				productKeyNamePair = (KeyNamePair)productListitem.getValue();
				productFieldvalue= productKeyNamePair.getKey();
			}

			int prod_id=0;
			if(productFieldvalue !=null)
			{	
				prod_id = Integer.valueOf( productFieldvalue+"").intValue();
			}
			if(prod_id <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Feed to Produce.");
				isEntered=false;// 29 July 09
				return;
			}
			
			int S_Resource_ID=0;
			
			if(S_Resource_ID == 0)
				S_Resource_ID=get_S_Resource_ID(AD_Org_ID,prod_id);
			
			MProduct product = MProduct.get(Env.getCtx(), prod_id);
			
			MPPProductPlanning m_product_planning = null;
			m_product_planning = MPPProductPlanning.find(Env.getCtx() ,0,
					0, S_Resource_ID, 
					product.getM_Product_ID(), get_TrxName());				
			if(m_product_planning==null){
				info= "MRP Error while Checking For <br>Product ("+product.getValue()+") "+product.getName()+
						". Product Planning Not Found";
				FDialog.error(m_WindowNo, "Error", info);
				isEntered=false;
				return ;
			}
			if (m_product_planning.getPP_Product_BOM_ID() <= 0 )
			{
				info=" Product Planning BOM Formula Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered=false;
				return ;
			}      
			if (m_product_planning.getAD_Workflow_ID() <= 0 )
			{
				info = " Product Planning Workflow Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				
				FDialog.error(m_WindowNo, "Error", info);
				isEntered=false;
				return ;
			} 
			MWorkflow wf= new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(),get_TrxName());
			if (!wf.isValid())
			{
				info = " Product Workflow Not Valid For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered=false;
				return ; 
			}
			if (m_product_planning.getPlanner_ID() <= 0)
			{
				info = " Product Planning Planner Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				isEntered=false;
				FDialog.error(m_WindowNo, "Error", info);
				return ; 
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
				FDialog.error(m_WindowNo, "Error", info);
				isEntered=false;
				return ;
			}
			if (m_product_planning.getOrder_Policy() == null)
			{
				info = " Product Planning Order_Policy Not Fond For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered=false;
				return ;	
			}
			if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity))
			{
				info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("+product.getValue()+") "+product.getName();
				isEntered=false;
				FDialog.error(m_WindowNo, "Error", info);
				return ;
			}
			BigDecimal Order_Qty=new BigDecimal(productQty.getValue());//m_qty;
			if (Order_Qty.compareTo(Env.ZERO)!=1)
			{
				info = " Product Planning OrderQty Should be Grater than Zero"
						+ "For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				isEntered=false;
				return ;
			}
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			

			
			   if (m_product != null && (orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
			   {
				   try 
				   {
					   
					   MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
		                MAcctSchema as = acctschemas[0];
		                if(m_product.get_ID()>1) {
		                    String costingMethod = m_product.getCostingMethod(as);
		                    if (costingMethod == null)
		                    {
		                    	FDialog.error(m_WindowNo, "Error", "No Costing Method For Product: "+m_product.getValue()+"-"+m_product.getName());
		                    	isEntered=false;
		                    	return ;
		                    }
		                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
		                    	FDialog.error(m_WindowNo, "Error", "COSTINGMETHOD_StandardCosting Mandatory For Product: "+m_product.getValue()+"-"+m_product.getName());
		                    	isEntered=false;
		                    	return ;
		                    }
		                    int M_AttributeSet_ID=m_product.getM_AttributeSet_ID();
		                    if(M_AttributeSet_ID<1) {
		                    	FDialog.error(m_WindowNo, "Error", "M_AttributeSet_ID setup Not Found For Product: "+m_product.getValue()+"-"+m_product.getName()+" <br> Please contact with IT dept.");
		                    	isEntered=false;
		                    	return ;
		                    }
		                    if(m_product != null && m_product.get_ID()>1 && m_product.isItem()){
		                        BigDecimal cost=getCurrentcost(m_product,null);
		                        if(cost.signum()!=1 ){
		                        	MOrg org= new MOrg(Env.getCtx(), AD_Org_ID,get_TrxName());
		                        	FDialog.error(m_WindowNo, "Error", "Product Standard Cost (Cost Element=Material) Not found. <br>Product: " + m_product.getValue() + "-"+m_product.getName()+"<br> Organization: "+org.getName());
		                        	isEntered=false;
		                        	return ;
		                        }
		                    }
		                    else {
		                    	FDialog.error(m_WindowNo, "Error", "Product Standard Cost Not found");
		                    	isEntered=false;
								 return;
		                    }
		                    if(m_product.getM_AttributeSet_ID()<=0)
							 {
								 String msg= "Product : "+ product.getValue()+"- "+product.getName() +" is not an Attribute Product";							 
								 FDialog.error(m_WindowNo, form, "Error", msg);
								 isEntered=false;
								 return;
							 }
		                }
		                //Rifat End 
					   
					   
						//MProductBOM[] bomLines = MProductBOM.getBOMLines(m_product);
		                int bomID=MPPProductBOM.getBOMSearchKey(m_product);
						MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, get_TrxName());
						MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
						for (int i = 0; i < bomLines.length; i++)
						{
							//System.out.println("i:::"+i);
							 //MProduct product
							 product = bomLines[i].getProduct();
							
							 /*
							  MAttributeSet mAttributeSet=product.getAttributeSet();
							  
							 if(mAttributeSet !=null && mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute())
							 {	 
								 	//System.out.println(mAttributeSet.toString()+"---------"+mAttributeSet.getMAttributes(true));
									Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
									//System.out.println("m_attributesetInsValue::"+m_attributesetInsValue);
									int M_AttributeSetInstance_ID =0;
									if(m_attributesetInsValue != null)
									{
										M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
									}
									else
									{
										//System.out.println("m_attributesetInsValue is NULL");
									}
										//System.out.println("------i:::"+i+"---m_attributesetInsValue*****"+m_attributesetInsValue);
										if(M_AttributeSetInstance_ID ==0)
										{
											FDialog.error(m_WindowNo, "FillMandatory","Attributeset Instance for product "+product.getName());
											isEntered=false;// 29 July 09
											return;
										}
									//}
							 }
							 else
							 {
								 //System.out.println("null");	 
							 }
							 */
							 
							 if(product.getM_AttributeSet_ID()<=0)
							 {
								 String msg= "Product : "+ product.getValue()+"- "+product.getName() +" is not an Attribute Product";							 
								 FDialog.error(m_WindowNo, form, "Error", msg);
									isEntered=false;// 29 July 09
									return;
							 }
						}
						BigDecimal total_bom_qty=Env.ZERO;
						HashMap prodMap=new HashMap();
						//05 July 09
						for (int i = 0; i < m_selectionList.size(); i++)
						{
							if (isSelectionSelected(m_selectionList.get(i)))
							{
								int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
								MProduct extra_product=new MProduct(Env.getCtx(),M_Product_ID_For_BOM,null);
								String productValue1=extra_product.getValue();
								//13 June 10
								BigDecimal qty = Env.ZERO; 
								try
								{
									qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
									total_bom_qty=total_bom_qty.add(qty);//16 June 10
								}
								catch(Exception e1)
								{
									//NumberFormatException
									System.out.println("Exception:"+e1.getMessage());
									FDialog.error(m_WindowNo, form, "Error", "Give correct Qty Entry for "+productValue1);
									isEntered=false;// 29 July 09
									return;
								}
								if(qty.compareTo(Env.ZERO)< 0)
								{
									FDialog.error(m_WindowNo, form, "Error", "Given qty for "+productValue1+" can not be negative.");
									isEntered=false;// 29 July 09
									return;
								}
								
								if(extra_product.get_ID()>1) {
				                    String costingMethod = extra_product.getCostingMethod(as);
				                    if (costingMethod == null)
				                    {
				                    	FDialog.error(m_WindowNo, "Error", "No Costing Method For Product: "+extra_product.getValue()+"-"+extra_product.getName());
				                    	isEntered=false;// 29 July 09
										return;
				                    }
				                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
				                    	FDialog.error(m_WindowNo, "Error","COSTINGMETHOD_StandardCosting Mandatory For Product: "+extra_product.getValue()+"-"+extra_product.getName());
				                        isEntered=false;// 29 July 09
										return;
				                    }
				                    int M_AttributeSet_ID=extra_product.getM_AttributeSet_ID();
				                    if(M_AttributeSet_ID<1) {
				                    	FDialog.error(m_WindowNo, "Error","M_AttributeSet_ID setup Not Found For Product: "+extra_product.getValue()+"-"+extra_product.getName()+" <br> Please contact with IT dept.");
				                        isEntered=false;// 29 July 09
										return;
				                    }
				                    if(extra_product != null && extra_product.get_ID()>1 && extra_product.isItem()){
				                        BigDecimal cost=getCurrentcost(extra_product,null);
				                        if(cost.signum()!=1 ){
				                        	FDialog.error(m_WindowNo, "Error","Product Standard Cost (Cost Element=Material) Not found. Product: " + extra_product.getValue() + "-"+extra_product.getName());
				                            isEntered=false;// 29 July 09
											return;
				                        }
				                    }
				                }
				                //Rifat End 
								
								prodMap.put(""+M_Product_ID_For_BOM, qty); //09 Aug 10
							}
						}
						
						if(extraProductList !=null && extraProductList.size()>0)
						{	
							for(int i=0;i<extraProductList.size();i++ )
							{
								Vector v_m=(Vector)extraProductList.get(i);
								BigDecimal extraQnty=Env.ZERO;
								int productId=0;
								String productValue1="";
								if(v_m !=null)
								{
									String s="";
									
									Object productAttribute1Value=null;
									
									
									for (int k=0;k<v_m.size();k++)
									{
										if(k==2)
										{
											Textbox extraproductQty2 = new Textbox();
											extraproductQty2=(Textbox)v_m.get(k);
											extraQnty =new BigDecimal(extraproductQty2.getValue());
											total_bom_qty=total_bom_qty.add(extraQnty);//16 June 10
										}
										else if(k==4)
										{
											productId=Integer.parseInt((String)v_m.get(k));
											MProduct extra_product=new MProduct(Env.getCtx(),productId,null);
											productValue1=extra_product.getValue();
											
											//===for std cost
											if(extra_product.get_ID()>1) {
							                    String costingMethod = extra_product.getCostingMethod(as);
							                    if (costingMethod == null)
							                    {
							                    	FDialog.error(m_WindowNo, "Error","No Costing Method For Product: "+extra_product.getValue()+"-"+extra_product.getName());
							                    	isEntered=false;// 29 July 09
													return;
							                    }
							                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
							                    	FDialog.error(m_WindowNo, "Error","COSTINGMETHOD_StandardCosting Mandatory For Product: "+extra_product.getValue()+"-"+extra_product.getName());
							                    	isEntered=false;// 29 July 09
													return;
							                    }
							                    int M_AttributeSet_ID=extra_product.getM_AttributeSet_ID();
							                    if(M_AttributeSet_ID<1) {
							                    	FDialog.error(m_WindowNo, "Error","M_AttributeSet_ID setup Not Found For Product: "+extra_product.getValue()+"-"+extra_product.getName()+" <br> Please contact with IT dept.");
							                    	isEntered=false;// 29 July 09
													return;
							                    }
							                    if(extra_product != null && extra_product.get_ID()>1 && extra_product.isItem()){
							                        BigDecimal cost=getCurrentcost(extra_product,null);
							                        if(cost.signum()!=1 ){
							                        	FDialog.error(m_WindowNo, "Error","Product Standard Cost (Cost Element=Material) Not found. Product: " + extra_product.getValue() + "-"+extra_product.getName());
							                        	isEntered=false;// 29 July 09
														return;
							                        }
							                    }
							                }
							                //Rifat End 
										}
									}
								}
								//System.out.println("extraQnty.compareTo(Env.ZERO)"+extraQnty.compareTo(Env.ZERO));
								if(extraQnty.compareTo(Env.ZERO)< 0)
								{
									FDialog.error(m_WindowNo, form, "Error", "Given qty for "+productValue1+" can not be negative.");
									isEntered=false;// 29 July 09
									return;
								}
								prodMap.put(""+productId, extraQnty); //09 Aug 10
							}
						}

						//09 Aug 10
						/*code opened by priyanka at date 2019-02-04 to add Tolerence limit
						String isPriceTolerenced=isPriceTolerenced(prodMap,m_product,m_qty);
						if(isPriceTolerenced!=null && !isPriceTolerenced.equals(""))
						{
							FDialog.error(m_WindowNo, form, "Error", isPriceTolerenced);
							isEntered=false;// 29 July 09
							return ;
						}
						 */
						String shortage_msg=isAvailableProducts();
						if(shortage_msg!=null && !shortage_msg.equals(""))
						{
							shortage_msg="<font size=-2>Insufficient inventory,Can not continue.</font> <br>"+shortage_msg;
							FDialog.error(m_WindowNo, form, "Error", shortage_msg);
							isEntered=false;// 29 July 09
							return ;
						}
						
						//25 June 09
						//System.out.println("m_qty.compareTo(Env.ZERO)::"+m_qty.compareTo(Env.ZERO));
						if(m_qty.compareTo(Env.ZERO)!=1)
						{	
							FDialog.error(m_WindowNo, form, "Error", "Production Qty Can not be equal/less than Zero.");
							isEntered=false;// 29 July 09
							return ;
						}
						//16 June 10
						if(total_bom_qty.compareTo(Env.ZERO)!=1)
						{	
							FDialog.error(m_WindowNo, form, "Error", "Total Consumed Qty Can not be equal/less than Zero.");
							isEntered=false;// 29 July 09
							return ;
						}
//						isSave=cmd_save();	
//						
//						if(info !=null && !info.equals(""))
//						{
//							FDialog.info(m_WindowNo, form, info);
//						}
						String errMsg="";
						try 
						{
							/*
							 * 03 Sep 09 code blocked
							BigDecimal totalQty=Env.ZERO;
							String givenProductList_msg="<br><b><font size=2>Confirm Production Qty.</font></b><br><table border='1'>" +
									"<tr BGCOLOR='#FFFF00'><td><font size=1>Feed:"+m_product.getValue()+"</font></td><td colspan=2><font size=1>Qty:"+m_qty+"</font></td></tr>" +
									"<tr tr BGCOLOR='#87AFC7'><td><font size=1>ProductVal</font></td><td><font size=1>ProductName</font></td><td><font size=1>Qty</font></td></tr>";
							Iterator iterator = givenProductList_hm.keySet().iterator();
							while( iterator. hasNext() )
							{
								String key=(String)iterator.next();
								Vector v=(Vector)givenProductList_hm.get(key);
								String prodValue=(String)v.get(0);
								String prodName=(String)v.get(1);
								//String givenQty_str=(String)v.get(2);
								BigDecimal givenQty=(BigDecimal)v.get(2);
								totalQty=totalQty.add(givenQty);
								givenProductList_msg=givenProductList_msg+"<tr><td><font size=-2>"+prodValue+"</font></td><td><font size=-2>"+prodName+"</font></td><td><font size=-2>"+givenQty+"</font></td></tr>";
							}
							givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"+totalQty+"</font></td></tr>";
							givenProductList_msg=givenProductList_msg+"</table>";
							*/
							// 03 Sep 09
							
							issueData1.clear();//std cost
							
							BigDecimal totalQty=Env.ZERO;
							String givenProductList_msg="<br><b><font size=2>Confirm Production Qty.</font></b><br><table border='1'>" +
									"<tr BGCOLOR='#FFFF00'><td><font size=1>Feed:"+m_product.getValue()+"</font></td><td colspan=2><font size=1>Qty:"+m_qty+"</font></td></tr>" +
									"<tr tr BGCOLOR='#87AFC7'><td><font size=1>ProductVal</font></td><td><font size=1>ProductName</font></td><td><font size=1>Qty</font></td></tr>";
							Iterator iterator = totalQtyMap.keySet().iterator();
							while( iterator. hasNext() )
							{
								String key=(String)iterator.next();
								int mProdId=Integer.parseInt(key);
								MProduct prod=new MProduct(Env.getCtx(),mProdId,null);
								String prodValue=prod.getValue();
								String prodName=prod.getName();
								String qtyStr=(String)totalQtyMap.get(key);
								BigDecimal givenQty=new BigDecimal(qtyStr);
								totalQty=totalQty.add(givenQty);
								
								/* get the bomline Products & its quantity with extra product
							     *  @Date 09 Oct 2019
							     *  Sysnova @ Ayesha
							     *  Request From ----(shusmita apu)
							     */								
								Vector<Object> pline = new Vector<Object>();
								pline.add(mProdId);
								pline.add(givenQty);									
								issueData1.add(pline);
								
								givenProductList_msg=givenProductList_msg+"<tr><td><font size=-2>"+prodValue+"</font></td><td><font size=-2>"+prodName+"</font></td><td><font size=-2>"+givenQty+"</font></td></tr>";
							}
							givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"+totalQty+"</font></td></tr>";
							givenProductList_msg=givenProductList_msg+"</table>";
							
							if(issueData1.size()<=0) {
								info = " Issue Product Not found "
										+ "For <br>Product ("+product.getValue()+") "+product.getName();
								FDialog.error(m_WindowNo, "Error", info);
								isEntered=false;// 29 July 09
								return ;
							}
							
							try {
								FDialog.ask(m_WindowNo, form,givenProductList_msg, new Callback<Boolean>() {
									
									@Override
									public void onCallback(Boolean result) 
									{
											if(result)
											{
												
												//isSave=cmd_save();
												// 12 July 09
												if(!isSave)
												{	
													try {
														isSave=cmd_save();
													} catch (Exception e) {
														// TODO Auto-generated catch block
														e.printStackTrace();
													}
												}
												else
												{
													info="Production Order Already Saved.";
													FDialog.info(m_WindowNo, form, info);
												}
												isEntered=false;// 29 July 09
											
											}
											else
											{

												isEntered=false;// 29 July 09
												return ;
											
											}
											//System.out.println("isSave::"+isSave);
											try
											{
												SessionManager.getAppDesktop().closeActiveWindow();
											}
											catch (Exception e3) 
											{
												System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
											}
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
													FDialog.error(m_WindowNo, form, "Rollbacked:",info);info="";												
												}
											}
									}
								});
							} catch (Exception e2) {
								// TODO: handle exception
							}

							
						} catch (Exception e11) 
						{
							e11.printStackTrace();
							System.out.println("e11"+e11.getMessage());
						}
						catch(Error err)
						{
							System.out.println("err"+err.getMessage());
						}
//						try
//						{
//							SessionManager.getAppDesktop().closeActiveWindow();
//						}
//						catch (Exception e3) 
//						{
//							System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
//						}
//						if(info !=null && !info.equals(""))
//						{
//							FDialog.info(m_WindowNo, form, info);
//						}	
				   } catch (Exception e1) 
				   {
					   e1.printStackTrace();
				   }
			   }
			   else
			   {
			   }
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed

	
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

	/**************************************************************************
	 * 	Save Selection
	 * 	@return true if saved
	 * @throws Exception 
	 */
	
	private boolean cmd_save() throws Exception
	{
		//boolean isSave=false;
		//boolean isSave=true;// 12 July
		//int M_Production_ID=save_Production(); //Muntasim 21 may 09
		//M_Production_ID=save_Production();//Muntasim 21 may 09
		PP_Order_ID=  MFG_Save();
				
				//save_Production1();//Muntasim 31 Oct 10
		//boolean runProcess=run_process(M_Production_ID);
		return isSave;
	}	//	cmd_save
	
	
	private int MFG_Save() {
		//03 Sep 09
		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		try {
			shortage_msg1=checkTotalQty(totalQtyMap);
		} catch (Exception e2) {
			// TODO Auto-generated catch block
			e2.printStackTrace();
		}	
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			shortage_msg1="<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>\n"+shortage_msg1;
			isInsufficient=true;
		}
		if(isInsufficient)
		{
			isEntered=false;// 29 July 09
			isSave=false;
			info=shortage_msg1;
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//get dated timestamp
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();

			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			
			//get product id
			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			int M_Product_ID=m_product.getM_Product_ID();
			
			//get MAttributeSet 
			MAttributeSet mAttributeSet=m_product.getAttributeSet();
	
			//save MProduction 
			M_Production_ID=0;// Muntasim 21 MAy 09
			//13 Oct 10
			//Savepoint sp1=null;
			try
			{
				
				/*String trxName=Trx.createTrxName("KFdPrd"); ////KfgVoidOrder
		      	trx = Trx.get(trxName, true);
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1"); //end block
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WFeedProduction.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());		      	
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
			  */
				
				boolean isCommit= true;//==============Ayesha 20/06/2020
				/*String trxName=Trx.createTrxName("KFdPrd"); ////KfgVoidOrder
		      	trx = Trx.get(trxName, true);
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1");*/
				//==============Ayesha 20/06/2020
				/*	trx = Trx.get(Trx.createTrxName(trxName), true);
					System.out.println("WFeedProduction.java=====trx.getTrxName()::"+trx.getTrxName());
					System.out.println("IsTransaction Active: "+trx.isActive());		      	
			      	trx.start();
					System.out.println("IsTransaction Active: "+trx.isActive());
				*/	
				
				trx = null;
				trx = Trx.get(Trx.createTrxName("SoybeanExtrusion"), true);
				System.out.println("WSoybeanExtrusion.java=====trx.getTrxName()::"+get_TrxName());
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
					return 0;
				}
				
				
				if(trx.isActive())
				{
					
					BigDecimal Order_Qty=new BigDecimal(productQty.getValue());
					
					info="";
					int S_Resource_ID=0;
					
					if(S_Resource_ID == 0)
						S_Resource_ID=get_S_Resource_ID(AD_Org_ID,M_Product_ID);
					
					MProduct product = MProduct.get(Env.getCtx(), M_Product_ID);
					
					MPPProductPlanning m_product_planning = null;
					m_product_planning = MPPProductPlanning.find(Env.getCtx() ,0,
							0, S_Resource_ID, 
							product.getM_Product_ID(), get_TrxName());				
					if(m_product_planning==null){
						isCommit=false;
						info= "MRP Error while Checking For <br>Product ("+product.getValue()+") "+product.getName()+
								". Product Planning Not Found";
						FDialog.error(m_WindowNo, "Error", info);
						return 0;
					}
					if (m_product_planning.getPP_Product_BOM_ID() <= 0 )
					{
						isCommit=false;
						info=" Product Planning BOM Formula Not Found For <br>Product ("+product.getValue()+") "+product.getName();
						FDialog.error(m_WindowNo, "Error", info);
						return 0;
					}      
					if (m_product_planning.getAD_Workflow_ID() <= 0 )
					{
						isCommit=false;
						info = " Product Planning Workflow Not Found For <br>Product ("+product.getValue()+") "+product.getName();
						
						FDialog.error(m_WindowNo, "Error", info);
						return 0;
					} 
					MWorkflow wf= new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(),get_TrxName());
					if (!wf.isValid())
					{
						isCommit=false;
						info = " Product Workflow Not Valid For <br>Product ("+product.getValue()+") "+product.getName();
						FDialog.error(m_WindowNo, "Error", info);
						return 0; 
					}
					if (m_product_planning.getPlanner_ID() <= 0)
					{
						isCommit=false;
						info = " Product Planning Planner Not Found For <br>Product ("+product.getValue()+") "+product.getName();
						
						FDialog.error(m_WindowNo, "Error", info);
						return 0; 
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
						return 0;
					}
					if (m_product_planning.getOrder_Policy() == null)
					{
						info = " Product Planning Order_Policy Not Fond For <br>Product ("+product.getValue()+") "+product.getName();
						isCommit=false;
						FDialog.error(m_WindowNo, "Error", info);
						return 0;	
					}
					if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity))
					{
						info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("+product.getValue()+") "+product.getName();
						isCommit=false;
						FDialog.error(m_WindowNo, "Error", info);
						return 0;
					}
					if (Order_Qty.compareTo(Env.ZERO)!=1)
					{
						info = " Product Planning OrderQty Should be Grater than Zero"
								+ "For <br>Product ("+product.getValue()+") "+product.getName();
						isCommit=false;
						FDialog.error(m_WindowNo, "Error", info);
						return 0;
					}
					
					if(issueData1.size()<=0) {
						info = " Issue Product Not found "
								+ "For <br>Product ("+product.getValue()+") "+product.getName();
						isCommit=false;
						FDialog.error(m_WindowNo, "Error", info);
						return 0;
					}
					
					String productionName="production-"+now;
					CreatePPOrderIssueAndReceipt crt=new CreatePPOrderIssueAndReceipt();
			    	int PP_Order_ID=crt.createPPOrder(get_TrxName(),M_Product_ID,AD_Org_ID,ad_warehouse_id
			    			,0,Order_Qty,DateTrx,M_Locator_ID);
			    	if(PP_Order_ID > 0 && isCommit ){
						MPPOrder order = new MPPOrder(Env.getCtx(),PP_Order_ID, get_TrxName());
						info="Manufacturing Order No : "+order.getDocumentNo();
						
						//isCommit=crt.saveIssue(get_TrxName(),order,M_Product_ID,M_Locator_ID,ad_warehouse_id,Order_Qty,DateTrx,issueData);
						
						isCommit=crt.saveIssue(get_TrxName(),order,M_Product_ID,M_Locator_ID,ad_warehouse_id,Order_Qty,DateTrx,issueData1); //get all data from issueData1
						
						if(isCommit){
							isCommit=crt.createReceipt(get_TrxName(),order,M_Locator_ID,M_Product_ID,0
									,Order_Qty,DateTrx);
							if(isCommit==false) {
								info= " Manufacturing Order not closed. ";
							}else {
								order.setDescription("[Feed("+m_product.getValue()+")"+productionName+"]");
								if(!order.save())
								{
									isCommit=false;
								}
							}
							
						}else {
							info= " Products not issued .";
						}
						
			    	}
			    	else{
						info="Manufacturing Order Not Saved.";
						isCommit=false;
			    	}
					
					
					if (isCommit==true)
					{
						//trx.getConnection().commit();
						trx.commit();
						isSave=true;
						if (trx != null){
							trx.close();
							set_TrxName(null);
						}
					}
					else 
					{
						isCommit=false;
						try {
							//trx.getConnection().rollback(sp1);
							trx.rollback();
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep"
									+ e1.getMessage());
						}
						String lastError = CLogger.retrieveErrorString("");
						String retMsg =lastError+"<font color=red><br>Error: Production Document Not Saved. Please try again.</font>";
						FDialog.error(m_WindowNo,  "Error", ""+retMsg);
					}
			  }
			else {
				System.out.println("Error :Transaction "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
				}
  
			}
			catch(Exception e)
			{
				System.out.println("feed production order exception "+e.getMessage());
				info="<font color=red> Error :Production Not Saved.Plese Give entry Again.</font>";
				isSave=false;
				try
				{
					//trx.getConnection().rollback();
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
			//System.out.print("isSaveProduction:::"+isSaveProduction+"---isSaveProductionPlan::"+isSaveProductionPlan+"---lineCount:::"+lineCount);
		}
		return M_Production_ID;
	}

	private int save_Production () throws Exception
	{
		//03 Sep 09
		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		shortage_msg1=checkTotalQty(totalQtyMap);	
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			shortage_msg1="<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>\n"+shortage_msg1;
			isInsufficient=true;
		}
		if(isInsufficient)
		{
			isEntered=false;// 29 July 09
			isSave=false;
			info=shortage_msg1;
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//get dated timestamp
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();

			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			
			//get product id
			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			int M_Product_ID=m_product.getM_Product_ID();
			
			//get MAttributeSet 
			MAttributeSet mAttributeSet=m_product.getAttributeSet();
	
			//save MProduction 
			//int M_Production_ID=0;//Muntasim 21 may 09
			M_Production_ID=0;// Muntasim 21 MAy 09
			MProduction mp=new MProduction(Env.getCtx(),M_Production_ID,null);
			String productionName="production-"+now;
			mp.setName(productionName);
			mp.setMovementDate(DateTrx);
			mp.set_ValueOfColumn("IsCreated", true);
			mp.setAD_Org_ID(AD_Org_ID);
			boolean isSaveProduction=mp.save();
			M_Production_ID=mp.getM_Production_ID();
			//Muntasim 21 may 09
			if(!isSaveProduction)
			{
				info="Error :Not Saved Production";
			}
			else
			{
				mp.setDescription(M_Production_ID+"[Feed("+m_product.getValue()+")-"+productionName+"]");
				mp.save();
			}
	
			info=M_Production_ID+"["+productionName+"]";
			//save MProductionPlan
			int M_ProductionPlan_ID=0;
			int productionPlanLine=0;  //Ayesha--03/07/2020
			MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,null);
			mprodPlan.setM_Production_ID(M_Production_ID);
			mprodPlan.setM_Product_ID(M_Product_ID);
			mprodPlan.setM_Locator_ID(M_Locator_ID);
			mprodPlan.setAD_Org_ID(AD_Org_ID);
			mprodPlan.setDescription(m_product.getVersionNo());
			//start Ayesha--03/07/2020
			productionPlanLine=productionPlanLine+10;
			mprodPlan.setLine(productionPlanLine);
			//end ayesha--03/07/2020
			m_qty = new BigDecimal(productQty.getValue());
			mprodPlan.setProductionQty(m_qty);
			boolean isSaveProductionPlan=mprodPlan.save();
			M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
	
			//save MProductionLine
			int lineCount = 0;
			int Line=0;
			
			//set the attribute set instance id for produced product
			int produce_M_Product_Catagory_ID=0;
			produce_M_Product_Catagory_ID=m_product.getM_Product_Category_ID();
			int produce_M_Product_AttributeSetInstance_ID=0;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
					int M_AttributeSetInstance_ID =0;
					if(m_attributesetInsValue != null)
					{
						M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
					}
					int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
					int bom_M_Product_Catagory_ID=0;
					MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID_For_BOM,null);
					bom_M_Product_Catagory_ID=bproduct.getM_Product_Category_ID();
					
					System.out.println("bom_M_Product_Catagory_ID::"+bom_M_Product_Catagory_ID+"produce_M_Product_AttributeSetInstance_ID::"+produce_M_Product_AttributeSetInstance_ID);
					
					 if(mAttributeSet !=null)
					 {
							if(produce_M_Product_Catagory_ID==bom_M_Product_Catagory_ID)
							{
								produce_M_Product_AttributeSetInstance_ID=M_AttributeSetInstance_ID;
								break;
							}
					 }
					
				}	//	line selected
			}	//	for all bom lines
	
			
			
			System.out.println("$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$$produce_M_Product_AttributeSetInstance_ID::"+produce_M_Product_AttributeSetInstance_ID); //32 0ct 09
			
			//insert product to be produced
			int M_ProductionLine_ID=0;
			MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
			mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
			mprodLine.setM_Product_ID(M_Product_ID);
			mprodLine.setM_Locator_ID(M_Locator_ID);
			mprodLine.setAD_Org_ID(AD_Org_ID);
			mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
			mprodLine.setMovementQty(m_qty);
			mprodLine.setProcessed(false);
			Line=Line+100;
			mprodLine.setLine(Line);
			mprodLine.setM_AttributeSetInstance_ID(produce_M_Product_AttributeSetInstance_ID);
			mprodLine.save();
	
			//	for all bom lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					BigDecimal qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
					int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
					//insert attribute set
					Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
					int M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
					
					//	Create Line
					M_ProductionLine_ID=0;
					//System.out.println("---------------Qnty:"+qty+"qty.compareTo(Env.ZERO)::"+qty.compareTo(Env.ZERO));
					//if(qty.compareTo(Env.ZERO)!=0)//23 June 09
					if(qty.compareTo(Env.ZERO)> 0)//05 July 09
					{	
						mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Product_ID(M_Product_ID_For_BOM);
						mprodLine.setM_Locator_ID(M_Locator_ID);
						mprodLine.setAD_Org_ID(AD_Org_ID);
						mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
						mprodLine.setMovementQty(qty.negate());
						mprodLine.setProcessed(false);
						mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						Line=Line+100;
						mprodLine.setLine(Line);
						
						if (mprodLine.save())
						{	
							lineCount++;
						}
						else
						{
							log.log(Level.SEVERE, "Line not saved");
							System.out.println("Line not saved");
						}
					}
				}	//	line selected
			}	//	for all bom lines
	
			//Save extra productline
			boolean isSaveXraProduct=save_extraProduct(M_ProductionPlan_ID,M_Locator_ID,AD_Org_ID,Line);
			
			
			//10 MAy code Added
			try
			{
				if(mp !=null)
				{	
					if(isLineCreated(M_Production_ID))
					{	
						System.out.println("Feed Production run process 1 start");
						String retMsg="";
						trx = Trx.get(Trx.createTrxName(trxName), true); // 29 July 09
						KFGProductionProcess productionProcess=new KFGProductionProcess();
						retMsg=productionProcess.productionProcess(mp.get_ID(), trx);
						System.out.println("retMsg::"+retMsg);
						if(retMsg !=null && !retMsg.equals("OK"))
						{
							info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
						}
						System.out.println("Feed Production  run process 1 end\n\n\n\n\n\n======================================");
					}
					else
					{
						info="Error :Feed Production order is not Saved/completed.";
					}
				}
			}
			catch(Exception e)
			{
				System.out.println("run process exception "+e.getMessage());
				info="Error:\nProduction order is not complete.Try after solving the error.";
			}
			//System.out.print("isSaveProduction:::"+isSaveProduction+"---isSaveProductionPlan::"+isSaveProductionPlan+"---lineCount:::"+lineCount);
			isSave=true; // 12 July
		}
		return M_Production_ID;
	}	
	
	private int save_Production1 () throws Exception
	{
		//03 Sep 09
		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		shortage_msg1=checkTotalQty(totalQtyMap);	
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			shortage_msg1="<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>\n"+shortage_msg1;
			isInsufficient=true;
		}
		if(isInsufficient)
		{
			isEntered=false;// 29 July 09
			isSave=false;
			info=shortage_msg1;
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//get dated timestamp
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();

			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			
			//get product id
			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			int M_Product_ID=m_product.getM_Product_ID();
			
			//get MAttributeSet 
			MAttributeSet mAttributeSet=m_product.getAttributeSet();
	
			//save MProduction 
			M_Production_ID=0;// Muntasim 21 MAy 09
			//13 Oct 10
			//Savepoint sp1=null;
			try
			{
				
				/*String trxName=Trx.createTrxName("KFdPrd"); ////KfgVoidOrder
		      	trx = Trx.get(trxName, true);
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1");*/
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WFeedProduction.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());		      	
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
			   if(trx.isActive())
			   {
				set_TrxName(trx.getTrxName());   
				//MProduction mp=new MProduction(Env.getCtx(),M_Production_ID,null);
				MProduction mp=new MProduction(Env.getCtx(),M_Production_ID,get_TrxName());
				String productionName="production-"+now;
				mp.setName(productionName);
				mp.setMovementDate(DateTrx);
				mp.set_ValueOfColumn("IsCreated", true);
				mp.setAD_Org_ID(AD_Org_ID);
				boolean isSaveProduction=mp.save();
				M_Production_ID=mp.getM_Production_ID();
				//Muntasim 21 may 09
				if(!isSaveProduction)
				{
					info="Error :Not Saved Production";
				}
				else
				{
					mp.setDescription(M_Production_ID+"[Feed("+m_product.getValue()+")-"+productionName+"]");
					mp.save();
				}
		
				info=M_Production_ID+"["+productionName+"]";
				//save MProductionPlan
				int M_ProductionPlan_ID=0;
				
				int productionPlanLine=0;  //Ayesha--13/06/2020
				
				//MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,null);
				MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());//13 Oct 10
				mprodPlan.setM_Production_ID(M_Production_ID);
				mprodPlan.setM_Product_ID(M_Product_ID);
				mprodPlan.setM_Locator_ID(M_Locator_ID);
				mprodPlan.setAD_Org_ID(AD_Org_ID);
				mprodPlan.setDescription(m_product.getVersionNo());
				
				//start Ayesha--13/06/2020
				productionPlanLine=productionPlanLine+10;
				mprodPlan.setLine(productionPlanLine);
				//end ayesha--13/06/2020
				
				m_qty = new BigDecimal(productQty.getValue());
				mprodPlan.setProductionQty(m_qty);
				boolean isSaveProductionPlan=mprodPlan.save();
				M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
		
				//save MProductionLine
				int lineCount = 0;
				int Line=0;
				
				//set the attribute set instance id for produced product
				int produce_M_Product_Catagory_ID=0;
				produce_M_Product_Catagory_ID=m_product.getM_Product_Category_ID();
				int produce_M_Product_AttributeSetInstance_ID=0;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
						int M_AttributeSetInstance_ID =0;
						if(m_attributesetInsValue != null)
						{
							M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
						}
						int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
						int bom_M_Product_Catagory_ID=0;
						MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID_For_BOM,null);
						bom_M_Product_Catagory_ID=bproduct.getM_Product_Category_ID();
						
						System.out.println("bom_M_Product_Catagory_ID::"+bom_M_Product_Catagory_ID+"produce_M_Product_AttributeSetInstance_ID::"+produce_M_Product_AttributeSetInstance_ID);
						
						 if(mAttributeSet !=null)
						 {
								if(produce_M_Product_Catagory_ID==bom_M_Product_Catagory_ID)
								{
									produce_M_Product_AttributeSetInstance_ID=M_AttributeSetInstance_ID;
									break;
								}
						 }
						
					}	//	line selected
				}	//	for all bom lines
				//insert product to be produced
				int M_ProductionLine_ID=0;
				//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
				MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); //13 Oct 10
				mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
				mprodLine.setM_Product_ID(M_Product_ID);
				mprodLine.setM_Locator_ID(M_Locator_ID);
				mprodLine.setAD_Org_ID(AD_Org_ID);
				mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
				mprodLine.setMovementQty(m_qty);
				mprodLine.setProcessed(false);
				Line=Line+100;
				mprodLine.setLine(Line);
				mprodLine.setM_AttributeSetInstance_ID(produce_M_Product_AttributeSetInstance_ID);
				mprodLine.save();
		
				//	for all bom lines
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						//insert product componenets
						BigDecimal qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
						int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
						//insert attribute set
						Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
						int M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
						
						//	Create Line
						M_ProductionLine_ID=0;
						if(qty.compareTo(Env.ZERO)> 0)//05 July 09
						{	
							//mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
							mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); //13 Oct 10
							mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
							mprodLine.setM_Product_ID(M_Product_ID_For_BOM);
							mprodLine.setM_Locator_ID(M_Locator_ID);
							mprodLine.setAD_Org_ID(AD_Org_ID);
							mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
							mprodLine.setMovementQty(qty.negate());
							mprodLine.setProcessed(false);
							mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							Line=Line+100;
							mprodLine.setLine(Line);
							
							if (mprodLine.save())
							{	
								lineCount++;
							}
							else
							{
								log.log(Level.SEVERE, "Line not saved");
								System.out.println("Line not saved");
							}
						}
					}	//	line selected
				}	//	for all bom lines
		
				//Save extra productline
				boolean isSaveXraProduct=save_extraProduct(M_ProductionPlan_ID,M_Locator_ID,AD_Org_ID,Line);
				
				//10 MAy code Added
					if(mp !=null)
					{	
						System.out.println("Feed Production run process 1 start");
						String retMsg="";
						//trx = Trx.get(Trx.createTrxName(trxName), true); // 29 July 09
						KFGProductionProcess productionProcess=new KFGProductionProcess();
						retMsg=productionProcess.productionProcess(mp.get_ID(), trx);
						System.out.println("retMsg::"+retMsg);
						if(retMsg !=null && !retMsg.equals("OK"))
						{
							info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
						    //
							System.out.println("feed production order not saved");
							info="<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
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
						else
						{
							trx.commit();
							isSave=true;
						}
						System.out.println("Feed Production  run process 1 end\n\n\n\n\n\n======================================");
					}
			  }
			else {
				System.out.println("Error :Transaction "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
				}
  
			}
			catch(Exception e)
			{
				System.out.println("feed production order exception "+e.getMessage());
				info="<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
				isSave=false;
				try
				{
					//trx.getConnection().rollback();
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
			//System.out.print("isSaveProduction:::"+isSaveProduction+"---isSaveProductionPlan::"+isSaveProductionPlan+"---lineCount:::"+lineCount);
		}
		return M_Production_ID;
	}	

	//@SuppressWarnings("deprecation")
	/*
	private boolean run_process (int M_Production_ID)
	{
		//  Prepare Process 
		int AD_Proces_ID = 137;	//	M_Production Run process
		MPInstance instance = new MPInstance(Env.getCtx(), AD_Proces_ID, 0);
		if (!instance.save())
		{
			return false;
		}
		ProcessInfo pi = new ProcessInfo ("WProduction", AD_Proces_ID);
		pi.setAD_PInstance_ID (instance.getAD_PInstance_ID());
		pi.setAD_User_ID (Env.getAD_User_ID(Env.getCtx()));
		pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		pi.setRecord_ID(M_Production_ID);
		
		MPInstancePara ip = new MPInstancePara(instance, 10);
		ip.setParameter("Selection","Y");
		
		if (!ip.save())
		{
			String msg = "No Parameter added";  //  not translated
			log.log(Level.SEVERE, msg);
			return false;
		}
			//	Execute Process
		ProcessCtl worker = new ProcessCtl(null, m_WindowNo, pi, trx);
		worker.start();    
		return true;
	}	//	run_process
	*/
	
	public void reloadXtraProduct()
	{
		//System.out.println("extraProductList::"+extraProductList);
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			xtaProdMainPanel.appendChild(xtaProdSubPanel);
			
			
			
			//xtaProdSubPanel.setWidth("100%");
			//xtaProdSubPanel.setHeight("100%");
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
					//System.out.println("---------------save_extraProduct  extraQnty:"+extraQnty+"extraQnty.compareTo(Env.ZERO)::"+extraQnty.compareTo(Env.ZERO));
					//if(extraQnty.compareTo(Env.ZERO)!=0)//23 June 09
					if(extraQnty.compareTo(Env.ZERO)>0)//05 July 09
					{	
						//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
						MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); //13 Oct 10
						mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Product_ID(productId);
						mprodLine.setM_Locator_ID(M_Locator_ID);
						mprodLine.setMovementQty(extraQnty.negate());
						mprodLine.setProcessed(false);
						mprodLine.setAD_Org_ID(AD_Org_ID);
						mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
						if(M_AttributeSetInstance_ID !=0)
						{
							mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						}
						Line1=Line1+100;
						mprodLine.setLine(Line1);
						mprodLine.save();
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
		else
		{	
			if(((String)name).equals("AD_Org_ID"))
			{
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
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
		}

		//System.out.println("AD_Org_ID::"+AD_Org_ID+"M_Locator_ID::"+M_Locator_ID);
		
		KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.removeAllItems();
		locatorField.removeAllItems();
		dispose();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
	}   //  vetoableChange

	
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	private String isAvailableProducts() throws Exception
	{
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
				BigDecimal qty1=Env.ZERO;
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
		}
		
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
//		sql.append(
//				"SELECT"+ 
//				//-- Product
//				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
//				//--  Locator
//				" s.M_Locator_ID, "+// 4
//				//-- Storage
//				" s.QtyOnHand-s.QtyReserved AS QtyAvailable" +
//				" FROM M_Storage s"+
//				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
//				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
//				" WHERE " +
//				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
//				" AND s.M_Product_ID in ("+productIdStr+")" +
//				"order by p.Value"
//				);
		
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,"+  //1
				//-- Storage
				//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable" + //2
				"coalesce( sum( s.qtyonhand) ,0) AS QtyAvailable" + //2  19 Nov 09
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				" AND s.M_Product_ID in ("+productIdStr+")" +
				" AND s.M_AttributeSetinstance_ID > 0" +
				" group by p.M_Product_ID,s.M_Product_ID " 
				+ " having coalesce(sum(s.qtyonhand) ,0) > 0 " 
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
					" AND s.M_Product_ID in ("+productIdStr+")"+
					" AND s.M_AttributeSetinstance_ID  >0 " +//==Ayesha
					" group by p.M_Product_ID,s.M_Product_ID" 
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
	 * Delete alll the records as an error has been occured.
	 */
	

	private boolean deleteAllRecords() throws Exception 
	{
		boolean retVal=false;
		String sql="";
		sql = " DELETE  FROM M_ProductionLine "
			+ " WHERE M_ProductionLine_ID in "
			+ "("+M_Production_ID+")";
		System.out.println("sql::"+sql);
		DB.executeUpdate(sql, null);
		sql = " DELETE  FROM M_ProductionPlan "
			+ " WHERE M_Production_ID in "
			+ "("+M_Production_ID+")";
		System.out.println("sql::"+sql);
		DB.executeUpdate(sql, null);
		sql = " DELETE  FROM M_Production "
			+ " WHERE M_Production_ID in "
			+ "("+M_Production_ID+")";
		System.out.println("sql::"+sql);
		DB.executeUpdate(sql, null);
		return retVal;
	}
	
	/**
	 *  Check if Line is created
	 *  
	 *  @author Muntasim
	 *  @date 01 Sep 09
	 */
	private boolean isLineCreated(int headerId) throws Exception
	{
		boolean isCreated=false;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT"+
				" m_productionline_id " +
				" from " +
				" m_productionline " +
				" where " +
				" m_productionplan_id " +
				"	in " +
				"	(select m_productionplan_id from  m_productionplan  " +
				"		where " +
				" 	M_Production_ID="+headerId+")" +
				"");
		System.out.println("isLineCreated sql::"+sql.toString());
		log.fine("isLineCreated SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					isCreated=true;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return isCreated;
	}
	
	/*
	 * isPriceTolerenced
	 * @author Muntasim
	 * @date 09 Aug 10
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
					" AD_Client_ID=1000000 AND AD_Org_ID="+AD_Org_ID+" " +
					" AND M_Product_ID in ("+productIdStr+")" +
					" AND C_AcctSchema_ID=1000000 " +
					" AND M_CostType_ID=1000000 " +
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
							reqQty=(BigDecimal)hm.get(""+product_id);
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