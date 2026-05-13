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
import org.sysnova.model.MDiscountHeldUp;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MUser;
import org.compiere.model.X_C_SalesRegion;
import org.sysnova.model.X_M_DiscountType;
import org.sysnova.model.X_T_CustomerAssignment;
import org.sysnova.model.X_T_DiscountHeldUpLine;
//import org.compiere.model.X_T_DiscountHeldUpLine;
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
import org.sysnova.model.MHREmployee;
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

public class WRequisitionMailUser extends Window implements EventListener, ValueChangeListener {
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

	public WRequisitionMailUser(int WindowNo, String Key, Vector lmap) {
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

	public WRequisitionMailUser(int WindowNo, int AD_User_ID) {
		super();
		this.setTitle("Withholding Request");
		this.setAttribute("modal", Boolean.TRUE);
		this.setBorder("normal");
		this.setWidth("90%");
		this.setHeight("75%");
		this.setSizable(true);
		log.config("stats");

		m_WindowNo = WindowNo;
		m_AD_User_ID = AD_User_ID;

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
	private MDiscountHeldUp m_doc = null;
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

	private Label poLabel = new Label("Department");
	private Label poField = new Label();
	
	private int m_AD_User_ID = 0;
	private int m_dept_ID= 0;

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

	private ArrayList getMailUserList(int dept_ID) {

		ArrayList data = new ArrayList ();
		
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		MUser fwusr=new MUser(Env.getCtx(),m_AD_User_ID,null);
		sql = new StringBuffer("");
		sql.append("Select emp.hr_employee_ID, org.name as org,  emp.value as id, emp.name as name , job.name as desig"
				+ ",emp.C_Bpartner_ID       "
				+ " from"
				+ " hr_employee as emp"
				+ " left join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)"
				+ " left join ad_org as org on (org.ad_org_id = emp.ad_org_id)"
				+ " left join hr_job as job on (job.hr_job_id = emp.hr_job_id)"
				+ " where  dept.hr_department_id  in "
				+ "( WITH RECURSIVE included_department(hr_department_id, hr_department_parent_id) AS (\n"
				+ "    SELECT hr_department_id, hr_department_parent_id FROM hr_department WHERE hr_department_id =   \n"+dept_ID
				+ "    UNION\n"
				+ "    SELECT hrd.hr_department_id, hrd.hr_department_parent_id\n"
				+ "    FROM included_department incd, hr_department hrd\n"
				+ "    WHERE incd.hr_department_id = hrd.hr_department_parent_id)\n"
				+ "SELECT hr_department_id\n"
				+ "FROM included_department)"
				+ " and emp.isactive = 'Y'"
				+ " order by name ");
		
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"
				+ sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				line.add(rs.getInt(6));
				
				data.add(line);
				
			} 
		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}
		
		return data;	
	}

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList saveList = new ArrayList();
	Checkbox all = new Checkbox();
	
	private void viewRecordLine() {

		getrecordLineList.clear();
		getrecordLineList = getMailUserList(m_dept_ID);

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
		saveList.clear();

		assignedEmpRow = assignedEmpRows.newRow();
		
		all.setEnabled(true);
		all.addActionListener(this);

		all.setText("Select All ");
		all.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(all, 1);

		Label t = new Label("Employee ");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t, 3);

		t = new Label("Organization ");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t, 2);

		t = new Label("Designation");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t, 2);
		

		grpSelectProd1.setVisible(true);
		grpSelectProd1.appendChild(assignedEmpListPanel);
		assignedEmpListPanel.setStyle("position:absolute;overflow:auto");
		assignedEmpListPanel.appendChild(assignedEmpLayout);

		
		adddisplay(getrecordLineList);

	}

	private void adddisplay(ArrayList getrecordLineList) {

		for (int i = 0; i < getrecordLineList.size(); i++) {

			Vector productLine = (Vector) getrecordLineList.get(i);

			int employee_ID = (Integer) productLine.get(0);
			String orgName = ""+productLine.get(1);
			String empName   =""+productLine.get(2)+"_"+""+productLine.get(3);
			String desg = ""+productLine.get(4);

			Vector<Object> line = new Vector<Object>();

			assignedEmpRow = assignedEmpRows.newRow();
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.addActionListener(this);
			m_selectionList.add(db);
			assignedEmpRow.appendCellChild(db, 1);

			String aa="";
			
			MHREmployee   emp = new MHREmployee(Env.getCtx(), employee_ID, null);
			aa=emp.getValue() + "-" + emp.getName();
			
			Label t = new Label(aa);
			assignedEmpRow.appendCellChild(t, 3);

			aa=""+orgName;
			t = new Label(aa);
			assignedEmpRow.appendCellChild(t, 2);
						
			aa=""+desg;
			t = new Label(aa);
			assignedEmpRow.appendCellChild(t, 2);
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

		// MDiscountHeldUp doc = new MDiscountHeldUp(Env.getCtx(),m_doc.get_ID(),
		// null);
		row1.appendCellChild(poLabel, 1);
		row1.appendCellChild(poField, 2);
		poField.setValue(getdept(m_AD_User_ID));

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private String getdept(int m_AD_User_ID) {
		
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		MUser fwusr=new MUser(Env.getCtx(),m_AD_User_ID,null);
		sql = new StringBuffer("");
		sql.append("Select"
				+ " dept.name as dept,org.name as org,emp.startdate as doj,"
				+ " job.name as desig,emp.value as id,emp.ad_org_id"
				+ ", dept.hr_department_id "
				+ " from"
				+ " hr_employee as emp"
				+ " left join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)"
				+ " left join ad_org as org on (org.ad_org_id = emp.ad_org_id)"
				+ " left join hr_job as job on (job.hr_job_id = emp.hr_job_id)"
				+ " where" + " emp.C_Bpartner_ID = " + fwusr.getC_BPartner_ID()
				+ " and emp.isactive = 'Y'");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"
				+ sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				m_dept_ID = rs.getInt(7);
				return rs.getString(1);
				
			} else {
				FDialog.error(m_WindowNo, this, "Warning", "No Employee Found");
				return "";
			}
		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}
		
		return "";
	}

	private void createMainPanel() {
		this.getChildren().clear();

		Caption c1 = new Caption("PO");
		// grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);

		grpSelectProd1.setStyle("height:50%; width:100%; position:absolute; background:#FDF5E6 ;overflow:auto");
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
		
		for (int i = 0; i < m_selectionList.size(); i++) {
			if( isSelectionSelected(m_selectionList.get(i))) {
				Vector productLine = (Vector) getrecordLineList.get(i);
				saveList.add(productLine);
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

	public ArrayList getList() {
		return saveList; // lineMap;
	}

	private KeyNamePair[] getSalesActivity() {

		String sql = "" + " select T_Salesactivity_ID,name from T_Salesactivity   " + " where AD_Client_ID = 1000000"
				+ " Order by name";
		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	HashMap ctdwiseMap = new HashMap();

	private BigDecimal getHeldUP(int Customer, int C_Activity_ID, int territoryID, int M_DiscountType_ID) {

		BigDecimal history = Env.ZERO;

		String key = Customer + "_" + territoryID + "_" + M_DiscountType_ID + "_" + C_Activity_ID;

		String sql = "" + " select COALESCE(amount,0), hline.T_DiscountHeldUpLine_ID "
		// + " string_agg(activity.name || ':' || amount ,',') "
				+ " from " + " T_DiscountHeldUpLine hline "
				+ " join T_Salesactivity activity on activity.T_Salesactivity_id = hline.T_Salesactivity_id "
				+ " where  C_Bpartner_ID = " + Customer
				+ " and startdate = (select max(startdate) from T_DiscountHeldUpLine  where  C_Bpartner_ID = " + Customer
				+ " and T_Salesactivity_id = activity.T_Salesactivity_id and m_discounttype_id=" + M_DiscountType_ID
				+ " and (enddate is null or (now() between startdate and enddate)) )"
				+ " and (enddate is null or (now() between startdate and enddate))" + " and hline.T_SalesActivity_ID = "
				+ C_Activity_ID 
			//	+ " and hline.territory_id = " + territoryID 
				+ " and hline.m_discounttype_id="
				+ M_DiscountType_ID + " and hline.T_DiscountHeldUp_ID =  " + m_doc.get_ID();
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				history = rs.getBigDecimal(1);
				ctdwiseMap.put(key, rs.getInt(2));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return history;
	}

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

} // WAddStatistics
