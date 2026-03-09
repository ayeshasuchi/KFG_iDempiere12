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
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MOrg;

import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_MP_OT_Request;
//import org.compiere.model.X_T_SalesOrder;
//import org.compiere.model.X_T_SalesOrderLine;
import org.compiere.model.X_MP_OT_Resource;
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
import org.adempiere.util.Callback;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;

public class WExternalAssetView extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WExternalAssetView.class);
	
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
	
	private Label TempOrdrLabel = new Label("Server");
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
    /*
	private final String URL_KFIL = "jdbc:postgresql://172.16.253.241:5454/kfil_14feb2023"; 
	private final String db_user_KFIL = "adempiere"; 
	private final String db_password_KFIL = "adempiere";
	
	private final String URL_KML = "jdbc:postgresql://172.16.253.22:5433/kml_16jul2022"; 
	private final String db_user_KML = "adempiere"; 
	private final String db_password_KML = "adempiere";
	*/
	
	//===========For Live
	
	private final String URL_KFIL = "jdbc:postgresql://10.10.3.2:5553/kfil_idempiere"; 
	private final String db_user_KFIL = "adempiere"; 
	private final String db_password_KFIL = "adempiere";
	
	private final String URL_KML = "jdbc:postgresql://10.10.3.2:5553/kml_idempiere"; 
	private final String db_user_KML = "adempiere"; 
	private final String db_password_KML = "adempiere";
	
	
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

	String m_extServer ="";
	ArrayList DataList = new ArrayList();
	
	int m_MP_OT_Request_ID =0;
	
	private Label AssetNoLabel=new Label("Asset Code");
	private Textbox AssetNoField=new Textbox();
	String AssetNo="";
	
	private Label AssetNameLabel=new Label("Asset Code");
	private Textbox AssetNameField=new Textbox();
	String AssetName="";
	/////////////////////////////////////////////////////////////
	
	public WExternalAssetView()
	{
	}

	public WExternalAssetView(int window_no, String extServer, int MP_OT_Request_ID)
	{
		m_WindowNo=window_no;
		m_extServer = extServer; 
		m_MP_OT_Request_ID= MP_OT_Request_ID;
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
			 
			 viewExternalAssetList();		
			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private void viewExternalAssetList() {
		
		X_MP_OT_Request otReq = new X_MP_OT_Request(Env.getCtx(), m_MP_OT_Request_ID, null);
		
		
		addOrderLine();
		ArrayList detail_List=getOrderLine(otReq.getAssetCode());
		 
		if(detail_List.size() <= 0) {
			detail_List=getOrderLine(otReq.getAssetCode());
		}
		 
		for(int i=0;i<detail_List.size();i++){				 
			Vector line = (Vector) detail_List.get(i);
			addOrderLineDetail(i+1,line);
		}			
	}

	private ArrayList getOrderLine( String existingcode){
		ArrayList data1=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String extq="";
		if(AssetNo != null && !AssetNo.isEmpty()) {
			extq =extq+" and lower(aa.value) like '%"+AssetNo.toLowerCase()+"%' ";
			
		}
		
		if(existingcode != null && !existingcode.isEmpty() ){
			extq = " and lower(aa.value) like '%"+existingcode.toLowerCase()+"%' ";			
		}
		
		if(AssetName != null && !AssetName.isEmpty()) {
			//extq =extq+" and lower(aa.name) like '%"+AssetName.toLowerCase()+"%' ";
			
		}

		String sql = "select \n"
				+ "	aa.value , aa.name\n"
				+ "from \n"
				+ "	a_asset aa \n"
				+ "where \n"
				+ "	isactive ='Y'\n"
				+ ""+extq
				+ "order by \n"
				+ "	name" ;
				
		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		ResultSet rs = null;

		try
		{
			
			if(m_extServer.equals("KFIL")) {
				myRemote = java.sql.DriverManager.getConnection(URL_KFIL,db_user_KFIL,db_password_KFIL);
			}
			else if(m_extServer.equals("KML")) {
				myRemote = java.sql.DriverManager.getConnection(URL_KML,db_user_KML,db_password_KML);
				
			}
			
			if(myRemote != null) {
				pstmt1 = myRemote.prepareStatement(sql.toString());
				rs = pstmt1.executeQuery();
				int cnt =0;
				while (rs.next())
				{			
					Vector line = new Vector();
					line.add(rs.getString(1));
					line.add(rs.getString(2));
					data1.add(line);
					
					cnt++;
					
					if(cnt >= 200)
						break;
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

		row1.appendCellChild(TempOrdrLabel,1);
		TempOrdrLabel.setStyle("font-weight:bold");
		row1.appendCellChild(TempOrdrField,2);
		TempOrdrField.setValue(""+m_extServer);	
		
		row1.appendCellChild(AssetNoLabel,1);
		AssetNoLabel.setStyle("font-weight:bold");
		row1.appendCellChild(AssetNoField,2);
		ZKUpdateUtil.setWidth(AssetNoField, "100%");
		AssetNoField.addEventListener(Events.ON_CHANGE, this);
		
		//row1.appendCellChild(AssetNameLabel,1);
		AssetNameLabel.setStyle("font-weight:bold");
		//row1.appendCellChild(AssetNameField,2);
		ZKUpdateUtil.setWidth(AssetNameField, "100%");
		AssetNameField.addEventListener(Events.ON_CHANGE, this);
						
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
		grpSelectionPanel.setStyle("width:100%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Asset Details");
		grpSelectionPanel.appendChild(c1);
		//this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Asset Details");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:68%;width:100%;position:absolute;background-color:#F5FFFA"); //overflow:auto;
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
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		pTypeList.clear();
		remarkList.clear();
		ordrAvlList.clear();
		
		Caption title2 = new Caption("Asset List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:88%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);

		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Asset Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);	
		
		t=new Label("Asset Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);		
				
	}
	private void addOrderLineDetail (int sl, Vector line)
	{
		String assetCode =""+line.get(0);
		String assetName =""+line.get(1);
		
		productColRow =productRows.newRow();
		
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
	
		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		String aa = ""+sl;
				
		Label t= new Label();
		t.setValue(aa);
		productColRow.appendCellChild(t,1);
		
		aa = ""+assetCode;
		t= new Label();
		t.setValue(aa);
		productColRow.appendCellChild(t,3);
		
		aa = ""+assetName;
		t= new Label();
		t.setValue(aa);
		productColRow.appendCellChild(t,4);
		
		invList.add(line);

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
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			order_isCheck();
			
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
		else if(source == AssetNoField) {
			
			AssetNo= AssetNoField.getValue();
			
			if(AssetNo == null || AssetNo.equals("null")) {
				AssetNo="";				
			}	
			viewExternalAssetList_filtered();
		}
		else if(source == AssetNameField) {
			
			AssetName=  AssetNameField.getValue();
			
			if(AssetName == null || AssetName.equals("null")) {
				AssetName="";				
			}
			//viewExternalAssetList_filtered();
		}			
	}
	
	private void viewExternalAssetList_filtered() {
		
		addOrderLine();
		ArrayList detail_List=getOrderLine("");
		 
		if(detail_List.size() <= 0) {
			detail_List=getOrderLine("");
		}
		 
		for(int i=0;i<detail_List.size();i++){				 
			Vector line = (Vector) detail_List.get(i);
			addOrderLineDetail(i+1,line);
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
	
	private void order_isCheck(){
		
		if(m_MP_OT_Request_ID <= 0) {
        	FDialog.error(m_WindowNo, this, "FillMandatory", "OT Request Not found");
			return;
		}
		
		if(assetDataList.size() <= 0) {
			FDialog.error(m_WindowNo, this, "Error", "No record has been selected.");
			return;			
		}
		
		String givenMovementList_msg="<b><font size=1>Confirm External Asset</font></b>";
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
					"<tr>" +
					    "<td BGCOLOR='#C0C0C0'><font size=1>Asset No</font></td>"+
					    "<td BGCOLOR='#C0C0C0'><font size=1>Asset Name</font></td>"+
					   "</tr>";
			
		Vector line = (Vector) assetDataList.get(0);
		
		String assetCode =""+line.get(0);
		String assetName =""+line.get(1);
		
		givenMovementList_msg=givenMovementList_msg+"" +
				"<tr>" +
				"<td><font size=-2>"+assetCode+"</font></td>" +
				"<td><font size=-2>"+assetName+"</font></td>" +						
			    "</tr>";
		
		givenMovementList_msg=givenMovementList_msg+"</table>";
		givenMovementList_msg=givenMovementList_msg+"<table>";
		
		/*
		boolean ask = FDialog.ask(m_WindowNo,this,givenMovementList_msg);
		if(ask)
		{	
			cmd_save();
		}
		*/
		
		try {
			FDialog.ask(m_WindowNo, this,"",givenMovementList_msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							cmd_save();							
						}
						else{
							return;
						}
						
						dispose();
				}
			});
		} 
		catch (Exception e) {
		}
	}
	
	
	Trx trx = null;
	private void cmd_save() {
		
		if(m_MP_OT_Request_ID <= 0) {
        	FDialog.error(m_WindowNo, this, "FillMandatory", "OT Request Not found");
			return;
		}
		
		if(assetDataList.size() <= 0) {
			FDialog.error(m_WindowNo, this, "Error", "No record has been selected.");
			return;			
		}
		
				
		Boolean IsCommit = true;
		
		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName("WExternalAssetView"), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info
						+ "<font color=red>Error :Transaction: "
						+ get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, this, info + "<br>" + "Data Not Save");
				return;
			}
			if (trx.isActive()) {
				
				if (IsCommit) {
										
					X_MP_OT_Request otReq = new X_MP_OT_Request(Env.getCtx(), m_MP_OT_Request_ID, get_TrxName());
					
					Vector line = (Vector) assetDataList.get(0);					
					String assetCode =""+line.get(0);
					String assetName =""+line.get(1);
					
					otReq.setAssetCode(assetCode);
					otReq.setAssetName(assetName);
					if(!otReq.save()) {
						IsCommit = false;
						info = "OT Request "+otReq.getDocumentNo()+" not updated. ";
					}					
				}

				if (IsCommit) {
					trx.commit();
					info = "Save Successfully";
					FDialog.info(m_WindowNo, this, "Message", info);

					//SessionManager.getAppDesktop().closeActiveWindow();
				} else {
					try {
						trx.rollback();
						info = info + "Transaction Rolled Back.Could not save.";
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"
								+ e1.getMessage());
					}
					FDialog.error(m_WindowNo, this, "Message", info);
				}
			}

		} catch (Exception e) {
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, this, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}

			System.out.println(info);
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
		assetDataList.clear();
		if(isSelectionSelected(source)) {
			
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if( source != ( (Checkbox) m_selectionList.get(i)   ) ) {
					
					Checkbox cb =  (Checkbox) m_selectionList.get(i);
					cb.setSelected(false);
				}else {
					Vector line = (Vector) invList.get(i);
					assetDataList.add(line);
				}
			}
		}
				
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
	
	
	
	public ArrayList getDataList() {
		return DataList;
	}
	
}
