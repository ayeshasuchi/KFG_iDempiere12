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

/**
 * 	WVehicleTrip
 *  This class represents the vehicle Trip Form 
 *
 * 
 * 
 * @author	Masud @Sysnova.com
 * @date	May 02 , 2011
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.logging.Level;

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
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog1;
import org.compiere.model.GridField;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MRole;
import org.compiere.model.X_T_Allowance_Location;
import org.compiere.model.X_T_VehicleAttendance;
import org.compiere.model.X_Vehicle_Trip;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.VehicleTrip;
import org.zkoss.zhtml.Messagebox;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;


import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

/*
 * 
 * This Form is 
 * @author 
 */
public class WVehicleTripV2 extends VehicleTrip implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WVehicleTripV2.class);
	
	/** Alternative Group Lists		*/
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private Listbox timeField = new Listbox();
	
	private Textbox driverTxt = new Textbox();
	private Textbox helperTxt = new Textbox();
	private Textbox helpervalTxt = new Textbox();
	
	// For start trip
	private Label vehicleLabel = new Label();
	private Label employeeLabel = new Label();
	private Label employeeValue = new Label();
	private Label employeeLabel1 = new Label();
	private Label helperLabel = new Label();
	private Label helperName = new Label();
	private Label helperval = new Label();
	private Label dateLabel = new Label();
	private Label endDateLabel = new Label();
	private Label tripLabel = new Label();
	private Label odometerValueLabel = new Label();
	private Label fuelInTankLabel = new Label();
	private Label acoilLabel = new Label();
	private Label startLocationLabel = new Label();
	private Label startdesLabel = new Label();
	private Label prodLabel = new Label("Product");
	private Label prodQtyLabel = new Label("Quantity");
	private Textbox prodTxt = new Textbox();
	private WNumberEditor prodQtyField = new WNumberEditor();
	
	// For end trip
	private Label tempLabel = new Label();
	private Label mobilOKLabel = new Label();
	private Label endOdometerValueLabel = new Label();
	private Label fuelPurchasedLabel = new Label();
	private Label endFuelInTankLabel = new Label();
	private Label fualRequiredLabel = new Label();
	private Label fuelAllocatedLabel = new Label();
	private Label dmgQtyLabel = new Label();
	private Label dmgEstimateLabel = new Label();
	private Label vehicleInspectionLabel = new Label();
	private Label endLocationLabel = new Label();
	private Label endLocationLabel1 = new Label();
	private Label distCoveredLabel = new Label();
	private Label distCoveredGPRSLabel = new Label();
	
	private Label enddesLabel = new Label();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectionPanel1 = new Groupbox();
	private Groupbox grpSelectionPanel2 = new Groupbox();
	Trx trx = null;
		
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int documentID = 0;
	private int vehicle_info_id=0;
	private int vehicle_tripID=0;
	
	Boolean sTrip=false;
	Boolean eTrip=false;

	private String info="";
	
	private WNumberEditor tripField = new WNumberEditor();
	private WNumberEditor odometerValueField = new WNumberEditor();
	private WNumberEditor endOdometerValueField = new WNumberEditor();
	private WNumberEditor fuelInTankField = new WNumberEditor();
	private WNumberEditor endFuelInTankField = new WNumberEditor();
	private WNumberEditor fualReqField = new WNumberEditor();
	private WNumberEditor fualallocField = new WNumberEditor();
	private Listbox employeeField = new Listbox();
	private Listbox helperField = new Listbox();
	private WNumberEditor dmgQtyField = new WNumberEditor();
	private WNumberEditor fuelPurchasedField = new WNumberEditor();
	private WNumberEditor distCoveredField = new WNumberEditor();
	private WNumberEditor distCoveredgprsField = new WNumberEditor();
	private Textbox dmgEstimateField = new Textbox();
	private Listbox vehicleInspectionField = new Listbox();
	private Listbox startLocField1 = new Listbox();
	private Listbox endLocField1 = new Listbox();
	private Listbox endLocField = new Listbox();
	private Textbox des = new Textbox();
	private Textbox enddes = new Textbox();
	private WTableDirEditor orgField;
	private WSearchEditor vehicleSearch=null;
	Panel parameterPanel = new Panel();
	Panel parameterPanel1 = new Panel();
	Panel parameterPanel2 = new Panel();
	private WNumberEditor acoilValueField = new WNumberEditor();
		

	private Label isInTime = new Label();
		
	//private WDatetimeEditor dateTimeField = new WDatetimeEditor();
	//private WDatetimeEditor endDateTimeField = new WDatetimeEditor();
	
	Checkbox cb = new Checkbox();
	Checkbox ctemp = new Checkbox();
	Checkbox cMobil = new Checkbox();
	
	int statusID=0; 
	boolean isSave=false;
	String versionNo="v 1.1 2011/06/26";
	int AD_Client_ID=0;
	int orgID=0; 
	int empID = 0;
	int helperID = 0;
	boolean isEntered=false; 
	Object orgFieldvalue = null;
	String empName="";

	
	private int time_ID=0;
	
	//by ayesha	
	private WDateEditor TripDateField = new WDateEditor(); 
	private Listbox startdateTimeField  = new Listbox();
	private Listbox enddateTimeField  = new Listbox();
	int starttimefromAttendence_ID= 0;
	int endtimefromAttendence_ID= 0;
	//end
	
	private String startlocation ="";
	private int startlocationNo = 0;
	String isKm = "N";

	public WVehicleTripV2(){
		//log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 int StatusID =getStatusID();
			 if(StatusID==1)
			 {	 
				 createSelectionPanel();
			 }
			 //	Center
			 form.appendChild(grpSelectionPanel1);
			 form.appendChild(grpSelectionPanel);
			 form.appendChild(grpSelectionPanel2);
			 form.appendChild(confirmPanel);
			 form.setBorder("normal");
			confirmPanel.setEnabled("Ok", true);
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	/*
	protected void initForm(){
		//log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 int StatusID =getStatusID();
			 if(StatusID==1)
			 {	 
				 createSelectionPanel();
			 }
			 //	Center
			 form.appendChild(grpSelectionPanel1);
			 form.appendChild(grpSelectionPanel);
			 form.appendChild(grpSelectionPanel2);
			 form.appendChild(confirmPanel);
			 form.setBorder("normal");
			confirmPanel.setEnabled("Ok", true);
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	*///	init

	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception {
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
	//  Date set to Login Date
		//=========by ayesha
		//dateTimeField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//endDateTimeField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//end ayesha
		
		int AD_Column_ID =getAD_Column_ID();
		MLookup lookupVID = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		vehicleSearch = new WSearchEditor("Vehicle_Info_ID", true, false, true, lookupVID);
		vehicleSearch.addValueChangeListener(this);
		// Location 
	
		int status_id=0;		 
		 if(AD_Org_ID!=0){
			status_id = 1;
		 }else{
//			 Messagebox.show("Login with * org?","Error",1,Messagebox.ERROR);
			 FDialog.error(m_WindowNo, form, "Error", "Login with * org" );
			 return ;
			}		 
		 setStatusID(status_id);  
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel (){	
		
		helperID=0;
		empID=0;
		orgLabel.setValue("Organization"); 
		orgLabel.setTooltiptext(versionNo); 
		isInTime.setValue("Time");

		vehicleLabel.setText("Vehicle ID");
		employeeLabel.setValue("Driver Code");
		employeeValue.setValue(" ");
		employeeLabel1.setValue("Driver Name");
		helperLabel.setValue("Helper Code");
		helperName.setValue("Helper Name");
		helperval.setValue(" ");
		dateLabel.setValue("Start Date and Time");
		endDateLabel.setValue("End Date and Time");
		tripLabel.setValue("Trip");
		odometerValueLabel.setValue("Start odometer value");
		fuelInTankLabel.setValue("Tank Capacity ");
		startLocationLabel.setValue("Start Location");
		endLocationLabel.setValue("Load/Unload Point");
		endLocationLabel1.setValue("Load/Unload Point");
		startdesLabel.setValue("Description");
		acoilLabel.setValue("A/C OiL ");
		
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		cb.addActionListener(this);	
		Caption caption = new Caption("Start Trip"); 

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel1.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();		
		row1 = rows.newRow();
		row1.setStyle("background-color: #ebf5fb");
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgLabel.setStyle("font-weight:bold");
		
		Label t = new Label("Trip Date");
		row1.appendCellChild(t,1);
		row1.appendCellChild(TripDateField.getComponent(),1);
		ZKUpdateUtil.setWidth(TripDateField.getComponent(), "100%");
		t.setStyle("font-weight:bold");
		
		row1.appendCellChild(isInTime,1);
		timeField.setRows(1);
		timeField.setMold("select");
		timeField.setName("time");
		KeyNamePair[] timePair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
		list1.add(new KeyNamePair(1, "Start Trip"));
		list1.add(new KeyNamePair(2, "End Trip"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        timePair=retValue1;

		for (int i = 0; i < timePair.length; i++)
		{
			timeField.appendItem(timePair[i].getName(), timePair[i]);
		}
		row1.appendCellChild(timeField,1);
		timeField.addActionListener(this);
		timeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(timeField, "100%");
		isInTime.setStyle("font-weight:bold");
				
		row1.appendCellChild(vehicleLabel,1);
		row1.appendCellChild(vehicleSearch.getComponent(),2);
		vehicleSearch.setReadWrite(false);
		ZKUpdateUtil.setWidth(vehicleSearch.getComponent(), "100%");
		vehicleLabel.setStyle("font-weight:bold");
		
		Grid parameterLayout1 = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel1);
		parameterPanel1.setVisible(true);
		parameterLayout1.setHeight("100%");
		parameterLayout1.setHeight("100%");
		
		parameterPanel1.appendChild(parameterLayout1);
		parameterLayout1.setVisible(true);
		rows = parameterLayout1.newRows();		
		row1 = rows.newRow();
		row1.setStyle("background-color: #f5f4f9");

		//driver
		Label lb1=new Label();
		Label lb2=new Label();	
		
		row1.appendCellChild(employeeLabel,1);
		row1.appendCellChild(driverTxt,1);
		driverTxt.setStyle("width:150px;Height:18px;font-weight: bold");
		driverTxt.addEventListener(Events.ON_CHANGE, this);
		driverTxt.setReadonly(true);
		
		row1.appendCellChild(employeeLabel1,1);
		row1.appendCellChild(employeeValue,1);
		/*
		KeyNamePair[] employeeKeyNamePair = getEmployee();
		employeeField.setRows(1);
		employeeField.setMold("select");
		
		for (int i = 0; i < employeeKeyNamePair.length; i++)
		{
			employeeField.appendItem(employeeKeyNamePair[i].getName(), employeeKeyNamePair[i]);
		}
		
		row1.appendChild(employeeLabel);
		row1.appendChild(employeeField);
		employeeField.addEventListener(Events.ON_SELECT, this);
		*/
	///	row1.appendChild(lb1);
	///	row1.appendChild(lb2);
		//end Driver
		row1 = rows.newRow();
		row1.setStyle("background-color: #e8f6f3");
		
		row1.appendCellChild(helperLabel,1);
		row1.appendCellChild(helperTxt,1);
		helperTxt.setReadonly(true);
		helperTxt.setStyle("width:150px;Height:18px;font-weight: bold");
		helperTxt.addEventListener(Events.ON_CHANGE, this);
		
		
		row1.appendCellChild(helperName,1);
		//row1.appendChild(helperval);
		row1.appendCellChild(helpervalTxt,1);
		helpervalTxt.setStyle("width:150px;Height:18px;font-weight: bold");
		helpervalTxt.setReadonly(true);
		

		/*
		//Helper
		KeyNamePair[] helperKeyNamePair = getTransportHelper();
		helperField.setRows(1);
		helperField.setMold("select");
		for (int i = 0; i < helperKeyNamePair.length; i++)
		{
			helperField.appendItem(helperKeyNamePair[i].getName(), helperKeyNamePair[i]);
		}
		row1.appendChild(helperLabel);
		row1.appendChild(helperField);
		helperField.addEventListener(Events.ON_SELECT, this);
		*/
		//end Helper
		
		row1 = rows.newRow();
		row1.setStyle("background-color: #f5f4f9");
		
		row1.appendCellChild(dateLabel,1);
		//=======by ayesha
		//row1.appendCellChild(dateTimeField.getComponent(),1);
		KeyNamePair[] dateTimeKeyNamePair = getAttendance( );
		startdateTimeField.setRows(1);
		startdateTimeField.setMold("select");
		for (int i = 0; i < dateTimeKeyNamePair.length; i++) {
			startdateTimeField.appendItem(dateTimeKeyNamePair[i].getName(), dateTimeKeyNamePair[i]);
		}
		startdateTimeField.setWidth("100%");
		row1.appendCellChild(startdateTimeField, 1);
		startdateTimeField.addEventListener(Events.ON_SELECT, this);
		//end
		
		
		row1.appendCellChild(tripLabel,1);
		row1.appendCellChild(tripField.getComponent(),1);

		row1 = rows.newRow();
		row1.setStyle("background-color: #e8f6f3");
		row1.appendCellChild(odometerValueLabel,1);
		row1.appendCellChild(odometerValueField.getComponent(),1);
		odometerValueField.setValue(0.00);
		odometerValueField.setReadWrite(true);
		row1.appendCellChild(fuelInTankLabel,1);
		row1.appendCellChild(fuelInTankField.getComponent(),1);
		
		row1 = rows.newRow();
		row1.setStyle("background-color: #f4f6f6");
		row1.appendCellChild(acoilLabel,1);
		row1.appendCellChild(acoilValueField.getComponent(),1);
		acoilValueField.setValue(0.00);
		
		row1.appendCellChild( new Label() ,2);
		
		row1 = rows.newRow();	
		row1.setStyle("background-color: #e8f6f3");
		
		row1.appendCellChild(startLocationLabel,1);
		KeyNamePair[] startLocKeyNamePair = getStartLocation(); //getLocation();
		startLocField1.setRows(1);
		startLocField1.setMold("select");
		
		for (int i = 0; i < startLocKeyNamePair.length; i++)
		{
			startLocField1.appendItem(startLocKeyNamePair[i].getName(), startLocKeyNamePair[i]);
		}
		row1.appendCellChild(startLocField1,1);
		row1.appendCellChild(endLocationLabel,1);
		ZKUpdateUtil.setWidth(startLocField1, "100%");
		startLocField1.addEventListener(Events.ON_SELECT, this);
		
		KeyNamePair[] endLocKeyNamePair = getEndLocation(); //getLocation();
		endLocField1.setRows(1);
		endLocField1.setMold("select");
		
		for (int i = 0; i < endLocKeyNamePair.length; i++)
		{
			endLocField1.appendItem(endLocKeyNamePair[i].getName(), endLocKeyNamePair[i]);
		}
		row1.appendCellChild(endLocField1,1);
		ZKUpdateUtil.setWidth(endLocField1, "100%");
		
		/*
		row1 = rows.newRow();
		row1.appendCellChild(prodLabel,1);
		row1.appendCellChild(prodTxt,1);
		prodTxt.setStyle("width:250px;Height:18px;font-weight: bold");
		
		row1.appendCellChild(prodQtyLabel,1);
		row1.appendCellChild(prodQtyField.getComponent(),1);
		prodTxt.setReadonly(true);
		prodQtyField.setReadWrite(false);
		*/

		Grid parameterLayout4 = new Grid();
		parameterLayout4.setHeight("100%");		
		parameterPanel1.appendChild(parameterLayout4);
		rows = parameterLayout4.newRows();
		parameterLayout4.setVisible(true);
		row1 = rows.newRow();
		row1.setStyle("background-color: #f5f4f9");
		des.setStyle("width:950px;left:0%");
		des.setMultiline(true);
		row1.appendCellChild(startdesLabel,1);
		row1.appendCellChild(des,5);
		
		vehicleSearch.setReadWrite(false);
		employeeField.setEnabled(false);
		helperField.setEnabled(false);
		//============by ayesha
		//dateTimeField.setReadWrite(false);
		startdateTimeField.setEnabled(false);
		//end
		tripField.setReadWrite(false);
		odometerValueField.setReadWrite(false);
		fuelInTankField.setReadWrite(false);
		startLocField1.setEnabled(false);
		endLocField1.setEnabled(false);
		des.setEnabled(false);		
		
		Caption caption1 = new Caption("End Trip");
		Grid parameterLayout2 = new Grid();
		
		grpSelectionPanel2.appendChild(parameterPanel2);
		parameterPanel2.setVisible(true);
		parameterLayout2.setHeight("100%");
		parameterLayout2.setHeight("100%");
		
		parameterPanel2.appendChild(parameterLayout2);
		parameterLayout2.setVisible(true);
		rows = parameterLayout2.newRows();		
		row1 = rows.newRow();
		
		tempLabel.setValue("A/C On");
		mobilOKLabel.setValue("Engine Oil OK");
		endOdometerValueLabel.setValue("End Odometer Value");
		distCoveredLabel.setValue("Distance Covered (Km)");
		distCoveredGPRSLabel.setValue("Distance Covered GPRS(Km)");
		endFuelInTankLabel.setValue("Remaining Fuel(Tank)");
		dmgQtyLabel.setValue("Product Delivery Quantity");
		dmgEstimateLabel.setValue("Standard Duration");
		vehicleInspectionLabel.setValue("Vehicle Inspection");
		fuelPurchasedLabel.setValue("Fuel Purchased");
		
		fualRequiredLabel.setValue("Fuel Required");
		fuelAllocatedLabel.setValue("Fuel Allocated");

		enddesLabel.setValue("Description");
		
		row1 = rows.newRow();
		row1.setStyle("background-color: #f4f6f6");
		
		row1.appendCellChild(endDateLabel,1);
		//============by ayesha
		//row1.appendCellChild(endDateTimeField.getComponent(),1);
		//endDateTimeField.setReadWrite(false);
		KeyNamePair[] enddateTimeKeyNamePair = getAttendance( );
		enddateTimeField.setRows(1);
		enddateTimeField.setMold("select");
		for (int i = 0; i < enddateTimeKeyNamePair.length; i++) {
			enddateTimeField.appendItem(enddateTimeKeyNamePair[i].getName(), enddateTimeKeyNamePair[i]);
		}
		enddateTimeField.setWidth("100%");
		row1.appendCellChild(enddateTimeField, 1);
		enddateTimeField.addEventListener(Events.ON_SELECT, this);
		enddateTimeField.setEnabled(false);
		//end
		
		row1.appendCellChild(endLocationLabel1,1);
		KeyNamePair[] endLocKeyNamePair1 =  getEndLocation(); //getLocation();
		endLocField.setRows(1);
		endLocField.setMold("select");
		
		for (int i = 0; i < endLocKeyNamePair1.length; i++)
		{
			endLocField.appendItem(endLocKeyNamePair1[i].getName(), endLocKeyNamePair1[i]);
		}
		row1.appendCellChild(endLocField,1);
		ZKUpdateUtil.setWidth(endLocField, "100%");
		
		/*
		row1 = rows.newRow();
		row1.appendCellChild(tempLabel,1);
		ctemp.setChecked(false);
		row1.appendCellChild(ctemp,1);
		row1.appendCellChild(mobilOKLabel,1);
		cMobil.setChecked(false);
		row1.appendCellChild(cMobil,1);
		*/
		
		row1 = rows.newRow();
		row1.setStyle("background-color: #e8f6f3");
		row1.appendCellChild(endOdometerValueLabel,1);
		row1.appendCellChild(endOdometerValueField.getComponent(),1);
		endOdometerValueField.setValue(0.00);
		endOdometerValueField.addValueChangeListener(this);
		row1.appendCellChild(distCoveredLabel,1);
		row1.appendCellChild(distCoveredField.getComponent(),1);
		distCoveredField.addValueChangeListener(this);
		
		
		row1 = rows.newRow();
		row1.setStyle("background-color: #f4f6f6");
		row1.appendCellChild(fualRequiredLabel,1);
		row1.appendCellChild(fualReqField.getComponent(),1);
		fualReqField.setValue(0.00);
		fualReqField.setReadWrite(false);
		row1.appendCellChild(fuelAllocatedLabel,1);
		row1.appendCellChild(fualallocField.getComponent(),1);
		fualallocField.setValue(0.00);
		fualallocField.addValueChangeListener(this);
		
		row1 = rows.newRow();
		row1.setStyle("background-color: #e8f6f3");
		row1.appendCellChild(fuelPurchasedLabel,1);
		fuelPurchasedField.setValue("0.00");
		row1.appendCellChild(fuelPurchasedField.getComponent(),1);
		row1.appendCellChild(endFuelInTankLabel,1);
		row1.appendCellChild(endFuelInTankField.getComponent(),1);
		endFuelInTankField.setReadWrite(false);
		
		
		row1 = rows.newRow();
		row1.setStyle("background-color: #f4f6f6");
		row1.appendCellChild(dmgQtyLabel,1);
		row1.appendCellChild(dmgQtyField.getComponent(),1);
		dmgQtyField.setValue(0.00);
		row1.appendChild(vehicleInspectionLabel);
		
		vehicleInspectionField.setRows(1);
		vehicleInspectionField.setMold("select");
		vehicleInspectionField.setName("vehicleInspection");
		KeyNamePair[] vehicleInspectionPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Ok"));
		list.add(new KeyNamePair(2, "Minor Damage"));
		list.add(new KeyNamePair(3, "Major Damage"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        vehicleInspectionPair=retValue;

		for (int i = 0; i < vehicleInspectionPair.length; i++)
		{
			vehicleInspectionField.appendItem(vehicleInspectionPair[i].getName(), vehicleInspectionPair[i]);
		}
		row1.appendCellChild(vehicleInspectionField,1);
		vehicleInspectionField.addActionListener(this);
		vehicleInspectionField.addEventListener(Events.ON_SELECT, this);
		
		Label lb=new Label();
		Label lb3=new Label();
		row1 = rows.newRow();
		row1.setStyle("background-color: #e8f6f3");
		row1.appendCellChild(dmgEstimateLabel,1);
		row1.appendCellChild(dmgEstimateField,1);
		row1.appendCellChild(distCoveredGPRSLabel,1);
		row1.appendCellChild(distCoveredgprsField.getComponent(),1);

		Grid parameterLayout3 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel2.appendChild(parameterLayout3);
		rows = parameterLayout3.newRows();
		parameterLayout3.setVisible(true);
		row1 = rows.newRow();
		row1.setStyle("background-color: #f4f6f6");
		enddes.setStyle("width:100%;left:0%");
		enddes.setMultiline(true);
		row1.appendCellChild(enddesLabel,1);
		row1.appendCellChild(enddes,5);
		
		ctemp.setEnabled(false);
		cMobil.setEnabled(false);
		//endDateTimeField.setReadWrite(false); //blocked by ayesha
		enddateTimeField.setEnabled(false);
		endLocField.setVisible(false);
		endOdometerValueField.setReadWrite(false);
		endFuelInTankField.setReadWrite(false);
		dmgQtyField.setReadWrite(false);
		vehicleInspectionField.setEnabled(false);
		dmgEstimateField.setEnabled(false);
		fuelPurchasedField.setReadWrite(false);
		distCoveredField.setReadWrite(false);
		distCoveredgprsField.setReadWrite(false);
		enddes.setEnabled(false);
		
		grpSelectionPanel.setVisible(false);
		grpSelectionPanel2.setVisible(false);
			
	    grpSelectionPanel.appendChild(caption);
	    grpSelectionPanel2.appendChild(caption1);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel
	
	
	private void startTripEnable(){
		
		helperID=0;
		empID=0;
		helperTxt.setValue("");
		helperval.setValue(" ");
		helperTxt.setReadonly(false);
		helpervalTxt.setValue(" ");
		
		prodTxt.setValue("");
		prodTxt.setReadonly(false);
		prodQtyField.setValue("0");
		prodQtyField.setReadWrite(true);

		driverTxt.setValue("");
		employeeValue.setValue(" ");
		driverTxt.setReadonly(false);
		
		parameterPanel1.setVisible(true);
		vehicleSearch.setReadWrite(true);
		employeeField.setEnabled(true);
		
		helperField.setEnabled(true);		
		//============by ayesha
		//dateTimeField.setReadWrite(true);
		startdateTimeField.setEnabled(true);
		//end
		tripField.setReadWrite(true);
		odometerValueField.setReadWrite(true);
		fuelInTankField.setReadWrite(true);
		startLocField1.setEnabled(true);
		endLocField1.setEnabled(true);
		des.setEnabled(true);	
		ctemp.setEnabled(false);
		cMobil.setEnabled(false);
		endOdometerValueField.setReadWrite(false);
		//endDateTimeField.setReadWrite(false);
		enddateTimeField.setEnabled(false);
		endLocField.setVisible(false);
		endFuelInTankField.setReadWrite(false);
		dmgQtyField.setReadWrite(false);
		vehicleInspectionField.setEnabled(false);
		dmgEstimateField.setEnabled(false);
		fuelPurchasedField.setReadWrite(false);
		enddes.setEnabled(false);
		fualReqField.setValue("0.00");
		acoilValueField.setValue("0.00");
		acoilValueField.setReadWrite(true);
	}
	
	private void endTripEnable(){
		parameterPanel2.setVisible(true);
		employeeField.setEnabled(false);
		helperField.setEnabled(false);
		//============by ayesha
		//dateTimeField.setReadWrite(false);
		startdateTimeField.setEnabled(false);
		//end
		tripField.setReadWrite(false);
		odometerValueField.setReadWrite(false);
		fuelInTankField.setReadWrite(false);
		startLocField1.setEnabled(false);
		endLocField1.setEnabled(false);
		des.setEnabled(false);	
		
		ctemp.setEnabled(true);
		cMobil.setEnabled(true);
		//endDateTimeField.setReadWrite(true);
		enddateTimeField.setEnabled(true);
		endLocField.setVisible(true);
		endOdometerValueField.setReadWrite(true);
		endFuelInTankField.setReadWrite(false);
		dmgQtyField.setReadWrite(true);
		vehicleInspectionField.setEnabled(true);
		
		fuelPurchasedField.setReadWrite(true);
		enddes.setEnabled(true);	
		fualReqField.setValue("0.00");
		fualallocField.setValue("0.00");
		fualallocField.setReadWrite(true);
	}
	
	private void startTripDisable(){
		employeeField.setEnabled(false);
		helperField.setEnabled(false);
		//============by ayesha
		//dateTimeField.setReadWrite(false);
		startdateTimeField.setEnabled(false);
		//end
		tripField.setReadWrite(false);
		odometerValueField.setReadWrite(false);
		fuelInTankField.setReadWrite(false);
		startLocField1.setEnabled(false);
		endLocField1.setEnabled(false);
		des.setEnabled(false);	
		acoilValueField.setValue("0.00");
		acoilValueField.setReadWrite(false);
		distCoveredgprsField.setValue("0.00");
		fualReqField.setValue("0.00");
		
	}
	private void endTripDisable(){
		ctemp.setEnabled(false);
		cMobil.setEnabled(false);
		endOdometerValueField.setReadWrite(false);
		//endDateTimeField.setReadWrite(false);
		enddateTimeField.setEnabled(false);
		endLocField.setVisible(false);
		endFuelInTankField.setReadWrite(false);
		dmgQtyField.setReadWrite(false);
		vehicleInspectionField.setEnabled(false);
		dmgEstimateField.setEnabled(false);
		fuelPurchasedField.setReadWrite(false);
		distCoveredField.setReadWrite(false);
		distCoveredgprsField.setReadWrite(false);
		enddes.setEnabled(false);
		fualallocField.setValue("0.00");
		fualallocField.setReadWrite(false);
		distCoveredgprsField.setValue("0.00");
		fualReqField.setValue("0.00");
		
	}
	
	
	private void clearText(){	
		
		helperID=0;
		empID=0;
		helperTxt.setValue("");
		helperval.setValue(" ");
		helperTxt.setReadonly(true);
		helpervalTxt.setValue(" ");
		prodTxt.setValue("");
		prodTxt.setReadonly(true);
		prodQtyField.setValue("0");
		prodQtyField.setReadWrite(false);

		driverTxt.setValue("");
		employeeValue.setValue(" ");
		driverTxt.setReadonly(true);
		
		vehicle_tripID=0;
		vehicleSearch.setValue(null);
		employeeField.setValue("");
		helperField.setValue("");
		tripField.setValue(null);
		odometerValueField.setValue(0.00);
		fuelInTankField.setValue(null);
		startLocField1.setValue("");
		endLocField1.setValue("");
		des.setValue("");	
				
		ctemp.setChecked(false);
		//endDateTimeField.setReadWrite(false);
		enddateTimeField.setEnabled(false);
		endLocField.setVisible(false);
		cMobil.setChecked(false);
		endOdometerValueField.setValue(0.00);
		endFuelInTankField.setValue(null);
		dmgQtyField.setValue(0.00);
		vehicleInspectionField.setValue("");
		dmgEstimateField.setValue(null);
		fuelPurchasedField.setValue("0.00");
		distCoveredField.setValue(null);
		enddes.setValue(null);
		fualallocField.setValue("0.00");
		fualallocField.setReadWrite(false);
		acoilValueField.setValue("0.00");
		acoilValueField.setReadWrite(false);
		
		starttimefromAttendence_ID = 0;
		startdateTimeField.removeAllItems();
		endtimefromAttendence_ID= 0;
		enddateTimeField.removeAllItems();	
	}

	private KeyNamePair[] getEmployee(){
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
			+"SELECT cb.C_BPartner_ID,cb.Value||' '||'['||cb.Name||']' as Name  FROM  C_BPartner cb  " +
			" JOIN hr_employee e on(e.c_bpartner_id=cb.c_bpartner_id)"+
			" join hr_job j on(j.hr_job_id=e.hr_job_id) "+
			" join HR_Department d on(e.HR_Department_ID=d.HR_Department_ID) "+
					" WHERE cb.isEmployee='Y'"
					+" AND cb.isActive='Y'"
					+" AND e.isActive='Y'"
					+" AND j.name like '%Driver%'" 
					+" AND d.name='Transport'"
					+" AND cb.AD_Client_ID="+AD_Client_ID
					+" ORDER BY cb.Value,cb.Name";	
			
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getEmployee
	
	private int gethelperid(String value){
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int C_BPartner_ID=0;
		helperval.setValue(" ");
		helpervalTxt.setValue(" ");
		helpervalTxt.setReadonly(true);
		
		PreparedStatement pstmt=null;
		ResultSet rs = null;
		
		String sql = ""
				+"SELECT cb.C_BPartner_ID,cb.Value||' '||'['||cb.Name||']' as Name,cb.Value  FROM  C_BPartner cb  " +
				" JOIN hr_employee e on(e.c_bpartner_id=cb.c_bpartner_id)"+
				" join hr_job j on(j.hr_job_id=e.hr_job_id) "+
				//" join HR_Department d on(e.HR_Department_ID=d.HR_Department_ID) "+
						" WHERE cb.isEmployee='Y'"
						+" AND cb.isActive='Y'";
		if(value.compareTo("7777777")!=0) { //7777777 is inactive @16oct2024@
			sql = sql+" AND e.isActive='Y' ";
		}
		sql= sql			
						+" AND j.name like '%Helper%'"
						//+" AND d.name='Transport'"+
						+" AND cb.Value='"+value
						+"' AND cb.AD_Client_ID="+AD_Client_ID
						+" ORDER BY cb.Name,cb.Value";		

		try {
			pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				C_BPartner_ID = rs.getInt(1);
				helperval.setValue(""+rs.getString(2));
				helpervalTxt.setValue(""+rs.getString(2));
				if(rs.getString(3).compareTo("7777777")==0){
					helpervalTxt.setValue(" ");
					helpervalTxt.setReadonly(false);
				}
			}
			rs.close();
			pstmt.close();
			rs=null;
			pstmt=null;
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		
		return C_BPartner_ID;
	}
	
	private int getempid(String value){
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int C_BPartner_ID=0;
		PreparedStatement pstmt=null;
		ResultSet rs = null;
		employeeValue.setValue(" ");
		String sql = ""
			+"SELECT cb.C_BPartner_ID,cb.Value||' '||'['||cb.Name||']' as Name  FROM  C_BPartner cb  " +
			" JOIN hr_employee e on(e.c_bpartner_id=cb.c_bpartner_id)"+
			" join hr_job j on(j.hr_job_id=e.hr_job_id) "+
			" join HR_Department d on(e.HR_Department_ID=d.HR_Department_ID) "+
					" WHERE cb.isEmployee='Y'"
					//+" AND cb.isActive='Y'"
					//+" AND e.isActive='Y'"
					+" AND j.name like '%Driver%'" 
					+" AND d.name='Transport'" +
					" AND cb.Value='"+value
					+"' AND cb.AD_Client_ID="+AD_Client_ID
					+" ORDER BY cb.Value,cb.Name";	

		try {
			pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				C_BPartner_ID = rs.getInt(1);
				employeeValue.setValue(""+rs.getString(2));
			}
			rs.close();
			pstmt.close();
			rs=null;
			pstmt=null;
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return C_BPartner_ID;
	}

	/**
	 * Method added by shyamal on 04-01-16
	 * @return
	 */
	private KeyNamePair[] getTransportHelper(){
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
			+"SELECT cb.C_BPartner_ID,cb.Name||' '||'['||cb.Value||']' as Name  FROM  C_BPartner cb  " +
			" JOIN hr_employee e on(e.c_bpartner_id=cb.c_bpartner_id)"+
			" join hr_job j on(j.hr_job_id=e.hr_job_id) "+
			" join HR_Department d on(e.HR_Department_ID=d.HR_Department_ID) "+
					" WHERE cb.isEmployee='Y'"
					//+" AND cb.isActive='Y'"
					//+" AND e.isActive='Y'"
					+" AND j.name='Helper'"
					+" AND d.name='Transport'"
					+" AND cb.AD_Client_ID="+AD_Client_ID
					+" ORDER BY cb.Name,cb.Value";	
			
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getEmployee
	
	private KeyNamePair[] getLocation(){
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
			+" select ad_org_id,name from ad_org where ad_org_id != 0 and isActive='Y' and isSummary='N' AND AD_Client_ID=" +AD_Client_ID+
					" order by name ";	
			
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getEmployee

	public void valueChange (ValueChangeEvent e){
		String name = e.getPropertyName();//"Date
		Object value = e.getNewValue();

		if (name.equals("Vehicle_Info_ID"))
		{
			vehicleSearch.setValue(value);
			if(value != null)
			{
				vehicle_info_id = ((Integer)value).intValue();
				System.out.println("Vehicle ID= "+vehicle_info_id);
			}
			if(vehicle_info_id != 0)
			{
	
			ListItem listitemTimeField = timeField.getSelectedItem();
			Object timeFieldvalue =null;
			KeyNamePair timeFieldKeyNamePair = null;
			if ( listitemTimeField != null)
			{
				timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
				timeFieldvalue= timeFieldKeyNamePair.getKey();
				time_ID=Integer.valueOf( timeFieldvalue+"").intValue();
			}			
			if(time_ID==1)
			{
				sTrip=getProcessForStartTrip(vehicle_info_id,null);
				if(sTrip)
				{
				 FDialog.error(m_WindowNo, form, "Error", "Already there is one start trip entry for this vehicle.One end trip entry has to be given first." );
				 vehicle_tripID=0;
				 startTripDisable();
				}
				else
				{
					startTripEnable();
					BigDecimal cap=getvehicleCapacity(vehicle_info_id);
					BigDecimal odometerValue=getodometerValue(vehicle_info_id);
					if(odometerValue.signum()!=1)
						odometerValueField.setReadWrite(true);
					odometerValueField.setValue(odometerValue);
					fuelInTankField.setValue(cap);
					fuelInTankField.setReadWrite(false);
					
					//========by ayesha
					starttimefromAttendence_ID=0;
					startdateTimeField.removeAllItems();
					KeyNamePair[] dateTimeKeyNamePair = getAttendance( );
					for (int i = 0; i < dateTimeKeyNamePair.length; i++) {
						startdateTimeField.appendItem(dateTimeKeyNamePair[i].getName(), dateTimeKeyNamePair[i]);
					}
				}
				
				//refresh Start location 
				startlocation ="";
				startlocationNo =0;
				
				String sql = " select iskm from Vehicle_Info where Vehicle_Info_ID = "+vehicle_info_id;
				isKm = DB.getSQLValueString(get_TrxName(), sql, (Object[])null);
								
				startLocField1.removeAllItems();
				KeyNamePair[] startLocKeyNamePair = getStartLocation(); //getLocation();				
				for (int i = 0; i < startLocKeyNamePair.length; i++)
				{
					startLocField1.appendItem(startLocKeyNamePair[i].getName(), startLocKeyNamePair[i]);
				}
				
				endLocField.removeAllItems();
				KeyNamePair[] endLocKeyNamePair1 = getEndLocation();
				for (int i = 0; i < endLocKeyNamePair1.length; i++)
				{
					endLocField.appendItem(endLocKeyNamePair1[i].getName(), endLocKeyNamePair1[i]);
				}
				//end 
				
			}
			if(time_ID==2)
			{
				
				if(vehicle_info_id <=0) {
					return;
				}
				
				eTrip=getVehicleTripID(vehicle_info_id,null);
				if(!eTrip)
				{
					FDialog.error(m_WindowNo, form, "Error", "There is no start trip entry for this vehicle.");
					vehicle_tripID=0;
					endTripDisable();
				}
				else
				{
					endTripEnable();
					BigDecimal startOdmtrValue=Env.ZERO;
					startOdmtrValue=getStartOdometerValue(vehicle_info_id);
					System.out.println(startOdmtrValue);
					//fualReqField
					if(startOdmtrValue.compareTo(Env.ZERO) > 0)
					{
						endOdometerValueField.setReadWrite(true);
						distCoveredField.setReadWrite(false);
						distCoveredgprsField.setReadWrite(true);
					}
					else
					{
						endOdometerValueField.setReadWrite(false);
						distCoveredField.setReadWrite(true);
						distCoveredgprsField.setReadWrite(true);
					}
					
					endLocField.removeAllItems();


					startlocation ="";
					startlocationNo =0;
					
					int endLocField_ID=getendtripLoc();
					if(endLocField_ID <= 0) {
						 endLocField_ID=getendtripOrg();
						 startlocationNo = 2;
					}else {
						startlocationNo =1;
					}
					
					if(startlocationNo == 1) {
						X_T_Allowance_Location tAllow = new X_T_Allowance_Location(Env.getCtx(), endLocField_ID, null);
						startlocation = tAllow.getStartLocation();
					}
					
					KeyNamePair[] endLocKeyNamePair1 = getEndLocation();
					endLocField.setRows(1);
					endLocField.setMold("select");
					int select=0;
					for (int i = 0; i < endLocKeyNamePair1.length; i++)
					{
						endLocField.appendItem(endLocKeyNamePair1[i].getName(), endLocKeyNamePair1[i]);
						if(endLocKeyNamePair1[i].getKey() !=-1)
						{
							int endLocKeyNamePair_ID=endLocKeyNamePair1[i].getKey();
							if(endLocKeyNamePair_ID==endLocField_ID){
								select=i;
							}
						}
					}
					if(endLocKeyNamePair1!=null && endLocKeyNamePair1.length >1)
					{	
						endLocField.setSelectedIndex(select);
					}
					
					
					//========by ayesha
					endtimefromAttendence_ID=0;
					enddateTimeField.removeAllItems();
					KeyNamePair[] dateTimeKeyNamePair = getAttendance( );
					for (int i = 0; i < dateTimeKeyNamePair.length; i++) {
						enddateTimeField.appendItem(dateTimeKeyNamePair[i].getName(), dateTimeKeyNamePair[i]);
					}
					//end
				}
			}
			}
		}
		if (name.equals("Number"))
		{
			BigDecimal startOdmtrValue=Env.ZERO;
			startOdmtrValue=getStartOdometerValue(vehicle_info_id);
			if(startOdmtrValue.compareTo(Env.ZERO) > 0)
			{
				BigDecimal distCovered=Env.ZERO;
				BigDecimal endOdmtr=Env.ZERO;
				endOdmtr=(BigDecimal)endOdometerValueField.getValue();

				distCovered=endOdmtr.subtract(startOdmtrValue);
				if(distCovered.signum()<= 0)
				{
					FDialog.error(m_WindowNo, form, "Distance covered Should be garter than Zero" +
							"<br> Start Odometer Value= " +endOdmtr.add(distCovered.abs())+
							"<br> So, End Odometer Value Should be Grated then "+endOdmtr.add(distCovered.abs()));
					distCoveredField.setValue("0.00");
					return;
				}
				distCoveredField.setValue(distCovered);
				
				BigDecimal KPLStandard=getKPLStandard(vehicle_info_id);
				if(KPLStandard.signum()< 1)
				{
					FDialog.info(m_WindowNo, form, "KPLStandard not Found For this Vehicle " +
							"<br> Or KPL Standard Should Be Grater then Zero");
					fualReqField.setValue("0");
					isEntered=false;
					return;
				}
				BigDecimal FuelRequired=distCovered.divide(KPLStandard, 2, BigDecimal.ROUND_HALF_UP);
				fualReqField.setValue(FuelRequired);
				
				if(time_ID==2){
					BigDecimal fuelbal=getfuelbal();
					BigDecimal fualalloc =(BigDecimal)fualallocField.getValue();
					if(fualalloc.compareTo(FuelRequired)==1){
						FDialog.info(m_WindowNo, form, "Allocated Fuel Qty is Greater than Required Fuel For this Trip. " +
								"<br> Please Check."
								+ "<br> Fuel Balance: "+fuelbal+" Ltr");
					}
					else if(fualalloc.compareTo(Env.ZERO)==1){
						FDialog.info(m_WindowNo, form, " Fuel Balance: "+fuelbal+" Ltr");
					}
					
				}
				//X_Vehicle_Trip vTrip= new X_Vehicle_Trip(Env.getCtx(),vehicle_tripID,null);
				
			}
			else{
				BigDecimal KPLStandard=getKPLStandard(vehicle_info_id);
				if(KPLStandard.signum()< 1)
				{
					FDialog.info(m_WindowNo, form, "KPLStandard not Found For this Vehicle " +
							"<br> Or KPL Standard Should Be Grater then Zero");
					fualReqField.setValue("0");
					isEntered=false;
					return;
				}
				BigDecimal distCovered=(BigDecimal)distCoveredField.getValue();
				if(distCovered.signum()>0){
					BigDecimal FuelRequired=distCovered.divide(KPLStandard, 2, BigDecimal.ROUND_HALF_UP);
					fualReqField.setValue(FuelRequired);
				}
				
			}
		}
	}	

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception{
		log.config(e.getName());
		Object source = e.getTarget();		

		if(source == timeField){
			ListItem listitemTimeField = timeField.getSelectedItem();
			Object timeFieldvalue =null;
			KeyNamePair timeFieldKeyNamePair = null;
			if ( listitemTimeField != null)
			{
				timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
				timeFieldvalue= timeFieldKeyNamePair.getKey();
				time_ID=Integer.valueOf( timeFieldvalue+"").intValue();
			}
			
			if(time_ID== -1)
			{
				vehicleSearch.setReadWrite(false);
				grpSelectionPanel.setVisible(false);
				grpSelectionPanel2.setVisible(false);
				clearText();
				startTripDisable();
				endTripDisable();
			}
			
			if(time_ID==1)
			{
				vehicleSearch.setReadWrite(true);
				grpSelectionPanel2.setVisible(false);
				grpSelectionPanel.setVisible(true);			
				clearText();

			}
			if(time_ID==2)
			{
				vehicleSearch.setReadWrite(true);
				grpSelectionPanel.setVisible(false);
				grpSelectionPanel2.setVisible(true);
				startTripDisable();
				clearText();
			}
		}
		//=============by ayesha
		else if( source == startdateTimeField) {
			starttimefromAttendence_ID=0;
			
			ListItem employeeSelection=startdateTimeField.getSelectedItem();
			Object employeeFieldvalue =null;
			KeyNamePair employeeFieldKeyNamePair = null;
			if (employeeSelection != null)
			{
				employeeFieldKeyNamePair  = (KeyNamePair)employeeSelection.getValue();
				employeeFieldvalue= employeeFieldKeyNamePair.getKey();
				starttimefromAttendence_ID=Integer.valueOf( employeeFieldvalue+"").intValue();
			}						
		}
		else if( source == enddateTimeField) {
			endtimefromAttendence_ID=0;
			
			ListItem employeeSelection=enddateTimeField.getSelectedItem();
			Object employeeFieldvalue =null;
			KeyNamePair employeeFieldKeyNamePair = null;
			if (employeeSelection != null)
			{
				employeeFieldKeyNamePair  = (KeyNamePair)employeeSelection.getValue();
				employeeFieldvalue= employeeFieldKeyNamePair.getKey();
				endtimefromAttendence_ID=Integer.valueOf( employeeFieldvalue+"").intValue();
			}						
		}
		
		//end
		
		else if(source == vehicleInspectionField)
		{
		ListItem vehicleInspectionSelection=vehicleInspectionField.getSelectedItem();
		Object vehicleInspectionFieldvalue =null;
		KeyNamePair vehicleInspectionFieldKeyNamePair = null;
		int vehicleInspection_id=0;
		if (vehicleInspectionSelection != null)
		{
			vehicleInspectionFieldKeyNamePair  = (KeyNamePair)vehicleInspectionSelection.getValue();
			vehicleInspectionFieldvalue= vehicleInspectionFieldKeyNamePair.getKey();
			vehicleInspection_id=Integer.valueOf( vehicleInspectionFieldvalue+"").intValue();
			
			if((vehicleInspection_id == -1) ||(vehicleInspection_id == 1))
			{
				dmgEstimateField.setEnabled(false);
				
			}
			if((vehicleInspection_id == 2) ||(vehicleInspection_id == 3))
			{
				dmgEstimateField.setEnabled(true);
				
			}
		}
		}
		else if (source == driverTxt){
			
			empID=0;
			employeeValue.setValue(" ");
			String driverVAlue=driverTxt.getValue();
			if(driverVAlue.length()<1){
				return;
			}
			empID=getempid(driverVAlue);
			if(empID<1){
				FDialog.error(m_WindowNo, form, "Error", "Enter Valid Driver Code.");
				isEntered=false;
				driverTxt.setValue("");
				
				return;
			}
		}
		else if(source == employeeField)
		{
			ListItem employeeSelection=employeeField.getSelectedItem();
			Object employeeFieldvalue =null;
			KeyNamePair employeeFieldKeyNamePair = null;
			if (employeeSelection != null)
			{
				employeeFieldKeyNamePair  = (KeyNamePair)employeeSelection.getValue();
				employeeFieldvalue= employeeFieldKeyNamePair.getKey();
				empID=Integer.valueOf( employeeFieldvalue+"").intValue();
			}
		}
		else if(source == helperTxt){
			
			helperID=0;
			helperval.setValue(" ");
			String driverVAlue=helperTxt.getValue();
			if(driverVAlue.length()<1){
				return;
			}
			helperID=gethelperid(driverVAlue);
			if(helperID<1){
				FDialog.error(m_WindowNo, form, "Error", "Enter Valid Helper Code.");
				isEntered=false;
				helperTxt.setValue("");
				return;
			}
		}
		
		else if(source == helperField)
		{
			ListItem helperSelection=helperField.getSelectedItem();
			Object helperFieldvalue =null;
			KeyNamePair helperFieldKeyNamePair = null;
			if (helperSelection != null)
			{
				helperFieldKeyNamePair  = (KeyNamePair)helperSelection.getValue();
				helperFieldvalue= helperFieldKeyNamePair.getKey();
				helperID=Integer.valueOf(helperFieldvalue+"").intValue();
			}
		}
		
		else if(source == startLocField1)
		{
			startlocation ="";
			startlocationNo = 0;
			ListItem helperSelection=startLocField1.getSelectedItem();
			Object helperFieldvalue =null;
			KeyNamePair helperFieldKeyNamePair = null;
			if (helperSelection != null)
			{
				helperFieldKeyNamePair  = (KeyNamePair)helperSelection.getValue();
				helperFieldvalue= helperFieldKeyNamePair.getKey();
				startlocationNo = helperFieldKeyNamePair.getKey();
				startlocation=helperFieldKeyNamePair.getName();
			}
						
			KeyNamePair[] endLocKeyNamePair = getEndLocation(); //getLocation();
			endLocField1.removeAllItems();
			for (int i = 0; i < endLocKeyNamePair.length; i++)
			{
				endLocField1.appendItem(endLocKeyNamePair[i].getName(), endLocKeyNamePair[i]);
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
	
		else
		{			
			enableOK();
		}
	}	//	actionPerformed
	
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)endDateTimeField.getValue();

		//====by ayesha
		Timestamp DateTrx = null;
		if(endtimefromAttendence_ID > 0) {
			X_T_VehicleAttendance attendance = new X_T_VehicleAttendance(Env.getCtx(), endtimefromAttendence_ID, null);
			DateTrx = attendance.getdt_date();
		}
		//end 
		
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	private void isCheck() throws Exception{
		ListItem listitemTimeField = timeField.getSelectedItem();
		Object timeFieldvalue =null;
		KeyNamePair timeFieldKeyNamePair = null;
		if ( listitemTimeField != null)
		{
			timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
			timeFieldvalue= timeFieldKeyNamePair.getKey();
			time_ID=Integer.valueOf( timeFieldvalue+"").intValue();
		}	
		if(time_ID == -1)
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "Please select one Time from the list.");
			isEntered=false;
			return;
		}
		
		if(time_ID==1)
		{

			if(vehicleSearch.getValue()==null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "provide a vehicle id.");
				isEntered=false;
				return;
			}
		
			if(empID <= 0)
			{
				FDialog.error(m_WindowNo, "FillMandatory","Enter Driver Code");
				isEntered=false;
				return;
			}
			if(helperID <= 0)
			{
				FDialog.error(m_WindowNo, "FillMandatory","Enter Helper Code");
				isEntered=false;
				return;
			}
			MBPartner hpr=new MBPartner(Env.getCtx(),helperID,null);
			if(hpr.getValue().compareTo("7777777")==0)
			{
				String helername=helpervalTxt.getValue();
				if(helername!=null){
					if(helername.length()<2){
						FDialog.error(m_WindowNo, "FillMandatory","Enter Helper Name");
						isEntered=false;
						return;
					}
				}
				else{
					FDialog.error(m_WindowNo, "FillMandatory","Enter Helper Name");
					isEntered=false;
					return;
				}
			}

			//Timestamp DateTrx = (Timestamp)startdateTimeField.getValue();
			//===========by ayesha
			Timestamp DateTrx = null;
			if(starttimefromAttendence_ID > 0) {
				X_T_VehicleAttendance attendance = new X_T_VehicleAttendance(Env.getCtx(), starttimefromAttendence_ID, null);
				DateTrx = attendance.getdt_date();
			}
			//end
			
			if (DateTrx == null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select date and time.");
				isEntered=false;
				return;
			}
			
			if(tripField.getValue()==null)
			{
				FDialog.error(m_WindowNo, "FillMandatory","provide trip");
				isEntered=false;
				return;
			}
			if(tripField.getValue()!= null)
			{
				BigDecimal trip=(BigDecimal)tripField.getValue();
				if(trip.signum()<= 0)
				{
					FDialog.info(m_WindowNo, form, "you can not give negative or zero value for Trip field");
					isEntered=false;
					return;
				}
			}
			
			if(((BigDecimal)odometerValueField.getValue()).compareTo(Env.ZERO) < 0)
			{
				BigDecimal od=(BigDecimal)odometerValueField.getValue();
				if(od.signum()< 0)
				{
					FDialog.info(m_WindowNo, form, "you can not give  negative  value for  odometer value field");
					isEntered=false;
					return;
				}
			}

			if(fuelInTankField.getValue()==null)
			{
				FDialog.error(m_WindowNo, "FillMandatory","provide start Capacity");
				isEntered=false;
				return;
			}
			if(fuelInTankField.getValue() != null)
			{
				BigDecimal fuel=(BigDecimal)fuelInTankField.getValue();
				if(fuel.signum()< 0)
				{
					FDialog.info(m_WindowNo, form, "you can not give negative  value for Capacity field");
					isEntered=false;
					return;
				}
			}
			
			ListItem startLocSelection=startLocField1.getSelectedItem();
			Object startLocFieldvalue =null;
			KeyNamePair startLocFieldKeyNamePair = null;
			int startLoc_id=0;
			if (startLocSelection != null)
			{
				startLocFieldKeyNamePair  = (KeyNamePair)startLocSelection.getValue();
				startLocFieldvalue= startLocFieldKeyNamePair.getKey();
				startLoc_id=Integer.valueOf( startLocFieldvalue+"").intValue();
		
				if(startLoc_id <= 0)
				{
					FDialog.error(m_WindowNo, "FillMandatory","provide start location");
					isEntered=false;
					return;
				}
			}
			
			ListItem endLocSelection=endLocField1.getSelectedItem();
			Object endLocFieldvalue =null;
			KeyNamePair endLocFieldKeyNamePair = null;
			int endLoc_id=0;
			if (endLocSelection != null)
			{
				endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
				endLocFieldvalue= endLocFieldKeyNamePair.getKey();
				endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
		
				if(endLoc_id <= 0)
				{
					FDialog.error(m_WindowNo, "FillMandatory","Select an end location");
					isEntered=false;
					return;
				}
			}
		}
		if(time_ID==2)
		{
			if(vehicleSearch.getValue()==null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "provide a vehicle id.");
				isEntered=false;
				return;
			}
			BigDecimal startOdmtrValue=Env.ZERO;
			startOdmtrValue=getStartOdometerValue(vehicle_info_id);
			///Timestamp enterEndDate = (Timestamp)endDateTimeField.getValue();
			//===========by ayesha
			Timestamp enterEndDate = null;
			if(endtimefromAttendence_ID > 0) {
				X_T_VehicleAttendance attendance = new X_T_VehicleAttendance(Env.getCtx(), endtimefromAttendence_ID, null);
				enterEndDate = attendance.getdt_date();
			}
			
			//end
			
			if (enterEndDate == null)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select End date and time.");
				isEntered=false;
				return;
			}
			if(enterEndDate.getTime()<startDate.getTime()){
				FDialog.error(m_WindowNo, form, "FillMandatory", "End date and time should be grater than trip start data and time.");
				isEntered=false;
				return;
			}
			
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="User No Access In This Date. Date <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;
				return ;
			}
			
			ListItem endLocSelection=endLocField.getSelectedItem();
			Object endLocFieldvalue =null;
			KeyNamePair endLocFieldKeyNamePair = null;
			int endLoc_id=0;
			if (endLocSelection != null)
			{
				endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
				endLocFieldvalue= endLocFieldKeyNamePair.getKey();
				endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
		
				if(endLoc_id <= 0)
				{
					FDialog.error(m_WindowNo, "FillMandatory","Select an end location");
					isEntered=false;
					return;
				}
			}
			
			if(startOdmtrValue.compareTo(Env.ZERO) > 0)
			{
				if(endOdometerValueField.getValue().equals(Env.ZERO))
				{
					FDialog.error(m_WindowNo, "FillMandatory","provide end odometer value");
					isEntered=false;
					return;
				}
				if(((BigDecimal)endOdometerValueField.getValue()).compareTo(Env.ZERO) <= 0)
				{
					BigDecimal ed=(BigDecimal)endOdometerValueField.getValue();
					if(ed.signum()<= 0)
					{
						FDialog.info(m_WindowNo, form, "you can not give zero or negative  value for end odometer value field");
						isEntered=false;
						return;
					}
				}
				/**
				 * Rifat Added at 16 sep 2017
				 */
				if(distCoveredField.getValue()==null)
				{
					FDialog.error(m_WindowNo, "Error","distance covered field error");
					isEntered=false;
					return;
				}
				if(distCoveredField.getValue() != null)
				{
					BigDecimal fuel=(BigDecimal)distCoveredField.getValue();
					if(fuel.signum()<= 0)
					{
						BigDecimal ed=(BigDecimal)endOdometerValueField.getValue();
						FDialog.error(m_WindowNo, form, "Distance covered Should be garter than Zero" +
								"<br> Start Odometer Value= " +ed.add(fuel.abs())+
								"<br> So, End Odometer Value Should be Grated then "+ed.add(fuel.abs()));
						isEntered=false;
						return;
					}
				}
			}
			else
			{
				if(distCoveredField.getValue()==null)
				{
					FDialog.error(m_WindowNo, "FillMandatory","provide value for distance covered field");
					isEntered=false;
					return;
				}
				if(distCoveredField.getValue() != null)
				{
					BigDecimal fuel=(BigDecimal)distCoveredField.getValue();
					if(fuel.signum()<= 0)
					{
						FDialog.error(m_WindowNo, form, "you can not give zero or negative  value for distance covered field");
						isEntered=false;
						return;
					}
				}
			}	
				
			
			
			if(fuelPurchasedField.getValue()==null)
			{
				FDialog.error(m_WindowNo, "FillMandatory","provide fuel purchased amount");
				isEntered=false;
				return;
			}
			
			if(fuelPurchasedField.getValue() != null)
			{
				BigDecimal fuelp=(BigDecimal)fuelPurchasedField.getValue();
				if(fuelp.signum()< 0)
				{
					FDialog.info(m_WindowNo, form, "you can not give negative or zero  value for fuel purchased field");
					isEntered=false;
					return;
				}
			}
			
			BigDecimal fualReq=(BigDecimal)fualReqField.getValue();
			if(fualReq.signum()< 1)
			{
				FDialog.info(m_WindowNo, form, "Fuel Required not Found For this Vehicle " +
						"<br> KPLStandard not Found For this Vehicle");
				isEntered=false;
				return;
			}
			//============ Added by Shusmita on 06-05-2015===========
			BigDecimal startFuelInTankValue=Env.ZERO;
			startFuelInTankValue=getStartFuelInTankValue(vehicle_info_id);
			BigDecimal fuelp=(BigDecimal)fuelPurchasedField.getValue();
			BigDecimal endfuel=(BigDecimal)endFuelInTankField.getValue();

			if(startFuelInTankValue.compareTo(Env.ZERO) == 0){
				if(fuelp.compareTo(Env.ZERO) == 0){
					FDialog.info(m_WindowNo, form, "you can not give zero  value for fuel purchased field as the start Capacity is zero.");
					isEntered=false;
					return;
				}	
				else{
					if(fuelp.compareTo(endfuel) < 0)
					{
						FDialog.info(m_WindowNo, form, "Value for Fuel Purchased field must be greater than value of End Capacity field. ");
						isEntered=false;
						return;
					}	
				}
			}
			BigDecimal fualalloc=(BigDecimal)fualallocField.getValue();
			if(fualallocField.getValue()==null)
			{
				FDialog.error(m_WindowNo, "FillMandatory","provide Fuel Allocated amount");
				isEntered=false;
				return;
			}
			if(fualalloc.compareTo(Env.ZERO) != 1){
				FDialog.info(m_WindowNo, form, "you can not give zero/Negetive value for Fuel Allocated field. ");
				isEntered=false;
				return;
			}
			if(fualalloc.compareTo(startFuelInTankValue) > 0)
			{
				BigDecimal minPurchaseValue=fualalloc.subtract(startFuelInTankValue);
				
				if(minPurchaseValue.compareTo(Env.ZERO) > 0 && fuelp.compareTo(minPurchaseValue) < 0)
				{
					FDialog.info(m_WindowNo, form, "Value for Fuel Purchased field must be equal/greater than "+minPurchaseValue+" .");
					isEntered=false;
					return;
				}	
			}
			//============ End
			
			if(((BigDecimal)dmgQtyField.getValue()).compareTo(Env.ZERO) < 0)
			{
				FDialog.error(m_WindowNo, "FillMandatory","you can not give negative  value for damage quantity field");
				isEntered=false;
				return;
			}

			ListItem vehicleInspectionSelection=vehicleInspectionField.getSelectedItem();
			Object vehicleInspectionFieldvalue =null;
			KeyNamePair vehicleInspectionFieldKeyNamePair = null;
			int vehicleInspection_id=0;
			if (vehicleInspectionSelection != null){
				vehicleInspectionFieldKeyNamePair  = (KeyNamePair)vehicleInspectionSelection.getValue();
				vehicleInspectionFieldvalue= vehicleInspectionFieldKeyNamePair.getKey();
				vehicleInspection_id=Integer.valueOf( vehicleInspectionFieldvalue+"").intValue();
				if(vehicleInspection_id <= 0)
				{
					FDialog.error(m_WindowNo, "FillMandatory","Select vehicle inspection");
					isEntered=false;
					return;
				}
				if((vehicleInspection_id == 2) ||(vehicleInspection_id == 3))
				{
					dmgEstimateField.setEnabled(true);
					String dmgvl="";
					dmgvl=(String)dmgEstimateField.getValue();
					if(dmgvl=="")
					{
						FDialog.error(m_WindowNo, "FillMandatory","provide damage value");
						isEntered=false;
						return;
					}
					try {
						BigDecimal aa= new BigDecimal(""+dmgvl);
					} catch (Exception e) {
						FDialog.error(m_WindowNo, "FillMandatory","Damage value should be Number");
						isEntered=false;
						return;
					}
				}
				
			}
			if(vehicleInspection_id <= 0)
			{
				FDialog.error(m_WindowNo, "FillMandatory","Select vehicle inspection");
				isEntered=false;
				return;
			}
			
			endFuelInTankField.setValue(fuelp.add(startFuelInTankValue).subtract(fualalloc));
			if(endFuelInTankField.getValue()==null)
			{
				FDialog.error(m_WindowNo, "FillMandatory","provide end Capacity");
				isEntered=false;
				return;
			}
			
			if(endFuelInTankField.getValue() != null)
			{
				BigDecimal fuel=(BigDecimal)endFuelInTankField.getValue();
				if(fuel.signum()< 0)
				{
					FDialog.info(m_WindowNo, form, "you can not give negative  value for Capacity field");
					isEntered=false;
					return;
				}
			}
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"", "Do You Want To Save ?", new Callback<Boolean>() {
				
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

//		boolean ask=FDialog.ask(m_WindowNo, form," Do you want to save ?");
//		if(ask)
//		{	
//			cmd_save();
//		}
	}
	

	private boolean isSelectionSelected (Object source){
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected
	
	
	private void cmd_save() 
	{
		save_record();
	}	//	cmd_save
	String trxName="VHT"; //18 Nov 09
	private void save_record(){
		X_Vehicle_Trip vTrip =null;
		boolean isCommit=true;
		String info="";
		
		ListItem listitemTimeField = timeField.getSelectedItem();
		Object timeFieldvalue =null;
		KeyNamePair timeFieldKeyNamePair = null;
		if ( listitemTimeField != null)
		{
			timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
			timeFieldvalue= timeFieldKeyNamePair.getKey();
			time_ID=Integer.valueOf( timeFieldvalue+"").intValue();
		}	
		if(time_ID == -1)
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "Please select one Time from the list.");
			isEntered=false;
			return;
		}
		
		int startLoc_id=0;
		int endLoc_id=0;
		if(time_ID==1)
		{

			ListItem startLocSelection=startLocField1.getSelectedItem();
			Object startLocFieldvalue =null;
			KeyNamePair startLocFieldKeyNamePair = null;
			
			if (startLocSelection != null)
			{
				startLocFieldKeyNamePair  = (KeyNamePair)startLocSelection.getValue();
				startLocFieldvalue= startLocFieldKeyNamePair.getKey();
				startLoc_id=Integer.valueOf( startLocFieldvalue+"").intValue();
		
				if(startLoc_id <= 0)
				{
					FDialog.error(m_WindowNo, "FillMandatory","Select start location");
					isEntered=false;
					return;
				}
			}
			ListItem endLocSelection=endLocField1.getSelectedItem();
			Object endLocFieldvalue =null;
			KeyNamePair endLocFieldKeyNamePair = null;
			
			if (endLocSelection != null){
				endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
				endLocFieldvalue= endLocFieldKeyNamePair.getKey();
				endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
		
				if(endLoc_id <= 0){
					FDialog.error(m_WindowNo, "FillMandatory","Select end location");
					isEntered=false;
					return;
				}
			}
		}
		try
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Data Not Save");
				isCommit=false;
				return;
			}
	      	
	    	if(trx.isActive() && isCommit)
			{
	      		vTrip= new X_Vehicle_Trip(Env.getCtx(),0,get_TrxName());
			 	if(time_ID==1)
			 	{
					BigDecimal ACFuel=(BigDecimal)acoilValueField.getValue();
					//Timestamp DateDoc = (Timestamp)dateTimeField.getValue();
					//===========by ayesha
					Timestamp DateDoc = null;
					if(starttimefromAttendence_ID > 0) {
						X_T_VehicleAttendance attendance = new X_T_VehicleAttendance(Env.getCtx(), starttimefromAttendence_ID, null);
						DateDoc = attendance.getdt_date();
					}
					//end
					BigDecimal trip=(BigDecimal)tripField.getValue();
					BigDecimal sfintnk=Env.ZERO;
					sfintnk=(BigDecimal)fuelInTankField.getValue();
					BigDecimal sodmtr=Env.ZERO;
					sodmtr=(BigDecimal)odometerValueField.getValue();
					
					String helername=helpervalTxt.getValue();
					String prodTxtval=prodTxt.getValue();
						
					String startDesc="";
					startDesc=(String)des.getValue();
					sTrip=getProcessForStartTrip(vehicle_info_id,get_TrxName());
					if(!sTrip)
					{
						vTrip.setAD_Org_ID(AD_Org_ID);
						vTrip.setC_BPartner_ID(empID);
						vTrip.setC_BPartnerHelper_ID(helperID);
						vTrip.setVehicle_Info_ID(vehicle_info_id);
						vTrip.setDate1(DateDoc);
						vTrip.settrip(trip);
						vTrip.setprocess(false);
						vTrip.setsodmtr(sodmtr);
						vTrip.setsfintnk(sfintnk);
						//ayesha @11sepp2024@
						//vTrip.setFrom_location(startLoc_id);
						//vTrip.setTo_Location(endLoc_id);
						if(isKm.equals("Y")) { //org 
							vTrip.setFrom_location(startLoc_id);
							vTrip.setTo_Location(endLoc_id);
						}else {
							vTrip.setT_Allowance_Location_ID(endLoc_id);
							if(endLoc_id > 0) {
								X_T_Allowance_Location tAllow = new X_T_Allowance_Location(Env.getCtx(), endLoc_id, get_TrxName());
								vTrip.setFrom_location(tAllow.getAD_Org_ID());
								vTrip.setTo_Location(tAllow.getAD_OrgTo_ID());
							}	
						}
						//end
						vTrip.setsdesc(startDesc);
						vTrip.setACFuel(ACFuel);
						vTrip.setDocStatus("DR");
						vTrip.setProductName(prodTxtval);
						vTrip.setQty((BigDecimal)prodQtyField.getValue());
						
						//vTrip.setHelperName(helername);
						
						if(!vTrip.save())
						{
							isCommit=false;
							info="Could not save in the custom table.";
						}
						else
						{
							 documentID = vTrip.getVehicle_Trip_ID();	
							 info =info+"Trip Start Save successfully.<br> Trip Document NO: "+ vTrip.getValue();
						}
					}
					else
					{
						isCommit=false;
						info =info+"Already there is one start trip entry for this vehicle.One end trip entry has to be given first.";
						//FDialog.error(m_WindowNo, form, "Error", "Already there is one start trip entry for this vehicle.One end trip entry has to be given first." );
						vehicle_tripID=0;
						startTripDisable();
					}
			 	}
				
				if(time_ID==2)
				{
					String  temp="";
					String  mobil="";
					BigDecimal eodmtr=Env.ZERO;
				//	Timestamp enterEndDate = (Timestamp)endDateTimeField.getValue();
					//===========by ayesha
					Timestamp enterEndDate = null;
					if(endtimefromAttendence_ID > 0) {
						X_T_VehicleAttendance attendance = new X_T_VehicleAttendance(Env.getCtx(), endtimefromAttendence_ID, null);
						enterEndDate = attendance.getdt_date();
					}
					
					//end
					eodmtr=(BigDecimal)endOdometerValueField.getValue();
					BigDecimal efuintnk=Env.ZERO;
					efuintnk=(BigDecimal)endFuelInTankField.getValue();
					BigDecimal dmgQty=Env.ZERO;
					dmgQty=(BigDecimal)dmgQtyField.getValue();
					BigDecimal fuelPurchased=Env.ZERO;
					fuelPurchased=(BigDecimal)fuelPurchasedField.getValue();
					String dmgval="";
					dmgval=(String)dmgEstimateField.getValue();
					ListItem vehicleInspectionSelection=vehicleInspectionField.getSelectedItem();
					KeyNamePair vehicleInspectionFieldKeyNamePair = null;
					if (vehicleInspectionSelection != null)
					{
						vehicleInspectionFieldKeyNamePair  = (KeyNamePair)vehicleInspectionSelection.getValue();						
				
					}
					String vehicleIns=(String)vehicleInspectionFieldKeyNamePair.getName();
					
					BigDecimal distCovered=Env.ZERO;
					BigDecimal startOdmtrValue=Env.ZERO;
					startOdmtrValue=getStartOdometerValue(vehicle_info_id);
					
					if(startOdmtrValue.compareTo(Env.ZERO) > 0)
					{
						distCovered=eodmtr.subtract(startOdmtrValue);
						distCoveredField.setValue(distCovered);
					}
					else
					{
						distCovered=(BigDecimal)distCoveredField.getValue();
					}				
					ListItem endLocSelection=endLocField.getSelectedItem();
					Object endLocFieldvalue =null;
					KeyNamePair endLocFieldKeyNamePair = null;
					endLoc_id=0;
					if (endLocSelection != null)
					{
						endLocFieldKeyNamePair  = (KeyNamePair)endLocSelection.getValue();
						endLocFieldvalue= endLocFieldKeyNamePair.getKey();
						endLoc_id=Integer.valueOf( endLocFieldvalue+"").intValue();
				
						if(endLoc_id <= 0)
						{
							FDialog.error(m_WindowNo, "FillMandatory","Select an end location");
							isEntered=false;
							return;
						}
					}
					String endDesc="";
					endDesc=(String)enddes.getValue();
					if(ctemp.isChecked())
					{
						temp="Y";
					}
					else
					{
						temp="N";
					}
					
					if(cMobil.isChecked())
					{
						mobil="Y";
					}
					else
					{
						mobil="N";
					}
					BigDecimal FuelRequired=(BigDecimal)fualReqField.getValue();
					BigDecimal fualalloc=(BigDecimal)fualallocField.getValue();
					eTrip=getVehicleTripID(vehicle_info_id,get_TrxName());
					BigDecimal discovGprs=(BigDecimal)distCoveredgprsField.getValue();
					
					/*
					 * 11sep2024 ayesha
					 */
					int to_org_ID = 0;
					if(endLoc_id > 0) {
						X_T_Allowance_Location tAllow = new X_T_Allowance_Location(Env.getCtx(), endLoc_id, get_TrxName());
						to_org_ID = tAllow.getAD_OrgTo_ID();
					}
					
					if(eTrip)
					{
						vTrip= new X_Vehicle_Trip(Env.getCtx(),vehicle_tripID,get_TrxName());
						String sql="update vehicle_trip set dmgqty=" + dmgQty +
								", dmgvalue='"+  dmgval +"'"+
								", efintnk=" + efuintnk +
								", eodmtr=" + eodmtr +
								", fprchsd=" + fuelPurchased+
								", process='Y'"+
								", tmpok= '"+temp+"'"+
								", edesc= '" + endDesc +"'"+
								", vehinsp= '" + vehicleIns +"'"+
								", distancecovered='"+distCovered+"'"+
								", DistanceCoveredGPRS='"+discovGprs+"'"+
								", datefinish='"+enterEndDate+"'"+
								", mobilOk='"+mobil+"'" +
								", fuel_allocated="+fualalloc+
								", Fuel_Required="+FuelRequired
								//", to_location="+endLoc_id+
								;
						
						if(isKm.equals("Y")) {
							sql = sql+
									", to_location="+endLoc_id ;
						}else {
							sql = sql+
									", T_Allowance_Location_ID="+endLoc_id+
									", to_location="+to_org_ID ;
						}	
						sql =sql+
								" ,DocStatus='CO' where vehicle_trip_id=" + vehicle_tripID ;
					
						int no = DB.executeUpdate(sql, get_TrxName());	
						if(no == -1){
							isCommit=false;
							info="Record can not be saved.<br> Document NO: "+ vTrip.getValue();
							//FDialog.info(m_WindowNo, form, "Save", "Record can not be saved.");
						}
						else{
							info="Trip End saved successfully.<br> Document NO: "+ vTrip.getValue();
							//FDialog.info(m_WindowNo, form, "Save", "Record saved successfully.<br> Document NO: "+ vehicle_tripID);
							//clearText();
							//endTripDisable();
						}
					}else{
						isCommit=false;
						info="Record saved successfully.<br> Document NO: "+ vTrip.getValue();
						//FDialog.info(m_WindowNo, form, "Save", "There is no start trip entry for this vehicle.");
						vehicle_tripID=0;
					}
				}
				if (isCommit == true)
				{
					trx.commit();					
					FDialog.info(m_WindowNo, form, "info", info);
					clearText();
					if(time_ID==1)
						startTripDisable();
					if(time_ID==2)
						endTripDisable();
					isSave = true;
				}
				else
				{
					try{
						trx.rollback();
						info = info+ " Transaction Rolled Back.";
						FDialog.error(m_WindowNo, form, "Message", info);
					}
					catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
				}
			}
	    }
		catch(Exception e){
			try{
				trx.rollback();
				info = e+info+ " Transaction Rolled Back.";
				FDialog.error(m_WindowNo, form, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			isSave  = false;
		}finally{
			if(trx !=null){
				trx.close();
			}
			trx = null; 
		}
	}

	
	Timestamp startDate =null;
	
	private boolean getVehicleTripID(int vehicleInfo_ID,String trxName){
		Boolean ok=false;
		startDate=null;
		vehicle_tripID=0;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		String sql = ""
			+"SELECT Vehicle_Trip_ID,date1 FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND process='N'";
		System.out.println("getVehicleTripID :::::  "+sql);
		log.fine("InvSQL=" + sql.toString());
		try
		{
			pstmt = DB.prepareStatement(sql.toString(),get_TrxName()); //=========== null
			rs = pstmt.executeQuery();
			while (rs.next()){
				vehicle_tripID=rs.getInt(1);
				startDate =rs.getTimestamp(2);
				System.out.println("vehicle_tripID="+vehicle_tripID);
				
				if(vehicle_tripID > 0){
					ok=true;
				}
			}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return ok;
	}
	
	private boolean getProcessForStartTrip(int vehicleInfo_ID,String trxName){
		Boolean ok=false;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+"SELECT Vehicle_Trip_ID FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND (process='N' or process='')";
		System.out.println("getVehicleTripID :::::  "+sql);
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName()); //============null
				rs = pstmt.executeQuery();
				while (rs.next()){
					vehicle_tripID=rs.getInt(1);
					System.out.println("vehicle_tripID="+vehicle_tripID);
				}
				if(vehicle_tripID > 0){
					ok=true;
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return ok;
	}
	private BigDecimal getvehicleCapacity(int vehicleInfo_ID){
		BigDecimal cap=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		String sql = ""
			+"select tankcapacity from vehicle_Info where vehicle_Info_ID="+vehicleInfo_ID;
		System.out.println("getVehicleTripID :::::  "+sql);
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					cap=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return cap;
	}
	
	private BigDecimal getodometerValue(int vehicleInfo_ID){
		BigDecimal sodmtr=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		String sql = " select eodmtr from vehicle_trip where vehicle_info_ID="+vehicleInfo_ID
				+ "  and DocStatus='CO' order by vehicle_trip_ID desc ";
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				if (rs.next()){
					sodmtr=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sodmtr;
	}
	
	private int getAD_Column_ID(){
		int AD_Column_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+" Select c.ad_column_id from ad_table t" +
			" join ad_column c on(t.ad_table_id = c.ad_table_id)" +
			" where t.tablename = 'Vehicle_Trip' and c.columnname = 'Vehicle_Info_ID' ";
		log.fine("InvSQL=" + sql.toString());
			try
			{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Column_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return AD_Column_ID;
	}
	int Vehicle_Trip_ID=0;
	private BigDecimal getStartOdometerValue(int vehicleInfo_ID){
		BigDecimal sodmtr=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+"SELECT sodmtr,Vehicle_Trip_ID FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND (process='N' or process='')";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					sodmtr=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sodmtr;
	}
	
	private int getendtripOrg(){
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		int to_location=0;
		String sql = ""
			+" select to_location from vehicle_trip where  vehicle_trip_ID="+vehicle_tripID;
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					to_location=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return to_location;
	}
	
	private BigDecimal getfuelbal( ){
		BigDecimal fuelbal=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		X_Vehicle_Trip vTrip= new X_Vehicle_Trip(Env.getCtx(),vehicle_tripID,null);
		Date vDate=new Date (vTrip.getDate1().getTime()); 
		String sql = " select round(coalesce(fuelsave,0)- (coalesce(fueladjust,0)-sum (coalesce(fa.adjustedfuelquantity,0))),3) as fuelbalance "+
				" from ( select sum(fuelsave) as fuelsave,sum(fueladjust) as fueladjust, c_bpartner_id "+
				" from(select ABS(coalesce(case when (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk)))<0 "+
				" then   (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk))) end,0)) as fueladjust "+
				" ,coalesce(case when (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk)))>=0 "+
				" then   (((case when (coalesce(kpt.kplstandard,0))='0' then 0 "+
				" else((v.distancecovered)/(coalesce(kpt.kplstandard,0))) end)-((v.sfintnk+v.fprchsd)-v.efintnk))) "+
				" end,0) as fuelsave ,v.c_bpartner_id from vehicle_trip v join vehicle_info vi on (vi.vehicle_info_id=v.vehicle_info_id) "+
				" left join vehicle_kpltransaction kpt on (kpt.vehicle_info_id=vi.vehicle_info_id and   trunc(v.date1) between kpt.startdate and kpt.enddate) "+
				" where (v.c_bpartner_id= "+vTrip.getC_BPartner_ID()
				+ " ) and v.docstatus = 'CO')a group by a.c_bpartner_id )b "+
				" left join t_fueladjustment  fa on (fa.c_bpartner_id=b.c_bpartner_id) group by fuelsave,fueladjust ";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					fuelbal=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return fuelbal;
	}
	
	private BigDecimal getKPLStandard(int vehicleInfo_ID){
		BigDecimal KPLStandard=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		
		X_Vehicle_Trip vTrip= new X_Vehicle_Trip(Env.getCtx(),vehicle_tripID,null);
		Date vDate=new Date (vTrip.getDate1().getTime()); 
		String sql = ""
			+" select KPLStandard from  vehicle_kpltransaction kpt "
			+" where kpt.vehicle_info_id="+vehicleInfo_ID
			+" and ' "+vDate
			//+"   --trunc('2017-09-20') 
			+"' between kpt.startdate and kpt.enddate ";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					KPLStandard=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return KPLStandard;
	}
	//getKPLStandard(vehicle_info_id);
	
	//============== Added by Shusmita on 06-05-2015 ========================
	
	private BigDecimal getStartFuelInTankValue(int vehicleInfo_ID){
		BigDecimal sfintnk=Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		String sql = ""
			+"SELECT sfintnk FROM  Vehicle_Trip  " +
					"WHERE  Vehicle_Info_ID="+vehicleInfo_ID
					+" AND (process='N' or process='')";
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					sfintnk=rs.getBigDecimal(1);			      
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return sfintnk;
	}
	
	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK(){
		boolean OK = true;
		confirmPanel.setEnabled("Ok", OK);
	}


	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */

	public void lockUI ()
	{
		//##################### Start: T20 ##################
		/// original code blocked
		//Clients.showBusy("Processing...", true);
		Clients.showBusy("Processing...");
		//##################### End: T20 ####################
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		//##################### Start: T20 ##################
		/// original code blocked
		//Clients.showBusy(null, false);
		Clients.showBusy(null);
		//##################### End: T20 ####################

	}   //  unlockUI

	
	/*
	 * @date 
	 */
	public int getStatusID(){
		return statusID;
	}
	
	/*
	 * @date
	 */
	public void setStatusID(int status_id){
		statusID=status_id;
	}
	

	/*
	 * @date
	 */
	public int getOrgID(){
		return orgID;
	}
	
	/*
	 * @date
	 */
	public void setOrgID(int org_id){
		orgID=org_id;
	}

	/**
	 * 
	 * Session Close Function
	 * 
	 */
	private String			m_trxName = null;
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
	
	public void sessionClose(){
		try{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		catch (Exception e3){
			System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
		}
		
		if(isSave){	
			if(info !=null && !info.equals("")){
				info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
				boolean ask1=FDialog1.print(m_WindowNo, form,"" ,info);
				if(ask1){	
				}	
			}
		}else{
			FDialog.info(m_WindowNo, form, info);
		}
	}
	
	//==============by ayesha
	
	private KeyNamePair[] getAttendance() {
		
		Timestamp DateTrx = (Timestamp)TripDateField.getValue();
		
		if(DateTrx != null) {
		
		String sql =  "  select distinct tv.t_vehicleattendance_id , dt_date  || '_'|| ao.name, dt_date   \n"
					 + " from t_vehicleattendance tv\n"
					 + " join vehicle_info vi on(vi.referenceno = tv.work_no)\n"
					 + " join t_attendancealllocationnode ta2 on ( ta2.nodeno = tv.node_no )\n"
					 + " join ad_org ao on (ao.ad_org_id = ta2.ad_org_id)\n"
					 + "where tv.isactive ='Y' and to_char(dt_date,'YYYY-MM-DD') = to_char('"+DateTrx+"'::date ,'YYYY-MM-DD') \n"
					 + "and vi.vehicle_info_id = "+vehicle_info_id
					 + " order by dt_date ";				
					
					/* 
					 "select tv.t_vehicleattendance_id , dt_date "
					+ " || '_'|| (select name from ad_org where ad_org_ID = (select ta.ad_org_id from t_attendancealllocationnode ta where ta.nodeno = tv.node_no))   \n"
					+ "from t_vehicleattendance tv\n"
					+ "join vehicle_info vi on(vi.referenceno = tv.work_no)\n"
					+ "where tv.isactive ='Y' and to_char(dt_date,'YYYY-MM-DD') = to_char('"+DateTrx+"'::date ,'YYYY-MM-DD') \n"
					+ "and vi.vehicle_info_id = "+vehicle_info_id
					 +" order by dt_date";
					 */				

		return DB.getKeyNamePairs(sql, true);	
		}else {
			 ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
			 list.add (new KeyNamePair(-1, ""));
			 KeyNamePair[] retValue = new KeyNamePair[list.size()];
		     list.toArray(retValue);
		     
		     return retValue;
		}
	}	
	//end
	
	/*
	 * @11sept2024@
	 */
	private KeyNamePair[] getStartLocation(){
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = "";
		if(isKm.equals("Y")) {	
			sql = ""
					+" select org.ad_org_ID , org.name locName from ad_org org where org.isactive ='Y' "
					+" order by locName ";	
			
		}else {
		
			sql = ""
					+" select distinct 1 sl, startlocation locName"
					+ "  from T_Allowance_Location"
					+ "  where isActive='Y' AND AD_Client_ID=" +AD_Client_ID
					+" order by sl,locName ";
		}
		//System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}	
	private KeyNamePair[] getEndLocation(){
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "";
		if(isKm.equals("Y")) {
			sql = sql+" select AD_org_ID , org.name locName from ad_org org where org.isactive ='Y' "
					+" order by locName ";	
		}else {
			sql = sql+" select loc.T_Allowance_Location_ID,code ||'_'||loc.endlocation ||'('||(select ao.name from ad_org ao where ao.ad_org_ID = loc.ad_orgto_ID )||')' locName  "
			+ "  from T_Allowance_Location loc "
			+ "  where loc.isActive='Y' AND loc.AD_Client_ID=" +AD_Client_ID
			+" and loc.startlocation ilike '%"+startlocation+"%' "
			+ " "
			+" order by locName ";	
			
		}
		//System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}	
	
	private int getendtripLoc(){
		PreparedStatement pstmt = null;
		ResultSet rs =null;
		int to_location=0;
		String sql = ""
			+" select t_allowance_location_id from vehicle_trip where  vehicle_trip_ID="+vehicle_tripID;
		log.fine("InvSQL=" + sql.toString());
			try{
				pstmt = DB.prepareStatement(sql.toString(), null);
				rs = pstmt.executeQuery();
				while (rs.next()){
					to_location=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
			rs =null;
		}
		catch (SQLException e){
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally{
			try{
				if(rs != null)
					rs.close();
				if(pstmt != null)
					pstmt.close();
			}
			catch (SQLException e) {
				log.log(Level.SEVERE, sql, e);
			}
		}
		return to_location;
	}
	//end
}
