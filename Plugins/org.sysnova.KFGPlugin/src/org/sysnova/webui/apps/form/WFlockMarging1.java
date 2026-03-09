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
 * 
 * @author	Muntasim Munim
 * @date	April 07 , 2010
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WPAttributeEditor3;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.apps.ProcessCtl;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.FlockMarging1;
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
 * This WFlockMarging1 is for FlockMerging screen
 * @version v 1.0 beta     2010/04/07 03:18 PM  Muntasim@Sysnova
 * @version v 1.1.1        2010/12/21 12:30 PM  Masud@Sysnova
 * @version v 1.1.2        2011/01/01 03:30 PM  Muntasim
 * @version v 1.1.3        2011/05/15 11:50 PM  Muntasim
 */
public class WFlockMarging1 extends FlockMarging1 implements IFormController,EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WFlockMarging1.class);
	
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
	private Label wareHouseLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	boolean commitok = false;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;
	
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="KFlkMrg1"; // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	WPAttributeEditor3 productAttribute=null;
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
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();

	ArrayList productList =new ArrayList();
	
	Grid productLayout = GridFactory.newGridLayout();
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
	//String versionNo="v 1.0 beta 2010/04/07"; //07 Apr 10 03.24 PM
	String versionNo="v 1.1.3 2011/05/15"; //15 May 11 12:50 PM
	int M_Movement_ID=0; // 01 Sep 09
	
	//////////////////////
	
	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List=new ArrayList();
	private Listbox asiField = new Listbox();//
	private ArrayList asiField_ID_List=new ArrayList();

	Label productLabel=new Label("Product:");
	Label asiLabel=new Label("AttributeSetInsTo");
	int M_AttributeSetInstanceTo_ID=0;
	/////////////////////////////////////////////////////////////
	
	public WFlockMarging1()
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

		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField.getComponent(),3);

		
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,4);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setWidth("300px");
		
		row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		//locatorField.setWidth("100px");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel.rightAlign(),1);
		row1.appendCellChild(locatorField,3);
		locatorField.setWidth("240px");
		locatorField.addEventListener(Events.ON_SELECT, this);
		
	//	row1 = rows.newRow();
		//product 
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));

		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		String tooltiptext="Select product  For which AtributeSetInstance u want to marge";
		productField.setTooltiptext(tooltiptext);
		row1.appendCellChild(productLabel.rightAlign(),1);
		row1.appendCellChild(productField,3);
		productLabel.setVisible(false);
		productField.setVisible(false);	
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);
		
		//asi 
		asiField.setMold("select");
		asiField.setName("Product");
		KeyNamePair[] asiPair = null ;
		ArrayList<KeyNamePair> asilist = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));

		KeyNamePair[] asi_retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(asi_retValue1);
        asiPair=asi_retValue1;

		for (int i = 0; i < asiPair.length; i++)
		{
			asiField.appendItem(asiPair[i].getName(), asiPair[i]);
		}
		String asi_tooltiptext="Select the AtributeSetInstance To which AtributeSetInstance u want to marge";
		asiField.setTooltiptext(asi_tooltiptext);
		row1.appendCellChild(asiLabel.rightAlign(),1);
		row1.appendCellChild(asiField,4);
		asiLabel.setVisible(false);
		asiField.setVisible(false);	
		asiField.addActionListener(this);
		asiField.addEventListener(Events.ON_SELECT, this);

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
		row1.appendCellChild(dateField.getComponent(),3);

		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField.getComponent(),3);

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("130px");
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
		row1.appendCellChild(wareHouseField,4);
		wareHouseField.setWidth("300px");
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		locatorKeyNamePair = getLocators(""+wareHouseId);//17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setWidth("240px");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,3);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		
		//row1 = rows.newRow();
		//product 
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));

		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		String tooltiptext="Select product  For which AtributeSetInstance u want to marge";
		productField.setTooltiptext(tooltiptext);
		row1.appendCellChild(productLabel.rightAlign(),1);
		row1.appendCellChild(productField,3);
		productLabel.setVisible(false);
		productField.setVisible(false);	
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);
		
		//asi 
		asiField.setMold("select");
		asiField.setName("Product");
		KeyNamePair[] asiPair = null ;
		ArrayList<KeyNamePair> asilist = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));

		KeyNamePair[] asi_retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(asi_retValue1);
        asiPair=asi_retValue1;

		for (int i = 0; i < asiPair.length; i++)
		{
			asiField.appendItem(asiPair[i].getName(), asiPair[i]);
		}
		String asi_tooltiptext="Select the AtributeSetInstance To which AtributeSetInstance u want to marge";
		asiField.setTooltiptext(asi_tooltiptext);
		row1.appendCellChild(asiLabel.rightAlign(),1);
		row1.appendCellChild(asiField,4);
		asiLabel.setVisible(false);
		asiField.setVisible(false);	
		asiField.addActionListener(this);
		asiField.addEventListener(Events.ON_SELECT, this);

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

		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField.getComponent(),3);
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
		row1.appendCellChild(wareHouseField,4);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		locatorKeyNamePair = getLocators(""+wareHouseId); //17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setWidth("240px");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,3);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		//row1 = rows.newRow();
		//product 
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList list1 = new ArrayList();
		list1.add (new KeyNamePair(-1, "-Select-"));
		// 22 March 10
		if(locatorKeyNamePair!=null && locatorKeyNamePair.length ==2)
		{	
			locatorField.setSelectedIndex(1);
			ArrayList distinct_productList=new ArrayList();
			distinct_productList=this.getDistinctProductListWithAttribute(AD_Org_ID,M_Locator_ID);
			// combinig Arraylist
	        for(int a = 0; a < distinct_productList.size(); a++)
	        {
	    	   list1.add(distinct_productList.get(a));
	        }
	        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
			list1.toArray(retValue1);
			productPair=retValue1;
		}
		else
		{
			productLabel.setVisible(false);
			productField.setVisible(false);	
		}
		
		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		String tooltiptext="Select product  For which AtributeSetInstance u want to marge";
		productField.setTooltiptext(tooltiptext);
		row1.appendCellChild(productLabel.rightAlign(),1);
		row1.appendCellChild(productField,3);
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);
		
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
		m_MovQtyList.clear();
		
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
		
		productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Product");
			productColRow.appendCellChild(t,1);
			t=new Label("AttribFrom");
			productColRow.appendCellChild(t,4);
			t=new Label("AvlQty");
			productColRow.appendCellChild(t,1);
			t=new Label("MoveQty");
			productColRow.appendCellChild(t,1);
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
		String sqlExt1="";
		//System.out.println("productField_ID_List::"+productField_ID_List+"productField_ID_List.size()::"+productField_ID_List.size());
		if(productField_ID_List.size() >0)
		{
			Collections.sort(productField_ID_List);
			for (int i = 0; i < productField_ID_List.size(); i++)
			{
				//System.out.println("productField_ID_List.get("+i+")  "+productField_ID_List.get(i));
				String productFld_ID=(String)productField_ID_List.get(i);
				sqlExt1=" AND s.M_Product_ID ="+productFld_ID +"AND s.M_AttributeSetInstance_ID !="+M_AttributeSetInstanceTo_ID;
				sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				" (coalesce( s.qtyonhand ,0)) AS QtyAvailable,"+ //5  19 Nov 09
				//-- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnHand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				"s.M_Locator_ID="+M_Locator_ID+"" +
				//get filter by product category Bird
				"" +sqlExt1+ //21 March 10
				" AND s.AD_Org_ID="+AD_Org_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				 " AND  (s.QtyOnHand)!=0 " +
				 " order by p.Value" +
				"");
				//System.out.println("getProductList sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
			}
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
		labelAttributesetInstanceFrom.setTooltiptext(attributesetInstanceFromId);
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,1);
		m_AvlQtyList.add(availableQty);
		//add mov qty 
		Textbox movQty = new Textbox();
		movQty.setValue(availableQty);
		movQty.setWidth("90px");
		movQty.setEnabled(selected);
		productRow.appendCellChild(movQty,1);
		m_MovQtyList.add(movQty);
		//Muntasim 27 May 09
		//15 May 11 blocked 
//		BigDecimal a=new BigDecimal(availableQty);
//		if(a.signum()!=1)
//		{
//			cb.setEnabled(false);
//			movQty.setEnabled(false);
//		}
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
			dispose(); //23 Mar 10
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
				productField.removeAllItems();
				asiField.removeAllItems();
				KeyNamePair[] productPair = null ;
				ArrayList list1 = new ArrayList();
				list1.add (new KeyNamePair(-1, "-Select-"));
				ArrayList distinct_productList=new ArrayList();
				if(M_Locator_ID >0) 
				{
					distinct_productList=this.getDistinctProductListWithAttribute(AD_Org_ID,M_Locator_ID);
				}
				// combinig Arraylist
		        for(int a = 0; a < distinct_productList.size(); a++)
		        {
		    	   list1.add(distinct_productList.get(a));
		        }
		        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
				list1.toArray(retValue1);
				productPair=retValue1;
				for (int i = 0; i < productPair.length; i++)
				{
					productField.appendItem(productPair[i].getName(), productPair[i]);
				}
		    	productLabel.setVisible(true);;
		    	productField.setVisible(true);
			}
		}
		else if (source == productField)
		{
			dispose(); //23 Mar 10
	    	productField_ID_List.clear();
	    	Set set=productField.getSelectedItems();
			Iterator iter = set.iterator();
			int x=0;
		    while (iter.hasNext()) 
		    {
		    	ListItem listitemProduct =(ListItem) iter.next();
				Object productFieldvalue =null;
				KeyNamePair productFieldKeyNamePair = null;
				if (listitemProduct != null)
				{
					productFieldKeyNamePair = (KeyNamePair)listitemProduct.getValue();
					productFieldvalue= productFieldKeyNamePair.getKey();
					int productField_ID=Integer.valueOf( productFieldvalue+"").intValue();
					productField_ID_List.add(""+productField_ID);
				}
		    }

			ListItem listitemProduct = productField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemProduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemProduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				int M_Product_ID=Integer.valueOf( productFieldvalue+"").intValue();
				asiField.removeAllItems();
				KeyNamePair[] asiPair = null ;
				ArrayList asi_list1 = new ArrayList();
				asi_list1.add (new KeyNamePair(-1, "-Select-"));
				ArrayList distinct_asiList=new ArrayList();
				if(M_Product_ID >0) 
				{
					distinct_asiList=this.getDistinctAsiList(AD_Org_ID,M_Locator_ID,M_Product_ID);
				}
				// combinig Arraylist
		        for(int a = 0; a < distinct_asiList.size(); a++)
		        {
		    	   asi_list1.add(distinct_asiList.get(a));
		        }
		        KeyNamePair[] retValue1 = new KeyNamePair[asi_list1.size()];
		        asi_list1.toArray(retValue1);
				asiPair=retValue1;
				for (int i = 0; i < asiPair.length; i++)
				{
					asiField.appendItem(asiPair[i].getName(), asiPair[i]);
					asiField.getItemAtIndex(i).setTooltiptext(""+asiPair[i].getID());
				}
		    	asiLabel.setVisible(true);;
		    	asiField.setVisible(true);
			}
		}
		else if (source == asiField)
		{
			ListItem listitemAsi = asiField.getSelectedItem();
			Object asiFieldvalue =null;
			KeyNamePair asiFieldKeyNamePair = null;
			if (listitemAsi != null)
			{
				asiFieldKeyNamePair = (KeyNamePair)listitemAsi.getValue();
				asiFieldvalue= asiFieldKeyNamePair.getKey();
				M_AttributeSetInstanceTo_ID=Integer.valueOf( asiFieldvalue+"").intValue();
			}
			createMainPanel();
			enableOK();
		}
		else if (source == wareHouseField)
		{
			dispose(); //23 Mar 10
			productField_ID_List.clear();
			productField.removeAllItems();
			asiField.removeAllItems();
			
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
				
				ListItem listitemAsi = asiField.getSelectedItem();
				Object asiFieldvalue =null;
				Object asiFieldName =null;
				BigDecimal fromQty=Env.ZERO; 
				KeyNamePair asiFieldKeyNamePair = null;
				if (listitemAsi != null)
				{
					asiFieldKeyNamePair = (KeyNamePair)listitemAsi.getValue();
					asiFieldvalue= asiFieldKeyNamePair.getKey();
					asiFieldName=asiFieldKeyNamePair.getName();
					M_AttributeSetInstanceTo_ID=Integer.valueOf( asiFieldvalue+"").intValue();
					String qty1="";
					StringTokenizer st = new StringTokenizer(""+asiFieldName, ":");
					int counter=0;
					while(st.hasMoreTokens()) 
					{
						String tokenized_part=st.nextToken();
					    if(counter==1)
					    {	
					    	qty1 =tokenized_part; 
					    	String qty2="0";
							StringTokenizer st1 = new StringTokenizer(""+qty1, "]");
							int counter1=0;
							while(st1.hasMoreTokens()) 
							{
								String tokenized_part1=st1.nextToken();
							    if(counter1==0)
							    {	
							    	qty2 = tokenized_part1;
							    	fromQty=new BigDecimal(qty2);
							    }
							    counter1++;
							}
					    }
					    counter++;
					}
				}
				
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
								"<td BGCOLOR='#33ccff'><font size=1>AvlQty</font></td>" +
								"<td BGCOLOR='#33FFCC'><font size=1>MoveQty</font></td>" +
							"</tr>";
				//validations
				boolean isAtLeastOneSelected=false;
				BigDecimal TotalQty=Env.ZERO;
				BigDecimal AfterTotalQty=Env.ZERO;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						isAtLeastOneSelected=true;
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName();

						BigDecimal movementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
						
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						TotalQty=TotalQty.add(movementQty);
						
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

						MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
						String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						
						//System.out.print("TotalQty::"+TotalQty+"TotalQty.compareTo(m_AvlQty)::"+TotalQty.compareTo(m_AvlQty));
						//if (movement qty) > avlQty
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

						if(M_AttributeSetInstanceTo_ID ==0)
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "Fill To Attributeset Instance ["+product1.getValue()+"-"+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}

						//07 Sep 09
						if(M_AttributeSetInstanceTo_ID==m_attributesetInsFromId)
						{
							FDialog.error(m_WindowNo, form, "Error", "AttributeSetIntanceFrom and AttributeSetIntanceTo Can not be Same.");
							isEntered=false;
							return;
						}
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" +
									"<td><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>" +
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

				if(TotalQty.compareTo(Env.ZERO)<=0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Total Movement qty can not be less than/equal Zero .["+product1.getName()+"-"+product1.getValue()+""+"]");
					isEntered=false;// 29 July 09
					return;
				}

				AfterTotalQty=TotalQty.add(fromQty);
				givenMovementList_msg=givenMovementList_msg+"" +
				"<tr>" +
					"<td colspan=2><font size=-2>AsiTo:"+asiFieldName+"</font></td>" +
					"<td colspan=2><font size=-2>AfterQty:"+AfterTotalQty+"</font></td>" +
				"</tr>"; 
				
				givenMovementList_msg=givenMovementList_msg+"</table>";
				
				
				try {
					FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									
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
								
									
								}
								else
								{
									isEntered=false;// 29 July 09
									return;
								}
								///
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
								else
								{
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
				
				
			} catch (Exception e1) 
			{
				e1.printStackTrace();
			}
//			//30 Aug 09
//			if(info !=null && !info.equals(""))
//			{
//				
//				//01 Sep 09
//			   /*	if(info.contains("Error"))
//				{
//					deleteAllRecords();
//				} */
//				try
//				{
//					SessionManager.getAppDesktop().closeActiveWindow();
//				}
//				catch (Exception e3) 
//				{
//					System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
//				}
//				
//				FDialog.info(m_WindowNo, this, info);	
//			}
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
			//start saving
			//	for all product lines
		    try{
		      	
		      	trx = Trx.get(Trx.createTrxName(trxName), true);
		      	System.out.println("WFlockMarging1.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
			   if(trx.isActive())
			   {
				   set_TrxName(trx.getTrxName());			   
			   
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					BigDecimal MovementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					
					String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
					int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
					Object m_attributesetInsValue=null;

					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					String description="";
					int C_DocType_ID=0;
					
					System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
					System.out.println("M_AttributeSetInstanceTo_ID::"+M_AttributeSetInstanceTo_ID);
					
					if(!isMovementCreated)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						description="FlockMarge-"+now;
						mMovement.setDescription(description);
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
							info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n"+description;
						}
						isMovementCreated=true;
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					
					MMovementLine mMovementLine=null;
					if(mMovement !=null)
					{	
						if(MovementQty.compareTo(Env.ZERO)==1)
						{	
							mMovementLine=new MMovementLine(mMovement);
							mMovementLine.setM_Product_ID(M_Product_ID);
							mMovementLine.setM_Locator_ID(M_Locator_ID);
							mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							mMovementLine.setM_LocatorTo_ID(M_Locator_ID);
							mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
							mMovementLine.setMovementQty(MovementQty);
							mMovementLine.setAD_Org_ID(AD_Org_ID);
							boolean isSavemMovementLine=mMovementLine.save();
							if(!isSavemMovementLine)
							{
								System.out.println("MovementLine not saved");
								
							}
						}
					}
					else
					{
						System.out.println("Movement not saved or NULL");
					}
					
					int mMovementLine_LineNo=0;
					if(mMovementLine !=null)
					{
						mMovementLine_LineNo=mMovementLine.getLine();
					}
				}	//	line selected
			}	//	for all bom lines
	
			//start processes
//			int AD_Proces_ID = 0;	
//			int Record_ID=0;
//			String parameterName="";
	
//			if(mMovement !=null)
//			{	
				//01 Sep 09
//				if(isMovementCreated)
//				{	
//					System.out.println("run process 1 start");
//					AD_Proces_ID = 122;	//	M_Movement Run process
//					Record_ID=mMovement.get_ID();
//					parameterName="Selection";
//					run_process(AD_Proces_ID,Record_ID,parameterName);
//					System.out.println("run process 1 end\n\n\n\n\n\n======================================");
//					isSave=true;
//				}
//				else
//				{
//					info="Error :Movement Not Saved";
//					isSave=false;
//				}
//			}
			//start processes
			//01 Jan 10 
			String status="";
			if(mMovement !=null && isMovementCreated)
			{	
				System.out.println("run process 1 start");
				
				mMovement.setDocAction(MMovement.DOCACTION_Complete); 
				boolean isProcessed=mMovement.processIt(MMovement.DOCACTION_Complete);
				boolean isMovementSave=false;
				isMovementSave=mMovement.save();	
				if(isMovementSave)
				{
					status=mMovement.getDocStatus();
				}
				else
				{
					status=mMovement.getDocStatus();
					info=info+"Error:[<font color=red>"+status+"</font>]\n";
				}
				System.out.println("run process 1 end\n\n\n\n\n\n======================================");
			}  

			System.out.println("FlockMarging run process 1 end");
			// before commit...checking........................
			 if(mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCACTION_Complete))
			   {
				trx.commit(); 
			    isSave=true;
			   }
			else
			  {
				System.out.println("Flock Marging not saved ");
				info="<font color=red>Error :Movement id: "+M_Movement_ID+" Not Saved.Please Give entry Again.</font>";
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
		    else { // Transaction is not active
		    	System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
				}	
		  }catch(Exception e)  // try close
		  { 	
			    System.out.println("Flock Marging run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				info="<font color=red>Error :Movement id: "+M_Movement_ID+" Not Saved.Please Give entry Again.</font>";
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
		  }  
		  finally{
			      if(trx != null) 
			    	  trx.close();
			      set_TrxName(null);
		  }
		   
		}
			    
	}	
/*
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
		ProcessCtl worker = new ProcessCtl(null, m_WindowNo, pi, trx);
		worker.start();    //complete tasks in unlockUI
	}	//	run_process
*/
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
		productField_ID_List.clear(); // 07 Apr 10
		productField.removeAllItems();// 07 Apr 10
		asiField.removeAllItems();// 07 Apr 10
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
				" (coalesce( s.qtyonhand ,0)) AS QtyAvailable,"+ //5  19 Nov 09
				//-- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnHand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				"s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" AND s.AD_Org_ID="+AD_Org_ID+"" +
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
	
	public ArrayList getDistinctProductListWithAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		//21 March 10
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
			sql = new StringBuffer("");
			sql.append(
			"SELECT"+ 
			//-- Product
			" distinct(s.M_Product_ID),p.Value"+  //1,2,3
			" FROM M_StorageOnHand s"+
			" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
			" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
			" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
			//get data by organization and location
			" WHERE " +
			"s.M_Locator_ID="+M_Locator_ID+"" +
			//get filter by product category Bird
			 " and p.M_Product_ID in"+ 
			"("+
			" select m_product_id from m_product p,m_product_category pc"+ 
			" where "+
			" p.m_product_category_id =pc.m_product_category_id and"+ 
			" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') )"+
			" )" +
			" AND s.AD_Org_ID="+AD_Org_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
			 " AND  (s.QtyOnHand)!=0 " +
			 " order by p.Value" +
			"");
			//System.out.println("getDistinctProductListWithAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					int count=0; // 23 Feb 10
					while (rs.next())
					{
						KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
						data.add(pp);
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
	
	
	public ArrayList getDistinctAsiList(int AD_Org_ID,int M_Locator_ID,int M_Product_ID)
	{
		//21 March 10
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
			sql = new StringBuffer("");
			sql.append(
			"SELECT"+ 
			//-- Product
			//" distinct(s.M_AttributeSetInstance_ID),asi.description"+  //1,2,3
			" distinct(s.M_AttributeSetInstance_ID),asi.description||'  ['||' Qty' ||':'||(coalesce( s.qtyonhand ,0)) ||']' "+  //1,2,3
			" FROM M_StorageOnHand s"+
			" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
			" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
			" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
			//get data by organization and location
			" WHERE " +
			"s.M_Locator_ID="+M_Locator_ID+"" +
			//get filter by product category Bird
			 " and p.M_Product_ID in"+ 
			"(" +M_Product_ID+" )" +
			" AND s.AD_Client_ID="+AD_Client_ID+" AND s.AD_Org_ID="+AD_Org_ID+"" +
			 " AND  (s.QtyOnHand)!=0 " +
			 " order by s.M_AttributeSetInstance_ID" +
			"");
			System.out.println("getDistinctasiListWith sql.toString()$$$$$$$$$$$$::"+sql.toString());
			//log.fine("InvSQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					int count=0; // 23 Feb 10
					while (rs.next())
					{
						KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
						data.add(pp);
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
