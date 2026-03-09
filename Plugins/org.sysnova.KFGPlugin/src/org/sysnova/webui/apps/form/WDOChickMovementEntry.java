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

/************************************************************************
 * 																		*
 * @work- This form is for giving Sales Target entry of ASO in specific *
 *        period and region.                                            *	
 * 								                                        *
 * 																		*
 * @author Rakesh Bose										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      05-04-2015								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Properties;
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
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.DOChickMovementEntry;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.compiere.model.X_T_DOC_HSMovement;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WDOChickMovementEntry extends DOChickMovementEntry implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WKfgSalesTarget.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[]  BPList;
	Row LeaveColRow=null;
	
	Grid productLayout = new Grid();
	Grid productHeaderLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Rows productHeaderRows = productHeaderLayout.newRows();
	Row productRow=null;
	
	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	Panel HeaderPanel = new Panel();
	
	private Label dateLabel = new Label("Date From ");
	private WDateEditor dateField = new WDateEditor();
	
	private Label dateLabel1 = new Label("Date To ");
	private WDateEditor dateField1 = new WDateEditor();
	
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_deleteList = new ArrayList();
	
	ArrayList BreederList =new ArrayList();
	ArrayList SalesOfficeList =new ArrayList();
	
	boolean isEntered=false;
	private String info="";
	ArrayList saveList = new ArrayList();

	Trx trx = null;
		
	Label periodLabel=new Label("SalesOffice/Farm");
	private Listbox periodField = new Listbox();
	
	private WEditor periodField1;
	
	//dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date From"));
	//dateLabel1.setText(Msg.getMsg(Env.getCtx(), "Date To"));

	Label regionLabel=new Label("Sales Region");
	private Listbox regionField = new Listbox();
	
	Label tperiodLabel=new Label("Bring Data From Period : ");
	Label tperiodField=new Label(" ");
	
	Label orgLabel=new Label("Organization");
	Listbox orgField=new Listbox();
	
	Button addBtn=null;
	
	int C_Region_ID=0;
	int C_Period_ID=0;	
	int oldSalesOffice_id=0;
	int copyperiodID=0;
	Timestamp From_Date = null;
	Timestamp To_Date = null;
	int Org_ID=0;
	int orgID1=0;
	Timestamp date1 = null;
	String name = null;
	int M_Product_ID=0;

	
	public WDOChickMovementEntry()
	{
		// TODO Auto-generated method stub
				Env.setContext(Env.getCtx(), m_WindowNo, "", "");
				try
				{
					confirmPanel = new ConfirmPanel(true);
					dynParameter();
					createSelectionPanel();
					form.appendChild(grpSelectionPanel);
//					this.appendChild(grpSelectProd);
					form.appendChild(HeaderPanel);
					form.appendChild(EmpListPanel);
					grpSelectProd.setVisible(false);
					grpSelectProd.setStyle("height:74%;overflow:auto;width:98%");

					form.appendChild(confirmPanel);
					form.setBorder("normal");
				
				}
				catch(Exception e)
				{
					log.log(Level.SEVERE, "", e);
				}	
	}

	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//periodField = new WTableDirEditor ("AD_Org_ID", false, false, true, "SalesOffice");
		dateField = new WDateEditor("Date", false, false, true, "Date From");
		dateField1 = new WDateEditor("Date1", false, false, true, "Date To");


	}

	private void createSelectionPanel ()
	{
		Caption caption = new Caption("SalesOffice And Date");
		
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();	
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date From"));
		dateLabel1.setText(Msg.getMsg(Env.getCtx(), "Date To"));
				
		KeyNamePair[] PeriodKeyNamePair = getSalesOffice();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setWidth("200px");

		for (int i = 0; i < PeriodKeyNamePair.length; i++)
		{
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
		
		periodLabel.setStyle("font-weight: bold;color:#666699");	
		row1.appendCellChild(periodLabel.rightAlign(),1);
		row1.appendCellChild(periodField,2);
		periodField.addEventListener(Events.ON_SELECT, this);
		
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this);
		row1.appendCellChild(dateLabel1.rightAlign(),1);
		row1.appendCellChild(dateField1.getComponent(),2);
		dateField1.addValueChangeListener(this);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		//Object source = e.getTarget();

		To_Date = (Timestamp) dateField1.getValue();
		From_Date = (Timestamp) dateField.getValue();
		if (name.equals("Date"))
		{
			if (To_Date !=null & From_Date !=null) {
				addBPList();
			}
		}
		else if (name.equals("Date1"))
		{
			if (To_Date !=null & From_Date !=null) {
				addBPList();
			}
		}
			
		
	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();

		if(source == periodField){
			Org_ID=0;
			ListItem listitemProject = periodField.getSelectedItem();
			Object periodFieldvalue =null;
			KeyNamePair projectFieldKeyNamePair = null;
			if (listitemProject != null)
			{
				projectFieldKeyNamePair = (KeyNamePair)listitemProject.getValue();
				periodFieldvalue= projectFieldKeyNamePair.getKey();
				Org_ID=Integer.valueOf( periodFieldvalue+"").intValue();
			}

		}
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}		
	}
	
	private KeyNamePair[] getSalesOffice()
	{
		String sql = ""
				+"select oi.ad_org_id,o.name from ad_orgtype ot "
				+ " join ad_orginfo oi on (oi.ad_orgtype_id = ot.ad_orgtype_id) "
				+ " join ad_org o on (oi.ad_org_id = o.ad_org_id)  "
				+ " where ( ot.ad_orgtype_id in (1000008,1000002,1000003,1000005) "
				+ " or  ot.ad_orgtype_id in (select ad_orgtype_id from ad_orgtype where name ilike '%Contract Broiler Farming%')"
				+ " or   o.AD_Org_ID = 1000107" //by ayesha (Srabon Poultry)
				+ ") "
				+ " order by o.name ";
				
		return DB.getKeyNamePairs(sql, true);
	}
		
	
	public ArrayList getDateBreedQuantity(Timestamp From_Date, Timestamp To_Date)
	{
		ArrayList data=new ArrayList();
		String sql = ""+
					 " select distinct h.dateacct,pro.m_product_id,case when pro.value =  '370000A' then 'IR-A' "
					 + " when pro.value =  '370000BP' then 'IR-BP' "
					 + " when pro.value =  '310000A' then 'COBB-A' "
					 + " when pro.value =  '310000BP' then 'COBB-BP' "
					 + " when pro.value =  '275000A' then 'PIRF-A' "
					 + " when pro.value =  '275000BP' then 'PIRF-BP' "
					 + " when pro.value =  '276000A' then 'PIRM-A' "
					 + " when pro.value =  '276000BP' then 'PIRM-BP' "
					 + " when pro.value =  '380000A' then 'IRFF-A' "
					 + " when pro.value =  '380000BP' then 'IRFF-BP' "
					 //============by ayesha@11Dec22
					 + " when pro.value =  '350000A' then 'Sasso A' "
					 + " when pro.value =  '350000BP' then 'SASSO BP' "
					 + " when pro.value =  '340000A' then 'ROSS A' "
					 + " when pro.value =  '340000BP' then 'ROSS BP' "
					 //end
					 + " else pro.name end as name "
					 + "from t_hatcheryforecast h "
					 + "join t_hatcheryforecastline hr on (h.t_hatcheryforecast_id = hr.t_hatcheryforecast_id) "
					 + "join ad_org o on (o.ad_org_id = hr.ad_org_id)  "
					 + "join m_product pro on (pro.m_product_id = hr.m_product_id) "
					 + " where h.dateacct::date between '" +From_Date + 
					   " ' and  '"+To_Date+"'" ;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getTimestamp(1));
				line.add(rs.getInt(2)); 
				line.add(rs.getString(3)); 
		     
				data.add(line);
				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return data;
	}
	public ArrayList getHatchery(Timestamp From_Date, Timestamp To_Date )
	{
		ArrayList data1=new ArrayList();
		String sql = ""+
					 " select distinct o.ad_org_id,o.name  "
					 + " from t_hatcheryforecast h  "
					 + "join t_hatcheryforecastline hr on (h.t_hatcheryforecast_id = hr.t_hatcheryforecast_id)  "
					 + "join ad_org o on (o.ad_org_id = hr.ad_org_id)  "
					 + " where h.dateacct::date between '" +From_Date + 
					   " ' and '"+To_Date+"' "
					   		+ " and o.name not like '%Contract Broiler%' " // cbf 
							+ " and o.name not like '%CBF%' " // cbf
						+ " and o.name like '%Hatchery%' " // by ayesha@11dec22
					   		+ " order by o.name"  ;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			int count = 0;
			while(rs.next()){				                                          				                				     
				data1.add(rs.getInt(1));
				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		finally {
			try {	
				if (rs!=null)
				{
					rs.close();
					rs=null;
				}
				if (pstmt!=null)
				{
					pstmt.close();
					pstmt=null;
				}
			}catch (Exception e) {
				// TODO: handle exception
			}
		}
		return data1;
	}
 		
	public void  addBPList()
	{
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}
		if(m_deleteList.size() != 0)
		{
			m_deleteList.clear();
		}
		if(saveList.size() != 0)
		{
			saveList.clear();
		}
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		if(productHeaderRows !=null)
		{
			productHeaderRows.getChildren().clear();
		}
		if(LeaveColRow !=null)
		{
			LeaveColRow.getChildren().clear();
		}
		
		
		SalesOfficeList.clear();
		BreederList.clear();
		
		LeaveColRow = productHeaderRows.newRow();
		productRow =productRows.newRow();
		
		Label t=new Label("Select");
		Label t1=new Label("Select");
		LeaveColRow.appendCellChild(t,1);
		productRow.appendCellChild(t1,1);
		t.setStyle("font-weight: bold;color:#666699");
		t1.setStyle("font-weight: bold;color:#666699");
				
		t=new Label("Date");
		t1=new Label("Date");
		LeaveColRow.appendCellChild(t,3);
		productRow.appendCellChild(t1,3);
		t.setStyle("font-weight: bold;color:#666699");
		t1.setStyle("font-weight: bold;color:#666699");
		t=new Label("Breed ");
		t1=new Label("Breed ");
		LeaveColRow.appendCellChild(t,2);
		productRow.appendCellChild(t1,2);
		t.setStyle("font-weight: bold;color:#666699");
		t1.setStyle("font-weight: bold;color:#666699");
		
		SalesOfficeList=getHatchery(From_Date, To_Date);
		
		for(int i=0;i<SalesOfficeList.size();i++){
			orgID1=(Integer)SalesOfficeList.get(i);
			MOrg org=new MOrg(Env.getCtx(),orgID1,null);
			t=new Label(org.getName());
			t1=new Label(org.getName());
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,2);
			productRow.appendCellChild(t1,2);
			
		}
		LeaveColRow.setStyle("background-color:#cecece;");
		LeaveColRow.setHeight("60px");
		BreederList=getDateBreedQuantity(From_Date, To_Date);
		
		for(int i=0;i<BreederList.size();i++)
		{
			Vector line =(Vector) BreederList.get(i);
			date1 = (Timestamp) line.get(0);
			String string  = date1.toString();
			String output = string.substring(0, 10);
			name = (String) line.get(2);
			M_Product_ID = (Integer) line.get(1);
			addDisplay(M_Product_ID,date1,name,output);
		}

		
//		grpSelectProd.setVisible(true);
//		grpSelectProd.appendChild(EmpListPanel);
		HeaderPanel.appendChild(productHeaderLayout);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:68%;width:100%;overflow:auto;");
		HeaderPanel.setStyle("height:60px;width:100%;overflow-y:hidden;");
			
	}


	private void addDisplay(int M_Product_ID,Timestamp date1,String name,String output)
	{			
		productRow =productRows.newRow();
		LeaveColRow = productHeaderRows.newRow();
		//productRow.setHeight("0px");
		Checkbox slnoLabel = new Checkbox();
		Checkbox slnoLabel1 = new Checkbox();
		LeaveColRow.appendCellChild(slnoLabel1,1);
		productRow.appendCellChild(slnoLabel,1);
		slnoLabel.setWidth("width:20px;");
		slnoLabel1.setWidth("width:20px;");
		m_selectionList.add(slnoLabel);
		
		Label Date = new Label(""+output);
		Date.setWidth("width:50px;");
		Label Date1 = new Label(""+output);
		LeaveColRow.appendCellChild(Date1,3);
		productRow.appendCellChild(Date,3);
		
		Label salesOffice = new Label(""+name);
		salesOffice.setWidth("width:40px;");
		Label salesOffice1 = new Label(""+name);
		LeaveColRow.appendCellChild(salesOffice1,2);
		productRow.appendCellChild(salesOffice,2);
		
		SalesOfficeList=getHatchery(From_Date, To_Date);
		
		ArrayList NewSaveList = new ArrayList();
		for(int i=0;i<SalesOfficeList.size();i++)
		{
			orgID1=(Integer)SalesOfficeList.get(i);
			MOrg org=new MOrg(Env.getCtx(),orgID1,null);
			
			int hatchery_ID=(Integer)SalesOfficeList.get(i);
			Textbox quanity = new Textbox();
			Textbox quanity1 = new Textbox();
			LeaveColRow.appendCellChild(quanity1,2);
			productRow.appendCellChild(quanity,2);
			quanity.setWidth("50px");
			quanity1.setWidth("50px");
			quanity1.setReadonly(true);
			quanity.setValue("0");
			quanity.setTooltiptext(org.getName());
			Vector line = new Vector();			
			line.add(date1);
			line.add(hatchery_ID);
			line.add(quanity);
			line.add(M_Product_ID);
			NewSaveList.add(line);
		}
		saveList.add(NewSaveList);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);			
	}
	
	private void isCheck()
	{
		boolean isAtLeastOneSelected=false;
		
		if(From_Date == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select FromDate.");
			return;
		}
		if(Org_ID <= 0 ){
			FDialog.error(m_WindowNo, form, "Error", "Please Select SalesOffice/Hatchery.");
			return;
		}
		if(To_Date == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select ToDate.");
			return;
		}
		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}
		//Boolean atLeastOneSelected=false;
		for(int i=0;i<saveList.size();i++){

			if(isSelectionSelected(m_selectionList.get(i))){
				isAtLeastOneSelected=true;
				ArrayList productLine=(ArrayList)saveList.get(i);
					for(int j=0;j<productLine.size();j++){
						Vector line=(Vector)productLine.get(j);
						Timestamp dateacct=(Timestamp)line.get(0);
						int orgFrom=(Integer)line.get(1);
						BigDecimal quantity=Env.ZERO;
						int productID=(Integer)line.get(3);
						MProduct mp=new MProduct(Env.getCtx(),productID,null);
						MOrg org=new MOrg(Env.getCtx(),orgFrom,null);
						//quantity = new BigDecimal((String)((Textbox)productLine.get(2)).getValue());
						try{
							quantity = new BigDecimal((String)((Textbox)line.get(2)).getValue());
						}
						catch(Exception e){
							FDialog.error(m_WindowNo, form, "Error", "Enter a valid qty for Product : "+mp.getValue()+"-"+mp.getName()+" of Hatchery : "+org.getName());
							return;
						}
					
					//BigDecimal quantity = new BigDecimal((String)((Textbox)productLine.get(2)).getValue());
					}
			}
		}
		if(!isAtLeastOneSelected){
			FDialog.error(m_WindowNo, form, "Error", "No Line is selected.");
			return;
		}
		
		
		
		try {
			FDialog.ask(m_WindowNo, form," Do you want to save ?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								cmd_save();
							} 
							catch (Exception e) {
							// TODO: handle exception
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	
	

	private void cmd_save() {
		// TODO Auto-generated method stub
		
		X_T_DOC_HSMovement DocMovement = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;
		
		if(From_Date == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select FromDate.");
			return;
		}
		if(To_Date == null){
			FDialog.error(m_WindowNo, form, "Error", "Please Select ToDate.");
			return;
		}
		if(Org_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select SalesOffice/Hatchery.");
			return;
		}
		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try
		{
			trx = Trx.get(Trx.createTrxName("kfgSalesTarget"), true);
			System.out.println("WkfgSalesTarget.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
  				if(saveList != null && saveList.size() >0)
				{
  					for(int i=0;i<saveList.size();i++)
  						if(isSelectionSelected(m_selectionList.get(i))){
  						ArrayList productLine=(ArrayList)saveList.get(i);
  						for(int j=0;j<productLine.size();j++){
			
  						Vector line=(Vector)productLine.get(j);
  						Timestamp dateacct=(Timestamp)line.get(0);
  						int orgFrom=(Integer)line.get(1);
  						BigDecimal quantity=Env.ZERO;
  						int productID=(Integer)line.get(3);
  						MProduct mp=new MProduct(Env.getCtx(),productID,null);
  						MOrg org=new MOrg(Env.getCtx(),orgFrom,null);
  						try{
						    quantity = new BigDecimal((String)((Textbox)line.get(2)).getValue());
  						}
  						catch(Exception e){
  							quantity = Env.ZERO;
  						}
  						
  						
						
  						if (quantity.compareTo(BigDecimal.ZERO) > 0)
  						{
  							DocMovement = new X_T_DOC_HSMovement(Env.getCtx(),0,trx.getTrxName());
  							DocMovement.setOrgFrom_ID(orgFrom);
  							DocMovement.setOrgTo_ID(Org_ID);			
  							DocMovement.setAD_Org_ID(Org_ID);
  							DocMovement.setquantity(quantity);						
  							DocMovement.setMovementDate(dateacct);
  							DocMovement.setM_Product_ID(productID);
  							
  							IsSave = DocMovement.save();
  							if (IsSave == false)
  		    				{
  								IsCommit=false;
  		    				}
						}
						
						
	
  						}
  					}
				}
			}

	      	if (IsCommit == true)
			{
				trx.commit();
				info = "Save Successfully";
				FDialog.error(m_WindowNo, form, "Message", info);
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				try{
					trx.rollback();
					info = "Transaction Rolled Back.Could not save.";
					FDialog.error(m_WindowNo, form, "Message", info);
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
		}
	}

	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub
		//m_selectionList.clear();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
				if(selected == false)
				{
									
				}
			}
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
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
}
