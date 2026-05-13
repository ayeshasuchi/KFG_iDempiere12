/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * form program is free software; you can redistribute it and/or modify it    *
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

/************************************************************************
 * 																		*
 * @work- This form is for assigning Territory Officer of KFG			*
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      25-05-2015	
 * @Newly create Shanzida Nahid 	14-01-2026							*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MSalesRegion;
import org.sysnova.model.X_T_CustomerAssignment;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.TCustomerAssignmentExt;
import org.sysnova.model.X_T_BusinessType;
import org.sysnova.webui.factory.CustomerAssignment;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.component.Button;

public class WCustomerAssignment2026 extends CustomerAssignment implements IFormController,EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCustomerAssignment2026.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[]  BPList;
	Row LeaveColRow=null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	private Groupbox grpSelectProd1 = new Groupbox();
	Panel assignedEmpListPanel = new Panel();
	
	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow=null;
	
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_deleteList = new ArrayList();
	private ArrayList m_assignedDeleteList = new ArrayList();
	private ArrayList assignedTOList = new ArrayList();
	ArrayList saveList = new ArrayList();
	ArrayList customerList = new ArrayList();

	private ArrayList m_assignedUpdateList = new ArrayList(); //===added on 16-11-15
	private ArrayList m_assignedBpList = new ArrayList();    //===added on 16-11-15
	private ArrayList m_assignedEndDateList = new ArrayList();    //===added on 16-11-15

	boolean isEntered=false;
	private String info="";

	Trx trx = null;

	Label typeLabel=new Label("Type");
	private Listbox typeField = new Listbox();
	
	Label dateStartLabel=new Label("Start Date");
	private WDateEditor dateStartField = new WDateEditor("DateStart", true, false, true,null);
	
	Label dateEndLabel=new Label("End Date");
	private WDateEditor dateEndField = new WDateEditor();
	
	Label depotLabel=new Label("Depot");
	private Listbox depotField = new Listbox();
	
	Label regionLabel=new Label(" Sales Region");
	private Listbox regionField = new Listbox();
	
	Label territoryLabel=new Label("Territory");
	private Listbox territoryField = new Listbox();
	
	Label terrOfficerLabel=new Label("Customer ");
	
	Label orgLabel=new Label("Organization");
	Listbox orgField=new Listbox();
	
	Label salesRegionLabel=new Label("Territory");
	private Listbox salesRegionField = new Listbox();
	
	Label salesOfficeLabel=new Label("Sales Office");
	private Listbox salesOfficeField = new Listbox();
	
	//=========Added by Shanzida on 12-01-2026=============
	Label businesstypeLabel=new Label("Business Type");
	private Listbox businesstypeField = new Listbox();
	int T_BusinessType_ID =0;
	private boolean isLoading = false;
	Button AddWD =null;
	//======== 2026-01-12 ========	
	
	int depot_ID=0;	
	int C_Region_ID=0;
	int C_Period_ID=0;	
	int salesOffice_ID=0;
	int territory_ID=0;
	int terrOfficer_ID=0;
	int hr_job_id=0;
	int type_ID=0;
	
	int level_ID=0;	
	int C_SalesRegion_ID=0;
	
	private WSearchEditor bpartnerSearch = null;
	private WDateEditor editDateFinishField = new WDateEditor();
	
	private WSearchEditor terrOffSearch = null;  //=====Shusmita on 14-01-2016
	
	public WCustomerAssignment2026()
	{

		// TODO Auto-generated method stub
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			confirmPanel.addActionListener(Events.ON_CLICK, this); //2026-02-19
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);
			
			Caption caption = new Caption("Newly Assigned Customer");
			grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			grpSelectProd.setStyle("height:45%;overflow:auto;position:absolute;width:98%");
			form.appendChild(grpSelectProd);

			Caption caption1 = new Caption("Already Assigned Customer");
			grpSelectProd1.setStyle("height:26%;width:98%;top:63%;position:absolute;overflow:auto");
			form.appendChild(grpSelectProd1);
			grpSelectProd1.appendChild(caption1);
			grpSelectProd1.setVisible(true);	

			confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");
		
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}	
	
	}

	

	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		//=====Shusmita on 14-01-2016
		//	int AD_Column_ID = getterrOffColumn_ID(); //1002550 terrOfficer_ID
			int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			terrOffSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
			terrOffSearch.addValueChangeListener(this);
	}

	private void createSelectionPanel ()
	{
		Caption caption = new Caption("Oficer");
		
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
		
		//=========2026-01-13 added by Shanzida===========	
		KeyNamePair[] businesstypeKeyNamePair = getBusinessType();
		businesstypeField.setRows(1);
		businesstypeField.setMold("select");
		businesstypeField.setWidth("130px");

		for (int i = 0; i < businesstypeKeyNamePair.length; i++)
		{
			businesstypeField.appendItem(businesstypeKeyNamePair[i].getName(), businesstypeKeyNamePair[i]);
		}	
		row1.appendCellChild(businesstypeLabel.rightAlign(), 1);
		businesstypeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(businesstypeField, 1);
		businesstypeField.addEventListener(Events.ON_SELECT, this);
		//==================
		
		KeyNamePair[] regionKeyNamePair = getRegion(""+T_BusinessType_ID); //getRegion();
		regionField.setRows(1);
		regionField.setMold("select");
		regionField.setWidth("130px");

		for (int i = 0; i < regionKeyNamePair.length; i++)
		{
			regionField.appendItem(regionKeyNamePair[i].getName(),regionKeyNamePair[i]);
		}
				
		regionLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(regionLabel.rightAlign(),1);
		row1.appendCellChild(regionField,1);
		regionField.addEventListener(Events.ON_SELECT, this);
		
		salesOfficeField.setRows(1);
		salesOfficeField.setMold("select");
		salesOfficeField.setWidth("130px");
				
		salesOfficeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(salesOfficeLabel.rightAlign(),1);
		row1.appendCellChild(salesOfficeField,1);
		salesOfficeField.addEventListener(Events.ON_SELECT, this);
		
//		salesRegionField.setRows(1);
//		salesRegionField.setMold("select");
//
//		KeyNamePair[] salesRegionKeyNamePair = getTerritory(0,0);
//		salesRegionField.setRows(1);
//		salesRegionField.setMold("select");
//		salesRegionField.setWidth("150px");
//
//		for (int i = 0; i < salesRegionKeyNamePair.length; i++)
//		{
//			salesRegionField.appendItem(salesRegionKeyNamePair[i].getName(), salesRegionKeyNamePair[i]);
//		}		
//		
//		salesRegionLabel.setStyle("font-weight: bold;color:#666699");
//		row1.appendCellChild(salesRegionLabel.rightAlign(),1);
//		row1.appendCellChild(salesRegionField,1);
//		salesRegionField.addEventListener(Events.ON_SELECT, this);
		
		//=====Shusmita 
		

		//row1 = rows.newRow();
		
		salesRegionField.setRows(1);
		salesRegionField.setMold("select");

		KeyNamePair[] salesRegionKeyNamePair = getTerritory(0,0);
		salesRegionField.setRows(1);
		salesRegionField.setMold("select");
		salesRegionField.setWidth("130px");

		for (int i = 0; i < salesRegionKeyNamePair.length; i++)
		{
			salesRegionField.appendItem(salesRegionKeyNamePair[i].getName(), salesRegionKeyNamePair[i]);
		}		
		
		salesRegionLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(salesRegionLabel.rightAlign(),1);
		row1.appendCellChild(salesRegionField,1);
		salesRegionField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		dateStartLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateStartLabel.rightAlign(),1);
		row1.appendCellChild(dateStartField.getComponent(),1);	
		
		dateEndLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(dateEndLabel.rightAlign(),1);
		row1.appendCellChild(dateEndField.getComponent(),1);	
		
		terrOfficerLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(terrOfficerLabel.rightAlign(),1);
		row1.appendCellChild(terrOffSearch.getComponent(),2);	
		
		//newly added by shanzida 2026-01-26
		AddWD = new Button("Add");
		AddWD.setEnabled(false);
		AddWD.addEventListener(Events.ON_CLICK, this);
		AddWD.setStyle("height: 98%; width:98%;"); 
		row1.appendCellChild(AddWD,1);
		
		
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}
	
	private KeyNamePair[] getRegionold()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"SELECT C_SalesRegion_ID,name  FROM  C_SalesRegion  " 
				+" WHERE isSummary='Y' and  isActive='Y'and AD_Client_ID="+AD_Client_ID
				+" order by name";					
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getSalesOffice(int C_SalesRegion_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+" Select 	distinct salesOffice_ID,sof.name as salesOffice  " 
				+" from 	T_SalesOfficeAssign so "
				+" join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID) "
				+" join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID) "
				+" WHERE so.isActive='Y'and so.AD_Client_ID="+AD_Client_ID+" and so.C_SalesRegion_ID="+C_SalesRegion_ID
				+" order by salesOffice";					
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getTerritory(int region_id,int salesOfficeID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = " Select  territory_ID,tr.name as territory   "+
					 " from 	T_SalesOfficeAssign so  "+
					 " join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID)  "+
					 " join C_SalesRegion tr on (so.territory_ID=tr.C_SalesRegion_ID)  "+
					 " join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID)  "+
					 " WHERE so.isActive='Y'and so.AD_Client_ID="+AD_Client_ID+" and salesOffice_ID="+salesOfficeID+
					 " and so.C_SalesRegion_ID="+region_id+
					 " order by territory ";					
		
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();

		Object value = e.getNewValue();
		//=====Shusmita on 14-01-2016
		if (name.equals("C_BPartner_ID"))
		{
			
			terrOfficer_ID=0;
			
			if(value !=null)	
			{
				terrOffSearch.setValue(value);
				terrOfficer_ID = ((Integer)value).intValue();								
		
				if (terrOfficer_ID > 0)					
				{
					Timestamp datestart=(Timestamp)dateStartField.getValue();
					Timestamp datefinish=(Timestamp)dateEndField.getValue();
					
					
					assignedTOList=getAssignedASO_List(C_SalesRegion_ID,terrOfficer_ID);
					addAlreadyAssignedBPList();

					if(dateStartField.getValue() == null){
						FDialog.error(m_WindowNo, form, "Error", "Please Select Start Date.");
						terrOffSearch.setValue(null);
						return;		
					}
					
					if(C_SalesRegion_ID <= 0){
						//FDialog.error(m_WindowNo, this, "","Please Select Sales Region.");
						//return;
					}
					
					int customerAssignment_ID=isAlreadyAssigned();
					if(customerAssignment_ID>0){
						X_T_CustomerAssignment cst=new X_T_CustomerAssignment(Env.getCtx(),customerAssignment_ID,null);
						MSalesRegion msr=new MSalesRegion(Env.getCtx(),cst.getterritory_ID(),null);
						
						FDialog.error(m_WindowNo, form, "Error", "This Customer is already assigned in "+msr.getName()+". </br> If you want to assign again you need to update the end date of this customer.");
						terrOffSearch.setValue(null);
						return;					
					}
					
					if(datefinish != null && datefinish.before(datestart)){
						FDialog.error(m_WindowNo, form, "Error", "End Date must be greater than start date.");
						//dateEndField.setValue(null);
						return;	
					}
					
					if(customerList.contains(terrOfficer_ID)){
						FDialog.error(m_WindowNo, form, "Error", "This Customer is already added in the list.");
						terrOffSearch.setValue(null);
						return;		
					}
					
					if(C_SalesRegion_ID > 0){
						if(dateStartField.getValue() == null){
							FDialog.error(m_WindowNo, form, "Error", "Please Select Start Date.");
							return;	
						}
						
						if(datefinish != null && datefinish.before(datestart)){
							FDialog.error(m_WindowNo, form, "Error", "End Date must be greater than start date.");
							terrOffSearch.setValue(null);
							return;	
						}
						
						AddWD.setEnabled(true);
						//stop by shanzida 2026-01-26
						/*if(customerList.contains(terrOfficer_ID)){
							FDialog.error(m_WindowNo, form, "Error", "This Customer is already added in the list.");
							terrOffSearch.setValue(null);
							return;		
						}
						if(saveList != null && saveList.size() > 0){
							addDisplay();
						}
						else{
							addBPList();
							addDisplay();
						}*/
						//stop by shanzida 2026-01-26
					} 
				}							
			}
			else{
				terrOffSearch.setValue(null);
			}					
		}
		if (name.equals("terrOfficer_ID"))
		{
			Object value2=bpartnerSearch.getValue();

			if(value !=null)
			{
				bpartnerSearch.setValue(value);
				//m_C_BPartner_ID = ((Integer)value).intValue();
			}
			else{
				bpartnerSearch.setValue(value2);
			}
		}
		
	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source == regionField )
		{
			C_Region_ID=0;
			ListItem listRegion = regionField.getSelectedItem();
			Object regionFieldValue =null;
			KeyNamePair regionFieldKeyNamePair = null;	
			salesOfficeField.removeAllItems();
			salesRegionField.removeAllItems();
			
			if (listRegion != null)
			{
				regionFieldKeyNamePair = (KeyNamePair)listRegion.getValue();
				regionFieldValue= regionFieldKeyNamePair.getKey();
				C_Region_ID=Integer.valueOf( regionFieldValue+"").intValue();
				if (C_Region_ID > 0)
				{
					KeyNamePair[] salesOfficeKeyNamePair = getSalesOffice(C_Region_ID);
					salesOfficeField.setRows(1);
					salesOfficeField.setMold("select");
						
					for (int i = 0; i < salesOfficeKeyNamePair.length; i++)
					{
						salesOfficeField.appendItem(salesOfficeKeyNamePair[i].getName(),salesOfficeKeyNamePair[i]);
					}
				}													
			}			
		}
		
		//2026-01-13 added by Shanzida
		else if (source == businesstypeField) {
			T_BusinessType_ID = 0;
			ListItem listbusinesstype = businesstypeField.getSelectedItem();
			Object businesstypeFieldValue = null;
			KeyNamePair businesstypeFieldKeyNamePair = null;

			if (listbusinesstype != null) {
				businesstypeFieldKeyNamePair = (KeyNamePair) listbusinesstype.getValue();
				businesstypeFieldValue = businesstypeFieldKeyNamePair.getKey();
				T_BusinessType_ID = Integer.valueOf(businesstypeFieldValue + "").intValue();
				
				if(T_BusinessType_ID >0)
				{
					KeyNamePair[] keyNamePairRe = getRegion(""+T_BusinessType_ID);
					regionField.removeAllItems();
					C_Region_ID=0;
					if (keyNamePairRe != null && keyNamePairRe.length > 1) {
						for (int i = 0; i < keyNamePairRe.length; i++)
						{
							regionField.appendItem(keyNamePairRe[i].getName(), keyNamePairRe[i]);
						}
					}
			    }
			}
		}
		//2026-01-13 end
		
		else if(source == salesOfficeField )
		{
			salesOffice_ID=0;
			ListItem listRegion = salesOfficeField.getSelectedItem();
			Object salesOfficeFieldValue =null;
			KeyNamePair salesOfficeFieldKeyNamePair = null;	
			salesRegionField.removeAllItems();
			
			if (listRegion != null)
			{
				salesOfficeFieldKeyNamePair = (KeyNamePair)listRegion.getValue();
				salesOfficeFieldValue= salesOfficeFieldKeyNamePair.getKey();
				salesOffice_ID=Integer.valueOf( salesOfficeFieldValue+"").intValue();
				if (salesOffice_ID > 0)
				{
					KeyNamePair[] territoryKeyNamePair = getTerritory(C_Region_ID,salesOffice_ID);
					salesRegionField.setRows(1);
					salesRegionField.setMold("select");
						
					for (int i = 0; i < territoryKeyNamePair.length; i++)
					{
						salesRegionField.appendItem(territoryKeyNamePair[i].getName(),territoryKeyNamePair[i]);
					}					
				}	
			}			
		}
			
		else if(source == salesRegionField )
		{
			ListItem listsupervisorType = salesRegionField.getSelectedItem();
			Object salesRegionFieldvalue =null;
			KeyNamePair supervisorTypeKeyNamePair = null;
			C_SalesRegion_ID=0;

			if (listsupervisorType != null)
			{
				supervisorTypeKeyNamePair = (KeyNamePair)listsupervisorType.getValue();
				salesRegionFieldvalue= supervisorTypeKeyNamePair.getKey();
				C_SalesRegion_ID=Integer.valueOf( salesRegionFieldvalue+"").intValue();		

			}	
			
			if(C_SalesRegion_ID > 0){
				Timestamp datestart=(Timestamp)dateStartField.getValue();
				Timestamp datefinish=(Timestamp)dateEndField.getValue();
				
//				if(dateStartField.getValue() == null){
//					FDialog.error(m_WindowNo, form, "Error", "Please Select Start Date.");
//					terrOffSearch.setValue(null);
//					return;	
//				} //stop by shanzida 2026-01-21
				
				if(C_SalesRegion_ID <= 0){
					//FDialog.error(m_WindowNo, this, "","Please Select Sales Region.");
					//return;
				}
				
				int customerAssignment_ID=isAlreadyAssigned();
				if(customerAssignment_ID>0){
					X_T_CustomerAssignment cst=new X_T_CustomerAssignment(Env.getCtx(),customerAssignment_ID,null);
					MSalesRegion msr=new MSalesRegion(Env.getCtx(),cst.getterritory_ID(),null);
					
					FDialog.error(m_WindowNo, form, "Error", "This Customer is already assigned in "+msr.getName()+". </br> If you want to assign again you need to update the end date of this customer.");
					//terrOffSearch.setValue(null);
					return;					
				}
				
				if(datefinish != null && datefinish.before(datestart)){
					FDialog.error(m_WindowNo, form, "Error", "End Date must be greater than start date.");
					//terrOffSearch.setValue(null);
					return;	
				}
//				if (terrOfficer_ID > 0){
//					if(customerList.contains(terrOfficer_ID)){
//						FDialog.error(m_WindowNo, form, "Error", "This Customer is already added in the list.");
//						//terrOffSearch.setValue(null);
//						return;		
//					}
//					if(saveList != null && saveList.size() > 0){
//						addDisplay();
//					}
//					else{
//						addBPList();
//						addDisplay();
//					}
//				}
			}
		}
		//newly added by shanzida 2026-01-26
		else if(source == AddWD){
			Timestamp datestart=(Timestamp)dateStartField.getValue();
			Timestamp datefinish=(Timestamp)dateEndField.getValue();
			
			if(dateStartField.getValue() == null){
				FDialog.error(m_WindowNo, form, "Error", "Please Select Start Date.");
				terrOffSearch.setValue(null);
				return;	
			} 
			
			if(C_SalesRegion_ID <= 0){
				FDialog.error(m_WindowNo, form, "","Please Select Sales Region.");
				return;
			}
			
			int customerAssignment_ID=isAlreadyAssigned();
			if(customerAssignment_ID>0){
				X_T_CustomerAssignment cst=new X_T_CustomerAssignment(Env.getCtx(),customerAssignment_ID,null);
				MSalesRegion msr=new MSalesRegion(Env.getCtx(),cst.getterritory_ID(),null);
				
				FDialog.error(m_WindowNo, form, "Error", "This Customer is already assigned in "+msr.getName()+". </br> If you want to assign again you need to update the end date of this customer.");
				//terrOffSearch.setValue(null);
				return;					
			}
			
			if(datefinish != null && datefinish.before(datestart)){
				FDialog.error(m_WindowNo, form, "Error", "End Date must be greater than start date.");
				//terrOffSearch.setValue(null);
				return;	
			}
			if (terrOfficer_ID > 0){
				if(customerList.contains(terrOfficer_ID)){
					FDialog.error(m_WindowNo, form, "Error", "This Customer is already added in the list.");
					//terrOffSearch.setValue(null);
					return;		
				}
				if(saveList != null && saveList.size() > 0){
					addDisplay();
				}
				else{
					addBPList();
					addDisplay();
				}
			}
			else {
				FDialog.error(m_WindowNo, form, "","Please Select Customer.");
				return;
			}
		
		}//end 2026-01-26
		
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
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
	
	private ArrayList getAssignedASO_List(int salesregion_ID,int terrOfficer_ID){
		
		ArrayList assignedASO_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql = "";

			sql = ""
				+"Select T_CustomerAssignment_ID from T_CustomerAssignment cst "
				+" where ad_client_id = "+AD_Client_ID
				//+" and territory_ID = "+salesregion_ID
				+" and cst.C_BPartner_ID= "+terrOfficer_ID //==========newly added on 04-04-18
				+" and (cst.T_BusinessType_id is null or cst.T_BusinessType_id= "+T_BusinessType_ID+")" //2026-01-13
				+" and datestart=(Select max(datestart) from T_CustomerAssignment cs "
				+ " where (cs.T_BusinessType_id is null or cs.T_BusinessType_id= "+T_BusinessType_ID+") and cs.C_BPartner_ID="+terrOfficer_ID+")"; //removed cst.C_BPartner_ID and terrOfficer_ID added on 04-04-18  and territory_ID = "+salesregion_ID+"
			;	
		if(dateStartField.getValue() != null) 
			sql=sql+" and (datefinish is null or datefinish >= '"+dateStartField.getValue()+"' ) "	;						
	
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				assignedASO_List.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return assignedASO_List;
	}
	
	private int isAlreadyAssigned(){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());

		int supervisorAssignment_ID=0;
		boolean isAlreadyAssigned=false;
		int C_SalesRegion_ID=0;

		ResultSet rs=null;
		PreparedStatement pstmt=null;
		
		String sql = ""
				+"Select T_CustomerAssignment_ID from T_CustomerAssignment "
				+" where ad_client_id = "+AD_Client_ID
				+" and C_BPartner_ID="+terrOfficer_ID
				+" and (T_BusinessType_id= "+T_BusinessType_ID+")" //2026-01-13
				//+" AND AD_Org_ID = " +AD_Org_ID 

				;
		if(dateStartField.getValue() != null) 
			sql=sql+" and (datefinish is null or datefinish >= '"+dateStartField.getValue()+"' ) "	;			
		else
			sql=sql+" and (datefinish is null) "	;
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				supervisorAssignment_ID=rs.getInt(1);
				if(supervisorAssignment_ID > 0){
					isAlreadyAssigned=true;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return supervisorAssignment_ID;
	}
	
	private boolean isAlreadyAssigned_ED(int terrOff_ID,Timestamp date1,int supervisor_ID){
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int supervisorAssignment_ID=0;
		boolean isAlreadyAssigned=false;
		int AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());

		ResultSet rs=null;
		PreparedStatement pstmt=null;
				
		String sql = ""
				+"Select T_CustomerAssignment_ID from T_CustomerAssignment "
				+" where ad_client_id = "+AD_Client_ID
				+" and C_BPartner_ID="+terrOfficer_ID
			//	+" AND AD_Org_ID = " +AD_Org_ID 
				+" and (datestart >= '"+date1+"' ) "
				+" and T_CustomerAssignment_ID != "+supervisor_ID
				+" and (T_BusinessType_id is null or T_BusinessType_id= "+T_BusinessType_ID+")" //2026-01-13

				;
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				supervisorAssignment_ID=rs.getInt(1);
				if(supervisorAssignment_ID > 0){
					isAlreadyAssigned=true;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return isAlreadyAssigned;
	}

	public void  addBPList()
	{
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}
		if(m_deleteList.size() != 0)
		{
			m_deleteList.clear();
		}
		if(saveList.size() != 0)
		{
			saveList.clear();
		}
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}	
		
		customerList.clear();
		
		LeaveColRow = productRows.newRow();

		Label t=new Label("Remove");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		//2026-01-15
		t=new Label("Business Type");
		t.setStyle("font-weight: bold");
		LeaveColRow.appendCellChild(t,2);

		t=new Label("Start Date ");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("End Date ");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		t=new Label("Region ");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("Assigned Customer");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
			
	}
	
	private void addDisplay()
	{		
		productRow =productRows.newRow();
		productRow.setHeight("0px");
		
		Vector<Object> line = new Vector<Object>();
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
		db.addActionListener(this);	
		m_deleteList.add(db);
		productRow.appendCellChild(db,1);
		
		//2026-01-15
		X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(),T_BusinessType_ID,null);
		Label btype = new Label(bt.getName());
		productRow.appendCellChild(btype,2);
				
		Timestamp startDate = (Timestamp)dateStartField.getValue();
		Label period = new Label(""+dateStartField.getValue());
		productRow.appendCellChild(period,1);
		
		Timestamp endDate = (Timestamp)dateEndField.getValue();
		if(endDate != null){
			Label period2 = new Label(""+dateEndField.getValue());
			productRow.appendCellChild(period2,1);
		}
		else{
			Label period2 = new Label("");
			productRow.appendCellChild(period2,1);		
		}
		
		MSalesRegion rg=new MSalesRegion(Env.getCtx(),C_SalesRegion_ID,null);
		Label region = new Label(rg.getName());
		productRow.appendCellChild(region,1);
		
		MBPartner terrOff =new MBPartner(Env.getCtx(),terrOfficer_ID,null);
		Label terrOfficer = new Label(terrOff.getName());
		productRow.appendCellChild(terrOfficer,1);
		
		line.add(terrOfficer_ID);
		line.add(startDate);
		line.add(endDate);
		line.add(C_SalesRegion_ID);
		line.add(T_BusinessType_ID);
		saveList.add(line);
		
		customerList.add(terrOfficer_ID);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);			
	}
	
	private void addDisplay1()
	{
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}
		if(m_deleteList.size() != 0)
		{
			m_deleteList.clear();
		}
		if(EmpListPanel !=null)
		{
			EmpListPanel.getChildren().clear();
		}
		if(productRow != null)
		{
			productRow.getChildren().clear();	
		}		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		if(LeaveColRow !=null)
		{
			LeaveColRow.getChildren().clear();
		}
		
		if(saveList.size() > 0)
		{
			LeaveColRow = productRows.newRow();

			Label t=new Label("Remove");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,1);
			//2026-01-15
			t=new Label("Business Type");
			t.setStyle("font-weight: bold");
			LeaveColRow.appendCellChild(t,2);
			
			t=new Label("Start Date ");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,1);
			
			t=new Label("End Date ");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,1);
			
			t=new Label("Region ");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,1);
			
			t=new Label("Assigned Customer");
			t.setStyle("font-weight:bold");
			LeaveColRow.appendCellChild(t,1);	
			
			grpSelectProd.setVisible(true);
			grpSelectProd.appendChild(EmpListPanel);
			EmpListPanel.appendChild(productLayout);
		}
		
		for(int i=0;i<saveList.size();i++)
		{
			Vector productLine=(Vector)saveList.get(i);
			
			int terrOff_ID = ((Integer)productLine.get(0));
			Timestamp datestart = ((Timestamp)productLine.get(1));
			Timestamp dateEnd = ((Timestamp)productLine.get(2));
			int C_SalesRegion_id = ((Integer)productLine.get(3));
			int BusinessType_ID = ((Integer)productLine.get(4));

			productRow =productRows.newRow();
						
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
			db.addActionListener(this);	
			m_deleteList.add(db);
			productRow.appendCellChild(db,1);
			
			//2026-01-13 
			X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(),BusinessType_ID,null);
			Label btype = new Label(bt.getName());
			productRow.appendCellChild(btype,2);
			
			Label period = new Label(""+datestart);
			productRow.appendCellChild(period,1);
			
			if(dateEnd != null){
				Label period2 = new Label(""+dateEnd);
				productRow.appendCellChild(period2,1);
			}
			else{
				Label period2 = new Label("");
				productRow.appendCellChild(period2,1);		
			}
			
			MSalesRegion dp=new MSalesRegion(Env.getCtx(),C_SalesRegion_id,null);
			Label dpot = new Label(dp.getName());
			productRow.appendCellChild(dpot,1);
			
			MBPartner terrOff =new MBPartner(Env.getCtx(),terrOff_ID,null);
			Label terrOfficer = new Label(terrOff.getName());
			productRow.appendCellChild(terrOfficer,1);
				
		}
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	public void  addAlreadyAssignedBPList()
	{
		
		if(m_assignedDeleteList.size() != 0)
		{
			m_assignedDeleteList.clear();
		}
		if(m_assignedBpList.size() != 0)
		{
			m_assignedBpList.clear();
		}
		if(m_assignedUpdateList.size() != 0)
		{
			m_assignedUpdateList.clear();
		}
		if(assignedEmpListPanel !=null)
		{
			assignedEmpListPanel.getChildren().clear();
		}
		if(assignedEmpRow != null)
		{
			assignedEmpRow.getChildren().clear();
		}
		
		if(assignedEmpRows !=null)
		{
			assignedEmpRows.getChildren().clear();
		}
		if(m_assignedEndDateList != null) m_assignedEndDateList.clear();
			
		if(assignedTOList.size() > 0){

			assignedEmpRow = assignedEmpRows.newRow();
	
			Label t=new Label("Remove");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(t,1);
			
			//2026-01-15
			t=new Label("Business Type");
			t.setStyle("font-weight: bold");
			assignedEmpRow.appendCellChild(t,2);
			
			t=new Label("Start Date ");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(t,1);
			
			t=new Label("Business Partner");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(t,1);	
			
			t=new Label("End Date ");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(t,1);
			
			t=new Label("Update");
			t.setStyle("font-weight:bold");
			assignedEmpRow.appendCellChild(t,1);
			
			grpSelectProd1.setVisible(true);
			grpSelectProd1.appendChild(assignedEmpListPanel);
			assignedEmpListPanel.appendChild(assignedEmpLayout);
			
		}
		
		for(int i=0;i<assignedTOList.size();i++){

			int t_supervisor_id = ((Integer)assignedTOList.get(i));
			
			TCustomerAssignmentExt supervisor=new TCustomerAssignmentExt(Env.getCtx(),t_supervisor_id,null);
	
			assignedEmpRow =assignedEmpRows.newRow();
						
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
			db.addActionListener(this);	
			m_assignedDeleteList.add(db);
			assignedEmpRow.appendCellChild(db,1);
			
			//2026-01-15 
			X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(), supervisor.getT_BusinessType_ID(), null);
			Label btype = new Label(bt.getName());
			assignedEmpRow.appendCellChild(btype,2);
			
			Label period = new Label(""+supervisor.getDateStart());
			assignedEmpRow.appendCellChild(period,1);			
			
			MBPartner terrOff =new MBPartner(Env.getCtx(),supervisor.getC_BPartner_ID(),null);
			Label terrOfficer = new Label(terrOff.getValue()+"-"+terrOff.getName());
			assignedEmpRow.appendCellChild(terrOfficer,1);
			
			int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
			//=====Shusmita on 14-01-2016
			//int AD_Column_ID = getterrOffColumn_ID(); //1002550 terrOfficer_ID
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			bpartnerSearch = new WSearchEditor("terrOfficer_ID", true, false, true, lookupBP);
			bpartnerSearch.setValue(terrOff.getC_BPartner_ID());
			
			//assignedEmpRow.appendChild(bpartnerSearch.getComponent());	
			m_assignedBpList.add(bpartnerSearch);
			
			editDateFinishField = new WDateEditor("editDateFinish", true, false, true,null);
			assignedEmpRow.appendCellChild(editDateFinishField.getComponent(),1);	
			editDateFinishField.setValue(supervisor.getDateFinish());
			m_assignedEndDateList.add(editDateFinishField);
			
			//=================added by Shusmita on 16-11-15 for updating ===========
			Checkbox ub = new Checkbox();
			ub.setSelected(false);
			ub.setEnabled(true);
			ub.addActionListener(this);	
			m_assignedUpdateList.add(ub);
			assignedEmpRow.appendCellChild(ub,1);						

		}			
	}
	
	public void  addAlreadyAssignedBPList1()
	{
		if(assignedEmpListPanel !=null)
		{
			assignedEmpListPanel.getChildren().clear();
		}
		if(assignedEmpRow != null)
		{
			assignedEmpRow.getChildren().clear();
		}		
		if(assignedEmpRows !=null)
		{
			assignedEmpRows.getChildren().clear();
		}	
		if(m_assignedDeleteList.size() != 0)
		{
			m_assignedDeleteList.clear();
		}
		if(m_assignedBpList.size() != 0)
		{
			m_assignedBpList.clear();
		}
		if(m_assignedUpdateList.size() != 0)
		{
			m_assignedUpdateList.clear();
		}
		
		if(m_assignedEndDateList != null) m_assignedEndDateList.clear();

		assignedEmpRow = assignedEmpRows.newRow();

		Label t=new Label("Remove");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t,1);
		
//		//2026-01-15
		t=new Label("Business Type");
		t.setStyle("font-weight: bold");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Start Date ");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t,1);
		
		t=new Label("Assigned Officer");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t,1);	
		
		t=new Label("End Date ");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t,1);
		
		//=================added by Shusmita on 16-11-15 for updating ===========

		t=new Label("Update");
		t.setStyle("font-weight:bold");
		assignedEmpRow.appendCellChild(t,1);		
		
		grpSelectProd1.setVisible(true);
		grpSelectProd1.appendChild(assignedEmpListPanel);
		assignedEmpListPanel.appendChild(assignedEmpLayout);
		
		for(int i=0;i<assignedTOList.size();i++){

			int t_supervisor_id = ((Integer)assignedTOList.get(i));
			
			TCustomerAssignmentExt supervisor=new TCustomerAssignmentExt(Env.getCtx(),t_supervisor_id,null);
	
			assignedEmpRow =assignedEmpRows.newRow();
						
			Checkbox db = new Checkbox();
			db.setSelected(false);
			db.setEnabled(true);
			db.setImage(ThemeManager.getThemeResource("images/DeleteSelection16.png"));
			db.addActionListener(this);	
			m_assignedDeleteList.add(db);
			assignedEmpRow.appendCellChild(db,1);
			
			//2026-01-15 
			X_T_BusinessType bt=new X_T_BusinessType(Env.getCtx(), supervisor.getT_BusinessType_ID(), null);
			Label btype = new Label(bt.getName());
			assignedEmpRow.appendCellChild(btype,2);
			
			Label period = new Label(""+supervisor.getDateStart());
			assignedEmpRow.appendCellChild(period,1);
			
			MBPartner terrOff =new MBPartner(Env.getCtx(),supervisor.getC_BPartner_ID(),null);
			Label terrOfficer = new Label(terrOff.getValue()+"-"+terrOff.getName());
			assignedEmpRow.appendCellChild(terrOfficer,1);		
			//  BPartner
			//=====Shusmita on 14-01-2016
			int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
			//int AD_Column_ID = getterrOffColumn_ID(); //1002550 terrOfficer_ID
			MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
			bpartnerSearch = new WSearchEditor("terrOfficer_ID", true, false, true, lookupBP);
			//bpartnerSearch.addValueChangeListener(this);
			bpartnerSearch.setValue(terrOff.getC_BPartner_ID());
			//assignedEmpRow.appendChild(bpartnerSearch.getComponent());		
			
			m_assignedBpList.add(bpartnerSearch);
			
			editDateFinishField = new WDateEditor();
			assignedEmpRow.appendCellChild(editDateFinishField.getComponent(),1);	
			editDateFinishField.setValue(supervisor.getDateFinish());
			m_assignedEndDateList.add(editDateFinishField);
			
			//=================added by Shusmita on 16-11-15 for updating ===========
			Checkbox ub = new Checkbox();
			ub.setSelected(false);
			ub.setEnabled(true);
			ub.addActionListener(this);	
			m_assignedUpdateList.add(ub);
			assignedEmpRow.appendCellChild(ub,1);

		}			
	}
	
	private void isCheck()
	{
		boolean isAtLeastOneSelected=false;
		
		if(saveList != null && saveList.size() > 0){
			
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "No Data found.");
			return;
		}
		
		
		
		try {
			FDialog.ask(m_WindowNo, form," Do you want to save ?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{	
							cmd_save();
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	private void cmd_save() {
		// TODO Auto-generated method stub
		
		//X_T_CustomerAssignment 
		TCustomerAssignmentExt supervisorAssignment = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;
		
		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try
		{
			trx = Trx.get(Trx.createTrxName("WKfgTerrOfficerAssignment"), true);
			System.out.println("WNaafcoTerrOffAssignment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
  				if(saveList != null && saveList.size() >0)
				{
  					for(int i=0;i<saveList.size() && (IsCommit == true);i++)
  					{
  						//supervisorAssignment = new X_T_CustomerAssignment(Env.getCtx(),0,trx.getTrxName());
  						supervisorAssignment = new TCustomerAssignmentExt(Env.getCtx(),0,trx.getTrxName());

  						Vector productLine=(Vector)saveList.get(i);
 
  						int terrOff_ID = ((Integer)productLine.get(0));
  						Timestamp datestart = ((Timestamp)productLine.get(1));
  						Timestamp dateEnd = ((Timestamp)productLine.get(2));
  						int C_SalesRegion_id = ((Integer)productLine.get(3));
  						int BusinessType_ID  = ((Integer)productLine.get(4));
  						
  						supervisorAssignment.setterritory_ID(C_SalesRegion_id);
  						supervisorAssignment.setC_BPartner_ID(terrOff_ID);
  						supervisorAssignment.setDateStart(datestart);
  						supervisorAssignment.setDateFinish(dateEnd);
  						supervisorAssignment.setT_BusinessType_ID(BusinessType_ID);
  						
						IsSave = supervisorAssignment.save();
						if (IsSave == false)
	    				{
							IsCommit=false;
	    				}	
  					}
				}
			}

	      	if (IsCommit == true)
			{
				trx.commit();
				info = "Save Successfully";
				FDialog.info(m_WindowNo, form, "Message", info);
				//SessionManager.getAppDesktop().closeActiveWindow();
				saveList.clear();
				assignedTOList.clear();
				//assignedTOList=getAssignedASO_List(C_SalesRegion_ID);
				//addAlreadyAssignedBPList();
				addBPList();
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				try{
					trx.rollback();
					info = "Transaction Rolled Back.Could not save.";
					FDialog.error(m_WindowNo, form, "Message", info);
				}
				catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
				}
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			try{
				trx.rollback();
				info = "Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());
		}
		finally
		{
			if(trx != null)
		    {
	        	trx.close();
	     		trx = null;
		    }
		}
	}	
	
	private String delete_supervisor( int supervisor_id ) {
		
		Boolean IsSave = false;
		Boolean IsCommit = true;
		Trx trxDelete=null;
		String deleteMsg="";
		
		try
		{
			trxDelete = Trx.get(Trx.createTrxName("WKfgTerrOfficerAssignmentDelete"), true);
			System.out.println("WKfgTerrOfficerAssignment.java=====trxDelete.getTrxName()::"+trxDelete.getTrxName());
			System.out.println("IsTransaction Active: "+trxDelete.isActive());		      	
			trxDelete.start();
	      	if(trxDelete.isActive())
			{
	      		X_T_CustomerAssignment supervisorAssignment = new X_T_CustomerAssignment(Env.getCtx(),supervisor_id,trxDelete.getTrxName());
				IsSave = supervisorAssignment.delete(true,trxDelete.getTrxName());
				if (IsSave == false)
				{
					IsCommit=false;
				}	    					
			}
	      	if (IsCommit == true)
			{
	      		trxDelete.commit();
	      		deleteMsg = "";
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				deleteMsg = "Transaction Rolled Back.Could not delete.";
				try{
					trxDelete.rollback();
				}
				catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
				}
			}			
		}
		catch(Exception e)
		{
			e.printStackTrace();
			deleteMsg = "Transaction Rolled Back.Could not delete.";
			try{
				trxDelete.rollback();
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());			
		}
		finally
		{
			if(trxDelete != null)
		     {
				trxDelete.close();
				trxDelete = null;
		     }
		}
		
		return deleteMsg;
	}
	//================= End delete sales target entry =============
	
//=================added by Shusmita on 16-11-15 for updating ===========

	
	private String update_supervisor( int supervisor_id,int terrOff_ID, Timestamp datefinish ) {
		
		Boolean IsSave = false;
		Boolean IsCommit = true;
		Trx trxUpdate=null;
		String updateMsg="";
		
		try
		{
			trxUpdate = Trx.get(Trx.createTrxName("WKfgTerrOfficerAssignmentUpdate"), true);
			System.out.println("WKfgTerrOfficerAssignment.java=====trxUpdate.getTrxName()::"+trxUpdate.getTrxName());
			System.out.println("IsTransaction Active: "+trxUpdate.isActive());		      	
			trxUpdate.start();
	      	if(trxUpdate.isActive())
			{
	      		X_T_CustomerAssignment supervisorAssignment = new X_T_CustomerAssignment(Env.getCtx(),supervisor_id,trxUpdate.getTrxName());
	      		//supervisorAssignment.setterrOfficer_ID(terrOff_ID);
	      		supervisorAssignment.setDateFinish(datefinish);
				IsSave = supervisorAssignment.save();
				if (IsSave == false)
				{
					IsCommit=false;
				}	    					
			}
	      	if (IsCommit == true)
			{
	      		trxUpdate.commit();
	      		updateMsg = "";
			}
			else
			{
				System.out.println(":========Transaction rollbacking start=============");
				updateMsg = "Transaction Rolled Back.Could not delete.";
				try{
					trxUpdate.rollback();
				}
				catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
				}
			}			
		}
		catch(Exception e)
		{
			e.printStackTrace();
			updateMsg = "Transaction Rolled Back.Could not delete.";
			try{
				trxUpdate.rollback();
			}
			catch (Exception e1) {
				System.out.println("trx Rollback Excep"+ e1.getMessage());
			}
			System.out.println("trx Rollback Excep"+ e.getMessage());			
		}
		finally
		{
			if(trxUpdate != null)
		     {
				trxUpdate.close();
				trxUpdate = null;
		     }
		}
		
		return updateMsg;
	}
	//================= End update =============

	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub
		//m_selectionList.clear();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
				if(selected == false)
				{
									
				}
			}
		}
		
		for (int i = 0; i < m_deleteList.size(); i++)
		{
			if (source == m_deleteList.get(i))
			{
				if(isSelectionSelected(source))
				{
					
					int loc =i;
					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Delete", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										saveList.remove(loc);
										customerList.remove(loc);
										addDisplay1();						
									}
									else{
										Checkbox cb=(Checkbox)m_deleteList.get(loc);
										cb.setSelected(false);
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
					
					
				}
			}
		}		
		
		for (int i = 0; i < m_assignedDeleteList.size(); i++)
		{
			if (source == m_assignedDeleteList.get(i))
			{
				if(isSelectionSelected(source))
				{
					int supervisor_id=(Integer)assignedTOList.get(i);
					/*if(getTargetEntry(supervisor_id)){
						FDialog.info(m_WindowNo, this, "Could not be removed . This territory Officer has already sales target entry.");
						Checkbox cb=(Checkbox)m_assignedDeleteList.get(i);
						cb.setSelected(false);
						return;
					}*/
					
					int loc= i;
					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Delete", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										String msg_delete=delete_supervisor(supervisor_id);
										if(msg_delete != ""){
											FDialog.info(m_WindowNo, form, msg_delete);
										}
										else{
											FDialog.info(m_WindowNo, form, "Deleted Successfully");
											assignedTOList.remove(loc);
											addAlreadyAssignedBPList1();
										}				
									}
									else{
										Checkbox cb=(Checkbox)m_assignedDeleteList.get(loc);
										cb.setSelected(false);
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
										
				}
			}
		}	
		
		//=================added by Shusmita on 16-11-15 for updating ===========

		for (int i = 0; i < m_assignedUpdateList.size(); i++)
		{
			if (source == m_assignedUpdateList.get(i))
			{
				if(isSelectionSelected(source))
				{
					int supervisor_id=(Integer)assignedTOList.get(i);
					int terrOff_ID = (Integer)((WSearchEditor)m_assignedBpList.get(i)).getValue();
					Timestamp datefinish = (Timestamp)((WDateEditor)m_assignedEndDateList.get(i)).getValue();
					X_T_CustomerAssignment sp= new X_T_CustomerAssignment(Env.getCtx(),supervisor_id,null);

					if(datefinish.before(sp.getDateStart())){
						FDialog.error(m_WindowNo, form, "Error", "Finish Date must be greater than start date.");
						Checkbox cb=(Checkbox)m_assignedUpdateList.get(i);
						cb.setSelected(false);
						return;	
					}
					
					if(isAlreadyAssigned_ED(terrOff_ID,datefinish,supervisor_id)){
						FDialog.error(m_WindowNo, form, "Error", "This customer is already assigned .");
						Checkbox cb=(Checkbox)m_assignedUpdateList.get(i);
						cb.setSelected(false);
						return;					
					}					
					
				
					int loc=i;
					try {
						FDialog.ask(m_WindowNo, form, "Do You Want to Update", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										String msg_update=update_supervisor(supervisor_id,terrOff_ID,datefinish);
										if(msg_update != ""){
											FDialog.info(m_WindowNo, form, msg_update);
										}
										else{
											FDialog.info(m_WindowNo, form, "Updated Successfully");
											addAlreadyAssignedBPList1();
										}				
									}
									else{
										Checkbox cb=(Checkbox)m_assignedUpdateList.get(loc);
										cb.setSelected(false);
									}
									
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
					
					
					
				}
			}
		}
	}
	
	private boolean getTargetEntry(int supervisor_id)
	{
		boolean Is_salesTarget=false;
		int salesTarget_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""+
					 " Select T_SalesTarget_ID from T_SalesTarget where T_SupervisorAssignment_ID="+supervisor_id;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				salesTarget_ID=rs.getInt(1);
				if(salesTarget_ID > 0){
					Is_salesTarget=true;
					break;
				}
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return Is_salesTarget;
	}
	
	
	//=====Shusmita on 14-01-2016
	private int getterrOffColumn_ID()
	{
		int columnID=0;
		String sql = ""+
					 " Select AD_Column_ID,columnname,b.tablename from AD_Column a,ad_table b where columnname = 'terrOfficer_ID'  and a.ad_table_id=b.ad_table_id";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				columnID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return columnID;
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
	

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	//==============2026-01-13 newly added shanzida
	private KeyNamePair[] getBusinessType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+" select Distinct T_BusinessType_id,Name from T_BusinessType where isactive='Y' "
				+" and ad_client_id = " +AD_Client_ID
				+" order by name" ;
		return DB.getKeyNamePairs(sql, true);		
	}
	private KeyNamePair[] getRegion(String BusinessType_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_SalesRegion_ID,name  FROM  C_SalesRegion  "
				+ " WHERE isSummary='Y' and  isActive='Y'and AD_Client_ID=" + AD_Client_ID + " and T_BusinessType_id = "+BusinessType_ID+" order by name";

		return DB.getKeyNamePairs(sql, true);
	}
}