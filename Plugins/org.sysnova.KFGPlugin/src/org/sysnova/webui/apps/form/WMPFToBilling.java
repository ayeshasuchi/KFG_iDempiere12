package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MInOut;
import org.compiere.model.MInvoice;
import org.compiere.model.MOrder;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MUser;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.model.X_T_Bill_MR;
import org.compiere.model.X_T_MPF_Registration;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.MPFToBilling;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.compiere.model.MOrg;


public class WMPFToBilling extends MPFToBilling implements IFormController, EventListener<Event>,ValueChangeListener
{

	private static CLogger log = CLogger.getCLogger(WMPFToBilling.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}


	Panel parameterPanel = new Panel();
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpReceivePanel = new Groupbox();
	
	int assignedBy_ID = 0;
	Row rcvProductColRow = null;
	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();
	Row rcvProductRow = null;
	
	private Label assignedByLabel = new Label("Received By");
	private Label assignedByField = new Label();
	
	private Label billSubmitDateLabel = new Label("Receive Date");
	private WDateEditor billSubmitDateField = new WDateEditor();
	
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	
	Panel rcvDataListPanel = new Panel();
	ArrayList bill_List=new ArrayList();
	ArrayList button_List=new ArrayList();
	ArrayList saveList = new ArrayList();
	int M_InOut_ID = 0;
	int C_Order_ID = 0;
	int C_Invoice_ID = 0;
	private ArrayList invList = new ArrayList();
	String Inv_Org_ID = "";
	
	
	Trx trx = null;
	private String info = "";
	private String m_trxName = null;
	Boolean isSave = true;
	
	
	public WMPFToBilling() 
	{	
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
	
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if(source instanceof Button){
			for(int i=0;i<button_List.size();i++){
				Button btn=(Button)button_List.get(i);
				Vector productLine=(Vector)saveList.get(i);
				//String Description = ((String)productLine.get(0));
				
				int Mpf_ID = (Integer)(productLine.get(0));
				int Order_ID = (Integer)(productLine.get(1));
				int Inout_ID = (Integer)(productLine.get(2));
				int Inv_ID = (Integer)(productLine.get(3));
				BigDecimal invamt =  (BigDecimal)(productLine.get(4));
				
				if(source==btn)
				{
					//================Added by shusmita on 2020-07-23
					if(invamt.compareTo(Env.ZERO) <= 0 ) {
						FDialog.error(m_WindowNo, form, "Error"," Bill Amount can not be ZERO.");
						return;
					}
					//================Added by shusmita on 2020-04-16 for checking whether the bill is already sent or not===
					btn.setEnabled(false); //===for avoiding double press of button
					X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),Mpf_ID,null);
					if(mpf.IsComplete()) {
						FDialog.error(m_WindowNo, form, "Error","This bill is already sent to billing.");
						return;
					}
					//===========End by shusmita
					
					//2025-06-17 added by Shanzida
					MOrder ordr=new MOrder(Env.getCtx(),Order_ID,null);
					Inv_Org_ID = getInvOrgID(ordr.getAD_Org_ID());
					MOrg org = new MOrg(Env.getCtx(), ordr.getAD_Org_ID(), null);
					
					if (Inv_Org_ID == null || Inv_Org_ID=="") {
						FDialog.error(m_WindowNo, form, "Error","No Bill mapping has been configured for this organization "+org.getName()+". Please contact the administrator.");
						return;
					}
					//2025-06-17 end by Shanzida
					
					//generateBankTransfer(billCheck_ID,DocNo,Description);
					sendToBilling(Mpf_ID,Order_ID,Inv_ID,invamt,Inout_ID);
					
					if (isSave == true)
					{
						btn.setEnabled(false);
					}
					//======Added by shusmita on 2020-04-16
					else {
						btn.setEnabled(true);
					}
					//======End by shusmita on 2020-04-16
				}
			}
		}
	}

	
	
	
	
	@Override
	public void valueChange(ValueChangeEvent evt) {
		// TODO Auto-generated method stub
		
	}
	private void dynParameter() throws Exception 
	{
		Properties ctx = Env.getCtx();
	}
	
	
	private boolean sendToBilling(int Mpf_ID, int Order_ID, int Inv_ID,BigDecimal invamt,int Inout_ID)
	{
		info = "";
		Boolean IsCommit=true;
		try 
		{
	      	trx = null;
			trx = Trx.get(Trx.createTrxName("WMPFSendToBill"), true);	 		      	
	      	trx.start();
	      	if (trx.isActive()) {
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
				return false;
			}
	      	
	      	
	      	X_T_MPF_Registration mpf =null;
			if (trx.isActive()) 
			{
				mpf =new X_T_MPF_Registration(Env.getCtx(),Mpf_ID,get_TrxName());
				MOrder ordr=new MOrder(Env.getCtx(),Order_ID,get_TrxName());
				
				
				int Submitted_By_ID=Env.getAD_User_ID(Env.getCtx());
				Long beginTine = (new java.util.Date()).getTime();
				
				X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),0,get_TrxName());
				Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
				
				MBPartner billbp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),get_TrxName());
				Timestamp expectDate=null;
				//if(billbp.isEmployee() == true)
				//{
					
					if(billbp.getC_PaymentTerm_ID() > 0)
					{
						MPaymentTerm pterm=new MPaymentTerm(Env.getCtx(),billbp.getC_PaymentTerm_ID(),get_TrxName());
						expectDate=new Timestamp(DateTrx.getTime()+(pterm.getNetDays() * 24 * 60 * 60 * 1000));

					}
					else
					{
						expectDate=new Timestamp(DateTrx.getTime()+(10 * 24 * 60 * 60 * 1000));
					}
				//}
				
				
				billCheck.setC_Order_ID(Order_ID);
				billCheck.setB_Submit_date(DateTrx);
				billCheck.setE_Payment_date(expectDate);
				billCheck.setAD_Org_ID(ordr.getAD_Org_ID());
				billCheck.setBill_Number(beginTine.toString());	
				//billCheck.setM_Receipt(m_receipt);
				billCheck.setVat_Deduction("NA");
				billCheck.setsupplier_challan("NA");
				billCheck.setSubmitted_By_ID(Submitted_By_ID);
				billCheck.setAmount(invamt);
				billCheck.setConfirm(true);
				billCheck.setC_BPartner_ID(ordr.getC_BPartner_ID());
                billCheck.setbillType("MPF Payment"); 
                billCheck.setC_DocType_ID(getDocumentType());
               // billCheck.setT_MPF_Registration_ID(Mpf_ID); //=====Added on 2020-07-23
                
				if(billCheck.save()){
					info=info+" Bill No : "+beginTine.toString()+" is saved.";
					String challanNo=mpf.getChallan_No();
					//int mr_ID=getMR(challanNo);
					int inv_id=Inv_ID;
					
					X_T_Bill_MR billMR=new X_T_Bill_MR(Env.getCtx(),0,get_TrxName());
					billMR.setT_Bill_Checking_ID(billCheck.getT_Bill_Checking_ID());
					billMR.setDocumentNo(challanNo);
					billMR.setM_InOut_ID(Inout_ID);
					billMR.setC_Invoice_ID(inv_id);
					
					if(!billMR.save()){
						info=info+" <br><font color=red>@ERROR@ Challan No : "+challanNo+" is not saved.</font>";
						IsCommit=false;
					}
				}
				else{
					info=info+"<br><font color=red> @ERROR@ Bill No : "+beginTine.toString()+" can not be saved.</font>";
					IsCommit=false;
				}
			}
			
			//X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,trx.getTrxName());
			
			if(IsCommit==true)
			{
				mpf.setIsComplete(true);
				IsCommit = mpf.save();
			}
			
			if (IsCommit==true) 
			{
				trx.commit();
				FDialog.info(m_WindowNo, form, info);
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
				info=info+"Transaction has rollbacked";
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
		}
		
		return IsCommit;
	}
	
	
	
	private int getDocumentType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID from C_DocType where name = 'Bill Checking' and ad_client_id="+AD_Client_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				C_DocType_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return C_DocType_ID;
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
		
		assignedBy_ID = Env.getAD_User_ID(Env.getCtx());
		MUser usr=new MUser(Env.getCtx(),assignedBy_ID,null);
		String assignedBy=usr.getName();

		if(usr.getC_BPartner_ID() > 0){
			MBPartner bp=new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),null);
			assignedBy=bp.getValue()+"-"+bp.getName();
		}
		
		row1.appendCellChild(assignedByLabel.rightAlign(),1);
		row1.appendCellChild(assignedByField,1);
		assignedByField.setValue(assignedBy);
		assignedByField.setStyle("font-weight:bold");

		row1.appendCellChild(billSubmitDateLabel.rightAlign(),1);
		row1.appendCellChild(billSubmitDateField.getComponent(),1);
		billSubmitDateField.setReadWrite(false);
		


		//confirmPanel.setEnabled("Ok", true);
	}
	
	
	private void createMainPanel() {
		
		form.getChildren().clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		
		grpReceivePanel.setStyle("height:80%; width:98%;position:absolute; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		//confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:92.5%; overflow:auto");
		//form.appendChild(confirmPanel);


		//confirmPanel.setEnabled("Ok", true);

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
		

		bill_List.clear();
		button_List.clear();
		saveList.clear();
		
		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");




		
		Label t = new Label("MPF No");
		t.setStyle("font-weight:bold;color=blue");
		rcvProductColRow.appendCellChild(t,1);

		t = new Label("P.O. No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("ERP MRR #");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("ERP INV #");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		
		t = new Label("Confirm Payment");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Bill To Be Sent";
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);
		
		bill_List=getALLTransfer();
		for(int i=0;i<bill_List.size();i++){
			int temp_ID=(Integer)bill_List.get(i);
			if(temp_ID > 0)
				addExistDisplay(temp_ID);
		}
	}
	
	private ArrayList getALLTransfer(){
		ArrayList data1=new ArrayList();

		String sql = " select T_MPF_Registration_ID"
				+ " from T_MPF_Registration pay"
				+ " where " 
				+ " isreadyforbill = 'Y' AND iscomplete = 'N'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data1;
	}
	
	
	private void addExistDisplay(int temp_ID)
	{
		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setHeight("0px");
		
		
		Vector<Object> line = new Vector<Object>();
		

		
		X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),temp_ID,null);
		

		
		
		Label mpfNO = new Label("" + mpf.getMPF_No());
		rcvProductColRow.appendCellChild(mpfNO,1);
			
		
		
		X_C_Order ordr =new X_C_Order(Env.getCtx(),mpf.getC_Order_ID(),null);
		Label to_Account = new Label(""+ordr.getDocumentNo());
		rcvProductColRow.appendCellChild(to_Account,1);
		

		
		X_C_BPartner bp = new X_C_BPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
		Label bpdetails = new Label("" + bp.getValue() + "-" +bp.getName());
		rcvProductColRow.appendCellChild(bpdetails,1);
		
		
		if((Integer)mpf.getM_InOut_ID() != 0)
		{
			M_InOut_ID = (Integer)mpf.getM_InOut_ID();
			
			
			//int C_Order_ID = mInout.getC_Order_ID();
			
		}
		
		MInOut mInout=new MInOut(Env.getCtx(), M_InOut_ID, null);
		Label erpMR = new Label("" + mInout.getDocumentNo());
		rcvProductColRow.appendCellChild(erpMR,1);
		
		
		C_Order_ID = mpf.getC_Order_ID();
	//	String docNo = getInvoiceDocNo(C_Order_ID);
		String docNo = getInvoiceDocNo(M_InOut_ID);
		Label mrInv = new Label(docNo);
		rcvProductColRow.appendCellChild(mrInv,1);
		
		
		
		
		BigDecimal rate = getRate();
		//BigDecimal TotalAmt = (mpf.getNet_Rcved()).multiply(rate);
		BigDecimal TotalAmt = Env.ZERO;
		
		MInvoice inv=new MInvoice(Env.getCtx(),C_Invoice_ID,null);
		//====Changed from subtract to add by shusmita on 2021-04-07 as discussed with Rifat bhaia and Priyanka
		TotalAmt = inv.getGrandTotal().add(getTaxAmt(C_Invoice_ID));
		
		Label amt = new Label("" + TotalAmt);
		rcvProductColRow.appendCellChild(amt,1);
		
		line.add(temp_ID);
		line.add(mpf.getC_Order_ID());
		line.add(M_InOut_ID);
		line.add(C_Invoice_ID);
		line.add(TotalAmt);

		
		Button createPaymentButton=new Button("Send To Billing");
		rcvProductColRow.appendCellChild(createPaymentButton,1);
		String tooltiptext="Press this button to Send Billing.";
		createPaymentButton.setTooltiptext(tooltiptext);
		createPaymentButton.addActionListener(this);
		createPaymentButton.setWidth("150px");
		createPaymentButton.setStyle("font-weight:bold;color:blue");;
		button_List.add(createPaymentButton);
		saveList.add(line);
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
				//invList.add(C_Invoice_ID);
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
	
	public BigDecimal getRate()
	{
		BigDecimal rate = Env.ZERO;
		//=======Changed by shusmita from pricelist to priceactual on 2020-07-23
		String sql = " select priceactual from c_orderline line "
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
	
	//private String			m_trxName = null;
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
	
	//2025-06-04 added by shanzida
	private String getInvOrgID(int Org_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String inv_org_ID = null;
		//Org_ID=1000256;
		sql = new StringBuffer("");
		sql.append("select string_agg(bill_org_id::text,',') from T_BillCheck_Org "
				+ " where isactive ='Y' and bill_type ='MPF_Payment' and Ad_client_id=" + AD_Client_ID
				+ " AND inv_org_id =" +Org_ID+ "");

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				inv_org_ID = rs.getString(1);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return inv_org_ID;
	}

}
