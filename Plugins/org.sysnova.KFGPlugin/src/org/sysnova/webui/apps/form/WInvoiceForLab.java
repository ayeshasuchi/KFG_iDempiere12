package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.sysnova.model.MInvoiceExt;
import org.sysnova.model.MReceiving;
import org.compiere.model.MRole;
import org.sysnova.model.MSampleRegistration;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.InvoiceForLab;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;


public class WInvoiceForLab extends InvoiceForLab implements IFormController, EventListener<Event>,ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	private static CLogger log = CLogger.getCLogger(WInvoiceForLab.class);
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private int AD_Org_ID=0;
	
	
	private WTableDirEditor salesRepField1 ; 
	private WSearchEditor bpartnerSearch = null;
	private WSearchEditor productSearch = null;
	private WSearchEditor orderSearch = null;
	private WSearchEditor userSearch = null;
	
	private WNumberEditor productAmount = new WNumberEditor("productAmount", false, false, true, DisplayType.Quantity, "");
	
	private Label productEnteredlbl = new Label(" Price ");
	private WNumberEditor productEnteredAmt = new WNumberEditor("productEtrAmt", false, false, true, DisplayType.Quantity, "");
	
	

	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grptotalPanel = new Groupbox();
	private Groupbox grpProductPanel = new Groupbox();
	private Groupbox grppaymentPanel = new Groupbox();
	
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Panel selectedProductListPanel = new Panel();
	
	
	Grid selectProdLayout = new Grid();
	Rows productRows = selectProdLayout.newRows();
	Row productColRow = null;
	Row productRow = null;
	
	Grid parameterLayout1 = new Grid();
	
	Grid parameterLayout = new Grid();
	
	BigDecimal Allproducttot=Env.ZERO;
	
	
	int AD_Client_ID=0;
	int loginUser_ID=0;
	int salesrepBP_ID=0;
	int ad_warehouse_id=0;
	private int M_Locator_ID=0;
	int Sales_Rep_ID=0;

	
	private Label Quantity = new Label();
	
	private Label farmerlbl = new Label(" Farmers Name ");
	private Textbox farmerTextBox = new Textbox();
	
	private Label farmerMBlbl = new Label(" Mobile ");
	private Textbox farmerMBTextBox = new Textbox();
	
	private Label reflbl = new Label(" Ref ");
	private Textbox refTextBox = new Textbox();
	
	private WNumberEditor wght1TextBox = new WNumberEditor("wght1TextBox", false, false, false, DisplayType.Quantity, "wght1TextBox");
	
	private Label orgLabel = new Label(" Organization");
	private Listbox orgField = new Listbox();
	
	private Label datelbl = new Label(" Date ");
	private WDateEditor trxDateField = new WDateEditor();
	
	private Label productlbl = new Label(" Test Name ");
	
	Button addBtn=new Button("ADD");
	int M_Product_ID = 0;
	
	ArrayList data = new ArrayList();
	private ArrayList m_selectionList = new ArrayList();
	
	int p_M_PriceList_ID = 0;
	int M_PriceList_Version_ID=0;
	
	private Label totLabel = new Label();
	private Label gndtotLabel = new Label();
	private Label totValueLabel = new Label();
	
	private Label disLabel = new Label();
	private Label totaldisLabel = new Label();
	private Label gndtotValueLabel = new Label();
	
	private Label disPerLabel = new Label();
	private WNumberEditor disPerTextBox = new WNumberEditor("disPerTextBox", false, false, false, DisplayType.Quantity, "disPerTextBox");
	
	private Label disTotalLabel = new Label();
	private WNumberEditor disTotalTextBox = new WNumberEditor("disTotalTextBox", false, false, false, DisplayType.Quantity, "disTotalTextBox");
	
	
	private Label nameofBreedLabel = new Label();
	private Textbox nameofBreedBox = new Textbox();
	
	private Label diagnosisLabel = new Label();
	private Textbox diagnosisBox = new Textbox();
	
	
	
	private Label paymentLabel = new Label();
	//private WNumberEditor paymentTextBox = new WNumberEditor("paymentTextBox", false, false, false, DisplayType.Quantity, "paymentTextBox");
	private Label paymentValue = new Label();
	
	private Label dueLabel = new Label();
	private WNumberEditor dueTextBox = new WNumberEditor("paymentTextBox", false, false, false, DisplayType.Quantity, "paymentTextBox");
	
	private Label desLabel = new Label("Description");
	private Textbox desField= new Textbox();
	
	public WInvoiceForLab() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			loginUser_ID=Env.getAD_User_ID(Env.getCtx());
			
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			confirmPanel.setEnabled("Ok", false);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}
	
	
	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if(value == null)
			return;
		if((""+name).equals("M_Product_ID"))
		{
			M_Product_ID = 0;
			System.out.println("");
			productSearch.setValue(value);
			
			M_Product_ID = ((Integer)value).intValue();
			/*
			int m_M_Product_ID=0;
			m_M_Product_ID = ((Integer)value).intValue();
			MProduct mp = new MProduct(Env.getCtx(), m_M_Product_ID, null);
			BigDecimal priceEntered = getProductPrice(m_M_Product_ID);
			productEnteredAmt.setValue(priceEntered);
			*/
		}
		else if(((String) name).equals("disPerTextBox"))
		{
			if(disPerTextBox.getValue() == null)
				return;
			BigDecimal disper = (BigDecimal)disPerTextBox.getValue();
			if(disper.compareTo(Env.ZERO) < 0 || disper.compareTo(new BigDecimal(100)) == 1 )
			{
				FDialog.error(m_WindowNo, form, "Error", "Discount Percentage Should Be Between 0 and 100");
				disPerTextBox.setValue(Env.ZERO);
				return;
			}
			if(disper.compareTo(Env.ZERO) ==0)
			{
				disTotalTextBox.setReadWrite(true);
			}
			else
			{
				disTotalTextBox.setValue(Env.ZERO);
				disTotalTextBox.setReadWrite(false);
			}
			

			BigDecimal totalDiscount = Env.ZERO;
			BigDecimal grandTotal = Env.ZERO;
			
			
			if(Allproducttot.compareTo(Env.ZERO) ==1)
			{
				totalDiscount = (Allproducttot.multiply(disper)).divide(new BigDecimal(100));
			}
			totaldisLabel.setValue(""+totalDiscount);
			grandTotal = Allproducttot.subtract(totalDiscount);
			gndtotValueLabel.setValue(""+grandTotal);
			paymentValue.setValue(""+grandTotal);
			
		}
		else if(((String) name).equals("disTotalTextBox"))
		{
			if(disTotalTextBox.getValue() == null)
				return;
			BigDecimal disTotal = (BigDecimal)disTotalTextBox.getValue();
			if(disTotal.compareTo(Env.ZERO) < 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Discount Total Should Be Less Than 0.");
				disTotalTextBox.setValue(Env.ZERO);
				return;
			}
			if(disTotal.compareTo(Env.ZERO) == 0)
			{
				disPerTextBox.setReadWrite(true);
				
			}
			else
			{
				disPerTextBox.setValue(Env.ZERO);
				disPerTextBox.setReadWrite(false);
			}
			
			BigDecimal totalDiscount = Env.ZERO;
			BigDecimal grandTotal = Env.ZERO;
			
		
			totalDiscount = disTotal;
			grandTotal = Allproducttot.subtract(totalDiscount);
			
			totaldisLabel.setValue(""+totalDiscount);
			gndtotValueLabel.setValue(""+grandTotal);
			paymentValue.setValue(""+grandTotal);
		}
		if(((String) name).equals("productAmount"))
		{
			if(productAmount.getValue() == null)
				return;
			BigDecimal quantity = (BigDecimal)productAmount.getValue();
			
			if(quantity.compareTo(Env.ZERO) == 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Product Quantity Should Greater Than 0.");
				productAmount.setValue(Env.ZERO);
				return;
			}
			
			if(quantity.compareTo(Env.ZERO) < 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Product Quantity Should Greater Than 0.");
				productAmount.setValue(Env.ZERO);
				return;
			}
			
		}
	}
	
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (confirmPanel.getButton("Ok").equals(e.getTarget())) 
		{	
			isCheck();
			
		}
		else if(source instanceof Button)
		{
			addProduct();
			productSearch.setValue(null);
			productAmount.setValue(1.0);
		}
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection(source);
		}
		else if(source == orgField)
		{
			ListItem listItembankAcc = orgField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			AD_Org_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				AD_Org_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}	
	}
	
	private void isCheck()
	{
		String farmer = farmerTextBox.getValue();
		
		if(farmer == "")
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Farmer Name.");
			return;
		}
		
		if(AD_Org_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Organization.");
			return;
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"", "Do You Want To Create Invoice?", new Callback<Boolean>() {
				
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
		
//		boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Create Invoice?");
//		if (ask) 
//		{
//			cmd_save();
//		}
		
	}
	
	boolean isSave = true;
	Trx trx = null;
	private String info = "";
	private String m_trxName = null;
	String docNo = null;
	int C_Invoice_ID = 0;
	MInvoiceExt mInvoice=null;
	private void cmd_save()
	{
		
		info = "";
		C_Invoice_ID = 0;
		boolean isSalesOrderCreated=false;
		boolean iscommit=true;
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("InvoiceForLab"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());	
	      		
	      		mInvoice=null;
	      		boolean IsSOTrx=true;
	      		Timestamp DateTrx = (Timestamp)trxDateField.getValue();
	      		String farmer = farmerTextBox.getValue();
	      		String mobile = farmerMBTextBox.getValue();
	      		String description = "Auto Invoice From Lab Test Form.";
	      		
	      		if(farmer != null)
	      			description = description + "\n"+ "Farmer Name : " + farmer;
	      		if (mobile != null)
	      			description = description + " ,Mobile : " +  mobile;
	      		
	      		BigDecimal disper = (BigDecimal)disPerTextBox.getValue();
				BigDecimal distotal = (BigDecimal)disTotalTextBox.getValue();
				
				if(disper.compareTo(Env.ZERO) == 1)
				{
					description = description + "\n" + "Discount Percentage " + disper + "%";
				}
				
				if(distotal.compareTo(Env.ZERO) == 1)
				{
					description = description + "\n" + "Discount In Total " + distotal + "Tk";
				}
				
	      		
	      		BigDecimal grandTotal = Env.ZERO;
	      		
	      		if(data != null)
	      		{
	      			mInvoice=new MInvoiceExt(Env.getCtx(), 0, get_TrxName());
			      	mInvoice.setDescription(description);
			      	mInvoice.setIsSOTrx(IsSOTrx);
			      	MBPartner partner = new MBPartner(Env.getCtx(), 1026992, get_TrxName()); /*Gazipur Lab Customer*/
			      	
			      	mInvoice.setBPartner(partner);//Gazipur Lab Customer;
			      	mInvoice.setDocStatus(mInvoice.DOCSTATUS_Drafted);
			      	mInvoice.setDocAction(mInvoice.DOCACTION_Complete);
			      	mInvoice.setC_DocTypeTarget_ID(1000002);//AR Invoice
			      	mInvoice.setIsApproved(true);
			      	mInvoice.setPaymentRule("P");
			      	mInvoice.setC_DocType_ID(0);//new
			      	mInvoice.setAD_Org_ID(AD_Org_ID);
			      	mInvoice.setDateOrdered(DateTrx);
			      	mInvoice.setDateAcct(DateTrx);
			      	if(nameofBreedBox.getValue() != null)
			      		mInvoice.setVehicle_Reg_NO(nameofBreedBox.getValue());
			      	
			      	if(diagnosisBox.getValue() != null)
			      		mInvoice.setDriverHelper(diagnosisBox.getValue());
			      	
			      	if(desField.getValue() != "")
			      		mInvoice.setDescription(desField.getValue());
			      	//mInvoice.setPOReference(global_Info);
			      	mInvoice.setM_PriceList_ID(p_M_PriceList_ID); //kg_Sales
			        docNo = mInvoice.getDocumentNo();
					boolean isSaveSO=mInvoice.save();
					
					if(!isSaveSO)
					{
						iscommit=false;
						isSave=false;
						info=info+"\n<font color=red size=3>Error : Invoice Not Save.\n"+"" +
								"\n Role BackPlease Contact System Admin\n";
						//System.out.println("Sales Order not saved");
					}
					else
					{
						int LineNo=10;
						int createdLine=0;
						BigDecimal lineNetAmt=Env.ZERO;
						BigDecimal setqty=Env.ONE;
						
						for (int i = 0; i < data.size()&&(iscommit!=false); i++)
						{
							
							Vector invProductLine=(Vector)data.get(i);
							MInvoiceLine mInvoiceLine=null;
							int inv_product_id = (Integer) invProductLine.get(3);
							BigDecimal price = (BigDecimal) invProductLine.get(2);
							
							BigDecimal qty = (BigDecimal) invProductLine.get(4);
							
							mInvoiceLine=new MInvoiceLine(mInvoice);
							mInvoiceLine.setAD_Org_ID(AD_Org_ID);
							mInvoiceLine.setM_Product_ID(inv_product_id);
							mInvoiceLine.setQty(qty);
							mInvoiceLine.setLine(LineNo);
							mInvoiceLine.setAD_Org_ID(AD_Org_ID);
							mInvoiceLine.setC_Tax_ID(1000001);//Standard
							mInvoiceLine.setPrice(price);
							mInvoiceLine.setPriceActual(price);
							mInvoiceLine.setPriceList(price);
							mInvoiceLine.setPriceLimit(price);
							mInvoiceLine.setC_Activity_ID(1000002); //========others
							boolean Save_mInvoiceLine=mInvoiceLine.save();
							
							if(!Save_mInvoiceLine)
							{
								iscommit=false;
								isSave=false;
								//System.out.println("SO Line not saved yyy");
								info=info+"\n<font color=red size=3>Error : Invoice Line Not Save.\n"+"" +
										"\n Role BackPlease Contact System Admin\n";
							}
							else
							{
								//Get LineNetAmt for Header Update
								lineNetAmt=mInvoiceLine.getLineNetAmt();
								grandTotal=grandTotal.add(lineNetAmt);
								LineNo +=10;
								createdLine +=1;
								mInvoiceLine.setDescription("Invoice ID:"+mInvoice.getC_Invoice_ID()+"- line:"+mInvoiceLine.get_ID()+"/ Automatic save from Lab Invoice form");
								//makeSampleReg(inv_product_id,mInvoiceLine.getC_InvoiceLine_ID());
								
							}
							
							
						}
						
						BigDecimal discountTotal = new BigDecimal( totaldisLabel.getValue());
						if(discountTotal.compareTo(Env.ZERO) == 1 && iscommit != false)
						{
							MInvoiceLine mInvoiceLine=null;
							getcharge();
							mInvoiceLine=new MInvoiceLine(mInvoice);
							
							mInvoiceLine.setC_Charge_ID(C_Charge_ID);        					
							mInvoiceLine.setQtyInvoiced(Env.ONE);
							mInvoiceLine.setQtyEntered(Env.ONE);
							mInvoiceLine.setPriceActual(discountTotal.negate());
							mInvoiceLine.setPriceEntered(discountTotal.negate());
							mInvoiceLine.setPriceLimit(discountTotal.negate());
							mInvoiceLine.setC_Tax_ID(1000001);//Standard
							mInvoiceLine.setDescription("Charge For Discount ");
							if (!mInvoiceLine.save()){
								info=info+" Can not save Discount Charge Line.";
								iscommit=false;
								isSave=false;
							}	
							
						}
						
					}
					if(iscommit == true)
					{	
						mInvoice.setDocAction(mInvoice.DOCACTION_Complete);
						boolean isProcessed=false;
						isProcessed=mInvoice.processIt(mInvoice.DOCACTION_Complete);
						if(isProcessed == false)
						{
							
							
							iscommit=false;
							isSave=false;
						}
						if(iscommit == true && isSave == true)
						{
							mInvoice.setDocStatus(mInvoice.DOCSTATUS_Completed);
							if(!mInvoice.save())
							{
								iscommit=false;
								isSave=false;
							}
							if(iscommit == true && isSave == true)
							{
								docNo = mInvoice.getDocumentNo();
								makePayment();
								//makeSampleRegistration();
							}
						}
							
						
					}
					
					if (isSave == true) 
					{
						trx.commit();
						info=info+" \n Invoice Number:" +mInvoice.getDocumentNo();
						C_Invoice_ID = mInvoice.getC_Invoice_ID();
						//FDialog.info(m_WindowNo, form, "info", info);
					}
					else
					{
						isSave = false;
						try {
						trx.rollback();
						} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					FDialog.info(m_WindowNo, form, "info", info);
					}
					
					
	      		}
	      		
			}
		}
		catch (Exception e) 
		{

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, form, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null)
				trx.close();		
			
			if(iscommit) {
				String in="<font color=blue face=verdana>Save successfully. <br> Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
				isSave = true;
				
				
				try {
					int print_BIll_ID=C_Invoice_ID;
					FDialog.ask(m_WindowNo, form,in, new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									printReceipt(print_BIll_ID);
								}
						}
					});
				} catch (Exception e) {
					// TODO: handle exception
				}
				//FDialog.info(m_WindowNo, this, "info", info);
			}
			else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		
	}
	
	/*
	private void makeSampleReg(int product_id,int C_InvoiceLine_ID)
	{
	
				MSampleRegistration reg = new MSampleRegistration(Env.getCtx(), 0, get_TrxName());
				reg.setSampleType("1");
				reg.setAD_Org_ID(AD_Org_ID);
				reg.setListDetails("10000018");
				isSave = reg.save();
				if(isSave == true)
				{
					MReceiving rcv = new MReceiving(Env.getCtx(), 0, get_TrxName());
					rcv.setM_Product_ID(product_id);
					rcv.setC_InvoiceLine_ID(C_InvoiceLine_ID);
					rcv.setTransPort_ID("N/A");
					//rcv
				}

			
			

		
	}*/
	
	private void makePayment()
	{
		boolean IsReceipt=false;
		String paymentDocNo_str="";
		Timestamp DateTrx = (Timestamp)trxDateField.getValue();
		getCashBook();
		
		MCash cash = new MCash(Env.getCtx(), 0, get_TrxName());
		cash.setAD_Org_ID(AD_Org_ID);
		cash.setName("Payment For Invoice : " + docNo);
		cash.setDateAcct(DateTrx);
		cash.setStatementDate(DateTrx);
		cash.setC_CashBook_ID(C_CashBook_ID);
		cash.setBeginningBalance(Env.ZERO);
		cash.setEndingBalance(Env.ZERO);
		//cash.setDocStatus("DR");
		IsReceipt = cash.save();
		if(IsReceipt == false)
		{
			isSave=false;
			info = info + " Cash Journal Not Saved.";
			return;
		}else
		{
			MCashLine cashline = new MCashLine(cash);
			System.out.println(new BigDecimal(paymentValue.getValue()));
			cashline.setCashType("I");
			cashline.setC_Currency_ID(322); //BDT
			//cashline.setC_Invoice_ID(C_Invoice_ID);
			cashline.setInvoice (mInvoice);
			cashline.setLine(10);
			//cashline.setAmount((new BigDecimal(paymentValue.getValue())).negate());
			cashline.setDescription("Lab Invoice Payment");

			IsReceipt = cashline.save();
			if(IsReceipt == false)
			{
				isSave=false;
				info = info+"<br><font color=red>Error: Payment Not Saved.Please try again.</font>";
			}
			else
			{
				cash.setDocAction(cash.DOCACTION_Complete);
				IsReceipt=cash.processIt(cash.DOCACTION_Complete);
				if(IsReceipt == false)
				{
					isSave=false;
				}
				else
				{
					info = info + "Cash Journal: " + cash.getName();
				}
			}
		}
		return;
		
	}
	
	int C_CashBook_ID=0;
	private void getCashBook()
	{	
		C_CashBook_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append( "SELECT C_CashBook_ID from C_CashBook where isactive = 'Y' and AD_Org_ID=" +AD_Org_ID);

		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					C_CashBook_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
	}
	
	int C_Charge_ID=0;
	private void getcharge(){
		
		C_Charge_ID=0;

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append( "select C_Charge_ID from C_Charge where name='Trade Discount' and ad_client_id=" +AD_Client_ID);

		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					C_Charge_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
	}
	
	private void cmd_selection(Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				if(selected)
				{
					data.remove(i);
					
					Allproducttot = Env.ZERO;
					if(data.size() > 0)
					{
						addProductLines();
						for (int j = 0; j < data.size(); j++) 
						{
							Vector productLine = (Vector) data.get(j);
							addDisplay(productLine);
							BigDecimal price = (BigDecimal)productLine.get(2);
							Allproducttot = Allproducttot.add(price);
						}
						
						BigDecimal disper = (BigDecimal)disPerTextBox.getValue();
						BigDecimal distotal = (BigDecimal)disTotalTextBox.getValue();
						
						if(disper.compareTo(Env.ZERO) == 1)
						{
							BigDecimal totalDiscount = Env.ZERO;
							BigDecimal grandTotal = Env.ZERO;
							
							if(Allproducttot.compareTo(Env.ZERO) ==1)
							{
								totalDiscount = (Allproducttot.multiply(disper)).divide(new BigDecimal(100));
							}
							totaldisLabel.setValue(""+totalDiscount);
							grandTotal = Allproducttot.subtract(totalDiscount);
							gndtotValueLabel.setValue(""+grandTotal);
							paymentValue.setValue(""+grandTotal);
							
						}
						if(distotal.compareTo(Env.ZERO) ==1)
						{
							BigDecimal totalDiscount = Env.ZERO;
							BigDecimal grandTotal = Env.ZERO;
							
						
							totalDiscount = distotal;
							grandTotal = Allproducttot.subtract(totalDiscount);
							
							totaldisLabel.setValue(""+totalDiscount);
							gndtotValueLabel.setValue(""+grandTotal);
							paymentValue.setValue(""+grandTotal);
							
						}
						
						
						
						
						totamountvalueDisplay();
					}
					else
					{
						addProductLines();
						totaldisLabel.setValue(""+0.0);
						gndtotValueLabel.setValue(""+0.0);
						paymentValue.setValue(""+0.0);
						totamountvalueDisplay();
					}
					
				}
			}
			
		}
	}
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx
	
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
	


//	@Override
//	protected void initForm() {
//		// TODO Auto-generated method stub
//		log.info("");
//		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
//		try
//		{
//			confirmPanel = new ConfirmPanel(true);
//			dynParameter();
//			AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
//			loginUser_ID=Env.getAD_User_ID(Env.getCtx());
//			
//			createSelectionPanel();
//			createMainPanel();
//			confirmPanel.addActionListener(Events.ON_CLICK, this);
//			confirmPanel.setEnabled("Ok", false);
//		}
//		catch(Exception e)
//		{
//			log.log(Level.SEVERE, "", e);
//		}
//		
//	}
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();

		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);
		
		AD_Column_ID = 1402;       
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		productSearch.addValueChangeListener(this);
						
		productAmount = new WNumberEditor("productAmount", false, false, true, DisplayType.Quantity, "");
		productAmount.addValueChangeListener(this);
		
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	}
	
	private void createSelectionPanel ()
	{
		if(data.size() > 0)
		{
			data.clear();
		}
		
		Caption caption = new Caption("Invoice Details");
		caption.setStyle("font-weight:bold;color:black");
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		row1.appendCellChild(farmerlbl,1);
		row1.appendCellChild(farmerTextBox,2);
		farmerTextBox.setFocus(true);
		farmerTextBox.setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold");
		
		row1.appendCellChild(farmerMBlbl,1);
		row1.appendCellChild(farmerMBTextBox,2);
		farmerMBTextBox.setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold");
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField,3);
		
		orgField.setRows(1);
		orgField.setMold("select");
		orgField.setStyle("width:200px");		
		//orgField.setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold");
		orgField.addActionListener(this);
		
		KeyNamePair[] toTrxOrgFieldKeyNamePair = getOrg();
		orgField.removeAllItems();
		for (int i = 0; i < toTrxOrgFieldKeyNamePair.length; i++)
		{
			orgField.appendItem(toTrxOrgFieldKeyNamePair[i].getName(), toTrxOrgFieldKeyNamePair[i]);
		}
		
		
		
		
		row1.appendCellChild(datelbl,1);
		row1.appendCellChild(trxDateField.getComponent(),2);
		
		
		grpProductPanel.appendChild(productListPanel);
		productListPanel.setVisible(true);
		
		Rows prows = null;
		Row prow1 = null;
		
		Grid productLayout = new Grid();
		
		productLayout.setHeight("100%");
		
		productListPanel.appendChild(productLayout);
		productLayout.setVisible(true);
		prows = productLayout.newRows();
		
		prow1 = prows.newRow();
		
		prow1.appendCellChild(productlbl,1);
		prow1.appendCellChild(productSearch.getComponent(),1);
		
		prow1.appendCellChild(addBtn,1);
		addBtn.setVisible(true);
		String tooltiptext="Press this button to add.";
		addBtn.setTooltiptext(tooltiptext);
		addBtn.addActionListener(this);
		addBtn.setWidth("120px");
		addBtn.setStyle("font-weight:bold;color:blue");
		

		disPerLabel.setValue("Discount(%)");
		disPerLabel.setStyle("font-size: 12px");
		prow1.appendCellChild(disPerLabel,1);
		disPerTextBox.setValue("0.00");
		disPerTextBox.setReadWrite(true);
		prow1.appendCellChild(disPerTextBox.getComponent(),1);
		disPerTextBox.addValueChangeListener(this);
		

		disTotalLabel.setValue("Discount In Total");
		disTotalLabel.setStyle("font-size: 12px");
		prow1.appendCellChild(disTotalLabel,1);
		disTotalTextBox.setValue("0.00");
		disTotalTextBox.setReadWrite(true);
		prow1.appendCellChild(disTotalTextBox.getComponent(),1);
		disTotalTextBox.addValueChangeListener(this);

		
		nameofBreedLabel.setValue("Name Of Breed");
		nameofBreedLabel.setStyle("font-size: 12px");
		prow1.appendCellChild(nameofBreedLabel,1);
		prow1.appendCellChild(nameofBreedBox,2);
		
		
		prow1 = prows.newRow();
		
		diagnosisLabel.setValue("Diagnosis");
		diagnosisLabel.setStyle("font-size: 12px");
		prow1.appendCellChild(diagnosisLabel,1);
		prow1.appendCellChild(diagnosisBox,2);
		
		
		
		Quantity.setValue("Order Qty");
		Quantity.setStyle("");
		prow1.appendCellChild(Quantity,1);
		prow1.appendCellChild(productAmount.getComponent(),1);
		productAmount.setValue(1.0);
		productAmount.addValueChangeListener(this);
		
		
		//prow1.setSpans("1,1,1,5");
		prow1.appendCellChild(desLabel,1);
		prow1.appendCellChild(desField,4);
		desField.setStyle("width:100%;");
		
		
		
		
		
		addProductLines();
		grandtotDisplay();
		getPriceLists();
		getPriceList_Version();
		
		
	}
	

	
	public void addProductLines()
	{
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		} 
		
		if(selectedProductListPanel != null)
		{
			selectedProductListPanel.getChildren().clear();
		}
		
		if(m_selectionList.size() > 0)
		{
			m_selectionList.clear();
			
		}
		
		
		productColRow = productRows.newRow();
		
		Label t = new Label("Remove");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("Code");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("Test Name");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("Price");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("Quantity");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		
		grpSelectProd.setVisible(true);
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "INVOICE LINES"));
		title.setStyle("font-weight:bold;color:black");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		
		grpSelectProd.appendChild(selectedProductListPanel);
		//selectedProductListPanel.setStyle("height:60%; width:59%; position:absolute;  overflow:auto;top:20%");
		selectedProductListPanel.appendChild(selectProdLayout);
	}
	
	private void createMainPanel ()
	{
		
		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; overflow:auto; position:absolute; background:#ccffff");
		form.appendChild(grpSelectionPanel);
		
		grpProductPanel.setStyle("width:98%; left:0%; top:10%; overflow:auto; position:absolute; background:#FAF0E6");
		form.appendChild(grpProductPanel);
		
		grpSelectProd.setStyle("height:60%; width:59%; position:absolute;  overflow:auto;top:23%");
		form.appendChild(grpSelectProd);
		
		
		grptotalPanel.setStyle("height:25%; width:38%; position:absolute; right:2%; overflow:auto;top:23%");
		form.appendChild(grptotalPanel);
		
		
		
		
		grppaymentPanel.setStyle("height:20%; width:35%; position:absolute; right:0%; overflow:auto;top:47%");
		form.appendChild(grppaymentPanel);
		grppaymentPanel.setVisible(false);
		
		
		confirmPanel.setStyle("height:12px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
	}
	
	private void addProduct()
	{
		if(M_Product_ID ==0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Test Name Before Add");
			return;
		}
		
		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
		
		BigDecimal priceEntered = getProductPrice(M_Product_ID);
		BigDecimal quantity = (BigDecimal)productAmount.getValue();
		
		Vector<Object> line = new Vector<Object>();
		line.add(mp.getValue());
		line.add(mp.getName());
		line.add(priceEntered);
		line.add(M_Product_ID);
		line.add(quantity);
		data.add(line);
		
		Allproducttot = Env.ZERO;
		if(data.size() > 0)
		{
			addProductLines();
			confirmPanel.setEnabled("Ok", true);
			for (int i = 0; i < data.size(); i++) 
			{
				Vector productLine = (Vector) data.get(i);
				addDisplay(productLine);
				BigDecimal price = (BigDecimal)productLine.get(2);
				BigDecimal qty = (BigDecimal)productLine.get(4);
				Allproducttot = Allproducttot.add(price.multiply(qty));
			}
			totamountvalueDisplay();
			paymentDisplay();
		}
		M_Product_ID = 0;
		
		
		BigDecimal disper = (BigDecimal)disPerTextBox.getValue();
		BigDecimal distotal = (BigDecimal)disTotalTextBox.getValue();
		Boolean isDiscout = false;
		
		if(disper.compareTo(Env.ZERO) == 1)
		{
			BigDecimal totalDiscount = Env.ZERO;
			BigDecimal grandTotal = Env.ZERO;
			
			if(Allproducttot.compareTo(Env.ZERO) ==1)
			{
				totalDiscount = (Allproducttot.multiply(disper)).divide(new BigDecimal(100));
			}
			totaldisLabel.setValue(""+totalDiscount);
			grandTotal = Allproducttot.subtract(totalDiscount);
			gndtotValueLabel.setValue(""+grandTotal);
			paymentValue.setValue(""+grandTotal);
			isDiscout = true;
			
		}
		if(distotal.compareTo(Env.ZERO) ==1)
		{
			BigDecimal totalDiscount = Env.ZERO;
			BigDecimal grandTotal = Env.ZERO;
			
		
			totalDiscount = distotal;
			grandTotal = Allproducttot.subtract(totalDiscount);
			
			totaldisLabel.setValue(""+totalDiscount);
			gndtotValueLabel.setValue(""+grandTotal);
			paymentValue.setValue(""+grandTotal);
			isDiscout = true;
		}
		if(isDiscout == false)
		{
			gndtotValueLabel.setValue(""+Allproducttot);
			paymentValue.setValue(""+Allproducttot);
		}
	}
	
	private void addDisplay(Vector productLine) 
	{
		productRow = productRows.newRow();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
        cb.setImage("/images/DeleteSelection16.png");
        m_selectionList.add(cb);
        productRow.appendCellChild(cb,1);
        
        
        String sl =""+productLine.get(0);
        Label prodlabel = new Label(sl);
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		Label particularValue = new Label(""+productLine.get(1));
		particularValue.setStyle("font-size: 13px");
		productRow.appendCellChild(particularValue,1);
		
		prodlabel = new Label(""+productLine.get(2));
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		prodlabel = new Label(""+productLine.get(4));
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
	}
	
	private void getPriceLists()
	{
		
		p_M_PriceList_ID=0;
		

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append( "select * from  M_PriceList where isSoPricelist='Y' and isActive='Y' and name like 'Gazipur Lab PriceList%' "
				+ "and ad_client_id=" +AD_Client_ID);

		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					p_M_PriceList_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	
	
	}
	
	private BigDecimal getProductPrice(int m_M_Product_ID)
	{
		BigDecimal priceEntered = Env.ZERO;
		String sql = "select mp.pricestd as pricelist "
				+ " from M_ProductPrice mp " 
				+ " INNER JOIN M_Product p ON (p.M_Product_ID=mp.M_Product_ID)  where"
				+ " M_PriceList_Version_ID= " + M_PriceList_Version_ID  
				+ " AND  p.M_Product_ID =" + m_M_Product_ID + "";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				priceEntered = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return priceEntered;
		
	}
	
	private void  getPriceList_Version(){
		
		StringBuffer sql = new StringBuffer("");
		//int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp date_order=(Timestamp)trxDateField.getValue();
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append( "SELECT   M_PriceList_Version_ID,name from M_PriceList_Version where ad_client_id=" +AD_Client_ID+
					" and M_priceList_ID = "+p_M_PriceList_ID+
					" and validfrom = "
					+ "(Select max(validfrom) from M_PriceList_Version where isActive='Y' and M_priceList_ID = "+p_M_PriceList_ID
					+ " and validfrom <= '"+date_order+"')"					
				);

		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					M_PriceList_Version_ID=rs.getInt(1);
					//prvField.setValue(rs.getString(2));


				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	private void grandtotDisplay()
	{
		grptotalPanel.getChildren().clear();
		Rows rows = null;
		Row row1 = null;
		
		Grid grptotalPanelLayout = GridFactory.newGridLayout();
		grptotalPanel.appendChild(grptotalPanelLayout);
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "TOTAL DETAILS"));
		title.setStyle("font-weight:bold;color:black");
		grptotalPanel.appendChild(title);
		
		rows = grptotalPanelLayout.newRows();
		row1 = rows.newRow();
		
		totLabel.setValue("Total ");
		totLabel.setStyle("font-size: 12px");
		row1.setStyle("background: white");
		row1.appendCellChild(totLabel,1);
		totValueLabel.setValue("0.00");
		totValueLabel.setStyle("font-size: 15px");
		row1.appendCellChild(totValueLabel.rightAlign(),1);
		
		
		
		
		
		
		row1 = rows.newRow();
		disLabel.setValue("Total Discount");
		disLabel.setStyle("font-size: 12px");
		row1.setStyle("background: white");
		row1.appendCellChild(disLabel,1);
		totaldisLabel.setValue("0.00");
		totaldisLabel.setStyle("font-size: 15px");
		row1.appendCellChild(totaldisLabel.rightAlign(),1);
		
		row1 = rows.newRow();
		gndtotLabel.setValue("Grand Total");
		gndtotLabel.setStyle("font-size: 12px");
		row1.setStyle("background: white");
		row1.appendCellChild(gndtotLabel,1);
		gndtotValueLabel.setValue("0.00");
		gndtotValueLabel.setStyle("font-size: 20px");
		row1.appendCellChild(gndtotValueLabel.rightAlign(),1);
		
		
	}
	
	private void paymentDisplay()
	{
		grppaymentPanel.getChildren().clear();
		grppaymentPanel.setVisible(true);
		Rows rows = null;
		Row row1 = null;
		
		Grid grptotalPanelLayout = GridFactory.newGridLayout();
		grppaymentPanel.appendChild(grptotalPanelLayout);
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "PAYMENT DETAILS"));
		title.setStyle("font-weight:bold;color:black");
		grppaymentPanel.appendChild(title);
		
		rows = grptotalPanelLayout.newRows();
		row1 = rows.newRow();
		
		
		
		paymentLabel.setValue("Paid Amount ");
		paymentLabel.setStyle("font-size: 12px");
		row1.setStyle("background: white");
		row1.appendCellChild(paymentLabel,1);
		//paymentValue.setValue(gndtotValueLabel.getValue());
		paymentValue.setStyle("font-size: 20px");
		row1.appendCellChild(paymentValue.rightAlign(),1);
		
		
		

		/*
		row1 = rows.newRow();
		dueLabel.setValue("Due Amount ");
		dueLabel.setStyle("font-size: 12px");
		//row1.setStyle("background: white");
		row1.appendChild(dueLabel);
		dueTextBox.setValue(Env.ZERO);
		dueTextBox.setReadWrite(false);
		row1.appendChild(dueTextBox.getComponent());
		*/
	}
	
	
	
	
	private void totamountvalueDisplay()
	{
		totValueLabel.setValue(String.valueOf(Allproducttot.setScale(2,BigDecimal.ROUND_FLOOR)+" Tk"));
		
	}
	
	private KeyNamePair[] getOrg()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select AD_Org_ID,Name from ad_org "
				   + " where name like '%Lab%' order by name ";


		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	String trxName1 = "WInvoiceForLab"; 
	Properties ctx = Env.getCtx();
	public boolean printReceipt(int T_Bill_Checking_ID) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Invoice PrintFormat' ";

		try {
			/*PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();*/
			pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
			rs=null;
			pstmt=null;
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			try {
				if(rs != null) rs.close();
				if(pstmt != null)  pstmt.close();
				rs=null;
				pstmt=null;
			}
			catch (SQLException e1) {
				log.log(Level.SEVERE, sql, e1);
			}
			return false;
		}
		finally {
			try {
				if(rs != null) rs.close();
				if(pstmt != null)  pstmt.close();
				rs=null;
				pstmt=null;
			}
			catch (SQLException e1) {
				log.log(Level.SEVERE, sql, e1);
			}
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
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("RECORD_ID");
			para.setP_Number(T_Bill_Checking_ID);
			para.setInfo("T_Bill_Checking_ID");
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
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		//trx1 = Trx.get(Trx.createTrxName(trxName), true);
		trx1 = Trx.get(Trx.createTrxName(trxName1), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init

}
