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
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MBillChecking;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.compiere.model.MLeaveApplication;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;

import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MUser;

import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFActivity;
import org.compiere.wf.MWFNode;
import org.eevolution.model.MHREmployee;
import org.sysnova.webui.factory.ApprovalWorkflow;
import org.sysnova.webui.factory.HenHousingStd;
//import org.sysnova.webui.factory.HrComplianceWorkflow;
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
import org.adempiere.util.Callback;


public class WHRComplianceWorkflow extends HenHousingStd  implements IFormController, EventListener<Event>,ValueChangeListener {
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
	private static CLogger log = CLogger.getCLogger(WHRComplianceWorkflow.class);

	private ArrayList m_selectionList = new ArrayList();

	
	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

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
	
	private Label searchDocTypeLabel = new Label("Document Type");
	private Listbox searchDocTypeField = new Listbox();
	
	private Label rcvDateToLabel = new Label("Date To");
	private WDateEditor rcvDateToField = new WDateEditor();
	
	private Label searchDocNoLabel = new Label("Document No");
	private Textbox searchDocNoField = new Textbox();
	
	private Label searchAmtLabel = new Label("Amount");
	private WNumberEditor searchAmtField = new WNumberEditor();
	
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

	int m_C_BPartner_ID = 0;
	int jobcant_super=0;
	int jobcant_employee=0;
	private WSearchEditor bpartnerSearch = null;
	String desg="";
	String dept="";
	
	public WHRComplianceWorkflow() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			
			createSelectionPanel();
			createMainPanel();
			addReceiveLines();
			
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
		
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		MUser usr=new MUser(Env.getCtx(),AD_User_ID,null);
		MBPartner bpartner = new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),null);
		m_C_BPartner_ID= bpartner.getC_BPartner_ID();
		getEmpInfo(m_C_BPartner_ID);
		
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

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
		
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);
		
		String sqlcol="select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
		int columnID=DB.getSQLValue(null, sqlcol);
				
		int AD_Column_ID = columnID; ///1000255;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
	} // dynParameter
	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();
		
		grpHeaderPanel.setStyle("height:15%;width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		
		grpReceivePanel.setStyle("height:55%; width:100%;   top:16%;  background:#FDF5E6 ;overflow:auto");

		form.appendChild(grpReceivePanel);
		
		grpbillInfo.setStyle("height:34%; width:100%; top:59%; position:absolute; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);
		
		confirmPanel.setStyle("height:13px; width:15%;position:absolute; left:84%;top:94%; overflow:auto");
		form.appendChild(confirmPanel);

		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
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
		
		row1.appendCellChild(rcvDateToLabel,1);
		row1.appendCellChild(rcvDateToField.getComponent(),2);
		rcvDateToLabel.setStyle("font-weight:bold");
		rcvDateToField.addValueChangeListener(this);
		
		row1.appendCellChild(searchBPLabel,1);
		searchBPLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(searchDocNoLabel,2);
		row1.appendCellChild(searchDocNoField,2);
		searchDocNoField.addEventListener(Events.ON_CHANGE, this);
		searchDocNoField.addEventListener(Events.ON_OK, this);
		searchDocNoLabel.setStyle("font-weight:bold");
		searchDocNoField.setWidth("110px");
		
		row1.appendCellChild(searchAmtLabel,1);
		row1.appendCellChild(searchAmtField.getComponent(),2);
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
		
		productColRow.appendCellChild(docNoLabel,2);
		productColRow.appendCellChild(docNoField,3);
		docNoLabel.setStyle("font-weight:bold");
		docNoField.setStyle("font-weight:bold;color:blue");
		
		productColRow.appendCellChild(docTypeLabel,2);
		productColRow.appendCellChild(docTypeField,5);
		docTypeLabel.setStyle("font-weight:bold");

		detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("This will take you to document window.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:100px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(detailBtn,2);
		
		productColRow = productRows.newRow();

		productColRow.appendCellChild(lHistory,2);
		productColRow.appendCellChild(fHistory,10);
		lHistory.setStyle("font-weight:bold");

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

		for (int i = 0; i < answerKeyNamePair.length; i++){
			answerField.appendItem(answerKeyNamePair[i].getName(), answerKeyNamePair[i]);
		}
		answerField.addActionListener(this);
		answerField.setWidth("75px");

		productColRow.appendCellChild(msgLabel,1);
		msgLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(msgField,7);
		msgField.setStyle("width:500px;height:30px;overflow:auto");
		msgField.setMultiline(true);

		//productColRow.appendCellChild(bpartnerSearch.getComponent(),2);
		productColRow = productRows.newRow();
		Label empty= new Label();
		productColRow.appendCellChild(empty,1);
		productColRow.appendCellChild(empty,1);
		productColRow.appendCellChild(empty,1);
		productColRow.appendCellChild(empty,7);		

		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel
	
	private KeyNamePair[] getDocType(){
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
		
		String sql =  " SELECT 	count(AD_WF_Activity_ID) as total_activity"			
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " left join t_icgeneral ti on (tb.tablename = 'T_ICGeneral' and ti.t_icgeneral_id = a.record_id)\n"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+ " when tb.tablename = 'T_LeaveApplication' then lv.T_LeaveApplication_ID "
				+ " when tb.tablename = 'T_ICGeneral' then ti.t_icgeneral_id\n"
				+ " end) is not null"
				;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			pstmt.setInt (1, AD_User_ID);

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
				if (m_activity == null)
					return;
				AEnv.zoom(m_activity.getAD_Table_ID(), m_activity.getRecord_ID());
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
	
	private ArrayList getUserActivities(){
		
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
		
		 Timestamp rcvDateTo = (Timestamp)rcvDateToField.getValue();
		 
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
		
		String sql = "Select AD_WF_Activity_ID,docType_ID,documentno,preparedby_ID,activityCreatedDate \n"
				+ "     ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName\n"
				+ "	 ,(Select case when pu.C_BPartner_ID > 0 \n"
				+ "	               then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)\n"
				+ "				   else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID \n"
				+ "	  ) as preparedBy_name \n"
				+ "	 ,HR_Employee_ID , ad_user_id\n"
				+ "\n"
				+ "From (\n"
				+ "	SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate\n"
				+ "		   ,lv.C_DocType_ID   as docType_ID				\n"
				+ "		   ,lv.documentno  as documentno\n"
				+ "		   ,lv.createdby as preparedby_ID \n"
				+ "		   ,lv.HR_Employee_ID   as HR_Employee_ID , a.ad_user_id \n"
				+ "				  \n"
				+ "      FROM 	AD_WF_Activity a \n"
				+ "	  Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)\n"
				+ "	  Left Join t_icgeneral lv on (tb.tablename = 'T_ICGeneral' and lv.t_icgeneral_id = a.record_ID)\n"
				+ "	  WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID=1000000\n"
				+ "	  AND (a.AD_User_ID=?) \n"
				+ "	  AND  lv.t_icgeneral_id is not null\n"
				+ "	  ORDER BY a.Created ) main"
				+ " where 1=1 "+sqlCondition
				+ " order by "+sqlOrderBy ;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try{
			pstmt = DB.prepareStatement (sql, null);
			pstmt.setInt (1, AD_User_ID);
		
			rs = pstmt.executeQuery ();
			
			while (rs.next ()){
				Vector line = new Vector();
				line.add(rs.getInt(1)); //==AD_WF_Activity_ID
				line.add(rs.getInt(2)); //== docType_ID
				line.add(rs.getString(3)); //=== documentno
				line.add(rs.getInt(4)); //==== preparedby_ID
				line.add(rs.getTimestamp(5)); //===activityCreatedDate
				line.add(rs.getString(7)); //===preparedBy_name
				line.add(rs.getInt(8)); //=== HR_Employee_ID 11

				list.add (line);

				if (list.size() > MAX_ACTIVITIES_IN_LIST && MAX_ACTIVITIES_IN_LIST > 0){
					log.warning("More then 300 Activities - ignored");
					break;
				}
			}
		}
		catch (Exception e){
			log.log(Level.SEVERE, sql, e);
		}
		finally{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		
		return list;
	}	//	loadActivities

	Label ldocType = new Label("Document Type");
	Label ldocNo = new Label("Document No");
	Label lBP = new Label("Employee");
	Label lPreparedBy = new Label("Prepared By");
	Label lrcvDate = new Label("Leave Receive Date");
	Label lvdateFrom = new Label("Sending Date");

	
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
		
		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t,1);
				
		t = new Label("Serial No");
		t.setStyle("font-weight:bold;color:blue");
		rcvProductColRow.appendCellChild(t,1);
		
		lrcvDate.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		lrcvDate.addEventListener(Events.ON_CLICK, this);
		
		ldocType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		ldocType.addEventListener(Events.ON_CLICK, this);
		
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		ldocNo.addEventListener(Events.ON_CLICK, this);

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
		
		lvdateFrom.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lvdateFrom,2);
		
		//====================================

		lPreparedBy.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		lPreparedBy.addEventListener(Events.ON_CLICK, this);
		
		Label expectedDate= new Label ("Expected Date");
		expectedDate.setStyle("font-weight:bold;color:blue");

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Documents waiting for approval";
		
		m_activity_List.clear();
		m_activity_List=getUserActivities();
		for(int i=0; i<m_activity_List.size();i++){
			Vector line = (Vector) m_activity_List.get(i);						
			addDisplay(i+1, line);
		}
		
		//==============Clear Selected Part ==============
		m_AD_WF_Activity_ID = 0;
		m_activity= null;
		docTypeField.setValue("");
		docNoField.setValue("");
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


	public void addDisplay(int sl, Vector aline){
		
		rcvProductColRow = rcvProductRows.newRow();
		
		int activity_ID = (Integer) aline.get(0);	
		int doctype_ID = (Integer) aline.get(1);					
		String documentno = (String) aline.get(2);						
		int preparedBy_ID = (Integer) aline.get(3);									
		Timestamp activityCreatedDate = (Timestamp) aline.get(4);
		String preparedBy_name = aline.get(5)+"";
		int HR_Employee_ID = (Integer) aline.get(6);
		
		MWFActivity activity=new MWFActivity(Env.getCtx(),activity_ID,null);
		MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
		MDocType dt = null;
		MBPartner partner = null;
		MBPartner preparedBy = null;
		
		MUser puser = null;
		
		if( doctype_ID > 0)
			dt = new MDocType(Env.getCtx(),doctype_ID,null);
		if( preparedBy_ID > 0){
			puser = new MUser (Env.getCtx(), preparedBy_ID,null);
			if(puser.getC_BPartner_ID()>0)
				preparedBy = new MBPartner(Env.getCtx(), puser.getC_BPartner_ID(), null);
		}
		if(HR_Employee_ID>0) {
			 desg="";
			 dept="";
			 getEmployeeInfo(HR_Employee_ID);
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
		
		
		Label docTypelabel = new Label();
		docTypelabel.setValue("");
		//rcvProductColRow.appendCellChild(docTypelabel,2);
		
		Label docNolabel = new Label();
		docNolabel.setValue("");
		docNolabel.setValue(""+documentno);
		//rcvProductColRow.appendCellChild(docNolabel,2);
		
		Label bplabel = new Label();
		bplabel.setValue(preparedBy_name);
		rcvProductColRow.appendCellChild(bplabel,2);
		
		
		Label l = new Label();
		l.setValue(desg);
		rcvProductColRow.appendCellChild(l,2);
		
		l = new Label();
		l.setValue(dept);
		rcvProductColRow.appendCellChild(l,2);
		
		
		Label lv = new Label();
		lv.setValue(activityCreatedDate.toString());
		rcvProductColRow.appendCellChild(lv,2);
	
		
		Label amountlabel = new Label();
		
		
		//rcvProductColRow.appendCellChild(amountlabel,2);
		
		Label preparedlabel = new Label();
		preparedlabel.setValue("");
		//rcvProductColRow.appendCellChild(preparedlabel,1);
		
		Label expectedDatelabel = new Label();
		expectedDatelabel.setValue("");
		//rcvProductColRow.appendCellChild(expectedDatelabel,1);
		
		if( doctype_ID > 0) {
			docTypelabel.setValue(""+dt.getName());
			
		}
		
		if( preparedBy_ID > 0){
			String preparedByName=puser.getName();
			if(puser.getC_BPartner_ID()>0)
				preparedByName=preparedBy.getName();
			if(table.getTableName().equals("T_Bill_Checking")){
				MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
				preparedlabel.setValue(preparedByName+", "+blchk.getChecked_date());			
			}
			else{
				preparedlabel.setValue(preparedByName);			
			}
		}
		
		if(table.getTableName().equals("T_Bill_Checking")){
			MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
			expectedDatelabel.setValue(""+blchk.getE_Payment_date());			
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
			
			if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed from another window.");
				isEntered = false;
				return;
			}
			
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
			else if (answer_ID == 1){
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){  						
						if (getApprovalCount(m_activity.getRecord_ID()) == 1)
	        			{
    						if(forwardTo_ID <= 0){
    							FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To as you are the first approver."));
	    						isEntered = false;
    							return;
    						} 	        				
	        			}
					}
				} 
			}
			
			String fw_msg="";;
			String fw_name="";
			if(m_activity.getAD_Table_ID() > 0){
				MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
				if(table.getTableName().equals("T_Bill_Checking")){  

					MBillChecking blchk=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
					DecimalFormat df = new DecimalFormat("#,###");
					String net_payable="BDT " +df.format(blchk.getnet_payable().setScale(0,BigDecimal.ROUND_HALF_UP));
					if(forwardTo_ID  > 0){								
						MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,null);
						fw_name=fwusr.getName();
						if(fwusr.getC_BPartner_ID() > 0){
							MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
							fw_name=fw_bp.getName();
						}
					}
					if (answer_ID == 1){
						if(forwardTo_ID  > 0){
								
							fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for approval." ;
						}
						else{
							if(blchk.getBill_Payment_Type().equals("Invoice Financing"))
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be approved and send to Finance for payment process." ;
							else
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
										+" will be approved and send to Treasury for payment process." ;
						}
					}
					else{
						MUser fwusr=new MUser(Env.getCtx(),blchk.getChecked_By_ID(),null);
						fw_name=fwusr.getName();
						if(fwusr.getC_BPartner_ID() > 0){
							MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
							fw_name=fw_bp.getName();
						}
						fw_msg="This Bill ( Number : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
								+" will be send to <font color=red size=3><b> "+fw_name+" </b> </font> for checking again." ;
					}
				}
			}
			if(forwardTo_ID>0) {
				

				if(forwardTo_ID ==AD_User_ID) {
					FDialog.error(m_WindowNo, form, "Error",
							" Please select corect supervisor to forward.");
					isEntered = false;
					return;
				}
				
				
				if(jobcant_super<jobcant_employee) {
					String sms= "<font color=red size=3>Selected supervisor has low-level Designation. </font> \n";
					FDialog.error(m_WindowNo, form, "Error",
							sms+" Please select upper-level supervisor to forward.");
					isEntered = false;
					return;
					
				}
				
				
				boolean isApproved =false;
				MUser user = new MUser(Env.getCtx(), forwardTo_ID,null);
				MRole[] roles = getRoles(forwardTo_ID);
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
					isEntered = false;
					return;
				}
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
								writeLogBeforeSave(beforeSaveLogMsg);
								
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
								writeLogBeforeSave(beforeSaveLogMsg);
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
					String docNo = (String)line.get(2);
					int bp_ID = (Integer)line.get(3);

					m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					
					if(doctype_ID > 0){
						MDocType dt= new MDocType(Env.getCtx(),doctype_ID,null);
						docTypeField.setValue(dt.getName());
					}
					
		
					docNoField.setValue(docNo);
					
					String history = getApprovalHistory(m_AD_WF_Activity_ID);

					fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'>"+history+"</div>");

					msgField.setValue(null);
					
				}
				else{
					m_AD_WF_Activity_ID = 0;
					m_activity= null;
					docTypeField.setValue("");
					docNoField.setValue("");
					bpartnerSearch.setValue(null);
					forwardTo_ID=0;
					msgField.setValue(null);
					fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
					answer_ID =0 ;
					answerField.setValue(null);
				}
			}
			else{
				Checkbox cd= (Checkbox)m_selectionList.get(i);
				cd.setSelected(false);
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

		MWFActivity activity=new MWFActivity(Env.getCtx(),activity_ID,null);
		//SimpleDateFormat format = DisplayType.getDateFormat(DisplayType.DateTime);
		StringBuffer sb = new StringBuffer();
			
		String sql = " Select  sl || '. '||(case when sendTime is not null then sendTime else null end)"
				+ " ||', '||(case when bp.C_BPartner_ID is null then usr.name else bp.name end)"
				+ " ||' , '||main.status ||' ,' || ( case when  remarks is not null then remarks else ' ---' end)"
				+ " From ("
				+ " Select  record_id,sl,sendTime"
				+ " ,case when approver1 is not null and (newvalue is null or newvalue in ('Y','N') ) then approver1 else approver end as approver_ID"
				+ " ,case when wfstate='CA' then 'Rejected'"
				+ " when wfstate='OS' and newvalue is null then 'Waiting For Approval' "
				+ "  when wfstate='OS' and newvalue is not null and newvalue != 'N' then 'Approved' "
				+ "  when wfstate='CC' and newvalue is not null and newvalue != 'N' then 'Approved' "
				+ " end as status"
				+ " ,case when wfstate='CA' then approveTime"
				+ "  when wfstate='OS' and newvalue is null then null"
				+ " when wfstate='OS' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " when wfstate='CC' and newvalue is not null and newvalue != 'N' then approveTime"
				+ " end as approveTime,remarks"
				+ " From ("
				+ " Select  record_id,eva.ad_wf_eventAudit_id,ROW_NUMBER() over(partition by record_id order by record_id,eva.ad_wf_eventAudit_id ) sl,eva.created as sendTime,eva.updated as approveTime"
				+ " ,eva.AD_User_ID as Approver ,eva.wfstate,eva.newvalue"
				+ " ,(Select  a.AD_User_ID as Approver"
				+ " from     ad_wf_activity a"
				+ " Join AD_WF_Node wnn on (wnn.AD_WF_Node_ID = a.AD_WF_Node_ID)"
				+ " where a.updated = eva.updated and a.ad_table_ID="+activity.getAD_Table_ID()+" and wnn.action='C' and a.record_id="+activity.getRecord_ID()
				+ " ) as approver1 ,eva.textmsg as remarks"
				+ " from    ad_wf_eventAudit eva"
				+ " join ad_user usr on (usr.AD_User_ID = eva.AD_User_ID)"
				+ " join ad_table tb on (tb.ad_table_ID = eva.ad_table_ID)"
				+ " Join AD_WF_Node wn on (wn.AD_WF_Node_ID = eva.AD_WF_Node_ID)"
				+ " where  eva.ad_table_ID="+activity.getAD_Table_ID()+" and wn.action='C'  and record_id="+activity.getRecord_ID()
				+ " order by record_id,eva.ad_wf_eventAudit_id )pp"
				+ " )main"
				+ " join ad_user usr on (usr.AD_User_ID = main.Approver_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_ID)"
				+ " Where  record_id="+activity.getRecord_ID() ;
	
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				sb.append("<p>");
				sb.append(getHTMLpart("b", rs.getString(1)));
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
			
			if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
				FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed from another window.");
				isEntered = false;
				return;
			}
			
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
					FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
					isEntered = false;
					return;
    			}
			}
			else if (answer_ID == 1){
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){  						
						if (getApprovalCount(m_activity.getRecord_ID()) == 1)
	        			{
    						if(forwardTo_ID <= 0){
    							FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To as you are the first approver."));
	    						isEntered = false;
    							return;
    						} 	        				
	        			}
					}
				} 
			}
			
			String fw_msg="";;
			String fw_name="";
			if(m_activity.getAD_Table_ID() > 0){
				MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
				if(table.getTableName().equals("T_Bill_Checking")){  

					MBillChecking blchk=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
					DecimalFormat df = new DecimalFormat("#,###");
					String net_payable="BDT " +df.format(blchk.getnet_payable().setScale(0,BigDecimal.ROUND_HALF_UP));
					if(forwardTo_ID  > 0){								
						MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,null);
						fw_name=fwusr.getName();
						if(fwusr.getC_BPartner_ID() > 0){
							MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
							fw_name=fw_bp.getName();
						}
					}
					if (answer_ID == 1){
						if(forwardTo_ID  > 0){
								
							fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for approval." ;
						}
						else{
							if(blchk.getBill_Payment_Type().equals("Invoice Financing"))
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be approved and send to Finance for payment process." ;
							else
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
										+" will be approved and send to Treasury for payment process." ;
						}
					}
					else{
						MUser fwusr=new MUser(Env.getCtx(),blchk.getChecked_By_ID(),null);
						fw_name=fwusr.getName();
						if(fwusr.getC_BPartner_ID() > 0){
							MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
							fw_name=fw_bp.getName();
						}
						fw_msg="This Bill ( Number : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
								+" will be send to <font color=red size=3><b> "+fw_name+" </b> </font> for checking again." ;
					}
				}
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
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WApprovalWorkflow"), true);
			//System.out.println("WApprovalWorkflow.java=====trx.getTrxName()::"+trx.getTrxName());
			//System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				MWFActivity mactivity = new MWFActivity(Env.getCtx(),m_AD_WF_Activity_ID,get_TrxName());
				MWFNode node = mactivity.getNode();
				
				SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
			    Date date = new Date();  
				logMsg=" Document No : "+docNo+" ; Approved : "+answer_ID+" ; Time : "+formatter.format(date)+" User : "+AD_User_ID;
				
				if(answer_ID == 1 && forwardTo_ID > 0){
					boolean isSave=mactivity.forwardTo(forwardTo_ID, textMsg);
					if(isSave == true){
						if(forwardTo_ID != mactivity.getAD_User_ID()) {
							iscommit = false;
							info=info+" Can not forward for next approval.Document No : "+docNo;	

							logMsg=logMsg+" ;Can not forward.";
						}
						else {
							if(mactivity.getAD_Table_ID() > 0){
								MTable table=new MTable (Env.getCtx(),mactivity.getAD_Table_ID(),get_TrxName());
								//if(table.getTableName().equals("T_Bill_Checking")){  
					    		//	MBillChecking blchk=new MBillChecking(Env.getCtx(),mactivity.getRecord_ID(),trx.getTrxName());
					    			MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,get_TrxName());
									String fw_name=fwusr.getName();
									if(fwusr.getC_BPartner_ID() > 0){
										MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),get_TrxName());
										fw_name=fw_bp.getName();
									}
									
									info=info+" Forwarded to "+fw_name+" for next approval. ERP Document No : "+docNo;
								//}
							}
						}
					}
					else{
						iscommit = false;
						info="Error. Can not forward for next approval.Document No : "+docNo;

						logMsg=logMsg+" ; Can not forward; forwardTo() return false.";
					}
				}
//				User Choice - Answer
				else if (MWFNode.ACTION_UserChoice.equals(node.getAction()))
				{
					if (m_column == null)
						m_column = node.getColumn();
					//	Do we have an answer?
					int dt = m_column.getAD_Reference_ID();
					
					String value = "N";
					if(answer_ID == 1) value = "Y";
					if(answer_ID == 2) value = "N";
					
					boolean isSave=mactivity.setUserChoice(AD_User_ID, value, dt, textMsg); 

					if(isSave == true){
						if(mactivity.getAD_Table_ID() > 0){
							MTable table=new MTable (Env.getCtx(),mactivity.getAD_Table_ID(),get_TrxName());
							if(table.getTableName().equals("T_Bill_Checking")){  
				    			MBillChecking blchk=new MBillChecking(Env.getCtx(),mactivity.getRecord_ID(),get_TrxName());
				    			if("Y".equals(value)){
					    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
					    				iscommit=false;
					    				info=info+" <br> Document could not be completed. Please try again. Bill ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
					    				//=========For Log

										logMsg=logMsg+" ; Document could not be completed.";
					    			}
					    			else{
					    				if(blchk.getBill_Payment_Type().equals("Invoice Financing"))
					    					info=info+" Document completed and sent to Finance. Bill ERP Document No : "+blchk.getDocumentNo();
					    				else
					    					info=info+" Document completed and sent to Treasury. Bill ERP Document No : "+blchk.getDocumentNo();

					    			}
				    			}
				    			else{
				    				MUser fwusr=new MUser(Env.getCtx(),blchk.getChecked_By_ID(),get_TrxName());
									String fw_name=fwusr.getName();
									if(fwusr.getC_BPartner_ID() > 0){
										MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),get_TrxName());
										fw_name=fw_bp.getName();
									}
									info=info+" <br> Bill Document is rejected and send to "+fw_name+" for checking again.";
				    			}
							}
							else if(table.getTableName().equals("T_LeaveApplication")){  
				    			MLeaveApplication blchk=new MLeaveApplication(Env.getCtx(),mactivity.getRecord_ID(),get_TrxName());
				    			if("Y".equals(value)){
					    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
					    				iscommit=false;
					    				info=info+" <br> Document could not be completed. Please try again. ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
					    				logMsg=logMsg+" ; Document could not be completed.";
					    			}else{
										info=info+" Approved . Document No : "+docNo;
									}
				    			}
							}
							else{
								info=info+" Approved . Document No : "+docNo;
							}
						}
					}
					else{
						iscommit = false;
						info="Error. Can not approve.Document No : "+docNo;
						
						//=========For Log
 
						logMsg=logMsg+" ;  Can not approve.";
					}					
				}
				else{
					info="Error. Can not approve .Check the workflow node. Document No : "+docNo;
					iscommit = false;
					//=========For Log

					logMsg=logMsg+" ;  Can not approve.Check the workflow node";
				}
				//	User Action
				/*else
				{
					mactivity.setUserConfirmation(forwardTo_ID, textMsg);
				}*/
				
				if (iscommit==true) {

					logMsg=logMsg+" ;  Done";
					trx.commit();
					SimpleDateFormat formatter1 = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");  
				    Date date1 = new Date();  
					String beforeSaveLogMsg=" Document No : "+docNoField.getValue()+" ; Save : Completed ; Approved : "+answer_ID+" ; Time : "+formatter1.format(date1);
					writeLogBeforeSave(beforeSaveLogMsg);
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
		//forwardField.setValue(null);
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
	//	desigField2.setValue(null);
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
	/*
	 if(((String)name).equals("HR_Employee_ID"))
		{
			if(value != null)
			{
				int HR_Employee_ID = (Integer) value;
				MHREmployee  emp =new MHREmployee(Env.getCtx(), HR_Employee_ID, null);
				
				//===========getuserofPersonalrole
				
				//===================
				if(emp.getC_BPartner_ID()>0) {
					int C_Bpartner_ID =emp.getC_BPartner_ID();
					forwardTo_ID = getPersonalUserID(C_Bpartner_ID);
					//MBPartner partner = new MBPartner (Env.getCtx(),C_Bpartner_ID,null );
					String desg= getdesignation(C_Bpartner_ID);
				//	desigField2.setValue(desg);
					
				}
				
			
			}else {
			//	desigField2.setValue(null);
				forwardTo_ID=0;
			}					
		}	*/	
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
				"				from 	hr_employee emp  \r\n" + 
				"				 join hr_job as job on (emp.hr_job_id = job.hr_job_id) \r\n" + 
				"				 join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) 				 \r\n" + 
				"				 where emp.ad_client_id =  " + AD_Client_ID+
				"				 and emp.C_BPartner_ID= "+C_BPartner_ID; 
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				desg = rs.getString(1)+"-"+rs.getString(2);
				jobcant_super =rs.getInt(3);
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

			String sql = ""
					+ "Select Distinct job.jobcant "
					+ " from 	hr_employee emp  "
					+ " join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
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
					
					jobcant_employee= rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		private int getPersonalUserID(int C_Bpartner_ID) {
			
			int  User_ID =0;
			String sql ="select usr.AD_User_ID from AD_User usr " + 
					"		join AD_User_Roles rusr on(usr.AD_User_ID = rusr.AD_User_ID) " + 
					"		join AD_Role role on(role.AD_Role_ID = rusr.AD_Role_ID) " + 
					"		where usr.C_Bpartner_ID = " + C_Bpartner_ID+
					"		and role.name like 'Payroll Personal Information%' ";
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
}
