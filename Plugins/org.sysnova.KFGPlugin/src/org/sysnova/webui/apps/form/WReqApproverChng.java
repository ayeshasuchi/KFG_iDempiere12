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

package org.sysnova.webui.apps.form;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.editor.WNumberEditor;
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
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MClientExt;
import org.compiere.model.MClient;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.sysnova.model.MLeaveApplication;
import org.sysnova.model.MRequisitionExt;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MRequisition;
import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.sysnova.model.X_LT_Test_Property;
import org.sysnova.model.X_T_DocWiseSupervisor;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFActivity;
import org.compiere.wf.MWFNode;
import org.sysnova.model.MHREmployee;
import org.sysnova.webui.factory.ApprovalWorkflow;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Html;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

public class WReqApproverChng extends ApprovalWorkflow
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WReqApproverChng.class);

	private ArrayList m_selectionList = new ArrayList();
	// private ArrayList mrList = new ArrayList();
	// private ArrayList all_activityList = new ArrayList();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	// private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;

	Properties ctx = Env.getCtx();
	String trxName = "WApprovalWorkflow";
	private int AD_Org_ID = 0;

	private String info = "";

	// ====================== Groupbox And Panel ======================

	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();

	private Groupbox grpReceivePanel = new Groupbox();

	Grid advLayout = new Grid();
	Rows advRows = advLayout.newRows();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Grid productLayout1 = new Grid();
	Rows productRows1 = productLayout1.newRows();

	Grid forwardLayout = new Grid();
	Rows forwardRows = forwardLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row productColRow1 = null;

	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();

	Row issueProductRow = null;
	Row issueProductColRow = null;

	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();

	Row rcvProductRow = null;
	Row rcvProductColRow = null;

	Panel parameterPanel = new Panel();
	Panel billPanel = new Panel();
	Panel billCheckPanel = new Panel();
	Panel forwardPanel = new Panel();
	Panel advPanel = new Panel();

	Panel issueDataListPanel = new Panel();
	Panel rcvDataListPanel = new Panel();

	// ============================ Header Part PO Info============================

	private Label pOrgLabel = new Label("Org");
	private Label pOrgField = new Label();

	private Label searchBPLabel = new Label("BP");
	private WSearchEditor searchBPField = null;

	private Label searchDocTypeLabel = new Label("Document Type");
	private Listbox searchDocTypeField = new Listbox();

	private Label rcvDateFromLabel = new Label("Date From");
	private WDateEditor rcvDateFromField = new WDateEditor();

	private Label rcvDateToLabel = new Label("Date To");
	private WDateEditor rcvDateToField = new WDateEditor();

	private Label searchDocNoLabel = new Label("Document No");
	private Textbox searchDocNoField = new Textbox();

	private Label searchAmtLabel = new Label("Amount");
	private WNumberEditor searchAmtField = new WNumberEditor();

	// ============================ Header Part Bill Submission
	// Info============================
	private Label docTypeLabel = new Label("Document Info");
	private Label docTypeField = new Label();

	private Label docNoLabel = new Label("Document No");
	private Label docNoField = new Label();

	private Label lHistory = new Label("Approval History");
	private Html fHistory = new Html();

	private Label answerLabel = new Label("Approve");
	private Listbox answerField = new Listbox();

	private Label msgLabel = new Label("Reason");
	private Textbox msgField = new Textbox();

	private Label amountLabel = new Label("Amount");
	private Label amountField = new Label();

	private Label forwardLabel = new Label("Forward To");
	private Listbox forwardField = new Listbox();

	private Label totalDocLabel = new Label("Total Document ");
	private Label totalDocField = new Label();

	Button detailBtn = null;

	int statusID = 0;
	boolean isSave = false;
	boolean isEntered = false;
	String versionNo = "v 2.1 2010/12/23";

	int search_DocType_ID = 0;
	int search_BPartner_ID = 0;
	BigDecimal searchAmt = null;
	int searchBy_ID = 0;
	String searchDocumentno = null;
	String orderBy = null;
	int answer_ID = 0;
	private MColumn m_column = null;

	int doctype_asc = 0;
	int rcvDate_asc = 0;
	int docNo_asc = 0;
	int bp_asc = 0;
	int amt_asc = 0;
	int prepared_asc = 0;

	int AD_User_ID = 0;
	int forwardTo_ID = 0;

	int orgID = 0;
	int C_Invoice_ID = 0;
	Boolean isComplete = false;

	private ArrayList m_activity_List = new ArrayList();
	int m_AD_WF_Activity_ID = 0;
	MWFActivity m_activity = null;

	Label otherInfoLabel = new Label("Other Info");
	Label otherInfoField = new Label("");

	//////////////////////////////
	private WSearchEditor forwardField2 = null;
	boolean IsTopEmployee = false;
	boolean IsTopEmployeeApproved = false;
	KeyNamePair[] forwardToPairchecking = null;
	private Label answerLabel2 = new Label("Approve");
	private Listbox answerField2 = new Listbox();
	private Label msgLabel2 = new Label("Reason"); // Message
	private Textbox msgField2 = new Textbox();
	private Label forwardLabel2 = new Label("Forward To");

	Row productColRowTop = null;
	Row productColRowNormal = null;

	private Label forwardLabel3 = new Label("Vetted To");
	private WSearchEditor forwardField3 = null;
	int Vetted_To_ID = 0;
	boolean isfinalApprover = false;
	ArrayList mailUserList = new ArrayList();
	private Button sentmailbtn = new Button("Select User To Send Mail");
	private Checkbox IspendingDocChange = new Checkbox();
	int C_Doctype_ID = 0;

	private Button refreshBtn = new Button("Refresh Document List");
	private WSearchEditor forwardField4 = null;

	int T_DocWiseSupervisor_ID = 0;
	boolean isAlternateSupExists = false;
	private Button removeSupBtn = new Button("Remove Alternate Approver");

	int actualSup_ID = 0;
	int current_Altsup_ID = 0;
	int final_Altsup_ID = 0;
	////////////////////////////////

	public WReqApproverChng() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();

			createSelectionPanel();
			createMainPanel();
			addReceiveLines();
			
			int login_AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
			if(actualSup_ID != login_AD_User_ID) {
				confirmPanel.setEnabled("Ok", false);
			}

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		// billSubmitDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		// AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		searchBPField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		searchBPField.addValueChangeListener(this);

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {
				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}
			}
		}

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);

		//////////////////////////
		forwardField2 = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		forwardField2.addValueChangeListener(this);
		// IsTopEmployee = getIsTopEmployee(AD_User_ID);

		forwardField3 = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		forwardField3.addValueChangeListener(this);

		forwardField4 = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		forwardField4.addValueChangeListener(this);

		String sql = "select C_Doctype_ID from C_Doctype where" + " ad_Client_ID = " + Env.getAD_Client_ID(Env.getCtx())
				+ "  and name ='Purchase Requisition With Workflow' ";

		C_Doctype_ID = DB.getSQLValue(null, sql);

	} // dynParameter

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {

		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("height:15%;width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);

		// grpIssuePanel.setStyle("height:6%; width:98%; position:absolute;
		// top:20%;background:#F0FFF0 ;overflow:auto"); // #FFEFD5 #F5FFFA
		// form.appendChild(grpIssuePanel);

		grpReceivePanel.setStyle("height:75%; width:100%;   top:10%;  background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);

		grpbillInfo.setStyle("height:30%; width:100%; top:64%; position:absolute; background:#FAF0E6; overflow:auto");
		// form.appendChild(grpbillInfo);

		confirmPanel.setStyle("height:15px; width:14%;position:absolute; left:86%;top:93.5%; overflow:auto");
		form.appendChild(confirmPanel);

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				// addProductLines();
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);

		Caption caption = new Caption("Search Option");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpHeaderPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background:#F5F5F5");

		Label t = new Label("Current Final Approver");
		t.setStyle("font-weight: bold;");
		row1.appendCellChild(t, 2);
		row1.appendCellChild(forwardField2.getComponent(), 3);
		ZKUpdateUtil.setWidth(forwardField2.getComponent(), "100%");
		forwardField2.setReadWrite(false);

		String sql = " Select T_DocWiseSupervisor_ID from T_DocWiseSupervisor where isactive ='Y'  "
				+ " and C_DocType_ID = " + C_Doctype_ID + " and (AD_User_ID <=0 or AD_User_ID is null) "
				+ " and supervisor_id = "+Env.getContextAsInt(Env.getCtx(), "#AD_User_ID")
						+ "";

		T_DocWiseSupervisor_ID = DB.getSQLValue(null, sql);

		t = new Label("Current Alternate Approver");
		t.setStyle("font-weight: bold;");
		row1.appendCellChild(t, 2);
		row1.appendCellChild(forwardField4.getComponent(), 3);
		ZKUpdateUtil.setWidth(forwardField4.getComponent(), "100%");
		forwardField4.setReadWrite(false);

		t = new Label("Pending Documents of Current Approver/Alternate Approver");
		t.setStyle("font-weight: bold;");
		row1.appendCellChild(t, 3);
		row1.appendCellChild(totalDocField, 1);
		

		t = new Label("Forward All Pending Documents To New Approver");
		t.setStyle("font-weight: bold;color: blue");
		row1.appendCellChild(t, 3);
		row1.appendCellChild(IspendingDocChange, 1);

		row1 = rows.newRow();
		row1.setStyle("background:#F5F5F5");

		t = new Label("New Final Approver");
		t.setStyle("font-weight: bold;");
		row1.appendCellChild(t, 2);
		row1.appendCellChild(forwardField3.getComponent(), 3);
		ZKUpdateUtil.setWidth(forwardField3.getComponent(), "100%");

		row1.appendCellChild(removeSupBtn, 3);
		removeSupBtn.addActionListener(this);
		removeSupBtn.setStyle("font-weight: bold;color: red");
		removeSupBtn.setEnabled(false);

		row1.appendCellChild(refreshBtn, 3);
		refreshBtn.addActionListener(this);
		refreshBtn.setStyle("font-weight: bold;color: blue");

		if (T_DocWiseSupervisor_ID > 0) {
			X_T_DocWiseSupervisor apprDoc = new X_T_DocWiseSupervisor(Env.getCtx(), T_DocWiseSupervisor_ID, null);

			MUser usr = new MUser(Env.getCtx(), apprDoc.getSupervisor_ID(), null);
			forwardField2.setValue("" + usr.getC_BPartner_ID());
			actualSup_ID = apprDoc.getSupervisor_ID();
			AD_User_ID = apprDoc.getSupervisor_ID();

			if (apprDoc.isAlternateSupervisor()) {
				usr = new MUser(Env.getCtx(), apprDoc.getAD_User_Supervisor_ID(), null);
				forwardField4.setValue("" + usr.getC_BPartner_ID());
				isAlternateSupExists = true;
				current_Altsup_ID = apprDoc.getAD_User_Supervisor_ID();
				AD_User_ID = apprDoc.getAD_User_Supervisor_ID();
				removeSupBtn.setEnabled(true);
			}
			
			totalDocField.setValue("" + getUserActivitiesCount());
		}
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  "
				+ " WHERE  isActive='Y' and docbasetype in ('SOO', 'POR') and AD_Client_ID=" + AD_Client_ID
				+ " ORDER BY name"; // 17 June 09

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getDocType

	private int getUserActivitiesCount() {
		int totalActivity = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ArrayList list = new ArrayList();

		String sql = " SELECT 	count(AD_WF_Activity_ID) as total_activity" + " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				// + " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID =
				// a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID"
				+ " and IsWaitingForVetting ='N' "
				/*
				 * + "  and ( " +
				 * "		( IsVetted='Y' and Vettedby_ID > 0 and NotVettedReason is not null and length(NotVettedReason) > 0 ) "
				 * +
				 * "		or (IsVetted='N' and (Vettedby_ID <= 0  or Vettedby_ID is null  ) )	"
				 * + "			" + "		)"
				 */
				+ "			)"
				// + " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and
				// bl.T_Bill_Checking_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND (a.AD_User_ID=?) " + " AND (case"
				// + " when tb.tablename = 'C_Order' then ordr.C_Order_ID"
				+ "  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				// + " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID"
				+ " end) is not null";

		// MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		// sql = role.addAccessSQL(sql, "a", true, false);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_User_ID);

			rs = pstmt.executeQuery();
			while (rs.next()) {
				totalActivity = rs.getInt(1);
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return totalActivity;
	} // loadActivities

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		if (source == searchDocTypeField) {
		} else if (source == searchDocNoField) {
		} else if (source == detailBtn) {
		} else if (source == sentmailbtn) {
		} else if (source == ldocType) {
		} else if (source == ldocNo) {
		} else if (source == lBP) {
		} else if (source == lAmt) {
		} else if (source == lPreparedBy) {
		} else if (source == lrcvDate) {
		} else if (source == answerField) {
		} else if (source == answerField2) {
		} else if (source == forwardField) {
		} else if (source == removeSupBtn) {
			removeAltSupervisor_check();
		} else if (source == refreshBtn) {
			addReceiveLines();
		} else if (source instanceof Checkbox || source instanceof Radio) {
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isComplete = false;
			if (isEntered == false) {
				isEntered = true;
				move_isCheck();
			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed

	private void removeAltSupervisor_check() {

		try {

			if (!isAlternateSupExists) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "No Alternate Approver found to remove.");
				isEntered = false;
				return;
			}

			if (C_Doctype_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory",
						"No Doctype found for with name 'Purchase Requisition With Workflow' ");
				isEntered = false;
				return;
			}

			if (actualSup_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Current Approver Not Found.");
				isEntered = false;
				return;
			}

			boolean isApproved = false;
			MUser user = new MUser(Env.getCtx(), actualSup_ID, null);
			MRole[] roles = getRoles(actualSup_ID);
			for (int i = 0; i < roles.length; i++) {
				MRole role = roles[i];

				BigDecimal roleAmt = role.getAmtApproval();
				if (roleAmt.compareTo(Env.ZERO) == 1) {
					isApproved = true;
					break;
				}
			}

			if (isApproved == false) {
				FDialog.error(m_WindowNo, form, "Error", "Role Approved Amount not found");
				isEntered = false;
				return;
			}

			if (IspendingDocChange.isSelected()) {
				boolean isSelected = false;

				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isSelected = true;
						Vector line = (Vector) m_activity_List.get(i);
						m_AD_WF_Activity_ID = (Integer) line.get(0);
						int doctype_ID = (Integer) line.get(1);
						int bp_ID = (Integer) line.get(3);
						String sdocNo = (String) line.get(2);
						BigDecimal amt = (BigDecimal) line.get(5);

						if (m_AD_WF_Activity_ID <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"No document is selected for giving approval.");
							isEntered = false;
							return;
						}

						if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Selected document is already processed from another window."
											+ " <br> Document No :" + sdocNo + "<br> Refresh List ");
							isEntered = false;
							return;
						}
					}
				}

				if (!isSelected) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected.");
					isEntered = false;
					return;
				}
			}

			String fw_msg = "";
			;
			String fw_name = "";

			if (actualSup_ID > 0) {
				MUser fwusr = new MUser(Env.getCtx(), actualSup_ID, null);
				fw_name = fwusr.getName();
				if (fwusr.getC_BPartner_ID() > 0) {
					MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(), null);
					fw_name = fw_bp.getName();
				}
			}

			fw_msg = fw_msg + "<br> New Approver will be <font color=blue size=3><b> " + fw_name + "</b> </font>";
			if (IspendingDocChange.isSelected()) {
				fw_msg = fw_msg + "<br><br> All Pending Requisition Documents "
						+ "will be forwarded to <font color=blue size=3><b> " + fw_name + "</b> </font> for approval.";
			}else {
				
				MUser fwusr = null;
				if(current_Altsup_ID > 0)
					fwusr= new MUser(Env.getCtx(), current_Altsup_ID, null);
				else
					fwusr= new MUser(Env.getCtx(), actualSup_ID, null);
				fw_name = fwusr.getName();
				if (fwusr.getC_BPartner_ID() > 0) {
					MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(), null);
					fw_name = fw_bp.getName();
				}
				
				fw_msg = fw_msg + "<br><br> All Pending Requisition Documents "
						+ "will be remained for"
						+ " <font color=blue size=3><b> " + fw_name + "</b> </font> for approval.";			
			
			}

			try {
				FDialog.ask(m_WindowNo, form, " Do you want to save ?</br>  " + fw_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							try {
								cmd_save_altSup();
							} catch (Exception e) {
								e.printStackTrace();
							}
							isEntered = false;

						} else {

							isEntered = false;
						}
					}

				});
			} catch (Exception e) {
				// TODO: handle exception
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}

	}

	private void cmd_save_altSup() {

		// ============= Re-Checkecing =======
		try {
			if (IspendingDocChange.isSelected()) {
				boolean isSelected = false;

				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isSelected = true;
						Vector line = (Vector) m_activity_List.get(i);
						m_AD_WF_Activity_ID = (Integer) line.get(0);
						int doctype_ID = (Integer) line.get(1);
						int bp_ID = (Integer) line.get(3);
						String sdocNo = (String) line.get(2);
						BigDecimal amt = (BigDecimal) line.get(5);

						if (m_AD_WF_Activity_ID <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"No document is selected for giving approval.");
							isEntered = false;
							return;
						}

						if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Selected document is already processed from another window."
											+ " <br> Document No :" + sdocNo + "<br> Refresh List ");
							isEntered = false;
							return;
						}
					}
				}

				if (!isSelected) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected.");
					isEntered = false;
					return;
				}
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
		// ==========End recheking=============

		Boolean iscommit = true;
		info = "";

		String logMsg = "";
		String textMsg = msgField.getValue();
		String docNo = "";

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WApprovalWorkflowReq"), true);
			// System.out.println("WApprovalWorkflowReq.java=====trx.getTrxName()::"+trx.getTrxName());
			// System.out.println("IsTransaction Active: "+trx.isActive());
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				MUser fwusr = new MUser(Env.getCtx(), actualSup_ID, get_TrxName());
				String fw_name = fwusr.getName();
				if (fwusr.getC_BPartner_ID() > 0) {
					MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(), get_TrxName());
					fw_name = fw_bp.getName();
				}

				if (IspendingDocChange.isSelected()) {
					boolean isSelected = false;

					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							isSelected = true;
							Vector line = (Vector) m_activity_List.get(i);
							int m_AD_WF_Activity_ID = (Integer) line.get(0);

							MWFActivity mactivity = new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, get_TrxName());

							if (mactivity.getAD_Table_ID() > 0) {
								MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(), get_TrxName());
								if (table.getTableName().equals("M_Requisition")) {
									MRequisition blchk = new MRequisition(Env.getCtx(), mactivity.getRecord_ID(),
											get_TrxName());
									docNo = blchk.getDocumentNo();
								}
							}

							boolean isSave = mactivity.forwardTo(actualSup_ID, textMsg);
							if (isSave == true) {
								if (actualSup_ID != mactivity.getAD_User_ID()) {
									iscommit = false;
									info = info + " Can not forward for next approval.Document No : " + docNo;

									logMsg = logMsg + " ;Can not forward.";
								} else {
									if (mactivity.getAD_Table_ID() > 0) {
										MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(),
												get_TrxName());
										if (table.getTableName().equals("M_Requisition")) {
											MRequisitionExt blchk = new MRequisitionExt(Env.getCtx(),
													mactivity.getRecord_ID(), get_TrxName());

											blchk.setIsHold(false);
											if (!blchk.save()) {
												iscommit = false;
												info = info
														+ " <br> Document could not be send. Please try again. ERP Document No : "
														+ blchk.getDocumentNo() + " , Document Status : "
														+ blchk.getDocStatus();

											}

											// sendMailRequisition(fwusr.getC_BPartner_ID(), blchk);
											// info=info+" Forwarded to "+fw_name+" for next approval. ERP Document No :
											// "+docNo;
										}
									}
								}
							} else {
								iscommit = false;
								info = "Error. Can not forward for next approval.Document No : " + docNo;

								logMsg = logMsg + " ; Can not forward; forwardTo() return false.";
							}

						}
					}

					info = info + " Forwarded to " + fw_name + " for next approval. ";

				}

				//
				X_T_DocWiseSupervisor supUpdate = new X_T_DocWiseSupervisor(Env.getCtx(), T_DocWiseSupervisor_ID,
						get_TrxName());

				supUpdate.setAD_User_Supervisor_ID(actualSup_ID);
				supUpdate.setIsAlternateSupervisor(false);
				

				if (!supUpdate.save()) {
					iscommit = false;
					info = "Error. Can not Update Approver for next approval.";

					logMsg = logMsg + " ; Can not forward; forwardTo() return false.";
				}else {
					current_Altsup_ID = actualSup_ID;
					
					MUser user = new MUser(Env.getCtx(), actualSup_ID, null);
					info=info+"<br> Approver - "+user.getC_BPartner().getName();
				}

				/////////////////////////////////////////////////

				if (iscommit == true) {

					logMsg = logMsg + " ;  Done";
					trx.commit();
					SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
					Date date1 = new Date();
					String beforeSaveLogMsg = " Document No : " + docNoField.getValue()
							+ " ; Save : Completed ; Approved : " + answer_ID + " ; Time : " + formatter1.format(date1);
					writeLogBeforeSave(beforeSaveLogMsg);
					clear();
					// FDialog.info(m_WindowNo, form, info);

				} else {
					isSave = false;
					iscommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();

						// =========For Log

						logMsg = logMsg + " ;  Rolled Back. isCommit false.";

					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
					// System.out.println("Transaction has rollbacked");
					// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
				}
			} else { // Transaction is not active

				// =========For Log
				iscommit = false;
				info = info + "Error. Rolled Back ";
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();
				logMsg = logMsg + " ; Time : " + formatter.format(date) + " ;  Rolled Back. Transaction is not active.";

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				// System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to
				// Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
				// FDialog.info(m_WindowNo, this, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			iscommit = false;
			info = info + "Error. Rolled Back ";

			// =========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();
			logMsg = logMsg + " ; Time : " + formatter.format(date) + " ;  Rolled Back. Exception Found.";

			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			// FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
			// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);

		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			// =====For Log
			writeLog(logMsg);
			if (iscommit) {
				FDialog.info(m_WindowNo, form, "info", info);
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
			
			try {
				SessionManager.getAppDesktop().closeActiveWindow();
			} catch (Exception e3) {
				System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
			}
			
			// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
		}	
	}

	private ArrayList getUserActivities() {

		String sqlCondition = "";
		String sqlOrderBy = " activityCreatedDate ";

		if (search_DocType_ID > 0) {
			sqlCondition = sqlCondition + " and docType_ID = " + search_DocType_ID;
		}

		if (search_BPartner_ID > 0) {
			sqlCondition = sqlCondition + " and  C_BPartner_ID = " + search_BPartner_ID;
		}
		if (searchAmt != null) {
			sqlCondition = sqlCondition + " and  amount = " + searchAmt;
		}
		if (searchDocumentno != null && !searchDocumentno.equals("")) {
			sqlCondition = sqlCondition + " and  documentno = '" + searchDocumentno + "'";
		}

		Timestamp rcvDateFrom = (Timestamp) rcvDateFromField.getValue();
		Timestamp rcvDateTo = (Timestamp) rcvDateToField.getValue();

		if (rcvDateFrom != null) {
			Timestamp prevDay = new Timestamp(rcvDateFrom.getTime() - (1000 * 60 * 60 * 24));
			sqlCondition = sqlCondition + " and  activityCreatedDate > '" + prevDay + "'";
		}
		if (rcvDateTo != null) {
			Timestamp nextDay = new Timestamp(rcvDateTo.getTime() + (1000 * 60 * 60 * 24));
			sqlCondition = sqlCondition + " and  activityCreatedDate < '" + nextDay + "'";
		}

		// =============Order by =====

		if (orderBy != null && orderBy.equals("ldocType")) {
			sqlOrderBy = " docTypeName asc ";
			if (doctype_asc == 1)
				sqlOrderBy = " docTypeName desc";
		} else if (orderBy != null && orderBy.equals("ldocNo")) {
			sqlOrderBy = " documentno asc ";
			if (docNo_asc == 1)
				sqlOrderBy = " documentno desc";
		} else if (orderBy != null && orderBy.equals("lBP")) {
			sqlOrderBy = " bpname asc ";
			if (bp_asc == 1)
				sqlOrderBy = " bpname desc";
		} else if (orderBy != null && orderBy.equals("lAmt")) {
			sqlOrderBy = " amount asc ";
			if (amt_asc == 1)
				sqlOrderBy = " amount desc";
		} else if (orderBy != null && orderBy.equals("lPreparedBy")) {
			sqlOrderBy = " preparedBy_name asc ";
			if (prepared_asc == 1)
				sqlOrderBy = " preparedBy_name desc";

		} else if (orderBy != null && orderBy.equals("lrcvDate")) {
			sqlOrderBy = " activityCreatedDate asc ";
			if (rcvDate_asc == 1)
				sqlOrderBy = " activityCreatedDate desc";
		}

		// =======

		int MAX_ACTIVITIES_IN_LIST = MSysConfig.getIntValue("MAX_ACTIVITIES_IN_LIST", 300,
				Env.getAD_Client_ID(Env.getCtx()));
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ArrayList list = new ArrayList();

		String sql = "Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
				+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
				+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
				+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
				+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name"
				+ " From (" + " SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate" + " ,(case"
				// + " when tb.tablename = 'C_Order' then ordr.C_DocType_ID"
				+ " when tb.tablename = 'M_Requisition' then rq.C_DocType_ID "
				// + " when tb.tablename = 'T_Bill_Checking' then bl.C_DocType_ID "
				// + " when tb.tablename = 'T_Challan' then tc.C_DocType_ID"
				+ " end) as docType_ID" + " ,(case"
				// + " when tb.tablename = 'C_Order' then ordr.documentno"
				+ " when tb.tablename = 'M_Requisition' then rq.documentno "
				// + " when tb.tablename = 'T_Bill_Checking' then bl.documentno "
				// + " when tb.tablename = 'T_Challan' then tc.documentno"
				+ " end) as documentno" + " ,(case"
				// + " when tb.tablename = 'C_Order' then ordr.C_BPartner_ID "
				+ " when tb.tablename = 'M_Requisition' then (Select C_BPartner_ID from ad_user usr where usr.ad_user_ID=rq.AD_User_ID)"
				// + " when tb.tablename = 'T_Bill_Checking' then bl.C_BPartner_ID"
				+ " end) as C_BPartner_ID" + " ,(case"
				// + " when tb.tablename = 'C_Order' then ordr.grandtotal"
				+ " when tb.tablename = 'M_Requisition' then rq.totallines"
				// + " when tb.tablename = 'T_Bill_Checking' then bl.net_payable "
				// + " when tb.tablename = 'T_Challan' then tc.grandtotal"
				+ " end) as amount" + " ,(case"
				// + " when tb.tablename = 'C_Order' then ordr.createdby"
				+ "  when tb.tablename = 'M_Requisition' then rq.createdby"
				// + " when tb.tablename = 'T_Bill_Checking' then bl.checked_by_ID "
				// + " when tb.tablename = 'T_Challan' then tc.createdby"
				+ "  end) as preparedby_ID" + " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				// + " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID =
				// a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID"
				+ " and IsWaitingForVetting ='N' " + ")"
				// + " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and
				// bl.T_Bill_Checking_ID = a.record_ID)"
				// + " left join t_challan tc on (tb.tablename = 'T_Challan' and tc.T_Challan_ID
				// = a.record_ID) "
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND (a.AD_User_ID=?) " + " AND (case"
				// + " when tb.tablename = 'C_Order' then ordr.C_Order_ID"
				+ "  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				// + " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				// + " when tb.tablename = 'T_Challan' then tc.T_Challan_ID "
				+ " end) is not null" + " ORDER BY a.Created ) main" + " where 1=1 " + sqlCondition + " order by "
				+ sqlOrderBy;

		// int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		sql = role.addAccessSQL(sql, "a", true, false);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl = 0;
		try {
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setInt(1, AD_User_ID);
			/*
			 * pstmt.setInt (2, AD_User_ID); pstmt.setInt (3, AD_User_ID); pstmt.setInt (4,
			 * AD_User_ID);
			 */
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // ==AD_WF_Activity_ID
				line.add(rs.getInt(2)); // == docType_ID
				line.add(rs.getString(3)); // === documentno
				line.add(rs.getInt(4)); // ==== C_BPartner_ID
				line.add(rs.getInt(5)); // ==== preparedby_ID
				line.add(rs.getBigDecimal(6)); // ===amount
				line.add(rs.getTimestamp(7)); // ===activityCreatedDate

				// list.add (rs.getInt(1));
				list.add(line);

				if (list.size() > MAX_ACTIVITIES_IN_LIST && MAX_ACTIVITIES_IN_LIST > 0) {
					log.warning("More then 300 Activities - ignored");
					break;
				}
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return list;
	} // loadActivities

	Label ldocType = new Label("Document Type");
	Label ldocNo = new Label("Document No");
	Label lBP = new Label("Business Partner");
	Label lAmt = new Label("Amount (BDT) ");
	Label lPreparedBy = new Label("Prepared By");
	Label lrcvDate = new Label("Receive Date");

	public void addReceiveLines() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}

		m_selectionList.clear();
		// mrList.clear();
		// all_activityList.clear();

		rcvProductColRow = rcvProductRows.newRow();

		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// rcvProductColRow.appendCellChild(t,1);

		t = new Label("Serial No");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lrcvDate, 1);
		lrcvDate.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Document Type");
		ldocType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocType, 1);
		ldocType.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Document No");
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocNo, 1);
		ldocNo.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Business Partner");
		lBP.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lBP, 1);
		lBP.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Amount");
		lAmt.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lAmt, 1);
		lAmt.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Prepared By");
		lPreparedBy.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lPreparedBy, 1);
		lPreparedBy.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Prepared By");
		Label expectedDate = new Label("Expected Date");
		expectedDate.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(expectedDate, 1);
		// lPreparedBy.addEventListener(Events.ON_CLICK, this);

		t = new Label("Vetted");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Vetted By ");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Hold Status");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "Documents waiting for approval";

		m_activity_List.clear();
		m_activity_List = getUserActivities();
		for (int i = 0; i < m_activity_List.size(); i++) {
			// int m_activity_ID=(Integer)m_activity_List.get(i);
			Vector line = (Vector) m_activity_List.get(i);
			addDisplay(i + 1, line);
		}

		Caption title = new Caption(title1);
		grpReceivePanel.appendChild(title);
	} // addBOMLines

	public void addReceiveLines1() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}

		m_selectionList.clear();
		// mrList.clear();
		// all_activityList.clear();

		rcvProductColRow = rcvProductRows.newRow();

		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Serial No");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lrcvDate, 1);
		lrcvDate.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Document Type");
		ldocType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocType, 1);
		ldocType.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Document No");
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocNo, 1);
		ldocNo.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Business Partner");
		lBP.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lBP, 1);
		lBP.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Amount");
		lAmt.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lAmt, 1);
		lAmt.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Prepared By");
		lPreparedBy.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lPreparedBy, 1);
		lPreparedBy.addEventListener(Events.ON_CLICK, this);

		// t = new Label("Prepared By");
		Label expectedDate = new Label("Expected Date");
		expectedDate.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(expectedDate, 1);
		// lPreparedBy.addEventListener(Events.ON_CLICK, this);

		t = new Label("Vetted");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Vetted By ");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		t = new Label("Hold Status");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t, 1);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1 = "Documents waiting for approval";

		m_activity_List.clear();
		m_activity_List = getUserActivities();
		for (int i = 0; i < m_activity_List.size(); i++) {
			// int m_activity_ID=(Integer)m_activity_List.get(i);
			Vector line = (Vector) m_activity_List.get(i);
			addDisplay(i + 1, line);
		}

		Caption title = new Caption(title1);
		grpReceivePanel.appendChild(title);
	} // addBOMLines

	public void addDisplay(int sl, Vector aline) // int activity_ID
	{
		rcvProductColRow = rcvProductRows.newRow();

		int activity_ID = (Integer) aline.get(0);
		int doctype_ID = (Integer) aline.get(1);
		String documentno = (String) aline.get(2);
		int bp_ID = (Integer) aline.get(3);
		int preparedBy_ID = (Integer) aline.get(4);
		BigDecimal payAmt = (BigDecimal) aline.get(5);
		Timestamp rcvDate = (Timestamp) aline.get(6);

		// Vector line =new Vector();

		MWFActivity activity = new MWFActivity(Env.getCtx(), activity_ID, null);
		MTable table = new MTable(Env.getCtx(), activity.getAD_Table_ID(), null);
		MDocType dt = null;
		MBPartner partner = null;
		MBPartner preparedBy = null;
		MUser puser = null;

		if (doctype_ID > 0)
			dt = new MDocType(Env.getCtx(), doctype_ID, null);
		if (bp_ID > 0)
			partner = new MBPartner(Env.getCtx(), bp_ID, null);
		if (preparedBy_ID > 0) {
			puser = new MUser(Env.getCtx(), preparedBy_ID, null);
			if (puser.getC_BPartner_ID() > 0)
				preparedBy = new MBPartner(Env.getCtx(), puser.getC_BPartner_ID(), null);
		}

		Checkbox cb = new Checkbox();
		// cb.setImage("/images/Cancel16.png");
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		// rcvProductColRow.appendCellChild(cb,1);
		m_selectionList.add(cb);

		Label serialNolabel = new Label();
		serialNolabel.setValue("" + sl);
		rcvProductColRow.appendCellChild(serialNolabel, 1);

		Label rcvDatelabel = new Label();
		rcvDatelabel.setValue("" + rcvDate);
		rcvProductColRow.appendCellChild(rcvDatelabel, 1);

		Label docTypelabel = new Label();
		docTypelabel.setValue("");
		rcvProductColRow.appendCellChild(docTypelabel, 1);

		Label docNolabel = new Label();
		docNolabel.setValue("");
		docNolabel.setValue("" + documentno);
		rcvProductColRow.appendCellChild(docNolabel, 1);

		Label bplabel = new Label();
		bplabel.setValue("");
		rcvProductColRow.appendCellChild(bplabel, 1);

		Label amountlabel = new Label();
		if (payAmt != null) {
			DecimalFormat df = new DecimalFormat("#,###");
			String net_payable = df.format(payAmt.setScale(0, BigDecimal.ROUND_HALF_UP));
			amountlabel.setValue("" + net_payable);
		} else {
			amountlabel.setValue("");
		}

		rcvProductColRow.appendCellChild(amountlabel, 1);

		Label preparedlabel = new Label();
		preparedlabel.setValue("");
		rcvProductColRow.appendCellChild(preparedlabel, 1);

		Label expectedDatelabel = new Label();
		expectedDatelabel.setValue("");
		rcvProductColRow.appendCellChild(expectedDatelabel, 1);

		Label isvetted = new Label();
		isvetted.setValue("");
		rcvProductColRow.appendCellChild(isvetted, 1);

		Label vettedby = new Label();
		vettedby.setValue("");
		rcvProductColRow.appendCellChild(vettedby, 1);

		Label holdStatus = new Label();
		holdStatus.setValue("");
		rcvProductColRow.appendCellChild(holdStatus, 1);

		if (doctype_ID > 0) {
			docTypelabel.setValue("" + dt.getName());

		}
		if (table.getTableName().equals("T_Bill_Checking")) {
			MBillChecking blchk = new MBillChecking(Env.getCtx(), activity.getRecord_ID(), null);
			docTypelabel.setValue(blchk.getbillType() + ", " + blchk.getBill_Payment_Type());
		}
		if (bp_ID > 0)
			bplabel.setValue("" + partner.getName());
		if (preparedBy_ID > 0) {
			String preparedByName = puser.getName();
			if (puser.getC_BPartner_ID() > 0)
				preparedByName = preparedBy.getName();
			if (table.getTableName().equals("T_Bill_Checking")) {
				MBillChecking blchk = new MBillChecking(Env.getCtx(), activity.getRecord_ID(), null);
				preparedlabel.setValue(preparedByName + ", " + blchk.getChecked_date());
			} else {
				preparedlabel.setValue(preparedByName);
			}
		}

		if (table.getTableName().equals("M_Requisition")) {
			MRequisitionExt blchk = new MRequisitionExt(Env.getCtx(), activity.getRecord_ID(), null);
			expectedDatelabel.setValue("" + blchk.getDateRequired());

			if (blchk.isVetted()) {
				isvetted.setValue("Vetted");
			} else {
				isvetted.setValue("Not Vetted");
			}

			if (blchk.getVettedby_ID() > 0) {
				MBPartner bpartner = MBPartner.get(Env.getCtx(), blchk.getVettedby_ID());
				vettedby.setValue("" + bpartner.getName());
			}

			if (blchk.IsHold()) {
				holdStatus.setValue("On Hold");
			}
		}

		/*
		 * PO po=activity.getPO(); int doctype_ID=0; int bp_ID=0; String docNo="";
		 * BigDecimal amt=Env.ZERO;
		 * 
		 * if(po != null) { int index = po.get_ColumnIndex("C_Doctype_ID"); if (index !=
		 * -1) { Integer bp = (Integer)po.get_Value(index); if (bp != null) { MDocType
		 * dt = MDocType.get(Env.getCtx(), bp.intValue());
		 * doctype_ID=dt.getC_DocType_ID(); if (dt != null)
		 * docTypelabel.setValue(""+dt.getName()); } }
		 * 
		 * index = po.get_ColumnIndex("DocumentNo"); if (index != -1){
		 * docNo=(String)po.get_Value(index);
		 * docNolabel.setValue(""+po.get_Value(index)); }
		 * 
		 * index = po.get_ColumnIndex("C_BPartner_ID"); if (index != -1) { Integer bp =
		 * (Integer)po.get_Value(index); if (bp != null) { MBPartner partner =
		 * MBPartner.get(Env.getCtx(), bp.intValue()); bp_ID=partner.getC_BPartner_ID();
		 * if (partner != null) bplabel.setValue(""+partner.getName()); } }
		 * 
		 * MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
		 * if(table.getTableName().equals("T_Bill_Checking")){ MBillChecking blchk = new
		 * MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
		 * amountlabel.setValue(""+blchk.getnet_payable()); amt=blchk.getnet_payable();
		 * } else{ index = po.get_ColumnIndex("grandTotal"); if (index != -1) {
		 * BigDecimal gt = (BigDecimal)po.get_Value(index); amountlabel.setValue(""+gt);
		 * amt=gt; } }
		 * 
		 * if(table.getTableName().equals("T_Bill_Checking")){ MBillChecking blchk = new
		 * MBillChecking (Env.getCtx(),activity.getRecord_ID(),null); MUser user =
		 * MUser.get(Env.getCtx(), blchk.getChecked_By_ID()); String
		 * fw_name=user.getName(); if(user.getC_BPartner_ID() > 0){ MBPartner fw_bp=new
		 * MBPartner(Env.getCtx(),user.getC_BPartner_ID(),null);
		 * fw_name=fw_bp.getName(); }
		 * 
		 * preparedlabel.setValue(fw_name+", "+blchk.getChecked_date()); } else{ index =
		 * po.get_ColumnIndex("createdBy");; //SalesRep_ID Integer sr = null; if (index
		 * != -1){ sr = (Integer)po.get_Value(index); if (sr != null) { MUser user =
		 * MUser.get(Env.getCtx(), sr.intValue()); if (user != null)
		 * preparedlabel.setValue(user.getName()); } } } }
		 * 
		 * line.add(activity_ID); line.add(doctype_ID); line.add(bp_ID);
		 * line.add(docNo); line.add(amt); mrList.add(line);
		 * 
		 * if(all_activityList == null || all_activityList.size() <= 0)
		 * all_activityList=mrList;
		 */

	} // addDisplay

	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try {

			if (C_Doctype_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory",
						"No Doctype found for with name 'Purchase Requisition With Workflow' ");
				isEntered = false;
				return;
			}

			if (final_Altsup_ID <= 0) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select New Final Approver");
				isEntered = false;
				return;
			}

			if (final_Altsup_ID == actualSup_ID) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Correct New Final Approver");
				isEntered = false;
				return;
			}

			if (isAlternateSupExists) {
				if (final_Altsup_ID == current_Altsup_ID) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "Select Correct New Final Approver");
					isEntered = false;
					return;
				}
			}

			boolean isApproved = false;
			MUser user = new MUser(Env.getCtx(), final_Altsup_ID, null);
			MRole[] roles = getRoles(final_Altsup_ID);
			for (int i = 0; i < roles.length; i++) {
				MRole role = roles[i];

				BigDecimal roleAmt = role.getAmtApproval();
				if (roleAmt.compareTo(Env.ZERO) == 1) {
					isApproved = true;
					break;
				}
			}

			if (isApproved == false) {
				FDialog.error(m_WindowNo, form, "Error", "Role Approved Amount not found");
				isEntered = false;
				return;
			}

			if (IspendingDocChange.isSelected()) {
				boolean isSelected = false;

				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isSelected = true;
						Vector line = (Vector) m_activity_List.get(i);
						m_AD_WF_Activity_ID = (Integer) line.get(0);
						int doctype_ID = (Integer) line.get(1);
						int bp_ID = (Integer) line.get(3);
						String sdocNo = (String) line.get(2);
						BigDecimal amt = (BigDecimal) line.get(5);

						if (m_AD_WF_Activity_ID <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"No document is selected for giving approval.");
							isEntered = false;
							return;
						}

						if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Selected document is already processed from another window."
											+ " <br> Document No :" + sdocNo + "<br> Refresh List ");
							isEntered = false;
							return;
						}
					}
				}

				if (!isSelected) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected.");
					isEntered = false;
					return;
				}
			}

			String fw_msg = "";
			;
			String fw_name = "";

			if (final_Altsup_ID > 0) {
				MUser fwusr = new MUser(Env.getCtx(), final_Altsup_ID, null);
				fw_name = fwusr.getName();
				if (fwusr.getC_BPartner_ID() > 0) {
					MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(), null);
					fw_name = fw_bp.getName();
				}
			}

			fw_msg = fw_msg + "<br> New Approver will be <font color=blue size=3><b> " + fw_name + "</b> </font>";
			if (IspendingDocChange.isSelected()) {
				fw_msg = fw_msg + "<br><br> All Pending Requisition Documents "
						+ "will be forwarded to <font color=blue size=3><b> " + fw_name + "</b> </font> for approval.";
			}else {
				
				MUser fwusr = null;
				if(current_Altsup_ID > 0)
					fwusr= new MUser(Env.getCtx(), current_Altsup_ID, null);
				else
					fwusr= new MUser(Env.getCtx(), actualSup_ID, null);
				fw_name = fwusr.getName();
				if (fwusr.getC_BPartner_ID() > 0) {
					MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(), null);
					fw_name = fw_bp.getName();
				}
				
				fw_msg = fw_msg + "<br><br> All Pending Requisition Documents "
						+ "will be remained for"
						+ " <font color=blue size=3><b> " + fw_name + "</b> </font> for approval.";			
			}

			try {
				FDialog.ask(m_WindowNo, form, " Do you want to save ?</br>  " + fw_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							try {
								cmd_save();
							} catch (Exception e) {
								e.printStackTrace();
							}
							isEntered = false;

						} else {

							isEntered = false;
						}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
	}

	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_PurchaseRequisition)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private int getApprovalCount(int record_ID) {

		int sl_no = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "";

		sql = " Select count(record_id) sl" + " from ad_wf_eventAudit eva"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)"
				+ " where  eva.ad_table_id in (select ad_table_id from ad_table t where tablename='T_Bill_Checking') "
				+ " and record_id= " + record_ID + " and wn.action='C' ";

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				sl_no = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
			pstmt = null;
			rs = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				pstmt = null;
				rs = null;
			} catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sl_no;
	}

	private int getProcessedDoc(int record_ID) {

		int existrecordID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "";

		sql = " Select a.AD_WF_Activity_ID " + " From AD_WF_Activity a"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=" + AD_Client_ID
				+ " AND a.AD_User_ID=" + AD_User_ID + " and a.AD_WF_Activity_ID = " + record_ID;

		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				existrecordID = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
			pstmt = null;
			rs = null;
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt != null)
					pstmt.close();
				pstmt = null;
				rs = null;
			} catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return existrecordID;
	}

	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */
	int selectedIndex = -1;

	private void cmd_selection(Object source) {
		selectedIndex = -1;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {

			} else {
				Checkbox cd = (Checkbox) m_selectionList.get(i);
				cd.setSelected(false);
			}
		}

	} // cmd_selection

	private boolean checkifIsTopEmployeeApproved(int ad_Table_ID, int record_ID) {

		boolean TopEmployeeApproved = false;
		MRequisition blchk = new MRequisition(Env.getCtx(), record_ID, null);

		String sql = "  select awe.ad_wf_eventaudit_id  \n" + "from ad_wf_eventaudit awe \n"
				+ "join ad_user au on(au.ad_user_id = awe.ad_user_id)\n" + "where awe.ad_table_id =" + ad_Table_ID
				+ " and awe.record_id =" + record_ID + " and awe.ad_user_id != " + AD_User_ID
				+ " and awe.ad_user_id != " + blchk.getCreatedBy() + "\n" + "and au.c_bpartner_id in (\n"
				+ " select he.c_bpartner_id\n" + "    from  hr_employee he \n"
				+ "	    join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
				+ "	    join hr_employee_function hef2 on(hef2.hr_employee_function_id = hef.hr_employee_function_id)\n"
				+ "	    join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
				+ "	    join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
				+ "    where length(hl.value)<=2  and hef2.hr_employee_function_id = ( select hef.hr_employee_function_id\n"
				+ "			from  hr_employee he \n"
				+ "			join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
				+ "			 where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id =  "
				+ blchk.getCreatedBy() + " ) )\n"
				+ "    and to_number(hl.value ,'999999999999') =  ( select max(to_number(hl.value ,'999999999999')) as desgInt\n"
				+ "			from hr_employee he \n"
				+ "				join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
				+ "				join hr_employee_function hef2 on(hef2.hr_employee_function_id = hef.hr_employee_function_id)\n"
				+ "				join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
				+ "				join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
				+ "			where length(hl.value)<=2  and hef2.hr_employee_function_id = ( select hef.hr_employee_function_id\n"
				+ "					from  hr_employee he \n"
				+ "					join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
				+ "					where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id =  "
				+ blchk.getCreatedBy() + "  ) )\n"
				+ "				and to_number(hl.value ,'999999999999') > ( select to_number(hl.value ,'999999999999')\n"
				+ "					from  hr_employee he \n"
				+ "					join  hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
				+ "					join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
				+ "					where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id =  "
				+ blchk.getCreatedBy() + "  ) )\n" + "				and to_number(hl.value ,'999999999999')> 0\n"
				+ "			)\n" + "\n" + ")\n" + "order by awe.ad_wf_eventaudit_id ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getInt(1) > 0) {
					TopEmployeeApproved = true;
				}
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return TopEmployeeApproved;
	}

	private KeyNamePair[] getForward(int user_id, int recorID, MTable tbl) {
		String tablename = "";
		;
		String sqlCondition = "0";

		if (tbl != null) {
			tablename = tbl.getTableName();
			sqlCondition = "(Select C_Doctype_ID from " + tablename + " where " + tablename + "_ID=" + recorID + ")";
		}

		String sql = "";

		// by ayesha @Requisition Approval @ 18 jan 2023
		if (tbl != null && tablename.contains("M_Requisition")) {

			sql = " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
					+ " , 2  as  sl  " + " from  AD_User usr "
					+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)" + " where  usr.isActive='Y' "
					+ " and usr.C_BPartner_ID in (" + "  select he.c_bpartner_id\n" + "    from  hr_employee he \n"
					+ "	    join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
					+ "	    join hr_employee_function hef2 on(hef2.hr_employee_function_id = hef.hr_employee_function_id)\n"
					+ "	    join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
					+ "	    join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
					+ "    where length(hl.value)<=2 and he.isactive ='Y' and hef2.hr_employee_function_id = ( select hef.hr_employee_function_id\n"
					+ "			from  hr_employee he \n"
					+ "			join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
					+ "			 where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id = "
					+ AD_User_ID + " ) )\n"
					+ "    and to_number(hl.value ,'999999999999') =  ( select min(to_number(hl.value ,'999999999999')) as desgInt\n"
					+ "			from hr_employee he \n"
					+ "				join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
					+ "				join hr_employee_function hef2 on(hef2.hr_employee_function_id = hef.hr_employee_function_id)\n"
					+ "				join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
					+ "				join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
					+ "			where length(hl.value)<=2  and hef2.hr_employee_function_id = ( select hef.hr_employee_function_id\n"
					+ "					from  hr_employee he \n"
					+ "					join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
					+ "					where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id = "
					+ AD_User_ID + " ) )\n"
					+ "				and to_number(hl.value ,'999999999999') > ( select to_number(hl.value ,'999999999999')\n"
					+ "					from  hr_employee he \n"
					+ "					join  hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
					+ "					join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
					+ "					where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id = "
					+ AD_User_ID + " ) )\n" + "				and to_number(hl.value ,'999999999999')> 0\n"
					+ "			)" + ")";
		} else {
			// end

			sql = " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
					+ " ,case when ds.AD_User_ID = " + user_id + " then 1 else 2 end as sl  "
					+ " from T_DocWiseSupervisor ds" + " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
					+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)" + " where 	C_DocType_ID="
					+ sqlCondition
					// + " and (ds.AD_User_ID in (Select distinct supervisor_id from
					// T_DocWiseSupervisor where AD_User_ID = "+user_id+") "
					// + " or ds.AD_User_ID = "+user_id+")"
					+ " and ds.AD_User_ID = " + user_id + "" + " and ds.isActive='Y' ";

		} // by ayesha @Requisition Approval @ 18 jan 2023

		return DB.getKeyNamePairs(sql, true);
	}

	private int getForwardTo(int user_id, int recorID, MTable tbl) {
		String tablename = "";
		;
		String sqlCondition = "0";
		int supervisor_id = 0;

		if (tbl != null) {
			tablename = tbl.getTableName();
			sqlCondition = "(Select C_Doctype_ID from " + tablename + " where " + tablename + "_ID=" + recorID + ")";
		}

		String sql = "";

		sql = " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " ,case when ds.AD_User_ID = " + user_id + " then 1 else 2 end as sl  "
				+ " from T_DocWiseSupervisor ds" + " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)" + " where 	C_DocType_ID="
				+ sqlCondition + " and ds.AD_User_ID = " + user_id + "" + " and ds.isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				supervisor_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}

		return supervisor_id;
	}

	private String getApprovalHistory(int activity_ID) {

		MWFActivity activity = new MWFActivity(Env.getCtx(), activity_ID, null);
		// SimpleDateFormat format = DisplayType.getDateFormat(DisplayType.DateTime);
		StringBuffer sb = new StringBuffer();

		String sql = " Select  sl || '. '||(case when sendTime is not null then sendTime else null end)"
				+ " ||', '||(case when bp.C_BPartner_ID is null then usr.name else bp.name end)"
				+ " ||' , '||main.status ||' ,' || ( case when  remarks is not null then remarks else ' ---' end)"
				+ " From (" + " Select  record_id,sl,sendTime"
				+ " ,case when approver1 is not null and (newvalue is null or newvalue in ('Y','N') ) then approver1 else approver end as approver_ID"
				+ " ,case when wfstate='CA' then 'Rejected'"
				+ " when wfstate='OS' and newvalue is null then 'Waiting For Approval' "
				+ "  when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved' "
				+ "  when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved' " + " end as status"
				+ " ,case when wfstate='CA' then approveTime" + "  when wfstate='OS' and newvalue is null then null"
				+ " when wfstate='OS' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " when wfstate='CC' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " end as approveTime,remarks" + " From ("
				+ " Select  record_id,eva.ad_wf_eventAudit_id,ROW_NUMBER() over(partition by record_id order by record_id,eva.ad_wf_eventAudit_id ) sl,eva.created as sendTime,eva.updated as approveTime"
				+ " ,eva.AD_User_ID as Approver ,eva.wfstate,eva.newvalue" + " ,(Select  a.AD_User_ID as Approver"
				+ " from     ad_wf_activity a" + " Join AD_WF_Node wnn on (wnn.AD_WF_Node_ID = a.AD_WF_Node_ID)"
				+ " where a.updated = eva.updated and a.ad_table_ID=" + activity.getAD_Table_ID()
				+ " and wnn.action='C' and a.record_id=" + activity.getRecord_ID()
				+ " ) as approver1 ,eva.textmsg as remarks" + " from    ad_wf_eventAudit eva"
				+ " join ad_user usr on (usr.AD_User_ID = eva.AD_User_ID)"
				+ " join ad_table tb on (tb.ad_table_ID = eva.ad_table_ID)"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)" + " where  eva.ad_table_ID="
				+ activity.getAD_Table_ID() + " and wn.action='C'  and record_id=" + activity.getRecord_ID()
				+ " order by record_id,eva.ad_wf_eventAudit_id )pp" + " )main"
				+ " join ad_user usr on (usr.AD_User_ID = main.Approver_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)" + " Where  record_id="
				+ activity.getRecord_ID();

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				sb.append("<p>");
				sb.append(getHTMLpart("b", rs.getString(1)));
				sb.append("</p>");
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return sb.toString();

	}

	/**
	 * Get HTML part
	 * 
	 * @param tag     HTML tag
	 * @param content content
	 * @return <tag>content</tag>
	 */
	private StringBuffer getHTMLpart(String tag, String content) {
		StringBuffer sb = new StringBuffer();
		if (content == null || content.length() == 0)
			return sb;
		if (tag != null && tag.length() > 0)
			sb.append("<").append(tag).append(">");
		sb.append(content);
		if (tag != null && tag.length() > 0)
			sb.append("</").append(tag).append(">");
		return sb;
	} // getHTMLpart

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

	String mMovemenDocumentNo = "";

	private void cmd_save() throws Exception {

		// ============= Re-Checkecing =======
		try {
			if (IspendingDocChange.isSelected()) {
				boolean isSelected = false;

				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						isSelected = true;
						Vector line = (Vector) m_activity_List.get(i);
						m_AD_WF_Activity_ID = (Integer) line.get(0);
						int doctype_ID = (Integer) line.get(1);
						int bp_ID = (Integer) line.get(3);
						String sdocNo = (String) line.get(2);
						BigDecimal amt = (BigDecimal) line.get(5);

						if (m_AD_WF_Activity_ID <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"No document is selected for giving approval.");
							isEntered = false;
							return;
						}

						if (getProcessedDoc(m_AD_WF_Activity_ID) <= 0) {
							FDialog.error(m_WindowNo, form, "FillMandatory",
									"Selected document is already processed from another window."
											+ " <br> Document No :" + sdocNo + "<br> Refresh List ");
							isEntered = false;
							return;
						}
					}
				}

				if (!isSelected) {
					FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected.");
					isEntered = false;
					return;
				}
			}
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error", "" + e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
		// ==========End recheking=============

		Boolean iscommit = true;
		info = "";

		String logMsg = "";
		String textMsg = msgField.getValue();
		String docNo = "";

		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WApprovalWorkflowReq"), true);
			// System.out.println("WApprovalWorkflowReq.java=====trx.getTrxName()::"+trx.getTrxName());
			// System.out.println("IsTransaction Active: "+trx.isActive());
			trx.start();

			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				MUser fwusr = new MUser(Env.getCtx(), final_Altsup_ID, get_TrxName());
				String fw_name = fwusr.getName();
				if (fwusr.getC_BPartner_ID() > 0) {
					MBPartner fw_bp = new MBPartner(Env.getCtx(), fwusr.getC_BPartner_ID(), get_TrxName());
					fw_name = fw_bp.getName();
				}

				if (IspendingDocChange.isSelected()) {
					boolean isSelected = false;

					for (int i = 0; i < m_selectionList.size(); i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							isSelected = true;
							Vector line = (Vector) m_activity_List.get(i);
							int m_AD_WF_Activity_ID = (Integer) line.get(0);

							MWFActivity mactivity = new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, get_TrxName());

							if (mactivity.getAD_Table_ID() > 0) {
								MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(), get_TrxName());
								if (table.getTableName().equals("M_Requisition")) {
									MRequisition blchk = new MRequisition(Env.getCtx(), mactivity.getRecord_ID(),
											get_TrxName());
									docNo = blchk.getDocumentNo();
								}
							}

							boolean isSave = mactivity.forwardTo(final_Altsup_ID, textMsg);
							if (isSave == true) {
								if (final_Altsup_ID != mactivity.getAD_User_ID()) {
									iscommit = false;
									info = info + " Can not forward for next approval.Document No : " + docNo;

									logMsg = logMsg + " ;Can not forward.";
								} else {
									if (mactivity.getAD_Table_ID() > 0) {
										MTable table = new MTable(Env.getCtx(), mactivity.getAD_Table_ID(),
												get_TrxName());
										if (table.getTableName().equals("M_Requisition")) {
											MRequisitionExt blchk = new MRequisitionExt(Env.getCtx(),
													mactivity.getRecord_ID(), get_TrxName());

											blchk.setIsHold(false);
											if (!blchk.save()) {
												iscommit = false;
												info = info
														+ " <br> Document could not be send. Please try again. ERP Document No : "
														+ blchk.getDocumentNo() + " , Document Status : "
														+ blchk.getDocStatus();

											}

											// sendMailRequisition(fwusr.getC_BPartner_ID(), blchk);
											// info=info+" Forwarded to "+fw_name+" for next approval. ERP Document No :
											// "+docNo;
										}
									}
								}
							} else {
								iscommit = false;
								info = "Error. Can not forward for next approval.Document No : " + docNo;

								logMsg = logMsg + " ; Can not forward; forwardTo() return false.";
							}

						}
					}

					info = info + " Forwarded to " + fw_name + " for next approval. ";

				}

				//
				X_T_DocWiseSupervisor supUpdate = new X_T_DocWiseSupervisor(Env.getCtx(), T_DocWiseSupervisor_ID,
						get_TrxName());

				supUpdate.setAD_User_Supervisor_ID(final_Altsup_ID);
				supUpdate.setIsAlternateSupervisor(true);

				if (!supUpdate.save()) {
					iscommit = false;
					info = "Error. Can not Update Approver for next approval.";

					logMsg = logMsg + " ; Can not forward; forwardTo() return false.";
				}else {
					MUser user = new MUser(Env.getCtx(), final_Altsup_ID, null);
					info=info+"<br>  Alternate Approver - "+user.getC_BPartner().getName();
				}

				/////////////////////////////////////////////////

				if (iscommit == true) {

					logMsg = logMsg + " ;  Done";
					trx.commit();
					SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
					Date date1 = new Date();
					String beforeSaveLogMsg = " Document No : " + docNoField.getValue()
							+ " ; Save : Completed ; Approved : " + answer_ID + " ; Time : " + formatter1.format(date1);
					writeLogBeforeSave(beforeSaveLogMsg);
					clear();
					// FDialog.info(m_WindowNo, form, info);

				} else {
					isSave = false;
					iscommit = false;
					info = info + "Error. Rolled Back ";
					try {
						trx.rollback();

						// =========For Log

						logMsg = logMsg + " ;  Rolled Back. isCommit false.";

					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}
					// System.out.println("Transaction has rollbacked");
					// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
				}
			} else { // Transaction is not active

				// =========For Log
				iscommit = false;
				info = info + "Error. Rolled Back ";
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
				Date date = new Date();
				logMsg = logMsg + " ; Time : " + formatter.format(date) + " ;  Rolled Back. Transaction is not active.";

				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				// System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to
				// Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
				// FDialog.info(m_WindowNo, this, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			iscommit = false;
			info = info + "Error. Rolled Back ";

			// =========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();
			logMsg = logMsg + " ; Time : " + formatter.format(date) + " ;  Rolled Back. Exception Found.";

			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			// FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();
			// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);

		} finally {
			if (trx != null)
				trx.close();
			trx = null;
			// =====For Log
			writeLog(logMsg);
			if (iscommit) {
				FDialog.info(m_WindowNo, form, "info", info);
			} else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
			
			try {
				SessionManager.getAppDesktop().closeActiveWindow();
			} catch (Exception e3) {
				System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
			}
						
			// FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
		}

	}

	private void writeLog(String msg) {
		try {
			FileWriter writer = new FileWriter("/u01/Billing_Log/BillingApprovalError.txt", true);
			BufferedWriter bufferedWriter = new BufferedWriter(writer);

			bufferedWriter.newLine();
			bufferedWriter.write("" + msg);

			bufferedWriter.flush();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void writeLogBeforeSave(String msg) {
		try {
			FileWriter writer = new FileWriter("/u01/Billing_Log/LogBeforeSave.txt", true);
			BufferedWriter bufferedWriter = new BufferedWriter(writer);

			bufferedWriter.newLine();
			bufferedWriter.write("" + msg);

			bufferedWriter.flush();
			bufferedWriter.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void clear() {// =================2019-01-23
		isEntered = false;

		m_AD_WF_Activity_ID = 0;
		m_activity = null;
		docTypeField.setValue("");
		docNoField.setValue("");
		forwardField.setValue(null);
		forwardField2.setValue(null);
		forwardTo_ID = 0;
		msgField.setValue(null);
		msgField2.setValue(null);
		fHistory.setContent("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID = 0;
		answerField.setValue(null);
		answerField2.setValue(null);
		forwardField.removeAllItems();

		doctype_asc = 0;
		rcvDate_asc = 0;
		docNo_asc = 0;
		bp_asc = 0;
		amt_asc = 0;
		prepared_asc = 0;
		totalDocField.setValue("" + getUserActivitiesCount());

		addReceiveLines();
		
		//actualSup_ID = 0;
		//current_Altsup_ID = 0;
		final_Altsup_ID = 0;
		forwardField3.setValue(null);

		if (T_DocWiseSupervisor_ID > 0) {
			X_T_DocWiseSupervisor apprDoc = new X_T_DocWiseSupervisor(Env.getCtx(), T_DocWiseSupervisor_ID, null);

			MUser usr = new MUser(Env.getCtx(), apprDoc.getSupervisor_ID(), null);
			forwardField2.setValue("" + usr.getC_BPartner_ID());
			actualSup_ID = apprDoc.getSupervisor_ID();
			AD_User_ID = apprDoc.getSupervisor_ID();

			if (apprDoc.isAlternateSupervisor()) {
				usr = new MUser(Env.getCtx(), apprDoc.getAD_User_Supervisor_ID(), null);
				forwardField4.setValue("" + usr.getC_BPartner_ID());
				isAlternateSupExists = true;
				current_Altsup_ID = apprDoc.getAD_User_Supervisor_ID();
				AD_User_ID = apprDoc.getSupervisor_ID();
			}
		}
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (((String) name).equals("C_BPartner_ID")) {
			if (source == forwardField2) {
				forwardTo_ID = 0;
				int BPartner_ID = Integer.parseInt(("" + value));
				String sql = " Select AD_User_ID from AD_User where C_Bpartner_ID = " + BPartner_ID
						+ " and isactive ='Y' fetch first 1 row only ";
				forwardTo_ID = DB.getSQLValue(null, sql);

			} else if (source == forwardField3) {
				final_Altsup_ID = 0;
				int BPartner_ID = Integer.parseInt(("" + value));
				String sql = " Select AD_User_ID from AD_User where C_Bpartner_ID = " + BPartner_ID
						+ " and isactive ='Y' fetch first 1 row only ";
				final_Altsup_ID = DB.getSQLValue(null, sql);
			} else {

			}
		}

	} // vetoableChange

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
		String isPeriodOpen = "";
		/*
		 * Timestamp DateTrx = (Timestamp) dateField.getValue(); if
		 * (!MPeriod.isOpen(Env.getCtx(),
		 * DateTrx,MDocType.DOCBASETYPE_MaterialMovement)) { isPeriodOpen =
		 * "Error : PeriodClosed ";
		 * 
		 * }
		 */
		return isPeriodOpen;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}

	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
	 */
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

	////////////////////////////
	private boolean getIsTopEmployee(int AD_User_ID) {
		boolean istopEmp = false;

		MUser user = new MUser(Env.getCtx(), AD_User_ID, null);

		String sql = "  select he.c_bpartner_id, he.name\n" + "    from  hr_employee he \n"
				+ "	    join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
				+ "	    join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
				+ "    where length(hl.value)<=2  and he.c_bpartner_id =  " + user.getC_BPartner_ID() + " \n"
				+ "    and to_number(hl.value ,'999999999999') =  ( select max(to_number(hl.value ,'999999999999')) as desgInt\n"
				+ "			from hr_employee he \n"
				+ "				join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
				+ "				join hr_employee_function hef2 on(hef2.hr_employee_function_id = hef.hr_employee_function_id)\n"
				+ "				join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
				+ "				join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
				+ "			where length(hl.value)<=2  and hef2.hr_employee_function_id = ( select hef.hr_employee_function_id\n"
				+ "					from  hr_employee he \n"
				+ "					join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
				+ "					where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id =  "
				+ AD_User_ID + "  ) )\n" + "				and to_number(hl.value ,'999999999999')> 0\n"
				+ "			) ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				istopEmp = true;
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return istopEmp;
	}

	// by ayesha @Requisition Approval
	private void sendMailRequisition(int BP_ID, MRequisition blchk) {

		MUser to = new MUser(Env.getCtx(), blchk.getDoc_User_ID(), get_TrxName());
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String Subject = " Waiting For Approval " + ": " + blchk.getDocumentNo();
		MClientExt client = new MClientExt(Env.getCtx(), AD_Client_ID, get_TrxName());
		int mailText_ID = 0;

		mailText_ID = getMailTemplate("RequisitionForwardTo", blchk.getAD_Client_ID());
		if (mailText_ID > 0) {
			MMailText mailtext = new MMailText(Env.getCtx(), mailText_ID, null);
			mailtext.setPO(blchk);

			String subject = mailtext.getMailHeader();

			String message = mailtext.getMailText(true) + "\n-----\n";

			MRequisition lvapp = new MRequisition(Env.getCtx(), blchk.get_ID(), get_TrxName());
			if (lvapp != null) {

				MUser usr = new MUser(Env.getCtx(), lvapp.getCreatedBy(), get_TrxName());

				String sqlcol = "select HR_Employee_ID from HR_Employee "
						+ " where isactive ='Y'  and C_BPartner_ID  = " + usr.getC_BPartner_ID();

				int empl_ID = DB.getSQLValue(get_TrxName(), sqlcol);
				MHREmployee emp = new MHREmployee(Env.getCtx(), empl_ID, get_TrxName());

				try {
					String orgname = "";

					if (emp.getAD_Org_ID() > 0) {
						MOrg org = new MOrg(Env.getCtx(), emp.getAD_Org_ID(), get_TrxName());
						orgname = org.getName();
					}
					String employeename = "";
					if (orgname != null && orgname.length() > 1) {
						employeename = emp.getValue() + "-" + emp.getName() + ", " + emp.getHR_Job().getName() + ", "
								+ emp.getHR_Department().getName() + ", " + orgname;
					} else {
						employeename = emp.getValue() + "-" + emp.getName() + ", " + emp.getHR_Job().getName() + ", "
								+ emp.getHR_Department().getName();
					}

					Env.setContext(Env.getCtx(), "#employee", employeename);

				} catch (Exception e) {
				}
				message = Env.parseVariable(message, blchk, to.get_TrxName(), true);
				Env.setContext(Env.getCtx(), "#employee", "");
			}

			String tomail = getEmailAddressRequisition(BP_ID, lvapp);// to.getEMail();
			boolean isSendEmail = client.sendEMailWithHtml(tomail, subject, message, null, true);
		}

	}

	private void sendMailRequisitionAPP(int BP_ID, MRequisition blchk) {

		MUser to = new MUser(Env.getCtx(), blchk.getDoc_User_ID(), get_TrxName());
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String Subject = " Waiting For Approval " + ": " + blchk.getDocumentNo();
		MClientExt client = new MClientExt(Env.getCtx(), AD_Client_ID, get_TrxName());
		int mailText_ID = 0;

		mailText_ID = getMailTemplate("RequisitionApproval", blchk.getAD_Client_ID());
		if (mailText_ID > 0) {

			MMailText mailtext = new MMailText(Env.getCtx(), mailText_ID, null);
			mailtext.setPO(blchk);

			String subject = mailtext.getMailHeader();

			MRequisition lvapp = new MRequisition(Env.getCtx(), blchk.get_ID(), get_TrxName());

			String message = "" + lvapp.getDocumentNo() + " " + mailtext.getMailText(true) + "<br>\n-----\n";

			if (lvapp != null) {

			}

			String tomail = getEmailAddressRequisition(BP_ID, lvapp);// to.getEMail();
			boolean isSendEmail = client.sendEMailWithHtml(tomail, subject, message, null, true);
		}

	}

	private void sendMailRequisitionReject(int BP_ID, MRequisition blchk) {

		MUser to = new MUser(Env.getCtx(), blchk.getCreatedBy(), get_TrxName());
		BP_ID = to.getC_BPartner_ID();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String Subject = " Waiting For Approval " + ": " + blchk.getDocumentNo();
		MClientExt client = new MClientExt(Env.getCtx(), AD_Client_ID, get_TrxName());
		int mailText_ID = 0;

		mailText_ID = getMailTemplate("RequisitionApproval", blchk.getAD_Client_ID());
		if (mailText_ID > 0) {

			MMailText mailtext = new MMailText(Env.getCtx(), mailText_ID, null);
			mailtext.setPO(blchk);

			String subject = "Requisition Rejected ";
			// mailtext.getMailHeader();

			MRequisition lvapp = new MRequisition(Env.getCtx(), blchk.get_ID(), get_TrxName());

			String message = "Requisition " + lvapp.getDocumentNo() + " Rejected.  "
			// + mailtext.getMailText(true)
					+ "<br>\n-----\n";

			if (lvapp != null) {

			}

			String tomail = getEmailAddressRequisition(BP_ID, lvapp);// to.getEMail();
			boolean isSendEmail = client.sendEMailWithHtml(tomail, subject, message, null, true);
		}

	}

	// ====Added by Shusmita
	private int getMailTemplate(String name, int client_ID) {
		int mailtext_id = 0;

		String sql = " Select R_MailText_ID " + " from  R_MailText " + " where 	AD_Client_ID=" + client_ID
				+ " and lower(name) = '" + name.toLowerCase() + "'" + " and isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				mailtext_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}

		return mailtext_id;
	}

	private String getEmailAddressRequisition(int C_BPartner_ID, MRequisition lvapp) {
		String email = "";
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "";

		sql = " Select Email " + " from  HR_Employee " + " where 	AD_Client_ID=" + AD_Client_ID
				+ " and C_BPartner_ID = " + C_BPartner_ID + " and isActive='Y' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				email = rs.getString(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}

		return email;
	}
	// ====End by Shusmita

	private MRole[] getRoles(int supervisor_id) {
		MRole[] m_roles = null;
		ArrayList<MRole> list = new ArrayList<MRole>();
		String sql = " SELECT * FROM AD_Role r WHERE r.IsActive='Y' AND r.AD_Role_ID in "
				+ " (SELECT AD_Role_ID FROM AD_User_Roles ur WHERE   ur.IsActive='Y' AND ur.AD_User_ID=" + supervisor_id
				+ ")";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MRole(Env.getCtx(), rs, get_TrxName()));
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
		m_roles = new MRole[list.size()];
		list.toArray(m_roles);
		return m_roles;

	}
}
