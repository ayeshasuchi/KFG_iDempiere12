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

import org.adempiere.webui.LayoutUtils;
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
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAttachment;
import org.compiere.model.MBPartner;
import org.sysnova.model.MBillChecking;
import org.sysnova.model.MClientExt;
import org.compiere.model.MClient;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.sysnova.model.MHRRecruitmentRequisition;
import org.compiere.model.MInvoice;
import org.sysnova.model.MLeaveApplication;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;

import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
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
import org.sysnova.webui.factory.LeaveApprovalWorkflow;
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


public class WApprovalWorkflowRR extends LeaveApprovalWorkflow  implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WApprovalWorkflowRR.class);

	private ArrayList m_selectionList = new ArrayList();
	//private ArrayList mrList = new ArrayList();
	//private ArrayList all_activityList = new ArrayList();

	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	//private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;

	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	String trxName = "WApprovalWorkflow"; 
	private int AD_Org_ID = 0;

	private String info = "";


	
	//====================== Groupbox And Panel ======================
	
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

	//============================ Header Part PO Info============================

	private Label pOrgLabel = new Label("Org");
	private Label pOrgField = new Label();
	
	private Label searchBPLabel = new Label("BP");
	//private WSearchEditor searchBPField = null;
	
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
	

	//============================ Header Part Bill Submission Info============================
	private Label docTypeLabel = new Label("Document Info");
	private Label docTypeField= new Label();

	private Label docNoLabel = new Label("Document No");
	private Label docNoField= new Label();
	
	private Label lHistory = new Label("Approval History");
	private Html fHistory = new Html();

	private Label answerLabel = new Label("Approve");
	private Listbox answerField= new Listbox();

	private Label msgLabel = new Label("Message");
	private Textbox msgField = new Textbox();
	
	private Label amountLabel = new Label("Amount");
	private Label amountField = new Label();
	
	private Label forwardLabel = new Label("Supervisor/Approver ");// Forward To");
	//private Listbox forwardField= new Listbox();
	//private WSearchEditor supervisorField = null;
	
	private Label totalDocLabel = new Label("Total Document ");
	private Label totalDocField = new Label();

	Button detailBtn=null;
	
	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 
	
	int search_DocType_ID = 0;
	int search_BPartner_ID = 0;
	BigDecimal searchAmt=null;
	int searchBy_ID=0;
	String searchDocumentno = null;
	String orderBy = null;
	int answer_ID=0;
	private	MColumn 			m_column = null;
	
	int doctype_asc=0;
	int rcvDate_asc=0;
	int docNo_asc=0;
	int bp_asc=0;
	int amt_asc=0;
	int prepared_asc=0;

	int AD_User_ID=0;
	int forwardTo_ID=0;


	int orgID = 0;
	int C_Invoice_ID = 0;
	Boolean isComplete=false;
	
	private ArrayList	m_activity_List = new ArrayList();
	int m_AD_WF_Activity_ID=0;
	MWFActivity m_activity = null;
	
	Label otherInfoLabel = new Label ("Other Info");
	Label otherInfoField = new Label ("");

	//=======
	Label desigLabel2 = new Label("Supervisor Designation");
	private Label desigField2 = new Label();
	int m_C_BPartner_ID = 0;
	int jobcant_super=0;
	int jobcant_employee=0;
	private WSearchEditor bpartnerSearch = null;
	String desg="";
	String dept="";
	//=============
	int jobgroup_employee=0;
	int jobgroup_supervisor=0;
	Button attachmentBtn=null;	
	
	int HR_Employee_ID=0;
	int GM_ID =0;
	int recommender_ID =0;
	boolean isHR = false;
	boolean isSelfHR = false;
	//===
	boolean  IsTopEmployee= false;
	private Listbox forwardField= new Listbox();
	String orgName ="";
	//===
	public WApprovalWorkflowRR() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			
			createSelectionPanel();
			createMainPanel();
			addReceiveLines();
			/*m_activity_List.clear();
			m_activity_List=getUserActivities();
			for(int i=0; i<m_activity_List.size();i++){
				int m_activity_ID=(Integer)m_activity_List.get(i);
				Vector line = (Vector) m_activity_List.get(i);						
				addDisplay(i+1, line);
			}*/
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	
	}

	


	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception
	 *             if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		//billSubmitDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		MUser usr=new MUser(Env.getCtx(),AD_User_ID,null);
		MBPartner bpartner = new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),null);
		m_C_BPartner_ID= bpartner.getC_BPartner_ID();
		getEmpInfo(m_C_BPartner_ID);
				
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		//int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
	//	MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		//searchBPField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
	//	searchBPField.addValueChangeListener(this);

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
		
		//===supervisor
		String sqlcol="select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID=DB.getSQLValue(null, sqlcol);
		//end shyamal
				
		int AD_Column_ID = columnID; ///1000255;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		
		
		/*MLookup lookupUser = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0,
				1471, DisplayType.Search);
		supervisorField = new WSearchEditor("AD_User_ID", true, false, true,
				lookupUser);
		supervisorField.addValueChangeListener(this);
		 */
		
		GM_ID =getGM();
		IsTopEmployee = getIsTopEmployee(AD_User_ID);
	} // dynParameter
	

	
	private int getGM() {
		
		int rec_ID=0;
		String sql = "select hr_employee_ID from hr_employee where isactive='Y' \n" + 
						"				and hr_job_id=(select hr_job_id from hr_job where name ='General Manager') \n" + 
						"				and hr_department_id=(select hr_department_id from hr_department where name ilike 'HR'\n" + 
						"				)";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	rec_ID= rs.getInt(1);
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
        return rec_ID;
	}


	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();
		
		grpHeaderPanel.setStyle("height:15%;width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		//grpIssuePanel.setStyle("height:6%; width:98%; position:absolute; top:20%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		//form.appendChild(grpIssuePanel);
		grpReceivePanel.setStyle("height:55%; width:100%;   top:16%;  background:#FDF5E6 ;overflow:auto");

	//	grpReceivePanel.setStyle("height:45%; width:100%;   top:16%;  background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		grpbillInfo.setStyle("height:34%; width:100%; top:59%; position:absolute; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);
		
		confirmPanel.setStyle("height:13px; width:15%;position:absolute; left:84%;top:94%; overflow:auto");
		form.appendChild(confirmPanel);

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				//addProductLines();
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
		
		row1.appendCellChild(totalDocLabel,2);
		row1.appendCellChild(totalDocField,1);
		totalDocField.setValue(""+getUserActivitiesCount());
		totalDocLabel.setStyle("font-weight:bold");
		totalDocField.setStyle("font-weight:bold;color:blue;font-size:12px");

		row1.appendCellChild(rcvDateFromLabel,1);
		row1.appendCellChild(rcvDateFromField.getComponent(),2);
		rcvDateFromLabel.setStyle("font-weight:bold");
		rcvDateFromField.addValueChangeListener(this);
		
		row1.appendCellChild(rcvDateToLabel,1);
		row1.appendCellChild(rcvDateToField.getComponent(),2);
		rcvDateToLabel.setStyle("font-weight:bold");
		rcvDateToField.addValueChangeListener(this);
		
		/*row1.appendChild(searchDocTypeLabel);
		searchDocTypeLabel.setStyle("font-weight:bold");

		row1.appendChild(searchDocTypeField);
		searchDocTypeField.setRows(1);
		searchDocTypeField.setMold("select");
		
		KeyNamePair[] searchByFieldKeyNamePair = getDocType() ;

		for (int i = 0; i < searchByFieldKeyNamePair.length; i++)
		{
			searchDocTypeField.appendItem(searchByFieldKeyNamePair[i].getName(), searchByFieldKeyNamePair[i]);
		}
		searchDocTypeField.addActionListener(this);*/

		//row1.appendCellChild(searchBPLabel,1);
		searchBPLabel.setStyle("font-weight:bold");
		//row1.appendCellChild(searchBPField.getComponent(),2);
		
		row1.appendCellChild(searchDocNoLabel,2);
		row1.appendCellChild(searchDocNoField,2);
		searchDocNoField.addEventListener(Events.ON_CHANGE, this);
		searchDocNoField.addEventListener(Events.ON_OK, this);
		searchDocNoLabel.setStyle("font-weight:bold");
		searchDocNoField.setWidth("110px");
		
		//row1.appendCellChild(searchAmtLabel,1);
		//row1.appendCellChild(searchAmtField.getComponent(),2);
		searchAmtField.addValueChangeListener(this);
		searchAmtLabel.setStyle("font-weight:bold");
		
		grpHeaderPanel.appendChild(caption);
		
		Caption title = new Caption("Approval Document");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);
		
		productColRow = productRows.newRow();
		productColRow.setStyle("background:#F5F5F5");
		//productColRow.setSpans("1,1,1,2,1");
		
		productColRow.appendCellChild(docNoLabel,2);
		productColRow.appendCellChild(docNoField,3);
		docNoLabel.setStyle("font-weight:bold");
		docNoField.setStyle("font-weight:bold;color:blue");
		
		productColRow.appendCellChild(docTypeLabel,2);
		productColRow.appendCellChild(docTypeField,3);
		docTypeLabel.setStyle("font-weight:bold");
		
		//productColRow.appendChild(otherInfoLabel);
		//productColRow.appendChild(otherInfoField);
		//otherInfoLabel.setStyle("font-weight:bold");

		detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("This will take you to document window.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:100px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(detailBtn,2);
		
		attachmentBtn = new Button("Attachment");
		attachmentBtn.setTooltiptext("Press For Attachment.");
		attachmentBtn.addEventListener(Events.ON_CLICK, this);
		attachmentBtn.setImage(ThemeManager.getThemeResource("images/Attachment16.png"));
		attachmentBtn.setEnabled(false);
		attachmentBtn.setStyle("height: 7.5px; width:120px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(attachmentBtn,2);
		
		productColRow = productRows.newRow();
	//	productColRow.setSpans("1,5");

		productColRow.appendCellChild(lHistory,2);
		productColRow.appendCellChild(fHistory,10);
		lHistory.setStyle("font-weight:bold");

		////////////////////Normal//////////////////////////////////////
		if(!IsTopEmployee) {
			productColRow = productRows.newRow();
			productColRow.appendCellChild(answerLabel,1);
			answerLabel.setStyle("font-weight:bold");
	
			productColRow.appendCellChild(answerField,1);
			answerField.setRows(1);
			answerField.setMold("select");
			ArrayList<KeyNamePair> alist = new ArrayList<KeyNamePair>();
			alist.add (new KeyNamePair(-1, "-Select-"));
			alist.add(new KeyNamePair(1, "Yes"));
			alist.add(new KeyNamePair(2, "No"));
	        KeyNamePair[] retValue = new KeyNamePair[alist.size()];
	        alist.toArray(retValue);
			KeyNamePair[] answerKeyNamePair = retValue;
	
			for (int i = 0; i < answerKeyNamePair.length; i++)
			{
				answerField.appendItem(answerKeyNamePair[i].getName(), answerKeyNamePair[i]);
			}
			answerField.addActionListener(this);
			answerField.setWidth("75px");
	
			productColRow.appendCellChild(msgLabel,1);
			msgLabel.setStyle("font-weight:bold");
			productColRow.appendCellChild(msgField,7);
			msgField.setStyle("width:500px;height:30px;overflow:auto");
			msgField.setMultiline(true);
	
			productColRow.appendCellChild(forwardLabel,2);
			forwardLabel.setStyle("font-weight:bold");			
			productColRow.appendCellChild(bpartnerSearch.getComponent(),2);
		}
		else {		
		////////////////////Top Management//////////////////////////////////////		
			productColRow = productRows.newRow();
			productColRow.appendCellChild(answerLabel,1);
			answerLabel.setStyle("font-weight:bold");
	
			productColRow.appendCellChild(answerField,1);
			answerField.setRows(1);
			answerField.setMold("select");
			ArrayList<KeyNamePair> alist = new ArrayList<KeyNamePair>();
			alist.add (new KeyNamePair(-1, "-Select-"));
			alist.add(new KeyNamePair(1, "Yes"));
			alist.add(new KeyNamePair(2, "No"));
	        KeyNamePair[] retValue = new KeyNamePair[alist.size()];
	        alist.toArray(retValue);
			KeyNamePair[] answerKeyNamePair = retValue;
	
			for (int i = 0; i < answerKeyNamePair.length; i++)
			{
				answerField.appendItem(answerKeyNamePair[i].getName(), answerKeyNamePair[i]);
			}
			answerField.addActionListener(this);
			answerField.setWidth("75px");
	
			productColRow.appendCellChild(msgLabel,1);
			msgLabel.setStyle("font-weight:bold");
			productColRow.appendCellChild(msgField,5);
			msgField.setStyle("width:500px;height:30px;overflow:auto");
			msgField.setMultiline(true);
	
			productColRow.appendCellChild(forwardLabel,2);
			forwardLabel.setStyle("font-weight:bold");			
			
			productColRow.appendCellChild(forwardField,2);
			forwardField.setRows(1);
			forwardField.setMold("select");
			KeyNamePair[] forwardToPair = getForward(); 

			for (int k = 0; k < forwardToPair.length; k++)
			{
				forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);				
			}
			ZKUpdateUtil.setWidth(forwardField, "100%");
			forwardField.addActionListener(this);	
			
			productColRow.appendCellChild(bpartnerSearch.getComponent(),2);
		}
		//////////////////////////////////////////////////////////
			
		productColRow = productRows.newRow();
		Label empty= new Label();
		productColRow.appendCellChild(empty,1);
		productColRow.appendCellChild(empty,1);
		productColRow.appendCellChild(empty,1);
		productColRow.appendCellChild(empty,7);		
		
		desigLabel2.setStyle("font-weight: bold;");//color:#666699; font-size:12px;");
		productColRow.appendCellChild(desigLabel2,2);
		//desigField2.setStyle("font-size: 12px;");
		productColRow.appendCellChild(desigField2,2);

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel
	
	private KeyNamePair[] getForward() {
		
		String sql = "";
		
		sql =   " select \n"
				+ "	he.hr_employee_id , he.value ||'_'||he.name\n"
				+ "from \n"
				+ "	hr_employee he \n"
				+ "	join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
				+ "	join hr_list hl on (hl.hr_list_id =hj.hr_list_id)\n"
				+ "where \n"
				+ "	he.isactive ='Y' and he.value in ('1830151','0915517','2203702','2202701','2208511','2209301')\n"
				+ "	and length(hl.value)<=2\n"
				+ "order by \n"
				+ "	he.hr_department_ID,  hl.value::int desc "
				;		
		
		return DB.getKeyNamePairs(sql,true);
	}




	private KeyNamePair[] getDocType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"SELECT C_Doctype_ID,name  FROM  C_Doctype  " +
					" WHERE  isActive='Y' and docbasetype in ('SOO', 'POR') and AD_Client_ID="+AD_Client_ID
					+" ORDER BY name";	//17 June 09
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getDocType
	
	
	private int getUserActivitiesCount()
	{
		int totalActivity=0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		ArrayList list = new ArrayList();
		
		String sql =  "select count(*)\n" + 
				"from t_hr_recruitmentrequisition thr \n" + 
				"where thr.isactive ='Y' and thr.docstatus ='IP'\n" + 
				"and thr.issenttorecommender ='Y'\n" + 
				"and ( 	(recommender1_id = "+HR_Employee_ID+" and recommender1approved ='N')\n" + 
				"		or (recommender2_id = "+HR_Employee_ID+" and recommender2approved ='N')\n" + 
				"		or (recommender3_id = "+HR_Employee_ID+" and recommender3approved ='N')\n" + 
				"		or (recommender4_id = "+HR_Employee_ID+" and recommender4approved ='N')\n"
				+"		or (recommender5_id = "+HR_Employee_ID+" and recommender5approved ='N')\n"
				+"		or (recommender6_id = "+HR_Employee_ID+" and recommender6approved ='N')\n"
				+"		or (recommender7_id = "+HR_Employee_ID+" and recommender7approved ='N')\n"
				+"		or (recommender8_id = "+HR_Employee_ID+" and recommender8approved ='N')\n"
				+"		or (HR_Approver1_ID = "+HR_Employee_ID+" and HR_Approver1Approved ='N')\n"
				+"		or (HR_Approver2_ID = "+HR_Employee_ID+" and HR_Approver2Approved ='N')\n"
						+ " or gmhr_ID = " + HR_Employee_ID+
				")"
				+ ""
				;
		/*
		String sql =  " SELECT 	count(AD_WF_Activity_ID) as total_activity"			
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " Left Join T_LeaveApplication lv on (tb.tablename = 'T_LeaveApplication' and lv.T_LeaveApplication_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+" when tb.tablename = 'T_LeaveApplication' then lv.T_LeaveApplication_ID "
				+ " end) is not null"
				;
		
		//MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		//sql = role.addAccessSQL(sql, "a", true, false);
		 
		 */
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			//pstmt.setInt (1, AD_User_ID);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				totalActivity=rs.getInt(1);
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
		return totalActivity;
	}	//	loadActivities

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e
	 *            event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();

		if(source == searchDocTypeField)
		{
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			
			search_DocType_ID=0;		
			ListItem listitemproduct = searchDocTypeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				search_DocType_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
			addReceiveLines();
		}
		else if(source == searchDocNoField){ 
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			searchDocumentno = searchDocNoField.getValue();
			addReceiveLines();	
		}
		else if(source == detailBtn){ //reqButton
			if( m_AD_WF_Activity_ID > 0){
				log.config("Activity=" + m_activity);
				MHRRecruitmentRequisition req = new MHRRecruitmentRequisition(Env.getCtx(), m_AD_WF_Activity_ID, null);				
				AEnv.zoom(MHRRecruitmentRequisition.Table_ID, req.get_ID());
				
				
				/*
				if (m_activity == null)
					return;
				
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_LeaveApplication")){ 
						WViewLeaveApplication leaveAppl = new WViewLeaveApplication(m_WindowNo,m_activity.getRecord_ID());						
						leaveAppl.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {
							@Override
							public void onEvent(Event event) throws Exception {								
							}
						});						
					}else
						AEnv.zoom(m_activity.getAD_Table_ID(), m_activity.getRecord_ID());
				}
				else
					AEnv.zoom(m_activity.getAD_Table_ID(), m_activity.getRecord_ID());
					*/
			}
			else{
				return;
			}
		}
		else if (source == attachmentBtn)
		{
			if( m_AD_WF_Activity_ID > 0){
				log.config("Activity=" + m_activity);
				if (m_activity == null)
					return;
				
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){ 						
					}
					if(table.getTableName().equals("T_LeaveApplication")){ 
						int AD_Table_ID=MLeaveApplication.Table_ID;
						int AD_Attachment_ID=0;
						//new WAttachment(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , m_activity.getRecord_ID(),null);
						WAttachmentForm viewAttach = new WAttachmentForm(m_WindowNo,AD_Attachment_ID ,AD_Table_ID , m_activity.getRecord_ID(),null);
						form.appendChild(viewAttach);
						LayoutUtils.openOverlappedWindow(form, viewAttach, "middle_center");
						
					}					
				}
			}
			else{
				return;
			}				
		}
		else if(source == ldocType){ 
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			
			orderBy = "ldocType";
			addReceiveLines();	
			if (doctype_asc == 0) 
				doctype_asc = 1;
			else
				doctype_asc = 0;
		}
		else if(source == ldocNo){ 
			doctype_asc=0;
			rcvDate_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			
			orderBy = "ldocNo";
			addReceiveLines();	
			if (docNo_asc == 0) 
				docNo_asc = 1;
			else
				docNo_asc = 0;
		}
		else if(source == lBP){
			doctype_asc = 0;
			rcvDate_asc=0;
			docNo_asc=0;
			amt_asc=0;
			prepared_asc=0;
			orderBy = "lBP";
			addReceiveLines();	
			if (bp_asc == 0) 
				bp_asc = 1;
			else
				bp_asc = 0;
		}
		else if(source == lAmt){ 
			doctype_asc = 0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			prepared_asc=0;
			
			orderBy = "lAmt";
			addReceiveLines();	
			
			if (amt_asc == 0) 
				amt_asc = 1;
			else
				amt_asc = 0;
		}
		else if(source == lPreparedBy){ 
			doctype_asc = 0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			
			orderBy = "lPreparedBy";
			addReceiveLines();	
			if (prepared_asc == 0) 
				prepared_asc = 1;
			else
				prepared_asc = 0;
		}
		else if(source == lrcvDate){ 
			doctype_asc = 0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			
			orderBy = "lrcvDate";
			addReceiveLines();	
			
			if (rcvDate_asc == 0) 
				rcvDate_asc = 1;
			else
				rcvDate_asc = 0;
		}
		else if (source == answerField){
			answer_ID=0;		
			ListItem listitemproduct = answerField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				answer_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
		}
		else if (source == forwardField){
			forwardTo_ID=0;		
			ListItem listitemproduct = forwardField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				forwardTo_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
			
			desigField2.setValue("");
			if(forwardTo_ID > 0) {
				MHREmployee  emp =new MHREmployee(Env.getCtx(), forwardTo_ID, null);
				
				if(emp.getC_BPartner_ID()>0) {
					int C_Bpartner_ID =emp.getC_BPartner_ID();
					String desg= getdesignation(C_Bpartner_ID);
					desigField2.setValue(desg);					
				}
			}
			
			bpartnerSearch.setValue(null);
		}		
		//============End on 2019-10-06 by Shusmita for Security Deposit
		// Toggle Qty Enabled
		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group
			if (source instanceof Radio) {
				// find Button Group
				Iterator it = m_buttonGroups.values().iterator();
				
				while (it.hasNext()) {
					Radiogroup group = (Radiogroup) it.next();
					Enumeration en = (Enumeration) group.getChildren();
					while (en.hasMoreElements()) {
						// We found the group
						if (source == en.nextElement()) {
							Enumeration info = (Enumeration) group.getChildren();
							while (info.hasMoreElements()) {
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}

			// //////////////////////////////my enable okk
			enableOK();

		} // JCheckBox or JRadioButton
		
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isComplete=false;
			if(isEntered == false){
				isEntered = true;
				move_isCheck();
			}
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed
	
	private ArrayList getUserActivities()
	{
		
		String sqlCondition="";
		String sqlOrderBy=" activityCreatedDate ";
		
		if(search_DocType_ID > 0){
			sqlCondition=sqlCondition+" and docType_ID = "+search_DocType_ID;
		}
		
		if(search_BPartner_ID > 0){
			sqlCondition=sqlCondition+" and  C_BPartner_ID = "+search_BPartner_ID;
		}
		if(searchAmt != null ){
				sqlCondition=sqlCondition+" and  amount = "+searchAmt;			
		}
		if(searchDocumentno != null && !searchDocumentno.equals("") ){
				sqlCondition=sqlCondition+" and  documentno = '"+searchDocumentno+"'";
		}
		
		 Timestamp rcvDateFrom = (Timestamp)rcvDateFromField.getValue();
		 Timestamp rcvDateTo = (Timestamp)rcvDateToField.getValue();
		 
		if(rcvDateFrom != null){
			Timestamp prevDay = new Timestamp(rcvDateFrom.getTime() - (1000 * 60 * 60 * 24));
			sqlCondition=sqlCondition+" and  activityCreatedDate > '"+prevDay+"'";
		}
		if(rcvDateTo != null){
			Timestamp nextDay = new Timestamp(rcvDateTo.getTime() + (1000 * 60 * 60 * 24));
			sqlCondition=sqlCondition+" and  activityCreatedDate < '"+nextDay+"'";
		}

		//=============Order by =====
		
		if(orderBy != null && orderBy.equals("ldocType")){ 
			sqlOrderBy = " docTypeName asc ";
			if (doctype_asc == 1) 	sqlOrderBy = " docTypeName desc";
		}
		else if(orderBy != null &&  orderBy.equals("ldocNo")){ 
			sqlOrderBy = " documentno asc ";
			if (docNo_asc == 1) 	sqlOrderBy = " documentno desc";
		}
		else if(orderBy != null && orderBy.equals("lBP")){ 
			sqlOrderBy = " bpname asc ";
			if (bp_asc == 1) 	sqlOrderBy = " bpname desc";
		}
		else if(orderBy != null && orderBy.equals("lAmt")){ 
			sqlOrderBy = " amount asc ";
			if (amt_asc == 1) 	sqlOrderBy = " amount desc";
		}
		else if(orderBy != null && orderBy.equals("lPreparedBy")){ 
			sqlOrderBy = " preparedBy_name asc ";
			if (prepared_asc == 1) 	sqlOrderBy = " preparedBy_name desc";

		}
		else if(orderBy != null && orderBy.equals("lrcvDate")){ 
			sqlOrderBy = " activityCreatedDate asc ";
			if (rcvDate_asc == 1) 	sqlOrderBy = " activityCreatedDate desc";
		}
		
		//=======

		int MAX_ACTIVITIES_IN_LIST = MSysConfig.getIntValue("MAX_ACTIVITIES_IN_LIST", 300, Env.getAD_Client_ID(Env.getCtx())); 
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		ArrayList list = new ArrayList();
		
		String sql = " \n" + 
				"select AD_WF_Activity_ID, docType_ID, documentno, C_BPartner_ID, preparedby_ID, amount, activityCreatedDate\n" + 
				",docTypeName\n" + 
				"from("
				+ " select thr.t_hr_recruitmentrequisition_ID as AD_WF_Activity_ID, thr.C_DocType_ID as docType_ID , thr.documentno , (select c_bpartner_ID from hr_employee he where \n" + 
				" hr_employee_ID = thr.hr_employee_ID) as C_BPartner_ID, thr.createdby as preparedby_ID, 0 as amount, thr.updated as activityCreatedDate\n" + 
				" ,(Select name from C_DocType where C_DocType_ID= thr.C_DocType_ID ) as docTypeName\n" + 
				"from t_hr_recruitmentrequisition thr \n" + 
				"where thr.isactive ='Y' and thr.docstatus ='IP'\n" + 
				"and thr.issenttorecommender ='Y'\n" + 
				"and ( 	(thr.recommender1_id = "+HR_Employee_ID+" and thr.recommender1approved ='N')\n" + 
				"		or (thr.recommender2_id = "+HR_Employee_ID+" and thr.recommender2approved ='N')\n" + 
				"		or (thr.recommender3_id = "+HR_Employee_ID+" and thr.recommender3approved ='N')\n" + 
				"		or (thr.recommender4_id = "+HR_Employee_ID+" and thr.recommender4approved ='N')\n"
				+"		or (thr.recommender5_id = "+HR_Employee_ID+" and thr.recommender5approved ='N')\n"
				+"		or (thr.recommender6_id = "+HR_Employee_ID+" and thr.recommender6approved ='N')\n"
				+"		or (thr.recommender7_id = "+HR_Employee_ID+" and thr.recommender7approved ='N')\n"
				+"		or (thr.recommender8_id = "+HR_Employee_ID+" and thr.recommender8approved ='N')\n"
				+"		or (thr.HR_Approver1_ID = "+HR_Employee_ID+" and thr.HR_Approver1Approved ='N')\n"
				+"		or (thr.HR_Approver2_ID = "+HR_Employee_ID+" and thr.HR_Approver2Approved ='N')\n"
						+ " or gmhr_ID = " + HR_Employee_ID+
				")\n" + 
				") as main "				
				+ " where 1=1 "+sqlCondition
				+ " order by "+sqlOrderBy ;
				
				/*"Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
				+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
				+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
				+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
				+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name "
				+ " , startdate,enddate ,leavetype,purpose,HR_Employee_ID "
				+ ", RelievingOfficer " //--Added by ayesha
				+ " From ("
				+ " SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate"
				+ " , lv.C_DocType_ID   as docType_ID"				
				+ " , lv.documentno  as documentno"
				+ " ,lv.C_BPartner_ID as C_BPartner_ID"
				+ " , cast(lv.T_Leave_day AS numeric)  as amount"				
				+ " , lv.createdby as preparedby_ID "
				//===added by ayesha
				+ 
				"       ,  lv.leaving_from   as startdate "
				+ 
				"       ,  lv.leaving_to   enddate "
				+ " ,  lv.leave_type   as leavetype "
				+ " ,   lv.purpose  as purpose "
				+ " ,  lv.HR_Employee_ID   as HR_Employee_ID"
				+ ", lv.RelievingOfficer "
				//===end ayesha
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join T_LeaveApplication lv on (tb.tablename = 'T_LeaveApplication' and lv.T_LeaveApplication_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND  lv.T_LeaveApplication_ID is not null"
				+ " ORDER BY a.Created ) main"
				+ " where 1=1 "+sqlCondition
				+ " order by "+sqlOrderBy ;
				*/
		
		//int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
	//	MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
	//	sql = role.addAccessSQL(sql, "a", true, false);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			//pstmt.setInt (1, AD_User_ID);
			/*pstmt.setInt (2, AD_User_ID);
			pstmt.setInt (3, AD_User_ID);
			pstmt.setInt (4, AD_User_ID);*/
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				Vector line = new Vector();
				line.add(rs.getInt(1)); //==AD_WF_Activity_ID
				line.add(rs.getInt(2)); //== docType_ID
				line.add(rs.getString(3)); //=== documentno
				line.add(rs.getInt(4)); //==== C_BPartner_ID
				line.add(rs.getInt(5)); //==== preparedby_ID
				line.add(rs.getBigDecimal(6)); //===amount
				line.add(rs.getTimestamp(7)); //===activityCreatedDate
				//====================================
				//System.out.println("test===="+rs.getString(11));
			//	System.out.println("test===="+rs.getString(12));								
			//	line.add(rs.getTimestamp(11)); //===startdate
			//	line.add(rs.getTimestamp(12)); //===enddate
			//	int leaveType = Integer.valueOf(rs.getString(13)).intValue();
									
				list.add (line);

				if (list.size() > MAX_ACTIVITIES_IN_LIST && MAX_ACTIVITIES_IN_LIST > 0)
				{
					log.warning("More then 300 Activities - ignored");
					break;
				}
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
		

		return list;
	}	//	loadActivities

	Label ldocType = new Label("Document Type");
	Label ldocNo = new Label("Document No");
	Label lBP = new Label("Employee");
	Label lAmt = new Label("Total Leave Day ");
	Label lPreparedBy = new Label("Prepared By");
	Label lrcvDate = new Label("Request Receive Date");
	Label lvdateFrom = new Label("Date From");
	Label lvdateto = new Label("Date To");
	Label lv = new Label("Leave Type");
	Label purpose = new Label("Leave Purpose");
	Label lrelOff = new Label("Relieving Officer");

	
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
		//mrList.clear();
		//all_activityList.clear();
		
		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t,1);
				
		t = new Label("Serial No");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t,1);
		
		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lrcvDate,2);
		lrcvDate.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Document Type");
		ldocType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocType,2);
		ldocType.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Document No");
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocNo,2);
		ldocNo.addEventListener(Events.ON_CLICK, this);

		//t = new Label("Business Partner");
		lBP.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lBP,2);
		lBP.addEventListener(Events.ON_CLICK, this);
		
		//=====================================
		Label l= new Label("Designation");
		l.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(l,2);
		
		l= new Label("Department");
		l.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(l,2);
				
		lv.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		//rcvProductColRow.appendCellChild(lv,2);
		
		purpose.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		//rcvProductColRow.appendCellChild(purpose,4);
		
		lvdateFrom.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		//rcvProductColRow.appendCellChild(lvdateFrom,2);
		
		lvdateto.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		//rcvProductColRow.appendCellChild(lvdateto,2);
				
		//====================================

		//t = new Label("Amount");
		lAmt.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		//rcvProductColRow.appendCellChild(lAmt,2);
		///lAmt.addEventListener(Events.ON_CLICK, this);

		lrelOff.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		//rcvProductColRow.appendCellChild(lrelOff,2);
				
		//t = new Label("Prepared By");
		lPreparedBy.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		//rcvProductColRow.appendCellChild(lPreparedBy,1);
		lPreparedBy.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Prepared By");
		Label expectedDate= new Label ("Expected Date");
		expectedDate.setStyle("font-weight:bold;color:blue");
		//rcvProductColRow.appendCellChild(expectedDate,1);
		//lPreparedBy.addEventListener(Events.ON_CLICK, this);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:75%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Documents waiting for approval";
		
		m_activity_List.clear();
		m_activity_List=getUserActivities();
		for(int i=0; i<m_activity_List.size();i++){
			//int m_activity_ID=(Integer)m_activity_List.get(i);
			Vector line = (Vector) m_activity_List.get(i);						
			addDisplay(i+1, line);
		}
		
		//==============Clear Selected Part ==============
		m_AD_WF_Activity_ID = 0;
		m_activity= null;
		docTypeField.setValue("");
		docNoField.setValue("");
	//	forwardField.setValue(null);
		//supervisorField.setValue(null);
		bpartnerSearch.setValue(null);
		forwardTo_ID=0;
		msgField.setValue(null);
		fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID =0 ;
		answerField.setValue(null);
		otherInfoField.setValue("");
		
		Caption title = new Caption(title1);
		grpReceivePanel.appendChild(title);
	} // addBOMLines


	public void addDisplay(int sl, Vector aline)  //int activity_ID
	{
		rcvProductColRow = rcvProductRows.newRow();
		
		int activity_ID = (Integer) aline.get(0);	
		int doctype_ID = (Integer) aline.get(1);					
		String documentno = (String) aline.get(2);					
		int bp_ID = (Integer) aline.get(3);		
		int preparedBy_ID = (Integer) aline.get(4);					
		BigDecimal payAmt = (BigDecimal) aline.get(5);					
		Timestamp rcvDate = (Timestamp) aline.get(6);
	//	Timestamp startDate = (Timestamp) aline.get(7);
	///	Timestamp endDate = (Timestamp) aline.get(8);
	//	String leave_Type = aline.get(9)+"";
	//	String purpose = aline.get(10)+"";
	//	int HR_Employee_ID = (Integer) aline.get(11);
	//	String reloff = aline.get(12)+"";
		//Vector line =new Vector();
		
		//MWFActivity activity=new MWFActivity(Env.getCtx(),activity_ID,null);
		//MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
		MDocType dt = null;
		MBPartner partner = null;
		MBPartner preparedBy = null;
		
		MUser puser = null;
		
		if( doctype_ID > 0)
			dt = new MDocType(Env.getCtx(),doctype_ID,null);
		if( bp_ID > 0)
			partner = new MBPartner(Env.getCtx(), bp_ID, null);
		if( preparedBy_ID > 0){
			puser = new MUser (Env.getCtx(), preparedBy_ID,null);
			if(puser.getC_BPartner_ID()>0)
				preparedBy = new MBPartner(Env.getCtx(), puser.getC_BPartner_ID(), null);
		}
		MHRRecruitmentRequisition req = new MHRRecruitmentRequisition(Env.getCtx(), activity_ID, null);
		
		 desg="";
		 dept="";
		int emp_ID= req.getHR_Employee_ID();
		if(emp_ID>0) {
			 desg="";
			 dept="";
			 getEmployeeInfo(emp_ID);
		}

		Checkbox cb = new Checkbox();
		//cb.setImage("/images/Cancel16.png");
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		rcvProductColRow.appendCellChild(cb,1);
		m_selectionList.add(cb);
		
		Label serialNolabel = new Label();
		serialNolabel.setValue(""+sl);
		rcvProductColRow.appendCellChild(serialNolabel,1);
		
		Label rcvDatelabel = new Label();
		rcvDatelabel.setValue(""+rcvDate.toString().substring(0,10));
		rcvProductColRow.appendCellChild(rcvDatelabel,2);
		
		Label docTypelabel = new Label();
		docTypelabel.setValue("");
		rcvProductColRow.appendCellChild(docTypelabel,2);
		
		Label docNolabel = new Label();
		docNolabel.setValue("");
		docNolabel.setValue(""+documentno);
		rcvProductColRow.appendCellChild(docNolabel,2);
		
		Label bplabel = new Label();
		bplabel.setValue("");
		rcvProductColRow.appendCellChild(bplabel,2);
		
		//=================================added by ayesha=====
		
		Label l = new Label();
		l.setValue(desg);
		rcvProductColRow.appendCellChild(l,2);
		
		l = new Label();
		l.setValue(dept);
		rcvProductColRow.appendCellChild(l,2);
		
		/*
		Label lv = new Label();
		lv.setValue(""+leave_Type);
		rcvProductColRow.appendCellChild(lv,2);
		
		
		Textbox dynRowremakrs = new Textbox();
		if(purpose == null ) {
			purpose="";
		}
		if(purpose!=null && purpose.equals("null") ) {
			purpose="";
		}
				
		dynRowremakrs.setValue(purpose);
		dynRowremakrs.setMultiline(true);
		dynRowremakrs.setReadonly(true);
		dynRowremakrs.setWidth("150px");
		rcvProductColRow.appendCellChild(dynRowremakrs,4);
		
		Label sdate = new Label();
		sdate.setValue(""+startDate.toString().substring(0,10));
		rcvProductColRow.appendCellChild(sdate,2);
		
		Label edate = new Label();
		edate.setValue(""+endDate.toString().substring(0,10));
		rcvProductColRow.appendCellChild(edate,2);
		//======================================end

		 
		
		Label amountlabel = new Label();
		
		//--Ayesha for Leave
		if(dt.getName().equals("Leave Application")) {
	
			amountlabel.setValue(""+payAmt);
		}else {
		//end
			if(payAmt!=null) {
				DecimalFormat df = new DecimalFormat("#,###");
				String net_payable=df.format(payAmt.setScale(0,BigDecimal.ROUND_HALF_UP));
				amountlabel.setValue(""+net_payable);
			}
			else {
				amountlabel.setValue("");
			}
		}
		
		
		rcvProductColRow.appendCellChild(amountlabel,2);
		
		dynRowremakrs = new Textbox();
		
		if(reloff==null ) {
			reloff="";
		}
		if(reloff!=null && reloff.equals("null") ) {
			reloff="";
		}		
		dynRowremakrs.setValue(reloff);
		dynRowremakrs.setMultiline(true);
		dynRowremakrs.setReadonly(true);
		ZKUpdateUtil.setWidth(dynRowremakrs, "100%");
		rcvProductColRow.appendCellChild(dynRowremakrs,2);
		*/
		
		Label preparedlabel = new Label();
		preparedlabel.setValue("");
		//rcvProductColRow.appendCellChild(preparedlabel,1);
		
		Label expectedDatelabel = new Label();
		expectedDatelabel.setValue("");
		//rcvProductColRow.appendCellChild(expectedDatelabel,1);
		
		if( doctype_ID > 0) {
			docTypelabel.setValue(""+dt.getName());
			
		}
		
		if( bp_ID > 0)
			bplabel.setValue(""+partner.getName());
		if( preparedBy_ID > 0){
			String preparedByName=puser.getName();
			if(puser.getC_BPartner_ID()>0)
				preparedByName=preparedBy.getName();
			
			else{
				preparedlabel.setValue(preparedByName);			
			}
		}
		
		
	} // addDisplay
	
	
	private void getEmployeeInfo(int HR_Employee_ID) {
		
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		sql = new StringBuffer("");
		
		sql.append("Select" +
				" dept.name as dept," +
				" job.name as desig "+
				" from" +
				" hr_employee as emp"+
				"  join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)" +						
				"  join hr_job as job on (job.hr_job_id = emp.hr_job_id)" +
				" where" +
				" emp.hr_employee_id = " +HR_Employee_ID +
				" and emp.isactive = 'Y'");
		
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if(rs.next())
			{
				
				dept=rs.getString(1);						
				desg=rs.getString(2);
				
			}
			
		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}




	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {
		try 
		{
			SimpleDateFormat formatter11 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
		    Date date11 = new Date();  
			String beforeSaveLogMsg1=" Document No : "+docNoField.getValue()+" ; Checking Start ; Approved : "+answer_ID+" ; Time : "+formatter11.format(date11)+" User : "+AD_User_ID;;
			writeLogBeforeSave(beforeSaveLogMsg1);
			
			if (m_AD_WF_Activity_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
				isEntered = false;
				return;
			}
			
			/*
			if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed from another window.");
				isEntered = false;
				return;
			}
			*/
			MHRRecruitmentRequisition req = new MHRRecruitmentRequisition(Env.getCtx(), m_AD_WF_Activity_ID, null);

			if (answer_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
				isEntered = false;
				return;
			}
			if (answer_ID == 2)
			{
    			String textMsg = msgField.getValue();
    		
    			if(textMsg == null || textMsg.equals("")){
				//	String sms= " according to<font color=red size=3> BL-2006(10.4) </font> \n";
					FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve "));//+sms));
					isEntered = false;
					return;
    			}
			}
						
			String fw_msg="";;
			String fw_name="";
					
			isHR = false;
			isSelfHR = false;
					
			if(forwardTo_ID  > 0){								
				MHREmployee fwusr=new MHREmployee(Env.getCtx(),forwardTo_ID,null);
				fw_name=fwusr.getName();
				if(fwusr.getC_BPartner_ID() > 0){
					MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
					fw_name=fw_bp.getName();
				}
				
				//==================
				/*
				String sql = " select hr_department_id from hr_department "
						+ " where hr_department_id in "
						+ " (select hr_department_id from hr_department where name ilike '%HR%' ) "
						+ " and hr_department_id = "+fwusr.getHR_Department_ID()
						+ " ";
				*/
				
				String sql =
				        " WITH RECURSIVE department_hierarchy AS ( "
				      + "    SELECT hr_department_id, name, hr_department_parent_id "
				      + "    FROM hr_department "
				      + "    WHERE hr_department_id = " + fwusr.getHR_Department_ID()
				      + " "
				      + "    UNION ALL "
				      + " "
				      + "    SELECT d.hr_department_id, d.name, d.hr_department_parent_id "
				      + "    FROM hr_department d "
				      + "    INNER JOIN department_hierarchy dh "
				      + "        ON d.hr_department_id = dh.hr_department_parent_id "
				      + ") "
				      + " SELECT hr_department_id "
				      + " FROM department_hierarchy "
				      + " WHERE hr_department_parent_id IS NULL "
				      + " AND (name ILIKE 'HR' or name ILIKE 'HRM') ";
				
		        PreparedStatement pstmt = null;
		        ResultSet rs = null;
		        try {
		            pstmt = DB.prepareStatement (sql, get_TrxName());
		            rs = pstmt.executeQuery();
		            while (rs.next()) {
		            	isHR = true;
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
				//===================								
			}
			
			
			//==================
			if(HR_Employee_ID > 0) {
				MHREmployee fwusr=new MHREmployee(Env.getCtx(),HR_Employee_ID,null);
				
				/*
				String sql = " select hr_department_id from hr_department "
						+ " where hr_department_id in "
						+ " (select hr_department_id from hr_department where name ilike '%HR%' ) "
						+ " and hr_department_id = "+fwusr.getHR_Department_ID()
						+ " ";
				*/
				
				String sql =
				        " WITH RECURSIVE department_hierarchy AS ( "
				      + "    SELECT hr_department_id, name, hr_department_parent_id "
				      + "    FROM hr_department "
				      + "    WHERE hr_department_id = " + fwusr.getHR_Department_ID()
				      + " "
				      + "    UNION ALL "
				      + " "
				      + "    SELECT d.hr_department_id, d.name, d.hr_department_parent_id "
				      + "    FROM hr_department d "
				      + "    INNER JOIN department_hierarchy dh "
				      + "        ON d.hr_department_id = dh.hr_department_parent_id "
				      + ") "
				      + " SELECT hr_department_id "
				      + " FROM department_hierarchy "
				      + " WHERE hr_department_parent_id IS NULL "
				      + " AND (name ILIKE 'HR' or name ILIKE 'HRM') ";
				
		        PreparedStatement pstmt = null;
		        ResultSet rs = null;
		        try {
		            pstmt = DB.prepareStatement (sql, get_TrxName());
		            rs = pstmt.executeQuery();
		            while (rs.next()) {
		            	isSelfHR = true;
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
			}
			
			if (answer_ID == 1){
				
				if(req.getGMHR_ID() > 0 && req.getGMHRDate() == null) {
					
					if(forwardTo_ID > 0) {
						FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Document cannot be further forwarded."));
						isEntered = false;
						return;
					}
				}
				
				if(req.getGMHR_ID() <= 0 ) {
					
					if(forwardTo_ID <= 0) {
						FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please forward ."));
						isEntered = false;
						return;
					}
				}
				
				if( forwardTo_ID == GM_ID) {	
					
					if(!isSelfHR) {
						if( req.getHR_Approver1_ID() <= 0 && req.getHR_Approver2_ID() <= 0 ) {
							
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please forward to HR before GM."));
							isEntered = false;
							return;
						}
					}					
				}
				
				///////////////////////////////////////////
				if(forwardTo_ID > 0) {
					
					if(HR_Employee_ID  == req.getRecommender1_ID()) {
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
					}
					
					if(HR_Employee_ID  == req.getRecommender2_ID()) {
						
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						
					}
					
					if(HR_Employee_ID  == req.getRecommender3_ID()) {
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						
					}
					
					if(HR_Employee_ID  == req.getRecommender4_ID()) {
						
						if(forwardTo_ID == req.getRecommender3_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						
					}
					
					/*
					 * 23 nov 2023 recommender 5 to 8 
					 */
					if(HR_Employee_ID  == req.getRecommender5_ID()) {
						
						if(forwardTo_ID == req.getRecommender4_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender3_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}						
					}

					if(HR_Employee_ID  == req.getRecommender6_ID()) {
						
						if(forwardTo_ID == req.getRecommender5_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender4_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender3_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}						
					}
					
					if(HR_Employee_ID  == req.getRecommender7_ID()) {
						
						if(forwardTo_ID == req.getRecommender6_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender5_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender4_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender3_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}						
					}
					
					
					if(HR_Employee_ID  == req.getRecommender8_ID()) {
						
						if(forwardTo_ID == req.getRecommender7_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender6_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender5_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender4_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender3_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}						
					}
					//end
					
					if(HR_Employee_ID  == req.getHR_Approver1_ID() ) {
						
						/*
						 * 23 nov 2023 
						 */
						if(forwardTo_ID == req.getRecommender8_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender7_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender6_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender5_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						//end
						
						if(forwardTo_ID == req.getRecommender4_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender3_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						
					}
					
					if(HR_Employee_ID  == req.getHR_Approver2_ID() ) {
						
						if(forwardTo_ID  == req.getHR_Approver1_ID() ) {
							
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						/*
						 * 23 nov 2023 
						 */
						if(forwardTo_ID == req.getRecommender8_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender7_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender6_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender5_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						//end
						
						if(forwardTo_ID == req.getRecommender4_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender3_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(forwardTo_ID == req.getRecommender2_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						if(forwardTo_ID == req.getRecommender1_ID()) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						if(HR_Employee_ID == forwardTo_ID) {
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please select correct forward ."));
							isEntered = false;
							return;
						}
						
						
					}
				}
				
				
				if(forwardTo_ID  > 0){
						
					fw_msg="This Doc ( No : "+req.getDocumentNo()+" ) "
							+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for approval." ;
				}
				else{
					fw_msg="This Doc ( No : "+req.getDocumentNo()+" ) "
							+" will be completed." ;
				}
			}
			else{
				MUser fwusr=new MUser(Env.getCtx(),req.getCreatedBy(),null);
				fw_name=fwusr.getName();
				if(fwusr.getC_BPartner_ID() > 0){
					MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
					fw_name=fw_bp.getName();
				}
				fw_msg="This Doc ( No : "+req.getDocumentNo()+" ) "
						+" will be send to <font color=red size=3><b> "+fw_name+" </b> </font> for checking again." ;
			}
			
						
			try {
				FDialog.ask(m_WindowNo, form," Do you want to save ?</br>  "+fw_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{

								SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
							    Date date1 = new Date();  
								String beforeSaveLogMsg=" Document No : "+docNoField.getValue()+" ; Save : Yes ; Approved : "+answer_ID+" ; Time : "+formatter1.format(date1)+" User : "+AD_User_ID;;
								//writeLogBeforeSave(beforeSaveLogMsg);
								
								try {
									cmd_save();
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
								isEntered = false;
							
							}
							else{
								SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
							    Date date1 = new Date();  
								String beforeSaveLogMsg=" Document No : "+docNoField.getValue()+" ; Save : Cancel ; Approved : "+answer_ID+" ; Time : "+formatter1.format(date1)+" User : "+AD_User_ID;;
							//	writeLogBeforeSave(beforeSaveLogMsg);
								isEntered = false;
							}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
			

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
	}	
	
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_ARCreditMemo))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	
	private int getApprovalCount (int record_ID)
	{

		int sl_no=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
					
		String sql = "";

		sql =   " Select count(record_id) sl"
				+ " from ad_wf_eventAudit eva"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)"
				+ " where  eva.ad_table_id in (select ad_table_id from ad_table t where tablename='T_Bill_Checking') "
				+ " and record_id= "+record_ID+" and wn.action='C' "
				;	

		try {
			pstmt = DB.prepareStatement(sql,null);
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
		}
		finally{
			try{
				if(rs!=null) rs.close();
				if(pstmt != null) pstmt.close();
				pstmt = null;
				rs = null;
			}
			catch (Exception e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sl_no;
	}
	
	private int getProcessedDoc (int record_ID)
	{

		int existrecordID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
					
		String sql = "";

		sql =   " Select a.AD_WF_Activity_ID "
				+ " From AD_WF_Activity a"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID+" AND a.AD_User_ID="+ AD_User_ID
				+" and a.AD_WF_Activity_ID = "+record_ID
				;	

		try {
			pstmt = DB.prepareStatement(sql,null);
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
		}
		finally{
			try{
				if(rs!=null) rs.close();
				if(pstmt != null) pstmt.close();
				pstmt = null;
				rs = null;
			}
			catch (Exception e) {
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
	 * @param source
	 *            JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				if(isSelectionSelected(m_selectionList.get(i))){
					Vector line = (Vector)m_activity_List.get(i); //mrList
					
					m_AD_WF_Activity_ID=(Integer)line.get(0);
					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String docNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
				//	m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
				//	MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					
					if(doctype_ID > 0){
						MDocType dt= new MDocType(Env.getCtx(),doctype_ID,null);
						docTypeField.setValue(dt.getName());
					}
					
					
					docNoField.setValue(docNo);
					
					String history = ""+getApprovalHistory(m_AD_WF_Activity_ID);

					fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'>"+history+"</div>");

					msgField.setValue(null);
					
				/*	forwardField.removeAllItems();
					
					KeyNamePair[] forwardToPair = getForward(m_activity.getAD_User_ID(),m_activity.getRecord_ID(),table); 

					for (int k = 0; k < forwardToPair.length; k++)
					{
						forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);
						/*if(forwardToPair !=null && forwardToPair.length ==2)
						{	
							if(forwardToPair[k].getKey() != -1)
							{
								forwardField.setSelectedIndex(1);
								forwardTo_ID=forwardToPair[k].getKey();
							}
						}*/
					//}
					MHRRecruitmentRequisition req = new MHRRecruitmentRequisition(Env.getCtx(), m_AD_WF_Activity_ID, null);
					//======================get attachment count======================
					MAttachment attch = MAttachment.get(Env.getCtx(), MHRRecruitmentRequisition.Table_ID, req.get_ID());
					if(attch != null) {
						int no = attch.getEntryCount();
						
						if(no > 0) {
							attachmentBtn.setEnabled(true);
						}else {
							attachmentBtn.setEnabled(false);
						}
					}else {
						attachmentBtn.setEnabled(false);
					}
				}
				else{
					m_AD_WF_Activity_ID = 0;
					m_activity= null;
					docTypeField.setValue("");
					docNoField.setValue("");
					forwardField.setValue(null);
					//supervisorField.setValue(null);
					bpartnerSearch.setValue(null);
					forwardTo_ID=0;
					msgField.setValue(null);
					fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
					answer_ID =0 ;
					answerField.setValue(null);
					attachmentBtn.setEnabled(false);
				}
			}
			else{
				Checkbox cd= (Checkbox)m_selectionList.get(i);
				cd.setSelected(false);
				attachmentBtn.setEnabled(false);
			}
		}
		
	} // cmd_selection
	
	private KeyNamePair[] getForward (int user_id,int recorID,MTable tbl)
	{
		String tablename="";;
		String sqlCondition="0";

		if(tbl != null) {
			tablename =tbl.getTableName();
			sqlCondition="(Select C_Doctype_ID from "+tablename+" where "+tablename+"_ID="+recorID+")";
		}
		
		String sql = "";
	
		sql =   " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " ,case when ds.AD_User_ID = "+user_id+" then 1 else 2 end as sl  "
				+ " from T_DocWiseSupervisor ds"
				+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
				+ " where 	C_DocType_ID="+sqlCondition
				//+ " and (ds.AD_User_ID in (Select distinct supervisor_id from  T_DocWiseSupervisor where AD_User_ID = "+user_id+") "
				//+ " or ds.AD_User_ID = "+user_id+")"
				+ " and ds.AD_User_ID = "+user_id+""
				+ " and ds.isActive='Y' "
				;		
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	private int getForwardTo (int user_id,int recorID,MTable tbl)
	{
		String tablename="";;
		String sqlCondition="0";
		int supervisor_id=0;
		
		if(tbl != null) {
			tablename =tbl.getTableName();
			sqlCondition="(Select C_Doctype_ID from "+tablename+" where "+tablename+"_ID="+recorID+")";
		}
					
		String sql = "";
	
		sql =   " Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " ,case when ds.AD_User_ID = "+user_id+" then 1 else 2 end as sl  "
				+ " from T_DocWiseSupervisor ds"
				+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
				+ " where 	C_DocType_ID="+sqlCondition
				+ " and ds.AD_User_ID = "+user_id+""
				+ " and ds.isActive='Y' "
				;		

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql,null);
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
	
	private String getApprovalHistory(int activity_ID){

		StringBuffer sb = new StringBuffer();
			
		String sql = 
				 " select \n"
				 + "	regexp_replace( 	(case\n"
				 + "		when thr.recommender1_id > 0 and thr.recommender1approved ='Y'  "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender1_id ) ||',Recommended' "
				 + "		when thr.recommender1_id > 0 and thr.recommender1approved ='N'  "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender1_id ) ||',Pending' "
				 + "		else '' "
				 + "		end) "
				 + "		|| '\n;' || "
				 + "		(case\n"
				 + "		when thr.recommender2_id > 0 and thr.recommender2approved ='Y'  "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender2_id ) ||',Recommended'"
				 + "		when thr.recommender2_id > 0 and thr.recommender2approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender2_id ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||	"
				 + "		(case"
				 + "		when thr.recommender3_id > 0 and thr.recommender3approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender3_id ) ||',Recommended'"
				 + "		when thr.recommender3_id > 0 and thr.recommender3approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender3_id ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||"
				 + "		 (case"
				 + "		when thr.recommender4_id > 0 and thr.recommender4approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender4_id ) ||',Recommended'"
				 + "		when thr.recommender4_id > 0 and thr.recommender4approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender4_id ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||"
				 + "		(case"
				 + "		when thr.recommender5_id > 0 and thr.recommender5approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender5_id ) ||',Recommended'"
				 + "		when thr.recommender5_id > 0 and thr.recommender5approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender5_id ) ||',Pending'\n"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||"
				 + "		(case"
				 + "		when thr.recommender6_id > 0 and thr.recommender6approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender6_id ) ||',Recommended'"
				 + "		when thr.recommender6_id > 0 and thr.recommender6approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender6_id ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||	"
				 + "		(case"
				 + "		when thr.recommender7_id > 0 and thr.recommender7approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender7_id ) ||',Recommended'"
				 + "		when thr.recommender7_id > 0 and thr.recommender7approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender7_id ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||"
				 + "		(case"
				 + "		when thr.recommender8_id > 0 and thr.recommender8approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender8_id ) ||',Recommended'"
				 + "		when thr.recommender8_id > 0 and thr.recommender8approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.recommender8_id ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||"
				 + "		(case"
				 + "		when thr.HR_Approver1_ID > 0 and thr.hr_approver1approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.HR_Approver1_ID ) ||',Recommended'"
				 + "		when thr.HR_Approver1_ID > 0 and thr.hr_approver1approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.HR_Approver1_ID ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;' ||  "
				 + "		(case"
				 + "		when thr.HR_Approver2_ID > 0 and thr.hr_approver2approved ='Y' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.HR_Approver2_ID ) ||',Recommended'"
				 + "		when thr.HR_Approver2_ID > 0 and thr.hr_approver2approved ='N' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.HR_Approver2_ID ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + "		|| '\n;'|| "
				 + "		(case"
				 + "		when thr.gmhr_id > 0 and thr.docstatus ='CO' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.gmhr_id ) ||',Approved'"
				 + "		when thr.gmhr_id > 0 and thr.docstatus ='IP' "
				 + "		then ( select name from hr_employee he where he.hr_employee_id =  thr.gmhr_id ) ||',Pending'"
				 + "		else  ''"
				 + "		end)"
				 + " ,'[\\n\\r]+', ' ', 'g')  "
				 + "from "
				 + "	t_hr_recruitmentrequisition thr "
				 + "where "
				 + "	thr.t_hr_recruitmentrequisition_id  = "+activity_ID
				 + "";
	
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				String pattern = "(\\\\r\\\\n)";

				String text ="";
				text =rs.getString(1);
				text = rs.getString(1).replaceAll(pattern,"");
				sb.append("<p>");
				sb.append(getHTMLpart("b", text));
				sb.append("</p>");
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally{
				DB.close(rs, pstmt);
				rs=null;
				pstmt= null;			
		}
		return sb.toString();

	}
	
	/**
	 * 	Get HTML part
	 *	@param tag HTML tag
	 *	@param content content
	 *	@return <tag>content</tag>
	 */
	private StringBuffer getHTMLpart (String tag, String content)
	{
		StringBuffer sb = new StringBuffer();
		if (content == null || content.length() == 0)
			return sb;
		if (tag != null && tag.length() > 0)
			sb.append("<").append(tag).append(">");
		sb.append(content);
		if (tag != null && tag.length() > 0)
			sb.append("</").append(tag).append(">");
		return sb;
	}	//	getHTMLpart

	/**
	 * Is Selection Selected
	 * 
	 * @param source
	 *            CheckBox or RadioButton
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
	boolean isMailToTA =  false;

	private void cmd_save() throws Exception {
		
		//============= Re-Checkecing =======
		
		try 
		{
			if (m_AD_WF_Activity_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
				isEntered = false;
				return;
			}
			
			//==============if GM or not============
			MHRRecruitmentRequisition req = new MHRRecruitmentRequisition(Env.getCtx(), m_AD_WF_Activity_ID, null);

			if (answer_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
				isEntered = false;
				return;
			}
			if (answer_ID == 2)
			{
    			String textMsg = msgField.getValue();
    		
    			if(textMsg == null || textMsg.equals("")){
				//	String sms= " according to<font color=red size=3> BL-2006(10.4) </font> \n";
					FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve "));//+sms));
					isEntered = false;
					return;
    			}
			}
						
			String fw_msg="";;
			String fw_name="";
					
			if(forwardTo_ID  > 0){								
				MHREmployee fwusr=new MHREmployee(Env.getCtx(),forwardTo_ID,null);
				fw_name=fwusr.getName();
				if(fwusr.getC_BPartner_ID() > 0){
					MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
					fw_name=fw_bp.getName();
				}
			}
			if (answer_ID == 1){
				
				if(req.getGMHR_ID() > 0 && req.getGMHRDate() == null) {
					
					if(forwardTo_ID > 0) {
						FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Document cannot be further forwarded."));
						isEntered = false;
						return;
					}
				}
				
				if(req.getGMHR_ID() <= 0 ) {
					
					if(forwardTo_ID <= 0) {
						FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please forward ."));
						isEntered = false;
						return;
					}
				}
				
				if( forwardTo_ID == GM_ID) {	
					if(!isSelfHR) {
						if( req.getHR_Approver1_ID() <= 0 && req.getHR_Approver2_ID() <= 0 ) {
							
							FDialog.error(m_WindowNo, form, "Error", Msg.getMsg(Env.getCtx(), "Please forward to HR before GM."));
							isEntered = false;
							return;
						}	
					}				
				}
				
				
				
				if(forwardTo_ID  > 0){
						
					fw_msg="This Doc ( No : "+req.getDocumentNo()+" ) "
							+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for approval." ;
				}
				else{
					fw_msg="This Doc ( No : "+req.getDocumentNo()+" ) "
							+" will be completed." ;
				}
			}
			else{
				MUser fwusr=new MUser(Env.getCtx(),req.getCreatedBy(),null);
				fw_name=fwusr.getName();
				if(fwusr.getC_BPartner_ID() > 0){
					MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
					fw_name=fw_bp.getName();
				}
				fw_msg="This Doc ( No : "+req.getDocumentNo()+" ) "
						+" will be send to <font color=red size=3><b> "+fw_name+" </b> </font> for checking again." ;
			}			

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
			isEntered = false;
			confirmPanel.setEnabled("Ok", true);
		}
		
		//==========End recheking=============
		
		
		Boolean iscommit=true;
		info = "";
		
		String textMsg = msgField.getValue();
		String docNo = docNoField.getValue();
		String logMsg = "";
		Timestamp now = new Timestamp(System.currentTimeMillis());
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WApprovalWorkflowRR"), true);
			//System.out.println("WApprovalWorkflow.java=====trx.getTrxName()::"+trx.getTrxName());
			//System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				
				isMailToTA =  false;
								
				MHRRecruitmentRequisition req = new MHRRecruitmentRequisition(Env.getCtx(), m_AD_WF_Activity_ID, get_TrxName());

				if(answer_ID == 1 && forwardTo_ID > 0){
					
					if(req.getRecommender1_ID() == HR_Employee_ID && !req.isRecommender1Approved()) {
						
						req.setRecommender1Approved(true);
						req.setRecommender1_Date(now);
						req.setRecommender1_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender1: "+textMsg+"\n");
						
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}
						else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							 isMailToTA =  true;
						}else {
							req.setRecommender2_ID(forwardTo_ID);							
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					else if(req.getRecommender2_ID() == HR_Employee_ID && !req.isRecommender2Approved()) {
						
						req.setRecommender2Approved(true);
						req.setRecommender2_Date(now);
						req.setRecommender2_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender2: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							isMailToTA =  true;
						}else {
							req.setRecommender3_ID(forwardTo_ID);
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					else if(req.getRecommender3_ID() == HR_Employee_ID && !req.isRecommender3Approved()) {
						
						req.setRecommender3Approved(true);
						req.setRecommender3_Date(now);
						req.setRecommender3_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender3: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							isMailToTA =  true;
						}else {
							req.setRecommender4_ID(forwardTo_ID);
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					else if(req.getRecommender4_ID() == HR_Employee_ID && !req.isRecommender4Approved()) {
						
						req.setRecommender4Approved(true);
						req.setRecommender4_Date(now);
						req.setRecommender4_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender4: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							isMailToTA =  true;
						}else {
							req.setRecommender5_ID(forwardTo_ID); //@23Nov2023@ Recommender5 to 8
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					/*
					 * @23Nov2023@ Recommender5 to 8
					 */
					else if(req.getRecommender5_ID() == HR_Employee_ID && !req.isRecommender5Approved()) {
						
						req.setRecommender5Approved(true);
						req.setRecommender5_Date(now);
						req.setRecommender5_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender5: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							isMailToTA =  true;
						}else {
							req.setRecommender6_ID(forwardTo_ID);
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					else if(req.getRecommender6_ID() == HR_Employee_ID && !req.isRecommender6Approved()) {
						
						req.setRecommender6Approved(true);
						req.setRecommender6_Date(now);
						req.setRecommender6_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender6: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							isMailToTA =  true;
						}else {
							req.setRecommender7_ID(forwardTo_ID);
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					else if(req.getRecommender7_ID() == HR_Employee_ID && !req.isRecommender7Approved()) {
						
						req.setRecommender7Approved(true);
						req.setRecommender7_Date(now);
						req.setRecommender7_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender7: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							isMailToTA =  true;
						}else {
							req.setRecommender8_ID(forwardTo_ID);
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					else if(req.getRecommender8_ID() == HR_Employee_ID && !req.isRecommender8Approved()) {
						
						req.setRecommender8Approved(true);
						req.setRecommender8_Date(now);
						req.setRecommender8_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"Recommender8: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else if(isHR) {
							req.setHR_Approver1_ID(forwardTo_ID);
							isMailToTA =  true;
						}else {
							//req.setRecommender9_ID(forwardTo_ID);
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					//end
					else if(req.getHR_Approver1_ID() == HR_Employee_ID && !req.isHR_Approver1Approved()) {
						req.setHR_Approver1Approved(true);
						req.setHR_Approver1Date(now);
						req.setHR_Approver1_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"HR_Approver1: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}else {
							req.setHR_Approver2_ID(forwardTo_ID);
							isMailToTA =  true;
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					else if(req.getHR_Approver2_ID() == HR_Employee_ID && !req.isHR_Approver2Approved()) {
						req.setHR_Approver2Approved(true);
						req.setHR_Approver2Date(now);
						req.setHR_Approver2_Msg(textMsg);
						
						if(textMsg != null )
							req.setDescription(req.getDescription()+"HR_Approver2: "+textMsg+"\n");
						
						if(forwardTo_ID == GM_ID) {
							req.setGMHR_ID(forwardTo_ID);
						}
						
						if(!req.save()) {
							iscommit = false;
							info="Error. Can not forward for next approval.Document No : "+docNo;
						}else {
							info="Document forwarded successfully";
						}
					}
					
					if(iscommit) 
						sentMail(forwardTo_ID,req);
					
					
				}else { //==========approve or reject
					
					String value = "N";
					if(answer_ID == 1) value = "Y";
					if(answer_ID == 2) value = "N";
					
					if(answer_ID == 1) {
						
						if(HR_Employee_ID == GM_ID) {
							
							req.setGMHRDate(now);
							req.setDocAction(MOrder.DOCACTION_Complete);
							req.setGM_Msg(textMsg);
							
							if(textMsg != null )
								req.setDescription(req.getDescription()+"GM: "+textMsg+"\n");
								
							if (!req.save()) {
								iscommit = false;
								info="Error. Can not completed .Document No : "+docNo;								
							}
							else {
								boolean isProcessed=req.processIt(req.DOCACTION_Complete);
								if(!req.save())
								{	
									iscommit = false;
									info="Error. Can not completed .Document No : "+docNo;
								}else {
									if("Y".equals(value)){
						    			if(!req.getDocStatus().equals(req.DOCSTATUS_Completed)){
						    				iscommit=false;
						    				info=info+" <br> Document could not be completed. Please try again. ERP Document No : "+req.getDocumentNo()+" , Document Status : "+req.getDocStatus();
						    				logMsg=logMsg+" ; Document could not be completed.";
						    			}else{
											info=info+" Approved . Document No : "+docNo;
										}
					    			}
								}
							}																					
						}
					}else {
						
						/*
						 * 
						 */
						if(HR_Employee_ID == req.getRecommender1_ID()) {
							req.setRecommender1_Msg(textMsg);
							req.setRecommender1_Date(now);
						}
						else if(HR_Employee_ID == req.getRecommender2_ID()) {
							req.setRecommender2_Msg(textMsg);
							req.setRecommender2_Date(now);
						}
						else if(HR_Employee_ID == req.getRecommender3_ID()) {
							req.setRecommender3_Msg(textMsg);
							req.setRecommender3_Date(now);
						}
						else if(HR_Employee_ID == req.getRecommender4_ID()) {
							req.setRecommender4_Msg(textMsg);
							req.setRecommender4_Date(now);
						}
						else if(HR_Employee_ID == req.getRecommender5_ID()) {
							req.setRecommender5_Msg(textMsg);
							req.setRecommender5_Date(now);
						}
						else if(HR_Employee_ID == req.getRecommender6_ID()) {
							req.setRecommender6_Msg(textMsg);
							req.setRecommender6_Date(now);
						}
						else if(HR_Employee_ID == req.getRecommender7_ID()) {
							req.setRecommender7_Msg(textMsg);
							req.setRecommender7_Date(now);
						}
						else if(HR_Employee_ID == req.getRecommender8_ID()) {
							req.setRecommender8_Msg(textMsg);
							req.setRecommender8_Date(now);
						}
						else if(HR_Employee_ID == req.getHR_Approver1_ID()) {
							req.setHR_Approver1_Msg(textMsg);
							req.setHR_Approver1Date(now);
						}
						else if(HR_Employee_ID == req.getHR_Approver2_ID()) {
							req.setHR_Approver2_Msg(textMsg);
							req.setHR_Approver2Date(now);
						}
						else if(HR_Employee_ID == GM_ID) {
							req.setGM_Msg(textMsg);
							req.setGMHRDate(now);
						}
						
						if (!req.save()) {
							iscommit = false;
							info="Error. Can not completed .Document No : "+docNo;								
						}
						//end
						
						if (!(req.processIt (DocAction.ACTION_Reject))) {
							iscommit = false;
							info="Error. Can not rejected .Document No : "+docNo;
							
						}else {
							req.setDescription(req.getDescription()+"RejectMsg: "+textMsg);
							
							if (!req.save()) {
								iscommit = false;
								info="Error. Can not completed .Document No : "+docNo;								
							}
						}
					}										
				}
												
				if (iscommit==true) {

					logMsg=logMsg+" ;  Done";
					trx.commit();
					SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
				    Date date1 = new Date();  
					String beforeSaveLogMsg=" Document No : "+docNoField.getValue()+" ; Save : Completed ; Approved : "+answer_ID+" ; Time : "+formatter1.format(date1);
					//writeLogBeforeSave(beforeSaveLogMsg);
					clear();				
					//FDialog.info(m_WindowNo, form, info);

				}
				else {
					isSave = false;
					iscommit = false;
					info=info+"Error. Rolled Back ";
					try {
						trx.rollback();
						
						//=========For Log

						logMsg=logMsg+" ;  Rolled Back. isCommit false.";
						
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					//System.out.println("Transaction has rollbacked");
					//FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
				}
			} else { // Transaction is not active
				
				//=========For Log
				iscommit = false;
				info=info+"Error. Rolled Back ";
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
			    Date date = new Date();  
				logMsg=logMsg+" ; Time : "+formatter.format(date)+" ;  Rolled Back. Transaction is not active.";
				
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				//System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				//FDialog.info(m_WindowNo, this, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			iscommit = false;
			info=info+"Error. Rolled Back ";
			
			//=========For Log
			SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
		    Date date = new Date();  
			logMsg=logMsg+" ; Time : "+formatter.format(date)+" ;  Rolled Back. Exception Found.";
			
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			//FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
			
		} finally {
			if (trx != null)
				trx.close();
			trx=null;
			//=====For Log
			writeLog(logMsg);
			if(iscommit) {
				FDialog.info(m_WindowNo, form, "info", info);
			}
			else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
			//FDialog.info(m_WindowNo, this, "info", "Rolled Back. "+info);
		}	
	}
	
	private void writeLog(String msg) {
		try 
	 	{
            FileWriter writer = new FileWriter("/u01/Billing_Log/BillingApprovalError.txt", true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
 
            bufferedWriter.newLine();
            bufferedWriter.write(""+msg);

            bufferedWriter.flush();
            bufferedWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	private void writeLogBeforeSave(String msg) {
		try 
	 	{
            FileWriter writer = new FileWriter("/u01/Billing_Log/LogBeforeSave.txt", true);
            BufferedWriter bufferedWriter = new BufferedWriter(writer);
 
            bufferedWriter.newLine();
            bufferedWriter.write(""+msg);

            bufferedWriter.flush();
            bufferedWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	private void clear(){//=================2019-01-23
		isEntered = false;
		
		m_AD_WF_Activity_ID = 0;
		m_activity= null;
		docTypeField.setValue("");
		docNoField.setValue("");
		forwardField.setValue(null);
		//supervisorField.setValue(null);
		bpartnerSearch.setValue(null);
		forwardTo_ID=0;
		msgField.setValue(null);
		fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID =0 ;
		answerField.setValue(null);
		//forwardField.removeAllItems();
		
		doctype_asc=0;
		rcvDate_asc=0;
		docNo_asc=0;
		bp_asc=0;
		amt_asc=0;
		prepared_asc=0;
		desigField2.setValue(null);
		totalDocField.setValue(""+getUserActivitiesCount());
		
		addReceiveLines();
	}

	
	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e
	 *            event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		//===Supervisor
	/*	if (name.equals("AD_User_ID")) {

			if (value != null) {
				supervisorField.setValue(value);
				forwardTo_ID = ((Integer) value).intValue();	
				
				MUser user = new MUser(Env.getCtx(),forwardTo_ID,null );
				MBPartner partner = null;
				if(user.getC_BPartner_ID()>0) {
					partner = new MBPartner (Env.getCtx(),user.getC_BPartner_ID(),null );
					String desg= getdesignation(user.getC_BPartner_ID());
					desigField2.setValue(desg);
				}
			}else {
				desigField2.setValue(null);
				forwardTo_ID=0;
			}
		}
	*/
		if(((String)name).equals("HR_Employee_ID"))
		{
			if(value != null)
			{
				int HR_Employee_ID = (Integer) value;
				MHREmployee  emp =new MHREmployee(Env.getCtx(), HR_Employee_ID, null);
				forwardTo_ID=HR_Employee_ID;
				
				if(emp.getC_BPartner_ID()>0) {
					int C_Bpartner_ID =emp.getC_BPartner_ID();
					//forwardTo_ID = getPersonalUserID(C_Bpartner_ID);
					//MBPartner partner = new MBPartner (Env.getCtx(),C_Bpartner_ID,null );
					String desg= getdesignation(C_Bpartner_ID);
					desigField2.setValue(desg);
					
				}	
				
				forwardField.setValue(null);
				
			}else {
				desigField2.setValue(null);
				forwardTo_ID=0;
				forwardField.setValue(null);
			}					
		}		
	/*	if(((String) name).equals("C_BPartner_ID"))
		{
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			
			if (value != null){
				search_BPartner_ID = Integer.parseInt(("" + value));
				searchBPField.setValue(search_BPartner_ID);
			}
			else{
				search_BPartner_ID = 0;
				searchBPField.setValue(null);
			}
			addReceiveLines();
		}
		if (((String) name).equals("Number")) 
			System.out.println("test"+name);
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;{
			searchAmt=(BigDecimal)searchAmtField.getValue();
			addReceiveLines();
		}
		*/
		if (((String) name).equals("Date")) {
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			addReceiveLines();
		}

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi
	 *            process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi
	 *            result of execute ASync call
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
		/*Timestamp DateTrx = (Timestamp) dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx,MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}*/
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
	 * @param trxName
	 *            transaction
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

	private String getdesignation(int C_BPartner_ID) {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String desg ="";
		String sql ="Select Distinct job.name as desig,  dept.name as dept, job.jobcant  \r\n" + 
				 ", l.value " + 
				"				from 	hr_employee emp  \r\n" + 
				"				 join hr_job as job on (emp.hr_job_id = job.hr_job_id) \r\n" +
				" 				 join hr_list l on(l.hr_list_ID = job.hr_list_ID) "+
				"				 join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) 				 \r\n" + 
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
		private void getEmpInfo(int bpartner_id) {
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			orgName ="";
			String sql = ""
					+ "Select emp.hr_employee_ID,org.Name "
					+ " from 	hr_employee emp  "
					+ " join AD_org as org on (emp.AD_org_id = org.AD_org_id) "
					//+ " join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
					//+ " left join hr_list l on(l.hr_list_ID = job.hr_list_ID) "
					//+ " join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
					//+ " left join AD_User as usr on (usr.C_BPartner_ID =emp.C_BPartner_ID) "
					//+ " left join AD_User as su on (usr.Supervisor_ID =su.AD_User_ID)"
					//+ " join C_BPartner as appr on (appr.C_BPartner_ID =emp.C_BPartner_ID)"
					//+ " left join AD_User as rsu on (su.Supervisor_ID =rsu.AD_User_ID)"
					//+ " left join C_BPartner as reviewer on (rsu.C_BPartner_ID =reviewer.C_BPartner_ID)"
					+ " where emp.ad_client_id = " + AD_Client_ID
					+ " and emp.C_BPartner_ID=" + bpartner_id;
			System.out.println("sql ::: " + sql);
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					
					HR_Employee_ID= rs.getInt(1);
					orgName = rs.getString(2);
					//jobgroup_employee= Integer.valueOf(rs.getString(2)).intValue();

				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		private int getPersonalUserID(int C_Bpartner_ID) {
			
			int  User_ID =0;
			/*
			String sql ="select usr.AD_User_ID from AD_User usr " + 
					"		join AD_User_Roles rusr on(usr.AD_User_ID = rusr.AD_User_ID) " + 
					"		join AD_Role role on(role.AD_Role_ID = rusr.AD_Role_ID) " + 
					"		where usr.C_Bpartner_ID = " + C_Bpartner_ID+
					"		and role.name like 'Payroll Personal Information%' "
					+ " and usr.isActive='Y'  and rusr.isActive ='Y' and role.isActive ='Y' "
					+ "";
			*/
			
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
		
		private void sentMail(int recommender1_ID, MHRRecruitmentRequisition req) {
			
			if(recommender1_ID > 0) {
				MHREmployee emp = new MHREmployee(Env.getCtx(), req.getHR_Employee_ID(), null);	
				MClientExt client = new MClientExt(Env.getCtx(), emp.getAD_Client_ID(), get_TrxName()); //MClient client = MClient.get(Env.getCtx(), emp.getAD_Client_ID());

				int mailText_ID=getMailTemplate("ForwardToRR",emp.getAD_Client_ID());
				
				if(mailText_ID > 0) {
					MMailText mailtext = new MMailText(Env.getCtx(),mailText_ID,null);
					mailtext.setPO(req);

					String subject = mailtext.getMailHeader();

					String message = mailtext.getMailText(true)
					+ "\n-----\n";
					
					if(req != null) {
						
						try {
							
							String orgname = "";
							
							if(emp.getAD_Org_ID() > 0)
							{
								MOrg org = new MOrg(Env.getCtx(), emp.getAD_Org_ID(), get_TrxName());
								orgname= org.getName();
							}
							String employeename = "";
							if(orgname != null && orgname.length() > 1) {
								employeename = emp.getValue()+"-"+emp.getName()
								+", "+emp.getHR_Job().getName()+", "+emp.getHR_Department().getName() +", "+orgname;
							}else {
								employeename = emp.getValue()+"-"+emp.getName()
								+", "+emp.getHR_Job().getName()+", "+emp.getHR_Department().getName();
							}
							
							Env.setContext(Env.getCtx(), "#employee", employeename);
						} catch (Exception e) {							
						}
						message = Env.parseVariable(message, req, get_TrxName(), true);
						Env.setContext(Env.getCtx(), "#employee", "");
					}
							
					MHREmployee empSup = new MHREmployee(Env.getCtx(),recommender1_ID, null);	
					String tomail = getEmailAddress(empSup.getC_BPartner_ID(),empSup.getHR_Job_ID());//to.getEMail();

					if(tomail != null && req != null ) {
						//tomail="ayesha.siddika@sysnova.com";
						boolean isSendEmail=client.sendEMailWithHtml(tomail, subject, message, null,true);
					}	
					
					if(isMailToTA) {
						tomail = "kfgho.ta@kazifarms.com";
						boolean isSendEmail=client.sendEMailWithHtml(tomail, subject, message, null,true);
					}
				}			
			}			
		}
		
	
		private int getMailTemplate (String name, int client_ID)
		{
			int mailtext_id=0;
		
			String sql =   " Select R_MailText_ID "
					+ " from  R_MailText "
					+ " where 	AD_Client_ID="+client_ID
					+ " and lower(name) = '"+name.toLowerCase()+"'"
					+ " and isActive='Y' "
					;		

			try {
				PreparedStatement pstmt = DB.prepareStatement(sql,null);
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
		//====End by Shusmita
	//=============Added by ayesha

		private String getEmailAddress(int C_BPartner_ID , int HR_Job_ID) {
			
			String  email="";
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
						
			String sql = " Select Email "
					+ " from  HR_Employee "
					+ " where 	AD_Client_ID="+AD_Client_ID
					+ " and C_BPartner_ID = "+C_BPartner_ID
					+ " and isActive='Y' "
					;		
	
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql,null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					email=rs.getString(1);
				}
	
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
			 				
			return email;
			
			/*
			//int jobcant = 0;
			int jobgroup_no = 0;
			String jobg="";
		
			String query = "Select l.value "
						+ " from HR_Job job "
						+ " left join hr_list l on(l.hr_list_ID = job.hr_list_ID)"
						+ " where job.HR_Job_ID = "+HR_Job_ID;
			//jobcant = DB.getSQLValue(get_TrxName(), query);
			
			try {
				PreparedStatement pstmt = DB.prepareStatement(query,null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					jobg=rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, query, e);
			}
			jobgroup_no = Integer.valueOf(jobg).intValue();
			
			String sql = "";
			
			if(jobgroup_no == 11 || jobgroup_no == 12) { //if(jobcant == 11 || jobcant == 12) {  //if(jobcant >=11) {
				email = "hr@kazifarms.com";
			}else {
			
			
				sql = " Select Email "
					+ " from  HR_Employee "
					+ " where 	AD_Client_ID="+AD_Client_ID
					+ " and C_BPartner_ID = "+C_BPartner_ID
					+ " and isActive='Y' "
					;		

				try {
					PreparedStatement pstmt = DB.prepareStatement(sql,null);
					ResultSet rs = pstmt.executeQuery();
					if (rs.next()) {
						email=rs.getString(1);
					}
		
					rs.close();
					pstmt.close();
				} catch (SQLException e) {
					log.log(Level.SEVERE, sql, e);
				}
			}
				
			return email;
			*/
		}
		
		
	////////////////////////////
	private boolean getIsTopEmployee(int AD_User_ID) {
		boolean istopEmp = false;
	
		MUser user = new MUser(Env.getCtx(), AD_User_ID , null);
	
		String sql = "  select he.c_bpartner_id, he.name\n"
			+ "    from  hr_employee he \n"
			+ "	    join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
			+ "	    join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
			+ "    where length(hl.value)<=2  and he.c_bpartner_id =  "+user.getC_BPartner_ID()+" \n"
			+ "    and to_number(hl.value ,'999999999999') =  ( select max(to_number(hl.value ,'999999999999')) as desgInt\n"
			+ "			from hr_employee he \n"
			+ "				join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
			+ "				join hr_employee_function hef2 on(hef2.hr_employee_function_id = hef.hr_employee_function_id)\n"
			+ "				join hr_job hj on(hj.hr_job_id = he.hr_job_id)\n"
			+ "				join hr_list hl on(hl.hr_list_id = hj.hr_list_id)\n"
			+ "			where length(hl.value)<=2  and hef2.hr_employee_function_id = ( select hef.hr_employee_function_id\n"
			+ "					from  hr_employee he \n"
			+ "					join hr_employee_functionline hef on (hef.hr_employee_functionline_id = he.hr_employee_functionline_id)\n"
			+ "					where  he.c_bpartner_id = (select c_bpartner_id from ad_user cb where ad_user_id =  "+AD_User_ID+"  ) )\n"
			+ "				and to_number(hl.value ,'999999999999')> 0\n"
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
	
		if(!istopEmp) {
			if(orgName.toLowerCase().contains("top management")) {
				istopEmp = true;
			}					
		}
		
		return istopEmp;
	}
}
