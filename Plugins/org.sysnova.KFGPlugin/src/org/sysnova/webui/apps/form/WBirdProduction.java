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

import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.editor.WEditor;
//;
import org.sysnova.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WTableDirEditor;
import org.sysnova.webui.editor.WViewExtraProductEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
 import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MCurrency;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.sysnova.model.X_M_ChickProd_Unhatched;
import org.sysnova.model.X_T_Amortization;
import org.sysnova.process.KFGProductionProcess;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.sysnova.webui.factory.BirdProduction;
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

/*
 * unused pacakges
import org.compiere.grid.ed.VPAttribute1;
import org.adempiere.webui.component.GridFactory;
import org.compiere.model.MAccount;
import org.compiere.model.MElementValue;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MProductBOM;
import org.compiere.model.MJournalLine;
 * 
 * */

/*
 * 
 * This WBirdProduction is for bird production
 * @version v 1.1   2009/08/20 01:07 AM  Muntasim
 * @version v 1.2   2009/09/02 03:41 PM
 * @version v 1.3   2009/09/09 01:45 PM
 * @version v 1.3.1 2009/11/19 03:14 PM
 * @version v 1.3.2 2010/03/23 11:56 AM
 * @version v 1.4.1 2010/04/20 01:56 PM
 * @version v 1.4.2 2010/07/20 10:53 AM
 * @version v 1.4.3 2010/07/21 05:36 PM
 * @version v 1.4.4 2010/07/22 01:37 PM
 * @version v 1.4.5 2010/07/22 03:47 PM
 * @version v 1.4.6 2010/07/26 10:20 AM
 * @version v 1.4.7 2010/08/14 09:28 AM
 * @version v 1.4.8 2010/10/19 03:05 PM
 * @version v 2.1.1 2010/12/14 00:00 PM Masud 
 * @version v 2.1.2 2010/12/29 01:13 PM Muntasim
 * @version v 2.1.3 2010/12/30 11:36 AM Masud
 * @version v 2.1.4 2011/01/03 01:15 PM Muntasim
 * @version v 2.1.5 2011/01/05 03:07 PM Muntasim
 * @version v 2.1.6 2011/01/11 12:27 PM Muntasim
 * @version v 2.1.7 2011/01/12 01:23 PM Muntasim
 * @version v 2.1.8 2011/07/20 10:47 AM Muntasim
 * @version v 2.1.9 2011/07/20 12.00 PM Sgusmita
 * @version v 3.0 2011/07/20 10:47 AM Rifat
 * Update by shyamal on 15-01-14
 * at the time of production, mortality exist or not all male and female bird entry will be in m_chickprod_unhatched table.
 * end shyamal
 */
public class WBirdProduction extends BirdProduction implements IFormController, EventListener<Event> , ValueChangeListener 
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
	private static CLogger log = CLogger.getCLogger(WBirdProduction.class);
	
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
	/** MTab pointer            */
	private GridTab m_mTab = null;

	/** Other parameters   */
	//String trxName="BirdProductionTrx"; //18 Nov 09
	String trxName="KBrdPrd"; //18 Nov 09
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	//private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>(); // 02 July 09
	private ArrayList<WPAttributeEditor2>	m_attributesetInsList = new ArrayList<WPAttributeEditor2>();
	//WPAttributeEditor1 productAttribute=null;
	
	GridField m_gridField=null;
	
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();

	ArrayList amortizationList=new ArrayList();
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_BirdQtyList = new ArrayList<Textbox>();
	/**	List of Egg quantities		*/
	private ArrayList<Textbox>		m_EggQtyList = new ArrayList<Textbox>();
	/**	List of mortality quantities		*/
	private ArrayList<Textbox>		m_mortalityQtyList = new ArrayList<Textbox>(); //27 Oct 10
	

	private String info="";

	HashMap extraproduct_hm=new HashMap();
	String productinPlanId_str="";
	private Button addButton=new Button("Add");
	private ArrayList m_AdultList = new ArrayList();
	
	//Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel parameterPanel = new Panel();
	
	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	ArrayList productList =new ArrayList();
	private ArrayList addbtn_list = new ArrayList();
	HashMap givenProductList_hm=new HashMap();
	////////////////////////////
	int statusID=0;
	HashSet productIDList =new HashSet();
	HashSet attibuteSetInstanceIDList =new HashSet();
	
	HashMap isProductionOrderCreated=new HashMap();
	HashMap isInternalUseCreated=new HashMap();// 27 Oct 10
	/**	List of Availavle Qty quantities		*/
	private ArrayList<Timestamp> nextDateList = new ArrayList<Timestamp>();
	ArrayList productionOrderIDList =new ArrayList();
	HashSet eggProductIDList =new HashSet();
	HashSet flockIDList =new HashSet();
	boolean hasDateMap1=false;
	boolean hasDateMap2=false;
	HashMap dateMap1=new HashMap();
	HashMap dateMap2=new HashMap();
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="versionNo 3.0 @RiFatHim";
	boolean commitok = true;
	private static int maleProductionIDForUnhatche=0;  //by shyamal
	private Label tansitLabel = new Label("ZeroDays Production");
	Checkbox tansitCb = new Checkbox();
	
	static String errorMsg = null;
	/////////////////////////////////////////////////////////////
	
	public WBirdProduction()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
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
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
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
		//  Organization
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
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
		//orgLabel.setValue(Msg.translate(Env.getCtx(), "AD_Org_ID"));
		orgLabel.setValue("Org");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09

		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Location Selection"));
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		//Grid parameterLayout = GridFactory.newGridLayout();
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
		wareHouseField.setWidth("200px");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setWidth("200px");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(tansitLabel,1);
		row1.appendCellChild(tansitCb,2);
		tansitCb.setEnabled(IstransitProdShow);
		tansitCb.setSelected(false);
		
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel
   
	Boolean IstransitProdShow=false;
	
	private void createSelectionPanel1()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Location Selection"));
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		//Grid parameterLayout = GridFactory.newGridLayout();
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
		wareHouseField.setWidth("200px");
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
		
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setWidth("200px");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(tansitLabel,1);
		row1.appendCellChild(tansitCb,2);
		tansitCb.setEnabled(IstransitProdShow);
		tansitCb.setSelected(false);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel1

	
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
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Location Selection"));
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		//Grid parameterLayout = GridFactory.newGridLayout();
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
		wareHouseField.setWidth("200px");
		int wareHouseId=0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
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
		locatorField.setWidth("200px");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(tansitLabel,1);
		row1.appendCellChild(tansitCb,2);
		tansitCb.setEnabled(IstransitProdShow);
		tansitCb.setSelected(false);
		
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
					"WHERE  AD_Org_ID="+orgId;
			;
		System.out.println("getWareHouses sql"+sql);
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
					"WHERE  M_Warehouse_ID="+wareHouseId;
			;
		System.out.println("getLocators sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getLocators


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
		amortizationList.clear();
		m_attributesetInsFromList.clear();
		m_BirdQtyList.clear();
		m_EggQtyList.clear();
		m_mortalityQtyList.clear(); // 26 Oct 10
		m_AdultList.clear();
		addbtn_list.clear();

		m_attributesetInsFromList.clear();
		extraproduct_hm.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		nextDateList.clear();// 20 June 09
		eggProductIDList.clear();// 20 June 09
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		productionOrderIDList.clear();// 21 June 09
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		//Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Birds In Shed"));
		Caption title = new Caption("Products In Location");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine=0;
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				hasDateMap1=false;
				hasDateMap2=false;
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
		
		productList=getProductList(AD_Org_ID,M_Locator_ID);
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			t=new Label("LastProdctnDate");
			productColRow.appendCellChild(t,1);
			t=new Label("Product");
			productColRow.appendCellChild(t,1);
			t=new Label("ExistingAttrib");
			productColRow.appendCellChild(t,3);
			t=new Label("NewAttrib");
			productColRow.appendCellChild(t,3);
			t=new Label("AvlQty");
			productColRow.appendCellChild(t,1);
			t=new Label("BirdQty");
			productColRow.appendCellChild(t,1);
			t=new Label("EggQty");
			productColRow.appendCellChild(t,1);
//			t=new Label("Adult");
//			productColRow.appendChild(t);
			t=new Label("MortalityQty"); // 27 Oct 10
			productColRow.appendCellChild(t,1);
			t=new Label("Additional");
			productColRow.appendCellChild(t,1);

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

	//
	
	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				//22 July 10
				"SELECT"+ 
				" s.M_Product_ID, max(p.Value) as pcode, max(p.Name) as pname,"+ //1.2.3
				" sum(s.qtyonhand) AS avlQty , "+ //4
				" sum (s.qtyonhand) as qtyonhand, "+ //5
				//-- Instance
				" s.M_AttributeSetInstance_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description" +//6,7
				",split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1) as flock"+ //8
				//" FROM M_Storage s"+
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				//" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get filter by product category Bird
				//" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000058) "+ //Bird
				//" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) "+
				" WHERE " +
				//get data by organization and location
				" s.AD_Org_ID="+AD_Org_ID+" " +
				" AND s.M_Locator_ID="+M_Locator_ID+" " +
				" AND s.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( " +
				"			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Bird' and ad_client_id = "+AD_Client_ID+
				"			  UNION " +
				"			SELECT pc.m_product_category_id, pc.m_product_category_parent_id " +
				"			FROM included_m_product_category pcr, m_product_category pc " +
				"			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) " +
				"		SELECT m_product_category_id " +
				"		FROM included_m_product_category))::numeric[]) " +
				" AND s.AD_Client_ID="+AD_Client_ID+
				" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID"+
				" having sum(s.qtyonhand) > 0 " +
				" order by pcode, flock, avlQty"
				);

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
					line.add(rs.getString(7));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(4));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					line.add(rs.getString(8));      //=================line5[Flock id]  // 26 July 10      
					data.add(line);
					
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(6);
					productIDList.add(""+productId);
					attibuteSetInstanceIDList.add(""+attributesetInstanceFromId);
					
					 boolean isEggProduct=isEggProduct(rs.getString(2));
					 if(isEggProduct)
					 {
						 eggProductIDList.add(""+productId+"#"+attributesetInstanceFromId+"#"+rs.getString(8));
					 }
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
	 * 	Add ProductLine to form.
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
	 *	@param attributesetInstanceFrom
	 *	@param attributesetInstanceFromId
	 *	@param availableQty qty
	 *  @paramm AttributeInstance
	 */

	private void addDisplay (MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty,MAttributeInstance mAttributeInstance)
	{
		String ProductValue = product.getValue();
		String EggValue=ProductValue.substring(3,6);
		productRow =productRows.newRow();
		
		m_productLine++;
		//select 
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		///cb.setSelected(true); // block by shyamal 
		///cb.setEnabled(false);   // block by shyamal
	/**
	 * by shyamal on 15-01-14: only for adult bird check box will be selected and read only 	
	 */
		
		if(EggValue.equals("999"))
		{
			cb.setSelected(true);
			cb.setEnabled(false);
		}
		else
		{
			cb.setSelected(false);
			cb.setEnabled(true);
		}
	//end shyamal	
		/**
		 * Rifat added Zero Days Mortality
		 */
		if(EggValue.equals("000")){
			IstransitProdShow=true;
			tansitCb.setEnabled(IstransitProdShow);
		}
		//Rifat End
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		//	Add to List & display
		int M_Product_ID=product.get_ID();
		//String productName=product.getName();
		String productName=product.getValue();
		m_productList.add (new Integer(M_Product_ID));

		MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		boolean isEggProduct=isEggProduct(productName);
		
		//Get the date for the production
		//13 june 09
		String movDate="";
		Timestamp nextMovDate=null;
		//System.out.println("##########################################################################\n\n\n\n\n\n\n");
		System.out.println("isEggProduct"+isEggProduct+"productValue::"+productName);
		if(isEggProduct)
		{
			if(!hasDateMap1)
			{	
				//System.out.println("addDisplay--------------hasDateMap1:"+hasDateMap1);
				dateMap1=new HashMap();
				dateMap1=getProductionInfoForProduction();
				//System.out.println("dateMap1::"+dateMap1);
				hasDateMap1=true;
				//System.out.println("addDisplay--------------hasDateMap1:"+hasDateMap1);
			}
			else
			{
				//System.out.println("addDisplay-------ELSE-------hasDateMap1:"+hasDateMap1);
			}
			
			String key=M_Product_ID+"-"+attributesetInstanceFromId;
			//System.out.println("dateMap1"+dateMap1);
			//System.out.println("key"+key);

			if(dateMap1.containsKey(key))
			{
				//System.out.println("ifffff----dateMap1.containsKey(key) ");
				Vector v=(Vector)dateMap1.get(key);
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
				//System.out.println("elseeee----dateMap1.containsKey(key) ");
			}
// nextMoveDate: This date is calculated by the Max Production Date(Last)+1 of the product storage in a Locator. 
			
			if(nextMovDate==null)
			{
				//System.out.println("NULL nextMovDate:: "+nextMovDate);
				HashMap hm=getTransactionInfoForGrowing(""+M_Product_ID,attributesetInstanceFromId);
				if(hm.containsKey(key))
				{
					//System.out.println("ifffff----hm.containsKey(key) ");
					Vector v=(Vector)hm.get(key);
					if(v !=null && v.size()>0)
					{
						movDate=(String)v.get(0);
						nextMovDate=(Timestamp)v.get(1);
					}
					else
					{
						//System.out.println("else----hm.containsKey(key) ");
						movDate="---";
					}
				}
				else
				{
					movDate="---";
				}
			}
			else
			{
				//System.out.println("NOT NULL nextMovDate:: "+nextMovDate);
			}
		}
		else
		{
			System.out.println("elseeeeeeee----isEggProduct"+isEggProduct+"productValue::"+productName);
			if(!hasDateMap2)
			{	
				//System.out.println("addDisplay--------------hasDateMap2:"+hasDateMap2);
				dateMap2=new HashMap();
				dateMap2=getProductionInfoForGrowing();
				//System.out.println("dateMap2::"+dateMap2);
				hasDateMap2=true;
			}
			else
			{
				//System.out.println("addDisplay-------ELSE-------hasDateMap2:"+hasDateMap2);
			}

			String key=M_Product_ID+"-"+attributesetInstanceFromId;
			//System.out.println("dateMap2"+dateMap2);
			//System.out.println("key"+key);
			if(dateMap2.containsKey(key))
			{
				//System.out.println("ifffff----dateMap2.containsKey(key) ");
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
				//System.out.println("elseeee----dateMap2.containsKey(key) ");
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
		}
		//System.out.println("##########################################################################---------------##########\n\n\n\n\n\n\n");
		nextDateList.add(nextMovDate);
		Label datelabel = new Label(movDate);
		datelabel.setTooltiptext(""+nextMovDate);
		productRow.appendCellChild(datelabel,1);

		//add product Name
		Label label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,1);
		
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		productRow.appendCellChild(labelAttributesetInstanceFrom,3);
		labelAttributesetInstanceFrom.setTooltiptext(""+attributesetInstanceFromId); // 20 Apr 10
		m_attributesetInsFromList.add(attributesetInstanceFromId);

		///////////////
		//here will be the customization of 999 to 777
		//////////////
		
		 MAttributeSet mAttributeSet=product.getAttributeSet(); // It can be ProductionFlock or ProductionEgg or GrowingFlock for a product
		 //WPAttributeEditor1 productAttribute=null;// 02 July 09
		 WPAttributeEditor2 productAttribute=null;// 02 July 09
		 int M_AttributeSet_ID=0;
		 //Get product for the attribute set
		 //System.out.println("bproduct**productName"+bproduct.getName()+"isEggProduct::"+isEggProduct);		 
		 ArrayList attribUse=new ArrayList();
		 if(isEggProduct)
		 {
			 //System.out.println("iffffffffffffffff       isEggProduct::"+isEggProduct);	
			 int MAttributeSetInstance_ID=0;	
			/// MProductBOM[] bomLines = MProductBOM.getBOMLines(product);  // BOM for a product
			////////////////////shyamal
				int bomID=MPPProductBOM.getBOMSearchKey(product);
				MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, get_TrxName());
				MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
			/////end////////////
				for (int j = 0; j < bomLines.length; j++)
				{
					bproduct=bomLines[j].getProduct();
				}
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
						//System.out.println("bproduct**productName"+bproduct.getValue()+"attributesetInstanceFrom::::::::"+attributesetInstanceFrom);
						//System.out.println("st.countTokens()::"+st.countTokens());
						//System.out.println("count="+count+"--firstVal::"+firstVal);
					    if(count==0)
					    {
					     firstVal = st.nextToken();
					     count++;
					     continue; 
					    }
					    else
						{
							anotherVal=st.nextToken();
							count++;
							//System.out.println("-----c----anotherVal::count="+count+"--"+anotherVal);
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
						 
						 //System.out.println("attribUse.size()::"+attribUse.size());
						 //System.out.println("attribUse::"+attribUse);
						 String defaultVal="0";
						 BigDecimal birdEggAge=Env.ZERO;
						 for(int y=0;y< attribUse.size()-1;y++)
						 {
							 if(y==1)
							 {
								 defaultVal="P";
							 }
							 	/**
								 * @Rifat Added for copy Bird Age from 999/Adult Bird
								 * @Date 03 Nov 2014
								 * 
								 */
							 else if(y==0){
								 defaultVal="0";
								 BigDecimal eggAge=findBirdAge(Integer.parseInt(attributesetInstanceFromId));
								 if(eggAge.compareTo(Env.ZERO)==1){
									 BigDecimal day=Env.ZERO;
									 day=findAmortizationday(Integer.parseInt(attributesetInstanceFromId),product);
									 day= day.setScale(0, BigDecimal.ROUND_UNNECESSARY);//=========added by Ayesha 11/07/2020; 278.0 to 278
									 eggAge=eggAge.add(day);
									 defaultVal=""+eggAge;
									 birdEggAge=eggAge;
								 }
							 }//end Rifat
							 else 
							 {
								 defaultVal="0";
							 }
							 desc=desc+"_"+defaultVal;
						 }
						 //System.out.println("desc::"+desc);
						 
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
						    int mAttributeInstance_Id=0;
							MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstance_Id,null);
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
							if(seqNo !=null && seqNo.equals("30"))
							{
								value="P";
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
							}
							/**
							 * @Rifat Added for copy Bird Age from 999/Adult Bird
							 * @Date 03 Nov 2014
							 * 
							 */
							if(seqNo !=null && seqNo.equals("20"))
							{
								value=""+birdEggAge;
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
							}// End Rifat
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
						 }
						 
						 boolean mandatory=mAttributeSet1.isMandatory();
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
						 
						 //productAttribute=new WPAttributeEditor1(m_mTab,gf,bproduct.getM_Product_ID(),0,MAttributeSetInstance_ID);// 02 July 09
						 productAttribute=new WPAttributeEditor2(m_mTab,gf,bproduct.getM_Product_ID(),0,MAttributeSetInstance_ID);// 02 July 09
						 //productAttribute.setValue(MAttributeSetInstance_ID);  //code blocked 11 jan for chking the non inserted asi
						 //System.out.println("MAttributeSetInstance_ID::"+MAttributeSetInstance_ID+"--M_AttributeSet_ID::"+mAttributeSet1.getM_AttributeSet_ID());
					 }
					 else
					 {
						 MPAttributeLookup lookup=null;
						 lookup=new MPAttributeLookup(ctx,m_WindowNo);
						 int x=0;
						 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, 0, 0, 0, false);
						 GridField gf=new GridField(vo);;
						 //productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0); // 02 July 09
						 productAttribute=new WPAttributeEditor2(m_mTab,gf,0,0,0);
						 productAttribute.setValue(Env.ZERO);
					 }
				 }
				 m_attributesetInsList.add(productAttribute);
				 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute() && M_AttributeSet_ID !=0)
				 {	 
					 productRow.appendCellChild(productAttribute.getComponent(),3);
				 }
				 else
				 {
					 productRow.appendCellChild(new Label(""),3);
				 }
				}
				else
				{
					m_attributesetInsList.add(productAttribute);
					productRow.appendCellChild(new Label(""),3);
				}
		 }// if Egg Product loop if ends 
		 else
		 {
			 //System.out.println("elseeeeee       isEggProduct::"+isEggProduct);
			 bproduct.setM_Locator_ID(M_Locator_ID);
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
						 //System.out.println("M_AttributeSet_ID:::"+M_AttributeSet_ID+"M_Product_ID:::"+M_Product_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"attributesetInstanceFromId::"+attributesetInstanceFromId);
						 boolean mandatory=mAttributeSet1.isMandatory();
						 MAttribute[] attributes=mAttributeSet1.getMAttributes(true);
						 boolean isReadOnly=false;
						 boolean isUpdateable=true;
						 MPAttributeLookup lookup=null;
						 lookup=new MPAttributeLookup(ctx,m_WindowNo);
						 int x=Integer.parseInt(attributesetInstanceFromId);
						 
						 //here the new M_AttributeSetInstance_ID is seted as M_AttributeSetInstance copied from its product M_AttributeSetInstance
						 Vector v=asiList(M_AttributeSet_ID,x);
						 System.out.println("v:::"+v);
						 String desc=(String)v.get(0);
						 ArrayList vList=(ArrayList)v.get(1);
						 
						 MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(ctx,0,null);
						 mAttributeSetInstance.setDescription(desc);
						 mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
						 mAttributeSetInstance.save();
						 M_AttributeSetInstance_ID=mAttributeSetInstance.getM_AttributeSetInstance_ID();

						 for(int z=0;z< vList.size();z++)
						 {
							Vector v1=(Vector)vList.get(z);
							String m_attribute_id_str=(String)v1.get(0);
							String isActive=(String)v1.get(1);
							String m_attributevalue_id=(String)v1.get(2);
							String value=(String)v1.get(3);
							if(value == null)
							{
								value="";
							}
							if(value !=null && value.equals("null"))
							{
								value="";
							}
							String value_number=(String)v1.get(4);
							
							int M_Attribute_ID=Integer.parseInt(m_attribute_id_str);
						    int mAttributeInstance_Id=0;
							MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstance_Id,null);
							mAttributeInstance1.setM_Attribute_ID(M_Attribute_ID);
							mAttributeInstance1.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							BigDecimal valueNumber=Env.ZERO;
							boolean isSetValueNumber=false;
							if(z==0)
							{	
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
							}
							if(MAttribute.ATTRIBUTEVALUETYPE_List.equals(attributes[z].getAttributeValueType()))
							{
								int M_AttributeValue_ID=getM_attributevalue_id(M_Attribute_ID,value);
								if(M_AttributeValue_ID>0)
								{
									mAttributeInstance1.setM_AttributeValue_ID(M_AttributeValue_ID);
								}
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
							//System.out.println("m_attribute_id:::"+m_attribute_id_str+"isActive:"+isActive+"m_attributevalue_id:"+m_attributevalue_id+"value:"+value+"value_number:"+value_number);
						 }
						 m_WindowNo=2;
						 int tabNo=0;
						 int ad_Window_ID=8418;
						 int ad_Tab_ID=0;
						 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, tabNo,ad_Window_ID,ad_Tab_ID, true);
						 GridField gf=new GridField(vo);
						 //productAttribute=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,0,M_AttributeSetInstance_ID); // 02 July 09
						 productAttribute=new WPAttributeEditor2(m_mTab,gf,M_Product_ID,0,M_AttributeSetInstance_ID);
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
				 //productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0); //02 July 09
				 productAttribute=new WPAttributeEditor2(m_mTab,gf,0,0,0);
				 productAttribute.setValue(Env.ZERO);
			 }
			 
			 m_attributesetInsList.add(productAttribute);
			 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute() && M_AttributeSet_ID !=0)
			 {	 
				 productRow.appendCellChild(productAttribute.getComponent(),3);
			 }
			 else
			 {
				 productRow.appendCellChild(new Label(""),3);
			 }
		 }

		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,1);
		m_AvlQtyList.add(availableQty);
		Vector<Object> line = new Vector<Object>();
		line.add(productName);
		line.add(availableQty);
		line.add(attributesetInstanceFromId);
		amortizationList.add(line);

		//add mov qty 
		Textbox birdQty = new Textbox();
		birdQty.setValue(availableQty);
		birdQty.setEnabled(false);/////-------------------------tik koroo
		birdQty.setWidth("70px");
		productRow.appendCellChild(birdQty,1);
		m_BirdQtyList.add(birdQty);

		//add egg qty 
		Textbox eggQty = new Textbox();
		eggQty.setValue("0");
		eggQty.setEnabled(selected);
		eggQty.setWidth("70px");
		productRow.appendCellChild(eggQty,1);
		m_EggQtyList.add(eggQty);
		
		//add mortality qty  27 Oct 10 
		Textbox mortalityQty = new Textbox();
		mortalityQty.setValue("0");
		mortalityQty.setEnabled(selected);
		mortalityQty.setWidth("70px");
		productRow.appendCellChild(mortalityQty,1);
		m_mortalityQtyList.add(mortalityQty);


		//Adult
		Checkbox cb_adult = new Checkbox();
		cb_adult.setSelected(false);
		System.out.print(""+productName+"isEggProduct::"+isEggProduct);
		
		/////// add by shyamal from line 1484 code
		String btnText="addButton"+(m_productLine-1);
		addButton=new Button("Add");
		addButton.setName(btnText);
		////// end shyamal
		if(isEggProduct)
		 {
			 System.out.print("isEggProduct::"+isEggProduct+">"+productName);
			 cb_adult.setEnabled(false);
			 if(isMaleProduct(productName))
			 {
				 
				 System.out.print("isMaleProduct::"+isMaleProduct(productName)+">"+productName);				 
				 eggQty.setEnabled(false);
				 productAttribute.setReadWrite(true);// 02 Jan 11
				 ///addButton.setDisabled(false);// 02 Jan  //block by shyamal on 18-01-14
				 addButton.setDisabled(true);// 02 Jan     //add by shyamal on 18-01-14
				 productAttribute.setReadWrite(false);// 02 Jan 11 blocked
				 //cb.setEnabled(false); // 02 Jan 11 blocked
				 //addButton.setDisabled(false);  
			 }
		 }
		else
		{
			cb_adult.setEnabled(true);
			eggQty.setEnabled(false);
		}
		cb_adult.addActionListener(this);		
		//productRow.appendChild(cb_adult);
		m_AdultList.add(cb_adult);
		
	// block by shyamal
		///	String btnText="addButton"+(m_productLine-1);
	///	addButton=new Button("Add");
	///	addButton.setName(btnText);
		//end shyamal
		productRow.appendCellChild(addButton,1);
		String tooltiptext="Add the extra products that is needed for the production for this line.";
		addButton.setTooltiptext(tooltiptext);
		// If added by shyamal on 18-01-14
		if(!isEggProduct)
		 {
			addButton.setEnabled(false);
		 }
		///addButton.setEnabled(true);
		addButton.addActionListener(this);
		addbtn_list.add(addButton);
		
		//Muntasim 19 July 09
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
			birdQty.setEnabled(false);
		}
	}	//	addDisplay
	/**
	 * @Rifat Added for copy Bird Age from 999/Adult Bird
	 * @Date 03 nov 2014
	 * 
	 */
	public BigDecimal findBirdAge(int M_attributesetinstance_ID){

	  	BigDecimal numofDays=Env.ZERO;
	  	numofDays=numofDays.negate();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" select age from t_amortization " +
				" where " +
				" AD_Client_ID=" +AD_Client_ID+
				//" AND AD_Org_ID=" +AD_Org_ID+
				" AND M_attributesetinstance_ID=" +M_attributesetinstance_ID+
				" AND age is not null");
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				numofDays=rs.getBigDecimal(1);
				count++;
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp"+e.getMessage());
		}
  
		return numofDays;
	}
	//end Rifat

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
		//	OK
		else if (source instanceof Button)
		{
			String btnName="";
			Button btn=(Button)source;
			btnName=btn.getName();
			int AmotizationProduction_id=0;
			if(btnName !=null && btnName.equals("btnOk"))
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
				String productName="";
				MProduct product1=null; 
				//04 June 09
				//validations
				int count_selected=0;
				boolean isAtLeastOneSelected=false;
				HashMap prodMap=new HashMap(); //09 Aug 10
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						 count_selected++;
						 isAtLeastOneSelected=true;
						 prodMap=new HashMap(); //12 Jan 11
						 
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
							
							 //08 Sep 09
							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

							//09 Sep 09
							MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
							String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getValue();
						 String newName="";
						 boolean isAdult=isSelectionSelected(m_AdultList.get(i));
						 newName=getNewName(productName,isAdult);
						 if(newName.equals("youngBird"))
						 {
							FDialog.error(m_WindowNo, form, "Error", "Minimum age for adult bird is atleast 120 days.Product:"+productName+"["+mAttributeSetInstanceFromDesc+"].");
							isEntered=false;// 29 July 09
							return;
						 }
						 boolean isEggProduct=isEggProduct(productName);
						 // 11 jan added
						 //if attributeset instance is manditory
							if(product1 !=null)
							{	
								 MAttributeSet mAttributeSet=product1.getAttributeSet();
								 if(mAttributeSet !=null && mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute())
								 {	 
									 Object m_attributesetInsValue1=null;
										//m_attributesetInsValue1 = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue(); // 02 July 09
									 m_attributesetInsValue1 = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
										int M_AttributeSetInstance_ID1 =0;
										if(m_attributesetInsValue1 !=null)
										{	
											M_AttributeSetInstance_ID1 = Integer.valueOf( m_attributesetInsValue1+"").intValue();
										}
										
										System.out.print("isEggProduct::"+isEggProduct+"isMaleProduct(productName)::"+isMaleProduct(productName)+"productName::"+productName);
										
										//03 Jan 10
										if(isEggProduct)//999 products
										{
											
											if(isMaleProduct(productName)) //xx6xxx products
											 {
												
											 }
											else
											{
												//M_AttributeSetInstance_ID will be checked for female product(xx5xxx) egg production
												if(M_AttributeSetInstance_ID1 ==0)
												{
													FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
													isEntered=false;// 29 July 09
													return;
												}
											}
										}
										else
										{
											//M_AttributeSetInstance_ID will be checked for all growing production
											if(M_AttributeSetInstance_ID1 ==0)
											{
												FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
												isEntered=false;// 29 July 09
												return;
											}
										}
								}
							}
							//17 jan added code   //eggQty <avlQty
						 
							String m_AvlQty_str= (String)m_AvlQtyList.get(i); //10 Aug 10
							BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str); //10 Aug 10
							BigDecimal calcQty=Env.ZERO; //10 Aug 10
							/*
							 * Rifat Added for Amortization cost check
							 */
							
							if(isEggProduct)
							{
								if(!isMaleProduct(productName))
								{
								 	BigDecimal totalAmt=Env.ZERO;
								 	String desc="";
								 	BigDecimal day=Env.ZERO;
								 	count=0;
								 	day=findAmortizationday(m_attributesetInsFromId,product1);
								 	/*
								 	if(count>1){
								 		FDialog.error(m_WindowNo, form, "Error", "This flock is found More than One Shead.");
										isEntered=false;
										return;
								 	}
								 	
									 *  get total Amortization day from product category Description Field
									 * 11-04-2014-Rifat
									 */
								 	BigDecimal totalAmortizationDays=Env.ZERO;//rifat added
								 	//totalAmortizationDays=Env.ZERO;
								 	totalAmortizationDays=findtotalAmortizationDays(product1);
								 	if(totalAmortizationDays.compareTo(Env.ZERO)<1){
								 		FDialog.error(m_WindowNo, form, "Error", "Amotization day not Found for this bird.<br> " +
								 									"Bird Name "+product1.getName()+"<br>Bird Code "+product1.getValue()+" <br> For Setup Amotization day in Product category's PlannedMargin field & contact with System Admin.");
										isEntered=false;
										return;
								 	}
								 	if(!isIntegerValue(totalAmortizationDays)){
								 		FDialog.error(m_WindowNo, form, "Error", "Fraction Amotization Day not allow <br> For Setup Amotization day in Product category's PlannedMargin field & contact with System Admin.");
										isEntered=false;
										return;
								 	}
								 	//end 11-04-2014-Rifat
									if(day.compareTo(totalAmortizationDays)==-1){
										/**
										 * @Rifat Added for find mortization cost from cost field
										 * If not cost found then calculate from Mcost
										 * @Date 23-Nov 2014	
										 */
										BigDecimal costAmort=Env.ZERO;
										costAmort=findAmortizationCost(m_attributesetInsFromId,product1);
										if(costAmort.compareTo(Env.ZERO)!=1){ //end Date 23-Nov 2014 change
											count=0;
										 	totalAmt=findMaleFemaleProductCost(m_attributesetInsFromId,product1);
										 	if(count!=2){
										 		FDialog.error(m_WindowNo, form, "Error", "Not All Birds Amotization cost Found");
												isEntered=false;
												return;
										 	}
											if(totalAmt.compareTo(Env.ZERO) == 1)
											{
												BigDecimal Amortizationamt=totalAmt.divide(totalAmortizationDays, getPrecision(),BigDecimal.ROUND_HALF_UP);
												int AmortizationCharge_ID =findAmortization();
												if(AmortizationCharge_ID <= 0)
												{
													FDialog.error(m_WindowNo, form, "Error", "Amortization Provision ID Not Found");
													isEntered=false;
													return;
												}
												if(Amortizationamt.compareTo(Env.ZERO) <= 0)
												{
													FDialog.error(m_WindowNo, form, "Error", "Total Amortizationamt cost for product :"+product1.getValue()+" can not be less than/equal to zero.<br> AmotizationProduction_id"+AmotizationProduction_id);
													isEntered=false;
													return;
												}
											}
											else{
												FDialog.error(m_WindowNo, form, "Error", "No Amotization cost Found.Total cost should be Grater then Zero");
												isEntered=false;
												return;
											}
										}
									}
								}
							}
							//Rifat End Amortization Check

						 if(isEggProduct)
							{
							
								BigDecimal eggQty = new BigDecimal(((Textbox)m_EggQtyList.get(i)).getValue());
//								String m_AvlQty_str= (String)m_AvlQtyList.get(i);
//								BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
								if(isMaleProduct(productName)) //02 Jan 11
								 {
									
								 }
								else
								{
									if(eggQty.compareTo(Env.ZERO)<=0)
									{
										FDialog.error(m_WindowNo, form, "Error", "Egg qty can not be less than/equal Zero .["+product1.getName()+"-\n"+product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
										isEntered=false;// 29 July 09
										return;
									}
									if(!isIntegerValue(eggQty)) //20 July 11
									{
										FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty.");
										isEntered=false;// 29 July 09
										return;
									}
								}
								if(eggQty.compareTo(m_AvlQty)==1)
								{
									FDialog.error(m_WindowNo, form, "Error", "EggQty must be less than/equal BirdQty in shed for "+productName+"["+mAttributeSetInstanceFromDesc+"].");
									isEntered=false;// 29 July 09
									return;
								}
								calcQty=eggQty;
							}
						 else
						 {
							 calcQty=m_AvlQty;
							 //09 Aug 10
							 prodMap.put(""+M_Product_ID1, m_AvlQty); //09 Aug 10 
						 }
						 //05 July 09 added for checking negative qty in add extra product
							String btnName1="addButton"+i;
							ArrayList extraProductList=new ArrayList();
							if(extraproduct_hm!=null && extraproduct_hm.containsKey(btnName1))
							{
								extraProductList=(ArrayList)extraproduct_hm.get(btnName1);
							}
							int hasFeed=0; //09 Sep 09
							BigDecimal extraQnty=Env.ZERO; // 13 Sep 09
							if(extraProductList !=null && extraProductList.size()>0)
							{	
								/**
								 * Rifat added Zero Days Mortality
								 */
								if(IstransitProdShow){
									if(isSelectionSelected(tansitCb)){
										FDialog.error(m_WindowNo, form, "Error", "Given qty for ["+productName+"-"+mAttributeSetInstanceFromDesc+"] in (Feed/Vaccine/Medicine)can not allow for Zero Days Production.");
										isEntered=false;// 29 July 09
										return;
									}
								}
								//rifat end
								for(int j=0;j<extraProductList.size();j++ )
								{
									Vector v_m=(Vector)extraProductList.get(j);
									if(v_m !=null)
									{
										String s="";
										//BigDecimal extraQnty=Env.ZERO; // 13 Sep 09
										Object productAttribute1Value=null;
										int productId=0;
										String productValue1="";
										String productParentCategory=""; // 09 Sep 09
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
												// 09 Sep 09
												int M_Product_Category_ID=extra_product.getM_Product_Category_ID();
												MProductCategory mProductCategory= MProductCategory.get(ctx, M_Product_Category_ID);
												int parentCategoryId=mProductCategory.getM_Product_Category_Parent_ID();
												MProductCategory mProductParentCategory= MProductCategory.get(ctx, parentCategoryId);
												productParentCategory=mProductParentCategory.getValue();
											}
										}//v_m.size() for loop
										//System.out.println("extraQnty.compareTo(Env.ZERO)"+extraQnty.compareTo(Env.ZERO));
										if(extraQnty.compareTo(Env.ZERO)< 0)
										{
											FDialog.error(m_WindowNo, form, "Error", "Given qty for "+productValue1+" In line ["+productName+"-"+mAttributeSetInstanceFromDesc+"] can not be negative.");
											isEntered=false;// 29 July 09
											return;
										}
										//09 Sep 09
										System.out.println("productParentCategory::"+productParentCategory);
										if(productParentCategory !=null && productParentCategory.equals("Feed"))
										{	
											hasFeed++;
											//13 Sep 09
											if(isEggProduct)
											{
												if(extraQnty.compareTo(Env.ZERO)< 1)
												{
													FDialog.error(m_WindowNo, form, "Error", "Given qty for ["+productName+"-"+mAttributeSetInstanceFromDesc+"] in (Feed/Vaccine/Medicine)can not be zero/negative.");
													isEntered=false;// 29 July 09
													return;
												}
											}
										}
										prodMap.put(""+productId, extraQnty); //09 Aug 10
									}//v_m !=null
								}//extraProductList.size() for loop  end
							}//extraProductList !=null if loop
							// 09 Sep 09
							if(isEggProduct  )// 13 Sep 09
							{
								if(isMaleProduct(productName)) //02 Jan 11
								 {
									
								 }
								else
								{
									//Feed will be checked only for Egg production
									if(hasFeed==0)// 13 Sep 09
									{	
										FDialog.error(m_WindowNo, form, "Error", "No feed for "+productName+"["+mAttributeSetInstanceFromDesc+"].Plz add atleast one feed for production");
										isEntered=false;// 29 July 09
										return;
									}
									// 13 Sep 09
									if(extraQnty.compareTo(Env.ZERO)< 1)
									{
										FDialog.error(m_WindowNo, form, "Error", "Given qty for ["+productName+"] can not be zero/negative.");
										isEntered=false;// 29 July 09
										return;
									}
								}
							}
							
							System.out.println("prodMap::"+prodMap);
							//09 Aug 10
							String  isPriceTolerenced="";
							 if(isEggProduct)
							 {
									///MProductBOM[] bomLines = MProductBOM.getBOMLines(product1);
								////////////////////shyamal
									int bomID=MPPProductBOM.getBOMSearchKey(product1);
									MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, get_TrxName());
									MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
								/////end////////////
									MProduct product =null;
									for (int j = 0; j < bomLines.length; j++)
									{
										product = bomLines[j].getProduct();
									}
									isPriceTolerenced=isPriceTolerenced(prodMap,product,calcQty); 
							 }
							 else
							 {
								 //11 Jan 11
								 MProduct[] productList = MProduct.get (Env.getCtx(),"value='"+newName+"'",get_TrxName());
								 if(productList !=null && productList.length >0) 
								 {
									 MProduct mProduct=productList[0];
									 isPriceTolerenced=isPriceTolerenced(prodMap,mProduct,calcQty);
								 }
								// isPriceTolerenced=isPriceTolerenced(prodMap,product1,calcQty);
							 }
							 
							if(isPriceTolerenced!=null && !isPriceTolerenced.equals(""))
							{
								FDialog.error(m_WindowNo, form, "Error", isPriceTolerenced);
								isEntered=false;// 29 July 09
								return ;
							}
							// 27 Oct 10
							BigDecimal mortalityQty = new BigDecimal(((Textbox)m_mortalityQtyList.get(i)).getValue());
							if(mortalityQty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Mortality qty can not be less than Zero .["+product1.getName()+"-\n"+product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
								isEntered=false;// 29 July 09
								return;
							}
							//03 Jan 10
							if(mortalityQty.compareTo(m_AvlQty)==1)
							{
								FDialog.error(m_WindowNo, form, "Error", "Mortality must be less than/equal BirdQty in shed for "+productName+"["+mAttributeSetInstanceFromDesc+"].");
								isEntered=false;// 29 July 09
								return;
							}
							if(!isIntegerValue(mortalityQty)) // 20 July 11
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty.");
								isEntered=false;// 29 July 09
								return;
							}
							/**
							 * Rifat added Zero Days Mortality
							 */
							if(IstransitProdShow){
								if(isSelectionSelected(tansitCb))
									if(mortalityQty.signum()<1){
										FDialog.error(m_WindowNo, form, "Error", "Enter Mortality Qty for "+productName+"["+mAttributeSetInstanceFromDesc+"].");
										isEntered=false;
										return;
									}
							}
							//rifat end
					}
				}		
				//if no row selected		
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered=false;// 29 July 09
					return;
				}
				
				// 07 June 09
				/*** Stopped by shohorab on 19Mar2021 for reposting previous documents
				String isPosted=isPosted();
				if(isPosted!=null && !isPosted.equals(""))
				{
					FDialog.error(m_WindowNo, form, "Error", isPosted);
					isEntered=false;// 29 July 09
					return ;
				}
				*/				

				//System.out.println("isAtLeastOneSelected:::"+isAtLeastOneSelected);
				HashMap selectedMap=new HashMap();
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					String mAttributeSetInstanceToDesc="";
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getValue();
						 Object m_attributesetInsValue = null;
						 int M_AttributeSetInstance_ID=0;
						 if(m_attributesetInsList.get(i) !=null)
						 {	 
							 //m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue(); // 02 July 09
							 m_attributesetInsValue = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
							 if(m_attributesetInsValue !=null)
							 { 
								 M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
							 }
							 MAttributeSetInstance mAttributeSetInstanceTo=new MAttributeSetInstance(ctx,M_AttributeSetInstance_ID,null);
							 mAttributeSetInstanceToDesc=mAttributeSetInstanceTo.getDescription();
						 }
						 
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

						 MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
						 String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						 String firstVal_from="",firstVal_to="";
						 String anotherVal="";
						if(mAttributeSetInstanceFromDesc !=null && !mAttributeSetInstanceFromDesc.equals("---"))
						{	
							StringTokenizer st = new StringTokenizer(mAttributeSetInstanceFromDesc,"_");
							int count=0;
							while(st.hasMoreTokens()) 
							{
							    if(count==0)
							    {
							     firstVal_from = st.nextToken();
							     count++;
							     continue; 
							    }
							    else
								{
									anotherVal=st.nextToken();
									count++;
								}
								//25 June 09
//								 String key=productName+"#"+mAttributeSetInstanceFromDesc+"#"+mAttributeSetInstanceToDesc;
//								 BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
//								 BigDecimal eggQty = new BigDecimal(((Textbox)m_EggQtyList.get(i)).getValue());
//								 Vector v=new Vector();
//								 v.add(0,""+birdQty);
//								 v.add(1,""+eggQty);
//								 String convertAdult="No";
//								 selectedMap.put(key, v);
							}
						}
						
						if(mAttributeSetInstanceToDesc !=null && !mAttributeSetInstanceToDesc.equals("---"))
						{	
							StringTokenizer st = new StringTokenizer(mAttributeSetInstanceToDesc,"_");
							int count=0;
							while(st.hasMoreTokens()) 
							{
							    if(count==0)
							    {
							     firstVal_to = st.nextToken();
							     count++;
							     continue; 
							    }
							    else
								{
									anotherVal=st.nextToken();
									count++;
								}
							}
						}
						boolean isEggProduct=isEggProduct(productName);
						if(!isEggProduct)// 02 Jan 11
						{
							if(!firstVal_from.equals(firstVal_to))
							{
								FDialog.error(m_WindowNo, form, "Error", "FlockID is not same for product :"+productName+"\nPlease select correct FlockID. ");
								isEntered=false;// 29 July 09
								return;
							}
						}
						else
						{
							if(!isMaleProduct(productName))
							{
								if(!firstVal_from.equals(firstVal_to))
								{
									FDialog.error(m_WindowNo, form, "Error", "FlockID is not same for product :"+productName+"\nPlease select correct FlockID. ");
									isEntered=false;// 29 July 09
									return;
								}
							}
						}
						// 4 July 09
						 String key=productName+"#"+mAttributeSetInstanceFromDesc+"#"+mAttributeSetInstanceToDesc;
						 BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
						 BigDecimal eggQty = new BigDecimal(((Textbox)m_EggQtyList.get(i)).getValue());
						 Vector v=new Vector();
						 v.add(0,""+birdQty);
						 v.add(1,""+eggQty);
						 String convertAdult="No";
						 selectedMap.put(key, v);

					}
				}
// Checking Storage for Feed / Vaccine
				
				/*for (int i = 0; i < m_selectionList.size(); i++)
				{
					String mAttributeSetInstanceToDesc="";
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 String productValue=product1.getValue();
						 Object m_attributesetInsValue = null;
						 int M_AttributeSetInstance_ID=0;
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						M_AttributeSetInstance_ID=Integer.parseInt(m_attributesetInsFromId_str);
						
						BigDecimal totalAmt=getTotalCost(M_AttributeSetInstance_ID);
						if(totalAmt.compareTo(Env.ZERO) <= 0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Total cost for product :"+productValue+" can not be less than/equal to zero.");
							isEntered=false;// 29 July 09
							return;
						}
						
					}
				}*/
				
				String shortage_msg=isAvailableProducts();
				if(shortage_msg!=null && !shortage_msg.equals(""))
				{
					shortage_msg="Insufficient inventory,Can not continue. <br>"+shortage_msg;
					FDialog.error(m_WindowNo, form, "Error", shortage_msg);
					isEntered=false;// 29 July 09
					return ;
				}
				//25 June 09
				String msg1="<br><b><font size=1>Confirm Production Qty.</font></b>";
				String selectedMsg="";
				System.out.println("selectedMap::"+selectedMap);
				if(selectedMap !=null && selectedMap.size()>0)
				{	
					Iterator iterator = selectedMap.keySet().iterator();
					
					String givenProductList_msg="";
					while( iterator. hasNext() )
					{
						String key=(String)iterator.next();
						StringTokenizer st = new StringTokenizer(key,"#");
						int count=0;
						String prodName1="";
						String fromAttrib="";
						String toAttrib="";
						while(st.hasMoreTokens()) 
						{
						    if(count==0)
						    {
						    	prodName1 = st.nextToken();
						    }
						    if(count==1)
						    {
						    	fromAttrib = st.nextToken();
						    }
						    if(count==2)
						    {
						    	toAttrib = st.nextToken();
						    }
						    count++;
						} //st.hasMoreTokens() loop end  
						Vector v=(Vector)selectedMap.get(key);
						String birdQty=(String)v.get(0);
						String eggQty=(String)v.get(1);
						selectedMsg=selectedMsg+"" +
						"<tr BGCOLOR='#87AFC7'>" +
							"<td><font size=1>"+prodName1+"</font></td>" +
							"<td BGCOLOR='#FFFF00'>" +
								"<table>" +
								"<tr><td align='right'><font size=1>From:</font></td><td><font size=1>"+fromAttrib+"</font></td></tr>" +
								"<tr><td align='right'><font size=1>To:</font></td><td><font size=1>"+toAttrib+"</font></td></tr>" +
								"</table>" +
							"</td>" +
							"<td BGCOLOR='#4E9258'>" +
								"<table>" +
								"<tr><td align='right'><font size=1>Bird:</font></td><td><font size=1>"+birdQty+"</font></td></tr>" +
								"<tr><td align='right'><font size=1>Egg:</font></td><td><font size=1>"+eggQty+"</font></td></tr>" +
								"</table>" +
							"</td>" +
						"</tr>";
						
						//added by Shusmita on 07-04-14
						/*boolean isAddedShow=true;
						if(isEggProduct(prodName1)){
							 if(isMaleProduct(prodName1)){ 
								// isAddedShow=false;
							 }
						}
						
					 if(isAddedShow){  //added by Shusmita on 07-04-14*/
						givenProductList_msg="";  // added by Shusmita on 09-04-14
						if(givenProductList_hm !=null && givenProductList_hm.size()>0 && givenProductList_hm.containsKey(key))
						{
							givenProductList_msg="";
							HashMap hm=(HashMap)givenProductList_hm.get(key);
							Iterator iterator1 = hm.keySet().iterator();
							boolean isAdded=false;
							while( iterator1. hasNext() )
							{
								if(!isAdded)
								{
									givenProductList_msg=givenProductList_msg+"" +
									"<tr><td colspan=4>" +
									"<table border='1'>"+
									"<tr>" +
										"<td><font size=-2>ProductVal</font></td>" +
										"<td><font size=-2>ProductName</font></td>" +
										"<td><font size=-2>Qty</font></td>" +
									"</tr>";
									isAdded=true;
								}
								String key1=(String)iterator1.next();
								Vector v1=(Vector)hm.get(key1);
								String prodValue=(String)v1.get(0);
								String prodName=(String)v1.get(1);
								BigDecimal givenQty=(BigDecimal)v1.get(2);
								givenProductList_msg=givenProductList_msg+"" +
									"<tr>" +
										"<td><font size=-2>"+prodValue+"</font></td>" +
										"<td><font size=-2>"+prodName+"</font></td>" +
										"<td><font size=-2>"+givenQty+"</font></td>" +
									"</tr>" ;
							}//iterator1. hasNext() loop end
							if(isAdded)
							{
								givenProductList_msg=givenProductList_msg+"" +
								"</table>" +
								"</td></tr>";
							}
						}//givenProductList_hm !=null if end
						selectedMsg=selectedMsg+givenProductList_msg;
					//}
					}//iterator. hasNext() while loop end
					selectedMsg=msg1+""+
					"<table border='1'>" +selectedMsg+"</table>" ;
				}// selectedMap !=null  if end

				//=======Added by shusmita on 2020-06-18
				 if(getInternalUseDocType() <= 0) {
					 FDialog.error(m_WindowNo, form, "Error", "Internal Use Inventory Document Type not found.");
						isEntered=false;// 29 July 09
						return ;
				 }

				try {
					FDialog.ask(m_WindowNo, form,"", "" +selectedMsg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{	
									// 12 July 09
									if(!isSave)
									{
										
										
										try {
										/**
										 * Rifat added Zero Days Mortality
										 */
										if(isSelectionSelected(tansitCb)){
											
												save_ProductionZeroDays();
											
										}
										else{
											isSave=cmd_save();
										}
										//end Rifat
										//isSave=cmd_save(); //rifat blocked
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
									errorMsg=e3.getMessage();
									System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
								}
								try 
								{
									System.out.println("isSave::"+isSave);					
									if(isSave)
									{	
										// 12 July 09
										if(info !=null && !info.equals(""))
										{
											FDialog.info(m_WindowNo, form, info);
										}
									}
									else
									{
										if(info !=null && !info.equals(""))
										{
											FDialog.error(m_WindowNo, form, "Rollbacked:",errorMsg+info);info="";												
										}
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
						}
					});
				} 
				catch (Exception e1) {
					
				}
				
				/*
				boolean ask=FDialog.ask(m_WindowNo, form, selectedMsg);
				//System.out.println("isSave after ::"+isSave);
				if(ask)
				{	
					// 12 July 09
					if(!isSave)
					{
						/**
						 * Rifat added Zero Days Mortality
						 *
						if(isSelectionSelected(tansitCb)){
							save_ProductionZeroDays();
						}
						else{
							isSave=cmd_save();
						}
						//end Rifat
						//isSave=cmd_save(); //rifat blocked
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
				
				try
				{
					SessionManager.getAppDesktop().closeActiveWindow();
				}
				catch (Exception e3) 
				{
					errorMsg=e3.getMessage();
					System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
				}
				try 
				{
					System.out.println("isSave::"+isSave);					
					if(isSave)
					{	
						// 12 July 09
						if(info !=null && !info.equals(""))
						{
							FDialog.info(m_WindowNo, form, info);
						}
					}
					else
					{
						if(info !=null && !info.equals(""))
						{
							FDialog.error(m_WindowNo, form, "Rollbacked:",errorMsg);info="";												
						}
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
//				if(info !=null && !info.equals(""))
//				{
//					FDialog.info(m_WindowNo, form, info);
//				}*/
			}
			else if(btnName !=null && btnName.equals("btnCancel"))
			{
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			else
			{
				String title="ViewExtraProductEditor ";
				int WindowNo=m_WindowNo;
				HashMap extraproductHashMap=extraproduct_hm;
				String buttonName=btnName;
				int locatorId=M_Locator_ID;
				WViewExtraProductEditor WViewExtraProductEditor=new WViewExtraProductEditor(title,WindowNo,extraproductHashMap,buttonName,locatorId);
			}
		}
		else if (source == locatorField)
		{
			/**
			 * Rifat added Zero Days Mortality
			 * Date 15 jau 2016
			 */
			IstransitProdShow=false;
			tansitCb.setEnabled(IstransitProdShow);
			tansitCb.setSelected(IstransitProdShow);
			//rifat End
			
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
					//System.out.println("keyNamePair.length::"+keyNamePair.length);
					//System.out.println("keyNamePair"+keyNamePair);
					
					for (int i = 0; i < keyNamePair.length; i++)
					{
						//System.out.println("keyNamePair[i].getName()"+keyNamePair[i].getName()+"keyNamePair[i].getKey()"+keyNamePair[i].getKey());
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
				//dispose();
			}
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

	private int findAmortization(){

		int product_id=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
				"select M_Product_ID from M_Product where name='Amortization Provision'" );
		System.out.println("isReasonablePrice sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					product_id=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return product_id;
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
				 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				 MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				 //String productName=product1.getName();
				 String productName=product1.getValue();
				 boolean isEggProduct=isEggProduct(productName);
					Button addButton = (Button)addbtn_list.get(i);
					

				Textbox eggQty = (Textbox)m_EggQtyList.get(i);
				if(isEggProduct)
				{	//02 Jan 11
					if(isMaleProduct(productName))
					 {
						eggQty.setEnabled(false);
						addButton.setEnabled(false); // 02 Jan 11
					 }
					else
					{
						eggQty.setEnabled(selected);
						addButton.setEnabled(selected);// 02 Jan 11
					}
				}
				else
				{
					eggQty.setEnabled(false);
					addButton.setEnabled(selected);// 02 Jan 11
				}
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
	
	
	private void save_ProductionZeroDays() throws Exception
	{
		//20 Aug 09
		commitok = true;
		String shortage_msg1="";
		int AmortizationCharge_ID=0;
		int AmotizationProduction_id=0;
		BigDecimal Amortizationamt=Env.ZERO;
		boolean isInsufficient=false;
		 int NewProduction_ID=0;
		//checking for shortage of current product
		shortage_msg1=isAvailableCurrentProducts();
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			isInsufficient=true;
		}
		if(!isInsufficient)
		{
			//checking for shortage of feed/vaccine products
			String shortage_msg2=isAvailableProducts();
			if(shortage_msg2!=null && !shortage_msg2.equals(""))
			{
				isInsufficient=true;	
			}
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
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//  Organization
			int AD_Org_ID =0;
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			if(orgFieldvalue !=null)
			{	
				AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
			}
			else
			{
			}
			//  Locator
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			String locatorName="";
			int M_Locator_ID =0;
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				locatorName=locatorFieldKeyNamePair.getName();//27 Oct 10
			}
			if(locatorFieldvalue !=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			else
			{
			}

			//27 Oct 10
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

			String productName="";
			MProduct product1=null; 
			
			//start saving
			//	for all product lines
			Savepoint sp1=null;
			int savepoint_count=0;
			try
			{
				/*trx = Trx.get(trxName, true); //07 Oct 10
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1"); */
				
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
			    set_TrxName(trx.getTrxName());	
				boolean isProductionCreated=false;
				MProduction mp =null;
				int productionPlanLine=0;
				for (int i = 0; i < m_selectionList.size() && commitok; i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						//System.out.println("save_Production-----------------6------9------------");
						int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
						 //productName=product1.getName();
						 productName=product1.getValue();
						 String newName="";
						 boolean isAdult=isSelectionSelected(m_AdultList.get(i));
						 newName=productName;

						 Object m_attributesetInsValue = null;
						 int M_AttributeSetInstance_ID=0;
						 if(m_attributesetInsList.get(i) !=null)
						 {	 
							 //m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue(); // 02 July 09
							 m_attributesetInsValue = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
							 if(m_attributesetInsValue !=null)
							 { 
								 M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
								 /**
								  * Rifat Added 23 Dec 2018
								  *  update Ad_org_id for M_AttributeSetInstance record
								  */
								 MAttributeSetInstance maa=new MAttributeSetInstance(Env.getCtx(),M_AttributeSetInstance_ID,get_TrxName());
								 maa.setAD_Org_ID(AD_Org_ID);
                                 boolean isSaveProduction=maa.save();
                                 if(!isSaveProduction)
                                 {
                                    info="Error :Not updated M_AttributeSetInstance_ID Ad_ord";
                                    commitok=false;
                                 } 
                                 //Rifat End
							 }
						 }
						 BigDecimal productionQty=Env.ZERO; //26 Oct 10
						 BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
						 BigDecimal eggQty = new BigDecimal(((Textbox)m_EggQtyList.get(i)).getValue());
						 BigDecimal mortalityQty = new BigDecimal(((Textbox)m_mortalityQtyList.get(i)).getValue()); // 27 Oct 10
						 productionQty=birdQty.subtract(mortalityQty);//26 Oct 10
						  
						 Timestamp nextMoveDate= (Timestamp)nextDateList.get(i);
						 int productionDate=nextMoveDate.getDate();
						 nextMoveDate.setDate(productionDate-1);//Same Da
						 
						 //System.out.println("save_Production-----------------6------12------------newName::"+newName);
						 MProduct[] productList = MProduct.get (Env.getCtx(),"value='"+newName+"'",get_TrxName());
						 
						 
						 if(productList !=null && productList.length >0 && commitok) 
						 {
							 MProduct mProduct=productList[0];
							 //System.out.println(mProduct.toString());
							 int M_Product_ID=mProduct.getM_Product_ID();
							 
							 //System.out.println("save_Production-----------------6------13------------");
							 mp =null;
							 int M_Production_ID=0;
							 boolean isEggProduct=isEggProduct(productName);
							if(isEggProduct)
							{
								
							}
							else
							{
								 if(isProductionOrderCreated.containsKey(nextMoveDate))
								 {
									 //System.out.println("isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
									 mp=(MProduction)isProductionOrderCreated.get(nextMoveDate);
									 M_Production_ID=mp.getM_Production_ID();
								 }
								 else
								 {
									//System.out.println("ELSE ========isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
									//save MProduction 
									M_Production_ID=0;
									//mp=new MProduction(Env.getCtx(),M_Production_ID,null);
									mp=new MProduction(Env.getCtx(),M_Production_ID,get_TrxName()); // 18 Oct 10
									String productionName="ZeroDaysproduction-"+now;
									mp.setName(productionName);
									mp.setMovementDate(nextMoveDate);
									mp.set_ValueOfColumn("IsCreated", true);
									//mp.setIsCreated(true);
									mp.setAD_Org_ID(AD_Org_ID);
									boolean isSaveProduction=mp.save();
									M_Production_ID=mp.getM_Production_ID();
									isProductionCreated=true;
									info=info+M_Production_ID+"["+productionName+"]\n";
									//Muntasim 21 may 09
									if(!isSaveProduction)
									{
										info="Error :Not Saved Production";
										commitok=false;
									}
									else
									{
										mp.setDescription(M_Production_ID+"["+productionName+"]");
										if(!mp.save()){
											info="Error :Not Saved Production";
											commitok=false;
										}
									}
									isProductionOrderCreated.put(nextMoveDate, mp);
								 }
								
							}
									 
							
							int lineCount = 0;
							int Line=0;
							int M_ProductionPlan_ID=0;
							System.out.println("isEggProduct::"+isEggProduct);
							if(!isEggProduct && commitok)
							{	
								//if not product with 999 then this if  
								//save MProductionPlan
								//MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,null);
								MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());// 18 Oct 10
								mprodPlan.setM_Production_ID(M_Production_ID);
								mprodPlan.setM_Product_ID(M_Product_ID);
								mprodPlan.setM_Locator_ID(M_Locator_ID);
								//m_qty =birdQty;
								m_qty =productionQty;//27 Oct 10
								mprodPlan.setProductionQty(m_qty);
								mprodPlan.setAD_Org_ID(AD_Org_ID);
								productionPlanLine=productionPlanLine+10;
								mprodPlan.setLine(productionPlanLine);
								boolean isSaveProductionPlan=mprodPlan.save();
								M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
								productinPlanId_str=productinPlanId_str+M_ProductionPlan_ID+",";
								//info=info+"\nProductionPlan:"+mprodPlan.getLine()+"\n"; //23 June 09
								//System.out.println("isSaveProductionPlan::"+isSaveProductionPlan+"-----M_ProductionPlan_ID::"+M_ProductionPlan_ID+"---saved::i"+i);
			
								//save MProductionLine
								//insert product to be produced
								int M_ProductionLine_ID=0;
								//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
								MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());// 18 Oct 10
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Product_ID(M_Product_ID);
								mprodLine.setM_Locator_ID(M_Locator_ID);
								mprodLine.setMovementQty(m_qty);
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID="+M_Production_ID);//Muntasim 21 May 09
								mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
								Line=Line+100;
								mprodLine.setLine(Line);
								if (mprodLine.save())
								{	
									lineCount++;
									System.out.println(mprodLine.getMovementQty());
								}
								else{
									info="Error :Not Saved ProductionLine";
									commitok=false;
								}
							
								M_ProductionLine_ID=0;
								//mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
								mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); //18 Oct 10
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Product_ID(M_Product_ID1);
								mprodLine.setM_Locator_ID(M_Locator_ID);
								BigDecimal lineQty = birdQty;
								mprodLine.setMovementQty(lineQty.negate());
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
								String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
								int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
								mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
								Line=Line+100;
								mprodLine.setLine(Line);
								if (mprodLine.save())
								{	
									lineCount++;
									System.out.println(mprodLine.getMovementQty());
								}
								else
								{
									info="Error :Not Saved ProductionLine";
									commitok=false;
								}
								
								//27 Oct 10 
								/** by shyamal
								 * mortalityQty.compareTo(Env.ZERO)==0 is added  
								 * mortality exist or not production data will insert in M_ChickProd_Unhatched table
								 */
								
								if((mortalityQty.compareTo(Env.ZERO)==1 || mortalityQty.compareTo(Env.ZERO)==0) && commitok)//05 Jan 11 
								{
									 X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched=new X_M_ChickProd_Unhatched(Env.getCtx(),0,get_TrxName());
									 x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
									 x_M_ChickProd_Unhatched.setM_Production_ID(M_Production_ID);
									 x_M_ChickProd_Unhatched.setMovementDate(nextMoveDate); 
									 x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID1);
									 x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
									 x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
									 x_M_ChickProd_Unhatched.setT_Qty(birdQty);
									 x_M_ChickProd_Unhatched.setMortalityQty(mortalityQty);
									 x_M_ChickProd_Unhatched.setProcessed(true); // 05 Jan 11
									 if(!x_M_ChickProd_Unhatched.save())
									 {
										 commitok = false;
										 info=info+"Could not save in the custom table.";
										log.severe("Could not save in the custom table.");
									 }
								}
								
								
							}//if isEggProduct
						 }//if productList !=null 
						 else
						 {
							 //System.out.print("productList is null ");
							 info="Error :Production Product Not found";
						 }
					}// if isSelectionSelected
				}//m_selectionList.size() for loop
	
				
				//System.out.println("isProductionOrderCreated::"+isProductionOrderCreated);
				//15 June 09
				Set entries = isProductionOrderCreated.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext() && commitok) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      mp=(MProduction)entry.getValue();
			      int M_Production_ID=mp.getM_Production_ID();
			      productionOrderIDList.add(""+M_Production_ID);
			      System.out.println("M_Production_ID:::::::::::::::"+M_Production_ID);
					String retMsg="";
					System.out.println("run process 1 start================================================");
					KFGProductionProcess productionProcess=new KFGProductionProcess();
					retMsg=productionProcess.productionProcess(M_Production_ID, trx);
					//System.out.println("retMsg::"+retMsg);
					if(retMsg !=null && !retMsg.equals("OK"))
					{
						info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
						commitok = false; // flag off...
					}
					else
					{
					}
					System.out.println("run process 1 end\n\n\n\n\n\n======================================\n\n\n\n\n\n");
			    }//while end
			    
			    //27 Oct 10
			    System.out.println("Mortality run process 1 start");	
				entries = isInternalUseCreated.entrySet();
			    it = entries.iterator();
			    while (it.hasNext() && commitok) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      MInventory mInventoryForMortality=(MInventory)entry.getValue();
			      mInventoryForMortality.setDocAction(MInventory.DOCACTION_Complete); // 01 July 10
				  boolean isProcessed=mInventoryForMortality.processIt(MInventory.DOCACTION_Complete);// 01 July 10
				  if(!isProcessed)
				  {
					info=info+"Err:Mortality not Completed"; 
					commitok = false; //flag off....
				  }
				  if(!mInventoryForMortality.save())
				  {
					info=info+"Err:Mortality not Completed"; 
					commitok = false; //flag off....
				  }
				  else
				  {					  
					  System.out.println("Mortality Completed=====================================");
				  }
			    }
			    //int dfd = 1/0;
			    System.out.println("Mortality run process 1 end");

			    if(commitok)
			    {
			      trx.commit();
				  isSave=true;
			    }
			    else
			    {
			    	System.out.println("Bird production is not saved");
					info="<font color=red>Error :Production id:"+productionOrderIDList.toString()+" Not Saved.Plese Give entry Again.</font>";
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
			else {
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			   }
			}
			catch(Exception e)
			{
				System.out.println("Bird production run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				info="<font color=red>Error :Production id:"+productionOrderIDList.toString()+" Not Saved.Plese Give entry Again.</font>";
				productionOrderIDList.clear();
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
					trx.close();set_TrxName(null);
				}
			}
		}
	}	
	
	//private boolean isSave=false;
	private boolean cmd_save() throws Exception
	{
		//System.out.println("cmd_save=========================");
		//save_Production();
		save_Production1();
		return isSave;
	}	//	cmd_save

	
	/*
	 * 
	 * Save the production1
	 * 
	 */
	private void save_Production1() throws Exception
	{
		//20 Aug 09
		commitok = true;
		String shortage_msg1="";
		int AmortizationCharge_ID=0;
		int AmotizationProduction_id=0;
		BigDecimal Amortizationamt=Env.ZERO;
		boolean isInsufficient=false;
		 int NewProduction_ID=0;
		//checking for shortage of current product
		shortage_msg1=isAvailableCurrentProducts();
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			isInsufficient=true;
		}
		if(!isInsufficient)
		{
			//checking for shortage of feed/vaccine products
			String shortage_msg2=isAvailableProducts();
			if(shortage_msg2!=null && !shortage_msg2.equals(""))
			{
				isInsufficient=true;	
			}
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
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//  Organization
			int AD_Org_ID =0;
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			if(orgFieldvalue !=null)
			{	
				AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
			}
			else
			{
			}
			//  Locator
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			String locatorName="";
			int M_Locator_ID =0;
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				locatorName=locatorFieldKeyNamePair.getName();//27 Oct 10
			}
			if(locatorFieldvalue !=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			else
			{
			}

			//27 Oct 10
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

			String productName="";
			MProduct product1=null; 
			
			//start saving
			//	for all product lines
			Savepoint sp1=null;
			int savepoint_count=0;
			try
			{
				/*trx = Trx.get(trxName, true); //07 Oct 10
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1"); */
		      	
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
					commitok=false;
					return;
				}
		      	
		      	
			    if(trx.isActive())
			    {    
			    set_TrxName(trx.getTrxName());	
				boolean isProductionCreated=false;
				MProduction mp =null;
				int productionPlanLine=0;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						//System.out.println("save_Production-----------------6------9------------");
						int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
						 //productName=product1.getName();
						 productName=product1.getValue();
						 String newName="";
						 boolean isAdult=isSelectionSelected(m_AdultList.get(i));
						 newName=getNewName(productName,isAdult);

						 Object m_attributesetInsValue = null;
						 int M_AttributeSetInstance_ID=0;
						 if(m_attributesetInsList.get(i) !=null)
						 {	 
							 //m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue(); // 02 July 09
							 m_attributesetInsValue = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
							 if(m_attributesetInsValue !=null)
							 { 
								 M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
							 }
							 /**
							  * Rifat Added 23 Dec 2018
							  *  update Ad_org_id for M_AttributeSetInstance record
							  */
							 MAttributeSetInstance maa=new MAttributeSetInstance(Env.getCtx(),M_AttributeSetInstance_ID,get_TrxName());
							 maa.setAD_Org_ID(AD_Org_ID);
                             boolean isSaveProduction=maa.save();
                             if(!isSaveProduction)
                             {
                                info="Error :Not updated M_AttributeSetInstance_ID Ad_ord";
                                commitok=false;
                             } 
                             //Rifat End
						 }
						 BigDecimal productionQty=Env.ZERO; //26 Oct 10
						 BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
						 BigDecimal eggQty = new BigDecimal(((Textbox)m_EggQtyList.get(i)).getValue());
						 BigDecimal mortalityQty = new BigDecimal(((Textbox)m_mortalityQtyList.get(i)).getValue()); // 27 Oct 10
						 productionQty=birdQty.subtract(mortalityQty);//26 Oct 10
						  
						 Timestamp nextMoveDate= (Timestamp)nextDateList.get(i);
						 
						 //System.out.println("save_Production-----------------6------12------------newName::"+newName);
						 MProduct[] productList = MProduct.get (Env.getCtx(),"value='"+newName+"'",get_TrxName());
						 
						 
						 if(productList !=null && productList.length >0) 
						 {
							 MProduct mProduct=productList[0];
							 //System.out.println(mProduct.toString());
							 int M_Product_ID=mProduct.getM_Product_ID();
							 
							 //System.out.println("save_Production-----------------6------13------------");
							 mp =null;
							 int M_Production_ID=0;
							 boolean isEggProduct=isEggProduct(productName);
							if(isEggProduct)
							{	

								if(!isMaleProduct(productName))
								{
									if(isProductionOrderCreated.containsKey(nextMoveDate))
									 {
										 //System.out.println("isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
										 mp=(MProduction)isProductionOrderCreated.get(nextMoveDate);
										 M_Production_ID=mp.getM_Production_ID();
									 }
									 else
									 {
										//System.out.println("ELSE ========isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
										//save MProduction 
										M_Production_ID=0;
										//mp=new MProduction(Env.getCtx(),M_Production_ID,null);
										mp=new MProduction(Env.getCtx(),M_Production_ID,get_TrxName()); // 18 Oct 10
										String productionName="production-"+now;
										mp.setName(productionName);
										mp.setMovementDate(nextMoveDate);
										mp.set_ValueOfColumn("IsCreated", true);
										mp.setAD_Org_ID(AD_Org_ID);
										boolean isSaveProduction=mp.save();
										M_Production_ID=mp.getM_Production_ID();
										isProductionCreated=true;
										info=info+M_Production_ID+"["+productionName+"]\n";
										NewProduction_ID=M_Production_ID;
								//shyamal: For in m_chickprod_unhatch  table production_id at the time egg production production_id same fro male bird.	
										maleProductionIDForUnhatche=M_Production_ID;	
										
										//Muntasim 21 may 09
										if(!isSaveProduction)
										{
											info="Error :Not Saved Production";
											commitok=false;
										}
										else
										{
											mp.setDescription(M_Production_ID+"["+productionName+"]");
											if(!mp.save()){

												info="Error :Not Saved Production";
												commitok=false;
											}
										}
										isProductionOrderCreated.put(nextMoveDate, mp);
								      }
								}
							}
							else
							{
								 if(isProductionOrderCreated.containsKey(nextMoveDate))
								 {
									 //System.out.println("isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
									 mp=(MProduction)isProductionOrderCreated.get(nextMoveDate);
									 M_Production_ID=mp.getM_Production_ID();
								 }
								 else
								 {
									//System.out.println("ELSE ========isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
									//save MProduction 
									M_Production_ID=0;
									//mp=new MProduction(Env.getCtx(),M_Production_ID,null);
									mp=new MProduction(Env.getCtx(),M_Production_ID,get_TrxName()); // 18 Oct 10
									String productionName="production-"+now;
									mp.setName(productionName);
									mp.setMovementDate(nextMoveDate);
									mp.set_ValueOfColumn("IsCreated", true);
									mp.setAD_Org_ID(AD_Org_ID);
									boolean isSaveProduction=mp.save();
									M_Production_ID=mp.getM_Production_ID();
									isProductionCreated=true;
									info=info+M_Production_ID+"["+productionName+"]\n";
									//Muntasim 21 may 09
									if(!isSaveProduction)
									{
										info="Error :Not Saved Production";
										commitok=false;
									}
									else
									{
										mp.setDescription(M_Production_ID+"["+productionName+"]");
										if(!mp.save()){

											info="Error :Not Saved Production";
											commitok=false;
										}
									}
									isProductionOrderCreated.put(nextMoveDate, mp);
								 }
								
							}
									 
							
							int lineCount = 0;
							int Line=0;
							int M_ProductionPlan_ID=0;
							System.out.println("isEggProduct::"+isEggProduct);
							if(!isEggProduct)
							{	
								//if not product with 999 then this if  
								//save MProductionPlan
								//MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,null);
								MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());// 18 Oct 10
								mprodPlan.setM_Production_ID(M_Production_ID);
								mprodPlan.setM_Product_ID(M_Product_ID);
								mprodPlan.setM_Locator_ID(M_Locator_ID);
								//m_qty =birdQty;
								m_qty =productionQty;//27 Oct 10
								mprodPlan.setProductionQty(m_qty);
								mprodPlan.setAD_Org_ID(AD_Org_ID);
								productionPlanLine=productionPlanLine+10;
								mprodPlan.setLine(productionPlanLine);
								boolean isSaveProductionPlan=mprodPlan.save();
								M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
								productinPlanId_str=productinPlanId_str+M_ProductionPlan_ID+",";
								//info=info+"\nProductionPlan:"+mprodPlan.getLine()+"\n"; //23 June 09
								//System.out.println("isSaveProductionPlan::"+isSaveProductionPlan+"-----M_ProductionPlan_ID::"+M_ProductionPlan_ID+"---saved::i"+i);
			
								//save MProductionLine
								//insert product to be produced
								int M_ProductionLine_ID=0;
								//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
								MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());// 18 Oct 10
								mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
								mprodLine.setM_Product_ID(M_Product_ID);
								mprodLine.setM_Locator_ID(M_Locator_ID);
								mprodLine.setMovementQty(m_qty);
								mprodLine.setProcessed(false);
								mprodLine.setAD_Org_ID(AD_Org_ID);
								mprodLine.setDescription("M_Production_ID="+M_Production_ID);//Muntasim 21 May 09
								mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
								Line=Line+100;
								mprodLine.setLine(Line);
								mprodLine.save();
								if (mprodLine.save())
								{										
									//System.out.println(mprodLine.getMovementQty());
								}
								
							
								//27 Oct 10 
								/** by shyamal
								 * mortalityQty.compareTo(Env.ZERO)==0 is added  
								 * mortality exist or not production data will insert in M_ChickProd_Unhatched table
								 */
								
								if(mortalityQty.compareTo(Env.ZERO)==1 || mortalityQty.compareTo(Env.ZERO)==0)//05 Jan 11 
								{
									 X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched=new X_M_ChickProd_Unhatched(Env.getCtx(),0,get_TrxName());
									 x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
									 x_M_ChickProd_Unhatched.setM_Production_ID(M_Production_ID);
									 x_M_ChickProd_Unhatched.setMovementDate(nextMoveDate); 
									 x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID1);
									 x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
									 x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
									 x_M_ChickProd_Unhatched.setT_Qty(birdQty);
									 x_M_ChickProd_Unhatched.setMortalityQty(mortalityQty);
									 x_M_ChickProd_Unhatched.setProcessed(true); // 05 Jan 11
									 if(!x_M_ChickProd_Unhatched.save())
									 {
										 commitok = false;
										 info=info+"Could not save in the custom table.";
										log.severe("Could not save in the custom table.");
									 }
								}
								
								if(!isAdult)
								{	
									 System.out.println("productName"+productName);
									 boolean isGradeProduct=isGradeProduct(productName);
									 System.out.println("isGradeProduct"+isGradeProduct);
									// 20 Apr 10
									 if(isGradeProduct)
									 {
											M_ProductionLine_ID=0;
											//mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
											mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); //18 Oct 10
											mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
											mprodLine.setM_Product_ID(M_Product_ID1);
											mprodLine.setM_Locator_ID(M_Locator_ID);
											BigDecimal lineQty = birdQty;
											mprodLine.setMovementQty(lineQty.negate());
											mprodLine.setProcessed(false);
											mprodLine.setAD_Org_ID(AD_Org_ID);
											mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
											String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
											int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
											mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
											Line=Line+100;
											mprodLine.setLine(Line);
											if (mprodLine.save())
											{	
												lineCount++;
												//System.out.println(mprodLine.getMovementQty());
											}
											else
											{
												 commitok = false;
												 info=info+"Could not save in the mprodLine.";
											}
									 }
									 else
									 {
										///MProductBOM[] bomLines = MProductBOM.getBOMLines(mProduct);
									////////////////////shyamal
										int bomID=MPPProductBOM.getBOMSearchKey(mProduct);
										MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, get_TrxName());
										MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
									/////end////////////
										for (int j = 0; j < bomLines.length && commitok; j++)
										{
											MProduct product = bomLines[j].getProduct();
											int M_Product_ID_For_BOM=product.get_ID();
											M_ProductionLine_ID=0;
											//mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
											mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());// 18 Oct 10
											mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
											mprodLine.setM_Product_ID(M_Product_ID_For_BOM);
											mprodLine.setM_Locator_ID(M_Locator_ID);
											BigDecimal lineQty = bomLines[j].getQtyBOM().multiply(birdQty);
											mprodLine.setMovementQty(lineQty.negate());
											mprodLine.setProcessed(false);
											mprodLine.setAD_Org_ID(AD_Org_ID);
											mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
											if(M_Product_ID1==M_Product_ID_For_BOM)
											{	
												String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
												int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
												mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
											}
											Line=Line+100;
											mprodLine.setLine(Line);
											if (mprodLine.save())
											{	
												lineCount++;
												//System.out.println(mprodLine.getMovementQty());
											}
											else
											{
												commitok = false;
												 info=info+"Could not save in the mprodLine.";
											}
										}//bomLines.length for loop
									 }//if(isGradeProduct) else end
								}// if isAdult
								else
								{
									//if it is adult then 999 as plus qty and the other as minus qty
									String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
									int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
									M_ProductionLine_ID=0;
									//mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
									mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); // 18 Oct 10
									mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
									mprodLine.setM_Product_ID(M_Product_ID1);
									mprodLine.setM_Locator_ID(M_Locator_ID);
									mprodLine.setMovementQty(birdQty.negate());
									mprodLine.setProcessed(false);
									mprodLine.setAD_Org_ID(AD_Org_ID);
									mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
									mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
									Line=Line+100;
									mprodLine.setLine(Line);
									if (mprodLine.save())
									{	
										lineCount++;
										//System.out.println(mprodLine.getMovementQty());
									}
									else
									{
										commitok = false;
										 info=info+"Could not save in the mprodLine.";
									}
								}// else isAdult
							}//if isEggProduct
							else
							{
								String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
								int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
								if(!isMaleProduct(productName))
								{
									boolean isProductionPlanSaved=false;
									/////////////////Get tha attrib set of 999 and copy to it 777
									//if not product with 999 then this,there will be egg product with 777 in the bom of 999 product 
									///MProductBOM[] bomLines = MProductBOM.getBOMLines(mProduct);
								////////////////////shyamal
									int bomID=MPPProductBOM.getBOMSearchKey(mProduct);
									MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, get_TrxName());
									MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
								/////end////////////
									int M_Product_ID_For_BOM=0;
									for (int j = 0; j < bomLines.length && commitok; j++)
									{
										MProduct product = bomLines[j].getProduct();
										M_Product_ID_For_BOM=product.get_ID();
										if(!isProductionPlanSaved)
										{	
											//save MProductionPlan
											//MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,null);
											MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());// 18 Oct 10
											mprodPlan.setM_Production_ID(M_Production_ID);
											mprodPlan.setM_Product_ID(M_Product_ID_For_BOM);
											mprodPlan.setM_Locator_ID(M_Locator_ID);
											m_qty =eggQty;
											mprodPlan.setProductionQty(m_qty);
											mprodPlan.setAD_Org_ID(AD_Org_ID);
											productionPlanLine=productionPlanLine+10;
											mprodPlan.setLine(productionPlanLine);
											//Muntasim 25 May 09
											//String description=productName+"="+birdQty;
											//String description=productName+"="+birdQty; // 27 Oct 10  //Rifat blocked, geting this from findMaleFemaleProductCost method
											//mprodPlan.setDescription(description);
											boolean isSaveProductionPlan=mprodPlan.save();
											M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
											productinPlanId_str=productinPlanId_str+M_ProductionPlan_ID+",";
											//info=info+"\nProductionPlanLine: "+mprodPlan.getLine()+"\n"; //23 June 09
											//System.out.println("isSaveProductionPlan::"+isSaveProductionPlan+"-----M_ProductionPlan_ID::"+M_ProductionPlan_ID+"---saved::i"+i);
											isProductionPlanSaved=true;
										}
										int M_ProductionLine_ID=0;
										//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
										MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());// 18 Oct 10
										mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
										mprodLine.setM_Product_ID(M_Product_ID_For_BOM);
										mprodLine.setM_Locator_ID(M_Locator_ID);
										mprodLine.setMovementQty(eggQty);
										mprodLine.setProcessed(false);
										mprodLine.setAD_Org_ID(AD_Org_ID);
										mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 May 09
										int m_attributesetInsId=M_AttributeSetInstance_ID;
										mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsId);
										Line=Line+100;
										mprodLine.setLine(Line);
										if (mprodLine.save())
										{	
											lineCount++;
											//System.out.println(mprodLine.getMovementQty());
										}
										else
										{
											commitok = false;
											 info=info+"Could not save in the mprodLine.";
										}
										//amt
										//////////////////////////////////////////////////////////////////////////////////////////////////////////
										/*
										 * Rifat Added for Amortization cost check
										 */
										
										if(isEggProduct)
										{
											if(!isMaleProduct(productName))
											{
											 	BigDecimal totalAmt=Env.ZERO;
											 	String desc="";
											 	BigDecimal day=Env.ZERO;
											 	count=0;
											 	day=findAmortizationday(m_attributesetInsFromId,product1);
											 	
											 	/*. 
												 *  get total Amortization day from product category Description Field
												 * 11-04-2014-Rifat
												 */
											 	BigDecimal totalAmortizationDays=Env.ZERO;//rifat added
											 	//totalAmortizationDays=Env.ZERO;
											 	totalAmortizationDays=findtotalAmortizationDays(product1);
											 	if(totalAmortizationDays.compareTo(Env.ZERO)<1){
											 		FDialog.error(m_WindowNo, form, "Error", "Amotization day not Found for this bird.<br> " +
											 									"Bird Name "+product1.getName()+"<br>Bird Code "+product1.getValue()+" <br> For Setup Amotization day in Product category's PlannedMargin Field & contact with System Admin.");
													isEntered=false;
													return;
											 	}
											 	if(!isIntegerValue(totalAmortizationDays)){
											 		FDialog.error(m_WindowNo, form, "Error", "Fraction Amotization Day not allow <br> For Setup Amotization day in Product category's PlannedMargin field & contact with System Admin.");
													isEntered=false;
													return;
											 	}
											 	//end Rifat 11-04-2014
												if(day.compareTo(totalAmortizationDays)==-1){
													/**
													 * @Rifat Added for find mortization cost from cost field
													 * If not cost found then calculate from Mcost
													 * @Date 23-Nov 2014	
													 */
													BigDecimal costAmort=Env.ZERO;
													BigDecimal costtotal=Env.ZERO;
													Boolean isCostUpdate=false;
													count=0;
													costAmort=findAmortizationCost(m_attributesetInsFromId,product1);
												 	
												 	if(costAmort.compareTo(Env.ZERO)!=1){
												 		totalAmt=findMaleFemaleProductCost(m_attributesetInsFromId,product1);
												 		costtotal=totalAmt;
												 		if(count!=2){
													 		FDialog.error(m_WindowNo, form, "Error", "Not All Birds Amotization cost Found");
															isEntered=false;
															//return;
													 	}
												 	}
												 	else{
												 		costtotal=costAmort;
												 	}
													if(costtotal.compareTo(Env.ZERO) == 1)
													{
														Amortizationamt=Env.ZERO;
														if(costAmort.compareTo(Env.ZERO)!=1){ //end Date 23-Nov 2014 change
															Amortizationamt=totalAmt.divide(totalAmortizationDays, getPrecision(),BigDecimal.ROUND_HALF_UP);
															isCostUpdate=true;
														}
														else{
															Amortizationamt=costAmort;
														}
														AmortizationCharge_ID =findAmortization();
														if(Amortizationamt.compareTo(Env.ZERO)==1 ){
															//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
															mprodLine = new MProductionLine (Env.getCtx(),0,get_TrxName());// 18 Oct 10
															mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
															mprodLine.setM_Product_ID(AmortizationCharge_ID);
															mprodLine.setM_Locator_ID(M_Locator_ID);
															//mprodLine.setMovementQty(Amortizationamt.negate());//Per qty rate must be 1TK.
															mprodLine.setMovementQty(Amortizationamt.negate());//Per qty rate must be 1TK.
															mprodLine.setProcessed(false);
															mprodLine.setAD_Org_ID(AD_Org_ID);
															/*
															 * /do not change setDescription. 
															 * Cause, get total Amortization cost from Fact account description
															 * 05-01-2014-Rifat
															 */
															mprodLine.setDescription("AmortizationCharge For ||"+m_attributesetInsFromId); 
															//Rifat End
															mprodLine.setM_AttributeSetInstance_ID(0);
															Line=Line+100;
															mprodLine.setLine(Line);
															if (mprodLine.save())
															{	
																lineCount++;
																System.out.println(mprodLine.getMovementQty());
																MProductionPlan mprodPlan=new MProductionPlan(Env.getCtx(),M_ProductionPlan_ID,get_TrxName());
																mprodPlan.setDescription(descrip);
																if(!mprodPlan.save()){
																	commitok=false;
																	info=info+"MProductionPlan description not updated.";
																}
															}
															else
															{
																commitok=false;
																info=info+"Amortization Charge Line not saved <br>AmotizationProduction_id: "+AmotizationProduction_id;
															}
														}//Rifat End Amortization Check
													}
													else{

														commitok = false;
														FDialog.error(m_WindowNo, form, "Error", "Not All Birds Amotization cost Found");
														isEntered=false;
														//return;
													 
													}
													//updateAmortizationDay(day,m_attributesetInsFromId,product1);
													if(day.compareTo(Env.ZERO)==0){
														X_T_Amortization MAmortiza=new X_T_Amortization(Env.getCtx(),0,get_TrxName());
														MAmortiza.setAD_Org_ID(AD_Org_ID);
														MAmortiza.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
														MAmortiza.setM_Locator_ID(M_Locator_ID);
														//MAmortiza.setNumberOfDays(Env.ONE);
														MAmortiza.setNumberOfDays((Env.ONE).setScale(0,BigDecimal.ROUND_UNNECESSARY));//===Ayesha 11/07/2020; 1.0 to 1
														MAmortiza.setCost(Amortizationamt);
														 if(!MAmortiza.save())
														 {
															commitok = false;
															info=info+"Could not save in the Amotization table.";
															log.severe("Could not save Amotization in the custom table.");
															
														 }
													}
													else{
														if(isCostUpdate){
															StringBuffer sql = null;
															int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
															sql = new StringBuffer ("UPDATE " +
																	" t_amortization " +
																	//" Set numberofdays="+day.add(Env.ONE);
																	" Set numberofdays="+day.add(Env.ONE).setScale(0,BigDecimal.ROUND_UNNECESSARY)+//===Ayesha 11/07/2020; 278.0 to 278
																	//" ,cost=" +Amortizationamt+ 
																	" ,cost=" +Amortizationamt+ " , updated= '"+now+"'"+
																	" where " +
																	" AD_Client_ID=" +AD_Client_ID+
																	" AND AD_Org_ID=" +AD_Org_ID+
																	" AND M_Locator_ID=" +M_Locator_ID+
																	" AND M_attributesetinstance_ID=" +m_attributesetInsFromId+
																	" and age is null");
															int no = DB.executeUpdate(sql.toString(), get_TrxName());
															if(no==0){
																commitok = false;
																info=info+"Could not Update in the Amotization table.";
															}
														}
														else{
															StringBuffer sql = null;
															int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
															sql = new StringBuffer ("UPDATE " +
																	" t_amortization " +
																	//" Set numberofdays="+day.add(Env.ONE);
																	" Set numberofdays="+day.add(Env.ONE).setScale(0,BigDecimal.ROUND_UNNECESSARY)+ " , updated= '"+now+"'"+//===Ayesha 11/07/2020; 278.0 to 278
																	" where " +
																	" AD_Client_ID=" +AD_Client_ID+
																	" AND AD_Org_ID=" +AD_Org_ID+
																	" AND M_Locator_ID=" +M_Locator_ID+
																	" AND M_attributesetinstance_ID=" +m_attributesetInsFromId+
																	" and age is null");
															int no = DB.executeUpdate(sql.toString(), get_TrxName());
															if(no==0){
																commitok = false;
																info=info+"Could not Update in the Amotization table.";
															}
														}
													}
												}
												/**
												 * Rifat added for increase bird age not based on Amortization
												 * Date 14 nov 2015
												 */
												else{
													StringBuffer sql = null;
													int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
													sql = new StringBuffer ("UPDATE " +
															" t_amortization " +
															//" Set numberofdays="+day.add(Env.ONE);
															" Set numberofdays="+day.add(Env.ONE).setScale(0,BigDecimal.ROUND_UNNECESSARY)+ " , updated= '"+now+"'"+//===Ayesha 11/07/2020; 278.0 to 278
															" where " +
															" AD_Client_ID=" +AD_Client_ID+
															" AND AD_Org_ID=" +AD_Org_ID+
															" AND M_Locator_ID=" +M_Locator_ID+
															" AND M_attributesetinstance_ID=" +m_attributesetInsFromId+
															" and age is null");
													int no = DB.executeUpdate(sql.toString(), get_TrxName());
													if(no==0){
														commitok = false;
														info=info+"Could not Update in the Amotization table.";
													}
												}
												//enf Rifat
												
												
											}
										}
									}//bomLines.length for loop
								}
								
								//27 Oct 10
								MInventory mInventoryForMortality=null;
								String description="";
								if(isInternalUseCreated.containsKey(nextMoveDate))
								{
									mInventoryForMortality=(MInventory)isInternalUseCreated.get(nextMoveDate);
								}
								else
								{
									if(commitok && (mortalityQty.compareTo(Env.ZERO)==1 )) // 28 Dec 10
									{	
										mInventoryForMortality=new MInventory(Env.getCtx(), 0, get_TrxName());
										description="Mortality-"+now+"["+locatorName+"]";
										if(M_Production_ID>0)
										{
											description=description+"M_Production_ID:"+M_Production_ID;
										}
										mInventoryForMortality.setDescription(description);
										//C_DocType_ID=144;//Material Physical Inventory doc type for GardenAdmin
										//int C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG
										int C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
										mInventoryForMortality.setC_DocType_ID(C_DocType_ID);
										mInventoryForMortality.setM_Warehouse_ID(M_Warehouse_ID);
										mInventoryForMortality.setApprovalAmt(Env.ZERO);
										mInventoryForMortality.setAD_Org_ID(AD_Org_ID);
										mInventoryForMortality.setMovementDate(nextMoveDate);//added 12 jan
										
										boolean isSaveInternalUse_Inventory=mInventoryForMortality.save();
										if(!isSaveInternalUse_Inventory)
										{
											commitok = false;
											info=info+"InternalUse (Mortality)Inventory not saved.";
											System.out.println("InternalUse (Mortality)Inventory not saved");
										}
										info=info+"Mortality InternalUse Doc No : "+mInventoryForMortality.getDocumentNo()+"\n";
										isInternalUseCreated.put(nextMoveDate, mInventoryForMortality);
									}
								}
								MInventoryLine mInventoryLine=null;
								int C_Charge_ID=0;
								boolean isSaveInternalUse_InventoryLine=false;
								String InventoryType="C";
								//Mortality qty
								BigDecimal QtyInternalUse=mortalityQty;
								//System.out.println("TotalMortalityQty::"+TotalMortalityQty+"===QtyInternalUse mortalityQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));
								if(mInventoryForMortality !=null && QtyInternalUse.compareTo(Env.ZERO)==1 && commitok)
								{	
									description="Mortality ";
									BigDecimal m_AvlQty=Env.ZERO; //Changed by shusmita from birdQty; to 0 on 2020-06-18
									mInventoryLine=new MInventoryLine(mInventoryForMortality,M_Locator_ID,M_Product_ID,m_attributesetInsFromId,m_AvlQty,Env.ZERO);
									C_Charge_ID=1000092; // C_Charge_ID for mortality
									mInventoryLine.setC_Charge_ID(C_Charge_ID);
									mInventoryLine.setQtyInternalUse(QtyInternalUse);
									InventoryType="C";  //INVENTORYTYPE_ChargeAccount
									mInventoryLine.setInventoryType(InventoryType);
									mInventoryLine.setDescription(description);
									mInventoryLine.setAD_Org_ID(AD_Org_ID);
									isSaveInternalUse_InventoryLine=mInventoryLine.save();
									if(!isSaveInternalUse_InventoryLine)
									{
										commitok = false;
										info=info+"InternalUse (Mortality)InventoryLine not saved.";
										System.out.println("InternalUse(Mortality) InventoryLine not saved");
									}
									
									//when giving internal use then there will also be an entry
									if(commitok && (mortalityQty.compareTo(Env.ZERO)==1))//05 Jan 11
									{
									 X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched=new X_M_ChickProd_Unhatched(Env.getCtx(),0,get_TrxName());
									 x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
									 ///x_M_ChickProd_Unhatched.setM_Production_ID(M_Production_ID);  //blockby shyamal
									 x_M_ChickProd_Unhatched.setM_Production_ID(maleProductionIDForUnhatche);
									 x_M_ChickProd_Unhatched.setMovementDate(nextMoveDate); 
									 x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID1);
									 x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
									 x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
									 x_M_ChickProd_Unhatched.setT_Qty(birdQty);
									 x_M_ChickProd_Unhatched.setMortalityQty(mortalityQty);
									 x_M_ChickProd_Unhatched.setProcessed(true); // 05 Jan 11
									 if(!x_M_ChickProd_Unhatched.save())
									 {
										 commitok = false;
										 info=info+"Could not save in the custom table.";
										log.severe("Could not save in the custom table.");
									 }
									}

								}
								/** by shyamal on 15-01-14
								 * mortalityQty.compareTo(Env.ZERO)==0 is added  
								 * mortality exist or not production data will insert in M_ChickProd_Unhatched table
								 * at the time egg production male bird entry should be in  M_ChickProd_Unhatched table
								 */
								else 
									if(commitok && (mortalityQty.compareTo(Env.ZERO)==0))//05 Jan 11
									{
									 X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched=new X_M_ChickProd_Unhatched(Env.getCtx(),0,get_TrxName());
									 x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
									 x_M_ChickProd_Unhatched.setM_Production_ID(maleProductionIDForUnhatche);
									 x_M_ChickProd_Unhatched.setMovementDate(nextMoveDate); 
									 x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID1);
									 x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
									 x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
									 x_M_ChickProd_Unhatched.setT_Qty(birdQty);
									 x_M_ChickProd_Unhatched.setMortalityQty(mortalityQty);
									 x_M_ChickProd_Unhatched.setProcessed(true); // 05 Jan 11
									 if(!x_M_ChickProd_Unhatched.save())
									 {
										 commitok = false;
										 info=info+"Could not save in the custom table.";
									 }
									}
								//end shyamal

							}//else isEggProduct end
							//Save extra productline
							boolean isSaveXraProduct=save_extraProduct(M_ProductionPlan_ID,M_Locator_ID,AD_Org_ID,Line,i,M_Production_ID);
							//System.out.println("Total Lines:"+lineCount);
						 }//if productList !=null 
						 else
						 {
							 commitok = false;
							 info="Error :Production Product Not found";
						 }
					}// if isSelectionSelected
				}//m_selectionList.size() for loop
				Set entries = isProductionOrderCreated.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext() && commitok) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      mp=(MProduction)entry.getValue();
			      int M_Production_ID=mp.getM_Production_ID();
			      productionOrderIDList.add(""+M_Production_ID);
					String retMsg="";
					KFGProductionProcess productionProcess=new KFGProductionProcess();
					retMsg=productionProcess.productionProcess(M_Production_ID, trx);
					if(retMsg !=null && !retMsg.equals("OK"))
					{
						info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
						commitok = false; // flag off...
					}
					//=======Added by shusmita on 06-11-2020
					else{
						mp.setDocStatus("CO");
						if(!mp.save()) {
							info="Error:"+retMsg +"\n Production order is not updated with complete status.";
							commitok = false;
						}
							
					}
					//=======End by shusmita on 06-11-2020
					}//while end
			    	
				entries = isInternalUseCreated.entrySet();
			    it = entries.iterator();
			    while (it.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      MInventory mInventoryForMortality=(MInventory)entry.getValue();
			      mInventoryForMortality.setDocAction(MInventory.DOCACTION_Complete); // 01 July 10
				  boolean isProcessed=mInventoryForMortality.processIt(MInventory.DOCACTION_Complete);// 01 July 10
				  if(!isProcessed)
				  {
					info=info+"Err:Mortality not Completed"; 
					commitok = false; //flag off....
				  }
				  if(!mInventoryForMortality.save())
				  {
					info=info+"Err:Mortality not Completed"; 
					commitok = false; //flag off....
				  }
			    }
			    if(commitok)
			    {
			      trx.commit();
				  	isSave=true;
			    }
			    else
			    {
					info="<font color=red>Error :Production id:"+productionOrderIDList.toString()+" Not Saved.Plese Give entry Again.</font>"+"<br>"+info;
					isSave=false;					
			    	try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						errorMsg = e1.getMessage();
					}
			    }
			  }
			else {
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					errorMsg = e1.getMessage();
				}
				isSave = false;
				info=info+errorMsg+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			   }
			}
			catch(Exception e)
			{
				errorMsg = e.getMessage();
				info="<font color=red>Error :Production id:"+productionOrderIDList.toString()+" Not Saved.Plese Give entry Again.</font>";
				productionOrderIDList.clear();
				isSave=false;
		    	try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					errorMsg = e1.getMessage();
				}
				System.out.println("Transaction has rollbacked");			
			}
			finally
			{
				if(trx !=null)
				{
					trx.close();
					set_TrxName(null);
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
		//System.out.println("valueChange::name"+name+"value::"+value);
		//log.config(name + "=" + value);
		if (value == null)
		{
			AD_Org_ID=0;
		}
		else
		{	
			//System.out.println("valueChange::value"+value);
			if(((String)name).equals("AD_Org_ID"))
			{
				//System.out.println("valueChange===value::||"+value+"||");
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
				}
				else
				{
					AD_Org_ID=0;
				}
				//System.out.println("valueChange===AD_Org_ID::"+AD_Org_ID);
			}
			else
			{
				//System.out.println("=======else1=======");
			}
	
			if((""+name).equals("M_Locator_ID"))
			{
				M_Locator_ID=Integer.parseInt((""+value));
				//System.out.println("valueChange===M_Locator_ID::"+M_Locator_ID);
			}
			else
			{
				//System.out.println("===========else2==========");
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

		//System.out.println("valueChange===AD_Org_ID::"+AD_Org_ID+"M_Locator_ID::"+M_Locator_ID);
		//createMainPanel();
		//sizeIt();
		//enableOK();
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
	
	
	/*
	 * get the new product name
	 * 
	 */
	private String getNewName(String productName,boolean isAdult) throws Exception
	{
		String newProductName="";
		int subStr2IntVal=0;
		String subStr1="",subStr2="",subStr3="";
		String paddingString="";
		 try
		   {
				subStr1=productName.substring(0, 3);
				subStr2=productName.substring(3, 6);
				//Muntasim code blocked 15 Jan
				//subStr3=productName.substring(6, productName.length());
				subStr2IntVal=Integer.parseInt(subStr2);
				if(isAdult)
				{
					if(subStr2IntVal > 120) 
					//if(subStr2IntVal > 5) //chnaged for testing
					{	
						paddingString="999";
						newProductName=subStr1+paddingString+subStr3;
					}
					else
					{
						newProductName="youngBird";
					}
				}
				else
				{	
					if(subStr2IntVal== 999)
					{
						//paddingString="777";
						//newProductName=subStr1+paddingString+subStr3;
						newProductName=productName;
					}
					else
					{
						int nextVal=subStr2IntVal+1;
						String nextValStr=""+nextVal;
						char c='0';
						paddingString=paddingString(nextValStr,3,c,true);
						newProductName=subStr1+paddingString+subStr3;
					}
				}
				
		   }
		   catch (Exception e)
		   {
		     System.out.println("e"+e.getMessage());
		   } 
		return newProductName;
	}	//	cmd_save
	

	
	
	/**
	  ** pad a string S with a size of N with char C 
	  ** on the left (True) or on the right(flase)
	  **/
	  public synchronized String paddingString
	      ( String s, int n, char c , boolean paddingLeft  ) {
	    StringBuffer str = new StringBuffer(s);
	    int strLength  = str.length();
	    if ( n > 0 && n > strLength ) {
	      for ( int i = 0; i <= n ; i ++ ) {
	            if ( paddingLeft ) {
	              if ( i < n - strLength ) str.insert( 0, c );
	            }
	            else {
	              if ( i > strLength ) str.append( c );
	            }
	      }
	    }
	    return str.toString();
	  }
	  
	  /*
	   * check if it is is an egg product
	   * 
	   */
	  private boolean isEggProduct(String productName)
	  {
		boolean isEggProduct=false;
		int subStr2IntVal=0;
		String subStr2="";
		 try
		   {
				subStr2=productName.substring(3, 6);
				subStr2IntVal=Integer.parseInt(subStr2);
				if(subStr2IntVal== 999)
				{
					isEggProduct=true;
				}
		   }
		   catch (Exception e)
		   {
		     System.out.println("e"+e.getMessage());
		   } 
		  return isEggProduct;
	  }
	  
	  	/*. 
		 *  get total Amortization day from product category Description Field
		 * 11-04-2014-Rifat
		 */
	  private BigDecimal findtotalAmortizationDays(MProduct mproduct){
		  
		  MProductCategory mpc=new MProductCategory(Env.getCtx(),mproduct.getM_Product_Category_ID(),get_TrxName());
		  try {
			BigDecimal amortDay=mpc.getPlannedMargin();
			return amortDay;
		} catch (Exception e) {
			FDialog.error(m_WindowNo, form, "Error", "Amotization day not setup correctly in Product category's PlannedMargin field.<br> " +
						"Bird Name "+mproduct.getName()+"<br>Bird Code "+mproduct.getValue()+" <br> contact with System Admin.");
			 return Env.ZERO;
		}
		  
		 
	  }
	  
	/**
	 * Rifat Added for find mortization cost from cost field
	 * @Date 23-Nov 2014	  
	 * @param attribute_ID
	 * @param mproduct
	 * @return
	 */
	private BigDecimal findAmortizationCost(int attribute_ID,MProduct mproduct)
	{
		  	BigDecimal costs=Env.ZERO;
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(" select coalesce(cost,0) as c from t_amortization " +
					" where " +
					" AD_Client_ID=" +AD_Client_ID+
					" AND AD_Org_ID=" +AD_Org_ID+
					" AND M_Locator_ID=" +M_Locator_ID+
					" AND M_attributesetinstance_ID=" +attribute_ID+
					" AND age is null");
			log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					costs=rs.getBigDecimal(1);
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
				System.out.println("exp"+e.getMessage());
			}
				
	  
			return costs;
	  }
	  /*
	   * check Mcost for both Male and Female Bird
	   * 1,3,5 are female Bird
	   * written Rifat
	   * 
	   */
	  int count=0;
	  String infocost="";
	  String descrip="";
	  
	  /**
	   * @Rifat Added for get bird cost from M_Cost deatis
	   * Date 25 Nov 2014
	   * 
	   */
	  private BigDecimal findMaleFemaleProductCost(int attribute_ID,MProduct mproduct){
		  	BigDecimal totalAmt=Env.ZERO;
		  	Boolean isnestOnly=false;
		  	String nextPCode="";
		  	count=0;
		  	String m_attributeset="";
		  	for(int i=0;i< amortizationList.size();i++){
				Vector pline=(Vector)amortizationList.get(i);
		 		String productvalue1=(String)pline.get(2);
		 		String productvalue0=(String)pline.get(0);
		 		if(mproduct.getValue().compareTo(productvalue0)==0){
		 			m_attributeset=m_attributeset+productvalue1;
		 			if(productvalue0.compareTo("111999")==0){
		 				isnestOnly=true;
		 				nextPCode="112999";
		 			}
		 			if(productvalue0.compareTo("113999")==0){
		 				isnestOnly=true;
		 				nextPCode="114999";
		 			}
		 			
		 			//02 Nov 2015, changed by rifat to include GP Indian River male bird check
		 			if(productvalue0.compareTo("171999")==0){
		 				isnestOnly=true;
		 				nextPCode="172999";
		 			}
		 			if(productvalue0.compareTo("173999")==0){
		 				isnestOnly=true;
		 				nextPCode="174999";
		 			}
		 			break;
		 		}
		  	}
		  	for(int i=0;i< amortizationList.size();i++){
				Vector pline=(Vector)amortizationList.get(i);
		 		String productvalue1=(String)pline.get(2);
		 		String productvalue0=(String)pline.get(0);
		 		if(mproduct.getValue().compareTo(productvalue0)==0){
		 			continue;
		 		}
		 		if(isnestOnly && productvalue0.compareTo(nextPCode)==0){
		 			m_attributeset=m_attributeset+","+productvalue1;
		 		}
		 		if(!isnestOnly){
		 			m_attributeset=m_attributeset+","+productvalue1;
		 		}
		  	}

			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(" select coalesce(sum(coalesce(amt,0)),0) from M_ProductionLine pl" +
					" join M_costdetail cl on (cl.M_ProductionLine_ID=pl.M_ProductionLine_ID)" +
					" where M_Locator_ID="+M_Locator_ID +
					" and movementqty>0 and pl.m_attributesetinstance_Id in (" +m_attributeset+
					") and cl.m_attributesetinstance_Id in (" +m_attributeset+
					")");
			log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					totalAmt=rs.getBigDecimal(1);
					count=2;
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
				System.out.println("exp"+e.getMessage());
			}
		  
		  return totalAmt;
	  }
	  
	  
	  
	  /*
	   * check Mcost for both Male and Female Bird
	   * 1,3,5 are female Bird
	   * 
	   * 
	   */
	  private BigDecimal findAmortizationday(int attribute_ID,MProduct mproduct)
	  {
		  	BigDecimal numofDays=Env.ZERO;
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(" select coalesce((numberofdays),0) from t_amortization " +
					" where " +
					" AD_Client_ID=" +AD_Client_ID+
					" AND AD_Org_ID=" +AD_Org_ID+
					" AND M_Locator_ID=" +M_Locator_ID+
					" AND M_attributesetinstance_ID=" +attribute_ID+
					" AND age is null AND numberofdays is not null");
			log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					numofDays=rs.getBigDecimal(1);
					count++;
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
				System.out.println("exp"+e.getMessage());
			}
				
	  
			return numofDays;
	  }
	  /*
	   * check if it is is an Grade product
	   * @date 20 Apr 10
	   */
	  private boolean isGradeProduct(String productName)
	  {
		boolean isGradeProduct=false;
		int subStr2IntVal=0;
		String subStr2="",subStr3="";
		 try
		   {
				subStr2=productName.substring(3, 6);
				subStr2IntVal=Integer.parseInt(subStr2);
				if(subStr2IntVal!= 999)
				{
					if(productName.length()>6)
					{	
						subStr3=productName.substring(6, productName.length());
						System.out.println("subStr3::"+subStr3);
						isGradeProduct=true;
					}
				}
		   }
		   catch (Exception e)
		   {
		     System.out.println("e"+e.getMessage());
		   } 
		  return isGradeProduct;
	  }


	  /*
	   * check if it is is an male product
	   * 
	   */
	  private boolean isMaleProduct(String productName)
	  {
		boolean isMaleProduct=false;
		int subStr1IntVal=0;
		String subStr1="";
		String subStr2="";
		 try
		   {
			
			 //System.out.println("productName.substring(2, 3):"+productName.substring(2, 3)+"productName.substring(3, 3):"+productName.substring(2, 3)+"productName.charat::"+productName.charAt(2));
				subStr1=productName.substring(2, 3);
				subStr1IntVal=Integer.parseInt(subStr1);
				if(subStr1IntVal== 6)
				{
					isMaleProduct=true;
				}
				//System.out.println("productName::"+productName+"@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@productName.substring(0,3):"+productName.substring(0,3));
				// 26 July 09 For COBB male
				subStr2=productName.substring(0,3);
				if(subStr2.equals("112") || subStr2.equals("114") || subStr2.equals("162") || subStr2.equals("164") || subStr2.equals("172") || subStr2.equals("174")
						|| subStr2.equals("142") || subStr2.equals("144") // by ayesha for ROSS
						)	//17 Oct 2015, changed by shohorab to include GP Indian River male bird check
				{
					isMaleProduct=true;
				}
		   }
		   catch (Exception e)
		   {
		     System.out.println("e"+e.getMessage());
		   } 
		  return isMaleProduct;
	  }

	  
	  /*
	   * Save the extra products
	   * 
	   */
	  
		private boolean save_extraProduct(int M_ProductionPlan_ID,int M_Locator_ID,int AD_Org_ID,int Line,int position,int M_Production_ID)
		{
			//System.out.println("---------------save_extraProduct  1-------------------");
			int Line1=Line;
			String btnName="addButton"+position;
			
			ArrayList extraProductList=new ArrayList();
			
			//System.out.println("addButton name ::"+btnName+"extraproduct_hm::"+extraproduct_hm);
			
			if(extraproduct_hm!=null && extraproduct_hm.containsKey(btnName))
			{
				extraProductList=(ArrayList)extraproduct_hm.get(btnName);
			}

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
							//System.out.println("---------------save_extraProduct  2-------------------");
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
						//System.out.println("---------------save_extraProduct  3-------------------");
						int M_ProductionLine_ID=0;
						//System.out.println("---------------save_extraProduct  extraQnty:"+extraQnty+"extraQnty.compareTo(Env.ZERO)::"+extraQnty.compareTo(Env.ZERO));
						//if(extraQnty.compareTo(Env.ZERO)!=0)//23 June 09
						//System.out.println("---------------save_extraProduct  extraQnty.compareTo(Env.ZERO)::"+extraQnty.compareTo(Env.ZERO));
						if(extraQnty.compareTo(Env.ZERO)> 0)//05 July 09
						{	
							//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
							MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());// 18 Oct 10
							mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());
							mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
							mprodLine.setM_Product_ID(productId);
							mprodLine.setM_Locator_ID(M_Locator_ID);
							//System.out.println("---------------save_extraProduct  4-------------------");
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
							//System.out.println("---------------save_extraProduct  5-------------------");
							if(!mprodLine.save()){
								commitok = false;
								info=info+"Could not save in the Extra Product ProductionLine.";
							}else
							{
								System.out.println(mprodLine.getMovementQty());
							}
					
						}
						//System.out.println("---------------save_extraProduct  6-------------------");
					}//v_m !=null if loop end
				}//extraProductList.size() for loop end
			}//extraProductList !=null if loop end
			return true;
		}	// save_extraProduct
		
		
		/*
		 * Delete alll the records as an error has been occured.
		 */
		
		private boolean deleteAllRecords() throws Exception 
		{
			boolean retVal=false;
			if(productionOrderIDList !=null && productionOrderIDList.size()>0)
			{
				if(!productinPlanId_str.equals("") && productinPlanId_str.endsWith(","))
				{
					productinPlanId_str=productinPlanId_str.substring(0, productinPlanId_str.length()-1);
				}
				String sql="";
				sql = " DELETE  FROM M_ProductionLine "
					+ " WHERE M_ProductionLine_ID in "
					+ "("+productinPlanId_str+")";
				System.out.println("sql::"+sql);
				//DB.executeUpdate(sql, trxName);
				DB.executeUpdate(sql, null);	// 07 Sep 09
				for(int i=0; i< productionOrderIDList.size() ; i++)	
				{	
					int M_Production_ID=0;
					String productinOrderID_str=(String)productionOrderIDList.get(i);
					M_Production_ID=Integer.parseInt(productinOrderID_str);
					sql = " DELETE  FROM M_ProductionPlan "
						+ " WHERE M_Production_ID in "
						+ "("+M_Production_ID+")";
					System.out.println("sql::"+sql);
					//DB.executeUpdate(sql, trxName);
					DB.executeUpdate(sql, null);// 07 Sep 09
					sql = " DELETE  FROM M_Production "
						+ " WHERE M_Production_ID in "
						+ "("+M_Production_ID+")";
					System.out.println("sql::"+sql);
					//DB.executeUpdate(sql, trxName);
					DB.executeUpdate(sql, null); // 07 Sep 09
				}
			}
			return retVal;
		}
		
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

		//15 jan query marged
		public Vector asiList(int M_AttributeSet_ID,int MAttributeSetInstanceID)
		{
			Vector v=null;
			Vector v1=null;
			String desc="";
			ArrayList vList=new ArrayList();
			 String sql="" +
			 		"SELECT " 
			 + " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber " 
					//,mau.M_Attribute_ID,mau.SeqNo  
			 + " 	FROM  "
			 + " 	m_attributeinstance  mai "
			 + " 	,M_AttributeUse mau "
			 + " 	WHERE "
			 +"     m_attributesetinstance_id="+MAttributeSetInstanceID+""
			 + " 	and " 
			 + "    mau.M_AttributeSet_ID="+M_AttributeSet_ID+" "
			 + " 	and mai.m_attribute_id=mau.m_attribute_id "
			 + " 	ORDER BY mau.SeqNo";
			 System.out.println("asiList::::sql::"+sql);
		 		try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					int index=0;
					while (rs.next())
					{
						String m_attribute_id_str=rs.getString(1);
						String isActive=rs.getString(2);
						String m_attributevalue_id=rs.getString(3);
						String value=rs.getString(4);
						String value_number=rs.getString(5);
						
						
						
						if(value == null)
						{
							value="0";
						}
						if(value !=null && value.equals("null"))
						{
							value="0";
						}
						v1=new Vector();
						v1.add(0, ""+m_attribute_id_str);
						v1.add(1, ""+isActive);
						v1.add(2, ""+m_attributevalue_id);
						v1.add(3, ""+value);
						v1.add(4, ""+value_number);
						
						int m_attribute_id=Integer.parseInt(m_attribute_id_str);
						vList.add(index,v1);
						index++;//== Ayesha 15/07/2020 for selecting attribute
						desc=desc+"_"+value;
					}
					rs.close();
					pstmt.close();
					
					
					if(desc.startsWith("_"))
					{
						desc=desc.substring(1);
					}
					
					v=new Vector();
					v.add(0, desc);
					v.add(1, vList);
				}
				catch (Exception e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}
			return v;
		}
		
		
		private String isAvailableProducts() throws Exception
		{
			//System.out.print("------------------------------------------qqqqqqqqqqqqqqqqqqq");
			boolean isAvailable=true;
			HashMap hm=new HashMap();
			Vector v=new Vector();
			String isShortage="N";
			String productIdStr="";
			String shortage_msg="";
			String productValue="";
			String givenProductList_hm_key="";
			givenProductList_hm=new HashMap();
			
			HashMap totalQtyMap=new HashMap();
			
			for (int line = 0;line < m_selectionList.size(); line++)
			{
				if (isSelectionSelected(m_selectionList.get(line)))
				{
					int M_Product_ID_For_BOM = ((Integer)m_productList.get(line)).intValue();
					MProduct selected_product=new MProduct(Env.getCtx(),M_Product_ID_For_BOM,null);
					productValue=selected_product.getValue();
					
					
					hm=new HashMap();//03 June 09
					//03 June 09
					String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(line);
					int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

					MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
					String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

					//Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(line)).getValue(); // 02 July 09
					Object m_attributesetInsValue = (Object)((WPAttributeEditor2)m_attributesetInsList.get(line)).getValue();
					if(m_attributesetInsValue !=null)
					{ 
						 M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
					}
					MAttributeSetInstance mAttributeSetInstanceTo=new MAttributeSetInstance(ctx,M_AttributeSetInstance_ID,null);
					String mAttributeSetInstanceToDesc=mAttributeSetInstanceTo.getDescription();
					
					givenProductList_hm_key=productValue+"#"+mAttributeSetInstanceFromDesc +"#"+mAttributeSetInstanceToDesc+"";

					String btnName="addButton"+line;
					ArrayList extraProductList=new ArrayList();
					//System.out.println("bproduct.getValue()::"+selected_product.getValue()+"btnName::"+btnName+"\n\nextraproduct_hm::"+extraproduct_hm);
					if(extraproduct_hm!=null && extraproduct_hm.containsKey(btnName))
					{
						extraProductList=(ArrayList)extraproduct_hm.get(btnName);
						productIdStr="";
					}
					System.out.println("extraProductList:::"+extraProductList);
					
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
								}//v_m.size() for loop
								productIdStr=productIdStr+productId+",";
								MProduct bproduct=new MProduct(Env.getCtx(),productId,null);
								v=new Vector();
								v.add(0,bproduct.getValue());
								v.add(1,bproduct.getName());
								v.add(2,extraQnty);
								v.add(3,Env.ZERO); //avl qty
								v.add(4,""+extraQnty.negate()); //shortage qty
								v.add(5,"Y"); // is shortage
								hm.put(""+productId, v);
								//30 June 09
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
								//System.out.println("s="+s+"-----extraQnty::"+extraQnty+"---productAttribute1Value::"+productAttribute1Value+"-----productId::---"+productId+"bproduct.getValue()::"+bproduct.getValue());
							}//v_m !=null
						}//extraProductList.size() for loop  end
					}//extraProductList !=null if loop

					//Muntasim 21 May 09
					//if(!productIdStr.equals(""))
					if(!productIdStr.equals("") && productIdStr.endsWith(","))
					{
						productIdStr=productIdStr.substring(0, productIdStr.length()-1);
					}
					if(productIdStr.equals(""))
					{
						continue;
					}
					int count=0;
					StringBuffer sql = new StringBuffer("");
					int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
					sql = new StringBuffer("");
					sql.append(
							"SELECT"+ 
							//-- Product
							" s.M_Product_ID,"+  //1
							//-- Storage
							//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable" + //2 // 19 Nov 09
							" coalesce(sum(s.qtyonhand), 0) AS QtyAvailable" + //2 19 Nov 09
							//" FROM M_Storage s"+
							" FROM M_StorageOnhand s"+
							//" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
							//" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
							" WHERE " +
							"s.AD_Org_ID="+AD_Org_ID+" AND s.AD_Client_ID="+AD_Client_ID+" AND s.M_Locator_ID="+M_Locator_ID+" " +
							" AND s.M_Product_ID in ("+productIdStr+")" +
							" group by s.M_Product_ID" 
							);
					//System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
								//System.out.println("--avlQty_str::---->"+avlQty_str);
								if(hm.containsKey(""+product_id))
								{
									//System.out.println("--match###############################----");
								    v=(Vector)hm.get(""+product_id);
								    BigDecimal avlQty=new BigDecimal(avlQty_str);
								    BigDecimal givenQty=(BigDecimal)v.get(2);
								    shortageQty=avlQty.subtract(givenQty);
								    //Muntasim 21 May 09 
								    v.set(3,avlQty);
									v.set(4,""+shortageQty);
								    
								    
									System.out.println("--shortageQty::---->"+shortageQty);
									System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######################----");
									if(shortageQty.compareTo(Env.ZERO)==-1)
									{
										//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######if################----");
										isShortage="Y";
										isAvailable=false;
									}
									else
									{
										System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"#######else###############----");
										isShortage="N";
									}
								    //Muntasim 21 May 09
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
					
					givenProductList_hm.put(givenProductList_hm_key,hm);
					
					if(count==0)
					{
						isAvailable=false;
					}
					
					//30 June 09
					/*
					if(!isAvailable)
					{
					  System.out.print("btnName::---"+btnName);
					  break;	
					}
					*/
				}//isSelectionSelected(m_selectionList.get(line))
			}//m_selectionList if loop
			
			
			//System.out.println("givenProductList_hm::"+givenProductList_hm);
			//30 June 09 blocked	
			/*
			//04 June 09
			if(givenProductList_hm !=null && givenProductList_hm.size()>0)
			{	
				Iterator iterator = givenProductList_hm.keySet().iterator();
				while( iterator. hasNext() )
				{
					String key=(String)iterator.next();
					hm=(HashMap)givenProductList_hm.get(key);
					Iterator iterator1 = hm.keySet().iterator();
					while( iterator1. hasNext() )
					{
						String key1=(String)iterator1.next();
						v=(Vector)hm.get(key1);
						isShortage=(String)v.get(5);
						String shortageQty_str=(String)v.get(4);
						if(isShortage.equals("Y"))
						{
							if(shortageQty_str.equals("0"))
							{
								continue;
							}
							isAvailable=false;
							break;
						}
					}
				}
			}
            */
			
			//System.out.println("isAvailable::"+isAvailable);
			//System.out.println("givenProductList_hm::"+givenProductList_hm);
			
			//30 June 09
				if(givenProductList_hm !=null && givenProductList_hm.size()>0)
				{	
					shortage_msg="<table border='1'>";
					Iterator iterator = givenProductList_hm.keySet().iterator();
					while( iterator. hasNext() )
					{
						String key=(String)iterator.next();
						System.out.println("key:"+key);
						StringTokenizer st = new StringTokenizer(key,"#");
						int count=0;
						String prodName1="";
						String fromAttrib="";
						String toAttrib="";
						String sub_msg="";
						while(st.hasMoreTokens()) 
						{
						    if(count==0)
						    {
						    	prodName1 = st.nextToken();
						    	sub_msg="<tr BGCOLOR='#87AFC7'><td><font size=1>Product<font></td><td><font size=1>ShortageQtyFor Line:<br>"+prodName1+"</font></td></tr>";
						    	break;
						    }
						}   

						hm=(HashMap)givenProductList_hm.get(key);
						System.out.println("hm::"+hm);
						Iterator iterator1 = hm.keySet().iterator();
						while( iterator1. hasNext() )
						{
							String key1=(String)iterator1.next();
							System.out.println("key1:"+key1);
							v=(Vector)hm.get(key1);
							System.out.println("v:"+v);
							isShortage=(String)v.get(5);
							if(isShortage.equals("Y"))
							{
								String prodValue=(String)v.get(0);
								String prodName=(String)v.get(1);
								BigDecimal givenQty=(BigDecimal)v.get(2); //09 Sep 09
								String givenQty_str=""+givenQty;
								String shortageQty_str=(String)v.get(4);
								System.out.println("givenQty_str:"+givenQty_str+" ====shortageQty_str:::"+shortageQty_str+"givenQty.compareTo(Env.ZERO)::"+givenQty.compareTo(Env.ZERO));
								//if(shortageQty_str.equals("0"))
								// 09 Sep 09
								if(givenQty.compareTo(Env.ZERO)==0 || shortageQty_str.equals("0"))
								{
									continue;
								}
								sub_msg=sub_msg+"<tr><td><font size=-2>"+prodValue+"["+prodName+"]</font></td><td><font size=-2>"+shortageQty_str+"</font></td></tr>";
							}
						}//while( iterator1. hasNext() )
						
						//System.out.println("\n\nsub_msg::"+sub_msg);
						if(sub_msg.equals("<tr BGCOLOR='#87AFC7'><td><font size=1>Product<font></td><td><font size=1>ShortageQtyFor Line:<br>"+prodName1+"</font></td></tr>"))
						{
							sub_msg="";
						}
						shortage_msg=shortage_msg+sub_msg;
						//System.out.println("\n\nshortage_msg::"+shortage_msg);
					}//while( iterator. hasNext() )
					shortage_msg=shortage_msg+"</table>";
				}//if(givenProductList_hm !=null && givenProductList_hm.size()>0)
			
				
			//System.out.println("shortage_msg::"+shortage_msg);
			if(shortage_msg.equals("<table border='1'></table>"))
			{
				shortage_msg="";
			}
			
			//System.out.println("shortage_msg::"+shortage_msg);
			//System.out.println("totalQtyMap::"+totalQtyMap);
			//System.out.println("shortage_msg.equals::"+shortage_msg.equals(""));			
			if(shortage_msg.equals(""))
			{
				//System.out.println("IF shortage_msg.equals::"+shortage_msg.equals(""));
				shortage_msg=checkTotalQty(totalQtyMap);	
			}
			else
			{
				//System.out.println("ELSE shortage_msg.equals::"+shortage_msg.equals(""));
			}
			return shortage_msg;
		}	//
		
		private String isPeriodOpen(Timestamp nextMoveDate) throws Exception
		{
			System.out.println("nextMoveDate::"+nextMoveDate);
			String isPeriodOpen="";
			if (!MPeriod.isOpen(Env.getCtx(), nextMoveDate, MDocType.DOCBASETYPE_MaterialProduction))
			{
				isPeriodOpen = "Error : PeriodClosed ";
			}
			return isPeriodOpen;
		}
		
		/*
		 *  08 June 09
		 *  check if the product is posted of not
		 * 
		 */
		private String isPosted() throws Exception
		{
			String isPostedMsg="";
			String productIdStr="";
			
			String shortage_msg="";
			String productValue="";

			for (int line = 0;line < m_selectionList.size(); line++)
			{
				if (isSelectionSelected(m_selectionList.get(line)))
				{
					int M_Product_ID1 = ((Integer)m_productList.get(line)).intValue();
					MProduct selected_product=new MProduct(Env.getCtx(),M_Product_ID1,null);
					productValue=selected_product.getValue();
					//System.out.println("M_Product_ID1"+M_Product_ID1+"productIdStr::"+productIdStr);
					productIdStr=productIdStr+M_Product_ID1+",";
				}
			}
			
			if(!productIdStr.equals("") && productIdStr.endsWith(","))
			{
				productIdStr=productIdStr.substring(0, productIdStr.length()-1);
			}
			
			int count=0;
			
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(
					"SELECT"+ 
					//-- Product
					" a.description,posted,(select value from m_product where m_product_id=b.m_product_id) as prodVal"+  //1
					" FROM " +
					" m_production a, m_productionplan b"+
					" WHERE " +
					//Start Ayesha 10/06/2020 ambiguous problem
				/*	" M_Product_ID in ("+productIdStr+")" +
					" AND m_locator_id in " +*/
					" b.M_Product_ID in ("+productIdStr+")" +
					" AND b.m_locator_id in " +
					//End Ayesha 10/06/2020
									"(select m_locator_id from m_locator where m_warehouse_id =	" +
									"(select m_warehouse_id from m_locator where m_locator_id="+M_Locator_ID+"))" +
					" AND a.m_production_id=b.m_production_id " +
					" AND posted !='Y'" 
					);
			//System.out.println("isPosted sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("InvSQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					BigDecimal shortageQty=Env.ZERO;
					while (rs.next())
					{
						String desc=rs.getString(1);
						String posted=rs.getString(2);
						String prodVal=rs.getString(3);
						isPostedMsg=isPostedMsg+"<tr><td>"+desc+"</td><td>"+posted+"</td><td>"+prodVal+"</td></tr>";
						count++;
					}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
				System.out.println("exp"+e.getMessage());
			}
			
			if(count>0)
			{
				isPostedMsg="<br>Following ProductionOrder.ProductionOrders has not been posted yet.<br>Try later<br>" +
						"<table border='1'>" +
						"	<tr><td>Prodctn  Order</td><td>Posted</td><td>ProductCode</td></tr>"
					    		+isPostedMsg+
					    "</table><br>"
					;
			}
			return isPostedMsg;
		}

		
		public int getStatusID()
		{
			return statusID;
		}
		
		public void setStatusID(int status_id)
		{
			statusID=status_id;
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
			" pl.m_product_id in ("+product_id_str+") AND  " +
			" pp.m_product_id in ("+product_id_str+") AND  " + //21 July 10
			" pl.movementqty >0 and "+ // 19 july 10
			" pl.m_attributesetinstance_id in ("+attibuteSetInstance_id_str+")AND   "+
			" pl.AD_Client_ID="+AD_Client_ID+"  "+
			" group by pl.m_product_id ,pl.m_attributesetinstance_id "
			;
			System.out.println("getProductionInfoForGrowing ::\n"+sql+"\n\n");
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					String m_product_id="",attibset_ins_id="",movDate="";
					Timestamp nextMovDate=null;
					m_product_id=rs.getString(1);
					attibset_ins_id=rs.getString(2);
					movDate=rs.getString(3);
					nextMovDate=rs.getTimestamp(4);

					Vector v=new Vector();
					v.add(0, movDate);
					v.add(1, nextMovDate);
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
		" AND  movementqty >0 "+ // 21 July 10
		" AND m_productionline_id is null "+ // 21 July 10
		" group by m_product_id ,m_attributesetinstance_id"
		;
		System.out.println("getTransactionInfoForGrowing sql"+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				String m_product_id="",attibset_ins_id="",movDate="";
				Timestamp nextMovDate=null;
				m_product_id=rs.getString(1);
				attibset_ins_id=rs.getString(2);
				movDate=rs.getString(3);
				nextMovDate=rs.getTimestamp(4);

				Vector v=new Vector();
				v.add(0, movDate);
				v.add(1, nextMovDate);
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
	
	
	/**
	 * 	getProductionInfoForGrowing
	 *	@return Get date & next date of production
	 */
	private HashMap getProductionInfoForProduction()
	{
		HashMap dateMap=new HashMap();
		int productId=0;
		String attributesetInstanceFromId="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String egg_product_id_str="";
		String prodId="0",attribsetInsId="",flockId="";
		Iterator itr = eggProductIDList.iterator();
		while(itr.hasNext())
		{
			String eggProductKey=(String)itr.next();
			StringTokenizer st = new StringTokenizer(eggProductKey,"#");
			int count=0;
			while(st.hasMoreTokens()) 
			{
				if(count==0)
				{
					prodId=st.nextToken();
				}
				if(count==1)
				{
					attribsetInsId=st.nextToken();
				}
				if(count==2)
				{
					flockId=st.nextToken();
				}
				count++;
			}
			int egg_M_Product_ID=0;
			int x=Integer.parseInt(prodId);
			MProduct mProduct= new MProduct(Env.getCtx(),x,null);
			///MProductBOM[] bomLines = MProductBOM.getBOMLines(mProduct);
		////////////////////shyamal
			int bomID=MPPProductBOM.getBOMSearchKey(mProduct);
			MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, get_TrxName());
			MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
		/////end////////////
			for (int j = 0; j < bomLines.length; j++)
			{
				MProduct product = bomLines[j].getProduct();
				egg_M_Product_ID=product.get_ID();
				egg_product_id_str=""+egg_M_Product_ID;
			}
			String allowed_product_id="";
			allowed_product_id=egg_product_id_str+","+prodId; //22 July 10
			String sql="";
				//get rows from m_productionline table
			    // 22 July 10 code blocked
//				sql=""+
//				" select "+ 
//				" pl.m_product_id ,to_char(max(mp.MovementDate),'YYYY-MM-DD') as movDate,"+
//				" max(mp.MovementDate)+1 as nextMovDate" +
//				//" ,split_part(attibIns.description,'_',1) as flockId   "+ //blocaked 22 July 10
//				" from  "+
//				" m_productionline pl,m_productionplan pp,m_production mp,m_attributesetinstance attibIns"+ 
//				" where  "+
//				" pl.m_productionplan_id =  pp.m_productionplan_id  and mp.m_production_id =  pp.m_production_id  AND "+ 
//				" pp.m_locator_id="+M_Locator_ID+" and "+ 
//				//" pl.m_product_id in ("+egg_product_id_str+") AND  "+
//				" pp.m_product_id in ("+allowed_product_id+") AND  "+ //22 July 10
//				" pl.movementQty>0 AND "+ //22 July 10 
//				" pl.AD_Client_ID="+AD_Client_ID+"  "+
//				" AND split_part(attibIns.description,'_',1) ='"+flockId+"'   "+
//				" AND pl.m_attributesetinstance_id=attibIns.m_attributesetinstance_id" +
//				" AND mp.processed='Y' " + //23 March 2010
//				" group by pl.m_product_id ,split_part(attibIns.description,'_',1) ";
				
			    //qry given by Shohorab
			    sql=""+
			    " select " +
			    " to_char(max(mp.MovementDate),'YYYY-MM-DD') as movDate, max(mp.MovementDate)+1 as nextMovDate " + 
			    " from " +
			    " M_StorageOnhand s " +
			    " join m_productionplan pp on(s.m_locator_id = pp.m_locator_id) " +
			    " join m_production mp on(pp.m_production_id = mp.m_production_id) " +
			    " join m_productionline pl on(pp.m_productionplan_id = pl.m_productionplan_id and pp.m_product_id = pl.m_product_id) " +
			    " join m_attributesetinstance att on(pl.m_attributesetinstance_id =  att.m_attributesetinstance_id) " +
			    " where " +
			    " s.m_locator_id= "+M_Locator_ID+ 
			    " AND s.m_product_id= "+prodId+
			    " AND s.m_attributesetinstance_id= "+attribsetInsId+
			    " AND pp.m_product_id in ("+allowed_product_id+") " + 
			    " AND split_part(att.description,'_',1) = '"+flockId+"' " + 
			    " AND mp.processed = 'Y' "
			    	;
			    
			    System.out.println("getProductionInfoForProduction for "+prodId+"::\n"+sql+"\n\n");
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next())
					{
						String m_product_id="",movDate="";
						Timestamp nextMovDate=null;
						//m_product_id=rs.getString(1);
						//movDate=rs.getString(2);
						//nextMovDate=rs.getTimestamp(3);

						movDate=rs.getString(1);
						nextMovDate=rs.getTimestamp(2);

						Vector v=new Vector();
						v.add(0, movDate);
						v.add(1, nextMovDate);
						String key=prodId+"-"+attribsetInsId;
						dateMap.put(key, v);
					}
				rs.close();
				pstmt.close();
				}
				catch (Exception e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
					System.out.println("-------getProductionInfoForProduction------ex---------------"+e.getStackTrace());
				}
			}
		return dateMap;
	}	//	getProductionInfo
	
	
	/*
	 *  @author Muntasim 
	 *  @date: 01 July 09
	 */
	private String checkTotalQty(HashMap hm) throws Exception
	{
		//System.out.println("hm::"+hm);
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
					" sum (s.QtyOnHand) AS QtyAvailable" + //2
					" FROM M_StorageOnhand s"+
					//" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
					//" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
					" WHERE " +
					"s.AD_Org_ID="+AD_Org_ID+" AND s.AD_Client_ID="+AD_Client_ID+" AND s.M_Locator_ID="+M_Locator_ID+" " +
					" AND s.M_Product_ID in ("+productIdStr+")" +
					" group by s.M_Product_ID" 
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
						else
						{
							System.out.println("hm not contains product");
						}
						
					    shortageQty=avlQty.subtract(reqQty);
						if(shortageQty.compareTo(Env.ZERO)==-1)
						{
							MProduct product=new MProduct(Env.getCtx(),product_id,null);
							String productValue=product.getValue();
							String prodName=product.getName();
							shortage_msg=shortage_msg+"<tr><td><font size=-2>"+productValue+"["+prodName+"]</font></td><td><font size=-2>"+reqQty+"</font></td><td><font size=-2>"+shortageQty+"</font></td></tr>";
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
		
		System.out.println("total ::-->shortage_msg::"+shortage_msg);
		if(shortage_msg.equals("<table border='1'><tr BGCOLOR='#87AFC7'><td><font size=1>Product<font></td><td><font size=1>TotalRequiredQty</font></td><td><font size=1>ShortageQty</font></td></tr></table>"))
		{
			shortage_msg="";
		}
		return shortage_msg;
	}	//
	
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
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				" s.M_Locator_ID, "+// 4
				" s.QtyOnHand AS QtyAvailable,"+ //5 
				" s.M_AttributeSetInstance_ID, p.M_AttributeSet_ID, (select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id) as description" +//6,7,8
				" ,split_part((select description from M_AttributeSetInstance where M_AttributeSetInstance_id = s.M_AttributeSetInstance_id),'_',1)"+ //9
				" FROM M_StorageOnhand s"+
				//" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				//" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.AD_Client_ID="+AD_Client_ID+" AND s.M_Locator_ID="+M_Locator_ID+" " +

				" AND s.M_Product_ID=ANY(array(select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( " +
				"			SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Bird' and ad_client_id = "+AD_Client_ID+
				"			  UNION " +
				"			SELECT pc.m_product_category_id, pc.m_product_category_parent_id " +
				"			FROM included_m_product_category pcr, m_product_category pc " +
				"			WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) " +
				"		SELECT m_product_category_id " +
				"		FROM included_m_product_category))::numeric[]) " +

				" AND  s.QtyOnHand!=0 " +//19 Aug 09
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
				BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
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
		ArrayList productList=getProductList1(AD_Org_ID,M_Locator_ID);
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
		
		System.out.println("productIdStr::"+productIdStr);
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
			unitprice=totalprice.divide(m_qty, getPrecision(), BigDecimal.ROUND_HALF_UP);
		}
		System.out.println("totalprice::"+totalprice+"m_qty::"+m_qty+"unitprice"+unitprice);
		BigDecimal costTolerance=Env.ZERO;
		//26 Oct 10
		//Getting the tolerance list price for the produced product 
		BigDecimal list_price=Env.ZERO;
		BigDecimal limit_price=Env.ZERO;
		int m_pricelist_version_id=1004244 ; // Tolerance Pricelist Version
		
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
		
		System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
		return retMsg;
	}
	
	/** Added by Shusmita
	 * 	Get Total cost of the product
	 *	
	 */
	public ArrayList getTotalCost( int attributeInstanceID){

		ArrayList data=new ArrayList();
		BigDecimal totalAmt=Env.ZERO;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"Select main.m_production_Id,amt,main.Description from "+
				"( "+
				 "select m_production.m_production_Id,m_production.Description "+
				 "from  m_production "+
				     "join m_productionplan on m_productionplan.m_production_id=m_production.m_production_id "+
				     "join m_productionline on m_productionline.m_productionplan_id=m_productionplan.m_productionplan_id "+
				     "join m_product on m_productionline.m_product_id=m_product.m_product_id "+
				     "join m_attributesetinstance on m_productionline.m_attributesetinstance_id=m_attributesetinstance.m_attributesetinstance_id "+
				" where m_attributesetinstance.m_attributesetinstance_id="+attributeInstanceID+
				" and  m_product.value  like '%999%' and m_production.ad_client_id = "+AD_Client_ID+" and m_production.ad_org_id="+AD_Org_ID+
				")main join "+
				"( "+
				"select m_production.m_production_Id ,sum(m_costdetail.amt) as amt "+
				     "from  m_production "+
				     "join m_productionplan on m_productionplan.m_production_id=m_production.m_production_id "+
				     "join m_productionline on m_productionline.m_productionplan_id=m_productionplan.m_productionplan_id "+
				     "join m_attributesetinstance on m_productionline.m_attributesetinstance_id=m_attributesetinstance.m_attributesetinstance_id "+
				     "join m_product on m_productionline.m_product_id=m_product.m_product_id "+
				     "join m_locator on m_productionline.m_locator_id=m_locator.m_locator_id "+
				     "join m_costdetail on m_costdetail.m_productionline_id=m_productionline.m_productionline_id "+
				"where m_production.ad_client_id = "+AD_Client_ID+" and m_productionline.movementqty > 0 and m_production.ad_org_id="+AD_Org_ID+
				" and  m_product.value  like '%999%' "+
				" group by m_production.m_production_Id "+
				" having sum(m_productionline.movementqty) <> 0)sum on (main.m_production_Id=sum.m_production_Id)"
				);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
					line.add(rs.getString(3));
					data.add(line);
					System.out.println("Data----------------------"+data);						
				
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
	//Added by Shusmita
	private int getPeriodID(Timestamp date11){
		
		int C_Period_ID=0;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"Select C_Period_ID,name from C_Period where '"+date11+"'  between startdate and enddate"
				);
		System.out.println("C_Period sql::"+sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					C_Period_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return C_Period_ID;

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

	public int getPrecision()
	{
		return MCurrency.getStdPrecision(Env.getCtx(), 322);//BDT
	}
	
	/*
	 *  20 July 11
	 */
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
}
