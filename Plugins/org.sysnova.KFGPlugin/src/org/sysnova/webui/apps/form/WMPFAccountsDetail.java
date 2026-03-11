package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.MPFAccountsDetail;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MInvoiceLineExt;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Order;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_MPF_Registration;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

public class WMPFAccountsDetail extends MPFAccountsDetail implements IFormController, EventListener<Event>,ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/** Optional Transaction */
	private String m_trxName = null;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WMPFAccountsDetail.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	Panel parameterPanel = new Panel();
	Panel invPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productColRow = null;
	Row productRow = null;
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpinvoicelPanel = new Groupbox();
	
	
	private Label regNOlbl = new Label(" MPF No ");
	private Textbox regNoTextBox = new Textbox();
	
	private Label orderlbl = new Label(" P.O. No ");
	private Label orderValue = new Label("--");
	
	private Label bplbl = new Label(" Business Partner ");
	private Label bpValue = new Label("--");
	
	private Label intimelbl = new Label(" InTime ");
	private Label intimeValue = new Label("--");
	
	private Label exittimelbl = new Label(" ExitTime ");
	private Label exittimeValue = new Label("--");
	
	private Label trucknolbl = new Label(" Truck No ");
	private Label trucknoValue = new Label("--");
	
	private Label challannolbl = new Label(" Challan No");
	private Label challannoValue = new Label("--");
	
	private Label gateregnolbl = new Label(" Registration No (Gate)");
	private Label gateregnoValue = new Label("--");
	
	private Label weightlbl = new Label(" Weight (As Per Challan)");
	private Label weightValue = new Label("--");
	
	private Label headbaglbl = new Label(" Bags (As Per Challan)");
	private Label bagsValue = new Label("--");
	
	private Textbox erpMR = new Textbox();
	private Textbox mrInv = new Textbox();
	
	private Textbox dryingInv = new Textbox();
	private Textbox loadInv = new Textbox();
	private Listbox loadChargeField = new Listbox();
	
	private Groupbox grpAdvPanel = new Groupbox();
	Panel forwardPanel = new Panel();
	Grid advLayout = new Grid();
	
	int C_Order_ID = 0;
	int T_MPF_Registration_ID = 0;
	int C_Invoice_ID = 0;
	int loadCharge_ID = 0;
	
	Rows advRows = advLayout.newRows();
	Row advRow = null;
	
	private WNumberEditor loadCost = new WNumberEditor("loadCost", false, false, false, DisplayType.Quantity, "loadCost");
	private WNumberEditor unloading_rate = new WNumberEditor("unloading_rate", false, false, false, DisplayType.Quantity, "unloading_rate");
	private WNumberEditor calculatedAmt = new WNumberEditor("calculatedAmt", false, false, false, DisplayType.Quantity, "calculatedAmt");

	
	
	private Button crMemoButton=new Button("Create Credit Memo");
	
	
	private Button allocateButton=new Button("Allocate");
	
	private Button readyButton=new Button("Ready For Billing");
	

	
	private ArrayList invList = new ArrayList();
	
	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		
		//added by priyanka,start
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();
		Object value = e.getNewValue();
		if(((String) name).equals("unloading_rate"))
		{
			if(unloading_rate.getValue() == null)
				return;
			
			if(((BigDecimal)unloading_rate.getValue()).compareTo(Env.ZERO) == -1)
			{
				FDialog.error(m_WindowNo, form, "Error","Unloading Charge per Kg Must Be Positive.");
				unloading_rate.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal net_rcv = Env.ZERO;
			X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
			net_rcv = mpf.getnet_weight();
			BigDecimal deductedTK = net_rcv.multiply((BigDecimal)unloading_rate.getValue());
			if(deductedTK.compareTo(Env.ZERO) == 1)
			{
				calculatedAmt.setValue(deductedTK + "");
				
				if(deductedTK.compareTo(Env.ZERO)==1 && mpf.IsReadyForBill() == false)
				{
					crMemoButton.setVisible(true);
					crMemoButton.setEnabled(true);
				}

			}
			
		}
		
		//end
	
	}
	
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source ==  loadChargeField)
		{
			loadCharge_ID=0;								
			ListItem listitemproduct = loadChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				loadCharge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
		}
		
		else if(source == regNoTextBox) /* MPF No*/
		{
			String MpfValue=regNoTextBox.getValue();
			T_MPF_Registration_ID = getMpfID(MpfValue);
			
			if (T_MPF_Registration_ID > 0)
			{
				
				
				//loadChargeField.setEnabled(false);
				regNoTextBox.setReadonly(true);
				erpMR.setReadonly(true);
				mrInv.setReadonly(true);
				
				X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
				
				if((Integer)mpf.getM_InOut_ID() == 0)
				{
					FDialog.error(m_WindowNo, form, "Error","Material Receipt Is Not Completed Yet.");
					regNoTextBox.setValue("");
					regNoTextBox.setReadonly(false);
					return;
					
				}
				
				if(mpf.IsReadyForBill() == true)
				{
					readyButton.setEnabled(false);
					crMemoButton.setEnabled(false);
					allocateButton.setEnabled(false);
				}
				
				if (mpf.getC_Order_ID() >0)
				{
					X_C_Order ordr =new X_C_Order(Env.getCtx(),mpf.getC_Order_ID(),null);
					orderValue.setValue(ordr.getDocumentNo());	
					
					C_Order_ID = mpf.getC_Order_ID();
					
					X_C_BPartner bp = new X_C_BPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
					bpValue.setValue(bp.getValue() + "-" +bp.getName());
					
					
				}
				
				int M_InOut_ID = 0;
				if((Integer)mpf.getM_InOut_ID() != 0)
				{
					M_InOut_ID = (Integer)mpf.getM_InOut_ID();
					MInOut mInout=new MInOut(Env.getCtx(), M_InOut_ID, null);

					erpMR.setValue(mInout.getDocumentNo());
					//int C_Order_ID = mInout.getC_Order_ID();
					String docNo = getInvoiceDocNo(M_InOut_ID);
					mrInv.setValue(docNo);
				}

				if(mpf.getInTime() != null)
					intimeValue.setValue(mpf.getInTime().toString());
				
				if(mpf.getExitTime()!= null)
					exittimeValue.setValue(mpf.getExitTime().toString());
				
				if(mpf.getTruck_No() != null)
					trucknoValue.setValue(mpf.getTruck_No());
				
				if(mpf.getChallan_No() != null)
					challannoValue.setValue(mpf.getChallan_No());
				
				if(mpf.getRegistration_NO() != null)
					gateregnoValue.setValue(mpf.getRegistration_NO());
				
				if(((BigDecimal)mpf.getChallan_Bags()).compareTo(Env.ZERO) == 1)
					bagsValue.setValue(mpf.getChallan_Bags().toString());
				
				if(mpf.getWeight() != null)
					weightValue.setValue(mpf.getWeight().toString());
				
				if(mpf.getloadcostmemo() !=null)
				{
					loadInv.setValue(mpf.getloadcostmemo().toString());
					loadCost.setReadWrite(false);
				}
				
				if(mpf.getreceived_bags().compareTo(Env.ZERO) ==1)
				{
					BigDecimal  net_rcv = Env.ZERO;
					net_rcv = mpf.getnet_weight();
					BigDecimal loading_cost = Env.ZERO;
					loading_cost = net_rcv.divide(mpf.getreceived_bags(),2,BigDecimal.ROUND_HALF_UP).multiply(mpf.getrejected_bags().multiply(new BigDecimal(0.1)));
					
					
					//if(loading_cost.compareTo(Env.ZERO) == 1)
					//{
						addInvDetail();
					//}
					//else
					//{
						if(mpf.IsReadyForBill() == false)
						{
							allocateButton.setVisible(true);
							allocateButton.setEnabled(true);
							readyButton.setVisible(true);
							readyButton.setEnabled(true);
						}
					//}
					
					//	grpAdvPanel.setVisible(true);
				}
				else
				{
					if(mpf.IsReadyForBill() == false)
					{
						allocateButton.setVisible(true);
						allocateButton.setEnabled(true);
						readyButton.setVisible(true);
						readyButton.setEnabled(true);
					}
				}
			}
			else
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Valid MPF No");
				regNoTextBox.setValue("");
				return;
				
			}
			
		}
		else if(source == allocateButton){
			
			new WAllocationWithAdvPayment(m_WindowNo,C_Order_ID,invList,true);
		}
		
		else if(source == crMemoButton)
		{
			
			move_isCheck();
			
		}
		else if(source == readyButton)
		{
			
			try {
				FDialog.ask(m_WindowNo, form, "Ready For Billing?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									readyForBilling();
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
			
		}
		
	}
	
	private BigDecimal getAdvanceAmount()
	{
		BigDecimal alloacted=Env.ZERO;		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_invoice inv"
				    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" join C_Payment pay on (pay.C_Payment_ID=al.C_Payment_ID)"
				    +" where pay.C_Order_ID = "+C_Order_ID+" and inv.C_Invoice_ID in ("+C_Invoice_ID+") and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}
	
	
	private void move_isCheck() 
	{
		try
		{
			if((((BigDecimal)loadCost.getValue()).compareTo(Env.ZERO) ==1) ||
			(((BigDecimal)calculatedAmt.getValue()).compareTo(Env.ZERO) ==1))
			{
					if(loadCharge_ID == 0)
					{
						FDialog.error(m_WindowNo, form, "Error","Please Select Charge For Load/Unload Cost.");
						return;
					}

			}
			
			try {
				FDialog.ask(m_WindowNo, form,"Do You Want To Create And Allocate Credit Memo With Respective Invoice?", new Callback<Boolean>() {
					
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
	
	boolean isSave = true;
	Trx trx = null;
	private String info = "";
	
	private void readyForBilling() throws Exception 
	{
		info = "";
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("ReadyForBilling"), true);
			System.out.println("WMPFAccountsDetail.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			if (trx.isActive()) 
			{
				
				X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,trx.getTrxName());
				if(mpf.IsReadyForBill() == false)
				{
					mpf.setIsReadyForBill(true);
					readyButton.setEnabled(false);
					crMemoButton.setEnabled(false);
					allocateButton.setEnabled(false);
				
					isSave = mpf.save();
					if(isSave == true)
					{
						trx.commit();
						
					}
					
					else
					{
						isSave = false;
						try {
						trx.rollback();
						} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
						}
					}
					
					
					
					
					
					
				}
				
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
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null)
				trx.close();		
		}
		SessionManager.getAppDesktop().closeActiveWindow();
		
	}
	
	private void cmd_save() throws Exception 
	{
		info = "";
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WMPFCrMemo"), true);
			System.out.println("WMPFDetails.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	/*      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else 
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
*/
			if (trx.isActive()) 
			{
				boolean isCheck = true;
				/*
				BigDecimal dryingCost = (((BigDecimal)drying_qty.getValue()).multiply(new BigDecimal(0.20))).setScale(2,BigDecimal.ROUND_HALF_UP);
				if (dryingCost.compareTo(Env.ZERO) == 1 && dryingCharge_ID > 0)
				{
					
					isCheck = CreateInvoice(dryingCharge_ID, dryingCost,"Drying Cost");
					
				}
				*/
				
				BigDecimal loadingCost = (BigDecimal)loadCost.getValue();
				/*newly add by priyanka*/
				BigDecimal calAmt = (BigDecimal)calculatedAmt.getValue();
				/*End*/
				
				if ((loadingCost.compareTo(Env.ZERO) == 1 && loadCharge_ID > 0 &&  isCheck == true) || 
						(calAmt.compareTo(Env.ZERO) == 1 && loadCharge_ID > 0 &&  isCheck == true)	
					)
				{
					
					isCheck=CreateInvoice(loadCharge_ID, loadingCost,"Loading Cost");
					
				}
				
				if(isCheck == true)
				{
					loadChargeField.setEnabled(false);
					//dryingChargeField.setEnabled(false);
					loadCost.setReadWrite(false);
					
					//grpAdvPanel.setVisible(true);
					X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,trx.getTrxName());
					if(mpf.IsReadyForBill() == false)
					{
						allocateButton.setVisible(true);
						allocateButton.setEnabled(true);
						readyButton.setVisible(true);
						readyButton.setEnabled(true);
						crMemoButton.setEnabled(false);
					}
				}
				
				if (isCheck ==true) 
				{
					trx.commit();
					FDialog.info(m_WindowNo, form, "info", info);
				}
				else
				{
					isCheck = false;
					isSave = false;
					//info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					try {
					trx.rollback();
					} catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
					FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				FDialog.info(m_WindowNo, form, "info", info);
				}
				
				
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
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null)
				trx.close();		
		}	
		
	}
	
	
	private boolean CreateInvoice(int chargeID,BigDecimal payAmt,String Type)
	{
		Boolean IsCommit=true;
		int C_DocType_ID = getInv_DocType();
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
		BigDecimal calAmt = Env.ZERO;
		
		MOrder ordr=new MOrder (Env.getCtx(),C_Order_ID,get_TrxName() );
		
		MInvoice invoice = new MInvoice (Env.getCtx(), 0,get_TrxName() );
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);
		invoice.setIsSOTrx(false);
		invoice.setC_BPartner_ID(ordr.getC_BPartner_ID());
		invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
		invoice.setPOReference(""+ordr.getDocumentNo());
		invoice.setDescription(" MPF Deduction : "+regNoTextBox.getValue());
		invoice.setAD_Org_ID(ordr.getAD_Org_ID());
		
		if (!invoice.save())
		{
			info=info+" Can not save Invoice.";
			IsCommit=false;
			isSave=false;
		}
		else
		{
			info=info+" Invoice : "+ invoice.getDocumentNo();
			MInvoiceLineExt invoiceline = null;
			if(payAmt.compareTo(Env.ZERO) == 1 && isSave )
			{
				invoiceline = new MInvoiceLineExt (invoice);
				invoiceline.setC_Charge_ID(chargeID);        					
				invoiceline.setQtyInvoiced(Env.ONE);
				invoiceline.setQtyEntered(Env.ONE);
				invoiceline.setPriceActual(payAmt);
				invoiceline.setPriceEntered(payAmt);
				invoiceline.setPriceLimit(payAmt);
				invoiceline.setDescription("MPF Bill Checking : ");
				invoiceline.setTDSexempted(true); //=====Added on 2022-07-02
				invoiceline.setVDSexempted(true); //=====Added on 2022-07-02
	
				if (!invoiceline.save()){
					info=info+" Can not save Invoice Line for Product.";
					IsCommit=false;
					isSave=false;
				}	
			}
			
			calAmt = (BigDecimal)calculatedAmt.getValue();
			BigDecimal unloadingrate = (BigDecimal)unloading_rate.getValue();
			if(calAmt== null)
			{
				calAmt= Env.ZERO;
			}
			
			if(calAmt != null)
			{		
				if(calAmt.compareTo(Env.ZERO) == 1 && isSave )
				{
					invoiceline = null;
					invoiceline = new MInvoiceLineExt (invoice);
					invoiceline.setC_Charge_ID(chargeID);        					
					invoiceline.setQtyInvoiced(Env.ONE);
					invoiceline.setQtyEntered(Env.ONE);
					invoiceline.setPriceActual(calAmt);
					invoiceline.setPriceEntered(calAmt);
					invoiceline.setPriceLimit(calAmt);
					invoiceline.setDescription("MPF Bill Checking : Less Drying cost");
					invoiceline.setTDSexempted(true); //=====Added on 2022-07-02
					invoiceline.setVDSexempted(true); //=====Added on 2022-07-02
					
					if (!invoiceline.save()){
						info=info+" Can not save Invoice Line for Product.";
						IsCommit=false;
						isSave=false;
					}
					
				}
			}
			
			
			X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,trx.getTrxName());
			if(Type.equals("Drying Cost"))
			{
				mpf.setdrycostmemo(invoice.getDocumentNo());
			}
			else
			{
				mpf.setloading_cost(payAmt);
				mpf.setloadcostmemo(invoice.getDocumentNo());
				mpf.setUnloadingChargePerKG(unloadingrate);
				mpf.setdeductedTK(calAmt);
				
				
			}
			if(!mpf.save()){
				info=info+" Can not save MPF (Credit Memo).";
				IsCommit = false;
			}

		}
		if(IsCommit == true)
		{
			
			boolean isProcessed=false;

			invoice.setDocAction(invoice.DOCACTION_Complete);
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			
			if(!isProcessed){
				IsCommit=false;
				isSave=false;
				info=info+" Credit Memo can not be completed.";

			}
			else
			{

				invoice.setDocStatus(invoice.DOCSTATUS_Completed);
				if(!invoice.save()){
					IsCommit=false;
					info=info+" Credit Memo can not be updated.";

				}

				if(IsCommit !=false)
				{
						BigDecimal creditMemoAmt = payAmt.add(calAmt);


						MInvoice billInv=new MInvoice(Env.getCtx(),C_Invoice_ID,get_TrxName());
						BigDecimal unallocatedAmt=billInv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
						BigDecimal writeOffAmt=Env.ZERO;

						BigDecimal alloc_amt=Env.ZERO;
					
						
						alloc_amt=creditMemoAmt;
						
					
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
								info=info+"\n<font color=red size=3>Error :Allocation Line not saved for Deduction : "+invoice.getDocumentNo()+"</font>";
								IsCommit=false;
								isSave = false;
							}
						}
						if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
							String docstatus=alloc.completeIt();
							if(docstatus.equals(alloc.DOCSTATUS_Completed)){
								alloc.setDocStatus(docstatus);
								if(!alloc.save()){
									info=info+"Allocation header not updated";
									IsCommit=false;
									isSave = false;
								}
								
							}
							else{
								info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
								IsCommit=false;
								isSave = false;
							}
						}
					//}
				}						
			
			}
		}
		
		if(IsCommit == true)
		{
			if(Type.equals("Drying Cost"))
			{
				dryingInv.setValue(invoice.getDocumentNo());
				
			}
			else
			{
				loadInv.setValue(invoice.getDocumentNo());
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
	
	
	public WMPFAccountsDetail() {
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
	private void dynParameter() throws Exception 
	{
		
	}
	
	private void createSelectionPanel() 
	{
		
		Caption caption = new Caption("MPF DETAILS");
		caption.setStyle("font-weight:bold;color:black");
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		row1.appendCellChild(regNOlbl,1);
		row1.appendCellChild(regNoTextBox,2);
		regNoTextBox.setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold;color:blue");
		regNoTextBox.addEventListener(Events.ON_CHANGE,this);
		
		row1.appendCellChild(orderlbl,1);
		row1.appendCellChild(orderValue,2);
		orderValue.setStyle("font-weight:bold;font-size: 13px");
		
		row1.appendCellChild(bplbl,1);
		row1.appendCellChild(bpValue,2);
		bpValue.setStyle("font-weight:bold;font-size: 13px");
		
		
		

		
		row1 = rows.newRow();
		
		row1.appendCellChild(intimelbl,1);
		row1.appendCellChild(intimeValue,2);
		//orderValue.setStyle("font-weight:bold;font-size: 13px");
		
		row1.appendCellChild(exittimelbl,1);
		row1.appendCellChild(exittimeValue,2);
		
		
		row1.appendCellChild(trucknolbl,1);
		row1.appendCellChild(trucknoValue,2);
		//bpValue.setStyle("font-weight:bold;font-size: 13px");
		
		
		row1 = rows.newRow();
		
		row1.appendCellChild(challannolbl,1);
		row1.appendCellChild(challannoValue,2);
		
		row1.appendCellChild(gateregnolbl,1);
		row1.appendCellChild(gateregnoValue,2);
		
		row1.appendCellChild(weightlbl,1);
		row1.appendCellChild(weightValue,2);
		
		row1 = rows.newRow();
		
		row1.appendCellChild(headbaglbl,1);
		row1.appendCellChild(bagsValue,2);
		
		row1.appendCellChild(new Label("ERP MRR #"),1);
		row1.appendCellChild(erpMR,2);

		row1.appendCellChild(new Label("ERP INV #"),1);
		row1.appendCellChild(mrInv,2);
		
		
		grpSelectionPanel.appendChild(caption);
		confirmPanel.setEnabled("Ok", false);
		
		//caption = new Caption("Quality Control Certificate");
	}
	
	private void createMainPanel() 
	{
		form.getChildren().clear();
		
		grpSelectionPanel.setStyle("height:30%;width:100%; position:absolute; left:0%; top:0%; background:#ccffff;overflow:auto");
		//grpSelectionPanel.setStyle("height:30%;width:98%; position:absolute; left:0%; top:0%; overflow:auto");
		form.appendChild(grpSelectionPanel);
		
		grpinvoicelPanel.setStyle("height:21%; width:100%;  position:absolute; top:30%; background:#FAF0E6; overflow:auto");
		form.appendChild(grpinvoicelPanel);
		grpinvoicelPanel.setVisible(false);
		
		
		
		
		readyButton.setStyle("height:5.5%; width:12%;position:absolute; left:60%;top:54%; overflow:auto;font-weight:bold;color:blue");
		form.appendChild(readyButton);
		readyButton.addActionListener(this);
		readyButton.setEnabled(false);
		readyButton.setVisible(false);
		
		
		allocateButton.setStyle("height:5.5%; width:10%;position:absolute; left:73%;top:54%; overflow:auto;font-weight:bold;color:blue");
		form.appendChild(allocateButton);
		allocateButton.addActionListener(this);
		allocateButton.setEnabled(false);
		allocateButton.setVisible(false);
		
		
		crMemoButton.setStyle("height:5.5%; width:15%;position:absolute; left:84%;top:54%; overflow:auto;font-weight:bold;color:blue");
		form.appendChild(crMemoButton);
		crMemoButton.addActionListener(this);
		crMemoButton.setEnabled(false);
		crMemoButton.setVisible(false);

		
	}
	
	private int getMpfID(String MpfValue)
	{
		int T_MPF_Registration_ID = 0; 
		String sql=" Select T_MPF_Registration_ID from T_MPF_Registration where " +
				" mpf_no='"+MpfValue+"'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				T_MPF_Registration_ID=rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return T_MPF_Registration_ID;
	}
	
	public String getInvoiceDocNo(int M_InOut_ID)
	{
		String docNo = null;
		String sql = " SELECT documentno,inv.C_Invoice_ID"
				+ " FROM C_Invoice inv"
				+ " Join C_InvoiceLine invl on (inv.c_invoice_id = invl.c_invoice_id)"
				+ " WHERE invl.m_inoutline_id = "
				+ " ( select M_InoutLine_ID from M_InoutLine WHERE M_InOut_ID = "+M_InOut_ID
				+ " )" ;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				docNo = rs.getString(1);
				C_Invoice_ID = rs.getInt(2);
				invList.add(C_Invoice_ID);
			}
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql, e);
			return e.getLocalizedMessage();
		}
		finally
		{
			DB.close(rs, pstmt);
		}
		return docNo;
	}
	
	BigDecimal totalInvoice = Env.ZERO;
	public void addInvDetail()
	{
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		
		
		
		grpinvoicelPanel.setVisible(true);
		grpinvoicelPanel.appendChild(invPanel);
		invPanel.setVisible(true);
		//parameterLayout.setHeight("100%");
		parameterLayout.setStyle("width:98%");
		//parameterLayout.setHeight("100%");
		
		invPanel.appendChild(parameterLayout);
		invPanel.setStyle("height:70%; width:98%; overflow:auto;position:absolute;");

		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
				
		row1 = rows.newRow();
		row1.appendCellChild(new Label(" Net Received in Kg "),1);
		
		X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
		BigDecimal  net_rcv = Env.ZERO;
		net_rcv = mpf.getnet_weight();
		if(net_rcv.compareTo(Env.ZERO) == 1)
		{
			row1.appendCellChild(new Label((net_rcv).toString()),2);		
		}
		else
			row1.appendCellChild(new Label(),2);
		
		
		row1.appendCellChild(new Label(" Rate Tk/Kg "),1);
		BigDecimal rate = getRate();
		row1.appendCellChild(new Label(rate.toString()),2);
		
		row1.appendCellChild(new Label(" Total Amount "),1);
		BigDecimal TotalAmt = Env.ZERO;
		if(rate.compareTo(Env.ZERO) == 1)
		{
			TotalAmt = (net_rcv).multiply(rate);
			totalInvoice = TotalAmt;
		}
		row1.appendCellChild(new Label(TotalAmt.toString()),2);

		row1 = rows.newRow();
		
		row1.appendCellChild(new Label(" Less: Load/Unload Cost (Rejected)"),1);
		row1.appendCellChild(loadCost.getComponent(),2);
		loadCost.setReadWrite(true);
		if (T_MPF_Registration_ID > 0)
		{
			//X_T_MPF_Registration mpf_u =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
			BigDecimal loading_cost = Env.ZERO;
			if(mpf.getreceived_bags().compareTo(Env.ZERO) ==1)
			{
				
				loading_cost = net_rcv.divide(mpf.getreceived_bags(),2,BigDecimal.ROUND_HALF_UP).multiply(mpf.getrejected_bags().multiply(new BigDecimal(0.1)));
				loadCost.setValue(loading_cost);
				loadCost.setReadWrite(false);
				
				if(loading_cost.compareTo(Env.ZERO)==1 && mpf.IsReadyForBill() == false)
				{
					crMemoButton.setVisible(true);
					crMemoButton.setEnabled(true);
				}
					
				
			}
			else
			{
				loadCost.setValue(Env.ZERO);
				loadCost.setReadWrite(true);
			}
			
			
		}
		else
		{
			loadCost.setValue(Env.ZERO);
			loadCost.setReadWrite(true);
		}
		int loadCharge_ID = 0;
		if(loadInv.getValue() != null)
		{
			loadCharge_ID = getLoadChargeID(loadInv.getValue());
		}
		
		row1.appendCellChild(new Label(" Charge"),1);
		row1.appendCellChild(loadChargeField,2);
		
		loadChargeField.setRows(1);
		loadChargeField.setMold("select");
		//loadChargeField.setStyle("width:120px");
		KeyNamePair[] loadChargeFieldPair = getCharge("Loading & Unloading");

		for (int i = 0; i < loadChargeFieldPair.length; i++)
		{
			loadChargeField.appendItem(loadChargeFieldPair[i].getName(), loadChargeFieldPair[i]);
			if(loadCharge_ID > 0)
			{
				if(loadCharge_ID == loadChargeFieldPair[i].getKey())
				{
					loadChargeField.setSelectedIndex(i);
				}
			}
		}
		loadChargeField.addActionListener(this);
		
		
		row1.appendCellChild(new Label(" Credit Memo# "),1);
		row1.appendCellChild(loadInv,2);
		loadInv.setReadonly(true);
		/*New Change on 06-02-21*/
		row1 = rows.newRow();

		row1.appendCellChild(new Label(" Unloading Charge Per Kg "),1);
		row1.appendCellChild(unloading_rate.getComponent(),2);
		unloading_rate.addValueChangeListener(this);
		
		row1.appendCellChild(new Label(" Calculated Amount"),1);
		row1.appendCellChild(calculatedAmt.getComponent(),2);
		calculatedAmt.setReadWrite(false);
		
		/*End*/
		
		
		System.out.println(loadInv.getValue());
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "FEED MILL ACCOUNTS DEPARTMENT"));
		title.setStyle("font-weight:bold;color:black");
		grpinvoicelPanel.appendChild(title);
		if(T_MPF_Registration_ID > 0)
		{
			
			
			if(mpf.getloadcostmemo() !=null )
			{
				confirmPanel.setEnabled("Ok", false);
				loadChargeField.setEnabled(false); 
				loadCost.setReadWrite(true);
				crMemoButton.setEnabled(false);
				//grpAdvPanel.setVisible(true);
				if(mpf.IsReadyForBill() == false)
				{
					allocateButton.setVisible(true);
					allocateButton.setEnabled(true);
					readyButton.setVisible(true);
					readyButton.setEnabled(true);
				}
			}
			else
			{
				if(mpf.isActive() == true)
				{
					confirmPanel.setEnabled("Ok", false);
				}
				else	
					confirmPanel.setEnabled("Ok", true);
			}
				
		}
		
	}
	
	
	public BigDecimal getRate()
	{
		BigDecimal rate = Env.ZERO;
		String sql = " select pricelist from c_orderline line "
				   + " where C_Order_ID="+C_Order_ID+"";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			rs = pstmt.executeQuery();
			while(rs.next()){	
				if(rs.getBigDecimal(1) != null)
					rate=rs.getBigDecimal(1);
				//payList.add(C_Payment_ID);
			}
			rs.close();
			pstmt.close();
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		return rate;
		
	}

	private KeyNamePair[] getCharge(String name)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		//String sql = " Select C_Charge_ID,name from C_Charge where to_tsvector('simple',name)@@ to_tsquery('simple','"+name.toLowerCase()+"') "+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
		String sql = " Select C_Charge_ID,name from C_Charge where name like '%"+name+"%' "
					+ " and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'

		return DB.getKeyNamePairs(sql,true);
	}
	
	private int getLoadChargeID(String name)
	{
		int chargeID = 0;
		/**
		 * Rifat Block Requested By Shohorab Bhai
		 * Date 03 April 2023
		 * Mail: Re: Fix sql in KFG java code.
		 *
		String sql = " Select line.C_Charge_ID  "
					+" from c_invoiceline line"
					+" join c_invoice inv on (inv.c_invoice_id = line.c_invoice_id)"
					+" join c_charge charge on (charge.c_charge_id = line.c_charge_id)"
					+" where documentno like '"+name+"'"
					+" and charge.name like '%Loading & Unloading%' "; //like '%"+name.toLowerCase()+"%'
		*/
		/**
		 * Rifat Added Requested By Shohorab Bhai
		 * Date 03 April 2023
		 * Mail: Re: Fix sql in KFG java code.
		 */
		String sql = "  Select line.C_Charge_ID"
				+ " from c_invoice inv"
				+ "    join c_invoiceline line on (inv.c_invoice_id = line.c_invoice_id)"
				+ "    join c_charge charge on (charge.c_charge_id = line.c_charge_id)"
				+ " where "
				+ "    upper(inv.documentno) like upper('"+name+"')"
				+ "    and charge.name like '%Loading & Unloading%' ";
		//Rifat End
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					chargeID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return chargeID;
	}
	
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
				
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}
	

	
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
	

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

}
