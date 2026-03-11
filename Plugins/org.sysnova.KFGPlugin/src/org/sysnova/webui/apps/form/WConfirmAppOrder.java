package org.sysnova.webui.apps.form;


import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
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
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPriceList;
import org.compiere.model.MProduct;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;


import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WConfirmAppOrder extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WConfirmAppOrder.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label salesRepLabel = new Label("Sales Rep");
	private WSearchEditor salesRepField = null;
	
	private Label rsmRepLabel = new Label("RSM");
	private WSearchEditor rsmRepField = null;
	
	private Label trxDateFromLabel = new Label("From Date");
	private WDateEditor trxDateFromField = new WDateEditor();
	
	private Label trxDateToLabel = new Label("To Date");
	private WDateEditor trxDateToField = new WDateEditor();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	
	private Label orgLabel = new Label("Org");
	private Listbox orgField = new Listbox();
	//private WEditor orgField;
	int org_ID=0;
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	int C_Activity_ID=0;
	
	private ArrayList orderList = new ArrayList();

	int AD_Org_ID = 0;
	int m_AD_User_ID = 0;
	int rsm_AD_User_ID = 0;
	
	String usr_duplicacy = ""; 
	
	ArrayList btnList= new ArrayList();
	HashMap ll =new HashMap();
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	
	//===========For Test
	/*private final String URL = "jdbc:postgresql://172.16.253.241:5454/kfg_05mar2022"; 
	private final String db_user = "adempiere"; 
	private final String db_password = "adempiere";*/ 
	
	
	//===========For Live
	private final String URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String db_user = "appuser1"; 
	private final String db_password = "kfg@app@2022";
	
	ArrayList truckNoList= new ArrayList(); //===========Added on 2022-10-02 by Shusmita


	
	String access_org_IDs="";
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public WConfirmAppOrder() {
		// TODO Auto-generated method stub
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			

			 //int StatusID =getStatusID();
			access_org_IDs="";
			access_org_IDs=getOrgAccess();

			dynParameter();
			createMainPanel();
			createSelectionPanel();
			
			orderList=getSalesOrder_android(); 
			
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
	
	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();	
		
		/*if (name.equals("AD_Org_ID")){
			if(value !=null)
			{
				orgField.setValue(value);
				org_ID = ((Integer)value).intValue();
				orgField.setReadWrite(false);

				if(orderList.size() > 0)
					orderList.clear();
				
				if(m_selectionList.size() > 0)
					m_selectionList.clear();
				
				orderList=getSalesOrder_android(); 
				if(orderList.size() <= 0)
				{
					FDialog.info(m_WindowNo, form, "Message", " No Data Found." );
					return;
				}
				
				addOrder();
				
				for(int i=0;i<orderList.size();i++){
					Vector orderLine=(Vector)orderList.get(i);
					addOrderLine(orderLine);
				}
				
			}	
		}
		else */ if (name.equals("AD_User_ID")){
			if(value !=null)
			{
				salesRepField.setValue(value);
				m_AD_User_ID = ((Integer)value).intValue();
				rsmRepField.setReadWrite(false);

				if(orderList.size() > 0)
					orderList.clear();
				
				if(m_selectionList.size() > 0)
					m_selectionList.clear();
				
				orderList=getSalesOrder_android(); 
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
				
				orderList=getSalesOrder_android(); 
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
		else
		{
			if(orderList.size() > 0)
					orderList.clear();
					
			if(m_selectionList.size() > 0)
				m_selectionList.clear();
			
			orderList=getSalesOrder_android(); 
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
		/*MLookup orgL = MLookupFactory.//get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
				get (Env.getCtx(),m_WindowNo,2163, DisplayType.TableDir,
						Env.getLanguage(Env.getCtx()), "AD_Org_ID", 0,
				false, "AD_Org_ID in ("+access_org_IDs+")" );
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);*/
		
		MLookup usr = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 212, DisplayType.Search);
		salesRepField = new WSearchEditor("AD_User_ID", false, false, true, usr);
		salesRepField.addValueChangeListener(this);
		
		
		MLookup rsm_usr = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2186, DisplayType.Search);
		rsmRepField = new WSearchEditor("SalesRep_ID", false, false, true, rsm_usr);
		rsmRepField.addValueChangeListener(this);
		
		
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
			
		row1.appendChild(activityLabel);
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
		
		row1.appendChild(salesRepLabel);
		row1.appendCellChild(salesRepField.getComponent(),2);
		
		row1.appendChild(trxDateFromLabel);
		row1.appendCellChild(trxDateFromField.getComponent(),2);
		trxDateFromField.addValueChangeListener(this);
		
		row1.appendChild(trxDateToLabel);
		row1.appendCellChild(trxDateToField.getComponent(),2);
		trxDateToField.addValueChangeListener(this);
		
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
	
	private ArrayList getSalesOrder_android() 
	{
		
		ArrayList tsalesOrderlist=new ArrayList();
		String dd1 = null;
		String dd2 = null;    
		String sql = " ";
		
		String org_check=access_org_IDs;
		
		int loginOrg_ID=Env.getAD_Org_ID(Env.getCtx());
		
		String extra_cond="";
		if(m_AD_User_ID > 0) {
			extra_cond=extra_cond+" and us.ad_user_id = "+ m_AD_User_ID ;
		}
		if(trxDateFromField.getValue() != null)
		{
			extra_cond=extra_cond+" and cast(ts.dateordered as date)  >= cast('" + trxDateFromField.getValue()  + "' as date) " ;
		}
		if(trxDateToField.getValue() != null)
		{
			extra_cond=extra_cond+" and cast(ts.dateordered as date)  <= cast('" + trxDateToField.getValue()  + "' as date) " ;
		}
		
		if(org_ID > 0)
			org_check=""+org_ID;
		
		if(C_Activity_ID > 0)
			extra_cond=extra_cond+" and ts.C_Activity_ID = "+ C_Activity_ID ;
		
		String accessOrg_Cond=" and exists (Select  1\n" + 
				"\n" + 
				"from    t_customerassignment ca\n" + 
				"	join t_salesofficeassign sa on (ca.territory_id = sa.territory_id)\n" + 
				"\n" + 
				" where  ca.datestart=(Select max(cs.datestart) from T_CustomerAssignment cs where cs.C_BPartner_ID=ca.C_BPartner_ID \n" + 
				"			and cs.datestart <= cast(now() as date))\n" + 
				"	and ca.datestart <= cast(now() as date) \n" + 
				"	and ca.C_BPartner_ID=bp.C_BPartner_ID\n" + 
				"	and salesOffice_ID in ("+org_check+"))"; //access_org_IDs  loginOrg_ID
		
		sql = " Select T_SalesOrder_ID,AD_User_ID,bp.value,dateordered,us.name,ts.ProductType"
				+ ",ts.grandtotal,bp.C_BPartner_ID ,ts.C_Activity_ID"
				//+ ",ts.M_Warehouse_ID,ts.AD_Org_ID"
				//==========Added by Shusmita on 2022-09-27
				+ ",case when ts.isConfirmed = 'Y' then erp_warehouse_ID else ts.M_Warehouse_ID end as wh_ID"
				+ ",case when ts.isConfirmed = 'Y' then AD_OrgDoc_ID else ts.AD_Org_ID end as org_ID "
				//=====End
				+ ",ts.isConfirmed,ts.truckno " +
			    " from 	T_SalesOrder ts "+
			    " join C_BPartner bp on (bp.C_BPartner_ID=to_number('0'||ts.chemistID, '999999999999')) "+
				" join AD_User us on (us.AD_User_ID = to_number('0'||ts.userid, '999999999999')) "+
				" where ts.docstatus='DR' and erp_docno is null and us.isActive='Y'"+
				extra_cond+"\n"+
				accessOrg_Cond+"\n"+
				//" and us.ad_user_id = "+ m_AD_User_ID +
				//" and ts.AD_Org_ID = " +p_AD_Org_ID +
				//" and cast(ts.dateordered as date)  between cast('" + trxDateFromField.getValue()  + "' as date) " +
				//" and cast('" + trxDateToField.getValue() + "' as date) " +
				" order by T_SalesOrder_ID ";
		
		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1= null;
		ResultSet rs = null;

		try
		{
			
			myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
			
			if(myRemote != null) {
				pstmt1 = myRemote.prepareStatement(sql.toString());
				//DB.prepareStatement(sql.toString(), null);
				rs = pstmt1.executeQuery();
	
				while (rs.next())
				{
					Vector line = new Vector();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getString(3));
					line.add(rs.getTimestamp(4));
					line.add((String)rs.getString(6));
					line.add(rs.getBigDecimal(7));
					line.add(rs.getInt(8));
					line.add(rs.getInt(9));
					line.add(rs.getInt(10));
					line.add(rs.getInt(11));
					line.add(rs.getString(12));
					line.add(rs.getString(13));

					/*String userID = (String)rs.getString(5);
					if(userCount(userID) > 1)
					{
						usr_duplicacy = usr_duplicacy + "\n "+ userID + " : Duplicate User ID Found"; 
						continue;
					}*/
					tsalesOrderlist.add(line);
	
				}
				
				/*rs.close();
				pstmt1.close();
				myRemote.close();*/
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
		truckNoList.clear(); //===========Added on 2022-10-02 by Shusmita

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
		
		t=new Label("App Order");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Sales Rep");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Customer Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);

		t=new Label("Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Organization");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);
		
		t=new Label("Warehouse");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);
		
		t=new Label("Product Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Activity");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Truck No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);
		
		t=new Label("Show Detail");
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
			
			orderList=getSalesOrder_android(); 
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
			
			orderList=getSalesOrder_android(); 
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
				int userID = (Integer)orderLine.get(1);
				Timestamp date=(Timestamp)orderLine.get(3);
				BigDecimal grandtotal=(BigDecimal)orderLine.get(5);
				String chemistValue=(String)orderLine.get(2);
				String paymentMode=(String)orderLine.get(4);

				Button detailBtn=(Button)btnList.get(i);
				Textbox truckNoBox=(Textbox)truckNoList.get(i);

				if (source == detailBtn)
				{
					if(!isSelectionSelected(m_selectionList.get(i))){
			        	FDialog.error(m_WindowNo, form, "FillMandatory", " App Order Not Selected ");
						return;
					}
					if(salesOrdertmp_ID > 0){
						ArrayList lineMap=new ArrayList();
						if(ll.containsKey(salesOrdertmp_ID))
							lineMap=(ArrayList)ll.get(salesOrdertmp_ID);
												
						WAppOrderDetail ss= new WAppOrderDetail(m_WindowNo,salesOrdertmp_ID,lineMap);
						ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

							@Override
							public void onEvent(Event event) throws Exception {
								//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),salesOrdertmp_ID, null);
								Vector line=getSalesOrder_android(salesOrdertmp_ID);
								int salesOrdertmp=(Integer)line.get(0);
								int userID = (Integer)line.get(1);
								String bpValue=(String)line.get(2);
								Timestamp orderdate=(Timestamp)line.get(3);
								String ProductType=(String)line.get(4);
								BigDecimal grandtotal=(BigDecimal)line.get(5);
								int bp_ID=(Integer)line.get(6);
								int activity_ID=(Integer)line.get(7);
								int warehouse_ID=(Integer)line.get(8);
								int org_ID=(Integer)line.get(9);
								String isConfirmed=(String)line.get(10);
								String PriceListType=(String)line.get(11);
								String truckNo=(String)line.get(15);
								
								if(isConfirmed != null &&  isConfirmed.equals("Y")) {
									detailBtn.setStyle("height: 10px; width:98%;font-size:12px;font-weight:bold;color:green");
									truckNoBox.setValue(truckNo);
								}
								if(ss.getList() != null && ss.getList().size() > 0)
									ll.put(salesOrdertmp_ID,ss.getList());
								
								BigDecimal total_selectedQty=Env.ZERO;
								if (ll.containsKey(salesOrdertmp_ID)){
			      					ArrayList list1=(ArrayList)ll.get(salesOrdertmp_ID);
	
								}
							}
						});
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
			"<td BGCOLOR='#C0C0C0'><font size=1>App Order No</font></td>"+
			"<td BGCOLOR='#C0C0C0'><font size=1>Order Date</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Product Type</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Activity</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Customer</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Sales Office</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Warehouse</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>PriceList</font></td>"+
		    "<td BGCOLOR='#C0C0C0'><font size=1>Detail Checked</font></td>"+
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
						Vector line1 = (Vector)orderList.get(i);
						int T_SalesOrder_ID = (Integer)line1.get(0);
						
						Vector line=getSalesOrder_android(T_SalesOrder_ID);
						if(line != null && line.size() <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "No Drafted order found for selected order. "
									+ " App order :"+T_SalesOrder_ID
									);
							return;
						}	
						int salesOrdertmp=(Integer)line.get(0);
						int userID = (Integer)line.get(1);
						String bpValue=(String)line.get(2);
						Timestamp orderdate=(Timestamp)line.get(3);
						String ProductType=(String)line.get(4);
						BigDecimal grandtotal=(BigDecimal)line.get(5);
						int bp_ID=(Integer)line.get(6);
						int activity_ID=(Integer)line.get(7);
						int warehouse_ID=(Integer)line.get(8);
						int org_ID=(Integer)line.get(9);
						String isConfirmed=(String)line.get(10);
						String PriceListType=(String)line.get(11);
						int priceList_ID=(Integer)line.get(12);
						String docStatus=(String)line.get(14);

						MUser user=new MUser(Env.getCtx(),userID, null);
						//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),salesOrdertmp, null);
						MActivity ac = new MActivity(Env.getCtx(),activity_ID, null);
						MWarehouse wh = new MWarehouse(Env.getCtx(),warehouse_ID, null);
						MOrg org = new MOrg(Env.getCtx(),org_ID, null);
						MPriceList pr = new MPriceList(Env.getCtx(),priceList_ID, null);
						String isChecked="No";
						if(isConfirmed != null && isConfirmed.equals("Y"))
							isChecked="Yes";
						else {
							FDialog.error(m_WindowNo, form, "Error", "Order Detail not checked for App order :"+salesOrdertmp+".");
							return;
						}
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
								"<td><font size=-2>"+user.getValue()+"</font></td>" +
								"<td><font size=-2>"+salesOrdertmp+"</font></td>" +
								"<td><font size=-2>"+orderdate+"</font></td>" +
								"<td><font size=-2>"+ProductType+"</font></td>" +
								"<td><font size=-2>"+ac.getName()+"</font></td>" +
								"<td><font size=-2>"+bpValue+"</font></td>" +
								"<td><font size=-2>"+org.getName()+"</font></td>" +
								"<td><font size=-2>"+wh.getName()+"</font></td>" +
								"<td><font size=-2>"+pr.getName()+"</font></td>" ;
						if(isConfirmed != null && isConfirmed.equals("Y")) {
							givenMovementList_msg=givenMovementList_msg+"" 
									+"<td align=center><b><font size=-2 color=blue>"+isChecked+"</font></b></td>" ;
						}
						else {
							givenMovementList_msg=givenMovementList_msg+"" 
									+"<td align=center><b><font size=-2 color=red>"+isChecked+"</font></b></td>" ;
						}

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
		info="";
		global_Info="";
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected((Checkbox)m_selectionList.get(i)))
			{

				int salesOrder_ID = 0;
				BigDecimal grandTotal=Env.ZERO;
				Vector orderline = (Vector)orderList.get(i);
				int T_SalesOrder_ID = (Integer)orderline.get(0);
				
				salesOrder_ID=T_SalesOrder_ID;
				
				Vector line=getSalesOrder_android(T_SalesOrder_ID);
				if(line != null && line.size() <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "No Drafted order found for selected order. "
							+ " App order :"+T_SalesOrder_ID
							);
					return;
				}				
			}
		}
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
									
					int salesOrder_ID = 0;
					BigDecimal grandTotal=Env.ZERO;
					Vector orderline = (Vector)orderList.get(i);
					int T_SalesOrder_ID = (Integer)orderline.get(0);
					/*int C_BPartner_ID = (Integer)orderline.get(6);
					Timestamp dateordered=(Timestamp)orderline.get(3);
					//int M_Warehouse_ID = (Integer)orderline.get(4);
					String payment_mode=(String)orderline.get(4);
					
					int bp_ID=(Integer)orderline.get(6);
					int activity_ID=(Integer)orderline.get(7);
					int warehouse_ID=(Integer)orderline.get(8);
					int org_ID=(Integer)orderline.get(9);
					String isConfirmed=(String)orderline.get(10);
					
					//MUser user=new MUser(Env.getCtx(),AD_User_ID, null);
					int AD_User_ID = 0;
					AD_User_ID = (Integer)orderline.get(1);;*/
					
					//X_T_SalesOrder ts=new X_T_SalesOrder(Env.getCtx(), T_SalesOrder_ID, trx.getTrxName());
					salesOrder_ID=T_SalesOrder_ID;
					
					Vector line=getSalesOrder_android(T_SalesOrder_ID);
					int salesOrdertmp=(Integer)line.get(0);
					int AD_User_ID = (Integer)line.get(1);
					String bpValue=(String)line.get(2);
					Timestamp orderdate=(Timestamp)line.get(3);
					String ProductType=(String)line.get(4);
					BigDecimal grandtotal=(BigDecimal)line.get(5);
					int bp_ID=(Integer)line.get(6);
					int activity_ID=(Integer)line.get(7);
					int warehouse_ID=(Integer)line.get(8);
					int org_ID=(Integer)line.get(9);
					String isConfirmed=(String)line.get(10);
					String PriceListType=(String)line.get(11);
					int priceList_ID=(Integer)line.get(12);
					int orgDoc_ID=(Integer)line.get(13);
					String docStatus=(String)line.get(14);
					String truckNo=(String)line.get(15);
					
					//===========Added on 2022-10-02 by Shusmita
					Textbox truckNoBox=(Textbox)truckNoList.get(i);
					truckNo=truckNoBox.getValue();
					//===End

					if(docStatus != null ) {
						if(docStatus.equals("CO")) {
							FDialog.error(m_WindowNo, form, "Error", "Selected order is already completed. App order :"+salesOrdertmp+".");
							return;
						}
						else if(!docStatus.equals("DR")) {
							FDialog.error(m_WindowNo, form, "Error", "Only Drafted order can be completed. "
									+ " App order :"+salesOrdertmp+""
									+ "<br> DocStatus = "+docStatus);
							return;
						}
					}
					MUser user=new MUser(Env.getCtx(),AD_User_ID, null);
					int M_Warehouse_ID= warehouse_ID;
					M_PriceList_ID=priceList_ID;
					AD_Org_ID=orgDoc_ID;
					int C_BPartner_ID=bp_ID;
					
					boolean IsSOTrx=true;
					MBPartner mBPartner=new MBPartner(Env.getCtx(),C_BPartner_ID, null);
					boolean isSalesOrderCreated=false;
					String salesOrderDocNo_str="";
					
					MOrder mOrder=new MOrder(Env.getCtx(), 0, trx.getTrxName());
					mOrder.setDescription("App Order : "+T_SalesOrder_ID+"|"+truckNo);
					
					mOrder.setIsSOTrx(IsSOTrx);
					mOrder.setBPartner(mBPartner);
					mOrder.setDocAction (mOrder.DOCACTION_Complete);
					
					//==========by ayesha
					if(ProductType.toLowerCase().equals("doc")) {
						mOrder.setC_DocTypeTarget_ID(1000031); //Credit Order
						mOrder.setC_DocType_ID(1000031);
					}
					else {
						//==========end by ayesha
						mOrder.setC_DocTypeTarget_ID(C_DocType_ID);
						mOrder.setC_DocType_ID(C_DocType_ID);
					}
					
					mOrder.setIsApproved(true);
					mOrder.setAmountRefunded(Env.ZERO);
					mOrder.setAmountTendered(Env.ZERO);
					mOrder.setInvoiceRule(mOrder.INVOICERULE_AfterDelivery);
					mOrder.setCopyFrom("N");
					mOrder.setDeliveryRule(mOrder.DELIVERYRULE_Availability); 
					int C_ConversionType_ID=114;
					mOrder.setC_ConversionType_ID(C_ConversionType_ID);
					//mOrder.setC_DocType_ID(C_DocType_ID);
					mOrder.setM_Warehouse_ID(M_Warehouse_ID);
					mOrder.setAD_Org_ID(AD_Org_ID);
					mOrder.setDateOrdered(orderdate);
					mOrder.setDateAcct(orderdate);
					mOrder.setDatePromised(orderdate);
					mOrder.setSalesRep_ID(AD_User_ID);
					mOrder.setM_PriceList_ID(M_PriceList_ID); 
					mOrder.set_ValueOfColumn("T_SalesOrder_ID", T_SalesOrder_ID); //mOrder.setT_SalesOrder_ID(T_SalesOrder_ID);
					mOrder.setC_Activity_ID(activity_ID);
					
					boolean isSaveSO=mOrder.save();
					int mSalesOrderId=mOrder.get_ID();
					
					if(!isSaveSO)
					{
						info=info+"<br> <font color=red size=3>SalesOrder Not Saved . T_SalesOrder_ID :"+T_SalesOrder_ID+" ";
						isCommit=false;
					}
					else
					{
						String sms="";
						isSalesOrderCreated=true;
						mSalesOrderId=mOrder.get_ID();
						
						if(salesOrderDocNo_str.equals(""))
							salesOrderDocNo_str=mOrder.getDocumentNo();
						else
							salesOrderDocNo_str=salesOrderDocNo_str+","+mOrder.getDocumentNo();
						
						global_Info="Order: "+salesOrderDocNo_str;
					}
					if(isSalesOrderCreated && isCommit==true){
						int LineNo=10;
		
						ArrayList OrderLinelist=getSalesOrderLine_android(T_SalesOrder_ID);
						BigDecimal lineNetAmt=Env.ZERO;
		
						
						for(int j=0;j<OrderLinelist.size() && isCommit==true;j++){
							Vector orderline_1 = (Vector)OrderLinelist.get(j);
			
							int T_SalesOrderLine_ID = (Integer)orderline_1.get(0);
							//int M_Product_ID = (Integer)orderline_1.get(1);
							//BigDecimal qtyOrdered = (BigDecimal)orderline_1.get(2);
							//X_T_SalesOrderLine tsl=new X_T_SalesOrderLine(Env.getCtx(), T_SalesOrderLine_ID, trx.getTrxName());
							
							Vector torderline=getSalesOrderLine_android(T_SalesOrder_ID,T_SalesOrderLine_ID);							
							int salesOrderLine_ID=(Integer)torderline.get(0);
							String productid=(String)torderline.get(1);
							int M_Product_ID=(Integer)torderline.get(2);
							String ProductName =(String)torderline.get(3);
							String uom =(String)torderline.get(4);
							BigDecimal line_qtyordered=(BigDecimal)torderline.get(5);
							BigDecimal line_confirmedqty=(BigDecimal)torderline.get(6);
							BigDecimal line_price=(BigDecimal)torderline.get(7);
							
							MProduct mp=new MProduct(Env.getCtx(),M_Product_ID, null);

							String description = "";
							
							if(isCommit == true && line_confirmedqty.compareTo(Env.ZERO) > 0)
							{
								//============by ayesha
								
								if(ProductType.toLowerCase().equals("doc")) {
									
									int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
									int M_Locator_ID = getLocator(M_Warehouse_ID,trx.getTrxName());
									//Timestamp DateTrx = orderdate;
									
									if(M_Locator_ID <= 0) {
										info=info+"<br> <font color=red size=3>SalesOrder Not Saved . "
												+ "T_SalesOrder_ID :"+T_SalesOrder_ID+", Locator not found ";
										isCommit=false;
									}
									MOrderLine mOrderLine=null;
									boolean isSave_SalesOrderLine=false;
									if(isCommit) {
										PreparedStatement pstmt = null;
										int createdLine = 0;
										//Attempt 2: try to give the discount from the non selling attribute
										/*added to select m_attributesetinstance,Jan21,2019,priyanka*/
										boolean dataFound = false;
										String sql = "";
										MPriceList PriceList = new MPriceList(Env.getCtx(),priceList_ID , trx.getTrxName());
										MProduct MP = new MProduct(Env.getCtx(),M_Product_ID , trx.getTrxName());
										if(PriceList.getName().contains("_NextDay") && MP.getM_AttributeSet_ID() > 0)
										{	
											 sql =  " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
													" (coalesce(s.qtyonhand,0)) AS QtyAvailable " +
													" FROM M_StorageOnhand s " +
													" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
													" WHERE " +
													" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
													" AND s.AD_Client_ID= " +AD_Client_ID+
													" AND s.AD_Org_ID=" +AD_Org_ID+
													" AND (coalesce(s.qtyonhand,0))> 0 "
													+ " AND LENGTH(split_part(asi.description,'_',7))=10 "+ //std cost" +
													" AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = (select ('"+orderdate.toString()+"'::date -1)::date) "+
													" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
											
										}
										else if(PriceList.getName().contains("Special") && MP.getM_AttributeSet_ID() > 0)
										{	
											sql =  " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
													" (coalesce(s.qtyonhand,0)) AS QtyAvailable " +
													" FROM M_StorageOnhand s " +
													" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
													" WHERE " +
													" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
													" AND s.AD_Client_ID= " +AD_Client_ID+
													" AND s.AD_Org_ID=" +AD_Org_ID+
													" AND (coalesce(s.qtyonhand,0))> 0 " +
													 " AND LENGTH(split_part(asi.description,'_',7)) =10 "+ //std cost
													" AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = (select ('"+orderdate.toString()+"'::date -2)::date) "+
													" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
											
										}
										/*New block added by priyanka(March6,2019) to check storage for non attribute product*/
										else if(MP.getM_AttributeSet_ID() == 0)
										{
											sql = "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
												  "(coalesce(s.qtyonhand,0)) AS QtyAvailable " +
												  " FROM M_StorageOnhand s " +
												  " WHERE " +
												  " s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
												  " AND s.AD_Client_ID= " +AD_Client_ID+
												  " AND s.AD_Org_ID=" +AD_Org_ID+
												  " AND (coalesce(s.qtyonhand,0))> 0 " +
												  " ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,QtyAvailable ASC";
										}
										else 
										{
											sql =  " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
													" (coalesce(s.qtyonhand,0)) AS QtyAvailable " +
													" FROM M_StorageOnhand s " +
													" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
													" WHERE " +
													" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
													" AND s.AD_Client_ID= " +AD_Client_ID+
													" AND s.AD_Org_ID=" +AD_Org_ID+
													" AND (coalesce(s.qtyonhand,0))> 0 " +
													 " AND LENGTH(split_part(asi.description,'_',7)) =10 "+ //std cost
													" AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = to_date('"+orderdate+"','YYYY-MM-DD') "+ //(select 
													" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
											
										}
										
										
										
										/**Blocked by priyanka/
										/*
										String sql = "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
											"(coalesce(s.qtyonhand,0)) AS QtyAvailable " +
											" FROM M_Storage s " +
											" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
											" WHERE " +
											" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
											" AND s.AD_Client_ID= " +AD_Client_ID+
											" AND s.AD_Org_ID=" +AD_Org_ID+
											" AND (coalesce(s.qtyonhand,0))> 0 " +
											" ORDER BY s.M_Product_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
										*/
										
										System.out.println("sql ::"+sql);
										pstmt = null;
										ResultSet rs= null;
										try
										{
											//int LineNo=0;
											pstmt = DB.prepareStatement (sql,  trx.getTrxName());
											rs = pstmt.executeQuery ();
											//int a=rs.getRow();
										//	boolean dataFound = false;
											while (rs.next ())
											{
												if(line_confirmedqty.compareTo(Env.ZERO) <= 0) //less equal
													break;
												int d_M_Product_ID = rs.getInt("M_Product_ID");
												int d_M_AttributeSetInstance_ID = rs.getInt("M_AttributeSetInstance_ID");
												BigDecimal d_discountableQty = rs.getBigDecimal(3);
												BigDecimal d_Qty = Env.ZERO;
												if( d_discountableQty.compareTo(line_confirmedqty) >= 0 ) //greater / equal
												{
													//Full Qty from this attribute
													d_Qty = line_confirmedqty;
												}
												else if( d_discountableQty.compareTo(line_confirmedqty) < 0 ) //less
												{
													//Partial Qty from this attribute
													d_Qty = d_discountableQty;
												}
												dataFound = true;
												/** Create a new MOrderLine from Non selling (but in stock) attribute*/
												mOrderLine=new MOrderLine(mOrder);
												mOrderLine.setAD_Org_ID(AD_Org_ID);
												mOrderLine.setM_Product_ID(M_Product_ID);
												mOrderLine.setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
												mOrderLine.setQty(d_Qty);
												mOrderLine.setLine(LineNo);
												mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
												
												mOrderLine.setPrice(line_price);
												mOrderLine.setPriceActual(line_price);
												mOrderLine.setPriceList(line_price);
												mOrderLine.setPriceLimit(line_price);
												mOrderLine.set_ValueOfColumn("T_SalesOrderLine_ID", salesOrderLine_ID); //mOrderLine.setT_SalesOrderLine_ID(salesOrderLine_ID);
												
												isSave_SalesOrderLine=mOrderLine.save();
												if(!isSave_SalesOrderLine)
												{
													System.out.println("SO Line not saved yyy");
													info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
													"The reason May be:"+Msg.translate(Env.getCtx() ,mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
													isCommit=false;
												}
												else
												{
													//Get LineNetAmt for Header Update
													lineNetAmt=mOrderLine.getLineNetAmt();
													grandTotal=grandTotal.add(lineNetAmt);
													LineNo +=10;
													line_confirmedqty = line_confirmedqty.subtract(mOrderLine.getQtyEntered());
													createdLine +=1;
												}
											}
											if(dataFound == false)
											{
												//info=info+"\n<font color=red size=3>Error : Unable To Create Sales Order. Insufficient Inventory.\n"+"" +
													//	"Please check sales order date & price list.\n";
												//isSaveAll=false;
												
											}
											rs.close ();
											pstmt.close ();
											pstmt = null;
										}
										catch (Exception e)
										{
											isCommit=false;
											rs.close ();
											pstmt.close ();
											pstmt = null;
											log.log(Level.SEVERE, sql, e);
											info=info+"\n<font color=red size=3>Error : "+e.getMessage();
										}
										finally
										{
											if(rs!=null)
												rs=null;
											pstmt = null;
										}
										
										//============std cost
										
										pstmt = null;
										createdLine = 0;
										//Attempt 2: try to give the discount from the non selling attribute
										/*added to select m_attributesetinstance,Jan21,2019,priyanka*/
										
										if(PriceList.getName().contains("_NextDay") && MP.getM_AttributeSet_ID() > 0)
										{	
											 sql =  " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
													" (coalesce(s.qtyonhand,0)) AS QtyAvailable " +
													" FROM M_StorageOnhand s " +
													" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
													" WHERE " +
													" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
													" AND s.AD_Client_ID= " +AD_Client_ID+
													" AND s.AD_Org_ID=" +AD_Org_ID+
													" AND (coalesce(s.qtyonhand,0))> 0 " +
													" AND LENGTH(split_part(asi.description,'_',2)) =10 "+ //std cost
													" AND to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') = (select ('"+orderdate.toString()+"'::date -1)::date) "+
													" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
											
										}
										else if(PriceList.getName().contains("Special") && MP.getM_AttributeSet_ID() > 0)
										{	
											sql =  " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
													" (coalesce(s.qtyonhand,0)) AS QtyAvailable " +
													" FROM M_StorageOnhand s " +
													" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
													" WHERE " +
													" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
													" AND s.AD_Client_ID= " +AD_Client_ID+
													" AND s.AD_Org_ID=" +AD_Org_ID+
													" AND (coalesce(s.qtyonhand,0))> 0 " +
													" AND LENGTH(split_part(asi.description,'_',2)) =10 "+ //std cost
													" AND to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') = (select ('"+orderdate.toString()+"'::date -2)::date) "+
													" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
											
										}
										/*New block added by priyanka(March6,2019) to check storage for non attribute product*/
										/*else if(MP.getM_AttributeSet_ID() == 0)
										{
											sql = "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
												  "(coalesce(s.qtyonhand,0)) AS QtyAvailable " +
												  " FROM M_StorageOnhand s " +
												  " WHERE " +
												  " s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
												  " AND s.AD_Client_ID= " +AD_Client_ID+
												  " AND s.AD_Org_ID=" +AD_Org_ID+
												  " AND (coalesce(s.qtyonhand,0))> 0 " +
												  " ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,QtyAvailable ASC";
										}*/
										else 
										{
											sql =  " SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
													" (coalesce(s.qtyonhand,0)) AS QtyAvailable " +
													" FROM M_StorageOnhand s " +
													" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
													" WHERE " +
													" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
													" AND s.AD_Client_ID= " +AD_Client_ID+
													" AND s.AD_Org_ID=" +AD_Org_ID+
													" AND (coalesce(s.qtyonhand,0))> 0 " +
													" AND LENGTH(split_part(asi.description,'_',2)) =10 "+ //std cost
													" AND to_date(split_part(asi.description,'_',2), 'YYYY-MM-DD') = to_date('"+orderdate+"','YYYY-MM-DD') "+ //(select 
													" ORDER BY s.M_Product_ID,s.M_AttributeSetInstance_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
											
										}
										
										
										
										/**Blocked by priyanka/
										/*
										String sql = "SELECT s.M_Product_ID,s.M_AttributeSetInstance_ID," +
											"(coalesce(s.qtyonhand,0)) AS QtyAvailable " +
											" FROM M_Storage s " +
											" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
											" WHERE " +
											" s.M_Locator_ID = "+M_Locator_ID+" AND s.M_Product_ID= " +M_Product_ID+
											" AND s.AD_Client_ID= " +AD_Client_ID+
											" AND s.AD_Org_ID=" +AD_Org_ID+
											" AND (coalesce(s.qtyonhand,0))> 0 " +
											" ORDER BY s.M_Product_ID,(split_part(asi.description,'_',1)) ASC,QtyAvailable ASC";
										*/
										
										System.out.println("sql ::"+sql);
										pstmt = null;
										 rs= null;
										try
										{
											//int LineNo=0;
											pstmt = DB.prepareStatement (sql, trx.getTrxName());
											rs = pstmt.executeQuery ();
											//int a=rs.getRow();
										//	boolean dataFound = false;
											while (rs.next ())
											{
												if(line_confirmedqty.compareTo(Env.ZERO) <= 0) //less equal
													break;
												int d_M_Product_ID = rs.getInt("M_Product_ID");
												int d_M_AttributeSetInstance_ID = rs.getInt("M_AttributeSetInstance_ID");
												BigDecimal d_discountableQty = rs.getBigDecimal(3);
												BigDecimal d_Qty = Env.ZERO;
												if( d_discountableQty.compareTo(line_confirmedqty) >= 0 ) //greater / equal
												{
													//Full Qty from this attribute
													d_Qty = line_confirmedqty;
												}
												else if( d_discountableQty.compareTo(line_confirmedqty) < 0 ) //less
												{
													//Partial Qty from this attribute
													d_Qty = d_discountableQty;
												}
												dataFound = true;
												/** Create a new MOrderLine from Non selling (but in stock) attribute*/
												mOrderLine=new MOrderLine(mOrder);
												mOrderLine.setAD_Org_ID(AD_Org_ID);
												mOrderLine.setM_Product_ID(M_Product_ID);
												mOrderLine.setM_AttributeSetInstance_ID(d_M_AttributeSetInstance_ID);
												mOrderLine.setQty(d_Qty);
												mOrderLine.setLine(LineNo);
												mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
												//mOrderLine.setC_Tax_ID(tax_select_ID);
												mOrderLine.setPrice(line_price);
												mOrderLine.setPriceActual(line_price);
												mOrderLine.setPriceList(line_price);
												mOrderLine.setPriceLimit(line_price);
												mOrderLine.set_ValueOfColumn("T_SalesOrderLine_ID", salesOrderLine_ID); //mOrderLine.setT_SalesOrderLine_ID(salesOrderLine_ID);
												
												isSave_SalesOrderLine=mOrderLine.save();
												if(!isSave_SalesOrderLine)
												{
													System.out.println("SO Line not saved yyy");
													info=info+"\n<font color=red size=3>Error : SalesOrder :"+salesOrderDocNo_str+ "(Line Not Saved) Not Completed.\n"+"" +
													"The reason May be:"+Msg.translate(Env.getCtx(),mOrder.getProcessMsg())+"\n Please Contact System Admin\n";
													isCommit=false;
												}
												else
												{
													//Get LineNetAmt for Header Update
													lineNetAmt=mOrderLine.getLineNetAmt();
													grandTotal=grandTotal.add(lineNetAmt);
													LineNo +=10;
													line_confirmedqty = line_confirmedqty.subtract(mOrderLine.getQtyEntered());
													createdLine +=1;
												}
											}
										/*	if(dataFound == false)
											{
												info=info+"\n<font color=red size=3>Error : Unable To Create Sales Order. Insufficient Inventory.\n"+"" +
														"Please check sales order date & price list.\n";
												isSaveAll=false;
												
											}
											*/
											rs.close ();
											pstmt.close ();
											pstmt = null;
										}
										catch (Exception e)
										{
											isCommit=false;
											rs.close ();
											pstmt.close ();
											pstmt = null;
											log.log(Level.SEVERE, sql, e);
											info=info+"\n<font color=red size=3>Error : "+e.getMessage();
										}
										finally
										{
											if(rs!=null)
												rs=null;
											pstmt = null;
										}
										if(dataFound == false)
										{
											info=info+"\n<font color=red size=3>Error : Unable To Create Sales Order. Insufficient Inventory.\n"+"" +
													"Please check sales order date & price list.\n";
											isCommit=false;
											
										}
										
									}
									
								}else {
								//end
									
									MOrderLine mOrderLine=null;
									boolean isSave_SalesOrderLine=false;
									mOrderLine=new MOrderLine(mOrder);
									mOrderLine.setAD_Org_ID(AD_Org_ID);
									mOrderLine.setM_Product_ID(M_Product_ID);
									mOrderLine.setM_AttributeSetInstance_ID(0);
									mOrderLine.setQty(line_confirmedqty);
									mOrderLine.setLine(LineNo);
									mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
									//mOrderLine.setC_Tax_ID(tax_select_ID);
									mOrderLine.setPrice(line_price);
									mOrderLine.setPriceActual(line_price);
									mOrderLine.setPriceList(line_price);
									mOrderLine.setPriceLimit(line_price);
									mOrderLine.set_ValueOfColumn("T_SalesOrderLine_ID", salesOrderLine_ID); // mOrderLine.setT_SalesOrderLine_ID(salesOrderLine_ID);
									isSave_SalesOrderLine=mOrderLine.save();
									int mSalesOrderLineId = mOrderLine.get_ID();
											
									if(!isSave_SalesOrderLine)
									{
										isCommit=false;
										info=info+" <br> <font color=red size=3>Error : SalesOrder Line Not Saved .Product : "+mp.getValue()+", T_SalesOrder_ID :"+T_SalesOrder_ID+" ";
									}
									else
									{
										LineNo +=10;
										mOrderLine.setDescription("Order ID:"+mOrder.getC_Order_ID()+"- line:"+mOrderLine.get_ID()+"/ Automatic save from Android sales order | "+T_SalesOrderLine_ID);
										lineNetAmt=mOrderLine.getLineNetAmt();
										grandTotal=grandTotal.add(lineNetAmt);
										description = "OrderLineID " + mSalesOrderLineId;  
									}
								
								}
								
								
							}
						}					
					}
					
					if(isCommit==true && mOrder != null)
					{	
						mOrder.setGrandTotal(grandTotal);	
						mOrder.setDocAction(MOrder.DOCACTION_Complete);
						boolean isProcessed=false;
						//isProcessed=mOrder.processIt(MOrder.DOCACTION_Complete); //=======blocked by ayesha
						 //=======by ayesha
						if(ProductType.toLowerCase().equals("doc"))
							isProcessed=mOrder.processIt(MOrder.DOCACTION_Complete);
						else
							isProcessed = true;
						//end
						
						if(isProcessed){
							if(!mOrder.save())
							{	
								isCommit=false;
								info=info+"<br> <font color=red size=3>Error : SalesOrder Not Saved . T_SalesOrder_ID :"+T_SalesOrder_ID+" ";
							}
							else{
								myRemote = java.sql.DriverManager.getConnection(URL,db_user,db_password);
								myRemote.setAutoCommit(false);

						      	if(myRemote != null)
								{
									String sql = " Update T_SalesOrder set erp_docno='"+mOrder.getDocumentNo()+"',grandtotal="+mOrder.getGrandTotal()+
											" , C_Order_ID = "+mOrder.getC_Order_ID()+", docstatus='CO'"+
											" where docstatus='DR' and T_SalesOrder_ID = "+T_SalesOrder_ID;
								
									pstmt1 = myRemote.prepareStatement(sql.toString());
									int a=pstmt1.executeUpdate();
									
									if(a<=0){
										isCommit=false;
										info=info+" <br> T_SalesOrder not updated. T_SalesOrder_ID :"+T_SalesOrder_ID+"";
									}
								}
							}							
						}
						else{
							isCommit=false;
							info=info+"<br><font color=red size=3>Error : SalesOrder Not Completed . T_SalesOrder_ID :"+T_SalesOrder_ID+"";
						}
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
					 orderList=getSalesOrder_android(); 
						
					addOrder();
					
					for(int i=0;i<orderList.size();i++){
						Vector orderLine=(Vector)orderList.get(i);
						addOrderLine(orderLine);
					}
					
					 FDialog.info(m_WindowNo, form, "Message", info + "\n" +global_Info + " Created Order : " + createdOrder);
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
					FDialog.error(m_WindowNo, form, "Message", info  + "Not Created Order : " + notCreatedOrder+e1.getMessage());

				}	   
			}	   

			//}	
			//}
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
				
				try {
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
			//===========Added on 2022-10-02 by Shusmita
			Textbox truckNoBox=(Textbox)truckNoList.get(i);
			//truckNoBox.setReadonly(!isSelectionSelected((Checkbox)m_selectionList.get(i)));
			//===End
		}
		/*
		for (int i = 0; i < deleteList.size(); i++)
		{
			if (source == deleteList.get(i))
			{
				m_selectionList.add((Checkbox)m_selectionList.get(i));
				deleteList.remove(i);
				
			}
			
		}
		*/
	}
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList deleteList = new ArrayList();
	private void addOrderLine (Vector line)
	{
		productColRow =productRows.newRow();
		
		int salesOrdertmp=(Integer)line.get(0);
		int userID = (Integer)line.get(1);
		String bpValue=(String)line.get(2);
		Timestamp date=(Timestamp)line.get(3);
		String paymentMode=(String)line.get(4);
		BigDecimal grandtotal=(BigDecimal)line.get(5);
		int bp_ID=(Integer)line.get(6);
		int activity_ID=(Integer)line.get(7);
		int warehouse_ID=(Integer)line.get(8);
		int org_ID=(Integer)line.get(9);
		String isConfirmed=(String)line.get(10);
		String truckNo=(String)line.get(11);

		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		MUser user=new MUser(Env.getCtx(),userID, null);
		//X_T_SalesOrder tso= new X_T_SalesOrder(Env.getCtx(),salesOrdertmp, null);
		MActivity ac = new MActivity(Env.getCtx(),activity_ID, null);
		MWarehouse wh = new MWarehouse(Env.getCtx(),warehouse_ID, null);
		MOrg org = new MOrg(Env.getCtx(),org_ID, null);
		
		//if(tso.isConfirmed())
		//	productColRow.setStyle("border-width:0.1px;background:#8cb3d9");

		
		productColRow.appendCellChild(new Label(""+salesOrdertmp),2);
		productColRow.appendCellChild(new Label(""+user.getValue()),2);
		productColRow.appendCellChild(new Label(bpValue),2);
		productColRow.appendCellChild(new Label(""+date),2);
		productColRow.appendCellChild(new Label(""+org.getName()),4);
		productColRow.appendCellChild(new Label(""+wh.getName()),4);
		productColRow.appendCellChild(new Label(paymentMode),2);
		productColRow.appendCellChild(new Label(ac.getName()),2);
		//productColRow.appendCellChild(new Label(truckNo),2);
		
		//===========Added on 2022-10-02 by Shusmita
		Textbox truckNoBox=new Textbox();
		truckNoBox.setValue(truckNo);
		productColRow.appendCellChild(truckNoBox,4);
		truckNoBox.setWidth("98%");
		truckNoList.add(truckNoBox);
		truckNoBox.setReadonly(true);
		//===========End on 2022-10-02 by Shusmita

		Button detailBtn = new Button("Order Detail");
		detailBtn.setTooltiptext("Press this button to see and edit order lines.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:98%;font-size:12px;font-weight:bold;color:#380000");
		if(isConfirmed != null && isConfirmed.equals("Y")) //====tso.isConfirmed()
			detailBtn.setStyle("height: 10px; width:98%;font-size:12px;font-weight:bold;color:green");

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
					
					line.add(rs.getInt(1));
					//line.add(rs.getInt(2));
					//line.add(rs.getBigDecimal(3));
					
					tsalesOrderLinelist.add(line);
	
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
				if(rs != null) {
					rs.close();
					rs = null;
				}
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
	
	private Vector getSalesOrder_android(int T_SalesOrder_ID) 
	{
		Vector line = new Vector();

		String dd1 = null;
		String dd2 = null;    
		String sql = " ";
				
		sql = " Select T_SalesOrder_ID,AD_User_ID,bp.value,dateordered,ts.ProductType"
				+ ",ts.grandtotal,bp.C_BPartner_ID ,ts.C_Activity_ID"
				//+ ",ts.M_Warehouse_ID,ts.AD_Org_ID"
				//==========Added by Shusmita on 2022-09-27
				+ ",case when ts.isConfirmed = 'Y' then erp_warehouse_ID else ts.M_Warehouse_ID end as wh_ID"
				+ ",case when ts.isConfirmed = 'Y' then AD_OrgDoc_ID else ts.AD_Org_ID end as org_ID "
				//=====End
				+ ",ts.isConfirmed"
				+ ", PriceListType,ts.M_PriceList_ID,AD_OrgDoc_ID,ts.docstatus,ts.truckno  " +
			    " from 	T_SalesOrder ts "+
			    " join C_BPartner bp on (bp.C_BPartner_ID=ts.chemistID::numeric) "+
				" join AD_User us on (us.AD_User_ID = ts.userid::numeric) "+
				" where ts.docstatus='DR' and erp_docno is null and us.isActive='Y'"+
				" and ts.T_SalesOrder_ID = "+T_SalesOrder_ID+

				" order by T_SalesOrder_ID ";
		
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
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getString(3));
					line.add(rs.getTimestamp(4));
					line.add(rs.getString(5));
					line.add(rs.getBigDecimal(6));
					line.add(rs.getInt(7));
					line.add(rs.getInt(8));
					line.add(rs.getInt(9));
					line.add(rs.getInt(10));
					line.add(rs.getString(11));
					line.add(rs.getString(12));
					line.add(rs.getInt(13));
					line.add(rs.getInt(14)); //AD_Org_Doc_ID
					line.add(rs.getString(15));
					line.add(rs.getString(16));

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
				if(rs != null) {
					rs.close();
					rs = null;
				}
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
		
		return line;
	} 
	
	private Vector getSalesOrderLine_android(int salesOrder_ID,int salesOrderLine_ID) 
	{
		Vector line = new Vector();

		String dd1 = null;
		String dd2 = null;    
		String sql = " ";
				
		sql = " Select T_SalesOrderLine_ID,productid,M_Product_ID,product_name,uom,qtyordered,confirmedqty,price "+
			  " from T_SalesOrderLine "+
			  " where T_SalesOrder_ID = "+salesOrder_ID+
			  " and T_SalesOrderLine_ID = "+salesOrderLine_ID+
			  " order by T_SalesOrderLine_ID ";
		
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
					line.add(rs.getInt(1));
					line.add(rs.getString(2));
					line.add(rs.getInt(3));
					line.add(rs.getString(4));
					line.add(rs.getString(5));
					line.add(rs.getBigDecimal(6));
					line.add(rs.getBigDecimal(7));
					line.add(rs.getBigDecimal(8));	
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
				if(rs != null) {
					rs.close();
					rs = null;
				}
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
		
		return line;
	}
	
	//===============by ayesha
	private int getLocator(int m_Warehouse_ID, String trxname) {		
		int loc_ID =0;		
		String sql = "  select m_locator_ID\n" + 
					"from m_locator \n" + 
					"where m_warehouse_id ="+m_Warehouse_ID+"\n" + 
					"	and isactive ='Y' and isintransit ='N'\n" + 
					"order by isdefault desc";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, trxname);
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	loc_ID =rs.getInt(1);
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        }         
        return loc_ID;
	}
	//end

}