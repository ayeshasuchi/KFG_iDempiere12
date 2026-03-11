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
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;

import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;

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

public class WMonthlyFeedCommissionPayment extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WMonthlyFeedCommissionPayment.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();
	//private WEditor pPeriodField;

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
	
	private Label trxDateLabel = new Label("Date");
	private WDateEditor trxDateField = new WDateEditor();
	
	//===commission rename to Discount @03Dec2023@
	//String chargeName="Distributors Commission Feed-General";
	String chargeName="Trade Discount Feed-General";
	String monthlyCommissionDr_Prod="s1438"; //
	String monthlyCommissionCr_Prod="s1666"; //
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	int C_Activity_ID=0;
	
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();
	int C_BPGroup_ID=0;
	
	private Label bpartnerLabel = new Label("Business Partner");
	private Listbox bpartnerField = new Listbox();
	int C_BPartner_ID=0;

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WMonthlyFeedCommissionPayment() {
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
				//pPeriodField.setValue(value);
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
				false, "C_Period_ID in (Select distinct C_Period_ID from T_FeedComProvision where coalesce(isProcessed,'N')='N' and commisionType='MonthlySalesVolume' )" );
				//get (Env.getCtx(), m_WindowNo, 0, 1000251, DisplayType.TableDir);
		//pPeriodField = new WTableDirEditor ("C_Period_ID", false, false, true, hrPeriodL);
		//pPeriodField.addValueChangeListener(this);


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
		

				
		row1.appendCellChild(periodLabel);
		//row1.appendCellChild(periodField,3);
		periodField.setWidth("98%");
		periodField.addActionListener(this);
		
		KeyNamePair[] payrollPeriodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setName("selectionLocator");
		
		for (int i = 0; i < payrollPeriodKeyNamePair.length; i++)
		{
			periodField.appendItem(payrollPeriodKeyNamePair[i].getName(), payrollPeriodKeyNamePair[i]);
		}
		
		row1.appendCellChild(periodField,1);	
		
		row1.appendCellChild(trxDateLabel);
		row1.appendCellChild(trxDateField.getComponent(),2);	
		Timestamp docDate=new Timestamp(System.currentTimeMillis());
		trxDateField.setValue(docDate);
		
		row1.appendChild(activityLabel);

		activityField.setRows(1);
		activityField.setMold("select");
		KeyNamePair[] activityFieldKeyNamePair = getActivity();
		
		for (int i = 0; i < activityFieldKeyNamePair.length; i++)
		{
			activityField.appendItem(activityFieldKeyNamePair[i].getName(), activityFieldKeyNamePair[i]);
		}
		
		activityField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(activityField,2);
		activityField.setStyle("width:98%");
		
		//row1 = rows.newRow();
		//row1.setStyle("border-width:0.1px;background-color : #F0F8FF");

		row1.appendChild(bpgLabel);

		bpgField.setRows(1);
		bpgField.setMold("select");
		KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();
		
		for (int i = 0; i < bpgFieldKeyNamePair.length; i++)
		{
			bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
		}
		
		bpgField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(bpgField,3);
		bpgField.setStyle("width:98%");
		
		row1.appendCellChild(bpartnerLabel,2);
		bpartnerField.setRows(1);
		bpartnerField.setMold("select");
		KeyNamePair[] bpartnerFieldKeyNamePair = getBPartner();
		
		for (int i = 0; i < bpartnerFieldKeyNamePair.length; i++)
		{
			bpartnerField.appendItem(bpartnerFieldKeyNamePair[i].getName(), bpartnerFieldKeyNamePair[i]);
		}
		
		bpartnerField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(bpartnerField,3);
		bpartnerField.setStyle("width:98%");
		
		//row1.appendCellChild(orgLabel,1);
		//row1.appendCellChild(orgField.getComponent(),3);		
	}
	
	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Period_ID,name from C_Period"
				+ " where isActive='Y' " 
				+ " and ad_client_id="+AD_Client_ID
				+ " and C_Period_ID in (Select distinct C_Period_ID from T_FeedComProvision "
				+ "where coalesce(isProcessed,'N')='N' and coalesce(isProvisioned,'N')='Y' and commisionType='MonthlySalesVolume' )" 

				+" order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private KeyNamePair[] getActivity()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Activity_ID,name from C_Activity"
				+ " where isActive='Y' and C_Activity_ID in (1000004,1000010,1000035,1000065) " 
				+ " and ad_client_id="+AD_Client_ID+" order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBPGroup()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_BP_Group_ID,name from C_BP_Group "
				+ " where isActive='Y' and lower(name) like '%agent%'  " 
				+ " and ad_client_id="+AD_Client_ID
				+ " and C_BP_Group_ID in ( Select distinct bp.C_BP_Group_ID\n" + 
				"\n" + 
				" FROM 	T_FeedComProvision p     \n" + 
				"	Join C_BPartner bp on (p.C_BPartner_ID = bp.C_BPartner_ID) \n" + 
				"\n" + 
				"WHERE 	C_Period_ID = "+C_Period_ID+" and\n" + 
				"	coalesce(isProvisioned,'N')='Y' and coalesce(isProcessed,'N')='N' \n" + 
				"	and commisionType='MonthlySalesVolume')"
				+" order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getBPartner()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_BPartner_ID,value||'-'||name as bpname "
				+ " from C_BPartner "
				+ " where isActive='Y' and C_BP_Group_ID =  "+C_BPGroup_ID 
				+ " and ad_client_id="+AD_Client_ID
				+ " and C_BPartner_ID in ( Select distinct p.C_BPartner_ID\n" + 
				"\n" + 
				" FROM 	T_FeedComProvision p     \n" + 
				"\n" + 
				"WHERE 	C_Period_ID = "+C_Period_ID+" and\n" + 
				"	coalesce(isProvisioned,'N')='Y' and coalesce(isProcessed,'N')='N' \n" + 
				"	and commisionType='MonthlySalesVolume')"
				+" order by bpname ";

		return DB.getKeyNamePairs(sql,true);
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
	
	private ArrayList getMonthlyCommissionList() 
	{
		
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String extCond="";
		
		if(C_Activity_ID > 0) {
			extCond=extCond+" and coalesce(pl.isPaid,'N')='N' and pl.C_Activity_ID = "+C_Activity_ID;
		}
		
		if(C_BPGroup_ID > 0) {
			extCond=extCond+" and bp.C_BP_Group_ID = "+C_BPGroup_ID;
		}
		
		if(C_BPartner_ID > 0) {
			extCond=extCond+" and bp.C_BPartner_ID = "+C_BPartner_ID;
		}
		

		sql = " Select distinct p.T_FeedComProvision_ID \n" + 
				"\n" + 
				"FROM T_FeedComProvision p     \n" + 
				" 	Join T_FeedComProvisionLine pl on (p.T_FeedComProvision_ID = pl.T_FeedComProvision_ID)\n" + 
				" 	Join C_BPartner bp on (p.C_BPartner_ID = bp.C_BPartner_ID)\n" + 

				"\n" + 
				"WHERE 	C_Period_ID = "+C_Period_ID
				+" and coalesce(isProvisioned,'N')='Y' and coalesce(isProcessed,'N')='N' "
				+ " and commisionType='MonthlySalesVolume' "
				+ " and  coalesce(pl.CommissionAmt,0) > 0 \n" //===Added by Shusmita on 2025-07-17
				+extCond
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
				+ " where coalesce(isPaid,'N')='N' and T_FeedComProvision_ID = "+T_FeedComProvision_ID
				+ " and coalesce(CommissionAmt,0) > 0 "; //===Added by Shusmita on 2025-07-17
		
		if(C_Activity_ID > 0)
			sql=sql+" and C_Activity_ID = "+C_Activity_ID;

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
	ArrayList btnList= new ArrayList();
	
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
			
			C_BPGroup_ID=0;
			bpgField.removeAllItems();
			KeyNamePair[] bpgFieldKeyNamePair = getBPGroup();
			
			for (int i = 0; i < bpgFieldKeyNamePair.length; i++)
			{
				bpgField.appendItem(bpgFieldKeyNamePair[i].getName(), bpgFieldKeyNamePair[i]);
			}
			
			C_BPartner_ID=0;
			bpartnerField.removeAllItems();
			KeyNamePair[] bpartnerFieldKeyNamePair = getBPartner();
			
			for (int i = 0; i < bpartnerFieldKeyNamePair.length; i++)
			{
				bpartnerField.appendItem(bpartnerFieldKeyNamePair[i].getName(), bpartnerFieldKeyNamePair[i]);
			}
			
			addOrder();
			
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
			
			
			addOrder();
							
		}
		else if (source == bpgField){

			ListItem listItemactivity = bpgField.getSelectedItem();
			Object activityFieldvalue =null;
			KeyNamePair activityFieldvalueKeyNamePair = null;
			C_BPGroup_ID=0;

			if (listItemactivity != null)
			{
				activityFieldvalueKeyNamePair = (KeyNamePair)listItemactivity.getValue();
				activityFieldvalue= activityFieldvalueKeyNamePair.getKey();
				C_BPGroup_ID=Integer.valueOf( activityFieldvalue+"").intValue();
			}
			
			C_BPartner_ID=0;
			bpartnerField.removeAllItems();
			KeyNamePair[] bpartnerFieldKeyNamePair = getBPartner();
			
			for (int i = 0; i < bpartnerFieldKeyNamePair.length; i++)
			{
				bpartnerField.appendItem(bpartnerFieldKeyNamePair[i].getName(), bpartnerFieldKeyNamePair[i]);
			}
			
			addOrder();
							
		}
		else if (source == bpartnerField){

			ListItem listItemactivity = bpartnerField.getSelectedItem();
			Object activityFieldvalue =null;
			KeyNamePair activityFieldvalueKeyNamePair = null;
			C_BPartner_ID=0;

			if (listItemactivity != null)
			{
				activityFieldvalueKeyNamePair = (KeyNamePair)listItemactivity.getValue();
				activityFieldvalue= activityFieldvalueKeyNamePair.getKey();
				C_BPartner_ID=Integer.valueOf( activityFieldvalue+"").intValue();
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
											
						WCommissionDetail ss= new WCommissionDetail(m_WindowNo,T_FeedCommission_ID,C_Activity_ID);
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
		
		Timestamp docDate=null; //new Timestamp(System.currentTimeMillis());
		if(trxDateField.getValue() != null) {
			docDate=(Timestamp)trxDateField.getValue();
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
		}
		else {
			FDialog.error(m_WindowNo, form, "Error", " Please enter date.");
			return;
		}
		/*int chargeID=getCharge_ID(chargeName);
		if(chargeID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Feed Commission Charge not found with name :"+chargeName);
			return;
		}*/
		
		int monthlyCommissionCr_Prod_ID=getServiceProd_ID(monthlyCommissionCr_Prod);
		if(monthlyCommissionCr_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Monthly Commission with Value : "+monthlyCommissionDr_Prod);
			return;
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
		
		int monthlyCommissionCr_Prod_ID=getServiceProd_ID(monthlyCommissionCr_Prod);
		if(monthlyCommissionCr_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Service Product Not Found For Monthly Commission with Value : "+monthlyCommissionDr_Prod);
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
										
					if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
						for (int j = 0; j < orgActivityWiseSales_list.size() && isCommit; j++) {
							int T_FeedCommissionLine_ID = (Integer)orgActivityWiseSales_list.get(j);
							X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(),T_FeedCommissionLine_ID, get_TrxName());

							int alreadyProcessedLine_ID=getAlreadyProcessedLine(T_FeedCommissionLine_ID);
							MActivity activity= new MActivity(Env.getCtx(),cml.getC_Activity_ID(),null);
														
							if(alreadyProcessedOrg_ID <= 0) {
								FDialog.error(m_WindowNo, form, "Error", " Feed Commission Data For Activity "+activity.getName()+" already confirmed for BP :"+bp.getValue()+"-"+bp.getName() );
								return;
							}
						}
					}
			        
				}
			}
		
		}
		//Timestamp docDate=new Timestamp(System.currentTimeMillis());
		Timestamp docDate=null; //new Timestamp(System.currentTimeMillis());
		if(trxDateField.getValue() != null) {
			docDate=(Timestamp)trxDateField.getValue();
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
		}
		else {
			FDialog.error(m_WindowNo, form, "Error", " Please enter date.");
			return;
		}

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
				for (int i = 0; i < m_selectionList.size() && isCommit; i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)) && isCommit)
					{				
						int T_FeedCommission_ID = (Integer)commissionList.get(i);
						
						X_T_FeedComProvision fd=new X_T_FeedComProvision (Env.getCtx(),T_FeedCommission_ID,null);
						MBPartner bp= new MBPartner (Env.getCtx(),fd.getC_BPartner_ID(),null);

						ArrayList orgActivityWiseSales_list = getOrgActivityWiseSales(fd.getC_BPartner_ID(),T_FeedCommission_ID);
						
						if(orgActivityWiseSales_list != null && orgActivityWiseSales_list.size() > 0) {
							for (int j = 0; j < orgActivityWiseSales_list.size() && isCommit; j++) {
								int T_FeedCommissionLine_ID = (Integer)orgActivityWiseSales_list.get(j);
								X_T_FeedComProvisionLine cml=new X_T_FeedComProvisionLine(Env.getCtx(),T_FeedCommissionLine_ID, get_TrxName());
								
								int inv_ID=createInvoice(cml.getAD_OrgTrx_ID(), fd.getC_BPartner_ID(), docDate, pd.getName()
											, monthlyCommissionCr_Prod_ID, cml.getCommissionAmt(),cml.getC_Activity_ID());
								
								if(inv_ID<=0){
									isCommit=false;
									info=info+" <br> Invoice not created. T_FeedCommissionLine_ID "+T_FeedCommissionLine_ID;
								}
								else {
									global_Info=global_Info+","+inv_ID;
									cml.setC_Invoice_ID(inv_ID);
									cml.setIsPaid(true);
									if(!cml.save()) {
										isCommit=false;
										info=info+" <br> Feed Commission Line not updated. T_FeedCommissionLine_ID "+T_FeedCommissionLine_ID;
									}
								}
							
							}

						}
						
						//=====================Update Payroll Posting Data
						
						if( isCommit != false)
						{
							if(getAllDataProcessed(T_FeedCommission_ID) <= 0) {
								String sql=" Update T_FeedComProvision set isProcessed='Y',dateprocessed=now()\n" + 
										"\n" + 
										"Where T_FeedComProvision_ID = "+T_FeedCommission_ID+" and coalesce(isProcessed,'N')='N' "
												+ ""
									;
								
								int a=DB.executeUpdate(sql,get_TrxName());
								
								if(a<=0){
									isCommit=false;
									info=info+" <br> T_FeedComProvision not updated. T_FeedComProvision_ID "+T_FeedCommission_ID;
								}
							}
						}
						
						//==========End					
					}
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
	
	private int createInvoice(int org_ID,int bp_ID,Timestamp docDate,String periodName,int prod_ID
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
			invl.setM_Product_ID(prod_ID);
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
	
	
	private int getAlreadyProcessedData(int T_FeedComProvision_ID)
	{
		int org_id=0;		
		String sql=" select distinct T_FeedComProvision_ID from T_FeedComProvision "
				+ " where  "
				+ " coalesce(isProcessed,'N')='N'"
				//+ " and commisionType='MonthlySalesVolume'"
				//+ "  and hr_period_id="+C_Period_ID+"\n  "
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
	
	private int getAlreadyProcessedLine(int T_FeedComProvisionLine_ID)
	{
		int org_id=0;		
		String sql=" select distinct T_FeedComProvisionLine_ID from T_FeedComProvisionLine "
				+ " where  "
				+ " coalesce(isPaid,'N')='N'"
				+ "  and T_FeedComProvisionLine_ID = "+T_FeedComProvisionLine_ID;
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
	private int getAllDataProcessed(int T_FeedComProvision_ID)
	{
		int feedComProvision_ID=0;		
		String sql=" select distinct T_FeedComProvision_ID from T_FeedComProvisionLine "
				+ " where  "
				+ "  coalesce(isPaid,'N')='N'"
				+ "  and T_FeedComProvision_ID = "+T_FeedComProvision_ID;
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql,get_TrxName());
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{	
				feedComProvision_ID=rs.getInt(1);				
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
		return feedComProvision_ID; 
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