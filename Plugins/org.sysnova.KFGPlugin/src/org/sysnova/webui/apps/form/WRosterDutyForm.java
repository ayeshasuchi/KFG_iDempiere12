package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.TreeMap;
import java.util.Vector;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.eevolution.model.X_T_HR_Roster;
import org.sysnova.webui.factory.RosterDutyForm;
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

import org.adempiere.util.Callback;
/*
 * 
 * @version v 1.0.0 2016/07/15 
 * @Author - Asif Anwar
 * Updated by shyamal 
 */
public class WRosterDutyForm extends RosterDutyForm implements IFormController, EventListener<Event> , ValueChangeListener 
{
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
	private static CLogger log = CLogger.getCLogger(WRosterDutyForm.class);
	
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
	
	public WRosterDutyForm()
	{
		log.info("");
		try
		{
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
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		
		String sqlColumnID= "select AD_Column_ID from ad_column where columnname='HR_Department_ID' and ad_table_id=(select ad_table_id from ad_table where tablename='HR_Department')";
		int AD_Column_ID = DB.getSQLValue(null, sqlColumnID) ;
		MLookup DeptLookup = MLookupFactory.get (ctx, m_WindowNo, 0, AD_Column_ID, DisplayType.TableDir);
		deptField = new WTableDirEditor(DeptLookup, "HR_Department_ID", "", false, false, true);
		deptField.addValueChangeListener(this);
		
	//  Date set to Login Date
		dateLabelFrom.setText(Msg.getMsg(Env.getCtx(), "Date From"));
		dateLabelTo.setText(Msg.getMsg(Env.getCtx(), "Date To"));
		dateFieldFrom=new WDateEditor("dateFrom", true, false, true,null);
		dateFieldTo=new WDateEditor("dateTo", true, false, true,null);
		 for (int i = 0; i < orgLookup.getSize(); i++)
	     {
          Object obj = orgLookup.getElementAt(i);
          if (obj instanceof KeyNamePair)
          {
          	
              KeyNamePair lookupKNPair = (KeyNamePair) obj;
              int y=lookupKNPair.getKey();
              	//AD_Org_ID=lookupKNPair.getKey();
          }
	     }
	}   //  dynParameter
	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	private void createSelectionPanel ()
	{		
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		deptLabel.setValue("Department:");
		
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		//org
		if(AD_Org_ID>0){
			///getParameterArrayList = getEmployees();
			orgField.setReadWrite(false);
			orgField.setValue(AD_Org_ID);
		}
		row1 = rows.newRow();
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		//dept
		row1.appendCellChild(deptLabel,1);
		row1.appendCellChild(deptField.getComponent(),2);
	
		//next row Date
		///row1 = rows.newRow();
		row1.appendCellChild(dateLabelFrom,1);
		row1.appendCellChild(dateFieldFrom.getComponent(),2);
		dateFieldFrom.addValueChangeListener(this);	
		
		confirmPanel.setEnabled("Ok", false);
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

		Object orgFieldValue = orgField.getValue();
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}
		if (source instanceof Checkbox) {
			confirmPanel.setEnabled("Ok", true);
		}
		if(source == orgField)
		{
			Object orgFieldValue1 = orgField.getValue();
			if (orgFieldValue1 != null) 
			{
				AD_Org_ID = Integer.valueOf(orgFieldValue1 + "").intValue();
				System.out.println("Org ID from onEvent : " + AD_Org_ID);
				setOrgID(AD_Org_ID);
			}				
			else
			{
				System.out.println("Nothing.....");
			}
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			isCheck();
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
//		boolean ask = false;
//		ask=FDialog.ask(m_WindowNo, form, "Do u want to save?");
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
							// TODO: handle exception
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
//		if(ask)
//		{
//			cmd_save();
//		}
//		else
//		{
//			return;
//		}
	}
	
	
	Trx trx = null;
	String trxName="RosterDuty";
	
	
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
							X_T_HR_Roster hrRoster = new X_T_HR_Roster(Env.getCtx(), RosetrID, get_TrxName());
								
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
							if(shiftID<-1) continue;
							hrRoster.setHR_Employee_ID(empID);
							hrRoster.setT_HR_Shift_ID(shiftID);
								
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
	}


	ArrayList allRowsArrayList = new ArrayList();
	ArrayList allEmployeesArrayList = new ArrayList();
	private void employeeDisplay(ArrayList productLine) {
		topRow = prows.newRow();
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_SelectList.add(cb);
		topRow.appendCellChild(cb,1);
	 	int	   empID = (Integer)(productLine.get(0)); 
		String empName = String.valueOf(productLine.get(1));
		String empValue = String.valueOf(productLine.get(2));
			
		topRow.appendCellChild(new Label(empName),1);
		topRow.appendCellChild(new Label(empValue),1);
	
			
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
				
			KeyNamePair[] keyNamePair1 = getRosterID(empID,d);
			if(keyNamePair1.length>1){
				rosterID = keyNamePair1[1].getKey();
				shiftName = keyNamePair1[1].getName();
			}
			for (int i = 0 ; i < keyNamePair.length; i++) 
			{
				shiftListBox1.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				if(keyNamePair[i].getName().equals(shiftName)){
					shiftListBox1.setSelectedIndex(i);
					}
			}
			topRow.appendCellChild(shiftListBox1,1);
			shiftListBox1.addActionListener(this);
				
			eachShiftVector.add(rosterID);
			eachShiftVector.add(shiftListBox1); //+"-"+
			eachRowVector.add(eachShiftVector);
			map.put(empID, eachRowVector);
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
		
	private ArrayList getEmployees(){
		ArrayList parameterArrayList = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		String sql = " SELECT Distinct e.hr_employee_ID,e.Value as ID, e.name "
			      +" FROM "
			      +" hr_employee e "
			      +" WHERE e.isactive = 'Y'"/// and e.hr_employee_group='NM'" /// and e.value in('0610797','0810779','0810782')"
			      +" And (e.AD_Org_ID= "+AD_Org_ID+") ";
			      if (HR_Department_ID>0)
			     sql+=" AND e.hr_department_id= "+HR_Department_ID+" ";
			     sql+="ORDER BY e.value";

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
		String sql = null;
		sql = " SELECT s.t_hr_shift_id, s.name as shift From t_hr_shift s"
				+ " join ad_org org on(s.ad_org_id=org.ad_org_id) "
				+ " where s.ad_org_id="+AD_Org_ID+" Order By s.name ";
			///	if (HR_Department_ID>0)
			///sql += " Where hr_department_id = "+HR_Department_ID+" ";
			///sql += "Order By s.name ";
		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getRosterID(int empID, String day) {
		String sql = null;
		day = day.substring(0, 10);
		sql = " SELECT T_HR_Roster_ID, (select name from T_HR_Shift where T_HR_Shift_id=t_hr_roster.T_HR_Shift_id) as name From t_hr_roster "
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
		if (value == null)
		{
			AD_Org_ID=0;
		}
		else if(((String)name).equals("AD_Org_ID"))
		{	
			AD_Org_ID=Integer.parseInt((""+value));
		}
		else if(((String)name).equals("HR_Department_ID"))
		{	
				if(value !="")
				{	
					HR_Department_ID=Integer.parseInt((""+value));
					getParameterArrayList.clear();
					
					getParameterArrayList = getEmployees();
				}
		}		
				
		else if(name.equals("dateFrom"))
		{
			getParameterArrayList.clear();
			getParameterArrayList = getEmployees();
			
			dateFrom = (Timestamp)dateFieldFrom.getValue();
			day1.setTime(dateFrom);
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day1String = myDateFormat.format(dateFrom);

			day2.setTime(dateFrom);day2.add(Calendar.DATE, 1);
			date = day2.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day2String = myDateFormat.format(date); 
			
			day3.setTime(dateFrom);day3.add(Calendar.DATE, 2);
			date = day3.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day3String = myDateFormat.format(date);
			
			day4.setTime(dateFrom);day4.add(Calendar.DATE, 3);
			date = day4.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day4String = myDateFormat.format(date);
			
			day5.setTime(dateFrom);day5.add(Calendar.DATE, 4);
			date = day5.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day5String = myDateFormat.format(date);
			
			day6.setTime(dateFrom);day6.add(Calendar.DATE, 5);
			date = day6.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day6String = myDateFormat.format(date);
			
			day7.setTime(dateFrom);day7.add(Calendar.DATE, 6);
			date = day7.getTime();
			myDateFormat = new SimpleDateFormat("dd-MMM-yyyy");
			day7String = myDateFormat.format(date);

			sevenDaysArrayList.add(day1);
			sevenDaysArrayList.add(day2);
			sevenDaysArrayList.add(day3);
			sevenDaysArrayList.add(day4);
			sevenDaysArrayList.add(day5);
			sevenDaysArrayList.add(day6);
			sevenDaysArrayList.add(day7);
			
			dateFieldTo.setValue(day7);
		}
		else if(name.equals("dateTo"))
		{
			dateTo = (Timestamp)dateFieldTo.getValue();
			dateToString = dateTo.toString();
			System.out.println("dateTo from valueChange- "+dateTo);
			getParameterArrayList.clear();
			getParameterArrayList = getEmployees();
		}
		if(getParameterArrayList != null && dateFrom != null)
		{
			createMainPanel();
			displayProduct();
		}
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
}
