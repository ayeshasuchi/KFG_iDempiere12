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
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPBankAccount;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MInvoiceLineExt;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocation;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Bill_InvFinancing;
import org.sysnova.model.X_T_Bill_MR;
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
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;


/*
  Author: Ayesha
 */

public class WEditBillInvoiceFinancing extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WEditBillInvoiceFinancing.class);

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
	//private Listbox bankAccField = new Listbox();
	
	private Label toBankLabel = new Label("To");
	///private Listbox toBankField = new Listbox();
	
	private Label bpBankLabel = new Label("BP Bank Account");
	private Label bpBankField = new Label();
	
	private Label totalAmtLabel = new Label("Total Amount");
	private Label totalAmtField = new Label();
	
	private Label printFormatLabel = new Label("Print Format");
	private Label printFormatField = new Label();
	
	private Label stimulasLabel = new Label("Stimulus");
	private Checkbox stimulusField = new Checkbox();
	
	//============================ Header Part Challan Info============================
		
	
	//===Added on 2021-07-02 by shusmita
	
	private Label customOffcLabel = new Label("Custom Office Code");
	private Label customOffcField = new Label();
	
	private Label regYearLabel = new Label("Registration Year");
	private Label regYearField = new Label();
	
	private Label regNoLabel = new Label("Registration No");
	private Label regNoField = new Label();
	
	private Label declarantCodeLabel = new Label("Declarant Code");
	private Label declarantCodeField = new Label();
	
	private Label rcvrAddressLabel = new Label("Receiver Address");
	private Label rcvrAddressField = new Label();
	
	Checkbox selectAll=new Checkbox();
	
	//======End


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
	
	//======================
	private Label financingDocLabel = new Label("Inv. Financing Value");
	private Textbox financingDoc = new Textbox();
	String searchDocumentno = null;
	int T_Bill_InvFinancing_ID =0;
	private Label toBankField = new Label();
	private Label bankAccField = new Label();
	private Listbox DraftInvFinancing = new Listbox();
	
	private Button rejectButton=new Button("Reject");
	
	
	private Label whtLabel = new Label("WHT-Bank Amount"); //===(%)
	private Label whtField = new Label();
	
	//======================

	public WEditBillInvoiceFinancing() {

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
				
		row1.appendCellChild(financingDocLabel,1);
		//row1.appendCellChild(financingDoc,3);
		DraftInvFinancing.setRows(1);
		DraftInvFinancing.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getDraftInvFinancing();
				
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			DraftInvFinancing.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);		
		}
		DraftInvFinancing.addActionListener(this);
		row1.appendCellChild(DraftInvFinancing,3);
		DraftInvFinancing.setWidth("98%");
		
		financingDoc.setWidth("98%");
		financingDoc.addEventListener(Events.ON_CHANGE, this);
		financingDoc.addEventListener(Events.ON_OK, this);
		
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField.getComponent(),3);
		bpartnerField.setReadWrite(false);
		
		
		row1.appendCellChild(bpBankLabel,1 );
		row1.appendCellChild(bpBankField,3);

		
		row1 = rows.newRow();
			

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		orgField.setReadWrite(false);

	/*	toBankField.setRows(1);
		toBankField.setMold("select");
		toBankField.setStyle("width:100px");
		KeyNamePair[] toBankFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "The Manager"));
		list11.add(new KeyNamePair(2, "The Deputy Manager"));
		list11.add(new KeyNamePair(3, "Head Of Corporate Banking"));
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
       		list11.toArray(retValue11);
        	toBankFieldPair=retValue11;

		for (int i = 0; i < toBankFieldPair.length; i++)
		{
			toBankField.appendItem(toBankFieldPair[i].getName(), toBankFieldPair[i]);
		}
		toBankField.addActionListener(this);
	 	*/
		row1.appendCellChild(bankAccLabel,1);
	/*	bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(0);
				
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);		
		}
		*/
		row1.appendCellChild(bankAccField,3);
	//	bankAccField.addActionListener(this);
	//	bankAccField.setStyle("width:200px");
	//	bankAccField.setEnabled(false);
		
		row1.appendCellChild(toBankLabel,1);
		row1.appendCellChild(toBankField,2);
		
		
		row1 = rows.newRow();
		
		row1.appendCellChild(printFormatLabel,1);
		row1.appendCellChild(printFormatField,3);
		printFormatField.setStyle("font-weight:bold;color:blue");
		
		row1.appendCellChild(totalAmtLabel,1);
		row1.appendCellChild(totalAmtField,2);
		totalAmtField.setValue(""+Env.ZERO);
		totalAmtField.setStyle("font-weight:bold;color:blue");
		
		row1.appendCellChild(whtLabel,1);
		row1.appendCellChild(whtField,1);
										
		//row1.appendCellChild(stimulasLabel,1);
		//row1.appendCellChild(stimulusField,1);
		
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

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel


	private KeyNamePair[] getDraftInvFinancing() {
		//====Added by Shusmita on 2021-12-01 for treasury Department
		String treasuryCond = " and ("
				+ "case when Bill_Payment_Type = 'BEFTN' then (Select max(T_Bill_Checking_ID) from T_Bill_Checking \n" + 
				"where billType not like 'MPF%' "
				+ " and T_Bill_Checking.T_Bill_InvFinancing_ID = T_Bill_InvFinancing.T_Bill_InvFinancing_ID"
				+ " ) is null else true end) ";
		int loginRole_ID=Env.getAD_Role_ID(Env.getCtx());
		if(loginRole_ID > 0) {
			MRole rl=new MRole(Env.getCtx(),loginRole_ID,null);
			if(rl.getName().startsWith("Treasury Department")) {
				treasuryCond = " and Bill_Payment_Type = 'BEFTN' and (Select max(T_Bill_Checking_ID) from T_Bill_Checking \n" + 
						"where billType not like 'MPF%' "
						+ " and T_Bill_Checking.T_Bill_InvFinancing_ID = T_Bill_InvFinancing.T_Bill_InvFinancing_ID"
						+ " ) is not null ";
			}
		}
				
		//===End
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " select T_Bill_InvFinancing_ID ,value ||' ['|| Bill_Payment_Type ||']' " + 
				"from T_Bill_InvFinancing " + 
				" where AD_Client_ID= "+AD_Client_ID + 
				" and docstatus ='DR'"
				+treasuryCond;

		return DB.getKeyNamePairs(sql,true);
	}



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

		grpHeaderPanel.setStyle("width:100%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		//grpbillInfo.setStyle("height:14%; width:98%;  position:absolute; background:#FAF0E6; overflow:auto");
		//this.appendChild(grpbillInfo);
		
		//grpIssuePanel.setStyle("height:7%; width:98%;  position:absolute; top:30%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		//this.appendChild(grpIssuePanel);
		
		grpReceivePanel.setStyle("height:70%; width:100%;position:absolute; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		rejectButton.setStyle("height:40px; width:10%;position:absolute; left:60%;top:92.5%; overflow:auto;font-weight:bold;color:blue");
		form.appendChild(rejectButton);
		rejectButton.addActionListener(this);
		
		
		confirmPanel.setStyle("height:30px; width:15.5%;position:absolute; right:10.5%;top:92.5%; overflow:auto");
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
		/*
		 if(source == orgField){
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
		}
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
		else if(source == bankAccField){
			bankAcc_ID =0;								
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
		}*/
		//else 
		if (source instanceof Checkbox || source instanceof Radio) {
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
		//else if(source == financingDoc){ 
		else if(source == DraftInvFinancing){ 
			
			ListItem listitemdrFinancingField = DraftInvFinancing.getSelectedItem();
			Object drFinancingFieldvalue =null;
			KeyNamePair drFinancingFieldKeyNamePair = null;
			if (listitemdrFinancingField != null)
			{
				drFinancingFieldKeyNamePair = (KeyNamePair)listitemdrFinancingField.getValue();
				drFinancingFieldvalue = drFinancingFieldKeyNamePair.getKey();
				T_Bill_InvFinancing_ID =Integer.valueOf( drFinancingFieldvalue+"").intValue();
			}
			
			
		//	searchDocumentno = financingDoc.getValue();
		//	if(searchDocumentno != null && !searchDocumentno.isEmpty()) {
				
			//	T_Bill_InvFinancing_ID = getT_Bill_InvFinancing_ID(searchDocumentno);
				
				if( T_Bill_InvFinancing_ID >0) {
					
					X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,get_TrxName());
					
					if(binv.getC_BPartner_ID() >0) {
						C_BPartner_ID =binv.getC_BPartner_ID();
						bpartnerField.setValue(C_BPartner_ID);
					}
					
					if(binv.getC_BP_BankAccount_ID() >0) {
						
						C_BP_BankAccount_ID =binv.getC_BP_BankAccount_ID();
						MBPBankAccount bnkacct =new MBPBankAccount(Env.getCtx(),C_BP_BankAccount_ID,get_TrxName());
						MBank bnk = new MBank(Env.getCtx(),bnkacct.getC_Bank_ID() ,null);
						bpBankField.setValue(bnk.getName()+"-"+AccountNo+"-"+RoutingNo);
						
					}
					
					if(binv.getAD_Org_ID() >0)
					{
						AD_Org_ID= binv.getAD_Org_ID();
						orgField.setValue( AD_Org_ID); 
						
					}
					
					if(binv.getC_BankAccount_ID() >0)
					{
						bankAcc_ID=binv.getC_BankAccount_ID();
						MBankAccount bnc=new MBankAccount(Env.getCtx(), bankAcc_ID, null);
						bankAccField.setValue(bnc.getName());
					}
					
					if(binv.getInvoiceFinancingFormat() !=null ) {
						printFormatField.setValue(binv.getInvoiceFinancingFormat());
					}					
					//stimulusField.setChecked(binv.isIsStimulas());  
					toBankField.setValue(binv.gettoBank());
					
					//====Added on 2021-07-02 by shusmita
					
					customOffcField.setValue(binv.getcustomOffCode());
					regYearField.setValue(binv.getregYear());
					regNoField.setValue(binv.getregNo());
					declarantCodeField.setValue(binv.getdeclarantCode());
					rcvrAddressField.setValue(binv.getrcvrAddress());	
					//====Added on 2021-09-12 by Shusmita
					whtField.setValue(""+binv.getwhtAmt());					
					addReceiveLines();
					
				}
				else {
					/*FDialog.error(m_WindowNo, form, "Error","Selected Inv. Financing is already processed once or not exists.");
					financingDoc.setValue(null);
					searchDocumentno=null;
					return;*/
					
					bpartnerField.setValue(null);
					C_BP_BankAccount_ID =0;
					bpBankField.setValue(null);
					
					AD_Org_ID=0;
					orgField.setValue(null); 
					bankAcc_ID=0;
					bankAccField.setValue(null);
					printFormatField.setValue(null);					
					toBankField.setValue(null);
					
					customOffcField.setValue(null);
					regYearField.setValue(null);
					regNoField.setValue(null);
					declarantCodeField.setValue(null);
					rcvrAddressField.setValue(null);
					whtField.setValue("");
										
					addReceiveLines();
				}
				
			//}
						
		}else if(source == rejectButton){
			
			
			try {
				FDialog.ask(m_WindowNo, form,"Do you want to reject?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
									reject_invFinancing();
								} catch (Exception e) {
									// TODO Auto-generated catch block
									System.out.println(e.getMessage());
								}
							
							}
					}

					
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
			
		}
		
		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			move_isCheck();
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 

		else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				//enableOK();
			}
		}
	} // actionPerformed
	
	private int getT_Bill_InvFinancing_ID(String searchDocumentno) {
		
		int AD_Client_ID= Env.getAD_Client_ID(Env.getCtx()); 
		int Bill_InvFinancing_ID =0;
		
		String sql = "select T_Bill_InvFinancing_ID " + 
				"from T_Bill_InvFinancing " + 
				" where AD_Client_ID= "+AD_Client_ID+
				" and value ='"+searchDocumentno+"' "+ 
				" and docstatus ='DR' ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				Bill_InvFinancing_ID=rs.getInt(1);
			}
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
		return Bill_InvFinancing_ID;			
	}



	private String getBankPrintFormat(int bank_ID) {
		String printFormatName = "";
		
		String sql = " Select InvoiceFinancingFormat from C_Bank where C_Bank_ID="+bank_ID+"";
		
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
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i)))
			{					
				int billCheck_ID=(Integer)bill_List.get(i);
				MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,null);
				PaymentAmt=PaymentAmt.add(billCheck.getnet_payable());
			}
				
		}
		DecimalFormat df = new DecimalFormat("#,###.00");
		String net_payable="" +df.format(PaymentAmt);
		totalAmtField.setValue(""+net_payable);

		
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

		selectAll.setSelected(false);
		selectAll.setEnabled(true);
		selectAll.addActionListener(this);		
		rcvProductColRow.appendCellChild(selectAll,1);
		//rcvProductColRow.appendCellChild(t,1);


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
		if(T_Bill_InvFinancing_ID > 0) {
		X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,get_TrxName());
			if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank")){
				t = new Label("WHT Amount");
				t.setStyle("font-weight:bold");
				rcvProductColRow.appendCellChild(t,2);
			}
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
	/*	if(C_BPartner_ID > 0) {
			sqlCondition=" and C_BPartner_ID = "+C_BPartner_ID;
		}
		if(AD_Org_ID > 0) {
			sqlCondition=sqlCondition+"  and (bc.ad_org_ID= "+AD_Org_ID+" or orgInfo.parent_Org_ID = "+AD_Org_ID+") ";
		}
	*/	

		
		String sql = "Select T_Bill_Checking_ID "
				+ " from T_Bill_Checking bc "
				+ " Join AD_Org org on (org.AD_Org_ID = bc.AD_Org_ID)" 
				+ " Left Join AD_OrgInfo orgInfo on (orgInfo.AD_Org_ID = org.AD_Org_ID) "
				+ " where docstatus in ('CO','CL') "
				+ " and T_Bill_InvFinancing_ID = "+T_Bill_InvFinancing_ID
				+ " and ispaymentcreated='N' "
				//+ " and bill_payment_type='Invoice Financing'  "
				+  sqlCondition
				+ " order by E_Payment_date,bc.ad_org_id ";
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
		
		//=========Added on 2022-06-27 by shusmita
		X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,get_TrxName());
		if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank")){
			BigDecimal deductionAmt=bill.getsDeductedTaxAmount().add(bill.getDeductedTaxAmount()); 
			Label billDeductionlabel = new Label(""+deductionAmt);
			billDeductionlabel.setStyle("font-size: 13px");
			rcvProductColRow.appendCellChild(billDeductionlabel,2);
		}
		//====End
				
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
			X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,null);
			if(!binv.getDocStatus().equals(binv.DOCSTATUS_Drafted)) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed.");
				isEntered = false;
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
				//FDialog.error(m_WindowNo, form, "Error","Please Select To.");
				//return;
			}
			if(bankAcc_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","Please Select Bank Account.");
				return;
			}
			if(C_BP_BankAccount_ID <= 0){
				//FDialog.error(m_WindowNo, this, "Error","Please Select Bank Account.");
				//return;
			}
			
			//==============Added by shusmita on 2020-07-23
			
			if(printFormatField.getValue() == null || printFormatField.getValue().equals(""))
			{
				FDialog.error(m_WindowNo, form, "Error","No print format is found for selected Bank.");
				return;
			}
			int report_ID=getReport(printFormatField.getValue());
			if(report_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","No report found with bank print format name.<br> Print Format : "+printFormatField.getValue());
				return;
			}
			
			
			Boolean isSelected=false;
			String toBank="";
			/*	if(toBank_ID == 1) toBank="The Manager";
			if(toBank_ID == 2) toBank="The Deputy General Manager";
			if(toBank_ID == 3) toBank="Head Of Corporate Banking";
			 */	
			toBank = toBankField.getValue();
			
			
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
			//boolean isStimulus = stimulusField.isChecked();
			String pType="Normal";
			//if(isStimulus) pType="Stimulus Package";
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
					"<td colspan='2' BGCOLOR='#87AFC7'><font size=1>"+PaymentAmt+"</font></td>";
			//=========Added on 2022-06-27 by shusmita
			if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank")){
				givenMovementList_msg=givenMovementList_msg+"" 
						+"<td BGCOLOR='#C0C0C0'><font size=1>Total WHT Amount</font></td>" +
						"<td colspan='2' BGCOLOR='#87AFC7'><font size=1>"+binv.getwhtAmt()+"</font></td>" ;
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
					if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank")) {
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
						//FDialog.error(m_WindowNo, form, "Error","Selected Bill is already processed once. Bill DocNo : "+bill.getDocumentNo());
						//return;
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
					if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank")){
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
			
			//================Added by shusmita
			HashMap hm=new HashMap();
			BigDecimal totalUnAllocatedAmt=Env.ZERO; //=====added on 2020-01-23

			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					int billCheck_ID=(Integer)bill_List.get(i);	
					
					MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,null);
					
					//====Added by shusmita on 2021-04-04
					Vector invLine=getBillInvoice(billCheck_ID);;
					String key= ""+billCheck.getC_BPartner_ID();
					BigDecimal payamt=billCheck.getnet_payable();
					
					if(billCheck.isAdvancePayment()) {
						key=key+"-Adv";
						if(billCheck.getC_Order_ID() > 0)
							key=key+"-"+billCheck.getC_Order_ID();
						else
							key=key+"-"+0;
					}

					if(hm.containsKey(key))
					{
						ArrayList all_list=(ArrayList)hm.get(key);
						BigDecimal payTotal=((BigDecimal)all_list.get(2)).add(payamt);
						ArrayList billChecklist=(ArrayList)all_list.get(0);
						ArrayList invlist=(ArrayList)all_list.get(1);

						billChecklist.add(billCheck_ID);
						invlist.add(invLine);
						
						all_list.clear();
						
						all_list.add(billChecklist);
						all_list.add(invlist);
						all_list.add(payTotal);
						
						hm.put(key,all_list);
					}else{
						ArrayList all_list=new ArrayList();
						ArrayList billChecklist=new ArrayList();
						billChecklist.add(billCheck_ID);
						ArrayList invlist=new ArrayList();
						
						invlist.add(invLine);
						
						all_list.add(billChecklist);
						all_list.add(invlist);
						all_list.add(payamt);
						
						hm.put(key,all_list);
					}
					//====End by shusmita on 2021-04-04
				
				}
			}
			Iterator iterator = hm.keySet().iterator(); 
			while( iterator. hasNext() )
			{
				//int C_BPartner_ID=(Integer)iterator.next();
				
				String key = (String)iterator.next();
				
				int C_BPartner_ID=0;
				String adv="";
				int C_Order_ID = 0;
				
				if(key.contains("-")) {
					String splitKey[] =key.split("-");
					C_BPartner_ID=Integer.parseInt(splitKey[0]);
					adv=splitKey[1];
					C_Order_ID=Integer.parseInt(splitKey[2]);
				}
				else
					C_BPartner_ID=Integer.parseInt(key);
				
				ArrayList all_list=(ArrayList)hm.get(key);
				BigDecimal payTotal=(BigDecimal)all_list.get(2);
				ArrayList billChecklist=(ArrayList)all_list.get(0);
				ArrayList invlist=(ArrayList)all_list.get(1);
				totalUnAllocatedAmt=Env.ZERO;
									
				MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
				for (int i=0; i<invlist.size(); i++)
				{										
					Vector line1=(Vector)invlist.get(i);
					if(line1 == null || line1.size()<= 0)
						continue;
					for(int j=0; j<line1.size(); j++)
					{
						Vector line=(Vector)line1.get(j);
						
						if(line == null || line.size()<= 0)
							continue;
						int invID=(Integer)line.get(0);
						BigDecimal payamt=(BigDecimal)line.get(1);
						BigDecimal writeOffAmt=Env.ZERO;

						MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());
						
						BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
						
						BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
						totalUnAllocatedAmt=totalUnAllocatedAmt.add(ununallocatedAmt); //=====added on 2020-01-23

						int invOrg_id=invOrgCheckWithGivenOrg(invID);
						MOrg org1=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
						
						if(invOrg_id <= 0){
							FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org1.getName());
							isEntered = false;
							return;
						}
					}
					/*int invID=(Integer)line.get(0);
					BigDecimal payamt=(BigDecimal)line.get(1);
					BigDecimal writeOffAmt=Env.ZERO;

					MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());
					
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					
					BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					totalUnAllocatedAmt=totalUnAllocatedAmt.add(ununallocatedAmt); //=====added on 2020-01-23

					int invOrg_id=invOrgCheckWithGivenOrg(invID);
					MOrg org1=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
					
					if(invOrg_id <= 0){
						FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org1.getName());
						isEntered = false;
						return;
					}*/
				
				}
				if(adv.equals("") && totalUnAllocatedAmt.compareTo(payTotal)<0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Payment amount can not be greater than total unallocated amount of all Invoices added in those bill of BP "+bp.getValue()+"-"+bp.getName()
					+" </br> Total UnAllocated Amount = "+totalUnAllocatedAmt
					+" </br> Total Payment Amount = "+payTotal);
					isEntered = false;
					return;
				}
			}
			//====End by shusmita
			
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

	private void cmd_save() throws Exception {
		
		HashMap smsMap=new HashMap();
		
		Boolean iscommit=true;
		iscommit=true;
		info = "";
		Long beginTine = (new java.util.Date()).getTime();
		int year=(new java.util.Date()).getYear()+1900;
		String toBank="";
		
		X_T_Bill_InvFinancing binv1=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,null);
		if(!binv1.getDocStatus().equals(binv1.DOCSTATUS_Drafted)) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed.");
			isEntered = false;
			return;
		}
		
		int Withholding_Tax_ID=getWithholding_Tax();
		if(Withholding_Tax_ID<1) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding Tax Payable- Vendors Service Product Not Found");
			isEntered = false;
			return;
		}
		
		/**
		 * Shusmita added for check Withholding VAT Payable-Vendors
		 * Date 2023-03-19
		 */
		int Withholding_VAT_ID=getWithholding_VAT();
		if(Withholding_VAT_ID<1) {
			FDialog.error(m_WindowNo, form, "FillMandatory", "Withholding VAT Payable-Vendors Service Product Not Found");
			isEntered = false;
			return;
		}
		//Shusmita end
		
		int writeOff_charge_id=0;
		if(binv1.getBill_Payment_Type().equals("Invoice Financing WHT-Bank"))
		{
			writeOff_charge_id=getCharge("Bad Debts Expenses") ; //("Bad Debt Write Off"); changed on 2023-09-04 by shusmita
			if(writeOff_charge_id <= 0){
				FDialog.error(m_WindowNo, form, "Error","No Charge Found with name Bad Debt Expenses.");
				return;
			}
		}
		
		//================Added by shusmita
		HashMap hm=new HashMap();
		BigDecimal totalUnAllocatedAmt=Env.ZERO; //=====added on 2020-01-23

		for(int i=0;i<m_selectionList.size();i++){
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int billCheck_ID=(Integer)bill_List.get(i);	
				
				MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,null);
				
				//====Added by shusmita on 2021-04-04
				Vector invLine=getBillInvoice(billCheck_ID);
				String key=""+billCheck.getC_BPartner_ID();
				BigDecimal payamt=billCheck.getnet_payable();
				
				if(billCheck.isAdvancePayment()) {
					key=key+"-Adv";
					if(billCheck.getC_Order_ID() > 0)
						key=key+"-"+billCheck.getC_Order_ID();
					else
						key=key+"-"+0;
				}

				if(hm.containsKey(key))
				{
					ArrayList all_list=(ArrayList)hm.get(key);
					BigDecimal payTotal=((BigDecimal)all_list.get(2)).add(payamt);
					ArrayList billChecklist=(ArrayList)all_list.get(0);
					ArrayList invlist=(ArrayList)all_list.get(1);

					billChecklist.add(billCheck_ID);
					invlist.add(invLine);
					
					all_list.clear();
					
					all_list.add(billChecklist);
					all_list.add(invlist);
					all_list.add(payTotal);
					
					hm.put(key,all_list);
				}else{
					ArrayList all_list=new ArrayList();
					ArrayList billChecklist=new ArrayList();
					billChecklist.add(billCheck_ID);
					ArrayList invlist=new ArrayList();
					invlist.add(invLine);
					
					all_list.add(billChecklist);
					all_list.add(invlist);
					all_list.add(payamt);
					
					hm.put(key,all_list);
				}
				//====End by shusmita on 2021-04-04
			
			}
		}
		Iterator iterator1 = hm.keySet().iterator(); 
		while( iterator1. hasNext() )
		{			
			
			String key = (String)iterator1.next();
			
			int C_BPartner_ID=0;
			String adv="";
			int C_Order_ID = 0;
			
			if(key.contains("-")) {
				String splitKey[] =key.split("-");
				C_BPartner_ID=Integer.parseInt(splitKey[0]);
				adv=splitKey[1];
				C_Order_ID=Integer.parseInt(splitKey[2]);
			}
			else
				C_BPartner_ID=Integer.parseInt(key);
			
			//int C_BPartner_ID=(Integer)iterator1.next();
			
			ArrayList all_list=(ArrayList)hm.get(key);
			BigDecimal payTotal=(BigDecimal)all_list.get(2);
			ArrayList billChecklist=(ArrayList)all_list.get(0);
			ArrayList invlist=(ArrayList)all_list.get(1);
			totalUnAllocatedAmt=Env.ZERO;
								
			MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
			for (int i=0; i<invlist.size(); i++)
			{										
				Vector line1=(Vector)invlist.get(i);
				if(line1 == null || line1.size()<= 0)
					continue;
				for(int j=0; j<line1.size(); j++)
				{
					Vector line=(Vector)line1.get(j);
					
					if(line == null || line.size()<= 0)
						continue;
					
					int invID=(Integer)line.get(0);
					BigDecimal payamt=(BigDecimal)line.get(1);
					BigDecimal writeOffAmt=Env.ZERO;

					MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());
					
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					
					BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					totalUnAllocatedAmt=totalUnAllocatedAmt.add(ununallocatedAmt); //=====added on 2020-01-23

					int invOrg_id=invOrgCheckWithGivenOrg(invID);
					MOrg org1=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
					
					if(invOrg_id <= 0){
						FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org1.getName());
						isEntered = false;
						return;
					}
				}
				/*int invID=(Integer)line.get(0);
				BigDecimal payamt=(BigDecimal)line.get(1);
				BigDecimal writeOffAmt=Env.ZERO;

				MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());
				
				BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				
				BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				totalUnAllocatedAmt=totalUnAllocatedAmt.add(ununallocatedAmt); //=====added on 2020-01-23

				int invOrg_id=invOrgCheckWithGivenOrg(invID);
				MOrg org1=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
				
				if(invOrg_id <= 0){
					FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org1.getName());
					isEntered = false;
					return;
				}*/
			
			}
			if(adv.equals("") && totalUnAllocatedAmt.compareTo(payTotal)<0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Payment amount can not be greater than total unallocated amount of all Invoices added in those bill of BP "+bp.getValue()+"-"+bp.getName()
				+" </br> Total UnAllocated Amount = "+totalUnAllocatedAmt
				+" </br> Total Payment Amount = "+payTotal);
				isEntered = false;
				return;
			}
		}
		//====End by shusmita
		
		
		Timestamp DateAcct=Env.getContextAsDate(Env.getCtx(), "#Date");
		
		int T_Bill_InvFinance_ID=0;
		String paymentDocNo_str_All=""; 
		String paymentID_str_All=""; 
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WEditWBillInvoiceFinancing"), true);
			System.out.println("WCreateBillPayment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,get_TrxName());
				binv.setDocStatus(binv.DOCSTATUS_Completed);	
				binv.setPaymentAmt(PaymentAmt);
				
				if(!binv.save()) {
					info=info+"<br><font color=red> @ERROR@ Bill Invoice Financing could not be saved.</font>";
					iscommit=false;
				}
				else {
					info=info+"<br><font color=blue> Bill Invoice Financing Number : "+binv.getValue()+", ID : "+binv.getT_Bill_InvFinancing_ID()+".</font>";
					T_Bill_InvFinance_ID=binv.getT_Bill_InvFinancing_ID();
					//HashMap hm=new HashMap();
					
					for(int i=0;i<m_selectionList.size() && iscommit==true;i++){
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							int billCheck_ID=(Integer)bill_List.get(i);	
							
							MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,get_TrxName());
							billCheck.setT_Bill_InvFinancing_ID(binv.getT_Bill_InvFinancing_ID());
							
							//====Added by shusmita on 2021-04-04
							/*Vector invLine=getBillInvoice(billCheck_ID);
							int key=billCheck.getC_BPartner_ID();
							BigDecimal payamt=billCheck.getnet_payable();
							
							if(hm.containsKey(key))
							{
								ArrayList all_list=(ArrayList)hm.get(key);
								BigDecimal payTotal=((BigDecimal)all_list.get(2)).add(payamt);
								ArrayList billChecklist=(ArrayList)all_list.get(0);
								ArrayList invlist=(ArrayList)all_list.get(1);

								billChecklist.add(billCheck_ID);
								invlist.add(invLine);
								
								all_list.add(billChecklist);
								all_list.add(invlist);
								all_list.add(payamt);
								
								hm.put(key,all_list);
							}else{
								ArrayList all_list=new ArrayList();
								ArrayList billChecklist=new ArrayList();
								billChecklist.add(billCheck_ID);
								ArrayList invlist=new ArrayList();
								invlist.add(invLine);
								
								all_list.add(billChecklist);
								all_list.add(invlist);
								all_list.add(payamt);
								
								hm.put(key,all_list);
							}*/
							//====End by shusmita on 2021-04-04
						
							if(!billCheck.save()){
								info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
								iscommit=false;
							}
							else {
								//info=info+" Bill No : "+billCheck.getBill_Number()+" updated successfully.";
							}
						}else {
							int billCheck_ID=(Integer)bill_List.get(i);	
							
							MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,get_TrxName());
							billCheck.setT_Bill_InvFinancing_ID(0);
														
							if(!billCheck.save()){
								info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
								iscommit=false;
							}
							else {
								//info=info+" Bill No : "+billCheck.getBill_Number()+" updated successfully.";
							}
						}
					}
					
					//=====Added by shusmita on 04-04-2021 to Create Payment and Allocation for each bp
					
					smsMap.clear();
					
					Iterator iterator = hm.keySet().iterator(); 
					while( iterator. hasNext() )
					{
						boolean isHeaderSave=false;
						MAllocationHdr alloc=null;
						
						//int C_BPartner_ID=(Integer)iterator.next();
						
						String key = (String)iterator.next();
						
						int C_BPartner_ID=0;
						String adv="";
						int C_Order_ID = 0;
						
						if(key.contains("-")) {
							String splitKey[] =key.split("-");
							C_BPartner_ID=Integer.parseInt(splitKey[0]);
							adv=splitKey[1];
							C_Order_ID=Integer.parseInt(splitKey[2]);
						}
						else
							C_BPartner_ID=Integer.parseInt(key);
						
						ArrayList all_list=(ArrayList)hm.get(key);
						BigDecimal payTotal=(BigDecimal)all_list.get(2);
						ArrayList billChecklist=(ArrayList)all_list.get(0);
						ArrayList invlist=(ArrayList)all_list.get(1);
											
						MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
				
						boolean IsReceipt=false;
						String paymentDocNo_str=""; 
						
						//=====Added on 2021-09-12 by Shusmita
						BigDecimal whtAmt  = Env.ZERO;
						MPayment wht_pay=null;
						
						//==========Added on 2022-08-10 by Shusmita===========
						for (int i=0; i<billChecklist.size() ; i++)
						{
							int T_Bill_Checking_ID = (Integer)billChecklist.get(i);
							X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
							//=========Added on 2022-08-28 by shusmita .add(billCheck.getDeductedTaxAmount())
							whtAmt=whtAmt.add(billCheck.getsDeductedTaxAmount().add(billCheck.getDeductedTaxAmount()));
						}
						
						//==========End on 2022-08-10
						
						if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank"))
						{
							
							//===========Blocked by Shusmita on 2022-06-27
							/*BigDecimal whPercent=binv.getwhtAmt(); //new BigDecimal(3);
							whtAmt =payTotal.multiply(whPercent).divide(Env.ONEHUNDRED,0,BigDecimal.ROUND_HALF_UP);
							payTotal=payTotal.subtract(whtAmt);*/
							
							//==========Blocked on 2022-08-10 by Shusmita
							//whtAmt=binv.getwhtAmt(); //=====Added by Shusmita on 2022-06-27
							
							//==========End by Shusmita
							
							whtAmt=whtAmt.setScale(0,BigDecimal.ROUND_HALF_UP);
							
							if(whtAmt.compareTo(Env.ZERO) > 0) {
								wht_pay=new MPayment(Env.getCtx(), 0, get_TrxName());
								wht_pay.setAD_Org_ID(binv.getAD_Org_ID());	
								wht_pay.setIsReceipt(IsReceipt);
								wht_pay.setC_BPartner_ID(C_BPartner_ID);
								wht_pay.setDocStatus(wht_pay.DOCSTATUS_Drafted);
								wht_pay.setDocAction(wht_pay.DOCACTION_Complete);
								wht_pay.setDateAcct(DateAcct);
								wht_pay.setDateTrx(DateAcct);
								
								wht_pay.setC_BankAccount_ID(binv.getC_BankAccount_ID());
								wht_pay.setAD_OrgTrx_ID(binv.getAD_Org_ID()); 
								wht_pay.setDescription("Automatic WHT-Bank Payment Creation From "+binv.getBill_Payment_Type()
										+ "|"+binv.getT_Bill_InvFinancing_ID()+"|"+binv.getValue());
								wht_pay.setC_Currency_ID(322); //BDT
								wht_pay.setPayAmt(whtAmt);
						
								if(!adv.equals("") && C_Order_ID > 0){
									wht_pay.setC_Order_ID(C_Order_ID); 
								}
								
								boolean isSaveSO=wht_pay.save();
								
								
								if(!isSaveSO)
								{
									iscommit=false;
									info=info+"\n<font color=red size=3>Error : WHT Payment not saved.<font>";
								}
								
								boolean isProcessed=false;
								if(iscommit !=false){
									isProcessed=wht_pay.processIt(wht_pay.DOCACTION_Complete);
									if(isProcessed && iscommit !=false)
									{
										wht_pay.setDocStatus("CO");
										boolean isInvSave=wht_pay.save();
										if(isInvSave == false){
											iscommit=false;
											info=info+"\n<font color=red size=3>Error : WHT Payment not updated.<font>";
										}
									}
									else {
										iscommit=false;
										info=info+"\n<font color=red size=3>Error : WHT Payment not Completed.<font>";
									}
								}
							}
						}
						//====End
																	
						MPayment pay=new MPayment(Env.getCtx(), 0, get_TrxName());
						pay.setAD_Org_ID(binv.getAD_Org_ID());	
						pay.setIsReceipt(IsReceipt);
						pay.setC_BPartner_ID(C_BPartner_ID);
						pay.setDocStatus(pay.DOCSTATUS_Drafted);
						pay.setDocAction(pay.DOCACTION_Complete);
						pay.setDateAcct(DateAcct);
						pay.setDateTrx(DateAcct);
						
						pay.setC_BankAccount_ID(binv.getC_BankAccount_ID());
						pay.setAD_OrgTrx_ID(binv.getAD_Org_ID()); 
						pay.setDescription("Automatic Payment Creation From "+binv.getBill_Payment_Type()
								+ "|"+binv.getT_Bill_InvFinancing_ID()+"|"+binv.getValue());
						pay.setC_Currency_ID(322); //BDT
						pay.setPayAmt(payTotal);
				
						if(!adv.equals("") && C_Order_ID > 0){
							pay.setC_Order_ID(C_Order_ID); 
						}
						
						boolean isSaveSO=pay.save();
						
						
						if(!isSaveSO)
						{
							iscommit=false;
							info=info+"\n<font color=red size=3>Error : Payment not saved.<font>";
						}
						else
						{
							String sms="";
							paymentDocNo_str=pay.getDocumentNo();
							sms=paymentDocNo_str+" Payment Id:"+pay.get_ID();
							if(paymentDocNo_str_All.equals("")){
								paymentDocNo_str_All=paymentDocNo_str;
							}
							else{
								paymentDocNo_str_All=paymentDocNo_str_All+","+paymentDocNo_str;
							}
							

						}			
						
						boolean isProcessed=false;
						BigDecimal paidAmt=payTotal;
						BigDecimal totalpaidAmt=payTotal.add(whtAmt);
						if(iscommit !=false){
							isProcessed=pay.processIt(pay.DOCACTION_Complete);
							if(isProcessed && iscommit !=false)
							{
								pay.setDocStatus("CO");
								boolean isInvSave=pay.save();
								if(isInvSave != false){
									HashMap billAmt_map=new HashMap();
									for (int i=0; i<invlist.size()&&totalpaidAmt.compareTo(Env.ZERO)>0 ; i++) //paidAmt
									{	
										Vector line1=(Vector)invlist.get(i);
										if(line1 == null || line1.size()<= 0)
											continue;
									
										for(int j=0; j<line1.size(); j++)
										{
											Vector line=(Vector)line1.get(j);
											
											if(line == null || line.size()<= 0)
												continue;
										
											int invID=(Integer)line.get(0);
											BigDecimal payamt=(BigDecimal)line.get(1);
											BigDecimal invPayamt=payamt;
											BigDecimal writeOffAmt=Env.ZERO;
											
											//====For TDS 
											BigDecimal TDSAmt=(BigDecimal)line.get(2);
											int X_T_Bill_MR_ID=(Integer)line.get(3);
											int billCheck_ID=(Integer)line.get(4);
											if(!binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank"))
											{
												if(invID>0 && X_T_Bill_MR_ID>0 && TDSAmt.signum()!=0) {
													boolean isCR=CreateInvoice(X_T_Bill_MR_ID,invID,TDSAmt,Withholding_Tax_ID,billCheck_ID,"TDS");
													if(isCR == false)
													{
														iscommit=false;
														info=info+"\n<font color=red size=3>Error : CR Memo For Tax Not Saved.\n";
													}
													
													//====Added by Shusmita on 2023-03-19 For VDS
													X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
													if(invID>0 && X_T_Bill_MR_ID>0 && blmr.getVDS_Amt().signum()!=0) {
														isCR=CreateInvoice(X_T_Bill_MR_ID,invID,blmr.getVDS_Amt(),Withholding_VAT_ID,billCheck_ID,"VDS");
														if(isCR == false)
														{
															iscommit=false;
															info=info+"\n<font color=red size=3>Error : CR Memo For VDS Not Saved.\n";
														}
													}
													
												}
											}
											
											//===End
		
											MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());
											
											BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
	
											if(!binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank"))												
												payamt=payamt.subtract(TDSAmt);
											else
												invPayamt=payamt.add(TDSAmt);
											
											if(payamt.compareTo(Env.ZERO) <= 0){
												continue;
											}
											
											//===========added on 2021-09-14
											if(payamt.compareTo(unallocatedAmt) > 0) 
												payamt = unallocatedAmt;
											
											/*if(payamt.compareTo(unallocatedAmt) > 0) 
												payamt = unallocatedAmt;
	
											if(payamt.compareTo(paidAmt) >= 0){
												payamt = paidAmt;
												paidAmt=Env.ZERO;
											}
											else{
												paidAmt=paidAmt.subtract(payamt);
											}*/
											
											boolean isPaidAmtZero=false;
											//BigDecimal t_payAmt=payamt;
											//if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank"))
											//	payamt=payamt.subtract(TDSAmt);
											
											//============Added on 2022-06-12 by Shusmita
											MBillChecking blc= new MBillChecking(Env.getCtx(), billCheck_ID, get_TrxName());
											BigDecimal pay_billAmt=blc.getnet_payable();
											if(binv.getBill_Payment_Type().equals("Invoice Financing WHT-Bank"))
												pay_billAmt=pay_billAmt.add(blc.getsDeductedTaxAmount()).add(blc.getDeductedTaxAmount());
											if(billAmt_map.containsKey(billCheck_ID)) {
												BigDecimal apay_billAmt=(BigDecimal)billAmt_map.get(billCheck_ID);
												//pay_billAmt=pay_billAmt.subtract(apay_billAmt);
												pay_billAmt=apay_billAmt;
											}
											if(payamt.compareTo(pay_billAmt) >= 0) {
												payamt=pay_billAmt;
											}
											
											if(payamt.compareTo(unallocatedAmt) > 0) 
												payamt = unallocatedAmt;
											
											BigDecimal remainBillAmt=pay_billAmt.subtract(payamt);
											if(remainBillAmt.compareTo(Env.ONE) >= 0) {
												if(billAmt_map.containsKey(billCheck_ID)) {
													BigDecimal apay_billAmt=(BigDecimal)billAmt_map.get(billCheck_ID);
													BigDecimal pay_billAmt1=apay_billAmt.add(remainBillAmt);
													billAmt_map.put(billCheck_ID,pay_billAmt1);
												}
												else
													billAmt_map.put(billCheck_ID,remainBillAmt);
											}
											
											//==============End
											BigDecimal remPayAmt=payamt;
											if(paidAmt.compareTo(Env.ZERO) > 0) {
												if(payamt.compareTo(paidAmt) >= 0){
													payamt = paidAmt;
													remPayAmt=remPayAmt.subtract(payamt);
													paidAmt=Env.ZERO;
													isPaidAmtZero=true;
												}
												else{
													paidAmt=paidAmt.subtract(payamt);
													remPayAmt=Env.ZERO;
													isPaidAmtZero=true;
												}
											}
											
											//==========Added on 2022-09-19
											//BigDecimal remInvAmt = invPayamt.subtract(payamt);
											BigDecimal t_payAmt=Env.ZERO;
											if(remPayAmt.compareTo(Env.ONE) >= 0)
											{
												t_payAmt=remPayAmt; //t_payAmt.subtract(payamt);
												if(whtAmt.compareTo(Env.ZERO) > 0 && t_payAmt.compareTo(Env.ZERO) > 0) {
													if(t_payAmt.compareTo(whtAmt) >= 0){
														t_payAmt = whtAmt;
														whtAmt=Env.ZERO;
													}
													else{
														whtAmt=whtAmt.subtract(t_payAmt);
													}
												}
											}
											//==========End on 2022-09-19
											
											//=========+Need to work here
											//==========++2022-06-27
											/*t_payAmt=TDSAmt; //t_payAmt.subtract(payamt);
											if(whtAmt.compareTo(Env.ZERO) > 0 && t_payAmt.compareTo(Env.ZERO) > 0) {
												if(t_payAmt.compareTo(whtAmt) >= 0){
													t_payAmt = whtAmt;
													whtAmt=Env.ZERO;
												}
												else{
													whtAmt=whtAmt.subtract(t_payAmt);
												}
											}*/
											//=========2022-06-27
											
											//======Blocked by Shusmita on 2022-06-27
											/*t_payAmt=t_payAmt.subtract(payamt);
											if(paidAmt.compareTo(Env.ZERO) == 0) {
												if(t_payAmt.compareTo(whtAmt) >= 0){
													t_payAmt = whtAmt;
													whtAmt=Env.ZERO;
												}
												else{
													whtAmt=whtAmt.subtract(t_payAmt);
												}
											}*/
											//====== End Blocked by Shusmita on 2022-06-27
											
											totalpaidAmt=totalpaidAmt.subtract(payamt);
											
											BigDecimal overUnderAmt=unallocatedAmt.subtract(payamt);										
											if((overUnderAmt.abs()).compareTo(Env.ONE) < 0){
												writeOffAmt=overUnderAmt;
												overUnderAmt=Env.ZERO;
											}										
											
											if(!isHeaderSave && iscommit !=false){
												alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
												alloc.setAD_Org_ID(inv.getAD_Org_ID());
												alloc.setC_Currency_ID(322); //BDT
												alloc.setDateAcct(DateAcct);
												alloc.setDateTrx(DateAcct);
												boolean isAllocSave=alloc.save();
												if(isAllocSave){
													isHeaderSave=true;
												}
												else{
													info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
													iscommit=false;
												}
											}
											
											if(isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0
													&& iscommit !=false  && isPaidAmtZero == true){
												MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
												aLine.setAD_Org_ID(inv.getAD_Org_ID());
												aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
												aLine.setC_BPartner_ID(C_BPartner_ID);
												aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
												aLine.setDateTrx(DateAcct);							
												aLine.setC_Payment_ID(pay.getC_Payment_ID());
												aLine.setAmount(payamt.negate());
												aLine.setWriteOffAmt(writeOffAmt.negate());
												aLine.setOverUnderAmt(overUnderAmt.negate());
												if(!aLine.save()){
													info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
													iscommit=false;
												}
												else
												{
													//====For TDS 
													//BigDecimal TDSAmt=(BigDecimal)line.get(2);
													/*int X_T_Bill_MR_ID=(Integer)line.get(3);
													int billCheck_ID=(Integer)line.get(4);
													if(invID>0 && X_T_Bill_MR_ID>0 && TDSAmt.signum()!=0) {
														boolean isCR=CreateInvoice(X_T_Bill_MR_ID,invID,TDSAmt,Withholding_Tax_ID,billCheck_ID);
														if(isCR == false)
														{
															iscommit=false;
															info=info+"\n<font color=red size=3>Error : CR Memo For Tax Not Saved.\n";
														}
													}*/
													
													//===End
												}
											}
											
											//===========Added by Shusmita on 2022-06-27
											if(iscommit !=false && wht_pay != null && wht_pay.getC_Payment_ID() > 0
													&& t_payAmt.compareTo(Env.ZERO) > 0
													&& isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0) 
												{
													//BigDecimal t_overUnderAmt=(unallocatedAmt.subtract(payamt)).subtract(t_payAmt);										
													BigDecimal t_overUnderAmt=(unallocatedAmt.subtract(payamt)).subtract(t_payAmt);										

													BigDecimal t_writeOffAmt=Env.ZERO;
													if((t_overUnderAmt.abs()).compareTo(Env.ONE) < 0){
														t_writeOffAmt=t_overUnderAmt;
														t_overUnderAmt=Env.ZERO;
													}												
													
													MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
													aLine1.setAD_Org_ID(inv.getAD_Org_ID());
													aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
													aLine1.setC_BPartner_ID(C_BPartner_ID);
													aLine1.setC_Invoice_ID(inv.getC_Invoice_ID());
													aLine1.setDateTrx(DateAcct);							
													aLine1.setC_Payment_ID(wht_pay.getC_Payment_ID());
													aLine1.setAmount(t_payAmt.negate());
													aLine1.setWriteOffAmt(t_writeOffAmt.negate());
													aLine1.setOverUnderAmt(t_overUnderAmt.negate());
													if(!aLine1.save()){
														info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
														iscommit=false;
													}
												}
											
											
											//====Added by Shusmita on 2021-10-07 ==again added on 2022-09-19
											
											if((whtAmt.abs()).compareTo(Env.ONE) < 0 && whtAmt.compareTo(Env.ZERO) != 0) {
												BigDecimal p_writeOffAmt=whtAmt.negate();
												
												MAllocationLine pwLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
												pwLine.setAD_Org_ID(wht_pay.getAD_Org_ID());
												pwLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
												pwLine.setC_BPartner_ID(C_BPartner_ID);
												//pwLine.setC_Invoice_ID(inv.getC_Invoice_ID());
												pwLine.setDateTrx(DateAcct);							
												pwLine.setC_Payment_ID(wht_pay.getC_Payment_ID());
												pwLine.setAmount(p_writeOffAmt);
												pwLine.setWriteOffAmt(Env.ZERO);
												pwLine.setOverUnderAmt(Env.ZERO);
												if(!pwLine.save()){
													info=info+"\n<font color=red size=3>Error : Pay WriteOff Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
													iscommit=false;
												}
												if(iscommit != false)
												{
													MAllocationLine pwLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
													pwLine1.setAD_Org_ID(wht_pay.getAD_Org_ID());
													pwLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
													pwLine1.setC_BPartner_ID(C_BPartner_ID);
													//pwLine.setC_Invoice_ID(inv.getC_Invoice_ID());
													pwLine1.setDateTrx(DateAcct);							
													pwLine1.setC_Charge_ID(writeOff_charge_id);
													pwLine1.setAmount(p_writeOffAmt.negate());
													pwLine1.setWriteOffAmt(Env.ZERO);
													pwLine1.setOverUnderAmt(Env.ZERO);
													if(!pwLine1.save()){
														info=info+"\n<font color=red size=3>Error : Pay WriteOff Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
														iscommit=false;
													}
												}
											}
											//====End by Shusmita on 2021-10-07 ==again added on 2022-09-19

											//===End 2022-06-27
											
											//===========Blocked by Shusmita on 27-06-2022
											/*if(iscommit !=false && wht_pay != null && wht_pay.getC_Payment_ID() > 0
												&& paidAmt.compareTo(Env.ZERO) == 0 && t_payAmt.compareTo(Env.ZERO) > 0
												&& isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0) 
											{
												BigDecimal t_overUnderAmt=(unallocatedAmt.subtract(payamt)).subtract(t_payAmt);										
												BigDecimal t_writeOffAmt=Env.ZERO;
												if((t_overUnderAmt.abs()).compareTo(Env.ONE) < 0){
													t_writeOffAmt=t_overUnderAmt;
													t_overUnderAmt=Env.ZERO;
												}										
												
												MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
												aLine1.setAD_Org_ID(inv.getAD_Org_ID());
												aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
												aLine1.setC_BPartner_ID(C_BPartner_ID);
												aLine1.setC_Invoice_ID(inv.getC_Invoice_ID());
												aLine1.setDateTrx(DateAcct);							
												aLine1.setC_Payment_ID(wht_pay.getC_Payment_ID());
												aLine1.setAmount(t_payAmt.negate());
												aLine1.setWriteOffAmt(t_writeOffAmt.negate());
												aLine1.setOverUnderAmt(t_overUnderAmt.negate());
												if(!aLine1.save()){
													info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
													iscommit=false;
												}
											}*/		
											//=====End blocked by shusmita
										}
									}
								}
								else
								{
									iscommit=false;
									info=info+"\n<font color=red size=3>Error : Payment  Not Saved.\n";
								}
							}
							else{
								iscommit=false;
								info=info+"\n<font color=red size=3>Error : Payment :"+pay.getDocumentNo()+" Not Completed.\n";
							}
						}
						
						if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && iscommit){
							String docstatus=alloc.completeIt();
							if(docstatus.equals(alloc.DOCSTATUS_Completed)){
								alloc.setDocStatus(docstatus);
								if(!alloc.save()){
									info=info+"Allocation header not saved";
									iscommit=false;
								}
							}
							else{
								info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
								iscommit=false;
							}
						}
						
						//====Update Bill Document payment Info
						String billCheck_ID=""; //=====For SMS
						for (int i=0; i<billChecklist.size() ; i++)
						{
							int T_Bill_Checking_ID = (Integer)billChecklist.get(i);
							X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
							billCheck.setisPaymentCreated(true);
							billCheck.setC_Payment_ID(pay.getC_Payment_ID());
							if(!billCheck.save()){
								info=info+"\n<font color=red size=3>Error :Bill Checking not updated.</font>";
								iscommit=false;
							}
							
							//=====For SMS
							if(billCheck_ID !=null && !billCheck_ID.equals(""))
								billCheck_ID=billCheck_ID+","+T_Bill_Checking_ID;
							else
								billCheck_ID=""+T_Bill_Checking_ID;
						}
						
						//====Added for SMS on 2021-04-26
						if(smsMap.containsKey(C_BPartner_ID))
						{
							String smsInfo=(String)smsMap.get(C_BPartner_ID);
							String s_payAmt="0";
							String billID="";
							if(smsInfo.contains("|")){
								String splitpart[]=smsInfo.split("\\|");
								s_payAmt=splitpart[0];
								billID=splitpart[1];
							}
							BigDecimal payAmt=new BigDecimal(s_payAmt);
							BigDecimal payAmtTotal=payAmt.add(payTotal);
							if(billID !=null && !billID.equals(""))
								billID=billID+","+billCheck_ID;
							else
								billID=billCheck_ID;
							String newSmSInfo=payAmtTotal+"|"+billID;
							smsMap.put(C_BPartner_ID,newSmSInfo);
						}
						else {
							String smsInfo=payTotal+"|"+billCheck_ID;
							smsMap.put(C_BPartner_ID,smsInfo);
						}
						
						//====End for SMS on 2021-04-26
						
					}
						
					
					//===End
				}
				
				if (iscommit==true) {
					trx.commit();
					//====Send SMS
					String emailMsg="";
					//====blocked SMS Sending Option By Shusmita
					Iterator sms_iterator = smsMap.keySet().iterator(); 
					while( sms_iterator. hasNext() )
					{
						int bPartner_ID = (Integer)sms_iterator.next();
						//int bPartner_ID=Integer.parseInt(key);
					
						String smsInfo=(String)smsMap.get(bPartner_ID);
						String s_payAmt="0";
						String billID="";
						if(smsInfo != null && smsInfo.contains("|")){
							String splitpart[]=smsInfo.split("\\|");
							s_payAmt=splitpart[0];
							billID=splitpart[1];
						}
						BigDecimal actualPayAmt=new BigDecimal(s_payAmt);
						int sms_no=sendConfirmationSMS(bPartner_ID,actualPayAmt,billID,DateAcct);
						MBPartner bp = new MBPartner (Env.getCtx(),bPartner_ID,null);
						if(sms_no > 0){
							emailMsg=emailMsg+"</br> SMS is sent to Business Partner : "+bp.getValue()+"-"+bp.getName()
							+"</br> SMS Text : "+sentSMS;
						}
						else{
							emailMsg=emailMsg+"</br> SMS can not be sent to BP : "+bp.getValue()+"-"+bp.getName()
							+"</br> SMS Text : "+sentSMS;
						}
					}
					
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
						info=info+"</br>"+"Payment Document : "+paymentDocNo_str_All+"</br>"+emailMsg;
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

	

private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; 
//private final String URL = "jdbc:postgresql://172.16.253.240:5433/sms"; 
//private final String URL = "jdbc:postgresql://172.16.253.241:5435/sms_29jan2020"; 
String sentSMS="";
public int sendConfirmationSMS(int bpID,BigDecimal actualPayAmt,String billID,Timestamp DateAcct) throws SQLException{
		
		sentSMS="";
		String mobile_number=" ";
		String type="TRS";
		BigDecimal getTotal=actualPayAmt.setScale(2, BigDecimal.ROUND_HALF_UP);
		Timestamp dateTrx =Env.getContextAsDate(Env.getCtx(), "#Date");
		DateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");
		String  dd1=dateFormat.format(DateAcct);
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,null);
		String poNo="";		
		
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
			sentSMS="BP Mobile No is not correct.";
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
				+ " from T_Bill_MR bmr where T_Bill_Checking_ID in ( " + billID+")"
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
		
		//========== To get PO No and deduction details

		BigDecimal DeductedTaxAmount = Env.ZERO;
		BigDecimal DeductedVatamnt = Env.ZERO;
		BigDecimal DeductedAdvancedamount = Env.ZERO;
		BigDecimal otherAmt	= Env.ZERO;
		String billno="";
		
		PreparedStatement p_pstmt = null;
		ResultSet p_rs = null;
		
		StringBuffer p_sql = new StringBuffer("");
		p_sql = new StringBuffer("");
		p_sql.append("Select sum(DeductedTaxAmount) DeductedTaxAmount, sum(DeductedVatamnt) DeductedVatamnt\n" + 
				"	,sum(DeductedAdvancedamount) DeductedAdvancedamount,sum(Purchase_Amt) otherAmt\n" + 
				"	,array_to_string(ARRAY(Select distinct i.documentno from T_Bill_Checking bm, C_Order i where i.C_Order_ID = bm.C_Order_ID \n" + 
				"	and T_Bill_Checking_ID in ( " + billID+")),',') as po_no\n" + 
				"	,array_to_string(ARRAY(Select distinct Bill_Number from T_Bill_Checking "
				+ " where T_Bill_Checking_ID in (" + billID+")),',') as bill_no\n" + 
				" from T_Bill_Checking "
				+ " where T_Bill_Checking_ID in ( " + billID+")"
				);
		
		try
		{
			p_pstmt = DB.prepareStatement(p_sql.toString(), null);
			p_rs = p_pstmt.executeQuery();
			while (p_rs.next ())
			{
				DeductedTaxAmount=p_rs.getBigDecimal(1);
				DeductedVatamnt=p_rs.getBigDecimal(2);
				DeductedAdvancedamount=p_rs.getBigDecimal(3);
				otherAmt=p_rs.getBigDecimal(4);
				poNo=p_rs.getString(5);
				billno=p_rs.getString(6);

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
			if(DeductedTaxAmount.compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=DeductedTaxAmount.setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=DeductedTaxAmount.subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(DeductedTaxAmount.setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(DeductedTaxAmount.setScale(2,BigDecimal.ROUND_HALF_UP));
				}						
				tax_info=", Deduction AIT "+ amt;
			}
			if(DeductedVatamnt.compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=DeductedVatamnt.setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=DeductedVatamnt.subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(DeductedVatamnt.setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(DeductedVatamnt.setScale(2,BigDecimal.ROUND_HALF_UP));
				}						
				vat_info=", VAT "+amt;
			}
			if(DeductedAdvancedamount.compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=DeductedAdvancedamount.setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=DeductedAdvancedamount.subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(DeductedAdvancedamount.setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(DeductedAdvancedamount.setScale(2,BigDecimal.ROUND_HALF_UP));
				}
				advance_info=", Advance "+ amt;
			}
			if(otherAmt.compareTo(Env.ZERO)>0) {
				BigDecimal floor_no=otherAmt.setScale(0,BigDecimal.ROUND_FLOOR);
				BigDecimal decimal_no=otherAmt.subtract(floor_no);
				DecimalFormat df = new DecimalFormat("#,###");
				String amt=df.format(otherAmt.setScale(0,BigDecimal.ROUND_HALF_UP));
				if(decimal_no.compareTo(Env.ZERO) > 0) {
					 df = new DecimalFormat("#,###.00");
					 amt=df.format(otherAmt.setScale(2,BigDecimal.ROUND_HALF_UP));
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
		
		String sms_text= "Dear Sir, your A/C *** "+getBPBankAcc(bpID)+" credited by BDT "+ total_info 
		+" through BEFTN/RTGS# "+binv.getValue()
		+", on "+ dateFormat.format(DateAcct)
		+", Ref: Bill# "+billno
		+po_info
		+challan
		+inv_info
		+tax_info
		+vat_info
		+advance_info
		+other_info
		+".";
		
		sentSMS=sms_text;
		
		//System.out.println("========SMS  : "+sms_text);
		  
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

private String getBPBankAcc(int bp_ID){

	PreparedStatement pstmt = null;
	ResultSet rs = null;
	int bp_acc_ID=0;
	String AccountNo="";
	
	String sql = "Select RIGHT(AccountNo, 4) from C_BP_BankAccount "
			+ " where isActive='Y' and C_BPartner_ID = "+bp_ID;
	try {
		pstmt = DB.prepareStatement(sql.toString(), null);
		rs = pstmt.executeQuery();
		while (rs.next()) {
			AccountNo=rs.getString(1);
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
	
	return AccountNo;
}

	private int getInv_DocType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='APC' and isActive='Y' and AD_Client_ID="+AD_Client_ID;
			
			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_DocType_ID=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return C_DocType_ID;
	}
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
	
private boolean CreateInvoice(int X_T_Bill_MR_ID,int invID,BigDecimal payAmt,int chargeID,int T_Bill_Checking_ID,String ptype){
		
		X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
		X_T_Bill_MR Bill_MR=new X_T_Bill_MR(Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
		Boolean IsCommit=true;
		X_T_Bill_MR billMr=new X_T_Bill_MR(Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
		MInvoice billInv=new MInvoice(Env.getCtx(),billMr.getC_Invoice_ID(),get_TrxName());
		BigDecimal billInvPayAmt=billMr.getPaymentAmt().subtract(billMr.getallocatedVAT_Amt()).subtract(billMr.getallocatedTax_Amt()).subtract(billMr.getallocatedOther_Amt());
		if(billInvPayAmt.compareTo(Env.ZERO) <= 0)
			return IsCommit;
		
		
		String info="";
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

private BigDecimal getUnAllocatedAmount(int C_Invoice_ID)
{
	BigDecimal alloacted=Env.ZERO;
	
	String sql = " Select (sum(al.amount*(-1)))"
			    +" from 	C_invoice inv"
			    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
			    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
			    +" where inv.C_Invoice_ID="+C_Invoice_ID+" and ah.docstatus in ('CO','CL') ";
	
	ResultSet rs=null;
	PreparedStatement pstmt=null;		
			
	try {
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		rs = pstmt.executeQuery();
		while(rs.next()){
			if(rs.getBigDecimal(1) != null)
				alloacted=rs.getBigDecimal(1);
		}
		
	} catch (SQLException e) {
		e.printStackTrace();
	}
	finally {
		DB.close(rs, pstmt);
		rs = null;
		pstmt = null;
	}
	return alloacted;
}

	private BigDecimal getTaxAmt(int C_Invoice_ID)
	{
		BigDecimal taxAmt=Env.ZERO;
		
		String sql = " Select sum(COALESCE(taxamt,0.0))"
				    +" from C_InvoiceTax inv"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID
				    +" and processed ='Y' and C_Tax_ID > 0 ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					taxAmt=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return taxAmt;
	}
	private Vector getBillInvoice(int billid) {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Vector line1 = new Vector();

		String sql = "Select blmr.C_Invoice_ID"
				+ ",coalesce(PaymentAmt,0)-(coalesce(allocatedVAT_Amt,0)+coalesce(allocatedTax_Amt,0)+coalesce(allocatedOther_Amt,0)+coalesce(blmr.allocatedSD_Amt,0)) "
				+" ,coalesce(TDS_Amt,0) TDS_Amt,blmr.T_Bill_MR_ID "
				+ "from T_Bill_Checking bl "
				+ "Join T_Bill_MR blmr on (bl.T_Bill_Checking_ID = blmr.T_Bill_Checking_ID) "
				+ "where blmr.C_Invoice_ID is not null and blmr.C_Invoice_ID > 0 and paymentamt > 0 "
				+ "and bl.T_Bill_Checking_ID = " + billid + " ";

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				line.add(rs.getBigDecimal(3));
				line.add(rs.getInt(4));
				line.add(billid);
				line1.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return line1;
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
		
		/*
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
		*/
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

	private void reject_invFinancing() {


		Boolean iscommit=true;
		iscommit=true;
		info = "";
		
		int T_Bill_InvFinance_ID=0;
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WBillInvoiceFinancing"), true);
			System.out.println("WCreateBillPayment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				X_T_Bill_InvFinancing binv=new X_T_Bill_InvFinancing(Env.getCtx(),T_Bill_InvFinancing_ID,get_TrxName());
				binv.setDocStatus(binv.DOCSTATUS_Invalid);	
				
				if(!binv.save()) {
					info=info+"<br><font color=red> @ERROR@ Bill Invoice Financing could not update.</font>";
					iscommit=false;
				}
				else {
					info=info+"<br><font color=blue> Bill Invoice Financing Number : "+binv.getValue()+", ID : "+binv.getT_Bill_InvFinancing_ID()+" rejected .</font>";
					T_Bill_InvFinance_ID=binv.getT_Bill_InvFinancing_ID();
					for(int i=0;i<m_selectionList.size() && iscommit==true;i++){
						
							int billCheck_ID=(Integer)bill_List.get(i);	
							
							MBillChecking billCheck=new MBillChecking(Env.getCtx(),billCheck_ID,get_TrxName());
							billCheck.setT_Bill_InvFinancing_ID(0);
														
							if(!billCheck.save()){
								info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
								iscommit=false;
							}
							else {
								//info=info+" Bill No : "+billCheck.getBill_Number()+" updated successfully.";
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
					}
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
					*/
					FDialog.info(m_WindowNo, form, "info", info );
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
	
	private int getCharge(String chName)
	{
		int charge_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " Select C_Charge_ID from C_Charge "
				+ " where isActive='Y' and name like '"+chName+"' "
						+ " and ad_client_id="+AD_Client_ID;

		
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				charge_ID=rs.getInt(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return charge_ID;
	}
}
