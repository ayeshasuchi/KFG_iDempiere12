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

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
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
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBillChecking;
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
import org.sysnova.webui.factory.CreateBillPayment;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.adempiere.util.Callback;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;

public class WCreateBillPayment extends CreateBillPayment implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public ADForm getForm() {
	return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCreateBillPayment.class);

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_PaymentList = new ArrayList();

	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	String trxName = "WCreateBillPayment"; 
	private int AD_Org_ID = 0;

	private String info = "";


	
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

	private Label assignedByLabel = new Label("Received By");
	private Label assignedByField = new Label();
	
	private Label billSubmitDateLabel = new Label("Receive Date");
	private WDateEditor billSubmitDateField = new WDateEditor();
	
	private Label expectedDateLabel = new Label("Day");
	private WNumberEditor expectedDateField = new WNumberEditor();
	
	//============================ Header Part Challan Info============================


	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 

	int assignedBy_ID = 0;
	ArrayList bill_List=new ArrayList();
	ArrayList button_List=new ArrayList();
	ArrayList rejectbutton_List=new ArrayList();

	public WCreateBillPayment() {
		initForm();
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo
	 *            window
	 * @param frame
	 *            parent frame
	 */

	protected void initForm() {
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
	} // init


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
		row1.appendCellChild(assignedByField,1);
		assignedByField.setValue(assignedBy);
		assignedByField.setStyle("font-weight:bold");

		row1.appendCellChild(billSubmitDateLabel.rightAlign(),1);
		row1.appendCellChild(billSubmitDateField.getComponent(),1);
		billSubmitDateField.setReadWrite(false);
		
		//row1.appendChild(expectedDateLabel.rightAlign());
		//row1.appendChild(expectedDateField.getComponent());
		//expectedDateField.setValue(new BigDecimal("12"));
		//expectedDateField.addValueChangeListener(this);
		//expectedDateLabel.setTooltip("Day To Calculate Expected Payment Date from Assign Date for displaying Bill List");

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel


	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("width:99%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		//grpbillInfo.setStyle("height:14%; width:98%;  position:absolute; background:#FAF0E6; overflow:auto");
		//form.appendChild(grpbillInfo);
		
		//grpIssuePanel.setStyle("height:7%; width:98%;  position:absolute; top:30%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		//form.appendChild(grpIssuePanel);
		
		grpReceivePanel.setStyle("height:75%; width:99%;position:absolute; background:#FDF5E6 ;overflow:auto");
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
		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 
		else if(source instanceof Button){
			for(int i=0;i<button_List.size();i++){
				Button btn=(Button)button_List.get(i);
				Button rbtn=(Button)rejectbutton_List.get(i);
				
				if(source==btn){
					int billCheck_ID=(Integer)bill_List.get(i);
					MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);
					if(bill.isAdvancePayment() && bill.getC_Order_ID() > 0){
						int poInv_ID=getPOInv(bill.getC_Order_ID());
						if(poInv_ID > 0){
							FDialog.error(m_WindowNo, form, "Error","Advance Payment can not be done, because given order has already invoice.");
							return;
						}
					}
					new WBillPaymentAndAllocation(m_WindowNo,billCheck_ID);
					addReceiveLines();
				}
				else {
					if(source==rbtn){
						int billCheck_ID=(Integer)bill_List.get(i);
						MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);
						new WBillRejectFromTreasury(m_WindowNo,billCheck_ID);
						addReceiveLines();
					}
				}
			}
		}
		else if(source instanceof Textbox){
			for(int i=0;i<m_PaymentList.size();i++){
				Textbox tb=(Textbox)m_PaymentList.get(i);
				if(source==tb){
					int billCheck_ID=(Integer)bill_List.get(i);
					MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);
					String payDocNo=tb.getValue();
					if(payDocNo != null && !payDocNo.equals("")){
						
						if(bill.isAdvancePayment() && bill.getC_Order_ID() > 0){
							int poInv_ID=getPaymentDocValidtion(bill.getC_BPartner_ID(),payDocNo,bill.getC_Order_ID());
							if(poInv_ID > 0){
								FDialog.error(m_WindowNo, form, "Error","Please Enter a Valid Payment Document Number.");
								return;
							}
						}
					}
					else{
						FDialog.error(m_WindowNo, form, "Error","Enter Valid Payment Document No. Bill No : "+bill.getBill_Number());
						return;
					}
				}
			}
			
		}

		else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				//enableOK();
			}
		}
	} // actionPerformed
	
	private int getPOInv (int order_id)
	{
		int invID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " Select distinct inv.C_Invoice_ID"
				+ " from C_Order po"
				+ " join C_Invoice inv on (po.C_Order_ID=inv.C_Order_ID)"
				+"  join C_Doctype dt on (dt.C_Doctype_ID=inv.C_Doctype_ID) "
				+ " Where inv.docstatus in ('CO','CL') and dt.docbasetype='API' and po.C_Order_ID="+order_id
				+ " and inv.C_Order_ID="+order_id
				;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				invID=rs.getInt(1);
				if(invID > 0) break;
			}
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return invID;
	}
	
	private int getPaymentDocValidtion (int bp_id,String payDocNo,int C_Order_ID)
	{
		int payment_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " Select C_Payment_ID"
				+ " from C_Payment "
				+ " Where docstatus in ('CO','CL') and isReceipt='N' and C_BPartner_ID="+bp_id
				+ " and UPPER(DocumentNo)=UPPER('"+payDocNo+"')"
				+ " and (C_Order_ID is null or C_Order_ID = "+ C_Order_ID +")"
				;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				payment_ID=rs.getInt(1);
			}
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return payment_ID;
	}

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
		button_List.clear();
		rejectbutton_List.clear();
		
		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		/*Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendChild(t);*/

		Label t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("PO Org");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);

		t = new Label("PO No");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendChild(t);
		
		t = new Label("Ltd. Org");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);

		t = new Label("Bank Account");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Bill No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Bill Submit Date");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendChild(t);
		
		t = new Label("Expected Payment Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Bill Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Deduction Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Actual Pay Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Create Payment");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		

		t = new Label("Reject");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Already Paid");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Payment DocumentNo");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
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
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = "Select T_Bill_Checking_ID from T_Bill_Checking where docstatus in ('CO','CL') and (rcvByTreasury_Date is not null) "
				+ " and ispaymentcreated='N' "
				+ " and treasuryAssignTo_ID = "+assignedBy_ID
				+ " order by E_Payment_date,ad_org_id ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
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
	
	private BigDecimal getActualBillAmount(int billCheck_ID){
		BigDecimal actualAmt=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		//String sql = "Select sum(paymentamt)-sum(coalesce(allocatedVAT_Amt,0)+coalesce(allocatedTax_Amt,0)+coalesce(allocatedOther_Amt,0)) from T_Bill_MR where T_Bill_Checking_ID="+billCheck_ID;
		String sql = "Select sum(paymentamt) from T_Bill_MR where T_Bill_Checking_ID="+billCheck_ID;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if(rs.getBigDecimal(1) != null)
					actualAmt=rs.getBigDecimal(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return actualAmt;
	}


	private void addDisplay(int slno,int billCheck_ID) {

		rcvProductColRow = rcvProductRows.newRow();

		/*Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		rcvProductColRow.appendChild(cb);*/
		
		Label slnlabel = new Label(""+slno);
		slnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(slnlabel,1);
		
		MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);
		MOrder ordr=new MOrder(Env.getCtx(),bill.getC_Order_ID(),null);
		MOrg org=new MOrg(Env.getCtx(),bill.getAD_Org_ID(),null);

		Label porglabel = new Label(org.getName());
		porglabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(porglabel,1);
		
		MBPartner bp=new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),null);

		Label bplabel = new Label(bp.getValue()+"-"+bp.getName());
		bplabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bplabel,1);
		
		Label polabel = new Label(ordr.getDocumentNo());
		polabel.setStyle("font-size: 13px");
		//rcvProductColRow.appendChild(polabel);
		
		int ltdOrg_ID = getTrxOrg(billCheck_ID);
		if(ltdOrg_ID == 0)
			ltdOrg_ID=bill.getAD_Org_ID();
		
		MOrg lorg=new MOrg(Env.getCtx(),ltdOrg_ID,null);

		Label lorglabel = new Label(lorg.getName());
		lorglabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(lorglabel,1);
		
		int bankAcc_ID = bill.getC_BankAccount_ID();		
		MBankAccount bnc=new MBankAccount(Env.getCtx(),bankAcc_ID,null);
		MBank bnk=new MBank(Env.getCtx(),bnc.getC_Bank_ID(),null);

		Label bnclabel = new Label(bnk.getName()+"-"+bnc.getAccountNo());
		bnclabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bnclabel,1);
		
		String billType="";
		if(bill.getbillType()!=null && !bill.getbillType().equals("")){
			if(bill.getbillType().contains(" ")){
				String splitpart[]=bill.getbillType().split(" ");
				billType=" ["+splitpart[0]+"]";
			}
		}
		
		Label billNolabel = new Label(bill.getBill_Number()+billType);
		billNolabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billNolabel,1);		

		Label billSubmitDatelabel = new Label(""+bill.getB_Submit_date());
		billSubmitDatelabel.setStyle("font-size: 13px");
		//rcvProductColRow.appendChild(billSubmitDatelabel);
		
		Label expectedPayDatelabel = new Label(""+bill.getE_Payment_date());
		expectedPayDatelabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(expectedPayDatelabel,1);
		
		Label billAmtlabel = new Label(""+bill.getAmount());
		billAmtlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billAmtlabel,1);
		
		BigDecimal deductionAmt=bill.getDeductedAdvancedamount().add(bill.getDeductedTaxAmount()).add(bill.getDeductedVatamnt()).add(bill.getPurchase_Amt()); //===.add(bill.getsDeductedTaxAmount())
		Label billDeductionlabel = new Label(""+deductionAmt);
		billDeductionlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billDeductionlabel,1);

		if(bill.isAdvancePayment()){
			Label actualBilllabel = new Label(""+bill.getnet_payable());
			actualBilllabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(actualBilllabel,1);
		}
		else{
			Label actualBilllabel = new Label(""+bill.getnet_payable()); //================02-07-2019 after live getActualBillAmount(billCheck_ID)
			actualBilllabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(actualBilllabel,1);
		}
		
		Button createPaymentButton=new Button("Create Payment");
		rcvProductColRow.appendCellChild(createPaymentButton,2);
		String tooltiptext="Press this button to Create Payment of this Bill.";
		createPaymentButton.setTooltiptext(tooltiptext);
		createPaymentButton.addActionListener(this);
		//createPaymentButton.setWidth("40px");
		createPaymentButton.setStyle("font-weight:bold;color:blue");;
		button_List.add(createPaymentButton);
		
		Button rejectButton=new Button("Reject");
		rcvProductColRow.appendCellChild(rejectButton,1);
		String tooltiptext1="Press this button to reject this Bill.";
		rejectButton.setTooltiptext(tooltiptext1);
		rejectButton.addActionListener(this);
		rejectButton.setWidth("70px");
		rejectButton.setStyle("font-weight:bold;color:blue");;
		rejectbutton_List.add(rejectButton);
		
		
		//===============Added on 2019-10-05 by Shusmita
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(false);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		rcvProductColRow.appendCellChild(cb,1);
		
		Textbox payDocBox = new Textbox();
		payDocBox.setEnabled(true);
		payDocBox.addEventListener(Events.ON_CHANGE, this);	
		m_PaymentList.add(payDocBox);
		rcvProductColRow.appendCellChild(payDocBox,1);
		payDocBox.setWidth("80px");
		
		if(bill.isAdvancePayment() && bill.getC_Order_ID() > 0){
			int poInv_ID=getPOInv(bill.getC_Order_ID());
			if(poInv_ID > 0){
				cb.setEnabled(true);
			}
		}
		//===============End by Shusmita on 2019-10-05 
		
	} // addDisplay
	
	private int getTrxOrg(int T_Bill_Checking_ID)
	{
		int ltdOrg_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		/*String sql = " Select io.parent_org_id from T_Bill_Checking m "
				  +	" join AD_Org o on (o.AD_Org_ID=m.AD_Org_ID) "
				  +	" join AD_OrgInfo io on (o.AD_Org_ID=io.AD_Org_ID) "
				  +	" where T_Bill_Checking_ID = "+T_Bill_Checking_ID+" ";*/
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		MBillChecking billCheck=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
		
		String sql=" select ad_org_id from ad_org where ad_org_id=(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ("
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+billCheck.getAD_Org_ID()
				+ " UNION"
				+ " SELECT org.ad_org_id, org.parent_org_id"
				+ " FROM"
				+ " included_ad_orginfo orgr"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))"
				+ " SELECT ad_org_id"
				+ " FROM included_ad_orginfo"
				+ " WHERE parent_org_id is null"
				+ " ) ";
		
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ltdOrg_ID=rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return ltdOrg_ID;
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
			
			Boolean isSelected=false;
			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isSelected=true;
					Textbox tb=(Textbox)m_PaymentList.get(i);
					int billCheck_ID=(Integer)bill_List.get(i);
					MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);
					String payDocNo=tb.getValue();
					if(payDocNo != null && !payDocNo.equals("")){
						
						if(bill.isAdvancePayment() && bill.getC_Order_ID() > 0){
							int poInv_ID=getPaymentDocValidtion(bill.getC_BPartner_ID(),payDocNo,bill.getC_Order_ID());
							if(poInv_ID <= 0){
								FDialog.error(m_WindowNo, form, "Error","Please Enter a Valid Payment Document Number. Bill No : "+bill.getBill_Number());
								return;
							}
						}
					}
					else{
						FDialog.error(m_WindowNo, form, "Error","Enter Valid Payment Document No. Bill No : "+bill.getBill_Number());
						return;
					}					
				}
			}
			
			if(!isSelected){
				FDialog.error(m_WindowNo, form, "Error","No Selected Bill is found to be saved.");
				return;
			}
			
			try {
				FDialog.ask(m_WindowNo, form,"", "Do You Want To Save ?", new Callback<Boolean>() {
					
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
//
//			boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Save?");
//			if (ask) 
//			{
//				cmd_save();
//			} 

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

		Timestamp assign_Date=(Timestamp)billSubmitDateField.getValue();

		Boolean iscommit=true;
		iscommit=true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WCreateBillPayment"), true);
			System.out.println("WCreateBillPayment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				for(int i=0;i<m_selectionList.size();i++){
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						int billCheck_ID=(Integer)bill_List.get(i);	
						Textbox tb=(Textbox)m_PaymentList.get(i);
						MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,get_TrxName());
						String payDocNo=tb.getValue();

						int C_Payment_ID=getPaymentDocValidtion(billCheck.getC_BPartner_ID(),payDocNo,billCheck.getC_Order_ID());
						billCheck.setisPaymentCreated(true);
						billCheck.setC_Payment_ID(C_Payment_ID);
						billCheck.setisAlreadyPaid(true);
						if(!billCheck.save()){
							info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
							iscommit=false;
						}
						else {
							info=info+" Bill No : "+billCheck.getBill_Number()+" updated successfully.";
						}
					}
				}
				
				if (iscommit==true) {
					trx.commit();
					try {
						SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}					
					FDialog.info(m_WindowNo, form, info);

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
					//info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					FDialog.info(m_WindowNo, form, "info", info);
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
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
			//FDialog.info(m_WindowNo, form, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} finally {
			if (trx != null)
				trx.close();
			set_TrxName(null);
		}		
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

	

}
