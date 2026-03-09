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

import java.io.BufferedReader;
import java.io.FileReader;
import java.math.*;
import java.sql.*;
import java.util.*;
import java.util.logging.*;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.*;
import org.compiere.process.*;
import org.compiere.util.*;
import org.sysnova.webui.factory.InsertPreAllocation;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zul.Borderlayout;

/*
 * unused packages
import org.zkoss.zul.Center;
import org.zkoss.zul.North;
import org.zkoss.zul.South;
import org.zkoss.zul.Separator;
import org.zkoss.zul.Space;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import java.text.*;
*/

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

/**
 * Allocation Form
 *
 * @author  Jorg Janke
 * @version $Id: VAllocation.java,v 1.2 2006/07/30 00:51:28 jjanke Exp $
 * 
 * Contributor : Fabian Aguilar - OFBConsulting - Multiallocation
 */
public class WInsertPreAllocation extends InsertPreAllocation
	implements IFormController, EventListener<Event>, WTableModelListener, ValueChangeListener
{
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	public WInsertPreAllocation() {
		Env.setContext(Env.getCtx(), m_WindowNo, "IsSOTrx", "Y");   //  defaults to no
		m_C_Currency_ID = Env.getContextAsInt(Env.getCtx(), "$C_Currency_ID");   //  default
		//
		log.info("Currency=" + m_C_Currency_ID);
		try
		{
			//
			BufferedReader reader = new BufferedReader(new FileReader("/u01/AllocationRestore.csv"));
			String dataRow = null;
			int i=0;
			while ((dataRow = reader.readLine()) != null) {
				i++;
				if(i==1) continue;
				Vector<Object> line1 = new Vector<Object>();
				while (dataRow != null){
					   String[] dataArray = dataRow.split(",");
					   int sizeofdata=0;
					   for (String item:dataArray) { 
						   line1.add(new String(item));
						   System.out.print(item + "\t");
						   sizeofdata++;
						   if(sizeofdata==dataArray.length){
							   dataRow=null;break;
						   }
					   }
				}
				 alldata.add(line1);
			}
			reader.close();
			
		}
		catch(Exception e)
		{ 
			log.log(Level.SEVERE, "", e);
		}
		crossSection();
	}
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame frame
	 */
	/*
	protected void initForm()
	{
		Env.setContext(Env.getCtx(), m_WindowNo, "IsSOTrx", "Y");   //  defaults to no
		m_C_Currency_ID = Env.getContextAsInt(Env.getCtx(), "$C_Currency_ID");   //  default
		//
		log.info("Currency=" + m_C_Currency_ID);
		try
		{
			//
			BufferedReader reader = new BufferedReader(new FileReader("/u01/AllocationRestore.csv"));
			String dataRow = null;
			int i=0;
			while ((dataRow = reader.readLine()) != null) {
				i++;
				if(i==1) continue;
				Vector<Object> line1 = new Vector<Object>();
				while (dataRow != null){
					   String[] dataArray = dataRow.split(",");
					   int sizeofdata=0;
					   for (String item:dataArray) { 
						   line1.add(new String(item));
						   System.out.print(item + "\t");
						   sizeofdata++;
						   if(sizeofdata==dataArray.length){
							   dataRow=null;break;
						   }
					   }
				}
				 alldata.add(line1);
			}
			reader.close();
			
		}
		catch(Exception e)
		{ 
			log.log(Level.SEVERE, "", e);
		}
		crossSection();
	}*/	//	init

	Trx trx =null;
	public void crossSection(){
		i_open = 7;
		i_discount = 5;
		i_writeOff = 6;
		i_overUnder =7;
		i_applied = 8;
		trx = Trx.get(Trx.createTrxName("AL1"), true);
		int prealloc_ID=0;
		Boolean isfirst=true;
		Vector<Vector<Object>>  paymentdata = new Vector<Vector<Object>>();
		Vector<Vector<Object>>  invoicedata = new Vector<Vector<Object>>();
		Boolean isinsert=false;
		for(int i=0;i<alldata.size();i++){
			Vector allocLine=(Vector)alldata.get(i);
			Vector<Object> line = new Vector<Object>();
			String aaa=String.valueOf(allocLine.get(0));
			int C_allocationHdr_ID= Integer.parseInt(aaa);	
			if((prealloc_ID==C_allocationHdr_ID||isfirst==true)&&(C_allocationHdr_ID>100)){
				isfirst=false;
				if(isinsert==false){
				prealloc_ID=C_allocationHdr_ID;
				line.add(C_allocationHdr_ID);//C_allocationHdr_ID
				line.add(String.valueOf(allocLine.get(1)));	//Documentno
				line.add(Integer.parseInt(String.valueOf(allocLine.get(2))));	//ad_client_ID
				line.add(Integer.parseInt(String.valueOf(allocLine.get(3))));	//ad_org_ID
				line.add(String.valueOf(allocLine.get(4)));	//datetrx
				line.add(String.valueOf(allocLine.get(5)));	//dateacct
				line.add(Integer.parseInt(String.valueOf(allocLine.get(9))));//c_bpartner
				alloHdr.add(line);
				isinsert=true;
				tot_allocation++;
				}
				// create Payment Line -- true, 2013-01-13 00:00:00.0, 40022332, -100, -100.00, -100.00, null
				String haspayment_ID=String.valueOf(allocLine.get(10));
				int len=haspayment_ID.length();
				if(len>3){
					Vector<Object> paymentline = new Vector<Object>();
					paymentline.add(new Boolean(true));    
					String DateTrx=String.valueOf(allocLine.get(5));
					paymentline.add(Timestamp.valueOf(DateTrx));
					MPayment mPayment=new MPayment (Env.getCtx(), (Integer.parseInt(String.valueOf(allocLine.get(10)))), trx.getTrxName());
					KeyNamePair pp = new KeyNamePair((Integer.parseInt(String.valueOf(allocLine.get(10)))), mPayment.getDocumentNo());
					paymentline.add(pp);
					String amt=String.valueOf(allocLine.get(12));
					paymentline.add(new BigDecimal(amt));
					paymentline.add(new BigDecimal(amt));
					paymentline.add(new BigDecimal(amt));
					paymentline.add(null);
					paymentdata.add(paymentline);
					m_noPayments++;
				}
				//true, 2013-01-13 00:00:00.0, 80136271, -1500, -1500.00, 0.00, 0, -1400.00, -100.00, null
				String hasinvoice_ID=String.valueOf(allocLine.get(8));
				len=hasinvoice_ID.length();
				if(len>3){
					Vector<Object> invoiceline = new Vector<Object>();
					invoiceline.add(new Boolean(true));    
					String DateTrx=String.valueOf(allocLine.get(5));
					invoiceline.add(Timestamp.valueOf(DateTrx));
					MInvoice mInvoice=new MInvoice  (Env.getCtx(), (Integer.parseInt(String.valueOf(allocLine.get(8)))), trx.getTrxName());
					KeyNamePair pp = new KeyNamePair((Integer.parseInt(String.valueOf(allocLine.get(8)))), mInvoice.getDocumentNo());
					invoiceline.add(pp);
					String amt=String.valueOf(allocLine.get(12));
					invoiceline.add(new BigDecimal(amt));
					invoiceline.add(new BigDecimal(amt));
					String diss=String.valueOf(allocLine.get(13));
					invoiceline.add(new BigDecimal(diss));
					String writoff=String.valueOf(allocLine.get(14));
					invoiceline.add(new BigDecimal(writoff));
					String overunpaymt=String.valueOf(allocLine.get(15));
					invoiceline.add(new BigDecimal(overunpaymt));
					invoiceline.add(new BigDecimal(amt));
					invoiceline.add(null);
					invoicedata.add(invoiceline);
					m_noInvoices++;
				}
				
			}
			else{
				if(C_allocationHdr_ID>100)
					i--;
				isinsert=false;
				prealloc_ID=0;
				isfirst=true;
				//payment
				if(paymentdata.size()!=0){
					
					ListModelTable modelP = new ListModelTable(paymentdata);
					modelP.addTableModelListener(this);
					Vector<String> columnNames = new Vector<String>();
					columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
					columnNames.add(Msg.translate(Env.getCtx(), "Date"));
					columnNames.add(Util.cleanAmp(Msg.translate(Env.getCtx(), "DocumentNo")));
					columnNames.add(Msg.getMsg(Env.getCtx(), "ConvertedAmount"));
					columnNames.add(Msg.getMsg(Env.getCtx(), "OpenAmt"));
					columnNames.add(Msg.getMsg(Env.getCtx(), "AppliedAmt"));
					columnNames.add("OrderNo");
					int k=0;
					paymentTable.setData(modelP, columnNames);
					paymentTable.setColumnClass(k++, Boolean.class, false);         //  0-Selection
					paymentTable.setColumnClass(k++, Timestamp.class, true);        //  1-TrxDate
					paymentTable.setColumnClass(k++, String.class, true);           //  2-Value
					paymentTable.setColumnClass(k++, BigDecimal.class, true);       //  5-ConvAmt
					paymentTable.setColumnClass(k++, BigDecimal.class, true);       //  6-ConvOpen
					paymentTable.setColumnClass(k++, BigDecimal.class, false);      //  7-Allocated
					paymentTable.setColumnClass(k++, String.class, true);  
					
					paymentTable.autoSize();
					ListModelTable payment = paymentTable.getModel();
					totalPay = new BigDecimal(0.0);
					
				}
				//Invoice
				
				if(invoicedata.size()!=0){

					
					ListModelTable modelI = new ListModelTable(invoicedata);
					modelI.addTableModelListener(this);
					
					Vector<String> columnNames = new Vector<String>();
					columnNames.add(Msg.getMsg(Env.getCtx(), "Select"));
					columnNames.add(Msg.translate(Env.getCtx(), "Date"));
					columnNames.add(Util.cleanAmp(Msg.translate(Env.getCtx(), "DocumentNo")));
					columnNames.add(Msg.getMsg(Env.getCtx(), "ConvertedAmount"));
					columnNames.add(Msg.getMsg(Env.getCtx(), "OpenAmt"));
					columnNames.add(Msg.getMsg(Env.getCtx(), "Discount"));
					columnNames.add(Msg.getMsg(Env.getCtx(), "WriteOff"));
					columnNames.add(Msg.getMsg(Env.getCtx(), "OverUnderAmt"));
					columnNames.add(Msg.getMsg(Env.getCtx(), "AppliedAmt"));
					columnNames.add("OrderNo");
					int k=0;
					invoiceTable.setData(modelI, columnNames);
					invoiceTable.setColumnClass(k++, Boolean.class, false);         //  0-Selection
					invoiceTable.setColumnClass(k++, Timestamp.class, true);        //  1-TrxDate
					invoiceTable.setColumnClass(k++, String.class, true);           //  2-Value
					invoiceTable.setColumnClass(k++, BigDecimal.class, true);       //  5-ConvAmt
					invoiceTable.setColumnClass(k++, BigDecimal.class, true);       //  6-ConvAmt Open
					invoiceTable.setColumnClass(k++, BigDecimal.class, false);      //  7-Conv Discount
					invoiceTable.setColumnClass(k++, BigDecimal.class, false);      //  8-Conv WriteOff
					invoiceTable.setColumnClass(k++, BigDecimal.class, false);      //  9-Conv OverUnder
					invoiceTable.setColumnClass(k++, BigDecimal.class, false);		//	10-Conv Applied
//					invoiceTable.setColumnClass(i++, BigDecimal.class, true);      	//  10-Multiplier
					invoiceTable.setColumnClass(k++, String.class, true);  
					
					invoiceTable.autoSize();
					ListModelTable invoice = invoiceTable.getModel();
					totalInv = new BigDecimal(0.0);
				
				}
				if(paymentdata.size()!=0||invoicedata.size()!=0){
					saveData();
				}
				paymentdata.clear();
				invoicedata.clear();
				paymentTable.getModel().removeTableModelListener(this);
				paymentTable.clear();
				invoiceTable.getModel().removeTableModelListener(this);
				invoiceTable.clear();
				alloHdr.clear();
				m_noPayments=0;
				m_noInvoices=0;
				System.out.println("");
			}
			
		}
		try 
		{
			trx.commit();
		} 
		catch (Exception e1) 
		{
			System.out.println("illegalexcep::"+e1.getMessage());
			e1.printStackTrace();
		}
		finally
		{
			trx.close();	
		}
		String info="Tolal Document "+tot_allocation;
		info=info+"<br> Not Completed "+tot_allocationnot_save;
		FDialog.info(m_WindowNo, form, "Info",""+info);
	}
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInsertPreAllocation.class);

	Vector<Vector<Object>> alldata = new Vector<Vector<Object>>();
	ArrayList alloHdr=new ArrayList();	
	private boolean     m_calculating = false;
	private int         m_C_Currency_ID = 0;
	private int         m_C_BPartner_ID = 0;
	private int         m_noInvoices = 0;
	private int         m_noPayments = 0;
	private BigDecimal	totalInv = new BigDecimal(0.0);
	private BigDecimal 	totalPay = new BigDecimal(0.0);
	private BigDecimal	totalDiff = new BigDecimal(0.0);

	//  Index	changed if multi-currency
	private int         i_payment = 5;
	//
	private int         i_open = 6;
	private int         i_discount = 7;
	private int         i_writeOff = 8;
	private int 		i_overUnder = 9; 
	private int         i_applied = 8;
	private int         tot_allocation = 0;
	private int         tot_allocationnot_save = 0;
//	private int			i_multiplier = 10;
	//
	private Borderlayout mainLayout = new Borderlayout();
	private Panel parameterPanel = new Panel();
	private Panel allocationPanel = new Panel();
	private Grid parameterLayout = GridFactory.newGridLayout();
	private Label bpartnerLabel = new Label();
	private WSearchEditor bpartnerSearch = null;
	private WListbox invoiceTable = ListboxFactory.newDataTable();
	private WListbox paymentTable = ListboxFactory.newDataTable();
	private Borderlayout infoPanel = new Borderlayout();
	private Panel paymentPanel = new Panel();
	private Panel invoicePanel = new Panel();
	private Label paymentLabel = new Label();
	private Label invoiceLabel = new Label();
	private Borderlayout paymentLayout = new Borderlayout();
	private Borderlayout invoiceLayout = new Borderlayout();
	private Label paymentInfo = new Label();
	private Label invoiceInfo = new Label();
	private Grid allocationLayout = GridFactory.newGridLayout();
	private Label differenceLabel = new Label();
	private Textbox differenceField = new Textbox();
	private Button allocateButton = new Button();
	private Label currencyLabel = new Label();
	private WTableDirEditor currencyPick = null;
	private Checkbox multiCurrency = new Checkbox();
	private Label allocCurrencyLabel = new Label();
	private StatusBarPanel statusBar = new StatusBarPanel();
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Checkbox autoWriteOff = new Checkbox();
	
	private ArrayList<Integer>	m_bpartnerCheck = new ArrayList<Integer>();
	
	private Panel southPanel = new Panel();

	/**
	 *  Static Init
	 *  @throws Exception
	 */
	private void zkInit() throws Exception
	{
		
	}   //  jbInit

	/**
	 *  Dynamic Init (prepare dynamic fields)
	 *  @throws Exception if Lookups cannot be initialized
	 */
	private void dynInit() throws Exception
	{
		
	}   //  dynInit

	/**
	 *  Load Business Partner Info
	 *  - Payments
	 *  - Invoices
	 */
	private void loadBPartner ()
	{
		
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
		if (e.getTarget().equals(multiCurrency))
			loadBPartner();
		//	Allocate
		else if (e.getTarget().equals(allocateButton))
		{
			allocateButton.setEnabled(false);
			saveData();
			loadBPartner();
			allocateButton.setEnabled(true);
		}
	}   //  actionPerformed

	/**
	 *  Table Model Listener.
	 *  - Recalculate Totals
	 *  @param e event
	 */
	public void tableChanged(WTableModelEvent e)
	{
		
	}   //  tableChanged

	/**
	 *  Calculate Allocation info
	 */
	private void calculate ()
	{
		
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
		
	}   //  vetoableChange
	/*
	 * isPeriodOpen() check DOCBASETYPE_PaymentAllocation period is open or closed
	 * @author: Rifat 
	 */


	
	/**************************************************************************
	 *  Save Data
	 */
	private void saveData()
	{
		if (m_noInvoices + m_noPayments == 0)
			return;

		Vector allocLine=(Vector)alloHdr.get(0);
		//  fixed fields
		int AD_Client_ID = Integer.parseInt(String.valueOf(allocLine.get(2)));
		int AD_Org_ID = Integer.parseInt(String.valueOf(allocLine.get(3)));
		int C_BPartner_ID = Integer.parseInt(String.valueOf(allocLine.get(6)));
		int C_Order_ID = 0;
		int C_CashLine_ID = 0;
		String Datetrx=String.valueOf(allocLine.get(5));
		Timestamp DateTrx = Timestamp.valueOf(Datetrx);
		int C_Currency_ID = m_C_Currency_ID;	//	the allocation currency
		//
		/*
		if (AD_Org_ID == 0)
		{
			FDialog.error(m_WindowNo, "Org0NotAllowed", null);
			return;
		}
		
		log.config("Client=" + AD_Client_ID + ", Org=" + AD_Org_ID
			+ ", BPartner=" + C_BPartner_ID + ", Date=" + DateTrx);
		
		Trx trx = Trx.get(Trx.createTrxName("AL"), true);
		*/
		//  Payment - Loop and add them to paymentList/amountList
		int pRows = paymentTable.getRowCount();
		ListModelTable payment = paymentTable.getModel();
		ArrayList<Integer> paymentList = new ArrayList<Integer>(pRows);
		ArrayList<BigDecimal> amountList = new ArrayList<BigDecimal>(pRows);
		BigDecimal paymentAppliedAmt = Env.ZERO;
		for (int i = 0; i < pRows; i++)
		{
			//  Payment line is selected
			if (((Boolean)payment.getValueAt(i, 0)).booleanValue())
			{
				KeyNamePair pp = (KeyNamePair)payment.getValueAt(i, 2);   //  Value
				//  Payment variables
				int C_Payment_ID = pp.getKey();
				paymentList.add(new Integer(C_Payment_ID));
				//
				BigDecimal PaymentAmt = (BigDecimal)payment.getValueAt(i, 5);  //  Applied Payment
				amountList.add(PaymentAmt);
				//
				paymentAppliedAmt = paymentAppliedAmt.add(PaymentAmt);
				//
				log.fine("C_Payment_ID=" + C_Payment_ID 
					+ " - PaymentAmt=" + PaymentAmt); // + " * " + Multiplier + " = " + PaymentAmtAbs);
			}
		}
		log.config("Number of Payments=" + paymentList.size() + " - Total=" + paymentAppliedAmt);

		//  Invoices - Loop and generate allocations
		int iRows = invoiceTable.getRowCount();
		ListModelTable invoice = invoiceTable.getModel();
		
		//	Create Allocation
		MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(), true,	//	manual
			DateTrx, C_Currency_ID, Env.getContext(Env.getCtx(), "#AD_User_Name"), trx.getTrxName());
		alloc.setAD_Org_ID(AD_Org_ID);
		String documentNo=String.valueOf(allocLine.get(1));
		alloc.setDocumentNo(documentNo);
		if (!alloc.save())
		{
			tot_allocationnot_save++;
			log.log(Level.SEVERE, "Allocation not created");
			return;
		}
		
		//	For all invoices
		int invoiceLines = 0;
		BigDecimal unmatchedApplied = Env.ZERO;
		for (int i = 0; i < iRows; i++)
		{
			//  Invoice line is selected
			if (((Boolean)invoice.getValueAt(i, 0)).booleanValue())
			{
				invoiceLines++;
				KeyNamePair pp = (KeyNamePair)invoice.getValueAt(i, 2);    //  Value
				//  Invoice variables
				int C_Invoice_ID = pp.getKey();
				BigDecimal AppliedAmt = (BigDecimal)invoice.getValueAt(i, i_applied);
				//  semi-fixed fields (reset after first invoice)
				BigDecimal DiscountAmt = (BigDecimal)invoice.getValueAt(i, i_discount);
				BigDecimal WriteOffAmt = (BigDecimal)invoice.getValueAt(i, i_writeOff);
				//	OverUnderAmt needs to be in Allocation Currency
				BigDecimal OverUnderAmt = ((BigDecimal)invoice.getValueAt(i, i_open));
					//.subtract(AppliedAmt).subtract(DiscountAmt).subtract(WriteOffAmt);
				
				log.config("Invoice #" + i + " - AppliedAmt=" + AppliedAmt);// + " -> " + AppliedAbs);
				//  loop through all payments until invoice applied
				
				for (int j = 0; j < paymentList.size() && AppliedAmt.signum() != 0; j++)
				{
					int C_Payment_ID = ((Integer)paymentList.get(j)).intValue();
					BigDecimal PaymentAmt = (BigDecimal)amountList.get(j);
					if (PaymentAmt.signum() == AppliedAmt.signum())	// only match same sign (otherwise appliedAmt increases)
					{												// and not zero (appliedAmt was checked earlier)
						log.config(".. with payment #" + j + ", Amt=" + PaymentAmt);
						
						BigDecimal amount = AppliedAmt;
						if (amount.abs().compareTo(PaymentAmt.abs()) > 0)  // if there's more open on the invoice
							amount = PaymentAmt;							// than left in the payment
						
						//	Allocation Line
						MAllocationLine aLine = new MAllocationLine (alloc, amount, 
							DiscountAmt, WriteOffAmt, OverUnderAmt);
						aLine.setDocInfo(C_BPartner_ID, C_Order_ID, C_Invoice_ID);
						aLine.setPaymentInfo(C_Payment_ID, C_CashLine_ID);
						if (!aLine.save()){
							log.log(Level.SEVERE, "Allocation Line not written - Invoice=" + C_Invoice_ID);
							tot_allocationnot_save++;
						}

						//  Apply Discounts and WriteOff only first time
						DiscountAmt = Env.ZERO;
						WriteOffAmt = Env.ZERO;
						//  subtract amount from Payment/Invoice
						AppliedAmt = AppliedAmt.subtract(amount);
						PaymentAmt = PaymentAmt.subtract(amount);
						log.fine("Allocation Amount=" + amount + " - Remaining  Applied=" + AppliedAmt + ", Payment=" + PaymentAmt);
						amountList.set(j, PaymentAmt);  //  update
					}	//	for all applied amounts
				}	//	loop through payments for invoice
				
				if ( AppliedAmt.signum() == 0 && DiscountAmt.signum() == 0 && WriteOffAmt.signum() == 0)
					continue;
				else {			// remainder will need to match against other invoices
					int C_Payment_ID = 0;
					
					//	Allocation Line
					MAllocationLine aLine = new MAllocationLine (alloc, AppliedAmt, 
						DiscountAmt, WriteOffAmt, OverUnderAmt);
					aLine.setDocInfo(C_BPartner_ID, C_Order_ID, C_Invoice_ID);
					aLine.setPaymentInfo(C_Payment_ID, C_CashLine_ID);
					if (!aLine.save(trx.getTrxName()))
						log.log(Level.SEVERE, "Allocation Line not written - Invoice=" + C_Invoice_ID);

					log.fine("Allocation Amount=" + AppliedAmt);
					unmatchedApplied = unmatchedApplied.add(AppliedAmt);
				}
			}   //  invoice selected
		}   //  invoice loop

		// check for unapplied payment amounts (eg from payment reversals)
		for (int i = 0; i < paymentList.size(); i++)	{
			BigDecimal payAmt = (BigDecimal) amountList.get(i);
			if ( payAmt.signum() == 0 )
					continue;
			int C_Payment_ID = ((Integer)paymentList.get(i)).intValue();
			log.fine("Payment=" + C_Payment_ID  
					+ ", Amount=" + payAmt);

			//	Allocation Line
			MAllocationLine aLine = new MAllocationLine (alloc, payAmt, 
				Env.ZERO, Env.ZERO, Env.ZERO);
			aLine.setDocInfo(C_BPartner_ID, 0, 0);
			aLine.setPaymentInfo(C_Payment_ID, 0);
			if (!aLine.save(trx.getTrxName()))
				log.log(Level.SEVERE, "Allocation Line not saved - Payment=" + C_Payment_ID);
			unmatchedApplied = unmatchedApplied.subtract(payAmt);
		}		
		
		if ( unmatchedApplied.signum() != 0 )
			log.log(Level.SEVERE, "Allocation not balanced -- out by " + unmatchedApplied );

		//	Should start WF
		if (alloc.get_ID() != 0)
		{
			alloc.processIt(DocAction.ACTION_Complete);
			alloc.save();
			if (!alloc.save())
				tot_allocationnot_save++;
		}
		
		//  Test/Set IsPaid for Invoice - requires that allocation is posted
		for (int i = 0; i < iRows; i++)
		{
			//  Invoice line is selected
			if (((Boolean)invoice.getValueAt(i, 0)).booleanValue())
			{
				KeyNamePair pp = (KeyNamePair)invoice.getValueAt(i, 2);    //  Value
				//  Invoice variables
				int C_Invoice_ID = pp.getKey();
				String sql = "SELECT invoiceOpen(C_Invoice_ID, 0) "
					+ "FROM C_Invoice WHERE C_Invoice_ID=?";
				BigDecimal open = DB.getSQLValueBD(trx.getTrxName(), sql, C_Invoice_ID);
				if (open != null && open.signum() == 0)	{
					sql = "UPDATE C_Invoice SET IsPaid='Y' "
						+ "WHERE C_Invoice_ID=" + C_Invoice_ID;
					int no = DB.executeUpdate(sql, trx.getTrxName());
					log.config("Invoice #" + i + " is paid - updated=" + no);
				} else
					log.config("Invoice #" + i + " is not paid - " + open);
			}
		}
		//  Test/Set Payment is fully allocated
		for (int i = 0; i < paymentList.size(); i++)
		{
			int C_Payment_ID = ((Integer)paymentList.get(i)).intValue();
			MPayment pay = new MPayment (Env.getCtx(), C_Payment_ID, trx.getTrxName());
			if (pay.testAllocation())
				pay.save();
			log.config("Payment #" + i + (pay.isAllocated() ? " not" : " is") 
					+ " fully allocated");
		}
		payment.clear();
		invoice.clear();
		paymentList.clear();
		amountList.clear();
	}   //  saveData


}   //  VAllocation
