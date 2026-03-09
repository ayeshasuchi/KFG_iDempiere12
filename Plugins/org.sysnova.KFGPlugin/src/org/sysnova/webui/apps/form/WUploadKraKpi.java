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

/***********************************************************************
 * 																		*
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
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
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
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
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ReaderInputStream;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.X_T_KPIEmployee;
import org.compiere.model.X_T_KPIGoalAssessment;
import org.compiere.model.X_T_KPIKeyArea;
import org.compiere.process.ProcessInfo;
///import org.compiere.report.ReportStarter;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MHREmployee;
import org.eevolution.model.X_T_KPIBehaviour;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.exceptions.DBException;
import org.adempiere.model.MPromotionReward;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;

/*
 * by ayesha
 */
public class WUploadKraKpi extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WUploadKraKpi.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WBillPaymentAndAllocation";

	int orgID = 0;
	int m_C_BPartner_ID = 0;

	private String info = "";

	Grid productLayout = new Grid();

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	// =====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;

	private Label soLabel = new Label("Requisition No");
	private Label soField = new Label();

	private Label grandTotalLabel = new Label("Total");
	private Label grandTotalField = new Label();

	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();

	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();

	private Label soDateLabel = new Label("Requisition Date");
	private WDateEditor soDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;

	int C_Bank_Account_ID = 0;
	int C_Activity_ID = 0;
	int AD_TrxOrg_ID = 0;
	int C_Invoice_ID = 0;
	int C_Charge_ID = 0;
	int AD_Org_ID = 0;
	int C_BPartner_ID = 0;
	BigDecimal actualPayAmt = Env.ZERO;

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "";

	String sa;
	Textbox amnt = new Textbox();
	BigDecimal total = Env.ZERO;
	BigDecimal t = Env.ZERO;
	BigDecimal gt = Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");

	HashMap hm = new HashMap();
	int M_Requisition_ID = 0;
	private int m_WindowNo;
	ArrayList prevlineMap = new ArrayList();

	// ==================================
	private ArrayList shipQtyList = new ArrayList();

	/////////////////////////////////////////////////////////////
	private Label dateFromLabel = new Label("Date From");
	private WDateEditor dateFromField = new WDateEditor();

	private Label dateToLabel = new Label("Date To");
	private WDateEditor dateToField = new WDateEditor();

	Timestamp m_date1 = null;
	Timestamp m_date2 = null;

	private Button bFile = new Button();
	Label FileNameField = new Label("");
	/////////////////////////////////////////////////////////////

	public WUploadKraKpi(int window_no, Timestamp date1, Timestamp date2) {
		m_WindowNo = window_no;
		m_date1 = date1;
		m_date2 = date2;

		initForm();

		this.setHeight("30%");
		this.setWidth("35%");

		AEnv.showWindow(this);
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */

	protected void initForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			confirmPanel.addActionListener(Events.ON_CLICK, this);

			int StatusID = getStatusID();

			createMainPanel();
			createSelectionPanel();

			// addtotalpanel();

			// confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

		df.setMinimumFractionDigits(2);
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09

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
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		dateFromLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateFromLabel.rightAlign(), 2);
		row1.appendCellChild(dateFromField.getComponent(), 3);
		dateFromField.addValueChangeListener(this);

		dateToLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateToLabel.rightAlign(), 2);
		row1.appendCellChild(dateToField.getComponent(), 3);
		dateToField.addValueChangeListener(this);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		bFile.setLabel(Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		row1.appendCellChild(bFile, 10);

		if (m_date1 != null)
			dateFromField.setValue(m_date1);
		if (m_date2 != null)
			dateToField.setValue(m_date2);

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		// grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%;
		// overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Upload Goal Sheet");
		grpSelectionPanel.appendChild(c1);
		// this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("PO Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel
				.setStyle("height:70%; width:100%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		// this.appendChild(grptotalPanel);

		grpTotal.setStyle("height:8%;overflow:auto;position:absolute;width:99%;top:84%;");
		// this.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:30%;top:75%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	public void addOrderLine() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		totalAmt = Env.ZERO;

		Caption title2 = new Caption("PO Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendChild(t);

		t = new Label("PO No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("PO Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Vendor Code- Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("PO Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 2);

		t = new Label("PO Rate");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);
		t.setStyle("font-weight:bold;color:blue");

		t = new Label("MRN Qty");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 2);
		t.setStyle("font-weight:bold;color:blue");

	}

	private void addOrderLineDetail(int sl, int POLine_ID) {
		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);
		// m_selectionList.add(cb);
		// productColRow.appendChild(cb);

		Vector line = new Vector();

		MOrderLine pol = new MOrderLine(Env.getCtx(), POLine_ID, null);
		MOrder order = new MOrder(Env.getCtx(), pol.getC_Order_ID(), null);
		SimpleDateFormat dateFormat1 = new SimpleDateFormat("dd/MM/yyyy");
		String docDate = dateFormat1.format(order.getDateOrdered());
		MProduct mp = new MProduct(Env.getCtx(), pol.getM_Product_ID(), null);

		String aa = "";

		aa = "" + order.getDocumentNo();
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = docDate;
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = order.getC_BPartner().getValue() + "_" + order.getC_BPartner().getName();
		t = new Label(aa);
		productColRow.appendCellChild(t, 2);

		aa = String.valueOf(mp.getValue());
		productColRow.appendCellChild(new Label(aa), 2);

		aa = String.valueOf(mp.getName());
		productColRow.appendCellChild(new Label(aa), 3);

		MUOM uom = new MUOM(Env.getCtx(), mp.getC_UOM_ID(), null);
		aa = String.valueOf(uom.getUOMSymbol());
		t = new Label(aa);
		t.setStyle("text-align: center");
		productColRow.appendCellChild(t, 1);

		aa = "" + pol.getQtyOrdered().setScale(2, BigDecimal.ROUND_FLOOR);
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

		aa = "" + df.format(pol.getPriceEntered());
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

		BigDecimal amount = pol.getPriceEntered().multiply(pol.getQtyOrdered());
		aa = "" + df.format(amount);
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

		aa = "" + pol.getQtyDelivered().setScale(2, BigDecimal.ROUND_FLOOR);
		productColRow.appendCellChild(new Label(aa).rightAlign(), 2);

		totalAmt = totalAmt.add(amount);

	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	HashMap lineMap = new HashMap();

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group

			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton

		else if (source instanceof Label) {

		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			payment_isCheck();

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
			// SessionManager.getAppDesktop().closeActiveWindow();
		} else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());
			enableOK();
			// invalidate();
		}

	}

	String contractNo = "";
	String docstatus = "";
	int c_bpartner_ID = 0;
	Date datestart = null;
	Date datefinish = null;
	int c_Order_ID = 0;
	String approved = "";

	// actionPerformed

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	ArrayList dataList = new ArrayList();
	Checkbox print1 = new Checkbox();
	Checkbox print2 = new Checkbox();

	ArrayList KPIEmployeeDataList = new ArrayList();
	ArrayList KPIBehaviourDataList = new ArrayList();

	ArrayList emp_list = new ArrayList();
	HashMap empWgtMap = new HashMap();
	
	//int kpiEmp_ID=0;
	
	HashMap saveMap = new HashMap();
	ArrayList emplist_exist = new ArrayList();
	private void payment_isCheck() {
			
		Timestamp dateFrom = (Timestamp) dateFromField.getValue();
		Timestamp dateTo = (Timestamp) dateToField.getValue();

		if (dateFrom == null) {
			FDialog.error(m_WindowNo, this, "Error", " Select Date From ");
			return;
		}

		if (dateTo == null) {
			FDialog.error(m_WindowNo, this, "Error", " Select Date To ");
			return;
		}
		
		
		//============by ayesha date checking @27april2023	 @1yr 			

	    //====================== jul or jan checking
	    Calendar  calendarfrom = Calendar.getInstance();
	    calendarfrom.setTime(dateFrom);
	    int month =  calendarfrom.get(Calendar.MONTH);
	    month=month+1;
	    int fromYear =  calendarfrom.get(Calendar.YEAR);
	    int day = calendarfrom.get(Calendar.DAY_OF_MONTH);
	    
	    if(month == 1 || month == 7) {}
	    else {
	    	FDialog.error(m_WindowNo, this, "Error", "Enter correct date from. 1st Jul or 1st Jan");
			return;
	    }
	    
	    if(day != 1) {
	    	FDialog.error(m_WindowNo, this, "Error", "Enter correct date from. 1st Jul or 1st Jan");
			return;
	    }
    
	    //====================== 1 yr	    
	    Calendar calendarTo = Calendar.getInstance();
	    calendarTo.setTime(dateTo);
	    int tomonth =  calendarTo.get(Calendar.MONTH);
	    tomonth=tomonth+1;
	    int toYear =  calendarTo.get(Calendar.YEAR);
	    int dayTo = calendarTo.get(Calendar.DAY_OF_MONTH);
	    
	    if(month == 1) { // jan 	    	
		    
	    	if(fromYear != toYear) {
		    	FDialog.error(m_WindowNo, this, "Error", "Selected Time Period should be 1 year");
				return;
		    }
		    
		    if(tomonth != 12){ //Dec
		    	FDialog.error(m_WindowNo, this, "Error", "Selected Time Period should be 1 year");
				return;
		    }else {
		    	
		    	if(dayTo != 31) {
		    		FDialog.error(m_WindowNo, this, "Error", "Selected Time Period should be 1 year");
					return;
		    	}
		    }
	    }
	    
	    if(month == 7) { // jul 	    	
		   
	    	int nextYr = fromYear+1;
		    
	    	if(toYear != nextYr) {
		    	FDialog.error(m_WindowNo, this, "Error", "Selected Time Period should be 1 year");
				return;
		    }
		    
		    if(tomonth != 6){ //jan
		    	FDialog.error(m_WindowNo, this, "Error", "Selected Time Period should be 1 year");
				return;
		    }else {
		    	
		    	if(dayTo != 30) {
		    		FDialog.error(m_WindowNo, this, "Error", "Selected Time Period should be 1 year");
					return;
		    	}
		    }
	    }
	    
	    
	    //end 
	    
		//end

		String fileName = FileNameField.getValue();
		if (!fileName.endsWith(".csv")) {
			FDialog.error(m_WindowNo, this, "Error",
					//"File Should be in CSV Format.Please try to import a csv file with separator coma (,) separator.");
					"File Should be in CSV Format.Please try to import a csv file with separator bar ( | ) separator.");
			return;
		}
		
		String msg = "";
		SimpleDateFormat formatter = new SimpleDateFormat("dd MMMM yyyy");
		msg = msg + formatter.format(dateFrom) + " to " + formatter.format(dateTo);

		emp_list.clear();
		empWgtMap.clear();

		BigDecimal totalweight = Env.ZERO;
		int prevEmp_ID = 0;
		boolean issameEmp = true;
		
		saveMap.clear();
		emplist_exist.clear();
		
		for (int i = 1; i < line_list.size(); i++) { //without header

			String line = (String) line_list.get(i);
			String[] linesplit = line.split("\\|");

			String empCode = "";
			String kra = "";
			String kpi = "";
			String MeasurableCriteria = "";
			String Target = "";
			String Weight = "";

			int maxlength = linesplit.length;

			if (maxlength > 0) {
				System.out.println("linesplit " +linesplit[0]);
				empCode = linesplit[0];
				empCode =empCode.trim();
				
				String sql = "" + " 	Select coalesce(hr_employee_ID,0)  " + "	from " + " 		hr_employee  "
						+ " WHERE  value = '" + empCode + "'";

				int Employee_ID = DB.getSQLValue(null, sql); // getEmployee_ID(empCode);

				if (Employee_ID <= 0) {
					FDialog.error(m_WindowNo, this,"Employee not found in Employee table for Employee code : " + empCode);
					return;
				}
				
				if(!emplist_exist.contains(Employee_ID)) {
					emplist_exist.add(Employee_ID);
				}
				
				Weight = linesplit[5];

				BigDecimal weight = Env.ZERO;

				if (Weight != null && !Weight.equals("")) {
					String es = Weight.replaceAll(",", "");
					try {
						weight = new BigDecimal(es);
					} catch (Exception e1) {
						weight = Env.ZERO;
					}
				}
				
				

				if (empWgtMap.containsKey(Employee_ID)) {
					BigDecimal prevweight = (BigDecimal) empWgtMap.get(Employee_ID);
					BigDecimal newweight = prevweight.add(weight);
					empWgtMap.put(Employee_ID, newweight);
				} else {
					empWgtMap.put(Employee_ID, weight);
				}
				
				
				//kpiEmp_ID=0;
				ArrayList empKpi_List= getkraKpi_List(Employee_ID,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue());
				
				if(empKpi_List.size() > 0) {
					/* blocked for HR Arif Bhaiya @18May2024@
					FDialog.error(m_WindowNo, this, "Goal Sheet exists for Employee code : " + empCode);
					return;
					*/
				}
				
				Vector eline =  getEmpInfo(Employee_ID);
				emp_list.add(eline);
				
				kra= linesplit[1];
				kpi = linesplit[2];
				MeasurableCriteria = linesplit[3];
				Target = linesplit[4];	
				
				if(kra == null || kra == ""){
					FDialog.error(m_WindowNo, this, "Mandatory Field", "Give value for KRA to save for Employee code : " + empCode);
					return;
				}
				
				if(kpi == null || kpi == ""){
					FDialog.error(m_WindowNo, this, "Mandatory Field", "Give value for KPI to save for Employee code : " + empCode+" [ KRA : "+kra+" ]");
					return;
				}
				
				if(MeasurableCriteria == null || MeasurableCriteria == "")
				{	
					FDialog.error(m_WindowNo, this, "Mandatory Field", "Give value for measurable criteria of KPI : "+kpi+" [ KRA : "+kra+" ]");
					return;
				}
				if(Target == null || Target == "")
				{	
					FDialog.error(m_WindowNo, this, "Mandatory Field", "Give value for Target of KPI : "+kpi+" [ KRA : "+kra+" ]");
					return;
				}				
			}
		}

		Set entries = empWgtMap.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) {
			Map.Entry entry = (Map.Entry) it.next();
			int Employee_ID = Integer.valueOf("" + entry.getKey()).intValue();
			MHREmployee emp = new MHREmployee(Env.getCtx(), Employee_ID, null);
			BigDecimal totalWeight = (BigDecimal) empWgtMap.get(Employee_ID);

			if (totalWeight == null) {
				FDialog.error(m_WindowNo, this, "Total weightage must be 100 for Employee code : " + emp.getValue());
				return;
			}
			if (totalWeight.compareTo(Env.ONEHUNDRED) != 0) {
				FDialog.error(m_WindowNo, this, "Total weightage must be 100 for Employee code : " + emp.getValue());
				return;
			}
			
			
		}

		

		try {
			FDialog.ask(m_WindowNo, this, "", "Do you want to upload Goal Sheet " + "for the period (  " + msg + " ) ?",
					new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								try {
									cmd_save();
								} catch (Exception e) {
									// TODO: handle exception
								}
							}
						}

					});
		} catch (Exception e1) {

		}
	}

	private ArrayList getKPIBehaviour(Timestamp date1, Timestamp date2) {

		ArrayList data = new ArrayList();

		String sql = "Select beh.t_kpibehaviour_id  " + "from t_kpibehaviour as beh" + " WHERE trunc(beh.dateFrom) = '"
				+ date1 + "' and trunc(beh.dateto)= '" + date2 + "'" + " and beh.processed ='N' " + " ";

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

	private ArrayList getKPIEmployee(Timestamp date1, Timestamp date2) {

		ArrayList data = new ArrayList();

		String sql = " Select emp.T_KPIEmployee_ID " + " from 	T_KPIEmployee emp " + " where trunc(dateFrom) = '"
				+ date1 + "' and trunc(dateto)='" + date2 + "'" + " and processed ='N' ";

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

	private void cmd_save() {
		Boolean IsCommit = true;
		
		ArrayList ratingExists = new ArrayList();
		//delete
		for (int j =0; j< emplist_exist.size() && IsCommit ; j++) {
			int hr_employee_id = (Integer) emplist_exist.get(j);
			boolean isratingexists  = getkraKpi_Listrating(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue(), null);
				
			if(isratingexists) {
				ratingExists.add(hr_employee_id);
			}											
		}
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("WUploadKRAKPI"), true);
			System.out.println("WCloseKRAKPI.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());

				//////////////////////////////////////////////////////////////
				Timestamp dateFrom = (Timestamp) dateFromField.getValue();
				Timestamp dateTo = (Timestamp) dateToField.getValue();

				//delete
				for (int j =0; j< emplist_exist.size() && IsCommit ; j++) {
					int hr_employee_id = (Integer) emplist_exist.get(j);
					MHREmployee emp=new MHREmployee(Env.getCtx(),hr_employee_id, get_TrxName());
					int T_KPIEmployee_ID = getT_KPIEmployee_ID(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue(), get_TrxName());
					
					if(T_KPIEmployee_ID > 0) {
							
						if(ratingExists.contains(hr_employee_id))
							continue;
						
						boolean isdelete = deleteExisting(hr_employee_id,dateFrom,dateTo);
						
						if(!isdelete) {
							IsCommit = false;
							info = info + "not deleted. "+emp.getValue();				
						}
					}					
				}
			
				//
				for (int i = 1; i < line_list.size() && IsCommit ; i++) { //without header

					String line = (String) line_list.get(i);
					String[] linesplit = line.split("\\|");

					String empCode = "";
					String kra = "";
					String kpi = "";
					String MeasurableCriteria = "";
					String Target = "";
					String Weight = "";

					int maxlength = linesplit.length;

					if (maxlength > 0) {

						empCode = linesplit[0];
						kra= linesplit[1];
						kpi = linesplit[2];
						MeasurableCriteria = linesplit[3];
						Target = linesplit[4];
						Weight = linesplit[5];
						
						kra =kra.trim();
						kpi =kpi.trim();
						MeasurableCriteria =MeasurableCriteria.trim();
						Target =Target.trim();

						BigDecimal weight = Env.ZERO;

						if (Weight != null && !Weight.equals("")) {
							String es = Weight.replaceAll(",", "");
							try {
								weight = new BigDecimal(es);
							} catch (Exception e1) {
								weight = Env.ZERO;
							}
						}
						
						Vector eline = (Vector) emp_list.get(i-1);
						int hr_employee_id = (Integer) eline.get(0);
						int hr_job_id = (Integer) eline.get(1);
						int hr_department_id = (Integer) eline.get(2);
						BigDecimal totalWt = (BigDecimal) empWgtMap.get(hr_employee_id);

						X_T_KPIEmployee kpiEmp = null;
								
						System.out.println("empCode " +empCode);
						int T_KPIEmployee_ID = getT_KPIEmployee_ID(hr_employee_id,(Timestamp)dateFromField.getValue(),(Timestamp)dateToField.getValue(), get_TrxName());
											
						if(ratingExists.contains(hr_employee_id))
							continue;
						
						if(T_KPIEmployee_ID <= 0) {
							kpiEmp=new X_T_KPIEmployee(Env.getCtx(),T_KPIEmployee_ID, get_TrxName());
		  					MHREmployee emp=new MHREmployee(Env.getCtx(),hr_employee_id, get_TrxName());
		  					
		  					kpiEmp.setAD_Org_ID(emp.getAD_Org_ID());
		  					kpiEmp.setHR_Employee_ID(hr_employee_id);
		  					kpiEmp.setValue(emp.getValue());
		  					kpiEmp.setHR_Department_ID(hr_department_id);
		  					kpiEmp.setHR_Job_ID(hr_job_id);
		  					kpiEmp.setDateFrom(dateFrom);
		  					kpiEmp.setDateTo(dateTo);
		  					kpiEmp.setTotalWeight(totalWt);
		  					boolean isKpiEmpSave=kpiEmp.save();
		  					if(!isKpiEmpSave){
		  						IsCommit=false;
		  						info=info+" Could not save KPI Employee information.";
		  					}else {
		  						T_KPIEmployee_ID = kpiEmp.get_ID();
		  					}
						}else {
							kpiEmp=new X_T_KPIEmployee(Env.getCtx(),T_KPIEmployee_ID, get_TrxName());
						}
						
						X_T_KPIKeyArea kraObj=null;
						
						int T_KPIKeyArea_ID = getT_KPIKeyArea_ID(hr_employee_id,(Timestamp)dateFromField.getValue()
								,(Timestamp)dateToField.getValue(), get_TrxName(), T_KPIEmployee_ID, kra);

						if(T_KPIKeyArea_ID <= 0) {
							kraObj = new X_T_KPIKeyArea(Env.getCtx(),T_KPIKeyArea_ID,get_TrxName());
  							kraObj.setName(kra);
  							kraObj.setT_KPIEmployee_ID(kpiEmp.getT_KPIEmployee_ID());

  							boolean isKraObjSave=kraObj.save();
  	    					if(!isKraObjSave){
	  	  						IsCommit=false;
	  	  						info=info+" Could not save KPI Key Area.";
  	    					}else {
  	    						T_KPIKeyArea_ID = kraObj.get_ID();
  	    					}							
						}else {
							kraObj = new X_T_KPIKeyArea(Env.getCtx(),T_KPIKeyArea_ID,get_TrxName());							
						}
						
						X_T_KPIGoalAssessment kpiGoal=  null;
						
						if(IsCommit) {
							
							kpiGoal= new X_T_KPIGoalAssessment(Env.getCtx(),0,get_TrxName());	  						
	  						kpiGoal.setT_KPIKeyArea_ID(kraObj.getT_KPIKeyArea_ID());
	  						kpiGoal.setName(kpi);
	  						kpiGoal.setCriteria(MeasurableCriteria);
	  						kpiGoal.setTarget(Target);
	  						kpiGoal.setWeight(weight);
	  						
	  						boolean isKpiGoalSave=kpiGoal.save();
	  						
	  						if(!isKpiGoalSave){
	  							IsCommit=false;
	  	  						info=info+" Could not save KPI Goal Assessment.";
	  						}
						}						
					}
				}								
				//////////////////////////////////////////////////////////////
				
			}

			if (IsCommit == true) {
				trx.commit();
				info = info + "Save Successfully";
				FDialog.error(m_WindowNo, this, "Message", info);
				SessionManager.getAppDesktop().closeActiveWindow();
			} else {
				System.out.println(":========Transaction rollbacking start=============");
				try {
					trx.rollback();
					info = info + "Transaction Rolled Back.Could not save.";
					FDialog.error(m_WindowNo, this, "Message", info);
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, this, "Message", info);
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
		dispose();
	}

	private BigDecimal getavailableQty(int m_pro_ID, int warehouse_ID) {

		StringBuffer sql = new StringBuffer("");

		warehouse_ID = Env.getContextAsInt(Env.getCtx(), "#M_WareHouse_ID");

		BigDecimal qty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable FROM M_Storage s, M_Locator ml "
				+ " WHERE s.M_Product_ID =" + m_pro_ID + " AND s.m_locator_id=ml.M_Locator_ID "
				+ " AND ml.M_Warehouse_ID = " + warehouse_ID + "");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					qty = rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;

	}

	private void cmd_selection(Object source) {

		// log.log(Level.SEVERE, "not found - " + source);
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
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 * 
	 */

	public void valueChange(ValueChangeEvent e) {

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
	 */
	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private boolean isIntegerValue(BigDecimal bd) {
		boolean ret;

		try {
			bd.toBigIntegerExact();
			ret = true;
		} catch (ArithmeticException ex) {
			ret = false;
		}
		return ret;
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

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	public ArrayList getList() {
		return dataList; // lineMap;
	}

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	BigDecimal tamtl = Env.ZERO;
	BigDecimal vatamtl = Env.ZERO;
	BigDecimal tvatamtl = Env.ZERO;

	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalvatField = new Label();
	private Label TotaltvatField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	// ===============================================

	private void addtotalpanel() {
		// grpTotal.setVisible(false);
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 16);
		// TotalRow.appendCellChild(TotalDrField.rightAlign(), 2);
		/// TotalRow.appendCellChild(TotalCrField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalField.rightAlign(), 2);
		Label t = new Label("");
		TotalRow.appendCellChild(t, 2);
		// TotalRow.appendCellChild(TotalvatField.rightAlign(), 1);
		// TotalRow.appendCellChild(TotaltvatField.rightAlign(), 1);
		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");

		TotalField.setValue("" + df.format(totalAmt));
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printReport(int record_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
		;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);

			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}
		// System.out.println("test: ID: printed "+m_Name);
		if (m_Name == null)
			return false;

		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			// para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			// para.setP_String(documentno);
			// para.setInfo(documentno);
			// para.setP_String(documentno);
			// para.setInfo(M_Movement_ID);

			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(record_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(Env.getCtx(), m_pi, trx1);
		trx1.commit();
		trx1.close();
		// System.out.println("test: ID: printed ");
		return true;
	} // init

	private InputStream m_file_istream;
	ArrayList line_list = new ArrayList();

	private void processUploadMedia(Media media) {
		if (media == null)
			return;

		if (media.isBinary()) {
			m_file_istream = media.getStreamData();
		} else {
			m_file_istream = new ReaderInputStream(media.getReaderData());
		}

		if (log.isLoggable(Level.CONFIG))
			log.config(media.getName());
		bFile.setLabel(media.getName());
		FileNameField.setValue(media.getName());
		cmd_reloadFile();
	}

	private void cmd_reloadFile() {
		if (m_file_istream == null)
			return;

		line_list.clear();
		
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(m_file_istream));

			String s = null;
			String concat = "";

			while ((s = in.readLine()) != null) {
				line_list.add(s);
			}
			in.close();
		} catch (Exception e1) {
			log.log(Level.SEVERE, "", e1);
		}

	}

	private int getcustomer_ID(String value) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int C_Bpartner_ID = 0;

		String sql = "" + " Select C_Bpartner_ID  from " + " C_Bpartner  " + " WHERE  value = '" + value + "'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				C_Bpartner_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException exception) {
			log.log(Level.SEVERE, sql, exception);
		}

		return C_Bpartner_ID;
	}
	
	private ArrayList getkraKpi_List(int emp_ID,Timestamp date1,Timestamp date2){
		
		ArrayList kraKpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select emp.T_KPIEmployee_ID,kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "+
					" from 	T_KPIEmployee emp "+
					"  join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					" left join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+   //ayesha from join to left join
					" where HR_Employee_ID = "+emp_ID+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"
					+ " and emp.processed ='N' "+
					" order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "	;
		
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			//rs = pstmt.executeQuery();
			pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery(); 
			while(rs.next()){	
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				kraKpi_List.add(line);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		return kraKpi_List;
	}
	
	//================ by ayesha
	private int getT_KPIEmployee_ID(int emp_ID,Timestamp date1,Timestamp date2, String trxName){
		
		ArrayList kraKpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int rec_ID = 0;
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select coalesce(emp.T_KPIEmployee_ID,0),kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "+
					" from 	T_KPIEmployee emp "+
					"  left join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					" left join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+   //ayesha from join to left join
					" where HR_Employee_ID = "+emp_ID+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"
					+ " and emp.processed='N' "+
					" order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "	;
		
		//pstmt = DB.prepareStatement(sql.toString(), trxName);
		try {
			pstmt = DB.prepareStatement (sql, trxName);
            rs = pstmt.executeQuery(); 
			while(rs.next()){	
				rec_ID = rs.getInt(1);	
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		return rec_ID;
	}
	
	private int getT_KPIKeyArea_ID(int bpID,Timestamp date1,Timestamp date2, String trxName, int T_KPIEmployee_ID, String keyAreaName){
		
		ArrayList kraKpi_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int rec_ID = 0;
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select coalesce(emp.T_KPIEmployee_ID,0),coalesce(kra.T_KPIKeyArea_ID,0),T_KPIGoalAssessment_ID "+
					" from 	T_KPIEmployee emp "+
					" left join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					" left join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+   //ayesha from join to left join
					" where HR_Employee_ID = "+bpID+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"' "
					+ " and kra.name = '"+keyAreaName+"' and kra.T_KPIEmployee_ID = "+T_KPIEmployee_ID+
					" order by kra.T_KPIKeyArea_ID,T_KPIGoalAssessment_ID "	;
		
		//pstmt = DB.prepareStatement(sql.toString(), trxName);
		try {
			//rs = pstmt.executeQuery();
			pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery(); 
			while(rs.next()){	
				rec_ID = rs.getInt(2);	
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		return rec_ID;
	}
	private Vector getEmpInfo(int hr_employee_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Vector line = new Vector(); 
		
		String sql = ""
				+"Select 	Distinct emp.hr_employee_ID,emp.value,emp.name, emp.hr_job_id,job.name as desig, dept.HR_Department_ID, dept.name as dept" 
				+",emp.startDate as doj,appr.name as appraisal,su.ad_user_id "
				+" ,case when reviewer.name is null then rsu.name else reviewer.name end as reviewer,rsu.ad_user_id as reviewerID "
				+" , (Select name from ad_org where ad_org_id=emp.ad_org_id) org"
				+" from 	hr_employee emp  "
				+" join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+" join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID) "
				+" left join AD_User as usr on (usr.C_BPartner_ID =emp.C_BPartner_ID) "
				+" left join AD_User as su on (usr.Supervisor_ID =su.AD_User_ID)"
				+" left join C_BPartner as appr on (appr.C_BPartner_ID =su.C_BPartner_ID)"
				+" left join AD_User as rsu on (su.Supervisor_ID =rsu.AD_User_ID)"
				+" left join C_BPartner as reviewer on (rsu.C_BPartner_ID =reviewer.C_BPartner_ID)"
				+" where emp.ad_client_id = "+AD_Client_ID+" and emp.hr_employee_ID ="+hr_employee_ID
				;
		System.out.println("sql ::: "+sql);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{	
				line.add(rs.getInt(1));
				line.add(rs.getInt(4));
				line.add(rs.getInt(6));
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		
		return line;
	}
	
	
	private boolean deleteExisting(int m_hr_employee_id,Timestamp date1,Timestamp date2) {
		
		boolean IsCommit = true;
		ArrayList existsempKpi_List = getkraKpi_List(m_hr_employee_id, date1, date2);
		String deleteKPIKeyAreaList = "";
		String deleteKPIGoalAssessmentList = "";

		for (int i = 0; i < existsempKpi_List.size() && IsCommit; i++) {

			Vector line = (Vector) existsempKpi_List.get(i);
			Vector saveLine = new Vector();

			int kpaEmp_id = (Integer) line.get(0);
			int kra_id = (Integer) line.get(1);
			int kpi_id = (Integer) line.get(2);

			// X_T_KPIKeyArea kraObj=new X_T_KPIKeyArea(Env.getCtx(),kra_id,null);
			// X_T_KPIGoalAssessment kpiObj=new X_T_KPIGoalAssessment(Env.getCtx(),kpi_id,null);

			if (kra_id > 0) {

				if (deleteKPIKeyAreaList.length() > 1) {
					deleteKPIKeyAreaList = deleteKPIKeyAreaList + " , " + kra_id;
				} else {
					deleteKPIKeyAreaList = "" + kra_id;
				}
			}

			if (kpi_id > 0) {

				if (deleteKPIGoalAssessmentList.length() > 1) {
					deleteKPIGoalAssessmentList = deleteKPIGoalAssessmentList + " , " + kpi_id;
				} else {
					deleteKPIGoalAssessmentList = "" + kpi_id;
				}
			}
			
			

		}
		
		if(IsCommit) {
			if (deleteKPIGoalAssessmentList.length() > 1  && IsCommit ) {
				
				String sqldsummery = null;
				int del=-1;
				sqldsummery = "delete from T_KPIGoalAssessment where T_KPIGoalAssessment_ID in ( " + deleteKPIGoalAssessmentList +") ";

				PreparedStatement stmt1 = null;
				try {
					stmt1 = DB.prepareStatement(sqldsummery, get_TrxName());
					del = stmt1.executeUpdate();
					stmt1.close();
					stmt1 = null;
				} catch (SQLException e1) {
					log.log(Level.SEVERE, "", e1);
					IsCommit= false;
				}
				if (del <= 0) {
					IsCommit= false;
				}
			}
			
			if (deleteKPIKeyAreaList.length() > 1 && IsCommit ) {
				
				String sqldsummery = null;
				int del=-1;
				sqldsummery = "delete from T_KPIKeyArea where T_KPIKeyArea_ID in ( " + deleteKPIKeyAreaList +") ";

				PreparedStatement stmt1 = null;
				try {
					stmt1 = DB.prepareStatement(sqldsummery, get_TrxName());
					del = stmt1.executeUpdate();
					stmt1.close();
					stmt1 = null;
				} catch (SQLException e1) {
					log.log(Level.SEVERE, "", e1);
					IsCommit= false;
				}
				if (del <= 0) {
					IsCommit= false;
				}
			}
		}
		return IsCommit;
	}
	
	private boolean getkraKpi_Listrating(int emp_ID,Timestamp date1,Timestamp date2, String trxName){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql= " Select distinct emp.T_KPIEmployee_ID "+
					" from 	T_KPIEmployee emp "+
					"  join T_KPIKeyArea kra on (kra.T_KPIEmployee_ID=emp.T_KPIEmployee_ID) "+
					"  join T_KPIGoalAssessment kpi on (kpi.T_KPIKeyArea_ID=kra.T_KPIKeyArea_ID) "+   //ayesha from join to left join
					" where HR_Employee_ID = "+emp_ID+" and trunc(dateFrom) = '"+date1+"' and trunc(dateto)='"+date2+"'"
					+ " and emp.processed ='N' "
					+ "  and ( kpi.selfrating is not null or kpi.apraiserrating is not null) "+
					"  "	;
		
		//pstmt = DB.prepareStatement(sql.toString(), trxName);
		try {
			pstmt = DB.prepareStatement (sql, trxName);
            rs = pstmt.executeQuery(); 
			while(rs.next()){	
				return true;
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		return false;
	}
	//end
}
