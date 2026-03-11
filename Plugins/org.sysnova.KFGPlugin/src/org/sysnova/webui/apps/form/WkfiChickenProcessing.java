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

/***********************************************************************
 * 																		*
 * @work- This form use for production on ice cream					*
 * 																		*
 * @author Rifatul Islam Him											*
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       Feb 14 , 2013 									*
 ***********************************************************************/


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
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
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
import org.sysnova.webui.factory.KfiChickenProcessing;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.sysnova.process.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.ProductCost;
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
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 unused packages
 
import org.adempiere.webui.panel.ADTabpanel;
 * */


public class WkfiChickenProcessing extends KfiChickenProcessing implements IFormController,EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ZERO;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WkfiChickenProcessing.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_inventoryselectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox> m_inventoryqtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectionPanel1 = new Groupbox();
	
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpinventoryProd = new Groupbox();
	private Groupbox productattributePanel = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MWindow                 */
	private GridWindow m_mWindow = null;
	
	/** GridController          */
	//private ADTabpanel  m_gridController = null;
	/** MTab pointer            */
	private GridTab m_mTab = null;

	private MQuery m_staticQuery = null;
	
	/** Other parameters   */
	//10 may change
//	Trx trx = null;
//	String trxName="ProductionTrx";

	String trxName="KFIChickenProcessing";
	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	
	GridField m_gridField=null;
	
	private Groupbox xtaProdMainPanel = new Groupbox();
	private Groupbox xtaProdSubPanel = new Groupbox();
    /** Button to add extra product*/
    private Button addbtn = new Button("Add Product");
    ArrayList extraProductList=new ArrayList();
    
    
    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	
	Panel parameterPanel = new Panel();
	Panel parameterPanelattribute = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Label wareHouseLabel = new Label();
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	int ad_warehouse_id=0;
	int lblnbr=1;
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Grid inventoryproductLayout = new Grid();
	Rows inventoryproductRows = inventoryproductLayout.newRows();
	Row inventoryproductRow=null;
	Row inventoryproductColRow=null;
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	Panel inventoryproductListPanel = new Panel();
	
	private String info="";
	int M_Production_ID=0;
	//private Splitter splitPane	= new Splitter();
	HashMap givenProductList_hm=new HashMap();
	int statusID=0; 
	boolean isSave=false; 
	boolean isEntered=false; 
	String versionNo="versionNo 1.0 (November 28, 2013)-RiFatHim"; 
	HashMap  totalQtyMap=new HashMap ();
	
	private Textbox description = new Textbox();
	
	/////////////////////////////////////////////////////////////
	
	public WkfiChickenProcessing()
	{
		log.info("");
		try
		{
			 Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			//createSelectionPanel(true, true, true);
			 //17 June 09
			 int StatusID =getStatusID();
			 //System.out.println("StatusID::"+StatusID);
			 createSelectionPanel();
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
	 * 	addXtraProductPanel
	 */
	public void addXtraProductPanel()
	{
		xtaProdMainPanel.getChildren().clear();
		String tooltiptext="Add the extra products that is needed for the production for this line.";
		addbtn.setTooltiptext(tooltiptext);
		addbtn.setStyle("height: 31px;  font-style: oblique; background:99ffff");//rifat
		addbtn.setImage(ThemeManager.getThemeResource("images/New24.png"));
		xtaProdMainPanel.appendChild(addbtn);
		addbtn.addEventListener(Events.ON_CLICK, this);
		addbtn.setEnabled(false);
		form.appendChild(xtaProdMainPanel);
		xtaProdMainPanel.setStyle("height:42%; width:45%; color: red; font-style: oblique;position:absolute; left:51%; top:41%; overflow:auto");//rifat
		//this.appendChild(confirmPanel);
		//confirmPanel.setStyle("position:absolute; bottom:5.5%;right:3%; overflow:auto");
		//reloadXtraProduct();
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
		
		if (m_inventoryselectionList != null)
			m_inventoryselectionList.clear();
		
		
		if (m_productList != null)
			m_productList.clear();
		
		
		if (m_qtyList != null)
			m_qtyList.clear();
		
		if (m_inventoryqtyList != null)
			m_inventoryqtyList.clear();
		
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
		
		if (grpinventoryProd != null)
			grpinventoryProd.getChildren().clear();
		
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Organization
		
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		
	//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		 int status_id=0;
		 for (int i = 0; i < orgLookup.getSize(); i++)
	     {
          Object obj = orgLookup.getElementAt(i);
          if (obj instanceof KeyNamePair)
          {
          	
              KeyNamePair lookupKNPair = (KeyNamePair) obj;
              int y=lookupKNPair.getKey();
              /// if(orgLookup.getSize()==2 && y!=-1) //block by shyamal
              //added by shyamal 06-07-14: to check login org is not *.
              if(Env.getAD_Org_ID(Env.getCtx())!=0 && y!=-1)
              {
              	AD_Org_ID=lookupKNPair.getKey();
              }
              else
              {
              	////System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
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
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	//private void createSelectionPanel (boolean order, boolean invoice, boolean project) //17 June 09
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Processing Date:"));
		Label lblProduct = new Label("Processing Name");
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		//Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout =new Grid();
		
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select=0;
		int wareHouseId=0;
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		//getLocator(loginWarHouse);
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				if(loginWarHouse==wareHouseId){
					ad_warehouse_id=wareHouseId;
					getlocator(""+wareHouseId);
					select=i;
				}
			}

		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(select);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setStyle("width:250px");
		
		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,3);
		productField.setStyle("width:400px");
		productField.addEventListener(Events.ON_SELECT, this);

		/*
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendChild(lblQty);
		row1.appendChild(productQty);
		productQty.addEventListener(Events.ON_CHANGE, this);
		productQty.setStyle("width:250px");
		*/
		//row1 = rows.newRow();
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);	
		Grid parameterLayout2 = new Grid();
		//Grid parameterLayout2 = GridFactory.newGridLayout();
		parameterLayout2.setHeight("100%");
		//parameterLayout2.setHeight("100%");
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1 = rows.newRow();
		Label Desc =new Label();
		Desc.setValue("Description:");
		Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		description.setMultiline(true);
		row1.appendCellChild(description,7);
		description.setStyle("width:650px;left:0%");
		//////////////////////////////
		
		
		
		////////////////////////////////////
		parameterLayout2.setVisible(true);
		grpSelectionPanel.setStyle(" background:#ccffff");
		//grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel

	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */

	private KeyNamePair[] getProducts()
	{
		String sql =null;
			sql = "SELECT M_Product_ID, p.value||'-'|| 'Processing Of '|| p.Name||'/'||uom.uomsymbol ||''  from m_product p,m_product_category pc ," +
			" c_uom uom WHERE p.IsActive='Y'  and   p.m_product_category_id =pc.m_product_category_id  and  p.c_uom_id=uom.c_uom_id " +
			" and pc.m_product_category_id in ( select m_product_category_id from m_product_category " +
			" where m_product_category_parent_id in (select m_product_category_id  from m_product_category  " +
			" where name like 'Live Chicken' ) )" +
			" ORDER BY p.m_product_category_id,p.value ";
		//System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getProducts

	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" AND value not like '%Godown%'"
					+" ORDER BY Value";
			
		////System.out.println("sql"+sql);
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
					+" ORDER BY Value";	
			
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
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_inventoryselectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_inventoryqtyList.clear();
		
		m_attributesetInsList.clear();  
		totalQtyMap.clear();
		givenProductList_hm.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);//rifat
		grpSelectProd.setStyle("width:58%;right:1%; overflow:auto;position:absolute");//rifat
		
		form.appendChild(grpinventoryProd);//rifat
		grpinventoryProd.setWidth("36%");//rifat
		
		//this.setBorder("normal");
		
		form.setBorder("normal");
		
		Caption title = new Caption("Select Product  ");
		Caption title1 = new Caption("Select Product  ");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		
		
		grpinventoryProd.getChildren().clear();
		grpinventoryProd.appendChild(title1);
		
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("position:absolute; bottom:5.5%;right:87%; overflow:auto");
		totalratioQty=Env.ZERO;
		if (m_product != null && m_product.get_ID() > 0)
		{	
			title.setLabel(m_product.getName()+ " Output");
			title1.setLabel(m_product.getName()+" Inventory");
			title1.setStyle("font-weight: bold;color:#666699");
			title.setStyle("font-weight: bold;color:#666699");
			if (m_product.getDescription() != null && m_product.getDescription().length() > 0);//this.setsetToolTipText(m_product.getDescription());
			addBOMLines(m_product, m_qty);
			enableOK();
		}
	}	//	createMainPanel

	private void displayinventorypro(){
		inventoryproductRow =inventoryproductRows.newRow();
		
		Label hdr = new Label("Select");
		hdr.setStyle("font-weight: bold;color:#DC143C");
		inventoryproductRow.appendCellChild(hdr,1);
		
		hdr = new Label("Avl.Qty");
		hdr.setStyle("font-weight: bold;color:#DC143C");
		inventoryproductRow.appendCellChild(hdr,2);
		
		hdr = new Label("Processing Qty");
		hdr.setStyle("font-weight: bold;color:#DC143C");
		inventoryproductRow.appendCellChild(hdr,2);
	}
	
	private void displayhdr(){
		productRow =productRows.newRow();
		
		Label hdr = new Label("");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,1);
		///hdr = new Label("SN");
		///hdr.setStyle("font-weight: bold;color:#666699");
		//productRow.appendCellChild(hdr);
		
		hdr = new Label("Product Code");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("Product Name / UOM");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label(" Batch No and Guarantee Date");
		hdr.setStyle("font-weight: bold;color:#666699");
		//productRow.appendChild(hdr);
		hdr = new Label(" Quantity");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
	}

	
	/**
	 * 	Add BOM Lines to this.
	 * 	Called recursively
	 * 	@param product product
	 * 	@param qty quantity
	 */
	
	private void addBOMLines (MProduct product, BigDecimal qty)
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
		
		if(inventoryproductColRow !=null)
		{
			inventoryproductColRow.getChildren().clear();
		}
		
		if(inventoryproductRows !=null)
		{
			inventoryproductRows.getChildren().clear();
		}

		if(inventoryproductRow !=null)
		{
			inventoryproductRow.getChildren().clear();
		}
		m_inventoryselectionList.clear();
		
		displayinventorypro();
		getProductInventoryList(product.get_ID());
		for (int i = 0; i < inventorydata.size(); i++)
		{
			inventoryproductRow =inventoryproductRows.newRow();
			String title = "";
			Checkbox cb = new Checkbox();
			cb.setLabel(title);
			cb.setChecked(false);
			cb.setEnabled(true);
			m_inventoryselectionList.add(cb);
			inventoryproductRow.appendCellChild(cb,1);
			cb.addEventListener(Events.ON_CHECK, this);
			Vector productLine = (Vector) inventorydata.get(i);
			Label hdr = new Label(String.valueOf(productLine.get(1)));
			inventoryproductRow.appendCellChild(hdr,2);
			Textbox qty1 = new Textbox();
			qty1.setStyle("width:120px");
			qty1.setEnabled(false);
			m_inventoryqtyList.add(qty1);
			inventoryproductRow.appendCellChild(qty1,2);
		}
		
		grpinventoryProd.appendChild(inventoryproductListPanel);
		///productListPanel.setStyle("height:40px; width:100%; overflow:auto");
		inventoryproductListPanel.setStyle("width:100%; left:2%; overflow:auto");//rifat
		inventoryproductListPanel.appendChild(inventoryproductLayout);
		
		
		displayhdr();
		grpSelectProd.appendChild(productListPanel);
		///productListPanel.setStyle("height:40px; width:100%; overflow:auto");
		productListPanel.setStyle("width:100%; left:2%; overflow:auto");//rifat
		productListPanel.appendChild(productLayout);
		
		////////////////////shyamal
		///MProductBOM[] bomLines = MProductBOM.getBOMLines(product);
		int bomID=MPPProductBOM.getBOMSearchKey(product);
		MPPProductBOM bom=new MPPProductBOM(product.getCtx(), bomID, product.get_TrxName());
		MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);

		/////end////////////
		lblnbr=1;
		
		for (int i = 0; i < bomLines.length; i++)
		{
			addBOMLine (bomLines[i], qty);
		}
		
		log.fine("#" + bomLines.length);
	}	//	addBOMLines

	/*
	 * 
	 */
	ArrayList inventorydata=new ArrayList();
	public ArrayList getProductInventoryList(int productId)
	{
		inventorydata.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		sql = new StringBuffer("");
		sql.append("SELECT" +
				" Round(coalesce(sum(s.qtyonhand),0),5)  AS QtyAvailable ,s.M_Product_ID " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" JOIN M_product p   ON (p.M_Product_ID=s.M_Product_ID)" +
				" join M_Attributesetinstance att on(att.M_Attributesetinstance_ID=s.M_Attributesetinstance_ID)"+
				" WHERE w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				" AND s.M_Product_ID = ( select b.M_Product_ID from PP_Product_BOM b" +
										" join PP_Product_BOMLine bl on (b.PP_Product_BOM_ID=bl.PP_Product_BOM_ID)" +
										" where bl.M_Product_ID = "+productId +
				") and l.m_warehouse_id="+ad_warehouse_id +
				" group by s.M_Product_ID  "
				);
				log.fine("InvSQL=" + sql.toString());
					try
					{
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
						{
							Vector<Object> line = new Vector<Object>();
						    line.add(new Boolean(false));         
							line.add(rs.getBigDecimal(1));     
							line.add(rs.getInt(2));
							inventorydata.add(line);
						}
					rs.close();
					pstmt.close();
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
					FDialog.error(m_WindowNo, form, ""+e);
				}

		////System.out.println("data::"+data);
		return inventorydata;
	}
	
	public BigDecimal getProductInventorynow(int productId)
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		sql = new StringBuffer("");
		BigDecimal qty=Env.ZERO;
		sql.append("SELECT" +
				" Round(coalesce(sum(s.qtyonhand),0),2)  AS QtyAvailable  " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" JOIN M_product p   ON (p.M_Product_ID=s.M_Product_ID)" +
				" join M_Attributesetinstance att on(att.M_Attributesetinstance_ID=s.M_Attributesetinstance_ID)"+
				" WHERE w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				//" AND s.M_Attributesetinstance_ID=  " +attribule_ID+
				" AND s.M_Product_ID ="+productId +
				" and l.m_warehouse_id="+ad_warehouse_id +
				//" group by s.M_Product_ID,s.M_Attributesetinstance_ID,att.description" +
				"   "
				);

		////System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		
				////System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
				log.fine("InvSQL=" + sql.toString());
					try
					{
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
						{
							qty=rs.getBigDecimal(1); 
						}
					rs.close();
					pstmt.close();
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}

		////System.out.println("data::"+data);
		return qty;
	}
	/**
	 * 	Add BOM Line to this.
	 * 	Calls addBOMLines if added product is a BOM
	 * 	@param line BOM Line
	 * 	@param qty quantity
	 */
	HashMap hm=new HashMap();

/*	private void addBOMLine (MProductBOM line, BigDecimal qty)
	{
		log.fine(line.toString());
		String bomType = line.getBOMType();
		
		if (bomType == null)
			bomType = MProductBOM.BOMTYPE_StandardPart;
		//
		BigDecimal lineQty = line.getBOMQty().multiply(qty);
		totalratioQty=totalratioQty.add(line.getBOMQty());
		MProduct product = line.getProduct();

		hm.put(product.get_ID(), line.getBOMQty());
		
		if (product == null)
			return;
		
		MAttributeSet mAttributeSet=product.getAttributeSet();
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		 }
		 
		addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getM_ProductBOM_ID(),mAttributeInstance);
		//addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getM_ProductBOM_ID());
	}	//	addBOMLine
*/	
	
	private void addBOMLine (MPPProductBOMLine line, BigDecimal qty)
	{
		log.fine(line.toString());
		int BomID = line.getPP_Product_BOM_ID();
		MPPProductBOM bom=new MPPProductBOM(line.getCtx(), BomID, line.get_TrxName());
		
		String bomType = bom.getBOMType();
		
		/// block by rifat if (bomType == null)
		bomType = MPPProductBOM.BOMTYPE_CurrentActive;
				//
		//
		BigDecimal lineQty = line.getQtyBOM().multiply(qty);
		totalratioQty=totalratioQty.add(line.getQtyBOM());
		MProduct product = line.getProduct();

		hm.put(product.get_ID(), line.getQtyBOM());
		
		if (product == null)
			return;
		
		MAttributeSet mAttributeSet=product.getAttributeSet();
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,null);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		 }
		 
		addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getPP_Product_BOMLine_ID(),mAttributeInstance);
		//addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getM_ProductBOM_ID());
	}	//	addBOMLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */
	private BigDecimal totalratioQty=Env.ZERO;
	private void addDisplay (int parentM_Product_ID,
			int M_Product_ID, String bomType, String name, BigDecimal lineQty,int M_ProductBOM_ID,MAttributeInstance mAttributeInstance)
			//int M_Product_ID, String bomType, String name, BigDecimal lineQty,int M_ProductBOM_ID )
	{
		log.fine("M_Product_ID=" + M_Product_ID + ",Type=" + bomType + ",Name=" + name + ",Qty=" + lineQty);
		
		productRow =productRows.newRow();	
		boolean selected = true;
		if (MPPProductBOM.BOMTYPE_CurrentActive.equals(bomType))
		{
			String title = "";
			Checkbox cb = new Checkbox();
			cb.setLabel(title);
			cb.setChecked(true);
			cb.setEnabled(false);
			m_selectionList.add(cb);
			productRow.appendCellChild(cb,1);
			cb.addEventListener(Events.ON_CHECK, this);
		}
		else if (MProductBOM.BOMTYPE_OptionalPart.equals(bomType))
		{
			String title = Msg.getMsg(Env.getCtx(), "Optional");
			Checkbox cb = new Checkbox();
			cb.setLabel(title);
			cb.setChecked(false);
			selected = false;
			cb.setEnabled(false);
			cb.addEventListener(Events.ON_CHECK, this);
			
			m_selectionList.add(cb);
			productRow.appendCellChild(cb,1);
		}
		else	//	Alternative
		{
			String title = Msg.getMsg(Env.getCtx(), "Alternative") + " " + bomType;
			Radio b = new Radio();
			b.setLabel(title);
			String groupName = String.valueOf(parentM_Product_ID) + "_" + bomType;
			Radiogroup group = (Radiogroup)m_buttonGroups.get(groupName);
			
			if (group == null)
			{
				log.fine("ButtonGroup=" + groupName);
				group = new Radiogroup();
				m_buttonGroups.put(groupName, group);
				group.appendChild(b);
				b.setSelected(true);		
			}
			else
			{
				group.appendChild(b);
				b.setSelected(false);
				selected = false;
			}
			b.addEventListener(Events.ON_CLICK, this);
			m_selectionList.add(b);
			productRow.appendCellChild(b,1);
		}
		
		//	Add to List & display
		m_productList.add (new Integer(M_Product_ID));
		Textbox qty = new Textbox();
		qty.setStyle("width:60px");
		qty.setValue(lineQty.toString());
		qty.setEnabled(selected);
		qty.setValue("0");
		m_qtyList.add(qty);
		
		MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		try {
			name=name+"/"+bproduct.getC_UOM().getName();
		} catch (Exception e) 
		{
			e.printStackTrace();
		}
		

		Label label = new Label(name);
		Label productVal_label = new Label(bproduct.getValue());
		
		productRow.appendCellChild(productVal_label,2);
		productRow.appendCellChild(label,2);
		productRow.appendCellChild(qty,2);
		
		 //Get product for the attribute set
		 //MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		 ////System.out.println("bproductName"+bproduct.getName());
		/*
		 MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		 WPAttributeEditor1 productAttribute=null;
		 
		 int M_AttributeSet_ID=0;
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute())
		 {
			 M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID();
			 if(M_AttributeSet_ID !=0)
			 {	 
				 if(mAttributeInstance !=null)
				 {
					 M_AttributeSetInstance_ID=mAttributeInstance.getM_AttributeSetInstance_ID();
					 boolean mandatory=mAttributeSet1.isMandatory();
					 mAttributeSet1.getMAttributes(true);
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
					// productAttribute=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,M_AttributeSetInstance_ID);//blocked by Shusmita on 09-11-2014
					 productAttribute=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_Product_ID,M_AttributeSetInstance_ID);//added by Shusmita on 09-11-2014
					 int x=0;  
					 productAttribute.setValue(x); 
				 }
			 }
		 }
		 else
		 {
			 int x=0;
			 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, 0, 0, 0, false);
			 GridField gf=new GridField(vo);;
			 productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0);
			 productAttribute.setValue(x); 
		 }

		 m_attributesetInsList.add(productAttribute);
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute() && M_AttributeSet_ID !=0)
		 {	 
			 productRow.appendChild(productAttribute.getComponent());
		 }
		 else
		 {
			// productRow.appendCellChild(new Label(""));
		 }
		 */
		// productRow.appendCellChild(qty,2);
	}	//	addDisplay

	//ok
	public void getlocator(String wareHouseId)
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");

		sql.append("SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value"
				);

		//System.out.println("checkTotalQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					
					M_Locator_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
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
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		//	Product / Qty
		else if (source == productField || source == productQty)
		{
			try
			{
				m_qty = new BigDecimal(0);
			}
			catch(Exception e1)
			{
				//System.out.println("Exception:"+e1.getMessage());
				FDialog.error(m_WindowNo, form, "Error", "Give correct Qty Entry");
				isEntered=false;
				return;
			}

			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			///if added by shyamal on 06-07-14: to avoid null pointer exception in 3.6
			if(m_product!=null){
			String m_product_Name = m_product.getValue();
			}
			createMainPanel();
			clearXtaProdSubPanel();
			////////////////////////////////my enable okk
			enableOK();
			//addXtraProductPanel();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			save__isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed

	/*
	 * save__isCheck check all variable,Function is OK
	 */
	
	private void save__isCheck() throws Exception {
		
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered=false;
			return ;
		}
		if(totalratioQty.compareTo(Env.ONE)!=0){
			FDialog.error(m_WindowNo, form, "Error", "Output Product Costing Ratio is not equla with Input Product");
			isEntered=false;
			return;
		}
		Object orgFieldValue = orgField.getValue();

		ListItem listitemLocator = locatorField.getSelectedItem();
		Object locatorFieldvalue =null;
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitemLocator != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
		}
		ListItem productListitem = productField.getSelectedItem();
		KeyNamePair  productKeyNamePair= null;
		Object productFieldvalue =null;
		if (productListitem != null)
		{
			productKeyNamePair = (KeyNamePair)productListitem.getValue();
			productFieldvalue= productKeyNamePair.getKey();
		}

		int prod_id=0;
		if(productFieldvalue !=null)
		{	
			prod_id = Integer.valueOf( productFieldvalue+"").intValue();
		}
		if(prod_id <= 0)//less than or equl
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select Processing Product.");
			isEntered=false;
			return;
		}
		MProduct Mproduct=new MProduct(Env.getCtx(),prod_id,null);
		String descriptn="";
		descriptn= (String)description.getValue();
		Boolean isinventoryLineSelecte=false;
		Boolean isproductionLineSelecte=false;
		BigDecimal totaoconsumtionQty=Env.ZERO;
		BigDecimal Totinventorylineqty=Env.ZERO;
		BigDecimal Totoutineqty=Env.ZERO;
		if (m_product != null && (orgFieldValue != null && orgFieldValue.toString().length() > 0) ){
			
			for (int i = 0; i < m_inventoryselectionList.size(); i++)
			{
				if (isSelectionSelected(m_inventoryselectionList.get(i)))
				{
					isinventoryLineSelecte=true;
					Vector inventoryProduct=(Vector)inventorydata.get(i);
					//int attribule_ID = ((Integer)inventoryProduct.get(1)).intValue();
					BigDecimal inventorylineqty=getProductInventorynow((Integer)inventoryProduct.get(2));
					BigDecimal qty1 = Env.ZERO; 
					try
					{
						qty1 = new BigDecimal(((Textbox)m_inventoryqtyList.get(i)).getValue());
						totaoconsumtionQty=totaoconsumtionQty.add(qty1);
					}
					catch(Exception e1)
					{
						String error_msg="<font color=Blue face=verdana>"+(i+1)+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Give correct Processing Qty Entry for Line: "+error_msg);
						isEntered=false;
						return;
					}
					if(qty1.signum()<1)
					{
						String error_msg="<font color=Blue face=verdana>"+(i+1)+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Processing Qty can not be negative or Zero for Line: "+error_msg);
						isEntered=false;
						return;
					}
					if(inventorylineqty.compareTo(qty1)==-1){
						String error_msg="<font color=Blue face=verdana>"+(i+1)+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Processing Qty can not Grater from Inventory Qty.<br> Line: "+error_msg);
						return;
					}
					Totinventorylineqty=Totinventorylineqty.add(qty1);
				}
			}
		}
		if(isinventoryLineSelecte==false){
			FDialog.error(m_WindowNo, form, "Error", "Select at least one line froms Inventory. ");
			return;
			
		}
		HashMap prodMap=new HashMap();
		if (m_product != null && (orgFieldValue != null && orgFieldValue.toString().length() > 0) ){
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isproductionLineSelecte=true;
					int ProduceProduct_ID = ((Integer)m_productList.get(i)).intValue();
					MProduct bproduct1=new MProduct(Env.getCtx(),ProduceProduct_ID,null);
					String bproduct=null;
					try {
						bproduct=bproduct1.getName();
					} catch (Exception e) 
					{
						e.printStackTrace();
					}
					/*
					Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
					////System.out.println("m_attributesetInsValue::"+m_attributesetInsValue);
					int M_AttributeSetInstance_ID =0;
					if(m_attributesetInsValue != null)
					{
						M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
					}
					if(M_AttributeSetInstance_ID<1){
						String error_msg="<font color=Blue face=verdana>"+bproduct+"</font>";
						FDialog.error(m_WindowNo, this, "Error", "Give Batch No and Guarantee Date for Output Qty.<br>  "+error_msg);
						return;
					}
					*/
					BigDecimal qty = Env.ZERO; 
					try
					{
						qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
					}
					catch(Exception e1)
					{
						String error_msg="<font color=Blue face=verdana>"+bproduct+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Give correct Output Qty ."+error_msg);
						isEntered=false;
						return;
					}
					if(qty.signum()<1)
					{
						String error_msg="<font color=Blue face=verdana>"+bproduct+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Output Qty can not be negative or Zero for : "+error_msg);
						isEntered=false;
						return;
					}
					prodMap.put(""+ProduceProduct_ID, qty); 
					Totoutineqty=Totoutineqty.add(qty);
				}
			}
		}
		if(isproductionLineSelecte==false){
			FDialog.error(m_WindowNo, form, "Error", "Select at least one line froms Inventory. ");
			return;
		}
		if(Totinventorylineqty.compareTo(Totoutineqty)<0){
			FDialog.error(m_WindowNo, form, "Error", "Total Output Output Must Be Equl or Less than Input Output");
			return;
		}
		try 
		{
			BigDecimal totalQty=Env.ZERO;
			String givenProductList_msg="<br><b><font size=2>Confirm Production Qty.</font></b><br><table border='1'>" +
					"<tr BGCOLOR='#FFFF00'><td><font size=1>Input Product:"+Mproduct.getName()+"</font></td><td colspan=2><font size=1>Input Qty: "+totaoconsumtionQty+"</font></td></tr>" +
					"<tr tr BGCOLOR='#87AFC7'><td><font size=1>Output Product Code</font></td><td><font size=1>Output Product Name</font></td><td><font size=1>Output Qty</font></td></tr>";
			Iterator iterator = prodMap.keySet().iterator();
			while( iterator. hasNext() )
			{
				String key=(String)iterator.next();
				int mProdId=Integer.parseInt(key);
				MProduct prod=new MProduct(Env.getCtx(),mProdId,null);
				String prodValue=prod.getValue();
				String prodName=prod.getName();
				//String qtyStr=(String)prodMap.get(key);
				BigDecimal givenQty=(BigDecimal)(prodMap.get(key));
				totalQty=totalQty.add(givenQty);
				givenProductList_msg=givenProductList_msg+"<tr><td><font size=-2>"+prodValue+"</font></td><td><font size=-2>"+prodName+"</font></td><td><font size=-2>"+givenQty+"</font></td></tr>";
			}
			givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"+totalQty+"</font></td></tr>";
			givenProductList_msg=givenProductList_msg+"</table>";
			
			try {
				FDialog.ask(m_WindowNo, form,givenProductList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									save_Production();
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
			
			
		} 
		catch (Exception e11) 
		{
			e11.printStackTrace();
			//System.out.println("e11"+e11.getMessage());
			FDialog.info(m_WindowNo, form, "Not Save");	
		}
	}
	
	private void save_Production () throws Exception
	{
		boolean iscommit=true;
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered=false;
			return ;
		}
		if(totalratioQty.compareTo(Env.ONE)!=0){
			FDialog.error(m_WindowNo, form, "Error", "Output Product Costing Ratio is not equal with Input Product");
			isEntered=false;
			return;
		}
		Object orgFieldValue = orgField.getValue();
		ListItem listitemLocator = locatorField.getSelectedItem();
		Object locatorFieldvalue =null;
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitemLocator != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
		}
		ListItem productListitem = productField.getSelectedItem();
		KeyNamePair  productKeyNamePair= null;
		Object productFieldvalue =null;
		if (productListitem != null)
		{
			productKeyNamePair = (KeyNamePair)productListitem.getValue();
			productFieldvalue= productKeyNamePair.getKey();
		}
		int prod_id=0;
		if(productFieldvalue !=null)
		{	
			prod_id = Integer.valueOf( productFieldvalue+"").intValue();
		}
		if(prod_id <= 0)//less than or equl
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select Processing Product.");
			isEntered=false;
			return;
		}
		MProduct Mproduct=new MProduct(Env.getCtx(),prod_id,null);
		String descriptn="";
		int inventoryProduct_Id=0;
		descriptn= (String)description.getValue();
		Boolean isinventoryLineSelecte=false;
		Boolean isproductionLineSelecte=false;
		BigDecimal totaoconsumtionQty=Env.ZERO;
		BigDecimal Totinventorylineqty=Env.ZERO;
		BigDecimal Totoutineqty=Env.ZERO;
		int consume_M_Product_ID=0;
		if (m_product != null && (orgFieldValue != null && orgFieldValue.toString().length() > 0) ){
			for (int i = 0; i < m_inventoryselectionList.size(); i++)
			{
				if (isSelectionSelected(m_inventoryselectionList.get(i)))
				{
					isinventoryLineSelecte=true;
					Vector inventoryProduct=(Vector)inventorydata.get(i);
					//int attribule_ID = ((Integer)inventoryProduct.get(1)).intValue();
					consume_M_Product_ID=(Integer)inventoryProduct.get(2);
					BigDecimal inventorylineqty=getProductInventorynow(consume_M_Product_ID);
					BigDecimal qty1 = Env.ZERO; 
					try
					{
						qty1 = new BigDecimal(((Textbox)m_inventoryqtyList.get(i)).getValue());
						totaoconsumtionQty=totaoconsumtionQty.add(qty1);
					}
					catch(Exception e1)
					{
						String error_msg="<font color=Blue face=verdana>"+(i+1)+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Give correct Processing Qty Entry for Line: "+error_msg);
						isEntered=false;
						return;
					}
					if(qty1.signum()<1)
					{
						String error_msg="<font color=Blue face=verdana>"+(i+1)+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Processing Qty can not be negative or Zero for Line: "+error_msg);
						isEntered=false;
						return;
					}
					if(inventorylineqty.compareTo(qty1)==-1)
					{
						String error_msg="<font color=Blue face=verdana>"+(i+1)+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Processing Qty can not Grater from Inventory Qty.<br> Line: "+error_msg);
						return;
					}
					Totinventorylineqty=Totinventorylineqty.add(qty1);
				}
			}
		}
		if(isinventoryLineSelecte==false){
			FDialog.error(m_WindowNo, form, "Error", "Select at least one line froms Inventory. ");
			return;
		}
		HashMap prodMap=new HashMap();
		if (m_product != null && (orgFieldValue != null && orgFieldValue.toString().length() > 0) ){
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isproductionLineSelecte=true;
					int ProduceProduct_ID = ((Integer)m_productList.get(i)).intValue();
					MProduct bproduct1=new MProduct(Env.getCtx(),ProduceProduct_ID,null);
					String bproduct=null;
					try {
						bproduct=bproduct1.getName();
					} catch (Exception e) 
					{
						e.printStackTrace();
					}
					/*
					Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
					////System.out.println("m_attributesetInsValue::"+m_attributesetInsValue);
					int M_AttributeSetInstance_ID =0;
					if(m_attributesetInsValue != null)
					{
						M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
					}
					if(M_AttributeSetInstance_ID<1){
						String error_msg="<font color=Blue face=verdana>"+bproduct+"</font>";
						FDialog.error(m_WindowNo, this, "Error", "Give Batch No and Guarantee Date for Output Qty.<br>  "+error_msg);
						return;
					}
					*/
					BigDecimal qty = Env.ZERO; 
					try
					{
						qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
					}
					catch(Exception e1)
					{
						String error_msg="<font color=Blue face=verdana>"+bproduct+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Give correct Output Qty ."+error_msg);
						isEntered=false;
						return;
					}
					if(qty.signum()<1)
					{
						String error_msg="<font color=Blue face=verdana>"+bproduct+"</font>";
						FDialog.error(m_WindowNo, form, "Error", "Output Qty can not be negative or Zero for : "+error_msg);
						isEntered=false;
						return;
					}
					prodMap.put(""+ProduceProduct_ID, qty); 
					Totoutineqty=Totoutineqty.add(qty);
				}
			}
		}
		if(isproductionLineSelecte==false){
			FDialog.error(m_WindowNo, form, "Error", "Select at least one line froms Inventory. ");
			return;
		}
		if(Totinventorylineqty.compareTo(Totoutineqty)<0){
			FDialog.error(m_WindowNo, form, "Error", "Total Output Output Must Be Equl or Less than Input Output");
			return;
		}
		//BigDecimal costUnit=Totinventorylineqty.divide(Totoutineqty, 10,BigDecimal.ROUND_HALF_UP);
		M_Production_ID=0;
		
		try
		{
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
		   if(trx.isActive())
		   {
				Timestamp now = new Timestamp(System.currentTimeMillis());
				set_TrxName(trx.getTrxName());   
				MProduction mp=new MProduction(Env.getCtx(),M_Production_ID,get_TrxName());
				String productionName="production-FrozenFood"+now;
				mp.setName(productionName);
				Timestamp DateTrx = (Timestamp)dateField.getValue();
				mp.setMovementDate(DateTrx);
				mp.set_ValueOfColumn("IsCreated", true);
				mp.setAD_Org_ID(AD_Org_ID);
				boolean isSaveProduction=mp.save();
				M_Production_ID=mp.getM_Production_ID();
				if(!isSaveProduction)
				{
					info="Error :Not Saved Production";
					iscommit=false;
				}
				else
				{
					descriptn= (String)description.getValue();
					///mp.setDescription(M_Production_ID+"[FrozenFood("+m_product.getValue()+")-"+productionName+"]"+" "+descriptn);
					mp.setDescription(M_Production_ID+"[FrozenFood("+m_product.getValue()+" Toal Consumeqty: "+totaoconsumtionQty+" )-"+productionName+"]"+" "+descriptn);
					isSaveProduction=mp.save();
					if(!isSaveProduction)
					{
						iscommit=false;
					}
				}
				int Line=0;
				int pLine=10;
				info=M_Production_ID+"["+productionName+"]";
				for (int i = 0; i < m_selectionList.size()&&(iscommit==true); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						int ProduceProduct_ID = ((Integer)m_productList.get(i)).intValue();
						int M_ProductionPlan_ID=0;
						descriptn= (String)description.getValue();
						MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());
						mprodPlan.setM_Production_ID(M_Production_ID);
						mprodPlan.setM_Product_ID(ProduceProduct_ID);
						mprodPlan.setM_Locator_ID(M_Locator_ID);
						mprodPlan.setAD_Org_ID(AD_Org_ID);
						mprodPlan.setLine(pLine);
						pLine+=10;
						mprodPlan.setDescription(m_product.getVersionNo()+" "+descriptn);
						m_qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
						mprodPlan.setProductionQty(m_qty);
						boolean isSaveProductionPlan=mprodPlan.save();
						if(!isSaveProductionPlan)
						{
							info="Error :Not Saved ProductionLine";
							iscommit=false;
						}
						M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
						int lineCount = 0;
						
						int produce_M_Product_Catagory_ID=0;
						int produce_M_Product_AttributeSetInstance_ID=0;
						
						//int ProduceProduct_ID = ((Integer)m_productList.get(i)).intValue();
						MProduct bproduct1=new MProduct(Env.getCtx(),ProduceProduct_ID,null);
						String bproduct=null;
						try {
							bproduct=bproduct1.getName();
						} catch (Exception e) 
						{
							e.printStackTrace();
						}
						/*
							Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
							////System.out.println("m_attributesetInsValue::"+m_attributesetInsValue);
							
							if(m_attributesetInsValue != null)
							{
								M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
							}
						*/
						int M_AttributeSetInstance_ID =0;
						int M_ProductionLine_ID=0;
						MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,get_TrxName()); 
						mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine.setM_Product_ID(ProduceProduct_ID);
						mprodLine.setM_Locator_ID(M_Locator_ID);
						mprodLine.setAD_Org_ID(AD_Org_ID);
						mprodLine.setDescription("M_Production_ID="+M_Production_ID+" "+descriptn); 
						mprodLine.setMovementQty(m_qty);
						mprodLine.setProcessed(false);
						Line=Line+100;
						mprodLine.setLine(Line);
						mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
						isSaveProductionPlan=mprodLine.save();
						if(!isSaveProductionPlan)
						{
							info="Error :Not Saved ProductionLine";
							iscommit=false;
						}
						//insert product componenets
						M_ProductionLine_ID=0;
						MProductionLine mprodLine1 = new MProductionLine(Env.getCtx(),M_ProductionLine_ID,get_TrxName()); 
						mprodLine1.setM_ProductionPlan_ID(M_ProductionPlan_ID);
						mprodLine1.setM_Product_ID(consume_M_Product_ID);
						mprodLine1.setM_Locator_ID(M_Locator_ID);
						mprodLine1.setAD_Org_ID(AD_Org_ID);
						mprodLine1.setDescription("M_Production_ID="+M_Production_ID+" "+descriptn); 
						//BigDecimal saveqty=m_qty.multiply(costUnit).negate();
						BigDecimal saveqty=Env.ZERO;
						if(hm.containsKey(ProduceProduct_ID))
						{
							BigDecimal consQty=(BigDecimal)hm.get(ProduceProduct_ID);
							saveqty=Totinventorylineqty.multiply(consQty);
						}
						else{
							info=info+"Allocate the total cost of chicken in not valid";
							iscommit=false;
						}
						mprodLine1.setMovementQty(saveqty.negate());
						mprodLine1.setProcessed(false);
						Line=Line+100;
						mprodLine1.setLine(Line);
						int M_AttributeSetInstanceID=0;
						mprodLine1.setM_AttributeSetInstance_ID(M_AttributeSetInstanceID);
						isSaveProductionPlan=mprodLine1.save();
						if(!isSaveProductionPlan)
						{
							info=info+"Error :Not Saved ProductionLine";
							iscommit=false;
						}
					}	
				}	//	for all bom lines
		
				//Save extra productline
				//boolean isSaveXraProduct=save_extraProduct(M_ProductionPlan_ID,M_Locator_ID,AD_Org_ID,Line);
				
					if(mp !=null&&(iscommit==true))
					{	
						//System.out.println(" Production run process 1 start");
						String retMsg="";
						//trx = Trx.get(Trx.createTrxName(trxName), true); 
						KFGProductionProcess productionProcess=new KFGProductionProcess();
						retMsg=productionProcess.productionProcess(mp.get_ID(), trx);
						//System.out.println("retMsg::"+retMsg);
						if(retMsg !=null && !retMsg.equals("OK"))
						{
							iscommit=false;
							info="Error:"+retMsg +"\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
						    //
							////System.out.println("production order not saved");
							info="<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
							isSave=false;
							try
							{
								trx.rollback();
							}
							catch(Exception e1)
							{
								//System.out.println("trx Rollback Excep"+e1.getMessage());
							}
						}
						else
						{
							trx.commit();
							isSave=true;
						}
						////System.out.println(" Production  run process 1 end\n\n\n\n\n\n======================================");
					}
					else
					{
						iscommit=false;
						info="Error:\n Please check inventory. \nProduction order is not complete.Try after solving the error.";
						try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
							//System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
			  }
			else {
					iscommit=false;
					////System.out.println("Error :Transaction "+get_TrxName()+ " is unable to Active.Please try again.");
					isSave = false;
					info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
				 }
  
			}
		catch(Exception e)
		{
			iscommit=false;
			//System.out.println(" production order exception "+e.getMessage());
			info="<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
			isSave=false;
			try
			{
				//trx.getConnection().rollback();
				trx.rollback();
			}
			catch(Exception e1)
			{
				//System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			
		}
		finally
		{
			if(trx != null)
			  trx.close();
		}
		if(iscommit==true){
			
			try
			{
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			catch (Exception e3) 
			{
				//System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
			}
			FDialog.error(m_WindowNo, form, "Save", "Save Successfully."+info);
		}
		else{
			FDialog.error(m_WindowNo, form, "Not Save", ""+info);
		}
			////System.out.print("isSaveProduction:::"+isSaveProduction+"---isSaveProductionPlan::"+isSaveProductionPlan+"---lineCount:::"+lineCount);
	}
	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = m_product != null;
		if (OK)
		{
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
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
		}
		confirmPanel.setEnabled("Ok", true);
	}
	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_inventoryselectionList.size(); i++)
		{
			if (source == m_inventoryselectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				Textbox qty1 = (Textbox)m_inventoryqtyList.get(i);
				qty1.setEnabled(selected);
				return;
			}
		}
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				Textbox qty = (Textbox)m_qtyList.get(i);
				qty.setEnabled(selected);
				WPAttributeEditor1 productAttribute=m_attributesetInsList.get(i);
				productAttribute.setReadWrite(selected);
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

	
	
	
	public void reloadXtraProduct()
	{
		////System.out.println("extraProductList::"+extraProductList);
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			xtaProdMainPanel.appendChild(xtaProdSubPanel);

		}
	}
	

	/**************************************************************************
	 * 	clear XtaProdSubPanel
	 * 	Called when changing Product
	 */
	private void clearXtaProdSubPanel ()
	{
		//remove view
		xtaProdSubPanel.getChildren().clear();
		xtaProdSubPanel.invalidate();
		//remove elements of extraProductList 
		extraProductList.clear();
		enableOK();
	}	//	clearXtaProdSubPanel
	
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

	
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	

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
	 *  @author Rifat 
	 *  
	 */
	ArrayList data=new ArrayList();
	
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