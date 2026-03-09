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
 * 	WGatePass
 *  This class represents the Bio-Security Gate Pass Form 
 *
 * 
 * 
 * @author	Masud @Sysnova.com
 * @date	May 02 , 2011
 * @author	Rifat @Sysnova.com
 * @date	Mar 13 , 2013
*/

package org.sysnova.webui.apps.form;

import java.io.File;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog1;
import org.adempiere.webui.window.SimplePDFViewer;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MRole;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.X_HR_GatePass;
//import org.zkoss.zhtml.Messagebox;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.zkoss.zul.Space;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.GatePass;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.SimplePDFViewer;

/*
 * 
 * This Form is to Print Gate Pass
 * @author Masud @sysnova
 * @version v 1.0   2011/05/02 09:00 AM  Masud
 * @version v 1.1   2011/06/26 01:00 PM  Masud 
 */
public class WGatePass extends GatePass implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	


	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WGatePass.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	//private WEditor orgField;
	private Label getPassLabel = new Label();
	private Label employeeLabel = new Label();
	private Label employeeJob = new Label();
	private Label desLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Trx trx = null;
		
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int documentID = 0;

	private String info="";
	
	private Textbox getPassField = new Textbox();
	private Listbox employeeJobField = new Listbox();
	private Listbox employeeField = new Listbox();
	private Textbox des = new Textbox();
	//private Listbox orgField = new Listbox();
	private WEditor orgField;
		
	Panel parameterPanel = new Panel();
		
	private Label outTime = new Label();
	private Label expecInTime = new Label();
	private Label actualInTime = new Label();
	private Label isInTime = new Label();
		
	private WDatetimeEditor outTimeField = new WDatetimeEditor();
	private WSearchEditor bpartnerSearch = null;
	private WDatetimeEditor expecInTimeField = new WDatetimeEditor();
	private WDatetimeEditor actualInTimeField = new WDatetimeEditor();
	X_HR_GatePass gpup = null;
	
	Checkbox cb = new Checkbox();
	
	int statusID=0; 
	boolean isSave=false;
	String versionNo="v 1.1 2011/06/26";
	int AD_Client_ID=0;
	int orgID=0; 
	int empID = 0;
	boolean isEntered=false; 
	 private String description;
	 private HashMap summaryMap=new HashMap(); 
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	Object orgFieldvalue = null;
	String empName="";
	private WSearchEditor fBPartner;
	private Label lBPartner = new Label();

	/////////////////////////////////////////////////////////////
	
	public WGatePass()
	{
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
					//createMainPanel();
					 form.appendChild(grpSelectionPanel);
					 form.appendChild(grpSelectProd);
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
	 * 	Dispose
	 */
	public void dispose()
	{
		cb.setChecked(false);
		actualInTime.setVisible(false);
		actualInTimeField.setVisible(false);
		employeeField.setEnabled(true);
		getPassField.setReadonly(true);
		getPassField.setText("AUTO-GENERATED"); 
		//employeeJobField.setText(""); 
		
		outTimeField.setReadWrite(true);
		expecInTimeField.setReadWrite(true);
		des.setEnabled(true);des.setText("");
		outTimeField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		expecInTimeField.setValue(null);
		employeeJobField.removeAllItems();
		
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		orgField.setValue(AD_Org_ID);
		KeyNamePair[] employeeKeyNamePair = getEmployee(""+AD_Org_ID);
		employeeField.removeAllItems();
		for (int i = 0; i < employeeKeyNamePair.length; i++)
		{
			employeeField.appendItem(employeeKeyNamePair[i].getName(), employeeKeyNamePair[i]);
		}
		
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		
		if (m_selectionList != null)
			m_selectionList.clear();		

		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
		
		
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
	
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
	//  Date set to Login Date
		outTimeField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		//rifat Added 
		int AD_Column_ID = 1001321; //AD_Column_ID=1001321;
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		
		int status_id=0;		 
		 if(AD_Org_ID!=0)
		 {
			 status_id = 1;
		 }
		 else
			{
			 	String sms="Login with * org?"; 
			 	FDialog.warn(m_WindowNo,sms, "Error");
			 
			 	return ;
			}		 
		 
		 setStatusID(status_id);  
		 
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{	
		
		orgLabel.setValue("Organization"); //
		orgLabel.setTooltiptext(versionNo); // 
		getPassLabel.setValue("Gate Pass No.");
		employeeLabel.setValue("Employee");
		isInTime.setValue("In Time");
		outTime.setText("Out Time");
		expecInTime.setText("Expected Return Time");
		actualInTime.setText("Actual Return Time");
		desLabel.setText("Description");
		getPassField.setWidth("150px");
		getPassField.setText("AUTO-GENERATED");
		getPassField.setReadonly(true);
		getPassField.addEventListener(Events.ON_CHANGE, this);
		
		employeeJob.setValue("Designation");
		employeeJobField.setDisabled(true); 
		//employeeJobField.setText("");
		employeeField.addEventListener(Events.ON_SELECT, this);
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		actualInTime.setVisible(false);
		actualInTimeField.setVisible(false);
		
		cb.addActionListener(this);	
		
		//outTime.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		Caption caption = new Caption("Gate Pass"); 

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = GridFactory.newGridLayout();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();		
		row1 = rows.newRow();
		
		row1.appendChild(orgLabel);
		row1.appendChild(orgField.getComponent());
		row1.appendChild(isInTime);
		row1.appendChild(cb);
		
		row1 = rows.newRow();
		row1.appendChild(getPassLabel);
		row1.appendChild(getPassField);		
				
		
		
		row1 = rows.newRow();
		/*
		KeyNamePair[] employeeKeyNamePair = getEmployee(""+AD_Org_ID);
		employeeField.setRows(1);
		employeeField.setMold("select");
		
		for (int i = 0; i < employeeKeyNamePair.length; i++)
		{
			employeeField.appendItem(employeeKeyNamePair[i].getName(), employeeKeyNamePair[i]);
		}
		*/
		KeyNamePair[] JobKeyNamePair = getHRJobs(""+empID); //17 June 09
		employeeJobField.setRows(1);
		employeeJobField.setMold("select");
		
		for (int i = 0; i < JobKeyNamePair.length; i++)
		{
			employeeJobField.appendItem(JobKeyNamePair[i].getName(), JobKeyNamePair[i]);
		}		
		
		row1.appendChild(employeeLabel);
		//row1.appendChild(employeeField);
		row1.appendChild(bpartnerSearch.getComponent());
		row1.appendChild(employeeJob);
		row1.appendChild(employeeJobField);

		
		row1 = rows.newRow();
		row1.appendChild(outTime);
		row1.appendChild(outTimeField.getComponent());
		row1.appendChild(expecInTime);
		row1.appendChild(expecInTimeField.getComponent());
		
		row1 = rows.newRow();		
		des.setWidth("80%");
		des.setHeight("20px");
		row1.appendChild(desLabel);
		row1.appendChild(des);
		row1.appendChild(actualInTime);
		row1.appendChild(actualInTimeField.getComponent()); 
			
	    grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	
	/**
	 * 	Get Array of getHRJObs
	 *	@return HR Jobs
	 */
	private KeyNamePair[] getHRJobs(String C_BPartner_ID)   
	{
		String sql = ""
					+"SELECT HR_JOB.HR_JOB_ID,HR_JOB.Value  FROM  HR_JOB  " +
					" JOIN HR_Employee ON (HR_JOB.HR_JOB_ID = HR_Employee.HR_JOB_ID)"+
					" WHERE HR_Employee.C_BPartner_ID="+C_BPartner_ID ;
					
		return DB.getKeyNamePairs(sql, true);  
	}	//	getWareHouses
	
	/*
	 * @date 
	 */
	
	private KeyNamePair[] getEmployee(String orgId)
	{
		String sql = ""
			+"SELECT C_BPartner_ID,Name||' '||'['||Value||']' as Name  FROM  C_BPartner  " +
					"WHERE  AD_Org_ID="+orgId
					+" AND isEmployee='Y'"
					+" AND isActive='Y'"
					+" AND AD_Client_ID=1000000"
					+" ORDER BY Value";	//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_BPartner", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	private KeyNamePair[] getEmployeeParticular(int empId)
	{
		String sql = ""
			+"SELECT C_BPartner_ID,Name||' '||'['||Value||']' as Name  FROM  C_BPartner  " +
					"WHERE  C_BPartner_ID="+empId ;	//17 June 09
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_BPartner", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	
	
	private KeyNamePair[] getOrganization(String orgId)
	{
		String sql = ""
			+"SELECT AD_Org_ID,Name FROM  AD_Org  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "AD_Org", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	public void valueChange (ValueChangeEvent e)
	{
		String orderno="";
		Integer order =null;
		String name = e.getPropertyName();//"Date
		Object value = e.getNewValue();
		if((value != null)){
			
			if (name.equals("C_BPartner_ID"))
			{
				bpartnerSearch.setValue(value);
				if(value !=null)
				{
					empID = ((Integer)value).intValue();//
					bpvalidation(empID);
				}
			}
		}
	
	}	

	private void bpvalidation(int empID){
				
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		sql = new StringBuffer("");
	/*	sql.append(
				"SELECT C_BPartner_ID  FROM  C_BPartner  " +
							"WHERE  AD_Org_ID="+AD_Org_ID
							+" AND isEmployee='Y' AND C_BPartner.C_BP_Group_ID = 1000028"
							+" AND isActive='Y' And C_BPartner_ID="+empID
							+" AND AD_Client_ID=1000000"
							+" ORDER BY Value" );*/
		//================Changed by Ayesha as Shohorab vai suggest @22/07/2020, bczs it takes org from bpartner table
		sql.append(
				"SELECT C_BPartner_ID  FROM  HR_Employee  " +
							"WHERE  AD_Org_ID="+AD_Org_ID
							+" AND isActive='Y' And C_BPartner_ID="+empID
							+" AND AD_Client_ID=1000000"
							+" ORDER BY Value" );
		
		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					conf=true;
				}
				
			rs.close();
			pstmt.close();
			}
			catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql.toString(), ex);
			}				
			
			if(conf==true){
				

				 KeyNamePair[] JobKeyNamePair = getHRJobs(""+empID);
				 employeeJobField.removeAllItems();
					for (int i = 0; i < JobKeyNamePair.length; i++)
					{
						employeeJobField.appendItem(JobKeyNamePair[i].getName(), JobKeyNamePair[i]);
					} 	
					if(employeeJobField.getItems()!=null)
					   employeeJobField.setSelectedIndex(1); 
					outTimeField.setReadWrite(true);
					expecInTimeField.setReadWrite(true);
					des.setEnabled(true);
					confirmPanel.setEnabled("Ok", true);
			 
			}else{
				
				FDialog.error(m_WindowNo, form, "Employee does not valid.");
				bpartnerSearch.setValue("");
				empID=0;
				outTimeField.setReadWrite(false);
				expecInTimeField.setReadWrite(false);
				des.setEnabled(false);
				confirmPanel.setEnabled("Ok", false);
			}
	
	}
	
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if((source == orgField))
		{
			//execute();
		
		}
		else if (source == getPassField)
		{
		  int gateID = 0;
		  int docorg = 0;
          String value = getPassField.getValue().trim();
          System.out.println("GET PASS:"+value);	
    	  String sql="SELECT HR_GatePass_ID,AD_Org_ID FROM HR_GatePass "
    			+" WHERE Value=?";	
    	  try
  		    {
  			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
  			pstmt.setString(1, value);
  			ResultSet rs = pstmt.executeQuery();
  			if(rs.next())
  			  {
  			   gateID  =rs.getInt(1);
  			   docorg  =rs.getInt(2);
  			   AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
  			   if(docorg == AD_Org_ID)
  			     retrieveGateInfo(gateID);
  			   else
  			   {
  				/* Messagebox.show("", "GatePass",
		                    Messagebox.OK, Messagebox.ERROR);*/
  				 
  				String sms="Not allowed!"; 
				FDialog.warn(m_WindowNo,sms, "Error");
  				 
  				 dispose();
				 return;  
  			   }
  			   // Load Gate Pass
  			  }
  			
  			else
  			{
  				/* Messagebox.show("Enter Correct Gate Pass.", "Error",
  		                    Messagebox.OK, Messagebox.ERROR);*/
  				 
  				String sms="Enter Correct Gate Pass."; 
				FDialog.warn(m_WindowNo,sms, "Error");
  				 
  				 dispose();
  				 return;
  				 
  			}
  		    rs.close();
  		    pstmt.close();
  	      }catch (Exception ex)
  	        {
  		    log.log(Level.SEVERE, sql.toString(), ex);
  	        }
          
		}
		/*
		else if (source == employeeField)
		{
			ListItem employeeSelection = employeeField.getSelectedItem();
			if(employeeSelection != null)
			{	
			 KeyNamePair empKeyNamePair = (KeyNamePair)employeeSelection.getValue();
			 empID = empKeyNamePair.getKey();
			 if(empID>0)
			 {
				 KeyNamePair[] JobKeyNamePair = getHRJobs(""+empID); //17 June 09
				 employeeJobField.removeAllItems();
					for (int i = 0; i < JobKeyNamePair.length; i++)
					{
						employeeJobField.appendItem(JobKeyNamePair[i].getName(), JobKeyNamePair[i]);
					} 	
					if(employeeJobField.getItems()!=null)
					   employeeJobField.setSelectedIndex(1); 	
			 }
			}
		}
		*/
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			if(isSelectionSelected(source))
			{
				actualInTime.setVisible(true);
				actualInTimeField.setVisible(true);
				employeeField.setEnabled(false);
				getPassField.setReadonly(false);
				getPassField.setText("");
				outTimeField.setReadWrite(false);
				outTimeField.setValue("");
				expecInTimeField.setReadWrite(false);
				des.setEnabled(false);
			}
			else
				dispose();
				
				
			
			
		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
			/*
			 *  New Record	
			 */
			if(!cb.isChecked())
			{	
				try 
				{				
					
					Integer order =null;
					//ListItem employeeSelection = employeeField.getSelectedItem();
					//if(employeeSelection != null)
					{	
					//KeyNamePair empKeyNamePair = (KeyNamePair)employeeSelection.getValue();
					//empID = empKeyNamePair.getKey();
					//empName = empKeyNamePair.getName();
					//String[] temp;
					if(empID != -1)
					{
						Timestamp DatePromised = (Timestamp)expecInTimeField.getValue();
						if(DatePromised == null)
						{
						
						 String sms="Expected Return Time?"; 
							FDialog.warn(m_WindowNo,sms, "Warning");
						 
					     return;               
						}
						//Checking for expected return date and time should be greater than OutDate and time. 03-07-13 by shyamal
						Timestamp DateDoc = (Timestamp) outTimeField.getValue();
						if(DateDoc.compareTo(DatePromised)==1)
						{
							
							String sms="Expected Return Time should be Greater than Outdate and Time."; 
							FDialog.warn(m_WindowNo,sms, "Error");
							return;               
						}
						cmd_save(empID,0);	
						sessionClose();						
					}
						else
						{
							String sms="Select An Employee."; 
							FDialog.warn(m_WindowNo,sms, "FillMandatory");
												   
							return;
						}
					}				
				
				} catch (Exception e1) 
				{
					e1.printStackTrace();
				}
			}

			/*
			 *  Retrieve Gate Pass	
			 */
			else
			{
				if(getPassField.getValue().length()==0)
				{
				   
				    
				    String sms="Enter Gate Pass No."; 
					FDialog.warn(m_WindowNo,sms, "Warning");
				    return;
				}
				else
				{
					ListItem employeeSelection = employeeField.getSelectedItem();
					if(employeeSelection != null)
					{	
					KeyNamePair empKeyNamePair = (KeyNamePair)employeeSelection.getValue();
					empID = empKeyNamePair.getKey();
					empName = empKeyNamePair.getName();
					}
					if(empID == -1)
					{
						/* Messagebox.show("Select An Employee.", "FillMandatory",
				                    Messagebox.OK, Messagebox.EXCLAMATION);*/
						 
						 String sms="Select An Employee."; 
							FDialog.warn(m_WindowNo,sms, "FillMandatory");
						 return;
					}
					else{
						Timestamp DateReceived = (Timestamp)actualInTimeField.getValue();
						if(DateReceived == null)
						{
						 
						 String sms="Enter Actual Return Time"; 
							FDialog.warn(m_WindowNo,sms, "FillMandatory");
							
					     return;               
						}	
						Timestamp DateDoc = (Timestamp) outTimeField.getValue();
					//Checking for return date and time should be greater than OutDate and time. 02-07-13 by shyamal							
						if(DateDoc.compareTo(DateReceived)==1){

							 
							 
							 String sms="Actual Return Time should be Greater than Outdate and Time."; 
								FDialog.warn(m_WindowNo,sms, "Error");
						     return;               
							
						}
						if(gpup!=null)
						  {
							cmd_save(0,gpup.getHR_GatePass_ID()); 
							sessionClose();  
						  }
						  
					}    
					
				}			
				
			}
			
			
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

	private String getJob(int empID) {
		// TODO Auto-generated method stub
		String sql = "SELECT j.Name FROM HR_Employee e "+
		             "JOIN HR_JOB j on (e.hr_job_id = j.hr_job_id) "+
		             "WHERE e.c_bpartner_id=?";  
		String designation = "";
		try
		    {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, empID);
			ResultSet rs = pstmt.executeQuery();
			if(rs.next())
			  {
				designation = rs.getString("Name");
			  }
		    rs.close();
		    pstmt.close();
	      }catch (Exception ex)
	        {
		    log.log(Level.SEVERE, sql.toString(), ex);
	        }
		
		return designation;
	}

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
	
	/*
	 *  Update Record
	 */
	
	private void retrieveGateInfo(int id)
	{
	  System.out.println("GET PASS ID:"+id);
	  String description = "";
	  
	  
	 
	  try
		{
			gpup = new X_HR_GatePass(Env.getCtx(),id,null);
			AD_Org_ID = gpup.getAD_Org_ID();
			empID =  gpup.getC_BPartner_ID();
			description = gpup.getDescription(); 
			Timestamp DateDoc = gpup.getDateDoc();
			Timestamp DatePromised = gpup.getDatePromised();
			Timestamp DateReceived = gpup.getDateReceived();
			if(DateReceived != null)
			{
			 
			 
			 String sms="Processed Gate Pass. Contact with Administrator"; 
				FDialog.warn(m_WindowNo,sms, "Error");
			 dispose();
		     return; 
			}
			
			if(empID>0)
			{
				 KeyNamePair[] JobKeyNamePair = getHRJobs(""+empID); //17 June 09
				 employeeJobField.removeAllItems();
					for (int i = 0; i < JobKeyNamePair.length; i++)
					{
						employeeJobField.appendItem(JobKeyNamePair[i].getName(), JobKeyNamePair[i]);
					} 	
					if(employeeJobField.getItems()!=null)
						   employeeJobField.setSelectedIndex(1); 	
			}
			 
			if(AD_Org_ID >0)
			  loadInfo(AD_Org_ID,"org");
			if(empID>0)
				loadInfo(empID,"emp");
			if(DateDoc != null)
			 outTimeField.setValue(DateDoc);
			if(DatePromised != null)
				expecInTimeField.setValue(DatePromised);
			if(DateReceived != null)
				actualInTimeField.setValue(DateReceived);
			des.setText(description);		
			
	}
	catch (Exception e)
	  {
		
	  }	
	  
	}
	
	private void loadInfo(int ID,String info)
	{
		bpartnerSearch.setValue(ID);
		bpartnerSearch.setReadWrite(false);
		if(info.equals("org"))
		  orgField.setValue(ID);
		else if(info.equals("emp"))
		{
	     System.out.println("ID==="+ID);		
		 employeeField.removeAllItems();			
		 KeyNamePair[] employeeKeyNamePair = getEmployeeParticular(ID);
		 for (int i = 0; i < employeeKeyNamePair.length; i++)
			{
				employeeField.appendItem(employeeKeyNamePair[i].getName(), employeeKeyNamePair[i]);
			}
		  employeeField.setSelectedItem(employeeField.getItemAtIndex(1));
		}				
	}
	
	private void cmd_save(int empID,int recordID) throws Exception
	{
		save_record(empID,recordID);
	}	//	cmd_save
	
	private void save_record(int empID,int recordID) throws Exception
	{
		Timestamp DateDoc = (Timestamp)outTimeField.getValue();
		Timestamp DatePromised = (Timestamp)expecInTimeField.getValue();
		String description = des.getText();
		int HR_JOB_ID = 0;
		ListItem employeeSelection = employeeJobField.getSelectedItem();
		if(employeeSelection != null)
		{	
		 KeyNamePair empKeyNamePair = (KeyNamePair)employeeSelection.getValue();
		 HR_JOB_ID = empKeyNamePair.getKey(); 
		}
		X_HR_GatePass gp = null;
		try
		{
			trx = Trx.get(Trx.createTrxName("GatepassTrx"), true);
			System.out.println("WGatePass.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			
	      	if(recordID == 0)
	      	{	
			 gp = new X_HR_GatePass(Env.getCtx(),0,trx.getTrxName());
			 gp.setAD_Org_ID(AD_Org_ID);
			 gp.setC_BPartner_ID(empID);
			 gp.setDateDoc(DateDoc);
			 gp.setDatePromised(DatePromised); 
			 gp.setDescription(description);
			 gp.setHR_Job_ID(HR_JOB_ID);
			 
			 if(!gp.save())
			 {
				log.severe("Could not save in the custom table.");
			 }
			 else
			 {
				 documentID = gp.getHR_GatePass_ID();				 
				 info = "Gate Pass Printing for ........ <font color=blue face=verdana>"+empName+"</font><font size=2 face=verdana>";
				 trx.commit(true);
				 isSave = true;
			 }
	      	}
	      	else if(recordID>0)
	      	{
	      		Timestamp DateReceived = (Timestamp)actualInTimeField.getValue();
	      		if(DateReceived !=null )
	      			gpup.setDateReceived(DateReceived);
	      		 if(!gpup.save())
				 {
					log.severe("Could not update in the custom table.");
				 }
				 else
				 {
					 documentID = gpup.getHR_GatePass_ID();				 
					 info = "Gate Pass Printing for ........ <font color=blue face=verdana>"+empName+"</font><font size=2 face=verdana>";
					 trx.commit(true);
					 isSave = true;
				 }
	      	}
			
		}
		catch(Exception e)
		{
			info = "Failure";
			trx.rollback();
			isSave  = false;
			
		}
		finally
		{
			if(trx !=null)
			{
				trx.close();
			}
			trx = null; 
		}
		
	}
	
	
	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = true;
	/*	Object orgFieldValue = orgField.getValue();

		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   } */
		confirmPanel.setEnabled("Ok", OK);
	}

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */

	
	private ArrayList<KeyNamePair> getSalesOrder(String orgId,Timestamp date)
	{
		ArrayList<KeyNamePair> list=new ArrayList<KeyNamePair>();
		String documentno="";
		int count=0;
		String dateQueryExt = DB.TO_DATE(date);
		String sql= ""
			+" SELECT (o.DocumentNo||'-'||bp.name) as doc FROM  C_Order o " 
			+ " JOIN C_Bpartner bp on (o.C_Bpartner_ID = bp.C_BPartner_ID) "
			+ " WHERE (o.docstatus='CO' or o.docstatus='CL') "
			+ " AND o.ad_client_id=1000000 "
			+ " AND o.AD_Org_ID="+orgId
			+ " AND o.dateordered="+dateQueryExt;
			//+" ORDER BY o.name";
		 try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					list.add(new KeyNamePair(count,rs.getString(1)));
				    count++;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("data::"+data);
		return list;		
	}
	
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI
	

	
	/*
	 * @date 
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	

	/*
	 * @date
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * @date
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}

	/**
	 * 
	 * Session Close Function
	 * 
	 */
	public void sessionClose()
	{
		try
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		catch (Exception e3) 
		{
			System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
		}
		
		if(isSave) // CO
		{	
			if(info !=null && !info.equals(""))
			{
				info="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
							
				
				try {
					FDialog.ask(m_WindowNo, form,info, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										printGatePass(documentID);	
									} 
									catch (Exception e) {
									// TODO: handle exception
									}
								}
						}
					});
				} catch (Exception e) {
					// TODO: handle exception
				}
				
				
				
			}
		}
		else 
		{
			FDialog.info(m_WindowNo, form, info);
		}
	}
	
	/*
	 * 
	 * Print the shipments
	 */

	public void printGatePass(int HR_GatePass_ID) 
	{
	  if(HR_GatePass_ID !=0)
		{			
			ReportCtl.startDocumentPrint(ReportEngine.GATEPASS, HR_GatePass_ID, false);
		
		} 
		else
		{
			System.out.println("#######################################################Not printed");
		}  
	
	}

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	

}
