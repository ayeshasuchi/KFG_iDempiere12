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
import java.util.HashMap;
import java.util.Properties;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MBillChecking;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MUser;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.BillCheckAssignment;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.util.Callback;

public class WBillCheckAssignment extends BillCheckAssignment implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WBillCheckAssignment.class);

	private ArrayList m_selectionList = new ArrayList();
	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	String trxName = "WBillCheckAssignment"; 
	private int AD_Org_ID = 0;

	private String info = "";
	String Inv_Org_ID = "";


	
	//====================== Groupbox And Panel ======================
	
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();
	private Groupbox grpIssuePanel = new Groupbox();
	private Groupbox grpReceivePanel = new Groupbox();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	
	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();

	Row issueProductRow = null;
	Row issueProductColRow = null;
	
	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();
	
	Row rcvProductRow = null;
	Row rcvProductColRow = null;

	Panel parameterPanel = new Panel();
	Panel billPanel = new Panel();
	Panel issueDataListPanel = new Panel();
	Panel rcvDataListPanel = new Panel();

	//============================ Header Part PO Info============================

	private Label assignedByLabel = new Label("Assigned By");
	private Label assignedByField = new Label();
	
	private Label billSubmitDateLabel = new Label("Assign Date");
	private WDatetimeEditor billSubmitDateField = new WDatetimeEditor(); //=====changed on 17-02-2019
	
	private Label expectedDateLabel = new Label("Day");
	private WNumberEditor expectedDateField = new WNumberEditor();
	
	private Label billTypeLabel = new Label("Bill Type");
	private Listbox billTypeField = new Listbox();
	
	private Label assignedToLabel = new Label("Assigned To");
	private Listbox assignedToField = new Listbox();
	
	//============================ Header Part Challan Info============================


	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 

	int assignedBy_ID = 0;
	int assignedTo_ID=0;
	int bill_Type_ID=0;
	ArrayList bill_List=new ArrayList();
	ArrayList assign_List=new ArrayList();

	public WBillCheckAssignment() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			createSelectionPanel();
			createMainPanel();
			addReceiveLines();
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
		billSubmitDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {
				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}
			}
		}
		
		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		
		Caption caption = new Caption("PO Info");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpHeaderPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		
		assignedBy_ID = Env.getAD_User_ID(Env.getCtx());
		MUser usr=new MUser(Env.getCtx(),assignedBy_ID,null);
		String assignedBy=usr.getName();

		if(usr.getC_BPartner_ID() > 0){
			MBPartner bp=new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),null);
			assignedBy=bp.getValue()+"-"+bp.getName();
		}
		
		row1.appendCellChild(assignedByLabel.rightAlign(),1);
		row1.appendCellChild(assignedByField,2);
		assignedByField.setValue(assignedBy);
		assignedByField.setStyle("font-weight:bold");

		row1.appendCellChild(billSubmitDateLabel.rightAlign(),1);
		row1.appendCellChild(billSubmitDateField.getComponent(),1);
		billSubmitDateField.setReadWrite(false);
		
		row1.appendCellChild(expectedDateLabel.rightAlign(),1);
		row1.appendCellChild(expectedDateField.getComponent(),2);
		expectedDateField.setValue(new BigDecimal("12"));
		expectedDateField.addValueChangeListener(this);
		expectedDateLabel.setTooltip("Day To Calculate Expected Payment Date from Assign Date for displaying Bill List");
		
		
		
		row1.appendCellChild(billTypeLabel.rightAlign(),1);
		billTypeField.setRows(1);
		billTypeField.setMold("select");
		billTypeField.setStyle("width:75px");
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Supplier Payment"));
		list1.add(new KeyNamePair(2, "Advance Payment"));
		list1.add(new KeyNamePair(3, "MPF Payment"));
		
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		KeyNamePair[] billTypeFieldPair = retValue1;

		for (int i = 0; i < billTypeFieldPair.length; i++)
		{
			billTypeField.appendItem(billTypeFieldPair[i].getName(), billTypeFieldPair[i]);
		}
		billTypeField.addActionListener(this);
		row1.appendCellChild(billTypeField,1);
		
		row1.appendCellChild(assignedToLabel.rightAlign(),1);
		assignedToField.setRows(1);
		assignedToField.setMold("select");
		assignedToField.setStyle("width:100px");
		KeyNamePair[] forwardToPair = getForward(); ;

		for (int i = 0; i < forwardToPair.length; i++)
		{
			assignedToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
		}
		assignedToField.addActionListener(this);
		row1.appendCellChild(assignedToField,2);

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel


	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		//grpbillInfo.setStyle("height:14%; width:98%;  position:absolute; background:#FAF0E6; overflow:auto");
		//this.appendChild(grpbillInfo);
		
		//grpIssuePanel.setStyle("height:7%; width:98%;  position:absolute; top:30%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		//this.appendChild(grpIssuePanel);
		
		grpReceivePanel.setStyle("height:60%; width:98%;position:absolute; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				//addProductLines();
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	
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
		if(source == assignedToField){
			assignedTo_ID=0;								
			ListItem listitemproduct =assignedToField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				assignedTo_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == billTypeField){
			bill_Type_ID=0;								
			ListItem listitemproduct =billTypeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				bill_Type_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			addReceiveLines();
		}
		
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				//enableOK();
			}
		}
	} // actionPerformed

	public void addReceiveLines() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}
		
		m_selectionList.clear();
		bill_List.clear();
		assign_List.clear();
		
		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
			
		t = new Label("Select");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Organization");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Bill No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("PO No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Invoice No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		
		t = new Label("Bill Submit Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Expected Payment Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Bill Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		//t = new Label("Assigned To");
		//t.setStyle("font-weight:bold");
		//rcvProductColRow.appendChild(t);
		
		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Bill To Be Assigned";
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);
		
		bill_List=getBillToBeAssigned();
		for(int i=0;i<bill_List.size();i++){
			int billCheck_ID=(Integer)bill_List.get(i);
			addDisplay(i+1,billCheck_ID);
		}
	} // addBOMLines
	
	private ArrayList getBillToBeAssigned(){
		ArrayList data1=new ArrayList();
		int day = Integer.parseInt(((BigDecimal)expectedDateField.getValue()).toString());
		String sqlCondition="";
		String typeCondition="";;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		MUser usr=new MUser(Env.getCtx(),assignedBy_ID,null);
//		if(usr.getAD_Org_ID() == 1000110 ){	 //Panchagor Regional Office		 
//			//sqlCondition=" and AD_Org_ID in (1000141,1000028) ";
//			//sqlCondition=" and (case when billtype like '%MPF Payment%' then AD_Org_ID in (1000141,1000028,1000261) else true end)";
//			
//			//===Blocked by Shusmita on 2022-03-07 as discussed with reza bhai 
//			/*sqlCondition = " 	and (case when billtype like '%MPF Payment%' then \n" + 
//					"	( case when AD_Org_ID in (1000141,1000028,1000261) then \n" + 
//					"	(Select distinct AD_Org_ID from AD_User where AD_User_ID=(Select createdby from C_Order where C_Order_ID=T_Bill_Checking.C_Order_ID)) \n" + 
//					"	not in (Select AD_Org_ID from AD_Org where name in ('Rangpur Regional Office','Maize Purchase Center-Patgram','Maize Purchase Center-Gobindagonj','Maize Purchase Center-Teromile')) end )\n" + 
//					"else true end)";*/
//			//===Added by Shusmita on 2022-03-07 as discussed with reza bhai 
//			sqlCondition=" and (case when billtype like '%MPF Payment%' then AD_Org_ID in (1000141,1000401) else true end)"; //by ayesha @09may2022 1000401- Miraj Feed Mill (Rental) 
//
//		}
//		else if(usr.getAD_Org_ID() == 1000256 ){	//==Rangpur Regional Office		
//			//sqlCondition=" and AD_Org_ID in (1000141,1000028) ";
//			//sqlCondition=" and (case when billtype like '%MPF Payment%' then AD_Org_ID in (1000141,1000028,1000261) else true end)";
//			//===Blocked by Shusmita on 2022-03-07 as discussed with reza bhai 
//			/*sqlCondition = " 	and (case when billtype like '%MPF Payment%' then \n" + 
//					"	( case when AD_Org_ID in (1000141,1000028,1000261) then \n" + 
//					"	(Select distinct AD_Org_ID from AD_User where AD_User_ID=(Select createdby from C_Order where C_Order_ID=T_Bill_Checking.C_Order_ID)) \n" + 
//					"	in (Select AD_Org_ID from AD_Org where name in "
//					+ "('Rangpur Regional Office','Maize Purchase Center-Patgram','Maize Purchase Center-Gobindagonj','Maize Purchase Center-Teromile')) end )\n" + 
//					"else true end)";*/
//			//===Added by Shusmita on 2022-03-07 as discussed with reza bhai 
//			sqlCondition=" and (case when billtype like '%MPF Payment%' then AD_Org_ID in (1000028,1000261,1000378,1000379) else true end)"; //by ayesha @16may2022 Contract Maize Farming-Parulia and Contract Maize Farming-Tister Bazar
//
//		}
//		else if(usr.getAD_Org_ID() == 1000267 ){	//==Gazipur Regional Office		
//			//===Added by Shusmita on 2025-04-09 as discussed with reza bhai 
//			sqlCondition=" and (case when billtype like '%MPF Payment%' then AD_Org_ID in (1000469) else true end)"; 
//
//		}
//		else if(usr.getAD_Org_ID() == 1000128 ){ //=="Kazi Farms Head Office"
//			//sqlCondition=" and AD_Org_ID not in (1000141,1000028) ";
//			sqlCondition=" and (case when billtype like '%MPF Payment%' then AD_Org_ID not in (1000141,1000028,1000261,1000401,1000378,1000379,1000469) else true end) "; //by ayesha @16may2022 ,1000401,1000378,1000379
//
//		}
//		else{
//			//sqlCondition=" and AD_Org_ID not in (1000141,1000028) ";
//			sqlCondition=" and (case when billtype like '%MPF Payment%' then false else true end) ";
//
//		}
		
		//2025-05-28 added by shanzida
		Inv_Org_ID = getInvOrgID(usr.getAD_Org_ID());
		sqlCondition=" and (case when billtype like '%MPF Payment%' then AD_Org_ID in ("+Inv_Org_ID+") else true end)";

		//2025-05-28 end
		
		if(bill_Type_ID > 0){
			if(bill_Type_ID == 1){
				typeCondition=" and billtype like '%Supplier Payment%' ";
			}
			if(bill_Type_ID == 2){
				typeCondition=" and billtype like '%Advance Payment%' ";
			}
			if(bill_Type_ID == 3){
				typeCondition=" and billtype like '%MPF Payment%' ";
			}
		}

		String sql = "Select T_Bill_Checking_ID from T_Bill_Checking where Confirm = 'Y' "
				+ "	and (assignedBy_ID is null and assignDate is null) and rdy_paymnt='N' "
				+ "	and T_Bill_Checking.e_payment_date <= now()+ "+day
				+ " "+sqlCondition+" "+typeCondition
				+ " order by e_payment_date ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				//data1.add(rs.getInt(1));
				//======Taken by shusmita on 2020-07-15 
				/*added by priyanka*/
				if(rs.getInt(1)>0)
				{
					X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),rs.getInt(1),null);
					MUser Submittedusr=new MUser(Env.getCtx(),billCheck.getSubmitted_By_ID(),null);
					//=====Added by shusmita on 2020-07-20
					if(billCheck.getbillType() != null && billCheck.getbillType().contains("MPF Payment")) {
						data1.add(rs.getInt(1));
					}
					else {
						if(Submittedusr.getAD_Org_ID() == usr.getAD_Org_ID())
						{
							data1.add(rs.getInt(1));
						}
					}
				}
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
		return data1;
	}


	private void addDisplay(int slno,int billCheck_ID) {

		rcvProductColRow = rcvProductRows.newRow();

		Label slnlabel = new Label(""+slno);
		slnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(slnlabel,1);
		

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		rcvProductColRow.appendCellChild(cb,1);
		
		MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);

		MOrg org=new MOrg(Env.getCtx(),bill.getAD_Org_ID(),null); 
		Label orglabel = new Label(org.getName());
		orglabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(orglabel,2);
		
		String billType="";
		if(bill.getbillType() != null && !bill.getbillType().equals("")){
			billType="["+bill.getbillType()+"]";
		}
		Label billNolabel = new Label(bill.getBill_Number()+billType);
		billNolabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billNolabel,2);
		
		String ordrNo="";
		if(bill.getC_Order_ID() > 0){
			MOrder ordr=new MOrder(Env.getCtx(),bill.getC_Order_ID(),null);
			ordrNo=ordr.getDocumentNo();
		}
		Label polabel = new Label(ordrNo);
		polabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(polabel,2);
		
		String invNo="";
		if(bill.getC_Invoice_ID() > 0){
			MInvoice inv=new MInvoice(Env.getCtx(),bill.getC_Invoice_ID(),null);
			invNo=inv.getDocumentNo();
		}
		Label invlabel = new Label(invNo);
		polabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(invlabel,2);
		
		MBPartner bp=new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),null);

		Label bplabel = new Label(bp.getValue()+"-"+bp.getName());
		polabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bplabel,2);
		
		Label billSubmitDatelabel = new Label(""+bill.getB_Submit_date());
		billSubmitDatelabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billSubmitDatelabel,2);
		
		Label expectedPayDatelabel = new Label(""+bill.getE_Payment_date());
		expectedPayDatelabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(expectedPayDatelabel,2);
		
		Label billAmtlabel = new Label(""+bill.getAmount());
		billAmtlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billAmtlabel,2);
		
		/*Listbox assignedToField = new Listbox();
		assignedToField.setRows(1);
		assignedToField.setMold("select");
		assignedToField.setStyle("width:100px");
		KeyNamePair[] forwardToPair = getForward(); ;

		for (int i = 0; i < forwardToPair.length; i++)
		{
			assignedToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
		}
		rcvProductColRow.appendChild(assignedToField);
		
		assign_List.add(assignedToField);*/
	} // addDisplay
	
	private KeyNamePair[] getForward ()
	{
		String sql = "";
	
		sql =   " Select 	distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " from 	T_DocWiseSupervisor ds"
				+ " join AD_User usr on (usr.AD_User_ID = ds.AD_User_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
				+ " where 	C_DocType_ID=(Select C_DocType_ID from C_DocType where name = 'Bill Checking')"
				+ " and ds.AD_User_ID not in (Select distinct supervisor_id from  T_DocWiseSupervisor where supervisor_id is not null "
				+ " and isActive='Y' and  C_DocType_ID=(Select C_DocType_ID from C_DocType where name = 'Bill Checking'))"
				+ " and ds.isActive='Y' "
				+ " and ds.supervisor_id = "+assignedBy_ID
				;		
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try {
			
			if(bill_List == null || bill_List.size() <= 0){
				FDialog.error(m_WindowNo, form, "Error","No Data To Save.");
				return;
			}
			if(assignedTo_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","Please Select Assigned To Field .");
				return;
			}
			
			boolean atLeastOneSelected=false;
			for(int i=0;i<bill_List.size();i++){
				int billCheck_ID=(Integer)bill_List.get(i);				
				X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),billCheck_ID,null);
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					atLeastOneSelected=true;
					
					if(billCheck.getChecked_By_ID() > 0){
						MUser usr=new MUser(Env.getCtx(),billCheck.getChecked_By_ID(),null);
						FDialog.error(m_WindowNo, form, "Error","This bill [ "+billCheck.getBill_Number()+"] is already assigned to user : "+usr.getName());
						return;
					}
				}
				
				
				/*int Checked_By_ID=0;								
				ListItem listitemproduct =( (Listbox)assign_List.get(i)).getSelectedItem();
				Object productFieldvalue =null;
				KeyNamePair productFieldKeyNamePair = null;
				if (listitemproduct != null)
				{
					productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
					productFieldvalue= productFieldKeyNamePair.getKey();
					Checked_By_ID=Integer.valueOf( productFieldvalue+"").intValue();
				}
				
				if(Checked_By_ID <= 0){
					FDialog.error(m_WindowNo, this, "Error","Please Select Assigned To Field For Bill :"+billCheck.getBill_Number());
					return;
				}*/
			}
			if(atLeastOneSelected == false){
				FDialog.error(m_WindowNo, form, "Error","No Bill is selected to be assigned.");
				return;
			}
			try {
				FDialog.ask(m_WindowNo, form,"", "Do you want to save ?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									cmd_save();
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
			} 
			catch (Exception e) {
				
			}


		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
		}
	}	
	

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	private void cmd_save() throws Exception {
		
		for(int i=0;i<bill_List.size();i++){
			int billCheck_ID=(Integer)bill_List.get(i);				
			X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),billCheck_ID,null);
			if (isSelectionSelected(m_selectionList.get(i)))
			{				
				if(billCheck.getChecked_By_ID() > 0){
					MUser usr=new MUser(Env.getCtx(),billCheck.getChecked_By_ID(),null);
					FDialog.error(m_WindowNo, form, "Error","This bill [ "+billCheck.getBill_Number()+"] is already assigned to "+usr.getName());
					return;
				}
			}
		}

		Timestamp assign_Date=new Timestamp(System.currentTimeMillis());//(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date"); //(Timestamp)billSubmitDateField.getValue();

		Boolean iscommit=true;
		iscommit=true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBillCheckAssignment"), true);
			System.out.println("WBillCheckAssignment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				for(int i=0;i<bill_List.size();i++){
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						/*int Checked_By_ID=0;								
						ListItem listitemproduct =( (Listbox)assign_List.get(i)).getSelectedItem();
						Object productFieldvalue =null;
						KeyNamePair productFieldKeyNamePair = null;
						if (listitemproduct != null)
						{
							productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
							productFieldvalue= productFieldKeyNamePair.getKey();
							Checked_By_ID=Integer.valueOf( productFieldvalue+"").intValue();
						}*/
						
						int billCheck_ID=(Integer)bill_List.get(i);				
						X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),billCheck_ID,get_TrxName());
						billCheck.setassignedBy_ID(assignedBy_ID);
						billCheck.setassignDate(assign_Date); //
						billCheck.setChecked_By_ID(assignedTo_ID);//Checked_By_ID
	
						
						if(!billCheck.save()){
							info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
							iscommit=false;
						}
					}
				}
				
				if (iscommit==true) {
					trx.commit();
					try {
						clear();
						//SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}					
					//FDialog.info(m_WindowNo, this, "Assignement Saved Successfully.");

				}
				else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						//FDialog.info(m_WindowNo, this, "info", info+ e1.getMessage());
					}
					//System.out.println("Transaction has rollbacked");
					iscommit=false;
					info =info+ "<br><font color=red>Error: Transaction has rollbacked. Document Not Saved. Please try again.</font>";
					//FDialog.info(m_WindowNo, this, "info", info);
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				//System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				iscommit=false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				//FDialog.info(m_WindowNo, this, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			//System.out.println("Excep" + e.getMessage());
			//System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, this, info);
			//System.out.println("Role backed ");
			iscommit=false;
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			//FDialog.info(m_WindowNo, this, "info", info);
			
		} finally {
			if (trx != null)
				trx.close();
			
			set_TrxName(null);
			if(iscommit) {
				FDialog.info(m_WindowNo, form, "Assignement Saved Successfully.");
			}
			else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}		
	}

	private void clear(){
		assignedTo_ID=0;
		assignedToField.setValue(null);
		addReceiveLines();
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
		if (value == null) {
			AD_Org_ID = 0;
		} 
		else {

			if (((String) name).equals("Number")) {
				addReceiveLines();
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

	public ADForm getForm() {
		return form;
	}
	//2025-05-28 added by shanzida
	
	private String getInvOrgID(int Org_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String inv_org_ID = null;
		//Org_ID=1000256;
		sql = new StringBuffer("");
		sql.append("select string_agg(inv_org_id::text,',') from T_BillCheck_Org "
				+ " where isactive ='Y' and bill_type ='MPF_Payment' and Ad_client_id=" + AD_Client_ID
				+ " AND bill_org_id =" +Org_ID+ "");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				inv_org_ID = rs.getString(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return inv_org_ID;
	} 

}
