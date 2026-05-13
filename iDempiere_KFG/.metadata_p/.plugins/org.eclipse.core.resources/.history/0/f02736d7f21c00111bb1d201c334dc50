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
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.EggGrading;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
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

/*
 * 
 * This WEggGrading is for Egg Grading
 *   Muntasim@Sysnova Nov 17
 *   New name :Egg Grading
 * @version v 1.0   2009/08/04 10:27 AM  Muntasim@Sysnova
 * @version v 1.1   2009/09/02 09 03.29 PM
 * @version v 1.2   2009/09/06 12.27 PM
 * @version v 1.3   2009/10/05 11.16 PM
 * @version v 1.4   2009/10/12 10.06 AM
 * @version v 1.5   2009/10/14 04.57 PM
 * @version v 1.6   2009/11/04 04.36 PM
 * @version v 1.7   2009/11/08 02.55 PM
 * @version v 1.8   2009/11/10 10.29 AM
 * @version v 1.8.1 2009/11/19 03.17 PM
 * @version v 1.9   2009/12/01 11.41 PM
 * @version v 1.10.1  2010/07/01 03.18 PM
 * @version v 1.10.2  2010/12/20 02:10 PM Masud@Sysnova
 */
public class WEggGrading extends EggGrading implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	boolean commitok = true;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Line Counter				*/
	private int m_bomLine = 0;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WEggGrading.class);
	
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
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="KEgGrd"; // 18 Nov 09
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

	/**	List of A Qty quantities		*/
	private ArrayList<Textbox>		m_A_QtyList = new ArrayList<Textbox>();
	/**	List of B quantities		*/
	private ArrayList<Textbox>		m_B_QtyList = new ArrayList<Textbox>();
	/**	List of C quantities		*/
	private ArrayList<Textbox>		m_C_QtyList = new ArrayList<Textbox>();
	/**	List of Br quantities		*/
	private ArrayList<Textbox>		m_Br_QtyList = new ArrayList<Textbox>();
	/**	List of Cr quantities		*/
	private ArrayList<Textbox>		m_Cr_QtyList = new ArrayList<Textbox>();
	private String info="";
	
	
	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();

	int ad_warehouse_id=0;
	
	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Grid summaryLayout = GridFactory.newGridLayout(); //03 Nov 09
	Rows summaryRows = summaryLayout.newRows();//03 Nov 09
	
	Row productRow=null;
	Row productColRow=null;
	Row summaryRow=null; //03 Nov 09
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	KeyNamePair[] eggStoreKeyNamePair ; // 13 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 1.10.1 2010/07/01"; //01 July 10 03:19 PM
	String versionNo="v 1.10.2  2010/12/20"; //20 Dec 10  02:10 PM
	int M_Movement_ID=0; // 01 Sep 09
	
	boolean hasDateMap2=false;
	HashMap dateMap2=new HashMap();
	HashSet productIDList =new HashSet();
	HashSet attibuteSetInstanceIDList =new HashSet();
	/**	List of next date		*/
	private ArrayList<Timestamp> nextDateList = new ArrayList<Timestamp>();
	HashMap isMoveCreated=new HashMap();
	ArrayList movementIDList =new ArrayList();
	private HashMap summaryMap=new HashMap(); //14 Oct 09
	private Listbox locatorField1 = new Listbox();//08 Nov 09
	HashMap isInternalUseCreated=new HashMap();//09 Nov 09
	HashMap isInternalUse_Br_Created=new HashMap();//30 Nov 09
	HashMap isInternalUse_Cr_Created=new HashMap();//30 Nov 09
	int M_Inventory_ID=0; // 09 Nov 09
	ArrayList inventoryID_Br_List =new ArrayList(); // 30 Nov 09
	ArrayList inventoryID_Cr_List =new ArrayList(); // 30 Nov 09
	/////////////////////////////////////////////////////////////
	
	public WEggGrading()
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
			 //System.out.println("StatusID::"+StatusID);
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
	 *  @date 17 June 09
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");

		Caption caption = new Caption("Location Selection"); //17 June 09
		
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
		
		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField.getComponent(),2);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(),1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getShedLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel.rightAlign(),1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		//08 Nov 09
		//add move to locator
		Label locatorLabel1=new Label("LocatorTo:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorLabel1.rightAlign(),1);
		row1.appendCellChild(locatorField1,2);
		locatorField1.setEnabled(false);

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
		
		row1.appendCellChild(orgLabel.rightAlign(),1);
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
			}
		}
		//
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel.rightAlign(),1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getShedLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(),1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		//08 Nov 09
		//add move to locator
		Label locatorLabel1=new Label("LocatorTo:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorLabel1.rightAlign(),1);
		row1.appendCellChild(locatorField1,2);
		locatorField1.setEnabled(false);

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
		
		row1.appendCellChild(orgLabel.rightAlign(),1);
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
		row1.appendCellChild(wareHouseLabel.rightAlign(),1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getShedLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel.rightAlign(),1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		//08 Nov 09
		//add move to locator
		Label locatorLabel1=new Label("LocatorTo:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		eggStoreKeyNamePair=getEggStoreLocators(""+ad_warehouse_id);
		KeyNamePair[] keyNamePair1 = eggStoreKeyNamePair;
		locatorField1.removeAllItems();
		for (int i = 0; i < keyNamePair1.length; i++)
		{
			locatorField1.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
		}
		if(keyNamePair1!=null && keyNamePair1.length >1)
		{	
			locatorField1.setSelectedIndex(1);
		}
		locatorField1.renderAll();

		row1.appendCellChild(locatorLabel1.rightAlign(),1);
		row1.appendCellChild(locatorField1,2);
		locatorField1.setEnabled(false);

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
				   +" ORDER BY Value";	//17 June 09				
			
//		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses


	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 *  @date :23 June 09
	 */
	private KeyNamePair[] getEggStoreLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" AND value like '%-EggStore%'"
					+" ORDER BY Value";	//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getEggStoreLocators

	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 *  @date :23 June 09
	 */
	private KeyNamePair[] getShedLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" AND value like '%-Shed%'"
					+" ORDER BY Value";	//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getShedLocators

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		log.config(": " + m_product);
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_A_QtyList.clear();
		m_B_QtyList.clear();
		m_C_QtyList.clear();
		m_Br_QtyList.clear();
		m_Cr_QtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		//15 Sep 09
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		nextDateList.clear();// 20 June 09
		movementIDList.clear();// 21 June 09
		///////////////////////////////////
		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:50%; width:100%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:6%;top:91%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		//17 June 09
		Caption title = new Caption("Products In Location");//17 June 09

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
		productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		if(productList !=null && productList.size()>0)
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

			productColRow =productRows.newRow();
			
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");
			
			
			t=new Label("EggProdctnDate");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);

			t=new Label("Product");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("AttribFrom");
			productColRow.appendCellChild(t,4);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("AvlQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
		
			t=new Label("Qty:A");			
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("Qty:B");			
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
		
			t=new Label("Qty:C");			
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");

			t=new Label("Qty:Br");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("Qty:Cr");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");

			grpSelectProd.appendChild(productListPanel);
		//	productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.setStyle("height:250px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
				
				//11 Oct 09
				 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
				 if(m_AvlQty.signum()>-1)
				 {	 
					 total_AvlQty=total_AvlQty.add(m_AvlQty);
				 }
			}

			summaryRow =summaryRows.newRow();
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
			productListPanel.appendChild(summaryLayout);
			
			//productListPanel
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
		//01 July 10 qry optimized
		"SELECT"+ 
		//-- Product
		" s.M_Product_ID,max(p.Value),max(p.Name),"+  //1,2,3
		//-- Storage
		" sum(coalesce( s.qtyonhand ,0)) AS avlQty ,"+ //4  
		//-- Instance
		" s.M_AttributeSetInstance_ID,asi.description "+ //5,6
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" +
		//get filter by product category Egg
		" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000059)  "+
		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get data by organization and location
		" WHERE s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
		" group by "+ 
		" s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description "+ 
		" having sum(coalesce( s.qtyonhand ,0)) > 0  "+
		"");
		System.out.println("EggGrading sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
					line.add(rs.getString(6));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(4));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(5));      //=================line4[attrib set from id]
					data.add(line);
					
					//15 Sep 09
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(5);
					productIDList.add(""+productId);
					attibuteSetInstanceIDList.add(""+attributesetInstanceFromId);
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
		
		attributesetInstanceFrom=(String)productLine.get(2);
		availableQty=(String)productLine.get(3);
		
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

		// 15 Sep 09
		String movDate="";
		Timestamp nextMovDate=null;
		if(!hasDateMap2)
		{	
			dateMap2=new HashMap();
			dateMap2=getProductionInfoForGrowing();
			hasDateMap2=true;
		}
		else
		{
			//System.out.println("addDisplay-------ELSE-------hasDateMap2:"+hasDateMap2);
		}

		String key=M_Product_ID+"-"+attributesetInstanceFromId;
		if(dateMap2.containsKey(key))
		{
			Vector v=(Vector)dateMap2.get(key);
			if(v !=null && v.size()>0)
			{
				movDate=(String)v.get(0);
				nextMovDate=(Timestamp)v.get(1);
			}
			else
			{
				movDate="---";
			}
		}
		else
		{
			HashMap hm=getTransactionInfoForGrowing(""+M_Product_ID,attributesetInstanceFromId);
			if(hm.containsKey(key))
			{
				Vector v=(Vector)hm.get(key);
				movDate=(String)v.get(0);
				nextMovDate=(Timestamp)v.get(1);
			}
			else
			{
				movDate="---";
			}
		}
		nextDateList.add(nextMovDate);	
		Label datelabel = new Label(movDate);
		datelabel.setTooltiptext(""+nextMovDate);
		productRow.appendCellChild(datelabel,2);
		//add product Name

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,2);

		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setTooltiptext(attributesetInstanceFromId);
		productRow.appendCellChild(labelAttributesetInstanceFrom,4);
		
		m_attributesetInsFromList.add(attributesetInstanceFromId);
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);
		//add A qty 
		Textbox A_Qty = new Textbox();
		A_Qty.setWidth("70px");
		A_Qty.setValue("0");
		A_Qty.setEnabled(selected);
		productRow.appendCellChild(A_Qty,2);
		
		m_A_QtyList.add(A_Qty);
		//add B qty 
		Textbox B_Qty = new Textbox();
		B_Qty.setValue("0");
		B_Qty.setWidth("60px");
		B_Qty.setEnabled(selected);
		
		productRow.appendCellChild(B_Qty,2);
		m_B_QtyList.add(B_Qty);

		//add C qty
		Textbox C_Qty = new Textbox();
		C_Qty.setValue("0");
		C_Qty.setWidth("60px");
		C_Qty.setEnabled(selected);
		productRow.appendCellChild(C_Qty,2);
		m_C_QtyList.add(C_Qty);

		//add Br qty
		Textbox Br_Qty = new Textbox();
		Br_Qty.setValue("0");
		Br_Qty.setWidth("60px");
		Br_Qty.setEnabled(selected);
		productRow.appendCellChild(Br_Qty,2);
		m_Br_QtyList.add(Br_Qty);
		
		//add Cr qty 
		Textbox Cr_Qty = new Textbox();
		Cr_Qty.setValue("0");
		Cr_Qty.setWidth("60px");
		Cr_Qty.setEnabled(selected);
		productRow.appendCellChild(Cr_Qty,2);
		m_Cr_QtyList.add(Cr_Qty);
		
		//01 Aug 09
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
		}
		else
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
					//23 June 09
					KeyNamePair[] keyNamePair = getShedLocators(""+ad_warehouse_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					//08 Nov 09
					locatorField1.removeAllItems();
					eggStoreKeyNamePair=getEggStoreLocators(""+ad_warehouse_id);
					KeyNamePair[] keyNamePair1 = eggStoreKeyNamePair;
					locatorField1.removeAllItems();
					for (int i = 0; i < keyNamePair1.length; i++)
					{
						locatorField1.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
					}
					if(keyNamePair1!=null && keyNamePair1.length >1)
					{	
						locatorField1.setSelectedIndex(1);
					}
					locatorField1.renderAll();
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
			try 
			{
				//04 June 09
				String givenMovementList_msg="<b><font size=1>Confirm Egg Grading Qty.</font></b>";
				BigDecimal TotalQty=Env.ZERO;
				BigDecimal Total_B_Qty=Env.ZERO;
				BigDecimal Total_C_Qty=Env.ZERO;
				BigDecimal Total_Br_Qty=Env.ZERO;
				BigDecimal Total_A_Qty=Env.ZERO;
				BigDecimal Total_Cr_Qty=Env.ZERO;
				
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
						
						 //15 Sep 09
						 Timestamp nextMoveDate= (Timestamp)nextDateList.get(i);
							//20 May Muntasim
							String isPeriodOpen=isPeriodOpen(nextMoveDate);
							if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
							{
								isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
								FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
								isEntered=false;// 29 July 09
								return ;
							}

						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName();
						 
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

						MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
						String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						ListItem listitemLocator1 = locatorField1.getSelectedItem();
						Object locatorFieldvalue1 =null;
						Object locatorFieldName1 =null;
						KeyNamePair locatorFieldKeyNamePair1 = null;
						if (listitemLocator1 != null)
						{
							locatorFieldKeyNamePair1 = (KeyNamePair)listitemLocator1.getValue();
							locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
							locatorFieldName1=locatorFieldKeyNamePair1.getName();
						}	
						int M_LocatorTo_ID =0;
						if(locatorFieldvalue1 !=null)
						{	
							M_LocatorTo_ID = Integer.valueOf( locatorFieldvalue1+"").intValue();
						}
						if(M_LocatorTo_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select location for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
	
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td colspan=5>" +
									"	<table>" +
									"	<tr>" +
										"<td BGCOLOR='#87AFC7'><font size=1>ProdName:<br>"+productName+"</font></td>" +
										"<td BGCOLOR='#FFFF00'colspan=2><font size=1>Attrib:<br>"+mAttributeSetInstanceFromDesc+"</font></td>" +
										"<td BGCOLOR='#4E9258'><font size=1>AvlQty:<br>"+m_AvlQty+"</font></td>" +
										"<td BGCOLOR='#33ccff'><font size=1>LocTo:<br>"+locatorFieldName1+"</font></td>" +
										"</tr>" +
										"</table>" +
									"</td>" +
								"</tr>";

						// 23 June 09
						BigDecimal B_Qty=Env.ZERO;
						BigDecimal C_Qty=Env.ZERO;
						BigDecimal Br_Qty=Env.ZERO;
						BigDecimal Cr_Qty=Env.ZERO;
						BigDecimal A_Qty=Env.ZERO;
						try
						{
							B_Qty = new BigDecimal(((Textbox)m_B_QtyList.get(i)).getValue());
							if(!isIntegerValue(B_Qty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;
								return;
							}
							if(B_Qty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "B Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
							Total_B_Qty=Total_B_Qty.add(B_Qty);
							C_Qty = new BigDecimal(((Textbox)m_C_QtyList.get(i)).getValue());
							//05 Sep 09
							if(!isIntegerValue(C_Qty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;
								return;
							}
							if(C_Qty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "C Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
							Total_C_Qty=Total_C_Qty.add(C_Qty);
							
							Br_Qty = new BigDecimal(((Textbox)m_Br_QtyList.get(i)).getValue());
							//05 Sep 09
							if(!isIntegerValue(Br_Qty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;
								return;
							}
							if(Br_Qty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Br Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}

							Total_Br_Qty=Total_Br_Qty.add(Br_Qty);
							
							A_Qty = new BigDecimal(((Textbox)m_A_QtyList.get(i)).getValue());
							//05 Sep 09
							if(!isIntegerValue(A_Qty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;
								return;
							}
							if(A_Qty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "A Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
							Total_A_Qty=Total_A_Qty.add(A_Qty);
							Cr_Qty = new BigDecimal(((Textbox)m_Cr_QtyList.get(i)).getValue());
							//05 Sep 09
							if(!isIntegerValue(Cr_Qty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;
								return;
							}
							if(Cr_Qty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Cr Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
							Total_Cr_Qty=Total_Cr_Qty.add(Cr_Qty);
						}
						catch(Exception e1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;
							return;
						}
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr BGCOLOR='#C0C0C0'>" +
									"<td><font size=-2>Qty:A</font></td>" +
									"<td><font size=-2>Qty:B</font></td>" +
									"<td><font size=-2>Qty:C</font></td>" +
									"<td><font size=-2>Qty:Br</font></td>" +
									"<td><font size=-2>Qty:Cr</font></td>" +
								"</tr>";
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+A_Qty+"</font></td>" +
									"<td><font size=-2>"+B_Qty+"</font></td>" +
									"<td><font size=-2>"+C_Qty+"</font></td>" +
									"<td><font size=-2>"+Br_Qty+"</font></td>" +
									"<td><font size=-2>"+Cr_Qty+"</font></td>" +
								"</tr>";

						TotalQty=TotalQty.add(B_Qty);
						TotalQty=TotalQty.add(C_Qty);
						TotalQty=TotalQty.add(Br_Qty);
						TotalQty=TotalQty.add(A_Qty);
						TotalQty=TotalQty.add(Cr_Qty);
						
						//if (A+B+C+Br+Cr) > avlQty
						if(TotalQty.compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "(A+B+C+Br+Cr)Qty must be less than or equal avlQty ."+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
						//TotalQty> 0
						if(TotalQty.compareTo(Env.ZERO)<=0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Total Qty must be greater than Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
				    }
				}		
				//if no row selected		
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered=false;// 29 July 09
					return;
				}

				//11 Oct 09
				givenMovementList_msg=givenMovementList_msg+"" +
				"<tr BGCOLOR='#009933'>" +
					"<td><font size=-2>TotalQty:A</font></td>" +
					"<td><font size=-2>TotalQty:B</font></td>" +
					"<td><font size=-2>TotalQty:C</font></td>" +
					"<td><font size=-2>TotalQty:Br</font></td>" +
					"<td><font size=-2>TotalQty:Cr</font></td>" +
				"</tr>";

				givenMovementList_msg=givenMovementList_msg+"" +
				"<tr>" +
					"<td><font size=-2>"+Total_A_Qty+"</font></td>" +
					"<td><font size=-2>"+Total_B_Qty+"</font></td>" +
					"<td><font size=-2>"+Total_C_Qty+"</font></td>" +
					"<td><font size=-2>"+Total_Br_Qty+"</font></td>" +
					"<td><font size=-2>"+Total_Cr_Qty+"</font></td>" +
				"</tr>";
				
				 BigDecimal Total_egg=Env.ZERO;
				 Total_egg=Total_egg.add(Total_A_Qty);
				 Total_egg=Total_egg.add(Total_B_Qty);
				 Total_egg=Total_egg.add(Total_C_Qty);
				 Total_egg=Total_egg.add(Total_Br_Qty);
				 Total_egg=Total_egg.add(Total_Cr_Qty);
				 givenMovementList_msg=givenMovementList_msg+"" +
			 		"<tr>" +
			 			"<td ><font size=-2>GrantTotal:</font></td>" +
			 			"<td colspan=5><font size=-1><center>Egg:<b>"+Total_egg+"</center></b></font></td>" +
			 		"</tr>" +
			 		"";

				givenMovementList_msg="<table border='1'>"+givenMovementList_msg+"</table>";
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
													FDialog.info(m_WindowNo, form, info);
												} 
											}
											else{
												if(info !=null && !info.equals(""))
												{
													FDialog.error(m_WindowNo, form, "Rollbacked:",info);info="";												
												}	
											}
									//////////
												try
												{
													SessionManager.getAppDesktop().closeActiveWindow();
												}
												catch (Exception e3) 
												{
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
				////////////////////////////////my enable okk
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

				Textbox A_Qty = (Textbox)m_A_QtyList.get(i);
				A_Qty.setEnabled(selected);
				Textbox B_Qty = (Textbox)m_B_QtyList.get(i);
				B_Qty.setEnabled(selected);
				Textbox C_Qty = (Textbox)m_C_QtyList.get(i);
				C_Qty.setEnabled(selected);
				Textbox damagedQty = (Textbox)m_Br_QtyList.get(i);
				damagedQty.setEnabled(selected);
				Textbox Cr_Qty = (Textbox)m_Cr_QtyList.get(i);
				Cr_Qty.setEnabled(selected);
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
	
	//private boolean isSave=false; // 12 July 09
	private void cmd_save() throws Exception
	{
		//save_Move();
		save_Move1(); //31 Oct 10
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
			isEntered=false;// 29 July 09
			isSave=false;
			info=shortage_msg1;
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//get dated timestamp
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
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
			//  From Locator
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID=0;
			String locatorFieldName="";
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				locatorFieldName=locatorFieldKeyNamePair.getName();
			}
			if(locatorFieldvalue!=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			//  To Locator
			ListItem listitemLocator1 = locatorField1.getSelectedItem();
			Object locatorFieldvalue1 =null;
			Object locatorFieldName1 =null;
			KeyNamePair locatorFieldKeyNamePair1 = null;
			if (listitemLocator1 != null)
			{
				locatorFieldKeyNamePair1 = (KeyNamePair)listitemLocator1.getValue();
				locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
				locatorFieldName1=locatorFieldKeyNamePair1.getName();
			}	
			int M_LocatorTo_ID =0;
			if(locatorFieldvalue1 !=null)
			{	
				M_LocatorTo_ID = Integer.valueOf( locatorFieldvalue1+"").intValue();
			}
			
			MMovement mMovement =null;
			//MInventory mInventoryForInternalUse=null;
			MInventory mInventoryForInternalUse=null;
			//MInventory mInventoryForInternalUse=null;
			
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal Total_B_Qty=Env.ZERO;
			BigDecimal Total_C_Qty=Env.ZERO;
			BigDecimal Total_Br_Qty=Env.ZERO;
			BigDecimal Total_A_Qty=Env.ZERO;
			BigDecimal Total_Cr_Qty=Env.ZERO;
			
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
	
					BigDecimal B_Qty = new BigDecimal(((Textbox)m_B_QtyList.get(i)).getValue());
					Total_B_Qty=Total_B_Qty.add(B_Qty);
					
					BigDecimal C_Qty = new BigDecimal(((Textbox)m_C_QtyList.get(i)).getValue());
					Total_C_Qty=Total_C_Qty.add(C_Qty);
					
					BigDecimal Br_Qty = new BigDecimal(((Textbox)m_Br_QtyList.get(i)).getValue());
					Total_Br_Qty=Total_Br_Qty.add(Br_Qty);
					
					BigDecimal A_Qty = new BigDecimal(((Textbox)m_A_QtyList.get(i)).getValue());
					Total_A_Qty=Total_A_Qty.add(A_Qty);
					
					
					BigDecimal Cr_Qty = new BigDecimal(((Textbox)m_Cr_QtyList.get(i)).getValue());
					Total_Cr_Qty=Total_Cr_Qty.add(Cr_Qty);
	
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=TotalQty.add(B_Qty);
					TotalQty=TotalQty.add(C_Qty);
					TotalQty=TotalQty.add(A_Qty);
					TotalQty=TotalQty.add(Cr_Qty);
					TotalQty=TotalQty.add(Br_Qty);
					
					//if (A+B+C+Br+Cr) > avlQty
					if(TotalQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "(A+B+C+Br+Cr)Qty must be less than avlQty .["+product1+"]");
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
			isMoveCreated=new HashMap(); // 19 Nov 09
			//isInternalUseCreated=new HashMap(); // 19 Nov 09
			isInternalUse_Br_Created=new HashMap(); // 30 Nov 09
			isInternalUse_Cr_Created=new HashMap(); // 30 Nov 09
			//start saving
			//	for all product lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//15 Sep 09
					Timestamp nextMoveDate= (Timestamp)nextDateList.get(i);
					//insert product componenets
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					
					String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
					int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);

					BigDecimal A_Qty = new BigDecimal(((Textbox)m_A_QtyList.get(i)).getValue());
					BigDecimal B_Qty = new BigDecimal(((Textbox)m_B_QtyList.get(i)).getValue());
					BigDecimal C_Qty = new BigDecimal(((Textbox)m_C_QtyList.get(i)).getValue());
					
					BigDecimal Br_Qty = new BigDecimal(((Textbox)m_Br_QtyList.get(i)).getValue());
					BigDecimal Cr_Qty = new BigDecimal(((Textbox)m_Cr_QtyList.get(i)).getValue());
					
					// 19 Nov 09
					TotalQty=Env.ZERO;
					TotalQty=TotalQty.add(B_Qty);
					TotalQty=TotalQty.add(C_Qty);
					TotalQty=TotalQty.add(A_Qty);

					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

	
					String description="";
					int C_DocType_ID=0;
					String mMovemenDocumentNo="";
					if(TotalQty.compareTo(Env.ZERO)==1)
					{	
						 mMovement =null;
						 M_Movement_ID=0;
						 if(isMoveCreated.containsKey(nextMoveDate))
						 {
							 mMovement=(MMovement)isMoveCreated.get(nextMoveDate);
							 M_Movement_ID=mMovement.get_ID();
						 }
						 else
						 {
							now = new Timestamp(System.currentTimeMillis()); 
							description="Egg Sorting:Movement-"+now+"["+locatorFieldName+"]";
							mMovement = new MMovement (Env.getCtx(), 0, null);
							mMovement.setDescription(description);
							C_DocType_ID=1000022;//Material Movement
							mMovement.setC_DocType_ID(C_DocType_ID);
							mMovement.setApprovalAmt(Env.ZERO);
							mMovement.setAD_Org_ID(AD_Org_ID);
							mMovement.setMovementDate(nextMoveDate);
							boolean isSavemMovement=mMovement.save();
							if(!isSavemMovement)
							{
								System.out.println("Movement not saved");
							}
							else
							{
								mMovemenDocumentNo=mMovement.getDocumentNo();
								//01 Sep 09
								M_Movement_ID=mMovement.get_ID();
							}
							isMoveCreated.put(nextMoveDate, mMovement);
						 }
					}
					
					MMovementLine mMovementLine=null;
					String mMovementLineDescription="";
					String eggCategory="P";
					
					BigDecimal totalInternalUseQty=Env.ZERO;
					int M_AttributeSetInstanceTo_ID =0;
					for (int j = 0; j < 5; j++)
					{
						BigDecimal Qty=Env.ZERO;
						if(j==0)
						{
							Qty=A_Qty;
							eggCategory="A";
							mMovementLineDescription="Egg Category "+eggCategory;
							if(Qty.compareTo(Env.ZERO)==1)
							{	
								M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdByEggCategory(M_Product_ID,i,eggCategory);
							}
						}
						if(j==1)
						{
							Qty=B_Qty;
							eggCategory="B";
							mMovementLineDescription="Egg Category "+eggCategory;
							if(Qty.compareTo(Env.ZERO)==1)
							{	
								M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdByEggCategory(M_Product_ID,i,eggCategory);
							}
						}
						if(j==2)
						{
							Qty=C_Qty;
							eggCategory="C";
							mMovementLineDescription="Egg Category "+eggCategory;
							if(Qty.compareTo(Env.ZERO)==1)
							{	
								M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdByEggCategory(M_Product_ID,i,eggCategory);
							}
						}
//						if(j==3)
//						{
//						}
//						if(j==4)
//						{
//						}

						//if(Qty.compareTo(Env.ZERO)==1) // 09 Nov 09
						if(Qty.compareTo(Env.ZERO)==1 && j<3 ) // 09 Nov 09
						{	
							mMovementLine=new MMovementLine(mMovement);
							mMovementLine.setM_Product_ID(M_Product_ID);
							mMovementLine.setM_Locator_ID(M_Locator_ID);
							mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
							mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
							mMovementLine.setMovementQty(Qty);
							mMovementLine.setAD_Org_ID(AD_Org_ID);
							mMovementLine.setDescription(mMovementLineDescription);
							boolean isSavemMovementLine=mMovementLine.save();
							if(!isSavemMovementLine)
							{
								System.out.println("MovementLine not saved");
							}
						}//Qty.compareTo(Env.ZERO) ends
					}//for loop j ends
					// 09 Nov 09
					
					//01 Dec 09
					if(Br_Qty.compareTo(Env.ZERO)==1)
					{
						mInventoryForInternalUse =null;
						M_Inventory_ID=0;
						 //01 Dec 09
						 if(isInternalUse_Br_Created.containsKey(nextMoveDate))
						 {
							 mInventoryForInternalUse=(MInventory)isInternalUse_Br_Created.get(nextMoveDate);
							 M_Inventory_ID=mInventoryForInternalUse.get_ID();
						 }
						 else
						 {
							now = new Timestamp(System.currentTimeMillis());
							mInventoryForInternalUse=null;
							mInventoryForInternalUse=new MInventory(Env.getCtx(), 0, null);
							if(mMovement !=null)
							{
								description="BrokenEgg Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
							}
							else
							{
								description="BrokenEgg Internal use-"+now;
							}
							
							mInventoryForInternalUse.setDescription(description);
							//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
							C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18

							mInventoryForInternalUse.setC_DocType_ID(C_DocType_ID);
							mInventoryForInternalUse.setM_Warehouse_ID(M_Warehouse_ID);
							mInventoryForInternalUse.setApprovalAmt(Env.ZERO);
							mInventoryForInternalUse.setAD_Org_ID(AD_Org_ID);
							mInventoryForInternalUse.setMovementDate(nextMoveDate);//added 12 jan
							
							boolean isSaveInternalUse_Inventory=mInventoryForInternalUse.save();
							if(!isSaveInternalUse_Inventory)
							{
								System.out.println("InternalUse (BrokenEgg)Inventory not saved");
							}
							isInternalUse_Br_Created.put(nextMoveDate, mInventoryForInternalUse);
						 }//isInternalUseCreated.containsKey(nextMoveDate)) else end
						 
						MInventoryLine mInventoryLine=null;
						int C_Charge_ID=0;
						boolean isSaveInternalUse_InventoryLine=false;
						String InventoryType="C";
						description="Broken ";
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine=new MInventoryLine(mInventoryForInternalUse,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
						C_Charge_ID=1000168; //C_Charge_ID for Broken Egg
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						mInventoryLine.setQtyInternalUse(Br_Qty);
						InventoryType="C";  //totalInternalUseQty
						mInventoryLine.setInventoryType(InventoryType);
						mInventoryLine.setDescription(description);
						mInventoryLine.setAD_Org_ID(AD_Org_ID);
						isSaveInternalUse_InventoryLine=mInventoryLine.save();
						if(!isSaveInternalUse_InventoryLine)
						{
							System.out.println("InternalUse(Broken) InventoryLine not saved");
						}
					}//if(Br_Qty.compareTo(Env.ZERO)==1) end
					//01 Dec 09
					if(Cr_Qty.compareTo(Env.ZERO)==1)
					{
						mInventoryForInternalUse =null;
						M_Inventory_ID=0;
						 
						 if(isInternalUse_Cr_Created.containsKey(nextMoveDate))
						 {
							 mInventoryForInternalUse=(MInventory)isInternalUse_Cr_Created.get(nextMoveDate);
							 M_Inventory_ID=mInventoryForInternalUse.get_ID();
						 }
						 else
						 {
							now = new Timestamp(System.currentTimeMillis());
							mInventoryForInternalUse=null;
							mInventoryForInternalUse=new MInventory(Env.getCtx(), 0, null);
							if(mMovement !=null)
							{
								description="CrackedEgg Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
							}
							else
							{
								description="CrackedEgg Internal use-"+now;
							}
							
							mInventoryForInternalUse.setDescription(description);
							//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
							C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
							mInventoryForInternalUse.setC_DocType_ID(C_DocType_ID);
							mInventoryForInternalUse.setM_Warehouse_ID(M_Warehouse_ID);
							mInventoryForInternalUse.setApprovalAmt(Env.ZERO);
							mInventoryForInternalUse.setAD_Org_ID(AD_Org_ID);
							mInventoryForInternalUse.setMovementDate(nextMoveDate);//added 12 jan
							
							boolean isSaveInternalUse_Inventory=mInventoryForInternalUse.save();
							if(!isSaveInternalUse_Inventory)
							{
								System.out.println("InternalUse (CrackedEgg)Inventory not saved");
							}
							isInternalUse_Cr_Created.put(nextMoveDate, mInventoryForInternalUse);
						 }//isInternalUseCreated.containsKey(nextMoveDate)) else end
						 
						MInventoryLine mInventoryLine=null;
						int C_Charge_ID=0;
						boolean isSaveInternalUse_InventoryLine=false;
						String InventoryType="C";
						description="Cracked ";
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine=new MInventoryLine(mInventoryForInternalUse,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
						C_Charge_ID=1000096; //C_Charge_ID for Cracked Egg
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						mInventoryLine.setQtyInternalUse(Cr_Qty);
						InventoryType="C";  //totalInternalUseQty
						mInventoryLine.setInventoryType(InventoryType);
						mInventoryLine.setDescription(description);
						mInventoryLine.setAD_Org_ID(AD_Org_ID);
						isSaveInternalUse_InventoryLine=mInventoryLine.save();
						if(!isSaveInternalUse_InventoryLine)
						{
							System.out.println("InternalUse(CrackedEgg) InventoryLine not saved");
						}
					}//if(Cr_Qty.compareTo(Env.ZERO)==1) end
				}	//	line selected
			}	//	m_selectionList.size() for loop end

			// 01 July 10
			try 
			{
				trx.commit(true);
			} catch (IllegalStateException e1) 
			{
				System.out.println("illegalexcep::"+e1.getMessage());
				e1.printStackTrace();
				trx.rollback();
			} 
			catch (SQLException e1) 
			{
				System.out.println("sqlexcep::"+e1.getMessage());
				e1.printStackTrace();
				trx.rollback();
			}catch (Exception e1) 
			{
				System.out.println("excep::"+e1.getMessage());
				trx.rollback();
			}catch(Error err)
			{
				System.out.println("err"+err.getMessage());
				trx.rollback();
			}

		    //start processes
			System.out.println("EggGrading run process 1 start");
			
			Set entries = isMoveCreated.entrySet();
		    Iterator it = entries.iterator();
		    while (it.hasNext()) 
		    {
		      Map.Entry entry = (Map.Entry) it.next();
		      mMovement=null;
		      mMovement=(MMovement)entry.getValue();
		      int M_Movement_ID=mMovement.getM_Movement_ID();
				if(isLineCreated(M_Movement_ID))
				{	
					movementIDList.add(""+M_Movement_ID);
				}
				else
				{
					System.out.println("Error :Movement Not Saved M_Movement_ID::"+M_Movement_ID); // 19 Nov 09
					info=info+"Error :Movement["+M_Movement_ID+"] Not Saved\n";
					isSave=false;
					movementIDList.clear();
				}
		    }
		    for(int k=0; k< movementIDList.size() ; k++)	
			{	
				int M_Movement_ID=0;
				String movementID_str=(String)movementIDList.get(k);
				M_Movement_ID=Integer.parseInt(movementID_str);
				//08 Nov 09
				mMovement=null;
				try
				{
			      	trx=null;
					trx = Trx.get(Trx.createTrxName(trxName), true);//01 Dec 09
					mMovement = new MMovement (Env.getCtx(), M_Movement_ID, trx.getTrxName());//01 Dec 09
					//mMovement = new MMovement (Env.getCtx(), M_Movement_ID, null);
					System.out.println("EggGrading[movId:"+M_Movement_ID+"] run process start");
					//String status = mMovement.completeIt();  // 01 July 10 blocked
					//mMovement.setDocStatus(status);  // 01 July 10 blocked
					mMovement.setDocAction(MMovement.DOCACTION_Complete); // 01 July 10
					boolean isProcessed=mMovement.processIt(MMovement.DOCACTION_Complete);// 01 July 10
					boolean isMovementSave=false;
					isMovementSave=mMovement.save();	
					if(isMovementSave)
					{
						trx.commit(true);// 01 July 10
						String status=mMovement.getDocStatus();// 01 July 10
						if(status !=null && status.equals("CO"))
						{	
							info=info+"MovementRef:"+mMovement.getDocumentNo()+" ["+status+"]\n";
						}
						else
						{
							info=info+"MovementRef:"+mMovement.getDocumentNo()+" [<font color=red>"+status+"</font>]\n";
						}
					}
					//trx.commit();//01 Dec 09  // 01 July 10 blocked
					//trx.close();//01 Dec 09  // 01 July 10 blocked
					
				}
				catch(Exception e)
				{
					System.out.println("Excep:"+e.getMessage());
					trx.rollback();// 01 July 10
				}
				finally
				{
					trx.close();// 01 July 10
				}
			}
			//01 Dec 09
			Set entries1 = isInternalUse_Br_Created.entrySet();
		    Iterator it1 = entries1.iterator();
		    while (it1.hasNext()) 
		    {
		      Map.Entry entry = (Map.Entry) it1.next();
		      mInventoryForInternalUse=(MInventory)entry.getValue();
		      int M_Inventory_ID=mInventoryForInternalUse.getM_Inventory_ID();
				if(isLineCreated(M_Inventory_ID))
				{	
					inventoryID_Br_List.add(""+M_Inventory_ID);
				}
				else
				{
					info=info+"Error :Broken InternalUse["+M_Inventory_ID+"] Not Saved\n";
					isSave=false;
					inventoryID_Br_List.clear();
				}
		    }
		    for(int k=0; k< inventoryID_Br_List.size() ; k++)	
			{	
				int M_Inventory_ID=0;
				String inventoryID_str=(String)inventoryID_Br_List.get(k);
				M_Inventory_ID=Integer.parseInt(inventoryID_str);
				mInventoryForInternalUse=null;
				//mInventoryForInternalUse = new MInventory (Env.getCtx(), M_Inventory_ID, null);
				try
				{
			      	trx=null;
					trx = Trx.get(Trx.createTrxName(trxName), true);//01 Dec 09
					mInventoryForInternalUse = new MInventory (Env.getCtx(), M_Inventory_ID, trx.getTrxName());//01 Dec 09
					//String status = mInventoryForInternalUse.completeIt(); // 01 July 10 blocked
					//mInventoryForInternalUse.setDocStatus(status);// 01 July 10 blocked
					mInventoryForInternalUse.setDocAction(MInventory.DOCACTION_Complete); // 01 July 10
					boolean isProcessed=mInventoryForInternalUse.processIt(MInventory.DOCACTION_Complete);// 01 July 10

					boolean isinventorySave=false;
					isinventorySave=mInventoryForInternalUse.save();	
					if(isinventorySave)
					{
						trx.commit(true);// 01 July 10
						String status=mInventoryForInternalUse.getDocStatus();// 01 July 10
						if(status !=null && status.equals("CO"))
						{	
							info=info+"BrokenEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" ["+status+"]\n";
						}
						else
						{
							info=info+"BrokenEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" [<font color=red>"+status+"</font>]\n";
						}
					}
	//				trx.commit();//01 Dec 09 // 01 July 10 blocked
	//				trx.close();//01 Dec 09 // 01 July 10 blocked
				}
				catch(Exception e)
				{
					System.out.println("Excep:"+e.getMessage());
					trx.rollback();// 01 July 10
				}
				finally
				{
					trx.close();// 01 July 10
				}
			}
			//01 Dec 09
			entries1 = isInternalUse_Cr_Created.entrySet();
		    it1 = entries1.iterator();
		    while (it1.hasNext()) 
		    {
		      Map.Entry entry = (Map.Entry) it1.next();
		      mInventoryForInternalUse=(MInventory)entry.getValue();
		      int M_Inventory_ID=mInventoryForInternalUse.getM_Inventory_ID();
				if(isLineCreated(M_Inventory_ID))
				{	
					inventoryID_Cr_List.add(""+M_Inventory_ID);
				}
				else
				{
					info=info+"Error :Cracked InternalUse["+M_Inventory_ID+"] Not Saved\n";
					isSave=false;
					inventoryID_Br_List.clear();
				}
		    }
		    for(int k=0; k< inventoryID_Cr_List.size() ; k++)	
			{	
				int M_Inventory_ID=0;
				String inventoryID_str=(String)inventoryID_Cr_List.get(k);
				M_Inventory_ID=Integer.parseInt(inventoryID_str);
				mInventoryForInternalUse=null;
				//mInventoryForInternalUse = new MInventory (Env.getCtx(), M_Inventory_ID, null);
				try
				{
			      	trx=null;
					trx = Trx.get(Trx.createTrxName(trxName), true);//01 Dec 09
					mInventoryForInternalUse = new MInventory (Env.getCtx(), M_Inventory_ID, trx.getTrxName());//01 Dec 09
					//String status = mInventoryForInternalUse.completeIt(); // 01 July 10 blocked
					//mInventoryForInternalUse.setDocStatus(status);  // 01 July 10 blocked
					mInventoryForInternalUse.setDocAction(MInventory.DOCACTION_Complete); // 01 July 10
					boolean isProcessed=mInventoryForInternalUse.processIt(MInventory.DOCACTION_Complete);// 01 July 10
	
					boolean isinventorySave=false;
					isinventorySave=mInventoryForInternalUse.save();	
					if(isinventorySave)
					{
						trx.commit(true);// 01 July 10
						String status=mInventoryForInternalUse.getDocStatus();// 01 July 10
						if(status !=null && status.equals("CO"))
						{	
							info=info+"CrackedEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" ["+status+"]\n";
						}
						else
						{
							info=info+"CrackedEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" [<font color=red>"+status+"</font>]\n";
						}
					}
					//trx.commit();//01 Dec 09  // 01 July 10 blocked
					//trx.close();//01 Dec 09   // 01 July 10 blocked
				}
				catch(Exception e)
				{
					System.out.println("Excep:"+e.getMessage());
					trx.rollback();// 01 July 10
				}
				finally
				{
					trx.close();// 01 July 10
				}
			}

			System.out.println("run process 1 end\n\n\n\n\n\n======================================");
			isSave=true;
		}//isInsufficient else end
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
	
	private void save_Move1() throws Exception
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
			isEntered=false;// 29 July 09
			isSave=false;
			info=shortage_msg1;
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//get dated timestamp
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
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
			//  From Locator
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID=0;
			String locatorFieldName="";
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				locatorFieldName=locatorFieldKeyNamePair.getName();
			}
			if(locatorFieldvalue!=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			//  To Locator
			ListItem listitemLocator1 = locatorField1.getSelectedItem();
			Object locatorFieldvalue1 =null;
			Object locatorFieldName1 =null;
			KeyNamePair locatorFieldKeyNamePair1 = null;
			if (listitemLocator1 != null)
			{
				locatorFieldKeyNamePair1 = (KeyNamePair)listitemLocator1.getValue();
				locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
				locatorFieldName1=locatorFieldKeyNamePair1.getName();
			}	
			int M_LocatorTo_ID =0;
			if(locatorFieldvalue1 !=null)
			{	
				M_LocatorTo_ID = Integer.valueOf( locatorFieldvalue1+"").intValue();
			}
			
			MMovement mMovement =null;
			MInventory mInventoryForInternalUse=null;
			
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal Total_B_Qty=Env.ZERO;
			BigDecimal Total_C_Qty=Env.ZERO;
			BigDecimal Total_Br_Qty=Env.ZERO;
			BigDecimal Total_A_Qty=Env.ZERO;
			BigDecimal Total_Cr_Qty=Env.ZERO;
			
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
	
					BigDecimal B_Qty = new BigDecimal(((Textbox)m_B_QtyList.get(i)).getValue());
					Total_B_Qty=Total_B_Qty.add(B_Qty);
					
					BigDecimal C_Qty = new BigDecimal(((Textbox)m_C_QtyList.get(i)).getValue());
					Total_C_Qty=Total_C_Qty.add(C_Qty);
					
					BigDecimal Br_Qty = new BigDecimal(((Textbox)m_Br_QtyList.get(i)).getValue());
					Total_Br_Qty=Total_Br_Qty.add(Br_Qty);
					
					BigDecimal A_Qty = new BigDecimal(((Textbox)m_A_QtyList.get(i)).getValue());
					Total_A_Qty=Total_A_Qty.add(A_Qty);
					
					
					BigDecimal Cr_Qty = new BigDecimal(((Textbox)m_Cr_QtyList.get(i)).getValue());
					Total_Cr_Qty=Total_Cr_Qty.add(Cr_Qty);
	
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=TotalQty.add(B_Qty);
					TotalQty=TotalQty.add(C_Qty);
					TotalQty=TotalQty.add(A_Qty);
					TotalQty=TotalQty.add(Cr_Qty);
					TotalQty=TotalQty.add(Br_Qty);
					
					//if (A+B+C+Br+Cr) > avlQty
					if(TotalQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "(A+B+C+Br+Cr)Qty must be less than avlQty .["+product1+"]");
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
			isMoveCreated=new HashMap(); // 19 Nov 09
			//isInternalUseCreated=new HashMap(); // 19 Nov 09
			isInternalUse_Br_Created=new HashMap(); // 30 Nov 09
			isInternalUse_Cr_Created=new HashMap(); // 30 Nov 09
			//start saving
			//Savepoint sp1=null;
			//int savepoint_count=0;
			try
			{
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WEggGrading.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());
		      	trx.start(); //trx.getConnection().setAutoCommit(false);
				System.out.println("IsTransaction Active: "+trx.isActive());
			  if(trx.isActive())
			  {	
				set_TrxName(trx.getTrxName());	     
				//	for all product lines
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						//15 Sep 09
						Timestamp nextMoveDate= (Timestamp)nextDateList.get(i);
						//insert product componenets
						int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
						//19 Oct 10
						MProduct eggProduct = new MProduct(Env.getCtx(),M_Product_ID,get_TrxName());
						String eggValue=eggProduct.getValue();
						int loop_counter=3;
						if(eggValue.startsWith("3") && eggValue.endsWith("777"))
						{
							loop_counter=4;
						}
						
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
	
						BigDecimal A_Qty = new BigDecimal(((Textbox)m_A_QtyList.get(i)).getValue());
						BigDecimal B_Qty = new BigDecimal(((Textbox)m_B_QtyList.get(i)).getValue());
						BigDecimal C_Qty = new BigDecimal(((Textbox)m_C_QtyList.get(i)).getValue());
						
						BigDecimal Br_Qty = new BigDecimal(((Textbox)m_Br_QtyList.get(i)).getValue());
						BigDecimal Cr_Qty = new BigDecimal(((Textbox)m_Cr_QtyList.get(i)).getValue());
						
						// 19 Nov 09
						TotalQty=Env.ZERO;
						TotalQty=TotalQty.add(B_Qty);
						TotalQty=TotalQty.add(C_Qty);
						TotalQty=TotalQty.add(A_Qty);
						if(loop_counter==4)
							TotalQty=TotalQty.add(Cr_Qty);
	
						
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
		
						String description="";
						int C_DocType_ID=0;
						String mMovemenDocumentNo="";
						if(TotalQty.compareTo(Env.ZERO)==1)
						{	
							 mMovement =null;
							 M_Movement_ID=0;
							 if(isMoveCreated.containsKey(nextMoveDate))
							 {
								 mMovement=(MMovement)isMoveCreated.get(nextMoveDate);
								 M_Movement_ID=mMovement.get_ID();
							 }
							 else
							 {
								now = new Timestamp(System.currentTimeMillis()); 
								description="Egg Sorting:Movement-"+now+"["+locatorFieldName+"]";
								//mMovement = new MMovement (Env.getCtx(), 0, null);
								mMovement = new MMovement (Env.getCtx(), 0, get_TrxName()); // 31 Oct 10
								mMovement.setDescription(description);
								C_DocType_ID=1000022;//Material Movement
								mMovement.setC_DocType_ID(C_DocType_ID);
								mMovement.setApprovalAmt(Env.ZERO);
								mMovement.setAD_Org_ID(AD_Org_ID);
								mMovement.setMovementDate(nextMoveDate);
								boolean isSavemMovement=mMovement.save();
								if(!isSavemMovement)
								{
									System.out.println("Movement not saved");
									commitok = false;
								}
								else
								{
									mMovemenDocumentNo=mMovement.getDocumentNo();
									//01 Sep 09
									M_Movement_ID=mMovement.get_ID();
								}
								isMoveCreated.put(nextMoveDate, mMovement);
							 }
						}
						
						MMovementLine mMovementLine=null;
						String mMovementLineDescription="";
						String eggCategory="P";
						
						BigDecimal totalInternalUseQty=Env.ZERO;
						int M_AttributeSetInstanceTo_ID =0;
						for (int j = 0; j < 5; j++)
						{
							BigDecimal Qty=Env.ZERO;
							if(j==0)
							{
								Qty=A_Qty;
								eggCategory="A";
								mMovementLineDescription="Egg Category "+eggCategory;
								if(Qty.compareTo(Env.ZERO)==1)
								{	
									M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdByEggCategory(M_Product_ID,i,eggCategory);
								}
							}
							if(j==1)
							{
								Qty=B_Qty;
								eggCategory="B";
								mMovementLineDescription="Egg Category "+eggCategory;
								if(Qty.compareTo(Env.ZERO)==1)
								{	
									M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdByEggCategory(M_Product_ID,i,eggCategory);
								}
							}
							if(j==2)
							{
								Qty=C_Qty;
								eggCategory="C";
								mMovementLineDescription="Egg Category "+eggCategory;
								if(Qty.compareTo(Env.ZERO)==1)
								{	
									M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdByEggCategory(M_Product_ID,i,eggCategory);
								}
							}
	//						if(j==3)
	//						{
	//						}
							// Incase of Commercial Egg, Crack egg will not treated as Internal Use, 
							if(j==4 && loop_counter==4) // 19 Oct 10 // 
							{
								System.out.println("loopCounter:"+loop_counter);
								//Crack Eggs will be saved as Crack in attributeset not as Internal use for commercial egggs which product value is 3xxx777
								Qty=Cr_Qty;
								eggCategory="Cr";
								mMovementLineDescription="Egg Category "+eggCategory;
								if(Qty.compareTo(Env.ZERO)==1)
								{	
									M_AttributeSetInstanceTo_ID =getAttribSetInstanceToIdByEggCategory(M_Product_ID,i,eggCategory);
								}
							}
	
							//if(Qty.compareTo(Env.ZERO)==1) // 09 Nov 09
							//if(Qty.compareTo(Env.ZERO)==1 && j<3) // 09 Nov 09
							//if(Qty.compareTo(Env.ZERO)==1 && j<loop_counter) // 19 Oct 10
							if(Qty.compareTo(Env.ZERO)==1 && j<=loop_counter) // 01 Nov 10
							{	
								mMovementLine=new MMovementLine(mMovement);
								mMovementLine.setM_Product_ID(M_Product_ID);
								mMovementLine.setM_Locator_ID(M_Locator_ID);
								mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
								mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
								mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
								mMovementLine.setMovementQty(Qty);
								mMovementLine.setAD_Org_ID(AD_Org_ID);
								mMovementLine.setDescription(mMovementLineDescription);
								boolean isSavemMovementLine=mMovementLine.save();
								if(!isSavemMovementLine)
								{
									System.out.println("MovementLine not saved");
									commitok = false;
								}
							}//Qty.compareTo(Env.ZERO) ends
						}//for loop j ends
						// 09 Nov 09
						
						//01 Dec 09
						if(Br_Qty.compareTo(Env.ZERO)==1)
						{
							mInventoryForInternalUse =null;
							M_Inventory_ID=0;
							 //01 Dec 09
							 if(isInternalUse_Br_Created.containsKey(nextMoveDate))
							 {
								 mInventoryForInternalUse=(MInventory)isInternalUse_Br_Created.get(nextMoveDate);
								 M_Inventory_ID=mInventoryForInternalUse.get_ID();
							 }
							 else
							 {
								now = new Timestamp(System.currentTimeMillis());
								mInventoryForInternalUse=null;
								//mInventoryForInternalUse=new MInventory(Env.getCtx(), 0, null);
								mInventoryForInternalUse=new MInventory(Env.getCtx(), 0, get_TrxName()); // 31 Oct 10
								if(mMovement !=null)
								{
									description="BrokenEgg Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
								}
								else
								{
									description="BrokenEgg Internal use-"+now;
								}
								
								mInventoryForInternalUse.setDescription(description);
								//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
								C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18

								mInventoryForInternalUse.setC_DocType_ID(C_DocType_ID);
								mInventoryForInternalUse.setM_Warehouse_ID(M_Warehouse_ID);
								mInventoryForInternalUse.setApprovalAmt(Env.ZERO);
								mInventoryForInternalUse.setAD_Org_ID(AD_Org_ID);
								mInventoryForInternalUse.setMovementDate(nextMoveDate);//added 12 jan
								
								boolean isSaveInternalUse_Inventory=mInventoryForInternalUse.save();
								if(!isSaveInternalUse_Inventory)
								{
									System.out.println("InternalUse (BrokenEgg)Inventory not saved");
									commitok = false;
								}
								isInternalUse_Br_Created.put(nextMoveDate, mInventoryForInternalUse);
							 }//isInternalUseCreated.containsKey(nextMoveDate)) else end
							 
							MInventoryLine mInventoryLine=null;
							int C_Charge_ID=0;
							boolean isSaveInternalUse_InventoryLine=false;
							String InventoryType="C";
							description="Broken ";
							//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
							mInventoryLine=new MInventoryLine(mInventoryForInternalUse,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
							C_Charge_ID=1000168; //C_Charge_ID for Broken Egg
							mInventoryLine.setC_Charge_ID(C_Charge_ID);
							mInventoryLine.setQtyInternalUse(Br_Qty);
							InventoryType="C";  //totalInternalUseQty
							mInventoryLine.setInventoryType(InventoryType);
							mInventoryLine.setDescription(description);
							mInventoryLine.setAD_Org_ID(AD_Org_ID);
							isSaveInternalUse_InventoryLine=mInventoryLine.save();
							if(!isSaveInternalUse_InventoryLine)
							{
								System.out.println("InternalUse(Broken) InventoryLine not saved");
								commitok = false;
							}
						}//if(Br_Qty.compareTo(Env.ZERO)==1) end
						//01 Dec 09
						//if(Cr_Qty.compareTo(Env.ZERO)==1)
						if(Cr_Qty.compareTo(Env.ZERO)==1 && loop_counter !=4) // 19 Oct 10
						{
							mInventoryForInternalUse =null;
							M_Inventory_ID=0;
							 
							 if(isInternalUse_Cr_Created.containsKey(nextMoveDate))
							 {
								 mInventoryForInternalUse=(MInventory)isInternalUse_Cr_Created.get(nextMoveDate);
								 M_Inventory_ID=mInventoryForInternalUse.get_ID();
							 }
							 else
							 {
								now = new Timestamp(System.currentTimeMillis());
								mInventoryForInternalUse=null;
								//mInventoryForInternalUse=new MInventory(Env.getCtx(), 0, null);
								mInventoryForInternalUse=new MInventory(Env.getCtx(), 0, get_TrxName()); // 31 Oct 10
								if(mMovement !=null)
								{
									description="CrackedEgg Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
								}
								else
								{
									description="CrackedEgg Internal use-"+now;
								}
								
								mInventoryForInternalUse.setDescription(description);
								//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
								C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18

								mInventoryForInternalUse.setC_DocType_ID(C_DocType_ID);
								mInventoryForInternalUse.setM_Warehouse_ID(M_Warehouse_ID);
								mInventoryForInternalUse.setApprovalAmt(Env.ZERO);
								mInventoryForInternalUse.setAD_Org_ID(AD_Org_ID);
								mInventoryForInternalUse.setMovementDate(nextMoveDate);//added 12 jan
								
								boolean isSaveInternalUse_Inventory=mInventoryForInternalUse.save();
								if(!isSaveInternalUse_Inventory)
								{
									System.out.println("InternalUse (CrackedEgg)Inventory not saved");
									commitok = false;
								}
								isInternalUse_Cr_Created.put(nextMoveDate, mInventoryForInternalUse);
							 }//isInternalUseCreated.containsKey(nextMoveDate)) else end
							 
							MInventoryLine mInventoryLine=null;
							int C_Charge_ID=0;
							boolean isSaveInternalUse_InventoryLine=false;
							String InventoryType="C";
							description="Cracked ";
							//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
							mInventoryLine=new MInventoryLine(mInventoryForInternalUse,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
							C_Charge_ID=1000096; //C_Charge_ID for Cracked Egg
							mInventoryLine.setC_Charge_ID(C_Charge_ID);
							mInventoryLine.setQtyInternalUse(Cr_Qty);
							InventoryType="C";  //totalInternalUseQty
							mInventoryLine.setInventoryType(InventoryType);
							mInventoryLine.setDescription(description);
							mInventoryLine.setAD_Org_ID(AD_Org_ID);
							isSaveInternalUse_InventoryLine=mInventoryLine.save();
							if(!isSaveInternalUse_InventoryLine)
							{
								System.out.println("InternalUse(CrackedEgg) InventoryLine not saved");
								commitok = false;
							}
						}//if(Cr_Qty.compareTo(Env.ZERO)==1) end
					}	//	line selected
				}	//	m_selectionList.size() for loop end
	
			    //start processes
				System.out.println("EggGrading run process 1 start");
				
				////////////////////////////////////////////////////////////////////////////////////////////////////////////
				Set entries = isMoveCreated.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      mMovement=null;
			      mMovement=(MMovement)entry.getValue();
					mMovement.setDocAction(MMovement.DOCACTION_Complete); // 01 July 10
					boolean isProcessed=mMovement.processIt(MMovement.DOCACTION_Complete);// 01 July 10
					boolean isMovementSave=false;
					isMovementSave=mMovement.save();	
					if(isMovementSave)
					{
						String status=mMovement.getDocStatus();// 01 July 10
						if(status !=null && status.equals("CO"))
						{	
							info=info+"MovementRef:"+mMovement.getDocumentNo()+" ["+status+"]\n";
						}
						else
						{
							info=info+"MovementRef:"+mMovement.getDocumentNo()+" [<font color=red>"+status+"</font>]\n";
							commitok = false;
						}
					}
					else commitok = false;
			    }
				//01 Dec 09
				Set entries1 = isInternalUse_Br_Created.entrySet();
			    Iterator it1 = entries1.iterator();
			    while (it1.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it1.next();
			      mInventoryForInternalUse=(MInventory)entry.getValue();
					mInventoryForInternalUse.setDocAction(MInventory.DOCACTION_Complete); // 01 July 10
					boolean isProcessed=mInventoryForInternalUse.processIt(MInventory.DOCACTION_Complete);// 01 July 10
					boolean isinventorySave=false;
					isinventorySave=mInventoryForInternalUse.save();	
					if(isinventorySave)
					{
						String status=mInventoryForInternalUse.getDocStatus();// 01 July 10
						if(status !=null && status.equals("CO"))
						{	
							info=info+"BrokenEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" ["+status+"]\n";
						}
						else
						{
							info=info+"BrokenEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" [<font color=red>"+status+"</font>]\n";
							commitok = false;
						}
					}
					else commitok = false;
			    }
				entries1 = isInternalUse_Cr_Created.entrySet();
			    it1 = entries1.iterator();
			    while (it1.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it1.next();
			      mInventoryForInternalUse=(MInventory)entry.getValue();
					mInventoryForInternalUse.setDocAction(MInventory.DOCACTION_Complete); // 01 July 10
					boolean isProcessed=mInventoryForInternalUse.processIt(MInventory.DOCACTION_Complete);// 01 July 10
					boolean isinventorySave=false;
					isinventorySave=mInventoryForInternalUse.save();	
					if(isinventorySave)
					{
						String status=mInventoryForInternalUse.getDocStatus();// 01 July 10
						if(status !=null && status.equals("CO"))
						{	
							info=info+"CrackedEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" ["+status+"]\n";
						}
						else
						{
							info=info+"CrackedEgg InternalUse Doc No:"+mInventoryForInternalUse.getDocumentNo()+" [<font color=red>"+status+"</font>]\n";
							commitok = false;
						}
					}
					else commitok = false;
			    }
				System.out.println("EggGrading run process 1 end\n\n\n\n\n\n======================================");
                // before commit........checking...................
				if(commitok)
				  {
					trx.commit();
					isSave=true;
				  }
				else
				{
					System.out.println("Egg Grading is not saved.");
					//info=info+"<font color=red size=4>Error :Movement id:"+movementIDList.size()+" Not Saved.Plese Give entry Again.</font>";
					info="<font color=red>Error :Documents Not Saved.Please Give entry Again.</font>";
					isSave=false;					
					try
					{      
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
				}
				
			   }
			  else { // Transaction not active
				  System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				  isSave = false;
				  info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
				}
			}
			catch(Exception e)
			{
				System.out.println("Egg Grading run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				//info=info+"<font color=red size=4>Error :Movement id:"+movementIDList.size()+" Not Saved.Plese Give entry Again.</font>";
				info="<font color=red>Error :Documents Not Saved.Please Give entry Again.</font>";
				isSave=false;
				System.out.println("Excep"+e.getMessage());
				try
				{      
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				//No Production order created
				
			}
			finally
			{
				if(trx !=null)
				{
					trx.close();
				}
			}
		}//isInsufficient else end
	}	

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		//log.config(name + "=" + value);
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
	
	public int getAttribSetInstanceToIdByEggCategory(int M_Product_ID,int position,String eggCategory)
	{
		int i=position;
		Vector productLine=(Vector)productList.get(i);
		String attributesetInstanceFrom=(String)productLine.get(2);
		
		int M_AttributeSet_ID=0;
		int MAttributeSetInstance_ID=0;	
		ArrayList attribUse=new ArrayList();
		MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,get_TrxName());
		String firstVal="";
		String secondVal=""; //===========Added by Shusmita on 16-04-2019
		String anotherVal="";
		MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		if(attributesetInstanceFrom !=null && !attributesetInstanceFrom.equals("---"))
		{	
			StringTokenizer st = new StringTokenizer(attributesetInstanceFrom,"_");
			int count=0;
			while(st.hasMoreTokens()) 
			{
				if(count==0)
				{
					firstVal = st.nextToken();
					count++;
					continue; 
				}
				//===========Added by Shusmita on 16-04-2019
				if(count==1)
				{
					secondVal = st.nextToken();
					count++;
					continue; 
				}
				//========End
				else
				{
					anotherVal=st.nextToken();
					count++;
				}
			}

			if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute())
			{
				 M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID();
				 if(M_AttributeSet_ID !=0)
				 {	 
					 String sql = "SELECT mau.M_Attribute_ID,mau.SeqNo "
					+ " FROM M_AttributeUse mau"
					+ " WHERE mau.M_AttributeSet_ID="+M_AttributeSet_ID+""
					+ " ORDER BY mau.SeqNo";
					 //System.out.println("sql::"+sql);
					 		try
							{
							PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
							ResultSet rs = pstmt.executeQuery();
							while (rs.next())
							{
								int M_Attribute_ID=rs.getInt(1);
								String seqNo=rs.getString(2);
								Vector v=new Vector();
								v.add(0,""+M_Attribute_ID);
								v.add(1, seqNo);
								attribUse.add(v);
							}
						rs.close();
						pstmt.close();
						}
						catch (SQLException e)
						{
							log.log(Level.SEVERE, sql.toString(), e);
						}

						String desc=firstVal+"_"+secondVal;; //========Added by Shusmita on 16-04-2019 +"_"+secondVal
						 String defaultVal="0";
						 Timestamp now = new Timestamp(System.currentTimeMillis());
						 
						 String movementDate=(""+now).substring(0, 10);
						 for(int y=0;y< attribUse.size();y++)
						 {
								Vector v=(Vector)attribUse.get(y);
								String M_Attribute_ID_str=(String)v.get(0);
							    String seqNo=(String)v.get(1);
							if(seqNo !=null && seqNo.equals("10"))
							{
							 	continue;
							}
							//======Added by Shusmita on 17-04-2019
							if(seqNo !=null && seqNo.equals("20"))
							{
							 	continue;
							}
							 if(seqNo !=null && seqNo.equals("30"))
							 {
								 defaultVal=eggCategory;
							 }
							 else if(seqNo !=null && seqNo.equals("80"))
							 {
								 Timestamp nextMoveDate= (Timestamp)nextDateList.get(i); // 16 Sep 09
								 movementDate=(""+nextMoveDate).substring(0, 10);// 16 Sep 09
								 defaultVal=""+movementDate;
							 }
							 else
							 {
								 defaultVal="0";
							 }
							 desc=desc+"_"+defaultVal;
						 }
						 //MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(ctx,MAttributeSetInstance_ID,null);
						 MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(ctx,MAttributeSetInstance_ID, get_TrxName());// 31 Oct 10
						 mAttributeSetInstance.setDescription(desc);
						 mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
						 mAttributeSetInstance.save();
						 MAttributeSetInstance_ID=mAttributeSetInstance.getM_AttributeSetInstance_ID();

						 for(int y=0;y< attribUse.size();y++)
						 {
							Vector v=(Vector)attribUse.get(y);
							String M_Attribute_ID_str=(String)v.get(0);
							int M_Attribute_ID=Integer.parseInt(M_Attribute_ID_str);
						    String seqNo=(String)v.get(1);
						    int mAttributeInstanc_Id=0;
							//MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstanc_Id,null);
						    MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstanc_Id,get_TrxName());// 31 Oct 10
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
							//===========Added by Shusmita on 16-04-2019
							if(seqNo !=null && seqNo.equals("20"))
							{
								value=secondVal;
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
							}
							//========End
							if(seqNo !=null && seqNo.equals("30"))
							{
								value=eggCategory;
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
								isSetValueNumber=false;
							}
							if(seqNo !=null && seqNo.equals("80"))
							{
								value=movementDate;
								//System.out.println("movementDate::"+movementDate);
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
								System.out.println("exception. value::"+value+"isSetValueNumber false e::"+e.getMessage());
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
		 //System.out.println("sql::"+sql);
	 		try
			{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
				" s.M_Product_ID,max(p.Value),max(p.Name),"+  //1,2,3
				//-- Storage
				" sum(coalesce( s.qtyonhand ,0)) AS avlQty ,"+ //4  
				//-- Instance
				" s.M_AttributeSetInstance_ID,asi.description "+ //5,6
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" +
				//get filter by product category Egg
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000059)  "+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				" group by "+ 
				" s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description "+ 
				" having sum(coalesce( s.qtyonhand ,0)) > 0  "
				);
		//System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("EggGrading getProductList1 InvSQL=" + sql.toString());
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
					line.add(rs.getString(6));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(4));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(5));      //=================line4[attrib set from id]
					data.add(line);
					
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(5);
				}
			rs.close();
			pstmt.close();
		}
		catch (Exception e)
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
		catch (Exception e)
		{
			System.out.println("exp::"+e.getMessage());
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
			for(int k=0; k< movementIDList.size() ; k++)	
			{	
				int M_Movement_ID=0;
				String movementID_str=(String)movementIDList.get(k);
				M_Movement_ID=Integer.parseInt(movementID_str);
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
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
		}
		return retVal;
	}
	
	/*
	 * @date 05 Sep 09
	 * 
	 */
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
	
	
	/**
	 * 	getProductionInfoForGrowing
	 *	@return Get date & next date of production
	 */
	private HashMap getProductionInfoForGrowing()
	{
		HashMap dateMap=new HashMap();
		int productId=0;
		String attributesetInstanceFromId="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String product_id_str="";
		Iterator itr = productIDList.iterator();
		while(itr.hasNext())
		{
			product_id_str=product_id_str+itr.next()+",";
		}
		
		if(!product_id_str.equals("") && product_id_str.endsWith(","))
		{
			product_id_str=product_id_str.substring(0, product_id_str.length()-1);
		}
		
		String attibuteSetInstance_id_str="";
		itr = attibuteSetInstanceIDList.iterator();
		while(itr.hasNext())
		{
			attibuteSetInstance_id_str=attibuteSetInstance_id_str+itr.next()+",";
		}
		
		if(!attibuteSetInstance_id_str.equals("") && attibuteSetInstance_id_str.endsWith(","))
		{
			attibuteSetInstance_id_str=attibuteSetInstance_id_str.substring(0, attibuteSetInstance_id_str.length()-1);
		}

		if(!product_id_str.equals("") && !attibuteSetInstance_id_str.equals(""))
		{	
		
		String sql="";
			//get rows from m_productionline table
			sql=""+
			" select "+ 
			" pl.m_product_id ,pl.m_attributesetinstance_id, to_char(min(mp.MovementDate),'YYYY-MM-DD') as movDate,"+
			" min(mp.MovementDate)+1 as nextMovDate    "+
			" from  "+
			" m_productionline pl,m_productionplan pp,m_production mp"+ 
			" where  "+
			" pl.m_productionplan_id =  pp.m_productionplan_id  and mp.m_production_id =  pp.m_production_id  AND "+ 
			" pp.m_locator_id="+M_Locator_ID+" and "+ 
			" pl.m_product_id in ("+product_id_str+") AND  "+
			" pl.m_attributesetinstance_id in ("+attibuteSetInstance_id_str+")AND   "+
			" pl.AD_Client_ID="+AD_Client_ID+"  "+
			" group by pl.m_product_id ,pl.m_attributesetinstance_id "
			;
			//System.out.println("getProductionInfoForGrowing ::\n"+sql+"\n\n");
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					String m_product_id="",attibset_ins_id="",movDate="";
					Timestamp currentMovDate=null; // 15 Sep 09
					m_product_id=rs.getString(1);
					attibset_ins_id=rs.getString(2);
					movDate=rs.getString(3);
					currentMovDate=rs.getTimestamp(3);// 15 Sep 09

					Vector v=new Vector();
					v.add(0, movDate);
					v.add(1, currentMovDate);// 15 Sep 09
					String key=m_product_id+"-"+attibset_ins_id;
					dateMap.put(key, v);
				}
			rs.close();
			pstmt.close();
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
				System.out.println("-------------ex---------------"+e.getStackTrace());
			}
		}
		return dateMap;
	}	//	getProductionInfo
	
	/**
	 * 	getTransactionInfo
	 *	@return Get Name & organization Name of  WareHouse
	 */
	private HashMap getTransactionInfoForGrowing(String productId,String attributesetInstanceFromId)
	{
		HashMap dateMap=new HashMap();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql="";
		//get all rows from transaction table
 		sql = ""+
		" select "+ 
		" m_product_id,m_attributesetinstance_id,to_char(min(MovementDate),'YYYY-MM-DD') as movDate, " +
		" min(MovementDate)+1 as nextMovDate      "+
		" from " +
		" m_transaction "+ 
		" where " +
		" AD_Client_ID="+AD_Client_ID+  
		" AND M_Locator_ID="+M_Locator_ID+
		" AND M_Product_ID="+productId+
		" AND m_attributesetinstance_id ="+attributesetInstanceFromId+
		" group by m_product_id ,m_attributesetinstance_id"
		;
		//System.out.println("getTransactionInfoForGrowing sql"+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				String m_product_id="",attibset_ins_id="",movDate="";
				Timestamp currentMovDate=null;// 15 Sep 09
				m_product_id=rs.getString(1);
				attibset_ins_id=rs.getString(2);
				movDate=rs.getString(3);
				currentMovDate=rs.getTimestamp(4);// 15 Sep 09

				Vector v=new Vector();
				v.add(0, movDate);
				v.add(1, currentMovDate);// 15 Sep 09
				String key=m_product_id+"-"+attibset_ins_id;
				dateMap.put(key, v);
			}
		rs.close();
		pstmt.close();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("-------------ex---------------"+e.getStackTrace());
		}
		return dateMap;
	}	//	getTransactionInfo

	
	/*
	 * 
	 * 15 Sep 09 
	 * 
	 */
	private String isPeriodOpen(Timestamp nextMoveDate) throws Exception
	{
		String isPeriodOpen="";
		if (!MPeriod.isOpen(Env.getCtx(), nextMoveDate, MDocType.DOCBASETYPE_MaterialMovement)) //10 Nov 09
		{
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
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
