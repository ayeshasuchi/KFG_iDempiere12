package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import javax.swing.plaf.multi.MultiColorChooserUI;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAccount;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MCharge;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MQuery;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MCashLineExt;
import org.sysnova.webui.factory.KFGAdvanceSettlement;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


public class WKFGAdvanceSettlement extends KFGAdvanceSettlement implements IFormController, EventListener<Event>,ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	private static CLogger log = CLogger.getCLogger(WKFGAdvanceSettlement.class);
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();
	private Groupbox grpIssuePanel = new Groupbox();
	
	private Label bpartnerLabel = new Label("Employee");
	private WSearchEditor bpartnerSearch = null;
	
	private Label empOrgLabel = new Label("Organization");
	private Label empOrgField = new Label();
	
	private Label settlementDateLabel = new Label("Settlement Date");
	private WDateEditor settlementDateField = new WDateEditor();
	
	private Label CReturnLabel = new Label("Cash Return");
	Checkbox CReturn = new Checkbox();
	
	
	private Label purchaseNoLabel = new Label("PO No");
	private Textbox purchaseNoField= new Textbox();
	
	private Label dateOrderLabel = new Label("PO Date");
	private Label dateOrderField = new Label();
	
	private Label poTotalLabel = new Label("PO Value");
	private Label poTotalField = new Label();
	
	private Label reqNoLabel = new Label("Requisition No");
	private Label reqNoField = new Label();
	
	private Label pOrgLabel = new Label("Organization");
	private Label pOrgField = new Label();
	
	private Label bpLabel = new Label("Supplier");
	private Label bpField = new Label();
	
	private Label expectedPayDateLabel = new Label("Expected Payment Date");
	private WDateEditor  expectedPayDateField = new WDateEditor();
	
	private Label desLabel = new Label("Description");
	private Textbox desField= new Textbox();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productColRow = null;
	
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList cashReturnList = new ArrayList();
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	Panel parameterPanel = new Panel();
	Panel billPanel = new Panel();
	Panel issueDataListPanel = new Panel();
	
	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();
	ArrayList paymentList = new ArrayList();

	Row issueProductRow = null;
	Row issueProductColRow = null;
	int C_BPartner_ID = 0;
	int C_Order_ID = 0;
	int C_Payment_ID = 0;
	int New_C_Payment_ID = 0; 
	int C_Cash_ID = 0;
	
	boolean isSave = true;
	Trx trx = null;
	private String info = "";
	private String m_trxName = null;
	
	public WKFGAdvanceSettlement() {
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
	
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		
		if(source == purchaseNoField)
		{
			String po_no=purchaseNoField.getValue();
			
			if(C_BPartner_ID == 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Employee Before Purchase Order.");
				purchaseNoField.setValue("");
				return;
			}
			
			
			String sql=" Select C_Order_ID from C_Order " +
					" where documentno='"+po_no+"'" +
					" And isSoTrx='N' and docstatus in ('CO','CL') AND C_BPartner_ID = '"+C_BPartner_ID+"' ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
		
					C_Order_ID=rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e1) {
				log.log(Level.SEVERE, sql.toString(), e1);
			}
			
			if(C_Order_ID > 0)
			{
				CReturn.setDisabled(false);
				MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
				
				MBPartner bp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
				MOrg org=new MOrg (Env.getCtx(),ordr.getAD_Org_ID(),null);
				
				
				BigDecimal journalAmt = getJournalAmt(po_no);
				BigDecimal Amount = Env.ZERO;
				
				if(journalAmt == null)
					journalAmt = Env.ZERO;
				
				
				if(journalAmt.compareTo(ordr.getGrandTotal().divide(Env.ONE, 0, BigDecimal.ROUND_DOWN)) >= 0)
				{
					FDialog.error(m_WindowNo, form, "Error","This Purchase Order Allready Settled.");
					purchaseNoField.setValue("");
					return;
				}
				else if(journalAmt.compareTo(ordr.getGrandTotal().divide(Env.ONE, 0, BigDecimal.ROUND_DOWN)) < 0)
				{
					Amount = (ordr.getGrandTotal().divide(Env.ONE, 0, BigDecimal.ROUND_DOWN)).subtract(journalAmt);
				}
				
				pOrgField.setValue(org.getName());
				bpField.setValue(bp.getValue()+"-"+bp.getName());
				dateOrderField.setValue(""+ordr.getDateOrdered());
				poTotalField.setValue(""+Amount);
				if(ordr.getPOReference() != null)
				{
					reqNoField.setValue(ordr.getPOReference());
				}
				
			}
			else
			{
				FDialog.error(m_WindowNo, form, "Error","Enter valid Purchase Order.");
				purchaseNoField.setValue("");
				return;
			}
		}
		else if(source == purchaseNoLabel){ //poButton
			if(C_Order_ID > 0){
				MQuery query = new MQuery("C_Order");
				query.addRestriction("C_Order_ID", MQuery.EQUAL, C_Order_ID);
				query.setRecordCount(1);
				int AD_WindowNo =getAD_Window_ID("C_Order", false);
				AEnv.zoom (AD_WindowNo, query);
			}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 
		else if (source instanceof Button)
		{
			isCheck();
			
		}
		else if (source instanceof Checkbox || source instanceof Radio) 
		{
			if (isSelectionSelected(CReturn))
			{
				purchaseNoField.setReadonly(true);
				purchaseNoField.setValue("");
				C_Order_ID = 0;
				
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (!isSelectionSelected(m_selectionList.get(i)))
					{
						WNumberEditor f = (WNumberEditor)cashReturnList.get(i);
						f.setReadWrite(false);
					}
					else
					{
						WNumberEditor f = (WNumberEditor)cashReturnList.get(i);
						f.setReadWrite(true);
						
					}
				}
				
			}
			else
			{
				purchaseNoField.setReadonly(false);
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					WNumberEditor f = (WNumberEditor)cashReturnList.get(i);
					f.setReadWrite(false);
				}
			}
			
			
			
			
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//C_Payment_ID = (Integer) paymentList.get(i);
					Vector productLine=(Vector)paymentList.get(i);
					C_Cash_ID = (Integer) productLine.get(3);
					isAtLeastOneSelected=true;
					
				}
			}
			
			if(isAtLeastOneSelected)
			{
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (!isSelectionSelected(m_selectionList.get(i)))
					{
						Checkbox cb=(Checkbox)m_selectionList.get(i);
						cb.setEnabled(false);
						
					}
				}
			}
			else
			{
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					Checkbox cb=(Checkbox)m_selectionList.get(i);
					cb.setEnabled(true);
					
				}
				
			}
			
		}
		

		
	}
	
	private void isCheck()
	{
		BigDecimal returnAmt = Env.ZERO;
		if(C_Cash_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Advance Payment.");
			return;
		}
		
		if(C_BPartner_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Employee.");
			return;
		}
		
		if(!isSelectionSelected(CReturn))
		{
			if(C_Order_ID == 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter valid Purchase Order.");
				return;
			}
			
			MOrder order = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
			BigDecimal purchaseAmt = order.getGrandTotal();
			if(purchaseAmt.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Purchse Amount Should Be Greater Than Zero.");
				return;
			}
			
		}
		else
		{
			for(int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					WNumberEditor f = (WNumberEditor)cashReturnList.get(i);
					returnAmt = (BigDecimal)f.getValue();
					if(returnAmt.compareTo(Env.ZERO) <= 0)
					{
						FDialog.error(m_WindowNo, form, "Error","Return Amount Should Be Greater Than Zero.");
						return;
					}
					
					MCash cash=new MCash(Env.getCtx(), C_Cash_ID, get_TrxName());
					BigDecimal adv = cash.getEndingBalance();
					if(returnAmt.compareTo(adv.abs()) == 1)
					{
						FDialog.error(m_WindowNo, form, "Error","Return Amount Should Not Be Greater Than Advance Amount.");
						return;
					}
				}
			}
				
					
		}
		
		
		
		
		
		
		
		boolean ask = false;
		BigDecimal returnAmt1=  returnAmt	;	
		if(!isSelectionSelected(CReturn))
		{
			
			
			try {
				FDialog.ask(m_WindowNo, form,"Do You Want To Allocate The Advance Payment With PO?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
									//cmd_save();
									createGLJournal();
									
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
		else
		{
			
			try {
				FDialog.ask(m_WindowNo, form,"Do You Want To Return The Advance Payment?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{

								try 
								{
									trx = null;
									trx = Trx.get(Trx.createTrxName("AdvanceGLJournal"), true);	      	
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
										FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
										return;
									}
							      	if (trx.isActive()) 
									{
							      		MCash cash=new MCash(Env.getCtx(), C_Cash_ID, get_TrxName());
							      		//makePaymentNew(cash,returnAmt);
							      		makePaymentNew(cash,returnAmt1);
							      		
							      		if(isSave == true)
										{
											info = info+"\n" +"Created Cash Journal ID "+ cashPayment_str ;
										}
							      		
							      		if(isSave == true)
										{
											try {
												trx.commit();
												//info = info +" GL Journal Document No: "+ GL_JournalBatchDocNo + "";
												FDialog.info(m_WindowNo, form, info);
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
												FDialog.info(m_WindowNo, form, "trx Rollback Excep."+" Date Not Save. "+info);
												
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
								//FDialog.info(m_WindowNo, this, "info", info);
								
								} 
								finally 
								{
									if (trx != null)
										trx.close();		
									//FDialog.info(m_WindowNo, this, info);
									
								}
							
							}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
			
			
		}
		
		
	}
	
	
	
	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (((String) name).equals("C_BPartner_ID")) 
		{
			if (value != "") {
				C_BPartner_ID = Integer.parseInt(("" + value));
				m_selectionList.clear();
				cashReturnList.clear();
				
				MBPartner billbp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
				if(billbp.isEmployee() == true)
				{	
					MOrg org = new MOrg(Env.getCtx(),billbp.getAD_Org_ID(),null);
					empOrgField.setValue(org.getName());
					
					//paymentList = getPayment(C_BPartner_ID);
					int C_Charge_ID = getChargeID();
					if(C_Charge_ID == 0)
					{
						FDialog.error(m_WindowNo, form, "Error","No Charge Found Named Employee Advance for Purchase.");
						return;
					}
					/*
					if(issueProductColRow !=null)
					{
						issueProductColRow.getChildren().clear();
					}
					
					if(issueProductRows !=null)
					{
						issueProductRows.getChildren().clear();
					}
					*/
					addProductLines();
					
					if(paymentList.size() > 0)
					{
						paymentList.clear();
					}
					
					paymentList = getCashCollection(C_BPartner_ID,C_Charge_ID);
					if( paymentList != null && paymentList.size() > 0)
					{
						for(int i = 0; i< paymentList.size();i++)
						{
							Vector productLine=(Vector)paymentList.get(i);
							
							String docName = (String)productLine.get(0);
							Date statementdate = (Date) productLine.get(1);
							BigDecimal amt = (BigDecimal) productLine.get(2);
							
							addDisplay( docName, statementdate,amt );
							/*
							int c_payment_id = 0;
							c_payment_id = (Integer) paymentList.get(i);
							if(c_payment_id > 0)
							{
								addDisplay(c_payment_id);
							}
							*/
						
						}
					}
				}
				else
				{
					FDialog.error(m_WindowNo, form, "Error","Please Enter Valid Employee");
					bpartnerSearch.setValue(null);
					return;
					
				}
				
			}
			else
			{
				if(issueProductColRow !=null)
				{
					issueProductColRow.getChildren().clear();
				}
				
				if(issueProductRows !=null)
				{
					issueProductRows.getChildren().clear();
				}
				
				if(paymentList.size() > 0)
				{
					paymentList.clear();
				}
			}
			
		}
		
	}
	
	private void addDisplay(String docName, Date statementdate,BigDecimal amt ) 
	{
		//MPayment pay = new MPayment(Env.getCtx(),C_Payment_ID,null);
		
		issueProductColRow =  issueProductRows.newRow();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
        m_selectionList.add(cb);
        issueProductColRow.appendCellChild(cb,1);
        
        String sl =""+docName;
        Label prodlabel = new Label(sl);
		prodlabel.setStyle("font-size: 13px");
		issueProductColRow.appendCellChild(prodlabel,1);
		
		String date = ""+statementdate;
		Label datelabel = new Label(date);
		datelabel.setStyle("font-size: 13px");
		issueProductColRow.appendCellChild(datelabel,1);
		
		String amount = ""+amt;
		Label amtlabel = new Label(amount);
		amtlabel.setStyle("font-size: 13px");
		issueProductColRow.appendCellChild(amtlabel,1);
		
		
		WNumberEditor returnTextBox = new WNumberEditor("returnTextBox", false, false, false, DisplayType.Quantity, "returnTextBox");
		issueProductColRow.appendCellChild(returnTextBox.getComponent(),1);
		returnTextBox.setValue(0.0);
		returnTextBox.setReadWrite(false);
		cashReturnList.add(returnTextBox);
		
	}
	

		
	private ArrayList getCashCollection(int C_BPartner_ID,int C_Charge_ID) 
	{
		ArrayList data = new ArrayList();
		String sql=" " +
			" Select cash.c_cash_id || '_' || line.line,cash.statementdate,line.amount "
			+ " + COALESCE((select COALESCE(amount,0) "
			+ " from c_cashline where c_cashline_id = line.ref_cashline_id and amount > 0.0"
			+ " and c_cashline.c_charge_id =  '"+C_Charge_ID+"' "
			+ " ),0) "
			+ " as amount "
			+ ",cash.c_cash_id "+ 
			" From c_cash cash " +
			" join c_cashline line on (line.c_cash_id = cash.c_cash_id) "+
			" where cash.c_bpartner_id = '"+C_BPartner_ID+"' and cashtype = 'C' and docstatus in ('CO','CL') " +
			" and c_charge_id = '"+C_Charge_ID+"'  and "+ 
			" (cash.description not like '%|GL Journal Created%' or cash.description is null) and line.amount < 0";
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(3).compareTo(Env.ZERO) != 0)
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getString(1));
					line.add(rs.getDate(2));
					line.add(rs.getBigDecimal(3));
					line.add(rs.getInt(4));
					data.add(line);
				}
			}
		}
		catch (SQLException e) 
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		
		return data;
	}
	/*
	@Override
	protected void initForm() {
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
			}*
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}*/
	
	private void dynParameter() throws Exception 
	{
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		settlementDateField.setValue(new Timestamp(System.currentTimeMillis())); //Env.getContextAsDate(Env.getCtx(), "#Date")
 	
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

	}
	
	private void createSelectionPanel()
	{
		Caption caption = new Caption("Employee Info");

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
		
		row1.appendCellChild(bpartnerLabel.rightAlign(),1);
		row1.appendCellChild(bpartnerSearch.getComponent(),1);
		
		row1.appendCellChild(empOrgLabel.rightAlign(),1);
		row1.appendCellChild(empOrgField,1);
		
		row1.appendCellChild(settlementDateLabel.rightAlign(),1);
		row1.appendCellChild(settlementDateField.getComponent(),1);
		
		row1.appendCellChild(CReturnLabel,1);
		row1.appendCellChild(CReturn,1);
		CReturn.addActionListener(this);	
		
		grpHeaderPanel.appendChild(caption);
		
		Caption title = new Caption("PO Info");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);
		
		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);
		
		
		productColRow = productRows.newRow();
		
		//productColRow.setSpans("1,1,1,1,1,1,1,3");
		productColRow.setStyle("background:#F5F5F5");
		
		productColRow.appendCellChild(purchaseNoLabel.rightAlign(),1);
		productColRow.appendCellChild(purchaseNoField,1);
		purchaseNoField.addEventListener(Events.ON_CHANGE, this);
		purchaseNoField.addEventListener(Events.ON_OK, this);
		purchaseNoLabel.addEventListener(Events.ON_CLICK, this);
		purchaseNoLabel.setStyle("cursor: pointer; text-decoration: underline");
		
		
		productColRow.appendCellChild(pOrgLabel.rightAlign(),1);
		productColRow.appendCellChild(pOrgField,1);
		
		productColRow.appendCellChild(bpLabel.rightAlign(),1);
		productColRow.appendCellChild(bpField,1);
		
		productColRow = productRows.newRow();
		
		productColRow.appendCellChild(dateOrderLabel.rightAlign(),1);
		productColRow.appendCellChild(dateOrderField,1);
		
		productColRow.appendCellChild(poTotalLabel.rightAlign(),1);
		productColRow.appendCellChild(poTotalField,1);
		
		
		productColRow.appendCellChild(reqNoLabel.rightAlign(),1);
		productColRow.appendCellChild(reqNoField,1);
		
		productColRow = productRows.newRow();
		productColRow.appendCellChild(desLabel.rightAlign(),1);
		productColRow.appendCellChild(desField,1);
		desField.setStyle("width:100%;");

		addProductLines();
		
		
		confirmPanel.setEnabled("Ok", true);

	}
	
	public void addProductLines()
	{
		grpIssuePanel.getChildren().clear();
		if(issueProductColRow !=null)
		{
			issueProductColRow.getChildren().clear();
		}
		
		if(issueProductRows !=null)
		{
			issueProductRows.getChildren().clear();
		}
		
		issueProductColRow =  issueProductRows.newRow();
		
		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendCellChild(t,1);
		
		t = new Label("DocNO");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendCellChild(t,1);
		
		t = new Label("Transaction Date");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendCellChild(t,1);
		
		
		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendCellChild(t,1);
		
		
		t = new Label("Return Amount");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendCellChild(t,1);
		
		Caption title1 = new Caption("Unallocated Advance");		
		grpIssuePanel.appendChild(title1);
		
		grpIssuePanel.appendChild(issueDataListPanel);
		//grpIssuePanel.setStyle("height:98%; width:100%; overflow:auto");
		issueDataListPanel.setStyle("height:98%; width:100%;overflow:auto");
		issueDataListPanel.appendChild(issueProductLayout);
		
	}
	
	private void createMainPanel() 
	{
		form.getChildren().clear();
		
		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		grpbillInfo.setStyle("height:25%; width:98%; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);
		
		grpIssuePanel.setStyle("height:55%; width:98%;top:29%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		form.appendChild(grpIssuePanel);
		
		confirmPanel.setStyle("height:12px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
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
	
	
	private void createGLJournal()
	{
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("AdvanceGLJournal"), true);	      	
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
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
	      	if (trx.isActive()) 
			{
	      		MCash cash=new MCash(Env.getCtx(), C_Cash_ID, get_TrxName());
	    		MOrder order = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
	    		
	    		Timestamp DateTrx = (Timestamp) settlementDateField.getValue();
	    		
	    		MJournalBatch mJournalBatch=null;
				MJournal mJournal=null;
				MJournalLine mJournalLine=null;
				//int C_Period_ID=findPeriod(cash.getStatementDate());
				
				int C_Period_ID=findPeriod(DateTrx);
				
				int mJournalBatch_ID=0;
				String mJournalBatchDocNo="";
				int GL_Journal_ID=0;
				String GL_JournalBatchDocNo="";
				int combination_ID=0;
				BigDecimal empAdv = Env.ZERO;
				BigDecimal purchaseAmt = Env.ZERO;
				
				
				
				mJournalBatch=new MJournalBatch(Env.getCtx(), 0, get_TrxName());
		      	mJournalBatch.setPostingType("A");
		      	mJournalBatch.setGL_Category_ID(getGLCategoryID());//Standard
		      	mJournalBatch.setDateAcct(DateTrx);
		      	mJournalBatch.setDateDoc(DateTrx);
		      	mJournalBatch.setAD_Org_ID(cash.getAD_Org_ID());
		      	mJournalBatch.setC_DocType_ID(getDocTypeID());//GL Journal
		      	mJournalBatch.setC_Period_ID(C_Period_ID);
		    	mJournalBatch.setDocStatus(mJournalBatch.DOCSTATUS_Drafted);
		    	mJournalBatch.setC_Currency_ID(322);//BDT
		    	if(desField.getValue() != "")
		    		mJournalBatch.setDescription("Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
		    				+ ".Cash Journal DocumentNo: " +cash.getName() + " " +"\n" + desField.getValue() );
		    	else
		    		mJournalBatch.setDescription("Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
		    				+ ".Cash Journal DocumentNo: " +cash.getName());
		    	
		    	
		    	String AD_user_Name=Env.getContext(Env.getCtx(), "#AD_User_Name");
		    	Timestamp DateTrx1 = (Timestamp)settlementDateField.getValue();
		      	//mJournalBatch.setDescription(DateTrx1+"/"+AD_user_Name);
				
		      	boolean isSaveSO=mJournalBatch.save();
				if(!isSaveSO)
				{
					isSave = false;
					info = info+" Journal Batch not saved.";	
				}
				else
				{
					mJournalBatch_ID=mJournalBatch.get_ID();
					mJournalBatchDocNo=mJournalBatch.getDocumentNo();
					info="<br> GL Journal Document No : "+mJournalBatchDocNo;
					cash.setDescription("Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
		    				+ ".GL Journal DocumentNo: " +mJournalBatchDocNo);
					if(!cash.save())
					{
						isSave = false;
						info = info+" Advance Cash Journal Is Not Updated.";
					}
				}
				
				
				if(mJournalBatch_ID!=0)
				{
					mJournal=new MJournal(mJournalBatch);
			      	mJournal.setPostingType("A");
			      	mJournal.setGL_Category_ID(getGLCategoryID());//Standard
					mJournal.setDateAcct(DateTrx);
					mJournal.setDateDoc(DateTrx);
					mJournal.setAD_Org_ID(cash.getAD_Org_ID());
					mJournal.setC_DocType_ID(getDocTypeID());//GL Journal
					mJournal.setC_Period_ID(C_Period_ID);
					mJournal.setC_Currency_ID(322);//BDT
					mJournal.setGL_JournalBatch_ID(mJournalBatch_ID);
					mJournal.setC_AcctSchema_ID(getAcctSchemaID());
					mJournal.setC_ConversionType_ID(114);
					String descriptn="";
					//descriptn= (String)description.getValue();
					//mJournal.setDescription(cash.getStatementDate()+"/"+descriptn);
					
					if(desField.getValue() != "")
						mJournal.setDescription(cash.getStatementDate()+"/" + "Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
			    				+ ".Cash Journal DocumentNo: " +cash.getName() + " " +"\n" + desField.getValue() );
			    	else
			    		mJournal.setDescription(cash.getStatementDate()+"/"+ "Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
			    				+ ".Cash Journal DocumentNo: " +cash.getName());
					
			      	boolean isSavemJournal=mJournal.save();
					if(!isSavemJournal)
					{
						isSave = false;
						info = info+" Journal not saved.";		
						
					}
					else
					{
						GL_Journal_ID=mJournal.get_ID();
						GL_JournalBatchDocNo=mJournal.getDocumentNo();
						//info=info+"<br> Journal Document No : "+GL_JournalBatchDocNo;
						purchaseAmt = order.getGrandTotal();
						empAdv = cash.getEndingBalance();
						
					}
				}
				if(purchaseAmt.compareTo(Env.ZERO) == 1 && isSave)
				{
					int c_charge_id = getChargeID();
					if(c_charge_id == 0)
					{
						FDialog.error(m_WindowNo, form, "Error","No Charge Found Named Employee Advance for Purchase Charge.");
						isSave = false;
					}
					
					int ch_expense_Acct = getEmpAdvID(c_charge_id);
					if(ch_expense_Acct == 0)
					{
						FDialog.error(m_WindowNo, form, "Error","No Expense Account Found For Employee Advance for Purchase Charge.");
						isSave = false;
					}
					combination_ID = getCombinationID(cash.getAD_Org_ID(),ch_expense_Acct,order.getC_BPartner_ID());
					if(combination_ID <= 0 && isSave){
						MAccount mAccount=null;
						mAccount=new MAccount(Env.getCtx(), 0, get_TrxName());
						mAccount.setAccount_ID(ch_expense_Acct);
						mAccount.setAD_Org_ID(cash.getAD_Org_ID());
						mAccount.setC_AcctSchema_ID(getAcctSchemaID());
						mAccount.setC_BPartner_ID(order.getC_BPartner_ID());
						Boolean mAccountSave=mAccount.save();
						
						if(!mAccountSave)
						{
							isSave = false;
							info = info+" Combination Not Saved For Employee Advance for Purchase Charge.";
						}
						else
						{
							combination_ID=mAccount.get_ID();						
						}
					}
					
					BigDecimal glAmt = Env.ZERO;
					if(purchaseAmt.abs().compareTo(empAdv.abs()) == -1 && isSave)
					{
						glAmt = purchaseAmt.abs();
					}
					else if(purchaseAmt.abs().compareTo(empAdv.abs()) == 1 && isSave)
					{
						glAmt = empAdv.abs();
					}
					else
					{
						glAmt = empAdv.abs();
					}
					
					if(combination_ID!=0 && isSave)
					{
						//====Debit Entry===
					 	mJournalLine=new MJournalLine(mJournal);
						mJournalLine.setGL_Journal_ID(GL_Journal_ID);
						mJournalLine.setC_Currency_ID(322);
						mJournalLine.setC_ConversionType_ID(114);
						mJournalLine.setLine(10);
						mJournalLine.setAD_Org_ID(order.getAD_Org_ID());
						mJournalLine.setC_ValidCombination_ID(combination_ID);
						mJournalLine.setDescription("Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
								+ ".Cash Journal DocumentNo: " +cash.getName());
						mJournalLine.setAmtSourceCr((glAmt.abs()).divide(Env.ONE, 0, BigDecimal.ROUND_DOWN));
						
						
						
						mJournalLine.setAmtAcctCr((glAmt.abs()).divide(Env.ONE, 0, BigDecimal.ROUND_DOWN));
						
						boolean isSavemJournalline=mJournalLine.save();
						if(!isSavemJournalline)
						{
							isSave = false;
							info = info+" Journal line not saved for";
						}
						
						if(isSave == true)
						{
							int purchaseTransitID = getPurchaseTransitID();
							if(purchaseTransitID == 0)
							{
								FDialog.error(m_WindowNo, form, "Error","Please Make Advance Purchase In Transit Account.");
								return;
							}
							combination_ID = 0;
							combination_ID = getCombinationID(cash.getAD_Org_ID(),purchaseTransitID,order.getC_BPartner_ID());
							if(combination_ID <= 0)
							{
								MAccount mAccount=null;
								mAccount=new MAccount(Env.getCtx(), 0, get_TrxName());
								mAccount.setAccount_ID(purchaseTransitID);
								mAccount.setAD_Org_ID(cash.getAD_Org_ID());
								mAccount.setC_AcctSchema_ID(getAcctSchemaID());
								mAccount.setC_BPartner_ID(order.getC_BPartner_ID());
								Boolean mAccountSave=mAccount.save();
								
								if(!mAccountSave)
								{
									isSave = false;
									info = info+" Combination not saved for Employee Advance (Payment).";
								}
								else
								{
									combination_ID=mAccount.get_ID();						
								}
							}
							
							
							
							mJournalLine=new MJournalLine(mJournal);
							mJournalLine.setGL_Journal_ID(GL_Journal_ID);
							mJournalLine.setC_Currency_ID(322);
							mJournalLine.setC_ConversionType_ID(114);
							mJournalLine.setLine(20);
							mJournalLine.setAD_Org_ID(order.getAD_Org_ID());
							mJournalLine.setC_ValidCombination_ID(combination_ID);
							mJournalLine.setDescription("Advance Transfer To Cash");
							//mJournalLine.setAmtSourceCr(empAdv);
							//mJournalLine.setAmtAcctCr(empAdv);
							mJournalLine.setAmtSourceDr(glAmt.divide(Env.ONE, 0, BigDecimal.ROUND_DOWN));
							mJournalLine.setAmtAcctDr(glAmt.divide(Env.ONE, 0, BigDecimal.ROUND_DOWN));
							
							isSavemJournalline=mJournalLine.save();
							if(!isSavemJournalline)
							{
								isSave = false;
								info = info+" Journal line not saved for (Payment).";
							}
							
							BigDecimal leftAmt = (empAdv.abs()).subtract(purchaseAmt);
							if(isSave == true && leftAmt.compareTo(Env.ZERO) == 1)
							{
								makePaymentNew(cash,((empAdv.abs()).divide(Env.ONE, 0, BigDecimal.ROUND_DOWN)).subtract(purchaseAmt.divide(Env.ONE, 0, BigDecimal.ROUND_DOWN)));
								
								if(isSave == true)
								{
									info = info+"\n" +"Created Cash Journal ID "+ cashPayment_str ;
								}
								/*
								getCashBook(cash.getAD_Org_ID());
								int CashBookAssetID = getCashBookAssetID();
								if(CashBookAssetID <= 0)
								{
									FDialog.error(m_WindowNo, this, "Error","Please Select Cash Book Asset Account.");
									return;
								}
								
								combination_ID = 0;
								combination_ID = getCombinationID(cash.getAD_Org_ID(),1000022,order.getC_BPartner_ID());
								if(combination_ID <= 0)
								{
									MAccount mAccount=null;
									mAccount=new MAccount(Env.getCtx(), 0, trx.getTrxName());
									mAccount.setAccount_ID(1000022);
									mAccount.setAD_Org_ID(cash.getAD_Org_ID());
									mAccount.setC_AcctSchema_ID(1000000);
									mAccount.setC_BPartner_ID(order.getC_BPartner_ID());
									Boolean mAccountSave=mAccount.save();
									
									if(!mAccountSave)
									{
										isSave = false;
										info = info+" Combination not saved for Cashbook.";
									}
									else
									{
										combination_ID=mAccount.get_ID();						
									}
								}
								
								if(combination_ID!=0)
								{
								 	mJournalLine=new MJournalLine(mJournal);
									mJournalLine.setGL_Journal_ID(GL_Journal_ID);
									mJournalLine.setC_Currency_ID(322);
									mJournalLine.setC_ConversionType_ID(114);
									mJournalLine.setLine(10);
									mJournalLine.setAD_Org_ID(order.getAD_Org_ID());
									mJournalLine.setC_ValidCombination_ID(combination_ID);
									mJournalLine.setDescription("Cash Return againest Purcase DocumentNo: " +order.getDocumentNo());
									mJournalLine.setAmtSourceDr(empAdv.subtract(purchaseAmt));
									mJournalLine.setAmtAcctDr(empAdv.subtract(purchaseAmt));
									
									isSavemJournalline=mJournalLine.save();
									if(!isSavemJournalline)
									{
										isSave = false;
										info = info+" Journal line not saved for (Payment).";
									}
								}
								*/
								
							}
							
							
							
						}
						
						
						
					}
					if(isSave == true)
					{
						if(isSave == true){
							boolean isOkisSave = mJournalBatch.processIt(mJournalBatch.DOCACTION_Complete);
							if(!isOkisSave){
								info=info+"\n<font color=red size=3>Error : mJournalBatch :"+mJournalBatch.getDocumentNo()+ " Not Completed.\n"+"" +
										"The reason May be:"+Msg.translate(Env.getCtx(),mJournalBatch.getProcessMsg());
								//info = info + "GL Journal Is Not Completed.";
								isSave = false;
							}
							else{
								mJournalBatch.setDocStatus(mJournalBatch.DOCACTION_Complete);
								if(!mJournalBatch.save())
								{
									info=info+"\n<font color=red size=3>Error : mJournalBatch :"+mJournalBatch.getDocumentNo()+ " Not Completed.\n"+"" +
											"The reason May be:"+Msg.translate(Env.getCtx(),mJournalBatch.getProcessMsg());
									//info = info + "GL Journal Is Not Completed.";
									isSave = false;
								}
								else
								{
									cash.setDescription(cash.getDescription() + "|GL Journal Created.");
									isSave = cash.save();
									
								}
							}
						}
						else{
							info=info+"\n<font color=red size=3>Error : mJournalBatch :"+mJournalBatch.getDocumentNo()+ " Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(Env.getCtx(),mJournalBatch.getProcessMsg());
							//info = info + "GL Journal Is Not Completed.";
							isSave = false;
						}		
						
						
						
					}
				}
				else
				{
					isSave = false;
					info = info+" Purchase Amount Should Be Greater Than Zero.";
				}
				
				if(isSave == true)
				{
					try {
						trx.commit();
						//info = info +" GL Journal Document No: "+ GL_JournalBatchDocNo + "";
						FDialog.info(m_WindowNo, form, info);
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
						FDialog.info(m_WindowNo, form, "trx Rollback Excep."+" Date Not Save. "+info);
						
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
		//FDialog.info(m_WindowNo, this, "info", info);
		
		} 
		finally 
		{
			if (trx != null)
				trx.close();		
			//FDialog.info(m_WindowNo, this, info);
			
		}
		
		
	}
	
	int cashPayment_str=0;
	private void makePaymentNew(MCash cash_old,BigDecimal returnAmt)
	{
		boolean IsReceipt=false;
		//String paymentDocNo_str="";
		Timestamp DateTrx = (Timestamp) settlementDateField.getValue();
		//getCashBook();
		MCash cashOld=new MCash(Env.getCtx(), C_Cash_ID, get_TrxName());

		Long beginTime = (new java.util.Date()).getTime();
		
		int C_Charge_ID = getChargeID();
		if(C_Charge_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","No Charge Found Named  Employee Advance for Purchase.");
			isSave=false;
		}
		
		int C_Activity_ID = 0;
		C_Activity_ID = getActivityID();
		
		if(isSave)
		{
			MCash cash = new MCash(Env.getCtx(), 0, get_TrxName());
			getCashBook(cash_old.getAD_Org_ID());
			cash.setAD_Org_ID(cash_old.getAD_Org_ID());
			cash.setName(beginTime.toString());
			cash.setDateAcct(DateTrx);
			cash.setStatementDate(DateTrx);
			cash.setC_CashBook_ID(C_CashBook_ID);
			cash.set_ValueOfColumn("C_BPartner_ID", cashOld.get_ValueAsInt("C_BPartner_ID")); //cash.setC_BPartner_ID(cashOld.getC_BPartner_ID());
			cash.setBeginningBalance(Env.ZERO);
			cash.setEndingBalance(Env.ZERO);
			if(!isSelectionSelected(CReturn))
			{
				
				MOrder order = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
				if(desField.getValue() != "")
					cash.setDescription("Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
							+ ".Cash Journal DocumentNo: " +cashOld.getName() + " " +"\n" + desField.getValue());
				else
					cash.setDescription("Purcase DocumentNo: " +order.getDocumentNo() + "\n" 
							+ ".Cash Journal DocumentNo: " +cashOld.getName());
			}
			else
			{
				if(desField.getValue() != "")
					cash.setDescription("Return Cash Document." + "\n" 
							+ "Cash Journal DocumentNo: " +cashOld.getName() + " " +"\n" + desField.getValue());	
				else
					cash.setDescription("Return Cash Document." + "\n" 
							+ "Cash Journal DocumentNo: " +cashOld.getName());
			}
			
			//cash.setDocStatus("DR");
			IsReceipt = cash.save();
			if(IsReceipt == false)
			{
				isSave=false;
				info = info + " Cash Journal Not Saved.";
				return;
			}else
			{
				MCashLineExt cashline = new MCashLineExt(cash);
				cashline.setCashType("C");
				cashline.setC_Currency_ID(322); //BDT
				cashline.setC_Charge_ID(C_Charge_ID);
				if(C_Activity_ID > 0)
					cashline.setC_Activity_ID(C_Activity_ID);
				
				cashline.setLine(10);
				cashline.setAmount(returnAmt);
				cashline.setDescription("Return Cash.");
				if(desField.getValue() != "")
					cashline.setDescription(cashline.getDescription() + " "+ desField.getValue());
				
				IsReceipt = cashline.save();
				if(IsReceipt == false)
				{
					isSave=false;
					info = info+"<br><font color=red>Error: Payment Not Saved.Please try again.</font>";
				}
				else
				{
					cash.setDocAction(cash.DOCACTION_Complete);
					IsReceipt=cash.processIt(cash.DOCACTION_Complete);
					cashPayment_str = cash.get_ID();
					int cashLineID = cashline.get_ID();
					if(IsReceipt == false)
					{
						isSave=false;
					}
					else
					{
						if(isSelectionSelected(CReturn))
						{
							int c_cashline_id = getCashLineID(cash_old.getC_Cash_ID());
							MCashLineExt cashL = new MCashLineExt(Env.getCtx(), c_cashline_id, get_TrxName());
							cashL.setRef_CashLine_ID(cashLineID);
							isSave = cashL.save();
						}
					}
				
				}
			}
		}
		return;
		
	}
	
	
	
	private int getCashLineID(int C_Chash_ID)
	{
		
		
		StringBuffer sql = new StringBuffer("");
		int CashLineID = 0; 
		sql = new StringBuffer("");
		
		sql.append(" select C_CashLine_ID from C_CashLine where c_cash_ID = '"+C_Chash_ID+"'"
				+ " and amount < 0 "
				+ " ");
		
		//sql.append("select c_elementvalue_id from c_elementvalue where name like 'Employee Advance for Purchase'");
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				CashLineID = rs.getInt(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return CashLineID; 
	}
	
	
	
	
	private int getEmpAdvID(int C_Charge_ID)
	{
		
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int ch_expense_Acct = 0; 
		sql = new StringBuffer("");
		
		sql.append(" select account_id  from"
				+ "  C_Charge_Acct  aact"
				+ "  join c_validcombination as combination on (combination.c_validcombination_id = aact.ch_expense_Acct) "
				+ "  where C_Charge_ID = '"+C_Charge_ID+"'");
		
		//sql.append("select c_elementvalue_id from c_elementvalue where name like 'Employee Advance for Purchase'");
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				ch_expense_Acct=rs.getInt(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return ch_expense_Acct; 
	}
	
	private int getPurchaseTransitID()
	{

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int purchaseTransitID = 0; 
		sql = new StringBuffer("");
		sql.append("select c_elementvalue_id from c_elementvalue where name like 'Advance Purchase in Transit'");
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				purchaseTransitID=rs.getInt(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return purchaseTransitID; 
	
		
	}
	
	private int getCashBookAssetID()
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int CashBookAssetID = 0; 
		sql = new StringBuffer("");
		sql.append("select cb_asset_acct from C_CashBook_Acct where  C_CashBook_ID= " +C_CashBook_ID);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				CashBookAssetID=rs.getInt(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return CashBookAssetID; 
	}
	
	private int getCombinationID(int orgID,int account_ID,int farmer_ID)
	{

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		int C_ValidCombination_ID=0;
		sql.append("SELECT C_ValidCombination_ID from C_ValidCombination "
				+ " Where ad_client_id="+AD_Client_ID
				+ " and AD_org_ID="+orgID
				+ " and account_ID="+account_ID
				+ " and C_BPartner_ID="+farmer_ID
				);

		System.out.println("C_ValidCombination sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("C_ValidCombination=" + sql.toString());
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					C_ValidCombination_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return C_ValidCombination_ID;
	}
	
	private void cmd_save() throws Exception 
	{
		info = "";
		String paymentDocNo_str = "";
		BigDecimal reverseAmt = Env.ZERO;
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WKFGAdvanceSettlement"), true);	      	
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
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
	    	if (trx.isActive()) 
			{
	    		MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());
	    		MOrder order = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
	    		reverseAmt = pay.getPayAmt();
	    		boolean isProcessed=false;
	    		isProcessed = pay.reverseCorrectIt();
	    		if(isProcessed)
	    		{
	    			pay.setDocStatus(pay.DOCSTATUS_Reversed);
	    			pay.setDocAction(pay.DOCACTION_None);
	    			pay.setDescription(pay.getDescription() + "\n" +"Reversed Advance Payment For Purchase Order : "+ order.getDocumentNo() );
	    			isSave = pay.save();
	    			if(isSave)
	    			{
	    				boolean IsReceipt=false;
	    				Timestamp DateAcct = (Timestamp) settlementDateField.getValue();
	    				MPayment payNew=new MPayment(Env.getCtx(), 0, get_TrxName());
	    				payNew.setAD_Org_ID(pay.getAD_Org_ID());	
	    				payNew.setIsReceipt(IsReceipt);
	    				payNew.setC_BPartner_ID(C_BPartner_ID);
	    				payNew.setDocStatus(pay.DOCSTATUS_Drafted);
	    				payNew.setDocAction(pay.DOCACTION_Complete);
	    				payNew.setDateAcct(DateAcct);
	    				payNew.setDateTrx(DateAcct);
	    				payNew.setC_BankAccount_ID(pay.getC_BankAccount_ID());
	    				payNew.setAD_OrgTrx_ID(pay.getAD_Org_ID()); 
	    				payNew.setDescription("New Payment Created For Purchase Order " + order.getDocumentNo() );
	    				payNew.setC_Currency_ID(322); //BDT
	    				payNew.setPayAmt(order.getGrandTotal());
	    				payNew.setC_Order_ID(C_Order_ID);
	    				isSave = payNew.save();
	    				paymentDocNo_str=payNew.getDocumentNo();
	    				New_C_Payment_ID = payNew.get_ID();
	    				if(isSave)
	    				{
	    					isProcessed=payNew.processIt(payNew.DOCACTION_Complete);
	    					if(isProcessed && isSave)
							{
	    						payNew.setDocStatus("CO");
	    						isSave = payNew.save();
	    						if(isSave)
	    						{
	    							makePayment();
	    						}
	    						
							}
	    					else
	    					{
	    						isSave = false;
	    					}
	    				}
	    			}
	    		}
	    		else
	    		{
	    			isSave = false;
	    		}
	    		if(isSave)
	    		{
	    			try {
						trx.commit();
						info = info +" New Payment Document No: "+ paymentDocNo_str + "\n Cash In Journal Name: " 
						+cashDocNo_str+ "\n Cash Out Journal Name: " + newCashDocNo_str;
    					FDialog.info(m_WindowNo, form, info);
    					SessionManager.getAppDesktop().closeActiveWindow();
    					
					} 
					catch (Exception e3) 
	    			{
						try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
						info = e3+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
						FDialog.info(m_WindowNo, form, "trx Rollback Excep."+" Date Not Save. "+info);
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
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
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
	
	
	private int findPeriod(Timestamp datetrx)
	{

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		int period_ID=0;
		datetrx.setHours(0);
		datetrx.setMinutes(0);
		datetrx.setSeconds(0);
		datetrx.setNanos(0);
		
		sql.append("SELECT C_Period_ID from C_Period  WHERE '"+datetrx+"' between startdate and enddate "
				+ " and ad_client_id="+AD_Client_ID
				);
		

		System.out.println("findmJournalBatch sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("findmJournalBatchSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					period_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return period_ID;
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
	
	String cashDocNo_str="";
	String newCashDocNo_str="";
	private void makePayment()
	{
		boolean IsReceipt=false;
		Timestamp DateTrx = (Timestamp) settlementDateField.getValue();
		MPayment pay=new MPayment(Env.getCtx(), C_Payment_ID, get_TrxName());
		MOrder order = new MOrder(Env.getCtx(), C_Order_ID, get_TrxName());
		MPayment payNew = new MPayment(Env.getCtx(),New_C_Payment_ID, get_TrxName());
		
		Long beginTime = (new java.util.Date()).getTime();
		
		getCashBook(pay.getAD_Org_ID());
		
		MCash cash = new MCash(Env.getCtx(), 0, get_TrxName());
		cash.setAD_Org_ID(pay.getAD_Org_ID());
		cash.setName(beginTime.toString());
		cash.setDescription("Document Created For PO : " + order.getDocumentNo());
		cash.setDateAcct(DateTrx);
		cash.setStatementDate(DateTrx);
		cash.setC_CashBook_ID(C_CashBook_ID);
		cash.setBeginningBalance(Env.ZERO);
		cash.setEndingBalance(Env.ZERO);
		//cash.setDocStatus("DR");
		IsReceipt = cash.save();
		if(IsReceipt == false)
		{
			isSave=false;
			info = info + " Cash Journal Not Saved.";
			return;
		}else
		{
			cashDocNo_str = cash.getName();
			
			MCashLine cashline = new MCashLine(cash);
			cashline.setCashType("T");
			cashline.setC_Currency_ID(322); //BDT
			cashline.setLine(10);
			//cashline.setAmount((new BigDecimal(paymentValue.getValue())).negate());
			cashline.setAmount(pay.getPayAmt());
			cashline.setC_BankAccount_ID(pay.getC_BankAccount_ID());
			cashline.setDescription("Cash Return For payment :" +pay.getDocumentNo());
			IsReceipt = cashline.save();
			if(IsReceipt == false)
			{
				isSave=false;
				info = info+"<br><font color=red>Error: Payment Line Not Saved.Please try again.</font>";
			}
			else
			{
				beginTime = (new java.util.Date()).getTime();
				
				MCash cashNew = new MCash(Env.getCtx(), 0, get_TrxName());
				cashNew.setAD_Org_ID(pay.getAD_Org_ID());
				cashNew.setName(beginTime.toString());
				cashNew.setDescription("Document Created For PO : " + order.getDocumentNo());
				cashNew.setDateAcct(DateTrx);
				cashNew.setStatementDate(DateTrx);
				cashNew.setC_CashBook_ID(C_CashBook_ID);
				cashNew.setBeginningBalance(Env.ZERO);
				cashNew.setEndingBalance(Env.ZERO);
				
				IsReceipt = cashNew.save();
				if(IsReceipt == false)
				{
					isSave=false;
					info = info + " Cash Journal Not Saved.";
					return;
				}
				else
				{
					newCashDocNo_str = cashNew.getName();
					cashline = new MCashLine(cashNew);
					cashline.setCashType("T");
					cashline.setC_Currency_ID(322); //BDT
					cashline.setLine(10);
					//cashline.setAmount((new BigDecimal(payNew.getPayAmt())).negate());
					cashline.setAmount(payNew.getPayAmt().negate());
					cashline.setC_BankAccount_ID(payNew.getC_BankAccount_ID());
					cashline.setDescription("Cash Out payment Ref :" +payNew.getDocumentNo());
					IsReceipt = cashline.save();
				
				}
				if(IsReceipt)
				{
					cash.setDocAction(cash.DOCACTION_Complete);
					IsReceipt=cash.processIt(cash.DOCACTION_Complete);
					if(IsReceipt)
					{
						cashNew.setDocAction(cashNew.DOCACTION_Complete);
						IsReceipt=cashNew.processIt(cashNew.DOCACTION_Complete);
					}
					else
					{
						isSave=false;
						info = info+"<br><font color=red>Error: Cash Journal Not completed.Please try again.</font>";
					}
					
					if(!IsReceipt)
					{
						isSave=false;
						info = info+"<br><font color=red>Error: Cash Journal Not completed.Please try again.</font>";
					}
					
				}
				else
				{
					isSave=false;
					info = info+"<br><font color=red>Error: Payment Line Not Saved.Please try again.</font>";
				}
				
			}
		}
		return;
		
	}
	
	int C_CashBook_ID=0;
	private void getCashBook( int AD_Org_ID)
	{	
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		C_CashBook_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( "SELECT C_CashBook_ID from C_CashBook where isactive = 'Y' and AD_Org_ID=" +AD_Org_ID+ 
					" and ad_client_id = " + AD_Client_ID );

		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					C_CashBook_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
	}
	
	private int getChargeID()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int empCharge_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( "select c_charge_id from c_charge where name like 'Employee Advance for Purchase'"
					+ " and ad_client_id = " + AD_Client_ID );
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					empCharge_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return empCharge_ID;
		
	}
	
	
	private int getGLCategoryID()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int gLCategory_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( " select GL_Category_ID from GL_Category where name like 'Standard' "
					+ " and ad_client_id = " + AD_Client_ID );
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					gLCategory_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return gLCategory_ID;
		
	}
	
	
	private int getAcctSchemaID()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int acctSchema_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( " SELECT C_AcctSchema_ID from C_AcctSchema Where "
					+ " ad_client_id = " + AD_Client_ID);
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					acctSchema_ID = rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return acctSchema_ID;
		
	}
	
	
	private int getDocTypeID()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int docType_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( "select C_DocType_ID from C_DocType where name like 'GL Journal' "
					+ " and AD_Client_ID = " +AD_Client_ID );
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					docType_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return docType_ID;
		
	}
	
	private BigDecimal getJournalAmt(String po_no)
	{
		BigDecimal JournalAmt = Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( " select sum(COALESCE(totaldr,0.0)) from GL_JournalBatch "
					+" where description like '%"+po_no+"%' "
					+" and description like  '%Purcase DocumentNo: %' "
					+" and docstatus = 'CO'");
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					JournalAmt=rs.getBigDecimal(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return JournalAmt;
		
	}
	
	
	private int getActivityID()
	{
		int Activity_ID = 0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( "select C_Activity_ID from C_Activity where name like 'Others'"
					+" AND AD_Client_ID =  " + AD_Client_ID);
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					Activity_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return Activity_ID;
		
	}
	
	
	
	int m_PO_Window_ID=-1;
	int	m_SO_Window_ID = -1;
	protected int getAD_Window_ID (String tableName, boolean isSOTrx)
	{
		m_SO_Window_ID=0;
		m_PO_Window_ID=0;
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		if (m_SO_Window_ID > 0)
			return m_SO_Window_ID;
		//
		String sql = "SELECT AD_Window_ID, PO_Window_ID FROM AD_Table WHERE TableName=?";
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setString(1, tableName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				m_SO_Window_ID = rs.getInt(1);
				m_PO_Window_ID = rs.getInt(2);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		try
		{
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		}
		catch (Exception e)
		{
			pstmt = null;
		}
		//
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		return m_SO_Window_ID;
	}	//	getAD_Window_ID

}

