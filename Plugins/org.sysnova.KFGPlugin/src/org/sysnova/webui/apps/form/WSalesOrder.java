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
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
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
import org.adempiere.webui.editor.WNumberEditor;
 
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.SalesOrder;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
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
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

//##################### Start: T20 ##################
/*
 * unused package
import org.adempiere.webui.panel.ADTabpanel;
import org.compiere.apps.ADialog;
import org.compiere.apps.ALayoutConstraint;
import org.compiere.apps.ProcessCtl;
import org.compiere.grid.ed.VAddProductDialog;
import org.compiere.grid.ed.VLocator;
import org.compiere.grid.ed.VNumber;
import org.compiere.grid.ed.VPAttribute1;
import org.compiere.swing.CLabel;
import org.jfree.ui.HorizontalAlignment;
import org.zkoss.zul.Separator;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Intbox;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Caption;
import org.zkoss.zk.ui.DesktopUnavailableException;
import org.zkoss.zk.ui.Executions;
import org.compiere.util.NamePair;
import org.compiere.process.ProcessInfo;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLocatorLookup;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.GridTable;
import org.compiere.model.GridWindow;
import org.compiere.model.GridWindowVO;
import org.compiere.model.GridFieldVO;
import org.adempiere.webui.editor.WLocatorEditor;

import javax.swing.JCheckBox;
import javax.swing.table.AbstractTableModel;

import java.math.RoundingMode;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.editor.WPAttributeEditor;
//import org.adempiere.webui.component.WStatusBar;
import org.sysnova.webui.editor.WAddProductEditor;
import org.adempiere.webui.component.NumberBox;

//import org.zkforge.yuiext.grid.Column;
//import org.zkforge.yuiext.grid.Columns;
//import org.zkforge.yuiext.grid.Grid;
//import org.zkforge.yuiext.grid.Row;
//import org.zkforge.yuiext.grid.Rows;
*/
//##################### End: T20 ####################

/*
 * 
 * This WInternalProductMovement is for inter organization product Movement
 * @version v 1.0   2009/08/04 10:27 AM  Muntasim@Sysnova
 * @version v 1.1   2009/09/02 09:03.28 PM
 * @version v 1.2   2009/09/06 12:22 AM
 * @version v 1.3   2009/11/16 11:30 AM
 * @version v 1.3.1 2009/11/19 03:21 PM
 * @version v 1.3.2 2010/12/23 01:30 PM  Masud@Sysnova
 * @version v 1.3.3 2011/02/06 12:30 PM  Muntasim
 */
public class WSalesOrder extends SalesOrder implements IFormController,EventListener<Event> , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	BigDecimal qty=Env.ZERO;
	BigDecimal a=Env.ZERO;
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	private int C_BPartner_Location_ID=0;
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	BigDecimal amt;
	int tax_id=0;;
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInternalProductMovement.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList productList1 = new ArrayList();
	private ArrayList m_selectionList1 = new ArrayList();
	/**	List of all quantities		*/
	private ArrayList<BigDecimal> m_qtyList = new ArrayList<BigDecimal>();
	private ArrayList<BigDecimal> m_amtList = new ArrayList<BigDecimal>();
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<Textbox> amtList = new ArrayList<Textbox>();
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
	private Groupbox grpTotalPanel = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer            */
	private GridTab m_mTab = null;
	/** Other parameters   */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName="InternalProductMovement";
	String trxName="KInPrdMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int M_Locator_ID1=0;
	private int priceList_ID=0;
	private int vat_ID=0;
	private int productCategory_ID=0;
	Vector productLine1=new Vector();
	Vector qtyVector=new Vector();
	

	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList	m_locatorList = new ArrayList();
	ArrayList productList =new ArrayList();
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();
	private Listbox bpField = new Listbox();
	private Listbox priceListField = new Listbox(); 
	
	private Label subtotLabel = new Label();
	private Label totLabel = new Label();
	private Label vatLabel = new Label();
	private Label vatValueLabel = new Label();
	private Label vatValueLabel1 = new Label();
	private Label totValueLabel = new Label();
	private Label gndValueLabel = new Label();
	private Label totalValueLabel = new Label();
	private Listbox vatField = new Listbox();
    
	private WSearchEditor bpartnerSearch = null;
	private WNumberEditor productAmount = new WNumberEditor();
	private ArrayList numberBox = new ArrayList();
	//private ArrayList<WNumberEditor> numberBox = new ArrayList<WNumberEditor>();
	
	
	//Grid productLayout = GridFactory.newGridLayout();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Label dateLabel1 = new Label();
	private WDateEditor dateField1 = new WDateEditor();
	
	KeyNamePair[] locatorKeyNamePair ;
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 1.3.1 2009/11/19"; //19 Nov 09 03:21 PM
	String versionNo="v 1.3.3 2011/02/06"; // 06 Feb 11 12:30 PM 
	int M_Movement_ID=0; // 01 Sep 09
	private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Listbox productCategoryField = new Listbox();//08 Nov 09

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat();
	private boolean isSalseOrder=false;
	/////////////////////////////////////////////////////////////
	
	public WSalesOrder()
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
				 String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }
			 else{
				 createSelectionPanel();
				 createMainPanel();
			 }

			//	Center
			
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
		//dateField1.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//productAmount = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		//productAmount.addValueChangeListener(this);
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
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
         }
	     }
		 
		 //if(AD_Org_ID!=0)
		 if(AD_Org_ID > 0 )
		 {
			 status_id=2;
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);// 11 Aug 09
		 
		 
		//  BPartner
			int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
			bpartnerSearch.addValueChangeListener(this);
		
		
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		//locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Order Date"));
		dateLabel1.setText(Msg.getMsg(Env.getCtx(), "Require Delivery Date"));
		wareHouseLabel.setValue("WareHouse Name");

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
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		
		//wareHouse
		
		int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int wareHouseId=0;
		ad_warehouse_id=M_Warehouse_ID;
		wareHouseId=M_Warehouse_ID;
		wareHouseField.setEnabled(false);
		
		
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select=0;
		//int wareHouseId=0;
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				if(loginWarHouse==wareHouseId){
					ad_warehouse_id=wareHouseId;
					select=i;
				}
			}

		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(select);
		}
	
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		// Business Partner
		Label bpartnerLabel=new Label("Business Partner");
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),2);
		row1 = rows.newRow();
		//Order Date
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		//Require Date
		row1.appendCellChild(dateLabel1,1);
		row1.appendCellChild(dateField1.getComponent(),2);
		
		//price list
		Label pricelistLabel=new Label("Price List");
		priceListField.setRows(1);
		priceListField.setMold("select");
	
		KeyNamePair[] ProductKeyNamePair = getPriceList();
		
		for (int i = 0; i < ProductKeyNamePair.length; i++)
		{
			priceListField.appendItem(ProductKeyNamePair[i].getName(), ProductKeyNamePair[i]);
		}
		row1.appendCellChild(pricelistLabel.rightAlign(),1);
		row1.appendCellChild(priceListField,2);
		priceListField.addEventListener(Events.ON_SELECT, this);
		
		//grpSelectionPanel.appendChild(selectionPanel);
		Rows rows1 = null;
		Row row2 = null;
		//Grid parameterLayout = new Grid();
		Grid totalLayout = GridFactory.newGridLayout();
		
		//grpTotalPanel.appendChild(totalPanel);
		//totalPanel.setVisible(true);
		//totalLayout.setHeight("30%");
		
		//mainLayout
		//	Enabled in ActionPerformed
		//addProductLines();
		confirmPanel.setEnabled("Ok", false);
		
		//grandtotDisplay();
	}	//	createSelectionPanel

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


	private KeyNamePair[] getPriceList()
	{
		String sql = "" +"select m_pricelist_id,name from m_pricelist" +
		" order by name";

	//System.out.println("sql"+sql);
	return DB.getKeyNamePairs(sql,true);
	}	
	private KeyNamePair[] getBusinessPartner()
	{
		String sql = "" +"select c_bpartner_id,name from m_pricelist where iscustomer='Y' and c_bpartner_id=" +
		" order by name";

	//System.out.println("sql"+sql);
	return DB.getKeyNamePairs(sql,true);
	}
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		

		productList.clear();
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		
		
		//this.appendChild(grpSelectionPanel);
		//grpSelectProd.setStyle("height:79%; width:64%;  position:absolute;  overflow:auto");
		//this.appendChild(grpSelectProd);
		
		//grpTotalPanel.setStyle("height:20%; width:31%;  position:absolute; left:.5%; overflow:auto");
		//this.appendChild(grpTotalPanel);
		
		grpSelectionPanel.setStyle("height:20%;width:98%; left:0%; top:0%; overflow:auto");
		form.appendChild(grpSelectionPanel);
		//this.setTooltiptext("www.sysnova.com");
		
		grpSelectProd.setStyle("height:69%; width:98%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		
		
		//grpTotalPanel.setStyle("height:30%; width:31%;  position:absolute; right:0%; overflow:auto");
		//this.appendChild(grpTotalPanel);
		
		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:2%;overflow:auto");
		grpSelectionPanel.appendChild(confirmPanel);
		//this.appendChild(confirmPanel);
		form.setBorder("normal");
		
	
		grpSelectProd.getChildren().clear();
		//grpSelectProd.appendChild();
		//m_productLine=0;
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 )
			{	
				addProductLines();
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
	
	
	public void addProductLines ()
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
		if(priceListField.getSelectedItem()!=null) 
		{
			//productList=this.getProductList();
			//productList=this.getProductList();
		}
		
		productList=this.getProductList();

			
			productColRow =productRows.newRow();
			
			Label t=new Label("Select");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Serial NO");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Product Code");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Product Name");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Available Qty");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);

			t=new Label("Sell Qty");
			t.setStyle("font-weight:bold;color:#000080");
			productColRow.appendCellChild(t,2);
			//productColRow.appendChild(t);
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:330px; width:100%; overflow:auto");
			//productLayout.setHeight("100%");
			//productLayout.setHeight("100%");
			productListPanel.appendChild(productLayout);
			int slno=0;
			for (int i = 0; i < productList.size(); i++)
			{
				slno=slno+1;
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine,slno);
			}
			

		}
	//	addBOMLines
	
	
	public ArrayList getProductList()
	{
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		ArrayList data=new ArrayList();
		String sql=""+"SELECT p.M_Product_ID,p.value,p.name,coalesce(sum(s.qtyonhand ) ,0)  AS QtyAvailable"+ 
						" FROM  m_warehouse w "+
						" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID)"+ 
						" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)"+
						" JOIN M_Product p  ON (p.M_Product_ID=s.M_Product_ID)"+
						" WHERE w.m_warehouse_ID="+loginWarHouse +
						" AND w.AD_Client_ID=1000000 "
						+" And l.isintransit = 'N' "+
						" group by p.M_Product_ID,p.name"+
						" order by p.M_Product_ID,p.name";

	
		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int count=0; // 23 Feb 10
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					line.add(new Boolean(false));      
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));
					line.add(pp);                           
					//line.add(rs.getString(2));          
					line.add(rs.getString(3));   
					line.add(rs.getString(4)); 
					line.add(rs.getString(1)); 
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
	 *  11 Nov 09 
	 */


	
	/**
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine,int sl)
	{
		int productId=0;
		String productqty="";
		String product2="";
		String price="";
		String Qty="";
		String a=Integer.toString(sl);
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		MProduct product1 = new MProduct(Env.getCtx(),productId,null);	
		
		//BigDecimal dqty=(BigDecimal) productLine.get(3);
		//dqty=dqty.setScale( BigDecimal.ROUND_HALF_UP);
		//productqty=String.valueOf(dqty);
		productqty=(String)productLine.get(3);
		//if(priceList_ID>0)
		//{
			
			//price=(String)productLine.get(4);
	
		//}

		addDisplay (product1,productqty,price,a);
	}	//	addProductLine


	private void addDisplay (MProduct product,String productqty,String price,String b)
	{
		productRow =productRows.newRow();
		
		boolean selected = true;
		String title = "";
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		//	Add to List & display
		Label label1 = new Label(b);
		productRow.appendCellChild(label1,2);
		
		//add product Code
		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,2);
		
		Label pname = new Label(product.getName());
		productRow.appendCellChild(pname,2);
		//add product Name
		Label productqt1= new Label (productqty);
		productRow.appendCellChild(productqt1,2);
		
		productAmount = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		productAmount.addValueChangeListener(this);
		productAmount.setValue(0);
		productAmount.setReadWrite(false);
		productRow.appendCellChild(productAmount.getComponent(),2);
		numberBox.add(productAmount);
	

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
		
		if(source == priceListField){
			ListItem listitemPriceList = priceListField.getSelectedItem();
			Object priceListFieldvalue =null;
			KeyNamePair priceListFieldKeyNamePair = null;
			if (listitemPriceList != null)
			{
				priceListFieldKeyNamePair = (KeyNamePair)listitemPriceList.getValue();
				priceListFieldvalue= priceListFieldKeyNamePair.getKey();
				priceList_ID=Integer.valueOf( priceListFieldvalue+"").intValue();
				//createMainPanel();
				enableOK();
			}
		}

		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton
				

			if(source == vatField){
				ListItem vatList = vatField.getSelectedItem();
				Object vatFieldvalue =null;
				KeyNamePair vatFieldKeyNamePair = null;
				if (vatList != null)
				{
					vatFieldKeyNamePair = (KeyNamePair)vatList.getValue();
					vatFieldvalue= vatFieldKeyNamePair.getKey();
					vat_ID=Integer.valueOf( vatFieldvalue+"").intValue();
					//getTaxRate(vat_ID);
					
				}
			}	

	
	 if (confirmPanel.getButton("Ok").equals(e.getTarget()))
			{
		 			
					salesOrder_isCheck();

			}	
			else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
			{
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			
	}
			
	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();
		
		
		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0))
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
	
	
	private void salesOrder_isCheck(){
		try{
			

			Timestamp DateTrx = (Timestamp)dateField.getValue();
			Timestamp DateTrx1 = (Timestamp)dateField1.getValue();
			
			if (DateTrx == null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select order date.");
				isEntered=false;
				return;
			}
			
			if (DateTrx1 == null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select required  date.");
				isEntered=false;
				return;
			}
			String isPeriodOpen= isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;
				return ;
			}


			MBPartner mBPartner=null;
			if(m_C_BPartner_ID!=0)
			{
				mBPartner=new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			if(mBPartner==null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Bussness Parner to whom you want to sell.");
				isEntered=false;
				return;
			}

			if(priceList_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Price List");
				isEntered=false;
				return;
			}
			getTax();
			if(tax_id<1)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "No tax found");
				isEntered=false;
				return;
			}
			boolean is_selected=false;
			for (int i=0; i<m_selectionList.size() ; i++)
			{
				if (isSelectionSelected(m_selectionList.get(i))){
					is_selected=true;
				}
			}
			if(is_selected==false){
				FDialog.error(m_WindowNo, form, "Error", "select at least 1 pdoduct line.");
				isEntered=false;
				return;
			}
			
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal b=(BigDecimal)movQty.getValue();
					if(b.signum()<= 0)
					{
						FDialog.info(m_WindowNo, form, "you can not give negative or zero quantity");
						isEntered=false;
						return;
					}
				}
			}
			
		productList=this.getProductList();
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{
			if (isSelectionSelected(m_selectionList.get(i)))						
			{	
				Vector pline=(Vector)productList.get(i);
				String aa= String.valueOf(pline.get(2));
				String aaa= String.valueOf(pline.get(3));
				BigDecimal av=new BigDecimal(aaa);
				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				BigDecimal b=(BigDecimal)movQty.getValue();
				if(av.compareTo(b)<0)
				{					
					FDialog.info(m_WindowNo, form,"The "+ aa+" product quantity is not available.");
					isEntered=false;
					return;
				}
				
			}
			
			}
			
		}
		
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"Do you want to save this sales order", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								salesOrder_Save();
							} 
							catch (Exception e) {
							// TODO: handle exception
							}
						}
						else{
							return;
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
	
	}
	
	
	
	
	int mSalesOrderId=0;
	int print_ID=0;
	private void salesOrder_Save()
	{
		try
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis());
			//get dated timestamp
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			Timestamp DateTrx1 = (Timestamp)dateField1.getValue();
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
			//  Locator
			//Object locatorFieldvalue =null;
			//ListItem listitem = locatorField.getSelectedItem();
			//KeyNamePair locatorFieldKeyNamePair = null;
			//int M_Locator_ID=0;
			//String locatorName_from="";
			
			// Tax
			getTax();
			if(tax_id<1)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Price List");
				isEntered=false;
				return;
			}
			
			// Sell quantity
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
					BigDecimal b=(BigDecimal)movQty.getValue();
					if(b.signum()<= 0)
					{
						FDialog.info(m_WindowNo, form, "you can not give negative or zero quantity");
						isEntered=false;
						return;
					}
				}
			}
			
			
			productList=this.getProductList();
			
			for (int i=0; i<m_selectionList.size() ; i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))						
				{	
					Vector pline=(Vector)productList.get(i);
					String pname= String.valueOf(pline.get(2));
					String aaa= String.valueOf(pline.get(3));
					BigDecimal av=new BigDecimal(aaa);
					WNumberEditor qnty = (WNumberEditor)numberBox.get(i);
					BigDecimal b=(BigDecimal)qnty.getValue();
					if(av.compareTo(b)<0)
					{					
						FDialog.info(m_WindowNo, form,"The "+ pname+"  product quantity is not available.");
						isEntered=false;
						return;
					}				
				}			
			}			
			
			//WareHouse
			Object wareHouseFieldvalue =null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			if (wareHouse_listitem != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)wareHouse_listitem.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
			}
			if(wareHouseFieldvalue!=null)
			{
				M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue+"").intValue();
			}
	
			MBPartner mBPartner=null;
			if(m_C_BPartner_ID!=0)
			{
				mBPartner=new MBPartner(ctx, m_C_BPartner_ID, null);
			}
			//  PriceList
			//int priceList_ID=0;
			Object priceListFieldvalue =null;
			ListItem listitemPriceList = priceListField.getSelectedItem();		
			KeyNamePair priceListFieldKeyNamePair = null;
			if (listitemPriceList != null)
			{
				priceListFieldKeyNamePair = (KeyNamePair)listitemPriceList.getValue();
				priceListFieldvalue= priceListFieldKeyNamePair.getKey();
				priceList_ID=Integer.valueOf( priceListFieldvalue+"").intValue();
				//createMainPanel();
				//enableOK();
			}
			boolean isSalesOrderCreated=false;
			//BigDecimal TotalQty=Env.ZERO;
			//BigDecimal TotalSalesQty=Env.ZERO;
			
			String productName="";
			MProduct product1=null;
			
			
			
			Savepoint sp1=null;
			try
			{
				//validations
				boolean isAtLeastOneSelected=false;
	
					String description="Ice cream sales order";
					MOrder mOrder=null;
					String salesOrderDocNo_str=""; 
					BigDecimal grandTotal=Env.ZERO;
					
	
					{
	
						{
							int M_Product_ID = 0;
							
							String m_attributesetInsFromId_str="";
							String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
							BigDecimal salesQty=Env.ZERO;
							boolean IsSOTrx=true;
							if(productList!=null)
							{
						      	trx=null;
						      	trx = Trx.get(Trx.createTrxName(trxName), true);
						      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
						      	trx.getConnection().setAutoCommit(false);
						      	sp1=trx.setSavepoint("sp1");
						      	
								mOrder=new MOrder(Env.getCtx(), 0, trx.getTrxName());
								if(description !=null && (description.equals("null") || description.equals("")))
								{
									description=description+"";
								}
								else
								{
									description=description+"\n";
								}
								mOrder.setDescription(description);
								mOrder.setIsSOTrx(IsSOTrx);
								mOrder.setBPartner(mBPartner);
								//mOrder.setDocAction (mOrder.DOCACTION_Complete);
								mOrder.setC_DocTypeTarget_ID(1000030);//Standard order
								mOrder.setIsApproved(true);
								mOrder.setAmountRefunded(Env.ZERO);
								mOrder.setAmountTendered(Env.ZERO);
								mOrder.setInvoiceRule(mOrder.INVOICERULE_AfterDelivery);
								mOrder.setCopyFrom("N");
								mOrder.setDeliveryRule(mOrder.DELIVERYRULE_Availability); //12 May 10
								int C_ConversionType_ID=114;
								mOrder.setC_ConversionType_ID(C_ConversionType_ID);
								mOrder.setC_DocType_ID(0);//new
								mOrder.setM_Warehouse_ID(M_Warehouse_ID);
								mOrder.setAD_Org_ID(AD_Org_ID);
								mOrder.setDateOrdered(DateTrx);
								mOrder.setDateAcct(DateTrx);
								mOrder.setDatePromised(DateTrx1);
								mOrder.setSalesRep_ID(1000000);//AdminKFG
								
								//mOrder.setM_PriceList_ID(1000001);
								mOrder.setM_PriceList_ID(priceList_ID);
								mOrder.setC_Activity_ID(1000002);//Others
								mOrder.set_ValueOfColumn("OrderType", M_Locator_ID + ""); //mOrder.setOrderType(M_Locator_ID+"");//==Ayesha for shipment for intercompany sales

								boolean isSaveSO=mOrder.save();
								mSalesOrderId=mOrder.get_ID();
								//orderInvoice=mOrder.get_ID();
								if(!isSaveSO)
								{
									System.out.println("Sales Order not saved");
									FDialog.info(m_WindowNo, form, "Sales Order not saved");
								}
								else
								{
									String sms="";
									isSalesOrderCreated=true;
									mSalesOrderId=mOrder.get_ID();
									print_ID=mSalesOrderId;
									salesOrderDocNo_str=mOrder.getDocumentNo();
									System.out.println(salesOrderDocNo_str +"   info      "+mSalesOrderId);
									sms=salesOrderDocNo_str+" OrderId:"+mSalesOrderId;
									//global_Info="Order: "+salesOrderDocNo_str;
									//FDialog.info(m_WindowNo, this, sms);
								}
							}
			
							
							//trx.getConnection().commit();
							//System.out.println("WSalesToAgent after committing 1 \n\n\n\n\n\n======================================");
							
							System.out.println("mSalesOrderId::"+mSalesOrderId);
							int LineNo=10;
							int createdLine=0;
							BigDecimal lineNetAmt=Env.ZERO;
							//if(qty.signum()>0)						
							//for (int i = 0; i < productList.size(); i++)	
							for (int i=0; i<m_selectionList.size() ; i++)
							{
								if (isSelectionSelected(m_selectionList.get(i)))
										
							{									
								Vector morderlineProductLine=(Vector)productList.get(i);
								WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
								BigDecimal b=(BigDecimal)movQty.getValue();
								
								MOrderLine mOrderLine=null;
								boolean isSave_SalesOrderLine=false;
								//
								mOrderLine=new MOrderLine(mOrder);
								mOrderLine.setAD_Org_ID(AD_Org_ID);
								String aaa= String.valueOf(morderlineProductLine.get(4));
								mOrderLine.setM_Product_ID(Integer.parseInt(aaa));
								mOrderLine.setM_AttributeSetInstance_ID(0);
								mOrderLine.setQty(b);
								mOrderLine.setLine(LineNo);
								mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
								mOrderLine.setAD_Org_ID(AD_Org_ID);
								
								mOrderLine.setC_Tax_ID(tax_id);
								//mOrderLine.setPrice((BigDecimal) morderlineProductLine.get(5));
								//mOrderLine.setPriceActual((BigDecimal) morderlineProductLine.get(5));
								//mOrderLine.setPriceList((BigDecimal) morderlineProductLine.get(5));
								//mOrderLine.setPriceLimit((BigDecimal) morderlineProductLine.get(5));
						    	//mOrderLine.setP((BigDecimal) morderlineProductLine.get(6));
								
								isSave_SalesOrderLine=mOrderLine.save();
								info="";
								if(!isSave_SalesOrderLine)
								{
									System.out.println("SO Line not saved yyy");
									info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
								}
								else
								{
									//Get LineNetAmt for Header Update
									lineNetAmt=mOrderLine.getLineNetAmt();
									grandTotal=grandTotal.add(lineNetAmt);
									LineNo +=10;
									salesQty = salesQty.subtract(mOrderLine.getQtyEntered());
									createdLine +=1;
								}
								isSave_SalesOrderLine=mOrderLine.save();
								if(!isSave_SalesOrderLine)
								{
									System.out.println("SO Line not saved");
									info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
								}
								else
								{
									lineNetAmt=mOrderLine.getLineNetAmt();
									grandTotal=grandTotal.add(lineNetAmt);
									
								}
							}
							}
				
							/*if(!totalfright.equals(Env.ZERO)){
								System.out.println("WSalesToAgent run process 1 start");
								
								BigDecimal setqty=Env.ONE;
								MOrderLine mOrderLine=null;
								boolean isSave_SalesOrderLine=false;
								mOrderLine=new MOrderLine(mOrder);
								mOrderLine.setAD_Org_ID(AD_Org_ID);
								mOrderLine.setC_Charge_ID(C_Charge_ID);//freight for Adempiere3.4
								mOrderLine.setM_AttributeSetInstance_ID(0);
								mOrderLine.setQty(setqty);
								mOrderLine.setLine(LineNo);
								mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
								mOrderLine.setAD_Org_ID(AD_Org_ID);
								
								mOrderLine.setC_Tax_ID(No_Vat_ID);//NO VAT
								mOrderLine.setPrice(totalfright);
								mOrderLine.setPriceActual(totalfright);
								mOrderLine.setPriceList(totalfright);
								mOrderLine.setPriceLimit(totalfright);
								
								isSave_SalesOrderLine=mOrderLine.save();
								info="";
								if(!isSave_SalesOrderLine)
								{
									System.out.println("SO Line not saved yyy");
									info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
								}
								else
								{
									//Get LineNetAmt for Header Update
									lineNetAmt=mOrderLine.getLineNetAmt();
									grandTotal=grandTotal.add(lineNetAmt);
									LineNo +=10;
									salesQty = salesQty.subtract(mOrderLine.getQtyEntered());
									createdLine +=1;
								}
								isSave_SalesOrderLine=mOrderLine.save();
								if(!isSave_SalesOrderLine)
								{
									System.out.println("SO Line not saved");
									info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
								}
								else
								{
									lineNetAmt=mOrderLine.getLineNetAmt();
									grandTotal=grandTotal.add(lineNetAmt);
								}
								
								
							}//freight line*/
							
						}	//	line selected
					}	//	for all bom lines
					//start processes
					
					System.out.println("WSalesToAgent run process 1 start");
					System.out.println("mSalesOrderId:"+mSalesOrderId);
					boolean isUpdateSO=false;
					if(mSalesOrderId >0)
					{
						//m_C_Order_ID=mSalesOrderId;
							if(grandTotal.compareTo(Env.ZERO)>0)
							{
								mOrder.setGrandTotal(grandTotal);	
								//mOrder.setC_BPartner_Location_ID(C_BPartner_Location_ID);
							}
							isUpdateSO=mOrder.save();
	
							if(!isUpdateSO)
							{
								System.out.println("Sales Order not Updated.");
								log.warning("SalesOrder :"+salesOrderDocNo_str+" Not Updated");
							}
							//mOrder.setDiscountCollection(getDiscountMap()); // 21 March 10); 
					}
					else
					{
						System.out.println("mSalesOrderId<0");
					}
					
					System.out.println("WSalesToAgent run process 1 end\n\n\n\n\n\n======================================");					
					//int result  = 100/0;        // Create an err
					trx.getConnection().commit();
					clearAll();
					//if(!totalfright.equals(Env.ZERO)){
					//	createInvoiceFreight(orderInvoice);
					//}
					info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					String sales = salesOrderDocNo_str;
					try {
						FDialog.ask(m_WindowNo, form,info, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											printOrder( mSalesOrderId);	
											FDialog.info(m_WindowNo, form,"SalesOrder "+sales +" is completely saved.");
											
										} 
										catch (Exception e) {
										// TODO: handle exception
										}
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
									
					
						
					
					//FDialog.info(m_WindowNo, this,"SalesOrder "+salesOrderDocNo_str +" is completely saved.");
					//info="<font color=blue face=verdana>SalesOrder "+salesOrderDocNo_str +" is completely saved <br>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";				
					//boolean ask1=FDialog1.print(m_WindowNo,this,info);
					//if(ask1)
					//{	
					//		printOrder();							
					//}
					//FDialog.info(m_WindowNo, this, global_Info);
					

	
					
			}
			catch(Exception ex)
			{
				isSave=false;
				System.out.println("Excep"+ex.getMessage());
				System.out.println("mSalesOrderId::"+mSalesOrderId);
				if(sp1 !=null)
				{
					System.out.println("Role backing ");
					try
					{
						trx.getConnection().rollback(sp1);
					}
					catch(Exception e1)
					{
						System.out.println("Excep111"+e1.getMessage());
					}
					System.out.println("Role backed ");
					FDialog.info(m_WindowNo, form, "Sales Order not saved.Please try Again.");
					//return;
				}
			}
			//isSave=true;
	
		
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Sales Order not saved.Please try Again.");
		}
		
		
		//clearAll();
		isSalseOrder=false;
		
	}
	
	private void clearAll(){
		createMainPanel();
		m_selectionList.clear();
		productList.clear();
		confirmPanel.setEnabled("Ok", false);
	}
	
	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				movQty.setReadWrite(selected);	
				isSalseOrder=true;
				return;
				
			}
		}//
		//log.log(Level.SEVERE, "not found - " + source);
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
	}
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);

		
		if (name.equals("C_BPartner_ID"))
		{
			
			//bpartner(C_BPartner_ID);
			bpartnerSearch.setValue(value);
			if(value !=null)
			{
				C_BPartner_Location_ID=0;
				m_C_BPartner_ID = ((Integer)value).intValue();//
				//bpartner(m_C_BPartner_ID);
				System.out.println(m_C_BPartner_ID);
			
			}
		}
		
		if (name.equals("productAmt"))
		{
			//bpartnerSearch.setValue(value);////
			
			if(value !=null)
			{
				//productAmount.setValue(value);
				qty=(BigDecimal)value;
				System.out.println("Quantity : "+qty);			
				
				if(qty.signum()<=0)
						FDialog.info(m_WindowNo, form, "you can not give zero or negative quantity");				
				}
			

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
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
//	public void set_TrxName (String trxName)
//	{
//		m_trxName = trxName;
//	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}

	
	int tax_ID=0;


	
	public void  getTax()
	{
		String sql = "" +"select c_tax_id,name from c_tax where issalestax='Y' and name='Icecream Tax' order by rate";

		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				tax_id=rs.getInt(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		

	}
		
	
	
	public void printOrder(int c_order_id) 
	{
		if(print_ID!=0)
		{
			ReportCtl.startDocumentPrint(ReportEngine.ORDER,  c_order_id, false);
			mSalesOrderId=0;
		}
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
