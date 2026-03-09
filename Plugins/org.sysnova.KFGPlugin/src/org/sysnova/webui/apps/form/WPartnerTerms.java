package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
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
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog2;
import org.compiere.model.MBPartner;
//import org.compiere.model.MBPartnerTerms;
//import org.compiere.model.MDiscountHistoty;
import org.compiere.model.MDiscountSchema;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MbPartnerTerms;
import org.compiere.model.X_C_SalesRegion;
import org.compiere.model.X_M_DiscountType;
//import org.compiere.model.X_M_DiscountType;
import org.compiere.model.X_T_CustomerAssignment;
import org.compiere.model.X_T_DiscountHeldUpLine;
import org.compiere.model.X_T_bPartner_Terms;
import org.compiere.model.X_T_bPartner_TermsLine;
//import org.compiere.model.X_T_DiscountHistotyLine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.webui.factory.SundrySales;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WPartnerTerms extends SundrySales implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	
	@Override
	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCustomerAssignment.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	private Groupbox grpSelectProd1 = new Groupbox();
	Panel assignedEmpListPanel = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow = null;

	Label discountLabel = new Label(" Discount Schema");
	private Listbox discountField = new Listbox();

	Label discountTypeLabel = new Label(" Type");
	private Listbox discountTypeField = new Listbox();

	Label activityLabel = new Label(" Activity");
	private Listbox activityField = new Listbox();

	Label salesactivityLabel = new Label(" Sales Activity");
	private Listbox salesactivityField = new Listbox();

	Label dateStartLabel = new Label("Start Date");
	private WDateEditor dateStartField = new WDateEditor("DateStart", true, false, true, null);
	private WDateEditor dateStartField1 = new WDateEditor("DateStart", true, false, true, null);

	Label dateEndLabel = new Label("End Date");
	private WDateEditor dateEndField = new WDateEditor("DateEnd", true, false, true, null);

	private VerticalBox selectionPanel = new VerticalBox();

	Label reqByLabel = new Label("Requested By");
	private WSearchEditor reqBySearch = null;

	private Label heldUpAmtLabel = new Label("Held Up");
	private WNumberEditor heldUpAmtField = new WNumberEditor("heldUpAmtField", false, false, false,
			DisplayType.Quantity, "heldUpAmtField");

	Label categoryLabel = new Label("Category");
	private Listbox categoryField = new Listbox();

	private Label customerLabel = new Label("Is Customer");
	private Checkbox customerField = new Checkbox();
	private ArrayList assignedTOList = new ArrayList();

	ArrayList territory_List = new ArrayList();

	private Label regionLabel = new Label("IS Region");
	private Checkbox regionField = new Checkbox();

	Label bpSearchLabel = new Label("Customer");
	private WSearchEditor bpartnerSearch = null;

	Label salesRegionLabel = new Label("Territory");
	private Listbox salesRegionField = new Listbox();

	Label salesOfficeLabel = new Label("Sales Office");
	private Listbox salesOfficeField = new Listbox();

	int salesOffice_ID = 0;
	int territory_ID = 0;
	int T_SalesDiscount_ID = 0;
	int T_SalesDiscountType_ID = 0;
	int M_ProductCategory_ID = 0;
	int C_Activity_ID = 0;
	int req_BP = 0;
	int C_BPartner_ID = 0;
	private String m_trxName = null;
	Button addBP = new Button("Show List");

	private ArrayList saveList = new ArrayList();
	private ArrayList selectedList = new ArrayList();
	private ArrayList selectedCB = new ArrayList();

	// ===============by ayesha
	int AD_User_ID = 0;
	int Supervisor_ID = 0;
	private Label forwardLabel = new Label("Approver"); // Forward To
	private Listbox forwardField = new Listbox();
	int selected_salesOffice_ID = 0;

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	Button refreshBP = new Button("Reset");

	private MRefList typerflst = null;

	private Label orgLabel = new Label();
	private WEditor orgField;
	
	private Button refreshBP2 = new Button("");
	
	// =================
	public WPartnerTerms() {
		// TODO Auto-generated method stub
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			
			form.appendChild(confirmPanel);
			form.appendChild(grpSelectionPanel);

			// Caption caption = new Caption("Disccount Category");
			// grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			grpSelectProd.setStyle("overflow:auto;width:99%");
			// grpSelectProd.setStyle("height:28%;top:13%;overflow:auto;position:absolute;width:99%");
			form.appendChild(grpSelectProd);
			// EmpListPanel.setStyle("height:35%;width:98%;position:absolute;overflow:auto");

			// Caption caption1 = new Caption("Assigned Customer");
			// grpSelectProd1.setStyle("height:50%;width:99%;top:41%;position:absolute;overflow:auto");
			// grpSelectProd1.setStyle("height:50%;width:99%;position:absolute;");
			grpSelectProd1.setStyle("height:42%;width:99%;position:absolute;");
			form.appendChild(grpSelectProd1);
			// grpSelectProd1.appendChild(caption1);
			grpSelectProd1.setVisible(true);

			grpSelectProd2.setStyle("height:10%;width:60%;top:90%;right:15%;position:absolute");
			form.appendChild(grpSelectProd2);
			grpSelectProd2.setVisible(true);

			// confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
			confirmPanel.setStyle("height:10%;width:10%;top:90%;right:0%;position:absolute");
			
			//form.setBorder("normal");
			confirmPanel.addActionListener(Events.ON_CLICK, this);
						
			createSelectionPanel();
			

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		int AD_Column_ID = 2893; // C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		reqBySearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		reqBySearch.addValueChangeListener(this);

		int BP_Column_ID = 1005459;
		MLookup lookupCustomer = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, BP_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("terrOfficer_ID", true, false, true, lookupCustomer);
		bpartnerSearch.addValueChangeListener(this);

		AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

	}

	private void createSelectionPanel() {
		if (territory_List.size() > 0) {
			territory_List.clear();
		}

		// Caption caption = new Caption("Discount Requisition");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		// parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		/*
		 * KeyNamePair[] regionKeyNamePair = getDiscount(); discountField.setRows(1);
		 * //discountField.setMultiple(true); discountField.setMold("select");
		 * discountField.setWidth("190px");
		 * 
		 * for (int i = 0; i < regionKeyNamePair.length; i++) {
		 * discountField.appendItem(regionKeyNamePair[i].getName(),regionKeyNamePair[i])
		 * ; }
		 * 
		 * discountLabel.setStyle("font-weight: bold;color:#666699");
		 * row1.appendCellChild(discountLabel.rightAlign(),1);
		 * row1.appendCellChild(discountField,2);
		 * discountField.addEventListener(Events.ON_SELECT, this);
		 */
		
		KeyNamePair[] discountTypeKeyNamePair = getDiscountType();
		discountTypeField.setRows(1);
		// discountField.setMultiple(true);
		discountTypeField.setMold("select");
		discountTypeField.setWidth("190px");

		for (int i = 0; i < discountTypeKeyNamePair.length; i++) {
			discountTypeField.appendItem(discountTypeKeyNamePair[i].getName(), discountTypeKeyNamePair[i]);
		}
		discountTypeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(discountTypeLabel.rightAlign(),1);
		row1.appendCellChild(discountTypeField, 3);
		discountTypeField.addEventListener(Events.ON_SELECT, this);
		//discountTypeField.setFocus(true);

		/*
		 * dateStartLabel.setStyle("font-weight: bold;color:#666699");
		 * row1.appendCellChild(dateStartLabel.rightAlign(), 1);
		 * row1.appendCellChild(dateStartField.getComponent(), 1);
		 * dateStartField.addValueChangeListener(this);
		 */

		// dateEndLabel.setStyle("font-weight: bold;color:#666699");
		// row1.appendCellChild(dateEndLabel.rightAlign(), 1);
		// row1.appendCellChild(dateEndField.getComponent(), 1);
		// dateEndField.addValueChangeListener(this);
		/*
		 * reqByLabel.setStyle("font-weight: bold;color:#666699");
		 * row1.appendCellChild(reqByLabel.rightAlign(),1);
		 * row1.appendCellChild(reqBySearch.getComponent(),1);
		 */

		// grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
		addCategoryPanel();
		addApproverPanel();
	}

	private Groupbox grpSelectProd2 = new Groupbox();
	Panel assignedEmpListPanel2 = new Panel();

	Grid assignedEmpLayout2 = new Grid();
	Rows assignedEmpRows2 = assignedEmpLayout2.newRows();
	Row assignedEmpRow2 = null;

	private void addApproverPanel() {

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectProd2.appendChild(assignedEmpListPanel2);
		assignedEmpListPanel2.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		assignedEmpListPanel2.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		row1.appendCellChild(forwardLabel.rightAlign(), 1);
		forwardLabel.setStyle("font-weight:bold;color:#666699");
		row1.appendCellChild(forwardField, 1);
		forwardField.setRows(1);
		forwardField.setMold("select");
		forwardField.setWidth("200px");
		forwardField.addActionListener(this);
	}

	Row LeaveColRow = null;

	public void addCategoryPanel() {
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		EmpListPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		salesOfficeField.setRows(1);
		salesOfficeField.setMold("select");
		salesOfficeField.setWidth("150px");

		salesOfficeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(salesOfficeLabel.rightAlign(), 1);
		row1.appendCellChild(salesOfficeField, 4);
		salesOfficeField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] salesOfficeKeyNamePair = getSalesOffice();
		salesOfficeField.setRows(1);
		salesOfficeField.setMold("select");

		for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
			salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(), salesOfficeKeyNamePair[i]);
		}
		// salesOfficeField.setEnabled(false);

		dateStartLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateStartLabel.rightAlign(), 1);
		row1.appendCellChild(dateStartField.getComponent(), 4);
		dateStartField.addValueChangeListener(this);

		row1 = rows.newRow();
		salesRegionField.setRows(1);
		salesRegionField.setMold("select");

		KeyNamePair[] salesRegionKeyNamePair = getTerritory(0);
		salesRegionField.setRows(3);
		salesRegionField.setMold("select");
		salesRegionField.setWidth("450px");
		salesRegionField.setHeight("80px");
		salesRegionField.setMultiple(true);
		for (int i = 0; i < salesRegionKeyNamePair.length; i++) {
			salesRegionField.appendItem(salesRegionKeyNamePair[i].getName(), salesRegionKeyNamePair[i]);
		}

		String tooltiptext = "For Multiple territory selection,press Ctrl and select";
		salesRegionLabel.setTooltiptext(tooltiptext);

		salesRegionLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(salesRegionLabel.rightAlign(), 1);
		row1.appendCellChild(salesRegionField, 4);
		salesRegionField.addEventListener(Events.ON_SELECT, this);

		dateEndLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateEndLabel.rightAlign(), 1);
		row1.appendCellChild(dateEndField.getComponent(), 4);
		dateEndField.addValueChangeListener(this);

		dateEndLabel.setVisible(false);
		dateEndField.setVisible(false);

		// salesRegionField.setEnabled(false);

		/*
		 * customerLabel.setStyle("font-weight: bold;color:#666699");
		 * row1.appendCellChild(customerLabel.rightAlign(),1);
		 * row1.appendCellChild(customerField,1); customerField.addActionListener(this);
		 */

		salesactivityLabel.setStyle("font-weight: bold;color:#666699");
		// row1.appendCellChild(salesactivityLabel.rightAlign(), 1);
		// row1.appendCellChild(salesactivityField, 1);
		salesactivityField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] activityKeyNamePair = getSalesActivity();
		salesactivityField.setRows(1);
		salesactivityField.setMold("select");
		salesactivityField.setWidth("150px");
		for (int i = 0; i < activityKeyNamePair.length; i++) {
			salesactivityField.appendItem(activityKeyNamePair[i].getName(), activityKeyNamePair[i]);
		}

		row1 = rows.newRow();
		bpSearchLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(bpSearchLabel.rightAlign(), 1);
		row1.appendCellChild(bpartnerSearch.getComponent(), 4);
		// bpartnerSearch.setReadWrite(false);

		row1 = rows.newRow();
		row1.appendChild(new Label(""));
		row1.appendCellChild(addBP, 2);
		addBP.setVisible(true);
		String tooltiptext1 = "Press this button to add bp.";
		addBP.setTooltiptext(tooltiptext1);
		addBP.addActionListener(this);
		addBP.setWidth("100px");
		addBP.setStyle("font-weight:bold;color:blue");

		row1.appendCellChild(refreshBP, 2);
		refreshBP.setVisible(true);
		tooltiptext1 = "Press this button to refresh bp.";
		refreshBP.setTooltiptext(tooltiptext1);
		refreshBP.addActionListener(this);
		// refreshBP.setWidth("100px");
		refreshBP.setStyle("font-weight:bold;color: green;");

		// row1 = rows.newRow();
		/*
		 * regionLabel.setStyle("font-weight: bold;color:#666699");
		 * row1.appendCellChild(regionLabel.rightAlign(),1);
		 * row1.appendCellChild(regionField,1); regionField.addActionListener(this);
		 * 
		 * activityLabel.setStyle("font-weight: bold;color:#666699");
		 * row1.appendCellChild(activityLabel.rightAlign(),1);
		 * row1.appendCellChild(activityField,1);
		 * activityField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * KeyNamePair[] activityKeyNamePair = getActivity(); activityField.setRows(1);
		 * activityField.setMold("select"); activityField.setWidth("150px"); for (int i
		 * = 0; i < activityKeyNamePair.length; i++) {
		 * activityField.appendItem(activityKeyNamePair[i].getName(),activityKeyNamePair
		 * [i]); }
		 */

		/*
		 * categoryLabel.setStyle("font-weight: bold;color:#666699");
		 * row1.appendCellChild(categoryLabel.rightAlign(),1);
		 * row1.appendCellChild(categoryField,1);
		 * categoryField.addEventListener(Events.ON_SELECT, this);
		 * 
		 * KeyNamePair[] categoryKeyNamePair = getCategory(); categoryField.setRows(1);
		 * categoryField.setMold("select"); categoryField.setWidth("150px"); for (int i
		 * = 0; i < categoryKeyNamePair.length; i++) {
		 * categoryField.appendItem(categoryKeyNamePair[i].getName(),categoryKeyNamePair
		 * [i]); }
		 */
	}

	private KeyNamePair[] getDiscount() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT m_discountschema_id,name  FROM  m_discountschema  "
				+ " WHERE isActive='Y'and AD_Client_ID=" + AD_Client_ID + " order by name";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getDiscountType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select lst.ad_ref_list_ID , lst.name\n" + "from ad_ref_list lst \n"
				+ " join ad_reference ref on(lst.ad_reference_ID = ref.ad_reference_ID)\n"
				+ " where ref.name='Partner Terms' " + " order by name";
		return DB.getKeyNamePairs(sql, true);
	}

	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub

		String name = e.getPropertyName();
		Object value1 = e.getOldValue();
		Object value = e.getNewValue();
		System.out.println(e.getNewValue());
		if (((String) name).equals("DateStart")) {

			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				WDateEditor dateStartField_1 = (WDateEditor) productLine.get(1);
				if (isSelectionSelected(m_selectionList.get(i))) {
					dateStartField_1.setValue(value);
				}
			}

		} else if (((String) name).equals("DateEnd")) {
			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				WDateEditor dateStartField_2 = (WDateEditor) productLine.get(2);
				if (isSelectionSelected(m_selectionList.get(i))) {
					dateStartField_2.setValue(value);
				}
			}

		} else if (((String) name).equals("terrOfficer_ID")) {
			C_BPartner_ID = 0;

			if (value != null) {
				C_BPartner_ID = ((Integer) value).intValue();
			}

		} else if (((String) name).equals("reqBySearch")) {
			req_BP = 0;

			req_BP = (int) reqBySearch.getValue();

			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				WSearchEditor testSearch = (WSearchEditor) productLine.get(3);
				testSearch.setValue(req_BP);
			}

		} else if (((String) name).equals("heldUpAmtField")) {
			if (C_Activity_ID == 0) {
				FDialog.error(m_WindowNo, form, "Error", "Please Select Activity Before.");
				heldUpAmtField.setValue(Env.ZERO);
				return;
			}
			if (((BigDecimal) heldUpAmtField.getValue()).compareTo(Env.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error", "Please Enter Valid Number.");
				heldUpAmtField.setValue(Env.ZERO);
				return;
			}

			int index = 0;
			KeyNamePair[] salesOfficeKeyNamePair = getSalesActivity();
			for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
				if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {
					if (salesOfficeKeyNamePair[j].getKey() == C_Activity_ID) {
						index = j;
						break;
					}
				}
			}
			boolean isCheck = false;
			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				WNumberEditor testQty = (WNumberEditor) productLine.get(index + 3);
				if (isSelectionSelected(m_selectionList.get(i))) {
					BigDecimal enteredQty = (BigDecimal) testQty.getValue();
					if (enteredQty.compareTo(Env.ZERO) <= 0)
						testQty.setValue(heldUpAmtField.getValue());
				}

				isCheck = true;
			}
			// heldUpAmtField.setValue(new BigDecimal(0.0));
			if (isCheck == true) {
				// activityField.setValue(null);
				// C_Activity_ID = 0;
			}

		}

	}

	@Override
	public void onEvent(Event e) throws Exception {
		// TODO Auto-generated method stub

		log.config(e.getName());
		Object source = e.getTarget();
		if (source == categoryField) {
			M_ProductCategory_ID = 0;

			ListItem listRegion = categoryField.getSelectedItem();
			Object salesOfficeFieldValue = null;
			KeyNamePair salesOfficeFieldKeyNamePair = null;

			if (listRegion != null) {
				salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
				salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
				M_ProductCategory_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
			}
		} else if (source == discountField) {
			T_SalesDiscount_ID = 0;
			ListItem listRegion = discountField.getSelectedItem();
			Object salesOfficeFieldValue = null;
			KeyNamePair salesOfficeFieldKeyNamePair = null;

			if (listRegion != null) {
				salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
				salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
				T_SalesDiscount_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
				/*
				 * if(salesOfficeFieldKeyNamePair.getName().contains("Transport")) {
				 * heldUpAmtField.setValue(new BigDecimal(100.0)); }
				 */

			}

		} else if (source == forwardField) {
			Supervisor_ID = 0;
			ListItem listitemproduct = forwardField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				productFieldvalue = productFieldKeyNamePair.getKey();
				Supervisor_ID = Integer.valueOf(productFieldvalue + "").intValue();
			}
		} else if (source == discountTypeField) {

			T_SalesDiscountType_ID = 0;
			ListItem listRegion = discountTypeField.getSelectedItem();
			Object salesOfficeFieldValue = null;
			KeyNamePair salesOfficeFieldKeyNamePair = null;

			if (listRegion != null) {
				salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
				salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
				T_SalesDiscountType_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
				/*
				 * if(salesOfficeFieldKeyNamePair.getName().contains("Transport")) {
				 * heldUpAmtField.setValue(new BigDecimal(100.0)); }
				 */

			}

			if (T_SalesDiscountType_ID > 0) {
				typerflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);
				if (typerflst.getValue().equals("TC")) {
					dateEndLabel.setVisible(true);
					dateEndField.setVisible(true);
				} else {
					dateEndLabel.setVisible(false);
					dateEndField.setVisible(false);
				}
			} else {

				dateEndLabel.setVisible(false);
				dateEndField.setVisible(false);
			}

			clearEntryPanel();
			
			refreshBP2.setFocus(true);

		} else if (source == addBP) {

			if (T_SalesDiscountType_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Select type");
				return;
			}

			/* new code */
			if (assignedTOList.size() > 0) {
				FDialog2.ask(m_WindowNo, form, " Do you want to clear previous assignment?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						String com_name = "";
						// String adprodCond="";

						if (territory_List != null && territory_List.size() > 0) {
							for (int i = 0; i < territory_List.size(); i++) {
								if (com_name.equals(""))
									com_name = "'" + (int) territory_List.get(i) + "'";
								else
									com_name = com_name + ", '" + (int) territory_List.get(i) + "'";
							}
							// adprodCond=" and e.program in ("+com_name+")";
						}

						if (result) {
							heldUpAmtField.setValue(new BigDecimal(0.0));
							activityField.setValue(null);
							C_Activity_ID = 0;

							if (assignedTOList.size() > 0)
								assignedTOList.clear();
							if (saveList.size() > 0)
								saveList.clear();
							if (m_selectionList.size() > 0)
								m_selectionList.clear();
							prevRefList.clear();
							getAssignedASO_List(com_name);
							addAlreadyAssignedBPList();
							bpartnerSearch.setValue(null);
							C_BPartner_ID = 0;

						} else {

							// ==============by ayesha
							if (selected_salesOffice_ID > 0) {
								if (selected_salesOffice_ID != salesOffice_ID) {

									salesOffice_ID = selected_salesOffice_ID;
									for (int i = 0; i < salesOfficeField.getItemCount(); i++) {
										ListItem listitem = salesOfficeField.getItemAtIndex(i);
										KeyNamePair compare = (KeyNamePair) listitem.getValue();

										if (compare.getKey() == salesOffice_ID) {
											salesOfficeField.setSelectedIndex(i);
											break;
										}
									}
									salesRegionField.removeAllItems();

									if (salesOffice_ID > 0) {
										KeyNamePair[] territoryKeyNamePair = getTerritory(salesOffice_ID);
										salesRegionField.setRows(1);
										salesRegionField.setMold("select");

										for (int i = 0; i < territoryKeyNamePair.length; i++) {
											salesRegionField.appendItem(territoryKeyNamePair[i].getName(),
													territoryKeyNamePair[i]);
										}
									}
									territory_ID = 0;

									//FDialog.error(m_WindowNo, form, "Error", "Another SalesOffice Record Exists");
									FDialog.error(m_WindowNo, form, "Error", "Multiple SalesOffice not allowed in same document.");
									return;
								}
							} else {
								selected_salesOffice_ID = salesOffice_ID;
							}
							// end

							if (territory_List.size() > 0) {
								for (int i = 0; i < territory_List.size(); i++) {
									if (territory_ID == (Integer) territory_List.get(i)) {
										// salesRegionField.setValue(null);
										// FDialog.error(m_WindowNo, form, "Error","This Territory Is Already Added.");
										// return;
									}
								}
							}

							// territory_List.add(territory_ID);

							heldUpAmtField.setValue(new BigDecimal(0.0));
							activityField.setValue(null);
							C_Activity_ID = 0;

							if (assignedTOList.size() > 0)
								assignedTOList.clear();
							if (saveList.size() > 0)
								saveList.clear();
							if (m_selectionList.size() > 0)
								m_selectionList.clear();
							prevRefList.clear();
							getAssignedASO_List(com_name);
							addAlreadyAssignedBPList();

						}
					}
				});

			} else {
				/*
				 * if(territory_List.size() > 0) { for(int i = 0;i<territory_List.size();i++) {
				 * if(territory_ID == (Integer)territory_List.get(i)) {
				 * salesRegionField.setValue(null); FDialog.error(m_WindowNo, form,
				 * "Error","This Territory Is Already Added."); return; } } }
				 * territory_List.add(territory_ID);
				 */

				String com_name = "";
				// String adprodCond="";

				if (territory_List != null && territory_List.size() > 0) {
					for (int i = 0; i < territory_List.size(); i++) {
						if (com_name.equals(""))
							com_name = "'" + (int) territory_List.get(i) + "'";
						else
							com_name = com_name + ", '" + (int) territory_List.get(i) + "'";
					}
					// adprodCond=" and e.program in ("+com_name+")";
				}

				if (assignedTOList.size() > 0)
					assignedTOList.clear();
				if (saveList.size() > 0)
					saveList.clear();
				if (m_selectionList.size() > 0)
					m_selectionList.clear();
				prevRefList.clear();
				getAssignedASO_List(com_name);
				addAlreadyAssignedBPList();
				bpartnerSearch.setValue(null);
				C_BPartner_ID = 0;
				heldUpAmtField.setValue(new BigDecimal(0.0));
				activityField.setValue(null);
				C_Activity_ID = 0;
			}

		} else if (source == refreshBP) {

			try {
				FDialog.ask(m_WindowNo, form, "Do you want to reset?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							salesOfficeField.setValue(null);
							salesOffice_ID = 0;
							territory_List.clear();
							bpartnerSearch.setValue(null);
							C_BPartner_ID = 0;
							heldUpAmtField.setValue(null);
							salesactivityField.setValue(null);
							C_Activity_ID = 0;

							forwardField.setValue("");
							Supervisor_ID = 0;
							selected_salesOffice_ID = 0;

							salesRegionField.removeAllItems();

							String com_name = "";
							// String adprodCond="";

							if (territory_List != null && territory_List.size() > 0) {
								for (int i = 0; i < territory_List.size(); i++) {
									if (com_name.equals(""))
										com_name = "'" + (int) territory_List.get(i) + "'";
									else
										com_name = com_name + ", '" + (int) territory_List.get(i) + "'";
								}
								// adprodCond=" and e.program in ("+com_name+")";
							}

							if (assignedTOList.size() > 0)
								assignedTOList.clear();
							if (saveList.size() > 0)
								saveList.clear();
							if (m_selectionList.size() > 0)
								m_selectionList.clear();
							prevRefList.clear();
							selectedCB.clear();
							selectedList.clear();
							// getAssignedASO_List(com_name);
							assignedTOList.clear();
							addAlreadyAssignedBPList();
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		}

		else if (source == salesactivityField) {
			C_Activity_ID = 0;
			heldUpAmtField.setValue(new BigDecimal(0.0));
			ListItem listRegion = salesactivityField.getSelectedItem();
			Object salesOfficeFieldValue = null;
			KeyNamePair salesOfficeFieldKeyNamePair = null;
			if (listRegion != null) {
				salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
				salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
				C_Activity_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
			}

			if (C_Activity_ID == 0) {
				FDialog.error(m_WindowNo, form, "Error", "Please Select Activity Before.");
				return;
			}
			if (((BigDecimal) heldUpAmtField.getValue()).compareTo(Env.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error", "Please Enter Valid Number.");
				return;
			}

			int index = 0;
			KeyNamePair[] salesOfficeKeyNamePair = getSalesActivity();
			for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
				if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {
					if (salesOfficeKeyNamePair[j].getKey() == C_Activity_ID) {
						index = j;
						break;
					}
				}
			}
			boolean ischeck = false;
			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				WNumberEditor testQty = (WNumberEditor) productLine.get(index + 3);
				BigDecimal enteredQty = (BigDecimal) testQty.getValue();
				if (enteredQty.compareTo(Env.ZERO) <= 0) {
					testQty.setValue(heldUpAmtField.getValue());
					ischeck = true;
				}
			}

			if (ischeck == true) {
				// heldUpAmtField.setValue(new BigDecimal(0.0));
				// C_Activity_ID = 0;
			}
			// activityField.setValue(null);

		} else if (source == salesRegionField) {
			/*
			 * territory_ID=0; ListItem listRegion = salesRegionField.getSelectedItem();
			 * Object salesOfficeFieldValue =null; KeyNamePair salesOfficeFieldKeyNamePair =
			 * null;
			 * 
			 * if (listRegion != null) { salesOfficeFieldKeyNamePair =
			 * (KeyNamePair)listRegion.getValue(); salesOfficeFieldValue=
			 * salesOfficeFieldKeyNamePair.getKey(); territory_ID=Integer.valueOf(
			 * salesOfficeFieldValue+"").intValue(); }
			 * 
			 * 
			 * if(assignedTOList.size() < 0) assignedTOList.clear();
			 * 
			 * assignedTOList=getAssignedASO_List(territory_ID); addAlreadyAssignedBPList();
			 */
			territory_List.clear();
			Set set = salesRegionField.getSelectedItems();
			Iterator iter = set.iterator();
			int x = 0;
			while (iter.hasNext()) {
				ListItem listitemProduct = (ListItem) iter.next();
				Object productFieldvalue = null;
				KeyNamePair productFieldKeyNamePair = null;
				if (listitemProduct != null) {
					productFieldKeyNamePair = (KeyNamePair) listitemProduct.getValue();
					productFieldvalue = productFieldKeyNamePair.getKey();
					int productField_ID = Integer.valueOf(productFieldvalue + "").intValue();
					territory_List.add(productField_ID);
				}

			}

			// territory_List.add(territory_ID);
		} else if (source == salesOfficeField) {
			salesOffice_ID = 0;
			ListItem listRegion = salesOfficeField.getSelectedItem();
			Object salesOfficeFieldValue = null;
			KeyNamePair salesOfficeFieldKeyNamePair = null;
			salesRegionField.removeAllItems();

			if (listRegion != null) {
				salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
				salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
				salesOffice_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
				if (salesOffice_ID > 0) {
					KeyNamePair[] territoryKeyNamePair = getTerritory(salesOffice_ID);
					salesRegionField.setRows(1);
					salesRegionField.setMold("select");

					for (int i = 0; i < territoryKeyNamePair.length; i++) {
						salesRegionField.appendItem(territoryKeyNamePair[i].getName(), territoryKeyNamePair[i]);
					}
				}
			}
			territory_ID = 0;

			Supervisor_ID = 0;
			forwardField.removeAllItems();
			KeyNamePair[] forwardToPair = getForward(salesOffice_ID);

			for (int k = 0; k < forwardToPair.length; k++) {
				forwardField.appendItem(forwardToPair[k].getName(), forwardToPair[k]);
				if (forwardToPair != null && forwardToPair.length == 2) {
					if (forwardToPair[k].getKey() != -1) {
						/// Supervisor_ID=forwardToPair[k].getKey();
					}
				}
			}
			// if(assignedTOList.size() < 0)
			// assignedTOList.clear();
			// assignedTOList=getAssignedASO_List(territory_ID);
			// addAlreadyAssignedBPList();
		} else if (source instanceof Checkbox || source instanceof Radio) {
			int index = 0;
			KeyNamePair[] salesOfficeKeyNamePair = getSalesActivity();
			for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
				if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {
					if (salesOfficeKeyNamePair[j].getKey() == C_Activity_ID) {
						index = j;
						break;
					}
				}
			}
			if (source == all) {
				if (all.isSelected()) {
					for (int i = 0; i < m_selectionList.size(); i++) {
						Checkbox db = (Checkbox) m_selectionList.get(i);
						db.setSelected(true);
						Vector productLine = (Vector) saveList.get(i);
						WDateEditor dateStartField_1 = (WDateEditor) productLine.get(1);
						dateStartField_1.setValue(dateStartField.getValue());
						WDateEditor dateStartField_2 = (WDateEditor) productLine.get(2);
						dateStartField_2.setValue(dateEndField.getValue());
						if (C_Activity_ID > 0) {
							WNumberEditor testQty = (WNumberEditor) productLine.get(index + 3);
							testQty.setValue(heldUpAmtField.getValue());
						}
					}
				} else {

					for (int i = 0; i < m_selectionList.size(); i++) {
						Checkbox db = (Checkbox) m_selectionList.get(i);
						db.setSelected(false);

						Vector productLine = (Vector) saveList.get(i);
						WDateEditor dateStartField_1 = (WDateEditor) productLine.get(1);
						dateStartField_1.setValue(null);
						WDateEditor dateStartField_2 = (WDateEditor) productLine.get(2);
						dateStartField_2.setValue(null);

						if (i == 0 && C_Activity_ID > 0) {
							for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
								WNumberEditor testQty = (WNumberEditor) productLine.get(j + 3);
								BigDecimal test = (BigDecimal) testQty.getValue();
								if (test.compareTo(Env.ZERO) <= 0) {
									testQty.setValue(heldUpAmtField.getValue());
								}
							}
						}

					}

				}

			} else {
				if (selectedList.size() > 0)
					selectedList.clear();
				if (selectedCB.size() > 0)
					selectedCB.clear();

				for (int i = 0; i < m_selectionList.size(); i++) {
					Vector productLine = (Vector) saveList.get(i);
					if (isSelectionSelected(m_selectionList.get(i))) {

						WDateEditor dateStartField_1 = (WDateEditor) productLine.get(1);
						dateStartField_1.setValue(dateStartField.getValue());
						WDateEditor dateStartField_2 = (WDateEditor) productLine.get(2);
						dateStartField_2.setValue(dateEndField.getValue());
						if (C_Activity_ID > 0) {
							WNumberEditor testQty = (WNumberEditor) productLine.get(index + 3);
							BigDecimal test = (BigDecimal) testQty.getValue();
							if (test.compareTo(Env.ZERO) <= 0) {
								testQty.setValue(heldUpAmtField.getValue());
							}
						}

						/* Show Selected Rows */
						selectedList.add(productLine);
						selectedCB.add(m_selectionList.get(i));
						/* end */
					} else {

					}
				}

			}

		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}

	}

	private void clearEntryPanel() {

		salesOfficeField.setValue(null);
		salesOffice_ID = 0;
		territory_List.clear();
		bpartnerSearch.setValue(null);
		C_BPartner_ID = 0;
		heldUpAmtField.setValue(null);
		salesactivityField.setValue(null);
		C_Activity_ID = 0;

		forwardField.setValue("");
		Supervisor_ID = 0;
		selected_salesOffice_ID = 0;

		salesRegionField.removeAllItems();

		String com_name = "";
		// String adprodCond="";

		if (territory_List != null && territory_List.size() > 0) {
			for (int i = 0; i < territory_List.size(); i++) {
				if (com_name.equals(""))
					com_name = "'" + (int) territory_List.get(i) + "'";
				else
					com_name = com_name + ", '" + (int) territory_List.get(i) + "'";
			}
			// adprodCond=" and e.program in ("+com_name+")";
		}

		if (assignedTOList.size() > 0)
			assignedTOList.clear();
		if (saveList.size() > 0)
			saveList.clear();
		if (m_selectionList.size() > 0)
			m_selectionList.clear();
		prevRefList.clear();
		selectedCB.clear();
		selectedList.clear();
		// getAssignedASO_List(com_name);
		assignedTOList.clear();
		addAlreadyAssignedBPList();

	}

	Trx trx = null;
	boolean isSave = false;
	private String info = "";

	private Timestamp prevStartDate = null;
	private String maxdocumentNo  = "";

	private void isCheck() {
		if (T_SalesDiscountType_ID == 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Discount Schema.");
			return;
		}

		boolean isAtLeastOneSelected = false;
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				isAtLeastOneSelected = true;

			}
		}

		if (!isAtLeastOneSelected) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
		int index = 0;

		prevStartDate = null;
		boolean isChanged = false;

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector productLine = (Vector) saveList.get(i);
				isChanged = false;

				int customer_ID = (Integer) productLine.get(0);
				MBPartner bp = new MBPartner(Env.getCtx(), customer_ID, null);

				// WSearchEditor bpSearch = (WSearchEditor)productLine.get(3);
				// if(bpSearch.getValue() == null)
				// {
				// FDialog.error(m_WindowNo, form, "Error", "Plz set requested by.");
				// return;
				// }
				index = 0;
				WDateEditor startDate = (WDateEditor) productLine.get(1);
				if (startDate.getValue() == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please enter start date for " + bp.getValue() + "_" + bp.getName());
					return;
				}

				MRefList rflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);

				if (rflst.getValue().equals("TC")) {
					WDateEditor enddate = (WDateEditor) productLine.get(2);
					if (enddate.getValue() == null) {
						FDialog.error(m_WindowNo, form, "Error",
								"Please enter end date for " + bp.getValue() + "_" + bp.getName());
						return;
					}
					
					Timestamp stardate = (Timestamp)startDate.getValue();
					Timestamp endDate = (Timestamp)enddate.getValue();
					
					if (stardate.after(endDate)) {
						FDialog.error(m_WindowNo, form, "Error",
								"Please enter correct end date for " + bp.getValue() + "_" + bp.getName());
						return;
					}
				}

				// ======================= previous max date checking
				maxdocumentNo  = "";
				Timestamp stardate = (Timestamp)startDate.getValue();
				
				Timestamp maxdate = getMaxDateFromTempTable(customer_ID, rflst, (Integer) productLine.get(3));
				if(maxdate != null  && maxdate.after(stardate)) {
					
					FDialog.error(m_WindowNo, form, "Error",
							"Please enter correct start date for " + bp.getValue() + "_" + bp.getName()
							+" \nAlready entry exists in Document "+maxdocumentNo+" [ Date : "+maxdate+"] "
							);
					return;
				}
				
				if(maxdate != null  && maxdate.equals(stardate)) {
					
					FDialog.error(m_WindowNo, form, "Error",
							"Please enter correct start date for " + bp.getValue() + "_" + bp.getName()
							+" \nAlready entry exists in Document "+maxdocumentNo+" [ Date : "+maxdate+"] "
							);
					return;
				}
				
				//end

				// if(rflst.getName().contains("Tread")) {
				// if(rflst.getName().contains("Trade")) {
				if (rflst.getValue().equals("TT")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
						if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

							index = index + 1;
							Listbox categoryField = (Listbox) productLine.get(index + 3);

							ListItem listRegion = categoryField.getSelectedItem();
							Object salesOfficeFieldValue = null;
							KeyNamePair salesOfficeFieldKeyNamePair = null;
							int record_ID = 0;
							if (listRegion != null) {
								salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
								salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
								record_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
							}
							if (record_ID > 0) {
								MRefList rflst2 = new MRefList(Env.getCtx(), record_ID, null);
								if (rflst2.getValue().toLowerCase().equals("cash")) {
									//BigDecimal bal = getPLBalance(customer_ID);
									//if (bal.compareTo(Env.ZERO) != 1) {
									int p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
									BigDecimal bal = avilableBalance(customer_ID, p_C_Activity_ID);
									if (bal.compareTo(Env.ZERO) == 1) {
										/*  @12apr2023 blocked by ayesha
										FDialog.error(m_WindowNo, form, "Error",
												" Partner cash transfer not possible. "
												+ "\nBP: " + bp.getValue() + "_" + bp.getName() 
												+ "\nAvailable balance: " + bal
												+ "\nActivity : " + salesOfficeKeyNamePair[j].getName()
												);
										return;
										*/
									}
								}

								String heldup_history = getHeldUP(customer_ID, rflst, (Integer) productLine.get(3),
										salesOfficeKeyNamePair[j].getKey());

								String prevRef = "";
								if (prevRefList.get(i) != null) {
									Vector prevReflist = (Vector) prevRefList.get(i);
									prevRef = "" + prevReflist.get(j - 1);
									System.out.println(":======== prevRef ============= " + prevRef);

									if (prevRef.equals("N/A")) {

									}

									if (!prevRef.equals(rflst2.getValue())) {
										isChanged = true;
									}
								}

								/*
								 * if( heldup_history != null && heldup_history != "" &&
								 * heldup_history.toLowerCase().equals( rflst2.getValue().toLowerCase())) {
								 * FDialog.error(m_WindowNo, form, "Error",
								 * " Partner cash/credit transfer not possible, BP: "+bp.getValue()+"_"+bp.
								 * getName()); return; }
								 */

							}

						}

					}

					// ============check previous

					if (!isChanged) {
						FDialog.error(m_WindowNo, form, "Error",
								" No change found for BP: " + bp.getValue() + "_" + bp.getName());
						return;
					}

					index = 0;
					for (int j = 0; j < salesOfficeKeyNamePair.length && isChanged; j++) {
						if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

							index = index + 1;
							Listbox categoryField = (Listbox) productLine.get(index + 3);

							ListItem listRegion = categoryField.getSelectedItem();
							Object salesOfficeFieldValue = null;
							KeyNamePair salesOfficeFieldKeyNamePair = null;
							int record_ID = 0;
							if (listRegion != null) {
								salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
								salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
								record_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
							}
							if (record_ID > 0) {
								MRefList rflst2 = new MRefList(Env.getCtx(), record_ID, null);
								if (rflst2.getValue().toLowerCase().equals("cash")) {
									//BigDecimal bal = getPLBalance(customer_ID);
									//if (bal.compareTo(Env.ZERO) != 1) {
									int p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
									BigDecimal bal = avilableBalance(customer_ID, p_C_Activity_ID);
									if (bal.compareTo(Env.ZERO) == 1) {
										/*  @12apr2023 blocked by ayesha
										FDialog.error(m_WindowNo, form, "Error",
												" Partner cash transfer not possible. "
												+ "\nBP: " + bp.getValue() + "_" + bp.getName() 
												+ "\nAvailable balance: " + bal
												+ "\nActivity : " + salesOfficeKeyNamePair[j].getName()
												);
										return;
										*/
									}
								}

								String heldup_history = getHeldUP(customer_ID, rflst, (Integer) productLine.get(3),
										salesOfficeKeyNamePair[j].getKey());

								String prevRef = "";
								if (prevRefList.get(i) != null) {
									Vector prevReflist = (Vector) prevRefList.get(i);
									prevRef = "" + prevReflist.get(j - 1);
									System.out.println(":======== prevRef ============= " + prevRef);

									if (!prevRef.equals(rflst2.getValue())) {
										isChanged = true;

										if (heldup_history != null && heldup_history != "" && heldup_history
												.toLowerCase().equals(rflst2.getValue().toLowerCase())) {
											FDialog.error(m_WindowNo, form, "Error",
													" Partner cash/credit transfer not possible, (same record) BP: "
															+ bp.getValue() + "_" + bp.getName());
											return;
										}
									}
								}

								/*
								 * if( heldup_history != null && heldup_history != "" &&
								 * heldup_history.toLowerCase().equals( rflst2.getValue().toLowerCase())) {
								 * FDialog.error(m_WindowNo, form, "Error",
								 * " Partner cash/credit transfer not possible, BP: "+bp.getValue()+"_"+bp.
								 * getName()); return; }
								 */

							}

						}

					}

					// end
				}
				
				//Please check if partner has enough security deposit amount during credit amount entry
				if (rflst.getValue().equals("CL")) {
					int index2 = 0;
					int p_C_Activity_ID = 0;
					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
						if (salesOfficeKeyNamePair[j].getName() != null
								&& salesOfficeKeyNamePair[j].getName() != "") {
							if (salesOfficeKeyNamePair[j].getKey() > 0) {
								p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
								index2 = index2 + 1;

								WNumberEditor testQty = (WNumberEditor) productLine.get(index2 + 3);
								BigDecimal enteredamt = (BigDecimal) testQty.getValue();
								
								BigDecimal ssAmt = getSSAmt(customer_ID, p_C_Activity_ID);
								
								if(enteredamt != null && enteredamt.compareTo(ssAmt) == 1) {
									 
									FDialog.error(m_WindowNo, form, "Error",
											"Enough security deposit amount not exist. "
											+ "\nBP: " + bp.getValue() + "_" + bp.getName() 
											+ "\nSecurity deposit amount: " + ssAmt
											+ "\nActivity : " + salesOfficeKeyNamePair[j].getName()
											);
									
									return;
								}
							}
						}
					}
				}
			}
		}

		if (getDocTypeID() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " 'Partner Terms' Document type not found ");
			return;

		}

		int AD_Process_ID = getAD_Process_ID();
		int AD_Workflow_ID = getAD_WorkFlow_ID();

		if (AD_Process_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " 'Process_Partner_Terms' process not found ");
			return;
		}
		if (AD_Workflow_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " 'Process_Partner_Terms' workflow not found ");
			return;
		}

		int userId = Env.getAD_User_ID(Env.getCtx());
		// int approverID = getApprovalUserDoc(getDocTypeID(),userId);
		MUser user = new MUser(Env.getCtx(), userId, null);
		/*
		 * if( approverID <= 0 ) { FDialog.error(m_WindowNo, form, "Error",
		 * " Supervisor not found."); return; }
		 */
		if (Supervisor_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", " Supervisor not found.");
			return;
		}

		boolean isApproved = false;
		MUser Supuser = new MUser(Env.getCtx(), Supervisor_ID, null);
		MRole[] roles = getRoles(Supervisor_ID);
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
			return;
		}

		try {
			FDialog.ask(m_WindowNo, form, " Do you want to save ?", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						cmd_save();
					}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}

	}

	private Timestamp getMaxDateFromTempTable(int customer_ID, MRefList rflst, Integer integer) {
		
		Timestamp  date = null;

		String sql = "" 
		+ " select startdate, tm.documentno "
				+ " from   t_bpartner_termsline hline "
				+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
				+ " where  C_BPartner_ID = " + customer_ID
				+ " and hline.startdate = (select max(tbt.startdate) from t_bpartner_termsline  tbt join t_bpartner_terms tbt2 on (tbt2.t_bpartner_terms_id =tbt.t_bpartner_terms_id )  "
				+ "where  tbt.C_BPartner_ID = " + customer_ID + " and tbt.recordtype ='" + rflst.getValue() + "' "
				//+ "  and tbt2.docstatus = 'CO'  "
				+ " and (tbt.enddate is null or (now() between tbt.startdate and tbt.enddate)) )"
				+ " and hline.recordtype ='" + rflst.getValue() + "'   "
				// + "and hline.territory_id = " + territoryID
				//+ " and hline.C_Activity_ID = " + act_ID 
				+ " and tm.docstatus in ('CO' , 'IP' ) "
				+ " order by hline.startdate desc , hline.created desc ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				date = rs.getTimestamp(1);	
				maxdocumentNo = rs.getString(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
	
		return date;
	}

	private BigDecimal getSSAmt(int c_BPartner_ID, int p_C_Activity_ID) {
		
		BigDecimal Amt = Env.ZERO;
		
		String sql = "select\n"
				+ " 	coalesce(sum((coalesce(by_bank_guaranty,0) + coalesce(by_cheque,0))),0)\n"
				+ "from\n"
				+ "    t_security_status tss\n"
				+ "where\n"
				+ "    dateto >= now()::date\n"
				+ "    and c_bpartner_id = "+c_BPartner_ID+"\n"
				+ "    and c_activity_id = "+p_C_Activity_ID+"\n"
				+ " ";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, null);
            rs = pstmt.executeQuery();
            if (rs.next()) {
            	Amt =rs.getBigDecimal(1);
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
        return Amt;
	}

	private String getLastRef(int Customer, MRefList rflst, Integer integer, int act_ID) {

		String history = null;

		// if(rflst.getName().contains("Trade")) {
		if (rflst.getValue().equals("TT")) {

			String sql = "" + " select treadterms "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					+ " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					+ "where  C_BPartner_ID = " + Customer + " and recordtype ='" + rflst.getValue() + "' "
					+ " and (enddate is null or (now() between startdate and enddate)) )"
					+ " and (enddate is null or (now() between hline.startdate and enddate))"
					+ " and hline.recordtype ='" + rflst.getValue() + "'   "
					// + "and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc , hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		// else if(rflst.getName().contains("Exclusivity")) {
		else if (rflst.getValue().equals("ET")) {
			String sql = "" + " select exclucivity "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					+ " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					+ "where  C_BPartner_ID = " + Customer + " and recordtype ='" + rflst.getValue() + "' "
					+ " and (enddate is null or (now() between startdate and enddate)) )"
					+ " and (enddate is null or (now() between hline.startdate and enddate))"
					+ " and hline.recordtype ='" + rflst.getValue() + "'   "
					// + "and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc ,  hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		// else if(rflst.getName().contains("Credit")) {
		else if (rflst.getValue().equals("CL")) {
			String sql = "" + " select creditamount "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					+ " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					+ "where  C_BPartner_ID = " + Customer + " and recordtype ='" + rflst.getValue() + "' "
					+ " and (enddate is null or (now() between startdate and enddate)) )"
					+ " and (enddate is null or (now() between hline.startdate and enddate))"
					+ " and hline.recordtype ='" + rflst.getValue() + "'  "
					// + " and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc ,  hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		} else if (rflst.getValue().equals("TC")) {
			String sql = "" + " select creditamount "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					+ " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					+ "where  C_BPartner_ID = " + Customer + " and recordtype ='" + rflst.getValue() + "' "
					+ " and (enddate is null or (now() between startdate and enddate)) )"
					+ " and (enddate is null or (now() between hline.startdate and enddate))"
					+ " and hline.recordtype ='" + rflst.getValue() + "'  "
					// + " and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc ,  hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}

		return history;

	}

	private BigDecimal getPLBalance(int customer_ID) {
		BigDecimal amt = Env.ZERO;
		Timestamp now = new Timestamp(System.currentTimeMillis());

		String sql = " select consclosing from " + " partner_ledger_all(" + customer_ID + ", '"
				+ now.toString().substring(0, 10) + "'" + ", '" + now.toString().substring(0, 10) + "', 0) " + "";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					amt = rs.getBigDecimal(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return amt;
	}

	private void cmd_save() {
		int count = 0;
		Boolean IsCommit = true;
		try {

			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					Vector productLine = (Vector) saveList.get(i);

					MRefList rflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);
					int customer_ID = (Integer) productLine.get(0);
					MBPartner bp = new MBPartner(Env.getCtx(), customer_ID, null);
					
					WDateEditor startDate = (WDateEditor) productLine.get(1);
					if (startDate.getValue() == null) {
						FDialog.error(m_WindowNo, form, "Error",
								"Please enter start date for " + bp.getValue() + "_" + bp.getName());
						return;
					}
									
					if (rflst.getValue().equals("TC")) {
						WDateEditor enddate = (WDateEditor) productLine.get(2);
						if (enddate.getValue() == null) {
							FDialog.error(m_WindowNo, form, "Error",
									"Please enter end date for " + bp.getValue() + "_" + bp.getName());
							return;
						}
						
						Timestamp stardate = (Timestamp)startDate.getValue();
						Timestamp endDate = (Timestamp)enddate.getValue();
						
						if (stardate.after(endDate)) {
							FDialog.error(m_WindowNo, form, "Error",
									"Please enter correct end date for " + bp.getValue() + "_" + bp.getName());
							return;
						}
					}

					// =======================
					
					// if(rflst.getName().contains("Trade")) {
					if (rflst.getValue().equals("TT")) {

						Listbox categoryField = (Listbox) productLine.get(4);
						ListItem listRegion = categoryField.getSelectedItem();
						Object salesOfficeFieldValue = null;
						KeyNamePair salesOfficeFieldKeyNamePair = null;
						int record_ID = 0;
						if (listRegion != null) {
							salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
							salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
							record_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
						}
						if (record_ID > 0) {
							MRefList rflst2 = new MRefList(Env.getCtx(), record_ID, null);
							if (rflst2.getValue().toLowerCase().equals("cash")) {
								/*
								BigDecimal bal = getPLBalance(customer_ID);
								if (bal.compareTo(Env.ZERO) != 1) {
									FDialog.error(m_WindowNo, form, "Error", " Partner cash transfer not possible, BP: "
											+ bp.getValue() + "_" + bp.getName() + ", Legder balance: " + bal);
									return;
								}
								*/
							}
						}
					}
				}
			}

			trx = null;
			trx = Trx.get(Trx.createTrxName("DiscountReq"), true);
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}
			// end

			if (trx.isActive()) {
				int Submitted_By_ID = Env.getAD_User_ID(Env.getCtx());

				MRefList rflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);

				MbPartnerTerms history = new MbPartnerTerms(Env.getCtx(), 0, get_TrxName());
				history.setRecordType(rflst.getValue());
				history.setAD_Org_ID(salesOffice_ID);
				// history.setC_SalesRegion_ID(salesOffice_ID);
				history.setSubmitted_By_ID(Submitted_By_ID);
				history.setC_DocType_ID(getDocTypeID());
				history.setSupervisor_ID(Supervisor_ID);

				if (history.save()) {
					for (int i = 0; i < m_selectionList.size() && IsCommit; i++) {
						if (isSelectionSelected(m_selectionList.get(i))) {
							Vector productLine = (Vector) saveList.get(i);

							// if(rflst.getName().contains("Trade")) {
							if (rflst.getValue().equals("TT")) {

								int index = 0;
								int p_C_Activity_ID = 0;
								KeyNamePair[] salesOfficeKeyNamePair = getActivity();
								for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
									if (salesOfficeKeyNamePair[j].getName() != null
											&& salesOfficeKeyNamePair[j].getName() != "") {
										if (salesOfficeKeyNamePair[j].getKey() > 0) {
											p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
											index = index + 1;

											Listbox categoryField = (Listbox) productLine.get(index + 3);

											ListItem listRegion = categoryField.getSelectedItem();
											Object salesOfficeFieldValue = null;
											KeyNamePair salesOfficeFieldKeyNamePair = null;
											int record_ID = 0;
											if (listRegion != null) {
												salesOfficeFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
												salesOfficeFieldValue = salesOfficeFieldKeyNamePair.getKey();
												record_ID = Integer.valueOf(salesOfficeFieldValue + "").intValue();
											}
											if (record_ID > 0) {

												X_T_bPartner_TermsLine historyLine = new X_T_bPartner_TermsLine(
														Env.getCtx(), 0, get_TrxName());
												WDateEditor startDate = (WDateEditor) productLine.get(1);
												WDateEditor endDate = (WDateEditor) productLine.get(2);

												historyLine.setRecordType(rflst.getValue());
												historyLine.setCustomer_ID((Integer) productLine.get(0));
												historyLine.setC_BPartner_ID((Integer) productLine.get(0));
												historyLine.setStartDate((Timestamp) startDate.getValue());
												historyLine.setEndDate((Timestamp) endDate.getValue());
												historyLine.setterritory_ID((Integer) productLine.get(3));

												// historyLine.setT_SalesActivity_ID(salesOfficeKeyNamePair[j].getKey());
												historyLine.setC_Activity_ID(salesOfficeKeyNamePair[j].getKey());
												MRefList rflst2 = new MRefList(Env.getCtx(), record_ID, null);
												historyLine.setTreadTerms(rflst2.getValue());

												historyLine.setT_bPartner_Terms_ID(history.get_ID());

												if (!historyLine.save()) {
													IsCommit = false;
												} else {
													count = count + 1;
												}

											} else {
												// IsCommit= false;

												X_T_bPartner_TermsLine historyLine = new X_T_bPartner_TermsLine(
														Env.getCtx(), 0, get_TrxName());
												WDateEditor startDate = (WDateEditor) productLine.get(1);
												WDateEditor endDate = (WDateEditor) productLine.get(2);

												historyLine.setRecordType(rflst.getValue());
												historyLine.setCustomer_ID((Integer) productLine.get(0));
												historyLine.setC_BPartner_ID((Integer) productLine.get(0));
												historyLine.setStartDate((Timestamp) startDate.getValue());
												historyLine.setEndDate((Timestamp) endDate.getValue());
												historyLine.setterritory_ID((Integer) productLine.get(3));

												// historyLine.setT_SalesActivity_ID(salesOfficeKeyNamePair[j].getKey());
												historyLine.setC_Activity_ID(salesOfficeKeyNamePair[j].getKey());
												// MRefList rflst2 = new MRefList(Env.getCtx(), record_ID, null);
												historyLine.setTreadTerms("N/A");

												historyLine.setT_bPartner_Terms_ID(history.get_ID());

												if (!historyLine.save()) {
													IsCommit = false;
												} else {
													count = count + 1;
												}
											}
										}
									}
								}

								/*
								 * Checkbox testQty = (Checkbox) productLine.get(4); if(testQty.isSelected()) {
								 * historyLine.setTreadTerms("Cash"); }else {
								 * historyLine.setTreadTerms("Credit"); }
								 */
								//

							}
							// else if(rflst.getName().contains("Exclusivity")) {
							else if (rflst.getValue().equals("ET")) {

								int index = 0;
								int p_C_Activity_ID = 0;
								KeyNamePair[] salesOfficeKeyNamePair = getActivity();
								for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
									if (salesOfficeKeyNamePair[j].getName() != null
											&& salesOfficeKeyNamePair[j].getName() != "") {
										if (salesOfficeKeyNamePair[j].getKey() > 0) {
											p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
											index = index + 1;

											Checkbox testQty = (Checkbox) productLine.get(index + 3);

											X_T_bPartner_TermsLine historyLine = new X_T_bPartner_TermsLine(
													Env.getCtx(), 0, get_TrxName());
											WDateEditor startDate = (WDateEditor) productLine.get(1);
											WDateEditor endDate = (WDateEditor) productLine.get(2);

											historyLine.setRecordType(rflst.getValue());
											historyLine.setCustomer_ID((Integer) productLine.get(0));
											historyLine.setC_BPartner_ID((Integer) productLine.get(0));
											historyLine.setStartDate((Timestamp) startDate.getValue());
											historyLine.setEndDate((Timestamp) endDate.getValue());
											historyLine.setterritory_ID((Integer) productLine.get(3));

											// historyLine.setT_SalesActivity_ID(salesOfficeKeyNamePair[j].getKey());
											historyLine.setC_Activity_ID(salesOfficeKeyNamePair[j].getKey());
											historyLine.setExclucivity(isSelectionSelected(testQty));
											historyLine.setT_bPartner_Terms_ID(history.get_ID());

											if (!historyLine.save()) {
												IsCommit = false;
											} else {
												count = count + 1;
											}

											//
										}
									}
								}

							}
							// else if(rflst.getName().contains("Credit")) {
							else if (rflst.getValue().equals("CL")) {

								int index = 0;
								int p_C_Activity_ID = 0;
								KeyNamePair[] salesOfficeKeyNamePair = getActivity();
								for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
									if (salesOfficeKeyNamePair[j].getName() != null
											&& salesOfficeKeyNamePair[j].getName() != "") {
										if (salesOfficeKeyNamePair[j].getKey() > 0) {
											p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
											index = index + 1;

											WNumberEditor testQty = (WNumberEditor) productLine.get(index + 3);

											X_T_bPartner_TermsLine historyLine = new X_T_bPartner_TermsLine(
													Env.getCtx(), 0, get_TrxName());
											WDateEditor startDate = (WDateEditor) productLine.get(1);
											WDateEditor endDate = (WDateEditor) productLine.get(2);

											historyLine.setRecordType(rflst.getValue());
											historyLine.setCustomer_ID((Integer) productLine.get(0));
											historyLine.setC_BPartner_ID((Integer) productLine.get(0));
											historyLine.setStartDate((Timestamp) startDate.getValue());
											historyLine.setEndDate((Timestamp) endDate.getValue());
											historyLine.setterritory_ID((Integer) productLine.get(3));

											historyLine.setC_Activity_ID(salesOfficeKeyNamePair[j].getKey());

											historyLine.setCreditAmount((BigDecimal) testQty.getValue());

											historyLine.setT_bPartner_Terms_ID(history.get_ID());

											if (!historyLine.save()) {
												IsCommit = false;
											} else {
												count = count + 1;
											}

											//
										}
									}
								}
							} else if (rflst.getValue().equals("TC")) {

								int index = 0;
								int p_C_Activity_ID = 0;
								KeyNamePair[] salesOfficeKeyNamePair = getActivity();
								for (int j = 0; j < salesOfficeKeyNamePair.length && IsCommit; j++) {
									if (salesOfficeKeyNamePair[j].getName() != null
											&& salesOfficeKeyNamePair[j].getName() != "") {
										if (salesOfficeKeyNamePair[j].getKey() > 0) {
											p_C_Activity_ID = salesOfficeKeyNamePair[j].getKey();
											index = index + 1;

											WNumberEditor testQty = (WNumberEditor) productLine.get(index + 3);

											X_T_bPartner_TermsLine historyLine = new X_T_bPartner_TermsLine(
													Env.getCtx(), 0, get_TrxName());
											WDateEditor startDate = (WDateEditor) productLine.get(1);
											WDateEditor endDate = (WDateEditor) productLine.get(2);

											historyLine.setRecordType(rflst.getValue());
											historyLine.setCustomer_ID((Integer) productLine.get(0));
											historyLine.setC_BPartner_ID((Integer) productLine.get(0));
											historyLine.setStartDate((Timestamp) startDate.getValue());
											historyLine.setEndDate((Timestamp) endDate.getValue());
											historyLine.setterritory_ID((Integer) productLine.get(3));

											historyLine.setC_Activity_ID(salesOfficeKeyNamePair[j].getKey());

											historyLine.setCreditAmount((BigDecimal) testQty.getValue());

											historyLine.setT_bPartner_Terms_ID(history.get_ID());

											if (!historyLine.save()) {
												IsCommit = false;
											} else {
												count = count + 1;
											}
											//
										}
									}
								}
							}

						}
					}
					if (IsCommit == true) {

						int AD_Process_ID = getAD_Process_ID();
						int AD_Workflow_ID = getAD_WorkFlow_ID();
						MWorkflow workFlow = new MWorkflow(Env.getCtx(), AD_Workflow_ID, get_TrxName());

						ProcessInfo pi = new ProcessInfo("", AD_Process_ID, workFlow.getAD_Table_ID(),
								history.get_ID());
						MWFProcess mprocess = new MWFProcess(workFlow, pi, get_TrxName());

						boolean processed = mprocess.startWork();

						if (processed == false) {
							info = info + "<br><font color=red> @ERROR@ Doc ID : " + history.get_ID()
									+ " can not be completed.</font>";
							IsCommit = false;
						} else {

							// info=info+"<br> Bill Checking for Bill No : "+billNoField.getValue()+" is
							// completed and forwarded to "+usr.getName()+" for approval.</font>";
							// int approverID = getApprovalUser(history.get_ID());
							MUser user = MUser.get(Env.getCtx(), Supervisor_ID);
							if (user.getC_BPartner_ID() > 0) {
								MBPartner fw_bp = new MBPartner(Env.getCtx(), user.getC_BPartner_ID(), get_TrxName());
								info = info + " Forwarded To " + fw_bp.getName() + " for approval.";
							}
						}
						if (IsCommit == true) {
							trx.commit();
							info = info + "Save Successfully record " + history.getDocumentNo();
							FDialog.info(m_WindowNo, form, "Message", info);
							SessionManager.getAppDesktop().closeActiveWindow();
							saveList.clear();
							assignedTOList.clear();
							m_selectionList.clear();
							prevRefList.clear();
						} else {

							System.out.println(":========Transaction rollbacking start=============");
							try {
								trx.rollback();
								info = "Transaction Rolled Back.Could not save.";
								FDialog.error(m_WindowNo, form, "Message", info);
							} catch (Exception e1) {
								System.out.println("trx Rollback Excep" + e1.getMessage());
							}

						}
					}

				} else {
					IsCommit = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info + e1.getMessage());
					}

					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					FDialog.info(m_WindowNo, form, "info", info);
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
				FDialog.info(m_WindowNo, form, "info", info);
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

	private ArrayList m_selectionList = new ArrayList();
	Checkbox all = new Checkbox();
	Checkbox db = new Checkbox();
	private ArrayList prevRefList = new ArrayList();

	public void addAlreadyAssignedBPList() {
		if (assignedEmpListPanel != null) {
			assignedEmpListPanel.getChildren().clear();
		}

		if (assignedEmpRow != null) {
			assignedEmpRow.getChildren().clear();
		}

		if (assignedEmpRows != null) {
			assignedEmpRows.getChildren().clear();
		}

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		if (assignedTOList.size() > 0) {
			// assignedEmpRow = assignedEmpRows.newRow();
			productColRow1 = productRows1.newRow();
			productColRow1.setStyle("background: #D0E2EC ");

			/*
			 * Label t=new Label("Select"); t.setStyle("font-weight:bold");
			 * assignedEmpRow.appendCellChild(t,1);
			 */

			all = new Checkbox();
			all.setEnabled(true);
			all.addActionListener(this);

			all.setText("Select All ");
			all.setStyle("font-weight:bold; font-size: 10px");
			productColRow1.appendCellChild(all, 1);
			// assignedEmpRow.appendCellChild(t,1);

			Label t = new Label("Customer ");
			t.setStyle("font-weight:bold");
			productColRow1.appendCellChild(t, 3);

			t = new Label("Territory ");
			t.setStyle("font-weight:bold");
			productColRow1.appendCellChild(t, 2);

			t = new Label("Start Date");
			t.setStyle("font-weight:bold");
			productColRow1.appendCellChild(t, 2);

			if (typerflst != null && typerflst.getValue().equals("TC")) {
				t = new Label("End Date");
				t.setStyle("font-weight:bold");
				productColRow1.appendCellChild(t, 2);
			}

			/*
			 * t=new Label("Requested By"); t.setStyle("font-weight:bold");
			 * assignedEmpRow.appendCellChild(t,1);
			 * 
			 * 
			 * t=new Label("Existing Held Up"); t.setStyle("font-weight:bold");
			 * assignedEmpRow.appendCellChild(t,2);
			 */

			if (T_SalesDiscountType_ID > 0) {

				MRefList rflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);

				// if(rflst.getName().contains("Trade")) {
				if (rflst.getValue().equals("TT")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label(
									"Existing" + " (" + salesOfficeKeyNamePair[i].getName() + ")");
							Existing_Activity.setStyle("font-weight:bold");
							// productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold;  text-align: center;color: blue");
							productColRow1.appendCellChild(Activity, 2);
							ZKUpdateUtil.setHeight(Activity, "100%");

						}

					}

				}
				// else if(rflst.getName().contains("Exclusivity")) {
				else if (rflst.getValue().equals("ET")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label(
									"Existing" + " (" + salesOfficeKeyNamePair[i].getName() + ")");
							Existing_Activity.setStyle("font-weight:bold");
							// productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold;  text-align: center;color: blue");
							productColRow1.appendCellChild(Activity, 2);
						}

					}

				}
				// else if(rflst.getName().contains("Credit")) {
				else if (rflst.getValue().equals("CL")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label(
									"Existing" + " (" + salesOfficeKeyNamePair[i].getName() + ")");
							Existing_Activity.setStyle("font-weight:bold");
							// productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold;  text-align: center;color: blue");
							productColRow1.appendCellChild(Activity, 2);

						}

					}

				}

				else if (rflst.getValue().equals("TC")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label(
									"Existing" + " (" + salesOfficeKeyNamePair[i].getName() + ")");
							Existing_Activity.setStyle("font-weight:bold");
							// productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold;  text-align: center;color: blue");
							productColRow1.appendCellChild(Activity, 2);

						}

					}

				}

			}

			productColRow1 = productRows1.newRow();
			productColRow1.setStyle("background: #D0E2EC ");

			t = new Label();
			if (typerflst != null && typerflst.getValue().equals("TC")) {
				productColRow1.appendCellChild(t, 10);
			} else {
				productColRow1.appendCellChild(t, 8);
			}

			if (T_SalesDiscountType_ID > 0) {

				MRefList rflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);

				// if(rflst.getName().contains("Trade")) {
				if (rflst.getValue().equals("TT")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label("Existing");
							Existing_Activity.setStyle("font-weight:bold; text-align: center;color: green ");
							productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold; text-align: center;color: green");
							Activity.setValue("New");
							productColRow1.appendCellChild(Activity, 1);

						}

					}

				}
				// else if(rflst.getName().contains("Exclusivity")) {
				else if (rflst.getValue().equals("ET")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label("Existing");
							Existing_Activity.setStyle("font-weight:bold; text-align: center;color: green");
							productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold; text-align: center;color: green");
							Activity.setValue("New");
							productColRow1.appendCellChild(Activity, 1);
						}

					}

				}
				// else if(rflst.getName().contains("Credit")) {
				else if (rflst.getValue().contains("CL")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label("Existing");
							Existing_Activity.setStyle("font-weight:bold; text-align: center;color: green");
							productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold; text-align: center;color: green");
							Activity.setValue("New");
							productColRow1.appendCellChild(Activity, 1);

						}

					}

				}

				else if (rflst.getValue().equals("TC")) {

					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++) {
						// salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
						if (salesOfficeKeyNamePair[i].getName() != null && salesOfficeKeyNamePair[i].getName() != "") {
							Label Existing_Activity = new Label("Existing");
							Existing_Activity.setStyle("font-weight:bold; text-align: center;color: green");
							productColRow1.appendCellChild(Existing_Activity, 1);

							Label Activity = new Label("" + salesOfficeKeyNamePair[i].getName());
							Activity.setStyle("font-weight:bold; text-align: center;color: green");
							Activity.setValue("New");
							productColRow1.appendCellChild(Activity, 1);

						}

					}

				}

			}

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			// HeaderPanel.setStyle("height:90%;width:99.5%;");
			grpSelectProd1.appendChild(HeaderPanel);
			// end

			grpSelectProd1.setVisible(true);
			grpSelectProd1.appendChild(assignedEmpListPanel);
			// assignedEmpListPanel.setStyle("position:absolute;overflow:auto");
			assignedEmpListPanel.setStyle("height:70%; width:100%;position:absolute;overflow:auto");
			assignedEmpListPanel.appendChild(assignedEmpLayout);

		}

		for (int i = 0; i < selectedList.size(); i++) {
			if (isSelectionSelected(selectedCB.get(i))) {
				Vector productLine = (Vector) selectedList.get(i);

				Vector<Object> line = new Vector<Object>();
				Vector<Object> prline = new Vector<Object>();

				assignedEmpRow = assignedEmpRows.newRow();

				if (i % 2 == 0) {
					assignedEmpRow.setStyle("border-style: solid;border-width: .1px;border-color: #dcdcdc");
				} else {
					assignedEmpRow.setStyle("border-style: solid;border-width: .1px;border-color: #dcdcdc");
				}

				db = new Checkbox();
				db.setSelected(true);
				db.setEnabled(true);
				db.addActionListener(this);
				m_selectionList.add(db);
				assignedEmpRow.appendCellChild(db, 1);

				int supervisorID = (Integer) productLine.get(0);
				MBPartner terrOff = new MBPartner(Env.getCtx(), supervisorID, null);
				Label terrOfficer = new Label(terrOff.getValue() + "-" + terrOff.getName());
				assignedEmpRow.appendCellChild(terrOfficer, 3);
				line.add(supervisorID);

				int territoryID = (Integer) productLine.get(3);
				X_C_SalesRegion region = new X_C_SalesRegion(Env.getCtx(), territoryID, null);
				Label terr = new Label(region.getName());
				assignedEmpRow.appendCellChild(terr, 2);

				WDateEditor startDate = (WDateEditor) productLine.get(1);
				WDateEditor endDate = (WDateEditor) productLine.get(2);

				WDateEditor dateStartField_1 = new WDateEditor();
				assignedEmpRow.appendCellChild(dateStartField_1.getComponent(), 2);
				line.add(dateStartField_1);
				dateStartField_1.setValue(startDate.getValue());

				WDateEditor dateStartField_2 = new WDateEditor();
				line.add(dateStartField_2);
				dateStartField_2.setValue(endDate.getValue());
				if (typerflst != null && typerflst.getValue().equals("TC")) {					
					assignedEmpRow.appendCellChild(dateStartField_2.getComponent(), 2);					
				}

				line.add(territoryID);

				// assignedEmpRow.appendCellChild(History,2);

				MRefList rflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);

				/*
				 * //Checkbox treadtermsField = new Checkbox(); Listbox treadtermsField = new
				 * Listbox(); KeyNamePair[] discountTypeKeyNamePair = getTreadTerms();
				 * treadtermsField.setRows(1); treadtermsField.setMold("select");
				 * //treadtermsField.setWidth("190px");
				 * 
				 * for (int j = 0; j < discountTypeKeyNamePair.length; j++) {
				 * treadtermsField.appendItem(discountTypeKeyNamePair[j].getName(),
				 * discountTypeKeyNamePair[j]); } line.add(treadtermsField);
				 * 
				 * Checkbox exclusivityField = new Checkbox(); line.add(exclusivityField);
				 * 
				 * WNumberEditor CrLmtField = new WNumberEditor(); line.add(CrLmtField);
				 */
				// ==================

				// if(rflst.getName().contains("Trade")) {
				if (rflst.getValue().equals("TT")) {
					int index2 = 0;
					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
						if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {
							index2 = index2 + 1;
							String heldup_history = getHeldUP(supervisorID, rflst, territoryID,
									salesOfficeKeyNamePair[j].getKey());

							if (heldup_history == null ) {
								heldup_history = "";
							}
							
							if (heldup_history.equals("N/A")) {
								heldup_history = "";
							}

							Label History = new Label(heldup_history);
							History.setStyle("font-weight:bold");
							assignedEmpRow.appendCellChild(History.rightAlign(), 1);

							Listbox treadtermsField = new Listbox();
							KeyNamePair[] discountTypeKeyNamePair = getTreadTerms();
							treadtermsField.setRows(1);
							treadtermsField.setMold("select");
							// treadtermsField.setWidth("190px");

							for (int k = 0; k < discountTypeKeyNamePair.length; k++) {
								treadtermsField.appendItem(discountTypeKeyNamePair[k].getName(),
										discountTypeKeyNamePair[k]);
							}
							assignedEmpRow.appendCellChild(treadtermsField, 1);

							Listbox testQty = (Listbox) productLine.get(index2+3);
							treadtermsField.setSelectedIndex(testQty.getSelectedIndex());

							// line.add(salesOfficeKeyNamePair[j].getKey()); //5,6,7
							line.add(treadtermsField);

							prline.add(heldup_history);

						}

					}

				}
				// else if(rflst.getName().contains("Exclusivity")) {
				else if (rflst.getValue().equals("ET")) {
					int index2 = 0;
					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
						if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {
							index2 = index2 + 1;
							String heldup_history = getHeldUP(supervisorID, rflst, territoryID,
									salesOfficeKeyNamePair[j].getKey());

							Label History = new Label(heldup_history);
							History.setStyle("font-weight:bold");
							assignedEmpRow.appendCellChild(History.rightAlign(), 1);

							Checkbox exclusivityField = new Checkbox();

							assignedEmpRow.appendCellChild(exclusivityField, 1);

							Checkbox testQty = (Checkbox) productLine.get(index2+3);
							exclusivityField.setSelected(testQty.isSelected());

							// line.add(salesOfficeKeyNamePair[j].getKey()); //7,8,9,
							line.add(exclusivityField);

							prline.add(heldup_history);

						}

					}

				}
				// else if(rflst.getName().contains("Credit")) {
				else if (rflst.getValue().equals("CL")) {
					int index2 = 0;
					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
						if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {
							index2 = index2 + 1;
							String heldup_history = getHeldUP(supervisorID, rflst, territoryID,
									salesOfficeKeyNamePair[j].getKey());

							Label History = new Label(heldup_history);
							History.setStyle("font-weight:bold");
							assignedEmpRow.appendCellChild(History.rightAlign(), 1);

							WNumberEditor CrLmtField = new WNumberEditor("CrLmtField", false, false, false,DisplayType.Integer, "CrLmtField");

							CrLmtField.setValue(new BigDecimal(0.0));
							assignedEmpRow.appendCellChild(CrLmtField.getComponent(), 1);

							WNumberEditor testQty = (WNumberEditor) productLine.get(index2+3);
							CrLmtField.setValue(testQty.getValue());

							// line.add(salesOfficeKeyNamePair[j].getKey()); //7,8,9,
							line.add(CrLmtField);

							prline.add(heldup_history);

						}

					}

				} else if (rflst.getValue().equals("TC")) {
					int index2 = 0;
					KeyNamePair[] salesOfficeKeyNamePair = getActivity();
					for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
						if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {
							index2 = index2 + 1;
							String heldup_history = getHeldUP(supervisorID, rflst, territoryID,
									salesOfficeKeyNamePair[j].getKey());

							Label History = new Label(heldup_history);
							History.setStyle("font-weight:bold");
							assignedEmpRow.appendCellChild(History.rightAlign(), 1);

							WNumberEditor CrLmtField = new WNumberEditor("CrLmtField", false, false, false,DisplayType.Integer, "CrLmtField");

							CrLmtField.setValue(new BigDecimal(0.0));
							assignedEmpRow.appendCellChild(CrLmtField.getComponent(), 1);

							WNumberEditor testQty = (WNumberEditor) productLine.get(index2+3);
							CrLmtField.setValue(testQty.getValue());

							// line.add(salesOfficeKeyNamePair[j].getKey()); //7,8,9,
							line.add(CrLmtField);

							prline.add(heldup_history);

						}

					}

				}
				saveList.add(line);

				prevRefList.add(prline);

			}
		}

		for (int i = 0; i < assignedTOList.size(); i++) {

			int t_supervisor_id = ((Integer) assignedTOList.get(i));
			X_T_CustomerAssignment supervisor = new X_T_CustomerAssignment(Env.getCtx(), t_supervisor_id, null);

			boolean isFound = false;
			if (saveList.size() > 0) {
				for (int j = 0; j < saveList.size(); j++) {
					Vector productLine = (Vector) saveList.get(j);
					int custID = (Integer) productLine.get(0);
					if (custID == supervisor.getC_BPartner_ID()) {
						// System.out.println("------6666");
						isFound = true;
						break;
					}

				}
			}
			if (isFound == true) {
				continue;
			}
			assignedEmpRow = assignedEmpRows.newRow();

			if (i % 2 == 0) {
				assignedEmpRow.setStyle("border-style: solid;border-width: .1px;border-color: #dcdcdc");
			} else {
				assignedEmpRow.setStyle("border-style: solid;border-width: .1px;border-color: #dcdcdc");
			}

			db = new Checkbox();
			// db.setSelected(true);
			db.setEnabled(true);
			db.addActionListener(this);
			m_selectionList.add(db);
			assignedEmpRow.appendCellChild(db, 1);

			Vector<Object> line = new Vector<Object>();

			Vector<Object> prline = new Vector<Object>();

			MBPartner terrOff = new MBPartner(Env.getCtx(), supervisor.getC_BPartner_ID(), null);
			Label terrOfficer = new Label(terrOff.getValue() + "-" + terrOff.getName());
			assignedEmpRow.appendCellChild(terrOfficer, 3);
			line.add(supervisor.getC_BPartner_ID());

			X_C_SalesRegion region = new X_C_SalesRegion(Env.getCtx(), supervisor.getterritory_ID(), null);
			Label terr = new Label(region.getName());
			assignedEmpRow.appendCellChild(terr, 2);
			System.out.println(region.getName());

			WDateEditor dateStartField_1 = new WDateEditor();
			assignedEmpRow.appendCellChild(dateStartField_1.getComponent(), 2);
			line.add(dateStartField_1);
			if (dateStartField.getValue() != null)
				dateStartField_1.setValue(dateStartField.getValue());

			WDateEditor dateStartField_2 = new WDateEditor();
			line.add(dateStartField_2);
			if (dateEndField.getValue() != null)
				dateStartField_2.setValue(dateEndField.getValue());
			
			if (typerflst != null && typerflst.getValue().equals("TC")) {
				assignedEmpRow.appendCellChild(dateStartField_2.getComponent(), 2);
			}

			/*
			 * int AD_Column_ID = 2893; MLookup lookupBP = MLookupFactory.get (Env.getCtx(),
			 * m_WindowNo, 0, AD_Column_ID, DisplayType.Search); WSearchEditor reqBySearch_1
			 * = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
			 * assignedEmpRow.appendCellChild(reqBySearch_1.getComponent(),1);
			 * line.add(reqBySearch_1); if(req_BP > 0) { reqBySearch_1.setValue(req_BP); }
			 * 
			 * 
			 * 
			 * 
			 * String heldup_history = getHeldUP(supervisor.getC_BPartner_ID()); Label
			 * History=new Label(heldup_history); History.setStyle("font-weight:bold");
			 * assignedEmpRow.appendCellChild(History,2);
			 */

			// KeyNamePair[] salesOfficeKeyNamePair = getSalesActivity();

			line.add(supervisor.getterritory_ID());

			MRefList rflst = new MRefList(Env.getCtx(), T_SalesDiscountType_ID, null);

			/*
			 * //Checkbox treadtermsField = new Checkbox(); Listbox treadtermsField = new
			 * Listbox(); KeyNamePair[] discountTypeKeyNamePair = getTreadTerms();
			 * treadtermsField.setRows(1); treadtermsField.setMold("select");
			 * //treadtermsField.setWidth("190px");
			 * 
			 * for (int j = 0; j < discountTypeKeyNamePair.length; j++) {
			 * treadtermsField.appendItem(discountTypeKeyNamePair[j].getName(),
			 * discountTypeKeyNamePair[j]); } line.add(treadtermsField);
			 * 
			 * Checkbox exclusivityField = new Checkbox(); line.add(exclusivityField);
			 * 
			 * WNumberEditor CrLmtField = new WNumberEditor(); line.add(CrLmtField);
			 */

			// if(rflst.getName().contains("Trade")) {
			if (rflst.getValue().equals("TT")) {

				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

						String heldup_history = getHeldUP(supervisor.getC_BPartner_ID(), rflst,
								supervisor.getterritory_ID(), salesOfficeKeyNamePair[j].getKey());

						Label History = new Label(heldup_history);
						History.setStyle("font-weight:bold");
						assignedEmpRow.appendCellChild(History.rightAlign(), 1);

						Listbox treadtermsField = new Listbox();
						KeyNamePair[] discountTypeKeyNamePair = getTreadTerms();
						treadtermsField.setRows(1);
						treadtermsField.setMold("select");
						// treadtermsField.setWidth("190px");

						for (int k = 0; k < discountTypeKeyNamePair.length; k++) {
							treadtermsField.appendItem(discountTypeKeyNamePair[k].getName(),
									discountTypeKeyNamePair[k]);

							if (discountTypeKeyNamePair[k].getName() != null && heldup_history != null
									&& discountTypeKeyNamePair[k].getName().toLowerCase()
											.equals(heldup_history.toLowerCase())) {
								treadtermsField.setSelectedIndex(k);
							}
						}

						assignedEmpRow.appendCellChild(treadtermsField, 1);

						// line.add(salesOfficeKeyNamePair[j].getKey());
						line.add(treadtermsField);

						prline.add(heldup_history);

					}

				}

			}
			// else if(rflst.getName().contains("Exclusivity")) {
			else if (rflst.getValue().equals("ET")) {

				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

						String heldup_history = getHeldUP(supervisor.getC_BPartner_ID(), rflst,
								supervisor.getterritory_ID(), salesOfficeKeyNamePair[j].getKey());

						Label History = new Label(heldup_history);
						History.setStyle("font-weight:bold");
						assignedEmpRow.appendCellChild(History.rightAlign(), 1);

						Checkbox exclusivityField = new Checkbox();
						assignedEmpRow.appendCellChild(exclusivityField, 1);

						if (heldup_history != null) {
							if (heldup_history.equals("Y")) {
								exclusivityField.setSelected(true);
							} else
								exclusivityField.setSelected(false);
						}

						// line.add(salesOfficeKeyNamePair[j].getKey());
						line.add(exclusivityField);

						prline.add(heldup_history);

					}

				}

			}
			// else if(rflst.getName().contains("Credit")) {
			else if (rflst.getValue().equals("CL")) {

				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

						String heldup_history = getHeldUP(supervisor.getC_BPartner_ID(), rflst,
								supervisor.getterritory_ID(), salesOfficeKeyNamePair[j].getKey());

						Label History = new Label(heldup_history);
						History.setStyle("font-weight:bold");
						assignedEmpRow.appendCellChild(History.rightAlign(), 1);

						//WNumberEditor CrLmtField = new WNumberEditor();
						WNumberEditor CrLmtField = new WNumberEditor("CrLmtField", false, false, false,DisplayType.Integer, "CrLmtField");

						CrLmtField.setValue(new BigDecimal(0.0));
						assignedEmpRow.appendCellChild(CrLmtField.getComponent(), 1);

						if (heldup_history != null) {
							BigDecimal helup = new BigDecimal(heldup_history);
							CrLmtField.setValue(helup);
						}

						// line.add(salesOfficeKeyNamePair[j].getKey());
						line.add(CrLmtField);

						prline.add(heldup_history);

					}

				}

			} else if (rflst.getValue().equals("TC")) {

				KeyNamePair[] salesOfficeKeyNamePair = getActivity();
				for (int j = 0; j < salesOfficeKeyNamePair.length; j++) {
					if (salesOfficeKeyNamePair[j].getName() != null && salesOfficeKeyNamePair[j].getName() != "") {

						String heldup_history = getHeldUP(supervisor.getC_BPartner_ID(), rflst,
								supervisor.getterritory_ID(), salesOfficeKeyNamePair[j].getKey());

						Label History = new Label(heldup_history);
						History.setStyle("font-weight:bold");
						assignedEmpRow.appendCellChild(History.rightAlign(), 1);

						//WNumberEditor CrLmtField = new WNumberEditor();
						WNumberEditor CrLmtField = new WNumberEditor("CrLmtField", false, false, false,DisplayType.Integer, "CrLmtField");

						CrLmtField.setValue(new BigDecimal(0.0));
						assignedEmpRow.appendCellChild(CrLmtField.getComponent(), 1);

						if (heldup_history != null) {
							BigDecimal helup = new BigDecimal(heldup_history);
							CrLmtField.setValue(helup);
						}

						// line.add(salesOfficeKeyNamePair[j].getKey());
						line.add(CrLmtField);

						prline.add(heldup_history);

					}

				}

			}
			saveList.add(line);

			prevRefList.add(prline);
		}
	}

	private String getHeldUP(int Customer, MRefList rflst, int territoryID, int act_ID) {
		String history = null;

		// if(rflst.getName().contains("Trade")) {
		if (rflst.getValue().equals("TT")) {

			String sql = "" + " select treadterms "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					/*
					 * + " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					 * + "where  C_BPartner_ID = " + Customer +
					 * " and recordtype ='"+rflst.getValue()+"' " +
					 * " and (enddate is null or (now() between startdate and enddate)) )" +
					 * " and (enddate is null or (now() between hline.startdate and enddate))"
					 */
					+ " and hline.startdate = (select max(tbt.startdate) from t_bpartner_termsline  tbt join t_bpartner_terms tbt2 on (tbt2.t_bpartner_terms_id =tbt.t_bpartner_terms_id )  "
					+ "where  tbt.C_BPartner_ID = " + Customer + " and tbt.recordtype ='" + rflst.getValue() + "' "
					+ "  and tbt2.docstatus = 'CO'  "
					+ " and (tbt.enddate is null or (now() between tbt.startdate and tbt.enddate)) )"
					+ " and hline.recordtype ='" + rflst.getValue() + "'   "
					// + "and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc , hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
					if (history.equals("N/A")) {
						history = "";
					}
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		// else if(rflst.getName().contains("Exclusivity")) {
		else if (rflst.getValue().equals("ET")) {
			String sql = "" + " select exclucivity "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					/*
					 * + " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					 * + "where  C_BPartner_ID = " + Customer +
					 * " and recordtype ='"+rflst.getValue()+"' " +
					 * " and (enddate is null or (now() between startdate and enddate)) )"
					 */
					+ " and hline.startdate = (select max(tbt.startdate) from t_bpartner_termsline  tbt join t_bpartner_terms tbt2 on (tbt2.t_bpartner_terms_id =tbt.t_bpartner_terms_id )  "
					+ "where  tbt.C_BPartner_ID = " + Customer + " and tbt.recordtype ='" + rflst.getValue() + "' "
					+ "  and tbt2.docstatus = 'CO'  "
					+ " and (tbt.enddate is null or (now() between tbt.startdate and tbt.enddate)) )"
					+ " and (enddate is null or (now() between hline.startdate and enddate))"
					+ " and hline.recordtype ='" + rflst.getValue() + "'   "
					// + "and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc ,  hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		// else if(rflst.getName().contains("Credit")) {
		else if (rflst.getValue().equals("CL")) {
			String sql = "" + " select creditamount "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					/*
					 * + " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					 * + "where  C_BPartner_ID = " + Customer +
					 * " and recordtype ='"+rflst.getValue()+"' " +
					 * " and (enddate is null or (now() between startdate and enddate)) )"
					 */
					+ " and hline.startdate = (select max(tbt.startdate) from t_bpartner_termsline  tbt join t_bpartner_terms tbt2 on (tbt2.t_bpartner_terms_id =tbt.t_bpartner_terms_id )  "
					+ "where  tbt.C_BPartner_ID = " + Customer + " and tbt.recordtype ='" + rflst.getValue() + "' "
					+ "  and tbt2.docstatus = 'CO'  "
					+ " and (tbt.enddate is null or (now() between tbt.startdate and tbt.enddate)) )"
					+ " and (enddate is null or (now() between hline.startdate and enddate))"
					+ " and hline.recordtype ='" + rflst.getValue() + "'  "
					// + " and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc ,  hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		} else if (rflst.getValue().equals("TC")) {
			String sql = "" + " select creditamount "
			// + " string_agg(activity.name || ':' || amount ,',') "
					+ " from " + " t_bpartner_termsline hline "
					+ "join T_bPartner_Terms tm on(tm.T_bPartner_Terms_ID = hline.T_bPartner_Terms_ID)"
					// + " join T_Salesactivity activity on activity.T_Salesactivity_id =
					// hline.T_Salesactivity_id "
					+ " where  C_BPartner_ID = " + Customer
					/*
					 * + " and hline.startdate = (select max(startdate) from t_bpartner_termsline  "
					 * + "where  C_BPartner_ID = " + Customer +
					 * " and recordtype ='"+rflst.getValue()+"' " +
					 * " and (enddate is null or (now() between startdate and enddate)) )"
					 */
					+ " and hline.startdate = (select max(tbt.startdate) from t_bpartner_termsline  tbt join t_bpartner_terms tbt2 on (tbt2.t_bpartner_terms_id =tbt.t_bpartner_terms_id )  "
					+ "where  tbt.C_BPartner_ID = " + Customer + " and tbt.recordtype ='" + rflst.getValue() + "' "
					+ "  and tbt2.docstatus = 'CO'  "
					+ " and (tbt.enddate is null or (now() between tbt.startdate and tbt.enddate)) )"
					+ " and (enddate is null or (now() between hline.startdate and enddate))"
					+ " and hline.recordtype ='" + rflst.getValue() + "'  "
					// + " and hline.territory_id = " + territoryID
					+ " and hline.C_Activity_ID = " + act_ID + " and tm.docstatus='CO' "
					+ " order by hline.startdate desc ,  hline.created desc ";
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					history = rs.getString(1);
				}

				rs.close();
				pstmt.close();
			} catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}

		return history;
	}

	private KeyNamePair[] getActivity() {

		/*
		 * String sql = "" + " select c_activity_id,name from c_activity   " +
		 * " where name like 'Broiler' or name like '%Cattle%'" +
		 * " or name like 'Fish%'" + " Order by name";
		 */
		String sql = "" + " select c_activity_id,name from c_activity   " + " where "
				+ " (name like '%Feed' or name like '%Cattle%'"
				// + " or name like 'Fish%' "
				+ " or name like '%Duck%' )" + " and Description like '%.%'      " + " Order by Description ";

		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getSalesActivity() {

		String sql = "" + " select T_Salesactivity_ID,name from T_Salesactivity   " + " where AD_Client_ID = 1000000"
				+ " Order by sequence";
		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getCategory() {

		String sql = "" + " select m_product_category_id,name from m_product_category   "
				+ " where AD_Client_ID = 1000000" + " Order by name";
		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getSalesOffice() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		int AD_Role_ID = Env.getAD_Role_ID(Env.getCtx());
		MRole role = new MRole(Env.getCtx(), AD_Role_ID, null);
		String sql = "" + " Select 	distinct salesOffice_ID,sof.name as salesOffice  "
				+ " from 	T_SalesOfficeAssign so "
				+ " join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID) "
				+ " join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID) "
				+ " WHERE so.isActive='Y'and so.AD_Client_ID=" + AD_Client_ID + " and " + " sof.AD_Org_ID in"
				+ "(select ad_org_id from AD_Role_OrgAccess where ad_role_id = " + AD_Role_ID
				+ "  union   select ad_org_id from ad_user_orgaccess where ad_user_ID =  " + AD_User_ID
				+ ") order by salesOffice";
		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getTerritory(int salesOfficeID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());
		String sql = " Select  territory_ID,tr.name as territory   " + " from 	T_SalesOfficeAssign so  "
				+ " join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID)  "
				+ " join C_SalesRegion tr on (so.territory_ID=tr.C_SalesRegion_ID)  "
				+ " join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID)  "
				+ " WHERE so.isActive='Y'and so.AD_Client_ID=" + AD_Client_ID + " and salesOffice_ID=" + salesOfficeID +
				// " and sof.AD_Org_ID="+AD_Org_ID+
				" order by territory ";

		System.out.println("sql ::: " + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	private void getAssignedASO_List(String com_name) {

		ArrayList assignedASO_List = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = "";

		if (salesOffice_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Sales Office First.");
			return;
		}

		if (C_BPartner_ID > 0 && com_name != "") {
			if (assignedTOList.size() > 0) {
				for (int j = 0; j < assignedTOList.size(); j++) {
					int t_supervisor_id = ((Integer) assignedTOList.get(j));

					X_T_CustomerAssignment supervisor = new X_T_CustomerAssignment(Env.getCtx(), t_supervisor_id, null);

					if (C_BPartner_ID == supervisor.getC_BPartner_ID()) {
						bpartnerSearch.setValue(null);
						FDialog.error(m_WindowNo, form, "Error", "This Business Partner Already Exists.");
						return;
					}
				}
			}

			sql = "" + "Select T_CustomerAssignment_ID " + " from T_CustomerAssignment cst "
					+ " join C_BPartner bp on(bp.C_BPartner_ID = cst.C_BPartner_ID)" + " where cst.ad_client_id = "
					+ AD_Client_ID + " and cst.C_BPartner_ID = " + C_BPartner_ID + " and territory_ID in  (" + com_name
					+ ") and (datefinish is null or datefinish >= (select now()) ) " + " Order by bp.value ";
			;
		} else if (com_name != "") {
			String whrQry = "";
			if (C_BPartner_ID > 0) {
				whrQry = " and cst.C_BPartner_ID = " + C_BPartner_ID;
			}

			sql = "" + "Select T_CustomerAssignment_ID " + " from T_CustomerAssignment cst "
					+ " join C_BPartner bp on(bp.C_BPartner_ID = cst.C_BPartner_ID)" + " where cst.ad_client_id = "
					+ AD_Client_ID + " and territory_ID in (" + com_name
					+ ") and (datefinish is null or datefinish >= (select now()) ) " + " " + whrQry
					+ "  Order by bp.value ";
			;
			;
		} else if (salesOffice_ID > 0) {
			String whrQry = "";
			if (C_BPartner_ID > 0) {
				whrQry = " and cst.C_BPartner_ID = " + C_BPartner_ID;
			}

			sql = "" + "Select T_CustomerAssignment_ID from T_CustomerAssignment cst "
					+ " join C_BPartner bp on(bp.C_BPartner_ID = cst.C_BPartner_ID)" + "" + " where cst.ad_client_id = "
					+ AD_Client_ID + " and territory_ID in " + " ( Select  territory_ID  "
					+ " from 	T_SalesOfficeAssign so  "
					+ " join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID)  "
					+ " join C_SalesRegion tr on (so.territory_ID=tr.C_SalesRegion_ID)  "
					+ " join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID)  "
					+ " WHERE so.isActive='Y'and so.AD_Client_ID=" + AD_Client_ID + " and salesOffice_ID="
					+ salesOffice_ID + " and sof.AD_Org_ID=" + AD_Org_ID + " )"
					+ " and (datefinish is null or datefinish >= (select now()) ) " + " " + whrQry
					+ "  Order by bp.value ";
			;

		}
		// if(dateStartField.getValue() != null)
		// sql=sql+" and (datefinish is null or datefinish >=
		// '"+dateStartField.getValue()+"' ) " ;
		// sql = sql+" order by C_BPartner_ID";

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				assignedTOList.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return;
	}

	private int getApprovalUser(int docID) {
		int supervisor_id = 0;
		int userId = Env.getAD_User_ID(Env.getCtx());
		String sql = "SELECT supervisor_ID " + "FROM T_DocWiseSupervisor " + "WHERE AD_User_ID= " + userId
				+ " AND C_Doctype_ID=(Select C_Doctype_ID from T_bPartner_Terms where T_bPartner_Terms_ID=" + docID
				+ ")";
		;

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, get_TrxName());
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

	private int getAD_WorkFlow_ID() {
		int AD_WorkFlow_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Partner_Terms' ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID = rs.getInt(1);
			}
			// rs.close();
			// pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_WorkFlow_ID;
	}

	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process_Partner_Terms' ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID = rs.getInt(1);
			}
			// rs.close();
			// pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_Process_ID;
	}

	private int getDocTypeID() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int docType_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("select C_DocType_ID from C_DocType where name like 'Partner Terms' " + " and AD_Client_ID = "
				+ AD_Client_ID);
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				docType_ID = rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return docType_ID;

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

	// ==============by ayesha
	private int getApprovalUserDoc(int docTypeID, int userId) {
		int supervisor_id = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		String sql = "SELECT supervisor_ID " + "FROM T_DocWiseSupervisor " + "WHERE AD_User_ID= " + userId
				+ " AND C_Doctype_ID= " + docTypeID + "";

		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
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

	// --Ayesha for checking role amount of supervisor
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

	private KeyNamePair[] getTreadTerms() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "select lst.ad_ref_list_ID , lst.name\n" + "from ad_ref_list lst \n"
				+ " join ad_reference ref on(lst.ad_reference_ID = ref.ad_reference_ID)\n"
				+ " where ref.name='Trade Terms' and lst.name != 'N/A' " + " order by name";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getForward(int salesoffc_ID) {

		int bp_ID = 0;
		int Submitted_By_ID = Env.getAD_User_ID(Env.getCtx());
		MUser usr = new MUser(Env.getCtx(), Submitted_By_ID, null);
		bp_ID = usr.getC_BPartner_ID();

		String sql = "select distinct au.ad_user_ID, cb.name\n" + "from t_docwisesupervisor td \n"
				+ "join c_bpartner cb on(td.approver1_id = cb.c_bpartner_id)\n"
				+ "join ad_user au on(au.c_bpartner_id = cb.c_bpartner_id)\n" + "and td.ad_org_id = " + salesoffc_ID
				+ " and td.c_doctype_id = " + getDocTypeID() + "\n" + "and au.isactive ='Y' " + "and td.isactive ='Y' "
				+ " and td.approver1_id != " + bp_ID + "";

		return DB.getKeyNamePairs(sql, true);
	}
	
	//================== cr balance change
	BigDecimal avilableBalance=Env.ZERO;
	private BigDecimal avilableBalance(int bpID, int ActivityID)
	{
		String sql ="select (coalesce(balance,0)) as availableamt  "
				+ " from c_bpartner_activity where c_bpartner_id="+bpID+" and  c_activity_id = "+ActivityID+"";
		avilableBalance=DB.getSQLValueBD(get_TrxName(), sql);
		
		if(avilableBalance == null) {
			avilableBalance=Env.ZERO;
		}
		
		return avilableBalance;
	}
	// end
}
