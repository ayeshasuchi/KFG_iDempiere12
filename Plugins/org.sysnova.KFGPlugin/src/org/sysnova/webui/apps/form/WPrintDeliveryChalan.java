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
 * 	WPrintDeliveryChalan
 *  This class represents the Sales Order Selection Form 
 *
 * 
 * 
 * @author	Masud @Sysnova.com
 * @date	Oct 13 , 2010
*/

package org.sysnova.webui.apps.form;

import java.io.File;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.PrintDeliveryChalan;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radiogroup;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;

//##################### Start: T20 ##################

import org.adempiere.report.jasper.ReportStarter;
/// unused packages
/*
import org.adempiere.webui.apps.AEnv;
import java.io.FileInputStream;
import java.math.BigDecimal;
import java.sql.Savepoint;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Map;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.SimplePDFViewer;
import org.compiere.grid.ed.VPAttribute1;
import org.zkoss.zul.Radio;
import org.compiere.model.MRole;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.adempiere.webui.editor.WEditor;
import org.compiere.model.MLookupFactory;
import org.compiere.util.DisplayType;
import org.adempiere.webui.window.FDialog1;
import java.util.Set;
import java.util.Vector;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.window.SimplePDFViewer;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
*/
//##################### End: T20 ####################

/*
 * 
 * This Form is to Print Sales Invoice
 * @author Masud @sysnova.com
 * @version v 1.0   2010/10/14 09:00 AM  Masud
 *  
 */
public class WPrintDeliveryChalan extends PrintDeliveryChalan implements IFormController, EventListener<Event>  
{
	private static final long serialVersionUID = 1L;	

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WPrintDeliveryChalan.class);
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	//private WEditor orgField;
	private Label salesorderLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
		
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;

	private String info="";
	
	private Listbox salesorderField = new Listbox();
	private Listbox orgField = new Listbox();
		
		
	Panel parameterPanel = new Panel();
		
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; 
	boolean isSave=false;
	String versionNo="v 2.0 RifatHim@10 Feb 2015";
	int AD_Client_ID=0;
	int orgID=0; 
	boolean isEntered=false; 
	 private String description;
	 private HashMap summaryMap=new HashMap(); 
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	Object orgFieldvalue = null;

	/////////////////////////////////////////////////////////////
	
	public WPrintDeliveryChalan()
	{
		//log.info("");
				Env.setContext(Env.getCtx(), m_WindowNo, "", "");
				try
				{
					 confirmPanel = new ConfirmPanel(true);
					 dynParameter();
					//	Top Selection Panel
					 int StatusID =getStatusID();
					 if(StatusID==0)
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
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	/*
	protected void initForm()
	{
		//log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 int StatusID =getStatusID();
			 if(StatusID==0)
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
	}*/	//	init

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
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
	//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		 
			int status_id=0; 
		 
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{	
		
		orgLabel.setValue("Organization"); //
		orgLabel.setTooltiptext(versionNo); // 
		salesorderLabel.setValue("Sales Order");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Sales Order Date"));
		
		Caption caption = new Caption("Sales Order Selection");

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
		
		//Date
		//row1.appendChild(dateLabel.rightAlign());
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),3);
		
		KeyNamePair[] orgKeyNamePair = getOrganization();
		orgField.setRows(1);
		orgField.setMold("select");
		
		for (int i = 0; i < orgKeyNamePair.length; i++)
		{
			orgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
		}
		
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField,3);
		orgField.addEventListener(Events.ON_SELECT, this);
		//row1.appendChild(orgField.getComponent());

		////////////
			
		//row1 = rows.newRow();
		//KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		row1 = rows.newRow();	
		KeyNamePair[] wareHouseKeyNamePair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, ""));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        wareHouseKeyNamePair=retValue;

		salesorderField.setRows(1);
		salesorderField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			salesorderField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		
		
		row1.appendCellChild(salesorderLabel,1);
		row1.appendCellChild(salesorderField,3);
			
	    grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	/*
	 * @date 
	 */
	
	private KeyNamePair[] getOrganization()
	{
		String sql = ""+
			"SELECT org.ad_org_id,org.name  FROM AD_Org org " +
			"JOIN AD_OrgInfo info on (org.ad_org_id = info.ad_org_id) " +
			"where " + 
			"info.ad_orgtype_id = (SELECT ad_orgtype_id FROM AD_OrgType where name like '%Sales%')" +
			"order by name" ;

		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	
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
			
			ListItem listitemorg = orgField.getSelectedItem();
			KeyNamePair orgKeyNamepair = (KeyNamePair)listitemorg.getValue();
		   if(listitemorg != null)
		   {	   
			orgFieldvalue= orgKeyNamepair.getKey();
			AD_Org_ID=Integer.valueOf( orgFieldvalue+"").intValue();
					
			KeyNamePair[] ware = null;
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			ArrayList<KeyNamePair> list = getSalesOrder(""+AD_Org_ID,DateTrx);
			KeyNamePair[] retvalue = new KeyNamePair[list.size()];
			
			list.toArray(retvalue);
	        ware=retvalue;
	        salesorderField.removeAllItems();
			dispose();
			
			for (int i = 0; i < ware.length; i++)
			{
				salesorderField.appendItem(ware[i].getName(), ware[i]);
			}
		   }	
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
			//System.out.println("confirmPanel.getButton(Ok)");
			//
			System.out.println("isEntereded::"+isEntered);
	
			try 
			{				
				String orderno="";
				Integer order =null;
				ListItem orderlistitem = salesorderField.getSelectedItem();
				KeyNamePair orderKeyNamePair = (KeyNamePair)orderlistitem.getValue();
				order = orderKeyNamePair.getKey();
				orderno=orderKeyNamePair.getName();
				String[] temp;
				//String orderno="";
				if(order != -1)
				{
					String delimeter = "-";
					temp = orderno.split(delimeter);
					printInvoice(temp[0]);
					
				}
				else
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Select An Order to print corresponding Invoice.");
					isEntered=false;//
					return;
				}
				
			
			} catch (Exception e1) 
			{
				e1.printStackTrace();
			}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	
		else
		{
			/*if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				//createMainPanel();
				enableOK();
			} */
			enableOK();
		}
	}	//	actionPerformed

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

	
	/*
	 * 
	 * Print the shipments
	 */

	public void printInvoice(String m_DocumentNo) 
	{
		//String m_DocumentNo="";
		List<File> pdfList = new ArrayList<File>();
		int counter = 0;
		String sql="";
		String sql1="";
		int C_Order_ID = 0;
		int C_Invoice_ID = 0;
		int AD_PrintFormat_ID=1000005;
		String documentNO="";
		//StringBuffer sql = new StringBuffer("");
		System.out.println("Document no = "+m_DocumentNo);
	  try
		{
		  sql=" SELECT"+ 
			//-- C_Invoice_ID
			" C_Order_ID"+  //1
			" FROM C_Order "+
			//get documentNo
			" WHERE " +
			" documentno = '"+m_DocumentNo+"' and issotrx='Y'" +
			 "";		  
		        PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				C_Order_ID=rs.getInt(1);
			}
			System.out.println("C_Order_ID="+C_Order_ID);
			//11 Oct 10
			sql1="SELECT"+ 
			//-- C_Invoice_ID
			" C_Invoice_ID,DocumentNO"+  //1
			" FROM C_Invoice "+
			//get documentNo
			" WHERE " +
			" C_Order_ID = '"+C_Order_ID+"' and issotrx='Y'" +
			 "";
			//System.out.println("sql1::"+sql1);
			pstmt = DB.prepareStatement(sql1.toString(), null);
			ResultSet rs1 = pstmt.executeQuery();
			while (rs1.next())
			{
				C_Invoice_ID=rs1.getInt(1);
				documentNO=rs1.getString(2);
			}
			System.out.println("C_Invoice_ID="+C_Invoice_ID);
			rs.close();
			rs1.close();
			pstmt.close();
			
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
				
		if(C_Invoice_ID !=0)
		{
			/**
			 * Rifat block for new jasper report.
			 * 
			//System.out.println("Shipment no["+documentNo+"]printed");
			//ReportCtl.startDocumentPrint(ReportEngine.INVOICE, C_Invoice_ID, false);
			//ReportEngine re = ReportEngine.get (Env.getCtx(), ReportEngine.INVOICE, C_Invoice_ID);
			//re.print();
			ReportEngine re = ReportEngine.get (Env.getCtx(), ReportEngine.INVOICE, C_Invoice_ID);
			boolean printed = false;
			System.out.println("OK-1");
			pdfList.add(re.getPDF());
			counter++;
			System.out.println("OK-2");
			printed = true;
						
			if (pdfList.size() > 1) {
				try {
					File outFile = File.createTempFile("WPrintDeliveryChalan", ".pdf");					
					AEnv.mergePdf(pdfList, outFile);

					Clients.showBusy(null, false);
					Window win = new SimplePDFViewer("Sales Invoice", new FileInputStream(outFile));
					win.setAttribute(Window.MODE_KEY, Window.MODE_HIGHLIGHTED);
					SessionManager.getAppDesktop().showWindow(win, "center");
				} catch (Exception e) {
					log.log(Level.SEVERE, e.getLocalizedMessage(), e);
				}
			} else if (pdfList.size() > 0) {
				Clients.showBusy(null, false);
				try {
					Window win = new SimplePDFViewer("Sales Invoice", new FileInputStream(pdfList.get(0)));
					win.setAttribute(Window.MODE_KEY, Window.MODE_OVERLAPPED);
					SessionManager.getAppDesktop().showWindow(win, "center");
				} catch (Exception e)
				{
					log.log(Level.SEVERE, e.getLocalizedMessage(), e);
				}
			}
			*/
			printreport(documentNO);
		}
		else
		{
			FDialog.error(m_WindowNo, form, "Error", "NO Invoice found.");
		}
	}
	
	/**
	 * @Rifat aded for new jaser report.
	 */
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx2 = null;
	String trxName2=Trx.createTrxName("kfgPrintformate"); 
	Properties ctx = Env.getCtx();
	public boolean printreport(String invDocumentNo) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Invoice delivery chalan' ";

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
			para = new MPInstancePara(Env.getCtx(),
					instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocumentNo");
			para.setP_String(invDocumentNo);
			para.setInfo(invDocumentNo);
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
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx2 = null;
		trx2 = Trx.get(Trx.createTrxName(trxName2), true);
		pp.startProcess(ctx, m_pi, trx2);
		trx2.commit();
		trx2.close();

		return true;
	} // init
	

}
