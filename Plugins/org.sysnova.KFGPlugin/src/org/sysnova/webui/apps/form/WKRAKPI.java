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
 * @work- This form is for KRA/KPI Goal Sheet Entry                     *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-12-2015								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Properties;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MUser;
import org.compiere.model.X_T_KPIEmployee;
import org.compiere.model.X_T_KPIGoalAssessment;
import org.compiere.model.X_T_KPIKeyArea;
import org.compiere.model.X_T_SupervisorAssignment;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.X_HR_Department;
import org.eevolution.model.X_HR_Job;
import org.sysnova.webui.factory.KRAKPI;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;


import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.util.Callback;

public class WKRAKPI extends KRAKPI implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WKRAKPI.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[]  BPList;
	Row LeaveColRow=null;
	Row LeaveColRow1=null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	Panel KraPanel = new Panel();
	Panel kpiPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	Grid kraLayout = new Grid();
	Rows kraRows = kraLayout.newRows();
	Row kraRow=null;
	Row kraRow1=null;
	Grid kraLayout1 = new Grid();
	Rows kraRows1 = kraLayout1.newRows();
	
	private Groupbox grpSelectProd1 = new Groupbox();
	Panel assignedEmpListPanel = new Panel();
	Panel KraPanel1 = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	//Rows assignedEmpRows1 = kraLayout1.newRows();

	Row assignedEmpRow=null;
	Row assignedEmpRow1=null;

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_deleteList = new ArrayList();
	private ArrayList m_assignedDeleteList = new ArrayList();
	private ArrayList assignedTOList = new ArrayList();
	ArrayList addList = new ArrayList();
	ArrayList saveList = new ArrayList();

	boolean isEntered=false;
	private String info="";

	Trx trx = null;
	
	Label empLabel=new Label("Employee");
	private WSearchEditor empField = null;
	
	Label empIDLabel=new Label(" Emp ID");
	private Label empIDField = new Label();
	
	Label desigLabel=new Label("Designation");
	private Label desigField = new Label();
	
	Label deptLabel=new Label("Dept");
	private Label deptField = new Label();
	
	Label joinDateLabel=new Label("Joining Date");
	private Label joinDateField = new Label();
	
	Label appraiserLabel=new Label("Appraiser");
	private Label appraiserField = new Label();
	
	Label isAgreeLabel=new Label("IsAgree");
	private Listbox isAgreeField = new Listbox();
	
	private Label dateFromLabel = new Label("Date From");
	private WDateEditor dateFromField = new WDateEditor();
	
	private Label dateToLabel = new Label("Date To");
	private WDateEditor dateToField = new WDateEditor();
	
	Label IncrementLabel=new Label("Increment Amount");
	private WNumberEditor IncrementField = new WNumberEditor();
	
	Label pdesigLabel=new Label("Proposed Designation");
	private Listbox pdesigField = new Listbox();
	
	Label reviewerLabel=new Label("Reviewer");
	private Label reviewerField = new Label();
	
	Label totalWtLabel=new Label("Total Weight");
	private Label totalWtField = new Label();
	
	Label orgLabel=new Label("Org ");
	private Label orgField = new Label();
	
	Button addBtn=null;
	private Groupbox BtnGroupbox = new Groupbox();

	
	int m_C_BPartner_ID=0;
	int hr_employee_id=0;
	int hr_job_id=0;
	int hr_department_id=0;
	int appraiser_id=0;
	int reviewer_id=0;

	
	ArrayList empKpi_List=new ArrayList();
	int kpiEmp_ID=0;
	
	//===========by ayesha@26april2023
	private Button closePreviousRecbtn = new Button("Close Previous Record");
	private Button uploadGoalSheetbtn = new Button("Upload Goal Sheet");
	//end
	
	/* 
	 * by ayesha@04May2024@
	 */
	Button copyfromBtn=new Button("Copy From");
	boolean isProbation= false;
	Timestamp check_probationDate=null;
	private Timestamp joiningDate=null;
	//end

	public WKRAKPI()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			Caption caption = new Caption("Employee Info");
			grpSelectionPanel.appendChild(caption);
			grpSelectionPanel.setVisible(true);
			form.appendChild(grpSelectionPanel);
			
			Caption caption2 = new Caption("KRA/KPI Info");
			grpSelectProd.appendChild(caption2);
			grpSelectProd.setVisible(false);
			grpSelectProd.setStyle("height:34%;position:absolute;width:100%;overflow:auto;");
			form.appendChild(grpSelectProd);
			
			BtnGroupbox.setStyle("height:6%;width:200px;position:absolute; left:80%; top:60%; overflow:auto;border: none");
			form.appendChild(BtnGroupbox);
			BtnGroupbox.setVisible(false);

			addBtn = new Button("Add");
			addBtn.setTooltiptext("Press for adding the KRA.");
			//attachmentBtn.setEnabled(false);
			addBtn.addEventListener(Events.ON_CLICK, this);
			addBtn.setStyle("height: 10px; width:150px;font-size:14px;font-weight:bold;color:#380000");
			BtnGroupbox.appendChild(addBtn);

			Caption caption1 = new Caption("Added KRA/KPI");
			grpSelectProd1.setStyle("height:25%;width:100%;top:65%;position:absolute;overflow:auto");
			form.appendChild(grpSelectProd1);
			grpSelectProd1.appendChild(caption1);
			grpSelectProd1.setVisible(false);	

			confirmPanel.setStyle("height:5%;width:90%;top:93%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
			
			addBPList();
		
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	}


	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		empField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		empField.addValueChangeListener(this);
		
		dateFromField=new WDateEditor("dateFrom", true, false, true,null);
		dateToField=new WDateEditor("dateTo", true, false, true,null);
		
		Timestamp currentDate=Env.getContextAsDate(Env.getCtx(), "#Date");
		int currYear=currentDate.getYear();
		int nextYear=currYear+1;
		
		//================Added by Shusmita on 02-01-2016
		int currMonth=currentDate.getMonth();
		int prevYear=currYear-1;

		Timestamp startDate=null;
		Timestamp toDate=null;
		
		if(currMonth < 6){
			startDate=new Timestamp(prevYear, 6, 1, 0, 0, 0, 0);
			toDate=new Timestamp(currYear, 5, 30, 0, 0, 0, 0);
		}
		else{
			startDate=new Timestamp(currYear, 6, 1, 0, 0, 0, 0);
			toDate=new Timestamp(nextYear, 5, 30, 0, 0, 0, 0);
		}

		
		dateFromField.setValue(startDate);
		dateToField.setValue(toDate);
		
		//dateFromField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//dateToField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	}

	private void createSelectionPanel ()
	{		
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
			
		empLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(empLabel.rightAlign(),2);
		row1.appendCellChild(empField.getComponent(),3);
		
		empIDLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(empIDLabel.rightAlign(),2);
		row1.appendCellChild(empIDField,3);	
		
		deptLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(deptLabel.rightAlign(),2);
		row1.appendCellChild(deptField,3);
		
		desigLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(desigLabel.rightAlign(),2);
		row1.appendCellChild(desigField,3);
//		
//		row1.setSpans("1,1,1,1,1,1,1,2,1,2");
		joinDateLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(joinDateLabel.rightAlign(),2);
		row1.appendCellChild(joinDateField,3);				

		//row1.setSpans("1,3,1,3");
		
		
		row1 = rows.newRow();	
		//row1.setSpans("1,1,1,2");
		
		orgLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(orgLabel.rightAlign(),2);
		row1.appendCellChild(orgField,3);	

		dateFromLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateFromLabel.rightAlign(),2);
		row1.appendCellChild(dateFromField.getComponent(),3);	
		dateFromField.addValueChangeListener(this);

		dateToLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateToLabel.rightAlign(),2);
		row1.appendCellChild(dateToField.getComponent(),3);
		dateToField.addValueChangeListener(this);
		
		/*KeyNamePair[] isAgreeKeyNamePair = null;
		isAgreeField.setRows(1);
		isAgreeField.setMold("select");
		
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "Select"));
		list.add(new KeyNamePair(1, "Agree"));
		list.add(new KeyNamePair(2, "DisAgree"));

        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        isAgreeKeyNamePair=retValue;

		for (int i = 0; i < isAgreeKeyNamePair.length; i++)
		{
			isAgreeField.appendItem(isAgreeKeyNamePair[i].getName(), isAgreeKeyNamePair[i]);
		}		
		isAgreeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendChild(isAgreeLabel.rightAlign());
		isAgreeField.setWidth("70px");
		row1.appendChild(isAgreeField);
		
		
		pdesigLabel.setStyle("font-weight: bold;color:#666699");
		KeyNamePair[] designationKeyNamePair = getDesignation();
		pdesigField.setRows(1);
		pdesigField.setMold("select");
		pdesigField.setWidth("100px");

		for (int i = 0; i < designationKeyNamePair.length; i++)
		{
			pdesigField.appendItem(designationKeyNamePair[i].getName(), designationKeyNamePair[i]);
		}	
		row1.appendChild(pdesigLabel.rightAlign());
		pdesigField.setEnabled(true);
		row1.appendChild(pdesigField);
		pdesigField.addEventListener(Events.ON_SELECT, this);
		
		IncrementLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendChild(IncrementLabel.rightAlign());
		//IncrementField.setWidth("100px");
		row1.appendChild(IncrementField.getComponent());*/
		appraiserLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(appraiserLabel.rightAlign(),2);
		row1.appendCellChild(appraiserField,1);
		
		reviewerLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(reviewerLabel.rightAlign(),2);
		row1.appendCellChild(reviewerField,2);
		
		totalWtLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(totalWtLabel.rightAlign(),2);
		row1.appendCellChild(totalWtField,2);
		totalWtField.setStyle("font-weight: bold;color:#0000FF;font-size : 16px;");

		//===========by ayesha
		row1 = rows.newRow();			
		row1.appendCellChild(closePreviousRecbtn,4);
		closePreviousRecbtn.addActionListener(this);
		closePreviousRecbtn.setStyle("font-weight: bold;color:#0000FF; text-align: center; float: right;	");
		
		row1.appendCellChild(uploadGoalSheetbtn,4);
		uploadGoalSheetbtn.addActionListener(this);
		uploadGoalSheetbtn.setStyle("font-weight: bold;color:#0000FF; text-align: center; float: right;	");
				
		row1.appendCellChild(copyfromBtn,4);
		copyfromBtn.addActionListener(this);
		copyfromBtn.setStyle("font-weight: bold;color:#0000FF; text-align: center; float: right;	");
				
		//end
		
		//grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}
	
	private KeyNamePair[] getDesignation()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"Select Distinct job.hr_job_id,job.name as name from "
				+" hr_job as job "
				+" where job.isActive='Y' "
				+" and job.ad_client_id = " +AD_Client_ID
				+" order by name" ;
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();

		Object value = e.getNewValue();
		Object value2=empField.getValue();
		if (name.equals("C_BPartner_ID"))
		{
			hr_employee_id=0;
			
			int appraiserBP=0;
			int reviewerBP=0;
			appraiserField.setValue("");
			reviewerField.setValue("");

			if(value !=null)
			{
				empField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();
				getEmpInfo(m_C_BPartner_ID);
				grpSelectProd.setVisible(true);
				BtnGroupbox.setVisible(true);
				grpSelectProd1.setVisible(true);
				
				if((Timestamp)dateFromField.getValue() != null && (Timestamp)dateToField.getValue() != null)
				{
					kpiEmp_ID=0;
					saveList.clear();
					countData=0;
					empKpi_List=getkraKpi_List(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
					
					//=============by ayesha @DummyData@ only T_KPIEmployee 
					if(kpiEmp_ID <= 0){
						getkraKpi_ID(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
					}
					//end
					
					if(kpiEmp_ID > 0){
						X_T_KPIEmployee emp=new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);
						
						X_HR_Department dept = new X_HR_Department(Env.getCtx(),emp.getHR_Department_ID(),null);
						X_HR_Job job = new X_HR_Job(Env.getCtx(),emp.getHR_Job_ID(),null);
						X_HR_Job pjob = new X_HR_Job(Env.getCtx(),emp.getproposedDesig_ID(),null);

						desigField.setValue(job.getName());
						deptField.setValue(dept.getName());
						pdesigField.setValue(pjob.getName());
						IncrementField.setValue(emp.getIncrementAmount());
						
						if(emp.getHR_EmployeeApraiser_ID() > 0){
							MHREmployee appr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeApraiser_ID(),null);
							appraiserBP=appr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(),appraiserBP,null);
							appraiserField.setValue(appb.getName());
						}
						
						if(emp.getHR_EmployeeReviewer_ID() > 0){
							MHREmployee rvr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeReviewer_ID(),null);
							reviewerBP=rvr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(),reviewerBP,null);
							reviewerField.setValue(appb.getName());
						}
						
					}
					else{
						getEmpInfo(m_C_BPartner_ID);
						pdesigField.setValue("");
						IncrementField.setValue(Env.ZERO);
						totalWtField.setValue("");
						
						/*for(int i=0;i<saveList.size();i++)
	  					{
	  						Vector line=(Vector)saveList.get(i);	  					
	  						String del = (String)line.get(9);
	  						//if(del.equals("E"))
	  							
	  					}*/
						saveList.clear();
						countData=0;
					
					}
					
					addAlreadyAssignedBPList();
					empKpi_List.clear();
					calculateTotalWeight();

				}
			}
			else{
				empField.setValue(value2);
			}
		}
		if (name.equals("dateFrom"))
		{
			if(value !=null)
			{
				if(hr_employee_id > 0 && (Timestamp)dateToField.getValue() != null)
				{
					kpiEmp_ID=0;
					saveList.clear();
					countData=0;
					
					
					int appraiserBP=0;
					int reviewerBP=0;
					appraiserField.setValue("");
					reviewerField.setValue("");
					
					empKpi_List=getkraKpi_List(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
					
					if(kpiEmp_ID > 0){
						X_T_KPIEmployee emp=new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);
						
						X_HR_Department dept = new X_HR_Department(Env.getCtx(),emp.getHR_Department_ID(),null);
						X_HR_Job job = new X_HR_Job(Env.getCtx(),emp.getHR_Job_ID(),null);
						X_HR_Job pjob = new X_HR_Job(Env.getCtx(),emp.getproposedDesig_ID(),null);

						desigField.setValue(job.getName());
						deptField.setValue(dept.getName());
						pdesigField.setValue(pjob.getName());
						IncrementField.setValue(emp.getIncrementAmount());
						
						if(emp.getHR_EmployeeApraiser_ID() > 0){
							MHREmployee appr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeApraiser_ID(),null);
							appraiserBP=appr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(),appraiserBP,null);
							appraiserField.setValue(appb.getName());
						}
						
						if(emp.getHR_EmployeeReviewer_ID() > 0){
							MHREmployee rvr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeReviewer_ID(),null);
							reviewerBP=rvr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(),reviewerBP,null);
							reviewerField.setValue(appb.getName());
						}
						
					}
					else{
						getEmpInfo(m_C_BPartner_ID);
						pdesigField.setValue("");
						IncrementField.setValue(Env.ZERO);
						totalWtField.setValue("");
						
						/*for(int i=0;i<saveList.size();i++)
	  					{
	  						Vector line=(Vector)saveList.get(i);	  					
	  						String del = (String)line.get(9);
	  						//if(del.equals("E"))
	  							
	  					}*/
						saveList.clear();
						countData=0;
					
					}
					
					addAlreadyAssignedBPList();
					empKpi_List.clear();
					calculateTotalWeight();

				}
			}
		}
		if (name.equals("dateTo"))
		{
			if(value !=null)
			{
				if(hr_employee_id > 0 && (Timestamp)dateFromField.getValue() != null)
				{
					kpiEmp_ID=0;
					saveList.clear();
					countData=0;				
					
					int appraiserBP=0;
					int reviewerBP=0;
					appraiserField.setValue("");
					reviewerField.setValue("");
					
					empKpi_List=getkraKpi_List(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
					
					if(kpiEmp_ID > 0){
						X_T_KPIEmployee emp=new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);
						
						X_HR_Department dept = new X_HR_Department(Env.getCtx(),emp.getHR_Department_ID(),null);
						X_HR_Job job = new X_HR_Job(Env.getCtx(),emp.getHR_Job_ID(),null);
						X_HR_Job pjob = new X_HR_Job(Env.getCtx(),emp.getproposedDesig_ID(),null);

						desigField.setValue(job.getName());
						deptField.setValue(dept.getName());
						pdesigField.setValue(pjob.getName());
						IncrementField.setValue(emp.getIncrementAmount());
						
						if(emp.getHR_EmployeeApraiser_ID() > 0){
							MHREmployee appr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeApraiser_ID(),null);
							appraiserBP=appr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(),appraiserBP,null);
							appraiserField.setValue(appb.getName());
						}
						
						if(emp.getHR_EmployeeReviewer_ID() > 0){
							MHREmployee rvr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeReviewer_ID(),null);
							reviewerBP=rvr.getC_BPartner_ID();
							MBPartner appb = new MBPartner(Env.getCtx(),reviewerBP,null);
							reviewerField.setValue(appb.getName());
						}
						
					}
					else{
						getEmpInfo(m_C_BPartner_ID);
						pdesigField.setValue("");
						IncrementField.setValue(Env.ZERO);
						totalWtField.setValue("");
						
						/*for(int i=0;i<saveList.size();i++)
	  					{
	  						Vector line=(Vector)saveList.get(i);	  					
	  						String del = (String)line.get(9);
	  						//if(del.equals("E"))
	  							
	  					}*/
						saveList.clear();
						countData=0;
					
					}
					
					addAlreadyAssignedBPList();
					empKpi_List.clear();
					calculateTotalWeight();

				}
			}
		}
		if (name.equals("weightage"))
		{
			//if(value != null)
			//{
				calculateTotalWeight();
			//}
		}
	}
	
	
	public void reloadForm(){

		if(hr_employee_id > 0 && (Timestamp)dateFromField.getValue() != null && (Timestamp)dateToField.getValue() != null)
		{
			kpiEmp_ID=0;
			saveList.clear();
			countData=0;
			int appraiserBP=0;
			int reviewerBP=0;
			appraiserField.setValue("");
			reviewerField.setValue("");
			
			empKpi_List=getkraKpi_List(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
			
			if(kpiEmp_ID > 0){
				X_T_KPIEmployee emp=new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);
				
				X_HR_Department dept = new X_HR_Department(Env.getCtx(),emp.getHR_Department_ID(),null);
				X_HR_Job job = new X_HR_Job(Env.getCtx(),emp.getHR_Job_ID(),null);
				X_HR_Job pjob = new X_HR_Job(Env.getCtx(),emp.getproposedDesig_ID(),null);

				desigField.setValue(job.getName());
				deptField.setValue(dept.getName());
				pdesigField.setValue(pjob.getName());
				IncrementField.setValue(emp.getIncrementAmount());
				
				if(emp.getHR_EmployeeApraiser_ID() > 0){
					MHREmployee appr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeApraiser_ID(),null);
					appraiserBP=appr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(),appraiserBP,null);
					appraiserField.setValue(appb.getName());
				}
				
				if(emp.getHR_EmployeeReviewer_ID() > 0){
					MHREmployee rvr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeReviewer_ID(),null);
					reviewerBP=rvr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(),reviewerBP,null);
					reviewerField.setValue(appb.getName());
				}
				
			}
			else{
				getEmpInfo(m_C_BPartner_ID);
				pdesigField.setValue("");
				IncrementField.setValue(Env.ZERO);
				totalWtField.setValue("");

				saveList.clear();
				countData=0;
			
			}
			
			addAlreadyAssignedBPList();
			empKpi_List.clear();
			calculateTotalWeight();

		}
	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source == addBtn){
			if(addList != null && addList.size() > 0){
				addAlreadyAssignedBPList();
				calculateTotalWeight();
			}
			else{
				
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
		
		//============by ayesha
		else if(source == closePreviousRecbtn) {
			
			Timestamp date1=(Timestamp)dateFromField.getValue();
			Timestamp date2=(Timestamp)dateToField.getValue();
			
			WClosePreviousKRAKPIData vad = new WClosePreviousKRAKPIData(m_WindowNo, date1, date2);

			vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {

					
				}
			});
		}
		
		//============by ayesha
		else if(source == uploadGoalSheetbtn) {
			
			Timestamp date1=(Timestamp)dateFromField.getValue();
			Timestamp date2=(Timestamp)dateToField.getValue();
			
			WUploadKraKpi vad = new WUploadKraKpi(m_WindowNo, date1, date2);

			vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {

					
				}
			});
		}
					
		/*
		 * by ayesha@07May2024@
		 */
		else if(source == copyfromBtn) {
			
			if(hr_employee_id <= 0){
				FDialog.error(m_WindowNo, form, "Error", "Employee Not found.");
				return;
			}
			
			if(dateFromField.getValue() == null){
				FDialog.error(m_WindowNo, form, "Error", "Date From Not found.");
				return;
			}
			
			if(dateToField.getValue() == null){
				FDialog.error(m_WindowNo, form, "Error", "Date To Not found.");
				return;
			}
			
			Timestamp date1=(Timestamp)dateFromField.getValue();
			Timestamp date2=(Timestamp)dateToField.getValue();
			
			WCopyPreviousKRAKPI vad = new WCopyPreviousKRAKPI(m_WindowNo, date1, date2,hr_employee_id);

			vad.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

				@Override
				public void onEvent(Event event) throws Exception {
						refreshData();					
				}				
			});
		}
		//end
	}

	
	private void getEmpInfo(int bpartner_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"Select 	Distinct emp.hr_employee_ID,emp.value,emp.name, emp.hr_job_id,job.name as desig, dept.HR_Department_ID, dept.name as dept" 
				+",emp.startDate as doj,appr.name as appraisal,su.ad_user_id "
				+" ,case when reviewer.name is null then rsu.name else reviewer.name end as reviewer,rsu.ad_user_id as reviewerID "
				+" , (Select name from ad_org where ad_org_id=emp.ad_org_id) org "
				+ " ,(date_trunc('day',cast((cast(emp.startDate as date) + '6 month'::interval)as date))-1) as check_probationDate "
				+" from 	hr_employee emp  "
				+" join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+" join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
				+" left join AD_User as usr on (usr.C_BPartner_ID =emp.C_BPartner_ID) "
				+" left join AD_User as su on (usr.Supervisor_ID =su.AD_User_ID)"
				+" left join C_BPartner as appr on (appr.C_BPartner_ID =su.C_BPartner_ID)"
				+" left join AD_User as rsu on (su.Supervisor_ID =rsu.AD_User_ID)"
				+" left join C_BPartner as reviewer on (rsu.C_BPartner_ID =reviewer.C_BPartner_ID)"
				+" where emp.ad_client_id = "+AD_Client_ID+" and emp.C_BPartner_ID="+bpartner_id
				;
		System.out.println("sql ::: "+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{				
				empIDField.setValue(rs.getString(2));
				desigField.setValue(rs.getString(5));
				deptField.setValue(rs.getString(7));
				joinDateField.setValue(rs.getString(8));
				//appraiserField.setValue(rs.getString(9));
				//reviewerField.setValue(rs.getString(11));
				orgField.setValue(rs.getString(13));

				hr_employee_id=rs.getInt(1);
				hr_job_id=rs.getInt(4);
				hr_department_id=rs.getInt(6);
				appraiser_id=rs.getInt(10);
				reviewer_id=rs.getInt(12);
				
				joiningDate =rs.getTimestamp(8);
				check_probationDate=rs.getTimestamp(14);

			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}	
		
		MHREmployee emp=new MHREmployee(Env.getCtx(),hr_employee_id, null);
		if(emp.getStatus().equals("IP")){
			isProbation = true;
			dateFromField.setValue(joiningDate);
			dateToField.setValue(check_probationDate);
		}
	}
	
	private ArrayList getkraKpi_List(int bpID,Timestamp date1,Timestamp date2){
		
		ArrayList kraKpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select emp.T_KPIEmployee_ID,kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "+
					" from 	T_KPIEmployee emp "+
					" join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					" left join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+   //ayesha from join to left join
					" where HR_Employee_ID = "+bpID+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"+
					" order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "	;
		
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				Vector<Object> line = new Vector<Object>();
				kpiEmp_ID=rs.getInt(1);
				line.add(kpiEmp_ID);
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				kraKpi_List.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return kraKpi_List;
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
		if(addList.size() != 0)
		{
			addList.clear();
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
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(kraRows !=null)
		{
			kraRows.getChildren().clear();
		}
		if(KraPanel !=null)
		{
			KraPanel.getChildren().clear();
		}
		
		LeaveColRow = productRows.newRow();
		LeaveColRow1=kraRows.newRow();
		
		LeaveColRow.setStyle("height:18px");
		LeaveColRow1.setStyle("height:18px");

		Label t=new Label("KRA");
		t.setStyle("font-weight:bold");
		LeaveColRow1.appendCellChild(t,1);

		t=new Label("KPI");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Measurable Criteria");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Target ");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Weightage");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(false);
		KraPanel.setStyle("height:80%; width:20%;position:absolute; left:0%");
		EmpListPanel.setStyle("height:80%; width:78%;position:absolute; left :20%;right:0%");

		EmpListPanel.appendChild(productLayout);
		KraPanel.appendChild(kraLayout);
		grpSelectProd.appendChild(KraPanel);
		grpSelectProd.appendChild(EmpListPanel);
		KraPanel.setVisible(true);
		for(int i=0; i < 5;i++){
			addDisplay(i);
		}
			
	}
	Textbox kra=null;
	private void addDisplay(int a)
	{		
		productRow =productRows.newRow();
		
		Vector<Object> line = new Vector<Object>();
		
		if(a == 0){
			kraRow =kraRows.newRow();
			kraRow.setStyle("height:15px");
			kra=new Textbox();
			kra.setMultiline(true);
			kra.setHeight("135px");
			kra.setWidth("98%");
			kraRow.appendChild(kra);
		}
		System.out.println(kra.getId());
		line.add(kra);
		
		Textbox kpi=new Textbox();
		productRow.appendCellChild(kpi,2);
		kpi.setWidth("200px");
		kra.setMultiline(true);
		line.add(kpi);
		
		Textbox measurableCriteria=new Textbox();
		productRow.appendCellChild(measurableCriteria,2);
		line.add(measurableCriteria);
		measurableCriteria.setWidth("200px");

		Textbox target=new Textbox();
		//target.setWidth("100px");
		productRow.appendCellChild(target,2);
		line.add(target);
		
		WNumberEditor weightage=new WNumberEditor();
		//weightage.setWidth("80px");
		productRow.appendCellChild(weightage.getComponent(),1);
		line.add(weightage);

		addList.add(line);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);			
	}
	
	int countData=0;
	WNumberEditor weightage=null;

	public void  addAlreadyAssignedBPList()
	{
		if(countData >= 10){
			FDialog.error(m_WindowNo, form, "Error", "You are not allowed to add more than 10 KRA.");
			return;
		}
		if(saveList.size() <= 0){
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
			if(assignedEmpRow1 != null)
			{
				assignedEmpRow1.getChildren().clear();
			}
			if(assignedEmpRows !=null)
			{
				assignedEmpRows.getChildren().clear();
			}
			if(kraRows1 != null){
				kraRows1.getChildren().clear();
			}
			if(saveList != null){
				saveList.clear();
			}
			if(addList.size() > 0){
				
				assignedEmpRow = assignedEmpRows.newRow();
				assignedEmpRow1 = kraRows1.newRow();
				
				assignedEmpRow.setStyle("height:18px");
				assignedEmpRow1.setStyle("height:18px");
				
				Label t=new Label("Sl");
				t.setStyle("font-weight:bold");
				assignedEmpRow1.appendCellChild(t,1);
				
				t=new Label("KRA");
				t.setStyle("font-weight:bold");
				assignedEmpRow1.appendCellChild(t,1);
	
				t=new Label("KPI");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Measurable Criteria");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Target ");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Weightage");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,1);
				
				KraPanel1.setStyle("height:75%; width:20%;position:absolute; left:0%");
				assignedEmpListPanel.setStyle("height:75%; width:79.5%;position:absolute; left :20%;right:0%");
				KraPanel1.appendChild(kraLayout1);
				grpSelectProd1.appendChild(KraPanel1);
				grpSelectProd1.setVisible(true);
				grpSelectProd1.appendChild(assignedEmpListPanel);
				assignedEmpListPanel.appendChild(assignedEmpLayout);
				
			}
		}
		int count=0;
		Textbox kra1=null;
		boolean isreturn=false;
		for(int i=0;i<addList.size();i++){
			
			Vector line=(Vector)addList.get(i);
			Vector saveLine=new Vector();
			
			if(i == 0 && ((Textbox)line.get(0)).getValue() == ""){
				isreturn=true;
				break;
			}

			count=count+1;
			assignedEmpRow = assignedEmpRows.newRow();
			if(i == 0){
					
					kraRow1 =kraRows1.newRow();
					
					Label sl=new Label(""+(countData+1));
					kraRow1.appendCellChild(sl,1);
					
					kra1=new Textbox();
					kra1.setMultiline(true);
					//kra1.setHeight("105.5px");
					kra1.setHeight("137px");
					kra1.setWidth("98%");
					kra1.setValue(((Textbox)line.get(0)).getValue());
					kraRow1.appendCellChild(kra1,1);
				}
				saveLine.add(countData+1);
				saveLine.add(kra1);
				
				Textbox kpi=new Textbox();
				kpi.setValue(((Textbox)line.get(1)).getValue());
				kpi.setWidth("200px");		
				assignedEmpRow.appendCellChild(kpi,2);
				saveLine.add(kpi);
					
				Textbox measurableCriteria=new Textbox();
				measurableCriteria.setValue(((Textbox)line.get(2)).getValue());
				assignedEmpRow.appendCellChild(measurableCriteria,2);
				measurableCriteria.setWidth("200px");
				saveLine.add(measurableCriteria);
	
				Textbox target=new Textbox();
				target.setValue(((Textbox)line.get(3)).getValue());
				assignedEmpRow.appendCellChild(target,2);
				saveLine.add(target);
	
				weightage=new WNumberEditor("weightage", false, false, true, DisplayType.Quantity, "");
				weightage.setValue(((WNumberEditor)line.get(4)).getValue());
				assignedEmpRow.appendCellChild(weightage.getComponent(),1);
				saveLine.add(weightage);
				weightage.addValueChangeListener(this);

				
				saveLine.add(0);
				saveLine.add(0);
				saveLine.add(kpiEmp_ID);
				saveLine.add("A");

				
				saveList.add(saveLine);
				
				((Textbox)line.get(0)).setValue("");
				((Textbox)line.get(1)).setValue("");
				((Textbox)line.get(2)).setValue("");
				((Textbox)line.get(3)).setValue(null);
				((WNumberEditor)line.get(4)).setValue(null);
			}
		
		///=====================need to be Edited===============
		int oldKra=0;
		int kraCount=0;
		
		for(int i=0;i<empKpi_List.size();i++){
			
			Vector line=(Vector)empKpi_List.get(i);
			Vector saveLine=new Vector();
			
			int kpaEmp_id=(Integer)line.get(0);
			int kra_id=(Integer)line.get(1);
			int kpi_id=(Integer)line.get(2);
			
			X_T_KPIKeyArea kraObj=new X_T_KPIKeyArea(Env.getCtx(),kra_id,null);
			X_T_KPIGoalAssessment kpiObj=new X_T_KPIGoalAssessment(Env.getCtx(),kpi_id,null);

			count=count+1;
			if(oldKra != kra_id ){
				
				if(i != 0  && kraCount < 5){
					for(int k=kraCount;k<5;k++){

						saveLine=new Vector();
						assignedEmpRow = assignedEmpRows.newRow();
						saveLine.add(countData);
						saveLine.add(kra1);
						
						Textbox kpi=new Textbox();
						kpi.setValue("");
						kpi.setWidth("200px");		
						assignedEmpRow.appendCellChild(kpi,2);
						saveLine.add(kpi);
							
						Textbox measurableCriteria=new Textbox();
						measurableCriteria.setValue("");
						assignedEmpRow.appendCellChild(measurableCriteria,2);
						measurableCriteria.setWidth("200px");
						saveLine.add(measurableCriteria);
			
						Textbox target=new Textbox();
						target.setValue("");
						assignedEmpRow.appendCellChild(target,2);
						saveLine.add(target);
			
						weightage=new WNumberEditor("weightage", false, false, true, DisplayType.Quantity, "");
						weightage.setValue(null);
						assignedEmpRow.appendCellChild(weightage.getComponent(),1);
						saveLine.add(weightage);
						weightage.addValueChangeListener(this);

						
						saveLine.add(0);
						saveLine.add(oldKra);
						saveLine.add(kpiEmp_ID);
						saveLine.add("E");
						
						saveList.add(saveLine);
					}
				}
				saveLine=new Vector();
				
				kraRow1 =kraRows1.newRow();
				countData=countData+1;

				Label sl=new Label(""+(countData));
				kraRow1.appendCellChild(sl,1);
				
				kra1=new Textbox();
				kra1.setMultiline(true);
				//kra1.setHeight("105.5px");
				kra1.setHeight("137px");
				kra1.setWidth("98%");
				kra1.setValue(kraObj.getName());
				kraRow1.appendCellChild(kra1,1);
				
				
				kraCount=1;
				oldKra=kra_id;
			}
			else{
				kraCount=kraCount+1;
			}
			
			saveLine.add(countData);
			saveLine.add(kra1);
			
			assignedEmpRow = assignedEmpRows.newRow();

			Textbox kpi=new Textbox();
			kpi.setValue(kpiObj.getName());
			kpi.setWidth("200px");		
			assignedEmpRow.appendCellChild(kpi,2);
			saveLine.add(kpi);
				
			Textbox measurableCriteria=new Textbox();
			measurableCriteria.setValue(kpiObj.getCriteria());
			assignedEmpRow.appendCellChild(measurableCriteria,2);
			measurableCriteria.setWidth("200px");
			saveLine.add(measurableCriteria);

			Textbox target=new Textbox();
			target.setValue(kpiObj.getTarget());
			assignedEmpRow.appendCellChild(target,2);
			saveLine.add(target);

			weightage=new WNumberEditor("weightage", false, false, true, DisplayType.Quantity, "");
			weightage.setValue(kpiObj.getWeight());
			assignedEmpRow.appendCellChild(weightage.getComponent(),1);
			saveLine.add(weightage);
			weightage.addValueChangeListener(this);
			
			saveLine.add(kpi_id);
			saveLine.add(kra_id);
			saveLine.add(kpiEmp_ID);
			saveLine.add("E");
			
			saveList.add(saveLine);

			if(empKpi_List.size() > 1){	
				if((i != 0 && i == empKpi_List.size()-1) && kraCount < 5){
					for(int k=kraCount;k<5;k++){
						saveLine=new Vector();
						assignedEmpRow = assignedEmpRows.newRow();
						saveLine.add(countData);
						saveLine.add(kra1);
						
						Textbox kpi1=new Textbox();
						kpi1.setValue("");
						kpi1.setWidth("200px");		
						assignedEmpRow.appendCellChild(kpi1,2);
						saveLine.add(kpi1);
							
						Textbox measurableCriteria1=new Textbox();
						measurableCriteria1.setValue("");
						assignedEmpRow.appendCellChild(measurableCriteria1,2);
						measurableCriteria1.setWidth("200px");
						saveLine.add(measurableCriteria1);
			
						Textbox target1=new Textbox();
						target1.setValue("");
						assignedEmpRow.appendCellChild(target1,2);
						saveLine.add(target1);
			
						weightage=new WNumberEditor("weightage", false, false, true, DisplayType.Quantity, "");
						weightage.setValue(null);
						assignedEmpRow.appendCellChild(weightage.getComponent(),1);
						saveLine.add(weightage);
						weightage.addValueChangeListener(this);
						
						saveLine.add(0);
						saveLine.add(kra_id);
						saveLine.add(kpiEmp_ID);
						saveLine.add("E");
						
						saveList.add(saveLine);
					}
				}
			}
			else{
					for(int k=kraCount;k<5;k++){
						saveLine=new Vector();
						assignedEmpRow = assignedEmpRows.newRow();
						saveLine.add(countData);
						saveLine.add(kra1);
						
						Textbox kpi1=new Textbox();
						kpi1.setValue("");
						kpi1.setWidth("200px");		
						assignedEmpRow.appendCellChild(kpi1,2);
						saveLine.add(kpi1);
							
						Textbox measurableCriteria1=new Textbox();
						measurableCriteria1.setValue("");
						assignedEmpRow.appendCellChild(measurableCriteria1,2);
						measurableCriteria1.setWidth("200px");
						saveLine.add(measurableCriteria1);
			
						Textbox target1=new Textbox();
						target1.setValue("");
						assignedEmpRow.appendCellChild(target1,2);
						saveLine.add(target1);
			
						weightage=new WNumberEditor("weightage", false, false, true, DisplayType.Quantity, "");
						weightage.setValue(null);
						assignedEmpRow.appendCellChild(weightage.getComponent(),1);
						saveLine.add(weightage);
						weightage.addValueChangeListener(this);
						
						saveLine.add(0);
						saveLine.add(kra_id);
						saveLine.add(kpiEmp_ID);
						saveLine.add("E");
						
						saveList.add(saveLine);
					}
			}
		}
		if(empKpi_List.size() <= 0 && !isreturn)
				countData=countData+1;

	}
	
	private void calculateTotalWeight(){
		
		if(saveList != null && saveList.size() > 0){
					
					BigDecimal weight= Env.ZERO;
					
					for(int i=0;i<saveList.size();i++){
						
						Vector line=(Vector)saveList.get(i);
						
						BigDecimal weightage=Env.ZERO;
						if(((WNumberEditor)line.get(5)).getValue() != null)
						{	
							weightage=(BigDecimal)((WNumberEditor)line.get(5)).getValue();
						}
						weight=weight.add(weightage); 
					}
					
					totalWtField.setValue(""+weight);
					
		}
	}
	
	private void isCheck()
	{
		boolean isAtLeastOneSelected=false;
		
		if(m_C_BPartner_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", " Please Enter Employee. ");
			return;
		}
		
		Timestamp dateFrom = (Timestamp)dateFromField.getValue();
		if(dateFrom==null){
			FDialog.error(m_WindowNo, form, "Error", "Enter Date From.");
			return;
		}
		Timestamp dateTo = (Timestamp)dateToField.getValue();
		if(dateTo==null){
			FDialog.error(m_WindowNo, form, "Error", "Enter Date To.");
			return;
		}
		
		if(saveList != null && saveList.size() > 0){
			
			BigDecimal weight= Env.ZERO;
			Boolean isKRAFound=false;
			
			for(int i=0;i<saveList.size();i++){
				
				Vector line=(Vector)saveList.get(i);
				
				int sl = ((Integer)line.get(0));
				String kri = ((Textbox)line.get(1)).getValue();
				String kpi= ((Textbox)line.get(2)).getValue();
				String mcriteria = ((Textbox)line.get(3)).getValue();
				String target = ((Textbox)line.get(4)).getValue();
				
				int sameKra=0; 						
				if(sameKra != sl){
				}
				
				BigDecimal weightage=Env.ZERO;
				if(kri != null && kri != ""){
					isKRAFound=true;

					if(kpi != null && kpi != ""){
						if(mcriteria == null || mcriteria == "")
						{	
							FDialog.error(m_WindowNo, form, "Mandatory Field", "Give value for measurable criteria of KPI : "+kpi+" [ KRA : "+kri+" ]");
							return;
						}
						if(target == null || target == "")
						{	
							FDialog.error(m_WindowNo, form, "Mandatory Field", "Give value for Target of KPI : "+kpi+" [ KRA : "+kri+" ]");
							return;
						}
						if(((WNumberEditor)line.get(5)).getValue() != null)
						{	
							weightage=(BigDecimal)((WNumberEditor)line.get(5)).getValue();
						}
						else{
							FDialog.error(m_WindowNo, form, "Mandatory Field", "Give value for Weightage of KPI : "+kpi+" [ KRA : "+kri+" ]");
							return;
						}
						weight=weight.add(weightage); 
	  					sameKra=sl;
					}
				}
				else{
					if(kpi != null && kpi != ""){
						if(sameKra != sl){
							FDialog.error(m_WindowNo, form, "Mandatory Field", "Give value for KRA of SL "+sl+" ");
							return;
						}
	  					sameKra=sl;
					}
				}
			}
			
			if(isKRAFound == false){
				FDialog.error(m_WindowNo, form, "Mandatory Field", "No KRA to save. ");
				return;
			}
			if(weight.compareTo(Env.ONEHUNDRED) != 0){
				FDialog.error(m_WindowNo, form, "Error", "Total weightage must be 100.");
				return;
			}
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}		
		
		try {
			FDialog.ask(m_WindowNo, form,"", "Do you want to save ?", new Callback<Boolean>() {
				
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
							}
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

	private void cmd_save() {
		// TODO Auto-generated method stub
		
		X_T_SupervisorAssignment supervisorAssignment = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;
		String info="";
		
		if(m_C_BPartner_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", " Please Enter Employee. ");
			return;
		}		
		
		Timestamp dateFrom = (Timestamp)dateFromField.getValue();
		Timestamp dateTo = (Timestamp)dateToField.getValue();
		
		BigDecimal totalWt=new BigDecimal((String)totalWtField.getValue());

		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try
		{
			trx = Trx.get(Trx.createTrxName("WKraKPI"), true);
			System.out.println("WKraKPI.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
  				if(saveList != null && saveList.size() >0 && (IsCommit == true))
				{
  					BigDecimal weight= Env.ZERO;
  					int sameKra=0;
  					
  					X_T_KPIEmployee kpiEmp=new X_T_KPIEmployee(Env.getCtx(),kpiEmp_ID,trx.getTrxName());
  					MHREmployee emp=new MHREmployee(Env.getCtx(),hr_employee_id, trx.getTrxName());
  					
  					kpiEmp.setAD_Org_ID(emp.getAD_Org_ID());
  					kpiEmp.setHR_Employee_ID(hr_employee_id);
  					kpiEmp.setValue(emp.getValue());
  					kpiEmp.setHR_Department_ID(hr_department_id);
  					kpiEmp.setHR_Job_ID(hr_job_id);
  					kpiEmp.setDateFrom(dateFrom);
  					kpiEmp.setDateTo(dateTo);
  					kpiEmp.setTotalWeight(totalWt);
  					boolean isKpiEmpSave=kpiEmp.save();
  					if(!isKpiEmpSave){
  						IsCommit=false;
  						info=info+" Could not save KPI Employee information.";
  					}
  					
  					X_T_KPIKeyArea kraObj=null;
  					
  					for(int i=0;i<saveList.size() && (IsCommit == true);i++)
  					{
  						Vector line=(Vector)saveList.get(i);
  						int kraNo=(Integer)line.get(0);
  						
  						String kra = ((Textbox)line.get(1)).getValue();
  						String kpi= ((Textbox)line.get(2)).getValue();
  						String mcriteria = ((Textbox)line.get(3)).getValue();
  						String target = ((Textbox)line.get(4)).getValue();
  						BigDecimal weightage=Env.ZERO;
  						if(((WNumberEditor)line.get(5)).getValue() != null)
  						{	
  							weightage=(BigDecimal)((WNumberEditor)line.get(5)).getValue();
  						}
  						weight=weight.add(weightage); 
  						
  						int kpi_id = (Integer)line.get(6);
  						int kra_id = (Integer)line.get(7);
  						int empkp_id = (Integer)line.get(8);
  						
  						if(sameKra != kraNo){
  							if(kra != "" && kra != null){
	  							kraObj = new X_T_KPIKeyArea(Env.getCtx(),kra_id,trx.getTrxName());
	  							kraObj.setName(kra);
	  							kraObj.setT_KPIEmployee_ID(kpiEmp.getT_KPIEmployee_ID());
	  	  						sameKra=kraNo;
	  	    					boolean isKraObjSave=kraObj.save();
	  	    					if(!isKraObjSave){
		  	  						IsCommit=false;
		  	  						info=info+" Could not save KPI Key Area.";
	  	    					}
  							}
  	    					
  	    					/*else{
  	  							if(kra == "" && kra_id > 0){
  	  								kraObj = new X_T_KPIKeyArea(Env.getCtx(),kra_id,trx.getTrxName());
  	  				  				
  	  		  						boolean isKraGoalDelete=kraObj.delete(true,trx.getTrxName());
  	  		  						if(!isKraGoalDelete){
  	  		  							IsCommit=false;
  	  		  	  						info=info+" Could not dalete KRA Goal Assessment.";
  	  		  						}
  	  							}
  	  						}*/
  						}
  						
  						
  						if(!kpi.equals("") && kraObj != null && kraObj.getT_KPIKeyArea_ID() > 0){
	  						X_T_KPIGoalAssessment kpiGoal= new X_T_KPIGoalAssessment(Env.getCtx(),kpi_id,trx.getTrxName());
	  						
	  						kpiGoal.setT_KPIKeyArea_ID(kraObj.getT_KPIKeyArea_ID());
	  						kpiGoal.setName(kpi);
	  						kpiGoal.setCriteria(mcriteria);
	  						kpiGoal.setTarget(target);
	  						kpiGoal.setWeight(weightage);
	  						
	  						boolean isKpiGoalSave=kpiGoal.save();
	  						
	  						if(!isKpiGoalSave){
	  							IsCommit=false;
	  	  						info=info+" Could not save KPI Goal Assessment.";
	  						}
  						}
  						
  						if(kpi_id > 0 && kpi.equals("")){
  							X_T_KPIGoalAssessment kpiGoal= new X_T_KPIGoalAssessment(Env.getCtx(),kpi_id,trx.getTrxName());
	  				
	  						boolean isKpiGoalDelete=kpiGoal.delete(true,trx.getTrxName());
	  						if(!isKpiGoalDelete){
	  							IsCommit=false;
	  	  						info=info+" Could not dalete KPI Goal Assessment.";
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
				//SessionManager.getAppDesktop().closeActiveWindow();
				reloadForm();
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				try{
					trx.rollback();
					info =info+ "Transaction Rolled Back.Could not save.";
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
				info =info+ "Transaction Rolled Back.Could not save.";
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
	
	//================= End delete sales target entry =============

	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub
		
		for (int i = 0; i < m_deleteList.size(); i++)
		{
			if (source == m_deleteList.get(i))
			{
				if(isSelectionSelected(source))
				{
					Vector line=(Vector)saveList.get(i);

					Listbox selfRateList=(Listbox)line.get(6);
					selfRateList.setEnabled(true);

					Textbox selfComment=(Textbox)line.get(7);
					selfComment.setEnabled(true);
					
					Listbox aRateList=(Listbox)line.get(8);
					aRateList.setEnabled(true);

					Textbox appraiserComment=(Textbox)line.get(9);
					appraiserComment.setEnabled(true);

					Textbox score=(Textbox)line.get(10);
					score.setEnabled(true);
				}
				else{
						Vector line=(Vector)saveList.get(i);

						Listbox selfRateList=(Listbox)line.get(6);
						selfRateList.setEnabled(false);

						Textbox selfComment=(Textbox)line.get(7);
						selfComment.setEnabled(false);
						
						Listbox aRateList=(Listbox)line.get(8);
						aRateList.setEnabled(false);

						Textbox appraiserComment=(Textbox)line.get(9);
						appraiserComment.setEnabled(false);

						Textbox score=(Textbox)line.get(10);
						score.setEnabled(false);
						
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
	
	//================ by ayesha
	private int getkraKpi_ID(int bpID,Timestamp date1,Timestamp date2){
		
		ArrayList kraKpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int rec_ID = 0;
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select emp.T_KPIEmployee_ID,kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "+
					" from 	T_KPIEmployee emp "+
					"  left join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					" left join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+   //ayesha from join to left join
					" where HR_Employee_ID = "+bpID+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"+
					" order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "	;
		
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				kpiEmp_ID=rs.getInt(1);	
				rec_ID = rs.getInt(1);	
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return rec_ID;
	}
	//end

	
	private void refreshData() {

		if(hr_employee_id > 0 && (Timestamp)dateToField.getValue() != null)
		{
			kpiEmp_ID=0;
			saveList.clear();
			countData=0;
						
			int appraiserBP=0;
			int reviewerBP=0;
			appraiserField.setValue("");
			reviewerField.setValue("");
			
			empKpi_List=getkraKpi_List(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
			
			if(kpiEmp_ID > 0){
				X_T_KPIEmployee emp=new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);
				
				X_HR_Department dept = new X_HR_Department(Env.getCtx(),emp.getHR_Department_ID(),null);
				X_HR_Job job = new X_HR_Job(Env.getCtx(),emp.getHR_Job_ID(),null);
				X_HR_Job pjob = new X_HR_Job(Env.getCtx(),emp.getproposedDesig_ID(),null);

				desigField.setValue(job.getName());
				deptField.setValue(dept.getName());
				pdesigField.setValue(pjob.getName());
				IncrementField.setValue(emp.getIncrementAmount());
				
				if(emp.getHR_EmployeeApraiser_ID() > 0){
					MHREmployee appr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeApraiser_ID(),null);
					appraiserBP=appr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(),appraiserBP,null);
					appraiserField.setValue(appb.getName());
				}
				
				if(emp.getHR_EmployeeReviewer_ID() > 0){
					MHREmployee rvr = new MHREmployee(Env.getCtx(),emp.getHR_EmployeeReviewer_ID(),null);
					reviewerBP=rvr.getC_BPartner_ID();
					MBPartner appb = new MBPartner(Env.getCtx(),reviewerBP,null);
					reviewerField.setValue(appb.getName());
				}
				
			}
			else{
				getEmpInfo(m_C_BPartner_ID);
				pdesigField.setValue("");
				IncrementField.setValue(Env.ZERO);
				totalWtField.setValue("");
				
				/*for(int i=0;i<saveList.size();i++)
					{
						Vector line=(Vector)saveList.get(i);	  					
						String del = (String)line.get(9);
						//if(del.equals("E"))
							
					}*/
				saveList.clear();
				countData=0;			
			}
			
			addAlreadyAssignedBPList();
			empKpi_List.clear();
			calculateTotalWeight();

		}		
	}
	//end
}
