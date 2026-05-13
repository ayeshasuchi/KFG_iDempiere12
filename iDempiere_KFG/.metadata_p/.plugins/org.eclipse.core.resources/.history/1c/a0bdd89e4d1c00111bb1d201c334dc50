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
 * @date	June 22 , 2010
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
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
//import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WPAttributeEditor2;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.editor.WViewExtraProductEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.ConvertToKg;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.MAttribute;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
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
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * unused packages
 * 
import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProductCategory;
import java.util.Enumeration;
import org.adempiere.webui.component.GridFactory;
 * */

/*
 * 
 *
 *  This WConvertToKg is for Broiler production(copied from WConvertCulllBirdInKg is for production firm)
 * @version v 1.0   beta  2010/02/08 03:30 PM  Muntasim
 * @version v 1.1   beta  2010/02/10 05:37 PM  Muntasim
 * @version v 1.2   beta  2010/04/04 11:41 AM  Muntasim
 * @version v 1.2.1 beta  2010/04/05 11:30 AM  Muntasim
 * @version v 1.2.2 beta  2010/04/07 04:43 PM  Muntasim
 * @version v 1.2.3 beta  2010/04/27 03:53 PM  Muntasim
 * @version v 2.0   beta  2010/06/22 11:13 AM  Muntasim
 * @version v 2.0.1 beta  2010/07/04 10:19 AM  Muntasim
 * 
 * 
 */
public class WConvertToKgAVG extends ConvertToKg implements IFormController,EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WConvertToKgAVG.class);
	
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
	String trxName="KCnvrtToKg"; //18 Nov 09
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor2>	m_attributesetInsList = new ArrayList<WPAttributeEditor2>();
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
	/**	List of Egg quantities		*/
	private ArrayList<Textbox>		CovertedList = new ArrayList<Textbox>();

	private String info="";

	HashMap extraproduct_hm=new HashMap();
	String productinPlanId_str="";
	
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
	HashMap givenProductList_hm=new HashMap();
	////////////////////////////
	int statusID=0;
	HashSet productIDList =new HashSet();
	HashSet attibuteSetInstanceIDList =new HashSet();
	
	HashMap isProductionOrderCreated=new HashMap();
	ArrayList productionOrderIDList =new ArrayList();
	HashSet flockIDList =new HashSet();
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v 3.0.0 beta 2010/07/04"; //04 July 10 10.20 AM
	private WDateEditor dateField = new WDateEditor();
	private Label dateLabel = new Label("Conversion Date:");
	/////////////////////////////////////////////////////////////
	
	public WConvertToKgAVG()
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
		
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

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
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09

		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");
		
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout =new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setStyle("width:250px");
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		locatorField.setStyle("width:250px");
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
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout =new Grid();
		

		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:250px");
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
		locatorField.setStyle("width:250px");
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
	}	//	createSelectionPanel1

	
	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	private void createSelectionPanel2()
	{
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		wareHouseLabel.setValue("WareHouse");
		//Caption caption = new Caption(Msg.translate(Env.getCtx(), "Location Selection"));
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout =new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		
		row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setStyle("width:250px");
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
		locatorField.setStyle("width:250px");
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
		m_attributesetInsFromList.clear();
		m_BirdQtyList.clear();
		CovertedList.clear();

		m_attributesetInsFromList.clear();
		extraproduct_hm.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		attibuteSetInstanceIDList.clear();// 20 June 09
		productIDList.clear();// 20 June 09
		productionOrderIDList.clear();// 21 June 09
		
		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:60%; width:98%;  position:absolute;  overflow:auto;background:#F5F5F5");
		form.appendChild(grpSelectProd);
		//this.appendChild(confirmPanel);
		confirmPanel.setStyle("height:15%; width:20%; position:absolute; left:35%; top:90.2%; overflow:auto");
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
		productList=this.getProductList(AD_Org_ID,M_Locator_ID);

		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			Label t=new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);
			t=new Label("Product");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("ExistingAttrib");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,4);
			t=new Label("NewAttrib");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,4);
			t=new Label("AvlQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("BirdQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			t=new Label("Total Converted In KG");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:98%; width:98%; overflow:auto");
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
				// 20 june 10
				/*
				 * Rifat block for requesting Shohorab bai.
				 * 13 Dec 2014
				 * 
				" SELECT  "+
				" max(s.M_Product_ID),max(p.Value),max(p.Name),"+ //1.2.3
				" sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS avlQty , "+ //4
				" sum (s.qtyreserved) as qtyReseved , " + //5
				" max(s.M_AttributeSetInstance_ID),max(asi.description)" +//6,7
				" FROM M_Storage s   "+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)   "+
				" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id AND pc.m_product_category_parent_id in (1000058)) "+ //Bird
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				" WHERE   "+
				"      s.AD_Org_ID    = "+ AD_Org_ID    +
				" AND  s.M_Locator_ID = "+ M_Locator_ID +
				" AND  s.AD_Client_ID =" + AD_Client_ID +
				" group by s.M_AttributeSetInstance_ID,asi.description , s.M_Product_ID "+
				" having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) <> 0 or sum (s.qtyreserved) <> 0 " +
				" order by max (p.Value)"
				*/
				"SELECT"+
					" s.M_Product_ID, max(p.Value), max(p.Name), coalesce(sum( s.qtyonhand), 0) AS avlQty,"+
					" sum(s.qtyonhand) as qtyonhand , s.M_AttributeSetInstance_ID, max(asi.description)"+
				" FROM "+
					" M_StorageOnhand s"+
					" JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
					" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)"+
				" WHERE"+
					" s.M_Locator_ID =  "+M_Locator_ID+
					" and s.m_product_id in(select m_product_id from m_product pp where pp.m_attributeset_id in(1000001, 1000002))"+
					" AND s.AD_Client_ID ="+AD_Client_ID+
					" AND s.AD_Org_ID = "+AD_Org_ID+
				" group by s.M_Locator_ID, s.M_Product_ID, s.M_AttributeSetInstance_ID"+
				" having sum(coalesce(s.qtyonhand ,0)) <> 0"+
				" order by max(p.Value)" 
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
					line.add("0");		//===========line5[reserved qty]
					       
					data.add(line);
					
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(6);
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
	
	public BigDecimal isAvailableProducts(int AD_Org_ID,int M_Locator_ID,int m_M_Product_ID,int M_AttributeSetInstance_ID1)
	{
		StringBuffer sql = new StringBuffer("");
		BigDecimal avalQty=Env.ZERO;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append(
				" SELECT"+ 
				" 	coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + //2 19 Nov 09
				" 	FROM M_StorageOnhand s"+
				" WHERE " +
				" 	s.M_Locator_ID="+M_Locator_ID+
				" 	AND s.M_Product_ID=" +m_M_Product_ID+
				" 	AND s.M_AttributeSetInstance_ID =" +M_AttributeSetInstance_ID1
				);

				
		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					avalQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("data::"+data);
		return avalQty;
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
//		 VPAttribute1 productAttribute=null;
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
		productRow =productRows.newRow();
		
		m_productLine++;
		//select 
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		//	Add to List & display
		int M_Product_ID=product.get_ID();
		String productName=product.getValue();
		boolean isEnabled=true;
		if(productName !=null && productName.endsWith("333"))
		{
			 isEnabled=false;
			 cb.setEnabled(isEnabled); 
		}
		m_productList.add (new Integer(M_Product_ID));
		MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		//add product Name
		Label label = new Label(productName);
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,2);
		
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setTooltiptext(attributesetInstanceFromId);
		productRow.appendCellChild(labelAttributesetInstanceFrom,4);
		m_attributesetInsFromList.add(attributesetInstanceFromId);

		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 WPAttributeEditor2 productAttribute=null;// 02 July 09
		 int M_AttributeSet_ID=0;
		 //Get product for the attribute set
		String newName="";
		try 
		{
			newName = getNewName(productName,true);
		} catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		 System.out.println("productName::"+productName+"newName::"+newName);
		 MProduct[] productList = MProduct.get (Env.getCtx(),"value='"+newName+"'",null);
		 MProduct mProduct=null;
		 try
		 {
			 if(productList !=null && productList.length >0) 
			 {
				 mProduct=productList[0];
				 mProduct.setM_Locator_ID(M_Locator_ID);
				 System.out.println(mProduct.toString());
				 cb.setEnabled(true);
			 }
			 else
			 {
				System.out.println("productList is null No Meat Product Found for :"+productName);
				cb.setEnabled(false);
//				FDialog.error(m_WindowNo, this, "Error", "No Meat Product Found for :"+productName);
//				isEntered=false;// 29 July 09
//				return ;
			 }
		} catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		 ArrayList attribUse=new ArrayList();
		 //mProduct.setM_Locator_ID(M_Locator_ID); // 05 Apr
		 //MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		 
		 MAttributeSet mAttributeSet1=null;
		 //Get meat product attributeset
		 if(mProduct !=null)
		 {	 
			 	mAttributeSet1=mProduct.getAttributeSet();
		 }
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
			 productRow.appendCellChild(productAttribute.getComponent(),4);
		 }
		 else
		 {
			 productRow.appendCellChild(new Label(""),4);
		 }
		productAttribute.setReadWrite(isEnabled);
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		//add mov qty 
		Textbox birdQty = new Textbox();
		birdQty.setValue("0");
		birdQty.setEnabled(isEnabled);/////-------------------------tik koroo
		birdQty.setWidth("40px");
		productRow.appendCellChild(birdQty,2);
		m_BirdQtyList.add(birdQty);

		//add convertedToKg
		Textbox convertedKg= new Textbox();
		convertedKg.setValue("0"); //27 Apr 10
		convertedKg.setEnabled(selected);
		convertedKg.setWidth("60px");
		convertedKg.setEnabled(isEnabled);
		productRow.appendCellChild(convertedKg,2);
		CovertedList.add(convertedKg);

		//Muntasim 19 July 09
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
			birdQty.setEnabled(false);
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
			//enableOK();
			
		}	//	JCheckBox or JRadioButton
		//	OK
		else if (source instanceof Button)
		{
			String btnName="";
			Button btn=(Button)source;
			btnName=btn.getName();
			
			if(btnName !=null && btnName.equals("btnOk"))
			{
				//isEntered=false;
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
				Timestamp DateTrx = (Timestamp)dateField.getValue();
				String isPeriodOpen=isPeriodOpen(DateTrx);
				if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
				{
					isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
					isEntered=false;// 29 July 09
					return ;
				}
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

						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);

						//09 Sep 09
						MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
						String mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();

						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getValue();
						 String newName="";
						 boolean isConvertToKg=true;
						 newName=getNewName(productName,isConvertToKg);
						 MProduct mProduct=null; // 05 Apr 10
						 if(newName.equals("youngBird"))
						 {
							FDialog.error(m_WindowNo, form, "Error", "Minimum age for ConvertToKg is atleast 23 days.Product:"+productName+"["+mAttributeSetInstanceFromDesc+"].");
							isEntered=false;// 29 July 09
							return;
						 }
						 else
						 {
							 System.out.println("productName::"+productName+"newName::"+newName);
							 MProduct[] productList = MProduct.get (Env.getCtx(),"value='"+newName+"'",null);
							 //MProduct mProduct=null;
							 if(productList !=null && productList.length >0) 
							 {
								 mProduct=productList[0];
								 System.out.println(mProduct.toString());
							 }
							 else
							 {
								System.out.println("productList is null No Meat Product Found for :"+productName);
								FDialog.error(m_WindowNo, form, "Error", "No Meat Product Found for :"+productName);
								isEntered=false;// 29 July 09
								return;
							 }
						 }

						 // 11 jan added
						 //if attributeset instance is manditory
						 	int M_AttributeSetInstance_ID1 =0;
						    if(mProduct !=null)
							//if(product1 !=null) // 05 Apr 10
							{	
								// MAttributeSet mAttributeSet=product1.getAttributeSet();
						    	MAttributeSet mAttributeSet=mProduct.getAttributeSet(); // 05 Apr 10
								 if(mAttributeSet !=null && mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute())
								 {	 
									 Object m_attributesetInsValue1=null;
									 m_attributesetInsValue1 = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
										M_AttributeSetInstance_ID1 =0;
										if(m_attributesetInsValue1 !=null)
										{	
											M_AttributeSetInstance_ID1 = Integer.valueOf( m_attributesetInsValue1+"").intValue();
										}
										if(M_AttributeSetInstance_ID1 ==0)
										{
											FDialog.error(m_WindowNo, form, "FillMandatory", "Attributeset Instance for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
											isEntered=false;// 29 July 09
											return;
										}
								 }
							}
							BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
							String m_AvlQty_str= (String)m_AvlQtyList.get(i);
							BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

							try
							{
								if(!isIntegerValue(birdQty))
								{
									FDialog.error(m_WindowNo, form, "Error", "Please enter Correct Bird Qty.");
									isEntered=false;// 29 July 09
									return;
								}
							}
							catch(Exception e1)
							{
								//NumberFormatException
								System.out.println("Exception:"+e1.getMessage());
								FDialog.error(m_WindowNo, form, "Error", "Give correct Bird Qty Entry for for "+product1.getValue()+"["+mAttributeSetInstanceFromDesc+"]");
								isEntered=false;// 29 July 09
								return;
							}

							if(birdQty.compareTo(Env.ZERO)<=0)
							{
								FDialog.error(m_WindowNo, form, "Error", "Bird qty can not be less than/equal Zero .["+product1.getName()+"-\n"+product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
								isEntered=false;// 29 July 09
								return;
							}
							if(birdQty.compareTo(m_AvlQty)==1)
							{
								FDialog.error(m_WindowNo, form, "Error", "Bird Qty must be less than/equal BirdQty in shed for "+productName+"["+mAttributeSetInstanceFromDesc+"].");
								isEntered=false;// 29 July 09
								return;
							}	 
							BigDecimal convertedKg= new BigDecimal(((Textbox)CovertedList.get(i)).getValue());
							if(convertedKg.compareTo(Env.ZERO)<=0)
							{
								FDialog.error(m_WindowNo, form, "Error", "conversionRate can not be less than/equal Zero .["+product1.getName()+"-\n"+product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
								isEntered=false;// 29 July 09
								return;
							}
							BigDecimal maxRate=new BigDecimal("10");
							BigDecimal convertionRate = Env.ZERO;
							//03 July 10
							try
							{
								convertionRate=convertedKg.divide(birdQty, 10, BigDecimal.ROUND_HALF_UP);
							}
							catch(Exception conversionRateEx)
							{
								System.out.println("conversionRateEx::"+conversionRateEx);
								FDialog.error(m_WindowNo, form, "Error", "["+product1.getName()+"-\n"+product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc+"Error:"+conversionRateEx);
								isEntered=false;// 29 July 09
								return;
							}
							System.out.println("conversionRate:::"+convertionRate);
							if(convertionRate.compareTo(maxRate)>=0)
							{
								FDialog.error(m_WindowNo, form, "Error", "conversionRate can not be greater than ten .["+product1.getName()+"-\n"+product1.getValue()+""+"]-"+mAttributeSetInstanceFromDesc);
								isEntered=false;// 29 July 09
								return;
							}
							
							/**
							 * Rifat Added 17 nov 2015
							 * for inventory checking
							 */
							String m_attributesetInsFromId_str1= (String)m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId1=Integer.parseInt(m_attributesetInsFromId_str);
							BigDecimal avalQtyNow=isAvailableProducts(AD_Org_ID,M_Locator_ID,product1.get_ID(),m_attributesetInsFromId1);
							if(avalQtyNow.compareTo(birdQty)==-1)
							{
								FDialog.error(m_WindowNo, form, "Error", "Bird Qty must be less than/equal BirdQty in shed." +
										"<br> Product (" +product1.getValue()+") "+product1.getName()+
										"<br> Available Qty : " +avalQtyNow+
										"<br> Entered Qty  : " +birdQty+
										"<br> Shortage Qty :" +avalQtyNow.subtract(birdQty));
								isEntered=false;
								return;
							}
							//end Rifat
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
							 m_attributesetInsValue = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
							 if(m_attributesetInsValue !=null)
							 { 
								// M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();

								 //=======try catch block Added by shusmita on 2020-06-12 
								 try {
									 M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
								 }
								 catch(Exception e1) {
									 M_AttributeSetInstance_ID=0;
								 }
								//====End by shusmita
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
							}
						}
						
						System.out.println("mAttributeSetInstanceToDesc::"+mAttributeSetInstanceToDesc);
						
						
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
							//05 Aprl 10
							if(!firstVal_from.equals(firstVal_to))
							{
								FDialog.error(m_WindowNo, form, "Error", "FlockID is not same for product :"+productName+"\nPlease select correct FlockID. ");
								isEntered=false;// 29 July 09
								return;
							}
						}
						// 4 July 09
						 String key=productName+"#"+mAttributeSetInstanceFromDesc+"#"+mAttributeSetInstanceToDesc;
						 BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
						 BigDecimal convertedKg = new BigDecimal(((Textbox)CovertedList.get(i)).getValue());
						 Vector v=new Vector();
						 v.add(0,""+birdQty);
						 v.add(1,""+convertedKg);
						 selectedMap.put(key, v);
					}
				}

				//25 June 09
				String msg1="<br><b><font size=1>Confirm Production Qty.</font></b>";
				String selectedMsg="";
				BigDecimal total_convertedToKg_b=Env.ZERO;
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
						String convertedKg=(String)v.get(1);
						BigDecimal birdQty_b=new BigDecimal(birdQty);
						BigDecimal convertedToKg_b=new BigDecimal(convertedKg);
						//BigDecimal convertionRate=convertedToKg_b.divide(birdQty_b);
						// 04 July 10
						BigDecimal convertionRate=Env.ZERO;
						try
						{
							convertionRate=convertedToKg_b.divide(birdQty_b, 10, BigDecimal.ROUND_HALF_UP);
						}
						catch(Exception conversionRateEx)
						{
							System.out.println("conversionRateEx::"+conversionRateEx);
							FDialog.error(m_WindowNo, form, "Error", "["+product1.getName()+"-\n"+product1.getValue()+""+"]-Error:"+conversionRateEx);
							isEntered=false;// 29 July 09
							return;
						}

						total_convertedToKg_b=total_convertedToKg_b.add(convertedToKg_b);
						if(toAttrib==null || toAttrib.equals("null"))
						{
							toAttrib="";
						}
						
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
								"<tr><td align='right'><font size=1>ConvertionRate:</font></td><td><font size=1>"+convertionRate+"</font></td></tr>" +
								"<tr><td align='right'><font size=1>Meat[Kg]:</font></td><td><font size=1>"+convertedToKg_b+"</font></td></tr>" +
								"</table>" +
							"</td>" +
						"</tr>";
						System.out.println("givenProductList_hm::"+givenProductList_hm);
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
					}//iterator. hasNext() while loop end
					selectedMsg=selectedMsg+"" +
					"<tr>" +
						"<td colspan=3><font size=-2>Total ConvertedToKg:"+total_convertedToKg_b+"</font></td>" +
					"</tr>" ;

					selectedMsg=msg1+""+
					"<table border='1'>" +selectedMsg+"</table>" ;
				}// selectedMap !=null  if end

		
			try {
				FDialog.ask(m_WindowNo, form,selectedMsg, new Callback<Boolean>() {
					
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
										

										String errMsg="";//Muntasim 20 my 09
										try 
										{
											System.out.println("isSave::"+isSave);
											if(isSave)
											{	
												if(info !=null && !info.equals(""))
												{
													if(info.contains("Error"))
													{
														trx.rollback();
														deleteAllRecords();
													}
												}
												System.out.println("WConvertToKG Production.java-----Committing ...");
												System.out.println("trxName:"+trxName+"Trx:"+trx);
												try 
												{
													trx.commit(true);
													trx.close();
												} catch (IllegalStateException e1) 
												{
													e1.printStackTrace();
													System.out.println("e1:::"+e1.getMessage());
													errMsg="\n Error .Production order is not complete. [IllegalStateException].";
													trx.rollback();
												} catch (SQLException e2) 
												{
													e2.printStackTrace();
													System.out.println("e2:::"+e2.getMessage());
													errMsg="\n Error .Production order is not complete [SQLException].";
													trx.rollback();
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
										} catch (Exception e11) 
										{
											e11.printStackTrace();
											System.out.println("e11"+e11.getMessage());
											errMsg="Error Production order is not complete[Exception].";
											if(trx !=null)
											trx.rollback();
										}
										catch(Error err)
										{
											System.out.println("err"+err.getMessage());
											errMsg="Error Production order is not complete [Exception].";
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
							else
							{
								isEntered=false;// 29 July 09
								return ;
							}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
				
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
//		for (int i = 0; i < m_selectionList.size(); i++)
//		{
//			if (source == m_selectionList.get(i))
//			{
//				boolean selected = isSelectionSelected(source);
//				 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
//				 MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
//				 String productName=product1.getValue();
//				return;
//			}
//		}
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
	private boolean cmd_save() throws Exception
	{
		save_Production();
		return isSave;
	}	//	cmd_save

	/*
	 * 
	 * Save the production
	 * 
	 */
	private void save_Production() throws Exception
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
			Timestamp DateTrx = (Timestamp)dateField.getValue();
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
			else
			{
			}

			String productName="";
			MProduct product1=null; 
			
			//start saving
			//	for all product lines
			boolean isProductionCreated=false;
			MProduction mp =null;
			//int M_Production_ID=0;
			//System.out.println("m_selectionList.size():::"+m_selectionList.size());
			int productionPlanLine=0;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					 productName=product1.getValue();
					 String newName="";
					 boolean isConvertToKg=true;
					 newName=getNewName(productName,isConvertToKg);
					 Object m_attributesetInsValue = null;
					 int M_AttributeSetInstance_ID=0;
					 
					 if(m_attributesetInsList.get(i) !=null)
					 {	 
						 m_attributesetInsValue = (Object)((WPAttributeEditor2)m_attributesetInsList.get(i)).getValue();
						 if(m_attributesetInsValue !=null)
						 { 
							 //=======try catch block Added by shusmita on 2020-06-12 
							// M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();

							 try {
								 M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();

							 }
							 catch(Exception e1) {
								 M_AttributeSetInstance_ID = 0; 
							 }
							 //====End by Shusmita
						 }
					 }

					 BigDecimal birdQty = new BigDecimal(((Textbox)m_BirdQtyList.get(i)).getValue());
					 BigDecimal covertedToKg= new BigDecimal(((Textbox)CovertedList.get(i)).getValue());
					 
					 MProduct[] productList = MProduct.get (Env.getCtx(),"value='"+newName+"'",null);
					 if(productList !=null && productList.length >0) 
					 {
						 MProduct mProduct=productList[0];
						 int M_Product_ID=mProduct.getM_Product_ID();
						 mp =null;
						 int M_Production_ID=0;
						 if(isProductionOrderCreated.containsKey(DateTrx))
						 {
							 mp=(MProduction)isProductionOrderCreated.get(DateTrx);
							 M_Production_ID=mp.getM_Production_ID();
						 }
						 else
						 {
							//save MProduction 
							M_Production_ID=0;
							mp=new MProduction(Env.getCtx(),M_Production_ID,null);
							String productionName="production-"+now;
							mp.setName(productionName);
							mp.setMovementDate(DateTrx);
							mp.setIsCreated(true);
							mp.setAD_Org_ID(AD_Org_ID);
							boolean isSaveProduction=mp.save();
							M_Production_ID=mp.getM_Production_ID();
							isProductionCreated=true;
							info=info+M_Production_ID+"["+productionName+"]\n";
							//Muntasim 21 may 09
							if(!isSaveProduction)
							{
								info="Error :Not Saved Production";
							}
							else
							{
								mp.setDescription(M_Production_ID+"["+productionName+"]");
								mp.save();
							}
							isProductionOrderCreated.put(DateTrx, mp);
						 }
								 
						int lineCount = 0;
						int Line=0;
						int M_ProductionPlan_ID=0;
						//save MProductionPlan
						MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,null);
						mprodPlan.setM_Production_ID(M_Production_ID);
						mprodPlan.setM_Product_ID(M_Product_ID);
						mprodPlan.setM_Locator_ID(M_Locator_ID);
						m_qty =covertedToKg;
						mprodPlan.setProductionQty(m_qty);
						mprodPlan.setAD_Org_ID(AD_Org_ID);
						productionPlanLine=productionPlanLine+10;
						mprodPlan.setLine(productionPlanLine);
						boolean isSaveProductionPlan=mprodPlan.save();
						M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
						productinPlanId_str=productinPlanId_str+M_ProductionPlan_ID+",";
						
						//save MProductionLine
						//insert product to be produced
						int M_ProductionLine_ID=0;
						MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Product_ID(M_Product_ID);
						mprodLine.setM_Locator_ID(M_Locator_ID);
						mprodLine.setMovementQty(m_qty);
						mprodLine.setProcessed(false);
						mprodLine.setAD_Org_ID(AD_Org_ID);
						mprodLine.setDescription("M_Production_ID="+M_Production_ID);//Muntasim 21 May 09
						//mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID); //05 Apr 10
						Line=Line+100;
						mprodLine.setLine(Line);
						mprodLine.save();
	
						//if it is broiler then 333 as plus qty and the other as minus qty
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
						M_ProductionLine_ID=0;
						mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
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
						}
						else
						{
							System.out.println("Line not saved");
						}
					 }//if productList !=null 
					 else
					 {
						 info="Error :Production Product Not found";
					 }
				}// if isSelectionSelected
			}//m_selectionList.size() for loop

			//System.out.println("isProductionOrderCreated::"+isProductionOrderCreated);
			//15 June 09
			Set entries = isProductionOrderCreated.entrySet();
		    Iterator it = entries.iterator();
		    while (it.hasNext()) 
		    {
		      Map.Entry entry = (Map.Entry) it.next();
		      mp=(MProduction)entry.getValue();
		      int M_Production_ID=mp.getM_Production_ID();
		      productionOrderIDList.add(""+M_Production_ID);
		      System.out.println("M_Production_ID:::::::::::::::"+M_Production_ID);
		      	trx=null;
				trx = Trx.get(Trx.createTrxName(trxName), true);
				String retMsg="";
				System.out.println("run process 1 start================================================");
				KFGProductionProcess productionProcess=new KFGProductionProcess();
				retMsg=productionProcess.productionProcess(M_Production_ID, trx);
				//System.out.println("retMsg::"+retMsg);
				if(retMsg !=null && !retMsg.equals("OK"))
				{
					info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
				}
				else
				{
					try 
					{
						trx.commit(true);
						trx.close();  ///--------------closed at 23 dec bikal 5 ta
					} catch (IllegalStateException e1) 
					{
						System.out.println("illegalexcep::"+e1.getMessage());
						e1.printStackTrace();
						trx.rollback();
					} catch (SQLException e1) 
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
				}
				System.out.println("run process 1 end\n\n\n\n\n\n======================================\n\n\n\n\n\n");
		    }//while end
			isSave=true; // 12 July 09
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
			else
			{
			}
	
			if((""+name).equals("M_Locator_ID"))
			{
				M_Locator_ID=Integer.parseInt((""+value));
			}
			else
			{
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
	
	
	/*
	 * get the new product name
	 * 
	 */
	private String getNewName(String productName,boolean isConvertToKg) throws Exception
	{
		String newProductName="";
		int subStr2IntVal=0;
		String subStr1="",subStr2="",subStr3="";
		String paddingString="";
		 try
		   {
				subStr1=productName.substring(0, 3);
				subStr2=productName.substring(3, 6);
				subStr2IntVal=Integer.parseInt(subStr2);
				if(isConvertToKg)
				{
					/**
					 * Rifat Added Dec 13 2014 
					 * if Bird adult 999 then produce 333 meat
					 * if Bird age <24 then error
					 * if Bird not adult, then  produce 444 meat
					 *
					 */
					if(subStr2IntVal == 999) 
					{	
						paddingString="333";
						newProductName=subStr1+paddingString+subStr3;
					}
					else if(subStr2IntVal > 22) 
					{	
						paddingString="444";
						newProductName=subStr1+paddingString+subStr3;
					}
					else
					{
						newProductName="youngBird";
					}
				/**
				 * Rifat Blocked Dec 13 2014 
				 *
					if(subStr2IntVal > 23) 
					{	
						paddingString="333";
						newProductName=subStr1+paddingString+subStr3;
					}
					else
					{
						newProductName="youngBird";
					}
					*/
				}
				else
				{	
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
					+ " WHERE M_ProductionPlan_ID in " //M_ProductionLine_ID in " //by ayesha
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
					//Ayesha
					//" M_Product_ID in ("+productIdStr+")" +
					//" AND m_locator_id in " +
					" b.M_Product_ID in ("+productIdStr+")" +
					" AND b.m_locator_id in " +
					//Ayesha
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
		

		public ArrayList getProductList1(int AD_Org_ID,int M_Locator_ID)
		{
			ArrayList data=new ArrayList();
			StringBuffer sql = new StringBuffer("");
			
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

			sql = new StringBuffer("");
			sql.append(
			"SELECT"+ 
			" s.M_Product_ID,max(p.Value),max(p.Name),"+ //1.2.3
			" sum(coalesce(s.qtyonhand ,0)) AS avlQty , "+ //4
			" sum (s.qtyonhand) as qtyonhand, "+ //5
			//-- Instance
			" s.M_AttributeSetInstance_ID,asi.description"+ //6,7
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
		String shortage_msg="";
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
				
				/**
				 * Rifat Added 17 nov 2015
				 * for inventory checking
				 */
				BigDecimal avalQtyNow=isAvailableProducts(AD_Org_ID,M_Locator_ID,
						product1.get_ID(),m_attributesetInsFromId);
				if(avalQtyNow.compareTo(birdQty)==-1)
				{
					shortage_msg="<font color='red'>Insufficient inventory,Can not continue." +
							"<br> Product (" +product1.getValue()+") "+product1.getName()+
							"<br> Available Qty : " +avalQtyNow+
							"<br> Entered Qty  : " +birdQty+
							"<br> Shortage Qty :" +avalQtyNow.subtract(birdQty)+
							"</font>";
					break;
				}
				//end Rifat
				
			}
		}
		return shortage_msg;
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
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
}
