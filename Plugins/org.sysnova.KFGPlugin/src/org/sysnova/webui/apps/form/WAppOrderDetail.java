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
 * @work- This form to select product from attribute set instance wise  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 18 , 2022									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MOrg;

import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.MWarehouse;
//import org.compiere.model.X_T_SalesOrder;
//import org.compiere.model.X_T_SalesOrderLine;

import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;

public class WAppOrderDetail extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WAppOrderDetail.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	//Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WProductAttributeList";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	//Panel totalPanel = new Panel();
	
	Grid grpAssetPanelLayout = new Grid();
	private Groupbox grpAssetPanel = new Groupbox();		
	Panel assetPanel = new Panel();
	Rows assetRows = grpAssetPanelLayout.newRows();
	Row assetRow=null;
	Row assetColRow=null;
	
	private ArrayList assetList = new ArrayList();
	private ArrayList assetQtyList = new ArrayList();
	
	//=====Schedule Info========
	private Label orgLabel = new Label();
	private Label orgField = new Label();

	//private WEditor orgField;
	
	private Label TempOrdrLabel = new Label("App Order");
	private Label TempOrdrField = new Label();
	
	private Label prodTypeLabel = new Label("Product Type");
	private Label prodTypeField = new Label();
	
	private Label trxOrgLabel = new Label("Org");
	private Listbox trxOrgField = new Listbox();
	
	private Label activityLabel = new Label("Activity");
	private Label activityField = new Label();
	
	private Label soDateLabel = new Label("Order Date");
	private Label soDateField = new Label();

	private Label bpartnerLabel = new Label("Customer");
	private Label bpartnerField = new Label();
	
	private Label whLabel = new Label("Warehouse");
	private Listbox whField = new Listbox();
	
	private Label priceListLabel = new Label("Price List");
	private Listbox priceListField = new Listbox();
	
	private Label prodCatLabel = new Label("Product Category");
	private Listbox prodCatField = new Listbox();
	
	private Label productLabel = new Label("Product");
	private Listbox productField = new Listbox();
	
	private Label prodQtyLabel = new Label("Qty");
	private WNumberEditor prodQtyField = new WNumberEditor("prodQtyField", false, false, true, DisplayType.Quantity, "");
	
	private Label truckNoLabel=new Label("Truck No");
	private Textbox truckNoField=new Textbox();
	
	int T_SalesOrder_ID=0;
	int C_Activity_ID=0;
	int AD_TrxOrg_ID=0;
	int C_Invoice_ID=0;
	int C_Charge_ID=0;
	int AD_Org_ID=0;
	int C_BPartner_ID=0;
	BigDecimal actualPayAmt=Env.ZERO;
	
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	//Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.00");
	
	HashMap hm=new HashMap();
	int M_Product_ID=0;
	BigDecimal reqQty=Env.ZERO;
	int M_Warehouse_ID=0;
	int M_Locator_ID=0;
	int C_Order_ID=0;
	private int	m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	ArrayList prevAssetMap = new ArrayList();
	
	ArrayList assetDataList = new ArrayList();

	int C_OrderLine_ID=0;
	String prodOwner="";
	
	int M_PriceList_ID=0;
	int M_Product_Category_ID=0;

	//==================================
	private ArrayList shipQtyList = new ArrayList();
	private ArrayList pTypeList = new ArrayList();
	private ArrayList remarkList = new ArrayList();
	private ArrayList ordrAvlList = new ArrayList();
	

	//===========For Test
	/*private final String URL = "jdbc:postgresql://172.16.253.241:5454/kfg_05mar2022"; 
	private final String db_user = "adempiere"; 
	private final String db_password = "adempiere";*/
	
	
	//===========For Live
	private final String URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String db_user = "appuser1"; 
	private final String db_password = "kfg@app@2022";
	
	//==========Salesorder Info================
	
	int salesOrdertmp=0;
	int userID = 0;
	String bpValue="";
	String orderdate=null;
	String ProductType="";
	BigDecimal grandtotal=Env.ZERO;
	int bp_ID=0;
	int activity_ID=0;
	int warehouse_ID=0;
	int org_ID=0;
	String isConfirmed="";
	String PriceListType="";


	/////////////////////////////////////////////////////////////
	
	public WAppOrderDetail()
	{
	}

	public WAppOrderDetail(int window_no,int tempOrder_ID,ArrayList lMap)
	{
		m_WindowNo=window_no;
		T_SalesOrder_ID=tempOrder_ID;
		prevlineMap=lMap;
		//invoiceList=invList;
		initForm();
		this.setHeight("80%");
		this.setWidth("80%");

		AEnv.showWindow(this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 ArrayList detail_List=getOrderLine();
			 for(int i=0;i<detail_List.size();i++){
				 int T_SalesOrderLine_ID = (Integer)detail_List.get(i);
				 
				 addOrderLineDetail(i+1,T_SalesOrderLine_ID,0);

			 }
			

			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getOrderLine(){
		ArrayList data1=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT T_SalesOrderLine_ID from T_SalesOrderLine"
				+ " where T_SalesOrder_ID = "+T_SalesOrder_ID;
		/*try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {				
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}*/
		
		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		ResultSet rs = null;

		try
		{
			
			myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
			
			if(myRemote != null) {
				pstmt1 = myRemote.prepareStatement(sql.toString());
				rs = pstmt1.executeQuery();
	
				while (rs.next())
				{					
					data1.add(rs.getInt(1));

				}

			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		finally {
			try {
				if(rs != null) {
					rs.close();
					rs = null;
				}
				if(pstmt1 != null) {
					pstmt1.close();
					pstmt1 = null;
				}				
				if(myRemote != null) {
					myRemote.close();
					myRemote=null;
				}
			}
			catch (SQLException e)
			{
				System.out.println("exp::"+e.getMessage());
			}
		}
		
		
		return data1;
	}
	
	
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
					
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Sales Office"); //17 June 09


		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

	    MProduct mp=new MProduct(Env.getCtx(),M_Product_ID,null);

		row1.appendCellChild(TempOrdrLabel,1);
		TempOrdrLabel.setStyle("font-weight:bold");
		row1.appendCellChild(TempOrdrField,1);
		TempOrdrField.setValue(""+T_SalesOrder_ID);		
		
		Vector line=getSalesOrder_android();
		salesOrdertmp=(Integer)line.get(0);
		userID = (Integer)line.get(1);
		bpValue=(String)line.get(2);
		orderdate=(String)line.get(3);
		ProductType=(String)line.get(4);
		grandtotal=(BigDecimal)line.get(5);
		bp_ID=(Integer)line.get(6);
		activity_ID=(Integer)line.get(7);
		warehouse_ID=(Integer)line.get(8);
		org_ID=(Integer)line.get(9);
		isConfirmed=(String)line.get(10);
		PriceListType=(String)line.get(11);
		String truckNo=(String)line.get(12);
		int priceList_ID=(Integer)line.get(13);
		
		//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);
		MActivity ac = new MActivity(Env.getCtx(),activity_ID, null);
		MWarehouse wh = new MWarehouse(Env.getCtx(),warehouse_ID, null);
		MOrg org = new MOrg(Env.getCtx(),org_ID, null);
		MBPartner bp= new MBPartner(Env.getCtx(),bp_ID, null);

		row1.appendCellChild(prodTypeLabel,1);
		prodTypeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(prodTypeField,1);
		prodTypeField.setValue(""+ProductType);	
		
		row1.appendCellChild(activityLabel,1);
		activityLabel.setStyle("font-weight:bold");
		row1.appendCellChild(activityField,2);
		activityField.setValue(""+ac.getName());	
		
		row1.appendCellChild(soDateLabel,1);
		soDateLabel.setStyle("font-weight:bold");
		row1.appendCellChild(soDateField,1);
		soDateField.setValue(""+orderdate);	
		
		row1.appendCellChild(bpartnerLabel,1);
		bpartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpartnerField,3);
		bpartnerField.setValue(""+bp.getValue()+"-"+bp.getName());	
		
		row1=rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(truckNoLabel,1);
		truckNoLabel.setStyle("font-weight:bold");
		row1.appendCellChild(truckNoField,3);
		truckNoField.setValue(""+truckNo);
		truckNoField.setWidth("98%");
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField,2);
		orgField.setValue(""+org.getName());	

		row1.appendCellChild(whLabel,1);
		whLabel.setStyle("font-weight:bold");
		row1.appendCellChild(whField,2);
		whField.addActionListener(this);
		whField.setWidth("98%");

		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(ProductType,userID,org_ID);
		whField.setRows(1);
		whField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			whField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				int wh_ID=wareHouseKeyNamePair[i].getKey();
				
				if(wh_ID == warehouse_ID) {
					whField.setSelectedIndex(i);
					M_Warehouse_ID=wh_ID;
				}
				
			}
		}
		
		String pricelist=""+PriceListType;
		KeyNamePair[] priceListKeyNamePair = null;

		if(ProductType.equals("Feed")) {
			pricelist="Feed Sales Price List";
			priceListKeyNamePair =getPriceList(pricelist,org_ID);
		}
		else if(ProductType.equals("Fish")) {
			pricelist="Fish Hatchlings Sales Price List";
			priceListKeyNamePair =getPriceList(pricelist,org_ID);
		}
		else {
			 priceListKeyNamePair =getDOCPriceList(PriceListType,org_ID,activity_ID);
		}
		
		
		row1.appendCellChild(priceListLabel,1);
		priceListLabel.setStyle("font-weight:bold");
		row1.appendCellChild(priceListField,2);
		priceListField.addActionListener(this);
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setWidth("98%");
		for (int i = 0; i < priceListKeyNamePair.length; i++)
		{
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);

			if(priceListKeyNamePair.length == 2 ) {
				priceListField.setSelectedIndex(i);
				M_PriceList_ID=priceListKeyNamePair[i].getKey();
			}
			
			if(priceList_ID == priceListKeyNamePair[i].getKey()) {
				priceListField.setSelectedIndex(i);
				M_PriceList_ID=priceListKeyNamePair[i].getKey();
			}
		}
		
		row1=rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(prodCatLabel,2);
		prodCatLabel.setStyle("font-weight:bold");
		row1.appendCellChild(prodCatField,3);
		prodCatField.addActionListener(this);
		prodCatField.setWidth("98%");

		KeyNamePair[] prodCatFieldKeyNamePair = getProductCategory(ac.getC_Activity_ID());
		prodCatField.setRows(1);
		prodCatField.setMold("select");
		
		for (int i = 0; i < prodCatFieldKeyNamePair.length; i++)
		{
			prodCatField.appendItem(prodCatFieldKeyNamePair[i].getName(), prodCatFieldKeyNamePair[i]);
			
		}
		
		row1.appendCellChild(productLabel,1);
		productLabel.setStyle("font-weight:bold");
		row1.appendCellChild(productField,3);
		productField.addActionListener(this);
		KeyNamePair[] productKeyNamePair = getProduct(M_Product_Category_ID);
		productField.setRows(1);
		productField.setMold("select");
		productField.setWidth("98%");
		for (int i = 0; i < productKeyNamePair.length; i++)
		{
			productField.appendItem(productKeyNamePair[i].getName(), productKeyNamePair[i]);
		}
		
		row1.appendCellChild(prodQtyLabel,1);
		row1.appendCellChild(prodQtyField.getComponent(),3);
		prodQtyField.addValueChangeListener(this);
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String type,int user_ID,int Org_ID)
	{
		String ex_cond="";
		if(type.equals("DOC")) {
			ex_cond= " and AD_Org_ID = "+Org_ID
					+" and AD_Org_ID in (\n" + 
					"Select distinct org.AD_org_ID \n" + 
					"from AD_org org,AD_orgInfo orginfo\n" + 
					"where org.AD_org_ID=orginfo.AD_org_ID and AD_OrgType_ID in (\n" + 
					"Select AD_OrgType_ID from AD_OrgType where name like '09%' )\n" + 
					")";
		}
		if(type.equals("Feed")) {
				ex_cond= " and AD_Org_ID in (\n" + 
						"Select distinct org.AD_org_ID \n" + 
						"from AD_org org,AD_orgInfo orginfo\n" + 
						"where org.AD_org_ID=orginfo.AD_org_ID and AD_OrgType_ID in (\n" + 
						"Select AD_OrgType_ID from AD_OrgType where name like '01%' )\n" + 
						")";
		}
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					"WHERE  isintransit != 'Y' "
			
			+ex_cond
			+" ORDER BY Value";
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getPriceList (String name,int org_ID)
	{
		String sql = ""
			+"Select M_PriceList_ID,name from M_PriceList where isActive='Y' and isSOPriceList='Y' "
			+ " and name like '%"+name+"%'"
			+ " and (AD_Org_ID =0 or AD_Org_ID="+org_ID+")";
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	private KeyNamePair[] getDOCPriceList (String type,int org_ID,int activity_ID)
	{
		String sql = ""
			+"Select M_PriceList_ID,name from M_PriceList "
			+ " where isActive='Y' and isSOPriceList='Y' "
			+ " and lower(PriceListType) like '"+type.toLowerCase()+"'"
			+ " and C_Activity_ID = "+activity_ID+""
			+ " and C_SalesRegion_ID in (Select distinct C_SalesRegion_ID from T_SalesOfficeAssign "
			+ " where salesOffice_ID="+org_ID+")";
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getProductCategory (int activity_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
			+"Select 	pc.M_Product_Category_ID,pc.name\n" + 
			"\n" + 
			"from 	M_Product_Category pc\n" + 
			"where 	pc.ad_client_id= "+AD_Client_ID
			+ " and pc.isactive='Y'\n" + 
			"	and pc.C_Activity_ID ="+activity_ID+" \n" + 
			"\n" + 
			"order by pc.name ";
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getProduct (int category_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = ""
				+"Select M_Product_ID,value||'-'||name as pname \n" + 
				"\n" + 
				"from 	M_Product \n" + 
				"where 	ad_client_id= "+AD_Client_ID
				+ " and isactive='Y'\n" + 
				"	and M_Product_Category_ID ="+category_ID+" \n" + 
				"\n" + 
				"order by pname ";
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("App Order");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("App Order Line List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:65%;width:100%;top:25%;position:absolute;background-color:#F5FFFA"); //overflow:auto;
		this.appendChild(grptotalPanel);
		 
		confirmPanel.setStyle("height:30px; width:12.5%;top:92.5%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	public void addOrderLine(){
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
		
		grptotalPanel.getChildren().clear();
		//m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		pTypeList.clear();
		remarkList.clear();
		ordrAvlList.clear();
		
		Caption title2 = new Caption("Inventory Product List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);	
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);		
		
		t=new Label("Order Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Confirmed Order Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Price");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Total Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);

	}
	private void addOrderLineDetail (int sl,int T_SalesOrderLine_ID,int prod_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
	
		
		Vector line=new Vector();
		int prod_id=0;
		String prodValue="";
		String prodName="";
		BigDecimal qtyordered=Env.ZERO;
		BigDecimal cqtyordered=Env.ZERO;
		//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);

		if(T_SalesOrderLine_ID > 0) {
			
			Vector orderline=getSalesOrderLine_android(T_SalesOrder_ID,T_SalesOrderLine_ID);
			//T_SalesOrderLine_ID,productid,M_Product_ID,product_name,uom,qtyordered,confirmedqty,price
			
			int salesOrderLine_ID=(Integer)orderline.get(0);
			String productid=(String)orderline.get(1);
			int M_Product_ID=(Integer)orderline.get(2);
			String ProductName =(String)orderline.get(3);
			String uom =(String)orderline.get(4);
			BigDecimal line_qtyordered=(BigDecimal)orderline.get(5);
			BigDecimal line_confirmedqty=(BigDecimal)orderline.get(6);
			BigDecimal line_price=(BigDecimal)orderline.get(7);
		
			//X_T_SalesOrderLine tsl =new X_T_SalesOrderLine(Env.getCtx(),T_SalesOrderLine_ID,null);
			prodName=ProductName;
			qtyordered=line_qtyordered;
			cqtyordered=qtyordered;
			if(isConfirmed.equals("Y"))
				cqtyordered=line_confirmedqty;
			
			if(M_Product_ID > 0) {
				prod_id=M_Product_ID;
				MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
				prodValue=mp.getValue();
				prodName=mp.getName();
			}
			else {
				if(productid != null && !productid.equals("")) {
					prod_id=Integer.parseInt(productid);
					MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
					prodValue=mp.getValue();
					prodName=mp.getName();
				}
			}
		}
		else {
			prod_id=prod_ID;
			MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
			prodValue=mp.getValue();
			prodName=mp.getName();
			cqtyordered=(BigDecimal)prodQtyField.getValue();
		}
		
		String aa="";

        Label lineLabel=new Label(""+sl);
        productColRow.appendCellChild(lineLabel,1);
      
        productColRow.appendCellChild(new Label(prodValue),3);
        productColRow.appendCellChild(new Label(prodName),4);
        productColRow.appendCellChild(new Label(""+qtyordered),2);
        
		WNumberEditor toBeShippedQty = new WNumberEditor("toBeShippedQty", false, false, true, DisplayType.Quantity, "");
		toBeShippedQty.addValueChangeListener(this);
		toBeShippedQty.setValue(cqtyordered);
		shipQtyList.add(toBeShippedQty);
		
		productColRow.appendCellChild(toBeShippedQty.getComponent(),2);
		
		BigDecimal prodPrice=getPrice(prod_id,orderdate);
        Label prc=new Label(""+prodPrice);
        productColRow.appendCellChild(prc,2);
        Label amt=new Label("");
        if(cqtyordered != null)
        	amt.setValue(""+cqtyordered.multiply(prodPrice));
        productColRow.appendCellChild(amt,2);
		
		line.add(T_SalesOrderLine_ID);
		line.add(prod_id);
		line.add(toBeShippedQty);
		line.add(prc);
		line.add(amt);

		invList.add(line);

	}	//	addDisplay
	
	public void addOrderLine_Refresh(){
		/*if(productColRow !=null)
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
		
		grptotalPanel.getChildren().clear();
		
		Caption title2 = new Caption("Inventory Product List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);	
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);		
		
		t=new Label("Order Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Confirmed Order Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Price");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Total Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		for(int i=0;i<invList.size();i++) {
			Vector line= (Vector)invList.get(i);
			int T_SalesOrderLine_ID=(Integer)line.get(0);
			int prod_ID=(Integer)line.get(1);
			WNumberEditor confirmedQtyBox = (WNumberEditor)line.get(2);
			addOrderLineDetail_Refresh((i+1),T_SalesOrderLine_ID,confirmedQtyBox,prod_ID);
		}	*/
		
		for(int i=0;i<invList.size();i++) {
			Vector line= (Vector)invList.get(i);
			int T_SalesOrderLine_ID=(Integer)line.get(0);
			int prod_ID=(Integer)line.get(1);
			WNumberEditor confirmedQtyBox = (WNumberEditor)line.get(2);
			Label priceLabel = (Label)line.get(3);
			Label amtLabel = (Label)line.get(4);
			
			//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);
			BigDecimal prodPrice=getPrice(prod_ID,orderdate);
			priceLabel.setValue(""+prodPrice);
	        
	        BigDecimal confirmed_Qty=Env.ZERO;
	        if(confirmedQtyBox.getValue() != null) {
	        	confirmed_Qty=(BigDecimal)confirmedQtyBox.getValue();
	        }
	        amtLabel.setValue(""+(confirmed_Qty.multiply(prodPrice)));
		}	

	}
	
	private void addOrderLineDetail_Refresh (int sl,int T_SalesOrderLine_ID,WNumberEditor confirmedQty,int prod_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
	
		
		Vector line=new Vector();
		
		/*X_T_SalesOrderLine tsl =new X_T_SalesOrderLine(Env.getCtx(),T_SalesOrderLine_ID,null);
		String prodValue="";
		String prodName=tsl.getproduct_name();
		int prod_id=0;
		
		if(tsl.getproductID() != null && !tsl.getproductID().equals("")) {
			prod_id=Integer.parseInt(tsl.getproductID());
			MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
			prodValue=mp.getValue();
			prodName=mp.getName();
		}*/
		
		int prod_id=0;
		String prodValue="";
		String prodName="";
		BigDecimal qtyordered=Env.ZERO;
		BigDecimal cqtyordered=Env.ZERO;
		//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);

		if(T_SalesOrderLine_ID > 0) {
			Vector orderline=getSalesOrderLine_android(T_SalesOrder_ID,T_SalesOrderLine_ID);
			//T_SalesOrderLine_ID,productid,M_Product_ID,product_name,uom,qtyordered,confirmedqty,price
			
			int salesOrderLine_ID=(Integer)orderline.get(0);
			String productid=(String)orderline.get(1);
			int M_Product_ID=(Integer)orderline.get(2);
			String ProductName =(String)orderline.get(3);
			String uom =(String)orderline.get(4);
			BigDecimal line_qtyordered=(BigDecimal)orderline.get(5);
			BigDecimal line_confirmedqty=(BigDecimal)orderline.get(6);
			BigDecimal line_price=(BigDecimal)orderline.get(7);
		
			//X_T_SalesOrderLine tsl =new X_T_SalesOrderLine(Env.getCtx(),T_SalesOrderLine_ID,null);
			prodName=ProductName;
			qtyordered=line_qtyordered;
			cqtyordered=qtyordered;
			
			if(isConfirmed.equals("Y"))
				cqtyordered=line_confirmedqty;
			
			if(M_Product_ID > 0) {
				prod_id=M_Product_ID;
				MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
				prodValue=mp.getValue();
				prodName=mp.getName();
			}
			else {
				if(productid != null && !productid.equals("")) {
					prod_id=Integer.parseInt(productid);
					MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
					prodValue=mp.getValue();
					prodName=mp.getName();
				}
			}
		}
		else {
			prod_id=prod_ID;
			MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
			prodValue=mp.getValue();
			prodName=mp.getName();
			//cqtyordered=(BigDecimal)prodQtyField.getValue();
		}

		String aa="";

        Label lineLabel=new Label(""+sl);
        productColRow.appendCellChild(lineLabel,1);
      
        productColRow.appendCellChild(new Label(prodValue),3);
        productColRow.appendCellChild(new Label(prodName),4);
        productColRow.appendCellChild(new Label(""+qtyordered),2);       
		
		productColRow.appendCellChild(confirmedQty.getComponent(),2);
		
		//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);
		BigDecimal prodPrice=getPrice(prod_id,orderdate);
        productColRow.appendCellChild(new Label(""+prodPrice),2);
        
        BigDecimal confirmed_Qty=Env.ZERO;
        if(confirmedQty.getValue() != null) {
        	confirmed_Qty=(BigDecimal)confirmedQty.getValue();
        }
        productColRow.appendCellChild(new Label(""+confirmed_Qty.multiply(prodPrice)),2);

	}	//	addDisplay
	
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	HashMap lineMap=new HashMap();
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		else if (source == priceListField)
		{
			M_PriceList_ID=0;		
			ListItem listitemproduct = priceListField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				M_PriceList_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}

			addOrderLine_Refresh();
			
		}
		else if (source == whField)
		{
			M_Warehouse_ID=0;		
			ListItem listitemproduct = whField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				M_Warehouse_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
		}
		else if (source == prodCatField)
		{
			M_Product_Category_ID=0;		
			ListItem listitemproduct = prodCatField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				M_Product_Category_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			M_Product_ID=0;
			productField.removeAllItems();
			KeyNamePair[] productKeyNamePair = getProduct(M_Product_Category_ID);

			for (int i = 0; i < productKeyNamePair.length; i++)
			{
				productField.appendItem(productKeyNamePair[i].getName(), productKeyNamePair[i]);
			}
			
		}
		else if (source == productField)
		{
			M_Product_ID=0;		
			ListItem listitemproduct = productField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				M_Product_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			//payment_isCheck();
			//dispose();
			order_isCheck();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}
	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int c_Order_ID=0;
	String approved="";

	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
    ArrayList dataList=new ArrayList();

	private void payment_isCheck(){
		BigDecimal totalQty=Env.ZERO;
		//MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);

		dataList.clear();
		assetDataList.clear();
		//hm=prevlineMap;
        
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			
			int locator_ID = (Integer)line.get(0);
			int atrributesetInstance_ID = (Integer)line.get(1);
			WNumberEditor toBeShippedQty=(WNumberEditor)line.get(2);	
			BigDecimal qty=(BigDecimal)toBeShippedQty.getValue();
			
			Listbox pTypeField = (Listbox)pTypeList.get(i);
			int pType_ID=0;
			ListItem listpTypeField = pTypeField.getSelectedItem();
			Object pTypeFieldvalue =null;
			KeyNamePair pTypeFieldKeyNamePair = null;
			String ptypeame="";
			if (listpTypeField != null)
			{
				pTypeFieldKeyNamePair = (KeyNamePair)listpTypeField.getValue();
				pTypeFieldvalue= pTypeFieldKeyNamePair.getKey();
				ptypeame=pTypeFieldKeyNamePair.getName();
				pType_ID=Integer.valueOf( pTypeFieldvalue+"").intValue();
			}
			
			if(qty == null) {
				qty=Env.ZERO;
			}
			
			Textbox remark=(Textbox)remarkList.get(i);
			String r_remark=remark.getValue();
			
	        BigDecimal toBeShipQty=reqQty;
			MProduct mp=new MProduct(Env.getCtx(),M_Product_ID,null);
	        BigDecimal avlQty=getavailableQty(M_Product_ID,locator_ID,atrributesetInstance_ID);
	       
	        if(qty.compareTo(toBeShipQty) > 0 ){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than to be shipped qty for Inventory Product  line : "+(i+1));
				return;
	        }
	        if(qty.compareTo(avlQty) > 0){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than available qty for Inventory Product line : "+(i+1));
				return;
	        }
	        
	        if(C_Order_ID > 0) {
	        	BigDecimal ordrAvl_Qty=(BigDecimal)ordrAvlList.get(i);
	        	
		        if(qty.compareTo(ordrAvl_Qty) > 0){
		        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than Order available qty for line : "+(i+1));
					return;
		        }
	        }
	        
	        totalQty=totalQty.add(qty);
	       
	        
		}
		
		
		if(totalQty.compareTo(reqQty) > 0){
        	FDialog.error(m_WindowNo, this, "FillMandatory", "Total entered qty is greater than requested qty for line. "
        			+ " Total Given Qty : "+totalQty);
			return;
        }

		//if(dataList != null && dataList.size() > 0)
		//	hm.put(C_Order_ID,dataList);
		
		//=====Add Prod in List
		
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			
			int locator_ID = (Integer)line.get(0);
			int atrributesetInstance_ID = (Integer)line.get(1);
			WNumberEditor toBeShippedQty=(WNumberEditor)line.get(2);	
			BigDecimal qty=(BigDecimal)toBeShippedQty.getValue();
			
			Listbox pTypeField = (Listbox)pTypeList.get(i);
			int pType_ID=0;
			ListItem listpTypeField = pTypeField.getSelectedItem();
			Object pTypeFieldvalue =null;
			KeyNamePair pTypeFieldKeyNamePair = null;
			String ptypeame="";
			if (listpTypeField != null)
			{
				pTypeFieldKeyNamePair = (KeyNamePair)listpTypeField.getValue();
				pTypeFieldvalue= pTypeFieldKeyNamePair.getKey();
				ptypeame=pTypeFieldKeyNamePair.getName();
				pType_ID=Integer.valueOf( pTypeFieldvalue+"").intValue();
			}
			
			if(qty == null) {
				qty=Env.ZERO;
			}
			
			Textbox remark=(Textbox)remarkList.get(i);
			String r_remark=remark.getValue();
			
	        BigDecimal toBeShipQty=reqQty;
			MProduct mp=new MProduct(Env.getCtx(),M_Product_ID,null);
	        BigDecimal avlQty=getavailableQty(M_Product_ID,locator_ID,atrributesetInstance_ID);
	       
	        if(qty.compareTo(toBeShipQty) > 0 ){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than to be shipped qty for Inventory Product  line : "+(i+1));
				return;
	        }
	        if(qty.compareTo(avlQty) > 0){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than available qty for Inventory Product line : "+(i+1));
				return;
	        }
	        
	        if(C_Order_ID > 0) {
	        	BigDecimal ordrAvl_Qty=(BigDecimal)ordrAvlList.get(i);
	        	
		        if(qty.compareTo(ordrAvl_Qty) > 0){
		        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than Order available qty for line : "+(i+1));
					return;
		        }
	        }
	        
	        totalQty=totalQty.add(qty);
	    
	        boolean isPrevMapExist=false;
	        
        	if(prevlineMap != null && prevlineMap.size() > 0){
				for(int j=0;j<prevlineMap.size() ;j++){  //&& (!mp.getName().toLowerCase().equals("oxygen bag")
					Vector line1=(Vector)prevlineMap.get(j);
					int plocator_ID = (Integer)line1.get(0);
					int patrributesetInstance_ID = (Integer)line1.get(1);
		        	BigDecimal qty1 = (BigDecimal)line1.get(2);
		        	if(plocator_ID == locator_ID 
		        			&& patrributesetInstance_ID == atrributesetInstance_ID )
		        	{
		        		line1.set(2,qty);
		        		line1.set(4,pType_ID);
		        		line1.set(5,r_remark);
		        		
		        		isPrevMapExist=true;
		        	}
		        	
				}
				
				if(isPrevMapExist == false) {
	        		Vector line2=new Vector();
		        	line2.add(locator_ID);
		        	line2.add(atrributesetInstance_ID);
		        	line2.add(qty);
		        	line2.add(avlQty);
		        	line2.add(pType_ID);
		        	line2.add(r_remark);
		        	line2.add(ptypeame);
		        	prevlineMap.add(line2);
	        		
	        	}
			}
        	else{
        		if(qty.compareTo(Env.ZERO) > 0){
		        	Vector line1=new Vector();
		        	line1.add(locator_ID);
		        	line1.add(atrributesetInstance_ID);
		        	line1.add(qty);
		        	line1.add(avlQty);
		        	line1.add(pType_ID);
		        	line1.add(r_remark);
		        	line1.add(ptypeame);
		        	dataList.add(line1);
        		}
        	}
	        
		}
		
		
		dispose();
		
	}
	
	private void order_isCheck(){
		
		if(M_Warehouse_ID <= 0) {
        	FDialog.error(m_WindowNo, this, "FillMandatory", "Warehouse is mandatory.");
			return;
		}
		
		if(M_PriceList_ID <= 0) {
        	FDialog.error(m_WindowNo, this, "FillMandatory", "Pricelist is mandatory.");
			return;
		}
		
       // X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);
		MActivity ac = new MActivity(Env.getCtx(),activity_ID, null);
		MWarehouse wh = new MWarehouse(Env.getCtx(),M_Warehouse_ID, null);
		MOrg org = new MOrg(Env.getCtx(),org_ID, null);
		MBPartner bp= new MBPartner(Env.getCtx(),bp_ID, null);
		MPriceList pr = new MPriceList(Env.getCtx(),M_PriceList_ID, null);

		String givenMovementList_msg="<b><font size=1>Confirm Order Detail</font></b>";
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
					"<tr>" +
					    "<td BGCOLOR='#C0C0C0'><font size=1>App Order No</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>"+T_SalesOrder_ID+"</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Customer</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>"+bp.getValue()+"-"+bp.getName()+"</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Product type</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>"+ProductType+"</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Activity</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>"+ac.getName()+"</font></td>"+

						//"<td BGCOLOR='#33ccff'><font size=1>Requisition Quantity</font></td>" +
					"</tr>"
					+"<tr>" +
						"<td BGCOLOR='#C0C0C0'><font size=1>Order Date</font></td>"+
						"<td BGCOLOR='#C0C0C0'><font size=1>"+orderdate+"</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Org</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>"+org.getName()+"</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Warehouse</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>"+wh.getName()+"</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Price List</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>"+pr.getName()+"</font></td>"+


						//"<td BGCOLOR='#33ccff'><font size=1>Requisition Quantity</font></td>" +
					"</tr>";
		
		givenMovementList_msg=givenMovementList_msg+"<tr>" +
			"<td BGCOLOR='#C0C0C0'><font size=1>SL</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Order Qty</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Confirmed Qty</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Price</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Amount</font></td>"+
			"</tr>";
	
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			int T_SalesOrderLine_ID=(Integer)line.get(0);
			int prod_id = (Integer)line.get(1);
			WNumberEditor confirmedQtyBox = (WNumberEditor)line.get(2);
	        
			BigDecimal orderQty=Env.ZERO;
			if(T_SalesOrderLine_ID > 0) {
				Vector orderline=getSalesOrderLine_android(T_SalesOrder_ID,T_SalesOrderLine_ID);			
				BigDecimal line_qtyordered=(BigDecimal)orderline.get(5);
				
				orderQty=line_qtyordered;
			}
			MProduct mp= new MProduct (Env.getCtx(),prod_id,null);
			MUOM um= new MUOM (Env.getCtx(),mp.getC_UOM_ID(),null);

			if(confirmedQtyBox.getValue() == null){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Confirmed Qty is mandatory for line : "+(i+1));
				return;
	        }
			
			BigDecimal confirmedQty=(BigDecimal)confirmedQtyBox.getValue();
		
	        if(confirmedQty.compareTo(Env.ZERO) < 0 ){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Confirmed qty can not be negative for line : "+(i+1));
				return;
	        }
	        
			BigDecimal prodPrice=getPrice(prod_id,orderdate);
			
			if(confirmedQty.compareTo(Env.ZERO) > 0 && prodPrice.compareTo(Env.ZERO) <= 0 ){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Product not found on selected pricelist for "
	        			+ " line : "+(i+1)
	        			+ " Product : "+mp.getValue()+"-"+mp.getName());
				return;
	        }
			
			BigDecimal amt=confirmedQty.multiply(prodPrice);
			
			givenMovementList_msg=givenMovementList_msg+"" +
					"<tr>" +
					"<td><font size=-2>"+(i+1)+"</font></td>" +
					"<td><font size=-2>"+mp.getValue()+"-"+mp.getName()+"</font></td>" +
					"<td><font size=-2>"+um.getUOMSymbol()+"</font></td>" +
					"<td><font size=-2>"+orderQty+"</font></td>" +
					"<td><font size=-2>"+confirmedQty+"</font></td>" +
					"<td><font size=-2>"+prodPrice+"</font></td>" +
					"<td><font size=-2>"+amt+"</font></td>" +
				    "</tr>";
	        
		}
		givenMovementList_msg=givenMovementList_msg+"</table>";
		givenMovementList_msg=givenMovementList_msg+"<table>";
		
		//FDialog.info(m_WindowNo,this,givenMovementList_msg);
		//if(ask)
		{	
			cmd_save();
		}	
	}
	
	private void cmd_save() {
		// TODO Auto-generated method stub
		
		Boolean IsCommit = true;
		info="";
		
		if(M_Warehouse_ID <= 0) {
        	FDialog.error(m_WindowNo, this, "FillMandatory", "Warehouse is mandatory.");
			return;
		}
		
		if(M_PriceList_ID <= 0) {
        	FDialog.error(m_WindowNo, this, "FillMandatory", "Pricelist is mandatory.");
			return;
		}
		
        //X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			int T_SalesOrderLine_ID=(Integer)line.get(0);
			int prod_id = (Integer)line.get(1);
			WNumberEditor confirmedQtyBox = (WNumberEditor)line.get(2);
	        
			BigDecimal orderQty=Env.ZERO;
			if(T_SalesOrderLine_ID > 0) {
				//X_T_SalesOrderLine tsl= new X_T_SalesOrderLine(Env.getCtx(),T_SalesOrderLine_ID,null);
				Vector orderline=getSalesOrderLine_android(T_SalesOrder_ID,T_SalesOrderLine_ID);							
				BigDecimal line_qtyordered=(BigDecimal)orderline.get(5);				
				orderQty=line_qtyordered;
			}
			MProduct mp= new MProduct (Env.getCtx(),prod_id,null);
			MUOM um= new MUOM (Env.getCtx(),mp.getC_UOM_ID(),null);

			if(confirmedQtyBox.getValue() == null){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Confirmed Qty is mandatory for line : "+(i+1));
				return;
	        }
			
			BigDecimal confirmedQty=(BigDecimal)confirmedQtyBox.getValue();
		
	        if(confirmedQty.compareTo(Env.ZERO) < 0 ){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Confirmed qty can not be negative for line : "+(i+1));
				return;
	        }
	        
			BigDecimal prodPrice=getPrice(prod_id,orderdate);
			
			if(confirmedQty.compareTo(Env.ZERO) > 0 && prodPrice.compareTo(Env.ZERO) <= 0 ){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Product not found on selected pricelist for "
	        			+ " line : "+(i+1)
	        			+ " Product : "+mp.getValue()+"-"+mp.getName());
				return;
	        }
			
			BigDecimal amt=confirmedQty.multiply(prodPrice);
	        
		}
		
		int AD_Client_ID=Env.getAD_Org_ID(Env.getCtx());
		
		int confirmedBy_ID=Env.getAD_User_ID(Env.getCtx());
		Timestamp confirmDate=Env.getContextAsDate(Env.getCtx(), "#Date");
		
		String truckNo=truckNoField.getValue();

		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		PreparedStatement pstmt2= null;
		
		try
		{		
			myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
			myRemote.setAutoCommit(false);

	      	if(myRemote != null)
			{	
	      		MWarehouse wh= new MWarehouse(Env.getCtx(),M_Warehouse_ID,null);
      	        /*X_T_SalesOrder so= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,trx.getTrxName());
      	        so.setM_PriceList_ID(M_PriceList_ID);
      	        so.seterp_warehouse_ID(M_Warehouse_ID);
      	        so.setAD_OrgDoc_ID(wh.getAD_Org_ID());
      	        so.setconfirmedby_ID(confirmedBy_ID);
      	        so.setDateapprove(confirmDate);
      	        so.setIsConfirmed(true);
      	        
				boolean isSaveSO=so.save();*/
				
				String o_sql= "Update T_SalesOrder set \n" +				
						" M_PriceList_ID = "+M_PriceList_ID+",erp_warehouse_ID = "+M_Warehouse_ID+",AD_OrgDoc_ID="+wh.getAD_Org_ID()+" \n" +						
						" ,confirmedby_ID="+confirmedBy_ID+",Dateapprove='"+confirmDate+"',IsConfirmed='Y' \n"+
						" ,truckno='"+truckNo+"' \n"+
						" where docstatus='DR' and T_SalesOrder_ID = "+T_SalesOrder_ID
						;
				
				pstmt1 = myRemote.prepareStatement(o_sql.toString());
				int a=pstmt1.executeUpdate();
				
				if(a<=0){
					IsCommit = false;
					info=info+" App Sales Order not saved.";
				} 
				else
				{
					info=info+" App Sales Order Saved. Document No : "+T_SalesOrder_ID;
				}
				
				for (int i = 0; i < invList.size() && (IsCommit != false); i++)
				{
					Vector line=(Vector)invList.get(i);
					int T_SalesOrderLine_ID=(Integer)line.get(0);
					int prod_id = (Integer)line.get(1);
					WNumberEditor confirmedQtyBox = (WNumberEditor)line.get(2);
			        
					BigDecimal confirmedQty=(BigDecimal)confirmedQtyBox.getValue();
				
					BigDecimal prodPrice=getPrice(prod_id,orderdate);					
					BigDecimal amt=confirmedQty.multiply(prodPrice);
					MProduct mp= new MProduct(Env.getCtx(),prod_id,null);
					MUOM um= new MUOM(Env.getCtx(),mp.getC_UOM_ID(),null);

					if(T_SalesOrderLine_ID > 0) {
						
						String sql= "Update t_salesorderline set \n" +				
								" ConfirmedQty = "+confirmedQty+",M_Product_ID = "+prod_id+",Price="+prodPrice+ "\n" +
								" where t_salesorderline_ID="+T_SalesOrderLine_ID
								;
						pstmt2 = myRemote.prepareStatement(sql.toString());
						int a1=pstmt2.executeUpdate();
						
						if(a1<=0){
							IsCommit = false;
							info=info+" App Sales Order Line not updated. T_SalesOrderLine_ID = "+T_SalesOrderLine_ID;
						} 
						else
						{
							info=info+" App Sales Order Saved. Document No : "+T_SalesOrder_ID;
						}
						
					}
					else {
						
						String sql= "insert into t_salesorderline \n" +
						"(ad_client_id ,t_salesorder_id,ad_org_id,product_name,value,M_Product_ID,ConfirmedQty,price,uom"
						+ ",created,updated,createdby,updatedby)\n" +
						"VALUES("+AD_Client_ID+","+T_SalesOrder_ID+","+org_ID
						+",'"+mp.getName()+"','"+mp.getValue()+"',"+prod_id+","+confirmedQty+","+prodPrice+",'"+um.getUOMSymbol()
						+"',now(),now(),"+confirmedBy_ID+","+confirmedBy_ID+")";

					
						pstmt2 = myRemote.prepareStatement(sql.toString());
						int a1=pstmt2.executeUpdate();
						
						if(a1<=0){
							info=info+" App Order Line Not Saved for Line : "+(i+1);
							IsCommit = false;
						} 
					}
													
				}

		      	if (IsCommit == true)
				{
					myRemote.commit();;
					info = "Save Successfully. App Sales Order No : "+T_SalesOrder_ID;
					//FDialog.info(m_WindowNo, this, "Message", info);
					dispose();
				}
				else
				{
					System.out.println(":========Transaction rollbacking start=============");
					try{
						myRemote.rollback();
						info = info+ " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, this, "Message", info);
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			try{
				myRemote.rollback();
				info = info+" Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, this, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());
		}
		finally
		{
			try {
				if(pstmt1 != null) {
					pstmt1.close();
					pstmt1 = null;
				}
				if(pstmt2 != null) {
					pstmt2.close();
					pstmt2 = null;
				}
				if(myRemote != null) {
					myRemote.close();
					myRemote=null;
				}
			}
			catch (SQLException e)
			{
				System.out.println("exp::"+e.getMessage());
			}
		}
	}

	private BigDecimal getavailableQty(int m_pro_ID,int locator_ID,int attributesetInstance_ID){

		StringBuffer sql = new StringBuffer("");
		
		BigDecimal qty=Env.ZERO;
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable "
				+ " FROM M_Storage s, M_Locator ml " +
				" WHERE s.M_Locator_ID=ml.M_Locator_ID "
				+ " and s.M_Product_ID =" +m_pro_ID +
				" AND s.m_locator_id=ml.M_Locator_ID "+
				" AND ml.M_Warehouse_ID = "+M_Warehouse_ID+
				//" AND ml.M_Warehouse_ID = "+locator_ID+
				" AND s.M_AttributesetInstance_ID = "+attributesetInstance_ID+
				"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					qty=rs.getBigDecimal(1);
				
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;
	
	}
	private BigDecimal getPrice(int prod_id,String dateordered){
		
		BigDecimal price=Env.ZERO;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";

		String sql = " select 	p.M_Product_ID,p.Value as pValue,mp.pricestd as pricelist,mp.pricelimit as pricelimit \n" + 
				"\n" + 
				"from 	M_ProductPrice mp\n" + 
				"	INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  \n" + 
				"	INNER JOIN M_PriceList_Version plv ON (plv.M_PriceList_Version_ID=mp.M_PriceList_Version_ID)  \n" + 
				"\n" + 
				"where	M_PriceLIst_ID="+M_PriceList_ID+" and plv.isActive='Y' "
				+" and validfrom = (Select max(validfrom) from M_ProductPrice mp1, M_PriceList_Version plv1\n" + 
				"		where plv1.M_PriceList_Version_ID=mp1.M_PriceList_Version_ID and plv1.isActive='Y' and mp1.M_Product_ID= "+prod_id+"\n" + 
				"		and M_PriceLIst_ID= "+M_PriceList_ID
				+" and ( validfrom <= '"+dateordered+"' ))\n" + 
				"	AND  p.M_Product_ID= "+prod_id;
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{					
					price=rs.getBigDecimal(3);					
			}
			
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return price;
	}
	private void cmd_selection (Object source)
	{
		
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
		Object source =e.getSource();
		
		if(name.equals("toBeShippedQty")){
			addOrderLine_Refresh();			
		}
		else if(source==prodQtyField)
		{
			BigDecimal qty=(BigDecimal)prodQtyField.getValue();
			
			if(M_Product_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Product");
				prodQtyField.setValue(null);
				return;
			}
			
			if(qty.compareTo(Env.ZERO)<= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Entered Qty must be greater than ZERO.");
				prodQtyField.setValue(null);
				return;
			}
			
			if(M_PriceList_ID > 0) {
				//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),T_SalesOrder_ID,null);
				BigDecimal prodPrice=getPrice(M_Product_ID,orderdate);
				if(prodPrice.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, this, "FillMandatory", "Entered Product is not in selected pricelist.");
					prodQtyField.setValue(null);
					return;
				}
			}
			
			int sl=1;
			for (int i = 0; i < invList.size(); i++)
			{
				Vector line=(Vector)invList.get(i);
				int T_SalesOrderLine_ID=(Integer)line.get(0);
				int prod_id = (Integer)line.get(1);
				WNumberEditor confirmedQtyBox = (WNumberEditor)line.get(2);
				if(prod_id == M_Product_ID) {
					FDialog.error(m_WindowNo, this, "FillMandatory", "Entered Product is already exist in the list.");
					return;
				}
				sl=i+1;
			}
			
			addOrderLineDetail(sl,0,M_Product_ID);
			prodQtyField.setValue(null);
			M_Product_ID=0;
			productField.setValue(null);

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
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_SalesOrder))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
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
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	public ArrayList getList(){
		return dataList; //lineMap;
	}
	public ArrayList getAssetList(){
		return assetDataList; //lineMap;
	}
	
	private Vector getSalesOrder_android() 
	{
		Vector line = new Vector();

		String dd1 = null;
		String dd2 = null;    
		String sql = " ";
				
		sql = " Select T_SalesOrder_ID,AD_User_ID,bp.value,dateordered,ts.ProductType"
				+ ",ts.grandtotal,bp.C_BPartner_ID ,ts.C_Activity_ID"
				//+ ",ts.M_Warehouse_ID,ts.AD_Org_ID"
				//==========Added by Shusmita on 2022-09-27
				+ ",case when ts.isConfirmed = 'Y' then erp_warehouse_ID else ts.M_Warehouse_ID end as wh_ID"
				+ ",case when ts.isConfirmed = 'Y' then AD_OrgDoc_ID else ts.AD_Org_ID end as org_ID "
				//=====End
				+ ",ts.isConfirmed"
				+ ", PriceListType,ts.truckno,ts.M_PriceList_ID  " +
			    " from 	T_SalesOrder ts "+
			    " join C_BPartner bp on (bp.C_BPartner_ID=ts.chemistID::numeric) "+
				" join AD_User us on (us.AD_User_ID = ts.userid::numeric) "+
				" where ts.docstatus='DR' and erp_docno is null and us.isActive='Y'"+
				" and ts.T_SalesOrder_ID = "+T_SalesOrder_ID+

				" order by T_SalesOrder_ID ";
		
		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		ResultSet rs = null;

		try
		{
			
			myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
			
			if(myRemote != null) {
				pstmt1 = myRemote.prepareStatement(sql.toString());
				rs = pstmt1.executeQuery();
	
				while (rs.next())
				{					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getString(3));
					line.add(rs.getString(4));
					line.add(rs.getString(5));					
					line.add(rs.getBigDecimal(6));
					line.add(rs.getInt(7));
					line.add(rs.getInt(8));
					line.add(rs.getInt(9));
					line.add(rs.getInt(10));
					line.add(rs.getString(11));
					line.add(rs.getString(12));
					line.add(rs.getString(13));
					line.add(rs.getInt(14));

				}

			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		finally {
			try {
				if(rs != null) {
					rs.close();
					rs = null;
				}
				if(pstmt1 != null) {
					pstmt1.close();
					pstmt1 = null;
				}				
				if(myRemote != null) {
					myRemote.close();
					myRemote=null;
				}
			}
			catch (SQLException e)
			{
				System.out.println("exp::"+e.getMessage());
			}
		}
		
		return line;
	} 
	
	private Vector getSalesOrderLine_android(int salesOrder_ID,int salesOrderLine_ID) 
	{
		Vector line = new Vector();

		String dd1 = null;
		String dd2 = null;    
		String sql = " ";
				
		sql = " Select T_SalesOrderLine_ID,productid,M_Product_ID,product_name,uom,coalesce(qtyordered,0) qtyordered"
				+ ",confirmedqty ,price "+
			  " from T_SalesOrderLine "+
			  " where T_SalesOrder_ID = "+salesOrder_ID+
			  " and T_SalesOrderLine_ID = "+salesOrderLine_ID+
			  " order by T_SalesOrderLine_ID ";
		
		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		ResultSet rs = null;

		try
		{			
			myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
			
			if(myRemote != null) {
				pstmt1 = myRemote.prepareStatement(sql.toString());
				rs = pstmt1.executeQuery();
	
				while (rs.next())
				{					
					line.add(rs.getInt(1));
					line.add(rs.getString(2));
					line.add(rs.getInt(3));
					line.add(rs.getString(4));
					line.add(rs.getString(5));
					line.add(rs.getBigDecimal(6));
					line.add(rs.getBigDecimal(7));
					line.add(rs.getBigDecimal(8));	
				}

			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		finally {
			try {
				if(rs != null) {
					rs.close();
					rs = null;
				}
				if(pstmt1 != null) {
					pstmt1.close();
					pstmt1 = null;
				}				
				if(myRemote != null) {
					myRemote.close();
					myRemote=null;
				}
			}
			catch (SQLException e)
			{
				System.out.println("exp::"+e.getMessage());
			}			
		}
		
		return line;
	} 
	
}
