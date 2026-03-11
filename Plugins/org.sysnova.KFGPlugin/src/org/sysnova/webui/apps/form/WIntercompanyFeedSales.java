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
 * 		1.Save intercompany sales
 * 		4.Run complete process
 * 
 * 
 * @author	Muntasim Munim
 * @date	Aug 12 , 2009
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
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

import org.adempiere.util.Callback;
import org.adempiere.util.IProcessUI;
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
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
//import org.compiere.apps.ProcessCtl;
//import org.compiere.apps.ProcessParameterPanel;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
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
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.IntercompanyFeedSales;
/*
 * 
 * This WIntercompanyFeedSales is for Sales
 * @date 06 Aug 09 Muntasim@Sysnova
 * @version v 1.0    2009/08/09 10:27 AM  Muntasim@Sysnova
 * @version v 1.2    2009/08/29           Muntasim@Sysnova
 * @version v 1.3    2009/12/17 12:22 PM  Muntasim@Sysnova
 * @version v 1.4.1  2010/05/11 01:19 PM  Muntasim@Sysnova
 * @version v 1.4.2  2010/05/13 11:43 PM  Muntasim@Sysnova
 * @version v 1.4.3  2010/05/23 11:36 AM  Muntasim@Sysnova
 * @version v 1.4.4  2010/07/18 11:16 AM  Muntasim@Sysnova
 * @version v 1.4.5  2010/07/18 04:46 PM  Muntasim@Sysnova
 * @version v 1.5.1  2010/12/23 12:25 PM  Muntasim@Sysnova
 * @version v 1.5.2  2010/12/27 03:48 PM  Masud@Sysnova
 * @version v 1.5.3  2011/01/17 12:01 PM  Masud@Sysnova
 * @version v 1.5.4  2011/04/20 10:45 PM  Masud@Sysnova
 */
public class WIntercompanyFeedSales extends IntercompanyFeedSales implements IFormController, EventListener<Event>, ValueChangeListener 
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
	private static CLogger log = CLogger.getCLogger(WIntercompanyFeedSales.class);
	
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
	private Label bpartnerLabel = new Label();
	private Label descLabel = new Label();
	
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
	//private ASyncProcess m_ASyncProcess = null ;
	private IProcessUI m_ASyncProcess = null;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName=Trx.createTrxName("KIFSl"); // 17 Dec 09
	//String trxName="KIFeedSl"; // 17 July 10 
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
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/**	List of Sales quantities		*/
	private ArrayList<Textbox>		m_SalesQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox bpartnerField = new Listbox(); //06 Aug 09
	
	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid ();//GridLayout();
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
	boolean isSave1 = false;
	String versionNo="v 1.5.4  2011/04/20"; //20 Apr 11 10:45 PM
	
	int AD_Client_ID=0;//10 Aug 09
	int orgID=0; //11 Aug 09
	boolean isEntered=false; // 29 July 09
	private String description; //17 Aug 
	/////////////////////////////////////////////////////////////
	private Textbox desc; // 12 Aug 09
	///////////////////////////////////////////////////////////
	
	public WIntercompanyFeedSales()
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
		 
		 //if(AD_Org_ID!=0)
		 if(AD_Org_ID>0 ) //11 May 10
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
		 setOrgID(AD_Org_ID);// 11 Aug 09
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid ();//GridLayout();
		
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
		
		row1 = rows.newRow();

		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
		bpartnerField.setClass("div.z- listbox -pgi-b ");
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		
		for (int i = 0; i < bpartnerKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
		}
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField,2);

		
		row1 = rows.newRow();

		//Date
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		//=======by ayesha
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:400px;left:0%");
		row1.appendCellChild(desc, 2);
		//end
		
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
		orgLabel.setValue("Org"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "SalesDate"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid ();//GridLayout();
		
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
			}
		}
		//
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length ==2) // 11 May 10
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


		KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		
		for (int i = 0; i < bpartnerKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
		}
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField,2);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		//=======by ayesha
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:400px;left:0%");
		row1.appendCellChild(desc, 2);
		//end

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
		orgLabel.setValue("Org"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid ();//GridLayout();
		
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
		
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length ==2)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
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
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		bpartnerField.removeAllItems();
		KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		
		for (int i = 0; i < bpartnerKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
		}
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField,2);
		
		//Description
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

		//=======by ayesha
		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		desc.setStyle("width:400px;left:0%");
		row1.appendCellChild(desc, 2);
		//end

		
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
					//+" AND value like '%-FinishedGoods%'" // Stopped on 26Jan2021
					+" AND isintransit='N' "//--Ayesha for MergeOrg transit @1nov2020
					+" ORDER BY Value";	//17 June 09
					
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getBPartners
	 *	@return locators
	 */
	private KeyNamePair[] getBPartners(int Org_ID)
	{
		KeyNamePair[] bpFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, " "));
		
		String sql = ""+
			"select c_bpartner_id,name from c_bpartner " +
			"where " + 
			"c_bp_group_id = (select c_bp_group_id from c_bp_group where name like '%KFG Organization%')" + //Changed by shusmita on 03-05-2015 bpgroup name from 'InterCompany' to 'KFG Organization'
			"and (name not like '%Ltd%' AND name not like '%Limited%')" +
			" and ad_orgbp_id !="+Org_ID+" " +
			" order by name" ;
			
		//System.out.println("sql"+sql);
		//return DB.getKeyNamePairs(sql, true);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				MBPartner mBPartner=new MBPartner(ctx, rs.getInt(1), null);
				int bp_Org_ID = mBPartner.getAD_OrgBP_ID_Int();
				boolean intra = calculateIntercompany(Org_ID, bp_Org_ID);
				if(intra ==false ) {
					list11.add(new KeyNamePair(rs.getInt(1), rs.getString(2)));
				}
				
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
       	list11.toArray(retValue11);
       	bpFieldPair=retValue11;
		//System.out.println("data::"+data);
		return bpFieldPair;
	}	//	getWareHouses

	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators1(String qryExtn)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE "+qryExtn
					+" ORDER BY Value";	//17 June 09
			;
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
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		grpSelectProd.setStyle("height:60%; width:98%;  position:absolute;  overflow:auto;background:#F5F5F5");
		confirmPanel.setStyle("height:15%; width:20%; position:absolute; left:35%; top:92.2%; overflow:auto");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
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
			
			Label t=new Label("Select");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight:bold;color:#000080");
			t=new Label("Product Code");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight:bold;color:#000080");
			t=new Label("Name");
			productColRow.appendCellChild(t,3);
			t.setStyle("font-weight:bold;color:#000080");
			
			t=new Label("Product UOM");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,1);
			
			t=new Label("AvalableQty");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight:bold;color:#000080");
			t=new Label("SalesQty");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight:bold;color:#000080");
	
			grpSelectProd.appendChild(productListPanel);
			//productListPanel.setStyle("height:150px; width:100%; overflow:auto");
			productListPanel.setStyle("height:98%; width:98%;position:absolute; overflow:auto");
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
		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); // 11 Aug 09
		sql = new StringBuffer("");
		sql.append(
				 // 11 May 10
				" SELECT  "+
				" s.M_Product_ID,max(p.Value),max(p.Name),"+ //1.2.3
				" sum(coalesce( s.qtyonhand ,0)) AS avlQty , "+ //4
				" sum (s.qtyonhand) as qtyonhand "+ //5
				" FROM M_StorageOnhand s   "+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "+
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001) "+ //Feed
				" WHERE   "+
				"      s.AD_Org_ID    = "+ AD_Org_ID    +
				" AND  s.M_Locator_ID = "+ M_Locator_ID +
				" AND  s.AD_Client_ID =" + AD_Client_ID +
				" AND  p.isBom='Y'  "+
				" group by s.M_Product_ID "+
				" having sum(coalesce(s.qtyonhand ,0)) <> 0  " +
				" order by max (p.Value)"+
		 		"");

		System.out.println("Intercompany feed sales sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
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
					line.add(rs.getString(4));      							 //===========line2[available qty]
					line.add("0");									 //===========line3[reserved qty]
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
		String reservedQty="";
		
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		//MProduct product = new MProduct(Env.getCtx(),productId,trxName);
		MProduct product = new MProduct(Env.getCtx(),productId,null); //18 July 10
		availableQty=(String)productLine.get(2);
		reservedQty=(String)productLine.get(3);
		 if (product == null)
			return;
		addDisplay (product,attributesetInstanceFrom,attributesetInstanceFromId,availableQty,mAttributeInstance,reservedQty);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay (MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty,MAttributeInstance mAttributeInstance,String reservedQty)
	{
		productRow =productRows.newRow();
		BigDecimal check=new BigDecimal(availableQty);
		boolean iscolor=false;
		if(check.signum()!=1){
			iscolor=true;
		}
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
		label.setTooltiptext(productName);
		if(iscolor)
			label.setStyle("color:#FF0000");
		productRow.appendCellChild(label,2);
		
		Label label1 = new Label(productName);
		if(iscolor)
			label1.setStyle("color:#FF0000");
		productRow.appendCellChild(label1,3);
		
		//add product uom
		Label luom = new Label(product.getUOMSymbol());
		productRow.appendCellChild(luom,1);
				
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		labelAvailableQty.setTooltiptext("ReservedQty:  "+reservedQty); // 11 May 10
		//18 July 10
		BigDecimal b=new BigDecimal(reservedQty);
		if(b.signum()==-1)
		{
			labelAvailableQty.setStyle("color: red; font-style: oblique;");
		}
		if(iscolor)
			labelAvailableQty.setStyle("color:#FF0000");
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		Textbox salesQty = new Textbox();
		salesQty.setValue("0");
		salesQty.setWidth("90px");
		salesQty.setEnabled(selected);
		if(iscolor)
			salesQty.setStyle("color:#FF0000");
		productRow.appendCellChild(salesQty,2);
		m_SalesQtyList.add(salesQty);
		
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
			salesQty.setEnabled(false);
			//productRow.setStyle("background-color:#FFE4E1");
		}
		else{
			//productRow.setStyle("background-color:#ffffff");
			//productRow.setStyle("background-color:#FFE4E1");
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
		if(orgFieldValue !=null)
		{
			AD_Org_ID=Integer.valueOf( orgFieldValue+"").intValue();
			setOrgID(AD_Org_ID);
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
				//12 Aug 09
				bpartnerField.removeAllItems();
				KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
				for (int i = 0; i < bpartnerKeyNamePair.length; i++)
				{
					bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
				}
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
		else if (source == orgField)
		{
			/*bpartnerField.removeAllItems();
			KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
			for (int i = 0; i < bpartnerKeyNamePair.length; i++)
			{
				bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
			}*/
		}
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
			//System.out.println("confirmPanel.getButton(Ok)");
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
				
				int M_LocatorTo_ID =0;
				M_LocatorTo_ID=M_Locator_ID;
				if(M_LocatorTo_ID <= 0)//less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select location for Sale");
					isEntered=false;// 29 July 09
					return;
				}
				int M_pricelist_ID=0;
				int M_pricelistVersion_ID=0;
				M_pricelist_ID=getIC_Transferpricelist();
				if(M_pricelist_ID<1){
					FDialog.error(m_WindowNo, form, "FillMandatory", "select PriceList for sales");
					isEntered=false;// 29 July 09
					return;
				}
				M_pricelistVersion_ID=getpricelistVersion(M_pricelist_ID);
				if(M_pricelistVersion_ID<1){
					FDialog.error(m_WindowNo, form, "FillMandatory", "No Active pricelist Version Found");
					isEntered=false;// 29 July 09
					return;
				}
				//  BussinessPartner
				Object bpartnerFieldvalue =null;
				ListItem bpartnerFieldlistitem = bpartnerField.getSelectedItem();
				KeyNamePair bpartnerFieldKeyNamePair = null;
				int C_BPartner_ID=0;
				String bpartnerFieldName="";
				if (bpartnerFieldlistitem != null)
				{
					bpartnerFieldKeyNamePair = (KeyNamePair)bpartnerFieldlistitem.getValue();
					bpartnerFieldvalue= bpartnerFieldKeyNamePair.getKey();
					bpartnerFieldName=bpartnerFieldKeyNamePair.getName();
				}
				MBPartner mBPartner=null;
				if(bpartnerFieldvalue!=null)
				{
					C_BPartner_ID = Integer.valueOf( bpartnerFieldvalue+"").intValue();
					/**
					 * Ayesha @ sysnova
					 * Date 01 oct 2020
					 * Choosing intra company partner was forbidden to users 
					 */
					if(C_BPartner_ID>0) {
						mBPartner=new MBPartner(ctx, C_BPartner_ID, null);
						int bp_Org_ID = mBPartner.getAD_OrgBP_ID_Int();
						boolean intra = calculateIntercompany(AD_Org_ID, bp_Org_ID);
						if(intra) {
							C_BPartner_ID=0;
							bpartnerField.setRows(1);
							FDialog.error(m_WindowNo, form, "FillMandatory", " Bussness Parner can't be Intra Company! Please change.");
							isEntered=false;
							return ;
						}
					}
					//end
					if(C_BPartner_ID <= 0)//less than or equl
					{
						FDialog.error(m_WindowNo, form, "FillMandatory", "select Bussness Parner to whom you want to sell.");
						isEntered=false;// 29 July 09
						return;
					}
				}

				//04 June 09
				String givenMovementList_msg="<b><font size=1>Confirm Sales Qty.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr BGCOLOR='#C0C0C0'>" +
								"<td><font size=1>Product</font></td>" +
								"<td><font size=1>Product UOM</font></td>" +
								"<td><font size=1>AvailableQty</font></td>" +
								"<td><font size=1>SalesQty</font></td>" +
							"</tr>";
				
				BigDecimal TotalQty=Env.ZERO;
				String productName="";
				MProduct product1=null; 
				//validations
				HashMap prodMap=new HashMap(); //09 Aug 10
				boolean isAtLeastOneSelected=false;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						TotalQty=Env.ZERO;
						isAtLeastOneSelected=true;
						int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
						//product1 = new MProduct(Env.getCtx(),M_Product_ID,trxName);
						product1 = new MProduct(Env.getCtx(),M_Product_ID,null); // 18 July 10
						productName=product1.getName();
						 
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						BigDecimal salesQty =Env.ZERO;
						try
						{
							salesQty = new BigDecimal(((Textbox)m_SalesQtyList.get(i)).getValue());
						}
						catch(Exception e111)
						{
							//NumberFormatException
							System.out.println("Exception:"+e111.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct Entry for for "+product1.getValue());
							isEntered=false;// 29 July 09
							return;
						}

						//BigDecimal interTransferPrice=getInterTransferPrice(M_Product_ID);//blocked by Rifat for get ICTransferPricelist
						BigDecimal interTransferPrice=getICTransferPricelist(M_Product_ID,M_pricelistVersion_ID);
						
						if(interTransferPrice.compareTo(Env.ZERO)<=0)
						{							
							FDialog.error(m_WindowNo, form, "Error", "<font color=red>No Transfer Price for product :"+product1.getValue()+"</font>");
							isEntered=false;// 29 July 09
							return;
						}

						givenMovementList_msg=givenMovementList_msg+"" +
										"<tr>" +
											"<td BGCOLOR='#87AFC7'><font size=-2>"+productName+"</font></td>" +
											"<td BGCOLOR='#87AFC7'><font size=-2>"+product1.getUOMSymbol()+"</font></td>" +
											"<td BGCOLOR='#4E9258'><font size=-2>"+m_AvlQty+"</font></td>" +
											"<td BGCOLOR='#66FFCC'><font size=-2>"+salesQty+"</font></td>" +
										"</tr>" 
											;
						TotalQty=TotalQty.add(salesQty);
						//if (sales qty) > avlQty
						if(salesQty.compareTo(m_AvlQty)> 0 ) // 11 May 10
						{
							FDialog.error(m_WindowNo, form, "Error", "<font size=-2>Sales Qty  must be less than or equal to avlQty for "+product1.getValue()+"</font>");
							isEntered=false;// 29 July 09
							return;
						}
						if(salesQty.compareTo(Env.ZERO)< 1)
						{
							FDialog.error(m_WindowNo, form, "Error", "<font size=-2>Sales Qty can not be less than/equal Zero for "+product1.getValue()+"</font>");
							isEntered=false;// 29 July 09
							return;
						}
						prodMap.put(""+M_Product_ID, salesQty); //09 Aug 10
						/**
						 * Rifat block for Std cost
						 * 22 02 2020 
						 *
						String  isPriceTolerenced="";
						isPriceTolerenced=isPriceTolerenced(prodMap,product1,salesQty,M_pricelistVersion_ID);
						if(isPriceTolerenced!=null && !isPriceTolerenced.equals(""))
						{
							FDialog.error(m_WindowNo, form, "Error", isPriceTolerenced);
							isEntered=false;// 29 July 09
							return ;
						} 
						*/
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
										
										// 12 July 09
										if(!isSave)
										{	
											//22 Aug 09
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
												try
												{
													SessionManager.getAppDesktop().closeActiveWindow();
												}
												catch (Exception e3) 
												{
													System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
												}
												isEntered=false;// 29 July 09
												isSave=false;
												info=shortage_msg1;
												FDialog.info(m_WindowNo, form, info);
											}
											else
											{
												try
												{
													cmd_save();
												}
												catch(Exception e11)
												{
													System.out.println("eeee"+e11.getMessage());
												}

												if(isSave) // CO
												{	
													if(info !=null && !info.equals(""))
													{
														//FDialog.info(m_WindowNo, this, info);
														// 17 Aug 09
														info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
														
														try {
															FDialog.ask(m_WindowNo, form,info, new Callback<Boolean>() {
																
																@Override
																public void onCallback(Boolean result) 
																{
																		if(result)
																		{
																			try 
																			{
																				printShipment();
																			} 
																			catch (Exception e) {
																			// TODO: handle exception
																			}
																		}
																		
																		//
																		try
																		{
																			SessionManager.getAppDesktop().closeActiveWindow();
																		}
																		catch (Exception e3) 
																		{
																			System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
																		}
																}
															});
														} catch (Exception e2) {
															// TODO: handle exception
														}
													}
												}
												else
												{
													FDialog.info(m_WindowNo, form, info);//
													try
													{
														SessionManager.getAppDesktop().closeActiveWindow();
													}
													catch (Exception e3) 
													{
														System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
													}
												}
																									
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
				} catch (Exception e1) {
					// TODO: handle exception
				}
				
				
			} 
			catch (Exception e1) 
			{
				e1.printStackTrace();
				System.out.println("ex"+e1.getMessage());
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

				Textbox salesQty = (Textbox)m_SalesQtyList.get(i);
				salesQty.setEnabled(selected);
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
		save_Sales();
	}	//	cmd_save
	
	String userdescription="";
	private void save_Sales() throws Exception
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
		if(M_Warehouse_ID==0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Select wareHouse");
			return;
		}
		int M_pricelist_ID=0;
		int M_pricelistVersion_ID=0;
		M_pricelist_ID=getIC_Transferpricelist();
		if(M_pricelist_ID<1){
			FDialog.error(m_WindowNo, form, "FillMandatory", "select PriceList for sales");
			isEntered=false;// 29 July 09
			return;
		}
		M_pricelistVersion_ID=getpricelistVersion(M_pricelist_ID);
		if(M_pricelistVersion_ID<1){
			FDialog.error(m_WindowNo, form, "FillMandatory", "No Active pricelist Version Found");
			isEntered=false;// 29 July 09
			return;
		}

		//  BussinessPartner
		Object bpartnerFieldvalue =null;
		ListItem bpartnerFieldlistitem = bpartnerField.getSelectedItem();
		KeyNamePair bpartnerFieldKeyNamePair = null;
		int C_BPartner_ID=0;
		String bpartnerFieldName="";
		if (bpartnerFieldlistitem != null)
		{
			bpartnerFieldKeyNamePair = (KeyNamePair)bpartnerFieldlistitem.getValue();
			bpartnerFieldvalue= bpartnerFieldKeyNamePair.getKey();
			bpartnerFieldName=bpartnerFieldKeyNamePair.getName();
		}
		MBPartner mBPartner=null;
		if(bpartnerFieldvalue!=null)
		{
			C_BPartner_ID = Integer.valueOf( bpartnerFieldvalue+"").intValue();
			if(C_BPartner_ID!=0)
			{
				mBPartner=new MBPartner(ctx, C_BPartner_ID, null);
			}
		}
		
		String description="";
		boolean isSalesOrderCreated=false;
		BigDecimal TotalQty=Env.ZERO;
		BigDecimal TotalSalesQty=Env.ZERO;
		
		String productName="";
		MProduct product1=null;
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				TotalQty=Env.ZERO;
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				//product1 = new MProduct(Env.getCtx(),M_Product_ID1,trxName);
				product1 = new MProduct(Env.getCtx(),M_Product_ID1,null); // 18 July 10
				productName=product1.getName();

				BigDecimal salesQty = new BigDecimal(((Textbox)m_SalesQtyList.get(i)).getValue());
				TotalSalesQty=TotalSalesQty.add(salesQty);
				
				String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

				TotalQty=TotalQty.add(salesQty);
				//if (sales qty) > avlQty
				if(TotalQty.compareTo(m_AvlQty)==1)
				{
					FDialog.error(m_WindowNo, form, "Error", "(sales qty ) must be less than or equal avlQty .["+product1+"]");
					return;
				}
			}
		}		

		
		int M_LocatorTo_ID =M_Locator_ID;
		if(M_LocatorTo_ID <= 0)//less than or equl
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select location for ["+product1+"]");
			return;
		}

		//start saving
		int mSalesOrderId=0;
		MOrder mOrder=null;
		String salesOrderDocNo_str=""; // 17 Dec 09
		//17 July 10
		//Savepoint sp1=null;
		try
		{
			boolean isCommit= true;
			/*trx = Trx.get(trxName, true); //07 Oct 10
	      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      	trx.getConnection().setAutoCommit(false);
	      	sp1=trx.setSavepoint("sp1"); */
		/*	trx = Trx.get(Trx.createTrxName(trxName), true);
			System.out.println("WIntercompanyFeedSales.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());
	      	trx.start();
			System.out.println("IsTransaction Active: "+trx.isActive());
			*/
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("KIFeedSl"), true);
			System.out.println("WIntercompanyEggSales.java=====trx.getTrxName()::"+get_TrxName());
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
				return;
			}
	      	
	     if(trx.isActive())
	     {
	    	//set_TrxName(trx.getTrxName());	    	 
			//	for all product lines
	    	 
	    	 userdescription= desc.getValue();
	    	 
			for (int i = 0; i < m_selectionList.size() && isCommit; i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					System.out.println("M_Product_ID::"+M_Product_ID+"M_AttributeSetInstance_ID:"+M_AttributeSetInstance_ID);
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					BigDecimal QtyInternalUse=Env.ZERO;
					BigDecimal salesQty = new BigDecimal(((Textbox)m_SalesQtyList.get(i)).getValue());
					int C_DocType_ID=0;
					//internal use code start
					boolean IsSOTrx=true;
					if(TotalSalesQty.compareTo(Env.ZERO)==1 && !isSalesOrderCreated)
					{
						//mOrder=new MOrder(Env.getCtx(), 0, null);
						//15 July 10
						mOrder=new MOrder(Env.getCtx(), 0, get_TrxName());
						if(description !=null && !description.equals("null"))
						{
							description=description+"";
						}
						mOrder.setDescription(description);
						mOrder.setIsSOTrx(IsSOTrx);
						mOrder.setBPartner(mBPartner);
						mOrder.setDocAction (mOrder.DOCACTION_Complete);
						int C_DocTypeTarget_ID=1000031; //Credit Order
						mOrder.setC_DocTypeTarget_ID(C_DocTypeTarget_ID);
						mOrder.setIsApproved(true);
						mOrder.setAmountRefunded(Env.ZERO);
						mOrder.setAmountTendered(Env.ZERO);
						mOrder.setInvoiceRule(mOrder.INVOICERULE_AfterDelivery);
						mOrder.setCopyFrom("N");
						int C_ConversionType_ID=114;
						mOrder.setC_ConversionType_ID(C_ConversionType_ID);
						C_DocType_ID=1000031;//Credit Order
						mOrder.setC_DocType_ID(C_DocType_ID);
						mOrder.setM_Warehouse_ID(M_Warehouse_ID);
						mOrder.setAD_Org_ID(AD_Org_ID);
						mOrder.setDateOrdered(DateTrx);
						mOrder.setDateAcct(DateTrx);
						mOrder.setDatePromised(DateTrx);
						mOrder.setDeliveryRule(mOrder.DELIVERYRULE_Availability); //12 May 10
						mOrder.set_ValueOfColumn("OrderType", M_Locator_ID + ""); //mOrder.setOrderType(M_Locator_ID+"");
						mOrder.setSalesRep_ID(1000000);//AdminKFG
						//18 July 10
						int M_PriceList_ID=1000001;//KaziFarmsGroupSales as in case of intercompany no needs for checking pricelist
						//mOrder.setM_PriceList_ID(M_PriceList_ID); //Rifat blocked for Intercompany IC nov 25 2014
						mOrder.setM_PriceList_ID(M_pricelist_ID); //Rifat added for M_pricelist_ID nov 25 2014
						//18 July 10
						//int C_Activity_ID=1000004; //Activity = Feed blocked on 05-05-2015 by shusmita 
						int C_Activity_ID=1000002;  //Activity = Others added on 05-05-2015 by shusmita 
						mOrder.setC_Activity_ID(C_Activity_ID);
	
						boolean isSaveSO=mOrder.save();
						if(!isSaveSO)
						{
							System.out.println("Sales Order not saved");
							isCommit=false;
							// 17 Dec 09
							info=info+"\n<font color=red size=3>Error : SalesOrder Not Saved & Not Completed.\n"+"" +
							"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
							return;
						}
						else
						{
							isSalesOrderCreated=true;
							mSalesOrderId=mOrder.get_ID();
							salesOrderDocNo_str=mOrder.getDocumentNo();// 17 Dec 09
						}
					}
	
					MOrderLine mOrderLine=null;
					boolean isSave_SalesOrderLine=false;
					if(salesQty.compareTo(Env.ZERO)==1)
					{	
						ArrayList attributeset =new ArrayList();
						attributeset=product_AttributeIns_ID(M_Product_ID,salesQty);
						BigDecimal setqty=Env.ZERO;
						BigDecimal remqty=salesQty;
						Boolean isEnter=true;
						for (int j = 0; (j < attributeset.size())&&(isEnter==true); j++)
						{
							Vector attributesetLine=(Vector)attributeset.get(j);
							BigDecimal lineqty=(BigDecimal)attributesetLine.get(2);
							if(remqty.compareTo(lineqty)==1){
								isEnter=true;
								setqty= lineqty;
								remqty=remqty.subtract(lineqty);
							}//
							else{
								isEnter=false;
								setqty= remqty;
							}//
							mOrderLine=new MOrderLine(mOrder);
							//mOrderLine.setDescription(description);
							mOrderLine.setAD_Org_ID(AD_Org_ID);
							mOrderLine.setM_Product_ID(M_Product_ID);
							mOrderLine.setQty(setqty);
							mOrderLine.setM_AttributeSetInstance_ID((Integer) attributesetLine.get(1));
							//BigDecimal interTransferPrice=getInterTransferPrice(M_Product_ID);//Rifat block fro get cost Mcost
							BigDecimal interTransferPrice=getMCostPrice(M_Product_ID);
							// rifat added 20 Oct for Product actual cost
							//Currently Inter-Company products sold at STD rate. As per today's discussion, it should be at actual cost. 
							interTransferPrice=interTransferPrice.add(getVarianceCostPrice(M_Product_ID,(Integer) attributesetLine.get(1),setqty)); 
							if(interTransferPrice.signum()!=1) {
								MProduct product=new MProduct(ctx,M_Product_ID,null);
								isCommit=false;
								info=info+"\n<font color=red size=3> Transfer Price Not found.product "+product.getValue()+"-"+product.getName();
							}
							mOrderLine.setPrice(interTransferPrice);
							mOrderLine.setPriceList(interTransferPrice); // 22 Dec 10
							mOrderLine.setPriceLimit(interTransferPrice);// 22 Dec 10

							System.out.println("mOrderLine::"+mOrderLine.toString());
							isSave_SalesOrderLine=mOrderLine.save();
							if(!isSave_SalesOrderLine)
							{
								System.out.println("SO Line not saved");
								isCommit=false;
								// 17 Dec 09
								info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
								"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
							}
						}
						
						
						
					}
				}	//	line selected
			}	//	for all bom lines
			//==================================Saving CO, ==========================================
			
			/*if(mOrder.getDocStatus().equals(mOrder.DOCSTATUS_Drafted))
			 {
				trx.commit(true);   // 22 Feb 11
				isSave1 = true;	
				info=info+"\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"+salesOrderDocNo_str+" Saved. Not Completed."+"</b></font>";

			 }
			*/
			
			
			mOrder.setDocAction(mOrder.DOCACTION_Complete); // 01 July 10
			Boolean isprocess=mOrder.processIt(mOrder.DOCACTION_Complete);// 01 July 10			
			if(!mOrder.save() || !isprocess)
			{	
				System.out.println("Sales Order not Updated.");
				info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+" Not Saved & Not Completed.\n"+"" +
				"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
				isCommit=false;  //added on 16 Nov 
			}
			else
			{
				String processMsg=mOrder.getProcessMsg();
				processMsg=Msg.parseTranslation(ctx, processMsg);
				description= processMsg;
				if(userdescription !=null && !userdescription.equals("null"))
				{
					description="\n"+userdescription ;
				}
				setDescription(processMsg); //For Print 17 Aug 09
				mOrder.setDescription(description);
				Boolean isSaveOrder=mOrder.save();
				
				//isCommit= true;
				String status=mOrder.getDocStatus();// 01 July 10
				if(status !=null && status.equals("CO") && isSaveOrder)
				{	
					info="\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"+salesOrderDocNo_str+"</b></font>";
				    info=info+"Completed \n";
				    isSave = true;
				    //isCommit= true;
				}
				else
				{
					info=info+"\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"+salesOrderDocNo_str+"  Not Completed."+"</b></font>";
					//info=info+"The reason May be: "+Msg.translate(ctx,mOrder.getProcessMsg());
					isSave = false;
					isCommit= false;
				}
			}
			if(isCommit)
			{
				trx.commit();// 01 July 10
				info="\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"+salesOrderDocNo_str+"</b></font>";
			    info=info+"Completed \n";
				
				
			}else
			{
				 isSave=false;
				 isCommit= false;
				try
				{
					trx.rollback();//trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Save point Exception:"+e1.getMessage());
					info=info+" Save point Exception:"+e1.getMessage();
				}
				System.out.println("Role backed ");
				info=info+"\n<font color=red>Error : SalesOrder :"+salesOrderDocNo_str+" Not Saved & Not Completed.</font>\n"+"";							
		
			}	
		  }else {
	  	        System.out.println("Error :Transaction "+get_TrxName()+" is unable to Active.Please try again.");
		        isSave=false;
		        isCommit=false;
		        info="<font color=red >Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			}	
		}
		catch(Exception e)
		{
			    isSave=false;
			   // isCommit=false;
			    System.out.println("Intercompany Feed sales Excep"+e.getMessage());
			    info=info+ "Intercompany Feed sales Excep"+e.getMessage();
			    System.out.println("mSalesOrderId::"+mSalesOrderId);
			
				System.out.println("Role backing start");
				try
				{
					trx.rollback();//trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Save point Exception:"+e1.getMessage());
				}
				System.out.println("Role backed ");
				info=info+"\n<font color=red>Error : SalesOrder :"+salesOrderDocNo_str+" Not Saved & Not Completed.</font>\n"+"";							
		}//catch end
		finally
		{
			if(trx !=null)
			{
				trx.close();
			}
			trx = null;    // 20 Apr 11
		}
		
		/*
		 * CompleteIt
		 * WorkFlow Start -  Process Order
		 * Masud@Sysnova     20 Apr 2011 
		
        if(isSave1 == true && mOrder!=null && mOrder.getDocStatus().equals(mOrder.DOCSTATUS_Drafted))
        {		
			// Start Processes 
			String sql = "SELECT Name, Description, Help, IsReport, ShowHelp "
				+ "FROM AD_Process "
				+ "WHERE AD_Process_ID=?";
			m_AD_Process_ID = 104;  // Process Order
			m_tableId = mOrder.get_Table_ID(); // C_Order
			m_recordId = mOrder.getC_Order_ID(); // Currect record
		 try
		    {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				m_Name = rs.getString(1);
				m_ShowHelp = rs.getString(5);
				
				String s = rs.getString(2);		//	Description
				s = rs.getString(3);			//	Help
			}
		
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql, e);
		}
						
		m_pi = new ProcessInfo(m_Name, m_AD_Process_ID, m_tableId, m_recordId);
		m_pi.setAD_User_ID (Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		//parameterPanel1 = new ProcessParameterPanel(m_WindowNo, m_pi);
		//ProcessCtl.process(m_ASyncProcess, m_WindowNo, parameterPanel1, m_pi, null);	
		
     } 
     MOrder ord =  new MOrder(Env.getCtx(),m_pi.getRecord_ID(),null);   
     if(ord!=null && ord.getDocStatus().equals(ord.DOCSTATUS_Completed))  
     {
    	    description=m_pi.getSummary();
    	    System.out.println(".getLogInfo()"+m_pi.getLogInfo());
    	    System.out.println(".getSummary()"+m_pi.getSummary());
		    description=Msg.parseTranslation(ctx, description);		    
		    setDescription(description); 
		    
		     ord.setDescription(description);
		     ord.save();
		   
			info="\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"+salesOrderDocNo_str+"</b></font>";
		    info=info+"Completed \n"+description;
		    isSave = true;
     } 
      */ 
	}	
	
	private ArrayList product_AttributeIns_ID(int m_pro_ID,BigDecimal qty){
		ArrayList attributeset =new ArrayList();
		attributeset.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( " SELECT s.M_Locator_ID,s.M_AttributeSetInstance_ID, coalesce(sum( s.qtyonhand ) ,0)  AS QtyAvailable  FROM  M_StorageOnhand s" + 
				" WHERE s.AD_Org_ID= " +AD_Org_ID +
				" AND s.AD_Client_ID= " +AD_Client_ID
				+ " AND s.M_Product_ID ="+m_pro_ID
				+ "  and s.M_Locator_ID="+M_Locator_ID
				+ " and s.M_AttributeSetInstance_ID>0 " + 
				" group by s.M_Locator_ID,s.M_AttributeSetInstance_ID order by s.M_AttributeSetInstance_ID" );
				
				/*
				
				+ "SELECT s.M_Locator_ID,s.M_AttributeSetInstance_ID, " +
				"coalesce(sum( s.qtyonhand ) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				//" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +loginWarHouse +
				" AND l.M_Locator_ID=" +M_Locator_ID +
				" and s.M_AttributeSetInstance_ID!=0"+
			//	" and asi.M_AttributeSetInstance_ID!=0"+
			//	"  and s.qtyonhand!=0 "+
				" group by s.M_Locator_ID,s.M_AttributeSetInstance_ID " +
				"order by s.M_AttributeSetInstance_ID");
*/
		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if((rs.getBigDecimal(3)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));
			
					System.out.println("order Product----------------------"+line);
					attributeset.add(line);
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return attributeset;
	
	}
	/**
	 * @Rifat 25 Nov 2014
	 * @param M_Product_ID
	 * @return
	 */

	private BigDecimal getMCostPrice(int M_Product_ID){

		BigDecimal unitprice=Env.ZERO;
		BigDecimal currentcostprice=Env.ZERO;
		
		int count=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//sql = new StringBuffer("");
		sql.append(
				
				"SELECT"+ 
				//-- Product
				//" currentcostprice" blocked for std
				"  sum(coalesce(currentcostprice+currentcostpricell,0))  "+  //1,2
				" FROM M_Cost"+
				" WHERE AD_Org_ID=" +AD_Org_ID+
				" AND M_Product_ID =" +M_Product_ID+
				" AND M_CostElement_ID not in (1000001,1000005) "
				+" and AD_Client_ID=" +AD_Client_ID
				+" AND M_AttributeSetInstance_ID=0 "
				+ "AND C_AcctSchema_ID=1000000 " +
				" AND M_CostType_ID=1000000 " +
				" " +
				"" 
						
				/*
				"SELECT"+ 
				//-- Product
				//" currentcostprice" blocked for std
				" round(sum(coalesce(currentcostprice+currentcostpricell,0)),4) "+  //1,2
				" FROM M_Cost"+
				" WHERE AD_Client_ID=" +AD_Client_ID+
				"     AND AD_Org_ID="+AD_Org_ID+" " +
				" AND M_CostElement_ID not in (1000001,1000005) AND M_Product_ID =" +M_Product_ID+
				" AND M_AttributeSetInstance_ID=0 " +
				" AND C_AcctSchema_ID=1000000 " +
				" AND M_CostType_ID=1000000 " +
				" " +
				"" 
				*/
				);
		System.out.println("isReasonablePrice sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					currentcostprice=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			/////
			pstmt = null;   //22 Feb 11				
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			return unitprice;
		}
		/*
		if(currentcostprice.compareTo(Env.ZERO)!=0)
		{	
			unitprice=currentcostprice.add(currentcostprice.multiply(new BigDecimal(".05")));
			unitprice=unitprice.setScale(2, RoundingMode.HALF_DOWN);
		}
		*/
		return currentcostprice;
	}
	
	private BigDecimal getVarianceCostPrice(int M_Product_ID, int M_AttributeSetInstance_ID,BigDecimal trxQty){
		BigDecimal currentcostprice=Env.ZERO;
		BigDecimal currentqty=Env.ZERO;
		BigDecimal SalesPrice=Env.ZERO;
		
		int count=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//sql = new StringBuffer("");
		sql.append(
				
				" select COALESCE((currentcostprice+currentcostpricell),0),currentqty from t_costvariance "
				+ " where ad_org_id="+AD_Org_ID
				+ " and m_product_Id="+M_Product_ID
				+ " and M_AttributeSetInstance_ID=" +M_AttributeSetInstance_ID+ 
				"");
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					currentcostprice=rs.getBigDecimal(1);
					currentqty=rs.getBigDecimal(2);
					if(currentcostprice.compareTo(Env.ZERO)==0 || currentqty.compareTo(Env.ZERO)==0) {
						continue;
					}
					else {
						if(currentqty.compareTo(trxQty)==-1) {
							BigDecimal value=currentcostprice.multiply(currentqty);
							value=value.divide(trxQty,10, BigDecimal.ROUND_HALF_DOWN);
							SalesPrice=SalesPrice.add(value);
						}
						else{
							SalesPrice=SalesPrice.add(currentcostprice);
						}
					}
				}
			rs.close();
			pstmt.close();
			/////
			pstmt = null;   //22 Feb 11				
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			return SalesPrice;
		}
		return SalesPrice;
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
		bpartnerField.removeAllItems();
		KeyNamePair[] bpartnerKeyNamePair = getBPartners(AD_Org_ID);
		for (int i = 0; i < bpartnerKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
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
	 * @date 11 Aug 09
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}

	/*
	 * 11 Aug 09
	 * priceCalculation
	 * Calculate current price of a product
	 */
	public BigDecimal priceCalculation(int M_Product_ID,int M_AttributeSetInstance_ID)
	{
		BigDecimal totalPrice=Env.ZERO;
		BigDecimal productCost=Env.ZERO;
		productCost=getProductCost(M_Product_ID,M_AttributeSetInstance_ID);
		//C_KFG_org_parameters cKFG_org_parameters=new C_KFG_org_parameters(ctx, null,trxName);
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
	
	/*
	 * 10 Aug 09
	 * getProductCost
	 * get the Cost of a product by accounting schema
	 */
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
		currentCost=mCost.getCurrentCost (product,M_AttributeSetInstance_ID,as, AD_Org_ID, costingMethod,Env.ONE, 0,zeroCostsOK, null ,"",0);
		return currentCost;
	}

	/** Muntasim
	 * 	getPercentedValue
	 *	@param BigDecimal value
	 *  @param BigDecimal discount
	 *	@return BigDecimal percentedVal
	 *   Example:
	 *   if value  100 then percent val 2
	 *             1-------		 		2/100
	 *             300---------    		(2/100)*300
	 *
	 *
	 */
	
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
	
	/*
	 * 17 Aug 09 
	 * Print the shipments
	 */
	
	public void printShipment() 
	{
		//String b="Shipment/Receipt: 552234 ( - Counter Document: Shipment/Receipt=1004180) - Invoice: 101796 (- Counter Document: Invoice=1002882) - Counter Document: Order=803497";
		int firstPosition=0;
		int secondPosition=0;
		String documentNo="0";
		int M_InOut_ID = 0;
		StringBuffer sql = new StringBuffer("");
		String str=getDescription();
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
			" documentno='"+documentNo+"' " +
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
					"SET Description='"+str+" ; "+userdescription+"' " +
					" WHERE " +
					" M_InOut_ID="+M_InOut_ID+"";
			//System.out.println("sql1::"+sql1);
			int no = DB.executeUpdate(sql1, null);
			System.out.println("no::"+no);

			rs.close();
			pstmt.close();
			//System.out.println("M_InOut_ID::"+M_InOut_ID);
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		System.out.println("M_InOut_ID="+M_InOut_ID);
		
		//M_InOut_ID=1006736;
		if(M_InOut_ID !=0)
		{
			System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.SHIPMENT, M_InOut_ID, false);
		}
		else
		{
			System.out.println("Not printed");
		}
	}
	
	/*
	 * @date 17 Aug 09
	 */
	public String getDescription()
	{
		return description;
	}
	
	/*
	 * @date 17 Aug 09
	 */
	public void setDescription(String desc)
	{
		description=desc;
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
				//-- Storage
				" sum(coalesce(s.qtyonhand ,0)) AS QtyAvailable" + //5  19 Nov 09
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id=1000001)" +// 05 May 10
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				" AND  p.isBom='Y' " + //05 May 10
				" group by s.M_Product_ID " +
				" having sum(coalesce(s.qtyonhand ,0)) <> 0 " +
				"");
		//System.out.println("getProductList2 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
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
					line.add(rs.getString(4));          						//================line3[available qty]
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
	private String isAvailableCurrentProducts() throws Exception

	{
		//System.out.println("\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n\n====================================================================================================");
		HashMap hm=new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				//MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,trxName);
				MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				String productName=product1.getValue();
				BigDecimal feedQty = Env.ZERO;
				String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				BigDecimal m_AvlQty=m_AvlQty=new BigDecimal(m_AvlQty_str);
				feedQty=m_AvlQty;
				String key=""+M_Product_ID1;
				hm.put(key, feedQty);
			}
		}
		
		String shortage_msg="";
		int productId=0;
		String availableQty_str="";
		BigDecimal availableQty=Env.ZERO;
		ArrayList productList=this.getProductList2(AD_Org_ID,M_Locator_ID); // 11 May 10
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
	
	
	
	/*
	 * isPriceTolerenced
	 * @author Muntasim
	 * @date 09 Aug 10
	 */
	private String isPriceTolerenced_old(HashMap hm,MProduct m_product,BigDecimal m_qty) throws Exception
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
		
		System.out.println("m_product::"+m_product.getM_Product_ID()+"m_product:::::::::"+m_product.getValue());
		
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
					" WHERE AD_Client_ID=" +AD_Client_ID+
					"     AND AD_Org_ID="+AD_Org_ID+" " +
					" AND M_Product_ID in ("+productIdStr+")" +
					" AND C_AcctSchema_ID=1000000 " +
					" AND M_CostType_ID=1000000 " +
					" AND M_CostElement_ID=1000001 " +
					" AND M_AttributeSetInstance_ID=0 " +
					"" 
					);
			//System.out.println("isReasonablePrice sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
							//System.out.println("product_id:"+product_id+"currentcostprice: "+currentcostprice+"reqQty:"+reqQty+"   lineprice:"+lineprice);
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
		System.out.println("totalprice::"+totalprice+"m_qty::"+m_qty+"unitprice"+unitprice);
		BigDecimal costTolerance=Env.ZERO;
		//26 Oct 10
		//Getting the production list price for the produced product 
		BigDecimal list_price=Env.ZERO;
		BigDecimal limit_price=Env.ZERO;
		int m_pricelist_version_id=1001401;
		String sql = "SELECT "
			+ " pricelist,pricelimit"
			+ " FROM m_productprice "
			+ " WHERE " 
			+ " m_product_id='"+m_product.getM_Product_ID()+"' " 
			+ " AND AD_Client_ID="+1000000
			+ " AND m_pricelist_version_id="+m_pricelist_version_id;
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
			retMsg="Cost Tolerance Value is missing for "+m_product.getValue()+".";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if(costTolerance.compareTo(Env.ZERO)< 0)
		{
			retMsg="Cost Tolerance Value can tot be negative for "+m_product.getValue()+"";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if(unitprice.compareTo(costTolerance)> 0)
		{
			retMsg="Production cost exceeds  cost tolerance value for "+m_product.getValue()+".\nPlz check your raw material prices & contact with System Admin.";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice+"=======unitprice.compareTo(costTolerance)"+unitprice.compareTo(costTolerance));
			return retMsg;
		}
		//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
		return retMsg;
	}
	
	/*
	 * isPriceTolerenced
	 * @author Muntasim
	 * @date 22 Dec 10
	 */
	private String isPriceTolerenced(HashMap hm,MProduct m_product,BigDecimal m_qty,int m_pricelist_version_id) throws Exception
	{

		String  retMsg="";
		BigDecimal totalprice=Env.ZERO;
		BigDecimal unitprice=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				//-- Product
				" currentcostprice,m_product_id"+  //1,2
				" FROM M_Cost"+
				" WHERE AD_Client_ID=" +AD_Client_ID+
				"     AND AD_Org_ID="+AD_Org_ID+" " +
				" AND M_Product_ID =" +m_product.get_ID()+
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
					System.out.println(rs.getBigDecimal(1));
					totalprice=rs.getBigDecimal(1).multiply(m_qty);
				}
			rs.close();
			pstmt.close();
			/////
			pstmt = null;   //22 Feb 11				
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	
		if(m_qty.compareTo(Env.ZERO)!=0)
		{	
			unitprice=totalprice.divide(m_qty, 10, BigDecimal.ROUND_HALF_UP);
			unitprice=unitprice.add(unitprice.multiply(new BigDecimal(".05")));
		}
		System.out.println("totalprice::"+totalprice+"m_qty::"+m_qty+"unitprice"+unitprice);
		BigDecimal costTolerance=Env.ZERO;
		//26 Oct 10
		//Getting the production list price for the produced product 
		BigDecimal list_price=Env.ZERO;
		BigDecimal limit_price=Env.ZERO;
		//int m_pricelist_version_id=1001400;
		String sql1 = "SELECT "
			+ " pricelist,pricelimit"
			+ " FROM m_productprice "
			+ " WHERE m_pricelist_version_id="+m_pricelist_version_id
			+ " AND m_product_id='"+m_product.getM_Product_ID()+"' " 
			+ " AND AD_Client_ID="+1000000;
		System.out.println(" sql"+sql1);
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql1, null);
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				limit_price= rs.getBigDecimal(2);
			}
			rs.close ();
			pstmt.close ();
			///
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
			retMsg="Cost Tolerance Value is missing for "+m_product.getValue()+".";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if(costTolerance.compareTo(Env.ZERO)< 0)
		{
			retMsg="Cost Tolerance Value can tot be negative for "+m_product.getValue()+"";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if(unitprice.compareTo(costTolerance)> 0)
		{
			retMsg="Transfer cost exceeds tolerance value for "+m_product.getValue()+".\nPlz contact with Costing Department.";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice+"=======unitprice.compareTo(costTolerance)"+unitprice.compareTo(costTolerance));
			return retMsg;
		}
		costTolerance=limit_price;
		System.out.println("unitprice::"+unitprice+"costTolerance::"+costTolerance);
		if(costTolerance.compareTo(Env.ZERO)== 0)
		{
			retMsg="Cost Tolerance Value is missing for "+m_product.getValue()+".";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if(costTolerance.compareTo(Env.ZERO)< 0)
		{
			retMsg="Cost Tolerance Value can tot be negative for "+m_product.getValue()+"";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
			return retMsg;
		}
		if(unitprice.compareTo(costTolerance)< 0)
		{
			retMsg="Transfer cost lower than tolerance value for "+m_product.getValue()+".\nPlz contact with Costing Department.";
			//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice+"=======unitprice.compareTo(costTolerance)"+unitprice.compareTo(costTolerance));
			return retMsg;
		}
		//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
		return retMsg;
	
	}

	public int getpricelistVersion(int M_pricelist_ID){
		int M_pricelistVersion_ID=0;
		
		// Start Processes 
		String sql = " select M_PriceList_Version_ID from M_PriceList_Version pv" +
				" join M_pricelist p on(pv.M_PriceList_ID=p.M_PriceList_ID)" +
				" where  pv.M_PriceList_ID="+M_pricelist_ID+
				" AND pv.isactive='Y' ";

	 try
	    {
		PreparedStatement pstmt = DB.prepareStatement(sql, null);
		//pstmt.setInt(1, m_AD_Process_ID);
		ResultSet rs = pstmt.executeQuery();
		if (rs.next())
		{
			M_pricelistVersion_ID = rs.getInt(1);
		}
	
		rs.close();
		pstmt.close();
	}
	catch (SQLException e)
	{
		log.log(Level.SEVERE, sql, e);
	}
		
		return M_pricelistVersion_ID;
	}
	
	public int getIC_Transferpricelist(){
			int M_pricelist_ID=0;
			String sql = "SELECT M_PriceList_ID,Name  FROM  M_PriceList  " +
						"WHERE  AD_Client_ID="+AD_Client_ID
						+" AND Name='Transfer Pricelist' AND isActive='Y' ";
		 try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql, null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					M_pricelist_ID = rs.getInt(1);
				}
			
				rs.close();
				pstmt.close();
			}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql, e);
		}
			
			return M_pricelist_ID;
		}
	
	private BigDecimal getICTransferPricelist(int M_Product_ID,int m_pricelist_version_id) throws Exception
	{
		BigDecimal unitprice=Env.ZERO;
		//Getting the IC Transfer Pricelist price for the produced product 
		BigDecimal list_price=Env.ZERO;
		BigDecimal limit_price=Env.ZERO;
		//int m_pricelist_version_id=1001402;    //masud pc
		//int m_pricelist_version_id=1004245 ; // Transfer Pricelist Version
		
		String sql = "SELECT "
			+ " pricelist,pricelimit"
			+ " FROM m_productprice "
			+ " WHERE m_pricelist_version_id="+m_pricelist_version_id
			+ " AND m_product_id='"+M_Product_ID+"' " 
			+ " AND AD_Client_ID="+1000000;
		
		System.out.println(" sql"+sql);
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				unitprice=list_price;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		return unitprice;
	}
	/*
	 * getInterTransferPrice
	 * @author Muntasim
	 * @date 22 Dec 10
	 */
	private BigDecimal getInterTransferPrice(int M_Product_ID) throws Exception
	{
		BigDecimal unitprice=Env.ZERO;
		//Getting the transfer list price for the produced product 
		BigDecimal list_price=Env.ZERO;
		BigDecimal limit_price=Env.ZERO;
		//int m_pricelist_version_id=1001402;    //masud pc
		int m_pricelist_version_id=1004245;     //Transfer Pricelist Version
		
		String sql = "SELECT "
			+ " pricelist,pricelimit"
			+ " FROM m_productprice "
			+ " WHERE m_pricelist_version_id="+m_pricelist_version_id
			+ " AND m_product_id='"+M_Product_ID+"' " 
			+ " AND AD_Client_ID="+1000000;
			
		System.out.println(" sql"+sql);
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				list_price = rs.getBigDecimal(1);
				unitprice=list_price;
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		return unitprice;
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
	//================= SameGrandParent
	 public boolean calculateIntercompany(int ad_org_id,int bp_org_id)
    {
		 boolean intra= true;		 
		String sql ="select find_interintra("+ad_org_id+","+bp_org_id+") ";
		 int count = DB.getSQLValue(null, sql);
		 if(count==0) intra= false;
		 else if(count>0) intra= true;
	
		 return intra;
    }

}
