package org.sysnova.webui.apps.form;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;

import org.adempiere.webui.window.FDialog;

import org.compiere.model.MAttachment;
import org.compiere.model.MBankAccount;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPayment;
import org.compiere.model.MUser;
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

public class WAppPayment extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WAppPayment.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label salesRepLabel = new Label("Sales Rep");
	private WSearchEditor salesRepField = null;
	
	private Label rsmRepLabel = new Label("RSM");
	private WSearchEditor rsmRepField = null;
	
	private Label trxDateFromLabel = new Label("From Date");
	private WDateEditor trxDateFromField = new WDateEditor();
	
	private Label trxDateToLabel = new Label("To Date");
	private WDateEditor trxDateToField = new WDateEditor();
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	int C_Activity_ID=0;
	
	private Label bpartnerLabel = new Label("Customer");
	private WSearchEditor bpartnerField = null;
	int m_C_BPartner_ID = 0;
	
	private Label amtLabel = new Label("Amount"); 
	private WNumberEditor amtField = new WNumberEditor();
	
	private Label orgLabel = new Label("Org");
	private Listbox orgField = new Listbox();
	int org_ID=0;
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	
	private ArrayList orderList = new ArrayList();

	int AD_Org_ID = 0;
	int m_AD_User_ID = 0;
	int rsm_AD_User_ID = 0;
		
	ArrayList btnList= new ArrayList();
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	//private final String URL = "jdbc:postgresql://172.16.253.22:5433/kfg_22apr2022"; 
	
	//===========For Test
	/*private final String URL = "jdbc:postgresql://172.16.253.241:5454/kfg_05mar2022"; 
	private final String db_user = "adempiere"; 
	private final String db_password = "adempiere";*/
	
	
	//===========For Live
	private final String URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String db_user = "appuser1"; 
	private final String db_password = "kfg@app@2022";
	
	String access_org_IDs="";
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WAppPayment() {
		// TODO Auto-generated method stub
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			 //int StatusID =getStatusID();
			
			access_org_IDs="";
			access_org_IDs=getOrgAccess();

			createMainPanel();
			createSelectionPanel();
			orderList=getSalesOrder_android(0); 
			
			addOrder();
			
			for(int i=0;i<orderList.size();i++){
				Vector orderLine=(Vector)orderList.get(i);
				addOrderLine(orderLine);
			}
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
		
	}
	
	private String getOrgAccess()
	{
		String org_IDs="";
		
		int AD_User_ID=Env.getAD_User_ID(Env.getCtx());
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		StringBuffer sql = new StringBuffer("");
		sql.append("Select AD_org_ID,name\n" + 
				"\n" + 
				"from AD_Org\n" + 
				"where AD_Client_ID = "+AD_Client_ID+"\n"
				+ " and AD_Org_ID in ((Select AD_org_ID From adempiere.AD_Role_OrgAccess\n" + 
				"where isActive='Y' and AD_Role_ID in (Select AD_Role_ID From adempiere.AD_User_Roles "
				+ " where AD_User_ID="+AD_User_ID+"\n" + 
				"and isActive='Y'))\n" + 
				"union\n" + 
				"(Select AD_org_ID from adempiere.AD_User_OrgAccess where AD_User_ID="+AD_User_ID+" and isActive='Y'))");;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{	
				if(org_IDs.equals("")) {
					org_IDs=""+rs.getInt(1);
				}
				else {
					org_IDs=org_IDs+","+rs.getInt(1);
				}			
			}
			
			
			rs.close();
			pstmt.close();
		}
		catch (SQLException ex)
		{
				log.log(Level.SEVERE, sql.toString(), ex);
		}
		return org_IDs;
	}
	
	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();	
		if (name.equals("AD_User_ID")){
			if(value !=null)
			{
				salesRepField.setValue(value);
				m_AD_User_ID = ((Integer)value).intValue();
				rsmRepField.setReadWrite(false);

				if(orderList.size() > 0)
					orderList.clear();
				
				if(m_selectionList.size() > 0)
					m_selectionList.clear();
				
				orderList=getSalesOrder_android(0); 
				if(orderList.size() <= 0)
				{
					salesRepField.setReadWrite(true);
					rsmRepField.setReadWrite(true);
					//FDialog.info(m_WindowNo, form, "Message", " No Data Found." );
					//return;
				}
				
				addOrder();
				
				for(int i=0;i<orderList.size();i++){
					Vector orderLine=(Vector)orderList.get(i);
					addOrderLine(orderLine);
				}
				
			}	
		}
		else if (name.equals("Number")){

			if(orderList.size() > 0)
				orderList.clear();
			
			if(m_selectionList.size() > 0)
				m_selectionList.clear();
			
			orderList=getSalesOrder_android(0); 
			/*if(orderList.size() <= 0)
			{
				FDialog.info(m_WindowNo, form, "Message", " No Data Found." );
				return;
			}*/
			
			addOrder();
			
			for(int i=0;i<orderList.size();i++){
				Vector orderLine=(Vector)orderList.get(i);
				addOrderLine(orderLine);
			}	
		}
		else if(name.equals("SalesRep_ID"))
		{
			if(value != null)
			{
				rsmRepField.setValue(value);
				rsm_AD_User_ID = ((Integer)value).intValue();
				salesRepField.setReadWrite(false);
				
				if(orderList.size() > 0)
						orderList.clear();
					
				if(m_selectionList.size() > 0)
					m_selectionList.clear();
				
				orderList=getSalesOrder_android(0); 
				if(orderList.size() <= 0)
				{
					salesRepField.setReadWrite(true);
					rsmRepField.setReadWrite(true);
					//FDialog.info(m_WindowNo, form, "Message", " No Data Found." );
					//return;
				}
				
				salesRepField.setReadWrite(false);
				addOrder();

				for(int i=0;i<orderList.size();i++){
					Vector orderLine=(Vector)orderList.get(i);
					addOrderLine(orderLine);
				}
				 
			}			
		}
		else if (name.equals("C_BPartner_ID")){
			if(value !=null)
			{
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();

				if(orderList.size() > 0)
					orderList.clear();
				
				if(m_selectionList.size() > 0)
					m_selectionList.clear();
				
				orderList=getSalesOrder_android(0); 
				/*if(orderList.size() <= 0)
				{
					FDialog.info(m_WindowNo, form, "Message", " No Data Found." );
					return;
				}*/
				
				addOrder();
				
				for(int i=0;i<orderList.size();i++){
					Vector orderLine=(Vector)orderList.get(i);
					addOrderLine(orderLine);
				}
				
			}	
		}
		else
		{
			if(orderList.size() > 0)
					orderList.clear();
					
			if(m_selectionList.size() > 0)
				m_selectionList.clear();
			
			orderList=getSalesOrder_android(0); 
			addOrder();

			for(int i=0;i<orderList.size();i++){
				Vector orderLine=(Vector)orderList.get(i);
				addOrderLine(orderLine);
			}					
		}	
	}
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{

		MLookup usr = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 212, DisplayType.Search);
		salesRepField = new WSearchEditor("AD_User_ID", false, false, true, usr);
		salesRepField.addValueChangeListener(this);
		
		
		MLookup rsm_usr = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2186, DisplayType.Search);
		rsmRepField = new WSearchEditor("SalesRep_ID", false, false, true, rsm_usr);
		rsmRepField.addValueChangeListener(this);
		
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);
		
	}
	
	
	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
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
		
		AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
				
		//row1.appendChild(rsmRepLabel);
		//row1.appendChild(rsmRepField.getComponent());
		
		row1.appendCellChild(salesRepLabel);
		row1.appendCellChild(salesRepField.getComponent(),2);
		
		row1.appendCellChild(trxDateFromLabel);
		row1.appendCellChild(trxDateFromField.getComponent(),2);
		trxDateFromField.addValueChangeListener(this);
		
		row1.appendCellChild(trxDateToLabel);
		row1.appendCellChild(trxDateToField.getComponent(),2);
		trxDateToField.addValueChangeListener(this);
		
		row1.appendCellChild(bpartnerLabel);
		row1.appendCellChild(bpartnerField.getComponent(),2);
		
		row1.appendCellChild(activityLabel);
		row1.appendCellChild(activityField,2);
		activityField.setWidth("98%");
		activityField.addActionListener(this);
		
		KeyNamePair[] activityKeyNamePair = getActivity();
		activityField.setRows(1);
		activityField.setMold("select");
		activityField.setName("selectionLocator");
		
		for (int i = 0; i < activityKeyNamePair.length; i++)
		{
			activityField.appendItem(activityKeyNamePair[i].getName(),activityKeyNamePair[i]);
		}
		
		row1.appendCellChild(amtLabel);
		row1.appendCellChild(amtField.getComponent(),2);
		amtField.addValueChangeListener(this);
		
		row1.appendChild(orgLabel);
		row1.appendCellChild(orgField,3);
		//row1.appendCellChild(orgField,2);
		orgField.setWidth("98%");
		orgField.addActionListener(this);
		
		KeyNamePair[] orgFieldKeyNamePair = getOrg();
		orgField.setRows(1);
		orgField.setMold("select");
		orgField.setName("selectionOrg");
		
		for (int i = 0; i < orgFieldKeyNamePair.length; i++)
		{
			orgField.appendItem(orgFieldKeyNamePair[i].getName(),orgFieldKeyNamePair[i]);
		}
		
	}
	
	private KeyNamePair[] getActivity()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_Activity_ID,name from C_Activity "
				+ " where isActive='Y' and ad_client_id="+AD_Client_ID+" "
				+ " and m_producttype in ('Feed','DOC') " 
				+ " order by name ";

		return DB.getKeyNamePairs(sql,true);
	}
	private KeyNamePair[] getOrg()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select AD_Org_ID,name from AD_Org "
				+ " where isActive='Y' and ad_client_id="+AD_Client_ID+" "
				+ " and AD_Org_ID in ("+access_org_IDs+")" 
				+ " order by name ";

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
				
		Caption title2 = new Caption("Intermidate Order Details");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:70%; width:99%;position:absolute;");// overflow:auto");
		form.appendChild(grptotalPanel);
				
		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
	}
	
	private ArrayList getSalesOrder_android(int T_App_Payment_ID) 
	{
		
		ArrayList tsalesOrderlist=new ArrayList();
		String dd1 = null;
		String dd2 = null;    
		String sql = " ";
		
		String extra_cond="";
		String org_check=access_org_IDs;
		
		if(m_AD_User_ID > 0) {
			extra_cond=extra_cond+" and CreatedBy = "+ m_AD_User_ID ;
		}
		if(trxDateFromField.getValue() != null)
		{
			extra_cond=extra_cond+" and cast(datetrx as date)  >= cast('" + trxDateFromField.getValue()  + "' as date) " ;
		}
		if(trxDateToField.getValue() != null)
		{
			extra_cond=extra_cond+" and cast(datetrx as date)  <= cast('" + trxDateToField.getValue()  + "' as date) " ;
		}
		if(T_App_Payment_ID > 0) {
			extra_cond=extra_cond+" and T_App_Payment_ID = "+ T_App_Payment_ID ;
		}
		if(m_C_BPartner_ID > 0) {
			extra_cond=extra_cond+" and C_BPartner_ID = "+ m_C_BPartner_ID ;
		}
		if(C_Activity_ID > 0) {
			extra_cond=extra_cond+" and C_Activity_ID = "+ C_Activity_ID ;
		}
		if(amtField.getValue() != null) {
			BigDecimal amt=(BigDecimal)amtField.getValue();
			if(amt.compareTo(Env.ZERO) > 0)
				extra_cond=extra_cond+" and PaymentAmt = "+ amt ;
		}
		
		if(org_ID > 0)
			org_check=""+org_ID;
		
		int loginOrg_ID=Env.getAD_Org_ID(Env.getCtx());

		String accessOrg_Cond=" and exists (Select  1\n" + 
				"\n" + 
				"from    t_customerassignment ca\n" + 
				"	join t_salesofficeassign sa on (ca.territory_id = sa.territory_id)\n" + 
				"\n" + 
				" where  ca.datestart=(Select max(cs.datestart) from T_CustomerAssignment cs where cs.C_BPartner_ID=ca.C_BPartner_ID \n" + 
				"			and cs.datestart <= cast(now() as date))\n" + 
				"	and ca.datestart <= cast(now() as date) \n" + 
				"	and ca.C_BPartner_ID=T_App_Payment.C_BPartner_ID\n" + 
				"	and salesOffice_ID in ("+org_check+"))"; //access_org_IDs loginOrg_ID

		sql = " Select 	T_App_Payment_ID,Value,datetrx,dealer_bankacc,kfg_bankacc,mrno,activity_type"
				+ ",PaymentAmt,BinaryData\n" + 
				"	,CreatedBy,C_BankAccount_ID,C_Activity_ID,AD_Org_ID,dealer_code,C_BPartner_ID\n" +
				" ,bill_no,c_bp_bankAccount_ID \n"+
				"from T_App_Payment"
				+ " Where C_Payment_ID is null and payment_status='DR' "
				+extra_cond+"\n"+accessOrg_Cond
				;

		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		ResultSet rs = null;
		
		try
		{
			myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
			
			if(myRemote != null) {
				pstmt1 = myRemote.prepareStatement(sql.toString());
				rs = pstmt1.executeQuery();
				
				while (rs.next())
				{
					Vector line = new Vector();
					
					line.add(rs.getInt(1)); //T_App_Payment_ID
					line.add(rs.getString(2)); //Value
					line.add(rs.getTimestamp(3)); //Created
					line.add(rs.getString(4)); //dealer_bankacc
					line.add(rs.getString(5)); //kfg_bankacc
					line.add(rs.getString(6)); //mrno
					line.add(rs.getString(7)); //activity_type
					line.add(rs.getBigDecimal(8)); //PaymentAmt
					line.add(rs.getBytes(9)); //BinaryData
					line.add(rs.getInt(10)); //CreatedBy
					line.add(rs.getInt(11)); //C_BankAccount_ID
					line.add(rs.getInt(12)); //C_Activity_ID
					line.add(rs.getInt(13)); //AD_Org_ID
					line.add(rs.getString(14)); //dealer_code
					line.add(rs.getInt(15)); //C_BPartner_ID
					line.add(rs.getString(16)); //bill_no
					line.add(rs.getInt(17));//c_bp_bankAccount_ID
					
					tsalesOrderlist.add(line);
				}
			}
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			try {
				if(rs != null) rs.close();
				if(pstmt1 != null) pstmt1.close();
				if(myRemote != null) myRemote.close();
			}
			catch (SQLException e)
			{
				System.out.println("exp::"+e.getMessage());
			}			
		}
		
		return tsalesOrderlist;
	} 
	
	private int userCount(String name)
	{
		int count = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("select count(*) from ad_user  where name = '" + name +"'");;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{					
				count=rs.getInt(1);				
			}
			
			
			rs.close();
			pstmt.close();
		}
		catch (SQLException ex)
		{
				log.log(Level.SEVERE, sql.toString(), ex);
		}
		return count;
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
		btnList.clear();
		m_selectionList.clear();
		
		Caption title2 = new Caption("Order");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:98%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("App Payment");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Sales Rep");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Customer");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);

		t=new Label("Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Dealer Bank Acc");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);
		
		t=new Label("KFG Bank Acc");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);
		
		t=new Label("MR No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Deposit Slip No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Activity");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Payment Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Show Deposit Slip");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);
	
	}
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		
		if(source == activityField){
			C_Activity_ID=0;								
			ListItem listItemActivity = activityField.getSelectedItem();
			Object activityFieldvalue =null;
			KeyNamePair activityFieldKeyNamePair = null;
			if (listItemActivity != null)
			{
				activityFieldKeyNamePair = (KeyNamePair)listItemActivity.getValue();
				activityFieldvalue = activityFieldKeyNamePair.getKey();
				C_Activity_ID=Integer.valueOf(activityFieldvalue+"").intValue();
			}
			
			if(orderList.size() > 0)
				orderList.clear();
			
			if(m_selectionList.size() > 0)
				m_selectionList.clear();
			
			orderList=getSalesOrder_android(0); 
			/*if(orderList.size() <= 0)
			{
				FDialog.info(m_WindowNo, form, "Message", " No Data Found." );
				return;
			}*/
			
			addOrder();
			
			for(int i=0;i<orderList.size();i++){
				Vector orderLine=(Vector)orderList.get(i);
				addOrderLine(orderLine);
			}
		}
		else if(source == orgField){
			org_ID=0;								
			ListItem listItemOrg = orgField.getSelectedItem();
			Object orgFieldvalue =null;
			KeyNamePair orgFieldKeyNamePair = null;
			if (listItemOrg != null)
			{
				orgFieldKeyNamePair = (KeyNamePair)listItemOrg.getValue();
				orgFieldvalue = orgFieldKeyNamePair.getKey();
				org_ID=Integer.valueOf(orgFieldvalue+"").intValue();
			}
			
			if(orderList.size() > 0)
				orderList.clear();
			
			if(m_selectionList.size() > 0)
				m_selectionList.clear();
			
			orderList=getSalesOrder_android(0); 
			/*if(orderList.size() <= 0)
			{
				FDialog.info(m_WindowNo, form, "Message", " No Data Found." );
				return;
			}*/
			
			addOrder();
			
			for(int i=0;i<orderList.size();i++){
				Vector orderLine=(Vector)orderList.get(i);
				addOrderLine(orderLine);
			}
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
			for(int i=0;i<orderList.size();i++){
				Vector orderLine=(Vector)orderList.get(i);
				
				int salesOrdertmp_ID=(Integer)orderLine.get(0);
				
				
				Button detailBtn=(Button)btnList.get(i);
				if (source == detailBtn)
				{
					if(!isSelectionSelected(m_selectionList.get(i))){
			        	FDialog.error(m_WindowNo, form, "FillMandatory", " App Payment Not Selected ");
						return;
					}
					if(salesOrdertmp_ID > 0){
						byte[] binaryData = (byte[])orderLine.get(8);
											
						WShowPaymentImage ss= new WShowPaymentImage(m_WindowNo,salesOrdertmp_ID,binaryData);
					}
					
				}
			}
			
		}
	}
	
	private void order_isCheck() {
		String givenMovementList_msg="<b><font size=1>Confirm Order Detail</font></b>";
		
		givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
		    "<td BGCOLOR='#C0C0C0'><font size=1>Sales Rep</font></td>"+
			"<td BGCOLOR='#C0C0C0'><font size=1>App Payment No</font></td>"+
			"<td BGCOLOR='#C0C0C0'><font size=1>Payment Date</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Activity</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Dealer</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Dealer Bank Account</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>KFG Bank Account</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>MR No</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Payment Amount</font></td>"+
			"</tr>";
		if(m_selectionList != null){
			if(m_selectionList.size() != 0)
			{	
				boolean isSelect = false; 
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
					{
						isSelect = true;
						int salesOrder_ID = 0;
						BigDecimal grandTotal=Env.ZERO;
						Vector line = (Vector)orderList.get(i);
						int appPayment_ID = (Integer)line.get(0);
						
						//X_T_App_Payment app= new X_T_App_Payment(Env.getCtx(), appPayment_ID, null);
						
						//int T_App_Payment_ID=(Integer)line.get(0);
						String dealer=(String)line.get(1);
						Timestamp datePayment=(Timestamp)line.get(2);
						String dealer_bank=(String)line.get(3);
						String kfg_bankacc=(String)line.get(4);
						String mr_no=(String)line.get(5);
						String activity=(String)line.get(6);
						BigDecimal payAmt=(BigDecimal)line.get(7);
						byte[] binaryData = (byte[])line.get(8);
						int createdBy_ID=(Integer)line.get(9);
						int C_BankAccount_ID=(Integer)line.get(10);
						int C_Activity_ID=(Integer)line.get(11);
						int AD_Org_ID=(Integer)line.get(12);
						int bp_ID = (Integer)line.get(14);
						
						ArrayList payList=getSalesOrder_android(appPayment_ID); 
						if(payList != null && payList.size() <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "No Drafted payement found for selected payment. "
									+ " App Payment :"+appPayment_ID
									);
							return;
						}	
						
						if(bp_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "No BP Found. "
									+ " App Payment :"+appPayment_ID
									);
							return;
						}
						
						MUser usr= new MUser(Env.getCtx(),createdBy_ID,null);
												
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
								"<td><font size=-2>"+usr.getName()+"</font></td>" +
								"<td><font size=-2>"+appPayment_ID+"</font></td>" +
								"<td><font size=-2>"+datePayment+"</font></td>" +
								"<td><font size=-2>"+activity+"</font></td>" +
								"<td><font size=-2>"+dealer+"</font></td>" +
								"<td><font size=-2>"+dealer_bank+"</font></td>" +
								"<td><font size=-2>"+kfg_bankacc+"</font></td>" +
								"<td><font size=-2>"+mr_no+"</font></td>" +
								"<td><font size=-2>"+payAmt+"</font></td>" 
								;
						/*if(tso.isConfirmed()) {
							givenMovementList_msg=givenMovementList_msg+"" 
									+"<td align=center><b><font size=-2 color=blue>"+isChecked+"</font></b></td>" ;
						}
						else {
							givenMovementList_msg=givenMovementList_msg+"" 
									+"<td align=center><b><font size=-2 color=red>"+isChecked+"</font></b></td>" ;
						}*/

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
			}
		}
	}
	
	Trx trx = null;
	int C_DocType_ID=0;
	int M_PriceList_ID=0;
	String info="";
	String global_Info="";
	private void createOrder ()
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
			{
				int salesOrder_ID = 0;
				BigDecimal grandTotal=Env.ZERO;
				Vector line = (Vector)orderList.get(i);
				int appPayment_ID = (Integer)line.get(0);
								
				ArrayList payList=getSalesOrder_android(appPayment_ID); 
				if(payList != null && payList.size() <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "No Drafted payement found for selected payment. "
							+ " App Payment :"+appPayment_ID
							);
					return;
				}	
			}
		}
		info="";
		global_Info="";
		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		try
		{
			trx = Trx.get(Trx.createTrxName("WConfirmAppOrder"), true);
			System.out.println("WConfirmAppOrder.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
	      		C_DocType_ID=getDocType_ID(AD_Org_ID);
				//M_PriceList_ID=getPriceLists();
				int tax_select_ID=getActiveSalesTax_ID();
				
				int totalOrder=0;
				int createdOrder=0;
				int notCreatedOrder=0;
				boolean isCommit=true;
				for (int i = 0; i < m_selectionList.size() && isCommit == true ; i++)
				{
					if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
					{
						Vector line = (Vector)orderList.get(i);
						int appPayment_ID = (Integer)line.get(0);
						
						String dealer=(String)line.get(1);
						Timestamp datePayment=(Timestamp)line.get(2);
						String dealer_bank=(String)line.get(3);
						String kfg_bankacc=(String)line.get(4);
						String mr_no=(String)line.get(5);
						String activity=(String)line.get(6);
						BigDecimal payAmt=(BigDecimal)line.get(7);
						byte[] binaryData = (byte[])line.get(8);
						int createdBy_ID=(Integer)line.get(9);
						int C_BankAccount_ID=(Integer)line.get(10);
						int C_Activity_ID=(Integer)line.get(11);
						int AD_Org_ID=(Integer)line.get(12);
						String dealer_code = (String)line.get(13);
						int bp_ID = (Integer)line.get(14);
						String deposit_slip = (String)line.get(15);
						int C_BP_BankAccount_ID = (Integer)line.get(16);//======Added on 2023-02-22 by shusmita
						
						MBankAccount bac= new MBankAccount(Env.getCtx(),C_BankAccount_ID, trx.getTrxName());
						
						//int bp_ID=Integer.parseInt(dealer_code);
						
						MPayment pay=new MPayment(Env.getCtx(), 0, trx.getTrxName());
						pay.setAD_Org_ID(bac.getAD_Org_ID());	
						pay.setIsReceipt(true);
						pay.setC_BPartner_ID(bp_ID);
						pay.setDocStatus(pay.DOCSTATUS_Drafted);
						pay.setDocAction(pay.DOCACTION_Complete);
						pay.setDateAcct(datePayment);
						pay.setDateTrx(datePayment);
						pay.setC_Activity_ID(C_Activity_ID);
						
						pay.setC_BankAccount_ID(C_BankAccount_ID);
						pay.setAD_OrgTrx_ID(AD_Org_ID); 
						pay.setDescription("Payment From App "+appPayment_ID+"|Dealer Bank Info : "+dealer_bank);
						pay.setC_Currency_ID(322); //BDT
						pay.setPayAmt(payAmt);
						pay.setA_Name(deposit_slip); //======Added on 2022-09-28 by shusmita
						//pay.setmrnumber(mr_no); //======Blocked on 2022-09-27 by shusmita
						
						//======Added on 2023-02-22 by shusmita
						if(C_BP_BankAccount_ID > 0)
							pay.setC_BP_BankAccount_ID(C_BP_BankAccount_ID);

						boolean isSaveSO=pay.save();
					
						if(!isSaveSO)
						{
							info=info+"<br> <font color=red size=3>Payment Not Saved . T_APP_Payment_ID :"+appPayment_ID+" ";
							isCommit=false;
						}
						else
						{
							global_Info=global_Info+"Payment : "+pay.getDocumentNo();
						}
						
					//===============+++Save Attachment================
						if(isCommit && binaryData != null) {
							MAttachment m_attachment = new MAttachment (Env.getCtx(), 335, pay.getC_Payment_ID(), trx.getTrxName());

							String fileName = "deposit_Slip_"+appPayment_ID+".JPEG";
							
							if(m_attachment.addEntry(fileName, binaryData)) {
								if (!m_attachment.save()) {
									info=info+"<br> <font color=red size=3>Payment Attachment Not Saved . T_APP_Payment_ID :"+appPayment_ID+" ";
									isCommit=false;
								}
							}
							else {
								info=info+"<br> <font color=red size=3>Payment Attachment Entry Not Saved . T_APP_Payment_ID :"+appPayment_ID+" ";
								isCommit=false;
							}
						}
					//========================
					
					if(isCommit==true && pay != null)
					{	
						/*boolean isProcessed=false;
						isProcessed=pay.processIt(MPayment.DOCACTION_Complete);
						if(isProcessed){
							pay.setDocStatus(MPayment.DOCSTATUS_Completed);
							pay.setDocAction(MPayment.DOCACTION_Complete);

							if(!pay.save())
							{	
								isCommit=false;
								info=info+"<br> <font color=red size=3>Error : Payment Not Updated . T_APP_Payment_ID :"+appPayment_ID+" ";
							}
							else {*/
								myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
								myRemote.setAutoCommit(false);
								if(myRemote != null)
								{
									String sql = " Update T_APP_Payment set C_Payment_ID = "+pay.getC_Payment_ID()
											+", payment_status='CO' , ERP_DocNo = '"+pay.getDocumentNo()+"'"+
											" where payment_status='DR' and T_APP_Payment_ID = "+appPayment_ID;
								
									pstmt1 = myRemote.prepareStatement(sql.toString());
									int a=pstmt1.executeUpdate();
									
									if(a<=0){
										isCommit=false;
										info=info+" <br> T_APP_Payment not updated. T_APP_Payment_ID :"+appPayment_ID+"";
									}	
								}
							/*}						
						}
						else{
							isCommit=false;
							info=info+"<br><font color=red size=3>Error : Payment Not Completed . T_APP_Payment_ID :"+appPayment_ID+"";
						}*/
					}
					
					if(isCommit == true)
						createdOrder=createdOrder+1;					 
				}
			}
				
			if( isCommit != false)
			{
					 //this.commit();
					 trx.commit();
					 myRemote.commit();
					 orderList=getSalesOrder_android(0); 
						
					addOrder();					
					for(int i=0;i<orderList.size();i++){
						Vector orderLine=(Vector)orderList.get(i);
						addOrderLine(orderLine);
					}
					
					 FDialog.info(m_WindowNo, form, "Message", info + "\n" +global_Info + " Created Payment : " + createdOrder);
					 //SessionManager.getAppDesktop().closeActiveWindow();
			}
			else
			{					   
			   System.out.println(":========Transaction rollbacking start=============");
				try{
					trx.rollback();
					myRemote.rollback();
					info = "Transaction Rolled Back.Could not save.";
					FDialog.error(m_WindowNo, form, "Message", info  + "Not Created Order : " + notCreatedOrder);
				}
				catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
				}	   
			}	
			
			}else
			{
			
			}
		}
	    catch(Exception e)
			{
				e.printStackTrace();
				try{
					trx.rollback();
					myRemote.rollback();
					info = "Transaction Rolled Back.Exception Found."+e.getMessage();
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
				try 
				{
					if(pstmt1 != null) {
						pstmt1.close();
						pstmt1 = null;
					}					
					if(myRemote != null) {
						myRemote.close();
						myRemote=null;
					}
				}
				catch (SQLException e)
				{
					System.out.println("exp::"+e.getMessage());
				}
			}	
	}
	
	private BigDecimal checkAvlQty(int m_pro_ID,int warehouse_id)
	{

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty=Env.ZERO;

		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w "+
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "+
				" JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +warehouse_id +
				" and lower(l.value) not like '%replacement%'"+
				" and s.qtyonhand > 0 "
				);

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					avlQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;
	
	}
	
	
	/**
	 * 	for Delete Seals order
	 *	@param source JCheckBox 
	 */
	
	private void cmd_selectionOrder (Object source)
	{
		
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
	private void addOrderLine (Vector line)
	{
		productColRow =productRows.newRow();
		
		int T_App_Payment_ID=(Integer)line.get(0);
		String value=(String)line.get(1);
		Timestamp date=(Timestamp)line.get(2);
		String dealer_bankacc=(String)line.get(3);
		String kfg_bankacc=(String)line.get(4);
		String mrno=(String)line.get(5);
		String activity_type=(String)line.get(6);
		BigDecimal PaymentAmt=(BigDecimal)line.get(7);
		byte[] binaryData = (byte[])line.get(8);
		int CreatedBy=(Integer)line.get(9);
		int C_BankAccount_ID=(Integer)line.get(10);
		int C_Activity_ID=(Integer)line.get(11);
		int AD_Org_ID=(Integer)line.get(12);
		String deposit_slip=(String)line.get(15);

		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		/*MUser user=new MUser(Env.getCtx(),userID, null);
		X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),salesOrdertmp, null);
		MActivity ac = new MActivity(Env.getCtx(),tso.getC_Activity_ID(), null);
		MWarehouse wh = new MWarehouse(Env.getCtx(),tso.getM_Warehouse_ID(), null);
		MOrg org = new MOrg(Env.getCtx(),tso.getAD_Org_ID(), null);*/
		
		//X_T_App_Payment app= new X_T_App_Payment(Env.getCtx(), appPayment_ID, null);

		
		productColRow.appendCellChild(new Label(""+T_App_Payment_ID),2);
		productColRow.appendCellChild(new Label(""),2);
		productColRow.appendCellChild(new Label(value),2);
		productColRow.appendCellChild(new Label(""+date),2);
		productColRow.appendCellChild(new Label(""+dealer_bankacc),4);
		productColRow.appendCellChild(new Label(""+kfg_bankacc),4);
		productColRow.appendCellChild(new Label(mrno),2);
		productColRow.appendCellChild(new Label(deposit_slip),2);
		productColRow.appendCellChild(new Label(activity_type),2);
		productColRow.appendCellChild(new Label(""+PaymentAmt),2);
		
		Label sizeLabel = new Label();
		String unit = " KB";
		BigDecimal size = new BigDecimal(binaryData != null ? binaryData.length : 0);
		size = size.divide(new BigDecimal("1024"));
		if (size.compareTo(new BigDecimal("1024")) >= 0)
		{
			size = size.divide(new BigDecimal("1024"));
			unit = " MB";
		}
		size = size.setScale(2, RoundingMode.HALF_EVEN);
		/*sizeLabel.setText(size.toPlainString() + unit);
		//productColRow.appendCellChild(sizeLabel);
				
		if(binaryData != null) {
			Iframe preview = new Iframe();
			preview.setSrc(null);
			AMedia media = new AMedia("Image.jpg", null,"image/jpeg", data);
	
			preview.setContent(media);
			preview.setVisible(true);
			preview.invalidate();
			//productColRow.appendCellChild(preview);
		}*/
		
		Button detailBtn = new Button("Show ["+size.toPlainString() + unit+"]");
		detailBtn.setTooltiptext("Press this button to see and edit order lines.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		//detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:98%;font-size:12px;font-weight:bold;color:#380000");	
		detailBtn.setEnabled(false);

		productColRow.appendCellChild(detailBtn,3);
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
	
	
	private int getActiveSalesTax_ID(){
		
        PreparedStatement pstmt = null;
        ResultSet rs = null;
    	int tax_select_ID=0;
        int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Boolean firstTaxID=true;
		String sql = "";
		
		try
		{
			
			sql = (" select C_Tax_ID,name,rate from  C_Tax" +
				   " WHERE  issalestax='Y' AND isActive='Y' " +
				   //" AND AD_Org_ID = " +AD_Org_ID +
				   " AND AD_Client_ID=" +AD_Client_ID+
				   " order by C_Tax_ID");
			
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{

				if(firstTaxID==true){
					tax_select_ID=rs.getInt(1);
					firstTaxID=false;
				}
			}
			rs.close();
			pstmt.close();
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return tax_select_ID;
	}
	
	private BigDecimal getPrice(int prod_id){
		
		BigDecimal price=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";

		sql = new StringBuffer("");
		sql.append("select p.M_Product_ID,p.Value as pValue,mp.pricestd as pricelist,mp.pricelimit as pricelimit from M_ProductPrice mp " +
				" INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  where"+  
				" M_PriceList_Version_ID= (SELECT max(M_PriceList_Version_ID) from M_PriceList_Version where isActive='Y' and M_PriceList_ID="+M_PriceList_ID+")"
				+" AND mp.IsActive='Y' AND p.M_Product_ID =" + prod_id  );;

		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{					
					price=rs.getBigDecimal(3);					
			}
			
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return price;
	}
	
	
	private ArrayList getSalesOrderLine_android(int T_SalesOrder_ID){
		
		ArrayList tsalesOrderLinelist=new ArrayList();
		
		String sql = " Select 	T_SalesOrderLine_ID"+ //,M_Product_ID,qtyordered "+
					 " from 	T_SalesOrder ts "+
					 " join T_SalesOrderLine tsl on (ts.T_SalesOrder_ID=tsl.T_SalesOrder_ID) "+
					// " join M_product mp on (mp.value=tsl.productid) "+
					 " where 	erp_docno is null and tsl.T_SalesOrder_ID="+T_SalesOrder_ID+
					 " order by ts.T_SalesOrder_ID,T_SalesOrderLine_ID ";
		try
		{
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt1.executeQuery();
			while (rs.next())
			{
				Vector line = new Vector();
				
				line.add(rs.getInt(1));
				//line.add(rs.getInt(2));
				//line.add(rs.getBigDecimal(3));
				
				tsalesOrderLinelist.add(line);

			}
			rs.close();
			pstmt1.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return tsalesOrderLinelist;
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

}