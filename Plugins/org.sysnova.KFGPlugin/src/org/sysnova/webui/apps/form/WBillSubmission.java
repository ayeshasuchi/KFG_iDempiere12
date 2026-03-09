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
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MUser;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.model.X_T_Bill_MR;
import org.compiere.process.ProcessInfo;

import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.BillSubmission;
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

public class WBillSubmission extends BillSubmission implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

private CustomForm form = new CustomForm();
int m_WindowNo=form.getWindowNo();

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WBillSubmission.class);

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList challanList = new ArrayList();

	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	String trxName = "WBillSubmission"; 
	private int AD_Org_ID = 0;
	private int C_BPartner_ID = 0;
	boolean isEmployee = false;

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
	private Label advancePaymentLabel = new Label("Advance Payment");
	private Checkbox advancePaymentField = new Checkbox();
	
	private Label withoutPoLabel = new Label("Without PO");
	private Checkbox withoutPoBox = new Checkbox();
	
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

	private Label supplierChallanLabel = new Label("Supplier Challan");
	private Listbox supplierChallanField = new Listbox();
	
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
	
	private Label expectedPayDateLabel = new Label("Expected Payment Date");
	private WDateEditor  expectedPayDateField = new WDateEditor();
	
	private Label bpartnerLabel = new Label("Employee/Supplier");
	private WSearchEditor bpartnerSearch = null;
	
	//============================ Header Part Challan Info============================

	private Label challanLabel = new Label("Challan No");
	private Textbox challanField = new Textbox();

	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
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

	int orgID = 0;
	int T_Bill_Checking_ID = 0;
	
	
	private Groupbox BtnGroupbox = new Groupbox();
	Button attachmentBtn=null;
	
	private Label gcClosingLabel = new Label("GC Closing");
	private Checkbox gcClosingField = new Checkbox();

	public WBillSubmission() {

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
		
		//====Added on 2024-03-25 by Shusmita
		row1.appendCellChild(gcClosingLabel.rightAlign(),1);
		row1.appendCellChild(gcClosingField,1);
		gcClosingLabel.setStyle("font-weight:bold");
		gcClosingField.setChecked(false);
		gcClosingField.addActionListener(this);
		//====End by Shusmita
		
		row1.appendCellChild(advancePaymentLabel.rightAlign(),1);
		row1.appendCellChild(advancePaymentField,1);
		advancePaymentLabel.setStyle("font-weight:bold");
		advancePaymentField.setChecked(false);
		advancePaymentField.addActionListener(this);
		
		row1.appendCellChild(withoutPoLabel.rightAlign(),1);
		row1.appendCellChild(withoutPoBox,1);
		withoutPoLabel.setStyle("font-weight:bold");
		withoutPoBox.setChecked(false);
		withoutPoBox.addActionListener(this);
		
		row1.appendCellChild(purchaseNoLabel.rightAlign(),1);
		row1.appendCellChild(purchaseNoField,4);
		purchaseNoLabel.setStyle("font-weight:bold");
		purchaseNoField.addEventListener(Events.ON_CHANGE, this);
		purchaseNoField.addEventListener(Events.ON_OK, this);

		row1.appendCellChild(pOrgLabel .rightAlign(),1);
		//row1.appendChild(pOrgField); //=======Blocked by shusmita on 04-08-2019
		row1.appendCellChild(orgField.getComponent(),5);
		pOrgLabel.setStyle("font-weight:bold");

		row1.appendCellChild(bpLabel .rightAlign(),1);
		row1.appendCellChild(bpField,2);
		bpLabel.setStyle("font-weight:bold");

		row1.appendCellChild(dateOrderLabel.rightAlign(),1);
		row1.appendCellChild(dateOrderField,2);
		dateOrderLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(poTotalLabel.rightAlign(),1);
		row1.appendCellChild(poTotalField,2);
		poTotalLabel.setStyle("font-weight:bold");

		grpHeaderPanel.appendChild(caption);
		
		Caption title = new Caption("Bill Submission Info");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);
		
		productColRow = productRows.newRow();
		
//		productColRow.setSpans("1,1,1,1,1,1,1,3");
		productColRow.setStyle("background:#F5F5F5");
		
		productColRow.appendCellChild(bpartnerLabel.rightAlign(),1);
		productColRow.appendCellChild(bpartnerSearch.getComponent(),2);
		//expectedPayDateField.setReadWrite(false);
		bpartnerSearch.setVisible(false);
		
		productColRow.appendCellChild(billNoLabel.rightAlign(),1);
		productColRow.appendCellChild(billNoField,2);
		billNoField.addEventListener(Events.ON_CHANGE, this);
		billNoField.addEventListener(Events.ON_OK, this);

		productColRow.appendCellChild(billSubmitDateLabel.rightAlign(),1);
		productColRow.appendCellChild(billSubmitDateField.getComponent(),1);
		billSubmitDateField.setReadWrite(false);

		productColRow.appendCellChild(expectedPayDateLabel.rightAlign(),1);
		productColRow.appendCellChild(expectedPayDateField.getComponent(),1);
		expectedPayDateField.setReadWrite(false);

		productColRow = productRows.newRow();
		
		productColRow.appendCellChild(supplierChallanLabel.rightAlign(),1);
		productColRow.appendCellChild(supplierChallanField,2);
		
		supplierChallanField.setRows(1);
		supplierChallanField.setMold("select");
		supplierChallanField.setStyle("width:100px");
		KeyNamePair[] supplierChallanPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Submitted"));
		list.add(new KeyNamePair(2, "Not Submitted")); //Applicable
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        supplierChallanPair=retValue;

		for (int i = 0; i < supplierChallanPair.length; i++)
		{
			supplierChallanField.appendItem(supplierChallanPair[i].getName(), supplierChallanPair[i]);
		}
		supplierChallanField.addActionListener(this);
		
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

		/*productColRow.appendChild(taxDeductionLabel.rightAlign());
		productColRow.appendChild(taxDeductionField);
		
		taxDeductionField.setRows(1);
		taxDeductionField.setMold("select");
		taxDeductionField.setStyle("width:100px");
		KeyNamePair[] taxDeductionPair = null ;
		taxDeductionPair=retValue;

		for (int i = 0; i < taxDeductionPair.length; i++)
		{
			taxDeductionField.appendItem(taxDeductionPair[i].getName(), taxDeductionPair[i]);
		}
		taxDeductionField.addActionListener(this);*/

		//productColRow = productRows.newRow();

		int user_id=Env.getAD_User_ID(Env.getCtx());
		MUser usr=new MUser(Env.getCtx(),user_id,null);
		
		productColRow.appendCellChild(submittedByLabel.rightAlign(),1);
		productColRow.appendCellChild(submittedByField,1);
		submittedByField.setValue(usr.getName());
		
		productColRow.appendCellChild(billAmountLabel.rightAlign(),1);
		productColRow.appendCellChild(billAmountField.getComponent(),1);
		
		//============Added on 06-03-2019 by Shusmita
	//	productColRow.appendChild(attachmentLabel.rightAlign());
	//	productColRow.appendChild(attachmentField);
		
		/*productColRow.appendChild(challanLabel.rightAlign());
		productColRow.appendChild(challanField);
		challanField.addEventListener(Events.ON_CHANGE, this);*/
		
		Caption title1 = new Caption("Challan");
		grpIssuePanel.getChildren().clear();
		grpIssuePanel.appendChild(title1);

		grpIssuePanel.appendChild(issueDataListPanel);
		grpIssuePanel.setStyle("height:98%; width:100%; overflow:auto");
		grpIssuePanel.appendChild(issueProductLayout);
		
		issueProductColRow =  issueProductRows.newRow();
		
		issueProductColRow.appendCellChild(challanLabel.rightAlign(),1);
		issueProductColRow.appendCellChild(challanField,1);
		challanField.addEventListener(Events.ON_CHANGE, this);
		challanField.addEventListener(Events.ON_OK, this);

		//productColRow.appendChild(confirmLabel.rightAlign());
		//productColRow.appendChild(confirmField);
		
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
		
		grpbillInfo.setStyle("height:25%; width:98%; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);
		
		grpIssuePanel.setStyle("height:17%; width:98%;  top:30%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		form.appendChild(grpIssuePanel);
		
		grpReceivePanel.setStyle("height:30%; width:98%;top:50%; background:#FDF5E6 ;overflow:auto");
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
		
		if(source == purchaseNoField){
			String po_no=purchaseNoField.getValue();
			//Ayesha
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			//Ayesha
			String sql=" Select C_Order_ID from C_Order " +
					" where documentno='"+po_no+"'" +
					" And isSoTrx='N' and docstatus in ('CO','CL')";;
			try {
				//Ayesha
				/*PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();*/
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				//Ayesha
				while (rs.next()) {
		
					C_Order_ID=rs.getInt(1);
				}
				//Ayesha
				/*rs.close();
				pstmt.close();*/
				
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql.toString(), e1);
			}
			//Ayesha
			finally {
				DB.close(rs, pstmt);
				rs = null;
				pstmt = null;
			}
			//Ayesha
			if(C_Order_ID > 0){
				MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
				
				MBPartner bp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
				MOrg org=new MOrg (Env.getCtx(),ordr.getAD_Org_ID(),null);
				Timestamp submitDate=(Timestamp)billSubmitDateField.getValue();
				Timestamp expectDate=null;
				
				if(bp.getC_PaymentTerm_ID() > 0){
					MPaymentTerm pterm=new MPaymentTerm(Env.getCtx(),bp.getC_PaymentTerm_ID(),null);
					expectDate=new Timestamp(submitDate.getTime()+(pterm.getNetDays() * 24 * 60 * 60 * 1000));

				}
				else{
					expectDate=new Timestamp(submitDate.getTime()+(10 * 24 * 60 * 60 * 1000));
				}
				
				pOrgField.setValue(org.getName());
				orgField.setValue(ordr.getAD_Org_ID());//===========Added by Shusmita on 04-08-2019 
				bpField.setValue(bp.getValue()+"-"+bp.getName());
				dateOrderField.setValue(""+ordr.getDateOrdered());
				poTotalField.setValue(""+ordr.getGrandTotal());
				expectedPayDateField.setValue(expectDate);
				
				//==================+Added by Shusmita on 27-03-2019 for advance payment
				if(advancePaymentField.isChecked()){
					getAdvPercentage(C_Order_ID);

					if(C_PaySchedule_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error","No Payment Term Schedule found for this Purchase Order Payment term.");
						return;
					}
					if(advPercentage.compareTo(Env.ZERO) <= 0){
						FDialog.error(m_WindowNo, form, "Error","Advance Amount Percentage of PO Payment Term Schedule ("+advAmountNo+") is less than or equal to ZERO.");
						return;
					}
					
					BigDecimal billAmt=(ordr.getGrandTotal().multiply(advPercentage)).divide(Env.ONEHUNDRED,2,BigDecimal.ROUND_HALF_UP);
					
					/****Added on 09-05-2019 for not allowing advance payment more than 50% of po value
					 **** Changed on 2019-10-07 from 50% to 75% 
					 * ***** Changed on 2019-12-23 from 75% to 100% 
					 * */

					BigDecimal givenAdvAmt=getAdvancePayment();
					BigDecimal totalAdvAmt=givenAdvAmt.add(billAmt);
					BigDecimal FiftyPercentOfPOAmt=(ordr.getGrandTotal().multiply(new BigDecimal(100))).divide(Env.ONEHUNDRED,2,BigDecimal.ROUND_HALF_UP);
					
					if(totalAdvAmt.compareTo(FiftyPercentOfPOAmt) > 0){
						FDialog.error(m_WindowNo, form, "Error","Total Advance Amount can not be greater than 100% of total PO Value.</br> [Total AdvAmt with this Bill : "+totalAdvAmt+" ]");
						return;
					}
					//===========End

					billAmountField.setValue(billAmt);
					billAmountField.setReadWrite(false);
					
				}
	
			}
			else{
				FDialog.error(m_WindowNo, form, "Error","Enter valid Purchase Order.");
				purchaseNoField.setValue("");
				return;
			}
		}
		else if(source == billNoField){
			String bill_no=billNoField.getValue();
			MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);

			int bill_check_id=0;
			//Ayesha
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			
			String sql=" Select T_Bill_Checking_ID from T_Bill_Checking " +
					" where bill_number='"+bill_no+"'" + //===========reSubmit='N' and
					" And C_BPartner_ID="+ordr.getC_BPartner_ID();
			try {
//Ayesha
				/*PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();*/
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				
				while (rs.next()) {
		
					bill_check_id=rs.getInt(1);
				}
				/*rs.close();
				pstmt.close();*/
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
		else if(source == challanField){
			String challanNo=challanField.getValue();
			
			if(challanList.contains(challanNo)){
				FDialog.error(m_WindowNo, form, "Error","Already added this challan no.");
				return;
			}
			
			if(m_selectionList.size() > 0){
				int slno=1;
				for (int j = 0; j < challanList.size(); j++)
				{
					slno=slno+1;
				}
				if(challanNo != null && !challanNo.equals(""))
					addDisplay(challanNo,slno);
			}
			else{
				addReceiveLines(challanNo);
				addDisplay(challanNo,1);
			}
			challanField.setValue("");
			challanField.setFocus(true);
		}
		else if(source == supplierChallanField){
			supplierChallanCheck_ID=0;								
			ListItem listitemproduct = supplierChallanField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				supplierChallanCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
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
	/*	if(source == taxDeductionField){
			taxCheck_ID=0;								
			ListItem listitemproduct = taxDeductionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				taxCheck_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}*/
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
	
	private void getAdvPercentage(int orderID){
		C_PaySchedule_ID=0;
		advPercentage=Env.ZERO;
		//Ayesha
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " Select sl,C_PaySchedule_ID,coalesce(percentage,0) as percentage from"
				+ " ( "
				+ " Select 	row_number() over(order by C_PaySchedule_ID asc) as sl,C_PaySchedule_ID,ps.percentage "
				+ " from 	C_Order ordr"
				+ " Join C_PaymentTerm pt on (pt.C_PaymentTerm_ID = ordr.C_PaymentTerm_ID)"
				+ " Join C_PaySchedule ps on (ps.C_PaymentTerm_ID = pt.C_PaymentTerm_ID)"
				+ " where 	C_Order_ID="+orderID
				+ " order by C_PaySchedule_ID asc"
				+ " )a"
				+ " left join"
				+ " ("
				+ " Select 	count(T_Bill_Checking_ID) billCount "
				+ " from 	T_Bill_Checking "
				+ " where 	C_Order_ID="+orderID+" and isAdvancePayment='Y' and docstatus not in ('IN') "
				+ " ) b on (1=1)"
				+ " where coalesce(sl)=(coalesce(billCount)+1) ";
		try {
			
			/*PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();*/
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				advAmountNo=rs.getInt(1);
				C_PaySchedule_ID=rs.getInt(2);
				advPercentage=rs.getBigDecimal(3);
			}
		/*	rs.close();
			pstmt.close();*/
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}
	
	//===================+Added on 09-05-2019 for not allowing advance payment more than 50% of po value
	private BigDecimal getAdvancePayment()
	{
		//ArrayList payList=new ArrayList();
		BigDecimal payAmt=Env.ZERO;
		
		/*String sql = "Select sum(payAmt) from C_Payment "
				+ " where docstatus in ('CO','CL') and C_Order_ID = "+C_Order_ID
				;*/
		
		String sql = " Select sum(net_payable) from T_Bill_Checking bc  where bc.C_Order_ID="+C_Order_ID+" and bc.docstatus != 'IN' and isAdvancePayment='Y'";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			rs = pstmt.executeQuery();
			while(rs.next()){	
				if(rs.getBigDecimal(1) != null)
					payAmt=rs.getBigDecimal(1);
				//payList.add(C_Payment_ID);
			}
			/*rs.close();
			pstmt.close();*/
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		//Ayesha
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return payAmt;
	}

	public void addReceiveLines( String challanno) 
	{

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
		challanList.clear();

		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
				
		t = new Label("Challan No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Delete");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		grpReceivePanel.getChildren().clear();
		
		grpReceivePanel.setVisible(true); /**addeed by priyanka,06-11-19*/
		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Challan List";
		
		Caption title = new Caption(title1);
		grpReceivePanel.appendChild(title);
	} // addBOMLines


	private void addDisplay(String ChallanNo,int slno) 
	{

		rcvProductColRow = rcvProductRows.newRow();

		Label slnlabel = new Label(""+slno);
		slnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(slnlabel,1);
		
		Label prodlabel = new Label(ChallanNo);
		prodlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(prodlabel,1);
		
		Checkbox cb = new Checkbox();
		cb.setImage("/images/Cancel16.png");
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		rcvProductColRow.appendCellChild(cb,1);
		
		m_selectionList.add(cb);
		challanList.add(ChallanNo);
		
	} // addDisplay
	
	public void addReceiveLines1() {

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
		
		//m_selectionList.clear();
		//challanList.clear();

		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("SL");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
				
		t = new Label("Challan No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Delete");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Challan List";
		
		Caption title = new Caption(title1);
		grpReceivePanel.appendChild(title);
	} // addBOMLines
	private void addDisplay1(int sl,String ChallanNo,Checkbox cb) {

		rcvProductColRow = rcvProductRows.newRow();
		
		Label slnlabel = new Label(""+sl);
		slnlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(slnlabel,1);
		
		Label prodlabel = new Label(ChallanNo);
		prodlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(prodlabel,1);
		
		//Checkbox cb = new Checkbox();
		//cb.setImage("/images/Cancel16.png");
		//cb.setSelected(false);
		//cb.setEnabled(true);
		//cb.addActionListener(this);	
		rcvProductColRow.appendCellChild(cb,1);
		
	} // addDisplay
	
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
			
			if(isEmployee == true)
			{
				if(expectedPayDateField.getValue() == null)
				{
					FDialog.error(m_WindowNo, form, "Error","Please Enter Expected Payment Date.");
					isEntered = false;
					return;
				}
			}
			
			
			if(billNoField.getValue() != null && !billNoField.getValue().equals(""))
			{
				
			
			}
			else{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Bill Number.");
				isEntered = false;
				return;
			}
			if(supplierChallanCheck_ID<=0){
				FDialog.error(m_WindowNo, form, "Error","Please Enter Supplier Challan Check.");
				isEntered = false;
				return;
			}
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
						//return;
					}
				}
			}
			
			if(getDocumentType() <= 0){
				FDialog.error(m_WindowNo, form, "Error","Bill Checking document type not found.");
				isEntered = false;
				return;
			}
			
			/****Added on 09-05-2019 for not allowing advance payment more than 50% of po value
			 **** Changed on 2019-09-24 from 50% to 75% 
			 * ***** Changed on 2019-12-23 from 75% to 100% 
			 * */

			MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);

			BigDecimal billAmt=(ordr.getGrandTotal().multiply(advPercentage)).divide(Env.ONEHUNDRED,2,BigDecimal.ROUND_HALF_UP);
			BigDecimal givenAdvAmt=getAdvancePayment();
			BigDecimal totalAdvAmt=givenAdvAmt.add(billAmt);
			BigDecimal FiftyPercentOfPOAmt=(ordr.getGrandTotal().multiply(new BigDecimal(100))).divide(Env.ONEHUNDRED,2,BigDecimal.ROUND_HALF_UP);
			
			if(totalAdvAmt.compareTo(FiftyPercentOfPOAmt) > 0){
				FDialog.error(m_WindowNo, form, "Error","Total Advance Amount can not be greater than 100% of total PO Value.</br> [Total AdvAmt with this Bill : "+totalAdvAmt+" ]");
				isEntered = false;
				return;
			}
			//===========End
			
			if(advancePaymentField.isChecked() && C_Order_ID > 0){
				int poInv_ID=getPOInv(C_Order_ID);
				if(poInv_ID > 0){
					FDialog.error(m_WindowNo, form, "Error","Advance Payment can not be submitted, because given order has already invoice.");
					isEntered = false;
					return;
				}
			}
			
			/*if(!attachmentField.isChecked()){
				FDialog.error(m_WindowNo, form, "Error","Document must be attached in OpenKM.");
				return;
			}*/
			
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

			
//			boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Save?");
//			if (ask) 
//			{
//				cmd_save();
//				isEntered = false;
//			} 
//			else{
//				isEntered = false;			
//			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
			confirmPanel.setEnabled("Ok", true);
		}
	}	
	private int getPOInv (int order_id)
	{
		int invID=0;
		//Ayesha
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
		/*	PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();*/
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				invID=rs.getInt(1);
				if(invID > 0) break;
			}
		/*	rs.close();
			pstmt.close();*/
			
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
		if(source==withoutPoBox)
		{
			if(withoutPoBox.isChecked())
			{
				C_Order_ID=0;
				purchaseNoField.setReadonly(true);
				purchaseNoField.setValue(null);
				bpartnerSearch.setVisible(true);
				grpIssuePanel.setVisible(false);
				m_selectionList.clear();
				challanList.clear();
				grpReceivePanel.getChildren().clear();
				grpReceivePanel.setVisible(false);
				billNoField.setReadonly(true);	
				billAmountField.setValue(Env.ZERO);
				billNoField.setValue("");
				billAmountField.setReadWrite(true);
				
				pOrgField.setValue("");
				bpField.setValue("");
				dateOrderField.setValue("");
				poTotalField.setValue("");
				expectedPayDateField.setValue(null);
				orgField.setReadWrite(true);
				orgField.setValue(null);
				AD_Org_ID=0;
			}
			else
			{				
				purchaseNoField.setReadonly(false);
				bpartnerSearch.setVisible(false);
				m_selectionList.clear();
				if(advancePaymentField.isChecked()){
					challanList.clear();
					grpReceivePanel.getChildren().clear();
					grpReceivePanel.setVisible(false);
					grpIssuePanel.setVisible(false);

				}
				else{
					grpIssuePanel.setVisible(true);
					challanList.clear();
					grpReceivePanel.getChildren().clear();
					grpReceivePanel.setVisible(true);
				}
				billNoField.setReadonly(false);
				billNoField.setValue("");
				C_BPartner_ID =0;
				bpartnerSearch.setValue(null);
				billAmountField.setValue(Env.ZERO);
				billNoField.setValue("");
				billAmountField.setReadWrite(true);
				expectedPayDateField.setValue(null);
				orgField.setReadWrite(false);
				orgField.setValue(null);
				AD_Org_ID=0;
			}
			
		}
		
		if(source == advancePaymentField){
			boolean isChecked=advancePaymentField.isChecked();
			billNoField.setReadonly(isChecked);
			billAmountField.setReadWrite(!isChecked);
			billAmountField.setValue(Env.ZERO);
			billNoField.setValue("");
			grpIssuePanel.setVisible(false);
			m_selectionList.clear();
			challanList.clear();
			grpReceivePanel.getChildren().clear();
			grpReceivePanel.setVisible(false);
			
			supplierChallanField.setEnabled(!isChecked);
			vatDeductionField.setEnabled(!isChecked);
			
			supplierChallanCheck_ID=0;
			vatCheck_ID=0;
			supplierChallanField.setValue(null);;
			vatDeductionField.setValue(null);


			//==================+Added by Shusmita on 27-03-2019 for advance payment
			if(advancePaymentField.isChecked()){
				supplierChallanCheck_ID=2;
				vatCheck_ID=2;
				supplierChallanField.setSelectedIndex(2);
				vatDeductionField.setSelectedIndex(2);
				Long beginTine = (new java.util.Date()).getTime();
				billNoField.setValue(beginTine.toString());
				if(C_Order_ID > 0){
					MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
					getAdvPercentage(C_Order_ID);
	
					if(C_PaySchedule_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error","No Payment Term Schedule found for this Purchase Order Payment term.");
						return;
					}
					if(advPercentage.compareTo(Env.ZERO) <= 0){
						FDialog.error(m_WindowNo, form, "Error","Advance Amount Percentage of PO Payment Term Schedule ("+advAmountNo+") is less than or equal to ZERO.");
						return;
					}
					BigDecimal billAmt=(ordr.getGrandTotal().multiply(advPercentage)).divide(Env.ONEHUNDRED,2,BigDecimal.ROUND_HALF_UP);
					billAmountField.setValue(billAmt);
					billAmountField.setReadWrite(false);
				}
			}
			else{

				if(withoutPoBox.isChecked()){
					challanList.clear();
					grpReceivePanel.getChildren().clear();
					grpReceivePanel.setVisible(false);
					grpIssuePanel.setVisible(false);

				}
				else{
					grpIssuePanel.setVisible(true);
					challanList.clear();
					grpReceivePanel.getChildren().clear();
					grpReceivePanel.setVisible(true);
				}
			}
			
		}
		
		//====Added on 2024-03-25 by Shusmita
		if(source == gcClosingField){
			boolean isChecked=gcClosingField.isChecked();
			advancePaymentField.setChecked(false);
			withoutPoBox.setChecked(true);
			
			advancePaymentField.setEnabled(!isChecked);
			//withoutPoBox.setEnabled(!isChecked);
			
			if(withoutPoBox.isChecked())
			{
				C_Order_ID=0;
				purchaseNoField.setReadonly(true);
				purchaseNoField.setValue(null);
				bpartnerSearch.setVisible(true);
				grpIssuePanel.setVisible(false);
				m_selectionList.clear();
				challanList.clear();
				grpReceivePanel.getChildren().clear();
				grpReceivePanel.setVisible(false);
				billNoField.setReadonly(true);	
				billAmountField.setValue(Env.ZERO);
				billNoField.setValue("");
				billAmountField.setReadWrite(true);
				
				pOrgField.setValue("");
				bpField.setValue("");
				dateOrderField.setValue("");
				poTotalField.setValue("");
				expectedPayDateField.setValue(null);
				orgField.setReadWrite(true);
				orgField.setValue(null);
				AD_Org_ID=0;
			}

		}
		//====End on 2024-03-25 by Shusmita
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				int loc=i;
				try {
					FDialog.ask(m_WindowNo, form, "Do you want to delete ?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{

									m_selectionList.remove(loc);
									challanList.remove(loc);
									addReceiveLines1();
									for (int j = 0; j < challanList.size(); j++)
									{
										String ChallanNo=(String)challanList.get(j);
										Checkbox cb=(Checkbox)m_selectionList.get(j);
										addDisplay1(j+1,ChallanNo,cb);
									}
								
								}
								
						}
					});
				} catch (Exception e) {
					// TODO: handle exception
				}
				break;				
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

		if(advancePaymentField.isChecked() && C_Order_ID > 0){
			int poInv_ID=getPOInv(C_Order_ID);
			if(poInv_ID > 0){
				FDialog.error(m_WindowNo, form, "Error","Advance Payment can not be submitted, because given order has already invoice.");
				isEntered = false;
				return;
			}
		}
		Timestamp bill_submit_Date=(Timestamp)billSubmitDateField.getValue();
		Timestamp expected_pay_Date=(Timestamp)expectedPayDateField.getValue();
		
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
			trx = Trx.get(Trx.createTrxName("WBillSubmission"), true);
			//System.out.println("WBillSubmission.java=====trx.getTrxName()::"+trx.getTrxName());//Ayesha
			//System.out.println("IsTransaction Active: "+trx.isActive());	//Ayesha	      	
	      	trx.start();
			if (trx.isActive()) 
			{
				
				//Ayesha
				//X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),0,trx.getTrxName());
				set_TrxName(trx.getTrxName());
				X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),0,get_TrxName());
				//Ayesha
				billCheck.setB_Submit_date(bill_submit_Date);
				billCheck.setE_Payment_date(expected_pay_Date);
				billCheck.setBill_Number(billNoField.getValue());
				//billCheck.setM_Receipt(m_receipt);
				billCheck.setVat_Deduction(Vat_Deduction);
				billCheck.setsupplier_challan(m_receipt); //Tax_Deduction
				billCheck.setSubmitted_By_ID(Submitted_By_ID);
				billCheck.setAmount(billAmt);
				billCheck.setConfirm(true);
				billCheck.setC_DocType_ID(getDocumentType());
				billCheck.setisAdvancePayment(advancePaymentField.isChecked());
				//billCheck.setisDocAttached(attachmentField.isChecked());
				billCheck.setReSubmit(false);
				if(C_Order_ID > 0){
					//MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,trx.getTrxName());
					MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,get_TrxName());//Ayesha
					
					billCheck.setC_Order_ID(C_Order_ID);
					billCheck.setAD_Org_ID(ordr.getAD_Org_ID());
					billCheck.setC_BPartner_ID(ordr.getC_BPartner_ID());
				}
				else{
					if(C_BPartner_ID > 0)
						billCheck.setC_BPartner_ID(C_BPartner_ID);
					
					billCheck.setAD_Org_ID(AD_Org_ID);//==============Added by shusmita on 05-08-2019
				}
				
				//===Added on 2024-03-25 by Shusmita
				if(gcClosingField.isChecked()){
					billCheck.setbillType("GC Closing");
				}
				else if(advancePaymentField.isChecked()){
					billCheck.setC_PaySchedule_ID(C_PaySchedule_ID);
					billCheck.setadvAmtNo(advAmountNo);
					billCheck.setadvAmtPercentage(advPercentage);
					if(withoutPoBox.isChecked())
						billCheck.setbillType("Advance Payment Without PO");
					else
						billCheck.setbillType("Advance Payment With PO");
				}
				
				else{
					if(withoutPoBox.isChecked())
						billCheck.setbillType("Supplier Payment Without PO");
					else
						billCheck.setbillType("Supplier Payment With PO");
				}

				
				if(billCheck.save()){
					info=info+" Bill No : "+billNoField.getValue()+" is saved.";
					tmp_bill_checking_ID = billCheck.getT_Bill_Checking_ID();
					for(int i=0;i<m_selectionList.size();i++){
						String challanNo=(String)challanList.get(i);
						int mr_ID=getMR(challanNo);
						int inv_id=getInv(mr_ID);
						
						//X_T_Bill_MR billMR=new X_T_Bill_MR(Env.getCtx(),0,trx.getTrxName());
						X_T_Bill_MR billMR=new X_T_Bill_MR(Env.getCtx(),0,get_TrxName());//Ayesha
						
						billMR.setT_Bill_Checking_ID(billCheck.getT_Bill_Checking_ID());
						billMR.setDocumentNo(challanNo);
						billMR.setM_InOut_ID(mr_ID);
						billMR.setC_Invoice_ID(inv_id);
						billMR.setAD_Org_ID(billCheck.getAD_Org_ID());
						if(!billMR.save()){
							info=info+" <br><font color=red>@ERROR@ Challan No : "+challanNo+" is not saved.</font>";
							iscommit=false;
						}
						
					}

				}
				else{
					info=info+"<br><font color=red> @ERROR@ Bill No : "+billNoField.getValue()+" can not be saved.</font>";
					iscommit=false;
				}
				
				/*if (iscommit==true) 
				{
						T_Bill_Checking_ID = tmp_bill_checking_ID;
						boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To ADD Attachment?");
						if(ask)
						{
							int AD_Table_ID=getAD_Table_ID();
							int AD_Attachment_ID=0;
							new WAttachment(m_WindowNo,AD_Attachment_ID,AD_Table_ID,T_Bill_Checking_ID,trx.getTrxName());									
						}
						else
						{
							iscommit = false;
						}
				}*/
				
				if (iscommit==true) 
				{
					trx.commit();
					try {
						clearAll();
						//SessionManager.getAppDesktop().closeActiveWindow();
						
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}					
					//FDialog.info(m_WindowNo, form, info);
			/*		String in="<font color=blue face=verdana>Save successfully. <br> Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					isSave = true;
					
					
					try {
						FDialog.ask(m_WindowNo, form,in, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										
										printReceipt(T_Bill_Checking_ID);
									
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
					*/
				}
				else {
					isSave = false;
					iscommit=false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						//FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					//System.out.println("Transaction has rollbacked");
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					//FDialog.info(m_WindowNo, form, "info", info);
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
				//FDialog.info(m_WindowNo, form, "info", info);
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
			iscommit=false;
			
			//FDialog.info(m_WindowNo, form, info);
			//System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			//FDialog.info(m_WindowNo, form, "info", info);
			
		} finally {
			if (trx != null)
				trx.close();
			
			set_TrxName(null);
			if(iscommit) {
				String in="<font color=blue face=verdana>Save successfully. <br> Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
				isSave = true;
				
				
				try {
					int print_BIll_ID=tmp_bill_checking_ID;
					FDialog.ask(m_WindowNo, form,in, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									printReceipt(print_BIll_ID);
								}
						}
					});
				} catch (Exception e) {
					// TODO: handle exception
				}
				//FDialog.info(m_WindowNo, this, "info", info);
			}
			else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}		
	}
	
	//====================Added by Shusmita on 2019-09-23 ======
	private void clearAll(){
		C_Order_ID=0;
		T_Bill_Checking_ID=0;
		isEntered = false;

		//billSubmitDateField.setValue(null); /*Blocked by priyanka,to remove null pointer exception*/
		billSubmitDateField.setValue(new Timestamp(System.currentTimeMillis()));  /*added by priyanka*/
		expectedPayDateField.setValue(null);
		submittedByField.setValue(null);
		billAmountField.setValue(null);

		advancePaymentField.setChecked(false);
		withoutPoBox.setChecked(false);

		//purchaseNoLabel.setValue(null);
		orgField.setValue(null);
		bpField.setValue(null);
		dateOrderField.setValue(null);
		poTotalField.setValue(null);
		purchaseNoField.setValue(null);

		bpartnerSearch.setValue(null);
		bpartnerSearch.setVisible(false);
		
		billNoField.setValue(null);
		billSubmitDateField.setReadWrite(false);

		expectedPayDateField.setValue(null);
		expectedPayDateField.setReadWrite(false);

		supplierChallanField.setValue(null);		
		vatDeductionField.setValue(null);
		billAmountField.setValue(null);
		challanField.setValue(null);
		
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
		grpReceivePanel.getChildren().clear();
		grpReceivePanel.setVisible(false);
		grpIssuePanel.setVisible(true);
		T_Bill_Checking_ID=0;
		gcClosingField.setChecked(false);
	
	}

	private int getAD_Table_ID(){
		int AD_Table_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "SELECT AD_Table_ID FROM AD_Table WHERE name = 'T_Bill_Checking'";
		try {
			/*PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();*/
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Table_ID=rs.getInt(1);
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
		return AD_Table_ID;
	}
	private int getDocumentType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " Select C_DocType_ID from C_DocType where name = 'Bill Checking' and ad_client_id="+AD_Client_ID;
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
	private int getMR(String challan){
		int mr_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " SELECT r.M_InOut_ID " +
				 " FROM M_InOut r " +
				 " WHERE r.docstatus in ('CO','CL') " +
				 " and r.C_Order_ID = '"+C_Order_ID+"'" +
				 " and r.trackingno= '"+challan+"'";
		try {
			 pstmt = DB.prepareStatement(sql.toString(), null);
			 rs = pstmt.executeQuery();
			while (rs.next()) {
				mr_ID=rs.getInt(1);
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
		return mr_ID;
	}
	
	private int getInv(int mrID){
		int inv_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " SELECT i.C_Invoice_ID as b " +
				 " FROM M_InOut r " +
				 " join M_InOutLine rl on (r.M_InOut_ID = rl.M_InOut_ID) " +
				 " join C_InvoiceLine il on (il.M_InOutLine_ID = rl.M_InOutLine_ID)" +
				 " join C_Invoice i on (i.C_Invoice_ID = il.C_Invoice_ID)" +
				 " WHERE i.docstatus in ('CO','CL') " +
				 " and r.C_Order_ID = '"+C_Order_ID+"'" +
				 " and r.M_InOut_ID= '"+mrID+"'";
		try {
			/*PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();*/
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				inv_ID=rs.getInt(1);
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
		
		return inv_ID;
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
			if(((String) name).equals("C_BPartner_ID"))
			{
				if (value != "") {
					C_BPartner_ID = Integer.parseInt(("" + value));
					MBPartner billbp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
					if(billbp.isEmployee() == true)
					{
						billNoField.setReadonly(true);
						Long beginTine = (new java.util.Date()).getTime();
						billNoField.setValue(beginTine.toString());
						bpartnerLabel.setValue("Employee");
						
						isEmployee = true;
						Timestamp submitDate=(Timestamp)billSubmitDateField.getValue();
						Timestamp expectDate=null;
						
						if(billbp.getC_PaymentTerm_ID() > 0)
						{
							MPaymentTerm pterm=new MPaymentTerm(Env.getCtx(),billbp.getC_PaymentTerm_ID(),null);
							expectDate=new Timestamp(submitDate.getTime()+(pterm.getNetDays() * 24 * 60 * 60 * 1000));

						}
						else
						{
							expectDate=new Timestamp(submitDate.getTime()+(10 * 24 * 60 * 60 * 1000));
						}
						expectedPayDateField.setValue(expectDate);
					}
					else
					{
						billNoField.setReadonly(false);
						bpartnerLabel.setValue("Supplier");
						Timestamp submitDate=(Timestamp)billSubmitDateField.getValue();
						Timestamp expectDate=null;
						
						if(billbp.getC_PaymentTerm_ID() > 0)
						{
							MPaymentTerm pterm=new MPaymentTerm(Env.getCtx(),billbp.getC_PaymentTerm_ID(),null);
							expectDate=new Timestamp(submitDate.getTime()+(pterm.getNetDays() * 24 * 60 * 60 * 1000));

						}
						else
						{
							expectDate=new Timestamp(submitDate.getTime()+(10 * 24 * 60 * 60 * 1000));
						}
						expectedPayDateField.setValue(expectDate);
					}
				} else {
					C_BPartner_ID = 0;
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
	String trxName1 = "WBillSubmissionReport"; 
	public boolean printReceipt(int T_Bill_Checking_ID) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Acknowledgement Receipt(Bill Submission)' ";

		try {
			/*PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();*/
			pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			rs = pstmt.executeQuery();
			if (rs.next()) 
			{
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
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("T_Bill_Checking_ID");
			para.setP_Number(T_Bill_Checking_ID);
			para.setInfo("T_Bill_Checking_ID");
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
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		//trx1 = Trx.get(Trx.createTrxName(trxName), true);
		trx1 = Trx.get(Trx.createTrxName(trxName1), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	public ADForm getForm() {
		return form;
		}

}
