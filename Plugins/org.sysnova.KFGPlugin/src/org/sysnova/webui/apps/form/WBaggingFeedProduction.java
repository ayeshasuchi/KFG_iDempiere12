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
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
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
import org.adempiere.webui.editor.WAddProductEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
//import org.adempiere.webui.panel.ADTabpanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.X_T_Bill_MR;
import org.libero.process.CreatePPOrderIssueAndReceipt;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWorkflow;
import org.libero.model.MPPOrder;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.sysnova.webui.editor.WBagFeedProductionEditor;
import org.sysnova.webui.factory.BaggingFeedProduction;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;


public class WBaggingFeedProduction extends BaggingFeedProduction implements IFormController,EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}
	
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WBaggingFeedProduction.class);
	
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
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="KBagMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/**	List of A Qty quantities		*/
	private ArrayList<Textbox>		m_BaggingRemainderQtyList = new ArrayList<Textbox>();
	/**	List of B quantities		*/
	private ArrayList<Textbox>		m_BagFilledQtyList = new ArrayList<Textbox>();
	private ArrayList<String> movementDocList = new ArrayList<String>();
	private String info="";

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();

	int ad_warehouse_id=0;
	
	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid(); 
	Rows productRows = productLayout.newRows();

	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	
	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();
	
	Row rcvProductRow = null;
	Row rcvProductColRow = null;
	private Groupbox grpReceivePanel = new Groupbox();
	Panel rcvDataListPanel = new Panel();
	
	Grid prcvProductLayout = new Grid();
	Rows prcvProductRows = prcvProductLayout.newRows();
	Row prcvProductColRow = null;
	Panel prcvDataListPanel = new Panel();


	/**	List of all selectors		*/
	private ArrayList m_BaggingCompleteList = new ArrayList();
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v 1.3.2 2010/12/22"; //22 Dec 10 06:00 PM
	int M_Movement_ID=0; // 01 Sep 09
	boolean commitok = true;	
	/////////////////////////////////////////////////////////////
	//by ayesha for extra product
	ArrayList extraConsumeProdList = new ArrayList();
	private Button addextraProductbtn= new Button ("Add Product");
	private GridWindow m_mWindow = null;
	ArrayList alreadyshownProduct = new ArrayList();
	int rsl=0;
	/////////////////////////////////////////////////////////////
	public WBaggingFeedProduction()
	{
	
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 //17 June 09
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
		
		//17 June 09
		MLookup orgL = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgL, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);

		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//17 June 09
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
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org:"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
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
		
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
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
		wareHouseField.setWidth("150px");
		locatorField.setWidth("150px");
		
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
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

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		//mainLayout
		//	Enabled in ActionPerformed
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
		
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);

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
			if(wareHouseKeyNamePair.length ==2) // 05 May 10
			{
				wareHouseField.setSelectedIndex(1);
			}
			//01 Aug 09
			if(wareHouseKeyNamePair[1].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[1].getKey();
			}
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		wareHouseField.setWidth("150px");
		locatorField.setWidth("150px");
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		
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
	 */
	
	private void createSelectionPanel2()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		
		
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
		
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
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
		wareHouseField.setWidth("150px");
		locatorField.setWidth("150px");
		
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
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel2

	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";//17 June 09
//		System.out.println("sql"+sql);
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
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getLocators

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		
		m_AvlQtyList.clear();
		m_BaggingRemainderQtyList.clear();
		m_BagFilledQtyList.clear();
		m_BaggingCompleteList.clear();
		
		extraConsumeProdList.clear();
		alreadyshownProduct.clear();
		
		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:32%;overflow:auto;position:absolute;width:98%");		
		form.appendChild(grpSelectProd);
		grpReceivePanel.setStyle("height:40%; width:98%; top:49%; position:absolute; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption("Products In Location");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine=0;
		Object orgFieldValue = orgField.getValue();

		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				addProductLines(m_product, m_qty);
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
	}	//	createMainPanel

	
	/**
	 * 	Add Product Lines to this.
	 * 	
	 * 	@param product product
	 * 	@param qty quantity
	 */
	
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

		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}

		productColRow =productRows.newRow();

		Label t=new Label("select");
		productColRow.appendCellChild(t,1);

		t=new Label("ProductCode");
		productColRow.appendCellChild(t,1);

		t=new Label("Product");
		productColRow.appendCellChild(t,2);
		//t=new Label("Total KG In Machine");
		//productColRow.appendCellChild(t,1);
		t=new Label("Total KG In Bags");
		productColRow.appendCellChild(t,1);
		t=new Label("BaggingComplete");
		productColRow.appendCellChild(t,1);
		
		productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:180px; width:100%; overflow:auto");
		productLayout.setStyle("height:131px; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			addProductLine(productLine);
		}
		//log.fine("#" + productList.size());
	}	//	addBOMLines
	
	ArrayList consumeProdList = new ArrayList();
	ArrayList saveIssueList = new ArrayList();
	ArrayList actualQtyList =new ArrayList();
	int produce_prod_ID=0;
	BigDecimal produce_qty=Env.ZERO;
	int move_prod_ID=0;
	BigDecimal move_qty=Env.ZERO;
	WNumberEditor actualqtyField = null;
	
	public void addReceiveLines(int mainConsume_prod_ID, BigDecimal produceQty,boolean isbagComplete,BigDecimal r_bagFilledQty) {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}
		
		if (prcvProductColRow != null) {
			prcvProductColRow.getChildren().clear();
		}
		if (prcvProductRows != null) {
			prcvProductRows.getChildren().clear();
		}
		
		consumeProdList.clear();
		actualQtyList.clear();
		
		//=============by ayesha for extra product
		extraConsumeProdList.clear();
		alreadyshownProduct.clear();
		
		prcvProductColRow = prcvProductRows.newRow();
		prcvProductColRow.appendCellChild(addextraProductbtn,8);
		addextraProductbtn.addActionListener(this);
		//============================			
		prcvProductColRow = prcvProductRows.newRow();
		
		produce_prod_ID = mainConsume_prod_ID; //getProduceProd_ID(mainConsume_prod_ID); //Ayesha as discussed with shohorab vai, no b_
		produce_qty = produceQty;
		move_prod_ID=mainConsume_prod_ID;
		move_qty=produceQty;
		
		int locatorTo_ID=getFinishedGoodsLocationID (ad_warehouse_id);
		MLocator loc=new MLocator(Env.getCtx(),locatorTo_ID,null);
		MProduct mp= new MProduct(Env.getCtx(),produce_prod_ID,null);
		
		Label t6 = new Label("Production Locator");
		t6.setStyle("font-weight:bold");
		prcvProductColRow.appendCellChild(t6,1);
		
		Label t7 = new Label(""+loc.getValue());
		t7.setStyle("font-weight:bold;color : blue");
		prcvProductColRow.appendCellChild(t7,1);
		
		Label t1 = new Label("Produce Product");
		t1.setStyle("font-weight:bold");
		prcvProductColRow.appendCellChild(t1,1);
		
		Label t2 = new Label(""+mp.getValue()+"-"+mp.getName());
		t2.setStyle("font-weight:bold;color : blue");
		prcvProductColRow.appendCellChild(t2,1);
				
		Label t3 = new Label("Produce Qty");
		t3.setStyle("font-weight:bold");
		prcvProductColRow.appendCellChild(t3,1);
		
		Label t4 = new Label(""+produce_qty);
		t4.setStyle("font-weight:bold;color : blue");
		prcvProductColRow.appendCellChild(t4,1);
		
		Label t5 = new Label("Actual Produce Qty");
		t5.setStyle("font-weight:bold");
		prcvProductColRow.appendCellChild(t5,1);
		
		actualqtyField =  new WNumberEditor("actualPQtyField", false, false, true, DisplayType.Quantity, "");
		prcvProductColRow.appendCellChild(actualqtyField.getComponent(),1);
		actualqtyField.setReadWrite(true);
		actualqtyField.setValue(produce_qty);;

		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
				
		t = new Label("Consume Product");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("UOM");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Available Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Required Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Actual Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		consumeProdList = getConsumeProductFromBOM(produce_prod_ID);
		rsl=0;
		for(int i=0;i<consumeProdList.size();i++){
			Vector pline=(Vector)consumeProdList.get(i);
			int bom_prod_ID=(Integer)pline.get(0);
			BigDecimal bomQty=(BigDecimal)pline.get(1);
			BigDecimal consumeQty=bomQty; 
			rsl=rsl+1;
			addDisplay(i+1,consumeQty,bom_prod_ID,isbagComplete,r_bagFilledQty,mainConsume_prod_ID);
			
		}

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(prcvDataListPanel);
		prcvDataListPanel.appendChild(prcvProductLayout);
		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:52%;top:8%; width:100%; overflow:auto");
		//rcvProductLayout.setStyle("height:131px; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Consume Product List";
		
		Caption title = new Caption(title1);
		grpReceivePanel.appendChild(title);
	} // addBOMLines
	private void addDisplay(int sl,BigDecimal consumeQty,int bom_prod_ID,boolean isbagComplete,BigDecimal r_bagFilledQty, int mainConsume_prod_ID) {

		rcvProductColRow = rcvProductRows.newRow();
		Vector line =new Vector();
		
		//rcvProductColRow.appendCellChild(new Label(""+sl),1);
		rcvProductColRow.appendCellChild(new Label(""+rsl),1);
		
		MProduct prod=new MProduct(Env.getCtx(),bom_prod_ID,null);
		
		Label pcode = new Label(""+prod.getValue()+"-"+prod.getName());
		rcvProductColRow.appendCellChild(pcode,1);
		
		MUOM um=new MUOM(Env.getCtx(),prod.getC_UOM_ID(),null);

		rcvProductColRow.appendCellChild(new Label(""+um.getUOMSymbol()),1);
		rcvProductColRow.appendCellChild(new Label(""+getAvlQty(bom_prod_ID).setScale(2,BigDecimal.ROUND_HALF_UP)),1); //.setScale(2,BigDeci)

		if(consumeQty.compareTo(Env.ZERO) ==1 ) {
			rcvProductColRow.appendCellChild(new Label(""+consumeQty.setScale(2,BigDecimal.ROUND_HALF_UP)),1);
		}else {
			rcvProductColRow.appendCellChild(new Label(""+Env.ZERO.setScale(2,BigDecimal.ROUND_HALF_UP)),1);
		}
		//rcvProductColRow.appendCellChild(new Label(""+consumeQty),1);
		
		BigDecimal actualQty = consumeQty;
		if(isbagComplete && bom_prod_ID == mainConsume_prod_ID ) {
			actualQty = r_bagFilledQty;
		}

		WNumberEditor rqtyField =  new WNumberEditor("actualQtyField", false, false, true, DisplayType.Quantity, "");
		rcvProductColRow.appendCellChild(rqtyField.getComponent(),1);
		rqtyField.setReadWrite(true);
		rqtyField.setValue(actualQty);;
		actualQtyList.add(rqtyField);
		
	} // addDisplay
	
	private BigDecimal getAvlQty(int prod_id){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;
		int m_LocatorTo_ID=getFinishedGoodsLocationID(ad_warehouse_id);
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w "+
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "+
				" JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +prod_id +
				//" AND l.M_Locator_ID="+m_LocatorTo_ID
				" AND l.M_Locator_ID="+M_Locator_ID +" and s.M_AttributeSetInstance_ID >0 "
				//" and s.qtyonhand > 0 "
				);

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;
	
	}
	
	private int getProduceProd_ID(int prod_ID) {
		int produceProd_ID=0;
		MProduct mp=new MProduct(Env.getCtx(),prod_ID,null);	
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try{
			String sql_chk = "SELECT M_Product_ID "
					+ " FROM    M_Product "
					+ " WHERE value = 'b-"+mp.getValue()+"'"
					+ " and isActive='Y' and isBOM='Y' ";
			
			pstmt = DB.prepareStatement(sql_chk.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				produceProd_ID=rs.getInt(1);
			}
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return produceProd_ID;
	}
	
	private ArrayList getConsumeProductFromBOM(int prod_ID){
		
		ArrayList bomList=new ArrayList();
		
		try{
			String sql_chk = "SELECT bml. M_Product_ID,qtybom "
					+ " FROM    T_AlternateProduct_BOMLine bml"
					+ " Join T_AlternateProduct_BOM bm on (bm.T_AlternateProduct_BOM_ID=bml.T_AlternateProduct_BOM_ID)"
					+ " WHERE bm.M_Product_ID = "+prod_ID
					+ " and bm.isActive='Y' and bml.isActive='Y' ";
			
			PreparedStatement pstmt = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line=new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2).multiply(produce_qty));
				
				bomList.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		if(bomList.size()==0) {
			try{
				String sql_chk = "SELECT bml. M_Product_ID,qtybom "
						+ " FROM    PP_Product_BOMLine bml"
						+ " Join PP_Product_BOM bm on (bm.PP_Product_BOM_ID=bml.PP_Product_BOM_ID)"
						+ " WHERE bm.M_Product_ID = "+prod_ID
						+ " and bm.isActive='Y' and bml.isActive='Y' ";
				
				PreparedStatement pstmt = DB.prepareStatement(sql_chk.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector line=new Vector();
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2).multiply(produce_qty));
					
					bomList.add(line);
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e1)
			{
				log.log(Level.SEVERE,"", e1);
			}
		}
		
		return bomList;
	}

	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		sql = new StringBuffer("");
		sql.append(
				 // 05 May 10
			/*	" SELECT  "+
				" s.M_Product_ID,max(p.Value),max(p.Name), s.M_Locator_ID,  "+
				" sum(coalesce(s.qtyonhand ,0)) AS avlQty , "+
				" sum (s.qtyonhand) as qtyonhand "+
				" FROM M_StorageOnHand s   "+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "+
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) "+
				" WHERE   "+
				"      s.AD_Org_ID    = "+ AD_Org_ID    +
				" AND  s.M_Locator_ID = "+ M_Locator_ID +
				" AND  s.AD_Client_ID =" + AD_Client_ID +
				" AND  p.isBom='Y'  "+
				" group by s.M_Product_ID,s.M_Locator_ID "+
				" having sum(coalesce( s.qtyonhand ,0)) <> 0  "+
			*/	
				
			" SELECT  "+
			" p.M_Product_ID,max(p.Value),max(p.Name) "
			+ "  from M_Product p   "+
			" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) "+
			" WHERE   "+
			" p.isBom='Y'  "+
			" and p.product_org_id = "+AD_Org_ID+ //by ayesha
			" group by p.M_Product_ID "
			+ "order by p.Value "+
				"");
				
		System.out.println("Bag Movement sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					//if(!rs.getString(2).contains("L")) {
					if(!rs.getString(2).endsWith("L")) {
						Vector<Object> line = new Vector<Object>();
					    line.add(new Boolean(false));       						//  line0-Selection===================0
						KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
						line.add(pp);                                               //===========line1[product key pair]
						//line.add(rs.getString(5));      				    		//===========line2[available qty]
						line.add("0");      				    		//===========line2[available qty]
						line.add(Env.ZERO);									//===========line3[reserved qty]
						data.add(line);
					}
					
				}
			rs.close();
			pstmt.close();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("---"+e.getMessage());
		}

		//System.out.println("data::"+data);
		return data;
	}

	/**
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		int productId=0;
		String availableQty="";
		String reservedQty="";

		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		availableQty=(String)productLine.get(2);
		reservedQty=productLine.get(3).toString();
		System.out.println("availableQty:::"+availableQty+"reservedQty:"+reservedQty);
		 MProduct product = new MProduct(Env.getCtx(),productId,null);

		 if (product == null)
			return;
		addDisplay (product,availableQty,reservedQty);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param M_Product_ID product
	 *	@param lineQty qty
	 */

	private void addDisplay (MProduct product,String availableQty,String reservedQty)
	{
		
		productRow =productRows.newRow();

		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		//	Add to List & display
		int M_Product_ID=product.get_ID();
		String productName=product.getName();
		m_productList.add (new Integer(M_Product_ID));

		//add product Name
		Label productValuelabel = new Label(product.getValue());
		productRow.appendCellChild(productValuelabel,1);
		
		//add product Name

		Label label = new Label(productName);
		productRow.appendCellChild(label,2);

		// add avl Qty
		m_AvlQtyList.add(availableQty);

		//add baggingReminderQty 
		Textbox baggingReminderQty = new Textbox();
		
		baggingReminderQty.setValue(availableQty);
		baggingReminderQty.setTooltiptext("ReservedQty:  "+reservedQty); // 05 May 10
		baggingReminderQty.setWidth("70px");
		baggingReminderQty.setReadonly(true);
		//productRow.appendCellChild(baggingReminderQty,1);
		
		m_BaggingRemainderQtyList.add(baggingReminderQty);
		
		//add bagFilledQty 
		Textbox bagFilledQty = new Textbox();
		bagFilledQty.setWidth("70px");
		bagFilledQty.setValue("0");
		bagFilledQty.setEnabled(false);
		bagFilledQty.addEventListener(Events.ON_CHANGE, this);
		bagFilledQty.addEventListener(Events.ON_OK, this);
		productRow.appendCellChild(bagFilledQty,1);
		m_BagFilledQtyList.add(bagFilledQty);
		
		Checkbox cb_baggingComplete = new Checkbox();
		cb_baggingComplete.setSelected(false);
		cb_baggingComplete.setEnabled(true);
		cb_baggingComplete.addActionListener(this);		
		m_BaggingCompleteList.add(cb_baggingComplete);
		productRow.appendCellChild(cb_baggingComplete,1);
		
		//Muntasim 05 May 10
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			//cb.setEnabled(false);
		}
	}	//	addDisplay

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		Object orgFieldValue = orgField.getValue();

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
		else if (source instanceof Textbox)
		{
			
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				Textbox bagFilledQty = (Textbox)m_BagFilledQtyList.get(i);
				if (source == bagFilledQty)
				{
					Checkbox cb=(Checkbox) m_selectionList.get(i);
					boolean selected = isSelectionSelected(cb);
					if(selected) {
						bagFilledQty.setEnabled(selected);
						//return;
						BigDecimal b_bagFilledQty = new BigDecimal(bagFilledQty.getValue());
						int productID=(Integer)m_productList.get(i);
						
						Checkbox bagComplete=(Checkbox)m_BaggingCompleteList.get(i);
						boolean isbagComplete = isSelectionSelected(bagComplete);
						
						Textbox bagFilledQtyLabel = (Textbox)m_BaggingRemainderQtyList.get(i);
						BigDecimal r_bagFilledQty = new BigDecimal(bagFilledQtyLabel.getValue());
						
						addReceiveLines(productID,b_bagFilledQty,isbagComplete,r_bagFilledQty); //===============need to work
					}
				}
			}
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
				//dispose();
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
			try 
			{
				String isPeriodOpen=isPeriodOpen();
				if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
				{
					isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
					isEntered=false;// 29 July 09
					return ;
				}
				
				//06 June 09
				String givenMovementList_msg="<br><b><font size=1>Confirm Bag Movement Qty.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"" +
						"<br><table border='1'>" +
						"<tr>" +
						"<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>" +
						//"<td BGCOLOR='#87AFC7'><font size=1>Total KG In Machine</font></td>" +
						"<td BGCOLOR='#4E9258'><font size=1>Total KG In Bags</font></td>" +
						"<td><font size=1>BaggingComplete</font></td>" +
						"</tr>";

				BigDecimal TotalQty=Env.ZERO;
				
				BigDecimal TotalBagFilledQty=Env.ZERO;
				BigDecimal TotalBaggingRemainderQty=Env.ZERO;
				
				String productName="";
				MProduct product1=null; 
				
				//validations
				boolean isAtLeastOneSelected=false;
				BigDecimal move_remain_qty=Env.ZERO;
				int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						TotalQty=Env.ZERO;
						isAtLeastOneSelected=true;
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 move_prod_ID =M_Product_ID1;
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName()+"["+product1.getValue()+"]";

						 BigDecimal baggingRemainderQty = new BigDecimal(((Textbox)m_BaggingRemainderQtyList.get(i)).getValue());
						 move_remain_qty = baggingRemainderQty;
						 TotalBaggingRemainderQty=TotalBaggingRemainderQty.add(baggingRemainderQty);

						BigDecimal bagFilledQty = new BigDecimal(((Textbox)m_BagFilledQtyList.get(i)).getValue());
						move_qty=bagFilledQty;
						TotalBagFilledQty=TotalBagFilledQty.add(bagFilledQty);
						
				/*		String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
						TotalQty=TotalQty.add(baggingRemainderQty);
						
						//07 June 09
						if(bagFilledQty.compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Total KG In Bags Qty   must be less than or equal avlQty .["+product1.getValue()+"]");
							isEntered=false;// 29 July 09
							return;
						}
					*/	
						if(bagFilledQty.compareTo(Env.ZERO)< 1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Given qty for ["+productName+"] can not be zero/negative.");
							isEntered=false;// 29 July 09
							return;
						}
						
						
						///================
						
						MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
		                MAcctSchema as = acctschemas[0];
		                if(product1.get_ID()>1) {
		                    String costingMethod = product1.getCostingMethod(as);
		                    if (costingMethod == null)
		                    {
		                        throw new AdempiereException("No Costing Method For Product: "+product1.getValue()+"-"+product1.getName());
		                    }
		                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
		                        throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+product1.getValue()+"-"+product1.getName());
		                    }
		                    int M_AttributeSet_ID=product1.getM_AttributeSet_ID();
		                    if(M_AttributeSet_ID<1) {
		                        throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+product1.getValue()+"-"+product1.getName()+" <br> Please contact with IT dept.");
		                    }
		                    if(product1 != null && product1.get_ID()>1 && product1.isItem()){
		                        BigDecimal cost=getCurrentcost(product1,null);
		                        if(cost.signum()!=1 ){
		                            throw new AdempiereException("Product Standard Cost (Cost Element=Material) Not found. Product: " + product1.getValue() + "-"+product1.getName());
		                        }
		                    }
		                }
		                //Rifat End 
		                
		                

						String isBaggingCompleteStr="No";
						boolean isBaggingComplete=isSelectionSelected(m_BaggingCompleteList.get(i));
						if(isBaggingComplete)
						{
							isBaggingCompleteStr="Yes";
						}
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-1>"+productName+"</font></td>" +
									//"<td><font size=-1>"+m_AvlQty+"</font></td>" +
									"<td><font size=-1>"+bagFilledQty+"</font></td>" +
									"<td><font size=-1>"+isBaggingCompleteStr+"</font></td>" +
								"</tr>";
					}
				}		
				//if no row selected		
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered=false;// 29 July 09
					return;
				}
				

				//==================MO checking

				String info1 ="";
				int S_Resource_ID=0;
				
				if(S_Resource_ID == 0)
					S_Resource_ID=get_S_Resource_ID(AD_Org_ID,produce_prod_ID);
				
				MProduct product = MProduct.get(Env.getCtx(), produce_prod_ID);
				
				if (product==null)
				{
					
					String msg= "Produce Product not found";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered=false;
					return;
				}
				
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
                MAcctSchema as = acctschemas[0];
                if(product.get_ID()>1) {
                    String costingMethod = product.getCostingMethod(as);
                    if (costingMethod == null)
                    {
                        throw new AdempiereException("No Costing Method For Product: "+product.getValue()+"-"+product.getName());
                    }
                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
                        throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+product.getValue()+"-"+product.getName());
                    }
                    int M_AttributeSet_ID=product.getM_AttributeSet_ID();
                    if(M_AttributeSet_ID<1) {
                        throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+product.getValue()+"-"+product.getName()+" <br> Please contact with IT dept.");
                    }
                    if(product != null && product.get_ID()>1 && product.isItem()){
                        BigDecimal cost=getCurrentcost(product,null);
                        if(cost.signum()!=1 ){
                            throw new AdempiereException("Product Standard Cost (Cost Element=Material) Not found. Product: " + product.getValue() + "-"+product.getName());
                        }
                    }
                }
                //Rifat End 
                
                
				
				if (product.getM_AttributeSet_ID() <=0)
				{
					
					String msg= "Product : "+ product.getValue()+"- "+product.getName() +" is not an Attribute Product";
					FDialog.error(m_WindowNo, form, "Error", msg);
					isEntered=false;
					return;
				}
				
				MPPProductPlanning m_product_planning = null;
				m_product_planning = MPPProductPlanning.find(Env.getCtx() ,0,
						0, S_Resource_ID, 
						product.getM_Product_ID(), null);				
				if(m_product_planning==null){
					isEntered=false;
					info1= "MRP Error while Checking For <br>Product ("+product.getValue()+") "+product.getName()+
							". Product Planning Not Found";
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (m_product_planning.getPP_Product_BOM_ID() <= 0 )
				{
					isEntered=false;
					info1=" Product Planning BOM Formula Not Found For <br>Product ("+product.getValue()+") "+product.getName();
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}      
				if (m_product_planning.getAD_Workflow_ID() <= 0 )
				{
					isEntered=false;
					info1 = " Product Planning Workflow Not Found For <br>Product ("+product.getValue()+") "+product.getName();					
					FDialog.error(m_WindowNo, "Error", info);
					return;
				} 
				MWorkflow wf= new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(),null);
				if (!wf.isValid())
				{
					isEntered=false;
					info1 = " Product Workflow Not Valid For <br>Product ("+product.getValue()+") "+product.getName();
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (m_product_planning.getPlanner_ID() <= 0)
				{
					isEntered=false;
					info1 = " Product Planning Planner Not Found For <br>Product ("+product.getValue()+") "+product.getName();					
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (m_product_planning.getS_Resource_ID() <= 0)
				{
					info1 = " Product Planning getS_Resource_ID Not Found For <br>Product ("+product.getValue()+") "+product.getName();
					isEntered=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (m_product_planning.getOrder_Policy() == null)
				{
					info1 = " Product Planning Order_Policy Not Fond For <br>Product ("+product.getValue()+") "+product.getName();
					isEntered=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity))
				{
					info1 = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("+product.getValue()+") "+product.getName();
					isEntered=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				if (produce_qty.compareTo(Env.ZERO)!=1)
				{
					info1 = " Product Planning OrderQty Should be Greater than Zero"
							+ "For <br>Product ("+product.getValue()+") "+product.getName();
					isEntered=false;
					FDialog.error(m_WindowNo, "Error", info);
					return;
				}
				saveIssueList.clear();
												
				for(int i=0;i<consumeProdList.size();i++) {
					Vector pline=(Vector)consumeProdList.get(i);
					int bom_prod_ID=(Integer)pline.get(0);
					BigDecimal bomQty=(BigDecimal)pline.get(1);
					BigDecimal consumeQty=bomQty; 
					
					MProduct bprod = new MProduct(Env.getCtx(),bom_prod_ID,null);
					MUOM um=new MUOM(Env.getCtx(),bprod.getC_UOM_ID(),null);
					
					acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
	                as = acctschemas[0];
	                if(bprod.get_ID()>1) {
	                    String costingMethod = bprod.getCostingMethod(as);
	                    if (costingMethod == null)
	                    {
	                        throw new AdempiereException("No Costing Method For Product: "+bprod.getValue()+"-"+bprod.getName());
	                    }
	                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
	                        throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+bprod.getValue()+"-"+bprod.getName());
	                    }
	                    int M_AttributeSet_ID=product.getM_AttributeSet_ID();
	                    if(M_AttributeSet_ID<1) {
	                        throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+bprod.getValue()+"-"+bprod.getName()+" <br> Please contact with IT dept.");
	                    }
	                    if(product != null && product.get_ID()>1 && product.isItem()){
	                        BigDecimal cost=getCurrentcost(product,null);
	                        if(cost.signum()!=1 )
	                        {
	                        	MOrg org= new MOrg(Env.getCtx(), AD_Org_ID,get_TrxName());
	                        	FDialog.error(m_WindowNo, "Error", "Product Standard Cost (Cost Element=Material) Not found. <br>Product: " + bprod.getValue() + "-"+bprod.getName()+"<br> Organization: "+org.getName());
	                        	isEntered=false;
	                        	return ;
                        	}
	                    }
	                    else {
	                    	FDialog.error(m_WindowNo, "Error", "Product Standard Cost Not found");
	                    }
	                }
	                //Rifat End 
					
					
					WNumberEditor actualQtyBox=(WNumberEditor)actualQtyList.get(i);
					BigDecimal a_qty=(BigDecimal)actualQtyBox.getValue();
					
					BigDecimal avl_qty = getAvlQty(bom_prod_ID);
					String pp=um.getName();;
					
					if(um.getName().equals("Each")) {
						try {
							BigDecimal ac_qty=((BigDecimal)actualQtyBox.getValue()).setScale(0,BigDecimal.ROUND_FLOOR);
							BigDecimal difference = a_qty.subtract(ac_qty);
							if(difference.compareTo(Env.ZERO) != 0 && difference.compareTo(Env.ONE)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Actual Qty can not be fraction amount .["+bprod.getValue()+"-"+bprod.getName()+"]");
								isEntered=false;
								return;
							}
							
						}
						catch(Exception e1){
							FDialog.error(m_WindowNo, form, "Error", "Actual Qty can not be fraction amount .["+bprod.getValue()+"-"+bprod.getName()+"]");
							isEntered=false;
							return;
						}
						
					}
					
					if(bom_prod_ID != move_prod_ID) {
						
							if(a_qty != null && a_qty.compareTo(avl_qty)==1)
							{
								FDialog.error(m_WindowNo, form, "Error", "Actual Qty must be less than or equal to avlQty .["+bprod.getValue()+"-"+bprod.getName()+"]");
								isEntered=false;
								return;
							}
							if(bprod.getValue().endsWith("L")) {
								if(a_qty != null && a_qty.compareTo(Env.ZERO)< 1)
								{
									FDialog.error(m_WindowNo, form, "Error", "Given Actual qty for ["+bprod.getValue()+"-"+bprod.getName()+"] can not be zero/negative.");
									isEntered=false;
									return;
								}
							}
					}
			/*		else {
						if(a_qty.compareTo(move_remain_qty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Actual Qty must be less than or equal to remain qty.["+bprod.getValue()+"-"+bprod.getName()+"]");
							isEntered=false;
							return;
						}
						
					}
					*/
					if(a_qty != null && a_qty.compareTo(Env.ZERO)==1) {
					
						Vector<Object> line = new Vector<Object>();
						line.add(bom_prod_ID);
						line.add(a_qty);									
						saveIssueList.add(line);
					}
				}
				
				int lastSl= consumeProdList.size();
				
				if(extraConsumeProdList !=null && extraConsumeProdList.size()>0)
				{	
					for(int i=0;i<extraConsumeProdList.size();i++ )
					{
						Vector v_m=(Vector)extraConsumeProdList.get(i);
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
								}
								else if(k==4)
								{
									productId=Integer.parseInt((String)v_m.get(k));
									MProduct extra_product=new MProduct(Env.getCtx(),productId,null);
									productValue1=extra_product.getValue();
									//MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
					              //  MAcctSchema as = acctschemas[0];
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
						if(extraQnty.compareTo(Env.ZERO)< 0)
						{
							//FDialog.error(m_WindowNo, form, "Error", "Given qty for "+productValue1+" can not be negative.");
							//isEntered=false;// 29 July 09
							//return;
						}
						System.out.println(" sl "+i+lastSl);
						
						WNumberEditor actualQtyBox=(WNumberEditor)actualQtyList.get(i+lastSl);
						BigDecimal a_qty=(BigDecimal)actualQtyBox.getValue();
						System.out.println(" a_qty "+a_qty);
						
						MProduct bprod = new MProduct(Env.getCtx(),productId,null);
						BigDecimal avl_qty = getAvlQty(productId);
						
						if( a_qty != null &&   a_qty.compareTo(avl_qty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Actual Qty must be less than or equal to avlQty .["+bprod.getValue()+"-"+bprod.getName()+"]");
							isEntered=false;
							return;
						}
												
						if(a_qty != null &&   a_qty.compareTo(Env.ZERO)==1) {							
							Vector<Object> line = new Vector<Object>();
							line.add(productId);
							line.add(a_qty);									
							saveIssueList.add(line);
						}												
					}
				}
												
				if(saveIssueList.size() <=0 ) {
					FDialog.error(m_WindowNo, form, "Error", 
							"Issue Product Not found");
					isEntered=false;
					return;				
				}

				//06 June 09
				givenMovementList_msg=givenMovementList_msg+"</table><br>";
				try {
					FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									
									// 12 July 09
									if(!isSave)
									{	
										try {
											cmd_save();
										} catch (Exception e) {
											// TODO Auto-generated catch block
											e.printStackTrace();
										}
									}
									else
									{
										info="Record Already Saved.";
										FDialog.info(m_WindowNo, form, info);
									}
									isEntered=false;// 29 July 09
								
									
								}else
								{
									isEntered=false;// 29 July 09
									return;
								}
								//cmd_save();
								//System.out.println("isSave:::::"+isSave);
								try
								{
									//SessionManager.getAppDesktop().closeActiveWindow();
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
										clearAll();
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
				
				
				/*
				boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg);
				if(ask)
				{	
					// 12 July 09
					if(!isSave)
					{	
						cmd_save();
					}
					else
					{
						info="Record Already Saved.";
						FDialog.info(m_WindowNo, form, info);
					}
					isEntered=false;// 29 July 09
				}
				else
				{
					isEntered=false;// 29 July 09
					return;
				}
				//cmd_save();
				//System.out.println("isSave:::::"+isSave);
				try
				{
					//SessionManager.getAppDesktop().closeActiveWindow();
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
						clearAll();
					}
				}
				else{
					if(info !=null && !info.equals(""))
					{
						FDialog.error(m_WindowNo, form, "Rollbacked:",info);info="";												
					}
				} */
			} catch (Exception e1) 
			{
				e1.printStackTrace();
				System.out.println("e11"+e1.getMessage());
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			//30 Aug 09
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		//==============by ayesha for extra product
		else if(source ==addextraProductbtn) {
			
			boolean isselected = false;
			int sloc= -1;
			
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				Checkbox cb=(Checkbox) m_selectionList.get(i);
				if(isSelectionSelected(cb)) {
					isselected = true;
					sloc=i;	
				}
			}
						
			if(isselected == false) {			
				FDialog.error(m_WindowNo, form, "Error", "No record selecetd ");
				return ;				
			}
			
			if (produce_qty.compareTo(Env.ZERO)!=1)
			{
				FDialog.error(m_WindowNo, "Error", "Produce Qty can not be less than zero");
				return;
			}
			
			WBagFeedProductionEditor WAddProductEditor=new WBagFeedProductionEditor(m_mWindow,m_WindowNo,"AddProduct",null,extraConsumeProdList,null,false,"",M_Locator_ID,AD_Org_ID);//05 Dec 10
				WAddProductEditor.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					addextraProduct();
				}

				
			});
		}
		//end
		else
		{
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				enableOK();
			}
		}
	}	//	actionPerformed

	private void clearAll(){//=================2019-01-23
		isEntered = false;
		
		addProductLines(m_product, m_qty);
		addReceiveLines(0,Env.ZERO,false,Env.ZERO) ;
	}
	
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
	
	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				if(selected) {
					Textbox bagFilledQty = (Textbox)m_BagFilledQtyList.get(i);
					bagFilledQty.setEnabled(selected);
					//return;
					BigDecimal b_bagFilledQty = new BigDecimal(bagFilledQty.getValue());
					int productID=(Integer)m_productList.get(i);;
					
					Checkbox bagComplete=(Checkbox)m_BaggingCompleteList.get(i);
					boolean isbagComplete = isSelectionSelected(bagComplete);
					
					Textbox bagFilledQtyLabel = (Textbox)m_BaggingRemainderQtyList.get(i);
					BigDecimal r_bagFilledQty = new BigDecimal(bagFilledQtyLabel.getValue());
					
					addReceiveLines(productID,b_bagFilledQty,isbagComplete,r_bagFilledQty); //===============need to work
				}
			}
			else if (source == m_BaggingCompleteList.get(i))
			{
				boolean selected = isSelectionSelected(m_selectionList.get(i));
				if(selected) {
					Textbox bagFilledQty = (Textbox)m_BagFilledQtyList.get(i);
					BigDecimal b_bagFilledQty = new BigDecimal(bagFilledQty.getValue());
					int productID=(Integer)m_productList.get(i);
					
					Checkbox bagComplete=(Checkbox)m_BaggingCompleteList.get(i);
					boolean isbagComplete = isSelectionSelected(bagComplete);
					
					Textbox bagFilledQtyLabel = (Textbox)m_BaggingRemainderQtyList.get(i);
					BigDecimal r_bagFilledQty = new BigDecimal(bagFilledQtyLabel.getValue());
					
					addReceiveLines(productID,b_bagFilledQty, isbagComplete, r_bagFilledQty); //===============need to work
				}
				
			}
			else {
				Checkbox cb=(Checkbox) m_selectionList.get(i);
				cb.setSelected(false);
				Textbox bagFilledQty = (Textbox)m_BagFilledQtyList.get(i);
				bagFilledQty.setEnabled(false);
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

	/**************************************************************************
	 * 	Save Selection
	 * 	@return true if saved
	 * @throws Exception 
	 */
	
	private void cmd_save() throws Exception
	{
		save_Move();
	}	//	cmd_save
	
	
	private void save_Move() throws Exception
	{
		//20 Aug 09
		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		shortage_msg1=isAvailableCurrentProducts1(); // 05 May 10
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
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
			//  Locator
			
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID=0;
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			if(locatorFieldvalue!=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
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
	
			
			int M_LocatorTo_ID=0;
			M_LocatorTo_ID=getFinishedGoodsLocationID(M_Warehouse_ID);
	
			
			MMovement mMovement =null;
			
			String productName="";
			MProduct product1=null; 
				

			//start saving
			int mInventoryForBagFilledId=0;
			int mInventoryForPhysicalInvAdjustmentId=0;
			MInventory mInventoryForBagFilled=null;
			MInventory mInventoryForPhysicalInvAdjustment=null;
			
			BigDecimal actual_produce_Qty=(BigDecimal)actualqtyField.getValue();
			
			try{				
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WBagMovement1.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());	      	
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
				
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
					
				}
				
			    if(trx.isActive())
			     { 				
			     set_TrxName(trx.getTrxName());
			//	for all product lines
			//for (int i = 0; i < m_selectionList.size(); i++)
			//{
				if (move_prod_ID > 0 && move_qty.compareTo(Env.ZERO)==1) //isSelectionSelected(m_selectionList.get(i))
				{
					String description="";
					int C_DocType_ID=0;
					/*					
					if(move_prod_ID > 0 && move_qty.compareTo(Env.ZERO)==1 )
					{	
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						now = new Timestamp(System.currentTimeMillis()); 
						description="From Bag Feed Production Form . Movement-"+now;
						mMovement.setDescription(description);
						C_DocType_ID=1000022;//Material Movement KFG 26 JUly 09
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						mMovement.setMovementDate(DateTrx);//added 12 jan 2009
						
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							info="Error:Not saved.\n";
							isSave=false;
							commitok = false;
						}
						else
						{
							M_Movement_ID=mMovement.get_ID();
							String mMovemenDocumentNo=mMovement.getDocumentNo();
							info=info+mMovemenDocumentNo+" ["+description+"]\n";
						}
					}
					
					if(mMovement !=null && move_qty.compareTo(Env.ZERO)==1 && commitok == true)
					{
						ArrayList attributeset=this.product_AttributeIns_ID(move_prod_ID,M_Warehouse_ID,M_Locator_ID);
						String m_attributesetInsFromId_str=null;
						int m_locatorFrom_id=0;
						BigDecimal movqty=Env.ZERO;
						BigDecimal remqty=move_qty;
						Boolean isEnter=true;
						MMovementLine mMovementLine=null;
						int mMovementLine_LineNo=0;
	
						for(int j=0;(j < attributeset.size())&&(isEnter==true);j++)
						{
							Vector attribute_set=(Vector)attributeset.get(j);
							BigDecimal lineqty=(BigDecimal)attribute_set.get(2);
							int M_AttributeSetInstance_ID = (Integer)attribute_set.get(1);
							int M_AttributeSetInstanceTo_ID=M_AttributeSetInstance_ID;

							if(remqty.compareTo(lineqty)==1){
								isEnter=true;
								movqty= lineqty;
								remqty=remqty.subtract(lineqty);
							}
							else{
								isEnter=false;
								movqty= remqty;
							}
						
							mMovementLine=new MMovementLine(mMovement);
							mMovementLine.setM_Product_ID(move_prod_ID);
							mMovementLine.setM_Locator_ID(M_Locator_ID);
							mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
							mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
							mMovementLine.setAD_Org_ID(AD_Org_ID);
							mMovementLine.setMovementQty(movqty);
							mMovementLine.setLine(mMovementLine_LineNo);
							boolean isSavemMovementLine=mMovementLine.save();
							if(!isSavemMovementLine)
							{
								info="Error:Not saved.\n["+info+"]";
								isSave=false;
								commitok = false;
							}
							else {
								mMovementLine_LineNo =mMovementLine_LineNo+10;
							}							
						}
					}
					//start processes
					if(mMovement !=null && commitok == true)
					{	
						//02 Sep 09
						if(M_Movement_ID != 0)
						{	
							String status = mMovement.completeIt();
							if(!status.equals(DocAction.STATUS_Completed)){
								info="Error:Movement can not be completed.\n["+info+"]";
								isSave=false;
								commitok = false;
							}
							else {
								mMovement.setDocStatus(status);							
								if(!mMovement.save()) {
									info="Error:Movement can not be updated with docstatus.\n["+info+"]";
									isSave=false;
									commitok = false;
								}
							}
						}
						else
						{
							info="MovementError :Movement Not Saved";
							isSave=false;commitok = false;
						}
					}
					*/
					//===================Create Manufacturing Order by Shusmita=====================
					
					//info="";
					if(commitok == true){
						int S_Resource_ID=0;
						
						if(S_Resource_ID == 0)
							S_Resource_ID=get_S_Resource_ID(AD_Org_ID,produce_prod_ID);
						
						MProduct product = MProduct.get(Env.getCtx(), produce_prod_ID);
						
						MPPProductPlanning m_product_planning = null;
						m_product_planning = MPPProductPlanning.find(Env.getCtx() ,0,
								0, S_Resource_ID, 
								product.getM_Product_ID(), trxName);				
						
										
				    	CreatePPOrderIssueAndReceipt crt=new CreatePPOrderIssueAndReceipt();
				    	int PP_Order_ID=crt.createPPOrder(get_TrxName(),produce_prod_ID,AD_Org_ID,ad_warehouse_id
				    			,0,move_qty,DateTrx,M_LocatorTo_ID); //produce_qty ,,ayesha locator
				    	if(PP_Order_ID > 0){
							MPPOrder order = new MPPOrder(Env.getCtx(),PP_Order_ID, get_TrxName());
							info=info+" <br> Manufacturing Order No : "+order.getDocumentNo();
							
					//isCommit=crt.saveIssue(get_TrxName(),order,M_Product_ID,M_Locator_ID,ad_warehouse_id,Order_Qty,DateTrx,issueData);
							
							//commitok=crt.saveIssue(get_TrxName(),order,produce_prod_ID,M_LocatorTo_ID,ad_warehouse_id,produce_qty,DateTrx,saveIssueList); //get all data from issueData1
							commitok=crt.saveIssue(get_TrxName(),order,produce_prod_ID,M_Locator_ID,ad_warehouse_id,produce_qty,DateTrx,saveIssueList); //get all data from issueData1

							
							if(commitok){
								commitok=crt.createReceipt(get_TrxName(),order,M_LocatorTo_ID,produce_prod_ID,0
										,actual_produce_Qty,DateTrx);
								
							}
							
				    	}
				    	else{
							info="Manufacturing Order Not Saved. "+info ;
							commitok=false;
				    	}
					}
					
					
					//=============+++End Create MO

				}	//	line selected
			//}	//	for all bom lines			 
			 System.out.println("Bag Feed Production run process 1 end");
			//before Commit..............Checking Status... .
			 if(commitok)
			   {
				 trx.commit();
			     isSave=true;
			   }
			 else
			 {
				   System.out.println("Bag Movement is not saved");
					//info="<font color=red>Error :Movement Document:"+mMovement.getDocumentNo()+"; "+movementDocList.toString()+" Not Saved.Plese Give entry Again.</font>";
					info="<font color=red>Error : Production Not Saved.Plese Give entry Again.</font>";
				   isSave=false;					
			    	try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx1 Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");	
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
				System.out.println("Bag Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				//info="<font color=red>Error :Movement Document:"+movementDocList.toString()+" Not Saved.Please Give entry Again.</font>";
				info="<font color=red>Error :Production Not Saved.Please Give entry Again.\n</font>"+e.getMessage();
				isSave=false;
				System.out.println("Excep"+e.getMessage());
		    	try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx1 Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");			
			}
			finally
			{
				if(trx !=null)
				{
					trx.close();
				}
			}
		}
	}	
	
	
	private ArrayList product_AttributeIns_ID(int m_pro_ID, int warehouseID,int locator_ID){

		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID, " +
				"coalesce(sum(s.qtyonhand),0)  AS QtyAvailable  " + 
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnHand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +warehouseID +
				" AND l.M_Locator_ID = "+locator_ID+
				" and asi.M_AttributeSetInstance_ID!=0"+
				"  and s.qtyonhand!=0 "+
				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate " +
				"order by asi.guaranteedate");


		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if(rs.getBigDecimal(3).compareTo(Env.ZERO)==1)
					{
						Vector<Object> line = new Vector<Object>();
						
						line.add(rs.getInt(1));
						line.add(rs.getInt(2));
						line.add(rs.getBigDecimal(3));
						data.add(line);
					}
					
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
	

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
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
		
		
		KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.removeAllItems();
		locatorField.removeAllItems();
		dispose();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
	}   //  vetoableChange
	
	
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
	
	/**
	 *  
	 *  getFinishedGoodsLocationID
	 *  @param int M_Warehouse_ID
	 *  @return int FinishedGoodsLocationID
	 */
	public int getFinishedGoodsLocationID (int M_Warehouse_ID)
	{
		int finishedGoodsLocationID=0;
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID_ctx=Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID_ctx=AD_Org_ID; //Env.getAD_Org_ID(Env.getCtx());
		
		//code added 29 jan
		//GojariafeedSales
		if(AD_Org_ID_ctx==1000093)
		{
			M_Warehouse_ID=1000057;
		}
		//TakurgaonFeedSales
		if(AD_Org_ID_ctx==1000028)
		{
			M_Warehouse_ID=1000036;
		}
		
		sql = new StringBuffer("");
		sql.append(
				"SELECT " +
				" M_Locator_ID ,Value  FROM  M_Locator"+ 
				" WHERE "+
				" AD_Org_ID="+AD_Org_ID_ctx+" AND "+ 
				" AD_Client_ID="+AD_Client_ID_ctx+" AND " +
				" M_Warehouse_ID="+M_Warehouse_ID+" AND " +
				" value like '%-FinishedGoods%'"+ 
				"");
		System.out.println("sql.toString()::"+sql.toString());
//		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					finishedGoodsLocationID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("---"+e.getMessage());
		}
		//System.out.println("-finishedGoodsLocationID--"+finishedGoodsLocationID);
		return finishedGoodsLocationID;		
	}   //  getFinishedGoodsLocationID
	
	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 *  @author Muntasim
	 *  @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception
	{
		//Muntasim 20 May
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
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
	 * 19 Aug 09
	 * get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList2(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,max(p.Value),max(p.Name),"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable" + //5  19 Nov 09
				" FROM M_StorageOnHand s"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001)" +// 05 May 10
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				" AND  p.isBom='Y' " + //05 May 10
				" group by s.M_Product_ID,s.M_Locator_ID" +
				" having sum(coalesce( s.qtyonhand ,0)) <> 0 " +
				"");
		System.out.println("getProductList2 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					data.add(line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("data::"+data);
		return data;
	}
	
	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts1() throws Exception
	{
		/*HashMap hm=new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				String productName=product1.getValue();
				BigDecimal othersQty = Env.ZERO;
				String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				BigDecimal m_AvlQty=m_AvlQty=new BigDecimal(m_AvlQty_str);
				othersQty=m_AvlQty;
				String key=""+M_Product_ID1;
				hm.put(key, othersQty);
			}
		}
		
		String shortage_msg="";
		int productId=0;
		String availableQty_str="";
		BigDecimal availableQty=Env.ZERO;
		ArrayList productList=this.getProductList2(AD_Org_ID,M_Locator_ID);
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			String key1="";
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				productId=pp.getKey();
				availableQty_str=(String)productLine.get(2);
				availableQty=new BigDecimal(availableQty_str);
				key1=""+productId;
			}
			if(hm.containsKey(key1))
			{
				BigDecimal availableQty1=(BigDecimal)hm.get(key1);
				if(availableQty.compareTo(availableQty1)<0)
				{
					shortage_msg="<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}*/
		
		String shortage_msg="";
		for(int i=0;i<consumeProdList.size();i++) {
			Vector pline=(Vector)consumeProdList.get(i);
			int bom_prod_ID=(Integer)pline.get(0);
			BigDecimal bomQty=(BigDecimal)pline.get(1);
			BigDecimal consumeQty=bomQty; 
			
			MProduct bprod = new MProduct(Env.getCtx(),bom_prod_ID,null);
			MUOM um=new MUOM(Env.getCtx(),bprod.getC_UOM_ID(),null);
			
			WNumberEditor actualQtyBox=(WNumberEditor)actualQtyList.get(i);
			BigDecimal a_qty=(BigDecimal)actualQtyBox.getValue();
			
			BigDecimal avl_qty = getAvlQty(bom_prod_ID);
			String pp=um.getName();;
			
			if(um.getName().equals("Each")) {
				try {
					BigDecimal ac_qty=((BigDecimal)actualQtyBox.getValue()).setScale(0,BigDecimal.ROUND_FLOOR);
					BigDecimal difference = a_qty.subtract(ac_qty);
					if(difference.compareTo(Env.ZERO) != 0 && difference.compareTo(Env.ONE)<0)
					{
						shortage_msg=shortage_msg+ "Actual Qty can not be fraction amount .["+bprod.getValue()+"-"+bprod.getName()+"]";
						
					}
					
				}
				catch(Exception e1){
					shortage_msg=shortage_msg+ "Actual Qty can not be fraction amount .["+bprod.getValue()+"-"+bprod.getName()+"]";
					
				}
				
			}
			
			if(bom_prod_ID != move_prod_ID) {					
				if(a_qty != null && a_qty.compareTo(avl_qty)==1)
				{
					shortage_msg=shortage_msg+  "Actual Qty must be less than or equal to avlQty .["+bprod.getValue()+"-"+bprod.getName()+"]";
					
				}
				if(bprod.getValue().endsWith("L")) {
				if(a_qty != null && a_qty.compareTo(Env.ZERO)< 1)
				{
					shortage_msg=shortage_msg+ "Given Actual qty for ["+bprod.getValue()+"-"+bprod.getName()+"] can not be zero/negative.";
				}
				}
			}
		}
		int lastSl = consumeProdList.size();
		
		if(extraConsumeProdList !=null && extraConsumeProdList.size()>0)
		{	
			for(int i=0;i<extraConsumeProdList.size();i++ )
			{
				Vector v_m=(Vector)extraConsumeProdList.get(i);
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
						}
						else if(k==4)
						{
							productId=Integer.parseInt((String)v_m.get(k));
							MProduct extra_product=new MProduct(Env.getCtx(),productId,null);
							productValue1=extra_product.getValue();
							//MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
			              //  MAcctSchema as = acctschemas[0];
			                if(extra_product.get_ID()>1) {
			                	
			                }
			                //Rifat End 
							
						}
					}
				}
				if(extraQnty.compareTo(Env.ZERO)< 0)
				{
					//FDialog.error(m_WindowNo, form, "Error", "Given qty for "+productValue1+" can not be negative.");
					//isEntered=false;// 29 July 09
					//return;
				}
				
				
				WNumberEditor actualQtyBox=(WNumberEditor)actualQtyList.get(i+lastSl);
				BigDecimal a_qty=(BigDecimal)actualQtyBox.getValue();
				System.out.println(" a_qty "+a_qty);
				
				MProduct bprod = new MProduct(Env.getCtx(),productId,null);
				BigDecimal avl_qty = getAvlQty(productId);
				
				if(a_qty != null &&  a_qty.compareTo(avl_qty)==1)
				{
					shortage_msg=shortage_msg+  "Actual Qty must be less than or equal to avlQty .["+bprod.getValue()+"-"+bprod.getName()+"]";
				}															
			}
		}		
		return shortage_msg;
	}

	/**
	 *  Check if MovementLine is created
	 *  
	 *  @author Muntasim
	 *  @date 02 Sep 09
	 */
	private boolean isMovementLineCreated(int headerId) throws Exception
	{
		boolean isCreated=false;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" M_MovementLine_ID "+
				" FROM M_MovementLine"+
				" WHERE " +
				" M_Movement_ID="+headerId+"" +
				"");
		System.out.println("isMovementLineCreated sql::"+sql.toString());
		log.fine("isLineCreated SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					isCreated=true;
				}				
				else
				{
					System.out.println("No Line has been created for M_Movement_ID:"+headerId);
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
	 * @date 01 Sep 09
	 * Delete alll the records as an error has been occured.
	 * 
	 */
	private boolean deleteAllMovementRecords() throws Exception 
	{
		boolean retVal=false;
		try
		{
			String sql="";
			sql = " DELETE  FROM M_MovementLine "
				+ " WHERE M_Movement_ID in "
				+ "("+M_Movement_ID+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
			sql = " DELETE  FROM M_Movement"
				+ " WHERE M_Movement_ID in "
				+ "("+M_Movement_ID+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
		}
		return retVal;
	}
	
	/**
	 *  Check if InventoryLine is created
	 *  
	 *  @author Muntasim
	 *  @date 02 Sep 09
	 */
	private boolean isInventoryLineCreated(int headerId) throws Exception
	{
		boolean isCreated=false;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" M_Inventory_ID "+
				" FROM M_InventoryLine"+
				" WHERE " +
				" M_Inventory_ID="+headerId+"" +
				"");
		System.out.println("isInventoryLineCreated sql::"+sql.toString());
		log.fine("isLineCreated SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trx.getTrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					isCreated=true;
				}				
				else
				{
					System.out.println("No Line has been created for M_Inventory:"+headerId);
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
	
	/**
	 *  Delete Inventory 
	 *  
	 *  @author Muntasim
	 *  @date 02 Sep 09
	 */

	private boolean deleteAllInventoryRecords(int mInventoryId) throws Exception 
	{
		boolean retVal=false;
		try
		{
			String sql="";
			sql = " DELETE  FROM M_InventoryLine "
				+ " WHERE M_Inventory_ID in "
				+ "("+mInventoryId+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
			sql = " DELETE  FROM M_Inventory"
				+ " WHERE M_Inventory_ID in "
				+ "("+mInventoryId+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
		}
		return retVal;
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
	
	//===================by ayesha for extra product
	
	private void addextraProduct() {
		
		for(int i=0;i<extraConsumeProdList.size();i++ )
		{
			Vector v_m=(Vector)extraConsumeProdList.get(i);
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

					
					}
					else if(k==4)
					{
						productId=Integer.parseInt((String)v_m.get(k));
						MProduct extra_product=new MProduct(Env.getCtx(),productId,null);
						productValue1=extra_product.getValue();
					
					}
				}
			}
			//=====================================
			if(!alreadyshownProduct.contains(productId)) {
				rsl=rsl+1;
				addDisplay(i+1,extraQnty,productId,false,Env.ZERO,0);	
				alreadyshownProduct.add(productId);
			}else {
				
			}
			//=======================================
		}				
	}
}
