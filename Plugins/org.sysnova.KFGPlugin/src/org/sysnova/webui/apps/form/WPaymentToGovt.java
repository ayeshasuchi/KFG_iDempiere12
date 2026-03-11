package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WDateEditor;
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
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.X_C_BankAccount;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.MPaymentExt;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Challan;
import org.sysnova.model.X_T_ChallanLine;
import org.sysnova.model.X_T_MPF_Registration;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WPaymentToGovt implements IFormController, EventListener<Event>, ValueChangeListener
{
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WPaymentToGovt.class);
	
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label billSubmitDateLabel = new Label("Date From");
	private WDateEditor billSubmitDateField = new WDateEditor();
	
	private Label billSubmitDateToLabel = new Label("Date To");
	private WDateEditor billSubmitDateToField = new WDateEditor();
	
	private Label pOrgLabel = new Label("Organization");
	//private WEditor trxOrgField;
	private Listbox trxOrgField = new Listbox();

	
	private Label bankAccLabel = new Label("Bank Account");
	private Listbox bankAccField = new Listbox();
	
	private Label bankBalanceLabel = new Label("Bank Balance");
	private Label bankBalanceField = new Label();
	
	private Label checkNoLabel = new Label("Check no");
	private Textbox checkNoField = new Textbox();
	
	private Label payToLabel = new Label("Pay To");
	private Textbox payToField = new Textbox();
	
	private Label accPayLabel = new Label("Acc Payee Print");
	private Checkbox accPayField = new Checkbox();
	
	private Label printLabel = new Label("Print");
	private Listbox printField = new Listbox();
	
	private Label moneyReceiptLabel = new Label("Money Receipt No");
	private Textbox moneyReceiptField = new Textbox();
	
	private Label bdepositNoLabel = new Label("Bank Deposit Slip No");
	private Textbox bdepositNoField = new Textbox();
	
	private Label depositDateLabel = new Label("Deposit Date");
	private WDateEditor depositDateField = new WDateEditor();
	
	private Label trxDateLabel = new Label("Account Date");
	private WDateEditor trxDateField = new WDateEditor();
	
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	
	private Label challanTypelbl = new Label("Challan Type");
	private Listbox challanTypeField = new Listbox();
	
	private Label challanlbl = new Label("Challan");
	private Listbox challanField = new Listbox();
	
	private Label totallbl = new Label("Paid Amt");
	private WNumberEditor totalAmt = new WNumberEditor();
	
	
	Panel parameterPanel = new Panel();
	Panel issueDataListPanel = new Panel();
	int AD_Org_ID = 0;
	int C_Bank_Account_ID = 0;
	
	Row issueProductRow = null;
	Row issueProductColRow = null;
	
	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();
	ArrayList invoiceList = new ArrayList();
	private ArrayList invIDList = new ArrayList();
	private ArrayList paymentList = new ArrayList();
	
	private ArrayList m_selectionList = new ArrayList();
	
	String InvID_Str = null;
	Trx trx = null;
	private String info="";
	private String			m_trxName = null;
	boolean isSave=true; 
	DecimalFormat df = new DecimalFormat("#,###.00");
	int C_Activity_ID = 0;
	int challanTypeID = 0;
	int challanID = 0;
	
	BigDecimal totalPaidAmt = Env.ZERO;
	
	public WPaymentToGovt() 
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	}

	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			AD_Org_ID = 0;
		}
		else {
			if (((String) name).equals("AD_Org_ID")) 
			{
				if (value != "") 
				{
					AD_Org_ID = Integer.parseInt(("" + value));
					
					bankAccField.removeAllItems();
					KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
					
					for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
					{
						bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
					}
					C_Bank_Account_ID = 0;
					
					
					addProductLines();
					if(AD_Org_ID > 0)
					{
						addProductLines();
						if(invoiceList.size() > 0)
						{
							invoiceList.clear();
							invIDList.clear();
							InvID_Str = null;
						}
						invoiceList = getVatTaxList();
					}
					if(invoiceList.size() > 0)
					{
						for(int i = 0; i< invoiceList.size();i++)
						{
							int T_ChallanLine_ID = (int)invoiceList.get(i);
							addDisplay(T_ChallanLine_ID);
							
						}
						
					}
					
				}
				
			}
			
		}
		
		/*
		if(AD_Org_ID > 0)
		{
			addProductLines();
			if(invoiceList.size() > 0)
			{
				invoiceList.clear();
				invIDList.clear();
				InvID_Str = null;
			}
			invoiceList = getVatTaxList();
		}
		if(invoiceList.size() > 0)
		{
			for(int i = 0; i< invoiceList.size();i++)
			{
				//Vector productLine=(Vector)invoiceList.get(i);
				int T_ChallanLine_ID = (int)invoiceList.get(i);
				addDisplay(T_ChallanLine_ID);
				
			}
			
		}
		*/
		
	}
	
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == bankAccField)
		{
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
			
			if(C_Bank_Account_ID > 0)
			{
				MBankAccount bnc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
				MBank bnk=new MBank(Env.getCtx(),bnc.getC_Bank_ID(),null);
				bankBalanceField.setValue(""+df.format(bnc.getCurrentBalance().setScale(2,BigDecimal.ROUND_HALF_UP)));
			}
			
		}
		else if(source == challanTypeField)
		{
			challanTypeID = 0;
			ListItem listitemproduct = challanTypeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				challanTypeID=Integer.valueOf( productFieldKeyNamePair.getKey()+"").intValue();
				
				if(challanTypeID > 0)
				{
					challanField.removeAllItems();
					KeyNamePair[] challanFieldKeyNamePair = getChallan();
					
					for (int i = 0; i < challanFieldKeyNamePair.length; i++)
					{
						challanField.appendItem(challanFieldKeyNamePair[i].getName(), challanFieldKeyNamePair[i]);
					}
					
				}
				
			}
			
			
		}
		else if(source == challanField) 
		{
			challanID = 0;
			ListItem listitemproduct = challanField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				challanID=Integer.valueOf( productFieldKeyNamePair.getKey()+"").intValue();
				if(challanID > 0)
				{
					if(AD_Org_ID > 0)
					{
						addProductLines();
						if(invoiceList.size() > 0)
						{
							invoiceList.clear();
							invIDList.clear();
							InvID_Str = null;
						}
						invoiceList = getVatTaxList();
					}
					if(invoiceList.size() > 0)
					{
						for(int i = 0; i< invoiceList.size();i++)
						{
							//Vector productLine=(Vector)invoiceList.get(i);
							int T_ChallanLine_ID = (int)invoiceList.get(i);
							addDisplay(T_ChallanLine_ID);
							X_T_ChallanLine challanLine = new X_T_ChallanLine(Env.getCtx(), T_ChallanLine_ID, null);
							totalPaidAmt = totalPaidAmt.add(challanLine.getTaxAmt());
						}
						totalAmt.setValue(totalPaidAmt);
						
					}
				}
			}

		}
		
		else if (source == trxOrgField)
		{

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
			
			bankAccField.removeAllItems();
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
			
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			}
			C_Bank_Account_ID = 0;
			
			
			addProductLines();
			if(AD_Org_ID > 0)
			{
				addProductLines();
				if(invoiceList.size() > 0)
				{
					invoiceList.clear();
					invIDList.clear();
					InvID_Str = null;
				}
				invoiceList = getVatTaxList();
			}
			if(invoiceList.size() > 0)
			{
				for(int i = 0; i< invoiceList.size();i++)
				{
					int T_ChallanLine_ID = (int)invoiceList.get(i);
					addDisplay(T_ChallanLine_ID);
					
				}
				
			}
			
		}
		else if (source == activityField)
		{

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
		else if (source == printField)
		{
			
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		} 
		else if (source instanceof Button)
		{
			isCheck();
			
		}
		else if (source instanceof Checkbox || source instanceof Radio) 
		{
			InvID_Str = null;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (!isSelectionSelected(m_selectionList.get(i)))
				{
					//invIDList.remove(i);
					
				}
				
			}
			
		}
		
	}
	
	private void isCheck()
	{
		try {
		
		boolean isAtLeastOneSelected=false;
		InvID_Str = null;
		/*
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				isAtLeastOneSelected=true;
				
			}
			else
			{
				//invIDList.remove(i);
			}
		}
		*/
		
		if(trxDateField.getValue() == null){
			FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
			return;
			
		}
		
		/*
		if(isAtLeastOneSelected == false)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select At Least One.");
			return;
		}
		*/
		
		if(AD_Org_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Organization.");
			return;
		}
		
		if(C_Bank_Account_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Bank Account.");
			return;
		}
		
		if(invIDList.size() == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","No Invoices Selected.");
			return;
			
		}
		
		if(C_Activity_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Activity.");
			return;
		}
		
		String isPeriodOpen1= isPeriodOpen((Timestamp)trxDateField.getValue());
		if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
		{
			isPeriodOpen1="Period for Current Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
			return ;
		}
		

		
		MBankAccount bnc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
		if(totalPaidAmt.compareTo(bnc.getCurrentBalance()) > 0){
			FDialog.error(m_WindowNo, form, "Error","Payable Amount can not be greater than Bank Account Balance");
			return;
		}
		
		X_C_BankAccount bankAcct = new X_C_BankAccount(Env.getCtx(), C_Bank_Account_ID, null);
		
		String msg1="<br><b><font size=1>Payment Confirmation.</font></b>";
		String selectedMsg="";
		selectedMsg=selectedMsg+"" +
				"<tr BGCOLOR='#87AFC7'>" +
				"<td><font size=1> Paid Amount"+totalPaidAmt+"</font></td>" +
				"<td BGCOLOR='#FFFF00'>" +
					"<table>" +
					"<tr><td align='right'><font size=1>Bank Account:</font></td><td><font size=1>"+bankAcct.getName()+"</font></td></tr>" +
					"<tr><td align='right'><font size=1>Challan:</font></td><td><font size=1>"+challanID+"</font></td></tr>" +
					"</table>" +
				"</td>" +
			"</tr>";
		
		try {
			FDialog.ask(m_WindowNo, form,"", "" +selectedMsg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try {
								cmd_save();
							} catch (Exception e) {
								// TODO Auto-generated catch block
								e.printStackTrace();
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		
		
		}
		catch (Exception e1) {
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

	private void cmd_save() throws Exception
	{
		try {
			
			boolean isAtLeastOneSelected=false;
			InvID_Str = null;
			/*
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					
				}
				else
				{
					invIDList.remove(i);
				}
			}
			
			
			if(isAtLeastOneSelected == false)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Select At Least One.");
				return;
			}
			*/
			
			if(AD_Org_ID == 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Select Organization.");
				return;
			}
			
			if(C_Bank_Account_ID == 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Select Bank Account.");
				return;
			}
			
			if(invIDList.size() == 0)
			{
				FDialog.error(m_WindowNo, form, "Error","No Invoices Selected.");
				return;
				
			}
			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();
			

			
			MBankAccount bnc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
			if(totalPaidAmt.compareTo(bnc.getCurrentBalance()) > 0){
				FDialog.error(m_WindowNo, form, "Error","Payable Amount can not be greater than Bank Account Balance");
				return;
			}
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("PaymentToGovt"), true);	      	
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
				FDialog.info(m_WindowNo, form, info+"<br>"+"Payment Not Save");
				return;
			}
	      	if (trx.isActive()) 
			{
	      		try
	      		{
	      			BigDecimal totalAmt = Env.ZERO;
	      			String seqNo = (new Timestamp(System.currentTimeMillis())).toString();
	      			MInvoice invoice = null;
	      			int C_BPartner_ID = 0;
	      			boolean isInvCreated = false;
	      			for(int i=0;i<invIDList.size() && isSave == true;i++)
	    	      	{
	      				int T_ChallanLine_ID =(int)invIDList.get(i);
	      				X_T_ChallanLine challanLine = new X_T_ChallanLine(Env.getCtx(), T_ChallanLine_ID, get_TrxName());
	      				
	      				X_T_Bill_Checking checking = new X_T_Bill_Checking(Env.getCtx(), challanLine.getT_Bill_Checking_ID(), null);
	      				
	      				int C_DocType_ID = getInv_DocType();
	      				
	      				Boolean IsCommit=false;
	      				
	      				BigDecimal lineNetAmt = Env.ZERO;
	      				int lineNO = 10;
	      				
	      				if(challanLine.getC_BPartner_ID() > 0)	
			      		{
	      					
	      					invoice = null;
			      			invoice = new MInvoice (Env.getCtx(), 0, get_TrxName() );
			      			invoice.setAD_Org_ID(checking.getAD_Org_ID());
			      			invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
			      			invoice.setDocAction(invoice.DOCACTION_Complete);
			      			invoice.setDateInvoiced(DateAcct);
			      			invoice.setDateAcct(DateAcct);
			      			invoice.setC_DocType_ID(C_DocType_ID);
			      			invoice.setC_DocTypeTarget_ID(C_DocType_ID);
			      			invoice.setIsSOTrx(false);
			      			invoice.setC_BPartner_ID((Integer)challanLine.getC_BPartner_ID());
			      			invoice.setM_PriceList_ID(1000002);
			      			if(checkNoField.getValue() != null && !checkNoField.getValue().equals(""))
			      			{
			      				invoice.setPOReference(""+checkNoField.getValue());
			      			}
			      			invoice.setDescription("Pay To Govt.Sequence Number : " + seqNo);
			      			invoice.setAD_Org_ID(AD_Org_ID);
			      			invoice.setDescription("Challan: " + challanID);	
			      			isInvCreated = invoice.save();
			      			
			      		}
			      		if(isInvCreated)
			      		{
			      			
			      				//info=info+" Invoice : "+ invoice.getDocumentNo();
			      				
			      				String chargeName = "";
			      				if(challanTypeID == 3 || challanTypeID == 4)
			      					chargeName = "Withholding Tax Payable- Vendors";
			      				
			      				else if(challanTypeID == 1 || challanTypeID == 2)
			      					chargeName = "Withholding VAT Payable-Vendors";
			      				
			      				int C_Charge_ID = getChargeID(chargeName);
			      					
			      				C_BPartner_ID = invoice.getC_BPartner_ID();
			      				MInvoiceLineExt invoiceline = new MInvoiceLineExt (invoice);
			      					
			      				invoiceline.setC_Charge_ID(C_Charge_ID);        					
			      				invoiceline.setQtyInvoiced(Env.ONE);
			      				invoiceline.setQtyEntered(Env.ONE);
			      				invoiceline.setPriceActual(challanLine.getTaxAmt());
			      				invoiceline.setPriceEntered(challanLine.getTaxAmt());
			      				invoiceline.setPriceLimit(challanLine.getTaxAmt());
			      				invoiceline.setC_Activity_ID(C_Activity_ID);
			      				invoiceline.setLine(lineNO);
			      				invoiceline.setDescription("Challan Line: " + T_ChallanLine_ID);
			      				invoiceline.setTDSexempted(true);
			      				invoiceline.setVDSexempted(true);
			      				IsCommit = invoiceline.save();
			      				lineNO = 10;
			      				if (!IsCommit){
			      					info=info+" Can not save Invoice Line for Charge.";
			      					IsCommit=false;
			      					isSave=false;
			      				}		
			      				
			      					
			      		}
			      		if(invoice != null && isSave)
      					{
      						int C_Payment_ID = makePayment(invoice);
      						//lineNO = 10;
      						if( C_Payment_ID <= 0)
      						{
      							isSave=false;
      						}
      						else
      						{
      							if(isSave)
      							{
      								challanLine.setC_Payment_ID(C_Payment_ID);
      								if(!challanLine.save())
      								{
      									isSave=false;
      								}
      							}
      							
      						}
      					}
	      					
	    	      		}
	      				//makePayment(invoice);
	      			
	      				if(isSave == true)
	      				{
	      					/*
	      					for(int i = 0; i < invIDList.size() && isSave == true; i++)
	      					{
	      						MInvoice inv = new MInvoice(Env.getCtx(), (Integer)invIDList.get(i), get_TrxName());
	      						inv.setDescription(inv.getDescription() + " Sequence Number : " +seqNo +" |"+"Payment Created");
	      						isSave = inv.save();
	      					}
	      					*/
	      					X_T_Challan challanObj = new X_T_Challan(Env.getCtx(), challanID, get_TrxName());
	      					challanObj.setisPaymentCreated(true);
	      					isSave = challanObj.save();
	      					if (!isSave){
		      					info=info+" Challan Is Not Updated.";
		      					isSave=false;
		      				}
	      				}
	      				
	      				if(isSave == true)
	    				{
	    					try {
	    						trx.commit();
	    						//info = info +" GL Journal Document No: "+ GL_JournalBatchDocNo + "";
	    						info = info+"\n" +"Payment Created For Challan : " +challanID ;
	    						FDialog.info(m_WindowNo, form, "info", info);
	    						SessionManager.getAppDesktop().closeActiveWindow();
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
	    						FDialog.info(m_WindowNo, form, "trx Rollback Excep."+" Data Not Save. "+info);
	    						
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
	    					FDialog.info(m_WindowNo, form, "trx Rollback Excep."+" Date Not Save. "+info);
	    				}
	      			}
	      			catch(Exception ex)
	      			{
	      				isSave=false;
	      				
	      				try
	      				{
	      					trx.rollback();
					
	      				}
	      				catch(Exception e1)
	      				{
	      					//System.out.println("Excep111"+e1.getMessage());
	      				}
	      				//FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again.");
	      				FDialog.info(m_WindowNo, form, "Error", "Payment not saved.Please try Again.Reason: "+ ex.getMessage());
				
	      			}
	      			finally{
	      				if(trx != null){
	      					trx.close();
	      					trx = null;
	      				}
				
	      			}
	      		
			}
			
		
		}
		
		
		catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
		}
			
	}
	
	private int makePayment(MInvoice Invoice)
	{
		boolean isProcessed=false;
		Invoice.setDocAction(Invoice.DOCACTION_Complete);
		isProcessed=Invoice.processIt(Invoice.DOCACTION_Complete);
		MPaymentExt pay = null;
		
		String accPay="N";
		if(accPayField.isChecked()) accPay="Y";
		
		String payTo="";
		
		if(payToField.getValue() != null)
			payTo = payToField.getValue();
		
		if(isProcessed)
		{
			String seqNo = (new Timestamp(System.currentTimeMillis())).toString();
			pay=new MPaymentExt(Env.getCtx(), 0, get_TrxName());
			pay.setAD_Org_ID(AD_Org_ID);	
			pay.setIsReceipt(false);
			pay.setC_BPartner_ID(Invoice.getC_BPartner_ID());
			pay.setC_BankAccount_ID(C_Bank_Account_ID);
			if(C_Activity_ID > 0)
				pay.setC_Activity_ID(C_Activity_ID);
			pay.setDocStatus(pay.DOCSTATUS_Drafted);
			pay.setDocAction(pay.DOCACTION_Complete);
			pay.setDateAcct(Invoice.getDateAcct());
			pay.setDateTrx(Invoice.getDateAcct());
			pay.setDescription("Pay To Govt.Sequence Number : " + seqNo);
			pay.setAD_OrgTrx_ID(AD_Org_ID); 
			pay.setC_Currency_ID(322); //BDT
			pay.setPayAmt(Invoice.getGrandTotal());	
			pay.setC_Invoice_ID(Invoice.getC_Invoice_ID());
			pay.setT_Challan_ID(challanID);
			pay.setR_PnRef_DC(accPay+"-"+payTo);
			
			
			if(checkNoField.getValue() != null && !checkNoField.getValue().equals(""))
			{
				pay.setCheckNo(checkNoField.getValue());
				pay.setDocumentNo(checkNoField.getValue());
			}
				
			if(depositDateField.getValue() != null )
			{
				Timestamp datedeposit = (Timestamp)depositDateField.getValue();
				pay.setdatedeposit(datedeposit);					
			}
			if(moneyReceiptField.getValue() != null && !moneyReceiptField.getValue().equals(""))
			{
				pay.setmrnumber(moneyReceiptField.getValue());
			}
			if(bdepositNoField.getValue() != null && !bdepositNoField.getValue().equals(""))
			{
				pay.setA_Name(bdepositNoField.getValue());
			}
		
			isSave=pay.save();
			if(isSave == false)
			{
				info=info+"\n<font color=red size=3>Error : Payment not saved.<font>";
			}
			else
			{
				isSave = pay.processIt(pay.DOCACTION_Complete);
				if(isSave == true)
				{
					pay.setDocStatus("CO");
					isSave=pay.save();
				}
			}
		}
		
		return pay.get_ID();
	}
	
	private void addDisplay(int T_ChallanLine_ID)
	{
		issueProductColRow =  issueProductRows.newRow();
		
		X_T_ChallanLine challanLine = new X_T_ChallanLine(Env.getCtx(), T_ChallanLine_ID, null);
		
		/*
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
        m_selectionList.add(cb);
        cb.setSelected(true);
        issueProductColRow.appendChild(cb);
        */
        
        String sl =""+challanLine.getT_Bill_Checking_ID();
        Label prodlabel = new Label(sl);
		prodlabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(prodlabel);
        
		String bp =challanLine.getpoName();
        Label bplabel = new Label(bp);
        bplabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(bplabel);
		
		
		X_T_Bill_Checking billChecking = new X_T_Bill_Checking(Env.getCtx(), challanLine.getT_Bill_Checking_ID(), null);
		
		String date =""+billChecking.getDocumentNo();
        Label datelabel = new Label(date);
        datelabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(datelabel);
		
		MBPartner partner = new MBPartner(Env.getCtx(), challanLine.getC_BPartner_ID(), null);
		String charge =partner.getName();
        Label chargelabel = new Label(charge);
        chargelabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(chargelabel);
		
		
		String amount =""+challanLine.getProductName();
        Label amountlabel = new Label(amount);
        amountlabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(amountlabel);
		
		
        amountlabel = new Label(challanLine.gettdsName());
        amountlabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(amountlabel);
		
		amountlabel = new Label(challanLine.gettdsSection());
        amountlabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(amountlabel);
		
		amountlabel = new Label(""+challanLine.getTaxAmt().setScale(5));
        amountlabel.setStyle("font-size: 13px");
		issueProductColRow.appendChild(amountlabel);
		
		
		invIDList.add(T_ChallanLine_ID);
        
		
	}


	
	private void dynParameter() throws Exception 
	{
		
		//MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		//trxOrgField= new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		//trxOrgField.addValueChangeListener(this);
		
		billSubmitDateField.setValue(new Timestamp(System.currentTimeMillis()));
		billSubmitDateToField.setValue(new Timestamp(System.currentTimeMillis()));
		
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
	}
	
	private void createSelectionPanel() 
	{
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
		
		row1.appendCellChild(challanTypelbl,1);
		row1.appendCellChild(challanTypeField,2);
		challanTypelbl.setStyle("font-weight:bold");
		challanTypeField.setRows(1);
		challanTypeField.setMold("select");
		challanTypeField.setStyle("width:110px");
		KeyNamePair[] supplierChallanPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "VDS Excluded"));
		list.add(new KeyNamePair(2, "VDS Included"));
		list.add(new KeyNamePair(3, "TDS Excluded"));
		list.add(new KeyNamePair(4, "TDS Included"));
		
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        supplierChallanPair=retValue;

		for (int i = 0; i < supplierChallanPair.length; i++)
		{
			challanTypeField.appendItem(supplierChallanPair[i].getName(), supplierChallanPair[i]);
		}
		challanTypeField.addActionListener(this);
		
		

		
		row1.appendCellChild(pOrgLabel,2);
		//row1.appendCellChild(trxOrgField.getComponent(),3);
		//trxOrgField.addValueChangeListener(this);
		
		pOrgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(trxOrgField,4);
		trxOrgField.setRows(1);
		trxOrgField.setMold("select");
		trxOrgField.setStyle("width:240px");
		trxOrgField.addActionListener(this);
		KeyNamePair[] orgListKeyNamePair = getOrgList();
		for (int i = 0; i < orgListKeyNamePair.length; i++)
		{
			trxOrgField.appendItem(orgListKeyNamePair[i].getName(), orgListKeyNamePair[i]);
		}
		
		
		
		
		
		row1.appendCellChild(bankAccLabel,1);
		bankAccLabel.setStyle("font-weight:bold");
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();

		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			
		}
		row1.appendCellChild(bankAccField,3);
		bankAccField.addActionListener(this);
		bankAccField.setStyle("width:200px");
		
		
		row1.appendCellChild(bankBalanceLabel,1);
		bankBalanceLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bankBalanceField,2);
		bankBalanceField.setValue(""+0.0);
		bankBalanceField.setStyle("font-weight:bold");
		

		row1.appendCellChild(depositDateLabel,1);
		depositDateLabel.setStyle("font-weight:bold");
		row1.appendCellChild(depositDateField.getComponent(),2);
		
		
		row1 = rows.newRow();
		
		row1.appendCellChild(moneyReceiptLabel,1);
		moneyReceiptLabel.setStyle("font-weight:bold");
		row1.appendCellChild(moneyReceiptField,3);
		moneyReceiptField.setStyle("font-weight:bold;color:blue");
		
		row1.appendCellChild(checkNoLabel,1);
		checkNoLabel.setStyle("font-weight:bold");
		row1.appendCellChild(checkNoField,3);
		checkNoField.setStyle("width:150px");
		
		row1.appendCellChild(bdepositNoLabel,1);
		bdepositNoLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bdepositNoField,3);
		
		
		row1.appendCellChild(activityLabel,1);
		activityLabel.setStyle("font-weight:bold");
		activityField.setRows(1);
		activityField.setMold("select");
		KeyNamePair[] activityFieldKeyNamePair = getActivity();
		
		for (int i = 0; i < activityFieldKeyNamePair.length; i++)
		{
			activityField.appendItem(activityFieldKeyNamePair[i].getName(), activityFieldKeyNamePair[i]);
		}
		
		activityField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(activityField,3);
		//row1.setSpans("1,3");
		activityField.setStyle("width:150px");
		
		
		row1.appendCellChild(trxDateLabel,1);
		trxDateLabel.setStyle("font-weight:bold");
		row1.appendCellChild(trxDateField.getComponent(),2);
		
		
		row1 = rows.newRow();
		//row1.setSpans("1,3,1,1,1,1,1,1");
		
		row1.appendCellChild(payToLabel,1);
		payToLabel.setStyle("font-weight:bold");
		row1.appendCellChild(payToField,7);
		payToField.setValue("A/C No. 4410001001515, Sonali Bank Limited, Jhikatala Br. Dhaka");
		payToField.setStyle("width:80%");

		
		/*
		row1.appendCellChild(billSubmitDateLabel,1);
		billSubmitDateLabel.setStyle("font-weight:bold");
		row1.appendCellChild(billSubmitDateField.getComponent(),2);
		billSubmitDateField.addValueChangeListener(this);
		
		
		row1.appendCellChild(billSubmitDateToLabel,1);
		billSubmitDateToLabel.setStyle("font-weight:bold");
		row1.appendCellChild(billSubmitDateToField.getComponent(),2);
		billSubmitDateToField.addValueChangeListener(this);
		
		
		
		
		
		row1.appendCellChild(printLabel,1);
		printLabel.setStyle("font-weight:bold");
		row1.appendCellChild(printField,3);
		
		
		printField.setRows(1);
		printField.setMold("select");
		printField.setStyle("width:150px");
		ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
		list2.add (new KeyNamePair(-1, "-Select-"));
		list2.add(new KeyNamePair(1, "Acc Payee")); //Yes
		list2.add(new KeyNamePair(2, "Cheque"));
		list2.add(new KeyNamePair(3, "Bank Advise")); //=====Added on 19-01-2019
		list2.add(new KeyNamePair(4, "Pay Order")); 

        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
        list2.toArray(retValue2);
		KeyNamePair[] vatDeductionPair = null ;
		vatDeductionPair=retValue2;

		for (int i = 0; i < vatDeductionPair.length; i++)
		{
			printField.appendItem(vatDeductionPair[i].getName(), vatDeductionPair[i]);
		}
		printField.addActionListener(this);
		*/
		
		
		row1.appendCellChild(accPayLabel,2);	
		accPayLabel.setStyle("font-weight:bold");
		row1.appendCellChild(accPayField,1);
		accPayField.setSelected(true);
		
		row1.appendCellChild(challanlbl,1);
		row1.appendCellChild(challanField,4);
		challanlbl.setStyle("font-weight:bold");
		challanField.setRows(1);
		challanField.setMold("select");
		KeyNamePair[] challanFieldKeyNamePair = getChallan();
		
		for (int i = 0; i < challanFieldKeyNamePair.length; i++)
		{
			challanField.appendItem(challanFieldKeyNamePair[i].getName(), challanFieldKeyNamePair[i]);
		}
		challanField.addActionListener(this);
		challanField.setStyle("width:98%");
		
		
		row1.appendCellChild(totallbl,1);
		row1.appendCellChild(totalAmt.getComponent(),2);
		totallbl.setStyle("font-weight:bold;color:blue");
		totalAmt.setValue(Env.ZERO);
		totalAmt.setReadWrite(false);
		totalAmt.getComponent().setStyle("font-weight:bold;color:blue");
		
		//.setStyle("font-weight:bold;color:blue");
		
		Caption title1 = new Caption("Challan Lines");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title1);
		
		grpbillInfo.appendChild(issueDataListPanel);
		issueDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		issueDataListPanel.appendChild(issueProductLayout);
		
		addProductLines();
		
		confirmPanel.setEnabled("Ok", true);
	}
	
	public void addProductLines()
	{
		if(issueProductColRow !=null)
		{
			issueProductColRow.getChildren().clear();
		}
		
		if(issueProductRows !=null)
		{
			issueProductRows.getChildren().clear();
		}
		
		m_selectionList.clear();
		
		
		issueProductColRow =  issueProductRows.newRow();
		
		Label t = new Label("Serial no");
		t.setStyle("font-weight:bold");
		//issueProductColRow.appendChild(t);
		
		t = new Label("T_Bill_Checking");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		
		t = new Label("PO Number");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("Bill Number");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("Supplier Name");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("Product/Service");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("TDS Name");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("TDS Section");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		
		
		if(challanTypeID == 1)
			t = new Label("VDS Amount");
		else if(challanTypeID == 2)
			t = new Label("TDS Amount");
		else
			t = new Label("Amount");
		
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		//t = new Label("Bill Checked By");
		//t.setStyle("font-weight:bold");
		//issueProductColRow.appendChild(t);
		
	}
	
	
	private void createMainPanel() 
	{
		form.getChildren().clear();
		
		grpHeaderPanel.setStyle("width:100%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		grpbillInfo.setStyle("height:73%; width:100%;  position:absolute; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);
		
		confirmPanel.setStyle("height:12px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}
	
	private KeyNamePair[] getTrxOrg()
	{
		String sql=" select Distinct parent_org_id,org.name"
				+ " from ad_orginfo info "
				+ " join ad_org org on (org.ad_org_id = parent_org_id) "
				+ " Where info.ad_client_id = 1000000 and org.isactive = 'Y' "
				+ " order by org.name "
				+ " ";
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	private ArrayList getVatTaxList() 
	{
		ArrayList data = new ArrayList();
		
		String sql=" "
				+ " select tc.t_challanline_id  from t_challanline tc "
				+ " join t_challan tc2 on (tc.t_challan_id = tc2.t_challan_id) " 
				+ " where tc2.ad_org_id = "+AD_Org_ID
				+ " and tc2.t_challan_id  = "+challanID
				+ " and ispaymentcreated = 'N' ";
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				data.add(rs.getInt(1));
			}
		}
		catch (SQLException e) 
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data;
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
	}
	
	private KeyNamePair[] getBankAcc()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id=1000000 and ( ba.AD_Org_ID="+AD_Org_ID+")" //" and ba.AD_Org_ID="+AD_Org_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private ArrayList getPaymentInfo() 
	{
		ArrayList data = new ArrayList();
		String sql=" " +
				" Select bp.C_Bpartner_ID as bp,charge.C_Charge_ID charge,sum(linenetamt),now()" +
				" From c_invoice inv " +
				" join c_bpartner bp on (inv.c_bpartner_id = bp.c_bpartner_id) " +
				" join c_invoiceline invl on (inv.c_invoice_id = invl.c_invoice_id) " +
				" join c_charge charge on (charge.c_charge_id = invl.c_charge_id) " +
				" Where inv.c_invoice_id in " +
				"( "+ InvID_Str +")"+
				" group by bp.C_Bpartner_ID,charge.C_Charge_ID "+
				" Order by bp.C_Bpartner_ID";
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getBigDecimal(3));
				line.add(rs.getTimestamp(4));
				data.add(line);
			}
		}
		catch (SQLException e) 
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data;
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
	
	private KeyNamePair[] getActivity()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Activity_ID,name from C_Activity where isActive='Y' " //  C_Activity_ID in (Select i.C_Activity_ID from T_Bill_MR m,C_Invoice i where m.C_Invoice_ID=i.C_Invoice_ID and T_Bill_Checking_ID = "+T_Bill_Checking_ID+")"
				+ " and ad_client_id="+AD_Client_ID+" order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private KeyNamePair[] getChallan()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String whrQry = ""; 
		if(challanTypeID == 1 || challanTypeID == 2)
		{
			if(challanTypeID == 1 )
			{
				whrQry = whrQry + " and challantype = 'VDS Excluded' ";
			}
			else if(challanTypeID == 2)
			{
				whrQry = whrQry + " and challantype = 'VDS Included' ";
			}
			
			
		}
		else if (challanTypeID == 3 || challanTypeID == 4) 
		{
			if(challanTypeID == 3 )
			{
				whrQry = whrQry + " and challantype = 'TDS Excluded' ";
			}
			else if(challanTypeID == 4)
			{
				whrQry = whrQry + " and challantype = 'TDS Included' ";
			}
		}
		

		String sql = " select t_challan_id,value "
				+ " from t_challan tc where isactive = 'Y' " 
				+ " and ad_client_id="+AD_Client_ID+" "
				+ " and docstatus = 'CO' "
				+  whrQry
				+ " and ispaymentcreated = 'N'"
				+ " order by value ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private int getInv_DocType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='API' "
					+ " and isActive='Y' and AD_Client_ID="+AD_Client_ID;
			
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
	
	private int getChargeID(String name){
		int C_Charge_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = " Select C_Charge_ID From C_Charge "
					+ " Where name like '"+name
					+ "' and isActive='Y' "
					+ " and AD_Client_ID="+AD_Client_ID;
			
			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_Charge_ID=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return C_Charge_ID;
	}

	@Override
	public ADForm getForm() {
		// TODO Auto-generated method stub
		return form;
	}
	
	
	private KeyNamePair[] getOrgList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select distinct ad_org_id,name from ad_org org  "
				   + " where name like '%Limited%' and "
				   + " AD_Client_ID="+AD_Client_ID
				   + " order by name "
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARCreditMemo))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}

}

