package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Borderlayout;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
//import org.compiere.model.MDiscountHistoty;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MRefList;
import org.compiere.model.MUser;
import org.compiere.model.MbPartnerTerms;
import org.compiere.model.X_C_SalesRegion;
import org.compiere.model.X_M_DiscountType;
import org.compiere.model.X_T_CustomerAssignment;
import org.compiere.model.X_T_DiscountHeldUpLine;
//import org.compiere.model.X_T_DiscountHistotyLine;
import org.compiere.model.X_T_bPartner_TermsLine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Center;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Menuitem;
import org.zkoss.zul.Menupopup;
import org.zkoss.zul.Radio;
import org.zkoss.zul.impl.InputElement;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;

public class WViewPartnerTerms extends Window implements EventListener, ValueChangeListener {
	/**
	 * Add Statistics Dialog
	 * 
	 * @param M_Product_ID
	 * @param Date
	 * @param statList
	 * @param WindowNo
	 * @param order_id
	 * @param task
	 * @param EGG_statList
	 * @param cb
	 */
	/*
	 * public WAddStatistics (int M_AttributeSetInstance_ID, int M_Product_ID, int
	 * C_BPartner_ID, boolean productWindow, int AD_Column_ID, int WindowNo)
	 */

	public WViewPartnerTerms(int WindowNo, String Key, Vector lmap) {
		super();
		this.setTitle("Add Statics");
		this.setAttribute("modal", Boolean.TRUE);
		this.setBorder("normal");
		this.setWidth("350px");
		this.setHeight("350px");
		this.setSizable(true);
		log.config("stats");

		m_WindowNo = WindowNo;

		m_Key = Key;
		Info = lmap;

		try {
			init();
		} catch (Exception ex) {
			log.log(Level.SEVERE, "VPAttributeDialog" + ex);
		}
		// Dynamic Init
		if (!initAttributes()) {
			dispose();
			return;
		}
		AEnv.showCenterScreen(this);
	} // VAddStatistics

	public WViewPartnerTerms(int WindowNo, MbPartnerTerms doc) {
		super();
		this.setTitle("Partner Terms");
		this.setAttribute("modal", Boolean.TRUE);
		this.setBorder("normal");
		this.setWidth("90%");
		this.setHeight("90%");
		this.setSizable(true);
		log.config("stats");

		m_WindowNo = WindowNo;

		m_doc = doc;

		try {
			init();
		} catch (Exception ex) {
			log.log(Level.SEVERE, "VPAttributeDialog" + ex);
		}

		AEnv.showWindow(this);
		// AEnv.showCenterScreen(this);
	} // VAddStatistics

	String m_Key = "";
	Vector Info = new Vector();

	private int m_WindowNo;
	private int m_M_Product_ID;
	private int m_order_id;
	private int m_WindowNoParent;
	/** Enter Product Attributes */
	private boolean m_productWindow = false;
	/** Change */
	private boolean m_changed = false;
	private CLogger log = CLogger.getCLogger(getClass());
	/** Row Counter */
	private int m_row = 0;
	/** List of Editors */
	private ArrayList<HtmlBasedComponent> m_editors = new ArrayList<HtmlBasedComponent>();
	/** Length of Instance value (40) */
	private static final int INSTANCE_VALUE_LENGTH = 40;

	private HashMap<Checkbox, Vector> stattisticList = new HashMap<Checkbox, Vector>();
	private HashMap<Vector, Vector> EGG_statList_h = new HashMap<Vector, Vector>();
	private ArrayList lighthrsList = new ArrayList();
	/** List of all light hours */
	private ArrayList WtrCnsmpList = new ArrayList();
	/** List of all water consumption */
	private ArrayList MaxTmpList = new ArrayList();
	/** List of all Max temp. */
	private ArrayList MinTmpList = new ArrayList();
	/** List of all Min Temp */
	private ArrayList BdyWghtList = new ArrayList();
	/** List of all Body Weight */
	private ArrayList UniformityList = new ArrayList();
	/** List of all Uniformity */
	private ArrayList issueprodList = new ArrayList();
	/** List of all extra issue products */
	private ArrayList avlqtyList = new ArrayList();
	/** List of all MO products quantities */
	private ArrayList issueqtyList = new ArrayList();
	/** List of issue products quantities */
	private ArrayList mortalityList = new ArrayList();
	/** List of all quantities */
	//
	private Borderlayout mainLayout = new Borderlayout();
	private Panel centerPanel = new Panel();
	private Grid centerLayout = new Grid();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	Grid productLayout = new Grid();
	Rows productRows = centerLayout.newRows();
	Row productRow = null;
	private String m_columnName = null;
	Checkbox cb_h = new Checkbox();
	private String task_egg = "";
	private String flock_h = "";

	// =======================
	private MbPartnerTerms m_doc = null;
	String type ="";
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpReceivePanel = new Groupbox();
	Panel parameterPanel = new Panel();
	private Label trxDateLabel = new Label("Account Date");
	private WDateEditor trxDateField = new WDateEditor();
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	ArrayList getrecordLineList = new ArrayList();

	private Groupbox grpSelectProd1 = new Groupbox();
	Panel assignedEmpListPanel = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow = null;

	private Label poLabel = new Label("Document No");
	private Label poField = new Label();
	
	private Label TypeLabel = new Label("Type");
	private Label TypeField = new Label();

	/**
	 * Layout
	 * 
	 * @throws Exception
	 */
	private void init() throws Exception {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			createMainPanel();
			createSelectionPanel();

			viewRecordLine();

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	} // init

	private ArrayList getDiscountHistory(int head_ID) {
		ArrayList data = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select distinct customer_ID, territory_ID, startdate, RecordType, enddate "
				//+ ",T_bPartner_TermsLine_ID "
				// + " T_DiscountHistotyLine_ID "
				+ " from T_bPartner_TermsLine " + " where isactive = 'Y' "
				+ " and AD_Client_ID = " + AD_Client_ID
				+ " and T_bPartner_Terms_ID = " + head_ID;

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {

				Vector line = new Vector();

				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getTimestamp(3));
				line.add(rs.getString(4));
				line.add(0);
				line.add(rs.getTimestamp(5));
				data.add(line);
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

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList saveList = new ArrayList();
	Checkbox all = new Checkbox();
	
	private void viewRecordLine() {

		getrecordLineList.clear();
		getrecordLineList = getDiscountHistory(m_doc.get_ID());

		if (assignedEmpListPanel != null) {
			assignedEmpListPanel.getChildren().clear();
		}

		if (assignedEmpRow != null) {
			assignedEmpRow.getChildren().clear();
		}

		if (assignedEmpRows != null) {
			assignedEmpRows.getChildren().clear();
		}

		m_selectionList.clear();

		assignedEmpRow = assignedEmpRows.newRow();
		
		all.setEnabled(true);
		all.addActionListener(this);

		all.setText("Select All ");
		all.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(all, 1);

		Label t = new Label("Customer ");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t, 3);

		t = new Label("Territory ");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t, 2);

		t = new Label("Start Date");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t, 2);
		
		type = m_doc.getRecordType();
		
		if(type.contains("TC")) {
			t = new Label("End Date");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(t, 2);			
		}
		
		
		if(type.contains("TT")) {
			
			KeyNamePair[] salesOfficeKeyNamePair = getActivity();
			for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
				// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
				if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
					Label Activity = new Label(salesOfficeKeyNamePair[i].getName());
					Activity.setStyle("font-weight:bold");
					assignedEmpRow.appendCellChild(Activity, 1);

				}

			}
			/*
			Label Existing_Activity = new Label("Existing Trade Terms" );
			Existing_Activity.setStyle("font-weight:bold");
			//assignedEmpRow.appendCellChild(Existing_Activity, 1);
			
			Label Activity = new Label("Trade Terms");
			Activity.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(Activity, 1);
			*/
		}
		else if(type.contains("ET")) {
			
			KeyNamePair[] salesOfficeKeyNamePair = getActivity();
			for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
				// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
				if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
					Label Activity = new Label(salesOfficeKeyNamePair[i].getName());
					Activity.setStyle("font-weight:bold");
					assignedEmpRow.appendCellChild(Activity, 1);

				}

			}
			
			/*
			Label Existing_Activity = new Label("Existing Exclusivity" );
			Existing_Activity.setStyle("font-weight:bold");
			//assignedEmpRow.appendCellChild(Existing_Activity, 1);
			
			Label Activity = new Label("Exclusivity");
			Activity.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(Activity, 1);
			*/
		}
		else if(type.contains("CL")) {
			
			KeyNamePair[] salesOfficeKeyNamePair = getActivity();
			for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
				// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
				if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
					Label Activity = new Label(salesOfficeKeyNamePair[i].getName());
					Activity.setStyle("font-weight:bold");
					assignedEmpRow.appendCellChild(Activity, 1);

				}
			}
			
			/*
			Label Existing_Activity = new Label("Existing Credit Limit" );
			Existing_Activity.setStyle("font-weight:bold");
			//assignedEmpRow.appendCellChild(Existing_Activity, 1);
			
			Label Activity = new Label("Credit Limit");
			Activity.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(Activity, 1);
			*/
		}
		else if(type.contains("TC")) {
			
			KeyNamePair[] salesOfficeKeyNamePair = getActivity();
			for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
				// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
				if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
					Label Activity = new Label(salesOfficeKeyNamePair[i].getName());
					Activity.setStyle("font-weight:bold");
					assignedEmpRow.appendCellChild(Activity, 1);

				}
			}						
		}

		grpSelectProd1.setVisible(true);
		grpSelectProd1.appendChild(assignedEmpListPanel);
		assignedEmpListPanel.setStyle("position:absolute;overflow:auto");
		assignedEmpListPanel.appendChild(assignedEmpLayout);

		adddisplay(getrecordLineList);

	}

	private void adddisplay(ArrayList getrecordLineList) {

		saveList.clear();

		for (int i = 0; i < getrecordLineList.size(); i++) {

			Vector productLine = (Vector) getrecordLineList.get(i);

			int customer_ID = (Integer) productLine.get(0);
			int terr_ID = (Integer) productLine.get(1);
			Timestamp sdate = (Timestamp) productLine.get(2);
			Timestamp edate = (Timestamp) productLine.get(5);
			//int discounttype_ID = (Integer) productLine.get(3);

			// int line_ID = (Integer) getrecordLineList.get(i);
			// X_T_DiscountHistotyLine rline = new X_T_DiscountHistotyLine(Env.getCtx(),
			// line_ID, null);

			Vector<Object> line = new Vector<Object>();

			assignedEmpRow = assignedEmpRows.newRow();
			Checkbox db = new Checkbox();
			db.setSelected(true);
			db.setEnabled(true);
			db.addActionListener(this);
			m_selectionList.add(db);
			assignedEmpRow.appendCellChild(db, 1);

			int supervisorID = customer_ID;
			MBPartner terrOff = new MBPartner(Env.getCtx(), supervisorID, null);
			Label terrOfficer = new Label(terrOff.getValue() + "-" + terrOff.getName());
			assignedEmpRow.appendCellChild(terrOfficer, 3);
			line.add(supervisorID);

			int territoryID = terr_ID;
			X_C_SalesRegion region = new X_C_SalesRegion(Env.getCtx(), territoryID, null);
			Label terr = new Label(region.getName());
			assignedEmpRow.appendCellChild(terr, 2);

			WDateEditor dateStartField_1 = new WDateEditor();
			assignedEmpRow.appendCellChild(dateStartField_1.getComponent(), 2);
			line.add(dateStartField_1);
			dateStartField_1.setValue(sdate);
			dateStartField_1.setReadWrite(false);

			WDateEditor dateStartField_2 = new WDateEditor();
			// assignedEmpRow.appendCellChild(dateStartField_2.getComponent(), 2);
			line.add(dateStartField_2);
			// dateStartField_2.setValue(endDate.getValue());
			
			if(type.contains("TC")) {
				 assignedEmpRow.appendCellChild(dateStartField_2.getComponent(), 2);
				 dateStartField_2.setValue(edate);
				 dateStartField_2.setReadWrite(false);
			}

			line.add(territoryID);

			// assignedEmpRow.appendCellChild(History,2);

			/*
			Listbox treadtermsField = new Listbox();
			KeyNamePair[] discountTypeKeyNamePair = getTreadTerms();
			treadtermsField.setRows(1);
			treadtermsField.setMold("select");
			//treadtermsField.setWidth("190px");

			for (int j = 0; j < discountTypeKeyNamePair.length; j++) {
				treadtermsField.appendItem(discountTypeKeyNamePair[j].getName(), discountTypeKeyNamePair[j]);
			}
			line.add(treadtermsField);
			
			Checkbox exclusivityField = new Checkbox();
			line.add(exclusivityField);
			
			WNumberEditor CrLmtField = new WNumberEditor();
			line.add(CrLmtField);
			
			*/
											
			if(type.contains("TT")) {
				
				
				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

				
						Listbox treadtermsField = new Listbox();
						KeyNamePair[] discountTypeKeyNamePair = getTreadTerms();
						treadtermsField.setRows(1);
						treadtermsField.setMold("select");
						//treadtermsField.setWidth("190px");

						for (int p = 0; p < discountTypeKeyNamePair.length; p++) {
							treadtermsField.appendItem(discountTypeKeyNamePair[p].getName(), discountTypeKeyNamePair[p]);
						}
						line.add(treadtermsField);
						
						String heldup_history = getHeldUP(supervisorID, null,
							territoryID, m_doc.get_ID(), salesOfficeKeyNamePair[j].getKey());
								Label History = new Label(heldup_history);
								History.setStyle("font-weight:bold");
								//assignedEmpRow.appendCellChild(History.rightAlign(), 1);
								treadtermsField.removeAllItems();
								for (int k = 0; k < discountTypeKeyNamePair.length; k++) {
						treadtermsField.appendItem(discountTypeKeyNamePair[k].getName(), discountTypeKeyNamePair[k]);
						if(discountTypeKeyNamePair[k].getName().equals(heldup_history)) {
							treadtermsField.setSelectedIndex(k);						
						}
					}
				
					assignedEmpRow.appendCellChild(treadtermsField, 1);
					
					}
				}

				//Listbox testQty = (Listbox) productLine.get(4);
				//treadtermsField.setSelectedIndex(testQty.getSelectedIndex());
				
			}
			else if(type.contains("ET")) {
				
				
				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

						Checkbox exclusivityField = new Checkbox();
						line.add(exclusivityField);
						
						
					String heldup_history = getHeldUP(supervisorID, null,
							territoryID, m_doc.get_ID(),salesOfficeKeyNamePair[j].getKey());
					Label History = new Label(heldup_history);
					History.setStyle("font-weight:bold");
					//assignedEmpRow.appendCellChild(History.rightAlign(), 1);
					
					assignedEmpRow.appendCellChild(exclusivityField, 1);
	
					if(heldup_history.equals("Y")) {
						exclusivityField.setSelected(true);
					}else {
						exclusivityField.setSelected(false);
					}
					}
				}
				
				//Checkbox testQty = (Checkbox) productLine.get(5);
				//exclusivityField.setSelected(testQty.isSelected());
			}
			else if(type.contains("CL")) {
				
				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

					//WNumberEditor CrLmtField = new WNumberEditor();
					WNumberEditor CrLmtField = new WNumberEditor("CrLmtField", false, false, false,DisplayType.Integer, "CrLmtField");

					line.add(CrLmtField);
					
				
					String heldup_history = getHeldUP(supervisorID, null,
							territoryID, m_doc.get_ID(), salesOfficeKeyNamePair[j].getKey());
					Label History = new Label(heldup_history);
					History.setStyle("font-weight:bold");
					//assignedEmpRow.appendCellChild(History.rightAlign(), 1);
										
					CrLmtField.setValue(new BigDecimal(heldup_history));
					assignedEmpRow.appendCellChild(CrLmtField.getComponent(), 1);
					}
				}

				//WNumberEditor testQty = (WNumberEditor) productLine.get(6);
				//CrLmtField.setValue(testQty.getValue());
				
			}	
			else if(type.contains("TC")) {
				
				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

				//	WNumberEditor CrLmtField = new WNumberEditor();
					WNumberEditor CrLmtField = new WNumberEditor("CrLmtField", false, false, false,DisplayType.Integer, "CrLmtField");

					line.add(CrLmtField);
					
				
					String heldup_history = getHeldUP(supervisorID, null,
							territoryID, m_doc.get_ID(), salesOfficeKeyNamePair[j].getKey());
					Label History = new Label(heldup_history);
					History.setStyle("font-weight:bold");
					//assignedEmpRow.appendCellChild(History.rightAlign(), 1);
										
					CrLmtField.setValue(new BigDecimal(heldup_history));
					assignedEmpRow.appendCellChild(CrLmtField.getComponent(), 1);
					}
				}

				//WNumberEditor testQty = (WNumberEditor) productLine.get(6);
				//CrLmtField.setValue(testQty.getValue());
				
			}	
			saveList.add(line);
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
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		Rows rows = null;
		Row row1 = null;

		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		// MDiscountHistoty doc = new MDiscountHistoty(Env.getCtx(),m_doc.get_ID(),
		// null);
		row1.appendCellChild(poLabel, 1);
		row1.appendCellChild(poField, 2);
		poField.setValue(m_doc.getDocumentNo());
		
		row1.appendCellChild(TypeLabel, 1);
		row1.appendCellChild(TypeField, 2);
		
		String sql = "select lst.ad_ref_list_ID " + 
				"from ad_ref_list lst \n" + 
				" join ad_reference ref on(lst.ad_reference_ID = ref.ad_reference_ID)\n" + 
				" where ref.name='Partner Terms' and lst.isactive ='Y' "
				+ " and lst.value='"+m_doc.getRecordType()+"' "
				+"";
		int rec_ID = DB.getSQLValue(null, sql);
		
		if(rec_ID > 0) {
			MRefList rflst = new MRefList(Env.getCtx(), rec_ID, null);
			TypeField.setValue(rflst.getName());
		}	


		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private void createMainPanel() {
		this.getChildren().clear();

		Caption c1 = new Caption("PO");
		// grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);

		grpSelectProd1.setStyle("height:40%; width:100%; position:absolute; background:#FDF5E6 ;overflow:auto");
		this.appendChild(grpSelectProd1);

		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Dyanmic Init.
	 * 
	 * @return true if initialized
	 */
	private boolean initAttributes() {

		return true;
	} // initAttribute

	/**
	 * dispose
	 */
	public void dispose() {
		Env.clearWinContext(m_WindowNo);
		this.detach();
	} // dispose

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {

			save();
			dispose();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
		}else if (source == all) {
			
			for (int i = 0; i < m_selectionList.size(); i++) {
				Checkbox db = (Checkbox) m_selectionList.get(i);
				db.setSelected(isSelectionSelected(source));
			}			
		}
	} // actionPerformed

	Trx trx = null;
	boolean isSave = false;
	private String info = "";

	private void save() {

		int count = 0;
		Boolean IsCommit = true;
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("DiscountReqUpdate"), true);
			trx.start();

			// ============by ayesha
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, this, info + "<br>" + "Data Not Save");
				return;
			}
			// end

			if (trx.isActive()) {

				for (int i = 0; i < m_selectionList.size() && IsCommit; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						
						Vector productLine = (Vector) getrecordLineList.get(i);
						
						int customer_ID = (Integer) productLine.get(0);
						int terr_ID = (Integer) productLine.get(1);
						Timestamp sdate = (Timestamp) productLine.get(2);
						//int discounttype_ID = (Integer) productLine.get(3);
						int linerec_ID = (Integer) productLine.get(4);
						
					//	X_T_bPartner_TermsLine  historyLine = new X_T_bPartner_TermsLine( Env.getCtx(), linerec_ID, get_TrxName());


						Vector updatedLine = (Vector) saveList.get(i);

						
						if(type.contains("TT")) {
							
							
							int index = 0;
							int p_C_Activity_ID = 0;
							KeyNamePair[] salesOfficeKeyNamePair = getActivity();
							for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
								if (salesOfficeKeyNamePair[j].getName() != null
										&& salesOfficeKeyNamePair[j].getName() != "") {
									if (salesOfficeKeyNamePair[j].getKey() > 0) {
										p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
										index = index + 1;
										
										
										Listbox categoryField = (Listbox) updatedLine.get(index + 3);
										
										ListItem listRegion = categoryField.getSelectedItem();
										Object salesOfficeFieldValue = null;
										KeyNamePair salesOfficeFieldKeyNamePair = null;
										int record_ID =0;
										if (listRegion != null) {
											salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
											salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
											record_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
										}
										if(record_ID > 0) {
											
											String key = customer_ID + "_" + terr_ID + "_" + m_doc.get_ID() + "_" + p_C_Activity_ID;
											
											if(ctdwiseMap.containsKey(key)) {
												
												int historyLine_ID = (Integer)ctdwiseMap.get(key);
												X_T_bPartner_TermsLine  historyLine = new X_T_bPartner_TermsLine( Env.getCtx(), historyLine_ID, get_TrxName());
												MRefList rflst2 = new MRefList(Env.getCtx(), record_ID, null);
												historyLine.setTreadTerms(rflst2.getValue());
												
												if (!historyLine.save()) {
													IsCommit = false;
												} else {
													count = count + 1;
												}
											}else {
												IsCommit= false;
											}
										}	else {
											//IsCommit= false;
											String key = customer_ID + "_" + terr_ID + "_" + m_doc.get_ID() + "_" + p_C_Activity_ID;
											
											if(ctdwiseMap.containsKey(key)) {
												
												int historyLine_ID = (Integer)ctdwiseMap.get(key);
												X_T_bPartner_TermsLine  historyLine = new X_T_bPartner_TermsLine( Env.getCtx(), historyLine_ID, get_TrxName());
												MRefList rflst2 = new MRefList(Env.getCtx(), record_ID, null);
												historyLine.setTreadTerms("N/A");
												
												if (!historyLine.save()) {
													IsCommit = false;
												} else {
													count = count + 1;
												}
											}else {
												IsCommit= false;
											}
											
										}
										
									}
								}
							}
											
							
						}
						else if(type.contains("ET")) {
							
							int index = 0;
							int p_C_Activity_ID = 0;
							KeyNamePair[] salesOfficeKeyNamePair = getActivity();
							for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
								if (salesOfficeKeyNamePair[j].getName() != null
										&& salesOfficeKeyNamePair[j].getName() != "") {
									if (salesOfficeKeyNamePair[j].getKey() > 0) {
										p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
										index = index + 1;
										
										
										Checkbox testQty = (Checkbox)  updatedLine.get(index + 3);

										String key = customer_ID + "_" + terr_ID + "_" + m_doc.get_ID() + "_" + p_C_Activity_ID;
											
											if(ctdwiseMap.containsKey(key)) {
												
												int historyLine_ID = (Integer)ctdwiseMap.get(key);
												X_T_bPartner_TermsLine  historyLine = new X_T_bPartner_TermsLine( Env.getCtx(), historyLine_ID, get_TrxName());
												historyLine.setExclucivity(isSelectionSelected(testQty));		
												if (!historyLine.save()) {
													IsCommit = false;
												} else {
													count = count + 1;
												}
											}else {
												IsCommit= false;
											}
										
										
									}
								}
							}
											
							
						
													
						}
						else if(type.contains("CL")) {
							

							
							int index = 0;
							int p_C_Activity_ID = 0;
							KeyNamePair[] salesOfficeKeyNamePair = getActivity();
							for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
								if (salesOfficeKeyNamePair[j].getName() != null
										&& salesOfficeKeyNamePair[j].getName() != "") {
									if (salesOfficeKeyNamePair[j].getKey() > 0) {
										p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
										index = index + 1;
										
										WNumberEditor testQty = (WNumberEditor)  updatedLine.get(index + 3);

										String key = customer_ID + "_" + terr_ID + "_" + m_doc.get_ID() + "_" + p_C_Activity_ID;
											
											if(ctdwiseMap.containsKey(key)) {
												
												int historyLine_ID = (Integer)ctdwiseMap.get(key);
												X_T_bPartner_TermsLine  historyLine = new X_T_bPartner_TermsLine( Env.getCtx(), historyLine_ID, get_TrxName());
												historyLine.setCreditAmount( (BigDecimal) testQty.getValue());								
												if (!historyLine.save()) {
													IsCommit = false;
												} else {
													count = count + 1;
												}
											}else {
												IsCommit= false;
											}
										
										
									}
								}
							}						
						}						
						else if(type.contains("TC")) {
														
							int index = 0;
							int p_C_Activity_ID = 0;
							KeyNamePair[] salesOfficeKeyNamePair = getActivity();
							for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
								if (salesOfficeKeyNamePair[j].getName() != null
										&& salesOfficeKeyNamePair[j].getName() != "") {
									if (salesOfficeKeyNamePair[j].getKey() > 0) {
										p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
										index = index + 1;
										
										WNumberEditor testQty = (WNumberEditor)  updatedLine.get(index + 3);

										String key = customer_ID + "_" + terr_ID + "_" + m_doc.get_ID() + "_" + p_C_Activity_ID;
											
											if(ctdwiseMap.containsKey(key)) {
												
												int historyLine_ID = (Integer)ctdwiseMap.get(key);
												X_T_bPartner_TermsLine  historyLine = new X_T_bPartner_TermsLine( Env.getCtx(), historyLine_ID, get_TrxName());
												historyLine.setCreditAmount( (BigDecimal) testQty.getValue());								
												if (!historyLine.save()) {
													IsCommit = false;
												} else {
													count = count + 1;
												}
											}else {
												IsCommit= false;
											}
										
										
									}
								}
							}						
						}
					}
				}
				
				if (IsCommit == true) {
					trx.commit();
					info = info + "Updated Successfully record " + m_doc.getDocumentNo();
					FDialog.info(m_WindowNo, this, "Message", info);
					//SessionManager.getAppDesktop().closeActiveWindow();
					saveList.clear();					
					m_selectionList.clear();
				} else {

					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = "Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, this, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}
			} else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				// System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to
				// Active.Please try again.");
				isSave = false;
				IsCommit = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, this, "info", info);
			}
		} catch (Exception e) {
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			info = info + "<br><font color=red>Error: Document Not Saved. Please try again.</font>" + e.getMessage();

		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}

	}

	/**
	 * Value Changed
	 * 
	 * @return true if changed
	 */
	public boolean isChanged() {
		return m_changed;
	} // isChanged

	public Vector getList() {
		return Info; // lineMap;
	}

	private KeyNamePair[] getSalesActivity() {

		String sql = "" + " select T_Salesactivity_ID,name from T_Salesactivity   " + " where AD_Client_ID = 1000000"
				+ " Order by Sequence";
		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	HashMap ctdwiseMap = new HashMap();



	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub

		String name = e.getPropertyName();
		Object value1 = e.getOldValue();
		Object value = e.getNewValue();
		System.out.println(e.getNewValue());

	}

	private String m_trxName = null;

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

	
	private String getHeldUP(int Customer, MRefList rflst, int territoryID
			, int head_ID, int act_ID) {
		String history = null;
		
		String key = Customer + "_" + territoryID + "_" + head_ID + "_" + act_ID;
		
		if(type.contains("TT")) {
			 
			String sql = "" + " select treadterms, t_bpartner_termsline_ID "
					// + " string_agg(activity.name || ':' || amount ,',') "
							+ " from " + " t_bpartner_termsline hline "
							//+ " join T_Salesactivity activity on activity.T_Salesactivity_id = hline.T_Salesactivity_id "
							+ " where  C_Bpartner_ID = " + Customer
						//	+ " and startdate = (select max(startdate) from t_bpartner_termsline  "
						//	+ "where  C_Bpartner_ID = " + Customer
						//	+ " and recordtype ='"+type+"' "
						//	+ " and (enddate is null or (now() between startdate and enddate)) )"
							+ " and (enddate is null or (now() between startdate and enddate))" 
							+ " and hline.recordtype ='"+type+"' "
							+" and hline.C_Activity_ID = "+act_ID
							+ "  and hline.T_bPartner_Terms_ID = " + head_ID 
							//+ "  and hline.territory_id = " + territoryID 
					 ;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
					ctdwiseMap.put(key, rs.getInt(2));
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		else if(type.contains("ET")) {
			String sql = "" + " select exclucivity , t_bpartner_termsline_ID"
					// + " string_agg(activity.name || ':' || amount ,',') "
							+ " from " + " t_bpartner_termsline hline "
							//+ " join T_Salesactivity activity on activity.T_Salesactivity_id = hline.T_Salesactivity_id "
							+ " where  C_Bpartner_ID = " + Customer
						//	+ " and startdate = (select max(startdate) from t_bpartner_termsline  "
						//	+ "where  C_Bpartner_ID = " + Customer
						//	+ " and recordtype ='"+type+"' "
						//	+ " and (enddate is null or (now() between startdate and enddate)) )"
							+ " and (enddate is null or (now() between startdate and enddate))" 
							+ " and hline.recordtype ='"+type+"'  "
							+" and hline.C_Activity_ID = "+act_ID
							+ "  and hline.T_bPartner_Terms_ID = " + head_ID 
									//+ " and hline.territory_id = " + territoryID 
					 ;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
					ctdwiseMap.put(key, rs.getInt(2));
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		else if(type.contains("CL")) {
			String sql = "" + " select coalesce(creditamount,0) , t_bpartner_termsline_ID"
					// + " string_agg(activity.name || ':' || amount ,',') "
							+ " from " + " t_bpartner_termsline hline "
							//+ " join T_Salesactivity activity on activity.T_Salesactivity_id = hline.T_Salesactivity_id "
							+ " where  C_Bpartner_ID = " + Customer
						//	+ " and startdate = (select max(startdate) from t_bpartner_termsline  "
						//	+ "where  C_Bpartner_ID = " + Customer
						//	+ " and recordtype ='"+type+"' "
						//	+ " and (enddate is null or (now() between startdate and enddate)) )"
							+ " and (enddate is null or (now() between startdate and enddate))" 
							+ " and hline.recordtype ='"+type+"'  "
							+" and hline.C_Activity_ID = "+act_ID
							+ "  and hline.T_bPartner_Terms_ID = " + head_ID 
								//	+ " and hline.territory_id = " + territoryID 
					 ;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
					ctdwiseMap.put(key, rs.getInt(2));
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		else if(type.contains("TC")) {
			String sql = "" + " select coalesce(creditamount,0) , t_bpartner_termsline_ID"
					// + " string_agg(activity.name || ':' || amount ,',') "
							+ " from " + " t_bpartner_termsline hline "
							//+ " join T_Salesactivity activity on activity.T_Salesactivity_id = hline.T_Salesactivity_id "
							+ " where  C_Bpartner_ID = " + Customer
						//	+ " and startdate = (select max(startdate) from t_bpartner_termsline  "
						//	+ "where  C_Bpartner_ID = " + Customer
						//	+ " and recordtype ='"+type+"' "
						//	+ " and (enddate is null or (now() between startdate and enddate)) )"
							+ " and (enddate is null or (now() between startdate and enddate))" 
							+ " and hline.recordtype ='"+type+"'  "
							+" and hline.C_Activity_ID = "+act_ID
							+ "  and hline.T_bPartner_Terms_ID = " + head_ID 
									//+ " and hline.territory_id = " + territoryID 
					 ;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
					ctdwiseMap.put(key, rs.getInt(2));
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		
		return history;
	}
	
	private KeyNamePair[] getTreadTerms() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select lst.ad_ref_list_ID , lst.name\n" + 
				"from ad_ref_list lst \n" + 
				" join ad_reference ref on(lst.ad_reference_ID = ref.ad_reference_ID)\n" + 
				" where ref.name='Trade Terms' and lst.name != 'N/A' "
				+" order by name";
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getActivity() {

		/*
		String sql = "" + " select c_activity_id,name from c_activity   "
				+ " where name like 'Broiler' or name like '%Cattle%'" + " or name like 'Fish%'" + " Order by name";
		*/
		String sql = "" + " select c_activity_id,name from c_activity   " + " where "
				+ " (name like '%Feed' or name like '%Cattle%'"
				// + " or name like 'Fish%' "
				+ " or name like '%Duck%' )" + " and Description like '%.%'      " + " Order by Description ";
		
		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}
	
} // WAddStatistics
