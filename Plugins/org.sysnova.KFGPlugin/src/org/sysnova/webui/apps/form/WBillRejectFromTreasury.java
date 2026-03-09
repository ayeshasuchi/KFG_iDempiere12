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
 * @work- This form to create payment for one or more than one invoice  *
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
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import java.util.Properties;
import java.util.Vector;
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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.window.FDialog;
import org.adempiere.webui.window.FDialog1;

import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MBillChecking;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;

import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;

import org.compiere.model.X_T_Bill_Checking;
import org.compiere.model.X_T_Bill_MR;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.apps.AEnv;

public class WBillRejectFromTreasury extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WBillRejectFromTreasury.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WBillPaymentAndAllocation";
		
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
	private Label orgNameLabel = new Label();

	private WEditor orgField;
		
	private Label billDocNoLabel = new Label("ERP DocNo");
	private Label billDocNoField = new Label();
	
	private Label poNoLabel = new Label("Purchase Order");
	private Label poNoField = new Label();

	private Label billTypeLabel = new Label("Bill Type");
	private Label billTypeField = new Label();
	
	private Label trxDateLabel = new Label("Account Date");
	private WDateEditor trxDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private Label bpartnerFieldLabel = new Label();
	
	private Label payAmtLabel = new Label("Net Payable Amount");
	private Label payAmtField = new Label();

	
	private Label descLabel = new Label("Description");
	private Textbox descField = new Textbox();
	
	private Label billNoLabel = new Label("Bill No");
	private Label billNoField = new Label();

	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";
	
	ArrayList billInv_List = new ArrayList();
	int T_Bill_Checking_ID=0;
	private int	m_WindowNo=0;
	boolean isEntered = false;

	/////////////////////////////////////////////////////////////
	
	public WBillRejectFromTreasury()
	{
	}

	public WBillRejectFromTreasury(int window_no,int bill_Checking_ID)
	{
		m_WindowNo=window_no;
		T_Bill_Checking_ID=bill_Checking_ID;
		//invoiceList=invList;
		initForm();
		this.setHeight("50%");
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
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 addInvoice();
			 billInv_List=getBillInvoice();
			 for(int i=0;i<billInv_List.size();i++){
				 Vector line=(Vector)billInv_List.get(i);
				 int inv_ID=(Integer)line.get(0);
				 int allocationHeader_ID=(Integer)line.get(1);

				 addInvoiceLine(inv_ID,allocationHeader_ID);

			 }
			
			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getBillInvoice(){
		ArrayList data1=new ArrayList();

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = "Select inv.C_Invoice_ID,ah.C_AllocationHdr_ID\n" + 
				"\n" + 
				"from 	C_Invoice inv\n" + 
				"	join C_DocType dt on (dt.C_DocType_ID = inv.C_DocType_ID)\n" + 
				"	Left join C_AllocationLine al on (al.C_Invoice_ID = inv.C_Invoice_ID)\n" + 
				"	Left join C_AllocationHdr ah on (al.C_AllocationHdr_ID = ah.C_AllocationHdr_ID and ah.docstatus in ('CO') )\n" + 
				"\n" + 
				"where 	inv.docstatus in ('CO') \n" + 
				"	and POReference like 'BillCheck:%' \n"+
				" 	and trim(split_part(inv.POReference,':',2))='"+T_Bill_Checking_ID+"'\n" + 
				"	and charat(dt.docbasetype::character varying, 3)::text = 'C'::text ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line=new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));

				data1.add(line);
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return data1;
	}
	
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
		
		MBillChecking bill=new MBillChecking(Env.getCtx(),T_Bill_Checking_ID,null);
		MBPartner bp=new MBPartner(Env.getCtx(),bill.getC_BPartner_ID(),null);
		MOrg org=new MOrg(Env.getCtx(),bill.getAD_Org_ID(),null);

		row1 = rows.newRow();
		
		row1.appendChild(billDocNoLabel);
		row1.appendChild(billDocNoField);
		billDocNoField.setValue(bill.getDocumentNo());
		
		row1.appendChild(orgLabel);
		row1.appendChild(orgNameLabel);
		orgNameLabel.setValue(org.getName());
		
		row1.appendChild(bpartnerLabel);
		row1.appendChild(bpartnerFieldLabel);
		bpartnerFieldLabel.setValue(bp.getValue()+"-"+bp.getName());

		row1 = rows.newRow();

		row1.appendChild(billTypeLabel);
		row1.appendChild(billTypeField);
		billTypeField.setValue(bill.getbillType());
		
		row1.appendChild(billNoLabel);
		row1.appendChild(billNoField);
		billNoField.setValue(bill.getBill_Number());
	//	billNoField.setStyle("font-weight:bold;color:blue");
		
		row1.appendChild(payAmtLabel);
		row1.appendChild(payAmtField);
		payAmtField.setValue(""+bill.getnet_payable());
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();		
		row1 = rows.newRow();
		
		//Description
		descLabel.setValue("Description");
		descField = new Textbox();
		descField.setValue("");
		descField.setMultiline(true);
		row1.appendChild(descLabel);
		descField.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendChild(descField);
		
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

		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("Bill Info");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
				
		Caption title2 = new Caption("Invoice Credit Memo And Allocation");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:54%; width:97%;left:0%;position:absolute; overflow:auto");
		this.appendChild(grptotalPanel);;
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:80%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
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
		
		Caption title2 = new Caption("Invoice");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:96%; width:98%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow =productRows.newRow();
		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);
		
		t=new Label("Invoice Credit Memo No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Business Partner");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);

		t=new Label("Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);
		
		t=new Label("Allocation No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);


	}
	private void addInvoiceLine (int inv_ID,int allocationHeader_ID)
	{
		productColRow =productRows.newRow();
		
		MInvoice inv=new MInvoice(Env.getCtx(),inv_ID,null);
		MAllocationHdr ah= new MAllocationHdr(Env.getCtx(),allocationHeader_ID,null);
		
		MBPartner bp=new MBPartner(Env.getCtx(),inv.getC_BPartner_ID(),null);

		String aa="";
		
        aa=String.valueOf(inv.getDocumentNo());
        productColRow.appendChild(new Label(aa));
        
        aa=String.valueOf(bp.getValue()+"-"+bp.getName());
        productColRow.appendChild(new Label(aa));
		              
        aa=""+inv.getDateAcct();
        productColRow.appendChild(new Label(aa));
        
        aa=""+inv.getGrandTotal();
        productColRow.appendChild(new Label(aa));
        
        aa=""+ah.getDocumentNo();
        productColRow.appendChild(new Label(aa));

	}	//	addDisplay
	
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
			if(isEntered == false){
				isEntered = true;
				payment_isCheck();
			}
			
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}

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
		
			String msg = null;
			
			/*boolean ask=FDialog.ask(m_WindowNo, this, "Do You Want To Reject this Bill ? "); // givenMovementList_msg 
			if(ask){			
				payment_Save();
				isEntered = false;							
			}
			else{
				isEntered = false;
				return;
			}	*/
			
			//==============================
			try {
				
				FDialog.ask(m_WindowNo,this,"", " Do You Want To Reject this Bill ? ", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
						if(result)
						{
							payment_Save();
							isEntered = false;							
						}
						else{
							isEntered = false;
							return;
						}		
					}
				});
			} 
			catch (Exception e) {
				e.printStackTrace();
			}
		
			//========================
					
		
	}

	private void payment_Save()
	{
		try
		{
			Boolean isCommit=true;
			Timestamp date_now=Env.getContextAsDate(Env.getCtx(), "#Date");

			info="";
	      	trx=null;
	      	trx = Trx.get(Trx.createTrxName(trxName), true);
	    	trx.start();

	      	if(trx.isActive())
		    {
		      	set_TrxName(trx.getTrxName());

				try
				{					
					int rejectBy_ID = Env.getAD_User_ID(Env.getCtx());

					String desc=descField.getValue();
					
					 for(int i=0;i<billInv_List.size();i++){
						 Vector line=(Vector)billInv_List.get(i);
						 int inv_ID=(Integer)line.get(0);
						 int allocationHeader_ID=(Integer)line.get(1);
						 
						 MInvoice inv=new MInvoice(Env.getCtx(),inv_ID,get_TrxName());
						 MAllocationHdr ah= new MAllocationHdr(Env.getCtx(),allocationHeader_ID,get_TrxName());
						 boolean isReverse=inv.reverseCorrectIt();
						 if(!isReverse) {
							info=info+"\n<font color=red size=3>Error : Can not reverse invoice and allocation. inv No :"
										+inv.getDocumentNo()+" , Allocation No : "+ah.getDocumentNo()+"</font>";
							isCommit=false;
						 }
						 else {
							 inv.setDocStatus(inv.DOCSTATUS_Reversed);
							 inv.setDocAction(inv.DOCACTION_None);
							 if(!inv.save()) {
								 info=info+"\n<font color=red size=3>Error : Can not update invoice. inv No :"
											+inv.getDocumentNo()+ "</font>";
								isCommit=false;							 
							 }
						 }
					 }
					 if(isCommit == true){
						
						X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID,get_TrxName());
						billCheck.setDocAction(billCheck.DOCACTION_Complete);
						billCheck.setDocStatus(billCheck.DOCSTATUS_Drafted);
						
						String comment="";
						if(billCheck.getrejectFrmTreasury_comment() != null && !billCheck.getrejectFrmTreasury_comment().equals("")) {
							comment=billCheck.getrejectFrmTreasury_comment();
						}
						if(billCheck.getrejectFrmTreasuryBy_ID() > 0) {
							comment=";"+billCheck.getrejectFrmTreasuryBy_ID();
						}
						if(billCheck.getrejectFrmTreasuryDate() != null) {
							comment=";"+billCheck.getrejectFrmTreasuryDate();
						}
						
						billCheck.setrejectFrmTreasuryBy_ID(rejectBy_ID);
						billCheck.setrejectFrmTreasuryDate(date_now);
						billCheck.setrejectFrmTreasury_comment(comment+"|"+desc);
						
						billCheck.setrcvByTreasury_ID(0);
						billCheck.setrcvByTreasury_Date(null);
						billCheck.setC_BankAccount_ID(0);
						billCheck.settreasuryAssignTo_ID(0);

						if(!billCheck.save()){
							info=info+"\n<font color=red size=3>Error :Bill Checking not updated.</font>";
							isCommit=false;
						}
					}

					if(isCommit!=false){
						trx.commit();
						info="Bill rejection done by successfully."+info+"";
						FDialog.info(m_WindowNo, this, info);
						dispose();

					}
					else{
						isCommit=false;
						info="Trx rolled back. Bill rejection not done."+info+"";
						try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							System.out.println("Excep111"+e1.getMessage());
						}	
						FDialog.info(m_WindowNo, this, "<font color=red>Error ::"+info+"</font>");
					}
						
				}
				catch(Exception ex)
				{
					isSave=false;
					
					try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("Excep111"+e1.getMessage());
					}
					isCommit=false;
					info="Trx rolled back.. Bill rejection not done."+info+"";
					FDialog.info(m_WindowNo, this, "<font color=red>Error ::"+info+"</font>");
					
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
			FDialog.info(m_WindowNo, this, "Bill rejection not done.Exception found. ");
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
		
		//log.log(Level.SEVERE, "not found - " + source);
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
	
}


