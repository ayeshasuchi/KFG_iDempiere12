//package org.adempiere.webui.apps.form;

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.component.Button;
//import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
//import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
//import org.adempiere.webui.editor.WDatetimeEditor;
//import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
//import org.apache.poi.hssf.record.formula.functions.Today;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAssetAddition;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MBPartner;
import org.sysnova.model.MLeaveApplication;
import org.sysnova.model.SysnovaEmail;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
//import org.eevolution.model.X_T_LeaveApplication;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.model.MHREmployee;
import org.zkoss.util.media.Media;
//import org.python.antlr.ast.Continue;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;


import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;
import org.sysnova.webui.factory.KFGLeaveApplicationForm;

/*
 * 
 * This WKFGLeaveApplicationForm is for leave application form
 * from created by Tarif
 * @version v 1.0   Tarif
 * 
 */

public class WKFGLeaveApplicationForm extends KFGLeaveApplicationForm implements IFormController, EventListener<Event>,
		ValueChangeListener {

	

	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Label employeeId = new Label();
	// private WEditor orgField;

	private Groupbox grpSelectionPanel = new Groupbox();
//	private Groupbox grpLeaveSelectionPanel = new Groupbox();
//	private Groupbox grpLeaveListSelectionPanel = new Groupbox();
	private Groupbox grpLeaveListDetSelectionPanel = new Groupbox();

	private VerticalBox selectionPanel = new VerticalBox();
	private VerticalBox selectionLeavePanel = new VerticalBox();
	private VerticalBox selectionLeaveListPanel = new VerticalBox();
	private VerticalBox selectionLeaveListDetPanel = new VerticalBox();

	Panel parameterPanel = new Panel();
	Panel parameterLeavePanel = new Panel();
	Panel parameterLeaveListPanel = new Panel();
	Panel parameterLeaveListDetPanel = new Panel();

	Label empLabel = new Label("Employee");
	//private WSearchEditor empField = null;
	private Textbox empField = new Textbox();

	Label supervisorLabel = new Label("Supervisor/Approver ");//Forward To");
//	private WSearchEditor supervisorField = null;

	Label empIdLabel = new Label("Emp ID");
	private Label empIdField = new Label();

	Label desigLabel = new Label("Emp Designation");
	private Label desigField = new Label();

	Label deptLabel = new Label("Department ");
	private Label deptField = new Label();

	Label orgLabel = new Label("Org ");
	private Label orgField = new Label();

	// Label statusLabel = new Label("Status");
	// private Label statusField = new Label("Pending");

	Label leaveNatureLabel = new Label("Nature of Leave *");
	private Listbox leaveNatureField;
	private Listbox leaveNatureFromHourField;
	private Listbox leaveNatureToHourField;

	// Label leavingTimeLabel=new Label("Leaving Time");
	// private Listbox leavingTimeField = new Listbox();

	Label LeavePeriodFromLabel = new Label("Leave Period From *");
	private WDateEditor LPFField;

	Label LeavePeriodToLabel = new Label("Leave Period To *");;
	private WDateEditor LPTField;

	Label repLeaveDateLabel = new Label("Replacement leave Date *");
	private WDateEditor repLeaveDateField;

	Label totalLabel = new Label("Total");
	private Label totalField;
	Label daysLabel = new Label("Days");

	Label purposeLabel = new Label("purpose/Remarks *");
	private Textbox purposeField;

	Rows rowsDynSelection = null;
	Row row1DynSelection = null;
	Grid parameterLeaveLayoutDynSelection = new Grid();

	private ArrayList<Object> selectLeaveList = new ArrayList<Object>();
	Label LeaveDybSelection;
	Label LeaveTotalDays;
	private Textbox remarks;
	// private WDateEditor dateFieldFrom = new WDateEditor();
	// private WDateEditor dateFieldTo = new WDateEditor();

	ArrayList<Object> objSaveLeaveList = new ArrayList<Object>();
	ArrayList<Object> objLeaveList = new ArrayList<Object>(); // not used
	ArrayList<Object> objCountList = new ArrayList<Object>(); // not used

	ArrayList yearlyHolidayList = new ArrayList();
	// ArrayList preLeaveLists=new ArrayList();
	private ArrayList<Button> del_selectionList = new ArrayList<Button>();
	private ArrayList<Button> edit_selectionList = new ArrayList<Button>();
	int count = 0;

	private Label entAnnualField = new Label();
	private Label entMedicalField = new Label();
	private Label entCasualField = new Label();
	private Label entOtherField = new Label();
	private Label entTotalField = new Label();

	private Label availAnnualField = new Label();
	private Label availMedicalField = new Label();
	private Label availCasualField = new Label();
	private Label availOtherField = new Label();
	private Label availTotalField = new Label();

	private Label balAnnualField = new Label();
	private Label balMedicalField = new Label();
	private Label balCasualField = new Label();
	private Label balOtherField = new Label();
	private Label balTotalField = new Label();

	private Label reqAnnualField = new Label();
	private Label reqMedicalField = new Label();
	private Label reqCasualField = new Label();
	private Label reqOtherField = new Label();
	private Label reqTotalField = new Label();

	private Label balAvailAnnualField = new Label();
	private Label balAvailMedicalField = new Label();
	private Label balAvailCasualField = new Label();
	private Label balAvailOtherField = new Label();
	private Label balAvailTotalField = new Label();

	Label ListLeaveStatusLabel = new Label("Leave Status");
	Label ListAnnualLabel = new Label("Annual");
	Label ListMedicalLabel = new Label("Medical");
	Label ListCasualLabel = new Label("Casual");
	Label ListOtherLabel = new Label("Others");
	Label ListTotalLabel = new Label("Total");
	Label ListEntitleMentLabel = new Label("Entitlement");
	Label ListAvailedLabel = new Label("Availed");
	Label ListBalanceLabel = new Label("Balance");
	Label ListRequestLabel = new Label("This Request");
	Label ListBalanceAvailLabel = new Label("Balance Available");

	// empty space
	Label emptytLabel = new Label("  ");
	Label emptytLabel1 = new Label("  ");
	Label emptytLabel2 = new Label("  ");
	Label emptytLabel3 = new Label("  ");
	Label emptytLabel4 = new Label("  ");

	// leave details list column

	Label detLeaveTypeLabel = new Label("Leave Type");
	Label detDateFromLabel = new Label("From");
	Label detDateFromHourLabel = new Label("Hour");
	Label detDateToLabel = new Label("To");
	Label detDateToHourLabel = new Label("Hour");
	Label detTotalLabel = new Label("Total");
	Label detRemarksLabel = new Label("Remarks");
	Label detActionLabel = new Label("Action");
	
	
	Label dynRowLeaveType;
	Label dynRowFromDate;
	Label dynRowFromDateHour;
	Label dynRowToDate;
	Label dynRowToDateHour;
	Label dynRowLeaveDay;
	//Label dynRowremakrs;
	

	Button submit = null;
	Button delete = null;
	Button update = null;
	Button addNew = null;
	Button reset = null;

	Timestamp tempFromDate = null;
	Timestamp tempToDate = null;
	Timestamp tempRPLDate = null;
	Timestamp tempDoj = null;
	ListItem listLeaveNature = null; /* 1.Annual 2.Medical 3.Casual 4.Others */
	ListItem leaveFromHour = null;
	ListItem leaveToHour = null;
	int leaveApplicationID = 0;
	int forwardTo_ID = 0;

	int m_C_BPartner_ID = 0;
	int hr_employee_id = 0;
	int hr_job_id = 0;
	int hr_department_id = 0;
	int updateIndex = -1;
	int supervisor_id = 0;
	BigDecimal leaveDay;
	int a = 0;
	boolean leaveReq;
	boolean isProbation = false;
	boolean allowAnnulLV = false;
	String gender = "";
	String isActive = "";
	String empStatus = "";
	String empGrp = "";
	BigDecimal aldyCasualLeaved;
	Date startDate = null;
	int AD_Client_ID = 0;
	Trx trx = null;
	
	//======================Ayesha
	
	int C_DocType_ID=0;
	boolean isEntered = false;
	Label desigLabel2 = new Label("Supervisor Designation");
	private Label desigField2 = new Label();
	int jobcant_super=0;
	int jobcant_employee=0;
	Textbox  dynRowremakrs=new Textbox();
	Textbox  rejectDescription=new Textbox();
	private WSearchEditor bpartnerSearch = null;
	Label rejActionLabel = new Label("");
	private Groupbox grpLeaveSelectionPanel = new Groupbox();
	
	Label SupervisorLabel = new Label("Supervisor");
	Label SupervisorDesgLabel = new Label("Supervisor Desg");
	Label editLabel = new Label("Edit Supervisor");
	
	//Label SLabel;// = new Label("");
	//Label SDLabel ;//= new Label("");
	//Button edt ;//= null;
	private ArrayList<Button> edt_selectionList = new ArrayList<Button>();
	private ArrayList superList = new ArrayList<Button>();
	private ArrayList superdesgList = new ArrayList<Button>();
	int m_Super_C_BPartner_ID = 0;
	int m_Super_HR_Employee_ID = 0;
	String approver ="";
	int approver_Bpartner_ID=0;
	int updateSupervisorIndex=0;
	
	ArrayList updateIndexList = new ArrayList();
	
	int jobgroup_employee=0;
	int jobgroup_supervisor=0;
////////////////////////////////////////////////////////////////////	
	private MAttachment m_attachment = null;
	private Button bFile = new Button();

	Label RelievingLabel = new Label("Relieving Officer");
	private Textbox RelievingField = new Textbox();
	
	//end

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WKFGLeaveApplicationForm.class);

	public WKFGLeaveApplicationForm() {
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createEmpSelectionPanel();
			createLeaveListSelectionPanel();
			createLeaveSelectionPanel();
			AddLeaveListDetails();

			getData();
			// Employee Details placement
			Caption caption = new Caption("Employee Info");
			//grpSelectionPanel.appendChild(caption);
			grpSelectionPanel.setVisible(true);
			form.appendChild(grpSelectionPanel);
		//	System.out.println("height: "+grpSelectionPanel.getHeight());
			
			Caption cap = new Caption("Leave Apply Window");
			grpLeaveSelectionPanel.appendChild(cap);
			grpLeaveSelectionPanel.setStyle(" overflow:auto;top:15%;");

			form.appendChild(grpLeaveSelectionPanel);
		//	System.out.println("height: "+grpLeaveSelectionPanel.getHeight());
			// previous Leave Details history placement
		//	Caption captionLeaveList = new Caption("Leave List Details");
			//grpLeaveListSelectionPanel.appendChild(captionLeaveList);
//			grpLeaveListSelectionPanel.setVisible(true);
//			this.appendChild(grpLeaveListSelectionPanel);

			emptytLabel.setStyle("height:10px;width:100%");
			form.appendChild(emptytLabel);

			// Leave Details Entry placement
			Caption captionLeave = new Caption("Leave Details");
			//grpLeaveSelectionPanel.appendChild(captionLeave);
//			grpLeaveSelectionPanel.setVisible(true);
//			this.appendChild(grpLeaveSelectionPanel);

			Caption captionLeaveDet = new Caption("Apply Lists");
			grpLeaveListDetSelectionPanel.appendChild(captionLeaveDet);
			//grpLeaveListDetSelectionPanel.setStyle("max-height:140px;");//overflow:auto");
			grpLeaveListDetSelectionPanel.setVisible(true);
			form.appendChild(grpLeaveListDetSelectionPanel);
		//	System.out.println("height: "+grpLeaveListDetSelectionPanel.getHeight());
			// BtnGroupbox.setStyle("height:4%;width:350px;position:absolute; left:84%; top:54.5%; overflow:auto;border: none");
			// this.appendChild(BtnGroupbox);
			// BtnGroupbox.setVisible(false);
			
//			grpSelectionPanel.setStyle("overflow:auto");

			confirmPanel
					.setStyle("height:5%;width:75%;top:94%;left:0%;position:absolute;");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
			confirmPanel.addActionListener(this);

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}
	
	SysnovaEmail sysEmail = null;
	private void dynParameter() throws Exception {
		// Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// BPartner
	/*	int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0,
				AD_Column_ID, DisplayType.Search);
		MLookup lookupUser = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0,
				1471, DisplayType.Search);
	 */
	/*	empField = new WSearchEditor("C_BPartner_ID", true, false, true,
				lookupBP);
		empField.addValueChangeListener(this);
	*/
	/*	supervisorField = new WSearchEditor("AD_User_ID", true, false, true,
				lookupUser);
		supervisorField.addValueChangeListener(this);
	*/	
		///added by shyamal: payroll Employee  column of Employee table
		String sqlcol="select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID=DB.getSQLValue(null, sqlcol);
		//end shyamal
				
		int AD_Column_ID = columnID; ///1000255;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		

		LPFField = new WDateEditor("dateFrom", true, false, true, null);
		LPTField = new WDateEditor("dateTo", true, false, true, null);

		repLeaveDateField = new WDateEditor("RPLeave", true, false, true, null);
		
		sysEmail = new SysnovaEmail();
	}

	private void createEmpSelectionPanel() {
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

		empLabel.setStyle("font-weight: bold;color:#666699; font-size:11px;");
		row1.appendCellChild(empLabel,1);
		//row1.appendCellChild(empField.getComponent(),2);
		int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		MUser usr=new MUser(Env.getCtx(),AD_User_ID,null);
		MBPartner bpartner = new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),null);
		m_C_BPartner_ID= bpartner.getC_BPartner_ID();
		System.out.println(bpartner.getName());
		empField.setValue(bpartner.getName());
		row1.appendCellChild(empField,2);	
		empField.setStyle("font-size:11px;");
		

		empIdLabel.setStyle("font-weight: bold;color:#666699; font-size:11px;");
		row1.appendCellChild(empIdLabel,1);
		empIdField.setStyle("font-size: 12px;");
		row1.appendCellChild(empIdField,2);
		empIdField.setStyle("font-size:11px;");

	/*	desigLabel.setStyle("font-weight: bold;color:#666699; font-size:12px");
		row1.appendCellChild(desigLabel,1);
		desigField.setStyle("font-size:12px");
		row1.appendCellChild(desigField,2);
	*/
		supervisorLabel.setStyle("font-weight: bold;color:#666699; font-size:11px;");
		row1.appendCellChild(supervisorLabel,2);
		//row1.appendCellChild(supervisorField.getComponent(),2);
		row1.appendCellChild(bpartnerSearch.getComponent(),2);
		//bpartnerSearch.setStyle("font-size:11px;");
		
//		row1.setSpans("1,1,1,1,1,1,1,2,1,2");

		row1 = rows.newRow();
		// row1.setSpans("1,1,1,2");

		deptLabel.setStyle("font-weight: bold;color:#666699; font-size:11px;");
		row1.appendCellChild(deptLabel,1);
		deptField.setStyle("font-size: 12px;");
		row1.appendCellChild(deptField,2);
		deptField.setStyle("font-size:11px;");

		orgLabel.setStyle("font-weight: bold;color:#666699; font-size:11px");
		row1.appendCellChild(orgLabel,1);
		orgField.setStyle("font-size:12px;");
		row1.appendCellChild(orgField,2);
		orgField.setStyle("font-size:11px;");
		/*
		 * statusLabel.setStyle("font-weight: bold;color:#666699; font-size:12px"
		 * ); row1.appendChild(statusLabel.rightAlign());
		 * statusField.setStyle("font-size:12px;");
		 * row1.appendChild(statusField);
		 */

	/*	supervisorLabel.setStyle("font-weight: bold;color:#666699; font-size:12px;");
		row1.appendCellChild(supervisorLabel,1);
		row1.appendCellChild(supervisorField.getComponent(),2);
	*/
		//row1 = rows.newRow();
		desigLabel2.setStyle("font-weight: bold;color:#666699; font-size:11px;");
		row1.appendCellChild(desigLabel2,2);
		desigField2.setStyle("font-size: 12px;");
		row1.appendCellChild(desigField2,2);
		desigField2.setStyle("font-size:11px;");
		
		row1 = rows.newRow();
		desigLabel.setStyle("font-weight: bold;color:#666699; font-size:11px");
		row1.appendCellChild(desigLabel,1);
		desigField.setStyle("font-size:12px");
		row1.appendCellChild(desigField,2);
		desigField.setStyle("font-size:11px;");
		
		grpSelectionPanel.appendChild(selectionPanel);
		// confirmPanel.setEnabled("Ok", false);
		
	}

	private void getData() {
		
		getEmpInfo(m_C_BPartner_ID);

		/*
		for (int i=1;i<=12;i++) {
			
			BigDecimal number12= new BigDecimal(12);
			BigDecimal countLV=new BigDecimal(10);
			BigDecimal presentmonth=new BigDecimal(i);
			countLV = (countLV.divide(number12,10,BigDecimal.ROUND_FLOOR));
			//System.out.println("leave day "+i+ " "+countLV+"resMult by "+presentmonth+": "+countLV.multiply(presentmonth));
			
			countLV=countLV.multiply(presentmonth).setScale(0,RoundingMode.CEILING);//, BigDecimal.ROUND_HALF_UP);
			//long duration=Math.round(countLV.floatValue());
			System.out.println("leave day "+i+": "+countLV);
			//System.out.println("divide scale: "+i+" : "+countLV.setScale(0,RoundingMode.CEILING));
			//System.out.println("leave day "+i+" : "+ duration);
		}
		for (int i=1;i<=6;i++) {
			
			BigDecimal number6= new BigDecimal(6);
			BigDecimal countLV=new BigDecimal(4);
			BigDecimal presentmonth=new BigDecimal(i);
			countLV = (countLV.divide(number6,12,BigDecimal.ROUND_FLOOR));
			//System.out.println("leave day "+i+ " "+countLV+"resMult by "+presentmonth+": "+countLV.multiply(presentmonth));
			
			countLV=countLV.multiply(presentmonth).setScale(0,RoundingMode.CEILING);//, BigDecimal.ROUND_HALF_UP);
			//long duration=Math.round(countLV.floatValue());
			//System.out.println("divide: "+countLV);
			//System.out.println("divide scale: "+i+" : "+countLV.setScale(0,RoundingMode.CEILING));
			//System.out.println("leave day "+i+" : "+ duration);
			System.out.println("leave day "+i+": " +countLV);
		}
		*/
		
		if (hr_employee_id > 0) {
			InitEntitlement();
			AddSelectLeaveList();
			boolean avail = CheckAvailed(hr_employee_id);
			if (avail)
				CheckBalance();
			else {
				InitAvailed();
				// this.InitBalance();
				CheckBalance();
				InitRequested();
				CheckBalAvailed();
			}
			ClearItem();
			ClearLeaveListPanel();
			AddLeaveListDetails();
			getLeaveInfo(hr_employee_id);
			Reset();
		}
		//==============job cant ==12
		//if(jobcant_employee >= 11) {
		//if(jobcant_employee == 11 || jobcant_employee == 12) {
		if(jobgroup_employee == 11 || jobgroup_employee == 12) {
			/* blocked by ayesha as liton bhaiya resigned @03aug2025
			int sv_HR_Admin_ID= getHRAdmin();
			bpartnerSearch.setValue(sv_HR_Admin_ID);
			MHREmployee  emp =new MHREmployee(Env.getCtx(), sv_HR_Admin_ID, null);
			if(emp.getC_BPartner_ID()>0) {
				m_Super_HR_Employee_ID=sv_HR_Admin_ID;				
				int C_Bpartner_ID =emp.getC_BPartner_ID();
				m_Super_C_BPartner_ID=C_Bpartner_ID;
				supervisor_id = getPersonalUserID(C_Bpartner_ID);
				String desg= getdesignation(C_Bpartner_ID);
				desigField2.setValue(desg);
			}
			bpartnerSearch.setReadWrite(false);
			*/
		}
		//==============================

		
	}

	private void createLeaveListSelectionPanel() {
		InitialLeaveList();
		if (hr_employee_id > 0) {
			boolean avail = CheckAvailed(hr_employee_id);
			if (avail)
				CheckBalance();
			else {
				InitAvailed();
				InitBalance();
			}
		} else {
			InitAvailed();
			InitBalance();
		}
		InitRequested();
		InitBalAvailed();
		Rows rows = null;
		Row row1 = null;
		Grid parameterLeaveListLayout = new Grid();

		grpSelectionPanel.appendChild(parameterLeaveListPanel);
		parameterLeaveListPanel.setVisible(true);
		//parameterLeaveListLayout.setHeight("100%");
		parameterLeaveListLayout.setHeight("100%");
		parameterLeaveListPanel.appendChild(parameterLeaveListLayout);
		//parameterLeaveListPanel.setStyle("height:120px; width:100%; overflow:auto");
		parameterLeaveListLayout.setVisible(true);
		rows = parameterLeaveListLayout.newRows();
		row1 = rows.newRow();

		ListLeaveStatusLabel
				.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListLeaveStatusLabel,1);
		ListAnnualLabel
				.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListAnnualLabel.rightAlign(),1);
		ListMedicalLabel
				.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListMedicalLabel.rightAlign(),1);
		ListCasualLabel
				.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListCasualLabel.rightAlign(),1);
		ListOtherLabel
				.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListOtherLabel.rightAlign(),1);
		ListTotalLabel
				.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListTotalLabel.rightAlign(),1);

		row1 = rows.newRow();
		entAnnualField.setStyle("font-size:10px;");
		entMedicalField.setStyle("font-size:10px;");
		entCasualField.setStyle("font-size:10px;");
		entOtherField.setStyle("font-size:10px;");
		entTotalField.setStyle("font-size:10px;");

		ListEntitleMentLabel.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListEntitleMentLabel,1);
		row1.appendCellChild(entAnnualField.rightAlign(),1);
		row1.appendCellChild(entMedicalField.rightAlign(),1);
		row1.appendCellChild(entCasualField.rightAlign(),1);
		row1.appendCellChild(entOtherField.rightAlign(),1);
		row1.appendCellChild(entTotalField.rightAlign(),1);

		
		row1 = rows.newRow();

		availAnnualField.setStyle("font-size:10px;");
		availMedicalField.setStyle("font-size:10px;");
		availCasualField.setStyle("font-size:10px;");
		availOtherField.setStyle("font-size:10px;");
		availTotalField.setStyle("font-size:10px;");

		ListAvailedLabel.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListAvailedLabel,1);
		row1.appendCellChild(availAnnualField.rightAlign(),1);
		row1.appendCellChild(availMedicalField.rightAlign(),1);
		row1.appendCellChild(availCasualField.rightAlign(),1);
		row1.appendCellChild(availOtherField.rightAlign(),1);
		row1.appendCellChild(availTotalField.rightAlign(),1);

		row1 = rows.newRow();

		balMedicalField.setStyle("font-size:10px;");
		balAnnualField.setStyle("font-size:10px;");
		balOtherField.setStyle("font-size:10px;");
		balCasualField.setStyle("font-size:10px;");
		balTotalField.setStyle("font-size:10px;");
		
		ListBalanceLabel.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListBalanceLabel,1);
		row1.appendCellChild(balAnnualField.rightAlign(),1);
		row1.appendCellChild(balMedicalField.rightAlign(),1);
		row1.appendCellChild(balCasualField.rightAlign(),1);
		row1.appendCellChild(balOtherField.rightAlign(),1);
		row1.appendCellChild(balTotalField.rightAlign(),1);

		row1 = rows.newRow();

		reqAnnualField.setStyle("font-size:10px;");
		reqMedicalField.setStyle("font-size:10px;");
		reqCasualField.setStyle("font-size:10px;");
		reqOtherField.setStyle("font-size:10px;");
		reqTotalField.setStyle("font-size:10px;");
		
		ListRequestLabel.setStyle("font-weight: bold;color:#666699;font-size:10px;");
		row1.appendCellChild(ListRequestLabel,1);
		row1.appendCellChild(reqAnnualField.rightAlign(),1);
		row1.appendCellChild(reqMedicalField.rightAlign(),1);
		row1.appendCellChild(reqCasualField.rightAlign(),1);
		row1.appendCellChild(reqOtherField.rightAlign(),1);
		row1.appendCellChild(reqTotalField.rightAlign(),1);

	/*	row1 = rows.newRow();

		ListBalanceAvailLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(ListBalanceAvailLabel,1);
		row1.appendCellChild(balAvailAnnualField.rightAlign(),1);
		row1.appendCellChild(balAvailMedicalField.rightAlign(),1);
		row1.appendCellChild(balAvailCasualField.rightAlign(),1);
		row1.appendCellChild(balAvailOtherField.rightAlign(),1);
		row1.appendCellChild(balAvailTotalField.rightAlign(),1);
	 */
		// grpLeaveListSelectionPanel.setStyle(" overflow:auto");
		grpSelectionPanel.appendChild(selectionLeaveListPanel);
		// confirmPanel.setEnabled("Ok", true);
	}

	private void createLeaveSelectionPanel() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLeaveLayout = new Grid();

		//grpSelectionPanel.appendChild(parameterLeavePanel);
		grpLeaveSelectionPanel.appendChild(parameterLeavePanel);
		parameterLeavePanel.setVisible(true);
		//parameterLeaveLayout.setHeight("100%");

		
		//parameterLeavePanel.appendChild(cap);
		parameterLeavePanel.appendChild(parameterLeaveLayout);
		parameterLeaveLayout.setVisible(true);
		rows = parameterLeaveLayout.newRows();
		row1 = rows.newRow();

		leaveNatureField = new Listbox();
		leaveNatureFromHourField = new Listbox();
		leaveNatureToHourField = new Listbox();

		leaveNatureLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1.appendCellChild(leaveNatureLabel,1);
		row1.appendCellChild(leaveNatureField,1);
		leaveNatureField.setStyle("font-size:11px;");
		leaveNatureField.addActionListener(this);
		AddSelectLeaveList();

		row1.appendCellChild(RelievingLabel,1);
		row1.appendCellChild(RelievingField,1);
		ZKUpdateUtil.setWidth(RelievingField, "100%");
		RelievingField.setMultiline(true);
		RelievingLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		
		repLeaveDateLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1.appendCellChild(repLeaveDateLabel,1);
		row1.appendCellChild(repLeaveDateField.getComponent(),1);
		repLeaveDateField.addValueChangeListener(this);
		repLeaveDateField.setVisible(true);
		repLeaveDateLabel.setVisible(true);
		
		//row1.appendCellChild(emptytLabel,1);
		//row1.appendCellChild(emptytLabel1,2);
		emptytLabel1.setStyle("font-size:11px;");
		// row1.appendCellChild(emptytLabel2,1);
		// row1.appendChild(emptytLabel3);

		row1 = rows.newRow();
		LeavePeriodFromLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1.appendCellChild(LeavePeriodFromLabel,1);
		row1.appendCellChild(LPFField.getComponent(),1);
		LPFField.addValueChangeListener(this);

		leaveNatureFromHourField.setStyle("font-size:11px;");
		row1.appendCellChild(leaveNatureFromHourField,1);

		leaveNatureFromHourField.addActionListener(this);

		leaveNatureFromHourField.setRows(1);
		leaveNatureFromHourField.setMold("select");
		leaveNatureFromHourField.appendItem("Select Half Day", 0);
		leaveNatureFromHourField.appendItem("1st Half", 1);
		leaveNatureFromHourField.appendItem("2nd Half", 2);

		LeavePeriodToLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1.appendCellChild(LeavePeriodToLabel,1);
		row1.appendCellChild(LPTField.getComponent(),1);

		LPTField.addValueChangeListener(this);

		row1.appendCellChild(leaveNatureToHourField,2);
		leaveNatureToHourField.setStyle("font-size:11px;");

		leaveNatureToHourField.addActionListener(this);

		leaveNatureToHourField.setRows(1);
		leaveNatureToHourField.setMold("select");
		leaveNatureToHourField.appendItem("Select Half Day", 0);
		leaveNatureToHourField.appendItem("1st Half", 1);
		leaveNatureToHourField.appendItem("2nd Half", 2);
				

		row1 = rows.newRow();

		purposeField = new Textbox();
		purposeLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1.appendCellChild(purposeLabel);
		purposeField.setStyle("font-size:11px;");
		purposeField.setMultiline(true);
		row1.appendCellChild(purposeField,1);

		totalField = new Label();
		totalLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1.appendCellChild(totalLabel);
		totalField.setStyle("font-size:11px;");
		row1.appendCellChild(totalField,1);

		//===========================
		bFile.setLabel("Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;font-size:11px;color:#380000;");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 1);
		bFile.setEnabled(false);
		//==================================

		reset = new Button("Reset");
		reset.setTooltiptext("Reset the fields.");
		// attachmentBtn.setEnabled(false);
		reset.addEventListener(Events.ON_CLICK, this);
		reset.setStyle("font-size:11px;font-weight:bold;color:#380000;");
		row1.appendCellChild(reset,1);

		// ADD NEW button placement
		addNew = new Button("Add To List");
		addNew.setTooltiptext("Add New Item To List.");
		// attachmentBtn.setEnabled(false);
		addNew.addEventListener(Events.ON_CLICK, this);
		addNew.setStyle("font-size:11px;font-weight:bold;color:#380000;");
		row1.appendCellChild(addNew,1);

		// submit button for submit request for approval

		// submit = new Button("Submit");
		// submit.setTooltiptext("Request for approval.");
		// //attachmentBtn.setEnabled(false);
		// submit.addEventListener(Events.ON_CLICK, this);
		// submit.setStyle("height: 25px; width:80px;font-size:12px;font-weight:bold;color:#380000");
		// row1.appendChild(submit);

		row1 = rows.newRow();

		// grpLeaveSelectionPanel.setStyle(" overflow:auto;margin-top:10px;top:10%;");
		grpSelectionPanel.appendChild(selectionLeavePanel);
		// confirmPanel.setEnabled("Ok", true);
	}

	private void AddSelectLeaveList() {
		if(leaveNatureField!=null)
			leaveNatureField.getChildren().clear();
		leaveNatureField.setRows(1);
		leaveNatureField.setMold("select");
		if (hr_employee_id > 0 && selectLeaveList.size() == 0) {
			selectLeaveList = getLeaveList();
		}
		if (selectLeaveList != null && selectLeaveList.size() > 0) {
			leaveNatureField.appendItem("Select", 0);
			int cnt=1;
			for (int i = 0; i < selectLeaveList.size(); i++) {
			/*	if (i == 1) {
					leaveNatureField.appendItem("Select", 0);
				}
				*/
				if (selectLeaveList.get(i).toString().contains("Late"))
					continue;
				
			/*	if ( (jobcant_employee >=8) && selectLeaveList.get(i).toString().contains("Replacement"))
					continue;
			*/	
				if (isProbation
						&& selectLeaveList.get(i).toString()
								.contains("Casual Leave")) {
					leaveNatureField.appendItem(selectLeaveList.get(i)
							.toString(), i+1);
				} else if (!isProbation && gender.contains("M")) {
					if (selectLeaveList.get(i).toString()
							.contains("Maternity Leave")) {
						continue;
					} else {
						leaveNatureField.appendItem(selectLeaveList.get(i)
								.toString(), i+1);
					}
				}
				else if (isProbation && gender.contains("M")) {
					if (selectLeaveList.get(i).toString()
							.contains("Maternity Leave")) {
						continue;
					} else {
						leaveNatureField.appendItem(selectLeaveList.get(i)
								.toString(), i+1);
					}
				}else {
					leaveNatureField.appendItem(selectLeaveList.get(i)
							.toString(),i+1);
				}
				//cnt++;

			}
			//cnt=0;
		} else {
			leaveNatureField.appendItem("Select", 0);
		}
		
	}

	private void AddLeaveListDetails() {
		grpLeaveListDetSelectionPanel.appendChild(parameterLeaveListDetPanel);
		parameterLeaveListDetPanel.setVisible(true);
	//	parameterLeaveLayoutDynSelection.setHeight("100%");
		parameterLeaveListDetPanel.setStyle("height:125px; width:100%;overflow:auto");
		parameterLeaveListDetPanel
				.appendChild(parameterLeaveLayoutDynSelection);
		parameterLeaveLayoutDynSelection.setVisible(true);
		rowsDynSelection = parameterLeaveLayoutDynSelection.newRows();
		row1DynSelection = rowsDynSelection.newRow();

		detLeaveTypeLabel
				.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1DynSelection.appendCellChild(detLeaveTypeLabel,1);

		detDateFromLabel.setStyle("font-weight: bold;color:#666699");
		row1DynSelection.appendCellChild(detDateFromLabel,1);

		detDateFromHourLabel
				.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		//row1DynSelection.appendCellChild(detDateFromHourLabel,1);

		detDateToLabel
				.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1DynSelection.appendCellChild(detDateToLabel,1);

		detDateToHourLabel
				.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		//row1DynSelection.appendCellChild(detDateToHourLabel,1);

		detTotalLabel
				.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1DynSelection.appendCellChild(detTotalLabel,1);

		detRemarksLabel
				.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1DynSelection.appendCellChild(detRemarksLabel,1);

		detActionLabel
				.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		//row1DynSelection.appendCellChild(detActionLabel,2);
		row1DynSelection.appendCellChild(detActionLabel,1);
		
		
		
		//===============================
		rejActionLabel.setValue("Msg / Edit action");
		rejActionLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		row1DynSelection.appendCellChild(rejActionLabel,1);
		
		
		//================Supervisor edit
		SupervisorLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		SupervisorDesgLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");
		editLabel.setStyle("font-weight: bold;color:#666699;font-size:11px;");		
		row1DynSelection.appendCellChild(SupervisorLabel,1);
		row1DynSelection.appendCellChild(SupervisorDesgLabel,1);
		row1DynSelection.appendCellChild(editLabel,1);
				
				
		//===============================
		
		row1DynSelection = rowsDynSelection.newRow();

//		selectionLeaveListDetPanel.setStyle("height:30px;max-height:30px;overflow: scroll;");
//		parameterLeaveListDetPanel.setStyle("height:80%;overflow: auto;");
//		grpLeaveListDetSelectionPanel.setStyle("height:15%;overflow: auto;");
//		grpLeaveListDetSelectionPanel.appendChild(selectionLeaveListDetPanel);

	}

	private void AddLeaveItemList() {

		int leaveType = 0;
		listLeaveNature = leaveNatureField.getSelectedItem();
		if (listLeaveNature != null) {
			leaveType = Integer.parseInt(listLeaveNature.getValue().toString());
		}

		String remarks = purposeField.getValue();
		
		if(remarks!=null && remarks.isEmpty()) {
			FDialog.warn(m_WindowNo, form, "Warning",
					"Please fill remarks/purpose.");
			return;
		}
		
		if(remarks.contains("'")) {
			remarks=remarks.replaceAll("'", "");
		}
		
		String rlvoff = RelievingField.getValue(); //relieving officer

		Timestamp fromDate = (Timestamp) LPFField.getValue();
		Timestamp toDate = (Timestamp) LPTField.getValue();

		ListItem fromHour = leaveNatureFromHourField.getSelectedItem();
		ListItem toHour = leaveNatureToHourField.getSelectedItem();

		if (fromDate == null) {
			FDialog.warn(m_WindowNo, form, "Warning",
					"Please fill leave period from date.");
			return;
		} else if (toDate == null) {
			FDialog.warn(m_WindowNo, form, "Warning",
					"Please fill leave period to date.");
			return;
		}
		
		//=============by ayesha
		BigDecimal fromhalfday = Env.ZERO;
		BigDecimal tohalfday = Env.ZERO;
		if(fromHour.getValue().toString() != null && !fromHour.getValue().toString().isEmpty())
			fromhalfday= new BigDecimal(fromHour.getValue().toString());
		if(toHour.getValue().toString() != null && !toHour.getValue().toString().isEmpty())
			tohalfday = new BigDecimal (toHour.getValue().toString());
		if( fromhalfday.compareTo(Env.ZERO) == 1 && tohalfday.compareTo(Env.ZERO) == 1) {
			if(fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) == 0 ) {
				FDialog.error(m_WindowNo, form, "Error",
						"Invalid Combination of half day.");
				return;
			}			
			if(fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) ==1 ) {
				FDialog.error(m_WindowNo, form, "Error",
						"Invalid Combination of half day.");
				return;
			}
			if(fromhalfday.compareTo(Env.ONE) == 1 && tohalfday.compareTo(Env.ONE) ==1 ) {
				FDialog.error(m_WindowNo, form, "Error",
						"Invalid Combination of half day.");
				return;
			}
		}
		if(fromhalfday.compareTo(Env.ONE) == 0  ) {
			
			//other leave not possible
			if( !fromDate.equals(toDate) ) {
				FDialog.error(m_WindowNo, form, "Error",
						"Invalid Combination of half day.");
				return;
			}								
		}
		if(tohalfday.compareTo(Env.ONE) == 1  ) {
			
			//other leave not possible
			if( !fromDate.equals(toDate) ) {
				FDialog.error(m_WindowNo, form, "Error",
						"Invalid Combination of half day.");
				return;
			}								
		}
		//end

		//if(!gender.contains("M")) {
			if (leaveType == 10) {
				tempRPLDate = (Timestamp) repLeaveDateField.getValue();
				if (!fromDate.equals(toDate)) {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Replacement leave can not take more than 1 at a time.");
					return;
				}
			}
		/*}else {
			if (leaveType == 6) {
				tempRPLDate = (Timestamp) repLeaveDateField.getValue();
				if (!fromDate.equals(toDate)) {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Replacement leave can not take more than 1 at a time.");
					return;
				}
			}
		}
		*/
			
		//================================
		String leaveTypeS = getLeaveTypeAsString(leaveType);

		if (leaveTypeS == "Medical Leave") {
			
			if(m_attachment == null) {
				if (leaveDay.compareTo(new BigDecimal(2)) > 0 ) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please provide attachment");
					return;
				}
			}
		}				
		//=================================	
						
			
		if (leaveType == 3 && new BigDecimal(3).compareTo(leaveDay) < 0) {
			FDialog.warn(m_WindowNo, form, "Warning",
					"Can not take leave more than 3 days as Casual Leave ");
			return;
		} else if (updateIndex > -1 && leaveType > 0 && !fromDate.equals(null)
				&& !toDate.equals(null)) {
			UpdateList();
		} else if (leaveType > 0 && !fromDate.equals(null)
				&& !toDate.equals(null)) {
			boolean dValid = CheckLeaveDate(fromDate);
			boolean check = CheckRequestedUI();
			// boolean checkLeave = IsLeaveAvailed(fromDate, toDate);

			// leave validity for db checking leave dates
			boolean leaveValidity = getDBLeaveDates(hr_employee_id, fromDate,
					toDate);
			if (leaveValidity) {

				// if (dValid && check && checkLeave) {
				if (dValid && check) {
					count = objSaveLeaveList.size();

					Date datefrom = new Date(fromDate.getTime());
					Date dateTo = new Date(toDate.getTime());
					DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
					String dFrom = format.format(datefrom);
					String dTo = format.format(dateTo);
					String rleave = "";
					if (tempRPLDate != null) {
						rleave = format.format(tempRPLDate.getTime());
					}

					Vector<Object> objItem = new Vector<Object>();
					objItem.add(leaveType);
					objItem.add(dFrom);
					objItem.add(fromHour.getValue());
					objItem.add(dTo);
					objItem.add(toHour.getValue());
					objItem.add(leaveDay);
					objItem.add(remarks);
					objItem.add(rleave);
					objItem.add(0); // leaveapplication id
					objItem.add(" "); // status like approve or reject
					objItem.add(" "); // Description like reject reason

					//==============approver
					Label SLabel;// = new Label("");
					Label SDLabel ;//= new Label("");
					Button edt ;
					if(m_Super_C_BPartner_ID>0) {
						MBPartner partner = new MBPartner (Env.getCtx(),m_Super_C_BPartner_ID,null );
						String desg= getdesignation(m_Super_C_BPartner_ID);
						objItem.add(partner.getName());//11
						objItem.add(desg);
						objItem.add(m_Super_HR_Employee_ID);
						
						//SLabel = new Label(partner.getName());
						//SDLabel = new Label(desg);
						//edt = new Button("Edit Supervisor");
						
						SLabel = new Label();
						SLabel.setValue(partner.getName());
						SDLabel = new Label();
						SDLabel.setValue(desg);
						edt = new Button("Edit Supervisor");
						
					}else {
						objItem.add(" ");//11
						objItem.add(" ");
						objItem.add(" ");
						
						SLabel = new Label();
						SDLabel = new Label();
						edt = new Button();
					}
					
					//=============by ayesha for attachment
					objItem.add(m_attachment); // 14  attachment
					m_attachment= null;
					bFile.setLabel("Attachment");
					
					objItem.add(rlvoff); //15 relieving officer
					
					//end
					
					//=======================
					objSaveLeaveList.add(objItem);
					// RearrangeList();
					String leaveCat = getLeaveTypeAsString(Integer
							.parseInt(listLeaveNature.getValue().toString()));
					if (tempRPLDate != null) {
						dynRowLeaveType = new Label(leaveCat.concat(" (")
								.concat(rleave).concat(")"));
					} else {
						dynRowLeaveType = new Label(leaveCat);
					}
					dynRowFromDate = new Label(dFrom);
					String hourFrom = getHourTypeAsString(Integer
							.parseInt(fromHour.getValue().toString()));
					dynRowFromDateHour = new Label(hourFrom);
					dynRowToDate = new Label(dTo);
					String hourTo = getHourTypeAsString(Integer
							.parseInt(toHour.getValue().toString()));
					dynRowToDateHour = new Label(hourTo);
					
					//==============
					dynRowLeaveType.setStyle("font-size:11px;");
					dynRowFromDate.setStyle("font-size:11px;");
					dynRowFromDateHour.setStyle("font-size:11px;");
					dynRowToDate.setStyle("font-size:11px;");
					dynRowToDateHour.setStyle("font-size:11px;");
					
					dynRowremakrs.setStyle("font-size:11px;");
					
					//=================
					//dynRowremakrs = new Label(remarks);
					dynRowremakrs = new Textbox();
					dynRowremakrs.setValue(remarks);
					dynRowremakrs.setMultiline(true);
					dynRowremakrs.setReadonly(true);
					dynRowremakrs.setWidth("100px");
					
					dynRowLeaveDay = new Label(String.valueOf(leaveDay));
					dynRowLeaveDay.setStyle("font-size:11px;");
					row1DynSelection.appendCellChild(dynRowLeaveType,1);
					// row1DynSelection.appendChild((Component)
					// listLeaveNature.getValue());
					row1DynSelection.appendCellChild(dynRowFromDate,1);
				//	row1DynSelection.appendCellChild(dynRowFromDateHour,1);
					row1DynSelection.appendCellChild(dynRowToDate,1);
				//	row1DynSelection.appendCellChild(dynRowToDateHour,1);
					row1DynSelection.appendCellChild(dynRowLeaveDay,1);
					row1DynSelection.appendCellChild(dynRowremakrs,1);

					delete = new Button("Del");
					delete.setTooltiptext("Delete request.");
					// attachmentBtn.setEnabled(false);
					delete.addEventListener(Events.ON_CLICK, this);
					// cancel.addEventListener(Events.ON_CLICK,this);
					delete.setStyle("font-size:11px;font-weight:bold;color:#380000");
					row1DynSelection.appendCellChild(delete,1);
					del_selectionList.add(delete);

					update = new Button("Edit");
					update.setTooltiptext("Update request.");
					update.addEventListener(Events.ON_CLICK, this);
					update.setStyle("font-size:11px;font-weight:bold;color:#380000");
					row1DynSelection.appendCellChild(update,1);
					edit_selectionList.add(update);
					
					
					//==========for supervisor==========	
					edt.addEventListener(Events.ON_CLICK, this);
					edt.setStyle("font-size:11px;font-weight:bold;color:#380000");
					row1DynSelection.appendCellChild(SLabel,1);
					row1DynSelection.appendCellChild(SDLabel,1);
					row1DynSelection.appendCellChild(edt,1);
					edt_selectionList.add(edt);					
					//=======================
					
					row1DynSelection = rowsDynSelection.newRow();

					CheckRequested();
					Reset();

					// count++;
				}
			} else {
				FDialog.warn(m_WindowNo, form, "Warning", "Already Leave Taken");
				return;
			}
		}

		else {
			FDialog.warn(m_WindowNo, form, "Warning",
					" Please fill all the mendatory fields ");
			return;
		}
	}

	private void UpdateList() {

		int leaveType = 0;
		if (listLeaveNature != null) {
			leaveType = Integer.parseInt(listLeaveNature.getValue().toString());
		}
		String remarks = purposeField.getValue();
		if(remarks.contains("'")) {
			remarks=remarks.replaceAll("'", "");
		}
		
		String rlvoff = RelievingField.getValue(); //relieving officer
		
		Timestamp fromDate = (Timestamp) LPFField.getValue();
		Timestamp toDate = (Timestamp) LPTField.getValue();
		ListItem fromHour = leaveNatureFromHourField.getSelectedItem();
		ListItem toHour = leaveNatureToHourField.getSelectedItem();

		boolean result = CheckLeaveDateUpdate(toDate, fromDate,updateIndex);
		boolean check = false;
		boolean leaveValidity = false;
		if (result) {
			check = CheckRequestedUI();
			leaveValidity = getDBLeaveDates(hr_employee_id, fromDate, toDate);
		}

		// if (result && check && checkLeave) {

		// leave validity for db checking leave dates
		if (leaveValidity) {
			if (result && check) {
				Date datefrom = new Date(fromDate.getTime());
				Date dateTo = new Date(toDate.getTime());
				DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				String dFrom = format.format(datefrom);
				String dTo = format.format(dateTo);
				String rleave = "";
				if (tempRPLDate != null) {
					rleave = format.format(tempRPLDate.getTime());
				}

				Vector<Object> objItem = new Vector<Object>();
				objItem.add(leaveType);
				objItem.add(dFrom);
				objItem.add(fromHour.getValue());
				objItem.add(dTo);
				objItem.add(toHour.getValue());
				objItem.add(leaveDay);
				objItem.add(remarks);
				objItem.add(rleave);
				objItem.add(leaveApplicationID);
				objItem.add(" ");//objItem.add("Pending");
				objItem.add(" ");

				//==============approver (need to set supervisor--------
				if(m_Super_C_BPartner_ID>0) {
					MBPartner partner = new MBPartner (Env.getCtx(),m_Super_C_BPartner_ID,null );
					String desg= getdesignation(m_Super_C_BPartner_ID);
					objItem.add(partner.getName());//11
					objItem.add(desg);	
					objItem.add(m_Super_HR_Employee_ID);
					
				}else {
					objItem.add(" ");//11
					objItem.add(" ");	
					objItem.add(" ");
				}							
				//=======================
				
				//=============by ayesha for attachment
				objItem.add(m_attachment); // 14  attachment
				m_attachment= null;
				bFile.setLabel("Attachment");
				//end
				
				objItem.add(rlvoff); //15 relieving officer
				
				objSaveLeaveList.set(updateIndex, objItem);

				ClearLeaveListPanel();
				del_selectionList.clear();
				edit_selectionList.clear();
				//==========for supervisor==========
				edt_selectionList.clear(); 
				//superList.clear();  
				//superdesgList.clear();  
				//=======================
				
				if (objSaveLeaveList.size() > 0) {
					AddLeaveListDetails();
					RearrangeList();
					CheckRequested();
					Reset();
					addNew.setLabel("Add To List");
				}
			}
		} else {
			FDialog.warn(m_WindowNo, form, "Warning", "Already Leave Taken");
			return;
		}
	}

	// private boolean IsLeaveAvailed(Timestamp dateFrom, Timestamp dateTo){
	// if (preLeaveLists.size()>0) {
	// for (int i = 0; i < preLeaveLists.size(); i++) {
	// Vector list = (Vector) preLeaveLists.get(i);
	// if (dateFrom.equals((Timestamp)list.get(0)) ||
	// dateFrom.after((Timestamp)list.get(0)) ||
	// dateFrom.before((Timestamp)list.get(1))) {
	// FDialog.error(m_WindowNo, this, "Warning", "Already absent on this day");
	// LPTField.setValue(" ");
	// return false;
	// }
	// else if (dateTo.equals((Timestamp)list.get(0)) ||
	// dateTo.after((Timestamp)list.get(0)) ||
	// dateTo.before((Timestamp)list.get(1))) {
	// FDialog.error(m_WindowNo, this, "Warning", "Already absent on this day");
	// LPTField.setValue(" ");
	// return false;
	// }
	// }
	// }
	// return true;
	// }

	private void getEmpInfo(int bpartner_id) {

		String sql = ""
				+ "Select Distinct emp.hr_employee_ID,emp.value,emp.name, emp.hr_job_id,job.name as desig, dept.HR_Department_ID, dept.name as dept"
				+ ",emp.startDate as doj,appr.name as appraisal,su.ad_user_id "
				+ " ,case when reviewer.name is null then rsu.name else reviewer.name end as reviewer,rsu.ad_user_id as reviewerID "
				+ " , (Select name from ad_org where ad_org_id=emp.ad_org_id) org, emp.sex, emp.startdate, emp.isactive, emp.status, emp.hr_employee_group,job.jobcant "
				+ " , l.value "
				+ " from 	hr_employee emp  "
				+ " join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+ " left join hr_list l on(l.hr_list_ID = job.hr_list_ID) "
				+ " join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
				+ " left join AD_User as usr on (usr.C_BPartner_ID =emp.C_BPartner_ID) "
				+ " left join AD_User as su on (usr.Supervisor_ID =su.AD_User_ID)"
				+ " left join C_BPartner as appr on (appr.C_BPartner_ID =su.C_BPartner_ID)"
				+ " left join AD_User as rsu on (su.Supervisor_ID =rsu.AD_User_ID)"
				+ " left join C_BPartner as reviewer on (rsu.C_BPartner_ID =reviewer.C_BPartner_ID)"
				+ " where emp.ad_client_id = " + AD_Client_ID
				+ " and emp.C_BPartner_ID=" + bpartner_id;
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				empIdField.setValue(rs.getString(2));
				desigField.setValue(rs.getString(5));
				deptField.setValue(rs.getString(7));
				// joinDateField.setValue(rs.getString(8));
				// appraiserField.setValue(rs.getString(9));
				// reviewerField.setValue(rs.gchildetString(11));
				orgField.setValue(rs.getString(13));

				hr_employee_id = rs.getInt(1);
				hr_job_id = rs.getInt(4);
				hr_department_id = rs.getInt(6);
				// appraiser_id=rs.getInt(10);
				// reviewer_id=rs.getInt(12);
				gender = rs.getString(14);
				startDate = rs.getTimestamp(15);
				isActive = rs.getString(16);
				empStatus = rs.getString(17);
				empGrp = rs.getString(18);
				jobcant_employee= rs.getInt(19);
				jobgroup_employee= Integer.valueOf(rs.getString(20)).intValue();
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}

	private void getLeaveInfo(int empId) {

		objSaveLeaveList.clear();
		Calendar calendar = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR);
		int month = calendar.get(Calendar.MONTH) + 1;

		String sql = ""
				+ "SELECT t_leaveapplication_id, leave_type,leaving_from,leaving_to,t_leave_Day,purpose,"
				+ "rlvdate, FromHalfDay, ToHalfDay, isapproved, docstatus,Description,RelievingOfficer "
				+ " FROM t_leaveapplication lapp "
				// "WHERE ad_client_id = 1000000 AND employee_id = 800128
				+ " where ad_client_id = " + AD_Client_ID
				+ " and hr_employee_id=" + empId
				+" and lapp.isactive ='Y' "
				/* blocked to show unprocessed salary period's leave  @02oct2023@
				+ " AND extract(year from leaving_from) = " + year
				+ " AND extract(year from leaving_to) = " + year
				//+ " AND extract(month from leaving_from) = " + month
				+ " AND extract(month from leaving_from) >= " + month //for next month
				+ " AND extract(month from leaving_to) >= " + month 
				*/
				/*
				+" and Exists (select 1 from hr_attendance where hr_period_id in "
				+ "(select hr_period_id from hr_period "
				+ "where ad_client_id = '"+ AD_Client_ID + "' "
				+ " and ( (lapp.leaving_from between startdate and enddate) "
				+ " or (lapp.leaving_to between startdate and enddate) ) "
				+ " and (periodno between 1 and 12) "
				+ ")"
				+ " and processed='N' and hr_employee_id='"+ empId + "' ) "
				*/
				 +" and (lapp.leaving_from::date  >= (now()::timestamp- interval '35 days') )"
		    		//+ "	and now() )"
				+ "	order by lapp.leaving_from	"
				+ "		"
				+ "		";
		System.out.println("sql ::: " + sql);
		
		PreparedStatement pstmt = null;
	    ResultSet rs = null; 
	        
		try {
			//PreparedStatement pstmt = DB.prepareStatement(sql, null);
			//ResultSet rs = pstmt.executeQuery();
			pstmt = DB.prepareStatement (sql, null);
	        rs = pstmt.executeQuery(); 
			while (rs.next()) {

				Date datefrom = new Date(rs.getTimestamp(3).getTime());
				Date dateTo = new Date(rs.getTimestamp(4).getTime());
				DateFormat format = new SimpleDateFormat("yyyy-MM-dd");
				String dFrom = format.format(datefrom);
				String dTo = format.format(dateTo);
				String rleave = " ";
				if (rs.getTimestamp(7) != null) {
					rleave = format.format(rs.getTimestamp(7).getTime());
				}

				Vector<Object> objItem = new Vector<Object>();
				objItem.add(rs.getInt(2));
				objItem.add(dFrom);
				objItem.add(rs.getInt(8));
				objItem.add(dTo);
				objItem.add(rs.getInt(9));
				objItem.add(rs.getString(5));
				if (rs.getString(6) != null) {
					objItem.add(rs.getString(6));
				} else {
					objItem.add(" ");
				}
				objItem.add(rleave);
				objItem.add(rs.getInt(1)); // leave application id
				if (rs.getString(10).contains("Y")
						&& rs.getString(11).contains("CO")) {
					objItem.add("Approved");
					objItem.add(" ");
					//==============get Approver
					
					getApprover(rs.getInt(1));
					objItem.add(approver); //11
					String desg = getdesignation(approver_Bpartner_ID);
					objItem.add(desg);  //12
					objItem.add(m_Super_HR_Employee_ID);
					//=================
					
					
				} else if (rs.getString(10).contains("N")
						&& rs.getString(11).contains("IP")) {
					objItem.add("Pending");
					objItem.add(" ");
					
					//====================get Approver
					MLeaveApplication application = new MLeaveApplication(Env.getCtx(), rs.getInt(1), null);
					MUser usr = new MUser (Env.getCtx(),application.getSupervisor_ID(),null );
					MBPartner partner = new MBPartner (Env.getCtx(),usr.getC_BPartner_ID(),null );
					objItem.add(partner.getName()); //11
					String desg = getdesignation(usr.getC_BPartner_ID());
					int employee_ID =getEmployeeID(partner.getC_BPartner_ID());
					objItem.add(desg);  //12
					objItem.add(employee_ID);//13
					//====================
				} 
				else {
					objItem.add("Rejected");
					objItem.add(rs.getString(12));
					//====================get Approver
					MLeaveApplication application = new MLeaveApplication(Env.getCtx(), rs.getInt(1), null);
					MUser usr = new MUser (Env.getCtx(),application.getSupervisor_ID(),null );
					MBPartner partner = new MBPartner (Env.getCtx(),usr.getC_BPartner_ID(),null );
					objItem.add(partner.getName()); //11
					String desg = getdesignation(usr.getC_BPartner_ID());
					int employee_ID =getEmployeeID(partner.getC_BPartner_ID());
					objItem.add(desg);  //12
					objItem.add(employee_ID);//13
					//===============================
				}

				/*    30oct2023 */
				objItem.add(""); // 14  
				objItem.add(rs.getString(13)); // 15  
				//end
				
				objSaveLeaveList.add(objItem);

				// leaveApplicationID = rs.getInt(1);
				/*
				 * leaveNatureField.setSelectedIndex(Integer.parseInt(rs
				 * .getString(2))); LPFField.setValue(rs.getTimestamp(3));
				 * LPTField.setValue(rs.getTimestamp(4));
				 * totalField.setValue(rs.getString(5));
				 * purposeField.setValue(rs.getString(6));
				 */
				// ContactAddressField.setValue(rs.getString(7));
				// duringLeaveField.setValue(rs.getString(8));
				// phoneField.setValue(rs.getString(9));
				// dojField.setValue(rs.getTimestamp(10));
				// relievingField.setValue(rs.getString(11));
				// hr_employee_id =rs.getInt(19); m_C_BPartner_ID =
				// rs.getInt(12);

			}
			
			/*
			 * getEmpInfo(m_C_BPartner_ID); empField.setValue(m_C_BPartner_ID);
			 * tempFromDate = (Timestamp) LPFField.getValue(); tempToDate =
			 * (Timestamp) LPTField.getValue(); listLeaveNature =
			 * leaveNatureField.getSelectedItem();
			 */
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
            
            RearrangeList();
			CheckRequested();
        } 
	}

	private int getEmployeeID(int C_BPartner_ID) {
		int employee_ID = 0;
		String sql ="Select hr_employee_ID " + 
				"				from 	hr_employee emp  " + 
				  " where emp.C_BPartner_ID= "+C_BPartner_ID; 
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				employee_ID =rs.getInt(1);
			}
			rs.close();
			pstmt.close();
			

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			
		}
		return employee_ID;
	}

	private void getApprover(int record_ID) {
		
		approver="";
		approver_Bpartner_ID=0;
		
		String sql = "" + 
				"(Select     record_id" + 
				"    ,max(case when sl=1 then Approver end)  as approver1" + 
				"    ,max(case when sl=2 then Approver end) as approver2," + 
				"    max(case when sl=3 then Approver end) as approver3" + 
				"    ,max(case when sl=4 then Approver end) as approver4" + 
				"    ,max(case when sl=1 then approverBP_ID end)  as approverBP_ID_1" + 
				"    ,max(case when sl=2 then approverBP_ID end) as approverBP_ID_2" + 
				"    ,max(case when sl=3 then approverBP_ID end) as approverBP_ID_3" + 
				"    ,max(case when sl=4 then approverBP_ID end) as approverBP_ID_4" + 
				"    ,max(case when sl=1 then Approvetime end) as approvetime1" + 
				"    ,max(case when sl=2 then Approvetime end) as approvetime2" + 
				"    ,max(case when sl=3 then Approvetime end) as approvetime3" + 
				"    ,max(case when sl=4 then Approvetime end) as approvetime4" + 
				"    " + 
				"From" + 
				" (" + 
				"    Select  record_id,ROW_NUMBER() over(partition by record_id order by record_id,sll ) sl,sendTime" + 
				"    , approver_ID,main.status,approveTime,bp.C_BPartner_ID as approverBP_ID" + 
				"    ,case when approveTime is null then (case when bp.C_BPartner_ID is null then usr.name else bp.name end)" + 
				"    else (case when bp.C_BPartner_ID is null then usr.name else bp.name end)end  as Approver,remarks,bp.logo_ID  " + 
				" From " + 
				"(" + 
				"Select  record_id,sll,sendTime" + 
				"    ,case when approver1 is not null and (newvalue is null or newvalue in ('Y','N') ) then approver1 else approver end as approver_ID" + 
				"    ,case when wfstate='CA' then 'Rejected'" + 
				"          when wfstate='OS' and newvalue is null then 'Waiting For Approval'" + 
				"          when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved'" + 
				"            when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved'" + 
				"     end as status" + 
				"    ,case when wfstate='CA' then approveTime" + 
				"          when wfstate='OS' and newvalue is null then null" + 
				"          when wfstate='OS' and newvalue is not null and newvalue != 'N' then approveTime" + 
				"          when wfstate='CC' and newvalue is not null and newvalue != 'N' then approveTime" + 
				"           end as approveTime" + 
				"    ,remarks" + 
				" From " + 
				"(" + 
				"Select  record_id,eva.ad_wf_eventAudit_id,ROW_NUMBER() over(partition by record_id order by record_id,eva.ad_wf_eventAudit_id ) sll,eva.created as sendTime,eva.updated as approveTime" + 
				"    ,eva.AD_User_ID as Approver  " + 
				"    ,eva.wfstate,eva.newvalue" + 
				"    ,(Select  a.AD_User_ID as Approver" + 
				"    from     ad_wf_activity a" + 
				"        join ad_table tbb on (tbb.ad_table_ID = a.ad_table_ID)" + 
				"        Join AD_WF_Node wnn on (wnn.AD_WF_Node_ID = a.AD_WF_Node_ID)" + 
				"    where  tbb.tablename='T_LeaveApplication' and wnn.action='C' and a.record_id=eva.record_id  " + 
				"and DATE_TRUNC('second', a.updated::timestamp) = DATE_TRUNC('second', eva.updated::timestamp)" + 
				"  ) as approver1" + 
				"    ,eva.textmsg as remarks" + 
				"" + 
				"    from    ad_wf_eventAudit eva" + 
				"        join ad_user usr on (usr.AD_User_ID = eva.AD_User_ID)" + 
				"        join ad_table tb on (tb.ad_table_ID = eva.ad_table_ID)" + 
				"        Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)" + 
				"        left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)" + 
				"    left join HR_Employee emp on (emp.C_BPartner_ID = bp.C_BPartner_ID)" + 
				"" + 
				"    where   tablename='T_LeaveApplication' and wn.action='C' and record_ID= " +record_ID+ 
				"" + 
				"    order by record_id,eva.ad_wf_eventAudit_id" + 
				"    )pp" + 
				"    where (case when wfstate='CA' then 'Rejected'" + 
				"          when wfstate='OS' and newvalue is null then 'Waiting For Approval'" + 
				"          when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved'" + 
				"            when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved'" + 
				"     end) = 'Approved'" + 
				"    )main" + 
				"     join ad_user usr on (usr.AD_User_ID = main.Approver_ID)" + 
				"     left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)" + 
				"" + 
				")a " + 
				" group by record_id)" ;
				
				
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt1 = DB.prepareStatement(sql, null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {
				
				
				if(rs1.getInt(9)>0) {
					approver=rs1.getString(5);
					approver_Bpartner_ID=rs1.getInt(9);
				}
				else if(rs1.getInt(8)>0) {
					approver=rs1.getString(4);
					approver_Bpartner_ID=rs1.getInt(8);
				}
				else if(rs1.getInt(7)>0) {
					approver=rs1.getString(3);
					approver_Bpartner_ID=rs1.getInt(7);
				}else if(rs1.getInt(6)>0) {
					approver=rs1.getString(2);
					approver_Bpartner_ID=rs1.getInt(6);
				}
							
			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			
		}
	}

	// to get data from database
	private boolean getDBLeaveDates(int empId, Timestamp dateFrom,
			Timestamp dateTo) {

		// Calendar curDate = Calendar.getInstance();
		// Calendar calendar = Calendar.getInstance();
		// calendar.add(Calendar.DATE, -30);
		//
		// String sql =
		// "select servicedate as datefrom, servicedate+(round(leavetaken::numeric-1)) as dateto"
		// +
		// "  from hr_history where type = 'V' and hr_employee_id = '"+empId+"' and ad_client_id = '"+AD_Client_ID+"'"
		// + " and servicedate between '"+curDate+"' and '"+calendar+"'";

		// knock at db to check dates are valid for leave
		Calendar calendar = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR); // 2018;
		// Calendar calYear = Calendar.getInstance();
		/*
		 * String sql1 = "select leavetaken from hr_history" +
		 * " where type = 'V' AND extract(year from servicedate) = '"+year+"'" +
		 * " AND servicedate between '"+dateFrom+"' AND '"+dateTo+"'" +
		 * " AND servicedate+(round(leavetaken::numeric-1)) between '"
		 * +dateFrom+"' AND '"+dateTo+"'" +
		 * " OR servicedate+(round(leavetaken::numeric-1)) = '"+dateFrom+"'" +
		 * " OR servicedate+(round(leavetaken::numeric-1)) = '"+dateTo+"'" +
		 * " OR servicedate = '"+dateFrom+"'" + " OR servicedate = '"+dateTo+"'"
		 * +
		 * " AND hr_employee_id = '"+empId+"' AND ad_client_id = '"+AD_Client_ID
		 * +"'";
		 
		String sql1 = "select * from hr_history where type = 'V' AND extract(year from servicedate) = '"
				+ year
				+ "'"
				+ " AND hr_employee_id = '"
				+ empId
				+ "' AND ad_client_id = '"
				+ AD_Client_ID
				+ "'"
				+ " AND ('"
				+ dateFrom
				+ "'::date between servicedate and servicedate+(round(leavetaken::numeric))"
				+ " OR '"
				+ dateTo
				+ "'::date between servicedate and servicedate+(round(leavetaken::numeric)))"
				+ " union"
				+ " select * from hr_history where type = 'V' AND extract(year from servicedate) = '"
				+ year
				+ "'"
				+ " AND hr_employee_id = '"
				+ empId
				+ "' AND ad_client_id = '"
				+ AD_Client_ID
				+ "' AND "
				+ "(servicedate between '"
				+ dateFrom
				+ "'::date and '"
				+ dateTo
				+ "'::date "
				+ "OR  servicedate+(round(leavetaken::numeric)) between '"
				+ dateFrom + "'::date and '" + dateTo + "'::date)";
		 	*/
		String sql = "select * from hr_history where type = 'V' AND extract(year from servicedate) = "
				+ year
				+ " AND hr_employee_id = "
				+ empId
				+ " AND ad_client_id = "
				+ AD_Client_ID
				+ ""
				+ " AND ("
				+ " case when /*date1*/'"
				+ dateFrom
				+ "'::date = /*date2*/'"
				+ dateTo
				+ "'::date AND round(leavetaken::numeric) = 1 then"
				+ " (servicedate = '"
				+ dateFrom
				+ "'::date)"
				+ " when /*date1*/'"
				+ dateFrom
				+ "'::date = /*date2*/'"
				+ dateTo
				+ "'::date AND round(leavetaken::numeric) > 1 then"
				+ " (/*date1*/'"
				+ dateFrom
				//+ "'::date between servicedate   AND servicedate+(round(leavetaken::numeric)))"
				+ "'::date between servicedate   AND servicedate+(round(leavetaken::numeric))-1)"
				+ " when /*date1*/'"
				+ dateFrom
				+ "'::date != /*date2*/'"
				+ dateTo
				+ "'::date AND round(leavetaken::numeric) = 1 then"
				+ " (servicedate between /*date1*/'"
				+ dateFrom
				+ "'::date AND /*date2*/'"
				+ dateTo
				+ "'::date)"
				+ " else /*date1*/('"
				+ dateFrom
				//+ "'::date between servicedate and servicedate+(round(leavetaken::numeric)) "
				+ "'::date between servicedate and servicedate+(round(leavetaken::numeric)-1) "
				+ " AND /*date2*/'"
				+ dateTo
			//	+ "'::date between servicedate and servicedate+(round(leavetaken::numeric)))"
				+ "'::date between servicedate and servicedate+(round(leavetaken::numeric)-1))"
				+ " end" + ")";
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				return false;
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return false;
		}

		return true;
	}

	private void DayesCalculation() {
		try {
			if (LPFField.getValue() != null && LPTField.getValue() != null) {
				// Vector productLine = (Vector)objLeaveList.get(index);
				// Timestamp fromDate = (Timestamp) LPFField.getValue();
				// Timestamp toDate = (Timestamp) LPTField.getValue();
				// Timestamp timestampFrom = fromDate;
				// Timestamp timestampTo = toDate;
				if (tempFromDate == null) {
					tempFromDate = (Timestamp) LPFField.getValue();
				}
				if (tempToDate == null) {
					tempToDate = (Timestamp) LPTField.getValue();
				}

				Calendar calendarFrom = Calendar.getInstance();
				Calendar calendarTo = Calendar.getInstance();
				calendarFrom.setTimeInMillis(tempFromDate.getTime());
				calendarTo.setTimeInMillis(tempToDate.getTime());

				long dayFrom = calendarFrom.getTimeInMillis();
				long dayTo = calendarTo.getTimeInMillis();

				long timeInMil = dayTo - dayFrom;
				long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
						TimeUnit.MILLISECONDS));
				BigDecimal halfDay = new BigDecimal(0.5);

				if (tempFromDate.equals(tempToDate)) {
					if (Integer.parseInt(leaveNatureFromHourField
							.getSelectedItem().getValue().toString()) > 0) {
						leaveNatureToHourField.setSelectedIndex(0);

						leaveNatureToHourField.setVisible(false);
						leaveDay = halfDay;
					} else if (Integer.parseInt(leaveNatureToHourField
							.getSelectedItem().getValue().toString()) > 0) {
						leaveNatureFromHourField.setSelectedIndex(0);
						leaveNatureFromHourField.setVisible(false);
						leaveDay = halfDay;
					} else {

						leaveNatureFromHourField.setVisible(true);
						leaveNatureToHourField.setVisible(true);
						leaveDay = new BigDecimal(1);
					}
				} else {
					leaveNatureFromHourField.setVisible(true);
					leaveNatureFromHourField.setEnabled(true);
					leaveNatureToHourField.setEnabled(true);
					leaveNatureToHourField.setVisible(true);

					leaveDay = BigDecimal.valueOf(totalDayInMil);

					if (Integer.parseInt(leaveNatureFromHourField
							.getSelectedItem().getValue().toString()) > 0) {
						leaveDay = leaveDay.add(halfDay);
					}
					if (Integer.parseInt(leaveNatureToHourField
							.getSelectedItem().getValue().toString()) > 0) {
						leaveDay = leaveDay.add(halfDay);
					}
					if (Integer.parseInt(leaveNatureFromHourField
							.getSelectedItem().getValue().toString()) <= 0
							&& Integer.parseInt(leaveNatureToHourField
									.getSelectedItem().getValue().toString()) <= 0) {
						leaveDay = leaveDay.add(new BigDecimal(1));
					}
					if (Integer.parseInt(leaveNatureFromHourField
							.getSelectedItem().getValue().toString()) > 0
							&& Integer.parseInt(leaveNatureToHourField
									.getSelectedItem().getValue().toString()) > 0) {
						leaveDay = leaveDay.subtract(new BigDecimal(1));
					}
				}

				totalField.setValue(leaveDay + " Days");
				// if(((int)dayFrom)< ((int)dayTo)){
				// FDialog.error(m_WindowNo, this, "Error",
				// " Please Select leave period in correct format. ");
				// return;
				// }
				if (tempFromDate.after(tempToDate)) {
					FDialog.warn(m_WindowNo, form, "Warning",
							" Please Select leave period in correct format. ");
					LPTField.setValue(" ");
					return;
				}
			}
		} catch (Exception e) {
			log.log(Level.SEVERE,
					"Please Select leave period in correct format.", e);
		}
	}

	/******
	 * can not pick date more than 30 dayes private boolean PickDate01(){ if
	 * (LPFField.getValue() != null) { Calendar calendar =
	 * Calendar.getInstance(); calendar.add(Calendar.DATE, -30);
	 * 
	 * if (tempFromDate.before(calendar.getTime())) { FDialog.error(m_WindowNo,
	 * this, "Warning", "Can't pick date more than 30 dayes ");
	 * LPFField.setValue(" "); return false; } } return true; }
	 ******/
	/**** can not pick date if salary processed **/
	private boolean PickDate() {

		if (hr_employee_id > 0 && objSaveLeaveList.size() > 0
				&& objSaveLeaveList != null) {
			for (int j = 0; j < objSaveLeaveList.size(); j++) {

				Vector<?> line = (Vector<?>) objSaveLeaveList.get(j);				
				
				if (line.get(9).toString().contains(" ")
						|| line.get(9).toString().isEmpty() 
						|| (line.get(9).toString().equals("Pending")  && updateIndexList.size()>0)
						) {
				
				

				SimpleDateFormat dateFormat = new SimpleDateFormat(
						"yyyy-MM-dd hh:mm:ss.SSS");
				Date parsedDateFrom = null;
				try {
					parsedDateFrom = dateFormat.parse(line.get(1)
							+ " 00:00:00.0");
				} catch (ParseException e1) {
					e1.printStackTrace();
				}

				Timestamp leaveDate = new Timestamp(parsedDateFrom.getTime());

				String sql = "select * from hr_attendance where hr_period_id in "
						+ "(select hr_period_id from hr_period "
						+ "where ad_client_id = '"
						+ AD_Client_ID
						+ "' and '"
						+ leaveDate
						+ "' between startdate and enddate "
						+ " and (periodno between 1 and 12) "
						+ ")"
						+ " and processed='Y' and hr_employee_id='"
						+ hr_employee_id + "' ";
				System.out.println("sql ::: " + sql);
				try {
					PreparedStatement pstmt = DB.prepareStatement(sql,
							get_TrxName());
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						return true;
					}
					rs.close();
					pstmt.close();

				} catch (SQLException e) {
					log.log(Level.SEVERE, sql.toString(), e);
				}
				
			}

			}
		}
		return false;
	}

	/*
	 * private void LeaveRequest() { if (!leaveDay.equals(0) && listLeaveNature
	 * != null) {
	 * CheckRequested(Integer.parseInt(listLeaveNature.getValue().toString()));
	 * leaveReq =
	 * this.CheckLeaveRequest(Integer.parseInt(listLeaveNature.getValue
	 * ().toString())); } }
	 */
	private boolean ReplacementValidity() {
		try {
			if (LPFField.getValue() != null
					|| repLeaveDateField.getValue() != null) {

				//SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
				SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
				// current date before 2 months
				Calendar currentDateBefore2Months = Calendar.getInstance();
				//currentDateBefore2Months.add(Calendar.MONTH, -2);
				// current date before 4 months @by ayesha @07 jul22
				currentDateBefore2Months.add(Calendar.MONTH, -4);
				currentDateBefore2Months.add(currentDateBefore2Months.DATE, -1);
				Date d = currentDateBefore2Months.getTime();

				if (tempFromDate == null) {
					tempFromDate = (Timestamp) LPFField.getValue();
				}
				if (tempRPLDate == null) {
					tempRPLDate = (Timestamp) repLeaveDateField.getValue();
				}
				if (tempFromDate != null && tempRPLDate != null) {

					String dateFromString = sdf.format(tempFromDate);
					Date dateFrom = sdf.parse(dateFromString);

					Calendar repDate = Calendar.getInstance();
					repDate.setTime(tempRPLDate);
					//repDate.add(Calendar.MONTH, 2);
					repDate.add(Calendar.MONTH, 4); // current date before 4 months @by ayesha @07 jul22
					Date rpdate = repDate.getTime();
					if (dateFrom.after(rpdate)) {
						FDialog.warn(m_WindowNo, form, "Warning",
							//	"Your from date can not take more than 2 months");
								"Your from date can not take more than 4 months");  // current date before 4 months @by ayesha @07 jul22
						LPFField.setValue(" ");
						return false;
					}
				}
				if (tempRPLDate != null) {
					String dateString = sdf.format(tempRPLDate);
					Date date = sdf.parse(dateString);
					if (date.before(d)) {
						FDialog.warn(m_WindowNo, form, "Warning",
							//	"Your replacement leave can not take more than 2 months");
								"Your replacement leave can not take more than 4 months"); // current date before 4 months @by ayesha @07 jul22
						repLeaveDateField.setValue(" ");
						return false;
					}
				}
				//========================
				for (int i = 0; i < objSaveLeaveList.size(); i++) {

					MLeaveApplication ObjLeaveApp =null;
					Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
					if (line.get(9).toString().equals("Approved") || line.get(9).toString().equals("Pending")) {

						ObjLeaveApp = new MLeaveApplication(
								Env.getCtx(), Integer.parseInt(line.get(8)
										.toString()), get_TrxName());


						DateFormat formatter = new SimpleDateFormat(
								"yyyy-MM-dd hh:mm:ss");
						Timestamp rplLeave =null;
						if (line.get(7).toString() != null
								&& !line.get(7).toString().isEmpty()
								&& !line.get(7).toString().contains(" ")) {

							Date rplDate = formatter.parse(line.get(7)
									.toString() + " 00:00:00.0");
							rplLeave = new Timestamp(
									rplDate.getTime());
							
							//if(rplLeave==tempRPLDate) {
							System.out.println("test: "+rplLeave.equals(tempRPLDate));
							if(rplLeave.equals(tempRPLDate)) {
								FDialog.warn(m_WindowNo, form, "Warning",
										"Your replacement leave already taken");
								repLeaveDateField.setValue(" ");
								return false;
							}
							
						}
					}
				}				
				//==========================
				
			}
		} catch (Exception e) {
			return false;
		}

		return true;
	}

	private boolean OrgRepalceLVDuration() {

		// int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = "select * from hr_employee as emp left join ad_org as org on org.ad_org_id = emp.ad_org_id left join ad_orgtype as otype on org.ad_org_id = otype.ad_org_id where ad_orgtype_id in(1000001,1000002,1000003,1000006,1000008,1000011,1000012,1000013,1000014) AND emp.hr_employee_id='"
				+ hr_employee_id + "'";

		// String
		// sql1="select * from ad_orgtype where ad_orgtype_id in(1000001,1000002,1000003,1000006,1000008,1000011,1000012,1000013,1000014)";

		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				return false;
			}
			rs.close();
			pstmt.close();
			return true;

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return false;
		}
	}

	private boolean RPLeave() {
		boolean rplaceDuration = OrgRepalceLVDuration();
		if (rplaceDuration) {
			boolean valid = this.ReplacementValidity();
			return valid;
		} else
			return false;
	}

	@Override
	public void valueChange(ValueChangeEvent evt) {

		String name = evt.getPropertyName();
		// Object value1 = evt.getOldValue();

		Object value = evt.getNewValue();
		Object value2 = empField.getValue();
		
		if(value == null)
			return;

		if (name.equals("C_BPartner_ID")) {

			/*if (value != null) {
				empField.setValue(value);
				m_C_BPartner_ID = ((Integer) value).intValue();
				getEmpInfo(m_C_BPartner_ID);

				if (hr_employee_id > 0) {
					InitEntitlement();
					AddSelectLeaveList();
					boolean avail = CheckAvailed(hr_employee_id);
					if (avail)
						CheckBalance();
					else {
						InitAvailed();
						// this.InitBalance();
						CheckBalance();
						InitRequested();
						CheckBalAvailed();
					}
					ClearItem();
					ClearLeaveListPanel();
					AddLeaveListDetails();
					getLeaveInfo(hr_employee_id);
					Reset();
				}

				// this.getLeaveDates(hr_employee_id);
			} else {
				empField.setValue(value2);
			}
			*/
		}
	/*	if (name.equals("AD_User_ID")) {

			if (value != null) {
				supervisorField.setValue(value);
				supervisor_id = ((Integer) value).intValue();
				// getEmpInfo(m_C_BPartner_ID);
				MUser user = new MUser(Env.getCtx(),supervisor_id,null );
				MBPartner partner = null;
				if(user.getC_BPartner_ID()>0) {
					partner = new MBPartner (Env.getCtx(),user.getC_BPartner_ID(),null );
					String desg= getdesignation(user.getC_BPartner_ID());
					desigField2.setValue(desg);
				}
				
			}else {
				desigField2.setValue(null);
				supervisor_id=0;
			}
		}
		*/
		if(((String)name).equals("HR_Employee_ID"))
		{
			if(value != null)
			{
				int HR_Employee_ID = (Integer) value;
				MHREmployee  emp =new MHREmployee(Env.getCtx(), HR_Employee_ID, null);
				bpartnerSearch.setValue(value);
				//===========getuserofPersonalrole
				if(emp.getC_BPartner_ID()>0) {
					int C_Bpartner_ID =emp.getC_BPartner_ID();
					m_Super_HR_Employee_ID=HR_Employee_ID;
					m_Super_C_BPartner_ID=C_Bpartner_ID;
					supervisor_id = getPersonalUserID(C_Bpartner_ID);
					//MBPartner partner = new MBPartner (Env.getCtx(),C_Bpartner_ID,null );
					String desg= getdesignation(C_Bpartner_ID);
					desigField2.setValue(desg);
					
					
					//=============update pending list
					if (objSaveLeaveList.size() > 0) {
					ClearLeaveListPanel();
					del_selectionList.clear();
					edit_selectionList.clear();
					edt_selectionList.clear(); 
					MBPartner partner = new MBPartner (Env.getCtx(),m_Super_C_BPartner_ID,null );
					for (int i = 0; i < objSaveLeaveList.size(); i++) {
						Vector leaveLists = (Vector) objSaveLeaveList.get(i);
						
						if(leaveLists.get(9).toString().equals(" ")) {
							leaveLists.set(11, partner.getName() );
							leaveLists.set(12, desg );
							leaveLists.set(13, HR_Employee_ID );
							objSaveLeaveList.set(i, leaveLists);
						}
						
						
						if(updateIndexList.contains(i) && leaveLists.get(9).toString().equals("Pending")) {
							
							
							//==============================
							leaveLists.set(11, partner.getName() );
							leaveLists.set(12, desg );
							leaveLists.set(13, HR_Employee_ID );
							leaveLists.add(supervisor_id); //16 
							objSaveLeaveList.set(i, leaveLists);
						}
					}					
										
					
						AddLeaveListDetails();
						RearrangeList();
						CheckRequested();
						Reset();
					}
					//===================================
					
					
				}
				
			
			}else {
				desigField2.setValue(null);
				supervisor_id=0;
				
				m_Super_HR_Employee_ID=0;
				m_Super_C_BPartner_ID=0;
				
			}					
		}
		if (name.equals("dateFrom")) {
			boolean replacement = true;
			boolean replaceLV = true;
			tempFromDate = (Timestamp) LPFField.getValue();
			tempToDate = (Timestamp) LPTField.getValue();
			tempRPLDate = (Timestamp) repLeaveDateField.getValue();
			listLeaveNature = leaveNatureField.getSelectedItem();
			
			//if(!gender.contains("M")) {
				if (Integer.parseInt(listLeaveNature.getValue().toString()) == 10) {
					if (tempRPLDate == null) {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Please fill Replacement leave date first");
						replacement = false;
						LPFField.setValue("");
						return;
					} else {
						tempFromDate = (Timestamp) LPFField.getValue();
						if (tempFromDate.before(tempRPLDate)
								|| tempFromDate.equals(tempRPLDate)) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Can not pick date before replacement leave date");
							LPFField.setValue("");
							return;
						}
						replaceLV = RPLeave();
	
					}
				}
		/*	}else {
				if (Integer.parseInt(listLeaveNature.getValue().toString()) == 6) {
					if (tempRPLDate == null) {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Please fill Replacement leave date first");
						replacement = false;
						LPFField.setValue("");
						return;
					} else {
						tempFromDate = (Timestamp) LPFField.getValue();
						if (tempFromDate.before(tempRPLDate)
								|| tempFromDate.equals(tempRPLDate)) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Can not pick date before replacement leave date");
							LPFField.setValue("");
							return;
						}
						replaceLV = RPLeave();
	
					}
				}
			}
		*/
			if (replacement) {
				if (replaceLV) {
					if (updateIndex < 0) {
						// boolean datePick = this.PickDate();
						// if (datePick) {
						boolean checked = CheckLeaveDate((Timestamp) LPFField.getValue());
						if (checked) {
							tempFromDate = (Timestamp) LPFField.getValue();
							LPFField.setValue(tempFromDate);
							this.DayesCalculation();
						} else {
							LPFField.setValue(" ");
						}
						// }
					} else if (updateIndex > -1) {
						if (tempToDate != null && tempFromDate != null) {
							boolean checked = CheckLeaveDateUpdate(
									(Timestamp) LPTField.getValue(),
									(Timestamp) LPFField.getValue(),
									updateIndex);

							if (checked) {
								tempToDate = (Timestamp) LPTField.getValue();
								// LPTField.setValue(tempToDate);

							} else {
								LPTField.setValue(" ");
							}
						}

						DayesCalculation();
					} else {

						tempFromDate = (Timestamp) LPFField.getValue();
						LPFField.setValue(tempFromDate);
						// this.LeaveRequest();
					}
				}
			}

			// this.LeaveRequest();
			
			//===========================by ayesha
			int leaveType = 0;
			listLeaveNature = leaveNatureField.getSelectedItem();
			if (listLeaveNature != null) {
				leaveType = Integer.parseInt(listLeaveNature.getValue().toString());
			}
			String leaveTypeS = getLeaveTypeAsString(leaveType);
			if (leaveTypeS == "Medical Leave") {
				if (leaveDay.compareTo(new BigDecimal(2)) > 0 ) {
					bFile.setEnabled(true);
				}else {
					bFile.setEnabled(false);
				}
			}else {
				bFile.setEnabled(false);
			}
			//=============================end
			
		} else if (name.equals("dateTo")) {
			if (LPFField.getValue() == null || LPFField.getValue() == null) {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Please fill period from date first");
				LPTField.setValue("");
				return;
			} else {
				if (updateIndex > -1) {

					if (tempToDate != null && tempFromDate != null) {
						boolean checked = CheckLeaveDateUpdate(
								(Timestamp) LPTField.getValue(),
								(Timestamp) LPFField.getValue(), updateIndex);

						if (checked) {
							tempToDate = (Timestamp) LPTField.getValue();
							LPTField.setValue(tempToDate);

						} else {
							LPTField.setValue(" ");
						}
					}
				} else {

					tempToDate = (Timestamp) LPTField.getValue();
					LPTField.setValue(tempToDate);
					// this.LeaveRequest();
					
					
				}

				this.DayesCalculation();
				
				//===========================by ayesha
				int leaveType = 0;
				listLeaveNature = leaveNatureField.getSelectedItem();
				if (listLeaveNature != null) {
					leaveType = Integer.parseInt(listLeaveNature.getValue().toString());
				}
				String leaveTypeS = getLeaveTypeAsString(leaveType);
				if (leaveTypeS == "Medical Leave") {
					if (leaveDay.compareTo(new BigDecimal(2)) > 0 ) {
						bFile.setEnabled(true);
					}else {
						bFile.setEnabled(false);
					}
				}else {
					bFile.setEnabled(false);
				}
				//=============================end
			}
		} else if (name.equals("RPLeave")) {

			tempRPLDate = (Timestamp) repLeaveDateField.getValue();
			RPLeave();

		}

	}

	private int  deletePrev(int leaveApplicationID) {
		String sql = "DELETE FROM "+MLeaveApplication.Table_Name+" WHERE T_LeaveApplication_ID  = "+leaveApplicationID;
		int no = DB.executeUpdateEx(sql,get_TrxName());
		return no;
	}

	private int getPersonalUserID(int C_Bpartner_ID) {
		
		int  User_ID =0;
		String sql ="select usr.AD_User_ID from AD_User usr " + 
				"		join AD_User_Roles rusr on(usr.AD_User_ID = rusr.AD_User_ID) " + 
				"		join AD_Role role on(role.AD_Role_ID = rusr.AD_Role_ID) " + 
				"		where usr.C_Bpartner_ID = " + C_Bpartner_ID+
				"		and role.name like 'Payroll Personal Information%' "
				+ " and usr.isActive='Y'  and rusr.isActive ='Y' and role.isActive ='Y' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				User_ID =rs.getInt(1);
			}
			rs.close();
			pstmt.close();
			

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			
		}
		return User_ID;
	}

	private String getdesignation(int C_BPartner_ID) {
		
		String desg ="";
		String sql ="Select Distinct job.name as desig,  dept.name as dept , job.jobcant"
				+ ", l.value " + 
				"				from 	hr_employee emp  " + 
				"				 join hr_job as job on (emp.hr_job_id = job.hr_job_id) " + 
				" 				 join hr_list l on(l.hr_list_ID = job.hr_list_ID) "+
				"				 join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) " + 
				"				 where emp.ad_client_id =  " + AD_Client_ID+
				"				 and emp.C_BPartner_ID= "+C_BPartner_ID; 
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				desg = rs.getString(1)+"-"+rs.getString(2);
				jobcant_super =rs.getInt(3);
				jobgroup_supervisor= Integer.valueOf(rs.getString(4)).intValue();
			}
			rs.close();
			pstmt.close();
			

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			
		}
		return desg;
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		Object orgFieldValue = orgField.getValue();

		// if (source == LPFField || source == LPTField)
		// {
		// this.DayesCalculation();
		// this.LeaveRequest();
		// }leaveFromHour

		if (source == leaveNatureField) {
			listLeaveNature = leaveNatureField.getSelectedItem();

			//if(!gender.contains("M")) {
			if (Integer.parseInt(listLeaveNature.getValue().toString()) == 10) {
				repLeaveDateField.setVisible(true);
				repLeaveDateLabel.setVisible(true);
			} else {
				repLeaveDateField.setVisible(false);
				repLeaveDateLabel.setVisible(false);
				tempRPLDate = null;
			}
			/*}else {
				if (Integer.parseInt(listLeaveNature.getValue().toString()) == 6) {
					repLeaveDateField.setVisible(true);
					repLeaveDateLabel.setVisible(true);
				} else {
					repLeaveDateField.setVisible(false);
					repLeaveDateLabel.setVisible(false);
					tempRPLDate = null;
				}
			}
			*/
			// this.LeaveRequest();
			
			//===========================by ayesha
			int leaveType = 0;
			listLeaveNature = leaveNatureField.getSelectedItem();
			if (listLeaveNature != null) {
				leaveType = Integer.parseInt(listLeaveNature.getValue().toString());
			}
			String leaveTypeS = getLeaveTypeAsString(leaveType);
			if (leaveTypeS == "Medical Leave") {
				if (leaveDay.compareTo(new BigDecimal(2)) > 0 ) {
					bFile.setEnabled(true);
				}else {
					bFile.setEnabled(false);
				}
			}else {
				bFile.setEnabled(false);
			}
			//=============================end
			
		} else if (source == leaveNatureFromHourField) {
			if (LPFField.getValue() != null) {
				leaveFromHour = leaveNatureFromHourField.getSelectedItem();
				DayesCalculation();
			} else {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Please select date from first");
				leaveNatureFromHourField.setSelectedIndex(0);
				return;
			}

			//===========================by ayesha
			int leaveType = 0;
			listLeaveNature = leaveNatureField.getSelectedItem();
			if (listLeaveNature != null) {
				leaveType = Integer.parseInt(listLeaveNature.getValue().toString());
			}
			String leaveTypeS = getLeaveTypeAsString(leaveType);
			if (leaveTypeS == "Medical Leave") {
				if (leaveDay.compareTo(new BigDecimal(2)) > 0 ) {
					bFile.setEnabled(true);
				}else {
					bFile.setEnabled(false);
				}
			}else {
				bFile.setEnabled(false);
			}
			//=============================end

		} else if (source == leaveNatureToHourField) {
			if (LPTField.getValue() != null) {
				leaveToHour = leaveNatureToHourField.getSelectedItem();
				DayesCalculation();
			} else {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Please select date to first");
				leaveNatureToHourField.setSelectedIndex(0);
				return;
			}

			//===========================by ayesha
			int leaveType = 0;
			listLeaveNature = leaveNatureField.getSelectedItem();
			if (listLeaveNature != null) {
				leaveType = Integer.parseInt(listLeaveNature.getValue().toString());
			}
			String leaveTypeS = getLeaveTypeAsString(leaveType);
			if (leaveTypeS == "Medical Leave") {
				if (leaveDay.compareTo(new BigDecimal(2)) > 0 ) {
					bFile.setEnabled(true);
				}else {
					bFile.setEnabled(false);
				}
			}else {
				bFile.setEnabled(false);
			}
			//=============================end

		} 
		
		//==============by ayesha
		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
		}
		//end
		
		else if (source == addNew) {
			AddLeaveItemList();
			// this.AddLeaveListDetails(++count);
		} else if (source == reset) {
			Reset();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (objSaveLeaveList.size() > 0) {
				
				/*if(isEntered == false){
					isEntered = true;
					move_isCheck();
				}*/
				move_isCheck();
			} else {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Please add list firs");
				return;
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

		else if (source instanceof Button) {
			if (del_selectionList.size() > 0) {
				cmd_selection(source, "Del");
			}
			if (edit_selectionList.size() > 0) {
				cmd_selection(source, "Edit");
			}
			if(edt_selectionList.size()>0) {
				cmd_selection(source, "EditSuper");
			}
		}
		
		

	}

	private boolean IsProberation() {
		// check probation period as Start Month + 5 months = 6 months
		String sql1 = "SELECT startdate, startdate - INTERVAL '6 months' as endProbation from hr_employee where hr_employee_id = '"
				+ hr_employee_id + "'";
		String sql = "SELECT * from hr_employee where current_date between  startdate AND startdate + INTERVAL '6 months' AND hr_employee_id = '"
				+ hr_employee_id + "'";
		System.out.println("sql ::: " + sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				isProbation = true;
				return true;
			}
			rs.close();
			pstmt.close();
			isProbation = false;
			return false;

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return true;
		}

	}

	private boolean IsAllowAnnualLV() {

		String sql = "SELECT name from hr_employee where current_date between startdate AND (startdate+364) AND hr_employee_id = '"
				+ hr_employee_id + "'";
		// String sql1 =
		// "SELECT name, startdate, startdate+356  from hr_employee where current_date between startdate AND startdate + INTERVAL '1 year' AND hr_employee_id = '"+hr_employee_id+"'";
		System.out.println("sql ::: " + sql);

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				allowAnnulLV = false;
				return false;
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return true;
		}
		return true;
	}

	private int AllowMedicalLV() {
		int countLV = 14;
		try {

			Calendar calendar = Calendar.getInstance();
			int currentYear = calendar.get(Calendar.YEAR);
			int startYear = startDate.getYear();
			int startMonth = startDate.getMonth();
			int perYear = 0;

			//SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
			String dateString = sdf.format(startDate);
			Date sDate = sdf.parse(dateString);

			// current date before 6 months
			Calendar currentDateAfter6Months = Calendar.getInstance();
			currentDateAfter6Months.add(Calendar.MONTH, 6);
			if (sDate.after(currentDateAfter6Months.getTime())) {
				perYear = currentDateAfter6Months.getTime().getYear();
			}

			if (isActive.contains("Y")) {
				if (isProbation) {
					//countLV = 0;
					countLV = 7;
				} else if (startYear != perYear) {
					return countLV;
				} else if (currentYear == perYear) {
					countLV = (countLV * startMonth) / 12;
				} else {
					return countLV;
				}

			} else {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Employee is not Active");
			}
		} catch (Exception e) {
		}
		return countLV;
	}

	@SuppressWarnings("deprecation")
	private BigDecimal AllowCasualLV() {
		BigDecimal countLV = new BigDecimal(10);
		Calendar calendar = Calendar.getInstance();
		int month = calendar.get(Calendar.MONTH) + 1;
		BigDecimal presentmonth= new BigDecimal(month);
		BigDecimal number12= new BigDecimal(12);
		BigDecimal number6= new BigDecimal(6);
		try {

			if (isActive.contains("Y")) {
				if (isProbation) {
					//countLV = new BigDecimal(4);
					countLV = new BigDecimal(5);
					//countLV = (countLV.divide(number6,0,BigDecimal.ROUND_HALF_EVEN)).multiply(presentmonth);
					/*
					countLV = (countLV.divide(number6,3,BigDecimal.ROUND_FLOOR));
					countLV=countLV.multiply(presentmonth).setScale(0, RoundingMode.CEILING);
					if (countLV.compareTo(new BigDecimal(4)) > 0) {
						countLV=new BigDecimal(4);				
					}
					*/
					if (countLV.compareTo(new BigDecimal(5)) > 0) {
						countLV=new BigDecimal(5);				
					}

				} else {

					//SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
					String dateString = sdf.format(startDate);
					Date sDate = sdf.parse(dateString);

					// Date current = new Date();
					// System.out.println(current);
					// Calendar cal = Calendar.getInstance();
					// cal.setTime(current);
					// cal.set(Calendar.MONTH, (cal.get(Calendar.MONTH)+6));
					// current = cal.getTime();

					Calendar currentDate = Calendar.getInstance();
					Calendar currentDateAfter6Months = Calendar.getInstance();
					currentDateAfter6Months.setTime(sDate);
					currentDateAfter6Months.add(Calendar.MONTH, 6);
					Date permanent = currentDateAfter6Months.getTime();

					if (permanent.getYear() == currentDate.getTime().getYear()) {

						BigDecimal monthLeft = new BigDecimal(
								12 - permanent.getMonth());

						if (sDate.after(currentDateAfter6Months.getTime())) {
						}
						BigDecimal rs = (countLV.multiply(monthLeft))
								.divide(new BigDecimal(12));
						BigDecimal dueLeave = new BigDecimal(4)
								.subtract(aldyCasualLeaved);
						countLV = rs.add(dueLeave);
						if (countLV.compareTo(new BigDecimal(10)) < 0) {
						//	countLV = (countLV.divide(number12,0,BigDecimal.ROUND_HALF_EVEN)).multiply(presentmonth);
							//countLV = (countLV.divide(number12,3,BigDecimal.ROUND_FLOOR));
							//countLV=countLV.multiply(presentmonth).setScale(0, RoundingMode.CEILING);
							return countLV;
						} else {
							countLV = new BigDecimal(10);
							//countLV = (countLV.divide(number12,0,BigDecimal.ROUND_HALF_EVEN)).multiply(presentmonth);
							//countLV = (countLV.divide(number12,3,BigDecimal.ROUND_FLOOR));
							//countLV=countLV.multiply(presentmonth).setScale(0, RoundingMode.CEILING);

						}
					} else {
						//countLV = (countLV.divide(number12,0,BigDecimal.ROUND_HALF_EVEN)).multiply(presentmonth);
						//countLV = (countLV.divide(number12,3,BigDecimal.ROUND_FLOOR));
						//countLV=countLV.multiply(presentmonth).setScale(0, RoundingMode.CEILING);
						return countLV;
					}
				}

			} else {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Employee is not Active");
			}
		} catch (Exception e) {
		}
		return countLV;
	}

	private BigDecimal AnnualLV() {

		BigDecimal countAnnual = new BigDecimal(0);
		try {

			BigDecimal number15 = new BigDecimal(15);
			BigDecimal number365 = new BigDecimal(365);
			BigDecimal number18 = new BigDecimal(18);
			Calendar currentDate = Calendar.getInstance();
			boolean encashment = IsEncashment();

			Calendar firstDayOfYear = Calendar.getInstance();
			firstDayOfYear.set(Calendar.DAY_OF_MONTH, 1);
			firstDayOfYear.set(Calendar.MONTH, 0);

			Calendar permanentDate = Calendar.getInstance();
			permanentDate.setTime(startDate);
			permanentDate.add(Calendar.MONTH, 12);

			long pDate = permanentDate.getTimeInMillis();
			long fdoy = firstDayOfYear.getTimeInMillis();
			long cdoy = currentDate.getTimeInMillis();

			if (empGrp.contains("MT")) {
				//if (encashment) //block by ayesha as al data exists in AL history table @13jan2026@
				{

					// Calendar firstDayOfYear = Calendar.getInstance();
					// firstDayOfYear.set(Calendar.DAY_OF_MONTH, 1);
					// firstDayOfYear.set(Calendar.MONTH, 0);
					//
					//
					// long fdoy = firstDayOfYear.getTimeInMillis();
					// long cdoy = currentDate.getTimeInMillis();

					long timeInMil = cdoy - fdoy;
					long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
							TimeUnit.MILLISECONDS)) + 1;

					countAnnual = ((number15.divide(number365, 3,
							RoundingMode.HALF_UP)).multiply(new BigDecimal(
							totalDayInMil)));
				}
				/*
				else {
					// Calendar permanentDate = Calendar.getInstance();
					// permanentDate.setTime(startDate);
					// permanentDate.add(Calendar.MONTH, 12);
					//
					// long pDate = permanentDate.getTimeInMillis();

					long timeInMil = cdoy - pDate;
					long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
							TimeUnit.MILLISECONDS)) + 1;

					// 15+((15/365)*timeInMil)
					countAnnual = number15.add((number15.divide(number365, 3,
							RoundingMode.HALF_UP)).multiply(new BigDecimal(
							totalDayInMil)));

				}
				*/
			} else {
				BigDecimal totalNumPresent = new BigDecimal(0);
				if (encashment) {
					totalNumPresent = this.TotalPresentDays("encashment");
					// long cdoy = currentDate.getTimeInMillis();

					// long timeInMil = cdoy- fdoy;
					// long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
					// TimeUnit.MILLISECONDS))+1;

				} else {

					// long cdoy = currentDate.getTimeInMillis();
					totalNumPresent = this.TotalPresentDays("no encashment");
					// long timeInMil = pDate - cdoy;
					// long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil,
					// TimeUnit.MILLISECONDS))+1;

					// 15+((15/365)*timeInMil)
					// countAnnual =
					// number15.add((number15.divide(number365)).multiply(new
					// BigDecimal(totalDayInMil)));

				}

				countAnnual = totalNumPresent.divide(number18, 3,
						RoundingMode.HALF_UP);

			}
		} catch (Exception e) {
		}

		return countAnnual.setScale(1, BigDecimal.ROUND_HALF_UP);
	}

	private BigDecimal TotalPresentDays(String type) {
		BigDecimal count = new BigDecimal(0);
		Calendar calendar = Calendar.getInstance();
		Calendar calendarEmp = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR);
		String currentYear = String.valueOf(year);
		String curYear = currentYear.substring(currentYear.length() - 2);
		calendarEmp.setTime(startDate);
		int empStartYear = calendarEmp.get(Calendar.YEAR);
		String startYear = String.valueOf(empStartYear);
		String staYear = startYear.substring(startYear.length() - 2);

		String sql = "";
		if (type == "encashment") {
			sql = "select SUM(present) from hr_attendance as att"
					+ " join hr_period as per on per.hr_period_id=att.hr_period_id"
					+ " where hr_employee_id='" + hr_employee_id + "'"
					+ " AND (name like '%" + currentYear + "' OR name like '%"
					+ curYear + "')" + " AND (name not like '%Eid%'"
					+ " AND name not like 'Annual Leave%')";
		} else {
			sql = "select SUM(present) from hr_attendance as att"
					+ " join hr_period as per on per.hr_period_id=att.hr_period_id"
					+ " where hr_employee_id='" + hr_employee_id + "'"
					+ " AND ((name like '%" + currentYear + "' OR name like '%"
					+ curYear + "') OR (name like '%" + startYear
					+ "' OR name like '%" + staYear + "'))"
					+ " AND (name not like '%Eid%'"
					+ " AND name not like 'Annual Leave%')";
		}

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				count = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return count;

	}

	private boolean IsEncashment() {

		String sql = "select 1 from hr_process as pro join hr_movement as mov on mov.hr_process_id = pro.hr_process_id where mov.c_bpartner_id='"
				+ m_C_BPartner_ID + "' AND name like '%Annual Leave%'";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				return true;
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
			return false;
		}
		return false;
	}

	private void ClearLeaveListPanel() {
		// grpLeaveListDetSelectionPanel.getChildren().clear();
		parameterLeaveListDetPanel.getChildren().clear();
		parameterLeaveLayoutDynSelection.getChildren().clear();
		row1DynSelection.getChildren().clear();
		rowsDynSelection.getChildren().clear();
	}

	private void ClearItem() {
		objSaveLeaveList.clear();
		del_selectionList.clear();
		edit_selectionList.clear();
		//==========for supervisor==========
		edt_selectionList.clear(); 
		superList.clear();  
		superdesgList.clear();
		updateIndexList.clear();
		//=======================
	}
	int countDeelete=0;
	private void cmd_selection(Object source, String type) {
		if (type == "Del") {
						
			for (int i = 0; i < del_selectionList.size(); i++) {
				if (source == del_selectionList.get(i)) {
					String test = ((Button)source).getLabel();
					
					if(!test.equals("Rejected")  && !test.equals("Pending") && !test.equals("Approved") ) {
					
					countDeelete=i;
					try {
						FDialog.ask(m_WindowNo, form,"", "Do You Want To Delete?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											DeleteItemFromLeaveListPanel(countDeelete);
										} 
										catch (Exception e) {
											System.out.println( e.getMessage());
										}
									}
									else{
										return;
									}
							}
						});
					} 
					catch (Exception e) {
						System.out.println( e.getMessage());
					}
					/*
					boolean ask = FDialog.ask(m_WindowNo, form,"Do You Want To Delete?");
					if (ask) {
						this.DeleteItemFromLeaveListPanel(i);
					}
					*/
				}
				}
			}
		} else if (type == "Edit") {
			for (int i = 0; i < edit_selectionList.size(); i++) {
				if (source == edit_selectionList.get(i)) {
					UpdateItemFromLeaveListPanel(i);
				}
			}
		}
		
		else if( type=="EditSuper") {
			
			for(int i=0; i<edt_selectionList.size();i++) {
				if(source==edt_selectionList.get(i)) {
					editSuperVisor(i);
				}
			}
			
		}
	}

	private void editSuperVisor(int indexSuper) {
		if (objSaveLeaveList.size() > 0) {
			try {
				// objSaveLeaveList.remove(updIndex);
				// this.AddLeaveListDetails ();
				leaveApplicationID = 0;
				Vector leaveLists = (Vector) objSaveLeaveList.get(indexSuper);
				//updateSupervisorIndex= indexSuper;
				
				updateIndexList.add(indexSuper);
				
				leaveApplicationID = Integer.parseInt(leaveLists.get(8).toString());
				String status = leaveLists.get(9).toString();
				
				int supervisor_ID= Integer.parseInt(leaveLists.get(13).toString());
				
				if(status.equals("Pending")) {
					MHREmployee  emp =new MHREmployee(Env.getCtx(), supervisor_ID, null);
					bpartnerSearch.setValue(supervisor_ID);
					if(emp.getC_BPartner_ID()>0) {
						int C_Bpartner_ID =emp.getC_BPartner_ID();
						String desg= getdesignation(C_Bpartner_ID);
						desigField2.setValue(desg);
					}					
				}
				
			} catch (Exception e) {
				System.out.println( e.getMessage());
			}
		}
	 }

	private void UpdateItemFromLeaveListPanel(int updIndex) {
		if (objSaveLeaveList.size() > 0) {
			try {
				// objSaveLeaveList.remove(updIndex);
				// this.AddLeaveListDetails ();
				leaveApplicationID = 0;
				this.updateIndex = updIndex;
				Vector leaveLists = (Vector) objSaveLeaveList.get(updIndex);
				int LeaveCat = Integer.parseInt(leaveLists.get(0).toString());

				SimpleDateFormat dateFormat = new SimpleDateFormat(
						"yyyy-MM-dd hh:mm:ss.SSS");

				if (leaveLists.get(7).toString() != "" && gender.contains("M")
						&& !leaveLists.get(7).toString().contains(" ")) {

					repLeaveDateField.setVisible(true);
					repLeaveDateLabel.setVisible(true);

					Date parsedDateReplace = dateFormat.parse(leaveLists.get(7)
							+ " 00:00:00.0");
					Timestamp storeDatedReplace = new Timestamp(
							parsedDateReplace.getTime());
					repLeaveDateField.setValue(storeDatedReplace);

					//leaveNatureField.setSelectedIndex(8);
					if(!gender.contains("M")) {
						leaveNatureField.setSelectedIndex(7);
					}else {
						leaveNatureField.setSelectedIndex(6);
					}
					

				} else {
					if (LeaveCat == 10) {
						if(!gender.contains("M")) {
							leaveNatureField.setSelectedIndex(7);
						}
					}else {
						leaveNatureField.setSelectedIndex(LeaveCat);
					}
					//if(!gender.contains("M")) {
						
					//}
					
					
					//if(!gender.contains("M")) {
					if (LeaveCat == 10) {
						repLeaveDateField.setVisible(true);
						repLeaveDateLabel.setVisible(true);

						Date parsedDateReplace = dateFormat.parse(leaveLists
								.get(7) + " 00:00:00.0");
						Timestamp storeDatedReplace = new Timestamp(
								parsedDateReplace.getTime());
						repLeaveDateField.setValue(storeDatedReplace);
					} else {

						repLeaveDateField.setVisible(false);
						repLeaveDateLabel.setVisible(false);
					}
				/*	}else {
						if (LeaveCat == 6) {
							repLeaveDateField.setVisible(true);
							repLeaveDateLabel.setVisible(true);

							Date parsedDateReplace = dateFormat.parse(leaveLists
									.get(7) + " 00:00:00.0");
							Timestamp storeDatedReplace = new Timestamp(
									parsedDateReplace.getTime());
							repLeaveDateField.setValue(storeDatedReplace);
						} else {

							repLeaveDateField.setVisible(false);
							repLeaveDateLabel.setVisible(false);
						}
					}
					*/
				}

				Date parsedDateFrom = dateFormat.parse(leaveLists.get(1)
						+ " 00:00:00.0");
				Timestamp storeDatedFrom = new Timestamp(
						parsedDateFrom.getTime());

				LPFField.setValue(storeDatedFrom);
				int fromHour = Integer.parseInt(leaveLists.get(2).toString());
				leaveNatureFromHourField.setSelectedIndex(fromHour);

				Date parsedDateTp = dateFormat.parse(leaveLists.get(3)
						+ " 00:00:00.0");
				Timestamp storeDatedTo = new Timestamp(parsedDateTp.getTime());

				LPTField.setValue(storeDatedTo);
				int toHour = Integer.parseInt(leaveLists.get(4).toString());
				leaveNatureToHourField.setSelectedIndex(toHour);
				purposeField.setValue(leaveLists.get(6).toString());

				tempFromDate = (Timestamp) LPFField.getValue();
				tempToDate = (Timestamp) LPTField.getValue();
				leaveApplicationID = Integer.parseInt(leaveLists.get(8)
						.toString());
				DayesCalculation();
				
				//=============update/remove prev entry of requested
				
				try {
					String leaveType = getLeaveTypeAsString(LeaveCat);

					if (leaveType == "Medical Leave") {
						BigDecimal medicalLv = new BigDecimal(
										reqMedicalField.getValue());
						BigDecimal totalReqLeave = medicalLv.subtract(leaveDay);
						reqMedicalField.setValue(totalReqLeave.toString());
					} else if (leaveType == "Casual Leave"
							|| leaveType == "Casual Late Leave") {
						BigDecimal annualLv = new BigDecimal(reqCasualField.getValue());
						BigDecimal totalReqLeave = annualLv.subtract(leaveDay);
						reqCasualField.setValue(totalReqLeave.toString());
					} else if (leaveType == "Annual Leave") {
						BigDecimal annualLv = new BigDecimal(reqAnnualField.getValue());
						BigDecimal totalReqLeave = annualLv.subtract(leaveDay);
						reqAnnualField.setValue(totalReqLeave.toString());
					} else {
						BigDecimal otherLv = new BigDecimal(reqOtherField.getValue());
						BigDecimal totalOtherLeave = otherLv.subtract(leaveDay);
						reqOtherField.setValue(totalOtherLeave.toString());
					}
					BigDecimal balAvailAnnual = new BigDecimal(
							balAnnualField.getValue()).subtract(new BigDecimal(
							reqAnnualField.getValue()));
					BigDecimal balAvailMedical = new BigDecimal(
							balMedicalField.getValue()).subtract(new BigDecimal(
							reqMedicalField.getValue()));
					BigDecimal balAvailCasual = new BigDecimal(
							balCasualField.getValue()).subtract(new BigDecimal(
							reqCasualField.getValue()));
					BigDecimal balAvailTotal = (balAvailAnnual.add(balAvailMedical))
							.add(balAvailCasual);
					balAvailAnnualField.setValue(balAvailAnnual.toString());
					balAvailMedicalField.setValue(balAvailMedical.toString());
					balAvailCasualField.setValue(balAvailCasual.toString());
					balAvailOtherField.setValue("0");
					balAvailTotalField.setValue(balAvailTotal.toString());
					
				} catch (Exception e) {
					System.out.println( e.getMessage());
				}	
				//end
				addNew.setLabel("Update List");
				// this.DeleteItemFromLeaveListPanel(updIndex);
								
				//=============by ayesha for attachment
				if(leaveLists.size() > 14) {
					MAttachment existingAttachment = (MAttachment) leaveLists.get(14);
					m_attachment = existingAttachment;
					//bFile.setLabel(media.getName());
					
					String relvOff = (String) leaveLists.get(15);
					RelievingField.setValue(relvOff);
				}
				
				//===================end
				
			} catch (ParseException e) {
				System.out.println( e.getMessage());
			}
		}
	}

	private void DeleteItemFromLeaveListPanel(int deleteIndex) {
		ClearLeaveListPanel();
		if (objSaveLeaveList.size() > 0) {
			// Vector deleteItem = (Vector) objSaveLeaveList.get(deleteIndex);
			// deleteItem.get(0);
			objSaveLeaveList.remove(deleteIndex);
			// del_selectionList.remove(deleteIndex);
			// edit_selectionList.remove(deleteIndex);

			del_selectionList.clear();
			edit_selectionList.clear();
			//==========for supervisor==========
			edt_selectionList.clear(); 
			superList.clear();  
			superdesgList.clear();  
			//=======================
			AddLeaveListDetails();
			RearrangeList();
			CheckRequested();
			Reset();
		}
	}

	private void RearrangeList() {
		boolean isRejected= false;
		for (int i = 0; i < objSaveLeaveList.size(); i++) {
			Vector<?> leaveLists = (Vector<?>) objSaveLeaveList.get(i);
			String leaveCat = getLeaveTypeAsString(Integer
					.parseInt(leaveLists.get(0).toString()));
			if (tempRPLDate != null) {
				dynRowLeaveType = new Label(leaveCat.concat(" (")
						.concat(leaveLists.get(7).toString()).concat(")"));
			} else {
				dynRowLeaveType = new Label(leaveCat);
			}
			// String leaveType =
			// this.getLeaveTypeAsString(Integer.parseInt(leaveLists.get(0).toString()));
			// dynRowLeaveType = new Label();
			// dynRowLeaveType.setValue(leaveType);

			dynRowFromDate = new Label();
			dynRowFromDate.setValue(leaveLists.get(1).toString());
			String hourFrom = getHourTypeAsString(Integer
					.parseInt(leaveLists.get(2).toString()));

			dynRowFromDateHour = new Label();
			dynRowFromDateHour.setValue(hourFrom);

			dynRowToDate = new Label();
			dynRowToDate.setValue(leaveLists.get(3).toString());

			dynRowToDateHour = new Label();
			String hourTo = getHourTypeAsString(Integer
					.parseInt(leaveLists.get(4).toString()));
			dynRowToDateHour.setValue(hourTo);

			dynRowLeaveDay = new Label();
			dynRowLeaveDay.setValue(leaveLists.get(5).toString());

			//==================================
			dynRowLeaveType.setStyle("font-size:11px;");
			dynRowFromDate.setStyle("font-size:11px;");
			dynRowFromDateHour.setStyle("font-size:11px;");
			dynRowToDate.setStyle("font-size:11px;");
			dynRowToDateHour.setStyle("font-size:11px;");
			dynRowLeaveDay.setStyle("font-size:11px;");
			dynRowremakrs.setStyle("font-size:11px;");
			
			
			//===================================
		//	dynRowremakrs = new Label();
			dynRowremakrs = new Textbox();
			dynRowremakrs.setMultiline(true);
			dynRowremakrs.setReadonly(true);
			dynRowremakrs.setValue(leaveLists.get(6).toString());
			dynRowremakrs.setMultiline(true);
			dynRowremakrs.setWidth("100px");

			row1DynSelection.appendChild(dynRowLeaveType);
			row1DynSelection.appendChild(dynRowFromDate);
			//row1DynSelection.appendChild(dynRowFromDateHour);
			row1DynSelection.appendChild(dynRowToDate);
			//row1DynSelection.appendChild(dynRowToDateHour);
			row1DynSelection.appendChild(dynRowLeaveDay);
			row1DynSelection.appendChild(dynRowremakrs);

			if (Integer.parseInt(leaveLists.get(8).toString()) > 0) {

				delete = new Button(leaveLists.get(9).toString());
				if (leaveLists.get(10) == null) {
					update = new Button(" ");
				} else {
					//update = new Button(leaveLists.get(10).toString());
					rejectDescription = new Textbox();
					rejectDescription.setValue(leaveLists.get(10).toString());
					rejectDescription.setMultiline(true);
					rejectDescription.setReadonly(true);
					rejectDescription.setWidth("100px");
					isRejected=true;
				}
				delete.setTooltiptext(leaveLists.get(9).toString());
			} else {
				delete = new Button("Del");
				update = new Button("Edit");

				delete.setTooltiptext("Delete request.");
				update.setTooltiptext("Update request.");
			}
			delete.addEventListener(Events.ON_CLICK, this);
			// cancel.addEventListener(Events.ON_CLICK,this);
			delete.setStyle("font-size:11px;font-weight:bold;color:#380000");
			row1DynSelection.appendChild(delete);
			del_selectionList.add(delete);

			
			//row1DynSelection.appendChild(update);
			if(isRejected) {
				row1DynSelection.appendChild(rejectDescription);
				rejectDescription.setStyle("font-size:11px;");
				edit_selectionList.add(new Button());
				isRejected=false;
			}else {
				update.addEventListener(Events.ON_CLICK, this);
				update.setStyle("font-size:11px;font-weight:bold;color:#380000");
				row1DynSelection.appendChild(update);
				edit_selectionList.add(update);
					
				if (Integer.parseInt(leaveLists.get(8).toString()) > 0) {
					update.setEnabled(false);
					delete.setEnabled(false);
				}
			}

			//============for supervisor
			Label SLabel;// = new Label("");
			Label SDLabel ;//= new Label("");
			Button edt ;
			
			//System.out.println("t :"+leaveLists.get(11));
			
			if(leaveLists.get(11) != null && leaveLists.get(11).toString() != null && !leaveLists.get(11).toString().equals("null")
					&& !leaveLists.get(11).toString().isEmpty() 
					  ) {
								
				SLabel = new Label();
				SLabel.setValue(leaveLists.get(11).toString());
				SDLabel = new Label();		
				SDLabel.setValue(leaveLists.get(12).toString());		
				
			}else{
				
				SLabel = new Label();
				SDLabel = new Label();				
			}
			if( leaveLists.get(9).toString().equals("Pending") || leaveLists.get(9).toString().equals(" ")) {
				edt = new Button("Edit Supervisor");				
			}else {
				edt = new Button();
				edt.setEnabled(false);
			}
			edt.addEventListener(Events.ON_CLICK, this);
			edt.setStyle("font-size:11px;font-weight:bold;color:#380000;width:110px");
			row1DynSelection.appendCellChild(SLabel,1);
			row1DynSelection.appendCellChild(SDLabel,1);
			row1DynSelection.appendCellChild(edt,1);
			edt_selectionList.add(edt);					
			//=======================
		
			row1DynSelection = rowsDynSelection.newRow();

		}
		
		
	}

	private int getHRAdmin() {

		int hR_Admin_ID =0;
		String sql = "select emp.hr_employee_id\r\n" + 
				"from ad_user usr\r\n" + 
				"join ad_user_roles urole on (urole.ad_user_id= usr.ad_user_id)\r\n" + 
				"join ad_role role on(urole.ad_role_id = role.ad_role_id)\r\n" + 
				"join c_bpartner bp on(usr.c_bpartner_id= bp.c_bpartner_id)\r\n" + 
				"join hr_employee emp on(emp.c_bpartner_id=bp.c_bpartner_id)\r\n" + 
				"where role.name ='HR Admin'\r\n" + 
				"and role.isactive='Y' and usr.isactive='Y'\r\n" + 
				//"and usr.value like '%hr%'\r\n" + 
				"and usr.name like '%hrliton%'\r\n" + 
				"order by usr.ad_user_id";
		
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				
				pstmt = DB.prepareStatement (sql, null);
				rs = pstmt.executeQuery ();
				if (rs.next ())
				{
					hR_Admin_ID=rs.getInt(1);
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
			//
			
			return hR_Admin_ID;
	
	}

	private String getLeaveTypeAsString(int index) {
		String result = null;
		if (index == 2) {
			result = "Medical Leave";
		} else if (index == 3) {
			result = "Casual Leave";
		} else if (index == 4) {
			result = "Other Leave (Paid)";
		} else if (index == 5) {
			result = "Other Leave (Unpaid)";
		} else if (index == 6) {
			result = "Maternity Leave";
		} else if (index == 1) {
			result = "Annual Leave";
		} 
		/*else if (index == 7) {
			result = "Casual Late Leave";
		} else if (index == 8) {
			result = "Unpaid Late Leave";
		} 
		*/
		else if (index == 10) {
			result = "Replacement Leave";
		}
		return result;
	}

	private String getHourTypeAsString(int index) {
		String hour = null;
		if (index == 1) {
			hour = "1st Hour";
		} else if (index == 2) {
			hour = "2nd Hour";
		}
		return hour;
	}

	private boolean CheckLeaveDate(Timestamp date) {
		try {
			for (int i = 0; i < objSaveLeaveList.size(); i++) {
				Vector list = (Vector) objSaveLeaveList.get(i);
				BigDecimal lDay = new BigDecimal(list.get(5).toString());
				BigDecimal dayCom = new BigDecimal(0.5);
				SimpleDateFormat dateFormat = new SimpleDateFormat(
						"yyyy-MM-dd hh:mm:ss.SSS");
				Date parsedDate = dateFormat.parse(list.get(3).toString()
						+ " 00:00:00.0");
				Timestamp storeDated = new Timestamp(parsedDate.getTime());

				if (storeDated.after(date)
						&& (list.get(9) == null
								|| list.get(9).toString().contains(" ") || list
								.get(9).toString().isEmpty()) &&  !list.get(9).toString().equals("Rejected") ) {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Your date exist previos date");
					return false;
				} 
				//else if (storeDated.equals(date) && !lDay.equals(dayCom)) {
				else if (storeDated.equals(date) && !lDay.equals(dayCom) &&  !list.get(9).toString().equals("Rejected")) {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Your date exist previos date");
					return false;
				} 
				//else if (storeDated.equals(date) && lDay.equals(dayCom)) {
				else if (storeDated.equals(date) && lDay.equals(dayCom)  &&  !list.get(9).toString().equals("Rejected") ) {
					if (leaveDay.compareTo(new BigDecimal(1)) == -1) {

						int leaveHour = 0;
						if (Integer.parseInt(list.get(2).toString()) != 0) {
							leaveHour = Integer
									.parseInt(list.get(2).toString());
							leaveNatureFromHourField.setDisabled(true);
						} else if (Integer.parseInt(list.get(4).toString()) != 0) {
							leaveHour = Integer
									.parseInt(list.get(4).toString());
							leaveNatureFromHourField.setDisabled(true);
						}

						if (leaveHour == 1
								&& Integer.parseInt(leaveNatureToHourField
										.getSelectedItem().getValue()
										.toString()) == 1) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Can not take leave in same hour");
							return false;
						} else if (Integer.parseInt(leaveNatureFromHourField
								.getSelectedItem().getValue().toString()) == 1
								&& leaveHour == 1) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Can not take leave in same hour");
							return false;
						} else if (leaveHour == 2
								&& Integer.parseInt(leaveNatureToHourField
										.getSelectedItem().getValue()
										.toString()) == 2) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Can not take leave in same hour");
							return false;
						} else if (Integer.parseInt(leaveNatureFromHourField
								.getSelectedItem().getValue().toString()) == 2
								&& leaveHour == 2) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Can not take leave in same hour");
							return false;
						}
					} else {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Already take a half day leave");
						return false;
					}

				}
			}
		} catch (ParseException e) {
			System.out.println( e.getMessage());
		}
		return true;
	}

	private boolean CheckLeaveDateUpdate(Timestamp dateTo, Timestamp dateFrom,
			int uIndex) {
		try {
			for (int i = 0; i < objSaveLeaveList.size(); i++) {
				if (i != uIndex) {
					Vector list = (Vector) objSaveLeaveList.get(i);
					BigDecimal lDay = new BigDecimal(list.get(5).toString());
					BigDecimal dayCom = new BigDecimal(0.5);
					SimpleDateFormat dateFormat = new SimpleDateFormat(
							"yyyy-MM-dd hh:mm:ss.SSS");
					Date parsedDate = dateFormat.parse(list.get(1).toString()
							+ " 00:00:00.0");
					Timestamp storeDated = new Timestamp(parsedDate.getTime());

					Date parsedDateTo = dateFormat.parse(list.get(3).toString()
							+ " 00:00:00.0");
					Timestamp storeDatedTo = new Timestamp(
							parsedDateTo.getTime());

					if (uIndex < i) {
						if (storeDated.before(dateTo)
								&& (list.get(9) == null
										|| list.get(9).toString().contains(" ") || list
										.get(9).toString().isEmpty())) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Your date exist previos date");
							return false;
						} else if (storeDated.equals(dateTo)
								&& !lDay.equals(dayCom) &&  !list.get(9).toString().equals("Rejected")  ) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Your date exist previos date");
							return false;
						} else if (storeDated.equals(dateTo)
								&& lDay.equals(dayCom) &&  !list.get(9).toString().equals("Rejected") ) {
							if (leaveDay.compareTo(new BigDecimal(1)) == -1) {

								int leaveHour = 0;
								if (Integer.parseInt(list.get(2).toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(2)
											.toString());
									leaveNatureFromHourField.setDisabled(true);
								} else if (Integer.parseInt(list.get(4)
										.toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(4)
											.toString());
									leaveNatureFromHourField.setDisabled(true);
								}

								if (leaveHour == 1
										&& Integer
												.parseInt(leaveNatureToHourField
														.getSelectedItem()
														.getValue().toString()) == 1) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField
												.getSelectedItem().getValue()
												.toString()) == 1
										&& leaveHour == 1) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								} else if (leaveHour == 2
										&& Integer
												.parseInt(leaveNatureToHourField
														.getSelectedItem()
														.getValue().toString()) == 2) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField
												.getSelectedItem().getValue()
												.toString()) == 2
										&& leaveHour == 2) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								}
							}

							else {
								FDialog.warn(m_WindowNo, form, "Warning",
										"Already take a half day leave");
								return false;
							}
						}
					}
					if (uIndex > i) {
						if (storeDatedTo.after(dateFrom)
								&& (list.get(9) == null
										|| list.get(9).toString().contains(" ") || list
										.get(9).toString().isEmpty()) &&  !list.get(9).toString().equals("Rejected")) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Your date exist previos date");
							return false;
						} else if (storeDatedTo.equals(dateFrom)
								&& !lDay.equals(dayCom) &&  !list.get(9).toString().equals("Rejected") ) {
							FDialog.warn(m_WindowNo, form, "Warning",
									"Your date exist previos date");
							return false;
						} else if (storeDated.equals(dateFrom)
								&& lDay.equals(dayCom) &&  !list.get(9).toString().equals("Rejected")) {
							if (leaveDay.compareTo(new BigDecimal(1)) == -1) {

								int leaveHour = 0;
								if (Integer.parseInt(list.get(2).toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(2)
											.toString());
									leaveNatureFromHourField.setDisabled(true);
								} else if (Integer.parseInt(list.get(4)
										.toString()) != 0) {
									leaveHour = Integer.parseInt(list.get(4)
											.toString());
									leaveNatureFromHourField.setDisabled(true);
								}

								if (leaveHour == 1
										&& Integer
												.parseInt(leaveNatureToHourField
														.getSelectedItem()
														.getValue().toString()) == 1) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField
												.getSelectedItem().getValue()
												.toString()) == 1
										&& leaveHour == 1) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								} else if (leaveHour == 2
										&& Integer
												.parseInt(leaveNatureToHourField
														.getSelectedItem()
														.getValue().toString()) == 2) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								} else if (Integer
										.parseInt(leaveNatureFromHourField
												.getSelectedItem().getValue()
												.toString()) == 2
										&& leaveHour == 2) {
									FDialog.warn(m_WindowNo, form, "Warning",
											"Can not take leave in same hour");
									return false;
								}
							}

							else {
								FDialog.warn(m_WindowNo, form, "Warning",
										"Already take a half day leave");
								return false;
							}
						}
					}
				}
			}
		} catch (ParseException e) {
			System.out.println( e.getMessage());
		}
		return true;
	}

	private ArrayList<Object> getLeaveList() {

		ArrayList<Object> leaveListData = new ArrayList<Object>();
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;

		DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
		Date date = new Date();
		System.out.println(dateFormat.format(date));

		sql = new StringBuffer("");
		sql.append("select name from AD_Ref_List where AD_Reference_ID=(select AD_Reference_ID from AD_Reference where name='Payroll Leave Type') order by AD_Ref_List_ID");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"
				+ sql.toString());
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> objLeave = new Vector<Object>();
				objLeave.add(rs.getString(1));
				leaveListData.add(objLeave);
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		System.out.println("data::" + leaveListData);
		return leaveListData;
	}

	private void move_isCheck() {
		try {

			if (empField.getValue() == null || empField.getValue().equals("")) {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Enter Valid Employee Information.");
				//isEntered = false;
				return;
			}

			if (empIdField.getValue() == null
					|| empIdField.getValue().equals("")) {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Enter Valid Employee Id.");
				//isEntered = false;
				return;
			}
			// if(tempFromDate == null || tempFromDate.equals(""))
			// {
			// FDialog.error(m_WindowNo, this,
			// "Error","Please enter leave period from date.");
			// return;
			//
			// }
			// if(tempToDate == null || tempToDate.equals(""))
			// {
			// FDialog.error(m_WindowNo, this,
			// "Error","Please enter leave period to date.");
			// return;
			//
			// }
			// if(leaveNatureField.getSelectedItem().toString() == "0")
			// {
			// FDialog.error(m_WindowNo, this,
			// "Error","Please select nature of leave.");
			// return;
			//
			// }
			// if(leaveNatureField.getSelectedItem().toString() == "Select")
			// {
			// FDialog.error(m_WindowNo, this,
			// "Error","Please select nature of leave.");
			// return;
			//
			// }
			// if(listLeaveNature == null)
			// {
			// FDialog.error(m_WindowNo, this,
			// "Error","Please select nature of leave.");
			// return;
			// }
			//
			// if(tempFromDate.after(tempToDate)){
			// FDialog.error(m_WindowNo, this, "Error",
			// " Please Select leave period in correct format. ");
			// return;
			// }
			
			//--Ayesha for checking role amount of supervisor @ 01dec2020
			if(supervisor_id <=0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Select Supervisor/Approver to whom you want to forward.");
				//isEntered = false;
				return;
			}
			int AD_User_ID = Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
			if(supervisor_id ==AD_User_ID) {
				FDialog.error(m_WindowNo, form, "Error",
						" Please select corect supervisor to forward.");
				isEntered = false;
				return;
			}
			
			//if(jobcant_employee <11) {
			if(jobgroup_employee <11) {
				//if(jobcant_super<jobcant_employee) {
				if(jobgroup_supervisor < jobgroup_employee ) {
					String sms= "<font color=red size=3>Selected supervisor has low-level Designation. </font> \n";
					FDialog.error(m_WindowNo, form, "Error",
							//"Select correct supervisor ");
							sms+" Please select upper-level supervisor to forward.");
					return;
					
				}
			}
			boolean isApproved =false;
			MUser user = new MUser(Env.getCtx(), supervisor_id,null);
			MRole[] roles = getRoles(supervisor_id);
			for (int i = 0; i < roles.length; i++)
			{
				MRole role = roles[i];

				BigDecimal roleAmt = role.getAmtApproval();
				if (roleAmt.compareTo(Env.ZERO) ==1){
					isApproved=true;
					break;
				}								
			}

			if(isApproved ==false) {
				FDialog.error(m_WindowNo, form, "Error",
						"Role Approved Amount not found");
			//	isEntered = false;
				return;
			}
			
			// Leave Application doctype
			C_DocType_ID= getDoctype("Leave Application");
			if(C_DocType_ID<=0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Leave Application Document Type not found");
			//	isEntered = false;
				return;
			}
			
			//================by ayesha for attachment
			String errmsg = checkMedicalAttachment();
			if(errmsg != null && errmsg.length() >1) {
				FDialog.error(m_WindowNo, form, "Error",errmsg);
			//	isEntered = false;
				return;
			}
			//===========================
			
			
			//end
			
			//boolean result = CheckCapableLeave("");
			
			boolean result = true;
			for (int i = 0; i < objSaveLeaveList.size(); i++) {

				Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
				if (line.get(9).toString().contains(" ")
						|| line.get(9).toString().isEmpty()) {
					
					String lvtype = getLeaveTypeAsString(Integer .parseInt(line.get(0).toString()));
					result = CheckCapableLeave(lvtype);
					
					BigDecimal lvday = new BigDecimal( line.get(5).toString());
					if(lvday.compareTo(Env.ZERO) != 1) {
						FDialog.error(m_WindowNo, form, "Error",
								"Leave Day not found for "+lvtype);
						return;
					}
					
				}
				
				
				
			}
			
			
			
			if (!result) {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Can not take leave because of available leave limited.");
				//isEntered = false;
				return;
			} else {
				boolean presentMonth = PickDate();
				if (!presentMonth) {
					try {
						FDialog.ask(m_WindowNo, form,"", "Do You Want To Save?", new Callback<Boolean>() {
							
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
											System.out.println( e.getMessage());
										}
										//isEntered = false;
									}
									else{
										return;
									}
							}
						});
					} 
					catch (Exception e) {
						System.out.println( e.getMessage());
					}
					/*
					boolean ask = FDialog.ask(m_WindowNo, form,
							"Do You Want To Save?");
					if (ask) {
						cmd_save();
						// FDialog.warn(m_WindowNo, this, "Success", "Yes");
					}*/
				} else {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Salary Processed!!! Can not apply for previous month.");
					return;
				}
			}
		} catch (Exception e1) {
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
		}
	}

	
	//=============by ayesha
	private String checkMedicalAttachment() {

		String Emsg ="";

		if (hr_employee_id > 0 && objSaveLeaveList.size() > 0 && objSaveLeaveList != null) {
			
			for (int j = 0; j < objSaveLeaveList.size(); j++) {
				
				Vector<?> line = (Vector<?>) objSaveLeaveList.get(j);				
				
				if (line.get(9).toString().contains(" ")
						|| line.get(9).toString().isEmpty() 
						|| (line.get(9).toString().equals("Pending")  && updateIndexList.size()>0)
						) 
				{								
					//check leave type and attachment
					String lvtype = getLeaveTypeAsString(Integer.parseInt(line.get(0).toString()));
					
					if (lvtype == "Medical Leave") {
						
						DateFormat formatter = new SimpleDateFormat(
								"yyyy-MM-dd hh:mm:ss");
						Date date= null;
						try {
							date = formatter.parse(line.get(1).toString()
									+ " 00:00:00.0");
						} catch (ParseException e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
						Timestamp FromDate = new Timestamp(date.getTime());
						Date date2= null;
						try {
							date2 = formatter.parse(line.get(3).toString()
									+ " 00:00:00.0");
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						Timestamp ToDate = new Timestamp(date2.getTime());
						
						BigDecimal lvday = new BigDecimal(line.get(5).toString());
						
						if (lvday.compareTo(new BigDecimal(2)) > 0 ) {
							
							if(line.size() > 14) {
								//MAttachment attach = (MAttachment) line.get(14);
								
								if(!line.get(14).equals("")) {
									MAttachment attach = (MAttachment) line.get(14);
									
									if(attach == null) {
										Emsg=Emsg+" Attachment not found for Medical Leave "
												+ "[ From Date: "+FromDate+" , To Date: "+ToDate+" ]";
									}
								}
							}else {
								Emsg=Emsg+" Attachment not found for Medical Leave "
										+ "[ From Date: "+FromDate+" , To Date: "+ToDate+" ]";
							}
						}
					}				
				}
			}
		}
		return Emsg;		
	}
	//end
	
	private void cmd_save() {

		MLeaveApplication ObjLeaveApp = null;
		Boolean IsCommit = true;
		String info = "";

		if (m_C_BPartner_ID <= 0) {
			FDialog.warn(m_WindowNo, form, "Warning",
					" Please Enter Employee. ");
			return;
		}
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("KFGLeaveApplication"), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info
						+ "<font color=red>Error :Transaction: "
						+ get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			/*
			 * trx = Trx.get(Trx.createTrxName("KFGLeaveApplication"), true);
			 * System.out
			 * .println("WKFGLeaveApplication.java=====trx.getTrxName()::" +
			 * trx.getTrxName()); System.out.println("IsTransaction Active: " +
			 * trx.isActive()); trx.start();
			 */
			if (trx.isActive()) {
				if (IsCommit == true) {
					MHREmployee emp = new MHREmployee(Env.getCtx(),
							hr_employee_id, get_TrxName());

					ArrayList sendmailSupervisorIDList= new ArrayList();
					
					for (int i = 0; i < objSaveLeaveList.size(); i++) {

						Vector<?> line = (Vector<?>) objSaveLeaveList.get(i);
						if (line.get(9).toString().contains(" ")
								|| line.get(9).toString().isEmpty()) {

							ObjLeaveApp = new MLeaveApplication(
									Env.getCtx(), Integer.parseInt(line.get(8)
											.toString()), get_TrxName());

							ObjLeaveApp.setAD_Org_ID(emp.getAD_Org_ID());
							// ObjLeaveApp.setOrg_Id(8);
							ObjLeaveApp.setHR_Employee_ID(emp
									.getHR_Employee_ID()); // hr_employee_id
							ObjLeaveApp.setValue(emp.getValue());
							ObjLeaveApp.setHR_Department_ID(emp
									.getHR_Department_ID()); // hr_department_id
							ObjLeaveApp.setHR_Job_ID(emp.getHR_Job_ID()); // hr_job_id
							// ObjLeaveApp.setHR_Employee_ID(Integer.parseInt(empIdField.getValue()));

							// ObjLeaveApp.setLeave_Type(listLeaveNature.getValue().toString());
							ObjLeaveApp.setLeave_Type(line.get(0).toString());
							// ObjLeaveApp.setLeaving_From(tempFromDate);

							DateFormat formatter = new SimpleDateFormat(
									"yyyy-MM-dd hh:mm:ss");
							Date date = formatter.parse(line.get(1).toString()
									+ " 00:00:00.0");
							Timestamp FromDate = new Timestamp(date.getTime());
							ObjLeaveApp.setLeaving_From(FromDate);
							// ObjLeaveApp.setLeaving_To(tempToDate);
							Date date2 = formatter.parse(line.get(3).toString()
									+ " 00:00:00.0");
							Timestamp ToDate = new Timestamp(date2.getTime());
							ObjLeaveApp.setLeaving_To(ToDate);
							// From date half day
							ObjLeaveApp.setFromdate_halfDay(new BigDecimal(line
									.get(2).toString()));
							// To date half day
							ObjLeaveApp.setTodate_halfDay(new BigDecimal(line
									.get(4).toString()));

							ObjLeaveApp.setT_Leave_day(line.get(5).toString());

							//ObjLeaveApp.setC_DocType_ID(1000006); // 1000006 ->
																	// leave
																	// application
																	// doc type
							ObjLeaveApp.setC_DocType_ID(C_DocType_ID);
							
							String lvtype = getLeaveTypeAsString(Integer
									.parseInt(line.get(0).toString()));
							ObjLeaveApp.setDescription(lvtype);
							
						//	ObjLeaveApp.setPurpose(line.get(6).toString());
							String rDate ="";
							if (line.get(7).toString() != null
									&& !line.get(7).toString().isEmpty()
									&& !line.get(7).toString().contains(" ")) {

								Date rplDate = formatter.parse(line.get(7)
										.toString() + " 00:00:00.0");
								Timestamp rplLeave = new Timestamp(
										rplDate.getTime());

								ObjLeaveApp.setReplacement_Leave(rplLeave);
								rDate= "; ReplacementDate: "+rplLeave;

							}
							ObjLeaveApp.setPurpose(line.get(6).toString()+rDate);
							ObjLeaveApp.setSupervisor_ID(supervisor_id);
							//ObjLeaveApp.setAD_User_ID(supervisor_id);
							int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
							ObjLeaveApp.setAD_User_ID(AD_User_ID);//supervisor_id);
							// ObjLeaveApp.setContact_Address(ContactAddressField.getValue());

							// ObjLeaveApp.setDuring_Leave_Period(duringLeaveField.getValue());
							// ObjLeaveApp.setDate_of_Joning(tempDoj);
							// ObjLeaveApp.setPhone_No(phoneField.getValue());
							// ObjLeaveApp.setRelieving_officer(relievingField.getValue());
							ObjLeaveApp.setC_bpartner_id(m_C_BPartner_ID);

							if(sendmailSupervisorIDList.contains(supervisor_id)) {
								ObjLeaveApp.setIsSendMail(false);								
								sendmailSupervisorIDList.add(supervisor_id);
							}
							else {
								ObjLeaveApp.setIsSendMail(true);	
								sendmailSupervisorIDList.add(supervisor_id);
							}
							
							//============
							if(line.size() > 14) {
								String relvOff = (String) line.get(15);
								ObjLeaveApp.setRelievingOfficer(relvOff);
							}
							//end
							

							boolean isLeaveAppSave = ObjLeaveApp.save();

							if (!isLeaveAppSave) {
								IsCommit = false;
								info = info
										+ " Could not save Leave Applicaton information."+ObjLeaveApp.getProcessMsg();
							} else {
								// boolean
								// processed=billCheck.processIt(billCheck.DOCACTION_Complete);
								leaveApplicationID = ObjLeaveApp.get_ID();
								int AD_Process_ID = getAD_Process_ID();
								int AD_Workflow_ID = getAD_WorkFlow_ID();

								MWorkflow workFlow = new MWorkflow(
										Env.getCtx(), AD_Workflow_ID,
										get_TrxName());

								ProcessInfo pi = new ProcessInfo("",
										AD_Process_ID,
										workFlow.getAD_Table_ID(),
										leaveApplicationID);
								MWFProcess mprocess = new MWFProcess(workFlow,
										pi, get_TrxName());

								boolean processed = mprocess.startWork();
								//boolean processed=ObjLeaveApp.processIt("CO");

								if (processed == false) {
									// ObjLeaveApp.setDocStatus("CO";);
									// setDocStatus(STATUS_Completed);
									info = info
											+ "<br><font color=red> @ERROR@ leave application process can not be completed.</font>";
									IsCommit = false;
								} else {
									// MUser usr = new MUser(Env.getCtx(),
									// forwardTo_ID, get_TrxName());
									// MBPartner bp = new
									// MBPartner(Env.getCtx(),
									// usr.getC_BPartner_ID(), get_TrxName());
									//IsCommit = true;
									info = info
											+ "<br> Leave appliaction process is completed and forwarded to your supervisor for approval.</font>";
									
									/// ====save attachement
									if(line.size() > 14) {
										MAttachment m_attachment1 = (MAttachment) line.get(14);
										if (m_attachment1 != null) {
											m_attachment1.setRecord_ID(leaveApplicationID);
											if (!m_attachment1.save()) {
												IsCommit = false;
												info = "Error :Attachment Not Saved";
											}
										} else {
											// m_attachment1.delete(true);
											// m_attachment1 = null;
										}
									}
									
									if(ObjLeaveApp.isIsSendMail())
										sysEmail.sendMail(MLeaveApplication.Table_Name,MLeaveApplication.Table_ID,leaveApplicationID,AD_User_ID,supervisor_id,"ForwardTo", ObjLeaveApp.getAD_Client_ID(),ObjLeaveApp.get_TrxName(),"F",true);
									
									//============================
								}
							}
						} 
						else if( line.get(9).toString().equals("Pending")  && updateIndexList.size()>0 ) {
							
							if(updateIndexList.contains(i)) {
								
								leaveApplicationID = Integer.parseInt(line.get(8).toString());
								String sql =   "Select ad_attachment_ID from ad_attachment "
										+ " where AD_Table_ID = "+MLeaveApplication.Table_ID
										+" and record_ID = "+leaveApplicationID;
								int m_attachment_ID = DB.getSQLValue(get_TrxName(), sql);
								
								MAttachment m_attachment1 = null;
								if(m_attachment_ID > 0) {
									 m_attachment1 = MAttachment.get(Env.getCtx(), MLeaveApplication.Table_ID, leaveApplicationID);
								}
								
								int no= deletePrev(leaveApplicationID);
								
								if(no>0) {
									
									ObjLeaveApp = new MLeaveApplication( Env.getCtx(), 0, get_TrxName());

									ObjLeaveApp.setAD_Org_ID(emp.getAD_Org_ID());
									// ObjLeaveApp.setOrg_Id(8);
									ObjLeaveApp.setHR_Employee_ID(emp
											.getHR_Employee_ID()); // hr_employee_id
									ObjLeaveApp.setValue(emp.getValue());
									ObjLeaveApp.setHR_Department_ID(emp
											.getHR_Department_ID()); // hr_department_id
									ObjLeaveApp.setHR_Job_ID(emp.getHR_Job_ID()); // hr_job_id
									// ObjLeaveApp.setHR_Employee_ID(Integer.parseInt(empIdField.getValue()));

									// ObjLeaveApp.setLeave_Type(listLeaveNature.getValue().toString());
									ObjLeaveApp.setLeave_Type(line.get(0).toString());
									// ObjLeaveApp.setLeaving_From(tempFromDate);

									DateFormat formatter = new SimpleDateFormat(
											"yyyy-MM-dd hh:mm:ss");
									Date date = formatter.parse(line.get(1).toString()
											+ " 00:00:00.0");
									Timestamp FromDate = new Timestamp(date.getTime());
									ObjLeaveApp.setLeaving_From(FromDate);
									// ObjLeaveApp.setLeaving_To(tempToDate);
									Date date2 = formatter.parse(line.get(3).toString()
											+ " 00:00:00.0");
									Timestamp ToDate = new Timestamp(date2.getTime());
									ObjLeaveApp.setLeaving_To(ToDate);
									// From date half day
									ObjLeaveApp.setFromdate_halfDay(new BigDecimal(line
											.get(2).toString()));
									// To date half day
									ObjLeaveApp.setTodate_halfDay(new BigDecimal(line
											.get(4).toString()));

									ObjLeaveApp.setT_Leave_day(line.get(5).toString());

									//ObjLeaveApp.setC_DocType_ID(1000006); // 1000006 ->
																			// leave
																			// application
																			// doc type
									ObjLeaveApp.setC_DocType_ID(C_DocType_ID);
									
									String lvtype = getLeaveTypeAsString(Integer
											.parseInt(line.get(0).toString()));
									ObjLeaveApp.setDescription(lvtype);
									
									ObjLeaveApp.setPurpose(line.get(6).toString());

									if (line.get(7).toString() != null
											&& !line.get(7).toString().isEmpty()
											&& !line.get(7).toString().contains(" ")) {

										Date rplDate = formatter.parse(line.get(7)
												.toString() + " 00:00:00.0");
										Timestamp rplLeave = new Timestamp(
												rplDate.getTime());

										ObjLeaveApp.setReplacement_Leave(rplLeave);

									}
									
									int s_ID = Integer.parseInt(line.get(16).toString()); 
									///int s_ID = Integer.parseInt(line.get(14).toString()); @30oct2023@
									ObjLeaveApp.setSupervisor_ID(Integer.parseInt(line.get(16).toString()));
									int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
									ObjLeaveApp.setAD_User_ID(AD_User_ID);//supervisor_id);								
									ObjLeaveApp.setC_bpartner_id(m_C_BPartner_ID);
									
									if(sendmailSupervisorIDList.contains(s_ID)) {
										ObjLeaveApp.setIsSendMail(false);								
										sendmailSupervisorIDList.add(s_ID);
									}
									else {
										ObjLeaveApp.setIsSendMail(true);	
										sendmailSupervisorIDList.add(s_ID);
									}
									
									//============
									if(line.size() > 14) {
										String relvOff = (String) line.get(15);
										ObjLeaveApp.setRelievingOfficer(relvOff);
									}
									//end

									boolean isLeaveAppSave = ObjLeaveApp.save();

									if (!isLeaveAppSave) {
										IsCommit = false;
										info = info
												+ " Could not save Leave Applicaton information."+ObjLeaveApp.getProcessMsg();
									} else {
										// boolean
										// processed=billCheck.processIt(billCheck.DOCACTION_Complete);
										leaveApplicationID = ObjLeaveApp.get_ID();
										
										
										/// ====save attachement
										if(line.size() > 14 && m_attachment_ID > 0 ) {
											//MAttachment m_attachment1 = (MAttachment) line.get(14);
											//MAttachment m_attachment1 = new MAttachment(Env.getCtx(),m_attachment_ID, get_TrxName());
											//MAttachment m_attachment2 = MAttachment.get(Env.getCtx(), MLeaveApplication.Table_ID, leaveApplicationID);
											
											if (m_attachment1 != null) {
												//if(m_attachment1.getRecord_ID() <= 0 )
													//m_attachment1.setRecord_ID(leaveApplicationID);
												MAttachment m_attachment2 = new MAttachment (Env.getCtx(), MLeaveApplication.Table_ID, leaveApplicationID, get_TrxName());
												System.out.println("Attachment "+m_attachment1.getEntries());
												//m_attachment1.setRecord_ID(leaveApplicationID);
												MAttachmentEntry[] entries = m_attachment1.getEntries();
												for (int j = 0; j < entries.length; j++)
												{
													MAttachmentEntry entry = entries[j];
													m_attachment2.addEntry(entry);
												}
																								
												if (!m_attachment2.save()) {
													IsCommit = false;
													info = "Error :Attachment Not Saved";
												}
											}  
										}
										
										int AD_Process_ID = getAD_Process_ID();
										int AD_Workflow_ID = getAD_WorkFlow_ID();

										MWorkflow workFlow = new MWorkflow(
												Env.getCtx(), AD_Workflow_ID,
												get_TrxName());

										ProcessInfo pi = new ProcessInfo("",
												AD_Process_ID,
												workFlow.getAD_Table_ID(),
												leaveApplicationID);
										MWFProcess mprocess = new MWFProcess(workFlow,
												pi, get_TrxName());

										boolean processed = mprocess.startWork();
										//boolean processed=ObjLeaveApp.processIt("CO");

										if (processed == false) {
											// ObjLeaveApp.setDocStatus("CO";);
											// setDocStatus(STATUS_Completed);
											info = info
													+ "<br><font color=red> @ERROR@ leave application process can not be completed.</font>";
											IsCommit = false;
										} else {
											// MUser usr = new MUser(Env.getCtx(),
											// forwardTo_ID, get_TrxName());
											// MBPartner bp = new
											// MBPartner(Env.getCtx(),
											// usr.getC_BPartner_ID(), get_TrxName());
											//IsCommit = true;
											info = info
													+ "<br> Leave application process is completed and forwarded to your supervisor for approval.</font>";
											
											if(ObjLeaveApp.isIsSendMail())
												sysEmail.sendMail(MLeaveApplication.Table_Name,MLeaveApplication.Table_ID,leaveApplicationID,AD_User_ID,s_ID,"ForwardTo", ObjLeaveApp.getAD_Client_ID(),ObjLeaveApp.get_TrxName(),"F",true);											
										}
									}
								}else {
									IsCommit = false;
								}
							}														
						}
						else {
							//IsCommit = false;
						}
					}
				}

			}

			if (IsCommit == true) {
				trx.commit();
				info = "Save Successfully";
				FDialog.info(m_WindowNo, form, "Message", info);
				//===========
				ClearItem();
				try {
					SessionManager.getAppDesktop().closeActiveWindow();
				} 
				catch (Exception e3) {
					System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
				}
				//===============
			} else {
				System.out
						.println(":========Transaction rollbacking start=============");
				try {
					trx.rollback();
					info = info
							+ "Transaction Rolled Back.Could not save. Fill the data properly";
					FDialog.error(m_WindowNo, form, "Message", info);
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
			}
		} catch (Exception e) {
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process Leave Checking' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(),
					get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_Process_ID;
	}

	private int getAD_WorkFlow_ID() {
		int AD_WorkFlow_ID = 0;
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Leave_Check' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(),
					get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_WorkFlow_ID;
	}

	private void InitialLeaveList() {
		entAnnualField.setValue("0");
		entMedicalField.setValue("0");
		entCasualField.setValue("0");
		entOtherField.setValue("0");
		entTotalField.setValue("0");
	}

	public void InitEntitlement() {
		boolean probation = IsProberation();
		BigDecimal casualLV =Env.ZERO;
		BigDecimal medicallv =Env.ZERO;
		if (probation) {
			entAnnualField.setValue("0");
			entMedicalField.setValue("0");
		//	casualLV=new BigDecimal(4);
			casualLV=new BigDecimal(5);
			Calendar calendar = Calendar.getInstance();
			int month = calendar.get(Calendar.MONTH) + 1;
			BigDecimal presentmonth= new BigDecimal(month);
		//	BigDecimal number12= new BigDecimal(12);
			BigDecimal number6= new BigDecimal(6);
			//casualLV = (casualLV.divide(number6,0,BigDecimal.ROUND_HALF_EVEN)).multiply(presentmonth);
			/*
			casualLV = (casualLV.divide(number6,3,BigDecimal.ROUND_FLOOR));
			casualLV=casualLV.multiply(presentmonth).setScale(0, RoundingMode.CEILING);
			
			if (casualLV.compareTo(new BigDecimal(4)) > 0) {
				casualLV=new BigDecimal(4);				
			}		
			*/
			if (casualLV.compareTo(new BigDecimal(5)) > 0) {
				casualLV=new BigDecimal(5);				
			}
			medicallv=new BigDecimal(7);
			entMedicalField.setValue(""+medicallv);
			
			//entCasualField.setValue("4");
			entCasualField.setValue(casualLV+"");
			entOtherField.setValue("0");
		} else {
			boolean annual = IsAllowAnnualLV();
			if (annual) {
				// check annual leave later.
				BigDecimal annualLV = AnnualLV();
				//getOpening @29dec2025@ayesha
				BigDecimal Opening_annualLV = getOpeningAnnualLV();
				annualLV = annualLV.add(Opening_annualLV);
				//
				entAnnualField.setValue(annualLV.toString());
			} else {
				entAnnualField.setValue("0");
			}
			int medicaLV = AllowMedicalLV();
			// entMedicalField.setValue("14");
			entMedicalField.setValue(String.valueOf(medicaLV));
			//BigDecimal casualLV = AllowCasualLV();
			casualLV = AllowCasualLV();
			entCasualField.setValue(casualLV.toString());
			entOtherField.setValue("0");
		}

		BigDecimal balAvailTotal = (new BigDecimal(entAnnualField.getValue())
				.add(new BigDecimal(entMedicalField.getValue()))
				.add(new BigDecimal(entCasualField.getValue())));
		entTotalField.setValue(balAvailTotal.toString());
	}

	
	public void InitAvailed() {
		availAnnualField.setValue("0");
		availMedicalField.setValue("0");
		availCasualField.setValue("0");
		availOtherField.setValue("0");
		availTotalField.setValue("0");
	}

	public void InitRequested() {
		reqAnnualField.setValue("0");
		reqMedicalField.setValue("0");
		reqCasualField.setValue("0");
		reqOtherField.setValue("0");
		reqTotalField.setValue("0");
	}

	public void InitBalance() {
		balAnnualField.setValue("0");
		balMedicalField.setValue("0");
		balCasualField.setValue("0");
		balOtherField.setValue("0");
		balTotalField.setValue("0");
	}

	public void InitBalAvailed() {
		balAvailAnnualField.setValue("0");
		balAvailMedicalField.setValue("0");
		balAvailCasualField.setValue("0");
		balAvailOtherField.setValue("0");
		balAvailTotalField.setValue("0");
	}

	public boolean CheckAvailed(int empId) {

		int year;
		Calendar calendar = Calendar.getInstance();
		// calendar.setTime(date);
		year = calendar.get(Calendar.YEAR); // 2018;
		// int year = date.getYear();

		String sql = "";
		
		if (isProbation) {
			MHREmployee  emp =new MHREmployee(Env.getCtx(), empId, null);

			sql = "select coalesce(sum(annual), 0)as annual, coalesce(sum(casual),0) as casual, coalesce(sum(medical), 0) as medical, coalesce(sum(other), 0) as other"
					+ " from("
					//+ "SELECT (case when leavetype = 'ALV' then coalesce(leavetaken,0) end) as annual,"
					+ "SELECT (case when (leavetype = 'ALV' or leavetype = 'ALL') then coalesce(leavetaken,0) end) as annual,"

					+ "case when leavetype = 'MLV' then leavetaken end as medical,"
					//+ "case when leavetype = 'CLV' then leavetaken end as casual,"
					+ "case when (leavetype = 'CLV' or leavetype = 'CLL') then leavetaken end as casual,"
					+ " case when leavetype != 'CLV' AND leavetype != 'MLV' AND leavetype != 'ALV' "
					+ " and leavetype != 'CLL' and leavetype != 'ALL' "
					+ "then leavetaken::numeric end as other,"
					+ "extract(year from servicedate) as year"
					+ " FROM HR_HISTORY WHERE TYPE = 'V' and hr_employee_id = '"+ empId+ "' "
					+ " AND ad_client_id ="+ AD_Client_ID+ ""
					+ " and servicedate >= '"+ emp.getStartDate()+ "'"+ " ) as availed" 
					//+ " group by year"
					+ " ";
		}else {
			sql = "select coalesce(sum(annual), 0)as annual, coalesce(sum(casual),0) as casual, coalesce(sum(medical), 0) as medical, coalesce(sum(other), 0) as other"
				+ " from("
				//+ "SELECT (case when leavetype = 'ALV' then coalesce(leavetaken,0) end) as annual,"
				+ "SELECT (case when (leavetype = 'ALV' or leavetype = 'ALL') then coalesce(leavetaken,0) end) as annual,"

				+ "case when leavetype = 'MLV' then leavetaken end as medical,"
				//+ "case when leavetype = 'CLV' then leavetaken end as casual,"
				+ "case when (leavetype = 'CLV' or leavetype = 'CLL') then leavetaken end as casual,"
				+ " case when leavetype != 'CLV' AND leavetype != 'MLV' AND leavetype != 'ALV' "
				+ " and leavetype != 'CLL' and leavetype != 'ALL' "
				+ "then leavetaken::numeric end as other,"
				+ "extract(year from servicedate) as year"
				+ " FROM HR_HISTORY WHERE TYPE = 'V' and hr_employee_id = '"+ empId+ "' "
				+ " AND ad_client_id ="+ AD_Client_ID+ ""
				+ " and extract(year from servicedate) = '"+ year+ "'"+ " ) as availed" 
				+ " group by year";
		}
		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				availAnnualField.setValue(rs.getBigDecimal(1).toString());
				availCasualField.setValue(rs.getBigDecimal(2).toString());
				aldyCasualLeaved = rs.getBigDecimal(2);
				availMedicalField.setValue(rs.getBigDecimal(3).toString());
				availOtherField.setValue(rs.getBigDecimal(4).toString());
				availTotalField.setValue(((rs.getBigDecimal(1).add(rs
						.getBigDecimal(2))).add(rs.getBigDecimal(3)))
						.toString());

				return true;

			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return false;
	}

	public ArrayList getYearlyHolidays() {
		int year;
		Calendar calendar = Calendar.getInstance();
		// calendar.setTime(date);
		year = calendar.get(Calendar.YEAR); // 2018;
		// int year = date.getYear();

		String sql = "select date1 from c_nonbusinessday as days "
				+ "left join c_calendar as cal on cal.c_calendar_id = days.c_calendar_id "
				+ "where cal.c_calendar_id = 1000000 AND "
				+ "extract(year from days.date1) = '" + year
				+ "' order by date1 " + "AND ad_client_id =" + AD_Client_ID
				+ "";

		System.out.println("sql ::: " + sql);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> objyrlyHoliday = new Vector<Object>();
				objyrlyHoliday.add(rs.getTimestamp(1));
				yearlyHolidayList.add(objyrlyHoliday);

			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return yearlyHolidayList;
	}

	public boolean CheckBridgeLeave() {
		try {
			Calendar now = Calendar.getInstance();
			int day6 = Calendar.FRIDAY;
			// if(){
			//
			// }

			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public void CheckBalance() {
		try {
			BigDecimal balAnnual = new BigDecimal(entAnnualField.getValue())
					.subtract(new BigDecimal(availAnnualField.getValue()));
			BigDecimal balMedical = new BigDecimal(entMedicalField.getValue())
					.subtract(new BigDecimal(availMedicalField.getValue()));
			BigDecimal balCasual = new BigDecimal(entCasualField.getValue())
					.subtract(new BigDecimal(availCasualField.getValue()));
			// BigDecimal balMedical =
			// Integer.parseInt(entMedicalField.getValue()) -
			// Integer.parseInt(availMedicalField.getValue());
			// BigDecimal balCasual =Integer.parseInt(entCasualField.getValue())
			// - Integer.parseInt(availCasualField.getValue());
			balAnnualField.setValue(balAnnual.toString());
			balMedicalField.setValue(balMedical.toString());
			balCasualField.setValue(balCasual.toString());
			balOtherField.setValue("0");
			balTotalField.setValue(((balAnnual.add(balMedical)).add(balCasual))
					.toString());
		} catch (Exception e) {
		}
	}

	public boolean CheckRequestedUI() {
		try {
			String leaveType = getLeaveTypeAsString(Integer
					.parseInt(leaveNatureField.getSelectedItem().getValue()
							.toString()));

			if (leaveType == "Medical Leave") {
				BigDecimal medicalLv = new BigDecimal(
						reqMedicalField.getValue());
				BigDecimal totalReqLeave = leaveDay.add(medicalLv);
				reqMedicalField.setValue(totalReqLeave.toString());
			} else if (leaveType == "Casual Leave"
					|| leaveType == "Casual Late Leave") {
				BigDecimal annualLv = new BigDecimal(reqCasualField.getValue());
				BigDecimal totalReqLeave = leaveDay.add(annualLv);
				reqCasualField.setValue(totalReqLeave.toString());
			} else if (leaveType == "Annual Leave") {
				BigDecimal annualLv = new BigDecimal(reqAnnualField.getValue());
				BigDecimal totalReqLeave = leaveDay.add(annualLv);
				reqAnnualField.setValue(totalReqLeave.toString());
			} else {
				BigDecimal otherLv = new BigDecimal(reqOtherField.getValue());
				BigDecimal totalOtherLeave = leaveDay.add(otherLv);
				reqOtherField.setValue(totalOtherLeave.toString());
			}
			boolean result = this.CheckCapableLeave(leaveType);
			if (!result) {
				FDialog.warn(m_WindowNo, form, "Warning",
						"Can not take leave because of available leave limited.");
				this.CheckRequested();
				return false;
			}
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public boolean CheckRequested() {
		InitRequested();
		try {

			for (int j = 0; j < objSaveLeaveList.size(); j++) {
				Vector<?> list = (Vector<?>) objSaveLeaveList.get(j);

				String leaveType = getLeaveTypeAsString(Integer
						.parseInt(list.get(0).toString()));
				BigDecimal reqLeave = new BigDecimal(list.get(5).toString());
				
				//===all data is calculated wrongly in request , 
				if(list.get(9).toString().equals("Pending") || list.get(9).toString().equals(" ")) {//===Ayesha

					if (leaveType == "Medical Leave") {
						BigDecimal medicalLv = new BigDecimal(
								reqMedicalField.getValue());
						BigDecimal totalReqLeave = reqLeave.add(medicalLv);
						reqMedicalField.setValue(totalReqLeave.toString());
					} else if (leaveType == "Casual Leave"
							|| leaveType == "Casual Late Leave") {
						BigDecimal annualLv = new BigDecimal(
								reqCasualField.getValue());
						BigDecimal totalReqLeave = reqLeave.add(annualLv);
						reqCasualField.setValue(totalReqLeave.toString());
					} else if (leaveType == "Annual Leave") {
						BigDecimal annualLv = new BigDecimal(
								reqAnnualField.getValue());
						BigDecimal totalReqLeave = reqLeave.add(annualLv);
						reqAnnualField.setValue(totalReqLeave.toString());
					} else {
						BigDecimal otherLv = new BigDecimal(
								reqOtherField.getValue());
						BigDecimal totalOtherLeave = reqLeave.add(otherLv);
						reqOtherField.setValue(totalOtherLeave.toString());
					}
					
					//==============
					boolean result = CheckCapableLeave(leaveType);
					if (!result) {
						FDialog.warn(m_WindowNo, form, "Warning",
								"Can not take leave because of available leave limited.");
						return false;
					} else
						CheckBalAvailed();
					
					
					//================
				}
				// else {
				// reqOtherField.setValue(Integer.toString(leaveDay));
				// }
				/*
				boolean result = CheckCapableLeave("");
				if (!result) {
					FDialog.warn(m_WindowNo, form, "Warning",
							"Can not take leave because of available leave limited.");
					return false;
				} else
					CheckBalAvailed();
					*/
			}
			return true;

		} catch (Exception e) {
			return false;
		}
	}

	public void CheckBalAvailed() {
		try {
			BigDecimal balAvailAnnual = new BigDecimal(
					balAnnualField.getValue()).subtract(new BigDecimal(
					reqAnnualField.getValue()));
			BigDecimal balAvailMedical = new BigDecimal(
					balMedicalField.getValue()).subtract(new BigDecimal(
					reqMedicalField.getValue()));
			BigDecimal balAvailCasual = new BigDecimal(
					balCasualField.getValue()).subtract(new BigDecimal(
					reqCasualField.getValue()));
			BigDecimal balAvailTotal = (balAvailAnnual.add(balAvailMedical))
					.add(balAvailCasual);
			balAvailAnnualField.setValue(balAvailAnnual.toString());
			balAvailMedicalField.setValue(balAvailMedical.toString());
			balAvailCasualField.setValue(balAvailCasual.toString());
			balAvailOtherField.setValue("0");
			balAvailTotalField.setValue(balAvailTotal.toString());

		} catch (Exception e) {
		}
	}

	public boolean CheckCapableLeave(String leaveType) {
		boolean allow =true;
		try {

			BigDecimal balAnnual = new BigDecimal(balAnnualField.getValue());
			BigDecimal balMedical = new BigDecimal(balMedicalField.getValue());
			BigDecimal balCasual = new BigDecimal(balCasualField.getValue());
			// /BigDecimal balOther = new BigDecimal(balOtherField.getValue());

			BigDecimal reqAnnual = new BigDecimal(reqAnnualField.getValue());
			BigDecimal reqMedical = new BigDecimal(reqMedicalField.getValue());
			BigDecimal reqCasual = new BigDecimal(reqCasualField.getValue());
			// /BigDecimal reqOther = new BigDecimal(reqOtherField.getValue());

			/*
			if (balAnnual.compareTo(reqAnnual) == -1) 
				return false;
			
			else if (balMedical.compareTo(reqMedical) == -1) 
				return false;
						
			else if (balCasual.compareTo(reqCasual) == -1)
				return false;
				
			else if(balCasual.compareTo(Env.ZERO)>=0) 
				return false;
			
			// /else if(balOther.compareTo(reqOther) == -1)
			// /return false;
			else 
				//return true;
			*/
			if(leaveType.contains("Annual")) {
			if (balAnnual.compareTo(reqAnnual) == -1) {
				allow =false;
				//return false;
			}
			}
			
			if(leaveType.contains("Medical")) {
			if (balMedical.compareTo(reqMedical) == -1) {
				allow =false;
				//return false;
				}	
			}		
			/*else if (balCasual.compareTo(reqCasual) == -1)
				return false;
				*/
			if(leaveType.contains("Casual")) {
				/*if(balCasual.compareTo(Env.ZERO)>=0) {
					if (balCasual.compareTo(reqCasual) == -1) {
						allow =false;
						//return false;
					}
				}else {
					allow =false;
				}*/
				if (balCasual.compareTo(reqCasual) == -1)
					allow =false;
			}
			
				//return true;

		} catch (Exception e) {
			return false;
		}
		return allow;
	}

	private void Reset() {
		leaveNatureField.setSelectedIndex(0);
		leaveNatureFromHourField.setSelectedIndex(0);
		leaveNatureToHourField.setSelectedIndex(0);
		leaveNatureFromHourField.setEnabled(true);
		leaveNatureToHourField.setEnabled(true);
		leaveNatureFromHourField.setVisible(true);
		leaveNatureToHourField.setVisible(true);
		repLeaveDateField.setVisible(false);
		repLeaveDateLabel.setVisible(false);
		listLeaveNature = null;
		LPFField.setValue("");
		LPTField.setValue("");
		totalField.setValue("");
		repLeaveDateField.setValue("");
		purposeField.setValue("");
		leaveDay = new BigDecimal(0);
		updateIndex = -1;
		tempFromDate = null;
		tempToDate = null;
		tempRPLDate = null;

		addNew.setLabel("Add To List");
	}

	/**
	 * Set Trx
	 *
	 * @param trxName
	 *            transaction
	 */
	private String m_trxName = null;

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
	
	//--Ayesha for checking role amount of supervisor @ 01dec2020
	private MRole[] getRoles(int supervisor_id) {
		MRole[] m_roles = null;
		ArrayList<MRole> list = new ArrayList<MRole>();
		String sql = " SELECT * FROM AD_Role r WHERE r.IsActive='Y' AND r.AD_Role_ID in "
				+" (SELECT AD_Role_ID FROM AD_User_Roles ur WHERE   ur.IsActive='Y' AND ur.AD_User_ID="+supervisor_id+")";

		
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				
				pstmt = DB.prepareStatement (sql, null);
				rs = pstmt.executeQuery ();
				while (rs.next ())
					list.add (new MRole(Env.getCtx(), rs, get_TrxName()));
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
			//
			m_roles = new MRole[list.size()];
			list.toArray (m_roles);
			return m_roles;
		
	}
	private int getDoctype(String string) {

		int C_DocType_ID=0;
		String sql = " SELECT C_DocType_ID FROM C_DocType WHERE name = '"+string+"'";
		
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				
				pstmt = DB.prepareStatement (sql, null);
				rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					C_DocType_ID=rs.getInt(1);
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
			//
			
			return C_DocType_ID;
	}
	

	// ==for attachement
	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		if(m_attachment == null) {
			m_attachment = new MAttachment(Env.getCtx(), MLeaveApplication.Table_ID , 0, null); 
		}
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());
	}

	private byte[] getMediaData(Media media) {
		byte[] bytes = null;

		try {

			if (media.inMemory())
				bytes = media.isBinary() ? media.getByteData()
						: media.getStringData().getBytes(getCharset(media.getContentType()));
			else {
				InputStream is = media.getStreamData();
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				byte[] buf = new byte[1000];
				int byteread = 0;

				while ((byteread = is.read(buf)) != -1)
					baos.write(buf, 0, byteread);

				bytes = baos.toByteArray();
			}
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}

	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0)
					return cs;
			}
		}
		return "UTF-8";
	}

	//end
	
	/*
	 * by ayesha @29dec2025@
	 */
	private BigDecimal getOpeningAnnualLV() {
		Calendar calendar = Calendar.getInstance();
		int year = calendar.get(Calendar.YEAR);
		
		String openingALSql = "select opening_leave from t_hr_alhistory "
				+ " where c_year_id = (select c_year_id from c_year "
				+ "                  where fiscalyear::numeric= "+year+"  fetch first row only   )" 
				+ " and hr_employee_id = " + hr_employee_id + ""
						+ " fetch first row only  ";
		BigDecimal openingALAmt = DB.getSQLValueBD(get_TrxName(), openingALSql);
		if (openingALAmt == null)
			openingALAmt = Env.ZERO;
		return openingALAmt.setScale(1, BigDecimal.ROUND_HALF_UP);		
	}
	//end
		
}
