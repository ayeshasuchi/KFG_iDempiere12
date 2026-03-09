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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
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
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;
import org.sysnova.webui.factory.BagMovement1;


//##################### Start: T20 ##################
/*
 * unused packages
import org.adempiere.webui.panel.ADTabpanel;
import org.compiere.grid.ed.VPAttribute1;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MQuery;
*/
//##################### End: T20 ####################
/*
 * 
 * This WBagMovement1 is for feed movement
 * Muntasim Nov 30
 * 
 * @version v 1.0   2009/08/04 10:27 AM  Muntasim@Sysnova
 * @version v 1.1   2009/09/02 03.27 PM
 * @version v 1.2   2009/09/06 12.31 PM
 * @version v 1.2.1 2009/11/19 03.25 PM
 * @version v 1.3.1 2010/05/05 12.29 AM
 * @version v 1.3.2 2010/12/22 06.00 PM  Masud@Sysnova
 */
public class WBagMovement1 extends BagMovement1 implements IFormController, EventListener<Event> , ValueChangeListener 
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

	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WBagMovement1.class);
	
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
	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();

	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();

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
	public WBagMovement1()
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
	}*/	//	init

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

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("150px");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(),1);
		row1.appendCellChild(wareHouseField,2);
		
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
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

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("150px");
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
		row1.appendCellChild(dateField.getComponent(),3);

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("150px");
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
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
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
	 * 	Add Product Lines to form.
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
		productColRow.appendCellChild(t,2);

		t=new Label("Product");
		productColRow.appendCellChild(t,2);
		t=new Label("Total KG In Machine");
		productColRow.appendCellChild(t,1);
		t=new Label("Total KG In Bags");
		productColRow.appendCellChild(t,1);
		t=new Label("BaggingComplete");
		productColRow.appendCellChild(t,2);
		
		productList=getProductList(AD_Org_ID,M_Locator_ID);
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:180px; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			addProductLine(productLine);
		}
		//log.fine("#" + productList.size());
	}	//	addBOMLines

	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		sql = new StringBuffer("");
		sql.append(
				 // 05 May 10
				" SELECT  "+
				" s.M_Product_ID,max(p.Value),max(p.Name), s.M_Locator_ID,  "+
				" sum(coalesce( s.qtyonhand,0)) AS avlQty , "+
				"  sum (s.qtyonhand) as avlQty "+
				//" FROM M_Storage s   "+ //Ayesha
				" FROM M_StorageOnhand s   "+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "+
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) "+
				" WHERE   "+
				"      s.AD_Org_ID    = "+ AD_Org_ID    +
				" AND  s.M_Locator_ID = "+ M_Locator_ID +
				" AND  s.AD_Client_ID =" + AD_Client_ID +
				" AND  p.isBom='Y'  "+
				" group by s.M_Product_ID,s.M_Locator_ID "+
				" having sum(coalesce( s.qtyonhand,0)) <> 0 "+
				"");
				
		System.out.println("Bag Movement sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       						//  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                               //===========line1[product key pair]
					line.add(rs.getString(5));      				    		//===========line2[available qty]
					line.add("0");									//===========line3[reserved qty]
					data.add(line);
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
	 * 	Add ProductLine to form.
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
		reservedQty=(String)productLine.get(3);
		//System.out.println("availableQty:::"+availableQty+"reservedQty:"+reservedQty);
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
		productRow.appendCellChild(productValuelabel,2);
		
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
		productRow.appendCellChild(baggingReminderQty,1);
		
		m_BaggingRemainderQtyList.add(baggingReminderQty);
		
		//add bagFilledQty 
		Textbox bagFilledQty = new Textbox();
		bagFilledQty.setWidth("70px");
		bagFilledQty.setValue("0");
		bagFilledQty.setEnabled(selected);
		productRow.appendCellChild(bagFilledQty,1);
		m_BagFilledQtyList.add(bagFilledQty);
		
		Checkbox cb_baggingComplete = new Checkbox();
		cb_baggingComplete.setSelected(false);
		cb_baggingComplete.setEnabled(true);
		cb_baggingComplete.addActionListener(this);		
		m_BaggingCompleteList.add(cb_baggingComplete);
		productRow.appendCellChild(cb_baggingComplete,2);
		
		//Muntasim 05 May 10
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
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
						"<td BGCOLOR='#87AFC7'><font size=1>Total KG In Machine</font></td>" +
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
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						TotalQty=Env.ZERO;
						isAtLeastOneSelected=true;
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName()+"["+product1.getValue()+"]";

						 BigDecimal baggingRemainderQty = new BigDecimal(((Textbox)m_BaggingRemainderQtyList.get(i)).getValue());
						 TotalBaggingRemainderQty=TotalBaggingRemainderQty.add(baggingRemainderQty);

						 BigDecimal bagFilledQty = new BigDecimal(((Textbox)m_BagFilledQtyList.get(i)).getValue());
						TotalBagFilledQty=TotalBagFilledQty.add(bagFilledQty);
						
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
						TotalQty=TotalQty.add(baggingRemainderQty);
						
						//07 June 09
						if(bagFilledQty.compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Total KG In Bags Qty   must be less than avlQty .["+product1.getValue()+"]");
							isEntered=false;// 29 July 09
							return;
						}
						
						if(bagFilledQty.compareTo(Env.ZERO)< 1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Given qty for ["+productName+"] can not be zero/negative.");
							isEntered=false;// 29 July 09
							return;
						}

						String isBaggingCompleteStr="No";
						boolean isBaggingComplete=isSelectionSelected(m_BaggingCompleteList.get(i));
						if(isBaggingComplete)
						{
							isBaggingCompleteStr="Yes";
						}
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-1>"+productName+"</font></td>" +
									"<td><font size=-1>"+m_AvlQty+"</font></td>" +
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

				//06 June 09
				givenMovementList_msg=givenMovementList_msg+"</table><br>";
				
				try {
					FDialog.ask(m_WindowNo, form,"", ""+givenMovementList_msg, new Callback<Boolean>() {
						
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
								else{
									isEntered=false;// 29 July 09
									return;
								}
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
				} 
				catch (Exception e1) {
					
				}

				
				
			/*	boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg);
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
				}*/
				//cmd_save();
				//System.out.println("isSave:::::"+isSave);
				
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
				Textbox bagFilledQty = (Textbox)m_BagFilledQtyList.get(i);
				bagFilledQty.setEnabled(selected);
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
			
			BigDecimal TotalQty=Env.ZERO;
			
			BigDecimal TotalBagFilledQty=Env.ZERO;
			BigDecimal TotalBaggingRemainderQty=Env.ZERO;
			
			BigDecimal TotalQtyInternalUse=Env.ZERO;//07 june 09
			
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
	
					 BigDecimal baggingRemainderQty = new BigDecimal(((Textbox)m_BaggingRemainderQtyList.get(i)).getValue());
					 TotalBaggingRemainderQty=TotalBaggingRemainderQty.add(baggingRemainderQty);
	
					 BigDecimal bagFilledQty = new BigDecimal(((Textbox)m_BagFilledQtyList.get(i)).getValue());
					 TotalBagFilledQty=TotalBagFilledQty.add(bagFilledQty);
					
					//System.out.println("baggingRemainderQty::"+baggingRemainderQty);
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=TotalQty.add(baggingRemainderQty);
					
					//07 June 09
					boolean isBaggingComplete=isSelectionSelected(m_BaggingCompleteList.get(i));
					if(isBaggingComplete)
					{
						BigDecimal QtyInternalUse=m_AvlQty.subtract(bagFilledQty);
						TotalQtyInternalUse=TotalQtyInternalUse.add(QtyInternalUse);
					}
				}
			}		

			//start saving
			int mInventoryForBagFilledId=0;
			int mInventoryForPhysicalInvAdjustmentId=0;
			MInventory mInventoryForBagFilled=null;
			MInventory mInventoryForPhysicalInvAdjustment=null;
			
			try{				
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WBagMovement1.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());	      	
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
			    if(trx.isActive())
			     { 				
			     set_TrxName(trx.getTrxName());
			//	for all product lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product components
					BigDecimal baggingRemainderQty = new BigDecimal(((Textbox)m_BaggingRemainderQtyList.get(i)).getValue());
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					BigDecimal QtyInternalUse=Env.ZERO;
					BigDecimal bagFilledQty = new BigDecimal(((Textbox)m_BagFilledQtyList.get(i)).getValue());
					
					boolean isBaggingComplete=isSelectionSelected(m_BaggingCompleteList.get(i));
					
					String description="";
					int C_DocType_ID=0;
					
					//System.out.println("TotalBaggingRemainderQty.compareTo(Env.ZERO)::"+TotalBaggingRemainderQty.compareTo(Env.ZERO));
					
					if(TotalBaggingRemainderQty.compareTo(Env.ZERO)==1 )
					{	
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						now = new Timestamp(System.currentTimeMillis()); 
						description="Movement-"+now;
						mMovement.setDescription(description);
						C_DocType_ID=1000022;//Material Movement KFG 26 JUly 09
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						mMovement.setMovementDate(DateTrx);//added 12 jan 2009
						
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							System.out.println("Movement not saved");
							info="Error:Not saved.\n";
						}
						else
						{
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
							//info=info+description+"\n";
						}
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
						info=info+mMovemenDocumentNo+" ["+description+"]\n";
						movementDocList.add(""+mMovemenDocumentNo);
					}
					
					MMovementLine mMovementLine=null;
					if(mMovement !=null && baggingRemainderQty.compareTo(Env.ZERO)==1)
					{	
						int M_AttributeSetInstanceTo_ID=0;
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						mMovementLine.setMovementQty(bagFilledQty);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
							info="Error:Not saved.\n["+info+"]";
						}
						else
						{
							//info="Error:Not saved.\n";
						}
					}
					int mMovementLine_LineNo=0;
					if(mMovementLine !=null)
					{
						mMovementLine_LineNo=mMovementLine.getLine();
						
					}
					//internal use code start
					
					//07 June 09
					QtyInternalUse=m_AvlQty.subtract(bagFilledQty);
					//if(baggingRemainderQty.compareTo(Env.ZERO)==1 && TotalBagFilledQty.compareTo(Env.ZERO)==1 && isBaggingComplete)
					if(QtyInternalUse.compareTo(Env.ZERO)==1 && TotalQtyInternalUse.compareTo(Env.ZERO)==1 && baggingRemainderQty.compareTo(Env.ZERO)==1 && TotalBagFilledQty.compareTo(Env.ZERO)==1 && isBaggingComplete)
					{
						mInventoryForBagFilled=new MInventory(Env.getCtx(), 0, get_TrxName());
						if(mMovement !=null)
						{
							description="TotalBagFilledQty Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
						}
						else
						{
							description="TotalBagFilledQty Internal use-"+now;
						}
						
						mInventoryForBagFilled.setDescription(description);
						//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
						C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
						mInventoryForBagFilled.setC_DocType_ID(C_DocType_ID);
						
						//chk what the ware house it is 
						mInventoryForBagFilled.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForBagFilled.setApprovalAmt(Env.ZERO);
						mInventoryForBagFilled.setAD_Org_ID(AD_Org_ID);
						mInventoryForBagFilled.setMovementDate(DateTrx);//added 12 jan 2009
						
						boolean isSaveInternalUse_Inventory=mInventoryForBagFilled.save();
						info=info+"BagFilled InternalUse Doc No :"+mInventoryForBagFilled.getDocumentNo()+"\n";
						if(!isSaveInternalUse_Inventory)
						{
							System.out.println("BagFilled InternalUse Inventory not saved");
							info="Error:Not saved.\n";
						}
						else
						{
							//info=info+"\n BagFilled InternalUse ID:"+mInventoryForBagFilled.get_ID();
						}
						mInventoryForBagFilledId=mInventoryForBagFilled.get_ID();
						
					}
					
					MInventoryLine mInventoryLineForBagFilled=null;
					int C_Charge_ID=0;
					boolean isSaveInternalUse_InventoryLine=false;
					String InventoryType="C";
					
					//baggingRemainderQty
					//QtyInternalUse=baggingRemainderQty;
					
					//QtyInternalUse=m_AvlQty.subtract(bagFilledQty); code moved to object mInventoryForBagFilled
					
					//System.out.println("TotalBagFilledQty::"+TotalBagFilledQty+"===QtyInternalUse bagFilledQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO)+"TotalQtyInternalUse::"+TotalQtyInternalUse+"isBaggingComplete:"+isBaggingComplete);
					
					// 07 June 09
					//if(baggingRemainderQty.compareTo(Env.ZERO)==1 && QtyInternalUse.compareTo(Env.ZERO)==1 && isBaggingComplete)
					if(mInventoryForBagFilled !=null && baggingRemainderQty.compareTo(Env.ZERO)==1 && QtyInternalUse.compareTo(Env.ZERO)==1 && isBaggingComplete)
					{	
						description="BagFilled ";
						if(mMovementLine_LineNo!=0)
						{
							description=description+"[movementLineRef:"+mMovementLine.getLine()+"]";
						}
						//System.out.println("M_LocatorTo_ID:::"+M_LocatorTo_ID);
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLineForBagFilled=new MInventoryLine(mInventoryForBagFilled,M_LocatorTo_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
						//C_Charge_ID=1000000;
						//C_Charge_ID=1000100; // charge id of Bag Shortage
						C_Charge_ID=1000109; // charge id of ProductionProcess Loss //03 August 09
						
						
						mInventoryLineForBagFilled.setC_Charge_ID(C_Charge_ID);
						mInventoryLineForBagFilled.setQtyInternalUse(QtyInternalUse);
						InventoryType="C";  //INVENTORYTYPE_ChargeAccount
						mInventoryLineForBagFilled.setInventoryType(InventoryType);
						mInventoryLineForBagFilled.setDescription(description);
						//mInventoryLineForBagFilled.setM_Locator_ID(M_LocatorTo_ID);
						mInventoryLineForBagFilled.setM_Locator_ID(M_Locator_ID);
						mInventoryLineForBagFilled.setAD_Org_ID(AD_Org_ID);
						mInventoryLineForBagFilled.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);//07 June 09
						isSaveInternalUse_InventoryLine=mInventoryLineForBagFilled.save();
						if(!isSaveInternalUse_InventoryLine)
						{
							System.out.println("InternalUse(BagFilled) InventoryLine not saved");
							info="Error:Not saved.\n";
						}
						else
						{
							//info="Error:Not saved.\n";
						}
	
					}
					////////////////////////
					//physical inventory adjustments
					if(TotalBaggingRemainderQty.compareTo(Env.ZERO)==0 && TotalBagFilledQty.compareTo(Env.ZERO)==1 && isBaggingComplete)
					{
						mInventoryForPhysicalInvAdjustment=new MInventory(Env.getCtx(), 0, get_TrxName());
						description="Physical Inventory adjustments-"+now;
						
						mInventoryForPhysicalInvAdjustment.setDescription(description);
						//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
						C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
						mInventoryForPhysicalInvAdjustment.setC_DocType_ID(C_DocType_ID);
						mInventoryForPhysicalInvAdjustment.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForPhysicalInvAdjustment.setApprovalAmt(Env.ZERO);
						mInventoryForPhysicalInvAdjustment.setAD_Org_ID(AD_Org_ID);
						mInventoryForPhysicalInvAdjustment.setMovementDate(DateTrx);//added 12 jan 2009
						boolean isSaveInternalUse_Inventory=mInventoryForPhysicalInvAdjustment.save();
						info=info+"Physical Inventory adjustments Doc No"+mInventoryForPhysicalInvAdjustment.getDocumentNo()+"\n";
						if(!isSaveInternalUse_Inventory)
						{
							System.out.println("Physical Inventory adjustments not saved");
							info="Error:Not saved.\n";
						}
						else
						{
							//info="Error:Not saved.\n";
							//info=info+" \n Physical Inventory adjustments: InternalUse ID:"+mInventoryForPhysicalInvAdjustment.get_ID();
						}
						mInventoryForPhysicalInvAdjustmentId=mInventoryForPhysicalInvAdjustment.get_ID();
					}
	
					MInventoryLine mInventoryLineForPhysicalInvAdjustment=null;
					boolean isSavePhysicalInvAdjustment_InventoryLine=false;
					InventoryType="D";
					BigDecimal QtyPhysicalInventoryAdj=Env.ZERO;
					
					//physical inventory adj  Qty
					
					QtyPhysicalInventoryAdj=bagFilledQty;
					//System.out.println("TotalQtyPhysicalInventoryAdj::"+TotalBagFilledQty+"=== QtyPhysicalInventoryAdj::"+QtyPhysicalInventoryAdj+">>>>>>>"+QtyPhysicalInventoryAdj.compareTo(Env.ZERO));
					// 07 June 09
					//if(baggingRemainderQty.compareTo(Env.ZERO)==0 && QtyPhysicalInventoryAdj.compareTo(Env.ZERO)==1 && isBaggingComplete)
					if(mInventoryForPhysicalInvAdjustment !=null && baggingRemainderQty.compareTo(Env.ZERO)==0 && QtyPhysicalInventoryAdj.compareTo(Env.ZERO)==1 && isBaggingComplete)
					{	
						description="Physical Inventory Adjustments ";
						//System.out.println("M_LocatorTo_ID:::"+M_LocatorTo_ID+"M_Product_ID::"+M_Product_ID);
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLineForPhysicalInvAdjustment=new MInventoryLine(mInventoryForPhysicalInvAdjustment,M_LocatorTo_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
						mInventoryLineForPhysicalInvAdjustment.setQtyCount(QtyPhysicalInventoryAdj);
						InventoryType="D";  //diffrenece
						mInventoryLineForPhysicalInvAdjustment.setInventoryType(InventoryType);
						mInventoryLineForPhysicalInvAdjustment.setDescription(description);
						mInventoryLineForPhysicalInvAdjustment.setAD_Org_ID(AD_Org_ID);
						mInventoryLineForPhysicalInvAdjustment.setM_Locator_ID(M_LocatorTo_ID);
						mInventoryLineForPhysicalInvAdjustment.setM_Product_ID(M_Product_ID);
						mInventoryLineForPhysicalInvAdjustment.setProcessed(false);
						mInventoryLineForPhysicalInvAdjustment.setIsActive(true);
						mInventoryLineForPhysicalInvAdjustment.setQtyBook(Env.ZERO);
						mInventoryLineForPhysicalInvAdjustment.setQtyInternalUse(Env.ZERO);
						isSavePhysicalInvAdjustment_InventoryLine=mInventoryLineForPhysicalInvAdjustment.save();
						if(!isSavePhysicalInvAdjustment_InventoryLine)
						{
							System.out.println("QtyPhysicalInventoryAdj InventoryLine not saved");
							info="Error:Not saved.\n";
						}
						else
						{
							//info="Error:Not saved.\n";
						}
					}
					
					//////////////////////////
					//start processes
					if(mMovement !=null)
					{	
						//02 Sep 09
						if(M_Movement_ID != 0)
						{	
							System.out.println("Bag movement["+M_Movement_ID+"] run process 1 start");
							String status = mMovement.completeIt();
							mMovement.setDocStatus(status);
							mMovement.save();					
							System.out.println("Bag movement["+M_Movement_ID+"] run process 1 end\n\n\n\n\n\n======================================");
							isSave=true;
						}
						else
						{
							info="MovementError :Movement Not Saved";
							isSave=false;commitok = false;
						}
					}
					
					if(mInventoryForBagFilled !=null )
					{
						//02 Sep 09
						if(isSaveInternalUse_InventoryLine)
						{	
							if(mInventoryForBagFilledId >0)
							{	
								String status = mInventoryForBagFilled.completeIt();
								mInventoryForBagFilled.setDocStatus(status);
								mInventoryForBagFilled.save();
							}
						}
						else
						{
							info=info+"InventoryForBagFilledError :InventoryForBagFilled Line not saved and Header["+mInventoryForBagFilled.getDocumentNo()+"] is deleted.";
							System.out.println("InventoryForBagFilledError :InventoryForBagFilled["+mInventoryForBagFilledId+"] deleted");
							commitok = false;
							//deleteAllInventoryRecords(mInventoryForBagFilledId);
							
						}
					}
					
					if(mInventoryForPhysicalInvAdjustment !=null )
					{
						//02 Sep 09
						if(isSavePhysicalInvAdjustment_InventoryLine)
						{	
							if(mInventoryForPhysicalInvAdjustmentId >0)
							{	
								String status = mInventoryForPhysicalInvAdjustment.completeIt();
								mInventoryForPhysicalInvAdjustment.setDocStatus(status);
								mInventoryForPhysicalInvAdjustment.save();
							}
						}
						else
						{
							//deleteAllInventoryRecords(mInventoryForPhysicalInvAdjustmentId);
							info=info+"InventoryForPhysicalInvAdjustmentError :InventoryForPhysicalInvAdjustment Line not saved and Header["+mInventoryForPhysicalInvAdjustment.getDocumentNo()+"] is deleted";
							System.out.println("InventoryForPhysicalInvAdjustmentError :InventoryForPhysicalInvAdjustment["+mInventoryForPhysicalInvAdjustmentId+"] deleted");
							commitok = false;
						}
					}
					//System.out.println("run process 2 end");
				}	//	line selected
			}	//	for all bom lines			 
			 System.out.println("Bag Movement run process 1 end");
			//before Commit..............Checking Status... .
			 if(commitok)
			   {
				 trx.commit();
			     isSave=true;
			   }
			 else
			 {
				   System.out.println("Bag Movement is not saved");
					info=info+"<font color=red>Error :Movement Document:"+movementDocList.toString()+" Not Saved.Plese Give entry Again.</font>";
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
				info="<font color=red>Error :Movement Document:"+movementDocList.toString()+" Not Saved.Please Give entry Again.</font>";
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
	
	//Added by shusmita on 2020-06-18
	private int getInternalUseDocType()
	{
		int doctype_ID=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT C_DocType_ID from C_DocType where docbasetype='MMI' and docsubtypeinv='IU' "
				+ " and ad_client_id ="+AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				doctype_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp"+e.getMessage());
		}
			

		return doctype_ID;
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
	public int getFinishedGoodsLocationID (int M_Warehouse_ID) throws Exception
	{
		int finishedGoodsLocationID=0;
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID_ctx=Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID_ctx=Env.getAD_Org_ID(Env.getCtx());
		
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
				" sum(coalesce( s.qtyonhand,0)) AS QtyAvailable" + //5  19 Nov 09
				//" FROM M_Storage s"+
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001)" +// 05 May 10
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				" AND  p.isBom='Y' " + //05 May 10
				" group by s.M_Product_ID,s.M_Locator_ID" +
				" having sum(coalesce(s.qtyonhand ,0)) <> 0 " +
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
		HashMap hm=new HashMap();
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
		ArrayList productList=getProductList2(AD_Org_ID,M_Locator_ID);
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
}
