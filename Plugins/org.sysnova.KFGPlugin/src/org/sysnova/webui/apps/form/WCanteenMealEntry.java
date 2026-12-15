package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Combobox;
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
import org.compiere.model.GridField;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUser;
import org.sysnova.model.X_T_CanteenMealEntry;
import org.sysnova.webui.factory.CanteenMealEntry;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import java.util.Map;

import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;
/*
 * 
 * @version v 1.0.0 2016/07/15 
 * Updated by shyamal 
 */
/*
 * 2024-06-08 open
 * 2024-07-27 open @25jul2024
 * 2025-05-24 open @22may2024
  * 2025-12-27 open @23Dec2024
  * 23-May-2026 open
 */
public class WCanteenMealEntry extends CanteenMealEntry implements IFormController, EventListener<Event> , ValueChangeListener 
{
	int allowHours=5;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCanteenMealEntry.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label deptLabel = new Label();
	private WEditor deptField;
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	Properties ctx = Env.getCtx();
	GridField m_gridField=null;
    
    private Label dateLabelFrom = new Label();
    private Label dateLabelTo = new Label();
	private WDateEditor dateFieldFrom = new WDateEditor();
	private WDateEditor dateFieldTo = new WDateEditor();
	
	Panel parameterPanel = new Panel();
	private int AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
	private int HR_Department_ID=0;
	private Timestamp dateFrom=null;
	private Timestamp dateTo=null;
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	private String info="";
	int M_Production_ID=0;
	HashMap givenProductList_hm=new HashMap();
	int statusID=0;
	boolean isSave=false;
	boolean isEntered=false;
	String versionNo="v 1.4.1 2010/12/21";
	HashMap  totalQtyMap=new HashMap ();
	private Combobox shift = new Combobox();
	private String 			m_Shift = null;
	ArrayList data=new ArrayList();
	TreeMap<Integer, Vector> selections = new TreeMap<Integer, Vector>();
	TreeMap<Integer, Vector> productMap = new TreeMap<Integer, Vector>();
	private boolean			m_selectionActive = true;
	int orgID = 0;
	
	Groupbox employeeDisplayGroupBox = new Groupbox();
	
	private Grid productgrid = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label doclabel = new Label();
	private Label ODRQTY = new Label();
	private Label CNL = new Label();
	private Label empIDLabel = new Label();
	private Label empValueLabel = new Label();
	private Label empNameLabel = new Label();
	private Label dateFromLabel = new Label();
	private Label dateToLabel = new Label();
	
	private Label day1Label = new Label();
	private Label day2Label = new Label();
	private Label day3Label = new Label();
	private Label day4Label = new Label();
	private Label day5Label = new Label();
	private Label day6Label = new Label();
	private Label day7Label = new Label();
	
	Rows prows = productgrid.newRows();
	Row topRow = null;
	Panel allProductPanel = new Panel();
	
	ArrayList productList = new ArrayList();
	private ArrayList m_SelectList = new ArrayList();
	private Listbox shiftListBox1 = new Listbox();
	private Listbox shiftListBox2 = new Listbox();
	private Listbox shiftListBox3 = new Listbox();
	private Listbox shiftListBox4 = new Listbox();
	private Listbox shiftListBox5 = new Listbox();
	private Listbox shiftListBox6 = new Listbox();
	private Listbox shiftListBox7 = new Listbox();
	HashMap map=new HashMap();
	
	private Textbox desig;
	private Textbox dept;
	private Textbox org;
	private Textbox ID;
	
	private Label desigLabel = new Label();
	private Label IDLabel = new Label();
	private int HR_Employee_ID = 0;
	private WSearchEditor bpartnerSearch = null;
	private Label EmpLabel = new Label();
	private Label vendorLabel = new Label();
	private WEditor vendorField;
	private int T_CanteenVendor_ID=0;
	
	/*
	 * by ayesha day@15jul2023
	 */
	String nday1String = null;
	String nday2String = null;
	String nday3String = null;
	String nday4String = null;
	String nday5String = null;
	String nday6String = null;
	String nday7String = null;
	
	private Label nday1Label = new Label();
	private Label nday2Label = new Label();
	private Label nday3Label = new Label();
	private Label nday4Label = new Label();
	private Label nday5Label = new Label();
	private Label nday6Label = new Label();
	private Label nday7Label = new Label();
	
	private Label nnday1Label = new Label();
	private Label nnday2Label = new Label();
	private Label nnday3Label = new Label();
	private Label nnday4Label = new Label();
	private Label nnday5Label = new Label();
	private Label nnday6Label = new Label();
	private Label nnday7Label = new Label();
	
	//end
	
	//
/*	Set<String> enabledDates = Set.of(
		    "2024-06-08",
		    "2024-07-27",
		    "2025-05-24",
		    "2025-12-27",
		    "2026-05-23",
		    "2026-10-17"
		);
		*/
	//
	String enabledDates=null;
	int allowAdvanceDays=0;
	
	int vendor_ID = 0;
	
	public WCanteenMealEntry()
	{
		log.info("");
		try
		{
			enabledDates= getEnableDate();
			allowAdvanceDays = getAdvanceAllowDays();
			Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();

		if (m_selectionList != null)
			m_selectionList.clear();
		
		if (m_productList != null)
			m_productList.clear();
		
		if (m_qtyList != null)
			m_qtyList.clear();
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
	}
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		// /added by shyamal: payroll Employee column of Employee table
				String sqlcol = "select ad_column_id from ad_column where columnname='HR_Employee_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Employee')";
				int columnID = DB.getSQLValue(get_TrxName(), sqlcol);
				// end shyamal

				int AD_Column_ID = columnID; // /1000255; // C_BPartner.C_BPartner_ID
				MLookup lookupBP = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
				bpartnerSearch = new WSearchEditor("HR_Employee_ID", true, false, true, lookupBP);
				bpartnerSearch.addValueChangeListener(this);
				
				String sqlCVID= "select AD_Column_ID from ad_column where columnname='T_CanteenVendor_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='T_CanteenVendor')";
				int AD_Column_ID_CV = DB.getSQLValue(null, sqlCVID) ;
				MLookup DeptLookup = MLookupFactory.get (ctx, m_WindowNo, 0, AD_Column_ID_CV, DisplayType.TableDir);
	//  Date set to Login Date
		dateLabelFrom.setText(Msg.getMsg(Env.getCtx(), "Date From"));
		dateLabelTo.setText(Msg.getMsg(Env.getCtx(), "Date To"));
		dateFieldFrom=new WDateEditor("dateFrom", true, false, true,null);
		dateFieldTo=new WDateEditor("dateTo", true, false, true,null);
		
		vendorLabel.setText(Msg.getMsg(Env.getCtx(), "Vendor"));
								
	}   //  dynParameter
	
	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	private void createSelectionPanel ()
	{		
		orgLabel.setText("Organization");
		EmpLabel.setValue("Employee");
		
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();

		row1.appendCellChild(EmpLabel,1);
		row1.appendCellChild(bpartnerSearch.getComponent(),1);
		bpartnerSearch.setReadWrite(false);

		row1.appendCellChild(orgLabel,1);
		org = new Textbox();
		org.setValue("");
		org.setReadonly(true);
		row1.appendCellChild(org,1);
		
		IDLabel.setValue("ID");
		ID = new Textbox();
		ID.setValue("");
		ID.setReadonly(true);
		row1.appendCellChild(IDLabel,1);
		row1.appendCellChild(ID,1);

		row1 = rows.newRow();
		desigLabel.setValue("Designation");
		desig = new Textbox();
		desig.setValue("");
		desig.setReadonly(true);
		row1.appendCellChild(desigLabel,1);
		row1.appendCellChild(desig,1);

		deptLabel.setValue("Dept");
		dept = new Textbox();
		dept.setValue("");
		dept.setReadonly(true);
		row1.appendCellChild(deptLabel,1);
		row1.appendCellChild(dept,1);

		
		row1.appendCellChild(dateLabelFrom,1);
		row1.appendCellChild(dateFieldFrom.getComponent(),2);
		dateFieldFrom.addValueChangeListener(this);	
		
		//Vendor
		/*
		row1 = rows.newRow();
		row1.appendCellChild(vendorLabel,1);
		row1.appendCellChild(vendorField.getComponent(),2);
		vendorField.addValueChangeListener(this);
		*/
		confirmPanel.setEnabled("Ok", false);
		
		int login_User_ID = Env.getAD_User_ID(Env.getCtx());
		if(login_User_ID > 0) {
			MUser usr = new MUser(Env.getCtx(),login_User_ID, null );
			showdata(usr.getC_BPartner_ID());						
		}
	}

	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		log.config(": " + m_product);
		System.out.println("...createmainpanel()...");
		form.getChildren().clear();
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		totalQtyMap.clear();
		givenProductList_hm.clear();
		
		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:70%; width:98%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		confirmPanel.setStyle("width:98%;position:absolute; left:0%;top:93%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption("Select Employee");

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
	
		enableOK();
	}


	private void enableOK()
	{
		confirmPanel.setEnabled("Ok", true);
	}
	

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox) {
			confirmPanel.setEnabled("Ok", true);
		}
		else if (source instanceof Listbox) {
			vendor_ID = 0;

			Listbox selectedListbox = (Listbox) source;
			ListItem listItemVendor = selectedListbox.getSelectedItem();
			Object vendorFieldvalue = null;
			KeyNamePair vendorFieldvalueKeyNamePair = null;

			if (listItemVendor != null) {
				vendorFieldvalueKeyNamePair = (KeyNamePair) listItemVendor.getValue();
				vendorFieldvalue = vendorFieldvalueKeyNamePair.getKey();
				vendor_ID = Integer.valueOf(vendorFieldvalue + "").intValue();
			}
			if(vendor_ID<=0)
				return;

			ArrayList allEmployees = null;
			Iterator it = map.entrySet().iterator();
			while (it.hasNext()) {
				Map.Entry pair = (Map.Entry) it.next();
				int empID = (Integer) pair.getKey();
				allEmployees = (ArrayList) pair.getValue();

				for (int k = 0; k < allEmployees.size(); k++) {
					ArrayList empEachShift = (ArrayList) allEmployees.get(k);
					int RosetrID = (Integer) empEachShift.get(0);
					Listbox pp = (Listbox) empEachShift.get(1);

					if (selectedListbox == pp) {
						Date pickdate = (Date) empEachShift.get(2);
						myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
						String d = myDateFormat.format(pickdate);
						Timestamp date = Timestamp.valueOf(d);
						
						String dateString = date.toString();
						SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE");

						Date date1 = myDateFormat.parse(dateString);
						String dayName = dayFormat.format(date1);
						
						int allowQty=getAllowQty(dayName);
						
						String sql1="select count(*) from t_canteenmealentry where trunc(date1::date)='"+pickdate+"' and t_canteenvendor_id="+vendor_ID+"";
						int appliedQty=DB.getSQLValue(null, sql1);
						
						if(appliedQty>allowQty)
						{
							selectedListbox.setSelectedIndex(0);
						    vendor_ID = 0;
							FDialog.error(m_WindowNo, form, "Error", "Select Other vendor, This vendor meal limit over for this date");
							return;
						}
						
						LocalDate currentDate = LocalDate.now();
						LocalDate applyDate = date1.toInstant()
						        .atZone(ZoneId.systemDefault())
						        .toLocalDate();
						
						int advanceApplyDays = (int) java.time.temporal.ChronoUnit.DAYS
						        .between(currentDate,applyDate);
						
						if(advanceApplyDays>allowAdvanceDays)
						{
							selectedListbox.setSelectedIndex(0);
						    vendor_ID = 0;
							FDialog.error(m_WindowNo, form, "Warning", "Can not apply in advance more than "+allowAdvanceDays+" days");
							return;
						}
						System.out.println("vendor:" + vendor_ID + " ; date " + date);
					}
				}
			}

		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}
	
	
	void isCheck() throws Exception
	{
		Boolean isEntered = false;
		for (int i = 0; i < m_SelectList.size(); i++)
		{
			
			if (isSelectionSelected(m_SelectList.get(i)))
			{
				isEntered = true;
			}
		}
		if(isEntered == false)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
			return;
		}
		try {
			FDialog.ask(m_WindowNo, form,"", "Do u want to save?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								cmd_save();
							} 
							catch (Exception e) {
								return;
							}
						}
						else{
							return;
						}
				}
			});
		} 
		catch (Exception e) {
		}
	}
	
	
	Trx trx = null;
	String trxName="CanteenMealEntry";
	
	
	private void cmd_save() throws Exception
	{
		
		try
		{
			boolean isCommit = true;
			Integer RosetrID=0;
			
			trx = Trx.get(Trx.createTrxName(trxName), true);
	      	trx.start();
		    if(trx.isActive())
		    {
		    	set_TrxName(trx.getTrxName());	
		    	
		    	for (int i = 0; i < m_SelectList.size(); i++)
				{
		    		int HR_emp_ID = (Integer) allEmployeesArrayList.get(i);;;
					if (isSelectionSelected(m_SelectList.get(i)))
					{
						ArrayList allEmployees = null;
						Iterator it = map.entrySet().iterator();
					    while (it.hasNext()) {
					        Map.Entry pair = (Map.Entry)it.next();
					       int empID=(Integer)pair.getKey();
					       if (HR_emp_ID!=empID) continue;
					       allEmployees=(ArrayList)pair.getValue();

					    for(int k=0;k<allEmployees.size();k++)
						{
					    	ArrayList empEachShift = (ArrayList)allEmployees.get(k);
							RosetrID =(Integer) empEachShift.get(0);
							Listbox pp=(Listbox)empEachShift.get(1);
							ListItem listitem = pp.getSelectedItem();
						
							X_T_CanteenMealEntry hrRoster = new X_T_CanteenMealEntry(Env.getCtx(), RosetrID, get_TrxName());
								
							KeyNamePair shiftNameID=(KeyNamePair)listitem.getValue();
							if(RosetrID==0){
								day1.setTime(dateFrom);day1.add(Calendar.DATE, k);
								date = day1.getTime();
								myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
								String d = myDateFormat.format(date);
								Timestamp date = Timestamp.valueOf(d);
								hrRoster.setDate1(date);
							}
							int shiftID = shiftNameID.getKey();
							if(shiftID<1 && RosetrID==0) continue;
							hrRoster.setHR_Employee_ID(empID);
							hrRoster.setT_CanteenVendor_ID(shiftID);
								
							boolean isSave = hrRoster.save();
							if (!isSave) {
								isCommit = false;
								info = info + "Roster is not saved !!";
							}
						 }
					    }
					}
				}
		    	map.clear();
		    	if (isCommit = true) {
		    		trx.getConnection().commit();
					SessionManager.getAppDesktop().closeActiveWindow();
					info = "<font color=blue face=verdana>Records saved Successfully.</font><br><font size=2 face=verdana>"
					+ info + "</n>";
					FDialog.info(m_WindowNo, form, " " + info + " .");
					} 
			    else
			    {
			    	System.out.println(" is not saved");
					info="<font color=red>Error :Not Saved.Plese Give entry Again.</font>";
					isSave=false;					
			    	try
					{
						trx.rollback();
						FDialog.info(m_WindowNo, form,"Records not saved.Please try Again. <br>"+ info);
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");	
			    }
		   }
		}
		catch(Exception e)
		{
			info="<font color=red>Error :Not Saved.Plese Give entry Again.</font>";
			isSave=false;
			System.out.println("Excep"+e.getMessage());
	    	try
			{
				trx.rollback();
			}
			catch(Exception e1)
			{
				System.out.println("trx1 Rollback Excep"+e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");			
		}
		finally
		{
			if(trx !=null)
			{
				trx.close();
				set_TrxName(null);
			}
		}
	}
	

	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected

	

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	
	private void displayProduct() {

		grpSelectProd.getChildren().clear();
		if (prows != null)
			prows.getChildren().clear();
		if (topRow != null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		grpSelectProd.appendChild(allProductPanel);
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:90%; width:98%;  position:absolute;  overflow:auto");
		employeeDisplayPanel();
		
		productList = getParameterArrayList;
		for (int i = 0; i < productList.size(); i++) {
			ArrayList productLine1 =  (ArrayList) productList.get(i);
			employeeDisplay(productLine1);
		}
	}
	
	private void employeeDisplayPanel() {
		CNL.setValue("Select");

		empNameLabel.setValue("Employee Name");
		empValueLabel.setValue("Employee ID");
		
		day1Label.setValue(day1String);
		day2Label.setValue(day2String);
		day3Label.setValue(day3String);
		day4Label.setValue(day4String);
		day5Label.setValue(day5String);
		day6Label.setValue(day6String);
		day7Label.setValue(day7String);	

		topRow = prows.newRow();
		
		topRow.appendCellChild(CNL,1);
		CNL.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(empNameLabel,1);
		empNameLabel.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(empValueLabel,1);
		empValueLabel.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(day1Label,1);
		day1Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(day2Label,1);
		day2Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(day3Label,1);
		day3Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(day4Label,1);
		day4Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(day5Label,1);
		day5Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(day6Label,1);
		day6Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(day7Label,1);
		day7Label.setStyle("font-weight: bold;color:#666699");
		
		/*
		 * by ayesha for day@15jul2023
		 */
		nday1Label.setValue(nday1String);
		nday2Label.setValue(nday2String);
		nday3Label.setValue(nday3String);
		nday4Label.setValue(nday4String);
		nday5Label.setValue(nday5String);
		nday6Label.setValue(nday6String);
		nday7Label.setValue(nday7String);
		
		topRow = prows.newRow();
		
		Label t= new Label();
		topRow.appendCellChild(t,3);
		
		topRow.appendCellChild(nday1Label,1);
		nday1Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(nday2Label,1);
		nday2Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(nday3Label,1);
		nday3Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(nday4Label,1);
		nday4Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(nday5Label,1);
		nday5Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(nday6Label,1);
		nday6Label.setStyle("font-weight: bold;color:#666699");
		
		topRow.appendCellChild(nday7Label,1);
		nday7Label.setStyle("font-weight: bold;color:#666699");
		
		topRow = prows.newRow();
		
		t= new Label();
		topRow.appendCellChild(t,3);
		
		topRow.appendCellChild(nnday1Label,1);
		nnday1Label.setStyle("font-weight: bold;color:red");
		
		topRow.appendCellChild(nnday2Label,1);
		nnday2Label.setStyle("font-weight: bold;color:red");
		
		topRow.appendCellChild(nnday3Label,1);
		nnday3Label.setStyle("font-weight: bold;color:red");
		
		topRow.appendCellChild(nnday4Label,1);
		nnday4Label.setStyle("font-weight: bold;color:red");
		
		topRow.appendCellChild(nnday5Label,1);
		nnday5Label.setStyle("font-weight: bold;color:red");
		
		topRow.appendCellChild(nnday6Label,1);
		nnday6Label.setStyle("font-weight: bold;color:red");
		
		topRow.appendCellChild(nnday7Label,1);
		nnday7Label.setStyle("font-weight: bold;color:red");
		//end 
	}


	ArrayList allRowsArrayList = new ArrayList();
	ArrayList allEmployeesArrayList = new ArrayList();
	private void employeeDisplay(ArrayList productLine) {
		topRow = prows.newRow();
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);
		m_SelectList.add(cb);
		topRow.appendCellChild(cb,1);
	 	int	   empID = (Integer)(productLine.get(0)); 
		String empName = String.valueOf(productLine.get(1));
		String empValue = String.valueOf(productLine.get(2));
			
		topRow.appendCellChild(new Label(empName),1);
		topRow.appendCellChild(new Label(empValue),1);
	
			
		///KeyNamePair[] keyNamePair = getShifts(T_CanteenVendor_ID);
		KeyNamePair[] keyNamePair = getShifts();
		ArrayList<Object> eachRowVector =new ArrayList<Object>();
		ArrayList<Object> eachShiftVector =null;
		for (int j = 0; j < 7; j++) 
		{
			eachShiftVector = new ArrayList<Object>();
			int rosterID = 0;
			String shiftName=null;
			shiftListBox1 = new Listbox();
			shiftListBox1.setRows(1);
			shiftListBox1.setMold("select");
				
			day1.setTime(dateFrom);day1.add(Calendar.DATE, j);
			date = day1.getTime();
			myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
			String d = myDateFormat.format(date);
			Timestamp ts = Timestamp.valueOf(d);
			ts.setHours(00);
			Timestamp currentTimestamp=new Timestamp(System.currentTimeMillis());
			//////
			long actualDatetime = ts.getTime();
			long currentDatetime = currentTimestamp.getTime();

			long diff = actualDatetime - currentDatetime;
			long diffSeconds = diff / 1000;
			long diffMinutes = diff / (60 * 1000);
			long diffHours = diff / (60 * 60 * 1000);
			System.out.println(diffHours);
			/////
			KeyNamePair[] keyNamePair1 = getRosterID(empID,d);
			if(keyNamePair1.length>1){
				rosterID = keyNamePair1[1].getKey();
				shiftName = keyNamePair1[1].getName();
			}
			for (int i = 0 ; i < keyNamePair.length; i++) 
			{
				
				if(i == 0) {
					shiftListBox1.appendItem("Meal Off", keyNamePair[i]);
				}else {
				 	shiftListBox1.appendItem(keyNamePair[i].getName(), keyNamePair[i]);				
				}
				if(keyNamePair[i].getName().equals(shiftName)){
					shiftListBox1.setSelectedIndex(i);
				}
			}
			
			
			//topRow.appendCellChild(shiftListBox1,1);
			///if(ts.compareTo(currentTimestamp)<1) allowHours
			if(diffHours<allowHours) 
			{
				shiftListBox1.setEnabled(false);
				Label t = new Label();
				if(shiftName != null)
					t.setValue(""+shiftName);
				else
					t.setValue("");
				topRow.appendCellChild(t,1);
			}else {
				topRow.appendCellChild(shiftListBox1,1);
			}
			shiftListBox1.addActionListener(this);
			
			/*
			 * by ayesha disable issue@15jul2023
			 */
			String day =new SimpleDateFormat("EEEE").format(date); 
			//System.out.println("day "+day);
			
			if(day.equals("Friday")) {
				shiftListBox1.setEnabled(false);
			}
			
			if( day.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
               // System.out.println(calendar.get(Calendar.DAY_OF_WEEK));
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                //System.out.println("day ok wk" +day_of_wk);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                //System.out.println("day ok wk" +week_of_mnt);


                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	 shiftListBox1.setEnabled(true);
                }else {
                	 shiftListBox1.setEnabled(false);
                }
  			}
			
			boolean isHoliDay= getHoliday(new Timestamp(date.getTime()));
			if(isHoliDay) {
				shiftListBox1.setEnabled(false);
			}
			
			//ayesha for eid , allowed 8jun2024 instead of 15jun2024
			if(diffHours<allowHours) 
			{}else {
				/*
				if(ts.toString().substring(0,10).equals("2024-06-08")
						|| ts.toString().substring(0,10).equals("2024-07-27")
						|| ts.toString().substring(0,10).equals("2025-05-24")
						|| ts.toString().substring(0,10).equals("2025-12-27")
						|| ts.toString().substring(0,10).equals("2026-05-23")
						) {
					shiftListBox1.setEnabled(true);
				}
				if(ts.toString().substring(0,10).equals("2024-06-15")) {
					shiftListBox1.setEnabled(false);
				}
				*/
				
				String date = ts.toString().substring(0,10);
				if (enabledDates.contains(date)) {
				    shiftListBox1.setEnabled(true);
				}

				if (date.equals("2024-06-15")) {
				    shiftListBox1.setEnabled(false);
				}
			}
			//end
				
			eachShiftVector.add(rosterID);
			eachShiftVector.add(shiftListBox1); //+"-"+
			eachShiftVector.add(date);
			eachRowVector.add(eachShiftVector);
			map.put(empID, eachRowVector);
			
			ZKUpdateUtil.setWidth(shiftListBox1, "100%");
		}
		allEmployeesArrayList.add(empID);
		allRowsArrayList.add(map);
	}
	
	private boolean isPeriodOpen() throws Exception{
		Timestamp DateTrx = (Timestamp)dateFieldFrom.getValue();
		if(!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction)){
			return false;
		}
		else return true;
	}
		
	int M_Employee_ID = 0;
	String employeeValue = "";
	String employeeName = "";
		
	private ArrayList getEmployees(int HR_Employee_ID){
		ArrayList parameterArrayList = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		String sql = " SELECT Distinct e.hr_employee_ID,e.Value as ID, e.name "
			      +" FROM  hr_employee e WHERE e.isactive = 'Y' And (e.HR_Employee_ID= "+HR_Employee_ID+") ";
			      
		log.fine("InvSQL=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
		
			while (rs.next()) {
				parametersList = new ArrayList();
				M_Employee_ID = rs.getInt(1);
				employeeValue = rs.getString(2);
				employeeName = rs.getString(3);
				System.out.println(M_Employee_ID+", "+employeeValue+", "+employeeName);
				parametersList.add(M_Employee_ID);
				parametersList.add(employeeName);
				parametersList.add(employeeValue);
				parameterArrayList.add(parametersList);
				System.out.println(parameterArrayList);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return parameterArrayList;
	}	
	
	 private KeyNamePair[] getShifts() {
		 
		 PreparedStatement pstmt = null;
	     ResultSet rs = null;
		 ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		 list.add (new KeyNamePair(-1, "-Select-"));
		 String sql = null;
		 sql = " SELECT s.t_CanteenVendor_id, s.name as cvendor From t_CanteenVendor s"
					+ " where isactive='Y'  Order By s.name ";
			
		try
	        {
	            pstmt = DB.prepareStatement(sql, null);
	            rs = pstmt.executeQuery();
	            while (rs.next())
	            {
	                list.add(new KeyNamePair(rs.getInt(1), rs.getString(2)));
	            }
	        }
	        catch (Exception e)
	        {
	            log.log(Level.SEVERE, sql, e.getMessage());
	        }
	        finally
	        {
	            rs= null;
	            pstmt = null;
	        }
	        KeyNamePair[] retValue = new KeyNamePair[list.size()];
	        list.toArray(retValue);
	        
	        return retValue;
			//return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getRosterID(int empID, String day) {
		String sql = null;
		day = day.substring(0, 10);
		sql = " SELECT T_CanteenMealEntry_ID, (select name from T_CanteenVendor where T_CanteenVendor_id=T_CanteenMealEntry.T_CanteenVendor_id) as name From T_CanteenMealEntry "
				+ " Where hr_employee_id = "+empID
				+ " And trunc(date1) = '"+day+"' "
				+ " Order By date1 ";
		return DB.getKeyNamePairs(sql, true);
	}
	
			
	public ArrayList parametersList = new ArrayList();
	ArrayList getParameterArrayList = new ArrayList();
	ArrayList sevenDaysArrayList = new ArrayList();
	
	String dateFromString = "";
	String dateToString = "";
	
	Calendar day1 = Calendar.getInstance();String day1String = null;
	Calendar day2 = Calendar.getInstance();String day2String = null;
	Calendar day3 = Calendar.getInstance();String day3String = null;
	Calendar day4 = Calendar.getInstance();String day4String = null;
	Calendar day5 = Calendar.getInstance();String day5String = null;
	Calendar day6 = Calendar.getInstance();String day6String = null;
	Calendar day7 = Calendar.getInstance();String day7String = null;
	
	String dayString = null;
	Date date = null;
	Date date2 = null;
	SimpleDateFormat myDateFormat = null;
	
	
	
	public void valueChange (ValueChangeEvent e){
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
		System.out.println("name::" + name);
		if (value == null) {
			HR_Employee_ID = 0;
		}
		if (((String) name).equals("HR_Employee_ID")) {
			if (value != null) {
				HR_Employee_ID = (Integer) value;

				if (HR_Employee_ID != 0) {
					// HR_Employee_ID = empid;
					getinfo(HR_Employee_ID);
					// t(HR_Employee_ID)
					m_SelectList.clear();	
					allEmployeesArrayList.clear();
					///allRowsArrayList.clear();
					getParameterArrayList.clear();
					getParameterArrayList = getEmployees(HR_Employee_ID);
					T_CanteenVendor_ID=0;
				///	vendorField.setValue(null);
					createMainPanel();
					///displayProduct();
				}
			} else {
				org.setValue("");
				ID.setValue("");
				dept.setValue("");
				desig.setValue("");
				grpSelectProd.setVisible(false);

			}

		}
		///
				
		else if(name.equals("dateFrom"))
		{
			///getParameterArrayList.clear();
			///getParameterArrayList = getEmployees(HR_Employee_ID);
			
			dateFrom = (Timestamp)dateFieldFrom.getValue();
			day1.setTime(dateFrom);
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day1String = myDateFormat.format(dateFrom);
			
			/*
			 * by ayesha
			 */
			nday1String = new SimpleDateFormat("EEEE").format(dateFrom);
			boolean isHoliDay= getHoliday(dateFrom);
			nnday1Label.setValue("");
			if(isHoliDay) {
				nnday1Label.setValue("Holiday");
			}
			if(nday1String.equals("Friday")) {
				nnday1Label.setValue("Weekend");
			}
			
			if( nday1String.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(dateFrom);
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                
                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	nnday1Label.setValue("");
                }else {
                	nnday1Label.setValue("Weekend");
               }
                

    			//ayesha for eid , allowed 8jun2024 instead of 15jun2024
    			SimpleDateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
    			String d = myDateFormat.format(dateFrom);
    			Timestamp ts = Timestamp.valueOf(d);	
    			System.out.println(ts);
    			
    			/*
    			if(ts.toString().substring(0,10).equals("2024-06-08")
    					|| ts.toString().substring(0,10).equals("2024-07-27") 
    					|| ts.toString().substring(0,10).equals("2025-05-24") 
    					|| ts.toString().substring(0,10).equals("2025-12-27") 
    					) {
    				nnday1Label.setValue("");				
    			}
    			if(ts.toString().substring(0,10).equals("2024-06-15")) {
    				nnday1Label.setValue("Weekend");				
    			}	
    			*/
    			
    			String date = ts.toString().substring(0,10);
    			nnday1Label.setValue(
    				    date.equals("2024-06-15") ? "Weekend" :
    				    	enabledDates.contains(date) ? "" : nnday1Label.getValue()
    				);
    			
    			//end
    			
  			}
			//end

			day2.setTime(dateFrom);day2.add(Calendar.DATE, 1);
			date = day2.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day2String = myDateFormat.format(date); 
			
			/*
			 * by ayesha
			 */
			nday2String = new SimpleDateFormat("EEEE").format(date);
			isHoliDay= getHoliday(new Timestamp(date.getTime()));
			nnday2Label.setValue("");
			if(isHoliDay) {
				nnday2Label.setValue("Holiday");
			}
			if(nday2String.equals("Friday")) {
				nnday2Label.setValue("Weekend");
			}
			
			if( nday2String.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                
                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	nnday2Label.setValue("");
                }else {
                	nnday2Label.setValue("Weekend");
               }
                

    			//ayesha for eid , allowed 8jun2024 instead of 15jun2024
    			SimpleDateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
    			String d = myDateFormat.format(date);
    			Timestamp ts = Timestamp.valueOf(d);	
    			System.out.println(ts);
    			/*
    			if(ts.toString().substring(0,10).equals("2024-06-08")
    					|| ts.toString().substring(0,10).equals("2024-07-27") 
    					|| ts.toString().substring(0,10).equals("2025-05-24") 
    					|| ts.toString().substring(0,10).equals("2025-12-27") 
    					) {
    				nnday2Label.setValue("");				
    			}
    			if(ts.toString().substring(0,10).equals("2024-06-15")) {
    				nnday2Label.setValue("Weekend");				
    			}		
    			*/
    			
    			String date = ts.toString().substring(0,10);
    			if (enabledDates.contains(date)) {
    			    nnday2Label.setValue("");
    			}
    			if (date.equals("2024-06-15")) {
    			    nnday2Label.setValue("Weekend");
    			}
    			
    			//end
    			
  			}
			//end
			
			day3.setTime(dateFrom);day3.add(Calendar.DATE, 2);
			date = day3.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day3String = myDateFormat.format(date);
			
			/*
			 * by ayesha
			 */
			nday3String = new SimpleDateFormat("EEEE").format(date);
			isHoliDay= getHoliday(new Timestamp(date.getTime()));
			nnday3Label.setValue("");
			if(isHoliDay) {
				nnday3Label.setValue("Holiday");
			}
			if(nday3String.equals("Friday")) {
				nnday3Label.setValue("Weekend");
			}
			
			if( nday3String.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                
                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	nnday3Label.setValue("");
                }else {
                	nnday3Label.setValue("Weekend");
               }
                

    			//ayesha for eid , allowed 8jun2024 instead of 15jun2024
    			SimpleDateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
    			String d = myDateFormat.format(date);
    			Timestamp ts = Timestamp.valueOf(d);	
    			System.out.println(ts);
    			
    			/*
    			if(ts.toString().substring(0,10).equals("2024-06-08")
    					|| ts.toString().substring(0,10).equals("2024-07-27") 
    					|| ts.toString().substring(0,10).equals("2025-05-24") 
    					|| ts.toString().substring(0,10).equals("2025-12-27") 
    					) {
    				nnday3Label.setValue("");				
    			}
    			if(ts.toString().substring(0,10).equals("2024-06-15")) {
    				nnday3Label.setValue("Weekend");				
    			}	
    			*/
    			String date = ts.toString().substring(0,10);
    			if (enabledDates.contains(date)) {
    			    nnday3Label.setValue("");
    			}
    			if (date.equals("2024-06-15")) {
    			    nnday3Label.setValue("Weekend");
    			}
    			
    			//end
    			
  			}
			//end
			
			day4.setTime(dateFrom);day4.add(Calendar.DATE, 3);
			date = day4.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day4String = myDateFormat.format(date);
			
			/*
			 * by ayesha
			 */
			nday4String = new SimpleDateFormat("EEEE").format(date);
			isHoliDay= getHoliday(new Timestamp(date.getTime()));
			nnday4Label.setValue("");
			if(isHoliDay) {
				nnday4Label.setValue("Holiday");
			}
			if(nday4String.equals("Friday")) {
				nnday4Label.setValue("Weekend");
			}
			
			if( nday4String.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                
                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	nnday4Label.setValue("");
                }else {
                	nnday4Label.setValue("Weekend");
               }
                

    			//ayesha for eid , allowed 8jun2024 instead of 15jun2024
    			SimpleDateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
    			String d = myDateFormat.format(date);
    			Timestamp ts = Timestamp.valueOf(d);	
    			System.out.println(ts);
    			
    			/*
    			if(ts.toString().substring(0,10).equals("2024-06-08")
    					|| ts.toString().substring(0,10).equals("2024-07-27") 
    					|| ts.toString().substring(0,10).equals("2025-05-24") 
    					|| ts.toString().substring(0,10).equals("2025-12-27") 
    					) {
    				nnday4Label.setValue("");				
    			}
    			if(ts.toString().substring(0,10).equals("2024-06-15")) {
    				nnday4Label.setValue("Weekend");				
    			}	
    			*/
    			
    			String date = ts.toString().substring(0,10);
    			if (enabledDates.contains(date)) {
    			    nnday4Label.setValue("");
    			}
    			if (date.equals("2024-06-15")) {
    			    nnday4Label.setValue("Weekend");
    			}
    			
    			//end
    			
  			}
			//end
			
			day5.setTime(dateFrom);day5.add(Calendar.DATE, 4);
			date = day5.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day5String = myDateFormat.format(date);
			
			/*
			 * by ayesha
			 */
			nday5String = new SimpleDateFormat("EEEE").format(date);
			isHoliDay= getHoliday(new Timestamp(date.getTime()));
			nnday5Label.setValue("");
			if(isHoliDay) {
				nnday5Label.setValue("Holiday");
			}
			if(nday5String.equals("Friday")) {
				nnday5Label.setValue("Weekend");
			}
			
			if( nday5String.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                
                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	nnday5Label.setValue("");
                }else {
                	nnday5Label.setValue("Weekend");
               }
                

    			//ayesha for eid , allowed 8jun2024 instead of 15jun2024
    			SimpleDateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
    			String d = myDateFormat.format(date);
    			Timestamp ts = Timestamp.valueOf(d);	
    			System.out.println(ts);
    			/*
    			if(ts.toString().substring(0,10).equals("2024-06-08")
    					|| ts.toString().substring(0,10).equals("2024-07-27") 
    					|| ts.toString().substring(0,10).equals("2025-05-24") 
    					|| ts.toString().substring(0,10).equals("2025-12-27") 
    					) {
    				nnday5Label.setValue("");				
    			}
    			if(ts.toString().substring(0,10).equals("2024-06-15")) {
    				nnday5Label.setValue("Weekend");				
    			}	
    			*/
    			
    			String date = ts.toString().substring(0,10);
    			if (enabledDates.contains(date)) {
    			    nnday5Label.setValue("");
    			}
    			if (date.equals("2024-06-15")) {
    			    nnday5Label.setValue("Weekend");
    			}
    			//end
    			
  			}
			//end
			
			day6.setTime(dateFrom);day6.add(Calendar.DATE, 5);
			date = day6.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day6String = myDateFormat.format(date);
			
			/*
			 * by ayesha
			 */
			nday6String = new SimpleDateFormat("EEEE").format(date);
			isHoliDay= getHoliday(new Timestamp(date.getTime()));
			nnday6Label.setValue("");
			if(isHoliDay) {
				nnday6Label.setValue("Holiday");
			}
			if(nday6String.equals("Friday")) {
				nnday6Label.setValue("Weekend");
			}
			
			if( nday6String.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                
                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	nnday6Label.setValue("");
                }else {
                	nnday6Label.setValue("Weekend");
               }
                

    			//ayesha for eid , allowed 8jun2024 instead of 15jun2024
    			SimpleDateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
    			String d = myDateFormat.format(date);
    			Timestamp ts = Timestamp.valueOf(d);	
    			System.out.println(ts);
    			
    			/*
    			if(ts.toString().substring(0,10).equals("2024-06-08")
    					|| ts.toString().substring(0,10).equals("2024-07-27") 
    					|| ts.toString().substring(0,10).equals("2025-05-24")
    					|| ts.toString().substring(0,10).equals("2025-12-27")
    					) {
    				nnday6Label.setValue("");				
    			}
    			if(ts.toString().substring(0,10).equals("2024-06-15")) {
    				nnday6Label.setValue("Weekend");				
    			}	*/
    			
    			String date = ts.toString().substring(0,10);
    			if (enabledDates.contains(date)) {
    			    nnday6Label.setValue("");
    			}
    			if (date.equals("2024-06-15")) {
    			    nnday6Label.setValue("Weekend");
    			}
    			
    			//end
    			
  			}
			//end
			
			day7.setTime(dateFrom);day7.add(Calendar.DATE, 6);
			date = day7.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day7String = myDateFormat.format(date);

			/*
			 * by ayesha
			 */
			nday7String = new SimpleDateFormat("EEEE").format(date);
			isHoliDay= getHoliday(new Timestamp(date.getTime()));
			nnday7Label.setValue("");
			if(isHoliDay) {
				nnday7Label.setValue("Holiday");
			}
			if(nday7String.equals("Friday")) {
				nnday7Label.setValue("Weekend");
			}
			
			if( nday7String.equals("Saturday") ) {
				Calendar calendar = Calendar.getInstance();
                calendar.setTime(date);
                Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
                Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);
                
                if( ((day_of_wk== 7 && week_of_mnt==1) || (day_of_wk== 7 && week_of_mnt==3)))  {
                	nnday7Label.setValue("");
                }else {
                	nnday7Label.setValue("Weekend");
               }
                

				//ayesha for eid , allowed 8jun2024 instead of 15jun2024
				SimpleDateFormat myDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
				String d = myDateFormat.format(date);
				Timestamp ts = Timestamp.valueOf(d);	
				System.out.println(ts);
				/*
				if(ts.toString().substring(0,10).equals("2024-06-08")
						|| ts.toString().substring(0,10).equals("2024-07-27") 
						|| ts.toString().substring(0,10).equals("2025-05-24") 
						|| ts.toString().substring(0,10).equals("2025-12-27") 
						) {
					nnday7Label.setValue("");				
				}
				if(ts.toString().substring(0,10).equals("2024-06-15")) {
					nnday7Label.setValue("Weekend");				
				}	
				 */
    			
    			String date = ts.toString().substring(0,10);
    			if (enabledDates.contains(date)) {
    			    nnday7Label.setValue("");
    			}
    			if (date.equals("2024-06-15")) {
    			    nnday7Label.setValue("Weekend");
    			}
				//end
    			
  			}
			//end
			
			
			sevenDaysArrayList.add(day1);
			sevenDaysArrayList.add(day2);
			sevenDaysArrayList.add(day3);
			sevenDaysArrayList.add(day4);
			sevenDaysArrayList.add(day5);
			sevenDaysArrayList.add(day6);
			sevenDaysArrayList.add(day7);
			
			dateFieldTo.setValue(day7);
		}
		if(dateFrom != null && HR_Employee_ID>0)
		{
			m_SelectList.clear();
			createMainPanel();
			
			boolean isalowOrg = allowOrg();
			if(isalowOrg) {
				displayProduct();
			}
		}
	}  

	
	private void getinfo(Integer empid) {
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		sql = new StringBuffer("");

		sql.append("Select"
				+ " dept.name as dept,org.name as org,emp.startdate as doj,"
				+ " job.name as desig,emp.value as id,emp.ad_org_id"
				+ " from"
				+ " hr_employee as emp"
				+ " left join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)"
				+ " left join ad_org as org on (org.ad_org_id = emp.ad_org_id)"
				+ " left join hr_job as job on (job.hr_job_id = emp.hr_job_id)"
				+ " where" + " emp.hr_employee_id = " + empid
				+ " and emp.isactive = 'Y'");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::"
				+ sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				org.setValue(rs.getString(2));
				dept.setValue(rs.getString(1));
				desig.setValue(rs.getString(4));
				ID.setValue(rs.getString(5));
				AD_Org_ID = rs.getInt(6);
				
			} else {
				FDialog.error(m_WindowNo, form, "Warning", "No Employee Found");
				return;
			}
		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}

	}
	
	private boolean alreadyExist(Timestamp dateFrom, int T_CanteenVendor_ID, int HR_Employee_ID)
	{
		String sql ="select count(*) from T_CanteenMealEntry where date1>='"+dateFrom+"' and T_CanteenVendor_ID!="+T_CanteenVendor_ID+" and HR_Employee_ID="+HR_Employee_ID+"";
		int dataexist=DB.getSQLValue(get_TrxName(), sql);
		if(dataexist>0) return true;
		else return false;
	}
	
	public int getOrgID() {
		return orgID;
	}

	public void setOrgID(int org_id) {
		orgID = org_id;
	}
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	public ADForm getForm() {
		return form;
		
	}
	
	//===============by ayesha
	private void getinfoByBP(Integer bp_ID) {
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;

		sql = new StringBuffer("");

		sql.append("Select" + " dept.name as dept,org.name as org,emp.startdate as doj,"
				+ " job.name as desig,emp.value as id,emp.ad_org_id" + ", emp.hr_employee_ID " + " from"
				+ " hr_employee as emp"
				+ " left join hr_department as dept on (dept.hr_department_id = emp.hr_department_id)"
				+ " left join ad_org as org on (org.ad_org_id = emp.ad_org_id)"
				+ " left join hr_job as job on (job.hr_job_id = emp.hr_job_id)" + " where" + " emp.C_Bpartner_ID = "
				+ bp_ID + " and emp.isactive = 'Y'");
		System.out.println("getLeaveList sql.toString()$$$$$$$$$$$$::" + sql.toString());

		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				org.setValue(rs.getString(2));
				dept.setValue(rs.getString(1));
				desig.setValue(rs.getString(4));
				ID.setValue(rs.getString(5));
				AD_Org_ID = rs.getInt(6);
				HR_Employee_ID = rs.getInt(7);

			} else {
				FDialog.error(m_WindowNo, form, "Warning", "No Employee Found");
				return;
			}
		} catch (SQLException e) {

			log.log(Level.SEVERE, "", e);
		}
	}

	private void showdata(int bp_ID) {
		getinfoByBP(bp_ID);
		bpartnerSearch.setValue(HR_Employee_ID);

		m_SelectList.clear();
		allEmployeesArrayList.clear();
		/// allRowsArrayList.clear();
		getParameterArrayList.clear();
		getParameterArrayList = getEmployees(HR_Employee_ID);
		T_CanteenVendor_ID = 0;
		/// vendorField.setValue(null);
		createMainPanel();

		createOrgList();
	}

	ArrayList allowOrgArrayList = new ArrayList();

	private void createOrgList() {
		allowOrgArrayList.clear();
		allowOrgArrayList.add("Kazi Farms Head Office");
		allowOrgArrayList.add("Top Management Employee");
		allowOrgArrayList.add("Sysnova External Consulting Division");
		allowOrgArrayList.add("Sysnova Internal Consulting Division");
		allowOrgArrayList.add("Hawk Eye Digital");
		allowOrgArrayList.add("Day Care Center -KFL");
        allowOrgArrayList.add("Sysnova Cybersecurity");
        allowOrgArrayList.add("Contract Broiler Farming");
        allowOrgArrayList.add("Kazi Farms Trading");
        allowOrgArrayList.add("Trading-Chilled Chicken Meat");

	}

	private boolean allowOrg() {
		int login_org = AD_Org_ID;
				//Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		if (login_org > 0) {
			MOrg org = new MOrg(Env.getCtx(), login_org, null);
			if (allowOrgArrayList.contains(org.getName())) {
				return true;
			}
			else if (org.getName().toLowerCase().contains("sysnova")) {
				return true;
			}
			else {
				FDialog.error(m_WindowNo, form, "Warning", " Organization: "+
						org.getName()+" not allowed");
				return false ;
			}
		}else {
			FDialog.error(m_WindowNo, form, "Warning", " Organization not found");
			return false ;
		}
		//return false;
	}
	
	/*
	 * by ayesha @15jul2023
	 */
	private boolean getHoliday(Timestamp dateFrom) {
		boolean isHoliday = false;
		
		String sql = " select\n"
				+ "	trunc(date1) as aa\n"
				+ "from\n"
				+ "	c_nonbusinessday\n"
				+ "where\n"
				+ "	(trunc(date1) between '"+dateFrom+"' and '"+dateFrom+"' ) ";

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	isHoliday= true;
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
		
		return isHoliday;
	}
	
	private int getAllowQty(String dayName) {
		String sql="SELECT CASE LOWER('"+dayName+"')\n"
				+ "					        WHEN 'saturday'    THEN tc.saturday\n"
				+ "					        WHEN 'sunday'    THEN tc.sunday\n"
				+ "					        WHEN 'monday'    THEN tc.monday\n"
				+ "					        WHEN 'tuesday'   THEN tc.tuesday\n"
				+ "					        WHEN 'wednesday' THEN tc.wednesday\n"
				+ "					        WHEN 'thursday'  THEN tc.thursday\n"
				+ "					    END AS day_value\n"
				+ "					FROM t_canteenvendor tc\n"
				+ "					WHERE tc.t_canteenvendor_id = "+vendor_ID+"";
		int allowQty=DB.getSQLValue(null, sql);
		return allowQty;
	}
	
	private String getEnableDate() {
		String sql="select distinct daterequest from t_canteenvendor where isactive ='Y'";
		String allowDate=DB.getSQLValueString(null, sql);
		if(allowDate==null)
			allowDate="2026-01-01";
		return allowDate;
	}

	private int getAdvanceAllowDays() {
		String sql="select distinct day from t_canteenvendor where isactive ='Y'";
		int allowDays=DB.getSQLValue(null, sql);
		return allowDays;
	}
	//end 
}