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
 * @work- create drafted movement document for ice cream Production		*		  						
 * 																		*
 * @author Rifatul Islam Him											*
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       jan 23 , 2013									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import javax.swing.text.StyledEditorKit.BoldAction;

import org.adempiere.report.jasper.ReportStarter;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MQuery;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.MStorageReservation;
import org.compiere.model.MUOM;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_T_Requisition;
import org.compiere.model.X_T_RequisitionLine;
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
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.sysnova.webui.factory.ContractFarmRequisition;

/**
 * 
 * This ContractFarmRequisition is for sending requisition for CBF
 *	
 */
public class WContractFarmRequisition extends ContractFarmRequisition implements IFormController, EventListener, ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WContractFarmRequisition.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList mfgselectionList = new ArrayList();
	private ArrayList mfgdeleteList = new ArrayList();
	private ArrayList batchList = new ArrayList();
	private ArrayList orgList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	private ArrayList<BigDecimal> m_req_qty = new ArrayList<BigDecimal>();
	private ArrayList<WNumberEditor> m_req_qty_final = new ArrayList<WNumberEditor>();
	
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label locatorLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectMFG = new Groupbox();
	
	private HashMap<Integer,ArrayList> batchData = new <Integer,ArrayList> HashMap();
	
	////////////////////////////////////////////////////////////////////////
	/** MWindow                 */
	
	/** Other parameters   */
	//10 may change
//	Trx trx = null;
//	String trxName="ProductionTrx";

	String trxName=Trx.createTrxName("WTM");
	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	
	GridField m_gridField=null;
	
	private Groupbox xtaProdMainPanel = new Groupbox();
	private Groupbox xtaProdSubPanel = new Groupbox();
    /** Button to add extra product*/
    
    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	private Label mfgdateLabelfrom = new Label();
	private WDateEditor mfgdateFieldfrom = new WDateEditor();
	private Label mfgdateLabelTO = new Label("To");
	private WDateEditor mfgdateFieldTo = new WDateEditor();
	
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox wareHouseField1 = new Listbox();
	private Listbox locatorField = new Listbox();
	private Label wareHouseLabel = new Label();
	private Label wareHouseLabel1 = new Label();
	private int AD_Org_ID=0;
	private int IceCream_Org_ID=1000002;
	//private int IceCream_Org_ID=11;
	private int FrozenFood_Org_ID=1000003;
	private int M_Locator_ID=0;
	int ad_warehouse_id=0;
	int ad_warehouse_id1=0;
	int lblnbr=1;
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	private WNumberEditor productReqAmt = new WNumberEditor();
	private WNumberEditor productAmt = new WNumberEditor();
	Row productColRow=null;
	Panel productListPanel = new Panel();
	private String info="";
	private String Movement_docNO="";
	int M_Production_ID=0;
	//private Splitter splitPane	= new Splitter();
	HashMap givenProductList_hm=new HashMap();
	int statusID=0; 
	boolean isSave=false; 
	boolean isEntered=false; 
	String versionNo="versionNo 2.0 (November 18, 2013)-RiFat"; 
	HashMap  totalQtyMap=new HashMap ();
	
	private Textbox description = new Textbox();
	private Button srcbtn = new Button();
	private Button editbtn = new Button();
	private Button addbtn = new Button();
	private Button voidbtn = new Button("MFG Order Void");
	
	Panel mfgListPanel = new Panel();
	Grid mfgLayout = new Grid();
	Rows mfgRows = mfgLayout.newRows();
	Row mfgRow=null;
	
	/////////////////////////////////////////////////////////////
	private Listbox bpartnerField = new Listbox(); //06 Aug 09
	private Label bpartnerLabel = new Label("Farmer");
	private WSearchEditor bpartnerSearch = null;
	int m_C_BPartner_ID=0;
	
	private Label BatchLabel = new Label("Batch");
	private Listbox BatchField = new Listbox();
	int M_Batch_ID =0;
	DecimalFormat df = new DecimalFormat();
	private Label priorityLabel = new Label("Priority");
	private Listbox priorityField =  new Listbox();
	int priority_ID=0;
	Label dateRequiredLabel=new Label("Date Required");
	private WDateEditor dateRequiredField =new WDateEditor("dateRequired", true, false, true,null);
	private ArrayList<Integer> m_birdList = new ArrayList<Integer>();
	/////////////////////////////////////////////////////////
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 *  
	 */
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public WContractFarmRequisition()
	{
		log.info("");
		try
		{
			 Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
				try
				{
					 confirmPanel = new ConfirmPanel(true);
					 dynParameter();
					 int StatusID =getStatusID();
					 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
					/* if(StatusID==0)
					 {
						String sms="Don't Login with * Organization"; 
						FDialog.warn(m_WindowNo,sms, "Error");
						return ;
						 
					 }
					 else{
					*/	 
						 createSelectionPanel();

					 //}
					//	Center
					//createMainPanel();
					confirmPanel.addActionListener(Events.ON_CLICK, this);
				}
				catch(Exception e)
				{
					log.log(Level.SEVERE, "", e);
				}
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
		//sizeIt();
	}	//	init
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
		
		if (grpSelectMFG != null)
			grpSelectMFG.getChildren().clear();
		
		mfgdeleteList.clear();
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	//WNumberEditor issueQty = new WNumberEditor();
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Organization
		
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		//AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		
		int AD_Column_ID = 1402;   
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		addproductSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		addproductSearch.addValueChangeListener(this);
		
		//issueQty = new WNumberEditor("issueQty", false, false,true, DisplayType.Quantity, "");
		
	//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//mfgdateFieldfrom.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	//	mfgdateFieldTo.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		 int status_id=0;
		 for (int i = 0; i < orgLookup.getSize(); i++)
	     {
          Object obj = orgLookup.getElementAt(i);
          if (obj instanceof KeyNamePair)
          {
          	
              KeyNamePair lookupKNPair = (KeyNamePair) obj;
              int y=lookupKNPair.getKey();
              if(orgLookup.getSize()==2 && y!=-1)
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
	/******************************Frozen Food********************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	//private void createSelectionPanel (boolean order, boolean invoice, boolean project) //17 June 09
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("Warehouse");
		wareHouseLabel1.setValue("Requisition To");
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Request Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		//Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		//Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("95%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
	//	orgField.setReadWrite(false);
		//orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		//row1.appendChild(orgField.getComponent());
		row1.appendCellChild(orgField.getComponent(),2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");	
		orgLabel.setStyle("font-weight:bold;");
		
		//tonew warehouse
		//wareHouse
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses1(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");			
		wareHouseField.setWidth("200px");
		//wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		//row1.appendChild(wareHouseField);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		//wareHouseField.setStyle("width:250px");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");	
		wareHouseLabel.setStyle("font-weight:bold;");
		//==========================================
		/*
		////towareHouse
		wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField1.setRows(1);
		wareHouseField1.setMold("select");
		
		for (int i = 1; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField1.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			ad_warehouse_id1=wareHouseKeyNamePair[i].getKey();
		}
		//row1.appendChild(wareHouseLabel1);
		//row1.appendChild(wareHouseField1);
	//	row1.appendCellChild(wareHouseField1,3);
		wareHouseField1.addEventListener(Events.ON_SELECT, this);
		//wareHouseField1.setStyle("width:250px");
		*/
				
		row1.appendCellChild(dateLabel,1);
		//row1.appendChild(dateField.getComponent());
		row1.appendCellChild(dateField.getComponent(),2);
		dateLabel.setStyle("font-weight:bold;");
		
		//row1.appendChild(mfgdateLabelfrom);
		mfgdateLabelfrom.setValue("MFG From");
		//row1.appendCellChild(mfgdateFieldfrom.getComponent(),2);
		//row1.appendChild(mfgdateLabelTO);
		//row1.appendCellChild(mfgdateFieldTo.getComponent(),2);		
		/*
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendChild(lblProduct);
		//row1.appendChild(productField);
		row1.appendCellChild(productField,3);
		//productField.setStyle("width:250px");
		productField.addEventListener(Events.ON_SELECT, this);

		row1.appendChild(lblQty.rightAlign());
		//row1.appendChild(productQty);
		row1.appendCellChild(productQty,3);
		productQty.addEventListener(Events.ON_CHANGE, this);
		
		String tooltiptext="Enter move Document number & Press Here.";
		srcbtn.setTooltiptext(tooltiptext);
		srcbtn.setStyle("height: 33px");
		srcbtn.setWidth("100px");
		srcbtn.setLabel("Search");
		//srcbtn.setImage("/images/Find24.png");
		srcbtn.setImage(ThemeManager.getThemeResource("images/Find24.png"));
		row1.appendCellChild(srcbtn,2);
		srcbtn.setVisible(true); 
		srcbtn.addEventListener(Events.ON_CLICK, this);
		*/
		
		//================================
		row1 = rows.newRow();
		bpartnerLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(bpartnerLabel,1);
		KeyNamePair[] bpartnerKeyNamePair = getBPartners(AD_Org_ID);
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		//bpartnerField.setWidth("200px");
		for (int i = 0; i < bpartnerKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
		}
		bpartnerField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(bpartnerField,2);
		//row1.appendCellChild(bpartnerSearch.getComponent(),2);
		ZKUpdateUtil.setWidth(bpartnerField, "100%");	
		
		BatchLabel.setStyle("font-weight:bold;");
		BatchField.removeAllItems();
		BatchField.setRows(1);
		BatchField.setMold("select");
		row1.appendCellChild(BatchLabel,1);
		row1.appendCellChild(BatchField,2);
		BatchField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(BatchField, "100%");	
		
		//===================================
		row1.appendCellChild(priorityLabel,1);
		priorityLabel.setStyle("font-weight:bold");
		priorityField.setRows(1);
		priorityField.setMold("select");
		priorityField.setName("type");
		KeyNamePair[] priorityKeyNamePair = getPriorityList();
		priorityField.setRows(1);
		priorityField.setMold("select");
		priorityField.setWidth("150px");
		for (int i = 0; i < priorityKeyNamePair.length; i++)
		{
			priorityField.appendItem(priorityKeyNamePair[i].getName(), priorityKeyNamePair[i]);
		}
		priorityField.setEnabled(true);
		priorityField.addActionListener(this);
		row1.appendCellChild(priorityField,2);
		ZKUpdateUtil.setWidth(priorityField, "100%");	
		
		
		//=======================
				
		row1 = rows.newRow();
		
		dateRequiredLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateRequiredLabel,1);
		row1.appendCellChild(dateRequiredField.getComponent(),2);	
		
		productSearchlbl1.setValue("Add Product");
		row1.appendCellChild(productSearchlbl1,1);
		row1.appendCellChild(addproductSearch.getComponent(),2);
		ZKUpdateUtil.setWidth(addproductSearch.getComponent(), "100%");	
		productSearchlbl1.setStyle("font-weight: bold");
		
		availLbl.setValue("Request Qty");
		row1.appendCellChild(availLbl,1);
		//availLblValue.setValue("0.00");
		productAmt = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
		productAmt.addValueChangeListener(this);
		row1.appendCellChild(productAmt.getComponent(),1);
		availLbl.setStyle("font-weight: bold");
				
		//String tooltiptext="Enter move Document number & Press Here.";
		//srcbtn.setTooltiptext(tooltiptext);
		addbtn.setStyle("height: 33px;font-weight: bold");
		addbtn.setWidth("150px");
		addbtn.setLabel("New Record");
		//srcbtn.setImage("/images/Find24.png");
		addbtn.setImage(ThemeManager.getThemeResource("images/Save24.png"));
		row1.appendCellChild(addbtn,1);
		addbtn.setVisible(true); 
		addbtn.setEnabled(false);
		addbtn.addEventListener(Events.ON_CLICK, this);
		//
		//row1 = rows.newRow();
		row1 = rows.newRow();
		
		
		Label Desc =new Label();
		Desc.setValue("Description");
		Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		description.setMultiline(true);
		//row1.appendChild(description);
		row1.appendCellChild(description,8);
		description.setStyle("width:100%;left:0%");
		Desc.setStyle("font-weight: bold");
		
	//	parameterLayout2.setVisible(true);
		
		//grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.setStyle(" background:#ccffff");
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", true);
		mfgOrderList.clear();
		createMainPanel();
		m_birdList.clear();
		///addDisplay(false);
		//addDisplay();
	}	//	createSelectionPanel
	Label productSearchlbl1 =new Label();
	private WSearchEditor addproductSearch = null;
	private Label availLbl = new Label();
	private Label availLblValue = new Label();
	
	private Label issueLbl = new Label();
	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	private int Dry_Fish_Plant_CTG_Org_ID=1000042;
	private KeyNamePair[] getWareHouses1(String orgId)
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
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					//+" and name like '%Raw Materials%'"
					+" ORDER BY Value";
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	Checkbox cball = new Checkbox();
	private void addDisplay(){
		confirmPanel.setEnabled("Ok", false);
		if(mfgRow !=null)
		{
			mfgRow.getChildren().clear();
		}

		if(mfgRows !=null)
		{
			mfgRows.getChildren().clear();
		}
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		batchData.clear();
		totalQtyMap.clear();
		givenProductList_hm.clear();
		m_req_qty.clear();
		m_req_qty_final.clear();
		mfgdeleteList.clear();

		
		mfgListPanel.setStyle("width:100%; height:100%;  overflow:auto");
		mfgListPanel.appendChild(mfgLayout);
		grpSelectProd.appendChild(mfgListPanel);
		
		//grpSelectProd.appendChild(productListPanel);
		//productListPanel.setStyle("width:100%; height:60%;top:27%; right:1%;"
				//+ " position:absolute; overflow:auto");
		//productListPanel.appendChild(productLayout);
		
		
		mfgRow =mfgRows.newRow();
		cball.setLabel("");
		cball.setChecked(false);
		cball.addEventListener(Events.ON_CHECK, this);
		cball.setLabel("Select");
		cball.setStyle("font-weight: bold;color:#666699");
		Label hdr = new Label("Select");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,1);
		
		 hdr = new Label("Delete");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,1);
		
		 hdr = new Label("Batch");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,1);
		
		hdr = new Label("Product");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,2);
		
		hdr = new Label("Category");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,2);
		
		hdr = new Label("UOM");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,2);
				
		hdr = new Label("Description");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,2);
		
		hdr = new Label("Request Qty");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,2);
		
		
		
		
		mfgselectionList.clear();
		mfgdeleteList.clear();
		batchList.clear();
		mfgdeleteList.clear();
		for (int i = 0; i < mfgOrderList.size(); i++)
		{
			Vector productLine=(Vector)mfgOrderList.get(i);
					
			mfgRow =mfgRows.newRow();
			
			boolean selected = true;
			String title = "";
			Checkbox cb = new Checkbox();
			cb.setSelected(true);
			cb.setEnabled(true);
			cb.addActionListener(this);		
			mfgselectionList.add(cb);
			mfgRow.appendCellChild(cb,1);
			//cb.addEventListener(Events.ON_CHECK, this);
			
			 selected = true;
			 title = "";
			Checkbox cb2 = new Checkbox();
			cb2.setSelected(false);
			cb2.setEnabled(true);
			cb2.addActionListener(this);		
			mfgdeleteList.add(cb2);
			mfgRow.appendCellChild(cb2,1);
			//cbd.addEventListener(Events.ON_CHECK, this);
					
			
			int batch_ID = Integer.valueOf(productLine.get(0)+"").intValue();
			batchList.add(batch_ID);
			X_M_Batch batch = new X_M_Batch(Env.getCtx(), batch_ID, null);
			mfgRow.appendCellChild(new Label(batch.getValue()),1);
			
						
			int M_Product_ID = Integer.valueOf(productLine.get(1)+"").intValue();
			m_productList.add(M_Product_ID);
			MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
			mfgRow.appendCellChild(new Label(bproduct.getValue()+"-"+bproduct.getName()),2);
			
			String cat = bproduct.getM_Product_Category().getName();
			mfgRow.appendCellChild(new Label(cat),2);
			
			String uom = bproduct.getUOMSymbol();
			mfgRow.appendCellChild(new Label(uom),2);
			
			Textbox description = (Textbox)productLine.get(7);
			description.setEnabled(true);
			description.setWidth("100px");
			//description.setValue("");
			mfgRow.appendCellChild(description,2);
			
			WNumberEditor qty = (WNumberEditor)productLine.get(2);
			mfgRow.appendCellChild(qty.getComponent(),2);

			int ad_org_ID = Integer.valueOf(productLine.get(3)+"").intValue();
			MOrg org = new MOrg(Env.getCtx(),ad_org_ID,null);
			//mfgRow.appendCellChild(new Label(org.getName()),2);	
			orgList.add(ad_org_ID);
												
		}
		confirmPanel.setEnabled("Ok", true);
	
	}
	private ArrayList mfgOrderList = new ArrayList();
	public ArrayList getMFGORderList()
	{
		//mfgOrderList.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		ArrayList data=new ArrayList();
		data.clear();
		Timestamp DateTrxfrom = (Timestamp)mfgdateFieldfrom.getValue();
		DateTrxfrom.setHours(0);
		DateTrxfrom.setMinutes(0);
		DateTrxfrom.setNanos(0);
		DateTrxfrom.setSeconds(0);
		Date datefrom = new Date(DateTrxfrom.getTime());
		Timestamp DateTrxto = (Timestamp)mfgdateFieldTo.getValue();
		DateTrxto.setHours(0);
		DateTrxto.setMinutes(0);
		DateTrxto.setNanos(0);
		DateTrxto.setSeconds(0);
		Date dateto = new Date(DateTrxto.getTime());
		sql = new StringBuffer("");
		sql.append( " select documentNo,dateordered,p.value||'-'||p.name,isselected,pp.T_PP_Order_ID"
				+ ",qtyordered from T_PP_Order pp "+
				" join m_product p on (pp.m_product_ID=p.m_product_ID) "+
				" where pp.ad_org_ID= "+AD_Org_ID
				+ " and dateordered between '"+datefrom
				+ "' and '"+dateto+
				"' and docstatus='DR' and pp.isactive='Y' order by pp.documentNo ");
		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getString(1));
					line.add(rs.getDate(2));
					line.add(rs.getString(3));
					line.add(rs.getString(4));
					line.add(rs.getInt(5));
					line.add(rs.getBigDecimal(6));
					data.add(line);	
				      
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
	private void createMainPanel ()
	{
		log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		batchData.clear();
		totalQtyMap.clear();
		givenProductList_hm.clear();
		m_req_qty.clear();
		m_req_qty_final.clear();
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);//rifat
		grpSelectProd.setStyle("height:65%; width:100%; overflow:auto");
		grpSelectProd.setWidth("100%");//rifat
		//addXtraProductPanel();    //===============================22 march
		form.setBorder("normal");
		form.appendChild(confirmPanel);
		Caption title = new Caption("Select Product  ");
		grpSelectProd.getChildren().clear();
		
	}	//	createMainPanel

	
	
	private void displayhdr(){
		productRow =productRows.newRow();
		Label hdr = new Label("");
		hdr.setStyle("font-weight: bold;color:#666699");
		//productRow.appendChild(hdr);
		hdr = new Label("SN");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,1);
		hdr = new Label("Request Item");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,5);
		hdr = new Label("Std / Alt (Required Qty)");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("WIP Store OnHand");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("RM Store OnHand");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("Pack Size");
		productRow.appendCellChild(hdr,2);
		hdr.setStyle("font-weight: bold;color:#666699");
		hdr = new Label("Request Quantity");
		productRow.appendCellChild(hdr,2);
		hdr.setStyle("font-weight: bold;color:#666699");
	}	
	
	HashMap mfgselectionMap=new HashMap();
	public void findOrderBomProduct (boolean isReset){
		
		m_productList.clear();
		m_req_qty.clear();
		m_req_qty_final.clear();
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		for (int i = 0; i < mfgselectionList.size() && isReset; i++)
		{
			Checkbox cb=(Checkbox)mfgselectionList.get(i);
			if(cb.isChecked()){
				Vector productLine=(Vector)mfgOrderList.get(i);
				int pp_order_ID=(Integer)(productLine.get(4));
				setBomProduct(pp_order_ID);
				
			}
		}
		displayhdr();
		Set entries = mfgselectionMap.entrySet();
		Iterator it = entries.iterator();
		int i=0;
		while (it.hasNext()) {
			i++;
			Map.Entry entry = (Map.Entry) it.next();
			int M_Product_ID=(Integer)(entry.getKey());
			BigDecimal lineQty=(BigDecimal)mfgselectionMap.get(M_Product_ID);

			productRow =productRows.newRow();
			boolean selected = true;
			Label label = new Label(""+i);
			productRow.appendCellChild(label,1);
		
			
			//	Add to List & display
			
			Textbox qty = new Textbox();
			BigDecimal aa=new BigDecimal(.0000000000009);
			aa=aa.multiply(Env.ONE);
			
			String qq=lineQty.toString();
			if(qq.contains("E-")){
				String[] parts=qq.split("E-");
				String part1 = parts[0]; 
				String part2 = parts[1];
			}
			qty.setValue(lineQty.toString());
			qty.setEnabled(selected);
			MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);

			int bomID=MPPProductBOM.getBOMSearchKey(bproduct);
			MPPProductBOM bom=new MPPProductBOM(bproduct.getCtx(), bomID, bproduct.get_TrxName());
			MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
			/////end////////////
			String uom="";
			try {
				uom=bproduct.getC_UOM().getName();
			} catch (Exception e) 
			{
				e.printStackTrace();
			}
			
			Label productVal_label = new Label(bproduct.getValue()+"-"+bproduct.getName());
			Label productVal_Qty = new Label(lineQty.toString());
			productRow.appendCellChild(productVal_label,5);
			boolean isEnter=false;
			//productRow.appendChild(label);
			//if(bomLines.length==0) //block rifat 22 sep 15 for sent requisition in chicken processing product
			//mail topic: Requisition Blank bu nazmul vai (Factory)
			try{
				String Classification=bproduct.getClassification();//Added 1 jun rifat for chicken processing some special  product show if bom avl
				if( Classification.compareTo("Show")==0){
					isEnter=true;
				}
			}
			catch (Exception e) 
			{
				// TODO: handle exception
			}
			/// rifat block for -Plastic Container 
			//(bomLines.length==0|| bproduct.isBOM()==false || isEnter)
			{//added rifat 22 sep 15
				m_productList.add (new Integer(M_Product_ID));
				productRow.appendCellChild(productVal_Qty,2);
				BigDecimal product_Qty_Inhand= product_Qty_Inhand(M_Product_ID);
				product_Qty_Inhand=product_Qty_Inhand.setScale(3, BigDecimal.ROUND_CEILING);
				Label product_Qty_inhand =new Label(product_Qty_Inhand.toString());
				productRow.appendCellChild(product_Qty_inhand,2);
				
				BigDecimal product_Qty_RMStoreInhand= product_Qty_RMStoreInhand(M_Product_ID);
				product_Qty_RMStoreInhand=product_Qty_RMStoreInhand.setScale(3, BigDecimal.ROUND_CEILING);
				Label product_Qty_RMStoreinhand =new Label(product_Qty_RMStoreInhand.toString());
				productRow.appendCellChild(product_Qty_RMStoreinhand,2);
				
				Boolean sku_error=false;
				//if(lineQty.compareTo(product_Qty_Inhand)==1){
						BigDecimal sku_Qty=Env.ZERO;
						String sku=bproduct.getSKU();
						BigDecimal qty_multiply=Env.ZERO;
						try{
							sku_Qty =new BigDecimal(sku);
						}
						catch (Exception e){
							sku_error=true;
							
						}
						if((sku_error==false) && (sku_Qty.compareTo(Env.ZERO)==1)){
							BigDecimal issue_need=lineQty.subtract(product_Qty_Inhand);
							try{
								issue_need=issue_need.divide(sku_Qty, 0);
								label = new Label(""+sku_Qty+" "+uom);
								productRow.appendCellChild(label,2);
							}
							catch (Exception e){
								issue_need=Env.ONE;	
							}
							qty_multiply=issue_need.setScale(0, BigDecimal.ROUND_CEILING);
							qty_multiply=qty_multiply.multiply(sku_Qty);
							System.out.println("");
							//Label issueQty = new Label(qty_multiply.toString()+" / "+uom);
							productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity, "");
							productReqAmt.addValueChangeListener(this);
							if(qty_multiply.compareTo(Env.ZERO)!=1)
								qty_multiply=Env.ZERO;
							productReqAmt.setValue(qty_multiply);
							m_req_qty.add(qty_multiply);
							m_req_qty_final.add(productReqAmt);
							productRow.appendCellChild(productReqAmt.getComponent(),2);
						}
						else{
							FDialog.error(m_WindowNo,"Error", "SKU Error. Contact With IT/System Admin.<br> Product "+bproduct.getName());
						}
						confirmPanel.setEnabled("Ok", true);
				}
		}
	

	}
	
	public void setBomProduct (int pp_order_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Boolean isAlternateBOM=false;
		sql = new StringBuffer("");
		sql.append(" select bl.m_product_ID,round(pp.qtyordered*qtybom,6) from T_PP_Order pp  "+
				" join T_Product_BOM bom on (bom.m_product_ID=pp.m_product_ID)    "+
				" join  T_Product_BOMLine bl on (bom.T_Product_BOM_ID=bl.T_Product_BOM_ID)  "+  
				" join m_product p on (bl.m_product_ID=p.m_product_ID and isbom='N')   "+
				" where pp.t_PP_Order_ID="+pp_order_ID+
				" Order by p.value "
				);
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					isAlternateBOM=true;
					if(!mfgselectionMap.containsKey(rs.getInt(1)))
					{
						mfgselectionMap.put(rs.getInt(1), rs.getBigDecimal(2));
					}
					else{
						BigDecimal preQty=(BigDecimal)mfgselectionMap.get(rs.getInt(1));
						mfgselectionMap.put(rs.getInt(1),preQty.add(rs.getBigDecimal(2)));
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		if(!isAlternateBOM){
			sql = new StringBuffer("");
			sql.append(" select bl.m_product_ID,round(pp.qtyordered*qtybom,6) from T_PP_Order pp  "+
					" join PP_Product_BOM bom on (bom.m_product_ID=pp.m_product_ID)    "+
					" join  PP_Product_BOMLine bl on (bom.PP_Product_BOM_ID=bl.PP_Product_BOM_ID)  "+  
					" join m_product p on (bl.m_product_ID=p.m_product_ID and isbom='N')   "+
					" where pp.t_PP_Order_ID="+pp_order_ID+
					" Order by p.value "
					);
			try
			{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					BigDecimal shortageQty=Env.ZERO;
					while (rs.next())
					{
						isAlternateBOM=true;
						if(!mfgselectionMap.containsKey(rs.getInt(1)))
						{
							mfgselectionMap.put(rs.getInt(1), rs.getBigDecimal(2));
						}
						else{
							BigDecimal preQty=(BigDecimal)mfgselectionMap.get(rs.getInt(1));
							mfgselectionMap.put(rs.getInt(1),preQty.add(rs.getBigDecimal(2)));
						}
					}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
	}
	
	public BigDecimal product_Qty_Inhand (int M_Product_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT round(coalesce(sum(s.qtyonhand ) ,0),5)  AS QtyAvailable  " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				" AND s.M_Product_ID = " +M_Product_ID+
				" AND l.m_warehouse_id="+ad_warehouse_id
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;
	}
	public BigDecimal product_Qty_RMStoreInhand (int M_Product_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT round(coalesce(sum(s.qtyonhand ) ,0),5)  AS QtyAvailable  " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				" AND s.M_Product_ID = " +M_Product_ID+
				" AND l.m_warehouse_id="+ad_warehouse_id1
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;
	}
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	public void getLocator(int ad_wareh_id){

		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(""
				+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
				"WHERE  M_Warehouse_ID="+ad_wareh_id
				+" ORDER BY Value"
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
	private GridWindow m_mWindow = null;
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();

		//System.out.println("Event::"+source);
		
		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		else if (source == srcbtn)
		{
			//createMainPanel();
			//addDisplay(true);
		}
		else if (source == voidbtn)
		{
			
		}
		else if (source == priorityField)
		{
			priority_ID=0;
			ListItem listitemWareHouse = priorityField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				priority_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if (source == addbtn)
		{
			if(add_M_Product_ID<1){
				FDialog.error(m_WindowNo,  "Error"," Add Product Not Found");
				return;
			}
			
			if(M_Batch_ID <=0) {
				FDialog.error(m_WindowNo,  "Error"," Batch Not selected yet");
				return;

			}			
			//=====check existing record in req, move, batchline
			if(cbfBirdMap.containsKey(M_Batch_ID)) {
				
			}
			MProduct bproduct=new MProduct(Env.getCtx(),add_M_Product_ID,null);
			
			if(bproduct.getM_Product_Category().getM_Product_Category_Parent_ID() > 0) {
			
			String cat= bproduct.getM_Product_Category().getM_Product_Category_Parent().getName();
			
			//==== date checking; Allow only if "batch creation time" < (go live time of new batch creation form).@18Nov2023@
			if(cat.equals("Bird") || cat.equals("DOC") || cat.equals("Feed") ) {
				X_M_Batch batch = new X_M_Batch(Env.getCtx(), M_Batch_ID, null);
				Timestamp goliveTime = Timestamp.valueOf("2023-11-19 11:30:00");
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				Date parsedDate = sdf.parse(batch.getCreated().toString());
				Timestamp createdDate = new Timestamp(parsedDate.getTime());
				//System.out.println("createdDate: "+createdDate);
				//System.out.println("goliveTime: "+goliveTime);
				
				//"batch creation time" > (go live time of new batch creation form)
				if(createdDate.after(goliveTime)) {
					addproductSearch.setValue(null);
					add_M_Product_ID= 0;
					productAmt.setValue(null);
					FDialog.error(m_WindowNo,  "Error", "Requisition of chick & feed not allowed for Selected batch.");
					return;					
				}else {
					//"batch creation time" < (go live time of new batch creation form) allow starter & Grower feed only					
					if(cat.equals("Feed")) {
						if(!bproduct.getName().contains("Starter") && !bproduct.getName().contains("Grower")) {
							addproductSearch.setValue(null);
							add_M_Product_ID= 0;
							productAmt.setValue(null);
							FDialog.error(m_WindowNo,  "Error", "Requisition of "+bproduct.getValue()+" not allowed for Selected batch.");
							return;	
						}
					}
				}
			}
			//end
			
			if(cat.equals("Bird") || cat.equals("DOC") ) {
				if(m_birdList.size() <= 0) {
					m_birdList.add(add_M_Product_ID);
				}else if( m_birdList.size() == 1) {
					
					addproductSearch.setValue(null);
					add_M_Product_ID= 0;
					productAmt.setValue(null);
					FDialog.error(m_WindowNo,  "Error", "Bird Already Exist in Requisition for "+
							"Selected batch.");
					return;
				}else {
					addproductSearch.setValue(null);
					add_M_Product_ID= 0;
					productAmt.setValue(null);
					FDialog.error(m_WindowNo,  "Error", "Bird Already Exist in Requisition for "+
							"Selected batch.");
					return;
				}
				
				//existing requisition line
				boolean isexist = checkReqline(M_Batch_ID,add_M_Product_ID,null);
				if(isexist ) {	
					addproductSearch.setValue(null);
					add_M_Product_ID= 0;
					productAmt.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Diff Bird Code exist for Batch in Material Requisition Document. "
							+ " Product: "+bproduct.getValue()+"-"+bproduct.getName());
					isEntered=false;// 29 July 09
					return;								
				}
				
				
				//in move
				isexist = checkMoveline(M_Batch_ID,add_M_Product_ID,null);
				if(isexist ) {	
					addproductSearch.setValue(null);
					add_M_Product_ID= 0;
					productAmt.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Diff Bird Code exist for Batch in Movement Document. "
							+ " Product: "+bproduct.getValue()+"-"+bproduct.getName());
					isEntered=false;// 29 July 09
					return;								
				}
				
				//in batch line
				
				int last_bird_ID = getBirdLinefromBatch(M_Batch_ID);
				if(last_bird_ID >0) {
					addproductSearch.setValue(null);
					add_M_Product_ID= 0;
					productAmt.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Bird Already exist in BatchLine for selected batch");
					isEntered=false;// 29 July 09
					return;
				}
			}
			}
			
			//===warehouse=====
			
			BigDecimal enter_qty = (BigDecimal)productAmt.getValue();
			
			if(enter_qty.compareTo(Env.ZERO)==1) {
				
				boolean isExist=false;
			//	MProduct bproduct=new MProduct(Env.getCtx(),add_M_Product_ID,null);
				for (int i=0; i< mfgOrderList.size();i++) {
					Vector productLine = (Vector) mfgOrderList.get(i);
					int m_Product_ID = Integer.valueOf(productLine.get(1)+"").intValue();
					if(m_Product_ID==add_M_Product_ID) {
						productReqAmt = (WNumberEditor)productLine.get(2);						
						productReqAmt.setValue(enter_qty);							
						isExist=true;
						
						break;
					}
				}
				if(isExist==false) {
					
					productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity, "");
					productReqAmt.setValue(enter_qty);
					productReqAmt.addValueChangeListener(this);
					
					Timestamp date = (Timestamp) dateRequiredField.getValue();
					if(date==null) {
						FDialog.error(m_WindowNo,  "Error"," Select date required");
						return;
					}
					MRefList rlist=new MRefList(Env.getCtx(),priority_ID,null);
					Textbox description = new Textbox();
					
					Vector line = new Vector();
					line.add(M_Batch_ID);
					line.add(add_M_Product_ID);
					line.add(productReqAmt);
					line.add(AD_Org_ID);
					line.add(ad_warehouse_id);
					line.add(date);
					line.add(rlist.getValue());
					line.add(description);
					mfgOrderList.add(line);
					
				}
				
			}else {
				FDialog.error(m_WindowNo,  "Error"," Request Qty not Found");
				return;
			}
			addDisplay();
			productAmt.setValue(null);
			addproductSearch.setValue(null);
			 
		}
		else if (source == editbtn)
		{
			//WWIPtoMainStoreReqEdit WwIPtoMainStoreReqEdit =new WWIPtoMainStoreReqEdit(m_mWindow,m_WindowNo,AD_Org_ID);
		}
		
		else if (source == wareHouseField)
		{
			
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			dispose();
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();				
			}
			
		}
		else if (source == bpartnerField)
		{
			ListItem listbp = bpartnerField.getSelectedItem();
			Object bpFieldvalue =null;
			KeyNamePair bpFieldKeyNamePair = null;
			if (listbp != null)
			{
				bpFieldKeyNamePair = (KeyNamePair)listbp.getValue();
				bpFieldvalue= bpFieldKeyNamePair.getKey();
				m_C_BPartner_ID=Integer.valueOf( bpFieldvalue+"").intValue();				
			}
			
			if(m_C_BPartner_ID>0) {
				
				loadBatch();
				return;
			}else {
				//error
				BatchField.removeAllItems();
			}
			productAmt.setValue(null);
			addproductSearch.setValue(null);
			
		}else if (source == BatchField)
		{
			ListItem listitemBatch = BatchField.getSelectedItem();
			KeyNamePair BatchFieldKeyNamePair = null;
			Object BatchFieldvalue=null;
			
			if (listitemBatch != null)
			{
				BatchFieldKeyNamePair = (KeyNamePair)listitemBatch.getValue();
				BatchFieldvalue= BatchFieldKeyNamePair.getKey();
				M_Batch_ID=Integer.valueOf(BatchFieldvalue+"").intValue();
				
			}
			productAmt.setValue(null);
			addproductSearch.setValue(null);
		
		}
		
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			cmd_check();
		}
		
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed

	boolean isCommit=true;
	private void voidMovement(){

		try
		{
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			String isPeriodOpen=isPeriodOpen();
			//  Organization
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 isCommit=true;
			//===============================Save=============================
			//Savepoint sp1=null;
			MMovement mMovement =null;
			boolean isProcessed=false;
			boolean isMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			int C_DocType_ID=0;
			int M_Movement_ID=0;
			int mMovementLine_LineNo=0;
			try{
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
					FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
					return;
				}
				if(trx.isActive())
			     {	
					//set_TrxName(trx.getTrxName());
					//removeReservedQty();
					if(isCommit){
						
					}
					if(isCommit){
						//trx.getConnection().commit();
						trx.commit();
						//FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						//SessionManager.getAppDesktop().closeActiveWindow();
					}
					else
					{
						try
						{
							isCommit=false;
							//trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							isSave=false;
							FDialog.error(m_WindowNo, "Error","Document not saved when Voided."+info);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					
			     }
			  }//try
				catch (Exception e)
			   {
					isMovementCreated=false;
				    System.out.println("Internal Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					isSave=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						//trx.getConnection().rollback(sp1);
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
				   if(isCommit==false){
					   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   FDialog.info(m_WindowNo, form, "Document Voided successfully.");
					   SessionManager.getAppDesktop().closeActiveWindow();
					   
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	
		
	
	}
	/**
	 * check all data
	 * @throws Exception 
	 *	
	 */
	private void cmd_check() throws Exception{

		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo,  "Error", isPeriodOpen);
			isEntered=false;
			return ;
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
		
		ListItem listitemWareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		Object wareHouseFieldvalue=null;
		if (listitemWareHouse != null)
		{
			wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
			wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
			ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			
		}
		
		if(M_Locator_ID <= 0)
		{
			//FDialog.error(m_WindowNo,  "Error", "Locator Not found.");
			//return;
		}
		if(ad_warehouse_id<1){
			//FDialog.error(m_WindowNo,  "Error", " Warehouse For Found");
			//return;
		}
		if(ad_warehouse_id1<1){
			//FDialog.error(m_WindowNo,  "Error", " Requisition To Warehouse For Found");
			//return;
		}
		String descriptn="";
		descriptn= (String)description.getValue();
		String givenMovementList_msg="<b><font size=1>Confirm Requisition.</font></b>";
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
					"<tr>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Batch</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"+
						"<td BGCOLOR='#C0C0C0'><font size=1>Request Qty</font></td>" +
					"</tr>";
		//=================================
		HashMap moveMap=new HashMap(); //12 Oct 09	
		batchData.clear();
			for (int i = 0; i < mfgselectionList.size(); i++)
			{
				if (isSelectionSelected(mfgselectionList.get(i)))
				{					
					Vector productLine=(Vector)mfgOrderList.get(i);
					
					int batch_ID = Integer.valueOf(productLine.get(0)+"").intValue();
					
					if(batchData.containsKey(batch_ID)) {
						ArrayList data = (ArrayList)batchData.get(batch_ID);
						data.add(productLine);
						batchData.put(batch_ID, data);
						
					}else {
						ArrayList data = new ArrayList();
						data.add(productLine);
						batchData.put(batch_ID, data);					
					}
					X_M_Batch batch = new X_M_Batch(Env.getCtx(), batch_ID, null);
					
					int M_Product_ID = Integer.valueOf(productLine.get(1)+"").intValue();
					MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
					
					WNumberEditor qty = (WNumberEditor)productLine.get(2);

					int ad_org_ID = Integer.valueOf(productLine.get(3)+"").intValue();
					MOrg org = new MOrg(Env.getCtx(),ad_org_ID,null);
					
					givenMovementList_msg=givenMovementList_msg+"" +
							"<tr>" +
								"<td><font size=-2>"+batch.getValue()+"</font></td>" +
								"<td><font size=-2>"+bproduct.getValue()+"-"+bproduct.getName()+"</font></td>" +
								"<td><font size=-2>"+qty.getValue()+"</font></td>" +
							    "</tr>";
					Vector v=new Vector();
					BigDecimal sumQty=Env.ZERO;
					BigDecimal qty2=(BigDecimal)qty.getValue();
					if(moveMap.containsKey(""+M_Product_ID))
					{
						v=(Vector)moveMap.get(""+M_Product_ID);
						BigDecimal qty1=Env.ZERO;
						qty1=(BigDecimal)v.get(1);
						sumQty=qty1.add(qty2);
						v.set(1,sumQty);
					}
					else
					{
						sumQty=qty2;
						v.add(0, bproduct.getValue());
						v.add(1,sumQty);
						moveMap.put(""+M_Product_ID, v);
					}
				}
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
		      
				qty1.setScale(2,BigDecimal.ROUND_DOWN);				
				df.setMaximumFractionDigits(3);
				df.setMinimumFractionDigits(1);
				df.setGroupingUsed(false);
		      
		      givenMovementList_msg=givenMovementList_msg+"" +
		      		"<tr >" +
		      		"<td BGCOLOR='#87AFC7'><font size=-2>"+prodVal+"</font></td>" +
		      		"<td BGCOLOR='#FFFF00'><font size=-2>"+qty1+"</font></td>" +
					"</tr>" 
				;
		      qty3=qty3.add(qty1);
		      
		    }
		 	
		    givenMovementList_msg=givenMovementList_msg+"</td></tr>" ;
			 givenMovementList_msg=givenMovementList_msg+"" +
		 		"<tr>" +
		 			"<td ><font size=-2>GrandTotal:</font></td>" +
		 			"<td colspan=3><font size=-1><center>Product:<b>"+qty3+"</center></b></font></td>" +
		 		"</tr>" +
		 		"";

			givenMovementList_msg=givenMovementList_msg+"</table>";
			givenMovementList_msg=givenMovementList_msg+"</table>";
			
			if(batchData.size()==0){
				FDialog.error(m_WindowNo,  "Error", "No record found.");
				return;
			}
			
			/////////////////////////////////////
			try {
				FDialog.ask(m_WindowNo, form,"Request Confirmation !!", ""+givenMovementList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									save_request();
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
		
	/**
	 * 
	 */
	
	private Boolean check_avala_product(int m_pro_ID,BigDecimal qty){
		
		//MProduct bproduct=new MProduct(Env.getCtx(),m_product,null);
		Boolean is_Ok=false;
		if(qty.compareTo(Env.ZERO)==0){
			return true;
		}
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		
		sql = new StringBuffer("");
		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable "
					+"FROM  m_warehouse w "
					+"JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "
					+"JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID) "
					+"WHERE s.qtyonhand>0 and w.AD_Org_ID="  +AD_Org_ID
					+" AND w.AD_Client_ID=" + AD_Client_ID
					+" AND s.M_Product_ID =" +m_pro_ID
					+" AND l.m_warehouse_id="+ ad_warehouse_id1
					+"and s.M_AttributeSetInstance_ID is not null"
					+" group by s.M_Product_ID" 
					//+" having sum(s.qtyonhand- s.qtyreserved) > 0 " 
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
					//if((cQty.compareTo(Env.ZERO)==1)||(cQty.compareTo(qty)>-1)){
					//rifat change 220613-check product m_storage quantity grater than -1 and user given quantity equal or less than  m_storage quantity.
						if((cQty.compareTo(Env.ZERO)>-1)&&(cQty.compareTo(qty)>-1)){
							is_Ok=true;
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//return cQty;
	
		
		return is_Ok;
		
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
			 OK=true;
		}
		confirmPanel.setEnabled("Ok", true);
	}

	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		/*
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				Textbox qty = (Textbox)m_qtyList.get(i);
				qty.setEnabled(selected);
				return;
			}
		}
		
		if(source == cball){
			boolean selected = cball.isChecked();
			for (int i = 0; i < mfgselectionList.size(); i++)
			{
				Checkbox cb=(Checkbox)mfgselectionList.get(i);
				cb.setSelected(selected);
			}
			mfgselectionMap.clear();
			findOrderBomProduct(true);
		}
		for (int i = 0; i < mfgselectionList.size(); i++)
		{
			if (source == mfgselectionList.get(i))
			{
				voidbtn.setEnabled(true);
				mfgselectionMap.clear();
				findOrderBomProduct(true);
				return;
			}
		}
		*/
		//log.log(Level.SEVERE, "not found - " + source);
		for (int i = 0; i < mfgselectionList.size(); i++)
		{
			if (source == mfgselectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				Checkbox cb=(Checkbox)mfgselectionList.get(i);
				cb.setSelected(selected);
				
			}
		}
		for (int i = 0; i < mfgdeleteList.size(); i++)
		{
			if (source == mfgdeleteList.get(i))
			{
				int countDeelete=i;
				try {
					FDialog.ask(m_WindowNo, form,"", "Do You Want To Delete?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										int p_ID = (Integer) m_productList.get(countDeelete);
										if(m_birdList.contains(p_ID) ) {
											m_birdList.remove(m_birdList.indexOf(p_ID));
										}
										
										mfgselectionList.remove(countDeelete);
										mfgOrderList.remove(countDeelete);
										batchList.remove(countDeelete);										
										m_productList.remove(countDeelete);
										orgList.remove(countDeelete);
										addDisplay();
																																
									} 
									catch (Exception e) {
										System.out.println( e.getMessage());
									}
								}
								else{
									Checkbox cb=(Checkbox)mfgdeleteList.get(countDeelete);
									cb.setSelected(false);
								}
						}
					});
				} 
				catch (Exception e) {
					System.out.println( e.getMessage());
				}
			}
		}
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


	String mMovemenDocumentNo = "";
	int T_requisition_ID=0;
	private void save_request () throws Exception
	{

		mMovemenDocumentNo = "";
		Timestamp now = new Timestamp(System.currentTimeMillis()); 
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, "Error", isPeriodOpen);
			isEntered=false;
			return ;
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
		
		if(batchData.size()==0){
			FDialog.error(m_WindowNo,  "Error", "No record found.");
			return;
		}
		ListItem listitemWareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		Object wareHouseFieldvalue=null;
		if (listitemWareHouse != null)
		{
			wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
			wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
			ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			
		}
		if(ad_warehouse_id<1){
			//FDialog.error(m_WindowNo,  "Error", " Warehouse For Found");
			//return;
		}
		if(ad_warehouse_id1<1){
			//FDialog.error(m_WindowNo,  "Error", " Requisition To Warehouse For Found");
			//return;
		}
		
		
		//===============================Save=============================
	
		
		
		//Savepoint sp1=null;
		boolean isCommit=true;
		info="";
		try{
			/*
			trx=null;
	      	trx = Trx.get(Trx.createTrxName(trxName), true);
	      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      	trx.getConnection().setAutoCommit(false);
	      	sp1=trx.setSavepoint("sp1");
	      	*/
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
			
			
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
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
			
			if(trx.isActive())
		     {
				set_TrxName(trx.getTrxName());
				
				Set entries = batchData.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext()) 
			    {
			    	
			    	X_T_Requisition requisition =null;
					boolean isMovementCreated=false;
					boolean isMovementUpdated=true;
					BigDecimal TotalQty=Env.ZERO;
					BigDecimal TotalMovementQty=Env.ZERO;
					String productName="";
					MProduct product1=null;
					int C_DocType_ID=0;
					int M_Movement_ID=0;
					int requisitionLine_LineNo=0;
										
					
			      Map.Entry entry = (Map.Entry) it.next();			      
			      int batch_ID = Integer.valueOf(entry.getKey()+"").intValue();			      
			      ArrayList bData = (ArrayList)entry.getValue();
			      
			      if(bData.size()>0) {
			    	  			    	  
					    String descriptn="";
					    descriptn= (String)description.getValue();
						requisition = new X_T_Requisition (Env.getCtx(), 0,get_TrxName());
						requisition.setDescription("Requisition for ContractFarm."+" "+descriptn);
						
						Vector productLine2=(Vector)bData.get(0);
						int ad_org_ID = Integer.valueOf(productLine2.get(3)+"").intValue();
						int warehouse_id =Integer.valueOf(productLine2.get(4)+"").intValue();
						Timestamp rdate = (Timestamp)	productLine2.get(5)	;
						String priority= productLine2.get(6)+"";
						
						requisition.setMovementDate(DateTrx);
						requisition.setAD_Org_ID(ad_org_ID);
						requisition.setM_Warehouse_ID(warehouse_id);
						requisition.setRecord_Type("Requisition");
						requisition.setDocStatus(requisition.DOCSTATUS_Drafted);
						requisition.setProcessed(false);
						requisition.setM_Batch_ID(batch_ID);
						requisition.setPriorityRule(priority);
						requisition.setDateRequired(rdate);
						boolean isSaverequisition=requisition.save();
						if(!isSaverequisition)
						{
							info=info+"Movement not saved";
							isMovementCreated=false;
							isCommit=false;
						}
						else
						{
							M_Movement_ID=requisition.get_ID();
							T_requisition_ID= requisition.get_ID();
							Movement_docNO="[Request No: "+requisition.getDocumentNo()+"] \n";
							isMovementCreated=true;
							mMovemenDocumentNo=requisition.getDocumentNo();
						}
						
						
						
						//========requisitionline
						if(isMovementCreated==true && isCommit){
							BigDecimal MovementQty=Env.ZERO;
							for(int i=0;i<bData.size();i++){
								
								Vector productLine=(Vector)bData.get(i);
															
								int M_Product_ID = Integer.valueOf(productLine.get(1)+"").intValue();								
								WNumberEditor qty = (WNumberEditor)productLine.get(2);
								BigDecimal neededqty = (BigDecimal) qty.getValue();
								int ad_org_ID2 = Integer.valueOf(productLine.get(3)+"").intValue();
								MOrg org = new MOrg(Env.getCtx(),ad_org_ID,null);
								Textbox decription = (Textbox)productLine.get(7);
								
								X_T_RequisitionLine requisitionLine=null;	
								requisitionLine=new X_T_RequisitionLine (Env.getCtx(), 0,get_TrxName());
								requisitionLine.setT_Requisition_ID(requisition.get_ID());
								requisitionLine.setM_Product_ID(M_Product_ID);
								requisitionLine.setMovementQty(neededqty);
								requisitionLine.setAD_Org_ID(ad_org_ID2);
								requisitionLine.setProcessed(false);
								requisitionLine.setTransferQty(Env.ZERO);
								requisitionLine.setDescription(decription.getValue());
								boolean isSaverequisitionLine=requisitionLine.save();
								if(!isSaverequisitionLine)
								{	
									isCommit=false;
									isMovementCreated=false;
									info=info+"MovementLine not saved.product_ID: "+m_productList.get(i);
								}
						}
			    	  
			      }
			      
			    }
			    }
		     
				if( isCommit!=false)
				{
						//trx.getConnection().commit();
						trx.commit();
				}
				else
				{
					try
					{
						//trx.getConnection().rollback(sp1);
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					info=info+"Transaction has rollbacked";
				}
				
			
		     }
			 else 
			 { // Transaction is not active
				isCommit=false;
				System.out.println("Transaction has rollbacked");
				info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";
			}	
		}//try
		catch (Exception e)
		{
			isCommit=false;
			isSave=false;
			System.out.println("Excep"+e.getMessage());
			try
			{
				//trx.getConnection().rollback(sp1);
				trx.rollback();
			}
			catch(Exception e1)
			{
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			//No Production order created
			info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
	   }
		 finally
		   {
			   if( isCommit==false){
				   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
			   }
			   else{
				   //printpicklist();
				   printReport(T_requisition_ID);
				   FDialog.info(m_WindowNo,  form, "Request Save successfully.<br> Document NO: "+Movement_docNO);
				   SessionManager.getAppDesktop().closeActiveWindow();
			   }
			   if(trx != null) 
				   trx.close();
			   trx=null;
		   }
	}	
	
	
	public ArrayList getProductFifoAttribute(int m_pro_ID)
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		ArrayList data=new ArrayList();
		data.clear();
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate, " +
				" coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w"
				+ " JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID)"
				+ " JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +ad_warehouse_id1 +
				" and asi.M_AttributeSetInstance_ID!=0 " +
				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate   " +
				//" having sum(s.qtyonhand - s.qtyreserved) > 0 " +
				" order by asi.guaranteedate");
		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if((rs.getBigDecimal(4)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getDate(3));
					line.add(rs.getBigDecimal(4));
					System.out.println("request Product----------------------"+line);
					data.add(line);	
					}
				      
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

	/**************************************************************************
	 * 	clear XtaProdSubPanel
	 * 	Called when changing Product
	 */
	private void clearXtaProdSubPanel ()
	{}	//	clearXtaProdSubPanel
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	int add_M_Product_ID=0;
	HashMap cbfBirdMap =new HashMap(); //12 Oct 09	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
		//System.out.println("value Change::"+value);
		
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
					
					KeyNamePair[] keyNamePair = getWareHouses1(""+AD_Org_ID);
					wareHouseField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					
					bpartnerField.removeAllItems();
				//	KeyNamePair[] bpartnerKeyNamePair = getBPartners(ad_warehouse_id);
					KeyNamePair[] bpartnerKeyNamePair = getBPartners(AD_Org_ID);
					bpartnerField.setRows(1);
					bpartnerField.setMold("select");
					bpartnerField.setWidth("200px");
					for (int i = 0; i < bpartnerKeyNamePair.length; i++)
					{
						bpartnerField.appendItem(bpartnerKeyNamePair[i].getName(), bpartnerKeyNamePair[i]);
					}
									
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
			
		/*	if((""+name).equals("productReqAmt"))
			{
				BigDecimal enter_qty =(BigDecimal)value;
				//if(enter_qty.compareTo(Env.ZERO)!=-1){
					Object of = e.getSource();
					for(int i=0;i<m_req_qty_final.size();i++){
						Object off= m_req_qty_final.get(i);
						if(off.equals(of)){
							m_req_qty.remove(i);
							m_req_qty.add(i, enter_qty);
							System.out.println("");
						}
					}
				//}
				if(enter_qty.compareTo(Env.ZERO)!=-1){}
				else{
					//productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity, "");
					//productReqAmt.setValue(Env.ZERO);
					
					
					FDialog.error(m_WindowNo,  "Error", "Negative Quantity not allow");
				
				}
			}
			*/
			
			if((""+name).equals("productAmt"))
			{
				BigDecimal enter_qty =(BigDecimal)value;
				productAmt.setValue(enter_qty);
				boolean isExist= false;
				if(add_M_Product_ID >0) {
					
				}else {
					FDialog.error(m_WindowNo,  "Error", "Select product");
				}
					
			}
			
			if (name.equals("M_Product_ID"))
			{

				addbtn.setEnabled(false);
				add_M_Product_ID=0;
				avlQty=Env.ZERO;
				if(value !=null)
				{
					addproductSearch.setValue(value);
					add_M_Product_ID= ((Integer)value).intValue();
					addbtn.setEnabled(true);
				}
			}
			
			
		}
	}   //  vetoableChange

	int m_M_Product_ID=0;
	BigDecimal avlQty=Env.ZERO;
	ArrayList extraproduct=new ArrayList();
	private String isPeriodOpen() //throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_PurchaseRequisition))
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
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printpicklist() {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='KFIL PickList' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),
					instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocumentNo");
			para.setP_String(mMovemenDocumentNo);
			para.setInfo(mMovemenDocumentNo);
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		// ProcessInfoParameter[] parameter = new
		// ProcessInfoParameter(parameterName, parameter, parameter_To, sql,
		// info_To);
		// parameter=;
		// m_pi.setParameter(m_Name.);
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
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
	@Override
	public ADForm getForm() {
		// TODO Auto-generated method stub
		return form;
	}
	private void loadBatch() {
		BatchField.removeAllItems();
		KeyNamePair[] BatchKeyNamePair = getBatch(m_C_BPartner_ID);
		BatchField.setRows(1);
		BatchField.setMold("select");
		BatchField.setStyle("width:220px");
		
		for (int i = 0; i < BatchKeyNamePair.length; i++)
		{
			BatchField.appendItem(BatchKeyNamePair[i].getName(), BatchKeyNamePair[i]);
		}
		
		
	}

	private KeyNamePair[] getBatch(int m_C_BPartner_ID) {
			
		String sql = ""
			+"SELECT b.M_Batch_ID,b.value"//||'-' ||bp.name||'-'||  b.district ||'-'||b.line|| '[' || split_part(b.startdate::text,' ',1)||']'  ) as value "
			+ "   FROM  M_Batch  b"
			+ " join C_BPartner bp on(bp.C_BPartner_ID =b.C_BPartner_ID) " +
					"WHERE b.C_BPartner_ID="+m_C_BPartner_ID 
							+ " AND b.isclosed ='N' and bp.isActive ='Y' "					
					+" ORDER BY b.Value";	//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	/**
	 * 	Get Array of getBPartners
	 *	@return locators
	 */
	private KeyNamePair[] getBPartners(int AD_Org_ID)
	{
				
		KeyNamePair[] bpFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, " "));
		
		String sql =" select distinct bp.c_bpartner_ID,( bp.value||'-'||bp.name ) as bvalue "
				+" from m_batch mb "
				+" join c_bpartner bp on(bp.c_bpartner_id = mb.c_bpartner_id) "
				+" where mb.ad_org_ID = "+AD_Org_ID+""
						+ " order by bvalue ";
		
		 // (select ad_org_id from m_warehouse where m_warehouse_ID ="+m_warehouse_ID+ ")";

				
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				list11.add(new KeyNamePair(rs.getInt(1), rs.getString(2)));
								
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
       	list11.toArray(retValue11);
       	bpFieldPair=retValue11;
		//System.out.println("data::"+data);
		return bpFieldPair;
		
	}	//	getWareHouses
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getPriorityList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "SELECT AD_Ref_List_ID,name FROM AD_Ref_List WHERE AD_Reference_ID=154 and isActive='Y'";	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	
	//public boolean printReport(String documentno) {
	public boolean printReport(int  T_Requisiton_ID) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
			//	+ "WHERE Name='KFI Challan Report' ";
				+ "WHERE Name='Requisition For CBF Print Format' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}

		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			//para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			//para.setP_String(documentno);
			//para.setInfo(documentno);
			//para.setP_String(documentno);
			//para.setInfo(M_Movement_ID);
			
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(T_Requisiton_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	
	
	private int getBirdLinefromBatch(int M_Batch_ID) {
		int Line_ID=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("  select coalesce(m_product_ID,0)   from M_BatchLine where M_Batch_ID = "+M_Batch_ID+
				" and  moveproducttype='Bird' ");
		
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				Line_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp"+e.getMessage());
		}			  
		return Line_ID;
	}
	
	private boolean checkMoveline( int m_Batch_ID,int M_Product_ID, String trxName) {
		int p_ID=0;		
		 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");

		String sql=  "select distinct(M_Product_ID) from  "+
				" m_movementline ml"+
				" join m_movement m on(ml.m_movement_ID = m.m_movement_ID) "+
				" where ml.M_Product_ID in (select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE "+
				" included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "+
						"SELECT m_product_category_id, m_product_category_parent_id FROM "+
						"m_product_category WHERE name = 'Bird' and ad_client_id = "+AD_Client_ID+
						"  UNION  "+
						"SELECT pc.m_product_category_id, pc.m_product_category_parent_id "+
						"FROM included_m_product_category pcr, m_product_category pc "+
						"WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "+
						"SELECT m_product_category_id "+
						"FROM included_m_product_category)) "+
			"	and m.M_batch_ID = "+m_Batch_ID +" and m.docstatus= 'CO' "; 
			      
		System.out.println("getBatch::sql"+sql);
			
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(),trxName);// get_TrxName());
			//System.out.println("2ndTrx: "+ get_TrxName()+" prod: "+m_Product_ID)		;				
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				p_ID =rs.getInt(1);
				
				if(p_ID != M_Product_ID) {
					return true;
				}
				
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return false;
	}
	
	private boolean checkReqline( int m_Batch_ID,int M_Product_ID, String trxName) {
		int p_ID=0;		
		 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");

		String sql=  "select distinct(ml.M_Product_ID) from  "+
				" T_RequisitionLine ml"+
				" join T_Requisition m on(ml.T_Requisition_ID = m.T_Requisition_ID) "+
				" where ml.M_Product_ID in (select m_product_id from m_product where m_product_category_id in(WITH RECURSIVE "+
				" included_m_product_category(m_product_category_id, m_product_category_parent_id) AS (  "+
						"SELECT m_product_category_id, m_product_category_parent_id FROM "+
						"m_product_category WHERE name = 'Bird' and ad_client_id = "+AD_Client_ID+ " "+
						"  UNION  "+
						"SELECT pc.m_product_category_id, pc.m_product_category_parent_id "+
						"FROM included_m_product_category pcr, m_product_category pc "+
						"WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "+
						"SELECT m_product_category_id "+
						"FROM included_m_product_category)) "+
			"	and m.M_batch_ID = "+m_Batch_ID +" and m.docstatus= 'CO' "; 
			      
		System.out.println("getBatch::sql"+sql);
			
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(),trxName);// get_TrxName());
			//System.out.println("2ndTrx: "+ get_TrxName()+" prod: "+m_Product_ID)		;				
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				p_ID =rs.getInt(1);
				
				if(p_ID != M_Product_ID) {
					return true;
				}
				
			}
			if(rs != null)
				rs.close();
			if(pstmt != null)
				pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return false;
	}
	
}
