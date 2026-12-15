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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.sysnova.model.X_T_EmpSalaryPayable;
import org.sysnova.model.X_T_PayrollProvision;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.MHRPeriod;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WCreatePayrollPostingData extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCreatePayrollPostingData.class);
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
	
	private Groupbox grpHeaderPanel = new Groupbox();
	Panel headerPanel = new Panel();
	
	
	private ArrayList orgList = new ArrayList();
	HashMap provmap=new HashMap();

	int AD_Org_ID = 0;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private Label totalOrgLabel = new Label("Total Org");
	private Label totalOrgField = new Label("");

	private Label selectedOrgLabel = new Label("Total Selected Org");
	private Label selectedOrgField = new Label("");

	private String m_trxName = null;
	String salaryPayable_Element="20052006"; //Payable to Employees
	String chargeAmt_Element_Dr="60011001" ;//60011001_Wages & Allowances //09Apr25  60012002"; // Other Personnel Expenses-Reimbursement
	String chargeAmt_Element_Cr="20052007"; // Accrued Expenditure
	String fractionAdjust_Element="60012007";  //Decimal Rounding Expenses−Payroll
	String fractionAdjust_Function="Human Resources";  
	String fractionAdjust_FunctionLine="Compensation and Benefits (C&B)";

	String validPeriod_startDate="2021-07-01"; //====To display HR Payroll Period
	
	String provisionPayable_Element = "20052008"; //20052008-Provision for Expenses
	String gratuityProvPayable_Element = "20012001"; //20012001-Provision for Gratuity
	String m_leaveEncash_Provision_Element = "60010101";//60010101_Salaries & Allowances //Changed from on 2025-04-10 by Shusmita "60010106"; //60010106-Salaries-Leave Encashment for management
	String nm_leaveEncash_Provision_Element = "60011001"; //60011001_Wages & Allowances //Changed from on 2025-04-10 by Shusmita "60011006"; // 60011006-Wages-Leave Encashment for non-management
	String m_festBonus_Provision_Element = "60010101"; //60010101_Salaries & Allowances //Changed from on 2025-04-10 by Shusmita "60010105"; // 60010105-Salaries-Festival Bonus for management
	String nm_festBonus_Provision_Element = "60011001";//60011001_Wages & Allowances //Changed from on 2025-04-10 by Shusmita "60011005"; // 60011005-Wages-Festival Bonus for non-management
	String m_gratuity_Provision_Element = "60010501";//===Changed from "60010101" to "60010501" ; //60010101_Salaries & Allowances //Changed from on 2025-04-10 by Shusmita "60010501"; //60010501-Salaries-Gratuity for management
	String nm_gratuity_Provision_Element = "60011501" ; //Changed from "60011001" to "60011501";//60011001_Wages & Allowances //Changed from on 2025-04-10 by Shusmita "60011501"; // 60011501-Wages-Gratuity for non-management
	
	String withHoldingTax_Element="20052001"; 
	String empAdvPayment_Element = "10052503"; //=====10052503-Advance -Salary & Benefits ==Added on 2023-01-22 by Shusmita
	
	String fest_provisionPayable_Prod = "s1673"; //s1673-Provision for Festival Bonus
	String leave_provisionPayable_Prod = "s1674"; //s1674-Provision for Leave Encashment
	String gratuity_provisionPayable_Prod = "s1636"; //s1636-Provision for Gratuity
	
	String m_leaveEncash_Provision_Prod = "s1065"; //60010106-Salaries-Leave Encashment for management
	String nm_leaveEncash_Provision_Prod = "s1076"; // s1076-Wages-Leave Encashment for non-management
	String m_festBonus_Provision_Prod = "s1064"; // s1064-Salaries-Festival Bonus for management
	String nm_festBonus_Provision_Prod = "s1075"; // s1075-Wages-Festival Bonus for non-management
	String m_gratuity_Provision_Prod = "s1069"; //60010501-Salaries-Gratuity for management
	String nm_gratuity_Provision_Prod = "s1080"; // s1080-Wages-Gratuity for non-management
	
	String salaryPayable_Prod="s1657"; //s1657-Payable to Employees
	String chargeAmt_Prod_Cr="s1713"; //s1713-Accrued Expenditure-Agent Banking Charge
	
	String chargeAmt_Prod_Dr="s1078"; //s1078_Wages-Other Allowance

	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WCreatePayrollPostingData() {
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
							
			}	
			addOrder();	
		}
		else if (name.equals("HR_Period_ID")){
			HR_Period_ID=0;
			if(value !=null)
			{
				pPeriodField.setValue(value);
				HR_Period_ID = ((Integer)value).intValue();			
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
				false, "AD_Org_ID in (Select distinct parent_org(ad_org_id) from AD_Org) and AD_Org_ID != 1000214 " );
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//MLookup hrPeriodL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 1000251, DisplayType.TableDir);
		MLookup hrPeriodL = MLookupFactory.//get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
				get (Env.getCtx(),m_WindowNo,2163, DisplayType.TableDir,
						Env.getLanguage(Env.getCtx()), "HR_Period_ID", 0,
				false, "isActive='Y' and startDate >= cast('"+validPeriod_startDate+"' as date)" );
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
		row1.appendCellChild(pPeriodField.getComponent(),3);		

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);	
		
		row1.appendCellChild(totalOrgLabel,1);
		row1.appendCellChild(totalOrgField,1);	
		totalOrgField.setStyle("font-weight: bold;color:blue");

		row1.appendCellChild(selectedOrgLabel,1);
		row1.appendCellChild(selectedOrgField,1);	
		selectedOrgField.setStyle("font-weight: bold;color:green");

	}
	
	/**
	 * 	Get Array of payroll period
	 *	@return locators
	 */
	private KeyNamePair[] getPayrollPeriod(String wareHouseId)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+" SELECT HR_Period_ID,name  FROM  HR_Period " +
					" WHERE  isActive='Y' and AD_Client_ID = "+AD_Client_ID
					+" ORDER BY name";
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getPayrollPeriod
	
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
		grptotalPanel.setStyle("height:80%;width:100%;");// overflow:auto"); position:absolute;
		form.appendChild(grptotalPanel);
				
		confirmPanel.setStyle("height:30px; width:12.5%;top:93%; position:absolute; right:2%;overflow:auto");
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
			ext= " and (p.ad_org_id="+AD_Org_ID+" or e.org_id = "+AD_Org_ID
					+" or (parent_org((case when e.org_id is not null then e.org_id else p.ad_org_id end)) ="+AD_Org_ID+"))";
		}

		sql = " Select 	emp_Org_id\n" + 
				"	,count(distinct hr_C_BPartner_ID) as total_emp\n" + 
				"	,count(distinct (case when emp_type='NM' then hr_C_BPartner_ID end)) as NM_emp\n" + 
				"	,count(distinct (case when emp_type='M' then hr_C_BPartner_ID end)) as M_emp\n" + 
				"	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name not ilike '%Agent Banking%' then coalesce(payable_amount,0) else 0 end ) dbbl_amount\n" + 
				//"	,sum(case when bank_name ilike '%Islami Bank%' then coalesce(payable_amount,0) else 0 end ) Ibl_amount\n" +  //===blocked on 02-06-25 by shusmita
				"	,sum(case when bank_name ilike '%Standard Chartered Bank%' then coalesce(payable_amount,0) else 0 end ) stdcbl_amount\n" +  //===Added on 02-06-25 by shusmita
				"	,sum(case when bank_name ilike '%BRAC Bank%' then coalesce(payable_amount,0) else 0 end ) bbl_amount\n" + 
				"	,sum(case when bank_name ilike '%bKash%' then coalesce(payable_amount,0) else 0 end ) bkash_amount\n" + 
				"	,sum(case when bank_name is null then coalesce(payable_amount,0) else 0 end ) cash_amount\n" + 
				"	,sum(coalesce(amount,0)) total_amount\n" +
				" 	,(Select name from AD_Org where AD_Org_ID=emp_Org_id) as orgName\n" +
			//	" 	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then coalesce(amount,0) else 0 end ) dbbl_agent_amount\n" + 
				" 	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then coalesce(payable_amount,0) else 0 end ) dbbl_agent_amount\n" + 

				//" 	,sum(case when bank_name ilike '%bKash%' then (coalesce(amount,0)*coalesce(charge_percent,0))/100 else 0 end ) bkash_charge\n" + 
				//"	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then (coalesce(amount,0)*coalesce(charge_percent,0))/100 else 0 end ) dbbl_agent_charge\n" + 
				" 	,sum(case when bank_name ilike '%bKash%' then (coalesce(payable_amount,0)*coalesce(charge_percent,0))/100 else 0 end ) bkash_charge\n" + 
				"	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then (coalesce(payable_amount,0)*coalesce(charge_percent,0))/100 else 0 end ) dbbl_agent_charge\n" + 
				"	,sum(coalesce(payable_amount,0)) payable_amount \n" + 
				"	,sum(coalesce(payable_amount,0)) - sum(coalesce(amount,0)) adjust_amount \n"+
				"	,sum(case when bank_name ilike '%Eastern Bank%' then coalesce(payable_amount,0) else 0 end ) ebl_amount\n" +  //===Added on 07-10-26 by shusmita

				
				"From\n" + 
				"(\n" + 
				" Select emp_Org_id,hr_C_BPartner_ID,emp_type,amount,payable_amount,(Select name from C_Bank where C_Bank_ID=bank_ID) as bank_name\n" + 
				"	,(Select coalesce(charge_percent,0) from C_Bank where C_Bank_ID=bank_ID) as charge_percent\n" + 
				"\n" + 
				"From\n" + 
				"("+
				"\n" + 
				"SELECT (case when e.org_id is not null then e.org_id else p.ad_org_id end) as emp_Org_id \n" + 
				"	,(mv.C_BPartner_ID) hr_C_BPartner_ID\n" + 
				//====Newly Added on 2022-09-03
				//"	,e.hr_employee_functionline_id as hr_employee_functionline_id \n" +
				"	,sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end) as amount   \n" + 
				"	,round(sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end),0) as payable_amount    \n" + 
				//====End on 2022-09-03
				//"	,sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end) as amount   \n" + 
				"	,case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') \n" + 
				"		then 'NM' else 'M' end as emp_type\n" + 
				"		\n" + 
				"	,(Select max(bk.c_bank_ID) from c_bp_bankAccount ebk,c_bank bk where ebk.c_bank_id = bk.c_bank_id \n" + 
				"	and mv.C_BPartner_ID = ebk.C_BPartner_ID and ebk.isActive='Y' and bk.isActive='Y') as bank_ID\n" + 
				"	 \n" + 
				"FROM    HR_Movement mv    \n" + 
				"	JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID)    \n" + 
				"	JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID)    \n" + 
				"	JOIN HR_Job j ON (mv.HR_Job_ID = j.HR_Job_ID)     \n" + 
				" 	Join HR_Employee e ON ( mv.C_BPartner_ID = e.C_BPartner_ID ) \n"+
				"	\n" + 
				"WHERE 	mv.hr_process_id in (select hr_process_id from hr_process pr where pr.HR_Period_ID = "+HR_Period_ID+") \n" + 
				"	and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214 \n" +  //===exclude Kazi media Ltd
				ext+"\n"+
				"	and (case when e.org_id is not null then e.org_id else p.ad_org_id end) not in(select distinct ad_org_id from T_EmpSalaryPayable where hr_period_id="+HR_Period_ID+") \n" + 
				"\n" + 
				"group by emp_Org_id,bank_ID,hr_C_BPartner_ID,emp_type \n"+
				//+ ",hr_employee_functionline_id,c.hr_concept_id\n" +  //====Newly Added on 2022-09-03
				"order by bank_ID\n" + 
				")p"+
				") m\n" + 
				"group by emp_Org_id "
				+ " order by orgName ";

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				
				line.add(rs.getInt(1)); //ad_org_id
				line.add(rs.getInt(2)); //total_emp
				line.add(rs.getInt(3)); //NM_emp
				line.add(rs.getInt(4)); //M_emp
				line.add(rs.getBigDecimal(5)); // dbbl_amount
				line.add(rs.getBigDecimal(6)); // Ibl_amount
				line.add(rs.getBigDecimal(7)); // bbl_amount
				line.add(rs.getBigDecimal(8)); // bkash_amount
				line.add(rs.getBigDecimal(9)); // cash_amount
				line.add(rs.getBigDecimal(10)); // total_amount
				line.add(rs.getString(11)); // org_name
				line.add(rs.getBigDecimal(12)); // dbbl_agent_amount
				line.add(rs.getBigDecimal(13)); // bkash_charge
				line.add(rs.getBigDecimal(14)); // dbbl_agent_charge
				line.add(rs.getBigDecimal(15)); // actual_Payable
				line.add(rs.getBigDecimal(16)); // adjust_amount
				line.add(rs.getBigDecimal(17)); // ebl_amount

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
	
	private ArrayList getActualPayable(int org_ID,int functionLine_ID,boolean withFuctionLine) {
		
		ArrayList actualPayList=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String ext="";
		if(org_ID>0) {
			ext= " and e.hr_employee_functionline_id = "+functionLine_ID+"";
		}
		
		String fuctionLineCol="";
		if(withFuctionLine)
			fuctionLineCol=",hr_employee_functionline_id";

		sql = " Select 	emp_Org_id \n" + 
				"	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name not ilike '%Agent Banking%' then coalesce(amount,0) else 0 end ) dbbl_amount \n" + 
				//"	,sum(case when bank_name ilike '%Islami Bank%' then coalesce(amount,0) else 0 end ) Ibl_amount \n" +  //===blocked on 02-06-25 by shusmita
				"	,sum(case when bank_name ilike '%Standard Chartered Bank%' then coalesce(amount,0) else 0 end ) stdclbl_amount \n" +  //===Added on 02-06-25 by shusmita

				"	,sum(case when bank_name ilike '%BRAC Bank%' then coalesce(amount,0) else 0 end ) bbl_amount \n" + 
				"	,sum(case when bank_name ilike '%bKash%' then coalesce(amount,0) else 0 end ) bkash_amount \n" + 
				"	,sum(case when bank_name is null then coalesce(amount,0) else 0 end ) cash_amount \n" + 
				"	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then coalesce(amount,0) else 0 end ) dbbl_agent_amount \n" + 
				"	,sum(case when bank_name ilike '%bKash%' then (coalesce(amount,0)*coalesce(charge_percent,0))/100 else 0 end ) bkash_charge \n" + 
				"	,sum(case when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then (coalesce(amount,0)*coalesce(charge_percent,0))/100 else 0 end ) dbbl_agent_charge \n" + 
				"	,sum(coalesce(amount,0)) total_amount,sum(coalesce(actual_amount,0)) actual_amount \n"+ 
				"	,sum(coalesce(actual_amount,0)) - sum(coalesce(amount,0)) adjust_amount\n" + 
				fuctionLineCol+"\n"+
				"\n" + 
				"from\n" + 
				"(\n" + 
				"Select emp_Org_id,hr_employee_functionline_id,(Select name from C_Bank where C_Bank_ID=bank_ID) as bank_name\n" + 
				"	,(Select coalesce(charge_percent,0) from C_Bank where C_Bank_ID=bank_ID) as charge_percent\n" + 
				"	,coalesce(amount,0) amount,coalesce(actual_amount,0) actual_amount\n" + 
				"\n" + 
				"from\n" + 
				"(\n" + 
				"\n" + 
				"SELECT (case when e.org_id is not null then e.org_id else p.ad_org_id end) as emp_Org_id \n" + 
				" 	,mv.C_BPartner_ID,e.hr_employee_functionline_id\n" + 
				"	,round(sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end),0) as amount    \n" + 
				"	,sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end) as actual_amount  \n" + 
				" 	,(Select max(bk.c_bank_ID)  from c_bp_bankAccount ebk,c_bank bk where ebk.c_bank_id = bk.c_bank_id   \n" + 
				"	and mv.C_BPartner_ID = ebk.C_BPartner_ID and ebk.isActive='Y' and bk.isActive='Y') as bank_ID  \n" + 
				"	  \n" + 
				"FROM    HR_Movement mv     \n" + 
				"	JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID)     \n" + 
				"	JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID)          \n" + 
				" 	Join HR_Employee e ON ( mv.C_BPartner_ID = e.C_BPartner_ID ) \n" + 
				" 		 \n" + 
				"WHERE 	mv.hr_process_id in (select hr_process_id from hr_process pr where pr.HR_Period_ID = "+HR_Period_ID+")  \n" + 
				"	and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214 \n" +  //===exclude Kazi media Ltd
				"	and ( p.ad_org_id ="+org_ID+" or e.org_id ="+org_ID+") \n" + 
				"\n" + 
				"group by emp_Org_id,hr_employee_functionline_id,mv.C_BPartner_ID,bank_ID\n" + 
				")m\n" + 
				") a\n" + 
				"group by emp_Org_id "+ fuctionLineCol;

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				
				line.add(rs.getInt(1)); //ad_org_id
				line.add(rs.getBigDecimal(2)); // dbbl_amount
				line.add(rs.getBigDecimal(3)); // Ibl_amount
				line.add(rs.getBigDecimal(4)); // bbl_amount
				line.add(rs.getBigDecimal(5)); // bkash_amount
				line.add(rs.getBigDecimal(6)); // cash_amount
				line.add(rs.getBigDecimal(7)); // dbbl_agent_amount 
				line.add(rs.getBigDecimal(8)); // bkash_charge
				line.add(rs.getBigDecimal(9)); // dbbl_agent_charge
				line.add(rs.getBigDecimal(10)); // total_amount
				line.add(rs.getBigDecimal(11)); // actual_amount
				line.add(rs.getBigDecimal(12)); // adjust_amount
				if(withFuctionLine)
					line.add(rs.getInt(13)); // hr_employee_functionline_id
				else
					line.add(0); // hr_employee_functionline_id

				actualPayList.add(line);
			}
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
		
		return actualPayList;
	}
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Grid grptotalPanelLayout1 = new Grid();
	Rows productRows1 = grptotalPanelLayout1.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel summaryListPanel = new Panel();
	Panel summaryListPanel1 = new Panel();
	Panel summaryListPanel2 = new Panel();
	
	Grid grptotalPanelLayout2 = new Grid();
	Rows productRows2 = grptotalPanelLayout2.newRows();
	
	public void addOrder(){
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		
		if(productRows1 !=null)
		{
			productRows1.getChildren().clear();
		}

		if(productRows2 !=null)
		{
			productRows2.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		orgList.clear();
		totalOrgField.setValue("");
		selectedOrgField.setValue("");
		
		
		Caption title2 = new Caption("Payroll Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel1);
		summaryListPanel1.setStyle("height:20%; width:100%;overflow:scroll"); //;overflow:auto"
		summaryListPanel1.appendChild(grptotalPanelLayout1);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:75%; width:100%;overflow:scroll"); //;overflow:auto"
		summaryListPanel.appendChild(grptotalPanelLayout);
		grptotalPanel.appendChild(summaryListPanel2);
		summaryListPanel2.setStyle("height:20%; width:100%;overflow:scroll"); //;overflow:auto"
		summaryListPanel2.appendChild(grptotalPanelLayout2);

		productColRow =productRows1.newRow();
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
				
		t=new Label("Mangement Employee");
		t.setStyle("font-weight:bold;color:blue");
		t.setTooltiptext("Mangement Employee");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Non Mangement Employee");
		t.setStyle("font-weight:bold;color:blue");
		t.setTooltiptext("Non Mangement Employee");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Total Employee");
		t.setStyle("font-weight:bold;color:blue");
		t.setTooltiptext("Total Employee");
		productColRow.appendCellChild(t,2);
		
		t=new Label("DBBL Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		//t=new Label("IBL Amount"); //==blocked on 02-06-25
		t=new Label("SCB Amount"); //==Added on 02-06-25
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("BBL Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		//=====Added on 07-10-26 by Shusmita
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
		
		t=new Label("Total Salary Payable Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Total Actual Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Adjust Amount (Fraction)");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		/*t=new Label("Total Actual Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);*/
		
		t=new Label("BKash Charge");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("DBBL Agent Banking Charge");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Total Payable Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Gratuity Provision Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Bonus Provision Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Leave Provision Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		if(HR_Period_ID > 0) {	
			MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,null);
			if(hrPeriod.IsProvision()) {
				provmap=getOrgWisePayrollProvision();
			}
			orgList=getPayrollProcessedOrg();
			totalOrgField.setValue(""+orgList.size());
			for(int i=0;i<orgList.size();i++){
				Vector orgLine=(Vector)orgList.get(i);
				int org_ID=(Integer)orgLine.get(0);
				Vector provline=new Vector();
				if(provmap.containsKey(org_ID)) {
					provline=(Vector)provmap.get(org_ID);
				}
				addOrderLine((i+1),orgLine,provline);
			}
		}
		
		 addGrandTotal();

	}
	
	public void addGrandTotal(){
		
		productRows2.getChildren().clear();
		
		productColRow =productRows2.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		
		BigDecimal t_dbbl_amt=Env.ZERO;
		BigDecimal t_ibl_amt=Env.ZERO;
		BigDecimal t_bbl_amt=Env.ZERO;
		BigDecimal t_bkash_amt=Env.ZERO;
		BigDecimal t_cash_amt=Env.ZERO;
		BigDecimal t_total_amt=Env.ZERO;
		BigDecimal t_dbbl_agent_amount=Env.ZERO;
		BigDecimal t_bkash_charge=Env.ZERO;
		BigDecimal t_dbbl_agent_charge=Env.ZERO;
		BigDecimal t_total_payable_amt=Env.ZERO;
		BigDecimal t_adjust_amt=Env.ZERO;
		BigDecimal t_total_amt_charge=Env.ZERO;
		BigDecimal t_total_amt_pay=Env.ZERO;
		
		int t_t_emp = 0;
		int t_nm_emp = 0;
		int t_m_emp = 0;
				
		BigDecimal gratuity_amt=Env.ZERO;
		BigDecimal bonus_amt=Env.ZERO;
		BigDecimal leave_amt=Env.ZERO;				
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			Checkbox cb = (Checkbox)m_selectionList.get(i);
			if(cb.isSelected()) {
				Vector line=(Vector)orgList.get(i);
				
				int org_ID=(Integer)line.get(0);
				int t_emp = (Integer)line.get(1);
				int nm_emp = (Integer)line.get(2);
				int m_emp = (Integer)line.get(3);

				BigDecimal dbbl_amt=(BigDecimal)line.get(4);
				BigDecimal ibl_amt=(BigDecimal)line.get(5);
				BigDecimal bbl_amt=(BigDecimal)line.get(6);
				BigDecimal bkash_amt=(BigDecimal)line.get(7);
				BigDecimal cash_amt=(BigDecimal)line.get(8);
				BigDecimal total_amt=(BigDecimal)line.get(9);
				BigDecimal dbbl_agent_amount=(BigDecimal)line.get(11);
				BigDecimal bkash_charge=(BigDecimal)line.get(12);
				BigDecimal dbbl_agent_charge=(BigDecimal)line.get(13);
				//BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
				BigDecimal total_payable_amt=(BigDecimal)line.get(14);
				BigDecimal adjust_amt=(BigDecimal)line.get(15);
				BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge).add(adjust_amt);
				BigDecimal total_amt_pay=total_payable_amt.add(dbbl_agent_charge).add(bkash_charge);
				
				t_t_emp =t_t_emp+t_emp;
				t_nm_emp = t_nm_emp+nm_emp;
				t_m_emp = t_m_emp+m_emp;
				
				t_dbbl_amt=t_dbbl_amt.add(dbbl_amt);
				t_ibl_amt=t_ibl_amt.add(ibl_amt);
				t_bbl_amt=t_bbl_amt.add(bbl_amt);
				t_bkash_amt=t_bkash_amt.add(bkash_amt);
				t_cash_amt=t_cash_amt.add(cash_amt);
				t_total_amt=t_total_amt.add(total_amt);
				t_dbbl_agent_amount=t_dbbl_agent_amount.add(dbbl_agent_amount);
				t_bkash_charge=t_bkash_charge.add(bkash_charge);
				t_dbbl_agent_charge=t_dbbl_agent_charge.add(dbbl_agent_charge);
				t_total_payable_amt=t_total_payable_amt.add(total_payable_amt);
				t_adjust_amt=t_adjust_amt.add(adjust_amt);
				t_total_amt_charge=t_total_amt_charge.add(total_amt_charge);
				t_total_amt_pay=t_total_amt_pay.add(total_amt_pay);
				
				if(provmap.containsKey(org_ID)) {
					Vector provLine=(Vector)provmap.get(org_ID);
					if(provLine != null && provLine.size() > 0) {
						gratuity_amt=gratuity_amt.add((BigDecimal)provLine.get(0));
						bonus_amt=bonus_amt.add((BigDecimal)provLine.get(1));
						leave_amt=leave_amt.add((BigDecimal)provLine.get(2));
					}
				}

			}
				
		}

		
		Label t=new Label("");
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,1);		

		t=new Label("Grand Total ");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,5);
		
		t=new Label(""+t_m_emp);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,2);
		
		t=new Label(""+t_nm_emp);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,2);
		
		t=new Label(""+t_t_emp);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,2);
		
		t=new Label(""+t_dbbl_amt);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_ibl_amt);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_bbl_amt);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_bkash_amt);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_dbbl_agent_amount);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_cash_amt);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_total_payable_amt);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_total_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_adjust_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_bkash_charge.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_dbbl_agent_charge.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+t_total_amt_charge.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);

		t=new Label(""+gratuity_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+bonus_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+leave_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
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
		

		MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,null);
		if(hrPeriod.getC_Period_ID() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Period not found on Selected HR Period.");
			return;
		}
		try {
			if(hrPeriod.IsProvision()) {
				String isPeriodOpen1= isPeriodOpen(hrPeriod.getEndDate());
				if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
				{
					isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
					return ;
				}
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		
		int salaryPayableAcct_ID = getSalaryPayableAcct_ID(salaryPayable_Element);
		if(salaryPayableAcct_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable Account Not Found For Element Value : "+salaryPayable_Element);
			return;
		}
		else {
			MElementValue ev = new MElementValue(Env.getCtx(),salaryPayableAcct_ID, null);
			if(ev.isDocControlled()) {
				FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Salary Payable."
							+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
				return;							
			}
		}
		
		
		int payrollProcessingAcct_ID = getSalaryPayableAcct_ID(chargeAmt_Element_Dr);
		if(payrollProcessingAcct_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Bkash/Agent Banking Charge Dr Account Not Found For Element Value : "+chargeAmt_Element_Dr);
			return;
		}
		else {
			MElementValue ev = new MElementValue(Env.getCtx(),payrollProcessingAcct_ID, null);
			if(ev.isDocControlled()) {
				FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Bkash/Agent Banking Charge Dr Account."
							+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
				return;							
			}
		}
		
		int accruedExpenditure_ID = getSalaryPayableAcct_ID(chargeAmt_Element_Cr);
		if(accruedExpenditure_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Bkash/Agent Banking Charge Cr Account Not Found For Element Value : "+chargeAmt_Element_Cr);
			return;
		}
		else {
			MElementValue ev = new MElementValue(Env.getCtx(),accruedExpenditure_ID, null);
			if(ev.isDocControlled()) {
				FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Bkash/Agent Banking Charge Cr Account."
							+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
				return;							
			}
		}
		int fractionAdjust_Element_ID = getSalaryPayableAcct_ID(fractionAdjust_Element);
		if(fractionAdjust_Element_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Fraction Adjust Account Not Found For Element Value : "+fractionAdjust_Element);
			return;
		}
		else {
			MElementValue ev = new MElementValue(Env.getCtx(),fractionAdjust_Element_ID, null);
			if(ev.isDocControlled()) {
				FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Fraction Adjust."
							+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
				return;							
			}
		}
	
		int fractionAdjust_FunctionLine_ID= getfractionFunctionLine_ID(fractionAdjust_Function,fractionAdjust_FunctionLine);
		if(fractionAdjust_FunctionLine_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Function Line Not Found Form Fraction Adjustment."
					+" <br> Function : "+fractionAdjust_Function
					+"<br> Dept : "+fractionAdjust_FunctionLine);
			return;
		}
		
		String givenMovementList_msg="<b><font size=1>Confirm Salary Provision Detail</font></b>";
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
			"<table border='1'>" +
		    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Org</font></td>"+
			"<td BGCOLOR='#C0C0C0'><font size=1>Total Employee</font></td>"+
			"<td BGCOLOR='#C0C0C0'><font size=1>DBBL Amount</font></td>"+
		  //  "<td BGCOLOR='#C0C0C0'><font size=1>IBL Amount</font></td>"+ //blocked on 2025-06-02
		    "<td BGCOLOR='#C0C0C0'><font size=1>SCB Amount</font></td>"+ //Added on 2025-06-02
		    "<td BGCOLOR='#C0C0C0'><font size=1>BBL Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>EBL Amount</font></td>"+ //Added on 2026-10-07
		    "<td BGCOLOR='#C0C0C0'><font size=1>BKash Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>DBBL Agent Banking Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Cash Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Total Salry Payable Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Total Actual Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Adjust Amount</font></td>"+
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
		BigDecimal total_adjust_amt=Env.ZERO;
		BigDecimal total_actualPayable_amt=Env.ZERO;
		BigDecimal total_ebl_amt=Env.ZERO; //===Added on 07-10-26 by Shusmita

		int total_Emp =0;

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
						
						int org_ID=(Integer)line.get(0);
						int t_emp = (Integer)line.get(1);
						int nm_emp = (Integer)line.get(2);
						int m_emp = (Integer)line.get(3);

						BigDecimal dbbl_amt=(BigDecimal)line.get(4);
						BigDecimal ibl_amt=(BigDecimal)line.get(5);
						BigDecimal bbl_amt=(BigDecimal)line.get(6);
						BigDecimal bkash_amt=(BigDecimal)line.get(7);
						BigDecimal cash_amt=(BigDecimal)line.get(8);
						BigDecimal total_amt=(BigDecimal)line.get(9);
						BigDecimal dbbl_agent_amount=(BigDecimal)line.get(11);
						BigDecimal bkash_charge=(BigDecimal)line.get(12);
						BigDecimal dbbl_agent_charge=(BigDecimal)line.get(13);
						BigDecimal total_payable_amt=(BigDecimal)line.get(14);
						BigDecimal adjust_amt=(BigDecimal)line.get(15);
						BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge).add(adjust_amt);
						BigDecimal total_amt_pay=total_payable_amt.add(dbbl_agent_charge).add(bkash_charge);
						//BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
						BigDecimal ebl_amt=(BigDecimal)line.get(16); //===Added on 07-10-2026 by Shusmita

						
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
						

						/*ArrayList pstingData=getData(org_ID,org_IDs);
						
						if(pstingData == null || pstingData.size() <= 0) {	
							FDialog.info(m_WindowNo, form, "Message", " No Payroll Posting Data Found For Selected Org." );
							return;
						}
						
						if(pstingData != null && pstingData.size() > 0) {
							for(int j=0;j<pstingData.size();j++) {
								Vector pline = (Vector)pstingData.get(j);
								int org_id=(Integer)pline.get(0);
								int hr_function_id=(Integer)pline.get(1);
								int hr_functionLine_id=(Integer)pline.get(2);
								int c_charge_id =(Integer)pline.get(3);
								int c_bankaccount_id =(Integer)pline.get(4);
								BigDecimal amount=(BigDecimal)pline.get(5);
								int account_id =(Integer)pline.get(6);	
								int parentOrg_ID =(Integer)pline.get(7);	
								
								//MOrg org= new MOrg(Env.getCtx(),org_id,null);

								if(c_charge_id <= 0) {
									FDialog.info(m_WindowNo, form, "Message", " No Charge Found For Payroll Posting Data. Org : "+org.getName() );
									return;
								}
								if(account_id <= 0) {
									FDialog.info(m_WindowNo, form, "Message", " No Account Found For Payroll Posting Data. Org : "+org.getName() );
									return;
								}
							}
						}*/
						
						
						
						total_payable=total_payable.add(total_amt);
						total_dbbl_amt=total_dbbl_amt.add(dbbl_amt);
						total_ibl_amt=total_ibl_amt.add(ibl_amt);
						total_bbl_amt=total_bbl_amt.add(bbl_amt);
						total_bkash_amt=total_bkash_amt.add(bkash_amt);
						total_cash_amt=total_cash_amt.add(cash_amt);
						total_Emp=total_Emp+t_emp;
						total_agent_amt=total_agent_amt.add(dbbl_agent_amount);
						total_adjust_amt=total_adjust_amt.add(adjust_amt);
						total_bkash_chrg=total_bkash_chrg.add(bkash_charge);
						total_agent_chrg=total_agent_chrg.add(dbbl_agent_charge);
						total_payable_chrg=total_payable_chrg.add(total_amt_charge);
						total_actualPayable_amt=total_actualPayable_amt.add(total_payable_amt);
						total_ebl_amt=total_ebl_amt.add(ebl_amt);
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr >" +
								"<td  colspan='3' ><font size=-2>"+org.getName()+"</font></td>" +
								"<td align=center><font size=-2>"+t_emp+"</font></td>" +
								"<td align=right><font size=-2>"+dbbl_amt+"</font></td>" +
								"<td align=right><font size=-2>"+ibl_amt+"</font></td>" +
								"<td align=right><font size=-2>"+bbl_amt+"</font></td>" +
								"<td align=right><font size=-2>"+ebl_amt+"</font></td>" +
								"<td align=right><font size=-2>"+bkash_amt+"</font></td>" +
								"<td align=right><font size=-2>"+dbbl_agent_amount+"</font></td>" +
								"<td align=right><font size=-2>"+cash_amt+"</font></td>" +
								"<td align=right><font size=-2>"+total_payable_amt+"</font></td>" +
								"<td align=right><font size=-2>"+total_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+adjust_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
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
						"<td align=center><font size=-2>"+total_Emp+"</font></td>" +
						"<td align=right><font size=-2>"+total_dbbl_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_ibl_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_bbl_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_ebl_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_bkash_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_agent_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_cash_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_actualPayable_amt+"</font></td>" +
						"<td align=right><font size=-2>"+total_payable.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+total_adjust_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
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
				
				//ArrayList pstingData=getData(0,org_IDs);
				ArrayList pstingData=getJournalData(0,org_IDs);
				if(pstingData == null || pstingData.size() <= 0) {	
					FDialog.error(m_WindowNo, form, "Error", " No Payroll Posting Data Found For Selected Org." );
					return;
				}
				
				HashMap pstingDataMap=new HashMap();
				
				if(pstingData != null && pstingData.size() > 0) {
					for(int j=0;j<pstingData.size();j++) {
						Vector pline = (Vector)pstingData.get(j);
						int parentOrg_ID =(Integer)pline.get(0);
						int org_id=(Integer)pline.get(1);
						int hr_functionLine_id=(Integer)pline.get(2);
						int account_id =(Integer)pline.get(3);	
						BigDecimal amount=(BigDecimal)pline.get(4);
												
						MOrg org= new MOrg(Env.getCtx(),org_id,null);

						if(account_id <= 0) {
							FDialog.error(m_WindowNo, form, "Error", " No Account Found For Payroll Posting Data. Org : "+org.getName() );
							return;
						}
						MElementValue ev = new MElementValue(Env.getCtx(), account_id, null);

						if(ev.isDocControlled()) {
							FDialog.error(m_WindowNo, form, "Error", " Concept Account is document controlled For Payroll Posting Data of Org : "+org.getName() 
										+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
							return;							
						}
						
						if(pstingDataMap.containsKey(org_id))
						{
							ArrayList plist=(ArrayList)pstingDataMap.get(org_id);
							plist.add(pline);
							pstingDataMap.put(org_id,plist);
						}
						else {
							ArrayList plist=new ArrayList();
							plist.add(pline);
							pstingDataMap.put(org_id,plist);
						}
					}
				}
				
				//==============+Check Journal Entries=====
				ArrayList empData=getEmpData(0,org_IDs);
				
				if(empData == null || empData.size() <= 0) {	
					FDialog.info(m_WindowNo, form, "Error", " No Payroll Emp Data Found For Selected Org." );
					return;
				}
				HashMap bkashCharge_map=new HashMap();
				HashMap agentCharge_map=new HashMap();
				HashMap adjustFraction_map=new HashMap();

				if(empData != null && empData.size() > 0) {
					for(int j=0;j<empData.size();j++) {
						Vector line = (Vector)empData.get(j);
						int parentOrg_ID=(Integer)line.get(0);
						int org_id=(Integer)line.get(1);
						int bp_id=(Integer)line.get(2);
						int emp_id=(Integer)line.get(3);
						int hr_functionLine_id=(Integer)line.get(4);
						int bankAccount_id=(Integer)line.get(5);
						BigDecimal amount=(BigDecimal)line.get(6);
						BigDecimal payable_amount=(BigDecimal)line.get(7);
						String payType=(String)line.get(8);
						BigDecimal charge_percent=(BigDecimal)line.get(9);
						BigDecimal charge_amt=(BigDecimal)line.get(10);
						MOrg org= new MOrg(Env.getCtx(),org_id,null);
						int key=org_id;

						if(payType.equals("BKash")){
							if(bkashCharge_map.containsKey(key))
							{
								BigDecimal ch_amt=(BigDecimal)bkashCharge_map.get(key);;
								BigDecimal chamt_new=ch_amt.add(charge_amt);
								bkashCharge_map.put(key,chamt_new);
							}
							else {
								bkashCharge_map.put(key,charge_amt);
							}
						}
						
						if(payType.equals("AgentBanking")){
							if(agentCharge_map.containsKey(key))
							{
								BigDecimal ch_amt=(BigDecimal)agentCharge_map.get(key);
								BigDecimal chamt_new=ch_amt.add(charge_amt);
								agentCharge_map.put(key,chamt_new);
							}
							else {
								agentCharge_map.put(key,charge_amt);
							}
						}
						
						if(adjustFraction_map.containsKey(key))
						{
							BigDecimal ch_amt=(BigDecimal)adjustFraction_map.get(key);
							BigDecimal adjust_amount=payable_amount.subtract(amount);
							BigDecimal chamt_new=ch_amt.add(adjust_amount);
							adjustFraction_map.put(key,chamt_new);
						}
						else {
							BigDecimal adjust_amount=payable_amount.subtract(amount);
							adjustFraction_map.put(key,adjust_amount);
						}
						
					}
				}
				
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
					{				
						Vector orgline = (Vector)orgList.get(i);				
						int org_ID=(Integer)orgline.get(0);				
						MOrg org= new MOrg(Env.getCtx(),org_ID,null);
						
						ArrayList payrollPostingData=new ArrayList(); // getJournalData(0, ""+org_ID);
						if(pstingDataMap.containsKey(org_ID))
						{
							payrollPostingData=(ArrayList)pstingDataMap.get(org_ID);
						}
						BigDecimal totalJournal_amt=Env.ZERO;
						BigDecimal bkash_totalJournalCharge_amt=Env.ZERO;
						BigDecimal agent_totalJournalCharge_amt=Env.ZERO;
						BigDecimal adjust_totalJournal_amt=Env.ZERO;

						BigDecimal totalDebit_amt=Env.ZERO;
						BigDecimal totalCredit_amt=Env.ZERO;

						if(payrollPostingData != null && payrollPostingData.size() > 0) {
							for(int j=0;j<payrollPostingData.size();j++) {
								Vector line = (Vector)payrollPostingData.get(j);
								int parentOrg_ID =(Integer)line.get(0);
								int org_id=(Integer)line.get(1);
								int hr_functionLine_id=(Integer)line.get(2);
								int c_elementvalue_id =(Integer)line.get(3);	
								BigDecimal amount=((BigDecimal)line.get(4)).setScale(4,BigDecimal.ROUND_HALF_UP);
								
								
								//==============Create GL Journal For Provision======
								
								if(amount.compareTo(Env.ZERO) != 0) {

									if(amount.compareTo(Env.ZERO) > 0)
									{
										totalDebit_amt=totalDebit_amt.add(amount);
									}
									else if(amount.compareTo(Env.ZERO) < 0)
									{
										totalCredit_amt=totalCredit_amt.add(amount.abs());
									}

									totalJournal_amt=totalJournal_amt.add(amount);
																		
								}											
							}
							
							//=====BKash,Agent Banking charge and fraction adjustment ===
							
							if(adjustFraction_map.containsKey(org_ID))
							{
								BigDecimal adjust_amount=((BigDecimal)adjustFraction_map.get(org_ID)).setScale(4,BigDecimal.ROUND_HALF_UP);
								adjust_totalJournal_amt=adjust_totalJournal_amt.add(adjust_amount);
								totalJournal_amt=totalJournal_amt.add(adjust_amount);
								
								if(adjust_amount.compareTo(Env.ZERO) > 0)
								{
									totalDebit_amt=totalDebit_amt.add(adjust_amount);
								}
								else if(adjust_amount.compareTo(Env.ZERO) < 0)
								{
									totalCredit_amt=totalCredit_amt.add(adjust_amount.abs());
								}
							}
							if(bkashCharge_map.containsKey(org_ID))
							{
								BigDecimal bkash_amount=((BigDecimal)bkashCharge_map.get(org_ID)).setScale(4,BigDecimal.ROUND_HALF_UP);
								bkash_totalJournalCharge_amt=bkash_totalJournalCharge_amt.add(bkash_amount);
								
								if(bkash_amount.compareTo(Env.ZERO) > 0)
								{
									totalDebit_amt=totalDebit_amt.add(bkash_amount);
								}
								else if(bkash_amount.compareTo(Env.ZERO) < 0)
								{
									totalCredit_amt=totalCredit_amt.add(bkash_amount.abs());
								}
							}
							if(agentCharge_map.containsKey(org_ID))
							{
								BigDecimal agentCharge_amount=((BigDecimal)agentCharge_map.get(org_ID)).setScale(4,BigDecimal.ROUND_HALF_UP);
								agent_totalJournalCharge_amt=agent_totalJournalCharge_amt.add(agentCharge_amount);
								
								if(agentCharge_amount.compareTo(Env.ZERO) > 0)
								{
									totalDebit_amt=totalDebit_amt.add(agentCharge_amount);
								}
								else if(agentCharge_amount.compareTo(Env.ZERO) < 0)
								{
									totalCredit_amt=totalCredit_amt.add(agentCharge_amount.abs());
								}
							}
							
							//====End BKash,Agent Banking charge and fraction adjustment ===
						}
						
						if(agent_totalJournalCharge_amt.compareTo(Env.ZERO) < 0)
						{
							totalDebit_amt=totalDebit_amt.add(agent_totalJournalCharge_amt.abs());
						}
						else if(agent_totalJournalCharge_amt.compareTo(Env.ZERO) > 0)
						{
							totalCredit_amt=totalCredit_amt.add(agent_totalJournalCharge_amt.abs());
						}
						
						if(bkash_totalJournalCharge_amt.compareTo(Env.ZERO) < 0)
						{
							totalDebit_amt=totalDebit_amt.add(bkash_totalJournalCharge_amt.abs());
						}
						else if(bkash_totalJournalCharge_amt.compareTo(Env.ZERO) > 0)
						{
							totalCredit_amt=totalCredit_amt.add(bkash_totalJournalCharge_amt.abs());
						}
						
						if(totalJournal_amt.compareTo(Env.ZERO) < 0)
						{
							totalDebit_amt=totalDebit_amt.add(totalJournal_amt.abs());
						}
						else if(totalJournal_amt.compareTo(Env.ZERO) > 0)
						{
							totalCredit_amt=totalCredit_amt.add(totalJournal_amt.abs());
						}
						
						BigDecimal diff_amt=totalDebit_amt.subtract(totalCredit_amt);
						
						if((diff_amt.abs()).compareTo(Env.ZERO) != 0 &&(diff_amt.abs()).compareTo(Env.ONE) < 0) {
							totalDebit_amt=totalDebit_amt.add(diff_amt);
						}
							
						if(totalDebit_amt.compareTo(totalCredit_amt) != 0) {	
							FDialog.info(m_WindowNo, form, "Error", " Debit and Credit Amount Not Matched For Org : "+org.getName()
										+" </br> Total Debit Amt = "+totalDebit_amt
										+" </br> Total Credit Amt = "+totalCredit_amt
										+" </br> Total Diff Amt = "+totalDebit_amt.subtract(totalCredit_amt));
							return;
						}
						
					}
				}
				
				//====End
				
				

				//==================Start Provision Checking added on 2022-09-21
				if(hrPeriod.IsProvision()) {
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
							
							MBPartner bp = new MBPartner(Env.getCtx(),bp_id,null);
							
							if(t_leave_provision == null) {
								FDialog.error(m_WindowNo, form, "Error", " Leave Provision Amount Not Found. Employee : "+bp.getValue()+"-"+bp.getName());
								return;
							}
							if(t_bonus_provision == null || t_bonus_provision.compareTo(Env.ZERO) == 0) {
								FDialog.error(m_WindowNo, form, "Error", " Festival Bonus Provision Amount Not Found. Employee : "+bp.getValue()+"-"+bp.getName());
								return;
							}
							if(service_year >= 1 && (t_gratuity_provision == null || t_gratuity_provision.compareTo(Env.ZERO) == 0)) {
								FDialog.error(m_WindowNo, form, "Error", " Gratuity Provision Amount Not Found. Employee : "+bp.getValue()+"-"+bp.getName());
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
						
						//=====Added on 2022-01-26 by Shusmita
						
						int provision_FestBonus_ID = getServiceProd_ID(fest_provisionPayable_Prod);
						if(provision_FestBonus_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Service Product Not Found For Festival Bonus Provision Payable with Value "+fest_provisionPayable_Prod+"." );
							return;
						}
						
						int provision_leave_ID = getServiceProd_ID(leave_provisionPayable_Prod);
						if(provision_leave_ID <= 0){
							FDialog.error(m_WindowNo, form, "Error", "Service Product Not Found For Leave Encashment Provision Payable with Value "+fest_provisionPayable_Prod+"." );
							return;								
						}
						//===End on 2022-01-26
						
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
								
								BigDecimal t_provision=m_leave_provision.add(nm_leave_provision).add(m_bonus_provision).add(nm_bonus_provision).add(m_gratuity_provision).add(nm_gratuity_provision);
	
								festival_provision_amount=festival_provision_amount.add(m_bonus_provision).add(nm_bonus_provision);
								t_festival_provision_amount=t_festival_provision_amount.add(m_bonus_provision).add(nm_bonus_provision);
	
								leave_provision_amount=leave_provision_amount.add(m_leave_provision).add(nm_leave_provision);
								t_leave_provision_amount=t_leave_provision_amount.add(m_leave_provision).add(nm_leave_provision);
	
								gratuity_provision_amount=gratuity_provision_amount.add(m_gratuity_provision).add(nm_gratuity_provision);
								t_gratuity_provision_amount=t_gratuity_provision_amount.add(m_gratuity_provision).add(nm_gratuity_provision);
	
								total_provision_amount=total_provision_amount.add(t_provision);							
								t_total_provision_amount=t_total_provision_amount.add(t_provision);	
								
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
				}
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
		MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,null);
		if(hrPeriod.getC_Period_ID() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Period not found on Selected HR Period.");
			return;
		}
		try {
			if(hrPeriod.IsProvision()) {
				String isPeriodOpen1= isPeriodOpen(hrPeriod.getEndDate());
				if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
				{
					isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
					return ;
				}
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
		boolean isCommit=true;
		info="";
		global_Info="";

		String org_IDs="";
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
			{				
				Vector orgline = (Vector)orgList.get(i);				
				int org_ID=(Integer)orgline.get(0);				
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
				
				/*ArrayList pstingData=getData(org_ID,org_IDs);
				
				if(pstingData == null || pstingData.size() <= 0) {	
					FDialog.info(m_WindowNo, form, "Message", " No Payroll Posting Data Found For Selected Org." );
					return;
				}
				
				if(pstingData != null && pstingData.size() > 0) {
					for(int j=0;j<pstingData.size() && (isCommit == true);j++) {
						Vector line = (Vector)pstingData.get(j);
						int org_id=(Integer)line.get(0);
						int hr_function_id=(Integer)line.get(1);
						int hr_functionLine_id=(Integer)line.get(2);
						int c_charge_id =(Integer)line.get(3);
						int c_bankaccount_id =(Integer)line.get(4);
						BigDecimal amount=(BigDecimal)line.get(5);
						int account_id =(Integer)line.get(6);	
						int parentOrg_ID =(Integer)line.get(7);	

						//MOrg org= new MOrg(Env.getCtx(),org_id,null);

						if(c_charge_id <= 0) {
							FDialog.info(m_WindowNo, form, "Message", " No Charge Found For Payroll Posting Data. Org : "+org.getName() );
							return;
						}
						if(account_id <= 0) {
							FDialog.info(m_WindowNo, form, "Message", " No Account Found For Payroll Posting Data. Org : "+org.getName() );
							return;
						}
					}
				}*/
				
				
			}
		}
		
		ArrayList pstingData=getJournalData(0,org_IDs); //getData(0,org_IDs);
		
		if(pstingData == null || pstingData.size() <= 0) {	
			FDialog.info(m_WindowNo, form, "Error", " No Payroll Posting Data Found For Selected Org." );
			return;
		}
		
		HashMap pstingDataMap=new HashMap();
		
		if(pstingData != null && pstingData.size() > 0) {
			for(int j=0;j<pstingData.size() && (isCommit == true);j++) {
				Vector line = (Vector)pstingData.get(j);
				/*int org_id=(Integer)line.get(0);
				int hr_function_id=(Integer)line.get(1);
				int hr_functionLine_id=(Integer)line.get(2);
				int c_charge_id =(Integer)line.get(3);
				int c_bankaccount_id =(Integer)line.get(4);
				BigDecimal amount=(BigDecimal)line.get(5);
				int account_id =(Integer)line.get(6);	
				int parentOrg_ID =(Integer)line.get(7);	*/
				
				int parentOrg_ID =(Integer)line.get(0);
				int org_id=(Integer)line.get(1);
				int hr_functionLine_id=(Integer)line.get(2);
				int account_id =(Integer)line.get(3);	
				BigDecimal amount=(BigDecimal)line.get(4);

				MOrg org= new MOrg(Env.getCtx(),org_id,null);

				/*if(c_charge_id <= 0) {
					FDialog.error(m_WindowNo, form, "Error", " No Charge Found For Payroll Posting Data. Org : "+org.getName() );
					return;
				}*/
				if(account_id <= 0) {
					FDialog.error(m_WindowNo, form, "Error", " No Account Found For Payroll Posting Data. Org : "+org.getName() );
					return;
				}
				
				if(pstingDataMap.containsKey(org_id))
				{
					ArrayList plist=(ArrayList)pstingDataMap.get(org_id);
					plist.add(line);
					pstingDataMap.put(org_id,plist);
				}
				else {
					ArrayList plist=new ArrayList();
					plist.add(line);
					pstingDataMap.put(org_id,plist);
				}
			}
		}
		
		ArrayList empData=getEmpData(0,org_IDs);
		
		if(empData == null || empData.size() <= 0) {	
			FDialog.info(m_WindowNo, form, "Error", " No Payroll Emp Data Found For Selected Org." );
			return;
		}
		
		/*MHRPeriod hrPeriod= new MHRPeriod(Env.getCtx(),HR_Period_ID,null);
		if(hrPeriod.getC_Period_ID() <= 0) {
			FDialog.info(m_WindowNo, form, "Message", " Period not found on Selected HR Period.");
			return;
		}*/
		
		int salaryPayableAcct_ID = getSalaryPayableAcct_ID(salaryPayable_Element);
		int salaryPayable_Prod_ID=getServiceProd_ID(salaryPayable_Prod);
		if(salaryPayableAcct_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Salary Payable Account Not Found For Element Value : "+salaryPayable_Element);
			return;
		}
		

		int payrollProcessingAcct_ID = getSalaryPayableAcct_ID(chargeAmt_Element_Dr);
		int chargeAmt_Dr_Prod_ID = getServiceProd_ID(chargeAmt_Prod_Dr);

		if(payrollProcessingAcct_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Bkash/Agent Banking Charge Dr Account Not Found For Element Value : "+chargeAmt_Element_Dr);
			return;
		}
		else {
			MElementValue ev = new MElementValue(Env.getCtx(),payrollProcessingAcct_ID, null);
			if(ev.isDocControlled()) {
				FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Bkash/Agent Banking Charge Dr Account."
							+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
				return;							
			}
		}
		
		int accruedExpenditure_ID = getSalaryPayableAcct_ID(chargeAmt_Element_Cr);
		int accruedExpenditure_Prod_ID = getServiceProd_ID(chargeAmt_Prod_Cr);
		if(accruedExpenditure_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Bkash/Agent Banking Charge Cr Account Not Found For Element Value : "+chargeAmt_Element_Cr);
			return;
		}
		else {
			MElementValue ev = new MElementValue(Env.getCtx(),accruedExpenditure_ID, null);
			if(ev.isDocControlled()) {
				FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Bkash/Agent Banking Charge Cr Account."
							+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
				return;							
			}
		}
		int fractionAdjust_Element_ID = getSalaryPayableAcct_ID(fractionAdjust_Element);
		if(fractionAdjust_Element_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Fraction Adjust Account Not Found For Element Value : "+fractionAdjust_Element);
			return;
		}
		else {
			MElementValue ev = new MElementValue(Env.getCtx(),fractionAdjust_Element_ID, null);
			if(ev.isDocControlled()) {
				FDialog.error(m_WindowNo, form, "Error", "Account is document controlled For Fraction Adjust."
							+" <br> Account Element : "+ev.getValue()+"-"+ev.getName());
				return;							
			}
		}
	
		int fractionAdjust_FunctionLine_ID= getfractionFunctionLine_ID(fractionAdjust_Function,fractionAdjust_FunctionLine);
		if(fractionAdjust_FunctionLine_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Function Line Not Found Form Fraction Adjustment."
					+" <br> Function : "+fractionAdjust_Function
					+"<br> Dept : "+fractionAdjust_FunctionLine);
			return;
		}
		

		//===================Start Provision Account Element Checking added on 2022-09-21
		
		if(hrPeriod.IsProvision()) {
			ArrayList provisionData=getPayrollProvision(org_IDs);
			
			if(provisionData != null && provisionData.size() > 0) {
	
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
		}
		//===================End Provision Account Element Checking
		
		
		Timestamp docDate=new Timestamp(System.currentTimeMillis());
		boolean isBtachCreated=false;
		MJournalBatch batch=null;
		boolean isJournalCreated = false;
		MJournal journal=null;

		int jline=10;
		
		try
		{
			trx = Trx.get(Trx.createTrxName("WConfirmAppOrder"), true);
			System.out.println("WConfirmAppOrder.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
				set_TrxName(trx.getTrxName());
				
				//ArrayList pstingData=getData(0,org_IDs);
				//BigDecimal totalJournal_amt=Env.ZERO;
				
				if(empData != null && empData.size() > 0) {
					for(int j=0;j<empData.size() && (isCommit == true);j++) {
						Vector line = (Vector)empData.get(j);
						int parentOrg_ID=(Integer)line.get(0);
						int org_id=(Integer)line.get(1);
						int bp_id=(Integer)line.get(2);
						int emp_id=(Integer)line.get(3);
						int hr_functionLine_id=(Integer)line.get(4);
						int bankAccount_id=(Integer)line.get(5);
						BigDecimal amount=(BigDecimal)line.get(6);
						BigDecimal payable_amount=(BigDecimal)line.get(7);
						String payType=(String)line.get(8);
						BigDecimal charge_percent=(BigDecimal)line.get(9);
						BigDecimal charge_amt=(BigDecimal)line.get(10);
						BigDecimal tax_amt=(BigDecimal)line.get(11); //===========Added on 2022-09-28 by shusmita
						BigDecimal adv_amt=(BigDecimal)line.get(12); //===========Added on 2023-01-22 by shusmita

						MOrg org= new MOrg(Env.getCtx(),org_id,null);

						X_T_EmpSalaryPayable  pd=new X_T_EmpSalaryPayable(Env.getCtx(), 0, get_TrxName());
						pd.setAD_Org_ID(org_id);
						pd.setHR_Period_ID(HR_Period_ID);
						pd.setHR_Employee_FunctionLine_ID(hr_functionLine_id);
						pd.setC_BPartner_ID(bp_id);
						pd.setHR_Employee_ID(emp_id);
						if(bankAccount_id>0)
							pd.setC_BankAccount_ID(bankAccount_id);
						pd.setAmount(amount);
						pd.setPayAmt(payable_amount);
						pd.setpayroll_paytype(payType);
						pd.setcharge_percent(charge_percent);
						pd.setcharge_amt(charge_amt);
						pd.setTaxAmt(tax_amt); //===========Added on 2022-09-28 by shusmita
						pd.setadvAmt(adv_amt);  //===========Added on 2023-01-22 by shusmita
						
						
						if(!pd.save()) {
							isCommit=false;
							info=info+" Payroll Posting Data Not Saved. Org : "+org.getName();
						}
						
						
						/*int org_id=(Integer)line.get(0);
						int hr_function_id=(Integer)line.get(1);
						int hr_functionLine_id=(Integer)line.get(2);
						int c_charge_id =(Integer)line.get(3);
						int c_bankaccount_id =(Integer)line.get(4);
						BigDecimal amount=(BigDecimal)line.get(5);
						int c_elementvalue_id =(Integer)line.get(6);
						int parentOrg_ID =(Integer)line.get(7);							
						String payType=(String)line.get(8);	
						BigDecimal charge_percent=(BigDecimal)line.get(9);
						BigDecimal charge_amount=(BigDecimal)line.get(10);
						MOrg org= new MOrg(Env.getCtx(),org_id,null);

						X_T_HR_PayrollPostingData  pd=new X_T_HR_PayrollPostingData(Env.getCtx(), 0, get_TrxName());
						pd.setAD_Org_ID(org_id);
						pd.setHR_Period_ID(HR_Period_ID);
						pd.setHR_Employee_Function_ID(hr_function_id);
						pd.setHR_Employee_FunctionLine_ID(hr_functionLine_id);
						pd.setC_Charge_ID(c_charge_id);
						if(c_bankaccount_id>0)
							pd.setC_BankAccount_ID(c_bankaccount_id);
						pd.setAmount(amount);
						pd.setAccount_ID(c_elementvalue_id);
						pd.setpayroll_payType(payType);
						pd.setcharge_percent(charge_percent);
						pd.setcharge_amt(charge_amount);
						
						if(!pd.save()) {
							isCommit=false;
							info=info+" Payroll Posting Data Not Saved. Org : "+org.getName();
						}*/
					}
				}
				
				if(hrPeriod.IsProvision() && isCommit) {
				
				for (int i = 0; i < m_selectionList.size() && (isCommit == true); i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)) && (isCommit == true))
					{				
						Vector orgline = (Vector)orgList.get(i);				
						int org_ID=(Integer)orgline.get(0);				
						MOrg org= new MOrg(Env.getCtx(),org_ID,null);
						
						//isJournalCreated=false;
						//int jline=10;
						
						ArrayList payrollPostingData=new ArrayList(); // getJournalData(0, ""+org_ID); //getPayrollPostingData(org_ID);
						
						if(pstingDataMap.containsKey(org_ID))
						{
							payrollPostingData=(ArrayList)pstingDataMap.get(org_ID);
						}
						//ArrayList postingData=getData(org_ID,"");
						BigDecimal totalJournal_amt=Env.ZERO;
						BigDecimal bkash_totalJournalCharge_amt=Env.ZERO;
						BigDecimal agent_totalJournalCharge_amt=Env.ZERO;
						
						BigDecimal totalDebit_amt=Env.ZERO;
						BigDecimal totalCredit_amt=Env.ZERO;
						BigDecimal totalTax_amt=Env.ZERO;

						if(payrollPostingData != null && payrollPostingData.size() > 0) {
							for(int j=0;j<payrollPostingData.size() && (isCommit == true);j++) {
								Vector line = (Vector)payrollPostingData.get(j);
								int parentOrg_ID =(Integer)line.get(0);
								int org_id=(Integer)line.get(1);
								int hr_functionLine_id=(Integer)line.get(2);
								int c_elementvalue_id =(Integer)line.get(3);	
								BigDecimal amount=((BigDecimal)line.get(4)).setScale(4,BigDecimal.ROUND_HALF_UP);
								int M_Product_ID =(Integer)line.get(5);	 //===Added on 2023-01-29
								
								//=========Added by shusmita on 2022-09-28
								MElementValue ev = new MElementValue(Env.getCtx(),c_elementvalue_id,get_TrxName());
								if(ev.getValue().equals(withHoldingTax_Element)) {
									totalTax_amt=totalTax_amt.add(amount);
									continue;
								}
								//=========End by shusmita on 2022-09-28
								
								/*Vector line = (Vector)payrollPostingData.get(j);
								int org_id=(Integer)line.get(0);
								int hr_function_id=(Integer)line.get(1);
								int hr_functionLine_id=(Integer)line.get(2);
								int c_elementvalue_id =(Integer)line.get(3);
								BigDecimal amount=(BigDecimal)line.get(4);
								int ptype =(Integer)line.get(5);
								int parentOrg_ID =(Integer)line.get(6);	*/
								
								
								//==============Create GL Journal For Provision======
								if(!isBtachCreated && isCommit) {
									batch=new MJournalBatch(Env.getCtx(), 0, get_TrxName());
									batch.setAD_Org_ID(parentOrg_ID);
									batch.setC_Period_ID(hrPeriod.getC_Period_ID());
									batch.setDateAcct(hrPeriod.getEndDate());
									batch.setDateDoc(docDate);
									batch.setDescription("Payroll salary provision for the period: "+hrPeriod.getName());
									
									batch.setPostingType("A"); //Actual
									batch.setDocStatus("DR");
									batch.setDocAction("CO");
									batch.setGL_Category_ID(1000000); //standard
									batch.setC_Currency_ID(322); //BDT
									batch.setC_DocType_ID(1000001); //GL Journal Batch
									if(!batch.save()) {
										isCommit=false;
										info=info+" Journal Batch Not Saved. Org : "+org.getName();
									}
									else {
										isBtachCreated=true;
										global_Info=global_Info+" Salary Provision Journal Batch : "+batch.getDocumentNo();
									}
									//int batch_id=batch.get_ID();
								}
								
								if(!isJournalCreated && isBtachCreated && isCommit && batch != null && batch.getGL_JournalBatch_ID() > 0 ) {
									journal=new MJournal(Env.getCtx(), 0, get_TrxName());
									journal.setGL_JournalBatch_ID(batch.getGL_JournalBatch_ID());
									journal.setAD_Org_ID(parentOrg_ID); //parentOrg_ID
									journal.setC_Period_ID(hrPeriod.getC_Period_ID());
									journal.setDateAcct(hrPeriod.getEndDate());
									journal.setDateDoc(docDate);
									journal.setDescription("Payroll salary provision for the period: "+hrPeriod.getName());
									
									journal.setC_AcctSchema_ID(1000000);
									journal.setC_ConversionType_ID(114);
									journal.setDocStatus("DR");
									journal.setDocAction("CO");
									journal.setPostingType("A"); //Actual
									journal.setGL_Category_ID(1000000); //standard
									journal.setC_Currency_ID(322); //BDT
									journal.setC_DocType_ID(1000000); //GL Journal Batch
									if(!journal.save()) {
										isCommit=false;
										info=info+" Journal Not Saved. Org : "+org.getName();
									}		
									else {
										isJournalCreated=true;
									}
								}
								
								if(isJournalCreated && isCommit && journal != null && journal.getGL_Journal_ID() > 0 
										&& amount.compareTo(Env.ZERO) != 0) {
									MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
									journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
									journalLine.setAD_Org_ID(org_ID);
									journalLine.setDateAcct(hrPeriod.getEndDate());
									//journalLine.setHR_Employee_Function_ID(hr_function_id);
									journalLine.setUser1_ID(hr_functionLine_id);
									journalLine.setDescription("Payroll salary provision for the period: "+hrPeriod.getName());
									journalLine.setC_Currency_ID(322); //BDT
									journalLine.setC_ConversionType_ID(114);
									journalLine.setAccount_ID(c_elementvalue_id);
									journalLine.setLine(jline);
									journalLine.setM_Product_ID(M_Product_ID); //===Added on 2023-01-29 by Shusmita
									
									if(amount.compareTo(Env.ZERO) > 0)
									{
										journalLine.setAmtAcctDr(amount);
										journalLine.setAmtSourceDr(amount);
										totalDebit_amt=totalDebit_amt.add(amount);
									}
									else if(amount.compareTo(Env.ZERO) < 0)
									{
										journalLine.setAmtAcctCr(amount.abs());
										journalLine.setAmtSourceCr(amount.abs());
										totalCredit_amt=totalCredit_amt.add(amount.abs());
									}

									if(!journalLine.save()) {
										isCommit=false;
										info=info+" Journal Line Not Saved. Org : "+org.getName();
									}		
									else {
										totalJournal_amt=totalJournal_amt.add(amount);
										jline=jline+10;
									}									
								}											
							}
							
							//=====BKash,Agent Banking charge and fraction adjustment ===
							ArrayList chargeAmtList=getChargeData(org_ID);
							if(chargeAmtList != null && chargeAmtList.size() > 0) {
								for(int j=0;j<chargeAmtList.size() && (isCommit == true);j++) {
									Vector cline = (Vector)chargeAmtList.get(j);
									int org_id=(Integer)cline.get(0);
									int hr_functionLine_id=(Integer)cline.get(1);
									String paytype=(String) cline.get(2);			
									BigDecimal amount=((BigDecimal) cline.get(3)).setScale(4,BigDecimal.ROUND_HALF_UP);
									int ptype=(Integer)cline.get(4);	
									

									String extra_desc="";
									int c_elementvalue_id=0;

									if(ptype == 1) {
										extra_desc="| BKash Charge ";
										c_elementvalue_id=payrollProcessingAcct_ID;
									}
									if(ptype == 2) {
										extra_desc="| DBBL Agent Banking Charge ";
										c_elementvalue_id=payrollProcessingAcct_ID;
									}
									if(ptype == 3) {
										extra_desc="| Fraction Adjustment ";
										c_elementvalue_id=fractionAdjust_Element_ID;
										hr_functionLine_id=fractionAdjust_FunctionLine_ID;
									}

									if(isJournalCreated && isCommit && journal != null && journal.getGL_Journal_ID() > 0 
											&& amount.compareTo(Env.ZERO) != 0) {
										MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
										journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
										journalLine.setAD_Org_ID(org_ID);
										journalLine.setDateAcct(hrPeriod.getEndDate());
										journalLine.setUser1_ID(hr_functionLine_id);
										journalLine.setDescription("Payroll salary provision for the period: "+hrPeriod.getName()+extra_desc);
										journalLine.setC_Currency_ID(322); //BDT
										journalLine.setC_ConversionType_ID(114);
										journalLine.setAccount_ID(c_elementvalue_id);
										journalLine.setM_Product_ID(chargeAmt_Dr_Prod_ID); //Added on 2025-04-10
										journalLine.setLine(jline);
										if(amount.compareTo(Env.ZERO) > 0)
										{
											journalLine.setAmtAcctDr(amount);
											journalLine.setAmtSourceDr(amount);
											totalDebit_amt=totalDebit_amt.add(amount);
										}
										else if(amount.compareTo(Env.ZERO) < 0)
										{
											journalLine.setAmtAcctCr(amount.abs());
											journalLine.setAmtSourceCr(amount.abs());
											totalCredit_amt=totalCredit_amt.add(amount.abs());
										}
		
										if(!journalLine.save()) {
											isCommit=false;
											info=info+" Journal Line Not Saved. Org : "+org.getName();
										}		
										else {
											if(ptype == 1)
												bkash_totalJournalCharge_amt=bkash_totalJournalCharge_amt.add(amount);
											if(ptype == 2)
												agent_totalJournalCharge_amt=agent_totalJournalCharge_amt.add(amount);
											if(ptype == 3)
												totalJournal_amt=totalJournal_amt.add(amount);
											
											jline=jline+10;
										}									
									}
								}
							}
							
							if(isJournalCreated && isCommit && journal != null && journal.getGL_Journal_ID() > 0 
									&& bkash_totalJournalCharge_amt.compareTo(Env.ZERO) != 0 && accruedExpenditure_ID > 0) {
								MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
								journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
								journalLine.setAD_Org_ID(org_ID);
								journalLine.setDateAcct(hrPeriod.getEndDate());
								//journalLine.setHR_Employee_Function_ID(hr_function_id);
								//journalLine.setUser1_ID(hr_functionLine_id);
								journalLine.setDescription("Payroll salary provision for the period: "+hrPeriod.getName()+" | BKash Charge");
								journalLine.setC_Currency_ID(322); //BDT
								journalLine.setC_ConversionType_ID(114);
								journalLine.setAccount_ID(accruedExpenditure_ID);
								journalLine.setM_Product_ID(accruedExpenditure_Prod_ID); //Added on 2023-01-29
								journalLine.setLine(jline);
								if(bkash_totalJournalCharge_amt.compareTo(Env.ZERO) < 0)
								{
									journalLine.setAmtAcctDr(bkash_totalJournalCharge_amt.abs());
									journalLine.setAmtSourceDr(bkash_totalJournalCharge_amt.abs());
								}
								else if(bkash_totalJournalCharge_amt.compareTo(Env.ZERO) > 0)
								{
									journalLine.setAmtAcctCr(bkash_totalJournalCharge_amt.abs());
									journalLine.setAmtSourceCr(bkash_totalJournalCharge_amt.abs());
								}

								if(!journalLine.save()) {
									isCommit=false;
									info=info+" Journal Line Not Saved For BKash Banking Charge.";
								}
								else {
									jline=jline+10;
								}
							}
							
							if(isJournalCreated && isCommit && journal != null && journal.getGL_Journal_ID() > 0 
									&& agent_totalJournalCharge_amt.compareTo(Env.ZERO) != 0 && accruedExpenditure_ID > 0) {
								MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
								journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
								journalLine.setAD_Org_ID(org_ID);
								journalLine.setDateAcct(hrPeriod.getEndDate());
								//journalLine.setHR_Employee_Function_ID(hr_function_id);
								//journalLine.setUser1_ID(hr_functionLine_id);
								journalLine.setDescription("Payroll salary provision for the period: "+hrPeriod.getName()+" | Agent Banking Charge");
								journalLine.setC_Currency_ID(322); //BDT
								journalLine.setC_ConversionType_ID(114);
								journalLine.setAccount_ID(accruedExpenditure_ID);
								journalLine.setM_Product_ID(accruedExpenditure_Prod_ID); //Added on 2023-01-29
								journalLine.setLine(jline);
								if(agent_totalJournalCharge_amt.compareTo(Env.ZERO) < 0)
								{
									journalLine.setAmtAcctDr(agent_totalJournalCharge_amt.abs());
									journalLine.setAmtSourceDr(agent_totalJournalCharge_amt.abs());
								}
								else if(agent_totalJournalCharge_amt.compareTo(Env.ZERO) > 0)
								{
									journalLine.setAmtAcctCr(agent_totalJournalCharge_amt.abs());
									journalLine.setAmtSourceCr(agent_totalJournalCharge_amt.abs());
								}

								if(!journalLine.save()) {
									isCommit=false;
									info=info+" Journal Line Not Saved For Agent Banking Charge.";
								}
								else {
									jline=jline+10;
								}
							}
							//====End BKash,Agent Banking charge and fraction adjustment ===
							
							//============Check if debit credit match or not===================
							
							if(agent_totalJournalCharge_amt.compareTo(Env.ZERO) < 0)
							{
								totalDebit_amt=totalDebit_amt.add(agent_totalJournalCharge_amt.abs());
							}
							else if(agent_totalJournalCharge_amt.compareTo(Env.ZERO) > 0)
							{
								totalCredit_amt=totalCredit_amt.add(agent_totalJournalCharge_amt.abs());
							}
							
							if(bkash_totalJournalCharge_amt.compareTo(Env.ZERO) < 0)
							{
								totalDebit_amt=totalDebit_amt.add(bkash_totalJournalCharge_amt.abs());
							}
							else if(bkash_totalJournalCharge_amt.compareTo(Env.ZERO) > 0)
							{
								totalCredit_amt=totalCredit_amt.add(bkash_totalJournalCharge_amt.abs());
							}
							
							if(totalJournal_amt.compareTo(Env.ZERO) < 0)
							{
								totalDebit_amt=totalDebit_amt.add(totalJournal_amt.abs());
							}
							else if(totalJournal_amt.compareTo(Env.ZERO) > 0)
							{
								totalCredit_amt=totalCredit_amt.add(totalJournal_amt.abs());
							}
							
							//=========Added by shusmita on 2022-09-28
							
							//=========End by shusmita on 2022-09-28
							
							
							BigDecimal diff_amt=totalDebit_amt.subtract(totalCredit_amt);
							
							if((diff_amt.abs()).compareTo(Env.ZERO) != 0 && (diff_amt.abs()).compareTo(Env.ONE) < 0) {
								totalDebit_amt=totalDebit_amt.add(diff_amt);							
								totalJournal_amt=totalJournal_amt.add(diff_amt);
							}
							
							//====End Checking
						
							if(isJournalCreated && isCommit && journal != null && journal.getGL_Journal_ID() > 0 
									&& totalJournal_amt.compareTo(Env.ZERO) != 0 && salaryPayableAcct_ID > 0) {
								MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
								journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
								journalLine.setAD_Org_ID(org_ID);
								journalLine.setDateAcct(hrPeriod.getEndDate());
								//journalLine.setHR_Employee_Function_ID(hr_function_id);
								//journalLine.setUser1_ID(hr_functionLine_id);
								journalLine.setDescription("Payroll salary provision for the period: "+hrPeriod.getName());
								journalLine.setC_Currency_ID(322); //BDT
								journalLine.setC_ConversionType_ID(114);
								journalLine.setAccount_ID(salaryPayableAcct_ID);
								journalLine.setM_Product_ID(salaryPayable_Prod_ID); //===Added on 2023-01-29
								journalLine.setLine(jline);
								if(totalJournal_amt.compareTo(Env.ZERO) < 0)
								{
									journalLine.setAmtAcctDr(totalJournal_amt.abs());
									journalLine.setAmtSourceDr(totalJournal_amt.abs());
								}
								else if(totalJournal_amt.compareTo(Env.ZERO) > 0)
								{
									journalLine.setAmtAcctCr(totalJournal_amt.abs());
									journalLine.setAmtSourceCr(totalJournal_amt.abs());
								}

								if(!journalLine.save()) {
									isCommit=false;
									info=info+" Journal Line Not Saved.";
								}
								else {
									jline=jline+10;
								}	
							}
							
							
							
						}
						else {
							isCommit=false;
							info=info+" No Payroll Posting Data Found.";
						}
					}
				}
				
				//=================Complete Journal Batch
				
				if(isBtachCreated && isCommit && batch != null && batch.getGL_JournalBatch_ID() > 0 ) 
				{
					boolean isProcessed=batch.processIt(batch.DOCACTION_Complete);
					
					if(!isProcessed) {
						isCommit=false;
						info=info+" Journal Batch Not Completed."+batch.getProcessMsg();
					}
					else {
						batch.setDocStatus(batch.DOCSTATUS_Completed);
						batch.setDocAction(batch.DOCACTION_Close);
						if(!batch.save()) {
							isCommit=false;
							info=info+" Journal Batch Not Updated.";
						}
					}
				}
			}
			else {
				info=info+" Only Temporary Table Data Saved For Payroll Posting .";
					
			}
				
				//===================
				//=========End
				
				//=================Create Provision For Festival Bonus,Leave Encashment and Gratuity=============

				if(hrPeriod.IsProvision() && isCommit) {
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
							
							//===Added on 2024-02-28 by Shusmita
							BigDecimal t_gratuity_total=(BigDecimal)line.get(13);
							BigDecimal t_gratuity_table=(BigDecimal)line.get(14);
							
							if(t_leave_provision != null && t_leave_provision.compareTo(Env.ZERO) != 0) {
								boolean isEmpProvisionCreated=createEmpPayrollProvision(hr_employee_id,bp_id,org_id,hr_function_id,hr_functionLine_id,"Leave Encashment"
										,emp_group,month_days,service_year,basic_salary,service_days,t_leave_provision,Env.ZERO,Env.ZERO);
								if(!isEmpProvisionCreated) {
									isCommit=false;
									info=info+" Employee Wise Provision Not Created.";
								}
							}
							if(t_bonus_provision != null && t_bonus_provision.compareTo(Env.ZERO) != 0) {
								boolean isEmpProvisionCreated=createEmpPayrollProvision(hr_employee_id,bp_id,org_id,hr_function_id,hr_functionLine_id,"Festival Bonus"
										,emp_group,month_days,service_year,basic_salary,service_days,t_bonus_provision,Env.ZERO,Env.ZERO);
								if(!isEmpProvisionCreated) {
									isCommit=false;
									info=info+" Employee Wise Provision Not Created.";
								}
							}
							if(t_gratuity_provision != null && t_gratuity_provision.compareTo(Env.ZERO) != 0) {
								boolean isEmpProvisionCreated=createEmpPayrollProvision(hr_employee_id,bp_id,org_id,hr_function_id,hr_functionLine_id,"Gratuity"
										,emp_group,month_days,service_year,basic_salary,service_days,t_gratuity_provision,t_gratuity_total,t_gratuity_table);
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
								
								global_Info=global_Info+"</br><b><font color=blue>Gartuity/Festival Bonus/Leave Encashment Provision Journal Batch : "+batch1.getDocumentNo()+"</font></b>";
	
							}
							else {
								isCommit=false;
								info=info+" Bonus/Leave/Gratuity Provision Journal Not Created.";
							}
						}
						
						//===============For February-24 Gratuity Provision with adjustment on 2024-02-28 by Shusmita
						
						/*if(isCommit != false) {
							
							int provisionJournalBatch_ID=createGratuityProvision_Feb24(org_IDs);
							
							if(provisionJournalBatch_ID > 0) {
								
								MJournalBatch batch1=new MJournalBatch(Env.getCtx(),provisionJournalBatch_ID, get_TrxName());
								
								global_Info=global_Info+"</br><b><font color=blue>Gartuity Provision For Feb-24  Journal Batch : "+batch1.getDocumentNo()+"</font></b>";
	
							}
							else {
								isCommit=false;
								info=info+" Gratuity Provision For Feb-24 Journal Not Created.";
							}
						}*/
						
						//===End February-24
					}
				}

				//====End of creating provision
							
				if( isCommit != false)
				{
					 trx.commit();						
					 addOrder();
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
				info =info+ " Transaction Rolled Back.Exception Found."+e.getMessage();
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
	
	//===============For Creating Gratuity/Festival Bonus/Annual Leave Encashment Provision added on 2022-09-21
	

	private boolean createEmpPayrollProvision(int emp_ID,int bp_ID,int org_id,int hr_function_id,int hr_functionLine_id,String type
			,String emp_group,int month_days,int service_year,BigDecimal basic_salary,int service_days,BigDecimal amount
			,BigDecimal total_gratuity,BigDecimal total_gratuity_table) //===Added on 2024-02-28 by Shusmita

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
			
			//===Added on 2024-02-28 by Shusmita
			pv.settotal_gratuity(total_gratuity);
			pv.settotal_gratuity_table(total_gratuity_table);
			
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
		
		int provisionProd_FestBonus_ID = getServiceProd_ID(fest_provisionPayable_Prod);
		int provisionProd_leave_ID = getServiceProd_ID(leave_provisionPayable_Prod);
		int provisionProd_gratuity_ID = getServiceProd_ID(gratuity_provisionPayable_Prod);
		
		
		int m_leaveEncash_Provision_Prod_ID = getServiceProd_ID(m_leaveEncash_Provision_Prod);
		int nm_leaveEncash_Provision_Prod_ID = getServiceProd_ID(nm_leaveEncash_Provision_Prod);
		int m_festBonus_Provision_Prod_ID = getServiceProd_ID(m_festBonus_Provision_Prod);
		int nm_festBonus_Provision_Prod_ID = getServiceProd_ID(nm_festBonus_Provision_Prod);
		int m_gratuity_Provision_Prod_ID = getServiceProd_ID(m_gratuity_Provision_Prod);
		int nm_gratuity_Provision_Prod_ID = getServiceProd_ID(nm_gratuity_Provision_Prod);

		HashMap provisionMap=new HashMap ();
		
		for(int j=0;j<provisionData.size();j++) {
			Vector line = (Vector)provisionData.get(j);
			
			int parent_org_id=(Integer)line.get(0);				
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
			int parentOrg_ID =(Integer)iterator.next();
		
			ArrayList provisionData_list=(ArrayList)provisionMap.get(parentOrg_ID);
			
			BigDecimal total_leave_provision_amount=Env.ZERO;
			BigDecimal total_fest_provision_amount=Env.ZERO;
			BigDecimal total_gratuity_provision_amount=Env.ZERO;
			MOrg porg= new MOrg(Env.getCtx(),parentOrg_ID,null);

			String linedesc="";
			int provPayableAcct_ID=0;
			
			for(int j=0;j<provisionData_list.size();j++) {
				Vector line = (Vector)provisionData_list.get(j);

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
	
				MOrg org= new MOrg(Env.getCtx(),org_id,null);
								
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
						//global_Info=global_Info+" Provision Journal Batch : "+batch.getDocumentNo();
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
											,m_leaveEncash_Provision_Element_ID,jline,org_id,linedesc,m_leaveEncash_Provision_Prod_ID);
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
											,nm_leaveEncash_Provision_Element_ID,jline,org_id,linedesc,nm_leaveEncash_Provision_Prod_ID);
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
											,m_festBonus_Provision_Element_ID,jline,org_id,linedesc,m_festBonus_Provision_Prod_ID);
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
											,nm_festBonus_Provision_Element_ID,jline,org_id,linedesc,nm_festBonus_Provision_Prod_ID);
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
											,m_gratuity_Provision_Element_ID,jline,org_id,linedesc,m_gratuity_Provision_Prod_ID);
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
											,nm_gratuity_Provision_Element_ID,jline,org_id,linedesc,nm_gratuity_Provision_Prod_ID);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_gratuity_provision_amount=total_gratuity_provision_amount.add(nm_gratuity_provision);
						jline=jline+10;
					}
				}
									
			}

			//================Annual Leave Encashment=================
			if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
					&& total_leave_provision_amount.compareTo(Env.ZERO) != 0) {
				linedesc="7002_Annual Leave Compensation ";
				boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),total_leave_provision_amount.negate(),0
										,provisionPayableAcct_ID,jline,parentOrg_ID,linedesc,provisionProd_leave_ID);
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
										,provisionPayableAcct_ID,jline,parentOrg_ID,linedesc,provisionProd_FestBonus_ID);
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
										,gratuityProvPayable_ID,jline,parentOrg_ID,linedesc,provisionProd_gratuity_ID);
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
			,String linedesc,int serviceProd_ID)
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
			journalLine.setM_Product_ID(serviceProd_ID);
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
	
	//==========End creating provision
	
	private ArrayList getJournalData(int org_ID,String p_AD_Org_ID)
	{
		ArrayList alldata=new ArrayList();
					
		String sql=" Select 	parent_org(emp_Org_id) as parentOrg_ID,emp_Org_id  \n" + 
				//"	,(select hr_employee_function_id from hr_employee_functionline where hr_employee_functionline_id=m.hr_employee_functionline_id) as hr_employee_function_id  \n" + 
				"	,hr_employee_functionline_id,account_id,sum(coalesce(amount,0))::numeric(30,10) amount,M_Product_ID   	\n" + 
				"From  \n" + 
				" \n" + 
				"(  \n" + 
				"SELECT (case when e.org_id is not null then e.org_id else p.ad_org_id end) as emp_Org_id \n" + 
				"	,e.hr_employee_functionline_id as hr_employee_functionline_id ,c.hr_concept_id   \n" + 
				"	,sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end) as amount     \n" + 
				"	,case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03')    \n" + 
				"		then (select user2_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID)   \n" + 
				"	else (select user1_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID) end as account_id  \n" + 
				" ,case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03')     \n" + 
				"		then (select NM_M_Product_ID from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID)    \n" + 
				"	else (select M_Product_ID from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID) end as M_Product_ID   "+
				"\n" + 
				"	   \n" + 
				"FROM    HR_Movement mv      \n" + 
				"	JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID)      \n" + 
				"	JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID)      \n" + 
				"	JOIN HR_Job j ON (mv.HR_Job_ID = j.HR_Job_ID)       \n" + 
				" 	Join HR_Employee e ON ( mv.C_BPartner_ID = e.C_BPartner_ID ) \n" + 
				"	  \n" + 
				"WHERE 	mv.hr_process_id in (select hr_process_id from hr_process pr where pr.HR_Period_ID = "+HR_Period_ID+")   \n" + 
				"	and ( p.ad_org_id in ("+p_AD_Org_ID+") or e.org_id in ("+p_AD_Org_ID+"))  \n" + 
				"	and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214 \n" +  //===exclude Kazi media Ltd
				"	and (case when e.org_id is not null then e.org_id else p.ad_org_id end) not in (select distinct ad_org_id from T_EmpSalaryPayable where hr_period_id="+HR_Period_ID+")\n" + 
				"group by emp_Org_id,hr_employee_functionline_id,c.hr_concept_id,account_id,M_Product_ID  \n" + 
				")m\n" + 
				"\n" + 
				"group by emp_Org_id,hr_employee_functionline_id,account_id,parentOrg_ID,M_Product_ID \n" + 
				"order by parentOrg_ID,emp_Org_id,hr_employee_functionline_id,account_id"
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int parentOrg_ID=rs.getInt(1);
				int org_id=rs.getInt(2);
				int hr_functionLine_id=rs.getInt(3);
				int account_id=rs.getInt(4);
				BigDecimal amount=rs.getBigDecimal(5);
				int M_Product_ID = rs.getInt(6);

				Vector line = new Vector();
				line.add(parentOrg_ID);
				line.add(org_id);
				line.add(hr_functionLine_id);
				line.add(account_id);
				line.add(amount);
				line.add(M_Product_ID);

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
	
	private ArrayList getEmpData(int org_ID,String p_AD_Org_ID)
	{
		ArrayList alldata=new ArrayList();		
					
		String sql=" Select parent_org(emp_Org_id) as parentOrg_ID,emp_Org_id,C_BPartner_ID,HR_Employee_ID\n" + 
				"	,hr_employee_functionline_id\n" + 
				"	,case 	when bank_name ilike '%Dutch bangla%' then (Select payroll.c_bankAccount1_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.payroll_ID)  \n" + 
				//"		when bank_name ilike '%Islami Bank%' then (Select payroll.c_bankAccount2_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.payroll_ID)  \n" + //===blocked on 02-06-25 by shusmita
				"		when bank_name ilike '%Standard Chartered Bank%' then (Select payroll.c_bankAccount2_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.payroll_ID)  \n" +  //===Added on 02-06-25 by shusmita

				"		when bank_name ilike '%BRAC Bank%' then (Select payroll.c_bankAccount3_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.payroll_ID)   \n" + 
				"		when bank_name ilike '%bKash%' then (Select payroll.c_bankAccount4_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.payroll_ID)   \n" + 
				"		when bank_name ilike '%Eastern Bank%' then (Select payroll.c_bankAccount5_id from HR_Payroll payroll where payroll.HR_Payroll_ID = m.payroll_ID)  \n" +  //===Added on 07-10-26 by shusmita
				"	end as bankaccount_id  \n" + 
				"	,sum(coalesce(amount,0))::numeric(30,10) amount,sum(coalesce(payable_amount,0)) payable_amount  \n" + 
				"	,(case	when bank_name ilike '%Dutch bangla%' and bank_name not ilike '%Agent Banking%' then 'Bank' \n" + 
			//	"		when bank_name ilike '%Islami Bank%' then 'Bank' \n" +  //===blocked on 02-06-25 by shusmita
				"		when bank_name ilike '%Standard Chartered Bank%' then 'Bank' \n" + //===Added on 02-06-25 by shusmita
				"		when bank_name ilike '%BRAC Bank%' then 'Bank' \n" + 
				"		when bank_name ilike '%Eastern Bank%' then 'Bank' \n" + //===Added on 07-10-26 by shusmita

				"		when bank_name ilike '%bKash%' then 'BKash' \n" + 
				"		when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then 'AgentBanking' \n" + 
				"		when bank_name is null then 'Cash' \n" + 
				"	end ) as payType \n" + 
				"	,(case	when bank_name ilike '%bKash%' then charge_percent \n" + 
				"		when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then charge_percent \n" + 
				"		else 0 \n" + 
				"	end ) as bcharge_percent \n" + 
				"	,sum( \n" + 
				"	case 	when bank_name ilike '%bKash%' then (coalesce(payable_amount,0)*coalesce(charge_percent,0))/100 \n" + 
				"		when bank_name ilike '%Dutch bangla%' and bank_name ilike '%Agent Banking%' then (coalesce(payable_amount,0)*coalesce(charge_percent,0))/100 \n" + 
				"	else 0 \n" + 
				"	end ) as bcharge_amt \n" + 
				" ,sum(coalesce(tax_amount,0)) tax_amount,sum(coalesce(adv_amount,0)) adv_amount \n"+
				"From  \n" + 
				"  \n" + 
				"( \n" + 
				"Select emp_Org_id,hr_employee_functionline_id,amount,payable_amount,tax_amount,adv_amount,payroll_ID ,C_BPartner_ID,HR_Employee_ID\n" + 
				"	,(Select name from C_Bank where C_Bank_ID=bank_ID) as bank_name \n" + 
				"	,(Select coalesce(charge_percent,0) from C_Bank where C_Bank_ID=bank_ID) as charge_percent \n" + 
				"from \n" + 
				" \n" + 
				"(  \n" + 
				"SELECT (case when e.org_id is not null then e.org_id else p.ad_org_id end) as emp_Org_id,mv.C_BPartner_ID \n" + 
				"	,e.HR_Employee_ID,e.hr_employee_functionline_id as hr_employee_functionline_id \n" + 
				" 	,sum(case when (Select value from C_ElementValue where C_ElementValue_ID=\n" + 
				"	(case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03')     \n" + 
				"		then (select user2_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID)    \n" + 
				"	else (select user1_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID) end )\n" + 
				"\n" + 
				"	)='"+withHoldingTax_Element+"' then ((case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end)) end) as tax_amount \n"+
				"	,sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end) as amount  \n" + 
				"	,round(sum(case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end),0) as payable_amount        \n" + 
				" 	,(case when e.org_id is not null then (Select max(HR_Payroll_ID) from HR_Payroll where HR_Payroll.AD_org_ID=e.org_id and isActive='Y')  \n" + 
				"	 else p.HR_Payroll_ID end) as payroll_ID \n" + 
				"	\n" + 
				"	,(Select max(bk.c_bank_id) from c_bp_bankAccount ebk,c_bank bk where ebk.c_bank_id = bk.c_bank_id   \n" + 
				"	and mv.C_BPartner_ID = ebk.C_BPartner_ID and ebk.isActive='Y' and bk.isActive='Y') as bank_ID  \n" + 
				" 	,sum(case when (Select value from C_ElementValue where C_ElementValue_ID=\n" + 
				"	(case 	when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03')    \n" + 
				"		then (select user2_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID)   \n" + 
				"	else (select user1_id from HR_Concept_Acct ca where ca.HR_Concept_ID=c.HR_Concept_ID) end )\n" + 
				"	)='"+empAdvPayment_Element+"' then ((case when c.accountsign='C' then COALESCE(mv.amount,0)*-1 else COALESCE(mv.amount,0) end)) end) as adv_amount  \n"+
				"	   \n" + 
				" FROM    HR_Movement mv      \n" + 
				"	JOIN HR_Concept c ON (mv.HR_Concept_ID = c.HR_Concept_ID)      \n" + 
				"	JOIN HR_process p ON (mv.HR_Process_ID = p.HR_Process_ID)      \n" + 
				"	JOIN HR_Job j ON (mv.HR_Job_ID = j.HR_Job_ID)       \n" + 
				" 	Join HR_Employee e ON ( mv.C_BPartner_ID = e.C_BPartner_ID ) \n" + 
				"	  \n" + 
				"WHERE 	mv.hr_process_id in (select hr_process_id from hr_process pr where pr.HR_Period_ID = "+HR_Period_ID+")   \n" + 
				"	and ( p.ad_org_id in ("+p_AD_Org_ID+") or e.org_id in ("+p_AD_Org_ID+"))  \n" + 
				"	and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214 \n" +  //===exclude Kazi media Ltd
				"	and (case when e.org_id is not null then e.org_id else p.ad_org_id end) not in (select distinct ad_org_id from T_EmpSalaryPayable where hr_period_id="+HR_Period_ID+")    \n" + 
				"	  \n" + 
				"group by emp_Org_id,hr_employee_functionline_id,payroll_ID,bank_ID,mv.C_BPartner_ID,e.HR_Employee_ID  \n" + 
				"order by bank_ID  \n" + 
				")p \n" + 
				") m  \n" + 
				"group by emp_Org_id,hr_employee_functionline_id,C_BPartner_ID,bankaccount_id,payType,bcharge_percent,HR_Employee_ID\n" + 
				"order by emp_Org_id,hr_employee_functionline_id,C_BPartner_ID "
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int parentOrg_ID=rs.getInt(1);
				int org_id=rs.getInt(2);
				int bp_id=rs.getInt(3);
				int emp_id=rs.getInt(4);
				int hr_functionLine_id=rs.getInt(5);
				int bankAccount_id=rs.getInt(6);
				BigDecimal amount=rs.getBigDecimal(7);
				BigDecimal payable_amount=rs.getBigDecimal(8);
				String payType=rs.getString(9);
				BigDecimal charge_percent=rs.getBigDecimal(10);
				BigDecimal charge_amt=rs.getBigDecimal(11);
				BigDecimal tax_amt=rs.getBigDecimal(12);
				BigDecimal adv_amt=rs.getBigDecimal(13); //===Added on 22-01-2023 by Shusmita

				Vector line = new Vector();
				line.add(parentOrg_ID);
				line.add(org_id);
				line.add(bp_id);
				line.add(emp_id);
				line.add(hr_functionLine_id);
				line.add(bankAccount_id);
				line.add(amount);
				line.add(payable_amount);
				line.add(payType);
				line.add(charge_percent);
				line.add(charge_amt);
				line.add(tax_amt);
				line.add(adv_amt); //===Added on 22-01-2023 by Shusmita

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
	
	private ArrayList getChargeData(int org_ID)
	{
		ArrayList alldata=new ArrayList();
		
		String sql="Select AD_Org_ID,hr_employee_functionline_id,payroll_payType,charge_amt::numeric(30,10) charge_amt,ptype\n" + 
				"from\n" + 
				"(\n" + 
				"(SELECT  AD_Org_ID,hr_employee_functionline_id,payroll_payType,sum(charge_amt) charge_amt\n" + 
				"	,case  	when payroll_payType = 'BKash' then 1 \n" + 
				"		when payroll_payType = 'AgentBanking' then 2 end as ptype\n" + 
				"	   \n" + 
				"FROM   T_EmpSalaryPayable\n" + 
				"	  \n" + 
				"WHERE 	HR_Period_ID = "+HR_Period_ID+" and ad_org_id = "+org_ID+"\n" + 
				"	and (payroll_payType = 'BKash' or payroll_payType = 'AgentBanking')\n" + 
				"		  \n" + 
				"group by AD_Org_ID,hr_employee_functionline_id,payroll_payType\n" + 
				") \n" + 
				"union all\n" + 
				"(\n" + 
				"SELECT  AD_Org_ID,0,'Fraction Adjustment' as payType,sum(coalesce(PayAmt,0)- coalesce(amount,0)::numeric(30,10)) adjust_amt\n" + 
				"	,3 as ptype\n" + 
				"	   \n" + 
				"FROM   T_EmpSalaryPayable\n" + 
				"	  \n" + 
				"WHERE 	HR_Period_ID = "+HR_Period_ID+" and ad_org_id = "+org_ID+"\n" + 
				"		  \n" + 
				"group by AD_Org_ID\n" + 
				")\n" + 
				") a\n" + 
				"order by ptype\n" + 
				"\n" + 
				" "
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int org_id=rs.getInt(1);
				int hr_functionLine_id=rs.getInt(2);
				String paytype=rs.getString(3);				
				BigDecimal amount=rs.getBigDecimal(4);
				int ptype=rs.getInt(5);				

				Vector line = new Vector();
				line.add(org_id);
				line.add(hr_functionLine_id);
				line.add(paytype);
				line.add(amount);			
				line.add(ptype);					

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
		String sql=" select distinct ad_org_id from T_EmpSalaryPayable " //T_HR_PayrollPostingData "
				+ " where hr_period_id="+HR_Period_ID+"\n"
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
	
	private int getSalaryPayableAcct_ID(String value)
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
	
	private int getfractionFunctionLine_ID(String function,String dept)
	{
		int HR_Employee_FunctionLine_ID=0;
		int clientID=Env.getAD_Client_ID(Env.getCtx());

		String sql ="Select 	HR_Employee_FunctionLine_ID\n" + 
				"from 	HR_Employee_Function fn,HR_Employee_FunctionLine fnl\n" + 
				"where 	fn.HR_Employee_Function_ID=fnl.HR_Employee_Function_ID \n" + 
				"	and department like '"+dept+"'\n" + 
				"	and fn.function like '"+function+"'\n"+
				" and fn.AD_Client_ID = "+clientID
				;
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				HR_Employee_FunctionLine_ID=rs.getInt(1);				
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
		return HR_Employee_FunctionLine_ID; 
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
		
		int selectedOrg=0;
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			Checkbox cb = (Checkbox)m_selectionList.get(i);
			if(cb.isSelected())
				selectedOrg=selectedOrg+1;
		}
		
		selectedOrgField.setValue(""+selectedOrg);
		addGrandTotal();
	}
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList deleteList = new ArrayList();
	private void addOrderLine (int sl,Vector line,Vector provLine)
	{
		productColRow =productRows.newRow();
		
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		int org_ID=(Integer)line.get(0);
		int t_emp = (Integer)line.get(1);
		int nm_emp = (Integer)line.get(2);
		int m_emp = (Integer)line.get(3);

		BigDecimal dbbl_amt=(BigDecimal)line.get(4);
		BigDecimal ibl_amt=(BigDecimal)line.get(5);
		BigDecimal bbl_amt=(BigDecimal)line.get(6);
		BigDecimal bkash_amt=(BigDecimal)line.get(7);
		BigDecimal cash_amt=(BigDecimal)line.get(8);
		BigDecimal total_amt=(BigDecimal)line.get(9);
		BigDecimal dbbl_agent_amount=(BigDecimal)line.get(11);
		BigDecimal bkash_charge=(BigDecimal)line.get(12);
		BigDecimal dbbl_agent_charge=(BigDecimal)line.get(13);
		//BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge);
		BigDecimal total_payable_amt=(BigDecimal)line.get(14);
		BigDecimal adjust_amt=(BigDecimal)line.get(15);
		BigDecimal total_amt_charge=total_amt.add(dbbl_agent_charge).add(bkash_charge).add(adjust_amt);
		BigDecimal total_amt_pay=total_payable_amt.add(dbbl_agent_charge).add(bkash_charge);
		BigDecimal ebl_amt=(BigDecimal)line.get(16); //===Added on 07-10-26 by Shusmita

		MOrg org= new MOrg(Env.getCtx(),org_ID,null);

		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		productColRow.appendCellChild(new Label(""+org.getName()),5);
		productColRow.appendCellChild(new Label(""+m_emp),2);
		productColRow.appendCellChild(new Label(""+nm_emp),2);
		productColRow.appendCellChild(new Label(""+t_emp),2);
		productColRow.appendCellChild(new Label(""+dbbl_amt).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+ibl_amt).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+bbl_amt).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+ebl_amt).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+bkash_amt).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+dbbl_agent_amount).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+cash_amt).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+total_payable_amt).rightAlign(),2); 
		productColRow.appendCellChild(new Label(""+total_amt.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+adjust_amt.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+bkash_charge.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+dbbl_agent_charge.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+total_amt_charge.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		
		BigDecimal gratuity_amt=Env.ZERO;
		BigDecimal bonus_amt=Env.ZERO;
		BigDecimal leave_amt=Env.ZERO;
		if(provLine != null && provLine.size() > 0) {
			gratuity_amt=(BigDecimal)provLine.get(0);
			bonus_amt=(BigDecimal)provLine.get(1);
			leave_amt=(BigDecimal)provLine.get(2);
		}

		productColRow.appendCellChild(new Label(""+gratuity_amt.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+bonus_amt.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+leave_amt.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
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
	

	//=============For Gratuity/Festival Bonus/Annual Leave Encashment Provision added on 2022-09-21================
	
	private ArrayList getPayrollProvision(String p_AD_Org_ID)
	{
		ArrayList provdata=new ArrayList();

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
				//===Changed service_days > 365 to service_days >= 365 by Shusmita on 2025-04-07
				"	,coalesce((case	when service_days >= 365 then (case	when diff_year < 10 then (current_basic_amount/365::numeric)*service_days::numeric \n" + 
				"		when diff_year >=10 then ((current_basic_amount*1.5)/365::numeric)*service_days::numeric \n" + 
				"	 end ) end),0)  - (Select coalesce(sum(amount),0) \n" + 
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
				//===Changed service_days > 365 to service_days >= 365 by Shusmita on 2025-04-08
				"	,coalesce((case	when service_days >= 365 then(case	when diff_year < 10 then (current_basic_amount/365::numeric)*service_days::numeric \n" + 
				"		when diff_year >=10 then ((current_basic_amount*1.5)/365::numeric)*service_days::numeric \n" + 
				"	 end ) end),0)  - (Select coalesce(sum(amount),0) \n" + 
				"	 from 	T_PayrollProvision pv\n" + 
				"		Join HR_Period prd on (prd.HR_Period_ID = pv.HR_Period_ID)\n" + 
				"	 where 	prd.endDate<(select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12) \n" + 
				"		and provision_type='Gratuity' and C_BPartner_ID=P.c_bpartner_id\n" + 
				"	)  as gratuity_provision\n" + 
				//====Added on 2024-02-28 by Shusmita
				"	,coalesce((case	when service_days >= 365 then (case	when diff_year < 10 then (current_basic_amount/365::numeric)*service_days::numeric \n" + 
				"		when diff_year >=10 then ((current_basic_amount*1.5)/365::numeric)*service_days::numeric \n" + 
				"	 end ) end),0)  as total_gratuity \n" + 
				
				"	,(Select coalesce(sum(amount),0) \n" + 
				"	 from 	T_PayrollProvision pv\n" + 
				"		Join HR_Period prd on (prd.HR_Period_ID = pv.HR_Period_ID)\n" + 
				"	 where 	prd.endDate<(select startdate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12) \n" + 
				"		and provision_type='Gratuity' and C_BPartner_ID=P.c_bpartner_id\n" + 
				"	) as gratuity_table \n" + 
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
				
				//====Added on 2024-02-28 by Shusmita
				BigDecimal t_gratuity_total=rs.getBigDecimal(14);
				BigDecimal t_gratuity_table=rs.getBigDecimal(15);
				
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
				
				//====Added by Shusmita on 2024-02-28
				line.add(t_gratuity_total);	
				line.add(t_gratuity_table);	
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
	
	private HashMap getOrgWisePayrollProvision()
	{
		HashMap provdataMap=new HashMap();
		
		String ext="";
		if(AD_Org_ID>0) {
			ext= " and (e.ad_org_id="+AD_Org_ID+" or e.org_id = "+AD_Org_ID
					+" or (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end)) ="+AD_Org_ID+"))";
		}

		String sql= " Select emp_Org_id \n"+
				/*+ " ,hr_employee_function_id,hr_employee_functionline_id\n" + 
				"	,sum(case when employee_group='Management' then coalesce(leave_provision,0) else 0 end)::numeric(30,10) m_leave_provision\n" + 
				"	,sum(case when employee_group='Non Management' then coalesce(leave_provision,0) else 0 end)::numeric(30,10) nm_leave_provision\n" + 
				"	,sum(case when employee_group='Management' then coalesce(bonus_provision,0) else 0 end)::numeric(30,10) m_bonus_provision\n" + 
				"	,sum(case when employee_group='Non Management' then coalesce(bonus_provision,0) else 0 end)::numeric(30,10) nm_bonus_provision\n" + 
				"	,sum(case when employee_group='Management' then coalesce(gratuity_provision,0) else 0 end)::numeric(30,10) m_gratuity_provision\n" + 
				"	,sum(case when employee_group='Non Management' then coalesce(gratuity_provision,0) else 0 end)::numeric(30,10) nm_gratuity_provision\n" + 
				*/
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
				"	and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214 \n" +  //===exclude Kazi media Ltd
				ext+" \n "+
				"	AND (select enddate from hr_period where HR_Period_ID = "+HR_Period_ID+" and periodno<=12)::date>=e.startdate\n" + 
				"\n" + 
				"GROUP BY employee_group,e.hr_employee_id,e.c_bpartner_id,emp_Org_id,fn.hr_employee_function_id,fn.function,ef.hr_employee_functionline_id\n" + 
				"	\n" + 
				"ORDER BY employee_group\n" + 
				") P\n" + 
				")l\n" + 
				"group by emp_Org_id\n" + 
				"order by emp_Org_id"
				+ " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int org_id=rs.getInt(1);							
				BigDecimal t_leave_provision=rs.getBigDecimal(2);
				BigDecimal t_bonus_provision=rs.getBigDecimal(3);
				BigDecimal t_gratuity_provision=rs.getBigDecimal(4);
				
				Vector line = new Vector();
				line.add(t_gratuity_provision);	
				line.add(t_bonus_provision);		
				line.add(t_leave_provision);	
				
				provdataMap.put(org_id,line);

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
		return provdataMap; //line;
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
	
	//=====Added by Shusmita on 2024-02-28 
	

	/*private int createGratuityProvision_Feb24(String org_IDs)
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
		
		int gratuityProvPayable_ID = getProvisionPayableAcct_ID(gratuityProvPayable_Element);		
		int m_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(m_gratuity_Provision_Element);
		int nm_gratuity_Provision_Element_ID = getProvisionPayableAcct_ID(nm_gratuity_Provision_Element);
		
		int provisionProd_gratuity_ID = getServiceProd_ID(gratuity_provisionPayable_Prod);
		int m_gratuity_Provision_Prod_ID = getServiceProd_ID(m_gratuity_Provision_Prod);
		int nm_gratuity_Provision_Prod_ID = getServiceProd_ID(nm_gratuity_Provision_Prod);

		ArrayList provisionData=getGratuityProvision_Feb24(org_IDs);

		HashMap provisionMap=new HashMap ();
		
		for(int j=0;j<provisionData.size();j++) {
			Vector line = (Vector)provisionData.get(j);
			
			int parent_org_id=(Integer)line.get(0);				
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
			int parentOrg_ID =(Integer)iterator.next();
		
			ArrayList provisionData_list=(ArrayList)provisionMap.get(parentOrg_ID);
			
			BigDecimal total_leave_provision_amount=Env.ZERO;
			BigDecimal total_fest_provision_amount=Env.ZERO;
			BigDecimal total_gratuity_provision_amount=Env.ZERO;
			MOrg porg= new MOrg(Env.getCtx(),parentOrg_ID,null);

			String linedesc="";
			int provPayableAcct_ID=0;
			
			for(int j=0;j<provisionData_list.size();j++) {
				Vector line = (Vector)provisionData_list.get(j);
				
				int parent_org_id=(Integer)line.get(0);				
				int org_id=(Integer)line.get(1);
				int hr_functionLine_id=(Integer)line.get(2);
				BigDecimal nm_table_gratuity=(BigDecimal)line.get(3);
				BigDecimal nm_journal_amount=(BigDecimal)line.get(4);
				BigDecimal m_table_gratuity=(BigDecimal)line.get(5);
				BigDecimal m_journal_amount=(BigDecimal)line.get(6);
				BigDecimal m_gratuity_provision=(BigDecimal)line.get(7);
				BigDecimal nm_gratuity_provision=(BigDecimal)line.get(8);
				
				//BigDecimal total_gratuity=(BigDecimal)line.get(13);
				//BigDecimal m_total_gratuity=(BigDecimal)line.get(14);
				//BigDecimal nm_total_gratuity=(BigDecimal)line.get(15);


				MOrg org= new MOrg(Env.getCtx(),org_id,null);
								
				//==============Create GL Journal For Provision======
				if(!isBtachCreated && isJournalCommit) {
					batch=new MJournalBatch(Env.getCtx(), 0, get_TrxName());
					batch.setAD_Org_ID(parent_org_id);
					batch.setC_Period_ID(hrPeriod.getC_Period_ID());
					batch.setDateAcct(hrPeriod.getEndDate());
					batch.setDateDoc(docDate);
					batch.setDescription("Bonus/Leave/Gratuity Provision Feb-24 for the period: "+hrPeriod.getName());
					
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
						//global_Info=global_Info+" Provision Journal Batch : "+batch.getDocumentNo();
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
								
				//====================Gratuity=====================
				if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
						&& m_gratuity_provision.compareTo(Env.ZERO) != 0) {
					linedesc="Gratuity for management ";
					boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),m_gratuity_provision,hr_functionLine_id
											,m_gratuity_Provision_Element_ID,jline,org_id,linedesc,m_gratuity_Provision_Prod_ID);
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
											,nm_gratuity_Provision_Element_ID,jline,org_id,linedesc,nm_gratuity_Provision_Prod_ID);
					if(!isJlineCreated) {
						isJournalCommit=false;
						info=info+" Journal Line Not Saved. Org : "+org.getName()+" "+linedesc;
					}
					else {
						total_gratuity_provision_amount=total_gratuity_provision_amount.add(nm_gratuity_provision);
						jline=jline+10;
					}
				}
									
			}
			
			//====================Gratuity=====================
			if(isJournalCreated && isJournalCommit && journal != null && journal.getGL_Journal_ID() > 0 
					&& total_gratuity_provision_amount.compareTo(Env.ZERO) != 0) {
				linedesc="Gratuity for management ";
				boolean isJlineCreated=createProvisionJournalLine(journal.getGL_Journal_ID(),total_gratuity_provision_amount.negate(),0
										,gratuityProvPayable_ID,jline,parentOrg_ID,linedesc,provisionProd_gratuity_ID);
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
	
	private ArrayList getGratuityProvision_Feb24 (String org_IDs)
	{
		ArrayList provdata=new ArrayList();

		String sql= "Select 	"
				+ " parent_org(coalesce(tmp.ad_org_id,jrnl.ad_org_id)) parentOrg_ID\n" + 
				"	,coalesce(tmp.ad_org_id,jrnl.ad_org_id) org_id\n" + 
				"	,coalesce(tmp.hr_employee_functionline_ID,jrnl.user1_ID) functionline_ID\n" + 
				"	,coalesce(nm_table_gratuity,0) nm_table_gratuity,coalesce(nm_journal_amt,0) nm_journal_amt\n" + 
				"	,coalesce(m_table_gratuity,0) m_table_gratuity,coalesce(m_journal_amt,0) m_journal_amt\n" + 
				"	,(coalesce(m_table_gratuity,0) - coalesce(m_journal_amt,0)) ::numeric(30,10) m_provision_amt\n" + 
				"	,(coalesce(nm_table_gratuity,0) - coalesce(nm_journal_amt,0)) ::numeric(30,10) nm_provision_amt\n" + 
				"	\n" + 
				"from\n" + 
				"(\n" + 
				"Select 	pv.ad_org_id,hr_employee_functionline_ID\n" + 
				"	,sum(case when emp_group= 'Non Management' then amount end) as nm_table_gratuity  \n" + 
				"	,sum(case when emp_group= 'Management' then amount end) as m_table_gratuity    \n" + 
				" \n" + 
				"\n" + 
				"from 	T_PayrollProvision pv \n" + 
				"	\n" + 
				"where 	provision_type='Gratuity'\n" + 
				" and pv.ad_org_id in ("+org_IDs+")"+
				"\n" + 
				"\n" + 
				"group by  pv.ad_org_id,hr_employee_functionline_ID \n" + 
				"\n" + 
				"order by  hr_employee_functionline_ID\n" + 
				") tmp\n" + 
				"Left Join\n" + 
				"(\n" + 
				"Select 	jl.AD_Org_ID,user1_ID\n" + 
				"	,sum(case when jl.description ilike '%Non-management%' then coalesce(amtsourcedr,0)-coalesce(amtsourcecr,0) end) as nm_journal_amt\n" + 
				"	,sum(case when jl.description not ilike '%Non-management%' then coalesce(amtsourcedr,0)-coalesce(amtsourcecr,0) end) as m_journal_amt\n" + 
				"\n" + 
				"from 	GL_JournalBatch jb\n" + 
				"	Join GL_Journal j on (jb.GL_JournalBatch_ID=j.GL_JournalBatch_ID)\n" + 
				"	Join GL_JournalLine  jl on (jl.GL_Journal_ID=j.GL_Journal_ID)\n" + 
				"\n" + 
				"where 	jl.description like 'Gratuity%'\n" + 
				"	and ( jl.description like 'Gratuity for management  Provision for the period: %'\n" + 
				"	or jl.description like 'Gratuity for non-management  Provision for the period: %')\n" + 
				"	and j.docstatus in ('CO','CL') and user1_ID is not null\n" + 
				" and jl.ad_org_id in ("+org_IDs+")"+
				"		\n" + 
				"group by jl.AD_Org_ID,user1_ID\n" + 
				"\n" + 
				") jrnl on (jrnl.AD_Org_ID=tmp.ad_org_id and jrnl.user1_ID=tmp.hr_employee_functionline_ID)\n" + 
				"\n" + 
				"order by jrnl.AD_Org_ID,user1_ID\n" + 
				"\n" + 
				" "
				+ " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int parentOrg_id=rs.getInt(1);				
				int org_id=rs.getInt(2);
				int hr_functionLine_id=rs.getInt(3);
				BigDecimal nm_table_gratuity=rs.getBigDecimal(4);
				BigDecimal nm_journal_amount=rs.getBigDecimal(5);
				BigDecimal m_table_gratuity=rs.getBigDecimal(6);
				BigDecimal m_journal_amount=rs.getBigDecimal(7);
				BigDecimal m_gratuity_provision=rs.getBigDecimal(8);
				BigDecimal nm_gratuity_provision=rs.getBigDecimal(9);


				Vector line = new Vector();
				line.add(parentOrg_id);
				line.add(org_id);
				line.add(hr_functionLine_id);
				line.add(nm_table_gratuity);
				line.add(nm_journal_amount);			
				line.add(m_table_gratuity);		
				line.add(m_journal_amount);	
				line.add(m_gratuity_provision);		
				line.add(nm_gratuity_provision);					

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
	}*/
	//====End

}