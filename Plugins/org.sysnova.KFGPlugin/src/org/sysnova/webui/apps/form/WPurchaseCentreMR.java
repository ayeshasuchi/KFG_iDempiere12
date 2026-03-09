package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MProduct;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWindow;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_LT_Analysis;
import org.compiere.model.X_LT_AnalysisLine;
import org.compiere.model.X_LT_Test_Property;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.model.X_T_Bill_MR;
import org.compiere.model.X_T_MPF_Registration;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.MPFToBilling;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;


public class WPurchaseCentreMR implements IFormController, EventListener<Event>,ValueChangeListener
{

	private static CLogger log = CLogger.getCLogger(WPurchaseCentreMR.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}


	Panel parameterPanel = new Panel();
	private Groupbox grpHeaderPanel = new Groupbox();
	private Groupbox grpReceivePanel = new Groupbox();
	
	int assignedBy_ID = 0;
	Row rcvProductColRow = null;
	Grid rcvProductLayout = new Grid();
	Rows rcvProductRows = rcvProductLayout.newRows();
	Row rcvProductRow = null;
	
	private Label assignedByLabel = new Label("Received By");
	private Label assignedByField = new Label();
	
	private Label billSubmitDateLabel = new Label("Receive Date");
	private WDateEditor billSubmitDateField = new WDateEditor();
	
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	
	Panel rcvDataListPanel = new Panel();
	ArrayList bill_List=new ArrayList();
	ArrayList button_List=new ArrayList();
	ArrayList saveList = new ArrayList();
	int M_InOut_ID = 0;
	int C_Order_ID = 0;
	int C_Invoice_ID = 0;
	private ArrayList invList = new ArrayList();
	
	
	Trx trx = null;
	private String info = "";
	private String m_trxName = null;
	Boolean isSave = true;
	
	//private Listbox wareHouseField = null;
	//private WSearchEditor bpartnerSearch = null;
	
	private WDateEditor orderDateField = new WDateEditor();
	
	private WNumberEditor quantityField = null;
	private WNumberEditor rcvquantityField = null;
	private WNumberEditor rcvbagsField = null;
	
	private Listbox bagsField = null;
	int bagsField_ID = 0;

	
	private Listbox locatorField = null;
	
	public WPurchaseCentreMR() 
	{	
		log.info("");
	Env.setContext(Env.getCtx(), m_WindowNo, "", "");
	try {
		confirmPanel = new ConfirmPanel(true);
		dynParameter();

		//createSelectionPanel();
		createMainPanel();
		addReceiveLines();
		confirmPanel.addActionListener(Events.ON_CLICK, this);
	} catch (Exception e) {
		log.log(Level.SEVERE, "", e);
	}

	}
	
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if(source instanceof Button){
			for(int i=0;i<button_List.size();i++)
			{
				Button chk = (Button) button_List.get(i);
				if(source == chk)
				{
					Vector productLine=(Vector)saveList.get(i);
					createMR(productLine);
					if(isEntered  == true)
						addReceiveLines();
					
					
				
				}
				
				
			}
		}
		else if (source == bagsField)
		{
			for(int i = 0; i< saveList.size() ; i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				WNumberEditor qtyeditor = (WNumberEditor)productLine.get(2);
				if(qtyeditor.getValue() == null)
				{
					continue;
				}
				BigDecimal qty = (BigDecimal) qtyeditor.getValue();
				if(qty.compareTo(Env.ZERO) != 1 )
				{
					FDialog.error(m_WindowNo, form, "Error","Quantity should be greater than zero.");
					isEntered = false;
					return;
				}
				
				
				
				
				WNumberEditor rcveditor = (WNumberEditor)productLine.get(6);

				
				
				WNumberEditor bageditor = (WNumberEditor)productLine.get(7);
				if(bageditor.getValue() == null)
				{
					return;
				}
				BigDecimal bagQty = (BigDecimal) bageditor.getValue();
				if(bagQty.compareTo(Env.ZERO) != 1 )
				{
					FDialog.error(m_WindowNo, form, "Error","Bag Quantity should be greater than zero.");
					isEntered = false;
					return;
				}
				

				Listbox warehouseBox = (Listbox)productLine.get(8);
				ListItem listitemWarehouse = (ListItem)warehouseBox.getSelectedItem();
				Object warehouseFieldvalue =null;
				KeyNamePair warehouseFieldKeyNamePair = null;
				int bagsField_ID = 0;
				if (listitemWarehouse != null)
				{
					warehouseFieldKeyNamePair = (KeyNamePair)listitemWarehouse.getValue();
					warehouseFieldvalue= warehouseFieldKeyNamePair.getKey();
					bagsField_ID = Integer.valueOf( warehouseFieldvalue+"").intValue();
				}
				
				
				BigDecimal bag = Env.ZERO;
				if(bagsField_ID == 1)
				{
					bag = new BigDecimal(650.00);
				}
				else if(bagsField_ID == 2)
				{
					bag = new BigDecimal(750.00);
				}
				else if(bagsField_ID == 3)
				{
					bag = new BigDecimal(1300.00);
				}
				else if(bagsField_ID == 4)
				{
					bag = new BigDecimal(150.00);
				}
				
				BigDecimal bagWeight = ((bagQty).multiply(bag)).divide(new BigDecimal(1000.00));
				
				BigDecimal qtyAfterBag = qty.subtract(bagWeight);

				int temp_ID = (int)productLine.get(0);
				ArrayList AnalysisLines = getAnalysisLines(temp_ID);
				BigDecimal totalDeduction = Env.ZERO;
				if(AnalysisLines.size() > 0)
				{
					desc = "";
					
					for(int j = 0; j < AnalysisLines.size() ; j++)
					{
						int lt_analysisline_id = (int) AnalysisLines.get(j);
						X_LT_AnalysisLine aline = new X_LT_AnalysisLine(Env.getCtx(),lt_analysisline_id,null);
						BigDecimal testResult = new BigDecimal(aline.getTestResult());
						X_LT_Test_Property property = new X_LT_Test_Property(Env.getCtx(), aline.getLT_Test_Property_ID() ,get_TrxName());
						
						BigDecimal stndardTO = Env.ZERO;
						String testProperty = null;
						if(((property.getName()).toLowerCase()).contains("moisture"))
						{
							stndardTO = new BigDecimal(17);
							testProperty = "moisture";
						}
						else if(((property.getName()).toLowerCase()).contains("dust"))
						{
							stndardTO = new BigDecimal(3);
							testProperty = "dust";
						}
						else if(((property.getName()).toLowerCase()).contains("fungus"))
						{
							stndardTO = new BigDecimal(5);
							testProperty = "fungus";
						}
						else if(((property.getName()).toLowerCase()).contains("broken"))
						{
							stndardTO = new BigDecimal(5);
							testProperty = "broken";
						}
						
						if( (aline.getOnSpotStandard()).compareTo(testResult) == -1)
						{
							BigDecimal deductionPer = Env.ZERO;
							// if(stndardTO.compareTo(Env.ZERO) ==1 )
							// {
								 /****
								if( stndardTO.compareTo(testResult) == 1)
								{
									deductionPer = stndardTO.subtract(testResult);
									 
								}
								 */
								//if( aline.getOnSpotStandard().compareTo(testResult) == -1)
								//{
									deductionPer = testResult.subtract(aline.getOnSpotStandard());
								//}
							// }
							 if(deductionPer.compareTo(Env.ZERO) == 1)
							 {
								 BigDecimal propertywisededuc = (qtyAfterBag.multiply(deductionPer)).divide(new BigDecimal(100.00));
								 totalDeduction = totalDeduction.add(propertywisededuc);
								 desc = desc + "," + property.getName()+ ",Deduction "+deductionPer + "% " + ",Deducted Qty :" + propertywisededuc ;
							 }
						}
					}
				}
				
				
				BigDecimal finalWght = qtyAfterBag.subtract(totalDeduction);
				rcveditor.setValue(finalWght);
				desc = desc + "," + "Bag Weight Deduction :" + bagWeight;
				desc = desc + "," + "Total Deduction :" + totalDeduction;
			}
			
		}
		
	}
	
	Boolean icommit = true;
	Boolean isEntered = true;
	private String createMR(Vector line) throws Exception
	{
		try 
		{
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("MaizeOnSpotMR"), true);	      	
	      	trx.start();
	      	if (trx.isActive()) 
			{
	      		set_TrxName(trx.getTrxName());
	      		
	      		info = "";
	    		isEntered = true;
	    		int LT_Analysis_ID = 0;
	    		
	    		int M_Locator_ID = 0;
	    		
	    		
	    		LT_Analysis_ID = (int) line.get(0);
	    		X_LT_Analysis anlysis= new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID,get_TrxName());
	    		
	    		int C_Order_ID = (int) line.get(3);
	    		int C_OrderLine_ID = (int) line.get(4);
	    		
	    		MOrder porder = new MOrder(Env.getCtx(),C_Order_ID,null);
	    		MOrderLine orderLine = new MOrderLine(Env.getCtx(),C_OrderLine_ID,null);
	    		
	    		
	    		WDateEditor dateeditor = (WDateEditor)line.get(1);
	    		if((Timestamp) dateeditor.getValue() == null)
	    		{
	    			FDialog.error(m_WindowNo, form, "Error","Please select date.");
	    			isEntered = false;
	    			return "";
	    		}
	    		
	    		
	    		WNumberEditor qtyeditor = (WNumberEditor)line.get(6);
	    		if(qtyeditor.getValue() == null)
	    		{
	    			FDialog.error(m_WindowNo, form, "Error","Please enter quantity.");
	    			isEntered = false;
	    			return "";
	    		}
	    		
	    		BigDecimal qty = (BigDecimal) qtyeditor.getValue();
	    		if(qty.compareTo(Env.ZERO) != 1 )
	    		{
	    			FDialog.error(m_WindowNo, form, "Error","Quantity should be greaer than zero.");
	    			isEntered = false;
	    			return "";
	    		}
	    		
	    		if(orderLine.getQtyOrdered().compareTo(qty) == -1)
	    		{
	    			FDialog.error(m_WindowNo, form, "Error","Received Quantity should be greaer than ordered qty.");;
	    			isEntered = false;
	    			return "";
	    		}
	    		
	    		WNumberEditor bageditor = (WNumberEditor)line.get(7);
	    		if(bageditor.getValue() == null)
	    		{
	    			FDialog.error(m_WindowNo, form, "Error","Please enter bag qty.");
	    			isEntered = false;
	    			return "";
	    		}
	    		BigDecimal bagQty = (BigDecimal) bageditor.getValue();
	    		if(bagQty.compareTo(Env.ZERO) != 1 )
	    		{
	    			FDialog.error(m_WindowNo, form, "Error","Bag Quantity should be greater than zero.");
	    			isEntered = false;
	    			return "";
	    		}
	    		
	    		
	    		Listbox warehouseBox = (Listbox)line.get(5);
	    		ListItem listitemWarehouse = (ListItem)warehouseBox.getSelectedItem();
	    		Object warehouseFieldvalue =null;
	    		KeyNamePair warehouseFieldKeyNamePair = null;
	    		if (listitemWarehouse != null)
	    		{
	    			warehouseFieldKeyNamePair = (KeyNamePair)listitemWarehouse.getValue();
	    			warehouseFieldvalue= warehouseFieldKeyNamePair.getKey();
	    			M_Locator_ID=Integer.valueOf( warehouseFieldvalue+"").intValue();
	    		}
	    		if(M_Locator_ID <= 0)
	    		{
	    			FDialog.error(m_WindowNo, form, "Error","Please select locator.");
	    			isEntered = false;
	    			return "";
	    		}
	    		
	    		
	    		
	    		
	    		
	    		
	    		MBPartner bp = new MBPartner(Env.getCtx(),porder.getC_BPartner_ID(),null);
	    		
	    		String description = desc;
	    		MInOut mInOut = new MInOut(Env.getCtx(), 0, get_TrxName());
	    		mInOut.setIsSOTrx(false);
	    		mInOut.setShipDate((Timestamp) dateeditor.getValue());
	    		mInOut.setDescription(description);
	    		mInOut.setBPartner(bp);
	    		mInOut.setDocAction(mInOut.DOCACTION_Complete);
	    		mInOut.setIsApproved(true);
	    		mInOut.setDeliveryRule(porder.DELIVERYRULE_Availability);
	    		mInOut.setC_Order_ID(porder.get_ID());
	    		mInOut.setSendEMail(false);
	    		mInOut.setAD_Org_ID(porder.getAD_Org_ID());
	    		mInOut.setM_Warehouse_ID(porder.getM_Warehouse_ID());
	    		mInOut.setDateAcct((Timestamp) dateeditor.getValue());
	    		mInOut.setDateReceived((Timestamp) dateeditor.getValue());
	    		mInOut.setMovementDate((Timestamp) dateeditor.getValue());
	    		
	    		mInOut.setMovementType("V+");
	    		mInOut.setC_DocType_ID(1000014);
	    		mInOut.setDeliveryRule("A");
	    		mInOut.setDeliveryViaRule("P");
	    		mInOut.setSalesRep_ID(porder.getSalesRep_ID());
	    		mInOut.setC_Activity_ID(porder.getC_Activity_ID());
	    		mInOut.setFreightCostRule("I");
	    		mInOut.setIsInDispute(false);
	    		mInOut.setIsInTransit(false);
	    		mInOut.setIsPrinted(false);
	    		mInOut.setPriorityRule("5");
	    		mInOut.setProcessed(false);
	    		boolean isSaveSO=mInOut.save();
	    		int M_Inout_ID=mInOut.get_ID();
	    		if(!isSaveSO)
	    		{
	    			icommit=false;
	    			info=info+"<br>"+"\n<font color=red size=3>Error : MR :"+mInOut.getDocumentNo()+ "(Not Saved).\n"+"" +
	    			"The reason May be:"+Msg.translate(Env.getCtx(),mInOut.getProcessMsg())+"\n Please Contact System Admin\n";
	    		}
	    		else
	    		{
	    			MInOutLine mInoutLine=null;
	    			boolean isSave_mInoutLineLine=false;
	    			mInoutLine=new MInOutLine(mInOut);
	    			mInoutLine.setDescription(porder.getDescription());
	    			mInoutLine.setC_OrderLine_ID(orderLine.get_ID());
	    			mInoutLine.setAD_Org_ID(porder.getAD_Org_ID());
	    			mInoutLine.setM_Product_ID(orderLine.getM_Product_ID());
	    			mInoutLine.setLine(10);
	    			mInoutLine.setC_UOM_ID(orderLine.getC_UOM_ID());
	    			mInoutLine.setM_AttributeSetInstance_ID(orderLine.getM_AttributeSetInstance_ID());

	    			mInoutLine.setQtyEntered(qty);
	    			mInoutLine.setC_UOM_ID(orderLine.getC_UOM_ID());
	    			MProduct mp=new MProduct(Env.getCtx(),orderLine.getM_Product_ID(),null);
	    			mInoutLine.setMovementQty(qty);
	    			mInoutLine.setIsInvoiced(false);
	    			mInoutLine.setIsDescription(false);
	    			mInoutLine.setM_Locator_ID(M_Locator_ID);
	    			mInoutLine.setProcessed(false);
	    			isSave_mInoutLineLine=mInoutLine.save();
	    			
	    			if (isSave_mInoutLineLine && mInOut != null && icommit==true){		
	    				boolean isProcessed=mInOut.processIt(mInOut.DOCACTION_Complete);
	    				if(!isProcessed){
	    					icommit=false;
	    					info=info+"<br>"+"\n<font color=red size=3>Error : MR :"+mInOut.getDocumentNo()+ "(Not Completed).\n"+"" +
	    					"The reason May be:"+Msg.translate(Env.getCtx(),mInOut.getProcessMsg())+"\n Please Contact System Admin\n";
	    				}
	    				else
	    				{
	    					mInOut.setDocStatus(mInOut.DOCACTION_Complete);
	    					if(mInOut.save())
	    					{
	    						info = info + "MR completed. MR No: " + mInOut.getDocumentNo();
	    						String in="<font color=blue face=verdana>Save successfully. <br> Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
	    						isSave = true;
	    						
	    						if(isSave == true)
	    						{
	    							
	    							
	    							trx.commit();
	    							isSave = true;
	    							if(isSave == true)
		    						{
		    						int docRef = getCInvId(mInOut.getC_Order_ID());
		    						
		    						if(porder.getAD_Org_ID() !=  anlysis.getAD_Org_ID())
	    							{
		    							String challanNo = anlysis.getUnloading_Point();
		    							MInvoice inv = new MInvoice(Env.getCtx(), docRef,get_TrxName());
		    							BigDecimal taxAmt = getTaxAmt(inv.getC_Invoice_ID());
		    							isSave = sendToBilling(porder.getC_Order_ID(),docRef,(inv.getGrandTotal().add(taxAmt)),mInOut.getM_InOut_ID(),challanNo);
		    							if(isSave == false)
		    							{

			    							isSave = false;
			    							info = info + "Invoice is not sent to billing. Inv No: " + inv.getDocumentNo();
			    							try {
			    								trx.rollback();
			    							} catch (Exception e1) {
			    								System.out.println("trx Rollback Excep"+ e1.getMessage());
			    								FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
			    							}
			    							System.out.println("Transaction has rollbacked");
			    							//info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			    							FDialog.info(m_WindowNo, form, "info", info);
			    						
		    							}
		    							else
		    							{
		    								info = info + "Invoice is sent to billing. Inv No: " + inv.getDocumentNo();
		    							}
	    							
	    							}
		    						try {
		    							FDialog.ask(m_WindowNo, form,in, new Callback<Boolean>() {
		    								
		    								@Override
		    								public void onCallback(Boolean result) 
		    								{
		    									boolean isPrint = true;
		    										if(result)
		    										{
		    											isPrint = printReceipt(docRef);
		    										}
		    										if(isPrint == false)
		    										{
		    											info = info + "Report Is Not Printed. ";
		    										}
		    										else
		    										{
		    											try {
		    													
		    											} catch (Exception e) {
		    											e.printStackTrace();
		    											}
		    										}
		    										
		    										//info = info + "Invoice Printed";
		    										//FDialog.info(m_WindowNo, form, info);
		    								}
		    							});
		    						} catch (Exception e) {
		    							// TODO: handle exception
		    						}
		    					}
	    						}
	    						else {
	    							isSave = false;
	    							try {
	    								trx.rollback();
	    							} catch (Exception e1) {
	    								System.out.println("trx Rollback Excep"+ e1.getMessage());
	    								FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
	    							}
	    							System.out.println("Transaction has rollbacked");
	    							//info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
	    							FDialog.info(m_WindowNo, form, "info", info);
	    						}
	    						
	    					}
	    					else
	    					{
	    						icommit=false;
	    						info=info+"<br>"+"\n<font color=red size=3>Error : MR :"+mInOut.getDocumentNo()+ "(Not Completed).\n"+"" +
	    								"The reason May be:"+Msg.translate(Env.getCtx(),mInOut.getProcessMsg())+"\n Please Contact System Admin\n";
	    						FDialog.info(m_WindowNo, form, "Information",info);
	    						return "";
	    					}
	    				}
	    			}
	    		}
	    		
	    		
	    		//FDialog.info(m_WindowNo, form, "Information",info);
	    		return "";
	      		
	      		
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
				set_TrxName(null);
			
		}
	      		
		return "";
		
		
	}
	
	private BigDecimal getTaxAmt(int C_Invoice_ID)
	{
		BigDecimal taxAmt=Env.ZERO;
		
		String sql = " Select sum(COALESCE(taxamt,0.0))"
				    +" from C_InvoiceTax inv"
				    +" where inv.C_Invoice_ID="+C_Invoice_ID
				    +" and processed ='Y' and C_Tax_ID > 0 ";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					taxAmt=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return taxAmt;
	}
	
	private boolean sendToBilling(int Order_ID, int Inv_ID,BigDecimal invamt,int Inout_ID,String challanNo)
	{
		boolean isBilling = true;
		
		MOrder ordr=new MOrder(Env.getCtx(),Order_ID,get_TrxName());
		int Submitted_By_ID=Env.getAD_User_ID(Env.getCtx());
		Long beginTine = (new java.util.Date()).getTime();
		
		X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),0,get_TrxName());
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
		
		MBPartner billbp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),get_TrxName());
		Timestamp expectDate=null;
		//if(billbp.isEmployee() == true)
		//{
			
		if(billbp.getC_PaymentTerm_ID() > 0)
		{
				MPaymentTerm pterm=new MPaymentTerm(Env.getCtx(),billbp.getC_PaymentTerm_ID(),get_TrxName());
				expectDate=new Timestamp(DateTrx.getTime()+(pterm.getNetDays() * 24 * 60 * 60 * 1000));

		}
		else
		{
				expectDate=new Timestamp(DateTrx.getTime()+(10 * 24 * 60 * 60 * 1000));
		}
		
		billCheck.setC_Order_ID(Order_ID);
		billCheck.setB_Submit_date(DateTrx);
		billCheck.setE_Payment_date(expectDate);
		billCheck.setAD_Org_ID(ordr.getAD_Org_ID());
		billCheck.setBill_Number(beginTine.toString());	
		//billCheck.setM_Receipt(m_receipt);
		billCheck.setVat_Deduction("NA");
		billCheck.setsupplier_challan("NA");
		billCheck.setSubmitted_By_ID(Submitted_By_ID);
		billCheck.setAmount(invamt);
		billCheck.setConfirm(true);
		billCheck.setC_BPartner_ID(ordr.getC_BPartner_ID());
        billCheck.setbillType("MPF Payment"); 
        billCheck.setC_DocType_ID(getDocumentType());
        
        if(billCheck.save()){
			info=info+" Bill No : "+beginTine.toString()+" is saved.";
			//String challanNo="";
			//int mr_ID=getMR(challanNo);
			int inv_id=Inv_ID;
			
			X_T_Bill_MR billMR=new X_T_Bill_MR(Env.getCtx(),0,get_TrxName());
			billMR.setT_Bill_Checking_ID(billCheck.getT_Bill_Checking_ID());
			billMR.setDocumentNo(challanNo);
			billMR.setM_InOut_ID(Inout_ID);
			billMR.setC_Invoice_ID(inv_id);
			
			if(!billMR.save()){
				info=info+" <br><font color=red>@ERROR@ Challan No : "+challanNo+" is not saved.</font>";
				isBilling=false;
			}
		}
		else{
			info=info+"<br><font color=red> @ERROR@ Bill No : "+beginTine.toString()+" can not be saved.</font>";
			isBilling=false;
		}
		
		
		return isBilling;
	}
	
	
	private int getDocumentType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID from C_DocType where name = 'Bill Checking' and ad_client_id="+AD_Client_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				C_DocType_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return C_DocType_ID;
	}
	
	private int getCInvId(int C_Order_ID)
	{
		int C_Invoice_ID = 0;
		String sql = ""+
					 " Select C_Invoice_ID From C_Invoice WHERE C_Order_ID = " +C_Order_ID;
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){				
				C_Invoice_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return C_Invoice_ID;
	}
	
	
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	Properties ctx = Env.getCtx();

	public boolean printReceipt(int DocRef) 
	{
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='Invoice PrintFormat' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) 
			{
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
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("RECORD_ID");
			para.setP_Number(DocRef);
			para.setInfo("RECORD_ID");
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
		trx1 = Trx.get(Trx.createTrxName("PurchaseCentreMR"), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	

	String desc = "";
	
	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);
	
		if(((String)name).equals("quantityField") || ((String)name).equals("rcvbagsField"))
		{
			for(int i = 0; i< saveList.size() ; i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				WNumberEditor qtyeditor = (WNumberEditor)productLine.get(2);
				if(qtyeditor.getValue() == null)
				{
					continue;
				}
				BigDecimal qty = (BigDecimal) qtyeditor.getValue();
				if(qty.compareTo(Env.ZERO) != 1 )
				{
					FDialog.error(m_WindowNo, form, "Error","Quantity should be greater than zero.");
					isEntered = false;
					return;
				}
				
				
				
				
				WNumberEditor rcveditor = (WNumberEditor)productLine.get(6);

				
				
				WNumberEditor bageditor = (WNumberEditor)productLine.get(7);
				if(bageditor.getValue() == null)
				{
					return;
				}
				BigDecimal bagQty = (BigDecimal) bageditor.getValue();
				if(bagQty.compareTo(Env.ZERO) != 1 )
				{
					FDialog.error(m_WindowNo, form, "Error","Bag Quantity should be greater than zero.");
					isEntered = false;
					return;
				}
				

				Listbox warehouseBox = (Listbox)productLine.get(8);
				ListItem listitemWarehouse = (ListItem)warehouseBox.getSelectedItem();
				Object warehouseFieldvalue =null;
				KeyNamePair warehouseFieldKeyNamePair = null;
				int bagsField_ID = 0;
				if (listitemWarehouse != null)
				{
					warehouseFieldKeyNamePair = (KeyNamePair)listitemWarehouse.getValue();
					warehouseFieldvalue= warehouseFieldKeyNamePair.getKey();
					bagsField_ID = Integer.valueOf( warehouseFieldvalue+"").intValue();
				}
				
				
				BigDecimal bag = Env.ZERO;
				if(bagsField_ID == 1)
				{
					bag = new BigDecimal(650.00);
				}
				else if(bagsField_ID == 2)
				{
					bag = new BigDecimal(750.00);
				}
				else if(bagsField_ID == 3)
				{
					bag = new BigDecimal(1300.00);
				}
				else if(bagsField_ID == 4)
				{
					bag = new BigDecimal(150.00);
				}
				
				BigDecimal bagWeight = ((bagQty).multiply(bag)).divide(new BigDecimal(1000.00));
				
				BigDecimal qtyAfterBag = qty.subtract(bagWeight);

				int temp_ID = (int)productLine.get(0);
				ArrayList AnalysisLines = getAnalysisLines(temp_ID);
				BigDecimal totalDeduction = Env.ZERO;
				if(AnalysisLines.size() > 0)
				{
					desc = "";
					for(int j = 0; j < AnalysisLines.size() ; j++)
					{
						int lt_analysisline_id = (int) AnalysisLines.get(j);
						X_LT_AnalysisLine aline = new X_LT_AnalysisLine(Env.getCtx(),lt_analysisline_id,null);
						BigDecimal testResult = new BigDecimal(aline.getTestResult());
						X_LT_Test_Property property = new X_LT_Test_Property(Env.getCtx(), aline.getLT_Test_Property_ID() ,get_TrxName());
						
						BigDecimal stndardTO = Env.ZERO;
						String testProperty = null;
						if(((property.getName()).toLowerCase()).contains("moisture"))
						{
							stndardTO = new BigDecimal(17);
							testProperty = "moisture";
						}
						else if(((property.getName()).toLowerCase()).contains("dust"))
						{
							stndardTO = new BigDecimal(3);
							testProperty = "dust";
						}
						else if(((property.getName()).toLowerCase()).contains("fungus"))
						{
							stndardTO = new BigDecimal(5);
							testProperty = "fungus";
							continue;
						}
						else if(((property.getName()).toLowerCase()).contains("broken"))
						{
							stndardTO = new BigDecimal(5);
							testProperty = "broken";
						}
						
						if( (aline.getOnSpotStandard()).compareTo(testResult) == -1)
						{
							BigDecimal deductionPer = Env.ZERO;
							// if(stndardTO.compareTo(Env.ZERO) ==1 )
							// {
								 /****
								if( stndardTO.compareTo(testResult) == 1)
								{
									deductionPer = stndardTO.subtract(testResult);
									 
								}
								 */
								//if( aline.getOnSpotStandard().compareTo(testResult) == -1)
								//{
									deductionPer = testResult.subtract(aline.getOnSpotStandard());
								//}
							// }
							 if(deductionPer.compareTo(Env.ZERO) == 1)
							 {
								 BigDecimal propertywisededuc = (qtyAfterBag.multiply(deductionPer)).divide(new BigDecimal(100.00));
								 totalDeduction = totalDeduction.add(propertywisededuc);
								 desc = desc + "," + property.getName()+ ",Deduction "+deductionPer + "% " + ",Deducted Qty :" + propertywisededuc ;
							 }
						}
					}
				}
				
				
				BigDecimal finalWght = qtyAfterBag.subtract(totalDeduction);
				rcveditor.setValue(finalWght);
				desc = desc + "," + "Bag Weight Deduction :" + bagWeight;
				desc = desc + "," + "Total Deduction :" + totalDeduction;
			}
			
		}
		
		
		
	}
	
	
	private ArrayList getAnalysisLines(int M_Analysis_ID)
	{
		ArrayList AnalysisLines = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT lt_analysisline_id FROM lt_analysisline WHERE lt_analysis_id = " + M_Analysis_ID);
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				
				AnalysisLines.add(rs.getInt(1));

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return AnalysisLines;
	}
	
	
	private void dynParameter() throws Exception 
	{
		Properties ctx = Env.getCtx();
	}
	
	

	
	private void createSelectionPanel() 
	{

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpHeaderPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		
		assignedBy_ID = Env.getAD_User_ID(Env.getCtx());
		MUser usr=new MUser(Env.getCtx(),assignedBy_ID,null);
		String assignedBy=usr.getName();

		if(usr.getC_BPartner_ID() > 0){
			MBPartner bp=new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),null);
			assignedBy=bp.getValue()+"-"+bp.getName();
		}
		
		row1.appendCellChild(assignedByLabel.rightAlign(),1);
		row1.appendCellChild(assignedByField,1);
		assignedByField.setValue(assignedBy);
		assignedByField.setStyle("font-weight:bold");

		row1.appendCellChild(billSubmitDateLabel.rightAlign(),1);
		row1.appendCellChild(billSubmitDateField.getComponent(),1);
		billSubmitDateField.setReadWrite(false);
		


		//confirmPanel.setEnabled("Ok", true);
	}
	
	
	private void createMainPanel() {
		
		form.getChildren().clear();
		m_buttonGroups.clear();

		grpHeaderPanel.setStyle("width:98%;background:#ccffff;overflow:auto");
		form.appendChild(grpHeaderPanel);
		
		
		grpReceivePanel.setStyle("height:80%; width:98%;position:absolute; background:#FDF5E6 ;overflow:auto");
		form.appendChild(grpReceivePanel);
		
		//confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:92.5%; overflow:auto");
		//form.appendChild(confirmPanel);


		//confirmPanel.setEnabled("Ok", true);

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
		

		bill_List.clear();
		button_List.clear();
		saveList.clear();
		
		rcvProductColRow = rcvProductRows.newRow();
		
		rcvProductColRow.setStyle("background:#F5F5F5");

		
		Label t = new Label("Analysis ID");
		t.setStyle("font-weight:bold;color=blue");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Token No");
		t.setStyle("font-weight:bold;color=blue");
		rcvProductColRow.appendCellChild(t,1);

		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Purchase DocNO");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);


		t = new Label("Ordered Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);

		
		t = new Label("Received Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Quantity");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Received Bags");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		
		t = new Label("Bags' weight");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Net Received Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		
		t = new Label("Locator");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		
		t = new Label("Create MR");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Create MR";
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);
		
		bill_List=getALLPO();
		for(int i=0;i<bill_List.size();i++){
			Vector productLine = (Vector)bill_List.get(i);
			int temp_ID = (int) productLine.get(0);
			if(temp_ID > 0)
				addExistDisplay(productLine);
		}
	}
	
	private ArrayList getALLPO(){
		ArrayList data1=new ArrayList();
		int AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");

		String sql = " ( select analysis.lt_analysis_id, ordr.poreference, ordr.documentno,QtyOrdered,bp.value || '-'|| bp.name  "
				+ " ,ordr.c_order_id,ordrline.C_OrderLine_id from"
				+ " C_Order ordr join C_OrderLine ordrline on (ordrline.C_Order_id = ordr.C_Order_ID) "
				+ " join lt_analysis analysis on (ordr.c_order_id = analysis.c_order_id) " 
				+ " join C_BPartner bp on (bp.c_bpartner_id = ordr.c_bpartner_id)"
				+ " left join m_inoutline inoutline on (inoutline.C_OrderLine_id = ordrline.C_OrderLine_ID) "
				+ " where ordr.description like '%OnSpot%' and docstatus = 'CO' and inoutline.m_inoutline_id is null "
				+ " and ordr.ad_org_id = " + AD_Org_ID
				+ " ) union "
				+ " ( select analysis.lt_analysis_id, ordr.poreference, ordr.documentno,QtyOrdered,bp.value || '-'|| bp.name "
				+ " ,ordr.c_order_id,ordrline.C_OrderLine_id from "
				+ " C_Order ordr join C_OrderLine ordrline on (ordrline.C_Order_id = ordr.C_Order_ID) "
				+ " join lt_analysis analysis on (ordr.c_order_id = analysis.c_order_id) "
				+ " join C_BPartner bp on (bp.c_bpartner_id = ordr.c_bpartner_id)  "
				+ " left join m_inoutline inoutline on (inoutline.C_OrderLine_id = ordrline.C_OrderLine_ID) "
				+ " join m_inout mout on (mout.m_inout_id = inoutline.m_inout_id) "
				+ " where ordr.description like '%OnSpot%' and ordr.docstatus = 'CO' "
				+ " and  mout.docstatus = 'RE' "
				+ " and ordr.ad_org_id = " + AD_Org_ID
				+ " )";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getBigDecimal(4));
				line.add(rs.getString(5));
				line.add(rs.getInt(6));
				line.add(rs.getInt(7));
				data1.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data1;
	}
	
	
	private void addExistDisplay(Vector  productLine)
	{
		rcvProductColRow = rcvProductRows.newRow();
		rcvProductColRow.setHeight("0px");
		
		
		Vector<Object> line = new Vector<Object>();
		

		int temp_ID = (int) productLine.get(0);
		int order_ID = (int) productLine.get(5);
		int orderline_ID = (int) productLine.get(6);
		
		MOrder ordr = new MOrder(Env.getCtx(),order_ID,null);
		
		
		X_LT_Analysis anlysis = new X_LT_Analysis(Env.getCtx(),temp_ID ,get_TrxName());

		
		Label mpfNO = new Label("" + temp_ID);
		rcvProductColRow.appendCellChild(mpfNO,1);
			
		Label tokenNO = new Label("" + anlysis.getUnloading_Point());
		rcvProductColRow.appendCellChild(tokenNO,1);
		
		
		Label to_Account = new Label(""+(String) productLine.get(4));
		rcvProductColRow.appendCellChild(to_Account,2);
		

		
		
		Label bpdetails = new Label("" + productLine.get(2));
		rcvProductColRow.appendCellChild(bpdetails,1);
		
		
		Label Qty = new Label("" + productLine.get(3));
		rcvProductColRow.appendCellChild(Qty,2);
		
		
		orderDateField = new WDateEditor("editDateFinish", true, false, true,null);
		rcvProductColRow.appendCellChild(orderDateField.getComponent(),2);
		
		
		
		quantityField = new WNumberEditor("quantityField", false, false, false, DisplayType.Quantity, "quantityField");
		rcvProductColRow.appendCellChild(quantityField.getComponent(),2);
		quantityField.addValueChangeListener(this);
		
		
		

		rcvbagsField = new WNumberEditor("rcvbagsField", false, false, false, DisplayType.Quantity, "rcvbagsField");
		rcvProductColRow.appendCellChild(rcvbagsField.getComponent(),1);
		rcvbagsField.addValueChangeListener(this);
		
		bagsField = new Listbox();
		bagsField.setRows(1);
		bagsField.setMold("select");
		bagsField.setStyle("width:100px");
		KeyNamePair[] supplierChallanPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "650gm"));
		list.add(new KeyNamePair(2, "750gm"));
		list.add(new KeyNamePair(3, "1300gm"));
		list.add(new KeyNamePair(4, "150gm"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        supplierChallanPair=retValue;

		for (int i = 0; i < supplierChallanPair.length; i++)
		{
			bagsField.appendItem(supplierChallanPair[i].getName(), supplierChallanPair[i]);
		}
		bagsField.setSelectedIndex(1);
		bagsField_ID = 1;
		bagsField.addActionListener(this);
		
		rcvProductColRow.appendCellChild(bagsField,2);
		
		
		rcvquantityField = new WNumberEditor("rcvquantityField", false, false, false, DisplayType.Quantity, "rcvquantityField");
		rcvProductColRow.appendCellChild(rcvquantityField.getComponent(),2);
		rcvquantityField.setReadWrite(false);
		
		
		locatorField = new Listbox();
		locatorField.setRows(1);
		locatorField.setMold("select");
		int AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		KeyNamePair[] keyNamePair = getWareHouses(""+ordr.getM_Warehouse_ID());
		locatorField.removeAllItems();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		rcvProductColRow.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		locatorField.setWidth("100%");
		
		
		
		line.add(temp_ID);
		line.add(orderDateField);
		line.add(quantityField);
		line.add(order_ID);
		line.add(orderline_ID);
		line.add(locatorField);
		line.add(rcvquantityField);
		line.add(rcvbagsField);
		line.add(bagsField);
		
		
		
		
		Button createPaymentButton=new Button("Create MR");
		rcvProductColRow.appendCellChild(createPaymentButton,2);
		String tooltiptext="Press this button to create po";
		createPaymentButton.setTooltiptext(tooltiptext);
		createPaymentButton.addActionListener(this);
		createPaymentButton.setWidth("120px");
		createPaymentButton.setStyle("font-weight:bold;color:blue");;
		button_List.add(createPaymentButton);
		saveList.add(line);
	}
	
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = " "
			+" SELECT m_locator_ID,Value  FROM  m_locator  " 
			+" WHERE  M_Warehouse_ID="+orgId
			+" AND Value not like '%Transit%' "
			+" ORDER BY Value";//17 June 09
			
//		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	
	//private String			m_trxName = null;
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

}
