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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MCurrency;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.sysnova.webui.factory.BirdConversion;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;


/*
 * unused pacakges
 * 
import java.util.Enumeration;
import java.util.Map;
import java.util.Set;
import org.compiere.model.X_M_ChickProd_Unhatched;
import org.compiere.model.X_T_Amortization;
import org.compiere.model.MProductBOM;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MElementValue;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MAttributeSetInstance;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridFieldVO;
import org.compiere.model.MAccount;
import org.compiere.model.MAttribute;
import org.adempiere.webui.component.GridFactory;
//import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WViewExtraProductEditor;
 * */
/*
 * 
 * This WBirdProduction is for bird conversion
 * @Rifat 24/07/2016
 */

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;


public class WBirdConversionAVG extends BirdConversion implements IFormController, EventListener<Event> , ValueChangeListener 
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
	private static CLogger log = CLogger.getCLogger(WBirdConversionAVG.class);
	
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

	ArrayList prodLineDetilsList=new ArrayList();
	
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
	
	Grid productSelectionLayout = new Grid();
	Rows productRows1 = productSelectionLayout.newRows();
	Row productColRow1=null;
	
	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox convProduct = new Listbox();
	Panel productListPanel = new Panel();
	Panel productSelectPanel = new Panel();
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
	String versionNo="versionNo 1.0 @RiFatHim 24/07/2016";
	boolean commitok = true;
	private static int maleProductionIDForUnhatche=0;  //by shyamal
	
	static String errorMsg = null;
	/////////////////////////////////////////////////////////////
	
	public WBirdConversionAVG()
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
		orgLabel.setValue(Msg.translate(Env.getCtx(), "AD_Org_ID"));
		//orgLabel.setValue("Org");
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
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel

	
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
		confirmPanel.setEnabled("Ok", true);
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
		confirmPanel.setEnabled("Ok", true);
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
		prodLineDetilsList.clear();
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
		grpSelectProd.setStyle("height:40%; width:98%; overflow:auto");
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
		if(productColRow1 !=null)
		{
			productColRow1.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		if(productRows1 !=null)
		{
			productRows1.getChildren().clear();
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
			t=new Label("Attribute");
			productColRow.appendCellChild(t,1);
			//t=new Label("NewAttrib");
			//productColRow.appendChild(t);
			t=new Label("AvlQty");
			productColRow.appendCellChild(t,1);
			/*
			t=new Label("BirdQty");
			productColRow.appendChild(t);
			t=new Label("EggQty");
			productColRow.appendChild(t);
//			t=new Label("Adult");
//			productColRow.appendChild(t);
			t=new Label("MortalityQty"); // 27 Oct 10
			productColRow.appendChild(t);
			t=new Label("Additional");
			productColRow.appendChild(t);
			*/
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:95%; width:55%;position:absolute; overflow:auto");
			productListPanel.appendChild(productLayout);

			
			grpSelectProd.appendChild(productSelectPanel);
			productSelectPanel.setStyle("height:40%; width:40%;Right:2%;position:absolute;overflow:auto");
			productSelectPanel.appendChild(productSelectionLayout);
			convProduct.removeAllItems();
			productColRow1 =productRows1.newRow();
			Label t1=new Label("Converted Product");
			productColRow1.appendCellChild(t1,1);
			convProduct.setRows(1);
			convProduct.setMold("select");
			convProduct.setStyle("width:220px");
			convProduct.addEventListener(Events.ON_SELECT, this);
			productColRow1.appendCellChild(convProduct,1);
			
			productColRow1 =productRows1.newRow();
			t1=new Label("Total Qty");
			productColRow1.appendCellChild(t1,1);
			convQtyLbl.setValue("0");
			convQtyLbl.setStyle("font-weight: bold;color:#666699;font-size:20px");
			productColRow1.appendCellChild(convQtyLbl,1);
			
			productColRow1 =productRows1.newRow();
			t1=new Label("Converted Attribute");
			productColRow1.appendCellChild(t1,1);
			convattbLbl.setValue("");
			productColRow1.appendCellChild(convattbLbl,1);
			
			
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
			}
			log.fine("#" + productList.size());
		}
	}	//	addBOMLines
	Label convQtyLbl=new Label("");
	Label convattbLbl=new Label("");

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
				" s.M_Product_ID,max(p.Value),max(p.Name),"+ //1.2.3
				" sum(coalesce( s.qtyonhand,0)) AS avlQty , "+ //4
				" sum (s.qtyonhand) as qtyonhand, "+ //5
				//-- Instance
				" s.M_AttributeSetInstance_ID,asi.description" +//6,7
				",split_part(asi.description,'_',1)"+ //8
				//" FROM M_Storage s"+
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get filter by product category Bird
				//" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000058) "+ //Bird
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) "+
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
				" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description"+
				" having sum(coalesce(s.qtyonhand ,0)) > 0 " +
				" order by max (p.Value),split_part(asi.description,'_',1),sum(coalesce(s.qtyonhand ,0))"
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

		cb.setSelected(false);
		cb.setEnabled(true);
		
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
		Timestamp MovDate=null;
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
					//MovDate=(Timestamp)v.get(2);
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
						MovDate=(Timestamp)v.get(2);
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
					MovDate=(Timestamp)v.get(2);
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
					MovDate=(Timestamp)v.get(2);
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
		productRow.appendCellChild(labelAttributesetInstanceFrom,1);
		
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,1);
		m_AvlQtyList.add(availableQty);
		Vector<Object> line = new Vector<Object>();
		line.add(availableQty);
		line.add(attributesetInstanceFrom);
		line.add(attributesetInstanceFromId);
		///line.add(MovDate); //shyamal
		line.add(movDate); //shyamal
		prodLineDetilsList.add(line);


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
		if (source instanceof Checkbox )
		{
			cmd_selection (source);
			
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
				
				String productName="";
				MProduct product1=null; 
				int count_selected=0;
				boolean isAtLeastOneSelected=false;
				HashMap prodMap=new HashMap();
				Timestamp moveDate=null;
				ListItem listitemLocator = convProduct.getSelectedItem();
				Object locatorFieldvalue =null;
				KeyNamePair locatorFieldKeyNamePair = null;
				if (listitemLocator != null)
				{
					//String M_Productid = String.valueOf(listitemLocator.getValue());//=====blocked by shusmita on 2020-06-13
					//=====Add listitemLocator.getValue() instead of M_Productid by shusmita on 2020-06-13
					int M_Product_ID1 =Integer.valueOf( listitemLocator.getValue()+"").intValue();
					boolean isSelect=false;
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						int M_Product_ID2 = ((Integer)m_productList.get(i)).intValue();
						if(M_Product_ID2==M_Product_ID1){
							Vector productLine=(Vector)prodLineDetilsList.get(i);
							isSelect=true;
							/// shyamal on 2017-04-13
							///	moveDate= (Timestamp)productLine.get(3);
							String ss=productLine.get(3).toString().concat(" 00:00:00");
							moveDate= Timestamp.valueOf(ss);
							//end shyamal
							String isPeriodOpen=isPeriodOpen(moveDate);
							if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
							{
								isPeriodOpen="Period "+moveDate+" is not opened yet,Can not continue. <br>"+isPeriodOpen;
								FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
								return ;
							}
							
						}
							
					}
					if(!isSelect)
					{
						FDialog.error(m_WindowNo, form, "Error", "No Converted Product Found. Please Select");
						isEntered=false;
						return;
					}
					
				}
				
				
				BigDecimal totqty=Env.ZERO;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						Vector productLine=(Vector)prodLineDetilsList.get(i);
						String m_AvlQty_str = String.valueOf( productLine.get(0));
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str); 

						if(m_AvlQty.signum()!=1 )
						{
							MProduct product = new MProduct(Env.getCtx(),M_Product_ID1,null);
							String shortage_msg="Zero Qty not Allaow.<br> Product Name: "+product.getValue()+"" +
									"<br> ";
							FDialog.error(m_WindowNo, form, "Error", shortage_msg);
							return ;
						}
						totqty=totqty.add(m_AvlQty);
						
						String m_M_attsetins_IDstr = String.valueOf( productLine.get(2));
						int M_attsetins_ID =Integer.valueOf( m_M_attsetins_IDstr+"").intValue();
						
						isAtLeastOneSelected=true;
						BigDecimal onhandqty=isAvailableProduct(M_Product_ID1,m_AvlQty,M_attsetins_ID);
						if(onhandqty.signum()!=1 || onhandqty.compareTo(m_AvlQty)==-1)
						{
							MProduct product = new MProduct(Env.getCtx(),M_Product_ID1,null);
							String shortage_msg="Insufficient inventory.<br> Product Name: "+product.getValue()+"" +
									"<br> shortage: "+m_AvlQty.subtract(onhandqty);
							FDialog.error(m_WindowNo, form, "Error", shortage_msg);
							return ;
						}
					}
				}		
				if(totqty.signum()!=1)
				{
					FDialog.error(m_WindowNo, form, "Error", "Converted Qty Should be grater then Zero.");
					isEntered=false;
					return;
				}
				//if no row selected		
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please select Products In Location.");
					isEntered=false;
					return;
				}
				
				// 07 June 09
				/*** Stopped by shohorab on 19Mar2021 for reposting previous documents
				String isPosted=isPosted();
				if(isPosted!=null && !isPosted.equals(""))
				{
					FDialog.error(m_WindowNo, form, "Error", isPosted);
					isEntered=false;
					return ;
				}
				*/
				
				
				//25 June 09
				String msg1="<br><b><font size=3>Confirm Bird Convertion.</font></b>";

				//boolean ask=FDialog.ask(m_WindowNo, form, msg1);
				//System.out.println("isSave after ::"+isSave);
				try {
					FDialog.ask(m_WindowNo, form,msg1, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									
									// 12 July 09
									if(!isSave)
									{	
										try {
											isSave=cmd_save();
										}
										catch(Exception e1) {
											e1.printStackTrace();
										}
									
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
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}
				
				
//				if(info !=null && !info.equals(""))
//				{
//					FDialog.info(m_WindowNo, form, info);
//				}
			}
			else if(btnName !=null && btnName.equals("btnCancel"))
			{
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			else
			{
				
			}
		}
		else if (source == convProduct){
			//confirmPanel.setEnabled("Ok", false);
			convattbLbl.setValue("");
			ListItem listitemLocator = convProduct.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				//String M_Productid = String.valueOf(listitemLocator.getValue());//=====blocked by shusmita on 2020-06-13
				//=====Add listitemLocator.getValue() instead of M_Productid by shusmita on 2020-06-13
				int M_Product_ID1 =Integer.valueOf( listitemLocator.getValue()+"").intValue();
				
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					int M_Product_ID2 = ((Integer)m_productList.get(i)).intValue();
					if(M_Product_ID2==M_Product_ID1){
						Vector productLine=(Vector)prodLineDetilsList.get(i);
						String attb = String.valueOf( productLine.get(1));
						convattbLbl.setValue(""+attb);
						confirmPanel.setEnabled("Ok", true);
					}
						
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
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		convProduct.removeAllItems();
		convQtyLbl.setValue("0");
		convattbLbl.setValue("");
		
		/**
		 * line.add(availableQty);
		line.add(attributesetInstanceFrom);
		line.add(attributesetInstanceFromId);
		prodLineDetilsList.add(line);
		 */
		convProduct.appendItem("-Select-", 0);
		BigDecimal totQty=Env.ZERO;
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				convProduct.appendItem("("+product1.getValue()+") "+product1.getName(), M_Product_ID1);
				
				Vector productLine=(Vector)prodLineDetilsList.get(i);
				String m_AvlQty_str = String.valueOf( productLine.get(0));
				BigDecimal availableQty = new BigDecimal(m_AvlQty_str);;
				totQty=totQty.add(availableQty);
			}
		}
		convQtyLbl.setValue(""+totQty);
		
		return;
		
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
		String productName="";
		MProduct product1=null; 
		int count_selected=0;
		boolean isAtLeastOneSelected=false;
		HashMap prodMap=new HashMap();
		Timestamp moveDate=null;
		ListItem listitemLocator = convProduct.getSelectedItem();
		Object locatorFieldvalue =null;
		int produceProduct_ID=0; 
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitemLocator != null)
		{
			//String M_Productid = String.valueOf(listitemLocator.getValue()); //=====blocked by shusmita on 2020-06-13
			//=====Add listitemLocator.getValue() instead of M_Productid by shusmita on 2020-06-13
			int M_Product_ID1 =Integer.valueOf( listitemLocator.getValue()+"").intValue();
			boolean isSelect=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				int M_Product_ID2 = ((Integer)m_productList.get(i)).intValue();
				if(M_Product_ID2==M_Product_ID1){
					Vector productLine=(Vector)prodLineDetilsList.get(i);
					String m_M_attsetins_IDstr = String.valueOf( productLine.get(2));
					M_AttributeSetInstance_ID =Integer.valueOf( m_M_attsetins_IDstr+"").intValue();
					isSelect=true;
					produceProduct_ID=M_Product_ID1;
					/// shyamal on 2017-04-13
					///	moveDate= (Timestamp)productLine.get(3);
					String ss=productLine.get(3).toString().concat(" 00:00:00");
					moveDate= Timestamp.valueOf(ss);
					//end shyamal
					String isPeriodOpen=isPeriodOpen(moveDate);
					if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
					{
						isPeriodOpen="Period "+moveDate+" is not opened yet,Can not continue. <br>"+isPeriodOpen;
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
						return ;
					}
					
				}
					
			}
			if(!isSelect)
			{
				FDialog.error(m_WindowNo, form, "Error", "No Converted Product Found. Please Select");
				isEntered=false;
				return;
			}
			
		}
		
		
		BigDecimal totalConvQty=Env.ZERO;
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				Vector productLine=(Vector)prodLineDetilsList.get(i);
				String m_AvlQty_str = String.valueOf( productLine.get(0));
				BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str); 
				totalConvQty=totalConvQty.add(m_AvlQty);
				String m_M_attsetins_IDstr = String.valueOf( productLine.get(2));
				int M_attsetins_ID =Integer.valueOf( m_M_attsetins_IDstr+"").intValue();
				
				isAtLeastOneSelected=true;
				BigDecimal onhandqty=isAvailableProduct(M_Product_ID1,m_AvlQty,M_attsetins_ID);
				if(onhandqty.signum()!=1 || onhandqty.compareTo(m_AvlQty)==-1)
				{
					MProduct product = new MProduct(Env.getCtx(),M_Product_ID1,null);
					String shortage_msg="Insufficient inventory.<br> Product Name: "+product.getValue()+"" +
							"<br> shortage: "+m_AvlQty.subtract(onhandqty);
					FDialog.error(m_WindowNo, form, "Error", shortage_msg);
					return ;
				}
			}
		}		
		//if no row selected		
		if(!isAtLeastOneSelected)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please select Products In Location.");
			isEntered=false;
			return;
		}
		
		// 07 June 09
		/*** Stopped by shohorab on 19Mar2021 for reposting previous documents
		String isPosted=isPosted();
		if(isPosted!=null && !isPosted.equals(""))
		{
			FDialog.error(m_WindowNo, form, "Error", isPosted);
			isEntered=false;
			return ;
		}
		*/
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
			locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			locatorFieldKeyNamePair = null;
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

			productName="";
			product1=null; 
			
			//start saving
			//	for all product lines
			Savepoint sp1=null;
			int savepoint_count=0;
			int M_Production_ID=0;
			try
			{
				
				trx = Trx.get(Trx.createTrxName(trxName), true);		      	
		      	trx.start();
			    if(trx.isActive())
				{    
				    set_TrxName(trx.getTrxName());	
					boolean isProductionCreated=false;
					MProduction mp =null;
					int productionPlanLine=0;
					//produceProduct_ID=0; moveDate
					mp=new MProduction(Env.getCtx(),0,get_TrxName()); 
					String productionName="ZeroDaysproduction-"+now;
					mp.setName(productionName);
					mp.setMovementDate(moveDate);
					mp.setIsCreated(true);
					mp.setAD_Org_ID(AD_Org_ID);
					boolean isSaveProduction=mp.save();
					M_Production_ID=mp.getM_Production_ID();
					isProductionCreated=true;
					info=info+M_Production_ID+"["+productionName+"]\n";
	
					
					if(!isSaveProduction)
					{
						info="Error :Not Saved Production";
						commitok=false;
					}
					else
					{
						mp.setDescription(M_Production_ID+"["+productionName+"]");
						mp.save();
					}
					int Line=0;
					int M_ProductionPlan_ID=0;
					MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());// 18 Oct 10
					mprodPlan.setM_Production_ID(M_Production_ID);
					mprodPlan.setM_Product_ID(produceProduct_ID);
					mprodPlan.setM_Locator_ID(M_Locator_ID);
					m_qty =totalConvQty;
					mprodPlan.setProductionQty(m_qty);
					mprodPlan.setAD_Org_ID(AD_Org_ID);
					productionPlanLine=productionPlanLine+10;
					mprodPlan.setLine(productionPlanLine);
					boolean isSaveProductionPlan=mprodPlan.save();
					if(!isSaveProductionPlan)
					{
						info="Error :Not Saved ProductionPlan";
						commitok=false;
					}
					M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
					productinPlanId_str=productinPlanId_str+M_ProductionPlan_ID+",";
					

					int M_ProductionLine_ID=0;
					MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName());// 18 Oct 10
					mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
					mprodLine.setM_Product_ID(produceProduct_ID);
					mprodLine.setM_Locator_ID(M_Locator_ID);
					mprodLine.setMovementQty(m_qty);
					mprodLine.setProcessed(false);
					mprodLine.setAD_Org_ID(AD_Org_ID);
					mprodLine.setDescription("M_Production_ID="+M_Production_ID);//Muntasim 21 May 09
					mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
					Line=Line+100;
					mprodLine.setLine(Line);
					if(!mprodLine.save())
					{
						info="Error :Not Saved mprodLine";
						commitok=false;
					}
					
					
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
							Vector productLine=(Vector)prodLineDetilsList.get(i);
							String m_AvlQty_str = String.valueOf( productLine.get(0));
							BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str); 

							String m_M_attsetins_IDstr = String.valueOf( productLine.get(2));
							int M_attsetins_ID =Integer.valueOf( m_M_attsetins_IDstr+"").intValue();
							
						
							mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); //18 Oct 10
							mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
							mprodLine.setM_Product_ID(M_Product_ID1);
							mprodLine.setM_Locator_ID(M_Locator_ID);
							BigDecimal lineQty = m_AvlQty;
							mprodLine.setMovementQty(lineQty.negate());
							mprodLine.setProcessed(false);
							mprodLine.setAD_Org_ID(AD_Org_ID);
							mprodLine.setDescription("M_Production_ID="+M_Production_ID);

							mprodLine.setM_AttributeSetInstance_ID(M_attsetins_ID);
							Line=Line+100;
							mprodLine.setLine(Line);
							if (!mprodLine.save())
							{	
								info="Error :Not Saved mprodLine";
								commitok=false;
							}
							
						}
						
						
					}
					
					if(commitok)
				    {
						M_Production_ID=mp.getM_Production_ID();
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
				    }
				    
				    
	
				    if(commitok)
				    {
				      trx.commit();
					  isSave=true;
					  //SessionManager.getAppDesktop().closeActiveWindow();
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
							errorMsg=e1.getMessage();
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
						System.out.println("Transaction has rollbacked");	
				    }
				  }
			else {
				System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			   }
			}
			catch(Exception e)
			{
				errorMsg=e.getMessage();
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
					errorMsg=e1.getMessage();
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
		  
		  MProductCategory mpc=new MProductCategory(Env.getCtx(),mproduct.getM_Product_Category_ID(),null);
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
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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
				if(subStr2.equals("112") || subStr2.equals("114") || subStr2.equals("162") || subStr2.equals("164") || subStr2.equals("172") || subStr2.equals("174"))	//17 Oct 2015, changed by shohorab to include GP Indian River male bird check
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
							mprodLine.save();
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
		
		private BigDecimal isAvailableProduct(int M_Product_ID1,BigDecimal m_AvlQty, int attributeseins_ID) throws Exception
		{
			BigDecimal onhandqty=Env.ZERO;
			String isShortage="N";
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(
					"SELECT"+ 
					//-- Product
					" s.M_Product_ID,"+  //1
					" sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable" + //2 19 Nov 09
					//" FROM M_Storage s"+
					" FROM M_StorageOnhand s"+
					" WHERE " +
					" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+"" +
					" AND s.M_AttributeSetInstance_ID=" +attributeseins_ID+
					"AND s.AD_Client_ID="+AD_Client_ID+" " +
					" AND s.M_Product_ID=" +M_Product_ID1+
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
						onhandqty=rs.getBigDecimal(2);
						
					}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
			
			
			return onhandqty;
			
		}
		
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
					" b.M_Product_ID in ("+productIdStr+")" +
					" AND b.m_locator_id in " +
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
			" min(mp.MovementDate)+1 as nextMovDate,min(mp.MovementDate) as MovDate    "+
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
					v.add(2, rs.getTimestamp(5));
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
		" min(MovementDate)+1 as nextMovDate ,min(MovementDate) as MovDate      "+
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
				v.add(2, rs.getTimestamp(5));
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
			    //" m_storage s " +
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
					//" FROM M_Storage s"+
					" FROM M_StorageOnhand s"+
					" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
					" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
					" WHERE " +
					"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
					" AND s.M_Product_ID in ("+productIdStr+")" +
					" group by p.M_Product_ID,s.M_Product_ID" 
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
				//-- Product
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				" s.QtyOnHand AS QtyAvailable,"+ //5 
				//-- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description" +//6,7,8
				" ,split_part(asi.description,'_',1)"+ //9
				//" FROM M_Storage s"+
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				
				//get filter by product category Bird
				 " and p.M_Product_ID in"+ 
				"("+
				" select m_product_id from m_product p,m_product_category pc"+ 
				" where "+
				" p.m_product_category_id =pc.m_product_category_id and"+ 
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
