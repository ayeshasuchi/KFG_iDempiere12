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
package org.sysnova.webui.apps.form;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.sysnova.webui.factory.MPRequestOT;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.Allocation;
import org.compiere.model.MColumn;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.X_MP_JobStandar;
import org.compiere.model.X_MP_OT;
import org.compiere.model.X_MP_OT_Resource;
import org.compiere.model.X_MP_OT_Task;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;
import org.zkoss.zul.North;
import org.zkoss.zul.South;
import org.zkoss.zul.Separator;
import org.zkoss.zul.Space;
/**
 * Solicitud OT Mantencion 
 *
 * @author  Fabian Aguilar
 * @version $Id: VMPRequestOT.java,v 1.2 2010/03/10 00:51:28$
 * 
 * Contributor : Fabian Aguilar - OFBConsulting - generate OT from request
 */
public class WMPRequestOT  extends MPRequestOT
	implements IFormController, EventListener, WTableModelListener, ValueChangeListener
{
	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = -5322824600164192235L;

	private CustomForm form = new CustomForm();
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame frame
	 */
	public  WMPRequestOT ()
	{
		log.info("Currency=" + m_C_Currency_ID);
		try
		{
			dynInit();
			zkInit();
			southPanel.appendChild(new Separator());
			southPanel.appendChild(statusBar);
			
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init

	/**	Window No			*/
	private int         m_WindowNo = form.getWindowNo();
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WMPRequestOT.class);

	
	private boolean     m_calculating = false;
	private int         m_C_Currency_ID = 0;
	
	//
	private Panel parameterPanel = new Panel();
	private Grid parameterLayout = GridFactory.newGridLayout();
	private Borderlayout mainLayout = new Borderlayout();
	private Panel allocationPanel = new Panel();
	private WListbox requestTable =  ListboxFactory.newDataTable();
	private Panel infoPanel = new Panel();
	private int         m_A_Asset_ID = 0;
	private int         m_Job_ID = 0;

	
	private Panel requestPanel = new Panel();
	private Label requestLabel = new Label();
	private Borderlayout requestLayout = new Borderlayout();
	private Label requestInfo = new Label();
	private Grid allocationLayout = GridFactory.newGridLayout();
	private Button ProcessButton = new Button();
	private Button searchButton = new Button();
	private Button VoidButton = new Button();
	private Button addButton = new Button();
	private Button EnableButton = new Button();
	private Button ChangeButton = new Button();
	private Label assetLabel = new Label();
	private Checkbox selectall = new Checkbox();
	private Label allocCurrencyLabel = new Label();
	private StatusBarPanel statusBar = new StatusBarPanel();
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private WSearchEditor assetSearch = null;
	private Label jobLabel = new Label();
	private WSearchEditor jobSearch = null;
	private Button jobButton = new Button();

	private Panel southPanel = new Panel();

	/**
	 *  Static Init
	 *  @throws Exception
	 */
	private void zkInit() throws Exception
	{
		form.appendChild(mainLayout);
		mainLayout.setWidth("99%");
		mainLayout.setHeight("100%");
		
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		
		//
		parameterPanel.appendChild(parameterLayout);
		allocationPanel.appendChild(allocationLayout);
		requestLabel.setText("Request List");
		requestPanel.appendChild(requestLayout);
	
		requestInfo.setText(".");
		
		ProcessButton.setLabel(Msg.getMsg(Env.getCtx(), "Generate OT"));
		ProcessButton.addActionListener(this);
		VoidButton.setLabel(Msg.getMsg(Env.getCtx(), "Void Request"));
		VoidButton.addActionListener(this);
		searchButton.setLabel(Msg.getMsg(Env.getCtx(), "Search"));
		searchButton.addActionListener(this);
		addButton.setLabel(Msg.getMsg(Env.getCtx(), "Select"));
		addButton.addActionListener(this);
		EnableButton.setLabel(Msg.getMsg(Env.getCtx(), "Enable Editing"));
		EnableButton.addActionListener(this);
		ChangeButton.setLabel(Msg.getMsg(Env.getCtx(), "set Date"));
		ChangeButton.addActionListener(this);
		jobButton.setLabel("set Standard");
		jobButton.addActionListener(this);
		jobLabel.setText("Standard");
		
		assetLabel.setText(Msg.translate(Env.getCtx(), "A_Asset_ID"));
		selectall.setText(Msg.getMsg(Env.getCtx(), "Sellect all"));
		selectall.addActionListener(this);
		allocCurrencyLabel.setText(".");
		
		North north = new North();
		north.setStyle("border: none");
		mainLayout.appendChild(north);
		north.appendChild(parameterPanel);
		Rows rows = null;
		Row row = null;
		
		//parameterLayout.setWidth("800px");//Ayesha blocked 
		rows = parameterLayout.newRows();
		row = rows.newRow();
		row.appendChild(dateLabel.rightAlign());
		row.appendChild(dateField.getComponent());
		row.appendChild(ChangeButton);
		row.appendChild(assetLabel.rightAlign());
		row.appendChild(assetSearch.getComponent());
		row.appendChild(selectall);
		row.appendChild(jobLabel.rightAlign());
		row.appendChild(jobSearch.getComponent());
		row.appendChild(jobButton);
		
		South south = new South();
		south.setStyle("border: none");
		mainLayout.appendChild(south);
		south.appendChild(southPanel);
		southPanel.appendChild(allocationPanel);
		allocationPanel.appendChild(allocationLayout);
		allocationLayout.setWidth("400px");
		rows = allocationLayout.newRows();
		row = rows.newRow();
		row.appendChild(VoidButton);
		row.appendChild(ProcessButton);
	
		requestPanel.appendChild(requestLayout);
		requestPanel.setWidth("100%");
		requestPanel.setHeight("100%");
		requestLayout.setWidth("100%");
		requestLayout.setHeight("100%");
		requestLayout.setStyle("border: none");
		
		
		north = new North();
		north.setStyle("border: none");
		requestLayout.appendChild(north);
		north.appendChild(requestLabel);
		south = new South();
		south.setStyle("border: none");
		requestLayout.appendChild(south);
		south.appendChild(requestInfo.rightAlign());
		
		Center center = new Center();
		requestLayout.appendChild(center);
		center.appendChild(requestTable);
		//requestTable.setWidth("99%");
		//requestTable.setHeight("99%");
		
		ZKUpdateUtil.setWidth(requestTable, "99%");
		ZKUpdateUtil.setWidth(requestTable, "99%");
		center.setStyle("border: none");
		//
		center = new Center();
		center.setFlex(true);
		mainLayout.appendChild(center);
		center.appendChild(requestPanel);//infoPanel
		/*
		infoPanel.setStyle("border: none");
		infoPanel.setWidth("100%");
		infoPanel.setHeight("100%");
		
		north = new North();
		north.setStyle("border: none");
		north.setHeight("90%");
		infoPanel.appendChild(north);
		north.appendChild(requestPanel);
		north.setSplittable(true);*/
		
		
	}   //  jbInit

	
	/**
	 *  Dynamic Init (prepare dynamic fields)
	 *  @throws Exception if Lookups cannot be initialized
	 */
	private void dynInit() throws Exception
	{
		
	//  Asset
		int AD_Column_ID = MColumn.getColumn_ID("MP_Maintain","A_Asset_ID");        //  MP_Maintain.A_Asset_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		assetSearch = new WSearchEditor("A_Asset_ID", true, false, true, lookupBP);
		assetSearch.addValueChangeListener(this);
	
	// jobstandard
		AD_Column_ID = MColumn.getColumn_ID("MP_Maintain","MP_JobStandar_ID");        //  MP_Maintain.A_Asset_ID
		MLookup lookupjob = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		jobSearch = new WSearchEditor("MP_JobStandar_ID", true, false, true, lookupjob);
		jobSearch.addValueChangeListener(this);
		
	//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//  Translation
		statusBar.setStatusLine("Seleccione la mantencion, cambie la fecha pronosticada o genere directamente la OT ");
		statusBar.setStatusDB("");
		loadMPs();
		

	}   //  dynInit

	/**
	 *  Load Business Partner Info
	 *  - Payments
	 *  - Invoices
	 */
	private void loadMPs ()
	{		
		//log.config("Instance_ID=" +Instance_ID);
		//  Need to have both values
		
		
		/********************************
		 *  Load request table
		 *      1-TrxDate, 2-DocumentNo, (3-Currency, 4-PayAmt,)
		 *      5-ConvAmt, 6-ConvOpen, 7-Allocated
		 */
		Vector<Vector<Object>> data = new Vector<Vector<Object>>();
		StringBuffer sql = new StringBuffer("select rt.DATEDOC,rt.DATEREQUIRED,rt.DOCUMENTNO,rt.MP_OT_REQUEST_ID, rt.AD_Org_ID, rt.AD_User_ID, "+
			"rt.A_Asset_ID, rt.MP_JOBSTANDAR_ID, rt.Description, u.name, a.name as AssetName, jo.name as jobName,rl.name as PriorityRule, rt.OT_Request_Type "+
			", case when rt.requesttype='I' then 'Internal' else 'External' end , rt.owner , rt.assetcode , rt.assetname  "+  //by ayesha 
			"from MP_OT_REQUEST rt "+
			"inner join AD_User u on (rt.AD_User_ID=u.AD_User_ID) "+
			//by ayesha 
		//	"inner join A_Asset a on (rt.A_Asset_ID=a.A_Asset_ID) "+
			" left  join A_Asset a on (rt.A_Asset_ID=a.A_Asset_ID) "+
			//end  by ayesha 
			"left outer join MP_JOBSTANDAR jo on (rt.MP_JOBSTANDAR_ID=jo.MP_JOBSTANDAR_ID) " +
			"inner join AD_Ref_List rl on (rt.PriorityRule=rl.value and rl. AD_Reference_ID=154) " +
			"where rt.DocStatus='WC' and rt.processed='Y'");
		
		log.config("request=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			//pstmt.setInt(1, Instance_ID);
			String tipo=new String();
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(new Boolean(false));       //  0-Selection
				if(rs.getString(14).equals("RV"))
					tipo="Revision";
				if(rs.getString(14).equals("RP"))
					tipo="Reparacion";
				if(rs.getString(14).equals("CN"))
					tipo="Completar Niveles";
				line.add(tipo); // 1-tipo solicitud
				line.add(rs.getTimestamp(2));       //  2-fecha solicitada
				KeyNamePair pp = new KeyNamePair(rs.getInt(4), rs.getString(3));
				line.add(pp); //  3-numero documento
				line.add(rs.getTimestamp(1));  //  4-fecha doc
				KeyNamePair pp2 = new KeyNamePair(rs.getInt(6), rs.getString(10));
				line.add(pp2);  //  5-user
				KeyNamePair pp3 = new KeyNamePair(rs.getInt(7), rs.getString(11));
				line.add(pp3);      //  6-asset
				line.add(rs.getString(9)); 				//  7-description
				line.add(rs.getString(13)); //8-prioridad
				KeyNamePair pp4 = new KeyNamePair(rs.getInt(8), rs.getString(12));
				line.add(pp4);   //9 - jobstandard
				//
				
				//=============by ayesha
				line.add(rs.getString(15)); //  10
				line.add(rs.getString(16)); // 11
				line.add(rs.getString(17)); // 12
				line.add(rs.getString(18)); // 13
				//end
				
				data.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//  Remove previous listeners
		requestTable.clear();
		requestTable.getModel().removeTableModelListener(this);
		//  Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add(Msg.getMsg(Env.getCtx(), "Selected"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Type"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Date Programed"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Request No"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Date Request"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "AD_User_ID"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Asset"));
		columnNames.add("Descripcion");
		columnNames.add(Msg.getMsg(Env.getCtx(), "Priority"));
		columnNames.add(Msg.getMsg(Env.getCtx(), "Standard Job"));

		//=============by ayesha
		columnNames.add("Request Type");
		columnNames.add("Owner");		
		columnNames.add("Asset Code (External)");
		columnNames.add("Asset Name (External)");		
		//=============end by ayesha
		
		//  Set Model
		ListModelTable modelP = new ListModelTable(data);
		modelP.addTableModelListener(this);
		requestTable.setData(modelP,columnNames);
		//
		int i = 0;
		requestTable.setColumnClass(i++, Boolean.class, false);         //  0-Selection
		requestTable.setColumnClass(i++, String.class, true);			//1-tipo solicitud
		requestTable.setColumnClass(i++, Timestamp.class, false);         //  2-fecha solicitada
		requestTable.setColumnClass(i++, String.class, true);           //  3-numero documento
		requestTable.setColumnClass(i++, Timestamp.class, true);        //  4-fecha doc
		requestTable.setColumnClass(i++, String.class, true);       //  5-user
		requestTable.setColumnClass(i++, String.class, true);       //  6-asset
		requestTable.setColumnClass(i++, String.class, true);      //  7-description
		requestTable.setColumnClass(i++, String.class, true);		//8-prioridad
		requestTable.setColumnClass(i++, String.class, true);      //  9-jobstandard

		//============= by ayesha
		requestTable.setColumnClass(i++, String.class, true);      //  10-jobstandard
		requestTable.setColumnClass(i++, String.class, true);      //  11-jobstandard
		requestTable.setColumnClass(i++, String.class, true);      //  12-jobstandard
		requestTable.setColumnClass(i++, String.class, true);      //  13-jobstandard
		//=============end by ayesha
		
		

		//  Table UI
		requestTable.autoSize();
		
		requestTable.setColumnReadOnly(1, false);


		
		calculate();
	}   //  loadBPartner


	
	/**************************************************************************
	 *  Action Listener.
	 *  - MultiCurrency
	 *  - Allocate
	 *  @param e event
	 */
	public void onEvent(Event e)
	{
		log.config("");
		if (e.getTarget().equals(ProcessButton))
		{
			//ProcessButton.setEnabled(false);
			saveData();

			
		}
		else if (e.getTarget().equals(jobButton)){
			ListModelTable request = requestTable.getModel();
			int rows = request.getRowCount();
			X_MP_JobStandar job=new X_MP_JobStandar(Env.getCtx(), m_Job_ID,null);
			for (int i = 0; i < rows; i++)
			{
				if (((Boolean)request.getValueAt(i, 0)).booleanValue())
				{
					KeyNamePair pp = new KeyNamePair(job.getMP_JobStandar_ID(), job.getName());
					request.setValueAt(pp, i, 9);
					
				}
			}
			
		}
		else if (e.getTarget().equals(VoidButton)){
			voidData();
		}
		else if (e.getTarget().equals(ChangeButton)){
			ProcessButton.setEnabled(true);
			//updating rows selected
			ListModelTable request = requestTable.getModel();
			int rows = request.getRowCount();
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			for (int i = 0; i < rows; i++)
			{
				if (((Boolean)request.getValueAt(i, 0)).booleanValue())
				{
					
					request.setValueAt(DateTrx, i, 2);
					
				}
			}
		}
		else if (e.getTarget().equals(selectall)){
			ListModelTable request = requestTable.getModel();
			int rows = request.getRowCount();
			for (int i = 0; i < rows; i++)
			{		
				if(m_A_Asset_ID==0)
					request.setValueAt(selectall.isSelected(), i, 0);
				else{
					KeyNamePair pp = (KeyNamePair)request.getValueAt(i, 6);//Asset
					int Asset_ID=pp.getKey();
					if(Asset_ID==m_A_Asset_ID)
						request.setValueAt(selectall.isSelected(), i, 0);
				}
				
			}
		}
	}   //  actionPerformed

	/**
	 *  Table Model Listener.
	 *  - Recalculate Totals
	 *  @param e event
	 */
	public void tableChanged(WTableModelEvent e)
	{
		boolean isUpdate = (e.getType() ==  WTableModelEvent.CONTENTS_CHANGED);
		//  Not a table update
		if (!isUpdate)
		{
			calculate();
			return;
		}
	

		/**
		 *  Setting defaults
		 */
		if (m_calculating)  //  Avoid recursive calls
			return;
		m_calculating = true;
		

		m_calculating = false;
		calculate();
	}   //  tableChanged

	/**
	 *  Calculate Allocation info
	 */
	private void calculate ()
	{
		log.config("");
		//
		DecimalFormat format = DisplayType.getNumberFormat(DisplayType.Amount);
		Timestamp allocDate = null;
		
		
	}   //  calculate

	/**
	 *  Vetoable Change Listener.
	 *  - Business Partner
	 *  - Currency
	 * 	- Date
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		log.config(name + "=" + value);
		if (name.equals("A_Asset_ID"))
		{
			assetSearch.setValue(value);
			if (value != null)
			m_A_Asset_ID = ((Integer)value).intValue();
			
		}
		else if(name.equals("MP_JobStandar_ID"))
		{
			jobSearch.setValue(value);
			if (value != null)
			m_Job_ID = ((Integer)value).intValue();
		}
		
	}   //  vetoableChange

	
	/**************************************************************************
	 *  Save Data
	 */
	private void saveData()
	{
		
		ListModelTable request = requestTable.getModel();
		int rows = request.getRowCount();
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		Trx trx = Trx.get(Trx.createTrxName("AL"), true);
		for (int i = 0; i < rows; i++)
		{
			if (((Boolean)request.getValueAt(i, 0)).booleanValue())
			{
				KeyNamePair pp = (KeyNamePair)request.getValueAt(i, 3);//Req
				int Req_ID=pp.getKey();
				pp = (KeyNamePair)request.getValueAt(i, 6);//Asset
				int Asset_ID=pp.getKey();
				Timestamp Datetrx =(Timestamp)request.getValueAt(i, 2);//Date
				String description =(String)request.getValueAt(i, 7);//Description
				
				
				int job_id=0;
				if(request.getValueAt(i, 9)!=null){
					pp=(KeyNamePair)request.getValueAt(i, 9);//job
					job_id=pp.getKey();
				}
				
				
				//=============by ayesha
				String type =(String)request.getValueAt(i, 10);//type
				
				if(type.equals("I")) {
					
					if(Asset_ID <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Asset Not Found");
						continue;
					}									
				}
				//end
				
				   
				if(!createOT(job_id,Datetrx,description,Asset_ID, Req_ID)){
						log.log(Level.SEVERE, "OT not created #" + i);
						continue;
				}
				
				String sql="Update MP_OT_REQUEST set DocStatus='AP',MP_JobStandar_ID="+job_id
				+ " where MP_OT_REQUEST_ID="+Req_ID; 
				
				DB.executeUpdate(sql);
				
				
			}
		}
		loadMPs ();
	}   //  saveData
	
	
	/**************************************************************************
	 *  Void Data
	 */
	private void voidData()
	{
		
		ListModelTable request = requestTable.getModel();
		int rows = request.getRowCount();
		Trx trx = Trx.get(Trx.createTrxName("AL"), true);
		for (int i = 0; i < rows; i++)
		{
			if (((Boolean)request.getValueAt(i, 0)).booleanValue())
			{
				KeyNamePair pp = (KeyNamePair)request.getValueAt(i, 3);//Req
				int Req_ID=pp.getKey();
				
				String sql="Update MP_OT_REQUEST set DocStatus='VO'"
				+ " where MP_OT_REQUEST_ID="+Req_ID; 
				
				DB.executeUpdate(sql);
				
				
			}
		}
		loadMPs ();
	}   //  voidDate
	
	public boolean createOT(int Job_ID, Timestamp Datetrx,String description,int Asset_ID, int Req_ID ){
		
		//creatin header OT
		X_MP_OT newOT=new X_MP_OT(Env.getCtx(), 0,null);
		newOT.setDateTrx(Datetrx);
		newOT.setDescription(description);
		newOT.setA_Asset_ID(Asset_ID);
		newOT.setMP_JobStandar_ID(Job_ID);
		newOT.setDocStatus("DR");
		newOT.setDocAction("CO");
		newOT.setMP_OT_Request_ID(Req_ID);
		//change by shyamal OTC to MOF 
		newOT.setC_DocType_ID(MDocType.getOfDocBaseType(Env.getCtx(), "MOF")[0].getC_DocType_ID());
		if(!newOT.save())//creada nueva OT
			return false;
		
		if(!createOTTaskDetail(Job_ID,newOT))
			return false;
		
		return true;
	}
	
	public void lookChilds(int MP_ID, X_MP_OT OT){
		
		String sql = "select mp_maintain_id from mp_maintain where ischild='Y' and MP_MAINTAINPARENT_ID=?";
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement(sql,null);
			pstmt.setInt(1,MP_ID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()){
				createOTTaskDetail(rs.getInt(1),OT);
				lookChilds(rs.getInt(1),OT);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		
	}
	
	public boolean createOTTaskDetail(int Job_ID, X_MP_OT OT){
		
		String sql = "select * from MP_JOBSTANDAR_TASK where MP_JOBSTANDAR_ID=?";
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement(sql,null);
			pstmt.setInt(1,Job_ID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()){
				X_MP_OT_Task ta = new X_MP_OT_Task(Env.getCtx(), 0,null);
				//ta.setMP_Maintain_ID(MP_ID);
				ta.setAD_Org_ID(rs.getInt("AD_Org_ID"));
				ta.setMP_OT_ID(OT.getMP_OT_ID());
				ta.setDescription(rs.getString("Description"));
				ta.setDuration(rs.getBigDecimal("Duration"));
				ta.setC_UOM_ID(rs.getInt("C_UOM_ID"));
				ta.setStatus(ta.STATUS_NotStarted);
				ta.saveEx();
				
				createOTResourceDetail(rs.getInt("MP_JOBSTANDAR_TASK_ID"),ta.getMP_OT_Task_ID());
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		
		return true;
		
	}
	public boolean createOTResourceDetail(int oldTask_ID, int newTask_ID){
		
		String sql = "select * from MP_JOBSTANDAR_RESOURCE where MP_JOBSTANDAR_TASK_ID=?";
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement(sql,null);
			pstmt.setInt(1,oldTask_ID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()){
				X_MP_OT_Resource re=new X_MP_OT_Resource(Env.getCtx(), 0,null);
				re.setAD_Org_ID(rs.getInt("AD_Org_ID"));
				re.setMP_OT_Task_ID(newTask_ID);
				re.setCostAmt(rs.getBigDecimal("CostAmt"));
				re.setS_Resource_ID(rs.getInt("S_Resource_ID"));
				re.setM_BOM_ID(rs.getInt("M_BOM_ID"));
				re.setResourceQty(rs.getBigDecimal("RESOURCEQTY"));
				re.setResourceType(rs.getString("RESOURCETYPE"));
				re.set_ValueOfColumn("M_Product_ID", rs.getInt("M_Product_ID"));
				re.saveEx();
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		
		return true;
		
	}
	
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

	
	

}   //  VAllocation
