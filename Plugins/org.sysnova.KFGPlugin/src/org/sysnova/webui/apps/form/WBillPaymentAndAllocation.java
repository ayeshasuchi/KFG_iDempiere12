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

/***********************************************************************
 * 																		*
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import java.util.Properties;
import java.util.Vector;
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
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;

import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MCashLineExt;
import org.sysnova.model.MClientExt;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MPaymentExt;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;

import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;

import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Bill_MR;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.panel.ADForm;

import org.compiere.model.MInvoiceLine;
//##################### Start: T20 ##################

/*
 * 
import java.sql.Savepoint;
import java.util.Iterator;
import org.adempiere.webui.session.SessionManager;
import org.compiere.model.MActivity;
import org.compiere.model.MMailText;
import org.compiere.model.MOrderLine;
import org.compiere.model.MUOM;
*/
//##################### End: T20 ####################

public class WBillPaymentAndAllocation extends Window implements EventListener<Event> , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WBillPaymentAndAllocation.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WBillPaymentAndAllocation";
	String trxName1="WBillPaymentAndAllocationReportPrint";

		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	//=====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;
	
	private Listbox cashBookField = new Listbox();
	
	private Label bankAccLabel = new Label("Bank Account");
	private Listbox bankAccField = new Listbox();
	
	private Label bankBalanceLabel = new Label("Bank Balance");
	private Label bankBalanceField = new Label();
	
	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	
	//private Label chargeLabel = new Label("Charge");
	//private Listbox chargeField = new Listbox();
	
	private Label trxDateLabel = new Label("Account Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;
	
	private Label checkNoLabel = new Label("Check no");
	private Textbox checkNoField = new Textbox();
	
	private Label payAmtLabel = new Label("Payment Amount");
	private WNumberEditor payAmtField = new WNumberEditor();
	
	private Label actualPayAmtLabel = new Label("Actual Payment Amount");
	private WNumberEditor actualPayAmtField = new WNumberEditor("actualPayAmtField", false, false, true, DisplayType.Quantity, "");;

	//private Label invLabel = new Label("Invoice");
	//private WSearchEditor invField = null;
	
	private Label payToLabel = new Label("Pay To");
	private Textbox payToField = new Textbox();
	
	private Label accPayLabel = new Label("Acc Payee Print");
	private Checkbox accPayField = new Checkbox();
	
	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();
	
	private Label moneyReceiptLabel = new Label("Money Receipt No");
	private Textbox moneyReceiptField = new Textbox();
	
	private Label bdepositNoLabel = new Label("Bank Deposit Slip No");
	private Textbox bdepositNoField = new Textbox();
	
	private Label billNoLabel = new Label("Bill No");
	private Textbox billNoField = new Textbox();
	
	private Label depositDateLabel = new Label("Deposit Date");
	private WDateEditor depositDateField = new WDateEditor();

	
	int C_Bank_Account_ID=0;
	int C_Activity_ID=0;
	int AD_TrxOrg_ID=0;
	int C_Invoice_ID=0;
	int C_Charge_ID=0;
	int AD_Org_ID=0;
	int C_BPartner_ID=0;
	BigDecimal actualPayAmt=Env.ZERO;
	
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.00");
	
	HashMap hm=new HashMap();
	int T_Bill_Checking_ID=0;
	private int	m_WindowNo;
	boolean isEntered = false;

	/////////////////////////////////////////////////////////////
	
	public WBillPaymentAndAllocation()
	{
	}

	public WBillPaymentAndAllocation(int window_no,int bill_Checking_ID)
	{
		m_WindowNo=window_no;
		T_Bill_Checking_ID=bill_Checking_ID;
		//invoiceList=invList;
		initForm();
		this.setHeight("40%");
		this.setWidth("90%");

		AEnv.showWindow(this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 addInvoice();
			 ArrayList billInv_List=getBillInvoice();
			 for(int i=0;i<billInv_List.size();i++){
				 int bill_MR_ID=(Integer)billInv_List.get(i);
				 addInvoiceLine(bill_MR_ID);

			 }
			
			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getBillInvoice(){
		ArrayList data1=new ArrayList();

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = "Select T_Bill_MR_ID from T_Bill_MR where  C_Invoice_ID is not null and C_Invoice_ID > 0 and paymentamt > 0 and T_Bill_Checking_ID= "+T_Bill_Checking_ID;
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
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Date set to Login Date
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));	
		
		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);
		
		//  BPartner
		//int AD_Column_ID_inv = 3484;        //  C_BPartner.C_BPartner_ID
	//	MLookup lookupInv = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID_inv, DisplayType.Search);
	//	invField = new WSearchEditor("C_Invoice_ID", true, false, true, lookupInv);
		//invField.addValueChangeListener(this);
					
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09


		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		//row1.setSpans("1,3");

		//row1.setSpans("1,1,1,1,1,1,1,3");
 
		row1.appendChild(orgLabel);
		row1.appendChild(trxOrgField); //orgField.getComponent()
		trxOrgField.setRows(1);
		trxOrgField.setMold("select");
		trxOrgField.setStyle("width:200px");
		
		MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);

		int ltdOrg_ID = getTrxOrgLtd(T_Bill_Checking_ID);
		if(ltdOrg_ID == 0)
			ltdOrg_ID=bill.getAD_Org_ID();

		KeyNamePair[] trxOrgFieldKeyNamePair = getTrxOrg();
		
		for (int i = 0; i < trxOrgFieldKeyNamePair.length; i++)
		{
			trxOrgField.appendItem(trxOrgFieldKeyNamePair[i].getName(), trxOrgFieldKeyNamePair[i]);
			if(ltdOrg_ID == trxOrgFieldKeyNamePair[i].getKey()){
				trxOrgField.setSelectedIndex(i);
				AD_Org_ID=trxOrgFieldKeyNamePair[i].getKey();
			}
			if(trxOrgFieldKeyNamePair!=null && trxOrgFieldKeyNamePair.length ==2 && i==1)
			{	
				trxOrgField.setSelectedIndex(i);
				AD_Org_ID=trxOrgFieldKeyNamePair[i].getKey();
			}
		}
		trxOrgField.addActionListener(this);
		//trxOrgField.setEnabled(false);
		
		if(!bill.IsCash()) /**added by priyanka**/
		{
			trxOrgField.setEnabled(false);
			bankAccLabel.setValue("Bank Account");
		}
		else
		{
			trxOrgField.setEnabled(true);
			bankAccLabel.setValue("Cash Book");
		}

		row1.appendChild(bankAccLabel);
		if(!bill.IsCash())
		{
			bankAccField.setRows(1);
			bankAccField.setMold("select");
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc(ltdOrg_ID,bill.getAD_Org_ID());
			
			if(bankAccFieldKeyNamePair.length <= 1)
				bankAccFieldKeyNamePair = getBankAccOfKFG();;
			
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
				if(bill.getC_BankAccount_ID() == bankAccFieldKeyNamePair[i].getKey()){
					bankAccField.setSelectedIndex(i);
					C_Bank_Account_ID=bankAccFieldKeyNamePair[i].getKey();
				}
			}
			row1.appendChild(bankAccField);
			bankAccField.addActionListener(this);
			bankAccField.setStyle("width:400px");
			bankAccField.setEnabled(false); //================02-07-2019 after live
		}
		
		else
		{
			cashBookField.setRows(1);
			cashBookField.setMold("select");
			cashBookField.removeAllItems();
			KeyNamePair[] bankAccFieldKeyNamePair = getCashBook(AD_Org_ID);
			
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				cashBookField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
				
			}
			row1.appendChild(cashBookField);
			cashBookField.addActionListener(this);
			cashBookField.setStyle("width:400px");
			cashBookField.setEnabled(true);

		}
		int bankAcc_ID = bill.getC_BankAccount_ID();		
		MBankAccount bnc=new MBankAccount(Env.getCtx(),bankAcc_ID,null);
		MBank bnk=new MBank(Env.getCtx(),bnc.getC_Bank_ID(),null);

		row1.appendChild(bankBalanceLabel);		
		row1.appendChild(bankBalanceField);
		bankBalanceField.setValue(""+df.format(bnc.getCurrentBalance().setScale(2,BigDecimal.ROUND_HALF_UP)));
		bankBalanceField.setStyle("font-weight:bold");

		//row1.appendChild(trxOrgField);
		//trxOrgField.addActionListener(this);
		//trxOrgField.setStyle("width:150px");
		
		row1.appendChild(trxDateLabel);
		row1.appendChild(trxDateField.getComponent());
		
		//row1.setSpans("1,3,1,1,1,3");
		
		MBPartner bp=new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),null);
		
		if(bp.isCustomer())
			activityField.setEnabled(true);
		else
			activityField.setEnabled(false);
		
		row1 = rows.newRow();
 		C_BPartner_ID=bill.getC_BPartner_ID();
		m_C_BPartner_ID=bill.getC_BPartner_ID(); //====added on 2020-02-18
		if(bill.getC_Order_ID() > 0 ){
			MOrder ordr=new MOrder(Env.getCtx(),bill.getC_Order_ID(),null);
			//C_BPartner_ID=ordr.getC_BPartner_ID(); //====blocked on 2020-02-18
		}
		if(bill.getC_Invoice_ID() > 0 ){
			MInvoice ordr=new MInvoice(Env.getCtx(),bill.getC_Invoice_ID(),null);
			C_BPartner_ID=ordr.getC_BPartner_ID(); 
		}

		row1.appendChild(bpartnerLabel);
		row1.appendChild(bpartnerField.getComponent());
		bpartnerField.setValue(C_BPartner_ID);
		bpartnerField.setReadWrite(false);
		
		row1.appendChild(checkNoLabel);
		row1.appendChild(checkNoField);
		checkNoField.setStyle("width:200px");

		
		/*row1.appendChild(chargeLabel);
		chargeField.setRows(1);
		chargeField.setMold("select");
		KeyNamePair[] chargeFieldKeyNamePair = getCharge();
		
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}
		
		chargeField.addEventListener(Events.ON_SELECT, this);
		row1.appendChild(chargeField);
		

		chargeField.setEnabled(false);
		chargeField.setStyle("width:130px");*/
		
		BigDecimal deductionAmt=bill.getDeductedAdvancedamount().add(bill.getDeductedTaxAmount()).add(bill.getDeductedVatamnt()).add(bill.getsDeductedTaxAmount()).add(bill.getPurchase_Amt());
		//actualPayAmt=getActualBillAmount(T_Bill_Checking_ID).subtract(deductionAmt); //=========blocked on 2019-07-02 after going live
		if(bill.isAdvancePayment()){
			actualPayAmt =bill.getnet_payable();
		}
		actualPayAmt =bill.getnet_payable(); //=========added on 2019-07-02 after going live
		//row1 = rows.newRow();
		row1.appendChild(payAmtLabel);
		row1.appendChild(payAmtField.getComponent());
		//row1.setSpans("1,3,1,1,1,3");
		payAmtField.setValue(actualPayAmt);
		payAmtField.setReadWrite(false);
		
		row1.appendChild(payToLabel);
		row1.appendChild(payToField);
		payToField.setWidth("350px");
		
		//payToField.setReadonly(true);
		
		//row1.appendChild(actualPayAmtLabel);
		//row1.appendChild(actualPayAmtField.getComponent());
		//actualPayAmtField.addValueChangeListener(this);
		
		row1 = rows.newRow();
		//row1.setSpans("1,3");
		row1.appendChild(accPayLabel);
		row1.appendChild(accPayField);
		accPayField.setSelected(true);
		
		row1.appendChild(billNoLabel);
		row1.appendChild(billNoField);
		billNoField.setValue(bill.getBill_Number());
		billNoField.setReadonly(true);//Enabled(false);
		billNoField.setStyle("font-weight:bold;color:blue");
		
		row1.appendChild(moneyReceiptLabel);
		row1.appendChild(moneyReceiptField);
		
		row1.appendChild(bdepositNoLabel);
		row1.appendChild(bdepositNoField);
		
		row1.appendChild(depositDateLabel);
		row1.appendChild(depositDateField.getComponent());
		
		row1.appendChild(activityLabel);

		activityField.setRows(1);
		activityField.setMold("select");
		KeyNamePair[] activityFieldKeyNamePair = getActivity();
		
		for (int i = 0; i < activityFieldKeyNamePair.length; i++)
		{
			activityField.appendItem(activityFieldKeyNamePair[i].getName(), activityFieldKeyNamePair[i]);
			/*if(activityFieldKeyNamePair!=null && activityFieldKeyNamePair.length ==2 && i==1)
			{	
				activityField.setSelectedIndex(i);
				C_Activity_ID=activityFieldKeyNamePair[i].getKey();
			}*/
		}
		
		activityField.addEventListener(Events.ON_SELECT, this);
		row1.appendChild(activityField);
		//row1.setSpans("1,3");
		activityField.setStyle("width:200px");
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();		
		row1 = rows.newRow();
		
		//Description
		descLabel.setValue("Description");
		descField = new Textbox();
		descField.setValue("");
		descField.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		descField.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(descField,5);
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	private BigDecimal getActualBillAmount(int billCheck_ID){
		BigDecimal actualAmt=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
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

	//==================Added by Priyanka
	int C_CashBook_ID=0;
	private KeyNamePair[] getCashBook( int AD_Org_ID)
	{	
		
		String sql =  "SELECT C_CashBook_ID,Name from C_CashBook where isactive = 'Y' and AD_Org_ID=" +AD_Org_ID;

		return DB.getKeyNamePairs(sql,true);
		
	}
	
	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;
	
	
	private KeyNamePair[] getBankAcc(int ltdOrg_ID,int org_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID
				//+" and ( ba.AD_Org_ID="+ltdOrg_ID+" or ba.AD_Org_ID="+org_ID+")" //" and ba.AD_Org_ID="+AD_Org_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBankAccOfKFG()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID+" and ba.AD_Org_ID=1000000 "
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getActivity()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Activity_ID,name from C_Activity where isActive='Y' " //  C_Activity_ID in (Select i.C_Activity_ID from T_Bill_MR m,C_Invoice i where m.C_Invoice_ID=i.C_Invoice_ID and T_Bill_Checking_ID = "+T_Bill_Checking_ID+")"
				+ " and ad_client_id="+AD_Client_ID+" order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	private KeyNamePair[] getCharge()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Charge_ID,name from C_Charge where name like '%Withholding%' and ad_client_id="+AD_Client_ID+" order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private int getTrxOrgLtd(int T_Bill_Checking_ID)
	{
		int ltdOrg_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		MBillChecking billCheck=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		/*String sql = " Select io.parent_org_id from T_Bill_Checking m "
				  +	" join AD_Org o on (o.AD_Org_ID=m.AD_Org_ID) "
				  +	" join AD_OrgInfo io on (o.AD_Org_ID=io.AD_Org_ID) "
				  +	" where T_Bill_Checking_ID = "+T_Bill_Checking_ID+" ";*/
		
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
				+ " ) ";;
		
		try {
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
	private KeyNamePair[] getTrxOrg()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
		String extSql="";
		
		if(bill.isAdvancePayment()){
			extSql=	  " (AD_Org_ID in "
					  + " (Select AD_Org_ID from T_Bill_Checking where T_Bill_Checking_ID = "+T_Bill_Checking_ID+")"
					  +	" or AD_Org_ID in (Select io.parent_org_id from T_Bill_Checking m "
					  +	" join AD_Org o on (o.AD_Org_ID=m.AD_Org_ID) "
					  +	" join AD_OrgInfo io on (o.AD_Org_ID=io.AD_Org_ID) "
					  +	" where T_Bill_Checking_ID = "+T_Bill_Checking_ID+")) " ;
		}
		
		else{
			extSql=	  " (AD_Org_ID in "
					  + " (Select AD_Org_ID from T_Bill_Checking where T_Bill_Checking_ID = "+T_Bill_Checking_ID+")"
					  +	" or AD_Org_ID in (Select io.parent_org_id from T_Bill_Checking m "
					  +	" join AD_Org o on (o.AD_Org_ID=m.AD_Org_ID) "
					  +	" join AD_OrgInfo io on (o.AD_Org_ID=io.AD_Org_ID) "
					  +	" where T_Bill_Checking_ID = "+T_Bill_Checking_ID+")) " ;
			/*extSql=	  " (AD_Org_ID in "
					  + " (Select i.AD_Org_ID from T_Bill_MR m,C_Invoice i where m.C_Invoice_ID=i.C_Invoice_ID and T_Bill_Checking_ID = "+T_Bill_Checking_ID+")"
					  +	" or AD_Org_ID in (Select io.parent_org_id from T_Bill_MR m "
					  +	" join C_Invoice i on (m.C_Invoice_ID=i.C_Invoice_ID ) "
					  +	" join AD_Org o on (o.AD_Org_ID=i.AD_Org_ID) "
					  +	" join AD_OrgInfo io on (o.AD_Org_ID=io.AD_Org_ID) "
					  +	" where T_Bill_Checking_ID = "+T_Bill_Checking_ID+")) " ;*/
		}
		/*String sql = " Select AD_Org_ID,name from AD_org "
				  + " where "
				  +extSql*/
				 /* + " (AD_Org_ID in "
				  + " (Select i.AD_Org_ID from T_Bill_MR m,C_Invoice i where m.C_Invoice_ID=i.C_Invoice_ID and T_Bill_Checking_ID = "+T_Bill_Checking_ID+")"
				  +	" or AD_Org_ID in (Select io.parent_org_id from T_Bill_MR m "
				  +	" join C_Invoice i on (m.C_Invoice_ID=i.C_Invoice_ID ) "
				  +	" join AD_Org o on (o.AD_Org_ID=i.AD_Org_ID) "
				  +	" join AD_OrgInfo io on (o.AD_Org_ID=io.AD_Org_ID) "
				  +	" where T_Bill_Checking_ID = "+T_Bill_Checking_ID+")) "*/
				 /* + " and ad_client_id="+AD_Client_ID+" order by name ";*/
		
		/*String sql=" select ad_org_id,name from ad_org "
				+ " where (AD_Org_ID = "+bill.getAD_Org_ID()+" or ad_org_id=(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ("
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+bill.getAD_Org_ID()
				+ " UNION"
				+ " SELECT org.ad_org_id, org.parent_org_id"
				+ " FROM"
				+ " included_ad_orginfo orgr"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))"
				+ " SELECT ad_org_id"
				+ " FROM included_ad_orginfo"
				+ " WHERE parent_org_id is null"
				+ " )) ";*/
		
		String sql = "";
		if(!bill.IsCash())
		{
			sql=" select ad_org_id,name from ad_org "
				+ " where (AD_Org_ID = "+bill.getAD_Org_ID()+" or ad_org_id=(WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ("
				+ " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+bill.getAD_Org_ID()
				+ " UNION"
				+ " SELECT org.ad_org_id, org.parent_org_id"
				+ " FROM"
				+ " included_ad_orginfo orgr"
				+ " join ad_orginfo org on(orgr.parent_org_id = org.ad_org_id))"
				+ " SELECT ad_org_id"
				+ " FROM included_ad_orginfo"
				+ " WHERE parent_org_id is null"
				+ " )) ";
		}
		else
		{
			sql=" select ad_org_id,name from ad_org "
					+ " Order by name";
		}


		return DB.getKeyNamePairs(sql,true);
	}
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();

		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Payment");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
				
		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:54%; width:97%;left:0%;position:absolute; overflow:auto");
		//this.appendChild(grptotalPanel);
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:85%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	public void addInvoice(){
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		
		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:98%");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		
		t=new Label("Business Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Invoice No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Invoice Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);

		t=new Label("Invoice Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Unallocated Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Paid Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Over/Under Payment");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);
		
		t=new Label("Writeoff Amount");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

	}
	private void addInvoiceLine (int billMR_ID)
	{
		productColRow =productRows.newRow();
		
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);		
		//m_selectionList.add(cb);
		//productColRow.appendChild(cb);
		
		Vector line=new Vector();
		
		X_T_Bill_MR bm=new X_T_Bill_MR(Env.getCtx(),billMR_ID,null);
		
		C_Invoice_ID=bm.getC_Invoice_ID();
		MInvoice inv=new MInvoice(Env.getCtx(),bm.getC_Invoice_ID(),null);
		
		MBPartner bp=new MBPartner(Env.getCtx(),inv.getC_BPartner_ID(),null);

		String aa="";
		
        aa=String.valueOf(bp.getValue()+"-"+bp.getName());
        productColRow.appendChild(new Label(aa));
		        
        aa=String.valueOf(inv.getDocumentNo());
        productColRow.appendChild(new Label(aa));
                
        aa=""+inv.getDateAcct();
        productColRow.appendChild(new Label(aa));
        
        aa=""+inv.getGrandTotal();
        productColRow.appendChild(new Label(aa));
        
        BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
        productColRow.appendChild(new Label(""+unallocatedAmt));

        BigDecimal billInvPaidAmt=bm.getPaymentAmt().subtract((bm.getallocatedVAT_Amt().add(bm.getallocatedTax_Amt().add(bm.getallocatedOther_Amt()).add(bm.getallocatedSD_Amt()))));
		WNumberEditor paidAmt = new WNumberEditor("paidAmt", false, false, true, DisplayType.Quantity, "");
		paidAmt.setReadWrite(false);
		paidAmt.setValue(billInvPaidAmt);
		paidAmt.addValueChangeListener(this);
		productColRow.appendChild(paidAmt.getComponent());
		
		/*WNumberEditor overUnderPayment = new WNumberEditor("overUnderPayment", false, false, true, DisplayType.Quantity, "");
		overUnderPayment.setReadWrite(false);
		overUnderPayment.setValue(Env.ZERO);
		overUnderPayment.addValueChangeListener(this);
		productColRow.appendChild(overUnderPayment.getComponent());
		
		WNumberEditor writeOffAmt = new WNumberEditor("writeOffAmt", false, false, true, DisplayType.Quantity, "");
		writeOffAmt.setReadWrite(false);
		writeOffAmt.setValue(Env.ZERO);
		//writeOffAmt.addValueChangeListener(this);
		productColRow.appendChild(writeOffAmt.getComponent());*/
		
		line.add(C_Invoice_ID);
		line.add(paidAmt);
		line.add(bm.getTDS_Amt());//rifat added for TDS Deduction
		line.add(bm.get_ID());//rifat added for TDS Deduction
		//line.add(writeOffAmt);
		//line.add(overUnderPayment);

		invList.add(line);
		invIDList.add(C_Invoice_ID);

	}	//	addDisplay
	
	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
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
	
	private ArrayList getAllInvList()
	{
		ArrayList data1=new ArrayList();
		
		String sql = " Select distinct inv.C_invoice_ID,dateinvoiced"
				    +" from 	C_invoice inv"
				    +" join C_InvoiceLine invl on (invl.C_Invoice_ID=inv.C_Invoice_ID)"
				    +" where invl.C_Charge_ID="+C_Charge_ID+" and inv.docstatus in ('CO','CL') and inv.isSotrx='N' and inv.isPaid='N'"
				    +" and inv.AD_Org_ID in "
				    +" (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				    +" SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+AD_Org_ID
				    +" UNION "
				    +" SELECT org.ad_org_id, org.parent_org_id "
				    +" FROM included_ad_orginfo orgr, ad_orginfo org "
				    +" WHERE orgr.ad_org_id = org.parent_org_id) "
				    +" SELECT ad_org_id "
				    +" FROM included_ad_orginfo) " ;

		
		if(C_Activity_ID > 0){
			//sql=sql+" and inv.C_Activity_ID = "+C_Activity_ID
				//    +" order by dateinvoiced ";
		}
		else{
			sql=sql+" order by dateinvoiced ";
		}
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){
				data1.add(rs.getInt(1));
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data1;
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

	private BigDecimal getBankClosingAmount(){
		BigDecimal actualAmt=Env.ZERO;
		ResultSet rs=null;
		PreparedStatement pstmt=null;	
		
		String sql = "Select endingbalance from C_BankStatement where docstatus in ('CO','CL') and  C_BankAccount_ID="+C_Bank_Account_ID
				+ " and statementDate=(Select max(statementDate) from C_BankStatement where docstatus in ('CO','CL') and  C_BankAccount_ID="+C_Bank_Account_ID+")" ;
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
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source == bankAccField){

			ListItem listItembankAcc = bankAccField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_Bank_Account_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				C_Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			
			if(getBankClosingAmount().compareTo(Env.ZERO) != 0)
				bankBalanceField.setValue(""+df.format(getBankClosingAmount().setScale(2,BigDecimal.ROUND_HALF_UP)));
			else
				bankBalanceField.setValue(""+getBankClosingAmount().setScale(2,BigDecimal.ROUND_HALF_UP));
				
		}	
		else if (source == activityField){

			ListItem listItemactivity = activityField.getSelectedItem();
			Object activityFieldvalue =null;
			KeyNamePair activityFieldvalueKeyNamePair = null;
			C_Activity_ID=0;

			if (listItemactivity != null)
			{
				activityFieldvalueKeyNamePair = (KeyNamePair)listItemactivity.getValue();
				activityFieldvalue= activityFieldvalueKeyNamePair.getKey();
				C_Activity_ID=Integer.valueOf( activityFieldvalue+"").intValue();
			}
							
		}	
		/*else if (source == chargeField){

			ListItem listItemCharge = chargeField.getSelectedItem();
			Object ChargeFieldvalue =null;
			KeyNamePair ChargeFieldvalueKeyNamePair = null;
			C_Charge_ID=0;

			if (listItemCharge != null)
			{
				ChargeFieldvalueKeyNamePair = (KeyNamePair)listItemCharge.getValue();
				ChargeFieldvalue= ChargeFieldvalueKeyNamePair.getKey();
				C_Charge_ID=Integer.valueOf( ChargeFieldvalue+"").intValue();
				if(AD_Org_ID <= 0){
					FDialog.error(m_WindowNo, "Please Select Org.");
					return;
				}
				if(C_Charge_ID > 0 ){
					ArrayList allinvList=getAllInvList();
					for(int i=0;i<allinvList.size();i++){
						int C_Invoice_ID=(Integer)allinvList.get(i);
				        
						if(invList != null && invList.size() > 0){
							if(invIDList.contains(C_Invoice_ID)){
								FDialog.error(m_WindowNo, "Entered invoice is already added.");
								return;
								}
							addInvoiceLine(C_Invoice_ID);
						}
						else{
							addInvoice();
							addInvoiceLine(C_Invoice_ID);
						}
					}
				}
				else{
					addInvoice();
				}
			}
							
		}*/
		else if (source == trxOrgField){

			ListItem listItemtrxOrg = trxOrgField.getSelectedItem();
			Object trxOrgFieldvalue =null;
			KeyNamePair trxOrgFieldvalueKeyNamePair = null;
			AD_Org_ID=0;

			if (listItemtrxOrg != null)
			{
				trxOrgFieldvalueKeyNamePair = (KeyNamePair)listItemtrxOrg.getValue();
				trxOrgFieldvalue= trxOrgFieldvalueKeyNamePair.getKey();
				AD_Org_ID=Integer.valueOf( trxOrgFieldvalue+"").intValue();
			}
			
			/* Added by Priyanka*/
			
			cashBookField.removeAllItems();
			KeyNamePair[] bankAccFieldKeyNamePair = getCashBook(AD_Org_ID);
			
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				cashBookField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
				
			}
			
			/*bankAccField.removeAllItems();
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
			
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			}*/
							
		}	
		/* Added by Priyanka*/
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
		/* End by Priyanka*/

		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 	
			if(isEntered == false){
				isEntered = true;
				payment_isCheck();
			}
			
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}
	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int c_Order_ID=0;
	String approved="";

	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	
	/**added by priyanka**/
	private void makeCashPayment()
	{
		try
		{
			Boolean isCommit=true;
			info="";
			int cashPayment_str=0;
			boolean IsReceipt=false;
			if(AD_Org_ID == 0)
			{
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Organization.");
				isEntered = false;
				return;
			}
			
			if(trxDateField.getValue() == null)
			{
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Transaction Date .");
				isEntered = false;
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen1);
				isEntered = false;
				return ;
			}	
			BigDecimal payAmount=Env.ZERO;
			if(payAmtField.getValue() !=null)
			{
				payAmount=(BigDecimal)payAmtField.getValue();				
				if( payAmount.compareTo(Env.ZERO) <= 0){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Payment amount must be greater than zero.");
					isEntered = false;
					return;
				}
			}
			else{
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please give valid payment amount.");
				isEntered = false;
				return;				
			}
			
			/**
			 * Rifat added for check Withholding Tax Payable- Vendors
			 * Date 14 April 2021
			 */
			int Withholding_Tax_ID=getWithholding_Tax();
			if(Withholding_Tax_ID<1) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Withholding Tax Payable- Vendors Service Product Not Found");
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
				FDialog.error(m_WindowNo, this, "FillMandatory", "Withholding VAT Payable-Vendors Service Product Not Found");
				isEntered = false;
				return;
			}
			//Shusmita end

			boolean is_selected=false;

			if(AD_TrxOrg_ID <= 0){
				AD_TrxOrg_ID = AD_Org_ID;
			}
			
			String payTo="";
			
			if(payToField.getValue() != null)
				payTo = payToField.getValue();
			
			String accPay="N";
			if(accPayField.isChecked()) accPay="Y";
			
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("BillPayCashJournal"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());
	      		
			}
	      	else 
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, this, info+"<br>"+"Order Not Save");
				return;
			}
	      	if (trx.isActive()) 
			{
	      		Long beginTime = (new java.util.Date()).getTime();
	      		String desc=billNoField.getValue()+"|"+descField.getValue();
	      		
	      		MCash cash = new MCash(Env.getCtx(), 0, get_TrxName());
				cash.setAD_Org_ID(AD_Org_ID);
				cash.setName(beginTime.toString());
				cash.setDateAcct(DateAcct);
				cash.setStatementDate(DateAcct);
				cash.setC_CashBook_ID(C_CashBook_ID);
				cash.set_ValueOfColumn("C_BPartner_ID", C_BPartner_ID);
				//cash.setC_BPartner_ID(C_BPartner_ID);
				cash.setBeginningBalance(Env.ZERO);
				cash.setEndingBalance(Env.ZERO);
				cash.setDescription(desc);
				IsReceipt = cash.save();
				if(IsReceipt == false)
				{
					isCommit=false;
					info = info + " Cash Journal Not Saved.";					
				}
				else
				{
					/**
					 * Rifat added For TDS 
					 */
					for (int i=0; i<invList.size() && (isCommit==true); i++)
					{										
						Vector line=(Vector)invList.get(i);
						BigDecimal TDSAmt=(BigDecimal)line.get(2);
						int X_T_Bill_MR_ID=(Integer)line.get(3);
						int invID=(Integer)line.get(0);
						if(invID>0 && X_T_Bill_MR_ID>0 && TDSAmt.signum()!=0)
							isCommit=CreateInvoice(X_T_Bill_MR_ID,invID,TDSAmt,Withholding_Tax_ID,"TDS");
						
						//====Added by Shusmita on 2023-01-31 For VDS
						X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
						if(invID>0 && X_T_Bill_MR_ID>0 && blmr.getVDS_Amt().signum()!=0) {
							isCommit=CreateInvoice(X_T_Bill_MR_ID,invID,blmr.getVDS_Amt(),Withholding_VAT_ID,"VDS");
						}
							
					}
					//rifat end
					int lineNo = 10;
					for(int i=0;i<invList.size() && isCommit == true;i++)
					{
						is_selected=true;
						Vector line=(Vector)invList.get(i);
						int invID=(Integer)line.get(0);
						MInvoice minvoice = new MInvoice(Env.getCtx(),invID,get_TrxName());
						
						WNumberEditor payAmt=(WNumberEditor)line.get(1);
						BigDecimal payamt=(BigDecimal)payAmt.getValue();
						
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
						
						MCashLineExt cashline = new MCashLineExt(cash);
						cashline.setCashType("I");
						cashline.setC_Currency_ID(322); //BDT
						cashline.setC_Invoice_ID(invID);
						cashline.setInvoice (minvoice);
						cashline.setDescription(desc); //====added on 2020-08-23
						if(C_Activity_ID > 0)
							cashline.setC_Activity_ID(C_Activity_ID); 
						else
							cashline.setC_Activity_ID(1000002);
						
						cashline.setLine(lineNo);
						cashline.setAmount(payamt.negate());
						cashline.setDescription("Invoice Document No: " + minvoice.getDocumentNo());
						IsReceipt = cashline.save();
						if(IsReceipt == false)
						{
							isCommit=false;
							info = info+"<br><font color=red>Error: Payment Not Saved.Please try again.</font>";
						}
						lineNo = lineNo + 10;	
					}
					if(isCommit == true)
					{
						cash.setDocAction(cash.DOCACTION_Complete);
						IsReceipt=cash.processIt(cash.DOCACTION_Complete);
						cashPayment_str = cash.get_ID();
						if(IsReceipt == false)
						{
							isCommit=false;
						}
						else {
							cash.setDocStatus("CO");
							boolean isInvSave=cash.save();
							if(isInvSave == false){
								isCommit=false;
							}
						}
					}
					if(isCommit == true)
					{
						X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
						billCheck.setisPaymentCreated(true);
						billCheck.setC_Cash_ID(cash.get_ID());
						if(!billCheck.save()){
							info=info+"\n<font color=red size=3>Error :Bill Checking not updated.</font>";
							isCommit=false;
						}
					}
				}

				if(isCommit == true)
				{
					try {
						trx.commit();
						//info = info +" GL Journal Document No: "+ GL_JournalBatchDocNo + "";
						info = info+"\n" +"Created Cash Journal ID "+ cashPayment_str ;
						dispose();
						FDialog.info(m_WindowNo, this, info);
						//SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
						info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
						//FDialog.info(m_WindowNo, this, "trx Rollback Excep."+" Date Not Save. "+info);
						
					}
				}
				else
				{
					try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					//FDialog.info(m_WindowNo, this, "trx Rollback Excep."+" Date Not Save. "+info);
				}
			}
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again.");
		}
		finally
		{
			if(trx != null){
				trx.close();
				trx = null;
			}
	   }
	}
	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	
	private void payment_isCheck(){
		try{
			MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
			
			if(AD_Org_ID == 0){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Organization.");
				isEntered = false;
				return;
			}
			
			if(!bill.IsCash())
			{
				if(C_Bank_Account_ID == 0){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Bank Account.");
					isEntered = false;
					return;
				}
			}
			
			if(C_Activity_ID == 0){
				//FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Activity.");
				//return;
			}
			if(AD_TrxOrg_ID == 0){
				//FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Trx Organization.");
				//return;
			}
			/**
			 * Rifat added for check Withholding Tax Payable- Vendors
			 * Date 05 Dec 2020
			 */
			int Withholding_Tax_ID=getWithholding_Tax();
			if(Withholding_Tax_ID<1) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Withholding Tax Payable- Vendors Service Product Not Found");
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
				FDialog.error(m_WindowNo, this, "FillMandatory", "Withholding VAT Payable-Vendors Service Product Not Found");
				isEntered = false;
				return;
			}
			//Shusmita end
			
			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Transaction Date .");
				isEntered = false;
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen1);
				isEntered = false;
				return ;
			}
			if(!bill.IsCash())
			{
				if(checkNoField.getValue() == null || checkNoField.getValue().equals("")){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Check No.");
					isEntered = false;
					return;
				}
			}
			
			BigDecimal payAmount=Env.ZERO;
			if(payAmtField.getValue() !=null){
				payAmount=(BigDecimal)payAmtField.getValue();				
				if( payAmount.compareTo(Env.ZERO) <= 0){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Payment amount must be greater than zero.");
					isEntered = false;
					return;
				}
			}
			else{
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please give valid payment amount.");
				isEntered = false;
				return;
				
			}
			
			
			
			//============Added on 07-08-2017 by Shusmita============
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

			if(AD_Client_ID > 1000000){ //======For kazi Farm 1000000
				if(depositDateField.getValue() == null){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Deposit Date is mandatory for KFIL and KML.");
					isEntered = false;
					return;
				}
				if(AD_Client_ID == 1000001 && C_Activity_ID == 0){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Activity is mandatory for KFIL.");
					isEntered = false;
					return;
				}
			}
			
			boolean is_selected=false;
			
			
			//int bpartnerID=(Integer)bpartnerField.getValue();
			MBPartner billbp=new MBPartner(Env.getCtx(),m_C_BPartner_ID,null);
			
			MBankAccount bc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
			
			/*Blocked By priyanka to stop checking with bank account ,06-11-2019*/
			/*
			 * 
			if(!bill.IsCash())
			{
				if(actualPayAmt.compareTo(bc.getCurrentBalance()) > 0){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Payment Amount is greater than bank balance.");
					return;
				}
			}
			*/
			
			String givenMovementList_msg="<b><font size=1> Confirm Invoice </font></b>";
			givenMovementList_msg=givenMovementList_msg+"<br>" +
					"<table border='1'>" +
						"<tr BGCOLOR='#C0C0C0'>" +
						"<td><font size=1>Bank Account</font></td>"+
						"<td><font size=1>"+bc.getAccountNo()+"</font></td>"+					
						"<td><font size=1>Business Partner</font></td>"+
						"<td colspan=2><font size=1>"+billbp.getValue()+"-"+billbp.getName()+"</font></td>" +
						"<td><font size=1>Trx Date </font></td>"+
						"<td><font size=1>"+DateAcct+"</font></td>" +
						"</tr>" ;
			
			givenMovementList_msg=givenMovementList_msg+		
					"<tr BGCOLOR='#339999'>" +
					"<td ><font size=1>Inv Docno</font></td>" +
					"<td ><font size=1>Inv Amount</font></td>" +
					"<td  ><font size=1>Paid Amount</font></td>" +
					"<td ><font size=1>Writeoff Amount</font></td>" ;
			
			BigDecimal grandTotal=Env.ZERO;
			BigDecimal totalwrtOff=Env.ZERO;
			BigDecimal totalUnAllocatedAmt=Env.ZERO; //=====added on 2020-01-23
			
			for(int i=0;i<invList.size();i++){
					is_selected=true;
					Vector line=(Vector)invList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					//WNumberEditor writeAmt=(WNumberEditor)line.get(2);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					//BigDecimal writeOffAmt=(BigDecimal)writeAmt.getValue();
					grandTotal=grandTotal.add(payamt);
					//totalwrtOff=totalwrtOff.add(writeOffAmt);
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					
					BigDecimal totalPayAmt=payamt; //.add(writeOffAmt);
					
					BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					totalUnAllocatedAmt=(totalUnAllocatedAmt.add(ununallocatedAmt));//.setScale(5,BigDecimal.ROUND_HALF_UP); //=====added on 2020-01-23
					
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

					/*if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					if(writeOffAmt.compareTo(Env.ZERO)<0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					if(writeOffAmt.compareTo(Env.ONE)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Write Off amount should be less than one for invoice : "+inv.getDocumentNo());
						return;
					}	*/
					if(totalPayAmt.compareTo(ununallocatedAmt)>0)
					{
						//FDialog.error(m_WindowNo, this, "Error", " Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						//return;
					}	
					
					
					if(C_Activity_ID != 0 && C_Activity_ID != inv.getC_Activity_ID() )
					{
						//FDialog.error(m_WindowNo, this, "Error", "Entered Activity is not matched for invoice : "+inv.getDocumentNo());
						//return;
					}
					
					givenMovementList_msg=givenMovementList_msg+"" +
				      		"<tr>" +
				      		"<td BGCOLOR='#87AFC7'><font size=-2>"+inv.getDocumentNo()+"</font></td>" +
				      		"<td BGCOLOR='#FFFF00'><font size=-2>"+inv.getGrandTotal()+"</font></td>" +
				      		"<td BGCOLOR='#FFFF00'><font size=-2>"+payamt+"</font></td>" +
							"</tr>" ;							
			}
			
			grandTotal=grandTotal.setScale(0, BigDecimal.ROUND_FLOOR);
            /*			
            if(grandTotal.compareTo(payAmount)>0)
			{
				FDialog.error(m_WindowNo, this, "Error", "Payment amount can not be less than total Paid amount of all Invoice added in this bill.");
				return;
			}
            */	
			//MBillChecking bll=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
			if(!bill.isAdvancePayment()) {
				if(totalUnAllocatedAmt.compareTo(payAmount)<0)
				{
					FDialog.error(m_WindowNo, this, "Error", "Payment amount can not be greater than total unallocated amount of all Invoices added in this bill.");
					isEntered = false;
					return;
				}	
			}
		
			givenMovementList_msg=givenMovementList_msg+		
			"<tr BGCOLOR='#C0C0C0'><td><font size=1.5>Grand Total : </font></td>" +
			"<td colspan=2 align=right><font size=1.5>"+grandTotal+"</font></td>" +
			"<td align=right><font size=1.5>"+totalwrtOff+"</font></td>" +

			"</tr>";	
			
			givenMovementList_msg=givenMovementList_msg+"</table><table>";
			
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
					FDialog.error(m_WindowNo, this, "FillMandatory", "No Cash Book Found Of This Organization.");
					isEntered = false;
					return;
				}
				
			}
			
			try {
				FDialog.ask(m_WindowNo,this,"", ""+msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
							
									/*payment_Save();
									isEntered = false;*/
									
									if(!bill.IsCash())
									{
										payment_Save();
										isEntered = false;
									}
									else
									{
										makeCashPayment(); /*added by priyanka*/
										isEntered = false;
									}
									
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
				e.printStackTrace();
				isEntered=false;
			}
			
			
											
		}
		
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
	}

	int paymentId=0;
	int print_ID=0;
	private void payment_Save()
	{
		try
		{
			if(AD_Org_ID == 0){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Organization.");
				isEntered = false;
				return;
			}
			
			if(C_Bank_Account_ID == 0){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Bank Account.");
				isEntered = false;
				return;
			}

			if(AD_TrxOrg_ID == 0){
				//FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Trx Organization.");
				//return;
			}
			

			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Transaction Date .");
				isEntered = false;
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen1);
				isEntered = false;
				return ;
			}	
			BigDecimal payAmount=Env.ZERO;
			if(payAmtField.getValue() !=null){
				payAmount=(BigDecimal)payAmtField.getValue();				
				if( payAmount.compareTo(Env.ZERO) <= 0){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Payment amount must be greater than zero.");
					isEntered = false;
					return;
				}
			}
			else{
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please give valid payment amount.");
				isEntered = false;
				return;
				
			}
			/**
			 * Rifat added for check Withholding Tax Payable- Vendors
			 * Date 05 Dec 2020
			 */
			int Withholding_Tax_ID=getWithholding_Tax();
			if(Withholding_Tax_ID<1) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Withholding Tax Payable- Vendors Service Product Not Found");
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
				FDialog.error(m_WindowNo, this, "FillMandatory", "Withholding VAT Payable-Vendors Service Product Not Found");
				isEntered = false;
				return;
			}
			//Shusmita end

			
			//============Added on 07-08-2017 by Shusmita============
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

			if(AD_Client_ID > 1000000){ //======For kazi Farm 1000000
				if(depositDateField.getValue() == null){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Deposit Date is mandatory for KFIL and KML.");
					isEntered = false;
					return;
				}
				if(AD_Client_ID == 1000001 && C_Activity_ID == 0){
					FDialog.error(m_WindowNo, this, "FillMandatory", "Activity is mandatory for KFIL.");
					isEntered = false;
					return;
				}
			}
			
			boolean is_selected=false;
			BigDecimal totalUnAllocatedAmt=Env.ZERO; //=====added on 2020-01-23
			
			for(int i=0;i<invList.size();i++){
	
					is_selected=true;
					Vector line=(Vector)invList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();

					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					
					BigDecimal totalPayAmt=payamt; //.add(writeOffAmt);
					
					BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					totalUnAllocatedAmt=totalUnAllocatedAmt.add(ununallocatedAmt); //=====added on 2020-01-23

					int invOrg_id=invOrgCheckWithGivenOrg(invID);
					MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
					
					if(invOrg_id <= 0){
						FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org.getName());
						isEntered = false;
						return;
					}

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						//FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						//return;
					}

					if(totalPayAmt.compareTo(ununallocatedAmt)>0)
					{
						//FDialog.error(m_WindowNo, this, "Error", " Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						//return;
					}	

					if(C_Activity_ID != 0 && C_Activity_ID != inv.getC_Activity_ID() )
					{
						//FDialog.error(m_WindowNo, this, "Error", "Entered Activity is not matched for invoice : "+inv.getDocumentNo());
						//return;
					}			
			}
			MBillChecking bll=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
			if(!bll.isAdvancePayment()) {
				if(totalUnAllocatedAmt.compareTo(payAmount)<0)
				{
					FDialog.error(m_WindowNo, this, "Error", "Payment amount can not be greater than total unallocated amount of all Invoices added in this bill.");
					isEntered = false;
					return;
				}	
			}
			
			if(AD_TrxOrg_ID <= 0){
				AD_TrxOrg_ID = AD_Org_ID;
			}
			
			
			String payTo="";
			
			if(payToField.getValue() != null)
				payTo = payToField.getValue();
			
			String accPay="N";
			if(accPayField.isChecked()) accPay="Y";
			
			MBankAccount bc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);

			Boolean isCommit=true;
			info="";
	      	trx=null;
	      	trx = Trx.get(Trx.createTrxName(trxName), true);
	      	//trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	       //trx.getConnection().setAutoCommit(false);
	      	//sp1=trx.setSavepoint("sp1");
	    	trx.start();

			String paymentDocNo_str_All=""; 
			String paymentID_str_All=""; 
			boolean isHeaderSave=false;
			MAllocationHdr alloc=null;
			int allocationHeader_ID=0;

	      	if(trx.isActive())
		    {
		      	set_TrxName(trx.getTrxName());

				try
				{
					
					boolean IsReceipt=false;
					String paymentDocNo_str=""; 
					
					String desc=billNoField.getValue()+"|"+descField.getValue();
					
					//if(billNoField.getValue() != null && !billNoField.equals("")){
					//desc= billNoField.getValue()+"|"+descField.getValue();
					//}

					MPaymentExt pay=new MPaymentExt(Env.getCtx(), 0, get_TrxName());
					pay.setAD_Org_ID(AD_Org_ID);	
					pay.setIsReceipt(IsReceipt);
					pay.setC_BPartner_ID(C_BPartner_ID);
					pay.setDocStatus(pay.DOCSTATUS_Drafted);
					pay.setDocAction(pay.DOCACTION_Complete);
					pay.setDateAcct(DateAcct);
					pay.setDateTrx(DateAcct);
					if(C_Activity_ID > 0)
						pay.setC_Activity_ID(C_Activity_ID); 
					pay.setC_BankAccount_ID(C_Bank_Account_ID);
					pay.setAD_OrgTrx_ID(AD_Org_ID); 
					pay.setDescription(desc);
					pay.setC_Currency_ID(322); //BDT
					pay.setPayAmt(actualPayAmt);
					pay.setR_PnRef_DC(accPay+"-"+payTo);

					if(checkNoField.getValue() != null && !checkNoField.getValue().equals("")){
						pay.setCheckNo(checkNoField.getValue());
						pay.setDocumentNo(checkNoField.getValue());
					}
					
					if(moneyReceiptField.getValue() != null && !moneyReceiptField.getValue().equals("")){
						pay.setmrnumber(moneyReceiptField.getValue());
					}
					if(bdepositNoField.getValue() != null && !bdepositNoField.getValue().equals("")){
						pay.setA_Name(bdepositNoField.getValue());
					}
					if(depositDateField.getValue() != null ){
						Timestamp datedeposit = (Timestamp)depositDateField.getValue();
						pay.setdatedeposit(datedeposit);					
					}
		
					MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
					if(bill.isAdvancePayment() && bill.getC_Order_ID() > 0){
						pay.setC_Order_ID(bill.getC_Order_ID()); 
					}
					//===Added by Shusmita on 2024-09-23 for advance payment with charge
					
					if(bill.isAdvancePayment()){
						pay.setisAdvancePayment("Y");
						pay.setadvCharge_ID(bill.getadvPay_Charge_ID());
					}
		
					//==End on 2024-09-23
		
					boolean isSaveSO=pay.save();
					paymentId=pay.get_ID();
					
					if(!isSaveSO)
					{
						isCommit=false;
						info=info+"\n<font color=red size=3>Error : Payment not saved.<font>";
					}
					else
					{
						String sms="";
						paymentId=pay.get_ID();
						paymentDocNo_str=pay.getDocumentNo();
						sms=paymentDocNo_str+" Payment Id:"+paymentId;
						if(paymentDocNo_str_All.equals("")){
							paymentDocNo_str_All=paymentDocNo_str;
						}
						else{
							paymentDocNo_str_All=paymentDocNo_str_All+","+paymentDocNo_str;
						}
						if(paymentID_str_All.equals("")){
							paymentID_str_All=""+paymentId;
						}
						else{
							paymentID_str_All=paymentID_str_All+","+paymentId;
						}
						
					}			
					
					boolean isProcessed=false;
					BigDecimal paidAmt=actualPayAmt;
					if(isCommit !=false){
						isProcessed=pay.processIt(pay.DOCACTION_Complete);
						if(isProcessed && isCommit !=false)
						{
							pay.setDocStatus("CO");
							boolean isInvSave=pay.save();
							if(isInvSave != false){
								/**
								 * Rifat added For TDS 
								 */
								for (int i=0; i<invList.size()&&paidAmt.compareTo(Env.ZERO)>0&& (isCommit==true) ; i++)
								{										
									Vector line=(Vector)invList.get(i);
									BigDecimal TDSAmt=(BigDecimal)line.get(2);
									int X_T_Bill_MR_ID=(Integer)line.get(3);
									int invID=(Integer)line.get(0);
									if(invID>0 && X_T_Bill_MR_ID>0 && TDSAmt.signum()!=0)
										isCommit=CreateInvoice(X_T_Bill_MR_ID,invID,TDSAmt,Withholding_Tax_ID,"TDS");
									
									//====Added by Shusmita on 2023-01-31 For VDS
									X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
									if(invID>0 && X_T_Bill_MR_ID>0 && blmr.getVDS_Amt().signum()!=0) {
										isCommit=CreateInvoice(X_T_Bill_MR_ID,invID,blmr.getVDS_Amt(),Withholding_VAT_ID,"VDS");
									}
								}
								//rifat end
								for (int i=0; i<invList.size()&&paidAmt.compareTo(Env.ZERO)>0&& (isCommit==true) ; i++)
								{										
									Vector line=(Vector)invList.get(i);
									int invID=(Integer)line.get(0);

									WNumberEditor payAmt=(WNumberEditor)line.get(1);
									//WNumberEditor writeAmt=(WNumberEditor)line.get(2);
									//WNumberEditor overUnderPayment=(WNumberEditor)line.get(3);
									MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());

									BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

									BigDecimal payamt=(BigDecimal)payAmt.getValue();
									BigDecimal writeOffAmt=Env.ZERO; //(BigDecimal)writeAmt.getValue();
									//BigDecimal overUnderAmt=(BigDecimal)overUnderPayment.getValue();\
									/**
									 * Rifat added For TDS 
									 */
									BigDecimal TDSAmt=(BigDecimal)line.get(2);
									payamt=payamt.subtract(TDSAmt);
									//rifat END
									
									//====added on 2023-03-19 to Subtract VDS amount 
									int X_T_Bill_MR_ID=(Integer)line.get(3);
									X_T_Bill_MR blmr= new X_T_Bill_MR (Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
									payamt=payamt.subtract(blmr.getVDS_Amt());
									//===End
									
									//==================Added on 28-08-2019 by Shusmita====
									if(payamt.compareTo(Env.ZERO) <= 0){
										continue;
									}
									
									//===========added on 2019-09-24
									if(payamt.compareTo(unallocatedAmt) > 0) 
										payamt = unallocatedAmt;
									
									//==================End by Shusmita
									
									//==================Added on 10-07-2019 ==========
									if(payamt.compareTo(paidAmt) >= 0){
										payamt = paidAmt;
										paidAmt=Env.ZERO;
									}
									else{
										paidAmt=paidAmt.subtract(payamt);
									}
									//============End
									
									BigDecimal overUnderAmt=unallocatedAmt.subtract(payamt);
									
									//=========Newly added on 02-07-2019 after going live
									
									if((overUnderAmt.abs()).compareTo(Env.ONE) < 0){
										writeOffAmt=overUnderAmt;
										overUnderAmt=Env.ZERO;
									}
									//=========End added on 02-07-2019 after going live
									
									if(!isHeaderSave && isCommit !=false){
										alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
										alloc.setAD_Org_ID(inv.getAD_Org_ID());
										alloc.setC_Currency_ID(322); //BDT
										alloc.setDateAcct(DateAcct);
										alloc.setDateTrx(DateAcct);
										boolean isAllocSave=alloc.save();
										if(isAllocSave){
											isHeaderSave=true;
											allocationHeader_ID=alloc.getC_AllocationHdr_ID();
										}
										else{
											info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
											isCommit=false;
										}
									}
									
									if(isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0 && isCommit !=false){
										MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
										aLine.setAD_Org_ID(inv.getAD_Org_ID());
										aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
										aLine.setC_BPartner_ID(inv.getC_BPartner_ID());
										aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
										aLine.setDateTrx(DateAcct);							
										aLine.setC_Payment_ID(pay.getC_Payment_ID());
										aLine.setAmount(payamt.negate());
										aLine.setWriteOffAmt(writeOffAmt.negate());
										aLine.setOverUnderAmt(overUnderAmt.negate());
										if(!aLine.save()){
											info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
											isCommit=false;
										}
									}
		
								}
							}
							else
							{
								isCommit=false;
								info=info+"\n<font color=red size=3>Error : Payment  Not Saved.\n";
							}
						}
						else{
							isCommit=false;
							info=info+"\n<font color=red size=3>Error : Payment :"+pay.getDocumentNo()+" Not Completed.\n";
						}
					}
				
					
				if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
					String docstatus=alloc.completeIt();
					if(docstatus.equals(alloc.DOCSTATUS_Completed)){
						alloc.setDocStatus(docstatus);
						if(!alloc.save()){
							info=info+"Allocation header not saved";
							isCommit=false;
						}
					}
					else{
						info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
						isCommit=false;
					}
				}
				if(isCommit == true){
					X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
					billCheck.setisPaymentCreated(true);
					billCheck.setC_Payment_ID(pay.getC_Payment_ID());
					if(!billCheck.save()){
						info=info+"\n<font color=red size=3>Error :Bill Checking not updated.</font>";
						isCommit=false;
					}

				}

					if(isCommit!=false){
						//trx.getConnection().commit();
						trx.commit();
						
						info=info+" Payment Document No : "+paymentDocNo_str_All;
						info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					//	SessionManager.getAppDesktop().closeActiveWindow();
						//boolean ask1=FDialog1.print(m_WindowNo, this,"" ,info)
						dispose();
						/*if(ask1)
						{
							try{
								printPayment(allocationHeader_ID,paymentID_str_All,paymentId);
								//printPaymentReceipt();
							}
							catch(Exception e){
								e.printStackTrace();
								FDialog.error(m_WindowNo, this, "Cheque can not be printed.");
							}
						}*/
						try {
							int  allHDR_id=allocationHeader_ID;
							String  paymentID_str=paymentID_str_All;
							
							FDialog.ask(m_WindowNo,this,"", ""+info, new Callback<Boolean>() {
								
								@Override
								public void onCallback(Boolean result) 
								{
										if(result)
										{
											try{
												printPayment(allHDR_id,paymentID_str,paymentId);
												//printPaymentReceipt();
											}
											catch(Exception e){
												e.printStackTrace();
												//FDialog.error(m_WindowNo, this, "Cheque can not be printed.");
											}
										}
										
								}
							});
						} 
						catch (Exception e) {
							
						}
						
						String emailMsg="";
						/* Blocked temporarily as Email is not set up in live server */				
						//emailMsg=sendEMailToBank(checkNoField.getValue(),paymentDocNo_str_All,actualPayAmt,DateAcct);
						int sms_no=sendConfirmationSMS(C_BPartner_ID,actualPayAmt,checkNoField.getValue(),DateAcct);
						if(sms_no > 0){
							emailMsg=emailMsg+"</br> SMS is sent to Business Partner";
						}
						else{
							emailMsg=emailMsg+"</br> SMS can not be sent.";
						}
					
						FDialog.info(m_WindowNo, this,emailMsg);
						
					}
					else{
						FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again. <br>"+info);
						try
						{
							trx.rollback();
							//trx.getConnection().rollback(sp1);
						}
						catch(Exception e1)
						{
							System.out.println("Excep111"+e1.getMessage());
						}
						
					}
						
			}
			catch(Exception ex)
			{
				isSave=false;
				
				try
				{
					trx.rollback();
					//trx.getConnection().rollback(sp1);
				}
				catch(Exception e1)
				{
					System.out.println("Excep111"+e1.getMessage());
				}
				FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again.");
				
			}
			//isSave=true;
			finally{
				if(trx != null){
					  trx.close();
					  trx = null;
				}
				set_TrxName(null);
			 }
		    }
			else { // Transaction is not active
				FDialog.info(m_WindowNo, this, "<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>");
			}	
	
		
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(m_WindowNo, this, "Payment not saved.Please try Again.");
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
				set_TrxName(null);
		   }		
	}
	
	private String sendEMailToBank(String checkNo,String paymentDocNo_str_All,BigDecimal actualPayAmt,Timestamp DateAcct)
	{
		String msg="";
		
		try{
			MOrg org = new MOrg(Env.getCtx(),AD_Org_ID,null);
			MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
			MBankAccount bnc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
			MBank bnk=new MBank(Env.getCtx(),bnc.getC_Bank_ID(),null);
			MClientExt client = new MClientExt (Env.getCtx(), Env.getAD_Client_ID(Env.getCtx()), get_TrxName());
			//MMailText mailtext = new MMailText(Env.getCtx(),getNode().getR_MailText_ID(),null);
	
			String subject = "Positive Pay Instruction" ;
	
			/*String message = "Positive Pay Instruction :"
							+"\n\n From Company Account Name :- "+org.getName()+",Account No. "+bnc.getAccountNo()+",Favouring:- "+bp.getName()
			 				+"\n Cheque No. "+checkNo+",Cheque Amount= "+df.format(actualPayAmt.setScale(2, BigDecimal.ROUND_HALF_UP))+"/- dated: "+DateAcct
			 				+"\n\nHonoring Instruction :-"
			 				+"\nPlease honor the above referred cheque on due presentation by any bank in Bangladesh"
			 				+"\n\nThis is an auto generated mail by"
			 				+ "\nTreasury department"
			 				+ "\nKazi Farm Group";*/
			
			DateFormat dateFormat = new SimpleDateFormat("dd.mm.yyyy");
			
			String message = ""
					+"<br><br>From Company Account Name :- "+org.getName()+",Account No. "+bnc.getAccountNo()+",Favouring:- "+bp.getName()
	 				+"<br>Cheque No. "+checkNo+",Cheque Amount= "+df.format(actualPayAmt.setScale(2, BigDecimal.ROUND_HALF_UP))+"/- dated: "+dateFormat.format(DateAcct)
	 				+"<br><br>Honoring Instruction :-"
	 				+"<br>Please honor the above referred cheque on due presentation by any bank in Bangladesh"
	 				+"<br><br>This is an auto generated mail by"
	 				+ "<br>Treasury department"
	 				+ "<br>Kazi Farm Group";
			
		
									
			String to = bnk.get_ValueAsString("EMail");
			
			if(to!=null && !to.equals("")){
				if(!to.contains("@")){
					msg = "Valid Email ID not found For Bank. Email ID : "+to;
				}
				else{
					boolean isSendMail=client.sendEMailWithHtml(to, subject, message, null,true);;
					
					if(isSendMail){
						msg = "Email sent to Bank : "+bnk.getName()+" [ "+bnk.getDescription()+"] successfully.";
					}
					else{
						msg = "Email can not be sent to Bank : "+bnk.getName()+" [ "+bnk.getDescription()+"]";
					}
				}
			}
			else{
				msg = "Email ID not found For Bank.";;
			}
	
			
		}
		catch(Exception e){
			e.printStackTrace();
			msg = "Email can not be sent to Bank.";;
		}
		return msg;
	}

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
	
	
	private void cmd_selection (Object source)
	{
		
		//log.log(Level.SEVERE, "not found - " + source);
	}	//	cmd_selection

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
	}
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();		
		
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
			}
			else
			{
				AD_Org_ID=0;
			}
			bankAccField.removeAllItems();
			bankAccField.setRows(1);
			bankAccField.setMold("select");
			/*KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
			
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			}*/
			if(AD_Org_ID > 0){
				ArrayList allinvList=getAllInvList();
				for(int i=0;i<allinvList.size();i++){
					int C_Invoice_ID=(Integer)allinvList.get(i);
			        
					if(invList != null && invList.size() > 0){
						if(invIDList.contains(C_Invoice_ID)){
							FDialog.error(m_WindowNo, "Entered invoice is already added.");
							return;
							}
						addInvoiceLine(C_Invoice_ID);
					}
					else{
						addInvoice();
						addInvoiceLine(C_Invoice_ID);
					}
				}
			}
			else{
				addInvoice();
			}
		}

		
		else if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();
			}		
		}

		/*else if (name.equals("C_Invoice_ID"))
		{
			if(value !=null)
			{
				invField.setValue(value);
				C_Invoice_ID = ((Integer)value).intValue();
				
				if(AD_Org_ID <= 0){
					FDialog.error(m_WindowNo, "Please Select Organization.");
					return;
				}			
				if(C_Invoice_ID > 0){
					
					MInvoice inv = new MInvoice(Env.getCtx(),C_Invoice_ID,null);
					int invOrg_id=invOrgCheckWithGivenOrg(C_Invoice_ID);
					
					if(invOrg_id <= 0){
						MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
						FDialog.error(m_WindowNo, "Selected Invoice Org is not matched with given Org or it's child org.</br> Invoice Org : "+org.getName());
						return;
					}
					if(inv.isPaid() == true){
						FDialog.error(m_WindowNo, "Entered invoice is already paid.");
						return;
					}
					if(inv.isSOTrx() == true){
						FDialog.error(m_WindowNo, "Please enter only purchase invoice.");
						return;
					}
					if(C_Activity_ID > 0 && inv.getC_Activity_ID() != C_Activity_ID){
						FDialog.error(m_WindowNo, "Entered invoice's activity is not same as selected activity.");
						return;
					}

					if(invList != null && invList.size() > 0){
						if(invIDList.contains(C_Invoice_ID)){
							FDialog.error(m_WindowNo, "Entered invoice is already added.");
							return;
							}
						addInvoiceLine(C_Invoice_ID);
					}
					else{
						addInvoice();
						addInvoiceLine(C_Invoice_ID);
					}
				}
				invField.setValue(null);
				invField.setValue("");
				C_Invoice_ID=0;
			}		
		}*/
		else if (name.equals("actualPayAmtField")){
			hm.clear();
			BigDecimal totalPayment=Env.ZERO;
			BigDecimal actpayamt=Env.ZERO;

			if(value !=null)
			{
				actpayamt = (BigDecimal)value;
			}
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{					
					Vector invLine=(Vector)invList.get(i);
					int invID=(Integer)invLine.get(0);
					WNumberEditor payAmt=(WNumberEditor)invLine.get(1);
					WNumberEditor writeAmt=(WNumberEditor)invLine.get(2);
					WNumberEditor overUnderPayment=(WNumberEditor)invLine.get(3);

					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					
					BigDecimal actpayamt1=actpayamt.subtract(unallocatedAmt);
					
					if(actpayamt.compareTo(Env.ZERO) <= 0){
						payAmt.setValue(Env.ZERO);	
					}
					else{
						if(actpayamt1.compareTo(Env.ZERO) <= 0 ){
							payAmt.setValue(actpayamt);
							BigDecimal overUnderPayAmt=unallocatedAmt.subtract(actpayamt);
							overUnderPayment.setValue(overUnderPayAmt);
							if(overUnderPayAmt.compareTo(Env.ZERO) > 0 && overUnderPayAmt.compareTo(Env.ONE) < 0){
								writeAmt.setValue(overUnderPayAmt);
							}

						}
						else{
							payAmt.setValue(unallocatedAmt);
							overUnderPayment.setValue(Env.ZERO);
							writeAmt.setValue(Env.ZERO);

						}
					}
					
					actpayamt=actpayamt.subtract(unallocatedAmt);
					
					BigDecimal payamt=Env.ZERO;
					
					if(payAmt.getValue() != null)
						payamt=(BigDecimal)payAmt.getValue();
					
					totalPayment=totalPayment.add(payamt);
					
					int key=inv.getC_BPartner_ID();
							
					if(hm.containsKey(key))
					{
						ArrayList invlist=(ArrayList)hm.get(key);
						BigDecimal payTotal=((BigDecimal)invlist.get(invlist.size()-1)).add(payamt);
						invlist.remove(invlist.size()-1);
						invlist.add(invLine);
						invlist.add(payTotal);
						
						hm.put(key,invlist);
					}else{
						ArrayList invlist=new ArrayList();
						invlist.add(invLine);
						invlist.add(payamt);
						hm.put(key,invlist);
					}
				}
			}	
			
			payAmtField.setValue(totalPayment);

		}
		else if (name.equals("paidAmt")){
			hm.clear();
			BigDecimal totalPayment=Env.ZERO;

			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{					
					Vector invLine=(Vector)invList.get(i);
					int invID=(Integer)invLine.get(0);
					WNumberEditor payAmt=(WNumberEditor)invLine.get(1);
					WNumberEditor writeAmt=(WNumberEditor)invLine.get(2);
					WNumberEditor overUnderPayment=(WNumberEditor)invLine.get(3);

					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					
					BigDecimal payamt=Env.ZERO;
					
					if(payAmt.getValue() != null)
						payamt=(BigDecimal)payAmt.getValue();
					
					BigDecimal overUnderPayAmt=unallocatedAmt.subtract(payamt);
					overUnderPayment.setValue(overUnderPayAmt);
					
					if(overUnderPayAmt.compareTo(Env.ZERO) > 0 && overUnderPayAmt.compareTo(Env.ONE) < 0){
						writeAmt.setValue(overUnderPayAmt);
					}
					
					totalPayment=totalPayment.add(payamt);
					
					int key=inv.getC_BPartner_ID();
							
					if(hm.containsKey(key))
					{
						ArrayList invlist=(ArrayList)hm.get(key);
						BigDecimal payTotal=((BigDecimal)invlist.get(invlist.size()-1)).add(payamt);
						invlist.remove(invlist.size()-1);
						invlist.add(invLine);
						invlist.add(payTotal);
						
						hm.put(key,invlist);
					}else{
						ArrayList invlist=new ArrayList();
						invlist.add(invLine);
						invlist.add(payamt);
						hm.put(key,invlist);
					}
				}
			}
			
			payAmtField.setValue(totalPayment);
		}
		/*else if (name.equals("writeOffAmt")){
			hm.clear();
			BigDecimal totalPayment=Env.ZERO;

			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{					
					Vector invLine=(Vector)invList.get(i);
					int invID=(Integer)invLine.get(0);
					WNumberEditor payAmt=(WNumberEditor)invLine.get(1);
					WNumberEditor writeAmt=(WNumberEditor)invLine.get(2);

					BigDecimal payamt=Env.ZERO;
					BigDecimal writeOffAmt=Env.ZERO;
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					
					if(writeAmt.getValue() != null){
						writeOffAmt=(BigDecimal)writeAmt.getValue();
					}

					if(writeOffAmt.compareTo(Env.ZERO)<0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					if(writeOffAmt.compareTo(Env.ONE)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Write Off amount should be less than one for invoice : "+inv.getDocumentNo());
						return;
					}
					if(payAmt.getValue() != null){
						payamt=(BigDecimal)payAmt.getValue();
					}
					
					if(writeAmt.getValue() != null){
						payamt=payamt.subtract(writeOffAmt);
						payAmt.setValue(payamt);
					}
										
					totalPayment=totalPayment.add(payamt);
					
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					
					int key=inv.getC_BPartner_ID();
							
					if(hm.containsKey(key))
					{
						ArrayList invlist=(ArrayList)hm.get(key);
						BigDecimal payTotal=((BigDecimal)invlist.get(invlist.size()-1)).add(payamt);
						invlist.remove(invlist.size()-1);
						invlist.add(invLine);
						invlist.add(payTotal);
						
						hm.put(key,invlist);
					}else{
						ArrayList invlist=new ArrayList();
						invlist.add(invLine);
						invlist.add(payamt);
						hm.put(key,invlist);
					}
				}
			}
			
			payAmtField.setValue(totalPayment);
		}*/
		
	}   //  vetoableChange
	
		
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	
	public boolean printPayment(int C_AlloocationHdr_ID,String C_Payment_ID,int payment_ID) {

		X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
				
		if(billCheck.isAdvancePayment()){
			sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
					+ "FROM AD_Process "
					+ "WHERE Name='Cheque Print Format' ";
		}
		else{
			sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
					+ "FROM AD_Process "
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
			if(billCheck.isAdvancePayment()){
				para.setParameterName("C_Payment_ID");
				para.setP_Number(payment_ID);
				para.setInfo("C_Payment_ID");
			}
			else{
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
		
		try{
			trx1 = Trx.get(Trx.createTrxName(trxName1), true);
			ReportStarter pp = new ReportStarter();
			boolean isprint=pp.startProcess(Env.getCtx(), m_pi, trx1);
			if(isprint){
				//try {
					String updateSql = "Update C_Payment set isprinted='Y' where C_Payment_ID in ("+C_Payment_ID+")" ;
					int a=DB.executeUpdate(updateSql);		
				//} catch (Exception e) {
				//	e.printStackTrace();
				//}
			}
			else{
				//try {
					String updateSql = "Update C_Payment set R_PnRef_DC='' where C_Payment_ID="+C_Payment_ID ;
					int a=DB.executeUpdate(updateSql);		
				//} catch (Exception e) {
					//e.printStackTrace();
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
	
	public boolean printPaymentReceipt() {

		X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "";

		sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
					+ "FROM AD_Process "
					+ "WHERE Name='Payment Receipt' ";

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}

			rs.close();
			pstmt.close();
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
		
		m_pi = new ProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		
		try{
			trx1 = Trx.get(Trx.createTrxName(trxName1), true);
			ReportStarter pp = new ReportStarter();
			boolean isprint=pp.startProcess(Env.getCtx(), m_pi, trx1);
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
	
	private boolean CreateInvoice(int X_T_Bill_MR_ID,int invID,BigDecimal payAmt,int chargeID,String ptype){
		
		X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
		X_T_Bill_MR Bill_MR=new X_T_Bill_MR(Env.getCtx(),X_T_Bill_MR_ID,get_TrxName());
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
			info=info+" Can not save "+ptype+" Invoice.";
			IsCommit=false;
		}
		else{
			info=info+ptype+" Credit Memo Invoice : "+ invoice.getDocumentNo();
			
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
				info=info+" Can not save "+ptype+" Invoice Line for Product.";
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
	//Rifat end
	
}


