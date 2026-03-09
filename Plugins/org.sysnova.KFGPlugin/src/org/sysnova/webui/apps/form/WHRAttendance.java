package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MUser;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_Attendance;
import org.eevolution.model.X_HR_HOSwSummery;
import org.sysnova.webui.factory.HRAttendance;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Timebox;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.util.Callback;



public class WHRAttendance extends HRAttendance implements IFormController, EventListener<Event>,
		ValueChangeListener {
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WHRAttendance.class);
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Label orgLabel = new Label();
	private Label EmpLabel = new Label();
	private Label DateLabel = new Label();
	private Label DateLabel1 = new Label();
	private Label LeaveLabel = new Label();
	Panel parameterPanel = new Panel();
	private WSearchEditor bpartnerSearch = null;

	Row productColRow = null;
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Rows rows = null;
	Row row1 = null;
	Caption title1 = new Caption("Employee Attendance");

	private Textbox desig;
	private Textbox dept;
	private Textbox org;
	private Textbox ID;
	private Textbox remarks;
	private int HR_Employee_ID = 0;
	private int AD_Org_ID = 0;
	private int AD_Client_ID = 0;
	private String graceTime="0015";
	private String graceoutTime="0015";
	int totalWorkingHrs=8;

	private Label desigLabel = new Label();
	private Label deptLabel = new Label();
	private Label DOJLabel = new Label();
	private Label IDLabel = new Label();
	WDateEditor DOJ = new WDateEditor();

	WDateEditor EDate = new WDateEditor();
	WDateEditor EDate1 = new WDateEditor();
	Timestamp DateOfJ = null;
	Date CDate;
	Date ToDate1;
	
	String EmpValue = null;
	Timebox dateTimeField = new Timebox();
	Timebox dateTimeField1 = new Timebox();
	Panel EmpListPanel = new Panel();
	boolean isAtLeastOneSelected = false;
	Integer mintime = 0;
	Integer maxtime = 0;
	String time11 = null;
	String time12 = null;
	Trx trx = null;
	private String info = "";
	Checkbox cb;
	Checkbox cb1;
	Timestamp dminentry = null;

	boolean IsCommit = false;

	private VerticalBox selectionPanel = new VerticalBox();
    int login_user_ID=0;
    
    //=========ayesha@05mar2025@ for roster in manual attendence 
    WDateEditor REDate = new WDateEditor();
    Row rrow1 = null;
    //========= end ayesha@05mar2025@ for roster in manual attendence 

	public WHRAttendance() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		confirmPanel = new ConfirmPanel(true);
		try {
			dynParameter();
		} catch (Exception e) {

			log.log(Level.SEVERE, "", e);
		}
		// Top Selection Panel
		createSelectionPanel();
		// Center
		createMainPanel();
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == dateTimeField) {
			System.out.println("dateTimeField");
			System.out.println(dateTimeField.getValue());
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
			time11 = sdf.format(dateTimeField.getValue());
		}

		else if (source instanceof Checkbox) {
			Boolean state = cb.isChecked();
			if (state == true) {
				EDate1.setVisible(true);
				dateTimeField.setVisible(false);
				dateTimeField1.setVisible(false);
				tourOrPresent(HR_Employee_ID, CDate, state);
				
				//=========ayesha@05mar2025@ for roster in manual attendence 
				REDate.setValue(null);
			    REDate.setVisible(true);
			    rrow1.setVisible(false);
			    //end //=========ayesha@05mar2025@ for roster in manual attendence 

			} else {
				EDate1.setVisible(false);
				dateTimeField.setVisible(true);
				dateTimeField1.setVisible(true);
				tourOrPresent(HR_Employee_ID, CDate, state); // added by
																// Shyamal: to
																// check tour or
																// present for
																// same day
			}
			Boolean state1 = cb1.isChecked();
			if (state1 == true) {
				deleteentry(EmpValue, state);
			}
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (source == dateTimeField1) {
			System.out.println("dateTimeField1");
			System.out.println(dateTimeField1.getValue());
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
			time12 = sdf.format(dateTimeField1.getValue());
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

	}

	public void valueChange(ValueChangeEvent e) {
		Date Days;
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		// Object b=e.
		System.out.println("name::" + name);
		if (value == null) {
			HR_Employee_ID = 0;
		}
		if (((String) name).equals("HR_Employee_ID")) {
			if (value != null) {
				HR_Employee_ID = (Integer) value;

				if (HR_Employee_ID != 0) {
					// HR_Employee_ID = empid;
					
					if(login_user_ID  > 0) {
						MUser user = new MUser(Env.getCtx(), login_user_ID,null);
						String sql =" Select HR_Employee_ID from HR_Employee where C_BPartner_ID = "+user.getC_BPartner_ID()+" and isactive ='Y' ";
						int loginHR_Employee_ID = DB.getSQLValue(null, sql);
						
						if(loginHR_Employee_ID == HR_Employee_ID) {
							
							org.setValue("");
							ID.setValue("");
							dept.setValue("");
							DOJ.setValue("");
							desig.setValue("");
							grpSelectProd.setVisible(false);
							
							FDialog.error(m_WindowNo, form, "Error","Self Entry Not Allowed.");
							return;				
						}
						
					}	
					
					getinfo(HR_Employee_ID);
					// t(HR_Employee_ID);
					
					//=========ayesha@05mar2025@ for roster in manual attendence 
					REDate.setValue(null);
				    REDate.setVisible(true);
				    rrow1.setVisible(false);
				    //end //=========ayesha@05mar2025@ for roster in manual attendence 
				}
			} else {
				org.setValue("");
				ID.setValue("");
				dept.setValue("");
				DOJ.setValue("");
				desig.setValue("");
				grpSelectProd.setVisible(false);

				//=========ayesha@05mar2025@ for roster in manual attendence 
				REDate.setValue(null);
			    REDate.setVisible(true);
			    rrow1.setVisible(false);
			    //end //=========ayesha@05mar2025@ for roster in manual attendence 
			}

		} else if (((String) name).equals("Date")) {
			if (value != null) {
				CDate = (Date) value;
				GetPresentInfo(HR_Employee_ID, CDate);
			}
			if (ToDate1 != null && CDate != null) {
				GetPresentInfo1(HR_Employee_ID, CDate, ToDate1);

			}

		} else if (((String) name).equals("Date1")) {
			ToDate1 = (Date) value;
			if (ToDate1 != null && CDate != null) {
				GetPresentInfo1(HR_Employee_ID, CDate, ToDate1);

			}

		}
	}


	private void dynParameter() throws Exception {
        login_user_ID=Env.getAD_User_ID(Env.getCtx());
		Properties ctx = Env.getCtx();
		// /added by shyamal: payroll Employee column of Employee table
		String sqlcol = "select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID = DB.getSQLValue(get_TrxName(), sqlcol);
		// end shyamal

		int AD_Column_ID = columnID; // /1000255; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0,
				AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("HR_Employee_ID", true, false, true,
				lookupBP);
		bpartnerSearch.addValueChangeListener(this);

		// EDate1 = new WDateEditor("Date1", "Date1", true, false, true);
		EDate1 = new WDateEditor("Date1", false, false, true, "Date From");

		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
	}

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		// locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgLabel.setText("Organization");
		EmpLabel.setValue("Employee");

		// Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		// row1.appendChild(orgField.getComponent());

		// row1.appendChild(EmpLabel.rightAlign());
		// EmpField.setStyle("width:200px");
		row1.appendCellChild(EmpLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),1);

		row1.appendCellChild(orgLabel,1);
		org = new Textbox();
		org.setValue("");
		org.setReadonly(true);
		row1.appendCellChild(org,1);

		row1 = rows.newRow();
		desigLabel.setValue("Designation");
		desig = new Textbox();
		desig.setValue("");
		desig.setReadonly(true);
		row1.appendCellChild(desigLabel,1);
		row1.appendCellChild(desig,1);

		deptLabel.setValue("Dept");
		dept = new Textbox();
		dept.setValue("");
		dept.setReadonly(true);
		row1.appendCellChild(deptLabel,1);
		row1.appendCellChild(dept,1);

		row1 = rows.newRow();
		DOJLabel.setValue("DOJ");
		row1.appendCellChild(DOJLabel,1);
		DOJ.setReadWrite(false);
		row1.appendCellChild(DOJ.getComponent(),1);

		IDLabel.setValue("ID");
		ID = new Textbox();
		ID.setValue("");
		ID.setReadonly(true);
		row1.appendCellChild(IDLabel,1);
		row1.appendCellChild(ID,1);

		row1 = rows.newRow();
		DateLabel.setValue("From Date");
		row1.appendCellChild(DateLabel,1);
		EDate.setReadWrite(false);
		row1.appendCellChild(EDate.getComponent(),1);
		EDate.addValueChangeListener(this);

		DateLabel1.setValue("To Date");
		row1.appendCellChild(DateLabel1,1);
		// EDate1.setReadWrite(false);
		EDate1.setVisible(false);
		row1.appendCellChild(EDate1.getComponent(),1);
		EDate1.addValueChangeListener(this);

		//=========ayesha@05mar2025@ for roster in manual attendence 
		rrow1 = rows.newRow();
		Label t = new Label("Roster End Date");
		// t.setStyle("font-weight:bold");
		rrow1.appendCellChild(t,1);
		REDate.setVisible(false);
		rrow1.appendCellChild(REDate.getComponent(),1);
		REDate.addValueChangeListener(this);
		rrow1.setVisible(false);
		//end
		
		row1 = rows.newRow();

		t = new Label("In Time");
		// t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);

		String t11 = "2013-05-28 09:00:0.0";
		Timestamp ts = Timestamp.valueOf(t11);
		dateTimeField = new Timebox();
		dateTimeField.setValue(ts);
		// dateTimeField.setStyle("font-weight:bold");
		row1.appendCellChild(dateTimeField,1);
		dateTimeField.setVisible(false);
		dateTimeField.addEventListener(Events.ON_CHANGE, this);
		ZKUpdateUtil.setWidth(dateTimeField, "50%");

		t = new Label("Exit Time");
		// t.setStyle("font-weight:bold");
		row1.appendCellChild(t,1);

		String t1 = "2013-05-28 17:00:0.0";
		Timestamp ts1 = Timestamp.valueOf(t1);
		dateTimeField1 = new Timebox();
		// dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setValue(ts1);
		// dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setVisible(false);
		dateTimeField1.addEventListener(Events.ON_CHANGE, this);
		row1.appendCellChild(dateTimeField1,1);
		ZKUpdateUtil.setWidth(dateTimeField1, "50%");

		// grpSelectionPanel.appendChild(selectionPanel);

		// mainLayout
		// Enabled in ActionPerformed

		row1 = rows.newRow();
		t = new Label("Tour");
		// t.setStyle("font-weight:bold");

		// t=new Label("Remarks");
		row1.appendCellChild(t,1);

		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		cb.setVisible(false);
		row1.appendCellChild(cb,1);

		t = new Label("Remarks");
		row1.appendCellChild(t,1);
		remarks = new Textbox();
		remarks.setValue("");
		row1.appendCellChild(remarks,1);

		row1 = rows.newRow();
		t = new Label("Delete");
		row1.appendCellChild(t,1);

		cb1 = new Checkbox();
		cb1.setSelected(false);
		cb1.setEnabled(true);
		cb1.addActionListener(this);
		cb1.setVisible(false);
		row1.appendCellChild(cb1,1);

		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		form.appendChild(grpSelectionPanel);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		grpSelectProd.getChildren().clear();


	} // createMainPanel

	private void getinfo(Integer empid) {
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		sql = new StringBuffer("");

		sql.append("Select"
				+ " dept.name as dept,org.name as org,emp.startdate as doj,"
				+ " job.name as desig,emp.value as id,emp.ad_org_id"
				+ " from"
				+ " hr_employee as emp"
				+ " left join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)"
				+ " left join ad_org as org on (org.ad_org_id = emp.ad_org_id)"
				+ " left join hr_job as job on (job.hr_job_id = emp.hr_job_id)"
				+ " where" + " emp.hr_employee_id = " + empid
				+ " and emp.isactive = 'Y'");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"
				+ sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				org.setValue(rs.getString(2));
				dept.setValue(rs.getString(1));
				DOJ.setValue(rs.getTimestamp(3));
				desig.setValue(rs.getString(4));
				ID.setValue(rs.getString(5));
				DateOfJ = rs.getTimestamp(3);
				AD_Org_ID = rs.getInt(6);
				EDate.setReadWrite(true);

				// EDate1.setReadWrite(true);
			} else {
				FDialog.error(m_WindowNo, form, "Warning", "No Employee Found");
				return;
			}
		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}

	}
//=========ayesha@05mar2025@ for roster in manual attendence 
	boolean rosterexist= false;
	int sftTime=0;
    int sftLateTime1=0;
    int sftLateTime2=0;
    int sftLateTime3=0;
//end //=========ayesha@05mar2025@ for roster in manual attendence 
	private void GetPresentInfo(int HR_Employee_ID, Date CheckDate) {
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		PreparedStatement pstmt1 = null;
		ResultSet rs = null;
		ResultSet rs1 = null;
		ResultSet rs2 = null;
		String name = getDayName(CDate, Locale.US);
		Boolean present = false;
		Boolean tour = false;
		Time intime = null;
		Time outtime = null;
		Boolean value_exist = false;

		sql.append("Select value from HR_Employee where HR_Employee_ID = "
				+ HR_Employee_ID);
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				EmpValue = rs.getString(1);
			}

			if (rs != null)
				rs.close();
			pstmt.close();

		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}

		if (EmpValue != null) {
			
			//=========ayesha@05mar2025@ for roster in manual attendence 
			rosterexist= false;
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
            String date = sdf1.format(CheckDate);
			rosterexist=rosterExist(EmpValue,date );
			//end
			
			sql = new StringBuffer("");
			sql.append("select late from HR_HOSwSummery where work_no = '"
					+ EmpValue
					+ "' "
					+ " and '"
					+ CheckDate
					);
			if(rosterexist) { //=========ayesha@05mar2025@ for roster in manual attendence 
				sql.append( "' between trunc(minentry) and trunc(minentry) and (late not like '%L%') ");
			}else {
				sql.append( "' between trunc(minentry) and trunc(maxentry) and (late not like '%L%') ");
			}
			sql.append( "");
			System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
			try {
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs1 = pstmt.executeQuery();
				if (rs1 != null) {
					while (rs1.next()) {
						value_exist = true;

						String status = rs1.getString(1);

						if (status.equalsIgnoreCase("Yes")
								|| status.equalsIgnoreCase("No")) {

							present = true;
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
							EDate1.setVisible(false);
							cb.setVisible(true);
							cb1.setVisible(true);
							confirmPanel.setEnabled("Ok", true);
							// //////////////////Apr29//////////////////

							sql = new StringBuffer("");
							sql.append("select late,cast(minentry as date) as mindate,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime,remarks"
									+ " , maxentry " //=========ayesha@05mar2025@ for roster in manual attendence 
									+ " from HR_HOSwSummery where work_no = '"
									+ EmpValue
									+ "' "
									+ " and '"
									+ CheckDate
									);
							if(rosterexist) { //=========ayesha@05mar2025@ for roster in manual attendence 
								sql.append( "' between trunc(minentry) and trunc(minentry) ");
							}else {
								sql.append( "' between trunc(minentry) and trunc(maxentry) " );
							}
							sql.append( " and (late like '%Yes%' or late like '%No%')");
							
							System.out.println("sql.toString()$$$$$$$$$$$$::"
									+ sql.toString());
							pstmt1 = DB.prepareStatement(sql.toString(),
									get_TrxName());
							try {
								rs2 = pstmt1.executeQuery();
								if (rs2.next()) {
									// EDate.setValue(rs2.getDate(1));
									intime = rs2.getTime(3);
									outtime = rs2.getTime(4);
									dateTimeField.setValue(rs2.getTime(3));
									dateTimeField1.setValue(rs2.getTime(4));
									if (rs2.getString(5) != null)
										remarks.setValue(rs2.getString(5));
									
									//=========ayesha@05mar2025@ for roster in manual attendence 
									if(rosterexist) {
										REDate.setValue(rs2.getTimestamp(6));
									    REDate.setVisible(true);
									    rrow1.setVisible(true);
									}
									//========= end ayesha@05mar2025@ for roster in manual attendence 
								}
								pstmt1.close();
								rs2.close();
							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
							// FDialog.error(m_WindowNo, form, "Warning",
							// "Employee Is Already Present");
							return;
						}
						
						else if (status.contains("Tour")) {
							// FDialog.error(m_WindowNo, form, "Warning",
							// "Employee Is In Tour");
							// return;
							EDate1.setReadWrite(false);
							EDate.setReadWrite(false);
							confirmPanel.setEnabled("Ok", true);
							EDate1.setVisible(true);
							cb.setVisible(true);
							cb.setSelected(true);
							cb1.setVisible(true);
							PreparedStatement pstmt2 = null;
							sql = new StringBuffer("");
							sql.append("select trunc(maxentry) as maxentry,trunc(minentry) as minentry,remarks,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime "
									+ " from hr_hoswsummery where"
									+ " '"
									+ CheckDate
									+ "' between trunc(minentry) and trunc(maxentry)"
									+ " and work_no = '"
									+ EmpValue
									+ "' and late like '%Tour%'"); // and late
																	// like
																	// '%Tour%'
																	// added by
																	// shyamal
							System.out.println("sql.toString()$$$$$$$$$$$$::"
									+ sql.toString());
							try {
								pstmt2 = DB.prepareStatement(sql.toString(),
										get_TrxName());
								ResultSet rs3 = pstmt2.executeQuery();
								if (rs3.next()) {
									// dateTimeField.setValue(rs3.getTime(1));
									EDate1.setValue(rs3.getTimestamp(1));
									if (rs3.getString(3) != null)
										remarks.setValue(rs3.getString(3));

									// /added by shyamal: if start and end date
									// is same then enable time field otherwise
									// not
									if (CheckDate.compareTo((rs3.getDate(2))) == 0) {
										dateTimeField.setVisible(true);
										dateTimeField1.setVisible(true);
										dateTimeField.setValue(rs3.getTime(4));
										dateTimeField1.setValue(rs3.getTime(5));
									} else {
										dateTimeField.setVisible(false);
										dateTimeField1.setVisible(false);
									}
									// end

								}
								rs3.close();
								pstmt2.close();

							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
							return;

						} else {
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
							cb.setVisible(true);
							cb1.setVisible(true);
							confirmPanel.setEnabled("Ok", true);
							// //////////////////Apr29//////////////////

							sql = new StringBuffer("");
							sql.append("select late,cast(minentry as date) as mindate,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime,remarks, "
									+ " substring((cast(maxentry as time)-cast(minentry as time))::varchar,1,2)::int "
									+ " from HR_HOSwSummery where work_no = '"
									+ EmpValue
									+ "' "
									+ " and '"
									+ CheckDate
									+ "' between trunc(minentry) and trunc(maxentry)");
							System.out.println("sql.toString()$$$$$$$$$$$$::"
									+ sql.toString());
							pstmt1 = DB.prepareStatement(sql.toString(),
									get_TrxName());
							try {
								rs2 = pstmt1.executeQuery();
								if (rs2.next()) {
									// EDate.setValue(rs2.getDate(1));
									dateTimeField.setValue(rs2.getTime(3));
									dateTimeField1.setValue(rs2.getTime(4));
									if (rs2.getString(5) != null)
										remarks.setValue(rs2.getString(5));
								
									
								}
								pstmt1.close();
								rs2.close();

							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
							// FDialog.error(m_WindowNo, form, "Warning",
							// "Employee Is Already Present");
							// return;
						}
					}

				}
				if (value_exist == false) {

					String t11 = "2013-05-28 09:00:0.0";
					Timestamp ts = Timestamp.valueOf(t11);
					// dateTimeField = new Timebox();
					dateTimeField.setValue(ts);

					String t1 = "2013-05-28 17:00:0.0";
					Timestamp ts1 = Timestamp.valueOf(t1);
					// dateTimeField1 = new Timebox();
					// dateTimeField1.setStyle("font-weight:bold");
					dateTimeField1.setValue(ts1);

					dateTimeField.setVisible(true);
					dateTimeField1.setVisible(true);
					cb.setSelected(false);
					EDate1.setVisible(false);
					cb.setVisible(true);
					cb1.setVisible(false);
					confirmPanel.setEnabled("Ok", true);
					// addDisplay();
					
					
					//=========ayesha@05mar2025@ for roster in manual attendence 
					REDate.setValue(null);
				    REDate.setVisible(true);
				    rrow1.setVisible(false);
					sftTime=0;
				    sftLateTime1=0;
				    sftLateTime2=0;
				    sftLateTime3=0;
				    
					if(rosterexist)
					{
						rosterDetails(EmpValue, date);
						
						if(shiftStartTime != null) { 
						
						String startDate = date.concat(" "+shiftStartTime);
						String endDate  = date.concat(" "+shiftEndTime);
						SimpleDateFormat shiftdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						
						
						try {
							java.util.Date startDate1 = shiftdf.parse(startDate);
							java.util.Date endDate1 = shiftdf.parse(endDate);
							
						    Timestamp shiftStartDate = Timestamp.valueOf(shiftdf.format(startDate1));
						    Timestamp shiftEndDate = Timestamp.valueOf(shiftdf.format(endDate1));
						    				        
						    long l1=shiftStartDate.getTime()-(3600000); // 1 hour  3600000 ms (in time)
						    long l2=shiftStartDate.getTime()+(46800000); // 13 hours 46800000 ms // 11 hour  39600000 ms (out time) @24oct2024@ayesha@
						    
						    Timestamp shiftStartDate1 = new Timestamp(l1);
						    Timestamp shiftEndDate1 = new Timestamp(l2);
						    
						    SimpleDateFormat sftTF = new SimpleDateFormat("HHmmss");
						    String sftStartTime=sftTF.format(shiftStartDate);
						    
						    sftTime=Integer.parseInt(sftStartTime);
						    sftLateTime1=sftTime+Integer.parseInt("010059");
						    sftLateTime2=sftTime+Integer.parseInt("020059");
						    sftLateTime3=sftTime+Integer.parseInt("030059");
						    
						    if(shiftStartTime_t.after(shiftEndTime_t)) {
						    	dateTimeField.setValue(shiftStartTime_t);
								dateTimeField1.setValue(shiftEndTime_t);
								
								//EDate1 set next time
								Calendar calendar = Calendar.getInstance();
							    calendar.setTime(CheckDate);
							    calendar.add(Calendar.DATE, 1);
							    Date tomorrow = calendar.getTime();
							    Timestamp ts_next=new Timestamp(tomorrow.getTime());
							    REDate.setValue(ts_next);
							    REDate.setVisible(true);
							    rrow1.setVisible(true);
						    }
						    
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						}
					    dateTimeField.setVisible(true);
						dateTimeField1.setVisible(true);
						
					}
					

				}

			} catch (SQLException e) {

				log.log(Level.SEVERE, "", e);
			}

		}

	}

	private void GetPresentInfo1(int HR_Employee_ID, Date FromDate, Date ToDate) {
		// added by shyamal 25-06-14: If tour start and end date is same then
		// there is a option to set time either 0.5 or full day tour
		if (FromDate.compareTo(ToDate) == 0) {
			dateTimeField.setVisible(true);
			dateTimeField1.setVisible(true);
		} else {
			dateTimeField.setVisible(false);
			dateTimeField1.setVisible(false);
		}
		// end

		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		// PreparedStatement pstmt1 = null;
		ResultSet rs = null;
		ResultSet rs1 = null;
		// ResultSet rs2 = null;

		sql.append("Select value from HR_Employee where HR_Employee_ID = "
				+ HR_Employee_ID);
		System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				EmpValue = rs.getString(1);
			}

			if (rs != null)
				rs.close();
			pstmt.close();

		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}

		if (EmpValue != null) {
			sql = new StringBuffer("");
			sql.append("select late from HR_HOSwSummery where work_no = '"
					+ EmpValue + "' " + " and trunc(minentry)  between '"
					+ FromDate + "' and '" + ToDate + "'");
			System.out.println("sql.toString()$$$$$$$$$$$$::" + sql.toString());
			try {
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs1 = pstmt.executeQuery();
				if (rs1.next()) {
					String status = rs1.getString(1);

					if (status.equalsIgnoreCase("Yes")
							|| status.equalsIgnoreCase("No")) {
						// FDialog.error(m_WindowNo, form, "Warning",
						// "Employee Is Already Present");
						// return;
					} else if (status.contains("LV") || status.contains("MAL")) {
						FDialog.error(m_WindowNo, form, "Warning",
								"Employee Is In Leave");
						return;

					} else if (status.contains("Tour")) {
						// FDialog.error(m_WindowNo, form, "Warning",
						// "Employee Is In Tour");
						// return;

					} else {

						FDialog.error(m_WindowNo, form, "Warning",
								"Employee Is Already Present");
						return;
					}

				}

			} catch (SQLException e) {

				log.log(Level.SEVERE, "", e);
			}

		}

	}

	private void addDisplay() {

		productRow = productRows.newRow();

		// Checkbox cb = new Checkbox();
		// cb.setSelected(false);
		// cb.setEnabled(true);
		// cb.addActionListener(this);
		// //m_selectionList.add(cb);
		// cb.addActionListener(this);
		// productRow.appendChild(cb);

		String t = "2013-05-28 09:00:0.0";
		Timestamp ts = Timestamp.valueOf(t);
		dateTimeField = new Timebox();
		dateTimeField.setValue(ts);
		dateTimeField.setStyle("font-weight:bold");
		productRow.appendCellChild(dateTimeField,1);
		dateTimeField.setReadonly(false);
		dateTimeField.addEventListener(Events.ON_CHANGE, this);

		String t1 = "2013-05-28 05:00:0.0";
		Timestamp ts1 = Timestamp.valueOf(t1);
		dateTimeField1 = new Timebox();
		dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setValue(ts1);
		dateTimeField1.setStyle("font-weight:bold");
		dateTimeField1.setReadonly(false);
		dateTimeField1.addEventListener(Events.ON_CHANGE, this);
		productRow.appendCellChild(dateTimeField1,1);

		// String s= "";
		// Label status = new Label(s);
		// productRow.appendChild(status);

		confirmPanel.setEnabled("Ok", true);

	}

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	}

	private void isCheck() {
		
		
		//==================== by ayesha
		if(login_user_ID  > 0) {
			MUser user = new MUser(Env.getCtx(), login_user_ID,null);
			String sql =" Select HR_Employee_ID from HR_Employee where C_BPartner_ID = "+user.getC_BPartner_ID()+" and isactive ='Y' ";
			int loginHR_Employee_ID = DB.getSQLValue(null, sql);
			
			if(loginHR_Employee_ID == HR_Employee_ID) {
				FDialog.error(m_WindowNo, form, "Error","Self Entry Not Allowed.");
				return;				
			}
			
		}	
		//==================
		
		/*
		 * by ayesha salary processed checking @by ayesha @18jun2023
		 */
		//================= processed date checking
		PreparedStatement pstmt=null;
		Timestamp datefrom = (Timestamp) EDate.getValue();
		String sql1 = "select * from hr_attendance where hr_period_id in "
				+ "(select hr_period_id from hr_period "
				+ "where ad_client_id = '"
				+ Env.getAD_Client_ID(Env.getCtx())
				+ "' and '"
				+ datefrom
				+ "' between startdate and enddate "
				+ " and (periodno between 1 and 12) "
				+ ")"
				+ " and processed='Y' and hr_employee_id='"
				+ HR_Employee_ID + "' ";
		System.out.println("sql ::: " + sql1);
		try {
			pstmt = DB.prepareStatement(sql1,
					get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				FDialog.error(m_WindowNo, form, "Error","Salary Processed!!! Can not apply for previous month.");
				return;	
			}
			rs.close();
			pstmt.close();

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql1.toString(), e);
			FDialog.error(m_WindowNo, form, "Error",""+e.getMessage());
			return;	
		}		
		//end 
		
				
		Boolean state = cb.isChecked();
		if (state == true) {

			Date DateTo = (Date) EDate1.getValue();

			if (DateTo == null) {
				FDialog.info(m_WindowNo, form, "Message",
						"Plz enter the To Date");
				return;
			}

			final long DAY_IN_MILLIS = 1000 * 60 * 60 * 24;

			int diffInDays = (int) ((DateTo.getTime() - CDate.getTime()) / DAY_IN_MILLIS);

			// long diff = Math.abs(DateTo.getTime() - CDate.getTime());
			System.out.println("diff" + diffInDays);
			if (diffInDays < 0) {
				FDialog.info(m_WindowNo, form, "Message",
						"To Date will Must Be greater Than From Date");
				return;

			}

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
							// TODO: handle exception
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
		IsCommit = true;
		String Des = null;
		StringBuffer sql = new StringBuffer("");
		String name = getDayName(CDate, Locale.US);
		System.out.println(name);
		String sminentry = null;
		String smaxentry = null;
		String smaxentryWithTime = null;
		java.sql.Date DateTo1 = null;
		// ResultSet rset3=null;
		PreparedStatement stmt = null;
		// ResultSet rset4=null;
		ResultSet rset = null;
		BigDecimal point = Env.ZERO;
		System.out.println(dateTimeField.getValue());
		String remark = null;
		Timestamp minentry = null;
		Timestamp maxentry = null;
		java.sql.Date cdate1 = null;

		remark = remarks.getValue();
		Boolean state = cb.isChecked();

		if (time11 == null) {
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			time11 = dateFormat.format(dateTimeField.getValue());
		}

		if (time12 == null) {
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			time12 = dateFormat.format(dateTimeField1.getValue());
		}

		cdate1 = new java.sql.Date(CDate.getTime());
		System.out.println(cdate1);

		Date DateTo = (Date) EDate1.getValue();
		if (DateTo != null) {
			DateTo1 = new java.sql.Date(DateTo.getTime());
		}

		if (state == true) {
			sminentry = cdate1.toString() + " " + time11;
			smaxentry = DateTo1.toString() + " " + time12;
			// /smaxentryWithTime = cdate1.toString() + " " + time12;
		} else {
			sminentry = cdate1.toString() + " " + time11;
			smaxentry = cdate1.toString() + " " + time12;

		}

		minentry = Timestamp.valueOf(sminentry);
		maxentry = Timestamp.valueOf(smaxentry);

		if (state == true) {
			int a = 0;
			long oneDayMilSec = 86400000;

			Des = "Tour";

			long startDateMilSec = minentry.getTime();
			long endDateMilSec = maxentry.getTime();

			try {
				String info = "";
				boolean result = false;
				trx = null;
				trx = Trx.get(Trx.createTrxName("WHAttendTour"), true);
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
					FDialog.info(m_WindowNo, form, info + "<br>"
							+ "Order Not Save");
					return;
				}
				if (trx.isActive()) {
					for (long d = startDateMilSec; d <= endDateMilSec; d = d
							+ oneDayMilSec) {
						System.out.println(new Date(startDateMilSec));
						java.util.Date cdate2 = new Date(d);
						SimpleDateFormat sdf1 = new SimpleDateFormat(
								"yyyy-MM-dd");
						String datestr = sdf1.format(cdate2);
						smaxentryWithTime = datestr.toString() + " " + time12;
						SimpleDateFormat formatter = new SimpleDateFormat(
								"yyyy-MM-dd");
						cdate2 = (Date) formatter.parse(datestr);
						String minDt = datestr.toString() + " " + time11;

						/* calculate friday and alter saturday */
						Calendar calendar = Calendar.getInstance();
						calendar.setTime(cdate2);
						Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);

						Integer week_of_mnt = calendar
								.get(Calendar.DAY_OF_WEEK_IN_MONTH);

						PreparedStatement pstmt2 = null;

						// /////////////////////////For
						// holiday/////////////////////////////
						// PreparedStatement pstmt2=null;
						sql = new StringBuffer("");
						sql.append(" select name as hday,date1,to_char(date1, 'day') as day"
								+ " from c_nonbusinessday"
								+ " where (trunc(date1) between '"
								+ datestr
								+ "' and '" + datestr + "')");

						System.out.println("Holiday Count:" + sql);
						try {
							rset = null;
							pstmt2 = DB.prepareStatement(sql.toString(),
									get_TrxName());
							rset = pstmt2.executeQuery();
							if (rset.next()) {
								long timeDifference = maxentry.getHours()
										- minentry.getHours();
								Des = String.valueOf(timeDifference);
							} else {
								if ((day_of_wk == 6)
										|| ((day_of_wk == 7 && week_of_mnt != 1) && (day_of_wk == 7 && week_of_mnt != 3))) {
									Des = "8";
								} else {
									Des = "Tour";
								}
							}

							rset.close();
							pstmt2.close();
						} catch (SQLException e1) {

							log.log(Level.SEVERE, "", e1);
							rset.close();
							pstmt2.close();
							IsCommit = false;
						}

						String date2 = datestr.concat("");

						String sqld = null;

						sqld = "Select HR_HOSwSummery_id from HR_HOSwSummery where work_no= '"
								+ EmpValue
								+ "'"
								+ "  and trunc(minentry) = '"
								+ datestr + "'" +
								// "  and trunc(minentry) between '"+minentry+"' and '"+maxentry+"'"
								// +
								"  and late like '%Tour%'";

						stmt = null;
						int HR_HOSwSummery_id = 0;
						try {
							rset = null;
							stmt = null;
							boolean rsDelete = true;
							stmt = DB.prepareStatement(sqld, get_TrxName());
							rset = stmt.executeQuery();
							if (rset.next()) {
								HR_HOSwSummery_id = rset.getInt(1);
							}
							rset.close();
							stmt.close();
							if (HR_HOSwSummery_id > 0) {
															
								String sqldsummery = null;
								int del=-1;
								sqldsummery = "delete from HR_HOSwSummery where HR_HOSwSummery_id= " + HR_HOSwSummery_id;

								PreparedStatement stmt1 = null;
								try {
									stmt1 = DB.prepareStatement(sqldsummery, get_TrxName());
									del = stmt1.executeUpdate();
									stmt1.close();
									stmt1 = null;
								} catch (SQLException e1) {
									log.log(Level.SEVERE, "", e1);
								}
								if (del <= 0) {
									rsDelete=false;
								}
								
								//+==================Ayesha 29/06/2020
															
							}
							if (rsDelete && IsCommit) {
								
								/*
								PreparedStatement sql2 = DB
										.prepareStatement(
												"insert into HR_HOSwSummery(work_no,minentry,maxentry,late,point,remarks,createdby,updatedby) values('"
														+ EmpValue
														+ "','"
														+ minDt
														+ "','"
														+ smaxentryWithTime
														+ "','"
														+ Des
														+ "','"
														+ point
														+ "','"
														+ remark + "','"+login_user_ID+"','"+login_user_ID+"') ",
												get_TrxName());
								int rslt = sql2.executeUpdate();
								if (rslt != 1) {
									IsCommit = false;
								}
								*/
								
								Timestamp minDt_t =  Timestamp.valueOf(minDt);
								Timestamp smaxentryWithTime_t =  Timestamp.valueOf(smaxentryWithTime);

								X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
								    hosw.setWorkNo(EmpValue);
								    hosw.setMinentry(minDt_t);
								  	hosw.setMaxentry(smaxentryWithTime_t);
								    hosw.setLate(Des);
								    hosw.setPoint(point);
								    hosw.setRemakrs(remark);
								    if(!hosw.save()) {
								    	IsCommit=false; 
								    }
																							
								if (IsCommit) {
									Update_HRAttenndance(EmpValue, minentry);
									IsCommit = true;
								} else {
									FDialog.info(m_WindowNo, form, "Message",
											"Attendance is not Created");
									SessionManager.getAppDesktop()
											.closeActiveWindow();

								}

							} else {
								IsCommit = false;
								info = info
										+ " Could not save Attendance information.";
							}
						} catch (Exception e) {
							try {
								IsCommit = false;
								trx.rollback();
								info = "Transaction Rolled Back.Could not save.";
								FDialog.error(m_WindowNo, form, "Message", info
										+ e.getMessage());
								if (rset != null) {
									rset.close();
								}
								if (stmt != null) {
									stmt.close();
								}
							} catch (Exception e1) {
								System.out.println("trx Rollback Excep"
										+ e1.getMessage());
								IsCommit = false;
							}
							System.out.println("trx Rollback Excep"
									+ e.getMessage());
						}
					}

					if (IsCommit) {
						trx.commit();
						info = "Attendance Created AND Save Successfully";
						FDialog.info(m_WindowNo, form, "Message", info);

						// FDialog.info(m_WindowNo, form,
						// "Message","Attendance Created");
						SessionManager.getAppDesktop().closeActiveWindow();
						// info = "Save Successfully";
						// FDialog.error(m_WindowNo, form, "Message", info);
					} else {
						System.out
								.println(":========Transaction rollbacking start=============");
						try {
							trx.rollback();
							info = info
									+ "Transaction Rolled Back.Could not save.";
							FDialog.error(m_WindowNo, form, "Message", info);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep"
									+ e1.getMessage());
						} finally {
							if (trx != null) {
								trx.close();
								trx = null;
							}
						}
					}
				}

			}

			catch (Exception e) {
				try {
					trx.rollback();
					info = "Transaction Rolled Back.Could not save.";
					FDialog.error(m_WindowNo, form, "Message",
							info + e.getMessage());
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
		} else {
			try {
				StringBuffer sql11 = new StringBuffer("");

				String info = "";

				trx = null;
				trx = Trx.get(Trx.createTrxName("WHAttend"), true);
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
					FDialog.info(m_WindowNo, form, info + "<br>"
							+ "Order Not Save");
					return;
				}
				if (trx.isActive()) {
					
					//=========ayesha@05mar2025@ for roster in manual attendence 
					if(rosterexist && REDate.getValue() != null && !cb.isSelected() ) {
						DateTo = (Date) REDate.getValue();
						java.sql.Date cdate = new java.sql.Date(DateTo.getTime());
						smaxentry = cdate.toString() + " " + time12;
						maxentry = Timestamp.valueOf(smaxentry);
					}
					//========= end ayesha@05mar2025@ for roster in manual attendence 
					
					SimpleDateFormat formatter = new SimpleDateFormat(
							"yyyy-MM-dd HHmmss");
					StringTokenizer strt = new StringTokenizer(
							formatter.format(minentry), " ");
					while (strt.hasMoreTokens()) {
						String date11 = strt.nextToken();
						time11 = strt.nextToken();
						mintime = Integer.parseInt(time11);
						System.out.println("mintime" + mintime);

					}
					StringTokenizer end = new StringTokenizer(
							formatter.format(maxentry), " ");
					while (end.hasMoreTokens()) {
						String date12 = end.nextToken();
						time12 = end.nextToken();
						maxtime = Integer.parseInt(time12);
						System.out.println("maxtime" + maxtime);

					}

					Calendar calendar = Calendar.getInstance();
					calendar.setTime(minentry);
					System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
					Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
					System.out.println("day ok wk" + day_of_wk);
					// /////////////////////For 1st & 2nd half
					// Leave////////////////////////
					String sqld1 = "select description from hr_history where cast(servicedate as date) = '"
							+ cdate1
							+ "' and leavetaken = .5 and processed = 'Y' and description is not null"
							+ " AND (LeaveType like '%LV%' or LeaveType like '%MAL%' or LeaveType like '%OL%' )  and hr_employee_id=(select hr_employee_id from hr_employee where value='"
							+ EmpValue + "')"; // hr_employee_id added by
												// shyamal

					try {
						stmt = null;
						rset = null;
						stmt = DB.prepareStatement(sqld1, get_TrxName());
						rset = stmt.executeQuery();
						while (rset.next()) {
							String description = rset.getString(1);
							if (description != null) {
								if (description.startsWith("1")) {
									day_of_wk = 7;
								}
								if (description.startsWith("2")) {
									day_of_wk = 1;
								}
							}
						}

						rset.next();
						stmt.close();
						rset.close();
					} catch (SQLException e1) {

						log.log(Level.SEVERE, "", e1);
						if (rset != null)
							rset.close();
						if (stmt != null)
							stmt.close();
					}

					String entryTime = mintime.toString();
					String entryTime1 = entryTime.substring(0,
							entryTime.length() - 2);
					
					String entryMin1 = entryTime.substring(0, 4);
					String testentrymin1 = entryTime1.substring(entryTime1.length() - 2);
					Integer inmin1 = Integer.parseInt(testentrymin1);
					
					String outTime = maxtime.toString();
					String outTime1 = outTime.substring(0,
							outTime.length() - 2);
					
					String testoutmin1 = outTime1.substring(outTime1.length() - 2);
					Integer outmin1 = Integer.parseInt(testoutmin1);
					
					Integer actualEntryTime = Integer.parseInt(entryTime1);
					Integer actualOutTime = Integer.parseInt(outTime1);

					Integer week_of_mnt = calendar
							.get(Calendar.DAY_OF_WEEK_IN_MONTH);
					

					
					if ((day_of_wk != 6)
							&& (((day_of_wk == 7 && week_of_mnt == 1) || (day_of_wk == 7 && week_of_mnt == 3)) || (day_of_wk == 1
									|| day_of_wk == 2
									|| day_of_wk == 3
									|| day_of_wk == 4 || day_of_wk == 5))) {
						String employeeInTime = "select ((substring((intime::varchar),1,2)||''||((substring((intime::varchar),4,2))))::varchar) as intime "
								+ " from hr_employee where value='"
								+ EmpValue
								+ "'";
						String time1 = DB.getSQLValueString(get_TrxName(),
								employeeInTime);
						
						String employeeOutTime = "Select substring((cast(maxentry as time)-cast(minentry as time))::varchar,1,2)::text  "
								+ " from HR_HOSwSummery where work_no = '"
								+ EmpValue
								+ "' "
								+ " and '"
								+ CDate
								+ "' between trunc(minentry) and trunc(maxentry)";
						String time2 = DB.getSQLValueString(get_TrxName(),
								employeeOutTime);

						
						Integer i = Integer.parseInt(time1);
						long difference = dateTimeField1.getValue().getTime() - dateTimeField.getValue().getTime(); 
						long days = TimeUnit.MILLISECONDS.toHours(difference);
						String str_difference = String.valueOf(days);
						Integer actualworkinghours = Integer.parseInt(str_difference);
						
						// /
						Integer inTimeLimitWithGraceTime=i+Integer.parseInt(graceTime);  //shyamal added on: 11-02-21
						Integer inTimeLimitfor2Half = Integer.parseInt("1300"); //shyamal added on: 11-02-21 
						//Integer outTimeLimitWithGraceTime=o+Integer.parseInt(graceoutTime);
						///
						Integer maxLatePointTime1=i+Integer.parseInt("0100");
						Integer maxLatePointTime2=i+Integer.parseInt("0200");
						Integer maxLatePointTime3=i+Integer.parseInt("0300");
						
						Integer oneHour=Integer.parseInt("0100");
						Integer twoHour=Integer.parseInt("0200");
						Integer threeHour=Integer.parseInt("0300");

						if (actualEntryTime == 0) {
							actualEntryTime = i;
						}
						
						if (actualEntryTime > i && actualEntryTime<=inTimeLimitWithGraceTime && actualworkinghours<totalWorkingHrs) {
							Des = "Yes";

								point = new BigDecimal(1);
						}
						else if (actualEntryTime > i && actualEntryTime>inTimeLimitWithGraceTime) {
							Des = "Yes";

							if (i < actualEntryTime
									&& actualEntryTime <= maxLatePointTime1) {
								point = new BigDecimal(1);
							}

							else if (maxLatePointTime1 < actualEntryTime
									&& actualEntryTime <= maxLatePointTime2) {
								point = new BigDecimal(2);

							}

							else if (maxLatePointTime2 < actualEntryTime
									&& actualEntryTime <= maxLatePointTime3) {
								point = new BigDecimal(3);
							} else {
								point = new BigDecimal(.5);
							}

						} else {
							Des = "No";
						}

						// ///roster duty///
						int sftTime = 0;
						int sftLateTime1 = 0;
						int sftLateTime2 = 0;
						int sftLateTime3 = 0;

						// boolean rosterexist = rosterExist(EmpValue,
						// minentry.toString());
						// if (rosterexist) {
						SimpleDateFormat sdfRost = new SimpleDateFormat(
								"yyyy-MM-dd");
						String dateRost = sdfRost.format(minentry);

						rosterDetails(EmpValue, dateRost);

						if (shiftStartTime != null) {

							String date1 = dateRost.concat(" 01:01:01");
							String date2 = dateRost.concat(" 23:59:59");

							String startDate = dateRost.concat(" "
									+ shiftStartTime);
							String endDate = dateRost
									.concat(" " + shiftEndTime);
							SimpleDateFormat shiftdf = new SimpleDateFormat(
									"yyyy-MM-dd HH:mm:ss");

							java.util.Date startDate1 = shiftdf
									.parse(startDate);
							java.util.Date endDate1 = shiftdf.parse(endDate);

							Timestamp shiftStartDate = Timestamp
									.valueOf(shiftdf.format(startDate1));
							Timestamp shiftEndDate = Timestamp.valueOf(shiftdf
									.format(endDate1));

							long l1=shiftStartDate.getTime()-(3600000); // 1 hour  3600000 ms (in time)
							long l2=shiftStartDate.getTime()+(46800000); // 13 hours 46800000 ms // 11 hour  39600000 ms (out time) @24oct2024@ayesha@
							   
							Timestamp shiftStartDate1 = new Timestamp(l1);
							Timestamp shiftEndDate1 = new Timestamp(l2);

							date1 = shiftdf.format(shiftStartDate1);
							date2 = shiftdf.format(shiftEndDate1);

							SimpleDateFormat sftTF = new SimpleDateFormat(
									"HHmmss");
							String sftStartTime = sftTF.format(shiftStartDate);

							sftTime = Integer.parseInt(sftStartTime);
							sftLateTime1 = sftTime + Integer.parseInt("010059");
							sftLateTime2 = sftTime + Integer.parseInt("020059");
							sftLateTime3 = sftTime + Integer.parseInt("030059");
						}
						// }

						SimpleDateFormat formatter1 = new SimpleDateFormat(
								"yyyy-MM-dd HHmmss");
						String dt2 = formatter.format(minentry);
						StringTokenizer strt1 = new StringTokenizer(dt2, " ");
						while (strt1.hasMoreTokens()) {
							String date11 = strt1.nextToken();
							time11 = strt1.nextToken();

						}
						Integer j = Integer.parseInt(time11);
						if (shiftStartTime != null) {
							if ((j > sftTime)) {
								Des = "Yes";

								if (sftTime <= j && j <= sftLateTime1) {
									point = new BigDecimal(1);
								} else if (sftLateTime1 <= j
										&& j <= sftLateTime2) {
									point = new BigDecimal(2);

								} else if (sftLateTime2 <= j
										&& j <= sftLateTime3) {
									point = new BigDecimal(3);
								} else {
									point = new BigDecimal(.5);
								}
							} else {
								Des = "No";
							}
						}// / end
							// end roster

					} 
					else {
						Des = "No";
					}
					
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd"); //ayesha@for roster from getAttendence
					
					PreparedStatement pstmt2 = null;

					rset = null;
					// /////////////////////////For
					// holiday/////////////////////////////
					// PreparedStatement pstmt2=null;
					sql = new StringBuffer("");
					sql.append(" select name as hday,date1,to_char(date1, 'day') as day"
							+ " from c_nonbusinessday"
							+ " where (trunc(date1) between '"
							+ cdate1
							+ "' and '" + cdate1 + "')");

					System.out.println("Holiday Count:" + sql);
					try {
						pstmt2 = DB.prepareStatement(sql.toString(),
								get_TrxName());
						rset = pstmt2.executeQuery();
						if (rset.next()) {
							//=========by ayesha @22Nov2023@ for roster
							if(rosterexist) {
								if(minentry.getDay() != maxentry.getDay()) {
									
									System.out.println(minentry);
									String mindateOnly = sdf.format(minentry);
									mindateOnly = mindateOnly.concat(" 23:59:59");
									java.sql.Timestamp minentry_ts = Timestamp.valueOf(mindateOnly);
									
									System.out.println("\n minentry_ts.getHours(): " +minentry_ts.getHours());
									System.out.println("\n minentry.getHours(): " +minentry.getHours());
																	
									long timeDifference = minentry_ts.getHours() - minentry.getHours();
									timeDifference=timeDifference+maxentry.getHours();
									Des = String.valueOf(timeDifference);
									
								}else {
									long timeDifference = maxentry.getHours() - minentry.getHours();
									Des = String.valueOf(timeDifference);
								}							
							
							}else {
								//end
							long timeDifference = maxentry.getHours()
									- minentry.getHours();
							Des = String.valueOf(timeDifference);
							}
						}

						rset.close();
						pstmt2.close();
					} catch (SQLException e1) {

						log.log(Level.SEVERE, "", e1);
						if (rset != null)
							rset.close();
						if (pstmt2 != null)
							pstmt2.close();
					}

					if (name.compareTo("Friday") == 0
							|| ((day_of_wk == 7 && week_of_mnt != 1) && (day_of_wk == 7 && week_of_mnt != 3))) {
						long timeDifference = maxentry.getHours()
								- minentry.getHours();
						Des = String.valueOf(timeDifference);
						// Des = "No";

					}

					// /// shyamal on 14-07-14
					String RecordType = "M";
					String DeptType = "";
					String sqlRecordType = "select count(card_no) from hr_hoswsummery where work_no='"
							+ EmpValue
							+ "' and trunc(minentry) = '"
							+ cdate1
							+ "' and (card_no='S' or card_no='U')";
					int RecordTypeCnt = DB.getSQLValue(get_TrxName(),
							sqlRecordType);
					if (RecordTypeCnt > 0)
						RecordType = "U";

					String sqlDept = "select dept from hr_hoswsummery where work_no='"
							+ EmpValue
							+ "' and trunc(minentry) = '"
							+ cdate1
							+ "' and (card_no='S' or card_no='U')";
					String Dept = DB.getSQLValueString(get_TrxName(), sqlDept);
					if (Dept != null || !DeptType.equals(""))
						DeptType = Dept;

					String sqld = null;
					sqld = "Select HR_HOSwSummery_id FROM HR_HOSwSummery where work_no= '"
							+ EmpValue
							+ "'"
							+ "  and trunc(minentry) = '"
							+ cdate1
							+ "'"
							+ "  and late  not like '%LV%' and  late not like '%MAL%' and late not like '%OL%' and late not like '%Tour%'";

					stmt = null;
					int HR_HOSwSummery_id = 0;
					boolean rsDelete = true;
					try {
						rset = null;
						stmt = null;
						stmt = DB.prepareStatement(sqld, get_TrxName());
						rset = stmt.executeQuery();
						if (rset.next()) {
							HR_HOSwSummery_id = rset.getInt(1);
						}
						rset.close();
						stmt.close();

						//blocked by shyamal on 30-03-2022
						/*if (HR_HOSwSummery_id > 0) {
															
							String sqldsummery = null;
							int del=-1;
							sqldsummery = "delete from HR_HOSwSummery where HR_HOSwSummery_id= " + HR_HOSwSummery_id;

							PreparedStatement stmt1 = null;
							try {
								stmt1 = DB.prepareStatement(sqldsummery, get_TrxName());
								del = stmt1.executeUpdate();
								stmt1.close();
								stmt1 = null;
							} catch (SQLException e1) {
								log.log(Level.SEVERE, "", e1);
							}
							if (del <= 0) {
								rsDelete=false;
							}
							
							//+==================Ayesha 29/06/2020
						}*/
						///shyamal on: 30-03-2022: updated instead of delete and create new record when need to update a record 
                          
							if (HR_HOSwSummery_id > 0)
                            {
								/*
	                            int no =DB.executeUpdateEx("UPDATE HR_HOSwSummery SET work_no='"+EmpValue+"',minentry='"+minentry+"',maxentry='"+maxentry+"', "
			                            + " late='"+Des+"',point='"+point+"',remarks='"+remark+"',card_no='"+RecordType+"',dept='"+DeptType+"',updatedby='"+login_user_ID+"',updated='"+new Date()+"'"
			                            + " WHERE HR_HOSwSummery_ID= "+ HR_HOSwSummery_id+" ", trx.getTrxName());
	                            System.out.println(no);
	                            if(no>0) IsCommit=true; 
	                            */
	                            //====================
	                            X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),HR_HOSwSummery_id,get_TrxName());
	                            hosw.setWorkNo(EmpValue);
	                            hosw.setMinentry(minentry);
	                            hosw.setMaxentry(maxentry);
	                            hosw.setLate(Des);
	                            hosw.setPoint(point);
	                            hosw.setRemakrs(remark);
	                            hosw.setCardNo(RecordType);
	                            hosw.setDept(DeptType);
	                            if(!hosw.save()) {
	                            	 IsCommit=false; 
	                            }
	                            	                            	                            
	                            //=====================
	                            
                            } //end
						///if (rsDelete) {
							if (HR_HOSwSummery_id<=0) {
								
							/*
							 PreparedStatement sql22 = DB
									.prepareStatement(
											"insert into HR_HOSwSummery(work_no,minentry,maxentry,late,point,remarks,card_no,dept,createdby,updatedby) values('"
													+ EmpValue
													+ "','"
													+ minentry
													+ "','"
													+ maxentry
													+ "','"
													+ Des
													+ "','"
													+ point
													+ "','"
													+ remark
													+ "','"
													+ RecordType
													+ "','"
													///+ DeptType + "') ",
                                                    + DeptType + "','"+login_user_ID+"','"+login_user_ID+"') ",
											get_TrxName());
							// DB.prepareStatement("insert into HR_HOSwSummery(card_no,work_no,minentry,maxentry,late,dept,remarks,point)values('"+RecordType+"','"+EmpValue+"','"+minentry+"','"+maxentry+"','"+Des+"','"+DeptType+"','"+remark+"','"+point+"') ",
							// get_TrxName());
							int rslt = sql22.executeUpdate();
							;

							// sql2 = DB.prepareStatement("insert into
							// HR_HOSwSummery
							// (work_no,minentry,maxentry,late,dept,point,card_no)
							// values('"+work_no+"','"+minentry+"','"+maxentry+"','"+Des+"','HO','"+point+"','"+RecordType+"')
							// ", get_TrxName());
							*/
								
							X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
							    hosw.setWorkNo(EmpValue);
							    hosw.setMinentry(minentry);
							    hosw.setMaxentry(maxentry);
							    hosw.setLate(Des);
							    hosw.setPoint(point);
							    hosw.setRemakrs(remark);
							    hosw.setCardNo(RecordType);
							    hosw.setDept(DeptType);
							    if(!hosw.save()) {
							    	 IsCommit=false; 
							    }
																					
                            if (IsCommit) { //if (rslt == 1) {
								Update_HRAttenndance(EmpValue, minentry);
								IsCommit = true;
							} else {
								IsCommit = false;
								FDialog.info(m_WindowNo, form, "Message",
										"Attendance is not Created");
								SessionManager.getAppDesktop()
										.closeActiveWindow();

							}
						} /*else {
							IsCommit = false;
							info = info
									+ " Could not save KPI Employee information.";
							FDialog.error(m_WindowNo, form, "Message", info);
						}*/

						if (IsCommit) {
							trx.commit();
							// FDialog.info(m_WindowNo, form,
							// "Message","Attendance Created");
							info = "Attendance Created AND Save Successfully";
							FDialog.info(m_WindowNo, form, "Message", info);
							SessionManager.getAppDesktop().closeActiveWindow();
						} else {
							System.out
									.println(":========Transaction rollbacking start=============");
							try {
								trx.rollback();
								info = info
										+ "Transaction Rolled Back.Could not save.";
								FDialog.error(m_WindowNo, form, "Message", info);
							} catch (Exception e1) {
								System.out.println("trx Rollback Excep"
										+ e1.getMessage());
							} finally {
								if (trx != null) {
									trx.close();
									trx = null;
								}
							}
						}

					} catch (SQLException e1) {

						log.log(Level.SEVERE, "", e1);
					} finally {
						if (trx != null) {
							trx.close();
							trx = null;
						}
					}
				}
			} catch (Exception e) {
				try {
					trx.rollback();
					info = "Transaction Rolled Back.Could not save.";
					FDialog.error(m_WindowNo, form, "Message",
							info + e.getMessage());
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
	}

	@SuppressWarnings("deprecation")
	private void Update_HRAttenndance(String work_no, Timestamp minentry)
			throws SQLException {
		StringBuffer sql = new StringBuffer("");
		// Trx trx = null;
		// trx = Trx.get(get_TrxName(), true);
		PreparedStatement pstmt = null;
		// PreparedStatement pstmt1=null;
		ResultSet rs = null;
		// ResultSet rs1=null;
		// ResultSet rs2=null;
		// ResultSet rs3=null;
		// ResultSet rs4=null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		Integer HR_Employee_ID = 0;
		Integer AD_Org_ID = 0;
		BigDecimal present = Env.ZERO;
		// BigDecimal a = new BigDecimal(1);
		boolean active = true;
		// PreparedStatement sql1;
		int HR_Attendance_ID = 0;
		// ResultSet rs5=null;
		// ResultSet rs6=null;
		// ResultSet rs8=null;
		// ResultSet rs9=null;
		// ResultSet rs10=null;
		// ResultSet rs11=null;
		BigDecimal fday = Env.ZERO;
		BigDecimal sday = Env.ZERO;
		BigDecimal esday = Env.ZERO;
		// ResultSet rs7=null;
		BigDecimal count = Env.ZERO;
		Date fdate;
		Date sdate;
		BigDecimal halfday = new BigDecimal(.5);
		BigDecimal plv = Env.ZERO;
		BigDecimal hday = Env.ZERO;
		BigDecimal hdayp = Env.ZERO;
		// PreparedStatement pstmt2=null;
		int HR_Job_ID = 0;
		int HR_Department_ID = 0;
		Timestamp EStartDate = null;

		sql = new StringBuffer("");
		sql.append("Select HR_Employee_ID,AD_Org_ID,HR_Job_ID,HR_Department_ID,StartDate from hr_employee where value ='"
				+ work_no + "'");
		System.out.println(sql);
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				HR_Employee_ID = rs.getInt(1);
				AD_Org_ID = rs.getInt(2);
				HR_Job_ID = rs.getInt(3);
				HR_Department_ID = rs.getInt(4);
				EStartDate = rs.getTimestamp(5);
			}
			rs.close();
			pstmt.close();
			if (HR_Employee_ID > 0) {
				rs = null;
				pstmt = null;
				sql = new StringBuffer("");

				java.sql.Date date = new java.sql.Date(minentry.getTime());
				sql.append("SELECT hr_period_id,startdate,enddate from hr_period where '"
						+ date + "' between startdate  and enddate ");

				// sql.append("SELECT hr_period_id,startdate,enddate from hr_period where cast('"+minentry+"' as date) between startdate  and enddate ");
				System.out.println(sql);
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs = pstmt.executeQuery();

				if (rs.next()) {
					HR_Period_ID = rs.getInt(1);
					startdate = rs.getTimestamp(2);
					enddate = rs.getTimestamp(3);
				}
				rs.close();
				pstmt.close();

				if (HR_Period_ID > 0) {
					rs = null;
					pstmt = null;
					String sqld = ("SELECT HR_Attendance_ID FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '"
							+ HR_Employee_ID
							+ "'"
							+ " AND HR_PERIOD_ID = '"
							+ HR_Period_ID + "'");
					pstmt = DB.prepareStatement(sqld.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						HR_Attendance_ID = rs.getInt(1);
						System.out.println("HR_Attendance_ID "
								+ HR_Attendance_ID);

					}
					pstmt.close();
					rs.close();
					// ///////////////////////////////Attendance
					// count//////////////////////
					sql = new StringBuffer("");
					// sql1=DB.prepareStatement("select count(late) from HR_HOSwSummery where   cast('"+minentry+"' as date)"
					// + " between '"+startdate+"' and '"+enddate+"'"
					// + " and work_no = '"+work_no+"'"
					// +
					// " and late not like '%LV%' and  late not like '%MAL%'");

					sql.append(" select count(Distinct trunc(minentry)) from HR_HOSwSummery"
							+ " where   trunc(minentry) "
							+ " between '"
							+ startdate
							+ "'  and '"
							+ enddate
							+ "'"
							+ " and work_no = '"
							+ work_no
							+ "'"
							+ " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'");
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						present = rs.getBigDecimal(1);
						System.out.println("present" + present);

					}
					rs.close();
					pstmt.close();
					// sql1.close();

					// if (HR_Employee_ID == 1007495)
					// {
					// System.out.println("problem");
					// }
					// /////////////////////////For friday//////////////////////
					sql = new StringBuffer("");
					sql.append("(Select count(dname) as wend" + " from "
							+ " (select to_char(((generate_series('"
							+ startdate + "', '" + enddate
							+ "', '1 day'::interval))::date), 'day') as dname"
							+ " ,((generate_series('" + startdate + "', '"
							+ enddate + "', '1 day'::interval))::date) as dayn"
							+ " )as a" + " where a.dname= 'friday   ')");
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();

					if (rs.next()) {
						fday = rs.getBigDecimal(1);
					}
					if (rs != null)
						rs.close();
					pstmt.close();
					sql = new StringBuffer("");
					sql.append(" select hr_employee_id,sum(h) as fridaylieu"
							+ " from ( select 1 as a,hr_employee_id,case when cast(late as int) >= 6 then 1 else .5 end as h"
							+ " from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"
							+ " from  hr_hoswsummery as hrs"
							+ " left join hr_employee as hre on (hrs.work_no = hre.value)"
							+ " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"
							+ " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"
							+ " where (hre.hr_employee_id = '"
							+ HR_Employee_ID
							+ "') and"
							+ " (trunc(minentry) between '"
							+ startdate
							+ "'  and '"
							+ enddate
							+ "')"
							+ " and late != 'Yes' and late != 'No'and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%' and late not like '%Tour%'"
							+ " and to_char(minentry,'day') like '%friday%')as f)as f1"
							+ " group by hr_employee_id"
							+ " order by hr_employee_id");
					System.out.println("Query: " + sql);
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						count = rs.getBigDecimal(2);
						System.out.println("Friday lieu" + count);
					}
					if (rs != null)
						rs.close();
					pstmt.close();
					fday = fday.subtract(count);

					// ///////////////////////end
					// friday//////////////////////////////

					// //////////////////////half day
					// present////////////////////////
					sql = new StringBuffer("");
					sql.append(" select sum(COALESCE(plv,0)) as plv,hr_employee_id"
							+ " from ( select (cast(count(minentry)as float)/4 ) as plv,hr_employee_id"
							+ " from ( select work_no,hr_employee_id,late,trunc(minentry) as minentry"
							+ " from hr_hoswsummery as hrs"
							+ " join hr_employee as hre on (hrs.work_no = hre.value)"
							+ " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"
							+ " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"
							+ " where (hre.hr_employee_id = '"
							+ HR_Employee_ID
							+ "') "
							+ " and (late  like '%LV%' or  late like '%MAL%' or  late like '%OL%' or late like '%Yes%' or late like '%No%')"
							+ " and (trunc(minentry) between '"
							+ startdate
							+ "' and '"
							+ enddate
							+ "')"
							+ " order by work_no,minentry)as d"
							+ " group by minentry,hr_employee_id"
							+ " having count(minentry) > 1) as d1"
							+ " group by hr_employee_id");

					rs = null;
					pstmt = null;

					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						plv = rs.getBigDecimal(1);
						System.out.println();

					}
					if (rs != null)
						rs.close();
					pstmt.close();
					if (plv != null && plv.compareTo(Env.ZERO) == 1)
						present = present.subtract(plv);

					// //////////////////////////end//////////////////////////////////////

					sql = new StringBuffer("");
					sql.append("(Select count(dname) as wend" + " from "
							+ " (select to_char(((generate_series('"
							+ startdate + "', '" + enddate
							+ "', '1 day'::interval))::date), 'day') as dname"
							+ " )as a" + " where a.dname like '%saturday%')");

					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();

					if (rs.next()) {
						sday = rs.getBigDecimal(1);
						System.out.println("Saturday " + fday);

					}
					if (rs != null)
						rs.close();
					pstmt.close();

					sql = new StringBuffer("");
					sql.append("select count(day)"
							+ " from( select to_char(minentry, 'day') as day"
							+ " from HR_HOSwSummery "
							+ " where trunc(minentry) between '"
							+ startdate
							+ "' and '"
							+ enddate
							+ "' "
							+ " and  work_no = '"
							+ work_no
							+ "'"
							+ " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'"
							+ " and to_char(minentry, 'day') like '%saturday%')as t");
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						esday = rs.getBigDecimal(1);
					}
					if (rs != null)
						rs.close();
					pstmt.close();

					// ///////////////////////////Holiday
					// Count///////////////////

					sql = new StringBuffer("");
					sql.append(" select count(day) as hday from"
							+ " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"
							+ " from c_nonbusinessday"
							+ " where (trunc(date1) between '" + startdate
							+ "'  and '" + enddate + "')"
							+ " )as h where h.day not like '%friday%'"
							+ " group by h.a");

					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						hday = rs.getBigDecimal(1);
					}
					if (rs != null)
						rs.close();
					pstmt.close();

					if (hday != Env.ZERO) {
						// //////////////////////hday
						// present////////////////////////////
						sql = new StringBuffer("");
						sql.append(" select hr_employee_id,sum(h) as hdaylieu"
								+ " from ( select 1 as a,hr_employee_id,case when cast(late as int) >= 6 then 1 else .5 end as h"
								+ " from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"
								+ " from  hr_hoswsummery as hrs"
								+ " left join hr_employee as hre on (hrs.work_no = hre.value)"
								+ " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"
								+ " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"
								+ " where (hre.hr_employee_id = '"
								+ HR_Employee_ID
								+ "') and"
								+ " (trunc(minentry) between '"
								+ startdate
								+ "'  and '"
								+ enddate
								+ "')"
								+ " and late != 'Yes' and late != 'No' and late not like '%LV%' and  late not like '%MAL%' and late not like '%Tour%' and late not like '%OL%'"
								+ " and to_char(minentry,'day') not like '%friday%')as f)as f1"
								+ " group by hr_employee_id"
								+ " order by hr_employee_id");
						rs = null;
						pstmt = null;
						pstmt = DB.prepareStatement(sql.toString(),
								get_TrxName());
						rs = pstmt.executeQuery();
						if (rs.next()) {
							hdayp = rs.getBigDecimal(2);
						}
						if (rs != null)
							rs.close();
						pstmt.close();

						// //////////////////////end/////////////////////////////////////
					}
					// ///////////////////////////////////////////////////////////

					if (AD_Org_ID != 1000125) // without toon bangla
					{
						sday = sday.divide(new BigDecimal(2));
						esday = esday.divide(new BigDecimal(2));
						present = present.subtract(esday);

						// WeeklyHoliday =
					}

					if (HR_Attendance_ID > 0) {
						X_HR_Attendance HRAttendance = new X_HR_Attendance(
								Env.getCtx(), HR_Attendance_ID, get_TrxName());
						System.out.println("object created");
						if (!HRAttendance.isProcessed()) // priyanka,May 8
						{
							HRAttendance.setPresent(present);
							HRAttendance.setWeeklyHoliday(fday.add(sday));
							HRAttendance.setFestivalHoliday(hday
									.subtract(hdayp));
							Boolean is_Save = HRAttendance.save();
							if (is_Save == false) {
								IsCommit = false;
								throw new AdempiereException(
										"Data Not Updated in HR_Attendance For employee"
												+ rs.getInt(1));
							}
						}

					} else {
						System.out
								.println("----------Attendance Processing----------");
						X_HR_Attendance HRAttendance = new X_HR_Attendance(
								Env.getCtx(), 0, get_TrxName());

						HRAttendance.setAD_Org_ID(AD_Org_ID);
						HRAttendance.setIsActive(active);
						HRAttendance.setValue(work_no);
						// HRAttendance.setHR_Department_ID(HR_Department_ID);
						// //May20
						// HRAttendance.setHR_Job_ID(HR_Job_ID);
						// HRAttendance.setstartdate(EStartDate);
						HRAttendance.setHR_Period_ID(HR_Period_ID);
						HRAttendance.setHR_Employee_ID(HR_Employee_ID);
						HRAttendance.setProcessing(false);
						HRAttendance.setPresent(present);
						HRAttendance.setWeeklyHoliday(fday.add(sday));
						HRAttendance.setFestivalHoliday(hday.subtract(hdayp));

						Boolean is_Save = HRAttendance.save();
						if (is_Save == false) {
							IsCommit = false;
							throw new AdempiereException(
									"Data not inserted in HR_Attendance For employee"
											+ rs.getInt(1));

						}

					}
				} else {
					System.out.println("No Period is mentioned");
				}

			}
		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		} finally {
			DB.close(pstmt);
			if (rs != null)
				rs.close();
			if (pstmt != null)
				pstmt.close();
			// if (rs2 != null)
			// rs2.close();
			// if (rs3 != null)
			// rs3.close();
			// if (rs4 != null)
			// rs4.close();

			// if(get_TrxName() != null)
			// get_TrxName().com

			// get_TrxName()

		}
	}

	public static final String getDayName(final Date minentry,
			final java.util.Locale locale) {
		SimpleDateFormat df = new SimpleDateFormat("EEEE", locale);
		return df.format(minentry);
	}

	private void deleteentry(String value, boolean state) {
		
		//==================== by ayesha
		if(login_user_ID  > 0) {
			MUser user = new MUser(Env.getCtx(), login_user_ID,null);
			String sql =" Select HR_Employee_ID from HR_Employee where C_BPartner_ID = "+user.getC_BPartner_ID()+" and isactive ='Y' ";
			int loginHR_Employee_ID = DB.getSQLValue(null, sql);
			
			if(loginHR_Employee_ID == HR_Employee_ID) {
				cb1.setSelected(false);
				FDialog.error(m_WindowNo, form, "Error","Self Entry Not Allowed.");
				return;				
			}
			
		}	
		//==================

		try {
			FDialog.ask(m_WindowNo, form," Do you want to delete ?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{

							String ext = "";

							if (state) {
								ext = " and late like '%Tour%'";
							} else {
								//ext = " and (late  like '%Yes%' or  late  like '%No%' OR late between '1' AND '8' )";
								ext = " and (late  like '%Yes%' or  late  like '%No%' OR (late ~ '^[0-9\\.-]+$' ) )"; //by ayesha@28Dec2023@ for checking number late column as 9,10 hours not included in prev sql
							}

							int i = 0;
							System.out.println(EDate.getValue());
							Timestamp dminentry = (Timestamp) EDate.getValue();
							String sqld = null;
							sqld = "delete from HR_HOSwSummery where work_no= '" + EmpValue
									+ "'" + "  and trunc(minentry) = '" + EDate.getValue()
									+ "'" + "  " + ext + "";

							PreparedStatement stmt = null;
							try {
								stmt = DB.prepareStatement(sqld, get_TrxName());
								i = stmt.executeUpdate();
								stmt.close();
								stmt = null;
							} catch (SQLException e1) {
								log.log(Level.SEVERE, "", e1);
							}
							try {
								if (i > 0) {
									Update_HRAttenndance(EmpValue, dminentry);
									FDialog.info(m_WindowNo, form, "Message",
											"Attendance Deleted");
									SessionManager.getAppDesktop().closeActiveWindow();
								}
							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}

						
						}else {
							cb1.setSelected(false);
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}

	}

	// method added by shyamal
	private void tourOrPresent(int HR_Employee_ID, Date CheckDate,
			boolean isTour) {
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		ResultSet rs2 = null;
		Boolean present = false;
		Time intime = null;
		Time outtime = null;
		Boolean value_exist = false;

		String sqlTorP = "Select value from HR_Employee where HR_Employee_ID = "
				+ HR_Employee_ID;
		int EmpValue1 = DB.getSQLValue(get_TrxName(), sqlTorP);
		String EmpValue = String.valueOf(EmpValue1);

		String ext = "";
		if (isTour) {
			ext = " AND late like '%Tour%'";
		} else {
			ext = " AND (late like '%Yes%' or late like '%No%'  OR late between '1' AND '8' )";
		}

		if (EmpValue != null) {
			
			//=========ayesha@05mar2025@ for roster in manual attendence 
			rosterexist= false;
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd");
            String date = sdf1.format(CheckDate);
			rosterexist=rosterExist(EmpValue,date );
			//end
			
			sql = new StringBuffer("");
			sql.append("select late from HR_HOSwSummery where work_no = '"
					+ EmpValue
					+ "' "
					+ " and '"
					+ CheckDate
					);
			if(rosterexist){ //=========ayesha@05mar2025@ for roster in manual attendence 
				sql.append(	  "' between trunc(minentry) and trunc(minentry) and (late not like '%L%') ");
			}else {
				sql.append( "' between trunc(minentry) and trunc(maxentry) and (late not like '%L%') ");
			}
			sql.append( ext + "");
			
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			try {
				rs1 = pstmt.executeQuery();
				if (rs1 != null) {
					while (rs1.next()) {
						value_exist = true;

						String status = rs1.getString(1);

						if (status.equalsIgnoreCase("Yes")
								|| status.equalsIgnoreCase("No")) {

							present = true;
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
							EDate1.setVisible(false);
							cb.setVisible(true);
							cb1.setVisible(true);
							confirmPanel.setEnabled("Ok", true);
							// //////////////////Apr29//////////////////

							sql = new StringBuffer("");
							sql.append("select late,cast(minentry as date) as mindate,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime,remarks"
									+ " from HR_HOSwSummery where work_no = '"
									+ EmpValue
									+ "' "
									+ " and '"
									+ CheckDate
									);
							if(rosterexist){ //=========ayesha@05mar2025@ for roster in manual attendence 
								sql.append("' between trunc(minentry) and trunc(minentry) ");
							}else {
								sql.append( "' between trunc(minentry) and trunc(maxentry) ");
							}
							sql.append( " and late not like '%LV%' and late not like '%MAL%' and late not like '%OL%' "
									+ ext + "");
							System.out.println("sql.toString()$$$$$$$$$$$$::"
									+ sql.toString());
							pstmt1 = DB.prepareStatement(sql.toString(),
									get_TrxName());
							try {
								rs2 = pstmt1.executeQuery();
								if (rs2.next()) {
									intime = rs2.getTime(3);
									outtime = rs2.getTime(4);
									dateTimeField.setValue(rs2.getTime(3));
									dateTimeField1.setValue(rs2.getTime(4));
									if (rs2.getString(5) != null)
										remarks.setValue(rs2.getString(5));
									
									//=========ayesha@05mar2025@ for roster in manual attendence 
									if(rosterexist) {
										REDate.setValue(rs2.getTimestamp(6));
									    REDate.setVisible(true);
									    rrow1.setVisible(true);
									}
									//end //=========ayesha@05mar2025@ for roster in manual attendence 
								}
								pstmt1.close();
								rs2.close();

							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}
						} else if (status.contains("Tour")
								|| status.contains("8") || status.contains("7")
								|| status.contains("6")) {
							EDate1.setReadWrite(false);
							EDate.setReadWrite(false);
							confirmPanel.setEnabled("Ok", true);
							EDate1.setVisible(true);
							cb.setVisible(true);
							cb.setSelected(true);
							cb1.setVisible(true);
							PreparedStatement pstmt2 = null;
							sql = new StringBuffer("");
							sql.append("select trunc(maxentry) as maxentry,trunc(minentry) as minentry,remarks,cast(minentry as time) as entrytime,cast(maxentry as time) as exittime "
									+ " from hr_hoswsummery where"
									+ " '"
									+ CheckDate
									+ "' between trunc(minentry) and trunc(maxentry)"
									+ " and work_no = '"
									+ EmpValue
									+ "' "
									+ ext + " ");
							pstmt2 = DB.prepareStatement(sql.toString(),
									get_TrxName());
							try {
								ResultSet rs3 = pstmt2.executeQuery();
								if (rs3.next()) {
									EDate1.setValue(rs3.getTimestamp(1));
									if (rs3.getString(3) != null)
										remarks.setValue(rs3.getString(3));

									// /added by shyamal
									if (CheckDate.compareTo((rs3.getDate(2))) == 0) {
										dateTimeField.setVisible(true);
										dateTimeField1.setVisible(true);
										dateTimeField.setValue(rs3.getTime(4));
										dateTimeField1.setValue(rs3.getTime(5));
									} else {
										dateTimeField.setVisible(false);
										dateTimeField1.setVisible(false);
									}
									// end

								}
								rs3.close();
								pstmt2.close();

							} catch (SQLException e) {

								log.log(Level.SEVERE, "", e);
							}

						}

					}

				}
				if (value_exist == false) {

					String t11 = "2013-05-28 09:00:0.0";
					Timestamp ts = Timestamp.valueOf(t11);
					dateTimeField.setValue(ts);

					String t1 = "2013-05-28 17:00:0.0";
					Timestamp ts1 = Timestamp.valueOf(t1);
					dateTimeField1.setValue(ts1);

					dateTimeField.setVisible(true);
					dateTimeField1.setVisible(true);
					cb.setSelected(isTour);
					EDate1.setVisible(true);
					cb.setVisible(true);
					cb1.setVisible(false);
					confirmPanel.setEnabled("Ok", true);

					// /added by shyamal
					if ((Date) (EDate1.getValue()) != null) {
						if (CheckDate.compareTo((Date) (EDate1.getValue())) == 0) {
							dateTimeField.setVisible(true);
							dateTimeField1.setVisible(true);
						} else {
							dateTimeField.setVisible(false);
							dateTimeField1.setVisible(false);
						}
						// end
					}
					
					//=========ayesha@05mar2025@ for roster in manual attendence 
					//rosterexist= false;
					REDate.setValue(null);
				    REDate.setVisible(true);
				    rrow1.setVisible(false);
					sftTime=0;
				    sftLateTime1=0;
				    sftLateTime2=0;
				    sftLateTime3=0;
				    
					if(rosterexist)
					{
						rosterDetails(EmpValue, date);
						
						if(shiftStartTime != null) { 
						
						String startDate = date.concat(" "+shiftStartTime);
						String endDate  = date.concat(" "+shiftEndTime);
						SimpleDateFormat shiftdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
						
						
						try {
							java.util.Date startDate1 = shiftdf.parse(startDate);
							java.util.Date endDate1 = shiftdf.parse(endDate);
							
						    Timestamp shiftStartDate = Timestamp.valueOf(shiftdf.format(startDate1));
						    Timestamp shiftEndDate = Timestamp.valueOf(shiftdf.format(endDate1));
						    				        
						    long l1=shiftStartDate.getTime()-(3600000); // 1 hour  3600000 ms (in time)
						    long l2=shiftStartDate.getTime()+(46800000); // 13 hours 46800000 ms // 11 hour  39600000 ms (out time) @24oct2024@ayesha@
						    
						    Timestamp shiftStartDate1 = new Timestamp(l1);
						    Timestamp shiftEndDate1 = new Timestamp(l2);
						    
						    //System.out.println(" shiftStartDate1 "+shiftStartDate1);
						   // System.out.println(" shiftEndDate1 "+shiftEndDate1);
						    
						   // System.out.println(" shiftStartTime "+shiftStartTime_t);
						  //  System.out.println(" shiftEndTime "+shiftEndTime_t);
						    
						  //  System.out.println(" diff "+shiftStartTime_t.after(shiftEndTime_t) );
						    
						  //  System.out.println(" printed " );
						    SimpleDateFormat sftTF = new SimpleDateFormat("HHmmss");
						    String sftStartTime=sftTF.format(shiftStartDate);
						    
						    sftTime=Integer.parseInt(sftStartTime);
						    sftLateTime1=sftTime+Integer.parseInt("010059");
						    sftLateTime2=sftTime+Integer.parseInt("020059");
						    sftLateTime3=sftTime+Integer.parseInt("030059");
						    
						    if(shiftStartTime_t.after(shiftEndTime_t)) {
						    	dateTimeField.setValue(shiftStartTime_t);
								dateTimeField1.setValue(shiftEndTime_t);
								
								//EDate1 set next time
								Calendar calendar = Calendar.getInstance();
							    calendar.setTime(CheckDate);
							    calendar.add(Calendar.DATE, 1);
							    Date tomorrow = calendar.getTime();
							    Timestamp ts_next=new Timestamp(tomorrow.getTime());
							    REDate.setValue(ts_next);
							    REDate.setVisible(true);
							    rrow1.setVisible(true);
								//dateTimeField1.setVisible(true);
						    }
						    
						} catch (ParseException e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						}
					    
					    //date1 = shiftdf.format(shiftStartDate1);
					   // date2 = shiftdf.format(shiftEndDate1);
					    				    
					    //SimpleDateFormat sftTF = new SimpleDateFormat("HHmmss");
					    //String sftStartTime=sftTF.format(shiftStartDate);
					    
					   // sftTime=Integer.parseInt(sftStartTime);
					    //sftLateTime1=sftTime+Integer.parseInt("010059");
					    //sftLateTime2=sftTime+Integer.parseInt("020059");
					    //sftLateTime3=sftTime+Integer.parseInt("030059");
						
						dateTimeField.setVisible(true);
						dateTimeField1.setVisible(true);
						
					}
				}
			} catch (SQLException e) {

				log.log(Level.SEVERE, "", e);
			}
		}
	}

	private boolean rosterExist(String empID, String date) {
		boolean roster = false;
		String sql = "select r.hr_employee_id from t_hr_roster r "
				+ " join hr_employee e on(r.hr_employee_id=e.hr_employee_id)"
				+ " where e.value='" + empID + "' and trunc(date1)='" + date
				+ "'";
		// +
		// " and t_hr_shift_id!=(select t_hr_shift_id from t_hr_shift where trim(value)='W')";
		int Employee_ID = DB.getSQLValue(get_TrxName(), sql);
		if (Employee_ID > 0)
			roster = true;
		return roster;
	}

	static String shiftStartTime = null;
	static String shiftEndTime = null;
	static Time shiftStartTime_t = null;
	static Time shiftEndTime_t = null;

	private void rosterDetails(String empID, String date) {
		shiftStartTime = null;
		shiftEndTime = null;

		String sql = "select r.hr_employee_id,e.value as empid,r.t_hr_shift_id,s.name as shift,trim(s.value) as shiftvalue,"
				+ " date1::date as date1,starttime::time as sftstarttime,endtime::time as sftendtime"
				+ " from t_hr_roster r"
				+ " join hr_employee e on(r.hr_employee_id=e.hr_employee_id)"
				+ " join t_hr_shift s on(r.t_hr_shift_id=s.t_hr_shift_id)"
				+ " where e.value='"
				+ empID
				+ "' and trunc(date1)='"
				+ date
				+ "'"
				+ " and r.t_hr_shift_id not in(select t_hr_shift_id from t_hr_shift where trim(value)='W')";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();

			if (rs.next()) {
				shiftStartTime = rs.getString("sftstarttime");
				shiftEndTime = rs.getString("sftendtime");
				String shiftvalue = rs.getString("shiftvalue");
				String empid = rs.getString("empid");
				if (shiftvalue.equals("W")) {
					shiftStartTime = null;
					shiftEndTime = null;
				}else {
					shiftStartTime_t = rs.getTime("sftstarttime");
					shiftEndTime_t = rs.getTime("sftendtime");
				}
			}
		} catch (Exception e) {

			log.log(Level.SEVERE, "", e);
		} finally {
			try {
				if (rs != null) {
					rs.close();
					rs = null;
				}
				if (pstmt != null) {
					pstmt.close();
					pstmt = null;
				}
			} catch (Exception e) {

				log.log(Level.SEVERE, "", e);
			}
		}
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
}
