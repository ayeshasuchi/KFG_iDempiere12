package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPBankAccount;
import org.compiere.model.MBPGroup;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.X_C_BankAccount;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.MPaymentExt;
import org.sysnova.webui.factory.KFGRemunerationForm;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WKFGRemunerationForm extends KFGRemunerationForm implements IFormController,EventListener,ValueChangeListener  {
	
	private static CLogger log = CLogger.getCLogger(WKFGRemunerationForm.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	
	private Label bpartnerLabel = new Label();
	private WSearchEditor bpartnerSearch = null;
	
	private Label bankAccLabel = new Label();
	private Listbox bankAccField = new Listbox();
	
	private Label trxDateLabel = new Label("Deposit Date");
	private WDateEditor trxDateField = new WDateEditor();
	
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	Panel parameterPanel = new Panel();
	Panel EmpListPanel = new Panel();
	
	int C_Bank_ID = 0;
	int C_BP_BankAccount_id = 0;
	int C_BPartner_ID=0;
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productColRow=null;
	Row productRow=null;

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList bankAccList = new ArrayList();
	private ArrayList balanceList = new ArrayList();
	private ArrayList transferList = new ArrayList();
	
	private ArrayList orgList = new ArrayList();
	private String m_trxName = null;
	private ArrayList accList = new ArrayList();
	
	
	public WKFGRemunerationForm() {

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
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		
		if(source == bankAccField)
		{
			
			if(C_BPartner_ID > 0)
			{
				boolean isExist = dataExist();
				if(isExist == true)
				{
					FDialog.error(m_WindowNo, form, "Error","Payment Already Generated For This Period.");
					return;
				}
			}
			
			ListItem listitemWareHouse = bankAccField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				C_BP_BankAccount_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
				MBPBankAccount BPBankAccount = new MBPBankAccount(Env.getCtx(),C_BP_BankAccount_id,null);
				C_Bank_ID = BPBankAccount.getC_Bank_ID();
				
				
				addLines();
				KeyNamePair[] orgFieldKeyNamePair = getTrxOrg();
				for (int i = 0; i < orgFieldKeyNamePair.length; i++)
				{
					int org_id = orgFieldKeyNamePair[i].getKey();
					String orgName = orgFieldKeyNamePair[i].getName();
					if(org_id > 0 && orgName != null)
					{
						addDisplay(org_id,orgName);
					}
				}
				
				
				
				for(int i =0 ; i< bankAccList.size();i++)
				{
					int C_BankAccount_ID = (Integer)accList.get(i);
					Listbox accList = (Listbox)bankAccList.get(i);
					accList.removeAllItems();
					KeyNamePair[] bankAccFieldKeyNamePair = getOrgBankAcc(C_BankAccount_ID);
					accList.setRows(1);
					accList.setMold("select");
					for (int j = 0; j < bankAccFieldKeyNamePair.length; j++)
					{
						accList.appendItem(bankAccFieldKeyNamePair[j].getName(), bankAccFieldKeyNamePair[j]);
					
					}
					
				}
				
			}
			
		}
		else if(source instanceof Listbox)
		{
			for(int i=0; i<bankAccList.size();i++){
				Listbox bankAccField=(Listbox)bankAccList.get(i);
				if(source == bankAccField ){
					ListItem listItembankAcc = bankAccField.getSelectedItem();
					Object bankAccFieldvalue =null;
					KeyNamePair bankAccFieldvalueKeyNamePair = null;
					int C_Bank_Account_ID=0;

					if (listItembankAcc != null)
					{
						bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
						bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
						C_Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
					}
					if(C_Bank_Account_ID > 0){
						MBankAccount bnc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
						MBank bnk=new MBank(Env.getCtx(),bnc.getC_Bank_ID(),null);
						DecimalFormat df = new DecimalFormat("#,###.00");
						
						Label bankBalanceLabel = (Label)balanceList.get(i) ;		
						bankBalanceLabel.setValue(""+df.format(bnc.getCurrentBalance().setScale(2,BigDecimal.ROUND_HALF_UP)));
					}
					else{
						Label bankBalanceLabel = (Label)balanceList.get(i) ;		
						bankBalanceLabel.setValue("");
					}
				}
				
			}
			
		}
		else if(confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			
			isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}	
		
	}
	
	private void isCheck()
	{
		boolean isAtLeastOneSelected=false;
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				isAtLeastOneSelected=true;
				
			}
		}
		if(isAtLeastOneSelected == false)
		{
			FDialog.error(m_WindowNo, form, "Error","No Record Selected.Please Select Atleast One.");
			return;
		}
		if(C_BP_BankAccount_id ==0)
		{
			FDialog.error(m_WindowNo, form, "Error","No Partner Bank Account Found.");
			return;
		}
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				Listbox bankAccField=(Listbox)bankAccList.get(i);
				ListItem listItembankAcc = bankAccField.getSelectedItem();
				Object bankAccFieldvalue =null;
				KeyNamePair bankAccFieldvalueKeyNamePair = null;
				int C_Bank_Account_ID=0;
				int org_id = (Integer)orgList.get(i);
				MOrg org = new MOrg(Env.getCtx(),org_id,null);

				if (listItembankAcc != null)
				{
						bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
						bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
						C_Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
				}
				if(C_Bank_Account_ID <= 0)
				{
					FDialog.error(m_WindowNo, form, "Error","Please Select Bank Account For Organization: " +org.getName());
					return;
				}
				
				
				WNumberEditor f = (WNumberEditor)transferList.get(i);
				BigDecimal transferAmt = (BigDecimal)f.getValue();
				
				if(transferAmt.compareTo(Env.ZERO) < 1)
				{
					FDialog.error(m_WindowNo, form, "Error","Amount Should Be Greater Than Zero.");
					return;
					
				}
			}
			
		}
		
		
		try {
			FDialog.ask(m_WindowNo, form, "Do You Want To Confirm The Advance Payment With PO?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try {
								//cmd_save();
								generateBankTransfer();
								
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
	
	Trx trx = null;
	boolean isSave = true;
	private String info = "";
	
	private void generateBankTransfer( ) throws Exception 
	{
		Boolean iscommit=true;
		try 
		{
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("KFGRemuneration"), true);
			//System.out.println("WKFGRemunerationForm.java=====trx.getTrxName()::"+trx.getTrxName());
			//System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	String DocRef = "KFG/" + new Timestamp(System.currentTimeMillis());;
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());
	      		
	      		for (int i = 0; i < m_selectionList.size() && isSave == true; i++)
	    		{
	    			if (isSelectionSelected(m_selectionList.get(i)))
	    			{
	    				int org_id = (Integer)orgList.get(i);
	    				Listbox bankAccField=(Listbox)bankAccList.get(i);
	    				ListItem listItembankAcc = bankAccField.getSelectedItem();
	    				Object bankAccFieldvalue =null;
	    				KeyNamePair bankAccFieldvalueKeyNamePair = null;
	    				int C_Bank_Account_ID=0;

	    				if (listItembankAcc != null)
	    				{
	    					bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
	    					bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
	    					C_Bank_Account_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
	    				}
	    				WNumberEditor f = (WNumberEditor)transferList.get(i);
	    				BigDecimal transferAmt = (BigDecimal)f.getValue();
	    				
	    				
	    				MPaymentExt paymentBankFrom = new MPaymentExt(Env.getCtx(), 0 ,  get_TrxName());
	    	    		paymentBankFrom.setC_BankAccount_ID(C_Bank_Account_ID);
	    	    		paymentBankFrom.setDateAcct((Timestamp)trxDateField.getValue());
	    	    		paymentBankFrom.setDateTrx((Timestamp)trxDateField.getValue());
	    	    		paymentBankFrom.setTenderType(MPayment.TENDERTYPE_DirectDeposit);
	    	    		paymentBankFrom.setDescription("Director's remuneration");
	    	    		paymentBankFrom.setC_BPartner_ID (C_BPartner_ID); /*Bank Transfer*/
	    	    		paymentBankFrom.setC_Currency_ID(322);
	    	    			
	    	    		paymentBankFrom.setPayAmt(transferAmt);
	    	    		paymentBankFrom.setOverUnderAmt(Env.ZERO);
	    	    		paymentBankFrom.setC_DocType_ID(false);
	    	    		//paymentBankFrom.setC_Charge_ID(1000111);
	    	    		paymentBankFrom.setAD_Org_ID(org_id);
	    	    		paymentBankFrom.setAD_OrgTrx_ID(org_id);
	    	    		paymentBankFrom.setC_BP_BankAccount_ID(C_BP_BankAccount_id);
	    	    		paymentBankFrom.setPayment_Type(MPaymentExt.Payment_Type_Remuneration);
	    	    		paymentBankFrom.setDocRef(DocRef);
	    	    		
	    	    		if(!paymentBankFrom.save())
	        			{
	    	    			isSave=false;
	        			}
	    	    		else
	    	    		{
	    	    			paymentBankFrom.processIt(MPayment.DOCACTION_Complete);
	    	    			if(!paymentBankFrom.save())
	    	    			{
	    	    				isSave=false;
	    	    			}
	    	    			
	    	    		}
	    				
	    			}
	    		}
	      		
			
			} 
	      	else { // Transaction is not active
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
	      	
	      	if (isSave==true)
	      	{
    			
				trx.commit();
				isSave = true;
				try {
					//dispose();
					
				} 
				catch (Exception e3) {
					System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
				}
				
				String in="<font color=blue face=verdana>Save successfully. <br> Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
				isSave = true;
				
				try {
					FDialog.ask(m_WindowNo, form,in, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
							boolean isPrint = true;
								if(result)
								{
									isPrint = printReceipt(DocRef);
								}
								if(isPrint == false)
								{
									info = info + "Report Is Not Printed. ";
								}
								else
								{
									try {
									String updateSql = "Update C_Payment set isprinted='Y' where  DocRef = '"+DocRef +"'" ;
									int a=DB.executeUpdate(updateSql);		
									} catch (Exception e) {
									e.printStackTrace();
									}
								}
								
								info = "Bank Transfer Saved";
								FDialog.info(m_WindowNo, form, info);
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
		}	
	    catch (Exception e) 
	    {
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
			
	    }
		finally 
		{
				if (trx != null)
					trx.close();
				set_TrxName(null);
			
		}
		
	}
	
	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object value1 = e.getNewValue();
		if((value != null))
		{
			if (name.equals("C_BPartner_ID"))
			{
				bpartnerSearch.setValue(value);
				if(value !=null)
				{
					C_BPartner_ID = ((Integer)value).intValue();
					
					
					
					MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
					MBPGroup bpg=new MBPGroup(Env.getCtx(),bp.getC_BP_Group_ID(),null);
					if(C_BPartner_ID > 0)
					{
						boolean isExist = dataExist();
						if(isExist == true)
						{
 							FDialog.error(m_WindowNo, form, "Error","Payment Already Generated For This Period.");
							return;
						}
						
						KeyNamePair[] trxOrgFieldKeyNamePair = getBankAcc();
						bankAccField.removeAllItems();
						for (int i = 0; i < trxOrgFieldKeyNamePair.length; i++)
						{
							bankAccField.appendItem(trxOrgFieldKeyNamePair[i].getName(), trxOrgFieldKeyNamePair[i]);
						}
						
						/*
						addLines();
						KeyNamePair[] orgFieldKeyNamePair = getTrxOrg();
						for (int i = 0; i < orgFieldKeyNamePair.length; i++)
						{
							int org_id = orgFieldKeyNamePair[i].getKey();
							String orgName = orgFieldKeyNamePair[i].getName();
							if(org_id > 0 && orgName != null)
							{
								addDisplay(org_id,orgName);
							}
						}
						*/
					}
				}
			}
			else if(name.equals("Date"))
			{
				if(C_BPartner_ID > 0)
				{
					boolean isExist = dataExist();
					if(isExist == true)
					{
						FDialog.error(m_WindowNo, form, "Error","Payment Already Generated For This Period.");
						return;
					}
					
					KeyNamePair[] trxOrgFieldKeyNamePair = getBankAcc();
					bankAccField.removeAllItems();
					for (int i = 0; i < trxOrgFieldKeyNamePair.length; i++)
					{
						bankAccField.appendItem(trxOrgFieldKeyNamePair[i].getName(), trxOrgFieldKeyNamePair[i]);
					}
				}
				
			}
		}
		
		
	}

	
	
	private void dynParameter() throws Exception 
	{
			//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	}
	
	private void createSelectionPanel() 
	{
		bpartnerLabel.setValue("Business Partner");
		bankAccLabel.setValue("Bank Account");
		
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
		
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),1);
		
		row1.appendCellChild(bankAccLabel,1);
		row1.appendCellChild(bankAccField,1);
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		bankAccField.setStyle("width:400px");
		
		KeyNamePair[] trxOrgFieldKeyNamePair = getBankAcc();
		
		for (int i = 0; i < trxOrgFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(trxOrgFieldKeyNamePair[i].getName(), trxOrgFieldKeyNamePair[i]);
		}
		bankAccField.addActionListener(this);
		
		row1.appendCellChild(trxDateLabel,1);
		row1.appendCellChild(trxDateField.getComponent(),1);
		trxDateField.addValueChangeListener(this);
	}
	
	private void createMainPanel() 
	{
		form.getChildren().clear();
		
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");
				
		Caption c1=new Caption("Payment");
		grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);
		
		
		
		Caption title2 = new Caption("Account");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grpSelectProd.appendChild(title2);
		grpSelectProd.setStyle("height:72%;overflow:auto;position:absolute;width:98%");
		form.appendChild(grpSelectProd);
				
				
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
	}
	
	private KeyNamePair[] getBankAcc()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select bankacct.C_BP_BankAccount_id,bank.name || '-' || accountno "
					+ " from C_BP_BankAccount bankacct "
					+ " join c_bank bank on (bank.c_bank_id = bankacct.c_bank_id) "
				    + " Where bankacct.c_bpartner_id =  " +C_BPartner_ID
				    +  "";
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	public void addLines()
	{
		

		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		productColRow =productRows.newRow();

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Organization");
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,1);
		
		
		t=new Label("Bank Account");
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,1);
		

		t=new Label("Balance");
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,1);
		
		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");
		
		
	}
	
	private KeyNamePair[] getTrxOrg()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		/*
		String sql = " Select distinct org.AD_Org_ID,org.name from AD_org org"
				   + " join C_BankAccount ba on (org.ad_org_id = ba.ad_org_id)"
				   + " Where org.ad_client_id="+AD_Client_ID+" and name like '%Limited' "
				   + " and ba.c_bank_id = "+C_Bank_ID
				   + "order by name ";
		*/
		String sql = " Select distinct rorg.C_BankAccount_ID,amount from T_RemuneratedOrg rorg"
				   + " join c_bankaccount bacct on (bacct.c_bankaccount_id = rorg.c_bankaccount_id)"
				   + " join ad_org org on (org.ad_org_id = bacct.ad_org_id)"
				  // + " Where org.ad_client_id="+AD_Client_ID+" and name like '%Limited' "
				    + " Where org.ad_client_id="+AD_Client_ID+" and org.name like '%Limited' "//====Ayesha 09072020,add org.name
				   + " and rorg.C_BPartner_ID = " +C_BPartner_ID
				   + " ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getOrgBankAcc(int C_BankAccount_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,b.name||'-'||accountno as bankAcc from C_BankAccount ba "
				+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " where ba.ad_client_id="+AD_Client_ID+" "
				//+ " and ba.C_Bank_ID = " + C_Bank_ID
				+ " and ba.C_BankAccount_ID = " + C_BankAccount_ID
				+ " order by bankAcc ";

		return DB.getKeyNamePairs(sql,true);
	}

	
	private void addDisplay(int BankAccount_id, String amount)
	{
		productRow =productRows.newRow();
		productRow.setHeight("0px");
		
		if(BankAccount_id > 0)
		{
			MBankAccount bacct = new MBankAccount(Env.getCtx(), BankAccount_id ,  get_TrxName());
			MOrg org = new MOrg(Env.getCtx(), bacct.getAD_Org_ID(),  get_TrxName());
			
			
			Checkbox cb = new Checkbox();
			cb.setSelected(true);
			cb.setEnabled(true);
			cb.addActionListener(this);	
	        m_selectionList.add(cb);
	        productRow.appendCellChild(cb,1);
			
			Label Account = new Label(org.getName());
			productRow.appendCellChild(Account,1);
			orgList.add(bacct.getAD_Org_ID());
			
			Listbox orgBankAccField = new Listbox();
			orgBankAccField.addEventListener(Events.ON_SELECT, this);
			orgBankAccField.setWidth("250px");
			productRow.appendCellChild(orgBankAccField,1);
			bankAccList.add(orgBankAccField);
			
			accList.add(BankAccount_id);
			
			
			
			Label balance = new Label("0.0");
			productRow.appendCellChild(balance,1);
			balanceList.add(balance);
			
			WNumberEditor transferAmt = new WNumberEditor("productAmt", false, false, true, DisplayType.Quantity, "");
			transferAmt.setValue(new BigDecimal(amount));
			productRow.appendCellChild(transferAmt.getComponent(),1);
			transferList.add(transferAmt);
		}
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
	public String get_TrxName() 
	{
		return m_trxName;
	} // getTrx
	
	private boolean dataExist()
	{
		boolean isExist = false;
		Timestamp trxDate = (Timestamp)trxDateField.getValue();
		Date date=new Date(trxDate.getTime());
		
		String sql = " "
				+ " Select count(pay.c_payment_id) from c_payment pay "
				+ " where pay.c_bpartner_id = " + C_BPartner_ID 
				+ " and cast(datetrx as date) between date_trunc('month','"+trxDate+"' ::date) and "
				+ " date_trunc('month',( '"+ trxDate +"' ::date "
				+ "+ '1 month'::interval))- '1 Day'::interval"
				+ " and payment_type = 'R'";
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				if(rs.getInt(1) > 0)
					isExist = true;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return isExist;
		
	}
	
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	Properties ctx = Env.getCtx();

	public boolean printReceipt(String DocRef) 
	{
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Remuneration Report' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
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
			para.setParameterName("DocRef");
			para.setP_String(DocRef);
			para.setInfo("DocRef");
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
		trx1 = Trx.get(Trx.createTrxName("KFGRemunerationPrint"), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

}
