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
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
import java.util.TreeMap;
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
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.EggMovement2;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.MAttribute;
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
import org.compiere.model.X_M_ChickProd_Unhatched;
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
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * 
 * This WEggMovement2 is for Hatchary (Hatcher Movement) 
 * @date 26 jan 2010 Muntasim@Sysnova
 * @version v 1.0 beta   2010/01/26 11:45 AM  Muntasim@Sysnova
 * @version v 1.0        2010/02/02 02.27 PM  Muntasim@Sysnova
 * @version v 2.1        2010/07/07 11.31 AM  Muntasim@Sysnova
 * @version v 3.1.1      2010/12/27 04.06 PM  Masud@Sysnova
 * @version v 3.1.2      2010/12/29 11.27 AM  Muntasim
 * @version v 3.1.3      2011/01/05 03.06 PM  Muntasim
 * @version v 3.1.4      2011/01/24 01.15 PM  Muntasim
 */
public class WEggMovement2 extends EggMovement2 implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	/**	Product */
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WEggMovement2.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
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
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="KHtcrMov"; // 18 Nov 09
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
	/**	List of candling quantities		*/
	private ArrayList<Textbox>		m_CandlingQtyList = new ArrayList<Textbox>();
	/**	List of cracked quantities		*/
	private ArrayList<Textbox>		m_CrackedQtyList = new ArrayList<Textbox>();
	/**	List of Damaged quantities		*/
	private ArrayList<Textbox>		m_DamagedQtyList = new ArrayList<Textbox>();
	/**	List of  AppExpectaion		 */
	private ArrayList<Textbox>		m_AppExpectaionList = new ArrayList<Textbox>();
	
	private String info="";
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow=null;
	Row productColRow=null;
	Row summaryRow=null; //14 Oct 09
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 2.1 2010/07/07"; //07 Jul 10 11.31 AM
	String versionNo="v 3.1.3 2011/01/05"; //05 Jan 11 03.06 PM
	String locatorFromName="";//05 Aug 09
	int M_Movement_ID=0; // 01 Sep 09
	private HashMap summaryMap=new HashMap(); //14 Oct 09
	//04 Nov 09
	private Label fromDateLabel = new Label();
	private WDateEditor fromDateField = new WDateEditor();
	private Label toDateLabel = new Label();
	private WDateEditor toDateField = new WDateEditor();
	Checkbox dateRangecb = new Checkbox();
	//KeyNamePair[] storeKeyNamePair ;
	
	Grid summaryLayout = GridFactory.newGridLayout(); //03 Nov 09
	Rows summaryRows = summaryLayout.newRows();//03 Nov 09
	private Listbox locatorField1 = new Listbox();//05 Nov 09
	
	HashSet productIDList =new HashSet();
	HashSet attibuteSetInstanceIDList =new HashSet();
	
	private HashMap productNameMap=new HashMap(); 
	private HashMap attributesetInsDescMap=new HashMap(); 
	private HashMap avlQtyMap=new HashMap();
	HashMap saveList =new HashMap();
	
	BigDecimal TotalCandlingQty=Env.ZERO;
	BigDecimal TotalCrackedQty=Env.ZERO;
	BigDecimal TotalDamagedQty=Env.ZERO;
	BigDecimal TotalMovementQty=Env.ZERO;
	BigDecimal TotalQty=Env.ZERO;
	

	int mInventoryForCandlingId=0;
	int mInventoryForCrackedId=0;
	int mInventoryForDamagedId=0;
	
	int m_internalUse_locator_id=0;
	String m_internalUse_locator_name="";
	
	public WEggMovement2()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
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


	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		dateLabel.setText("MovementDate");
		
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

		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		Hbox hbox1=new Hbox();
		Label dateRange=new Label("SetterDateRange:");
		fromDateLabel.setText("From");
		toDateLabel.setText("To");
		row1.appendCellChild(dateRange.rightAlign(),1);
		
		hbox1.appendChild(dateRangecb);
		hbox1.appendChild(fromDateLabel.rightAlign());
		hbox1.appendChild(fromDateField.getComponent());
		hbox1.appendChild(toDateLabel.rightAlign());
		hbox1.appendChild(toDateField.getComponent());
		row1.appendCellChild(hbox1,2);

		row1 = rows.newRow();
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
		
		//05 Nov 09
		Label locatorToLabel=new Label("ToLocator:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorToLabel.rightAlign(),1);
		row1.appendCellChild(locatorField1,2);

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
		dateLabel.setText("MovementDate");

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
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		Hbox hbox1=new Hbox();
		Label dateRange=new Label("SetterDateRange:");
		fromDateLabel.setText("From");
		toDateLabel.setText("To");
		row1.appendCellChild(dateRange.rightAlign(),1);
		hbox1.appendChild(dateRangecb);
		hbox1.appendChild(fromDateLabel.rightAlign());
		hbox1.appendChild(fromDateField.getComponent());
		hbox1.appendChild(toDateLabel.rightAlign());
		hbox1.appendChild(toDateField.getComponent());
		row1.appendCellChild(hbox1,2);

		row1 = rows.newRow();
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
		
		//05 Nov 09
		Label locatorToLabel=new Label("ToLocator:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorToLabel.rightAlign(),1);
		row1.appendCellChild(locatorField1,2);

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
		dateLabel.setText("MovementDate");
		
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
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		Hbox hbox1=new Hbox();
		Label dateRange=new Label("SetterDateRange:");
		fromDateLabel.setText("From");
		toDateLabel.setText("To");
		row1.appendCellChild(dateRange.rightAlign(),1);
		hbox1.appendChild(dateRangecb);
		hbox1.appendChild(fromDateLabel.rightAlign());
		hbox1.appendChild(fromDateField.getComponent());
		hbox1.appendChild(toDateLabel.rightAlign());
		hbox1.appendChild(toDateField.getComponent());
		row1.appendCellChild(hbox1,2);

		row1 = rows.newRow();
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
		
		//05 Nov 09
		Label locatorToLabel=new Label("ToLocator:");
		locatorField1.removeAllItems();
		locatorField1.setRows(1);
		locatorField1.setMold("select");
		locatorField1.setName("locatorTo");
		row1.appendCellChild(locatorToLabel.rightAlign(),1);
		row1.appendCellChild(locatorField1,2);
		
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
					"WHERE  M_Warehouse_ID="+wareHouseId +" "
					+"  AND value like '%-Setter%'"
					+" ORDER BY Value";	//17 June 09
					
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators1(String qryExtn)
	{
		System.out.println("qryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtnqryExtn:"+qryExtn);
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE "+qryExtn
					+" ORDER BY Value";	//17 June 09
			;
		System.out.println("getLocators1 sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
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

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		System.out.println("createMainPanel()");
		log.config(": " + m_product);
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_CandlingQtyList.clear();
		m_CrackedQtyList.clear();
		m_DamagedQtyList.clear();
		m_AppExpectaionList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		
		productIDList.clear();// 20 June 09
		attibuteSetInstanceIDList.clear();// 20 June 09
		
		//02 Feb 10
		 productNameMap.clear();
		 attributesetInsDescMap.clear();
		 avlQtyMap.clear();
		 saveList.clear();
		
		 TotalCandlingQty=Env.ZERO;
		 TotalCrackedQty=Env.ZERO;
		 TotalDamagedQty=Env.ZERO;
		 TotalMovementQty=Env.ZERO;
		
		 mInventoryForCandlingId=0;
		 mInventoryForCrackedId=0;
		 mInventoryForDamagedId=0;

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

		productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		
		TreeMap product_hm=new TreeMap();
		TreeMap transactionInfoForInventoryIn_hm=getTransactionInfoForInventoryIn();
		TreeMap transactionInfoForInventoryOut_hm=getTransactionInfoForInventoryOut();

		Set entries1 = transactionInfoForInventoryIn_hm.entrySet();
	    Iterator it1 = entries1.iterator();
	    while (it1.hasNext()) 
	    {
	      Map.Entry entry1 = (Map.Entry) it1.next();
	      String key1=(String)entry1.getKey();
	      System.out.println(entry1.getKey() + "-->" + entry1.getValue());
	      TreeMap dateMap=(TreeMap)entry1.getValue();
	      Set entries2 = dateMap.entrySet();
		  Iterator it2 = entries2.iterator();
		 
		  int diff=0;
		  String invoutqty="0";
		  int invoutQty=0;
		  int counter=0;
		  while (it2.hasNext()) 
		  {
			 //For the firstTime invOutQty is from Collection
		     if(counter==0)
		     {	 
			     if(transactionInfoForInventoryOut_hm.containsKey(key1))
			     {
			    	 invoutqty=(String)transactionInfoForInventoryOut_hm.get(key1);
			    	 invoutQty=Integer.parseInt(invoutqty);
			    	 //As outQty is negative,making it positive for sake of calculation
			    	 invoutQty=Math.abs(invoutQty );
			     }
		     }
		     counter++;
		     Map.Entry entry2 = (Map.Entry) it2.next();
		     
		    Timestamp key2=(Timestamp)entry2.getKey();
		    Timestamp movementDate=key2;
		    
		     System.out.println(entry2.getKey() + "-->" + entry2.getValue());
		     Vector v=(Vector)entry2.getValue();
		     String movementqty=(String)v.get(0);
		     int movementQty=Integer.parseInt(movementqty);
		     System.out.println("invoutQty::"+invoutQty+"movementQty::"+movementQty+"diff::"+diff);
		     diff=invoutQty-movementQty;
		     System.out.println("diff::"+diff);
		     if(diff>0)
		     {
		    	 // //in case of 4-1=3 left for crossing
		    	 invoutQty=diff;
		    	 v.set(1,""+diff);
		    	 v.set(2,"Y");
		     }
		     else  if(diff<0)
		     {
		    	//in case of 4-25=-21 (21 product is avl)
		    	 invoutQty=0;
		    	 v.set(1,""+Math.abs(diff));
		     }
		     else if(diff==0)
		     {
		    	 //in case of 4-4=0 left for crossing
		    	 invoutQty=0;
		    	 v.set(1,""+Math.abs(diff));
		    	 v.set(2,"Y");
		     }
		  }
	    }
	    
	    System.out.println("transactionInfoForInventoryIn_hm::::"+transactionInfoForInventoryIn_hm);
	    
		//Make the display collection
	    TreeMap tm=new TreeMap();
	    ArrayList al=new ArrayList();
	    entries1 = transactionInfoForInventoryIn_hm.entrySet();
	    it1 = entries1.iterator();
	    while (it1.hasNext()) 
	    {
	      Map.Entry entry1 = (Map.Entry) it1.next();
	      String key1=(String)entry1.getKey();
	        String proId_str="",attribtstInsId_str="";
			StringTokenizer st = new StringTokenizer(key1,"-");
			int count=0;
			String nextToken="";
			while(st.hasMoreTokens()) 
			{
				nextToken = st.nextToken();
				if(count==0)
				{
					proId_str=nextToken;
				}
				if(count==1)
				{
					attribtstInsId_str=nextToken;
				}
				count++;
			}
	      System.out.println(entry1.getKey() + "-->" + entry1.getValue());
	      TreeMap dateMap=(TreeMap)entry1.getValue();
	      Set entries2 = dateMap.entrySet();
		  Iterator it2 = entries2.iterator();
		  while (it2.hasNext()) 
		  {
		     Map.Entry entry2 = (Map.Entry) it2.next();
		    Timestamp key2=(Timestamp)entry2.getKey();
		    Timestamp movementDate=key2;

		     System.out.println(entry2.getKey() + "-->" + entry2.getValue());
		     Vector v=(Vector)entry2.getValue();
		     String movementqty=(String)v.get(0);
		     String diffqty=(String)v.get(1);
		     String isIgnore=(String)v.get(2);
		     if(isIgnore.equals("N"))
		     {	 
				if(tm.containsKey(movementDate))
				{
					System.out.println("hm contains key");
					al=(ArrayList)tm.get(movementDate);
				}
				else
				{
					System.out.println("hm not contains key");
					al=new ArrayList();
				}
				Vector v1=new Vector();
				v1.add(0, proId_str);
				v1.add(1, attribtstInsId_str);
				v1.add(2, diffqty);
				al.add(v1);
				tm.put(movementDate, al);
		     }
		  }
	    }
	    System.out.println("tm::::"+tm);
	    //Starting display from collection
		Timestamp fromDateTrx = (Timestamp)fromDateField.getValue();
		Timestamp toDateTrx = (Timestamp)toDateField.getValue();
		String dateQueryExt="";
		if(tm !=null & tm.size()>0)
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
				productColRow.appendCellChild(t,1);
				t.setStyle("font-weight: bold;color:#666699");
				t=new Label("AppExp");
				productColRow.appendCellChild(t,1);
				t.setStyle("font-weight: bold;color:#666699");
				t=new Label("MoveQty");
				productColRow.appendCellChild(t,1);
				t.setStyle("font-weight: bold;color:#666699");
				t=new Label("Candling");
				productColRow.appendCellChild(t,1);
				t.setStyle("font-weight: bold;color:#666699");
				//t=new Label("Cracked");
				//productColRow.appendChild(t);
				//t=new Label("Damaged");
				//productColRow.appendChild(t);
		
				grpSelectProd.appendChild(productListPanel);
				productListPanel.setStyle("height:180px; width:100%; overflow:auto");
				productListPanel.appendChild(productLayout);

				Set entries3 = tm.entrySet();
				Iterator it3 = entries3.iterator();
				while (it3.hasNext()) 
				{
					Map.Entry entry3 = (Map.Entry) it3.next();
					Timestamp key3=(Timestamp)entry3.getKey();
					Timestamp movementDate=key3;
				
					boolean isDateValid=false;
					if(dateRangecb.isChecked())
					{
						isDateValid=isDateValid (fromDateTrx,toDateTrx,movementDate);
						//System.out.println("isDateValid::"+isDateValid);
					}
					else
					{
						isDateValid=true;	
					}
					if(isDateValid)
					{	
						productRow =productRows.newRow();
						String movementDate_str=""+movementDate;
						movementDate_str=movementDate_str.substring(0,10);
						Label datelabel1 = new Label(movementDate_str);
						productRow.appendChild(datelabel1);
					
						System.out.println(entry3.getKey() + "-->" + entry3.getValue());
						ArrayList al1=(ArrayList)entry3.getValue();
						for (int i = 0; i < al1.size(); i++)
						{
							Vector productLine1=(Vector)al1.get(i);
							addProductLine1(productLine1);
						}
					}
				}
				//04 Nov 09
				summaryRow =summaryRows.newRow();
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
		 }//if(tm !=null & tm.size()>0) end
	}	//	addProductLines


	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
//		"SELECT"+ 
//		//-- Product
//		" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
//		//--  Locator
//		" s.M_Locator_ID, "+// 4
//		//-- Storage
//		" (coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable,"+ //5  19 Nov 09
//		//-- Instance
//		" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
//		" FROM M_Storage s"+
//		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
//		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
//		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
//		//get data by organization and location
//		" WHERE " +
//		"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
//		//get filter by product category Bird
//		 " and p.M_Product_ID in"+ 
//		"("+
//		" select m_product_id from m_product p,m_product_category pc"+ 
//		" where "+
//		" p.m_product_category_id =pc.m_product_category_id and"+ 
//		//1 feb
//		" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Egg' and ad_client_id="+AD_Client_ID+" )"+
//		" )" +
//		// quantity can not be zero
//		 " AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
		//07 July 10		
		"SELECT"+ 
		" s.M_Product_ID,max(p.Value),max(p.Name),"+ //1.2.3
		" sum(coalesce( s.qtyonhand ,0)) AS avlQty , "+ //4
		" sum (s.qtyonhand) as qtyonhand, "+ //5
		//-- Instance
		" s.M_AttributeSetInstance_ID,asi.description"+ //6,7
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get filter by product category Egg
		" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000059) "+ //Egg
		//get data by organization and location
		" WHERE " +
		" s.AD_Org_ID="+AD_Org_ID+" " +
		" AND s.M_Locator_ID="+M_Locator_ID+" " +
		" AND s.AD_Client_ID="+AD_Client_ID+"" +
		" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description"+
		// quantity can not be zero
		" having sum(coalesce(  s.qtyonhand ,0)) > 0 " +
		" order by " +
		" max (p.Value),split_part(asi.description,'_',1),split_part(asi.description,'_',3)," + // prd_id,flockid,EggGrade
		" sum(coalesce(s.qtyonhand ,0)) ," + //qty 
		" to_date(split_part(asi.description,'_',8),'yyyy-mm-dd')  "+ //grading date
		"");

		System.out.println("Hacher movement sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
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
//					line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
//					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
//					line.add(rs.getString(6));      //=================line4[attrib set from id]
//					data.add(line);
//					count++;
//					
//					int productId=rs.getInt(1);
//					String attributesetInstanceFromId=rs.getString(6);
//
//					productIDList.add(""+productId);
//					attibuteSetInstanceIDList.add(""+attributesetInstanceFromId);
//					
//					String prodName=rs.getString(2);
//					String attributesetInstanceFrom=rs.getString(8);
//					if(!productNameMap.containsKey(prodName))
//					{
//						productNameMap.put(""+productId, prodName);
//					}
//					if(!attributesetInsDescMap.containsKey(attributesetInstanceFrom))
//					{
//						attributesetInsDescMap.put(""+attributesetInstanceFromId, attributesetInstanceFrom);
//					}
//					if(!avlQtyMap.containsKey(productId+"-"+attributesetInstanceFromId))
//					{
//						avlQtyMap.put(productId+"-"+attributesetInstanceFromId, rs.getString(5));
//					}
					//////////
					line.add(rs.getString(7));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(4));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					data.add(line);
					count++;
					
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(6);

					productIDList.add(""+productId);
					attibuteSetInstanceIDList.add(""+attributesetInstanceFromId);
					
					String prodName=rs.getString(2);
					String attributesetInstanceFrom=rs.getString(7);
					if(!productNameMap.containsKey(prodName))
					{
						productNameMap.put(""+productId, prodName);
					}
					//if(!attributesetInsDescMap.containsKey(attributesetInstanceFrom))
					if(!attributesetInsDescMap.containsKey(""+attributesetInstanceFromId)) // 07 July 10
					{
						attributesetInsDescMap.put(""+attributesetInstanceFromId, attributesetInstanceFrom);
					}
					if(!avlQtyMap.containsKey(productId+"-"+attributesetInstanceFromId))
					{
						avlQtyMap.put(productId+"-"+attributesetInstanceFromId, rs.getString(4));
					}
					//24 Jan 11 blocked
//					if(count==100)
//						break;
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
	private void addProductLine1 (Vector productLine)
	{
		int productId=0;
		String attributesetInstanceFrom="";
		String availableQty="";
		String attributesetInstanceFromId="";
		String movDate="";
		
		String productId_str=(String)productLine.get(0);
		attributesetInstanceFromId=(String)productLine.get(1);
		availableQty=(String)productLine.get(2);
		
		attributesetInstanceFrom=(String)attributesetInsDescMap.get(attributesetInstanceFromId);
		
		productId=Integer.parseInt(productId_str);
		MProduct product = new MProduct(Env.getCtx(),productId,null);

		 if (product == null)
			return;
		addDisplay1 (product,attributesetInstanceFrom,attributesetInstanceFromId,availableQty);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay1 (MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty)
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
		
		String tooltiptext="";

		//add product Name
		Label label = new Label(product.getValue());
		label.setTooltiptext(productName);
		productRow.appendCellChild(label,1);
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		//labelAttributesetInstanceFrom.setWidth("20px");
		labelAttributesetInstanceFrom.setTooltiptext(attributesetInstanceFromId);
		
		productRow.appendCellChild(labelAttributesetInstanceFrom,4);
		m_attributesetInsFromList.add(attributesetInstanceFromId);
		// add avl Qty
		//Label labelAvailableQty= new Label (availableQty);
		//07 July 10
		BigDecimal value = Env.ZERO;
		value=new BigDecimal(availableQty);
		value = value.setScale(0, RoundingMode.UNNECESSARY);
		Label labelAvailableQty= new Label (""+value); // 09 May 10
		productRow.appendCellChild(labelAvailableQty,1);
		m_AvlQtyList.add(availableQty);

		//add AppExpectaion 
		Textbox appExpectaion = new Textbox();
		appExpectaion.setValue("0");
		appExpectaion.setWidth("60px");
		appExpectaion.setEnabled(selected);
		productRow.appendCellChild(appExpectaion,1);
		m_AppExpectaionList.add(appExpectaion);

		//add mov qty 
		Textbox movQty = new Textbox();
		movQty.setValue("0");
		movQty.setWidth("60px");
		movQty.setEnabled(selected);
		productRow.appendCellChild(movQty,1);
		m_MovQtyList.add(movQty);
		//add candling qty 
		Textbox candlingQty = new Textbox();
		candlingQty.setValue("0");
		candlingQty.setWidth("60px");
		
		if(locatorFromName.contains("-EggStore"))
		{
			candlingQty.setEnabled(false);
		}
		else
		{
			candlingQty.setEnabled(selected);	
		}
		productRow.appendCellChild(candlingQty,1);
		m_CandlingQtyList.add(candlingQty);
		/*
		//add cracked qty
		Textbox crackedQty = new Textbox();
		crackedQty.setValue("0");
		crackedQty.setWidth("40px");
		crackedQty.setEnabled(selected);
		productRow.appendChild(crackedQty);
		m_CrackedQtyList.add(crackedQty);
		
		
		//add damaged qty
		Textbox damagedQty = new Textbox();
		damagedQty.setValue("0");
		damagedQty.setWidth("40px");
		damagedQty.setEnabled(selected);
		productRow.appendChild(damagedQty);
		m_DamagedQtyList.add(damagedQty);
		*/
		//14 Oct 09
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
			Object locatorFieldName =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				locatorFieldName=locatorFieldKeyNamePair.getName();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();

				String locatorToName="";
				if(locatorFieldName!=null)
				{
					locatorFromName=(String)locatorFieldName;
					//if(locatorFromName.contains("-EggStore")) // 05 Aug 09
					if(locatorFromName !=null && !locatorFromName.equals("") && locatorFromName.contains("-EggStore"))
					{
						locatorToName="-Setter";
					}
					if(locatorFromName !=null && !locatorFromName.equals("") && locatorFromName.contains("-Setter"))
					{
						locatorToName="-Hatcher";
					}
				}
				
				String qryExtn=" M_Warehouse_ID="+ad_warehouse_id +" AND value like '%"+locatorToName+"%'";
				if(locatorToName==null || locatorToName.equals("") || locatorToName.equals("null"))
				{
					locatorField1.removeAllItems();	
				}
				else
				{
					KeyNamePair[] keyNamePair =getLocators1(""+qryExtn);
					locatorField1.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField1.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					locatorField1.renderAll();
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
					FDialog.error(m_WindowNo, form, "FillMandatory", "select To locator in which u want to move eggs");
					isEntered=false;// 29 July 09
					return;
				}

				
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

				//04 June 09
				String givenMovementList_msg="<b><font size=1>Confirm Hatcher Movement Qty.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr BGCOLOR='#C0C0C0'>" +
								"<td><font size=1>MovementQty</font></td>" +
								"<td><font size=1>CandlingQty</font></td>" +
								"<td><font size=1>CrackedQty</font></td>" +
								"<td><font size=1>DamagedQty</font></td>" +
							"</tr>";

				//BigDecimal TotalQty=Env.ZERO; //19 Dec 10 blocked
				
				TotalCandlingQty=Env.ZERO;
				TotalCrackedQty=Env.ZERO;
				TotalDamagedQty=Env.ZERO;
				TotalMovementQty=Env.ZERO;
				TotalQty=Env.ZERO;
				
				String productName="";
				MProduct product1=null; 
				saveList=new HashMap();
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
						 
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

						MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
						String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						BigDecimal appExpectaion = new BigDecimal(((Textbox)m_AppExpectaionList.get(i)).getValue());
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr><td colspan=4>" +
									"<table>" +
										"<tr>" +
											"<td BGCOLOR='#87AFC7'><font size=-2>ProdName:<br>"+productName+"</font></td>" +
											"<td BGCOLOR='#FFFF00' colspan=2><font size=-2>Attrib:<br>"+mAttributeSetInstanceFromDesc+"</font></td>" +
											"<td BGCOLOR='#4E9258'><font size=-2>Qty:<br>"+m_AvlQty+"</font></td>" +
											"<td BGCOLOR='#33ccff'><font size=-2>Loc:<br>"+locatorFieldName1+"</font></td>" +
										"</tr>" +
										"</table>" +
									"</td></tr>";

						BigDecimal candlingQty = Env.ZERO; // 05 Aug 09
						try
						{
							candlingQty = new BigDecimal(((Textbox)m_CandlingQtyList.get(i)).getValue());
							//06 Sep 09
							if(!isIntegerValue(candlingQty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct candling Qty.");
								return;
							}
							if(candlingQty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Candling Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
						}
						catch(Exception e1)
						{
							//NumberFormatException
							System.out.println("Exception:"+e1.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct candlingQty Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
						TotalCandlingQty=TotalCandlingQty.add(candlingQty);
						
						BigDecimal crackedQty = Env.ZERO; // 05 Aug 09
						/*
						try
						{
							crackedQty = new BigDecimal(((Textbox)m_CrackedQtyList.get(i)).getValue());
							//06 Sep 09
							if(!isIntegerValue(crackedQty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Cracked Qty.");
								return;
							}
							if(crackedQty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Cracked Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
						}
						catch(Exception e2)
						{
							//NumberFormatException
							System.out.println("Exception:"+e2.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct crackedQty Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
						TotalCrackedQty=TotalCrackedQty.add(crackedQty);
						*/
						BigDecimal damagedQty = Env.ZERO; // 05 Aug 09
						/*
						try
						{
							damagedQty = new BigDecimal(((Textbox)m_DamagedQtyList.get(i)).getValue());
							//06 Sep 09
							if(!isIntegerValue(damagedQty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Damaged Qty.");
								return;
							}
							if(damagedQty.compareTo(Env.ZERO)<0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Damaged Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
						}
						catch(Exception e3)
						{
							//NumberFormatException
							System.out.println("Exception:"+e3.getMessage());
							FDialog.error(m_WindowNo, this, "Error", "Give correct damagedQty Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}
						TotalDamagedQty=TotalDamagedQty.add(damagedQty);
						*/
						BigDecimal movementQty = Env.ZERO; //// 05 Aug 09
						try
						{
							movementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
							//06 Sep 09
							if(!isIntegerValue(movementQty))
							{
								FDialog.error(m_WindowNo, form, "Error", "Please enter Correct movement Qty.");
								return;
							}
							if(movementQty.compareTo(Env.ZERO)<1)
							{
								FDialog.error(m_WindowNo, form, "Error", "Movement Qty must be greater than or equl Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
						}
						catch(Exception e4)
						{
							//NumberFormatException
							System.out.println("Exception:"+e4.getMessage());
							FDialog.error(m_WindowNo, form, "Error", "Give correct movementQty Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
							isEntered=false;// 29 July 09
							return;
						}

						TotalMovementQty=TotalMovementQty.add(movementQty);
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+movementQty+"</font></td>" +
									"<td><font size=-2>"+candlingQty+"</font></td>" +
									//"<td><font size=-2>"+crackedQty+"</font></td>" +
									//"<td><font size=-2>"+damagedQty+"</font></td>" +
								"</tr>";
						
						TotalQty=TotalQty.add(candlingQty);
						TotalQty=TotalQty.add(crackedQty);
						TotalQty=TotalQty.add(damagedQty);
						TotalQty=TotalQty.add(movementQty);
						
						//if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
						if(TotalQty.compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "(movement qty +candling qty + cracked qty +damaged qty ) must be less than or equal to avlQty "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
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
						//Making the saveList
						String key=M_Product_ID1+"-"+m_attributesetInsFromId;
						BigDecimal  movementQty_hm=Env.ZERO,candlingQty_hm=Env.ZERO,damagedQty_hm=Env.ZERO,crackedQty_hm=Env.ZERO,appExp_hm=Env.ZERO;
						BigDecimal totalMovementQty=Env.ZERO,totalCandlingQty=Env.ZERO,totalDamagedQty=Env.ZERO,totalCrackedQty=Env.ZERO;
						Vector v=new Vector();
						if(saveList.containsKey(key))
						{
							System.out.println("saveList contains key ");
							v=(Vector)saveList.get(key);
							if(v !=null)
							{
								movementQty_hm=(BigDecimal)v.get(0);
								totalMovementQty=movementQty.add(movementQty_hm);
								
								candlingQty_hm=(BigDecimal)v.get(1);
								totalCandlingQty=candlingQty.add(candlingQty_hm);

								damagedQty_hm=(BigDecimal)v.get(2);
								totalDamagedQty=damagedQty.add(damagedQty_hm);

								crackedQty_hm=(BigDecimal)v.get(3);
								totalCrackedQty=crackedQty.add(crackedQty_hm);

								v.set(0, totalMovementQty);
								v.set(1, totalCandlingQty);
								v.set(2, totalDamagedQty);
								v.set(3, totalCrackedQty);
								v.set(4, appExpectaion);
							}
						}
						else
						{
							v=new Vector();
							v.add(0, movementQty);
							v.add(1, candlingQty);
							v.add(2, damagedQty);
							v.add(3, crackedQty);
							v.add(4, appExpectaion);
						}
						saveList.put(key, v);
					}
				}	
				//System.out.println("===================saveList=============="+saveList);
				//if no row selected		
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered=false;// 29 July 09
					return;
				}
				givenMovementList_msg=givenMovementList_msg+"" +
				"<tr BGCOLOR='#009933'>" +
					"<td><font size=-2>TotalMovementQty</font></td>" +
					"<td><font size=-2>TotalCandlingQty</font></td>" +
					//"<td><font size=-2>TotalCrackedQty</font></td>" +
					//"<td><font size=-2>TotalDamagedQty</font></td>" +
				"</tr>";
				
				givenMovementList_msg=givenMovementList_msg+"" +
				"<tr>" +
				"<td><font size=-2>"+TotalMovementQty+"</font></td>" +
				"<td><font size=-2>"+TotalCandlingQty+"</font></td>" +
				//"<td><font size=-2>"+TotalCrackedQty+"</font></td>" +
				//"<td><font size=-2>"+TotalDamagedQty+"</font></td>" +
			    "</tr>";
				 
				 BigDecimal Total_egg=Env.ZERO;
				 Total_egg=Total_egg.add(TotalMovementQty);
				 Total_egg=Total_egg.add(TotalCandlingQty);
				 Total_egg=Total_egg.add(TotalCrackedQty);
				 Total_egg=Total_egg.add(TotalDamagedQty);
				 givenMovementList_msg=givenMovementList_msg+"" +
			 		"<tr>" +
			 			"<td ><font size=-2>GrantTotal:</font></td>" +
			 			"<td colspan=5><font size=-1><center>Egg:<b>"+Total_egg+"</center></b></font></td>" +
			 		"</tr>" +
			 		"";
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
											cmd_save();

											
											//cmd_save();
											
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
			System.out.println("=============ELSE======================");
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();//29 Dec 10 blocked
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
				Textbox candlingQty = (Textbox)m_CandlingQtyList.get(i);
				if(locatorFromName !=null && !locatorFromName.equals("") && locatorFromName.contains("-EggStore"))
				{
					candlingQty.setEnabled(false);
				}
				else
				{
					candlingQty.setEnabled(selected);	
				}
				//Textbox crackedQty = (Textbox)m_CrackedQtyList.get(i);
				//crackedQty.setEnabled(selected);
				//Textbox damagedQty = (Textbox)m_DamagedQtyList.get(i);
				//damagedQty.setEnabled(selected);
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
		//save_Move();
		save_Move1();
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
			boolean isInventoryCreatedForCandling=false;
			boolean isInventoryCreatedForCracked=false;
			boolean isInventoryCreatedForDamaged=false;
			
			BigDecimal TotalQty=Env.ZERO;
			
			String productName="";
			MProduct product1=null; 

			//start saving
			MInventory mInventoryForCandling=null;
			MInventory mInventoryForCracked=null;
			MInventory mInventoryForDamaged=null;
			
			//System.out.println("===================saveList=============="+saveList);
			//Getting data from saveList
			if(saveList !=null && saveList.size()>0)
			{	
				Set entries = saveList.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      String key1=(String)entry.getKey();
			      //System.out.println("===================key1=============="+key1);
			      String proId_str="",attribtstInsId_str="";
				  StringTokenizer st = new StringTokenizer(key1,"-");
				  int count=0;
					String nextToken="";
					while(st.hasMoreTokens()) 
					{
						nextToken = st.nextToken();
						if(count==0)
						{
							proId_str=nextToken;
						}
						if(count==1)
						{
							attribtstInsId_str=nextToken;
						}
						count++;
					}
				   int M_AttributeSetInstanceTo_ID=0;
				   int M_Product_ID=0;
				   
				   M_AttributeSetInstance_ID=Integer.parseInt(attribtstInsId_str);
				   M_AttributeSetInstanceTo_ID=M_AttributeSetInstance_ID;
				   M_Product_ID=Integer.parseInt(proId_str);

				   Vector v=new Vector();
			       v=(Vector)entry.getValue();
			       //System.out.println("===================Value=============="+v);
				   BigDecimal  movementQty_hm=Env.ZERO,candlingQty_hm=Env.ZERO,damagedQty_hm=Env.ZERO,crackedQty_hm=Env.ZERO,appExp_hm=Env.ZERO;

					movementQty_hm=(BigDecimal)v.get(0);
					candlingQty_hm=(BigDecimal)v.get(1);
					damagedQty_hm=(BigDecimal)v.get(2);
					crackedQty_hm=(BigDecimal)v.get(3);
					appExp_hm=(BigDecimal)v.get(4);
					
					//System.out.println("=movementQty_hm"+movementQty_hm+"candlingQty_hm::"+candlingQty_hm+"damagedQty_hm::"+damagedQty_hm+"crackedQty_hm:"+crackedQty_hm+"appExp_hm:"+appExp_hm);
					BigDecimal m_AvlQty=Env.ZERO;
					if(avlQtyMap.containsKey(key1))
					{
						m_AvlQty=new BigDecimal ((String)avlQtyMap.get(key1));
					}
					
					if(isSetter(M_LocatorTo_ID))
					{
						M_AttributeSetInstanceTo_ID=getAttributeSetInstanceID( M_AttributeSetInstance_ID,M_Product_ID,M_Locator_ID,""+appExp_hm);
					}
					
					String description="";
					int C_DocType_ID=0;

					//System.out.println("TotalMovementQty::"+TotalMovementQty+"TotalCandlingQty::"+TotalCandlingQty+"TotalCrackedQty::"+TotalCrackedQty+"TotalDamagedQty::"+TotalDamagedQty);
					if(TotalMovementQty.compareTo(Env.ZERO)==1 && !isMovementCreated)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, null);
						description="EggMovement:"+now+"[From:"+locatorName_from+" To:"+locatorFieldName1+"]";
						mMovement.setDescription(description);
						C_DocType_ID=1000022;//Material Movement 26 July 09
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
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
						}
						isMovementCreated=true;
						info=info+"MovementRef:   "+mMovement.getDocumentNo()+"="+description+"\n"; // 04 Nov 09
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					MMovementLine mMovementLine=null;
					
					if(movementQty_hm.compareTo(Env.ZERO)==1)
					{	
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(movementQty_hm);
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
					BigDecimal QtyInternalUse=Env.ZERO;
					//internal use code start
					if(TotalCandlingQty.compareTo(Env.ZERO)==1 && !isInventoryCreatedForCandling)
					{
						mInventoryForCandling=new MInventory(Env.getCtx(), 0, null);
						if(mMovement !=null)
						{
							description="Candling   Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
						}
						else
						{
							description="Candling   Internal use-"+now;
						}
						
						mInventoryForCandling.setDescription(description);
						//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG- 09 July 09
						C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
						mInventoryForCandling.setC_DocType_ID(C_DocType_ID);
						mInventoryForCandling.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForCandling.setApprovalAmt(Env.ZERO);
						mInventoryForCandling.setAD_Org_ID(AD_Org_ID);
						mInventoryForCandling.setMovementDate(DateTrx);//added 12 jan
						
						boolean isSaveInternalUse_Inventory=mInventoryForCandling.save();
						if(!isSaveInternalUse_Inventory)
						{
							System.out.println("InternalUse (Candling)Inventory not saved");
						}
						isInventoryCreatedForCandling=true;
						mInventoryForCandlingId=mInventoryForCandling.get_ID();
						info=info+"Candling InternalUse Doc No : "+mInventoryForCandling.getDocumentNo()+"\n";
					}
					
					MInventoryLine mInventoryLine=null;
					int C_Charge_ID=0;
					boolean isSaveInternalUse_InventoryLine=false;
					String InventoryType="C";
					
					//candling qty
					QtyInternalUse=candlingQty_hm;
					//System.out.println("TotalCandlingQty::"+TotalCandlingQty+"===QtyInternalUse candlingQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));
					if(QtyInternalUse.compareTo(Env.ZERO)==1)
					{	
						description="Candling ";
						if(mMovementLine_LineNo!=0)
						{
							description=description+"[movementLineRef:"+mMovementLine.getLine()+"]";
						}
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine=new MInventoryLine(mInventoryForCandling,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
	
						C_Charge_ID=1000095; // C_Charge_ID for Candling
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						mInventoryLine.setQtyInternalUse(QtyInternalUse);
						InventoryType="C";  //INVENTORYTYPE_ChargeAccount
						mInventoryLine.setInventoryType(InventoryType);
						mInventoryLine.setDescription(description);
						mInventoryLine.setAD_Org_ID(AD_Org_ID);
						isSaveInternalUse_InventoryLine=mInventoryLine.save();
						if(!isSaveInternalUse_InventoryLine)
						{
							System.out.println("InternalUse(Candling) InventoryLine not saved");
						}
					}
	
					if(TotalCrackedQty.compareTo(Env.ZERO)==1 && !isInventoryCreatedForCracked)
					{
						mInventoryForCracked=new MInventory(Env.getCtx(), 0, null);
						if(mMovement !=null)
						{
							description="Cracked   Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
						}
						else
						{
							description="Cracked   Internal use-"+now;
						}
						mInventoryForCracked.setDescription(description);
						//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG - 09 July 09
						C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
						mInventoryForCracked.setC_DocType_ID(C_DocType_ID);
						mInventoryForCracked.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForCracked.setApprovalAmt(Env.ZERO);
						mInventoryForCracked.setAD_Org_ID(AD_Org_ID);
						mInventoryForCracked.setMovementDate(DateTrx);//added 12 jan
						boolean isSaveInternalUse_Inventory=mInventoryForCracked.save();
						if(!isSaveInternalUse_Inventory)
						{
							System.out.println("InternalUse(Cracked) Inventory not saved");
						}
						isInventoryCreatedForCracked=true;
						mInventoryForCrackedId=mInventoryForCracked.get_ID();
						info=info+"Cracked InternalUse Doc No: "+mInventoryForCracked.getDocumentNo()+"\n";
					}
					
					//cracked qty
					QtyInternalUse=crackedQty_hm;
					if(QtyInternalUse.compareTo(Env.ZERO)==1)
					{	
						description="Cracked";
						if(mMovementLine_LineNo!=0)
						{
							description=description+" [movementLineRef:"+mMovementLine.getLine()+"]";
						}
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine=new MInventoryLine(mInventoryForCracked,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
						
						C_Charge_ID=1000096; //C_Charge_ID for Cracked
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						mInventoryLine.setQtyInternalUse(QtyInternalUse);
						InventoryType="C";  //INVENTORYTYPE_ChargeAccount
						mInventoryLine.setInventoryType(InventoryType);
						mInventoryLine.setDescription(description);
						mInventoryLine.setAD_Org_ID(AD_Org_ID);
						isSaveInternalUse_InventoryLine=mInventoryLine.save();
						if(!isSaveInternalUse_InventoryLine)
						{
							System.out.println("InternalUse(cracked) InventoryLine not saved");
						}
					}
	
					if(TotalDamagedQty.compareTo(Env.ZERO)==1 && !isInventoryCreatedForDamaged)
					{
						mInventoryForDamaged=new MInventory(Env.getCtx(), 0, null);
						if(mMovement !=null)
						{
							description="Damaged Internal use[MovementRef:"+mMovement.getDocumentNo()+"]-"+now;
						}
						else
						{
							description="Damaged Internal use-"+now;						
						}
						mInventoryForDamaged.setDescription(description);
						//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG - 09 July 09
						C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
						mInventoryForDamaged.setC_DocType_ID(C_DocType_ID);
						mInventoryForDamaged.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForDamaged.setApprovalAmt(Env.ZERO);
						mInventoryForDamaged.setAD_Org_ID(AD_Org_ID);
						mInventoryForDamaged.setMovementDate(DateTrx);//added 12 jan
						boolean isSaveInternalUse_Inventory=mInventoryForDamaged.save();
						if(!isSaveInternalUse_Inventory)
						{
							System.out.println("InternalUse Inventory not saved");
						}
						isInventoryCreatedForDamaged=true;
						mInventoryForDamagedId=mInventoryForDamaged.get_ID();
						info=info+"Damaged InternalUse Doc No: "+mInventoryForDamaged.getDocumentNo()+"\n";					
					}
	
					//damaged qty
					QtyInternalUse=damagedQty_hm;
					//System.out.println("QtyInternalUse damagedQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));				
					if(QtyInternalUse.compareTo(Env.ZERO)==1)
					{	
						description="Damaged";
						if(mMovementLine_LineNo!=0)
						{
							description=description+" [movementLineRef:"+mMovementLine.getLine()+"]";
						}
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine=new MInventoryLine(mInventoryForDamaged,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
						C_Charge_ID=1000097;//C_Charge_ID for damaged
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						mInventoryLine.setQtyInternalUse(QtyInternalUse);
						InventoryType="C";  //INVENTORYTYPE_ChargeAccount
						mInventoryLine.setInventoryType(InventoryType);
						mInventoryLine.setDescription(description);
						mInventoryLine.setAD_Org_ID(AD_Org_ID);
						isSaveInternalUse_InventoryLine=mInventoryLine.save();
						if(!isSaveInternalUse_InventoryLine)
						{
							System.out.println("InternalUse (damaged) InventoryLine not saved");
						}
					}
			    }
			}

			//start processes
			if(mMovement !=null)
			{	
				//01 Sep 09
				if(isLineCreated(M_Movement_ID))
				{	
					//System.out.println("run process 1 start");
					String status = mMovement.completeIt();
					mMovement.setDocStatus(status);
					mMovement.save();
					//System.out.println("run process 1 end\n\n\n\n\n\n======================================");
					isSave=true;
					if(status.equals("CO"))
					{
						info=info+"\nMovement Completed["+status+"]";
					}
					else
					{
						info=info+"\n <font color=red>Movement Not Completed["+status+"] </font>\n";
					}
				}
				else
				{
					info=info+"\n<font color=red>Error :Movement Not Saved</font>";
					//isSave=false;
				}
			}
			//System.out.println("run process 2 start");
			if(mInventoryForCandlingId >0)
			{	
				//System.out.println("run process 2 candling");
				//15 march 2009
				if(isInventoryLineCreated(mInventoryForCandlingId))
				{	
					String status = mInventoryForCandling.completeIt();
					mInventoryForCandling.setDocStatus(status);
					mInventoryForCandling.save();
					if(status.equals("CO"))
					{
						info=info+"\n InventoryForCandling Completed["+status+"]";
					}
					else
					{
						info=info+"\n <font color=red> InventoryForCandling Not Completed["+status+"] </font>\n";
					}
				}
				else
				{
					info=info+"\n<font color=red>Error :mInventoryForCandling Not Saved</font>";
				}
			}
			if(mInventoryForCrackedId >0)
			{	
				//System.out.println("run process 2 cracked");
				//15 march 2009
				if(isInventoryLineCreated(mInventoryForCrackedId))
				{
					String status = mInventoryForCracked.completeIt();
					mInventoryForCracked.setDocStatus(status);
					mInventoryForCracked.save();
					if(status.equals("CO"))
					{
						info=info+"\n InventoryForCracked  Completed["+status+"]";
					}
					else
					{
						info=info+"\n InventoryForCracked Not Completed["+status+"] \n";
					}
				}
				else
				{
					info=info+"\n<font color=red>Error :inventoryForCracked Not Saved</font>";
				}
			}
			if(mInventoryForDamagedId >0)
			{	
				//System.out.println("run process 2 damaged");
				//15 march 2009
				if(isInventoryLineCreated(mInventoryForDamagedId))
				{
					String status = mInventoryForDamaged.completeIt();
					mInventoryForDamaged.setDocStatus(status);
					mInventoryForDamaged.save();
					if(status.equals("CO"))
					{
						info=info+"\n InventoryForDamaged Completed["+status+"]";
					}
					else
					{
						info=info+"\n <font color=red> InventoryForDamaged Not Completed["+status+"]  </font>\n";
					}
				}
				else
				{
					info=info+"\n<font color=red>Error :inventoryForDamaged Not Saved</font>";
				}
			}
			//System.out.println("run process 2 end");
			isSave=true;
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
			
			
			
			String productName="";
			MProduct product1=null; 

			//start saving
			String batchNo="";			
			System.out.println("===================saveList=============="+saveList);
			//Getting data from saveList
			try
			{
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WEggMovement2.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());		      	
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
			 if(trx.isActive())
			 {
		     set_TrxName(trx.getTrxName());		 
			//
			if(saveList !=null && saveList.size()>0)
			{	
				Set entries = saveList.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      String key1=(String)entry.getKey();
			      System.out.println("===================key1=============="+key1);
			      String proId_str="",attribtstInsId_str="";
				  StringTokenizer st = new StringTokenizer(key1,"-");
				  int count=0;
					String nextToken="";
					while(st.hasMoreTokens()) 
					{
						nextToken = st.nextToken();
						if(count==0)
						{
							proId_str=nextToken;
						}
						if(count==1)
						{
							attribtstInsId_str=nextToken;
						}
						count++;
					}
				   int M_AttributeSetInstanceTo_ID=0;
				   int M_Product_ID=0;
				   
				   M_AttributeSetInstance_ID=Integer.parseInt(attribtstInsId_str);
				   M_AttributeSetInstanceTo_ID=M_AttributeSetInstance_ID;
				   M_Product_ID=Integer.parseInt(proId_str);

				   Vector v=new Vector();
			       v=(Vector)entry.getValue();
			       System.out.println("===================Value=============="+v);
				   BigDecimal  movementQty_hm=Env.ZERO,candlingQty_hm=Env.ZERO,damagedQty_hm=Env.ZERO,crackedQty_hm=Env.ZERO,appExp_hm=Env.ZERO;

					movementQty_hm=(BigDecimal)v.get(0);
					candlingQty_hm=(BigDecimal)v.get(1);
					damagedQty_hm=(BigDecimal)v.get(2);
					crackedQty_hm=(BigDecimal)v.get(3);
					appExp_hm=(BigDecimal)v.get(4);
					
					System.out.println("=movementQty_hm"+movementQty_hm+"candlingQty_hm::"+candlingQty_hm+"damagedQty_hm::"+damagedQty_hm+"crackedQty_hm:"+crackedQty_hm+"appExp_hm:"+appExp_hm);
					BigDecimal m_AvlQty=Env.ZERO;
					if(avlQtyMap.containsKey(key1))
					{
						m_AvlQty=new BigDecimal ((String)avlQtyMap.get(key1));
					}
					
					if(isSetter(M_LocatorTo_ID))
					{
						M_AttributeSetInstanceTo_ID=getAttributeSetInstanceID( M_AttributeSetInstance_ID,M_Product_ID,M_Locator_ID,""+appExp_hm);
					}
					
					batchNo=getBatchNo(M_Locator_ID,DateTrx,M_Product_ID,M_AttributeSetInstance_ID);
					
					String description="";
					int C_DocType_ID=0;

					//System.out.println("TotalMovementQty::"+TotalMovementQty+"TotalCandlingQty::"+TotalCandlingQty+"TotalCrackedQty::"+TotalCrackedQty+"TotalDamagedQty::"+TotalDamagedQty);
					if(TotalQty.compareTo(Env.ZERO)==1 && !isMovementCreated)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						description="EggMovement:"+now+"[From:"+locatorName_from+" To:"+locatorFieldName1+"]";
						mMovement.setDescription(description);
						C_DocType_ID=1000022;//Material Movement 26 July 09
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
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
						}
						isMovementCreated=true;
						info=info+"MovementRef:   "+mMovement.getDocumentNo()+"="+description+"\n"; // 04 Nov 09
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					MMovementLine mMovementLine=null;
					
					if(movementQty_hm.compareTo(Env.ZERO)==1)
					{	
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(movementQty_hm);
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
					BigDecimal QtyInternalUse=Env.ZERO;
					//internal use code start
					
					boolean isSaveInternalUse_InventoryLine=false;
					//candling qty
					QtyInternalUse=candlingQty_hm;
					//System.out.println("TotalCandlingQty::"+TotalCandlingQty+"===QtyInternalUse candlingQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));
					if(QtyInternalUse.compareTo(Env.ZERO)==1)
					{	
						mMovementLine=new MMovementLine(mMovement);
						description="CandlingInternalUse:[From:"+locatorName_from+" To:"+locatorFieldName1+"]"+"BatchNo:"+batchNo;
						mMovementLine.setDescription(description);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_LocatorTo_ID(m_internalUse_locator_id);
						//System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(QtyInternalUse);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
						}
					}
	
					//cracked qty
					QtyInternalUse=crackedQty_hm;
					if(QtyInternalUse.compareTo(Env.ZERO)==1)
					{	
						mMovementLine=null;
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						description="CrackedInternalUse:"+now+"[From:"+locatorName_from+" To:"+locatorFieldName1+"]"+"BatchNo:"+batchNo;
						mMovementLine.setDescription(description);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_LocatorTo_ID(m_internalUse_locator_id);
						//System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(QtyInternalUse);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
						}
					}
	
					//damaged qty
					QtyInternalUse=damagedQty_hm;
					//System.out.println("QtyInternalUse damagedQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));				
					if(QtyInternalUse.compareTo(Env.ZERO)==1)
					{	
						mMovementLine=null;
						mMovementLine=new MMovementLine(mMovement);
						description="DamagedInternalUse:"+now+"[From:"+locatorName_from+" To:"+locatorFieldName1+"]"+"BatchNo:"+batchNo;
						mMovementLine.setDescription(description);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						mMovementLine.setM_LocatorTo_ID(m_internalUse_locator_id);
						//System.out.println("M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						mMovementLine.setMovementQty(QtyInternalUse);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
						}
					}
					if(crackedQty_hm.compareTo(Env.ZERO)==1 || candlingQty_hm.compareTo(Env.ZERO)==1|| damagedQty_hm.compareTo(Env.ZERO)==1)//05 Jan 11
					{	
						//when giving internal use then there will also be an entry 
						 X_M_ChickProd_Unhatched x_M_ChickProd_Unhatched=new X_M_ChickProd_Unhatched(Env.getCtx(),0,get_TrxName());
						 x_M_ChickProd_Unhatched.setAD_Org_ID(AD_Org_ID);
						 x_M_ChickProd_Unhatched.setM_Movement_ID(M_Movement_ID);
						 x_M_ChickProd_Unhatched.setMovementDate(DateTrx); 
						 x_M_ChickProd_Unhatched.setM_Product_ID(M_Product_ID);
						 x_M_ChickProd_Unhatched.setM_AttributeSetInstance_ID(M_AttributeSetInstanceTo_ID);
						 x_M_ChickProd_Unhatched.setM_Locator_ID(M_Locator_ID);
						 x_M_ChickProd_Unhatched.setT_Qty(m_AvlQty);
						 
						 
						 x_M_ChickProd_Unhatched.setCrackedQty(crackedQty_hm);// 19 Dec 10
						 x_M_ChickProd_Unhatched.setCandlingQty(candlingQty_hm);// 19 Dec 10
						 x_M_ChickProd_Unhatched.setDamagedQty(damagedQty_hm);// 19 Dec 10
						 x_M_ChickProd_Unhatched.setSetter_ID(M_Locator_ID); // 19 Dec 10
						 x_M_ChickProd_Unhatched.setHatcher_ID(M_LocatorTo_ID); // 19 Dec 10
						 x_M_ChickProd_Unhatched.setProcessed(false); // 19 Dec 10
						 x_M_ChickProd_Unhatched.setBatchNo(""+batchNo); // 19 Dec 10
	
						 if(!x_M_ChickProd_Unhatched.save())
						 {
							log.severe("Could not save in the custom table.");
						 }
					}
			    }//	line selected
			}//	for all bom lines

			//start processes
			if(mMovement !=null)
			{	
				System.out.println("run process 1 start");
				mMovement.setDocAction(MMovement.DOCACTION_Complete); 
				boolean isProcessed=mMovement.processIt(MMovement.DOCACTION_Complete);
				boolean isMovementSave=false;
				isMovementSave=mMovement.save();	
				if(isMovementSave)
				{
					
				}
				else
				{
					String status=mMovement.getDocStatus();
					info=info+"[<font color=red>"+status+"</font>]\n";
				}
				System.out.println("run process 1 end\n\n\n\n\n\n======================================");
			}
			// before commit........checking...........
			if(mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCACTION_Complete))
			 {
				trx.commit();
				isSave=true;
			 }
			else
			{
				System.out.println("Hatcher Movement is not saved.");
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
		else { // Transaction is not active
			System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
			isSave = false;
			info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
		 }
	  }	catch(Exception e)
		{
			System.out.println("Hatcher Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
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
	
	public Vector asiList(int M_AttributeSet_ID,int MAttributeSetInstanceID)
	{
		Vector v=null;
		Vector v1=null;
		String desc="";
		ArrayList vList=new ArrayList();
		 String sql="" +
		 		"SELECT " 
		 + " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber,mau.SeqNo " 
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
		 //System.out.println("asiList::::sql::"+sql);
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
					String seqNo=rs.getString(6);
					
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
					v1.add(5, ""+seqNo);
					
					int m_attribute_id=Integer.parseInt(m_attribute_id_str);
					vList.add(index,v1);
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
	
	/*
	 * getAttributeSetInstanceID new id with m_AppExpectaion
	 * @date: 1 Feb
	 */
	
	
	public int getAttributeSetInstanceID(int attributesetInstanceFromId,int M_Product_ID,int M_Locator_ID,String m_AppExpectaion)
	{
		int M_AttributeSetInstance_ID=0; 
		//Get product for the attribute set
		 int M_AttributeSet_ID=0;
		 MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,get_TrxName());
		 bproduct.setM_Locator_ID(M_Locator_ID);
		 MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		 MAttribute[] attributes=null;
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute())
		 {
			 M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID();
			 if(M_AttributeSet_ID !=0)
			 {	 
				 if(mAttributeInstance !=null)
				 {
					 attributes=mAttributeSet1.getMAttributes(true);
				 }
			 }
		 }
		 Vector v=null; 
		 //here the new M_AttributeSetInstance_ID is seted as M_AttributeSetInstance copied from its product M_AttributeSetInstance
		 v=asiList(M_AttributeSet_ID,attributesetInstanceFromId);
		 String desc=(String)v.get(0);
		 ArrayList vList=(ArrayList)v.get(1);
		 M_AttributeSetInstance_ID=Integer.parseInt(""+attributesetInstanceFromId);
		 MAttributeSetInstance mAttributeSetInstance=new MAttributeSetInstance(ctx,M_AttributeSetInstance_ID,get_TrxName());

		 String value="0";
		 String description="";
		 for(int z=0;z< vList.size();z++)
		 {
			Vector v1=(Vector)vList.get(z);
			String m_attribute_id_str=(String)v1.get(0);
			String isActive=(String)v1.get(1);
			String m_attributevalue_id=(String)v1.get(2);
			value=(String)v1.get(3);			
			String value_number=(String)v1.get(4);
			String seqNo=(String)v1.get(5);
			if(value == null)
			{
				value="";
			}
			if(value !=null && value.equals("null"))
			{
				value="";
			}
			if(seqNo !=null && seqNo.equals("90"))
			{
				value=""+m_AppExpectaion;
	
				int M_Attribute_ID=Integer.parseInt(m_attribute_id_str);
				
				  String sql="" 
//			 		+ "SELECT * FROM " 
			 + " UPDATE  " 
			 + " m_attributeinstance  " 
			 + " SET"
			 + " VALUE= '"+value +"'"
			 + " WHERE "
			 +" m_attributesetinstance_id="+M_AttributeSetInstance_ID+""
			 +" AND M_Attribute_ID="+M_Attribute_ID+"";				  
			// System.out.println("update sql::::sql::"+sql);
		 		try
				{
		 			DB.executeUpdate(sql, get_TrxName());
				}
		 		catch (Exception e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}
			}
		 }
		 set_asiDescriptionBySeqNo(M_AttributeSet_ID,M_AttributeSetInstance_ID,"90",m_AppExpectaion);
		 return M_AttributeSetInstance_ID;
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
	
	public boolean isSetter(int M_LocatorTo_ID)
	{
		boolean isSetter=false;
		
		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT " +
				" M_Locator_ID ,Value  FROM  M_Locator"+ 
				" WHERE "+
				" M_Locator_ID="+M_LocatorTo_ID+" AND " +
				" value like '%-Setter%'"+ 
				"");
		//System.out.println("sql.toString()::"+sql.toString());
//		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					isSetter=true;
				}
			rs.close();
			pstmt.close();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("---"+e.getMessage());
		}
		return isSetter;
	}
	
	public void set_asiDescriptionBySeqNo(int M_AttributeSet_ID,int MAttributeSetInstanceID,String seqNumber,String valueStr)
	{
		String desc="";
		 String sql="" +
		 		"SELECT " 
		 + " mai.m_attribute_id,mai.isactive,mai.m_attributevalue_id,mai.value,mai.valuenumber,mau.SeqNo " 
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
		// System.out.println("asiList::::sql::"+sql);
	 		try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				int index=0;
				while (rs.next())
				{
					String m_attribute_id_str=rs.getString(1);
					String isActive=rs.getString(2);
					String m_attributevalue_id=rs.getString(3);
					String value=rs.getString(4);
					String value_number=rs.getString(5);
					String seqNo=rs.getString(6);
					
					if(value == null)
					{
						value="0";
					}
					if(value !=null && value.equals("null"))
					{
						value="0";
					}
					
					if(seqNo !=null && seqNo.equals(seqNumber))
					{
						value=valueStr;
					}
					desc=desc+"_"+value;
				}
				
				if(desc.startsWith("_"))
				{
					desc=desc.substring(1);
				}
				
				sql="" 
			 + " UPDATE  " 
			 + " m_attributesetinstance  " 
			 + " SET"
			 + " description= '"+ desc +"'" 
			 + " WHERE "
			 + " m_attributesetinstance_id="+MAttributeSetInstanceID;
			// System.out.println("update sql::::sql::"+sql);
			 DB.executeUpdate(sql, get_TrxName());
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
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
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				
				//get filter by product category Bird
				 " and p.M_Product_ID in"+ 
				"("+
				" select m_product_id from m_product p,m_product_category pc"+ 
				" where "+
				" p.m_product_category_id =pc.m_product_category_id and"+ 
				" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like 'Egg' and ad_client_id="+AD_Client_ID+" )"+
				" )" +
				// quantity can not be zero
				//" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +//19 Aug 09
				" order by p.Value"
				);

				
		//System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
	
	/**
	 *  Check if Line is created
	 *  
	 *  @author Muntasim
	 *  @date 01 Sep 09
	 */
	private boolean isInventoryLineCreated(int headerId) throws Exception
	{
		boolean isCreated=false;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" M_InventoryLine_ID "+
				" FROM M_InventoryLine"+
				" WHERE " +
				" M_Inventory_ID="+headerId+"" +
				"");
		System.out.println("isLineCreated sql::"+sql.toString());
		log.fine("isInventoryLineCreated SQL=" + sql.toString());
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
					System.out.println("No Line has been created for M_InventoryLine_ID:"+headerId);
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
			
			/*
			if(mInventoryForCandlingId>0)
			{	
				sql = " DELETE  FROM M_InventoryLine "
					+ " WHERE M_InventoryLine_ID in "
					+ "("+mInventoryForCandlingId+")";
				System.out.println("sql::"+sql);
				DB.executeUpdate(sql, null);
				sql = " DELETE  FROM M_Inventory"
					+ " WHERE M_Inventory_ID in "
					+ "("+mInventoryForCandlingId+")";
				System.out.println("sql::"+sql);
				DB.executeUpdate(sql, null);
			}
			if(mInventoryForCrackedId>0)
			{
				sql = " DELETE  FROM M_InventoryLine "
					+ " WHERE M_InventoryLine_ID in "
					+ "("+mInventoryForCrackedId+")";
				System.out.println("sql::"+sql);
				DB.executeUpdate(sql, null);
				sql = " DELETE  FROM M_Inventory"
					+ " WHERE M_Inventory_ID in "
					+ "("+mInventoryForCrackedId+")";
			}

			if(mInventoryForDamagedId>0)
			{
				sql = " DELETE  FROM M_InventoryLine "
					+ " WHERE M_InventoryLine_ID in "
					+ "("+mInventoryForDamagedId+")";
				System.out.println("sql::"+sql);
				DB.executeUpdate(sql, null);
				sql = " DELETE  FROM M_Inventory"
					+ " WHERE M_Inventory_ID in "
					+ "("+mInventoryForDamagedId+")";
			}
			*/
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
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getEggStoreLocators
	
	
	private TreeMap getTransactionInfoForInventoryIn()
	{
		TreeMap hm=new TreeMap();
		TreeMap sumHm=new TreeMap();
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
			int productId=0;
			String attributesetInstanceFromId="";
			String locatorId="";
			HashSet hs=new HashSet();
			ArrayList rowList=new ArrayList();
			String sql="";
			//get all rows from transaction table
			sql = ""+
			" select "+ 
			//" m_product_id,m_attributesetinstance_id,movementqty,to_char(t.MovementDate,'YYYY-MM-DD') as movDate"+
			" m_product_id,m_attributesetinstance_id,movementqty,t.MovementDate"+
			" from m_transaction t"+ 
			" where "+
			" AD_Client_ID='"+AD_Client_ID+"' "+
			" AND AD_Org_ID='"+AD_Org_ID+"'  "+
			" AND MovementType not in ('C-','I-','M-') "+
			//get filter by product,attributesetinstance_id 
			" AND t.m_product_id in ("+product_id_str+") "+
			" AND t.m_attributesetinstance_id in ("+attibuteSetInstance_id_str+")"+
			" AND m_locator_id  ="+M_Locator_ID+
			" order by t.MovementDate"
			;
			System.out.println("getTransactionInfoInvIn sql"+sql);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					//String m_product_id="",m_attributesetinstance_id="",movementqty="",m_movementDate="";
					String m_product_id="",m_attributesetinstance_id="",movementqty="";
					Timestamp m_movementDate=null;

					m_product_id=rs.getString(1);
					m_attributesetinstance_id=rs.getString(2);
					movementqty=rs.getString(3);
					m_movementDate=rs.getTimestamp(4);
					String key=m_product_id+"-"+m_attributesetinstance_id;
					
					if(hm.containsKey(key))
					{
						System.out.println("hm contains key");
						sumHm=(TreeMap)hm.get(key);
					}
					else
					{
						System.out.println("hm not contains key");
						sumHm=new TreeMap();
					}
					
					String movementQty_str="";
					int movementQty_hm=0;
					int totalMovementQty=0;
					int movementQty=0;
					Vector v=null;
					if(sumHm.containsKey(m_movementDate))
					{
						System.out.println("sumHm contains m_movementDate ");
						v=(Vector)sumHm.get(m_movementDate);
						if(v !=null)
						{
							movementQty_str=(String)v.get(0);
							movementQty_hm=Integer.parseInt(movementQty_str);
							movementQty=Integer.parseInt(movementqty);
							totalMovementQty=movementQty+movementQty_hm;
							v.set(0, ""+totalMovementQty);
							v.set(1, ""+totalMovementQty);
						}
					}
					else
					{
						v=new Vector();
						v.add(0, movementqty);
						v.add(1, movementqty);
						v.add(2, "N");
						System.out.println("sumHm not contains m_movementDate ");
					}
					sumHm.put(m_movementDate, v);
					hm.put(key, sumHm);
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
		
		System.out.println("hmIn::"+hm);
		return hm;
	}	//getTransactionInfoInventoryIn
	
	
	private TreeMap getTransactionInfoForInventoryOut()
	{
		TreeMap hm=null;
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
			hm=new TreeMap();
			int productId=0;
			String attributesetInstanceFromId="";
			String locatorId="";
			HashSet hs=new HashSet();
			ArrayList rowList=new ArrayList();
			String sql="";
			//get all rows from transaction table
			sql = ""+
			" select "+ 
			" m_product_id,m_attributesetinstance_id,sum(movementqty)"+
			" from m_transaction t"+ 
			" where "+
			" AD_Client_ID='"+AD_Client_ID+"' "+
			" AND AD_Org_ID='"+AD_Org_ID+"'  "+
			" AND MovementType in ('C-','I-','M-') "+
			//get filter by product,attributesetinstance_id 
			" AND t.m_product_id in ("+product_id_str+")   "+
			" AND t.m_attributesetinstance_id in ("+attibuteSetInstance_id_str+")" +
			" AND m_locator_id  ="+M_Locator_ID+
			" group by m_product_id,m_attributesetinstance_id,m_locator_id"
			;
			System.out.println("getTransactionInfoInvOut sql"+sql);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					String movementqty="",m_movementDate="",m_product_id="",m_attributesetinstance_id="";
					m_product_id=rs.getString(1);
					m_attributesetinstance_id=rs.getString(2);
					movementqty=rs.getString(3);
					String key=m_product_id+"-"+m_attributesetinstance_id;
					hm.put(key, ""+movementqty);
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
		System.out.println("hmOut::"+hm);
		return hm;
	}	//	getTransactionInfoForInventoryOut

	/**
	 * 	Is the Date in the Valid Range
	 *	@param date date
	 *	@return true if valid
	 *  @author Muntasim
	 */
	public boolean isDateValid (Timestamp dateFrom,Timestamp dateTo,Timestamp date)
	{
		if (date == null)
			return false;
		if (dateFrom != null && date.before(dateFrom))
			return false;
		if (dateTo != null && date.after(dateTo))
			return false;
		return true;
	}	//	isDateValid
	
	public String getBatchNo(int M_Locator_id,Timestamp movementFrom,int product_id,int m_attributesetInsFromId)
	{
		String batchNo="NoBatch";
		
		String desc="";
		 String sql="" +
		  "  SELECT " 
		 + " min(movementdate),batchno,m_movement_id  " 
		 + " FROM  "
		 + " M_ChickProd_Unhatched   "
		 + " WHERE "
		 + " setter_id='"+M_Locator_id+"'"
		 + " and movementdate<='"+movementFrom+"'" //it should be < not equal
		 + " and hatcher_id is null "
		 + " AND processed='N'" 
		 + " AND m_product_id="+product_id
		 + " AND m_attributesetinstance_id="+m_attributesetInsFromId
		 + " group by batchno,m_movement_id"
		 + " ORDER BY batchno,m_movement_id";
		 System.out.println("getBatchNo::::sql::"+sql);
	 		try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trx.getTrxName());
				ResultSet rs = pstmt.executeQuery();
				int index=0;
				if (rs.next())
				{
					String movementdate=rs.getString(1);
					batchNo=rs.getString(2);
					String m_movement_id=rs.getString(3);
				}
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		return batchNo;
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
