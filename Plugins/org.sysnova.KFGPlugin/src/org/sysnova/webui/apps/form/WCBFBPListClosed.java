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
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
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
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.X_M_Batch;
import org.compiere.process.ProcessInfo;
///import org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Decimalbox;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;

public class WCBFBPListClosed extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCBFBPListClosed.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WBillPaymentAndAllocation";
		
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
	Panel totalPanel = new Panel();

	//=====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;
	
	
	private Label soLabel = new Label("Sales Order No");
	private Label soField = new Label();
	
	private Label grandTotalLabel = new Label("Grand Total");
	private Label grandTotalField = new Label();
	
	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	
	private Label soDateLabel = new Label("Sales Order Date");
	private WDateEditor soDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;
	
	
	int C_Bank_Account_ID=0;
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
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.00");
	
	HashMap hm=new HashMap();
	int C_Order_ID=0;
	private int	m_WindowNo;
	//ArrayList prevlineMap = new ArrayList();
	HashMap prevlineMap = new HashMap();
	int M_Warehouse_ID=0;
	//==================================
	private ArrayList shipQtyList = new ArrayList();
	ArrayList productList =new ArrayList();
	
	private ArrayList moveLineLabelList = new ArrayList();
	
	
	/////////////////////////////////////////////////////
	private ArrayList m_ploclist = new ArrayList();
	private Label valueLabel = new Label("Search Key");
	private Label nameLabel = new Label("Name");
	//private Label brandLabel = new Label("Brand");
	
	private Textbox valueField = new Textbox();
	private Textbox nameField = new Textbox();
	//private Textbox brandField = new Textbox();
	int M_Product_Category_ID=0;
	int ProductBrand_ID =0;
	int M_PriceList_ID=0;
	int m_M_Locator_ID=0;
	private Button bQuery = new Button("All Product");
	private Listbox ProCategoryField = new Listbox();
	private Label ProCategoryLabel = new Label("Product Category");
	/////////////////////////////////////////////////////////////
	
	public WCBFBPListClosed()
	{
	}

	String bplist="";
	//public WSOLineList(int window_no,int order_ID,ArrayList lMap, int Warehouse_ID)
	public WCBFBPListClosed(int window_no, int m_AD_Org_ID, String m_bplist)
	{
		m_WindowNo=window_no;
		AD_Org_ID= m_AD_Org_ID;
		bplist =m_bplist;
		
		initForm();
		this.setHeight("70%");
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
			 //ArrayList billInv_List=getOrderLine();
			 
			 viewAllfarmerAll();
						
			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getProductLine(){
		ArrayList data1=new ArrayList();
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String value  = valueField.getValue();
		String name = nameField.getValue();
		//String brand = brandField.getValue();
		
		String query2="";
		if(value !=null && !value.isBlank() && !value.equals("null")) {
			
			query2 = query2+" and lower(mp.value) like '%"+value.toLowerCase()+"%'";
		}
		//System.out.println(name.isBlank()+" l: "+name.length());
		if(name !=null && !name.isBlank() && !name.equals("null")) {
			
			query2 = query2+" and lower(mp.name) like '%"+name.toLowerCase()+"%'";
		}

		if(M_Product_Category_ID>0) {
			
			query2 = query2+" and mp.M_Product_Category_ID = "+M_Product_Category_ID+" ";
		}
		
		String sql = ""
					+" select max(mp.M_Product_ID), coalesce(sum(qtyonhand),0),"
					+ " coalesce(max(storage.M_AttributeSetInstance_ID),0) "
					+ " from M_Product mp "
					+ " left join M_StorageonHand storage on (mp.M_Product_ID = storage.M_Product_ID"
					+ "  and storage.M_locator_ID = "+m_M_Locator_ID+" ) "
					+ " where mp.isActive='Y'   and mp.producttype ='I' " +
						" and mp.ad_client_id=" +AD_Client_ID
						+ query2
						+" group by mp.M_Product_ID,storage.M_AttributeSetInstance_ID   "
					+ "   order by mp.value ";

		try {
				
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
					Vector line = new Vector();
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
					line.add(rs.getInt(3));
					data1.add(line);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		//}
		
		return data1;
	}
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();

		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

					
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09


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

		row1.appendCellChild(valueLabel,1);
		row1.appendCellChild(valueField,2);
		valueField.addEventListener(Events.ON_CHANGE, this);
		
		row1.appendCellChild(nameLabel,1);
		row1.appendCellChild(nameField,2);
		nameField.addEventListener(Events.ON_CHANGE, this);
				
		if (ThemeManager.isUseFontIconForImage())
				bQuery.setIconSclass("z-icon-Refresh");
			else
				bQuery.setImage(ThemeManager.getThemeResource("images/Refresh16.png"));
		bQuery.setTooltiptext(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Refresh")));
		bQuery.addEventListener(Events.ON_CLICK, this);
		//row1.appendCellChild(bQuery,9);
		row1.appendCellChild(bQuery,2);
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		tobeshipList.clear();
		attributeSetList.clear();
		moveLineLabelList.clear();
		productList.clear();
		
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("BP Info");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("BP Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:60%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:85%; position:absolute; right:2%;overflow:auto");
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
		tobeshipList.clear();
		attributeSetList.clear();
		moveLineLabelList.clear();
		productList.clear();
		
		Caption title2 = new Caption("BP Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		//grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:90%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Search Key");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Last Closed Batch");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("New Batch");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Shed Size");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
					
	}
	int last_batch_ID=0;
	private void addOrderLineDetail (int sl,int   bp_ID)
	{
		MBPartner bp = new MBPartner(Env.getCtx(), bp_ID, get_TrxName());
				
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productColRow.appendChild(cb);
		
		String aa="";
		
		aa=String.valueOf(bp.getValue());
        Label t=new Label(aa);
        productColRow.appendCellChild(t,1);
		
        aa=String.valueOf(bp.getName());
        t=new Label(aa);
        productColRow.appendCellChild(t,2);
        
        int lastBatch_ID =  getlastclosedbatch(bp_ID);
		X_M_Batch prevBatch = new X_M_Batch(Env.getCtx(), lastBatch_ID, null);
		aa=""+prevBatch.getValue();
        t=new Label(aa);
        productColRow.appendCellChild(t,1);
        
        String maxSL = getMaxBatchNo(bp_ID);
		int max_slno=0;
		String batchno="";
		try {
			max_slno=Integer.parseInt(maxSL);
			//batchno= ""+max_slno;
		}
		catch(Exception e) {
			max_slno=0;
			//batchno= ""+max_slno;
		}
		
		System.out.println("===Max Parent Batch Code : "+maxSL);
		int next_slNo=max_slno+1;
		batchno= ""+next_slNo;
		
		String batchvalue= "";
		String pre_zero="";
		if(batchno.length() ==1) {					
			
			for(int j=0;j<(2-batchno.length());j++) {
				pre_zero="0"+pre_zero;
			}
		}
		batchvalue = bp.getValue()+"-"+pre_zero+next_slNo;
		
		aa= ""+batchvalue;
	    t=new Label(aa);
	    productColRow.appendCellChild(t,1);
        
        aa= ""+getSizeofFarmerShed(bp_ID);
        t=new Label(aa);
        productColRow.appendCellChild(t,1);
        
		
		Vector line=new Vector();
		line.add(bp_ID);
		line.add(lastBatch_ID);
		line.add(AD_Org_ID);
	    invList.add(line);

	}	//	addDisplay
	
	private int getlastclosedbatch(int bp_ID) {
		last_batch_ID=0;
		int batchID=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		/*
		 * sql.append(" select max(batch.M_Batch_ID)" + " from  M_Batch batch" +
		 * " where batch.C_Bpartner_ID = " +bp_ID + " and batch.AD_Org_ID = "+AD_Org_ID
		 * //+" and isClosed ='Y' " //+ " order by batch.C_Bpartner_ID " );
		 */
		
		sql.append( "SELECT M_Batch_ID "
				//+ "max(value) "
				+ " FROM  M_Batch "
				+ " where C_BPartner_ID = "+bp_ID
				+ " and (split_part(value,'-',2)::int) = (SELECT max(split_part(value,'-',2)::int) "
							+ " FROM  M_Batch "
							+ " where C_BPartner_ID = "+bp_ID+") "
				);
		
		System.out.println("getfarmer  sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				batchID = rs.getInt(1)	;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return batchID;	
	
	}

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	HashMap lineMap=new HashMap();
	
	ArrayList m_productList =new ArrayList();
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);			
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		else if (source == valueField)
		{
			viewAllfarmer();
			enableOK();
		}
		else if (source == nameField)
		{
			viewAllfarmer();
			enableOK();
		}		
		else if (source==bQuery) {
			
			viewAllfarmerAll();	
			enableOK();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			payment_isCheck();
//			dispose();			
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}
	private ArrayList getAllEmptyFarmerListAll(int aD_Org_ID) {
		valueField.setValue("");
		nameField.setValue("");
		M_Product_Category_ID=0;
		ProCategoryField.setValue(null);
		
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";
		
		String query2 ="";
		if(bplist !=null && !bplist.isBlank() && !bplist.equals("null")) {
			
			query2 = query2+" and lbp.C_Bpartner_ID not in ("+bplist+") ";
		}

		sql = new StringBuffer("");
		/*
		sql.append(" select distinct batch.C_Bpartner_ID" + 
				" from  M_Batch batch" + 
				" where batch.C_Bpartner_ID not in" + 
					"( select C_Bpartner_ID " + 
					"  from m_batch where isClosed='N' " + 
					")"
				+ " and batch.AD_Org_ID = "+aD_Org_ID+query2
				+ " order by batch.C_Bpartner_ID "
				);
				*/
		sql.append(" select distinct lbp.C_Bpartner_ID, bp.value " + 
				" from  t_cbfline l "
				+ " join t_cbflinebp lbp on(lbp.t_cbfline_ID= l.t_cbfline_ID)  "
				+ " join c_bpartner bp on(lbp.C_Bpartner_ID = bp.C_Bpartner_ID)  " + 
				" where lbp.C_Bpartner_ID not in" + 
					"( select distinct C_Bpartner_ID " + 
					"  from m_batch where isClosed='N' " + 
					")"
				+ " and l.AD_Org_ID = "+aD_Org_ID+query2
				+ " order by bp.value "
				);
		System.out.println("getfarmer  sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				data.add(rs.getInt(1));				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;	
		
	}

	private ArrayList getProductLineAll() {

		ArrayList data1=new ArrayList();
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		valueField.setValue("");
		nameField.setValue("");
	//	brandField.setValue("");
		M_Product_Category_ID=0;
		ProCategoryField.setValue(null);
		
		String sql = ""
				+" select max(mp.M_Product_ID), coalesce(sum(qtyonhand),0),"
				+ " coalesce(max(storage.M_AttributeSetInstance_ID),0) "
				+ " from M_Product mp "
				+ " left join M_StorageonHand storage on (mp.M_Product_ID = storage.M_Product_ID"
				+ "  and storage.M_locator_ID = "+m_M_Locator_ID+" ) "
				+ " where mp.isActive='Y' and mp.producttype ='I' " +
					" and mp.ad_client_id=" +AD_Client_ID
					+" group by mp.M_Product_ID,storage.M_AttributeSetInstance_ID   "
				+ "   order by mp.value ";

	try {
			
		PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
		ResultSet rs = pstmt.executeQuery();
		while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				line.add(rs.getInt(3));
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	//}
		
		return data1;
	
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
	
    ArrayList dataList2=new ArrayList();
    
    HashMap dataList=new HashMap();
    
    HashMap <String,ArrayList> attributeSetList=new HashMap<String,ArrayList>();
    
    HashMap <Integer,ArrayList> prevattribute=new HashMap<Integer,ArrayList>();
    ArrayList tobeshipList=new ArrayList();

	private void payment_isCheck(){
				
		dataList2.clear();
				
		for(int i=0; i<invList.size(); i++) {
			if(isSelectionSelected(m_selectionList.get(i))){
				Vector line = (Vector) invList.get(i);
				dataList2.add(line);
			}
		}
		dispose();
	}

	private BigDecimal getavailableQty(int m_pro_ID,int warehouse_ID){

		StringBuffer sql = new StringBuffer("");
		
		BigDecimal qty=Env.ZERO;
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable FROM M_Storageonhand s, M_Locator ml " +
				" WHERE s.M_Product_ID =" +m_pro_ID +
				" AND s.m_locator_id=ml.M_Locator_ID "+
				" AND ml.M_Warehouse_ID = "+warehouse_ID+
				"");

		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
	private void cmd_selection (Object source)
	{
	
		//log.log(Level.SEVERE, "not found - " + source);
		if(m_selectionList.contains(source)) {
			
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
			
		}
		
		
		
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

		
		else if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();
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
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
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
	//public ArrayList getList(){
		//return dataList; //lineMap;
	//}
	/*public HashMap getList(){
		return lineMap; //lineMap;
	}*/
	public HashMap getAttributeSetList(){
		return attributeSetList; //lineMap;
	}
	
	public ArrayList getList(){
		return dataList2; //lineMap;
	}
	//[[[[==================================
	int M_Product_ID=0;
	public int getProduct() {
		return M_Product_ID;
	}
	private BigDecimal getRate(int M_Product_ID, int AD_Org_ID) {

		BigDecimal rate= Env.ZERO;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";

		/*String sql =  "select pricestd from M_ProductPrice " +
				" Where AD_Client_ID = " +AD_Client_ID+
				//" AND  AD_Org_ID = "+AD_Org_ID +
				" AND M_Product_ID = "+M_Product_ID
				+" AND M_ProductPrice_ID = "+m_priceList_ID ;*/
				
		String sql = " select pr.pricestd\n" + 
				"from 	M_ProductPrice  pr\n" + 
				"	Join M_PriceList_Version prv on (prv.M_PriceList_Version_ID = pr.M_PriceList_Version_ID)\n" + 
				"Where 	pr.AD_Client_ID = " +AD_Client_ID+ "\n" + 
				"	AND pr.M_Product_ID = "+M_Product_ID+" \n" + 
				"	AND prv.M_PriceList_ID = "+M_PriceList_ID;

		log.fine("rateSql=" + sql.toString());
		Boolean conf=false;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				rate = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return rate;
	}
	/**
	 * 	Get Array of getCategory
	 *	@return Category
	 */
	private KeyNamePair[] getCategory()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
			+"SELECT m_product_category_id,Name  FROM  m_product_category  " +
			"WHERE  ad_client_id="+AD_Client_ID
			+" ORDER BY Name";
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Product_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	private ArrayList getAllEmptyFarmerList(int org_ID) {

		String value  = valueField.getValue();
		String name = nameField.getValue();
		//String brand = brandField.getValue();
		
		String query2="";
		if(value !=null && !value.isBlank() && !value.equals("null")) {
			
			query2 = query2+" and lower(bp.value) like '%"+value.toLowerCase()+"%'";
		}
		//System.out.println(name.isBlank()+" l: "+name.length());
		if(name !=null && !name.isBlank() && !name.equals("null")) {
			
			query2 = query2+" and lower(bp.name) like '%"+name.toLowerCase()+"%'";
		}
		
		if(bplist !=null && !bplist.isBlank() && !bplist.equals("null")) {
			
			query2 = query2+" and lbp.C_Bpartner_ID not in ("+bplist+") ";
		}
		
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" select distinct lbp.C_Bpartner_ID,   bp.value " + 
				" from  t_cbfline l "
				+ " join t_cbflinebp lbp on(lbp.t_cbfline_ID= l.t_cbfline_ID)  "
				+ " join c_bpartner bp on(lbp.C_Bpartner_ID = bp.C_Bpartner_ID)  " + 
				" where lbp.C_Bpartner_ID not in" + 
					"( select distinct C_Bpartner_ID " + 
					"  from m_batch where isClosed='N' " + 
					")"
				+ " and l.AD_Org_ID = "+org_ID
				+query2
				+ " order by bp.value "
				);
		System.out.println("getfarmer  sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				data.add(rs.getInt(1));				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;	
	}
	
	private BigDecimal getSizeofFarmerShed(int bp_ID) {

		BigDecimal size = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		sql = new StringBuffer("");
		sql.append(" select coalesce(sum(farmsize), 0) " + 
				" from  t_cbf_shed batch" + 
				" where batch.C_Bpartner_ID = " +bp_ID 
				);
		
		System.out.println("getfarmer  sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			int count = 0;
			while (rs.next()) {
				size = rs.getBigDecimal(1);	
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return size;	
	
	}
	
	private String getMaxBatchNo(int bp_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String max_value="";

		sql.append( "SELECT max(split_part(value, '-',2)::int) "
				+ " FROM  M_Batch "
				+ " where C_BPartner_ID = "+bp_ID
				);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				max_value=rs.getString(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return max_value;
	}
	
	
	private void viewAllfarmer() {
		
		 addOrderLine();
		 ArrayList billInv_List=getAllEmptyFarmerList(AD_Org_ID);
		 for(int i=0;i<billInv_List.size();i++){
			 Integer C_BPartner_ID = Integer.valueOf(billInv_List.get(i)+"").intValue();
			 addOrderLineDetail(i+1,C_BPartner_ID);
			 //System.out.println("Done "+i+ " "+new Timestamp(System.currentTimeMillis()));
		 }
		
	}
	

	private void viewAllfarmerAll() {
		
		 addOrderLine();
		 ArrayList billInv_List=getAllEmptyFarmerListAll(AD_Org_ID);
		 for(int i=0;i<billInv_List.size();i++){
			 Integer C_BPartner_ID = Integer.valueOf(billInv_List.get(i)+"").intValue();
			 addOrderLineDetail(i+1,C_BPartner_ID);
			 //System.out.println("Done "+i+ " "+new Timestamp(System.currentTimeMillis()));
		 }
		
	}
}
