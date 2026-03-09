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

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.model.X_T_Bill_MR;
import org.compiere.model.X_T_Unproductive;
//import org.compiere.model.X_T_ChangeBatch;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;

import org.sysnova.webui.factory.ChangeCharge;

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
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;

//Created by Shanzida
public class WUnproductiveInvoiceEntryForm extends ChangeCharge implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WUnproductiveInvoiceEntryForm.class);
	
	private ArrayList m_selectionList = new ArrayList();
	ArrayList productList =new ArrayList();
	ArrayList m_SoldQtyList =new ArrayList();
	ArrayList m_SoldBirdList =new ArrayList();
	ArrayList m_SoldAmtList =new ArrayList();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private ArrayList challanList = new ArrayList();

	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	String trxName = "WUnproductiveInvoiceEntryForm"; 
	private int AD_Org_ID = 0;
	private int C_BPartner_ID = 0;
	boolean isEmployee = false;
	private int C_Charge_ID=0;
	int AD_User_ID = 0;

	private String info = "";
	private String global_Info="";


	
	//====================== Groupbox And Panel ======================
	
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();
	private Groupbox grpIssuePanel = new Groupbox();
	private Groupbox grpReceivePanel = new Groupbox();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;

	//============================ Header Part PO Info============================
	private Label pOrgLabel = new Label("Organization");
	private Label pOrgField = new Label();
	
	private Label wareHouseLabel = new Label("Warehouse");
	private Listbox wareHouseField = new Listbox();
	int M_WareHouse_ID=0;
	
	private Label locatorLabel = new Label("Location");
	private Listbox locatorField = new Listbox();
	
	private Label activityLabel = new Label("Activity");
	private Listbox acitivityField = new Listbox();
	int M_Locator_ID=0;
	int LocatorID=0;
	int C_Activity_ID=0;
	
	private Label dateLabel = new Label("Sales Date");
	private WDateEditor dateField = new WDateEditor();
	
	private Label BPartnerLabel = new Label("Business Partner");
	//private Listbox BPartnerField = new Listbox();
	
	

	private Label productLabel = new Label("Product");
	private Textbox productField= new Textbox();
	int M_Product_ID=0;
	
	private Label RemarksLabel = new Label("Description");
	private Textbox RemarksField= new Textbox();
	
	
	private Label confirmLabel = new Label("Confirm");
	private Checkbox confirmField = new Checkbox();

	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	int M_PriceList_ID = 0;
	int supplierChallanCheck_ID = 0;
	int vatCheck_ID = 0;
	int taxCheck_ID = 0;
	int ad_warehouse_id=0;
	String BatchNo="";
	Timestamp ExpiryDate =null;
	

	int orgID = 0;
	//private WSearchEditor productSearch=null;
	private WSearchEditor bpartnerSearch = null;
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox existgrpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	Panel parameterPanel = new Panel();
	
	private ArrayList m_deleteList = new ArrayList();
	ArrayList saveList = new ArrayList();
	
	
	Grid existproductLayout = new Grid();
	Rows existproductRows = existproductLayout.newRows();
	Row existproductColRow=null;
	Panel existListPanel = new Panel();
	Row existproductRow=null;
	String versionNo="versionNo 3.0 @RiFatHim";
	boolean hasDateMap1=false;
	boolean hasDateMap2=false;
	
	
	private Groupbox BtnGroupbox = new Groupbox();
	Button attachmentBtn=null;
	Button okBtn =null;

	public WUnproductiveInvoiceEntryForm() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		int StatusID =getStatusID();
		/*AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		if(AD_Org_ID == 0) {
			String sms="Dont Login with * Organization"; 
			FDialog.warn(m_WindowNo,sms, "Error");
			return ;	
		}*/
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			createSelectionPanel();
			createMainPanel();
			//addLines();
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}


	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception
	 *             if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		//dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));	//setValue(new Timestamp(System.currentTimeMillis())); //Env.getContextAsDate(Env.getCtx(), "#Date")
		//AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		
		//M_Product
		/*AD_Column_ID = 1402;       
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		productSearch.addValueChangeListener(this);*/
		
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
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);

		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("WareHouse");

		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		row1.appendCellChild(orgLabel,2);
		row1.appendCellChild(orgField.getComponent(),6);

		
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setWidth("98%");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,2);
		row1.appendCellChild(wareHouseField,6);
		//wareHouseField.addActionListener(this);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		locatorField.setWidth("98%");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,2);
		row1.appendCellChild(locatorField,6);
		//locatorField.addActionListener(this); 
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel,2);
		row1.appendCellChild(dateField.getComponent(),6);
		
		//
		
		row1.appendCellChild(BPartnerLabel,2);
		row1.appendCellChild(bpartnerSearch.getComponent(),6);
		bpartnerSearch.addValueChangeListener(this);
		
		
		KeyNamePair[] ActivityKeyNamePair = getActivity("0");
		acitivityField.setRows(1);
		acitivityField.setMold("select");
		acitivityField.setName("selectionacitivity");
		acitivityField.setWidth("98%");
		for (int i = 0; i < ActivityKeyNamePair.length; i++)
		{
			acitivityField.appendItem(ActivityKeyNamePair[i].getName(), ActivityKeyNamePair[i]);
		}

		row1.appendCellChild(activityLabel,2);
		row1.appendCellChild(acitivityField,4);
		acitivityField.addEventListener(Events.ON_SELECT, this);
		
		
		
		row1 = rows.newRow();
		
		row1.appendCellChild(RemarksLabel,2);
		RemarksField.setMultiline(true);
		RemarksField.setWidth("98%");
		row1.appendCellChild(RemarksField,22);
		
		
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//confirmPanel.setEnabled("Ok", true);
	}	
	
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); 
		
		String sql = " Select M_Locator_ID,value from M_Locator "
				+ " where isActive='Y' AND "
				+ " M_Warehouse_ID = "+wareHouseId
				+ " and AD_Org_ID="+AD_Org_ID
				+ " order by value";
		
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getActivity(String wareHouseId)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx()); 
		
		String sql = " select c_activity_ID,Name from c_activity "
				+ " where isActive='Y' AND "
				+ " (name like 'Cull Bird' OR name like 'Live Broiler')"
				+ " order by Name";
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+" SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";
		
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	private KeyNamePair[] getProduct()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select 	distinct M_Product_ID,value||'-'||name as prodname "
				+ " from M_Product mp "
				+ " Where mp.isActive='Y'"
				+ " and mp.ad_client_id="+AD_Client_ID
				+ " order by prodname ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private int getCharge()
	{
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql.append("select C_Charge_id from C_charge where Ad_client_id=" + AD_Client_ID
				+ " ANd  Name='Unproductive Bird Sales'" + "");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				C_Charge_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return C_Charge_ID;
	}
	

	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */
    private void createMainPanel() {
  		
		form.getChildren().clear();
		//grpSelectionPanel.getChildren().clear();
		//grpSelectProd.getChildren().clear();

		m_selectionList.clear();
		m_SoldQtyList.clear();
		m_SoldBirdList.clear();
		m_SoldAmtList.clear();
		productList.clear();
		
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		//form.appendChild(grpSelectionPanel);
				
		Caption c1=new Caption("Selection");
		//grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("Lines Of the Documents");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grpSelectProd.appendChild(title2);
		grpSelectProd.setStyle("height:60%;width:99%;position:absolute;overflow:auto");
		form.appendChild(grpSelectProd);
		//addProductLines();
		
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				hasDateMap1=false;
				hasDateMap2=false;
				addProductLines();
				//confirmPanel.setEnabled("Ok", true);
			}
			
		}		
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

		
	}
	public void addProductLines()
	{

		
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}
		if (productRows != null) {
			productRows.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}
		
		if(m_deleteList.size() != 0)
		{
			m_deleteList.clear();
		}
		if(saveList.size() != 0)
		{
			saveList.clear();
		}
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		productList.clear();
		m_SoldQtyList.clear();
		m_SoldBirdList.clear();
		m_SoldAmtList.clear();
		m_selectionList.clear();
		
		if(M_WareHouse_ID>0) {
			productList=this.getProductionDataList();
		}
		
		if(productList !=null && productList.size()>0)
		{
		
			productColRow =productRows.newRow();
			productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
	
			Label t=new Label("Select");
			t.setStyle("font-weight:bold");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Locator");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Production Date");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Bird Code");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Bird Name");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,5);
			
			t=new Label("No of Bird Sales Farms");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Bird Total Weight(Kg)");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Already Bird Sold Qty");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Remaining Bird Qty");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Remaining Total Weight(Kg)");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Sold Qty");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Sold Bird Total Weight(Kg)");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			t=new Label("Sold Bird Amount (Total)");
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
	
			grpSelectProd.setVisible(true);
			grpSelectProd.appendChild(EmpListPanel);
			EmpListPanel.appendChild(productLayout);
			EmpListPanel.setVisible(true);
			EmpListPanel.setStyle("height:280px; width:100%; overflow:auto");
			
			
		}	
		for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
			}

	}
	
	/**
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		int Locator_ID =0;
		int product_ID =0;
		String pvalue="";
		String pname="";
		String descr="";
		BigDecimal saleqty=Env.ZERO;
		BigDecimal tweight=Env.ZERO;
		BigDecimal alQty=Env.ZERO;
		
		productRow =productRows.newRow();
		//select 
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);

		Timestamp invDate=(Timestamp)productLine.get(2);
		Locator_ID=(Integer)productLine.get(6);
		product_ID=(Integer)productLine.get(1);
		//bpName=(String)productLine.get(5);
		saleqty=(BigDecimal)productLine.get(4);
		tweight=(BigDecimal)productLine.get(5);
		alQty=(BigDecimal)productLine.get(7);
		BigDecimal soldweight=(BigDecimal)productLine.get(8);
		if(product_ID > 0) {
			MProduct pr=new MProduct(Env.getCtx(),product_ID,null);
			pvalue=pr.getValue();
			pname=pr.getName();
		}


		Label loc = new Label ("");
		productRow.appendCellChild(loc,2);
		loc.setValue(""+Locator_ID);
		if(Locator_ID > 0) {
			MLocator pr=new MLocator(Env.getCtx(),Locator_ID,null);
			loc.setValue(""+pr.getValue());
		}
		
		Label Ex = new Label("");
		productRow.appendCellChild(Ex,2);
		Timestamp expdate=null;
		if(invDate != null){
			expdate=invDate;
			String expdate1=""+expdate;		
			Ex.setValue(""+expdate1.split(" ")[0]);
			
		}
		
		Label prod = new Label ("");
		productRow.appendCellChild(prod,2);
		prod.setValue(""+pvalue);
		
		Label prodn = new Label ("");
		productRow.appendCellChild(prodn,5);
		prodn.setValue(""+pname);
		
		Label labelqty = new Label("");
		productRow.appendCellChild(labelqty,2);
		labelqty.setValue(""+saleqty);
		
		Label labeltweight = new Label("");
		productRow.appendCellChild(labeltweight,2);
		labeltweight.setValue(""+tweight);

		Label label1 = new Label("");
		productRow.appendCellChild(label1,2);
		label1.setValue(""+alQty);
		
		label1 = new Label("");
		productRow.appendCellChild(label1,2);
		label1.setValue(""+saleqty.subtract(alQty));
		
		label1 = new Label("");
		productRow.appendCellChild(label1,2);
		label1.setValue(""+tweight.subtract(soldweight));
		
		WNumberEditor soldQtyField =  new WNumberEditor("soldQty", false, false, true, DisplayType.Amount, "");
		productRow.appendCellChild(soldQtyField.getComponent(),2);
		soldQtyField.setReadWrite(false);
		//soldQtyField.setValue(saleqty.subtract(alQty));
		soldQtyField.setValue(null);
		//soldQtyField.addValueChangeListener(this);
		m_SoldQtyList.add(soldQtyField);
		
		WNumberEditor WeightField =  new WNumberEditor("Weight", false, false, true, DisplayType.Amount, "");
		productRow.appendCellChild(WeightField.getComponent(),2);
		WeightField.setReadWrite(false);
		m_SoldBirdList.add(WeightField);
		//WeightField.addValueChangeListener(this);
		
		WNumberEditor amtField =  new WNumberEditor("amt", false, false, true, DisplayType.Amount, "");
		productRow.appendCellChild(amtField.getComponent(),2);
		amtField.setReadWrite(false);
		m_SoldAmtList.add(amtField);
		
	}	//	addProductLine
	
	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e
	 *            event
	 */
	public void onEvent(Event e) throws Exception {
 		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();
		
		if(orgFieldValue !=null)
		{
			AD_Org_ID=Integer.valueOf( orgFieldValue+"").intValue();
			setOrgID(AD_Org_ID);
		}		
		if (source == wareHouseField)
		{
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorField.removeAllItems();
			M_Locator_ID=0;
			//dispose();
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				M_WareHouse_ID=ad_warehouse_id;
				if(ad_warehouse_id >0)
				{
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouse_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
				addProductLines();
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
				addProductLines();

			}
		}
		else if (source == acitivityField)
		{
			ListItem listitemActivity = acitivityField.getSelectedItem();
			Object activityFieldvalue =null;
			KeyNamePair ActivityFieldKeyNamePair = null;
			if (listitemActivity != null)
			{
				ActivityFieldKeyNamePair = (KeyNamePair)listitemActivity.getValue();
				activityFieldvalue= ActivityFieldKeyNamePair.getKey();
				C_Activity_ID=Integer.valueOf( activityFieldvalue+"").intValue();			

			}
		}
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			
		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else if (source == attachmentBtn)
		{	
					
		}
		else 
		{
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				//createMainPanel();
				//enableOK();
			}
		}
	} // actionPerformed

	
	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		boolean isselect = false;
		try {
			int charge_id=getCharge();
			if (charge_id < 1) {
				info = " C_Charge_ID 'Production Expenses Other' Not Found";
				FDialog.error(m_WindowNo, "Error", info);
				isEntered = false;
				return;
			}
			
			if(AD_Org_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please enter Organization.");
				return;
			}
			
			if(M_WareHouse_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Warehouse.");
				return;	
			}
			
			/*if(M_Locator_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Locator.");
				return;
			}*/
			
			Timestamp expdate=(Timestamp)dateField.getValue();
			if(expdate == null){
					FDialog.error(m_WindowNo, form, "Error", "Please Enter Sales Date.");
					return;
			}
			
			if(C_BPartner_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Business Partner.");
				return;
			}

			if(RemarksField.getValue() == null || RemarksField.getValue() == "" ){
				
				FDialog.error(m_WindowNo, form, "Error", "Description is Mandatory.");
				return;
			}
			if(C_Activity_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Activity is Mandatory. Please Select Activity.");
				return;
			}
			String givenMovementList_msg = "<b><font size=1>Confirm Invoice.</font></b>";
			givenMovementList_msg = givenMovementList_msg
					+ "<br>"
					+ "<table border='1'>"
					+ "<tr>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Locator</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Date</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Bird Code</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Bird Name</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Sales Bird</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Total Weight</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Already Sold Qty</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Sold Qty</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Total Sold Weight</font></td>"
					+ "<td BGCOLOR='#C0C0C0'><font size=1>Total Sold Amount</font></td>"
					+ "</tr>";

			BigDecimal talQty=Env.ZERO;
			BigDecimal totSoldQty=Env.ZERO;
			BigDecimal totSoldBird=Env.ZERO;
			BigDecimal totSoldAmt=Env.ZERO;
			if(m_selectionList !=null && m_selectionList.size() > 0) {
				for(int i=0;i<m_selectionList.size();i++) {
					
					Checkbox cb=(Checkbox)m_selectionList.get(i);
					if (cb.isChecked()){
						isselect=true;
						Vector productLine=(Vector)productList.get(i);

						Timestamp invDate=(Timestamp)productLine.get(2);
						int Locator_ID=(Integer)productLine.get(6);
						int product_ID=(Integer)productLine.get(1);
						BigDecimal saleqty=(BigDecimal)productLine.get(4);
						BigDecimal tweight=(BigDecimal)productLine.get(5);
						BigDecimal alQty=(BigDecimal)productLine.get(7);
						talQty=talQty.add(alQty);
						MProduct prod=new MProduct(Env.getCtx(),product_ID,null);
						MLocator loc=new MLocator(Env.getCtx(),Locator_ID,null);

						WNumberEditor soldQtyBox=(WNumberEditor)m_SoldQtyList.get(i);
						WNumberEditor soldBirdBox=(WNumberEditor)m_SoldBirdList.get(i);
						WNumberEditor soldAmtBox=(WNumberEditor)m_SoldAmtList.get(i);

						BigDecimal SoldQty=Env.ZERO;
						BigDecimal SoldBird=Env.ZERO;
						BigDecimal SoldAmt=Env.ZERO;
						
						if(soldQtyBox.getValue() != null) {
							SoldQty=(BigDecimal)soldQtyBox.getValue();
							BigDecimal SoldQtyInt=SoldQty.setScale(0,BigDecimal.ROUND_FLOOR);

							BigDecimal tSoldQty=SoldQty.subtract(SoldQtyInt);
							
							if(tSoldQty.compareTo(Env.ZERO) != 0) {
								FDialog.error(m_WindowNo, form, "Error","Fraction Value Not Allowed For Sold Qty."
										+ " </br> Locator : "+loc.getValue()
										+" </br> Product : "+prod.getValue()+"-"+prod.getName());
								return;
							}
							
							if(SoldQty.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error","Sold qty must be greater than ZERO."
										+ " </br> Locator : "+loc.getValue()
										+" </br> Product : "+prod.getValue()+"-"+prod.getName());
								return;
							}			
							totSoldQty=totSoldQty.add(SoldQty);
						}
						else {
							FDialog.error(m_WindowNo, form, "Error","Please Enter Sold Qty."
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						
						if(soldBirdBox.getValue() != null) {
							SoldBird=(BigDecimal)soldBirdBox.getValue();
							
							if(SoldBird.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error","Sold weight must be greater than ZERO."
										+ " </br> Locator : "+loc.getValue()
										+" </br> Product : "+prod.getValue()+"-"+prod.getName());
								return;
							}							
						}
						else {
							FDialog.error(m_WindowNo, form, "Error","Please Enter Sold weight."
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						
						if(soldAmtBox.getValue() != null) {
							SoldAmt=(BigDecimal)soldAmtBox.getValue();
							
							if(SoldAmt.compareTo(Env.ZERO) <= 0) {
								FDialog.error(m_WindowNo, form, "Error","Sold amount must be greater than ZERO."
										+ " </br> Locator : "+loc.getValue()
										+" </br> Product : "+prod.getValue()+"-"+prod.getName());
								return;
							}							
						}
						else {
							FDialog.error(m_WindowNo, form, "Error","Please Enter Sold amount."
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						if(SoldQty.compareTo(saleqty.subtract(alQty))==1) {
							FDialog.error(m_WindowNo, form, "Error","Sold should be less than or equal No of Bird Available"
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						totSoldBird=totSoldBird.add(SoldBird);
						totSoldAmt=totSoldAmt.add(SoldAmt);

						givenMovementList_msg = givenMovementList_msg
								+ "<tr>"
								+ "<td ><font size=1>"+loc.getValue()+"</font></td>"
								+ "<td ><font size=1>"+invDate+"</font></td>"
								+ "<td ><font size=1>"+prod.getValue()+"</font></td>"
								+ "<td ><font size=1>"+prod.getName()+"</font></td>"
								+ "<td ><font size=1>"+saleqty+"</font></td>"
								+ "<td ><font size=1>"+tweight+"</font></td>"
								+ "<td ><font size=1>"+alQty+"</font></td>"
								+ "<td ><font size=1>"+SoldQty+"</font></td>"
								+ "<td ><font size=1>"+SoldBird+"</font></td>"
								+ "<td><font size=1>"+SoldAmt+"</font></td>"

								+ "</tr>";
					}
					
				}

			}
			
			if(isselect==false) {
					FDialog.error(m_WindowNo, form, "Error", "Please Select At Least One Line.");
					return;
			}
			givenMovementList_msg = givenMovementList_msg
					+ "<tr BGCOLOR='#48d229'>"
					+ "<td ><font size=1></font></td>"
					+ "<td ><font size=1> </font></td>"
					+ "<td ><font size=1> </font></td>"
					+ "<td ><font size=1> </font></td>"
					+ "<td ><font size=1> </font></td>"
					+ "<td ><font size=3> Total </font></td>"
					+ "<td ><font size=2>"+talQty+"</font></td>"
					+ "<td ><font size=2>"+totSoldQty+"</font></td>"
					+ "<td ><font size=2>"+totSoldBird+"</font></td>"
					+ "<td><font size=2>"+totSoldAmt+"</font></td>"

					+ "</tr>";
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>";
			try {
				FDialog.ask(m_WindowNo, form,"",givenMovementList_msg, new Callback<Boolean>() {
				//FDialog.ask(m_WindowNo,form,"","Do You Want To Save?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									cmd_save();
									isEntered = false;
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
							else{
								isEntered = false;	
								return;
							}
					}
				});
			} 
			catch (Exception e1) {
				
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
			confirmPanel.setEnabled("Ok", true);
		}
	}	
	private int getPriceList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer(" ");
		sql.append(" SELECT M_PriceList_ID,name  FROM  M_PriceList  " +
					" WHERE  isActive='Y' and name like 'KaziFarmsGroupSales' and AD_Client_ID="+AD_Client_ID
					+" ORDER BY M_PriceList_ID" );
		

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				M_PriceList_ID=rs.getInt(1);


			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return M_PriceList_ID;
	}
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source
	 *            JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) 
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				
				Vector productLine=(Vector)productList.get(i);
				WNumberEditor soldQtyBox=(WNumberEditor)m_SoldQtyList.get(i);
				soldQtyBox.setReadWrite(selected);
				WNumberEditor soldBirdBox=(WNumberEditor)m_SoldBirdList.get(i);
				soldBirdBox.setReadWrite(selected);
				WNumberEditor soldAmtBox=(WNumberEditor)m_SoldAmtList.get(i);
				soldAmtBox.setReadWrite(selected);
			}

		}
		//log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source
	 *            CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	String mMovemenDocumentNo = "";

	private void cmd_save() throws Exception {
		
		Boolean isCommit=true;
		Boolean isJournalBatchComplete=true;
		info = "";
		global_Info="";
		int T_Unproductive_ID=0;
		boolean IsSOTrx=true;
		boolean isInvoiceCreated=false;
		String descrip="";
		String descrline="";
		int charge_id=getCharge();
		if (charge_id < 1) {
			info = " C_Charge_ID 'Production Expenses Other' Not Found";
			FDialog.error(m_WindowNo, "Error", info);
			isEntered = false;
			return;
		}
		int C_DocType_ID=getDocumentType();
		int M_PriceList_ID=getPriceList();
		int C_Tax_ID=getTaxLists();
		AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		String invNo="";
		
		
		
		if(AD_Org_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please enter Organization.");
			return;
		}
		
		if(M_WareHouse_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Warehouse.");
			return;	
		}
		
		/*if(M_Locator_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Locator.");
			return;
		}*/
		
		Timestamp edate=(Timestamp)dateField.getValue();
		if(edate == null){
				FDialog.error(m_WindowNo, form, "Error", "Please Enter Sales Date.");
				return;
		}
		
		if(C_BPartner_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Business Partner.");
			return;
		}

		if(RemarksField.getValue() == null || RemarksField.getValue() == "" ){
			FDialog.error(m_WindowNo, form, "Error", "Description is Mandatory.");
			return;
		}
		else {
			descrip=RemarksField.getValue();
		}
		if(C_Activity_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Activity is Mandatory. Please Select Activity.");
			return;
		}
		
		if(m_selectionList !=null && m_selectionList.size() > 0) {
			for(int i=0;i<m_selectionList.size();i++) {
				Checkbox cb=(Checkbox)m_selectionList.get(i);
				if (cb.isChecked()){
					Vector productLine=(Vector)productList.get(i);
					int T_ProductionData_ID=(Integer)productLine.get(0);
					Timestamp invDate=(Timestamp)productLine.get(2);
					int Locator_ID=(Integer)productLine.get(6);
					int product_ID=(Integer)productLine.get(1);
					BigDecimal saleqty=(BigDecimal)productLine.get(4);
					BigDecimal tweight=(BigDecimal)productLine.get(5);
					MProduct prod=new MProduct(Env.getCtx(),product_ID,null);
					MLocator loc=new MLocator(Env.getCtx(),Locator_ID,null);

					WNumberEditor soldQtyBox=(WNumberEditor)m_SoldQtyList.get(i);
					WNumberEditor soldBirdBox=(WNumberEditor)m_SoldBirdList.get(i);
					WNumberEditor soldAmtBox=(WNumberEditor)m_SoldAmtList.get(i);
					
					if(soldQtyBox.getValue() != null) {
						BigDecimal SoldQty=(BigDecimal)soldQtyBox.getValue();
						BigDecimal SoldQtyInt=SoldQty.setScale(0,BigDecimal.ROUND_FLOOR);

						BigDecimal tSoldQty=SoldQty.subtract(SoldQtyInt);
						
						if(tSoldQty.compareTo(Env.ZERO) != 0) {
							FDialog.error(m_WindowNo, form, "Error","Fraction Value Not Allowed For Sold Qty."
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}
						
						if(SoldQty.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error","Sold qty must be greater than ZERO."
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}							
					}
					else {
						FDialog.error(m_WindowNo, form, "Error","Please Enter Sold Qty."
								+ " </br> Locator : "+loc.getValue()
								+" </br> Product : "+prod.getValue()+"-"+prod.getName());
						return;
					}
					
					if(soldBirdBox.getValue() != null) {
						BigDecimal SoldBird=(BigDecimal)soldBirdBox.getValue();
						
						if(SoldBird.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error","Sold weight must be greater than ZERO."
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}							
					}
					else {
						FDialog.error(m_WindowNo, form, "Error","Please Enter Sold weight."
								+ " </br> Locator : "+loc.getValue()
								+" </br> Product : "+prod.getValue()+"-"+prod.getName());
						return;
					}
					
					if(soldAmtBox.getValue() != null) {
						BigDecimal Soldamt=(BigDecimal)soldAmtBox.getValue();
						
						if(Soldamt.compareTo(Env.ZERO) <= 0) {
							FDialog.error(m_WindowNo, form, "Error","Sold amount must be greater than ZERO."
									+ " </br> Locator : "+loc.getValue()
									+" </br> Product : "+prod.getValue()+"-"+prod.getName());
							return;
						}							
					}
					else {
						FDialog.error(m_WindowNo, form, "Error","Please Enter Sold amount."
								+ " </br> Locator : "+loc.getValue()
								+" </br> Product : "+prod.getValue()+"-"+prod.getName());
						return;
					}
				}
				
			}
		}
		
		
		int lineno=10;
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WUnproductiveInvoiceEntryForm"), true);	      	
	      	trx.start();
	      	set_TrxName(trx.getTrxName());
	      	String InvDocNo_str=""; 
	      	if (trx.isActive()) 
			{
	      		if(m_selectionList != null && m_selectionList.size() > 0){
	      			MInvoice inv=new MInvoice(Env.getCtx(), 0, get_TrxName());
		  			inv.setAD_Org_ID(AD_Org_ID);	
		  			inv.setIsSOTrx(IsSOTrx); 
		  			inv.setC_BPartner_ID(C_BPartner_ID);
		  			inv.setDocStatus(inv.DOCSTATUS_Drafted);
		  			inv.setDocAction(inv.DOCACTION_Complete);
		  			inv.setM_PriceList_ID(M_PriceList_ID);
		  			inv.setDateAcct(edate);
		  		    inv.setDateInvoiced(edate);
		  			inv.setC_DocType_ID(C_DocType_ID);
		  			inv.setDescription(descrip);
		  			inv.setC_Activity_ID(C_Activity_ID); 
		  			/*if(AD_User_ID == 0)
						inv.setAD_User_ID(1000000);
					else
						inv.setAD_User_ID(AD_User_ID);*/
		
		  			boolean isSaveInv=inv.save();
		  			int mSInvId=inv.get_ID();
		
		  			if(!isSaveInv)
		  			{
		  				isCommit=false;
		  				info=info+"Sales Invoice not saved";
		  			}
		  			else
		  			{
		  				String sms="";
		  				isInvoiceCreated=true;
		  				mSInvId=inv.get_ID();
		  				InvDocNo_str=inv.getDocumentNo();
		  				sms=InvDocNo_str+" Invoice Id:"+mSInvId;
						invNo=InvDocNo_str;
						
		  			}	

		  			int invlLineNo=10;
		  			BigDecimal totalInvAmt=Env.ZERO;
		  			
	      			for (int i = 0; i < m_selectionList.size() && (isCommit == true); i++)
	      			{
	      				Checkbox cb= (Checkbox)m_selectionList.get(i);
	      				if (!cb.isChecked())
	      					continue;
	      				
	      				Vector productLine=(Vector)productList.get(i);
	      				int T_ProductionData_ID=(Integer)productLine.get(0);
						Timestamp invDate=(Timestamp)productLine.get(2);
						int Locator_ID=(Integer)productLine.get(6);
						int product_ID=(Integer)productLine.get(1);
						BigDecimal saleqty=(BigDecimal)productLine.get(4);
						BigDecimal tweight=(BigDecimal)productLine.get(5);
						MProduct prod=new MProduct(Env.getCtx(),product_ID,null);
						MLocator loc=new MLocator(Env.getCtx(),Locator_ID,null);

						WNumberEditor soldQtyBox=(WNumberEditor)m_SoldQtyList.get(i);
						WNumberEditor soldBirdBox=(WNumberEditor)m_SoldBirdList.get(i);
						WNumberEditor soldAmtBox=(WNumberEditor)m_SoldAmtList.get(i);

						BigDecimal soldQty=(BigDecimal)soldQtyBox.getValue();
						BigDecimal SoldBird=(BigDecimal)soldBirdBox.getValue();
						BigDecimal SoldAmt=(BigDecimal)soldAmtBox.getValue();
						descrline="T_ProductionData_ID: "+T_ProductionData_ID+" Date: "+invDate+" Bird: "+prod.getValue()+"-"
						+prod.getName()+" SalesQty: "+saleqty+" Weight(KG):"+tweight+" SoldQty:"+soldQty+" SoldWeight:"+SoldBird+" SoldAmt:"+SoldAmt;

						X_T_Unproductive Unprod = new X_T_Unproductive(Env.getCtx(),0,get_TrxName());
						Unprod.setC_BPartner_ID(C_BPartner_ID);
						Unprod.setM_Locator_ID(Locator_ID);
						Unprod.setAD_Org_ID(AD_Org_ID);
						Unprod.setM_Warehouse_ID(M_WareHouse_ID);
						Unprod.setT_ProductionData_ID(T_ProductionData_ID);
						Unprod.setM_Product_ID(product_ID);
						Unprod.setSoldQty(soldQty);
						Unprod.setSoldWeight(SoldBird);
						Unprod.setSoldAmt(SoldAmt);
						Unprod.setDate1(edate);
						Unprod.setDescription(descrip);
						
				      	boolean isUnprod=Unprod.save();
						if(!isUnprod)
						{
							isCommit = false;
							info = info+" Unproductive Sales not saved.";			
						}
						

	      				MInvoiceLine mInvoiceLine=new MInvoiceLine(Env.getCtx(),0,get_TrxName());
	      				boolean isSave_InvLine=false;
	      				BigDecimal qty=new BigDecimal(1);
	      				
	      				mInvoiceLine.setC_Invoice_ID(mSInvId);
	      				mInvoiceLine.setAD_Org_ID(AD_Org_ID);
	      				//mInvoiceLine.setM_Product_ID(product_ID);
	      				//mInvoiceLine.setQtyInvoiced(soldQty);// Reza Bhai Request to change Qty with Bird KG not QTY
	      				//mInvoiceLine.setQtyEntered(soldQty);// Reza Bhai Request to change Qty with Bird KG not QTY
	      				mInvoiceLine.setQtyInvoiced(SoldBird);
	      				mInvoiceLine.setQtyEntered(SoldBird);
	      				
	      				mInvoiceLine.setPriceActual(SoldAmt.divide(SoldBird, 3, BigDecimal.ROUND_HALF_UP));
	      				mInvoiceLine.setPriceEntered(SoldAmt.divide(SoldBird, 3, BigDecimal.ROUND_HALF_UP));
	      				mInvoiceLine.setPriceList(SoldAmt.divide(SoldBird, 3, BigDecimal.ROUND_HALF_UP));
	      				mInvoiceLine.setPriceLimit(SoldAmt.divide(SoldBird, 3, BigDecimal.ROUND_HALF_UP));
	      				mInvoiceLine.setLine(invlLineNo);
	      				mInvoiceLine.setC_Charge_ID(charge_id);
	      				mInvoiceLine.setDescription(descrline);
	      				mInvoiceLine.setC_Tax_ID(C_Tax_ID);
	      				mInvoiceLine.setC_UOM_ID(1000000);//Kilogram
	      				isSave_InvLine=mInvoiceLine.save();
	      				
	      				
	      				if(!isSave_InvLine){
  							info=info+"Invoice Line Not Saved : "+descrline;
  	  						isCommit = false;
  						} 			
  						
	      				invlLineNo=invlLineNo+10;


	      			}
	      			/*if(isCommit){
	      				boolean isProcessed=inv.processIt(inv.DOCACTION_Complete);
	      				if(isProcessed == false){
							info=info+"<br><font color=red> @ERROR@ Invoice No : "+invNo+" can not be completed.</font>";
							isCommit=false;
						}
	      			}*/
	      			boolean isProcessed=false;
	      	        try{

	      	        	isProcessed=inv.processIt(inv.DOCACTION_Complete);
	      	            if(isProcessed){
	      	                inv.setDocStatus("CO");
	      	                inv.save();
	      	              info=info+" Invoice Doc No : "+inv.getDocumentNo()+"\n";
	      	            }
	      	            else{
	      	                isCommit=false;
	      	                info=info+" Can not save Invoice. "+inv.getProcessMsg();

	      	            }
	      	        }
	      	        catch (Exception ex) {
	      	            isSave=false;
	      	            isCommit=false;

	      	        } 
				
	      		}

	      		if (isCommit==true) {
	    				trx.commit();
	    				info = info+" Save Successfully.";
	    				FDialog.info(m_WindowNo, form, "Message", info);
	    				clearAll();
	    				//SessionManager.getAppDesktop().closeActiveWindow();
	    			}
				else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info =info+ "<br><font color=red>Error: Transaction has rollbacked.Document Not Saved. Please try again.</font>";
					FDialog.info(m_WindowNo, form, "info", info);
				}
	      		
			}
			
		} catch (Exception e) {
			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		}
		finally 
		{
			if (trx != null)
				trx.close();
			
		}
	}

	private void clearAll(){
		AD_Org_ID=0;
		isEntered = false;
		//private Label pOrgField = new Label();
		M_WareHouse_ID=0;
		M_Product_ID=0;
		M_Locator_ID=0;
		C_BPartner_ID=0;

		RemarksField.setValue(null);
		orgField.setValue(null);
		wareHouseField.setValue(null);
		dateField.setValue(null);
		locatorField.setValue(null);
		bpartnerSearch.setValue(null);
		
		m_selectionList.clear();
		m_SoldQtyList.clear();
		m_SoldBirdList.clear();
		m_SoldAmtList.clear();
		productList.clear();
		challanList.clear();
		grpSelectProd.getChildren().clear();
		
		grpReceivePanel.getChildren().clear();
		grpReceivePanel.setVisible(false);
		grpIssuePanel.setVisible(true);

	
	}
	private int  getTaxLists(){
		
		int C_Tax_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//MDocType dt = new MDocType(Env.getCtx(),c_doctype_id,null);
		String isSalesTax="Y";
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append("Select C_Tax_ID,name,rate from  C_Tax" +
				" where AD_Client_ID=" +AD_Client_ID+
				" AND isActive='Y' AND C_Tax_ID = 1000001"+
				" order by C_Tax_ID");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				C_Tax_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return C_Tax_ID;
	}
	private int  getActivity(){
		
		int C_Activity_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//MDocType dt = new MDocType(Env.getCtx(),c_doctype_id,null);
		String isSalesTax="Y";
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append("select c_activity_ID from c_activity where name like 'Cull Bird'" +
				" and AD_Client_ID=" +AD_Client_ID+
				" order by c_activity_ID");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				C_Activity_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return C_Activity_ID;
	}

	private int getDocumentType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " Select C_DocType_ID from C_DocType where name = 'AR Invoice' and ad_client_id="+AD_Client_ID;
		try {
			/*PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();*/

			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_DocType_ID=rs.getInt(1);
			}
			/*rs.close();
			pstmt.close();*/
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return C_DocType_ID;
	}

	
	public ArrayList getProductionDataList()  
	{
		String period = null;
		boolean check = false;
		ArrayList data=new ArrayList();
		BigDecimal saleqty=Env.ZERO;
		BigDecimal tweight=Env.ZERO;
		BigDecimal alQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String locSql="";
		if(M_Locator_ID>1) {
			locSql=" And pd.M_Locator_ID="+M_Locator_ID;
		}
		sql = new StringBuffer("");
		sql.append(
				"Select * from \n" + 
				"	(SELECT  pd.T_productiondata_id,COALESCE(pd.m_product000_id,pd.m_product_ID),t_date,pd.value bird_code" + 
				"    , (coalesce(pd.saleqty,0)) saleqty,(coalesce(convertedmeatqty,0)) convertedmeatqty,pd.M_Locator_ID" + 
				"    , coalesce(alreadysoldqty,0) alreadysoldqty" + 
				"    , (coalesce(pd.saleqty,0)-coalesce(alreadysoldqty,0)) qty,coalesce(soldweight,0)" + 
				" from T_productiondata pd,\n" + 
				"    Lateral" + 
				"    (Select sum(coalesce(ue.soldqty,0)) alreadysoldqty, sum(coalesce(ue.soldweight,0)) soldweight from t_unproductive ue\n" + 
				"    where pd.T_productiondata_id=ue.T_productiondata_id) a\n" + 
				" where pd.isprocessed='Y' and coalesce(pd.saleqty,0)<>0 and pd.ad_org_id="+AD_Org_ID+locSql +
			
				" order by  T_productiondata_id) a\n" + 
				"  where (coalesce(qty,0))>0  order by  T_productiondata_id" );

		//log.fine("InvSQL=" + sql.toString());
			try
			{

				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					check = true;
					Vector<Object> line = new Vector<Object>();
				    // T_ProductionData_ID=Integer.parseInt(rs.getString(1));
				    saleqty=rs.getBigDecimal(5);
				    tweight=rs.getBigDecimal(6);
				    alQty=rs.getBigDecimal(8);
					line.add(rs.getInt(1));         
					line.add(rs.getInt(2));     
					line.add(rs.getTimestamp(3));      
					line.add(rs.getString(4));
					line.add(saleqty);      
					line.add(tweight);
					line.add(rs.getInt(7));
					line.add(alQty);
					line.add(rs.getBigDecimal(10));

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
	
	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e
	 *            event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if(((String)name).equals("AD_Org_ID"))
		{	
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
				addProductLines();
					
			}
			KeyNamePair[] keyNamePair1 = getWareHouses(""+AD_Org_ID);
			wareHouseField.removeAllItems();
			ad_warehouse_id=0;
			for (int i = 0; i < keyNamePair1.length; i++)
			{
				wareHouseField.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
			}
			
			KeyNamePair[] keyNamePair = getLocators(""+ad_warehouse_id);
			locatorField.removeAllItems();
			M_Locator_ID=0;
			for (int i = 0; i < keyNamePair.length; i++)
			{
				locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			}
		}
		if(((String)name).equals("C_BPartner_ID"))
		{	
			if(value !="")
			{	
				C_BPartner_ID=Integer.parseInt((""+value));
				//addProductLines();
					
			}
		}

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi
	 *            process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi
	 *            result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		/*Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx,MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}*/
		return isPeriodOpen;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}


	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName
	 *            transaction
	 */
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	public ADForm getForm() {
		return form;
		}
    }