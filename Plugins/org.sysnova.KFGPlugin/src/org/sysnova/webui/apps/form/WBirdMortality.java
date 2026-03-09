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
//import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.BirdMortality;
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
 * 
import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MAttribute;
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.model.GridFieldVO;
import org.adempiere.webui.editor.WViewExtraProductEditor;
 * */

/*
 * 
 * This WBirdMortality is for bird production
 * 02 August 09
 * @version v 1.2   2009/08/25 03:10 PM  Muntasim
 * @version v 1.2.1 2009/11/19 03:16 PM  Muntasim
 * @version v 1.2.2 2010/06/22 12:44 AM  Muntasim
 */
public class WBirdMortality extends BirdMortality implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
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
	private static CLogger log = CLogger.getCLogger(WBirdMortality.class);
	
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
	String trxName=Trx.createTrxName("KBrdMrtl"); // 18 Nov 09
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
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

	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_BirdQtyList = new ArrayList<Textbox>();
//	/**	List of Egg quantities		*/
//	private ArrayList<Textbox>		m_EggQtyList = new ArrayList<Textbox>();

	private ArrayList<Textbox>		m_MortalityQtyList = new ArrayList<Textbox>();
	private String info="";

	Grid productLayout = GridFactory.newGridLayout();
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
	////////////////////////////
	int statusID=0;
	HashSet productIDList =new HashSet();
	HashSet attibuteSetInstanceIDList =new HashSet();
	
	HashMap isInternalUseCreated=new HashMap();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<Timestamp> nextDateList = new ArrayList<Timestamp>();
	HashSet eggProductIDList =new HashSet();
	HashSet flockIDList =new HashSet();
	boolean hasDateMap1=false;
	boolean hasDateMap2=false;
	HashMap dateMap1=new HashMap();
	HashMap dateMap2=new HashMap();
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v 1.2.2 2010/06/22"; //22 jun 10 12.51 PM
	/////////////////////////////////////////////////////////////
	
	public WBirdMortality()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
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
		orgLabel.setValue("Org");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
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
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,3);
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
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	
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
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),1);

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
		row1.appendCellChild(wareHouseField,1);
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
		row1.appendCellChild(locatorField,1);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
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
		orgLabel.setValue("Org");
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
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),1);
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
		row1.appendCellChild(wareHouseField,1);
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
		row1.appendCellChild(locatorField,1);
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
					"WHERE  AD_Org_ID="+orgId;
			;
		//System.out.println("getWareHouses sql"+sql);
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
		//System.out.println("getLocators sql"+sql);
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
		m_attributesetInsFromList.clear();
		m_MortalityQtyList.clear(); // 01 Aug o9
		m_BirdQtyList.clear();

		m_attributesetInsFromList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		nextDateList.clear();// 20 June 09
		eggProductIDList.clear();// 20 June 09
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		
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
			productColRow.appendCellChild(t,11);
			t=new Label("Product");
			productColRow.appendCellChild(t,1);
			t=new Label("ExistingAttrib");
			productColRow.appendCellChild(t,1);
			t=new Label("BirdQty");
			productColRow.appendCellChild(t,1);
			t=new Label("MortalityQty");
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

	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" max(s.M_Product_ID),max(p.Value),max(p.Name),"+ //1.2.3
				" sum(coalesce( s.qtyonhand ,0)) AS avlQty , "+ //4
				" sum (s.qtyonhand) as qtyonhand, "+ //5
				//-- Instance
				" max(s.M_AttributeSetInstance_ID),max(asi.description)," + //6,7
				" split_part(asi.description,'_',1)"+ //9
				//" FROM M_Storage s"+
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get filter by product category Bird
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000058) "+ //Bird
				" WHERE " +
				//get data by organization and location
				" s.AD_Org_ID="+AD_Org_ID+" " +
				" AND s.M_Locator_ID="+M_Locator_ID+" " +
				" AND s.AD_Client_ID="+AD_Client_ID+"" +
				" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description,split_part(asi.description,'_',1)"+
				" having sum(coalesce(s.qtyonhand ,0)) > 0 " +
				" order by max (p.Value),split_part(asi.description,'_',1),sum(coalesce( s.qtyonhand,0))"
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
					line.add(rs.getString(8));      //=================line5[Flock id]
					line.add("0");      //=================line6[reservedQty]
					data.add(line);
					
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(6);
					//25 Aug 09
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
		String reservedQty="";
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		attributesetInstanceFrom=(String)productLine.get(2);
		availableQty=(String)productLine.get(3);
		//reservedQty=(String)productLine.get(6);
		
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
		
		addDisplay (product,attributesetInstanceFrom,attributesetInstanceFromId,availableQty,reservedQty,mAttributeInstance);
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

	private void addDisplay (MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty,String reservedQty,MAttributeInstance mAttributeInstance)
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
		productRow.appendChild(cb);
		
		//	Add to List & display
		int M_Product_ID=product.get_ID();
		//String productName=product.getName();
		String productName=product.getValue();
		m_productList.add (new Integer(M_Product_ID));

		MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		boolean isEggProduct=isEggProduct(productName);
		
		//13 june 09
		String movDate="";
		Timestamp nextMovDate=null;
		//System.out.println("##########################################################################\n\n\n\n\n\n\n");
		//System.out.println("isEggProduct"+isEggProduct+"productValue::"+productName);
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
			//System.out.println("elseeeeeeee----isEggProduct"+isEggProduct+"productValue::"+productName);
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
		datelabel.setTooltiptext("MortalityDate:"+nextMovDate);
		productRow.appendChild(datelabel);

		//add product Name
		Label label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendChild(label);
		
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setTooltiptext(attributesetInstanceFromId);
		productRow.appendChild(labelAttributesetInstanceFrom);
		m_attributesetInsFromList.add(attributesetInstanceFromId);

		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		labelAvailableQty.setTooltiptext("ReservedQty:  "+reservedQty); // 
		productRow.appendChild(labelAvailableQty);
		m_AvlQtyList.add(availableQty);

		Textbox mortalityQty = new Textbox();
		mortalityQty.setValue("0");
		mortalityQty.setWidth("40px");
		mortalityQty.setEnabled(selected);
		productRow.appendChild(mortalityQty);
		m_MortalityQtyList.add(mortalityQty);

		//Muntasim 19 July 09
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
		//	OK
		else if (source instanceof Button)
		{
			String btnName="";
			Button btn=(Button)source;
			btnName=btn.getName();
			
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
				
				String givenMortalityList_msg="<b><font size=1>Confirm Mortality Qty.</font></b>";
				givenMortalityList_msg=givenMortalityList_msg+"<br>" +
						"<table border='1'>" +
							"<tr BGCOLOR='#C0C0C0'>" +
								"<td><font size=1>Product</font></td>" +
								"<td><font size=1>AttributeSetInstance</font></td>" +
								"<td><font size=1>BirdQty</font></td>" +
								"<td><font size=1>MortalityQty</font></td>" +
							"</tr>";

				BigDecimal TotalQty=Env.ZERO;
				BigDecimal TotalMortalityQty=Env.ZERO;

				String productName="";
				MProduct product1=null; 
				//04 June 09
				//validations
				int count_selected=0;
				boolean isAtLeastOneSelected=false;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						 count_selected++;
						 isAtLeastOneSelected=true;
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName();
						 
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

							String m_AvlQty_str= (String)m_AvlQtyList.get(i);
							BigDecimal m_AvlQty=m_AvlQty=new BigDecimal(m_AvlQty_str);

							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
							if(m_attributesetInsFromId ==0)
							{
								FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance ["+product1.getValue()+"]");
								isEntered=false;// 29 July 09
								return;
							}

							MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
							String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

							int M_LocatorTo_ID =0;
							M_LocatorTo_ID=M_Locator_ID;
							if(M_LocatorTo_ID <= 0)//less than or equl
							{
								FDialog.error(m_WindowNo, form, "FillMandatory", "select location for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
							//BigDecimal mortalityQty = new BigDecimal(((Textbox)m_MortalityQtyList.get(i)).getValue());
							BigDecimal mortalityQty = Env.ZERO;
							try
							{
								mortalityQty=new BigDecimal(((Textbox)m_MortalityQtyList.get(i)).getValue());
							}
							catch(Exception e111)
							{
								//NumberFormatException
								System.out.println("Exception:"+e111.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}
							
							givenMortalityList_msg=givenMortalityList_msg+"" +
											"<tr>" +
												"<td BGCOLOR='#87AFC7'><font size=-2>"+productName+"</font></td>" +
												"<td BGCOLOR='#FFFF00'><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>" +
												"<td BGCOLOR='#4E9258'><font size=-2>"+m_AvlQty+"</font></td>" +
												"<td BGCOLOR='#66FFCC'><font size=-2>"+mortalityQty+"</font></td>" +
											"</tr>" 
												;
							TotalQty=TotalQty.add(mortalityQty);
							//if (mortality qty) > avlQty
							//System.out.println("TotalQty::"+TotalQty+"m_AvlQty:"+m_AvlQty);
							if(mortalityQty.compareTo(m_AvlQty)==1)
							{
								FDialog.error(m_WindowNo, form, "Error", "<font size=-2>Mortality Qty  must be less than or equal to avlQty for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]</font>");
								isEntered=false;// 29 July 09
								return;
							}
							if(mortalityQty.compareTo(Env.ZERO)<=0)
							{
								FDialog.error(m_WindowNo, form, "Error", "<font size=-2>Mortality Qty can not be less than/equal Zero for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]</font>");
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
				
				// 07 June 09
				String isPosted=isPosted();
				if(isPosted!=null && !isPosted.equals(""))
				{
					FDialog.error(m_WindowNo, form, "Error", isPosted);
					isEntered=false;// 29 July 09
					return ;
				}

				//System.out.println("isAtLeastOneSelected:::"+isAtLeastOneSelected);
				//boolean isSave=false; //12 July 09
				//boolean ask=FDialog.ask(m_WindowNo, form, givenProductList_msg);//25 JUne o9
				//System.out.println("isSave:: b4 "+isSave);
				givenMortalityList_msg=givenMortalityList_msg+"</table>";
				
				
				try {
					FDialog.ask(m_WindowNo, form,"", "" +givenMortalityList_msg, new Callback<Boolean>() {
						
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
											isSave=cmd_save();
										}
										else
										{
											info="Production Order Already Saved.";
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
								
								String errMsg="";//Muntasim 20 my 09
								try 
								{
									//04 June 09 
									//isSave=cmd_save();
									//System.out.println("isSave::"+isSave);
									if(isSave)
									{	
										if(info !=null && !info.equals(""))
										{
											//FDialog.info(m_WindowNo, form, info); //Muntasim 20 May 09
											if(info.contains("Error"))
											{
												//20 May code blocked
												//DB.rollback(false, trxName);
												if(trx !=null)
												trx.rollback();
												//deleteAllRecords();
											}
										}
										System.out.println("WBirdMortality.java-----Committing ...");
										//System.out.println("trxName:"+trxName+"Trx:"+trx);
										try 
										{
											//20 May code blocked
											//DB.commit(true, trxName);
											if(trx !=null)
											trx.commit(true);
											if(trx !=null)
											trx.close();
										} catch (IllegalStateException e1) 
										{
											e1.printStackTrace();
											System.out.println("e1:::"+e1.getMessage());
											errMsg="\n Error .Mortality internal use is not complete. [IllegalStateException].";
											if(trx !=null)
											trx.rollback();
										} catch (SQLException e2) 
										{
											e2.printStackTrace();
											System.out.println("e2:::"+e2.getMessage());
											errMsg="\n Error .Mortality internal use is not complete [SQLException].";
											if(trx !=null)
											trx.rollback();
										}
										// 12 July 09
										try
										{
											SessionManager.getAppDesktop().closeActiveWindow();
										}
										catch (Exception e3) 
										{
											System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
										}
									}
								} catch (Exception e11) 
								{
									e11.printStackTrace();
									System.out.println("e11"+e11.getMessage());
									errMsg="Error Mortality internal use is not complete[Exception].";
									if(trx !=null)
									trx.rollback();
								}
								catch(Error err)
								{
									System.out.println("err"+err.getMessage());
									errMsg="Error Mortality internal use is not complete [Exception].";
									if(trx !=null)
									trx.rollback();
								}
								finally
								{
									//Muntasim 20 May 09
									if(trx !=null)
									trx.close();
								}
								
								//Muntasim 20 May 09
								if(!errMsg.equals(""))
								{
									info=info+"\n"+errMsg;
								}
								if(info !=null && !info.equals(""))
								{
									FDialog.info(m_WindowNo, form, info);
								}
						}
					});
				} 
				catch (Exception e1) {
					
				}


				
				
				/*
				boolean ask=FDialog.ask(m_WindowNo, form, givenMortalityList_msg);
				//System.out.println("isSave after ::"+isSave);
				if(ask)
				{	
					// 12 July 09
					if(!isSave)
					{	
						isSave=cmd_save();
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
				}*/

				
			}
			else if(btnName !=null && btnName.equals("btnCancel"))
			{
				SessionManager.getAppDesktop().closeActiveWindow();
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

//				Textbox eggQty = (Textbox)m_EggQtyList.get(i);
//				if(isEggProduct)
//				{	
//					eggQty.setEnabled(selected);
//				}
//				else
//				{
//					eggQty.setEnabled(false);
//				}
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
	private boolean cmd_save() throws Exception
	{
		//System.out.println("cmd_save=========================");
		save_Mortality();
		return isSave;
	}	//	cmd_save

	/*
	 * 
	 * Save the Mortality
	 * 
	 */
	private void save_Mortality() throws Exception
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
				locatorName=locatorFieldKeyNamePair.getName();
			}
			if(locatorFieldvalue !=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			else
			{
			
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
	
	
			boolean isInventoryCreatedForMortality=false;
			
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMortalityQty=Env.ZERO;
			//validations
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					TotalQty=Env.ZERO;
					BigDecimal mortalityQty = new BigDecimal(((Textbox)m_MortalityQtyList.get(i)).getValue());
					TotalMortalityQty=TotalMortalityQty.add(mortalityQty);
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					TotalQty=TotalQty.add(mortalityQty);
				}
			}		
	
			String productName="";
			MProduct product1=null; 
			//start saving
			//	for all product lines
			int mInventoryForMortalityId=0;
			MInventory mInventoryForMortality=null;
	
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					product1 = new MProduct(Env.getCtx(),M_Product_ID,null);
					productName=product1.getValue();
					String newName="";
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
					int M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
					int M_AttributeSetInstanceTo_ID=M_AttributeSetInstance_ID;
					 
					BigDecimal QtyInternalUse=Env.ZERO;
					BigDecimal mortalityQty = new BigDecimal(((Textbox)m_MortalityQtyList.get(i)).getValue());
					String description="";
					int C_DocType_ID=0;
		
					 Timestamp nextMoveDate= (Timestamp)nextDateList.get(i);
					//internal use code start
					 mInventoryForMortality=null;
					 if(isInternalUseCreated.containsKey(nextMoveDate))
					 {
						 //System.out.println("isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
						 mInventoryForMortality=(MInventory)isInternalUseCreated.get(nextMoveDate);
					 }
					 else
					 {
						//System.out.println("ELSE ========isProductionOrderCreated.containsKey(nextMoveDate)"+isProductionOrderCreated.containsKey(nextMoveDate));
						//save MProduction 
						mInventoryForMortality=new MInventory(Env.getCtx(), 0, null);
						description="Mortality-"+now+"["+locatorName+"]";
						mInventoryForMortality.setDescription(description);
						//C_DocType_ID=144;//Material Physical Inventory doc type for GardenAdmin
						//C_DocType_ID=1000023;//Physical Inventory doc type for AdminKFG
						C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
						mInventoryForMortality.setC_DocType_ID(C_DocType_ID);
						mInventoryForMortality.setM_Warehouse_ID(M_Warehouse_ID);
						mInventoryForMortality.setApprovalAmt(Env.ZERO);
						mInventoryForMortality.setAD_Org_ID(AD_Org_ID);
						mInventoryForMortality.setMovementDate(nextMoveDate);//added 12 jan
						
						boolean isSaveInternalUse_Inventory=mInventoryForMortality.save();
						if(!isSaveInternalUse_Inventory)
						{
							System.out.println("InternalUse (Mortality)Inventory not saved");
						}
						isInventoryCreatedForMortality=true;
						mInventoryForMortalityId=mInventoryForMortality.get_ID();
						info=info+"Mortality InternalUse Doc No : "+mInventoryForMortality.getDocumentNo()+"\n";
						isInternalUseCreated.put(nextMoveDate, mInventoryForMortality);
					 }
					
					
					MInventoryLine mInventoryLine=null;
					int C_Charge_ID=0;
					boolean isSaveInternalUse_InventoryLine=false;
					String InventoryType="C";
					
					//Mortality qty
					QtyInternalUse=mortalityQty;
					//System.out.println("TotalMortalityQty::"+TotalMortalityQty+"===QtyInternalUse mortalityQty::"+QtyInternalUse+">>>>>>>"+QtyInternalUse.compareTo(Env.ZERO));
					if(QtyInternalUse.compareTo(Env.ZERO)==1)
					{	
						description="Mortality ";
						//Changed by shusmita from m_AvlQty to 0 on 2020-06-18
						mInventoryLine=new MInventoryLine(mInventoryForMortality,M_Locator_ID,M_Product_ID,M_AttributeSetInstance_ID,Env.ZERO,Env.ZERO);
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
							System.out.println("InternalUse(Mortality) InventoryLine not saved");
						}
					}
				}// if isSelectionSelected
			}//m_selectionList.size() for loop
	
			//start processes
	//		int AD_Proces_ID = 0;	
	//		int Record_ID=0;
	//		String parameterName="";
	//
	//		System.out.println("run process 1 start");
	//		//AD_Proces_ID = 107;	//	M_Inventory Process Run process
	//		parameterName="InventoryCountSet";
	//		if(mInventoryForMortalityId >0)
	//		{	
	//			String status = mInventoryForMortality.completeIt();
	//			mInventoryForMortality.setDocStatus(status);
	//			mInventoryForMortality.save();
	//		}
			
			System.out.println("run process 1 start");	
			Set entries = isInternalUseCreated.entrySet();
		    Iterator it = entries.iterator();
		    while (it.hasNext()) 
		    {
		      Map.Entry entry = (Map.Entry) it.next();
		      mInventoryForMortality=(MInventory)entry.getValue();
		      mInventoryForMortalityId=mInventoryForMortality.getM_Inventory_ID();
		      System.out.println("process for mInventoryForMortalityId:"+mInventoryForMortalityId);
		      if(mInventoryForMortalityId >0)
				{	
					String status = mInventoryForMortality.completeIt();
					mInventoryForMortality.setDocStatus(status);
					mInventoryForMortality.save();
				}
		    }
			System.out.println("run process 1 end\n\n\n\n\n\n======================================");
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
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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
				if(subStr2.equals("112") || subStr2.equals("114"))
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

	  
		private String isPeriodOpen(Timestamp nextMoveDate) throws Exception
		{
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
					//Ayesha 10/6/20
					//" M_Product_ID in ("+productIdStr+")" +
					//" AND m_locator_id in " +
					" b.M_Product_ID in ("+productIdStr+")" +
					" AND b.m_locator_id in " +
					//Ayesha 10/6/20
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
				//" min(mp.MovementDate)+1 as nextMovDate    "+
				" min(mp.MovementDate) as nextMovDate    "+ //22 June 10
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
			//" min(MovementDate)+1 as nextMovDate      "+
			" min(MovementDate) as nextMovDate      "+ // 22 June 10
			" from " +
			" m_transaction "+ 
			" where " +
			" AD_Client_ID="+AD_Client_ID+  
			" AND M_Locator_ID="+M_Locator_ID+
			" AND M_Product_ID="+productId+
			" AND m_attributesetinstance_id ="+attributesetInstanceFromId+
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
				MProductBOM[] bomLines = MProductBOM.getBOMLines(mProduct);
				for (int j = 0; j < bomLines.length; j++)
				{
					MProduct product = bomLines[j].getProduct();
					egg_M_Product_ID=product.get_ID();
					egg_product_id_str=""+egg_M_Product_ID;
				}
				String sql="";
					//get rows from m_productionline table
					sql=""+
					" select "+ 
					" pl.m_product_id ,to_char(max(mp.MovementDate),'YYYY-MM-DD') as movDate,"+
					//" max(mp.MovementDate)+1 as nextMovDate" +
					" max(mp.MovementDate) as nextMovDate" + // 22 June 10
					" ,split_part(attibIns.description,'_',1) as flockId   "+
					" from  "+
					" m_productionline pl,m_productionplan pp,m_production mp,m_attributesetinstance attibIns"+ 
					" where  "+
					" pl.m_productionplan_id =  pp.m_productionplan_id  and mp.m_production_id =  pp.m_production_id  AND "+ 
					" pp.m_locator_id="+M_Locator_ID+" and "+ 
					" pl.m_product_id in ("+egg_product_id_str+") AND  "+
					" pl.AD_Client_ID="+AD_Client_ID+"  "+
					" AND split_part(attibIns.description,'_',1) ='"+flockId+"'   "+
					" AND pl.m_attributesetinstance_id=attibIns.m_attributesetinstance_id" +			
					" group by pl.m_product_id ,split_part(attibIns.description,'_',1) "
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
							m_product_id=rs.getString(1);
							movDate=rs.getString(2);
							nextMovDate=rs.getTimestamp(3);
							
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
	 * 19 Aug 09
	 * get all products with attribute set instance id
	 */
	public ArrayList getProductList1(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
		"SELECT"+ 
		" s.M_Product_ID,max(p.Value),max(p.Name),"+ //1.2.3
		" sum(coalesce( s.qtyonhand ,0)) AS avlQty , "+ //4
		" sum (s.qtyonhand) as qtyonhand, "+ //5
		//-- Instance
		" s.M_AttributeSetInstance_ID,asi.description"+ //6,7
		//" FROM M_Storage s"+
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get filter by product category Bird
		" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id =1000058) "+ //Bird
		" WHERE " +
		//get data by organization and location
		" s.AD_Org_ID="+AD_Org_ID+" " +
		" AND s.M_Locator_ID="+M_Locator_ID+" " +
		" AND s.AD_Client_ID="+AD_Client_ID+"" +
		" AND substr(p.Value,7) !='C' " + //without C products
		" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description"+
		" having sum(coalesce( s.qtyonhand ,0)) > 0 " +
		//" order by max (p.Value),split_part(asi.description,'_',1),sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0))"+
		 "");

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
					line.add(rs.getString(7));             //  2-attrib from     //===========line2[attrib set from]
					line.add(rs.getString(4));      //  3-Qty available    		//============line3[available qty]
					line.add(rs.getString(6));      							//============line4[attrib set from id]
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
}
