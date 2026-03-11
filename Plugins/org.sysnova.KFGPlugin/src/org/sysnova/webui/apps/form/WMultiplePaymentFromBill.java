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
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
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
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MPaymentExt;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Bill_MR;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.BillRcvByTreasury;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 *Unused packages
 *
import org.adempiere.report.jasper.ReportStarter; 
import java.util.Enumeration;
import java.util.Iterator;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.process.WProcessInfo;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPaymentTerm;
import org.sysnova.model.X_T_Bill_MR;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
 * */

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;

public class WMultiplePaymentFromBill extends BillRcvByTreasury
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WBillRcvByTreasury.class);

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_selectionList1 = new ArrayList();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = "WMultiplePaymentFromBill";
	String trxName1 = "WMultiplePaymentFromBillReportPrint";
	private int AD_Org_ID = 0;

	private String info = "";

	// ====================== Groupbox And Panel ======================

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

	// ============================ Header Part PO Info============================
	private Label assignedByLabel = new Label("Received By");
	private Label assignedByField = new Label();

	//private Label billSubmitDateLabel = new Label("Receive Date");
	//private WDateEditor billSubmitDateField = new WDateEditor();

	//private Label expectedDateLabel = new Label("Day");
	//private WNumberEditor expectedDateField = new WNumberEditor();

	private Label OrgLabel = new Label("Organization");

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerSearch = null;
	
	private Label billNoLabel = new Label("Bill No");
	private Listbox billNoField= new Listbox();
	
	private Label billBPLabel = new Label("Business Partner");
	private Label billBPField = new Label();
	
	private Label billOrgLabel = new Label("Org");
	private Label billOrgField = new Label();
	
	private Label bill_ltdOrgLabel = new Label("Ltd. Org");
	private Label bill_ltdOrgField = new Label();
	
	private Label expectedPayDateLabel = new Label("Expected Payment Date");
	private Label expectedPayDateField = new Label();
	
	private Label billAmtLabel = new Label("Bill Amount");
	private Label billAmtField = new Label();
	
	private Label netAmtLabel = new Label("Net Payable");
	private Label netAmtField = new Label();
	
	private Label bankLabel = new Label("Bank Account");
	private Listbox bankField = new Listbox();
	private Label bankAccField = new Label();

	private Label trxDateLabel = new Label("Account Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label depositDateLabel = new Label("Deposit Date");
	private WDateEditor depositDateField = new WDateEditor();

	private Label checkNoLabel = new Label("Check no");
	private Textbox checkNoField = new Textbox();

	private Label moneyReceiptLabel = new Label("Money Receipt No");
	private Textbox moneyReceiptField = new Textbox();

	private Label bdepositNoLabel = new Label("Bank Deposit Slip No");
	private Textbox bdepositNoField = new Textbox();

	private Label accPayLabel = new Label("Acc Payee Print");
	private Checkbox accPayField = new Checkbox();

	private Label payToLabel = new Label("Pay To");
	private Textbox payToField = new Textbox();

	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();
	
	private Label payAmtLabel = new Label("Pay Amount");
	private WNumberEditor payAmtField = new WNumberEditor();
	
	private Label totalPayAmtLabel = new Label("Total Pay Amount");
	private Label totalPayAmtField = new Label();
	
	private Label totalBillQtyLabel = new Label("Total Bill Quantity");
	private Label totalBillQtyField = new Label();

	BigDecimal payTotal=Env.ZERO;
	// added by Mahadi start============================
	int Org_ID = 0;
	int C_BPartner_ID = 0;
	int C_Bank_Account_ID = 0;
	int T_Bill_Checking_ID = 0;

	int ltdOrgID = 0;
	int BPartnerID = 0;
	int BankID = 0;
	int AdvancePaymentCheck = 0;
	String billid = "";
	String bill_no = "";
	boolean cashStatus = false;
	boolean IsCashCheck = false;
	boolean IsAdvanceCheck = false;
	// end============================
	int statusID = 0;

	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 2.1 2010/12/23";

	int assignedBy_ID = 0;
	ArrayList bill_List = new ArrayList();
	ArrayList assignTo_List = new ArrayList();
	ArrayList bankAccList = new ArrayList();

	// added by Mahadi
	ArrayList ltdOrgID_List = new ArrayList();
	ArrayList BPartnerID_List = new ArrayList();
	ArrayList BankID_List = new ArrayList();
	ArrayList Amount_List = new ArrayList();
	ArrayList SelectBillListID = new ArrayList();
	ArrayList AdvancePaymentCheck_List = new ArrayList();
	private ArrayList invList = new ArrayList();

	// end

	ArrayList bankAccBalanceList = new ArrayList();

	BigDecimal min_approveAmt = Env.ZERO;
	BigDecimal max_approveAmt = Env.ZERO;

	BigDecimal totalActualAmount = Env.ZERO;
	
	private ArrayList saveList = new ArrayList();


	// =================================================================================Constructor

	public WMultiplePaymentFromBill() {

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
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
	
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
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

	} // dynParameter
	// Get cash book ID
	int C_CashBook_ID=0;
	private KeyNamePair[] getCashBook( int AD_Org_ID)
	{	
		
		String sql =  "SELECT C_CashBook_ID,Name from C_CashBook where isactive = 'Y' and AD_Org_ID=" +AD_Org_ID;

		return DB.getKeyNamePairs(sql,true);
		
	}

	// Get Bank Account

	private KeyNamePair[] getBankAcc(int org_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.isActive='Y' and ba.ad_client_id="
				+ AD_Client_ID + " and ( ba.AD_Org_ID=" + org_ID + ")" // " and ba.AD_Org_ID="+AD_Org_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql, true);
	}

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
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		assignedBy_ID = Env.getAD_User_ID(Env.getCtx());
		MUser usr = new MUser(Env.getCtx(), assignedBy_ID, null);
		String assignedBy = usr.getName();

		if (usr.getC_BPartner_ID() > 0) {
			MBPartner bp = new MBPartner(Env.getCtx(), usr.getC_BPartner_ID(), null);
			assignedBy = bp.getValue() + "-" + bp.getName();
		}

		row1.appendCellChild(assignedByLabel.rightAlign(),2);
		row1.appendCellChild(assignedByField,3);
		assignedByField.setValue(assignedBy);
		assignedByLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(trxDateLabel.rightAlign(),2);
		row1.appendCellChild(trxDateField.getComponent(),2);
		trxDateField.setReadWrite(false);
		trxDateLabel.setStyle("font-weight:bold");

		//row1.appendCellChild(OrgLabel.rightAlign(), 2);
		//row1.appendCellChild(orgField.getComponent(),4);

		//row1.appendCellChild(bpartnerLabel.rightAlign(),2);
		//row1.appendCellChild(bpartnerSearch.getComponent(),4);
		// expectedPayDateField.setReadWrite(false);
	//	bpartnerSearch.setVisible(true);
		
		

		row1.appendCellChild(billNoLabel.rightAlign(),1);
		row1.appendCellChild(billNoField,7);
		billNoField.addActionListener(this);
		billNoField.setRows(1);
		billNoField.setMold("select");
		KeyNamePair[] billNoFieldKeyNamePair = getBillofLoginUser();
		
		for (int i = 0; i < billNoFieldKeyNamePair.length; i++)
		{
			billNoField.appendItem(billNoFieldKeyNamePair[i].getName(), billNoFieldKeyNamePair[i]);
		}
		billNoField.setWidth("98%");
		billNoLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(billOrgLabel.rightAlign(), 1);
		row1.appendCellChild(billOrgField,4);
		billOrgLabel.setStyle("width:98%");	
		billOrgLabel.setStyle("font-weight:bold");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(bill_ltdOrgLabel.rightAlign(), 1);
		row1.appendCellChild(bill_ltdOrgField,2);
		bill_ltdOrgLabel.setStyle("width:98%");
		bill_ltdOrgLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(billBPLabel.rightAlign(),2);
		row1.appendCellChild(billBPField, 4);
		billBPField.setStyle("width:98%");
		billBPLabel.setStyle("font-weight:bold");

		row1.appendCellChild(expectedPayDateLabel.rightAlign(),3);
		row1.appendCellChild(expectedPayDateField,2);
		expectedPayDateField.setStyle("width:98%");
		expectedPayDateLabel.setStyle("font-weight:bold");

		row1.appendCellChild(billAmtLabel.rightAlign(),2);
		row1.appendCellChild(billAmtField, 2);
		billAmtField.setStyle("width:98%");
		billAmtLabel.setStyle("font-weight:bold");

		row1.appendCellChild(netAmtLabel.rightAlign(), 2);
		row1.appendCellChild(netAmtField, 2);
		netAmtField.setStyle("width:98%");
		netAmtLabel.setStyle("font-weight:bold");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

		bankLabel.setValue("Bank Account");
		row1.appendCellChild(bankLabel.rightAlign(), 2);
		// row1.appendCellChild(bankField.rightAlign(), 2);
		/*bankField.setRows(1);
		bankField.setMold("select");
		if (Org_ID > 1) {
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(Org_ID);

			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++) {
				bankField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			}
		}
		row1.appendCellChild(bankField,6);
		bankField.addActionListener(this);
		bankField.setStyle("width:98%");
		bankField.setEnabled(true);*/
		
		row1.appendCellChild(bankAccField,7);
		bankLabel.setStyle("font-weight:bold");

		row1.appendCellChild(checkNoLabel.rightAlign(),2);
		row1.appendCellChild(checkNoField,4);
		checkNoField.setStyle("width:98%");
		checkNoLabel.setStyle("font-weight:bold");

		//row1.appendCellChild(depositDateLabel.rightAlign(), 1);
		//row1.appendCellChild(depositDateField.getComponent(), 2);

		row1.appendCellChild(payToLabel.rightAlign(), 1);
		row1.appendCellChild(payToField,6);
		payToField.setWidth("98%");
		payToLabel.setStyle("font-weight:bold");

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(moneyReceiptLabel.rightAlign(),2);
		row1.appendCellChild(moneyReceiptField,4);
		moneyReceiptField.setWidth("98%");
		moneyReceiptLabel.setStyle("font-weight:bold");

		//
		//row1.appendCellChild(bdepositNoLabel.rightAlign(),2);
		//row1.appendCellChild(bdepositNoField, 2);
		//bdepositNoField.setWidth("98%");


		row1.appendCellChild(accPayLabel.rightAlign(),2);
		row1.appendCellChild(accPayField,1);
		accPayField.setSelected(true);
		accPayLabel.setStyle("font-weight:bold");

		row1.appendCellChild(payAmtLabel.rightAlign(), 2);
		row1.appendCellChild(payAmtField.getComponent(),4);
		payAmtField.addValueChangeListener(this);
		payAmtLabel.setStyle("font-weight:bold");

		row1.appendCellChild(totalPayAmtLabel.rightAlign(), 2);
		row1.appendCellChild(totalPayAmtField,5);
		totalPayAmtLabel.setStyle("font-weight:bold");

		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1 = rows.newRow();

		// Description
		descLabel.setValue("Description");
		descField = new Textbox();
		descField.setValue("");
		descField.setMultiline(true);
		row1.appendCellChild(descLabel, 1);
		descField.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(descField, 5);

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel
	
	private KeyNamePair[] getBillofLoginUser ()
	{
		int LoginUser_ID=Env.getAD_User_ID(Env.getCtx());
		 
		String sql = "Select T_Bill_Checking_ID,documentno||' - '||bill_number||' ['||billtype||']'"
				+ " from T_Bill_Checking  "
				+ " where docstatus in ('CO','CL') and (rcvByTreasury_Date is not null) "
				+ " and ispaymentcreated='N'  and bill_payment_type='Bank/Cheque' " 
				+ " and treasuryAssignTo_ID = " + assignedBy_ID
				;
		if (C_Bank_Account_ID > 1) {
			sql = sql + " and (c_bankaccount_id = " + C_Bank_Account_ID + ") ";
		}
		if (C_BPartner_ID > 1) {
			sql = sql + " and (c_bpartner_id = " + C_BPartner_ID + ") ";
		}
		if (Org_ID > 1) {
			sql = sql
					+ "and ( case when bill_payment_type='Bank/Cheque' then "
					+ " exists (select 1 from ad_orginfo ao "
					+ " left join ad_orginfo ao2 on (ao2.ad_org_id = ao.parent_org_id) "
					+ " where ao.ad_org_id = T_Bill_Checking.ad_org_id "
					+ " group by ao.ad_org_id, ao2.parent_org_id "
					+ " having (case when ao2.parent_org_id is null then ao.parent_org_id = "+ Org_ID 
					+ " else ao2.parent_org_id = " + Org_ID + " end))"  
					+ " else true end )";
		}
		sql = sql + " order by E_Payment_date,bill_number,ad_org_id ";

		return DB.getKeyNamePairs(sql,true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		form.getChildren().clear();
		m_selectionList.clear();
		m_selectionList1.clear();
		m_buttonGroups.clear();
		invList.clear();

		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);

		grpReceivePanel.setStyle("height:62%; width:98%;position:absolute; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);

		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:94.5%; overflow:auto");
		form.appendChild(confirmPanel);

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				// addProductLines();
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
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();
		
		if (source == billNoField) {

			ListItem listItembankAcc = billNoField.getSelectedItem();
			Object bankFieldvalue = null;
			KeyNamePair bankFieldvalueKeyNamePair = null;
			T_Bill_Checking_ID = 0;
			C_Bank_Account_ID=0;
			AD_Org_ID= 0;
			ltdOrgID=0;
			
			billOrgField.setValue("");
			bill_ltdOrgField.setValue("");
			expectedPayDateField.setValue("");
			billAmtField.setValue("");
			netAmtField.setValue("");
			billBPField.setValue("");
			bankAccField.setValue("");
			
			if (listItembankAcc != null) {
				bankFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankFieldvalue = bankFieldvalueKeyNamePair.getKey();
				T_Bill_Checking_ID = Integer.valueOf(bankFieldvalue + "").intValue();
			}
			
			if(T_Bill_Checking_ID > 0) {
				MBillChecking bill = new MBillChecking(Env.getCtx(), T_Bill_Checking_ID, null);
				MOrg org = new MOrg(Env.getCtx(), bill.getAD_Org_ID(), null);
				C_Bank_Account_ID = bill.getC_BankAccount_ID();
				AD_Org_ID = bill.getAD_Org_ID();
				ltdOrgID = getTrxOrg(T_Bill_Checking_ID);

				if (ltdOrgID == 0)
					ltdOrgID = bill.getAD_Org_ID();
				MOrg lorg = new MOrg(Env.getCtx(), ltdOrgID, null);

				MBPartner bp = new MBPartner(Env.getCtx(), bill.getC_BPartner_ID(), null);
				MBankAccount acc= new MBankAccount(Env.getCtx(), C_Bank_Account_ID, null);
				MBank bnk =  new MBank(Env.getCtx(), acc.getC_Bank_ID(), null);
				
				String edate=""+bill.getE_Payment_date();
				
				billOrgField.setValue(""+org.getName());
				bill_ltdOrgField.setValue(""+lorg.getName());
				expectedPayDateField.setValue(""+edate.split(" ")[0]);
				billAmtField.setValue(""+bill.getAmount().setScale(2,BigDecimal.ROUND_HALF_UP));
				netAmtField.setValue(""+bill.getnet_payable().setScale(2,BigDecimal.ROUND_HALF_UP));
				billBPField.setValue(""+bp.getValue()+"-"+bp.getName());
				bankAccField.setValue(bnk.getName()+"-"+acc.getAccountNo());

			}
			
			addReceiveLines();

		}
		else if (source == bankField) {

			ListItem listItembankAcc = bankField.getSelectedItem();
			Object bankFieldvalue = null;
			KeyNamePair bankFieldvalueKeyNamePair = null;
			C_Bank_Account_ID = 0;

			if (listItembankAcc != null) {
				bankFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
				bankFieldvalue = bankFieldvalueKeyNamePair.getKey();
				C_Bank_Account_ID = Integer.valueOf(bankFieldvalue + "").intValue();
			}
		}
		
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
			ltdOrgID_List.clear();
			BankID_List.clear();
			BPartnerID_List.clear();
			Amount_List.clear();
			// SelectBillListID.clear();

		} else if (source instanceof Checkbox || source instanceof Radio) {

			for (int i = 0; i < saveList.size(); i++) {

				if (isSelectionSelected(m_selectionList1.get(i))) {
					try {
						int ri=i;
						FDialog.ask(m_WindowNo, form, "", "Do You Want To Delete ?", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								
								if (result) {
									try {
										payTotal=Env.ZERO;
										saveList.remove(ri);
										m_selectionList1.remove(ri);
										addDisplayAfterDelete();
										totalPayAmtField.setValue(""+payTotal);

									} catch (Exception e) {
										// TODO: handle exception
									}
								} else {
									return;
								}
							}
						});
					} catch (Exception e1) {

					}
				}
			}
		}
		

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			//if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				//createMainPanel();
				// enableOK();
			//////////////}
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
		m_selectionList1.clear();
		bill_List.clear();
		ltdOrgID_List.clear();
		BankID_List.clear();
		BPartnerID_List.clear();
		Amount_List.clear();
		saveList.clear();
		payTotal=Env.ZERO;

		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Delete");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Org");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendCellChild(t, 3);

		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendCellChild(t,3);

		t = new Label("Ltd. Org");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendCellChild(t,3);

		t = new Label("Bank Account");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Check No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Pay To");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Money Receipt No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Acc Payee Print");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Payment Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:98%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "Payment Details";

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);

		/*(bill_List = getBillToBeAssigned();
		for (int i = 0; i < bill_List.size(); i++) {
			int billCheck_ID = (Integer) bill_List.get(i);
			addDisplay(i + 1, billCheck_ID);
		}*/
	} // addBOMLines

	private ArrayList getBillToBeAssigned() {

		int role_ID = Env.getAD_Role_ID(Env.getCtx());
		MRole rl = new MRole(Env.getCtx(), role_ID, null);
		getApprovalAmt();

		ArrayList data1 = new ArrayList();
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "Select T_Bill_Checking_ID from T_Bill_Checking where docstatus in ('CO','CL') and (rcvByTreasury_Date is not null) "
				+ " and ispaymentcreated='N' " 
				+ " and treasuryAssignTo_ID = " + assignedBy_ID
				;
		if (C_Bank_Account_ID > 1) {
			sql = sql + " and (c_bankaccount_id = " + C_Bank_Account_ID + ") ";
		}
		if (C_BPartner_ID > 1) {
			sql = sql + " and (c_bpartner_id = " + C_BPartner_ID + ") ";
		}
		if (Org_ID > 1) {
			sql = sql
					+ "and ( case when bill_payment_type='Bank/Cheque' then "
					+ " exists (select 1 from ad_orginfo ao "
					+ " left join ad_orginfo ao2 on (ao2.ad_org_id = ao.parent_org_id) "
					+ " where ao.ad_org_id = T_Bill_Checking.ad_org_id "
					+ " group by ao.ad_org_id, ao2.parent_org_id "
					+ " having (case when ao2.parent_org_id is null then ao.parent_org_id = "+ Org_ID 
					+ " else ao2.parent_org_id = " + Org_ID + " end))"  
					+ " else true end )";
		}
		if (bill_no != null && !bill_no.isEmpty()) {
			sql = sql + " and (bill_number = '" + bill_no + "' ) ";
		}
		sql = sql + " order by E_Payment_date,ad_org_id ";

//		String sql = "Select T_Bill_Checking_ID from T_Bill_Checking b where docstatus in ('CO','CL') "
//				// + " and (rcvByTreasury_ID is null "
//				// + " and rcvByTreasury_Date is null) "
//				+ " and (isCash='N' and (bill_payment_type='Bank/Cheque' or bill_payment_type is null)) and ispaymentcreated='N' and net_payable > 0"
//				+ " and ((net_payable >= " + min_approveAmt + " and net_payable < " + max_approveAmt.add(Env.ONE) + ")"
//				+ " or ((Select sum(paymentamt)-sum(coalesce(allocatedVAT_Amt,0)+coalesce(allocatedTax_Amt,0)+coalesce(allocatedOther_Amt,0)) from T_Bill_MR m where m.T_Bill_Checking_ID=b.T_Bill_Checking_ID) between "
//				+ min_approveAmt + " and " + max_approveAmt.add(Env.ONE) + ") )"
//				// + " and ( net_payable <= "+rl.getAmtApproval()
//				// + " or (Select
//				// sum(paymentamt)-sum(coalesce(allocatedVAT_Amt,0)+coalesce(allocatedTax_Amt,0)+coalesce(allocatedOther_Amt,0))
//				// from T_Bill_MR m where
//				// m.T_Bill_Checking_ID=b.T_Bill_Checking_ID)<="+rl.getAmtApproval()+" )"
//				// =====Added on 2020-08-20 by shusmita to match org
//				+ " and (Select AD_Org_ID from AD_user where AD_User_ID=b.submitted_By_ID)= "
//				+ " (Select AD_Org_ID from AD_user where AD_User_ID=" + assignedBy_ID + ")"
//				+ " and (c_bankaccount_id = " +C_Bank_Account_ID+") and (c_bpartner_id ="+C_BPartner_ID+ ")"
//				+ " order by E_Payment_date,ad_org_id ";
		;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));

			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data1;
	}

	private void getApprovalAmt() {

		String sql = " Select limit_minamt,limit_maxamt " + " from T_DocWiseSupervisor ds"
				+ " join C_Doctype dt on (ds.C_Doctype_ID=dt.C_Doctype_ID) "
				+ " where  ds.isActive='Y' and dt.name like 'Bill Checking'"
				+ " and supervisor_id is null and ds.ad_user_id= " + assignedBy_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				min_approveAmt = rs.getBigDecimal(1);
				max_approveAmt = rs.getBigDecimal(2);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

	}

	private void addDisplay(int slno, int billCheck_ID) {

		rcvProductColRow = rcvProductRows.newRow();
		if(slno%2==0)
			rcvProductColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			rcvProductColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		Checkbox cb1 = new Checkbox();
		cb1.setSelected(false);
		cb1.setEnabled(true);
		cb1.addActionListener(this);
		m_selectionList1.add(cb1);
		rcvProductColRow.appendCellChild(cb1, 1);

		Label slnlabel = new Label("" + slno);
		slnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(slnlabel, 1);

		MBankAccount bnc = new MBankAccount(Env.getCtx(), C_Bank_Account_ID, null);
		MBank bnk = new MBank(Env.getCtx(), bnc.getC_Bank_ID(), null);
		bankAccList.add(C_Bank_Account_ID);
		Label bnclabel = new Label(bnk.getName() + "-" + bnc.getAccountNo());
		bnclabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bnclabel,3);

		Label chkNolabel = new Label(""+checkNoField.getValue());
		chkNolabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(chkNolabel,2);

		Label payTolabel = new Label(""+payToField.getValue());
		payTolabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(payTolabel,2);

		Label mrnlabel = new Label(""+moneyReceiptField.getValue());
		mrnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(mrnlabel,2);
		
		Checkbox accpay = new Checkbox();
		accpay.setChecked(accPayField.isChecked());
		accpay.setEnabled(false);
		rcvProductColRow.appendCellChild(accpay,2);

		Label paylabel = new Label(""+payAmtField.getValue());
		paylabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(paylabel,2);

		Vector line = new Vector();
		line.add(C_Bank_Account_ID);
		line.add(checkNoField.getValue());
		line.add(payToField.getValue());
		line.add(moneyReceiptField.getValue());
		line.add(payAmtField.getValue());
		line.add(accpay);
		
		BigDecimal payAmt = (BigDecimal)payAmtField.getValue();
		payTotal=payTotal.add(payAmt);

		saveList.add(line);

	} // addDisplay
	
	private void addDisplayAfterDelete() {
		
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

		payTotal=Env.ZERO;

		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Delete");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Bank Account");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Check No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Pay To");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Money Receipt No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Acc Payee Print");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Payment Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:98%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "Payment Details";

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);

		for(int i=0;i<saveList.size();i++) {
			Vector line = (Vector)saveList.get(i);
			int C_Bank_Account_ID = (Integer)line.get(0);
			String checkNo=(String)line.get(1);
			String payTo=(String)line.get(2);
			String mrNo=(String)line.get(3);
			BigDecimal payAmt=(BigDecimal)line.get(4);
			Checkbox accpay = (Checkbox)line.get(5);

			int slno=i+1;
			
			rcvProductColRow = rcvProductRows.newRow();
			if(slno%2==0)
				rcvProductColRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				rcvProductColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
			Checkbox cb1 = (Checkbox)m_selectionList1.get(i);
			rcvProductColRow.appendCellChild(cb1, 1);
	
			Label slnlabel = new Label("" + slno);
			slnlabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(slnlabel, 1);
	
			MBankAccount bnc = new MBankAccount(Env.getCtx(), C_Bank_Account_ID, null);
			MBank bnk = new MBank(Env.getCtx(), bnc.getC_Bank_ID(), null);
			bankAccList.add(C_Bank_Account_ID);
			Label bnclabel = new Label(bnk.getName() + "-" + bnc.getAccountNo());
			bnclabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(bnclabel,3);
	
			Label chkNolabel = new Label(""+checkNo);
			chkNolabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(chkNolabel,2);
	
			Label payTolabel = new Label(""+payTo);
			payTolabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(payTolabel,2);
	
			Label mrnlabel = new Label(""+mrNo);
			mrnlabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(mrnlabel,2);
	
			rcvProductColRow.appendCellChild(accpay,2);

			Label paylabel = new Label(""+payAmt);
			paylabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(paylabel,2);
			
			
			payTotal=payTotal.add(payAmt);
		}

	} // addDisplay

	private int getTrxOrg(int T_Bill_Checking_ID) {
		int ltdOrg_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		MBillChecking billCheck = new MBillChecking(Env.getCtx(), T_Bill_Checking_ID, null);

		/*
		 * String sql = " Select io.parent_org_id from T_Bill_Checking m " +
		 * " join AD_Org o on (o.AD_Org_ID=m.AD_Org_ID) " +
		 * " join AD_OrgInfo io on (o.AD_Org_ID=io.AD_Org_ID) " +
		 * " where T_Bill_Checking_ID = "+T_Bill_Checking_ID+" ";
		 */
		String sql = " select ad_org_id from ad_org where ad_org_id=(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ("
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = " + billCheck.getAD_Org_ID()
				+ " UNION" + " SELECT org.ad_org_id, org.parent_org_id" + " FROM" + " included_ad_orginfo orgr"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))" + " SELECT ad_org_id"
				+ " FROM included_ad_orginfo" + " WHERE parent_org_id is null" + " ) ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ltdOrg_ID = rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return ltdOrg_ID;

	}

//	private KeyNamePair[] getBankAcc(int ltdOrg_ID, int org_ID) {
//		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
//		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
//				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
//				// ====blocked by shusmita on 2020-10-11 as their requirement
//				// +" and ( ba.AD_Org_ID="+ltdOrg_ID+" or ba.AD_Org_ID="+org_ID+")"
//				+ "  and ba.ad_org_id in \n" + " (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS \n"
//				+ " ( SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = " + org_ID + " \n"
//				+ " UNION SELECT org.ad_org_id, org.parent_org_id FROM included_ad_orginfo orgr \n"
//				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id)\n"
//				+ " ) SELECT ad_org_id FROM included_ad_orginfo \n" + " ) " + " order by bankAcc ";
//
//		return DB.getKeyNamePairs(sql, true);
//	}

//	private KeyNamePair[] getBankAccOfKFG() {
//		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
//		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
//				+ " join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) " + " where ba.ad_client_id=" + AD_Client_ID
//				+ " and ba.AD_Org_ID=1000000 " + " order by bankAcc ";
//
//		return DB.getKeyNamePairs(sql, true);
//	}

//	private KeyNamePair[] getAssignTo(int ltdOrg_ID) {
//		int user_ID = Env.getAD_User_ID(Env.getCtx());
//		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
//		MUser usr = new MUser(Env.getCtx(), user_ID, null);
//
//		String sql = " Select 	usr.AD_User_ID,bp.name||'['|| bp.value||']'" + " from 	AD_User_Roles ur"
//				+ " join AD_Role rl on (ur.AD_Role_ID = rl.AD_Role_ID)"
//				+ " join AD_User usr on (ur.AD_User_ID = usr.AD_User_ID)"
//				+ " join C_BPartner bp on (bp.C_BPartner_ID = usr.C_BPartner_ID)"
//				+ " where 	rl.name like 'Treasury Department%' and ur.isActive='Y' " + " and usr.ad_org_ID = "
//				+ usr.getAD_Org_ID() + " order by bp.name";
//		;
//		// + " and usr.AD_User_ID != "+user_ID;
//
//		return DB.getKeyNamePairs(sql, true);
//	}

	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		SelectBillListID.clear();
		invList.clear();
		AdvancePaymentCheck_List.clear();
		cashStatus = false;
		IsCashCheck = false;
		IsAdvanceCheck = false;

		if (saveList == null || saveList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Data To Save.");
			return;
		}

		
       try{
   			MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
   			getBillInvoice(T_Bill_Checking_ID);		
   			/**
   			 * Rifat added for check Withholding Tax Payable- Vendors
   			 * Date 05 Dec 2020
   			 */
   			int Withholding_Tax_ID=getWithholding_Tax();
   			if(Withholding_Tax_ID<1) {
   				FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding Tax Payable- Vendors Service Product Not Found");
   				isEntered = false;
   				return;
   			}
   			//Rifat end
   			
			/**
			 * Shusmita added for check Withholding VAT Payable-Vendors
			 * Date 2023-01-31
			 */
			int Withholding_VAT_ID=getWithholding_VAT();
			if(Withholding_VAT_ID<1) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding VAT Payable-Vendors Service Product Not Found");
				isEntered = false;
				return;
			}
			//Shusmita end
   			
   			if(trxDateField.getValue() == null){
   				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
   				isEntered = false;
   				return;
   			}
   			
   			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

   			String isPeriodOpen1= isPeriodOpen(DateAcct);
   			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
   			{
   				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
   				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
   				isEntered = false;
   				return ;
   			}
   			
			if (payTotal.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Total Payment amount must be greater than zero.");
				return;
			}

			if (payTotal.compareTo(bill.getnet_payable()) != 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Total Payment amount must be equal to bill net payable amount.");
				return;
			}

   			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

   			MBPartner billbp=new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),null);
   			
   			MBankAccount bc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);

   			String givenMovementList_msg="<b><font size=1> Confirm Payment </font></b>";
   			givenMovementList_msg=givenMovementList_msg+"<br>" +
   					"<table border='1'>" +
   						"<tr BGCOLOR='#C0C0C0'>" +
   						"<td><font size=1>Bill No</font></td>"+
   						"<td><font size=1>"+bill.getDocumentNo()+"</font></td>"+					
   						"<td><font size=1>Business Partner</font></td>"+
   						"<td colspan=2><font size=1>"+billbp.getValue()+"-"+billbp.getName()+"</font></td>" +
   						"<td><font size=1>Trx Date </font></td>"+
   						"<td><font size=1>"+DateAcct+"</font></td>" +
   						"</tr></table>" ;
   			
   			givenMovementList_msg=givenMovementList_msg+"<br> Payment Detail" +
   					"<table border='1'>" +
   					"<tr BGCOLOR='#339999'>" +
   					"<td ><font size=1>SL</font></td>" +
   					"<td ><font size=1>Bank Account</font></td>" +
   					"<td ><font size=1>Check No</font></td>" +
   					"<td ><font size=1>Pay To</font></td>" +
   					"<td  ><font size=1>Acc Payee Print</font></td>" +
   					"<td ><font size=1>Payment Amount</font></td>" ;
   			
   			BigDecimal total_paidAmt=Env.ZERO;
   			for(int i=0;i<saveList.size();i++) {
   				Vector line = (Vector)saveList.get(i);
   				int C_Bank_Account_ID = (Integer)line.get(0);
   				String checkNo=(String)line.get(1);
   				String payTo=(String)line.get(2);
   				String mrNo=(String)line.get(3);
   				BigDecimal payAmt=(BigDecimal)line.get(4);
   				Checkbox accpay = (Checkbox)line.get(5);
   				String acp="N";
   				if(accpay.isChecked())
   					acp="Y";
   				
   				int slno=i+1;
   				MBankAccount bnc = new MBankAccount(Env.getCtx(), C_Bank_Account_ID, null);
   				MBank bnk = new MBank(Env.getCtx(), bnc.getC_Bank_ID(), null);
   				String bankAcc=bnk.getName() + "-" + bnc.getAccountNo();
   				
   				total_paidAmt= total_paidAmt.add(payAmt);

				givenMovementList_msg=givenMovementList_msg+"" +
			      		"<tr>" +
			      		"<td BGCOLOR='#87AFC7'><font size=-2>"+slno+"</font></td>" +
			      		"<td BGCOLOR='#87AFC7'><font size=-2>"+bankAcc+"</font></td>" +
			      		"<td BGCOLOR='#87AFC7'><font size=-2>"+checkNo+"</font></td>" +
			      		"<td BGCOLOR='#87AFC7'><font size=-2>"+payTo+"</font></td>" +
			      		"<td BGCOLOR='#87AFC7'><font size=-2>"+acp+"</font></td>" +
			      		"<td BGCOLOR='#87AFC7' align=right><font size=-2>"+payAmt+"</font></td>" +
						"</tr>" ;	
   			}
   			
   			givenMovementList_msg=givenMovementList_msg+		
   			"<tr BGCOLOR='#339999'><td colspan=4 align=right><font size=1.5>Grand Total : </font></td>" +
   			"<td colspan=2 align=right><font size=1.5>"+total_paidAmt+"</font></td>" +
   			"</tr>";	
   			
   			givenMovementList_msg=givenMovementList_msg+"</table><br> Bill Invoice Detail" +
   					"<table border='1'>" +	
   					"<tr BGCOLOR='#339999'>" +
   					"<td ><font size=1>Inv Docno</font></td>" +
   					"<td ><font size=1>Inv Amount</font></td>" +
   					"<td  ><font size=1>Paid Amount</font></td>" +
   					"<td ><font size=1>UnAllocated Amount</font></td>" ;
   			
   			BigDecimal grandTotal=Env.ZERO;
   			BigDecimal totalwrtOff=Env.ZERO;
   			BigDecimal totalUnAllocatedAmt=Env.ZERO; 
   			
			
			for(int i=0;i<invList.size();i++){
				Vector line=(Vector)invList.get(i);
				int invID=(Integer)line.get(0);

				BigDecimal payamt=(BigDecimal)line.get(1);
				MInvoice inv=new MInvoice(Env.getCtx(),invID,null);

				BigDecimal totalPayAmt=payamt; //.add(writeOffAmt);
				
				BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				totalUnAllocatedAmt=(totalUnAllocatedAmt.add(ununallocatedAmt));
				
				int invOrg_id=invOrgCheckWithGivenOrg(invID);
				MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
				
				if(!bill.IsCash())
				{
					if(invOrg_id <= 0){
						FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org.getName());
						isEntered = false;
						return;
					}
				}
				
	   			givenMovementList_msg=givenMovementList_msg+
	   					"<tr BGCOLOR='#C0C0C0'>" +
	   					"<td ><font size=1>"+inv.getDocumentNo()+"</font></td>" +
	   					"<td align=right ><font size=1>"+inv.getGrandTotal()+"</font></td>" +
	   					"<td align=right ><font size=1>"+payamt.setScale(2, BigDecimal.ROUND_HALF_UP)+"</font></td>" +
	   					"<td align=right><font size=1>"+ununallocatedAmt.setScale(2, BigDecimal.ROUND_HALF_UP)+"</font></td>" ;
	   			
	   			grandTotal=grandTotal.add(payamt);

			}
			  		
   			grandTotal=grandTotal.setScale(2, BigDecimal.ROUND_HALF_UP);
             
   			if(!bill.isAdvancePayment()) {
   				if(totalUnAllocatedAmt.compareTo(payTotal)<0)
   				{
   					FDialog.error(m_WindowNo, form, "Error", "Payment amount can not be greater than total unallocated amount of all Invoices added in this bill.");
   					isEntered = false;
   					return;
   				}	
   			}
   		
   			givenMovementList_msg=givenMovementList_msg+		
   			"<tr BGCOLOR='#339999'><td colspan=2><font size=1.5>Grand Total : </font></td>" +
   			"<td  align=right><font size=1.5>"+grandTotal+"</font></td>" +
   			"<td align=right><font size=1.5>"+totalUnAllocatedAmt.setScale(2, BigDecimal.ROUND_HALF_UP)+"</font></td>" +

   			"</tr>";	
   			
   			givenMovementList_msg=givenMovementList_msg+"</table><table>";

   			
			try {
				FDialog.ask(m_WindowNo, form, "", givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								if (cashStatus == false) {
									cmd_save();
									reset_window();
								} 
							} catch (Exception e) {
								// TODO: handle exception
							}
						} else {
							return;
						}
					}
				});
			} catch (Exception e) {

			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
		}
	}
		
		private int invOrgCheckWithGivenOrg(int invID)
		{
			int ad_org_id=0;
			
			String sql = " Select inv.AD_org_ID"
					    +" from 	C_invoice inv"
					    +" where inv.C_Invoice_ID="+invID
					    +" and inv.AD_Org_ID in "
					    +" (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
					    +" SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+AD_Org_ID
					    +" UNION "
					    +" SELECT org.ad_org_id, org.parent_org_id "
					    +" FROM included_ad_orginfo orgr, ad_orginfo org "
					    +" WHERE orgr.ad_org_id = org.parent_org_id) "
					    +" SELECT ad_org_id "
					    +" FROM included_ad_orginfo) " ;

			
			ResultSet rs=null;
			PreparedStatement pstmt=null;		
					
			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while(rs.next()){
					ad_org_id=rs.getInt(1);
				}
			} catch (SQLException e) {
				e.printStackTrace();
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			return ad_org_id;
		}

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */
	int paymentId = 0;

	private void cmd_save() throws Exception {

		Timestamp assign_Date = new Timestamp(System.currentTimeMillis());// (Timestamp)Env.getContextAsDate(Env.getCtx(),
		

		if (saveList == null || saveList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Data To Save.");
			return;
		}

   			MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
   			getBillInvoice(T_Bill_Checking_ID);		
   			/**
   			 * Rifat added for check Withholding Tax Payable- Vendors
   			 * Date 05 Dec 2020
   			 */
   			int Withholding_Tax_ID=getWithholding_Tax();
   			if(Withholding_Tax_ID<1) {
   				FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding Tax Payable- Vendors Service Product Not Found");
   				isEntered = false;
   				return;
   			}
   			//Rifat end
   			
			/**
			 * Shusmita added for check Withholding VAT Payable-Vendors
			 * Date 2023-01-31
			 */
			int Withholding_VAT_ID=getWithholding_VAT();
			if(Withholding_VAT_ID<1) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding VAT Payable-Vendors Service Product Not Found");
				isEntered = false;
				return;
			}
			//Shusmita end
   			
   			if(trxDateField.getValue() == null){
   				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
   				isEntered = false;
   				return;
   			}
   			
   			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

   			String isPeriodOpen1= isPeriodOpen(DateAcct);
   			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
   			{
   				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
   				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
   				isEntered = false;
   				return ;
   			}
   			
			if (payTotal.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Total Payment amount must be greater than zero.");
				return;
			}

			if (payTotal.compareTo(bill.getnet_payable()) != 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Total Payment amount must be equal to bill net payable amount.");
				return;
			}   			

   			BigDecimal grandTotal=Env.ZERO;
   			BigDecimal totalwrtOff=Env.ZERO;
   			BigDecimal totalUnAllocatedAmt=Env.ZERO; 
   			
			
			for(int i=0;i<invList.size();i++){
				Vector line=(Vector)invList.get(i);
				int invID=(Integer)line.get(0);

				BigDecimal payamt=(BigDecimal)line.get(1);
				MInvoice inv=new MInvoice(Env.getCtx(),invID,null);

				BigDecimal totalPayAmt=payamt; //.add(writeOffAmt);
				
				BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				totalUnAllocatedAmt=(totalUnAllocatedAmt.add(ununallocatedAmt));
				
				int invOrg_id=invOrgCheckWithGivenOrg(invID);
				MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
				
				if(!bill.IsCash())
				{
					if(invOrg_id <= 0){
						FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org.getName());
						isEntered = false;
						return;
					}
				}

			}	
             
   			if(!bill.isAdvancePayment()) {
   				if(totalUnAllocatedAmt.compareTo(payTotal)<0)
   				{
   					FDialog.error(m_WindowNo, form, "Error", "Payment amount can not be greater than total unallocated amount of all Invoices added in this bill.");
   					isEntered = false;
   					return;
   				}	
   			}

   			

		Boolean iscommit = true;
		iscommit = true;
		info = "";

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBillRcvByTreasury"), true);
			trx.start();

			String paymentDocNo_str_All = "";
			String paymentID_str_All = "";
			boolean isHeaderSave = false;
			MAllocationHdr alloc = null;
			int allocationHeader_ID = 0;
			
			HashMap payInfo= new HashMap();
			BigDecimal total_paidAmt=Env.ZERO;
			String check_info="";

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				// =================================Added from Payment
	   			for(int k=0;k<saveList.size();k++) {
	   				Vector line1 = (Vector)saveList.get(k);
	   				int C_Bank_Account_ID = (Integer)line1.get(0);
	   				String checkNo=(String)line1.get(1);
	   				String payTo=(String)line1.get(2);
	   				String mrNo=(String)line1.get(3);
	   				BigDecimal t_payAmt=(BigDecimal)line1.get(4);
	   				Checkbox accpay = (Checkbox)line1.get(5);
	   				String accPay="N";
	   				if(accpay.isChecked())
	   					accPay="Y";

					boolean IsReceipt = false;
					String paymentDocNo_str = "";
	
					String desc = "Payment From Multiple Payment Form For Bill : "+bill.getDocumentNo()+"| bill ID :"+T_Bill_Checking_ID
							+ "|" + descField.getValue();
	
					MPaymentExt pay = new MPaymentExt(Env.getCtx(), 0, get_TrxName());
					pay.setAD_Org_ID(ltdOrgID);
					pay.setIsReceipt(IsReceipt);
					pay.setC_BPartner_ID(bill.getC_BPartner_ID());
					pay.setDocStatus(pay.DOCSTATUS_Drafted);
					pay.setDocAction(pay.DOCACTION_Complete);
					pay.setDateAcct(DateAcct);
					pay.setDateTrx(DateAcct);
	
					pay.setC_BankAccount_ID(C_Bank_Account_ID);
					pay.setAD_OrgTrx_ID(ltdOrgID);
					pay.setDescription(desc);
					pay.setC_Currency_ID(322); // BDT
					pay.setPayAmt(t_payAmt);
					pay.setR_PnRef_DC(accPay + "-" + payTo);
	
					if (checkNo != null && !checkNo.equals("")) {
						pay.setCheckNo(checkNo);
						pay.setDocumentNo(checkNo);
					}
	
					if (mrNo != null && !mrNo.equals("")) {
						pay.setmrnumber(mrNo);
					}
					
					
					//===Added by Shusmita on 2024-09-23 for advance payment with charge

					if(bill.isAdvancePayment()) {											
						pay.setC_Order_ID(bill.getC_Order_ID());						
						pay.setisAdvancePayment("Y");
						pay.setadvCharge_ID(bill.getadvPay_Charge_ID());						
					}
					//==End on 2024-09-23

					boolean isSaveSO = pay.save();
					paymentId = pay.get_ID();
	
					if (!isSaveSO) {
						iscommit = false;
						info = info + "\n<font color=red size=3>Error : Payment not saved.<font>";
					}
					
					//======Added by shusmita on 2022-04-11=======
					String sms = "";
					int paymentId = pay.get_ID();
					paymentDocNo_str = pay.getDocumentNo();
					sms = paymentDocNo_str + " Payment Id:" + paymentId;
					if (paymentDocNo_str_All.equals("")) {
						paymentDocNo_str_All = paymentDocNo_str;
					} else {
						paymentDocNo_str_All = paymentDocNo_str_All + "," + paymentDocNo_str;
					}
					if (paymentID_str_All.equals("")) {
						paymentID_str_All = "" + paymentId;
					} else {
						paymentID_str_All = paymentID_str_All + "," + paymentId;
					}

					String t_payAmt_info="";
					if(t_payAmt.compareTo(Env.ZERO)>0) {
						BigDecimal floor_no=t_payAmt.setScale(0,BigDecimal.ROUND_FLOOR);
						BigDecimal decimal_no=t_payAmt.subtract(floor_no);
						DecimalFormat df = new DecimalFormat("#,###");
						String amt=df.format(t_payAmt.setScale(0,BigDecimal.ROUND_HALF_UP));
						if(decimal_no.compareTo(Env.ZERO) > 0) {
							 df = new DecimalFormat("#,###.00");
							 amt=df.format(t_payAmt.setScale(2,BigDecimal.ROUND_HALF_UP));
						}
						t_payAmt_info= amt;
					}
					if(check_info.equals("")){
						check_info=""+checkNo+" ["+t_payAmt_info+"]";
					}
					else{
						check_info=check_info+","+checkNo+" ["+t_payAmt_info+"]";
					}

					boolean isProcessed = false;
					if (iscommit != false) {
						isProcessed = pay.processIt(pay.DOCACTION_Complete);
						if (isProcessed && iscommit != false) {
							pay.setDocStatus("CO");
							boolean isInvSave = pay.save();
							if (isInvSave != false) {
								total_paidAmt=total_paidAmt.add(t_payAmt);
								payInfo.put(paymentId, t_payAmt);
							} else {
								iscommit = false;
								info = info + "\n<font color=red size=3>Error : Payment  Not Saved.\n";
							}
						} else {
							iscommit = false;
							info = info + "\n<font color=red size=3>Error : Payment :" + pay.getDocumentNo()
									+ " Not Completed.\n";
						}
					}
	   			}
	   			
	   			//==============Allocation Payment With Invoice
	   			
	   			if (iscommit != false && total_paidAmt.compareTo(Env.ZERO)>0 ) {

					/**
					 * Rifat added For TDS 
					 */
					for (int i=0; i<invList.size()&&total_paidAmt.compareTo(Env.ZERO)>0 && (iscommit == true) ; i++)
					{										
						Vector line=(Vector)invList.get(i);
						
						BigDecimal TDSAmt=(BigDecimal)line.get(2);
						//BigDecimal TDSAmt=new BigDecimal((Integer) line.get(2));
						int X_T_Bill_MR_ID=(Integer)line.get(3);
						int invID=(Integer)line.get(0);
						int T_Bill_Checking_ID = (Integer)line.get(4);
						if(invID>0 && X_T_Bill_MR_ID>0 && TDSAmt.signum()!=0)
							iscommit=CreateInvoice(X_T_Bill_MR_ID,invID,TDSAmt,Withholding_Tax_ID,T_Bill_Checking_ID,"TDS");  //Need to Re-check 
						//====Added by Shusmita on 2023-01-31 For VDS
						X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
						if(invID>0 && X_T_Bill_MR_ID>0 && blmr.getVDS_Amt().signum()!=0) {
							iscommit=CreateInvoice(X_T_Bill_MR_ID,invID,blmr.getVDS_Amt(),Withholding_VAT_ID,T_Bill_Checking_ID,"VDS");
						}
					}
					//rifat end
					for (int i = 0; i < invList.size() && total_paidAmt.compareTo(Env.ZERO) > 0 && (iscommit == true); i++) {
						Vector line = (Vector) invList.get(i);
						int invID = (Integer) line.get(0);
						BigDecimal payAmt=(BigDecimal)line.get(1);
						MInvoice inv = new MInvoice(Env.getCtx(), invID, get_TrxName());

						BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

						BigDecimal payamt = payAmt;
						BigDecimal writeOffAmt = Env.ZERO; 
				
						BigDecimal TDSAmt=(BigDecimal)line.get(2); 
						payamt=payamt.subtract(TDSAmt);
						
						//====added on 2023-03-19 to Subtract VDS amount 
						int X_T_Bill_MR_ID=(Integer)line.get(3);
						X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
						payamt=payamt.subtract(blmr.getVDS_Amt());
						//===End
						
						if (payamt.compareTo(Env.ZERO) <= 0) {
							continue;
						}

						if (payamt.compareTo(unallocatedAmt) > 0)
							payamt = unallocatedAmt;
						
						BigDecimal remainAmt=payamt;
						Iterator iterator = payInfo.keySet().iterator(); 
						while( iterator. hasNext() && remainAmt.compareTo(Env.ZERO) > 0 && (iscommit == true))
						{							
							int payment_ID = (Integer)iterator.next();
							BigDecimal paidAmt=(BigDecimal)payInfo.get(payment_ID);
							BigDecimal allocateAmt=remainAmt;
							
							//========Added by Shusmita on 2022-11-03
							if (paidAmt.compareTo(Env.ZERO) <= 0) {
								continue;
							}
							//========End by Shusmita on 2022-11-03

							
							if (remainAmt.compareTo(paidAmt) >= 0) {
								allocateAmt = paidAmt;
								paidAmt = Env.ZERO;
							} else {
								paidAmt = paidAmt.subtract(allocateAmt);
							}
							
							BigDecimal overUnderAmt = remainAmt.subtract(allocateAmt);

							if ((overUnderAmt.abs()).compareTo(Env.ONE) < 0) {
								writeOffAmt = overUnderAmt;
								overUnderAmt = Env.ZERO;
							}
							
							remainAmt=remainAmt.subtract(allocateAmt.add(writeOffAmt));

							if (!isHeaderSave && iscommit != false) {
								alloc = new MAllocationHdr(Env.getCtx(), 0, get_TrxName());
								alloc.setAD_Org_ID(inv.getAD_Org_ID());
								alloc.setC_Currency_ID(322); // BDT
								alloc.setDateAcct(DateAcct);
								alloc.setDateTrx(DateAcct);
								boolean isAllocSave = alloc.save();
								if (isAllocSave) {
									isHeaderSave = true;
									allocationHeader_ID = alloc.getC_AllocationHdr_ID();
								} else {
									info = info
											+ "\n<font color=red size=3>Error :Allocation header not saved.</font>";
									iscommit = false;
								}
							}

							if (isHeaderSave && alloc != null && alloc.getC_AllocationHdr_ID() > 0
									&& iscommit != false) {
								MAllocationLine aLine = new MAllocationLine(Env.getCtx(), 0, get_TrxName());
								aLine.setAD_Org_ID(inv.getAD_Org_ID());
								aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());
								aLine.setC_BPartner_ID(inv.getC_BPartner_ID());
								aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
								aLine.setDateTrx(DateAcct);
								aLine.setC_Payment_ID(payment_ID);

								aLine.setAmount(allocateAmt.negate());
								aLine.setWriteOffAmt(writeOffAmt.negate());
								aLine.setOverUnderAmt(overUnderAmt.negate());
								if (!aLine.save()) {
									info = info
											+ "\n<font color=red size=3>Error :Allocation Line not saved for inv : "
											+ inv.getDocumentNo() + "</font>";
									iscommit = false;
								}
								else {
									//BigDecimal updated_payAmt =paidAmt.subtract(payamt);
									payInfo.put(payment_ID,paidAmt);
								}
							}
						}
					}
				}
	   			
	   			//=================
	   			
				if (alloc != null && alloc.getC_AllocationHdr_ID() > 0) {
					String docstatus = alloc.completeIt();
					if (docstatus.equals(alloc.DOCSTATUS_Completed)) {
						alloc.setDocStatus(docstatus);
						if (!alloc.save()) {
							info = info + "Allocation header not saved";
							iscommit = false;
						}
					} else {
						info = info + "\n<font color=red size=3>Error :Allocation not completed.</font>";
						iscommit = false;
					}
				}
				
				if(iscommit == true){
					X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
					billCheck.setisPaymentCreated(true);
					//billCheck.setC_Payment_ID(pay.getC_Payment_ID());
					billCheck.setSplitPaymentNo(paymentDocNo_str_All);
					if(!billCheck.save()){
						info=info+"\n<font color=red size=3>Error :Bill Checking not updated.</font>";
						iscommit=false;
					}

				}
				
				// =======================================================================================FOR
				// PRINT & SMS
				if (iscommit != false) {
					// trx.getConnection().commit();
					trx.commit();

					info = info + " Payment Document No : " + paymentDocNo_str_All;
					info = "<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"
							+ info + "</n>";
					
					try {
						
						HashMap payMap=payInfo;
						String payIDs=paymentID_str_All;
						
						FDialog.ask(m_WindowNo, form, "", "" + info, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										/*Iterator iterator = payMap.keySet().iterator(); 
										while( iterator. hasNext())
										{							
											int payment_ID = (Integer)iterator.next();
											BigDecimal paidAmt=(BigDecimal)payMap.get(payment_ID);
											
											printPayment(payment_ID);
										}*/
										printPayment(payIDs);
									} catch (Exception e) {
										e.printStackTrace();
										// FDialog.error(m_WindowNo, this, "Cheque can not be printed.");
									}
								}

							}
						});
					} catch (Exception e) {

					}

					String emailMsg = "";
					/* Blocked temporarily as Email is not set up in live server */
					// emailMsg=sendEMailToBank(checkNoField.getValue(),paymentDocNo_str_All,actualPayAmt,DateAcct);

					// to do
					int sms_no = sendConfirmationSMS(C_BPartner_ID, total_paidAmt, check_info,DateAcct);
					if (sms_no > 0) {
						emailMsg = emailMsg + "</br> SMS is sent to Business Partner";
					} else {
						emailMsg = emailMsg + "</br> SMS can not be sent.";
					}

					FDialog.info(m_WindowNo, form, emailMsg);

				}

				// =================================Payment End

				if (iscommit == true) {
					trx.commit();
					try {
						clear();
						// SessionManager.getAppDesktop().closeActiveWindow();
					} catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
					}
					FDialog.info(m_WindowNo, form, "Payment Received Successfully.");
				} else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					// info = "<br><font color=red>Error: Document Not Saved. Please try
					// again.</font>";
					FDialog.info(m_WindowNo, form, "info", info);
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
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
			// FDialog.info(m_WindowNo, form, info);
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);

		} finally {
			if (trx != null)
				trx.close();
			set_TrxName(null);
		}
	}

	/** added by priyanka **/
	private void makeCashPayment() {
		try {
			Boolean isCommit = true;
			info = "";
			int cashPayment_str = 0;
			boolean IsReceipt = false;
			if (ltdOrgID == 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				isEntered = false;
				return;
			}

			if (trxDateField.getValue() == null) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
				isEntered = false;
				return;
			}

			Timestamp DateAcct = (Timestamp) trxDateField.getValue();

			String isPeriodOpen1 = isPeriodOpen(DateAcct);
			if (isPeriodOpen1 != null && !isPeriodOpen1.equals("")) {
				isPeriodOpen1 = "Period for Transaction Date is not opened yet,Can not continue. <br>" + isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				isEntered = false;
				return;
			}
			
			/**
			 * Rifat added for check Withholding Tax Payable- Vendors
			 * Date 14 April 2021
			 */
			int Withholding_Tax_ID=getWithholding_Tax();
			if(Withholding_Tax_ID<1) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding Tax Payable- Vendors Service Product Not Found");
				isEntered = false;
				return;
			}
			//Rifat end
			
			/**
			 * Shusmita added for check Withholding VAT Payable-Vendors
			 * Date 2023-01-31
			 */
			int Withholding_VAT_ID=getWithholding_VAT();
			if(Withholding_VAT_ID<1) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding VAT Payable-Vendors Service Product Not Found");
				isEntered = false;
				return;
			}
			//Shusmita end
			
//			BigDecimal payAmount=Env.ZERO;
//			if(payAmtField.getValue() !=null)
//			{
//				payAmount=(BigDecimal)payAmtField.getValue();				
//				if( payAmount.compareTo(Env.ZERO) <= 0){
//					FDialog.error(m_WindowNo, this, "FillMandatory", "Payment amount must be greater than zero.");
//					isEntered = false;
//					return;
//				}
//			}
//			else{
//				FDialog.error(m_WindowNo, form, "FillMandatory", "Please give valid payment amount.");
//				isEntered = false;
//				return;				
//			}

			// totalActualAmount
			// ltdOrgID
			boolean is_selected = false;

//			if(AD_TrxOrg_ID <= 0){
//				AD_TrxOrg_ID = AD_Org_ID;
//			}

			String payTo = "";

			if (payToField.getValue() != null)
				payTo = payToField.getValue();

			String accPay = "N";
			if (accPayField.isChecked())
				accPay = "Y";

			trx = null;
			trx = Trx.get(Trx.createTrxName("BillPayCashJournal"), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Order Not Save");
				return;
			}
			if (trx.isActive()) {
				Long beginTime = (new java.util.Date()).getTime();
				String desc = "|" + descField.getValue();

				MCash cash = new MCash(Env.getCtx(), 0, get_TrxName());
				cash.setAD_Org_ID(ltdOrgID);
				cash.setName(beginTime.toString());
				cash.setDateAcct(DateAcct);
				cash.setStatementDate(DateAcct);
			    cash.setC_CashBook_ID(C_CashBook_ID);
			    cash.set_ValueOfColumn("C_BPartner_ID", C_BPartner_ID); //cash.setC_BPartner_ID(C_BPartner_ID);
				cash.setBeginningBalance(Env.ZERO);
				cash.setEndingBalance(Env.ZERO);
				cash.setDescription(desc);
				IsReceipt = cash.save();
				if (IsReceipt == false) {
					isCommit = false;
					info = info + " Cash Journal Not Saved.";
				} else {
					/**
					 * Rifat added For TDS 
					 * Date 14 April 2021
					 */
					for (int i=0;i<invList.size() && isCommit == true;i++)
					{										
						Vector line=(Vector)invList.get(i);
						BigDecimal TDSAmt=(BigDecimal)line.get(2);
						int X_T_Bill_MR_ID=(Integer)line.get(3);
						int invID=(Integer)line.get(0);
						int T_Bill_Checking_ID = (Integer)line.get(4);

						if(invID>0 && X_T_Bill_MR_ID>0 && TDSAmt.signum()!=0)
							isCommit=CreateInvoice(X_T_Bill_MR_ID,invID,TDSAmt,Withholding_Tax_ID,T_Bill_Checking_ID,"TDS");
						//====Added by Shusmita on 2023-01-31 For VDS
						X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
						if(invID>0 && X_T_Bill_MR_ID>0 && blmr.getVDS_Amt().signum()!=0) {
							isCommit=CreateInvoice(X_T_Bill_MR_ID,invID,blmr.getVDS_Amt(),Withholding_VAT_ID,T_Bill_Checking_ID,"VDS");
						}
					}
					//rifat end
					
					int lineNo = 10;
					for (int i = 0; i < invList.size() && isCommit == true; i++) {
						is_selected = true;
						Vector line = (Vector) invList.get(i);
						int invID = (Integer) line.get(0);
						MInvoice minvoice = new MInvoice(Env.getCtx(), invID, get_TrxName());

						//WNumberEditor payAmt = (WNumberEditor) line.get(1);
						BigDecimal payAmt=(BigDecimal)line.get(1);
						//BigDecimal payAmt = new BigDecimal((Integer) line.get(1));
						BigDecimal payamt =  payAmt;
						
						/**
						 * Rifat added For TDS 
						 * Date 15 April 2021
						 */
						BigDecimal TDSAmt=(BigDecimal)line.get(2);
						payamt=payamt.subtract(TDSAmt);
						//rifat END
						
						//====added on 2023-03-19 to Subtract VDS amount 
						int X_T_Bill_MR_ID=(Integer)line.get(3);
						X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
						payamt=payamt.subtract(blmr.getVDS_Amt());
						//===End

						MCashLine cashline = new MCashLine(cash);
						cashline.setCashType("I");
						cashline.setC_Currency_ID(322); // BDT
						cashline.setC_Invoice_ID(invID);
						cashline.setInvoice(minvoice);
						cashline.setDescription(desc); // ====added on 2020-08-23
//						if(C_Activity_ID > 0)
//							cashline.setC_Activity_ID(C_Activity_ID); 
//						else
//							cashline.setC_Activity_ID(1000002);

						cashline.setLine(lineNo);
						cashline.setAmount(payamt.negate());
						//cashline.setDescription("Invoice Document No: " + minvoice.getDocumentNo());
						IsReceipt = cashline.save();
						if (IsReceipt == false) {
							isCommit = false;
							info = info + "<br><font color=red>Error: Payment Not Saved.Please try again.</font>";
						}
						lineNo = lineNo + 10;
					}
					if (isCommit == true) {
						cash.setDocAction(cash.DOCACTION_Complete);
						IsReceipt = cash.processIt(cash.DOCACTION_Complete);
						cashPayment_str = cash.get_ID();
						if (IsReceipt == false) {
							isCommit = false;
						} else {
							cash.setDocStatus("CO");
							boolean isInvSave = cash.save();
							if (isInvSave == false) {
								isCommit = false;
							}
						}
					}
					if (isCommit == true) {
						for (int i = 0; i < SelectBillListID.size(); i++) {
							X_T_Bill_Checking billCheck = new X_T_Bill_Checking(Env.getCtx(),(Integer) SelectBillListID.get(i),get_TrxName());
							billCheck.setisPaymentCreated(true);
							billCheck.setC_Cash_ID(cash.get_ID());
							if (!billCheck.save()) {
								info = info + "\n<font color=red size=3>Error :Bill Checking not updated.</font>";
								isCommit = false;
							}
						}
					}
				}

				if (isCommit == true) {
					try {
						trx.commit();
						// info = info +" GL Journal Document No: "+ GL_JournalBatchDocNo + "";
						info = info + "\n" + "Created Cash Journal ID " + cashPayment_str;
						FDialog.info(m_WindowNo, form, info);
						// SessionManager.getAppDesktop().closeActiveWindow();
					} catch (Exception e3) {
						try {
							trx.rollback();
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						}
						info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
						// FDialog.info(m_WindowNo, this, "trx Rollback Excep."+" Date Not Save.
						// "+info);

					}
				} else {
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					// FDialog.info(m_WindowNo, this, "trx Rollback Excep."+" Date Not Save.
					// "+info);
				}
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again.");
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void clear() {
		// assignedTo_ID=0;
		// assignedToField.setValue(null);
		addReceiveLines();
		
		T_Bill_Checking_ID = 0;
		C_Bank_Account_ID=0;
		AD_Org_ID= 0;
		ltdOrgID=0;
		
		billOrgField.setValue("");
		bill_ltdOrgField.setValue("");
		expectedPayDateField.setValue("");
		billAmtField.setValue("");
		netAmtField.setValue("");
		billBPField.setValue("");
		bankAccField.setValue("");
		totalPayAmtField.setValue("");
		
		billNoField.setValue(null);
		billNoField.removeAllItems();
		KeyNamePair[] billNoFieldKeyNamePair = getBillofLoginUser();
		
		for (int i = 0; i < billNoFieldKeyNamePair.length; i++)
		{
			billNoField.appendItem(billNoFieldKeyNamePair[i].getName(), billNoFieldKeyNamePair[i]);
		}
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		if (e.getSource() == payAmtField) {
			if(payAmtField.getValue() != null) {
				BigDecimal pamt=(BigDecimal)payAmtField.getValue();
				BigDecimal newTotal=payTotal.add(pamt);
				
				MBillChecking bill= new MBillChecking(Env.getCtx(), T_Bill_Checking_ID, null);
				
				if(newTotal.compareTo(bill.getnet_payable()) > 0){
					FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(),
							"Payment Amount can be greater than net payable amount ."));
					payAmtField.setValue(null);
					return;
				}
				
				if(checkNoField.getValue() == null || checkNoField.getValue().equals("")){
					FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(),
							"Please Enter Check No."));
					payAmtField.setValue(null);
					return;
				}
				
				addDisplay(saveList.size() + 1, 0);
				totalPayAmtField.setValue(""+payTotal);
				
				checkNoField.setValue("");
				payToField.setValue("");
				moneyReceiptField.setValue("");
				payAmtField.setValue(null);
			}
			
		}

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	// Addd
	private Vector getBillInvoice(int billid) {

		invList.clear();
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		// String sql = "Select T_Bill_MR_ID from T_Bill_MR where C_Invoice_ID is not
		// null and C_Invoice_ID > 0 and paymentamt > 0 and T_Bill_Checking_ID=
		// "+T_Bill_Checking_ID;
		String sql = "Select blmr.C_Invoice_ID"
				+ ",coalesce(PaymentAmt,0)-(coalesce(allocatedVAT_Amt,0)+coalesce(allocatedTax_Amt,0)+coalesce(allocatedOther_Amt,0)+coalesce(blmr.allocatedSD_Amt,0)) "
				+", coalesce(TDS_Amt,0) TDS_Amt, blmr.T_Bill_MR_ID, bl.T_Bill_Checking_ID "
				+ "from T_Bill_Checking bl "
				+ "Join T_Bill_MR blmr on (bl.T_Bill_Checking_ID = blmr.T_Bill_Checking_ID) "
				+ "where blmr.C_Invoice_ID is not null and blmr.C_Invoice_ID > 0 and paymentamt > 0 "
				+ "and bl.T_Bill_Checking_ID = " + billid + " ";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));	//C_Invoice_ID
				line.add(rs.getBigDecimal(2));	//PAID AMT
				line.add(rs.getBigDecimal(3));	//TDS_Amt
				line.add(rs.getInt(4)); //BL.T_Bill_MR_ID
				line.add(rs.getInt(5)); //BL.T_Bill_Checking_ID
				invList.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return null;
	}

	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID) {
		BigDecimal alloacted = Env.ZERO;

		String sql = " Select abs(sum(al.amount))" + " from 	C_invoice inv"
				+ " join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				+ " join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				+ " where inv.C_Invoice_ID=" + C_Invoice_ID + " and ah.docstatus in ('CO','CL') ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					alloacted = rs.getBigDecimal(1);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return alloacted;
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printPayment(String payment_ID) {

		// X_T_Bill_Checking billCheck = new X_T_Bill_Checking(Env.getCtx(),
		// T_Bill_Checking_ID, null);

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
					+ "WHERE Name='Multiple Cheque Print Format' ";
		
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();

			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
			rs = null;
			pstmt = null;
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				rs = null;
				pstmt = null;
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql, e1);
			}

			return false;
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				rs = null;
				pstmt = null;
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql, e1);
			}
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
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("C_Payment_ID");
			para.setP_String(payment_ID);
			para.setInfo("C_Payment_ID");
			
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;

		m_pi = new ProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());

		try {
			trx1 = Trx.get(Trx.createTrxName(trxName1+"-"+payment_ID), true);
			ReportStarter pp = new ReportStarter();
			boolean isprint = pp.startProcess(Env.getCtx(), m_pi, trx1);
			if (isprint) {
				// try {
				String updateSql = "Update C_Payment set isprinted='Y' where C_Payment_ID in ( " + payment_ID + " ) ";
				int a = DB.executeUpdate(updateSql);
				// } catch (Exception e) {
				// e.printStackTrace();
				// }
			} else {
				// try {
				String updateSql = "Update C_Payment set R_PnRef_DC='' where C_Payment_ID in (" + payment_ID+")";
				int a = DB.executeUpdate(updateSql);
				// } catch (Exception e) {
				// e.printStackTrace();
				// }

			}
			trx1.commit();
			trx1.close();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (trx1 != null) {
				trx1.close();
				trx1 = null;
			}
		}
		return true;
	}



	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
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
		/*
		 * Timestamp DateTrx = (Timestamp) dateField.getValue(); if
		 * (!MPeriod.isOpen(Env.getCtx(),
		 * DateTrx,MDocType.DOCBASETYPE_MaterialMovement)) { isPeriodOpen =
		 * "Error : PeriodClosed ";
		 * 
		 * }
		 */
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
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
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

	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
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

	private void reset_window() {
		orgField.setValue(null);
		bankField.setValue(null);
		bpartnerSearch.setValue(null);
		//billNoHeaderField.setValue(null);
		//trxDateField.setValue(null);
		depositDateField.setValue(null);
		checkNoField.setValue(null);
		moneyReceiptField.setValue(null);
		bdepositNoField.setValue(null);
		accPayField.setValue(null);
		payToField.setValue(null);
		descField.setValue(null);
		bill_no = null;
		m_selectionList.clear();
		m_selectionList1.clear();
		addReceiveLines();

	}
	
	/**
	 * Rifat added for check Withholding Tax Payable- Vendors
	 * Date 05 Dec 2020
	 */
	private int getWithholding_Tax(){
		int C_Charge_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		//String sql = " SELECT C_Charge_ID FROM C_Charge WHERE name = 'Withholding Tax Payable- Vendors' " ;
		String sql = " SELECT M_Product_ID FROM M_Product WHERE producttype='S' and name = 'Withholding Tax Payable- Vendors' " ;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				C_Charge_ID=rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return C_Charge_ID;
	}
	
	//===Added by Shusmita on 2023-01-31
	private int getWithholding_VAT(){
			int C_Charge_ID=0;
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			
			//String sql = " SELECT C_Charge_ID FROM C_Charge WHERE name = 'Withholding VAT Payable-Vendors' " ;
			String sql = " SELECT M_Product_ID FROM M_Product WHERE producttype='S' and name = 'Withholding VAT Payable-Vendors' " ;

			try {
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				if (rs.next()) {
					C_Charge_ID=rs.getInt(1);
				}
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			return C_Charge_ID;
		}

	private boolean CreateInvoice(int X_T_Bill_MR_ID, int invID, BigDecimal payAmt, int chargeID ,int T_Bill_Checking_ID,String ptype) {
//		int T_Bill_Checking_ID = (Integer) bill_List.get(0); // mahadi
		X_T_Bill_Checking billCheck = new X_T_Bill_Checking(Env.getCtx(), T_Bill_Checking_ID, get_TrxName());
		X_T_Bill_MR Bill_MR = new X_T_Bill_MR(Env.getCtx(), X_T_Bill_MR_ID, get_TrxName());
		Boolean IsCommit=true;
		X_T_Bill_MR billMr=new X_T_Bill_MR(Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
		MInvoice billInv=new MInvoice(Env.getCtx(),billMr.getC_Invoice_ID(),get_TrxName());
		BigDecimal billInvPayAmt=billMr.getPaymentAmt().subtract(billMr.getallocatedVAT_Amt()).subtract(billMr.getallocatedTax_Amt()).subtract(billMr.getallocatedOther_Amt());
		if(billInvPayAmt.compareTo(Env.ZERO) <= 0)
			return IsCommit;
		
		
		//String info="";
		int C_DocType_ID = getInv_DocType();
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");

		MInvoice invoice = new MInvoice (Env.getCtx(), 0,get_TrxName() );
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);
		invoice.setIsSOTrx(false);
		invoice.setPOReference("BillCheck:"+billCheck.getT_Bill_Checking_ID());
		invoice.setDescription(ptype+" Deduction for Bill : "+billCheck.getBill_Number());
		if(billCheck.getC_Order_ID() > 0){
			MOrder ordr=new MOrder (Env.getCtx(),billCheck.getC_Order_ID(),get_TrxName() );
			//=========================================Ayesha 13/06/2020
			
			/*invoice.setAD_Org_ID(ordr.getAD_Org_ID());
			invoice.setC_BPartner_ID(ordr.getC_BPartner_ID());
			invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
			invoice.setC_Order_ID(getC_Order_ID()); //============added on 2019-12-31*/
			
			invoice.setAD_Org_ID(billCheck.getAD_Org_ID()); //======Changed on 2020-02-11 
			invoice.setC_BPartner_ID(billCheck.getC_BPartner_ID()); //======Changed on 2020-02-11 
			invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
			 if(ordr.getC_DocType_ID()>0){
				 MDocType dt = MDocType.get(Env.getCtx(), ordr.getC_DocType_ID());
				if (dt.getName().equals("L/C Purchase Order")){
					invoice.setDescription("PO DocNo : "+ordr.getDocumentNo());
				}
				else {
					 invoice.setC_Order_ID(billCheck.getC_Order_ID()); //============added on 2019-12-31
				 }
			 }
			
			//=====================================Ayesha 13/06/2020
			
		}
		else{
			if(Bill_MR.getC_Invoice_ID() > 0){
				MInvoice inv=new MInvoice (Env.getCtx(),Bill_MR.getC_Invoice_ID(),get_TrxName() );
				invoice.setAD_Org_ID(inv.getAD_Org_ID());
				invoice.setC_BPartner_ID(inv.getC_BPartner_ID());
				invoice.setM_PriceList_ID(inv.getM_PriceList_ID());
			}
		}
		
		if (!invoice.save()){
			info=info+" Can not save Invoice.";
			IsCommit=false;
		}
		else{
			info=info+" Invoice : "+ invoice.getDocumentNo();
			
			MInvoiceLineExt invoiceline = new MInvoiceLineExt (invoice);
			
			//invoiceline.setC_Charge_ID(chargeID); 
			invoiceline.setM_Product_ID(chargeID);    
			invoiceline.setQtyInvoiced(Env.ONE);
			invoiceline.setQtyEntered(Env.ONE);
			invoiceline.setPriceActual(payAmt);
			invoiceline.setPriceEntered(payAmt);
			invoiceline.setPriceLimit(payAmt);
			invoiceline.setDescription("Bill Checking : "+billCheck.getT_Bill_Checking_ID());
			invoiceline.setTDSexempted(true); //=====Added on 2022-07-02
			invoiceline.setVDSexempted(true); //=====Added on 2022-07-02

			if (!invoiceline.save()){
				info=info+" Can not save Invoice Line for Product.";
				IsCommit=false;
			}			
		}
		
		if(IsCommit == true){
			boolean isProcessed=false;

			invoice.setDocAction(invoice.DOCACTION_Complete);
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			
			if(!isProcessed){
				IsCommit=false;
			}
			else
			{
				invoice.setDocStatus(invoice.DOCSTATUS_Completed);
				if(!invoice.save()) IsCommit=false;

				if(IsCommit !=false){
					BigDecimal creditMemoAmt=payAmt;

					
					BigDecimal unallocatedAmt=billInv.getGrandTotal().subtract(getUnAllocatedAmount(billMr.getC_Invoice_ID()));
					BigDecimal writeOffAmt=Env.ZERO;

					BigDecimal alloc_amt=Env.ZERO;
					
					
					if(billInvPayAmt.compareTo(unallocatedAmt) > 0) 
						billInvPayAmt = unallocatedAmt;
				
					if(creditMemoAmt.compareTo(billInvPayAmt) > 0){
						alloc_amt=billInvPayAmt;
					}
					else{
						alloc_amt=creditMemoAmt;
					}
					creditMemoAmt=creditMemoAmt.subtract(alloc_amt);

					BigDecimal overUnderAmt=unallocatedAmt.subtract(alloc_amt);
					BigDecimal overUnderAmt1=payAmt.subtract(alloc_amt);
					
					MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
					alloc.setAD_Org_ID(billInv.getAD_Org_ID());
					alloc.setC_Currency_ID(322); //BDT
					alloc.setDateAcct(DateTrx);
					alloc.setDateTrx(DateTrx);
					boolean isAllocSave=alloc.save();
					if(!isAllocSave){
						info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
						IsCommit=false;
					}

					if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsCommit !=false){
						MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
						aLine.setAD_Org_ID(billInv.getAD_Org_ID());
						aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
						aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
						aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
						aLine.setDateTrx(DateTrx);							
						aLine.setAmount(alloc_amt.negate());
						aLine.setWriteOffAmt(writeOffAmt.negate());
						aLine.setOverUnderAmt(overUnderAmt.negate());
					
						
						if(!aLine.save()){
							info=info+"\n<font color=red size=3>Error :Allocation Line not saved for invoice : "+billInv.getDocumentNo()+"</font>";
							IsCommit=false;
						}
					
						MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
						aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
						aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
						aLine1.setC_BPartner_ID(invoice.getC_BPartner_ID());
						aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
						aLine1.setDateTrx(DateTrx);							
						aLine1.setAmount(alloc_amt);
						aLine1.setWriteOffAmt(writeOffAmt);
						aLine1.setOverUnderAmt(overUnderAmt1);
					
						
						if(!aLine1.save()){
							info=info+"\n<font color=red size=3>Error :Allocation Line not saved for TDS Deduction : "+invoice.getDocumentNo()+"</font>";
							IsCommit=false;
						}
					}
					if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
						String docstatus=alloc.completeIt();
						if(docstatus.equals(alloc.DOCSTATUS_Completed)){
							alloc.setDocStatus(docstatus);
							if(!alloc.save()){
								info=info+"Allocation header not saved";
								IsCommit=false;
							}
							else{
								/*
								if(type.equals("VAT"))
									billMr.setallocatedVAT_Amt(alloc_amt);
								else if(type.equals("TAX"))
									billMr.setallocatedTax_Amt(alloc_amt);
								else if(type.equals("Other"))
									billMr.setallocatedOther_Amt(alloc_amt);
								else if(type.equals("Security Deposit"))
									billMr.setallocatedSD_Amt(alloc_amt);
								*/
								if(!billMr.save()){
									info=info+"\n<font color=red size=3>Error :Bill MR not updated.</font>";
									IsCommit=false;
								}
							}
						}
						else{
							info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
							IsCommit=false;
						}
					}
				}						
			}
		}
		
		return IsCommit;
	}

	private int getInv_DocType() {
		int C_DocType_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		try {
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='APC' and isActive='Y' and AD_Client_ID="
					+ AD_Client_ID;

			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {
				C_DocType_ID = rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		} catch (SQLException e1) {
			log.log(Level.SEVERE, "", e1);
		}

		return C_DocType_ID;
	}
//Rifat end
	
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; 
	//private final String URL = "jdbc:postgresql://172.16.253.240:5433/sms"; 
	public int sendConfirmationSMS(int bpID,BigDecimal actualPayAmt,String checkNo,Timestamp DateAcct) throws SQLException{
		
		String mobile_number=" ";
		String type="TRS";
		BigDecimal getTotal=actualPayAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
		Timestamp dateTrx =Env.getContextAsDate(Env.getCtx(), "#Date");
		DateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");
		String  dd1=dateFormat.format(DateAcct);
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
		String poNo="";
		if(billCheck.getC_Order_ID() > 0){
			MOrder ordr=new MOrder(Env.getCtx(),billCheck.getC_Order_ID(),null);
			poNo=ordr.getDocumentNo();
		}
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		StringBuffer sql1 = new StringBuffer("");
		sql1 = new StringBuffer("");
		sql1.append("SELECT bpl.Phone " +
		" FROM " +
		" C_BPartner_Location bpl " +
		" WHERE bpl.C_BPartner_ID=" +bpID+
		" AND bpl.IsActive='Y' AND bpl.Phone IS NOT NULL AND bpl.Phone LIKE '+8801%' AND char_length(bpl.Phone) = 14 " +
		" AND bpl.AD_Client_ID = "+AD_Client_ID+" order by C_BPartner_Location_ID desc");
		
		try
		{
			pstmt = DB.prepareStatement(sql1.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next ())
			{
				mobile_number = rs.getString(1);
			}
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		if(mobile_number.length()!=14){
			return 0;
		}
		
		//========== To get Challan No
		
		String challan="";
		BigDecimal inv_amt=Env.ZERO;
		
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		
		StringBuffer sql2 = new StringBuffer("");
		sql2 = new StringBuffer("");
		sql2.append("Select case when M_InOut_ID > 0 then documentno else '' end as challan,paymentAmt "
				+ " from T_Bill_MR bmr where T_Bill_Checking_ID = " + T_Bill_Checking_ID
				);
		
		try
		{
			pstmt1 = DB.prepareStatement(sql2.toString(), null);
			rs1 = pstmt1.executeQuery();
			while (rs1.next ())
			{
				String challan_no=rs1.getString(1);
				BigDecimal amt=rs1.getBigDecimal(2);
				inv_amt=inv_amt.add(amt);
				if(!challan_no.equals("")) {
					if(challan.equals(""))
						challan=", Challan# "+challan_no;
					else
						challan=","+challan_no;
				}
			}
		}
		catch (Exception e)	{
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		finally {
			DB.close(rs1, pstmt1);
			rs1= null;
			pstmt1 = null;
		}
		//=======End
		
		String po_info="";
		String tax_info="";
		String vat_info="";
		String other_info="";
		String advance_info="";	
		String inv_info="";
		String total_info="";
		
		try {
			if(!poNo.equals("")) po_info=", PO# "+poNo;
			if(billCheck.getDeductedTaxAmount().compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=billCheck.getDeductedTaxAmount().setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=billCheck.getDeductedTaxAmount().subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(billCheck.getDeductedTaxAmount().setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(billCheck.getDeductedTaxAmount().setScale(2,BigDecimal.ROUND_HALF_UP));
				}						
				tax_info=", Deduction AIT "+ amt;
			}
			if(billCheck.getDeductedVatamnt().compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=billCheck.getDeductedVatamnt().setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=billCheck.getDeductedVatamnt().subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(billCheck.getDeductedVatamnt().setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(billCheck.getDeductedVatamnt().setScale(2,BigDecimal.ROUND_HALF_UP));
				}						
				vat_info=", VAT "+amt;
			}
			if(billCheck.getDeductedAdvancedamount().compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=billCheck.getDeductedAdvancedamount().setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=billCheck.getDeductedAdvancedamount().subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(billCheck.getDeductedAdvancedamount().setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(billCheck.getDeductedAdvancedamount().setScale(2,BigDecimal.ROUND_HALF_UP));
				}
				advance_info=", Advance "+ amt;
			}
			if(billCheck.getPurchase_Amt().compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=billCheck.getPurchase_Amt().setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=billCheck.getPurchase_Amt().subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(billCheck.getPurchase_Amt().setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(billCheck.getPurchase_Amt().setScale(2,BigDecimal.ROUND_HALF_UP));
				}
				other_info=", Other "+ amt;
			}
			if(inv_amt.compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=inv_amt.setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=inv_amt.subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(inv_amt.setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(inv_amt.setScale(2,BigDecimal.ROUND_HALF_UP));
				}
				inv_info=", Invoice BDT "+ amt;
			}
			
			
			if(getTotal.compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=getTotal.setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=getTotal.subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(getTotal.setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(getTotal.setScale(2,BigDecimal.ROUND_HALF_UP));
				}
				total_info= amt;
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}


		//String sms_text= "Your Cheque is ready. Total Amount : " +getTotal;
		/*String sms_text= "PO NO : " +poNo+ ", Bill No : " + billCheck.getBill_Number()
		+ " , Cheque No : " + checkNo + ", Amount " + getTotal + ", Date " +dateFormat.format(DateAcct)
		+" . Please collect cheque on next working day.";*/		
		
		String sms_text= "Cheque# "+checkNo+", BDT "+ total_info +" on "+ dateFormat.format(DateAcct)
		+", Ref: Bill# "+billCheck.getBill_Number()
		+po_info
		+challan
		+inv_info
		+tax_info
		+vat_info
		+advance_info
		+other_info
		+". Please collect cheque on next working day.";
		
		System.out.println("========SMS  : "+sms_text);
		  
		int table_ID=-1;
		int totalInsertno=-1;
		java.sql.Connection conn = null;
		java.sql.Statement st = null;
		java.sql.Connection myRemote = null;
		
		try
		{
			java.sql.Statement stmt = null;
			java.sql.ResultSet rset = null;
			
			myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere");
			
			if(myRemote != null) {
				try {
					String sql = "SELECT nextval('outbox_id_seq')";					
					stmt = myRemote.createStatement();
					rset = stmt.executeQuery(sql);
					while(rset.next())
					{
						table_ID = rset.getInt(1);	
					}
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql1.toString(), e);
				}
				finally {
					DB.close(rset,stmt);
					rset = null;
					stmt = null;
				}
				
			}
			
			stmt=null;
			rset=null;
			if(myRemote != null) {
				st = myRemote.createStatement();
				String sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\") " +
						"VALUES ("+table_ID+",'"+mobile_number+"','"+sms_text+"',TO_DATE('"+dateTrx+"','YYYY-MM-DD'),'"+type+"')";
				if(st != null)
					totalInsertno = st.executeUpdate(sql); 
			}
		}
		catch (Exception e) {
			// TODO: handle exception
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		
		return totalInsertno;
	}
		

}
