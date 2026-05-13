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
 * @work- This form to allocate advance payment with  invoice           *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WAllocationWithAdvPayment extends Window implements EventListener<Event> , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WAllocationWithAdvPayment.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList p_selectionList = new ArrayList();
	private ArrayList payList = new ArrayList();
	private ArrayList allocpayAmtList = new ArrayList();
	private ArrayList allocInvAmtList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WAllocationWithAdvPayment";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	//=====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;
	
	private Label poLabel = new Label("PO");
	private Label poField = new Label();
	
	private Label trxDateLabel = new Label("Account Date");
	private WDateEditor trxDateField = new WDateEditor();
	
	private Label totalInvAmtLabel = new Label("Total Invoice Amount To Be Allocated");
	private Label totalInvAmtField = new Label();
	
	private Label totalPayAmtLabel = new Label("Total Payment Amount To Be Allocated");
	private Label totalPayAmtField = new Label();
	
	int AD_Org_ID=0;

	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat();
	
	HashMap hm=new HashMap();
	private int				m_WindowNo;
	int C_Order_ID=0;
	boolean isPartialAllocation=false;
	ArrayList invoiceList=new ArrayList();
	int T_Bill_Checking_ID=0;

	private Groupbox grpReceivePanel = new Groupbox();
	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();
	Row rcvProductRow = null;
	Row rcvProductColRow = null;
	Panel rcvDataListPanel = new Panel();
	
	//==== Ayesha for CrMemo  @24/09/2020
	private Groupbox grpCrMemo = new Groupbox(); 
	Grid rcvCrMemoLayout = new Grid();
	Rows rcvCrMemoRows = rcvCrMemoLayout.newRows();
	Row rcvCrMemoColRow = null;
	Panel rcvCrMemoListPanel = new Panel();
	private ArrayList CrMemoList = new ArrayList();
	private ArrayList cr_selectionList = new ArrayList();
	private ArrayList allocCrAmtList = new ArrayList();
	private Label totalCrAmtLabel = new Label("Total CreditMemo Amount To Be Allocated");
	private Label totalCrAmtField = new Label();
	
	//====end  Ayesha for CrMemo
	/////////////////////////////////////////////////////////////
	
	public WAllocationWithAdvPayment(int window_no,int order_ID,ArrayList invList,boolean is_PartialAllocation,int bill_Checking_ID )
	{

		m_WindowNo=window_no;
		C_Order_ID=order_ID;
		T_Bill_Checking_ID=bill_Checking_ID;
		invoiceList=invList;
		isPartialAllocation=is_PartialAllocation;
		initForm();
		this.setHeight("100%");
		this.setWidth("90%");

		AEnv.showWindow(this);
	}
	public WAllocationWithAdvPayment(int window_no,int order_ID,ArrayList invList,boolean is_PartialAllocation )
	{

		m_WindowNo=window_no;
		C_Order_ID=order_ID;
		T_Bill_Checking_ID=0;
		invoiceList=invList;
		isPartialAllocation=is_PartialAllocation;
		initForm();
		this.setHeight("100%");
		this.setWidth("90%");

		AEnv.showWindow(this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(),m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 addInvoice();
			 for(int i=0;i<invoiceList.size();i++){
				 int inv_id=(Integer)invoiceList.get(i);
				 if(inv_id > 0)
					 addInvoiceLine(inv_id);
			 }
			 addCrMemoLine(); //================Ayesha for CrMemo
			 addReceiveLines();
			
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Date set to Login Date
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));	
		
		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
					
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09


		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();

		row1.appendCellChild(poLabel,1);
		row1.appendCellChild(poField,2);
		
		MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);		
		AD_Org_ID=ordr.getAD_Org_ID();
		poField.setValue(ordr.getDocumentNo());
		poField.setStyle("font-weight:bold;color:blue");

		row1.appendCellChild(trxDateLabel,1);
		row1.appendCellChild(trxDateField.getComponent(),2);
		
		row1.appendCellChild(totalInvAmtLabel,1);
		row1.appendCellChild(totalInvAmtField,2);
		
		row1.appendCellChild(totalPayAmtLabel,1);
		row1.appendCellChild(totalPayAmtField,2);
		//=+Ayesha for CrMemo
		row1.appendCellChild(totalCrAmtLabel,1);
		row1.appendCellChild(totalCrAmtField,2);
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;

	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		cr_selectionList.clear();
		

		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("PO");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
				
		grpReceivePanel.setStyle("height:25%; width:100%;top:17%;  position:absolute; background:#FDF5E6 ;overflow:auto");
		this.appendChild(grpReceivePanel);
		
		//=========CrMemo
		grpCrMemo.setStyle("height:25%; width:100%;top:44%;  position:absolute; background:#FDF5E6 ;overflow:auto");
		this.appendChild(grpCrMemo);
		//==========CrMemo
				
		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:24%; width:100%;top:70%;position:absolute; overflow:auto");
		this.appendChild(grptotalPanel);
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:95%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel

	private ArrayList getAdvancePayment()
	{
		ArrayList payList=new ArrayList();
		int C_Payment_ID=0;
		
		String sql = "Select C_Payment_ID from C_Payment "
				+ " where isAllocated='N' and docstatus in ('CO','CL') and C_Order_ID = "+C_Order_ID
				;

		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){	
				C_Payment_ID=rs.getInt(1);
				payList.add(C_Payment_ID);
			}
			/*rs.close();
			pstmt.close();*/
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return payList;
	}
	private ArrayList getAdvancePayment_BP(int bp_ID)
	{
		ArrayList payList=new ArrayList();
		int C_Payment_ID=0;
		
		String sql = "Select C_Payment_ID from C_Payment "
				+ " where  isAllocated='N' and docstatus in ('CO','CL') and C_BPartner_ID = "+bp_ID
				;

		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){	
				C_Payment_ID=rs.getInt(1);
				payList.add(C_Payment_ID);
			}
			/*rs.close();
			pstmt.close();*/
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return payList;
	}
	
	public void addReceiveLines() {

		if (rcvProductColRow != null) {
			rcvProductColRow.getChildren().clear();
		}
		if (rcvProductRows != null) {
			rcvProductRows.getChildren().clear();
		}
		if (rcvProductRow != null) {
			rcvProductRow.getChildren().clear();
		}
		if (rcvDataListPanel != null) {
			rcvDataListPanel.getChildren().clear();
		}
		
		p_selectionList.clear();
		payList.clear();
		allocpayAmtList.clear();

		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
				
		t = new Label("Payment No");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Payment Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Payment Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("UnAllocated Pay Amount");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Amount to be Allocated");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Advance Payment List";
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);
		
		if(T_Bill_Checking_ID > 0){
			X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
			if(!billCheck.isAdvancePayment() && billCheck.getC_Order_ID() <= 0){
				AD_Org_ID=billCheck.getAD_Org_ID();//======added on 2020-01-30
				payList=getAdvancePayment_BP(billCheck.getC_BPartner_ID());
			}
			else{
				payList=getAdvancePayment();
			}
		}
		else{
			payList=getAdvancePayment();
		}
		
		for(int i=0;i<payList.size();i++){
			int payID=(Integer)payList.get(i);
			addDisplay(payID);
		}
	} 
	
	private void addDisplay(int C_Payment_ID) {

		rcvProductColRow = rcvProductRows.newRow();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		rcvProductColRow.appendCellChild(cb,1);
		
		MPayment pay=new MPayment (Env.getCtx(),C_Payment_ID,null);
		
		Label prodlabel = new Label(pay.getDocumentNo());
		prodlabel.setStyle("font-size: 13px");
		rcvProductColRow.appendCellChild(prodlabel,2);
		
		Label payDate = new Label(""+pay.getDateAcct());
		rcvProductColRow.appendCellChild(payDate,2);
		
        rcvProductColRow.appendCellChild(new Label(""+pay.getPayAmt()),2);
        
        BigDecimal unallocatedPayAmt=pay.getPayAmt().subtract(getUnAllocatedPayAmount(C_Payment_ID));
        rcvProductColRow.appendCellChild(new Label(""+unallocatedPayAmt),2);
		
		WNumberEditor paidAmt = new WNumberEditor("paidPayAmt", false, false, true, DisplayType.Quantity, "");
		paidAmt.setReadWrite(isPartialAllocation);
		paidAmt.setValue(unallocatedPayAmt);
		paidAmt.addValueChangeListener(this);
		rcvProductColRow.appendCellChild(paidAmt.getComponent(),2);
		
		/*Checkbox cb1 = new Checkbox();
		cb1.setSelected(false);
		cb1.setEnabled(false);
		rcvProductColRow.appendChild(cb1);*/
		
		p_selectionList.add(cb);
		Vector line =new Vector();
		line.add(C_Payment_ID);
		line.add(paidAmt);
		allocpayAmtList.add(line);
		
	} // addDisplay
	
	public void addInvoice(){
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		allocInvAmtList.clear();
		
		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:100%");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		//allSelectField.addActionListener(this);*/
		
		t=new Label("Invoice No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Invoice Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);

		t=new Label("Invoice Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Unallocated Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Paid Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		/*t=new Label("Over/Under Payment");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Writeoff Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);*/

	}
	private void addInvoiceLine (int C_Invoice_ID)
	{
		productColRow =productRows.newRow();
		
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
				
		MInvoice inv=new MInvoice(Env.getCtx(),C_Invoice_ID,null);
		
		String aa="";
		        
        aa=String.valueOf(inv.getDocumentNo());
        productColRow.appendCellChild(new Label(aa),2);
                
        aa=""+inv.getDateAcct();
        productColRow.appendCellChild(new Label(aa),2);
        
        aa=""+inv.getGrandTotal();
        productColRow.appendCellChild(new Label(aa),2);
        
        BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
        productColRow.appendCellChild(new Label(""+unallocatedAmt),2);

		WNumberEditor paidAmt = new WNumberEditor("paidInvAmt", false, false, true, DisplayType.Quantity, "");
		paidAmt.setValue(Env.ZERO);
		paidAmt.addValueChangeListener(this);
		productColRow.appendCellChild(paidAmt.getComponent(),2);
		
	/*	WNumberEditor overUnderPayment = new WNumberEditor("overUnderPayment", false, false, true, DisplayType.Quantity, "");
		overUnderPayment.setReadWrite(false);
		overUnderPayment.setValue(Env.ZERO);
		overUnderPayment.addValueChangeListener(this);
		productColRow.appendChild(overUnderPayment.getComponent());
		
		WNumberEditor writeOffAmt = new WNumberEditor("writeOffAmt", false, false, true, DisplayType.Quantity, "");
		writeOffAmt.setReadWrite(false);
		writeOffAmt.setValue(Env.ZERO);
		//writeOffAmt.addValueChangeListener(this);
		productColRow.appendChild(writeOffAmt.getComponent());*/
		
		Vector line=new Vector();

		line.add(C_Invoice_ID);
		line.add(paidAmt);
		line.add(unallocatedAmt);
		//line.add(overUnderPayment);

		allocInvAmtList.add(line);

	}	//	addDisplay
	
	private BigDecimal getUnAllocatedAmount(int C_Invoice_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_invoice inv"
				    +" join C_AllocationLine al on (inv.C_Invoice_ID=al.C_invoice_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID+" and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			/*rs.close();
			pstmt.close();*/
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return alloacted;
	}
	
	private BigDecimal getUnAllocatedPayAmount(int C_Payment_ID)
	{
		BigDecimal alloacted=Env.ZERO;
		
		String sql = " Select abs(sum(al.amount))"
				    +" from 	C_Payment pay"
				    +" join C_AllocationLine al on (pay.C_Payment_ID=al.C_Payment_ID)"
				    +" join C_AllocationHdr ah on (ah.C_AllocationHdr_ID=al.C_AllocationHdr_ID)"
				    +" where pay.C_Payment_ID="+C_Payment_ID+" and ah.docstatus in ('CO','CL') ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		//pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			/*rs.close();
			pstmt.close();*/
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return alloacted;
	}
	
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			payment_isCheck();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}
	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int c_Order_ID=0;
	String approved="";

	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	
	private void payment_isCheck(){
		try{
						
			if(AD_Org_ID == 0){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Organization.");
				return;
			}
			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen1);
				return ;
			}
			
			//=================+Payment Check ==============
			
			boolean isPay_selected=false;
			
			BigDecimal totalpayment=Env.ZERO;

			for(int i=0;i<p_selectionList.size();i++){
				if (isSelectionSelected(p_selectionList.get(i)))
				{	
					isPay_selected=true;
					Vector line=(Vector)allocpayAmtList.get(i);
					int payID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					totalpayment=totalpayment.add(payamt);
					
					MPayment pay=new MPayment(Env.getCtx(),payID,null);
										
					BigDecimal ununallocatedPayAmt=pay.getPayAmt().subtract(getUnAllocatedPayAmount(payID));

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated can not be equal or less than zero for payment : "+pay.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(ununallocatedPayAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated  can not be greater than unallocated amount for payment : "+pay.getDocumentNo());
						return;
					}	
				}				
			}
			
		/*	if(!isPay_selected){
				FDialog.error(m_WindowNo, this, "FillMandatory", "No Payment Line is selected.");
				return;
			}
		*/	
			//=========++++End
		

			//=================Ayesha for CrMemo
			//boolean is_selectedCr=false;
			
			BigDecimal grandTotalCr=Env.ZERO;

			for(int i=0;i<cr_selectionList.size();i++){
				if (isSelectionSelected(cr_selectionList.get(i)))
				{	
					isPay_selected=true;
					Vector line=(Vector)allocCrAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotalCr=grandTotalCr.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					//BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			
			if(!isPay_selected){
				FDialog.error(m_WindowNo, this, "FillMandatory", "No Payment Line/ CrMemo Line is selected.");
				return;
			}
			totalpayment=totalpayment.add(grandTotalCr);
			//=============End CrMemo
			
			boolean is_selected=false;
			
			BigDecimal grandTotal=Env.ZERO;

			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{	
					is_selected=true;
					Vector line=(Vector)allocInvAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotal=grandTotal.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					//BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			
			if(!is_selected){
				FDialog.error(m_WindowNo, this, "FillMandatory", "No Invoice Line is selected.");
				return;
			}
			
			if(grandTotal.compareTo(totalpayment)!=0)
			{
				FDialog.error(m_WindowNo, this, "Error", "Total Payment amount to be allocated and Total Invoice amount to be paid must be equal.");
				return;
			}			

			/*boolean ask=FDialog.ask(m_WindowNo, this, "Do you want to allocate ? " );
			if(ask){
				payment_Save();
			}
			else{
				return;
			}*/
			
			try {
				
				FDialog.ask(m_WindowNo,this,"", " Do you want to allocate ? ", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								payment_Save();
								
							}
							else {
								return;
							}
							
					}
				});
			} 
			catch (Exception e) {
				
			}	
			
		}
		
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
		
	}

	int paymentId=0;
	int print_ID=0;
	private void payment_Save()
	{
		try
		{

			if(trxDateField.getValue() == null){
				FDialog.error(m_WindowNo, this, "FillMandatory", "Please Enter Transaction Date .");
				return;
			}
			
			Timestamp DateAcct = (Timestamp)trxDateField.getValue();

			String isPeriodOpen1= isPeriodOpen(DateAcct);
			if(isPeriodOpen1 !=null && !isPeriodOpen1.equals(""))
			{
				isPeriodOpen1="Period for Transaction Date is not opened yet,Can not continue. <br>"+isPeriodOpen1;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen1);
				return ;
			}	

//=================+Payment Check ==============
			
			boolean isPay_selected=false;
			
			BigDecimal totalpayment=Env.ZERO;

			for(int i=0;i<p_selectionList.size();i++){
				if (isSelectionSelected(p_selectionList.get(i)))
				{	
					isPay_selected=true;
					Vector line=(Vector)allocpayAmtList.get(i);
					int payID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					totalpayment=totalpayment.add(payamt);
					
					MPayment pay=new MPayment(Env.getCtx(),payID,null);
										
					BigDecimal ununallocatedPayAmt=pay.getPayAmt().subtract(getUnAllocatedPayAmount(payID));

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated can not be equal or less than zero for payment : "+pay.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(ununallocatedPayAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated  can not be greater than unallocated amount for payment : "+pay.getDocumentNo());
						return;
					}	
				}				
			}
			//------------------Ayesha for crMemo
			/* if(!isPay_selected){
				FDialog.error(m_WindowNo, this, "FillMandatory", "No Payment Line is selected.");
				return;
			} */
			
			//=========++++End

			//boolean is_selectedCr=false;
			
			BigDecimal grandTotalCr=Env.ZERO;

			for(int i=0;i<cr_selectionList.size();i++){
				if (isSelectionSelected(cr_selectionList.get(i)))
				{	
					isPay_selected=true;
					Vector line=(Vector)allocCrAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotalCr=grandTotalCr.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					//BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			
			if(!isPay_selected){
				FDialog.error(m_WindowNo, this, "FillMandatory", "No Payment Line/Cr Memo Line is selected.");
				return;
			}
			totalpayment=totalpayment.add(grandTotalCr);
			
			//- end CrMemo
			
			boolean is_selected=false;
			
			BigDecimal grandTotal=Env.ZERO;

			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{	
					is_selected=true;
					Vector line=(Vector)allocInvAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotal=grandTotal.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					//BigDecimal ununallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			
			if(!is_selected){
				FDialog.error(m_WindowNo, this, "FillMandatory", "No Invoice Line is selected.");
				return;
			}
			
			if(grandTotal.compareTo(totalpayment)!=0)
			{
				FDialog.error(m_WindowNo, this, "Error", "Total Payment amount to be allocated and Total Invoice amount to be paid must be equal.");
				return;
			}	

			

			Savepoint sp1=null;
			Boolean isCommit=true;
			info="";
	      	trx=null;
	      	trx = Trx.get(Trx.createTrxName(trxName), true);
	      //	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      //	trx.getConnection().setAutoCommit(false);
	      //	sp1=trx.setSavepoint("sp1");
	      	//set_TrxName(trx.getTrxName());
	      	
	      	trx.start();
			String paymentDocNo_str_All=""; 
			String paymentID_str_All=""; 
			boolean isHeaderSave=false;
			MAllocationHdr alloc=null;
			MAllocationHdr allocCr=null;
			boolean isHeaderSaveCr=false;

	      	if(trx.isActive())
		    {
				try
			{
					set_TrxName(trx.getTrxName());	
				for(int i=0;i<p_selectionList.size()&&isCommit !=false;i++){
					if (isSelectionSelected(p_selectionList.get(i)) && isCommit !=false)
					{	
						Vector line=(Vector)allocpayAmtList.get(i);
						int payID=(Integer)line.get(0);

						WNumberEditor payAmt=(WNumberEditor)line.get(1);
						BigDecimal payamt=(BigDecimal)payAmt.getValue();
						if(payamt.compareTo(Env.ZERO) == 0){
							continue;
						}
						if(!isHeaderSave && isCommit !=false){
							alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
							alloc.setAD_Org_ID(AD_Org_ID);
							alloc.setC_Currency_ID(322); //BDT
							alloc.setDateAcct(DateAcct);
							alloc.setDateTrx(DateAcct);
							boolean isAllocSave=alloc.save();
							if(isAllocSave){
								isHeaderSave=true;
							}
							else{
								info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
								isCommit=false;
							}
						}
						
						for(int j=0;j<m_selectionList.size() && payamt.compareTo(Env.ZERO) > 0 && isCommit !=false;j++){
							if (isSelectionSelected(m_selectionList.get(j)) && isCommit !=false)
							{	
								is_selected=true;
								Vector line1=(Vector)allocInvAmtList.get(j);
								int invID=(Integer)line1.get(0);

								WNumberEditor invAmt=(WNumberEditor)line1.get(1);
								BigDecimal invamt=(BigDecimal)invAmt.getValue();
								BigDecimal writeOffAmt=Env.ZERO;
								MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
								BigDecimal unallocatedAmt=(BigDecimal)line1.get(2);
								BigDecimal actualPayAmt=Env.ZERO;
								
								if(invamt.compareTo(Env.ZERO) == 0){
									continue;
								}
								
								if(invamt.compareTo(payamt) > 0){
									actualPayAmt=payamt;
									payAmt.setValue(Env.ZERO);
									invAmt.setValue(invamt.subtract(payamt));
									line.set(1,payAmt);
									line1.set(1,invAmt);
									line1.set(2,unallocatedAmt.subtract(actualPayAmt));
									payamt=Env.ZERO;
								}
								else{
									actualPayAmt=invamt;
									payAmt.setValue(payamt.subtract(invamt));
									invAmt.setValue(Env.ZERO);
									line.set(1,payAmt);
									line1.set(1,invAmt);
									line1.set(2,unallocatedAmt.subtract(actualPayAmt));
									payamt=payamt.subtract(invamt);
								}
								
								BigDecimal overUnderAmt=unallocatedAmt.subtract(actualPayAmt);


								if(isHeaderSave && alloc!= null && alloc.getC_AllocationHdr_ID() >0 && isCommit !=false){
									MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
									aLine.setAD_Org_ID(AD_Org_ID);
									aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
									aLine.setC_BPartner_ID(inv.getC_BPartner_ID());
									aLine.setC_Invoice_ID(inv.getC_Invoice_ID());
									aLine.setDateTrx(DateAcct);							
									aLine.setC_Payment_ID(payID);
									aLine.setAmount(actualPayAmt.negate());
									aLine.setWriteOffAmt(writeOffAmt.negate());
									aLine.setOverUnderAmt(overUnderAmt.negate());
									if(!aLine.save()){
										info=info+"\n<font color=red size=3>Error :Allocation Line not saved for inv : "+inv.getDocumentNo()+"</font>";
										isCommit=false;
									}
								}
							}
						}
					}
				}

				
				if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
					String docstatus=alloc.completeIt();
					if(docstatus.equals(alloc.DOCSTATUS_Completed)){
						alloc.setDocStatus(docstatus);
						if(!alloc.save()){
							info=info+"Allocation header not saved";
							isCommit=false;
						}
					}
					else{
						info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
						isCommit=false;
					}
				}
								
				//================CrMemo
				for(int i=0;i<cr_selectionList.size()&&isCommit !=false;i++){
					if (isSelectionSelected(cr_selectionList.get(i)) && isCommit !=false)
					{	
						Vector line=(Vector)allocCrAmtList.get(i);
						int CrMemoID=(Integer)line.get(0);
						MInvoice CrInv=new MInvoice(Env.getCtx(),CrMemoID,get_TrxName());
						WNumberEditor payAmt=(WNumberEditor)line.get(1);
						BigDecimal payamt=(BigDecimal)payAmt.getValue();
						if(payamt.compareTo(Env.ZERO) == 0){
							continue;
						}
						if(!isHeaderSaveCr && isCommit !=false){
							allocCr = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
							allocCr.setAD_Org_ID(AD_Org_ID);
							allocCr.setC_Currency_ID(322); //BDT
							allocCr.setDateAcct(DateAcct);
							allocCr.setDateTrx(DateAcct);
							boolean isAllocSave=allocCr.save();
							if(isAllocSave){
								isHeaderSaveCr=true;
							}
							else{
								info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
								isCommit=false;
							}
						}
						
						for(int j=0;j<m_selectionList.size() && payamt.compareTo(Env.ZERO) > 0 && isCommit !=false;j++){
							if (isSelectionSelected(m_selectionList.get(j)) && isCommit !=false)
							{	
								is_selected=true;
								Vector line1=(Vector)allocInvAmtList.get(j);
								int invID=(Integer)line1.get(0);
								BigDecimal creditMemoAmt=payamt;
								
								WNumberEditor invAmt=(WNumberEditor)line1.get(1);
								BigDecimal invamt=(BigDecimal)invAmt.getValue();
								BigDecimal writeOffAmt=Env.ZERO;
								MInvoice billInv=new MInvoice(Env.getCtx(),invID,null);
								BigDecimal unallocatedAmt=(BigDecimal)line1.get(2);
								BigDecimal actualPayAmt=Env.ZERO;
								
								if(invamt.compareTo(Env.ZERO) == 0){
									continue;
								}
								BigDecimal alloc_amt=Env.ZERO;
								
								if(invamt.compareTo(Env.ZERO) <= 0)
									continue;
								//if(invamt.compareTo(unallocatedAmt) > 0) 
									//invamt = unallocatedAmt;
							
								if(creditMemoAmt.compareTo(invamt) > 0){
									alloc_amt=invamt;
									
									payAmt.setValue(payamt.subtract(invamt));
									invAmt.setValue(Env.ZERO);
									line.set(1,payAmt);
									line1.set(1,invAmt);
									line1.set(2,unallocatedAmt.subtract(alloc_amt));
									payamt=payamt.subtract(invamt);
								}
								else{
									alloc_amt=creditMemoAmt;
									
									payAmt.setValue(Env.ZERO);
									invAmt.setValue(invamt.subtract(payamt));
									line.set(1,payAmt);
									line1.set(1,invAmt);
									line1.set(2,unallocatedAmt.subtract(alloc_amt));
									payamt=Env.ZERO;
								}
								creditMemoAmt=creditMemoAmt.subtract(alloc_amt);

								BigDecimal overUnderAmt=unallocatedAmt.subtract(alloc_amt);
								BigDecimal overUnderAmt1=payamt.subtract(alloc_amt);
								
								
								if(isHeaderSaveCr && allocCr!= null && allocCr.getC_AllocationHdr_ID() >0 && isCommit !=false){
									MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
									aLine.setAD_Org_ID(billInv.getAD_Org_ID());
									aLine.setC_AllocationHdr_ID(allocCr.getC_AllocationHdr_ID());		
									aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
									aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
									aLine.setDateTrx(DateAcct);							
									aLine.setAmount(alloc_amt.negate());
									aLine.setWriteOffAmt(writeOffAmt.negate());
									aLine.setOverUnderAmt(overUnderAmt.negate());
								
									
									if(!aLine.save()){
										info=info+"\n<font color=red size=3>Error :Allocation Line not saved for invoice : "+billInv.getDocumentNo()+"</font>";
										isCommit=false;
									}
								
									MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
									aLine1.setAD_Org_ID(CrInv.getAD_Org_ID());
									aLine1.setC_AllocationHdr_ID(allocCr.getC_AllocationHdr_ID());		
									aLine1.setC_BPartner_ID(CrInv.getC_BPartner_ID());
									aLine1.setC_Invoice_ID(CrInv.getC_Invoice_ID());
									aLine1.setDateTrx(DateAcct);							
									aLine1.setAmount(alloc_amt);
									aLine1.setWriteOffAmt(writeOffAmt);
									aLine1.setOverUnderAmt(overUnderAmt1);
								
									
									if(!aLine1.save()){
										info=info+"\n<font color=red size=3>Error :Allocation Line not saved for "+CrInv.getDocumentNo()+"</font>";
										isCommit=false;
									}
									
								}
							}
						}
					}
				}
				
				if(allocCr!= null && allocCr.getC_AllocationHdr_ID() >0){
					String docstatus=allocCr.completeIt();
					if(docstatus.equals(allocCr.DOCSTATUS_Completed)){
						allocCr.setDocStatus(docstatus);
						if(!allocCr.save()){
							info=info+"Allocation header not saved";
							isCommit=false;
						}
					}
					else{
						info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
						isCommit=false;
					}
				}
				
				//============End CrMemo
				
				
				if(isCommit!=false){
					//trx.getConnection().commit();
					trx.commit();
					info=info+"Allocation Done Successfully. ";
					FDialog.info(m_WindowNo, this,info);
					dispose();
				}
				else{
					FDialog.info(m_WindowNo, this, "Allocation not done.Please try Again. <br>"+info);
					/*if(sp1 !=null)
					{
						try
						{
							trx.getConnection().rollback(sp1);
						}
						catch(Exception e1)
						{
							//System.out.println("Excep111"+e1.getMessage());
						}
					}*/
					try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}
				}
						
			}
			catch(Exception ex)
			{
				isSave=false;
				/*if(sp1 !=null)
				{
					try
					{
						trx.getConnection().rollback(sp1);
					}
					catch(Exception e1)
					{
						//System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.info(m_WindowNo, this, "Allocation not done.Please try Again.");
				}*/
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					//System.out.println("Excep111"+e1.getMessage());
				}
				FDialog.info(m_WindowNo, this, "Allocation not done.Please try Again.");
				
			
				
			}
			//isSave=true;
			finally{
				if(trx != null){
					  trx.close();
					  trx = null;
				}
				set_TrxName(null);
			 }
		    }
			else { // Transaction is not active
				FDialog.info(m_WindowNo, this, "<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>");
			}	
	
		
		}
		catch (Exception e1) 
		{
			e1.printStackTrace();
			FDialog.info(m_WindowNo, this, "Allocation not done.Please try Again.");
		}
		finally{
				if(trx != null){
					trx.close();
					trx = null;
				}
				set_TrxName(null);
		   }		
	}
	
	
	private void cmd_selection (Object source)
	{

	}	//	cmd_selection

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
	}
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();	
		
		if (name.equals("paidInvAmt")){
			
			BigDecimal totalpayment=Env.ZERO;

			for(int i=0;i<p_selectionList.size();i++){
				if (isSelectionSelected(p_selectionList.get(i)))
				{	
					Vector line=(Vector)allocpayAmtList.get(i);
					int payID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					totalpayment=totalpayment.add(payamt);
					
					MPayment pay=new MPayment(Env.getCtx(),payID,null);
										
					BigDecimal ununallocatedPayAmt=pay.getPayAmt().subtract(getUnAllocatedPayAmount(payID));

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated must be greater than zero for payment : "+pay.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(ununallocatedPayAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated  can not be greater than unallocated amount for payment : "+pay.getDocumentNo());
						return;
					}	
				}				
			}
			//----------Ayesha for CrMemo
			BigDecimal grandTotalCr=Env.ZERO;

			for(int i=0;i<cr_selectionList.size();i++){
				if (isSelectionSelected(cr_selectionList.get(i)))
				{	
					
					Vector line=(Vector)allocCrAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotalCr=grandTotalCr.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
				//	BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			//totalpayment=totalpayment.add(grandTotalCr);
			//End Crmemo

					
			BigDecimal grandTotal=Env.ZERO;

			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{	
					Vector line=(Vector)allocInvAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotal=grandTotal.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount must be greater than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			
			totalPayAmtField.setValue(""+totalpayment);
			totalInvAmtField.setValue(""+grandTotal);
			totalCrAmtField.setValue(""+grandTotalCr);

		}
		else if (name.equals("paidPayAmt")){
			BigDecimal totalpayment=Env.ZERO;

			for(int i=0;i<p_selectionList.size();i++){
				if (isSelectionSelected(p_selectionList.get(i)))
				{	
					Vector line=(Vector)allocpayAmtList.get(i);
					int payID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					totalpayment=totalpayment.add(payamt);
					
					MPayment pay=new MPayment(Env.getCtx(),payID,null);
										
					BigDecimal ununallocatedPayAmt=pay.getPayAmt().subtract(getUnAllocatedPayAmount(payID));

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated must be greater than zero for payment : "+pay.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(ununallocatedPayAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated  can not be greater than unallocated amount for payment : "+pay.getDocumentNo());
						return;
					}	
				}				
			}
			//----------Ayesha for CrMemo
			BigDecimal grandTotalCr=Env.ZERO;

			for(int i=0;i<cr_selectionList.size();i++){
				if (isSelectionSelected(cr_selectionList.get(i)))
				{	
					
					Vector line=(Vector)allocCrAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotalCr=grandTotalCr.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					//BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			//totalpayment=totalpayment.add(grandTotalCr);
			//End Crmemo
					
			BigDecimal grandTotal=Env.ZERO;

			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{	
					Vector line=(Vector)allocInvAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotal=grandTotal.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount must be greater than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			
			totalPayAmtField.setValue(""+totalpayment);
			totalInvAmtField.setValue(""+grandTotal);
			totalCrAmtField.setValue(""+grandTotalCr);
		}
		//================Ayesha for CrMemo
		else if (name.equals("paidCrAmt")) {
			BigDecimal totalpayment=Env.ZERO;

			for(int i=0;i<p_selectionList.size();i++){
				if (isSelectionSelected(p_selectionList.get(i)))
				{	
					Vector line=(Vector)allocpayAmtList.get(i);
					int payID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					totalpayment=totalpayment.add(payamt);
					
					MPayment pay=new MPayment(Env.getCtx(),payID,null);
										
					BigDecimal ununallocatedPayAmt=pay.getPayAmt().subtract(getUnAllocatedPayAmount(payID));

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated must be greater than zero for payment : "+pay.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(ununallocatedPayAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Amount to be allocated  can not be greater than unallocated amount for payment : "+pay.getDocumentNo());
						return;
					}	
				}				
			}
			//----------Ayesha for CrMemo
			BigDecimal grandTotalCr=Env.ZERO;

			for(int i=0;i<cr_selectionList.size();i++){
				if (isSelectionSelected(cr_selectionList.get(i)))
				{	
					
					Vector line=(Vector)allocCrAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotalCr=grandTotalCr.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=inv.getGrandTotal().subtract(getUnAllocatedAmount(invID));
					//BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be equal or less than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			//totalpayment=totalpayment.add(grandTotalCr);
			//End Crmemo
					
			BigDecimal grandTotal=Env.ZERO;

			for(int i=0;i<m_selectionList.size();i++){
				if (isSelectionSelected(m_selectionList.get(i)))
				{	
					Vector line=(Vector)allocInvAmtList.get(i);
					int invID=(Integer)line.get(0);

					WNumberEditor payAmt=(WNumberEditor)line.get(1);
					BigDecimal payamt=(BigDecimal)payAmt.getValue();
					grandTotal=grandTotal.add(payamt);
					
					MInvoice inv=new MInvoice(Env.getCtx(),invID,null);
										
					BigDecimal unallocatedAmt=(BigDecimal)line.get(2);

					if(payamt.compareTo(Env.ZERO)<=0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount must be greater than zero for invoice : "+inv.getDocumentNo());
						return;
					}
					
					if(payamt.compareTo(unallocatedAmt)>0)
					{
						FDialog.error(m_WindowNo, this, "Error", "Paid amount can not be greater than unallocated amount for invoice : "+inv.getDocumentNo());
						return;
					}	
				}				
			}
			
			totalPayAmtField.setValue(""+totalpayment);
			totalInvAmtField.setValue(""+grandTotal);
			totalCrAmtField.setValue(""+grandTotalCr);
		}
	}   //  vetoableChange
	
		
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

	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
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
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	
	public boolean printPayment(int C_AlloocationHdr_ID,String C_Payment_ID) {

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Cheque Print Format With Allocation' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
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
			para.setParameterName("C_AllocationHdr_ID");
			para.setP_Number(C_AlloocationHdr_ID);
			para.setInfo("C_AllocationHdr_ID");
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		
		m_pi = new ProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		
		try{
			trx1 = Trx.get(Trx.createTrxName(get_TrxName()), true);
			ReportStarter pp = new ReportStarter();
			boolean isprint=pp.startProcess(Env.getCtx(), m_pi, trx1);
			if(isprint){
				//try {
					String updateSql = "Update C_Payment set isprinted='Y' where C_Payment_ID in ("+C_Payment_ID+")" ;
					int a=DB.executeUpdate(updateSql);		
				//} catch (Exception e) {
				//	e.printStackTrace();
				//}
			}
			else{
				//try {
					String updateSql = "Update C_Payment set R_PnRef_DC='' where C_Payment_ID="+C_Payment_ID ;
					int a=DB.executeUpdate(updateSql);		
				//} catch (Exception e) {
					//e.printStackTrace();
				//}
				
			}
			trx1.commit();
			trx1.close();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		finally{
			if(trx1 != null){
				trx1.close();
				trx1 = null;
			}
	   }		
		return true;
	}  	
	
	//==============Added by Ayesha for CrMemo
	private void addCrMemoLine() {
		if (rcvCrMemoColRow != null) {
			rcvCrMemoColRow.getChildren().clear();
		}
		if (rcvCrMemoRows != null) {
			rcvCrMemoRows.getChildren().clear();
		}
		if (rcvCrMemoListPanel != null) {
			rcvCrMemoListPanel.getChildren().clear();
		}
		
		p_selectionList.clear();
		payList.clear();
		allocpayAmtList.clear();
		CrMemoList.clear();
		allocCrAmtList.clear();

		rcvCrMemoColRow = rcvCrMemoRows.newRow();
		
		rcvCrMemoColRow.setStyle("background:#F5F5F5");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t,1);
				
		t = new Label("CrMemo No");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t,2);
		
		t = new Label("CrMemo Date");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t,2);
		
		t = new Label("CrMemo Amount");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t,2);
		
		t = new Label("UnAllocated Pay Amount");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t,2);
		
		t = new Label("Amount to be Allocated");
		t.setStyle("font-weight:bold");
		rcvCrMemoColRow.appendCellChild(t,2);
		
		grpCrMemo.getChildren().clear();

		grpCrMemo.appendChild(rcvCrMemoListPanel);
		rcvCrMemoListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvCrMemoListPanel.appendChild(rcvCrMemoLayout);

		String title1="Credit Memo List";
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpCrMemo.appendChild(title);
		
		int C_DocType_ID = getInv_DocType();
		if(T_Bill_Checking_ID > 0){
			X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,null);
			if(!billCheck.isAdvancePayment() && billCheck.getC_Order_ID() <= 0){
				AD_Org_ID=billCheck.getAD_Org_ID();//======added on 2020-01-30
				CrMemoList= getCrMemo_BP(billCheck.getC_BPartner_ID(),C_DocType_ID);
			}
			else{
				CrMemoList= getCrMemo(C_DocType_ID);
			}
		}
		else{
			CrMemoList= getCrMemo(C_DocType_ID);
		}
		
		for(int i=0;i<CrMemoList.size();i++){
			int crMemo_id=(Integer)CrMemoList.get(i);
			addDisplayCrMemo(crMemo_id);
		}
		
	}
	private void addDisplayCrMemo(int crMemo_id) {
		
		MInvoice Crmemo = new MInvoice(Env.getCtx(), crMemo_id, null);
		BigDecimal unallocatedPayAmt=Crmemo.getGrandTotal().subtract(getUnAllocatedAmount(crMemo_id));
		if(unallocatedPayAmt.signum()!=0) {
		rcvCrMemoColRow = rcvCrMemoRows.newRow();

		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
		rcvCrMemoColRow.appendCellChild(cb,1);
		
		
		Label prodlabel = new Label(Crmemo.getDocumentNo());
		prodlabel.setStyle("font-size: 13px");
		rcvCrMemoColRow.appendCellChild(prodlabel,2);
		
		Label payDate = new Label(""+Crmemo.getDateAcct());
		rcvCrMemoColRow.appendCellChild(payDate,2);
		
        rcvCrMemoColRow.appendCellChild(new Label(""+Crmemo.getGrandTotal()),2);
        
      //  BigDecimal unallocatedPayAmt=Crmemo.getGrandTotal().subtract(getUnAllocatedAmount(crMemo_id));
        if(unallocatedPayAmt.signum()==0)
        	unallocatedPayAmt=Env.ZERO;
        
        
        rcvCrMemoColRow.appendCellChild(new Label(""+unallocatedPayAmt),2);
		
		WNumberEditor paidAmt = new WNumberEditor("paidCrAmt", false, false, true, DisplayType.Quantity, "");
		paidAmt.setReadWrite(isPartialAllocation);
		paidAmt.setValue(unallocatedPayAmt);
		paidAmt.addValueChangeListener(this);
		rcvCrMemoColRow.appendCellChild(paidAmt.getComponent(),2);
		
		/*Checkbox cb1 = new Checkbox();
		cb1.setSelected(false);
		cb1.setEnabled(false);
		rcvCrMemoColRow.appendChild(cb1);*/
		
		cr_selectionList.add(cb);
		Vector line =new Vector();
		line.add(crMemo_id);
		line.add(paidAmt);
		allocCrAmtList.add(line);
		}
				
	}
	
	private ArrayList getCrMemo_BP(int bp_ID, int C_DocType_ID) {
		ArrayList CrList=new ArrayList();
		int C_Invoice_ID=0;
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		String sql = 
				
			"	select c_invoice_id from c_invoice "
		//	+"	where c_doctype_id  in( select c_doctype_id from c_doctype where docbasetype in ('ARC','APC') " 
			+"	where c_doctype_id = " +C_DocType_ID
		//	+"	and isActive='Y' and ad_client_id = "+AD_Client_ID+") "
			+"	and ad_client_id = "+AD_Client_ID+" and docstatus in ('CO','CL') "
			+"	and C_BPartner_ID = "+bp_ID ;
			
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		try 
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){	
				C_Invoice_ID=rs.getInt(1);
				CrList.add(C_Invoice_ID);
			}
			
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return CrList;
	}
	
	private ArrayList getCrMemo(int C_DocType_ID) {
		ArrayList CrList=new ArrayList();
		int C_Invoice_ID=0;
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		String sql = 
				
			"	select c_invoice_id from c_invoice "
			//+"	where c_doctype_id  in( select c_doctype_id from c_doctype where docbasetype in ('ARC','APC') "
			+"	where c_doctype_id = "+ C_DocType_ID
			//+"	and isActive='Y' and ad_client_id = "+AD_Client_ID+") "
			+"	and ad_client_id = "+AD_Client_ID+" and docstatus in ('CO','CL') "
			+" and C_Order_ID = "+C_Order_ID ;
			
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		try 
		{
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while(rs.next()){	
				C_Invoice_ID=rs.getInt(1);
				CrList.add(C_Invoice_ID);
			}
			
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return CrList;
	}
	private int getInv_DocType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='APC' and isActive='Y' and AD_Client_ID="+AD_Client_ID;
			
			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next())
			{
				C_DocType_ID=rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		}
		catch (SQLException e1)
		{
			log.log(Level.SEVERE,"", e1);
		}
		
		return C_DocType_ID;
	}
	
	
	
}
