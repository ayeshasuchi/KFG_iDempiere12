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
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.SalesToAgentTest;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.minigrid.ColumnInfo;
import org.compiere.minigrid.IDColumn;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.sysnova.model.KfgDiscountCalc;
import org.sysnova.model.MOrderExt;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRole;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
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

//##################### Start: T20 ##################

/*
 
import org.compiere.grid.ed.VPAttribute1;
import org.compiere.process.DocAction;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.sysnova.webui.window.FDialog1;
import org.adempiere.webui.component.ListModelTable;
 * */
//##################### End: T20 ####################

/*
 * 
 * This WIntercompanyBirdSales is for Sales
 * @date 30 Sep 09 Muntasim
 * @version v 1.0   2009/10/05 11:00 AM  Muntasim
 * @version v 1.1   2009/10/17 02:47 PM
 * @version v 1.1.1 2009/11/19 03:26 PM
 * @version v 1.2   2009/11/25 04:49 PM
 * @version v 1.2.1beta 2009/12/14 03:30 PM  
 *  
 */
public class WSalesToAgentTest extends SalesToAgentTest implements IFormController,EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WSalesToAgentTest.class);
	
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
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName="AgentSales";
	String trxName=Trx.createTrxName("KAgntSl"); // 18 Nov 09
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
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow=null;
	Row productColRow=null;
	Row summaryRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	String versionNo="v 1.2.1beta 2009/12/14"; //14 Dec 09 03.30 PM
	//int AD_Client_ID=0;//10 Aug 09
	int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
	int orgID=0; //11 Aug 09
	boolean isEntered=false; // 29 July 09
	private String description;// 18 Aug 09
	int PriceListID=0;
	private HashMap summaryMap=new HashMap(); //12 Oct 09
	Grid summaryLayout = GridFactory.newGridLayout(); //03 Nov 09
	Rows summaryRows = summaryLayout.newRows();//03 Nov 09
	HashMap m_discountMap=new HashMap();
	private Listbox productCategoryField = new Listbox();//08 Nov 09
	private int productCategory_ID=0;
	private Listbox productField = new Listbox();//
	private int productField_ID=0;
	Label productLabel=new Label("Product:");
	/////////////////////////////////////////////////////////////
	
	public WSalesToAgentTest()
	{
		System.out.println("---------init form-----------------");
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
		dateLabel.setText("SalesDate");
		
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
		
		
		//product category
		Label productCategoryLabel=new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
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
		
		row1 = rows.newRow();
		bpartnerField.removeAllItems();
		KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
		bpartnerField.setClass("div.z- listbox -pgi-b ");
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		bpartnerField.setWidth("220px");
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
		
		//product 
		productField.setRows(1);
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1000044, "310000A"));
		list1.add(new KeyNamePair(1000045, "310000B"));
		list1.add(new KeyNamePair(1000046, "310000BP"));
		list1.add(new KeyNamePair(1000047, "310000C"));
		list1.add(new KeyNamePair(1002233, "320000A"));
		list1.add(new KeyNamePair(1002235, "320000B"));
		list1.add(new KeyNamePair(1002234, "320000BP"));
		list1.add(new KeyNamePair(1002236, "320000C"));
		list1.add(new KeyNamePair(1002237, "330000A"));
		list1.add(new KeyNamePair(1002239, "330000B"));
		list1.add(new KeyNamePair(1002238, "330000BP"));
		list1.add(new KeyNamePair(1002240, "330000C"));
		list1.add(new KeyNamePair(1000048, "340000A"));
		list1.add(new KeyNamePair(1000049, "340000B"));
		list1.add(new KeyNamePair(1000050, "340000BP"));
		list1.add(new KeyNamePair(1000051, "340000C"));
		list1.add(new KeyNamePair(1008024, "350000A"));
		list1.add(new KeyNamePair(1008025, "350000B"));
		list1.add(new KeyNamePair(1008026, "350000BP"));
		list1.add(new KeyNamePair(1008027, "350000C"));
		list1.add(new KeyNamePair(1001514, "216000"));

        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		row1.appendCellChild(productLabel,1);
		row1.appendCellChild(productField,2);
		productLabel.setVisible(false);
		productField.setVisible(false);	
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);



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
		dateLabel.setText("SalesDate");

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();;
		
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
//			if(wareHouseKeyNamePair[i].getKey() !=-1)
//			{
//				wareHouseId=wareHouseKeyNamePair[1].getKey();
//			}
		}
		//
//		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
//		{	
//			wareHouseField.setSelectedIndex(1);
//		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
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
		
		//product category
		Label productCategoryLabel=new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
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

		row1 = rows.newRow();
		//Date 
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		bpartnerField.removeAllItems();
		KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		bpartnerField.setWidth("220px");
		
		for (int i = 0; i < bpartnerKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
		}
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField,2);
		
		row1 = rows.newRow();
		//product 
		Label productLabel=new Label("Product:");
		productField.setRows(1);
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1000044, "310000A"));
		list1.add(new KeyNamePair(1000045, "310000B"));
		list1.add(new KeyNamePair(1000046, "310000BP"));
		list1.add(new KeyNamePair(1000047, "310000C"));
		list1.add(new KeyNamePair(1002233, "320000A"));
		list1.add(new KeyNamePair(1002235, "320000B"));
		list1.add(new KeyNamePair(1002234, "320000BP"));
		list1.add(new KeyNamePair(1002236, "320000C"));
		list1.add(new KeyNamePair(1002237, "330000A"));
		list1.add(new KeyNamePair(1002239, "330000B"));
		list1.add(new KeyNamePair(1002238, "330000BP"));
		list1.add(new KeyNamePair(1002240, "330000C"));
		list1.add(new KeyNamePair(1000048, "340000A"));
		list1.add(new KeyNamePair(1000049, "340000B"));
		list1.add(new KeyNamePair(1000050, "340000BP"));
		list1.add(new KeyNamePair(1000051, "340000C"));
		list1.add(new KeyNamePair(1008024, "350000A"));
		list1.add(new KeyNamePair(1008025, "350000B"));
		list1.add(new KeyNamePair(1008026, "350000BP"));
		list1.add(new KeyNamePair(1008027, "350000C"));
		list1.add(new KeyNamePair(1001514, "216000"));

        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		row1.appendCellChild(productLabel,1);
		row1.appendCellChild(productField,2);
		productLabel.setVisible(false);
		productField.setVisible(false);	
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);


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
		grpSelectionPanel = new Groupbox();
		grpSelectProd = new Groupbox();

		orgLabel.setValue("Org"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		bpartnerLabel.setValue("BussinessPartner");
		dateLabel.setText("SalesDate");
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();;
		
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

		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		if(wareHouseKeyNamePair.length ==1 && locatorKeyNamePair.length==1)
		{
			locatorField.setSelectedIndex(1);	
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		
		//product category
		Label productCategoryLabel=new Label("ProductCategory:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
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

		//Description
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		bpartnerField.removeAllItems();
		KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		bpartnerField.setWidth("220px");
		for (int i = 0; i < bpartnerKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
		}
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField,2);

		row1 = rows.newRow();
		//product 
		//Label productLabel=new Label("Product:");
		productField.setRows(1);
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1000044, "310000A"));
		list1.add(new KeyNamePair(1000045, "310000B"));
		list1.add(new KeyNamePair(1000046, "310000BP"));
		list1.add(new KeyNamePair(1000047, "310000C"));
		list1.add(new KeyNamePair(1002233, "320000A"));
		list1.add(new KeyNamePair(1002235, "320000B"));
		list1.add(new KeyNamePair(1002234, "320000BP"));
		list1.add(new KeyNamePair(1002236, "320000C"));
		list1.add(new KeyNamePair(1002237, "330000A"));
		list1.add(new KeyNamePair(1002239, "330000B"));
		list1.add(new KeyNamePair(1002238, "330000BP"));
		list1.add(new KeyNamePair(1002240, "330000C"));
		list1.add(new KeyNamePair(1000048, "340000A"));
		list1.add(new KeyNamePair(1000049, "340000B"));
		list1.add(new KeyNamePair(1000050, "340000BP"));
		list1.add(new KeyNamePair(1000051, "340000C"));
		list1.add(new KeyNamePair(1008024, "350000A"));
		list1.add(new KeyNamePair(1008025, "350000B"));
		list1.add(new KeyNamePair(1008026, "350000BP"));
		list1.add(new KeyNamePair(1008027, "350000C"));
		list1.add(new KeyNamePair(1001514, "216000"));

        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		row1.appendCellChild(productLabel,1);
		row1.appendCellChild(productField,2);
		productLabel.setVisible(false);
		productField.setVisible(false);	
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
					+" And isintransit = 'N' "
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
		
		String sql = "";
		String qryExt="";
		String description="";
		String regionAgentGroupName="";
		if(Org_ID !=0)
		{	
			String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
			//System.out.println("AD_Role_Name"+AD_Role_Name);
			if(AD_Role_Name.equals("Feed Sales"))
			{
				String AD_User_ID=Env.getContext(Env.getCtx(), "#AD_User_ID");
				qryExt="ad_org_id=(select ad_org_id from ad_user where AD_User_ID="+AD_User_ID+")";	
			}
			else
			{
				qryExt="ad_org_id="+Org_ID;	
			}
			sql="select description from ad_org where "+qryExt; 
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					description=rs.getString(1);      
				}
			rs.close();
			pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		
		qryExt="";
		if(description.contains(","))
		{
			StringTokenizer st = new StringTokenizer(description,",");
			while(st.hasMoreTokens()) 
			{
				regionAgentGroupName = st.nextToken();
				qryExt=qryExt+" name like '%"+regionAgentGroupName+"%' or";
			}
			
			if(!qryExt.equals("") && qryExt.endsWith("or"))
			{
				qryExt=qryExt.substring(0, qryExt.length()-2);
			}
		}
		else
		{
			regionAgentGroupName=description;
			qryExt=qryExt+" name like '%"+regionAgentGroupName+"%'";
		}
		sql = ""+
			" select " +
			" c_bpartner_id,value||' ['|| name ||']' "+
			" from " +
			" c_bpartner " +
			" WHERE " + 
			" c_bp_group_id in (select c_bp_group_id from c_bp_group where "+qryExt+")" +
			" order by value" +
			""
			;
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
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
					+" And isintransit = 'N' "
					+" ORDER BY Value";	//17 June 09
			;
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	
	
	
	/**	Table Column Layout Info			*/
	private ColumnInfo[] s_layout1 = new ColumnInfo[] 
	{
		new ColumnInfo(" ", "s.M_Product_ID", IDColumn.class),
		//new ColumnInfo(Msg.translate(Env.getCtx(), "value"), "p.Value", String.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "Product"), "p.value", KeyNamePair.class, "s.M_Product_ID"),
		new ColumnInfo(Msg.translate(Env.getCtx(), "description"), "asi.description", KeyNamePair.class, "s.M_AttributeSetInstance_ID"),
		new ColumnInfo(Msg.translate(Env.getCtx(), "AvalableQty"), "(coalesce(s.qtyonhand ,0))", String.class),
		//new ColumnInfo(Msg.translate(Env.getCtx(), "SalesQty"), "0", BigDecimal.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "SalesQty"), "0", BigDecimal.class, false, false, null),
		
		//new ColumnInfo(" description", "asi.description", String.class),
		
		//new ColumnInfo(Msg.translate(Env.getCtx(), "Product"), "s.M_Product_ID", Integer.class),
		//new ColumnInfo(" ", "asi.M_AttributeSet_ID", IDColumn.class),
	};
	
	
	/**	Table Column Layout Info			*/
	private ColumnInfo[] s_layout2 = new ColumnInfo[] 
	{
		new ColumnInfo(" ", "s.M_Product_ID", IDColumn.class),
		//new ColumnInfo(Msg.translate(Env.getCtx(), "value"), "p.Value", String.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "Product"), "p.value", KeyNamePair.class, "s.M_Product_ID"),
		//new ColumnInfo(Msg.translate(Env.getCtx(), "description"), "asi.description", KeyNamePair.class, "s.M_AttributeSetInstance_ID"),
		new ColumnInfo(Msg.translate(Env.getCtx(), "AvalableQty"), "sum(coalesce(s.qtyonhand ,0))", String.class),
		//new ColumnInfo(Msg.translate(Env.getCtx(), "SalesQty"), "0", BigDecimal.class),
		new ColumnInfo(Msg.translate(Env.getCtx(), "SalesQty"), "0", BigDecimal.class, false, false, null),
		
		//new ColumnInfo(" description", "asi.description", String.class),
		
		//new ColumnInfo(Msg.translate(Env.getCtx(), "Product"), "s.M_Product_ID", Integer.class),
		//new ColumnInfo(" ", "asi.M_AttributeSet_ID", IDColumn.class),
	};

	/**	From Clause							*/
	private String s_sqlFrom = "M_StorageOnhand s"
		+ " INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"
		+ " INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"
		+ " LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)";
	/** Where Clause						*/
	//private static String s_sqlWhere = " s.AD_Org_ID=?  AND s.M_Locator_ID=? " ;
	private String s_sqlWhere = "";
	private String s_sqlWhere1 = " s.AD_Org_ID=?  AND s.M_Locator_ID=? AND s.M_Product_ID=?" +
			"AND (s.QtyOnHand) !=0   And l.isintransit = 'N' " ;
	private String s_sqlWhere2 = " s.AD_Org_ID=?  AND s.M_Locator_ID=? And l.isintransit = 'N' " +
	 " and s.M_Product_ID not in"+ 
		"("+
		" select m_product_id from m_product p,m_product_category pc"+ 
		" where "+
		" p.m_product_category_id =pc.m_product_category_id and"+ 
		" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') )"+
		" )";
	;
	//private static String s_sqlWhereWithoutWarehouse = " s.M_Product_ID=?";
	private String s_sqlWhereWithoutWarehouse = "";

	private String	m_sqlNonZero = " AND ((s.QtyOnHand)!=0)";
	private String	m_sqlMinLife = "";
	private WListbox 			m_table = new WListbox();
	private String				m_sql;
	/**
	 * 	Refresh Query
	 */
	private void refresh()
	{
		String sql = m_sql;
		//
		log.finest(sql);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		//sql=sql+" LIMIT 10 OFFSET 20";
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			System.out.println("AD_Org_ID::"+AD_Org_ID+"M_Locator_ID::"+M_Locator_ID+"productField_ID:"+productField_ID);
			System.out.println("sqllllllllllllllllllllllllllllllllllllllllllllllllllll"+sql);
			pstmt.setInt(1, AD_Org_ID);
			pstmt.setInt(2, M_Locator_ID);
			if(productCategory_ID==1) 
			{
				if(productField_ID >0)
				{
					pstmt.setInt(3, productField_ID);
				}
			}
			//pstmt.setInt(3, 1000046);
			rs = pstmt.executeQuery();
			//System.out.println("rs------------------"+rs.getFetchSize());
			m_table.loadTable(rs);
			m_table.autoSize();
			log.log(Level.SEVERE, sql);
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		//enableButtons();
	}	//	refresh

	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private int			 		m_M_Warehouse_ID;
	private void createMainPanel ()
	{
		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
		grpSelectProd.getChildren().clear();
		//m_table.clear();
		m_table.clearTable();
		String OrderbyExt="";
		String qryExt="";
		ColumnInfo[] s_layout=null;
		System.out.println("productCategory_ID::"+productCategory_ID);
		if(productCategory_ID==1) 
		{
			if(productField_ID >0)
			{
				s_sqlWhere=s_sqlWhere1;
			}
			OrderbyExt=" ORDER BY p.value";
			s_layout=s_layout1;
		}
		else if(productCategory_ID==2)
		{
			s_sqlWhere=s_sqlWhere2;
			qryExt="" +
			 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
			 " HAVING sum (s.QtyOnHand) !=0";
			OrderbyExt=" ORDER BY p.value";
			s_layout=s_layout2;
		}
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		Caption title = new Caption("Products In Location");
		grpSelectProd.appendChild(title);
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:160px; width:100%; overflow:auto");
		if(AD_Org_ID >0 && M_Locator_ID >0)
		{	
			productListPanel.appendChild(m_table);
			//m_table.setWidth("100%");
			
			if(s_layout !=null)
			{
				
				m_sql = m_table.prepareTable (s_layout, s_sqlFrom, 
						s_sqlWhere, true, "s")
					+ qryExt 	
					+ OrderbyExt;	
				//	oldest, smallest first
				m_table.addEventListener(Events.ON_SELECT, this);
				m_table.autoSize();
				refresh();
			}
		}

		/*
		log.config(": " + m_product);
		this.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		
		this.appendChild(grpSelectionPanel);
		this.appendChild(grpSelectProd);
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		
		Caption title = new Caption("Products In Location");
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
		*/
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
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}
		
		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}

		Timestamp now = new Timestamp(System.currentTimeMillis());
		System.out.println("----now1----"+now);

		if(productCategory_ID==1) 
		{
			productList=this.getProductListWithAttribute(AD_Org_ID,M_Locator_ID);
		}
		else if(productCategory_ID==2)
		{
			productList=this.getProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);
		}

		//productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Product");
			productColRow.appendCellChild(t,2);
			productColRow.appendCellChild(t,2);
			if(productCategory_ID==1)
			{
				t=new Label("AttributeSetInstance");
				productColRow.appendCellChild(t,2);
			}

//			t=new Label("AttributeSetInstance");
//			productColRow.appendChild(t);
			t=new Label("AvalableQty");
			productColRow.appendCellChild(t,2);
			t=new Label("SalesQty");
			productColRow.appendCellChild(t,2);
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:160px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			now = new Timestamp(System.currentTimeMillis());
			System.out.println("----now2----"+now);
			
			
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
				//if(productCategory_ID==1)
				{
					//11 Oct 09
					 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					 if(m_AvlQty.signum()>-1)
					 {	 
						 total_AvlQty=total_AvlQty.add(m_AvlQty);
					 }
				}
//				//11 Oct 09
//				 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
//				 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
//				 if(m_AvlQty.signum()>-1)
//				 {	 
//					 total_AvlQty=total_AvlQty.add(m_AvlQty);
//				 }
			}
			now = new Timestamp(System.currentTimeMillis());
			System.out.println("----now3----"+now);
			if(productCategory_ID==1)
			{	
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
				      t.setStyle("color:blue;font-size:8pt");
				      summaryRow.appendChild(t);
				    }
				}
				productListPanel.appendChild(summaryLayout);
			}
			now = new Timestamp(System.currentTimeMillis());
			System.out.println("----now4----"+now);

			log.fine("#" + productList.size());
		}
	}	//	addBOMLines

//	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
//	{
//		ArrayList data=new ArrayList();
//		StringBuffer sql = new StringBuffer("");
//		AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); // 11 Aug 09
//		sql = new StringBuffer("");
//		sql.append(
//		"SELECT"+ 
//		//-- Product
//		" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
//		//--  Locator
//		" s.M_Locator_ID, "+// 4
//		//-- Storage
//		//" s.QtyOnHand-s.QtyReserved AS QtyAvailable,"+ //5
//		" (coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable,"+ //5  19 Nov 09
//		//-- Instance
//		" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
//		" FROM M_Storage s"+
//		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
//		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
//		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
//		//get data by organization and location
//		" WHERE " +
//		" s.AD_Org_ID="+AD_Org_ID+" " +
//		" AND s.M_Locator_ID="+M_Locator_ID+" " +
//		" AND s.AD_Client_ID="+AD_Client_ID+"" +
//		// quantity can not be zero
//		 " AND  (coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0))!=0 " + //25 Nov 09
//		 "");
//		System.out.println("AgentSales :sql.toString()$$$$$$$$$$$$::"+sql.toString());
//		log.fine("InvSQL=" + sql.toString());
//			try
//			{
//				int count=0;
//				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
//				ResultSet rs = pstmt.executeQuery();
//				while (rs.next())
//				{
//					Vector<Object> line = new Vector<Object>();
//				    line.add(new Boolean(false));       //  line0-Selection===================0
//					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
//					line.add(pp);                                                //===========line1[product key pair]
//					line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
//					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
//					line.add(rs.getString(6));      //=================line4[attrib set from id]
//					data.add(line);
//					count++;
//					//System.out.println("count:"+count);
//					if(count==200)
//						break;
//				}
//			rs.close();
//			pstmt.close();
//		}
//		catch (SQLException e)
//		{
//			log.log(Level.SEVERE, sql.toString(), e);
//		}
//
//		//System.out.println("data::"+data);
//		return data;
//	}

	


	public ArrayList getProductListWithAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sqlExt1="";
		if(productField_ID >0)
		{
			sqlExt1=" AND s.M_Product_ID="+productField_ID;
		}
		else
		{
			sqlExt1=" "+
				 " and s.M_Product_ID in"+ 
					"("+
					" select m_product_id from m_product p,m_product_category pc"+ 
					" where "+
					" p.m_product_category_id =pc.m_product_category_id and"+ 
					" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') )"+
					" )";
		}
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
		"" +sqlExt1+
		//get filter by product category Bird
		 " AND  (s.QtyOnHand)!=0 " +
		 " order by p.Value" +
		"");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
		
		
//		m_sql = m_table.prepareTable (s_layout, s_sqlFrom, 
//				m_M_Warehouse_ID == 0 ? s_sqlWhereWithoutWarehouse : s_sqlWhere, false, "s")
//			+ " ORDER BY asi.GuaranteeDate, s.QtyOnHand";	//	oldest, smallest first
//	//
//	m_table.addEventListener(Events.ON_SELECT, this);
//	//
//	refresh();

		
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				int count=0;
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
					
					count++;
					//System.out.println("count:"+count);
					if(count==200)
						break;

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
		"SELECT"+ 
		//-- Product
		" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
		//--  Locator
		" s.M_Locator_ID, "+// 4
		//-- Storage
		//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable"+ //5
		" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable" + //5  19 Nov 09
		//-- Instance
		//" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		//" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get data by organization and location
		" WHERE " +
		"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		 " and p.M_Product_ID not in"+ 
			"("+
			" select m_product_id from m_product p,m_product_category pc"+ 
			" where "+
			" p.m_product_category_id =pc.m_product_category_id and"+ 
			//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like '%Bird%')"+
			" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') )"+
			" )" +
		 //" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
		 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
		 " HAVING sum (s.QtyOnHand) !=0" +
		 " order by p.Value" +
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
					line.add(rs.getString(5));      //  3-Qty available    		//================line2[available qty]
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
			availableQty=(String)productLine.get(2);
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
		label.setTooltiptext(productName);
		productRow.appendCellChild(label,2);
		if(productCategory_ID==1)
		{
			// add attrib from
			Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
			//labelAttributesetInstanceFrom.setWidth("20px");
			labelAttributesetInstanceFrom.setTooltiptext(""+attributesetInstanceFromId);
			productRow.appendCellChild(labelAttributesetInstanceFrom,2);
			m_attributesetInsFromList.add(attributesetInstanceFromId);
		}
		
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		Textbox salesQty = new Textbox();
		salesQty.setValue("0");
		salesQty.setWidth("70px");
		salesQty.setEnabled(selected);
		productRow.appendCellChild(salesQty,2);
		m_SalesQtyList.add(salesQty);
		
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
			salesQty.setEnabled(false);
		}
		else
		{
			//if(productCategory_ID==1)
			{
				//12 Oct 09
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
		
		ListItem listitemProductCategory = productCategoryField.getSelectedItem();
		Object productCategoryFieldvalue =null;
		KeyNamePair productCategoryFieldKeyNamePair = null;
		if (listitemProductCategory != null)
		{
			productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
			productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
			productCategory_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
		}

	    if(productCategory_ID==1)
	    {
	    	productLabel.setVisible(true);;
	    	productField.setVisible(true);
			ListItem listitemProduct = productField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemProduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemProduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				productField_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			System.out.println("productField_ID:::::::::::::::::::::::::::::::::::::::::::::::::::::::::"+productField_ID);
			
			if(productField_ID==-1)
				return;
	    }
	    else 
	    {
	    	productLabel.setVisible(false);
	    	productField.setVisible(false);	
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
			bpartnerField.removeAllItems();
			KeyNamePair[] bpartnerKeyNamePair = getBPartners(getOrgID());
			for (int i = 0; i < bpartnerKeyNamePair.length; i++)
			{
				bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
			}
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
				
				
				//04 June 09
				String givenMovementList_msg="<b><font size=1>Confirm Sales Qty.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr BGCOLOR='#C0C0C0'>" +
								"<td><font size=1>Product</font></td>" ;
							    if(productCategory_ID==1)
							    {
							    	givenMovementList_msg=givenMovementList_msg+"<td><font size=1>AttributeSetInstance</font></td>";
							    }
							    givenMovementList_msg=givenMovementList_msg+		
								"<td><font size=1>AvailableQty</font></td>" +
								"<td><font size=1>SalesQty</font></td>" +
								"<td><font size=1>Price</font></td>" +
								"<td><font size=1>TotalPrice</font></td>" +
							"</tr>";

				BigDecimal TotalQty=Env.ZERO;
				BigDecimal gradTotalPrice=Env.ZERO;
				String productName="";
				MProduct product1=null; 
				Timestamp dateOrdered = (Timestamp)dateField.getValue();
				
				HashMap hm=new HashMap();
				int C_BPartner_ID=0;
				//validations
				boolean isAtLeastOneSelected=false;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						TotalQty=Env.ZERO;
						isAtLeastOneSelected=true;
						int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
						product1 = new MProduct(Env.getCtx(),M_Product_ID,null);
						productName=product1.getName();
						 
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
						String mAttributeSetInstanceFromDesc="";
						if(productCategory_ID==1)
						{
							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
	
							MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
							mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();
						}
						int M_LocatorTo_ID =0;
						M_LocatorTo_ID=M_Locator_ID;
						if(M_LocatorTo_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select location for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
						//  BussinessPartner
						Object bpartnerFieldvalue =null;
						ListItem bpartnerFieldlistitem = bpartnerField.getSelectedItem();
						KeyNamePair bpartnerFieldKeyNamePair = null;
						//int C_BPartner_ID=0;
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
							if(C_BPartner_ID <= 0)//less than or equl
							{
								FDialog.error(m_WindowNo, form, "FillMandatory", "select Bussness Parner to whom you want to sell.");
								isEntered=false;// 29 July 09
								return;
							}
						}

						BigDecimal salesQty =Env.ZERO;
						try
						{
							salesQty = new BigDecimal(((Textbox)m_SalesQtyList.get(i)).getValue());
						}
						catch(Exception e111)
						{
							//NumberFormatException
							System.out.println("Exception:"+e111.getMessage());
							String msg="Give correct Entry for "+product1.getValue();
							if(!mAttributeSetInstanceFromDesc.equals(""))
								msg=msg+"["+mAttributeSetInstanceFromDesc+"]";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered=false;// 29 July 09
							return;
						}
						TotalQty=TotalQty.add(salesQty);
						//if (sales qty) > avlQty
						if(salesQty.compareTo(m_AvlQty)==1)
						{
							String msg="<font size=-2>Sales Qty  must be less than or equal to avlQty for "+product1.getValue()+"</font>";
							if(!mAttributeSetInstanceFromDesc.equals(""))
								msg="<font size=-2>Sales Qty  must be less than or equal to avlQty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered=false;// 29 July 09
							return;
						}
						if(salesQty.compareTo(Env.ZERO)<=0)
						{
							String msg="<font size=-2>Sales Qty can not be less than/equal Zero for "+product1.getValue()+"</font>";
							if(!mAttributeSetInstanceFromDesc.equals(""))
								msg="<font size=-2>Sales Qty can not be less than/equal Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]</font>";
							FDialog.error(m_WindowNo, form, "Error", msg);
							isEntered=false;// 29 July 09
							return;
						}
						try
						{
							PriceListID=getPriceListID(AD_Org_ID);
						}
						catch(Exception e111)
						{
							System.out.println("getPriceListID Exception:"+e111.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "PriceList Error.");
							isEntered=false;// 29 July 09
							return;
						}
						
						//02 Dec 09
						BigDecimal Qty=Env.ZERO;
						if(hm.containsKey(""+M_Product_ID))
						{
							String qty_str=(String)hm.get(""+M_Product_ID);
						    Qty=new BigDecimal(qty_str);
						    Qty=Qty.add(salesQty);
						}
						else
						{
							Qty=salesQty;
						}
						hm.put(""+M_Product_ID, ""+Qty);
						
						BigDecimal price=getProductPrice(PriceListID,M_Product_ID,C_BPartner_ID,salesQty,dateOrdered);
						BigDecimal totalPrice=Env.ZERO;
						totalPrice=salesQty.multiply(price);
						gradTotalPrice=gradTotalPrice.add(totalPrice);
						givenMovementList_msg=givenMovementList_msg+"" +
						"<tr>" +
							"<td BGCOLOR='#87AFC7'><font size=-2>"+productName+"</font></td>";
							if(productCategory_ID==1)
							{	
								givenMovementList_msg=givenMovementList_msg+"" +"<td BGCOLOR='#FFFF00'><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>";
							}
							givenMovementList_msg=givenMovementList_msg+
							"<td BGCOLOR='#4E9258'><font size=-2>"+m_AvlQty+"</font></td>" +
							"<td BGCOLOR='#66FFCC'><font size=-2>"+salesQty+"</font></td>" +
							"<td BGCOLOR='#66FFCC'><font size=-2>"+price+"</font></td>" +
							"<td BGCOLOR='#66FFCC'><font size=-2>"+totalPrice+"</font></td>" +
						"</tr>" 
							;
					}
				}

				System.out.println("hm::"+hm);
				HashMap hm1=null;
				String NotAvlQtyWithDiscountQty_msg="";
				String discount_msg="";
				boolean isPrinted_discount_msg=false;
				if(hm !=null && hm.size()>0)
				{	
					hm1=new HashMap();
					Vector v1=null;
					Iterator iterator = hm.keySet().iterator();
					while( iterator. hasNext() )
					{
						String prdctid_str=(String)iterator.next();
						String qty_str=(String)hm.get(prdctid_str);
						int prdctid=Integer.parseInt(prdctid_str);
						BigDecimal qtySum=new BigDecimal(qty_str);
						KfgDiscountCalc kfgDiscountCalc=new KfgDiscountCalc(prdctid,C_BPartner_ID,qtySum,true,PriceListID,dateOrdered);
						v1=kfgDiscountCalc.computeDiscount();
						int charge_id=0;
						String prdNam="";
						System.out.println("WSalesToAgent.java ====================completeIt"+v1);
						if(v1 !=null)
						{
							v1.add(8,""+M_Locator_ID);
							v1.add(9,""+charge_id);
							//Chk for totalAvl Qty with Discount  //03 Dec 09
							BigDecimal discountQty=new BigDecimal((String)v1.get(3)); //3 = discountQty
							BigDecimal discountedPrice=new BigDecimal((String)v1.get(0)); //3 = discountQty
							BigDecimal totalQty=qtySum.add(discountQty);
							if(summaryMap.containsKey(prdctid_str))
							{
								Vector v=(Vector)summaryMap.get(prdctid_str);
								
								BigDecimal qty1=Env.ZERO;
								prdNam=(String)v.get(0);
								qty1=(BigDecimal)v.get(1);
								System.out.println("qty1:"+qty1+"totalQty::"+totalQty+"qty1.compareTo(totalQty)::"+qty1.compareTo(totalQty));
								if(qty1.compareTo(totalQty)<0)
								{
									NotAvlQtyWithDiscountQty_msg=NotAvlQtyWithDiscountQty_msg+"Product:"+prdNam+"AvlQty:"+qty1+"QtyWithDiscount:"+totalQty+"\n";
								}
							}
							if(!isPrinted_discount_msg)
							{	
								discount_msg="" +
								"<tr>" +
								"<td>Product</td><td>DiscountQty</td><td>DiscountPrice</td>" +
								"</tr>" ;
								isPrinted_discount_msg=true;
							}
							
							if(!discount_msg.equals(""))
							{	
								discount_msg=discount_msg +
								"<tr>" +
								"<td>"+prdNam+"</td><td>"+discountQty+"</td><td>"+discountedPrice+"</td>" +
								"</tr>";
							}
						}
						hm1.put(prdctid_str, v1);
					}
				}
				System.out.println("WSalesToAgent.java ===hm1==="+hm1);
				//if no row selected
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered=false;// 29 July 09
					return;
				}
				//03 Dec 09
				if(!NotAvlQtyWithDiscountQty_msg.equals(""))
				{
					NotAvlQtyWithDiscountQty_msg="QtyInsufficient for Giving SalesQty With DiscountQty. \n"+NotAvlQtyWithDiscountQty_msg;
					FDialog.error(m_WindowNo, form, "Error", NotAvlQtyWithDiscountQty_msg);
					isEntered=false;
					return;
				}
				
				setDiscountMap(hm1);
				
				MPriceList mPriceList=null;
				MPriceListVersion mPriceListVersion=null;
				if(PriceListID>0)
				{
					mPriceList=new MPriceList(ctx,PriceListID,null);
					mPriceListVersion=mPriceList.getPriceListVersion(dateOrdered);
				}
				
				if(mPriceListVersion==null)
				{
					FDialog.error(m_WindowNo, form, "Error", "No PriceListVersion for the product Found On the Sales Date.Plz select correct Sales Date.");
					isEntered=false;// 29 July 09
					return;
				}
				
				
				givenMovementList_msg=givenMovementList_msg+"" +
				"<tr>" +
					"<td BGCOLOR='#339999' colspan=3><font size=-2>PriceListVer.:"+mPriceListVersion.getName()+"</font></td>" +
					"<td BGCOLOR='#00CC99'><font size=-2>GrandTotal:</font></td>" +
					"<td BGCOLOR='#33FF00'colspan=2><font size=-2>"+gradTotalPrice+"</font></td>" +
				"</tr>" 
					;
				givenMovementList_msg=givenMovementList_msg+discount_msg;
				givenMovementList_msg=givenMovementList_msg+"</table>";
				givenMovementList_msg=givenMovementList_msg+"<table>"; // 19 Nov 09
				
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
											//shortage_msg1=isAvailableCurrentProducts();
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
												//cmd_save();

												if(isSave)
												{	
													if(info !=null && !info.equals(""))
													{
														//FDialog.info(m_WindowNo, this, info);
														// 17 Aug 09
														try
														{
															SessionManager.getAppDesktop().closeActiveWindow();
														}
														catch (Exception e3) 
														{
															System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
														}
														if(info.contains("Error"))
														{
															FDialog.error(m_WindowNo, form, "Error", info);
														}
														else
														{
															FDialog.info(m_WindowNo, form, info);
//															info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
//															boolean ask1=FDialog1.print(m_WindowNo, this,"" ,info);
//															if(ask1)
//															{	
//																printShipment();	
//															}
															//initForm();
															createMainPanel();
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
				
			} catch (Exception e1) 
			{
				e1.printStackTrace();
			}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else if (e.getTarget() == m_table)
		{
			System.out.println("----m_table----");
		}
		else
		{
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				Timestamp now = new Timestamp(System.currentTimeMillis());
				System.out.println("----now5----"+now);
				enableOK();
				now = new Timestamp(System.currentTimeMillis());
				System.out.println("----now6----"+now);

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
		
		boolean isSalesOrderCreated=false;
		BigDecimal TotalQty=Env.ZERO;
		BigDecimal TotalSalesQty=Env.ZERO;
		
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
				
				int M_LocatorTo_ID =M_Locator_ID;
				if(M_LocatorTo_ID <= 0)//less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select location for ["+product1+"]");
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
		int mSalesOrderId=0;
		MOrderExt mOrder=null;
		String salesOrderDocNo_str=""; //25 Nov 09
		//	for all product lines
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				//insert product componenets
				int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
				
				String m_attributesetInsFromId_str="";
				int M_AttributeSetInstance_ID =0;
				if(productCategory_ID==1)
				{
					m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
					M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
				}
				BigDecimal salesQty = new BigDecimal(((Textbox)m_SalesQtyList.get(i)).getValue());
				int C_DocType_ID=0;
				//internal use code start
				boolean IsSOTrx=true;
				if(TotalSalesQty.compareTo(Env.ZERO)==1 && !isSalesOrderCreated)
				{
					trx = Trx.get(Trx.createTrxName(trxName), true); //30 nov 09
					//mOrder=new MOrder(Env.getCtx(), 0, null);
					mOrder=new MOrderExt(Env.getCtx(), 0, trx.getTrxName());
					if(description !=null && description.equals("null"))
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
					int SalesRep_ID=1000000; //AdminKFG
					mOrder.setSalesRep_ID(SalesRep_ID);
					//mOrder.setM_PriceList_ID(getPriceListID(AD_Org_ID));
					mOrder.setM_PriceList_ID(PriceListID);
					mOrder.set_ValueOfColumn("OrderType", M_Locator_ID + ""); //mOrder.setOrderType(M_Locator_ID+"");//==Ayesha for shipment for intercompany sales

					boolean isSaveSO=mOrder.save();
					if(!isSaveSO)
					{
						System.out.println("Sales Order not saved");
					}
					else
					{
						isSalesOrderCreated=true;
						mSalesOrderId=mOrder.get_ID();
						salesOrderDocNo_str=mOrder.getDocumentNo();
					}
				}

				MOrderLine mOrderLine=null;
				boolean isSave_SalesOrderLine=false;
				if(salesQty.compareTo(Env.ZERO)==1)
				{	
					mOrderLine=new MOrderLine(mOrder);
					mOrderLine.setDescription(description);
					mOrderLine.setAD_Org_ID(AD_Org_ID);
					mOrderLine.setM_Product_ID(M_Product_ID);
					if(productCategory_ID==1)
					{	
						mOrderLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
					}
					else
					{
						mOrderLine.setM_AttributeSetInstance_ID(0);
					}
					mOrderLine.setQty(salesQty);
					isSave_SalesOrderLine=mOrderLine.save();
					if(!isSave_SalesOrderLine)
					{
						System.out.println("SO Line not saved");
						info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
						"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
					}
				}
			}	//	line selected
		}	//	for all bom lines
		if(trx !=null)
		{
			if(!trx. commit())
			{
				log.warning("trx not commited.");
			}
			if(!trx.close())
			{
				log.warning("trx could not closed.");
			}
		}
		trx = Trx.get(Trx.createTrxName(trxName), true); //30 nov 09
		//start processes
		//27 Aug 09
		System.out.println("WSalesToAgent run process 1 start");
		System.out.println("mSalesOrderId:"+mSalesOrderId);
		boolean isUpdateSO=false;
		if(mSalesOrderId >0)
		{
			//trx = Trx.get(Trx.createTrxName(trxName), true); //25 nov 09
			try
			{
				mOrder=new MOrderExt(Env.getCtx(), mSalesOrderId, trx.getTrxName()); //25 nov 09
				mOrder.setDiscountCollection(getDiscountMap());
				mOrder.setDocAction (mOrder.DOCACTION_Prepare);
				isUpdateSO=mOrder.save();
				if(!isUpdateSO)
				{
					System.out.println("Sales Order not Updated.");
					log.warning("SalesOrder :"+salesOrderDocNo_str+" Not Updated");
				}
				//chk 
				String status = mOrder.prepareIt();
				if(!mOrder.getDocAction().equals(mOrder.DOCACTION_Prepare) || !status.equals(mOrder.DOCSTATUS_InProgress))
				{
					//error msg & delete order
//					boolean isDeleted=false;
//					isDeleted=deleteAllRecords(""+mSalesOrderId);
//					if(isDeleted)
//					{
//						info=info+"\n<font color=red size=3>Error : SalesOrder Not Saved.\n"+"" +
//						"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin";
//					}
					info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "Not Prepared.["+status+"]\n"+"" +
					"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
				}
				else
				{
					mOrder.setDocAction (mOrder.DOCACTION_Complete);
					isUpdateSO=mOrder.save();
					if(!isUpdateSO)
					{
						System.out.println("Sales Order not Updated.");
						log.warning("SalesOrder :"+salesOrderDocNo_str+" Not Updated");
					}
					else
					{
						status = mOrder.completeIt();
						mOrder.setDocStatus(status);
						String processMsg=mOrder.getProcessMsg();
						processMsg=Msg.parseTranslation(ctx, processMsg);
						description=processMsg;
						setDescription(processMsg); //For Print 17 Aug 09
						mOrder.setDescription(description);
						isUpdateSO=mOrder.save();
						trx.commit();
						if(trx !=null)
						{
							if(!trx. commit())
							{
								log.warning("trx not commited.");
							}
							if(!trx.close())
							{
								log.warning("trx could not closed.");
							}
						}
						if(!isUpdateSO)
						{
							System.out.println("Sales Order not Updated.");
							info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+" Not Saved & Not Completed.\n"+"" +
							"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
						}
						else
						{
							if(status.equals("CO"))
							{
								info=info+"\n<font size=2 face=verdana>Sales Order Doc No : </font><font face=verdana size=3 color='#347235'><b>"+salesOrderDocNo_str+"</b></font>";
								info=info+"Completed["+status+"] \n";
							}
							else
							{
								info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+" Not Completed.\n"+"" +
								"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
							}
						}
						
					}
				}
			}
			catch(Exception e)
			{
				System.out.println(e.getMessage());
			}
		}
		else
		{
			System.out.println("mSalesOrderId<0");
		}
		System.out.println("WSalesToAgent run process 1 end\n\n\n\n\n\n======================================");
		isSave=true;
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
		currentCost=mCost.getCurrentCost (product,M_AttributeSetInstance_ID,as, AD_Org_ID, costingMethod,Env.ONE, 0,zeroCostsOK, null,"",0);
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
		//System.out.println("str::"+str);
		//String str=b;
		try
		{
			firstPosition=str.indexOf(":");
			secondPosition=str.indexOf("-");
			documentNo=str.substring(firstPosition+1,secondPosition);
			documentNo=documentNo.trim();
			sql.append(
			"SELECT"+ 
			//-- M_InOut_ID
			" M_InOut_ID"+  //1
			" FROM M_InOut "+
			//get documentNo
			" WHERE " +
			" documentno = '"+documentNo+"' " +
			 "");
			//System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("SQL=" + sql.toString());
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				M_InOut_ID=rs.getInt(1);
			}
			//25 Aug 09
			String sql1="";
			sql1=	"UPDATE M_InOut " +
					"SET Description='"+str+"'" +
					" WHERE " +
					"M_InOut_ID="+M_InOut_ID+"";
			//System.out.println("sql1::"+sql1);
			int no = DB.executeUpdate(sql1, null);
			//System.out.println("no::"+no);
			rs.close();
			pstmt.close();
			//System.out.println("M_InOut_ID::"+M_InOut_ID);
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("M_InOut_ID="+M_InOut_ID);
		
		
		
		if(M_InOut_ID !=0)
		{
			//System.out.println("Shipment no["+documentNo+"]printed");
			ReportCtl.startDocumentPrint(ReportEngine.SHIPMENT, M_InOut_ID, false);
		}
		else
		{
			System.out.println("#######################################################Not printed");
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
//				 " and p.M_Product_ID in"+ 
//				"("+
//				" select m_product_id from m_product p,m_product_category pc"+ 
//				" where "+
//				" p.m_product_category_id =pc.m_product_category_id and"+ 
//				//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like '%Bird%')"+
//				" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Bird' and ad_client_id="+AD_Client_ID+" )"+
//				" )" +
				// quantity can not be zero
				//" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +//19 Aug 09
				"order by p.Value"
				);

				
		System.out.println("sales to agent getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
				//BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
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
	 * 	Get PriceListID
	 *	@return PriceListID
	 * @throws Exception 
	 */
	private int getPriceListID(int Org_ID) throws Exception
	{
		int priceListID=0;
		String sql = "";
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		//System.out.println("AD_Role_Name::"+AD_Role_Name);
		
		if(AD_Role_Name.equals("Feed Sales"))
		{	
			priceListID=1000015;				
		}
		else
		{
			//Getting the priclist from the context
			priceListID = Env.getContextAsInt(ctx,"M_PriceList_ID"); //18 Oct 09
		}
		return priceListID;
	}
	
	/** Muntasim 
	 * 15 Oct 09
	 * 	Get and calculate Product Pricing
	 *	@param M_PriceList_ID id
	 *	@return product pricing
	 */
	public MProductPricing getProductPricing (int M_PriceList_ID,int M_Product_ID,int C_BPartner_ID,BigDecimal qtyOrdered,Timestamp dateOrdered,boolean m_IsSOTrx)
	{
		//	Product Pricing
		MProductPricing	m_productPrice = null;
		m_productPrice = new MProductPricing (M_Product_ID,C_BPartner_ID, qtyOrdered, m_IsSOTrx);
		m_productPrice.setM_PriceList_ID(M_PriceList_ID);
		m_productPrice.setPriceDate(dateOrdered);
		m_productPrice.calculatePrice();
		return m_productPrice;
	}	//	getProductPrice

	/** Muntasim 
	 * 15 Oct 09
	 */
	public BigDecimal getProductPrice(int PriceListID,int M_Product_ID,int C_BPartner_ID,BigDecimal qtyOrdered,Timestamp dateOrdered)
	{
		BigDecimal price=Env.ZERO;
		MProductPricing m_productPrice=null;
		if (PriceListID != 0)
		{
			m_productPrice=getProductPricing(PriceListID,M_Product_ID,C_BPartner_ID,qtyOrdered,dateOrdered,true);
			price=m_productPrice.getPriceStd();
		}
		return price;
	}
	
	public HashMap getDiscountMap()
	{
		return m_discountMap;	
	}
	
	public void setDiscountMap(HashMap hm)
	{
		m_discountMap=hm;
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
		}
		return shortage_msg;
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
				//" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				//" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				// " AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
				 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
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
	 * Delete alll the records as an error has been occured.
	 * 
	 */
	private boolean deleteAllRecords(String mSalesOrderId) throws Exception 
	{
		boolean retVal=false;
		try
		{
			int delCount=0;
			String sql="";
			sql = " DELETE  FROM C_OrderLine "
				+ " WHERE C_Order_ID in "
				+ "("+mSalesOrderId+")";
			System.out.println("sql::"+sql);
			delCount=DB.executeUpdate(sql, trx.getTrxName());
			if(delCount>0)
			{
				sql = " DELETE  FROM C_Order"
					+ " WHERE C_Order_ID in "
					+ "("+mSalesOrderId+")";
				System.out.println("sql::"+sql);
				delCount=DB.executeUpdate(sql, trx.getTrxName());
				retVal=true;
			}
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


