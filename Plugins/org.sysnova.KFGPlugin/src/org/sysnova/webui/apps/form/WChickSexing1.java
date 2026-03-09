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
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;
import org.compiere.apps.*;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.ChickSexing1;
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
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * 
 * This WChickSexing1 is for chick production
 * @date 15 jan2009 Muntasim
 * 
 * @version v 1.0   2009/08/04 10:27 AM  Muntasim
 * @version v 1.1   2009/09/02 03.37 PM
 * @version v 1.2   2009/09/06 12.30 PM
 * @version v 1.2.1 2009/11/19 03.19 PM
 */
public class WChickSexing1 extends ChickSexing1 implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Line Counter				*/
	private int m_bomLine = 0;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WChickSexing1.class);
	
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
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName="ChickSexing";
	String trxName=Trx.createTrxName("KChkSx"); // 18 Nov 09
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
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_Male_MovQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox>		m_Female_MovQtyList = new ArrayList<Textbox>();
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
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v 1.2.1 2009/11/19"; // 19 Nov 09 03.20 PM
	int M_Movement_ID=0; // 01 Sep 09
	/////////////////////////////////////////////////////////////
	
	public WChickSexing1()
	{

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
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
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//dateField.addValueChangeListener(this);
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
	
	//private void createSelectionPanel (boolean order, boolean invoice, boolean project) //17 June 09
	private void createSelectionPanel ()
	{
		//orgLabel.setValue(Msg.translate(Env.getCtx(), "AD_Org_ID"));
		orgLabel.setValue("Org"); //17 June 09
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
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		row1 = rows.newRow();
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
		row1.appendCellChild(orgField.getComponent(),2);
		row1 = rows.newRow();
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
		log.config(": " + m_product);
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_Male_MovQtyList.clear();
		m_Female_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded form line
		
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
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			t=new Label("AttribFrom");
			productColRow.appendCellChild(t,4);
			t.setStyle("font-weight: bold;color:#666699");
			t=new Label("AvlQty");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			t=new Label("Male");
			productColRow.appendCellChild(t,2);
			
		
			t.setStyle("font-weight: bold;color:#666699");
			t=new Label("Female");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
	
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
		"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		//get filter by product category Bird
		 " and p.M_Product_ID in"+ 
		"("+
		" select m_product_id from m_product p,m_product_category pc"+ 
		" where "+
		" p.m_product_category_id =pc.m_product_category_id and"+ 
		//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like '%Bird%')"+
		" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Bird' and ad_client_id="+AD_Client_ID+" )"+
		" )" +
		// quantity can not be zero
		 " AND  (s.QtyOnHand)!=0 " +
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
			productId=pp.getKey();
			
			attributesetInstanceFrom=(String)productLine.get(2);
			availableQty=(String)productLine.get(3);
		}
		
		 attributesetInstanceFromId=(String)productLine.get(4);
		 MProduct product = new MProduct(Env.getCtx(),productId,null);

		 MAttributeSet mAttributeSet=product.getAttributeSet();
//		 VPAttribute1 productAttribute=null;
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
		Label label = new Label(productName);
		productRow.appendCellChild(label,2);
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		//labelAttributesetInstanceFrom.setWidth("20px");
		
		productRow.appendCellChild(labelAttributesetInstanceFrom,4);
		m_attributesetInsFromList.add(attributesetInstanceFromId);
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		//add mov qty 
		Textbox male_movQty = new Textbox();
		male_movQty.setValue("0");
		male_movQty.setWidth("40px");
		male_movQty.setEnabled(selected);
		productRow.appendCellChild(male_movQty,2);
		m_Male_MovQtyList.add(male_movQty);
		
		Textbox female_movQty = new Textbox();
		female_movQty.setValue("0");
		female_movQty.setWidth("40px");
		female_movQty.setEnabled(selected);
		productRow.appendCellChild(female_movQty,2);
		m_Female_MovQtyList.add(female_movQty);

		// 22 Aug 09
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
			male_movQty.setEnabled(false);
			female_movQty.setEnabled(false);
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
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouse_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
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
			//System.out.println("confirmPanel.getButton(Ok)");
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
				
				//06 June 09
				String givenMovementList_msg="<b><font size=1>Confirm Chick Sexing.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr BGCOLOR='#C0C0C0'>" +
								"<td BGCOLOR='#87AFC7'><font size=1>ProdName</font></td>" +
								"<td BGCOLOR='#FFFF00'><font size=1>Attrib</font></td>" +
								"<td BGCOLOR='#4E9258'><font size=1>AvlQty</font></td>" +
								"<td>Male</td><td><font size=1>Female</font></td>" +
							"</tr>";

				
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
						TotalQty=Env.ZERO;
						isAtLeastOneSelected=true;
						int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName();

						BigDecimal male_movementQty = new BigDecimal(((Textbox)m_Male_MovQtyList.get(i)).getValue());
						TotalMovementQty=TotalMovementQty.add(male_movementQty);
						
						BigDecimal female_movementQty = new BigDecimal(((Textbox)m_Female_MovQtyList.get(i)).getValue());
						TotalMovementQty=TotalMovementQty.add(female_movementQty);
						
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						TotalQty=TotalQty.add(male_movementQty);
						TotalQty=TotalQty.add(female_movementQty);

						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

						MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
						String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						//if (movement qty) > avlQty
						if(TotalQty.compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "(Male+Fmale) qty must be less than avlQty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
						
						//givenMovementList_msg=givenMovementList_msg+"<tr><td><table><tr><td BGCOLOR='#87AFC7'>ProdName:<br>"+productName+"</td><td colspan=2 BGCOLOR='#FFFF00'>Attrib:<br>"+mAttributeSetInstanceFromDesc+"</td><td BGCOLOR='#4E9258'>AvlQty:<br>"+m_AvlQty+"</td></tr></table></td></tr>";
						//givenMovementList_msg=givenMovementList_msg+"<tr><td>Qty:</td><td>"+male_movementQty+"</td><td>"+female_movementQty+"</td></tr>";
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+productName+"</font></td>" +
									"<td><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>" +
									"<td><font size=-2>"+m_AvlQty+"</font></td>"+
									"<td><font size=-2>"+male_movementQty+"</font></td>" +
									"<td><font size=-2>"+female_movementQty+"</font></td>" +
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

				//06 June 09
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
				} catch (Exception e2) {
					// TODO: handle exception
				}
				
	
				
				//cmd_save();  ////06 June 09
				System.out.println("isSave::"+isSave);
				if(isSave)
				{	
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

				Textbox male_movQty = (Textbox)m_Male_MovQtyList.get(i);
				male_movQty.setEnabled(selected);
				
				Textbox female_movQty = (Textbox)m_Female_MovQtyList.get(i);
				female_movQty.setEnabled(selected);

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
			String locatorName="";
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				locatorName=locatorFieldKeyNamePair.getName();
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
					TotalQty=Env.ZERO;
					isAtLeastOneSelected=true;
					int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					 productName=product1.getName();
	
					BigDecimal male_movementQty = new BigDecimal(((Textbox)m_Male_MovQtyList.get(i)).getValue());
					TotalMovementQty=TotalMovementQty.add(male_movementQty);
					
					BigDecimal female_movementQty = new BigDecimal(((Textbox)m_Female_MovQtyList.get(i)).getValue());
					TotalMovementQty=TotalMovementQty.add(female_movementQty);
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=TotalQty.add(male_movementQty);
					TotalQty=TotalQty.add(female_movementQty);
					
					//if (movement qty) > avlQty
					if(TotalQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "(movement qty) must be less than avlQty .["+product1+"]");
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
			//start saving
			//	for all product lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					BigDecimal male_MovementQty = new BigDecimal(((Textbox)m_Male_MovQtyList.get(i)).getValue());
					BigDecimal female_MovementQty = new BigDecimal(((Textbox)m_Female_MovQtyList.get(i)).getValue());
					
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					
					String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
					int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
	
					//here is my new codee
					int M_AttributeSetInstanceTo_ID=0;
					
					int M_LocatorTo_ID=M_Locator_ID;
	
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					String description="";
					int C_DocType_ID=0;
					
					if(TotalMovementQty.compareTo(Env.ZERO)==1 && !isMovementCreated)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, null);
						//description="Movement-"+now;
						description="ChickSexing:Movement-"+now+"["+locatorName+"]";
						mMovement.setDescription(description);
						//C_DocType_ID=143;//Material Movement
						C_DocType_ID=1000022;//Material Movement
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						mMovement.setMovementDate(DateTrx);
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							System.out.println("Movement not saved");
						}
						else
						{
							info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
						}
						description=mMovement.getDocumentNo()+"[Movement-"+now+"]";
						isMovementCreated=true;
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					
					MMovementLine mMovementLine=null;

					if(male_MovementQty.compareTo(Env.ZERO)==1)
					{	
						M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdBySexCategory(M_Product_ID,i,"M");
						//info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
						
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(male_MovementQty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
						}
						
					}
		
					int mMovementLine_LineNo=0;
					
					mMovementLine=null;
					if(female_MovementQty.compareTo(Env.ZERO)==1)
					{	
						M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdBySexCategory(M_Product_ID,i,"F");
						//info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(female_MovementQty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
						}
					}
				}	//	line selected
			}	//	for all bom lines
	
	
			//start processes
			int AD_Proces_ID = 0;	
			int Record_ID=0;
			String parameterName="";
	
			//System.out.println("run process 1 start");
//			if(mMovement !=null)
//			{	
//				AD_Proces_ID = 122;	//	M_Movement Run process
//				Record_ID=mMovement.get_ID();
//				parameterName="Selection";
//				run_process(AD_Proces_ID,Record_ID,parameterName);
//			}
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
			//System.out.println("run process 1 end\n\n\n\n\n\n======================================");
			isSave=true;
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
		ProcessInfo pi = new ProcessInfo ("WChickSexing", AD_Proces_ID);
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
		/*Blocked by ayesha
			//	Execute Process
		//ProcessCtl worker = new ProcessCtl(null, m_WindowNo, pi, trx);
		//worker.start();    //complete tasks in unlockUI
		 * */
		 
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
	
	
	public int getAttribSetInstanceToIdBySexCategory(int M_Product_ID,int position,String sexCategory)
	{
		int i=position;
		//System.out.println("position::"+position+"i::"+i);
		Vector productLine=(Vector)productList.get(i);
		String attributesetInstanceFrom=(String)productLine.get(2);
		
		int M_AttributeSet_ID=0;
		int MAttributeSetInstance_ID=0;	
		ArrayList attribUse=new ArrayList();
		MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		//System.out.println("bproduct*************productName"+bproduct.getName()+"attributesetInstanceFrom::::::::"+attributesetInstanceFrom);
		String firstVal="";
		String anotherVal="";
		MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		if(attributesetInstanceFrom !=null && !attributesetInstanceFrom.equals("---"))
		{	
			StringTokenizer st = new StringTokenizer(attributesetInstanceFrom,"_");
			int count=0;
			while(st.hasMoreTokens()) 
			{
				//System.out.println("bproduct*************productName"+bproduct.getName()+"attributesetInstanceFrom::::::::"+attributesetInstanceFrom);
//				System.out.println("st.countTokens()::"+st.countTokens());
//				System.out.println("-----a----firstVal::count="+count+"--"+firstVal);
				if(count==0)
				{
					firstVal = st.nextToken();
					count++;
					//System.out.println("-----b----firstVal::count="+count+"--"+firstVal);
					continue; 
				}
				else
				{
					anotherVal=st.nextToken();
					count++;
//					System.out.println("-----c----anotherVal::count="+count+"--"+anotherVal);
				}
//				System.out.println("-----d----firstVal::count="+count+"--"+firstVal);
			}
			
//			System.out.println("-----e----firstVal::count="+count+"--"+firstVal);
			
		//System.out.println("-----mAttributeSet1::"+mAttributeSet1+"--mAttributeSet1.isMandatoryAlways()::"+mAttributeSet1.isMandatoryAlways()+"mAttributeSet1.isInstanceAttribute()::"+mAttributeSet1.isInstanceAttribute());
			
			 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute())
			 {
				 M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID();
				 if(M_AttributeSet_ID !=0)
				 {	 
					 String sql = "SELECT mau.M_Attribute_ID,mau.SeqNo "
					+ " FROM M_AttributeUse mau"
					+ " WHERE mau.M_AttributeSet_ID="+M_AttributeSet_ID+""
					+ " ORDER BY mau.SeqNo";
					 System.out.println("sql::"+sql);
					 		try
							{
							PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
							ResultSet rs = pstmt.executeQuery();
							while (rs.next())
							{
								int M_Attribute_ID=rs.getInt(1);
								String seqNo=rs.getString(2);
								Vector v=new Vector();
								v.add(0,""+M_Attribute_ID);
								v.add(1, seqNo);
								attribUse.add(v);
								//System.out.println(rs.getInt(1)+"-"+ rs.getString(2));
							}
						rs.close();
						pstmt.close();
						}
						catch (SQLException e)
						{
							log.log(Level.SEVERE, sql.toString(), e);
						}

						String desc=firstVal;
						// System.out.println("attribUse.size()::"+attribUse.size());
						// System.out.println("attribUse::"+attribUse);
						 String defaultVal="0";
						 for(int y=0;y< attribUse.size()-1;y++)
						 {
							 if(y==4)
							 {
								 defaultVal=sexCategory;
							 }
							 else
							 {
								 defaultVal="0";
							 }
							 desc=desc+"_"+defaultVal;
						 }
						 System.out.println("desc::"+desc);
							 
						 MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(ctx,MAttributeSetInstance_ID,null);
						 mAttributeSetInstance.setDescription(desc);
						 mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
						 mAttributeSetInstance.save();
						 MAttributeSetInstance_ID=mAttributeSetInstance.getM_AttributeSetInstance_ID();
						 //System.out.println("--------3----------MAttributeSetInstance_ID::"+MAttributeSetInstance_ID);
						 
						 for(int y=0;y< attribUse.size();y++)
						 {
							Vector v=(Vector)attribUse.get(y);
							String M_Attribute_ID_str=(String)v.get(0);
							int M_Attribute_ID=Integer.parseInt(M_Attribute_ID_str);
						    String seqNo=(String)v.get(1);
						    int mAttributeInstanc_Id=0;
							MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstanc_Id,null);
							mAttributeInstance1.setM_Attribute_ID(M_Attribute_ID);
							mAttributeInstance1.setM_AttributeSetInstance_ID(MAttributeSetInstance_ID);
							String value="0";
							BigDecimal valueNumber=Env.ZERO;
							boolean isSetValueNumber=false;
							if(seqNo !=null && seqNo.equals("10"))
							{
								value=firstVal;
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
							}
							if(seqNo !=null && seqNo.equals("60"))
							{
								value=sexCategory;
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
								isSetValueNumber=false;
							}
							try
							{
								valueNumber=new BigDecimal(value);
								isSetValueNumber=true;
							}
							catch(Exception e)
							{
								isSetValueNumber=false;
								System.out.println("e::"+e.getMessage());
							}

							if(isSetValueNumber)
							{
								mAttributeInstance1.setValueNumber(valueNumber);
							}
							mAttributeInstance1.setValue(value);
							mAttributeInstance1.save();
						  }//for  attribUse.size() end
					}//M_AttributeSet_ID!=0 if end
				}//mAttributeSet1 if end
			}//attributesetInstanceFrom if end
		return MAttributeSetInstance_ID;
	}//getAttributeSetInstaceToId end

	
	/*
	 * Get M_attributevalue_id
	 * 
	 * 
	 */
	
	
	public int getM_attributevalue_id(int M_Attribute_ID,String val)
	{
		int m_attributevalue_id=0;
		 String sql = "SELECT m_attributevalue_id "
				+ " FROM  m_attributevalue "
				+ " WHERE M_Attribute_ID="+M_Attribute_ID+"" 
				+ " AND value ='"+val+"' "  
				+ "";
		 System.out.println("sql::"+sql);
	 		try
			{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				m_attributevalue_id=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		return m_attributevalue_id;
	}
	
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
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" +//6,7,8
				" ,split_part(asi.description,'_',1)"+ //9
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				//"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+"" +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				
				//get filter by product category Bird
				 " and p.M_Product_ID in"+ 
				"("+
				" select m_product_id from m_product p,m_product_category pc"+ 
				" where "+
				" p.m_product_category_id =pc.m_product_category_id and"+ 
				//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like '%Bird%')"+
				" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Bird' and ad_client_id="+AD_Client_ID+" )"+
				" )" +
				// quantity can not be zero
				//" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +//19 Aug 09
				"order by p.Value"
				);

				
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
					line.add(rs.getString(9));      //=================line5[Flock id]       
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
