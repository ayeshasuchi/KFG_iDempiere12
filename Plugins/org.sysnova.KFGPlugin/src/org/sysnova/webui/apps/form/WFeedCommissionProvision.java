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
import org.compiere.model.MBankAccount;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MDocType;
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
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.X_T_FeedComProvision;
import org.sysnova.model.X_T_FeedComProvisionLine;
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

public class WFeedCommissionProvision extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WFeedCommissionProvision.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();
	private WEditor pPeriodField;
	
	private Label comTypeLabel = new Label("Commission Criteria");
	private Listbox comTypeField = new Listbox();
	int comType_ID=0;
	String comType_name="";
	
	private Label typeLabel = new Label("Commission Type");
	private Listbox typeField = new Listbox();
	int type_ID=0;
	String type_name="";

	int C_Period_ID=0;
	
	private Label orgLabel = new Label("Org");
	private WEditor orgField;
	
	private Checkbox allSelectField = new Checkbox();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	
	private ArrayList commissionList = new ArrayList();

	int AD_Org_ID = 0;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private String m_trxName = null;
	
	//===commission rename to Discount @03Dec2023@
	//String chargeName="Distributors Commission Feed-General";
	String chargeName="Trade Discount Feed-General";
	String monthlyCommissionDr_Account="40151004"; //40151004_Distributors Commission-Monthly Target-Feed 
	String monthlyCommissionCr_Account="20052007"; //20052007 Accrued Expenditure Credit
	String annualCommissionDr_Account="40151003"; //40151003_Distributors Commission- Annual Target 
	String annualCommissionCr_Account="20052007"; //Accrued Expenditure
		//"20052008"; //20052008 Provision for Expenses
	
	String monthlyCommissionDr_Prod="s1438"; //
	String monthlyCommissionCr_Prod="s1666"; //
	
	String annualCommissionDr_Prod="s1442"; //
	String annualCommissionCr_Prod="s1667"; //

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WFeedCommissionProvision() {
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
		else if (name.equals("C_Period_ID")){
			C_Period_ID=0;
			if(value !=null)
			{
				pPeriodField.setValue(value);
				C_Period_ID = ((Integer)value).intValue();
				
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
						Env.getLanguage(Env.getCtx()), "C_Period_ID", 0,
				false, "C_Period_ID in (Select distinct C_Period_ID from T_FeedComProvision where coalesce(isProvisioned,'N')='N' and coalesce(isProcessed,'N')='N' )" );
				//get (Env.getCtx(), m_WindowNo, 0, 1000251, DisplayType.TableDir);
		pPeriodField = new WTableDirEditor ("C_Period_ID", false, false, true, hrPeriodL);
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
		C_Period_ID=0;
		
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
		
		row1.appendCellChild(typeLabel);
		row1.appendCellChild(typeField,3);		
		
		typeField.setRows(1);
		typeField.setMold("select");
		typeField.setStyle("width:200px");
		KeyNamePair[] typeFieldPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Annual Commission"));
		list1.add(new KeyNamePair(2, "Monthly Commission"));
		
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        typeFieldPair=retValue1;

		for (int i = 0; i < typeFieldPair.length; i++)
		{
			typeField.appendItem(typeFieldPair[i].getName(), typeFieldPair[i]);
		}
		typeField.addActionListener(this);	
				
		row1.appendCellChild(periodLabel);
		row1.appendCellChild(pPeriodField.getComponent(),3);	
		
		row1.appendCellChild(comTypeLabel);
		row1.appendCellChild(comTypeField,3);		
		
		comTypeField.setRows(1);
		comTypeField.setMold("select");
		comTypeField.setStyle("width:200px");
		KeyNamePair[] comTypeFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Yearly Sales Volume"));
		list11.add(new KeyNamePair(2, "Yearly Growth"));
		list11.add(new KeyNamePair(3, "Exclusive BP")); 
		list11.add(new KeyNamePair(4, "Cash BP")); 
		
        KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
        list11.toArray(retValue11);
        comTypeFieldPair=retValue11;

		for (int i = 0; i < comTypeFieldPair.length; i++)
		{
			comTypeField.appendItem(comTypeFieldPair[i].getName(), comTypeFieldPair[i]);
		}
		comTypeField.addActionListener(this);	
		comTypeField.setEnabled(false);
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
		btnList.clear();
		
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
	
	private ArrayList getMonthlyCommissionList() 
	{
		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String ext_cond=""+" and provision_type = '"+type_name+"'";
		
		if(comType_ID > 0) {
			ext_cond=ext_cond+" and commisionType = '"+comType_name+"'";
		}
		//if(type_ID > 0) {
		//	ext_cond=ext_cond+" and provision_type = '"+type_name+"'";
		//}
		

		sql = " Select T_FeedComProvision_ID,C_BPartner_ID,commisionType \n" + 
				"\n" + 
				"FROM T_FeedComProvision p     \n" + 

				"\n" + 
				"WHERE 	C_Period_ID = "+C_Period_ID
				+" and coalesce(isProcessed,'N')='N'  and coalesce(isProvisioned,'N')='N' "
				//+ " and commisionType like 'Yearly%'\n" 
				+ext_cond+"\n"
				+" order by C_BPartner_ID,commisionType "
				;

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				confirmOrglist.add(rs.getInt(1));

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
	
	private ArrayList getOrgActivityWiseSales(int bpartner_ID,int T_FeedComProvision_ID) 
	{
		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;		
	
		sql = " Select T_FeedComProvisionLine_ID from T_FeedComProvisionLine "
				+ " where T_FeedComProvision_ID = "+T_FeedComProvision_ID;

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				confirmOrglist.add(rs.getInt(1));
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
		commissionList.clear();
		btnList.clear();
		
		Caption title2 = new Caption("Monthly Commission Detail");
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
		
		Label t=new Label("BUsiness Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,5);
		
		t=new Label("Sales Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Sales Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Commission Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Commission Percent");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Commission Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("View Detail");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		if(C_Period_ID > 0) {			
			commissionList=getMonthlyCommissionList(); 			
			for(int i=0;i<commissionList.size();i++){
				//Vector orgLine=(Vector)commissionList.get(i);
				int T_FeedCommission_ID=(Integer)commissionList.get(i);
				addOrderLine((i+1),T_FeedCommission_ID);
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
		
		if (source == periodField)
		{
			C_Period_ID=0;		
			ListItem listitemperiod = periodField.getSelectedItem();
			Object periodFieldvalue =null;
			KeyNamePair periodFieldKeyNamePair = null;
			if (listitemperiod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listitemperiod.getValue();
				periodFieldvalue= periodFieldKeyNamePair.getKey();
				C_Period_ID=Integer.valueOf( periodFieldvalue+"").intValue();
			}
			
			addOrder();
			
		}
		else if (source == typeField)
		{
			type_ID=0;		
			ListItem listitemperiod = typeField.getSelectedItem();
			Object periodFieldvalue =null;
			KeyNamePair periodFieldKeyNamePair = null;
			if (listitemperiod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listitemperiod.getValue();
				periodFieldvalue= periodFieldKeyNamePair.getKey();
				type_ID=Integer.valueOf( periodFieldvalue+"").intValue();
			}

			if(type_ID > 0) {
				if(type_ID == 1) {
					type_name="AnnualCommissionProvision";
					comTypeField.setEnabled(true);
				}
				if(type_ID == 2) {
					type_name="MonthlyCommissionActual";
					comTypeField.setEnabled(false);
					comType_name="";
					comType_ID=0;
					comTypeField.setSelectedIndex(0);
				}
			}
			else {
				type_name="";
			}
			addOrder();
			
		}
		else if (source == comTypeField)
		{
			comType_ID=0;		
			ListItem listitemperiod = comTypeField.getSelectedItem();
			Object periodFieldvalue =null;
			KeyNamePair periodFieldKeyNamePair = null;
			if (listitemperiod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listitemperiod.getValue();
				periodFieldvalue= periodFieldKeyNamePair.getKey();
				comType_ID=Integer.valueOf( periodFieldvalue+"").intValue();
			}

			if(comType_ID > 0) {
				if(comType_ID == 1) comType_name="YearlySalesVolume";
				if(comType_ID == 2) comType_name="YearlyGrowth";
				if(comType_ID == 3) comType_name="YearlyExclusiveBP";
				if(comType_ID == 4) comType_name="YearlyCashBP";

			}
			else {
				comType_name="";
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
		else if (source instanceof Button)
		{
			for(int i=0;i<commissionList.size();i++){
				int T_FeedCommission_ID = (Integer)commissionList.get(i);
				
				Button detailBtn=(Button)btnList.get(i);
				if (source == detailBtn)
				{
					if(!isSelectionSelected(m_selectionList.get(i))){
			        	FDialog.error(m_WindowNo, form, "FillMandatory", " Line Not Selected ");
						return;
					}
					if(T_FeedCommission_ID > 0){
											
						WCommissionDetail ss= new WCommissionDetail(m_WindowNo,T_FeedCommission_ID,0);
					}
					
				}
			}
			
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
		
		if(type_ID == 2) {
			int monthlyCommissionDr_Account_ID = getProvisionPayableAcct_ID(monthlyCommissionDr_Account);
			if(monthlyCommissionDr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Monthly Commission Debit Account Not Found For Element Value : "+monthlyCommissionDr_Account);
				return;
			}
			int monthlyCommissionDr_Prod_ID=getServiceProd_ID(monthlyCommissionDr_Prod);
			if(monthlyCommissionDr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Monthly Commission Debit with Value : "+monthlyCommissionDr_Prod);
				return;
			}
			int monthlyCommissionCr_Account_ID = getProvisionPayableAcct_ID(monthlyCommissionCr_Account);
			if(monthlyCommissionCr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Monthly Commission Credit Account Not Found For Element Value : "+monthlyCommissionCr_Account);
				return;
			}
			int monthlyCommissionCr_Prod_ID=getServiceProd_ID(monthlyCommissionCr_Prod);
			if(monthlyCommissionCr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Monthly Commission Credit with Value : "+monthlyCommissionCr_Prod);
				return;
			}
		}
		else if(type_ID == 1) {
			int annualCommissionDr_Account_ID = getProvisionPayableAcct_ID(annualCommissionDr_Account);
			if(annualCommissionDr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Annual Commission Debit Account Not Found For Element Value : "+annualCommissionDr_Account);
				return;
			}
			int annualCommissionDr_Prod_ID=getServiceProd_ID(annualCommissionDr_Prod);
			if(annualCommissionDr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Annual Commission Debit with Value : "+annualCommissionDr_Prod);
				return;
			}
			int annualCommissionCr_Account_ID = getProvisionPayableAcct_ID(annualCommissionCr_Account);
			if(annualCommissionCr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Annual Commission Credit Account Not Found For Element Value : "+annualCommissionCr_Account);
				return;
			}
			int annualCommissionCr_Prod_ID=getServiceProd_ID(annualCommissionCr_Prod);
			if(annualCommissionCr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Annual Commission Credit with Value : "+annualCommissionCr_Prod);
				return;
			}
		}
		
		String givenMovementList_msg="<b><font size=1 color=blue >Confirm Customer Monthly Commission Adjustment</font></b>";
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
			"<table border='1'>" +
		    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Customer</font></td>"+
			"<td BGCOLOR='#C0C0C0'><font size=1>Sales Qty</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Sales Amount</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Commission Percent</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Commission Amount</font></td>"+
			"</tr>";
		
		BigDecimal total_commission=Env.ZERO;		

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
						
						int T_FeedCommission_ID = (Integer)commissionList.get(i);
								
						X_T_FeedComProvision fd=new X_T_FeedComProvision (Env.getCtx(),T_FeedCommission_ID,null);
						MBPartner bp= new MBPartner (Env.getCtx(),fd.getC_BPartner_ID(),null);

						
						total_commission=total_commission.add(fd.getCommissionAmt());

						
						int alreadyProcessedOrg_ID=getAlreadyProcessedData(T_FeedCommission_ID);
						
						if(alreadyProcessedOrg_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", " Feed Commission Data already confirmed for BP :"+bp.getValue()+"-"+bp.getName() );
							return;
						}
						
						ArrayList orgActivityWiseSales_list = getOrgActivityWiseSales(fd.getC_BPartner_ID(),T_FeedCommission_ID);
						
						if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
							
						}
						else {
							FDialog.error(m_WindowNo, form, "Error", " Org and activity wise sales of the period not found for BP :"+bp.getValue()+"-"+bp.getName() );
							return;
						}
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr >" +
								"<td  colspan='3' ><font size=-2>"+bp.getValue()+"-"+bp.getName()+"</font></td>" +
								"<td align=right><font size=-2>"+fd.getCurrentQty().setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+fd.getSalesVolume().setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+fd.getcomPercent().setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" +
								"<td align=right><font size=-2>"+fd.getCommissionAmt().setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
								;
						givenMovementList_msg=givenMovementList_msg+"</tr>";
				        
					}
				}
				givenMovementList_msg=givenMovementList_msg+"" +
						"<tr BGCOLOR='#C0C0C0'>" +
						"<td  colspan='6'><font size=-2></font></td>" +
						"<td align=right><font size=-2>"+total_commission.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
						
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
	private void createOrder ()
	{
		boolean isCommit=true;
		info="";
		global_Info="Invoice : ";
		
		int dr_elementvalue_id = 0;
		int dr_Product_ID=0;
		
		int cr_elementvalue_id = 0;
		int cr_Product_ID=0;
		
		int chargeID=getCharge_ID(chargeName);
		if(chargeID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Feed Commission Charge not found with name :"+chargeName);
			return;
		}
		
		if(type_ID == 2) {
			int monthlyCommissionDr_Account_ID = getProvisionPayableAcct_ID(monthlyCommissionDr_Account);
			if(monthlyCommissionDr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Monthly Commission Debit Account Not Found For Element Value : "+monthlyCommissionDr_Account);
				return;
			}
			
			int monthlyCommissionDr_Prod_ID=getServiceProd_ID(monthlyCommissionDr_Prod);
			if(monthlyCommissionDr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Monthly Commission Debit with Value : "+monthlyCommissionDr_Prod);
				return;
			}
			
			int monthlyCommissionCr_Account_ID = getProvisionPayableAcct_ID(monthlyCommissionCr_Account);
			if(monthlyCommissionCr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Monthly Commission Credit Account Not Found For Element Value : "+monthlyCommissionCr_Account);
				return;
			}
			int monthlyCommissionCr_Prod_ID=getServiceProd_ID(monthlyCommissionCr_Prod);
			if(monthlyCommissionCr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Monthly Commission Credit with Value : "+monthlyCommissionCr_Prod);
				return;
			}
			
			dr_elementvalue_id = monthlyCommissionDr_Account_ID;
			dr_Product_ID = monthlyCommissionDr_Prod_ID;
			cr_elementvalue_id = monthlyCommissionCr_Account_ID;
			cr_Product_ID = monthlyCommissionCr_Prod_ID;
		}
		else if(type_ID == 1) {
			int annualCommissionDr_Account_ID = getProvisionPayableAcct_ID(annualCommissionDr_Account);
			if(annualCommissionDr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Annual Commission Debit Account Not Found For Element Value : "+annualCommissionDr_Account);
				return;
			}
			int annualCommissionDr_Prod_ID=getServiceProd_ID(annualCommissionDr_Prod);
			if(annualCommissionDr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Annual Commission Debit with Value : "+annualCommissionDr_Prod);
				return;
			}
			int annualCommissionCr_Account_ID = getProvisionPayableAcct_ID(annualCommissionCr_Account);
			if(annualCommissionCr_Account_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Annual Commission Credit Account Not Found For Element Value : "+annualCommissionCr_Account);
				return;
			}
			int annualCommissionCr_Prod_ID=getServiceProd_ID(annualCommissionCr_Prod);
			if(annualCommissionCr_Prod_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Annual Commission Credit with Value : "+annualCommissionCr_Prod);
				return;
			}
			
			dr_elementvalue_id = annualCommissionDr_Account_ID;
			dr_Product_ID = annualCommissionDr_Prod_ID;
			cr_elementvalue_id = annualCommissionCr_Account_ID;
			cr_Product_ID = annualCommissionCr_Prod_ID;
		}
		
		if(dr_elementvalue_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Debit Account Not Found.");
			return;
		}
		if(dr_Product_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Service Product for Debit Account Not Found.");
			return;
		}
		if(cr_elementvalue_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Credit Account Not Found.");
			return;
		}
		if(cr_elementvalue_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Service Product for Credit Account Not Found.");
			return;
		}

		if(m_selectionList != null && m_selectionList.size() != 0){
			boolean isSelect = false; 
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
				{
					isSelect = true;
					
					int T_FeedCommission_ID = (Integer)commissionList.get(i);
							
					X_T_FeedComProvision fd=new X_T_FeedComProvision (Env.getCtx(),T_FeedCommission_ID,null);
					MBPartner bp= new MBPartner (Env.getCtx(),fd.getC_BPartner_ID(),null);

					int alreadyProcessedOrg_ID=getAlreadyProcessedData(T_FeedCommission_ID);
					
					if(alreadyProcessedOrg_ID <= 0) {
						FDialog.error(m_WindowNo, form, "Error", " Feed Commission Data already confirmed for BP :"+bp.getValue()+"-"+bp.getName() );
						return;
					}
					
					ArrayList orgActivityWiseSales_list = getOrgActivityWiseSales(fd.getC_BPartner_ID(),T_FeedCommission_ID);
					
					if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
						
					}
					else {
						FDialog.error(m_WindowNo, form, "Error", " Org and activity wise sales of the period not found for BP :"+bp.getValue()+"-"+bp.getName() );
						return;
					}
			        
				}
			}
		
		}
		Timestamp docDate=new Timestamp(System.currentTimeMillis());

		HashMap salaryPayableInvMap=new HashMap();
		HashMap bkashInvMap=new HashMap();
		HashMap agentBankInvMap=new HashMap();
		HashMap cashInvMap=new HashMap();
		
		
		MPeriod pd=new MPeriod(Env.getCtx(),C_Period_ID,null);
		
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
				boolean isBtachCreated=false;
				MJournalBatch batch=null;
				boolean isJournalCreated = false;
				MJournal journal=null;
				int jline=10;
				//HashMap orgTotalMap=new HashMap();
				
				String desc_type="";
				if(type_ID == 1) {
					type_name="Accrual annual commission feed";
				}
				if(type_ID == 2) {
					type_name="Accrual monthly commission feed";
				}

				
				for (int i = 0; i < m_selectionList.size() && isCommit; i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)) && isCommit)
					{				
						int T_FeedCommission_ID = (Integer)commissionList.get(i);
						
						X_T_FeedComProvision fd=new X_T_FeedComProvision (Env.getCtx(),T_FeedCommission_ID,null);
						MBPartner bp= new MBPartner (Env.getCtx(),fd.getC_BPartner_ID(),null);
						MPeriod prd = new MPeriod (Env.getCtx(),fd.getC_Period_ID(),null);

						ArrayList orgActivityWiseSales_list = getOrgActivityWiseSales(fd.getC_BPartner_ID(),T_FeedCommission_ID);
						
						if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
							for (int j = 0; j < orgActivityWiseSales_list.size() && isCommit; j++) {
								int T_FeedCommissionLine_ID = (Integer)orgActivityWiseSales_list.get(j);
								X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(),T_FeedCommissionLine_ID, get_TrxName());
								
								//==============Create GL Journal For Provision======
								if(!isBtachCreated && isCommit) {
									batch=new MJournalBatch(Env.getCtx(), 0, get_TrxName());
									batch.setAD_Org_ID(cml.getAD_OrgTrx_ID());
									batch.setC_Period_ID(fd.getC_Period_ID());
									batch.setDateAcct(prd.getEndDate());
									batch.setDateDoc(docDate);
									batch.setDescription(desc_type+" for the month of "+prd.getName()+" for "+fd.getcommisionType());
									
									batch.setPostingType("A"); //Actual
									batch.setDocStatus("DR");
									batch.setDocAction("CO");
									batch.setGL_Category_ID(1000000); //standard
									batch.setC_Currency_ID(322); //BDT
									batch.setC_DocType_ID(1000001); //GL Journal Batch
									if(!batch.save()) {
										isCommit=false;
										info=info+" Journal Batch Not Saved.";
									}
									else {
										isBtachCreated=true;
										global_Info=global_Info+" "+type_name+" Commission Provision Journal Batch : "+batch.getDocumentNo();
									}
									//int batch_id=batch.get_ID();
								}
								
								if(!isJournalCreated && isBtachCreated && isCommit && batch != null && batch.getGL_JournalBatch_ID() > 0 ) {
									journal=new MJournal(Env.getCtx(), 0, get_TrxName());
									journal.setGL_JournalBatch_ID(batch.getGL_JournalBatch_ID());
									journal.setAD_Org_ID(cml.getAD_OrgTrx_ID()); //parentOrg_ID
									journal.setC_Period_ID(prd.getC_Period_ID());
									journal.setDateAcct(prd.getEndDate());
									journal.setDateDoc(docDate);
									journal.setDescription(desc_type+" for the month of "+prd.getName()+" for "+fd.getcommisionType());
									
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
										info=info+" Journal Not Saved.";
									}		
									else {
										isJournalCreated=true;
									}
								}
								
								if(isJournalCreated && isCommit && journal != null && journal.getGL_Journal_ID() > 0 
										&& cml.getCommissionAmt().compareTo(Env.ZERO) != 0) {
									
									//String key=cml.getAD_OrgTrx_ID()+"-"+cml.getC_Activity_ID();
									
									//====Debit entry
									MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
									journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
									journalLine.setAD_Org_ID(cml.getAD_OrgTrx_ID());
									journalLine.setDateAcct(prd.getEndDate());
									journalLine.setDescription(desc_type+" for the month of "+prd.getName()+" for "+fd.getcommisionType());
									journalLine.setC_Currency_ID(322); //BDT
									journalLine.setC_ConversionType_ID(114);
									journalLine.setAccount_ID(dr_elementvalue_id);
									journalLine.setLine(jline);
									journalLine.setM_Product_ID(dr_Product_ID);
									journalLine.setC_Activity_ID(cml.getC_Activity_ID());
									journalLine.setC_BPartner_ID(fd.getC_BPartner_ID());
									
									if(cml.getCommissionAmt().compareTo(Env.ZERO) > 0)
									{
										journalLine.setAmtAcctDr(cml.getCommissionAmt());
										journalLine.setAmtSourceDr(cml.getCommissionAmt());
									}
									else if(cml.getCommissionAmt().compareTo(Env.ZERO) < 0)
									{
										journalLine.setAmtAcctCr(cml.getCommissionAmt().abs());
										journalLine.setAmtSourceCr(cml.getCommissionAmt().abs());
									}

									if(!journalLine.save()) {
										isCommit=false;
										info=info+" Journal Line Not Saved.";
										
										/*if(orgTotalMap.containsKey(key)) {
											BigDecimal amt=(BigDecimal)orgTotalMap.get(key);;
											BigDecimal total_amt=amt.add(cml.getCommissionAmt());
											orgTotalMap.put(key,total_amt);
										}
										else {
											orgTotalMap.put(key,cml.getCommissionAmt());
										}*/
									}		
									else {
										jline=jline+10;
									}	
									
									//====Credit entry
									
									MJournalLine journalLine1=new MJournalLine(Env.getCtx(), 0, get_TrxName());
									journalLine1.setGL_Journal_ID(journal.getGL_Journal_ID());
									journalLine1.setAD_Org_ID(cml.getAD_OrgTrx_ID());
									journalLine1.setDateAcct(prd.getEndDate());
									journalLine1.setDescription(desc_type+" for the month of "+prd.getName()+" for "+fd.getcommisionType());
									journalLine1.setC_Currency_ID(322); //BDT
									journalLine1.setC_ConversionType_ID(114);
									journalLine1.setAccount_ID(cr_elementvalue_id);
									journalLine1.setLine(jline);
									journalLine1.setM_Product_ID(cr_Product_ID);
									journalLine1.setC_Activity_ID(cml.getC_Activity_ID());
									journalLine1.setC_BPartner_ID(fd.getC_BPartner_ID());
									
									if(cml.getCommissionAmt().compareTo(Env.ZERO) > 0)
									{
										journalLine1.setAmtAcctCr(cml.getCommissionAmt());
										journalLine1.setAmtSourceCr(cml.getCommissionAmt());
									}
									else if(cml.getCommissionAmt().compareTo(Env.ZERO) < 0)
									{
										journalLine1.setAmtAcctDr(cml.getCommissionAmt().abs());
										journalLine1.setAmtSourceDr(cml.getCommissionAmt().abs());
									}

									
									if(!journalLine1.save()) {
										isCommit=false;
										info=info+" Journal Line Not Saved.";
										
									}		
									else {
										jline=jline+10;
									}
									
								}											
							}
						}

						//=====================Update Payroll Posting Data
						
						if( isCommit != false)
						{
							String sql=" Update T_FeedComProvision set isProvisioned='Y',provisionDate=now()\n" + 
									"\n" + 
									"Where T_FeedComProvision_ID = "+T_FeedCommission_ID
									+" and coalesce(isProvisioned,'N')='N' and coalesce(isProcessed,'N')='N' "
								;
							
							int a=DB.executeUpdate(sql,get_TrxName());
							
							if(a<=0){
								isCommit=false;
								info=info+" <br> T_FeedComProvision not updated. T_FeedComProvision_ID "+T_FeedCommission_ID;
							}
						}
						
						//==========End
						
					}
				}
				
				/*Iterator iterator = orgTotalMap.keySet().iterator(); 
				while( iterator. hasNext() )
				{
					String key =(String)iterator.next();
					
					int org_ID=Integer.parseInt((key.split("-"))[0]);
					int activity_ID=Integer.parseInt((key.split("-"))[1]);
					BigDecimal amount=(BigDecimal)orgTotalMap.get(key);

					MJournalLine journalLine=new MJournalLine(Env.getCtx(), 0, get_TrxName());
					journalLine.setGL_Journal_ID(journal.getGL_Journal_ID());
					journalLine.setAD_Org_ID(org_ID);
					journalLine.setDateAcct(prd.getEndDate());
					journalLine.setDescription(type_name+" Commission provision of for the period: "+prd.getName());
					journalLine.setC_Currency_ID(322); //BDT
					journalLine.setC_ConversionType_ID(114);
					journalLine.setAccount_ID(cr_elementvalue_id);
					journalLine.setLine(jline);
					journalLine.setM_Product_ID(cr_Product_ID);
					journalLine.setC_Activity_ID(activity_ID);
					//journalLine.setC_BPartner_ID(fd.getC_BPartner_ID());
					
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
						isCommit=false;
						info=info+" Journal Line Not Saved.";
						
					}		
					else {
						jline=jline+10;
					}									
				}*/
				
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
				//===================
				//=========End
			}
			
			//=========End
	      	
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
				,BigDecimal invAmt,int activity_ID)
	{		
		boolean isInvCommit=true;
		int inv_ID=0;
		
		MOrg org= new MOrg(Env.getCtx(),org_ID,get_TrxName());
		
		MInvoice inv=new MInvoice(Env.getCtx(), 0, get_TrxName());
		inv.setAD_Org_ID(org_ID);
		inv.setIsSOTrx(true);
		inv.setC_BPartner_ID(bp_ID); 
		inv.setDateAcct(docDate);
		inv.setDateInvoiced(docDate);
		inv.setDescription("Monthly Commission for the period: "+periodName);
		inv.setDocStatus("DR");
		inv.setDocAction("CO");
		inv.setC_Currency_ID(322); //BDT
		inv.setC_DocType_ID(1000004); //AR Credit Memo
		inv.setC_DocTypeTarget_ID(1000004);//AR Credit Memo
		inv.setC_Activity_ID(activity_ID);
		if(!inv.save()) {
			isInvCommit=false;
			info=info+" Monthly Commission Invoice Not Saved. Org : "+org.getName();
		}
		else {
			
			MInvoiceLineExt invl=new MInvoiceLineExt(Env.getCtx(), 0, get_TrxName());
			invl.setC_Invoice_ID(inv.getC_Invoice_ID());
			invl.setAD_Org_ID(org_ID);
			invl.setC_Charge_ID(charge_ID);
			invl.setQtyInvoiced(Env.ONE);
			invl.setQtyEntered(Env.ONE);
			invl.setPriceEntered(invAmt);
			invl.setPriceActual(invAmt);
			invl.setPriceList(invAmt);
			invl.setLineNetAmt(invAmt);
			invl.setC_Activity_ID(activity_ID);
			invl.setDescription("Monthly Commission for the period: "+periodName);
			invl.setTDSexempted(true);
			invl.setVDSexempted(true);
			invl.setLine(10);

			if(!invl.save()) {
				isInvCommit=false;
				info=info+"Monthly Commission Invoice Line Not Saved. Org : "+org.getName();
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
					info=info+" Invoice Not Updated. Org : "+org.getName();
				}
			}
			else {
				isInvCommit=false;
				info=info+" Invoice Not Completed. Org : "+org.getName()+" "+inv.getProcessMsg();
			}
		}
		
		if(isInvCommit)
			inv_ID=inv.getC_Invoice_ID();
		
		return inv_ID;
	}
	
	
	
	private int getAlreadyProcessedData(int T_FeedComProvision_ID)
	{
		int org_id=0;		
		String sql=" select distinct T_FeedComProvision_ID from T_FeedComProvision "
				+ " where  "
				+ " coalesce(isProvisioned,'N')='N'"
				+ "  and T_FeedComProvision_ID = "+T_FeedComProvision_ID;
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
	
	private int getCharge_ID(String value)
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
				
				Button detailBtn=(Button)btnList.get(i);
				detailBtn.setEnabled(allSelectField.isChecked());
			}
		}
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				Button btn=(Button)btnList.get(i);
				btn.setEnabled(isSelectionSelected(source));;
			}
			
		}
	}
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList deleteList = new ArrayList();
	ArrayList btnList= new ArrayList();

	private void addOrderLine (int sl,int T_FeedCommission_ID)
	{
		productColRow =productRows.newRow();
		
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		X_T_FeedComProvision fd=new X_T_FeedComProvision (Env.getCtx(),T_FeedCommission_ID,null);
		MBPartner bp= new MBPartner (Env.getCtx(),fd.getC_BPartner_ID(),null);
		
		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		productColRow.appendCellChild(new Label(bp.getValue()+"-"+bp.getName()),5);
		productColRow.appendCellChild(new Label(""+fd.getCurrentQty().setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+fd.getSalesVolume().setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+fd.getcommisionType()),2);
		productColRow.appendCellChild(new Label(""+fd.getcomPercent().setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		productColRow.appendCellChild(new Label(""+fd.getCommissionAmt().setScale(2, BigDecimal.ROUND_HALF_UP)),2);
		
		Button detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("Press this button to see detail.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		//detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:98%;font-size:12px;font-weight:bold;color:#380000");	
		detailBtn.setEnabled(false);
		productColRow.appendCellChild(detailBtn,2);
		btnList.add(detailBtn);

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
