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

public class WMultipleBillPayment extends BillRcvByTreasury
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

	private ArrayList m_cashselectionList = new ArrayList();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = "WBillRcvByTreasury";
	String trxName1 = "WBillPaymentAndAllocationReportPrint";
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

	private Label billSubmitDateLabel = new Label("Receive Date");
	private WDateEditor billSubmitDateField = new WDateEditor();

	private Label expectedDateLabel = new Label("Day");
	private WNumberEditor expectedDateField = new WNumberEditor();

	private Label OrgLabel = new Label("Organization");

	private Label bankLabel = new Label("Bank Account");
	private Listbox bankField = new Listbox();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerSearch = null;

	private Label billNoHeaderLabel = new Label("Bill No");
	private Textbox billNoHeaderField = new Textbox();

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
	
	private Label cashBookLabel = new Label("Cash Book");
	private Listbox cashBookField = new Listbox();
	
	private Label totalPayAmtLabel = new Label("Total Pay Amount");
	private Label totalPayAmtField = new Label();
	
	private Label totalBillQtyLabel = new Label("Total Bill Quantity");
	private Label totalBillQtyField = new Label();

	// ============================ Header Part Bill Submission
	// Info============================

//	private Label partialAllocationLabel = new Label("Partial Allocation");
//	private Checkbox cashSelectionField = new Checkbox();

	// ============================ Header Part Challan
	// Info============================
	// added by Mahadi start============================
	int Org_ID = 0;
	int C_BPartner_ID = 0;
	int C_Bank_Account_ID = 0;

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

	// =================================================================================Constructor

	public WMultipleBillPayment() {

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
		// Date set to Login Date
		billSubmitDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// Added by Mahadi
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
		assignedByField.setStyle("font-weight:bold");

		row1.appendCellChild(billSubmitDateLabel.rightAlign(), 2);
		row1.appendCellChild(billSubmitDateField.getComponent(),1);
		billSubmitDateField.setReadWrite(false);

		// ==================added by Mahadi start
		row1.appendCellChild(OrgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(),3);
		// ================================trxDate
		row1.appendCellChild(trxDateLabel.rightAlign(), 2);
		row1.appendCellChild(trxDateField.getComponent(), 1);
		trxDateField.setReadWrite(false);
		row1 = rows.newRow();// --------------------------------------------------New Row

		row1.appendCellChild(bpartnerLabel.rightAlign(), 2);
		row1.appendCellChild(bpartnerSearch.getComponent(), 4);
		// expectedPayDateField.setReadWrite(false);
		bpartnerSearch.setVisible(true);

		row1.appendCellChild(billNoHeaderLabel.rightAlign(), 1);
		row1.appendCellChild(billNoHeaderField, 2);
		billNoHeaderField.addEventListener(Events.ON_CHANGE, this);
		billNoHeaderField.addEventListener(Events.ON_OK, this);
		billNoHeaderField.setStyle("width:98%");
		
		row1.appendCellChild(checkNoLabel.rightAlign(), 1);
		row1.appendCellChild(checkNoField, 2);
		checkNoField.setStyle("width:98%");

		// ================================DepositeDate
		row1.appendCellChild(depositDateLabel.rightAlign(), 1);
		row1.appendCellChild(depositDateField.getComponent(), 2);

		row1 = rows.newRow();

		// end
		row1.appendCellChild(payToLabel.rightAlign(), 1);
		row1.appendCellChild(payToField, 3);
		payToField.setWidth("98%");

		row1.appendCellChild(moneyReceiptLabel.rightAlign(),2);
		row1.appendCellChild(moneyReceiptField, 2);
		moneyReceiptField.setWidth("98%");
		
		row1.appendCellChild(bdepositNoLabel.rightAlign(),2);
		row1.appendCellChild(bdepositNoField, 2);
		bdepositNoField.setWidth("98%");

		row1.appendCellChild(accPayLabel.rightAlign(),2);
		row1.appendCellChild(accPayField,1);
		accPayField.setSelected(true);

		row1 = rows.newRow();

		// ===========================================================================bank
		bankLabel.setValue("Bank Name");
		row1.appendCellChild(bankLabel.rightAlign(), 1);
		// row1.appendCellChild(bankField.rightAlign(), 2);
		bankField.setRows(1);
		bankField.setMold("select");
		if (Org_ID > 1) {
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(Org_ID);

			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++) {
				bankField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			}
		}
		row1.appendCellChild(bankField,4);
		bankField.addActionListener(this);
		bankField.setStyle("width:98%");
		bankField.setEnabled(true);
		
		
		
		cashBookLabel.setValue("Cash Book");
		row1.appendCellChild(cashBookLabel.rightAlign(), 1);
		cashBookField.setRows(1);
		cashBookField.setMold("select");
		cashBookField.removeAllItems();
		if (Org_ID > 1) {
			KeyNamePair[] bankAccFieldKeyNamePair = getCashBook(Org_ID);

			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++) {
				cashBookField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);

			}
		}
		row1.appendCellChild(cashBookField , 3);
		cashBookField.addActionListener(this);
		cashBookField.setStyle("width:98%");
		cashBookField.setEnabled(true);
		
		//row1 = rows.newRow();
		row1.appendCellChild(totalPayAmtLabel.rightAlign(), 2);
		row1.appendCellChild(totalPayAmtField, 1);
		//totalPayAmtField.setValue(assignedBy);
		
		row1.appendCellChild(totalBillQtyLabel.rightAlign(), 2);
		row1.appendCellChild(totalBillQtyField, 1);
		
		
		// ===========================================================================bank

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

		// ================== end

		// row1.appendChild(expectedDateLabel.rightAlign());
		// row1.appendChild(expectedDateField.getComponent());
		// expectedDateField.setValue(new BigDecimal("12"));
		// expectedDateField.addValueChangeListener(this);
		// expectedDateLabel.setTooltip("Day To Calculate Expected Payment Date from
		// Assign Date for displaying Bill List");

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		form.getChildren().clear();
		m_selectionList.clear();
		m_selectionList1.clear();
		m_buttonGroups.clear();
		m_cashselectionList.clear();
		m_cashselectionList.clear();
		invList.clear();

		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);

		// grpbillInfo.setStyle("height:14%; width:98%; position:absolute;
		// background:#FAF0E6; overflow:auto");
		// this.appendChild(grpbillInfo);

		// grpIssuePanel.setStyle("height:7%; width:98%; position:absolute;
		// top:30%;background:#F0FFF0 ;overflow:auto"); // #FFEFD5 #F5FFFA
		// this.appendChild(grpIssuePanel);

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
		// ===================================================Bank
				if (source == bankField) {

					ListItem listItembankAcc = bankField.getSelectedItem();
					Object bankFieldvalue = null;
					KeyNamePair bankFieldvalueKeyNamePair = null;
					C_Bank_Account_ID = 0;

					if (listItembankAcc != null) {
						bankFieldvalueKeyNamePair = (KeyNamePair) listItembankAcc.getValue();
						bankFieldvalue = bankFieldvalueKeyNamePair.getKey();
						C_Bank_Account_ID = Integer.valueOf(bankFieldvalue + "").intValue();
					}

					addReceiveLines();

//					bill_List = getBillToBeAssigned();
//					for (int i = 0; i < bill_List.size(); i++) {
//						int billCheck_ID = (Integer) bill_List.get(i);
//						addDisplay(i + 1, billCheck_ID);
//					}

				}
				else if (source == cashBookField)
				{
					ListItem listItemcashBook = cashBookField.getSelectedItem();
					Object cashBookFieldvalue =null;
					KeyNamePair cashBookFieldvalueKeyNamePair = null;
					C_CashBook_ID=0;

					if (listItemcashBook != null)
					{
						cashBookFieldvalueKeyNamePair = (KeyNamePair)listItemcashBook.getValue();
						cashBookFieldvalue= cashBookFieldvalueKeyNamePair.getKey();
						C_CashBook_ID=Integer.valueOf( cashBookFieldvalue+"").intValue();
					}			
				}
				// ===================================================BillNo
				if (source == billNoHeaderField) {
					bill_no = billNoHeaderField.getValue();
					addReceiveLines();
				}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
			ltdOrgID_List.clear();
			BankID_List.clear();
			BPartnerID_List.clear();
			Amount_List.clear();
			// SelectBillListID.clear();

		} else if (source instanceof Checkbox || source instanceof Radio) {
			/** added by priyanka **/
			int payableamt = 0;
			int billqty = 0;
			for (int i = 0; i < m_selectionList.size(); i++) {
				int billCheck_ID = (Integer) bill_List.get(i);
				MBillChecking bill = new MBillChecking(Env.getCtx(), billCheck_ID, null);
				//For Showing Total Pay Amount
				if (isSelectionSelected(m_selectionList1.get(i))) {
					payableamt += bill.getnet_payable().intValue();
					billqty += 1;
				}
				if (bill.gettreasuryAssignTo_ID() > 0) {
					continue;
				}
				
				if (isSelectionSelected(m_selectionList.get(i))) {
					Listbox bankAccField = (Listbox) bankAccList.get(i);
					bankAccField.setEnabled(false);
				} else {
					Listbox bankAccField = (Listbox) bankAccList.get(i);

					bankAccField.setEnabled(true);
				}
				
			}
			//For Showing Total Pay Amount
			totalPayAmtField.setValue(String.valueOf(payableamt));
			
			//For Showing Total Bill Quantity
			totalBillQtyField.setValue(String.valueOf(billqty));

		}
		

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			//if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				//createMainPanel();
				// enableOK();
			//////////////}
		}

		
//		else {
//			bill_no = "";
//			addReceiveLines();
//		}
		// end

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

		rcvProductColRow = rcvProductRows.newRow();

		rcvProductColRow.setStyle("background:#F5F5F5"); // #F5F5F5

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("PO Org");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 3);

		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("PO No");
		t.setStyle("font-weight:bold");
		// rcvProductColRow.appendChild(t);

		t = new Label("Ltd. Org");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Bank Account");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Bill No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Bill Submit Date");
		t.setStyle("font-weight:bold");
		// rcvProductColRow.appendChild(t);

		t = new Label("Expected Payment Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Bill Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Deduction Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		t = new Label("Actual Pay Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

//		t = new Label("Create Payment");
//		t.setStyle("font-weight:bold");
//		rcvProductColRow.appendCellChild(t,1);
//		
//
//		t = new Label("Reject");
//		t.setStyle("font-weight:bold");
//		rcvProductColRow.appendCellChild(t,1);

		t = new Label("Already Paid");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Payment DocumentNo");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t, 2);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:98%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "Bill To Be Assigned";

		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);

		bill_List = getBillToBeAssigned();
		for (int i = 0; i < bill_List.size(); i++) {
			int billCheck_ID = (Integer) bill_List.get(i);
			addDisplay(i + 1, billCheck_ID);
		}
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
					+ " and ( case when bill_payment_type='Bank/Cheque' then "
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

		Checkbox cb1 = new Checkbox();
		cb1.setSelected(false);
		cb1.setEnabled(true);
		cb1.addActionListener(this);
		m_selectionList1.add(cb1);
		rcvProductColRow.appendCellChild(cb1, 1);

		Label slnlabel = new Label("" + slno);
		slnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(slnlabel, 1);

		MBillChecking bill = new MBillChecking(Env.getCtx(), billCheck_ID, null);
		MOrder ordr = new MOrder(Env.getCtx(), bill.getC_Order_ID(), null);
		MOrg org = new MOrg(Env.getCtx(), bill.getAD_Org_ID(), null);

		Label porglabel = new Label(org.getName());
		porglabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(porglabel, 3);

		MBPartner bp = new MBPartner(Env.getCtx(), bill.getC_BPartner_ID(), null);
		Label bplabel = new Label(bp.getValue() + "-" + bp.getName());
		bplabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bplabel,3);

		Label polabel = new Label(ordr.getDocumentNo());
		polabel.setStyle("font-size: 13px");
		// rcvProductColRow.appendChild(polabel);

		int ltdOrg_ID = getTrxOrg(billCheck_ID);

		if (ltdOrg_ID == 0)
			ltdOrg_ID = bill.getAD_Org_ID();
		MOrg lorg = new MOrg(Env.getCtx(), ltdOrg_ID, null);

		Label lorglabel = new Label(lorg.getName());
		lorglabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(lorglabel,3);

		int bankAcc_ID = bill.getC_BankAccount_ID();
		MBankAccount bnc = new MBankAccount(Env.getCtx(), bankAcc_ID, null);
		MBank bnk = new MBank(Env.getCtx(), bnc.getC_Bank_ID(), null);
		bankAccList.add(bankAcc_ID);
		Label bnclabel = new Label(bnk.getName() + "-" + bnc.getAccountNo());
		bnclabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bnclabel,3);

		String billType = "";
		if (bill.getbillType() != null && !bill.getbillType().equals("")) {
			if (bill.getbillType().contains(" ")) {
				String splitpart[] = bill.getbillType().split(" ");
				billType = " [" + splitpart[0] + "]";
			}
		}

		Label billNolabel = new Label(bill.getBill_Number() + billType);
		billNolabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billNolabel,2);

		Label billSubmitDatelabel = new Label("" + bill.getB_Submit_date());
		billSubmitDatelabel.setStyle("font-size: 13px");
		// rcvProductColRow.appendChild(billSubmitDatelabel);

		Timestamp ed=bill.getE_Payment_date();
		String edt=ed.toString();
		
		if(edt.contains(" "))
			edt=edt.split(" ")[0];
		
		Label expectedPayDatelabel = new Label("" +edt);
		expectedPayDatelabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(expectedPayDatelabel,2);

		Label billAmtlabel = new Label("" + bill.getAmount());
		billAmtlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billAmtlabel,2);

		BigDecimal deductionAmt = bill.getDeductedAdvancedamount().add(bill.getDeductedTaxAmount())
				.add(bill.getDeductedVatamnt()).add(bill.getPurchase_Amt()); // ===.add(bill.getsDeductedTaxAmount())
		Label billDeductionlabel = new Label("" + deductionAmt);
		billDeductionlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billDeductionlabel,2);

		if (bill.isAdvancePayment()) {
			Label actualBilllabel = new Label("" + bill.getnet_payable());
			actualBilllabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(actualBilllabel,2);
		} else {
			Label actualBilllabel = new Label("" + bill.getnet_payable()); // ================02-07-2019 after live
																			// getActualBillAmount(billCheck_ID)
			actualBilllabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(actualBilllabel,2);
		}

//		Button createPaymentButton=new Button("Create Payment");
//		rcvProductColRow.appendCellChild(createPaymentButton,1);
//		String tooltiptext="Press this button to Create Payment of this Bill.";
//		createPaymentButton.setTooltiptext(tooltiptext);
//		createPaymentButton.addActionListener(this);
//		createPaymentButton.setWidth("40px");
//		createPaymentButton.setStyle("font-weight:bold;color:blue");;
		// button_List.add(createPaymentButton);

//		Button rejectButton=new Button("Reject");
//		rcvProductColRow.appendChild(rejectButton);
//		String tooltiptext1="Press this button to reject this Bill.";
//		rejectButton.setTooltiptext(tooltiptext1);
//		rejectButton.addActionListener(this);
//		rejectButton.setWidth("70px");
//		rejectButton.setStyle("font-weight:bold;color:blue");;
//		rejectbutton_List.add(rejectButton);

		/** Added By priyanka **/

		// ===============Added on 2019-10-05 by Shusmita
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(false);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		rcvProductColRow.appendCellChild(cb, 1);

		Textbox payDocBox = new Textbox();
		payDocBox.setEnabled(true);
		payDocBox.addEventListener(Events.ON_CHANGE, this);
		// m_PaymentList.add(payDocBox);
		rcvProductColRow.appendCellChild(payDocBox,2);
		payDocBox.setWidth("98%");

//		if(bill.isAdvancePayment() && bill.getC_Order_ID() > 0){
//			int poInv_ID=getPOInv(bill.getC_Order_ID());
//			if(poInv_ID > 0){
//				cb.setEnabled(true);
//			}
//		}
		// ===============End by Shusmita on 2019-10-05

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
		try {

			if (bill_List == null || bill_List.size() <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "No Data To Save.");
				return;
			}
			Boolean isSelected = false;
			for (int i = 0; i < m_selectionList1.size(); i++) {
				if (isSelectionSelected(m_selectionList1.get(i))) {
					isSelected = true;

					int billCheck_ID = (Integer) bill_List.get(i);
					MBillChecking bill = new MBillChecking(Env.getCtx(), billCheck_ID, null);
					SelectBillListID.add(billCheck_ID);
					
					if (bankAccList.get(i) != null) {
						// BankID_List.add(bankAccList.get(i));
						BankID_List.add(bill.getC_BankAccount_ID());
					}
					
					if (bill.IsCash()) {
						
						IsCashCheck = true;
					}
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
					
					if (bill.isAdvancePayment()) {
						IsAdvanceCheck = true;
					}

					BPartnerID_List.add(bill.getC_BPartner_ID());
					int ltdOrg_ID = getTrxOrg(billCheck_ID);

					if (ltdOrg_ID == 0)
						ltdOrg_ID = bill.getAD_Org_ID();
					ltdOrgID_List.add(ltdOrg_ID);

					Amount_List.add(bill.getnet_payable());

					if (bill.isAdvancePayment())
						AdvancePaymentCheck_List.add(0);
					else
						AdvancePaymentCheck_List.add(1);
					String msg = null;
					if(!bill.IsCash())
					{
						msg = "This Will Create Bank Payment. ";
					}
					else
					{
						msg = "This Will Create Cash Payment. ";
						if(C_CashBook_ID <= 0  )
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "No Cash Book Found Of This Organization.");
							isEntered = false;
							return;
						}
						
					}

				}
			}
			totalActualAmount = Env.ZERO;
			for (int i = 0; i < Amount_List.size(); i++) {
				BigDecimal billAmt = (BigDecimal) Amount_List.get(i);
				totalActualAmount = totalActualAmount.add(billAmt);

			}

			if (SelectBillListID.size() == 1) {
				billid = SelectBillListID.get(0).toString();
			} else {
				for (int i = 0; i < SelectBillListID.size(); i++) {
					billid = billid + SelectBillListID.get(i);
					if (SelectBillListID.size() != i + 1) {
						billid = billid + ',';
					}
				}
			}

			getBillInvoice();		
			if (AdvancePaymentCheck_List.size() == 1)
				AdvancePaymentCheck = (Integer) AdvancePaymentCheck_List.get(0);
			for (int i = 1; i < AdvancePaymentCheck_List.size(); i++) {
				if (!AdvancePaymentCheck_List.get(0).equals(AdvancePaymentCheck_List.get(i))) {
					FDialog.error(m_WindowNo, form, "Error", "Payment Type must be same.");
					return;
				} else
					AdvancePaymentCheck = (Integer) AdvancePaymentCheck_List.get(0);
			}
			if (IsCashCheck) {
				if (SelectBillListID.size() > 1) {
					FDialog.error(m_WindowNo, form, "Error","Multiple Payment not applicable for Cash Payment");
					cashStatus = false;
					IsCashCheck = false;
					return;
				}
				cashStatus = true;
			}

			if (ltdOrgID_List.size() == 1)
				ltdOrgID = (Integer) ltdOrgID_List.get(0);
			for (int i = 1; i < ltdOrgID_List.size(); i++) {
				if (!ltdOrgID_List.get(0).equals(ltdOrgID_List.get(i))) {
					FDialog.error(m_WindowNo, form, "Error", "Parent organization must be same.");
					return;
				} else
					ltdOrgID = (Integer) ltdOrgID_List.get(0);
			}

			if (BankID_List.size() == 1)
				BankID = (Integer) BankID_List.get(0);
			for (int i = 1; i < BankID_List.size(); i++) {
				if (!BankID_List.get(0).equals(BankID_List.get(i))) {
					FDialog.error(m_WindowNo, form, "Error", "Bank account must be same.");
					return;
				} else
					BankID = (Integer) BankID_List.get(0);
			}

			if (BPartnerID_List.size() == 1)
				BPartnerID = (Integer) BPartnerID_List.get(0);
			for (int i = 1; i < BPartnerID_List.size(); i++) {
				if (!BPartnerID_List.get(0).equals(BPartnerID_List.get(i))) {
					FDialog.error(m_WindowNo, form, "Error", "Business Partner must be same.");
					return;
				} else
					BPartnerID = (Integer) BPartnerID_List.get(0);
			}

			if (!isSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No Bill is selected to be received.");
				return;
			}

			if (totalActualAmount.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Payment amount must be greater than zero.");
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
			if (IsCashCheck) {
				if (SelectBillListID.size() > 1) {
					FDialog.error(m_WindowNo, form, "Error","Multiple Payment not applicable for Cash Payment");
					cashStatus = false;
					IsCashCheck = false;
					return;
				}
				cashStatus = true;
			}
			//====Added by Shusmita on 2022-02-16
			else {
				if(checkNoField.getValue() == null || checkNoField.getValue().equals("")){
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Check No.");
					isEntered = false;
					return;
				}
			}

			BigDecimal totalUnAllocatedAmt=Env.ZERO; 
			
			for(int i=0;i<invList.size();i++){
				Vector line=(Vector)invList.get(i);
				int invID=(Integer)line.get(0);

				BigDecimal payamt=(BigDecimal)line.get(1);
				MInvoice inv=new MInvoice(Env.getCtx(),invID,null);

				BigDecimal totalPayAmt=payamt; //.add(writeOffAmt);
				
				BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				totalUnAllocatedAmt=(totalUnAllocatedAmt.add(ununallocatedAmt));
			}
			
           if(!IsAdvanceCheck) {
				if(totalUnAllocatedAmt.compareTo(totalActualAmount)<0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Payment amount can not be greater than total unallocated amount of all Invoices added in selected bills.");
					isEntered = false;
					return;
				}	
			}
			
			//===End by Shusmita
			
			if (IsAdvanceCheck) {
				if (SelectBillListID.size() > 1) {
					FDialog.error(m_WindowNo, form, "Error",
							"Multiple Payment not applicable for Advance Payment");
					IsAdvanceCheck = false;
					return;
				}
			}
			
			
//			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
//
//			if(AD_Client_ID > 1000000){ //======For kazi Farm 1000000
//				if(depositDateField.getValue() == null){
//					FDialog.error(m_WindowNo, form, "FillMandatory", "Deposit Date is mandatory for KFIL and KML.");
//					isEntered = false;
//					return;
//				}
//				if(AD_Client_ID == 1000001 && C_Activity_ID == 0){
//					FDialog.error(m_WindowNo, form, "FillMandatory", "Activity is mandatory for KFIL.");
//					isEntered = false;
//					return;
//				}
//			}

			try {
				FDialog.ask(m_WindowNo, form, "", "Do You Want To Save ?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							try {
								//cmd_save();
							//	reset_window();
								if (cashStatus == false) {
									cmd_save();
									reset_window();
								} else {
									makeCashPayment();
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
//			boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Save?");
//			if (ask) 
//			{
//				cmd_save();
//			} 

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
		}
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
//		System.out.println(SelectBillListID);																	
// "#Date");//(Timestamp)billSubmitDateField.getValue();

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

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				// =================================Added from Payment
				boolean IsReceipt = false;
				String paymentDocNo_str = "";

				String desc = billNoHeaderField.getValue() + "|" + descField.getValue();
				Timestamp DateAcct = (Timestamp) trxDateField.getValue();

				String payTo = "";

				if (payToField.getValue() != null)
					payTo = payToField.getValue();

				String accPay = "N";
				if (accPayField.isChecked())
					accPay = "Y";
//				System.out.println(ltdOrgID);
//				System.out.println(BPartnerID);
//				System.out.println(BankID);
//				System.out.println(AdvancePaymentCheck);

				MPaymentExt pay = new MPaymentExt(Env.getCtx(), 0, get_TrxName());
				pay.setAD_Org_ID(ltdOrgID);
				pay.setIsReceipt(IsReceipt);
				pay.setC_BPartner_ID(BPartnerID);
				pay.setDocStatus(pay.DOCSTATUS_Drafted);
				pay.setDocAction(pay.DOCACTION_Complete);
				pay.setDateAcct(DateAcct);
				pay.setDateTrx(DateAcct);
//				if(C_Activity_ID > 0)
//					pay.setC_Activity_ID(C_Activity_ID); 
				pay.setC_BankAccount_ID(BankID);
				pay.setAD_OrgTrx_ID(ltdOrgID);
				pay.setDescription(desc);
				pay.setC_Currency_ID(322); // BDT
				pay.setPayAmt(totalActualAmount);
				pay.setR_PnRef_DC(accPay + "-" + payTo);

				if (checkNoField.getValue() != null && !checkNoField.getValue().equals("")) {
					pay.setCheckNo(checkNoField.getValue());
					pay.setDocumentNo(checkNoField.getValue());
				}

				if (moneyReceiptField.getValue() != null && !moneyReceiptField.getValue().equals("")) {
					pay.setmrnumber(moneyReceiptField.getValue());
				}
				if (bdepositNoField.getValue() != null && !bdepositNoField.getValue().equals("")) {
					pay.setA_Name(bdepositNoField.getValue());
				}
				if (depositDateField.getValue() != null) {
					Timestamp datedeposit = (Timestamp) depositDateField.getValue();
					pay.setdatedeposit(datedeposit);
				}
//				for (int i = 0; i < Select_bill_List.size(); i++) {
//					MBillChecking bill=new MBillChecking(Env.getCtx(),(Integer) Select_bill_List.get(i),get_TrxName());
//					if(bill.isAdvancePayment() && bill.getC_Order_ID() > 0){
//						pay.setC_Order_ID(bill.getC_Order_ID()); 
//					}
//				}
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
				
				//====added by ayesha @10Sept2024@Query for Advance Payment of Office Rent@
				int selectedT_Bill_Checking_ID= (Integer) SelectBillListID.get(0);
				MBillChecking bill=new MBillChecking(Env.getCtx(),selectedT_Bill_Checking_ID,get_TrxName());
				if(bill.isAdvancePayment()) {											
					pay.setC_Order_ID(bill.getC_Order_ID());
					
					//===Added by Shusmita on 2024-09-23 for advance payment with charge
					pay.setisAdvancePayment("Y");
					pay.setadvCharge_ID(bill.getadvPay_Charge_ID());
					//==End on 2024-09-23
				}
				//end
				
				boolean isSaveSO = pay.save();
				paymentId = pay.get_ID();

				if (!isSaveSO) {
					iscommit = false;
					info = info + "\n<font color=red size=3>Error : Payment not saved.<font>";
				}
				{
					String sms = "";
					paymentId = pay.get_ID();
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

				}

				boolean isProcessed = false;
				BigDecimal paidAmt = totalActualAmount;
				if (iscommit != false) {
					isProcessed = pay.processIt(pay.DOCACTION_Complete);
					if (isProcessed && iscommit != false) {
						pay.setDocStatus("CO");
						boolean isInvSave = pay.save();
						if (isInvSave != false) {
							/**
							 * Rifat added For TDS 
							 */
							for (int i=0; i<invList.size()&&paidAmt.compareTo(Env.ZERO)>0&& (iscommit == true) ; i++)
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
							for (int i = 0; i < invList.size() && paidAmt.compareTo(Env.ZERO) > 0&& (iscommit == true); i++) {
								Vector line = (Vector) invList.get(i);
								int invID = (Integer) line.get(0);
								// WNumberEditor payAmt = (WNumberEditor) line.get(1);
								BigDecimal payAmt=(BigDecimal)line.get(1);
								//BigDecimal payAmt = new BigDecimal((Integer) line.get(1));
								// WNumberEditor writeAmt=(WNumberEditor)line.get(2);
								// WNumberEditor overUnderPayment=(WNumberEditor)line.get(3);
								MInvoice inv = new MInvoice(Env.getCtx(), invID, get_TrxName());

								BigDecimal unallocatedAmt = inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

								BigDecimal payamt = payAmt;
								BigDecimal writeOffAmt = Env.ZERO; // (BigDecimal)writeAmt.getValue();
								// BigDecimal overUnderAmt=(BigDecimal)overUnderPayment.getValue();\
								/**
								 * Rifat added For TDS 
								 */
								BigDecimal TDSAmt=(BigDecimal)line.get(2); //new BigDecimal((Integer) line.get(2));
								payamt=payamt.subtract(TDSAmt);

								//rifat END
								
								//====added on 2023-03-19 to Subtract VDS amount 
								int X_T_Bill_MR_ID=(Integer)line.get(3);
								X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
								payamt=payamt.subtract(blmr.getVDS_Amt());
								//===End
								
								// ==================Added on 28-08-2019 by Shusmita====
								if (payamt.compareTo(Env.ZERO) <= 0) {
									continue;
								}

								// ===========added on 2019-09-24
								if (payamt.compareTo(unallocatedAmt) > 0)
									payamt = unallocatedAmt;

								// ==================End by Shusmita

								// ==================Added on 10-07-2019 ==========
								if (payamt.compareTo(paidAmt) >= 0) {
									payamt = paidAmt;
									paidAmt = Env.ZERO;
								} else {
									paidAmt = paidAmt.subtract(payamt);
								}
								// ============End

								BigDecimal overUnderAmt = unallocatedAmt.subtract(payamt);

								// =========Newly added on 02-07-2019 after going live

								if ((overUnderAmt.abs()).compareTo(Env.ONE) < 0) {
									writeOffAmt = overUnderAmt;
									overUnderAmt = Env.ZERO;
								}
								// =========End added on 02-07-2019 after going live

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
									aLine.setC_Payment_ID(pay.getC_Payment_ID());
//									System.out.println(payamt.negate());
//									System.out.println(payAmt.negate());
									aLine.setAmount(payamt.negate());
									aLine.setWriteOffAmt(writeOffAmt.negate());
									aLine.setOverUnderAmt(overUnderAmt.negate());
									if (!aLine.save()) {
										info = info
												+ "\n<font color=red size=3>Error :Allocation Line not saved for inv : "
												+ inv.getDocumentNo() + "</font>";
										iscommit = false;
									}
								}

							}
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
				if (iscommit == true) {
					for (int i = 0; i < SelectBillListID.size(); i++) {
						X_T_Bill_Checking billCheck = new X_T_Bill_Checking(Env.getCtx(),
								(Integer) SelectBillListID.get(i), get_TrxName());
						billCheck.setisPaymentCreated(true);
						billCheck.setC_Payment_ID(pay.getC_Payment_ID());
						if (!billCheck.save()) {
							info = info + "\n<font color=red size=3>Error :Bill Checking not updated.</font>";
							iscommit = false;
						}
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
					// SessionManager.getAppDesktop().closeActiveWindow();
					// boolean ask1=FDialog1.print(m_WindowNo, this,"" ,info)
					// dispose();
					/*
					 * if(ask1) { try{
					 * printPayment(allocationHeader_ID,paymentID_str_All,paymentId);
					 * //printPaymentReceipt(); } catch(Exception e){ e.printStackTrace();
					 * FDialog.error(m_WindowNo, this, "Cheque can not be printed."); } }
					 */
					try {
						int allHDR_id = allocationHeader_ID;
						String paymentID_str = paymentID_str_All;

						FDialog.ask(m_WindowNo, form, "", "" + info, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {
										printPayment(allHDR_id, paymentID_str, paymentId);
										// printPaymentReceipt();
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
//					int sms_no = sendConfirmationSMS(C_BPartner_ID, totalActualAmount, checkNoField.getValue(),
//							DateAcct);
					int sms_no = 0;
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
				String desc = billNoHeaderField.getValue() + "|" + descField.getValue();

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
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			if (((String) name).equals("AD_Org_ID")) {
				Org_ID = 0;
			}
			if (((String) name).equals("C_BPartner_ID")) {
				C_BPartner_ID = 0;
			}
			// Org_ID = 0;
			AD_Org_ID = 0;
			// C_BPartner_ID = 0;
			C_CashBook_ID=0;
			cashBookField.removeAllItems();
			if (Org_ID > 1) {
				KeyNamePair[] cashFieldKeyNamePair = getCashBook(Org_ID);

				for (int i = 0; i < cashFieldKeyNamePair.length; i++) {
					cashBookField.appendItem(cashFieldKeyNamePair[i].getName(), cashFieldKeyNamePair[i]);

				}
			}
			addReceiveLines();
		} else {

			if (((String) name).equals("Number")) {
				addReceiveLines();
			}
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					Org_ID = Integer.parseInt(("" + value));
					addReceiveLines();
				} else {
					Org_ID = 0;
					addReceiveLines();
				}
				C_Bank_Account_ID=0;
				bankField.removeAllItems();
				KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(Org_ID);

				for (int i = 0; i < bankAccFieldKeyNamePair.length; i++) {
					bankField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
				}
				
				C_CashBook_ID=0;
				cashBookField.removeAllItems();
				if (Org_ID > 1) {
					KeyNamePair[] cashFieldKeyNamePair = getCashBook(Org_ID);

					for (int i = 0; i < cashFieldKeyNamePair.length; i++) {
						cashBookField.appendItem(cashFieldKeyNamePair[i].getName(), cashFieldKeyNamePair[i]);

					}
				}
			}
			if (((String) name).equals("C_BPartner_ID")) {
				if (value != "") {
					C_BPartner_ID = Integer.parseInt(("" + value));
					addReceiveLines();
//					bill_List = getBillToBeAssigned();
//					for (int i = 0; i < bill_List.size(); i++) {
//						int billCheck_ID = (Integer) bill_List.get(i);
//						addDisplay(i + 1, billCheck_ID);
//					}

				} else {
					C_BPartner_ID = 0;
					addReceiveLines();
				}

			}

		}

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	// Addd
	private Vector getBillInvoice() {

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
				+ "and bl.T_Bill_Checking_ID in (" + billid + ") ";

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
		billid = "";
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

	public boolean printPayment(int C_AlloocationHdr_ID, String C_Payment_ID, int payment_ID) {

		// X_T_Bill_Checking billCheck = new X_T_Bill_Checking(Env.getCtx(),
		// T_Bill_Checking_ID, null);

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		if (AdvancePaymentCheck == 0) {
			sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
					+ "WHERE Name='Cheque Print Format' ";
		} else {
			sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
					+ "WHERE Name='Cheque Print Format With Allocation' ";
		}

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
			if (AdvancePaymentCheck == 0) {
				para.setParameterName("C_Payment_ID");
				para.setP_Number(payment_ID);
				para.setInfo("C_Payment_ID");
			} else {
				para.setParameterName("C_AllocationHdr_ID");
				para.setP_Number(C_AlloocationHdr_ID);
				para.setInfo("C_AllocationHdr_ID");
			}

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
			trx1 = Trx.get(Trx.createTrxName(trxName1), true);
			ReportStarter pp = new ReportStarter();
			boolean isprint = pp.startProcess(Env.getCtx(), m_pi, trx1);
			if (isprint) {
				// try {
				String updateSql = "Update C_Payment set isprinted='Y' where C_Payment_ID in (" + C_Payment_ID + ")";
				int a = DB.executeUpdate(updateSql);
				// } catch (Exception e) {
				// e.printStackTrace();
				// }
			} else {
				// try {
				String updateSql = "Update C_Payment set R_PnRef_DC='' where C_Payment_ID=" + C_Payment_ID;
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

//	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms";

	// To Do

//	public int sendConfirmationSMS(int bpID, BigDecimal actualPayAmt, String checkNo, Timestamp DateAcct)
//			throws SQLException {
//
//		String mobile_number = " ";
//		String type = "TRS";
//		BigDecimal getTotal = actualPayAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
//		Timestamp dateTrx = Env.getContextAsDate(Env.getCtx(), "#Date");
//		DateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");
//		String dd1 = dateFormat.format(DateAcct);
//		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
//		//X_T_Bill_Checking billCheck = new X_T_Bill_Checking(Env.getCtx(), T_Bill_Checking_ID, null);
//		String poNo = "";
//		if (billCheck.getC_Order_ID() > 0) {
//			MOrder ordr = new MOrder(Env.getCtx(), billCheck.getC_Order_ID(), null);
//			poNo = ordr.getDocumentNo();
//		}
//
//		PreparedStatement pstmt = null;
//		ResultSet rs = null;
//
//		StringBuffer sql1 = new StringBuffer("");
//		sql1 = new StringBuffer("");
//		sql1.append("SELECT bpl.Phone " + " FROM " + " C_BPartner_Location bpl " + " WHERE bpl.C_BPartner_ID=" + bpID
//				+ " AND bpl.IsActive='Y' AND bpl.Phone IS NOT NULL AND bpl.Phone LIKE '+8801%' AND char_length(bpl.Phone) = 14 "
//				+ " AND bpl.AD_Client_ID = " + AD_Client_ID + " order by C_BPartner_Location_ID desc");
//
//		try {
//			pstmt = DB.prepareStatement(sql1.toString(), null);
//			rs = pstmt.executeQuery();
//			if (rs.next()) {
//				mobile_number = rs.getString(1);
//			}
//		} catch (SQLException e) {
//			log.log(Level.SEVERE, sql1.toString(), e);
//		} finally {
//			DB.close(rs, pstmt);
//			rs = null;
//			pstmt = null;
//		}
//		if (mobile_number.length() != 14) {
//			return 0;
//		}
//
//		// ========== To get Challan No
//
//		String challan = "";
//		BigDecimal inv_amt = Env.ZERO;
//
//		PreparedStatement pstmt1 = null;
//		ResultSet rs1 = null;
//
//		StringBuffer sql2 = new StringBuffer("");
//		sql2 = new StringBuffer("");
//		sql2.append("Select case when M_InOut_ID > 0 then documentno else '' end as challan,paymentAmt "
//				+ " from T_Bill_MR bmr where T_Bill_Checking_ID = " + T_Bill_Checking_ID);
//
//		try {
//			pstmt1 = DB.prepareStatement(sql2.toString(), null);
//			rs1 = pstmt1.executeQuery();
//			while (rs1.next()) {
//				String challan_no = rs1.getString(1);
//				BigDecimal amt = rs1.getBigDecimal(2);
//				inv_amt = inv_amt.add(amt);
//				if (!challan_no.equals("")) {
//					if (challan.equals(""))
//						challan = ", Challan# " + challan_no;
//					else
//						challan = "," + challan_no;
//				}
//			}
//		} catch (Exception e) {
//			log.log(Level.SEVERE, sql1.toString(), e);
//		} finally {
//			DB.close(rs1, pstmt1);
//			rs1 = null;
//			pstmt1 = null;
//		}
//		// =======End
//
//		String po_info = "";
//		String tax_info = "";
//		String vat_info = "";
//		String other_info = "";
//		String advance_info = "";
//		String inv_info = "";
//		String total_info = "";
//
//		try {
//			if (!poNo.equals(""))
//				po_info = ", PO# " + poNo;
//			if (billCheck.getDeductedTaxAmount().compareTo(Env.ZERO) > 0) {
//				BigDecimal floor_no = billCheck.getDeductedTaxAmount().setScale(0, BigDecimal.ROUND_FLOOR);
//				BigDecimal decimal_no = billCheck.getDeductedTaxAmount().subtract(floor_no);
//				DecimalFormat df = new DecimalFormat("#,###");
//				String amt = df.format(billCheck.getDeductedTaxAmount().setScale(0, BigDecimal.ROUND_HALF_UP));
//				if (decimal_no.compareTo(Env.ZERO) > 0) {
//					df = new DecimalFormat("#,###.00");
//					amt = df.format(billCheck.getDeductedTaxAmount().setScale(2, BigDecimal.ROUND_HALF_UP));
//				}
//				tax_info = ", Deduction AIT " + amt;
//			}
//			if (billCheck.getDeductedVatamnt().compareTo(Env.ZERO) > 0) {
//				BigDecimal floor_no = billCheck.getDeductedVatamnt().setScale(0, BigDecimal.ROUND_FLOOR);
//				BigDecimal decimal_no = billCheck.getDeductedVatamnt().subtract(floor_no);
//				DecimalFormat df = new DecimalFormat("#,###");
//				String amt = df.format(billCheck.getDeductedVatamnt().setScale(0, BigDecimal.ROUND_HALF_UP));
//				if (decimal_no.compareTo(Env.ZERO) > 0) {
//					df = new DecimalFormat("#,###.00");
//					amt = df.format(billCheck.getDeductedVatamnt().setScale(2, BigDecimal.ROUND_HALF_UP));
//				}
//				vat_info = ", VAT " + amt;
//			}
//			if (billCheck.getDeductedAdvancedamount().compareTo(Env.ZERO) > 0) {
//				BigDecimal floor_no = billCheck.getDeductedAdvancedamount().setScale(0, BigDecimal.ROUND_FLOOR);
//				BigDecimal decimal_no = billCheck.getDeductedAdvancedamount().subtract(floor_no);
//				DecimalFormat df = new DecimalFormat("#,###");
//				String amt = df.format(billCheck.getDeductedAdvancedamount().setScale(0, BigDecimal.ROUND_HALF_UP));
//				if (decimal_no.compareTo(Env.ZERO) > 0) {
//					df = new DecimalFormat("#,###.00");
//					amt = df.format(billCheck.getDeductedAdvancedamount().setScale(2, BigDecimal.ROUND_HALF_UP));
//				}
//				advance_info = ", Advance " + amt;
//			}
//			if (billCheck.getPurchase_Amt().compareTo(Env.ZERO) > 0) {
//				BigDecimal floor_no = billCheck.getPurchase_Amt().setScale(0, BigDecimal.ROUND_FLOOR);
//				BigDecimal decimal_no = billCheck.getPurchase_Amt().subtract(floor_no);
//				DecimalFormat df = new DecimalFormat("#,###");
//				String amt = df.format(billCheck.getPurchase_Amt().setScale(0, BigDecimal.ROUND_HALF_UP));
//				if (decimal_no.compareTo(Env.ZERO) > 0) {
//					df = new DecimalFormat("#,###.00");
//					amt = df.format(billCheck.getPurchase_Amt().setScale(2, BigDecimal.ROUND_HALF_UP));
//				}
//				other_info = ", Other " + amt;
//			}
//			if (inv_amt.compareTo(Env.ZERO) > 0) {
//				BigDecimal floor_no = inv_amt.setScale(0, BigDecimal.ROUND_FLOOR);
//				BigDecimal decimal_no = inv_amt.subtract(floor_no);
//				DecimalFormat df = new DecimalFormat("#,###");
//				String amt = df.format(inv_amt.setScale(0, BigDecimal.ROUND_HALF_UP));
//				if (decimal_no.compareTo(Env.ZERO) > 0) {
//					df = new DecimalFormat("#,###.00");
//					amt = df.format(inv_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
//				}
//				inv_info = ", Invoice BDT " + amt;
//			}
//
//			if (getTotal.compareTo(Env.ZERO) > 0) {
//				BigDecimal floor_no = getTotal.setScale(0, BigDecimal.ROUND_FLOOR);
//				BigDecimal decimal_no = getTotal.subtract(floor_no);
//				DecimalFormat df = new DecimalFormat("#,###");
//				String amt = df.format(getTotal.setScale(0, BigDecimal.ROUND_HALF_UP));
//				if (decimal_no.compareTo(Env.ZERO) > 0) {
//					df = new DecimalFormat("#,###.00");
//					amt = df.format(getTotal.setScale(2, BigDecimal.ROUND_HALF_UP));
//				}
//				total_info = amt;
//			}
//		} catch (Exception e) {
//			e.printStackTrace();
//		}
//
//		// String sms_text= "Your Cheque is ready. Total Amount : " +getTotal;
//		/*
//		 * String sms_text= "PO NO : " +poNo+ ", Bill No : " +
//		 * billCheck.getBill_Number() + " , Cheque No : " + checkNo + ", Amount " +
//		 * getTotal + ", Date " +dateFormat.format(DateAcct)
//		 * +" . Please collect cheque on next working day.";
//		 */
//
//		String sms_text = "Cheque# " + checkNo + ", BDT " + total_info + " on " + dateFormat.format(DateAcct)
//				+ ", Ref: Bill# " + billCheck.getBill_Number() + po_info + challan + inv_info + tax_info + vat_info
//				+ advance_info + other_info + ". Please collect cheque on next working day.";
//
//		System.out.println("========SMS  : " + sms_text);
//
//		int table_ID = -1;
//		int totalInsertno = -1;
//		java.sql.Connection conn = null;
//		java.sql.Statement st = null;
//		java.sql.Connection myRemote = null;
//
//		try {
//			java.sql.Statement stmt = null;
//			java.sql.ResultSet rset = null;
//
//			myRemote = java.sql.DriverManager.getConnection(URL, "adempiere", "adempiere");
//
//			if (myRemote != null) {
//				try {
//					String sql = "SELECT nextval('outbox_id_seq')";
//					stmt = myRemote.createStatement();
//					rset = stmt.executeQuery(sql);
//					while (rset.next()) {
//						table_ID = rset.getInt(1);
//					}
//				} catch (SQLException e) {
//					log.log(Level.SEVERE, sql1.toString(), e);
//				} finally {
//					DB.close(rset, stmt);
//					rset = null;
//					stmt = null;
//				}
//
//			}
//
//			stmt = null;
//			rset = null;
//			if (myRemote != null) {
//				st = myRemote.createStatement();
//				String sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\") " + "VALUES ("
//						+ table_ID + ",'" + mobile_number + "','" + sms_text + "',TO_DATE('" + dateTrx
//						+ "','YYYY-MM-DD'),'" + type + "')";
//				if (st != null)
//					totalInsertno = st.executeUpdate(sql);
//			}
//		} catch (Exception e) {
//			// TODO: handle exception
//			log.log(Level.SEVERE, sql1.toString(), e);
//		}
//
//		return totalInsertno;
//	}

	// =================================================End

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
		billNoHeaderField.setValue(null);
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

}
