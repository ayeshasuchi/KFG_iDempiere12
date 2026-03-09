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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.X_T_DiseasePrevBonus;
import org.compiere.model.X_T_EmpSalaryPayable;
import org.compiere.model.X_T_PayrollProvision;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_Period;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WDiseasePreventionBonus extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WDiseasePreventionBonus.class);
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
	
	private Label totalProcessedOrgLabel = new Label("Total Processed Org");
	private Label totalProcessedOrgField = new Label("");

	private Label selectedOrgLabel = new Label("Total Selected Org");
	private Label selectedOrgField = new Label("");

	private String m_trxName = null;

	private Label dateFromLabel = new Label("Date From");
	private WDateEditor dateFromField = new WDateEditor();
	
	private Label dateToLabel = new Label("Date To");
	private WDateEditor dateToField = new WDateEditor();
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WDiseasePreventionBonus() {
		// TODO Auto-generated method stub
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			createSelectionPanel();
			addOrder();	
			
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
		
		Timestamp currentDate=Env.getContextAsDate(Env.getCtx(), "#Date");
		int currYear=currentDate.getYear();
		int nextYear=currYear+1;
		
		//================Added by Shusmita on 02-01-2016
		int currMonth=currentDate.getMonth();
		int prevYear=currYear-1;

		Timestamp startDate=null;
		Timestamp toDate=null;
		
		startDate=new Timestamp(prevYear, 3, 1, 0, 0, 0, 0);
		toDate=new Timestamp(currYear, 2, 31, 0, 0, 0, 0);
		
		/*if(currMonth < 6){
			startDate=new Timestamp(prevYear, 3, 1, 0, 0, 0, 0);
			toDate=new Timestamp(currYear, 2, 30, 0, 0, 0, 0);
		}
		else{
			startDate=new Timestamp(currYear, 6, 1, 0, 0, 0, 0);
			toDate=new Timestamp(nextYear, 5, 30, 0, 0, 0, 0);
		}*/
		
		dateFromField.setValue(startDate);
		dateToField.setValue(toDate);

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
				
		row1.appendCellChild(dateFromLabel);		
		row1.appendCellChild(dateFromField.getComponent(),2);
		dateFromField.setReadWrite(false);
		
		row1.appendCellChild(dateToLabel);		
		row1.appendCellChild(dateToField.getComponent(),2);
		dateToField.setReadWrite(false);

		//row1.appendCellChild(orgLabel,1);
		//row1.appendCellChild(orgField.getComponent(),3);	
		
		row1.appendCellChild(totalOrgLabel,1);
		row1.appendCellChild(totalOrgField,1);	
		totalOrgField.setStyle("font-weight: bold;color:blue");
		
		row1.appendCellChild(totalProcessedOrgLabel,1);
		row1.appendCellChild(totalProcessedOrgField,1);	
		totalProcessedOrgField.setStyle("font-weight: bold;color:blue");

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
	
	private ArrayList getFarmOrg() 
	{
		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		Timestamp startDate=(Timestamp)dateFromField.getValue();
		Timestamp endDate=(Timestamp)dateToField.getValue();
		
		sql =  "Select 	org.AD_Org_ID,orgt.name as orgType,org.name as orgName\n" + 
				"\n" + 
				"from 	AD_Org org\n" + 
				"	Join AD_OrgInfo orgi on (orgi.AD_Org_ID = org.AD_Org_ID)\n" + 
				"	Join AD_OrgType orgt on (orgi.AD_OrgType_ID = orgt.AD_OrgType_ID)\n" + 
				"\n" + 
				"where orgt.name in ('02. Grand Parent','03. PS Growing','04. PS Production','05. PS Brood, Grow and Lay'"
				+ ",'06. Layer Growing','07. Layer Production','10. Commercial Broiler') "
				+ " order by orgName ";
		
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				
				line.add(rs.getInt(1)); 
				line.add(rs.getString(2)); 
				line.add(rs.getString(3)); 			

				confirmOrglist.add(line);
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
		
		return confirmOrglist;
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
		summaryListPanel1.setStyle("height:12%; width:100%;overflow:scroll"); //;overflow:auto"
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
		
		Label t=new Label("Farm Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,5);
		
		t=new Label("Farm Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,5);
		
		t=new Label("Processed");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		orgList=getFarmOrg();
		totalOrgField.setValue(""+orgList.size());
		for(int i=0;i<orgList.size();i++){
			Vector orgLine=(Vector)orgList.get(i);
			int org_ID=(Integer)orgLine.get(0);
			
			addOrderLine((i+1),orgLine);
		}
		
		totalProcessedOrgField.setValue(""+processedOrg);
		
		// addGrandTotal();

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
				
		BigDecimal bonus_amt=Env.ZERO;
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			Checkbox cb = (Checkbox)m_selectionList.get(i);
			if(cb.isSelected()) {
				Vector line=(Vector)orgList.get(i);
				
				int org_ID=(Integer)line.get(0);
				int t_emp = (Integer)line.get(3);
				BigDecimal bonusAmt=(BigDecimal)line.get(4);				
				t_t_emp =t_t_emp+t_emp;			
				bonus_amt=bonus_amt.add(bonusAmt);
			}				
		}

		
		Label t=new Label("");
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,1);		

		t=new Label("Grand Total ");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,10);
		
		t=new Label(""+t_t_emp);
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,2);

		t=new Label(""+bonus_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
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
		
		/*X_HR_Period hrPeriod= new X_HR_Period(Env.getCtx(),HR_Period_ID,null);
		if(hrPeriod.getC_Period_ID() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Period not found on Selected HR Period.");
			return;
		}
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
		*/
		
		String givenMovementList_msg="<b><font size=1>Confirm Disease Prevention Bonus Organization</font></b>";
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
			"<table border='1'>" +
			"<td BGCOLOR='#C0C0C0' ><font size=1>SL</font></td>"+
		    "<td BGCOLOR='#C0C0C0' ><font size=1>Org Type</font></td>"+

		    "<td BGCOLOR='#C0C0C0' ><font size=1>Org</font></td>"+
			//"<td BGCOLOR='#C0C0C0'><font size=1>Total Employee</font></td>"+
			//"<td BGCOLOR='#C0C0C0'><font size=1>Bonus Amount</font></td>"+
			"</tr>";
		
		BigDecimal total_Bonus=Env.ZERO;

		if(m_selectionList != null){
			if(m_selectionList.size() != 0)
			{	
				boolean isSelect = false; 
				String org_IDs="";
				int sl=0;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
					{
						isSelect = true;
						sl=sl+1;
						
						Vector line = (Vector)orgList.get(i);
						
						int org_ID=(Integer)line.get(0);
						String org_type = (String)line.get(1);
						String org_name = (String)line.get(2);
						//int no_emp = (Integer)line.get(3);
						//BigDecimal bonus_amt=(BigDecimal)line.get(4);
						
						MOrg org= new MOrg(Env.getCtx(),org_ID,null);
						
						int alreadyProcessedOrg_ID=getAlreadyProcessedData(org_ID);
						
						if(alreadyProcessedOrg_ID > 0) {
							FDialog.error(m_WindowNo, form, "Error", " Data already exists for Org :"+org.getName() );
							return;
						}
						
						if(org_IDs.equals("")) {
							org_IDs=""+org_ID;
						}
						else {
							org_IDs=org_IDs+","+org_ID;
						}	
						
						//total_Bonus=total_Bonus.add(bonus_amt);
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr >" +
								"<td  ><font size=-2>"+sl+"</font></td>" +
								"<td   ><font size=-2>"+org_type+"</font></td>" +
								"<td  ><font size=-2>"+org.getName()+"</font></td>" 
								//"<td align=center><font size=-2>"+no_emp+"</font></td>" +
							//	"<td align=right><font size=-2>"+bonus_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
								;
						givenMovementList_msg=givenMovementList_msg+"</tr>";
				        
					}
				}


				givenMovementList_msg=givenMovementList_msg+"</table>";
				givenMovementList_msg=givenMovementList_msg+"<table>";
				if(isSelect == false)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
					return;
				}
				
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
		/*X_HR_Period hrPeriod= new X_HR_Period(Env.getCtx(),HR_Period_ID,null);
		if(hrPeriod.getC_Period_ID() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Period not found on Selected HR Period.");
			return;
		}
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
		}*/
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
					FDialog.error(m_WindowNo, form, "Error", " Data already exists for Org :"+org.getName() );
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
		
		
		ArrayList empData=getEmpDetailData(org_IDs);
		
		if(empData == null || empData.size() <= 0) {	
			FDialog.info(m_WindowNo, form, "Error", " No Emp Data Found For Selected Org." );
			return;
		}
		
		Timestamp docDate=new Timestamp(System.currentTimeMillis());
		boolean isBtachCreated=false;

		Timestamp startDate=(Timestamp)dateFromField.getValue();
		Timestamp endDate=(Timestamp)dateToField.getValue();
		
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
		
				if(empData != null && empData.size() > 0) {
					for(int j=0;j<empData.size() && (isCommit == true);j++) {
						Vector line = (Vector)empData.get(j);
						int org_id=(Integer)line.get(0);
						int emp_id=(Integer)line.get(1);
						int work_day=(Integer)line.get(2);
						BigDecimal amount=(BigDecimal)line.get(3);
						int orgFrom_id=(Integer)line.get(4);
						
						MOrg org= new MOrg(Env.getCtx(),org_id,null);

						X_T_DiseasePrevBonus  pd=new X_T_DiseasePrevBonus(Env.getCtx(), 0, get_TrxName());
						pd.setAD_Org_ID(org_id);
						pd.setHR_Employee_ID(emp_id);						
						pd.setAmount(amount);
						pd.setwork_day(work_day);
						pd.setDateFrom(startDate);
						pd.setDateTo(endDate);
						pd.setAD_OrgFrom_ID(orgFrom_id);
						
						if(!pd.save()) {
							isCommit=false;
							info=info+" Disease Prevention Bonus Data Not Saved. Org : "+org.getName();
						}
						
					}
				}
							
				if( isCommit != false)
				{
					 trx.commit();						
					 addOrder();
					 global_Info="Disease Prevention Bonus Data Saved.";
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
	
	private ArrayList getEmpData(String p_AD_Org_ID)
	{
		ArrayList alldata=new ArrayList();
					
		String sql="  "
				;
		
		Timestamp startDate=(Timestamp)dateFromField.getValue();
		Timestamp endDate=(Timestamp)dateToField.getValue();
		
		sql =  "Select 	hr_employee_id,(Select AD_Org_ID from HR_Employee emp where emp.HR_Employee_ID = a.HR_Employee_ID) as currentOrg_ID\n" + 
				"	--,orgfrom,orgTo,days,enddays\n" + 
				"	,sum(totaldays) as workingDays\n" + 
				"	--,(6000::numeric(10,2) /365)*sum(totaldays) as bonusAmt\n" + 
				"	,round(((6000::numeric(10,2) /365)*sum(totaldays)),0) as round_bonus\n" + 
				"\n" + 
				"from\n" + 
				"(\n" + 
				"select --count(1)\n" + 
				"	e.hr_employee_id, e.value, e.startdate, null as resigndate, null as servicedate, e.ad_org_id as orgfrom_id, e.ad_org_id as ad_transfertoorg_id,\n" + 
				"	null as preservicedate, null as nextservicedate\n" + 
				"	, (case when e.startdate <= '"+startDate+"' then 365 else ('"+endDate+"'::date - e.startdate)+1 end) as days,\n" + 
				"	0 as enddays, (case when e.startdate <= '"+startDate+"' then 365 else ('"+endDate+"'::date - e.startdate)+1 end) as totaldays\n" + 
				"	,e.ad_org_id as orgfrom,e.ad_org_id as orgTo\n" + 
				"\n" + 
				"from\n" + 
				"	hr_employee e\n" + 
				"	JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID)\n" + 
				"where	\n" + 
				"	e.ad_org_id in("+p_AD_Org_ID+")\n" + 
				"	and e.isactive = 'Y' and e.ad_org_id != 0\n" + 
				"	and (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') \n" + 
				"	and e.HR_Department_ID not in (1000023,1000056)\n" + 
				"	and e.startdate <= '"+endDate+"'\n" + 
				"	and not exists(select 1 from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type = 'T' and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y')\n" + 
				"	and not exists(select 1 from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type = 'R' and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y')\n" + 
				"\n" + 
				"UNION ALL\n" + 
				"select\n" + 
				"	hr_employee_id, value, startdate, resigndate, servicedate, orgfrom_id, ad_transfertoorg_id\n" + 
				"	, preservicedate, nextservicedate, days, enddays,\n" + 
				"	(coalesce((case when orgfrom_id in("+p_AD_Org_ID+") then days end),0) + coalesce((case when (nextservicedate is null and ad_transfertoorg_id in("+p_AD_Org_ID+")) then coalesce(enddays,0) end),0) ) as totaldays\n" + 
				"	,case when orgfrom_id in("+p_AD_Org_ID+") then orgfrom_id end as orgFrom\n" + 
				"	,case when (nextservicedate is null and ad_transfertoorg_id in("+p_AD_Org_ID+")) then ad_transfertoorg_id end as orgTo\n" + 
				"from\n" + 
				"(select\n" + 
				"	hr_employee_id, value, startdate, resigndate, servicedate, orgfrom_id, ad_transfertoorg_id, preservicedate, nextservicedate,\n" + 
				"	(case when preservicedate is null then (servicedate - (case when startdate>='"+startDate+"' then startdate else '"+startDate+"' end)+1)\n" + 
				"	      when (preservicedate is not null and nextservicedate is not null) then (servicedate-preservicedate+1)\n" + 
				"	      when nextservicedate is null then (servicedate-preservicedate+1) end) as days,\n" + 
				"	('"+endDate+"'::date-servicedate+1) as enddays\n" + 
				"from\n" + 
				"(select --count(1)\n" + 
				"	e.hr_employee_id, e.value, e.startdate, h.servicedate, h.ad_org_id as orgfrom_id, h.ad_transfertoorg_id,\n" + 
				"	(select servicedate from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type in('R') and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y' and h.isactive = 'Y') as resigndate,\n" + 
				"	lag(h.servicedate, 1) over(partition by h.hr_employee_id order by h.servicedate) as preservicedate,\n" + 
				"	lead(h.servicedate, 1) over(partition by h.hr_employee_id order by h.servicedate) as nextservicedate\n" + 
				"from\n" + 
				"	hr_employee e\n" + 
				"	JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID)\n" + 
				"	join hr_history h on(e.hr_employee_id = h.hr_employee_id and h.type = 'T' and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y' and h.isactive = 'Y')\n" + 
				"where\n" + 
				"	e.isactive = 'Y' and e.ad_org_id != 0\n" + 
				"	and (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') \n" + 
				"	and e.HR_Department_ID not in (1000023,1000056)\n" + 
				"	and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y'\n" + 
				"	and e.startdate <= '"+endDate+"'\n" + 
				"	and exists(select 1 from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type = 'T' and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y' and h.isactive = 'Y')\n" + 
				"order by e.hr_employee_id) as tr\n" + 
				"where\n" + 
				"	(resigndate is null or resigndate >= '"+endDate+"')\n" + 
				") as trr\n" + 
				"where\n" + 
				"	orgfrom_id in("+p_AD_Org_ID+") or (nextservicedate is null and ad_transfertoorg_id in("+p_AD_Org_ID+"))\n" + 
				")a\n" + 
				"group by hr_employee_id,currentOrg_ID\n" + 
				"order by HR_Employee_ID\n" + 
				"" 
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int org_id=rs.getInt(2);
				int emp_id=rs.getInt(1);
				int work_day=rs.getInt(3);
				BigDecimal amount=rs.getBigDecimal(4);
				
				Vector line = new Vector();
				line.add(org_id);
				line.add(emp_id);
				line.add(work_day);
				line.add(amount);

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
	
	private ArrayList getEmpDetailData(String p_AD_Org_ID)
	{
		ArrayList alldata=new ArrayList();
					
		String sql="  "
				;
		
		Timestamp startDate=(Timestamp)dateFromField.getValue();
		Timestamp endDate=(Timestamp)dateToField.getValue();
		
		sql =  "Select 	hr_employee_id,(Select AD_Org_ID from HR_Employee emp where emp.HR_Employee_ID = a.HR_Employee_ID) as currentOrg_ID\n" + 
				"	,orgfrom,orgTo,days,enddays\n" + 
				//"	--,sum(totaldays) as workingDays\n" + 
				//"	--,(6000::numeric(10,2) /365)*sum(totaldays) as bonusAmt\n" + 
				"	,case when orgfrom is not null then round(((6000::numeric(10,2) /365)*(days)),5) end as round_bonus_orgFrom\n" + 
				"	,case when orgTo is not null then round(((6000::numeric(10,2) /365)*(enddays)),5) end as round_bonus_orgTo" + 
				"\n" + 
				"from\n" + 
				"(\n" + 
				"select \n" + 
				"	e.hr_employee_id, e.value, e.startdate, null as resigndate, null as servicedate"
				//+ " e.ad_org_id as orgfrom_id"
				+" ,coalesce((select h.ad_org_id from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type in ('T', 'S') and h.servicedate > '"+endDate+"' and h.processed = 'Y' order by h.servicedate FETCH FIRST 1 ROWS ONLY), e.ad_org_id) as orgfrom_id"
				+ ", e.ad_org_id as ad_transfertoorg_id,\n" + 
				"	null as preservicedate, null as nextservicedate\n" + 
				"	, (case when e.startdate <= '"+startDate+"' then 365 else ('"+endDate+"'::date - e.startdate)+1 end) as days,\n" + 
				"	0 as enddays, (case when e.startdate <= '"+startDate+"' then 365 else ('"+endDate+"'::date - e.startdate)+1 end) as totaldays\n" + 
				" ,coalesce((select h.ad_org_id from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type in ('T', 'S') and h.servicedate > '"+endDate+"' and h.processed = 'Y' order by h.servicedate FETCH FIRST 1 ROWS ONLY), e.ad_org_id) as orgfrom"

				+ " ,e.ad_org_id as orgTo\n" + 
				"\n" + 
				"from\n" + 
				"	hr_employee e\n" + 
				"	JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID)\n" + 
				"where	\n" + 
				//"	e.ad_org_id in("+p_AD_Org_ID+")\n" + 
				" coalesce((select h.ad_org_id from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type in ('T', 'S') and h.servicedate > '"+endDate+"' and h.processed = 'Y' order by h.servicedate FETCH FIRST 1 ROWS ONLY), e.ad_org_id) "+
				" in ("+p_AD_Org_ID+")\n" + 
				//"	and e.isactive = 'Y' "+ 
				" and (case when not exists(select 1 from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type = 'R' and h.servicedate > '"+endDate+"' and h.processed = 'Y') then e.isActive='Y' else true end ) \n" + 
				" and e.ad_org_id != 0\n" + 
				"	and (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') \n" + 
				"	and e.HR_Department_ID not in (1000023,1000056)\n" + 
				"	and e.startdate <= '"+endDate+"'\n" + 
				"	and not exists(select 1 from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type in ('T', 'S') and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y')\n" + 
				"	and not exists(select 1 from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type = 'R' and h.servicedate < '"+endDate+"' and h.processed = 'Y')\n" + 
				"\n" + 
				"UNION ALL\n" + 
				"select\n" + 
				"	hr_employee_id, value, startdate, resigndate, servicedate, orgfrom_id, ad_transfertoorg_id\n" + 
				"	, preservicedate, nextservicedate, days, enddays,\n" + 
				"	(coalesce((case when orgfrom_id in("+p_AD_Org_ID+") then days end),0) + coalesce((case when (nextservicedate is null and ad_transfertoorg_id in("+p_AD_Org_ID+")) then coalesce(enddays,0) end),0) ) as totaldays\n" + 
				"	,case when orgfrom_id in("+p_AD_Org_ID+") then orgfrom_id end as orgFrom\n" + 
				"	,case when (nextservicedate is null and ad_transfertoorg_id in("+p_AD_Org_ID+")) then ad_transfertoorg_id end as orgTo\n" + 
				"from\n" + 
				"(select\n" + 
				"	hr_employee_id, value, startdate, resigndate, servicedate, orgfrom_id, ad_transfertoorg_id, preservicedate, nextservicedate,\n" + 
				"	(case when preservicedate is null then (servicedate - (case when startdate>='"+startDate+"' then startdate else '"+startDate+"' end))\n" +  //(servicedate - (case when startdate>='"+startDate+"' then startdate else '"+startDate+"' end)+1)
				"	      when (preservicedate is not null and nextservicedate is not null) then (servicedate-preservicedate)\n" + //(servicedate-preservicedate+1)
				"	      when nextservicedate is null then (servicedate-preservicedate) end)+0 as days,\n" +  //(servicedate-preservicedate+1)
				"	('"+endDate+"'::date-servicedate+1) as enddays\n" + 
				"from\n" + 
				"(select \n" + 
				"	e.hr_employee_id, e.value, e.startdate, h.servicedate, h.ad_org_id as orgfrom_id, h.ad_transfertoorg_id,\n" + 
				"	(select servicedate from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type in('R') and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y' and h.isactive = 'Y') as resigndate,\n" + 
				"	lag(h.servicedate, 1) over(partition by h.hr_employee_id order by h.servicedate) as preservicedate,\n" + 
				"	lead(h.servicedate, 1) over(partition by h.hr_employee_id order by h.servicedate) as nextservicedate\n" + 
				"from\n" + 
				"	hr_employee e\n" + 
				"	JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID)\n" + 
				"	join hr_history h on(e.hr_employee_id = h.hr_employee_id and h.type in ('T', 'S') and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y' and h.isactive = 'Y')\n" + 
				"where\n" + 
				"	e.isactive = 'Y' and e.ad_org_id != 0\n" + 
				"	and (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') \n" + 
				"	and e.HR_Department_ID not in (1000023,1000056)\n" + 
				"	and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y'\n" + 
				"	and e.startdate <= '"+endDate+"'\n" + 
				"	and exists(select 1 from hr_history h where h.hr_employee_id = e.hr_employee_id and h.type in ('T', 'S') and h.servicedate between '"+startDate+"' and '"+endDate+"' and h.processed = 'Y' and h.isactive = 'Y')\n" + 
				"order by e.hr_employee_id) as tr\n" + 
				"where\n" + 
				"	(resigndate is null or resigndate >= '"+endDate+"')\n" + 
				") as trr\n" + 
				"where\n" + 
				"	orgfrom_id in("+p_AD_Org_ID+") or (nextservicedate is null and ad_transfertoorg_id in("+p_AD_Org_ID+"))\n" + 
				")a\n" + 
				//"--group by hr_employee_id,currentOrg_ID\n" + 
				"order by HR_Employee_ID\n" + 
				"" 
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int emp_id=rs.getInt(1);
				int org_id=rs.getInt(2);
				int orgFrom_id=rs.getInt(3);
				int orgTo_id=rs.getInt(4);
				int days=rs.getInt(5);
				int enddays=rs.getInt(6);

				BigDecimal from_amount=rs.getBigDecimal(7);
				BigDecimal to_amount=rs.getBigDecimal(8);

				if(orgFrom_id > 0 && days > 0) {
					Vector line = new Vector();
					line.add(org_id);
					line.add(emp_id);
					line.add(days);
					line.add(from_amount);
					line.add(orgFrom_id);
	
					alldata.add(line);
				}
				if(orgTo_id > 0 && enddays > 0) {
					Vector line = new Vector();
					line.add(org_id);
					line.add(emp_id);
					line.add(enddays);
					line.add(to_amount);
					line.add(orgTo_id);
	
					alldata.add(line);
				}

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
		Timestamp startDate=(Timestamp)dateFromField.getValue();
		Timestamp endDate=(Timestamp)dateToField.getValue();
		
		String sql=" select distinct ad_org_id from T_DiseasePrevBonus " //T_HR_PayrollPostingData "
				+ " where dateFrom ='"+startDate+"' and DateTo='"+endDate+"'\n"
				+ " and AD_orgFrom_ID = "+p_AD_Org_ID;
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
		//addGrandTotal();
	}
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList deleteList = new ArrayList();
	int processedOrg=0;
	private void addOrderLine (int sl,Vector line)
	{
		productColRow =productRows.newRow();
		
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		int org_ID=(Integer)line.get(0);
		String org_type = (String)line.get(1);
		String org_name = (String)line.get(2);
		

		MOrg org= new MOrg(Env.getCtx(),org_ID,null);

		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		productColRow.appendCellChild(new Label(""+org_type),5);
		productColRow.appendCellChild(new Label(""+org.getName()),5);
		
		int alreadyProcessedOrg_ID=getAlreadyProcessedData(org_ID);
		
		Checkbox cb1 = new Checkbox();
		cb1.setSelected(false);
		cb1.setEnabled(false);
		productColRow.appendCellChild(cb1,1);

		if(alreadyProcessedOrg_ID > 0) {
			processedOrg=processedOrg+1;
			cb1.setSelected(true);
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