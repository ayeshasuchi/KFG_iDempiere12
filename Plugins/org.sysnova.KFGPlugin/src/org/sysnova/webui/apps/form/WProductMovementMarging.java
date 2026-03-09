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

import javax.swing.JCheckBox;
import javax.swing.table.AbstractTableModel;

import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;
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
//import org.adempiere.webui.component.WStatusBar;
import org.adempiere.webui.editor.WAddProductEditor;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WLocatorEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.ProductMovementMarging;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
//import org.compiere.apps.ProcessCtl;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridTable;
import org.compiere.model.GridWindow;
import org.compiere.model.GridWindowVO;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLocatorLookup;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.NamePair;
import org.compiere.util.Trx;
//import org.zkforge.yuiext.grid.Column;
//import org.zkforge.yuiext.grid.Columns;
//import org.zkforge.yuiext.grid.Grid;
//import org.zkforge.yuiext.grid.Row;
//import org.zkforge.yuiext.grid.Rows;
import org.zkoss.zk.ui.DesktopUnavailableException;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.zkoss.zul.Separator;

/*
 * 
import org.compiere.apps.ADialog;
import org.compiere.apps.ALayoutConstraint;
import org.compiere.apps.ProcessCtl;
import org.compiere.grid.ed.VAddProductDialog;
import org.compiere.grid.ed.VLocator;
import org.compiere.grid.ed.VNumber;
import org.compiere.grid.ed.VPAttribute1;
import org.compiere.swing.CLabel;
import org.adempiere.webui.panel.ADTabpanel;
 * */
/*
 * 
 * This WProductMovementMarging is for inter organization product Movement
 * @version v 1.0   2009/08/04 10:27 AM  Muntasim
 * @version v 1.1   2009/09/02 02 Sep 09 03.29 PM
 * @version v 1.2   2009/09/06 06 Sep 09 12.24 PM
 * @version v 1.2.1 2009/11/19 19 Nov 09 03.22 PM
 */
public class WProductMovementMarging extends ProductMovementMarging implements IFormController,EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WProductMovementMarging.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private static final int WINDOW_WIDTH = 600;	//	width of the window
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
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
	//String trxName="ProductMovement";
	String trxName=Trx.createTrxName("KFlkMrg"); // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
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
	String versionNo="v 1.2.1 2009/11/19"; //19 Nov 09 03.22 PM
	int M_Movement_ID=0; // 01 Sep 09
	/////////////////////////////////////////////////////////////
	
	public WProductMovementMarging()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			//createSelectionPanel(true, true, true);//17 June 09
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
		//dateField.addValueChangeListener(this); //17 June 09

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
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	//private void createSelectionPanel (boolean order, boolean invoice, boolean project)//17 June 09
	private void createSelectionPanel ()
	{
		//orgLabel.setValue(Msg.translate(Env.getCtx(), "AD_Org_ID"));
		orgLabel.setValue("Org:"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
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

		
		row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("300px");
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
		locatorField.setName("selectionLicator");
		locatorField.setWidth("300px");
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
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);

		row1 = rows.newRow();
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
		
		//row1 = rows.newRow();
		//KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);//17 June 09
		locatorKeyNamePair = getLocators(""+wareHouseId);//17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setWidth("300px");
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
		
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout =new Grid();
		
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
		
		row1 = rows.newRow();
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
		
		//KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);//17 June 09
		locatorKeyNamePair = getLocators(""+wareHouseId); //17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setWidth("300px");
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
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	
	/*
	private KeyNamePair[] getProducts()
	{
		String sql = "SELECT M_Product_ID, Name "
			+ "FROM M_Product "
			+ "WHERE IsBOM='Y' AND IsVerified='Y' AND IsActive='Y' "
			+ "ORDER BY Name";
	
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Product", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getProducts
	*/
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
			
		System.out.println("sql"+sql);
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
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine=0;
		//System.out.println("---AD_Org_ID::"+AD_Org_ID+"---M_Locator_ID::"+M_Locator_ID+"---");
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
		
		productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("Product");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("AttribFrom");
			productColRow.appendCellChild(t,4);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("AvlQty");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("MoveToLoc");
			productColRow.appendCellChild(t,5);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("AttribTo");
			productColRow.appendCellChild(t,4);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("MoveQty");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			//productColRow.appendChild(t);
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
			}
	
			log.fine("#" + productList.size());
		}
	}	//	addBOMLines

	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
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
		" (coalesce( s.qtyonhand ,0)) AS QtyAvailable,"+ //5  19 Nov 09
		//-- Instance
		" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get data by organization and location
		" WHERE " +
		" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		 " AND  (s.QtyOnHand)!=0 " +
		 " order by p.Value" +
		"");

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
		for(int k=0;k<productLine.size();k++)
		{
			KeyNamePair pp=(KeyNamePair)productLine.get(1);
			//System.out.println(pp);
			productId=pp.getKey();
			
			attributesetInstanceFrom=(String)productLine.get(2);
			availableQty=(String)productLine.get(3);
		}
		
		 attributesetInstanceFromId=(String)productLine.get(4);
		 MProduct product = new MProduct(Env.getCtx(),productId,null);

		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 //VPAttribute1 productAttribute=null;
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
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

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,1);

		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		//labelAttributesetInstanceFrom.setWidth("20px");
		
		productRow.appendCellChild(labelAttributesetInstanceFrom,4);
		m_attributesetInsFromList.add(attributesetInstanceFromId);
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		Listbox locatorField1 = new Listbox();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		//Muntasim 23 May 09
		//KeyNamePair[] keyNamePair = getLocators(""+ad_warehouse_id);
		KeyNamePair[] keyNamePair =locatorKeyNamePair;
		locatorField1.removeAllItems();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			locatorField1.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		locatorField1.setWidth("250px");
		productRow.appendCellChild(locatorField1,5);
    	m_locatorList.add(locatorField1);

		// add attrib to
		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 WPAttributeEditor1 productAttribute=null;
		 int M_AttributeSet_ID=0;

		 //Get product for the attribute set
		 MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		 MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		 int M_ProductBOM_ID=0;
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute())
		 {
			 M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID();
			 if(M_AttributeSet_ID !=0)
			 {	 
				 if(mAttributeInstance !=null)
				 {
					 M_AttributeSetInstance_ID=mAttributeInstance.getM_AttributeSetInstance_ID();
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
					 int x=0;  //28 aug  opennnn 
					 productAttribute.setValue(x);
					 
				 }
			 }
		 }
		 else
		 {
			 MPAttributeLookup lookup=null;
			 lookup=new MPAttributeLookup(ctx,m_WindowNo);
			 int x=0;
			 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, 0, 0, 0, false);
			 GridField gf=new GridField(vo);;
			 productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0);
			 
			 productAttribute.setValue(x); 

		 }
		 m_attributesetInsList.add(productAttribute);
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute() && M_AttributeSet_ID !=0)
		 {	 
			 productRow.appendCellChild(productAttribute.getComponent(),4);
		 }
		 else
		 {
			 productRow.appendCellChild(new Label(""),4);
		 }

		//add mov qty 
		Textbox movQty = new Textbox();
		movQty.setValue("0");
		//movQty.setValue(availableQty);
		//movQty.setWidth("40px");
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
				MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
				givenMovementList_msg=givenMovementList_msg+"<br>\n Organization: " +org.getName()+"\n";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr>" +
							    "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>" +
								"<td BGCOLOR='#87AFC7'><font size=1>AttribFrom</font></td>" +
								"<td BGCOLOR='#FFFF00'><font size=1>AttribTo</font></td>" +
								"<td BGCOLOR='#4E9258'><font size=1>MoveToLoc</font></td>" +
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
						
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

						MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
						String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						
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

						Object locatorField1 = (Object)((Listbox)m_locatorList.get(i));
						ListItem locator1Listitem = ((Listbox) locatorField1).getSelectedItem();
						KeyNamePair locator1FieldKeyNamePair = null;
						Object m_locatorValue=null;
						if (locator1Listitem != null)
						{
							locator1FieldKeyNamePair = (KeyNamePair)locator1Listitem .getValue();
							m_locatorValue= locator1FieldKeyNamePair.getKey();
						}
						int M_LocatorTo_ID =0;
						if(m_locatorValue !=null)
						{	
							M_LocatorTo_ID = Integer.valueOf( m_locatorValue+"").intValue();
						}
						
						if(M_LocatorTo_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select location for ["+product1.getValue()+"-"+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}

						String mAttributeSetInstanceToDesc="";
					 //if attributeset instance is manditory
						int M_AttributeSetInstance_ID1 =0; // 07 Sep 09
						if(product1 !=null)
						{	
							 MAttributeSet mAttributeSet=product1.getAttributeSet();
							 if(mAttributeSet !=null && mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute())
							 {	 
								 Object m_attributesetInsValue1=null;
									m_attributesetInsValue1 = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
									
									//System.out.println("save_Move---------------1------------");
									if(m_attributesetInsValue1 !=null)
									{	
										M_AttributeSetInstance_ID1 = Integer.valueOf( m_attributesetInsValue1+"").intValue();
									}
									//System.out.println("save_Move---------------2------------");
									if(M_AttributeSetInstance_ID1 ==0)
									{
										FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance ["+product1.getValue()+"-"+mAttributeSetInstanceFromDesc+"]");
										isEntered=false;// 29 July 09
										return;
									}
									MAttributeSetInstance mAttributeSetInstanceTo=new MAttributeSetInstance(ctx,M_AttributeSetInstance_ID1,null);
									mAttributeSetInstanceToDesc=mAttributeSetInstanceTo.getDescription();
							 }
						}
						
						//07 Sep 09
						if(M_AttributeSetInstance_ID1==m_attributesetInsFromId)
						{
							FDialog.error(m_WindowNo, form, "Error", "AttributeSetIntanceFrom and AttributeSetIntanceTo Can not be Same.");
							isEntered=false;
							return;
						}
						
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" +
									"<td><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>" +
									"<td><font size=-2>"+mAttributeSetInstanceToDesc+"</font></td>" +
									"<td><font size=-2>"+locator1FieldKeyNamePair.getName()+"</font></td>" +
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
				
				try {
					FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										
										//cmd_save();
										// 12 July 09
										if(!isSave)
										{	
											cmd_save();
											
											//30 Aug 09
											if(info !=null && !info.equals(""))
											{
												
												//01 Sep 09
												if(info.contains("Error"))
												{
													deleteAllRecords();
												}
												try
												{
													SessionManager.getAppDesktop().closeActiveWindow();
												}
												catch (Exception e3) 
												{
													System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
												}
												finally
												{
													if(trx !=null)
													trx.close();
												}
												FDialog.info(m_WindowNo, form, info);	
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
								else
								{
									isEntered=false;// 29 July 09
									return;
								}
						}
					});
				} catch (Exception e3) {
					// TODO: handle exception
				}
				
				if(isSave)
				{	
//					if(info !=null && !info.equals(""))
//					{
//						FDialog.info(m_WindowNo, this, info);	
//					}
					//SessionManager.getAppDesktop().closeActiveWindow();
					// 12 July 09
//					try
//					{
//						SessionManager.getAppDesktop().closeActiveWindow();
//					}
//					catch (Exception e3) 
//					{
//						System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
//					}
				}
			} catch (Exception e1) 
			{
				e1.printStackTrace();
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
				WPAttributeEditor1 attribTo = (WPAttributeEditor1)m_attributesetInsList.get(i);
				attribTo.setReadWrite(selected);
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
		shortage_msg1=isAvailableCurrentProducts();
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			isInsufficient=true;
		}
		if(isInsufficient)
		{
//			try
//			{
//				SessionManager.getAppDesktop().closeActiveWindow();
//			}
//			catch (Exception e3) 
//			{
//				System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
//			}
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
					
					Object locatorField1 = (Object)((Listbox)m_locatorList.get(i));
					ListItem locator1Listitem = ((Listbox) locatorField1).getSelectedItem();
					KeyNamePair locator1FieldKeyNamePair = null;
					Object m_locatorValue=null;
					if (locator1Listitem != null)
					{
						locator1FieldKeyNamePair = (KeyNamePair)locator1Listitem .getValue();
						m_locatorValue= locator1FieldKeyNamePair.getKey();
					}
					int M_LocatorTo_ID =0;
					if(m_locatorValue !=null)
					{	
						M_LocatorTo_ID = Integer.valueOf( m_locatorValue+"").intValue();
					}
					
					if(M_LocatorTo_ID <= 0)//less than or equl
					{
						FDialog.error(m_WindowNo, form, "FillMandatory", "select location for ["+product1+"]");
						return;
					}
	
				 //if attributeset instance is manditory
					if(product1 !=null)
					{	
						 MAttributeSet mAttributeSet=product1.getAttributeSet();
						 if(mAttributeSet !=null && mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute())
						 {	 
							 Object m_attributesetInsValue1=null;
								m_attributesetInsValue1 = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
								int M_AttributeSetInstance_ID1 =0;
								//System.out.println("save_Move---------------1------------");
								if(m_attributesetInsValue1 !=null)
								{	
									M_AttributeSetInstance_ID1 = Integer.valueOf( m_attributesetInsValue1+"").intValue();
								}
								//System.out.println("save_Move---------------2------------");
								if(M_AttributeSetInstance_ID1 ==0)
								{
									FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance ["+product1+"]");
									return;
								}
						 }
					}
					 
				}
			}		
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			//start saving
			//	for all product lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					BigDecimal MovementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					
					String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
					int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
					
					//System.out.println("save_Move---------------3------------");
					
					Object m_attributesetInsValue=null;
					int M_AttributeSetInstanceTo_ID=0;
					 if(m_attributesetInsList.get(i) !=null)
					 {	 
						 m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
						 if(m_attributesetInsValue !=null)
						 { 
							 M_AttributeSetInstanceTo_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
						 }
					 }
	
					//System.out.println("save_Move---------------4------------");
	
					Object locatorField1 = (Object)((Listbox)m_locatorList.get(i));
					ListItem locator1Listitem = ((Listbox) locatorField1).getSelectedItem();
					KeyNamePair locator1FieldKeyNamePair = null;
					Object m_locatorValue=null;
					if (locator1Listitem != null)
					{
						locator1FieldKeyNamePair = (KeyNamePair)locator1Listitem .getValue();
						m_locatorValue= locator1FieldKeyNamePair.getKey();
					}
					
					int M_LocatorTo_ID=0;
					if(m_locatorValue !=null)
					{	
						M_LocatorTo_ID = Integer.valueOf( m_locatorValue+"").intValue();
					}
	
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					String description="";
					int C_DocType_ID=0;
					
					if(TotalMovementQty.compareTo(Env.ZERO)==1 && !isMovementCreated)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, null);
						description="Movement-"+now;
						mMovement.setDescription(description);
						//C_DocType_ID=143;//Material Movement
						C_DocType_ID=1000022;//Material Movement // 05 Sep 09
						mMovement.setMovementDate(DateTrx);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							System.out.println("Movement not saved");
						}
						else
						{
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
						}
						isMovementCreated=true;
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					
					MMovementLine mMovementLine=null;
					
					if(MovementQty.compareTo(Env.ZERO)==1)
					{	
						info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(MovementQty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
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
			int AD_Proces_ID = 0;	
			int Record_ID=0;
			String parameterName="";
	
			if(mMovement !=null)
			{	
				//01 Sep 09
				if(isLineCreated(M_Movement_ID))
				{	
					System.out.println("run process 1 start");
					AD_Proces_ID = 122;	//	M_Movement Run process
					Record_ID=mMovement.get_ID();
					parameterName="Selection";
					//run_process(AD_Proces_ID,Record_ID,parameterName);
					
					mMovement.setDocAction(mMovement.DOCACTION_Complete); // 01 July 10
					isSave=mMovement.processIt(mMovement.DOCACTION_Complete);// 01 July 10	
					if(isSave) {
						isSave=mMovement.save();
					}
					
					System.out.println("run process 1 end\n\n\n\n\n\n======================================");
					//isSave=true;
				}
				else
				{
					info="Error :Movement Not Saved";
					isSave=false;
				}
			}
		}
	}	

	private void run_process (int AD_Proces_ID,int Record_ID,String parameterName)
	{
		//  Prepare Process 
		//Prepare Process instance
		MPInstance instance = new MPInstance(Env.getCtx(), AD_Proces_ID, 0);
		if (!instance.save())
		{
			//return false;
		}
		
		//Prepare Process ProcessInfo
		ProcessInfo pi = new ProcessInfo ("WProductMovement", AD_Proces_ID);
		pi.setAD_PInstance_ID (instance.getAD_PInstance_ID());
		pi.setAD_User_ID (Env.getAD_User_ID(Env.getCtx()));
		pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		pi.setRecord_ID(Record_ID);
		
		//Prepare Process MPInstance Parameters
		MPInstancePara ip = new MPInstancePara(instance, 10);
		if (!ip.save())
		{
			String msg = "No Parameter added";  //  not translated
			log.log(Level.SEVERE, msg);
			//return false;
		}
			//	Execute Process
		//ProcessCtl worker = new ProcessCtl(null, m_WindowNo, pi, trx);
		//worker.start();    //complete tasks in unlockUI
		
		/*
		//		Execute Process
		if (!getDesktop().isServerPushEnabled())
			getDesktop().enableServerPush(true);

		this.lockUI();
		final ProcessCtl worker = new ProcessCtl(null, m_WindowNo, pi, trx);
		Runnable runnable = new Runnable() {
			public void run() {
				//get full control of desktop
				org.zkoss.zk.ui.Desktop desktop = WProductMovement1.this.getDesktop();
				try {
					Executions.activate(desktop);
					try {                    						
						worker.run();     //  complete tasks in unlockUI / generateInvoice_complete						
					} finally{						
						unlockUI();
						//release full control of desktop
						Executions.deactivate(desktop);
					}
				} catch (DesktopUnavailableException e) {
					log.log(Level.SEVERE, e.getLocalizedMessage(), e);
				} catch (InterruptedException e) {
					log.log(Level.WARNING, e.getLocalizedMessage(), e);
				}												
			}			
		};
		new Thread(runnable).start();
		*/	
	}	//	run_process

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
		/*
		if(AD_Org_ID>0)
		{
				KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
				wareHouseField.removeAllItems();
				for (int i = 0; i < keyNamePair.length; i++)
				{
					wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				locatorField.removeAllItems();
		}
		else
		{
			wareHouseField.removeAllItems();
			locatorField.removeAllItems();
			dispose();
		}
		*/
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
				" (coalesce( s.qtyonhand ,0)) AS QtyAvailable,"+ //5  19 Nov 09
				//-- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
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
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception
	{
		//System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n====================================================================================================");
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
			//System.out.println("availableQty:"+availableQty+"key1::"+key1);
			if(hm.containsKey(key1))
			{
				BigDecimal availableQty1=(BigDecimal)hm.get(key1);
				//System.out.println("availableQty:"+availableQty+"availableQty1:"+availableQty1+"availableQty.compareTo(availableQty1)::"+availableQty.compareTo(availableQty1));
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
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
}
