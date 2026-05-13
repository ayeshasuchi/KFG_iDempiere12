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
import org.compiere.model.MImportBusinessPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;

import org.compiere.model.MRole;
import org.compiere.model.MSysConfig;
import org.compiere.model.MTable;
import org.compiere.model.MUser;
import org.compiere.model.X_T_BusinessPartnerInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFActivity;
import org.compiere.wf.MWFNode;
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


public class WApprovalWorkflowIBP extends ApprovalWorkflow  implements IFormController, EventListener<Event>,ValueChangeListener {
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
	private static CLogger log = CLogger.getCLogger(WApprovalWorkflowIBP.class);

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
	
	private Label forwardLabel = new Label("Forward To");
	private Listbox forwardField= new Listbox();	
	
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

	private Groupbox grpIssuePanel = new Groupbox();
	
	private Label bpnameLabel = new Label("BP Name");
	private Label descLabel = new Label("Description");
	private Label taxLabel = new Label("Tax ID");
	private Label binLabel = new Label("BIN No.");
	private Label locLabel = new Label("Location");
	private Label bankLabel = new Label("Bank");
	private Label acctLabel = new Label("Account Name");
	Checkbox multiSelectbp = new Checkbox();
	
	public WApprovalWorkflowIBP() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			
			createSelectionPanel();
			createMainPanel();
			addReceiveLines();
			addDocumentDetails();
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

	private void addDocumentDetails() {
		
		if(issueProductRows != null)
			issueProductRows.getChildren().clear();
		
		if(issueProductColRow != null)
			issueProductColRow.getChildren().clear();
		
		if(grpIssuePanel != null)
			grpIssuePanel.getChildren().clear();
		
		Caption title1 = new Caption("Partner List");
		grpIssuePanel.getChildren().clear();
		grpIssuePanel.appendChild(title1);

		grpIssuePanel.appendChild(issueDataListPanel);
		//grpIssuePanel.setStyle("height:25%; width:100%; overflow:auto");
		//issueDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		grpIssuePanel.appendChild(issueProductLayout);
		issueProductLayout.setStyle("height:98%; width:100%; overflow:auto");
				
		issueProductColRow =  issueProductRows.newRow();
		
		issueProductColRow.appendCellChild(multiSelectbp,1);
		multiSelectbp.setStyle("font-weight:bold;color:blue");
		multiSelectbp.setText("Approve All");
		multiSelectbp.setSelected(false);
		multiSelectbp.setEnabled(true);
		multiSelectbp.addActionListener(this);
		
		issueProductColRow.appendCellChild(bpnameLabel,1);
		bpnameLabel.setStyle("font-weight:bold;color:blue");
		
		issueProductColRow.appendCellChild(descLabel,1);
		descLabel.setStyle("font-weight:bold;color:blue");
		
		issueProductColRow.appendCellChild(taxLabel,1);
		taxLabel.setStyle("font-weight:bold;color:blue");
		
		issueProductColRow.appendCellChild(binLabel,1);
		binLabel.setStyle("font-weight:bold;color:blue");
		
		issueProductColRow.appendCellChild(locLabel,1);
		locLabel.setStyle("font-weight:bold;color:blue");
		
		issueProductColRow.appendCellChild(bankLabel,1);
		bankLabel.setStyle("font-weight:bold;color:blue");
		
		issueProductColRow.appendCellChild(acctLabel,1);
		acctLabel.setStyle("font-weight:bold;color:blue");		
		
		viewDetails();
			
	}

	ArrayList checkboxList = new ArrayList();
	ArrayList recordIDList = new ArrayList();
	ArrayList savelist = new ArrayList();
	
	private void viewDetails() {
		savelist.clear();
		recordIDList.clear();
		checkboxList.clear();
		
		if(m_activity != null && m_activity.getRecord_ID() >0) {
			ArrayList bpInfoList = getRecord(m_activity.getRecord_ID());
			for (int i = 0; i < bpInfoList.size(); i++) {

				int T_BusinessPartnerInfo_ID = (Integer) bpInfoList.get(i);
				X_T_BusinessPartnerInfo bpInfo = new X_T_BusinessPartnerInfo(Env.getCtx(), T_BusinessPartnerInfo_ID,
						get_TrxName());
				
				issueProductColRow =  issueProductRows.newRow();
				
				Checkbox cb = new Checkbox();
				cb.setSelected(false);
				issueProductColRow.appendCellChild(cb,1);
				
				Label t= new Label(""+bpInfo.getName());
				issueProductColRow.appendCellChild(t,1);
				
				if(bpInfo.getDescription() != null)
					t= new Label(""+bpInfo.getDescription());
				else
					t= new Label("");
				issueProductColRow.appendCellChild(t,1);
				
				if(bpInfo.getTaxID() != null)
					t= new Label(""+bpInfo.getTaxID());
				else
					t= new Label("");
				issueProductColRow.appendCellChild(t,1);
				
				if(bpInfo.getPOReference() != null)
					t= new Label(""+bpInfo.getPOReference());
				else
					t= new Label("");
				issueProductColRow.appendCellChild(t,1);
				
				if(bpInfo.getC_Location_ID() > 0) {
					String loc ="";
					
					if(bpInfo.getC_Location().getAddress1() != null)
						loc =""+bpInfo.getC_Location().getAddress1();					
					if(bpInfo.getC_Location().getAddress2() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getAddress2();
						else
							loc =""+bpInfo.getC_Location().getAddress2();
					}
					if(bpInfo.getC_Location().getAddress3() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getAddress3();
						else
							loc =""+bpInfo.getC_Location().getAddress3();
					}
					if(bpInfo.getC_Location().getAddress4() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getAddress4();
						else
							loc =""+bpInfo.getC_Location().getAddress4();
					}
					if(bpInfo.getC_Location().getCity() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getCity();
						else
							loc =""+bpInfo.getC_Location().getCity();
					}
					if(bpInfo.getC_Location().getC_Country() != null ) {
						if( loc.length() > 0 )
							loc =loc+" , "+bpInfo.getC_Location().getC_Country();
						else
							loc =""+bpInfo.getC_Location().getC_Country();
					}
					
				
					t= new Label(""+loc);
					/*
					if(bpInfo.getC_Location().getAddress1() != null)
						t= new Label(""+bpInfo.getC_Location().getAddress1()+","+bpInfo.getC_Location().getCity()+","
								+bpInfo.getC_Location().getC_Country());
					else
						t= new Label(""+bpInfo.getC_Location().getCity()+","
								+bpInfo.getC_Location().getC_Country());
					*/
				}					
				else
					t= new Label("");
				issueProductColRow.appendCellChild(t,1);
				
				if(bpInfo.getC_Bank_ID() > 0)
					t= new Label(""+bpInfo.getC_Bank().getName());
				else
					t= new Label("");
				issueProductColRow.appendCellChild(t,1);
				
				if(bpInfo.getA_Name() != null)
					t= new Label(""+bpInfo.getA_Name());
				else
					t= new Label("");
				issueProductColRow.appendCellChild(t,1);
				
				
				recordIDList.add(T_BusinessPartnerInfo_ID);
				checkboxList.add(cb);
				
				Vector line = new Vector();
				line.add(T_BusinessPartnerInfo_ID);
				line.add(cb);
				line.add(m_activity.getRecord_ID());
				savelist.add(line);
			}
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
		
		grpHeaderPanel.setStyle("height:12%;width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		//grpIssuePanel.setStyle("height:6%; width:98%; position:absolute; top:20%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		//form.appendChild(grpIssuePanel);
		
	//	grpReceivePanel.setStyle("height:50%; width:98%;   top:10%;  background:#FDF5E6 ;overflow:auto");
		grpReceivePanel.setStyle("height:30%; width:100%;   top:10%;  background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		grpIssuePanel.setStyle("height:30%; width:100%; position:absolute; top:40%;background:#F0FFF0 ;overflow:auto");  	//	#FFEFD5 #F5FFFA 
		form.appendChild(grpIssuePanel);
		
		grpbillInfo.setStyle("height:25%; width:100%; top:70%; position:absolute; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);
		
		confirmPanel.setStyle("height:15px; width:14%;position:absolute; left:86%;top:93.5%; overflow:auto");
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
		
		row1.appendCellChild(totalDocLabel,1);
		row1.appendCellChild(totalDocField,1);
		totalDocField.setValue(""+getUserActivitiesCount());
		totalDocLabel.setStyle("font-weight:bold");
		totalDocField.setStyle("font-weight:bold;color:blue;font-size:12px");

		row1.appendCellChild(rcvDateFromLabel,1);
		row1.appendCellChild(rcvDateFromField.getComponent(),1);
		rcvDateFromLabel.setStyle("font-weight:bold");
		rcvDateFromField.addValueChangeListener(this);
		
		row1.appendCellChild(rcvDateToLabel,1);
		row1.appendCellChild(rcvDateToField.getComponent(),1);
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

		row1.appendCellChild(searchBPLabel,1);
		searchBPLabel.setStyle("font-weight:bold");
		row1.appendCellChild(searchBPField.getComponent(),1);
		
		row1.appendCellChild(searchDocNoLabel,1);
		row1.appendCellChild(searchDocNoField,1);
		searchDocNoField.addEventListener(Events.ON_CHANGE, this);
		searchDocNoField.addEventListener(Events.ON_OK, this);
		searchDocNoLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(searchAmtLabel,1);
		row1.appendCellChild(searchAmtField.getComponent(),1);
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
		productColRow.setSpans("1,1,1,2,1");
		
		productColRow.appendCellChild(docNoLabel,1);
		productColRow.appendCellChild(docNoField,1);
		docNoLabel.setStyle("font-weight:bold");
		docNoField.setStyle("font-weight:bold;color:blue");
		
		productColRow.appendCellChild(docTypeLabel,1);
		productColRow.appendCellChild(docTypeField,1);
		docTypeLabel.setStyle("font-weight:bold");
		
		//productColRow.appendChild(otherInfoLabel);
		//productColRow.appendChild(otherInfoField);
		//otherInfoLabel.setStyle("font-weight:bold");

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

		//productColRow = productRows.newRow();
		productColRow.appendCellChild(msgLabel,1);
		msgLabel.setStyle("font-weight:bold");
		productColRow.appendCellChild(msgField,1);
		msgField.setWidth("500px");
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
				+ " Left Join T_ImportBusinessPartner impBp on (tb.tablename = 'T_ImportBusinessPartner' and impBp.T_ImportBusinessPartner_ID = a.record_ID)"
			//	+ " Left Join C_Order ordr on (tb.tablename = 'C_Order' and ordr.C_Order_ID = a.record_ID)"
			//	+ " Left Join M_Requisition rq on (tb.tablename = 'M_Requisition' and rq.M_Requisition_ID = a.record_ID)"
			//	+ " Left Join T_Bill_Checking bl on (tb.tablename = 'T_Bill_Checking' and bl.T_Bill_Checking_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case "
				//+ " when tb.tablename = 'C_Order' then ordr.C_Order_ID  when tb.tablename = 'M_Requisition' then rq.M_Requisition_ID"
			//	+ " when tb.tablename = 'T_Bill_Checking' then bl.T_Bill_Checking_ID "
				+ " when tb.tablename = 'T_ImportBusinessPartner' then impBp.T_ImportBusinessPartner_ID  "
				+ "end"
				+ " ) is not null"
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
			/*
			sqlOrderBy = " bpname asc ";
			if (bp_asc == 1) 	sqlOrderBy = " bpname desc";
			*/
			sqlOrderBy = " description asc ";
			if (bp_asc == 1) 	sqlOrderBy = " description desc";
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
		
		String sql = "Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
				+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
				+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
				+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
				+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name"
				+ ", description   "
				+ " From ("
				+ " SELECT 	AD_WF_Activity_ID,a.updated as activityCreatedDate"
				+ " ,(case 	when tb.tablename = 'T_ImportBusinessPartner' then ordr.C_DocType_ID "
				+ " end) as docType_ID"
				+ " ,(case 	when tb.tablename = 'T_ImportBusinessPartner' then ordr.documentno  end) as documentno"
				+ " ,(case 	when tb.tablename = 'T_ImportBusinessPartner' then (Select C_BPartner_ID from ad_user usr where usr.ad_user_ID=ordr.AD_User_ID)"
				+ "  end) as C_BPartner_ID"
				+ " ,(case 	when tb.tablename = 'T_ImportBusinessPartner' then 100  end) as amount"
				+ " ,(case 	when tb.tablename = 'T_ImportBusinessPartner' then ordr.createdby   end) as preparedby_ID"
				+ " ,(case 	when tb.tablename = 'T_ImportBusinessPartner' then ordr.description   end) as description"
				+ " FROM 	AD_WF_Activity a "
				+ " Join ad_table tb on (tb.AD_Table_ID = a.AD_Table_ID)"
				+ " Left Join T_ImportBusinessPartner ordr on (tb.tablename = 'T_ImportBusinessPartner' and ordr.T_ImportBusinessPartner_ID = a.record_ID)"
				+ " WHERE 	a.Processed='N' AND a.WFState='OS' AND a.AD_Client_ID="+AD_Client_ID
				+ " AND (a.AD_User_ID=?) "
				+ " AND (case when tb.tablename = 'T_ImportBusinessPartner' then ordr.T_ImportBusinessPartner_ID end) is not null"
				+ " ORDER BY a.Created ) main"
				+ " where 1=1 "+sqlCondition
				+ " order by "+sqlOrderBy ;
		
		/*
		String sql = "Select AD_WF_Activity_ID,docType_ID,documentno,C_BPartner_ID,preparedby_ID,amount,activityCreatedDate "
				+ " ,(Select name from C_DocType where C_DocType_ID=docType_ID) as docTypeName"
				+ " ,(Select name from C_BPartner bp where bp.C_BPartner_ID=main.C_BPartner_ID) as bpname"
				+ " ,(Select case when pu.C_BPartner_ID > 0 then (Select name from C_BPartner bp where bp.C_BPartner_ID=pu.C_BPartner_ID)"
				+ " else pu.name end from ad_user pu where pu.AD_User_ID=main.preparedby_ID ) as preparedBy_name"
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
		*/
		
		//int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		MRole role = MRole.get(Env.getCtx(), Env.getAD_Role_ID(Env.getCtx()));
		sql = role.addAccessSQL(sql, "a", true, false);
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
				line.add(rs.getString(11)); //=== description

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
	Label lBP = new Label("Description"); //Business Partner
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
		rcvProductColRow.appendCellChild(lrcvDate,1);
		lrcvDate.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Document Type");
		ldocType.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocType,1);
		ldocType.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Document No");
		ldocNo.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(ldocNo,1);
		ldocNo.addEventListener(Events.ON_CLICK, this);

		//t = new Label("Business Partner");
		lBP.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lBP,1);
		lBP.addEventListener(Events.ON_CLICK, this);

		//t = new Label("Amount");
		lAmt.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
	//	rcvProductColRow.appendCellChild(lAmt,1);
		lAmt.addEventListener(Events.ON_CLICK, this);

		//t = new Label("Prepared By");
		lPreparedBy.setStyle("font-weight:bold;cursor: pointer; text-decoration: underline;color:blue");
		rcvProductColRow.appendCellChild(lPreparedBy,1);
		lPreparedBy.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Prepared By");
		Label expectedDate= new Label ("Expected Date");
		expectedDate.setStyle("font-weight:bold;color:blue");
	//	rcvProductColRow.appendCellChild(expectedDate,1);
		//lPreparedBy.addEventListener(Events.ON_CLICK, this);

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
		fHistory.setContent ("<div style='width: 100%; height: 30px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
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
		
		String desc = (String) aline.get(7);		

		//Vector line =new Vector();
		
		MWFActivity activity=new MWFActivity(Env.getCtx(),activity_ID,null);
		MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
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
		rcvProductColRow.appendCellChild(rcvDatelabel,1);
		
		Label docTypelabel = new Label();
		docTypelabel.setValue("");
		rcvProductColRow.appendCellChild(docTypelabel,1);
		
		Label docNolabel = new Label();
		docNolabel.setValue("");
		docNolabel.setValue(""+documentno);
		rcvProductColRow.appendCellChild(docNolabel,1);
		
		Label bplabel = new Label();
		bplabel.setValue("");
		rcvProductColRow.appendCellChild(bplabel,1);
		
		Label amountlabel = new Label();
		if(payAmt!=null) {
			DecimalFormat df = new DecimalFormat("#,###");
			String net_payable=df.format(payAmt.setScale(0,BigDecimal.ROUND_HALF_UP));
			amountlabel.setValue(""+net_payable);
		}
		else {
			amountlabel.setValue("");
		}
		
		
	//	rcvProductColRow.appendCellChild(amountlabel,1);
		
		Label preparedlabel = new Label();
		preparedlabel.setValue("");
		rcvProductColRow.appendCellChild(preparedlabel,1);
		
		Label expectedDatelabel = new Label();
		expectedDatelabel.setValue("");
	//	rcvProductColRow.appendCellChild(expectedDatelabel,1);
		
		if( doctype_ID > 0) {
			docTypelabel.setValue(""+dt.getName());
			
		}
		if(table.getTableName().equals("T_Bill_Checking")){
			MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
			docTypelabel.setValue(blchk.getbillType()+", "+blchk.getBill_Payment_Type());			
		}
		if( bp_ID > 0)
			bplabel.setValue(""+partner.getName());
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

		if(desc != null && !desc.isEmpty() && !desc.equals("null")) {			
			bplabel.setValue(""+desc);
		}

		/*PO po=activity.getPO();
		int doctype_ID=0;
		int bp_ID=0;
		String docNo="";
		BigDecimal amt=Env.ZERO;

		if(po != null) {		
			int index = po.get_ColumnIndex("C_Doctype_ID");
			if (index != -1)
			{
				Integer bp = (Integer)po.get_Value(index);
				if (bp != null)
				{
					MDocType dt = MDocType.get(Env.getCtx(), bp.intValue());
					doctype_ID=dt.getC_DocType_ID();
					if (dt != null)
						docTypelabel.setValue(""+dt.getName());
				}
			}
			
			index = po.get_ColumnIndex("DocumentNo");
			if (index != -1){
				docNo=(String)po.get_Value(index);
				docNolabel.setValue(""+po.get_Value(index));
			}
			
			index = po.get_ColumnIndex("C_BPartner_ID");
			if (index != -1)
			{
				Integer bp = (Integer)po.get_Value(index);
				if (bp != null)
				{
					MBPartner partner = MBPartner.get(Env.getCtx(), bp.intValue());
					bp_ID=partner.getC_BPartner_ID();
					if (partner != null)
						bplabel.setValue(""+partner.getName());
				}
			}
			
			MTable table=new MTable (Env.getCtx(),activity.getAD_Table_ID(),null);
			if(table.getTableName().equals("T_Bill_Checking")){
				MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
				amountlabel.setValue(""+blchk.getnet_payable());	
				amt=blchk.getnet_payable();
			}
			else{
				index = po.get_ColumnIndex("grandTotal");
				if (index != -1)
				{
					BigDecimal gt = (BigDecimal)po.get_Value(index);
					amountlabel.setValue(""+gt);
					amt=gt;
				}				
			}
			
			if(table.getTableName().equals("T_Bill_Checking")){
				MBillChecking blchk = new MBillChecking (Env.getCtx(),activity.getRecord_ID(),null);
				MUser user = MUser.get(Env.getCtx(), blchk.getChecked_By_ID());
				String fw_name=user.getName();
				if(user.getC_BPartner_ID() > 0){
					MBPartner fw_bp=new MBPartner(Env.getCtx(),user.getC_BPartner_ID(),null);
					fw_name=fw_bp.getName();
				}
				
				preparedlabel.setValue(fw_name+", "+blchk.getChecked_date());			
			}
			else{
				index = po.get_ColumnIndex("createdBy");; //SalesRep_ID
				Integer sr = null;
				if (index != -1){
					sr = (Integer)po.get_Value(index);
					if (sr != null)
					{
						MUser user = MUser.get(Env.getCtx(), sr.intValue());
						if (user != null)
							preparedlabel.setValue(user.getName());
					}
				}				
			}
		}
		
		line.add(activity_ID);
		line.add(doctype_ID);
		line.add(bp_ID);
		line.add(docNo);
		line.add(amt);
		mrList.add(line);
		
		if(all_activityList == null || all_activityList.size() <= 0)
			all_activityList=mrList;
		*/
		
	} // addDisplay
	
	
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
					FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Message is mandatory if you don't approve."));
					isEntered = false;
					return;
    			}
			}
			else if (answer_ID == 1){
				if(m_activity.getAD_Table_ID() > 0){
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					if(table.getTableName().equals("T_Bill_Checking")){  
						//===Changed on 09-01-2022 by Shusmita
						MBillChecking blchk =  new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
						if (m_activity.getAD_User_ID() == blchk.getSupervisor_ID())	
						//if (getApprovalCount(m_activity.getRecord_ID()) == 1)
	        			{
    						if(forwardTo_ID <= 0){
    							FDialog.error(m_WindowNo, form, "FillMandatory", Msg.getMsg(Env.getCtx(), "Please Select Forward To as you are the first approver."));
	    						isEntered = false;
    							return;
    						} 	        				
	        			}
					}
					
					if(savelist.size()<=0) {
						FDialog.error(m_WindowNo, form, "FillMandatory", 
								Msg.getMsg(Env.getCtx(), "No approved record found."));
						isEntered = false;
						return;
						
						
					}else {
						boolean isApproved = false;
						for (int i = 0; i < savelist.size(); i++) {
							Vector line = (Vector) savelist.get(i);
							Checkbox cb = (Checkbox) line.get(1);
							if(cb.isSelected()) {
								isApproved= true;
							}
						}
						if(!isApproved) {
							FDialog.error(m_WindowNo, form, "FillMandatory", 
									Msg.getMsg(Env.getCtx(), "No approved record found."));
							isEntered = false;
							return;
						}
					}
					/*
					if(table.getTableName().equals("T_ImportBusinessPartner")){  
						boolean isexistApproved = false;
						isexistApproved= getisexistApproved(m_activity.getRecord_ID());
						if(!isexistApproved) {
							FDialog.error(m_WindowNo, form, "FillMandatory", 
									Msg.getMsg(Env.getCtx(), "No approved record found."));
    						isEntered = false;
							return;
						}						
					}
					*/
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
							if(blchk.getBill_Payment_Type() != null 
									&& (blchk.getBill_Payment_Type().equals("BEFTN") 
									&& !blchk.getbillType().startsWith("MPF") ))
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be approved and send to Treasury for payment process." ;
							
							else if(blchk.getBill_Payment_Type() != null && (blchk.getBill_Payment_Type().equals("Invoice Financing") 
									|| blchk.getBill_Payment_Type().equals("BEFTN") 
									|| blchk.getBill_Payment_Type().contains("RTGS")))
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
	
	private boolean getisexistApproved(int record_ID) {
		
		boolean result = false;
		String sql = "select isApproved from T_BusinessPartnerInfo "
				+ " where T_ImportBusinessPartner_ID =  "+record_ID
				+ " and isApproved= 'Y' fetch first row only";
		
		PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	result= rs.getBoolean(1);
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
        return result;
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
		
		if(source == multiSelectbp) {
			for (int i = 0; i < savelist.size(); i++) {
				Vector line = (Vector) savelist.get(i);
				Checkbox cb = (Checkbox) line.get(1);
				cb.setSelected(isSelectionSelected(multiSelectbp));				
			}
		}
		else {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				if(isSelectionSelected(m_selectionList.get(i))){
					Vector line = (Vector)m_activity_List.get(i); //mrList
					
					m_AD_WF_Activity_ID=(Integer)line.get(0);
					int doctype_ID = (Integer)line.get(1);
					int bp_ID = (Integer)line.get(3);
					String docNo = (String)line.get(2);
					BigDecimal amt = (BigDecimal)line.get(5);
					m_activity=new MWFActivity(Env.getCtx(), m_AD_WF_Activity_ID, null);
					MTable table=new MTable (Env.getCtx(),m_activity.getAD_Table_ID(),null);
					
					if(doctype_ID > 0){
						MDocType dt= new MDocType(Env.getCtx(),doctype_ID,null);
						docTypeField.setValue(dt.getName());
					}
					
					//==============================Added on 2020-05-11 by shusmita
					if(table.getTableName().equals("T_Bill_Checking")){
						MBillChecking bl=new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
						String billType=bl.getbillType();
						String paymentType=bl.getBill_Payment_Type();
						Timestamp expectedPaymentDate=bl.getE_Payment_date();
						otherInfoField.setValue(billType+"|"+paymentType+"|"+expectedPaymentDate);
						docTypeField.setValue(docTypeField.getValue()+"|"+billType+"|"+paymentType+"|"+expectedPaymentDate);

					}
					//=====End
					docNoField.setValue(docNo);
					
					String history = getApprovalHistory(m_AD_WF_Activity_ID);

					fHistory.setContent ("<div style='width: 100%; height: 30px;overflow:auto; border: 1px solid #7F9DB9;'>"+history+"</div>");

					msgField.setValue(null);
					
					forwardField.removeAllItems();
					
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
					}
				}
				else{
					m_AD_WF_Activity_ID = 0;
					m_activity= null;
					docTypeField.setValue("");
					docNoField.setValue("");
					forwardField.setValue(null);
					forwardTo_ID=0;
					msgField.setValue(null);
					fHistory.setContent ("<div style='width: 100%; height: 30px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
					answer_ID =0 ;
					answerField.setValue(null);
				}
				
				addDocumentDetails();
			}
			else{
				Checkbox cd= (Checkbox)m_selectionList.get(i);
				cd.setSelected(false);
			}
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
						//===Changed on 09-01-2022 by Shusmita
						MBillChecking blchk =  new MBillChecking(Env.getCtx(),m_activity.getRecord_ID(),null);
						if (m_activity.getAD_User_ID() == blchk.getSupervisor_ID())	
						//if (getApprovalCount(m_activity.getRecord_ID()) == 1)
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
                            if(blchk.getBill_Payment_Type() != null 
									&& (blchk.getBill_Payment_Type().equals("BEFTN") 
									&& !blchk.getbillType().startsWith("MPF") ))
								fw_msg="This Bill ( No : "+blchk.getBill_Number()+" , Net Payable Amount : "+net_payable+" ) "
									+" will be approved and send to Treasury for payment process." ;
							
							else if(blchk.getBill_Payment_Type() != null && (blchk.getBill_Payment_Type().equals("Invoice Financing") 
										|| blchk.getBill_Payment_Type().equals("BEFTN") 
										|| blchk.getBill_Payment_Type().contains("RTGS")))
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
					
					//==================
					boolean isupdated = updateApproveList(get_TrxName());
					if(!isupdated) {
						iscommit= false;
						info=info+" Can not approve Partner List. Document No : "+docNo;
					}
					//==============
										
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
					
					if(answer_ID ==1 ) {
						//==================
						boolean isupdated = updateApproveList(get_TrxName());
						if(!isupdated) {
							iscommit= false;
							info=info+" Can not approve Partner List. Document No : "+docNo;
						}
						//==============
					}
					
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
                                        if(blchk.getBill_Payment_Type() != null 
									            && (blchk.getBill_Payment_Type().equals("BEFTN") 
									            && !blchk.getbillType().startsWith("MPF") ))
								           	info=info+" Document completed and sent to Treasury. Bill ERP Document No : "+blchk.getDocumentNo();
							
							        else if(blchk.getBill_Payment_Type() != null && (blchk.getBill_Payment_Type().equals("Invoice Financing") 
												|| blchk.getBill_Payment_Type().equals("BEFTN") 
												|| blchk.getBill_Payment_Type().contains("RTGS")))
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
							else if(table.getTableName().equals("T_ImportBusinessPartner")){  
				    			MImportBusinessPartner blchk=new MImportBusinessPartner(Env.getCtx(),mactivity.getRecord_ID(),get_TrxName());
				    			if("Y".equals(value)){
					    			if(!blchk.getDocStatus().equals(blchk.DOCSTATUS_Completed)){
					    				iscommit=false;
					    				info=info+" <br> Document could not be completed. Please try again. ERP Document No : "+blchk.getDocumentNo()+" , Document Status : "+blchk.getDocStatus();
					    				//=========For Log

										logMsg=logMsg+" ; Document could not be completed.";
					    			}
					    			else{
					    				info=info+" Approved . Document No : "+docNo;
					    			}
				    			}
				    			else{
				    				info=info+" <br>  Document is rejected.";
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
	
	private boolean updateApproveList(String trxName) {
		boolean iscommit = true;
		for (int i = 0; i < savelist.size(); i++) {
			Vector line = (Vector) savelist.get(i);
			Checkbox cb = (Checkbox) line.get(1);
			if(cb.isSelected()) {
				int T_BusinessPartnerInfo_ID = (Integer) line.get(0);
				X_T_BusinessPartnerInfo bpInfo = new X_T_BusinessPartnerInfo(Env.getCtx(), T_BusinessPartnerInfo_ID,
						trxName);
				bpInfo.setIsApproved(true);
				
				if(!bpInfo.save()) {
					iscommit= false;
					
				}
			}
		}
		return iscommit;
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
		forwardTo_ID=0;
		msgField.setValue(null);
		fHistory.setContent ("<div style='width: 100%; height: 30px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		answer_ID =0 ;
		answerField.setValue(null);
		forwardField.removeAllItems();
		
		doctype_asc=0;
		rcvDate_asc=0;
		docNo_asc=0;
		bp_asc=0;
		amt_asc=0;
		prepared_asc=0;
		totalDocField.setValue(""+getUserActivitiesCount());
		
		addReceiveLines();
		addDocumentDetails();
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

	private ArrayList getRecord(int record_ID) {

		ArrayList data = new ArrayList();
		String sql = "select T_BusinessPartnerInfo_ID from T_BusinessPartnerInfo "
				+ " where T_ImportBusinessPartner_ID =  " + record_ID 
				//+ " and isApproved= 'Y' "
				+ " and isactive='Y' ";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				data.add(rs.getInt(1));
			}

		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}
}
