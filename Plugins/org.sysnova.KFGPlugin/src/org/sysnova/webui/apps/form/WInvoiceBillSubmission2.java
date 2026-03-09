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
import java.util.Date;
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
import org.compiere.model.MBPartner;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MUser;
import org.compiere.model.X_T_PurchaseBillSubline;
import org.compiere.model.X_T_PurchaseBillSubmission;
import org.compiere.process.ProcessInfo;

import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.webui.factory.BillSubmission;
import org.sysnova.webui.factory.InvoiceBillSubmission2;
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

public class WInvoiceBillSubmission2 extends InvoiceBillSubmission2 implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

private CustomForm form = new CustomForm();
int m_WindowNo=form.getWindowNo();

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WInvoiceBillSubmission2.class);

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList challanList = new ArrayList();
	ArrayList<Vector<Object>> objItemsList = new ArrayList<Vector<Object>>();
	Label dynRowInvoice=new Label("");
	
	Label dynRowDateInvoice=new Label("");
	Label dynRowAmountInvoice=new Label("");
	Label dynRowUnallocatAmtInv=new Label("");
	Label totalLinesLBL =new Label("");
	
	ArrayList objItemList = new ArrayList();

	private ArrayList selectionList = new ArrayList();

	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;
	String invno = null;
	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	String trxName = "WInvoiceBillSubmission"; 
	private int AD_Org_ID = 0;
	private int C_BPartner_ID = 0;
	boolean isEmployee = false;
	int existinvoice_id = 0;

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
	
	Rows rowsDynSelection = null;
	Row row1DynSelection = null;
	
	Grid issueProductLayout = new Grid();
	//Rows issueProductRows = issueProductLayout.newRows();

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
	
	Label Selectlabel = new Label("Select");
	Label InvoiceTitleLabel = new Label("Invoice No");

	//============================ Header Part PO Info============================
	//private Label advancePaymentLabel = new Label("Advance Payment");
	//private Checkbox advancePaymentField = new Checkbox();
	
	//private Label withoutPoLabel = new Label("Without PO");
	//private Checkbox withoutPoBox = new Checkbox();
	
	private Label purchaseNoLabel = new Label("PO No");
	private Textbox purchaseNoField= new Textbox();

	private Label pOrgLabel = new Label("Org");
	private Label pOrgField = new Label();
	
	private Label bpLabel = new Label("Supplier");
	private Label bpField = new Label();
	
	private Label dateOrderLabel = new Label("PO Date");
	private Label dateOrderField = new Label();
	
	private Label poTotalLabel = new Label("PO Value");
	private Label poTotalField = new Label();
	
	//============================ Header Part Bill Submission Info============================
	private Label billNoLabel = new Label("Bill No");
	private Textbox billNoField= new Textbox();
	
	private Label vatDeductionLabel = new Label("VAT Challan");
	private Listbox vatDeductionField = new Listbox();
	
	//private Label taxDeductionLabel = new Label("Tax Deduction");
	//private Listbox taxDeductionField = new Listbox();
	
	private Label submittedByLabel = new Label("Received By");
	private Label submittedByField = new Label();
	
	private Label billAmountLabel = new Label("Bill Value");
	private WNumberEditor billAmountField = new WNumberEditor();
	
	private Label confirmLabel = new Label("Confirm");
	private Checkbox confirmField = new Checkbox();
	
	private Label billSubmitDateLabel = new Label("Submission Date");
	private WDateEditor billSubmitDateField = new WDateEditor();
	
	
	private WSearchEditor bpartnerSearch = null;
	
	//============================ Header Part Challan Info============================

	private Label challanLabel = new Label("Invoice No");
	private Listbox InvoiceField = new Listbox();

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	
	private Label forwardToLabel = new Label("Forward To");
	private Listbox forwardToField = new Listbox();
//============Ayesha	
/*	private Label attachmentLabel = new Label("Document attached in OpenKM");
	private Checkbox attachmentField = new Checkbox();
*/	
	//============Ayesha
	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 
	int C_Order_ID = 0;
	int supplierChallanCheck_ID = 0;
	int vatCheck_ID = 0;
	int taxCheck_ID = 0;
	int forwardTo_ID = 0;
	int orgID = 0;
	int T_Bill_Checking_ID = 0;
	
	private ArrayList invoicelist = new ArrayList();
	private Groupbox BtnGroupbox = new Groupbox();
	Button attachmentBtn=null;
	
	private Label reqCommentLabel = new Label("Remarks");
	private Textbox reqCommentField= new Textbox();

	public WInvoiceBillSubmission2() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			/*int StatusID = getStatusID();
			if (StatusID == 0) {
				String sms = "Don't Login with * Organization.";
				FDialog.warn(m_WindowNo, sms, "Error");
				return;
			} 
			else 
			{
				createSelectionPanel();
				createMainPanel();
			}*/
			createSelectionPanel();

			createMainPanel();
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
		billSubmitDateField.setValue(new Timestamp(System.currentTimeMillis())); //Env.getContextAsDate(Env.getCtx(), "#Date")
 
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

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
		setOrgID(AD_Org_ID);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		
		wareHouseLabel.setValue("WareHouse");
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
	
		row1.appendCellChild(purchaseNoLabel.rightAlign(),1);
		purchaseNoField.setStyle("width:100px");
		row1.appendCellChild(purchaseNoField,2);
		purchaseNoLabel.setStyle("font-weight:bold");
		purchaseNoField.addEventListener(Events.ON_CHANGE, this);
		purchaseNoField.addEventListener(Events.ON_OK, this);

		row1.appendCellChild(pOrgLabel .rightAlign(),1);
		//row1.appendChild(pOrgField); //=======Blocked by shusmita on 04-08-2019
		row1.appendCellChild(orgField.getComponent(),4);
		orgField.setReadWrite(false);
		pOrgLabel.setStyle("font-weight:bold");

		row1.appendCellChild(bpLabel .rightAlign(),1);
		row1.appendCellChild(bpField,4);
		bpLabel.setStyle("font-weight:bold");

		row1.appendCellChild(dateOrderLabel.rightAlign(),1);
		row1.appendCellChild(dateOrderField,3);
		dateOrderLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(poTotalLabel.rightAlign(),1);
		row1.appendCellChild(poTotalField,2);
		poTotalLabel.setStyle("font-weight:bold");

		grpHeaderPanel.appendChild(caption);
		
		Caption title = new Caption("Bill Submission Info");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:100%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);
		
		productColRow = productRows.newRow();
		
//		productColRow.setSpans("1,1,1,1,1,1,1,3");
		productColRow.setStyle("background:#F5F5F5");

		//expectedPayDateField.setReadWrite(false);
		bpartnerSearch.setVisible(false);
		
		/*
		productColRow.appendCellChild(billNoLabel.rightAlign(),1);
		productColRow.appendCellChild(billNoField,2);
		billNoField.addEventListener(Events.ON_CHANGE, this);
		billNoField.addEventListener(Events.ON_OK, this);
		billNoLabel.setStyle("font-weight:bold");
		*/
		
		billSubmitDateLabel.setStyle("font-weight:bold");
		vatDeductionLabel.setStyle("font-weight:bold");

		productColRow.appendCellChild(billSubmitDateLabel.rightAlign(),1);
		productColRow.appendCellChild(billSubmitDateField.getComponent(),2);
		//billSubmitDateField.setReadWrite(false);
		
		forwardToLabel.setStyle("font-weight:bold");
		
		productColRow.appendCellChild(forwardToLabel.rightAlign(),1);
		productColRow.appendCellChild(forwardToField,1);
		forwardToField.setRows(1);
		forwardToField.setMold("select");
		forwardToField.setStyle("width:75px");
		forwardToField.addActionListener(this);
		
		
		
		productColRow.appendCellChild(vatDeductionLabel.rightAlign(),1);
		productColRow.appendCellChild(vatDeductionField,2);
		
		vatDeductionField.setRows(1);
		vatDeductionField.setMold("select");
		vatDeductionField.setStyle("width:100px");
		KeyNamePair[] vatDeductionPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Submitted"));
		list1.add(new KeyNamePair(2, "Not Submitted")); //Applicable
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		vatDeductionPair=retValue1;

		for (int i = 0; i < vatDeductionPair.length; i++)
		{
			vatDeductionField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
		}
		vatDeductionField.addActionListener(this);
		
		//productColRow = productRows.newRow();

		int user_id=Env.getAD_User_ID(Env.getCtx());
		MUser usr=new MUser(Env.getCtx(),user_id,null);
		
		productColRow.appendCellChild(submittedByLabel.rightAlign(),1);
		productColRow.appendCellChild(submittedByField,1);
		submittedByField.setValue(usr.getName());
		submittedByLabel.setStyle("font-weight:bold");
		
		productColRow.appendCellChild(billAmountLabel.rightAlign(),1);
		productColRow.appendCellChild(billAmountField.getComponent(),1);
		billAmountField.addValueChangeListener(this);
		billAmountLabel.setStyle("font-weight:bold");
		
		productColRow = productRows.newRow();
		
		productColRow.appendCellChild(reqCommentLabel.rightAlign(),1);
		productColRow.appendCellChild(reqCommentField,10);
		reqCommentLabel.setStyle("font-weight:bold");
		reqCommentField.setStyle("width:100%");
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	private void AddDisplayHder() {
		
		if (rowsDynSelection != null) {
			rowsDynSelection.getChildren().clear();
		}
		if (row1DynSelection != null) {
			row1DynSelection.getChildren().clear();
		}		
		if (issueDataListPanel != null) {
			issueDataListPanel.getChildren().clear();
		}
		if (issueProductLayout != null) {
			issueProductLayout.getChildren().clear();
		}
		
		Caption title1 = new Caption("Invoice");
		grpIssuePanel.getChildren().clear();
		grpIssuePanel.appendChild(title1);
		grpIssuePanel.appendChild(issueDataListPanel);
		grpIssuePanel.setStyle("height:98%; width:100%; "); //overflow:auto
		issueDataListPanel.setVisible(true);
		issueDataListPanel.setStyle("height:50%; width:100%; overflow:auto");
		issueDataListPanel.appendChild(issueProductLayout);
		rowsDynSelection = issueProductLayout.newRows();
		row1DynSelection = rowsDynSelection.newRow();
		
		Label select = new Label("Select");
		row1DynSelection.appendCellChild(select,1);
		select.setStyle("font-weight:bold");
		
		select = new Label("Invoice");
		row1DynSelection.appendCellChild(select,1);
		dateOrderLabel.setStyle("font-weight:bold");
		select.setStyle("font-weight:bold");
		
		select = new Label("Bill NO");
		row1DynSelection.appendCellChild(select,1);
		dateOrderLabel.setStyle("font-weight:bold");
		select.setStyle("font-weight:bold");
		
		select = new Label("Invoice Date");
		row1DynSelection.appendCellChild(select,1);
		dateOrderLabel.setStyle("font-weight:bold");
		select.setStyle("font-weight:bold");
		
		select = new Label("Invoice Amount");
		row1DynSelection.appendCellChild(select,1);
		dateOrderLabel.setStyle("font-weight:bold");
		select.setStyle("font-weight:bold");
		
		select = new Label("Invoice Grand Total");
		row1DynSelection.appendCellChild(select,1);
		dateOrderLabel.setStyle("font-weight:bold");
		select.setStyle("font-weight:bold");
		
		select = new Label("Unallocated Amount");
		row1DynSelection.appendCellChild(select,1);
		dateOrderLabel.setStyle("font-weight:bold");
		select.setStyle("font-weight:bold");
	
	}
	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("width:100%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		grpbillInfo.setStyle("height:24%; width:100%; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);

		//grpIssuePanel.setStyle("height:17%; width:98%;  top:30%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		form.appendChild(grpIssuePanel);
		
		grpReceivePanel.setStyle("height:40%; width:100%;top:52%; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
		
		
		BtnGroupbox.setStyle("height:20%;width:350px;position:absolute; left:37%; top:88.5%; overflow:auto;border: none");
		form.appendChild(BtnGroupbox);
		
		attachmentBtn = new Button("Attachment");
		attachmentBtn.setTooltiptext("Press for see Attachted Sample image.");
		//attachmentBtn.setEnabled(false);
		attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage("/images/Attachment24.png");
		attachmentBtn.setStyle("height: 35px; width:150px;font-size:16px;font-weight:bold;color:#380000");
		BtnGroupbox.appendChild(attachmentBtn);
		BtnGroupbox.setVisible(false);
		
		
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
	
	private ArrayList<Vector<Object>> getItemByDocumentNo(String docNo) {

		objItemList.clear();
		selectionList.clear();
		

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		MOrder ordr =new MOrder(Env.getCtx(),C_Order_ID,null);
		
		String sql = "select   inv.documentno,inv.dateinvoiced::date,inv.grandtotal,inv.c_invoice_id, " + 
				"		inv.grandtotal-abs(sum(case when ca2.docstatus in ('CO','CL') then (ca.amount) else 0 end)) as unallocatedamt "+ 
				"       ,COALESCE(inv.totallines,0) totallines " + 
				"		from c_order o  " + 
				"		join c_invoice inv on (inv.c_ordeR_id= o.c_order_id)  " + 
				"		join ad_user us on (us.ad_user_id=inv.createdby)  " + 
				"		left join c_allocationline ca on (ca.c_invoice_id=inv.c_invoice_id) " + 
				"		left join c_allocationhdr ca2 on (ca2.c_allocationhdr_id = ca.c_allocationhdr_id) " + 
				"		where  o.documentno ='"+ordr.getDocumentNo()+"' and inv.ispaid = 'N' " + 
				"		group by inv.documentno,inv.dateinvoiced::date,inv.grandtotal,inv.c_invoice_id " + 
				"		order by inv.documentno ";
				
				/*"select inv.documentno,inv.dateinvoiced::date,inv.grandtotal,inv.c_invoice_id " + 
				" from c_order o " + 
				" join c_invoice inv on (inv.c_ordeR_id= o.c_order_id) " + 
				" join ad_user us on (us.ad_user_id=inv.createdby) " + 
				" where o.documentno = '"+ordr.getDocumentNo()+"'";*/

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> objItem = new Vector<Object>();
				objItem.add(rs.getString(1));
				objItem.add(rs.getString(2));
				objItem.add(rs.getString(3));
				objItem.add(rs.getString(4));
				objItem.add(rs.getString(5));
				objItem.add(rs.getString(6));
				objItemsList.add(objItem);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		return objItemsList;
	}
	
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
		if(source == billNoField)
		{
			String bill_no=billNoField.getValue();
			MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
			int bill_check_id=0;
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			
			String sql=" Select T_Bill_Checking_ID from T_Bill_Checking " +
					" where bill_number='"+bill_no+"'" + //===========reSubmit='N' and
					" And C_BPartner_ID="+ordr.getC_BPartner_ID();
			try {

				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
						
					bill_check_id=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql.toString(), e1);
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			if(bill_check_id > 0){
				FDialog.error(m_WindowNo, form, "Error","This bill no is already exist for this Business Partner.");
				billNoField.setValue("");
				return;
			}
		}
		else if(source == purchaseNoField){
			String po_no=purchaseNoField.getValue();
			//Ayesha
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			//Ayesha
			String sql=" Select C_Order_ID from C_Order " +
					" where documentno='"+po_no+"'" +
					" And isSoTrx='N' and docstatus in ('CO','CL')";;
			try {
				
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
		
					C_Order_ID=rs.getInt(1);
				}

				
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql.toString(), e1);
			}
			//Ayesha
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			String txtDocNo = purchaseNoField.getValue().toString();
			if (po_no.contains(txtDocNo) && !txtDocNo.isEmpty()) {
				//clearAll();
				AddDisplayHder();
				m_selectionList.clear();
				invoicelist.clear();
				billNoField.setValue("");
				//billSubmitDateField.setValue("");
				forwardToField.setValue("");
				vatDeductionField.setValue("");
				billAmountField.setValue(Env.ZERO);
				objItemList = getItemByDocumentNo(txtDocNo);
				if (objItemList.size() > 0 && objItemList != null) {
					RearrangeList();
				}
				//btnAddExtra.setEnabled(true);
			} else {
					if (txtDocNo.isEmpty()) {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Fill document number first !!! ");
				} else {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Please fill correct document number !!! ");
				}
					clearAll();
			}
			//Ayesha
			if(C_Order_ID > 0){
				MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
				
				MBPartner bp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
				MOrg org=new MOrg (Env.getCtx(),ordr.getAD_Org_ID(),null);
				Timestamp submitDate=(Timestamp)billSubmitDateField.getValue();
				Timestamp expectDate=null;
				
				pOrgField.setValue(org.getName());
				orgField.setValue(ordr.getAD_Org_ID());//===========Added by Shusmita on 04-08-2019 
				bpField.setValue(bp.getValue()+"-"+bp.getName());
				dateOrderField.setValue(""+ordr.getDateOrdered());
				poTotalField.setValue(""+ordr.getGrandTotal());
				//expectedPayDateField.setValue(expectDate);
			}
			else{
				FDialog.error(m_WindowNo, form, "Error","Enter valid Purchase Order.");
				purchaseNoField.setValue("");
				return;
			}
		}
		else if(source == forwardToField){
			forwardTo_ID=0;								
			ListItem listitemproduct = forwardToField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				forwardTo_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == billNoField){
			String bill_no=billNoField.getValue();
			MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);

			int bill_check_id=0;
			//Ayesha
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			
			String sql=" Select T_PurchaseBillSubmission_ID from T_PurchaseBillSubmission " +
					" where billno='"+bill_no+"'" + //===========reSubmit='N' and
					" ";
			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				
				while (rs.next()) {
		
					bill_check_id=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql.toString(), e1);
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			
			if(bill_check_id > 0){
				FDialog.error(m_WindowNo, form, "Error","This bill no is already exist for this Business Partner.");
				billNoField.setValue("");
				return;
			}
		}
		else if(source == vatDeductionField){
			vatCheck_ID=0;								
			ListItem listitemproduct = vatDeductionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				vatCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		// Toggle Qty Enabled
		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group
			if (source instanceof Radio) {
				// find Button Group
				Iterator it = m_buttonGroups.values().iterator();
				
				while (it.hasNext()) {
					Radiogroup group = (Radiogroup) it.next();
					Enumeration en = (Enumeration) group.getChildren();
					while (en.hasMoreElements()) {
						// We found the group
						if (source == en.nextElement()) {
							Enumeration info = (Enumeration) group.getChildren();
							while (info.hasMoreElements()) {
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}

			// //////////////////////////////my enable okk
			//enableOK();

		} // JCheckBox or JRadioButton

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if(isEntered == false){
				isEntered = true;
				move_isCheck();
			}
			
				//FDialog.error(m_WindowNo, form, "Error","No record has been found.");
			
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else if (source == attachmentBtn)
		{	
				/*int AD_Table_ID=1000152;
				int AD_Attachment_ID=0;
				new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , T_Bill_Checking_ID,null);	*/			
		}
		else 
		{
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				//enableOK();
			}
		}
	} // actionPerformed
	
	//====================Added on 27-03-2019 for advance payment
	int C_PaySchedule_ID=0;
	BigDecimal advPercentage=Env.ZERO;
	int advAmountNo=0;

	private void RearrangeList() {
		try {

			for (int i = 0; objItemList.size() > i; i++) {
				Vector item = (Vector) objItemList.get(i);
				int C_Invoice_ID = Integer.valueOf(item.get(3)+"").intValue();
				invno = (""+(String)item.get(0));
				dynRowInvoice=new Label("");
				dynRowInvoice.setValue(""+(String)item.get(0));
				dynRowDateInvoice=new Label("");
				System.out.print(item.get(1));
				System.out.print(item.get(2));
				dynRowDateInvoice.setValue(""+(String)item.get(1));
				dynRowAmountInvoice=new Label("");
				dynRowAmountInvoice.setValue(""+(String)item.get(2));
				dynRowUnallocatAmtInv=new Label("");
				dynRowUnallocatAmtInv.setValue(""+(String)item.get(4));
				
				totalLinesLBL=new Label("");
				totalLinesLBL.setValue(""+(String)item.get(5));
				
				if(C_Invoice_ID == 7806560) {
					System.out.println("================"+C_Invoice_ID);
				}
				
				Checkbox cb = new Checkbox();
				cb.setSelected(false);
				cb.setEnabled(true);
				cb.addActionListener(this);		
				//cb.setSelected(true);
				m_selectionList.add(cb);
				row1DynSelection = rowsDynSelection.newRow();
				
				/*to mark submitted invoice*/
				int inv_id = 0;
				PreparedStatement pstmt = null;
				ResultSet rs = null;
				String sql = "select c_invoice_id  from T_PurchaseBillSubline where c_invoice_id = '"+C_Invoice_ID+"'";
				try {
					pstmt = DB.prepareStatement(sql.toString(), null);
					rs = pstmt.executeQuery();
					while (rs.next()) {
						inv_id=rs.getInt(1);
					}
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}
				finally {
					DB.close(rs, pstmt);
					rs = null;
					pstmt = null;
				}
				if (C_Invoice_ID == inv_id)
				{
					cb.setEnabled(false);
				}
				/*end*/
				
				invoicelist.add(C_Invoice_ID);
				
				MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, get_TrxName());
				
				row1DynSelection.appendCellChild(cb,1);
				row1DynSelection.appendCellChild(dynRowInvoice,1);
				row1DynSelection.appendCellChild(new Label(inv.getPOReference()),1);
				row1DynSelection.appendCellChild(dynRowDateInvoice,1);
				row1DynSelection.appendCellChild(totalLinesLBL,1);
				row1DynSelection.appendCellChild(dynRowAmountInvoice,1);
				row1DynSelection.appendCellChild(dynRowUnallocatAmtInv,1);
				dynRowInvoice.setStyle("font-weight: bold;color:#666699");
				//row1DynSelection = rowsDynSelection.newRow();
			}

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	}
	
	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try {
			
			if(purchaseNoField.getValue() != null && !purchaseNoField.getValue().equals(""))
			{
				if(C_Order_ID <= 0){
					FDialog.error(m_WindowNo, form, "Error","Enter Valid Purchase Order Number.");
					isEntered = false;
					return;
				}
			}
			else
			{
				/*if(isEmployee != true)
				{
					FDialog.error(m_WindowNo, form, "Error","Please enter Purchase Order Number.");
					return;					
				}*/
				
			}
			if(C_Order_ID <= 0 ){
				if(C_BPartner_ID <= 0){
					FDialog.error(m_WindowNo, form, "Error","Please Enter Employee/Supplier.");
					isEntered = false;
					return;
				}
				if(AD_Org_ID <= 0){
					FDialog.error(m_WindowNo, form, "Error","Please Enter Organization.");
					isEntered = false;
					return;
				}
				
			}
			
			/*
			if(billNoField.getValue() != null && !billNoField.getValue().equals(""))
			{
				
			
			}
			else{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Bill Number.");
				isEntered = false;
				return;
			}
			*/
			if(vatCheck_ID<=0){
				FDialog.error(m_WindowNo, form, "Error","Please Enter Vat Deduction Check.");
				isEntered = false;
				return;
			}
			/*if(taxCheck_ID<=0){
				FDialog.error(m_WindowNo, form, "Error","Please Enter Tax Deduction Check.");
				return;
			}*/
			if(billAmountField.getValue()==null){
				FDialog.error(m_WindowNo, form, "Error","Please Enter Bill Amount.");
				isEntered = false;
				return;
			}
			
			
			else{
				BigDecimal billAmt=(BigDecimal)billAmountField.getValue();
				if(billAmt.compareTo(Env.ZERO) <= 0){
					FDialog.error(m_WindowNo, form, "Error","Submitted Bill Amount must be greater than ZERO.");
					isEntered = false;
					return;
				}
				if(C_Order_ID > 0 ){
					MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
					if(billAmt.compareTo(ordr.getGrandTotal()) > 0){
						//================Blocked by Shusmita on 04-08-2019 based on reza bhaia's request
						//FDialog.error(m_WindowNo, form, "Error","Bill Amount can not be greater than PO value.");
						//isEntered = false;
						//return;
					}
				}
			}
			boolean isSelected = false;
			for(int i=0;i<m_selectionList.size();i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isSelected = true;
					int C_Invoice_ID = (Integer)invoicelist.get(i);
				}
			}
			
			if(isSelected == false)
			{
				FDialog.error(m_WindowNo, form, "Error","No Record Selected.");
				isEntered = false;
				return;
			}
			
			/****Added on 09-05-2019 for not allowing advance payment more than 50% of po value
			 **** Changed on 2019-09-24 from 50% to 75% 
			 * ***** Changed on 2019-12-23 from 75% to 100% 
			 * */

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
			catch (Exception e) {
				
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
			confirmPanel.setEnabled("Ok", true);
		}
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
		BigDecimal totalAmt = Env.ZERO;
		for(int i=0;i<m_selectionList.size();i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				Vector item = (Vector) objItemList.get(i);
				BigDecimal unAlocatedAmt = new BigDecimal( item.get(5) +"");
				totalAmt = totalAmt.add(unAlocatedAmt);
				
			}
			
		}
		billAmountField.setValue(totalAmt);
		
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

		Timestamp bill_submit_Date=(Timestamp)billSubmitDateField.getValue();
		//Timestamp expected_pay_Date=(Timestamp)expectedPayDateField.getValue();
		
		String m_receipt="";
		if(supplierChallanCheck_ID==1) m_receipt="S";
		else m_receipt="NA";
		
		String Vat_Deduction="";
		if(vatCheck_ID==1) Vat_Deduction="S";
		else Vat_Deduction="NA";
		
		String Tax_Deduction="";
		if(taxCheck_ID==1) Tax_Deduction="S";
		else Tax_Deduction="NA";
		
		int Submitted_By_ID=Env.getAD_User_ID(Env.getCtx());
		BigDecimal billAmt=(BigDecimal)billAmountField.getValue();

		Boolean iscommit=true;
		iscommit=true;
		int tmp_bill_checking_ID = 0;
		
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WInvoiceBillSubmission2"), true);      	
	      	trx.start();
			if (trx.isActive()) 
			{

				set_TrxName(trx.getTrxName());				
				X_T_PurchaseBillSubmission billsub=new X_T_PurchaseBillSubmission(Env.getCtx(),0,get_TrxName());
				billsub.setissuedate(bill_submit_Date);
				//billsub.setbillno(billNoField.getValue());
				billsub.setvatchallan(Vat_Deduction);
				billsub.setSubmitted_By_ID(Submitted_By_ID);
				billsub.setbillamount(billAmt);
				billsub.setC_DocType_ID(getDocTypeID());
				if(reqCommentField.getValue() != null)
				{
					billsub.setDescription(reqCommentField.getValue());
				}
				if(C_Order_ID > 0){
					MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,get_TrxName());
					billsub.setC_Order_ID(C_Order_ID);
					billsub.setAD_Org_ID(ordr.getAD_Org_ID());
					billsub.setC_BPartner_ID(ordr.getC_BPartner_ID());
				}
				
				
				if(billsub.save()){
					for(int i=0;i<m_selectionList.size();i++){
						if (isSelectionSelected(m_selectionList.get(i)))
						{
						int C_Invoice_ID = (Integer)invoicelist.get(i);
						int inv_id = 0;
						PreparedStatement pstmt = null;
						ResultSet rs = null;
						String sql = "select c_invoice_id  from T_PurchaseBillSubline where c_invoice_id = '"+C_Invoice_ID+"'";
						try {
							pstmt = DB.prepareStatement(sql.toString(), null);
							rs = pstmt.executeQuery();
							while (rs.next()) {
								inv_id=rs.getInt(1);
							}
						} catch (SQLException e) {
							log.log(Level.SEVERE, sql.toString(), e);
						}
						finally {
							DB.close(rs, pstmt);
							rs = null;
							pstmt = null;
						}
						if (C_Invoice_ID == inv_id)
						{
							MInvoice inv=new MInvoice(Env.getCtx(),C_Invoice_ID,get_TrxName());
							FDialog.error(m_WindowNo, form, "Error","This "+inv.getDocumentNo()+" invoice already submitted for bill.");
							return;
						}
						MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,get_TrxName());
						
						X_T_PurchaseBillSubline billsubline=new X_T_PurchaseBillSubline(Env.getCtx(),0,get_TrxName());
						
						
						Vector item = (Vector) objItemList.get(i);
						BigDecimal unAlocatedAmt = new BigDecimal( item.get(4) +"");
						MInvoice inv = new MInvoice(Env.getCtx(), C_Invoice_ID, get_TrxName());
						billsubline.setbillamount(unAlocatedAmt);
						billsubline.setbillno(inv.getPOReference());
						
						billsubline.setT_PurchaseBillSubmission_ID(billsub.getT_PurchaseBillSubmission_ID());
						billsubline.setC_Invoice_ID(C_Invoice_ID);
						billsubline.setAD_Org_ID(ordr.getAD_Org_ID());
						
						
						if(!billsubline.save()){
							info=info+" <br><font color=red>@ERROR@ Invoice No is not saved.</font>";
							iscommit=false;
						}
						}
						
						
					}
					info=info+" Bill No : "+billsub.getValue()+" is saved.";

				}
				
				else{
					info=info+"<br><font color=red> @ERROR@ Bill No : "+billNoField.getValue()+" can not be saved.</font>";
					iscommit=false;
				}
				
				if (iscommit==true)
				{
					/*added by priyanka*/
					int AD_Process_ID = getAD_Process_ID(); //1000765;  // HARDCODED    Process Bill Checking
					int AD_Workflow_ID = getAD_WorkFlow_ID(); //1000003;  // HARDCODED    Process Bill Checking

					MWorkflow workFlow=new MWorkflow(Env.getCtx(),AD_Workflow_ID,get_TrxName());

    				ProcessInfo pi = new ProcessInfo ("", AD_Process_ID,workFlow.getAD_Table_ID(),billsub.get_ID());
    				MWFProcess mprocess=new MWFProcess(workFlow,pi,get_TrxName());	
    				
    				boolean processed=mprocess.startWork();

    				
					if(processed == false ){
						info=info+"<br><font color=red> @ERROR@ Bill No : "+billNoField.getValue()+" can not be completed.</font>";
						iscommit=false;
					}
					else{
						
						//info=info+"<br> Bill Checking for Bill No : "+billNoField.getValue()+" is completed and forwarded to "+usr.getName()+" for approval.</font>";
						int approverID = getApprovalUser(billsub.get_ID());
						MUser user = MUser.get(Env.getCtx(), approverID);
						info=info+" Forwarded To " +user.getName()+ " for approval.";
					}
				
					if (iscommit==true)
					{
						trx.commit();
						try 
						{
							FDialog.info(m_WindowNo, form, "info", info);
							clearAll();
							//SessionManager.getAppDesktop().closeActiveWindow();
							
						} 
						catch (Exception e3) {
							System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
						}					
					}
				}
				else {
					isSave = false;
					iscommit=false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					FDialog.info(m_WindowNo, form, "info", info);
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
				FDialog.info(m_WindowNo, form, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			//System.out.println("Excep" + e.getMessage());
			//System.out.println("Role backing ");
			try 
			{
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			iscommit=false;
			
			//FDialog.info(m_WindowNo, form, info);
			//System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally {
			if (trx != null)
				trx.close();
			
			set_TrxName(null);
			
		}		
	}
	
	private int getApprovalUser(int docID)
	{
		int supervisor_id = 0;
		int userId = Env.getAD_User_ID(Env.getCtx());
		String sql = "SELECT supervisor_ID "
				+ "FROM T_DocWiseSupervisor "
				+ "WHERE AD_User_ID= "+userId
				+" AND C_Doctype_ID=(Select C_Doctype_ID from T_PurchaseBillSubmission where T_PurchaseBillSubmission_ID="
				+ docID+ ")";;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql,get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				supervisor_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return supervisor_id;
	}
	
	//====================Added by Shusmita on 2019-09-23 ======
	private void clearAll(){
		C_Order_ID=0;
		T_Bill_Checking_ID=0;
		isEntered = false;

		billSubmitDateField.setValue(new Timestamp(System.currentTimeMillis()));  /*added by priyanka*/

		submittedByField.setValue(null);
		billAmountField.setValue(null);

		orgField.setValue(null);
		bpField.setValue(null);
		dateOrderField.setValue(null);
		poTotalField.setValue(null);
		purchaseNoField.setValue(null);

		bpartnerSearch.setValue(null);
		bpartnerSearch.setVisible(false);
		
		billNoField.setValue(null);
		billSubmitDateField.setReadWrite(false);
		
		reqCommentField.setValue(null);
	
		vatDeductionField.setValue(null);
		billAmountField.setValue(null);
		InvoiceField.setValue(null);
		
		AD_Org_ID=0;
		C_BPartner_ID=0;
		C_Order_ID=0;
		C_PaySchedule_ID=0;
		advAmountNo=0;
		advPercentage=Env.ZERO;
		supplierChallanCheck_ID=0;
		vatCheck_ID=0;
		m_selectionList.clear();
		challanList.clear();
		objItemsList.clear();
		grpReceivePanel.getChildren().clear();
		grpReceivePanel.setVisible(false);
		grpIssuePanel.setVisible(true);
		T_Bill_Checking_ID=0;
		AddDisplayHder();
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
		if (value == null) 
		{
			AD_Org_ID = 0;
		} 
		else {
			
			if (((String) name).equals("AD_Org_ID")) 
			{
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
			}
			if (((String) name).equals("Number")) {
				forwardTo_ID=0;
				forwardToField.removeAllItems();
				BigDecimal bilValue = (BigDecimal)billAmountField.getValue();
				KeyNamePair[] forwardToPair = getForward(bilValue); 

				for (int i = 0; i < forwardToPair.length; i++)
				{
					forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
					forwardToField.setSelectedIndex(i);
					forwardTo_ID=forwardToPair[i].getKey();
					
				}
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
	
	private int getDocTypeID()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int docType_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( "select C_DocType_ID from C_DocType where name like 'PO Bill Checking' "
					+ " and AD_Client_ID = " +AD_Client_ID );
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					docType_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return docType_ID;
		
	}
	
	
	
	private KeyNamePair[] getForward (BigDecimal billAmount)
	{
		String sql = "";
		int AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		//if(billAmount.compareTo(Env.ZERO) > 0){
			sql = " Select usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else (bp.value||'-'||bp.name||'-'||(case when jb.name is not null then jb.name else '' end)) end as supervisor"
					+ " from T_DocWiseSupervisor ds"
					+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_id)"
					+ " join C_Doctype dt on (ds.C_Doctype_ID=dt.C_Doctype_ID) "
					+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
					+ " left join HR_Employee emp on (emp.C_BPartner_ID=bp.C_BPartner_ID)"
					+ " left join HR_Job jb on (emp.HR_Job_ID=jb.HR_Job_ID) "
					+ " where ((limit_minamt is null and limit_maxamt is null) or ( "+billAmount+" between limit_minamt and limit_maxamt))"
					+ " and ds.isActive='Y' and dt.name like 'PO Bill Checking'"
					+ " and ds.ad_user_id= "+AD_User_ID
					;
					//+ " order by po.documentno ";
		//}
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private int getAD_WorkFlow_ID(){
		int AD_WorkFlow_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Bill_Check_Purchase_Dept' " ;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_WorkFlow_ID;
	}
	
	private int getAD_Process_ID(){
		int AD_Process_ID=0; 
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process Bill Checking For Purchase' ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_Process_ID;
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
	//String trxName1 = "WBillSubmissionReport"; // init
	public ADForm getForm() {
		return form;
		}

}
