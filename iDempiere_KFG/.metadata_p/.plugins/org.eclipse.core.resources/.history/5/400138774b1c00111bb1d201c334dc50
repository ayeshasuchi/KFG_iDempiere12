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

import org.adempiere.util.Callback;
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
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFActivity;
import org.compiere.wf.MWFNode;
import org.sysnova.webui.factory.AuthorizationChangeWorkflow;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Html;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WAuthorizationChangeWorkflow extends AuthorizationChangeWorkflow  implements IFormController, EventListener,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WAuthorizationChangeWorkflow.class);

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
	String trxName = "WAuthorizationChangeWorkflow"; 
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
	private WSearchEditor searchBPField = null;
	
	private Label searchUserLabel = new Label("User");
	private WSearchEditor searchUserField = null;
	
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
	private Label docTypeLabel = new Label("Document Type");
	private Label docTypeField= new Label();

	private Label docNoLabel = new Label("Document No");
	private Label docNoField= new Label();
	
	private Label lHistory = new Label("Approval History");
	private Html fHistory = new Html();

	private Label answerLabel = new Label("Approve");
	private Listbox answerField= new Listbox();
	
	private Label authorizationLabel = new Label("Authorization Type");
	private Listbox authorizationField= new Listbox();

	private Label msgLabel = new Label("Message");
	private Textbox msgField = new Textbox();
	
	private Label amountLabel = new Label("Amount");
	private Label amountField = new Label();
	
	private Label forwardLabel = new Label("Forward To");
	private Listbox forwardField= new Listbox();	
	
	private Label totalDocLabel = new Label("Total Document ");
	private Label totalDocField = new Label();
	
	private Label billPayTypeLabel = new Label("Bill Payment Type");
	Listbox billPayTypeField  = new Listbox();
	int bill_paymentType_ID = 0;
	
	private Label billTypeLabel = new Label("Bill Type");
	Listbox billTypeField  = new Listbox();
	int bill_Type_ID = 0;

	Button detailBtn=null;
	
	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 
	
	int search_DocType_ID = 0;
	int search_BPartner_ID = 0;
	int search_User_ID = 0;
	BigDecimal searchAmt=null;
	int searchBy_ID=0;
	String searchDocumentno = null;
	String orderBy = null;
	int answer_ID=0;
	int authorizationType_ID=1;
	private	MColumn 			m_column = null;
	
	int doctype_asc=0;
	int rcvDate_asc=0;
	int docNo_asc=0;
	int bp_asc=0;
	int amt_asc=0;
	int prepared_asc=0;
	int billType_asc=0;
	int billPayType_asc=0;

	int AD_User_ID=0;
	int forwardTo_ID=0;


	int orgID = 0;
	int C_Invoice_ID = 0;
	Boolean isComplete=false;
	
	private ArrayList	m_activity_List = new ArrayList();
	int m_AD_WF_Activity_ID=0;
	MWFActivity m_activity = null;
	
	public WAuthorizationChangeWorkflow() {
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

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		searchBPField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		searchBPField.addValueChangeListener(this);
		
		
		
		MLookup lookupUser = MLookupFactory.get(Env.getCtx(), m_WindowNo,0, 212, DisplayType.Search);
		searchUserField = new WSearchEditor("AD_User_ID", true, false, true, lookupUser);
		searchUserField.addValueChangeListener(this);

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

	} // dynParameter
	

	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		
		form.getChildren().clear();
		m_selectionList.clear();
		m_buttonGroups.clear();
		
		grpHeaderPanel.setStyle("height:19%;width:98%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		//grpIssuePanel.setStyle("height:6%; width:98%; position:absolute; top:20%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		//this.appendChild(grpIssuePanel); 
		
		grpReceivePanel.setStyle("height:45%; width:98%;  background:#FDF5E6 ;overflow:auto"); // top:20%; position:absolute; 
		form.appendChild(grpReceivePanel);
		
		grpbillInfo.setStyle("height:27%; width:98%;background:#FAF0E6; overflow:auto"); //top:67%;  position:absolute; 
		form.appendChild(grpbillInfo);
		
		confirmPanel.setStyle("height:15px; width:20%;position:absolute; left:78%;top:93.5%; overflow:auto");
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
		
		
		row1.appendCellChild(authorizationLabel,3);
		authorizationLabel.setStyle("font-weight:bold");
		
		authorizationField.removeAllItems();
		row1.appendCellChild(authorizationField,4);
		authorizationField.setRows(1);
		authorizationField.setMold("select");
		ArrayList<KeyNamePair> alist_1 = new ArrayList<KeyNamePair>();
		alist_1.add (new KeyNamePair(-1, "-Select-"));
		alist_1.add(new KeyNamePair(1, "Approver Change"));
		alist_1.add(new KeyNamePair(2, "Checker Change"));
        KeyNamePair[] retValue_1 = new KeyNamePair[alist_1.size()];
        alist_1.toArray(retValue_1);
		KeyNamePair[] answerKeyNamePair_1 = retValue_1;

		for (int i = 0; i < answerKeyNamePair_1.length; i++)
		{
			authorizationField.appendItem(answerKeyNamePair_1[i].getName(), answerKeyNamePair_1[i]);
		}
		authorizationField.addActionListener(this);
		authorizationField.setWidth("98%");
		authorizationField.setSelectedIndex(1);
		
		
		row1.appendCellChild(searchUserLabel,1);
		searchUserLabel.setStyle("font-weight:bold");
		row1.appendCellChild(searchUserField.getComponent(),7);
		
		row1.appendCellChild(rcvDateFromLabel,2);
		row1.appendCellChild(rcvDateFromField.getComponent(),4);
		rcvDateFromLabel.setStyle("font-weight:bold");
		rcvDateFromField.addValueChangeListener(this);
		
		row1.appendCellChild(rcvDateToLabel,2);
		row1.appendCellChild(rcvDateToField.getComponent(),4);
		rcvDateToLabel.setStyle("font-weight:bold");
		rcvDateToField.addValueChangeListener(this);
		
		row1 = rows.newRow();

		row1.appendCellChild(searchBPLabel,1);
		searchBPLabel.setStyle("font-weight:bold");
		row1.appendCellChild(searchBPField.getComponent(),4);
		
		row1.appendCellChild(searchAmtLabel,2);
		row1.appendCellChild(searchAmtField.getComponent(),3);
		searchAmtField.addValueChangeListener(this);
		searchAmtLabel.setStyle("font-weight:bold");
		
		//row1.appendCellChild(totalDocLabel,3);
		//row1.appendCellChild(totalDocField,1);
		totalDocField.setValue(""+getUserActivitiesCount());
		totalDocLabel.setStyle("font-weight:bold");
		totalDocField.setStyle("font-weight:bold;color:blue;font-size:12px");
		
	
		row1.appendCellChild(searchDocNoLabel,3);
		row1.appendCellChild(searchDocNoField,3);
		searchDocNoField.addEventListener(Events.ON_CHANGE, this);
		searchDocNoField.addEventListener(Events.ON_OK, this);
		searchDocNoLabel.setStyle("font-weight:bold");
		searchDocNoField.setWidth("98%");
		
	//	row1 = rows.newRow();
		//row1.appendChild(searchDocTypeLabel);
		searchDocTypeLabel.setStyle("font-weight:bold");

		//row1.appendChild(searchDocTypeField);
		searchDocTypeField.setRows(1);
		searchDocTypeField.setMold("select");
		
		KeyNamePair[] searchByFieldKeyNamePair = getDocType() ;

		for (int i = 0; i < searchByFieldKeyNamePair.length; i++)
		{
			searchDocTypeField.appendItem(searchByFieldKeyNamePair[i].getName(), searchByFieldKeyNamePair[i]);
		}
		searchDocTypeField.addActionListener(this);
		
		row1.appendCellChild(billTypeLabel,2);
		billTypeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(billTypeField,3);
		
		billTypeField.setRows(1);
		billTypeField.setMold("select");
		billTypeField.setStyle("width:98%");
		KeyNamePair[] billTypeFieldPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Advance Payment Without PO"));
		list1.add(new KeyNamePair(2, "Advance Payment With PO"));
		list1.add(new KeyNamePair(3, "MPF Payment")); 
		list1.add(new KeyNamePair(4, "Supplier Payment Without PO")); 
		list1.add(new KeyNamePair(5, "Supplier Payment With PO")); 
		
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        billTypeFieldPair=retValue1;

		for (int i = 0; i < billTypeFieldPair.length; i++)
		{
			billTypeField.appendItem(billTypeFieldPair[i].getName(), billTypeFieldPair[i]);
		}
		billTypeField.addActionListener(this);
		
		
		row1.appendCellChild(billPayTypeLabel,3);
		billPayTypeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(billPayTypeField,3);
		
		billPayTypeField.setRows(1);
		billPayTypeField.setMold("select");
		billPayTypeField.setStyle("width:98%");
		KeyNamePair[] cashSelectionFieldPair = null ;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add (new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Cash"));
		list11.add(new KeyNamePair(2, "Bank/Cheque"));
		list11.add(new KeyNamePair(3, "Invoice Financing")); 
		list11.add(new KeyNamePair(7, "Invoice Financing WHT-Bank")); 
		list11.add(new KeyNamePair(4, "RTGS Supplier")); 
		list11.add(new KeyNamePair(6, "RTGS Custom Duty")); 
		list11.add(new KeyNamePair(5, "BEFTN")); 

		
        KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
        list11.toArray(retValue11);
        cashSelectionFieldPair=retValue11;

		for (int i = 0; i < cashSelectionFieldPair.length; i++)
		{
			billPayTypeField.appendItem(cashSelectionFieldPair[i].getName(), cashSelectionFieldPair[i]);
		}
		billPayTypeField.addActionListener(this);
		
		
		grpHeaderPanel.appendChild(caption);
		
		
		
		Caption title = new Caption("Approval Document");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);
		
		productColRow = productRows.newRow();
		productColRow.setStyle("background:#F5F5F5");
		productColRow.setSpans("1,1,1,2,1");
		
		productColRow.appendCellChild(docNoLabel,1);
		productColRow.appendCellChild(docNoField,1);
		docNoLabel.setStyle("font-weight:bold");
		docNoField.setStyle("font-weight:bold;color:blue");
		
		productColRow.appendCellChild(docTypeLabel,1);
		productColRow.appendCellChild(docTypeField,1);
		docTypeLabel.setStyle("font-weight:bold");

		detailBtn = new Button("Detail");
		detailBtn.setTooltiptext("This will take you to document window.");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:100px;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(detailBtn,1);
		
		productColRow = productRows.newRow();
		productColRow.setSpans("1,5");

		productColRow.appendCellChild(lHistory,1);
		productColRow.appendCellChild(fHistory,1);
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
		//alist.add(new KeyNamePair(2, "No"));
        KeyNamePair[] retValue = new KeyNamePair[alist.size()];
        alist.toArray(retValue);
		KeyNamePair[] answerKeyNamePair = retValue;

		for (int i = 0; i < answerKeyNamePair.length; i++)
		{
			answerField.appendItem(answerKeyNamePair[i].getName(), answerKeyNamePair[i]);
		}
		answerField.addActionListener(this);
		answerField.setWidth("75px");
		answerField.setSelectedIndex(1);

		//productColRow = productRows.newRow();
		productColRow.appendCellChild(msgLabel,1);
		msgLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(msgField,1);
		msgField.setWidth("400px");
		//msgField.setMultiline(true);
		
		//productColRow = productRows.newRow();
		productColRow.appendCellChild(forwardLabel,1);
		forwardLabel.setStyle("font-weight:bold");

		productColRow.appendCellChild(forwardField,1);
		forwardField.setRows(1);
		forwardField.setMold("select");
		forwardField.setWidth("150px");
		forwardField.addActionListener(this);
		
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel
	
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
		
		String sql =  " SELECT 	count(AD_WF_Activity_ID) as total_activity"			
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
				+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
				+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
				+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID end) is not null"
				;
		
		//MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		//sql = role.addAccessSQL(sql, "a", true, false);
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
		else if (source == billTypeField){
			bill_Type_ID=0;
			ListItem listitemproduct = billTypeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				bill_Type_ID=Integer.valueOf( productFieldvalue+"").intValue();			
			}
			
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			searchDocumentno = searchDocNoField.getValue();
			addReceiveLines();	
		}
		else if (source == billPayTypeField){
			bill_paymentType_ID=0;
			ListItem listitemproduct = billPayTypeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				bill_paymentType_ID=Integer.valueOf( productFieldvalue+"").intValue();			
			}
			
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			searchDocumentno = searchDocNoField.getValue();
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
			billType_asc=0;
			billPayType_asc=0;
			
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
			billType_asc=0;
			billPayType_asc=0;
			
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
			billType_asc=0;
			billPayType_asc=0;
			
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
			billType_asc=0;
			billPayType_asc=0;
			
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
			billType_asc=0;
			billPayType_asc=0;
			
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
			billType_asc=0;
			billPayType_asc=0;
			
			orderBy = "lrcvDate";
			addReceiveLines();	
			
			if (rcvDate_asc == 0) 
				rcvDate_asc = 1;
			else
				rcvDate_asc = 0;
		}
		else if(source == lbillType){ 
			doctype_asc = 0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			billPayType_asc=0;
			
			orderBy = "lbillType";
			addReceiveLines();	
			
			if (billType_asc == 0) 
				billType_asc = 1;
			else
				billType_asc = 0;
		}
		else if(source == lbillPayType){ 
			doctype_asc = 0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;
			billType_asc=0;
			
			orderBy = "billPayType";
			addReceiveLines();	
			
			if (billPayType_asc == 0) 
				billPayType_asc = 1;
			else
				billPayType_asc = 0;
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
		else if(source == authorizationField)
		{
			authorizationType_ID = 0;
			ListItem listitemproduct = authorizationField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				authorizationType_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			addReceiveLines();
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
		AD_User_ID = search_User_ID; /*added by Priyanka*/
		String sql = "";
		ArrayList list = new ArrayList();
		
		int MAX_ACTIVITIES_IN_LIST = MSysConfig.getIntValue("MAX_ACTIVITIES_IN_LIST", 300, Env.getAD_Client_ID(Env.getCtx())); 
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		
		String sqlOrderBy="";
		String sqlCondition="";
		
		//=====where clause==
		Timestamp rcvDateFrom = (Timestamp)rcvDateFromField.getValue();
		Timestamp rcvDateTo = (Timestamp)rcvDateToField.getValue();
		
		if(search_BPartner_ID > 0){
			sqlCondition=sqlCondition+" and  C_BPartner_ID = "+search_BPartner_ID;
		}
		
		if(searchDocumentno != null && !searchDocumentno.equals("") ){
				sqlCondition=sqlCondition+" and  documentno = '"+searchDocumentno+"'";
		}
		
		//====end
		
		//===========Added on 2022-08-02 by Shusmita
		
		if( bill_paymentType_ID > 0) {
			String payment_type = "";
			if(bill_paymentType_ID == 1) payment_type="Cash";
			if(bill_paymentType_ID == 2) payment_type="Bank/Cheque";
			if(bill_paymentType_ID == 3) payment_type="Invoice Financing";
			if(bill_paymentType_ID == 4) payment_type="RTGS Supplier"; 
			if(bill_paymentType_ID == 5) payment_type="BEFTN"; 
			if(bill_paymentType_ID == 6) payment_type="RTGS Custom Duty"; 
			if(bill_paymentType_ID == 7) payment_type="Invoice Financing WHT-Bank"; 
			
			sqlCondition=sqlCondition+" and  bill_payment_type = '"+payment_type+"'";

		}
		
		if( bill_Type_ID > 0) {
			String bill_type = "";
			if(bill_Type_ID == 1) bill_type="Advance Payment Without PO";
			if(bill_Type_ID == 2) bill_type="Advance Payment With PO";
			if(bill_Type_ID == 3) bill_type="MPF Payment";
			if(bill_Type_ID == 4) bill_type="Supplier Payment Without PO"; 
			if(bill_Type_ID == 5) bill_type="Supplier Payment With PO"; 
			
			sqlCondition=sqlCondition+" and  billtype = '"+bill_type+"'";

		}
		
		
		//===========End
		
		//=============Order by =====
		sqlOrderBy=" activityCreatedDate ";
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
		else if(orderBy != null && orderBy.equals("lbillType")){ 
			sqlOrderBy = " billtype asc ";
			if (billType_asc == 1) 	sqlOrderBy = " billtype desc";
		}
		else if(orderBy != null && orderBy.equals("lbillPayType")){ 
			sqlOrderBy = " bill_payment_type asc ";
			if (billPayType_asc == 1) 	sqlOrderBy = " bill_payment_type desc";
		}
		
		//=======

		
		
		if(authorizationType_ID == 1)
		{
			
			if(searchAmt != null ){
				sqlCondition=sqlCondition+" and  amount = "+searchAmt;			
			}

			if(rcvDateFrom != null){
				Timestamp prevDay = new Timestamp(rcvDateFrom.getTime() - (1000 * 60 * 60 * 24));
				sqlCondition=sqlCondition+" and  activityCreatedDate > '"+prevDay+"'";
			}
			if(rcvDateTo != null){
				Timestamp nextDay = new Timestamp(rcvDateTo.getTime() + (1000 * 60 * 60 * 24));
				sqlCondition=sqlCondition+" and  activityCreatedDate < '"+nextDay+"'";
			}
			if(search_DocType_ID > 0 ){
				sqlCondition=sqlCondition+" and  docType_ID = "+search_DocType_ID+"";
			}
			
			
			sql  =    "Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
					+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
					+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
					+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
					+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name "
					+ " ,billtype,bill_payment_type "
					+ " From ("
					+ " SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate"
					+ " ,(case 	when tb.tablename = 'C_Order' then ordr.C_DocType_ID when tb.tablename = 'M_Requisition' then rq.C_DocType_ID "
					+ " when tb.tablename = 'T_Bill_Checking' then bl.C_DocType_ID end) as docType_ID"
					+ " ,(case 	when tb.tablename = 'C_Order' then ordr.documentno when tb.tablename = 'M_Requisition' then rq.documentno "
					+ " when tb.tablename = 'T_Bill_Checking' then bl.documentno end) as documentno"
					+ " ,(case 	when tb.tablename = 'C_Order' then ordr.C_BPartner_ID  "
					+ " when tb.tablename = 'M_Requisition' then (Select C_BPartner_ID from ad_user usr where usr.ad_user_ID=rq.AD_User_ID)"
					+ " when tb.tablename = 'T_Bill_Checking' then bl.C_BPartner_ID end) as C_BPartner_ID"
					+ " ,(case 	when tb.tablename = 'C_Order' then ordr.grandtotal when tb.tablename = 'M_Requisition' then rq.totallines"
					+ " when tb.tablename = 'T_Bill_Checking' then bl.net_payable end) as amount"
					+ " ,(case 	when tb.tablename = 'C_Order' then ordr.createdby  when tb.tablename = 'M_Requisition' then rq.createdby"
					+ " when tb.tablename = 'T_Bill_Checking' then bl.checked_by_ID end) as preparedby_ID"
					+ " ,(case when tb.tablename = 'T_Bill_Checking' then bl.billtype else '' end) as billtype \n" 
					+ "	,(case when tb.tablename = 'T_Bill_Checking' then bl.bill_payment_type else '' end) as bill_payment_type \n "
					+ " FROM 	AD_WF_Activity a "
					+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
					+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
					+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
					+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
					+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
					+ " AND (a.AD_User_ID=?) "
					+ " AND (case when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
					+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID end) is not null"
					+ " ORDER BY a.Created ) main"
					+ " where 1=1 "+sqlCondition
					+ " order by "+sqlOrderBy ;
		
		}
		else if (authorizationType_ID == 2)
		{
			
			
			if(searchAmt != null ){
				sqlCondition=sqlCondition+" and  net_payable = "+searchAmt;			
			}

			if(rcvDateFrom != null){
				Timestamp prevDay = new Timestamp(rcvDateFrom.getTime() - (1000 * 60 * 60 * 24));
				sqlCondition=sqlCondition+" and  assigndate > '"+prevDay+"'";
			}
			if(rcvDateTo != null){
				Timestamp nextDay = new Timestamp(rcvDateTo.getTime() + (1000 * 60 * 60 * 24));
				sqlCondition=sqlCondition+" and  assigndate < '"+nextDay+"'";
			}
			
			if(sqlCondition != "")
				sqlCondition = "and " + sqlCondition ;
			
			sql  =    " Select T_Bill_Checking_ID,b.C_DocType_ID,b.documentno,C_BPartner_ID,b.submitted_by_id  ,net_payable as amount,assigndate activityCreatedDate "
					+ " ,(Select name from C_DocType where C_DocType_ID=b.C_DocType_ID) as docTypeName "
					+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=b.C_BPartner_ID) as bpname "
					+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID) else pu.name end "
					+ " from"
					+ " ad_user pu where pu.AD_User_ID=b.submitted_by_id ) as preparedBy_name "
					+ " ,billtype,bill_payment_type "
					+ " from T_Bill_Checking b "
					+ " where b.docstatus in ('NA','DR') and reSubmit='N' "
					+ " AND (b.Checked_By_ID=?) "+sqlCondition
					+ " order by "+sqlOrderBy 
					+ " " ;
			
		}
		
		
		
		//int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		//MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		//sql = role.addAccessSQL(sql, "a", true, false);
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int sl=0;
		try
		{
			pstmt = DB.prepareStatement (sql, null);
			pstmt.setInt (1, AD_User_ID);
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
				
				line.add(rs.getString(11)); //===billtype
				line.add(rs.getString(12)); //===bill Payment type



				//list.add (rs.getInt(1));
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
	Label lBP = new Label("Business Partner");
	Label lAmt = new Label("Amount (BDT) ");
	Label lPreparedBy = new Label("Prepared By");
	Label lrcvDate = new Label("Receive Date");
	Label lbillType = new Label("Bill Type");
	Label lbillPayType = new Label("Bill Payment Type");
	private Checkbox allSelectField = new Checkbox();

	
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
		//rcvProductColRow.appendCellChild(t,1);
		
		rcvProductColRow.appendCellChild(allSelectField,1);
		allSelectField.setSelected(false);
		allSelectField.setEnabled(true);
		allSelectField.addActionListener(this);
		allSelectField.setText("All Select");
		allSelectField.setStyle("font-weight:bold;color:blue");
		
		t = new Label("SL");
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
		rcvProductColRow.appendCellChild(lBP,4);
		lBP.addEventListener(Events.ON_CLICK, this);

		//t = new Label("Amount");
		lAmt.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lAmt,2);
		lAmt.addEventListener(Events.ON_CLICK, this);

		//t = new Label("Prepared By");
		lPreparedBy.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lPreparedBy,3);
		lPreparedBy.addEventListener(Events.ON_CLICK, this);
		
		lbillType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lbillType,3);
		lbillType.addEventListener(Events.ON_CLICK, this);
		
		lbillPayType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lbillPayType,3);
		lbillPayType.addEventListener(Events.ON_CLICK, this);

		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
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
		forwardField.setValue(null);
		forwardTo_ID=0;
		msgField.setValue(null);
		fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID =0 ;
		answerField.setValue(null);
		//authorizationType_ID = 1;
		
		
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
		String billType = (String) aline.get(7);					
		String billPayType = (String) aline.get(8);					

		//Vector line =new Vector();
		
		
		MWFActivity activity= null;
		MTable table= null;
				
		
		if(authorizationType_ID == 1)
		{
			activity= new MWFActivity(Env.getCtx(),activity_ID,null);
			table= new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
		}
		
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
		rcvDatelabel.setValue(""+rcvDate);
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
		rcvProductColRow.appendCellChild(bplabel,4);
		Label amountlabel = new Label();
		if(payAmt!=null) {
			DecimalFormat df = new DecimalFormat("#,###");
			String net_payable=df.format(payAmt.setScale(0,BigDecimal.ROUND_HALF_UP));
			amountlabel.setValue(""+net_payable);
		}
		else {
			amountlabel.setValue("");
		}
		
		
		rcvProductColRow.appendCellChild(amountlabel,2);
		
		Label preparedlabel = new Label();
		preparedlabel.setValue("");
		rcvProductColRow.appendCellChild(preparedlabel,3);
		
		if( doctype_ID > 0)
			docTypelabel.setValue(""+dt.getName());
		if( bp_ID > 0)
			bplabel.setValue(""+partner.getName());
		
		
		if( preparedBy_ID > 0){
			String preparedByName=puser.getName();
			if(puser.getC_BPartner_ID()>0)
				preparedByName=preparedBy.getName();
			if(authorizationType_ID == 1)
			{
				if(table.getTableName().equals("T_Bill_Checking")){
					MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
					preparedlabel.setValue(preparedByName+", "+blchk.getChecked_date());			
				}
				else{
					preparedlabel.setValue(preparedByName);			
				}
			}
			else if(authorizationType_ID == 2)
			{
				MBillChecking blchk = new MBillChecking (Env.getCtx(),activity_ID,null);
				preparedlabel.setValue(preparedByName+", "+blchk.getChecked_date());	
			}
		}
	
		Label billTypelabel = new Label();
		billTypelabel.setValue(""+billType);
		rcvProductColRow.appendCellChild(billTypelabel,3);
		
		Label billPayTypelabel = new Label();
		billPayTypelabel.setValue(""+billPayType);
		rcvProductColRow.appendCellChild(billPayTypelabel,3);
		
	} // addDisplay
	
	
	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void move_isCheck() {

		try 
		{
			if (answer_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Select Approve Yes/No"));
				isEntered = false;
				return;
			}
			if(forwardTo_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To ."));
				isEntered = false;
				return;
			} 
			
			String textMsg = msgField.getValue();
			if(authorizationType_ID == 1) {
				if(textMsg == null || textMsg.equals("") || textMsg.length() <= 0){
					FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory ."));
					isEntered = false;
					return;
				}
			}
			
			boolean isSelected=false;
			
			for (int i = 0; i < m_selectionList.size(); i++) {
				if(isSelectionSelected(m_selectionList.get(i)))
				{
					isSelected=true;
					Vector line = (Vector)m_activity_List.get(i); //mrList					
					m_AD_WF_Activity_ID=(Integer)line.get(0);
					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String sdocNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
					
					if (m_AD_WF_Activity_ID <= 0)
					{
						FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
						isEntered = false;
						return;
					}
										
					
					String fw_msg="";;
					String fw_name="";
					if(authorizationType_ID == 1)
					{
						if(getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
							FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed from another window."
									+ " <br> Document No :"+sdocNo);
							isEntered = false;
							return;
						}						
					}
					if(authorizationType_ID == 2)
					{
						MDocType dt = new MDocType(Env.getCtx(),doctype_ID,null);
						if(dt.getName().contains("Bill Checking")){  

							MBillChecking blchk=new MBillChecking(Env.getCtx(),m_AD_WF_Activity_ID,null);
							if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Drafted)) {
								FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed from another window."
										+ " <br> Bill Document No :"+blchk.getDocumentNo()
										+ " <br> Bill Document Status :"+blchk.getDocStatus());
								isEntered = false;
								return;
							}
						}
					}
				}
			}
			
			if(!isSelected){
				FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected.");
				isEntered = false;
				return;
			}

			String fw_msg="";;
			String fw_name="";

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
					if(authorizationType_ID == 1)
						fw_msg="All Selected Bill "
							+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for approval." ;	
					if(authorizationType_ID == 2)
						fw_msg="All Selected Bill "
							+" will be forwarded to <font color=blue size=3><b> "+fw_name+"</b> </font> for checking." ;	
				
				}

			}
			
			
			try {
				FDialog.ask(m_WindowNo, form,"Do you want to save? </br> "+fw_msg , new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{

								if(authorizationType_ID == 1)
									try {
										cmd_save();
									} catch (Exception e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
								else if(authorizationType_ID == 2)
									try {
										cmd_saveForChecker();
									} catch (Exception e) {
										// TODO Auto-generated catch block
										e.printStackTrace();
									}
								
								isEntered = false;
							
							}
							else
							{

								isEntered = false;
							
							}
						
					}
				});
			} catch (Exception e2) {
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
		
		if(source == allSelectField) {
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				Checkbox cb = (Checkbox)m_selectionList.get(i);
				cb.setSelected(allSelectField.isChecked());
			}
		}
		
		int select_count=0;
		int oldDocType_ID=0;
		
		MTable table1 = null;
		m_AD_WF_Activity_ID = 0;
		m_activity= null;
		docTypeField.setValue("");
		docNoField.setValue("");
		forwardField.setValue(null);
		forwardTo_ID=0;
		msgField.setValue(null);
		fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID =0 ;
		answerField.setValue(null);		
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			//if (source == m_selectionList.get(i)) {
				if(isSelectionSelected(m_selectionList.get(i)))
				{
					select_count=select_count+1;
					Vector line = (Vector)m_activity_List.get(i); //mrList

					m_AD_WF_Activity_ID=(Integer)line.get(0);
					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String docNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
					
					if(oldDocType_ID > 0  && oldDocType_ID != doctype_ID) {
						FDialog.error(m_WindowNo, form, "FillMandatory", "Document type must be same for all selected documents.");
						return;
					}
					
					if(authorizationType_ID == 1)
					{	
						m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
						table1=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					}
					
					oldDocType_ID = doctype_ID; 
				}
			//}
		}
		
		
		//===============Get Forward To======
		msgField.setValue(null);
		
		forwardField.removeAllItems();
		
		KeyNamePair[] forwardToPair = null;
		if(authorizationType_ID == 1)
		{	
			forwardToPair = getForward(AD_User_ID,0,table1,oldDocType_ID); 
		}
		else if(authorizationType_ID == 2)
		{
			forwardToPair = getForwardForChecker();
		}

		for (int k = 0; k < forwardToPair.length; k++)
		{
			forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);
		}
		//=====End
		
		if(select_count == 1){
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (source == m_selectionList.get(i)) {
					if(isSelectionSelected(m_selectionList.get(i)))
					{
						Vector line = (Vector)m_activity_List.get(i); //mrList
						
						m_AD_WF_Activity_ID=(Integer)line.get(0);
						int doctype_ID = (Integer)line.get(1);
						int bp_ID = (Integer)line.get(3);
						String docNo = (String)line.get(2);
						BigDecimal amt = (BigDecimal)line.get(5);
						
						if(doctype_ID > 0){
							MDocType dt= new MDocType(Env.getCtx(),doctype_ID,null);
							docTypeField.setValue(dt.getName());
						}
						
						docNoField.setValue(docNo);
						
						MTable table = null;
						if(authorizationType_ID == 1)
						{	
							m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
							table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
							String history = getApprovalHistory(m_AD_WF_Activity_ID);
	
							fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'>"+history+"</div>");
						}
						
						
						/*msgField.setValue(null);
						
						forwardField.removeAllItems();
						
						KeyNamePair[] forwardToPair = null;
						if(authorizationType_ID == 1)
						{	
							forwardToPair = getForward(m_activity.getAD_User_ID(),m_activity.getRecord_ID(),table); 
						}
						else if(authorizationType_ID == 2)
						{
							forwardToPair = getForwardForChecker();
						}
	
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
						//}*/
					}
					else{
						m_AD_WF_Activity_ID = 0;
						m_activity= null;
						docTypeField.setValue("");
						docNoField.setValue("");
						forwardField.setValue(null);
						forwardTo_ID=0;
						msgField.setValue(null);
						fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
						answer_ID =0 ;
						answerField.setValue(null);
					}
				}
				else{
					//Checkbox cd= (Checkbox)m_selectionList.get(i);
					//cd.setSelected(false);
				}
			}
		}
		
	} // cmd_selection
	
	
	private KeyNamePair[] getForward (int user_id,int recorID,MTable tbl,int docType_ID)
	{
		String tablename="";;
		String sqlCondition="0";
		
		if(docType_ID >= 0)
			sqlCondition = "" +docType_ID;

		if(tbl != null && recorID > 0) {
			tablename =tbl.getTableName();
			sqlCondition="(Select C_Doctype_ID from "+tablename+" where "+tablename+"_ID="+recorID+")";
		}
		
		String sql = "";
		int checkedBy_ID=0;
		if(tbl != null && recorID > 0) {
			MBillChecking blchk = new MBillChecking (Env.getCtx(),recorID,null);
			checkedBy_ID=blchk.getChecked_By_ID();
		}
	
		sql =   " Select distinct AD_User_ID,supervisor,sl from  "
				+ " ((Select distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else (bp.value||'-'||bp.name||'-'||(case when jb.name is not null then jb.name else '' end)) end as supervisor"
				+ " ,case when ds.AD_User_ID = "+user_id+" then 1 else 2 end as sl  "
				+ " from T_DocWiseSupervisor ds"
				+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
				+ " left join HR_Employee emp on (emp.C_BPartner_ID=bp.C_BPartner_ID) "
				+ " left join HR_Job jb on (emp.HR_Job_ID=jb.HR_Job_ID)"
				+ " where 	C_DocType_ID="+sqlCondition
				//+ " and (ds.AD_User_ID in (Select distinct supervisor_id from  T_DocWiseSupervisor where AD_User_ID = "+user_id+") "
				//+ " or ds.AD_User_ID = "+user_id+")"
				+ " and ds.AD_User_ID = "+user_id+""
				+ " and ds.isActive='Y' )"
				+ " union"
				+ " (Select usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else (bp.value||'-'||bp.name||'-'||(case when jb.name is not null then jb.name else '' end)) end as supervisor"
				+ " ,case when ds.AD_User_ID = "+user_id+" then 1 else 2 end as sl"
				+ " from T_DocWiseSupervisor ds"
				+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_id)"
				+ " join C_Doctype dt on (ds.C_Doctype_ID=dt.C_Doctype_ID) "
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
				+ " left join HR_Employee emp on (emp.C_BPartner_ID=bp.C_BPartner_ID)"
				+ " left join HR_Job jb on (emp.HR_Job_ID=jb.HR_Job_ID) "
				+ " where "
				+ " ds.isActive='Y' and dt.name like 'Bill Checking'"
				+ " and ds.ad_user_id= "+checkedBy_ID
				+ ")) as t1"
				+ " Where AD_User_ID != " +user_id
				;		
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private KeyNamePair[] getForwardForChecker ()
	{
		String sql = "";
	
		sql =   " Select 	distinct usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else bp.name end as supervisor"
				+ " from 	T_DocWiseSupervisor ds"
				+ " join AD_User usr on (usr.AD_User_ID = ds.AD_User_ID)"
				+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
				+ " where 	C_DocType_ID=(Select C_DocType_ID from C_DocType where name = 'Bill Checking')"
				+ " and ds.AD_User_ID not in (Select distinct supervisor_id from  T_DocWiseSupervisor where supervisor_id is not null)"
				+ " and ds.isActive='Y' "
				+ " and ds.supervisor_id is not null"
				+ " and usr.AD_User_ID != " +AD_User_ID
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
		for (int i = 0; i < m_selectionList.size(); i++) {
			if(isSelectionSelected(m_selectionList.get(i)))
			{
				try 
				{				
					Vector line = (Vector)m_activity_List.get(i); //mrList
					
					m_AD_WF_Activity_ID=(Integer)line.get(0);

					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String sdocNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
					
					if (m_AD_WF_Activity_ID <= 0)
					{
						FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
						isEntered = false;
						return;
					}
					
					if(authorizationType_ID == 1 && getProcessedDoc(m_AD_WF_Activity_ID) <= 0){
						FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed from another window."
								+ " <br> Document No :"+sdocNo);
						isEntered = false;
						return;
					}
					
		
				} catch (Exception e1) {
					e1.printStackTrace();
					FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
					isEntered = false;
					confirmPanel.setEnabled("Ok", true);
				}
			}
		}
		
		//==========End recheking=============
		
		
		Boolean iscommit=true;
		info = "";
		
		String textMsg = msgField.getValue();
		String docNo = docNoField.getValue();
		String logMsg = "";
		
		String docNos = "";
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WAuthorizationChangeWorkflow"), true);
			System.out.println("WAuthorizationChangeWorkflow.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	set_TrxName(trx.getTrxName());
			if (trx.isActive()) {
				for (int i = 0; i < m_selectionList.size(); i++) {
					if(isSelectionSelected(m_selectionList.get(i)))
					{
						Vector line = (Vector)m_activity_List.get(i); //mrList
						
						m_AD_WF_Activity_ID=(Integer)line.get(0);

						int doctype_ID = (Integer)line.get(1);
						int bp_ID = (Integer)line.get(3);
						String sdocNo = (String)line.get(2);
						BigDecimal amt = (BigDecimal)line.get(5);
						
						MWFActivity mactivity = new MWFActivity(Env.getCtx(),m_AD_WF_Activity_ID,trx.getTrxName());
						MWFNode node = mactivity.getNode();
						
						if(answer_ID == 1 && forwardTo_ID > 0){
							boolean isSave=mactivity.forwardTo(forwardTo_ID, textMsg+" From AuthorizationChange.");
							if(isSave == true){
								if(forwardTo_ID != mactivity.getAD_User_ID()) {
									iscommit = false;
									info=" Can not forward for next approval.Document No : "+docNo;	
		
									logMsg=logMsg+" ;Can not forward.";
								}
								else 
								{
									if(docNos.equals(""))
										docNos=sdocNo;
									else
										docNos=docNos+","+sdocNo;
								}
							}
							else{
								iscommit = false;
								info=" Can not forward for next approval.Document No : "+docNo;
		
								logMsg=logMsg+" ; Can not forward; forwardTo() return false.";
							}
						}
						else{
							info=" Can not approve .Check the workflow node. Document No : "+docNo;
							logMsg=logMsg+" ;  Can not approve.Check the workflow node";
						}
					}
				}
				
				if (iscommit==true) {

					logMsg=logMsg+" ;  Done";
	    			MUser fwusr=new MUser(Env.getCtx(),forwardTo_ID,null);
					String fw_name=fwusr.getName();
					if(fwusr.getC_BPartner_ID() > 0){
						MBPartner fw_bp=new MBPartner(Env.getCtx(),fwusr.getC_BPartner_ID(),null);
						fw_name=fw_bp.getName();
					}
					info=" Forwarded to "+fw_name+" for next approval. ERP Document No : "+docNos;

					trx.commit();
					clear();				
					FDialog.info(m_WindowNo, form, info);

				}
				else {
					isSave = false;
					try {
						trx.rollback();
						
						//=========For Log

						logMsg=logMsg+" ;  Rolled Back. isCommit false.";
						
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					FDialog.info(m_WindowNo, form, "info", "Rolled Back. "+info);
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}
		} catch (Exception e) {

			isSave = false;		
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", "Rolled Back. "+info);
			
		} finally {
			if (trx != null)
				trx.close();		
		}	

	}
	
	private void cmd_saveForChecker() throws Exception 
	{
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			if(isSelectionSelected(m_selectionList.get(i)))
			{
				Vector line = (Vector)m_activity_List.get(i); //mrList					
				m_AD_WF_Activity_ID=(Integer)line.get(0);
				int doctype_ID = (Integer)line.get(1);
				int bp_ID = (Integer)line.get(3);
				String sdocNo = (String)line.get(2);
				BigDecimal amt = (BigDecimal)line.get(5);
				
				if (m_AD_WF_Activity_ID <= 0)
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "No document is selected for giving approval.");
					isEntered = false;
					return;
				}
				if(authorizationType_ID == 2)
				{
					MDocType dt = new MDocType(Env.getCtx(),doctype_ID,null);
					if(dt.getName().contains("Bill Checking")){  

						MBillChecking blchk=new MBillChecking(Env.getCtx(),m_AD_WF_Activity_ID,null);
						if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Drafted)) {
							FDialog.error(m_WindowNo, form, "FillMandatory", "Selected document is already processed from another window."
									+ " <br> Bill Document No :"+blchk.getDocumentNo()
									+ " <br> Bill Document Status :"+blchk.getDocStatus());
							isEntered = false;
							return;
						}
					}
				}
			}
		}								

		Timestamp assign_Date=new Timestamp(System.currentTimeMillis());//(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date"); //(Timestamp)billSubmitDateField.getValue();

		Boolean iscommit=true;
		iscommit=true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WAuthorizationChangeWorkflow_1"), true);
			System.out.println("WAuthorizationChangeWorkflow.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			if (trx.isActive()) {
				
				for (int i = 0; i < m_selectionList.size(); i++) {
					if(isSelectionSelected(m_selectionList.get(i)))
					{
						Vector line = (Vector)m_activity_List.get(i); //mrList
						
						m_AD_WF_Activity_ID=(Integer)line.get(0);

						int doctype_ID = (Integer)line.get(1);
						int bp_ID = (Integer)line.get(3);
						String sdocNo = (String)line.get(2);
						BigDecimal amt = (BigDecimal)line.get(5);
						int billCheck_ID = m_AD_WF_Activity_ID;	
						
						X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),billCheck_ID,trx.getTrxName());
						billCheck.setassignDate(assign_Date); //
						billCheck.setChecked_By_ID(forwardTo_ID);//Checked_By_ID
	
						if(!billCheck.save()){
							info=info+"<br><font color=red> @ERROR@ Bill No : "+billCheck.getBill_Number()+" can not be saved.</font>";
							iscommit=false;
						}
					}
				}
				
				if (iscommit==true) {
					trx.commit();
					try {
						clear();
						//SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}					
					FDialog.info(m_WindowNo, form, "Saved Successfully.");

				}
				else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					FDialog.info(m_WindowNo, form, "info", info);
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}
		} catch (Exception e) {

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} finally {
			if (trx != null)
				trx.close();		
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
	
	private void clear(){//=================2019-01-23
		isEntered = false;
		
		m_AD_WF_Activity_ID = 0;
		m_activity= null;
		docTypeField.setValue("");
		docNoField.setValue("");
		forwardField.setValue(null);
		forwardTo_ID=0;
		msgField.setValue(null);
		fHistory.setContent ("<div style='width: 100%; height: 50px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID =0 ;
		answerField.setValue(null);
		forwardField.removeAllItems();
		
		doctype_asc=0;
		rcvDate_asc=0;
		docNo_asc=0;
		bp_asc=0;
		amt_asc=0;
		prepared_asc=0;
		//totalDocField.setValue(""+getUserActivitiesCount());
		
		searchBPField.setValue("");
		//searchUserField.setValue("");
		//authorizationField.setSelectedIndex(1);
		//authorizationType_ID = 1;
		
		
		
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

		if(((String) name).equals("C_BPartner_ID"))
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
		if(((String) name).equals("AD_User_ID"))
		{
			
			 
			if (value != null){
				search_User_ID = Integer.parseInt(("" + value));
				searchUserField.setValue(search_User_ID);
			}
			else{
				search_User_ID = 0;
				searchUserField.setValue(null);
			}
			addReceiveLines();
		}
		if (((String) name).equals("Number")) 
			doctype_asc=0;
			rcvDate_asc=0;
			docNo_asc=0;
			bp_asc=0;
			amt_asc=0;
			prepared_asc=0;{
			searchAmt=(BigDecimal)searchAmtField.getValue();
			addReceiveLines();
		}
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
		//Clients.showBusy("Processing...", true);
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi
	 *            result of execute ASync call
	 */
	public void unlockUI() {
		//Clients.showBusy(null, false);
		Clients.showBusy(null, "");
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

}
