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

/************************************************************************
 * 																		*
 * @work- This form is for creating summary requisition .               *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-06-2018								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;
import java.util.Date;

import org.adempiere.exceptions.DBException;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.LayoutUtils;
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;

//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.Lookup;
import org.compiere.model.MActivity;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.compiere.model.MCharge;
import org.compiere.model.MElementValue;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MProduct;
import org.compiere.model.MRefList;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRole;
import org.compiere.model.MSalesRegion;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.util.ValueNamePair;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.model.MRequisitionLineExt;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Comboitem;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WViewEditRequisition extends Window implements EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	 
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WViewEditRequisition.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[]  BPList;
	Row LeaveColRow=null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	Panel assignedEmpListPanel = new Panel();
	
	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow=null;
	
	private ArrayList m_selectionList = new ArrayList();

	ArrayList m_reqUOMList = new ArrayList();
	ArrayList m_reqProdList = new ArrayList();
	ArrayList m_reqQtyList = new ArrayList();
	ArrayList m_reqChargeList = new ArrayList();

	private String info="";

	Trx trx = null;

	Label dateDocLabel=new Label("Document Date");
	private WDateEditor dateDocField = new WDateEditor("dateDoc", true, false, true,null);
	
	Label dateRequiredLabel=new Label("Date Required");
	private WDateEditor dateRequiredField =new WDateEditor("dateRequired", true, false, true,null);
	
	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");
	
	private Label wareHouseLabel = new Label("Warehouse");
	private Listbox wareHouseField = new Listbox();

	private Label typeLabel = new Label("Document Type");
	private Listbox docTypeField =  new Listbox();
	int c_doctype_id = 0;
	
	private Label uomLabel = new Label("UOM");
	private Label uomField =  new Label();
	int C_UOM_ID=0;
	
	
	private Label prodLabel = new Label("Product");
//	private WSearchEditor productSearch = null;
	int M_Product_ID=0;
	
	private Label priceListLabel = new Label("Price List");
	private Listbox priceListField =  new Listbox();
	int M_PriceList_ID=0;

//	private Label qtyLabel = new Label("Requisition Qty");
//	private WNumberEditor qtyField =  new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	
	private Textbox descriptn = new Textbox();
	private Label Desc = new Label("Description");
	
	private Textbox copyReqField = new Textbox();
	private Label copyReqLabel = new Label("Copy From Req");
	
	private int AD_Org_ID=0;
	int m_Warehouse_ID=0;
	int m_priceList_ID=0;
	
	//================== Added by Shusmita on 20-10-2019 ================
	
	
	private Label priorityLabel = new Label("Priority");
	private Listbox priorityField =  new Listbox();
	int priority_ID=0;
	
	//================ End by Shusmita ==============
	
	//=====================Added by ayesha
	private Label EnteredAmt = new Label();
	private WNumberEditor productEnteredAmt = new WNumberEditor();
	ArrayList m_rateList = new ArrayList();
	
	private Label total = new Label("Total Amount");
	private Label totField = new Label();
	
	//----end 
	
	//===Added by Shusmita on 2021-02-08====
	private Label functionLabel = new Label("Function");
	private Listbox functionField =  new Listbox();
	int function_ID=0;
	
	private Label locationLabel = new Label("Location");
	private Listbox locationField =  new Listbox();
	int location_ID=0;
	
	private Label priceLabel = new Label("Price");
	private Label priceField = new Label("");
	
	DecimalFormat df = new DecimalFormat("#,###.00");
	private Button addProductbtn = new Button("Select Product");
	
	//ArrayList m_rateList = new ArrayList();
	ArrayList m_ratetotalList = new ArrayList();
	
	int record_ID=0;
	
	 private Label loginUserLabel = new Label("Name of Requester");
	 private Label loginUserNameLabel = new Label("");
	 
	 private Label loginUserPINLabel = new Label("Requester PIN Number");
	 private Label loginUserPINField = new Label("");
	 
	 private Label loginUserMBLabel = new Label("Mobile No. of Requester");
	 private Label loginUserMBField = new Label("");
	 
	 
	// int loginUser_ID=0;
	 
	//private WTableDirEditor productSearch = null;
	 private WSearchEditor productSearch = null;
	
	private Label AmountLabel = new Label("Amount");
	private WNumberEditor AmountField = new WNumberEditor("Amount", false, false, true, DisplayType.Amount, "");

	private Label AmountLabel1 = new Label("Amount");
	private WNumberEditor AmountField1 = new WNumberEditor("Amount1", false, false, true, DisplayType.Amount, "");

	private Label stpriceLabel1 = new Label("Rate");
	private WNumberEditor stpriceField1 = new WNumberEditor("priceField1", false, false, true, DisplayType.Amount, "");
	BigDecimal stprice1 = new BigDecimal(0.0);
	
	private Label qtyLabel1 = new Label("Needed Quantity");
	private WNumberEditor qtyField1 = new WNumberEditor("qtyField1", false, false, true, DisplayType.Quantity, "");
	
	private Label stpriceLabel = new Label("Rate");
	private WNumberEditor stpriceField = new WNumberEditor("priceField", false, false, true, DisplayType.Amount, "");
	BigDecimal stprice = new BigDecimal(0.0);

	private Label qtyLabel = new Label("Qty");
	private WNumberEditor qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");

	private Label avlQtyLabel = new Label("Available Qty");
	private Label avlQtyField =  new Label();
	
	Label activityLabel1=new Label("Segment");
	private Listbox activityField1 = new Listbox();
	int HR_Employee_Function_ID=0;
	
	Label activityLabel2=new Label("Activity");
	private Listbox activityField2 = new Listbox();
	int C_Activity2_ID=0;
	
	Label dateRequiredLabel1=new Label("Date Required (Line)");
	private WDateEditor dateRequiredField1 =new WDateEditor("dateRequired1", true, false, true,null);
	
	private Textbox descriptnline = new Textbox();
	private Label Descline = new Label("Remarks");
	
	private int C_Charge_ID = 0;
	private Label chargeLabel = new Label("Charge");
	WTableDirEditor chargeField = null;
	
	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();
	
	private Label checkClbl = new Label("Charge");
	private Checkbox isCharge = new Checkbox();
		
	ArrayList m_descriptionList = new ArrayList();	
	ArrayList m_segmentList = new ArrayList();
	ArrayList functionList = new ArrayList();
	ArrayList daterequiredList = new ArrayList();
	ArrayList totalAmountList = new ArrayList();
	
	ArrayList savelist = new ArrayList();
	
	private Label TotalLabel = new Label("Total");
	private Label TotalrateField = new Label();
	private Label TotalQtyField = new Label();
	private Label TotalAmtField = new Label();
	

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalrate = Env.ZERO;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalQty = Env.ZERO;
	//=======
	private MAttachment m_attachment = null;
	ArrayList attachmentlist = new ArrayList();
	private Button bFile = new Button();
	
	private Label SectorLabel = new Label("Sector From"); //supplier
	private Listbox SectorField = new Listbox();
	int T_Sector_ID=0;
	
	private Label SectorToLabel = new Label("Sector To"); //supplier
	private Listbox SectorToField = new Listbox();
	int T_SectorTo_ID=0;
	
	private Label wareHousetoLabel = new Label("Warehouse To");
	private Listbox wareHousetoField = new Listbox();
	int m_warehouseTo_ID=0;
	
	private Label locatortoLabel = new Label("Locator To");
	private Listbox locatortoField = new Listbox();
	int m_LocatorTo_ID=0;
	
	private Label SectorLeadLabel = new Label("Sector Lead");
	private Listbox SectorLeadField = new Listbox();
	int SuperVisor_ID =0;
	
	private Label BPartnerLabel = new Label("Donor");
	private Listbox BPartnerField = new Listbox();
	int m_C_BPartner_ID=0;
	
	private Label ChallanNoLabel = new Label("Challan No./ PO No.");
	private Textbox ChallanNoField = new Textbox();
	
	private Label deliverSchedline = new Label("Delivery Schedule");
	private Textbox deliverSchedfield = new Textbox();
	ArrayList deliverSchedList = new ArrayList();
	
	private int	m_WindowNo;
	int M_Requisition_ID=0;
	//MInventory inventory = null;
	
	//MInventory alterinventory = null;
	//int alterM_Requisition_ID=0;
	
	MRequisition requisition = null;
	
	private ArrayList existingm_selectionList = new ArrayList();
	
	private ArrayList invIDList = new ArrayList();
	ArrayList prev_reqQtyList = new ArrayList();
	
	private Textbox commentBox = new Textbox();
	private Label commentlbl = new Label("Comment");
	
	KeyNamePair[] EmployeeFunctionKeyNamePair = null;
	KeyNamePair[] CostCenterKeyNamePair = null;
	int HR_Employee_FunctionLine_ID=0;
	
	public WViewEditRequisition(int window_no,int inv_ID,Vector lMap)
	{
		m_WindowNo=window_no;
		M_Requisition_ID=inv_ID;
		requisition = new MRequisition(Env.getCtx(), M_Requisition_ID, null);
		initForm();
		this.setHeight("95%");
		this.setWidth("95%");

		AEnv.showWindow(this);
	}
	public void initForm()
	{
	
		// TODO Auto-generated method stub
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			this.appendChild(grpSelectionPanel);
			grpSelectionPanel.setStyle("height:29%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;
			
			grpProductPanel.setStyle("height:15%;width:100%; left:0%; top:32%; overflow:auto; position:absolute;"); // background:#FAF0E6;
			///////this.appendChild(grpProductPanel);
			
			Caption caption = new Caption("Requisition Line"); //List
			grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			//grpSelectProd.setStyle("height:43%;overflow:auto;top:40%;position:absolute;width:100%");
		//	grpSelectProd.setStyle("height: 43%;overflow:auto;top:47%;position:absolute;width:100%");
			grpSelectProd.setStyle("height: 60%;overflow:auto;top:29%;position:absolute;width:100%");
			this.appendChild(grpSelectProd);
			
			grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:99%;top:90%;");
			//this.appendChild(grpTotal);

			confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
			this.appendChild(confirmPanel);
			this.setBorder("normal");
			
			viewExistingRecord();
			
		
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}

	private void viewExistingRecord() {
		invIDList.clear();
		prev_reqQtyList.clear();
		
		savelist.clear();
		
		int reqLine_ID=0;
		
		StringBuffer sql1 = new StringBuffer("");
		sql1.append("select M_RequisitionLine_ID from M_RequisitionLine " +
				" Where isActive='Y' and M_Requisition_ID= " +M_Requisition_ID
				  );

		log.fine("InvSQL=" + sql1.toString());

		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				reqLine_ID=rs.getInt(1);
					
				if(m_reqProdList.contains(M_Product_ID)){
					//FDialog.error(m_WindowNo, this, "Error", "Entered Product Already Exist.");
					continue;
				}
				if(m_selectionList != null && m_selectionList.size() > 0){
					int sl=m_selectionList.size()+1;
					//addDisplay(sl,qty.abs(),M_Product_ID,C_UOM_ID,Env.ZERO,0,0,0);
					addDisplay_req(sl,reqLine_ID);
				}
				else{
					addReqList();
					addDisplay_req(1,reqLine_ID);
				}
				invIDList.add(reqLine_ID);
						
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql1.toString(), ex);
		}
		
	}
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//M_Product
		int AD_Column_ID = 1402;       
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		productSearch.addValueChangeListener(this);
		
		AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		
		//---Added by Ayesha
		///productEnteredAmt = new WNumberEditor("productEtrAmt", false, false, true, DisplayType.Quantity, "");
	//	productEnteredAmt.addValueChangeListener(this);
		//end
		
		/*
		AD_Column_ID = 1957; //1402;
		String ValidationCode  = " M_Product.isActive = 'Y' " ;// and M_Product.producttype in  ('E','S') ";
		MLookup pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID ,
				DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Product_ID", 0  ,
				false, ValidationCode);
		productSearch= new WTableDirEditor("M_Product_ID", true, false, true, pp);
		productSearch.addValueChangeListener(this);
		productSearch.getComponent().addEventListener(Events.ON_CHANGING, this); 
		//productSearch.getComponent().addEventListener(Events.ON_CLICK, this);
		productSearch.getComponent().setAutocomplete(false);
		//productSearch.getComponent().setIconSclass("z-icon-search");
		//productSearch.
		*/
		
		MLookup chargeL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3333, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "C_Charge_ID", 200, false, "");
		chargeField = new WTableDirEditor("C_Charge_ID", true, false, true, chargeL);
		chargeField.addValueChangeListener(this);
					
		EmployeeFunctionKeyNamePair = getEmployeeFunction();
		CostCenterKeyNamePair = getCostCenter();
	}

	private KeyNamePair[] getCostCenter() {
	
		String sql = " Select HR_Employee_FunctionLine_ID, CONCAT(Function, ' _ ', Department) Func_Dept "
				+ " from HR_Employee_FunctionLine "
				+ "  where isactive ='Y'  "
				+ " order by Func_Dept ";

		return DB.getKeyNamePairs(sql,true);
	}
	private KeyNamePair[] getEmployeeFunction() {
		
		String sql = " Select HR_Employee_Function_ID, function "
				+ " from HR_Employee_Function"
				+ "  where isactive ='Y'  "
				+ " order by function ";

		return DB.getKeyNamePairs(sql,true);
	}

	Row prow1 = null;
	Row chargeRow1= null;
	
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("Requisition");
		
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
		//row1.setSpans("1,3,1,1,1,1");
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(),3);
		orgField.setReadWrite(false);
		AD_Org_ID =requisition.getAD_Org_ID();
		orgField.setValue(AD_Org_ID);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		
		MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
		//row1.appendCellChild(orgFieldLabel,2);
				
		KeyNamePair[] docTypeKeyNamePair = getDocType();
		docTypeField.setRows(1);
		docTypeField.setMold("select");
		docTypeField.setName("type");
		for (int i = 0; i < docTypeKeyNamePair.length; i++)
		{
			docTypeField.appendItem(docTypeKeyNamePair[i].getName(), docTypeKeyNamePair[i]);
			//if(docTypeKeyNamePair!=null && docTypeKeyNamePair.length ==2)
			//{	
				if(docTypeKeyNamePair[i].getKey() == requisition.getC_DocType_ID() )
				{
					docTypeField.setSelectedIndex(i);
					c_doctype_id=docTypeKeyNamePair[i].getKey();
				}
			//}
		}
		row1.appendCellChild(typeLabel,1);
		typeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(docTypeField,3);
		docTypeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(docTypeField, "100%");
		docTypeField.setEnabled(false);
				
		//locatorField
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setName("selectionWarehouse");
	//	wareHouseField.setWidth("98%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			//if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length ==2)
			//{	
				if(wareHouseKeyNamePair[i].getKey() !=-1 && wareHouseKeyNamePair[i].getKey() == requisition.getM_Warehouse_ID())
				{
					wareHouseField.setSelectedIndex(i);
					m_Warehouse_ID=wareHouseKeyNamePair[i].getKey();
				}
			///}
		}
		//wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		wareHouseLabel.setStyle("font-weight:bold");
		row1.appendCellChild(wareHouseField,3);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setEnabled(false);
		
		//row1= rows.newRow();	
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");//#E6E6FA

		//row1.appendCellChild(priceListLabel,1);
		priceListLabel.setStyle("font-weight:bold");
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setName("type");
		KeyNamePair[] priceListKeyNamePair = getPriceList();
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setWidth("98%");
		
		for (int i = 0; i < priceListKeyNamePair.length; i++)
		{
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if(priceListKeyNamePair[i].getKey() !=-1 && m_priceList_ID<=0)
			{
				priceListField.setSelectedIndex(i);
				m_priceList_ID=priceListKeyNamePair[i].getKey();
			}
		}
		priceListField.setEnabled(true);
		priceListField.addActionListener(this);
		//row1.appendCellChild(priceListField,2);
		
		//row1.appendCellChild(total,2);
		total.setStyle("font-weight:bold");
		//row1.appendCellChild(totField,2);		
		
		row1= rows.newRow();

		Label t = new Label("Requisition");
		row1.appendCellChild(t,1);
		t.setStyle("font-weight:bold");
		
		t = new Label(""+requisition.getDocumentNo());
		row1.appendCellChild(t,2);
		
		row1.appendCellChild(priorityLabel,1);
		priorityLabel.setStyle("font-weight:bold");
		priorityField.setRows(1);
		priorityField.setMold("select");
		priorityField.setName("type");
		KeyNamePair[] priorityKeyNamePair = getPriorityList();
		priorityField.setRows(1);
		priorityField.setMold("select");
		//priorityField.setWidth("98%");
		ZKUpdateUtil.setWidth(priorityField, "100%");
		for (int i = 0; i < priorityKeyNamePair.length; i++)
		{
			priorityField.appendItem(priorityKeyNamePair[i].getName(), priorityKeyNamePair[i]);
			
			if(priorityKeyNamePair[i].getKey() > 0 ) {
				MRefList list = new MRefList(Env.getCtx(), priorityKeyNamePair[i].getKey(), null);
				//if(list.getName().equals(priorityKeyNamePair[i].getName())) {
				if(list.getValue().equals(requisition.getPriorityRule())) {
					priorityField.setSelectedIndex(i);
				}
			}
		}
		priorityField.setEnabled(false);
		priorityField.addActionListener(this);
		row1.appendCellChild(priorityField,2);
		
		dateDocLabel.setStyle("font-weight: bold"); //;color:#666699
		row1.appendCellChild(dateDocLabel,1);
		//current date
		dateDocField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		dateDocField.setValue(requisition.getDateDoc());		
		row1.appendCellChild(dateDocField.getComponent(),2);
		dateDocField.setReadWrite(false);
		
		//dateDocField.addValueChangeListener(this);
		
		dateRequiredLabel.setStyle("font-weight: bold");
		row1.appendCellChild(dateRequiredLabel,1);
		row1.appendCellChild(dateRequiredField.getComponent(),2);	
		dateRequiredField.addValueChangeListener(this);
		dateRequiredField.setValue(requisition.getDateRequired());	
		dateRequiredField.setReadWrite(false);
		
		row1= rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
					
		MUser usr= null;
		row1.appendCellChild(loginUserLabel,1);
		loginUserLabel.setStyle("font-weight:bold");
		row1.appendCellChild(loginUserNameLabel,2);
		AD_User_ID = requisition.getCreatedBy();
		
		if(AD_User_ID == 0){
			loginUserNameLabel.setValue("System");
		}
		if(AD_User_ID > 0){
			usr=new MUser(Env.getCtx(),AD_User_ID,null);
			loginUserNameLabel.setValue(""+usr.getC_BPartner().getValue()+"_"+usr.getC_BPartner().getName());
		}	
		loginUserLabel.setStyle("font-weight:bold;");
								
		//row1= rows.newRow();			
		
		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold;");
		Desc.setMultiline(true);
		row1.appendCellChild(Desc,1);
		descriptn.setMultiline(true);
		row1.appendCellChild(descriptn,8);
		descriptn.setStyle("width:98%;left:10%");
		descriptn.setValue(requisition.getDescription());
		descriptn.setEnabled(false);
		
		row1= rows.newRow();	
		
		commentlbl.setStyle("font-weight:bold;");
		commentlbl.setMultiline(true);
		row1.appendCellChild(commentlbl,1);
		commentBox.setMultiline(true);
		row1.appendCellChild(commentBox,9);
		commentBox.setStyle("width:98%;left:10%");
		commentBox.setValue(requisition.getHelp());
		//commentBox.setEnabled(false);
		commentBox.setReadonly(true);
		
		//bFile.setLabel("Select File to Attachment");//Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setLabel("Attachment");//Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;height: 30px;color: green");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		//bFile.setUpload(AdempiereWebUI.getUploadSetting());
		//bFile.addEventListener(Events.ON_UPLOAD, this);
		bFile.addEventListener(Events.ON_CLICK, this);
		ZKUpdateUtil.setWidth(bFile, "100%");	
		//ZKUpdateUtil.setHeight(bFile, "100%");	
		row1.appendCellChild(bFile,2);
				
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		prodLabel.setValue("Product");
		prodLabel.setStyle("font-weight:bold");
		//row1.appendCellChild(prodLabel,1);
		//row1.appendCellChild(productSearch.getComponent(),4);
		addProductbtn.setImage(ThemeManager.getThemeResource("images/Product16.png"));
 		addProductbtn.setVisible(true); 
 		addProductbtn.setEnabled(true);
 		addProductbtn.addEventListener(Events.ON_CLICK, this);
 		addProductbtn.setWidth("180px");
 		addProductbtn.setStyle("color: blue ;font-weight:bold");
 		//row1.appendCellChild(addProductbtn,4);
		
 		
		//row1.appendCellChild(uomLabel,1);
		//uomLabel.setStyle("font-weight:bold");

		//row1.appendCellChild(uomField,2);
		/*KeyNamePair[] uomPair = getUOM(0);
		uomField.setRows(1);
		uomField.setMold("select");
		uomField.setName("uomField");
		uomField.setWidth("150px");
		for (int i = 0; i < uomPair.length; i++)
		{
			uomField.appendItem(uomPair[i].getName(), uomPair[i]);
		}
		uomField.setEnabled(false);
		uomField.addActionListener(this);*/
		//row1.appendCellChild(uomField,1);
		
		//Added by ayesha @08dec2020@ 
	/*	EnteredAmt.setValue("Rate");
		//EnteredAmt.setStyle("font-weight:bold; hight:100px;font-size:11px");
		row1.appendCellChild(EnteredAmt,1);
		productEnteredAmt = new WNumberEditor("productEtrAmt", false, false, true, DisplayType.Quantity, "");
		productEnteredAmt.addValueChangeListener(this);
		row1.appendCellChild(productEnteredAmt.getComponent(),2);
	*/	
		/*
		row1.appendCellChild(avlQtyLabel,2);
		avlQtyLabel.setStyle("font-weight:bold");
		row1.appendCellChild(avlQtyField,2);
		
		row1.appendCellChild(priceLabel,1);
		priceLabel.setStyle("font-weight:bold");
		row1.appendCellChild(priceField,2);
		
		//row1= rows.newRow();
		row1.appendCellChild(qtyLabel,2);
		qtyLabel.setStyle("font-weight:bold");
		row1.appendCellChild(qtyField.getComponent(),2);
		qtyField.addValueChangeListener(this);
		
		
		//row1= rows.newRow();

		//========================================
		
		row1 = rows.newRow();
		//row1.setSpans("1,7");
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		*/
 		
	//	row1.appendCellChild(total,2);
		total.setStyle("font-weight:bold");
	//	row1.appendCellChild(totField,2);
		
		grpProductPanel.appendChild(productListPanel);
		productListPanel.setVisible(true);
		
		Grid productLayout = new Grid();
		// productLayout.setHeight("100%");
		productListPanel.appendChild(productLayout);
		productLayout.setVisible(true);
		Rows prows = null;
		prows = productLayout.newRows();

		prow1 = prows.newRow();
		
		prodLabel.setStyle("font-weight:bold");
		prow1.appendCellChild(prodLabel, 1);
		prow1.appendCellChild(productSearch.getComponent(),4);
		ZKUpdateUtil.setWidth(productSearch.getComponent(), "100%");
		//productSearch.setVisible(false);
		//productSearch.setVisible(false);
		
		prow1.appendCellChild(uomLabel, 1);
		prow1.appendCellChild(uomField, 1);
		uomLabel.setStyle("font-weight:bold");
		
		prow1.appendCellChild(avlQtyLabel, 1);
		avlQtyLabel.setStyle("font-weight:bold");
		prow1.appendCellChild(avlQtyField, 1);
		
		dateRequiredLabel1.setStyle("font-weight: bold");
		prow1.appendCellChild(dateRequiredLabel1,1);
		prow1.appendCellChild(dateRequiredField1.getComponent(),2);
		dateRequiredField1.addValueChangeListener(this);
							
	//	prow1.appendCellChild(stpriceLabel1, 1);
		stpriceLabel1.setStyle("font-weight:bold");
	//	prow1.appendCellChild(stpriceField1.getComponent(), 2);
		stpriceField1.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(stpriceField1.getComponent(), "100%");
				
	//	prow1.appendCellChild(AmountLabel1, 1);
		AmountLabel1.setStyle("font-weight:bold");
	//	prow1.appendCellChild(AmountField1.getComponent(), 2);
		AmountField1.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(AmountField1.getComponent(), "100%");
		AmountField1.setReadWrite(false);
		
		row1 = prows.newRow();
		
		Descline.setValue("Remarks");
		Descline.setStyle("font-weight:bold;");
		Descline.setMultiline(true);
		row1.appendCellChild(Descline,1);
		descriptnline.setMultiline(true);
		row1.appendCellChild(descriptnline,3);
		descriptnline.setStyle("width:98%;left:10%");	
		
		row1.appendCellChild(deliverSchedline,1);
		row1.appendCellChild(deliverSchedfield,2);
		deliverSchedline.setStyle("font-weight:bold");
					
		row1.appendCellChild(qtyLabel1, 1);
		qtyLabel1.setStyle("font-weight:bold");
		qtyField1.setValue(null);
		//qtyField.setReadWrite(false);
		row1.appendCellChild(qtyField1.getComponent(), 2);
		qtyField1.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(qtyField1.getComponent(), "100%");
			
		chargeRow1 = prows.newRow();
		chargeRow1.setStyle("border-width:0.1px;background:#F0F8FF");

		chargeLabel.setStyle("font-weight:bold");
		chargeRow1.appendCellChild(chargeLabel, 1);
		chargeRow1.appendCellChild(chargeField.getComponent(), 5);
		ZKUpdateUtil.setWidth(chargeField.getComponent(), "100%");
				
		chargeRow1.appendCellChild(qtyLabel, 1);
		qtyLabel.setStyle("font-weight:bold");
		qtyField.setValue(Env.ONE);
		qtyField.setReadWrite(false);
		chargeRow1.appendCellChild(qtyField.getComponent(), 2);
		qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(qtyField.getComponent(), "100%");

		chargeRow1.appendCellChild(stpriceLabel, 1);
		stpriceLabel.setStyle("font-weight:bold");
		chargeRow1.appendCellChild(stpriceField.getComponent(), 2);
		stpriceField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(stpriceField.getComponent(), "100%");
						
	//	chargeRow1.appendCellChild(AmountLabel, 1);
		AmountLabel.setStyle("font-weight:bold");
	//	chargeRow1.appendCellChild(AmountField.getComponent(), 2);
		AmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(AmountField.getComponent(), "100%");
		AmountField.setReadWrite(false);
						
		chargeRow1.setVisible(false);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	private String getMBNo(int c_BPartner_ID) {
		String no ="";
		String sql = " select phone  from c_bpartner_location where c_bpartner_ID  = "+c_BPartner_ID+" and isactive ='Y' ";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, null);
            rs = pstmt.executeQuery();
            if (rs.next()) {
            	if(rs.getString(1) != null)
            		no = rs.getString(1);
            }
        }  
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
        return no;
	}

	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{		
		String sql = ""
			+"SELECT M_Warehouse_ID,Name  FROM  M_Warehouse  " +
					"WHERE  isActive='Y' and AD_Org_ID="+orgId
				/*	+" and M_Warehouse_ID in "
					+ " (select distinct M_Warehouse_ID "
					+ " from T_ProjectAssignment  where isactive ='Y' and AD_User_ID = "+AD_User_ID
					+ ")"
				*/
					+" ORDER BY Name";//17 June 09
		////System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getDocType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
					" WHERE  isActive='Y' "
					+ " and docbasetype='POR' "
					+ " and AD_Client_ID="+AD_Client_ID
					+" ORDER BY name";	//17 June 09
					
		return DB.getKeyNamePairs(sql,  true);
	}	//	getDocType
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getPriceList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT M_PriceList_ID,name  FROM  M_PriceList  " +
					" WHERE  isActive='Y' and isSoPriceList='N' and AD_Client_ID="+AD_Client_ID
					+" and (ad_org_ID = "+AD_Org_ID +" or ad_org_ID=0)" 
					+" ORDER BY ad_org_ID desc"
					//+ "name"
					;	//17 June 09
					
		return DB.getKeyNamePairs(sql, true);
	}	//	getDocType
	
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
	
	/**
	 * 	Get Array of getDocType
	 *	@return DocType
	 */
	private KeyNamePair[] getfunction()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User1_ID from T_Function where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User1_ID  "
					+ "      from  T_Function where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID="+AD_Client_ID+")"
						+ extq
						+ " ";	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	private KeyNamePair[] getLocation()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where "
				+ "isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID
				;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_ElementValue_ID in( select User2_ID  "
					+ "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID +""
							+ " and ad_org_ID = "+AD_Org_ID+" ) ";
		}
		
		
		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + //value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n" + 
				"AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID="+AD_Client_ID+") "
						+ extq;	
					
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getDocType
	
	
	private KeyNamePair[] getUOM(int M_Product_ID)
	{
		String sql = " Select C_UOM_ID,UOMSymbol from C_UOM where"
				+ " ( "
				+ " EXISTS ( "
				/* UOM is a default UOM and no product selected */
				+ " SELECT * FROM C_UOM uu WHERE C_UOM.C_UOM_ID=uu.C_UOM_ID AND IsActive ='Y' AND IsDefault='Y' AND "+M_Product_ID+"=0) "
				+ " OR EXISTS ( "
				/* UOM is the products UOM */
				+ " SELECT * FROM M_Product p WHERE C_UOM.C_UOM_ID=p.C_UOM_ID AND p.M_Product_ID="+M_Product_ID+") "
				+ " OR EXISTS ( "
				/* For the products UOM there is a conversion that is explicitly bound to the product */
				+ " SELECT * FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND p.M_PRODUCT_ID=c.M_Product_ID AND c.IsActive ='Y' ) "
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID="+M_Product_ID+" ) "
				+ " OR EXISTS ( "
				/* For the products UOM there is a conversion that is not bound to any product explicitly */
				+ " SELECT * "
				+ " FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND c.M_Product_ID IS NULL AND c.IsActive ='Y' )"
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID="+M_Product_ID+")"
				+ ") order by UOMSymbol ";
		return DB.getKeyNamePairs(sql, true);

	}	//	getDiscountCategory

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
						
		if (name.equals("rqtyField"))
		{
			BigDecimal total=Env.ZERO;
			for (int j = 0; j < m_selectionList.size(); j++){
				
				Vector data = (Vector)savelist.get(j);
				WNumberEditor rqtyField=(WNumberEditor) data.get(2);
				
				if(rqtyField == source) {
					
					WNumberEditor ratefield=(WNumberEditor) data.get(3);
					BigDecimal rate = new BigDecimal(ratefield.getValue()+"");
					BigDecimal qty2=(BigDecimal)rqtyField.getValue();
					
					BigDecimal tt = rate.multiply(qty2);
					
					Label lbl = (Label)	m_ratetotalList.get(j);
					lbl.setValue(""+tt);
					
				}								
			}			
		}
		
		if (name.equals("productEnteredAmt"))
		{
			BigDecimal total=Env.ZERO;
			for (int j = 0; j < m_selectionList.size(); j++){
				
				Vector data = (Vector)savelist.get(j);
				WNumberEditor ratefield=(WNumberEditor) data.get(3);
				
				if(ratefield == source) {
					
					WNumberEditor rqtyField=(WNumberEditor) data.get(2);
					BigDecimal rate = new BigDecimal(ratefield.getValue()+"");
					BigDecimal qty2=(BigDecimal)rqtyField.getValue();
					
					BigDecimal tt = rate.multiply(qty2);
					
					Label lbl = (Label)	m_ratetotalList.get(j);
					lbl.setValue(""+tt);
					
				}								
			}			
		}
		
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
				"	AND prv.M_PriceList_ID = "+m_priceList_ID;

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

	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == wareHouseField)
		{
			m_Warehouse_ID=0;
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				m_Warehouse_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if( source == BPartnerField) {
			m_C_BPartner_ID=0;
			ListItem listitemType = BPartnerField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue=null;
			
			if (listitemType != null)
			{
				typeFieldKeyNamePair = (KeyNamePair)listitemType.getValue();
				typeFieldvalue= typeFieldKeyNamePair.getKey();
				m_C_BPartner_ID=Integer.valueOf( typeFieldvalue+"").intValue();
			}
			
		}
		else if (source == SectorToField)
		{
			T_SectorTo_ID=0;
			ListItem listitemType = SectorToField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue=null;
			
			if (listitemType != null)
			{
				typeFieldKeyNamePair = (KeyNamePair)listitemType.getValue();
				typeFieldvalue= typeFieldKeyNamePair.getKey();
				T_SectorTo_ID=Integer.valueOf( typeFieldvalue+"").intValue();
			}
		}
		else if (source == wareHousetoField)
		{
			m_warehouseTo_ID=0;
			ListItem listitemWareHouse = wareHousetoField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				m_warehouseTo_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
			}
		}
		else if (source == SectorLeadField)
		{
			SuperVisor_ID=0;
			ListItem listitemType = SectorLeadField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue=null;
			
			if (listitemType != null)
			{
				typeFieldKeyNamePair = (KeyNamePair)listitemType.getValue();
				typeFieldvalue= typeFieldKeyNamePair.getKey();
				SuperVisor_ID=Integer.valueOf( typeFieldvalue+"").intValue();
			}
		}
		else if (source == SectorField)
		{
			T_Sector_ID=0;
			ListItem listitemType = SectorField.getSelectedItem();
			KeyNamePair typeFieldKeyNamePair = null;
			Object typeFieldvalue=null;
			
			if (listitemType != null)
			{
				typeFieldKeyNamePair = (KeyNamePair)listitemType.getValue();
				typeFieldvalue= typeFieldKeyNamePair.getKey();
				T_Sector_ID=Integer.valueOf( typeFieldvalue+"").intValue();
			}
			
			KeyNamePair[] SectorLeadKeyNamePair = getSectorLeads();
			SectorLeadField.removeAllItems();
			SuperVisor_ID=0;
			for (int i = 0; i < SectorLeadKeyNamePair.length; i++)
			{
				SectorLeadField.appendItem(SectorLeadKeyNamePair[i].getName(), SectorLeadKeyNamePair[i]);
				
			}
		}			
		else if (source == functionField)
		{
			function_ID=0;
			ListItem listitemWareHouse = functionField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				function_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if (e instanceof UploadEvent) 
		{
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
			
		}
		else if(source == bFile) {
			int AD_Table_ID=MRequisition.Table_ID;
			int AD_Attachment_ID=0;
			WAttachment viewAttach = new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , M_Requisition_ID,null);	
			this.appendChild(viewAttach);
			LayoutUtils.openOverlappedWindow(this, viewAttach, "middle_center");
		}
		else if (source == locationField)
		{
			location_ID=0;
			ListItem listitemWareHouse = locationField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				location_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
		}
		else if (source == priceListField)
		{
			m_priceList_ID=0;
			ListItem listitemWareHouse = priceListField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				m_priceList_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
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
		else if (source == docTypeField)
		{
			c_doctype_id=0;
			ListItem listitemWareHouse = docTypeField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				c_doctype_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			//qtyField.getComponent().getDecimalBox().setFocus(true);
			//qtyField.getComponent().getDecimalbox().setFocus(true);

		}
		else if (source == uomField)
		{
			C_UOM_ID=0;
			/*ListItem listitemWareHouse = uomField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				C_UOM_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}*/
			if(C_UOM_ID > 0)
				qtyField.getComponent().getDecimalbox().setFocus(true);

		}
		else if(source == activityField1) 
		{
			HR_Employee_Function_ID  = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue =null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null)
			{				
				levelFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				levelFieldValue= levelFieldKeyNamePair.getKey();
				HR_Employee_Function_ID =Integer.valueOf( levelFieldValue+"").intValue();
			}			
		}
		
		else if (source == copyReqField)
		{
			String copyReqNo=copyReqField.getValue();
			int req_ID=0;
			
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sqlExt1="";

			sql = new StringBuffer("");
			sql.append("select M_Requisition_ID from M_Requisition " +
					" Where AD_Client_ID= " +AD_Client_ID+
					" AND  lower(documentno) ='" +copyReqNo.toLowerCase()+"'"   );

			log.fine("InvSQL=" + sql.toString());
			Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					req_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql.toString(), ex);
			}
	
			if(req_ID <= 0)
			{
				FDialog.error(m_WindowNo, this, "Error", "Please enter a valid requisition. Requisition No : "+copyReqNo);
				copyReqField.setValue(null);
				return;
			}	
			
			MRequisition rq =new MRequisition(Env.getCtx(),req_ID,null);
			
			/*if(!rq.getDocStatus().equals("CO") || !rq.getDocStatus().equals("CO"))
			{
				FDialog.error(m_WindowNo, this, "Error", "Entered requisition is not completed or closed.");
				copyReqField.setValue(null);
				return;
			}*/
			
			int reqLine_ID=0;
			
			StringBuffer sql1 = new StringBuffer("");
			sql1.append("select M_RequisitionLine_ID from M_RequisitionLine " +
					" Where isActive='Y' and M_Requisition_ID= " +req_ID
					  );

			log.fine("InvSQL=" + sql1.toString());

			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					reqLine_ID=rs.getInt(1);
					MRequisitionLine rql =new MRequisitionLine(Env.getCtx(),reqLine_ID,null);
					int M_Product_ID = rql.getM_Product_ID();
					int C_UOM_ID=rql.getC_UOM_ID();
					BigDecimal qty=rql.getQty();
					//=========copy rate from reqLine
					BigDecimal rate=rql.getPriceActual();
					//end
					if(m_reqProdList.contains(M_Product_ID)){
						//FDialog.error(m_WindowNo, this, "Error", "Entered Product Already Exist.");
						continue;
					}
					if(m_selectionList != null && m_selectionList.size() > 0){
						int sl=m_selectionList.size()+1;
						addDisplay(sl,qty,M_Product_ID,C_UOM_ID,rate,0,0,0);
					}
					else{
						addReqList();
						addDisplay(1,qty,M_Product_ID,C_UOM_ID,rate,0,0,0);
					}
					
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql.toString(), ex);
			}
					
		}
		else if(source==addProductbtn) {
			
			if(m_priceList_ID <=0) {
				
				FDialog.error(m_WindowNo, this, "Error", "PriceList not found");
			
				return;
			}
			/*
			WSOIndentAddProductList ss=new WSOIndentAddProductList(m_WindowNo, m_Warehouse_ID, m_priceList_ID);
			ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
					
					if(ss.getList().size() > 0) {
						
						ArrayList productList = (ArrayList)ss.getList();
						displayselectedproduct(productList);
						
						
					}
					
					
					
					
					
					//*
					int p_ID=0;
					if(ss.getProduct()  > 0) {
						p_ID=ss.getProduct();
						MProduct prod=new MProduct(Env.getCtx(),p_ID,null);
						addProductbtn.setLabel(prod.getValue()+"-"+prod.getValue());
					}
					addProductlistToPanel(p_ID);
					//block												
				}

							
			});			
			*/
		}

		
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			isCheck();
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			//SessionManager.getAppDesktop().closeActiveWindow();
			dispose();
		}		
	}

	
	public void  addReqList()
	{
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}

		if(m_reqUOMList.size() != 0)
		{
			m_reqUOMList.clear();
		}
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}	
		
		/*grpSelectProd.getChildren().clear();
		EmpListPanel.getChildren().clear();
		productLayout.getChildren().clear();*/
		
		m_reqProdList.clear();
		m_reqUOMList.clear();
		m_reqQtyList.clear();
		m_reqChargeList.clear();
		m_rateList.clear();//--Added by ayesha
		m_ratetotalList.clear();
		m_descriptionList.clear();
		m_segmentList.clear();
		functionList.clear();
		daterequiredList.clear();
		totalAmountList.clear();
		
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Delete");
		t.setStyle("font-weight:bold");
		//LeaveColRow.appendCellChild(t,1);
		
		t=new Label("SL No");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("Product");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,3);
		
		t=new Label("Quantity");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Unit Price");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);	
		
		t=new Label("Category");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
								
		t=new Label("Reason");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Description");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);

		t=new Label("UOM");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
								
		
		t=new Label("Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		
		t=new Label("Employee Function");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Cost Center");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,4);
		
		t=new Label("Delete");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setVisible(true);
		productLayout.setVisible(true);
		this.appendChild(grpSelectProd);
		
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 22);
	//	TotalRow.appendCellChild(TotalQtyField.rightAlign(), 2);
	//	TotalRow.appendCellChild(TotalrateField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalAmtField.rightAlign(), 2);
		TotalQtyField.setStyle("font-weight: bold");
		TotalrateField.setStyle("font-weight:bold;");
		TotalAmtField.setStyle("font-weight:bold;");

	}
	
	
	//private void addDisplay(int sl,BigDecimal qty,int M_Product_ID,int C_UOM_ID, BigDecimal rate, int c_Charge_ID, int HR_Employee_Function_ID, int function_ID)
	private void addDisplay(int sl,BigDecimal qty,int M_Product_ID,int C_UOM_ID,
			BigDecimal rate, int c_Charge_ID, int HR_Employee_Function_ID, int function_ID)
	{		
		productRow =productRows.newRow();

		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);	
		m_selectionList.add(db);
		//productRow.appendCellChild(db,1);
		
		Label t1= new Label(""+sl);
		productRow.appendCellChild(t1,1);
		
		if(M_Product_ID >0 ) {
			MProduct prod=new MProduct(Env.getCtx(),M_Product_ID,null);
			Label pName = new Label(""+prod.getName());
			productRow.appendCellChild(pName,2);			
			MUOM um=new MUOM(Env.getCtx(),prod.getC_UOM_ID(),null);
			productRow.appendCellChild(new Label(""+um.getUOMSymbol()),1);
			
		}else {
			Label pName = new Label("");
			productRow.appendCellChild(pName,2);
			
			pName = new Label("");
			productRow.appendCellChild(pName,1);
		}
		
		if(c_Charge_ID > 0) {
			MCharge ch = new MCharge(Env.getCtx(), c_Charge_ID, null);
			Label cName = new Label("" + ch.getName());
			//productRow.appendCellChild(cName, 1);						
		}else {
			Label cName = new Label("");
			//productRow.appendCellChild(cName, 1);
		}
		m_reqChargeList.add(c_Charge_ID);
		
		/*
		if(M_Product_ID >0)
			productRow.appendCellChild(new Label(""+getAvlQty(M_Product_ID,m_Warehouse_ID,T_Sector_ID, requisition.getC_BPartner_ID() ).setScale(2,BigDecimal.ROUND_FLOOR)).rightAlign(),1);
		else
			productRow.appendCellChild(new Label(""),1);
		*/
		
		if(descriptnline.getValue() != null) {
			Label t= new Label(""+descriptnline.getValue() );
			productRow.appendCellChild(t,1);
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,1);
		}		
		m_descriptionList.add(descriptnline.getValue());
				
		if(HR_Employee_Function_ID >0) {
			MActivity seg = new MActivity(Env.getCtx(),HR_Employee_Function_ID, null);
			Label t= new Label(""+seg.getName() );
			//productRow.appendCellChild(t,1);
		}else {
			Label t= new Label("");
			//productRow.appendCellChild(t,1);
		}
		m_segmentList.add(HR_Employee_Function_ID);
		
		if(function_ID > 0) {
			MElementValue funct =new MElementValue(Env.getCtx(), function_ID, null);
			Label t= new Label(""+funct.getName() );
			//productRow.appendCellChild(t,1);			
		}else {
			Label t= new Label("");
			//productRow.appendCellChild(t,1);
		}
		functionList.add(function_ID);
		
		if(dateRequiredField1.getValue() != null) {
			 DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		     String text = dateFormat.format(dateRequiredField1.getValue());
		     Label t= new Label(""+text );
		     productRow.appendCellChild(t,1);
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,1);
		}
		daterequiredList.add(dateRequiredField1.getValue());
		
		Label t= new Label(""+deliverSchedfield.getValue() );
		if(deliverSchedfield.getValue() != null) {
			t.setValue(""+deliverSchedfield.getValue() );
		}else {
			t.setValue("");
		}
		productRow.appendCellChild(t,1);
		deliverSchedList.add(deliverSchedfield.getValue() );
				
		WNumberEditor rqtyField =  new WNumberEditor("rqtyField", false, false, true, DisplayType.Quantity, "");
		productRow.appendCellChild(rqtyField.getComponent(),1);
		rqtyField.setValue(qty);
		//rqtyField.setReadWrite(false);
		rqtyField.addValueChangeListener(this);
		
		WNumberEditor productEnteredAmt =  new WNumberEditor("productEnteredAmt", false, false, true, DisplayType.Amount, "");
		//productRow.appendCellChild(productEnteredAmt.getComponent(),1);
		productEnteredAmt.setValue(rate);
		productEnteredAmt.setReadWrite(false);
		productEnteredAmt.addValueChangeListener(this);
		
		WNumberEditor tqtyField =  new WNumberEditor("tqtyField", false, false, true, DisplayType.Amount, "");
		tqtyField.setValue(rate.multiply(qty));
		tqtyField.setReadWrite(false);
		//productRow.appendCellChild(tqtyField.getComponent(),1);
		//String amt1=df.format(rate.multiply(qty).setScale(2,BigDecimal.ROUND_HALF_UP));	
		//Label totalrate = new Label(""+amt1);
		//productRow.appendCellChild(totalrate.rightAlign(),1);

		
		 m_reqProdList.add(M_Product_ID);
		 m_reqQtyList.add(rqtyField);
		 m_reqUOMList.add(C_UOM_ID);		 
		 //-/--Ayesha 
		 m_rateList.add(productEnteredAmt);
		 m_ratetotalList.add(tqtyField);
		 
		 

	}
	
	
	private void addDisplay_req(int sl,int reqLine_ID)
	{		
		
		MRequisitionLineExt rql =new MRequisitionLineExt(Env.getCtx(),reqLine_ID,null);
		int M_Product_ID = rql.getM_Product_ID();
		BigDecimal qty=rql.getQty();
		int c_Charge_ID = rql.getC_Charge_ID();
		BigDecimal rate = rql.getPriceActual();
			
		productRow =productRows.newRow();

		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF;height:60px;");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5;height:60px;");
		
		
		Label t1= new Label(""+sl);
		productRow.appendCellChild(t1,1);
		
		if(M_Product_ID >0 ) {
			MProduct prod=new MProduct(Env.getCtx(),M_Product_ID,null);
			Label pName = new Label(""+prod.getName());
			productRow.appendCellChild(pName,3);			
			MUOM um=new MUOM(Env.getCtx(),prod.getC_UOM_ID(),null);
			//productRow.appendCellChild(new Label(""+um.getUOMSymbol()),1);
			
		}else {
			Label pName = new Label("");
			productRow.appendCellChild(pName,3);
			
			pName = new Label("");
			//productRow.appendCellChild(pName,1);
		}
		
		if(c_Charge_ID > 0) {
			MCharge ch = new MCharge(Env.getCtx(), c_Charge_ID, null);
			Label cName = new Label("" + ch.getName());
			//productRow.appendCellChild(cName, 1);						
		}else {
			Label cName = new Label("");
			//productRow.appendCellChild(cName, 1);
		}
		m_reqChargeList.add(c_Charge_ID);
		
		WNumberEditor rqtyField =  new WNumberEditor("rqtyField", false, false, true, DisplayType.Quantity, "");
		productRow.appendCellChild(rqtyField.getComponent(),2);
		rqtyField.setValue(qty);
		//rqtyField.setReadWrite(false);
		rqtyField.addValueChangeListener(this);
		
		WNumberEditor productEnteredAmt =  new WNumberEditor("productEnteredAmt", false, false, true, DisplayType.Amount, "");
		productRow.appendCellChild(productEnteredAmt.getComponent(),2);
		productEnteredAmt.setValue(rate);
		//productEnteredAmt.setReadWrite(false);
		productEnteredAmt.addValueChangeListener(this);
		
		if(M_Product_ID >0 ) {
			MProduct prod=new MProduct(Env.getCtx(),M_Product_ID,null);
			Label pName = new Label(""+prod.getM_Product_Category().getName());
			productRow.appendCellChild(pName,2);			
			 
		}else {
			Label pName = new Label("");
			productRow.appendCellChild(pName,2);
		 
		}
		
		/*
		if(M_Product_ID >0)
			productRow.appendCellChild(new Label(""+getAvlQty(M_Product_ID,m_Warehouse_ID,T_Sector_ID, requisition.getC_BPartner_ID() ).setScale(2,BigDecimal.ROUND_FLOOR)).rightAlign(),1);
		else
			productRow.appendCellChild(new Label(""),1);
		*/
		Textbox reasonBox = new Textbox();
		if(rql.getHelp() != null) {
			reasonBox.setValue(""+rql.getHelp() );
			productRow.appendCellChild(reasonBox,2);
			ZKUpdateUtil.setWidth(reasonBox, "100%");
			ZKUpdateUtil.setHeight(reasonBox, "100%");
			reasonBox.setMultiline(true);
			reasonBox.setReadonly(true);
			
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,2);
		}		
		
		m_descriptionList.add(rql.getHelp());
		
		Textbox descBox = new Textbox();
		if(rql.getDescription() != null) {
			descBox.setValue(""+rql.getDescription() );
			productRow.appendCellChild(descBox,2);
			ZKUpdateUtil.setWidth(descBox, "100%");
			ZKUpdateUtil.setHeight(descBox, "100%");
			descBox.setMultiline(true);
			descBox.setReadonly(true);
			
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,2);
		}		
		
		m_descriptionList.add(rql.getHelp());
				
	
		if(M_Product_ID >0 ) {
			MProduct prod=new MProduct(Env.getCtx(),M_Product_ID,null);
			MUOM um=new MUOM(Env.getCtx(),prod.getC_UOM_ID(),null);
			productRow.appendCellChild(new Label(""+um.getUOMSymbol()),1);
			
		}else {
			Label pName = new Label("");
			productRow.appendCellChild(pName,1);
		}
				
		
		WNumberEditor tqtyField =  new WNumberEditor("tqtyField", false, false, true, DisplayType.Amount, "");
		tqtyField.setValue(rate.multiply(qty));
		tqtyField.setReadWrite(false);
		//productRow.appendCellChild(tqtyField.getComponent(),1);
		String amt1=df.format(rate.multiply(qty).setScale(2,BigDecimal.ROUND_HALF_UP));	
		Label totalrate = new Label(""+amt1);
		productRow.appendCellChild(totalrate.rightAlign(),2);
		
		HR_Employee_Function_ID= rql.getHR_Employee_Function_ID();
		
		Listbox EmployeeFunctionField = new Listbox();
		EmployeeFunctionField.setRows(1);
		EmployeeFunctionField.setMold("select");		
		for (int i = 0; i < EmployeeFunctionKeyNamePair.length; i++)
		{
			EmployeeFunctionField.appendItem(EmployeeFunctionKeyNamePair[i].getName(), EmployeeFunctionKeyNamePair[i]);
			if(EmployeeFunctionKeyNamePair[i].getKey() > 0 
					&&  HR_Employee_Function_ID == EmployeeFunctionKeyNamePair[i].getKey()) {
				EmployeeFunctionField.setSelectedIndex(i);
			}
		}
		productRow.appendCellChild(EmployeeFunctionField,2);
		m_segmentList.add(EmployeeFunctionField);	
		ZKUpdateUtil.setWidth(EmployeeFunctionField, "100%");
		EmployeeFunctionField.setEnabled(false);
		
		HR_Employee_FunctionLine_ID= rql.getUser1_ID() ;
		
		Listbox CostCenterField = new Listbox();
		CostCenterField.setRows(1);
		CostCenterField.setMold("select");		
		for (int i = 0; i < CostCenterKeyNamePair.length; i++)
		{
			CostCenterField.appendItem(CostCenterKeyNamePair[i].getName(), CostCenterKeyNamePair[i]);
			if(CostCenterKeyNamePair[i].getKey() > 0 
					&&  HR_Employee_FunctionLine_ID == CostCenterKeyNamePair[i].getKey()) {
				CostCenterField.setSelectedIndex(i);
			}
		}
		productRow.appendCellChild(CostCenterField,4);
		functionList.add(CostCenterField);
		ZKUpdateUtil.setWidth(CostCenterField, "100%");
		CostCenterField.setEnabled(false);
	
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);	
		m_selectionList.add(db);
		productRow.appendCellChild(db,1);
			
		 m_reqProdList.add(M_Product_ID);
		 m_reqQtyList.add(rqtyField);
		 m_reqUOMList.add(C_UOM_ID);		 
		 //-/--Ayesha 
		 m_rateList.add(productEnteredAmt);
		 m_ratetotalList.add(totalrate);
		 
		 Vector sline = new Vector();
		 sline.add(reqLine_ID);
		 sline.add(M_Product_ID);
		 sline.add(rqtyField);
		 sline.add(productEnteredAmt);
		 sline.add(totalrate);
		 sline.add(reasonBox);
		 sline.add(EmployeeFunctionField);
		 sline.add(CostCenterField);
		 savelist.add(sline);
		 
	}
	
	private void addDisplay_req1(int sl,int reqLine_ID, WNumberEditor rqtyField, WNumberEditor productEnteredAmt, BigDecimal total
			, Checkbox db, int prod_ID, Listbox EmployeeFunctionField, Listbox CostCenterField, Textbox reasonBox)
	{		
					
		productRow =productRows.newRow();

		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF;height:60px;");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5;height:60px;");
		
		
		Label t1= new Label(""+sl);
		productRow.appendCellChild(t1,1);
		
		MProduct prod=new MProduct(Env.getCtx(),prod_ID,null);
		Label pName = new Label(""+prod.getName());
		productRow.appendCellChild(pName,3);			
		
		productRow.appendCellChild(rqtyField.getComponent(),2);
		rqtyField.addValueChangeListener(this);
		
		productRow.appendCellChild(productEnteredAmt.getComponent(),2);
		productEnteredAmt.addValueChangeListener(this);
		
		Label t = new Label(""+prod.getM_Product_Category().getName());		
		productRow.appendCellChild(t,2);	
		
		if(reasonBox.getValue() != null)
			t = new Label(""+reasonBox.getValue());	
		else
			t = new Label("");	
		productRow.appendCellChild(t,2);	
						
		MRequisitionLine rql =new MRequisitionLine(Env.getCtx(),reqLine_ID,null);
		Textbox descBox = new Textbox();
		if(rql.getDescription() != null) {
			descBox.setValue(""+rql.getDescription() );
			productRow.appendCellChild(descBox,2);
			ZKUpdateUtil.setWidth(descBox, "100%");
			ZKUpdateUtil.setHeight(descBox, "100%");
			descBox.setMultiline(true);
			descBox.setReadonly(true);
			
		}else {
			t= new Label("");
			productRow.appendCellChild(t,2);
		}
		
		MUOM um=new MUOM(Env.getCtx(),prod.getC_UOM_ID(),null);
		productRow.appendCellChild(new Label(""+um.getUOMSymbol()),1);
				
		
		BigDecimal qty= (BigDecimal)rqtyField.getValue();
		BigDecimal rate = (BigDecimal)productEnteredAmt.getValue();
		
		String amt1=df.format(rate.multiply(qty).setScale(2,BigDecimal.ROUND_HALF_UP));	
		Label totalrate = new Label(""+amt1);
		productRow.appendCellChild(totalrate.rightAlign(),2);
		
		productRow.appendCellChild(EmployeeFunctionField,2);
		ZKUpdateUtil.setWidth(EmployeeFunctionField, "100%");
		
		productRow.appendCellChild(CostCenterField,4);
		ZKUpdateUtil.setWidth(CostCenterField, "100%");
		
		productRow.appendCellChild(db,1);
				 
	}
	
	public void  addReqList1()
	{
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(LeaveColRow != null)
		{
			LeaveColRow.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}	
		
		/*grpSelectProd.getChildren().clear();
		EmpListPanel.getChildren().clear();
		productLayout.getChildren().clear();*/
		
		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Delete");
		t.setStyle("font-weight:bold");
		//LeaveColRow.appendCellChild(t,1);
		
		t=new Label("SL No");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("Product");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,3);
		
		t=new Label("Quantity");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Unit Price");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);		
		
		t=new Label("Category");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
								
		t=new Label("Reason");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Description");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
				
		t=new Label("UOM");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
			
		
		t=new Label("Amount");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Employee Function");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Cost Center");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,4);
						
		
		t=new Label("Delete");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");


	}
	private void addDisplay1(int sl,int prod_id,int uom_ID,WNumberEditor rqtyField,Checkbox db,
			WNumberEditor ratefield,WNumberEditor tqtyField, int c_charge_ID, int HR_Employee_Function_ID, int function_ID
			,String desc,Timestamp date, String delvrSched)
	{		
		productRow =productRows.newRow();
		if(sl%2==0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");
				
		productRow.appendCellChild(db,1);
		
		Label t1= new Label(""+sl);
		productRow.appendCellChild(t1,1);
		
		if(prod_id > 0) {
			MProduct prod=new MProduct(Env.getCtx(),prod_id,null);			
			Label pcode = new Label(""+prod.getValue());
			//productRow.appendCellChild(pcode,2);			
			Label pName = new Label(""+prod.getName());
			productRow.appendCellChild(pName,2);			
			MUOM um=new MUOM(Env.getCtx(),uom_ID,null);
			productRow.appendCellChild(new Label(""+um.getUOMSymbol()),1);
		}else {
			Label pName = new Label("");
			productRow.appendCellChild(pName,2);			
			MUOM um=new MUOM(Env.getCtx(),uom_ID,null);
			productRow.appendCellChild(new Label(""),1);
		}
		if(c_charge_ID > 0) {
			MCharge ch = new MCharge(Env.getCtx(), c_charge_ID, null);
			Label cName = new Label("" + ch.getName());
			//productRow.appendCellChild(cName, 1);						
		}else {
			Label cName = new Label("");
			//productRow.appendCellChild(cName, 1);
		}
		/*
		if(prod_id > 0)			
			productRow.appendCellChild(new Label(""+getAvlQty(prod_id,m_Warehouse_ID,T_Sector_ID, requisition.getC_BPartner_ID() ).setScale(2,BigDecimal.ROUND_FLOOR)).rightAlign(),1);
		else
			productRow.appendCellChild(new Label(""),1);
		*/							
		if(desc != null) {
			Label t= new Label(""+desc);
			productRow.appendCellChild(t,1);
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,1);
		}		
	
		if(date != null) {
			 DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
		     String text = dateFormat.format(date);
		     Label t= new Label(""+text );
		     productRow.appendCellChild(t,1);
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,1);
		}
		
		if(delvrSched != null) {
			Label t= new Label(""+delvrSched );
		     productRow.appendCellChild(t,1);
		}else {
			Label t= new Label("");
			productRow.appendCellChild(t,1);
		}
			
		productRow.appendCellChild(rqtyField.getComponent(),1);
		//--Ayesha 
		//productRow.appendCellChild(ratefield.getComponent(),1);
		//end				
		//productRow.appendCellChild(tqtyField.getComponent(),1);		
	}
	
	private BigDecimal getAvlQty(int prod_id, int warehouse_ID, int T_Sector_ID, int m_C_BPartner_ID ){
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		sql.append("select coalesce (sum(qty),0)  AS QtyAvailable \n"
				+ "from\n"
				+ "(\n"
				+ "select coalesce (sum(qtyinternaluse*-1),0) as qty\n"
				+ "from m_inventoryline mi \n"
				+ "join m_inventory mi2  on(mi2.m_inventory_id = mi.m_inventory_id )\n"
				+ "where mi.t_sector_id  = "+T_Sector_ID+" and mi2.donor_ID = "+m_C_BPartner_ID
						+ "  and mi.M_product_ID ="+prod_id+"  and mi2.M_Warehouse_ID = "+warehouse_ID+" and mi2.docstatus ='CO' and mi2.ad_client_id ="+AD_Client_ID+"\n"
				+ "union \n"
				+ "select coalesce (sum(mm.movementqty*-1),0) as qty\n"
				+ "from m_movementline mm \n"
				+ "join m_movement mm2 on(mm2.m_movement_id = mm.m_movement_id)\n"
				+ "where mm.t_sector_id  = "+T_Sector_ID+"  and mm2.donor_ID =  "+m_C_BPartner_ID
						+ "and mm.M_product_ID = "+prod_id+" and  mm2.M_Warehouse_ID = "+warehouse_ID+" and mm2.docstatus ='CO' and mm2.ad_client_id ="+AD_Client_ID+"\n"
				+ "union \n"
		+ "select coalesce (sum(mm.movementqty),0) as qty\n"
		+ "from m_movementline mm \n"
		+ "join m_movement mm2 on(mm2.m_movement_id = mm.m_movement_id)\n"
		+ "where mm.t_sectorto_id  = "+T_Sector_ID+"  and mm2.donor_ID =  "+m_C_BPartner_ID+
		" and mm.M_product_ID = "+prod_id+" and  mm2.M_Warehouseto_ID = "+warehouse_ID+" and mm2.docstatus ='CO' and mm2.ad_client_id ="+AD_Client_ID+"\n"
		
						+ ")as qtylist");
		if(warehouse_ID > 0) {
			//sql.append( "AND l.M_Warehouse_ID="+warehouse_ID);
		}

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;	
	}
	
	private void isCheck()
	{		
		for (int j = 0; j < m_selectionList.size(); j++){
			
			Vector data = (Vector)savelist.get(j);
			int rec_ID=(Integer)data.get(0);
			int prod_ID=(Integer)data.get(1);
			MProduct mp=new MProduct(Env.getCtx(),prod_ID,null);
			WNumberEditor rqtyField=(WNumberEditor) data.get(2);
			WNumberEditor ratefield=(WNumberEditor) data.get(3);
						
			BigDecimal rate = new BigDecimal(ratefield.getValue()+"");			
			if(rate == null) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "rate not found for Product "+mp.getName());
				return;					
			}
			if(rate.compareTo(Env.ZERO) != 1) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "rate not found for Product "+mp.getName());
				return;					
			}
		 			
			BigDecimal qty2=(BigDecimal)rqtyField.getValue();
			if(qty2 == null) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Qty not available for Product "+mp.getName());
				return;					
			}
			if(qty2.compareTo(Env.ZERO) != 1 ) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Qty not available for Product "+mp.getName());
				return;					
			}
			
			
			Listbox EmployeeFunctionField = (Listbox) data.get(6);
			Listbox CostCenterField = (Listbox) data.get(7);
			
			Textbox reasonBox = (Textbox) data.get(5);
			String reason = reasonBox.getValue();
			if(reason == null) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Reason not available for Product "+mp.getName());
				return;					
			}
			
		}
	
		
		try {
			FDialog.ask(m_WindowNo, this,"Update Confirmation","Do you want to update?" , new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							cmd_save();
						}
						else{
							
						}
						
						dispose();
				}
			});
		} 
		catch (Exception e) {
			
		}
	}

	private void cmd_save() {
		// TODO Auto-generated method stub
		
		Boolean IsCommit = true;
		info="";
		 
		try
		{
			trx = Trx.get(Trx.createTrxName("UpdateReq"), true);
			System.out.println("WRequisitionthis.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
	      		
	      		for (int j = 0; j < m_selectionList.size(); j++){
	    			
	    			Vector data = (Vector)savelist.get(j);
	    			int rec_ID=(Integer)data.get(0);
	    			int prod_ID=(Integer)data.get(1);
	    			MProduct mp=new MProduct(Env.getCtx(),prod_ID,null);
	    			WNumberEditor rqtyField=(WNumberEditor) data.get(2);
	    			WNumberEditor ratefield=(WNumberEditor) data.get(3);	    						
	    			BigDecimal rate = new BigDecimal(ratefield.getValue()+"");			
	    			BigDecimal qty2=(BigDecimal)rqtyField.getValue();	    				    			
	    			Listbox EmployeeFunctionField = (Listbox) data.get(6);
	    			Listbox CostCenterField = (Listbox) data.get(7);	    			
	    			Textbox reasonBox = (Textbox) data.get(5);
	    			String reason = reasonBox.getValue();
	    			
	    			MRequisitionLine reqLine=new MRequisitionLine(Env.getCtx(), rec_ID, trx.getTrxName());
	    			reqLine.setQty(qty2);
	    			reqLine.setPriceActual(rate);
	    			
	    			boolean reqLineSave=reqLine.save();						
					if(!reqLineSave){
						info=info+" Way Bill Line Not Saved for Product : "+mp.getValue()+" - "+mp.getName();
  						IsCommit = false;
					} 
	    			
	    		}
	      			      		 
		      	if (IsCommit == true)
				{
					trx.commit();
					info = "Update Successfully." ;
					
					FDialog.info(m_WindowNo, this, "Message", info);									
				}
				else
				{
					System.out.println(":========Transaction rollbacking start=============");
					try{
						trx.rollback();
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
				trx.rollback();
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
			if(trx != null)
		    {
	        	trx.close();
	     		trx = null;
		    }
		}
	}	

	private int getSupervisor_ID(BigDecimal totalAt){
		int supervisor_ID=0; 
		String sql = "SELECT supervisor_ID FROM T_DocWiseSupervisor "
				+ " WHERE AD_User_ID= "+AD_User_ID
				+ " AND C_Doctype_ID="+c_doctype_id
				+ "  and "+totalAt+" between limit_minamt and limit_maxamt "
				;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisor_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return supervisor_ID;
	}
	
	private int getAD_Process_ID(){
		int AD_Process_ID=0; 
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process_Requisition_Approval' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return AD_Process_ID;
	}
	
	private int getAD_WorkFlow_ID(){
		int AD_WorkFlow_ID=0;
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Requisition_Approval' " ;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return AD_WorkFlow_ID;
	}
	
	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub

		for (int i = 0; i < m_selectionList.size(); i++)
		{ 
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
				if(selected == true)
				{
					String givenMovementList_msg="<font color=blue face=verdana> Do You Want To Delete ??</font>";
 			 
					int loc=i;
					try {
						FDialog.ask(m_WindowNo, this,"",givenMovementList_msg, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
																				
										Vector data1 = (Vector)savelist.get(loc);
										int rec_ID1=(Integer)data1.get(0);
										Checkbox db1=(Checkbox)m_selectionList.get(loc);
										MRequisitionLine reql = new MRequisitionLine(Env.getCtx(),rec_ID1, null);
										if(!reql.delete(false)) {
											db1.setSelected(false);
											FDialog.error(m_WindowNo, "Error", "Requisition Line not deleted.");
											return;
										}
										
										m_selectionList.remove(loc);
										savelist.remove(loc);
										
										addReqList1();
										BigDecimal total=Env.ZERO;//--Ayesha
										for (int j = 0; j < m_selectionList.size(); j++){
											int sl=j+1;
											
											Vector data = (Vector)savelist.get(j);
											int rec_ID=(Integer)data.get(0);
											int prod_ID=(Integer)data.get(1);
											WNumberEditor rqtyField=(WNumberEditor) data.get(2);
											WNumberEditor ratefield=(WNumberEditor) data.get(3);
											Checkbox db=(Checkbox)m_selectionList.get(j);
											BigDecimal rate = new BigDecimal(ratefield.getValue()+"");
											BigDecimal qty2=(BigDecimal)rqtyField.getValue();
											total=total.add(rate.multiply(qty2));
											Listbox EmployeeFunctionField = (Listbox) data.get(6);
											Listbox CostCenterField = (Listbox) data.get(7);
											Textbox reasonBox = (Textbox) data.get(5);
											 										 
											addDisplay_req1(sl, rec_ID,rqtyField,ratefield, total,db,prod_ID,EmployeeFunctionField, CostCenterField, reasonBox );
											 
										}
										//---Ayesha										
										totField.setValue(total.toString());
										
									}
									else{
										Checkbox db=(Checkbox)m_selectionList.get(loc);
										db.setSelected(false);
									}
									addTotal();
							}
						});
					} 
					catch (Exception e) {
						
					}
				}
				
			}
		}
		
		if(source == isCharge) {
			prow1.setVisible(!isSelectionSelected(source));
			chargeRow1.setVisible(isSelectionSelected(source));
		}
	}
	
	private void clearAll(){
			M_Product_ID=0;
			C_UOM_ID=0;
			//productSearch.setValue(null);
			uomField.setValue(null);
			qtyField.setValue(null);
			avlQtyField.setValue("");
			addReqList();
			totField.setValue("");
			addTotal();
			
			//docTypeField.setValue(null);
			//c_doctype_id=0;
			
			locationField.setValue(null);
			location_ID=0;
			
			priorityField.setValue(null);
			priority_ID=0;
			
			m_attachment= null;
			//bFile.setLabel("Select File to Attachment");//Msg.getMsg(Env.getCtx(), "FileImportFile"));
			bFile.setLabel("Attachment");//Msg.getMsg(Env.getCtx(), "FileImportFile"));

			descriptn.setValue("");	
		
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
	
	//==Ayesha
	private void addProductlistToPanel(int Product_ID) {
		//if(value !=null)
		//{
			M_Product_ID = Product_ID;
			MProduct mp=new MProduct (Env.getCtx(),M_Product_ID,null); 
			uomField.setValue("");
			if(mp.getC_UOM_ID()>0) {
				MUOM mpu=new MUOM (Env.getCtx(),mp.getC_UOM_ID(),null); 
				C_UOM_ID=mp.getC_UOM_ID();
				uomField.setValue(mpu.getUOMSymbol());

			}
			/*uomField.removeAllItems();
			C_UOM_ID=0;
			KeyNamePair[] uomPair = getUOM(M_Product_ID);
			for (int i = 0; i < uomPair.length; i++)
			{
				uomField.appendItem(uomPair[i].getName(), uomPair[i]);
				if(uomPair[i].getKey() == mp.getC_UOM_ID())
				{
					uomField.setSelectedIndex(i);
					C_UOM_ID=uomPair[i].getKey();
				}
			}*/
			qtyField.getComponent().getDecimalbox().setFocus(true);
			//avlQtyField.setValue(""+getAvlQty(M_Product_ID,m_Warehouse_ID,T_Sector_ID, requisition.getC_BPartner_ID() ).setScale(2,BigDecimal.ROUND_FLOOR));
			
			BigDecimal rate = getRate(M_Product_ID,AD_Org_ID);
			String amt=df.format(rate.setScale(2,BigDecimal.ROUND_HALF_UP));	
			priceField.setValue(amt);

		//}
	
		//addProductbtn.setLabel("Select Product");
	}

	private void displayselectedproduct(ArrayList productList) {
		for (int i = 0; i < productList.size(); i++)
		{
			Vector line=(Vector)productList.get(i);
			Integer M_Product_ID = Integer.valueOf(line.get(0)+"").intValue();
			
			if(m_reqProdList.contains(M_Product_ID))
				continue;
			
			MProduct mp=new MProduct (Env.getCtx(),M_Product_ID,null);
			if(m_selectionList != null && m_selectionList.size() > 0){
				int sl=m_selectionList.size()+1;
				//addDisplay(sl,qty,M_Product_ID,C_UOM_ID);
				addDisplay(sl,Env.ZERO,M_Product_ID,mp.getC_UOM_ID(),Env.ZERO,0,0,0);
			}
			else{
				addReqList();
				//addDisplay(1,qty,M_Product_ID,C_UOM_ID);
				addDisplay(1,Env.ZERO,M_Product_ID,mp.getC_UOM_ID(),Env.ZERO,0,0,0);
			}
			
		}
		
	}	
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	String trxName=Trx.createTrxName("printreport");
	
	public boolean printReport(int  record_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+reportname+"'";;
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
		//System.out.println("test: ID: printed "+m_Name);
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
		m_pi.setRecord_ID(record_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(Env.getCtx(), m_pi, trx1);
		trx1.commit();
		trx1.close();
		//System.out.println("test: ID: printed ");
		return true;
	} // init
	
	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		boolean isaccess = false;
		String sql1 = "select C_Activity_ID from T_Segment "
				+ "where isactive ='Y' and ad_user_id="+AD_User_ID
				+ " and ad_org_ID = "+AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try
		{
			pstmt1 = DB.prepareStatement(sql1, null);
			//pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next())
			{
				isaccess=true;
				
			}
			rs1.close();
			pstmt1.close();

		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, "getWarehouses", ex);
		}
		finally
		{
			DB.close(rs1, pstmt1);
			rs1 = null; pstmt1 = null;
		}
		
		String extq="";
		if(isaccess) {
			
			extq=" and C_Activity_ID in( select C_Activity_ID  "
					+ "      from  T_Segment where  isactive ='Y' "
					+ "and AD_User_ID =    "+AD_User_ID 
					+ " and ad_org_ID = "+AD_Org_ID
					+" ) ";
		}
		
		
		
		String sql = "" + "SELECT C_Activity_ID,name "
				+ " FROM  C_Activity  " 
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID 
				+" and (AD_Org_ID = " + AD_Org_ID+" or AD_Org_ID=0)"
				+ extq	
				+ " ORDER BY name";

		return DB.getKeyNamePairs(sql, true);
	}
	
	private void addTotal() {
		totalAmt = Env.ZERO;
		totalrate = Env.ZERO;
		totalQty = Env.ZERO;
		
		for (int i = 0; i < m_selectionList.size(); i++){
			int prod_id=(Integer)m_reqProdList.get(i);
			int uom_ID=(Integer)m_reqUOMList.get(i);
			WNumberEditor rqtyField=(WNumberEditor)m_reqQtyList.get(i);
			BigDecimal qty=(BigDecimal)rqtyField.getValue();
			
			MProduct mp=new MProduct(Env.getCtx(),prod_id,null);
			MUOM uom=new MUOM(Env.getCtx(),uom_ID,null);
			
			if(qty.compareTo(Env.ZERO) <= 0){
				//FDialog.error(m_WindowNo, this, "Error", "Qty must be greater than ZERO. Product : "+mp.getValue()+"-"+mp.getName());
				//return;
			}			
			totalQty=totalQty.add(qty);
			
			//--Ayesha
			WNumberEditor ratefield	=	(WNumberEditor) m_rateList.get(i);
			BigDecimal rate = new BigDecimal(ratefield.getValue()+"");
			if(rate.compareTo(Env.ZERO) <= 0){
				//FDialog.error(m_WindowNo, this, "Error", "Rate must be greater than ZERO. Product : "+mp.getValue()+"-"+mp.getName());
				//return;
			}			
			totalrate=totalrate.add(rate);
			
			BigDecimal tamt = qty.multiply(rate);
			totalAmt=totalAmt.add(tamt);
		}	
		
		TotalrateField.setValue(df.format(totalrate));
		TotalAmtField.setValue(""+df.format(totalAmt));
		TotalQtyField.setValue(""+totalQty.setScale(2, BigDecimal.ROUND_HALF_UP));
	}
	
	//--Ayesha for checking role amount of supervisor @ 01dec2020
	private MRole[] getRoles(int supervisor_id) {
		MRole[] m_roles = null;
		ArrayList<MRole> list = new ArrayList<MRole>();
		String sql = " SELECT * FROM AD_Role r WHERE r.IsActive='Y' AND r.AD_Role_ID in "
				+" (SELECT AD_Role_ID FROM AD_User_Roles ur WHERE   ur.IsActive='Y' AND ur.AD_User_ID="+supervisor_id+")";

		
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				
				pstmt = DB.prepareStatement (sql, null);
				rs = pstmt.executeQuery ();
				while (rs.next ())
					list.add (new MRole(Env.getCtx(), rs, null));
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, sql, e);
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			//
			m_roles = new MRole[list.size()];
			list.toArray (m_roles);
			return m_roles;
		
	}
	
	
	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		if(m_attachment == null) {
			m_attachment = new MAttachment (Env.getCtx(), 702, 0, null); //702==M_requisition
		}
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());
		
		///attachmentlist.add(m_attachment);
	}
	private byte[] getMediaData(Media media)  {
		byte[] bytes = null;
		
		try{
			
	      if (media.inMemory())
		     	bytes = media.isBinary() ? media.getByteData() : media.getStringData().getBytes(getCharset(media.getContentType()));
		  else {
			 InputStream is = media.getStreamData();
			 ByteArrayOutputStream baos = new ByteArrayOutputStream();
			 byte[] buf = new byte[ 1000 ];
			 int byteread = 0;
			 
				  while (( byteread=is.read(buf) )!=-1)
					baos.write(buf,0,byteread);
			
			bytes = baos.toByteArray();
		 }
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}
	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0) return cs;
			}
		}
		return "UTF-8";
	}	
	
	private KeyNamePair[] getSectors() {
		String sql = ""
				+"SELECT T_Sector_ID ,name  FROM  T_Sector  " +
				/*"WHERE  T_Sector_ID in "
						+ " (select distinct T_Sector_ID "
						+ " from T_ProjectAssignment  where isactive ='Y' and AD_User_ID = "+AD_User_ID
						+ ")" +
						*/
						" ORDER BY name";//17 June 09
			//System.out.println("sql"+sql);
			return DB.getKeyNamePairs( sql,  true);
		}
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					//+" AND value like '%-RawMaterials%'"
					+" ORDER BY Value";	//17 June 09
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHousesto(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					//"WHERE  AD_Org_ID="+AD_Org_ID
					"WHERE  AD_Org_ID="+orgId
					+" AND value not like '%Godown%'"  // 13 June 10
					+" ORDER BY Value";//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	
	private KeyNamePair[] getSectorTos() {

		String sql = ""
				+"SELECT T_Sector_ID ,name  FROM  T_Sector  " +
						"WHERE  isactive ='Y'  "
						/*+ " T_Sector_ID  in  (select distinct T_Sector_ID "
						+ " from T_ProjectAssignment  where isactive ='Y' and AD_User_ID = "+AD_User_ID
						+ ")"
						*/
						+" ORDER BY name";//17 June 09
			//System.out.println("sql"+sql);
			return DB.getKeyNamePairs( sql,  true);
		
	}
	
	private KeyNamePair[] getSectorLeads() {

		String sql = ""
				+"SELECT AD_User_ID ,name  "
				+ " FROM  AD_user  " +
						"WHERE  AD_user_ID in "
						+ " (select distinct AD_User_ID "
						+ " from T_ProjectAssignment  "
						+ " where isactive ='Y' "
						+ "  and coalesce(approverlevel::int,0) = 2 "
						+ "  and T_Sector_ID = "+T_Sector_ID
						+ ")"
						+" ORDER BY name";//17 June 09

		return DB.getKeyNamePairs( sql,  true);
		
	}
	
	/**
	 * 	Get Array of getBPartners
	 *	@return BPartners
	 */
	private KeyNamePair[] getBPartners(String orgId)
	{
		String esql="";
		
		String sql = ""
			+"SELECT C_BPartner_ID,Name  FROM  C_BPartner  " +
					"WHERE  isActive='Y' and isVendor ='Y'  " //and AD_Org_ID="+orgId
					+" ORDER BY Name";
		////System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_BPartner", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getBPartners
	
	private BigDecimal getalreadyUSedQty(int productId, int m_Warehouse_ID, int t_Sector_ID, int donor_ID, int req_ID) {
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		sql.append("select coalesce (sum(qty),0)  AS QtyAvailable \n"
				+ "from\n"
				+ "(\n"
				+ "select coalesce (sum(qtyinternaluse),0) as qty\n"
				+ "from m_inventoryline mi \n"
				+ "join m_inventory mi2  on(mi2.m_inventory_id = mi.m_inventory_id )\n"
				+ "where mi.t_sector_id  = "+t_Sector_ID+" and mi2.donor_ID = "+donor_ID
						+ "  and mi.M_product_ID ="+productId+"  and mi2.M_Warehouse_ID = "+m_Warehouse_ID
						+" and mi2.docstatus ='IP' and mi2.ad_client_id ="+AD_Client_ID+"\n"
						+" and qtyinternaluse > 0 and mi2.m_requisition_id <= 0 "
						+ "union \n"
						+ "select coalesce (sum(mr.qty),0) as qty\n"
						+ "from m_requisitionline mr \n"
						+ "join m_requisition mr2   on(mr.m_requisition_id = mr2.m_requisition_id )\n"
						+ "where mr2.m_requisition_id != "+req_ID
						+ "   and mr2.t_sector_id  = "+t_Sector_ID+" and mr2.donor_ID =  "+donor_ID
						+ "  and mr.M_product_ID = "+productId+"  and mr2.M_Warehouse_ID = "+m_Warehouse_ID+"\n"
						+ " and mr2.docstatus ='IP' and mr2.ad_client_id = "+AD_Client_ID+"\n"
						+ " and mr.qty > 0 "
						+ " union \n"
						+ " select coalesce (sum(mr.qty),0) as qty\n"
						+ " from m_requisitionline mr \n"
						+ " join m_requisition mr2   on(mr.m_requisition_id = mr2.m_requisition_id )\n"
						+ " where mr2.t_sector_id  = "+t_Sector_ID+" and mr2.donor_ID =  "+donor_ID
						+ "  and mr.M_product_ID = "+productId+"  and mr2.M_Warehouse_ID = "+m_Warehouse_ID+"\n"
						+ " and mr2.docstatus ='CO' and mr2.ad_client_id = "+AD_Client_ID+"\n"
						+ "  and mr2.m_requisition_id  not in (select coalesce (m_requisition_id,0) from m_inventory mi3) "
						+ " and mr.qty > 0 "
						+ " "
						+ " union\n"
						+ "   select  (coalesce(reqQty,0)- coalesce(internaluseQty,0)) as pendingQty\n"
						+ " from \n"
						+ " (select coalesce(sum(mr.qty),0) as reqQty , mr2.m_requisition_id \n"
						+ " from m_requisitionline mr \n"
						+ " join m_requisition mr2   on(mr.m_requisition_id = mr2.m_requisition_id )\n"
						+ " where mr2.t_sector_id  = "+t_Sector_ID+" and mr2.donor_ID =  "+donor_ID
						+"  and mr.M_product_ID = "+productId+"  and mr2.M_Warehouse_ID = "+m_Warehouse_ID+"\n"
						+ " and mr2.docstatus ='CO' and mr2.ad_client_id = "+AD_Client_ID+"\n"
						+ "  group by mr2.m_requisition_id \n"
						+ " ) as requisition\n"
						+ " left join \n"
						+ " (\n"
						+ " 	select coalesce (sum(mi.qtyinternaluse),0) as internaluseQty ,mi3.m_requisition_id  \n"
						+ "  	from m_inventory mi3\n"
						+ "  	join m_inventoryline mi on(mi.m_inventory_id = mi3.m_inventory_id)\n"
						+ "  	where  mi3.m_requisition_id > 0 and mi3.docstatus in ('CO','CL') \n"
						+ "   group by mi3.m_requisition_id \n"
						+ " ) inventory on(inventory.m_requisition_id = requisition.m_requisition_id)\n"
						+ " where coalesce(reqQty,0)- coalesce(internaluseQty,0) > 0"
						+ ""
						+ ")as qtylist");
		 
		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;	
	}
}
