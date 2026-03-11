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
 ***********************************************************************/
/**
 * Auth: Shyamal@sysnova.com 
 * on 23-02-14
 */

package org.sysnova.webui.apps.form;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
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
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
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
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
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
import org.compiere.grid.ed.VPAttribute1; 
import org.compiere.model.MAttributeSetInstance;
import java.util.StringTokenizer;
 * */

public class WInternaluseEgg extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInternaluseEgg.class);
	/**	List of all selectors		*/
	private ArrayList m_SelectList = new ArrayList();
	
	/**	List of all quantities		*/
	//private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private WEditor pcatField;
	
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel allProductPanel = new Panel();
	private int AD_Org_ID=0;
	GridField m_gridField=null;
	//private WNumberEditor productQty = new WNumberEditor();
//	private TextArea des = new TextArea();
	private WEditor chargeSearch = null;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	private String			m_trxName = null;
	Properties ctx = Env.getCtx();
	String trxName="Internaluse";
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	
    //////////////////////////////////////////////
	private int M_Locator_ID=0;		
	private int M_Product_Category_ID=0;
	//private int getBarcode_Num=0;	
	
	/**	List of Sales quantities		*/
	private String info="";
	private Listbox locatorField = new Listbox();
	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	//private Label productLabel = new Label("Product:");
	//private Label productname = new Label("");
	//private Label QtyLabel = new Label("Qty:");
	//private Label chargeLabel = new Label("Charge:");
	private Label pcatLabel = new Label("Product Category:");
	//private Label descrip = new Label("Description");
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="Sysnova"; 
	int AD_Client_ID=0;
	int orgID=0; 
	boolean isEntered=false; 
	private String description;
	private HashMap summaryMap=new HashMap(); 
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	private StatusBarPanel statusBar = new StatusBarPanel(); 
	private boolean isSalseOrder=false;
	private boolean isShipment=false;
	WPAttributeEditor1 productAttribute=null;
	
	//////shyamal//
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList<String> m_attributesetInsList = new ArrayList<String>();
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList<WNumberEditor>		m_MovQtyList = new ArrayList<WNumberEditor>();
	private ArrayList<Textbox>		m_DesList = new ArrayList<Textbox>();
	//private ArrayList	m_chargeList = new ArrayList();
	private Listbox ProductCategoryField = new Listbox();
	private int productCategory_ID=0;
	Row productRow=null;
	Row productColRow=null;
	
	private ArrayList m_ChargeList = new ArrayList();
	private Label descLabel = new Label();
	private Textbox desc; 
	KeyNamePair[] chargeKeyNamePair =null;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private Label farmLabel = new Label("Farm");
	private Listbox farmField = new Listbox();
	int farm_ID = 0;
	
	private Label productLabel = new Label("Product");
	private Listbox productField = new Listbox();
	int product_ID = 0;

	private Label chargeLabel = new Label("Charge");
	private Listbox chargeField = new Listbox();
	int charge_ID = 0;

	//////
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WInternaluseEgg()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 int StatusID =getStatusID();
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 if(StatusID==0)
			 {
				 String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }
			 else{
				 createSelectionPanel();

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
	
	protected void initForm()
	{		
		
	}	//	init

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	WPAttributeEditor1 productAttribute1=null;
	private GridTab m_mTab = null;
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		//Product Category
		MLookup pcat = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2020, DisplayType.TableDir);
		pcatField = new WTableDirEditor ("M_Product_Category_ID", false, false, true, pcat);
		pcatField.addValueChangeListener(this);
		
	///	M_Product_category_ID=Env.getContextAsInt(Env.getCtx(), "#M_Product_Category_ID");
		
		
		//  C_charge_ID
		//MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 9950, DisplayType.TableDir);
		//chargeSearch = new WTableDirEditor("C_Charge_ID", true, false, true, lookupBP);
		//chargeSearch.addValueChangeListener(this);
		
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
	}   //  dynParameter
	

	/*
	 * 
	 * 
	 */
	public ArrayList productdata=new ArrayList();
	
	
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Orgnization");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText("Date :");
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);	
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");
		
		orgField.setReadWrite(true);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),4);
		
		//wareHouse
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select=0;
		int wareHouseId=0;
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
		wareHouseField.setEnabled(true);
		row1.appendCellChild(wareHouseLabel,1);
        row1.appendCellChild(wareHouseField,3);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setWidth("98%");

		//lOCATOR
		
		KeyNamePair[] locatorKeyNamePair = getLocators(ad_warehouse_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		locatorField.setWidth("98%");
	
		row1 = rows.newRow();
		row1.setStyle("background:#F5F5F5");

		/*row1.appendCellChild(pcatLabel,1);
		row1.appendCellChild(pcatField.getComponent(),2);
		pcatField.setReadWrite(true);*/
		//pcatField.setWidth("98%");
		
		//Farm
		
		KeyNamePair[] farmKeyNamePair = getFarm(M_Locator_ID);
		farmField.setRows(1);
		farmField.setMold("select");
		for (int i = 0; i < farmKeyNamePair.length; i++)
		{
			farmField.appendItem(farmKeyNamePair[i].getName(), farmKeyNamePair[i]);
		}

		row1.appendCellChild(farmLabel,1);
		row1.appendCellChild(farmField,2);
		farmField.addEventListener(Events.ON_SELECT, this);
		farmField.setWidth("98%");
		
		KeyNamePair[] prodKeyNamePair = getProduct(M_Locator_ID);
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < prodKeyNamePair.length; i++)
		{
			productField.appendItem(prodKeyNamePair[i].getName(), prodKeyNamePair[i]);
		}

		row1.appendCellChild(productLabel,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setWidth("98%");
		
		chargeField.setRows(1);
		chargeField.setMold("select");
		chargeField.setName("selectionCharge");
		chargeField.setWidth("98%");
		
		KeyNamePair[] chargeKeyNamePair = getCharges("");
		
		for (int i = 0; i < chargeKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeKeyNamePair[i].getName(), chargeKeyNamePair[i]);
		}
		row1.appendCellChild(chargeLabel,1);
		row1.appendCellChild(chargeField,2);
		chargeField.addEventListener(Events.ON_SELECT, this);
		chargeField.setWidth("98%");
		
		//Date
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this);
		
		//charge
		
		//row1.appendChild(chargeLabel);
		//row1.appendChild(chargeSearch.getComponent());
		//chargeSearch.setReadWrite(true);
		
			
		//Description
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		grpSelectionPanel.appendChild(parameterPanel);
		rows = parameterLayout2.newRows();	
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");

		descLabel.setValue("Description");
		desc = new Textbox();
		desc.setValue("");
		//desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		desc.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(desc,5);
		
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private void createMainPanel ()
	{

		System.out.println("createMainPanel()");
		productRow=null;
		data.clear();
		productList.clear();
		form.getChildren().clear();
		m_selectionList.clear();
		m_productList.clear();
		//m_qtyList.clear();
		//m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsList.clear();
		m_MovQtyList.clear();
		m_ChargeList.clear();
		summaryMap.clear();
		m_DesList.clear();
		chargeKeyNamePair=null;
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		grpSelectProd.setStyle("height:75%;width:99%;");// overflow:auto"); position:absolute;
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");

		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		
		//Object orgFieldValue = orgField.getValue();
		
	//	if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		//{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				addProductLines();
				confirmPanel.setEnabled("Ok", true);
			}
			else
			{
				confirmPanel.setEnabled("Ok", true);
			}
		//}		
		//else
		//{
			confirmPanel.setEnabled("Ok", true);
		//}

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

		productList=this.getProductList(AD_Org_ID,M_Locator_ID);
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
			
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Code");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Product");
			productColRow.appendCellChild(t,4);
			t=new Label("AttSetInss.");
			productColRow.appendCellChild(t,4);
			t=new Label("AvlQty");
			productColRow.appendCellChild(t,2);
			t=new Label("IssueQty");
			productColRow.appendCellChild(t,2);
			t=new Label("Description");
			productColRow.appendCellChild(t,5);
			t=new Label("Charge");
			//productColRow.appendCellChild(t,4);
			
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:98%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			
			BigDecimal total_AvlQty=Env.ZERO;
			int count=0;
			for (int i = 0; i < productList.size(); i++)
			{
				count=i;
				Vector productLine=(Vector)productList.get(i);
				addProductLine((i+1),productLine);
				//11 Oct 09
				 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
				/// if(m_AvlQty.signum()>-1)
				/// {	 
				//	 total_AvlQty=total_AvlQty.add(m_AvlQty);
				// }
				 System.out.print(count);
			}

			//productListPanel.appendChild(summaryLayout);
		}
	}
	
	private void addProductLine (int sl,Vector productLine)
	{
		
		int productId=0;
		String attributesetInstanceFrom="";
		String availableQty="";
		String attributesetInstanceFromId="";
		//07 July 10
		KeyNamePair pp=(KeyNamePair)productLine.get(1);;;
		productId=pp.getKey();
		
		attributesetInstanceFrom=(String)productLine.get(3); //2
		availableQty=(String)productLine.get(4); //3
		
		 attributesetInstanceFromId=""+(Integer)productLine.get(6);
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
		//addDisplay (product,availableQty);
		addDisplay (sl,product,attributesetInstanceFrom,attributesetInstanceFromId,availableQty,mAttributeInstance);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay (int sl,MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty,MAttributeInstance mAttributeInstance)
	//private void addDisplay (MProduct product,String availableQty)
	{
		productRow =productRows.newRow();

		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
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
		//add product value
		Label label = new Label(product.getValue());
		//label.setTooltiptext(productName);
		productRow.appendCellChild(label,2);
		
		// product name
		Label label1 = new Label(productName);
		productRow.appendCellChild(label1,4);
		// add attrib from
		Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
		labelAttributesetInstanceFrom.setWidth("98%");
		labelAttributesetInstanceFrom.setTooltiptext(""+attributesetInstanceFromId);
		
		productRow.appendCellChild(labelAttributesetInstanceFrom,4);
		m_attributesetInsList.add(attributesetInstanceFromId);
		
		// add avl Qty
		//07 July 10
		BigDecimal value = Env.ZERO;
		value=new BigDecimal(availableQty);
		value = value.setScale(2,RoundingMode.HALF_UP );
		Label labelAvailableQty= new Label (""+value); // 09 May 10
		//productRow.appendCellChild(labelAvailableQty,2);

		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		//add mov qty 
		//Textbox movQty = new Textbox();
		WNumberEditor   movQty = new WNumberEditor();
		movQty.setValue("0");
		//movQty.setWidth("40px");
		movQty.setReadWrite(false);
		productRow.appendCellChild(movQty.getComponent(),2);
		m_MovQtyList.add(movQty);
	
	//description
		Textbox descp = new Textbox();
		//descp.setValue("0");
		descp.setWidth("98%");
		descp.setEnabled(false);
		productRow.appendCellChild(descp,5);
		m_DesList.add(descp);
		
		//charge
		/*String chargeName="NoCharge";
		Listbox chargeField = new Listbox();
		
		chargeField.setRows(1);
		chargeField.setMold("select");
		chargeField.setName("selectionCharge");
		chargeField.setWidth("98%");
		if(chargeKeyNamePair==null)
		{
		chargeKeyNamePair = getCharges("");
		}
		for (int i = 0; i < chargeKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeKeyNamePair[i].getName(), chargeKeyNamePair[i]);
			String a=""+chargeKeyNamePair[i].getID();
			chargeName=chargeKeyNamePair[i].getName();
			
		}*/
		
		//Label label11 = new Label(chargeName);
		//productRow.appendChild(label11);
		//productRow.appendCellChild(chargeField,4);
		//m_ChargeList.add(chargeField);
		
	//	System.out.print(productRow);
		
		
	}	//	addDisplay

	ArrayList data=new ArrayList();
	public ArrayList getProductList(int AD_Org_ID,int M_Locator_ID)
	{
		data.clear();
		String qryExt="";
		if(M_Product_Category_ID>0)
		{
			qryExt=""+
			"AND  pc.M_Product_category_ID="+M_Product_Category_ID;
		}
		
		if(farm_ID > 0)
			qryExt=qryExt+" and asi.AD_Org_ID = "+farm_ID;
		
		if(product_ID > 0)
			qryExt=qryExt+" and s.M_Product_ID = "+product_ID;
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		//07 July 10		
		" SELECT  M_Product_ID,Value,Name, avlQty , M_AttributeSetInstance_ID,description "+
		" from ( "+
		"SELECT  M_Product_ID,Value,Name, sum(avlQty) avlQty , M_AttributeSetInstance_ID,description "+
		" from( "+
				
		" SELECT "+ 
		" s.M_Product_ID,max(p.Value) as Value,max(p.Name)as Name,"+ //1.2.3
		" sum(coalesce(s.qtyonhand ,0)) AS avlQty , "+ //4
		" sum (s.qtyonhand) as qtyonhand, "+ //5
		//-- Instance
		"  case when asi.M_AttributeSet_ID=0 then '0' else  asi.M_AttributeSetInstance_ID end as M_AttributeSetInstance_ID, "+
		" case when asi.M_AttributeSet_ID=0 then '0' else  asi.description end as description "+ //6,7
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
		//get filter by product category Egg
		" INNER JOIN m_product_category pc ON (p.m_product_category_id =pc.m_product_category_id) "+ // AND pc.m_product_category_parent_id =1000059) "+ //Egg
		//get data by organization and location
		" WHERE " +
		" s.AD_Org_ID="+AD_Org_ID+" " +
		" AND s.M_Locator_ID="+M_Locator_ID+" " +
		" AND s.AD_Client_ID="+AD_Client_ID+"" +
		//" and p.m_product_id=1002979 "+
		" and coalesce(s.qtyonhand ,0)!=0 "+
		"" + qryExt + 
		//" group by s.M_Product_ID ,s.M_AttributeSetInstance_ID,asi.description"+
		" group by s.M_Product_ID,asi.M_AttributeSet_ID,asi.description,asi.M_AttributeSetInstance_ID "+
		// quantity can not be zero
		//" having sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) > 0 " +
		" ) p group by M_Product_ID,Value,Name,description,M_AttributeSetInstance_ID )as pp where avlQty>0"+
		"");
		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
					line.add(pp);
					line.add(rs.getString(3));
					                                                //===========line1[product key pair]
					line.add(rs.getString(6));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(4));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getInt(1));						//=================line4[attrib set from id]#
					line.add(rs.getInt(5));
					data.add(line);
					count++;
					//System.out.println("count:"+count);
					if(count==100)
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

	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(int wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Locator.isintransit = 'N' and M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value";	
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getFarm(int locator_ID)
	{
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
			+"SELECT  distinct asi.AD_Org_ID,org.name \n" + 
			"\n" + 
			"FROM 	M_StorageOnhand s \n" + 
			"	INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID) \n" + 
			"	LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)  \n" + 
			"	LEFT JOIN AD_Org org ON (org.AD_Org_ID=asi.AD_Org_ID)  \n" + 
			"\n" + 
			"WHERE  s.AD_Org_ID="+AD_Org_ID+"  AND s.M_Locator_ID= "+locator_ID
			+ " AND s.AD_Client_ID="+AD_Client_ID+" and coalesce(s.qtyonhand ,0)!=0 "
			+"\n" 
			+ " order by org.name  ";	
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getProduct(int locator_ID)
	{
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String cond="";
		
		if(farm_ID > 0)
			cond=" and asi.AD_Org_ID = "+farm_ID;
			
		
		String sql = ""
			+"SELECT distinct p.M_Product_ID,p.value||'-'||p.name as prod \n" + 
			"\n" + 
			"FROM 	M_StorageOnhand s \n" + 
			"	INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID) \n" + 
			"	LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)  \n" + 
			"	LEFT JOIN AD_Org org ON (org.AD_Org_ID=asi.AD_Org_ID)  \n" + 
			"\n" + 
			"WHERE  s.AD_Org_ID="+AD_Org_ID+"  AND s.M_Locator_ID= "+locator_ID
			+ " AND s.AD_Client_ID="+AD_Client_ID+" and coalesce(s.qtyonhand ,0)!=0 "
			+cond
			+"\n" 
			+ " order by prod  ";	
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getWareHouses

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	KeyNamePair[] locatorKeyNamePair ;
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
		if (source instanceof Checkbox)
		{
			confirmPanel.setEnabled("Ok", true);
			/// cmd_DeleteLine(source);
			cmd_selection(source);
			
		}	//	JCheckBox or JRadioButton
		
		else if (source == wareHouseField)
		{
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorField.removeAllItems();
			M_Locator_ID=0;
			dispose();


			farmField.removeAllItems();;
			farm_ID=0;
			
			productField.removeAllItems();
			product_ID=0;
			
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
				if(ad_warehouse_id >0)
				{
					locatorKeyNamePair = getLocators(ad_warehouse_id);
					KeyNamePair[] keyNamePair = locatorKeyNamePair;
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
				//dispose();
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
				M_Product_Category_ID=0;
				pcatField.setValue(0);
				createMainPanel();
				enableOK();
			}
			
			KeyNamePair[] farmKeyNamePair = getFarm(M_Locator_ID);
			farmField.removeAllItems();;
			farm_ID=0;
			
			for (int i = 0; i < farmKeyNamePair.length; i++)
			{
				farmField.appendItem(farmKeyNamePair[i].getName(), farmKeyNamePair[i]);
			}

			
			KeyNamePair[] prodKeyNamePair = getProduct(M_Locator_ID);
			productField.removeAllItems();
			product_ID=0;
			
			for (int i = 0; i < prodKeyNamePair.length; i++)
			{
				productField.appendItem(prodKeyNamePair[i].getName(), prodKeyNamePair[i]);
			}
	
		}
		else if (source == farmField)
		{
			ListItem listitemLocator = farmField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				farm_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
				
				createMainPanel();
				enableOK();
			}
			
			KeyNamePair[] prodKeyNamePair = getProduct(M_Locator_ID);
			productField.removeAllItems();
			product_ID=0;
			
			for (int i = 0; i < prodKeyNamePair.length; i++)
			{
				productField.appendItem(prodKeyNamePair[i].getName(), prodKeyNamePair[i]);
			}
	
		}
		else if (source == productField)
		{
			ListItem listitemLocator = productField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				product_ID=Integer.valueOf( locatorFieldvalue+"").intValue();

				createMainPanel();
				enableOK();
			}
			
		}
		
		else if (source == chargeField)
		{
			ListItem listitemLocator = chargeField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				charge_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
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
				
				if(charge_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Please Enter Charge .");
					isEntered=false;// 29 July 09
					return ;
				}

				BigDecimal TotalQty=Env.ZERO;
				BigDecimal TotalMovementQty=Env.ZERO;
				String productName="";
				MProduct product1=null; 
				String givenMovementList_msg="<b><font size=1>Confirm Internal Qty.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr>" +
							    "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>" + /// ;
							  //  if(productCategory_ID==1)
							  //  {
							  //  	givenMovementList_msg=givenMovementList_msg+"<td BGCOLOR='#87AFC7'><font size=1>AttribFrom</font></td>" ;
							  //  }
							//	givenMovementList_msg=givenMovementList_msg+"<td BGCOLOR='#4E9258'><font size=1>MoveToLoc</font></td>" +
							"<td BGCOLOR='#33ccff'><font size=1>AttributeSetInstance</font></td>" +	
							"<td BGCOLOR='#33ccff'><font size=1>AvlQty</font></td>" +
								"<td BGCOLOR='#33FFCC'><font size=1>MoveQty</font></td>" +
							"</tr>";
								
				HashMap moveMap=new HashMap(); //12 Oct 09				
				//validations
				boolean isAtLeastOneSelected=false;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						isAtLeastOneSelected=true;
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName();

							WNumberEditor issueqty=(m_MovQtyList.get(i));
							TotalMovementQty=TotalMovementQty.add((BigDecimal) issueqty.getValue());
						
						
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						TotalQty=Env.ZERO;
						TotalQty=TotalQty.add((BigDecimal) issueqty.getValue());
						//String mAttributeSetInstanceFromDesc="";
						/*if(productCategory_ID==1)
						{
							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
	
							MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
							mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();
						}*/
						//System.out.print("TotalQty::"+TotalQty+"TotalQty.compareTo(m_AvlQty)::"+TotalQty.compareTo(m_AvlQty));
						
						//if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
						if(((BigDecimal) issueqty.getValue()).compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "internal use qty must be less than/equal avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
							isEntered=false;// 29 July 09
							return;
						}
						if(((BigDecimal) issueqty.getValue()).compareTo(Env.ZERO)<=0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Internal use  qty can not be less than/equal Zero .["+product1.getName()+"-"+product1.getValue()+""+"]");
							isEntered=false;// 29 July 09
							return;
						}
						String attributeSetInstance_ID= (String)m_attributesetInsList.get(i);
						int m_AttributeSetInstance_ID = Integer.parseInt(attributeSetInstance_ID);
						String attrbs="";
						if(m_AttributeSetInstance_ID > 0) {
							MAttributeSetInstance attr=new MAttributeSetInstance (Env.getCtx(),m_AttributeSetInstance_ID,null);
							attrbs=attr.getDescription();
						}
						/*Listbox chargeField = (Listbox)m_ChargeList.get(i);
						Object chargeFieldvalue =null;
						ListItem listitem = chargeField.getSelectedItem();
						KeyNamePair chargeFieldKeyNamePair = null;
						int C_Charge_ID=0;
						if (listitem != null)
						{
							chargeFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							chargeFieldvalue= chargeFieldKeyNamePair.getKey();
						}
						if(chargeFieldvalue==null)
						{
							FDialog.error(m_WindowNo, form,"FillMandatory", "Select Charge ");
							isEntered=false;// 
							return;
						}
						
						C_Charge_ID = Integer.valueOf( chargeFieldvalue+"").intValue();
						if(C_Charge_ID<=0)
						{
							FDialog.error(m_WindowNo, form,"FillMandatory", "Select Charge ");
							isEntered=false;// 
							return;
						}*/
						
						//  Locator
					/*	Object locatorFieldvalue =null;
						ListItem listitem = locatorField.getSelectedItem();
						KeyNamePair locatorFieldKeyNamePair = null;
						int M_Locator_ID=0;
						if (listitem != null)
						{
							locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							locatorFieldvalue= locatorFieldKeyNamePair.getKey();
						}
						if(locatorFieldvalue!=null)
						{
							M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
						}

						if(locatorFieldvalue!=null)
						{
							M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
						}
						if(M_Locator_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select location From");
							isEntered=false;// 29 July 09
							return;
						}
					*/
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" + /// ;
									"<td><font size=-2>"+attrbs+"</font></td>" + /// ;

									///	if(productCategory_ID==1)
								///	{	
								///		givenMovementList_msg=givenMovementList_msg+"" +"<td><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>" ;
								///	}
									//givenMovementList_msg=givenMovementList_msg+"<td><font size=-2>"+orgName+"["+locName+"]"+"</font></td>" +
									////givenMovementList_msg=givenMovementList_msg+"<td><font size=-2>["+locName+"]"+"</font></td>" +
									"<td><font size=-2>"+m_AvlQty+"</font></td>" +
									"<td><font size=-2>"+(BigDecimal) issueqty.getValue()+"</font></td>" +
								    "</tr>";
									
									//12 Oct 09
									Vector v=new Vector();
									BigDecimal sumQty=Env.ZERO;
									BigDecimal qty2=(BigDecimal) issueqty.getValue();
									if(moveMap.containsKey(""+M_Product_ID1))
									{
										v=(Vector)moveMap.get(""+M_Product_ID1);
										BigDecimal qty1=Env.ZERO;
										qty1=(BigDecimal)v.get(1);
										sumQty=qty1.add(qty2);
										v.set(1,sumQty);
									}
									else
									{
										sumQty=qty2;
										v.add(0, product1.getValue());
										v.add(1,sumQty);
										moveMap.put(""+M_Product_ID1, v);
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

				//12 Oct 09
				BigDecimal qty3=Env.ZERO;
				givenMovementList_msg=givenMovementList_msg+"<tr><td colspan=4>";
				Set entries = moveMap.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      Vector v1=new Vector();
			      v1=(Vector)entry.getValue();
			      String prodVal=(String)v1.get(0);
			      BigDecimal qty1=(BigDecimal)v1.get(1);
			      String str=prodVal+":"+qty1;
			      givenMovementList_msg=givenMovementList_msg+"" +
			      		"<tr >" +
			      		"<td BGCOLOR='#87AFC7'><font size=-2>"+prodVal+"</font></td>" +
			      		"<td BGCOLOR='#FFFF00'><font size=-2></font></td>" +
			      		"<td BGCOLOR='#FFFF00'><font size=-2></font></td>" +
			      		"<td BGCOLOR='#FFFF00'><font size=-2>"+qty1+"</font></td>" +
						"</tr>" 
					;
			      qty3=qty3.add(qty1);
			    }
			    givenMovementList_msg=givenMovementList_msg+"</td></tr>" ;
				 givenMovementList_msg=givenMovementList_msg+"" +
			 		"<tr>" +
			 			"<td ><font size=-2>GrantTotal:</font></td>" +
			 			"<td colspan=3><font size=-1><center>Product:<b>"+qty3+"</center></b></font></td>" +
			 		"</tr>" +
			 		"";

				givenMovementList_msg=givenMovementList_msg+"</table>";
				givenMovementList_msg=givenMovementList_msg+"<table>";
				
				try {
					FDialog.ask(m_WindowNo, form,"",givenMovementList_msg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									if(!isSave)
									{	
										internalUse_Save();
									}
									else
									{
										info="Record Already Saved.";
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
									System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
								}	
								if(isSave)
								{	
									if(info !=null && !info.equals(""))
									{
										//01 Sep 09				
										//FDialog.info(m_WindowNo, form, info);	
									}
								}
								else{
									if(info !=null && !info.equals(""))
									{
										FDialog.error(m_WindowNo, form, "Rollbacked:",info);
										info="";												
									}
								}
						}
					});
				} 
				catch (Exception e1) {
				}
				//
				
			} catch (Exception e1) 
			{
				e1.printStackTrace();
			}
			////if(productList.size()!=0)
				//saveIntenalUse__isCheck();
				
			///	internalUse_Save();
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
			System.out.println("AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");
			
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				//createMainPanel();
				enableOK();
			}
		}
	}	
	
	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);

				//Textbox movQty = (Textbox)m_MovQtyList.get(i);
				WNumberEditor movQty = (WNumberEditor)m_MovQtyList.get(i);
				movQty.setReadWrite(selected);
				Textbox descp = (Textbox)m_DesList.get(i);
				descp.setEnabled(selected);
				if(selected==false) {movQty.setValue("0"); descp.setValue("0");}
				return;
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
	}	//	cmd_selection
	
	
//	String mInventory_DocNO="";
	private void internalUse_Save()
	{
		
		
		String 	mInventory_DocNO="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		
		
		try {
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;// 29 July 09
				return ;
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
		if(charge_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Enter Charge .");
			isEntered=false;// 29 July 09
			return ;
		}
	    ////////////	
		boolean isAtLeastOneSelected=false;
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				isAtLeastOneSelected=true;
				break;
		     }		
		
		}
		
		//if no row selected		
		if(!isAtLeastOneSelected)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
	/////////	
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int mInventory_ID=0;
		//boolean isProcessed=false;
		//try
		//{
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
			
			Object wareHouseFieldvalue =null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		
			try
				{
				 isAtLeastOneSelected=false;
						String description="";
						description=new String(desc.getValue());
						MInventory mInventory=null;
					//for (int i = 0; i < m_selectionList.size(); i++)
					//{
					//if (isSelectionSelected(m_selectionList.get(i)))
					//{
						trx=null;
				       	trx = Trx.get(Trx.createTrxName(trxName), true);
				       	trx.start();
						if(trx.isActive())
					     {	
					     set_TrxName(trx.getTrxName());
						if(productList!=null)
						{
					      
							int C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
					      	mInventory=new MInventory(Env.getCtx(), 0, get_TrxName());
					      	mInventory.setAD_Org_ID(AD_Org_ID);
					      	mInventory.setM_Warehouse_ID(M_Warehouse_ID);
					      	mInventory.setMovementDate(DateTrx);
					      	mInventory.setC_DocType_ID(C_DocType_ID); //======1000023
					      	//mInventory.setDocAction(mInventory.DOCACTION_Complete);
					      	mInventory.setIsApproved(true);
					      	mInventory.setDescription(description);
					      	mInventory.setProcessed(false);
					      	boolean isSaveSO=mInventory.save();
							mInventory_ID=mInventory.get_ID();

							if(!isSaveSO)
							{
								System.out.println("Internal Use not saved");
							}
							else
							{
							//	isInternalUseCreated=true;
								mInventory_ID=mInventory.get_ID();
								mInventory_DocNO=mInventory.getDocumentNo();
								info=info+mInventory_DocNO;
								
								
							}
							int LineNo=10;
							int createdLine=0;
						if(isSaveSO){
							
								for (int i = 0; i < m_selectionList.size(); i++)
								{
									if (isSelectionSelected(m_selectionList.get(i)))
									{
									Vector internaluse_ProductLine=(Vector)productList.get(i);
									MInventoryLineExt mInventoryLine=null;
									mInventoryLine=new MInventoryLineExt(mInventory);
									mInventoryLine.setM_Inventory_ID(mInventory_ID);
									mInventoryLine.setInventoryType("C");
									mInventoryLine.setAD_Org_ID(AD_Org_ID);
									String Prduct_ID= String.valueOf(internaluse_ProductLine.get(5));
									mInventoryLine.setM_Product_ID(Integer.parseInt(Prduct_ID));
									
									String m_AttributeSetInstance_ID= String.valueOf(internaluse_ProductLine.get(6));
									mInventoryLine.setM_AttributeSetInstance_ID(Integer.parseInt(m_AttributeSetInstance_ID));
									WNumberEditor issueqty=(m_MovQtyList.get(i));
									mInventoryLine.setQtyInternalUse((BigDecimal) issueqty.getValue());
									String availableQy= String.valueOf(m_AvlQtyList.get(i));
									//mInventoryLine.setQtyBook(new BigDecimal(availableQy));
									
									if(((BigDecimal)issueqty.getValue()).compareTo(new BigDecimal(availableQy))==1)
									{
										FDialog.error(m_WindowNo, form, "Issue Qty cannot be greater than availableqty");
											isEntered=false;// 
											return;
									}
									mInventoryLine.setLine(LineNo);
									mInventoryLine.setM_Locator_ID(M_Locator_ID);;;
									mInventoryLine.setAD_Org_ID(AD_Org_ID);
									//line charge
									/*Listbox chargeField = (Listbox)m_ChargeList.get(i);
									Object chargeFieldvalue =null;
									ListItem listitem = chargeField.getSelectedItem();
									KeyNamePair chargeFieldKeyNamePair = null;
									int C_Charge_ID=0;
									if (listitem != null)
									{
										chargeFieldKeyNamePair = (KeyNamePair)listitem.getValue();
										chargeFieldvalue= chargeFieldKeyNamePair.getKey();
									}
									if(chargeFieldvalue==null)
									{
										FDialog.error(m_WindowNo, form,"FillMandatory", "Select Charge ");
										isEntered=false;// 
										return;
									}
									
									C_Charge_ID = Integer.valueOf( chargeFieldvalue+"").intValue();
									if(C_Charge_ID<=0)
									{
										FDialog.error(m_WindowNo, form,"FillMandatory", "Select Charge ");
										isEntered=false;// 
										return;
									}*/
									//String C_Charge_ID= String.valueOf(internaluse_ProductLine.get(3));
									//mInventoryLine.setC_Charge_ID(Integer.parseInt(C_Charge_ID));
									mInventoryLine.setC_Charge_ID(charge_ID); //(C_Charge_ID);
									//
									String descrip=(((Textbox)m_DesList.get(i)).getValue());
									mInventoryLine.setDescription(descrip);
									
									mInventoryLine.setProcessed(false);
									boolean  isSave_mInventoryLine=mInventoryLine.save();
									info="";
									if(!isSave_mInventoryLine)
									{
										System.out.println(" Line not saved yyy");
										info=info+"\n<font color=red size=3>Error : Internaluse :"+mInventory_DocNO+ "(Line Not Saved) Not Completed.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
										}
									else
									{
										LineNo +=10;
										createdLine +=1;
									}


									if(!isSave_mInventoryLine)
									{
										System.out.println(" Line not saved");
										info=info+"\n<font color=red size=3>Error : SalesOrder :"+mInventory_DocNO+ "(Line Not Saved) Not Completed.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
									}
							}
						 }
						}
						if(mInventory_ID >0)
						{
									
							/*System.out.println("run process 1 start");
							String status = mInventory.completeIt();
							mInventory.setDocStatus(status);
							mInventory.save();
							System.out.println("run process 1 end\n\n\n\n\n\n======================================");
							isSave=true;
							*/
							
							
									mInventory.setDocAction(mInventory.DOCACTION_Complete);
									//isProcessed=false;
									boolean isProcessed=mInventory.processIt(mInventory.DOCACTION_Complete);
									boolean isSaved=mInventory.save();
									if(isSaved)
									{
										FDialog.info(m_WindowNo, form, "saved Document No:"+mInventory_DocNO);
										System.out.println("saved"+mInventory_DocNO);
										trx.commit();
										clearAll();
										//SessionManager.getAppDesktop().closeActiveWindow();
									}
									else
									{
										System.out.println("Not saved");
										trx.rollback();
									}
									//all process
									/*if(!mInventory.save())
									{	
										System.out.println("SO Line not saved");
										info=info+"\n<font color=red size=3>Error : SalesOrder :"++ "(Line Not Saved) Not Completed.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
									}
								
									else
									{
										isProcessed=true;
										//clearAll();
									}*/
									
						}
						else
						{
							System.out.println("Error");
							isSave=false;
							trx.rollback();
							FDialog.error(m_WindowNo, form, "Error",""+info);
						}
				}
					     }
				}
			catch (Exception e)
			   {
				    System.out.println("Organization Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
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
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(trx != null) {trx.close(); trx=null;}
				 //  System.gc();
			   }
			//isSave=true;
			
			}
	//	catch (Exception e1) 
	//	{
	//		e1.printStackTrace();
	//	}
			
	//}
	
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
	
	private void clearAll(){
		//createMainPanel();
		productRow=null;
		m_SelectList.clear();
		productList.clear();
		m_attributesetInsList.clear();
		//m_qtyList.clear();
		m_AvlQtyList.clear();
		m_MovQtyList.clear();
		m_DesList.clear();
		m_ChargeList.clear();
		confirmPanel.setEnabled("Ok", true);
	}
	boolean IsSOTrx=false;
	String MovementType="";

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

		  
		confirmPanel.setEnabled("Ok", true);
	}
	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialPhysicalInventory))
		{
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}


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
	 *  Property Listener
	 *  @param e event
	 */
	int C_Charge_ID=0;
	BigDecimal prodQty=Env.ZERO;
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
					KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
					wareHouseField.removeAllItems();
					locatorField.removeAllItems();
					pcatField.setValue(0);
					M_Product_Category_ID=0;
					dispose();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					
					farmField.removeAllItems();;
					farm_ID=0;
					
					productField.removeAllItems();
					product_ID=0;
						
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
		if(((String)name).equals("M_Product_Category_ID"))
		{
			if(value != "" && value != null)
			{	
				M_Product_Category_ID=Integer.parseInt((""+value));
				clearAll();
				createMainPanel();
					
			}
			}
		
	}   //  
	/*
	 * Display Grand total 
	 * 
	 */
	
	private GridWindow m_mWindow = null;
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

	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * 
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	/*
	 *
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * 
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}

	
	/*
	 * Get description
	 */
	public String getDescription()
	{
		return description;
	}
	
	/*
	 * set description
	 */
	public void setDescription(String desc)
	{
		description=desc;
	}
	private KeyNamePair[] getCharges(String a)
	{
		String sql = ""
			+"SELECT C_Charge_ID,Name  FROM  C_Charge  " +
					" ORDER BY Name";	
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Charge", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getCharges
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx
	
	public String get_TrxName()
	{
		return m_trxName;
	}



}
