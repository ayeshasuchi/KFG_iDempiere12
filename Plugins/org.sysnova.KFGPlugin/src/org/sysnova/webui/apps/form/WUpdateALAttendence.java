/******************************************************************************
 * Emp: Adempiere ERP & CRM Smart Business Solution                       *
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

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog1;
import org.compiere.model.CBFCalculateFeedQty;
import org.compiere.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.I_AD_Org;
import org.compiere.model.KfgDiscountCalc;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.X_M_BatchLine;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MHRAttendance;
import org.eevolution.model.MHREmployee;
import org.sysnova.webui.factory.CBFSalesOrderForm;
import org.sysnova.webui.factory.SundrySales;
import org.sysnova.model.X_T_DisallowAL;
import org.sysnova.webui.editor.WPAttributeEditor_custom;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zk.ui.HtmlNativeComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

public class WUpdateALAttendence extends CBFSalesOrderForm
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WUpdateALAttendence.class);

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	////////////////////////////////////////////////////////////////////////
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WUpdateALAttendence"; // 16 Nov 13
	//
	private String info = "";
	String versionNo = "v 1.1.4beta 2010/05/23"; // 23 May 10 11.38 AM

	// =============================
	private Groupbox grpEmpPanel = new Groupbox();
	Panel empDataListPanel = new Panel();
	Grid EmpLayout = new Grid();
	Rows EmpRows = EmpLayout.newRows();
	Row EmpColRow = null;
	//
	//
	Panel h_empDataListPanel = new Panel();
	Grid h_EmpLayout = new Grid();
	Rows h_EmpRows = h_EmpLayout.newRows();
	Row h_EmpColRow = null;

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private int AD_Org_ID = 0;

	private Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();
	private int period_ID = 0;

	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	/** List of all selectors */
	private ArrayList m_selectionEmpList = new ArrayList();
	private ArrayList m_ReasonEmpList = new ArrayList();
	private ArrayList reqLabelList = new ArrayList();
	//
	ArrayList empDataList = new ArrayList();
	ArrayList rowempDataList = new ArrayList();
	// =============================
	boolean isEntered = false; // 29 July 09
	int AD_Client_ID = 0;// 10 Aug 09
	//
	private Checkbox allselectField = new Checkbox();

	Label empLabel = new Label("Employee");
	private WSearchEditor empField = null;
	int C_BPartner_ID = 0;
	int HR_Employee_ID = 0;

	private Button addBtn = new Button("Add");

	//
	public WUpdateALAttendence() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true, false, false, false, false, false, true); // withText
			dynParameter();
			//
			createSelectionPanel();
			createMainPanel();
			//
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	//
	private void addEmpPanel() {

		if (grpEmpPanel != null)
			grpEmpPanel.getChildren().clear();
		if (empDataListPanel != null)
			empDataListPanel.getChildren().clear();
		if (EmpRows != null) {
			EmpRows.getChildren().clear();
		}
		if (EmpColRow != null) {
			EmpColRow.getChildren().clear();
		}
		//
		if (h_empDataListPanel != null)
			h_empDataListPanel.getChildren().clear();
		if (h_EmpRows != null) {
			h_EmpRows.getChildren().clear();
		}
		if (h_EmpColRow != null) {
			h_EmpColRow.getChildren().clear();
		}

		Caption title1 = new Caption("Employee");
		grpEmpPanel.getChildren().clear();
		grpEmpPanel.appendChild(title1);

		//
		h_empDataListPanel.appendChild(h_EmpLayout);
		grpEmpPanel.appendChild(h_empDataListPanel);

		empDataListPanel.appendChild(EmpLayout);
		grpEmpPanel.appendChild(empDataListPanel);
		//
		h_empDataListPanel.setStyle("height:10% ; top:0%;  width:99%; position:absolute;");
		empDataListPanel.setStyle("height:80%; top:10%; width:99%; overflow:auto;position:absolute;");
		grpEmpPanel.setStyle("height:65%;position:absolute;width:99%;");
		//
		m_selectionEmpList.clear();
		reqLabelList.clear();
		//

		// empDataList.clear();
		rowempDataList.clear();
		// getEmpData();

		//
		if (empDataList.size() > 0 && period_ID > 0) { // header
			//
			h_EmpColRow = h_EmpRows.newRow();
			h_EmpColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

			//
 
			Label t = new Label("All");
			// h_EmpColRow.appendCellChild(t, 1);
			allselectField.setLabel("All");
			allselectField.setSelected(false);
			allselectField.addActionListener(this);
			h_EmpColRow.appendCellChild(allselectField, 1);
			t.setStyle("font-weight:bold;color: blue;");
			allselectField.setStyle("font-weight:bold;color: blue;");

			t = new Label("Emp ID");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Emp Name");
			h_EmpColRow.appendCellChild(t, 4);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Designation");
			h_EmpColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Department");
			h_EmpColRow.appendCellChild(t, 3);
			t.setStyle("font-weight:bold;color: blue;");
			//
			t = new Label("Total Day");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Present Days");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Annual Leave");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Casual Leave");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Medical Leave");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Maternity Leave");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Other Leave (Paid)");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
						
			t = new Label("Other Leave (Unpaid)");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Holiday");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");

			t = new Label("Weekend");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Absent");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			
			t = new Label("Reason");
			h_EmpColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
			
			// period name
			for (int i = 0; i < empDataList.size(); i++) {
				Vector line = (Vector) empDataList.get(i);
				addLocationLine(i, line);
				//
			}
		}

		enableOK();
	}

	DecimalFormat df = new DecimalFormat("#,###");

	private void addLocationLine(int i, Vector line) {
		int emp_id = (Integer) line.get(0);
 		MHREmployee emp = new MHREmployee(Env.getCtx(), emp_id, null);
 		Textbox reasonBox = (Textbox) line.get(13);
		//
		EmpColRow = EmpRows.newRow();
		if (i % 2 == 0)
			EmpColRow.setStyle("border-width:0.1px;background: #F3F6F0");
		else
			EmpColRow.setStyle("border-width:0.1px;background:  #cfe0e8");

		String aa = "";
		Label t = new Label(aa);

 		//
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.addActionListener(this);
		EmpColRow.appendCellChild(cb, 1);
		m_selectionEmpList.add(cb);
		//
		aa = "" + emp.getValue();
		t = new Label(aa);
		EmpColRow.appendCellChild(t, 2);

		aa = "" + emp.getName();
		t = new Label(aa);
		EmpColRow.appendCellChild(t, 4);

		aa = "";
		try {
			aa = "" + emp.getHR_Job().getName();
		} catch (Exception e) {
		}
		t = new Label(aa);
		EmpColRow.appendCellChild(t, 3);

		aa = "";
		try {
			aa = "" + emp.getHR_Department().getName();
		} catch (Exception e) {
		}
		t = new Label(aa);
		EmpColRow.appendCellChild(t, 3);

		//
		// Total Days
		WNumberEditor totalDaysBox = (WNumberEditor) line.get(2);
		EmpColRow.appendCellChild(totalDaysBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(totalDaysBox.getComponent(), "100%");
		totalDaysBox.setReadWrite(false);

		// Present Days
		WNumberEditor presentDaysBox = (WNumberEditor) line.get(3);
		EmpColRow.appendCellChild(presentDaysBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(presentDaysBox.getComponent(), "100%");
		

		// Annual Leave
		WNumberEditor annualLeaveBox = (WNumberEditor) line.get(4);
		EmpColRow.appendCellChild(annualLeaveBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(annualLeaveBox.getComponent(), "100%");

		// Casual Leave
		WNumberEditor casualLeaveBox = (WNumberEditor) line.get(5);
		EmpColRow.appendCellChild(casualLeaveBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(casualLeaveBox.getComponent(), "100%");

		// Medical Leave
		WNumberEditor medicalLeaveBox = (WNumberEditor) line.get(6);
		EmpColRow.appendCellChild(medicalLeaveBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(medicalLeaveBox.getComponent(), "100%");

		// Maternity Leave
		WNumberEditor maternityLeaveBox = (WNumberEditor) line.get(7);
		EmpColRow.appendCellChild(maternityLeaveBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(maternityLeaveBox.getComponent(), "100%");

		// Other Leave (Paid)
		WNumberEditor otherPaidLeaveBox = (WNumberEditor) line.get(8);
		EmpColRow.appendCellChild(otherPaidLeaveBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(otherPaidLeaveBox.getComponent(), "100%");

		// Other Leave (Unpaid)
		WNumberEditor otherUnpaidLeaveBox = (WNumberEditor) line.get(9);
		EmpColRow.appendCellChild(otherUnpaidLeaveBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(otherUnpaidLeaveBox.getComponent(), "100%");

		// Holiday
		WNumberEditor holidayBox = (WNumberEditor) line.get(10);
		EmpColRow.appendCellChild(holidayBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(holidayBox.getComponent(), "100%");

		// Weekend
		WNumberEditor weekendBox = (WNumberEditor) line.get(11);
		EmpColRow.appendCellChild(weekendBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(weekendBox.getComponent(), "100%");

		// Absent
		WNumberEditor absentBox = (WNumberEditor) line.get(12);
		EmpColRow.appendCellChild(absentBox.getComponent(), 2);
		ZKUpdateUtil.setWidth(absentBox.getComponent(), "100%");
		
		EmpColRow.appendCellChild(reasonBox, 2);
		reasonBox.setMultiline(true);
		ZKUpdateUtil.setWidth(reasonBox, "100%");
		
		//
		presentDaysBox.addValueChangeListener(this);
		annualLeaveBox.addValueChangeListener(this);
		casualLeaveBox.addValueChangeListener(this);
		medicalLeaveBox.addValueChangeListener(this);
		maternityLeaveBox.addValueChangeListener(this);
		otherPaidLeaveBox.addValueChangeListener(this);
		otherUnpaidLeaveBox.addValueChangeListener(this);
		holidayBox.addValueChangeListener(this);
		weekendBox.addValueChangeListener(this);
		absentBox.addValueChangeListener(this);
		//
	}

	private void getEmpData() {
		//
		String extq = "";

		String sql = " select emp.HR_Employee_ID from HR_Employee emp where emp.status in ( 'IP','PT' )  "
				+ " and emp.C_BPartner_ID = " + C_BPartner_ID + " " + "	order by emp.value ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				HR_Employee_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	MLookup g_orgL = null;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		empField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		empField.addValueChangeListener(this);

		//
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		dateLabel.setText("Request Date");

		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;

		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("background-color: #eaf0ff");
		//
		row1.appendCellChild(new Label(), 3);
		//
		KeyNamePair[] periodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setName("selectionLocator");

		for (int i = 0; i < periodKeyNamePair.length; i++) {
			periodField.appendItem(periodKeyNamePair[i].getName(), periodKeyNamePair[i]);
		}
		row1.appendCellChild(periodLabel, 1);
		row1.appendCellChild(periodField, 3);
		periodField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(periodField, "100%");
		periodLabel.setStyle("font-weight:bold; color: blue;");
		//

		empLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(empLabel.rightAlign(), 1);
		row1.appendCellChild(empField.getComponent(), 3);

		row1.appendCellChild(addBtn, 2);
		addBtn.addActionListener(this);

		// row1.appendCellChild(orgLabel, 1);
		// row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgLabel.setStyle("font-weight:bold; color: blue;");

		row1.appendCellChild(new Label(), 3);

		grpSelectionPanel.appendChild(caption);

		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	//
	private KeyNamePair[] getPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select HR_Period_ID,name from HR_Period where isActive='Y' " + " and ad_client_id="
				+ AD_Client_ID 
				+ " order by c_year_id, periodno  ";

		return DB.getKeyNamePairs(sql, true);
	}
	//

	/**
	 * Get Array of getEmpCategory
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getEmpCategory() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT M_Emp_Category_ID,Name  FROM  M_Emp_Category  " + "WHERE  AD_Client_ID="
				+ AD_Client_ID + " AND IsActive = 'Y' " + "  and  m_Emp_category_id in(WITH RECURSIVE "
				+ "				 included_m_Emp_category(m_Emp_category_id, m_Emp_category_parent_id) AS (  "
				+ "						SELECT m_Emp_category_id, m_Emp_category_parent_id FROM "
				+ "						m_Emp_category WHERE name = 'Feed' and ad_client_id = " + AD_Client_ID
				+ "						 UNION "
				+ "					SELECT pc.m_Emp_category_id, pc.m_Emp_category_parent_id "
				+ "						FROM included_m_Emp_category pcr, m_Emp_category pc "
				+ "						WHERE pc.m_Emp_category_parent_id = pcr.m_Emp_category_id) "
				+ "						SELECT m_Emp_category_id "
				+ "						FROM included_m_Emp_category)" + " " + "  ORDER BY Name";

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Emp_Category", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**************************************************************************
	 * Create Main Panel. Called when changing Emp
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		m_selectionEmpList.clear();
		//
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpEmpPanel);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		confirmPanel.setStyle("border: normal;position:absolute; top:90%;left: 70%; right:1%;overflow:auto");
		//
		confirmPanel.setEnabled("Ok", true);
	} // createMainPanel

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		// Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (source == periodField) {

			period_ID = 0;
			ListItem listitemEmp = periodField.getSelectedItem();
			Object EmpFieldvalue = null;
			KeyNamePair EmpFieldKeyNamePair = null;
			if (listitemEmp != null) {
				EmpFieldKeyNamePair = (KeyNamePair) listitemEmp.getValue();
				EmpFieldvalue = EmpFieldKeyNamePair.getKey();
				period_ID = Integer.valueOf(EmpFieldvalue + "").intValue();
			}

			clearViewPanel();
			// addEmpData();
		} else if (source instanceof Button) {
			String btnName = "";
			Button btn = (Button) source;
			btnName = btn.getName();
			//
			if (btnName != null && btnName.equals("btnOk")) {
				isCheck();
			} else if (btnName != null && btnName.equals("btnCancel")) {
				SessionManager.getAppDesktop().closeActiveWindow();
			} else if (source == addBtn) {

				if (HR_Employee_ID > 0) {

					String sql = "select HR_Attendance_ID from HR_Attendance  where HR_Period_ID = " + period_ID
							+ " and HR_Employee_ID = " + HR_Employee_ID 
							//+ " and isActive ='N' "
							+ " ";
					int HR_Attendance_ID = DB.getSQLValue(null, sql);
					
					if(HR_Attendance_ID > 0) {
						MHRAttendance atten = new MHRAttendance(Env.getCtx(), HR_Attendance_ID, null);
						if(atten.isProcessed() && atten.isActive()) {
							clearSelectionField();
							FDialog.error(m_WindowNo, form, "Error", "Attendence Record for the period is already processed");
 							return;
						}					
					}

					WNumberEditor totalDaysBox = new WNumberEditor();
					WNumberEditor presentDaysBox      = new WNumberEditor();
					WNumberEditor annualLeaveBox      = new WNumberEditor();
					WNumberEditor casualLeaveBox      = new WNumberEditor();
					WNumberEditor medicalLeaveBox     = new WNumberEditor();
					WNumberEditor maternityLeaveBox   = new WNumberEditor();
					WNumberEditor otherPaidLeaveBox   = new WNumberEditor();
					WNumberEditor otherUnpaidLeaveBox = new WNumberEditor();
					WNumberEditor holidayBox          = new WNumberEditor();
					WNumberEditor weekendBox          = new WNumberEditor();
					WNumberEditor absentBox           = new WNumberEditor();
					Textbox reasonBox = new Textbox();
					// Optional: set default values
					totalDaysBox.setValue(Env.ZERO);
					presentDaysBox.setValue(Env.ZERO);
					annualLeaveBox.setValue(Env.ZERO);
					casualLeaveBox.setValue(Env.ZERO);
					medicalLeaveBox.setValue(Env.ZERO);
					maternityLeaveBox.setValue(Env.ZERO);
					otherPaidLeaveBox.setValue(Env.ZERO);
					otherUnpaidLeaveBox.setValue(Env.ZERO);
					holidayBox.setValue(Env.ZERO);
					weekendBox.setValue(Env.ZERO);
					absentBox.setValue(Env.ZERO);

					if(HR_Attendance_ID > 0) {
						MHRAttendance atten = new MHRAttendance(Env.getCtx(), HR_Attendance_ID, null);
						//
						totalDaysBox.setValue(atten.getDay());
					    presentDaysBox.setValue(atten.getPresent());
					    annualLeaveBox.setValue(atten.getAnnualLeave());
					    casualLeaveBox.setValue(atten.getCasualLeave());
					    medicalLeaveBox.setValue(atten.getMedicalLeave());
					    maternityLeaveBox.setValue(atten.getMaternityLeave());
					    otherPaidLeaveBox.setValue(atten.getOtherLeave1());
					    otherUnpaidLeaveBox.setValue(atten.getOtherLeave2());
					    holidayBox.setValue(atten.getFestivalHoliday());
					    weekendBox.setValue(atten.getWeeklyHoliday());
					    absentBox.setValue(atten.getUnauthorizedAbsent());
					    //
					    if(atten.get_ValueAsString("ExemptReason") != null)
					    	reasonBox.setValue(atten.get_ValueAsString("ExemptReason"));
					    //
					}

					// Line vector
					Vector line = new Vector<>();

					line.add(HR_Employee_ID);      // 0
					line.add(HR_Attendance_ID);    // 1

					line.add(totalDaysBox);        // 2  Total Days
					line.add(presentDaysBox);      // 3  Present Days
					line.add(annualLeaveBox);      // 4  Annual Leave
					line.add(casualLeaveBox);      // 5  Casual Leave
					line.add(medicalLeaveBox);     // 6  Medical Leave
					line.add(maternityLeaveBox);   // 7  Maternity Leave
					line.add(otherPaidLeaveBox);   // 8  Other Leave (Paid)
					line.add(otherUnpaidLeaveBox); // 9  Other Leave (Unpaid)
					line.add(holidayBox);          // 10 Holiday
					line.add(weekendBox);          // 11 Weekend
					line.add(absentBox);           // 12 Absent
					//
					line.add(reasonBox); //13
					//
					empDataList.add(line);
					addEmpData();
				}

				clearSelectionField();
			}
		} else if (source instanceof Label) {

		} else {
		}
	} // actionPerformed

	private void clearSelectionField() {
		empField.setValue(null);
		C_BPartner_ID = 0;
		HR_Employee_ID = 0;
	}

	private void clearViewPanel() {

		if (grpEmpPanel != null)
			grpEmpPanel.getChildren().clear();
		if (empDataListPanel != null)
			empDataListPanel.getChildren().clear();
		if (EmpRows != null) {
			EmpRows.getChildren().clear();
		}
		if (EmpColRow != null) {
			EmpColRow.getChildren().clear();
		}
		//
		if (h_empDataListPanel != null)
			h_empDataListPanel.getChildren().clear();
		if (h_EmpRows != null) {
			h_EmpRows.getChildren().clear();
		}
		if (h_EmpColRow != null) {
			h_EmpColRow.getChildren().clear();
		}

		//
		Caption title1 = new Caption("Employee");
		grpEmpPanel.getChildren().clear();
		grpEmpPanel.appendChild(title1);

		//
		h_empDataListPanel.appendChild(h_EmpLayout);
		grpEmpPanel.appendChild(h_empDataListPanel);

		empDataListPanel.appendChild(EmpLayout);
		grpEmpPanel.appendChild(empDataListPanel);

		//
		m_selectionEmpList.clear();
		empDataList.clear();
		reqLabelList.clear();

	}

	private void addEmpData() {
		addEmpPanel();
	}

	boolean isSave = false;

	private void isCheck() {

		if (isEntered) {
			return;
		} else {
			isEntered = true;
		}

		try {

			Timestamp dateRequested = (Timestamp) dateField.getValue();

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;// 29 July 09
				return;
			}
			//
			String sql1 = "SELECT EndDate-StartDate+1 FROM HR_Period WHERE HR_Period_ID = "+period_ID;
			int perioddays  = DB.getSQLValue(get_TrxName(), sql1);
			// 04 June 09
			String givenMovementList_msg = "<b><font size=1>Confirm Exception Request.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" 
					+ "<tr BGCOLOR='#C0C0C0'> "
					+ "<td><font size=-2>Employee ID</font></td>" 
					+ "<td colspan=3 ><font size=-2>Employee Name</font></td>"
					+ "<td><font size=-2>Present Days</font></td>"
					+ "<td><font size=-2>Annual Leave</font></td>"
					+ "<td><font size=-2>Casual Leave</font></td>"
					+ "<td><font size=-2>Medical Leave</font></td>"
					+ "<td><font size=-2>Maternity Leave</font></td>"
					+ "<td><font size=-2>Other Leave (Paid)</font></td>"
					+ "<td><font size=-2>Other Leave (Unpaid)</font></td>"
					+ "<td><font size=-2>Holiday</font></td>"
					+ "<td><font size=-2>Weekend</font></td>"
					+ "<td><font size=-2>Absent</font></td>"
					+ "<td><font size=-2>Total Days</font></td>"
					+ "</tr>";

			//
			boolean isAtLeastOneSelected = false;
			int HR_Attendance_ID = 0;
			//
			for (int i = 0; i < m_selectionEmpList.size(); i++) {
				if(isSelectionSelected(m_selectionEmpList.get(i))) {
					
					isAtLeastOneSelected = true;
					//
					Vector line = (Vector) empDataList.get(i);
					int emp_ID = (Integer) line.get(0);
					HR_Attendance_ID = (Integer) line.get(1);				
					MHREmployee emp = new MHREmployee(Env.getCtx(), emp_ID, null);
					//
					 
					//
					WNumberEditor totalDaysBox = (WNumberEditor) line.get(2);
					WNumberEditor presentDaysBox = (WNumberEditor) line.get(3);
					WNumberEditor annualLeaveBox = (WNumberEditor) line.get(4);
					WNumberEditor casualLeaveBox = (WNumberEditor) line.get(5);
					WNumberEditor medicalLeaveBox = (WNumberEditor) line.get(6);
					WNumberEditor maternityLeaveBox = (WNumberEditor) line.get(7);
					WNumberEditor otherPaidLeaveBox = (WNumberEditor) line.get(8);
					WNumberEditor otherUnpaidLeaveBox = (WNumberEditor) line.get(9);
					WNumberEditor holidayBox = (WNumberEditor) line.get(10);
					WNumberEditor weekendBox = (WNumberEditor) line.get(11);
					WNumberEditor absentBox = (WNumberEditor) line.get(12);
					//
					BigDecimal totalDays        = getValue(totalDaysBox);
					BigDecimal presentDays      = getValue(presentDaysBox);
					BigDecimal annualLeave      = getValue(annualLeaveBox);
					BigDecimal casualLeave      = getValue(casualLeaveBox);
					BigDecimal medicalLeave     = getValue(medicalLeaveBox);
					BigDecimal maternityLeave   = getValue(maternityLeaveBox);
					BigDecimal otherPaidLeave   = getValue(otherPaidLeaveBox);
					BigDecimal otherUnpaidLeave = getValue(otherUnpaidLeaveBox);
					BigDecimal holiday          = getValue(holidayBox);
					BigDecimal weekend          = getValue(weekendBox);
					BigDecimal absent           = getValue(absentBox);
					
					//
					if(  totalDays.intValue() > perioddays) {
						FDialog.error(m_WindowNo, form, "Error", "Attendance is not equal to available days in this period." +
			    				" Available day(s) in this period ="+perioddays);
						isEntered = false;// 29 July 09
						return;
					}
					
					//
					givenMovementList_msg = givenMovementList_msg + "<tr>" 
					+ "<td ><font size=-2>" + emp.getValue()+ "</font></td>" 
					+ "<td colspan=3><font size=-2>" + emp.getName() + "</font></td>"
					+ "<td><font size=-2>" + presentDays + "</font></td>"
				    + "<td><font size=-2>" + annualLeave + "</font></td>"
				    + "<td><font size=-2>" + casualLeave + "</font></td>"
				    + "<td><font size=-2>" + medicalLeave + "</font></td>"
				    + "<td><font size=-2>" + maternityLeave + "</font></td>"
				    + "<td><font size=-2>" + otherPaidLeave + "</font></td>"
				    + "<td><font size=-2>" + otherUnpaidLeave + "</font></td>"
				    + "<td><font size=-2>" + holiday + "</font></td>"
				    + "<td><font size=-2>" + weekend + "</font></td>"
				    + "<td><font size=-2>" + absent + "</font></td>"
				    + "<td><font size=-2>" + totalDays + "</font></td>"
				    + "</tr>";
					
					
				}
 			}

			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}
			//
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

			try {
				FDialog.ask(m_WindowNo, form, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							try {
								cmd_save();
							} catch (Exception e) {
								e.printStackTrace();
							}
							isEntered = false;// 29 July 09

						} else {

							isEntered = false;// 29 July 09
							return;

						}

						if (isSave) {
							if (info != null && !info.equals("")) {
								try {
									SessionManager.getAppDesktop().closeActiveWindow();
								} catch (Exception e3) {
									System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
								}
								if (info.contains("Error")) {
									FDialog.error(m_WindowNo, form, "Error", info);
								} else {
									info = ""
											// + "<font color=blue face=verdana>Make sure your printer is
											// ready.</font><br>"
											+ "<font size=2 face=verdana>" + info + "</n>";

									try {
										FDialog.ask(m_WindowNo, form, info, new Callback<Boolean>() {

											@Override
											public void onCallback(Boolean result) {
												if (result) {
												} else {
												}
											}
										});
									} catch (Exception e2) {
										// TODO: handle exception
									}
								}
							}
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}

		} catch (Exception e1) {
			isEntered = false;// 29 July 09
			e1.printStackTrace();
		}

	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		OK = true;
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		if (source == allselectField) {
			for (int i = 0; i < m_selectionEmpList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionEmpList.get(i);
				cb.setSelected(isSelectionSelected(source));
				//
			}
		} else {
			for (int i = 0; i < m_selectionEmpList.size(); i++) {
				Checkbox cb = (Checkbox) m_selectionEmpList.get(i);

				if (source == cb) {
				}
			}
			//
		}
	} // cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	private void cmd_save() throws Exception {
		save_request();
	}

	//
	private void save_request() throws Exception {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		//
		isSave = true;
		info = "";
		//
		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			//
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}
			//
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				//
				int HR_Attendance_ID = 0;
				int emp_ID  = 0;
				for (int i = 0; i < m_selectionEmpList.size(); i++) {
					if(isSelectionSelected(m_selectionEmpList.get(i))) {
						
 						//
						Vector line = (Vector) empDataList.get(i);
						emp_ID = (Integer) line.get(0);
						HR_Attendance_ID = (Integer) line.get(1);				
						MHREmployee emp = new MHREmployee(Env.getCtx(), emp_ID, null);
						//
						WNumberEditor totalDaysBox = (WNumberEditor) line.get(2);
						WNumberEditor presentDaysBox = (WNumberEditor) line.get(3);
						WNumberEditor annualLeaveBox = (WNumberEditor) line.get(4);
						WNumberEditor casualLeaveBox = (WNumberEditor) line.get(5);
						WNumberEditor medicalLeaveBox = (WNumberEditor) line.get(6);
						WNumberEditor maternityLeaveBox = (WNumberEditor) line.get(7);
						WNumberEditor otherPaidLeaveBox = (WNumberEditor) line.get(8);
						WNumberEditor otherUnpaidLeaveBox = (WNumberEditor) line.get(9);
						WNumberEditor holidayBox = (WNumberEditor) line.get(10);
						WNumberEditor weekendBox = (WNumberEditor) line.get(11);
						WNumberEditor absentBox = (WNumberEditor) line.get(12);
						
						Textbox reasonBox = (Textbox) line.get(13);
						//
						BigDecimal totalDays        = getValue(totalDaysBox);
						BigDecimal presentDays      = getValue(presentDaysBox);
						BigDecimal annualLeave      = getValue(annualLeaveBox);
						BigDecimal casualLeave      = getValue(casualLeaveBox);
						BigDecimal medicalLeave     = getValue(medicalLeaveBox);
						BigDecimal maternityLeave   = getValue(maternityLeaveBox);
						BigDecimal otherPaidLeave   = getValue(otherPaidLeaveBox);
						BigDecimal otherUnpaidLeave = getValue(otherUnpaidLeaveBox);
						BigDecimal holiday          = getValue(holidayBox);
						BigDecimal weekend          = getValue(weekendBox);
						BigDecimal absent           = getValue(absentBox);
						
						MHRAttendance atten = new MHRAttendance(Env.getCtx(), HR_Attendance_ID, get_TrxName());
						atten.setDay(totalDays);					
 						atten.setPresent(presentDays);
						atten.setAnnualLeave(annualLeave);
						atten.setCasualLeave(casualLeave);
						atten.setMedicalLeave(medicalLeave);
						atten.setMaternityLeave(maternityLeave);
						atten.setOtherLeave1(otherPaidLeave);
						atten.setOtherLeave2(otherUnpaidLeave);
						atten.setFestivalHoliday(holiday);
						atten.setWeeklyHoliday(weekend);
						atten.setUnauthorizedAbsent(absent);
						
						if(HR_Attendance_ID <= 0) {
							atten.setHR_Period_ID(period_ID);
							atten.setHR_Employee_ID(emp_ID);
							atten.setValue(emp.getValue());
							atten.setAD_Org_ID(emp.getAD_Org_ID());
						}
						
						atten.setIsActive(true);
						atten.setProcessed(true);
						//
						
						if(reasonBox.getValue() != null) {
							atten.set_ValueOfColumn("ExemptReason", reasonBox.getValue());
						}
						
						//
						if(!atten.save()) {
							isSave = false;
							info =info+"\nError: Record Not saved for Emp- "+emp.getValue();
						}
						
					}
	 			}
				
				//
				if (isSave != false) {
					trx.commit();
					FDialog.error(m_WindowNo, form, "Message", "Saved Successfully");
					SessionManager.getAppDesktop().closeActiveWindow();
				} else {
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
				}

			} else { // Transaction is not active
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}

		} // ====End of try block on 2016-03-24
		catch (Exception e) {
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save." + e;
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
				FDialog.error(m_WindowNo, form, "Message", info + e1.getMessage());
			}
		} finally {
			if (trx != null)
				trx.close();
		}
		System.out.println("WSundrySales run process 1 end\n\n\n\n\n\n======================================");
		isSave = true;
	}

	private void save_request_data(boolean approval) {}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {

		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		//
		if (((String) name).equals("AD_Org_ID")) {
			AD_Org_ID = 0;
			if (value != null) {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			addEmpData();
		}
		// C_BPartner_ID
		if (((String) name).equals("C_BPartner_ID")) {
			C_BPartner_ID = 0;
			if (value != null) {
				C_BPartner_ID = Integer.parseInt(("" + value));
			}
			getEmpData();
		}
		
		if( source instanceof WNumberEditor) {
			updateDays();
		}
		
		//
	} // vetoableChange

	private void updateDays() {
		for (int i = 0; i < empDataList.size(); i++) {
			Vector line = (Vector) empDataList.get(i);
			
			WNumberEditor totalDaysBox = (WNumberEditor) line.get(2);
			WNumberEditor presentDaysBox = (WNumberEditor) line.get(3);
			WNumberEditor annualLeaveBox = (WNumberEditor) line.get(4);
			WNumberEditor casualLeaveBox = (WNumberEditor) line.get(5);
			WNumberEditor medicalLeaveBox = (WNumberEditor) line.get(6);
			WNumberEditor maternityLeaveBox = (WNumberEditor) line.get(7);
			WNumberEditor otherPaidLeaveBox = (WNumberEditor) line.get(8);
			WNumberEditor otherUnpaidLeaveBox = (WNumberEditor) line.get(9);
			WNumberEditor holidayBox = (WNumberEditor) line.get(10);
			WNumberEditor weekendBox = (WNumberEditor) line.get(11);
			WNumberEditor absentBox = (WNumberEditor) line.get(12);
			
			updateTotalDays( totalDaysBox, presentDaysBox, annualLeaveBox, casualLeaveBox,
				    medicalLeaveBox,  maternityLeaveBox, otherPaidLeaveBox, otherUnpaidLeaveBox,
				    holidayBox, weekendBox, absentBox
				);
			//
		}
		
	}

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		// Muntasim 20 May
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	public BigDecimal isAvailableEmps(int AD_Org_ID, int M_Locator_ID, int m_M_Emp_ID, int M_AttributeSetInstance_ID1) {
		StringBuffer sql = new StringBuffer("");
		BigDecimal avalQty = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		// by ayesha for std cost
		String extq = "";
		if (M_AttributeSetInstance_ID1 > 0) {
			extq = extq + " AND s.M_AttributeSetInstance_ID =" + M_AttributeSetInstance_ID1 + " ";
		}

		sql.append(" SELECT coalesce(sum( s.qtyonhand ),0) AS QtyAvailable" + // 2 19 Nov 09
				" 	FROM M_StorageOnhand s" + " WHERE " + " 	s.M_Locator_ID=" + M_Locator_ID + " 	AND s.M_Emp_ID="
				+ m_M_Emp_ID + extq);

		System.out.println("getEmpList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				avalQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return avalQty;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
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

	private BigDecimal getValue(WNumberEditor box) {
	    return box.getValue() == null ? Env.ZERO : (BigDecimal) box.getValue();
	}

	private void updateTotalDays(
	        WNumberEditor totalDaysBox,
	        WNumberEditor presentDaysBox,
	        WNumberEditor annualLeaveBox,
	        WNumberEditor casualLeaveBox,
	        WNumberEditor medicalLeaveBox,
	        WNumberEditor maternityLeaveBox,
	        WNumberEditor otherPaidLeaveBox,
	        WNumberEditor otherUnpaidLeaveBox,
	        WNumberEditor holidayBox,
	        WNumberEditor weekendBox,
	        WNumberEditor absentBox) {

	    BigDecimal total =
	            getValue(presentDaysBox)
	            .add(getValue(annualLeaveBox))
	            .add(getValue(casualLeaveBox))
	            .add(getValue(medicalLeaveBox))
	            .add(getValue(maternityLeaveBox))
	            .add(getValue(otherPaidLeaveBox))
	            .add(getValue(otherUnpaidLeaveBox))
	            .add(getValue(holidayBox))
	            .add(getValue(weekendBox))
	            .add(getValue(absentBox));

	    totalDaysBox.setValue(total);
	}
}
