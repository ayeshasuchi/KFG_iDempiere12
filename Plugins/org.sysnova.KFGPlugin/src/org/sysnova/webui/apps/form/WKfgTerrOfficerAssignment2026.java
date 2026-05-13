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
 * @version v 1.0      25-05-2015	
 * @Newly create Shanzida Nahid 	12-01-2026						        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.model.TSupervisorAssignmentExt;
import org.sysnova.model.X_T_BusinessType;
import org.sysnova.webui.factory.KfgTerrOfficerAssignment;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MSalesRegion;
import org.sysnova.model.X_T_SupervisorAssignment;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_Job;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

/*
unused packages

import java.util.StringTokenizer;
 * */

public class WKfgTerrOfficerAssignment2026 extends KfgTerrOfficerAssignment implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WKfgTerrOfficerAssignment2026.class);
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
	
	private ArrayList m_assignedUpdateList = new ArrayList(); //===added on 16-11-15
	private ArrayList m_assignedBpList = new ArrayList();    //===added on 16-11-15
	
	boolean isEntered=false;
	private String info="";

	Trx trx = null;
	
	Label periodLabel=new Label("Period");
	private Listbox periodField = new Listbox();
	
	Label regionLabel=new Label(" Sales Region");
	private Listbox regionField = new Listbox();
	
	Label salesOfficeLabel=new Label("Sales Office");
	private Listbox salesOfficeField = new Listbox();
	
	Label territoryLabel=new Label("Territory");
	private Listbox territoryField = new Listbox();
	
	private Label designationLabel = new Label("Designation ");
	private Listbox designationField = new Listbox();
	
	Label terrOfficerLabel=new Label("Territory Officer");
	private Listbox terrOfficerField = new Listbox();
	
	Label orgLabel=new Label("Organization");
	Listbox orgField=new Listbox();
	//=========Added by Shanzida on 12-01-2026=============
	Label businesstypeLabel=new Label("Business Type");
	private Listbox businesstypeField = new Listbox();
	int T_BusinessType_ID =0;
	private boolean isLoading = false;
	//======== 2026-01-12 ========	
	int C_Region_ID=0;
	int C_Period_ID=0;	
	int salesOffice_ID=0;
	int territory_ID=0;
	int terrOfficer_ID=0;
	int hr_job_id=0;
	
	private WSearchEditor bpartnerSearch = null;
	
	private WSearchEditor terrOffSearch = null;  //=====Shusmita on 14-01-2016
	
	public WKfgTerrOfficerAssignment2026()
	{
		// TODO Auto-generated method stub
				Env.setContext(Env.getCtx(), m_WindowNo, "", "");
				try
				{
					confirmPanel = new ConfirmPanel(true);
					confirmPanel.addActionListener(Events.ON_CLICK, this); //added 2026-02-19
					dynParameter();
					createSelectionPanel();
					form.appendChild(grpSelectionPanel);
					
					Caption caption = new Caption("Newly Assigned Officer");
					grpSelectProd.appendChild(caption);
					grpSelectProd.setVisible(true);
					grpSelectProd.setStyle("height:50%;overflow:auto;position:absolute;width:98%");
					form.appendChild(grpSelectProd);

					Caption caption1 = new Caption("Already Assigned Officer");
					grpSelectProd1.setStyle("height:20%;width:98%;top:70%;position:absolute");
					form.appendChild(grpSelectProd1);
					grpSelectProd1.appendChild(caption1);
					grpSelectProd1.setVisible(true);	

					confirmPanel.setStyle("height:10%;width:90%;top:91%;left:0%;position:absolute");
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
		
		//=====Shusmita on 14-01-2016
		//	int AD_Column_ID = getterrOffColumn_ID(); //1002550 terrOfficer_ID
			int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			terrOffSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
			terrOffSearch.addValueChangeListener(this);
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
		
		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setWidth("100px");

		for (int i = 0; i < PeriodKeyNamePair.length; i++)
		{
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
			
		periodLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(periodLabel.rightAlign(),1);
		row1.appendCellChild(periodField,2);
		periodField.addEventListener(Events.ON_SELECT, this);
		
		//=========2026-01-12 added by Shanzida===========	
		KeyNamePair[] businesstypeKeyNamePair = getBusinessType();
		businesstypeField.setRows(1);
		businesstypeField.setMold("select");
		businesstypeField.setWidth("150px");

		for (int i = 0; i < businesstypeKeyNamePair.length; i++)
		{
			businesstypeField.appendItem(businesstypeKeyNamePair[i].getName(), businesstypeKeyNamePair[i]);
		}	
		row1.appendCellChild(businesstypeLabel.rightAlign(), 1);
		businesstypeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(businesstypeField, 2);
		businesstypeField.addEventListener(Events.ON_SELECT, this);
		//==================
		
		KeyNamePair[] regionKeyNamePair = getRegion(""+T_BusinessType_ID);
		regionField.setRows(1);
		regionField.setMold("select");
		regionField.setWidth("130px");

		for (int i = 0; i < regionKeyNamePair.length; i++)
		{
			regionField.appendItem(regionKeyNamePair[i].getName(),regionKeyNamePair[i]);
		}
				
		regionLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(regionLabel.rightAlign(),1);
		row1.appendCellChild(regionField,2);
		regionField.addEventListener(Events.ON_SELECT, this);
		

		
		//=====Shusmita on 14-01-2016
		
		row1 = rows.newRow();	
		//row1.setSpans("1,3,1,3");
		//row1.setSpans("2,2,1,2");
		
		salesOfficeField.setRows(1);
		salesOfficeField.setMold("select");
		salesOfficeField.setWidth("220px");
				
		salesOfficeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(salesOfficeLabel.rightAlign(),1);
		row1.appendCellChild(salesOfficeField,2);
		salesOfficeField.addEventListener(Events.ON_SELECT, this);
		
		territoryField.setRows(1);
		territoryField.setMold("select");
		territoryField.setWidth("150px");
		
		territoryLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(territoryLabel.rightAlign(),1);
		row1.appendCellChild(territoryField,2);
		territoryField.addEventListener(Events.ON_SELECT, this);

		/*designationLabel.setStyle("font-weight: bold;color:#666699");
		KeyNamePair[] designationKeyNamePair = getDesignation();
		designationField.setRows(1);
		designationField.setMold("select");
		designationField.setWidth("350px");

		for (int i = 0; i < designationKeyNamePair.length; i++)
		{
			designationField.appendItem(designationKeyNamePair[i].getName(), designationKeyNamePair[i]);
		}	
		row1.appendChild(designationLabel.rightAlign());
		designationField.setEnabled(true);
		row1.appendChild(designationField);
		designationField.addEventListener(Events.ON_SELECT, this);	
		
		terrOfficerField.setRows(1);
		terrOfficerField.setMold("select");
		terrOfficerField.setWidth("370px");
		
		terrOfficerLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendChild(terrOfficerLabel.rightAlign());
		row1.appendChild(terrOfficerField);
		terrOfficerField.addEventListener(Events.ON_SELECT, this);*/
		
		terrOfficerLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(terrOfficerLabel.rightAlign(),1);
		row1.appendCellChild(terrOffSearch.getComponent(),2);	
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();

		Object value = e.getNewValue();
		//=====Shusmita on 14-01-2016
		if (name.equals("C_BPartner_ID"))
		{
			
			terrOfficer_ID=0;
			
			if(value !=null)
			{
				terrOffSearch.setValue(value);
				terrOfficer_ID = ((Integer)value).intValue();								
		
				if (terrOfficer_ID > 0)					
				{
					if(isAlreadyAssigned()){
						FDialog.error(m_WindowNo, form, "Error", "The selected Territory Officer is already assigned in this territory.");
						return;					
					}
					
					if(C_Period_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error", "Please select Period.");
						return;	
					}
					if(C_Region_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error", "Please select Region.");
						return;	
					}
					if(salesOffice_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error", "Please select SalesOffice.");
						return;	
					}
					if(territory_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error", "Please select Territory.");
						return;	
					}
					if(saveList != null && saveList.size() > 0){
						addDisplay();
					}
					else{
						addBPList();
						addDisplay();
					}
				}			
				
			}
			else{
				terrOffSearch.setValue(null);
			}
			
			
		}
		if (name.equals("terrOfficer_ID"))
		{
			Object value2=bpartnerSearch.getValue();

			if(value !=null)
			{
				bpartnerSearch.setValue(value);
				//m_C_BPartner_ID = ((Integer)value).intValue();
			}
			else{
				bpartnerSearch.setValue(value2);
			}
		}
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

			if (listPeriod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				periodFieldValue= periodFieldKeyNamePair.getKey();
				C_Period_ID=Integer.valueOf( periodFieldValue+"").intValue();
				//==Added by shusmita on 2021-04-20
				/*MPeriod pr= new MPeriod (Env.getCtx(),C_Period_ID,null);
	    		
	    		if(getProcessedPeriod(C_Period_ID) > 0) {
	    			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period to : "+pr.getName()+". Data can not be changed."
	    					+ " Please select another period.");  
	    			C_Period_ID=0;
	    			periodField.setValue(null);
					return;
	    		}*/
	    		//====End
				if (C_Period_ID > 0)
				{
					assignedTOList=getAssignedASO_List();
					addAlreadyAssignedBPList();
				}
			}
		}
		//2026-01-12 added by Shanzida
		else if (source == businesstypeField) {
			T_BusinessType_ID = 0;
			ListItem listbusinesstype = businesstypeField.getSelectedItem();
			Object businesstypeFieldValue = null;
			KeyNamePair businesstypeFieldKeyNamePair = null;

			if (listbusinesstype != null) {
				businesstypeFieldKeyNamePair = (KeyNamePair) listbusinesstype.getValue();
				businesstypeFieldValue = businesstypeFieldKeyNamePair.getKey();
				T_BusinessType_ID = Integer.valueOf(businesstypeFieldValue + "").intValue();
				
				if(T_BusinessType_ID >0)
				{
					KeyNamePair[] keyNamePairRe = getRegion(""+T_BusinessType_ID);
					regionField.removeAllItems();
					C_Region_ID=0;
					if (keyNamePairRe != null && keyNamePairRe.length > 1) {
						for (int i = 0; i < keyNamePairRe.length; i++)
						{
							regionField.appendItem(keyNamePairRe[i].getName(), keyNamePairRe[i]);
						}
					}
			    }
			}
		}
		//2026-01-03 end
		
		else if(source == regionField )
		{
			C_Region_ID=0;
			ListItem listRegion = regionField.getSelectedItem();
			Object regionFieldValue =null;
			KeyNamePair regionFieldKeyNamePair = null;	
			salesOfficeField.removeAllItems();
			territoryField.removeAllItems();
			terrOfficerField.clearSelection();
			designationField.clearSelection();
			
			if (listRegion != null)
			{
				regionFieldKeyNamePair = (KeyNamePair)listRegion.getValue();
				regionFieldValue= regionFieldKeyNamePair.getKey();
				C_Region_ID=Integer.valueOf( regionFieldValue+"").intValue();
				if (C_Region_ID > 0)
				{
					KeyNamePair[] salesOfficeKeyNamePair = getSalesOffice(C_Region_ID,T_BusinessType_ID);
					salesOfficeField.setRows(1);
					salesOfficeField.setMold("select");
						
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++)
					{
						salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
					}
				}													
			}			
		}
		
		else if(source == salesOfficeField)
		{
			salesOffice_ID=0;
			ListItem listRegion = salesOfficeField.getSelectedItem();
			Object salesOfficeFieldValue =null;
			KeyNamePair salesOfficeFieldKeyNamePair = null;	
			territoryField.removeAllItems();
			terrOfficerField.clearSelection();
			
			if (listRegion != null)
			{
				salesOfficeFieldKeyNamePair = (KeyNamePair)listRegion.getValue();
				salesOfficeFieldValue= salesOfficeFieldKeyNamePair.getKey();
				salesOffice_ID=Integer.valueOf( salesOfficeFieldValue+"").intValue();
				if (salesOffice_ID > 0)
				{
					KeyNamePair[] territoryKeyNamePair = getTerritory(C_Region_ID,salesOffice_ID,T_BusinessType_ID);
					territoryField.setRows(1);
					territoryField.setMold("select");
						
					for (int i = 0; i < territoryKeyNamePair.length; i++)
					{
						territoryField.appendItem(territoryKeyNamePair[i].getName(),territoryKeyNamePair[i]);
					}					
				}	
			}			
		}
		
		else if(source == territoryField )
		{
			territory_ID=0;
			ListItem listterritory = territoryField.getSelectedItem();
			Object territoryFieldValue =null;
			KeyNamePair territoryFieldKeyNamePair = null;	
			terrOfficerField.clearSelection();
			assignedTOList.clear();		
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
			
			if (listterritory != null)
			{
				territoryFieldKeyNamePair = (KeyNamePair)listterritory.getValue();
				territoryFieldValue= territoryFieldKeyNamePair.getKey();
				territory_ID=Integer.valueOf( territoryFieldValue+"").intValue();
				if (territory_ID > 0)
				{
					assignedTOList=getAssignedASO_List();
					addAlreadyAssignedBPList();
				}			
			}
		}
		
		else if(source == terrOfficerField )
		{
			terrOfficer_ID=0;
			ListItem listterrOfficer = terrOfficerField.getSelectedItem();
			Object terrOfficerFieldValue =null;
			KeyNamePair terrOfficerFieldKeyNamePair = null;	

			if (listterrOfficer != null)
			{
				terrOfficerFieldKeyNamePair = (KeyNamePair)listterrOfficer.getValue();
				terrOfficerFieldValue= terrOfficerFieldKeyNamePair.getKey();
				terrOfficer_ID=Integer.valueOf( terrOfficerFieldValue+"").intValue();
	
				if (terrOfficer_ID > 0)					
				{
					if(isAlreadyAssigned()){
						FDialog.error(m_WindowNo, form, "Error", "The selected Territory Officer is already assigned in this territory.");
						return;					
					}
					if(saveList != null && saveList.size() > 0){
						addDisplay();
					}
					else{
						addBPList();
						addDisplay();
					}
				}			
			}
		}
		
		else if(source == designationField )
		{
			ListItem listdesignation = designationField.getSelectedItem();
			Object designationFieldvalue =null;
			KeyNamePair designationFieldKeyNamePair = null;
			terrOfficerField.removeAllItems();

			if (listdesignation != null)
			{
				designationFieldKeyNamePair = (KeyNamePair)listdesignation.getValue();
				designationFieldvalue= designationFieldKeyNamePair.getKey();
				hr_job_id=Integer.valueOf( designationFieldvalue+"").intValue();
				if (hr_job_id > 0)
				{
					KeyNamePair[] terrOfficerKeyNamePair = getALLBPList(hr_job_id);

					for (int i = 0; i < terrOfficerKeyNamePair.length; i++)
					{
						terrOfficerField.appendItem(terrOfficerKeyNamePair[i].getName(),terrOfficerKeyNamePair[i]);						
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
	
	private KeyNamePair[] getRegion1()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"SELECT C_SalesRegion_ID,name  FROM  C_SalesRegion  " 
				+" WHERE isSummary='Y' and  isActive='Y'and AD_Client_ID="+AD_Client_ID
				+" order by name";					
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getSalesOffice(int C_SalesRegion_ID, int BusinessType_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+" Select 	distinct salesOffice_ID,sof.name as salesOffice  " 
				+" from 	T_SalesOfficeAssign so "
				+" join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID) "
				+" join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID) "
				+" WHERE so.isActive='Y'and so.AD_Client_ID="+AD_Client_ID+" and so.C_SalesRegion_ID="+C_SalesRegion_ID+" and sr.T_BusinessType_id = "+BusinessType_ID
				+" order by salesOffice";					
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getTerritory(int region_id,int salesOfficeID,int BusinessType_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = " Select  territory_ID,tr.name as territory   "+
					 " from 	T_SalesOfficeAssign so  "+
					 " join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID)  "+
					 " join C_SalesRegion tr on (so.territory_ID=tr.C_SalesRegion_ID)  "+
					 " join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID)  "+
					 " WHERE so.isActive='Y' and so.AD_Client_ID="+AD_Client_ID+" and salesOffice_ID= "+salesOfficeID+
					 " and so.C_SalesRegion_ID = "+region_id+" and tr.T_BusinessType_id = "+BusinessType_ID+
					 " order by territory ";					
		
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getDesignation()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"Select Distinct emp.hr_job_id,job.name as name from "
				+" hr_employee emp "
				+" join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+" join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID)"
				+" where dept.value='Sales' and job.isActive='Y' "
				+" and emp.ad_client_id = " +AD_Client_ID
				+" order by name" ;
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	private KeyNamePair[] getALLBPList (int hr_job_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"select cbp.C_BPartner_ID,cbp.value ||'-'||cbp.name  as name,job.value " 
			+" from "				
			+" hr_employee  as emp "
			+" join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID)"
			+" join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
			+" join c_bpartner as cbp on (cbp.c_bpartner_id = emp.c_bpartner_id )"
			+" where dept.value='Sales' and emp.hr_job_id="+hr_job_id  // and job.name like '%Sales Officer%'
			+" and cbp.isactive = (case when (Select servicedate from HR_History hstry where HR_Employee_ID = emp.HR_Employee_ID and type='R' and hstry.status='RN' and emp.isactive !='Y') is null "
			+"		  					then 'Y' else (Select case when (CURRENT_DATE <= (date_trunc('Day', hstry.servicedate) + INTERVAL '24 MONTH')::date) then 'N' end "  // removed by Shusmita on 26-01-2015 'extract(year from hstry.servicedate) = extract(year from CURRENT_DATE )' 
			+"			  from HR_History hstry where HR_Employee_ID = emp.HR_Employee_ID and type='R' and hstry.status='RN' and emp.isactive !='Y') end )"
			+" and emp.ad_client_id = " +AD_Client_ID
			+" order by cbp.name" ;
		
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	private ArrayList getAssignedASO_List(){
		
		ArrayList assignedASO_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql = ""
				+"Select T_SupervisorAssignment_ID from T_SupervisorAssignment "
				+" where ad_client_id = "+AD_Client_ID
				+" and region_id= "+C_Region_ID
				+" and salesOffice_id="+salesOffice_ID
				+" and territory_id= "+territory_ID
				+" and c_period_id= "+C_Period_ID
				+" and (T_BusinessType_id is null or T_BusinessType_id= "+T_BusinessType_ID+")" //2026-01-13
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
	
	private boolean isAlreadyAssigned(){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int supervisorAssignment_ID=0;
		boolean isAlreadyAssigned=false;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql = ""
				+"Select T_SupervisorAssignment_ID from T_SupervisorAssignment "
				+" where ad_client_id = "+AD_Client_ID
				+" and region_id= "+C_Region_ID
				+" and salesOffice_id="+salesOffice_ID
				+" and territory_id= "+territory_ID
				+" and terrOfficer_ID="+terrOfficer_ID
				+" and c_period_id= "+C_Period_ID
				//+" and (T_BusinessType_id is null or T_BusinessType_id= "+T_BusinessType_ID+")" //2026-01-13
				;
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				supervisorAssignment_ID=rs.getInt(1);
				if(supervisorAssignment_ID > 0){
					isAlreadyAssigned=true;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return isAlreadyAssigned;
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
		LeaveColRow = productRows.newRow();

		Label t=new Label("Remove");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);

		t=new Label("Period ");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		//2026-01-13
		t=new Label("Business Type");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Region ");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Sales Office ");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);

		t=new Label("Territory"); 
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Territory Officer");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Designation");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);		
		
		grpSelectProd.setVisible(true);
		EmpListPanel.setStyle("height:100%;width:98%;position:absolute;overflow:auto");

		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
			
	}
	
	private void addDisplay()
	{		
		productRow =productRows.newRow();
		productRow.setHeight("0px");
		
		Vector<Object> line = new Vector<Object>();
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
		db.addActionListener(this);	
		m_deleteList.add(db);
		productRow.appendCellChild(db,2);
		
		MPeriod pr=new MPeriod (Env.getCtx(),C_Period_ID,null);
		Label period = new Label(pr.getName());
		productRow.appendCellChild(period,2);
		
		//2026-01-13 
		X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(),T_BusinessType_ID,null);
		Label btype = new Label(bt.getName());
		productRow.appendCellChild(btype,2);
		
		MSalesRegion rg=new MSalesRegion(Env.getCtx(),C_Region_ID,null);
		Label region = new Label(rg.getName());
		productRow.appendCellChild(region,2);
		
		MOrg so=new MOrg(Env.getCtx(),salesOffice_ID,null);
		Label soffice = new Label(so.getName());
		productRow.appendCellChild(soffice,2);
		
		MSalesRegion tr=new MSalesRegion(Env.getCtx(),territory_ID,null);
		Label territory = new Label(tr.getName());
		productRow.appendCellChild(territory,2);
		
		MBPartner terrOff =new MBPartner(Env.getCtx(),terrOfficer_ID,null);
		Label terrOfficer = new Label(terrOff.getName());
		productRow.appendCellChild(terrOfficer,2);
		
		Label designation = new Label();
		productRow.appendCellChild(designation,2);
		if(hr_job_id > 0) {
			X_HR_Job desig =new X_HR_Job(Env.getCtx(),hr_job_id,null);
			designation.setValue(desig.getName());
		
		}
		
		line.add(C_Region_ID);
		line.add(salesOffice_ID);
		line.add(territory_ID);
		line.add(terrOfficer_ID);
		line.add(hr_job_id);
		line.add(C_Period_ID);
		line.add(T_BusinessType_ID);
		saveList.add(line);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);			
	}
	
	private void addDisplay1()
	{
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}
		if(m_deleteList.size() != 0)
		{
			m_deleteList.clear();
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
		if(LeaveColRow !=null)
		{
			LeaveColRow.getChildren().clear();
		}
		
		if(saveList.size() > 0)
		{
			LeaveColRow = productRows.newRow();

			Label t=new Label("Remove");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);

			t=new Label("Period ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			//2026-01-13
			t=new Label("Business Type");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			t=new Label("Region ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			t=new Label("Sales Office ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);

			t=new Label("Territory"); 
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			t=new Label("Territory Officer");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			t=new Label("Designation");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);		
			
			grpSelectProd.setVisible(true);
			EmpListPanel.setStyle("height:100%;width:98%;position:absolute;overflow:auto");

			grpSelectProd.appendChild(EmpListPanel);
			EmpListPanel.appendChild(productLayout);
		}
		
		for(int i=0;i<saveList.size();i++)
		{
			Vector productLine=(Vector)saveList.get(i);

			int regionID = ((Integer)productLine.get(0));
			int salesOfficeID = ((Integer)productLine.get(1));
			int terrtry_ID = ((Integer)productLine.get(2));
			int terrOff_ID = ((Integer)productLine.get(3));
			int job_id = ((Integer)productLine.get(4));
			int period_id = ((Integer)productLine.get(5));
			int BusinessType_ID  = ((Integer)productLine.get(6));
			productRow =productRows.newRow();
						
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
			db.addActionListener(this);	
			m_deleteList.add(db);
			productRow.appendCellChild(db,2);
			
			MPeriod pr=new MPeriod (Env.getCtx(),period_id,null);
			Label period = new Label(pr.getName());
			productRow.appendCellChild(period,2);
			
			X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(),BusinessType_ID,null);
			Label btype = new Label(bt.getName());
			productRow.appendCellChild(btype,2);
			
			MSalesRegion rg=new MSalesRegion(Env.getCtx(),regionID,null);
			Label region = new Label(rg.getName());
			productRow.appendCellChild(region,2);
			
			MOrg so=new MOrg(Env.getCtx(),salesOfficeID,null);
			Label soffice = new Label(so.getName());
			productRow.appendCellChild(soffice,2);
			
			MSalesRegion tr=new MSalesRegion(Env.getCtx(),terrtry_ID,null);
			Label territory = new Label(tr.getName());
			productRow.appendCellChild(territory,2);
			
			MBPartner terrOff =new MBPartner(Env.getCtx(),terrOff_ID,null);
			Label terrOfficer = new Label(terrOff.getName());
			productRow.appendCellChild(terrOfficer,2);
			
			X_HR_Job desig =new X_HR_Job(Env.getCtx(),job_id,null);
			Label designation = new Label(desig.getName());
			productRow.appendChild(designation);		
		}
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	public void  addAlreadyAssignedBPList()
	{
		
		if(m_assignedDeleteList.size() != 0)
		{
			m_assignedDeleteList.clear();
		}
		if(m_assignedBpList.size() != 0)
		{
			m_assignedBpList.clear();
		}
		if(m_assignedUpdateList.size() != 0)
		{
			m_assignedUpdateList.clear();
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
	
			Label t=new Label("Remove");
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,1);
			
			t=new Label("Period ");
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,2);
			
			//2026-01-13
			t=new Label("Business Type");
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,2);
	
			t=new Label("Region ");
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,2);
			
			t=new Label("Sales Office ");
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,2);
	
			t=new Label("Territory"); 
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,2);
			
			t=new Label("Territory Officer");
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,4);		
			
			t=new Label("Update");
			t.setStyle("font-weight: bold;color:#666699");
			assignedEmpRow.appendCellChild(t,1);
			
			grpSelectProd1.setVisible(true);
			assignedEmpListPanel.setStyle("height:100%;width:98%;position:absolute;overflow:auto");

			grpSelectProd1.appendChild(assignedEmpListPanel);
			assignedEmpListPanel.appendChild(assignedEmpLayout);
			
		}
		
		for(int i=0;i<assignedTOList.size();i++){

			int t_supervisor_id = ((Integer)assignedTOList.get(i));
			
			X_T_SupervisorAssignment supervisor=new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,null);
	
			assignedEmpRow =assignedEmpRows.newRow();
						
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
			db.addActionListener(this);	
			m_assignedDeleteList.add(db);
			assignedEmpRow.appendCellChild(db,1);
			
			MPeriod pr=new MPeriod (Env.getCtx(),C_Period_ID,null);
			Label period = new Label(pr.getName());
			assignedEmpRow.appendCellChild(period,2);
			
			X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(),T_BusinessType_ID,null);
			Label btype = new Label(bt.getName());
			assignedEmpRow.appendCellChild(btype,2);
			
			MSalesRegion rg=new MSalesRegion(Env.getCtx(),supervisor.getregion_ID(),null);
			Label region = new Label(rg.getName());
			assignedEmpRow.appendCellChild(region,2);
			
			MOrg so=new MOrg(Env.getCtx(),supervisor.getsalesOffice_ID(),null);
			Label soffice = new Label(so.getName());
			assignedEmpRow.appendCellChild(soffice,2);
			
			MSalesRegion tr=new MSalesRegion(Env.getCtx(),supervisor.getterritory_ID(),null);
			Label territory = new Label(tr.getName());
			assignedEmpRow.appendCellChild(territory,2);
			
			MBPartner terrOff =new MBPartner(Env.getCtx(),supervisor.getterrOfficer_ID(),null);
			//Label terrOfficer = new Label(terrOff.getName());
			//assignedEmpRow.appendChild(terrOfficer);	
			int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
			//=====Shusmita on 14-01-2016
		//	int AD_Column_ID = getterrOffColumn_ID(); //1002550 terrOfficer_ID
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			bpartnerSearch = new WSearchEditor("terrOfficer_ID", true, false, true, lookupBP);
			//bpartnerSearch.addValueChangeListener(this);
			bpartnerSearch.setValue(terrOff.getC_BPartner_ID());
			assignedEmpRow.appendCellChild(bpartnerSearch.getComponent(),4);	
			m_assignedBpList.add(bpartnerSearch);
			
			//=================added by Shusmita on 16-11-15 for updating ===========
			Checkbox ub = new Checkbox();
			ub.setSelected(false);
			ub.setEnabled(true);
			ub.addActionListener(this);	
			m_assignedUpdateList.add(ub);
			assignedEmpRow.appendCellChild(ub,1);
		}			
	}
	
	public void  addAlreadyAssignedBPList1()
	{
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
		if(m_assignedDeleteList.size() != 0)
		{
			m_assignedDeleteList.clear();
		}
		if(m_assignedBpList.size() != 0)
		{
			m_assignedBpList.clear();
		}
		if(m_assignedUpdateList.size() != 0)
		{
			m_assignedUpdateList.clear();
		}
		
		assignedEmpRow = assignedEmpRows.newRow();

		Label t=new Label("Remove");
		t.setStyle("font-weight: bold;color:#666699");
		assignedEmpRow.appendCellChild(t,1);
		
		//2026-01-13
		t=new Label("Business Type");
		t.setStyle("font-weight: bold;color:#666699");
		assignedEmpRow.appendCellChild(t,2);

		t=new Label("Region ");
		t.setStyle("font-weight: bold;color:#666699");
		assignedEmpRow.appendCellChild(t,2);
		
		t=new Label("Sales Office ");
		t.setStyle("font-weight: bold;color:#666699");
		assignedEmpRow.appendCellChild(t,2);

		t=new Label("Territory"); 
		t.setStyle("font-weight: bold;color:#666699");
		assignedEmpRow.appendCellChild(t,2);
		
		t=new Label("Territory Officer");
		t.setStyle("font-weight: bold;color:#666699");
		assignedEmpRow.appendCellChild(t,4);		
		
		//=================added by Shusmita on 16-11-15 for updating ===========

		t=new Label("Update");
		t.setStyle("font-weight: bold;color:#666699");
		assignedEmpRow.appendCellChild(t,1);		
		
		grpSelectProd1.setVisible(true);
		grpSelectProd1.appendChild(assignedEmpListPanel);
		assignedEmpListPanel.appendChild(assignedEmpLayout);
		
		for(int i=0;i<assignedTOList.size();i++){

			int t_supervisor_id = ((Integer)assignedTOList.get(i));
			
			X_T_SupervisorAssignment supervisor=new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,null);
	
			assignedEmpRow =assignedEmpRows.newRow();
						
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
			db.addActionListener(this);	
			m_assignedDeleteList.add(db);
			assignedEmpRow.appendCellChild(db,1);
			
			X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(),T_BusinessType_ID,null);
			Label btype = new Label(bt.getName());
			assignedEmpRow.appendCellChild(btype,2);
			
			MSalesRegion rg=new MSalesRegion(Env.getCtx(),supervisor.getregion_ID(),null);
			Label region = new Label(rg.getName());
			assignedEmpRow.appendCellChild(region,2);
			
			MOrg so=new MOrg(Env.getCtx(),supervisor.getsalesOffice_ID(),null);
			Label soffice = new Label(so.getName());
			assignedEmpRow.appendCellChild(soffice,2);
			
			MSalesRegion tr=new MSalesRegion(Env.getCtx(),supervisor.getterritory_ID(),null);
			Label territory = new Label(tr.getName());
			assignedEmpRow.appendCellChild(territory,2);
			
			MBPartner terrOff =new MBPartner(Env.getCtx(),supervisor.getterrOfficer_ID(),null);
			//Label terrOfficer = new Label(terrOff.getName());
			//assignedEmpRow.appendChild(terrOfficer);		
			//  BPartner
			//=====Shusmita on 14-01-2016
			int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
			//int AD_Column_ID = getterrOffColumn_ID(); //1002550 terrOfficer_ID
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			bpartnerSearch = new WSearchEditor("terrOfficer_ID", true, false, true, lookupBP);
			//bpartnerSearch.addValueChangeListener(this);
			bpartnerSearch.setValue(terrOff.getC_BPartner_ID());
			assignedEmpRow.appendCellChild(bpartnerSearch.getComponent(),4);		
			
			m_assignedBpList.add(bpartnerSearch);
			
			//=================added by Shusmita on 16-11-15 for updating ===========
			Checkbox ub = new Checkbox();
			ub.setSelected(false);
			ub.setEnabled(true);
			ub.addActionListener(this);	
			m_assignedUpdateList.add(ub);
			assignedEmpRow.appendCellChild(ub,1);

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
		
		
		if(saveList != null && saveList.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		
		//====Added by Shusmita on 2021-04-20 to check the incentive processed for selected period or not

		for(int i=0;i<saveList.size();i++)
		{
			Vector productLine=(Vector)saveList.get(i);
			
			int regionID = ((Integer)productLine.get(0));
			int salesOfficeID = ((Integer)productLine.get(1));
			int territoryID = ((Integer)productLine.get(2));
			int terrOff_ID = ((Integer)productLine.get(3));
			int job_id = ((Integer)productLine.get(4));
			int period_id = ((Integer)productLine.get(5));
			int BusinessType_ID  = ((Integer)productLine.get(6));
			
			MPeriod pr= new MPeriod (Env.getCtx(),period_id,null);
			MSalesRegion trr=new MSalesRegion(Env.getCtx(),territoryID, null)	;
    		
    		if(!trr.getName().startsWith("FZ") && getProcessedPeriod(period_id) > 0) {
				FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period : "+pr.getName()+". Data can not be changed."
						+ " Please select another period.");
				return;
			}
			
		}
		//====End
		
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
		
		//X_T_SupervisorAssignment 
		TSupervisorAssignmentExt supervisorAssignment = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;
		
		
		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try
		{
			trx = Trx.get(Trx.createTrxName("WKfgTerrOfficerAssignment"), true);
			System.out.println("WKfgTerrOfficerAssignment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
  				if(saveList != null && saveList.size() >0)
				{
  					for(int i=0;i<saveList.size() && (IsCommit == true);i++)
  					{
  						supervisorAssignment = new TSupervisorAssignmentExt(Env.getCtx(),0,trx.getTrxName());

  						Vector productLine=(Vector)saveList.get(i);
  						
  						int regionID = ((Integer)productLine.get(0));
  						int salesOfficeID = ((Integer)productLine.get(1));
  						int territoryID = ((Integer)productLine.get(2));
  						int terrOff_ID = ((Integer)productLine.get(3));
  						int job_id = ((Integer)productLine.get(4));
  						int period_id = ((Integer)productLine.get(5));
  						int BusinessType_ID  = ((Integer)productLine.get(6));

  						supervisorAssignment.setregion_ID(regionID);
  						supervisorAssignment.setsalesOffice_ID(salesOfficeID);
  						supervisorAssignment.setterritory_ID(territoryID);
  						supervisorAssignment.setterrOfficer_ID(terrOff_ID);
  						supervisorAssignment.setC_Period_ID(period_id);
  						supervisorAssignment.setT_BusinessType_ID(BusinessType_ID);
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
	
//=================added by Shusmita on 16-11-15 for updating ===========

	
	private String update_supervisor( int supervisor_id,int terrOff_ID ) {
		
		Boolean IsSave = false;
		Boolean IsCommit = true;
		Trx trxUpdate=null;
		String updateMsg="";
		
		try
		{
			trxUpdate = Trx.get(Trx.createTrxName("WKfgTerrOfficerAssignmentUpdate"), true);
			System.out.println("WKfgTerrOfficerAssignment.java=====trxUpdate.getTrxName()::"+trxUpdate.getTrxName());
			System.out.println("IsTransaction Active: "+trxUpdate.isActive());		      	
			trxUpdate.start();
	      	if(trxUpdate.isActive())
			{
	      		X_T_SupervisorAssignment supervisorAssignment = new X_T_SupervisorAssignment(Env.getCtx(),supervisor_id,trxUpdate.getTrxName());
	      		supervisorAssignment.setterrOfficer_ID(terrOff_ID);
//	      		supervisorAssignment.setterrOfficer_ID(terrOff_ID);

				IsSave = supervisorAssignment.save();
				if (IsSave == false)
				{
					IsCommit=false;
				}	    					
			}
	      	if (IsCommit == true)
			{
	      		trxUpdate.commit();
	      		updateMsg = "";
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				updateMsg = "Transaction Rolled Back.Could not delete.";
				try{
					trxUpdate.rollback();
				}
				catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
				}
			}			
		}
		catch(Exception e)
		{
			e.printStackTrace();
			updateMsg = "Transaction Rolled Back.Could not delete.";
			try{
				trxUpdate.rollback();
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());			
		}
		finally
		{
			if(trxUpdate != null)
		     {
				trxUpdate.close();
				trxUpdate = null;
		     }
		}
		
		return updateMsg;
	}
	//================= End update =============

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
					int index=i;
					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Delete", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											saveList.remove(index);
											addDisplay1();						
										} 
										catch (Exception e) {
										// TODO: handle exception
										}
									}
									else{
										Checkbox cb=(Checkbox)m_deleteList.get(index);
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
					int supervisor_id=(Integer)assignedTOList.get(i);
					if(getTargetEntry(supervisor_id)){
						FDialog.info(m_WindowNo, form, "Could not be removed . This territory Officer has already sales target entry.");
						Checkbox cb=(Checkbox)m_assignedDeleteList.get(i);
						cb.setSelected(false);
						return;
					}
					//====Added by Shusmita on 2021-04-20 to check the incentive processed for selected period or not

		      		X_T_SupervisorAssignment sa = new X_T_SupervisorAssignment(Env.getCtx(),supervisor_id,null);
		    		MPeriod pr= new MPeriod (Env.getCtx(),sa.getC_Period_ID(),null);
		    		MSalesRegion trr=new MSalesRegion(Env.getCtx(), sa.getterritory_ID(), null)	;
		    		
		    		if(!trr.getName().startsWith("FZ") && getProcessedPeriod(sa.getC_Period_ID()) > 0) {
		    			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period to : "+pr.getName()+". Data can not be changed."
		    					+ " Please select another period.");
		    			Checkbox cb=(Checkbox)m_assignedDeleteList.get(i);
						cb.setSelected(false);		    			
						return;
		    		}
		    		//====End
					int index =i;
					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Delete", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{

											String msg_delete=delete_supervisor(supervisor_id);
											if(msg_delete != ""){
												FDialog.info(m_WindowNo, form, msg_delete);
											}
											else{
												FDialog.info(m_WindowNo, form, "Deleted Successfully");
												assignedTOList.remove(index);
												addAlreadyAssignedBPList1();
											}				
										
										} 
										catch (Exception e) {
										// TODO: handle exception
										}
									}
									else{
										Checkbox cb=(Checkbox)m_assignedDeleteList.get(index);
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
		
		//=================added by Shusmita on 16-11-15 for updating ===========

		for (int i = 0; i < m_assignedUpdateList.size(); i++)
		{
			if (source == m_assignedUpdateList.get(i))
			{
				if(isSelectionSelected(source))
				{
					int supervisor_id=(Integer)assignedTOList.get(i);
					int terrOff_ID = (Integer)((WSearchEditor)m_assignedBpList.get(i)).getValue();
					
			      	//====Added by Shusmita on 2021-04-20 to check the incentive processed for selected period or not

		      		X_T_SupervisorAssignment sa = new X_T_SupervisorAssignment(Env.getCtx(),supervisor_id,null);
		    		MPeriod pr= new MPeriod (Env.getCtx(),sa.getC_Period_ID(),null);
		    		MSalesRegion trr=new MSalesRegion(Env.getCtx(), sa.getterritory_ID(), null)	;
		    		
		    		if(!trr.getName().startsWith("FZ") && getProcessedPeriod(sa.getC_Period_ID()) > 0) {
		    			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period to : "+pr.getName()+". Data can not be changed."
		    					+ " Please select another period.");
		    			((Checkbox)m_assignedUpdateList.get(i)).setChecked(false);
		    			return;
		    		}
		    		//====End


					int index=i;

					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Update", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{

											String msg_update=update_supervisor(supervisor_id,terrOff_ID);
											if(msg_update != ""){
												FDialog.info(m_WindowNo, form, msg_update);
											}
											else{
												FDialog.info(m_WindowNo, form, "Updated Successfully");
												addAlreadyAssignedBPList1();
											}				
										
										} 
										catch (Exception e) {
										// TODO: handle exception
										}
									}else{
										Checkbox cb=(Checkbox)m_assignedUpdateList.get(index);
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
	
	private boolean getTargetEntry(int supervisor_id)
	{
		boolean Is_salesTarget=false;
		int salesTarget_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""+
					 " Select T_TargetQty_ID from T_TargetQty where T_SupervisorAssignment_ID="+supervisor_id;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				salesTarget_ID=rs.getInt(1);
				if(salesTarget_ID > 0){
					Is_salesTarget=true;
					break;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return Is_salesTarget;
	}
	
	
	//=====Shusmita on 14-01-2016
	private int getterrOffColumn_ID()
	{
		int columnID=0;
		String sql = ""+
					 " Select AD_Column_ID,columnname,b.tablename from AD_Column a,ad_table b where columnname = 'terrOfficer_ID' and a.ad_table_id=b.ad_table_id";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				columnID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return columnID;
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
	//==============2026-01-12 newly added shanzida
	private KeyNamePair[] getBusinessType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+" select Distinct T_BusinessType_id,Name from T_BusinessType where isactive='Y' "
				+" and ad_client_id = " +AD_Client_ID
				+" order by name" ;
		return DB.getKeyNamePairs(sql, true);		
	}
	private KeyNamePair[] getRegion(String BusinessType_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_SalesRegion_ID,name  FROM  C_SalesRegion  "
				+ " WHERE isSummary='Y' and  isActive='Y' and AD_Client_ID=" + AD_Client_ID + " and T_BusinessType_id = "+BusinessType_ID+" order by name";

		return DB.getKeyNamePairs(sql, true);
	}
}
