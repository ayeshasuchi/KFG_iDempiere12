package org.sysnova.webui.apps.form;


import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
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
import org.adempiere.webui.editor.WNumberEditor;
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
import org.compiere.model.X_C_Period;
import org.compiere.model.X_T_EmpSalaryPayable;
import org.compiere.model.X_T_PayrollProvision;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.eevolution.model.X_HR_Period;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.eevolution.model.MHREmployee;
/*
 * Created By Shanzida @03July2025@
 */

public class WCreatePayrollPostingGratuityRev extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCreatePayrollPostingGratuityRev.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label payrollPeriodLabel = new Label("Payroll Period");
	private Listbox payrollPeriodField = new Listbox();
	private WEditor pPeriodField;

	int HR_Period_ID=0;
	boolean isEntered=false; 
	
	private Label orgLabel = new Label("Org");
	private WEditor orgField;
	
	private Checkbox allSelectField = new Checkbox();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	
	private Groupbox grpHeaderPanel = new Groupbox();
	Panel headerPanel = new Panel();
	
	
	private ArrayList orgList = new ArrayList();
	//HashMap provmap=new HashMap();
	private ArrayList provmaplist=  new ArrayList();
	private ArrayList adjustplist=  new ArrayList();
	
	int AD_Org_ID = 0;
	String StatusName="";
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Label dateToLabel = new Label();
	private WDateEditor dateToField = new WDateEditor();
	//2025-07-13
	private Label dateAcctLabel = new Label();
	private WDateEditor dateAcctField = new WDateEditor();
	
	private Label totalOrgLabel = new Label("Total Org");
	private Label totalOrgField = new Label("");

	private Label selectedOrgLabel = new Label("Total Selected Org");
	private Label selectedOrgField = new Label("");

	
	private Label StatusLabel = new Label("Status");
	private Listbox StatusField = new Listbox();

	private String m_trxName = null;
	
	int m_product_id=0; 		
	int nm_m_product_id=0;				
	int am_m_product_id=0;	
	int userelement1_id=0; 		
	int userelement2_id=0;				
	int userelement3_id=0;


	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WCreatePayrollPostingGratuityRev() {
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
//		MLookup hrPeriodL = MLookupFactory.//get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
//				get (Env.getCtx(),m_WindowNo,2163, DisplayType.TableDir,
//						Env.getLanguage(Env.getCtx()), "HR_Period_ID", 0,
//				false, "isActive='Y' and startDate >= cast('"+validPeriod_startDate+"' as date)" );
//		pPeriodField = new WTableDirEditor ("HR_Period_ID", false, false, true, hrPeriodL);
//		pPeriodField.addValueChangeListener(this);

	}
	
	
	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
 		Rows rows = null;
		Row row1 = null;
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date From"));
		dateToLabel.setText(Msg.getMsg(Env.getCtx(), "Date To"));
		dateAcctLabel.setText(Msg.getMsg(Env.getCtx(), "Date Acct"));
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
				
//		row1.appendCellChild(payrollPeriodLabel);		
//		row1.appendCellChild(pPeriodField.getComponent(),3);		

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		orgField.setMandatory(true);
		
		row1.appendCellChild(dateLabel,1);
		dateLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this); 
		
		row1.appendCellChild(dateToLabel,1);
		dateToLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateToField.getComponent(),2);
		dateToField.addValueChangeListener(this);
		
		KeyNamePair[] StatusKeyNamePair = getStatus();
		StatusField.setRows(1);
		StatusField.setMold("select");
		
		for (int i = 0; i < StatusKeyNamePair.length; i++)
		{
			StatusField.appendItem(StatusKeyNamePair[i].getName(), StatusKeyNamePair[i]);
		}
		row1.appendCellChild(StatusLabel,1);
		row1.appendCellChild(StatusField,2);
		StatusLabel.setStyle("font-weight:bold;");
		StatusField.addEventListener(Events.ON_SELECT, this);
		
		row1.appendCellChild(dateAcctLabel,1);
		dateAcctLabel.setStyle("font-weight:bold;");
		row1.appendCellChild(dateAcctField.getComponent(),2);
		//dateAcctField.addValueChangeListener(this);
		
		
//		row1.appendCellChild(totalOrgLabel,1);
//		row1.appendCellChild(totalOrgField,1);	
//		totalOrgField.setStyle("font-weight: bold;color:blue");

//		row1.appendCellChild(selectedOrgLabel,1);
//		row1.appendCellChild(selectedOrgField,1);	
//		selectedOrgField.setStyle("font-weight: bold;color:green");

	}
	
	/**
	 * 	Get Array of payroll period
	 *	@return locators
	 */
	private KeyNamePair[] getStatus()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = " Select rr.AD_Ref_List_id,rr.name,rr.value from AD_Ref_List rr " + 
			"where rr.ad_reference_id =1000005 and rr.isActive='Y' " + 
			"and rr.name in ('Resigned','Retirement','Removal','Retrenchment','Terminated','Dismissed','Discharge','Death')" +
			" ORDER BY rr.name";
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getPayrollPeriod
	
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
		grptotalPanel.setStyle("height:90%;width:100%;");// overflow:auto"); position:absolute;
		form.appendChild(grptotalPanel);
				
		confirmPanel.setStyle("height:30px; width:12.5%;top:93%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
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
		numberBox.clear();
		provmaplist.clear();
		adjustplist.clear();		
		Caption title2 = new Caption("Employee Payroll Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel1);
		summaryListPanel1.setStyle("height:15%; width:100%;overflow:scroll"); //;overflow:auto"
		summaryListPanel1.appendChild(grptotalPanelLayout1);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:70%; width:100%;overflow:scroll"); //;overflow:auto"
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
		productColRow.appendCellChild(t,4);
		
		t=new Label("BP Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
				
		t=new Label("Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
		
		t=new Label("Join Date (yyyy-mm-dd)");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Separation Date (yyyy-mm-dd)");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Group");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Department");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Service Length");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Actual Amount (As per Law)");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Provision Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Add/Less into Account Amt");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		provmaplist=getOrgWisePayrollProvision(); //gratuity
		int lineNo = 1;
		
		for (int i = 0; i < provmaplist.size(); i++)
		{
			Vector productLine=(Vector)provmaplist.get(i);
			addOrderLine(i+1,productLine);
		}
		 //addGrandTotal();

	}
	
	public void addGrandTotal(){
		
		productRows2.getChildren().clear();
		
		productColRow =productRows2.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		BigDecimal gratuity_amt=Env.ZERO;
		BigDecimal totalgratuity=Env.ZERO;
		BigDecimal Provision_amt=Env.ZERO;				
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			Checkbox cb = (Checkbox)m_selectionList.get(i);
			if(cb.isSelected()) {
				Vector provLine=(Vector)provmaplist.get(i);
				if(provLine != null && provLine.size() > 0) {
					gratuity_amt=gratuity_amt.add((BigDecimal)provLine.get(12));
					totalgratuity=totalgratuity.add((BigDecimal)provLine.get(13));
					Provision_amt=Provision_amt.add((BigDecimal)provLine.get(14));
				}
			}
				
		}

		
		Label t=new Label("");
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t,1);		

		t=new Label("Grand Total ");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,17);

		t=new Label(""+totalgratuity.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+Provision_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
		t.setStyle("font-weight:bold;");
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t=new Label(""+gratuity_amt.setScale(2, BigDecimal.ROUND_HALF_UP));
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

		if (source == StatusField)
		{
			
			ListItem listitemStatus = StatusField.getSelectedItem();
			KeyNamePair StatusFieldKeyNamePair = null;
			Object StatusFieldvalue=null;
			if (listitemStatus != null)
			{
				StatusFieldKeyNamePair = (KeyNamePair)listitemStatus.getValue();
				StatusFieldvalue= StatusFieldKeyNamePair.getKey();
				StatusName = listitemStatus.getLabel();
				//addOrder();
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
	//valueChange 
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
			Timestamp Date1 = (Timestamp) dateField.getValue();
		    Timestamp Date2 = (Timestamp) dateToField.getValue();

		    if (Date1 != null && Date2 != null) {
		    	Date1 = Util.removeTime(Date1);
		    	Date2 = Util.removeTime(Date2);
		    	
		        if (Date1.before(Date2) || Date1.equals(Date2)) {
		            addOrder();
		        }
		    }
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
		if (name.equals("Date")) {
		    Timestamp Date1 = (Timestamp) dateField.getValue();
		    //Date1 = Util.removeTime(Date1);

		    Timestamp Date2 = (Timestamp) dateToField.getValue();
		    //Date2 = Util.removeTime(Date2);

		    if (Date1 != null && Date2 != null) {
		    	Date1 = Util.removeTime(Date1);
		    	Date2 = Util.removeTime(Date2);
		    	
		        if (Date1.before(Date2) || Date1.equals(Date2)) {
		            addOrder();
		        } else {
		        	if(Date1.after(Date2)) {
		        		dateField.setValue(null);
						FDialog.info(m_WindowNo, form,"Date From should not be after Date To.Select correct Date");
						isEntered=false;
						return;	
		        	}
		        	if(Date2.before(Date1)){
		        		dateToField.setValue(null);
						FDialog.info(m_WindowNo, form,"Date To should not be before Date From.Select correct Date");
						isEntered=false;
						return;	
		        	}
		        }
		    }
		}
	}
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)dateAcctField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_GLJournal))
		{
			isPeriodOpen = "Error : PeriodClosed For Date : "+DateTrx;			
		}
		return isPeriodOpen;
	}
	
	private void order_isCheck() {
		int period_id=0;
		Timestamp DateTrx = (Timestamp)dateAcctField.getValue();
		
		if (DateTrx == null) {
			FDialog.error(m_WindowNo, form, "Error", "Provide Account Date");
			//isEntered = false;
			return;
		}
		else {
			Date DateAcct = new Date(DateTrx.getTime());
			period_id = getPeriod_ID(DateAcct);
			if (period_id>0) {
				String isPeriodOpen1;
				try {
					isPeriodOpen1 = isPeriodOpen(DateTrx);
					if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
					{
						isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
						return ;
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
			}
		}
		adjustplist = getTHRAdjustmentRev();
		if(adjustplist.size() != 0) {
			for (int i = 0; i < adjustplist.size(); i++)
			{
				Vector pline=(Vector)adjustplist.get(i);
				
				m_product_id=(Integer)pline.get(0); 		
				nm_m_product_id=(Integer)pline.get(1);				
				am_m_product_id=(Integer)pline.get(2);
				
				userelement1_id=(Integer)pline.get(3); 		
				userelement2_id=(Integer)pline.get(4);				
				userelement3_id=(Integer)pline.get(5);
			}
			if(userelement1_id <= 0 && userelement2_id <= 0 && userelement3_id <= 0) {
			    FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision. Please contact the administrator.");
			    return;
			}

			if(m_product_id <= 0 && nm_m_product_id <= 0 && am_m_product_id <= 0 ) {
			    FDialog.error(m_WindowNo, form, "Error", "Product Not Found For Gratuity Provision. Please contact the administrator.");
			    return;
			}
		}
		else {
				FDialog.error(m_WindowNo, form, "Error","No Gratuity Adjustment has been configured. Please contact the administrator.");
				return;
		}
		
		String givenMovementList_msg="<b><font size=1>Confirm Gratuity Provision Adjustment Detail</font></b>";
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
			"<table border='1'>" +
			"<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Organization</font></td>"+
		    "<td BGCOLOR='#C0C0C0' colspan='2'><font size=1>BP Code</font></td>"+
		    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Employee</font></td>"+
		    "<td BGCOLOR='#C0C0C0' colspan='2'><font size=1>Join Date</font></td>"+
		    "<td BGCOLOR='#C0C0C0' colspan='2'><font size=1>Separation Date</font></td>"+
		    "<td BGCOLOR='#C0C0C0' colspan='2'><font size=1>Group</font></td>"+
		    "<td BGCOLOR='#C0C0C0' colspan='2'><font size=1>Department</font></td>"+
		    "<td BGCOLOR='#C0C0C0' colspan='2'><font size=1>Service Length</font></td>"+
		    
		    "<td BGCOLOR='#C0C0C0'><font size=1>Actual Amount (As per Law)</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Provision Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Add/Less into Account Amt</font></td>"+
			"</tr>";

		
		
		BigDecimal gratuity_amt=Env.ZERO;
		BigDecimal totalgratuity=Env.ZERO;
		BigDecimal Provision_amt=Env.ZERO;				
	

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
						
						Vector line = (Vector)provmaplist.get(i);
						
						int org_ID=(Integer)line.get(0); 		
						int hr_employee_id=(Integer)line.get(1);				
						int bp_id=(Integer)line.get(2);				
						//int org_id=(Integer)line.get(3);
						String emp_group=(String)line.get(3);
						int month_days=(Integer)line.get(4);
						int service_year=(Integer)line.get(5);
						BigDecimal basic_salary=(BigDecimal)line.get(6);
						int hr_function_id=(Integer)line.get(7);
						int hr_functionLine_id=(Integer)line.get(8);
						int service_days=(Integer)line.get(9);
						BigDecimal t_leave_provision=(BigDecimal)line.get(10);
						BigDecimal t_bonus_provision=(BigDecimal)line.get(11);
						BigDecimal t_gratuity_provision=(BigDecimal)line.get(12);
						BigDecimal t_gratuity_total=(BigDecimal)line.get(13);
						BigDecimal t_gratuity_table=(BigDecimal)line.get(14);
						
						String length_of_service=(String)line.get(15);
						String hrdepartment=(String)line.get(16);
						int parent_org_id=(Integer)line.get(17);
						Date servicedate=(Date)line.get(18);
						int gratuity_year=(Integer)line.get(19);
						
						
						totalgratuity=totalgratuity.add(t_gratuity_total);
						Provision_amt=Provision_amt.add(t_gratuity_table);
						gratuity_amt=gratuity_amt.add(t_gratuity_provision);
						
						MOrg org= new MOrg(Env.getCtx(),org_ID,null);
						
//						int alreadyProcessedOrg_ID=getAlreadyProcessedData(org_ID);
//						
//						if(alreadyProcessedOrg_ID > 0) {
//							FDialog.error(m_WindowNo, form, "Error", " Payroll Posting Data already confirmed for Org :"+org.getName() );
//							return;
//						}
						
						if(org_IDs.equals("")) {
							org_IDs=""+org_ID;
						}
						else {
							org_IDs=org_IDs+","+org_ID;
						}	
						MHREmployee  emp =new MHREmployee(Env.getCtx(), hr_employee_id, null);
						Timestamp joindate1 = (Timestamp) emp.getStartDate();
						Date joindate = new Date(joindate1.getTime());
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr >" +
								"<td  colspan='3' ><font size=-2>"+org.getName()+"</font></td>" +
								"<td colspan='2' align=center><font size=-2>"+emp.getValue()+"</font></td>" +
								"<td colspan='3' align=left><font size=-2>"+emp.getName()+"</font></td>" +
								"<td colspan='2' align=center><font size=-2>"+joindate+"</font></td>" +
								"<td colspan='2' align=center><font size=-2>"+servicedate+"</font></td>" +
								"<td colspan='2' align=center><font size=-2>"+emp_group+"</font></td>" +
								"<td colspan='2' align=center><font size=-2>"+hrdepartment+"</font></td>" +
								"<td colspan='2' align=left><font size=-2>"+length_of_service+"</font></td>" +
								"<td align=right><font size=-2>"+t_gratuity_total.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+t_gratuity_table.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+t_gratuity_provision.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" ;
		
						givenMovementList_msg=givenMovementList_msg+"</tr>";
				        
					}
				}
				givenMovementList_msg=givenMovementList_msg+"" +
						"<tr BGCOLOR='#C0C0C0'>" +
						"<td  colspan='17'><font size=-2></font></td>" +
						"<td align=right><font size=-2>"+""+"</font></td>" +
						"<td align=right><font size=-2>"+totalgratuity.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+Provision_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
						"<td align=right><font size=-2>"+gratuity_amt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 

						+"</tr>";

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
	private void createOrder() {
	    boolean isCommit = true;
	    info = "";
	    global_Info = "";

	    if (userelement1_id <= 0 && userelement2_id <= 0 && userelement3_id <= 0) {
	        FDialog.error(m_WindowNo, form, "Error", "Account Element Not Found For Gratuity Provision. Please contact the administrator.");
	        return;
	    }

	    if (m_product_id <= 0 && nm_m_product_id <= 0 && am_m_product_id <= 0) {
	        FDialog.error(m_WindowNo, form, "Error", "Product Not Found For Gratuity Provision. Please contact the administrator.");
	        return;
	    }
	    int c_period_id=0;
		Timestamp DateTrx = (Timestamp)dateAcctField.getValue();
		
		if (DateTrx == null) {
			FDialog.error(m_WindowNo, form, "Error", "Provide Account Date");
			//isEntered = false;
			return;
		}
		else {
			Date DateAcct = new Date(DateTrx.getTime());
			c_period_id = getPeriod_ID(DateAcct);
			if (c_period_id>0) {
				String isPeriodOpen1;
				try {
					isPeriodOpen1 = isPeriodOpen(DateTrx);
					if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
					{
						isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen1);
						return ;
					}
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
			}
		}

	    //Timestamp docDate = new Timestamp(System.currentTimeMillis());
	    boolean isBtachCreated = false;
	    MJournalBatch batch = null;
	    boolean isJournalCreated = false;
	    MJournal journal = null;
	    Timestamp DateTo = (Timestamp) dateToField.getValue();
	    DateTo = Util.removeTime(DateTo);
	    String linedesc = "";
	    int jline = 10;
	    BigDecimal total_gratuity_provision_amount = Env.ZERO;

	    try {
	        trx = Trx.get(Trx.createTrxName("WCreatePayrollPostingGratuityRev"), true);
	        trx.start();
	        if (trx.isActive()) {
	            set_TrxName(trx.getTrxName());

	            Vector firstSelectedLine = null;
	            for (int i = 0; i < m_selectionList.size(); i++) {
	                if (isSelectionSelected((Checkbox) m_selectionList.get(i))) {
	                    firstSelectedLine = (Vector) provmaplist.get(i);
	                    break;
	                }
	            }

	            if (firstSelectedLine == null) {
	                FDialog.error(m_WindowNo, form, "Error", "No selected entries found.");
	                return;
	            }

	            int parent_org_id = (Integer) firstSelectedLine.get(17);
	            //int c_period_id = (Integer) firstSelectedLine.get(18);
	            X_C_Period hrPeriod = new X_C_Period(Env.getCtx(), c_period_id, get_TrxName());
	            MOrg org = new MOrg(Env.getCtx(), parent_org_id, get_TrxName());

	            if (!isBtachCreated && isCommit) {
	                batch = new MJournalBatch(Env.getCtx(), 0, get_TrxName());
	                batch.setAD_Org_ID(parent_org_id);
	                batch.setC_Period_ID(c_period_id);
	                batch.setDateAcct(DateTrx);
	                batch.setDateDoc(DateTrx);
	                batch.setDescription("Payroll Gratuity Adjustment provision for the period: " + hrPeriod.getName());
	                batch.setPostingType("A");
	                batch.setDocStatus("DR");
	                batch.setDocAction("CO");
	                batch.setGL_Category_ID(1000000);
	                batch.setC_Currency_ID(322);
	                batch.setC_DocType_ID(1000001);
	                if (!batch.save()) {
	                    isCommit = false;
	                    info += " Journal Batch Not Saved. Org : " + org.getName();
	                } else {
	                    isBtachCreated = true;
	                    global_Info = " Payroll Gratuity Adjustment Provision Journal Batch : " + batch.getDocumentNo();
	                }
	            }

	            if (!isJournalCreated && isBtachCreated && isCommit && batch != null && batch.getGL_JournalBatch_ID() > 0) {
	                journal = new MJournal(Env.getCtx(), 0, get_TrxName());
	                journal.setGL_JournalBatch_ID(batch.getGL_JournalBatch_ID());
	                journal.setAD_Org_ID(parent_org_id);
	                journal.setC_Period_ID(c_period_id);
	                journal.setDateAcct(DateTrx);
	                journal.setDateDoc(DateTrx);
	                journal.setDescription("Payroll Gratuity Adjustment provision for the period: " + hrPeriod.getName());
	                journal.setC_AcctSchema_ID(1000000);
	                journal.setC_ConversionType_ID(114);
	                journal.setDocStatus("DR");
	                journal.setDocAction("CO");
	                journal.setPostingType("A");
	                journal.setGL_Category_ID(1000000);
	                journal.setC_Currency_ID(322);
	                journal.setC_DocType_ID(1000000);
	                if (!journal.save()) {
	                    isCommit = false;
	                    info += " Journal Not Saved. Org : " + org.getName();
	                } else {
	                    isJournalCreated = true;
	                }
	            }

	            for (int i = 0; i < m_selectionList.size() && isCommit; i++) {
	                if (isSelectionSelected((Checkbox) m_selectionList.get(i))) {
	                    Vector line = (Vector) provmaplist.get(i);
	                    if (line != null && line.size() > 0) {
	                        int org_ID = (Integer) line.get(0);
	                        int hr_employee_id = (Integer) line.get(1);
	                        int bp_id = (Integer) line.get(2);
	                        String emp_group = (String) line.get(3);
	                        int month_days = (Integer) line.get(4);
	                        int service_year = (Integer) line.get(5);
	                        BigDecimal basic_salary = (BigDecimal) line.get(6);
	                        int hr_function_id = (Integer) line.get(7);
	                        int hr_functionLine_id = (Integer) line.get(8);
	                        int service_days = (Integer) line.get(9);
	                        BigDecimal t_gratuity_provision = (BigDecimal) line.get(12);
	                        BigDecimal t_gratuity_total = (BigDecimal) line.get(13);
	                        BigDecimal t_gratuity_table = (BigDecimal) line.get(14);
	                        int gratuity_year = (Integer) line.get(19);

	                        BigDecimal gratuityProvision = t_gratuity_provision;
	                        
	                        int debitAccountID = 0;
							int creditAccountID = userelement1_id;    // 20012001 – Provision for Gratuity (default credit)
							int debitProdID = 0;
							int creditProdID = m_product_id;          // 1636 – Provision for Gratuity

							boolean isEligible = true;
							String matchedCriteria = "";
							// Step 1: Gratuity Eligibility + Account Setup
							// ===============================
							// ----- Criteria 1: Not Eligible -----
							if (service_year < 1 || gratuity_year < 1) {
							    //gratuityProvision = Env.ZERO;
								if(gratuityProvision.compareTo(Env.ZERO) == 0) {	
								    isEligible = false;
							    }
								else {
									if ("Management".equals(emp_group)) {
								        debitAccountID = userelement2_id;    // 60010501 – Salaries-Gratuity
								        debitProdID = nm_m_product_id;       // 1069
								        matchedCriteria = "Criteria 1: Management eligible.";
								    } else {
								        debitAccountID = userelement3_id;    // 60011501 – Wages-Gratuity
								        debitProdID = am_m_product_id;       // 1080
								        matchedCriteria = "Criteria 1: Non-Management eligible.";
								    }
								}
							    matchedCriteria = "Criteria 1: Not eligible.";
							}

							// ----- Criteria 2: Service < 5 and Non-Management only -----
							else if (service_year < 5) {
							    if ("Non Management".equals(emp_group)) {
							        debitAccountID = userelement3_id;    // 60011501 – Wages-Gratuity
							        debitProdID = am_m_product_id;       // 1080
							        matchedCriteria = "Criteria 2: Non-Management eligible.";
							    } else {
							        //gratuityProvision = Env.ZERO;
							    	if(gratuityProvision.compareTo(Env.ZERO) == 0) {	
									    isEligible = false;
								    }
							    	else {
							    		debitAccountID = userelement2_id;    // 60010501 – Salaries-Gratuity
								        debitProdID = nm_m_product_id;       // 1069
							    	}
							        matchedCriteria = "Criteria 2: Management not eligible.";
							    }
							}

							// ----- Criteria 3: 5 ≤ Service < 10 -----
							else if (service_year >= 5 && service_year < 10) {
							    if ("Management".equals(emp_group)) {
							        debitAccountID = userelement2_id;    // 60010501 – Salaries-Gratuity
							        debitProdID = nm_m_product_id;       // 1069
							        matchedCriteria = "Criteria 3: Management eligible.";
							    } else {
							        debitAccountID = userelement3_id;    // 60011501 – Wages-Gratuity
							        debitProdID = am_m_product_id;       // 1080
							        matchedCriteria = "Criteria 3: Non-Management eligible.";
							    }
							}

							// ----- Criteria 4/5: Service ≥ 10 -----
							else if (service_year >= 10) {
							    if ("Management".equals(emp_group)) {
							        debitAccountID = userelement2_id;    // 60010501 – Salaries-Gratuity
							        debitProdID = nm_m_product_id;       // 1069
							        matchedCriteria = "Criteria 4/5: Management eligible.";
							    } else {
							        debitAccountID = userelement3_id;    // 60011501 – Wages-Gratuity
							        debitProdID = am_m_product_id;       // 1080
							        matchedCriteria = "Criteria 4/5: Non-Management eligible.";
							    }
							}

							// Optional debug log
							System.out.println("Gratuity Provision Criteria: " + matchedCriteria);

	                        if (isCommit && isEligible && isJournalCreated && journal != null && journal.getGL_Journal_ID() > 0 && gratuityProvision.compareTo(Env.ZERO) != 0) {
	                            BigDecimal gamount = gratuityProvision.abs();
	                            boolean isReversal = gratuityProvision.compareTo(Env.ZERO) < 0;

	                            if (isReversal) {
	                                isCommit = createProvisionJournalLine(journal.getGL_Journal_ID(), gamount, hr_functionLine_id, creditAccountID, jline, parent_org_id, "Reverse Provision for Gratuity."+matchedCriteria, creditProdID, c_period_id);
	                                jline += 10;
	                                if(isCommit) {
	                                	isCommit = createProvisionJournalLine(journal.getGL_Journal_ID(), gamount.negate(), hr_functionLine_id, debitAccountID, jline, org_ID, "Reverse Gratuity Expense." + matchedCriteria, debitProdID, c_period_id);
	                                	jline += 10;
	                                }
	                            } else {
	                                isCommit = createProvisionJournalLine(journal.getGL_Journal_ID(), gamount, hr_functionLine_id, debitAccountID, jline, org_ID, "Gratuity Expense."+matchedCriteria, debitProdID, c_period_id);
	                                jline += 10;
	                                if(isCommit) {
	                                	isCommit = createProvisionJournalLine(journal.getGL_Journal_ID(), gamount.negate(), hr_functionLine_id, creditAccountID, jline, parent_org_id, "Provision for Gratuity."+matchedCriteria, creditProdID, c_period_id);
	                                	jline += 10;
	                                }
	                            }

	                            if (isCommit && gratuityProvision.compareTo(Env.ZERO) != 0) {
	                                isCommit = createEmpPayrollProvision(hr_employee_id, bp_id, org_ID, hr_function_id, hr_functionLine_id, "Gratuity/Provision Adjustment", emp_group, month_days, service_year, basic_salary, service_days, t_gratuity_provision, t_gratuity_total, t_gratuity_table, c_period_id);
	                            }
	                        }
	                    }
	                }
	            }

	            // Finalize batch after processing all selections
	            if (isBtachCreated && isCommit && batch != null && batch.getGL_JournalBatch_ID() > 0) {
	                boolean isProcessed = batch.processIt(batch.DOCACTION_Complete);
	                if (!isProcessed) {
	                    isCommit = false;
	                    info += " Journal Batch Not Completed." + batch.getProcessMsg();
	                } else {
	                    batch.setDocStatus(batch.DOCSTATUS_Completed);
	                    batch.setDocAction(batch.DOCACTION_Close);
	                    if (!batch.save()) {
	                        isCommit = false;
	                        info += " Journal Batch Not Updated.";
	                    }
	                }
	            }

	            if (isCommit) {
	                trx.commit();
	                addOrder();
	                FDialog.info(m_WindowNo, form, "Message", info + "\n" + global_Info);
	            } else {
	                trx.rollback();
	                FDialog.error(m_WindowNo, form, "Message", info + " Transaction Rolled Back.");
	            }
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	        try {
	            trx.rollback();
	            FDialog.error(m_WindowNo, form, "Message", "Exception Found: " + e.getMessage());
	        } catch (Exception ex) {
	            ex.printStackTrace();
	        }
	    } finally {
	        if (trx != null) trx.close();
	        set_TrxName(null);
	    }
	}

	
	//===============For Creating Gratuity/Festival Bonus/Annual Leave Encashment Provision added on 2022-09-21
	

	private boolean createEmpPayrollProvision(int emp_ID,int bp_ID,int org_id,int hr_function_id,int hr_functionLine_id,String type
			,String emp_group,int month_days,int service_year,BigDecimal basic_salary,int service_days,BigDecimal amount
			,BigDecimal total_gratuity,BigDecimal total_gratuity_table, int c_period_id) //===Added on 2024-02-28 by Shusmita

	{		
		boolean isEmpProvisionCommit=true;
		X_C_Period hrPeriod= new X_C_Period(Env.getCtx(),c_period_id,get_TrxName());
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
	private boolean createProvisionJournalLine(int GL_Journal_ID,BigDecimal amount,int hr_functionLine_id,int account_id,int jline,int org_id
			,String linedesc,int serviceProd_ID,int c_period_id)
	{		
		boolean isJournalLineCommit=true;
		Timestamp DateAcct = (Timestamp)dateAcctField.getValue();
		X_C_Period hrPeriod= new X_C_Period(Env.getCtx(),c_period_id,get_TrxName());
		MOrg org= new MOrg (Env.getCtx(),org_id,get_TrxName());

		if(amount.compareTo(Env.ZERO) != 0) {
			MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
			journalLine.setGL_Journal_ID(GL_Journal_ID);
			journalLine.setAD_Org_ID(org_id);
			journalLine.setDateAcct(DateAcct);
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
				//cb.setSelected(allSelectField.isChecked());
				if (cb.isEnabled()) {  // only modify checkboxes that are enabled
	                cb.setSelected(allSelectField.isChecked());
	            }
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
	private ArrayList numberBox = new ArrayList();

	
	private void addOrderLine (int sl,Vector provLine)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		Vector line = provLine;
		
		int org_id=(Integer)line.get(0); 		
		int hr_employee_id=(Integer)line.get(1);				
		int bp_id=(Integer)line.get(2);				
		//int org_id=(Integer)line.get(3);
		String emp_group=(String)line.get(3);
		int month_days=(Integer)line.get(4);
		int service_year=(Integer)line.get(5);
		BigDecimal basic_salary=(BigDecimal)line.get(6);
		int hr_function_id=(Integer)line.get(7);
		int hr_functionLine_id=(Integer)line.get(8);
		int service_days=(Integer)line.get(9);
		BigDecimal t_leave_provision=(BigDecimal)line.get(10);
		BigDecimal t_bonus_provision=(BigDecimal)line.get(11);
		BigDecimal t_gratuity_provision=(BigDecimal)line.get(12);
		

		BigDecimal t_gratuity_total=(BigDecimal)line.get(13);
		BigDecimal t_gratuity_table=(BigDecimal)line.get(14);
		
		String length_of_service=(String)line.get(15);
		String hrdepartment=(String)line.get(16);
//		int gratuity_year=(Integer)line.get(17);
		Date servicedate=(Date)line.get(18);
//		int gratuity_year=(Integer)line.get(19);
//		String employee_code=(String)line.get(19);
		
		MHREmployee  emp =new MHREmployee(Env.getCtx(), hr_employee_id, null);

		Timestamp joindate1 = (Timestamp) emp.getStartDate();
		Date joindate = new Date(joindate1.getTime());

		MOrg org= new MOrg(Env.getCtx(),org_id,null);		

		Checkbox cb = new Checkbox();
		boolean selected = true;
		cb.setSelected(false);
		
		Integer T_PayrollProvision_ID = getCheckPayrollProvision(bp_id);
		if (T_PayrollProvision_ID != null && T_PayrollProvision_ID > 0) {
		    cb.setEnabled(false);
		} else {
		    cb.setEnabled(true);
		}
		//cb.setSelected(false);
		//cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		productColRow.appendCellChild(new Label(""+org.getName()),4);
		productColRow.appendCellChild(new Label(""+emp.getValue()),2);
		productColRow.appendCellChild(new Label(""+emp.getName()),3);
		productColRow.appendCellChild(new Label(""+joindate),2); //joindate

		productColRow.appendCellChild(new Label(""+servicedate),2);
		productColRow.appendCellChild(new Label(""+emp_group),2);
		productColRow.appendCellChild(new Label(""+hrdepartment),2);
		productColRow.appendCellChild(new Label(""+length_of_service),2);
		productColRow.appendCellChild(new Label(""+t_gratuity_total.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
		productColRow.appendCellChild(new Label(""+t_gratuity_table.setScale(2, BigDecimal.ROUND_HALF_UP)).rightAlign(),2);
//		productColRow.appendCellChild(new Label(""+t_gratuity_provision).rightAlign(),2);
		
		WNumberEditor gratuity_total = new WNumberEditor("productAmt", false, false, true, DisplayType.Amount, "");
		gratuity_total.setReadWrite(false);
		gratuity_total.setValue(t_gratuity_provision.setScale(2, BigDecimal.ROUND_HALF_UP));
		//gratuity_total.addValueChangeListener(this);
		numberBox.add(gratuity_total);
		productColRow.appendCellChild(gratuity_total.getComponent(), 2);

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
	
	private ArrayList getPayrollProvision1(String p_AD_Org_ID)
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
	
	//private HashMap getOrgWisePayrollProvision()
	private ArrayList getOrgWisePayrollProvision()
	{
		//HashMap provdataMap=new HashMap();
		//HashMap<Integer, Vector> provdataMap = new HashMap<>();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		ArrayList provdata=new ArrayList();
		String Status="";
		if(StatusName!= null && !StatusName.trim().isEmpty()) {
			Status =getStatusvalue();
		}
		Timestamp dateFrom1 = (Timestamp) dateField.getValue();
		Timestamp dateTo1 = (Timestamp) dateToField.getValue();
		Date dateFrom = new Date(dateFrom1.getTime());
		Date dateTo = new Date(dateTo1.getTime());
//		if (dateFrom.before(dateTo) || dateFrom.equals(dateTo)) {
//            addOrder();
//        }
		
		String ext="",statuscheck="";

		if(AD_Org_ID>0) {
			ext= " and (e.ad_org_id="+AD_Org_ID+" or e.org_id = "+AD_Org_ID
					+" or (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end)) ="+AD_Org_ID+"))";
		}

		if (Status != null && !Status.trim().isEmpty()) {
		    statuscheck = " and coalesce(hh.status, e.status) = '" + Status + "' \n";
		}
		
		String sql="select * from (SELECT  emp_Org_id,hr_employee_id,c_bpartner_id,employee_group,diff_days as diff_month,diff_year,\n" + 
				"					current_basic_amount as get_basic,hr_employee_function_id,hr_employee_functionline_id,service_days\n" + 
				"					,((current_basic_amount/2)/365)*diff_days as leave_provision,\n" + 
				"					((current_basic_amount*2)/365)*diff_days as bonus_provision \n" + 
				"					,(case	when diff_year < 10 then \n" + 
				"					(CASE WHEN (diff_year < 1 OR gratuity_year < 1) THEN 0\n" + 
				"					  WHEN (diff_year < 5 AND employee_group = 'Non Management' AND gratuity_year >= 1) THEN \n" + 
				"					    (current_basic_amount::numeric)*gratuity_year::numeric\n" + 
				"					  WHEN (diff_year >= 5 AND gratuity_year >= 5) THEN \n" + 
				"					    (current_basic_amount::numeric)*gratuity_year::numeric else 0 end)\n" + 
				"					when diff_year >=10 then (current_basic_amount*1.5)*gratuity_year::numeric end)\n" + 
				"					- (Select coalesce(sum(amount),0)  \n" + 
				"					 from 	T_PayrollProvision pv \n" + 
				"						Join C_Period prd on (prd.C_Period_ID = pv.C_Period_ID) \n" + 
				"					 where provision_type='Gratuity' and C_BPartner_ID=P.c_bpartner_id \n" + 
				"					) as gratuity_provision \n" + 
				"					,(case	when diff_year < 10 then \n" + 
				"					(CASE WHEN (diff_year < 1 OR gratuity_year < 1) THEN 0\n" + 
				"					  WHEN (diff_year < 5 AND employee_group = 'Non Management' AND gratuity_year >= 1) THEN \n" + 
				"					    (current_basic_amount::numeric)*gratuity_year::numeric\n" + 
				"					  WHEN (diff_year >= 5 AND gratuity_year >= 5) THEN \n" + 
				"					    (current_basic_amount::numeric)*gratuity_year::numeric else 0 end)\n" + 
				"					when diff_year >=10 then (current_basic_amount*1.5)*gratuity_year::numeric end) total_gratuity  \n" + 
				"					,(Select coalesce(sum(amount),0)  \n" + 
				"					 from 	T_PayrollProvision pv \n" + 
				"					 where 	provision_type='Gratuity' and C_BPartner_ID=P.c_bpartner_id \n" + 
				"					) gratuity_table \n" + 
				"					,length_of_service,hrdepartment\n" + 
				"					,parent_org(emp_Org_id) parent_org_id,servicedate"
						+ ",gratuity_year \n" + 
				" \n" + 
				"				From \n" + 
				"				(select e.hr_employee_id,e.c_bpartner_id,emp_Org_id,e.startdate \n" + 
				"					,employee_group ,diff_days ,diff_year \n" + 
				"					,coalesce((current_basic_amount),0) as current_basic_amount \n" + 
				"					,e.hr_employee_function_id,empfunction,\n" + 
				"					e.hr_employee_functionline_id,functiondept \n" + 
				"					,service_days,prev_service_days \n" + 
				"					\n" + 
				"					,length_of_service,\n" + 
				"					employee,employee_code\n" + 
				"					,hrdepartment,month\n" + 
				"					,e.diff_year+(case when month>=6 then 1 else 0 end)  as gratuity_year,servicedate\n" + 
				"				\n" + 
				"				from\n" + 
				"				( \n" + 
				"				SELECT  e.hr_employee_id,e.c_bpartner_id,(case when e.org_id is not null then e.org_id else e.ad_org_id end) as emp_Org_id,e.name,e.startdate \n" + 
				"					,case when (Select value from HR_List where HR_List_ID=j.HR_List_ID) in ('01','02','03') then 'Non Management' else 'Management' end as employee_group \n" + 
				"				 \n" + 
				"					,cast(extract (month from age(hh.servicedate::date, e.startdate - Interval '1 day')) as numeric(10,0)) diff_days \n" + 
				"				 \n" + 
				"					,date_part('year',age(hh.servicedate::date,e.startdate-Interval '1 day')) as diff_year \n" + 
				"				 \n" + 
				"					,coalesce((select coalesce(ab.amount,0) from hr_attribute ab where ab.hr_concept_id=1000000 and ab.c_bpartner_id=e.c_bpartner_id),0) as current_basic_amount \n" + 
				"				 \n" + 
				"					,fn.hr_employee_function_id,fn.function as empfunction,\n" + 
				"					ef.hr_employee_functionline_id,ef.value||'-'||ef.department as functiondept \n" + 
				"				 \n" + 
				"					,(hh.servicedate::date - e.startdate::date+1) as service_days \n" + 
				"					,((hh.servicedate::date - 1) - e.startdate::date+1) as prev_service_days \n" + 
				"					,cast(extract (year from age(hh.servicedate::date, e.startdate - Interval '1 day')) as numeric(10,0)) ||' year '||\n" + 
				"					 cast(extract (month from age(hh.servicedate::date, e.startdate - Interval '1 day')) as numeric(10,0)) || ' month ' ||\n" + 
				"					 cast(extract (day from age(hh.servicedate::date, e.startdate - Interval '1 day')) as numeric(10,0))|| ' days'\n" + 
				"					as length_of_service\n" + 
				"					,e.name employee,e.value employee_code\n" + 
				"					,(SELECT (case when (child.hr_department_parent_id is null) then child.Name else parent.Name end)\n" + 
				"					FROM hr_department child\n" + 
				"					left JOIN hr_department parent ON child.hr_department_parent_id = parent.hr_department_id\n" + 
				"					WHERE child.hr_department_id = e.hr_department_id\n" + 
				"					FETCH FIRST 1 ROW only) hrdepartment\n" + 
				"					\n" + 
				"					,(case when cast(extract (month from age(hh.servicedate::date, e.startdate - Interval '1 day' )) as numeric(10,0))='10' then '9'\n" + 
				"			        when cast(extract (month from age(hh.servicedate::date , e.startdate - Interval '1 day')) as numeric(10,0))='11' then '9'\n" + 
				"			        when cast(extract (month from age(hh.servicedate::date , e.startdate - Interval '1 day' )) as numeric(10,0))='12'\n" + 
				"			        then '9' else cast(extract (month from age(hh.servicedate::date , e.startdate - Interval '1 day')) as numeric(10,0)) end ) as month\n" + 
				"					,hh.servicedate::date\n" + 
				"					\n" + 
				"				FROM    hr_employee e \n" + 
				"					join hr_employee_functionline ef on(e.hr_employee_functionline_id=ef.hr_employee_functionline_id) \n" + 
				"					join hr_employee_function fn on(ef.hr_employee_function_id=fn.hr_employee_function_id) \n" + 
				"					JOIN HR_Job j ON (e.HR_Job_ID = j.HR_Job_ID) \n" + 
				"					join HR_History hh on (hh.hr_employee_id=e.hr_employee_id and hh.type='R')\n" + 
				"					 \n" + 
				"				WHERE  e.ad_org_id !=0 \n" + 
				"				and (coalesce(hh.status,e.status) in ('DC','RE','RM','DH','TM','DM','RN','RT') )\n" + 
				"				  	AND coalesce((select coalesce(ab.amount,0) from hr_attribute ab where ab.hr_concept_id=1000000 and ab.c_bpartner_id=e.c_bpartner_id),0) > 0  \n" + 
				"					and (parent_org((case when e.org_id is not null then e.org_id else e.ad_org_id end))) != 1000214   \n" +  //===exclude Kazi media Ltd\n" + 
				"				\n" +ext + " "+statuscheck+" \n" + 
				"					AND ( hh.servicedate::date between '"+dateFrom+"'::date and '"+dateTo+"'::date ) \n" + 
				"			and not EXISTS(Select 1  from 	T_PayrollProvision pv Join C_Period prd on (prd.C_Period_ID = pv.C_Period_ID) \n" + //2025-07-21
				"				where provision_type='Gratuity/Provision Adjustment' and C_BPartner_ID=e.c_bpartner_id FETCH FIRST 1 ROW only) \n" + 
				"				 \n" + 
				"				GROUP BY employee_group,e.hr_employee_id,e.c_bpartner_id,emp_Org_id,fn.hr_employee_function_id,\n" + 
				"				fn.function,ef.hr_employee_functionline_id,hh.servicedate\n" + 
				"					 \n" + 
				"				ORDER BY employee_group \n" + 
				"				) e\n" + 
				"				) P ) pp where coalesce(gratuity_provision)!=0 \n" + 
				"		order by emp_Org_id " ;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next ())
			{	
				int org_id=rs.getInt(1);				
				int hr_employee_id=rs.getInt(2);				
				int bp_id=rs.getInt(3);				
//				int org_id=rs.getInt(1);
				String emp_group=rs.getString(4);
				int month_days=rs.getInt(5);
				int service_year=rs.getInt(6);
				BigDecimal basic_salary=rs.getBigDecimal(7);
				int hr_function_id=rs.getInt(8);
				int hr_functionLine_id=rs.getInt(9);
				int service_days=rs.getInt(10);
				BigDecimal t_leave_provision=rs.getBigDecimal(11);
				BigDecimal t_bonus_provision=rs.getBigDecimal(12);
				BigDecimal t_gratuity_provision=rs.getBigDecimal(13);
				
	
				BigDecimal t_gratuity_total=rs.getBigDecimal(14);
				BigDecimal t_gratuity_table=rs.getBigDecimal(15);
				
				String length_of_service=rs.getString(16);
				String hrdepartment=rs.getString(17);
				
				int parent_org_id=rs.getInt(18);
				Date servicedate=rs.getDate(19);
				int gratuity_year=rs.getInt(20);

 
				
				Vector line = new Vector();
				line.add(org_id); //line.add(emp_group);
				line.add(hr_employee_id);
				line.add(bp_id);
				
				line.add(emp_group);
				line.add(month_days);
				line.add(service_year);			
				line.add(basic_salary);		
				line.add(hr_function_id);	
				line.add(hr_functionLine_id);	
				line.add(service_days);			
				line.add(t_leave_provision);	
				line.add(t_bonus_provision);		
				line.add(t_gratuity_provision);	
				
				line.add(t_gratuity_total);	
				line.add(t_gratuity_table);
				
				line.add(length_of_service);
				line.add(hrdepartment);
				line.add(parent_org_id);
				line.add(servicedate);
				line.add(gratuity_year);
				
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
	private String getStatusvalue()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String StatusValue="";
		
		String sql = " Select rr.value,rr.name from AD_Ref_List rr " + 
			"where rr.ad_reference_id =1000005 and rr.isActive='Y' " + 
			"and rr.name in ('Resigned','Retirement','Removal','Retrenchment','Terminated','Dismissed','Discharge','Death')" +
			" and rr.name='"+StatusName+"' ORDER BY rr.name";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				StatusValue =rs.getString(1);				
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
		return StatusValue; 
	}
	
	private ArrayList getTHRAdjustmentRev()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		ArrayList provdata1=new ArrayList();

		String sql = "select m_product_id,nm_m_product_id,am_m_product_id,userelement1_id,userelement2_id,userelement3_id " + 
				" from T_HR_AdjustmentRev " + 
				" where isactive='Y' order by T_HR_AdjustmentRev_id desc fetch first 1 rows only ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				int m_product_id=rs.getInt(1);				
				int nm_m_product_id=rs.getInt(2);				
				int am_m_product_id=rs.getInt(3);				
				int userelement1_id=rs.getInt(4);
				int userelement2_id=rs.getInt(5);
				int userelement3_id=rs.getInt(6);
				
				
				Vector line = new Vector();
				line.add(m_product_id); 
				line.add(nm_m_product_id);
				line.add(am_m_product_id);
				line.add(userelement1_id);
				line.add(userelement2_id);
				line.add(userelement3_id);			
				
				provdata1.add(line);	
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
		return provdata1; 
	}
	
	private int getCheckPayrollProvision(int bp_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int T_PayrollProvision_ID=0;

		String sql = "Select T_PayrollProvision_ID  from T_PayrollProvision pv \n" + 
				"Join C_Period prd on (prd.C_Period_ID = pv.C_Period_ID) \n" + 
				"where provision_type = 'Gratuity/Provision Adjustment' \n" + 
				"and C_BPartner_ID="+bp_id+" and pv.ad_client_id="+AD_Client_ID+" FETCH FIRST 1 ROW only";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery();
			while (rs.next ())
			{	
				T_PayrollProvision_ID=rs.getInt(1);				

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
		return T_PayrollProvision_ID; 
	}
	
	private int getPeriod_ID(Date DateAcct)
	{
		int Period_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql ="select c_period_id from c_period where ('"+DateAcct+"' between startdate and enddate) and ad_client_id="+AD_Client_ID+" FETCH FIRST 1 ROW only";
				
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,null);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				Period_ID=rs.getInt(1);				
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
		return Period_ID; 
	}

}