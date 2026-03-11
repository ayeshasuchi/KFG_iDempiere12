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
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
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
import org.sysnova.webui.window.FDialog1;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBankAccount;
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
import org.sysnova.model.MCashLineExt;
import org.sysnova.model.MPaymentExt;
import org.sysnova.model.X_LT_Analysis;
import org.sysnova.model.X_T_MPF_Registration;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Language;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.TreasuryPayment;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


public class WMaizePaymentForm extends TreasuryPayment implements IFormController, EventListener<Event> , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}


	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WMaizePaymentForm.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WTreasuryPayment";
		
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
	
	private Label aitLabel = new Label("AIT");
	private Checkbox aitField = new Checkbox();
	
	private Label vatLabel = new Label("VAT");
	private Checkbox vatField = new Checkbox();
	
	private Label bankAccLabel = new Label("Bank Account");
	private Listbox bankAccField = new Listbox();
	
	private Label cashBookLabel = new Label("Cash Book");
	private Listbox cashBookField = new Listbox();
	
	private Label isCashLabel = new Label("Cash Payment");
	private Checkbox isCashField = new Checkbox();
	
	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	
	private Label chargeLabel = new Label("Charge");
	private Listbox chargeField = new Listbox();
	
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

	private Label invLabel = new Label("Invoice");
	private WSearchEditor invField = null;
	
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
	DecimalFormat df = new DecimalFormat();
	
	HashMap hm=new HashMap();
	
	/////////////////////////////////////////////////////////////
	
	public WMaizePaymentForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
			 dynParameter();

			 int StatusID =getStatusID();
			

			 createMainPanel();
			 createSelectionPanel();
			 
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
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	/*protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}*/	//	init
	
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
		MLookup orgL = MLookupFactory.get(Env.getCtx(),m_WindowNo, 2163, 0,
				Env.getLanguage(Env.getCtx()),"AD_Org_ID", 0,
				false," AD_Org_ID=(Select parent_org("+AD_Org_ID+")) or AD_Org_ID = "+AD_Org_ID);
				//.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		
		
		
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID_inv = 3484;        //  C_BPartner.C_BPartner_ID
		MLookup lookupInv = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID_inv, DisplayType.Search);
		invField = new WSearchEditor("C_Invoice_ID", true, false, true, lookupInv);
		invField.addValueChangeListener(this);
					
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
		row1.appendCellChild(isCashLabel,2);
		row1.appendCellChild(isCashField,1);
		isCashField.setChecked(true);
		isCashField.addActionListener(this);

		/*row1.appendCellChild(aitLabel,1);
		aitField.setSelected(false);
		aitField.setEnabled(true);
		aitField.addActionListener(this);		
		row1.appendCellChild(aitField,1);
		
		row1.appendCellChild(vatLabel,1);
		vatField.setSelected(false);
		vatField.setEnabled(true);
		vatField.addActionListener(this);		
		row1.appendCellChild(vatField,1);
		row1.setSpans("1,1,1,1,1,1,1,3");*/

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),4);
		orgField.setValue(AD_Org_ID);		
		
		row1.appendCellChild(cashBookLabel,1);
		cashBookField.setRows(1);
		cashBookField.setMold("select");
		cashBookField.removeAllItems();
		KeyNamePair[] cashBookFieldKeyNamePair = getCashBook(AD_Org_ID);
		
		for (int i = 0; i < cashBookFieldKeyNamePair.length; i++)
		{
			cashBookField.appendItem(cashBookFieldKeyNamePair[i].getName(), cashBookFieldKeyNamePair[i]);
			
		}
		row1.appendCellChild(cashBookField,4);
		cashBookField.addActionListener(this);
		cashBookField.setStyle("width:98%");
		cashBookField.setEnabled(true);
		cashBookField.setEnabled(isCashField.isChecked());
		
		
		row1.appendCellChild(trxDateLabel,1);
		row1.appendCellChild(trxDateField.getComponent(),2);
		
		row1 = rows.newRow();


		row1.appendCellChild(bankAccLabel,1);
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
		
		for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
		{
			bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
		}
		row1.appendCellChild(bankAccField,4);
		bankAccField.addActionListener(this);
		bankAccField.setWidth("98%");
		bankAccField.setEnabled(!isCashField.isChecked());

		//row1.setSpans("1,3,1,1,1,3");

		/*row1.appendCellChild(activityLabel,1);
		activityField.setRows(1);
		activityField.setMold("select");
		KeyNamePair[] activityFieldKeyNamePair = getActivity();
		
		for (int i = 0; i < activityFieldKeyNamePair.length; i++)
		{
			activityField.appendItem(activityFieldKeyNamePair[i].getName(), activityFieldKeyNamePair[i]);
		}
		
		activityField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(activityField,2);
		//row1.setSpans("1,3");
		activityField.setStyle("width:100px");
		
		row1.appendCellChild(bpartnerLabel,1);
		row1.appendCellChild(bpartnerField.getComponent(),2);*/

		row1.appendCellChild(checkNoLabel,1);
		row1.appendCellChild(checkNoField,3);
		checkNoField.setWidth("98%");
		checkNoField.setEnabled(!isCashField.isChecked());

		
		/*row1.appendCellChild(chargeLabel,1);
		chargeField.setRows(1);
		chargeField.setMold("select");
		KeyNamePair[] chargeFieldKeyNamePair = getCharge();
		
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}
		
		chargeField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(chargeField,2);
		

		chargeField.setEnabled(false);
		chargeField.setStyle("width:130px");
		
		row1 = rows.newRow();
		row1.appendCellChild(payAmtLabel,1);
		row1.appendCellChild(payAmtField.getComponent(),2);
		row1.setSpans("1,3,1,1,1,3");
		payAmtField.setValue(Env.ZERO);
		payAmtField.setReadWrite(false);
		
		row1.appendCellChild(invLabel,1);
		row1.appendCellChild(invField.getComponent(),2);*/
		
		row1.appendCellChild(payToLabel,1);
		row1.appendCellChild(payToField,4);
		payToField.setWidth("98%");
		payToField.setEnabled(!isCashField.isChecked());

		//payToField.setReadonly(true);
		
		/*row1.appendCellChild(actualPayAmtLabel,1);
		row1.appendCellChild(actualPayAmtField.getComponent(),2);
		actualPayAmtField.addValueChangeListener(this);*/
		
		
		//row1.setSpans("1,3");

		row1.appendCellChild(accPayLabel,1);
		row1.appendCellChild(accPayField,1);
		accPayField.setSelected(false);
		accPayField.setEnabled(!isCashField.isChecked());

		/*
		row1 = rows.newRow();
		
		row1.appendCellChild(billNoLabel,1);
		row1.appendCellChild(billNoField,2);
		billNoField.setWidth("98%");
		
		row1.appendCellChild(moneyReceiptLabel,1);
		row1.appendCellChild(moneyReceiptField,2);
		moneyReceiptField.setWidth("98%");
		
		row1.appendCellChild(bdepositNoLabel,1);
		row1.appendCellChild(bdepositNoField,2);
		bdepositNoField.setWidth("98%");
		
		row1.appendCellChild(depositDateLabel,1);
		row1.appendCellChild(depositDateField.getComponent(),2);
		*/
		
		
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
		row1.appendCellChild(descField,4);
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	int C_CashBook_ID=0;
	private KeyNamePair[] getCashBook( int AD_Org_ID)
	{	
		
		String sql =  "SELECT C_CashBook_ID,Name from C_CashBook where isactive = 'Y' and AD_Org_ID=" +AD_Org_ID;

		return DB.getKeyNamePairs(sql,true);
		
	}
	
	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;
	
	
	private KeyNamePair[] getBankAcc()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_BankAccount_ID,(select b.name from C_Bank b where (b.C_Bank_ID=ba.C_Bank_ID) )||'-'||accountno as bankAcc from C_BankAccount ba "
				//+" join C_Bank b on (b.C_Bank_ID=ba.C_Bank_ID) "
				+ " WHERE ba.ad_client_id="+AD_Client_ID+" and ba.AD_Org_ID="+AD_Org_ID
				+ " ORDER BY bankAcc ";

		//return DB.getKeyNamePairs(sql,true);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
				sql, "C_BankAccount", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}
	
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		form.getChildren().clear();

		m_selectionList.clear();

		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Payment");
		grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);
				
		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:54%; width:99%;left:0%;position:absolute; overflow:auto");
		form.appendChild(grptotalPanel);
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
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
		summaryListPanel.setStyle("height:96%; width:100%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Business Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("PO No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Token No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Invoice No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Invoice Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);

		t=new Label("Invoice Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Unallocated Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Tax Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);	
		
		t=new Label("Paid Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Writeoff Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);

	}
	private void addInvoiceLine (int C_Invoice_ID)
	{
		productColRow =productRows.newRow();
		
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		Vector line=new Vector();
		
		MInvoice inv=new MInvoice(Env.getCtx(),C_Invoice_ID,null);
		MOrder po=new MOrder(Env.getCtx(),inv.getC_Order_ID(),null);
		
		MBPartner bp=new MBPartner(Env.getCtx(),inv.getC_BPartner_ID(),null);

		String aa="";
		
        aa=String.valueOf(bp.getValue()+"-"+bp.getName());
        productColRow.appendCellChild(new Label(aa),1);
        
        aa=String.valueOf(po.getDocumentNo());
        productColRow.appendCellChild(new Label(aa),1);
        
        aa=String.valueOf(po.getPOReference());
        productColRow.appendCellChild(new Label(aa),1);
		        
        aa=String.valueOf(inv.getDocumentNo());
        productColRow.appendCellChild(new Label(aa),1);
                
        aa=""+inv.getDateAcct();
        productColRow.appendCellChild(new Label(aa),1);
        
        aa=""+inv.getGrandTotal();
        productColRow.appendCellChild(new Label(aa),1);
        
        BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
        productColRow.appendCellChild(new Label(""+unallocatedAmt),1);
        
        BigDecimal taxAmt  = getTaxAmt(C_Invoice_ID);
        productColRow.appendCellChild(new Label(""+taxAmt),1);
        
		WNumberEditor paidAmt = new WNumberEditor("paidAmt", false, false, true, DisplayType.Quantity, "");
		paidAmt.setReadWrite(true);
		paidAmt.setValue(Env.ZERO);
		paidAmt.addValueChangeListener(this);
		productColRow.appendCellChild(paidAmt.getComponent(),1);
		
		WNumberEditor writeOffAmt = new WNumberEditor("writeOffAmt", false, false, true, DisplayType.Quantity, "");
		writeOffAmt.setReadWrite(true);
		writeOffAmt.setValue(Env.ZERO);
		//writeOffAmt.addValueChangeListener(this);
		productColRow.appendCellChild(writeOffAmt.getComponent(),1);
		
		line.add(C_Invoice_ID);
		line.add(paidAmt);
		line.add(writeOffAmt);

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
	
	private ArrayList getAllInvList()
	{
		ArrayList data1=new ArrayList();
		
		int loginOrg_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		String sql = "  Select distinct inv.C_invoice_ID,dateinvoiced\n" + 
				" \n" + 
				"from 	C_invoice inv\n" + 
				"	join C_Order po on (po.C_Order_ID=inv.C_Order_ID)\n" + 
				"	\n" + 
				"where 	inv.docstatus in ('CO','CL') and inv.isSotrx='N' and inv.isPaid='N'\n" + 
				"	and inv.AD_Org_ID = "+loginOrg_ID+"\n" + 
				"	and po.docstatus='CO' and po.isSotrx='N' \n" + 
				"	and po.description like '%|| OnSpotPo ||%' " +
				" order by dateinvoiced" ;

		
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				MInvoice inv=new MInvoice(Env.getCtx(),rs.getInt(1),null);
				MOrder po=new MOrder(Env.getCtx(),inv.getC_Order_ID(),null);
				int LT_Analysis_ID = getAnalysisID(po.getPOReference());
				X_LT_Analysis analysis= new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID,get_TrxName());
				if(analysis.getAD_Org_ID() == po.getAD_Org_ID())
					data1.add(rs.getInt(1));
				else
					continue;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data1;
	}
	
	/*private ArrayList getAllInvList()
	{
		ArrayList data1=new ArrayList();
		
		int loginOrg_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		String sql = "  Select distinct inv.C_invoice_ID,dateinvoiced\n" + 
				" \n" + 
				"from 	C_invoice inv\n" + 
				"	join C_Order po on (po.C_Order_ID=inv.C_Order_ID)\n" + 
				" 	Join AD_User usr on (usr.AD_User_ID=po.createdby)\n" + 
				"	\n" + 
				"where 	inv.docstatus in ('CO','CL') and inv.isSotrx='N' and inv.isPaid='N'\n" + 
				"	and po.docstatus='CO' and po.isSotrx='N' \n" + 
				//"	and inv.AD_Org_ID = "+loginOrg_ID+"\n" + 
				//"	and po.description like '%|| OnSpotPo ||%' " +
				//=====Added on 04-04-2021 by shusmita 
				" and ( ((Select name from ad_org where ad_org_id="+loginOrg_ID+")='Maize Purchase Center-Sorisha Bari' and usr.name='1322103goutom') \n" + 
				"	or ( inv.AD_Org_ID = "+loginOrg_ID+" and po.description like '%|| OnSpotPo ||%' ))"+
				" order by dateinvoiced" ;

		
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				MInvoice inv=new MInvoice(Env.getCtx(),rs.getInt(1),null);
				MOrder po=new MOrder(Env.getCtx(),inv.getC_Order_ID(),null);
				int LT_Analysis_ID = getAnalysisID(po.getPOReference());
				X_LT_Analysis analysis= new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID,get_TrxName());
				//=====Added by shusmita on 2021-04-07
				MOrg org=new MOrg(Env.getCtx(),loginOrg_ID,null);
				MUser usr = new MUser(Env.getCtx(),po.getCreatedBy(),null);
				if(org.getName().equals("Maize Purchase Center-Sorisha Bari") && usr.getName().equals("1322103goutom")) {
					data1.add(rs.getInt(1));
				
				}
				else {
					if(analysis.getAD_Org_ID() == po.getAD_Org_ID())
						data1.add(rs.getInt(1));
					else
						continue;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data1;
	}*/
	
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
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				ad_org_id=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return ad_org_id;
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
				
		}
		if (source == cashBookField){

			ListItem listItembankAcc = cashBookField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			C_CashBook_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				C_CashBook_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
				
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
		else if (source == chargeField){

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
							
		}
		else if (source == trxOrgField){

			ListItem listItemtrxOrg = trxOrgField.getSelectedItem();
			Object trxOrgFieldvalue =null;
			KeyNamePair trxOrgFieldvalueKeyNamePair = null;
			AD_TrxOrg_ID=0;

			if (listItemtrxOrg != null)
			{
				trxOrgFieldvalueKeyNamePair = (KeyNamePair)listItemtrxOrg.getValue();
				trxOrgFieldvalue= trxOrgFieldvalueKeyNamePair.getKey();
				AD_TrxOrg_ID=Integer.valueOf( trxOrgFieldvalue+"").intValue();
			}
							
		}	

		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			payment_isCheck();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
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
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	
	private void payment_isCheck(){
		try{
						
			if(AD_Org_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				return;
			}
			
			if(!isCashField.isChecked() && C_Bank_Account_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Bank Account.");
				return;
			}
			
			if(isCashField.isChecked() && C_CashBook_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Cashbook.");
				return;
			}

			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return ;
			}
			
			if(!isCashField.isChecked() && (checkNoField.getValue() == null || checkNoField.getValue().equals(""))){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Check No.");
				return;
			}
			
			
			//============Added on 07-08-2017 by Shusmita============
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

			if(AD_Client_ID > 1000000){ //======For kazi Farm 1000000
				if(depositDateField.getValue() == null){
					FDialog.error(m_WindowNo, form, "FillMandatory", "Deposit Date is mandatory for KFIL and KML.");
					return;
				}
				if(AD_Client_ID == 1000001 && C_Activity_ID == 0){
					FDialog.error(m_WindowNo, form, "FillMandatory", "Activity is mandatory for KFIL.");
					return;
				}
			}
			
			boolean is_selected=false;
			
			
			//int bpartnerID=(Integer)bpartnerField.getValue();
			MBPartner billbp=new MBPartner(Env.getCtx(),m_C_BPartner_ID,null);
			
			MBankAccount bc=new MBankAccount(Env.getCtx(),C_Bank_Account_ID,null);
			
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

			for(int i=0;i<invList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{	
					is_selected=true;
					Vector line=(Vector)invList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					WNumberEditor writeAmt=(WNumberEditor)line.get(2);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					BigDecimal writeOffAmt=(BigDecimal)writeAmt.getValue();
					grandTotal=grandTotal.add(payamt);
					totalwrtOff=totalwrtOff.add(writeOffAmt);
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					
					BigDecimal totalPayAmt=payamt.add(writeOffAmt);
					
					BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					
					int invOrg_id=invOrgCheckWithGivenOrg(invID);
					MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
					
					if(invOrg_id <= 0){
						FDialog.error(m_WindowNo, "Invoice Org is not matched with given Org or it's child org.</br> Invoice No : "+inv.getDocumentNo()+"</br> Invoice Org : "+org.getName());
						return;
					}

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					if(writeOffAmt.compareTo(Env.ZERO)<0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					if(writeOffAmt.compareTo(Env.ONE)>0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Write Off amount should be less than one for invoice : "+inv.getDocumentNo());
						return;
					}	
					if(totalPayAmt.compareTo(ununallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Sum of Paid amount and Writeoff amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
					
					/*if(!aitField.isChecked() && !vatField.isChecked() && m_C_BPartner_ID != inv.getC_BPartner_ID() )
					{
						FDialog.error(m_WindowNo, form, "Error", "Entered BP is not matched for invoice : "+inv.getDocumentNo());
						return;
					}*/
					if(C_Activity_ID != 0 && C_Activity_ID != inv.getC_Activity_ID() )
					{
						FDialog.error(m_WindowNo, form, "Error", "Entered Activity is not matched for invoice : "+inv.getDocumentNo());
						return;
					}
					
					givenMovementList_msg=givenMovementList_msg+"" +
				      		"<tr>" +
				      		"<td BGCOLOR='#87AFC7'><font size=-2>"+inv.getDocumentNo()+"</font></td>" +
				      		"<td BGCOLOR='#FFFF00'><font size=-2>"+inv.getGrandTotal()+"</font></td>" +
				      		"<td BGCOLOR='#FFFF00'><font size=-2>"+payamt+"</font></td>" +
				      		"<td BGCOLOR='#FFFF00'><font size=-2>"+writeOffAmt+"</font></td>" +
							"</tr>" ;
				}				
			}
			
			if(!is_selected){
				FDialog.error(m_WindowNo, form, "FillMandatory", "No Line is selected.");
				return;
			}
			
			/*if(grandTotal.compareTo(payAmount)>0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Payment amount can not be less than total Paid amount of all Invoice.");
				return;
			}	*/			
			givenMovementList_msg=givenMovementList_msg+		
			"<tr BGCOLOR='#C0C0C0'><td><font size=1.5>Grand Total : </font></td>" +
			"<td colspan=2 align=right><font size=1.5>"+grandTotal+"</font></td>" +
			"<td align=right><font size=1.5>"+totalwrtOff+"</font></td>" +

			"</tr>";	
			
			givenMovementList_msg=givenMovementList_msg+"</table><table>";
			
			try {
				FDialog.ask(m_WindowNo, form,"", "" +givenMovementList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									if(isCashField.isChecked())
										makeCashPayment(); 
									else
										payment_Save();
									
									/*added by priyanka*/
									//form.getChildren().clear();
									m_selectionList.clear();
									checkNoField.setValue("");
									//createSelectionPanel();
									addInvoice(); 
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
								catch (Exception e) {
								// TODO: handle exception
								}
							}
							else{
								return;
							}
					}
				});
			} 
			catch (Exception e) {
				
			}

//			boolean ask=FDialog.ask(m_WindowNo, form, givenMovementList_msg );
//			if(ask){
//				payment_Save();
//			}
//			else{
//				return;
//			}						
		}
		
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
	}
	
	
	//===================Added on 2021-04-13 by Shusmita for cash payment
	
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
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				return;
			}
			
			if(trxDateField.getValue() == null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return ;
			}	
			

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
			trx = Trx.get(Trx.createTrxName("WMaizePaymentCashJournal"), true);	      	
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
	      		Long beginTime = (new java.util.Date()).getTime();
	      		String desc="Created From Maize Payment Form.|"+descField.getValue();
	      		
	      		Iterator iterator = hm.keySet().iterator(); 
				while( iterator. hasNext() )
				{
					int C_BPartner_ID=(Integer)iterator.next();
					ArrayList invlist=(ArrayList)hm.get(C_BPartner_ID);
					BigDecimal payTotal=(BigDecimal)invlist.get(invlist.size()-1);
					MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
					
					MCash cash = new MCash(Env.getCtx(), 0, get_TrxName());
					cash.setAD_Org_ID(AD_Org_ID);
					cash.setName(beginTime.toString());
					cash.setDateAcct(DateAcct);
					cash.setStatementDate(DateAcct);
					cash.setC_CashBook_ID(C_CashBook_ID);
					cash.set_ValueOfColumn("C_BPartner_ID", C_BPartner_ID); //cash.setC_BPartner_ID(C_BPartner_ID);
					cash.setBeginningBalance(Env.ZERO);
					cash.setEndingBalance(Env.ZERO);
					cash.setDescription(desc);
					IsReceipt = cash.save();
					if(IsReceipt == false)
					{
						isCommit=false;
						info = info + " Cash Journal Not Saved.";					
					}

					if(isCommit !=false){
						int lineNo = 10;
						for (int i=0; i<(invlist.size()-1) && (isCommit==true) ; i++)
						{										
							Vector line=(Vector)invlist.get(i);
							int invID=(Integer)line.get(0);

							WNumberEditor payAmt=(WNumberEditor)line.get(1);
							WNumberEditor writeAmt=(WNumberEditor)line.get(2);
							BigDecimal payamt=(BigDecimal)payAmt.getValue();
							BigDecimal writeOffAmt=(BigDecimal)writeAmt.getValue();

							MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());
							
							MCashLineExt cashline = new MCashLineExt(cash);
							cashline.setCashType("I");
							cashline.setC_Currency_ID(322); //BDT
							cashline.setC_Invoice_ID(invID);
							cashline.setInvoice (inv);
							cashline.setDescription(desc); //====added on 2020-08-23
							if(C_Activity_ID > 0)
								cashline.setC_Activity_ID(C_Activity_ID); 
							else
								cashline.setC_Activity_ID(1000002);
							
							cashline.setLine(lineNo);
							cashline.setAmount(payamt.negate());
							cashline.setDescription("Invoice Document No: " + inv.getDocumentNo());
							cashline.setWriteOffAmt(writeOffAmt.negate());
							IsReceipt = cashline.save();
							if(IsReceipt == false)
							{
								isCommit=false;
								info = info+"<br><font color=red>Error: Payment Not Saved.Please try again.</font>";
							}
							else {
								
								BigDecimal taxAmt = getTaxAmt(inv.getC_Invoice_ID());
								if(taxAmt.compareTo(Env.ZERO) != 0)
								{
									Boolean isCR = CrtCRMemo(inv.getC_Invoice_ID(),taxAmt);
									if(isCR == false)
									{
										isCommit=false;
										info=info+"\n<font color=red size=3>Error : CR Memo Not Saved.\n";
									}
								}
								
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
					}
						
				}

				if(isCommit == true)
				{
					try {
						trx.commit();
						//info = info +" GL Journal Document No: "+ GL_JournalBatchDocNo + "";
						info = info+"\n" +"Created Cash Journal ID "+ cashPayment_str ;
						//dispose();
						FDialog.info(m_WindowNo, form, info);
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
			FDialog.info(m_WindowNo, form, "Cash Journal not saved.Please try Again.");
		}
		finally
		{
			if(trx != null){
				trx.close();
				trx = null;
			}
	   }
	}
	

	int paymentId=0;
	int print_ID=0;
	private void payment_Save()
	{
		try
		{
			if(AD_Org_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Organization.");
				return;
			}
			
			if(C_Bank_Account_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Bank Account.");
				return;
			}
			
			
			
			/*if(!aitField.isChecked() && !vatField.isChecked() && m_C_BPartner_ID == 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Business Partner.");
				return;
			}*/
			
			if(AD_TrxOrg_ID == 0){
				//FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Trx Organization.");
				//return;
			}
			

			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return ;
			}	
			/*BigDecimal payAmount=Env.ZERO;
			if(payAmtField.getValue() !=null){
				payAmount=(BigDecimal)payAmtField.getValue();				
				if( payAmount.compareTo(Env.ZERO) <= 0){
					FDialog.error(m_WindowNo, form, "FillMandatory", "Payment amount must be greater than zero.");
					return;
				}
			}
			else{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Please give valid payment amount.");
				return;
				
			}*/
			
			//============Added on 07-08-2017 by Shusmita============
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

			if(AD_Client_ID > 1000000){ //======For kazi Farm 1000000
				if(depositDateField.getValue() == null){
					FDialog.error(m_WindowNo, form, "FillMandatory", "Deposit Date is mandatory for KFIL and KML.");
					return;
				}
				if(AD_Client_ID == 1000001 && C_Activity_ID == 0){
					FDialog.error(m_WindowNo, form, "FillMandatory", "Activity is mandatory for KFIL.");
					return;
				}
			}
			
			boolean is_selected=false;

			for (int i=0; i<m_selectionList.size() ; i++)
			{
				if (isSelectionSelected(m_selectionList.get(i))){
					
					is_selected=true;
					Vector line=(Vector)invList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					WNumberEditor writeAmt=(WNumberEditor)line.get(2);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					BigDecimal writeOffAmt=(BigDecimal)writeAmt.getValue();
					BigDecimal totalPayAmt=payamt.add(writeOffAmt);

					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(totalPayAmt.compareTo(ununallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Sum of Paid and Writeoff amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(writeOffAmt.compareTo(Env.ZERO)<0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					if(writeOffAmt.compareTo(Env.ONE)>0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Write Off amount should be less than one for invoice : "+inv.getDocumentNo());
						return;
					}
				}
			}
			
			if(!is_selected){
				FDialog.error(m_WindowNo, form, "FillMandatory", "No Line is selected.");
				return;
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

			Savepoint sp1=null;
			Boolean isCommit=true;
			info="";
			String paymentDocNo_str_All=""; 
			String paymentID_str_All=""; 
			boolean isHeaderSave=false;
			MAllocationHdr alloc=null;

			
	      	trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);	 		      	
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
				return;
			}
	      	if(trx.isActive())
		    {
				try
				{
					Iterator iterator = hm.keySet().iterator(); 
					while( iterator. hasNext() )
					{
						int C_BPartner_ID=(Integer)iterator.next();
						ArrayList invlist=(ArrayList)hm.get(C_BPartner_ID);
						BigDecimal payTotal=(BigDecimal)invlist.get(invlist.size()-1);
						MBPartner bp=new MBPartner(Env.getCtx(),C_BPartner_ID,null);
					//}	
					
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
					pay.setAD_OrgTrx_ID(AD_TrxOrg_ID); 
					pay.setDescription(desc);
					pay.setC_Currency_ID(322); //BDT
					pay.setPayAmt(payTotal);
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
					if(isCommit !=false){
						isProcessed=pay.processIt(pay.DOCACTION_Complete);
						if(isProcessed && isCommit !=false)
						{
							pay.setDocStatus("CO");
							boolean isInvSave=pay.save();
							if(isInvSave != false){
								for (int i=0; i<(invlist.size()-1) ; i++)
								{										
									Vector line=(Vector)invlist.get(i);
									int invID=(Integer)line.get(0);

									WNumberEditor payAmt=(WNumberEditor)line.get(1);
									WNumberEditor writeAmt=(WNumberEditor)line.get(2);
									BigDecimal payamt=(BigDecimal)payAmt.getValue();
									BigDecimal writeOffAmt=(BigDecimal)writeAmt.getValue();

									MInvoice inv=new MInvoice(Env.getCtx(),invID,get_TrxName());
									
									if(!isHeaderSave && isCommit !=false){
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
											isCommit=false;
										}
									}
									
									if(isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0 && isCommit !=false){
										MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
										aLine.setAD_Org_ID(inv.getAD_Org_ID());
										aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
										aLine.setC_BPartner_ID(m_C_BPartner_ID);
										aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
										aLine.setDateTrx(DateAcct);							
										aLine.setC_Payment_ID(pay.getC_Payment_ID());
										aLine.setAmount(payamt.negate());
										aLine.setWriteOffAmt(writeOffAmt.negate());
										if(!aLine.save()){
											info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
											isCommit=false;;
										}
										else
										{
											/*added by priyanka*/
											BigDecimal taxAmt = getTaxAmt(inv.getC_Invoice_ID());
											if(taxAmt.compareTo(Env.ZERO) != 0)
											{
												Boolean isCR = CrtCRMemo(inv.getC_Invoice_ID(),taxAmt);
												if(isCR == false)
												{
													isCommit=false;
													info=info+"\n<font color=red size=3>Error : CR Memo Not Saved.\n";
												}
											}
											
											/**end*/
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
				}
					
				if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && isCommit){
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

				if(isCommit!=false){
					trx.commit();
					info=info+" Payment Document No : "+paymentDocNo_str_All;
					info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					//SessionManager.getAppDesktop().closeActiveWindow();
					/*boolean ask1=FDialog1.print(m_WindowNo, form,"" ,info);
					if(ask1)
					{	
						printPayment(alloc.getC_AllocationHdr_ID(),paymentID_str_All);							
					}*/
					
					try {
						int  allHDR_id=alloc.getC_AllocationHdr_ID();
						String  paymentID_str=paymentID_str_All;
						
						FDialog.ask(m_WindowNo, form,"", "" +info, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try{
											printPayment(allHDR_id,paymentID_str);							
											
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
				
					FDialog.info(m_WindowNo, form,"Payment Document no : "+paymentDocNo_str_All+" is saved Successfully.");
				}
				else{
					FDialog.info(m_WindowNo, form, "Payment not saved.Please try Again. <br>"+info);
					try{
						trx.rollback();
						info = "Transaction Rolled Back.Could not save.";
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}
						
			}
			catch(Exception ex)
			{
				
				try{
					trx.rollback();
					info = "Transaction Rolled Back.Could not save.";
				}
				catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
				}
				FDialog.info(m_WindowNo, form, info+"Payment not saved.Please try Again.");
			}
			//isSave=true;
			finally{
				if(trx != null){
					  trx.close();
					  trx = null;
					  set_TrxName(null);
				}
				
			 }
		    }
			else { // Transaction is not active
				FDialog.info(m_WindowNo, form, "<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>");
			}	
	
		
		}
		catch (Exception e1) 
		{
			try{
				trx.rollback();
				info = "Transaction Rolled Back.Could not save.";
			}
			catch (Exception e11) {
			}
			
			FDialog.info(m_WindowNo, form, info+"Payment not saved.Please try Again.");
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
					set_TrxName(null);
				}
		   }		
	}
	
	
	private boolean CrtCRMemo(int C_Invoice_ID,BigDecimal taxAmt)
	{
		Boolean IsMemo=true;
		int chargeID = 0;
		int C_DocType_ID = getInv_DocType();
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
		
		MInvoice inv=new MInvoice(Env.getCtx(),C_Invoice_ID,get_TrxName());
		chargeID = getCharge();
		if(chargeID == 0)
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "No Charge Found Named Withholding Tax Payable- Vendors.");
			return false;
			
		}
		
		MInvoice invoice = new MInvoice (Env.getCtx(), 0,get_TrxName() );
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);
		invoice.setIsSOTrx(false);
		invoice.setC_BPartner_ID(inv.getC_BPartner_ID());
		invoice.setM_PriceList_ID(inv.getM_PriceList_ID());
		invoice.setPOReference(""+inv.getDocumentNo());
		invoice.setDescription(" CreditMemo Deduction : "+inv.getDocumentNo());
		invoice.setAD_Org_ID(inv.getAD_Org_ID());
		
		if (!invoice.save())
		{
			info=info+" Can not save Invoice.";
			IsMemo=false;
			
		}else
		{
			info=info+" Invoice : "+ invoice.getDocumentNo();
			MInvoiceLine invoiceline = null;
			if(taxAmt.compareTo(Env.ZERO) != 0  )
			{
				invoiceline = new MInvoiceLine (invoice);
				invoiceline.setC_Charge_ID(chargeID);        					
				invoiceline.setQtyInvoiced(Env.ONE);
				invoiceline.setQtyEntered(Env.ONE);
				invoiceline.setPriceActual(taxAmt.abs());
				invoiceline.setPriceEntered(taxAmt.abs());
				invoiceline.setPriceLimit(taxAmt.abs());
				
	
				if (!invoiceline.save()){
					info=info+" Can not save Invoice Line for Product.";
					IsMemo=false;
				
				}	
				else
				{
					boolean isProcessed=false;

					invoice.setDocAction(invoice.DOCACTION_Complete);
					isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
					if(!isProcessed){
						IsMemo=false;
						
						info=info+" Credit Memo can not be completed.";

					}
					else
					{

						invoice.setDocStatus(invoice.DOCSTATUS_Completed);
						if(!invoice.save()){
							IsMemo=false;
							info=info+" Credit Memo can not be updated.";

						}

						if(IsMemo !=false)
						{
								BigDecimal creditMemoAmt = taxAmt;


								MInvoice billInv=new MInvoice(Env.getCtx(),C_Invoice_ID,get_TrxName());
								
								
								MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
								alloc.setAD_Org_ID(billInv.getAD_Org_ID());
								alloc.setC_Currency_ID(322); //BDT
								alloc.setDateAcct(DateTrx);
								alloc.setDateTrx(DateTrx);
								boolean isAllocSave=alloc.save();
								if(!isAllocSave){
									info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
									IsMemo=false;
								}

								if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsMemo !=false){
									MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
									aLine.setAD_Org_ID(billInv.getAD_Org_ID());
									aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
									aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
									aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
									aLine.setDateTrx(DateTrx);							
									aLine.setAmount(taxAmt);
									aLine.setWriteOffAmt(Env.ZERO);
									aLine.setOverUnderAmt(Env.ZERO);
								
									
									if(!aLine.save()){
										info=info+"\n<font color=red size=3>Error :Allocation Line not saved for invoice : "+billInv.getDocumentNo()+"</font>";
										IsMemo=false;
									}
								
									MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
									aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
									aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
									aLine1.setC_BPartner_ID(invoice.getC_BPartner_ID());
									aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
									aLine1.setDateTrx(DateTrx);							
									aLine1.setAmount(taxAmt.negate());
									aLine1.setWriteOffAmt(Env.ZERO);
									aLine1.setOverUnderAmt(Env.ZERO);
								
									
									if(!aLine1.save()){
										info=info+"\n<font color=red size=3>Error :Allocation Line not saved for Deduction : "+invoice.getDocumentNo()+"</font>";
										IsMemo=false;
										
									}
								}
								if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
									String docstatus=alloc.completeIt();
									if(docstatus.equals(alloc.DOCSTATUS_Completed)){
										alloc.setDocStatus(docstatus);
										if(!alloc.save()){
											info=info+"Allocation header not updated";
											IsMemo=false;
											
										}
										
									}
									else{
										info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
										IsMemo=false;
										
									}
								}
							//}
						}						
					
					}
				}
			}
			
			

		}
		
		return IsMemo;
	}
	
	
	private int getCharge()
	{
		int C_Charge_ID = 0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String name = "Withholding Tax Payable- Vendors";
		String sql = "";
		try{
			sql = " Select C_Charge_ID from C_Charge where isActive='Y' and lower(name) like '"+name.toLowerCase()+"' and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_Charge_ID=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
			
			
		}catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return C_Charge_ID;
	}
	
	
	
	private int getAnalysisID(String token)
	{
		int lt_analysis_id = 0;

		
		String sql = "";
		try{
			sql = " select lt_analysis_id from lt_analysis where unloading_point like '"+token+"' "; //like '%"+name.toLowerCase()+"%'
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				lt_analysis_id=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
			
			
		}catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return lt_analysis_id;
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
	
	
	private void cmd_selection (Object source)
	{
		hm.clear();
		BigDecimal totalPayment=Env.ZERO;
		BigDecimal actpayamt=Env.ZERO;
		if(actualPayAmtField.getValue() != null)
			actpayamt=(BigDecimal)actualPayAmtField.getValue();
		
		if(source==isCashField) {
			boolean isCash = isCashField.isChecked();
			
			cashBookField.setEnabled(isCash);
			bankAccField.setEnabled(!isCash);
			checkNoField.setEnabled(!isCash);
			payToField.setEnabled(!isCash);
			accPayField.setEnabled(!isCash);
		}
		else {
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i)) {
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					boolean selected = isSelectionSelected(m_selectionList.get(i));
					
					Vector invLine=(Vector)invList.get(i);
					int invID=(Integer)invLine.get(0);
					WNumberEditor payAmt=(WNumberEditor)invLine.get(1);
					WNumberEditor writeAmt=(WNumberEditor)invLine.get(2);
					payAmt.setReadWrite(false);
					writeAmt.setReadWrite(false);
					
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					//unallocatedAmt = unallocatedAmt.subtract(getTaxAmt(invID));
					m_C_BPartner_ID=inv.getC_BPartner_ID();
					actpayamt=unallocatedAmt;	
											
					if(actpayamt.compareTo(Env.ZERO) <= 0){
						payAmt.setValue(Env.ZERO);	
					}
					else{
						BigDecimal actpayamt1=actpayamt.subtract(unallocatedAmt);
						if(actpayamt1.compareTo(Env.ZERO) <= 0 ){
							
							actpayamt = actpayamt.add(getTaxAmt(invID));
							BigDecimal bd = actpayamt.subtract(actpayamt.setScale(0, BigDecimal.ROUND_FLOOR));
							payAmt.setValue(actpayamt.subtract(bd));
						    writeAmt.setValue(bd);
						}
						else{
							payAmt.setValue(unallocatedAmt);	
						}
					}
					
					actpayamt=actpayamt.subtract(unallocatedAmt);
					
					BigDecimal payamt=Env.ZERO;
					
					if(payAmt.getValue() != null)
						payamt=(BigDecimal)payAmt.getValue();
					
					totalPayment=totalPayment.add(payamt);
					
					//MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					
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
				else{
					Vector invLine=(Vector)invList.get(i);
					int invID=(Integer)invLine.get(0);
					WNumberEditor payAmt=(WNumberEditor)invLine.get(1);
					WNumberEditor writeAmt=(WNumberEditor)invLine.get(2);
					payAmt.setReadWrite(false);
					writeAmt.setReadWrite(false);
					payAmt.setValue(Env.ZERO);
					writeAmt.setValue(Env.ZERO);
				}
			}
			else{
				Checkbox cd= (Checkbox)m_selectionList.get(i);
				cd.setSelected(false);
				
				Vector invLine=(Vector)invList.get(i);
				int invID=(Integer)invLine.get(0);
				WNumberEditor payAmt=(WNumberEditor)invLine.get(1);
				WNumberEditor writeAmt=(WNumberEditor)invLine.get(2);
				payAmt.setReadWrite(false);
				writeAmt.setReadWrite(false);
				payAmt.setValue(Env.ZERO);
				writeAmt.setValue(Env.ZERO);
			}
		}
		}
		payAmtField.setValue(totalPayment);
			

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
			if(value != null && value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
			}
			else
			{
				AD_Org_ID=0;
			}
			
			C_Bank_Account_ID=0;
			bankAccField.removeAllItems();
			bankAccField.setRows(1);
			bankAccField.setMold("select");
			KeyNamePair[] bankAccFieldKeyNamePair = getBankAcc();
			
			for (int i = 0; i < bankAccFieldKeyNamePair.length; i++)
			{
				bankAccField.appendItem(bankAccFieldKeyNamePair[i].getName(), bankAccFieldKeyNamePair[i]);
			}
			
			C_CashBook_ID=0;
			cashBookField.removeAllItems();
			KeyNamePair[] cashBookFieldKeyNamePair = getCashBook(AD_Org_ID);
			
			for (int i = 0; i < cashBookFieldKeyNamePair.length; i++)
			{
				cashBookField.appendItem(cashBookFieldKeyNamePair[i].getName(), cashBookFieldKeyNamePair[i]);
				
			}
			/*if(AD_Org_ID > 0){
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
			}*/
		}

		
		else if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();
			}		
		}

		else if (name.equals("C_Invoice_ID"))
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
					
					/**added by priyanka,02-11-19**/
					if(inv.getDocStatus().equals("CO") || inv.getDocStatus().equals("CL"))
					{
					}
					else
					{
						invField.setValue(null);
						invField.setValue("");
						C_Invoice_ID=0;
						FDialog.error(m_WindowNo, "Selected Invoice is not completed yet");
						return;
					}
					/**end*/
					
					
					int invOrg_id=invOrgCheckWithGivenOrg(C_Invoice_ID);
					
					if(invOrg_id <= 0){
						MOrg org=new MOrg(Env.getCtx(),inv.getAD_Org_ID(),null);
						FDialog.error(m_WindowNo, "Selected Invoice Org is not matched with given Org or it's child org.</br> Invoice Org : "+org.getName());
						return;
					}
					if(!vatField.isChecked() && m_C_BPartner_ID == 0){
						FDialog.error(m_WindowNo, "Please Select Business Partner.");
						return;
					}
					if(!vatField.isChecked() && inv.getC_BPartner_ID() != m_C_BPartner_ID){
						FDialog.error(m_WindowNo, "Entered invoice is not belong to selected Business Partner.");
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
		}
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
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					
					BigDecimal actpayamt1=actpayamt.subtract(unallocatedAmt);
					
					if(actpayamt.compareTo(Env.ZERO) <= 0){
						payAmt.setValue(Env.ZERO);	
					}
					else{
						if(actpayamt1.compareTo(Env.ZERO) <= 0 ){
							payAmt.setValue(actpayamt);
						}
						else{
							payAmt.setValue(unallocatedAmt);	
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
					
					BigDecimal payamt=Env.ZERO;
					
					if(payAmt.getValue() != null)
						payamt=(BigDecimal)payAmt.getValue();
					
					totalPayment=totalPayment.add(payamt);
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
					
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
						FDialog.error(m_WindowNo, form, "Error", "Write Off amount can not be less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					if(writeOffAmt.compareTo(Env.ONE)>0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Write Off amount should be less than one for invoice : "+inv.getDocumentNo());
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
	
	public boolean printPayment(int C_AlloocationHdr_ID,String C_Payment_ID) {

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Cheque Print Format With Allocation' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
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
			para = new MPInstancePara(Env.getCtx(),
					instance.getAD_PInstance_ID(), 0);
			para.setParameterName("C_AllocationHdr_ID");
			para.setP_Number(C_AlloocationHdr_ID);
			para.setInfo("C_AllocationHdr_ID");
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
			trx1 = Trx.get(Trx.createTrxName("WTreasuryPaymentPrint"), true);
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
			//trx1.close();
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
	
}
