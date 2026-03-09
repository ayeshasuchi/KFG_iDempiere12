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
 * @work- This form is to update KRA/KPI score                          *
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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.eevolution.model.X_T_HR_Training;
import org.sysnova.webui.factory.KraKpiScore;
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
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WKraKpiScore extends KraKpiScore implements IFormController, EventListener<Event> , ValueChangeListener 
{

	private CustomForm form = new CustomForm();
	private static final long serialVersionUID = 1L;	
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WKraKpiScore.class);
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
	
	Label termLabel=new Label("Term");
	private Listbox termField = new Listbox();
	
	Label reviewerLabel=new Label("Reviewer");
	private Label reviewerField = new Label();
	
	Label totalWtLabel=new Label("Total Weight");
	private Label totalWtField = new Label();
	
	Label totalSelfScoreLabel=new Label("Total Self Rating Score");
	private Label totalSelfScoreField = new Label();
	
	Label totalScoreLabel=new Label("Total Score");
	private Label totalScoreField = new Label();
	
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

	Timestamp check_probationDate=null;
	Timestamp checkTerm2_probationDate=null;
	int ad_user_id=0;
	
	ArrayList empKpi_List=new ArrayList();
	int kpiEmp_ID=0;
	int termID=0;
	

	/* Start: added by tarif 20/03/2019*/
	
	int kpiEmp_B_ID=0;
	int kpiEmp_B_Det_ID=0;
	
	int loginUser;
	MUser user;
	int loginBP;
	int loginRole;
	MRole role;
	int appraiserBP=0;
	int reviewerBP=0;
	
	boolean functional = true;
	boolean training = false;
	Caption caption1;
	

	Button functionalBtn=null;
	Button behaviorBtn=null;
	Button trainingBtn=null;
	
	ArrayList behavioralList = new ArrayList();
	ArrayList<Object> kpi_B_Score= new ArrayList<Object>();
	ArrayList kpiBehaviorList=new ArrayList();
	
	X_T_KPIKeyArea kraObj;
	X_T_KPIGoalAssessment kpiObj;
	
	
	private Listbox listboxSelfRaring;
	private Listbox listboxAppraiserRaring;
	
	/// @training start
	
	int hr_training_id = 0;
	ArrayList selectTrainingList = new ArrayList();
	Label tAppraiseeReqLbl=new Label("Training Need (By Appraisee's)");		
	Label tAppraiserReqLbl=new Label("Training Need (By Appraiser's )");
	Label tAppraiserDesLbl=new Label("Other Training (By Appraiser's)");
	Label tAppraiseeDesLbl=new Label("Other Training (By Appraisee's)");
//	Label tStatus1Lbl=new Label("Status1");
//	Label tStatus2Lbl=new Label("Status2");
	Listbox tAppraiseeAReqList = new Listbox();
	Listbox tAppraiserAReqList = new Listbox();
	Textbox tAppraiseeDesTxt=new Textbox();
	Textbox tAppraiserDesTxt=new Textbox();
//	Textbox tStatus2Txt = new Textbox();
//	Textbox tStatus1Txt = new Textbox();
	
//	ArrayList trainingList=new ArrayList();
	Vector<Object> trainingList = new Vector<Object>();
	// @training end

	/* End: added by tarif 20/03/2019*/


	public WKraKpiScore()
	{

		// TODO Auto-generated method stub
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
			
			/*Caption caption2 = new Caption("KRA/KPI Info");
			grpSelectProd.appendChild(caption2);
			grpSelectProd.setVisible(false);
			grpSelectProd.setStyle("height:30%;position:absolute;width:98%");
			 appendChild(grpSelectProd);
			
			BtnGroupbox.setStyle("height:4%;width:350px;position:absolute; left:84%; top:54.5%; overflow:auto;border: none");
			 appendChild(BtnGroupbox);
			BtnGroupbox.setVisible(false);

			addBtn = new Button("Add");
			addBtn.setTooltiptext("Press for adding the KRA.");
			//attachmentBtn.setEnabled(false);
			addBtn.addEventListener(Events.ON_CLICK, this);
			addBtn.setStyle("height: 10px; width:150px;font-size:14px;font-weight:bold;color:#380000");
			BtnGroupbox.appendChild(addBtn);*/
			
			/* Start: added by tarif 10/03/2019*/
			functionalBtn = new Button("KRA/KPI");
			functionalBtn.setTooltiptext("Press To View functional.");
			functionalBtn.addEventListener(Events.ON_CLICK, this);
			functionalBtn.setStyle("height: 10px; width:150px;font-size:14px;font-weight:bold;color:green;");
			form.appendChild(functionalBtn);
			functionalBtn.setVisible(false);
			
//			behaviorBtn = new Button("Behavioral Competency");
//			behaviorBtn.setTooltiptext("Press To View Behavioral.");
//			behaviorBtn.addEventListener(Events.ON_CLICK, this);
//			behaviorBtn.setStyle("height: 10px; width:150px;font-size:14px;font-weight:bold;color:#380000");
//			 appendChild(behaviorBtn);
//			behaviorBtn.setVisible(false);
			
			/// @training
			trainingBtn = new Button("Training");
			trainingBtn.setTooltiptext("Press To View Training Info.");
			trainingBtn.addEventListener(Events.ON_CLICK, this);
			trainingBtn.setStyle("height: 10px; width:150px;font-size:14px;font-weight:bold;color:#380000");
			form.appendChild(trainingBtn);
			trainingBtn.setVisible(false);
			/* End: added by tarif 10/03/2019*/
			
			caption1 = new Caption("KRA/KPI");
			grpSelectProd1.setStyle("height:55%;width:98%;position:absolute;overflow:auto");
			form.appendChild(grpSelectProd1);
			grpSelectProd1.appendChild(caption1);
			grpSelectProd1.setVisible(false);	
			
			Caption caption2 = new Caption("Total");
			//grpSelectProd.appendChild(caption2);
			grpSelectProd.setVisible(false);
			grpSelectProd.setStyle("height:7%;position:absolute;top:85%;width:98%");
			form.appendChild(grpSelectProd);

			confirmPanel.setStyle("height:3%;width:55%;top:93%;left:0%;position:absolute");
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
		row1.appendCellChild(empLabel.rightAlign(),1);
		row1.appendCellChild(empField.getComponent(),1);
		
		empIDLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(empIDLabel.rightAlign(),1);
		row1.appendCellChild(empIDField,1);	
		
		deptLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(deptLabel.rightAlign(),1);
		row1.appendCellChild(deptField,1);
		
		desigLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(desigLabel.rightAlign(),1);
		row1.appendCellChild(desigField,1);
		
		orgLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField,1);	
		
	//	joinDateLabel.setStyle("font-weight: bold;color:#666699");
	//	row1.appendChild(joinDateLabel.rightAlign());
	//	row1.appendChild(joinDateField);	
		
		appraiserLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(appraiserLabel.rightAlign(),1);
		row1.appendCellChild(appraiserField,1);
		
		reviewerLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(reviewerLabel.rightAlign(),1);
		row1.appendCellChild(reviewerField,2);
		
		//row1.setSpans("1,3,1,3");
		
		row1 = rows.newRow();	
		dateFromLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateFromLabel.rightAlign(),1);
		row1.appendCellChild(dateFromField.getComponent(),2);	
		dateFromField.addValueChangeListener(this);

		dateToLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateToLabel.rightAlign(),1);
		row1.appendCellChild(dateToField.getComponent(),2);
		dateToField.addValueChangeListener(this);
		
		KeyNamePair[] termKeyNamePair = null;
		termField.setRows(1);
		termField.setMold("select");
		
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "Select"));
		list1.add(new KeyNamePair(1, "1st"));
		//list1.add(new KeyNamePair(2, "2nd")); //==============blocked on 16-05-2016 for temporary

        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        termKeyNamePair=retValue1;

		for (int i = 0; i < termKeyNamePair.length; i++)
		{
			termField.appendItem(termKeyNamePair[i].getName(), termKeyNamePair[i]);
		}		
		termLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(termLabel.rightAlign(),1);
		termField.setWidth("68px");
		row1.appendCellChild(termField);
		termField.addActionListener(this);
		
		//row1.setSpans("1,1,1,1,1,1,1,2,1,2");

		pdesigLabel.setStyle("font-weight: bold;color:#666699");
		KeyNamePair[] designationKeyNamePair = getDesignation();
		pdesigField.setRows(1);
		pdesigField.setMold("select");
		pdesigField.setWidth("68px");

		for (int i = 0; i < designationKeyNamePair.length; i++)
		{
			pdesigField.appendItem(designationKeyNamePair[i].getName(), designationKeyNamePair[i]);
		}	
		row1.appendCellChild(pdesigLabel.rightAlign(),1);
		pdesigField.setEnabled(true);
		row1.appendCellChild(pdesigField,1);
		pdesigField.addEventListener(Events.ON_SELECT, this);	
		
		IncrementLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(IncrementLabel.rightAlign(),1);
		//IncrementField.setWidth("100px");
		row1.appendCellChild(IncrementField.getComponent(),1);
		
		KeyNamePair[] isAgreeKeyNamePair = null;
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
		row1.appendCellChild(isAgreeLabel.rightAlign(),1);
		isAgreeField.setWidth("70px");
		row1.appendCellChild(isAgreeField,1);
			
		//grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		LeaveColRow = productRows.newRow();

		totalWtLabel.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(totalWtLabel.rightAlign(),1);
		LeaveColRow.appendCellChild(totalWtField,1);
		totalWtField.setStyle("font-weight: bold;color:#0000FF;font-size : 16px;");
		
		
		totalSelfScoreLabel.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(totalSelfScoreLabel.rightAlign(),1);
		LeaveColRow.appendCellChild(totalSelfScoreField,1);
		totalSelfScoreField.setStyle("font-weight: bold;color:#0000FF;font-size : 16px;");
		
		totalScoreLabel.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(totalScoreLabel.rightAlign(),1);
		LeaveColRow.appendCellChild(totalScoreField,1);
		totalScoreField.setStyle("font-weight: bold;color:#0000FF;font-size : 16px;");
		
		//EmpListPanel.setStyle("height:100%; width:98%;position:absolute; left :0%;right:0%");
		EmpListPanel.appendChild(productLayout);
		grpSelectProd.appendChild(EmpListPanel);
		
		pdesigField.setEnabled(false);
		IncrementField.setReadWrite(false);
		isAgreeField.setEnabled(false);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);			

	}
	
	private KeyNamePair[] getDesignation()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"Select Distinct job.hr_job_id,job.name as name from "
				+" hr_job as job "
				+" where job.isActive='Y' "
				+" and (job.ad_client_id = 0 or job.ad_client_id = " +AD_Client_ID+ ")"
				+" order by name" ;
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	public void clearAll(){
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
		if(empKpi_List != null){
			empKpi_List.clear();
		}
		if(m_deleteList != null){
			m_deleteList.clear();
		}
		

		/* Start: added by tarif 20/03/2019*/

		if(behavioralList != null){
			behavioralList.clear();
		}
		if(kpi_B_Score != null){
			kpi_B_Score.clear();
		}
		if (trainingList != null) {
			trainingList.clear();
		}
		
		totalWtField.setValue("");
		totalScoreField.setValue("");	
		totalSelfScoreField.setValue("");

		/* End: added by tarif 20/03/2019*/
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();

		Object value = e.getNewValue();
		Object value2=empField.getValue();
		if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				clearAll();
				empField.setValue(value);

				m_C_BPartner_ID = ((Integer)value).intValue();
				getEmpInfo(m_C_BPartner_ID);
				
				//check_probationDate=rs.getTimestamp(12);
				grpSelectProd.setVisible(true);
				BtnGroupbox.setVisible(true);
				grpSelectProd1.setVisible(true);	
				

				/* Start: added by tarif 20/03/2019*/
//				if (hr_employee_id > 0) {
//					kpiBehaviorList=getkraKpi_ListAsBehavior();  ///* added by tarif 10/03/2019*/
//					
//				}								
				functionalBtn.setVisible(true);
//				behaviorBtn.setVisible(true);
				trainingBtn.setVisible(true);
				functional = true;
				training = false;
				caption1.setLabel("KRA/KPI");
				functionalBtn.setStyle("color:green");
//				behaviorBtn.setStyle("color:#380000;");
				trainingBtn.setStyle("color:#380000;");
				
				addAlreadyAssignedBPList();
				calculateTotalWeight();
				calculateScore();
				
				if(kpiEmp_ID <= 0){
					totalWtField.setValue("");
					totalScoreField.setValue("");
					totalSelfScoreField.setValue("");
				}
				
				/* End: added by tarif 20/03/2019*/
			}
			else{
				empField.setValue(value2);
			}
		}
		if (name.equals("dateFrom"))
		{
			if(value !=null)
			{	
				functional = true;
				training = false;
				 clearAll();
//				if (functional) {
					addAlreadyAssignedBPList();
					calculateTotalWeight();
					calculateScore();	
					if(kpiEmp_ID <= 0){
						totalWtField.setValue("");
						totalScoreField.setValue("");
						totalSelfScoreField.setValue("");
					}
//				}
//				else if(training){
//					caption1.setLabel("Training");
//					pdesigField.setEnabled(false);
//					IncrementField.setReadWrite(false);
//					
//					 clearAll();
//					 AddAlreadyAssignedBPListAsTraining();
//					
//					
//				}
//				else{
//					if (hr_employee_id>0) {
//						 AddExistingBehaviorList(hr_employee_id);
//						if (reviewerField.getValue() != "" || appraiserField.getValue() !="") {
//							 AddAlreadyAssignedBPListAsBehavior();
//						}
//						if (kpiEmp_B_ID>0) {
//							 AddExistingBehaviorDetailsList();
//						}
//						if (kpi_B_Score.size()>0 && kpi_B_Score !=null) {
//							 FillExistingBehaviorDetailsList();
//						}
//						if(kpiEmp_B_ID <= 0){
//							totalWtField.setValue("");
//							totalScoreField.setValue("");
//							totalSelfScoreField.setValue("");
//		
//						}
//					}
//				}				
			}
		}
		if (name.equals("dateTo"))
		{
			if(value !=null)
			{
				functional = true;
				training = false;
				 clearAll();
				if (functional) {
					addAlreadyAssignedBPList();
					calculateTotalWeight();
					calculateScore();
					if(kpiEmp_ID <= 0){
						totalWtField.setValue("");
						totalScoreField.setValue("");
						totalSelfScoreField.setValue("");

					}	
				}
				else if(training){
					caption1.setLabel("Training");
					pdesigField.setEnabled(false);
					IncrementField.setReadWrite(false);
					
					 clearAll();
					 AddAlreadyAssignedBPListAsTraining();
					
				}
//				else{
//					
//					if (hr_employee_id>0) {
//						 AddExistingBehaviorList(hr_employee_id);
//						if (reviewerField.getValue() != "" || appraiserField.getValue() !="") {
//							 AddAlreadyAssignedBPListAsBehavior();
//						}
//						if (kpiEmp_B_ID>0) {
//							 AddExistingBehaviorDetailsList();
//						}
//						if (kpi_B_Score.size()>0 && kpi_B_Score !=null) {
//							 FillExistingBehaviorDetailsList();
//						}
//						if(kpiEmp_B_ID <= 0){
//							totalWtField.setValue("");
//							totalScoreField.setValue("");
//							totalSelfScoreField.setValue("");
//		
//						}
//					}
//				}
				
				/*if(hr_employee_id > 0 && (Timestamp)dateFromField.getValue() != null && termID > 0 && (Timestamp)dateToField.getValue() != null)
				{
					kpiEmp_ID=0;
					empKpi_List=getkraKpi_List(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
					addAlreadyAssignedBPList();
					calculateTotalWeight();
					calculateScore();
					empKpi_List.clear();
					
					if(kpiEmp_ID <= 0){
						totalWtField.setValue("");
						totalScoreField.setValue("");
					}

				}	*/			
			}
		}
	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Listbox){
			if (source == termField){
				
				termID=0;
				ListItem listTerm = termField.getSelectedItem();
				Object termValue =null;
				KeyNamePair termKeyNamePair = null;
				
				if ( listTerm != null)
				{
					termKeyNamePair = (KeyNamePair) listTerm.getValue();
					termValue= termKeyNamePair.getKey();
					termID=Integer.valueOf( termValue+"").intValue();
				}
				
				/* Add: added by tarif 20/03/2019*/
				if (functional) {
					caption1.setLabel("KRA/KPI");
					pdesigField.setEnabled(true);
					IncrementField.setReadWrite(true);
					addAlreadyAssignedBPList();	
					calculateTotalWeight();
					calculateScore();
					if(kpiEmp_ID <= 0){
						totalWtField.setValue("");
						totalScoreField.setValue("");
						totalSelfScoreField.setValue("");
					}
				}
				
				//@training
//				else if(training){
//					caption1.setLabel("Training");
//					pdesigField.setEnabled(false);
//					IncrementField.setReadWrite(false);
//					
//					 clearAll();
//					 AddAlreadyAssignedBPListAsTraining();
//					if(kpiEmp_ID > 0){
//						 LoadTraining();
//						 FillTrainingInfo();
//					}else{
//						 ClearTrainingFields();
//					}
//					
//				}
//				else {
//					caption1.setLabel("Behavioral Competency");
//					pdesigField.setEnabled(false);
//					IncrementField.setReadWrite(false);
//					 clearAll();
//					 AddAlreadyAssignedBPListAsBehavior();
//					if (hr_employee_id>0) {
//						 AddExistingBehaviorList(hr_employee_id);	
//					}
//					if (kpiEmp_B_ID>0) {
//						 AddExistingBehaviorDetailsList();
//					}
//					if (kpi_B_Score.size()>0 && kpi_B_Score !=null) {
//						 FillExistingBehaviorDetailsList();
//					}
//				}
				/* End: added by tarif 20/03/2019*/
						
			}
			else if(saveList != null && saveList.size() > 0){
				try {
					
				
				for(int i=0;i<saveList.size();i++){
					
					Vector line=(Vector)saveList.get(i);
									
					Label scoreBox = (Label)line.get(11);

					String weightage = ((Label)line.get(5)).getValue();
					BigDecimal weight= new BigDecimal(weightage);
					
					Listbox appRateList=(Listbox)line.get(9);
					int appRateID=0;
					ListItem listappRate = appRateList.getSelectedItem();
					Object appRatevalue =null;
					KeyNamePair appRateKeyNamePair = null;
					
					if ( listappRate != null)
					{
						appRateKeyNamePair = (KeyNamePair) listappRate.getValue();
						appRatevalue= appRateKeyNamePair.getKey();
						appRateID=Integer.valueOf( appRatevalue+"").intValue();
					}
					
					//Checkbox isRating=(Checkbox)line.get(6);
					if(source == appRateList )
					{	
						BigDecimal score=Env.ZERO;
						if(appRateID > 0){
							score=(new BigDecimal(appRateID).multiply(weight)).divide(new BigDecimal(100));
						}
						scoreBox.setValue(""+score);
					}
					
					Label scoreBox1 = (Label)line.get(15);

					String weightage1 = ((Label)line.get(5)).getValue();
					BigDecimal weight1= new BigDecimal(weightage1);
					
					Listbox selfRateList=(Listbox)line.get(7);
					int selfRateID=0;
					ListItem listSelfRate = selfRateList.getSelectedItem();
					Object selfRatevalue =null;
					KeyNamePair selfRateKeyNamePair = null;
					
					if ( listSelfRate != null)
					{
						selfRateKeyNamePair = (KeyNamePair) listSelfRate.getValue();
						selfRatevalue= selfRateKeyNamePair.getKey();
						selfRateID=Integer.valueOf(selfRatevalue+"").intValue();
					}
					
					if(source == selfRateList )
					{	
						BigDecimal score=Env.ZERO;
						if(selfRateID > 0){
							score=(new BigDecimal(selfRateID).multiply(weight)).divide(new BigDecimal(100));
						}
						scoreBox1.setValue(""+score);
					}
				}				
				calculateScore();
				} catch (Exception e2) {
					// TODO: handle exception
				}		
			}
			
			/* Start: added by tarif 20/03/2019*/
//			else if(!functional && behavioralList != null && behavioralList.size() > 0){
//				try {
////				 CalculateWeightBehavioral();
//				BigDecimal weight = Env.ZERO;
//				/*To find the total number of Competency*/
//				int TotalCom = 0;
//				int id = 0;
//				for(int i=0;i<behavioralList.size();i++){
//					Vector line=(Vector)behavioralList.get(i);
//					if (id != Integer.parseInt(line.get(5).toString())) {
//						id = Integer.parseInt(line.get(5).toString());
//						TotalCom++;	
//					}
//				}
//				
//				for(int i=0;i<behavioralList.size();i++){
//					
//					Vector line=(Vector)behavioralList.get(i);
//					
////					int id = Integer.parseInt(line.get(5).toString());
//					BigDecimal rs100 = new BigDecimal(100);
//					weight = rs100.divide(new BigDecimal(TotalCom));
//					
//					Label scoreBox = (Label)line.get(4);
//					
//					Listbox appRateList=(Listbox)line.get(3);
//					int appRateID=0;
//					ListItem listappRate = appRateList.getSelectedItem();
////					Object appRatevalue =null;
////					KeyNamePair appRateKeyNamePair = null;
//					
//					if ( listappRate != null)
//					{						
//						appRateID=(Integer)(listappRate.getValue());
//					}
//					
//					if(source == appRateList )
//					{	
//						if (appRateList != null) {
//							BigDecimal score=Env.ZERO;
//							if(appRateID > 0){
//								score=(new BigDecimal(appRateID).multiply(weight)).divide(new BigDecimal(100));
//							}
//							scoreBox.setValue(""+score.setScale(3, RoundingMode.HALF_UP));
//						}
//					}
//					
//					Label scoreBox1 = (Label)line.get(2);
//					
//					Listbox selfRateList=(Listbox)line.get(1);
//					int selfRateID=0;
//					ListItem listSelfRate = selfRateList.getSelectedItem();
////					Object selfRatevalue =null;
////					KeyNamePair selfRateKeyNamePair = null;
//					
//					if ( listSelfRate != null)
//					{
//						selfRateID= (Integer) listSelfRate.getValue();
//					}
//					
//					if(source == selfRateList )
//					{	if (selfRateList != null) {
//					
//							BigDecimal score=Env.ZERO;
//							if(selfRateID > 0){
//								score=(new BigDecimal(selfRateID).multiply(weight)).divide(new BigDecimal(100));
//							}
//							scoreBox1.setValue(""+score.setScale(3, RoundingMode.HALF_UP));
//							
//						}
//					}
//				}				
//				calculateScore();
//				} catch (Exception e2) {
//					// TODO: handle exception
//				}		
//			}
			/* End: added by tarif 20/03/2019*/
			
		}
		/* Start: added by tarif 20/03/2019*/
		else if (source == functionalBtn){
			functional = true;
			training = false;
			isAgreeField.setEnabled(false);
			isAgreeField.setSelectedIndex(0);
			pdesigField.setEnabled(true);
			IncrementField.setReadWrite(true);
			caption1.setLabel("KRA/KPI");
			addAlreadyAssignedBPList();	
			calculateTotalWeight();
			calculateScore();
			functionalBtn.setStyle("color:green");
//			behaviorBtn.setStyle("color:#380000;");
			trainingBtn.setStyle("color:#380000");
		}
//		else if (source == behaviorBtn){
//			functional = false;
//			training = false;
//			isAgreeField.setEnabled(false);
//			isAgreeField.setSelectedIndex(0);
//			pdesigField.setEnabled(false);
//			IncrementField.setReadWrite(false);
//			caption1.setLabel("Behavioral Competency");
//			functionalBtn.setStyle("color:#380000");
//			trainingBtn.setStyle("color:#380000");
//			behaviorBtn.setStyle("color:green");
//			 clearAll();
//			
//			if (hr_employee_id>0) {
//				 AddExistingBehaviorList(hr_employee_id);
//				if (reviewerField.getValue() != "" || appraiserField.getValue() !="") {
//					 AddAlreadyAssignedBPListAsBehavior();	
//				}
//				if (kpiEmp_B_ID>0) {
//					 AddExistingBehaviorDetailsList();
//				}
//				if (kpi_B_Score.size()>0 && kpi_B_Score !=null) {
//					 FillExistingBehaviorDetailsList();
//				}
//			}
//		}
		//@training
		else if (source == trainingBtn){
			functional = false;
			training = true;
			isAgreeField.setEnabled(false);
			isAgreeField.setSelectedIndex(0);
			pdesigField.setEnabled(false);
			IncrementField.setReadWrite(false);
			
			
			caption1.setLabel("Training");
			functionalBtn.setStyle("color:#380000");
//			behaviorBtn.setStyle("color:#380000");
			trainingBtn.setStyle("color:green");
			
			 clearAll();
			 AddAlreadyAssignedBPListAsTraining();
//			if(kpiEmp_ID > 0){
//				 LoadTraining();
//				 FillTrainingInfo();
//			}
//			else{
//				 ClearTrainingFields();
//			}
			
		}
		/* End: added by tarif 20/03/2019*/
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if (functional) { 			
				isCheck();
			}
			else if(training){
				/*boolean ask=FDialog.ask(m_WindowNo, this," Do you want to save ?");
				if(ask)
				{	
					 cmd_save_Training();
				}*/
				
				
				try {
					FDialog.ask(m_WindowNo, form,"", " Do you want to save ?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									cmd_save_Training();
								}
								
						}
					});
				} 
				catch (Exception e1) {
					
				}
			}
//			else{
//				boolean ask=FDialog.ask(m_WindowNo, this," Do you want to save ?");
//				if(ask)
//				{	
//					 cmd_save_Behavioral();
//				}
//			}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}		
	}

//	private void SetAppraisalName(String type){
//		
//		String sql= " ";
//		
//		try
//		{
//			PreparedStatement pstmt = DB.prepareStatement(sql, null);
//			ResultSet rs = pstmt.executeQuery();
//			while (rs.next())
//			{				
//				appraiserField.setValue(rs.getString(1));
//			}
//			rs.close();
//			pstmt.close();
//		}
//		catch (SQLException e)
//		{
//			log.log(Level.SEVERE, sql.toString(), e);			
//		}
//	}
	private void getEmpInfo(int bpartner_id)
	{

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
				+"Select 	Distinct emp.hr_employee_ID,emp.value,emp.name, emp.hr_job_id,job.name as desig, dept.HR_Department_ID, dept.name as dept" 
				+",emp.startDate as doj,appr.name as appraisal,su.ad_user_id as appraiserID "
				+",usr.AD_User_ID,(date_trunc('day',cast((cast(emp.startDate as date) + '6 month'::interval)as date))-1) as check_probationDate "
				+" ,case when reviewer.name is null then rsu.name else reviewer.name end as reviewer,rsu.ad_user_id as reviewerID "
				+" , (Select name from ad_org where ad_org_id=emp.ad_org_id) org"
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
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{				
				empIDField.setValue(rs.getString(2));
				desigField.setValue(rs.getString(5));
				deptField.setValue(rs.getString(7));
				joinDateField.setValue(rs.getString(8));
				//appraiserField.setValue(rs.getString(9));
				//reviewerField.setValue(rs.getString(13));
				orgField.setValue(rs.getString(15));

				hr_employee_id=rs.getInt(1);
				hr_job_id=rs.getInt(4);
				hr_department_id=rs.getInt(6);
				appraiser_id=rs.getInt(10);
				ad_user_id=rs.getInt(11);
				check_probationDate=rs.getTimestamp(12);
				reviewer_id=rs.getInt(14);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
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
	}
	
	private int getEmpGoalsheet(int bpartner_id) //,Timestamp date1,Timestamp date2
	{
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Timestamp date1=(Timestamp)dateFromField.getValue();
		Timestamp date2=(Timestamp)dateToField.getValue();
		int kpiEmp_ID=0;
		
		String sql= " Select emp.T_KPIEmployee_ID "+
					" from 	T_KPIEmployee emp "+
					" join hr_employee em on (emp.hr_employee_ID=em.hr_employee_ID) "+
					" where em.C_BPartner_ID = "+bpartner_id+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"
						;
				
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{				
				kpiEmp_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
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
		return kpiEmp_ID;
		
	}
	
	private ArrayList getkraKpi_List(int bpID,Timestamp date1,Timestamp date2){
		
		ArrayList kraKpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select emp.T_KPIEmployee_ID,kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "+
					" ,(date_trunc('day',cast((cast(dateFrom as date) + '6 month'::interval)as date))-1) as checkTerm2_probationDate "+
					" from 	T_KPIEmployee emp "+
					" join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					" join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+
					" where HR_Employee_ID = "+bpID+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"+
					" order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "	;
		
		
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){	
				Vector<Object> line = new Vector<Object>();
				kpiEmp_ID=rs.getInt(1);
				checkTerm2_probationDate=rs.getTimestamp(4);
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
		return kraKpi_List;
	}
	

	
	
	/* Start: added by tarif 20/03/2019*/
	
	/// @ training
	private void LoadTraining(){
		trainingList.clear();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;

		String sql= "select t_hr_training_id, t_kpiemployee_id, trainingno1, trainingno3,"
				+ " traingother1,traingother2,status3, status4 "
				+ "from t_hr_training where t_kpiemployee_id="+kpiEmp_ID+" AND AD_Client_ID = "+AD_Client_ID+" AND isactive='Y'";
		
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){
				trainingList.add(rs.getString(1));
				trainingList.add(rs.getString(2));
				trainingList.add(rs.getString(3));
				trainingList.add(rs.getString(4));
				trainingList.add(rs.getString(5));
				trainingList.add(rs.getString(6));
				trainingList.add(rs.getString(7));
				trainingList.add(rs.getString(8));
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
	}
	
	private void FillTrainingInfo(){
		if (trainingList.size() > 0 && trainingList != null) {
			hr_training_id = Integer.parseInt(trainingList.get(0).toString());
			if(trainingList.get(2)== null){
				tAppraiseeAReqList.setSelectedIndex(0);
			}
			else{
				tAppraiseeAReqList.setSelectedIndex(Integer.parseInt(trainingList.get(2).toString()));
				
			}
			if(trainingList.get(4)!= null){
				tAppraiseeDesTxt.setValue(trainingList.get(4).toString());
			}
			if(trainingList.get(3) == null){
				tAppraiserAReqList.setSelectedIndex(0);
			}
			else{
				tAppraiserAReqList.setSelectedIndex(Integer.parseInt(trainingList.get(3).toString()));
				
			}
			if(trainingList.get(5) == null){
				tAppraiserDesTxt.setValue(trainingList.get(5).toString());
			}
			
//			tStatus1Txt.setValue(line.get(6).toString());
//			tStatus2Txt.setValue(line.get(7).toString());
		
		}
	}
	
	private void ClearTrainingFields(){
		
		tAppraiseeAReqList.setSelectedIndex(0);				
		tAppraiserAReqList.setSelectedIndex(0);
		tAppraiseeDesTxt.setValue("");
		tAppraiserDesTxt.setValue("");
//		tStatus1Txt.setValue("");
//		tStatus2Txt.setValue("");
	}
	
/*	private ArrayList getkraKpi_ListAsBehavior(){
		
		ArrayList kraKpi_BList=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= "select  competency.name, details.name, area.name,details.help, competency.T_KPIB_Competence_ID, area.t_kpib_area_id, competency.help" + 
				" from T_KPIB_Competence AS competency" + 
				" left join T_KPIB_Area as area on area.T_KPIB_Competence_ID = competency.T_KPIB_Competence_ID" + 
				" left join T_KPIB_Levelwisegoal as details on details.t_kpib_area_id =  area.t_kpib_area_id" + 
				" WHERE details.name = (select name from T_KPIB_Levelwisegoal where" + 
				" CAST(coalesce((select list.value from hr_employee as emp " + 
				" left join hr_job as job on job.hr_job_id = emp.hr_job_id" + 
				" left join hr_list as list on list.hr_list_id = job.hr_list_id" + 
				" where emp.hr_employee_id = '"+hr_employee_id+"'), '0') AS integer)" + 
				" between jgfrom AND jgto AND t_kpib_area_id = '1000000') ORDER BY competency.T_KPIB_Competence_ID, area.t_kpib_area_id";
		
//		
//		String sql= " select competency.name, details.name, area.name,details.help"+
//				" from T_KPIB_Competence AS competency"+
//				" left join T_KPIB_Area as area on area.T_KPIB_Competence_ID = competency.T_KPIB_Competence_ID"+
//				" left join T_KPIB_Levelwisegoal as details on details.t_kpib_area_id =  area.t_kpib_area_id";
////				" where HR_Employee_ID = "+bpID+"";
////				" order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "	;
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				Vector<Object> line = new Vector<Object>();
//				kpiEmp_ID=rs.getInt(1);
//				checkTerm2_probationDate=rs.getTimestamp(4);
				line.add(rs.getString(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				line.add(rs.getString(6));
				line.add(rs.getString(7));
				kraKpi_BList.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return kraKpi_BList;
	}
	
	private void AddExistingBehaviorList(int bpartner_id)
	{
		appraiserField.setValue("");
		reviewerField.setValue("");
		isAgreeField.setValue("");
		Timestamp dateFrom=(Timestamp)dateFromField.getValue();
		Timestamp dateTo=(Timestamp)dateToField.getValue();
		kpiEmp_B_ID=0;
		
		String sql = "Select beh.t_kpibehaviour_id, u_app.hr_employee_id, u_app.name, u_reviewer.hr_employee_id, u_reviewer.name, beh.remarks from t_kpibehaviour as beh"
				+ " left join hr_employee as u_app on beh.hr_employeeapraiser_id = u_app.hr_employee_id"
				+ " left join hr_employee as u_reviewer on beh.hr_employeereviewer_id = u_reviewer.hr_employee_id"
				+ " WHERE beh.hr_employee_id = '"+bpartner_id+"'"
				+ " AND trunc(beh.dateFrom) = '"+dateFrom+"' and trunc(beh.dateto)= '"+dateTo+"'";
		
		String sql1= "Select t_kpibehaviour_id, hr_employeeapraiser_id, hr_employeereviewer_id From t_kpibehaviour"
				+ " WHERE hr_employee_id = '"+bpartner_id+"'"
				+ " AND trunc(dateFrom) = '"+dateFrom+"' and trunc(dateto)= '"+dateTo+"'";
				
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{				
				kpiEmp_B_ID=rs.getInt(1);
				
				appraiserField.setValue(rs.getString(3));
				reviewerField.setValue(rs.getString(5));
				isAgreeField.setEnabled(true);
				String isAgree = rs.getString(6);
				if (isAgree != null) {
					if (isAgree.equals("Y")) {
						isAgreeField.setSelectedIndex(1);
					}
					else if (isAgree.equals("N")) {
						isAgreeField.setSelectedIndex(2);
					}
					else{isAgreeField.setSelectedIndex(0);}	
				}
				else{isAgreeField.setSelectedIndex(0);}
				
				
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}		
	}
	
	private void AddExistingBehaviorDetailsList()
	{
		String sql= "SELECT com.t_kpib_competencyscore_id ,com.appraiserrating1, com.apraisercomments, com.selfrating1, com.selfcomments"
				+ " From t_kpib_competencyscore as com"
				+ " join t_kpibehaviour as escore on escore.t_kpibehaviour_id = com.t_kpibehaviour_id"
				+ " WHERE escore.t_kpibehaviour_id = '"+kpiEmp_B_ID+"' order by com.t_kpib_competencyscore_id";
				
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while(rs.next()){	
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				line.add(rs.getString(3));
				line.add(rs.getBigDecimal(4));
				line.add(rs.getString(5));
				kpi_B_Score.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}		
	}
	
	private void FillExistingBehaviorDetailsList(){
		try {
			
		if(!functional && behavioralList != null && behavioralList.size() > 0){
//			 CalculateWeightBehavioral();
			BigDecimal weight = Env.ZERO;
			int TotalCom = 0;
			int id = 0;
			int kpiScoreCount = 0;
			for(int i=0;i<behavioralList.size();i++){
				Vector line=(Vector)behavioralList.get(i);
				if (id != Integer.parseInt(line.get(5).toString())) {
					id = Integer.parseInt(line.get(5).toString());
					TotalCom++;	
				}
			}
			
			for(int i=0;i<behavioralList.size() ;i++){
				
				Vector line=(Vector)behavioralList.get(i);

				if (id != Integer.parseInt(line.get(5).toString())) {
					
					if (kpi_B_Score.size()>0 && kpi_B_Score !=null) {
						
						
					Vector lineKpiScore=(Vector)kpi_B_Score.get(kpiScoreCount);
					
					BigDecimal rs100 = new BigDecimal(100);
					weight = rs100.divide(new BigDecimal(TotalCom));
					
					Label scoreBox = (Label)line.get(4);
					Textbox appCommentBox = (Textbox)line.get(8);

					int appRateID=Integer.parseInt(lineKpiScore.get(1).toString());
					
					Listbox appRateList=(Listbox)line.get(3);
					int seletedAppItem =  RatingSelectedIndex(appRateID);
					appRateList.setSelectedIndex(seletedAppItem);


					BigDecimal score1=Env.ZERO;
					
					if(appRateID >= 0){
						score1=(new BigDecimal(appRateID).multiply(weight)).divide(new BigDecimal(100));
						scoreBox.setValue(""+score1.setScale(3, RoundingMode.HALF_UP));
					}
					
					if (lineKpiScore.get(2) != null && lineKpiScore.get(2) !="") {
						appCommentBox.setValue(lineKpiScore.get(2).toString());
					}
					
					Label scoreBox1 = (Label)line.get(2);
					Textbox selfCommentBox = (Textbox)line.get(7);
						
					int selfRateID=Integer.parseInt(lineKpiScore.get(3).toString());

					Listbox selfRateList=(Listbox)line.get(1);
					int seletedSelfItem =  RatingSelectedIndex(selfRateID);
					selfRateList.setSelectedIndex(seletedSelfItem);
					
					
					
					BigDecimal score2=Env.ZERO;
					if(selfRateID >= 0){
						score2=(new BigDecimal(selfRateID).multiply(weight)).divide(new BigDecimal(100));
						scoreBox1.setValue(""+score2.setScale(3, RoundingMode.HALF_UP));
					}
					
					if (lineKpiScore.get(4) != null && lineKpiScore.get(4) !="") {
						selfCommentBox.setValue(lineKpiScore.get(4).toString());
					}
					
					id = Integer.parseInt(line.get(5).toString());
					kpiScoreCount++;
					
					}
				}
			}
			
			 calculateScore();
		}
		} catch (Exception e2) {
			// TODO: handle exception
		}		
	}
	private int RatingSelectedIndex(int index){
		int selected = 0;
		if (index == 1) {
			selected = 5;
		}
		else if (index == 2) {
			selected = 4;
		}else if (index == 3) {
			selected = 3;
		}
		else if (index == 4) {
			selected = 2;
		}
		else if (index == 5) {
			selected = 1;
		}
		else if (index == 0) {
			selected = 6;
		}
		return selected;
	}
	
	public void  AddAlreadyAssignedBPListAsBehavior()
	{
		try {
		assignedEmpRow = assignedEmpRows.newRow();
		assignedEmpRow1 = kraRows1.newRow();
		
		assignedEmpRow.setStyle("height:18px");
		assignedEmpRow.setStyle("height:18px");
		
		Label t=new Label("Sl");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
		
		t=new Label("Competency");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);

		t=new Label("Level");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
		
		t=new Label("Area");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
		
		t=new Label("Details");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
				
		t=new Label("Self Rating");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
		
		t=new Label("Score");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
		
		t=new Label("Self Comment");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
		
		t=new Label("Appraiser's Rating");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
						
		t=new Label("Score");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);
		
		t=new Label("Appraiser's Comment");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendChild(t);

		int behaviorId= 0;
		int count = 1;
		String com = "";
		boolean idCom = false;

		if (kpiBehaviorList == null || kpiBehaviorList.size() < 1) {
			kpiBehaviorList=getkraKpi_ListAsBehavior();
		}
		
		for(int i=0;i<kpiBehaviorList.size();i++){
			
			Vector line=(Vector)kpiBehaviorList.get(i);
			Vector saveLine=new Vector();
			
			assignedEmpRow = assignedEmpRows.newRow();
			
			if (behaviorId != Integer.parseInt(line.get(4).toString()) ) {
				Label sl=new Label(String.valueOf(count));
				assignedEmpRow.appendChild(sl);
				com = line.get(0).toString();
				String help = line.get(6).toString();
				Label competency=new Label(com.concat(" - ".concat(help)));
				assignedEmpRow.appendChild(competency);
				
				Label level=new Label(line.get(1).toString());
				assignedEmpRow.appendChild(level);
				behaviorId = Integer.parseInt(line.get(4).toString());
				idCom = false;
				count++;
			}
			else {
				Label sl=new Label();
				assignedEmpRow.appendChild(sl);
				
				Label competency=new Label();
				assignedEmpRow.appendChild(competency);
				
				Label level=new Label();
				assignedEmpRow.appendChild(level);
				behaviorId = Integer.parseInt(line.get(4).toString());
				idCom = true;
			}
			
			Label area=new Label(line.get(2).toString());
			assignedEmpRow.appendChild(area);
			saveLine.add(area);
			
			
			String det=line.get(3).toString().replaceAll("#","\n");
			Label details=new Label();
			assignedEmpRow.appendChild(details);
			details.setValue(det);
			details.setMultiline(true);
			Textbox selfComment=new Textbox();
			Textbox appraiserComment=new Textbox();

			Label score1=new Label();
			Label score=new Label();
			
			if (!idCom) {				
				listboxSelfRaring = new Listbox();
				listboxSelfRaring.setRows(1);
				listboxSelfRaring.setMold("select");
				listboxSelfRaring.appendItem("-Select-", -1);
				listboxSelfRaring.appendItem("Exceeds Expectations (EE)", 5);
				listboxSelfRaring.appendItem("Fully Meet Expectations (FME)", 4);
				listboxSelfRaring.appendItem("Met Expectations (ME)", 3);
				listboxSelfRaring.appendItem("Partially Met Expectations (PME)", 2);
				listboxSelfRaring.appendItem("Requires Significant Improvement (RSI)", 1);
				listboxSelfRaring.appendItem("Does not Meet Expectation (DME)", 0);
				assignedEmpRow.appendChild(listboxSelfRaring);
				listboxSelfRaring.addActionListener(this);
				
				listboxSelfRaring.setWidth("85px");
				
				assignedEmpRow.appendChild(score1);
				
				assignedEmpRow.appendChild(selfComment);
				
				listboxAppraiserRaring = new Listbox();
				listboxAppraiserRaring.setRows(1);
				listboxAppraiserRaring.setMold("select");
				listboxAppraiserRaring.appendItem("-Select-", -1);
				listboxAppraiserRaring.appendItem("Exceeds Expectations (EE)", 5);
				listboxAppraiserRaring.appendItem("Fully Meet Expectations (FME)", 4);
				listboxAppraiserRaring.appendItem("Met Expectations (ME)", 3);
				listboxAppraiserRaring.appendItem("Partially Met Expectations (PME)", 2);
				listboxAppraiserRaring.appendItem("Requires Significant Improvement", 1);
				listboxAppraiserRaring.appendItem("Does not Meet Expectation (DME)", 0);
				assignedEmpRow.appendChild(listboxAppraiserRaring);
				listboxAppraiserRaring.addActionListener(this);
				
				listboxAppraiserRaring.setWidth("85px");
				
				assignedEmpRow.appendChild(score);
				
				assignedEmpRow.appendChild(appraiserComment);
				
				saveLine.add(listboxSelfRaring);
				saveLine.add(score1);
				saveLine.add(listboxAppraiserRaring);
				saveLine.add(score);
			}
			else {
				listboxSelfRaring = new Listbox();
				Label blank;
				blank = new Label();
				assignedEmpRow.appendChild(blank);
				
				blank = new Label();
				assignedEmpRow.appendChild(blank);
				
				blank = new Label();
				assignedEmpRow.appendChild(blank);
				

				blank = new Label();
				assignedEmpRow.appendChild(blank);
				
				blank = new Label();
				assignedEmpRow.appendChild(blank);
				
				blank = new Label();
				assignedEmpRow.appendChild(blank);
				
				saveLine.add(listboxSelfRaring);
				saveLine.add(blank);
				saveLine.add(listboxSelfRaring);
				saveLine.add(blank);
			}
			
			

						
			saveLine.add(line.get(4)); // competency.T_KPIB_Competence_ID, 
			saveLine.add(line.get(5)); // area.t_kpib_area_id
			saveLine.add(selfComment);
			saveLine.add(appraiserComment);
			saveLine.add(com);

			if(loginUser != 0 && !(role.getName().equals("Performance Evaluation HRM"))){
				if(	loginBP == reviewerBP || loginBP == appraiserBP){
					listboxSelfRaring.setEnabled(false);
					selfComment.setEnabled(false);
				}
				else{
					if(user.getC_BPartner_ID() == m_C_BPartner_ID ){
						listboxAppraiserRaring.setEnabled(false);
						appraiserComment.setEnabled(false);
					}
				}
			}
			behavioralList.add(saveLine);
		}
		
		assignedEmpListPanel.setStyle("height:100%; width:98%;position:absolute;right:0%");
		KraPanel1.appendChild(kraLayout1);
		grpSelectProd1.setVisible(true);
		grpSelectProd1.appendChild(assignedEmpListPanel);
		assignedEmpListPanel.appendChild(assignedEmpLayout);
		} catch (Exception e2) {
			// TODO: handle exception
		}		

	}
	*/
	
	/// @training
	public void  AddAlreadyAssignedBPListAsTraining()
	{
		try {
			if(loginUser != 0 && (loginBP != reviewerBP && loginBP != appraiserBP) && (user.getC_BPartner_ID() != m_C_BPartner_ID ) && !(role.getName().startsWith("Performance Evaluation HRM"))){
						FDialog.error(m_WindowNo, form, "Error", "You are not the appraiser/reviewer of this Employee for this period. ");
						return;
			}
			else{
				assignedEmpRow = assignedEmpRows.newRow();
				assignedEmpRow1 = kraRows1.newRow();
				
				assignedEmpRow.setStyle("height:18px");
				assignedEmpRow.setStyle("height:18px");
			
				tAppraiseeReqLbl.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(tAppraiseeReqLbl,1);
				
		
				assignedEmpRow.appendCellChild(tAppraiseeAReqList,1);
				tAppraiseeAReqList.setStyle("width: 200px;");
				tAppraiseeAReqList.addActionListener(this);
				tAppraiseeAReqList.setRows(1);
				tAppraiseeAReqList.setMold("select");
				if (hr_employee_id>0 && selectTrainingList.size() == 0) {
					selectTrainingList =  getTrainingList();			
				}
		
				if (tAppraiseeAReqList.getChildren().isEmpty()) {
				if(selectTrainingList !=null && selectTrainingList.size()>0)
				{
					for (int i = 1; i < selectTrainingList.size(); i++) {
						if (i==1) {
							tAppraiseeAReqList.appendItem("Select", 0);
						}
						tAppraiseeAReqList.appendItem(selectTrainingList.get(i).toString(), i);		
					}
					
				}
				}
				
		
				assignedEmpRow = assignedEmpRows.newRow();
				
		
				tAppraiseeDesLbl.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(tAppraiseeDesLbl,1);
		
		
				tAppraiseeDesTxt.setStyle("width: 90%;");
				assignedEmpRow.appendCellChild(tAppraiseeDesTxt,1);
		
				assignedEmpRow = assignedEmpRows.newRow();
		
				tAppraiserReqLbl.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(tAppraiserReqLbl,1);
				
		
				assignedEmpRow.appendCellChild(tAppraiserAReqList,1);
				tAppraiserAReqList.setStyle("width: 200px;");
				tAppraiserAReqList.addActionListener(this);
				tAppraiserAReqList.setRows(1);
				tAppraiserAReqList.setMold("select");
				if (hr_employee_id>0 && selectTrainingList.size() == 0) {
					selectTrainingList =  getTrainingList();			
				}
				if (tAppraiserAReqList.getChildren().isEmpty()) {
					if(selectTrainingList !=null && selectTrainingList.size()>0)
					{
						for (int i = 1; i < selectTrainingList.size(); i++) {
							if (i==1) {
								tAppraiserAReqList.appendItem("Select", 0);
							}
							tAppraiserAReqList.appendItem(selectTrainingList.get(i).toString(), i);		
						}
					}
				}
				
		
				assignedEmpRow = assignedEmpRows.newRow();
				
		
				tAppraiserDesLbl.setStyle("font-weight:bold;width: 90%;");
				assignedEmpRow.appendCellChild(tAppraiserDesLbl,1);
		
				tAppraiserDesTxt.setStyle("width: 90%;");
				assignedEmpRow.appendCellChild(tAppraiserDesTxt,1);
		
				assignedEmpRow = assignedEmpRows.newRow();
				
		
		//		tStatus1Lbl.setStyle("font-weight:bold;width: 90%;");
		//		assignedEmpRow.appendChild(tStatus1Lbl);
		//		
		//		assignedEmpRow.appendChild(tStatus1Txt);
				
		//
		//		assignedEmpRow = assignedEmpRows.newRow();
		//		
		//
		//		tStatus2Lbl.setStyle("font-weight:bold;width: 90%;");
		//		assignedEmpRow.appendChild(tStatus2Lbl);
		//		
		//		assignedEmpRow.appendChild(tStatus2Txt);
				
				if(loginUser != 0 && !(role.getName().startsWith("Performance Evaluation HRM"))){
					if(	loginBP == reviewerBP || loginBP == appraiserBP){
						tAppraiseeAReqList.setEnabled(false);
						tAppraiseeDesTxt.setEnabled(false);
					}
					else{
						if(user.getC_BPartner_ID() == m_C_BPartner_ID ){
							tAppraiserAReqList.setEnabled(false);
							tAppraiserDesTxt.setEnabled(false);
						}
					}
				}
		
				assignedEmpListPanel.setStyle("height:100%; width:98%;position:absolute;right:0%");
				KraPanel1.appendChild(kraLayout1);
				grpSelectProd1.setVisible(true);
				grpSelectProd1.appendChild(assignedEmpListPanel);
				assignedEmpListPanel.appendChild(assignedEmpLayout);
				
				if(kpiEmp_ID > 0){
					 LoadTraining();
					 FillTrainingInfo();
				}else{
					 ClearTrainingFields();
				}
			}
		} catch (Exception e2) {
			// TODO: handle exception
		}

	}
	
	//@training
	private ArrayList getTrainingList() {

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		ArrayList leaveListData=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		String status = null;
				
		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		System.out.println(dateFormat.format(date));
		
		sql = new StringBuffer("");
		sql.append("select name from AD_Ref_List where AD_Reference_ID=(select AD_Reference_ID from AD_Reference where name='HR_Training1') order by AD_Ref_List_ID");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> objLeave = new Vector<Object>();
				objLeave.add(rs.getString(1)); 
				leaveListData.add(objLeave);
			}
		rs.close();
		pstmt.close();
			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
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
		System.out.println("data::"+leaveListData);
		return leaveListData;
	}
	/* End: added by tarif 20/03/2019*/
		
	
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
			if(empKpi_List != null){
				empKpi_List.clear();
			}
			if(m_deleteList != null){
				m_deleteList.clear();
			}
			
			kpiEmp_ID=0;
			appraiserBP=0;
			reviewerBP=0;
			appraiserField.setValue("");
			reviewerField.setValue("");

			loginUser=Env.getAD_User_ID(Env.getCtx());
			user=new MUser (Env.getCtx(),loginUser,null);
			loginBP=user.getC_BPartner_ID();
			loginRole=Env.getAD_Role_ID(Env.getCtx());
			role=new MRole (Env.getCtx(),loginRole,null);

			int kpi_ID=getEmpGoalsheet(m_C_BPartner_ID);
			if(kpi_ID > 0){
			X_T_KPIEmployee kemp = new X_T_KPIEmployee(Env.getCtx(),kpi_ID,null);
			
			
			if(kemp.getHR_EmployeeApraiser_ID() > 0){
				MHREmployee appr = new MHREmployee(Env.getCtx(),kemp.getHR_EmployeeApraiser_ID(),null);
				appraiserBP=appr.getC_BPartner_ID();
				MBPartner appb = new MBPartner(Env.getCtx(),appraiserBP,null);
				appraiserField.setValue(appb.getName());
			}
			
			if(kemp.getHR_EmployeeReviewer_ID() > 0){
				MHREmployee rvr = new MHREmployee(Env.getCtx(),kemp.getHR_EmployeeReviewer_ID(),null);
				reviewerBP=rvr.getC_BPartner_ID();
				MBPartner appb = new MBPartner(Env.getCtx(),reviewerBP,null);
				reviewerField.setValue(appb.getName());
			}
							
			if(loginUser != 0 && !(role.getName().startsWith("Performance Evaluation HRM"))){
				if(	loginBP != reviewerBP && loginBP != appraiserBP){
					if(user.getC_BPartner_ID() != m_C_BPartner_ID ){
						FDialog.error(m_WindowNo, form, "Error", "You are not the appraiser/reviewer of this Employee for this period. ");
						return;
					}
					else{
						pdesigField.setEnabled(false);
						IncrementField.setReadWrite(false);
						isAgreeField.setEnabled(true);

					}
				}
				else{
					if(	loginBP == reviewerBP || loginBP == appraiserBP){
						pdesigField.setEnabled(true);
						IncrementField.setReadWrite(true);
					}
				}
			}
			else{
				
				pdesigField.setEnabled(true);
				IncrementField.setReadWrite(true);
				isAgreeField.setEnabled(true);
			}			
			}
			if(hr_employee_id > 0 && (Timestamp)dateFromField.getValue() != null && termID > 0 && (Timestamp)dateToField.getValue() != null)
			{
				empKpi_List=getkraKpi_List(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
				
				if(kpiEmp_ID > 0){
					
					if(termID == 1 && check_probationDate.after((Timestamp)dateToField.getValue())){ //==============dateFromField
						FDialog.error(m_WindowNo, form, "Error", " You are not allowed to update score because of probation period.");
						return;
					}
					else{
						if(termID == 2 && check_probationDate.after(checkTerm2_probationDate)){
							FDialog.error(m_WindowNo, form, "Error", " You are not allowed to update score because of probation period.");
							return;
						}
					}
					
					
					X_T_KPIEmployee emp=new X_T_KPIEmployee(Env.getCtx(), kpiEmp_ID, null);
					
					X_HR_Department dept = new X_HR_Department(Env.getCtx(),emp.getHR_Department_ID(),null);
					X_HR_Job job = new X_HR_Job(Env.getCtx(),emp.getHR_Job_ID(),null);
					X_HR_Job pjob = new X_HR_Job(Env.getCtx(),emp.getproposedDesig_ID(),null);

					pdesigField.setValue(pjob.getName());
					IncrementField.setValue(emp.getIncrementAmount());
					if(termID == 1)
						isAgreeField.setValue(emp.getIsAgree());
					if(termID == 2)
						isAgreeField.setValue(emp.getIsAgree_1());
					
				}
				else{
					getEmpInfo(m_C_BPartner_ID);
					pdesigField.setValue("");
					IncrementField.setValue(Env.ZERO);
					totalWtField.setValue("");
				
				}
			}
			if(empKpi_List.size() > 0){
				
				assignedEmpRow = assignedEmpRows.newRow();
				assignedEmpRow1 = kraRows1.newRow();
				
				assignedEmpRow.setStyle("height:18px");
				assignedEmpRow.setStyle("height:18px");
				
				Label t=new Label("Sl");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,1);
				
				t=new Label("KRA");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
	
				t=new Label("KPI");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Measurable Criteria");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Target ");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Weig htage");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("is Rat ing"); 
				t.setStyle("font-weight:bold");
				//assignedEmpRow.appendCellChild(t);
				
				t=new Label("Self Rating");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Score");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
				
				t=new Label("Self Comment");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);	
				
				t=new Label("Appraiser's Rating");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);
								
				t=new Label("Score");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);	
				
				t=new Label("Appraiser's Comment");
				t.setStyle("font-weight:bold");
				assignedEmpRow.appendCellChild(t,2);	

				
				//KraPanel1.setStyle("height:100%; width:20%;position:absolute; left:0%");
				assignedEmpListPanel.setStyle("height:100%; width:98%;position:absolute;right:0%");
				KraPanel1.appendChild(kraLayout1);
				//grpSelectProd1.appendChild(KraPanel1);
				grpSelectProd1.setVisible(true);
				grpSelectProd1.appendChild(assignedEmpListPanel);
				assignedEmpListPanel.appendChild(assignedEmpLayout);
				
			}
		int countData=0;
		int count=0;
		Label kra1=null;
		boolean isreturn=false;
		
		///=====================need to be Edited===============
		int oldKra=0;
		int kraCount=0;
		
		//int loginUser=Env.getAD_User_ID(Env.getCtx());
		//MUser user=new MUser (Env.getCtx(),loginUser,null);
		//int loginBP_ID=user.getC_BPartner_ID();
		
		for(int i=0;i<empKpi_List.size();i++){
			
			Vector line=(Vector)empKpi_List.get(i);
			Vector saveLine=new Vector();
			
			int kpaEmp_id=(Integer)line.get(0);
			int kra_id=(Integer)line.get(1);
			int kpi_id=(Integer)line.get(2);
			
			X_T_KPIKeyArea kraObj=new X_T_KPIKeyArea(Env.getCtx(),kra_id,null);
			X_T_KPIGoalAssessment kpiObj=new X_T_KPIGoalAssessment(Env.getCtx(),kpi_id,null);	

			count=count+1;
			assignedEmpRow = assignedEmpRows.newRow();
			
			Label sl=new Label("");
			assignedEmpRow.appendCellChild(sl,1);
			
			kra1=new Label();

			if(oldKra != kra_id ){								
			
				kra1.setValue(kraObj.getName());
				
				countData=countData+1;
				sl.setValue(""+(countData));
				
				oldKra=kra_id;
				kraCount=1;
			}
			else{
				kraCount=kraCount+1;
			}
			
			assignedEmpRow.appendCellChild(kra1,2);
			
			saveLine.add(countData);
			saveLine.add(kra1);
			
			Label kpi=new Label();
			kpi.setValue(kpiObj.getName());
			assignedEmpRow.appendCellChild(kpi,2);
			saveLine.add(kpi);
				
			Label measurableCriteria=new Label();
			measurableCriteria.setValue(kpiObj.getCriteria());
			assignedEmpRow.appendCellChild(measurableCriteria,2);
			saveLine.add(measurableCriteria);

			Label target=new Label();
			target.setValue(kpiObj.getTarget());
			assignedEmpRow.appendCellChild(target,2);
			saveLine.add(target);

			Label weightage=new Label();
			weightage.setValue(""+kpiObj.getWeight());
			assignedEmpRow.appendCellChild(weightage,2);
			saveLine.add(weightage);
			
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.addActionListener(this);	
			m_deleteList.add(db);
			//assignedEmpRow.appendCellChild(db);
			saveLine.add(db);
			//db.setVisible(false)

			ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
			list.add (new KeyNamePair(-1, "-Select-"));
			list.add(new KeyNamePair(5, "Exceeds Expectations (EE)"));
			list.add(new KeyNamePair(4, "Fully Meet Expectations (FME)"));
			list.add(new KeyNamePair(3, "Met Expectations (ME)"));
			list.add(new KeyNamePair(2, "Partially Met Expectations (PME)"));
			list.add(new KeyNamePair(1, "Requires Significant Improvement (RSI"));
			list.add(new KeyNamePair(0, "Does not Meet Expectation (DME)"));
			
			Listbox selfRating = new Listbox();
			KeyNamePair[] selfRatingKeyNamePair = null;
			selfRating.setRows(1);
			selfRating.setMold("select");
	        KeyNamePair[] retValue = new KeyNamePair[list.size()];
	        list.toArray(retValue);
	        selfRatingKeyNamePair=retValue;

			for (int j = 0; j < selfRatingKeyNamePair.length; j++)
			{
				selfRating.appendItem(selfRatingKeyNamePair[j].getName(), selfRatingKeyNamePair[j]);
				if(termID == 1){
					if(kpiObj.getSelfRating() != null && kpiObj.getSelfRating() != "" && Integer.parseInt(kpiObj.getSelfRating()) == selfRatingKeyNamePair[j].getKey()){
						selfRating.setSelectedIndex(j);
					}
				}
				else{
					if(kpiObj.getSelfRating_1() != null && kpiObj.getSelfRating_1() != "" && Integer.parseInt(kpiObj.getSelfRating_1()) == selfRatingKeyNamePair[j].getKey()){
						selfRating.setSelectedIndex(j);
					}
				}
			}		
			selfRating.setWidth("85px");
			assignedEmpRow.appendCellChild(selfRating,2);
			selfRating.addActionListener(this);
			saveLine.add(selfRating);

			Textbox selfComment=new Textbox();
			saveLine.add(selfComment);
			
			Label score1=new Label();
			assignedEmpRow.appendCellChild(score1,2);
			if(termID == 1){

					if(kpiObj.getSelfRating() != null && kpiObj.getSelfRating() != "" ) {
						BigDecimal sRate = new BigDecimal (kpiObj.getSelfRating());
						BigDecimal weight=kpiObj.getWeight();
						BigDecimal score=(sRate.multiply(weight)).divide(new BigDecimal(100));
						score1.setValue(""+score);
					}
			}
			else{
				if(kpiObj.getSelfRating_1() != null && kpiObj.getSelfRating_1() != "" ){
					BigDecimal sRate = new BigDecimal (kpiObj.getSelfRating_1());
					BigDecimal weight=kpiObj.getWeight();
					BigDecimal score=(sRate.multiply(weight)).divide(new BigDecimal(100));
					score1.setValue(""+score);

				}
			}
			
			if(termID == 1){
				if(kpiObj.getSelfComments() != null && kpiObj.getSelfComments() != ""){
					selfComment.setValue(kpiObj.getSelfComments());
				}
			}
			else{
				if(kpiObj.getSelfComments_1() != null && kpiObj.getSelfComments_1() != ""){
					selfComment.setValue(kpiObj.getSelfComments_1());
				}
			}
			assignedEmpRow.appendCellChild(selfComment,2);

			Listbox appraiserRating = new Listbox();
			KeyNamePair[] appraiserRatingKeyNamePair = null;
			appraiserRating.setRows(1);
			appraiserRating.setMold("select");
	        KeyNamePair[] retValue1 = new KeyNamePair[list.size()];
	        list.toArray(retValue1);
	        appraiserRatingKeyNamePair=retValue1;

			for (int j = 0; j < appraiserRatingKeyNamePair.length; j++)
			{
				appraiserRating.appendItem(appraiserRatingKeyNamePair[j].getName(), appraiserRatingKeyNamePair[j]);
				
				if(termID == 1){
					if(kpiObj.getApraiserRating() != null && kpiObj.getApraiserRating() != "" && Integer.parseInt(kpiObj.getApraiserRating()) == appraiserRatingKeyNamePair[j].getKey()){
						appraiserRating.setSelectedIndex(j);
					}
				}
				else{
					if(kpiObj.getApraiserRating_1() != null && kpiObj.getApraiserRating_1() != "" && Integer.parseInt(kpiObj.getApraiserRating_1()) == appraiserRatingKeyNamePair[j].getKey()){
						appraiserRating.setSelectedIndex(j);
					}
				}
			}		
			appraiserRating.setWidth("85px");
			//appraiserRating.setEnabled(false);
			assignedEmpRow.appendCellChild(appraiserRating,2);
			saveLine.add(appraiserRating);
			appraiserRating.addActionListener(this);
			
			Textbox appraiserComment=new Textbox();
			//appraiserComment.setEnabled(false);
			saveLine.add(appraiserComment);
			if(termID == 1){
				if(kpiObj.getApraiserComments() != null && kpiObj.getApraiserComments() != ""){
					appraiserComment.setValue(kpiObj.getApraiserComments());
				}
			}
			else{
				if(kpiObj.getApraiserComments_1() != null && kpiObj.getApraiserComments_1() != ""){
					appraiserComment.setValue(kpiObj.getApraiserComments_1());
				}
			}
			
			Label score=new Label();
			assignedEmpRow.appendCellChild(score,2);
			saveLine.add(score);
			if(termID == 1){
				if(kpiObj.getMark() != null){
					score.setValue((kpiObj.getMark()).toString());
				}
			}
			else{
				if(kpiObj.getMark_1() != null){
					score.setValue((kpiObj.getMark_1()).toString());
				}
			}
			assignedEmpRow.appendCellChild(appraiserComment,2);

			saveLine.add(kpi_id);
			saveLine.add(kra_id);
			saveLine.add(kpiEmp_ID);
			saveLine.add(score1);

			saveList.add(saveLine);
			
			if(loginUser != 0 && !(role.getName().startsWith("Performance Evaluation HRM"))){
				if(	loginBP == reviewerBP || loginBP == appraiserBP){
					selfRating.setEnabled(false);
					selfComment.setEnabled(false);
				}
				else{
					if(user.getC_BPartner_ID() == m_C_BPartner_ID ){
						appraiserRating.setEnabled(false);
						appraiserComment.setEnabled(false);
					}
				}
			}		
		}
	}
	
	
	private void calculateTotalWeight(){
		
		if(saveList != null && saveList.size() > 0){
					
			BigDecimal weight= Env.ZERO;
			
			for(int i=0;i<saveList.size();i++){
				
				Vector line=(Vector)saveList.get(i);
				
				BigDecimal weightage=Env.ZERO;
				if(new BigDecimal(((Label)line.get(5)).getValue()) != null)
				{	
					weightage=new BigDecimal(((Label)line.get(5)).getValue());
				}
				weight=weight.add(weightage); 
			}
			
			totalWtField.setValue(""+weight);		
		}
	}
	
	/* Start: added by tarif 20/03/2019*/
	private void calculateScore(){
		
//		if (functional) {
			 CalculationScoreAsFunctional();
//		}
//		else {
//			 CalculationScoreAsBehavior();
//		}
	}
	
	private void CalculationScoreAsFunctional() {
		if(saveList != null && saveList.size() > 0){
						
			BigDecimal total_appscore= Env.ZERO;
			BigDecimal total_selfscore= Env.ZERO;

			for(int i=0;i<saveList.size();i++){
				
				Vector line=(Vector)saveList.get(i);
				
				BigDecimal appscore=Env.ZERO;
				if(((Label)line.get(11)).getValue() != null && ((Label)line.get(11)).getValue() != "")
				{	
					appscore=new BigDecimal(((Label)line.get(11)).getValue());
				}
				total_appscore=total_appscore.add(appscore); 
				
				BigDecimal selfSCore=Env.ZERO;
				if(((Label)line.get(15)).getValue() != null && ((Label)line.get(15)).getValue() != "")
				{	
					selfSCore=new BigDecimal(((Label)line.get(15)).getValue());
				}
				total_selfscore=total_selfscore.add(selfSCore); 
			}			
			totalScoreField.setValue(""+total_appscore);	
			totalSelfScoreField.setValue(""+total_selfscore);					

		}
		else{
			totalWtField.setValue("");
			totalScoreField.setValue("");	
			totalSelfScoreField.setValue("");
		}
	}
	
/*	private void CalculationScoreAsBehavior() {
		if(behavioralList != null && behavioralList.size() > 0){
			totalWtField.setValue("100");
			totalScoreField.setValue("0");	
			totalSelfScoreField.setValue("0");	
			
			BigDecimal total_appscore= Env.ZERO;
			BigDecimal total_selfscore= Env.ZERO;

			for(int i=0;i<behavioralList.size();i++){
				
				Vector line=(Vector)behavioralList.get(i);
				
				BigDecimal appscore=Env.ZERO;
				if(((Label)line.get(4)).getValue() != null && ((Label)line.get(4)).getValue() != "")
				{	
					appscore=new BigDecimal(((Label)line.get(4)).getValue());
				}
				total_appscore=total_appscore.add(appscore); 
				
				BigDecimal selfSCore=Env.ZERO;
				if(((Label)line.get(2)).getValue() != null && ((Label)line.get(2)).getValue() != "")
				{	
					selfSCore=new BigDecimal(((Label)line.get(2)).getValue());
				}
				total_selfscore=total_selfscore.add(selfSCore); 
			}			
			totalScoreField.setValue(""+total_appscore.setScale(2, RoundingMode.HALF_UP));	
			totalSelfScoreField.setValue(""+total_selfscore.setScale(2, RoundingMode.HALF_UP));					

		}
		else{
			totalWtField.setValue("");
			totalScoreField.setValue("");	
			totalSelfScoreField.setValue("");
		}
	}
	*/
	/* End: added by tarif 20/03/2019*/
	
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
			boolean isDataSave=false;
			
			for(int i=0;i<saveList.size();i++){
				
				Vector line=(Vector)saveList.get(i);
				
				Checkbox isRating=(Checkbox)line.get(6);
				if(isRating.isChecked())
				{
					isDataSave=true;
					
					String kri = ((Label)line.get(1)).getValue();
					String kpi= ((Label)line.get(2)).getValue();
					
					Listbox selfRateList=(Listbox)line.get(7);
					int selfRateID=0;
					ListItem listselfRate = selfRateList.getSelectedItem();
					Object selfRatevalue =null;
					KeyNamePair selfRateKeyNamePair = null;
					
					if ( listselfRate != null)
					{
						selfRateKeyNamePair = (KeyNamePair) listselfRate.getValue();
						selfRatevalue= selfRateKeyNamePair.getKey();
						selfRateID=Integer.valueOf( selfRatevalue+"").intValue();
					}
					
					if(selfRateID <= 0){
						FDialog.error(m_WindowNo, form, "Error", "Give value of Self Rating for KPI : "+kpi+" ["+kri+"]");
						return;
					}
					
				}
				
				
			}

		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}		
	

		try {
			FDialog.ask(m_WindowNo, form,"", " Do you want to save ?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{

							/* Start: added by tarif 20/03/2019*/
							 			
							cmd_save();	
							/* End: added by tarif 20/03/2019*/
						}
						
				}
			});
		} 
		catch (Exception e1) {
			
		}
		
		
	}
	
	/* Start: added by tarif 20/03/2019*/
	
	/// @training
	private void cmd_save_Training(){
		
		String appraiseeSelect = tAppraiseeAReqList.getSelectedItem().getValue().toString();
  		String appraiserSelect = tAppraiserAReqList.getSelectedItem().getValue().toString();
  		if(kpiEmp_ID < 1){
  			FDialog.error(m_WindowNo, form, "Warning", "Please fill up kra/kpi score first");
			return;
  		}
  		else if(appraiseeSelect.isEmpty()||appraiserSelect.isEmpty()){
  			FDialog.error(m_WindowNo, form, "Warning", "Please Select Training");
			return;
  		}
		try
		{
			StringBuffer sql = new StringBuffer("");
			Boolean IsCommit = true;
			String info="";

			trx = null;
			trx = Trx.get(Trx.createTrxName("KPIScr"), true);	 		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else 
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
	      	if(trx.isActive())
			{
	      		X_T_KPIEmployee kpiEmp=new X_T_KPIEmployee(Env.getCtx(),kpiEmp_ID,get_TrxName());
	      		X_T_HR_Training ObjTraining = new X_T_HR_Training(Env.getCtx(),hr_training_id,get_TrxName());
	      		MHREmployee emp=new MHREmployee(Env.getCtx(),hr_employee_id, get_TrxName());
	      		
	      		ObjTraining.setT_HR_Training_ID(hr_training_id);
	      		ObjTraining.setAD_Org_ID(emp.getAD_Org_ID());
	      		ObjTraining.setT_KPIEmployee_ID(kpiEmp.getT_KPIEmployee_ID());
	      		if(Integer.parseInt(appraiseeSelect)>0){
			      	ObjTraining.setTrainingNo1(appraiseeSelect);
			      	ObjTraining.setTraingOther1(tAppraiseeDesTxt.getValue());
	      		}
	      		else{
			      	ObjTraining.setTrainingNo1(null);
			      	ObjTraining.setTraingOther1(tAppraiseeDesTxt.getValue());
	      		}
	      		if(Integer.parseInt(appraiserSelect)>0){
			      	ObjTraining.setTrainingNo3(appraiserSelect);
			      	ObjTraining.setTraingOther2(tAppraiserDesTxt.getValue());
	      		}
	      		else{
	      		 	ObjTraining.setTrainingNo3(null);
			      	ObjTraining.setTraingOther2(tAppraiserDesTxt.getValue());
	      		}
		      	boolean result=ObjTraining.save();
		      	
  				if(!result){
  					IsCommit=false;
					info=info+" Could not save training information.";
				}
	      		
		      	if (IsCommit == true)
				{
					try
					{
							trx.commit();
							info = "Save Successfully";
		  					FDialog.error(m_WindowNo, form, "Message", info);
					}
					catch(Exception e1)
					{
						try
						{
						   trx.rollback();
						   info = "Not Save Successfully";
						}
						catch(Exception e11)
						{
							IsCommit=false;
							System.out.println("trx Rollback Excep"+e11.getMessage());
							info = "Not Save Successfully."+e11.getMessage();
						}
		  				FDialog.error(m_WindowNo, form, "Message", info);
					}
				}
		      	else
				{
					try
					{
					   trx.rollback();
					   info = "Not Save Successfully";
					}
					catch(Exception e11)
					{
						IsCommit=false;
						System.out.println("trx Rollback Excep"+e11.getMessage());
						info = "Not Save Successfully."+e11.getMessage();
					}
	  				FDialog.error(m_WindowNo, form, "Message", info);
				}
			}
		}
		catch(Exception e)
		{
			try{
				trx.rollback();
				info = "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info+e.getMessage());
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
	
	/*
	private void cmd_save_Behavioral(){
		try {
		
		X_T_KPIBehaviour empScore = null;
		X_T_KPIB_CompetencyScore empScoreDetails = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;
		String info="";
		BigDecimal totalSelfScore=Env.ZERO;
		BigDecimal totalScore  = Env.ZERO;
		
		String isAgree="";
		ListItem listisAgreeField = isAgreeField.getSelectedItem();
		Object isAgreeFieldvalue =null;
		KeyNamePair isAgreeFieldKeyNamePair = null;
		
		if ( listisAgreeField != null)
		{
			isAgreeFieldKeyNamePair = (KeyNamePair) listisAgreeField.getValue();
			isAgreeFieldvalue= isAgreeFieldKeyNamePair.getKey();
			if ((isAgreeFieldKeyNamePair.getName()).toString() == "Agree") {
				isAgree= "Y";	
			}
			else if ((isAgreeFieldKeyNamePair.getName()).toString() == "DisAgree"){
				isAgree= "N";
			}
			else{
				isAgree= "";
			}
			
		}
		
		
		if (totalSelfScoreField.getValue() != null && totalSelfScoreField.getValue() != "") {
			totalSelfScore = new BigDecimal (totalSelfScoreField.getValue().toString());	
		}
		if (totalScoreField.getValue() != null && totalScoreField.getValue() != "") {
			totalScore = new BigDecimal (totalScoreField.getValue().toString());	
		}
		
		
		if(m_C_BPartner_ID <= 0){
			FDialog.error(m_WindowNo, this, "Error", " Please Enter Employee. ");
			return;
		}		
		Timestamp dateFrom = (Timestamp)dateFromField.getValue();
		Timestamp dateTo = (Timestamp)dateToField.getValue();
		
		if(behavioralList.size() <= 0){
			FDialog.error(m_WindowNo, this, "Error", "No record has been Found.");
			return;
		}
		else if (dateFrom == null || dateTo == null) {
			FDialog.error(m_WindowNo, this, "Error", "Please select date.");
			return;
		}
		else if (totalSelfScore == null || totalScore == null) {
			FDialog.error(m_WindowNo, this, "Error", "Please Rate the employee first.");
			return;
		}
		else if (totalSelfScore == Env.ZERO || totalScore == Env.ZERO) {
			FDialog.error(m_WindowNo, this, "Error", "Please Rate the employee first.");
			return;
		}
		else{
			try
			{
				trx = Trx.get(Trx.createTrxName("WKraKPIScore"), true);
				trx.start();
				
				if(behavioralList != null && behavioralList.size() >0 && IsCommit == true)
				{
					empScore = new X_T_KPIBehaviour(Env.getCtx(),kpiEmp_B_ID,trx.getTrxName());
					MHREmployee emp=new MHREmployee(Env.getCtx(),hr_employee_id, trx.getTrxName());
					
					empScore.setDateFrom(dateFrom);
					empScore.setDateTo(dateTo);
					empScore.setHR_Employee_ID(hr_employee_id);
					
					empScore.setkpiFinalScore(totalScore);
					empScore.setTotalSelfBScore(totalSelfScore);
					
					empScore.setAD_Org_ID(emp.getAD_Org_ID());
					empScore.setHR_Employee_ID(hr_employee_id);
					empScore.setValue(emp.getValue());
					empScore.setHR_Department_ID(hr_department_id);
					empScore.setHR_Job_ID(hr_job_id);
					empScore.setStartDate(emp.getStartDate());
					
					
					if(isAgreeFieldvalue != null && (Integer)isAgreeFieldvalue > 0){
  							empScore.setremarks(isAgree);
					}
					boolean result=empScore.save();
  					if(!result){
  						IsCommit=false;

							trx.rollback();
  						info=info+" Could not save KPI Employee Behavioral information.";
  					}
  					else{
  						int id = 0;
  						int lineKpiScoreCount = 0;
	  					for(int i=0;i<behavioralList.size() && (IsCommit == true);i++)
	  					{
	  						if (kpi_B_Score.size()>1 && kpi_B_Score !=null ) {
	  										  						
			  						Vector line=(Vector)behavioralList.get(i);
			  						
			  						if (Integer.parseInt(line.get(5).toString()) != id) {

		  								Vector<Object> lineKpiScore = (Vector)kpi_B_Score.get(lineKpiScoreCount);
		  								kpiEmp_B_Det_ID = Integer.parseInt(lineKpiScore.get(0).toString());
		  								empScoreDetails = new X_T_KPIB_CompetencyScore(Env.getCtx(),kpiEmp_B_Det_ID,trx.getTrxName());
		  								
//			  							kpiEmp_ID = empScore.getT_KPIB_EmployeeScore_ID();
			  							kpiEmp_ID = empScore.getT_KPIBehaviour_ID();
			  							empScoreDetails.setAD_Org_ID(emp.getAD_Org_ID());
			  							empScoreDetails.setT_kpibehaviour_id(kpiEmp_ID);
				  						empScoreDetails.setT_KPIB_Competence_ID(Integer.parseInt(line.get(5).toString()));
				  						empScoreDetails.setName(line.get(9).toString());
				  						
				  						Listbox appraiserRating = (Listbox)line.get(3);
				  						ListItem appRate= appraiserRating.getSelectedItem();				  						 
				  						int appRateIndex = Integer.parseInt(appRate.getValue().toString());
				  						BigDecimal appRated = new BigDecimal(appRateIndex);
				  						empScoreDetails.setappraiserRating1(appRated);
				  						
				  						String ApraiserComments = ((Textbox)line.get(8)).getValue();
				  						empScoreDetails.setApraiserComments(ApraiserComments);
				  						
				  						
				  						Listbox selfRating = (Listbox)line.get(1);
				  						ListItem selfRate= selfRating.getSelectedItem();
				  						int selfRateIndex = Integer.parseInt(selfRate.getValue().toString());
				  						BigDecimal selfRated = new BigDecimal(selfRateIndex);
				  						empScoreDetails.setselfRating1(selfRated);
				  						
				  						String selfComments = ((Textbox)line.get(7)).getValue();;
				  						empScoreDetails.setSelfComments(selfComments);
				  						id = Integer.parseInt(line.get(5).toString());
				  						
				  						boolean resultSet=empScoreDetails.save();
				  						lineKpiScoreCount++;
					  					if(!resultSet){
					  						IsCommit=false;
				  							trx.rollback();
					  						info=info+" Could not save KPI Employee Behavioral information.";
					  					}
									}					
		  						
	  						}
	  						else{
	  							empScoreDetails = new X_T_KPIB_CompetencyScore(Env.getCtx(),kpiEmp_B_Det_ID,trx.getTrxName());
	  						
	  						Vector line=(Vector)behavioralList.get(i);
	  						
	  						if (Integer.parseInt(line.get(5).toString()) != id) {
	  							kpiEmp_ID = empScore.getT_KPIBehaviour_ID();
//		  						empScoreDetails.setT_KPIB_EmployeeScore_ID(kpiEmp_ID);
	  							empScoreDetails.setT_kpibehaviour_id(kpiEmp_ID);
	  							empScoreDetails.setAD_Org_ID(emp.getAD_Org_ID());
		  						empScoreDetails.setT_KPIB_Competence_ID(Integer.parseInt(line.get(5).toString()));
		  						empScoreDetails.setName(line.get(9).toString());
		  						
		  						Listbox appraiserRating = (Listbox)line.get(3);
		  						ListItem appRate= appraiserRating.getSelectedItem();				  						 
		  						int appRateIndex = Integer.parseInt(appRate.getValue().toString());
		  						BigDecimal appRated = new BigDecimal(appRateIndex);
		  						empScoreDetails.setappraiserRating1(appRated);
		  						
		  						String ApraiserComments = ((Textbox)line.get(8)).getValue();
		  						empScoreDetails.setApraiserComments(ApraiserComments);
		  						
		  						Listbox selfRating = (Listbox)line.get(1);
		  						ListItem selfRate= selfRating.getSelectedItem();
		  						int selfRateIndex = Integer.parseInt(selfRate.getValue().toString());
		  						BigDecimal selfRated = new BigDecimal(selfRateIndex);
		  						empScoreDetails.setselfRating1(selfRated);
		  							  						
		  						String selfComments = ((Textbox)line.get(7)).getValue();;
		  						empScoreDetails.setSelfComments(selfComments);
		  						id = Integer.parseInt(line.get(5).toString());
		  						
		  						boolean resultSet=empScoreDetails.save();
			  					if(!resultSet){
			  						IsCommit=false;
			  						info=info+" Could not save KPI Employee Behavioral information.";
		  							trx.rollback();
			  					}
	  							}
	  						}
	  						
	  					}
		  					if (IsCommit == true)
		  					{
		  						trx.commit();
		  						info = "Save Successfully";
		  						FDialog.error(m_WindowNo, this, "Message", info);
		  						//SessionManager.getAppDesktop().closeActiveWindow();
		  					}
		  					else
		  					{
		  						System.out.println(":========Transaction rollbacking start=============");
		  						try{
		  							trx.rollback();
		  							info = "Transaction Rolled Back.Could not save.";
		  							FDialog.error(m_WindowNo, this, "Message", info);
		  						}
		  						catch (Exception e1) {
		  							System.out.println("trx Rollback Excep"+ e1.getMessage());
		  						}
		  					}
	  					
  					}
					
				}
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
		}
		} catch (Exception e2) {
			// TODO: handle exception
		}		
	}
	*/
	/* End: added by tarif 20/03/2019*/
	private void cmd_save() {
		
		X_T_SupervisorAssignment supervisorAssignment = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsCommit = true;
		String info="";
		
		if(m_C_BPartner_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", " Please Enter Employee. ");
			return;
		}		
		
		Timestamp dateFrom = (Timestamp)dateFromField.getValue();
		Timestamp dateTo = (Timestamp)dateToField.getValue();
		
		String isAgree="";
		ListItem listisAgreeField = isAgreeField.getSelectedItem();
		Object isAgreeFieldvalue =null;
		KeyNamePair isAgreeFieldKeyNamePair = null;
		
		if ( listisAgreeField != null)
		{
			isAgreeFieldKeyNamePair = (KeyNamePair) listisAgreeField.getValue();
			isAgreeFieldvalue= isAgreeFieldKeyNamePair.getKey();
			isAgree=(isAgreeFieldKeyNamePair.getName()).toString();
		}
		
		int proposeDesigID=0;
		ListItem listpdesigField = pdesigField.getSelectedItem();
		Object pdesigFieldvalue =null;
		KeyNamePair pdesigFieldKeyNamePair = null;
		
		if ( listpdesigField != null)
		{
			pdesigFieldKeyNamePair = (KeyNamePair) listpdesigField.getValue();
			pdesigFieldvalue= pdesigFieldKeyNamePair.getKey();
			proposeDesigID=Integer.valueOf( pdesigFieldvalue+"").intValue();
		}
		
		BigDecimal incrmntAmt=(BigDecimal)IncrementField.getValue();
		BigDecimal totalScore=Env.ZERO;
		
		if(totalScoreField.getValue() != null && totalScoreField.getValue() != ""){
			
			totalScore=new BigDecimal((String)totalScoreField.getValue());
		}
	
	
		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}
	
		try
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("kpiscore"), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Data Not Save");
				return;
			}
	      	if(trx.isActive())
			{
					if(saveList != null && saveList.size() >0 && (IsCommit == true))
				{
						BigDecimal weight= Env.ZERO;
						int sameKra=0;
						
						X_T_KPIEmployee kpiEmp=new X_T_KPIEmployee(Env.getCtx(),kpiEmp_ID,get_TrxName());
						MHREmployee emp=new MHREmployee(Env.getCtx(),hr_employee_id, get_TrxName());
						
						kpiEmp.setIncrementAmount(incrmntAmt);
						if(proposeDesigID > 0)
							kpiEmp.setproposedDesig_ID(proposeDesigID);
						else
							kpiEmp.setproposedDesig_ID(0);
	
						if(termID == 1){
							kpiEmp.setScore(totalScore);
							if(isAgreeFieldvalue != null && (Integer)isAgreeFieldvalue > 0)
								kpiEmp.setIsAgree(isAgree);
						}
						else{
							kpiEmp.setScore_1(totalScore);
							if((Integer)isAgreeFieldvalue > 0)
								kpiEmp.setIsAgree_1(isAgree);
						}
						
						
						boolean isKpiEmpSave=kpiEmp.save();
						if(!isKpiEmpSave){
							IsCommit=false;
							info=info+" Could not save KPI Employee information.";
						}
						
						for(int i=0;i<saveList.size() && (IsCommit == true);i++)
						{
							Vector line=(Vector)saveList.get(i);
							int kraNo=(Integer)line.get(0);
							
							int kpi_id = (Integer)line.get(12);
							int kra_id = (Integer)line.get(13);
							int empkp_id = (Integer)line.get(14);
							
							Checkbox isRating=(Checkbox)line.get(6);
							//if(isRating.isChecked())
							{
	  						String selfCom = ((Textbox)line.get(8)).getValue();
	  						String appCom = ((Textbox)line.get(10)).getValue();
	  						BigDecimal score=Env.ZERO;
	  						if(((Label)line.get(11)).getValue() != null && ((Label)line.get(11)).getValue() != "")
	  							score=new BigDecimal(((Label)line.get(11)).getValue());
	  						
	  						Listbox selfRateList=(Listbox)line.get(7);
	  						int selfRateID=0;
	  						ListItem listselfRate = selfRateList.getSelectedItem();
	  						Object selfRatevalue =null;
	  						KeyNamePair selfRateKeyNamePair = null;
	  						
	  						if ( listselfRate != null)
	  						{
	  							selfRateKeyNamePair = (KeyNamePair) listselfRate.getValue();
	  							selfRatevalue= selfRateKeyNamePair.getKey();
	  							selfRateID=Integer.valueOf( selfRatevalue+"").intValue();
	  						} 						
	  						
	  						Listbox appRateList=(Listbox)line.get(9);
	  						int appRateID=0;
	  						ListItem listappRate = appRateList.getSelectedItem();
	  						Object appRatevalue =null;
	  						KeyNamePair appRateKeyNamePair = null;
	  						
	  						if ( listselfRate != null)
	  						{
	  							appRateKeyNamePair = (KeyNamePair) listappRate.getValue();
	  							appRatevalue= appRateKeyNamePair.getKey();
	  							appRateID=Integer.valueOf( appRatevalue+"").intValue();
	  						}
								//if(score.compareTo(Env.ZERO) > 0){
									
	  						X_T_KPIGoalAssessment kpiGoal= new X_T_KPIGoalAssessment(Env.getCtx(),kpi_id,get_TrxName());
	  						
	  						if(termID == 1){
	  		
	  							if(selfRateID >= 0)
	  								kpiGoal.setSelfRating(selfRatevalue.toString());
	  							else
	  								kpiGoal.setSelfRating(null);
		  						if(appRateID >= 0)
		  							kpiGoal.setApraiserRating(appRatevalue.toString());
		  						else
		  							kpiGoal.setApraiserRating(null);
		  						if(score.compareTo(Env.ZERO) >= 0)
		  							kpiGoal.setMark(score);
		  						else
		  							kpiGoal.setMark(null);
		  						kpiGoal.setSelfComments(selfCom);
		  						kpiGoal.setApraiserComments(appCom);
	  						
	  						}
	  						else{
	  					  		
	  							if(selfRateID >= 0)
	  								kpiGoal.setSelfRating_1(selfRatevalue.toString());
	  							else
	  								kpiGoal.setSelfRating_1(null);
		  						if(appRateID >= 0)
		  							kpiGoal.setApraiserRating_1(appRatevalue.toString());
		  						else
		  							kpiGoal.setApraiserRating_1(null);
		  						if(score.compareTo(Env.ZERO) >= 0)
		  							kpiGoal.setMark_1(score);
		  						else
		  							kpiGoal.setMark_1(null);
		  						kpiGoal.setSelfComments_1(selfCom);
		  						kpiGoal.setApraiserComments_1(appCom);
	  						
	  						}
	  						
	  						boolean isKpiGoalSave=kpiGoal.save();
	  						
	  						if(!isKpiGoalSave){
	  							IsCommit=false;
	  	  						info=info+" Could not save KPI Goal Assessment.";
	  						}
						}
					}
				}
				if (IsCommit == true)
				{
					try
					{
						trx.commit();
						info = "Save Successfully";
	  					FDialog.error(m_WindowNo, form, "Message", info);
					}
					catch(Exception e1)
					{
						try
						{
						   trx.rollback();
						   info = "Not Save Successfully";
						}
						catch(Exception e11)
						{
							IsCommit=false;
							System.out.println("trx Rollback Excep"+e11.getMessage());
							info = "Not Save Successfully."+e11.getMessage();
						}
		  				FDialog.error(m_WindowNo, form, "Message", info);
					}
				}
				else
				{
					try
					{
					   trx.rollback();
					   info = "Not Save Successfully";
					}
					catch(Exception e11)
					{
						IsCommit=false;
						System.out.println("trx Rollback Excep"+e11.getMessage());
						info = "Not Save Successfully."+e11.getMessage();
					}
	  				FDialog.error(m_WindowNo, form, "Message", info);
				}
			}
		}
		catch(Exception e)
		{
	
			try{
				trx.rollback();
				info = "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info+e.getMessage());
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

					Listbox selfRateList=(Listbox)line.get(7);
					selfRateList.setEnabled(true);

					Textbox selfComment=(Textbox)line.get(8);
					selfComment.setEnabled(true);
					
					Listbox aRateList=(Listbox)line.get(9);
					aRateList.setEnabled(true);

					Textbox appraiserComment=(Textbox)line.get(10);
					appraiserComment.setEnabled(true);
				}
				else{
						Vector line=(Vector)saveList.get(i);

						Listbox selfRateList=(Listbox)line.get(7);
						selfRateList.setEnabled(false);

						Textbox selfComment=(Textbox)line.get(8);
						selfComment.setEnabled(false);
						
						Listbox aRateList=(Listbox)line.get(9);
						aRateList.setEnabled(false);

						Textbox appraiserComment=(Textbox)line.get(10);
						appraiserComment.setEnabled(false);
					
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
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	private String			m_trxName = null;
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
}
