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

/************************************************************************
 * 																		*
 * @work- This form is for giving Sales Target entry of ASO in specific *
 *        period and region.                                            *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      05-04-2015								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MSalesRegion;
import org.compiere.model.X_T_SalesTarget;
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

import org.sysnova.webui.factory.KfgSalesTarget;
import org.adempiere.util.Callback;
public class WKfgSalesTarget extends KfgSalesTarget implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WKfgSalesTarget.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();
		
	String versionNo="v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[]  BPList;
	Row LeaveColRow=null;
	
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	
	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();
	
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_deleteList = new ArrayList();
	
	boolean isEntered=false;
	private String info="";
	ArrayList saveList = new ArrayList();
	ArrayList salestarget_List = new ArrayList();

	Trx trx = null;
		
	Label periodLabel=new Label("Period");
	private Listbox periodField = new Listbox();
	
	Label regionLabel=new Label("Sales Region");
	private Listbox regionField = new Listbox();
	
	Label tperiodLabel=new Label("Bring Data From Period : ");
	Label tperiodField=new Label(" ");
	
	Label orgLabel=new Label("Organization");
	Listbox orgField=new Listbox();
	
	Button addBtn=null;
	
	int C_Region_ID=0;
	int C_Period_ID=0;	
	int oldSalesOffice_id=0;
	int copyperiodID=0;

	
	public WKfgSalesTarget()
	{
		// TODO Auto-generated method stub
				Env.setContext(Env.getCtx(), m_WindowNo, "", "");
				try
				{
					confirmPanel = new ConfirmPanel(true);
					dynParameter();
					createSelectionPanel();
					
					grpSelectionPanel.setStyle("width:98%; left:0%; top:0%;overflow:auto");
					form.appendChild(grpSelectionPanel);
					grpSelectProd.setStyle("height:70%; width:98%;  position:absolute;  overflow:auto");
					form.appendChild(grpSelectProd);
					grpSelectProd.setVisible(false);
					confirmPanel.setStyle("width:98%;position:absolute; left:0%;top:93%; overflow:auto");
					form.appendChild(confirmPanel);
					form.setBorder("normal");
					
					//form.appendChild(grpSelectionPanel);
					//form.appendChild(grpSelectProd);					
					//grpSelectProd.setStyle("height:74%;overflow:auto;width:98%");
					//form.appendChild(confirmPanel);
					//this.setBorder("normal");
				
				}
				catch(Exception e)
				{
					log.log(Level.SEVERE, "", e);
				}	
	}

	

	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
	}

	private void createSelectionPanel ()
	{
		Caption caption = new Caption("ASO");
		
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
				
		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setWidth("200px");

		for (int i = 0; i < PeriodKeyNamePair.length; i++)
		{
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}
		
		periodLabel.setStyle("font-weight: bold;color:#666699");	
		row1.appendCellChild(periodLabel.rightAlign(),1);
		row1.appendCellChild(periodField,2);
		periodField.addEventListener(Events.ON_SELECT, this);
		
		KeyNamePair[] regionKeyNamePair = getRegion();
		regionField.setRows(1);
		regionField.setMold("select");
		//regionField.setWidth("250px");

		for (int i = 0; i < regionKeyNamePair.length; i++)
		{
			regionField.appendItem(regionKeyNamePair[i].getName(),regionKeyNamePair[i]);
		}
				
		row1.appendCellChild(regionLabel.rightAlign(),1);
		regionLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(regionField,2);
		regionField.addEventListener(Events.ON_SELECT, this);
		
		tperiodLabel.setStyle("font-weight: bold;color:#666699");	
		row1.appendCellChild(tperiodLabel.rightAlign(),1);
		row1.appendCellChild(tperiodField,2);
		tperiodField.setStyle("font-weight: bold");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}
	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
		if (name.equals("broilerTarget"))
		{
			BigDecimal totalSalesTarget=Env.ZERO;
			System.out.println(value);
			
			for(int i = 0;i<saveList.size();i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				BigDecimal bTarget = (BigDecimal)(((WNumberEditor)productLine.get(1)).getValue());
				BigDecimal lTarget = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
				BigDecimal fTarget = (BigDecimal)(((WNumberEditor)productLine.get(3)).getValue());
				Label total =((Label)productLine.get(4));
				BigDecimal cTarget = (BigDecimal)(((WNumberEditor)productLine.get(6)).getValue());
				BigDecimal ferTarget = (BigDecimal)(((WNumberEditor)productLine.get(7)).getValue());
				
				totalSalesTarget=(bTarget.add(lTarget)).add(fTarget).add(cTarget.add(ferTarget));
				total.setValue(""+totalSalesTarget);
			}
		}
		if (name.equals("layerTarget"))
		{
			BigDecimal totalSalesTarget=Env.ZERO;
			System.out.println(value);
			for(int i = 0;i<saveList.size();i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				BigDecimal bTarget = (BigDecimal)(((WNumberEditor)productLine.get(1)).getValue());
				BigDecimal lTarget = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
				BigDecimal fTarget = (BigDecimal)(((WNumberEditor)productLine.get(3)).getValue());
				Label total =((Label)productLine.get(4));
				BigDecimal cTarget = (BigDecimal)(((WNumberEditor)productLine.get(6)).getValue());
				BigDecimal ferTarget = (BigDecimal)(((WNumberEditor)productLine.get(7)).getValue());

				totalSalesTarget=(bTarget.add(lTarget)).add(fTarget).add(cTarget.add(ferTarget));
				total.setValue(""+totalSalesTarget);
			}
		}
		if (name.equals("fishTarget"))
		{
			BigDecimal totalSalesTarget=Env.ZERO;
			System.out.println(value);
			
			for(int i = 0;i<saveList.size();i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				BigDecimal bTarget = (BigDecimal)(((WNumberEditor)productLine.get(1)).getValue());
				BigDecimal lTarget = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
				BigDecimal fTarget = (BigDecimal)(((WNumberEditor)productLine.get(3)).getValue());
				Label total =((Label)productLine.get(4));
				BigDecimal cTarget = (BigDecimal)(((WNumberEditor)productLine.get(6)).getValue());
				BigDecimal ferTarget = (BigDecimal)(((WNumberEditor)productLine.get(7)).getValue());

				totalSalesTarget=(bTarget.add(lTarget)).add(fTarget).add(cTarget.add(ferTarget));
				total.setValue(""+totalSalesTarget);
			}
		}
		if (name.equals("cattleFeedTarget") || name.equals("fertilizerTarget"))
		{
			BigDecimal totalSalesTarget=Env.ZERO;
			System.out.println(value);
			
			for(int i = 0;i<saveList.size();i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				BigDecimal bTarget = (BigDecimal)(((WNumberEditor)productLine.get(1)).getValue());
				BigDecimal lTarget = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
				BigDecimal fTarget = (BigDecimal)(((WNumberEditor)productLine.get(3)).getValue());
				BigDecimal cTarget = (BigDecimal)(((WNumberEditor)productLine.get(6)).getValue());
				Label total =((Label)productLine.get(4));

				BigDecimal ferTarget = (BigDecimal)(((WNumberEditor)productLine.get(7)).getValue());

				totalSalesTarget=(bTarget.add(lTarget)).add(fTarget).add(cTarget.add(ferTarget));
				total.setValue(""+totalSalesTarget);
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
			
			if (listRegion != null)
			{
				regionFieldKeyNamePair = (KeyNamePair)listRegion.getValue();
				regionFieldValue= regionFieldKeyNamePair.getKey();
				C_Region_ID=Integer.valueOf( regionFieldValue+"").intValue();
				
				addBPList();
													
			}			
		}		
		else if(source == periodField)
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
				
				addBPList();
			}

		}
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

	private KeyNamePair[] getPeriod()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"SELECT C_Period_ID,name  FROM  C_Period  " 
				+" WHERE AD_Client_ID="+AD_Client_ID
				+" order by c_year_id,periodno asc";	
				
		return DB.getKeyNamePairs(sql, true);
	}
	
	private KeyNamePair[] getRegion()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+"SELECT C_SalesRegion_ID,name  FROM  C_SalesRegion  " 
				+" WHERE isSummary='Y' and  isActive='Y'and AD_Client_ID="+AD_Client_ID
				+" order by name";		
		
		return DB.getKeyNamePairs(sql, true);
	}
	
	private int getSalesTargetPeriod()
	{
		int periodID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""+
					 " Select case when max(copyPeriod_ID) is null then 0 else max(copyPeriod_ID) end  from T_SalesTarget s where s.c_period_id="+C_Period_ID+
					 " and ad_client_id= "+AD_Client_ID;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				periodID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return periodID;
	}
	private int getDataForPeriod()
	{
		int periodID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""+
					 " Select (Select C_Period_ID from C_Period where startDate=max(pr.startDate) and endDate=max(pr.endDate) and ad_client_id= "+AD_Client_ID+" ) "+
					 " from T_SupervisorAssignment sp "+
					 " join C_Period pr on (pr.C_Period_ID=sp.C_Period_ID) "+
					 " where sp.ad_client_id = "+AD_Client_ID+
					 "  and pr.endDate <= (Select endDate from C_Period where C_Period_ID="+C_Period_ID+")";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				periodID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return periodID;
	}
	
	private int getDataForMinPeriod()
	{
		int periodID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""+
					 " Select (Select C_Period_ID from C_Period where startDate=min(pr.startDate) and endDate=min(pr.endDate) and ad_client_id= "+AD_Client_ID+" ) "+
					 " from T_SupervisorAssignment sp "+
					 " join C_Period pr on (pr.C_Period_ID=sp.C_Period_ID) "+
					 " where sp.ad_client_id = "+AD_Client_ID+
					 "  and pr.endDate >= (Select endDate from C_Period where C_Period_ID="+C_Period_ID+")";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				periodID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return periodID;
	}
	
	private ArrayList getAssignedASO_List(int periodID){
		
		ArrayList assignedASO_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
		
		String sql = "Select  sp.T_SupervisorAssignment_ID,case when T_SalesTarget_ID is null then 0 else T_SalesTarget_ID end as T_SalesTarget_ID " +
					 " ,sr.name as region,so.name as salesOffice,st.name as territory,tbp.name as territoryOfficer " +
				 	 " from   T_SupervisorAssignment sp" +
				 	 " left join T_SalesTarget stp  on(sp.T_SupervisorAssignment_ID=stp.T_SupervisorAssignment_ID and stp.c_period_id="+C_Period_ID+") "+
				 	 " left join C_SalesRegion sr on (sr.C_SalesRegion_ID=sp.region_id) "+
				 	 " left join AD_Org so on (sp.salesOffice_ID=so.AD_Org_ID) "+
				 	 " left join C_SalesRegion st on (st.C_SalesRegion_ID=sp.territory_id) "+
				 	 " left join C_BPartner tbp on (tbp.C_BPartner_ID=sp.terrOfficer_ID) "+
					 " where sp.ad_client_id = "+AD_Client_ID+ " and sp.c_period_id="+periodID+
					 " and region_id= "+C_Region_ID +
				 	 " order by region,salesOffice,territory,territoryOfficer "
					 ;
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){	
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				assignedASO_List.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return assignedASO_List;
	}
	
	private ArrayList getSalesTarget_List(int copyperiodID){
		
		ArrayList assignedASO_List=new ArrayList();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
		
		String sql = "Select  sp.T_SupervisorAssignment_ID,case when T_SalesTarget_ID is null then 0 else T_SalesTarget_ID end as T_SalesTarget_ID " +
					 ",sr.name as region,so.name as salesOffice,st.name as territory,tbp.name as territoryOfficer " +
				 	 " from   T_SupervisorAssignment sp" +
				 	 " left join T_SalesTarget stp  on(sp.T_SupervisorAssignment_ID=stp.T_SupervisorAssignment_ID and stp.c_period_id="+C_Period_ID+") "+
				 	 " left join C_SalesRegion sr on (sr.C_SalesRegion_ID=sp.region_id) "+
				 	 " left join AD_Org so on (sp.salesOffice_ID=so.AD_Org_ID) "+
				 	 " left join C_SalesRegion st on (st.C_SalesRegion_ID=sp.territory_id) "+
				 	 " left join C_BPartner tbp on (tbp.C_BPartner_ID=sp.terrOfficer_ID) "+
					 " where sp.ad_client_id = "+AD_Client_ID+ " and sp.c_period_id="+copyperiodID+
					 " and sp.region_id= "+C_Region_ID +
				 	 " order by region,salesOffice,territory,territoryOfficer "
					 ;
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				assignedASO_List.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return assignedASO_List;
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
		if(salestarget_List.size() != 0){
			
			salestarget_List.clear();
		}
			
		LeaveColRow = productRows.newRow();

		Label t=new Label("Sl No");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,1);

		t=new Label("SalesOffice ");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);

		t=new Label("Territory"); 
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("TerritoryOfficer"); 
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Broiler SalesTarget");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Layer SalesTarget");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		t=new Label("Fish SalesTarget");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		//======Added by priyanka for feltilizer
		t=new Label("Fertilizer SalesTarget");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		//======Added by Ayesha for cattle feed
		t=new Label("CattleFeed SalesTarget");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t,2);
				//end
				
		t=new Label("Total SalesTarget");
		t.setStyle("font-weight:bold ;color:#666699");
		LeaveColRow.appendCellChild(t,2);
		
		oldSalesOffice_id=0;
		copyperiodID=0;
		tperiodField.setValue("");

		if(C_Region_ID > 0 && C_Period_ID > 0){
			if(getSalesTargetPeriod() > 0){
				copyperiodID=getSalesTargetPeriod();
				salestarget_List=getSalesTarget_List(copyperiodID);
				MPeriod pr=new MPeriod(Env.getCtx(),copyperiodID,null);
				tperiodField.setValue(pr.getName());
			}
			else{
				if(getDataForPeriod() > 0){
					copyperiodID=getDataForPeriod();
					MPeriod pr=new MPeriod(Env.getCtx(),copyperiodID,null);
					tperiodField.setValue(pr.getName());
				}
				else{
					copyperiodID=getDataForMinPeriod();
					MPeriod pr=new MPeriod(Env.getCtx(),copyperiodID,null);
					tperiodField.setValue(pr.getName());
				}
				
				salestarget_List=getAssignedASO_List(copyperiodID);
			}
			for(int i=0;i<salestarget_List.size();i++)
			{
				Vector line =(Vector) salestarget_List.get(i);
				int t_supervisorAssignment_ID = (Integer) line.get(0);
				int t_salestarget_ID = (Integer) line.get(1);

				addDisplay(i+1,t_supervisorAssignment_ID,t_salestarget_ID);
			}
		}
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
			
	}
	
	
	private void addDisplay(int slno,int st_ID,int T_SalesTarget_ID)
	{		
		productRow =productRows.newRow();
		productRow.setHeight("0px");
		
		Label slnoLabel = new Label(""+slno);
		productRow.appendCellChild(slnoLabel,1);
		Vector<Object> line = new Vector<Object>();
		line.add(st_ID);
		X_T_SupervisorAssignment sp=null;
		X_T_SalesTarget st=null;
		MSalesRegion tr=null;
		MBPartner ao=null;
		MOrg so=null;
		BigDecimal totalSalesTarget= Env.ZERO; 	
		
		if(T_SalesTarget_ID > 0){
			st =new X_T_SalesTarget(Env.getCtx(),T_SalesTarget_ID,null);
		}
		
		sp =new X_T_SupervisorAssignment(Env.getCtx(),st_ID,null);
			
		so=new MOrg(Env.getCtx(),sp.getsalesOffice_ID(),null);
		tr=new MSalesRegion(Env.getCtx(),sp.getterritory_ID(),null);
		ao=new MBPartner(Env.getCtx(),sp.getterrOfficer_ID(),null);
		
		Label salesOffice = new Label();
		
		if(oldSalesOffice_id != so.getAD_Org_ID()){
			salesOffice.setValue(so.getName());
			oldSalesOffice_id=so.getAD_Org_ID();
		}
		else
			salesOffice.setValue("");

		productRow.appendCellChild(salesOffice,2);

		Label territory = new Label(tr.getName());
		productRow.appendCellChild(territory,2);
		
		Label aso = new Label(ao.getValue()+"-"+ao.getName());
		productRow.appendCellChild(aso,2);
		
		WNumberEditor broilerTarget = new WNumberEditor("broilerTarget", false, false,true, DisplayType.Amount, "");
		broilerTarget.addValueChangeListener(this);
		productRow.appendCellChild(broilerTarget.getComponent(),2);
		line.add(broilerTarget);

		WNumberEditor layerTarget = new WNumberEditor("layerTarget", false, false,true, DisplayType.Amount, "");
		layerTarget.addValueChangeListener(this);
		productRow.appendCellChild(layerTarget.getComponent(),2);
		line.add(layerTarget);

		WNumberEditor fishTarget = new WNumberEditor("fishTarget", false, false,true, DisplayType.Amount, "");
		fishTarget.addValueChangeListener(this);
		productRow.appendCellChild(fishTarget.getComponent(),2);
		line.add(fishTarget);
		
		//=======Added by priyanka
		WNumberEditor fertilizerTarget = new WNumberEditor("fertilizerTarget", false, false,true, DisplayType.Amount, "");
		fertilizerTarget.addValueChangeListener(this);
		productRow.appendCellChild(fertilizerTarget.getComponent(),2);
						
		//end	
		
		//=======Added by Ayesha
		WNumberEditor cattleFeedTarget = new WNumberEditor("cattleFeedTarget", false, false,true, DisplayType.Amount, "");
		cattleFeedTarget.addValueChangeListener(this);
		productRow.appendCellChild(cattleFeedTarget.getComponent(),2);
		
				
		//end		
		
		MSalesRegion trr=new MSalesRegion(Env.getCtx(), C_Region_ID, null)	;
		
		if(!trr.getName().startsWith("FZ")) 
		{
			fertilizerTarget.setReadWrite(false);
			cattleFeedTarget.setReadWrite(true);
			broilerTarget.setReadWrite(true);
			layerTarget.setReadWrite(true);
			fishTarget.setReadWrite(true);
		}
		else
		{
			fertilizerTarget.setReadWrite(true);
			cattleFeedTarget.setReadWrite(false);
			broilerTarget.setReadWrite(false);
			layerTarget.setReadWrite(false);
			fishTarget.setReadWrite(false);
		}
		
		
		if(T_SalesTarget_ID > 0){
			broilerTarget.setValue(st.getBroilerTarget());
			layerTarget.setValue(st.getlayerTarget());
			fishTarget.setValue(st.getfishTarget());
			fertilizerTarget.setValue(st.getfertilizertarget());//=========added by priyanka
			cattleFeedTarget.setValue(st.getcattlefeedtarget());//=========added by ayesha
			totalSalesTarget=st.getBroilerTarget().add(st.getlayerTarget()).add(st.getfishTarget().add(st.getcattlefeedtarget().add(st.getfertilizertarget())));
		}
		else {
			broilerTarget.setValue(new BigDecimal(0));
			layerTarget.setValue(new BigDecimal(0));
			fishTarget.setValue(new BigDecimal(0));
			fertilizerTarget.setValue(new BigDecimal(0));//=========added by priyanka
			cattleFeedTarget.setValue(new BigDecimal(0));//=========added by ayesha
			totalSalesTarget= Env.ZERO;
		}
		
		Label total = new Label(""+totalSalesTarget);
		productRow.appendCellChild(total,2);
		line.add(total);
		line.add(T_SalesTarget_ID);
		line.add(cattleFeedTarget);
		line.add(fertilizerTarget);
		saveList.add(line);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);			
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
		boolean isAtLeastOneSelected=false;
		
		if(C_Period_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period.");
			return;
		}
		//====Added by Shusmita on 2021-04-20 to check the incentive processed for selected period or not
		/*if(getProcessedPeriod(C_Period_ID) > 0) {
			FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period. Data can not be changed."
					+ " Please select another period.");
			return;
		}*/
		//====End
		if(C_Region_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Region.");
			return;
		}
		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}
		
		for(int i=0;i<saveList.size();i++)
		{
			Vector productLine=(Vector)saveList.get(i);
			int supervisor_id = (Integer) productLine.get(0);
			
			//====Added by Shusmita on 2021-06-07 to check the incentive processed for selected period or not
			X_T_SupervisorAssignment sa = new X_T_SupervisorAssignment(Env.getCtx(),supervisor_id,null);
    		MPeriod pr= new MPeriod (Env.getCtx(),sa.getC_Period_ID(),null);
			MSalesRegion trr=new MSalesRegion(Env.getCtx(), sa.getterritory_ID(), null)	;
    		
    		if(!trr.getName().startsWith("FZ") && getProcessedPeriod(C_Period_ID) > 0) {
				FDialog.error(m_WindowNo, form, "Error", "Incentive calculation is done for this period. "
						+ "Data can not be changed."
						+ " Please select another period.");
				return;
			}
    		//===End
		}

		/*boolean ask=FDialog.ask(m_WindowNo, form," Do you want to save ?");
		if(ask)
		{	
			cmd_save();
		}*/
		try {
			FDialog.ask(m_WindowNo, form," Do you want to save ?", new Callback<Boolean>() {
				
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

	private void cmd_save() {
		// TODO Auto-generated method stub
		
		X_T_SalesTarget Salestarget = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;
		
		if(C_Period_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period.");
			return;
		}
		if(C_Region_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error", "Please Select Region.");
			return;
		}
		if(saveList.size() <= 0){
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try
		{
			trx = Trx.get(Trx.createTrxName("kfgSalesTarget"), true);
			System.out.println("WkfgSalesTarget.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
	      	if(trx.isActive())
			{
  				if(saveList != null && saveList.size() >0)
				{
  					for(int i=0;i<saveList.size();i++)
  					{
  						Vector productLine=(Vector)saveList.get(i);
  						int supervisor_id = (Integer) productLine.get(0);
  						BigDecimal bTarget = (BigDecimal)(((WNumberEditor)productLine.get(1)).getValue());
  						BigDecimal lTarget = (BigDecimal)(((WNumberEditor)productLine.get(2)).getValue());
  						BigDecimal fTarget = (BigDecimal)(((WNumberEditor)productLine.get(3)).getValue());
  						BigDecimal cTarget = (BigDecimal)(((WNumberEditor)productLine.get(6)).getValue());
  						BigDecimal ferTarget = (BigDecimal)(((WNumberEditor)productLine.get(7)).getValue());

  						int  count = (Integer) productLine.get(5);

  						if(count > 0){
  							Salestarget = new X_T_SalesTarget(Env.getCtx(),count,trx.getTrxName());
  						}
  						else {
  							Salestarget = new X_T_SalesTarget(Env.getCtx(),0,trx.getTrxName());
  							Salestarget.setC_Period_ID(C_Period_ID);
  							Salestarget.setT_SupervisorAssignment_ID(supervisor_id);
  							Salestarget.setcopyPeriod_ID(copyperiodID);
  						}

						Salestarget.setBroilerTarget(bTarget);
						Salestarget.setlayerTarget(lTarget);
						Salestarget.setfishTarget(fTarget);
						Salestarget.setcattlefeedtarget(cTarget);
						Salestarget.setfertilizertarget(ferTarget);
						IsSave = Salestarget.save();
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
				FDialog.error(m_WindowNo, form, "Message", info);
				SessionManager.getAppDesktop().closeActiveWindow();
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
				info = "Transaction Rolled Back.Exception Found."+e.getMessage();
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
					//boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want to Delete");
					try {
						FDialog.ask(m_WindowNo, form,"Do You Want to Delete", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											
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
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
}
