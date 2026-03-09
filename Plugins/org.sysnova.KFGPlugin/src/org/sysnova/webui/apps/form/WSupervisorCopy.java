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
 * @work- This form is for assigning Territory Officer of KFG			*
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      25-05-2015								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MSalesRegion;
import org.compiere.model.X_T_SupervisorAssignment;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_Job;
import org.sysnova.webui.factory.SupervisorCopy;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


public class WSupervisorCopy extends SupervisorCopy implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	

	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WSupervisorCopy.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[]  BPList;
	Row LeaveColRow=null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	private Groupbox grpSelectProd1 = new Groupbox();
	Panel assignedEmpListPanel = new Panel();
	
	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow=null;
	
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_deleteList = new ArrayList();
	private ArrayList m_assignedDeleteList = new ArrayList();
	private ArrayList assignedTOList = new ArrayList();
	ArrayList saveList = new ArrayList();
	
	boolean isEntered=false;
	private String info="";

	Trx trx = null;
	
	Label periodLabel=new Label("Copy From Period");
	private Listbox periodField = new Listbox();
	
	Label periodToLabel=new Label("Copy To Period");
	private Listbox periodToField = new Listbox();
	
	Label orgLabel=new Label("Organization");
	Listbox orgField=new Listbox();
		
	int C_PeriodTo_ID=0;	
	int C_Period_ID=0;	
	int salesOffice_ID=0;
	int territory_ID=0;
	int terrOfficer_ID=0;
	int hr_job_id=0;
	
	public WSupervisorCopy()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);

			Caption caption1 = new Caption("Already Assigned Officer");
			grpSelectProd1.setStyle("height:70%;width:97%;position:absolute;overflow:auto");
			form.appendChild(grpSelectProd1);
			grpSelectProd1.appendChild(caption1);
			grpSelectProd1.setVisible(true);	

			confirmPanel.setStyle("height:20%;width:90%;top:91%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");		
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}

	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	/*
	@Override
	protected void initForm() {
		// TODO Auto-generated method stub
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);

			Caption caption1 = new Caption("Already Assigned Officer");
			grpSelectProd1.setStyle("height:70%;width:97%;position:absolute;overflow:auto");
			form.appendChild(grpSelectProd1);
			grpSelectProd1.appendChild(caption1);
			grpSelectProd1.setVisible(true);	

			confirmPanel.setStyle("height:20%;width:90%;top:91%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");		
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}*/

	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
	}

	private void createSelectionPanel ()
	{
		Caption caption = new Caption("ASO");
		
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
		
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setWidth("100px");
		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		for (int i = 0; i < PeriodKeyNamePair.length; i++)
		{
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
		periodLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(periodLabel.rightAlign(),1);
		row1.appendCellChild(periodField,1);
		periodField.addEventListener(Events.ON_SELECT, this);
		
		periodToField.setRows(1);
		periodToField.setMold("select");
		periodToField.setWidth("100px");

			
		periodToLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(periodToLabel.rightAlign(),1);
		row1.appendCellChild(periodToField,1);
		periodToField.addEventListener(Events.ON_SELECT, this);
			
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();

	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source == periodField)
		{
			C_Period_ID=0;
			ListItem listPeriod = periodField.getSelectedItem();
			Object periodFieldValue =null;
			KeyNamePair periodFieldKeyNamePair = null;	
			periodToField.removeAllItems();
			
			if (listPeriod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				periodFieldValue= periodFieldKeyNamePair.getKey();
				C_Period_ID=Integer.valueOf( periodFieldValue+"").intValue();	
				if (C_Period_ID > 0)
				{
					KeyNamePair[] PeriodKeyNamePair1 = getPeriodTo();
					for (int i = 0; i < PeriodKeyNamePair1.length; i++)
					{
						periodToField.appendItem(PeriodKeyNamePair1[i].getName(), PeriodKeyNamePair1[i]);
					}
					
					assignedTOList=getAssignedASO_List();
					addAlreadyAssignedBPList();
				}
			}
		}	
		
		else if(source == periodToField)
		{
			C_PeriodTo_ID=0;
			ListItem listPeriod = periodToField.getSelectedItem();
			Object periodFieldValue =null;
			KeyNamePair periodFieldKeyNamePair = null;	
			
			if (listPeriod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				periodFieldValue= periodFieldKeyNamePair.getKey();
				C_PeriodTo_ID=Integer.valueOf( periodFieldValue+"").intValue();	
				
				//==Added by shusmita on 2021-04-20
				MPeriod pr= new MPeriod (Env.getCtx(),C_PeriodTo_ID,null);
	    		
	    		if(getProcessedPeriod(C_PeriodTo_ID) > 0) {
	    			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period to : "+pr.getName()+". Data can not be changed."
	    					+ " Please select another period.");  
	    			C_Period_ID=0;
	    			periodField.setValue(null);
					return;
	    		}
	    		//====End
				
				if(C_PeriodTo_ID > 0){
					if(isAlreadyHasRecord()){
						FDialog.error(m_WindowNo, form, "Error", "There is already record for this period." +
								"If you want to copy new data to this period then all old data will be removed.");
					}
				}
			}
		}
		
		else if (source instanceof Checkbox || source instanceof Radio)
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

	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"SELECT C_Period_ID,p.name,periodno,yr.fiscalyear  FROM  C_Period p " 
				+" join C_Year yr on (yr.C_Year_ID= p.C_Year_ID)"
				+" WHERE p.AD_Client_ID="+AD_Client_ID
				+" order by yr.fiscalyear,periodno ";	
				
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getPeriodTo()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"SELECT C_Period_ID,p.name,periodno,yr.fiscalyear  FROM  C_Period p " 
				+" join C_Year yr on (yr.C_Year_ID= p.C_Year_ID)"
				+" WHERE p.AD_Client_ID="+AD_Client_ID+" and p.C_Period_ID != "+C_Period_ID
				+" order by yr.fiscalyear,periodno ";	
				
		return DB.getKeyNamePairs(sql, true);
	}
	
	private ArrayList getAssignedASO_List(){
		
		ArrayList assignedASO_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql = ""
				+"Select T_SupervisorAssignment_ID,sr.name as region,so.name as salesOffice,st.name as territory,tbp.name as territoryOfficer " 
				+" from T_SupervisorAssignment sp "
			 	+" left join C_SalesRegion sr on (sr.C_SalesRegion_ID=sp.region_id) "
			 	+" left join AD_Org so on (sp.salesOffice_ID=so.AD_Org_ID) "
			 	+" left join C_SalesRegion st on (st.C_SalesRegion_ID=sp.territory_id) "
			 	+" left join C_BPartner tbp on (tbp.C_BPartner_ID=sp.terrOfficer_ID) "
				+" where sp.ad_client_id = "+AD_Client_ID
				+" and c_period_id= "+C_Period_ID
			 	+" order by region,salesOffice,territory,territoryOfficer "
				 ;
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				assignedASO_List.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return assignedASO_List;
	}
	
	private boolean isAlreadyHasRecord(){
		
		boolean isAssigned=false;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql = ""
				+"Select max(T_SupervisorAssignment_ID) " 
				+" from T_SupervisorAssignment sp "
				+" where sp.ad_client_id = "+AD_Client_ID
				+" and c_period_id= "+C_PeriodTo_ID

				 ;
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				int spID=rs.getInt(1);
				if(spID > 0)
					isAssigned=true;
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return isAssigned;
	}
	
	public void  addAlreadyAssignedBPList()
	{
		
		if(m_assignedDeleteList.size() != 0)
		{
			m_assignedDeleteList.clear();
		}
		if(assignedEmpListPanel !=null)
		{
			assignedEmpListPanel.getChildren().clear();
		}
		if(assignedEmpRow != null)
		{
			assignedEmpRow.getChildren().clear();
		}
		
		if(assignedEmpRows !=null)
		{
			assignedEmpRows.getChildren().clear();
		}
		if(assignedTOList.size() > 0){

			assignedEmpRow = assignedEmpRows.newRow();
	
			/*Label t=new Label("Remove");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendChild(t);
			
			t=new Label("Period ");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendChild(t);*/
	
			Label t=new Label("Region ");
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendCellChild(t,1);
			
			t=new Label("Sales Office ");
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendCellChild(t,1);
	
			t=new Label("Territory"); 
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendCellChild(t,1);
			
			t=new Label("Territory Officer");
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendCellChild(t,1);
			
		/*	t=new Label("RSM");
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendChild(t);	
			
			t=new Label("Layer CSO");
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendChild(t);	
			
			t=new Label("Fish CSO");
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendChild(t);	
			
			t=new Label("SalesManager");
			t.setStyle("font-weight:bold;color:#666699");
			assignedEmpRow.appendChild(t);	*/
			
			grpSelectProd1.setVisible(true);
			grpSelectProd1.appendChild(assignedEmpListPanel);
			//assignedEmpListPanel.setStyle("overflow:auto");
			assignedEmpListPanel.appendChild(assignedEmpLayout);
			
		}
		int oldSalesOffice_id=0;
		int oldRegion_id=0;

		for(int i=0;i<assignedTOList.size();i++){

			int t_supervisor_id = ((Integer)assignedTOList.get(i));
			
			X_T_SupervisorAssignment supervisor=new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,null);
	
			assignedEmpRow =assignedEmpRows.newRow();
						
			/*Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.setImage("/images/DeleteSelection16.png");
			db.addActionListener(this);	
			m_assignedDeleteList.add(db);
			assignedEmpRow.appendChild(db);
			
			MPeriod pr=new MPeriod (Env.getCtx(),C_Period_ID,null);
			Label period = new Label(pr.getName());
			assignedEmpRow.appendChild(period);*/
			
			MSalesRegion rg=new MSalesRegion(Env.getCtx(),supervisor.getregion_ID(),null);
			Label region = new Label("");
			assignedEmpRow.appendCellChild(region,1);
			
			if(oldRegion_id != supervisor.getregion_ID()){
				region.setValue(rg.getName());
				oldRegion_id=supervisor.getregion_ID();
			}
			else
				region.setValue("");
			
			MOrg so=new MOrg(Env.getCtx(),supervisor.getsalesOffice_ID(),null);
			Label soffice = new Label("");
			assignedEmpRow.appendCellChild(soffice,1);
			
			if(oldSalesOffice_id != supervisor.getsalesOffice_ID()){
				soffice.setValue(so.getName());
				oldSalesOffice_id=supervisor.getsalesOffice_ID();
			}
			else
				soffice.setValue("");
			
			MSalesRegion tr=new MSalesRegion(Env.getCtx(),supervisor.getterritory_ID(),null);
			Label territory = new Label(tr.getName());
			assignedEmpRow.appendCellChild(territory,1);
			
			MBPartner terrOff =new MBPartner(Env.getCtx(),supervisor.getterrOfficer_ID(),null);
			Label terrOfficer = new Label(terrOff.getName());
			assignedEmpRow.appendCellChild(terrOfficer,1);			
			
		/*	MBPartner rsm =new MBPartner(Env.getCtx(),supervisor.getRSM_ID(),null);
			Label rsml = new Label(rsm.getName());
			assignedEmpRow.appendChild(rsml);	
			
			MBPartner lcs =new MBPartner(Env.getCtx(),supervisor.getlayerCSO_ID(),null);
			Label lcso = new Label(lcs.getName());
			assignedEmpRow.appendChild(lcso);	
			
			MBPartner fcs =new MBPartner(Env.getCtx(),supervisor.getFishCSO_ID(),null);
			Label fcso = new Label(fcs.getName());
			assignedEmpRow.appendChild(fcso);	
			
			MBPartner sm =new MBPartner(Env.getCtx(),supervisor.getSalesManager_ID(),null);
			Label sml = new Label(sm.getName());
			assignedEmpRow.appendChild(sml);	*/

			/*int AD_Column_ID = 2893;
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
			bpartnerSearch.addValueChangeListener(this);
			bpartnerSearch.setValue(supervisor.getterrOfficer_ID());
			assignedEmpRow.appendChild(bpartnerSearch.getComponent());*/		
		}			
	}
	
private int getProcessedPeriod (int periodID){
		
		int period_ID=0;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
		
		String sql = "Select C_Period_ID from C_Period pr "
				+ "where pr.C_Period_ID="+periodID
				+ " and exists(select 1 from t_bp_incentive inc where inc.c_period_id = "+periodID+") ";

				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				period_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return period_ID;
	}
	
	private void isCheck()
	{
		boolean isAtLeastOneSelected=false;
		String msg = "Do you want to save ?";
		
		if(C_Period_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period From Which You Want To Copy. ");
			return;
		}
		if(C_PeriodTo_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period To Which You Want To Copy. ");
			return;
		}
		else{
			if(isAlreadyHasRecord()){
				msg="There is already record for this period." +
						"If you want to copy new data to this period then all old data will be removed.</br>" +
						" Do you still want to Save ? ";
			}
		}
		//====Added by Shusmita on 2021-04-20 to check the incentive processed for selected period or not
		MPeriod pr= new MPeriod (Env.getCtx(),C_PeriodTo_ID,null);
		
		if(getProcessedPeriod(C_PeriodTo_ID) > 0) {
			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period to : "+pr.getName()+". Data can not be changed."
					+ " Please select another period.");
			return;
		}
		//====End

		if(assignedTOList != null && assignedTOList.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		
	/*	boolean ask=FDialog.ask(m_WindowNo, form,msg);
		if(ask)
		{	
			cmd_save();
		}
	*/
		try {
			FDialog.ask(m_WindowNo, form,msg, new Callback<Boolean>() {
				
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
		
		X_T_SupervisorAssignment supervisorAssignment = null;
		Boolean IsSave = false;
		Boolean IsCommit = true;
		
		if(assignedTOList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try
		{
			trx = Trx.get(Trx.createTrxName("WSupervisorCopy"), true);
			System.out.println("WSupervisorCopy.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
				if(isAlreadyHasRecord()){
					String sql=" Delete from T_SupervisorAssignment where C_Period_ID="+C_PeriodTo_ID;
					int no = DB.executeUpdate(sql, trx.getTrxName());	
					if(no == -1)
					{
						IsCommit=false;
					}
				}
  				if(assignedTOList != null && assignedTOList.size() >0)
				{
  					for(int i=0;i<assignedTOList.size() && (IsCommit == true);i++)
  					{
  						
  						int supervisor_id = ((Integer)assignedTOList.get(i));
  						X_T_SupervisorAssignment csupervisor = new X_T_SupervisorAssignment(Env.getCtx(),supervisor_id,null);

  						supervisorAssignment = new X_T_SupervisorAssignment(Env.getCtx(),0,trx.getTrxName());

  						supervisorAssignment.setC_Period_ID(C_PeriodTo_ID);
  						supervisorAssignment.setregion_ID(csupervisor.getregion_ID());
  						supervisorAssignment.setsalesOffice_ID(csupervisor.getsalesOffice_ID());
  						supervisorAssignment.setterritory_ID(csupervisor.getterritory_ID());
  						supervisorAssignment.setterrOfficer_ID(csupervisor.getterrOfficer_ID());
  						supervisorAssignment.setRSM_ID(csupervisor.getRSM_ID());
  						supervisorAssignment.setlayerCSO_ID(csupervisor.getlayerCSO_ID());
  						supervisorAssignment.setFishCSO_ID(csupervisor.getFishCSO_ID());
  						supervisorAssignment.setSalesManager_ID(csupervisor.getSalesManager_ID());
  						supervisorAssignment.setGM_ID(csupervisor.getGM_ID());
  						
  						//===Added by Shusmita on 2024-02-15
  						supervisorAssignment.setsmFishCSO_ID(csupervisor.getsmFishCSO_ID());
  						supervisorAssignment.setsmLayerCSO_ID(csupervisor.getsmLayerCSO_ID());
  						supervisorAssignment.setgmFishCSO_ID(csupervisor.getgmFishCSO_ID());
  						supervisorAssignment.setgmLayerCSO_ID(csupervisor.getgmLayerCSO_ID());
  						//===End by Shusmita on 2024-02-15

						IsSave = supervisorAssignment.save();
						if (IsSave == false)
	    				{
							IsCommit=false;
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
				info = "Transaction Rolled Back.Could not save.";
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
	
	private String delete_supervisor( int supervisor_id ) {
		
		Boolean IsSave = false;
		Boolean IsCommit = true;
		Trx trxDelete=null;
		String deleteMsg="";
		
		try
		{
			trxDelete = Trx.get(Trx.createTrxName("WKfgTerrOfficerAssignmentDelete"), true);
			System.out.println("WKfgTerrOfficerAssignment.java=====trxDelete.getTrxName()::"+trxDelete.getTrxName());
			System.out.println("IsTransaction Active: "+trxDelete.isActive());		      	
			trxDelete.start();
	      	if(trxDelete.isActive())
			{
	      		X_T_SupervisorAssignment supervisorAssignment = new X_T_SupervisorAssignment(Env.getCtx(),supervisor_id,trxDelete.getTrxName());
				IsSave = supervisorAssignment.delete(true,trxDelete.getTrxName());
				if (IsSave == false)
				{
					IsCommit=false;
				}	    					
			}
	      	if (IsCommit == true)
			{
	      		trxDelete.commit();
	      		deleteMsg = "";
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				deleteMsg = "Transaction Rolled Back.Could not delete.";
				try{
					trxDelete.rollback();
				}
				catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
				}
			}			
		}
		catch(Exception e)
		{
			e.printStackTrace();
			deleteMsg = "Transaction Rolled Back.Could not delete.";
			try{
				trxDelete.rollback();
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());			
		}
		finally
		{
			if(trxDelete != null)
		     {
				trxDelete.close();
				trxDelete = null;
		     }
		}
		
		return deleteMsg;
	}
	//================= End delete sales target entry =============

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
		
		for (int i = 0; i < m_deleteList.size(); i++)
		{
			if (source == m_deleteList.get(i))
			{
				if(isSelectionSelected(source))
				{
					/*boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want to Delete");
					if(ask){
							saveList.remove(i);
					}
					else{
						Checkbox cb=(Checkbox)m_deleteList.get(i);
						cb.setSelected(false);
					}*/
					int loc =i;
					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Delete", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										
											saveList.remove(loc);
									}
									else{
										Checkbox cb=(Checkbox)m_deleteList.get(loc);
										cb.setSelected(false);
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
				}
			}
		}		
		
		for (int i = 0; i < m_assignedDeleteList.size(); i++)
		{
			if (source == m_assignedDeleteList.get(i))
			{
				if(isSelectionSelected(source))
				{
				/*	boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want to Delete");
					if(ask){
						int supervisor_id=(Integer)assignedTOList.get(i);
						String msg_delete=delete_supervisor(supervisor_id);
						if(msg_delete != ""){
							FDialog.info(m_WindowNo, form, msg_delete);
						}
						else{
							FDialog.info(m_WindowNo, form, "Deleted Successfully");
							assignedTOList.remove(i);
						}				
					}
					else{
						Checkbox cb=(Checkbox)m_assignedDeleteList.get(i);
						cb.setSelected(false);
					}
				*/	
					int loc=i;
					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Delete", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										int supervisor_id=(Integer)assignedTOList.get(loc);
										String msg_delete=delete_supervisor(supervisor_id);
										if(msg_delete != ""){
											FDialog.info(m_WindowNo, form, msg_delete);
										}
										else{
											FDialog.info(m_WindowNo, form, "Deleted Successfully");
											assignedTOList.remove(loc);
										}				
									
										
									}else{
										Checkbox cb=(Checkbox)m_assignedDeleteList.get(loc);
										cb.setSelected(false);
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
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
}
