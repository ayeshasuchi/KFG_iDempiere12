package org.sysnova.webui.apps.form;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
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
import org.compiere.model.MBankAccount;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.sysnova.model.MHRPeriod;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.X_T_PayrollProvision;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
 import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WCreatePayrollInvAndPayment extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCreatePayrollInvAndPayment.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label payrollPeriodLabel = new Label("Payroll Period");
	private Listbox payrollPeriodField = new Listbox();
	private WEditor pPeriodField;

	int HR_Period_ID=0;
	
	private Label orgLabel = new Label("Org");
	private WEditor orgField;
	
	private Checkbox allSelectField = new Checkbox();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	
	private ArrayList orgList = new ArrayList();

	int AD_Org_ID = 0;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private String m_trxName = null;
	String salaryPayable_charge="Payable to Employees";
	String bKash_Charge="Payroll Processing Expenses";
	String salaryPayable_BP="SalaryPayable"; //SalaryPayable
	String bkashCharge_BP="5288"; //BKash Limited
	String dbblAgentCharge_BP="DBBLAgentBanking";
	String provisionPayable_Element = "20052008"; //20052008-Provision for Expenses
	String gratuityProvPayable_Element = "20012001"; //20012001-Provision for Gratuity
	
	/*String m_leaveEncash_Provision_Element = "60010106"; //60010106-Salaries-Leave Encashment for management
	String nm_leaveEncash_Provision_Element = "60011006"; // 60011006-Wages-Leave Encashment for non-management
	String m_festBonus_Provision_Element = "60010105"; // 60010105-Salaries-Festival Bonus for management
	String nm_festBonus_Provision_Element = "60011005"; // 60011005-Wages-Festival Bonus for non-management
	String m_gratuity_Provision_Element = "60010501"; //60010501-Salaries-Gratuity for management
	String nm_gratuity_Provision_Element = "60011501"; // 60011501-Wages-Gratuity for non-management
	*/
	
	String m_leaveEncash_Provision_Element = "60010101";//60010101_Salaries & Allowances //Changed from on 2025-04-10 by Shusmita "60010106"; //60010106-Salaries-Leave Encashment for management
	String nm_leaveEncash_Provision_Element = "60011001"; //60011001_Wages & Allowances //Changed from on 2025-04-10 by Shusmita "60011006"; // 60011006-Wages-Leave Encashment for non-management
	String m_festBonus_Provision_Element = "60010101"; //60010101_Salaries & Allowances //Changed from on 2025-04-10 by Shusmita "60010105"; // 60010105-Salaries-Festival Bonus for management
	String nm_festBonus_Provision_Element = "60011001";//60011001_Wages & Allowances //Changed from on 2025-04-10 by Shusmita "60011005"; // 60011005-Wages-Festival Bonus for non-management
	//String m_gratuity_Provision_Element = "60010101"; //60010101_Salaries & Allowances //Changed from on 2025-04-10 by Shusmita "60010501"; //60010501-Salaries-Gratuity for management
	//String nm_gratuity_Provision_Element = "60011001";//60011001_Wages & Allowances //Changed from on 2025-04-10 by Shusmita "60011501"; // 60011501-Wages-Gratuity for non-management
	
	String m_gratuity_Provision_Element = "60010501";//===Changed from "60010101" to "60010501" ; //60010101_Salaries & Allowances //Changed from on 2025-04-10 by Shusmita "60010501"; //60010501-Salaries-Gratuity for management
	String nm_gratuity_Provision_Element = "60011501" ; //Changed from "60011001" to "60011501";//60011001_Wages & Allowances //Changed from on 2025-04-10 by Shusmita "60011501"; // 60011501-Wages-Gratuity for non-management
	
	
	String withHoldingTax_charge="Withholding Tax Payable-Salaries & Allowances"; //====Added by shusmita on 2022-09-28
	
	String salaryPayable_Prod="s1657"; //s1657-Payable to Employees
	String withHoldingTax_Prod="s1650"; //s1650_Withholding Tax Payable-Salaries & Allowances
	String chargeAmt_Prod_Cr="s1713"; //s1713-Accrued Expenditure-Agent Banking Charge

	String fest_provisionPayable_Prod = "s1673"; //s1673-Provision for Festival Bonus
	String leave_provisionPayable_Prod = "s1674"; //s1674-Provision for Leave Encashment
	


	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WCreatePayrollInvAndPayment() {
		// TODO Auto-generated method stub
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			createSelectionPanel();
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
		
	}
	
	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();	
		if (name.equals("AD_Org_ID")){
			AD_Org_ID=0;
			if(value !=null)
			{
				orgField.setValue(value);
				AD_Org_ID = ((Integer)value).intValue();
				
			//	addOrder();				
			}	
			addOrder();
		}
		else if (name.equals("HR_Period_ID")){
			HR_Period_ID=0;
			if(value !=null)
			{
				pPeriodField.setValue(value);
				HR_Period_ID = ((Integer)value).intValue();
				
				//addOrder();				
			}	
			addOrder();
		}
	}
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{		
		MLookup orgL = MLookupFactory.//get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
				get (Env.getCtx(),m_WindowNo,2163, DisplayType.TableDir,
				Env.getLanguage(Env.getCtx()), "AD_Org_ID", 0,
		false, "AD_Org_ID in (Select distinct parent_org(ad_org_id) from AD_Org)" );
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		MLookup hrPeriodL = MLookupFactory.
				get (Env.getCtx(),m_WindowNo,1000251, DisplayType.TableDir,
						Env.getLanguage(Env.getCtx()), "HR_Period_ID", 0,
				false, "HR_Period_ID in (Select HR_Period_ID from T_EmpSalaryPayable where Processed='N')" );
				//get (Env.getCtx(), m_WindowNo, 0, 1000251, DisplayType.TableDir);
		pPeriodField = new WTableDirEditor ("HR_Period_ID", false, false, true, hrPeriodL);
		pPeriodField.addValueChangeListener(this);


	}
	
	
	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		Rows rows = null;
		Row row1 = null;
		
		AD_Org_ID=0;
		HR_Period_ID=0;
		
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
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");
		
		//AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
				
		row1.appendCellChild(payrollPeriodLabel);
		/*row1.appendCellChild(payrollPeriodField,3);
		payrollPeriodField.setWidth("98%");
		payrollPeriodField.addActionListener(this);
		
		KeyNamePair[] payrollPeriodKeyNamePair = getPayrollPeriod("0");
		payrollPeriodField.setRows(1);
		payrollPeriodField.setMold("select");
		payrollPeriodField.setName("selectionLocator");
		
		for (int i = 0; i < payrollPeriodKeyNamePair.length; i++)
		{
			payrollPeriodField.appendItem(payrollPeriodKeyNamePair[i].getName(), payrollPeriodKeyNamePair[i]);
		}
		*/
		row1.appendCellChild(pPeriodField.getComponent(),3);		
		
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);		
	}
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");
		m_selectionList.clear();
		
		Caption c1=new Caption("Select");
		grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);
				
		Caption title2 = new Caption("Payroll Details");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:75%;width:99%;");// overflow:auto"); position:absolute;
		form.appendChild(grptotalPanel);
				
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
	}
	
	private ArrayList getPayrollProcessedOrg() 
	{
		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String ext="";
		if(AD_Org_ID>0) {
			//ext=" and p.ad_org_id="+AD_Org_ID+"";
			ext= " and (p.ad_org_id="+AD_Org_ID+" or (parent_org(p.ad_org_ID) ="+AD_Org_ID+"))";
		}
		

		sql = " Select 	parent_org(p.ad_org_id) as parent_org_id,p.ad_org_id"
				+ " ,(Select name from AD_Org where AD_Org_ID=p.ad_org_id) as orgName\n" + 
				"	,sum(case when b.name ilike '%Dutch bangla%' and b.name not ilike '%Agent Banking%' then coalesce(PayAmt,0) else 0 end ) dbbl_amount \n" + 
				"	,sum(case when b.name ilike '%Standard Chartered Bank%' then coalesce(PayAmt,0) else 0 end ) scbl_amount \n" + //==Added on 02-06-25 by Shusmita
				//"	,sum(case when b.name ilike '%Islami Bank%' then coalesce(PayAmt,0) else 0 end ) Ibl_amount \n" + //==blocked on 02-06-25 by Shusmita
				"	,sum(case when b.name ilike '%BRAC Bank%' then coalesce(PayAmt,0) else 0 end ) bbl_amount \n" + 
				"	,sum(case when b.name ilike '%bKash%' then coalesce(PayAmt,0) else 0 end ) bkash_amount \n" + 
				"	,sum(case when b.name is null then coalesce(PayAmt,0) else 0 end ) cash_amount \n" + 
				"	,sum(coalesce(PayAmt,0)) total_amount	\n" + 
				"	,sum(case when b.name ilike '%Dutch bangla%' and b.name ilike '%Agent Banking%' then coalesce(PayAmt,0) else 0 end ) dbbl_agent_amount \n" + 
				"	,sum(case when b.name ilike '%bKash%' then charge_amt else 0 end ) bkash_charge \n" + 
				"	,sum(case when b.name ilike '%Dutch bangla%' and payroll_payType ilike '%AgentBanking%' then charge_amt else 0 end ) dbbl_agent_charge \n" + 
				"	,sum(case when b.name is not null then coalesce(taxAmt,0) else 0 end) bank_tax_amt \n" + 
				"	,sum(case when b.name is null then coalesce(taxAmt,0) else 0 end) cash_tax_amt \n" + 
				"	,sum(case when b.name ilike '%Eastern Bank%' then coalesce(PayAmt,0) else 0 end ) ebl_amount \n" + //==Added on 07-10-26 by Shusmita


				"\n" + 
				"FROM    T_EmpSalaryPayable p     \n" + 
				"	Left JOIN C_BankAccount bac ON (p.C_BankAccount_ID = bac.C_BankAccount_ID)     \n" + 
				"	Left JOIN C_Bank b ON (b.C_Bank_ID = bac.C_Bank_ID)     \n" + 
				"\n" + 
				"WHERE 	HR_Period_ID = "+HR_Period_ID+" and processed='N'\n" + 
				ext+
				"\n" + 
				"group by p.ad_org_id"
				+ " order by orgName ";

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				
				line.add(rs.getInt(1)); //parent_org_id
				line.add(rs.getInt(2)); //org_id
				line.add(rs.getString(3)); //org_name
				line.add(rs.getBigDecimal(4)); // dbbl_amount
				line.add(rs.getBigDecimal(5)); // Ibl_amount
				line.add(rs.getBigDecimal(6)); // bbl_amount
				line.add(rs.getBigDecimal(7)); // bkash_amount
				line.add(rs.getBigDecimal(8)); // cash_amount
				line.add(rs.getBigDecimal(9)); // total_amount
				line.add(rs.getBigDecimal(10)); // dbbl_agent_amount
				line.add(rs.getBigDecimal(11)); // bkash_charge
				line.add(rs.getBigDecimal(12)); // dbbl_agent_charge
				line.add(rs.getBigDecimal(13)); // bank_tax_amt
				line.add(rs.getBigDecimal(14)); // cash_tax_amt
				line.add(rs.getBigDecimal(15)); // ebl_amt

				confirmOrglist.add(line);

			}
			//rs.close();
			//pstmt.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return confirmOrglist;
	} 
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel summaryListPanel = new Panel();
	public void addOrder(){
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
		//summaryListPanel.getChildren().clear();
		m_selectionList.clear();
		orgList.clear();
		
		Caption title2 = new Caption("Payroll Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:100%;overflow:auto"); //;overflow:auto"
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		
		//Label t=new Label("Select");
		productColRow.appendCellChild(allSelectField,1);
		allSelectField.setSelected(false);
		allSelectField.setEnabled(true);
		allSelectField.addActionListener(this);
		allSelectField.setText("Select");
		allSelectField.setStyle("font-weight:bold;color:blue");
		//t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,1);
		
		Label t=new Label("Organization");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,5);
		
		t=new Label("DBBL Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		//t=new Label("IBL Amount"); //==blocked on 02-06-25
		t=new Label("SCB Amount");//==Added by Shusmita on 02-06-25
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("BBL Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		//=====Added by Shusmita on 07-10-26
		t=new Label("EBL Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("BKash Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("DBBL Agent Banking Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Cash Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Total Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("BKash Charge");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("DBBL Agent Banking Charge");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Total Payable Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		if(HR_Period_ID > 0) {			
			orgList=getPayrollProcessedOrg(); 			
			for(int i=0;i<orgList.size();i++){
				Vector orgLine=(Vector)orgList.get(i);
				addOrderLine((i+1),orgLine);
			}
		}

	}
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source == payrollPeriodField)
		{
			HR_Period_ID=0;		
			ListItem listitemperiod = payrollPeriodField.getSelectedItem();
			Object periodFieldvalue =null;
			KeyNamePair periodFieldKeyNamePair = null;
			if (listitemperiod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listitemperiod.getValue();
				periodFieldvalue= periodFieldKeyNamePair.getKey();
				HR_Period_ID=Integer.valueOf( periodFieldvalue+"").intValue();
			}
			
			addOrder();
			
		}
		else if (source instanceof Checkbox)
		{
			cmd_selectionOrder (source);
			
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			order_isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 
		
	}
	
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_GLJournal))
		{
			isPeriodOpen = "Error : PeriodClosed For Date : "+DateTrx;			
		}
		return isPeriodOpen;
	}
	
	private void order_isCheck() {
		
		Timestamp docDate=new Timestamp(System.currentTimeMillis());

		try {
			String isPeriodOpen1= isPeriodOpen(docDate);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
				return ;
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
		MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,null);
		if(hrPeriod.getC_Period_ID() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Period not found on Selected HR Period.");
			return;
		}
		
		int salaryPayableCharge_ID = getSalaryPayableCharge_ID(salaryPayable_charge);
		if(salaryPayableCharge_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable Charge Not Found with name "+salaryPayable_charge+".");
			return;
		}
		
		//====Changed by Shusmita on 2023-04-04
		String salaryPayable_Prod_value="";
		if(hrPeriod.IsProvision()) {
			salaryPayable_Prod_value = salaryPayable_Prod;
		}
		else {
			if(hrPeriod.getName().contains("Eid")) {
				salaryPayable_Prod_value = fest_provisionPayable_Prod;
			}
			else if(hrPeriod.getName().contains("Annual Leave")) {
				salaryPayable_Prod_value = leave_provisionPayable_Prod;
			}
		}
		
		int salaryPayable_Prod_ID=getServiceProd_ID(salaryPayable_Prod_value);
		if(salaryPayable_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable Service Prouct Not Found For Product Value : "+salaryPayable_Prod_value);
			return;
		}
		
		//====End
		
		int withHoldingTax_Prod_ID = getServiceProd_ID(withHoldingTax_Prod);
		if(withHoldingTax_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Withholding Tax Payable-Salaries & Allowances Service Product Not Found For Product Value : "+withHoldingTax_Prod);
			return;
		}
		
		int bKashCharge_ID = getSalaryPayableCharge_ID(bKash_Charge);
		if(bKashCharge_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Bkash/Agent Banking Charge Not Found For "+bKash_Charge+".");
			return;
		}
		
		
		int chargeAmt_Prod_Cr_ID = getServiceProd_ID(chargeAmt_Prod_Cr);
		if(withHoldingTax_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Accrued Expenditure-Agent Banking Charge Service Product Not Found For Product Value : "+withHoldingTax_Prod);
			return;
		}
		
		//========Added on 2022-09-28 by Shusmita
		int withHoldingTax_charge_ID = getSalaryPayableCharge_ID(withHoldingTax_charge);
		if(withHoldingTax_charge_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " With Holding Tax Payable Charge Not Found with name "+withHoldingTax_charge+".");
			return;
		}
		
		int salaryPayableBP_ID=getpayableBP_ID(salaryPayable_BP);
		if(salaryPayableBP_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable BP Not Found For Value "+salaryPayable_BP+" ." );
			return;
		}
		
		int bkashChargeBP_ID=getpayableBP_ID(bkashCharge_BP);
		if(bkashChargeBP_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "BP Not Found For BKash with Value "+bkashCharge_BP+"." );
			return;
		}
		
		int dbblAgentChargeBP_ID=getpayableBP_ID(dbblAgentCharge_BP);
		if(dbblAgentChargeBP_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "BP Not Found For DBBL Agent Banking with Value "+dbblAgentCharge_BP+"." );
			return;
		}
		
		String givenMovementList_msg="";
	
		givenMovementList_msg="<b><font size=1 color=blue >Confirm Invoice Detail</font></b>";
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
			"<table border='1'>" +
		    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Org</font></td>"+
			"<td BGCOLOR='#C0C0C0'><font size=1>DBBL Amount</font></td>"+
		  //  "<td BGCOLOR='#C0C0C0'><font size=1>IBL Amount</font></td>"+ //==blocked on 02-06-25 by Shusmita
		    "<td BGCOLOR='#C0C0C0'><font size=1>SCBL Amount</font></td>"+ //==Added on 02-06-25 by Shusmita
		    "<td BGCOLOR='#C0C0C0'><font size=1>BBL Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>EBL Amount</font></td>"+  //==Added on 07-10-26 by Shusmita

		    "<td BGCOLOR='#C0C0C0'><font size=1>BKash Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>DBBL Agent Banking Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Cash Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Total Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>BKash Charge</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>DBBL Agent Banking Charge</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Total Payable Amount</font></td>"+
			"</tr>";
		
		
		BigDecimal total_payable=Env.ZERO;
		BigDecimal total_dbbl_amt=Env.ZERO;
		BigDecimal total_ibl_amt=Env.ZERO;
		BigDecimal total_bbl_amt=Env.ZERO;
		BigDecimal total_bkash_amt=Env.ZERO;
		BigDecimal total_cash_amt=Env.ZERO;
		BigDecimal total_agent_amt=Env.ZERO;
		BigDecimal total_bkash_chrg=Env.ZERO;
		BigDecimal total_agent_chrg=Env.ZERO;
		BigDecimal total_payable_chrg=Env.ZERO;
		BigDecimal total_ebl_amt=Env.ZERO;

		if(m_selectionList != null){
			if(m_selectionList.size() != 0)
			{	
				boolean isSelect = false; 
				String org_IDs="";
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
					{
						isSelect = true;
						
						Vector line = (Vector)orgList.get(i);
						
						int parent_org_id=(Integer)line.get(0);
						int org_ID = (Integer)line.get(1);
						String org_name = (String)line.get(2);
						BigDecimal dbbl_amt=(BigDecimal)line.get(3);
						BigDecimal ibl_amt=(BigDecimal)line.get(4);
						BigDecimal bbl_amt=(BigDecimal)line.get(5);
						BigDecimal bkash_amt=(BigDecimal)line.get(6);
						BigDecimal cash_amt=(BigDecimal)line.get(7);
						BigDecimal total_amt=(BigDecimal)line.get(8);
						BigDecimal dbbl_agent_amount=(BigDecimal)line.get(9);
						BigDecimal bkash_charge=(BigDecimal)line.get(10);
						BigDecimal dbbl_agent_charge=(BigDecimal)line.get(11);
						BigDecimal ebl_amt=(BigDecimal)line.get(14);

						BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
						
						MOrg org= new MOrg(Env.getCtx(),org_ID,null);
						
						int alreadyProcessedOrg_ID=getAlreadyProcessedData(org_ID);
						
						if(alreadyProcessedOrg_ID > 0) {
							FDialog.error(m_WindowNo, form, "Error", " Payroll Posting Data already confirmed for Org :"+org.getName() );
							return;
						}
						
						if(org_IDs.equals("")) {
							org_IDs=""+org_ID;
						}
						else {
							org_IDs=org_IDs+","+org_ID;
						}	
						
						if(hrPeriod.IsProvision()) {
							
							total_payable=total_payable.add(total_amt);
							total_dbbl_amt=total_dbbl_amt.add(dbbl_amt);
							total_ibl_amt=total_ibl_amt.add(ibl_amt);
							total_bbl_amt=total_bbl_amt.add(bbl_amt);
							total_bkash_amt=total_bkash_amt.add(bkash_amt);
							total_cash_amt=total_cash_amt.add(cash_amt);
							total_agent_amt=total_agent_amt.add(dbbl_agent_amount);
							total_bkash_chrg=total_bkash_chrg.add(bkash_charge);
							total_agent_chrg=total_agent_chrg.add(dbbl_agent_charge);
							total_payable_chrg=total_payable_chrg.add(total_amt_charge);
							total_ebl_amt=total_ebl_amt.add(ebl_amt);

							givenMovementList_msg=givenMovementList_msg+"" +
									"<tr >" +
									"<td  colspan='3' ><font size=-2>"+org.getName()+"</font></td>" +
									"<td align=right><font size=-2>"+dbbl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+ibl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+bbl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+ebl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+bkash_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+dbbl_agent_amount.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+cash_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+total_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+bkash_charge.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+dbbl_agent_charge.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
									"<td align=right><font size=-2>"+total_amt_charge.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
									;
							givenMovementList_msg=givenMovementList_msg+"</tr>";
						}
				        
					}
				}
				if(!hrPeriod.IsProvision()) {
					ArrayList invData=getBonusInvoiceData(org_IDs);
					for (int i = 0; i < invData.size(); i++)
					{
						Vector line = (Vector)invData.get(i);
						
						int parent_org_id=(Integer)line.get(0);							
						BigDecimal dbbl_amt=(BigDecimal)line.get(1);
						BigDecimal ibl_amt=(BigDecimal)line.get(2);
						BigDecimal bbl_amt=(BigDecimal)line.get(3);
						BigDecimal bkash_amt=(BigDecimal)line.get(4);
						BigDecimal cash_amt=(BigDecimal)line.get(5);
						BigDecimal total_amt=(BigDecimal)line.get(6);
						BigDecimal dbbl_agent_amount=(BigDecimal)line.get(7);
						BigDecimal bkash_charge=(BigDecimal)line.get(8);
						BigDecimal dbbl_agent_charge=(BigDecimal)line.get(9);
						BigDecimal ebl_amt=(BigDecimal)line.get(12);

						BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
						
						MOrg org= new MOrg(Env.getCtx(),parent_org_id,null);
						
						total_payable=total_payable.add(total_amt);
						total_dbbl_amt=total_dbbl_amt.add(dbbl_amt);
						total_ibl_amt=total_ibl_amt.add(ibl_amt);
						total_bbl_amt=total_bbl_amt.add(bbl_amt);
						total_bkash_amt=total_bkash_amt.add(bkash_amt);
						total_cash_amt=total_cash_amt.add(cash_amt);
						total_agent_amt=total_agent_amt.add(dbbl_agent_amount);
						total_bkash_chrg=total_bkash_chrg.add(bkash_charge);
						total_agent_chrg=total_agent_chrg.add(dbbl_agent_charge);
						total_payable_chrg=total_payable_chrg.add(total_amt_charge);
						total_ebl_amt=total_ebl_amt.add(ebl_amt);

						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr >" +
								"<td  colspan='3' ><font size=-2>"+org.getName()+"</font></td>" +
								"<td align=right><font size=-2>"+dbbl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+ibl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+bbl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+ebl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+bkash_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+dbbl_agent_amount.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+cash_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+total_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+bkash_charge.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+dbbl_agent_charge.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+total_amt_charge.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
								;
						givenMovementList_msg=givenMovementList_msg+"</tr>";
					}

				}
					
				givenMovementList_msg=givenMovementList_msg+"" +
						"<tr BGCOLOR='#C0C0C0'>" +
						"<td  colspan='3'><font size=-2></font></td>" +
						"<td align=right><font size=-2>"+total_dbbl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_ibl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_bbl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_ebl_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_bkash_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_agent_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_cash_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_payable.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_bkash_chrg.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_agent_chrg.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_payable_chrg.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 

						+"</tr>";

				givenMovementList_msg=givenMovementList_msg+"</table>";
				givenMovementList_msg=givenMovementList_msg+"<table>";
				if(isSelect == false)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
					return;
				}
				
				
				ArrayList pstingData=getPaymentData(org_IDs);
				
				if(pstingData == null || pstingData.size() <= 0) {	
					FDialog.error(m_WindowNo, form, "Error", " No Payroll Posting Payment Data Found For Selected Org." );
					return;
				}
				
				
				if(pstingData != null && pstingData.size() > 0) {
					
					givenMovementList_msg=givenMovementList_msg+"<b><font size=1 color=blue>Confirm Payment Detail</font></b>";

					givenMovementList_msg=givenMovementList_msg+"<br>" +
							"<table border='1'>" +
						    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Payment Org</font></td>"+
							"<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Bank Account</font></td>"+
						    "<td BGCOLOR='#C0C0C0'><font size=1>Salary Payable Amount</font></td>"+
						    "<td BGCOLOR='#C0C0C0'><font size=1>BKash Charge</font></td>"+
						    "<td BGCOLOR='#C0C0C0'><font size=1>DBBL Agent Banking Charge</font></td>"+
						    "<td BGCOLOR='#C0C0C0'><font size=1>Total Payable Amount</font></td>"+
							"</tr>";
					
					BigDecimal total_salary_payable_amount=Env.ZERO;
					BigDecimal total_bkash_charge_amt=Env.ZERO;
					BigDecimal total_agentBanking_charge_amount=Env.ZERO;
					BigDecimal total_payable_chrg_amt=Env.ZERO;
					
					for(int j=0;j<pstingData.size();j++) {
						Vector line = (Vector)pstingData.get(j);
						
						int parent_org_id=(Integer)line.get(0);
						String bankAcc=(String)line.get(1);
						int c_bankaccount_id=(Integer)line.get(2);
						BigDecimal salary_payable_amount=(BigDecimal)line.get(3);
						BigDecimal bkash_charge_amt=(BigDecimal)line.get(4);
						BigDecimal agentBanking_charge_amount=(BigDecimal)line.get(5);
						
						BigDecimal payable_chrg_amt=salary_payable_amount.add(bkash_charge_amt).add(agentBanking_charge_amount);

						total_salary_payable_amount=total_salary_payable_amount.add(salary_payable_amount);
						total_bkash_charge_amt=total_bkash_charge_amt.add(bkash_charge_amt);
						total_agentBanking_charge_amount=total_agentBanking_charge_amount.add(agentBanking_charge_amount);
						total_payable_chrg_amt=total_payable_chrg_amt.add(payable_chrg_amt);
						
						MOrg org= new MOrg(Env.getCtx(),parent_org_id,null);
						
						if(c_bankaccount_id <= 0) {
							int cashbook_ID=getcashbook_ID(parent_org_id);
							if(cashbook_ID <= 0) {
								FDialog.error(m_WindowNo, form, "Error", " No Cashbook Found For Org : "+org.getName() );
								return;
							}
						}
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
								"<td  colspan='3'><font size=-2>"+org.getName()+"</font></td>" +
								"<td  colspan='3'><font size=-2>"+bankAcc+"</font></td>" +
								"<td align=right><font size=-2>"+salary_payable_amount.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+bkash_charge_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+agentBanking_charge_amount.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +								
								"<td align=right><font size=-2>"+payable_chrg_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
								+"</tr>";

					}
					
					givenMovementList_msg=givenMovementList_msg+"" +
							"<tr BGCOLOR='#C0C0C0'>" +
							"<td  colspan='3'><font size=-2></font></td>" +
							"<td  colspan='3'><font size=-2></font></td>" +
							"<td align=right><font size=-2>"+total_salary_payable_amount.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
							"<td align=right><font size=-2>"+total_bkash_charge_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
							"<td align=right><font size=-2>"+total_agentBanking_charge_amount.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +								
							"<td align=right><font size=-2>"+total_payable_chrg_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
							+"</tr>";
					
					givenMovementList_msg=givenMovementList_msg+"</table>";
					givenMovementList_msg=givenMovementList_msg+"<table>";
				}
				
				
				//==================Provision Checking
				/*if(hrPeriod.IsProvision()) {
					ArrayList provisionData=getPayrollProvision(org_IDs);
									
					if(provisionData != null && provisionData.size() > 0) {
						
						//=======test
						ArrayList emp_provisionData=getPayrollProvisionEmpWise(org_IDs);
						for(int j=0;j<emp_provisionData.size();j++) {
							Vector line = (Vector)emp_provisionData.get(j);
							
							String emp_group=(String)line.get(0);						
							int hr_employee_id=(Integer)line.get(1);				
							int bp_id=(Integer)line.get(2);				
							int org_id=(Integer)line.get(3);	
							int month_days=(Integer)line.get(4);
							int service_year=(Integer)line.get(5);
							BigDecimal basic_salary=(BigDecimal)line.get(6);
							int hr_function_id=(Integer)line.get(7);
							int hr_functionLine_id=(Integer)line.get(8);
							int service_days=(Integer)line.get(9);
							BigDecimal t_leave_provision=(BigDecimal)line.get(10);
							BigDecimal t_bonus_provision=(BigDecimal)line.get(11);
							BigDecimal t_gratuity_provision=(BigDecimal)line.get(12);
							
							if(t_leave_provision == null) {
								FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment/Festival Bonus Provision Payable with Value "+provisionPayable_Element+"." );
								return;
							}
							if(t_bonus_provision == null || t_bonus_provision.compareTo(Env.ZERO) == 0) {
								FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment/Festival Bonus Provision Payable with Value "+provisionPayable_Element+"." );
								return;
							}
							if(t_gratuity_provision == null || t_gratuity_provision.compareTo(Env.ZERO) == 0) {
								FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment/Festival Bonus Provision Payable with Value "+provisionPayable_Element+"." );
								return;
							}
											
						}
						//============test
						givenMovementList_msg=givenMovementList_msg+"<b><font size=1 color=blue>Confirm Provision Detail</font></b>";
	
						givenMovementList_msg=givenMovementList_msg+"<br>" +
								"<table border='1'>" +
							    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Org</font></td>"+
								"<td BGCOLOR='#C0C0C0'><font size=1>Festival Bonus</font></td>"+
							    "<td BGCOLOR='#C0C0C0'><font size=1>Leave Encashment</font></td>"+
							    "<td BGCOLOR='#C0C0C0'><font size=1>Gratuity</font></td>"+
							    "<td BGCOLOR='#C0C0C0'><font size=1>Total</font></td>"+
								"</tr>";
						
						//===================Start Provision Account Element Checking
	
						int provisionPayableAcct_ID = getProvisionPayableAcct_ID(provisionPayable_Element);
						if(provisionPayableAcct_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment/Festival Bonus Provision Payable with Value "+provisionPayable_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),provisionPayableAcct_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Leave Encashment/Festival Bonus Provision Payable."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
						
						int gratuityProvPayable_ID = getProvisionPayableAcct_ID(gratuityProvPayable_Element);
						if(provisionPayableAcct_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision Payable with Value "+gratuityProvPayable_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),gratuityProvPayable_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Gratuity Provision Payable."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
	
						
						int m_leaveEncash_Provision_Element_ID = getProvisionPayableAcct_ID(m_leaveEncash_Provision_Element);
						if(m_leaveEncash_Provision_Element_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment Provision with Value "+m_leaveEncash_Provision_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),m_leaveEncash_Provision_Element_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Leave Encashment Provision."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
						
						int nm_leaveEncash_Provision_Element_ID = getProvisionPayableAcct_ID(nm_leaveEncash_Provision_Element);
						if(nm_leaveEncash_Provision_Element_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment Provision with Value "+nm_leaveEncash_Provision_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),nm_leaveEncash_Provision_Element_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Leave Encashment Provision."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
						
						int m_festBonus_Provision_Element_ID = getProvisionPayableAcct_ID(m_festBonus_Provision_Element);
						if(m_festBonus_Provision_Element_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Festival Bonus Provision with Value "+m_festBonus_Provision_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),m_festBonus_Provision_Element_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Leave Encashment Provision."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
						
						int nm_festBonus_Provision_Element_ID = getProvisionPayableAcct_ID(nm_festBonus_Provision_Element);
						if(nm_festBonus_Provision_Element_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Festival Bonus Provision with Value "+nm_festBonus_Provision_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),nm_festBonus_Provision_Element_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Festival Bonus Provision."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
						
						int m_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(m_gratuity_Provision_Element);
						if(m_gratuity_Provision_Element_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision with Value "+m_gratuity_Provision_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),m_gratuity_Provision_Element_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Gratuity Provision."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
						
						int nm_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(nm_gratuity_Provision_Element);
						if(nm_gratuity_Provision_Element_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision with Value "+nm_gratuity_Provision_Element+"." );
							return;
						}
						else {
							MElementValue ev = new MElementValue(Env.getCtx(),nm_gratuity_Provision_Element_ID, null);
							if(ev.isDocControlled()) {
								FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Gratuity Provision."
											+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
								return;							
							}
						}
						
						//===================End Provision Account Element Checking
						
						try {
							String isPeriodOpen1= isPeriodOpen(hrPeriod.getEndDate());
							if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
							{
								isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
								FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
								return ;
							}
						}
						catch(Exception e) {
							e.printStackTrace();
						}
						
						//===========
						HashMap provisionMap = new HashMap ();
						
						for(int j=0;j<provisionData.size();j++) {
							Vector line = (Vector)provisionData.get(j);
							
							
							int parentOrg_id=(Integer)line.get(0);				
							int org_id=(Integer)line.get(1);
							int hr_function_id=(Integer)line.get(2);
							int hr_functionLine_id=(Integer)line.get(3);
							BigDecimal m_leave_provision=(BigDecimal)line.get(4);
							BigDecimal nm_leave_provision=(BigDecimal)line.get(5);
							BigDecimal m_bonus_provision=(BigDecimal)line.get(6);
							BigDecimal nm_bonus_provision=(BigDecimal)line.get(7);
							BigDecimal m_gratuity_provision=(BigDecimal)line.get(8);
							BigDecimal nm_gratuity_provision=(BigDecimal)line.get(9);						
							BigDecimal t_leave_provision=(BigDecimal)line.get(10);
							BigDecimal t_bonus_provision=(BigDecimal)line.get(11);
							BigDecimal t_gratuity_provision=(BigDecimal)line.get(12);
							
							
							int key=org_id;
							if(provisionMap.containsKey(key))
							{
								ArrayList invlist=(ArrayList)provisionMap.get(key);;
								invlist.add(line);
								provisionMap.put(key,invlist);
							}
							else {
								ArrayList invlist=new ArrayList();
								invlist.add(line);
								provisionMap.put(key,invlist);
							}
						}
						
						BigDecimal t_festival_provision_amount=Env.ZERO;
						BigDecimal t_leave_provision_amount=Env.ZERO;
						BigDecimal t_gratuity_provision_amount=Env.ZERO;
						BigDecimal t_total_provision_amount=Env.ZERO;
						
						Iterator iterator = provisionMap.keySet().iterator(); 
						while( iterator. hasNext() )
						{
							int org_ID = (Integer)iterator.next();
							
							MOrg org= new MOrg(Env.getCtx(),org_ID,null);
	
							ArrayList provisionData_list=(ArrayList)provisionMap.get(org_ID);
							BigDecimal festival_provision_amount=Env.ZERO;
							BigDecimal leave_provision_amount=Env.ZERO;
							BigDecimal gratuity_provision_amount=Env.ZERO;
							BigDecimal total_provision_amount=Env.ZERO;
	
							int provPayableAcct_ID=0;
							String linedesc="";
							
							
							
							for(int j=0;j<provisionData_list.size();j++) {
								Vector line = (Vector)provisionData_list.get(j);
								
								int parentOrg_id=(Integer)line.get(0);				
								int org_id=(Integer)line.get(1);
								int hr_function_id=(Integer)line.get(2);
								int hr_functionLine_id=(Integer)line.get(3);
								BigDecimal m_leave_provision=(BigDecimal)line.get(4);
								BigDecimal nm_leave_provision=(BigDecimal)line.get(5);
								BigDecimal m_bonus_provision=(BigDecimal)line.get(6);
								BigDecimal nm_bonus_provision=(BigDecimal)line.get(7);
								BigDecimal m_gratuity_provision=(BigDecimal)line.get(8);
								BigDecimal nm_gratuity_provision=(BigDecimal)line.get(9);						
								//BigDecimal t_leave_provision=(BigDecimal)line.get(10);
								//BigDecimal t_bonus_provision=(BigDecimal)line.get(11);
								//BigDecimal t_gratuity_provision=(BigDecimal)line.get(12);
								
								BigDecimal t_provision=m_leave_provision.add(nm_leave_provision).add(m_bonus_provision).add(nm_bonus_provision).add(m_gratuity_provision).add(nm_gratuity_provision);
	
								festival_provision_amount=festival_provision_amount.add(m_bonus_provision).add(nm_bonus_provision);
								t_festival_provision_amount=t_festival_provision_amount.add(m_bonus_provision).add(nm_bonus_provision);
	
								leave_provision_amount=leave_provision_amount.add(m_leave_provision).add(nm_leave_provision);
								t_leave_provision_amount=t_leave_provision_amount.add(m_leave_provision).add(nm_leave_provision);
	
								gratuity_provision_amount=gratuity_provision_amount.add(m_gratuity_provision).add(nm_gratuity_provision);
								t_gratuity_provision_amount=t_gratuity_provision_amount.add(m_gratuity_provision).add(nm_gratuity_provision);
	
								total_provision_amount=total_provision_amount.add(t_provision);							
								t_total_provision_amount=t_total_provision_amount.add(t_provision);
	
								
								//MOrg porg= new MOrg(Env.getCtx(),parent_org_id,null);							
							}
							
							givenMovementList_msg=givenMovementList_msg+
									"<tr>" +
								    "<td colspan='3'><font size=1>"+org.getName()+"</font></td>"+
									"<td align=right><font size=1>"+festival_provision_amount+"</font></td>"+
									"<td align=right><font size=1>"+leave_provision_amount+"</font></td>"+
									"<td align=right><font size=1>"+gratuity_provision_amount+"</font></td>"+
									"<td align=right><font size=1>"+total_provision_amount+"</font></td>"+
									"</tr>";
						}	
						
						givenMovementList_msg=givenMovementList_msg+
								"<tr  BGCOLOR='#C0C0C0'>" +
							    "<td colspan='3'><font size=1></font></td>"+
								"<td align=right><font size=1>"+t_festival_provision_amount+"</font></td>"+
								"<td align=right ><font size=1>"+t_leave_provision_amount+"</font></td>"+
								"<td align=right><font size=1>"+t_gratuity_provision_amount+"</font></td>"+
								"<td align=right><font size=1>"+t_total_provision_amount+"</font></td>"+
								"</tr>";
						
						givenMovementList_msg=givenMovementList_msg+"</table>";
						givenMovementList_msg=givenMovementList_msg+"<table>";
					}
				}
				else {
					givenMovementList_msg=givenMovementList_msg+"<b><font size=1 color=red>Festival Bonus/Leave Encashment/Gratuity Provision will not be created for this payroll period.</font></b>";
				}*/
				//===============End Provision Checking

				
				try {
					FDialog.ask(m_WindowNo, form,"",givenMovementList_msg, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									createOrder();	
									
								}
								else{
									return;
								}
						}
					});
				} 
				catch (Exception e) {
				}
			}
			else{
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
				return;
			}
		}
	}
	
	Trx trx = null;
	String info="";
	String global_Info="";
	private void createOrder ()
	{
		boolean isCommit=true;
		info="";
		global_Info="";

		String org_IDs="";
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
			{				
				Vector orgline = (Vector)orgList.get(i);				
				int parent_org_id=(Integer)orgline.get(0);
				int org_ID = (Integer)orgline.get(1);
				String org_name = (String)orgline.get(2);
				BigDecimal dbbl_amt=(BigDecimal)orgline.get(3);
				BigDecimal ibl_amt=(BigDecimal)orgline.get(4);
				BigDecimal bbl_amt=(BigDecimal)orgline.get(5);
				BigDecimal bkash_amt=(BigDecimal)orgline.get(6);
				BigDecimal cash_amt=(BigDecimal)orgline.get(7);
				BigDecimal total_amt=(BigDecimal)orgline.get(8);
				BigDecimal dbbl_agent_amount=(BigDecimal)orgline.get(9);
				BigDecimal bkash_charge=(BigDecimal)orgline.get(10);
				BigDecimal dbbl_agent_charge=(BigDecimal)orgline.get(11);
				BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
				
				MOrg org= new MOrg(Env.getCtx(),org_ID,null);
				
				int alreadyProcessedOrg_ID=getAlreadyProcessedData(org_ID);
				
				if(alreadyProcessedOrg_ID > 0) {
					FDialog.error(m_WindowNo, form, "Error", " Payroll Posting Data already confirmed for Org :"+org.getName() );
					return;
				}
				
				if(org_IDs.equals("")) {
					org_IDs=""+org_ID;
				}
				else {
					org_IDs=org_IDs+","+org_ID;
				}				
			}
		}
		
		ArrayList pstingData=getPaymentData(org_IDs);
		
		if(pstingData == null || pstingData.size() <= 0) {	
			FDialog.error(m_WindowNo, form, "Error", " No Payroll Posting Payment Data Found For Selected Org." );
			return;
		}
		
		
		MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,null);
		if(hrPeriod.getC_Period_ID() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Period not found on Selected HR Period.");
			return;
		}
		
		int salaryPayableCharge_ID = getSalaryPayableCharge_ID(salaryPayable_charge);
		if(salaryPayableCharge_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable Charge Not Found with name "+salaryPayable_charge+".");
			return;
		}
		
		//====Changed by Shusmita on 2023-04-04
		String salaryPayable_Prod_value="";
		if(hrPeriod.IsProvision()) {
			salaryPayable_Prod_value = salaryPayable_Prod;
		}
		else {
			if(hrPeriod.getName().contains("Eid")) {
				salaryPayable_Prod_value = fest_provisionPayable_Prod;
			}
			else if(hrPeriod.getName().contains("Annual Leave")) {
				salaryPayable_Prod_value = leave_provisionPayable_Prod;
			}
		}
		
		int salaryPayable_Prod_ID=getServiceProd_ID(salaryPayable_Prod_value);
		if(salaryPayable_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable Service Prouct Not Found For Product Value : "+salaryPayable_Prod_value);
			return;
		}
		
		//====End
		/*int salaryPayable_Prod_ID=getServiceProd_ID(salaryPayable_Prod);
		if(salaryPayable_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable Service Prouct Not Found For Product Value : "+salaryPayable_Prod);
			return;
		}*/
		
		int withHoldingTax_Prod_ID = getServiceProd_ID(withHoldingTax_Prod);
		if(withHoldingTax_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Withholding Tax Payable-Salaries & Allowances Service Prouct Not Found For Product Value : "+withHoldingTax_Prod);
			return;
		}
		
		int chargeAmt_Prod_Cr_ID = getServiceProd_ID(chargeAmt_Prod_Cr);
		if(withHoldingTax_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Accrued Expenditure-Agent Banking Charge Service Product Not Found For Product Value : "+withHoldingTax_Prod);
			return;
		}
		
		
		//========Added on 2022-09-28 by Shusmita
		int withHoldingTax_charge_ID = getSalaryPayableCharge_ID(withHoldingTax_charge);
		if(withHoldingTax_charge_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " With Holding Tax Payable Charge Not Found with name "+withHoldingTax_charge+".");
			return;
		}		
		int bKashCharge_ID = getSalaryPayableCharge_ID(bKash_Charge);
		if(bKashCharge_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Bkash/Agent Banking Charge Not Found For "+bKash_Charge+".");
			return;
		}
		
		int salaryPayableBP_ID=getpayableBP_ID(salaryPayable_BP);
		if(salaryPayableBP_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable BP Not Found For Value "+salaryPayable_BP+" ." );
			return;
		}
		
		int bkashChargeBP_ID=getpayableBP_ID(bkashCharge_BP);
		if(bkashChargeBP_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "BP Not Found For BKash with Value "+bkashCharge_BP+"." );
			return;
		}
		
		int dbblAgentChargeBP_ID=getpayableBP_ID(dbblAgentCharge_BP);
		if(dbblAgentChargeBP_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "BP Not Found For DBBL Agent Banking with Value "+dbblAgentCharge_BP+"." );
			return;
		}
		
		/*if(hrPeriod.IsProvision()) {
			ArrayList provisionData=getPayrollProvision(org_IDs);
			
			if(provisionData != null && provisionData.size() > 0) {
				//===================Start Provision Account Element Checking
	
				int provisionPayableAcct_ID = getProvisionPayableAcct_ID(provisionPayable_Element);
				if(provisionPayableAcct_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment/Festival Bonus Provision Payable with Value "+provisionPayable_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),provisionPayableAcct_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Leave Encashment/Festival Bonus Provision Payable."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
				
				int gratuityProvPayable_ID = getProvisionPayableAcct_ID(gratuityProvPayable_Element);
				if(provisionPayableAcct_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision Payable with Value "+gratuityProvPayable_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),gratuityProvPayable_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Gratuity Provision Payable."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
	
				
				int m_leaveEncash_Provision_Element_ID = getProvisionPayableAcct_ID(m_leaveEncash_Provision_Element);
				if(m_leaveEncash_Provision_Element_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment Provision with Value "+m_leaveEncash_Provision_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),m_leaveEncash_Provision_Element_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Leave Encashment Provision."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
				
				int nm_leaveEncash_Provision_Element_ID = getProvisionPayableAcct_ID(nm_leaveEncash_Provision_Element);
				if(nm_leaveEncash_Provision_Element_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Leave Encashment Provision with Value "+nm_leaveEncash_Provision_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),nm_leaveEncash_Provision_Element_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Leave Encashment Provision."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
				
				int m_festBonus_Provision_Element_ID = getProvisionPayableAcct_ID(m_festBonus_Provision_Element);
				if(m_festBonus_Provision_Element_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Festival Bonus Provision with Value "+m_festBonus_Provision_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),m_festBonus_Provision_Element_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Leave Encashment Provision."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
				
				int nm_festBonus_Provision_Element_ID = getProvisionPayableAcct_ID(nm_festBonus_Provision_Element);
				if(nm_festBonus_Provision_Element_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Festival Bonus Provision with Value "+nm_festBonus_Provision_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),nm_festBonus_Provision_Element_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Festival Bonus Provision."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
				
				int m_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(m_gratuity_Provision_Element);
				if(m_gratuity_Provision_Element_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision with Value "+m_gratuity_Provision_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),m_gratuity_Provision_Element_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Gratuity Provision."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
				
				int nm_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(nm_gratuity_Provision_Element);
				if(nm_gratuity_Provision_Element_ID <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision with Value "+nm_gratuity_Provision_Element+"." );
					return;
				}
				else {
					MElementValue ev = new MElementValue(Env.getCtx(),nm_gratuity_Provision_Element_ID, null);
					if(ev.isDocControlled()) {
						FDialog.error(m_WindowNo, form, "Error", " Account is document controlled For Gratuity Provision."
									+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
						return;							
					}
				}
			}
			//===================End Provision Account Element Checking
		}*/
		
		
		Timestamp docDate=new Timestamp(System.currentTimeMillis());

		
		HashMap salaryPayableInvMap=new HashMap();
		HashMap bkashInvMap=new HashMap();
		HashMap agentBankInvMap=new HashMap();
		HashMap cashInvMap=new HashMap();
		
		String createdDoc_msg="<b><font size=1 color=blue>Created Document Details</font></b>";

		createdDoc_msg=createdDoc_msg+"<br>" +
				"<table border='1'><tr>" +
			    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Org</font></td>"+
				"<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Payment Document</font></td>"+
				//"<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Cash Journal Document</font></td>"+
			    "<td BGCOLOR='#C0C0C0'  colspan='3'><font size=1>Bank Invoice Document</font></td>"+
			    "<td BGCOLOR='#C0C0C0'  colspan='3'><font size=1>Allocation Document</font></td>"+
				"<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Cash Invoice Document</font></td>"+

				"</tr>";
		
		
		try
		{
			trx = Trx.get(Trx.createTrxName("WConfirmAppOrder"), true);
			System.out.println("WConfirmAppOrder.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
				set_TrxName(trx.getTrxName());
				
				//=================== Create Invoice============
				//String cashInvDocument="";
				if(hrPeriod.IsProvision()) {
				for (int i = 0; i < m_selectionList.size() && isCommit; i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)) && isCommit)
					{				
						Vector orgline = (Vector)orgList.get(i);				
						int parent_org_id=(Integer)orgline.get(0);
						int org_ID = (Integer)orgline.get(1);
						String org_name = (String)orgline.get(2);
						BigDecimal dbbl_amt=(BigDecimal)orgline.get(3);
						BigDecimal ibl_amt=(BigDecimal)orgline.get(4);
						BigDecimal bbl_amt=(BigDecimal)orgline.get(5);
						BigDecimal bkash_amt=(BigDecimal)orgline.get(6);
						BigDecimal cash_amt=(BigDecimal)orgline.get(7);
					//	BigDecimal total_amt=(BigDecimal)orgline.get(8);
						BigDecimal dbbl_agent_amount=(BigDecimal)orgline.get(9);
						BigDecimal bkash_charge=(BigDecimal)orgline.get(10);
						BigDecimal dbbl_agent_charge=(BigDecimal)orgline.get(11);
						BigDecimal bank_tax_amt=(BigDecimal)orgline.get(12); //====Added by Shusmita on 2022-09-28
						BigDecimal cash_tax_amt=(BigDecimal)orgline.get(13); //====Added by Shusmita on 2022-09-28
						BigDecimal ebl_amt=(BigDecimal)orgline.get(14); //====Added by Shusmita on 2026-10-07

					//	BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
						BigDecimal totalBank_amt=dbbl_amt.add(ibl_amt).add(bbl_amt).add(bkash_amt).add(ebl_amt);

						MOrg org= new MOrg(Env.getCtx(),org_ID,null);
						
						//===========For salary payable in Bank 
						if(isCommit && totalBank_amt.compareTo(Env.ZERO) > 0) {
							int salaryPayableInv_ID=createInvoice(org_ID,salaryPayableBP_ID,docDate,hrPeriod.getName()
									,salaryPayableCharge_ID,totalBank_amt, "Salary Payable For Bank Payment"
									,withHoldingTax_charge_ID,bank_tax_amt,salaryPayable_Prod_ID,withHoldingTax_Prod_ID
																);
							
							if(salaryPayableInv_ID > 0) {
								if(salaryPayableInvMap.containsKey(parent_org_id))
								{
									ArrayList invlist=(ArrayList)salaryPayableInvMap.get(parent_org_id);;
									invlist.add(salaryPayableInv_ID);
									salaryPayableInvMap.put(parent_org_id,invlist);
								}
								else {
									ArrayList invlist=new ArrayList();
									invlist.add(salaryPayableInv_ID);
									salaryPayableInvMap.put(parent_org_id,invlist);
								}
							}
							else {
								isCommit=false;
								info=info+" Salary Payable Invoice Not Created. Org : "+org.getName();
							}
						}
						//===========For salary payable in Cash 
						if(isCommit && cash_amt.compareTo(Env.ZERO) > 0) {
							int salaryPayableCashInv_ID=createInvoice(org_ID,salaryPayableBP_ID,docDate,hrPeriod.getName()
																,salaryPayableCharge_ID,cash_amt, "Salary Payable With Cash"
																,withHoldingTax_charge_ID,cash_tax_amt,salaryPayable_Prod_ID,withHoldingTax_Prod_ID);
							
							if(salaryPayableCashInv_ID > 0) {
								/*MInvoice inv= new MInvoice(Env.getCtx(),salaryPayableCashInv_ID,get_TrxName());
								if(cashInvDocument.equals("")) {
									cashInvDocument=""+inv.getDocumentNo();
								}
								else {
									cashInvDocument=cashInvDocument+","+inv.getDocumentNo();
								}*/
								if(cashInvMap.containsKey(parent_org_id))
								{
									ArrayList invlist=(ArrayList)cashInvMap.get(parent_org_id);;
									invlist.add(salaryPayableCashInv_ID);
									cashInvMap.put(parent_org_id,invlist);
								}
								else {
									ArrayList invlist=new ArrayList();
									invlist.add(salaryPayableCashInv_ID);
									cashInvMap.put(parent_org_id,invlist);
								}
							}
							else {
								isCommit=false;
								info=info+" Salary Payable Invoice Not Created. Org : "+org.getName();
							}
						}
						
						//============End Salary Payable
						
						//============Invoice For BKash Agent =======
						if(isCommit && bkash_charge.compareTo(Env.ZERO) > 0) {
							int bkashInv_ID=createInvoice(org_ID,bkashChargeBP_ID,docDate,hrPeriod.getName()
									,bKashCharge_ID,bkash_charge, "BKash Charge",0,Env.ZERO,chargeAmt_Prod_Cr_ID,0);

							if(bkashInv_ID > 0) {
								if(bkashInvMap.containsKey(parent_org_id))
								{
									ArrayList invlist=(ArrayList)bkashInvMap.get(parent_org_id);;
									invlist.add(bkashInv_ID);
									bkashInvMap.put(parent_org_id,invlist);
								}
								else {
									ArrayList invlist=new ArrayList();
									invlist.add(bkashInv_ID);
									bkashInvMap.put(parent_org_id,invlist);
								}
							}
							else {
								isCommit=false;
								info=info+" BKash Charge Invoice Not Created. Org : "+org.getName();
							}
						}
						
						//========End BKash
						
						//============Invoice For BKash Agent =======
						if(isCommit && dbbl_agent_charge.compareTo(Env.ZERO) > 0) {
							int agentBankInv_ID=createInvoice(org_ID,dbblAgentChargeBP_ID,docDate,hrPeriod.getName()
									,bKashCharge_ID,dbbl_agent_charge, "Agent Banking Charge",0,Env.ZERO,chargeAmt_Prod_Cr_ID,0);

							if(agentBankInv_ID > 0) {
								if(agentBankInvMap.containsKey(parent_org_id))
								{
									ArrayList invlist=(ArrayList)agentBankInvMap.get(parent_org_id);;
									invlist.add(agentBankInv_ID);
									agentBankInvMap.put(parent_org_id,invlist);
								}
								else {
									ArrayList invlist=new ArrayList();
									invlist.add(agentBankInv_ID);
									agentBankInvMap.put(parent_org_id,invlist);
								}
							}
							else {
								isCommit=false;
								info=info+" Agent Banking Charge Invoice Not Created. Org : "+org.getName();
							}
						}
						
						//========End BKash
						
					}
				}
				}
				else
				{
					if(!hrPeriod.IsProvision()) {
						ArrayList invData=getBonusInvoiceData(org_IDs);
						for (int i = 0; i < invData.size(); i++)
						{
							Vector line = (Vector)invData.get(i);
							
							int org_ID=(Integer)line.get(0);							
							BigDecimal dbbl_amt=(BigDecimal)line.get(1);
							BigDecimal ibl_amt=(BigDecimal)line.get(2);
							BigDecimal bbl_amt=(BigDecimal)line.get(3);
							BigDecimal bkash_amt=(BigDecimal)line.get(4);
							BigDecimal cash_amt=(BigDecimal)line.get(5);
							BigDecimal total_amt=(BigDecimal)line.get(6);
							BigDecimal dbbl_agent_amount=(BigDecimal)line.get(7);
							BigDecimal bkash_charge=(BigDecimal)line.get(8);
							BigDecimal dbbl_agent_charge=(BigDecimal)line.get(9);
							BigDecimal bank_tax_amt=(BigDecimal)line.get(10); //====Added by Shusmita on 2022-09-28
							BigDecimal cash_tax_amt=(BigDecimal)line.get(11); //====Added by Shusmita on 2022-09-28
							BigDecimal ebl_amt=(BigDecimal)line.get(12);

							BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
							
							MOrg org= new MOrg(Env.getCtx(),org_ID,null);
							
							BigDecimal totalBank_amt=dbbl_amt.add(ibl_amt).add(bbl_amt).add(bkash_amt).add(ebl_amt);

							
							//===========For salary payable in Bank 
							if(isCommit && totalBank_amt.compareTo(Env.ZERO) > 0) {
								int salaryPayableInv_ID=createInvoice(org_ID,salaryPayableBP_ID,docDate,hrPeriod.getName()
										,salaryPayableCharge_ID,totalBank_amt, "Salary Payable For Bank Payment"
										,withHoldingTax_charge_ID,bank_tax_amt,salaryPayable_Prod_ID,withHoldingTax_Prod_ID
																	);
								
								if(salaryPayableInv_ID > 0) {
									if(salaryPayableInvMap.containsKey(org_ID))
									{
										ArrayList invlist=(ArrayList)salaryPayableInvMap.get(org_ID);;
										invlist.add(salaryPayableInv_ID);
										salaryPayableInvMap.put(org_ID,invlist);
									}
									else {
										ArrayList invlist=new ArrayList();
										invlist.add(salaryPayableInv_ID);
										salaryPayableInvMap.put(org_ID,invlist);
									}
								}
								else {
									isCommit=false;
									info=info+" Salary Payable Invoice Not Created. Org : "+org.getName();
								}
							}
							//===========For salary payable in Cash 
							if(isCommit && cash_amt.compareTo(Env.ZERO) > 0) {
								int salaryPayableCashInv_ID=createInvoice(org_ID,salaryPayableBP_ID,docDate,hrPeriod.getName()
																	,salaryPayableCharge_ID,cash_amt, "Salary Payable With Cash"
																	,withHoldingTax_charge_ID,cash_tax_amt,salaryPayable_Prod_ID,withHoldingTax_Prod_ID);
								
								if(salaryPayableCashInv_ID > 0) {
						
									if(cashInvMap.containsKey(org_ID))
									{
										ArrayList invlist=(ArrayList)cashInvMap.get(org_ID);;
										invlist.add(salaryPayableCashInv_ID);
										cashInvMap.put(org_ID,invlist);
									}
									else {
										ArrayList invlist=new ArrayList();
										invlist.add(salaryPayableCashInv_ID);
										cashInvMap.put(org_ID,invlist);
									}
								}
								else {
									isCommit=false;
									info=info+" Salary Payable Invoice Not Created. Org : "+org.getName();
								}
							}
							
							//============End Salary Payable
							
							//============Invoice For BKash Agent =======
							if(isCommit && bkash_charge.compareTo(Env.ZERO) > 0) {
								int bkashInv_ID=createInvoice(org_ID,bkashChargeBP_ID,docDate,hrPeriod.getName()
										,bKashCharge_ID,bkash_charge, "BKash Charge",0,Env.ZERO,chargeAmt_Prod_Cr_ID,0);

								if(bkashInv_ID > 0) {
									if(bkashInvMap.containsKey(org_ID))
									{
										ArrayList invlist=(ArrayList)bkashInvMap.get(org_ID);;
										invlist.add(bkashInv_ID);
										bkashInvMap.put(org_ID,invlist);
									}
									else {
										ArrayList invlist=new ArrayList();
										invlist.add(bkashInv_ID);
										bkashInvMap.put(org_ID,invlist);
									}
								}
								else {
									isCommit=false;
									info=info+" BKash Charge Invoice Not Created. Org : "+org.getName();
								}
							}
							
							//========End BKash
							
							//============Invoice For BKash Agent =======
							if(isCommit && dbbl_agent_charge.compareTo(Env.ZERO) > 0) {
								int agentBankInv_ID=createInvoice(org_ID,dbblAgentChargeBP_ID,docDate,hrPeriod.getName()
										,bKashCharge_ID,dbbl_agent_charge, "Agent Banking Charge",0,Env.ZERO,chargeAmt_Prod_Cr_ID,0);

								if(agentBankInv_ID > 0) {
									if(agentBankInvMap.containsKey(org_ID))
									{
										ArrayList invlist=(ArrayList)agentBankInvMap.get(org_ID);;
										invlist.add(agentBankInv_ID);
										agentBankInvMap.put(org_ID,invlist);
									}
									else {
										ArrayList invlist=new ArrayList();
										invlist.add(agentBankInv_ID);
										agentBankInvMap.put(org_ID,invlist);
									}
								}
								else {
									isCommit=false;
									info=info+" Agent Banking Charge Invoice Not Created. Org : "+org.getName();
								}
							}
							
						}

					}
				}
				
				//=========End
				
				//==============Create Payment and Allocation============
				int oldParentOrg_ID=0;
				
				String paymentDocument="";
				String invDocument="";
				String cashDocument="";
				String allocDocument="";
				String cashInvDocument="";
				
				for(int j=0;j<pstingData.size();j++) {
					Vector line = (Vector)pstingData.get(j);
					
					int parent_org_id=(Integer)line.get(0);
					String bankAcc=(String)line.get(1);
					int c_bankaccount_id=(Integer)line.get(2);
					BigDecimal salary_payable_amount=(BigDecimal)line.get(3);
					BigDecimal bkash_charge_amt=(BigDecimal)line.get(4);
					BigDecimal agentBanking_charge_amount=(BigDecimal)line.get(5);
					
					BigDecimal payable_chrg_amt=salary_payable_amount.add(bkash_charge_amt).add(agentBanking_charge_amount);

					MOrg org= new MOrg(Env.getCtx(),parent_org_id,null);
					
					if(pstingData.size() > 1) {
						if(j> 0 && oldParentOrg_ID!=parent_org_id) {
							if(isCommit) {	
								MOrg old_org= new MOrg(Env.getCtx(),oldParentOrg_ID,null);

								ArrayList invlist=(ArrayList)cashInvMap.get(oldParentOrg_ID);
								if(invlist != null) {
									for (int i=0; i<invlist.size(); i++)
									{										
										int invID=(Integer)invlist.get(i);
	
										MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());
										
										if(cashInvDocument.equals("")) {
											cashInvDocument=""+inv.getDocumentNo();
										}
										else {
											cashInvDocument=cashInvDocument+","+inv.getDocumentNo();
										}
									}
								}

								createdDoc_msg=createdDoc_msg +
										"<tr>" +
										"<td  colspan='3'><font size=-2>"+old_org.getName()+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+paymentDocument+"</font></td>" +
										//"<td  colspan='3'><font size=-2>"+cashDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+invDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+allocDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+cashInvDocument+"</font></td>" +
										"</tr>";
							}
						}
					}
					
					if(oldParentOrg_ID!=parent_org_id) {
						paymentDocument="";
						invDocument="";
						cashDocument="";
						allocDocument="";
						cashInvDocument="";
					}

					if(c_bankaccount_id > 0) {
						if(isCommit  && salary_payable_amount.compareTo(Env.ZERO) > 0) {
							int salaryPayablePay_ID=createPayment(parent_org_id,salaryPayableBP_ID,docDate,hrPeriod.getName()
									,c_bankaccount_id,salary_payable_amount, "Salary Payable");
							if(salaryPayablePay_ID > 0) {
								ArrayList invlist=(ArrayList)salaryPayableInvMap.get(parent_org_id);
								int alloc_ID=createAllocation(parent_org_id,salaryPayableBP_ID,docDate,hrPeriod.getName()
										,salaryPayablePay_ID,salary_payable_amount,"Salary Payable",invlist);
								if(alloc_ID <= 0) {
									isCommit=false;
									info=info+" Salary Payable Allocation Not Created. Org : "+org.getName();
								}
								else {
									MPayment pay= new MPayment(Env.getCtx(),salaryPayablePay_ID,get_TrxName());
									if(paymentDocument.equals("")) {
										paymentDocument=""+pay.getDocumentNo();
									}
									else {
										paymentDocument=paymentDocument+","+pay.getDocumentNo();
									}
									
									MAllocationHdr alloc= new MAllocationHdr(Env.getCtx(),alloc_ID,get_TrxName());
									if(allocDocument.equals("")) {
										allocDocument=""+alloc.getDocumentNo();
									}
									else {
										allocDocument=allocDocument+","+alloc.getDocumentNo();
									}
									for (int i=0; i<invlist.size(); i++)
									{										
										int invID=(Integer)invlist.get(i);

										MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());
										
										if(invDocument.equals("")) {
											invDocument=""+inv.getDocumentNo();
										}
										else {
											invDocument=invDocument+","+inv.getDocumentNo();
										}
									}									
								}

							}
							else {
								isCommit=false;
								info=info+" Salary Payable Payment Not Created. Org : "+org.getName();
							}
						}
						if(isCommit && bkash_charge_amt.compareTo(Env.ZERO) > 0) {
							int bkashPay_ID=createPayment(parent_org_id,bkashChargeBP_ID,docDate,hrPeriod.getName()
									,c_bankaccount_id,bkash_charge_amt, "BKash Charge");
							if(bkashPay_ID > 0) {
								ArrayList invlist=(ArrayList)bkashInvMap.get(parent_org_id);
								int alloc_ID=createAllocation(parent_org_id,bkashChargeBP_ID,docDate,hrPeriod.getName()
										,bkashPay_ID,bkash_charge_amt,"BKash Charge",invlist);
								if(alloc_ID <= 0) {
									isCommit=false;
									info=info+" BKash Charge Payment Allocation Not Created. Org : "+org.getName();
								}
								else {
									MPayment pay= new MPayment(Env.getCtx(),bkashPay_ID,get_TrxName());
									if(paymentDocument.equals("")) {
										paymentDocument=""+pay.getDocumentNo();
									}
									else {
										paymentDocument=paymentDocument+","+pay.getDocumentNo();
									}
									
									MAllocationHdr alloc= new MAllocationHdr(Env.getCtx(),alloc_ID,get_TrxName());
									if(allocDocument.equals("")) {
										allocDocument=""+alloc.getDocumentNo();
									}
									else {
										allocDocument=allocDocument+","+alloc.getDocumentNo();
									}
									for (int i=0; i<invlist.size(); i++)
									{										
										int invID=(Integer)invlist.get(i);

										MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());
										
										if(invDocument.equals("")) {
											invDocument=""+inv.getDocumentNo();
										}
										else {
											invDocument=invDocument+","+inv.getDocumentNo();
										}
									}									
								}
							}
							else {
								isCommit=false;
								info=info+" BKash Charge Payment Not Created. Org : "+org.getName();
							}
						}
						if(isCommit && agentBanking_charge_amount.compareTo(Env.ZERO) > 0) {
							int agentPay_ID=createPayment(parent_org_id,dbblAgentChargeBP_ID,docDate,hrPeriod.getName()
									,c_bankaccount_id,agentBanking_charge_amount, "Agent Banking Charge");
							if(agentPay_ID > 0) {
								ArrayList invlist=(ArrayList)agentBankInvMap.get(parent_org_id);
								int alloc_ID=createAllocation(parent_org_id,dbblAgentChargeBP_ID,docDate,hrPeriod.getName()
										,agentPay_ID,agentBanking_charge_amount,"Agent Banking Charge",invlist);
								if(alloc_ID <= 0) {
									isCommit=false;
									info=info+" Agent Banking Charge Payment Allocation Not Created. Org : "+org.getName();
								}
								else {
									MPayment pay= new MPayment(Env.getCtx(),agentPay_ID,get_TrxName());
									if(paymentDocument.equals("")) {
										paymentDocument=""+pay.getDocumentNo();
									}
									else {
										paymentDocument=paymentDocument+","+pay.getDocumentNo();
									}
									
									MAllocationHdr alloc= new MAllocationHdr(Env.getCtx(),alloc_ID,get_TrxName());
									if(allocDocument.equals("")) {
										allocDocument=""+alloc.getDocumentNo();
									}
									else {
										allocDocument=allocDocument+","+alloc.getDocumentNo();
									}
									for (int i=0; i<invlist.size(); i++)
									{										
										int invID=(Integer)invlist.get(i);

										MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());
										
										if(invDocument.equals("")) {
											invDocument=""+inv.getDocumentNo();
										}
										else {
											invDocument=invDocument+","+inv.getDocumentNo();
										}
									}									
								}
							}
							else {
								isCommit=false;
								info=info+" Agent Banking Charge Payment Not Created. Org : "+org.getName();
							}
						}
					}
					else {
						/*if(isCommit && salary_payable_amount.compareTo(Env.ZERO) > 0) {
							ArrayList invlist=(ArrayList)cashInvMap.get(parent_org_id);
							int salaryPayableCash_ID=createCashPayment(parent_org_id,salaryPayableBP_ID,docDate,hrPeriod.getName()
									,c_bankaccount_id,salary_payable_amount, "Salary Payable",invlist);
							if(salaryPayableCash_ID > 0) {
								MCash pay= new MCash(Env.getCtx(),salaryPayableCash_ID,get_TrxName());
								if(cashDocument.equals("")) {
									cashDocument=""+pay.getDocumentNo();
								}
								else {
									cashDocument=cashDocument+","+pay.getDocumentNo();
								}
								
								for (int i=0; i<invlist.size(); i++)
								{										
									int invID=(Integer)invlist.get(i);

									MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());
									
									if(invDocument.equals("")) {
										invDocument=""+inv.getDocumentNo();
									}
									else {
										invDocument=invDocument+","+inv.getDocumentNo();
									}
								}									
								
							}
							else {
								isCommit=false;
								info=info+" Salary Payable Cash Journal Not Created. Org : "+org.getName();
							}
						}*/
					}
					
					if(pstingData.size() > 1) {
						/*if(j> 0 && oldParentOrg_ID!=parent_org_id) {
							if(isCommit) {						
								createdDoc_msg=createdDoc_msg +
										"<tr>" +
										"<td  colspan='3'><font size=-2>"+org.getName()+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+paymentDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+cashDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+invDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+allocDocument+"</font></td>" +
										"</tr>";
							}
						}*/
						
						if(pstingData.size() == (j+1)) {
							if(isCommit) {		
								ArrayList invlist=(ArrayList)cashInvMap.get(parent_org_id);		
								if(invlist != null) {
									for (int i=0; i<invlist.size(); i++)
									{										
										int invID=(Integer)invlist.get(i);
	
										MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());
										
										if(cashInvDocument.equals("")) {
											cashInvDocument=""+inv.getDocumentNo();
										}
										else {
											cashInvDocument=cashInvDocument+","+inv.getDocumentNo();
										}
									}
								}
								createdDoc_msg=createdDoc_msg +
										"<tr>" +
										"<td  colspan='3'><font size=-2>"+org.getName()+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+paymentDocument+"</font></td>" +
										//"<td  colspan='3'><font size=-2>"+cashDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+invDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+allocDocument+"</font></td>" +
										"<td  colspan='3'><font size=-2>"+cashInvDocument+"</font></td>" +

										"</tr>";
							}
						}
					}
					else {
						if(isCommit) {	
							
							//==========CashInvDoc=====
							ArrayList invlist=(ArrayList)cashInvMap.get(parent_org_id);		
							if(invlist != null) {
								for (int i=0; i<invlist.size(); i++)
								{										
									int invID=(Integer)invlist.get(i);
	
									MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());
									
									if(cashInvDocument.equals("")) {
										cashInvDocument=""+inv.getDocumentNo();
									}
									else {
										cashInvDocument=cashInvDocument+","+inv.getDocumentNo();
									}
								}
							}
							//===
							createdDoc_msg=createdDoc_msg +
									"<tr>" +
									"<td  colspan='3'><font size=-2>"+org.getName()+"</font></td>" +
									"<td  colspan='3'><font size=-2>"+paymentDocument+"</font></td>" +
									//"<td  colspan='3'><font size=-2>"+cashDocument+"</font></td>" +
									"<td  colspan='3'><font size=-2>"+invDocument+"</font></td>" +
									"<td  colspan='3'><font size=-2>"+allocDocument+"</font></td>" +
									"<td  colspan='3'><font size=-2>"+cashInvDocument+"</font></td>" +

									"</tr>";
						}
					}
					
					oldParentOrg_ID=parent_org_id;


				}
				
				//=====================Update Payroll Posting Data
				
				if( isCommit != false)
				{
					String sql=" Update T_EmpSalaryPayable set processed='Y',ProcessingDate=now()\n" + 
							"\n" + 
							"Where HR_Period_ID = "+HR_Period_ID+" and processed='N' "
							+ " and AD_org_ID in ("+org_IDs+")" ;
					
					int a=DB.executeUpdate(sql,get_TrxName());
					
					if(a<=0){
						isCommit=false;
						info=info+" <br> T_EmpSalaryPayable not updated.";
					}
				}
				
				//==========End
				
				//=================Create Provision For Festival Bonus,Leave Encashment and Gratuity=============
				 createdDoc_msg=createdDoc_msg+"</table>";
				 createdDoc_msg=createdDoc_msg+"<table>";
			//	ArrayList provisionData=getPayrollProvision(org_IDs);
				
				/*
				 * Blocked by Shusmita on 2022-09-21
				 * 
				 * if(hrPeriod.IsProvision() && isCommit) {
					ArrayList provisionData=getPayrollProvision(org_IDs);				
					if(provisionData != null && provisionData.size() > 0) {
						
						//===============Insert Employee Provision History============
						ArrayList emp_provisionData=getPayrollProvisionEmpWise(org_IDs);
						for(int j=0;j<emp_provisionData.size();j++) {
							Vector line = (Vector)emp_provisionData.get(j);
							
							String emp_group=(String)line.get(0);						
							int hr_employee_id=(Integer)line.get(1);				
							int bp_id=(Integer)line.get(2);				
							int org_id=(Integer)line.get(3);	
							int month_days=(Integer)line.get(4);
							int service_year=(Integer)line.get(5);
							BigDecimal basic_salary=(BigDecimal)line.get(6);
							int hr_function_id=(Integer)line.get(7);
							int hr_functionLine_id=(Integer)line.get(8);
							int service_days=(Integer)line.get(9);
							BigDecimal t_leave_provision=(BigDecimal)line.get(10);
							BigDecimal t_bonus_provision=(BigDecimal)line.get(11);
							BigDecimal t_gratuity_provision=(BigDecimal)line.get(12);
							
							if(t_leave_provision != null && t_leave_provision.compareTo(Env.ZERO) != 0) {
								boolean isEmpProvisionCreated=createEmpPayrollProvision(hr_employee_id,bp_id,org_id,hr_function_id,hr_functionLine_id,"Leave Encashment"
										,emp_group,month_days,service_year,basic_salary,service_days,t_leave_provision);
								if(!isEmpProvisionCreated) {
									isCommit=false;
									info=info+" Employee Wise Provision Not Created.";
								}
							}
							if(t_bonus_provision != null && t_bonus_provision.compareTo(Env.ZERO) != 0) {
								boolean isEmpProvisionCreated=createEmpPayrollProvision(hr_employee_id,bp_id,org_id,hr_function_id,hr_functionLine_id,"Festival Bonus"
										,emp_group,month_days,service_year,basic_salary,service_days,t_bonus_provision);
								if(!isEmpProvisionCreated) {
									isCommit=false;
									info=info+" Employee Wise Provision Not Created.";
								}
							}
							if(t_gratuity_provision != null && t_gratuity_provision.compareTo(Env.ZERO) != 0) {
								boolean isEmpProvisionCreated=createEmpPayrollProvision(hr_employee_id,bp_id,org_id,hr_function_id,hr_functionLine_id,"Gratuity"
										,emp_group,month_days,service_year,basic_salary,service_days,t_gratuity_provision);
								if(!isEmpProvisionCreated) {
									isCommit=false;
									info=info+" Employee Wise Provision Not Created.";
								}
							}											
						}
						
						//===============End Insert Employee Provision History===========
						
						//===================Provision Journal Entry===============
						if(isCommit != false) {
							int provisionJournalBatch_ID=createProvision(provisionData);
							
							if(provisionJournalBatch_ID > 0) {
								
								MJournalBatch batch1=new MJournalBatch(Env.getCtx(),provisionJournalBatch_ID, get_TrxName());
								
								createdDoc_msg=createdDoc_msg+"</br><b><font size=1 color=blue>Provision Journal Batch : "+batch1.getDocumentNo()+"</font></b>";
	
							}
							else {
								isCommit=false;
								info=info+" Bonus/Leave/Gratuity Provision Journal Not Created.";
							}
						}
					}
				}*/

				//====End of creating provision
							
				if( isCommit != false)
				{
					 trx.commit();						
					 addOrder();

					 global_Info=createdDoc_msg;
					 FDialog.info(m_WindowNo, form, "Message", info + "\n" +global_Info );
					 //SessionManager.getAppDesktop().closeActiveWindow();
				}
				else
				{
				   System.out.println(":========Transaction rollbacking start=============");
					try{
						trx.rollback();
						info = info+" Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info );
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}	   
			}
		}
	    catch(Exception e)
		{
			e.printStackTrace();
			try{
				trx.rollback();
				info = info+" Transaction Rolled Back.Exception Found."+e.getMessage();
				FDialog.error(m_WindowNo, form, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());
		}
		finally
		{
			if(trx != null)
		     {
	        	trx.close();
	     		trx = null;
		     }
			set_TrxName(null);
		}	
	}
	
	private int createInvoice(int org_ID,int bp_ID,Timestamp docDate,String periodName,int charge_ID
				,BigDecimal invAmt, String invType, int withhold_charge_ID,BigDecimal withHoldTax_Amt
				,int salaryPayable_Prod_ID,int withHoldingTax_Prod_ID)
	{		
		boolean isInvCommit=true;
		int inv_ID=0;
		
		MOrg org= new MOrg(Env.getCtx(),org_ID,get_TrxName());
		
		MInvoice inv=new MInvoice(Env.getCtx(), 0, get_TrxName());
		inv.setAD_Org_ID(org_ID);
		inv.setIsSOTrx(false);
		inv.setC_BPartner_ID(bp_ID); 
		inv.setDateAcct(docDate);
		inv.setDateInvoiced(docDate);
		inv.setDescription("Payroll salary for the period: "+periodName+"|"+invType);
		inv.setDocStatus("DR");
		inv.setDocAction("CO");
		inv.setC_Currency_ID(322); //BDT
		inv.setC_DocType_ID(1000005); //AP Invoice
		if(!inv.save()) {
			isInvCommit=false;
			info=info+" Salary Payable Invoice Not Saved. Org : "+org.getName();
		}
		else {
			if(withhold_charge_ID > 0 && withHoldTax_Amt.compareTo(Env.ZERO) != 0) {
				invAmt=invAmt.add(withHoldTax_Amt.negate());
			}
			MInvoiceLineExt invl=new MInvoiceLineExt(Env.getCtx(), 0, get_TrxName());
			invl.setC_Invoice_ID(inv.getC_Invoice_ID());
			invl.setAD_Org_ID(org_ID);
			if(salaryPayable_Prod_ID > 0)
				invl.setM_Product_ID(salaryPayable_Prod_ID);
			else
				invl.setC_Charge_ID(charge_ID);
			invl.setQtyInvoiced(Env.ONE);
			invl.setQtyEntered(Env.ONE);
			invl.setPriceEntered(invAmt);
			invl.setPriceActual(invAmt);
			invl.setPriceList(invAmt);
			invl.setLineNetAmt(invAmt);
			//invl.setHR_Employee_Function_ID(hr_function_id);
			//invl.setUser1_ID(hr_functionLine_id);
			invl.setDescription("Payroll salary for the period: "+periodName);
			invl.setTDSexempted(true);
			invl.setVDSexempted(true);
			invl.setLine(10);

			if(!invl.save()) {
				isInvCommit=false;
				info=info+" "+invType+" Invoice Line Not Saved. Org : "+org.getName();
			}
			
			if(withhold_charge_ID > 0 && withHoldTax_Amt.compareTo(Env.ZERO) != 0) {
				MInvoiceLineExt w_invl=new MInvoiceLineExt(Env.getCtx(), 0, get_TrxName());
				w_invl.setC_Invoice_ID(inv.getC_Invoice_ID());
				w_invl.setAD_Org_ID(org_ID);
				//w_invl.setC_Charge_ID(withhold_charge_ID);
				
				if(withHoldingTax_Prod_ID > 0)
					w_invl.setM_Product_ID(withHoldingTax_Prod_ID);
				else
					w_invl.setC_Charge_ID(withhold_charge_ID);
				
				w_invl.setQtyInvoiced(Env.ONE);
				w_invl.setQtyEntered(Env.ONE);
				w_invl.setPriceEntered(withHoldTax_Amt);
				w_invl.setPriceActual(withHoldTax_Amt);
				w_invl.setPriceList(withHoldTax_Amt);
				w_invl.setLineNetAmt(withHoldTax_Amt);
				//invl.setHR_Employee_Function_ID(hr_function_id);
				//invl.setUser1_ID(hr_functionLine_id);
				w_invl.setDescription("Payroll salary for the period: "+periodName);
				w_invl.setTDSexempted(true);
				w_invl.setVDSexempted(true);
				w_invl.setLine(20);
				if(!w_invl.save()) {
					isInvCommit=false;
					info=info+" "+invType+" Invoice Line Not Saved For WithHolding Tax Payable. Org : "+org.getName();
				}
			}
		}
		if(isInvCommit !=false){
			boolean isProcessed=inv.processIt(inv.DOCACTION_Complete);
			if(isProcessed && isInvCommit !=false)
			{
				inv.setDocStatus("CO");
				boolean isInvSave=inv.save();
				if(isInvSave == false){
					isInvCommit=false;
					info=info+" "+invType+" Invoice Not Updated. Org : "+org.getName();
				}
			}
			else {
				isInvCommit=false;
				info=info+" "+invType+" Invoice Not Completed. Org : "+org.getName()+" "+inv.getProcessMsg();
			}
		}
		
		if(isInvCommit)
			inv_ID=inv.getC_Invoice_ID();
		
		return inv_ID;
	}
	
	private int createPayment(int parent_org_id,int bp_ID,Timestamp docDate,String periodName,int c_bankaccount_id
			,BigDecimal payAmt, String invType)
	{		
		boolean isPayCommit=true;
		int pay_ID=0;
		
		MOrg org= new MOrg(Env.getCtx(),parent_org_id,get_TrxName());
		
		MBankAccount bac= new MBankAccount (Env.getCtx(),c_bankaccount_id,get_TrxName());
		

		MPayment pay=new MPayment(Env.getCtx(), 0, get_TrxName());
		pay.setAD_Org_ID(bac.getAD_Org_ID()); // parent_org_id);
		pay.setC_BankAccount_ID(c_bankaccount_id);
		pay.setPayAmt(payAmt);
		//pay.setC_Invoice_ID(invoice_id);
		pay.setC_BPartner_ID(bp_ID); 
		pay.setDateAcct(docDate);
		pay.setDateTrx(docDate);
		pay.setDescription("Payroll salary for the period: "+periodName);
		pay.setC_Currency_ID(322); //BDT
		pay.setC_DocType_ID(1000009); //AP payment
		pay.setIsReceipt(false);
		if(!pay.save()) {
			isPayCommit=false;
			info=info+" "+invType+" Payment Not Saved. Org : "+org.getName();
		}
		else {
			boolean isProcessed=false;
			if(isPayCommit !=false){
				isProcessed=pay.processIt(pay.DOCACTION_Complete);
				if(isProcessed && isPayCommit !=false)
				{
					pay.setDocStatus("CO");
					boolean isPaySave=pay.save();
					if(isPaySave == false){
						isPayCommit=false;
						info=info+" "+invType+" Payment Not Updated. Org : "+org.getName();
					}
				}
				else {
					isPayCommit=false;
					info=info+" "+invType+" Payment Not Completed. Org : "+org.getName()+" "+pay.getProcessMsg();
				}
			}
		}
		
		if(isPayCommit)
			pay_ID=pay.getC_Payment_ID();
		
		return pay_ID;
	}
	
	private int createCashPayment(int parent_org_id,int bp_ID,Timestamp docDate,String periodName,int c_bankaccount_id
			,BigDecimal payAmt, String invType,ArrayList invList)
	{		
		boolean isPayCommit=true;
		int pay_ID=0;
		
		int c_cashbook_id = getcashbook_ID(parent_org_id);
		
		MOrg org= new MOrg(Env.getCtx(),parent_org_id,get_TrxName());
		
		MCash cash=new MCash(Env.getCtx(), 0, get_TrxName());
		cash.setAD_Org_ID(parent_org_id);
		cash.setC_CashBook_ID(c_cashbook_id);
		cash.setName("salary for the period: "+periodName);
		cash.set_ValueOfColumn("C_BPartner_ID",bp_ID); //cash.setC_BPartner_ID(bp_ID); 
		cash.setDateAcct(docDate);
		cash.setStatementDate(docDate);
		cash.setDescription("Payroll salary for the period: "+periodName);
		
		if(!cash.save()) {
			isPayCommit=false;
			info=info+" "+invType+" Cash Journal Not Saved. Org : "+org.getName();
		}
		else
		{
			int lineNo = 10;
			for (int i=0; i<invList.size()&&isPayCommit; i++)
			{										
				int invID=(Integer)invList.get(i);

				MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());

				BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				
				MCashLine cashline = new MCashLine(cash);
				cashline.setCashType("I");
				cashline.setC_Currency_ID(322); //BDT
				cashline.setC_Invoice_ID(invID);
				cashline.setInvoice (inv);
				cashline.setDescription("Payroll salary for the period: "+periodName);
				
				cashline.setLine(lineNo);
				cashline.setAmount(inv.getGrandTotal().negate());
				
				if(!cashline.save()) {
					isPayCommit=false;
					info=info+" "+invType+" Cash Journal Line Not Saved. Org : "+org.getName();
				}
				else {
					lineNo = lineNo + 10;	
				}
			}
			
			if(isPayCommit)
			{
		        boolean isProcessed = cash.processIt(MCash.ACTION_Complete); 
		        if(isProcessed && isPayCommit !=false)
				{
		        	cash.setDocStatus("CO");
					boolean isPaySave=cash.save();
					if(isPaySave == false){
						isPayCommit=false;
						info=info+" "+invType+" Cash Journal Not Updated. Org : "+org.getName();
					}
				}
		        else
		        {
		        	isPayCommit=false;
		        	info=info+" "+invType+" Cash Journal Not Completed. Org : "+org.getName();
		        }
			}
		}

		if(isPayCommit)
			pay_ID=cash.getC_Cash_ID();
		
		return pay_ID;
	}
	
	private int createAllocation(int parent_org_id,int bp_ID,Timestamp docDate,String periodName,int c_payment_id
			,BigDecimal paidAmt, String invType, ArrayList invList)
	{		
		boolean isPayCommit=true;
		
		boolean isHeaderSave=false;
		MAllocationHdr alloc=null;
		int allocationHeader_ID=0;
		
		//MOrg org= new MOrg(Env.getCtx(),parent_org_id,get_TrxName());
		MPayment pay= new MPayment(Env.getCtx(),c_payment_id,get_TrxName());
		MOrg org= new MOrg(Env.getCtx(),pay.getAD_Org_ID(),get_TrxName());


		for (int i=0; i<invList.size()&&paidAmt.compareTo(Env.ZERO)>0 ; i++)
		{										
			int invID=(Integer)invList.get(i);

			MInvoice inv= new MInvoice(Env.getCtx(),invID,get_TrxName());

			BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));

			BigDecimal payamt=unallocatedAmt;
			BigDecimal writeOffAmt=Env.ZERO; 
			
			if(payamt.compareTo(Env.ZERO) <= 0){
				continue;
			}
		
			if(payamt.compareTo(paidAmt) >= 0){
				payamt = paidAmt;
				paidAmt=Env.ZERO;
			}
			else{
				paidAmt=paidAmt.subtract(payamt);
			}
			
			BigDecimal overUnderAmt=unallocatedAmt.subtract(payamt);
			
			/*if((overUnderAmt.abs()).compareTo(Env.ONE) < 0){
				writeOffAmt=overUnderAmt;
				overUnderAmt=Env.ZERO;
			}*/
			
			if(!isHeaderSave &&  isPayCommit !=false){ 
				alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
				alloc.setAD_Org_ID(pay.getAD_Org_ID()); //parent_org_id
				//alloc.setAD_Org_ID(inv.getAD_Org_ID());
				alloc.setC_Currency_ID(322); //BDT
				alloc.setDateAcct(docDate);
				alloc.setDateTrx(docDate);
				boolean isAllocSave=alloc.save();
				if(isAllocSave){
					isHeaderSave=true;
					allocationHeader_ID=alloc.getC_AllocationHdr_ID();
				}
				else{
					info=info+" "+invType+" Allocation header not saved. Org : "+org.getName();
					isPayCommit=false;
				}
			}
			
			if(isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0 && isPayCommit !=false){
				MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
				aLine.setAD_Org_ID(inv.getAD_Org_ID());
				aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
				aLine.setC_BPartner_ID(inv.getC_BPartner_ID());
				aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
				aLine.setDateTrx(docDate);	
				aLine.setC_Payment_ID(c_payment_id);
				aLine.setAmount(payamt.negate());
				aLine.setWriteOffAmt(writeOffAmt.negate());
				aLine.setOverUnderAmt(overUnderAmt.negate());
				if(!aLine.save()){
					info=info+" "+invType+" Allocation Line not saved. Org : "+org.getName();
					isPayCommit=false;
				}
			}
		}
		
		if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && isPayCommit){
			String docstatus=alloc.completeIt();
			if(docstatus.equals(alloc.DOCSTATUS_Completed)){
				alloc.setDocStatus(docstatus);
				if(!alloc.save()){
					info=info+" "+invType+" Allocation header not updated. Org : "+org.getName();
					isPayCommit=false;
				}
			}
			else{
				info=info+" "+invType+" Allocation not completed. Org : "+org.getName()+" "+alloc.getProcessMsg();
				isPayCommit=false;
			}
		}
		
		
		return allocationHeader_ID;
	}
	
	private boolean createEmpPayrollProvision(int emp_ID,int bp_ID,int org_id,int hr_function_id,int hr_functionLine_id,String type
			,String emp_group,int month_days,int service_year,BigDecimal basic_salary,int service_days,BigDecimal amount)

	{		
		boolean isEmpProvisionCommit=true;
		MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,get_TrxName());
		MOrg org= new MOrg (Env.getCtx(),org_id,get_TrxName());

		if(amount.compareTo(Env.ZERO) != 0) {
			X_T_PayrollProvision pv= new X_T_PayrollProvision (Env.getCtx(),0,get_TrxName());
			pv.setAD_Org_ID(org_id);
			pv.setHR_Period_ID(HR_Period_ID);
			pv.setC_Period_ID(hrPeriod.getC_Period_ID());
			pv.setC_BPartner_ID(bp_ID);
			pv.setHR_Employee_ID(emp_ID);
			pv.setHR_Employee_Function_ID(hr_function_id);
			pv.setHR_Employee_FunctionLine_ID(hr_functionLine_id);
			pv.setemp_group(emp_group);
			pv.setprovision_type(type);
			pv.setservice_days(service_days);
			pv.setservice_year(service_year);
			pv.setbasic_salary(basic_salary);
			pv.setAmount(amount);
			
			if(!pv.save()) {
				isEmpProvisionCommit=false;
				info=info+" Employee Wise Payroll Provision Not Saved. Org : "+org.getName()+" Type : "+type;
			}											
		}							
		
		return isEmpProvisionCommit;
	}
	
	private int createProvision(ArrayList provisionData)
	{		
		boolean isJournalCommit=true;
		
		boolean isBtachCreated=false;
		MJournalBatch batch=null;
		boolean isJournalCreated = false;
		MJournal journal=null;
		int jline=10;
		
		int batch_ID=0;
		
		MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,null);
		Timestamp docDate=new Timestamp(System.currentTimeMillis());
		
		int provisionPayableAcct_ID = getProvisionPayableAcct_ID(provisionPayable_Element);
		int gratuityProvPayable_ID = getProvisionPayableAcct_ID(gratuityProvPayable_Element);

		int m_leaveEncash_Provision_Element_ID = getProvisionPayableAcct_ID(m_leaveEncash_Provision_Element);
		int nm_leaveEncash_Provision_Element_ID = getProvisionPayableAcct_ID(nm_leaveEncash_Provision_Element);		
		
		int m_festBonus_Provision_Element_ID = getProvisionPayableAcct_ID(m_festBonus_Provision_Element);
		int nm_festBonus_Provision_Element_ID = getProvisionPayableAcct_ID(nm_festBonus_Provision_Element);
		
		int m_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(m_gratuity_Provision_Element);
		int nm_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(nm_gratuity_Provision_Element);


		HashMap provisionMap=new HashMap ();
		
		for(int j=0;j<provisionData.size();j++) {
			Vector line = (Vector)provisionData.get(j);
			
			/*int org_id=(Integer)line.get(0);
			int hr_function_id=(Integer)line.get(1);
			int hr_functionLine_id=(Integer)line.get(2);
			int account_id =(Integer)line.get(3);
			BigDecimal amount=(BigDecimal)line.get(4);
			int parent_org_id=(Integer)line.get(5);
			String provision_type=(String)line.get(6);*/
			
			int parent_org_id=(Integer)line.get(0);				
			
			//BigDecimal t_provision=t_leave_provision.add(t_bonus_provision).add(t_gratuity_provision);

			//String key=parent_org_id+"-"+provision_type;
			int key=parent_org_id;

			if(provisionMap.containsKey(key))
			{
				ArrayList invlist=(ArrayList)provisionMap.get(key);;
				invlist.add(line); 
				provisionMap.put(key,invlist);
			}
			else {
				ArrayList invlist=new ArrayList();
				invlist.add(line);
				provisionMap.put(key,invlist);
			}
		}
		
		Iterator iterator = provisionMap.keySet().iterator(); 
		while( iterator. hasNext() )
		{
			//String key = (String)iterator.next();
			int parentOrg_ID =(Integer)iterator.next();
			/*String prov_type="";
			
			if(key.contains("-")) {
				String splitKey[] =key.split("-");
				parentOrg_ID=Integer.parseInt(splitKey[0]);
				prov_type=splitKey[1];
			}*/
		
			ArrayList provisionData_list=(ArrayList)provisionMap.get(parentOrg_ID);
			//BigDecimal total_provision_amount=Env.ZERO;
			
			BigDecimal total_leave_provision_amount=Env.ZERO;
			BigDecimal total_fest_provision_amount=Env.ZERO;
			BigDecimal total_gratuity_provision_amount=Env.ZERO;
			MOrg porg= new MOrg(Env.getCtx(),parentOrg_ID,null);

			String linedesc="";
			int provPayableAcct_ID=0;
			
			/*if(prov_type.equals("7001")) {
				linedesc="7001_Eid Bonus ";
				provPayableAcct_ID=provisionPayableAcct_ID;
			}
			else if(prov_type.equals("7002")) {
				linedesc="7002_Annual Leave Compensation ";
				provPayableAcct_ID=provisionPayableAcct_ID;
			}
			else if(prov_type.equals("Gratuity")) {
				linedesc="Gratuity ";
				provPayableAcct_ID=gratuityProvPayable_ID;
			}*/
			
			for(int j=0;j<provisionData_list.size();j++) {
				Vector line = (Vector)provisionData_list.get(j);
				
				/*int org_id=(Integer)line.get(0);
				int hr_function_id=(Integer)line.get(1);
				int hr_functionLine_id=(Integer)line.get(2);
				int account_id =(Integer)line.get(3);
				BigDecimal amount=(BigDecimal)line.get(4);
				int parent_org_id=(Integer)line.get(5);*/
				
				int parent_org_id=(Integer)line.get(0);				
				int org_id=(Integer)line.get(1);
				int hr_function_id=(Integer)line.get(2);
				int hr_functionLine_id=(Integer)line.get(3);
				BigDecimal m_leave_provision=(BigDecimal)line.get(4);
				BigDecimal nm_leave_provision=(BigDecimal)line.get(5);
				BigDecimal m_bonus_provision=(BigDecimal)line.get(6);
				BigDecimal nm_bonus_provision=(BigDecimal)line.get(7);
				BigDecimal m_gratuity_provision=(BigDecimal)line.get(8);
				BigDecimal nm_gratuity_provision=(BigDecimal)line.get(9);						
				/*BigDecimal t_leave_provision=(BigDecimal)line.get(10);
				BigDecimal t_bonus_provision=(BigDecimal)line.get(11);
				BigDecimal t_gratuity_provision=(BigDecimal)line.get(12);*/

				//total_provision_amount=total_provision_amount.add(amount);
			
				MOrg org= new MOrg(Env.getCtx(),org_id,null);
				
				//MElementValue ev = new MElementValue(Env.getCtx(), account_id, null);
				
				//==============Create GL Journal For Provision======
				if(!isBtachCreated && isJournalCommit) {
					batch=new MJournalBatch(Env.getCtx(), 0, get_TrxName());
					batch.setAD_Org_ID(parent_org_id);
					batch.setC_Period_ID(hrPeriod.getC_Period_ID());
					batch.setDateAcct(hrPeriod.getEndDate());
					batch.setDateDoc(docDate);
					batch.setDescription("Bonus/Leave/Gratuity Provision for the period: "+hrPeriod.getName());
					
					batch.setPostingType("A"); //Actual
					batch.setDocStatus("DR");
					batch.setDocAction("CO");
					batch.setGL_Category_ID(1000000); //standard
					batch.setC_Currency_ID(322); //BDT
					batch.setC_DocType_ID(1000001); //GL Journal Batch
					if(!batch.save()) {
						isJournalCommit=false;
						info=info+" Journal Batch Not Saved. Org : "+porg.getName();
					}
					else {
						isBtachCreated=true;
						global_Info=global_Info+" Provision Journal Batch : "+batch.getDocumentNo();
					}
				}
				
				if(!isJournalCreated && isBtachCreated && isJournalCommit && batch != null && batch.getGL_JournalBatch_ID() > 0 ) {
					journal=new MJournal(Env.getCtx(), 0, get_TrxName());
					journal.setGL_JournalBatch_ID(batch.getGL_JournalBatch_ID());
					journal.setAD_Org_ID(parent_org_id); //parentOrg_ID
					journal.setC_Period_ID(hrPeriod.getC_Period_ID());
					journal.setDateAcct(hrPeriod.getEndDate());
					journal.setDateDoc(docDate);
					journal.setDescription("Bonus/Leave/Gratuity Provision for the period: "+hrPeriod.getName());
					
					journal.setC_AcctSchema_ID(1000000);
					journal.setC_ConversionType_ID(114);
					journal.setDocStatus("DR");
					journal.setDocAction("CO");
					journal.setPostingType("A"); //Actual
					journal.setGL_Category_ID(1000000); //standard
					journal.setC_Currency_ID(322); //BDT
					journal.setC_DocType_ID(1000000); //GL Journal Batch
					if(!journal.save()) {
						isJournalCommit=false;
						info=info+" Journal Not Saved. Org : "+org.getName();
					}		
					else {
						isJournalCreated=true;
					}
				}
				
				//================Annual Leave Encashment=================
				if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& m_leave_provision.compareTo(Env.ZERO) != 0) {
					linedesc="7002_Annual Leave Compensation for management ";
					boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),m_leave_provision,hr_functionLine_id
											,m_leaveEncash_Provision_Element_ID,jline,org_id,linedesc);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_leave_provision_amount=total_leave_provision_amount.add(m_leave_provision);
						jline=jline+10;
					}
				}
				
				if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& nm_leave_provision.compareTo(Env.ZERO) != 0) {
					linedesc="7002_Annual Leave Compensation for non-management ";
					boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),nm_leave_provision,hr_functionLine_id
											,nm_leaveEncash_Provision_Element_ID,jline,org_id,linedesc);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_leave_provision_amount=total_leave_provision_amount.add(nm_leave_provision);
						jline=jline+10;
					}
				}
				
				//====================Festival Bonus=====================
				if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& m_bonus_provision.compareTo(Env.ZERO) != 0) {
					linedesc="7001_Eid Bonus for management ";
					boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),m_bonus_provision,hr_functionLine_id
											,m_festBonus_Provision_Element_ID,jline,org_id,linedesc);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_fest_provision_amount=total_fest_provision_amount.add(m_bonus_provision);
						jline=jline+10;
					}
				}
				
				if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& nm_bonus_provision.compareTo(Env.ZERO) != 0) {
					linedesc="7001_Eid Bonus for non-management ";
					boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),nm_bonus_provision,hr_functionLine_id
											,nm_festBonus_Provision_Element_ID,jline,org_id,linedesc);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_fest_provision_amount=total_fest_provision_amount.add(nm_bonus_provision);
						jline=jline+10;
					}
				}
				
				//====================Gratuity=====================
				if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& m_gratuity_provision.compareTo(Env.ZERO) != 0) {
					linedesc="Gratuity for management ";
					boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),m_gratuity_provision,hr_functionLine_id
											,m_gratuity_Provision_Element_ID,jline,org_id,linedesc);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_gratuity_provision_amount=total_gratuity_provision_amount.add(m_gratuity_provision);
						jline=jline+10;
					}
				}
				
				if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& nm_gratuity_provision.compareTo(Env.ZERO) != 0) {
					linedesc="Gratuity for non-management ";
					boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),nm_gratuity_provision,hr_functionLine_id
											,nm_gratuity_Provision_Element_ID,jline,org_id,linedesc);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_gratuity_provision_amount=total_gratuity_provision_amount.add(nm_gratuity_provision);
						jline=jline+10;
					}
				}
								
				/*if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& amount.compareTo(Env.ZERO) != 0) {
					MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
					journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
					journalLine.setAD_Org_ID(org_id);
					journalLine.setDateAcct(hrPeriod.getEndDate());
					//journalLine.setHR_Employee_Function_ID(hr_function_id);
					journalLine.setUser1_ID(hr_functionLine_id);
					journalLine.setDescription(linedesc+" Provision for the period: "+hrPeriod.getName());
					journalLine.setC_Currency_ID(322); //BDT
					journalLine.setC_ConversionType_ID(114);
					journalLine.setAccount_ID(account_id);
					journalLine.setLine(jline);
					if(amount.compareTo(Env.ZERO) > 0)
					{
						journalLine.setAmtAcctDr(amount);
						journalLine.setAmtSourceDr(amount);
					}
					else if(amount.compareTo(Env.ZERO) < 0)
					{
						journalLine.setAmtAcctCr(amount.abs());
						journalLine.setAmtSourceCr(amount.abs());
					}

					if(!journalLine.save()) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName();
					}		
					else {
						total_provision_amount=total_provision_amount.add(amount);
						jline=jline+10;
					}									
				}	*/						
			}

			/*if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
					&& total_provision_amount.compareTo(Env.ZERO) != 0) {
				MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
				journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
				journalLine.setAD_Org_ID(parentOrg_ID);
				journalLine.setDateAcct(hrPeriod.getEndDate());
				//journalLine.setHR_Employee_Function_ID(hr_function_id);
				//journalLine.setUser1_ID(hr_functionLine_id);
				journalLine.setDescription(linedesc+" Provision for the period: "+hrPeriod.getName());
				journalLine.setC_Currency_ID(322); //BDT
				journalLine.setC_ConversionType_ID(114);
				journalLine.setAccount_ID(provPayableAcct_ID);
				journalLine.setLine(jline);
				if(total_provision_amount.compareTo(Env.ZERO) < 0)
				{
					journalLine.setAmtAcctDr(total_provision_amount);
					journalLine.setAmtSourceDr(total_provision_amount);
				}
				else if(total_provision_amount.compareTo(Env.ZERO) > 0)
				{
					journalLine.setAmtAcctCr(total_provision_amount.abs());
					journalLine.setAmtSourceCr(total_provision_amount.abs());
				}

				if(!journalLine.save()) {
					isJournalCommit=false;
					info=info+" Journal Line Not Saved.";
				}
				else {
					jline=jline+10;
				}	
			}*/
			
			//================Annual Leave Encashment=================
			if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
					&& total_leave_provision_amount.compareTo(Env.ZERO) != 0) {
				linedesc="7002_Annual Leave Compensation ";
				boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),total_leave_provision_amount.negate(),0
										,provisionPayableAcct_ID,jline,parentOrg_ID,linedesc);
				if(!isJlineCreated) {
					isJournalCommit=false;
					info=info+" Journal Line Not Saved. Org : "+porg.getName()+" "+linedesc;
				}
				else {
					jline=jline+10;
				}
			}
			
			//====================Festival Bonus=====================
			if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
					&& total_fest_provision_amount.compareTo(Env.ZERO) != 0) {
				linedesc="7001_Eid Bonus ";
				boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),total_fest_provision_amount.negate(),0
										,provisionPayableAcct_ID,jline,parentOrg_ID,linedesc);
				if(!isJlineCreated) {
					isJournalCommit=false;
					info=info+" Journal Line Not Saved. Org : "+porg.getName()+" "+linedesc;
				}
				else {
					jline=jline+10;
				}
			}
			
			//====================Gratuity=====================
			if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
					&& total_gratuity_provision_amount.compareTo(Env.ZERO) != 0) {
				linedesc="Gratuity for management ";
				boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),total_gratuity_provision_amount.negate(),0
										,gratuityProvPayable_ID,jline,parentOrg_ID,linedesc);
				if(!isJlineCreated) {
					isJournalCommit=false;
					info=info+" Journal Line Not Saved. Org : "+porg.getName()+" "+linedesc;
				}
				else {
					jline=jline+10;
				}
			}

		}

		//=================Complete Journal Batch
		
		if(isBtachCreated && isJournalCommit && batch != null && batch.getGL_JournalBatch_ID() > 0 ) 
		{
			boolean isProcessed=batch.processIt(batch.DOCACTION_Complete);
			if(!isProcessed) {
				isJournalCommit=false;
				info=info+" Journal Batch Not Completed."+batch.getProcessMsg();
			}
			else {
				batch.setDocStatus(batch.DOCSTATUS_Completed);
				batch.setDocAction(batch.DOCACTION_Close);
				if(!batch.save()) {
					isJournalCommit=false;
					info=info+" Journal Batch Not Updated.";
				}
			}
		}
		//===================
		
		if(isJournalCommit)
			batch_ID=batch.getGL_JournalBatch_ID();
		
		return batch_ID;
	}
	
	private boolean createProvisionJournalLine(int GL_Journal_ID,BigDecimal amount,int hr_functionLine_id,int account_id,int jline,int org_id
			,String linedesc)
	{		
		boolean isJournalLineCommit=true;
		MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,get_TrxName());
		MOrg org= new MOrg (Env.getCtx(),org_id,get_TrxName());

		if(amount.compareTo(Env.ZERO) != 0) {
			MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
			journalLine.setGL_Journal_ID(GL_Journal_ID);
			journalLine.setAD_Org_ID(org_id);
			journalLine.setDateAcct(hrPeriod.getEndDate());
			//journalLine.setHR_Employee_Function_ID(hr_function_id);
			if(hr_functionLine_id > 0)
				journalLine.setUser1_ID(hr_functionLine_id);
			journalLine.setDescription(linedesc+" Provision for the period: "+hrPeriod.getName());
			journalLine.setC_Currency_ID(322); //BDT
			journalLine.setC_ConversionType_ID(114);
			journalLine.setAccount_ID(account_id);
			journalLine.setLine(jline);
			if(amount.compareTo(Env.ZERO) > 0)
			{
				journalLine.setAmtAcctDr(amount);
				journalLine.setAmtSourceDr(amount);
			}
			else if(amount.compareTo(Env.ZERO) < 0)
			{
				journalLine.setAmtAcctCr(amount.abs());
				journalLine.setAmtSourceCr(amount.abs());
			}

			if(!journalLine.save()) {
				isJournalLineCommit=false;
				info=info+" Journal Line Not Saved. Org : "+org.getName();
			}		
			else {
				jline=jline+10;
			}									
		}							
		
		return isJournalLineCommit;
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
	
	private ArrayList getBonusInvoiceData(String p_AD_Org_ID) 
	{
		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		sql = " Select 	parent_org(p.ad_org_id) as parent_org_id"+
				"	,sum(case when b.name ilike '%Dutch bangla%' and b.name not ilike '%Agent Banking%' then coalesce(PayAmt,0) else 0 end ) dbbl_amount \n" + 
				//"	,sum(case when b.name ilike '%Islami Bank%' then coalesce(PayAmt,0) else 0 end ) Ibl_amount \n" +  //==blocked on 02-06-25 by Shusmita
				"	,sum(case when b.name ilike '%Standard Chartered Bank%' then coalesce(PayAmt,0) else 0 end ) scbl_amount \n" +  //==Added on 02-06-25 by Shusmita
				"	,sum(case when b.name ilike '%BRAC Bank%' then coalesce(PayAmt,0) else 0 end ) bbl_amount \n" + 
				"	,sum(case when b.name ilike '%bKash%' then coalesce(PayAmt,0) else 0 end ) bkash_amount \n" + 
				"	,sum(case when b.name is null then coalesce(PayAmt,0) else 0 end ) cash_amount \n" + 
				"	,sum(coalesce(PayAmt,0)) total_amount	\n" + 
				"	,sum(case when b.name ilike '%Dutch bangla%' and b.name ilike '%Agent Banking%' then coalesce(PayAmt,0) else 0 end ) dbbl_agent_amount \n" + 
				"	,sum(case when b.name ilike '%bKash%' then charge_amt else 0 end ) bkash_charge \n" + 
				"	,sum(case when b.name ilike '%Dutch bangla%' and payroll_payType ilike '%AgentBanking%' then charge_amt else 0 end ) dbbl_agent_charge \n" + 
				"	,sum(case when b.name is not null then coalesce(taxAmt,0) else 0 end) bank_tax_amt \n" + 
				"	,sum(case when b.name is null then coalesce(taxAmt,0) else 0 end) cash_tax_amt \n" + 
				"	,sum(case when b.name ilike '%Easten Bank%' then coalesce(PayAmt,0) else 0 end ) ebl_amount \n" +  //==Added on 07-10-26 by Shusmita


				"\n" + 
				"FROM    T_EmpSalaryPayable p     \n" + 
				"	Left JOIN C_BankAccount bac ON (p.C_BankAccount_ID = bac.C_BankAccount_ID)     \n" + 
				"	Left JOIN C_Bank b ON (b.C_Bank_ID = bac.C_Bank_ID)     \n" + 
				"\n" + 
				"WHERE 	HR_Period_ID = "+HR_Period_ID+" and processed='N'\n" + 
				" and p.AD_org_ID in ("+p_AD_Org_ID+")"+
				"\n" + 
				"group by parent_org_id"
				+ " order by parent_org_id ";

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				
				line.add(rs.getInt(1)); //parent_org_id
				line.add(rs.getBigDecimal(2)); // dbbl_amount
				line.add(rs.getBigDecimal(3)); // Ibl_amount
				line.add(rs.getBigDecimal(4)); // bbl_amount
				line.add(rs.getBigDecimal(5)); // bkash_amount
				line.add(rs.getBigDecimal(6)); // cash_amount
				line.add(rs.getBigDecimal(7)); // total_amount
				line.add(rs.getBigDecimal(8)); // dbbl_agent_amount
				line.add(rs.getBigDecimal(9)); // bkash_charge
				line.add(rs.getBigDecimal(10)); // dbbl_agent_charge
				line.add(rs.getBigDecimal(11)); // bank_tax_amt
				line.add(rs.getBigDecimal(12)); // cash_tax_amt
				line.add(rs.getBigDecimal(13)); // ebl_amt

				confirmOrglist.add(line);

			}
			//rs.close();
			//pstmt.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return confirmOrglist;
	} 
	
	private ArrayList getPaymentData(String p_AD_Org_ID)
	{
		ArrayList alldata=new ArrayList();
				
		
		String sql=" Select parent_org(p.ad_org_id)  parent_org_id " //bac.ad_org_id as 2022-10-10
				//+ " case when p.C_BankAccount_ID  <= 0 or p.C_BankAccount_ID is null then (p.ad_org_id) else bac.ad_org_id end as parent_org_id "
				+ ",b.name||'-'||bac.accountno as bankAcc\n" + 
				"	,p.C_BankAccount_ID ,sum(coalesce(PayAmt,0)) as payable_amt\n" + 
				/*"	--,sum(coalesce(charge_amt,0)) as charge_amt\n" + 
				"	--,sum(case when b.name ilike '%Dutch bangla%' and payroll_payType ilike '%AgentBanking%' then coalesce(amount,0) else 0 end ) dbbl_amount \n" + 
				"	--,sum(case when b.name ilike '%Islami Bank%' then coalesce(amount,0) else 0 end ) Ibl_amount \n" + 
				"	--,sum(case when b.name ilike '%BRAC Bank%' then coalesce(amount,0) else 0 end ) bbl_amount \n" + 
				"	--,sum(case when b.name ilike '%bKash%' then coalesce(amount,0) else 0 end ) bkash_amount \n" + 
				"	--,sum(case when b.name is null then coalesce(amount,0) else 0 end ) cash_amount \n" + 
				"	--,sum(case when b.name ilike '%Dutch bangla%' and b.name ilike '%Agent Banking%' then coalesce(amount,0) else 0 end ) dbbl_agent_amount \n" + 
				"	--,sum(coalesce(amount,0)) total_amount	\n" + */
				"	,sum(case when b.name ilike '%bKash%' then coalesce(charge_amt,0) else 0 end ) bkash_charge \n" + 
				"	,sum(case when b.name ilike '%Dutch bangla%' and payroll_payType ilike '%AgentBanking%' then coalesce(charge_amt,0) else 0 end ) dbbl_agent_charge\n" + 
				"\n" + 
				"\n" + 
				"FROM    T_EmpSalaryPayable p     \n" + 
				"	JOIN C_BankAccount bac ON (p.C_BankAccount_ID = bac.C_BankAccount_ID)     \n" + 
				"	JOIN C_Bank b ON (b.C_Bank_ID = bac.C_Bank_ID)     \n" + 
				"\n" + 
				"WHERE 	HR_Period_ID = "+HR_Period_ID+" and processed='N' \n" + 
				" and p.AD_org_ID in ("+p_AD_Org_ID+")"+
				"\n" + 
				"group by parent_org_id,p.C_BankAccount_ID,bankAcc "+
				"\n" + 
				" order by parent_org_id,bankAcc "
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int parent_org_id=rs.getInt(1);
				String bankAcc=(String)rs.getString(2);
				int c_bankaccount_id=rs.getInt(3);
				BigDecimal salary_payable_amount=rs.getBigDecimal(4);
				BigDecimal bkash_charge_amt=rs.getBigDecimal(5);
				BigDecimal agentBanking_charge_amount=rs.getBigDecimal(6);

				Vector line = new Vector();
				line.add(parent_org_id);
				line.add(bankAcc);
				line.add(c_bankaccount_id);
				line.add(salary_payable_amount);
				line.add(bkash_charge_amt);
				line.add(agentBanking_charge_amount);
				
				alldata.add(line);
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
		return alldata; //line;
	}
	
	
	private int getAlreadyProcessedData(int p_AD_Org_ID)
	{
		int org_id=0;		
		String sql=" select distinct ad_org_id from T_EmpSalaryPayable "
				+ " where processed='Y' and hr_period_id="+HR_Period_ID+"\n"
				+ " and AD_Org_ID = "+p_AD_Org_ID;
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				org_id=rs.getInt(1);				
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
		return org_id; 
	}
	
	private int getProvisionPayableAcct_ID(String value)
	{
		int payableAcct_ID=0;
		int clientID=Env.getAD_Client_ID(Env.getCtx());

		String sql ="Select C_ElementValue_ID from C_ElementValue"
				+ " where ad_client_id="+clientID+" and value like '"+value+"' "
				;
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				payableAcct_ID=rs.getInt(1);				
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
		return payableAcct_ID; 
	}
	
	private int getSalaryPayableCharge_ID(String value)
	{
		int payableAcct_ID=0;
		int clientID=Env.getAD_Client_ID(Env.getCtx());

		String sql ="Select C_Charge_ID from C_Charge "
				+ " where ad_client_id="+clientID+" and name like '"+value+"' "
				;
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				payableAcct_ID=rs.getInt(1);				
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
		return payableAcct_ID; 
	}
	
	//=================Added by Shusmita on 2022-01-26 to add service product in GL Journal
	private int getServiceProd_ID(String value)
	{
		int payableAcct_ID=0;
		int clientID=Env.getAD_Client_ID(Env.getCtx());

		String sql ="Select M_Product_ID from M_Product "
				+ " where productType='S' "
				+ " and ad_client_id="+clientID+" and value like '"+value+"' "
				;
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				payableAcct_ID=rs.getInt(1);				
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
		return payableAcct_ID; 
	}
	
	private int getpayableBP_ID(String value)
	{
		int payableBP_ID=0;
		int clientID=Env.getAD_Client_ID(Env.getCtx());

		String sql ="Select C_BPartner_ID from C_BPartner"
				+ " where ad_client_id="+clientID+" and value like '"+value+"' "
				;
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				payableBP_ID=rs.getInt(1);				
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
		return payableBP_ID; 
	}
	
	private int getcashbook_ID(int org_ID)
	{
		int C_CashBook_ID=0;
		int clientID=Env.getAD_Client_ID(Env.getCtx());

		String sql ="SELECT C_CashBook_ID,Name from C_CashBook "
				+ " where isactive = 'Y' and AD_Org_ID="+org_ID
				+ " and ad_client_id="+clientID
				;
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				C_CashBook_ID=rs.getInt(1);				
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
		return C_CashBook_ID; 
	}

	
	/**
	 * 	for Delete Seals order
	 *	@param source JCheckBox 
	 */
	
	private void cmd_selectionOrder (Object source)
	{
		if(source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				Checkbox cb = (Checkbox)m_selectionList.get(i);
				cb.setSelected(allSelectField.isChecked());
			}
		}
	}
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList deleteList = new ArrayList();
	private void addOrderLine (int sl,Vector line)
	{
		productColRow =productRows.newRow();
		
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		int parent_org_id=(Integer)line.get(0);
		int org_ID = (Integer)line.get(1);
		String org_name = (String)line.get(2);
		BigDecimal dbbl_amt=(BigDecimal)line.get(3);
		BigDecimal ibl_amt=(BigDecimal)line.get(4);
		BigDecimal bbl_amt=(BigDecimal)line.get(5);
		BigDecimal bkash_amt=(BigDecimal)line.get(6);
		BigDecimal cash_amt=(BigDecimal)line.get(7);
		BigDecimal total_amt=(BigDecimal)line.get(8);
		BigDecimal dbbl_agent_amount=(BigDecimal)line.get(9);
		BigDecimal bkash_charge=(BigDecimal)line.get(10);
		BigDecimal dbbl_agent_charge=(BigDecimal)line.get(11);
		BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
		BigDecimal ebl_amt=(BigDecimal)line.get(14);

		MOrg org= new MOrg(Env.getCtx(),org_ID,null);

		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		productColRow.appendCellChild(new Label(""+org.getName()),5);
		productColRow.appendCellChild(new Label(""+dbbl_amt.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+ibl_amt.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+bbl_amt.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+ebl_amt.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+bkash_amt.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+dbbl_agent_amount.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+cash_amt.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+total_amt.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+bkash_charge.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+dbbl_agent_charge.setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+total_amt_charge.setScale(2, BigDecimal.ROUND_HALF_UP)),2);

	}
	
	
	private int  getDocType_ID(int AD_Org_ID){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int docType_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append(
				"SELECT C_DocType_ID FROM C_DocType WHERE AD_Client_ID="+AD_Client_ID
				+" and name like 'Standard Order' and isActive='Y' ");

		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				docType_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return docType_ID;
	}	
	
	private ArrayList getPayrollProvision(String p_AD_Org_ID)
	{
		ArrayList provdata=new ArrayList();
		
		/*String sql= " Select 	emp_Org_id,hr_employee_function_id,hr_employee_functionline_id,conceptacct_id"
				+ ",amount::numeric(30,10) as amount\n" + 
			"	,parent_org(emp_Org_id) as parentOrg_ID ,conceptvalue  \n" + 
			"from     \n" + 
			"(   \n" + 
			"Select 	emp_Org_id,hr_employee_function_id,hr_employee_functionline_id,conceptacct as conceptacct_id \n" + 
			"	,'D' as accountsign,sum(amt) as amount,'P' as datatype,conceptvalue  \n" + 
			"from  \n" + 
			"(  \n" + 
			"Select 	employee_group,t.hr_Employee_id,org,emp_Org_id,sum(get_basic) as basic_amount,  \n" + 
			"	hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2,  \n" + 
			"	case 	when conceptvalue='7002' then sum(((get_basic/2)/365)*diff_month)  \n" + 
			"		when conceptvalue='7001' then sum(((get_basic*2)/365)*diff_month)\n" + 
			"		when conceptvalue='Gratuity' then\n" + 
			"		sum\n" + 
			"		(case 	when diff_year < 10 then ((get_basic/365)*diff_month)\n" + 
			"			when diff_year >=10 then (((get_basic*1.5)/365)*diff_month)\n" + 
			"		end\n" + 
			"		)   \n" + 
			"	end as amt  	\n" + 
			" \n" + 
			"From  \n" + 
			"(  \n" + 
			"SELECT  employee_group,P.hr_employee_id,diff_month,diff_year,get_basic,org,  \n" + 
			"	hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2,  \n" + 
			"	emp_Org_id  \n" + 
			"FROM  \n" + 
			"(  \n" + 
			"SELECT 	employee_group,P.hr_employee_id,P.emp_Org_id,diff_days as diff_month,diff_year,  \n" + 
			"	(case when presentsalary is not null  then presentsalary else current_basic_amount end ) as get_basic,  \n" + 
			"	(select distinct name from ad_org where (ad_org_id=P.emp_Org_id) and isactive='Y' AND ad_org_id !=0) as org,  \n" + 
			"	hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2   \n" + 
			" \n" + 
			"FROM  \n" + 
			"(\n" + 
			"SELECT  e.hr_employee_id,e.c_bpartner_id"
			//+ " ,e.ad_org_id"
			+" ,(case when e.org_id is not null then e.org_id else e.ad_org_id end) as emp_Org_id \n"
			+ " ,e.name,e.startdate \n" + 
			"	,case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') then 'Non Management' else 'Management' end as employee_group	\n" + 
			"	,case when (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate then  \n" + 
			"	(select ((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date -  \n" + 
			"	(case when (select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate then  \n" + 
			"	(select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date else e.startdate end)::date+1)) end as diff_days,  \n" + 
			" \n" + 
			"	date_part('year',age((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12),e.startdate-Interval '1 day')) as diff_year,  \n" + 
			" \n" + 
			"	(select sum(ab.amount) from hr_attribute ab where ab.hr_concept_id=(select hr_concept_id from hr_concept where type='B' and isactive='Y')  \n" + 
			"	and ab.c_bpartner_id=e.c_bpartner_id) as current_basic_amount,  \n" + 
			" \n" + 
			"	fn.hr_employee_function_id,fn.function as empfunction,ef.hr_employee_functionline_id,   \n" + 
			"	ef.value||'-'||ef.department as functiondept,c.concept as concept,c.conceptvalue as conceptvalue,  \n" + 
			"	case when e.hr_employee_group='MT' then c.user1_id when e.hr_employee_group='NM' then c.user2_id end as conceptacct,  \n" + 
			"	case when e.hr_employee_group='MT' then c.userelement1_id when e.hr_employee_group='NM' then c.userelement2_id end as conceptacct2  \n" + 
			" \n" + 
			"FROM 	hr_employee e  \n" + 
			"	left join hr_employee_functionline ef on(e.hr_employee_functionline_id=ef.hr_employee_functionline_id)  \n" + 
			"	join hr_employee_function fn on(ef.hr_employee_function_id=fn.hr_employee_function_id)  \n" + 
			"	join hr_attribute att on(e.hr_employee_id=att.hr_employee_id)  \n" + 
			"	JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID)\n" + 
			"   \n" + 
			"	Join	\n" + 
			"	(Select * from\n" + 
			"	(\n" + 
			"	Select 	c.hr_concept_ID,c.name as concept,c.value as conceptvalue\n" + 
			"		,ca.user1_id , ca.user2_id\n" + 
			"		,ca.userelement1_id,ca.userelement2_id\n" + 
			"		\n" + 
			"	from 	hr_concept c \n" + 
			"		join HR_Concept_Acct ca on(c.HR_Concept_ID=ca.HR_Concept_ID)\n" + 
			"		\n" + 
			"	where c.value in ('7001','7002') \n" + 
			"	) a\n" + 
			"	union all\n" + 
			"	(\n" + 
			"	Select 	1 as hr_concept_ID,'Gratuity' as concept,'Gratuity' as conceptvalue\n" + 
			"		,(Select C_ElementValue_ID from C_ElementValue where value='60010501') as user1_id \n" + 
			"		,(Select C_ElementValue_ID from C_ElementValue where value='60011501') as user2_id\n" + 
			"		,(Select C_ElementValue_ID from C_ElementValue where value='20012001') as userelement1_id \n" + 
			"		,(Select C_ElementValue_ID from C_ElementValue where value='20012001') as userelement2_id	\n" + 
			"	)\n" + 
			"	)c on (att.hr_concept_id=c.hr_concept_id or c.hr_concept_id = 1)\n" + 
			"	\n" + 
			" \n" + 
			"WHERE 	(e.ad_org_id in ("+p_AD_Org_ID+") or e.org_id in ("+p_AD_Org_ID+"))\n" + 
			"	AND e.ad_org_id !=0 and e.isactive='Y'  \n" + 
			" 	AND (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate\n" + 
			" \n" + 
			"GROUP BY employee_group,e.hr_employee_id,e.c_bpartner_id,emp_Org_id,fn.hr_employee_function_id,fn.function,ef.hr_employee_functionline_id \n" + 
			"	,concept,conceptvalue,conceptacct,conceptacct2\n" + 
			"ORDER BY employee_group    \n" + 
			") P  \n" + 
			"Left join  \n" + 
			"(  \n" + 
			"SELECT h.hr_employee_id,max(coalesce((presentsalary+incrementamount),0)) as presentsalary,max(servicedate) servicedate  \n" + 
			"FROM 	hr_history h  \n" +
			" Join hr_employee e on (e.hr_employee_ID=h.hr_employee_ID) \n "+
			"WHERE 	h.type='N' and processed='Y' and h.isactive='Y'  \n" + 
			" and (e.ad_org_id in ("+p_AD_Org_ID+") \n"
					+ "or e.org_id in ("+p_AD_Org_ID+") \n"
							+ ")\n" + 
			//"	and h.ad_org_id in ("+p_AD_Org_ID+") \n" + 
			"	AND (h.servicedate between (select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)  \n" + 
			"	and (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12))  \n" + 
			"GROUP BY h.hr_employee_id  \n" + 
			") M on (M.hr_employee_id = P.hr_employee_id)  \n" + 
			") as p  \n" + 
			"GROUP BY org,employee_group,P.emp_Org_id,diff_month,P.hr_employee_id,diff_year,get_basic,hr_employee_function_id,empfunction \n" + 
			"	,hr_employee_functionline_id,functiondept,concept,conceptvalue,conceptacct,conceptacct2   \n" + 
			") as t  \n" + 
			"GROUP BY org,employee_group,t.hr_Employee_id,emp_Org_id,hr_employee_function_id,empfunction,hr_employee_functionline_id \n" + 
			"	,functiondept,concept,conceptvalue,conceptacct,conceptacct2   \n" + 
			") as p  \n" + 
			"group by emp_Org_id,hr_employee_function_id,hr_employee_functionline_id,conceptacct,conceptvalue\n" + 
			") as p  \n"+
			" where coalesce(amount,0) > 0 "
			//"order by datatype"
			;*/
		
		String sql= " Select 	parent_org(emp_Org_id) as parentOrg_ID,emp_Org_id,hr_employee_function_id,hr_employee_functionline_id\n" + 
				"	,sum(case when employee_group='Management' then coalesce(leave_provision,0) else 0 end)::numeric(30,10) m_leave_provision\n" + 
				"	,sum(case when employee_group='Non Management' then coalesce(leave_provision,0) else 0 end)::numeric(30,10) nm_leave_provision\n" + 
				"	,sum(case when employee_group='Management' then coalesce(bonus_provision,0) else 0 end)::numeric(30,10) m_bonus_provision\n" + 
				"	,sum(case when employee_group='Non Management' then coalesce(bonus_provision,0) else 0 end)::numeric(30,10) nm_bonus_provision\n" + 
				"	,sum(case when employee_group='Management' then coalesce(gratuity_provision,0) else 0 end)::numeric(30,10) m_gratuity_provision\n" + 
				"	,sum(case when employee_group='Non Management' then coalesce(gratuity_provision,0) else 0 end)::numeric(30,10) nm_gratuity_provision\n" + 
				"	,sum(coalesce(leave_provision,0))::numeric(30,10) leave_provision\n" + 
				"	,sum(coalesce(bonus_provision,0))::numeric(30,10) bonus_provision\n" + 
				"	,sum(coalesce(gratuity_provision,0))::numeric(30,10) gratuity_provision\n" + 
				"	\n" + 
				"From\n" + 
				"(\n" + 
				"SELECT  employee_group,P.hr_employee_id,P.emp_Org_id,diff_days as diff_month,diff_year,\n" + 
				"	current_basic_amount as get_basic,\n" + 
				"	(select distinct name from ad_org where (ad_org_id=P.emp_Org_id) and isactive='Y' AND ad_org_id !=0) as org,\n" + 
				"	hr_employee_function_id,empfunction,hr_employee_functionline_id,functiondept,service_days,prev_service_days\n" + 
				"	,((current_basic_amount/2)/365)*diff_days as leave_provision,((current_basic_amount*2)/365)*diff_days as bonus_provision\n" + 
				"	,(case	when diff_year < 10 then (current_basic_amount/365::numeric)*service_days::numeric \n" + 
				"		when diff_year >=10 then ((current_basic_amount*1.5)/365::numeric)*service_days::numeric \n" + 
				"	 end )  - (Select coalesce(sum(amount),0) \n" + 
				"	 from 	T_PayrollProvision pv\n" + 
				"		Join HR_Period prd on (prd.HR_Period_ID = pv.HR_Period_ID)\n" + 
				"	 where 	prd.endDate<(select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12) \n" + 
				"		and provision_type='Gratuity' and C_BPartner_ID=P.c_bpartner_id\n" + 
				"	)  \n" + 
				/*"	-(case	when diff_year < 10 then (current_basic_amount/365::numeric)*prev_service_days::numeric \n" + 
				"		when diff_year >=10 then ((current_basic_amount*1.5)/365::numeric)*prev_service_days::numeric \n" + 
				"	 end ) "+*/
				" as gratuity_provision\n" + 
				"\n" + 
				"\n" + 
				"From\n" + 
				"(\n" + 
				"SELECT  e.hr_employee_id,e.c_bpartner_id,(case when e.org_id is not null then e.org_id else e.ad_org_id end) as emp_Org_id,e.name,e.startdate\n" + 
				"	,case when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') then 'Non Management' else 'Management' end as employee_group\n" + 
				"\n" + 
				"	,case when (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate then\n" + 
				"	(select ((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date -\n" + 
				"	(case when (select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate then\n" + 
				"	(select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date else e.startdate end)::date+1)) end as diff_days\n" + 
				"\n" + 
				"	,date_part('year',age((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12),e.startdate-Interval '1 day')) as diff_year\n" + 
				"\n" + 
				"	,coalesce((select coalesce(ab.amount,0) from hr_attribute ab where ab.hr_concept_id=1000000 and ab.c_bpartner_id=e.c_bpartner_id),0) as current_basic_amount\n" + 
				"\n" + 
				"	,fn.hr_employee_function_id,fn.function as empfunction,ef.hr_employee_functionline_id,ef.value||'-'||ef.department as functiondept\n" + 
				"\n" + 
				"	,((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date - e.startdate::date+1) as service_days\n" + 
				"	,(((select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date - 1) - e.startdate::date+1) as prev_service_days\n" + 
				"\n" + 
				"FROM    hr_employee e\n" + 
				"	join hr_employee_functionline ef on(e.hr_employee_functionline_id=ef.hr_employee_functionline_id)\n" + 
				"	join hr_employee_function fn on(ef.hr_employee_function_id=fn.hr_employee_function_id)\n" + 
				"	JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID)\n" + 
				"	\n" + 
				"WHERE  e.ad_org_id !=0 and e.status in('IP', 'PT')  \n" + 
				"  	AND coalesce((select coalesce(ab.amount,0) from hr_attribute ab where ab.hr_concept_id=1000000 and ab.c_bpartner_id=e.c_bpartner_id),0) > 0  \n"+
				"	AND (e.ad_org_id in ("+p_AD_Org_ID+") or e.org_id in ("+p_AD_Org_ID+"))\n" + 
				"	and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214 \n" +  //===exclude Kazi media Ltd
				"	AND (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate\n" + 
				"\n" + 
				"GROUP BY employee_group,e.hr_employee_id,e.c_bpartner_id,emp_Org_id,fn.hr_employee_function_id,fn.function,ef.hr_employee_functionline_id\n" + 
				"	\n" + 
				"ORDER BY employee_group\n" + 
				") P\n" + 
				")l\n" + 
				"group by emp_Org_id,hr_employee_function_id,hr_employee_functionline_id\n" + 
				"order by emp_Org_id,hr_employee_function_id,hr_employee_functionline_id"
				+ " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				/*int org_id=rs.getInt(1);
				int hr_function_id=rs.getInt(2);
				int hr_functionLine_id=rs.getInt(3);
				int account_id=rs.getInt(4);				
				BigDecimal amount=rs.getBigDecimal(5);
				//int ptype=rs.getInt(6);				
				int parentOrg_id=rs.getInt(6);				
				String conceptValue=rs.getString(7);				

				Vector line = new Vector();
				line.add(org_id);
				line.add(hr_function_id);
				line.add(hr_functionLine_id);
				line.add(account_id);
				line.add(amount);			
				//line.add(ptype);			
				line.add(parentOrg_id);		
				line.add(conceptValue);	*/		

				int parentOrg_id=rs.getInt(1);				
				int org_id=rs.getInt(2);
				int hr_function_id=rs.getInt(3);
				int hr_functionLine_id=rs.getInt(4);
				BigDecimal m_leave_provision=rs.getBigDecimal(5);
				BigDecimal nm_leave_provision=rs.getBigDecimal(6);
				BigDecimal m_bonus_provision=rs.getBigDecimal(7);
				BigDecimal nm_bonus_provision=rs.getBigDecimal(8);
				BigDecimal m_gratuity_provision=rs.getBigDecimal(9);
				BigDecimal nm_gratuity_provision=rs.getBigDecimal(10);
				
				BigDecimal t_leave_provision=rs.getBigDecimal(11);
				BigDecimal t_bonus_provision=rs.getBigDecimal(12);
				BigDecimal t_gratuity_provision=rs.getBigDecimal(13);
				
				Vector line = new Vector();
				line.add(parentOrg_id);
				line.add(org_id);
				line.add(hr_function_id);
				line.add(hr_functionLine_id);
				line.add(m_leave_provision);
				line.add(nm_leave_provision);			
				line.add(m_bonus_provision);		
				line.add(nm_bonus_provision);	
				line.add(m_gratuity_provision);		
				line.add(nm_gratuity_provision);	
				line.add(t_leave_provision);	
				line.add(t_bonus_provision);		
				line.add(t_gratuity_provision);	
				provdata.add(line);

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
		return provdata; //line;
	}
	
	private ArrayList getPayrollProvisionEmpWise(String p_AD_Org_ID)
	{
		ArrayList provdata=new ArrayList();
		
		String sql= 
				"SELECT  employee_group,P.hr_employee_id,P.c_bpartner_id,P.emp_Org_id,diff_days as diff_month,diff_year,\n" + 
				"	current_basic_amount as get_basic,\n" + 
				//"	(select distinct name from ad_org where (ad_org_id=P.emp_Org_id) and isactive='Y' AND ad_org_id !=0) as org,\n" + 
				"	hr_employee_function_id,hr_employee_functionline_id,service_days "+
				//",empfunction,functiondept,prev_service_days\n" + 
				"	,((current_basic_amount/2)/365)*diff_days as leave_provision,((current_basic_amount*2)/365)*diff_days as bonus_provision\n" + 
				"	,(case	when diff_year < 10 then (current_basic_amount/365::numeric)*service_days::numeric \n" + 
				"		when diff_year >=10 then ((current_basic_amount*1.5)/365::numeric)*service_days::numeric \n" + 
				"	 end ) - (Select coalesce(sum(amount),0) \n" + 
				"	 from 	T_PayrollProvision pv\n" + 
				"		Join HR_Period prd on (prd.HR_Period_ID = pv.HR_Period_ID)\n" + 
				"	 where 	prd.endDate<(select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12) \n" + 
				"		and provision_type='Gratuity' and C_BPartner_ID=P.c_bpartner_id\n" + 
				"	)  as gratuity_provision\n" + 
				"\n" + 
				"\n" + 
				"From\n" + 
				"(\n" + 
				"SELECT  e.hr_employee_id,e.c_bpartner_id,(case when e.org_id is not null then e.org_id else e.ad_org_id end) as emp_Org_id,e.name,e.startdate\n" + 
				"	,case when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') then 'Non Management' else 'Management' end as employee_group\n" + 
				"\n" + 
				"	,case when (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate then\n" + 
				"	(select ((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date -\n" + 
				"	(case when (select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate then\n" + 
				"	(select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date else e.startdate end)::date+1)) end as diff_days\n" + 
				"\n" + 
				"	,date_part('year',age((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12),e.startdate-Interval '1 day')) as diff_year\n" + 
				"\n" + 
				"	,coalesce((select coalesce(ab.amount,0) from hr_attribute ab where ab.hr_concept_id=1000000 and ab.c_bpartner_id=e.c_bpartner_id),0) as current_basic_amount\n" + 
				"\n" + 
				"	,fn.hr_employee_function_id,fn.function as empfunction,ef.hr_employee_functionline_id,ef.value||'-'||ef.department as functiondept\n" + 
				"\n" + 
				"	,((select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date - e.startdate::date+1) as service_days\n" + 
				"	,(((select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date - 1) - e.startdate::date+1) as prev_service_days\n" + 
				"\n" + 
				"FROM    hr_employee e\n" + 
				"	join hr_employee_functionline ef on(e.hr_employee_functionline_id=ef.hr_employee_functionline_id)\n" + 
				"	join hr_employee_function fn on(ef.hr_employee_function_id=fn.hr_employee_function_id)\n" + 
				"	JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID)\n" + 
				"	\n" + 
				"WHERE  e.ad_org_id !=0 and e.status in('IP', 'PT')  \n" + 
				"  	AND coalesce((select coalesce(ab.amount,0) from hr_attribute ab where ab.hr_concept_id=1000000 and ab.c_bpartner_id=e.c_bpartner_id),0) > 0  \n"+
				"	AND (e.ad_org_id in ("+p_AD_Org_ID+") or e.org_id in ("+p_AD_Org_ID+"))\n" + 
				"	and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214 \n" +  //===exclude Kazi media Ltd
				"	AND (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate\n" + 
				"\n" + 
				"GROUP BY employee_group,e.hr_employee_id,e.c_bpartner_id,emp_Org_id,fn.hr_employee_function_id,fn.function,ef.hr_employee_functionline_id\n" + 
				"	\n" + 
				"ORDER BY employee_group\n" + 
				") P\n" 
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{		
				String emp_group=rs.getString(1);				
				int hr_employee_id=rs.getInt(2);				
				int bp_id=rs.getInt(3);				
				int org_id=rs.getInt(4);
				int month_days=rs.getInt(5);
				int service_year=rs.getInt(6);
				BigDecimal basic_salary=rs.getBigDecimal(7);
				int hr_function_id=rs.getInt(8);
				int hr_functionLine_id=rs.getInt(9);
				int service_days=rs.getInt(10);
				BigDecimal t_leave_provision=rs.getBigDecimal(11);
				BigDecimal t_bonus_provision=rs.getBigDecimal(12);
				BigDecimal t_gratuity_provision=rs.getBigDecimal(13);
				
				Vector line = new Vector();
				line.add(emp_group);
				line.add(hr_employee_id);
				line.add(bp_id);
				line.add(org_id);
				line.add(month_days);
				line.add(service_year);			
				line.add(basic_salary);		
				line.add(hr_function_id);	
				line.add(hr_functionLine_id);	
				line.add(service_days);			
				line.add(t_leave_provision);	
				line.add(t_bonus_provision);		
				line.add(t_gratuity_provision);	
				provdata.add(line);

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
		return provdata; //line;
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

}