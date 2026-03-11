package org.sysnova.webui.apps.form;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;
import java.util.Vector;
import java.util.Map.Entry;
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
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MCharge;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;

import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;

import org.compiere.model.MPeriod;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.X_T_CommWithholdingPayment;
import org.sysnova.model.X_T_FeedComProvision;
import org.sysnova.model.X_T_FeedComProvisionLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WCommWithholdingPayment extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCommWithholdingPayment.class);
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
	
	private Label trxDateLabel2 = new Label("Date To");
	private WDateEditor trxDateField2 = new WDateEditor();
	
	
	//===commission rename to Discount @03Dec2023@
	//String chargeName="Distributors Commission Feed-General";
	String chargeName="Trade Discount Feed-General";
	String monthlyCommissionDr_Prod="s1438"; //
	String monthlyCommissionCr_Prod="s1438"; //
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	int C_Activity_ID=0;
	
	private Label bpgLabel = new Label("BP Group");
	private Listbox bpgField = new Listbox();
	int C_BPGroup_ID=0;
	
	private Label bpartnerLabel = new Label("Business Partner");
	private Listbox bpartnerField = new Listbox();
	int C_BPartner_ID=0;
	
	Timestamp dateFrom = null;
	Timestamp dateTo = null;
	
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WCommWithholdingPayment() {
		// TODO Auto-generated method stub
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createMainPanel();
			createSelectionPanel();
			
			//addOrder();
			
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
		Object source = e.getSource();
		
		
		if(source == trxDateField) {
			if(value != null)
				dateFrom = (Timestamp) trxDateField.getValue();
			addOrder();
		}
		else if(source == trxDateField2) {
			if(value != null)
				dateTo = (Timestamp) trxDateField2.getValue();
			addOrder();
		}		
		else if (name.equals("AD_Org_ID")){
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
		

		
		row1.appendCellChild(trxDateLabel,1);
		row1.appendCellChild(trxDateField.getComponent(),2);	
		Timestamp docDate=new Timestamp(System.currentTimeMillis());
		trxDateField.setValue(docDate);
		trxDateField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(trxDateField.getComponent(), "100%");
		dateFrom = (Timestamp) trxDateField.getValue();
		
		//row1.appendCellChild(trxDateLabel2,1);
		//row1.appendCellChild(trxDateField2.getComponent(),2);	
		trxDateField2.setValue(docDate);
		trxDateField2.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(trxDateField2.getComponent(), "100%");
		dateTo = (Timestamp) trxDateField2.getValue();
			
		row1.appendCellChild(bpgLabel,1);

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
		
		row1.appendCellChild(activityLabel,1);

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
		
		
		row1.appendCellChild(periodLabel);
		row1.appendCellChild(periodField,2);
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
		
		
		//row1 = rows.newRow();
		//row1.setStyle("border-width:0.1px;background-color : #F0F8FF");

		
		
		//row1.appendCellChild(orgLabel,1);
		//row1.appendCellChild(orgField.getComponent(),3);		
	}
	
	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select cp.C_Period_ID,cp.name "
				+ " from C_Period cp "
				+ " join C_Year cy on(cy.c_year_ID = cp.c_year_ID )  "
				+ " where cp.isActive='Y' and cy.fiscalyear::int >= 2022 " 
				+ " and cp.ad_client_id="+AD_Client_ID
				+" order by cp.c_year_ID,cp.periodno ";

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
		
		bpOrgChargeActWiseData.clear();
		bpOrgChargeActWiseData_invoicelist.clear();
		
		Caption c1=new Caption("Select");
		grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);
				
		Caption title2 = new Caption("Withholding Details");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:60%;width:100%;");// overflow:auto"); position:absolute;
		form.appendChild(grptotalPanel);
		
		grptotalSumPanel.setStyle("height:25%; width:80%;  position:absolute;overflow:auto");
		form.appendChild(grptotalSumPanel);
				
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
	}
	
	private ArrayList getMonthlyCommissionList() 
	{
		int clientID=Env.getAD_Client_ID(Env.getCtx());
		ArrayList confirmOrglist=new ArrayList(); 
		String sql = " ";
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		//String extCond=" where c_charge_id > 0 ";
			
		String BPGfilter ="";
		if(C_BPGroup_ID > 0) {
			BPGfilter=BPGfilter+" and cb.C_BP_Group_ID = "+C_BPGroup_ID+" ";
		}
		
		if(C_BPartner_ID > 0) {
			BPGfilter=BPGfilter+" and  cb.C_BPartner_ID = "+C_BPartner_ID;
		}
		
		String activityFilter ="";
		if(C_Activity_ID > 0) {
			activityFilter=activityFilter+" and ci.c_activity_id = "+C_Activity_ID+" ";
		}
		
		
		/*
		dateFrom = (Timestamp) trxDateField.getValue();
		dateFrom= Util.removeTime(dateFrom);
		
		dateTo = (Timestamp) trxDateField2.getValue();
		dateTo= Util.removeTime(dateTo);
		*/
		
		MPeriod pr = new MPeriod(Env.getCtx(), C_Period_ID, null);
		dateFrom = pr.getStartDate();
		dateFrom= Util.removeTime(dateFrom);
		
		dateTo = pr.getEndDate();
		dateTo= Util.removeTime(dateTo);
		
		
		sql = ""+ "	 select  "
				+ "		split_part(salesofficedata,'_',3) salesoffice_id, '' , split_part(salesofficedata,'_',1) territory_id"
				+ ",split_part(salesofficedata,'_',2) territory,commData.c_bpartner_id,customer,''	 "
				+ "		,c_charge_id,chargename,c_activity_id,ActivityName "
				+ "		,coalesce((cashcomm),0)   cashcomm "
				+ " , 	coalesce(0,0) as adjustedAmt "
					+ ",invOrg_ID ,documentno , orgName ,c_invoice_id "
				+ " from  "
				+ "( "
				+ "	 select  "
				+ "			c_bpartner_id,bpcode,c_charge_id,chargename,c_activity_id,ActivityName "
				+ "			,coalesce(sum(cashcomm),0)   cashcomm,invOrg_ID ,c_invoice_id,documentno,orgName  "
				+ "    , customer"
				+ ", ("
				+ " Select  distinct "
				+ "     tc.territory_ID||'_'||tr.name||'_'|| (Select so.salesOffice_ID from T_SalesOfficeAssign so  where tc.territory_id = so.territory_ID and isActive='Y'  "
				+ "     order by created fetch first row only)||'_'|| 'salesoffice'     "
				+ "from     t_customerassignment tc "
				+ "     join C_BPartner cb on(cb.C_BPartner_ID = tc.C_BPartner_ID) "
				+ "     join C_SalesRegion tr on (tc.territory_ID=tr.C_SalesRegion_ID)       "
				+ "WHERE     tc.AD_Client_ID=  "+clientID+BPGfilter+" and cb.C_BPartner_ID = invoiceData.C_BPartner_ID "
				+ "    and (tc.datefinish is null or tc.datefinish >= (select now()) )  "
				+ "    and tc.datestart=(Select max(cs.datestart) from T_CustomerAssignment cs where cs.C_BPartner_ID=tc.C_BPartner_ID and cs.datestart <= now())  "
				+ "    and tc.datestart <= now() "				
				+ "fetch first row only ) salesofficedata "
				+ "		from  "
				+ "		( "
				+ "			select  "
				+ "				ci.c_bpartner_id,cb.value bpCode, coalesce(ci2.c_charge_id,0) c_charge_id, coalesce (cc.name,'') chargeName "
				+ "				, abs(ci2.linenetamt) cashComm "
				+ "				, ci2.c_activity_id lnActivity ,ci.c_activity_id  "
				+ "				, ci.c_invoice_id  "
				+ "				,ca.name ActivityName, ci.AD_org_ID as invOrg_ID ,ci.documentno ,org.name orgName"
				+ " , cb.value||'_'||cb.name customer "
				+ "			from  "
				+ "				c_invoice ci  "
				+ "				join c_invoiceline ci2 on (ci2.c_invoice_id = ci.c_invoice_id) "
				+ "				join c_bpartner cb on (cb.c_bpartner_id = ci.c_bpartner_id)  "
				+ "				join c_charge cc on(cc.c_charge_id = ci2.c_charge_id) "
				+ "				join c_activity ca on (ca.c_activity_id = ci.c_activity_id) "
				+ "				join ad_org org on (org.ad_org_ID = ci.ad_org_ID) "
				+ "			where  "
				+ "				ci.issotrx ='Y'  and ci.isactive ='Y' and ci2.isactive ='Y' and ci.docstatus in ('CO','CL') "
				+ " 					and ci.c_doctype_id  != 1000004 "
				+ " 					and ci2.line >= 9000000 "
				+ "  "+BPGfilter+activityFilter
				+ "				and ci.dateinvoiced between '"+dateFrom+"' and '"+dateTo+"'  "
				//+ "				and ci.dateinvoiced::date <= '"+dateFrom+"'::date  "
				+ "				and cc.c_charge_id  in  "
				+ "					( select distinct coalesce(md.helduppayablecharge_id,0) from m_discountschema md where md.helduppayablecharge_id > 0) "
				+ "		) invoiceData "
				+ "		group by c_bpartner_id,bpcode,c_charge_id,chargename,c_activity_id,ActivityName "
				+ "			,invOrg_ID ,c_invoice_id,documentno,orgName ,customer "
				+ ") commData  "
				//+ ") commData on ( commData.c_bpartner_id = partnertermsdata.c_bpartner_id ) "
				//+ extCond
				+ " where  coalesce( (cashcomm),0) > 0"
				+ " and not exists  "
					+ "	(select 1 from T_CommWithholdingPayment tcp  "
					+ "	where  "
					+ "		tcp.c_invoice_id = commData.c_invoice_id and  tcp.c_activity_id = commData.c_activity_id	   "
					+ "		and tcp.c_bpartner_id = commData.c_bpartner_id and  tcp.c_charge_id = commData.c_charge_id	   "
					+ "		and tcp.AD_Org_ID = commData.invOrg_ID   "
					+ "  ) "
				+ "order by  "
				+ "	customer,ActivityName, orgName, documentno,chargename "
				//+ ") finaldata "
				//+ " where  coalesce(cashcomm,0) - coalesce( adjustedAmt,0)  > 0    "
				+ " ";

		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			
			int cnt =0;
			
			while (rs.next())
			{
				Vector line = new Vector();
				line.add(rs.getInt(1)); //Salesoffice_ID 0 
				line.add(rs.getString(2)); //salesOffce_name 1 
				line.add(rs.getInt(3)); //terr_ID 2
				line.add(rs.getString(4)); //terr_name 3
				line.add(rs.getInt(5)); //c_bpartner_id 4
				line.add(rs.getString(6)); //bpcode 5
				line.add(rs.getInt(8)); //c_charge_id 6 
				line.add(rs.getString(9));//chargename 7
				line.add(rs.getInt(10)); //activity_ID 8
				line.add(rs.getString(11));//activityname 9
				line.add(rs.getBigDecimal(12));//cashAmt 10
				line.add(rs.getBigDecimal(13));//adjustedAmt 11
				line.add(rs.getInt(14));//org_ID 12
				line.add(rs.getString(15)); //documentno 13
				line.add(rs.getString(16)); //orgName 14
				line.add(rs.getInt(17)); //inv_ID 15
				confirmOrglist.add(line);
				
				cnt++;
				
				if(cnt >=400)
					break;
				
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
				+ " where coalesce(isPaid,'N')='N' and T_FeedComProvision_ID = "+T_FeedComProvision_ID;
		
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
		
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		//summaryListPanel.getChildren().clear();
		m_selectionList.clear();
		commissionList.clear();
		btnList.clear();
		m_payList.clear();
		
		bpOrgChargeActWiseData.clear();
		bpOrgChargeActWiseData_invoicelist.clear();
		
		Caption title2 = new Caption("Withholding Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		
		// ========for extra panel
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:40px;width:99.5%;");
		grptotalPanel.appendChild(HeaderPanel);
		// end
					
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:83%; width:100%;overflow:auto;top:60px;"); //;overflow:auto"
		summaryListPanel.appendChild(grptotalPanelLayout);
		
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
		
		Label t = new Label("Sales Office");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Territory");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);

		t=new Label("Business Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);
		
		t=new Label("Org");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
		
		t=new Label("Invoice");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Charge");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
		
		t=new Label("Activity");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Commission Payable Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Adjusted Amount");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,2);
		
		t=new Label("Adjustment Amount");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,2);
		
		t=new Label("View Detail");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,2);
		
		if(dateFrom != null && C_Period_ID > 0 && C_BPGroup_ID > 0 && C_Activity_ID > 0 ) {			 //&& dateTo != null
			commissionList=getMonthlyCommissionList(); 			
			for(int i=0;i<commissionList.size();i++){
				Vector orgLine=(Vector)commissionList.get(i);
				addOrderLinev((i+1),orgLine);
			}
		}
		
		createSummaryList();
		addOrderSum();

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
				
			bpOrgChargeActWiseData.clear();
			bpOrgChargeActWiseData_invoicelist.clear();
			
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
			
			bpOrgChargeActWiseData.clear();
			bpOrgChargeActWiseData_invoicelist.clear();
			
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
			
			bpOrgChargeActWiseData.clear();
			bpOrgChargeActWiseData_invoicelist.clear();
			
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
			
			bpOrgChargeActWiseData.clear();
			bpOrgChargeActWiseData_invoicelist.clear();
			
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
			
			int loc = btnList.indexOf(source);
			
			Vector line=(Vector)commissionList.get(loc);
			int salesOff_ID = (Integer) line.get(0);
			String salesName = ""+line.get(1);
			int terr_ID = (Integer) line.get(2);
			String terrName = ""+line.get(3);
			int bp_ID = (Integer) line.get(4);
			String bpName = ""+line.get(5);
			int char_ID = (Integer) line.get(6);
			String chargeName = ""+line.get(7);
			int act_ID = (Integer) line.get(8);
			String actName = ""+line.get(9);
			BigDecimal payableAmt = (BigDecimal) line.get(10);
			BigDecimal adjustedAmt = (BigDecimal) line.get(11);
			int org_ID = (Integer) line.get(12);
 			Timestamp docDate=(Timestamp)trxDateField.getValue();
			//WCommHeldDetail ss= new WCommHeldDetail(m_WindowNo,salesOff_ID,terr_ID,bp_ID,char_ID,act_ID,docDate ,org_ID,C_Period_ID);			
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
	
	private HashMap bpOrgChargeActWiseData = new HashMap(); 
	private HashMap bpOrgChargeActWiseData_invoicelist = new HashMap(); 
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
		
		String givenMovementList_msg="<b><font size=1 color=blue >Confirm Commission Adjustment</font></b>";
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
			"<table border='1'>" +
		    "<td BGCOLOR='#C0C0C0' colspan='3'><font size=1>Business Partner</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Org</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Charge</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Activity</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Adjust Amount</font></td>"+
			"</tr>";
		
		if(commissionList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Record to process ");
			return;
		}
			
		BigDecimal total_commission=Env.ZERO;	
		boolean isSelect = false; 
		
		Set entries2 = bpOrgChargeActWiseData.entrySet();
		Iterator it2 = entries2.iterator();
		while (it2.hasNext() ) {
			Entry entry = (Entry) it2.next();
			
			String key = (String) entry.getKey();
			String[] splitpart = key.split("_");
								
			int bp_ID = Integer.valueOf(splitpart[0]) ;
			MBPartner bp = new MBPartner(Env.getCtx(),bp_ID , null);

 			int charge_ID = Integer.valueOf(splitpart[1]) ;
 			MCharge chg = new MCharge(Env.getCtx(), charge_ID, null);
 			
			int act_ID = Integer.valueOf(splitpart[2]) ;
			MActivity act = new MActivity(Env.getCtx(), act_ID, null);
			
			int org_ID = Integer.valueOf(splitpart[3]) ;
			MOrg org = new MOrg(Env.getCtx(), org_ID, null);
			
			BigDecimal adjustAmt = (BigDecimal) entry.getValue();
			
			total_commission=total_commission.add(adjustAmt);
			
			givenMovementList_msg=givenMovementList_msg+"" +
					"<tr >" +
					"<td  colspan='3' ><font size=-2>"+bp.getValue()+"_"+bp.getName()+"</font></td>" +
					"<td align=right><font size=-2>"+org.getName()+"</font></td>" +
					"<td align=right><font size=-2>"+chg.getName()+"</font></td>" +
					"<td align=right><font size=-2>"+act.getName()+"</font></td>" +
					"<td align=right><font size=-2>"+adjustAmt.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
					;
			givenMovementList_msg=givenMovementList_msg+"</tr>";
			isSelect = true;
			
		}
				
		givenMovementList_msg=givenMovementList_msg+"" +
				"<tr BGCOLOR='#C0C0C0'>" +
				"<td  colspan='6'><font size=-2>Total Adjust Amount</font></td>" +
				"<td align=right><font size=-2>"+total_commission.setScale(2,BigDecimal.ROUND_HALF_UP)+"</font></td>" 
				
				+"</tr>";

		givenMovementList_msg=givenMovementList_msg+"</table>";
		givenMovementList_msg=givenMovementList_msg+"<table>";
		
		if(isSelect == false)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}
		
		if(bpOrgChargeActWiseData.size() <= 0) {			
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
							createOrder_save();	
							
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
	
	Trx trx = null;
	String info="";
	String global_Info="";
	String CrMemo="";
	private void createOrder_save ()
	{
		boolean isCommit=true;
		info="";
		global_Info="";
						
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

		
		try
		{
			
			try {

				Trx[] trxs = Trx.getActiveTransactions();
				for (Trx trxrun : trxs) {
					if (trxrun != null && trxrun.isActive()) {
						if (trxrun.getTrxName().contains("WCommWithholdingPayment")) {
							String[] parts = trxrun.getTrxName().split("_", 2);
							String part1 = parts[0];
							isCommit = false;
							info = info + "<font color=red>Error : Another User: " + part1
									+ " working On CommWithholdingPayment Window."
									+ "<br> Please Press Save/Ok Button After 1-2  Minute</font>";
							FDialog.error(m_WindowNo, form, "Message", info );
							return;
						}
					}
				}
			} catch (Exception e) {
				// TODO: handle exception
			}
			
			trx = Trx.get(Trx.createTrxName("WCommWithholdingPayment"), true);
			System.out.println("WCommWithholdingPayment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
				set_TrxName(trx.getTrxName());
				
				//=================== Create Invoice============
				MPeriod prd = new MPeriod (Env.getCtx(),C_Period_ID,null);
				Set entries2 = bpOrgChargeActWiseData.entrySet();
				Iterator it2 = entries2.iterator();
				while (it2.hasNext() && isCommit ) {
					Entry entry = (Entry) it2.next();
					
					String key = (String) entry.getKey();
					String[] splitpart = key.split("_");
										
					int bp_ID = Integer.valueOf(splitpart[0]) ;
					int charge_ID = Integer.valueOf(splitpart[1]) ;
					int act_ID = Integer.valueOf(splitpart[2]) ;					
					MBPartner bp = new MBPartner(Env.getCtx(),bp_ID , get_TrxName());
					int org_ID = Integer.valueOf(splitpart[3]) ;
					
					BigDecimal adjustAmt = (BigDecimal) entry.getValue();
										
					int inv_ID=createInvoice(org_ID, bp_ID, docDate, prd.getName(), charge_ID, adjustAmt,act_ID);
				
					if(inv_ID<=0){
						isCommit=false;
						info=info+" <br> Invoice not created. BP: "+bp.getValue()+"_"+bp.getName();
					}
					else {
						MInvoice inv=new MInvoice(Env.getCtx(), inv_ID, get_TrxName());
						if(global_Info.length() > 1) {
							global_Info=global_Info+","+inv.getDocumentNo();
						}else {
							global_Info="Invoice : "+inv.getDocumentNo();
						}					
					}
					
					//================Set Record for Mapping with CrMemo
					if(bpOrgChargeActWiseData_invoicelist.containsKey(key)) {

						ArrayList invoiceData = (ArrayList) bpOrgChargeActWiseData_invoicelist.get(key);
						
						for(int k=0;k< invoiceData.size(); k++) {
							
							Vector data = ( Vector)invoiceData.get(k);
							int adjusted_inv_ID = (Integer) data.get(0);
							int orgg_ID = (Integer) data.get(1);
							int BP_ID = (Integer) data.get(2);
							int char_ID = (Integer) data.get(3);
							int actv_ID = (Integer) data.get(4);
							BigDecimal amount = (BigDecimal) data.get(5);
							
							String sql =" select coalesce(C_Invoice_ID,0)"
									+ "  from T_CommWithholdingPayment where isactive ='Y' "
									+ "  and C_Invoice_ID = "+adjusted_inv_ID
									+"    and C_Activity_ID = "+actv_ID
									+"    and C_BPartner_ID = "+BP_ID
									+"    and C_Charge_ID = "+char_ID
									+"     and AD_Org_ID = "+orgg_ID
									+ " ";
							
							int exists_rec_ID = DB.getSQLValue(get_TrxName(), sql);
							
							if(exists_rec_ID > 0) {
								isCommit=false;
								info=info+" <br> Record already exists ; Not adjusted. BP: "+bp.getValue()+"_"+bp.getName();
							}
							
							X_T_CommWithholdingPayment commPayment = new X_T_CommWithholdingPayment(Env.getCtx(), 0, get_TrxName());
							
							commPayment.setAD_Org_ID(orgg_ID);
							commPayment.setRef_Invoice_ID(inv_ID); //AR Credit Memo
							commPayment.setC_Invoice_ID(adjusted_inv_ID);
							commPayment.setC_BPartner_ID(BP_ID);
							commPayment.setC_Activity_ID(actv_ID);
							commPayment.setC_Charge_ID(char_ID);
							commPayment.setAmount(amount);
							if(!commPayment.save()) {
								isCommit=false;
								info=info+" <br> Not adjusted. BP: "+bp.getValue()+"_"+bp.getName();
							}							
						}												
					}else {
						isCommit=false;
						info=info+" <br> Invoice not found. Key_ID: "+key;
					}
					//end
				}
			
				if( isCommit != false)
				{
					 trx.commit();	
					 
					 bpOrgChargeActWiseData.clear();
					 bpOrgChargeActWiseData_invoicelist.clear();
					 addOrder();
					 

					 FDialog.info(m_WindowNo, form, "Message", info + "\n" +global_Info );
					// SessionManager.getAppDesktop().closeActiveWindow();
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
		inv.setDescription("Commission Adjustment for the month of "+periodName);
		inv.setDocStatus("DR");
		inv.setDocAction("CO");
		inv.setC_Currency_ID(322); //BDT
		inv.setC_DocType_ID(1000004); //AR Credit Memo
		inv.setC_DocTypeTarget_ID(1000004);//AR Credit Memo
		inv.setC_Activity_ID(activity_ID);
		//inv.setC_Period_ID(C_Period_ID);
		
		if(!inv.save()) {
			isInvCommit=false;
			info=info+"Commission Adjustment Invoice Not Saved. Org : "+org.getName();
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
			invl.setDescription("Commission Adjustment");
			invl.setTDSexempted(true);
			invl.setVDSexempted(true);
			invl.setLine(10);

			if(!invl.save()) {
				isInvCommit=false;
				info=info+"Commission Adjustment Invoice Line Not Saved. Org : "+org.getName();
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
		
		createSummaryList();
		addOrderSum();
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
	
	private ArrayList m_payList = new ArrayList();
	
	private void addOrderLinev (int sl,Vector line )
	{
		String salesName = ""+line.get(1);
		String terrName = ""+line.get(3);
		String bpName = ""+line.get(5);
		String chargeName = ""+line.get(7);
		String actName = ""+line.get(9);
		BigDecimal payableAmt = (BigDecimal) line.get(10);
		BigDecimal adjustedAmt = (BigDecimal) line.get(11);
		int org_ID = (Integer) line.get(12);
 		String documentNo = ""+line.get(13);
		String orgName = ""+line.get(14);
		int salesOffc_ID = (Integer) line.get(0);
		
		productColRow =productRows.newRow();
		
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
				
		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		if(salesOffc_ID > 0) {
			MOrg salesOffc = new MOrg(Env.getCtx(), salesOffc_ID, null);
			salesName = salesOffc.getName();
		}
			 
		Label t = new Label(salesName);
		productColRow.appendCellChild(t,2);
			
		t = new Label(terrName);
		productColRow.appendCellChild(t,2);
				
		t = new Label(bpName);
		productColRow.appendCellChild(t,4);
		
		t = new Label(orgName);
		productColRow.appendCellChild(t,3);
		
		t = new Label(documentNo);
		productColRow.appendCellChild(t,2);
		
		t = new Label(chargeName);
		productColRow.appendCellChild(t,3);
		
		t = new Label(actName);
		productColRow.appendCellChild(t,2);
		
		t = new Label(""+payableAmt);
		productColRow.appendCellChild(t.rightAlign(),2);
		
		t = new Label(""+adjustedAmt);
	//	productColRow.appendCellChild(t.rightAlign(),2);
		
		WNumberEditor payAmtf  = new WNumberEditor();
		m_payList.add(payAmtf);
	//	productColRow.appendCellChild(payAmtf.getComponent(),2);
				
		Button detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("Press this button to see detail.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		//detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:98%;font-size:12px;font-weight:bold;color:#380000");	
		detailBtn.setEnabled(false);
		//productColRow.appendCellChild(detailBtn,2);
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
	
	
	private Groupbox grptotalSumPanel = new Groupbox();
	Panel parameterSumPanel = new Panel();
	Grid grptotalSumPanelLayout = new Grid();
	Rows productSumRows = grptotalSumPanelLayout.newRows();
	Row productSumRow=null;
	
	public void addOrderSum(){
		
 		 
		
		if(productSumRows !=null)
		{
			productSumRows.getChildren().clear();
		}

		if(productSumRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		
		grptotalSumPanel.getChildren().clear();
		
		Caption title2 = new Caption("Summary");
		title2.setStyle("font-weight: bold;color:#FF0000");
							
		grptotalSumPanel.appendChild(title2);
		grptotalSumPanel.appendChild(parameterSumPanel);
		parameterSumPanel.setStyle("height:88%; width:100%;overflow:auto;top:60px;"); //;overflow:auto"
		parameterSumPanel.appendChild(grptotalSumPanelLayout);
		
		productColRow =productSumRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
	 
		Label t=new Label("Business Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);
		
		t=new Label("Org");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
		
		t=new Label("Charge");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
		
		t=new Label("Activity");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Commission Payable Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		
		if(bpOrgChargeActWiseData.size() > 0) {	 

			viewSummary();
		}

	}

	private void viewSummary() {
		
		int sl=0;
		Set entries2 = bpOrgChargeActWiseData.entrySet();
		Iterator it2 = entries2.iterator();
		while (it2.hasNext() ) {
			Entry entry = (Entry) it2.next();
			
			String key = (String) entry.getKey();
			String[] splitpart = key.split("_");
								
			int bp_ID = Integer.valueOf(splitpart[0]) ;
			MBPartner bp = new MBPartner(Env.getCtx(),bp_ID , null);

 			int charge_ID = Integer.valueOf(splitpart[1]) ;
 			MCharge chg = new MCharge(Env.getCtx(), charge_ID, null);
 			
			int act_ID = Integer.valueOf(splitpart[2]) ;
			MActivity act = new MActivity(Env.getCtx(), act_ID, null);
			
			int org_ID = Integer.valueOf(splitpart[3]) ;
			MOrg org = new MOrg(Env.getCtx(), org_ID, null);
			
			BigDecimal adjustAmt = (BigDecimal) entry.getValue();
			
			
			productColRow =productSumRows.newRow();
			productColRow.setStyle("border-width:0.1px;");
			if(sl%2==0)
				productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		 
			Label t=new Label(bp.getValue()+"_"+bp.getName());
			productColRow.appendCellChild(t,4);
			
			t=new Label(org.getName());
			productColRow.appendCellChild(t,3);
			
			t=new Label(chg.getName());
			productColRow.appendCellChild(t,3);
			
			t=new Label(act.getName());
			productColRow.appendCellChild(t,2);
			
			t=new Label(""+adjustAmt);
			t.setStyle("font-weight:bold;");
			productColRow.appendCellChild(t,2);
			
			sl++;
		}
		
	}	
	
	private void createSummaryList() {
		
		bpOrgChargeActWiseData.clear();
		bpOrgChargeActWiseData_invoicelist.clear();
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			Vector line=(Vector)commissionList.get(i);
			int terr_ID = (Integer) line.get(2);
			int bp_ID = (Integer) line.get(4);
			int char_ID = (Integer) line.get(6);
			int act_ID = (Integer) line.get(8);
			BigDecimal payableAmt = (BigDecimal) line.get(10);			
			int org_ID = (Integer) line.get(12);
			int inv_ID = (Integer) line.get(15);
			
			String key = bp_ID+"_"+char_ID+"_"+act_ID+"_"+org_ID;
			
			if(isSelectionSelected(m_selectionList.get(i))) {
				if(bpOrgChargeActWiseData.containsKey(key)) {
					BigDecimal adjustAmt2 = (BigDecimal) bpOrgChargeActWiseData.get(key);
					adjustAmt2=adjustAmt2.add(payableAmt);					
					bpOrgChargeActWiseData.put(key, adjustAmt2);					
				}
				else {
					BigDecimal adjustAmt2 = payableAmt;					
					bpOrgChargeActWiseData.put(key, adjustAmt2);	
				}	
				
				Vector data = new Vector();
				data.add(inv_ID); //0
				data.add(org_ID); //1
				data.add(bp_ID); //2
				data.add(char_ID); //3
				data.add(act_ID); //4
				data.add(payableAmt); //5
								
				if(bpOrgChargeActWiseData_invoicelist.containsKey(key)) {
					
					ArrayList invoiceData = (ArrayList) bpOrgChargeActWiseData_invoicelist.get(key);
					invoiceData.add(data);
					bpOrgChargeActWiseData_invoicelist.put(key, invoiceData);					
				}
				else {
					ArrayList invoiceData = new ArrayList();
					invoiceData.add(data);
					bpOrgChargeActWiseData_invoicelist.put(key, invoiceData);	
				}
			}										
		}						
	}
}
