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
 * @work- This form is for Supervisor assignment of KFG SalesTarget     *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 * 																		*
 * @2016-03-28 : changed by shusmita to add layercso-sm & fishcso_sm
 * @2025-05-21 : Changed by Shanzida to add Cattle 
 *  																	*
 * @version v 1.0      07-06-2015								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.KfgSupervisorAssignment;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MSalesRegion;
import org.compiere.model.MUser;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_T_SupervisorAssignment;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WKfgSupervisorAssignment extends KfgSupervisorAssignment implements IFormController,EventListener<Event> , ValueChangeListener 
{
	private static CLogger log = CLogger.getCLogger(WKfgSupervisorAssignment.class);
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	private Label SRLabel = new Label();
	private Listbox AsmField = new Listbox();
	private VerticalBox selectionPanel = new VerticalBox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectProd1 = new Groupbox();
	private Groupbox grpSelectProd2 = new Groupbox();
	int AD_User_ID = 0;
	ArrayList  BPList=new ArrayList();
	ArrayList  ALLBPList=new ArrayList();
	Row LeaveColRow=null;
	Panel EmpListPanel = new Panel();
	Panel ALLEmpListPanel = new Panel();
	Grid productLayout = new Grid();
	Grid ALLproductLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Rows ALLproductRows = ALLproductLayout.newRows();
	Row productRow=null;
	Row ALLproductRow=null;
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_selectionList1 = new ArrayList();
	Label BPName;
	Label ASName;
	private Button addBtn = new Button("Add");
	private Button rmvBtn = new Button("Remove");
	Panel addrmvpanel = new Panel();
	Trx trx = null;
	private String info="";
	ArrayList saveList = new ArrayList();
	
	private ArrayList BPList1 = new ArrayList();
	private ArrayList ALLBPList1 = new ArrayList();
	
	Label periodLabel=new Label("Period");
	private Listbox periodField = new Listbox();
	
	Label supervisorTypeLabel=new Label("Supervisor Type");
	private Listbox supervisorTypeField = new Listbox();
	
	private Label designationLabel = new Label("Designation ");
	private Listbox designationField = new Listbox();
	
	Label supervisorLabel=new Label("Supervisor");
	private Listbox supervisorField = new Listbox();
	
	//================Added by Shusmita on 18-01-2016 ========

	private WSearchEditor bpartnerSearch = null;

	int type_id=0;
	int supervisor_id=0;
	int C_Period_ID=0;	

	public WKfgSupervisorAssignment()
	{
		// TODO Auto-generated method stub
				Env.setContext(Env.getCtx(), m_WindowNo, "", "");
				try
				{
					confirmPanel = new ConfirmPanel(true);
					dynParameter();
					createSelectionPanel();
					form.appendChild(grpSelectionPanel);
					createMainPanel();
					form.appendChild(confirmPanel);
					form.setBorder("normal");
				
				}
				catch(Exception e)
				{
					log.log(Level.SEVERE, "", e);
				}
	}	
	
	
		
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private void createMainPanel ()
	{
		Caption caption = new Caption("All");
		grpSelectProd.setStyle("height:77%; width:44%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		grpSelectProd.appendChild(caption);
		grpSelectProd.setVisible(false);
		
		Caption caption2 = new Caption("Add/Remove");
		grpSelectProd2.setStyle("height:77%;width:10%; left:45%;position:absolute;overflow:auto");
		form.appendChild(grpSelectProd2);
		grpSelectProd2.appendChild(caption2);
		grpSelectProd2.setVisible(false);
		
		Caption caption1 = new Caption("Assigned");
		grpSelectProd1.setStyle("height:77%;width:40%; left:57%;position:absolute; overflow:auto");
		form.appendChild(grpSelectProd1);
		grpSelectProd1.appendChild(caption1);
		grpSelectProd1.setVisible(false);		
	}
		
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		//================Added by Shusmita on 18-01-2016 ========

		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
	}
	
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("ASO");
		caption.setStyle("font-weight: bold;color:#666699");
		grpSelectionPanel.setStyle("font-weight: bold;background:#ccffff;color:#666699");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
				
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
				
		parameterPanel.appendChild(parameterLayout);
		parameterPanel.setStyle("font-weight: bold;color:#666699");
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setWidth("80px");

		for (int i = 0; i < PeriodKeyNamePair.length; i++)
		{
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
			
		periodLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(periodLabel.rightAlign(),1);
		row1.appendCellChild(periodField,2);
		periodField.addEventListener(Events.ON_SELECT, this);
		
		KeyNamePair[] supervisorTypeKeyNamePair = null;
		supervisorTypeField.setRows(1);
		supervisorTypeField.setMold("select");

		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Regional Manager"));
		list.add(new KeyNamePair(2, "Sales Manager"));
		list.add(new KeyNamePair(3, "Layer CSO-RSM"));
		list.add(new KeyNamePair(4, "Fish CSO-RSM"));
		list.add(new KeyNamePair(5, "GM/DGM"));
		list.add(new KeyNamePair(6, "Layer CSO-SM"));
		list.add(new KeyNamePair(7, "Fish CSO-SM"));
		list.add(new KeyNamePair(8, "Fish CSO-GM"));
		list.add(new KeyNamePair(9, "Layer CSO-GM"));
		list.add(new KeyNamePair(10, "Cattle Feed CSO-RSM")); //added by shanzida 2025-05-19
		list.add(new KeyNamePair(11, "Cattle Feed CSO-SM"));  //added by shanzida 2025-05-20
		list.add(new KeyNamePair(12, "Cattle Feed CSO-GM"));
		

        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        supervisorTypeKeyNamePair=retValue;

		for (int i = 0; i < supervisorTypeKeyNamePair.length; i++)
		{
			supervisorTypeField.appendItem(supervisorTypeKeyNamePair[i].getName(), supervisorTypeKeyNamePair[i]);
		}		
		
		supervisorTypeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(supervisorTypeLabel.rightAlign(),1);
		row1.appendCellChild(supervisorTypeField,2);
		supervisorTypeField.addEventListener(Events.ON_SELECT, this);
		supervisorTypeField.setWidth("150px");
		
		//================blocked by Shusmita on 18-01-2016 ========
		
		/*designationLabel.setStyle("font-weight: bold;color:#666699");
		KeyNamePair[] designationKeyNamePair = getDesignation();
		designationField.setRows(1);
		designationField.setMold("select");
		designationField.setWidth("210px");

		for (int i = 0; i < designationKeyNamePair.length; i++)
		{
			designationField.appendItem(designationKeyNamePair[i].getName(), designationKeyNamePair[i]);
		}	
		row1.appendChild(designationLabel.rightAlign());
		designationField.setEnabled(true);
		row1.appendChild(designationField);
		designationField.addEventListener(Events.ON_SELECT, this);	

		//KeyNamePair[] supervisorKeyNamePair = getRsm();
		supervisorField.setRows(1);
		supervisorField.setMold("select");
		supervisorLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendChild(supervisorLabel.rightAlign());
		row1.appendChild(supervisorField);
		supervisorField.addEventListener(Events.ON_SELECT, this);
		supervisorField.setWidth("290px");*/
		
		//================Added by Shusmita on 18-01-2016 ========
		
		supervisorLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(supervisorLabel.rightAlign(),1);		
		row1.appendCellChild(bpartnerSearch.getComponent(),2);	
						
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.setStyle("font-weight: bold; background:#ccffff; color:#666699");
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}
	
	private ArrayList getBPList ()
	{
		ArrayList data1=new ArrayList();
		String sql = "";

		if(type_id == 1){
		sql = ""
			+" Select 	sa.terrofficer_id,sa.territory_id,sa.rsm_id,T_SupervisorAssignment_ID "
			+" from 	T_SupervisorAssignment sa "
			+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
			+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
			+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.rsm_id) "
			+" where sa.rsm_id ="+supervisor_id+" and C_Period_ID="+C_Period_ID
			;	
		}
		else if(type_id == 3){
		sql = ""
			+" Select 	sa.terrofficer_id,sa.territory_id,sa.layercso_id,T_SupervisorAssignment_ID "
			+" from 	T_SupervisorAssignment sa "
			+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
			+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
			+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.layercso_id) "
			+" where sa.layercso_id ="+supervisor_id +" and C_Period_ID="+C_Period_ID
			;	
		}
		else if(type_id == 4){
		sql = ""
			+" Select 	sa.terrofficer_id,sa.territory_id,sa.fishcso_id,T_SupervisorAssignment_ID "
			+" from 	T_SupervisorAssignment sa "
			+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
			+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
			+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.fishcso_id) "
			+" where sa.fishcso_id ="+supervisor_id +" and C_Period_ID="+C_Period_ID
			;	
		}
		//2025-05-20 added by shanzida
		else if(type_id == 10){
			sql = ""
				+" Select 	sa.terrofficer_id,sa.territory_id,sa.cattlecso_id,T_SupervisorAssignment_ID "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.cattlecso_id) "
				+" where sa.cattlecso_id ="+supervisor_id+" and C_Period_ID="+C_Period_ID
				;	
			}
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty=Env.ZERO;
			while (rs.next())
			{				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1)); 
				line.add(rs.getInt(2)); 
				line.add(rs.getInt(3)); 
				line.add(rs.getInt(4)); 
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		return data1;	
	}
	
	private ArrayList getRM_BPList ()
	{
		ArrayList data1=new ArrayList();
		String sql = "";

		if(type_id == 2){
			
			sql = ""
				+" Select distinct sa.rsm_id,sa.salesManager_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.rsm_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.salesManager_id) "
				+" where sa.salesManager_id ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				;
		}
		
		else if(type_id == 5){
			
			sql = ""
				+" Select distinct sa.salesManager_id,sa.gm_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.salesManager_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gm_id) "
				+" where sa.gm_id ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				;
		}
		else if(type_id == 7){
			
			sql = ""
				+" Select distinct sa.fishcso_id,sa.smfishcso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.fishcso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.smfishcso_id) "
				+" where sa.smfishcso_id ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				;
		}
		else if(type_id == 6){
			
			sql = ""
				+" Select distinct sa.layercso_id,sa.smlayercso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.layercso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.smlayercso_id) "
				+" where sa.smlayercso_id ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				+" and sa.layercso_id is not null"
				;
		}
		else if(type_id == 8){
			
			sql = ""
				+" Select distinct sa.smfishcso_id,sa.gmfishcso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.smfishcso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gmfishcso_id) "
				+" where sa.gmfishcso_id  ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				+" and sa.gmfishcso_id  is not null"
				;
		}
		
		else if(type_id == 9){
			
			sql = ""
				+" Select distinct sa.smlayercso_id,sa.gmlayercso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.smlayercso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gmlayercso_id) "
				+" where sa.gmlayercso_id  ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				+" and sa.smlayercso_id  is not null"
				;
		}
		//2025-05-20 added by shanzida
		else if(type_id == 11){
					
			sql = ""
				+" Select distinct sa.Cattlecso_id,sa.smCattlecso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.Cattlecso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.smCattlecso_id) "
				+" where sa.smCattlecso_id ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				;
		}
		else if(type_id == 12){
			
			sql = ""
				+" Select distinct sa.smCattlecso_id,sa.gmCattlecso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.smCattlecso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gmCattlecso_id) "
				+" where sa.gmCattlecso_id  ="+supervisor_id +" and C_Period_ID="+C_Period_ID
				+" and sa.gmCattlecso_id  is not null"
				;
		}
       //end 2025-05-20
				
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty=Env.ZERO;
			while (rs.next())
			{				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1)); 
				line.add(rs.getInt(2)); 
			//	line.add(rs.getInt(3)); 
			//	line.add(rs.getInt(4)); 
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		return data1;	
	}
	
	
	private ArrayList getRM_AllBP ()
	{
		ArrayList data1=new ArrayList();
		String sql = "";

		if(type_id == 2){
			
			sql = ""
				+" Select distinct sa.rsm_id,sa.salesManager_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.rsm_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.salesManager_id) "
				+" where C_Period_ID="+C_Period_ID 
				+"  and ( salesManager_id is null or salesManager_id = 0 or  salesManager_id  != "+supervisor_id+" )"
				;		
		}
		else if(type_id == 5){
			
			sql = ""
				+" Select distinct sa.salesManager_id,sa.gm_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.salesManager_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gm_id) "
				+" where C_Period_ID="+C_Period_ID 
				+"  and ( gm_id is null or gm_id = 0 or  gm_id  != "+supervisor_id+" )"
				;
		}
		else if(type_id == 7){
			
			sql = ""
				+" Select distinct sa.fishcso_id,sa.smfishcso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.fishcso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.smfishcso_id) "
				+" where C_Period_ID="+C_Period_ID 
				+"  and ( smfishcso_id is null or smfishcso_id = 0 or  smfishcso_id  != "+supervisor_id+" )" 
				+" and sa.fishcso_id is not null"
				;
		}
		else if(type_id == 6){
	
			sql = ""
				//+" Select distinct sa.rsm_id,sa.smlayercso_id "
				+" Select distinct sa.layercso_id,sa.smlayercso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.layercso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.smlayercso_id) "
				+" where C_Period_ID="+C_Period_ID 
				+" and ( smlayercso_id is null or smlayercso_id = 0 or  smlayercso_id  != "+supervisor_id+" )" 
				+" and sa.layercso_id is not null"
				;
		}
		else if(type_id == 8){
			
			sql = ""
				//+" Select distinct sa.rsm_id,sa.smlayercso_id "
				+" Select distinct sa.smfishcso_id,sa.gmfishcso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.smfishcso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gmfishcso_id) "
				+" where C_Period_ID="+C_Period_ID 
				+" and ( gmfishcso_id is null or gmfishcso_id = 0 or  gmfishcso_id  != "+supervisor_id+" )" 
				+" and sa.smfishcso_id is not null"
				;
		}
		else if(type_id == 9){
			
			sql = ""
				//+" Select distinct sa.rsm_id,sa.smlayercso_id "
				+" Select distinct sa.smlayercso_id,sa.gmlayercso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.smlayercso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gmlayercso_id) "
				+" where C_Period_ID="+C_Period_ID 
				+" and ( gmlayercso_id is null or gmlayercso_id = 0 or  gmlayercso_id  != "+supervisor_id+" )" 
				+" and sa.smlayercso_id is not null"
				;
		}
		//2025-05-20 added by shanzida
		
		else if(type_id == 11){
			
			sql = ""
				+" Select distinct sa.Cattlecso_id,sa.smCattlecso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.Cattlecso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.smCattlecso_id) "
				+" where C_Period_ID="+C_Period_ID 
				+"  and ( smCattlecso_id is null or smCattlecso_id = 0 or  smCattlecso_id  != "+supervisor_id+" )" 
				+" and sa.Cattlecso_id is not null"
				;
		}
		else if(type_id == 12){
			
			sql = ""
				+" Select distinct sa.smCattlecso_id,sa.gmCattlecso_id "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.smCattlecso_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner sm on (sm.C_BPartner_ID=sa.gmCattlecso_id) "
				+" where C_Period_ID="+C_Period_ID 
				+" and ( gmCattlecso_id is null or gmCattlecso_id = 0 or  gmCattlecso_id  != "+supervisor_id+" )" 
				+" and sa.smCattlecso_id is not null"
				;
		}
		
		//end 2025-05-20
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty=Env.ZERO;
			while (rs.next())
			{				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1)); 
				line.add(rs.getInt(2)); 
				//line.add(rs.getInt(3)); 
				//line.add(rs.getInt(4)); 
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		return data1;	
	}
	
	private ArrayList getAllBP ()
	{
		ArrayList data1=new ArrayList();
		String sql = "";

		if(type_id == 1){
			sql = ""
				+" Select 	sa.terrofficer_id,sa.territory_id,sa.rsm_id,T_SupervisorAssignment_ID,sr.name,so.name,st.name "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.rsm_id) "
				+" left join AD_Org so on (sa.salesOffice_ID=so.AD_Org_ID) " 
				+" left join C_SalesRegion st on (st.C_SalesRegion_ID=sa.region_id) "
				+" where C_Period_ID="+C_Period_ID 
				+"  and ( rsm_id is null or rsm_id = 0 or  rsm_id  != "+supervisor_id+" )"
				+" order by st.name,so.name,sr.name "

				;	
			}
			else if(type_id == 3){
			sql = ""
				+" Select 	sa.terrofficer_id,sa.territory_id,sa.layercso_id,T_SupervisorAssignment_ID,sr.name,so.name,st.name "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.layercso_id) "
				+" left join AD_Org so on (sa.salesOffice_ID=so.AD_Org_ID) " 
				+" left join C_SalesRegion st on (st.C_SalesRegion_ID=sa.region_id) "
				+" where C_Period_ID="+C_Period_ID 
				+" and ( sa.layercso_id is null or sa.layercso_id = 0 or  sa.layercso_id  != "+supervisor_id+" )"
				+" order by st.name,so.name,sr.name "
				;	
			}
			else if(type_id == 4){
			sql = ""
				+" Select 	sa.terrofficer_id,sa.territory_id,sa.fishcso_id,T_SupervisorAssignment_ID,sr.name,so.name,st.name "
				+" from 	T_SupervisorAssignment sa "
				+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
				+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
				+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.fishcso_id) "
				+" left join AD_Org so on (sa.salesOffice_ID=so.AD_Org_ID) " 
				+" left join C_SalesRegion st on (st.C_SalesRegion_ID=sa.region_id) "
				+" where C_Period_ID="+C_Period_ID 
				+" and ( sa.fishcso_id is null or sa.fishcso_id = 0 or  sa.fishcso_id  != "+supervisor_id+" )"
				+" order by st.name,so.name,sr.name "
				;	
			}
		//2025-05-20 added by shanzida
			else if(type_id == 10){
				sql = ""
					+" Select 	sa.terrofficer_id,sa.territory_id,sa.Cattlecso_id,T_SupervisorAssignment_ID,sr.name,so.name,st.name "
					+" from 	T_SupervisorAssignment sa "
					+" join C_BPartner bp on (bp.C_BPartner_ID=sa.terrofficer_id) "
					+" join C_SalesRegion sr on (sr.C_SalesRegion_ID=sa.territory_id) "
					+" left join C_BPartner rsm on (rsm.C_BPartner_ID=sa.Cattlecso_id) "
					+" left join AD_Org so on (sa.salesOffice_ID=so.AD_Org_ID) " 
					+" left join C_SalesRegion st on (st.C_SalesRegion_ID=sa.region_id) "
					+" where C_Period_ID="+C_Period_ID 
					+" and ( sa.Cattlecso_id is null or sa.Cattlecso_id = 0 or  sa.Cattlecso_id  != "+supervisor_id+" )"
					+" order by st.name,so.name,sr.name "
					;	
		}
		//end 2025-05-20
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty=Env.ZERO;
			while (rs.next())
			{				
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1)); 
				line.add(rs.getInt(2)); 
				line.add(rs.getInt(3)); 
				line.add(rs.getInt(4)); 
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		return data1;	
	}
			
	private KeyNamePair[] getALLBPList (int hr_job_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = ""
			+"select cbp.C_BPartner_ID,cbp.value ||'-'||cbp.name  as name,job.value " 
			+" from "				
			+" hr_employee  as emp "
			+" join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID)"
			+" join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
			+" join c_bpartner as cbp on (cbp.c_bpartner_id = emp.c_bpartner_id )"
			+" where dept.value='Sales' and emp.hr_job_id="+hr_job_id  // and job.name like '%Sales Officer%'
			+" and cbp.isactive = (case when (Select servicedate from HR_History hstry where HR_Employee_ID = emp.HR_Employee_ID and type='R' and hstry.status='RN' and emp.isactive !='Y') is null "
			+"		  					then 'Y' else (Select case when (CURRENT_DATE <= (date_trunc('Day', hstry.servicedate) + INTERVAL '24 MONTH')::date) then 'N' end "  // removed by Shusmita on 26-01-2015 'extract(year from hstry.servicedate) = extract(year from CURRENT_DATE )' 
			+"			  from HR_History hstry where HR_Employee_ID = emp.HR_Employee_ID and type='R' and hstry.status='RN' and emp.isactive !='Y') end )"
			+" and emp.ad_client_id = " +AD_Client_ID
			+" order by cbp.name" ;
		
		return DB.getKeyNamePairs(sql, true);
		
	}
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if(source == periodField)
		{
			C_Period_ID=0;
			ListItem listPeriod = periodField.getSelectedItem();
			Object periodFieldValue =null;
			KeyNamePair periodFieldKeyNamePair = null;	

			if (listPeriod != null)
			{
				periodFieldKeyNamePair = (KeyNamePair)listPeriod.getValue();
				periodFieldValue= periodFieldKeyNamePair.getKey();
				C_Period_ID=Integer.valueOf( periodFieldValue+"").intValue();	
				
			}
			//==Added by shusmita on 2021-04-20
			/*MPeriod pr= new MPeriod (Env.getCtx(),C_Period_ID,null);
    		
    		if(getProcessedPeriod(C_Period_ID) > 0) {
    			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period to : "+pr.getName()+". Data can not be changed."
    					+ " Please select another period.");  
    			C_Period_ID=0;
    			periodField.setValue(null);
				return;
    		}*/
    		//====End
			if(type_id > 0){
				addBPList(); 	//=================== For geting already assigned TO/RSM
				displaypart();  //============ For add/remove btn
				addALLBPList(); //====== For all unassigned TO/RSM of this SM/RSM
			}
		}
		else if(source == supervisorTypeField )
		{
			ListItem listsupervisorType = supervisorTypeField.getSelectedItem();
			Object supervisorTypeFieldvalue =null;
			KeyNamePair supervisorTypeKeyNamePair = null;
			type_id=0;

			if (listsupervisorType != null)
			{
				supervisorTypeKeyNamePair = (KeyNamePair)listsupervisorType.getValue();
				supervisorTypeFieldvalue= supervisorTypeKeyNamePair.getKey();
				type_id=Integer.valueOf( supervisorTypeFieldvalue+"").intValue();		
			}	
			
			addBPList(); 	//=================== For geting already assigned TO/RSM
			displaypart();  //============ For add/remove btn
			addALLBPList(); //====== For all unassigned TO/RSM of this SM/RSM
		}
		
		else if(source == designationField )
		{
			ListItem listdesignation = designationField.getSelectedItem();
			Object designationFieldvalue =null;
			KeyNamePair designationFieldKeyNamePair = null;
			supervisorField.removeAllItems();
			supervisor_id=0;

			if (listdesignation != null)
			{
				designationFieldKeyNamePair = (KeyNamePair)listdesignation.getValue();
				designationFieldvalue= designationFieldKeyNamePair.getKey();
				int hr_job_id=Integer.valueOf( designationFieldvalue+"").intValue();
				if (hr_job_id > 0)
				{
					KeyNamePair[] supervisorKeyNamePair = getALLBPList(hr_job_id);

					for (int i = 0; i < supervisorKeyNamePair.length; i++)
					{
						supervisorField.appendItem(supervisorKeyNamePair[i].getName(),supervisorKeyNamePair[i]);	
					}
					
					addBPList(); 	//=================== For geting already assigned TO/RSM
					displaypart();  //============ For add/remove btn
					addALLBPList(); //====== For all unassigned TO/RSM of this SM/RSM
					
				}
			}	
		}
		
		else if(source == supervisorField )
		{
			ListItem listsupervisor = supervisorField.getSelectedItem();
			Object supervisorFieldvalue =null;
			KeyNamePair supervisorFieldKeyNamePair = null;
			supervisor_id=0;
			
			if (listsupervisor != null)
			{
				supervisorFieldKeyNamePair = (KeyNamePair)listsupervisor.getValue();
				supervisorFieldvalue= supervisorFieldKeyNamePair.getKey();
				supervisor_id=Integer.valueOf( supervisorFieldvalue+"").intValue();
				if (supervisor_id > 0)
				{
					if(type_id <= 0){
						FDialog.error(m_WindowNo, form, "","Please Select Supervisor Type.");
						return;
					}
					else{
						addBPList(); 	//=================== For geting already assigned TO/RSM
						displaypart();  //============ For add/remove btn
						addALLBPList(); //====== For all unassigned TO/RSM of this SM/RSM
					}
				}
			}	
		}
		
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//enableOK();
		}
		if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		if(source == addBtn){
			addBtnpanel();
		}
		if(source == rmvBtn){
			rmvBtnpanel();
		}
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{			
			isCheck();
		}
	}
	
private int getProcessedPeriod (int periodID){
		
		int period_ID=0;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
		
		String sql = "Select C_Period_ID from C_Period pr "
				+ "where pr.C_Period_ID="+periodID
				+ " and exists(select 1 from t_bp_incentive inc where inc.c_period_id = "+periodID+") ";

				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				period_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return period_ID;
	}
	
	private void isCheck()
	{
		//====Added by Shusmita on 2021-04-20 to check the incentive processed for selected period or not
		/*if(getProcessedPeriod(C_Period_ID) > 0) {
			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period. Data can not be changed."
					+ " Please select another period.");
			return;
		}*/
		//====End
		
		if(type_id <= 0){
			FDialog.error(m_WindowNo, form, "","Please Select Supervisor Type.");
			return;
		}
		
		if(supervisor_id <= 0){
			FDialog.error(m_WindowNo, form, "","Please Select RM/SM of the Region.");
			return;
		}
		
		if(saveList.size() > 0)
		{
			String supLabelName="";
			if(type_id == 1)
				supLabelName = "RSM";
			else if(type_id == 2)
				supLabelName = "SM ";
			else if(type_id == 3)
				supLabelName = "LayerCSO-RSM";
			else if(type_id == 4)
				supLabelName = "FishCSO-RSM";
			else if(type_id == 5)
				supLabelName = "GM";
			else if(type_id == 6)
				supLabelName ="LayerCSO-SM";
			else if(type_id == 7)
				supLabelName = "FishCSO-SM";
			else if(type_id == 8)
				supLabelName = "FishCSO-GM";
			else if(type_id == 9)
				supLabelName = "LayerCSO-GM";
			//2025-05-20 
			else if(type_id == 10)
				supLabelName = "CattleCSO-RSM";
			else if(type_id == 11)
				supLabelName = "CattleCSO-SM";
			else if(type_id == 12)
				supLabelName = "CattleCSO-GM";
			
			MBPartner rm=new MBPartner(Env.getCtx(),supervisor_id,null);
			
			//====Added by Shusmita on 2021-06-07 to check the incentive processed for selected period or not

			if(type_id != 2 && type_id != 5 && type_id != 6 && type_id != 7
      				&& type_id != 8 && type_id != 9
      				&& type_id != 11 && type_id != 12){ //2025-05-20 
      			
	      		for(int j =0 ;j<saveList.size();j++)
				{
					Vector productLine=(Vector)saveList.get(j);						
					int bp_ID = ((Integer)productLine.get(0));
					int territory_id=(Integer)productLine.get(1);
					int rsm_id=(Integer)productLine.get(2);
					int t_supervisor_id=(Integer)productLine.get(3);
					
					X_T_SupervisorAssignment sa = new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,null);
		    		MPeriod pr= new MPeriod (Env.getCtx(),sa.getC_Period_ID(),null);
					MSalesRegion trr=new MSalesRegion(Env.getCtx(), sa.getterritory_ID(), null)	;
		    		
		    		if(!trr.getName().startsWith("FZ") && getProcessedPeriod(sa.getC_Period_ID()) > 0) {
						FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period. "
								+ "Data can not be changed."
								+ " Please select another period.");
						return;
					}
			
				}
      		}
      		else{
      			for(int j =0 ;j<saveList.size();j++)
				{
					Vector productLine=(Vector)saveList.get(j);						
					int bp_ID = ((Integer)productLine.get(0));
					int territory_id=(Integer)productLine.get(1);
					int rsm_id=(Integer)productLine.get(2);
					int t_supervisor_id1=(Integer)productLine.get(3);
	
					
					ArrayList rsmSaveList=getRSMSaveList(bp_ID);
					
					for(int k =0 ;k<rsmSaveList.size();k++)
					{
						int t_supervisor_id=(Integer)rsmSaveList.get(k);
						
						X_T_SupervisorAssignment sa = new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,null);
			    		MPeriod pr= new MPeriod (Env.getCtx(),sa.getC_Period_ID(),null);
						MSalesRegion trr=new MSalesRegion(Env.getCtx(), sa.getterritory_ID(), null)	;
			    		
			    		if(!trr.getName().startsWith("FZ") && getProcessedPeriod(sa.getC_Period_ID()) > 0) {
							FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period. "
									+ "Data can not be changed."
									+ " Please select another period.");
							return;
						}
					}
				}
      		}
      		//===End	

			boolean isAddedOrRemoved=false;
			String givenMovementList_msg = givenMovementList_msg="<b><font size=2>Confirm "+supLabelName+" Assignment.</font></b>";
			
			givenMovementList_msg = givenMovementList_msg
					+ "<br>"
					+ "<table border='1'>"
					+ "<tr>"
					+ "<td BGCOLOR='#339999'><font size=1>"+supLabelName+" </font></td>"
					+ "<td BGCOLOR='#339999' ><font size=1>"+rm.getName()+"</font></td>"
					+ "</tr><tr>"
					+ "<td BGCOLOR='#87AFC7'><font size=1>Added/Removed</font></td>"
					+ "<td BGCOLOR='#87AFC7'  colspan='5'><font size=1>Assigned TrrOfficer</font></td>"
					+ "</tr>";
			for(int i=0;i<saveList.size();i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				
				int bp_ID = ((Integer)productLine.get(0));
				int territory_id=(Integer)productLine.get(1);
				int rsm_id=(Integer)productLine.get(2);
				int t_supervisor_id=(Integer)productLine.get(3);
				String status = (String) productLine.get(4);

				MBPartner dist=new MBPartner(Env.getCtx(),bp_ID,null);
				
				

				if(status.equals("a")){
					status="Added";
					isAddedOrRemoved = true;
				}
				else{
					if(status.equals("r")){
						isAddedOrRemoved = true;
						status="Removed";
					}
				}
				if(status.equals("Added") || status.equals("Removed")){
					givenMovementList_msg = givenMovementList_msg
					+ "<tr>"
					+ "<td BGCOLOR='#C0C0C0'  ><font size=1>"+status+"</font></td>"
					+ "<td BGCOLOR='#C0C0C0' colspan='5'><font size=1>"+dist.getValue()+"-"+dist.getName()+"</font></td>"
					+ "</tr>";
				}
			}
			if(!isAddedOrRemoved){
				FDialog.info(m_WindowNo, form, "Message","No Changes has been made");
				return;
			}
			givenMovementList_msg = givenMovementList_msg + "</table><table>";
			
			try {
				FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
					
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
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
			
			
			
		}
		else
		{
			FDialog.info(m_WindowNo, form, "Message","No Changes has been made");
			return;
		}		
	}
	
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		
		//================Added by Shusmita on 18-01-2016 ========
		
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();
		Object value = e.getNewValue();
		
		if (name.equals("C_BPartner_ID"))
		{
			supervisor_id=0;
			
			if(value !=null)
			{
				bpartnerSearch.setValue(value);
				supervisor_id = ((Integer)value).intValue();								
		
				if (supervisor_id > 0)
				{
					if(type_id <= 0){
						FDialog.error(m_WindowNo, form, "","Please Select Supervisor Type.");
						return;
					}
					else{
						addBPList(); 	//=================== For geting already assigned TO/RSM
						displaypart();  //============ For add/remove btn
						addALLBPList(); //====== For all unassigned TO/RSM of this SM/RSM
					}
				}							
			}
			else{
				
				bpartnerSearch.setValue(null);
			}
		}
		
	}
		
	private void addBtnpanel(){
		
		addisCheck();
		ArrayList rmvlist = new ArrayList();
		
		if(rmvlist != null)
			rmvlist.clear();
		System.out.println("size" +ALLBPList1.size());
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				
				Vector productLine=(Vector)ALLBPList1.get(i);
				
				int bp_ID=(Integer)productLine.get(0);
				int territory_id=(Integer)productLine.get(1);
				int rsm_id=(Integer)productLine.get(2);
				int t_supervisor_id=(Integer)productLine.get(3);
				
				addDisplay(bp_ID,territory_id,rsm_id,t_supervisor_id);
				rmvlist.add(i);
				
				for(int j =0 ;j<saveList.size();j++)
				{
					Vector product=(Vector)saveList.get(j);
					int bp_ID1 = (Integer) product.get(0);
					int t_supervisor_id1 = (Integer) product.get(3);

					if(t_supervisor_id == t_supervisor_id1 && bp_ID == bp_ID1)
					{
						saveList.remove(j);
					}
				}
				
				Vector<Object> line = new Vector<Object>();
				line.add(bp_ID);
				line.add(territory_id);
				line.add(rsm_id);
				line.add(t_supervisor_id);
				line.add("a");
				if(rsm_id != supervisor_id)
					saveList.add(line);
				//saveList.add(line);
			}			
		}
		for(int j = 0; j < rmvlist.size(); j++)
		{
			 System.out.println(rmvlist.get(j));
			 int index = (Integer) rmvlist.get(j)-j;
			 ALLBPList1.remove(index);
		}
		System.out.println("size1" +ALLBPList1.size());
		addALLBPList1(0);		
	}
	
	private void rmvBtnpanel(){
		
		rmvisCheck();
		ArrayList rmvlist1 = new ArrayList();
		
		if(rmvlist1 != null)
			rmvlist1.clear();
		
		for (int i = 0; i < m_selectionList1.size(); i++)
		{
			if (isSelectionSelected(m_selectionList1.get(i)))
			{
				Vector productLine=(Vector)BPList1.get(i);
				
				int bp_ID = ((Integer)productLine.get(0));
				int territory_id=(Integer)productLine.get(1);
				int rsm_id=(Integer)productLine.get(2);
				int t_supervisor_id=(Integer)productLine.get(3);
				
				ALLaddDisplay(bp_ID,territory_id,rsm_id,t_supervisor_id);
				rmvlist1.add(i);
				int salesTarget_id=0;

				for(int j =0 ;j<saveList.size();j++)
				{
					Vector product=(Vector)saveList.get(j);
					
					int bp_ID1 = (Integer) product.get(0);
					salesTarget_id=(Integer)product.get(2);
					int t_supervisor_id1 = (Integer) product.get(3);

					if(t_supervisor_id == t_supervisor_id1 && bp_ID == bp_ID1)
					{
						saveList.remove(j);
					}
				}
				
				Vector<Object> line = new Vector<Object>();
				line.add(bp_ID);
				line.add(territory_id);
				line.add(rsm_id);
				line.add(t_supervisor_id);
				line.add("r");
				if(rsm_id == supervisor_id)
					saveList.add(line);

			}			
		}
		
		for(int j = 0; j < rmvlist1.size(); j++)
		{
			 System.out.println(rmvlist1.get(j));
			 int index = (Integer) rmvlist1.get(j)-j;
			 BPList1.remove(index);	
		}
		
		addBPList1();
	}
	
	
	
	private void addisCheck()
	{
		boolean isAtLeastOneSelected=false;
		
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				isAtLeastOneSelected=true;
			}
		}
		
		if(!isAtLeastOneSelected)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected to add.Please select the record.");
			return;
		}	
	}
	
	
	private void rmvisCheck()
	{
		boolean isAtLeastOneSelected1=false;
		
		for (int i = 0; i < m_selectionList1.size(); i++)
		{
			if (isSelectionSelected(m_selectionList1.get(i)))
			{
				isAtLeastOneSelected1=true;
			}
		}
		
		if(!isAtLeastOneSelected1)
		{
			FDialog.error(m_WindowNo, form, "Error", "No record has been selected to remove.Please select the record.");
			return;
		}
	}
	
	
	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
			}
		}		
	}
	

	//=================== For geting already assigned ASO of this ASM in this period ===============
	public void  addBPList()
	{
		
		if(saveList.size()!=0)
		{
			saveList.clear();
		}
		
		if(BPList1.size() !=0)
		{
			BPList1.clear();
		}
		
		if(m_selectionList1.size() != 0)
		{
			m_selectionList1.clear();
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
		
		if(type_id > 0 ){
			LeaveColRow = productRows.newRow();
			
			Label t=new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,1);
			
			if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8
					&& type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
				t=new Label("TerrOfficer ");
			else{
				//if(type_id == 2 || type_id == 6  || type_id == 7  ){ /*closed by priyanka*/
				
				
				if(type_id == 9)
				{
					t=new Label("LayerCSO-SM");
				}
				else if(type_id == 8)
				{
					t=new Label("FishCSO-SM");
				}
				else if(type_id == 7)
				{
					t=new Label("FishCSO-RSM");
				}
				else if(type_id == 2 ){
					t=new Label("RegionalManager");
				}
				else if(type_id == 6 )
				{
					t=new Label("Layer CSO-RSM");
				}
				else if(type_id == 12)
				{
					t=new Label("CattleCSO-SM");
				}
				else if(type_id == 11)
				{
					t=new Label("CattleCSO-RSM");
				}
				else
					t=new Label("SalesManager");
			}	
			
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8
					&& type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
			{
				t=new Label("Territory");
				t.setStyle("font-weight: bold;color:#666699");
				LeaveColRow.appendCellChild(t,2);
			}
			
			grpSelectProd1.setVisible(true);
			
			grpSelectProd1.appendChild(EmpListPanel);
			EmpListPanel.setStyle("height:92%; width:88%; left:5%;  position:absolute; overflow:auto");
			EmpListPanel.appendChild(productLayout);
			confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:90%; overflow:auto");
		
			if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8
					 && type_id != 9  && type_id != 11 && type_id != 12) //2025-05-20
				BPList = getBPList();
			else
				BPList = getRM_BPList();
			
			if(BPList.size() > 0 && supervisor_id > 0)
			{
				for(int i = 0;i< BPList.size();i++)
				{
					Vector productLine=(Vector)BPList.get(i);
					
					if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7
							&& type_id != 8 && type_id != 9  && type_id != 11 && type_id != 12) //2025-05-20
					{
						int territoryOfficer_id = (Integer)productLine.get(0);
						int territory_id=(Integer)productLine.get(1);
						int rsm_id=(Integer)productLine.get(2);
						int t_supervisor_id=(Integer)productLine.get(3);
		
						addDisplay(territoryOfficer_id,territory_id,rsm_id,t_supervisor_id);	
					}
					else{
						int rsm_id = (Integer)productLine.get(0);
						int sm_id=(Integer)productLine.get(1);
		
						addDisplay(rsm_id,0,sm_id,0);	
					}
				}
			}	
		}
	}
	
	
	public void  addBPList1()
	{
		if(m_selectionList1.size() != 0)
		{
			m_selectionList1.clear();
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
		
		LeaveColRow = productRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,1);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8
				&& type_id != 9  && type_id != 11 && type_id != 12) //2025-05-20
			t=new Label("TerrOfficer ");
		else{
			//if(type_id == 2 || type_id == 6  || type_id == 7  ){ /*closed by priyanka*/
			if(type_id == 9)
			{
				t=new Label("LayerCSO-SM");
				
			}
			else if(type_id == 8)
			{
				t=new Label("FishCSO-SM");
				
			}
			else if(type_id == 7)
			{
				t=new Label("FishCSO-RSM");
				
			}
			else if(type_id == 6 )
			{
				t=new Label("Layer CSO-RSM");
			}
			else if(type_id == 12)
			{
				t=new Label("CattleCSO-SM");
				
			}
			else if(type_id == 11)
			{
				t=new Label("CattleCSO-RSM");
				
			}
			else if(type_id == 2 ||  type_id == 7  ){  //2025-05-20 
				t=new Label("RegionalManager");
			}
						
			else
				t=new Label("SalesManager");
		}
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8
				&& type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
		{
			t=new Label("Territory");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
		}
		
		grpSelectProd1.setVisible(true);
		
		grpSelectProd1.appendChild(EmpListPanel);
		EmpListPanel.setStyle("height:92%; width:88%; left:5%;  position:absolute; overflow:auto");
		EmpListPanel.appendChild(productLayout);
		confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:88.5%; overflow:auto");

		for(int i = 0;i< BPList1.size();i++)
		{
			Vector productLine=(Vector)BPList1.get(i);
	
			int territoryOfficer_id = (Integer)productLine.get(0);
			int territory_id=(Integer)productLine.get(1);
			int rsm_id=(Integer)productLine.get(2);
			
			addDisplay1(territoryOfficer_id,territory_id,rsm_id);
			
		}
		
	}

	
	private void displaypart()
	{
		String tooltiptext="Add The Business Partner .";
		addBtn.setTooltiptext(tooltiptext);
		addBtn.addEventListener(Events.ON_CLICK, this);
		addBtn.setStyle("height: 20px; width:100px; left:01px");
		addBtn.setImage(ThemeManager.getThemeResource("images/Detail16.png"));
		grpSelectProd2.setVisible(true);
		grpSelectProd2.appendChild(addBtn);
				
		String tooltiptext1="Remove The Business Partner .";
		rmvBtn.setTooltiptext(tooltiptext1);
		rmvBtn.addEventListener(Events.ON_CLICK, this);
		rmvBtn.setStyle("height: 20px; width:100px; top:93.5%; left:01px");
		rmvBtn.setImage(ThemeManager.getThemeResource("images/Parent16.png"));
		grpSelectProd2.setVisible(true);
		grpSelectProd2.appendChild(rmvBtn);				
		
	}
	
	public void  addALLBPList()
	{
		
		if(saveList.size()!=0)
		{
			saveList.clear();
		}
				
		if(ALLBPList1.size()!=0)
		{
			ALLBPList1.clear();
		}
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}		
		
		if(ALLEmpListPanel !=null)
		{
			ALLEmpListPanel.getChildren().clear();
		}

		if(ALLproductRow != null)
		{
			ALLproductRow.getChildren().clear();
		}
		
		if(ALLproductRows !=null)
		{
			ALLproductRows.getChildren().clear();
		}

		if(type_id > 0)
		{
			LeaveColRow = ALLproductRows.newRow();
			
			Label t=new Label("Select");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,1);
			
			if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8
					&& type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
				t=new Label("TerritoryOfficer");
			else{
				
				
				if(type_id == 9)
				{
					t=new Label("LayerCSO-SM");
					
				}
				else if(type_id == 8)
				{
					t=new Label("FishCSO-SM");
					
				}
				else if(type_id == 7)
				{
					t=new Label("FishCSO-RSM");
					
				}
				else if(type_id == 6)
				{
					t=new Label("Layer CSO-RSM");
				}
				else if(type_id == 12)
				{
					t=new Label("CattleCSO-SM");
					
				}
				else if(type_id == 11)
				{
					t=new Label("CattleCSO-RSM");
					
				}
				else if(type_id == 2 ) //|| type_id != 7
				{
					t=new Label("RegionalManager");
				}
				else
					t=new Label("SalesManager");
			}
	
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
			
			if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7   && type_id != 8
					 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
			{
				t=new Label("Territory ");
				t.setStyle("font-weight: bold;color:#666699");
				LeaveColRow.appendCellChild(t,2);
			}
			
			if(type_id == 1)
				t=new Label("RSM ");
			else if(type_id == 2)
				t=new Label("SM ");
			else if(type_id == 3)
				t=new Label("LayerCSO-RSM");
			else if(type_id == 4)
				t=new Label("FishCSO-RSM");
			else if(type_id == 5)
				t=new Label("GM/DGM");
			else if(type_id == 6)
				t=new Label("LayerCSO-SM");
			else if(type_id == 7)
				t=new Label("FishCSO-SM");
			else if(type_id == 8)
				t=new Label("FishCSO-GM");
			else if(type_id == 9)
				t=new Label("LayerCSO-GM");
			//2025-05-20
			else if(type_id == 10)
				t=new Label("CattleCSO-RSM");
			else if(type_id == 11)
				t=new Label("CattleCSO-SM");
			else if(type_id == 12)
				t=new Label("CattleCSO-GM");
			
			//t=new Label("RSM ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
	
			grpSelectProd.setVisible(true);
	
			grpSelectProd.appendChild(ALLEmpListPanel);
			ALLEmpListPanel.appendChild(ALLproductLayout);
			ALLEmpListPanel.setAlign("top:93.5%");
			ALLEmpListPanel.setStyle("height:89%;width:98%;left:0%;position:absolute;overflow:auto");	
		
			if(type_id != 2 && type_id != 5  && type_id != 6  && type_id != 7 && type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
				ALLBPList = getAllBP();
			else
				ALLBPList = getRM_AllBP();;
			
			if(ALLBPList != null &&ALLBPList.size() > 0 && supervisor_id > 0)
			{				
				for(int i = 0;i< ALLBPList.size();i++)
				{
					Vector bpline=(Vector)ALLBPList.get(i);
					
					if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
						{
						int territoryOfficer_id=(Integer)bpline.get(0);
						int territory_id=(Integer)bpline.get(1);
						int rsm_id=(Integer)bpline.get(2);
						int t_supervisor_id= (Integer)bpline.get(3);
						
						ALLaddDisplay(territoryOfficer_id,territory_id,rsm_id,t_supervisor_id);		
					}
					else{
						int rsm_id=(Integer)bpline.get(0);
						int sm_id=(Integer)bpline.get(1);
						
						ALLaddDisplay(rsm_id,0,sm_id,0);		
					}	
				}				
			}
		}
	}

	public void  addALLBPList1(int User_ID)
	{
		
		if(m_selectionList.size() != 0)
		{
			m_selectionList.clear();
		}		
		if(ALLEmpListPanel !=null)
		{
			ALLEmpListPanel.getChildren().clear();
		}
		if(ALLproductRow != null)
		{
			ALLproductRow.getChildren().clear();
		}		
		if(ALLproductRows !=null)
		{
			ALLproductRows.getChildren().clear();
		}		
		
		LeaveColRow = ALLproductRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,1);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7
				&& type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
			t=new Label("TerritoryOfficer");
		else{
			
			
			if(type_id == 9)
			{
				t=new Label("LayerCSO-SM");
				
			}
			else if(type_id == 8)
			{
				t=new Label("FishCSO-SM");
				
			}
			else if(type_id == 7)
			{
				t=new Label("FishCSO-RSM");
				
			}
			else if(type_id == 6)
			{
				t=new Label("Layer CSO-RSM");
			}
			else if(type_id == 12)
			{
				t=new Label("CattleCSO-SM");
				
			}
			else if(type_id == 11)
			{
				t=new Label("CattleCSO-RSM");
				
			}
			else if(type_id == 2 ) //|| type_id != 6  || type_id != 7
			{
				t=new Label("RegionalManager");
				
			}
				
			else
				t=new Label("SalesManager");
		}
		
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7
				&& type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20)
		{
			t=new Label("Territory ");
			t.setStyle("font-weight: bold;color:#666699");
			LeaveColRow.appendCellChild(t,2);
		}
		
		if(type_id == 1)
			t=new Label("RSM ");
		else if(type_id == 2)
			t=new Label("SM ");
		else if(type_id == 3)
			t=new Label("LayerCSO-RSM");
		else if(type_id == 4)
			t=new Label("FishCSO-RSM");
		else if(type_id == 5)
			t=new Label("GM/DGM ");
		else if(type_id == 6)
			t=new Label("LayerCSO-SM");
		else if(type_id == 7)
			t=new Label("FishCSO-SM");
		else if(type_id == 8)
			t=new Label("FishCSO-GM");
		else if(type_id == 9)
			t=new Label("LayerCSO-GM");
		else if(type_id == 10)
			t=new Label("CattleCSO-RSM");
		else if(type_id == 11)
			t=new Label("CattleCSO-SM");
		else if(type_id == 12)
			t=new Label("CattleCSO-GM");
		//t=new Label("RSM ");
		t.setStyle("font-weight: bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		grpSelectProd.setVisible(true);
		
		grpSelectProd.appendChild(ALLEmpListPanel);
		ALLEmpListPanel.appendChild(ALLproductLayout);
		ALLEmpListPanel.setAlign("top:93.5%");
		ALLEmpListPanel.setStyle("height:92%;width:98%;left:0%;position:absolute;overflow:auto");
		
		for(int i = 0;i< ALLBPList1.size();i++)
		{
			Vector bpline=(Vector)ALLBPList1.get(i);
			
			int territoryOfficer_id=(Integer)bpline.get(0);
			int territory_id=(Integer)bpline.get(1);
			int rsm_id=(Integer)bpline.get(2);

			ALLaddDisplay1(territoryOfficer_id,territory_id,rsm_id);			
		}
	}
	
	//=================== For geting already assigned ASO of this ASM in this period ===============

	private void addDisplay(int territoryOfficer_id, int territory_id, int rsm_id,int t_supervisor_id )
	{

		productRow =productRows.newRow();
		Vector<Object> line = new Vector<Object>();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		
		m_selectionList1.add(cb);
		productRow.appendCellChild(cb,1);
		
		MBPartner bp = new MBPartner (Env.getCtx(),territoryOfficer_id,null);
		BPName = new Label(bp.getName());
		productRow.appendCellChild(BPName,2);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
		{
			MSalesRegion tr = new MSalesRegion(Env.getCtx(),territory_id,null);
			Label trn = new Label(tr.getName());
			productRow.appendCellChild(trn,2);
		}
		
		line.add(territoryOfficer_id);
		line.add(territory_id);
		line.add(rsm_id);
		line.add(t_supervisor_id);
		BPList1.add(line);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	

	}
	
	private void addDisplay1(int territoryOfficer_id,int territory_id,int rsm_id)
	{
		productRow =productRows.newRow();
		Vector<Object> line = new Vector<Object>();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		m_selectionList1.add(cb);
		productRow.appendCellChild(cb,1);
		
		MBPartner bp = new MBPartner (Env.getCtx(),territoryOfficer_id,null);
		BPName = new Label(bp.getName());
		productRow.appendCellChild(BPName,2);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7
				&& type_id != 8  && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
		{
			MSalesRegion tr = new MSalesRegion(Env.getCtx(),territory_id,null);
			Label trn = new Label(tr.getName());
			productRow.appendCellChild(trn,2);
		}
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	
	}

	private void ALLaddDisplay(int territoryOfficer_id,int territory_id,int rsm_id,int t_supervisor_id)
	{
		ALLproductRow =ALLproductRows.newRow();
		Vector<Object> line = new Vector<Object>();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		m_selectionList.add(cb);
		ALLproductRow.appendCellChild(cb,1);
			
		MBPartner bp = new MBPartner (Env.getCtx(),territoryOfficer_id,null);
		BPName = new Label(bp.getName());
		ALLproductRow.appendCellChild(BPName,2);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7
				&& type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
		{
			MSalesRegion tr = new MSalesRegion(Env.getCtx(),territory_id,null);
			Label trn = new Label(tr.getName());
			ALLproductRow.appendCellChild(trn,2);
		}
		
		MBPartner rs = new MBPartner (Env.getCtx(),rsm_id,null);
		Label rsm = new Label(rs.getName());
		ALLproductRow.appendCellChild(rsm,2);
		
		line.add(territoryOfficer_id);
		line.add(territory_id);		
		line.add(rsm_id);
		line.add(t_supervisor_id);

		ALLBPList1.add(line);
		
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);		
	}

	private void ALLaddDisplay1(int territoryOfficer_id,int territory_id,int rsm_id)
	{
		ALLproductRow =ALLproductRows.newRow();
		Vector<Object> line = new Vector<Object>();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		m_selectionList.add(cb);
		ALLproductRow.appendCellChild(cb,1);
		
		MBPartner bp = new MBPartner (Env.getCtx(),territoryOfficer_id,null);
		BPName = new Label(bp.getName());
		ALLproductRow.appendCellChild(BPName,2);
		
		if(type_id != 2 && type_id != 5 && type_id != 6  && type_id != 7 && type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
		{
			MSalesRegion tr = new MSalesRegion(Env.getCtx(),territory_id,null);
			Label trn = new Label(tr.getName());
			ALLproductRow.appendCellChild(trn,2);
		}		
		MBPartner rs = new MBPartner (Env.getCtx(),rsm_id,null);
		Label rsm = new Label(rs.getName());
		ALLproductRow.appendCellChild(rsm,2);	

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);	
	}
	
	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"SELECT C_Period_ID,p.name,periodno,yr.fiscalyear  FROM  C_Period p " 
				+" join C_Year yr on (yr.C_Year_ID= p.C_Year_ID)"
				+" WHERE p.AD_Client_ID="+AD_Client_ID
				+" order by yr.fiscalyear,periodno ";	
				
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getDesignation()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"Select Distinct emp.hr_job_id,job.name as name from "
				+" hr_employee emp "
				+" join hr_job as job on (emp.hr_job_id = job.hr_job_id) "
				+" join HR_Department as dept on (dept.HR_Department_ID =emp.HR_Department_ID)"
				+" where dept.value='Sales' and job.isActive='Y' "
				+" and emp.ad_client_id = " +AD_Client_ID
				+" order by name" ;
		return DB.getKeyNamePairs(sql, true);		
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
	
	
	private void cmd_save() {
		X_C_BPartner BPartner = null;
		Boolean IsSave = false;
		Boolean IsSave1 = false;
		Boolean IsCommit = true;
		MUser userObj=null;
		
		try
		{
			trx = Trx.get(Trx.createTrxName("WKfgSupervisorAssignment"), true);
			System.out.println("WKfgSupervisorAssignment.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{	      		
	      		String status = null;
	      		
	      		if(type_id != 2 && type_id != 5 && type_id != 6 && type_id != 7
	      				&& type_id != 8 && type_id != 9 && type_id != 11 && type_id != 12) //2025-05-20
	      		{
	      			
		      		for(int j =0 ;j<saveList.size() && (IsCommit==true);j++)
					{
						Vector productLine=(Vector)saveList.get(j);						
						int bp_ID = ((Integer)productLine.get(0));
						int territory_id=(Integer)productLine.get(1);
						int rsm_id=(Integer)productLine.get(2);
						int t_supervisor_id=(Integer)productLine.get(3);
						status = (String) productLine.get(4);
						
						if(status.equals("a"))
						{
							X_T_SupervisorAssignment superAssign = new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,trx.getTrxName());
							if(type_id == 1)
								superAssign.setRSM_ID(supervisor_id);
							else if(type_id == 3)
								superAssign.setlayerCSO_ID(supervisor_id);
							else if(type_id == 4)
								superAssign.setFishCSO_ID(supervisor_id);
							//2025-05-20
							else if(type_id == 10)
								superAssign.setCattleCSO_ID(supervisor_id);
	
							IsSave = superAssign.save();
							if (IsSave == false)
		    				{
	    						IsCommit=false;
								info = "Could not Save.";
		    				}
						}
						if(status.equals("r"))
						{
							X_T_SupervisorAssignment superAssign = new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,trx.getTrxName());							
							if(type_id == 1)
								superAssign.setRSM_ID(0);
							else if(type_id == 3)
								superAssign.setlayerCSO_ID(0);
							else if(type_id == 4)
								superAssign.setFishCSO_ID(0);
							//2025-05-20
							else if(type_id == 10)
								superAssign.setCattleCSO_ID(0);
							
							IsSave = superAssign.save();
							
							if (IsSave == false)
		    				{
	    						IsCommit=false;
								info = "Could not Save.";
		    				}
						}
					}
	      		}
	      		else{
	      			for(int j =0 ;j<saveList.size() && (IsCommit==true);j++)
					{
						Vector productLine=(Vector)saveList.get(j);						
						int bp_ID = ((Integer)productLine.get(0));
						int territory_id=(Integer)productLine.get(1);
						int rsm_id=(Integer)productLine.get(2);
						int t_supervisor_id1=(Integer)productLine.get(3);
						status = (String) productLine.get(4);
						
						ArrayList rsmSaveList=getRSMSaveList(bp_ID);
						
						for(int k =0 ;k<rsmSaveList.size() && (IsCommit==true);k++)
						{
							int t_supervisor_id=(Integer)rsmSaveList.get(k);

							if(status.equals("a"))
							{
								X_T_SupervisorAssignment superAssign = new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,trx.getTrxName());
								if(type_id == 2)
									superAssign.setSalesManager_ID(supervisor_id);
								else if(type_id == 5)
									superAssign.setGM_ID(supervisor_id);
								else if(type_id == 6)
									superAssign.setsmLayerCSO_ID(supervisor_id);
								else if(type_id == 7)
									superAssign.setsmFishCSO_ID(supervisor_id);
								else if(type_id == 8)
									superAssign.setgmFishCSO_ID(supervisor_id);
								else if(type_id == 9)
									superAssign.setgmLayerCSO_ID(supervisor_id);
								//2025-05-21 
								else if(type_id == 11)
									superAssign.setsmCattleCSO_ID(supervisor_id);
								else if(type_id == 12)
									superAssign.setgmCattleCSO_ID(supervisor_id);

								IsSave = superAssign.save();
								if (IsSave == false)
			    				{
		    						IsCommit=false;
									info = "Could not Save.";
			    				}
							}
							if(status.equals("r"))
							{
								X_T_SupervisorAssignment superAssign = new X_T_SupervisorAssignment(Env.getCtx(),t_supervisor_id,trx.getTrxName());
								if(type_id == 2)
									superAssign.setSalesManager_ID(0);
								else if(type_id == 5)
									superAssign.setGM_ID(0);
								else if(type_id == 6)
									superAssign.setsmLayerCSO_ID(0);
								else if(type_id == 7)
									superAssign.setsmFishCSO_ID(0);
								else if(type_id == 8)
									superAssign.setgmFishCSO_ID(0);
								else if(type_id == 9)
									superAssign.setgmLayerCSO_ID(0);
								//2025-05-21 
								else if(type_id == 11)
									superAssign.setsmCattleCSO_ID(0);
								else if(type_id == 12)
									superAssign.setgmCattleCSO_ID(0);
								
								IsSave = superAssign.save();
								if (IsSave == false)
			    				{
		    						IsCommit=false;
									info = "Could not Save.";
			    				}
							}
						}						
					}
	      		}
			}
	      	
	      	if (IsCommit == true)
			{
				trx.commit();
				info = "Save Successfully";
				FDialog.error(m_WindowNo, form, "Message", info);
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			else
			{
				FDialog.error(m_WindowNo, form, "Message", info);
				System.out.println(":========Transaction rollbacking start=============");
				trx.rollback();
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

	private ArrayList getRSMSaveList(int bp_id)
	{
		ArrayList data1=new ArrayList();
		String sql = "";

		if(type_id == 2){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where rsm_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		if(type_id == 5){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where salesManager_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		if(type_id == 6){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where layercso_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		if(type_id == 7){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where fishcso_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		if(type_id == 8){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where smfishcso_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		if(type_id == 9){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where smlayercso_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		//2025-05-21
		if(type_id == 11){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where Cattlecso_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		if(type_id == 12){
			sql = ""
				+" Select T_SupervisorAssignment_ID from T_SupervisorAssignment sa  "
				+" where smCattlecso_id  = "+bp_id+" and C_Period_ID="+C_Period_ID 
				;		
		}
		

		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty=Env.ZERO;
			while (rs.next())
			{				
				data1.add(rs.getInt(1)); 
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);			
		}
		return data1;	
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
