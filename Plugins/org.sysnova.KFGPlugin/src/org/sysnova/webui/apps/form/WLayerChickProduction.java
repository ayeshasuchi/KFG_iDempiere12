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

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.TreeMap;
import java.util.Vector;
import java.util.Map.Entry;
import java.util.logging.Level;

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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.LayerChickProduction;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.process.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.sysnova.model.X_M_ChickProd_Unhatched;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
unused packages

import org.compiere.apps.ProcessCtl;
import org.compiere.grid.ed.VPAttribute1; 
 * */

/**
 * 
 * This WChickProduction1 is for chick production
 * DEc 21 ,2008
 * @version v 1.0   2009/08/20 03:52 AM  Muntasim
 * @version v 2     2010/12/08 05:07 PM Masud
 * Transaction Updated by shyamal on 06-04-15: setter() and getter() from transaction added. transaction is by calling this method
 * @version v 3     07 july 2019 Rifat change 3-4 transaction into one
 * internal use locator movement
 */
public class WLayerChickProduction extends LayerChickProduction implements IFormController,EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	MMovement m_internalusemovement = null;

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Line Counter				*/
	private int m_bomLine = 0;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WLayerChickProduction.class);
	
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
	String trxName="LCP"; // 18 Nov 09
	Trx trx = null;
	
	Trx reverseMove = null;
	
	Boolean InternaluseMoveError = false;
	Boolean ProdError = false;
	Boolean InternalUseError = false;
	Boolean MovementError = false;
	int  unhatchid = 0;
	int burstid =0 ;
	private ArrayList<Integer> m_productionidList = new ArrayList<Integer>(); 
	private ArrayList<KeyNamePair> mAttributeInstanceidList = new ArrayList<KeyNamePair>();

	//String trxName1="Unhatched",trxName2="Burst";
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	WPAttributeEditor1 productAttribute=null;
	
	GridField m_gridField=null;
    //////////////////////////////////////////////
	
	private int AD_Client_ID=0; //added by shyamal
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/**	List of chick_A_Qty quantities		*/
	private ArrayList<Textbox>		m_chick_A_Qty_M_List = new ArrayList<Textbox>();
	/**	List of chick_A_Qty quantities		*/
	private ArrayList<Textbox>		m_chick_A_Qty_F_List = new ArrayList<Textbox>();
	/**	List of chick_A_Qty quantities		*/
	//private ArrayList<Textbox>		m_chick_BP_QtyList = new ArrayList<Textbox>();
	/**	List of chick_A_Qty quantities		*/
	private ArrayList<Textbox>		m_chick_C_QtyList = new ArrayList<Textbox>();
	/**	List of chick_A_Qty quantities		*/
	private ArrayList<Textbox>		m_egg_Unhatched_QtyList = new ArrayList<Textbox>();
	/**	List of chick_A_Qty quantities		*/
	private ArrayList<Textbox>		m_egg_Burst_QtyList = new ArrayList<Textbox>();
	
	private ArrayList<String> eggGradeList = new ArrayList<String>();
	
	private String info="";
	
	
	String productinPlanId_str="";
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Row summaryRow=null; //14 Oct 09
	
	Panel parameterPanel = new Panel();
	
	
	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	Panel productListPanel = new Panel();
	Panel productListPanel1 = new Panel();
	int ad_warehouse_id=0;
	ArrayList productList =new ArrayList();
	ArrayList productionOrderIDList =new ArrayList();
	ArrayList movementIDList =new ArrayList();
	
	int mInventoryForUnhatchedIntrnlUseId=0;
	int mInventoryForBurstIntrnlUseId=0;
	
	int mInventoryForIntrnlUseId=0;
	
	private Label dateLabel = new Label("Hatching Date");
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; //17 june 09
	HashSet productIDList =new HashSet(); //18 June 09
	HashSet attibuteSetInstanceIDList =new HashSet();//18 June 09
	boolean hasDateMap1=false;
	HashMap dateMap1=new HashMap();
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v-3 07 July 2019 Rifat@sysnova";
	private HashMap summaryMap=new HashMap(); //14 Oct 09
	Grid summaryLayout = new Grid(); //09 Nov 09
	Rows summaryRows = summaryLayout.newRows();//09 Nov 09
	
	private HashMap totalinternalcounter = new HashMap(); //04 Jan 11
	
	int m_internalUse_locator_id=0;
	String m_internalUse_locator_name="";
	
	
	ArrayList m_chickprod_unhatchedIDList =new ArrayList();
	/////////////////////////////////////////////////////////////
	
	public WLayerChickProduction()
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
		//  Organization
		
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
			 AD_Client_ID=getClientId(AD_Org_ID);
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
	
	/**Method added by shyamal on 12-10-15: 
	*It will return client_Id according to the selected Organization
	*/
	
	int getClientId(int orgID){
		String sql="Select AD_Client_ID from AD_Org where ad_org_id="+orgID+"";
		return DB.getSQLValue(get_TrxName(), sql);
	}


	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization"); //17 June 09
		dateLabel.setTooltiptext(versionNo);
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		//dateLabel.setText("Hatch Date");
		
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
		wareHouseField.setStyle("width:200px ");
		
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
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
		locatorField.setStyle("width:200px ");
		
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
		orgLabel.setValue("Organization"); //17 June 09
		dateLabel.setTooltiptext(versionNo);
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
		wareHouseField.setStyle("width:200px ");
		
		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);
		locatorField.setStyle("width:200px ");
		
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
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
		orgLabel.setValue("Organization"); //17 June 09
		dateLabel.setTooltiptext(versionNo);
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
		wareHouseField.setStyle("width:200px ");
		
		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);
		locatorField.setStyle("width:200px ");
		
		
		//KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		KeyNamePair[] locatorKeyNamePair = getLocators(""+ad_warehouse_id);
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
					+" AND value like '%-Hatcher%'"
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
		m_chick_A_Qty_M_List.clear();
		m_chick_A_Qty_F_List.clear();
		m_chick_C_QtyList.clear();
		m_egg_Unhatched_QtyList.clear();
		m_egg_Burst_QtyList.clear();
		m_attributesetInsFromList.clear();
		attibuteSetInstanceIDList.clear();// 21 June 09
		productIDList.clear();// 21 June 09
		eggGradeList.clear();
		summaryMap.clear();
		m_chickprod_unhatchedIDList.clear();//01 Jan 11
		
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
				hasDateMap1=false;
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
		//09 Nov 09
		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
		if(productListPanel1 !=null)
		{
			productListPanel1.getChildren().clear();
		}
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}

		
		productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			Label t=new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Setter Date");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("Product Code");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("Existing Attribute");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,4);
			t=new Label("Total Egg Qty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			/*
			t=new Label("Chick:A");
			productColRow.appendChild(t);
			t=new Label("Chick:B");
			productColRow.appendChild(t);
			t=new Label("Chick:BPlus");
			productColRow.appendChild(t);
			t=new Label("Chick:C");
			productColRow.appendChild(t);
			*/
			t=new Label("Chick:A(M)");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("Chick:A(F)");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("Chick:C");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Unhatched Egg");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("Burst Egg");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);

			grpSelectProd.appendChild(productListPanel);
			//productListPanel.setStyle("height:180px; weight:400px; overflow:auto");
			productListPanel.setStyle("width:100%; height:290px;overflow:auto");
			productListPanel.appendChild(productLayout);
			
			grpSelectProd.appendChild(productListPanel1);
			summaryLayout.setStyle(" width:30%; overflow:auto");
			productListPanel.appendChild(summaryLayout);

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
			t=new Label("Product Code");
			t.setStyle("font-weight:bold");
			summaryRow.appendChild(t);
			t=new Label("Egg Qty");
			t.setStyle("font-weight:bold");
			summaryRow.appendChild(t);
			
			if(summaryMap !=null && summaryMap.size()>0)
			{	
				summaryRow=summaryRows.newRow();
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
			      t=new Label(prodVal);
			      t.setStyle("color:blue;font-size:10pt;font-weight:bold");
			      summaryRow.appendChild(t);
			      t=new Label(""+qty1);
			      t.setStyle("color:blue;font-size:10pt;font-weight:bold");
			      summaryRow.appendChild(t);
			    }
			}
			summaryRow=summaryRows.newRow();
			Label a=new Label("GrandTotal");
			a.setStyle("color:green;font-size:11pt");
			summaryRow.appendChild(a);
			a=new Label(""+total_AvlQty);
			a.setStyle("color:green;font-size:11pt");
			summaryRow.appendChild(a);
			//productListPanel.appendChild(summaryLayout);

			log.fine("#" + productList.size());
		}
	}	//	addBOMLines

	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
	///	int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				" s.M_Locator_ID, "+// 4
				" round(sum(coalesce(s.qtyonhand ,0)),2) AS QtyAvailable," + //2  19 Nov 09
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" +//6,7,8
				" ,split_part(asi.description,'_',3)"+ //9
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+"" +
				" AND s.M_Locator_ID="+M_Locator_ID+""+
				//get filter by product category Bird
				" and s.M_Product_ID=ANY(array("+
				" select m_product_id from m_product p"+ 
				" where "+
				" p.m_product_category_id in (WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ("+
				" SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Egg' and ad_client_id="+AD_Client_ID+""+
				" UNION"+
				" SELECT pc.m_product_category_id, pc.m_product_category_parent_id"+
				" FROM included_m_product_category pcr, m_product_category pc"+
				" WHERE pc.m_product_category_parent_id = pcr.m_product_category_id)"+
				" SELECT m_product_category_id"+
				" FROM included_m_product_category))::numeric[])"+
				
				" AND s.AD_Client_ID="+AD_Client_ID+" " +
				" AND  (s.QtyOnHand) > 0 " +	
				" group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID,s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" +/////////////my adddd
				"");

				
		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
					line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					line.add(rs.getString(9));      //=================line5[Egg Grade]
					data.add(line);

					//18 June 09
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(6);
					productIDList.add(""+productId);
					attibuteSetInstanceIDList.add(""+attributesetInstanceFromId);
					String eggGrade=rs.getString(9);
					eggGradeList.add(eggGrade);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("data::"+data);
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
		String eggGrade="";
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		attributesetInstanceFrom=(String)productLine.get(2);
		availableQty=(String)productLine.get(3);
		
		 attributesetInstanceFromId=(String)productLine.get(4);
		 eggGrade=(String)productLine.get(5);
		 MProduct product = new MProduct(Env.getCtx(),productId,get_TrxName());

		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 //VPAttribute1 productAttribute=null;
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,get_TrxName());
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		 }

		 if (product == null)
			return;
		
		addDisplay (product,attributesetInstanceFrom,attributesetInstanceFromId,availableQty,mAttributeInstance,eggGrade);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay (MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty,MAttributeInstance mAttributeInstance,String eggGrade)
	{
		productRow =productRows.newRow();
		
		m_productLine++;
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
		String productName=product.getValue();
		m_productList.add (new Integer(M_Product_ID));
		
		String movDate="";
		Timestamp nextMovDate=null;
		
		if(!hasDateMap1)
		{	
			dateMap1=new HashMap();
			dateMap1=getmovementInfoForSowingSetterDate();
			hasDateMap1=true;
		}
		else
		{
			//System.out.println("addDisplay-------ELSE-------hasDateMap1:"+hasDateMap1);
		}
		
		String key=M_Product_ID+"-"+attributesetInstanceFromId;
		if(dateMap1.containsKey(key))
		{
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
			//System.out.println("not contains----------------");
		}
		String tooltiptext="";
		if(movDate==null || movDate.equals(""))
		{
			Timestamp now = new Timestamp(System.currentTimeMillis());
			movDate="----";
			tooltiptext="";
		}
		else
		{
			tooltiptext="this product was moved from setter to hatcher on this date.";
		}
		Label datelabel = new Label(movDate);
		datelabel.setTooltiptext(tooltiptext);
		productRow.appendCellChild(datelabel,2);

		//add product Name
		Label label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,2);
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setTooltiptext(""+attributesetInstanceFromId);
		productRow.appendCellChild(labelAttributesetInstanceFrom,4);
		m_attributesetInsFromList.add(attributesetInstanceFromId);
		
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);
		
		//add chick_A_Qty_NMale
		Textbox chick_A_Qty = new Textbox();
		chick_A_Qty.setValue("0");
		chick_A_Qty.setWidth("50px");
		productRow.appendCellChild(chick_A_Qty,2);
		m_chick_A_Qty_M_List.add(chick_A_Qty);
		if(eggGrade.equals("B"))
		{
			chick_A_Qty.setDisabled(true);
		}
		chick_A_Qty.setReadonly(true);

		//add chick_A_Qty_Female
		Textbox chick_A_Qty_F = new Textbox();
		chick_A_Qty_F.setValue("0");
		chick_A_Qty_F.setWidth("50px");
		productRow.appendCellChild(chick_A_Qty_F,2);
		m_chick_A_Qty_F_List.add(chick_A_Qty_F);
		chick_A_Qty_F.setReadonly(true);
		/*
		//add chick_BP_Qty
		Textbox chick_BP_Qty = new Textbox();
		chick_BP_Qty.setValue("0");
		chick_BP_Qty.setWidth("50px");
		productRow.appendChild(chick_BP_Qty);
		m_chick_BP_QtyList.add(chick_BP_Qty);
		if(eggGrade.equals("A") && !(product.getName().contains("GP")))
		{
			chick_BP_Qty.setDisabled(true);
		}
		else chick_BP_Qty.setEnabled(true);
		*/
		//add chick_C_Qty
		Textbox chick_C_Qty = new Textbox();
		chick_C_Qty.setValue("0");
		chick_C_Qty.setWidth("50px");
		productRow.appendCellChild(chick_C_Qty,2);
		m_chick_C_QtyList.add(chick_C_Qty);
		chick_C_Qty.setReadonly(true);
		//add egg_unhatched_Qty
		Textbox egg_Unhatched_Qty = new Textbox();
		egg_Unhatched_Qty.setValue("0");
		egg_Unhatched_Qty.setWidth("50px");
		productRow.appendCellChild(egg_Unhatched_Qty,2);
		m_egg_Unhatched_QtyList.add(egg_Unhatched_Qty);
		egg_Unhatched_Qty.setReadonly(true);
		//add egg_Brust_Qty
		Textbox egg_Brust_Qty = new Textbox();
		egg_Brust_Qty.setValue("0");
		egg_Brust_Qty.setWidth("50px");
		productRow.appendCellChild(egg_Brust_Qty,2);
		m_egg_Burst_QtyList.add(egg_Brust_Qty);
		egg_Brust_Qty.setReadonly(true);
		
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
		//System.out.println("add display end");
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
		//	OK
		else if (source instanceof Button)
		{
			String btnName="";
			Button btn=(Button)source;
			btnName=btn.getName();
			String errMsg="";
			String exceptionMsg="";
			if(btnName !=null && btnName.equals("btnOk"))
			{
				cmd_check();
			}
			else if(btnName !=null && btnName.equals("btnCancel"))
			{
								
				try {
					FDialog.ask(m_WindowNo, form,"Confirm Cancel!!", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										SessionManager.getAppDesktop().closeActiveWindow();
									} 
									catch (Exception e) {
									// TODO: handle exception
									}
								}
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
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

	private void cmd_check(){

		try 
		{
			if(isEntered)
			{
			  return;	
			}
			else
			{
				isEntered=true;	
			}
			//Muntasim 20 May 09
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				isEntered=false;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				return ;
			}
			//04 June 09
			String givenProductionList_msg="<br><b><font size=1>Confirm Production Qty.</font></b>";
			 givenProductionList_msg=givenProductionList_msg+"<br>";
		 		
			String productName="";
			MProduct product1=null;
			
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalProductionQty=Env.ZERO;
			BigDecimal TotalUnhatchedQty=Env.ZERO;
			BigDecimal TotalBurstQty=Env.ZERO;
			BigDecimal internalUseQty=Env.ZERO;  //27 Dec 10
			//11 Oct 09
			BigDecimal Total_chick_A_Qty_M=Env.ZERO;
			BigDecimal Total_chick_A_Qty_F=Env.ZERO;
			BigDecimal Total_chick_C_Qty=Env.ZERO;
			//28 Oct 09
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
			M_LocatorTo_ID=getChicksDeliveryAreaLocators(""+M_Warehouse_ID);
			System.out.print("M_LocatorTo_ID::"+M_LocatorTo_ID);
			if(M_LocatorTo_ID==0)
			{
				
				FDialog.error(m_WindowNo, form, "Error", "No chickDeliveryArea Locator");
				isEntered=false;// 29 July 09
				return;
			}

		//  Locator
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID =0;
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			
			if(locatorFieldvalue !=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			
			String qryExtn=""+ad_warehouse_id;
			KeyNamePair[] keyNamePair = getInternalUseLocator(""+qryExtn);
			System.out.println("keyNamePair ::"+keyNamePair +"keyNamePair.length::"+keyNamePair.length);
			if(keyNamePair !=null && keyNamePair.length==2)
			{	
				String m_internalUse_locator_id_str=keyNamePair[1].getID();
				System.out.println("keyNamePair[i].getID() ::"+keyNamePair[1].getID() );
				m_internalUse_locator_id=Integer.parseInt(m_internalUse_locator_id_str);
				m_internalUse_locator_name=keyNamePair[1].getName();
			}
			else
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "No Internal Use locator");
				isEntered=false;// 29 July 09
				return;
			}

			
			//validations
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//03 Jan 10
					BigDecimal LineChickQty=Env.ZERO;
					BigDecimal LineinternalUseQty=Env.ZERO;

					//28 Oct 09
					 TotalQty=Env.ZERO;
					 isAtLeastOneSelected=true;
					 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					 product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
					 productName=product1.getValue();

	 				 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					 
					String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
					int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

					MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,get_TrxName());
					String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();
					

					 givenProductionList_msg=givenProductionList_msg+"" +
					 		"<tr>" +
					 			"<td colspan=2 BGCOLOR='#87AFC7'><font size=1>Product:"+productName+"</font></td>" +
					 			"<td colspan=2 BGCOLOR='#FFFF00'><font size=1>Attrib:"+mAttributeSetInstanceFromDesc+"</font></td>" +
					 			"<td colspan=2 BGCOLOR='#4E9258'><font size=1>EggQty:"+m_AvlQty+"</font></td>" +
					 		"</tr>";
					 BigDecimal chick_A_Qty_M=Env.ZERO;
					 try
					 {
						 chick_A_Qty_M = new BigDecimal(((Textbox)m_chick_A_Qty_M_List.get(i)).getValue());
						 if(!isIntegerValue(chick_A_Qty_M))
						 {
							FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Chick:A(M) Qty.");
							isEntered=false;
							return;
						 }
						if(chick_A_Qty_M.compareTo(Env.ZERO)<0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Chick:A(M) Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
					}
					catch(Exception e2)
					{
						//NumberFormatException
						System.out.println("Exception:"+e2.getMessage());
						FDialog.error(m_WindowNo, form, "Error", "Give correct Chick:A(M) Entry for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					 Total_chick_A_Qty_M=Total_chick_A_Qty_M.add(chick_A_Qty_M);
					 BigDecimal chick_A_Qty_F=Env.ZERO;
					 try
					 {
						 chick_A_Qty_F = new BigDecimal(((Textbox)m_chick_A_Qty_F_List.get(i)).getValue());
						 if(!isIntegerValue(chick_A_Qty_F))
						 {
							FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Chick:A(F) Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;
							return;
						 }
						if(chick_A_Qty_F.compareTo(Env.ZERO)<0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Chick:A(F) Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
					}
					catch(Exception e2)
					{
						//NumberFormatException
						System.out.println("Exception:"+e2.getMessage());
						FDialog.error(m_WindowNo, form, "Error", "Give correct Chick:A(F) Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					 Total_chick_A_Qty_F=Total_chick_A_Qty_F.add(chick_A_Qty_F);
					 
					 /*BigDecimal chick_BP_Qty=Env.ZERO;
					 try
					 {
						 chick_BP_Qty = new BigDecimal(((Textbox)m_chick_BP_QtyList.get(i)).getValue());
						 if(!isIntegerValue(chick_BP_Qty))
						 {
							FDialog.error(m_WindowNo, this, "Error", "Please enter Correct BP Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;
							return;
						 }
						if(chick_BP_Qty.compareTo(Env.ZERO)<0)
						{
							FDialog.error(m_WindowNo, this, "Error", "BP Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
					 }
					catch(Exception e2)
					{
						//NumberFormatException
						System.out.println("Exception:"+e2.getMessage());
						FDialog.error(m_WindowNo, this, "Error", "Give correct BP Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					 Total_chick_BP_Qty=Total_chick_BP_Qty.add(chick_BP_Qty);
					*/
					 BigDecimal chick_C_Qty=Env.ZERO;
					 try
					 {
						 chick_C_Qty = new BigDecimal(((Textbox)m_chick_C_QtyList.get(i)).getValue());
						 if(!isIntegerValue(chick_C_Qty))
						 {
							FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;
							return;
						 }
						if(chick_C_Qty.compareTo(Env.ZERO)<0)
						{
							FDialog.error(m_WindowNo, form, "Error", "C Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
					 }
					catch(Exception e2)
					{
						//NumberFormatException
						System.out.println("Exception:"+e2.getMessage());
						FDialog.error(m_WindowNo, form, "Error", "Give correct C Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					 Total_chick_C_Qty=Total_chick_C_Qty.add(chick_C_Qty);

					 BigDecimal egg_Unhatched_Qty=Env.ZERO;
					 try
					 {
						 egg_Unhatched_Qty = new BigDecimal(((Textbox)m_egg_Unhatched_QtyList.get(i)).getValue());
						 if(!isIntegerValue(egg_Unhatched_Qty))
						 {
							FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Unhatched Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;
							return;
						 }
						if(egg_Unhatched_Qty.compareTo(Env.ZERO)<0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Egg Unhatched  Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
					 }
					catch(Exception e2)
					{
						//NumberFormatException
						System.out.println("Exception:"+e2.getMessage());
						FDialog.error(m_WindowNo, form, "Error", "Give correct Unhatched Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					 
					BigDecimal egg_Burst_Qty=Env.ZERO;
					 try
					 {
						 egg_Burst_Qty = new BigDecimal(((Textbox)m_egg_Burst_QtyList.get(i)).getValue());
						 if(!isIntegerValue(egg_Burst_Qty))
						 {
							FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Burst Qty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;
							return;
						 }
						if(egg_Burst_Qty.compareTo(Env.ZERO)<0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Egg Burst  Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
					 }
					catch(Exception e2)
					{
						//NumberFormatException
						System.out.println("Exception:"+e2.getMessage());
						FDialog.error(m_WindowNo, form, "Error", "Give correct Burst Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					 
					 givenProductionList_msg=givenProductionList_msg+"" +
					 		"<tr tBGCOLOR='#C0C0C0'>" +
					 		"<td><font size=-2>Chick:A(M)</font></td>" +
				 			"<td><font size=-2>Chick:A(F)</font></td>" +
				 			"<td><font size=-2>Chick:C  </font></td>" +
				 			"<td><font size=-2>Unhatched</font></td>" +
				 			"<td><font size=-2>Burst</font></td>" +
					 		"</tr>";
					 givenProductionList_msg=givenProductionList_msg+"" +
					 		"<tr>" +
					 		"<td><font size=-2>"+chick_A_Qty_M+"</font></td>" +
				 			"<td><font size=-2>"+chick_A_Qty_F+"</font></td>" +							 			
				 			"<td><font size=-2>"+chick_C_Qty+"</font></td>" +
				 			"<td><font size=-2>"+egg_Unhatched_Qty+"</font></td>" +
				 			"<td><font size=-2>"+egg_Burst_Qty+"</font></td>" +
					 		"</tr>" +
					 		"";
					 
					 TotalUnhatchedQty=TotalUnhatchedQty.add(egg_Unhatched_Qty);
					 TotalBurstQty=TotalBurstQty.add(egg_Burst_Qty);

					 TotalQty=TotalQty.add(chick_A_Qty_M);
					 TotalQty=TotalQty.add(chick_A_Qty_F);
					 //TotalQty=TotalQty.add(chick_BP_Qty);
					 TotalQty=TotalQty.add(chick_C_Qty);
					 LineChickQty=TotalQty;// 03 Jan 11
					 TotalQty=TotalQty.add(egg_Unhatched_Qty);
					 TotalQty=TotalQty.add(egg_Burst_Qty);
					 //03 Jan 11
					  LineinternalUseQty=egg_Unhatched_Qty.add(egg_Burst_Qty);
					  if(LineChickQty.compareTo(Env.ZERO)<=0)
					  {
						  FDialog.error(m_WindowNo, form, "Error", "Total LineChickQty must be greater than Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						  isEntered=false;// 29 July 09
						  return;
					  }
					 //Muntasim 31 May 09 code blocked erased.
					if(TotalQty.compareTo(m_AvlQty)!=0)
					{
						FDialog.error(m_WindowNo, form, "Error", "(Chick:A(F) qty +Chick:A(M) qty +chick C qty +Egg Unhatched qty + Egg Burst   ) must be equal to EggQty .["+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					//14 Oct 09
					//TotalQty> 0
					if(TotalQty.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Total Qty must be greater than Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
						isEntered=false;// 29 July 09
						return;
					}
					//////////////////////////////////////////////////
					//15 Dec 10
					 //HashMap productList_hm =new HashMap(); 
					 //productList_hm=getProductIDList(M_Product_ID1);

					 //27 Dec 10
					 TreeMap productList_hm =new TreeMap();
					 productList_hm=getProductIDList1(M_Product_ID1,null);

					 BigDecimal chick_X_Qty=Env.ZERO;
					 HashMap prodMap=new HashMap(); //15 Dec 10
					 boolean hasGiven=false; // 27 Dec 10
					 if(productList_hm !=null && productList_hm.size() >0) //if found products in productList_hm
					 {
						
						Set entries = productList_hm.entrySet();
					    Iterator it = entries.iterator();
					    while (it.hasNext()) 
					    {
					      Entry entry = (Entry) it.next();
					      System.out.println("while loop"+entry.getKey() + "-->" + entry.getValue());
					      String productIdStr=(String)entry.getKey();
					      String chickGrade=(String)entry.getValue();
					      if(productList_hm !=null && productList_hm.size() == 1)
					      { 	  
						      if(chickGrade !=null && chickGrade.equals("X"))
						      {
						    	  chick_X_Qty=TotalProductionQty;
						    	  m_qty=chick_X_Qty;
						    	  isEntered=false;
						    	  FDialog.error(m_WindowNo, form, "Error", "Unknown chick Grade X "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								  return;
						      }
					      }
					      else
					      {
						      if(chickGrade !=null && chickGrade.equals("MaleA"))
						      {
						    	  m_qty=chick_A_Qty_M;
						      }
						      else if(chickGrade !=null && chickGrade.equals("FemaleA"))
						      {
						    	  m_qty=chick_A_Qty_F;
						      }/*
						      else if(chickGrade !=null && chickGrade.equals("BP"))
						      {
						    	  m_qty=chick_BP_Qty;
						      }*/
						      else if(chickGrade !=null && chickGrade.equals("C"))
						      {
						    	  m_qty=chick_C_Qty;
						      }
						      else if(chickGrade !=null && chickGrade.equals("X"))
						      {
						    	  if(chickGrade !=null && chickGrade.equals("X"))
						    	  {
						    		  isEntered=false;
						    		  FDialog.error(m_WindowNo, form, "Error", "Unknown chickGrade "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
									  return;
						    	  }
						    	  chick_X_Qty=TotalProductionQty;
						    	  if(productList_hm.containsValue("MaleA"))
						    	  {
						    		  chick_X_Qty=chick_X_Qty.subtract(chick_A_Qty_M);
						    	  }
						    	  if(productList_hm.containsValue("FemaleA"))
						    	  {
						    		  chick_X_Qty=chick_X_Qty.subtract(chick_A_Qty_F);
						    	  }
						    	  /*
						    	  if(productList_hm.containsValue("BP"))
						    	  {
						    		  chick_X_Qty=chick_X_Qty.subtract(chick_BP_Qty);
						    	  }*/
						    	  if(productList_hm.containsValue("C"))
						    	  {
						    		  chick_X_Qty=chick_X_Qty.subtract(chick_C_Qty);
						    	  }
						    	  m_qty=chick_X_Qty;
						      }
					      }
					     System.out.println("chickGrade"+chickGrade+"===m_qty"+m_qty);
					     int M_Product_ID=Integer.parseInt(productIdStr);
					     if(m_qty.compareTo(Env.ZERO)==0)//06 Dec 10
					    	 continue;
					     
					        prodMap.clear();
							prodMap.put(""+M_Product_ID, m_qty); //09 Aug 10
							
							////////////////////////////////////////27 Dec 10
						     //27 Dec 10
						     if(!hasGiven)
						     { 
								internalUseQty=getInternalUseQty(""+M_Locator_ID,DateTrx,M_Product_ID1,m_attributesetInsFromId);
								if(internalUseQty.compareTo(Env.ZERO)==1)
								{	
									//chk for isAvailableInternalUseQty
									String isAvailableInternalUseQtyMsg=isAvailableInternalUseQty(m_internalUse_locator_id,M_Product_ID1,m_attributesetInsFromId,internalUseQty);
									if(isAvailableInternalUseQtyMsg!=null && !isAvailableInternalUseQtyMsg.equals(""))
									{
										FDialog.error(m_WindowNo, form, "Error", isAvailableInternalUseQtyMsg);
										isEntered=false;// 29 July 09
										return;
									}
								}
						     }
							BigDecimal lineQty = m_qty;
							if(chickGrade !=null && chickGrade.equals("FemaleA") && chick_A_Qty_F.compareTo(Env.ZERO)==1)
							{	
								lineQty=lineQty.add(internalUseQty);//20 Dec 10
								lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
								lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
								hasGiven=true;
							}
							if(chickGrade !=null && chickGrade.equals("MaleA") && chick_A_Qty_M.compareTo(Env.ZERO)==1 && !hasGiven)
							{	
								lineQty=lineQty.add(internalUseQty);//20 Dec 10
								lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
								lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
								hasGiven=true;
							}/*
							if(chickGrade !=null && chickGrade.equals("BP") && chick_BP_Qty.compareTo(Env.ZERO)==1 && !hasGiven)
							{	
								lineQty=lineQty.add(internalUseQty);//20 Dec 10
								lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
								lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
								hasGiven=true;
							}*/
							if(chickGrade !=null && chickGrade.equals("C") && chick_C_Qty.compareTo(Env.ZERO)==1 && !hasGiven)
							{	
								lineQty=lineQty.add(internalUseQty);//20 Dec 10
								lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
								lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
								hasGiven=true;
							}
							
							String  isPriceTolerenced="";
							MProduct product2 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
							
							//isPriceTolerenced=isPriceTolerenced(prodMap,product2,m_qty);
							isPriceTolerenced=isPriceTolerenced(prodMap,product2,lineQty); //27 Dec 10
							if(isPriceTolerenced!=null && !isPriceTolerenced.equals(""))
							{
								FDialog.error(m_WindowNo, form, "Error", isPriceTolerenced);
								isEntered=false;// 29 July 09
								return ;
							}
							
					    }//it.hasNext() while loop end
					 }//productList_hm !=null && productList_hm.size() >0 if loop end
				}
			}
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.");
				isEntered=false;
				return;
			}
			 givenProductionList_msg=givenProductionList_msg+"" +
			 "<tr BGCOLOR='#29d5ef'>" +
			 "<td><font size=-2>Chick:A(M)</font></td>" +
	 			"<td><font size=-2>Chick:A(F)</font></td>" +
	 			"<td><font size=-2>Chick:C  </font></td>" +
	 			"<td><font size=-2>Unhatched</font></td>" +
	 			"<td><font size=-2>Burst</font></td>" +
		 		"</tr>";
		 givenProductionList_msg=givenProductionList_msg+"" +
		 		"<tr>" +
		 		"<td><font size=-2>"+Total_chick_A_Qty_M+"</font></td>" +
	 			"<td><font size=-2>"+Total_chick_A_Qty_F+"</font></td>" +
	 			"<td><font size=-2>"+Total_chick_C_Qty+"</font></td>" +
	 			"<td><font size=-2>"+TotalUnhatchedQty+"</font></td>" +
	 			"<td><font size=-2>"+TotalBurstQty+"</font></td>" +
		 		"</tr>" +
		 		"";
		 BigDecimal Total_chick=Env.ZERO;
		 BigDecimal Total_wastage_egg=Env.ZERO;
		 BigDecimal Total_egg=Env.ZERO;
		 Total_chick=Total_chick.add(Total_chick_A_Qty_M);
		 Total_chick=Total_chick.add(Total_chick_A_Qty_F);
		 Total_chick=Total_chick.add(Total_chick_C_Qty);
		 Total_wastage_egg=Total_wastage_egg.add(TotalUnhatchedQty);
		 Total_wastage_egg=Total_wastage_egg.add(TotalBurstQty);
		 Total_egg=Total_egg.add(Total_chick);
		 Total_egg=Total_egg.add(Total_wastage_egg);
		 givenProductionList_msg=givenProductionList_msg+"" +
	 		"<tr>" +
	 			"<td colspan=2><font size=-1>Hatched:<b>"+Total_chick+"</b></font></td>" +
	 			"<td colspan=2><font size=-1>Scrap:<b>"+Total_wastage_egg+"</b></font></td>" +
	 			"<td colspan=2><font size=-1>EggUsed:<b>"+Total_egg+"</b></font></td>" +
	 		"</tr>" +
	 		"";
		    givenProductionList_msg="<table border='1'>"+givenProductionList_msg+"</table>";
		    givenProductionList_msg=givenProductionList_msg+"<table>";
			
			
			try {
				FDialog.ask(m_WindowNo, form,givenProductionList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									cmd_save();
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
							else{
								isEntered=false;
							}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
			
			
		} 
		catch (Exception e1) 
		{
			FDialog.error(m_WindowNo, form, "Error", e1.getMessage());
			isEntered=false;
		}
		catch(Error err)
		{
			FDialog.error(m_WindowNo, form, "Error", err.getMessage());
			isEntered=false;
		}				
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

				Textbox chick_A_Qty = (Textbox)m_chick_A_Qty_M_List.get(i);
				chick_A_Qty.setReadonly(!selected);
				Textbox chick_B_Qty = (Textbox)m_chick_A_Qty_F_List.get(i);
				chick_B_Qty.setReadonly(!selected);
				Textbox chick_C_Qty = (Textbox)m_chick_C_QtyList.get(i);
				chick_C_Qty.setReadonly(!selected);
				Textbox egg_Unhatched_Qty = (Textbox)m_egg_Unhatched_QtyList.get(i);
				egg_Unhatched_Qty.setReadonly(!selected);
				Textbox egg_Brust_Qty = (Textbox)m_egg_Burst_QtyList.get(i);
				egg_Brust_Qty.setReadonly(!selected);
				return;
			}
		}
		///log.log(Level.SEVERE, "not found - " + source);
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
		
		boolean iscommit=true;
		Timestamp start = new Timestamp(System.currentTimeMillis());
		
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
			try
			{
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			catch (Exception e3) 
			{
				System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
			}
			info=shortage_msg1;
			FDialog.error(m_WindowNo, form, info);
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//get dated timestamp
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			//  Organization
			int AD_Org_ID =0;
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			if(orgFieldvalue !=null)
			{	
				AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
			}
			//  Locator
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID =0;
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			
			if(locatorFieldvalue !=null)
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
			M_LocatorTo_ID=getChicksDeliveryAreaLocators(""+M_Warehouse_ID);
			if(M_LocatorTo_ID==0)
			{
				info="Error:No chickDeliveryArea Locator.\n["+info+"]";
			}
			String productName="";
			MProduct product1=null;
			
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalProductionQty=Env.ZERO;
			BigDecimal TotalUnhatchedQty=Env.ZERO;
			BigDecimal TotalBurstQty=Env.ZERO;  
			BigDecimal internalUseQty=Env.ZERO;  
			BigDecimal Total_C_Grade_Qty=Env.ZERO;  
			//validations
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					 TotalQty=Env.ZERO;
					 isAtLeastOneSelected=true;
					 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					 product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
					 productName=product1.getValue();
	
					 BigDecimal chick_A_Qty_M = new BigDecimal(((Textbox)m_chick_A_Qty_M_List.get(i)).getValue());
					 BigDecimal chick_A_Qty_F = new BigDecimal(((Textbox)m_chick_A_Qty_F_List.get(i)).getValue());
					 //BigDecimal chick_BP_Qty = new BigDecimal(((Textbox)m_chick_BP_QtyList.get(i)).getValue());
					 BigDecimal chick_C_Qty = new BigDecimal(((Textbox)m_chick_C_QtyList.get(i)).getValue());
					 
					 Total_C_Grade_Qty=Total_C_Grade_Qty.add(chick_C_Qty);
					 
					 BigDecimal egg_Unhatched_Qty = new BigDecimal(((Textbox)m_egg_Unhatched_QtyList.get(i)).getValue());
					 BigDecimal egg_Burst_Qty = new BigDecimal(((Textbox)m_egg_Burst_QtyList.get(i)).getValue());
					 
					 TotalUnhatchedQty=TotalUnhatchedQty.add(egg_Unhatched_Qty);
					 TotalBurstQty=TotalBurstQty.add(egg_Burst_Qty);
	
	 				 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					 TotalQty=TotalQty.add(chick_A_Qty_M);
					 TotalQty=TotalQty.add(chick_A_Qty_F);
					 //TotalQty=TotalQty.add(chick_BP_Qty);
					 TotalQty=TotalQty.add(chick_C_Qty);
					 TotalQty=TotalQty.add(egg_Unhatched_Qty);
					 TotalQty=TotalQty.add(egg_Burst_Qty);
					
					 //Muntasim 31 May 09 code blocked erased.
					if(TotalQty.compareTo(m_AvlQty)!=0)
					{
						FDialog.error(m_WindowNo, form, "Error", "(chick A (M) qty +chick A (F) qty +chick C qty +Egg Unhatched qty + Egg Burst   ) must be equal avlQty .["+product1.getValue()+"]");
						return;
					}
					
//					M_LocatorTo_ID=getChicksDeliveryAreaLocators(""+M_Warehouse_ID);
//					if(M_LocatorTo_ID==0)
//					{
//						info="Error:No chickDeliveryArea Locator.\n["+info+"]";
//						isEntered=false;// 29 July 09
//						isSave=false;
//						return;
//					}
				}
			}		
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			
			M_AttributeSetInstance_ID=0;
			//start saving
			//	for all product lines
			MInventory mInventoryIntrnlUse=null;
			boolean isInventoryCreatedForIntrnlUse=false;
			int productionPlanLine=0;
			Savepoint sp1=null;
			Savepoint sp2=null;
			int savepoint1_count=0;
			int savepoint2_count=0;
			String savePointName1="";
			String savePointName2="";
			boolean isProductionCreated=false; //20 Dec 10 added for single production order
			int M_Production_ID=0;//21 Dec 10 added for single production order
			
			/** InternalUse Moving Start (Transaction 9)		// 29 Dec 10 Masud@Sysnova
			*If this transaction commited , then only can production start
			* If this transaction rollbacked, then nothing happen in this form
			* 
			* updated by shyamal on 13-09-15: Now Interuse move and production are under same transaction		
			*/
						
			try
			{
				boolean isMovementCreated = false;	
				MMovementLine mMovementLine=null;
				BigDecimal internalUseQty2=Env.ZERO; 
				String description = "";
				
				trx = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);		      	
		      	trx.start();				
				
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "
							+ get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Shipment Not Save");
					return;
				}
				
				if(trx.isActive())
				{	
					for (int i = 0; i < m_selectionList.size() && iscommit; i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)) && iscommit)
						{			               		      
							now = new Timestamp(System.currentTimeMillis()); 
							int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
							product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
							productName=product1.getValue();													 
							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int M_AttributeSetInstance_ID_Old = Integer.parseInt(m_attributesetInsFromId_str);	
							Set entries2 = totalinternalcounter.entrySet();
							Iterator it2 = entries2.iterator();
							while (it2.hasNext()) 
							{
								Entry entry = (Entry) it2.next();
								int attributesetinstanceid=(Integer)entry.getKey();
								BigDecimal totalinteruse=(BigDecimal)entry.getValue();
								if(attributesetinstanceid==M_AttributeSetInstance_ID_Old)
								{
									internalUseQty2 = totalinteruse;
									break;
							    }
							}
							if(internalUseQty2.compareTo(Env.ZERO)==1 && !isMovementCreated && iscommit)
						    {								 
						    	m_internalusemovement = new MMovement (Env.getCtx(), 0, get_TrxName());// 29 Dec 10
						    	description="MovementForChcikProductionInternalUse-"+now;
						    	m_internalusemovement.setDescription(description);
								int C_DocType_ID=1000022;//Material Movement KFG 29 Dec 10
								m_internalusemovement.setC_DocType_ID(C_DocType_ID);
								m_internalusemovement.setApprovalAmt(Env.ZERO);
								m_internalusemovement.setAD_Org_ID(AD_Org_ID);
								m_internalusemovement.setMovementDate(DateTrx);//added 29 Dec 2010
								boolean isSavemMovement=m_internalusemovement.save();
								if(!isSavemMovement)
								{
									iscommit=false;
									info=info+"Error:Movement Not saved for internaluse.\n";
								}
								else 
								{
									 isMovementCreated = true;
									 System.out.println("Movement header saved for internal moving");
								}
							 }
						     if(internalUseQty2.compareTo(Env.ZERO)==1 && isMovementCreated && iscommit)
							 { 								
								mMovementLine=new MMovementLine(m_internalusemovement);
								mMovementLine.setM_Product_ID(M_Product_ID1);
								mMovementLine.setM_Locator_ID(m_internalUse_locator_id);									
								mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID_Old);// 30 Sep 10
								mMovementLine.setM_LocatorTo_ID(M_Locator_ID);
								mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstance_ID_Old);// 30 Sep 10	
								mMovementLine.setMovementQty(internalUseQty2);
								mMovementLine.setAD_Org_ID(AD_Org_ID);
								boolean isSavemMovementLine=mMovementLine.save();									
								
								if(!isSavemMovementLine)
								{
									iscommit=false;
									info=info+"Error:MovementLine not saved\n";
								}									
							 } // line finished	   
							} // one selection complete							    						
					} // for end
					String status="";//30 Dec 10
					if(m_internalusemovement !=null && isMovementCreated && iscommit)
					{
						m_internalusemovement.setDocAction(MMovement.DOCACTION_Complete); 
						boolean isProcessed=m_internalusemovement.processIt(MMovement.DOCACTION_Complete);
						boolean isMovementSave=false;
						isMovementSave=m_internalusemovement.save();	
						if(isMovementSave)
						{
							status=m_internalusemovement.getDocStatus();
						}
						else
						{
							iscommit=false;
							status=m_internalusemovement.getDocStatus();
							info=info+"Error:[<font color=red> m_internaluse movement"+status+"</font>]\n";
						}
					}  
						// before commit........checking...................
					if(m_internalusemovement !=null && isMovementCreated && iscommit)
					{
						if(m_internalusemovement.isProcessed() && m_internalusemovement.getDocStatus().equals(m_internalusemovement.DOCACTION_Complete))
					    {
						 ///shyamal  trx9.commit(true);	
					    }
						else
						{
							iscommit=false;
							info=info+"<font color=red>Error: Internal use movement not saved.Please try again.</font>";
							InternaluseMoveError=true;
							ProdError = true;
						}
				 } 
				 else 
				 {
					 System.out.println("Not");
				 }
			} 
			else // Tranasaction is not active
			{
				iscommit=false;
			    InternaluseMoveError = true;ProdError = true;
			    info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			    FDialog.error(m_WindowNo, form, info);
			    return ;
			}	
			if(!InternaluseMoveError  && iscommit)
			{
				BigDecimal internalUseQty1=Env.ZERO;
				if(trx.isActive())
				{
					for (int i = 0; i < m_selectionList.size() && iscommit; i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)) && iscommit)
						{
							now = new Timestamp(System.currentTimeMillis()); 
							int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
							product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
							productName=product1.getValue();
							String newName="";
							 
							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int M_AttributeSetInstance_ID_Old = Integer.parseInt(m_attributesetInsFromId_str);
							Set entries2 = totalinternalcounter.entrySet();
						    Iterator it2 = entries2.iterator();
						    while (it2.hasNext()) 
						    {
						    	Entry entry = (Entry) it2.next();
							    int attributesetinstanceid=(Integer)entry.getKey();
							    BigDecimal totalinteruse=(BigDecimal)entry.getValue();
							    if(attributesetinstanceid==M_AttributeSetInstance_ID_Old)
							    {
							    	internalUseQty1 = totalinteruse;
							    	break;
							    }
						    }
							////////////////////////////////////
							String m_AvlQty_str= (String)m_AvlQtyList.get(i);
							BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
			
							BigDecimal chick_A_Qty_M = new BigDecimal(((Textbox)m_chick_A_Qty_M_List.get(i)).getValue());
							BigDecimal chick_A_Qty_F = new BigDecimal(((Textbox)m_chick_A_Qty_F_List.get(i)).getValue());
							//BigDecimal chick_BP_Qty = new BigDecimal(((Textbox)m_chick_BP_QtyList.get(i)).getValue());
							BigDecimal chick_C_Qty = new BigDecimal(((Textbox)m_chick_C_QtyList.get(i)).getValue());
												 
							//System.out.println("productName"+productName+"m_attributesetInsFromId_str::"+m_attributesetInsFromId_str+"A:"+chick_A_Qty+"B:"+chick_B_Qty+"BP:"+chick_BP_Qty+"C:"+chick_C_Qty+"");
							TotalProductionQty=Env.ZERO; //15 Sep 09
							 
							TotalProductionQty=TotalProductionQty.add(chick_A_Qty_M);
							TotalProductionQty=TotalProductionQty.add(chick_A_Qty_F);
							//TotalProductionQty=TotalProductionQty.add(chick_BP_Qty);
							TotalProductionQty=TotalProductionQty.add(chick_C_Qty);
							 
							BigDecimal egg_Unhatched_Qty = new BigDecimal(((Textbox)m_egg_Unhatched_QtyList.get(i)).getValue());
							 BigDecimal egg_Burst_Qty = new BigDecimal(((Textbox)m_egg_Burst_QtyList.get(i)).getValue());
							 BigDecimal QtyInternalUseForUnhatched=Env.ZERO;
						     BigDecimal QtyInternalUseForBrust=Env.ZERO;
							 //27 Dec 10
							 //TreeMap productList_hm =new TreeMap();
							 //productList_hm=getProductIDList1(M_Product_ID1,get_TrxName()); //check
							 ArrayList productList_hm=new ArrayList();
							 productList_hm=getProductIDList2(M_Product_ID1,get_TrxName());
	
			
							 MProduction mp =null;
							 MMovement mMovement =null; //03 Oct 09 
							 
							 BigDecimal chick_X_Qty=Env.ZERO;
							 
							 //boolean isProductionCreated=false;//20 Dec 10 blocked
							 boolean hasGiven=false;
							 //int M_Production_ID=0; // 21 Dec 10 blocked
							 if(productList_hm !=null && productList_hm.size() >0) //if found products in productList_hm
							 {
								
								//Set entries = productList_hm.entrySet();
							    //Iterator it = entries.iterator();
							    //while (it.hasNext())
							    for (int k = 0; k < productList_hm.size() && iscommit; k++)
							    {
							    	Vector productLine=(Vector)productList_hm.get(k);
							    	
							    	
							      //Entry entry = (Entry) it.next();
							      String productIdStr=(String)productLine.get(0);;
							      String chickGrade=(String)productLine.get(1);
							      /*//rifat block for sorted issue
							      if(productList_hm !=null && productList_hm.size() == 1)
							      { 	  
								      if(chickGrade !=null && chickGrade.equals("X"))
								      {
								    	  chick_X_Qty=TotalProductionQty;
								    	  m_qty=chick_X_Qty;
								      }
							      }
							      else*/
							      {
								      if(chickGrade !=null && chickGrade.equals("MaleA"))
								      {
								    	  m_qty=chick_A_Qty_M;
								      }
								      else if(chickGrade !=null && chickGrade.equals("FemaleA"))
								      {
								    	  m_qty=chick_A_Qty_F;
								      }/*
								      else if(chickGrade !=null && chickGrade.equals("BP"))
								      {
								    	  m_qty=chick_BP_Qty;
								      }*/
								      else if(chickGrade !=null && chickGrade.equals("C"))
								      {
								    	  m_qty=chick_C_Qty;
								      }
								      /* Rifat block
								      else if(chickGrade !=null && chickGrade.equals("X"))
								      {
								    	  chick_X_Qty=TotalProductionQty;
								    	  if(productList_hm.containsValue("MaleA"))
								    	  {
								    		  chick_X_Qty=chick_X_Qty.subtract(chick_A_Qty_M);
								    	  }
								    	  if(productList_hm.containsValue("FemaleA"))
								    	  {
								    		  chick_X_Qty=chick_X_Qty.subtract(chick_A_Qty_F);
								    	  }
								    	  if(productList_hm.containsValue("BP"))
								    	  {
								    		  chick_X_Qty=chick_X_Qty.subtract(chick_BP_Qty);
								    	  }
								    	  if(productList_hm.containsValue("C"))
								    	  {
								    		  chick_X_Qty=chick_X_Qty.subtract(chick_C_Qty);
								    	  }
								    	  m_qty=chick_X_Qty;
								      }
								       */
							     }
							     int M_Product_ID=Integer.parseInt(productIdStr);
							     if(m_qty.compareTo(Env.ZERO)==0)//06 Dec 10
							    	 continue;
	
							     M_AttributeSetInstance_ID=getAttribSetInstanceId(M_Product_ID,i); //check
							     String pid_att="";
							     pid_att =M_Product_ID+"-"+M_AttributeSetInstance_ID;
							     mAttributeInstanceidList.add(new KeyNamePair(i,pid_att));
							     //////////////////						     
							///	 MProduct mProduct= MProduct.get (Env.getCtx(), M_Product_ID);
								 
								 MProduct mProduct= new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
								
								 if(TotalProductionQty.compareTo(Env.ZERO)==1 && !isProductionCreated &&  iscommit)
								 {	
									//save MProduction 
									mp=new MProduction(Env.getCtx(),M_Production_ID,get_TrxName()); //14 Oct 10
									String productionName="LayerChickProduction:production-"+now;
									mp.setName(productionName);
									mp.setMovementDate(DateTrx); // added 12 jan 09
									mp.set_ValueOfColumn("IsCreated", true);
									mp.setAD_Org_ID(AD_Org_ID);
									boolean isSaveProduction=mp.save();
									if(!isSaveProduction)
									{
										iscommit=false;
										info="Error :Not Saved Production";
									}
									else
									{
										M_Production_ID=mp.getM_Production_ID();
										m_productionidList.add(M_Production_ID);
										isProductionCreated=true;
										productionOrderIDList.add(""+M_Production_ID);
										//info=info+""+M_Production_ID+"[ProductionName:"+productionName+"]\n";
										mp.setDescription(M_Production_ID+"["+productionName+"]");
										isSaveProduction=mp.save();
										if(!isSaveProduction)
										{
											iscommit=false;
											info="Error :Not Saved Production";
										}
										//Added by Shyamal	
										if(mp.getAD_Client_ID()!=AD_Client_ID){
											String tableName=mp.get_TableName();
											String tableID=tableName.concat("_ID");
											updateClientID(tableName,tableID,M_Production_ID,get_TrxName());
										}
										//end Shyamal
									}
								}
								
								int lineCount = 0;
								int Line=0;
								int M_ProductionPlan_ID=0;
			
								if(m_qty.compareTo(Env.ZERO)==1 && iscommit)
								{	
									//save MProductionPlan
									MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());//14 Oct 10
									mprodPlan.setM_Production_ID(M_Production_ID);
									mprodPlan.setM_Product_ID(M_Product_ID);
									mprodPlan.setM_Locator_ID(M_Locator_ID);
									mprodPlan.setProductionQty(m_qty);
									mprodPlan.setAD_Org_ID(AD_Org_ID);
									productionPlanLine=productionPlanLine+10;
									mprodPlan.setLine(productionPlanLine);
									boolean isSaveProductionPlan=mprodPlan.save();
									if(!isSaveProductionPlan)
									{
										iscommit=false;
										info=info+"Error :Not Saved ProductionPlanLine";
									}
									M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
									productinPlanId_str=productinPlanId_str+M_ProductionPlan_ID+",";
									
									//Added by Shyamal	
									if(mprodPlan.getAD_Client_ID()!=AD_Client_ID){
										String tableName=mprodPlan.get_TableName();
										String tableID=tableName.concat("_ID");
										updateClientID(tableName,tableID,M_ProductionPlan_ID,get_TrxName());
									}
									//end Shyamal
									//save MProductionLine
									//insert product to be produced
									int M_ProductionLine_ID=0;
									//MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
									MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());//14 Oct 10
									mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
									mprodLine.setM_Product_ID(M_Product_ID);
									mprodLine.setM_Locator_ID(M_Locator_ID);
									mprodLine.setMovementQty(m_qty);
									mprodLine.setProcessed(false);
									mprodLine.setAD_Org_ID(AD_Org_ID);
									mprodLine.setDescription("M_Production_ID="+M_Production_ID+""); //Muntasim 21 June 09
									mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
									Line=Line+100;
									mprodLine.setLine(Line);
									boolean isSaveProductionLine=mprodLine.save();
									if(!isSaveProductionLine)
									{
										iscommit=false;
										info=info+"Error :Not Saved mprodLine";
									}
									
									//Added by Shyamal	
									if(mprodLine.getAD_Client_ID()!=AD_Client_ID){
										String tableName=mprodLine.get_TableName();
										String tableID=tableName.concat("_ID");
										updateClientID(tableName,tableID,mprodLine.getM_ProductionLine_ID(),get_TrxName());
									}
									//end Shyamal
									
									///MProductBOM[] bomLines = MProductBOM.getBOMLines(mProduct);
									
								////////////////////shyamal
									int bomID=MPPProductBOM.getBOM_ID(mProduct, get_TrxName());
									MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(Env.getCtx(), bomID, get_TrxName());
								/////end////////////
									for (int j = 0; j < bomLines.length && iscommit; j++)
									{
										MProduct product = bomLines[j].getProduct();
										int M_Product_ID_For_BOM=product.get_ID();
										M_ProductionLine_ID=0;
										mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID, get_TrxName());//14 Oct 10
										mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
										mprodLine.setM_Product_ID(M_Product_ID_For_BOM);
										mprodLine.setM_Locator_ID(M_Locator_ID);
										BigDecimal lineQty = bomLines[j].getQtyBOM().multiply(m_qty);
										
										
										//20 Dec 10
										if(chickGrade !=null && chickGrade.equals("FemaleA")&& iscommit && chick_A_Qty_F.compareTo(Env.ZERO)==1)
										{	
											lineQty=lineQty.add(internalUseQty1);//20 Dec 10
											lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
											lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
											hasGiven=true;
										}
										if(chickGrade !=null && chickGrade.equals("MaleA")&& iscommit && chick_A_Qty_M.compareTo(Env.ZERO)==1 && !hasGiven)
										{	
											lineQty=lineQty.add(internalUseQty1);//20 Dec 10
											lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
											lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
											hasGiven=true;
										}/*
										if(chickGrade !=null && chickGrade.equals("BP") && chick_BP_Qty.compareTo(Env.ZERO)==1 && !hasGiven)
										{	
											lineQty=lineQty.add(internalUseQty1);//20 Dec 10
											lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
											lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
											hasGiven=true;
										}*/
										if(chickGrade !=null && chickGrade.equals("C")&& iscommit && chick_C_Qty.compareTo(Env.ZERO)==1 && !hasGiven)
										{	
											lineQty=lineQty.add(internalUseQty1);//20 Dec 10
											lineQty=lineQty.add(egg_Unhatched_Qty);//20 Dec 10
											lineQty=lineQty.add(egg_Burst_Qty);//20 Dec 10
											hasGiven=true;
										}
	
										mprodLine.setMovementQty(lineQty.negate());
										mprodLine.setProcessed(false);
										mprodLine.setAD_Org_ID(AD_Org_ID);
										mprodLine.setDescription("M_Production_ID="+M_Production_ID); //Muntasim 21 June 09
										if(M_Product_ID1==M_Product_ID_For_BOM)
										{
											String m_attributesetInsFromId_str1= (String)m_attributesetInsFromList.get(i);
											int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str1);
											mprodLine.setM_AttributeSetInstance_ID(m_attributesetInsFromId);
										}
										Line=Line+100;
										mprodLine.setLine(Line);
										if (mprodLine.save())
										{	
											lineCount++;
										}
										else
										{
											iscommit=false;
											info=info+"Error :Not Saved mprodLine bom";
										}
										//Added by Shyamal
										if(mprodLine.getAD_Client_ID()!=AD_Client_ID){
											String tableName=mprodLine.get_TableName();
											String tableID=tableName.concat("_ID");
											updateClientID(tableName,tableID,mprodLine.getM_ProductionLine_ID(),get_TrxName());
										}
										//end Shyamal
									}//bomLines.length for loop
								}//if m_qty >0
							   }//while end
							 }//if productList_hm !=null end 
							 else
							 {
								 iscommit=false;
								 //System.out.print("productList is null ");
								 info=info+"Error :Production Product Not found";
							 }
			             //
							 //06 Jan 11
							//QtyInternalUseForUnhatched
								QtyInternalUseForUnhatched=egg_Unhatched_Qty;
								QtyInternalUseForBrust=egg_Burst_Qty;
								if(iscommit && (QtyInternalUseForUnhatched.compareTo(Env.ZERO)==1 || QtyInternalUseForBrust.compareTo(Env.ZERO)==1))
								{	
								
									//when giving internal use then there will also be an entry 
									 X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched=new X_M_ChickProd_Unhatched(Env.getCtx(),0, get_TrxName());
									 x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
									 x_M_ChickProd_Unhatched.setM_Production_ID(M_Production_ID);
									 x_M_ChickProd_Unhatched.setMovementDate(DateTrx); 
									 x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID1);
									 x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID_Old);
									 x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
									 x_M_ChickProd_Unhatched.setT_Qty(m_AvlQty);
									 
									 
									 x_M_ChickProd_Unhatched.setUnhatchedQty(egg_Unhatched_Qty);// 19 Dec 10
									 x_M_ChickProd_Unhatched.setBurstQty(egg_Burst_Qty);
									 x_M_ChickProd_Unhatched.setSetter_ID(0); // 19 Dec 10
									 x_M_ChickProd_Unhatched.setHatcher_ID(M_Locator_ID); // 19 Dec 10
									 x_M_ChickProd_Unhatched.setProcessed(true); // 03 Jan 11
									 //x_M_ChickProd_Unhatched.setBatchNo(""+batchNo); // 19 Dec 10
	
									 if(!x_M_ChickProd_Unhatched.save())
									 {
										 iscommit=false;
										 info=info+"Error :Could not save in the custom table x_M_ChickProd_Unhatched.";
									 }
								}	 
			 			}// if isSelectionSelected
					}//m_selectionList.size() for loop
					String retMsg="";
					if(M_Production_ID>0)
					{						
						KFGProductionProcess productionProcess=new KFGProductionProcess();
						retMsg=productionProcess.productionProcess(M_Production_ID, trx);
						if(retMsg !=null && !retMsg.equals("OK"))
						{
							iscommit=false;
							info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
						}
					}		
					//30 Dec 10 @Muntasim
					//30 Dec 10 03.15 Masud	
					if(iscommit && m_internalusemovement !=null)
					 {
						int mymovementid = m_internalusemovement.getM_Movement_ID();
						MMovement descriptionupdate = new MMovement (Env.getCtx(), mymovementid, get_TrxName());
					///	String description="MovementForChickProductionInternalUse-"+now+"[M_ProductionID="+M_Production_ID+"]";
						description="MovementForChickProductionInternalUse-"+now+"[M_ProductionID="+M_Production_ID+"]";
						descriptionupdate.setDescription(description);
						if(!descriptionupdate.save())
						 {
							 iscommit=false;
							 info=info+"Error :Could not description for MMovement.";
						 }
					 }	
	                // before commit..... checking......
					if(retMsg !=null && !retMsg.equals("OK") && !iscommit)
					{
						iscommit=false;
						isSave=false;ProdError = true;
						info=info+"<br><font color=red>Error: Production Order Not Saved.</font>";
					}
					else{
						boolean isok=update_unprocedded_m_chickprod_unhatched(M_Production_ID);
						if(!isok){
							iscommit=false;
							info=info+"<br><font color=red>Error: M_ChickProd_Unhatched Not Saved.</font>";
						}
						
					}
					if(iscommit)
					{
						if(iscommit)
						{
							MMovement mMovement =null; //03 Oct 09 
							isMovementCreated=false; //27 Dec 10 added for single movement
							for (int i = 0; i < m_selectionList.size() && iscommit; i++)
							{
								if (isSelectionSelected(m_selectionList.get(i)))
								{
									now = new Timestamp(System.currentTimeMillis()); 
									int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
									product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
									productName=product1.getValue();
									String newName="";				 
									String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
									int M_AttributeSetInstance_ID_Old = Integer.parseInt(m_attributesetInsFromId_str);
									String m_AvlQty_str= (String)m_AvlQtyList.get(i);
									BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
									BigDecimal chick_A_Qty_M = new BigDecimal(((Textbox)m_chick_A_Qty_M_List.get(i)).getValue());
									BigDecimal chick_A_Qty_F = new BigDecimal(((Textbox)m_chick_A_Qty_F_List.get(i)).getValue());
									//BigDecimal chick_BP_Qty = new BigDecimal(((Textbox)m_chick_BP_QtyList.get(i)).getValue());
									BigDecimal chick_C_Qty = new BigDecimal(((Textbox)m_chick_C_QtyList.get(i)).getValue());
									TotalProductionQty=Env.ZERO; //15 Sep 09
									TotalProductionQty=TotalProductionQty.add(chick_A_Qty_M);
									TotalProductionQty=TotalProductionQty.add(chick_A_Qty_F);
									//TotalProductionQty=TotalProductionQty.add(chick_BP_Qty);
									TotalProductionQty=TotalProductionQty.add(chick_C_Qty);
														 
									 //HashMap productList_hm =new HashMap(); 
									 //productList_hm=getProductIDList(M_Product_ID1);
									 //21 Dec 10
									TreeMap productList_hm =new TreeMap();
									productList_hm=getProductIDList1(M_Product_ID1,get_TrxName());
					
									// MProduction mp =null;
									// MMovement mMovement =null; //03 Oct 09 
									 
									BigDecimal chick_X_Qty=Env.ZERO;
									 
									// boolean isMovementCreated=false;
									 //////// Checking Start
									if(productList_hm !=null && productList_hm.size() >0) //if found products in productList_hm
									{
										
										Set entries = productList_hm.entrySet();
									    Iterator it = entries.iterator();
									    while (it.hasNext()) 
									    {
									      Entry entry = (Entry) it.next();
									      String productIdStr=(String)entry.getKey();
									      String chickGrade=(String)entry.getValue();
									      if(productList_hm !=null && productList_hm.size() == 1)
									      { 	  
										      if(chickGrade !=null && chickGrade.equals("X"))
										      {
										    	  chick_X_Qty=TotalProductionQty;
										    	  m_qty=chick_X_Qty;
										      }
									      }
									      else
									      {
										      if(chickGrade !=null && chickGrade.equals("MaleA"))
										      {
										    	  m_qty=chick_A_Qty_M;
										      }
										      else if(chickGrade !=null && chickGrade.equals("FemaleA"))
										      {
										    	  m_qty=chick_A_Qty_F;
										      }
										      /*
										      else if(chickGrade !=null && chickGrade.equals("BP"))
										      {
										    	  m_qty=chick_BP_Qty;
										      }*/
										      else if(chickGrade !=null && chickGrade.equals("C"))
										      {
										    	  m_qty=chick_C_Qty;
										      }
										      /*
										      else if(chickGrade !=null && chickGrade.equals("X"))
										      {
										    	  chick_X_Qty=TotalProductionQty;
										    	  if(productList_hm.containsValue("MaleA"))
										    	  {
										    		  chick_X_Qty=chick_X_Qty.subtract(chick_A_Qty_M);
										    	  }
										    	  if(productList_hm.containsValue("FemaleA"))
										    	  {
										    		  chick_X_Qty=chick_X_Qty.subtract(chick_A_Qty_M);
										    	  }
										    	  if(productList_hm.containsValue("BP"))
										    	  {
										    		  chick_X_Qty=chick_X_Qty.subtract(chick_A_Qty_M);
										    	  }
										    	  if(productList_hm.containsValue("C"))
										    	  {
										    		  chick_X_Qty=chick_X_Qty.subtract(chick_C_Qty);
										    	  }
										    	  m_qty=chick_X_Qty;
										      }
										      */
									    }
									    int M_Product_ID=Integer.parseInt(productIdStr);
									    if(m_qty.compareTo(Env.ZERO)==0)//06 Dec 10
									    	continue;
									    //Find the corresponding Instance
									    String keyvalue = "";  
									    String delimeter = "-";
									    String[] temp;
									    int tempproductid = 0;
									    KeyNamePair[] ware = null;
									    KeyNamePair[] retvalue = new KeyNamePair[mAttributeInstanceidList.size()];
									    mAttributeInstanceidList.toArray(retvalue);
								        ware=retvalue;						    				        
									    for(int p=0; p <ware.length;p++)
									    {
									    	if(ware[p].getKey() == i)
										    {
										    	 keyvalue = ware[p].getName();
										    	 temp = keyvalue.split(delimeter);
										    	 tempproductid = Integer.parseInt(temp[0]);
										    	 if(tempproductid == M_Product_ID)
										    	 {
										    	 M_AttributeSetInstance_ID = Integer.parseInt(temp[1]);
										    	 break;
										    }
										}
									}
									    // M_AttributeSetInstance_ID=mAttributeInstanceidList.get(i);
									MProduct mProduct= MProduct.get (Env.getCtx(), M_Product_ID);
									if(chickGrade !=null && chickGrade.equals("C") && iscommit)
									{
										BigDecimal intrnlUseQty=m_qty;
										 
										if(Total_C_Grade_Qty.compareTo(Env.ZERO)==1 && !isInventoryCreatedForIntrnlUse)
										{	
											mInventoryIntrnlUse=new MInventory(Env.getCtx(), 0, get_TrxName());
											description="";
											if(m_productionidList !=null && m_productionidList.size() >0)
												description = "M_Production_ID=|"+m_productionidList.toString()+"|     C Grade Chick Internal Use " ;	
											else description = "";												
												
											mInventoryIntrnlUse.setDescription(description);
											//int C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG - 09 July 09
											int C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
											mInventoryIntrnlUse.setC_DocType_ID(C_DocType_ID);
											mInventoryIntrnlUse.setM_Warehouse_ID(M_Warehouse_ID);
											mInventoryIntrnlUse.setApprovalAmt(Env.ZERO);
											mInventoryIntrnlUse.setAD_Org_ID(AD_Org_ID);
											mInventoryIntrnlUse.setProcessed(false);
											mInventoryIntrnlUse.setProcessing(false);
											mInventoryIntrnlUse.setIsActive(true);
											mInventoryIntrnlUse.setMovementDate(DateTrx); // added 12 jan 09

											if(!mInventoryIntrnlUse.save())
											{
												System.out.println("InternalUse (C Grade Chick)Inventory not saved");
												info="Error :Not Saved C Grade Chick Internal Use";
												iscommit=false;
											}
											else
											{
												mInventoryForIntrnlUseId=mInventoryIntrnlUse.get_ID();
											}
											isInventoryCreatedForIntrnlUse=true;
										}//if Total_C_Grade_Qty end
										
										if(mInventoryIntrnlUse !=null && intrnlUseQty.compareTo(Env.ZERO)==1 && iscommit)
										{	
											description="";
											//Changed by shusmita from m_AvlQty to 0 on 2020-06-1
											MInventoryLine mInventoryLine=new MInventoryLine(mInventoryIntrnlUse,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
											int C_Charge_ID=1000160; //C_Charge_ID for Chick Disposal =1000160;
											mInventoryLine.setC_Charge_ID(C_Charge_ID);
											mInventoryLine.setQtyInternalUse(intrnlUseQty);
											String InventoryType="C";  //INVENTORYTYPE_ChargeAccount
											mInventoryLine.setInventoryType(InventoryType);
											mInventoryLine.setDescription(description);
											mInventoryLine.setM_Locator_ID(M_Locator_ID);
											mInventoryLine.setAD_Org_ID(AD_Org_ID);
											mInventoryLine.setProcessed(false);
											mInventoryLine.setIsActive(true);
										//	mInventoryLine.setQtyBook(intrnlUseQty);//05 Jan 11
											if(!mInventoryLine.save())
											{
												System.out.println("InternalUse(Unhatched) InventoryLine not saved");
												info="Error :Not Saved Unhatched Egg line";
												iscommit=false;
											}
										}//if QtyInternalUseForUnhatched end
									 }
									 else
									 {
										if(TotalProductionQty.compareTo(Env.ZERO)==1 && !isMovementCreated && iscommit)
										{	
											//03 Oct 09 
								            int C_DocType_ID=0;
											mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());//14 Oct 10					 
											now = new Timestamp(System.currentTimeMillis()); 
											description="Movement-"+now+" [productionID:"+M_Production_ID+"]";
											mMovement.setDescription(description);
											C_DocType_ID=1000022;//Material Movement KFG 26 JUly 09
											mMovement.setC_DocType_ID(C_DocType_ID);
											mMovement.setApprovalAmt(Env.ZERO);
											mMovement.setAD_Org_ID(AD_Org_ID);
											mMovement.setMovementDate(DateTrx);//added 12 jan 2009
											
											boolean isSavemMovement=mMovement.save();
											if(!isSavemMovement)
											{
												iscommit=false;
												info=info+"Error:Movement Not saved.\n";
											}
											else
											{
												//01 Sep 09
												int M_Movement_ID=mMovement.get_ID();
												movementIDList.add(""+M_Movement_ID);
												isMovementCreated=true;
											}
										}
											else
											{
												//System.out.println("Production save else::i"+i);
											}
											
											int lineCount = 0;
											int Line=0;
											int M_ProductionPlan_ID=0;
						
											if(m_qty.compareTo(Env.ZERO)==1)
											{	
												MMovementLine mMovementLine1=null;
												if(mMovement !=null)
												{	
													int M_AttributeSetInstanceTo_ID=0;
													mMovementLine1=new MMovementLine(mMovement);
													mMovementLine1.setM_Product_ID(M_Product_ID);
													mMovementLine1.setM_Locator_ID(M_Locator_ID);
													mMovementLine1.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
													mMovementLine1.setM_LocatorTo_ID(M_LocatorTo_ID);
													//mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
													mMovementLine1.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstance_ID); //05 Dec 10
													mMovementLine1.setAD_Org_ID(AD_Org_ID);
													mMovementLine1.setMovementQty(m_qty);
													boolean isSavemMovementLine=mMovementLine1.save();
													if(!isSavemMovementLine)
													{
														iscommit=false;
														info=info+"Error:Not saved.\n["+info+"]";
													}
												}
												int mMovementLine_LineNo=0;
												if(mMovementLine1 !=null)
												{
													mMovementLine_LineNo=mMovementLine1.getLine();
												}	
											}//if m_qty >0
									 	}
									 }//while end
								 }//if productList_hm !=null end 
								 else
								 {
									 iscommit=false;
									 info=info+"Error :Production Product Not found";
								 }
							}
						}
							  
							  
						////////////Start Movement Posting
						MMovement mMovement1 = null;
						if(movementIDList !=null && movementIDList.size()>0 && iscommit)
						{
							for(int i=0; i< movementIDList.size() && iscommit ; i++)	
							{	
								String movementID_str=(String)movementIDList.get(i);
								int M_Movement_ID=Integer.parseInt(movementID_str);
								mMovement1 = new MMovement (Env.getCtx(), M_Movement_ID, get_TrxName());
								boolean isProcessed=mMovement1.processIt(MMovement.DOCACTION_Complete);
								if(!mMovement1.save())
								{
									iscommit=false;
									info=info+"MovementError :Movement Not Completed";
								}							
							}
						}
							  			  
							  		  
						if(mInventoryForIntrnlUseId >0 && iscommit)
						{	
							boolean isProcessed=mInventoryIntrnlUse.processIt(MInventory.DOCACTION_Complete);
							if(!mInventoryIntrnlUse.save())
							{
								iscommit=false;
								info=info+"Error :InventoryForIntrnlUse Not Completed";
							}
							else
							{
								info=info+"<br><font size=4>InternalUse_ID= "+mInventoryForIntrnlUseId+" ,DocumentNO= "+mInventoryIntrnlUse.getDocumentNo()+ "Completed.</font>";
							}
						}
						if(!mMovement1.getDocStatus().equals(mMovement1.DOCSTATUS_Completed)){
							iscommit=false;
							info=info+"Error :Movement Not Completed";
						}
						else
						{
							info=info+"<br><font size=4>Movement_ID= "+mMovement1.get_ID()+" ,Movement DocumentNO= "+mMovement1.getDocumentNo()+" Completed.</font>";
						}
					}
					if(iscommit){
						try
						{
							trx.commit();
							SessionManager.getAppDesktop().closeActiveWindow();
							if(productionOrderIDList != null && productionOrderIDList.size()>0)
								info=info+"<br><font size=4>Production_ID= "+productionOrderIDList.toString()+"  Completed.</font>";
						}
						catch(Exception e1)
						{
							try
							{
								trx.rollback(); //trx.getConnection().rollback();
							}
							catch(Exception e11)
							{
								System.out.println("trx1 Rollback Excep"+e11.getMessage());
							}
							info=info+"Error :Rollback";
						}
						
					}
				}
			}
			else 
			{ // Transaction is not active.
				iscommit=false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";
			} 
		  }

		}
		catch(Exception e)
		{
			try
			{
				trx.rollback(); //trx.getConnection().rollback();
			}
			catch(Exception e1)
			{
				info=info+e1.getMessage();
			}
			System.out.println("Transaction has rollbacked");
			//No Production order created
			info=info+"<br><font color=red>Error: Production Order "+M_Production_ID+" Not Saved.</font>";
		}
		finally
		{
			if(trx != null)
				trx.close();
			trx = null;
			FDialog.info(m_WindowNo, form, info);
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
					AD_Client_ID=getClientId(AD_Org_ID);
				}
				else
				{
					AD_Org_ID=0;
				}
			}
			else
			{
				//System.out.println("=======else1=======");
			}
	
			if((""+name).equals("M_Locator_ID"))
			{
				M_Locator_ID=Integer.parseInt((""+value));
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
	}   //  vetoableChange
	
	
	
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	
	public void unlockUI ()
	{
		Clients.showBusy(null);
	}   //  unlockUI
	
	     
		
	private boolean deleteAllRecords() throws Exception 
		{
			boolean retVal=false;
			int M_Production_ID=0;
			String sql="";
			if(productionOrderIDList !=null && productionOrderIDList.size()>0)
			{
				if(!productinPlanId_str.equals(""))
				{
					productinPlanId_str=productinPlanId_str.substring(0, productinPlanId_str.length()-1);
				}
				
				sql = " DELETE  FROM M_ProductionLine "
					+ " WHERE M_ProductionLine_ID in "
					+ "("+productinPlanId_str+")";
				//System.out.println("sql::"+sql);
				DB.executeUpdate(sql, get_TrxName());

				for(int i=0; i< productionOrderIDList.size() ; i++)	
				{	
					String productinOrderID_str=(String)productionOrderIDList.get(i);
					M_Production_ID=Integer.parseInt(productinOrderID_str);
					sql = " DELETE  FROM M_ProductionPlan "
						+ " WHERE M_Production_ID in "
						+ "("+M_Production_ID+")";
					//System.out.println("sql::"+sql);
					DB.executeUpdate(sql, get_TrxName());
					sql = " DELETE  FROM M_Production "
						+ " WHERE M_Production_ID in "
						+ "("+M_Production_ID+")";
					//System.out.println("sql::"+sql);
					DB.executeUpdate(sql, get_TrxName());
				}
			}
			sql = " DELETE  FROM m_InventoryLine "
				+ " WHERE m_inventory_id in "
				+ "("+mInventoryForUnhatchedIntrnlUseId+")";
			//System.out.println("sql::"+sql);
			DB.executeUpdate(sql, get_TrxName());
			sql = " DELETE  FROM m_Inventory "
				+ " WHERE m_inventory_id in "
				+ "("+mInventoryForUnhatchedIntrnlUseId+")";
			//System.out.println("sql::"+sql);
			DB.executeUpdate(sql, get_TrxName());

			
			sql = " DELETE  FROM m_InventoryLine "
				+ " WHERE m_inventory_id in "
				+ "("+mInventoryForBurstIntrnlUseId+")";
			//System.out.println("sql::"+sql);
			DB.executeUpdate(sql, get_TrxName());
			sql = " DELETE  FROM m_Inventory "
				+ " WHERE m_inventory_id in "
				+ "("+mInventoryForBurstIntrnlUseId+")";
			//System.out.println("sql::"+sql);
			DB.executeUpdate(sql, get_TrxName());

			return retVal;
		}
		private HashMap getProductIDList(int prodId) throws Exception 
		{
			HashMap productIDList=new HashMap();
			StringBuffer sql = new StringBuffer("");
			sql.append(
					"SELECT pbom.m_product_id,pbom.value "+
							"FROM pp_Product_BOMline pboml,pp_Product_BOM pbom,M_Product mp "+
							"WHERE  pboml.m_Product_id="+prodId+" "+
							"and pbom.m_product_id=mp.m_product_id "+
							"and pboml.pp_Product_BOM_id=pbom.pp_Product_BOM_id "+
							"order by value");
			System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("InvSQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					String subStr="X";
					while (rs.next())
					{
						String prodIdStr=rs.getString(1);
						String prodValue=rs.getString(2);
						boolean isEggProduct=isEggProduct(prodValue);
						if(isEggProduct)
						{
							continue;
						}
						if(prodValue !=null && prodValue.length()>6)
						{
							subStr=prodValue.substring(6, prodValue.length());
						}
						productIDList.put(prodIdStr,subStr);
					}
					rs.close();
					pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}

			return productIDList;
		}


/*		
		private TreeMap getProductIDList1(int prodId,String trxname) throws Exception 
		{
			//HashMap productIDList=new HashMap();
			TreeMap productIDList=new TreeMap();
			StringBuffer sql = new StringBuffer("");
			sql.append(
					"SELECT"+ 
					//-- Product
					" pbom.m_product_id,value"+  //1,2
					" FROM M_Product_BOM pbom,M_Product mp "+
					" WHERE " +
					" M_ProductBOM_ID="+prodId+" and pbom.m_product_id=mp.m_product_id " +
					//" order by pbom.m_product_id"
					" order by value"
					
					+ "");
			System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("InvSQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxname);
					ResultSet rs = pstmt.executeQuery();
					String subStr="X";
					while (rs.next())
					{
						String prodIdStr=rs.getString(1);
						String prodValue=rs.getString(2);
						boolean isEggProduct=isEggProduct(prodValue);
						if(isEggProduct)
						{
							continue;
						}
						if(prodValue !=null && prodValue.length()>6)
						{
							subStr=prodValue.substring(6, prodValue.length());
						}
						productIDList.put(prodIdStr,subStr);
					}
					rs.close();
					pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}

			return productIDList;
		}
*/
	//Shyamal on 06-01-15: query for 360 BOM from 3 layer table
		private TreeMap getProductIDList1(int prodId,String trxname) throws Exception 
		{
			TreeMap productIDList=new TreeMap();
			StringBuffer sql = new StringBuffer("");
			/*
			sql.append(
					" SELECT"+ 
					//-- Product
					" pbom.m_product_id,value"+  //1,2
					" FROM M_Product_BOM pbom,M_Product mp "+
					" WHERE " +
					" M_ProductBOM_ID="+prodId+" and pbom.m_product_id=mp.m_product_id " +
					" AND mp.isActive='Y'" +
					" order by pbom.m_product_id"
					+ " ");
					*/
			sql.append(
					" select "+
					" pbom.m_product_id,value, "+
					" (case when mp.value like '%C' then 'C' else 'A' end) as sl "+
					" FROM "+
					"  t_M_Product_BOM pbom "+
					" join M_Product mp on(pbom.m_product_id=mp.m_product_id) "+
					" WHERE "+
					" M_ProductBOM_ID="+prodId+
					" AND mp.isActive='Y' "+
					" order by sl, mp.value ");
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxname);
					ResultSet rs = pstmt.executeQuery();
					String subStr="X";
					while (rs.next())
					{
						String prodIdStr=rs.getString(1);
						String prodValue=rs.getString(2);
						boolean isEggProduct=isEggProduct(prodValue);
						if(isEggProduct)
						{
							continue;
						}
						
						if(prodValue !=null && prodValue.length()>6)
						{
							subStr=prodValue.substring(6, prodValue.length());
							if(isMaleProduct(prodValue))
							{
								subStr="Male"+subStr;
								productIDList.put(prodIdStr,subStr);
							}
							else if(isFemaleProduct(prodValue))
							{
								subStr="Female"+subStr;
								productIDList.put(prodIdStr,subStr);
							}
							else
							{
								subStr=""+subStr;
								productIDList.put(prodIdStr,subStr);
							}
						}
					}
					rs.close();
					pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
			return productIDList;
		}
		
		private ArrayList getProductIDList2(int prodId,String trxname) throws Exception 
		{
			ArrayList productIDList=new ArrayList();
			StringBuffer sql = new StringBuffer("");
			/*
			sql.append(
					" SELECT"+ 
					//-- Product
					" pbom.m_product_id,value"+  //1,2
					" FROM M_Product_BOM pbom,M_Product mp "+
					" WHERE " +
					" M_ProductBOM_ID="+prodId+" and pbom.m_product_id=mp.m_product_id " +
					" AND mp.isActive='Y'" +
					" order by pbom.m_product_id"
					+ " ");
					*/
			sql.append(
					" select "+
					" pbom.m_product_id,value, "+
					" (case when mp.value like '%C' then 'C' else 'A' end) as sl "+
					" FROM "+
					"  t_M_Product_BOM pbom "+
					" join M_Product mp on(pbom.m_product_id=mp.m_product_id) "+
					" WHERE "+
					" M_ProductBOM_ID="+prodId+
					" AND mp.isActive='Y' "+
					" order by sl, mp.value ");
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxname);
					ResultSet rs = pstmt.executeQuery();
					String subStr="X";
					while (rs.next())
					{
						Vector v=new Vector();
						
						String prodIdStr=rs.getString(1);
						String prodValue=rs.getString(2);
						boolean isEggProduct=isEggProduct(prodValue);
						if(isEggProduct)
						{
							continue;
						}
						
						if(prodValue !=null && prodValue.length()>6)
						{
							subStr=prodValue.substring(6, prodValue.length());
							if(isMaleProduct(prodValue))
							{
								subStr="Male"+subStr;
								//productIDList.put(prodIdStr,subStr);
								v.add(prodIdStr);
								v.add(subStr);
							}
							else if(isFemaleProduct(prodValue))
							{
								subStr="Female"+subStr;
								//productIDList.put(prodIdStr,subStr);
								v.add(prodIdStr);
								v.add(subStr);
							}
							else
							{
								subStr=""+subStr;
								//productIDList.put(prodIdStr,subStr);
								v.add(prodIdStr);
								v.add(subStr);
							}
						}
						productIDList.add(v);
					}
					rs.close();
					pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
			return productIDList;
		}
		
		
		public int getAttribSetInstanceId(int M_Product_ID,int position)
		{
			int i=position;
			//System.out.println("position::"+position+"i::"+i);
			Vector productLine=(Vector)productList.get(i);
			String attributesetInstanceFrom=(String)productLine.get(2);
			
			int M_AttributeSet_ID=0;
			int MAttributeSetInstance_ID=0;
			ArrayList attribUse=new ArrayList();
			MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID, get_TrxName());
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
						 System.out.println("sql::"+sql);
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
									System.out.println(rs.getInt(1)+"-"+ rs.getString(2));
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
							 //System.out.println("attribUse::"+attribUse);
							 String defaultVal="0";
							 for(int y=0;y< attribUse.size()-1;y++)
							 {
								 /**
								  * Rifat Added 23 Dec 2018
								  *  Update attribute hatch date by production movement date
								  */
								 //desc=desc+"_"+defaultVal;// blocked rifat
								 if(mAttributeSet1.get_ID()==1000001){
									 if(y==5){
										 Timestamp ts=(Timestamp)dateField.getValue();
										 Date date=new Date(ts.getTime());  
										 SimpleDateFormat jdf = new SimpleDateFormat("dd-MM-yyyy");
										 String hatch_date = jdf.format(date);
										 desc=desc+"_"+ hatch_date;  
									 }
									 else{
										 desc=desc+"_"+defaultVal;
									 } 
								 }
								 else{
									 desc=desc+"_"+defaultVal;
								 }
								 //rifat end
									 
								 
							 }
							 //System.out.println("desc::"+desc);
								 
							 //MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(ctx,MAttributeSetInstance_ID,null);
							 MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(ctx,MAttributeSetInstance_ID, get_TrxName());
							 mAttributeSetInstance.setDescription(desc);
							 mAttributeSetInstance.setMAttributeSet(mAttributeSet1);
							 /**
							  * Rifat Added 23 Dec 2018
							  *  update Ad_org_id for MAttributeInstance record
							  */
						
							 mAttributeSetInstance.setAD_Org_ID(AD_Org_ID);
                             //Rifat End
							 mAttributeSetInstance.save();
							 MAttributeSetInstance_ID=mAttributeSetInstance.getM_AttributeSetInstance_ID();
							// System.out.println("--------3----------MAttributeSetInstance_ID::"+MAttributeSetInstance_ID);
							 
							 for(int y=0;y< attribUse.size();y++)
							 {
								Vector v=(Vector)attribUse.get(y);
								String M_Attribute_ID_str=(String)v.get(0);
								int M_Attribute_ID=Integer.parseInt(M_Attribute_ID_str);
							    String seqNo=(String)v.get(1);
							    int mAttributeInstanc_Id=0;
								//MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstanc_Id,null);
							    MAttributeInstance mAttributeInstance1=new MAttributeInstance(ctx,mAttributeInstanc_Id, get_TrxName());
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
		   * check if it is is an egg product(is 999 product)
		   * 
		   *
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
		  */
		  
		  private String isPeriodOpen() throws Exception
			{
			  //Muntasim 20 May 09
				String isPeriodOpen="";
				Timestamp DateTrx = (Timestamp)dateField.getValue();
				if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction))
				{
					isPeriodOpen = "Error : PeriodClosed ";
					System.out.println("Error : PeriodClosed");
				}
				else
				{
					//System.out.println("Period Not Closed");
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
			
			
			/**
			 * 	getProductionInfoForGrowing
			 *	@return Get date & next date of production
			 */
			private HashMap getmovementInfoForSowingSetterDate()
			{
				HashMap dateMap=new HashMap();
				int productId=0;
				String attributesetInstanceFromId="";
			///	int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
				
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
						" m_product_id,m_attributesetinstanceto_id,to_char(min(MovementDate),'YYYY-MM-DD') as movDate,  "+
						" min(MovementDate)+1 as nextMovDate       " +
						" from  "+
						" m_movement a,m_movementline b"+ 
						" where  "+
						" M_Locatorto_ID="+M_Locator_ID+" and "+ 
						" m_product_id in ("+product_id_str+") AND  " +
						" m_attributesetinstanceto_id in ("+attibuteSetInstance_id_str+") AND "+								
						" a.AD_Client_ID="+AD_Client_ID+"  "+
						" AND a.m_movement_id=b.m_movement_id  "+
						" group by " +
						" m_product_id ,m_attributesetinstanceto_id"
						;
						System.out.println("getmovementInfoForSowingSetterDate for ::\n"+sql+"\n\n");
						try
						{
							PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
								FDialog.info(m_WindowNo, form, e.getMessage());
							}
						}
				return dateMap;
			}	//	getmovementInfoForSowingSetterDate
			/*
			 * 19 Aug 09
			 * get all products with attribute set instance id and qty with zeros
			 */

			public ArrayList getProductList1(int AD_Org_ID,int M_Locator_ID)
			{
				ArrayList data=new ArrayList();
				StringBuffer sql = new StringBuffer("");
				
			///	int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

				sql = new StringBuffer("");
				/*sql.append(
						"SELECT"+ 
						//-- Product
						" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
						//--  Locator
						" s.M_Locator_ID, "+// 4
						//-- Storage
						//" s.QtyOnHand-s.QtyReserved AS QtyAvailable,"+ //5
						" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable," + //2  19 Nov 09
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
						" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Egg' and ad_client_id="+AD_Client_ID+" )"+						
						" )" +
						" group by s.M_Product_ID,p.Value,p.Name, s.M_Locator_ID,   s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID\n" + 
						"	,asi.description ,split_part(asi.description,'_',1) "
						// quantity can not be zero
						//" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +//19 Aug 09
						+"order by p.Value"
						);*/
				
				sql.append("SELECT\n" + 
						"	s.M_Product_ID, max(p.Value) as value, max(p.Name) as name, s.M_Locator_ID, (coalesce(sum(s.qtyonhand) ,0)) AS QtyAvailable, s.M_AttributeSetInstance_ID,\n" + 
						"	(select M_AttributeSet_ID from M_AttributeSetInstance asi where asi.M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID) as M_AttributeSet_ID,\n" + 
						"	(select description from M_AttributeSetInstance asi where asi.M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID) as description,\n" + 
						"	split_part((select description from M_AttributeSetInstance asi where asi.M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID),'_',1)\n" + 
					
						"FROM\n" + 
						"	M_StorageOnhand s\n" + 
						"	INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)\n" + 
						"	INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)\n" + 
						"\n" + 
						"WHERE\n" + 
						"	s.AD_Client_ID="+AD_Client_ID+" AND s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+"\n" + 
						"	\n" + 
						"	and p.M_Product_ID in( select m_product_id from m_product p,m_product_category pc where  p.m_product_category_id =pc.m_product_category_id\n" + 
						"	and pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Egg' and ad_client_id="+AD_Client_ID+" ) )\n" + 
						"GROUP by s.M_Locator_ID, s.M_Product_ID, s.M_AttributeSetInstance_ID;"
						
						);
						
					
				System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
					FDialog.info(m_WindowNo, form, e.getMessage());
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
						MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,get_TrxName());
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
			 * 	Get  ChicksDeliveryArea Locator ID
			 *	@return locators
			 *  @date :03 Oct 09
			 */
			private int getChicksDeliveryAreaLocators(String wareHouseId)
			{
				int chicksDeliveryAreaLocator_id=0;
				try
				{
					String sql = ""+
						" SELECT M_Locator_ID,Value " +
						" FROM  " +
						" M_Locator  " +
						" WHERE  M_Warehouse_ID="+wareHouseId +
						" AND value like '%-ChicksDeliveryArea%'" +
						" ORDER BY Value";	
					System.out.println("sql"+sql);
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					ResultSet rs = pstmt.executeQuery();
					while (rs.next())
					{
						chicksDeliveryAreaLocator_id=rs.getInt(1);      
					}
				rs.close();
				pstmt.close();
				}
				catch (Exception e)
				{
					System.out.println("Excp:"+e.getMessage());
				}
				return chicksDeliveryAreaLocator_id;
			}	
			
			/**
			 *  Check if MovementLine is created
			 *  
			 *  @author Muntasim
			 *  @date 04 Oct 09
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
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
			///		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
					sql = new StringBuffer("");
					sql.append(
							"SELECT"+ 
							//-- Product
							" currentcostprice,m_product_id"+  //1,2
							" FROM M_Cost"+
							" WHERE " +
							"     AD_Org_ID="+AD_Org_ID+" " +
							" AND M_AttributeSetInstance_ID=0 " +
							" AND C_AcctSchema_ID=1000000 " +
							" AND M_CostType_ID=1000000 " +
							" AND M_CostElement_ID=1000001 " +
							" AND M_Product_ID in ("+productIdStr+")" +
							"" 
							);
					System.out.println("isReasonablePrice sql.toString()$$$$$$$$$$$$::"+sql.toString());
					log.fine("SQL=" + sql.toString());
						try
						{
							PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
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
					unitprice=totalprice.divide(m_qty, 10, BigDecimal.ROUND_HALF_UP);
				}
				System.out.println("totalprice::"+totalprice+"m_qty::"+m_qty+"unitprice"+unitprice);
				BigDecimal costTolerance=Env.ZERO;
//				String cost_tolerance_str=m_product.getGroup1();
//				System.out.println("cost_tolerance_str::"+cost_tolerance_str+"m_product::"+m_product.getValue());
//				if(cost_tolerance_str !=null && !cost_tolerance_str.equals(""))
//				{
//					costTolerance=new BigDecimal(cost_tolerance_str);
//				}
				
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
					pstmt = DB.prepareStatement (sql, get_TrxName());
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
					FDialog.info(m_WindowNo, form, e.getMessage());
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
			 * @date 27 Dec 10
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
				int chick_M_Product_ID=Integer.parseInt(productIdStr);
				MProduct chickproduct = new MProduct(Env.getCtx(),chick_M_Product_ID,get_TrxName());				
				if(!productIdStr.equals("") && m_product !=null)
				{
					int count=0;
					StringBuffer sql = new StringBuffer("");
				///	int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
					sql = new StringBuffer("");
					sql.append(
							"SELECT"+ 
							//-- Product
							" currentcostprice,m_product_id"+  //1,2
							" FROM M_Cost"+
							" WHERE " +
							"     AD_Org_ID="+AD_Org_ID+" " +
							" AND M_AttributeSetInstance_ID=0 " +
							" AND C_AcctSchema_ID=1000000 " +
							" AND M_CostType_ID=1000000 " +
							" AND M_CostElement_ID=1000001 " +
							" AND M_Product_ID in ("+m_product.getM_Product_ID()+")" +
							"" 
							);
					System.out.println("EggPrice sql.toString()$$$$$$$$$$$$::"+sql.toString());
					log.fine("SQL=" + sql.toString());
						try
						{
							PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
							ResultSet rs = pstmt.executeQuery();
							BigDecimal currentcostprice=Env.ZERO;
							BigDecimal lineprice=Env.ZERO;
							
							while (rs.next())
							{
								count++;
								int product_id=rs.getInt(2);
								currentcostprice=rs.getBigDecimal(1);
								BigDecimal reqQty=Env.ZERO;
								if(hm.containsKey(""+productIdStr))
								{
									reqQty=(BigDecimal)hm.get(""+productIdStr);
								}
								if(reqQty.compareTo(Env.ZERO)==1)
								{	
									lineprice=currentcostprice.multiply(m_qty);
									if(reqQty.compareTo(Env.ZERO)!=0)
									{	
										unitprice=lineprice.divide(reqQty, 10, BigDecimal.ROUND_HALF_UP);
									}
									System.out.println("product_id:"+product_id+"currentcostprice: "+currentcostprice+"reqQty:"+reqQty+"   lineprice:"+lineprice);
									System.out.println("EggPrice:"+currentcostprice+"Lineqty::"+m_qty+"lineprice::"+lineprice+"ChickQty::"+reqQty+"unitprice"+unitprice);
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
				
				BigDecimal costTolerance=Env.ZERO;
				//26 Oct 10
				//Getting the tolerance list price for the produced product 
				BigDecimal list_price=Env.ZERO;
				BigDecimal limit_price=Env.ZERO;
				//int m_pricelist_version_id=1001400;    //muntasim pc
				int m_pricelist_version_id=1004244 ; // Tolerance Pricelist Version
				//int m_pricelist_version_id=1004245 ;// Transfer Pricelist Version
				String sql = "SELECT "
					+ " pricelist,pricelimit"
					+ " FROM m_productprice "
					+ " WHERE " 
					+ " m_product_id='"+productIdStr+"' " 
					+ " AND AD_Client_ID="+1000000
					+ " AND m_pricelist_version_id="+m_pricelist_version_id;
				System.out.println(" sql"+sql);
				PreparedStatement pstmt = null;
				try
				{
					pstmt = DB.prepareStatement (sql, get_TrxName());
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
					FDialog.info(m_WindowNo, form, e.getMessage());
				}
				costTolerance=list_price;
				System.out.println("unitprice::"+unitprice+"costTolerance::"+costTolerance);
				if(costTolerance.compareTo(Env.ZERO)== 0)
				{
					retMsg="Cost Tolerance Value is missing for "+chickproduct.getValue()+".";
					//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
					return retMsg;
				}
				if(costTolerance.compareTo(Env.ZERO)< 0)
				{
					retMsg="Cost Tolerance Value can tot be negative for "+chickproduct.getValue()+"";
					//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
					return retMsg;
				}
				if(unitprice.compareTo(costTolerance)> 0)
				{
					retMsg="Production cost exceeds  cost tolerance value for "+chickproduct.getValue()+".\nPlz check your raw material prices & contact with System Admin.";
					//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice+"=======unitprice.compareTo(costTolerance)"+unitprice.compareTo(costTolerance));
					return retMsg;
				}
				//System.out.println("totalprice::"+totalprice+"unitprice::"+unitprice);
				return retMsg;
			}

			
			/**
			 * 	Get  internal use quantity
			 *	@return qty
			 *  @date :20 Dec 10
			 */
			private BigDecimal getInternalUseQty(String hatcher_id,Timestamp movementDate,int product_id,int m_attributesetInsFromId)
			{
				BigDecimal total_internalUse_qty=Env.ZERO;
				int setter_id=0;
				String batchno="";
				String  m_chickprod_unhatched_id="";
				HashMap hm=new HashMap();
				BigDecimal crackedqty=Env.ZERO,damagedqty=Env.ZERO,candlingqty=Env.ZERO;
//				try
//				{
//					String sql = ""+
//						" SELECT " +
//						//"  setter_id,batchno " +
//						//"  distinct(setter_id),batchno,movementDate  " +
//						" distinct(setter_id),batchno" +
//						" FROM  " +
//						" M_ChickProd_Unhatched  " +
//						" WHERE  " +
//						" hatcher_ID='"+hatcher_id +"'"+
//						" AND movementDate < '" +movementDate+"'" +
//						" AND processed='N'" +
//						" AND m_product_id="+product_id+
//						" AND m_attributesetinstance_id="+m_attributesetInsFromId+
////						" group by setter_id,batchno,movementDate" +
////						" ORDER BY movementDate,batchno";
//						" group by setter_id,batchno" +
//						" ORDER BY batchno";	
//					System.out.println("getInternalUseQty sql1"+sql);
//					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
//					ResultSet rs = pstmt.executeQuery();
//					while (rs.next())
//					{
//						setter_id=rs.getInt(1);  
//						batchno=rs.getString(2);
//						hm.put(""+setter_id,batchno);
//					}
//				rs.close();
//				pstmt.close();
//				}
//				catch (Exception e)
//				{
//					System.out.println("Excp:"+e.getMessage());
//				}
				
//				System.out.println("hm"+hm);
//				
//				Iterator iterator = hm.keySet().iterator();
//				while( iterator. hasNext() )
//				{
//					String key=(String)iterator.next();
//					String value=(String)hm.get(key);
//					
					try                     // 04 Jan 11 Masud
					{
						String sql = ""+
							" SELECT crackedqty,damagedqty,candlingqty,M_ChickProd_Unhatched_ID " +
							" FROM  " +
							" M_ChickProd_Unhatched  " +
							" WHERE  " +
							" setter_ID in "+
							" (select distinct setter_ID from M_ChickProd_Unhatched " +
							" WHERE hatcher_ID='"+hatcher_id +"'"+
							" and setter_ID is not null) "+
							//" AND batchno = '" +value+"'" +
							" AND movementDate < '" +movementDate+"'" +
							" AND processed='N'" +
							" AND m_product_id="+product_id+
							" AND m_attributesetinstance_id="+m_attributesetInsFromId+
							" ORDER BY movementDate,batchno";	
						System.out.println("getInternalUseQty sql2"+sql);
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
						{
							crackedqty=rs.getBigDecimal(1);  
							damagedqty=rs.getBigDecimal(2);  
							candlingqty=rs.getBigDecimal(3);
							m_chickprod_unhatched_id=rs.getString(4);
							if(!m_chickprod_unhatchedIDList.contains(m_chickprod_unhatched_id))
							{	
								m_chickprod_unhatchedIDList.add(m_chickprod_unhatched_id);
							}
							System.out.println("crackedqty:"+crackedqty+"damagedqty:"+damagedqty+"candlingqty:"+candlingqty);
							
							total_internalUse_qty=total_internalUse_qty.add(crackedqty);
							total_internalUse_qty=total_internalUse_qty.add(damagedqty);
							total_internalUse_qty=total_internalUse_qty.add(candlingqty);
						}
						rs.close();
						pstmt.close();
					}
					catch (Exception e)
					{
						FDialog.info(m_WindowNo, form, e.getMessage());
					}
			//	}
				
				System.out.println("total_internalUse_qty"+total_internalUse_qty);
				totalinternalcounter.put(m_attributesetInsFromId, total_internalUse_qty);
				return total_internalUse_qty;
			}	

    
    /**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getInternalUseLocator(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" AND (value like '%-InternalUse%')" //08 Feb 10
					+" ORDER BY Value";	//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	/*
	 * 27 Dec 10
	 * isAvailableInternalUseQty in InternalUse Location 
	 */

	public String isAvailableInternalUseQty(int M_Locator_ID,int M_Product_ID,int M_AttributeSetInstance_ID,BigDecimal intanalUseQty)
	{
		String retMsg="";
		BigDecimal storage_qty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
	///	int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable " + //===sum is added by shusmita on 2020-06-21
				" FROM M_StorageOnhand s"+
				" WHERE " +
				"  s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				 " and s.M_Product_ID in ("+M_Product_ID+" )" +
				 " and s.M_AttributeSetInstance_ID in ("+M_AttributeSetInstance_ID+" )"
				);
		System.out.println("isAvailableInternalUseQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					storage_qty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			FDialog.info(m_WindowNo, form, e.getMessage());
			return e.getMessage();
		}
		
		System.out.println("M_Product_ID:"+M_Product_ID+"M_AttributeSetInstance_ID:"+M_AttributeSetInstance_ID+"intanalUseQty:"+intanalUseQty+"storage_qty:"+storage_qty);
		if(storage_qty.compareTo(Env.ZERO)< 0)
		{
			retMsg="InternalUseQty in  InternalUse Location is Negative.Plz contact with System Admin.";
			return retMsg;
		}
		//intanalUseQty=Env.ONEHUNDRED; test
		if(intanalUseQty.compareTo(storage_qty)> 0)
		{
			retMsg="Not enough InternalUseQty in InternalUse Location as expected.\nPlz contact with System Admin.";
			return retMsg;
		}
		return retMsg;
	}


	/**
	 *update_unprocedded_m_chickprod_unhatched	 
	 *@date : 01 Jan 11
	 */
	public boolean update_unprocedded_m_chickprod_unhatched(int M_Production_ID)
	{
		String m_chickprod_unhatched_id_str="";
		Iterator itr = m_chickprod_unhatchedIDList.iterator();
		while(itr.hasNext())
		{
			m_chickprod_unhatched_id_str=m_chickprod_unhatched_id_str+itr.next()+",";
		}
		if(!m_chickprod_unhatched_id_str.equals("") && m_chickprod_unhatched_id_str.endsWith(","))
		{
			m_chickprod_unhatched_id_str=m_chickprod_unhatched_id_str.substring(0, m_chickprod_unhatched_id_str.length()-1);
		}
 		try
		{
 			if(!m_chickprod_unhatched_id_str.equals(""))
 			{
			  String sql="" 
				 + " UPDATE  " 
				 + " M_ChickProd_Unhatched  " 
				 + " SET"
				 + " processed= 'Y'" 
				 + " ,M_Production_ID="+M_Production_ID // 05 Jan 11 update for report
				 + " WHERE "
				 +"  m_chickprod_unhatched_id in ("+m_chickprod_unhatched_id_str+")"
				 ;				  
	 			int updatecount=DB.executeUpdate(sql, get_TrxName()); //
 			}
		}
 		catch (Exception e)
		{
 			return false;
		}
 		return true;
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
	 * Method added by Shyamal on 13-101-5:it will call when org clientID 
	 * and production saved client will mismatch
	 */
	private void updateClientID(String tablename,String tableID,int recordID,String trxName ){
		String sql="update "+tablename+" set ad_client_id="+AD_Client_ID+" where "+tableID+"="+recordID+"";
		DB.executeUpdate(sql,trxName);
	}
	/*
	   * check if it is is an egg product(is 999 product)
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
			   FDialog.info(m_WindowNo, form, e.getMessage());
		   } 
		  return isEggProduct;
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
		 try
		   {
			
			 //System.out.println("productName.substring(2, 3):"+productName.substring(2, 3)+"productName.substring(3, 3):"+productName.substring(2, 3)+"productName.charat::"+productName.charAt(2));
				subStr1=productName.substring(2, 3);
				subStr1IntVal=Integer.parseInt(subStr1);
				if(subStr1IntVal== 6)
				{
					isMaleProduct=true;
				}
		   }
		   catch (Exception e)
		   {
			   FDialog.info(m_WindowNo, form, e.getMessage());
		   } 
		  return isMaleProduct;
	  }


	  /*
	   * check if it is is an female product
	   * 
	   */
	  private boolean isFemaleProduct(String productName)
	  {
		boolean isMaleProduct=false;
		int subStr1IntVal=0;
		String subStr1="";
		 try
		   {
				subStr1=productName.substring(2, 3);
				subStr1IntVal=Integer.parseInt(subStr1);
				if(subStr1IntVal== 5)
				{
					isMaleProduct=true;
				}
		   }
		   catch (Exception e)
		   {
			   FDialog.info(m_WindowNo, form, e.getMessage());
		   } 
		  return isMaleProduct;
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
