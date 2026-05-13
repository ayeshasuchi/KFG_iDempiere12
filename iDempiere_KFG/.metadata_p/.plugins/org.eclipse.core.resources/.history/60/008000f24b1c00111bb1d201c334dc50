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
import java.text.DecimalFormat;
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
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBillChecking;
import org.compiere.model.MLocation;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.model.X_T_Bill_InvFinancing;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.BillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WBillInvoiceFinancing extends BillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WBillInvoiceFinancing.class);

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

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;
	
	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();
	
	private Label bankAccLabel = new Label("Bank Account");
	private Listbox bankAccField = new Listbox();
	
	private Label toBankLabel = new Label("To");
	private Listbox toBankField = new Listbox();
	
	private Label bpBankLabel = new Label("BP Bank Account");
	private Label bpBankField = new Label();
	
	private Label totalAmtLabel = new Label("Total Amount");
	private Label totalAmtField = new Label();
	
	private Label printFormatLabel = new Label("Print Format");
	private Label printFormatField = new Label();
	
	private Label stimulasLabel = new Label("Stimulus");
	private Checkbox stimulusField = new Checkbox();
	
	//===Added on 2021-07-02 by shusmita
	
	private Label customOffcLabel = new Label("Custom Office Code");
	private Textbox customOffcField = new Textbox();
	
	private Label regYearLabel = new Label("Registration Year");
	private Textbox regYearField = new Textbox();
	
	private Label regNoLabel = new Label("Registration No");
	private Textbox regNoField = new Textbox();
	
	private Label declarantCodeLabel = new Label("Declarant Code");
	private Textbox declarantCodeField = new Textbox();
	
	private Label rcvrAddressLabel = new Label("Receiver Address");
	private Textbox rcvrAddressField = new Textbox();
	
	private Label whtLabel = new Label("WHT-Bank Amount"); //==== (%)
	private WNumberEditor whtField = new WNumberEditor();
	
	Checkbox selectAll=new Checkbox();
	
	//======End
	
	//============================ Header Part Challan Info============================


	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 

	int assignedBy_ID = 0;
	ArrayList bill_List=new ArrayList();

	int C_BPartner_ID=0;
	int toBank_ID = 0;
	int bankAcc_ID = 0;
	int C_BP_BankAccount_ID=0;
	int C_Bank_ID = 0;
	String A_Street = "";
	String AccountNo = "";
	String A_Name ="";
	String RoutingNo ="";
	BigDecimal PaymentAmt=Env.ZERO;
	
	BigDecimal billWHTAmt=Env.ZERO; //=========Added on 2022-06-27 by shusmita

	
	private Label cashPayLabel = new Label("Payment Type");
	//Checkbox cashSelectionField  = new Checkbox();
	Listbox cashSelectionField  = new Listbox();
	int paymentType_ID = 0;

	public WBillInvoiceFinancing() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			createSelectionPanel();
			createMainPanel();
			//addReceiveLines();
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

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

		//AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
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
		orgLabel.setValue("Bank Org");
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

		 //===Added on 2021-04-05 by Shusmita
		cashSelectionField.setRows(1);
		cashSelectionField.setMold("select");
		cashSelectionField.setStyle("width:98%");
		KeyNamePair[] cashSelectionFieldPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Invoice Financing"));
		list1.add(new KeyNamePair(5, "Invoice Financing WHT-Bank")); //=====Added on 2021-09-12 by Shusmita
		list1.add(new KeyNamePair(2, "RTGS Supplier"));
		list1.add(new KeyNamePair(4, "RTGS Custom Duty"));
		list1.add(new KeyNamePair(3, "BEFTN")); 
	
		//====Added by Shusmita on 2021-12-01 for treasury Department
		String treasuryCond="";
		int loginRole_ID=Env.getAD_Role_ID(Env.getCtx());
		if(loginRole_ID > 0) {
			MRole rl=new MRole(Env.getCtx(),loginRole_ID,null);
			if(rl.getName().startsWith("Treasury Department")) {
				list1.clear();
				list1.add (new KeyNamePair(-1, "-Select-"));
				list1.add(new KeyNamePair(3, "BEFTN")); 
			}
		}
		
		//===End

		
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        cashSelectionFieldPair=retValue1;

		for (int i = 0; i < cashSelectionFieldPair.length; i++)
		{
			cashSelectionField.appendItem(cashSelectionFieldPair[i].getName(), cashSelectionFieldPair[i]);
		}
		cashSelectionField.addActionListener(this);
		
		row1.appendCellChild(cashPayLabel.rightAlign(),1);
		row1.appendCellChild(cashSelectionField,1);
		

		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField.getComponent(),2);

		row1.appendCellChild(bpBankLabel,1 );
		row1.appendCellChild(bpBankField,3);

		row1.appendCellChild(toBankLabel,1);
		row1.appendCellChild(toBankField,1);
		toBankField.setStyle("width:98%");
		
		row1 = rows.newRow();
		

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);

		toBankField.setRows(1);
		toBankField.setMold("select");
		toBankField.setStyle("width:98%");
		KeyNamePair[] toBankFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "The Manager"));
		list11.add(new KeyNamePair(2, "Head of Branch"));
		list11.add(new KeyNamePair(3, "Head Of Corporate Banking"));		

		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
       		list11.toArray(retValue11);
        	toBankFieldPair=retValue11;

		for (int i = 0; i < toBankFieldPair.length; i++)
		{
			toBankField.appendItem(toBankFieldPair[i].getName(), toBankFieldPair[i]);
		}
		toBankField.addActionListener(this);

		row1.appendCellChild(bankAccLabel,1);
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(0);
				
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);		
		}
		row1.appendCellChild(bankAccField,4);
		bankAccField.addActionListener(this);
		bankAccField.setStyle("width:98%");
		bankAccField.setEnabled(false);
		
		row1.appendCellChild(totalAmtLabel,1);
		row1.appendCellChild(totalAmtField,1);
		totalAmtField.setValue(""+Env.ZERO);
		totalAmtField.setStyle("font-weight:bold;color:blue");
		
		row1 = rows.newRow();
		
		row1.appendCellChild(printFormatLabel,1);
		row1.appendCellChild(printFormatField,6);
		printFormatField.setStyle("font-weight:bold;color:blue");
		
		row1.appendCellChild(stimulasLabel,1);
		row1.appendCellChild(stimulusField,1);
		
		row1.appendCellChild(whtLabel,1);
		whtLabel.setTooltiptext("Withhold Tax Deduction Amount By Bank");
		row1.appendCellChild(whtField.getComponent(),1);
		//whtField.setValue(new BigDecimal(3));
		whtField.setReadWrite(false);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(customOffcLabel,1);
		row1.appendCellChild(customOffcField,2);
		
		row1.appendCellChild(regYearLabel,1);
		row1.appendCellChild(regYearField,2);
		
		row1.appendCellChild(regNoLabel,1);
		row1.appendCellChild(regNoField,2);
		
		row1.appendCellChild(declarantCodeLabel,1);
		row1.appendCellChild(declarantCodeField,2);

		row1 = rows.newRow();
		row1.appendCellChild(rcvrAddressLabel,1);
		row1.appendCellChild(rcvrAddressField,10);
		rcvrAddressField.setWidth("98%");

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel


	private KeyNamePair[] getBankAcc(int org_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.isActive='Y' and ba.ad_client_id="+AD_Client_ID+" and ( ba.AD_Org_ID="+org_ID+")" //" and ba.AD_Org_ID="+AD_Org_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
		form.getChildren().clear();
		//m_selectionList.clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		//grpbillInfo.setStyle("height:14%; width:98%;  position:absolute; background:#FAF0E6; overflow:auto");
		//this.appendChild(grpbillInfo);
		
		//grpIssuePanel.setStyle("height:7%; width:98%;  position:absolute; top:30%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		//this.appendChild(grpIssuePanel);
		
		grpReceivePanel.setStyle("height:65%; width:98%;position:absolute; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		confirmPanel.setStyle("height:20px; width:15.5%;position:absolute; right:10.5%;top:94.5%; overflow:auto");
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
		/*if(source == orgField){
			AD_Org_ID=0;								
			ListItem listitemOrg = orgField.getSelectedItem();
			Object orgFieldvalue =null;
			KeyNamePair orgFieldKeyNamePair = null;
			if (listitemOrg != null)
			{
				orgFieldKeyNamePair = (KeyNamePair)listitemOrg.getValue();
				orgFieldvalue = orgFieldKeyNamePair.getKey();
				AD_Org_ID=Integer.valueOf( orgFieldvalue+"").intValue();
			}
			bankAccField.removeAllItems();
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(0);
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{	
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);		
			}
		}*/
		if(source == toBankField){
			toBank_ID=0;								
			ListItem listitemtoBank = toBankField.getSelectedItem();
			Object toBankFieldvalue =null;
			KeyNamePair toBankFieldKeyNamePair = null;
			if (listitemtoBank != null)
			{
				toBankFieldKeyNamePair = (KeyNamePair)listitemtoBank.getValue();
				toBankFieldvalue = toBankFieldKeyNamePair.getKey();
				toBank_ID=Integer.valueOf( toBankFieldvalue+"").intValue();
			}
		}
		else if(source == cashSelectionField){
			paymentType_ID=0;
			ListItem listitemproduct = cashSelectionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				paymentType_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			addReceiveLines();
		}
		else if(source == bankAccField){
			bankAcc_ID =0;
			if(paymentType_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Select Payment Type.");
				return;
			}
			ListItem listitembankAccField = bankAccField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldKeyNamePair = null;
			if (listitembankAccField != null)
			{
				bankAccFieldKeyNamePair = (KeyNamePair)listitembankAccField.getValue();
				bankAccFieldvalue = bankAccFieldKeyNamePair.getKey();
				bankAcc_ID =Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			
			//=============Added on 2020-07-23 to print bank wise format
			
			MBankAccount bnc=new MBankAccount(Env.getCtx(), bankAcc_ID, null);
			String printFormat=getBankPrintFormat(bnc.getC_Bank_ID());			
			printFormatField.setValue(""+printFormat);
		}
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
			enableOK();

		} // JCheckBox or JRadioButton
		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 

		else {
			/*if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				//enableOK();
			}*/
		}
	} // actionPerformed
	
	private String getBankPrintFormat(int bank_ID) {
		String printFormatName = "";
		
		String payment_type="InvoiceFinancingFormat";
		
		if(paymentType_ID == 1) payment_type="InvoiceFinancingFormat";
		if(paymentType_ID == 2) payment_type="RTGS_Format"; 
		if(paymentType_ID == 3) payment_type="InvoiceFinancingFormat";	
		if(paymentType_ID == 4) payment_type="RTGS_CDFormat";	
		if(paymentType_ID == 5) payment_type="InvoiceFinancingFormat";

		
		String sql = " Select "+payment_type+" from C_Bank where C_Bank_ID="+bank_ID+"";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			rs = pstmt.executeQuery();
			while(rs.next()){	
				printFormatName=rs.getString(1);
			}			
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			try {
				if(rs != null) rs.close();
				if(pstmt != null) pstmt.close();
				rs=null;
				pstmt=null;		
			}
			catch (SQLException e) {
				e.printStackTrace();
			}
		}
		return printFormatName;
	}
	
	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source
	 *            JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		
		if(source==selectAll)
		{
			boolean selected=selectAll.isChecked();
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox cb= (Checkbox)m_selectionList.get(i);
				cb.setChecked(selected);
			}
		}
		
			PaymentAmt=Env.ZERO;
			billWHTAmt=Env.ZERO; //=========Added on 2022-06-27 by shusmita
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i)))
				{					
					int billCheck_ID=(Integer)bill_List.get(i);
					MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,null);
					PaymentAmt=PaymentAmt.add(billCheck.getnet_payable());
					if(paymentType_ID == 5)
					{
						billWHTAmt=billWHTAmt.add(billCheck.getsDeductedTaxAmount()).add(billCheck.getDeductedTaxAmount()); //=========Added on 2022-06-27 by shusmita
					}
				}
					
			}
			DecimalFormat df = new DecimalFormat("#,###.00");
			String net_payable="" +df.format(PaymentAmt);
			totalAmtField.setValue(""+net_payable);
			
			//=========Added on 2022-06-27 by shusmita
			String wht_payable="" +df.format(billWHTAmt);
			whtField.setValue(billWHTAmt);

		//log.log(Level.SEVERE, "not found - " + source);
	} // cmd_selection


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

		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendCellChild(t,1);
		
		selectAll.setSelected(false);
		selectAll.setEnabled(true);
		selectAll.addActionListener(this);		
		rcvProductColRow.appendCellChild(selectAll,1);

		t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("PO Org");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);
		
		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("PO No");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendCellChild(t);
		
		t = new Label("Ltd. Org");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);

		t = new Label("Bank Account");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,3);
		
		t = new Label("Bill ERP DocNo");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Bill Submit Date");
		t.setStyle("font-weight:bold");
		//rcvProductColRow.appendCellChild(t);
		
		t = new Label("Expected Payment Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Bill Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		//=========Added on 2022-06-27 by shusmita
		if(paymentType_ID == 5 ) 
		{
			//=========Added on 2022-08-28 by shusmita 

			t = new Label("System Deducted TDS Amount");
			t.setStyle("font-weight:bold");
			rcvProductColRow.appendCellChild(t,2);
			
			t = new Label("Manually Deducted TAX Amount");
			t.setStyle("font-weight:bold");
			rcvProductColRow.appendCellChild(t,2);
			//=========End on 2022-08-28 by shusmita 
			
			t = new Label("WHT Amount");
			t.setStyle("font-weight:bold");
			rcvProductColRow.appendCellChild(t,2);
			
		}
		//====End
		
		t = new Label("Deduction Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Actual Pay Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Bill To Be Assigned";
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);
		
		if(paymentType_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Payment Type.");
			return;
		}
		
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
		String sqlCondition="";
		
		//===Added on 2021-04-05 by shusmita	
		String payment_type="nn";
		
		if(paymentType_ID == 1) payment_type="Invoice Financing";
		if(paymentType_ID == 2) payment_type="RTGS Supplier"; 
		if(paymentType_ID == 4) payment_type="RTGS Custom Duty"; 
		if(paymentType_ID == 3) payment_type="BEFTN";
		if(paymentType_ID == 5) payment_type="Invoice Financing WHT-Bank"; //=====Added on 2021-09-12 by Shusmita
		
		
		if(C_BPartner_ID > 0) {
			sqlCondition=" and C_BPartner_ID = "+C_BPartner_ID;
		}
		if(AD_Org_ID > 0) {
			sqlCondition=sqlCondition+"  and (bc.ad_org_ID= "+AD_Org_ID+" or (parent_org(bc.ad_org_ID) = "+AD_Org_ID  //Changed by Shusmita @31mar2021 for new Kazi Farms Ltd.
					//+ " or orgInfo.parent_Org_ID = "+AD_Org_ID+
					+" ) ) ";
		}
		
		//====Added by Shusmita on 2021-12-01 for treasury Department
		
		String treasuryCond = " and ("
				+ "case when Bill_Payment_Type = 'BEFTN' then billType like 'MPF%' "
				+ " else true end) ";
		int loginRole_ID=Env.getAD_Role_ID(Env.getCtx());
		if(loginRole_ID > 0) {
			MRole rl=new MRole(Env.getCtx(),loginRole_ID,null);
			if(rl.getName().startsWith("Treasury Department")) {
				treasuryCond = " and billType not like 'MPF%'  ";
			}
		}
		//===End

		String sql = "Select T_Bill_Checking_ID,bp.value as bpCode "
				+ " from T_Bill_Checking bc "
				+ " Join AD_Org org on (org.AD_Org_ID = bc.AD_Org_ID)" 
				+ " Left Join AD_OrgInfo orgInfo on (orgInfo.AD_Org_ID = org.AD_Org_ID) "
				+ " Left Join C_BPartner bp on (bp.C_BPartner_ID = bc.C_BPartner_ID) "
				+ " where docstatus in ('CO','CL') "
				+ " and (T_Bill_InvFinancing_ID is null or  T_Bill_InvFinancing_ID <= 0)"
				+ " and ispaymentcreated='N' "
				+ " and bill_payment_type='"+payment_type+"'  "
				
				+  sqlCondition
				+treasuryCond 
				+ " order by bpCode,E_Payment_date,bc.ad_org_id ";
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

	private void addDisplay(int slno,int billCheck_ID) {

		rcvProductColRow = rcvProductRows.newRow();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		rcvProductColRow.appendCellChild(cb,1);
		
		Label slnlabel = new Label(""+slno);
		slnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(slnlabel,1);
		
		MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);
		MOrder ordr=new MOrder(Env.getCtx(),bill.getC_Order_ID(),null);
		MOrg org=new MOrg(Env.getCtx(),bill.getAD_Org_ID(),null);

		Label porglabel = new Label(org.getName());
		porglabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(porglabel,3);
		
		MBPartner bp=new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),null);

		Label bplabel = new Label(bp.getValue()+"-"+bp.getName());
		bplabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bplabel,3);
		
		Label polabel = new Label(ordr.getDocumentNo());
		polabel.setStyle("font-size: 13px");
		//rcvProductColRow.appendCellChild(polabel);
		
		int ltdOrg_ID = getTrxOrg(billCheck_ID);
		if(ltdOrg_ID == 0)
			ltdOrg_ID=bill.getAD_Org_ID();
		
		MOrg lorg=new MOrg(Env.getCtx(),ltdOrg_ID,null);

		Label lorglabel = new Label(lorg.getName());
		lorglabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(lorglabel,3);
		
		/*int bankAcc_ID = bill.getC_BankAccount_ID()		
		MBankAccount bnc=new MBankAccount(Env.getCtx(),bankAcc_ID,null);
		MBank bnk=new MBank(Env.getCtx(),bnc.getC_Bank_ID(),null);*/
		
		int C_BP_BankAccount_ID=0;
		int C_Bank_ID =0;
		String A_Street ="";
		String AccountNo = "";
		String A_Name ="";
		String RoutingNo ="";
		String bp_bankAcc="";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql=" select C_BP_BankAccount_ID,C_Bank_ID,A_Street,AccountNo,A_Name,RoutingNo "
				+ " from C_BP_BankAccount  "+
			   " where isActive='Y' and C_BPartner_ID = "+bill.getC_BPartner_ID()
			   +" order by C_BP_BankAccount_ID ";
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				C_BP_BankAccount_ID=rs.getInt(1);
				C_Bank_ID =rs.getInt(2);
				A_Street =rs.getString(3);
				AccountNo = rs.getString(4);
				A_Name =rs.getString(5);
				RoutingNo =rs.getString(6);

			}
		} catch (SQLException e1) {
			log.log(Level.SEVERE, sql.toString(), e1);
		}
		finally {
			DB.close(rs, pstmt);	
			rs = null;
			pstmt = null;
		}
		
		if(C_BP_BankAccount_ID > 0) {
			MBank bank1=new MBank(Env.getCtx(),C_Bank_ID,null);

			bp_bankAcc=bank1.getName()+"-"+AccountNo ;
		}

		Label bnclabel = new Label(bp_bankAcc);
		bnclabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(bnclabel,3);
		
		String billType="";
		if(bill.getbillType()!=null && !bill.getbillType().equals("")){
			if(bill.getbillType().contains(" ")){
				String splitpart[]=bill.getbillType().split(" ");
				billType=" ["+splitpart[0]+"]";
			}
		}
		
		Label billNolabel = new Label(bill.getDocumentNo()+billType);
		billNolabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billNolabel,2);		

		Label billSubmitDatelabel = new Label(""+bill.getB_Submit_date());
		billSubmitDatelabel.setStyle("font-size: 13px");
		//rcvProductColRow.appendCellChild(billSubmitDatelabel);
		
		Label expectedPayDatelabel = new Label(""+bill.getE_Payment_date());
		expectedPayDatelabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(expectedPayDatelabel,2);
		
		Label billAmtlabel = new Label(""+bill.getAmount());
		billAmtlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billAmtlabel,2);
		
		if(paymentType_ID == 5 ) 
		{
			//=========Added on 2022-08-28 by shusmita
			BigDecimal deductionAmt=bill.getsDeductedTaxAmount();
			Label billDeductionlabel = new Label(""+deductionAmt);
			billDeductionlabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(billDeductionlabel,2);
			
			BigDecimal mdeductionAmt=bill.getDeductedTaxAmount();
			Label mbillDeductionlabel = new Label(""+mdeductionAmt);
			mbillDeductionlabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(mbillDeductionlabel,2);
			//=========End on 2022-08-28 by shusmita
			
			BigDecimal whtAmt=bill.getsDeductedTaxAmount().add(bill.getDeductedTaxAmount());
			Label whtAmtlabel = new Label(""+whtAmt);
			whtAmtlabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(whtAmtlabel,2);
		}
				
		BigDecimal deductionAmt=bill.getDeductedAdvancedamount().add(bill.getDeductedTaxAmount()).add(bill.getDeductedVatamnt()).add(bill.getPurchase_Amt()); //===.add(bill.getsDeductedTaxAmount())
		Label billDeductionlabel = new Label(""+deductionAmt);
		billDeductionlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billDeductionlabel,2);

		Label billActualAmtlabel = new Label(""+bill.getnet_payable());
		billActualAmtlabel .setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(billActualAmtlabel,2);
		
		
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
	
	//=======Added on 2020-07-23 by Shusmita
	
	private int getReport (String reportName) {
		int AD_Process_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
	
		String sql = "SELECT AD_Process_ID FROM AD_Process "
				+ " WHERE Name='"+reportName+"' ";
		
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID=rs.getInt(1);
			}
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
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try {
			if(paymentType_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Select Payment Type.");
				return;
			}
			if(bill_List == null || bill_List.size() <= 0){
				FDialog.error(m_WindowNo, form, "Error","No Data To Save.");
				return;
			}
			if(AD_Org_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","Please Select Organization.");
				return;
			}
			if(C_BPartner_ID <= 0){
				//FDialog.error(m_WindowNo, form, "Error","Please Select Business Partner.");
				//return;
			}
			if(toBank_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","Please Select To.");
				return;
			}
			if(bankAcc_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","Please Select Bank Account.");
				return;
			}
			if(C_BP_BankAccount_ID <= 0){
				//FDialog.error(m_WindowNo, this, "Error","Please Select Bank Account.");
				//return;
			}
			
			//==============Added by shusmita on 2021-07-02
			if(paymentType_ID == 4) {
				String customOffCode=customOffcField.getValue();
				String regYear=regYearField.getValue();
				String regNo=regNoField.getValue();
				String declarantCode=declarantCodeField.getValue();
				String rcvrAddress=rcvrAddressField.getValue();

				if(customOffCode == null || customOffCode.equals("")){
					FDialog.error(m_WindowNo, form, "Error","Custom Office Code is mandatory for RTGS Custom Duty Payment.");
					return;
				}
				
				if(regYear == null || regYear.equals("")){
					FDialog.error(m_WindowNo, form, "Error","Registration Year is mandatory for RTGS Custom Duty Payment.");
					return;
				}
				
				if(regNo == null || regNo.equals("")){
					FDialog.error(m_WindowNo, form, "Error","Registration No is mandatory for RTGS Custom Duty Payment.");
					return;
				}
				
				if(declarantCode == null || declarantCode.equals("")){
					FDialog.error(m_WindowNo, form, "Error","Declarant Code is mandatory for RTGS Custom Duty Payment.");
					return;
				}
				
				if(rcvrAddress == null || rcvrAddress.equals("")){
					FDialog.error(m_WindowNo, form, "Error","Receiver Address is mandatory for RTGS Custom Duty Payment.");
					return;
				}

			}
			
			//==============End
			
			//==============Added by shusmita on 2020-07-23
			
			if(printFormatField.getValue() == null || printFormatField.getValue().equals(""))
			{
				FDialog.error(m_WindowNo, form, "Error","No print format is found for selected Bank and payment type.");
				return;
			}
			int report_ID=getReport(printFormatField.getValue());
			if(report_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","No report found with bank print format name.<br> Print Format : "+printFormatField.getValue());
				return;
			}
			
			
			Boolean isSelected=false;
			String toBank="";
			if(toBank_ID == 1) toBank="The Manager";
			if(toBank_ID == 2) toBank="Head of Branch"; //The Deputy General Manager
			if(toBank_ID == 3) toBank="Head Of Corporate Banking";
			
			MBankAccount bacc=new MBankAccount(Env.getCtx(),bankAcc_ID,null);
			MBank bank=new MBank(Env.getCtx(),bacc.getC_Bank_ID(),null);
			MOrg org=new MOrg (Env.getCtx(),AD_Org_ID,null);
			
			//=========================Bank Account Address
			String address="";
			PreparedStatement pstmt1 = null;
			ResultSet rs1 = null;
			String sql1=" select address1 "
					+ " from C_BankAccount bac, C_Location loc  "+
				   " where bac.C_Location_ID=loc.C_Location_ID and C_BankAccount_ID = "+bankAcc_ID
				   +" ";
			try
			{
				pstmt1 = DB.prepareStatement(sql1.toString(), null);
				rs1 = pstmt1.executeQuery();
				if (rs1.next()) {
					address=rs1.getString(1);
				}
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql1.toString(), e1);
			}
			finally {
				DB.close(rs1, pstmt1);	
				rs1 = null;
				pstmt1 = null;
			}
			
			//=====End
			
			//=======Added by shusmita on 2020-07-23
			boolean isStimulus = stimulusField.isChecked();
			String pType="Normal";
			if(isStimulus) pType="Stimulus Package";
			String givenMovementList_msg="<br><b><font size=2 color = blue>Invoice Financing Print Format will be printed as "+pType+" .</font></b>";
			//===End
			
			givenMovementList_msg=givenMovementList_msg+"<br><b><font size=2>Confirm Bill Invoice Financing Format Information.</font></b>";
			givenMovementList_msg=givenMovementList_msg+"" +
					"<br><table border='1'>" +
					"<tr>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Org</font></td>" +
					"<td BGCOLOR='#87AFC7'><font size=1>"+org.getName()+"</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>To</font></td>" +
					"<td BGCOLOR='#87AFC7'><font size=1>"+toBank+"</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Bank</font></td>" +
					"<td BGCOLOR='#87AFC7'><font size=1>"+bank.getName()+"</font></td>" +
					"</tr><tr><td BGCOLOR='#C0C0C0'><font size=1>Bank Address</font></td>" +
					"<td 2' BGCOLOR='#87AFC7'><font size=1>"+address+"</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Sender Bank Acc No</font></td>" +
					"<td BGCOLOR='#87AFC7'><font size=1>"+bacc.getAccountNo()+"</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Total Amount</font></td>" +
					"<td colspan='2' BGCOLOR='#87AFC7'><font size=1>"+PaymentAmt+"</font></td>" ;
			//=========Added on 2022-06-27 by shusmita
			if(paymentType_ID == 5) {
				givenMovementList_msg=givenMovementList_msg+"" 
						+"<td BGCOLOR='#C0C0C0'><font size=1>Total WHT Amount</font></td>" +
						"<td colspan='2' BGCOLOR='#87AFC7'><font size=1>"+billWHTAmt+"</font></td>" ;
			}
			//===End
			givenMovementList_msg=givenMovementList_msg+"</tr><tr><td colspan='8'></td>";
			givenMovementList_msg=givenMovementList_msg+"<br>" +"<tr>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Bill DocNo</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Businee Partner</font></td>" +

					"<td BGCOLOR='#C0C0C0'><font size=1>Receiver Bank</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Receiver AccNo</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Receiver Routing No</font></td>" +
					"<td BGCOLOR='#C0C0C0'><font size=1>Receiver AccName</font></td>" ;
					//=========Added on 2022-06-27 by shusmita
					if(paymentType_ID == 5) {
						givenMovementList_msg=givenMovementList_msg+"" 
								+"<td BGCOLOR='#C0C0C0'><font size=1>WHT Amount</font></td>" ;								
					}
					//===========+End
			givenMovementList_msg=givenMovementList_msg+"" 
					+"<td BGCOLOR='#C0C0C0'><font size=1>Amount</font></td>" +
					"</tr>";
			
			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isSelected=true;
					int billCheck_ID=(Integer)bill_List.get(i);
					MBillChecking bill=new MBillChecking(Env.getCtx(),billCheck_ID,null);		
					MBPartner bp=new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),null);
					int C_BP_BankAccount_ID=0;
					int C_Bank_ID =0;
					String A_Street ="";
					String AccountNo = "";
					String A_Name ="";
					String RoutingNo ="";
					
					if(bill.getT_Bill_InvFinancing_ID() > 0) {
						FDialog.error(m_WindowNo, form, "Error","Selected Bill is already processed once. Bill DocNo : "+bill.getDocumentNo());
						return;
					}
					
					PreparedStatement pstmt = null;
					ResultSet rs = null;
					String sql=" select C_BP_BankAccount_ID,C_Bank_ID,A_Street,AccountNo,A_Name,RoutingNo "
							+ " from C_BP_BankAccount  "+
						   " where isActive='Y' and C_BPartner_ID = "+bill.getC_BPartner_ID()
						   +" order by C_BP_BankAccount_ID ";
					try
					{
						pstmt = DB.prepareStatement(sql.toString(), null);
						rs = pstmt.executeQuery();
						if (rs.next()) {
							C_BP_BankAccount_ID=rs.getInt(1);
							C_Bank_ID =rs.getInt(2);
							A_Street =rs.getString(3);
							AccountNo = rs.getString(4);
							A_Name =rs.getString(5);
							RoutingNo =rs.getString(6);
		
						}
					} catch (SQLException e1) {
						log.log(Level.SEVERE, sql.toString(), e1);
					}
					finally {
						DB.close(rs, pstmt);	
						rs = null;
						pstmt = null;
					}
					
					givenMovementList_msg=givenMovementList_msg+"" +
							"<tr>" +
								"<td><font size=-1>"+bill.getDocumentNo()+"</font></td>" +
								"<td><font size=-1>"+bp.getName()+"</font></td>" ;

					if(C_BP_BankAccount_ID > 0) {
						MBank bank1=new MBank(Env.getCtx(),bacc.getC_Bank_ID(),null);

						givenMovementList_msg=givenMovementList_msg+"" +
								"" +
									"<td><font size=-1>"+bank.getName()+"</font></td>" +
									"<td><font size=-1>"+AccountNo+"</font></td>" +
									"<td><font size=-1>"+RoutingNo+"</font></td>" +
									"<td><font size=-1>"+A_Name+"</font></td>" ;			
					}
					else {
						givenMovementList_msg=givenMovementList_msg+"" +
								"" +
									"<td><font size=-1>"+""+"</font></td>" +
									"<td><font size=-1>"+""+"</font></td>" +
									"<td><font size=-1>"+""+"</font></td>" +
									"<td><font size=-1>"+""+"</font></td>" ;
					}
					if(paymentType_ID == 5) {
						givenMovementList_msg=givenMovementList_msg+"" 
								+"<td><font size=-1>"+bill.getsDeductedTaxAmount().add(bill.getDeductedTaxAmount())+"</font></td>" ;						
					}
					givenMovementList_msg=givenMovementList_msg+"" +
								"<td><font size=-1>"+bill.getnet_payable()+"</font></td>" +								
							"</tr>";
				}
			}
				
			if(!isSelected){
				FDialog.error(m_WindowNo, form, "Error","No Selected Bill is found to be saved.");
				return;
			}
			
			//boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Save?");
			givenMovementList_msg=givenMovementList_msg+"</table><br>";
			
			
			try {
				FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
									cmd_save();
								} catch (Exception e) {
									// TODO Auto-generated catch block
									System.out.println(e.getMessage());
								}
							
							}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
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

		Boolean iscommit=true;
		iscommit=true;
		info = "";
		Long beginTine = (new java.util.Date()).getTime();
		int year=(new java.util.Date()).getYear()+1900;
		String toBank="";
		if(toBank_ID == 1) toBank="The Manager";
		if(toBank_ID == 2) toBank="Head of Branch"; //The Deputy General Manager
		if(toBank_ID == 3) toBank="Head Of Corporate Banking";
		
		String payment_type="nn";
		
		if(paymentType_ID == 1) payment_type="Invoice Financing";
		if(paymentType_ID == 2) payment_type="RTGS Supplier"; 
		if(paymentType_ID == 4) payment_type="RTGS Custom Duty"; 

		if(paymentType_ID == 3) payment_type="BEFTN";
		if(paymentType_ID == 5) payment_type="Invoice Financing WHT-Bank"; //=====Added on 2021-09-12 by Shusmita
		
		int T_Bill_InvFinance_ID=0;
		
		String customOffCode=customOffcField.getValue();
		String regYear=regYearField.getValue();
		String regNo=regNoField.getValue();
		String declarantCode=declarantCodeField.getValue();
		String rcvrAddress=rcvrAddressField.getValue();

		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBillInvoiceFinancing"), true);
			System.out.println("WCreateBillPayment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),0,get_TrxName());
				binv.setAD_Org_ID(AD_Org_ID);
				binv.setC_BPartner_ID(C_BPartner_ID);
				binv.setC_BankAccount_ID(bankAcc_ID);
				binv.setC_Bank_ID(C_Bank_ID);
				binv.settoBank(toBank);
				binv.setAccountName(A_Name);
				binv.setAccountNo(AccountNo);
				binv.setbranchName(A_Street);
				binv.setRoutingNo(RoutingNo);
				binv.setC_BP_BankAccount_ID(C_BP_BankAccount_ID);
				binv.setPaymentAmt(PaymentAmt);
				//binv.setPaidAmt(PaymentAmt);
				binv.setValue("KFG/Finance/"+year+"/"+beginTine);
				//======Added on 2020-07-23 by shusmita
				binv.setInvoiceFinancingFormat(printFormatField.getValue());
				binv.setIsStimulas(stimulusField.isChecked());
				//===End
				
				//-----Added by Ayesha
				binv.setDocStatus(binv.DOCSTATUS_Drafted);				
				//===end
				
				//====Added on 2021-04-05 by Shusmita
				binv.setBill_Payment_Type(payment_type);
				
				//======Added on 2021-07-02 by Shusmita
				
				if(paymentType_ID == 4) {
					binv.setcustomOffCode(customOffCode);
					binv.setregNo(regNo);
					binv.setregYear(regYear);
					binv.setdeclarantCode(declarantCode);
					binv.setrcvrAddress(rcvrAddress);					
				}
				
				//====Added on 2021-09-12 by Shusmita
				if(paymentType_ID == 5) {
					BigDecimal whtAmt=Env.ZERO;
					if(whtField.getValue() != null)
						whtAmt=(BigDecimal)whtField.getValue();
					
					binv.setwhtAmt(whtAmt);
				}
				//=====End
				
				if(!binv.save()) {
					info=info+"<br><font color=red> @ERROR@ Bill Invoice Financing could not be saved.</font>";
					iscommit=false;
				}
				else {
					info=info+"<br><font color=blue> Bill Invoice Financing Number : "+binv.getValue()+", ID : "+binv.getT_Bill_InvFinancing_ID()+".</font>";
					T_Bill_InvFinance_ID=binv.getT_Bill_InvFinancing_ID();
					for(int i=0;i<m_selectionList.size() && iscommit==true;i++){
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							int billCheck_ID=(Integer)bill_List.get(i);	
						
							MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,get_TrxName());
							billCheck.setT_Bill_InvFinancing_ID(binv.getT_Bill_InvFinancing_ID());
							
							
							if(!billCheck.save()){
								info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
								iscommit=false;
							}
							else {
								//info=info+" Bill No : "+billCheck.getBill_Number()+" updated successfully.";
							}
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
					/*boolean isAsk=FDialog.ask(m_WindowNo, form, info
							+"</br> Do You Want To Print Invoice Financing Format?");
					if(isAsk) {
						boolean isPrint=printInvFormat(T_Bill_InvFinance_ID);
						if(!isPrint)
							FDialog.info(m_WindowNo, form, "info", "Invoice Financing Format could not be printed.");
					}*/
					try {
						int bill_invFinacing_ID=T_Bill_InvFinance_ID;
						FDialog.ask(m_WindowNo, form,info+" </br> Do You Want To Print Invoice Financing Format?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										boolean isPrint=printInvFormat(bill_invFinacing_ID);
										if(!isPrint)
											FDialog.info(m_WindowNo, form, "info", "Invoice Financing Format could not be printed.");
									
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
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
		
		if (((String) name).equals("AD_Org_ID")) {
			if (value != null && value != "") {
				AD_Org_ID = Integer.parseInt(("" + value));
			} else {
				AD_Org_ID = 0;
			} 
			bankAccField.setEnabled(true);
			bankAccField.removeAllItems();
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(AD_Org_ID);
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{	
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);		
			}
			addReceiveLines();
			PaymentAmt=Env.ZERO;
			totalAmtField.setValue(""+PaymentAmt);
			
		}
		if (((String) name).equals("C_BPartner_ID")) {
			
			if (value != null && value != "") {
				C_BPartner_ID = Integer.parseInt(("" + value));
			} else {
				C_BPartner_ID = 0;
			} 
			
			C_BP_BankAccount_ID=0;
			C_Bank_ID =0;
			A_Street ="";
			AccountNo = "";
			A_Name ="";
			RoutingNo ="";

			PreparedStatement pstmt = null;
			ResultSet rs = null;
			String sql=" select C_BP_BankAccount_ID,C_Bank_ID,A_Street,AccountNo,A_Name,RoutingNo from C_BP_BankAccount  "+
				   " where isActive='Y' and C_BPartner_ID = "+C_BPartner_ID ;
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()) {
					C_BP_BankAccount_ID=rs.getInt(1);
					C_Bank_ID =rs.getInt(2);
					A_Street =rs.getString(3);
					AccountNo = rs.getString(4);
					A_Name =rs.getString(5);
					RoutingNo =rs.getString(6);

				}
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql.toString(), e1);
			}
			finally {
				DB.close(rs, pstmt);	
				rs = null;
				pstmt = null;
			}
			bpBankField.setValue("");
			if(C_BP_BankAccount_ID > 0){
				MBank bnk = new MBank(Env.getCtx(),C_Bank_ID ,null);
				bpBankField.setValue(bnk.getName()+"-"+AccountNo+"-"+RoutingNo);
			}
			addReceiveLines();
			PaymentAmt=Env.ZERO;
			totalAmtField.setValue(""+PaymentAmt);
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

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	
	public boolean printInvFormat(int T_Bill_InvFinance_ID) {

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;				
		
		sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+printFormatField.getValue()+"'" ; //=====added on 2020-07-23 by shusmita
				//+ "'Invoice Financing From BEFTN' ";
		
	
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
			rs=null;
			pstmt=null;
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			try {
				if(rs != null) rs.close();
				if(pstmt != null)  pstmt.close();
				rs=null;
				pstmt=null;
			}
			catch (SQLException e1) {
				log.log(Level.SEVERE, sql, e1);
			}
			
			return false;
		}
		finally {
			try {
				if(rs != null) rs.close();
				if(pstmt != null)  pstmt.close();
				rs=null;
				pstmt=null;
			}
			catch (SQLException e1) {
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
			para = new MPInstancePara(Env.getCtx(),
					instance.getAD_PInstance_ID(), 0);
			
			para.setParameterName("T_Bill_InvFinancing_ID");
			para.setP_Number(T_Bill_InvFinance_ID);
			para.setInfo("T_Bill_InvFinancing_ID");
			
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
		
		try{
			trx1 = Trx.get(Trx.createTrxName("PrintInvoiceFinancing"), true);
			ReportStarter pp = new ReportStarter();
			boolean isprint=pp.startProcess(Env.getCtx(), m_pi, trx1);
			if(isprint){
				//try {
					String updateSql = "Update T_Bill_InvFinancing set isPrinted='Y' "
							+ " where T_Bill_InvFinancing_ID = "+T_Bill_InvFinance_ID+"" ;
					int a=DB.executeUpdate(updateSql);		
				//} catch (Exception e) {
				//	e.printStackTrace()
				//}
			}
			
			trx1.commit();
			trx1.close();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		finally{
			if(trx1 != null){
				trx1.close();
				trx1 = null;
			}
	   }		
		return true;
	}  
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

}