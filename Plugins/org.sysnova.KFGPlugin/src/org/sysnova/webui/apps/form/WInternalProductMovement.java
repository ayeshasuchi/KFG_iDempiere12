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
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
//import org.adempiere.webui.component.WStatusBar;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.InternalProductMovement;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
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
//import org.zkforge.yuiext.grid.Column;
//import org.zkforge.yuiext.grid.Columns;
//import org.zkforge.yuiext.grid.Grid;
//import org.zkforge.yuiext.grid.Row;
//import org.zkforge.yuiext.grid.Rows;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
/// unused packages
import org.compiere.apps.ADialog;
import org.compiere.apps.ALayoutConstraint;
import org.compiere.apps.ProcessCtl;
import org.compiere.grid.ed.VAddProductDialog;
import org.compiere.grid.ed.VLocator;
import org.compiere.grid.ed.VNumber;
import org.compiere.grid.ed.VPAttribute1; 
import org.compiere.swing.CLabel;
import org.adempiere.webui.panel.ADTabpanel;
import javax.swing.JCheckBox;
import javax.swing.table.AbstractTableModel;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.GridFactory;
import org.sysnova.webui.editor.WAddProductEditor;
import org.adempiere.webui.editor.WLocatorEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTable;
import org.compiere.model.GridWindow;
import org.compiere.model.GridWindowVO;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLocatorLookup;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.process.ProcessInfo;
import org.compiere.util.NamePair;
import org.zkoss.zk.ui.DesktopUnavailableException;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Separator;
 */

/*
 * 
 * This WInternalProductMovement is for inter organization product Movement
 * @version v 1.0   2009/08/04 10:27 AM  Muntasim@Sysnova
 * @version v 1.1   2009/09/02 09:03.28 PM
 * @version v 1.2   2009/09/06 12:22 AM
 * @version v 1.3   2009/11/16 11:30 AM
 * @version v 1.3.1 2009/11/19 03:21 PM
 * @version v 1.3.2 2010/12/23 01:30 PM  Masud@Sysnova
 * @version v 1.3.3 2011/02/06 12:30 PM  Muntasim
 */
public class WInternalProductMovement extends InternalProductMovement implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInternalProductMovement.class);
	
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
	private WTableDirEditor orgField;
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer            */
	private GridTab m_mTab = null;
	/** Other parameters   */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName="InternalProductMovement";
	String trxName="KInPrdMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int productCategory_ID=0;

	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList	m_locatorList = new ArrayList();
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();

	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	
	KeyNamePair[] locatorKeyNamePair ;
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 1.3.1 2009/11/19"; //19 Nov 09 03:21 PM
	String versionNo="v 1.3.3 2011/02/06"; // 06 Feb 11 12:30 PM 
	int M_Movement_ID=0; // 01 Sep 09
	private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Listbox productCategoryField = new Listbox();//08 Nov 09
	
	Grid summaryLayout = new Grid(); 
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow=null; 
	private HashMap summaryMap=new HashMap(); 
	
	private Label descLabel = new Label();
	private Textbox desc;
	/////////////////////////////////////////////////////////////
	static String errorMsg = null;
	
	public WInternalProductMovement()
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
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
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
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection"); //01 Aug 09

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
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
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
		
		//Date
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		row1 = rows.newRow();

		//product category
		Label productCategoryLabel=new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg/Raw Materials"));
		list.add(new KeyNamePair(2, "Other"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		productCategoryPair=retValue;

		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel,1);
		row1.appendCellChild(productCategoryField,2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		
		//row1 = rows.newRow();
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
		
		//08 Nov 09
		//add move to locator
		Label locatorLabel1=new Label("LocatorTo:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorLabel1,1);
		row1.appendCellChild(locatorField1,2);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();		
		row1 = rows.newRow();
		//Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		//desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		desc.setStyle("width:100%;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc,7);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
		
		//
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(productCategoryField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(locatorField1, "100%");
		
		//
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
		Caption caption = new Caption("Location Selection");//01 Aug 09
		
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
				if(i==1)
					wareHouseId=wareHouseKeyNamePair[i].getKey();
			}

		}
		//
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		//Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		row1 = rows.newRow();

		//product category
		Label productCategoryLabel=new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg/Raw Materials"));
		list.add(new KeyNamePair(2, "Other"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		productCategoryPair=retValue;

		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel,1);
		row1.appendCellChild(productCategoryField,2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		
		
		//row1 = rows.newRow();
		
		locatorKeyNamePair = getLocators(""+wareHouseId);//17 June 09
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
		//08 Nov 09
		//add move to locator
		Label locatorLabel1=new Label("LocatorTo:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorLabel1,1);
		row1.appendCellChild(locatorField1,2);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();		
		row1 = rows.newRow();
		//Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		//desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		desc.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc,7);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
		
		//
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(productCategoryField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(locatorField1, "100%");
		
		//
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
				
				if(i==1){
					wareHouseId=wareHouseKeyNamePair[i].getKey();
					ad_warehouse_id=wareHouseId;//17 June 09	
				}
				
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
		
		//Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		row1 = rows.newRow();

		//product category
		Label productCategoryLabel=new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg/Raw Materials"));
		list.add(new KeyNamePair(2, "Other"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		productCategoryPair=retValue;
		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel,1);
		row1.appendCellChild(productCategoryField,2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		
		//row1 = rows.newRow();
		locatorKeyNamePair = getLocators(""+wareHouseId); //17 June 09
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
		//08 Nov 09
		//add move to locator
		Label locatorLabel1=new Label("LocatorTo:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		KeyNamePair[] keyNamePair1 = locatorKeyNamePair;
		locatorField1.removeAllItems();
		for (int i = 0; i < keyNamePair1.length; i++)
		{
			locatorField1.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
		}
		locatorField1.renderAll();

		row1.appendCellChild(locatorLabel1,1);
		row1.appendCellChild(locatorField1,2);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();		
		row1 = rows.newRow();
		//Description
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		//desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		desc.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc,7);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
		
		//
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		ZKUpdateUtil.setWidth(productCategoryField, "100%");
		ZKUpdateUtil.setWidth(locatorField, "100%");
		ZKUpdateUtil.setWidth(locatorField1, "100%");
		
		//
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
		//06 Feb 11
		String ext="";
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_User_Name");
		if(AD_Role_Name !=null && AD_Role_Name.equals("AdminKFG"))
		{
			
		}
		else
		{
			ext=" AND Value not like '%InternalUse%'";
		}
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId 
					+ext
					+" AND isintransit='N' " //Ayesha @29oct2020 for mergeOrg
					+" ORDER BY Value";	//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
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
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}

		if(productCategory_ID==1) 
		{
			productList=this.getProductListWithAttribute(AD_Org_ID,M_Locator_ID);
		}
		else if(productCategory_ID==2)
		{
			productList=this.getProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);
		}
		
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("Select");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");

			t=new Label("Product");
			productColRow.appendCellChild(t,5);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("UOM");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");

			//Ayesha for attributesetinstance
			//if(productCategory_ID==1)
			//{
				t=new Label("Batch");
				productColRow.appendCellChild(t,3);
				t.setStyle("font-weight: bold;color:#666699");

			//}
			t=new Label("AvlQty");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");


			t=new Label("MoveQty");
			productColRow.appendCellChild(t,2);
			//productColRow.appendChild(t);
			t.setStyle("font-weight: bold;color:#666699");

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:280px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
				if(productCategory_ID==1)
				{
					//11 Oct 09
					 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					// if(m_AvlQty.signum()>-1)
					// {	 
						 total_AvlQty=total_AvlQty.add(m_AvlQty);
					// }
				}
			}
			if(productCategory_ID==1)
			{	
				summaryRow =summaryRows.newRow();
				Label a=new Label("GrandTotal: "+total_AvlQty);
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
				      int M_product_ID=Integer.parseInt((String)entry.getKey());
				      MProduct mp=new MProduct (Env.getCtx(),M_product_ID,null);
				      String prodVal=(String)v1.get(0);
				      BigDecimal qty1=(BigDecimal)v1.get(1);
				      summaryRow=summaryRows.newRow();
				      t=new Label(prodVal+"=  "+qty1+"");
				      t.setTooltiptext(mp.getName());
				      t.setStyle("color:blue;font-size:10pt");
				      summaryRow.appendChild(t);
				    }
				}
				productListPanel.appendChild(summaryLayout);
			}
		}
	}	//	addBOMLines

	public ArrayList getProductListWithAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		"SELECT"+ 
		//-- Product
		" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
		//--  Locator
		" s.M_Locator_ID, "+// 4
		//-- Storage
		//" s.QtyOnHand-s.QtyReserved AS QtyAvailable,"+ //5
		" (coalesce(s.qtyonhand,0)) AS QtyAvailable,"+ //5  19 Nov 09 changed by Shusmita to take two digit after decimal point and omit reserved qty on 2016-04-21
		//-- Instance
		" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" Left JOIN C_UOM u ON (u.C_UOM_ID=p.C_UOM_ID) "+
		" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get data by organization and location
		" WHERE " +
		"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+
		/* Rifat blocked 09 jan 2021
		 * 
		//get filter by product category Bird
		 " and p.value not like 'Amortization Provision' and p.M_Product_ID in"+ 
		"("+
		" select m_product_id from m_product p,m_product_category pc"+ 
		" where "+
		" p.m_product_category_id =pc.m_product_category_id and"+ 
		" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+""
		+ " and (  name like 'Bird' or name like 'ParentBird' or name like 'Egg' or name like 'Feed' or name like 'Raw Materials' or name like 'Others' or name like '%Meat%' ) )"+
		" )" +
		*/
		 " AND coalesce(p.m_attributeset_ID,0)>1 "
		 + " AND  (s.QtyOnHand)!=0 " +
		 " order by p.Value, s.M_AttributeSetInstance_ID desc" +
		"");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int count=0; // 23 Feb 10
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					data.add(line);
					//23 Feb 10
					count++;
					//System.out.println("count:"+count);
					//if(count==300)
					//	break;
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
	 *  11 Nov 09 
	 */
	public ArrayList getProductListWithOutAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		//Ayesha for attributesetinstance
	/*	"SELECT"+ 
		//-- Product
		" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
		//--  Locator
		" s.M_Locator_ID, "+// 4
		//-- Storage
		//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable"+ //5
		" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + //5  19 Nov 09 changed by Shusmita to take two digit after decimal point and omit reserved qty on 2016-04-21
		//-- Instance
		//" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" Left JOIN C_UOM u ON (u.C_UOM_ID=p.C_UOM_ID) "+

		//" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get data by organization and location
		" WHERE " +
		"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		 " and p.value not like 'Amortization Provision' and p.M_Product_ID not in"+ 
			"("+
			" select m_product_id from m_product p,m_product_category pc"+ 
			" where "+
			" p.m_product_category_id =pc.m_product_category_id and"+ 
			//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like '%Bird%')"+
			" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg' or name like 'Feed' or name like 'Raw Materials' or name like 'Others' ) )"+
			" )" +
		 //" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
		 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
		 " HAVING sum(coalesce(s.qtyonhand,0)) !=0" +
		 " order by p.Value" +
		 */
				
		"SELECT"+ 
		//-- Product
		" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
		//--  Locator
		" s.M_Locator_ID, "+// 4
		//-- Storage
		//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable"+ //5
		" sum(coalesce(s.qtyonhand,0)) AS QtyAvailable" + //5  19 Nov 09 changed by Shusmita to take two digit after decimal point and omit reserved qty on 2016-04-21
		//-- Instance
		" , s.M_AttributeSetInstance_ID ,asi.description"+
		//+ ", asi.M_AttributeSet_ID,asi.description"+ //6,7,8
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" Left JOIN C_UOM u ON (u.C_UOM_ID=p.C_UOM_ID) "+

		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get data by organization and location
		" WHERE " +
		"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		/** 
		 * Rifat blocked 09 jan 2021 
		" and p.value not like 'Amortization Provision' and p.M_Product_ID not in"+ 
			"("+
			" select m_product_id from m_product p,m_product_category pc"+ 
			" where "+
			" p.m_product_category_id =pc.m_product_category_id and"+ 
			//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like '%Bird%')"+
			" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') )"+
			" )" + */
		 //" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
		 " AND coalesce(p.m_attributeset_ID,0)<1"+
		 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,s.M_AttributeSetInstance_ID,asi.description " +
		// " HAVING sum(coalesce(s.qtyonhand,0)) !=0" +
		 " HAVING sum(coalesce(s.qtyonhand,0))  > 0" +
		 " order by p.Value" +
		//end
		 "");

		System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(5));      //  2-Qty available    		//================line2[available qty]
					line.add(rs.getString(6));      //  3-M_AttributeSetInstance_ID   
					line.add(rs.getString(7));      //  4-descriptionAttr   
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

	
	/**
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		int productId=0;
		String attributesetInstanceFrom="";
		String availableQty="";
		String attributesetInstanceFromId="";
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		MProduct product = new MProduct(Env.getCtx(),productId,null);		
		if(productCategory_ID==1)
		{
			attributesetInstanceFrom=(String)productLine.get(2);
			availableQty=(String)productLine.get(3);
			attributesetInstanceFromId=(String)productLine.get(4);
			
			MAttributeSet mAttributeSet=product.getAttributeSet();
			if(mAttributeSet !=null)
			{	 
				mAttributeInstance=new MAttributeInstance(ctx,0,null);
				mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
			}
		}
		else
		{
			//Ayesha for attributesetinstance
			attributesetInstanceFrom=(String)productLine.get(4);
			availableQty=(String)productLine.get(2);
			attributesetInstanceFromId=(String)productLine.get(3);
			
		}
		 if (product == null)
			return;
		
		addDisplay (product,attributesetInstanceFrom,attributesetInstanceFromId,availableQty,mAttributeInstance);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay (MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty,MAttributeInstance mAttributeInstance)
	{
		productRow =productRows.newRow();
		//select 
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

		Label label = new Label(product.getValue()+"-"+product.getName());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,5);
		
		Label label1 = new Label(product.getUOMSymbol());
		productRow.appendCellChild(label1,2);

		//Ayesha for attributesetinstance
		//if(productCategory_ID==1)
		///{
			// add attrib from
			Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
			//labelAttributesetInstanceFrom.setWidth("20px");
			
			productRow.appendCellChild(labelAttributesetInstanceFrom,3);
			labelAttributesetInstanceFrom.setTooltiptext(""+attributesetInstanceFromId); // 20 Apr 10
			m_attributesetInsFromList.add(attributesetInstanceFromId);
	//	}
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		//add mov qty 
		Textbox movQty = new Textbox();
		movQty.setValue("0");
		movQty.setWidth("70px");
		movQty.setEnabled(selected);
		productRow.appendCellChild(movQty,2);
		m_MovQtyList.add(movQty);
		
		//Muntasim 27 May 09
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
			movQty.setEnabled(false);
		}
		//else
		//{
			if(productCategory_ID==1)
			{
				//14 Oct 09
				Vector v=new Vector();
				BigDecimal sumQty=Env.ZERO;
				BigDecimal qty2=new BigDecimal(availableQty);
				if(summaryMap.containsKey(""+M_Product_ID))
				{
					v=(Vector)summaryMap.get(""+M_Product_ID);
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
					summaryMap.put(""+M_Product_ID, v);
				}
			//}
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
		
		
		ListItem listitemProductCategory = productCategoryField.getSelectedItem();
		Object productCategoryFieldvalue =null;
		KeyNamePair productCategoryFieldKeyNamePair = null;
		if (listitemProductCategory != null)
		{
			productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
			productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
			productCategory_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
		}
		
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
					//Muntasim 23 May 09
					locatorKeyNamePair = getLocators(""+ad_warehouse_id);
					KeyNamePair[] keyNamePair = locatorKeyNamePair;
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					
					//08 Nov 09
					locatorField1.removeAllItems();
					KeyNamePair[] keyNamePair1 = locatorKeyNamePair;
					locatorField1.removeAllItems();
					for (int i = 0; i < keyNamePair1.length; i++)
					{
						locatorField1.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
					}
					locatorField1.renderAll();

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
				//Muntasim 23 May 09
				String isPeriodOpen=isPeriodOpen();
				if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
				{
					isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
					isEntered=false;// 29 July 09
					return ;
				}

				BigDecimal TotalQty=Env.ZERO;
				BigDecimal TotalMovementQty=Env.ZERO;
				String productName="";
				MProduct product1=null; 
				String givenMovementList_msg="<b><font size=1>Confirm Movement Qty.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr>" +
							    "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>";
							   //Ayesha for attributesetinstance 
							    //if(productCategory_ID==1)
							    //{
							    	givenMovementList_msg=givenMovementList_msg+"<td BGCOLOR='#87AFC7'><font size=1>Batch</font></td>" ;
							   // }
								givenMovementList_msg=givenMovementList_msg+"<td BGCOLOR='#4E9258'><font size=1>MoveToLoc</font></td>" +
								"<td BGCOLOR='#33ccff'><font size=1>AvlQty</font></td>" +
								"<td BGCOLOR='#33FFCC'><font size=1>MoveQty</font></td>" +
							"</tr>";
				//validations
				boolean isAtLeastOneSelected=false;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						isAtLeastOneSelected=true;
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName();

						BigDecimal movementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
						TotalMovementQty=TotalMovementQty.add(movementQty);
						
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						TotalQty=Env.ZERO;
						TotalQty=TotalQty.add(movementQty);
						String mAttributeSetInstanceFromDesc="";
						//Ayesha for attributesetinstance
						//if(productCategory_ID==1)
						//{
							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
	
							MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
							
							//Ayesha for attributesetinstance
							if(mAttributeSetInstanceFrom!=null) {
								mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();
								//System.out.println( mAttributeSetInstanceFromDesc);								
							}
							//mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();
							//end
					//	}
						//System.out.print("TotalQty::"+TotalQty+"TotalQty.compareTo(m_AvlQty)::"+TotalQty.compareTo(m_AvlQty));
						
						//if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
						if(movementQty.compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
							isEntered=false;// 29 July 09
							return;
						}
						if(movementQty.compareTo(Env.ZERO)<=0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Movement qty can not be less than/equal Zero .["+product1.getName()+"-"+product1.getValue()+""+"]");
							isEntered=false;// 29 July 09
							return;
						}
						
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

						if(locatorFieldvalue!=null)
						{
							M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
						}
						if(M_Locator_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select location From");
							isEntered=false;// 29 July 09
							return;
						}
						//  Locator To
						Object locatorFieldvalue1 =null;
						ListItem listitem1 = locatorField1.getSelectedItem();
						KeyNamePair locatorFieldKeyNamePair1 = null;
						int M_LocatorTo_ID =0;
						if (listitem1 != null)
						{
							locatorFieldKeyNamePair1 = (KeyNamePair)listitem1.getValue();
							locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
						}
						if(locatorFieldvalue1!=null)
						{
							M_LocatorTo_ID = Integer.valueOf( locatorFieldvalue1+"").intValue();
						}
						if(M_LocatorTo_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select location To");
							isEntered=false;// 29 July 09
							return;
						}
						
						if(M_Locator_ID==M_LocatorTo_ID)
						{
							FDialog.error(m_WindowNo, form, "Error", "location From  & location To Can not be same");
							isEntered=false;
							return;
						}
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" ;
						//Ayesha for attributesetinstance									
										//if(productCategory_ID==1)
									//{	
										givenMovementList_msg=givenMovementList_msg+"" +"<td><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>" ;
									//}
									givenMovementList_msg=givenMovementList_msg+"<td><font size=-2>"+locatorFieldKeyNamePair1.getName()+"</font></td>" +
									"<td><font size=-2>"+m_AvlQty+"</font></td>" +
									"<td><font size=-2>"+movementQty+"</font></td>" +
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

				givenMovementList_msg=givenMovementList_msg+"</table>";
				givenMovementList_msg=givenMovementList_msg+"<table>";
				
				try {
					FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										
										// 12 July 09
										if(!isSave)
										{	
											cmd_save();
											
											if(isSave)
											{	
												if(info !=null && !info.equals(""))
												{
													//01 Sep 09						
													FDialog.info(m_WindowNo, form, info);	
												}
											}
											else{
												if(info !=null && !info.equals(""))
												{
													FDialog.error(m_WindowNo, form, "Rollbacked:",errorMsg+info);info="";												
												}
											}
											
											///
											try
											{
												SessionManager.getAppDesktop().closeActiveWindow();
											}
											catch (Exception e3) 
											{
												errorMsg=e3.getMessage();
												System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
											}
										}
										else
										{
											info="Record Already Saved.";
											FDialog.info(m_WindowNo, form, info);
										}
										isEntered=false;// 29 July 09
									
									} 
									catch (Exception e) {
									// TODO: handle exception
									}
								}
								else {

									isEntered=false;// 29 July 09
									return;								
								}
								
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}
				
				
				
			} catch (Exception e1) 
			{
				//e1.printStackTrace();
			}
			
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

				Textbox movQty = (Textbox)m_MovQtyList.get(i);
				movQty.setEnabled(selected);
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
	
	//private boolean isSave=false;
	private void cmd_save() throws Exception
	{
		save_Move();
		//return isSave;
	}	//	cmd_save
	
	
	private void save_Move() throws Exception
	{
		//20 Aug 09
		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		if(productCategory_ID==1)
		{
			shortage_msg1=isAvailableCurrentProducts(); // 11 Nov 09
		}
		else if(productCategory_ID==2)
		{
			shortage_msg1=isAvailableCurrentProducts1(); // 15 Nov 09
		}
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
			
			
			//  Locator To
			Object locatorFieldvalue1 =null;
			ListItem listitem1 = locatorField1.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair1 = null;
			int M_LocatorTo_ID =0;
			if (listitem1 != null)
			{
				locatorFieldKeyNamePair1 = (KeyNamePair)listitem1.getValue();
				locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
			}
			if(locatorFieldvalue1!=null)
			{
				M_LocatorTo_ID = Integer.valueOf( locatorFieldvalue1+"").intValue();
			}
			if(M_LocatorTo_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select location To");
				isEntered=false;// 29 July 09
				return;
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
	
	
			MMovement mMovement =null;
			boolean isMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			M_Movement_ID=0; // 01Sep 09
			//validations
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					 productName=product1.getName();
	
					 BigDecimal movementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
					 TotalMovementQty=TotalMovementQty.add(movementQty);
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=Env.ZERO;
					//System.out.print("TotalQty::"+TotalQty+"TotalQty.compareTo(m_AvlQty)::"+TotalQty.compareTo(m_AvlQty));
					//if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
					if(TotalQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "(movement qty +candling qty + cracked qty +damaged qty ) must be less than avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
						return;
					}
				}
			}		
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			
			//Description
			String description="";
			description=new String(desc.getValue());
			boolean iscommit=true;
			//start saving
		try{
			
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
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
			 //set_TrxName(trx.getTrxName());	
			//	for all product lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					BigDecimal MovementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					int M_AttributeSetInstance_ID=0;
					
					//Ayesha for attributesetinstance
					//if(productCategory_ID==1)
					//{
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
					//}
					int M_AttributeSetInstanceTo_ID=0;
					M_AttributeSetInstanceTo_ID=M_AttributeSetInstance_ID;
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					int C_DocType_ID=0;
					if(TotalMovementQty.compareTo(Env.ZERO)==1 && !isMovementCreated && iscommit)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						description="Movement-"+now+"|"+description;
						mMovement.setDescription(description);
						C_DocType_ID=1000022;//Material Movement
						mMovement.setMovementDate(DateTrx);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							iscommit=false;
							info=info+"<br><font color=red>Error: Movement not saved</font>";
						}
						else
						{
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
							info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
							isMovementCreated=true;
						}
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					
					MMovementLine mMovementLine=null;
					if(MovementQty.compareTo(Env.ZERO)==1 && iscommit)
					{	
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						//Ayesha for attributesetinstance
					//	if(productCategory_ID==1)
					//	{	
							mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
							mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
					//	}
					/*	if(productCategory_ID==2)
						{	
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
							mMovementLine.setM_AttributeSetInstance_ID(0);
						}
						*/
						//end
						mMovementLine.setMovementQty(MovementQty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						mMovementLine.setTargetQty(Env.ZERO);
						mMovementLine.setConfirmedQty(Env.ZERO);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							iscommit=false;
							info=info+"<br><font color=red>Error: MovementLine not saved</font>";
						}
					}
					int mMovementLine_LineNo=0;
					if(mMovementLine !=null)
					{
						mMovementLine_LineNo=mMovementLine.getLine();
					}
				}	//	line selected
			}	//	for all bom lines
	
			//start processes
			if(mMovement !=null && iscommit)
			{	
				//01 Sep 09
				if(isMovementCreated)
				{	
					String status = mMovement.completeIt();
					mMovement.setDocStatus(status);
					boolean isSavemMovement=mMovement.save();
					if(!isSavemMovement)
					{
						iscommit=false;
						info=info+"<br><font color=red>Error: Movement not saved</font>";
					}

					isSave=true;
				}
				else
				{
					iscommit=false;
					info=info+"<br><font color=red>Error: Movement not saved</font>";
					isSave=false;
				}
			}
			// before commit.....checking.......
			if(iscommit && (mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCSTATUS_Completed)))
			  {
				trx.commit();
				isSave = true;
			  }
			else
			{
				isSave=false;				
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
 
			}
			
		   }
		   else { // Transaction is not active
			   isSave = false;
			   info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			}	
		  }
		catch (Exception e)
		{
			    //errorMsg=e.getMessage();
			    //System.out.println("Internal Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
				isSave=false;
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					errorMsg=e1.getMessage();
					info=info+"<br><font color=red>Error: "+e1.getMessage()+"</font>";
				}
				System.out.println("Transaction has rollbacked");
				//No Production order created
				info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		   }
		   finally{
			   if(trx != null) 
				   trx.close();
			   trx=null;
		   }
			
		}
	}	

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);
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
			
			//productCategory_ID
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

	public ArrayList getProductList1(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				//" s.QtyOnHand-s.QtyReserved AS QtyAvailable,"+ //5
				" (coalesce(s.qtyonhand ,0)) AS QtyAvailable,"+ //5  19 Nov 09
				//-- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				// " AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
				 " order by p.Value" +
				"");
		System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					data.add(line);
					
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(6);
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
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable"+ //5
				" sum(coalesce(s.qtyonhand ,0)) AS QtyAvailable" + //2  19 Nov 09
				//-- Instance
				" ,s.M_AttributeSetInstance_ID,asi.description" + //Ayesha for attributesetinstance
				//+ ", asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				// " AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
				 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,s.M_AttributeSetInstance_ID,asi.description " +  //Ayesha for attributesetinstance
				 " HAVING sum(coalesce(s.qtyonhand,0))  > 0" +  //Ayesha for attributesetinstance
				 " order by p.Value" +
				"");
		System.out.println("getProductList2 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					data.add(line);
					int productId=rs.getInt(1);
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
	private String isAvailableCurrentProducts() throws Exception
	{
		HashMap hm=new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				String productName=product1.getValue();
				String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
				int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
				BigDecimal birdQty = Env.ZERO;
				String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				BigDecimal m_AvlQty=m_AvlQty=new BigDecimal(m_AvlQty_str);
				birdQty=m_AvlQty;
				String key=M_Product_ID1+"-"+m_attributesetInsFromId;
				hm.put(key, birdQty);
			}
		}
		
		String shortage_msg="";
		int productId=0;
		String attributesetInstanceFrom="";
		String availableQty_str="";
		String attributesetInstanceFromId="";
		BigDecimal availableQty=Env.ZERO;
		ArrayList productList=this.getProductList1(AD_Org_ID,M_Locator_ID);
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			String key1="";
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				productId=pp.getKey();
				attributesetInstanceFromId=(String)productLine.get(4);
				availableQty_str=(String)productLine.get(3);
				availableQty=new BigDecimal(availableQty_str);
				key1=productId+"-"+attributesetInstanceFromId;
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
		}
		return shortage_msg;
	}
	

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts1() throws Exception
	{
		HashMap hm=new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				String productName=product1.getValue();
				BigDecimal othersQty = Env.ZERO;
				String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
				int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
				String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				BigDecimal m_AvlQty=m_AvlQty=new BigDecimal(m_AvlQty_str);
				othersQty=m_AvlQty;
			//	String key=""+M_Product_ID1;
				String key=M_Product_ID1+"-"+m_attributesetInsFromId;
				hm.put(key, othersQty);
								
			}
		}
		
		String shortage_msg="";
		int productId=0;
		String availableQty_str="";
		BigDecimal availableQty=Env.ZERO;
		String attributesetInstanceFromId="";
		ArrayList productList=this.getProductList2(AD_Org_ID,M_Locator_ID);
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			String key1="";
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				productId=pp.getKey();
				attributesetInstanceFromId=(String)productLine.get(3);
				availableQty_str=(String)productLine.get(2);
				availableQty=new BigDecimal(availableQty_str);
				//key1=""+productId;
				key1=productId+"-"+attributesetInstanceFromId;
				
				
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
		}
		return shortage_msg;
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
				" M_MovementLine_ID "+
				" FROM M_MovementLine"+
				" WHERE " +
				" M_Movement_ID="+headerId+"" +
				"");
		//System.out.println("isLineCreated sql::"+sql.toString());
		//log.fine("isLineCreated SQL=" + sql.toString());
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
	 * @date 01 Sep 09
	 * Delete alll the records as an error has been occured.
	 * 
	 */
	private boolean deleteAllRecords() throws Exception 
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
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
}
