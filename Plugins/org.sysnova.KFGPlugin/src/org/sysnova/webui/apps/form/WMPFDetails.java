package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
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
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.WAttachment;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MProduct;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Order;
import org.sysnova.model.MInvoiceLineExt;
import org.sysnova.model.X_LT_Tester;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Bill_MR;
import org.sysnova.model.X_T_MPF_Registration;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.MPFDetails;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;

public class WMPFDetails extends MPFDetails implements IFormController,EventListener,ValueChangeListener
{
	private static CLogger log = CLogger.getCLogger(WMPFDetails.class);
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	private Label regNOlbl = new Label(" MPF No ");
	private Textbox regNoTextBox = new Textbox();
	
	private Label orderlbl = new Label(" P.O. No ");
	private Label orderValue = new Label("--");
	
	private Label bplbl = new Label(" Business Partner ");
	private Label bpValue = new Label("--");
	
	private Label intimelbl = new Label(" InTime ");
	private Label intimeValue = new Label("--");
	
	private Label trucknolbl = new Label(" Truck No ");
	private Label trucknoValue = new Label("--");
	
	private Label challannolbl = new Label(" Challan No");
	private Label challannoValue = new Label("--");
	
	private Label gateregnolbl = new Label(" Registration No (Gate)");
	private Label gateregnoValue = new Label("--");
	
	private Label weightlbl = new Label(" Weight (As Per Challan)");
	private Label weightValue = new Label("--");
	
	private Label wght1lbl = new Label(" 1st Weight");
	private WNumberEditor wght1TextBox = new WNumberEditor("wght1TextBox", false, false, false, DisplayType.Quantity, "wght1TextBox");
	

	private Label wght2lbl = new Label(" 2nd Weight");
	private WNumberEditor wght2TextBox = new WNumberEditor("wght2TextBox", false, false, false, DisplayType.Quantity, "wght2TextBox");

	
	private Label wght3lbl = new Label(" 3rd Weight");
	private WNumberEditor wght3TextBox = new WNumberEditor("wght3TextBox", false, false, false, DisplayType.Quantity, "wght3TextBox");
	
	private Label wght4lbl = new Label(" 4th Weight");
	private WNumberEditor wght4TextBox = new WNumberEditor("wght4TextBox", false, false, false, DisplayType.Quantity, "wght4TextBox");

	private WNumberEditor loadCost = new WNumberEditor("loadCost", false, false, false, DisplayType.Quantity, "loadCost");
	private WNumberEditor advPayment = new WNumberEditor("advPayment", false, false, false, DisplayType.Quantity, "advPayment");
	
	private Label headbaglbl = new Label(" Bags (As Per Challan)");
	private Label bagsValue = new Label("--");
	
	
	private Label cblbl = new Label(" Full Drier ");
	Checkbox cb = new Checkbox();
	
	
	
	private Textbox  note = new Textbox();
	private Textbox  unloadingPoint = new Textbox();
	
	
	private Label bagslbl = new Label("Less :  Bags' weight deduction Bag X# of Bags ");
	;
	
	
	private WNumberEditor rcvBags = new WNumberEditor("rcvBags", false, false, false, DisplayType.Quantity, "rcvBags");
	private WNumberEditor rcvKg = new WNumberEditor("rcvKg", false, false, false, DisplayType.Quantity, "rcvKg");
	private WNumberEditor netWeight = new WNumberEditor("netWeight", false, false, false, DisplayType.Quantity, "netWeight");
	private WNumberEditor drier_rcvBags = new WNumberEditor("drier_rcvBags", false, false, false, DisplayType.Quantity, "drier_rcvBags");
	private WNumberEditor drier_rcvBagsWght = new WNumberEditor("drier_rcvBagsWght", false, false, false, DisplayType.Quantity, "drier_rcvBagsWght");
	
	private WNumberEditor moisture = new WNumberEditor("moisture", false, false, false, DisplayType.Quantity, "moisture");
	private WNumberEditor dust = new WNumberEditor("dust", false, false, false, DisplayType.Quantity, "dust");
	private WNumberEditor broken = new WNumberEditor("broken", false, false, false, DisplayType.Quantity, "broken");
	private WNumberEditor fungus = new WNumberEditor("fungus", false, false, false, DisplayType.Quantity, "fungus");
	private WNumberEditor other = new WNumberEditor("other", false, false, false, DisplayType.Quantity, "other");
	
	
	private WNumberEditor moisture_qty = new WNumberEditor("moisture_qty", false, false, false, DisplayType.Quantity, "moisture_qty");
	private WNumberEditor dust_qty = new WNumberEditor("dust_qty", false, false, false, DisplayType.Quantity, "dust_qty");
	private WNumberEditor broken_qty = new WNumberEditor("broken_qty", false, false, false, DisplayType.Quantity, "broken_qty");
	private WNumberEditor fungus_qty = new WNumberEditor("fungus_qty", false, false, false, DisplayType.Quantity, "fungus_qty");
	private WNumberEditor other_qty = new WNumberEditor("other_qty", false, false, false, DisplayType.Quantity, "other_qty");

	
	private WNumberEditor total_deductn = new WNumberEditor("total_deductn", false, false, false, DisplayType.Quantity, "total_deductn");
	private WNumberEditor net_rcv = new WNumberEditor("net_rcv", false, false, false, DisplayType.Quantity, "net_rcv");
	private WNumberEditor drying_qty = new WNumberEditor("drying_qty", false, false, false, DisplayType.Quantity, "drying_qty");
	
	private WNumberEditor rejected_bags = new WNumberEditor("rejected_bags", false, false, false, DisplayType.Quantity, "rejected_bags");
	
	private WDateEditor trxDateField = new WDateEditor();

	//private Textbox manualMR = new Textbox();
	private Textbox erpMR = new Textbox();
	private Textbox mrInv = new Textbox();
	
	private Textbox dryingInv = new Textbox();
	private Textbox loadInv = new Textbox();
	
	
	private Label locLabel = new Label(" Locator");
	private Listbox locField = new Listbox();
	
	private Label particularValue = new Label();
	private Label deviationValue = new Label();
	
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grptotalPanel = new Groupbox();
	private Groupbox grpinvoicelPanel = new Groupbox();
	
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Panel productListPanel1 = new Panel();
	Panel qcDetailPanel = new Panel();
	Panel invPanel = new Panel();
	
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productColRow = null;
	Row productRow = null;
	
	
	
	
	boolean isPassed = false;
	ArrayList testPropertyList = new ArrayList();
	
	Grid rcvproductLayout = new Grid();
	Rows rcvproductRows = rcvproductLayout.newRows();
	Row rcvproductColRow = null;
	Row rcvproductRow = null;
	BigDecimal rcvedKG = Env.ZERO;
	BigDecimal bagsWght = Env.ZERO;
	BigDecimal totalDeduction = Env.ZERO;
	int C_Order_ID = 0;
	int T_MPF_Registration_ID = 0;
	int M_Locator_ID = 0;
	
	Button createMR=new Button("Create MR");
	Button createMEMO=new Button("Create CreditMemo");
	
	private Listbox bagsField = new Listbox();

	
	int bagsField_ID = 0;
	int drierbagsField_ID = 0;
	
	
	
	BigDecimal weight1 = Env.ZERO;
	BigDecimal weight2 = Env.ZERO;
	BigDecimal weight3 = Env.ZERO;
	BigDecimal weight4 = Env.ZERO;
	
	
	Trx trx = null;
	private String info = "";
	private String m_trxName = null;
	
	//private Label dryingChargeLabel = new Label("Charge");
	private Listbox dryingChargeField = new Listbox();
	
	
	//private Label loadChargeLabel = new Label("Charge");
	private Listbox loadChargeField = new Listbox();
	
	int dryingCharge_ID = 0;
	int loadCharge_ID = 0;
	int C_Invoice_ID = 0;
	
	private Button forwardButton=new Button("Send To Billing");
	
	public WMPFDetails() 
	{

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			createSelectionPanel();
			createMainPanel();
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	
	}

	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		
		String name = e.getPropertyName();
		Object value1 = e.getOldValue();

		Object value = e.getNewValue();
		
		if(((String) name).equals("wght1TextBox"))
		{
			if(wght1TextBox.getValue() == null)
				return;
			
			if(((BigDecimal)wght1TextBox.getValue()).compareTo(Env.ZERO) == -1)
			{
				FDialog.error(m_WindowNo, form, "Error","1st Weight Must Be Positive.");
				wght1TextBox.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal totalwght_1 = Env.ZERO;
			BigDecimal totalwght = Env.ZERO;
			
			
			weight1 = (BigDecimal)wght1TextBox.getValue();
			
			if(((BigDecimal)wght1TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght2TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght1TextBox.getValue()).compareTo((BigDecimal)wght2TextBox.getValue()) > 0)
				{
					totalwght = ((BigDecimal)wght1TextBox.getValue()).subtract((BigDecimal)wght2TextBox.getValue());
				}
			}
			
			if(((BigDecimal)wght3TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght4TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght3TextBox.getValue()).compareTo((BigDecimal)wght4TextBox.getValue()) > 0)
				{

					totalwght_1 = ((BigDecimal)wght3TextBox.getValue()).subtract((BigDecimal)wght4TextBox.getValue());
				}
			}
			
			rcvKg.setValue(totalwght.add(totalwght_1));
			rcvedKG = totalwght.add(totalwght_1);
			if(((BigDecimal)rcvKg.getValue()).compareTo(Env.ZERO) == 1)
			{
				//getMoistureQty();
				getDustQty();
				getBrokenQty();
				getOtherQty();
				getFungusQty();
			}
			
			
		}
		else if(((String) name).equals("wght2TextBox"))
		{
			if(wght2TextBox.getValue() == null)
				return;
			
			if(((BigDecimal)wght2TextBox.getValue()).compareTo(Env.ZERO) == -1)
			{
				FDialog.error(m_WindowNo, form, "Error","2nd Weight Must Be Positive.");
				wght2TextBox.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal totalwght_1 = Env.ZERO;
			BigDecimal totalwght = Env.ZERO;
			
			
			weight2 = (BigDecimal)wght2TextBox.getValue();
			
			if(((BigDecimal)wght1TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght2TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght1TextBox.getValue()).compareTo((BigDecimal)wght2TextBox.getValue()) > 0)
				{
					totalwght = ((BigDecimal)wght1TextBox.getValue()).subtract((BigDecimal)wght2TextBox.getValue());
				}
			}
			
			if(((BigDecimal)wght3TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght4TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght3TextBox.getValue()).compareTo((BigDecimal)wght4TextBox.getValue()) > 0)
				{

					totalwght_1 = ((BigDecimal)wght3TextBox.getValue()).subtract((BigDecimal)wght4TextBox.getValue());
				}
			}
			
			rcvKg.setValue(totalwght.add(totalwght_1));
			rcvedKG = totalwght.add(totalwght_1);
			if(((BigDecimal)rcvKg.getValue()).compareTo(Env.ZERO) == 1)
			{
				//getMoistureQty();
				getDustQty();
				getBrokenQty();
				getOtherQty();
				getFungusQty();
			}
			
		}
		else if(((String) name).equals("wght3TextBox"))
		{
			
			if(wght3TextBox.getValue() == null)
				return;
			
			if(((BigDecimal)wght3TextBox.getValue()).compareTo(Env.ZERO) == -1)
			{
				FDialog.error(m_WindowNo, form, "Error","3rd Weight Must Be Positive.");
				wght3TextBox.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal totalwght_1 = Env.ZERO;
			BigDecimal totalwght = Env.ZERO;
			
			weight3 = (BigDecimal)wght3TextBox.getValue();
			
			if(((BigDecimal)wght1TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght2TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght1TextBox.getValue()).compareTo((BigDecimal)wght2TextBox.getValue()) > 0)
				{
					totalwght = ((BigDecimal)wght1TextBox.getValue()).subtract((BigDecimal)wght2TextBox.getValue());
				}
			}
			
			if(((BigDecimal)wght3TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght4TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght3TextBox.getValue()).compareTo((BigDecimal)wght4TextBox.getValue()) > 0)
				{

					totalwght_1 = ((BigDecimal)wght3TextBox.getValue()).subtract((BigDecimal)wght4TextBox.getValue());
				}
			}
			
			rcvKg.setValue(totalwght.add(totalwght_1));
			drying_qty.setValue(totalwght_1.subtract((BigDecimal)drier_rcvBagsWght.getValue()));
			rcvedKG = totalwght.add(totalwght_1);
			if(((BigDecimal)drying_qty.getValue()).compareTo(Env.ZERO) == 1)
			{
				getMoistureQty();
				
			}
			
			if(((BigDecimal)rcvKg.getValue()).compareTo(Env.ZERO) == 1)
			{
				//getMoistureQty();
				getDustQty();
				getBrokenQty();
				getOtherQty();
				getFungusQty();
			}
			
		}
		else if(((String) name).equals("wght4TextBox"))
		{
			if(wght4TextBox.getValue() == null)
				return;
			
			if(((BigDecimal)wght4TextBox.getValue()).compareTo(Env.ZERO) == -1)
			{
				FDialog.error(m_WindowNo, form, "Error","4th Weight Must Be Positive.");
				wght4TextBox.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal totalwght_1 = Env.ZERO;
			BigDecimal totalwght = Env.ZERO;
			
			weight4 = (BigDecimal)wght4TextBox.getValue();
			
			if(((BigDecimal)wght1TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght2TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght1TextBox.getValue()).compareTo((BigDecimal)wght2TextBox.getValue()) > 0)
				{
					totalwght = ((BigDecimal)wght1TextBox.getValue()).subtract((BigDecimal)wght2TextBox.getValue());
				}
			}
			
			if(((BigDecimal)wght3TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght4TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght3TextBox.getValue()).compareTo((BigDecimal)wght4TextBox.getValue()) > 0)
				{

					totalwght_1 = ((BigDecimal)wght3TextBox.getValue()).subtract((BigDecimal)wght4TextBox.getValue());
				}
			}
			
			rcvKg.setValue(totalwght.add(totalwght_1));
			drying_qty.setValue(totalwght_1.subtract((BigDecimal)drier_rcvBagsWght.getValue()));
			rcvedKG = totalwght.add(totalwght_1);
			if(((BigDecimal)drying_qty.getValue()).compareTo(Env.ZERO) == 1)
			{
				getMoistureQty();
				
			}
			
			if(((BigDecimal)rcvKg.getValue()).compareTo(Env.ZERO) == 1)
			{
				//getMoistureQty();
				getDustQty();
				getBrokenQty();
				getOtherQty();
				getFungusQty();
			}
			
		}
		else if (((String) name).equals("rcvBags"))
		{
			if(((BigDecimal)rcvBags.getValue()).compareTo(Env.ZERO)!= 1)
			{
				//FDialog.error(m_WindowNo, this, "Error","Number Of Bags Received Should Be Greater Than Zero.");
				rcvBags.setValue(Env.ZERO);
				
			}
			else
			{
				bagslbl.setValue("Less :  Bags' weight deduction Bag X# of Bags " + rcvBags.getValue());
				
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
				else if(bagsField_ID == 5)
				{
					bag = new BigDecimal(0);
				}
				
				BigDecimal weight = (((BigDecimal)rcvBags.getValue()).multiply(bag)).divide(new BigDecimal(1000.00));
				netWeight.setValue(weight);
				bagsWght = weight;
				
				BigDecimal drier_weight = (((BigDecimal)drier_rcvBags.getValue()).multiply(bag)).divide(new BigDecimal(1000.00));
				drier_rcvBagsWght.setValue(drier_weight);
				
				X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
				if(mpf.getChallan_Bags().compareTo(Env.ZERO) ==1)
				{
					
					if(mpf.getChallan_Bags().compareTo((BigDecimal)rcvBags.getValue()) ==1)
					{
						rejected_bags.setValue(mpf.getChallan_Bags().subtract((BigDecimal)rcvBags.getValue()));
					}
					
				}
				
			}
			
			
			totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
					.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
					.add((BigDecimal)other_qty.getValue());
			
			total_deductn.setValue(totalDeduction);
			
			rcvedKG = (BigDecimal)rcvKg.getValue();
			
			if(((BigDecimal)rcvKg.getValue()).compareTo(Env.ZERO) == 1)
			{
				//getMoistureQty();
				getDustQty();
				getBrokenQty();
				getOtherQty();
				getFungusQty();
			}
			
			
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(totalDeduction)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
			
			if(((BigDecimal)rcvKg.getValue()).compareTo(Env.ZERO) == 1)
			{
				//getMoistureQty();
				getDustQty();
				getBrokenQty();
				getOtherQty();
				getFungusQty();
			}
			
			if(((BigDecimal)drying_qty.getValue()).compareTo(Env.ZERO) == 1)
			{
				getMoistureQty();
			}
			
			
			
		}
		else if(((String) name).equals("drier_rcvBags"))
		{
			if(((BigDecimal)drier_rcvBags.getValue()).compareTo(Env.ZERO)!= 1)
			{
				//FDialog.error(m_WindowNo, this, "Error","Number Of Bags Received Should Be Greater Than Zero.");
				drier_rcvBags.setValue(Env.ZERO);
				
			}
			else
			{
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
				else if(bagsField_ID == 5)
				{
					bag = new BigDecimal(0);
				}
			
				BigDecimal weight = (((BigDecimal)drier_rcvBags.getValue()).multiply(bag)).divide(new BigDecimal(1000.00));
				drier_rcvBagsWght.setValue(weight);
			
			
				BigDecimal totalwght_1 = Env.ZERO;
			
				if(((BigDecimal)wght3TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght4TextBox.getValue()).compareTo(Env.ZERO) == 1 )
				{
				if(((BigDecimal)wght3TextBox.getValue()).compareTo((BigDecimal)wght4TextBox.getValue()) > 0)
				{

					totalwght_1 = ((BigDecimal)wght3TextBox.getValue()).subtract((BigDecimal)wght4TextBox.getValue());
				}
				}
			
				drying_qty.setValue(totalwght_1.subtract((BigDecimal)drier_rcvBagsWght.getValue()));
			
				if(((BigDecimal)drying_qty.getValue()).compareTo(Env.ZERO) == 1)
				{
					getMoistureQty();
				
				}
			}
		}
		else if(((String) name).equals("moisture"))
		{
			if(rcvedKG.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
				moisture.setValue(Env.ZERO);
				return;
			}
			
			if(bagsWght.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Number Of Bags Received");
				moisture.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal moisturePer = (BigDecimal)moisture.getValue();
			
			/*
			if(moisturePer.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, this, "Error","Excess Moisture Should Be Greater Than Zero");
				moisture.setValue(Env.ZERO);
				return;
			}
			*/
			
			if(moisturePer.compareTo(new BigDecimal(100.00)) == 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Excess Moisture Should Not Be Greater Than Hundred");
				moisture.setValue(Env.ZERO);
				return;
			}
			
			if(moisturePer.compareTo(Env.ZERO) == 1)
			{
				BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
				BigDecimal moistureQty = (maizeWght.multiply(moisturePer)).divide(new BigDecimal(100.00));
				moisture_qty.setValue(moistureQty);
			}
			else
			{
				moisture.setValue(Env.ZERO);
				moisture_qty.setValue(Env.ZERO);
			}
			
			
			totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
					.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
					.add((BigDecimal)other_qty.getValue());
			total_deductn.setValue(totalDeduction);
			
			rcvedKG = (BigDecimal)rcvKg.getValue();
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(totalDeduction)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
		}
		else if(((String) name).equals("rcvKg"))
		{
			rcvedKG = (BigDecimal)rcvKg.getValue();
			
			BigDecimal total_deductn = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
					.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
					.add((BigDecimal)other_qty.getValue());
			
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(total_deductn)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(total_deductn);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
			
		}
		else if(((String) name).equals("dust"))
		{
			if(rcvedKG.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
				dust.setValue(Env.ZERO);
				return;
			}
			
			if(bagsWght.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Number Of Bags Received.");
				dust.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal dustPer = (BigDecimal)dust.getValue();
			
			
			
			if(dustPer.compareTo(new BigDecimal(100.00)) == 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Excess Dust Should Not Be Greater Than Hundred");
				dust.setValue(Env.ZERO);
				return;
			}
			
			if(dustPer.compareTo(Env.ZERO) != 1)
			{
				//FDialog.error(m_WindowNo, this, "Error","Excess Dust Should Be Greater Than Zero");
				dust.setValue(Env.ZERO);
				dust_qty.setValue(Env.ZERO);
				//return;
			}
			else
			{
				BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
				BigDecimal dustQty = (maizeWght.multiply(dustPer)).divide(new BigDecimal(100.00));
				dust_qty.setValue(dustQty);	
				
			}
			
				
			
			totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
					.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
					.add((BigDecimal)other_qty.getValue());
			total_deductn.setValue(totalDeduction);
			rcvedKG = (BigDecimal)rcvKg.getValue();
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(totalDeduction)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
		}
		else if(((String) name).equals("broken"))
		{
			if(rcvedKG.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
				broken.setValue(Env.ZERO);
				return;
			}
			
			if(bagsWght.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Number Of Bags Received.");
				broken.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal brokenPer = (BigDecimal)broken.getValue();
			
			
			
			if(brokenPer.compareTo(new BigDecimal(100.00)) == 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Excess Broken Should Not Be Greater Than Hundred");
				broken.setValue(Env.ZERO);
				return;
			}
			
			if(brokenPer.compareTo(Env.ZERO) != 1)
			{
				//FDialog.error(m_WindowNo, this, "Error","Excess Broken Should Be Greater Than Zero");
				broken.setValue(Env.ZERO);
				broken_qty.setValue(Env.ZERO);
				//return;
			}
			else
			{
				BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
				BigDecimal brokenQty = (maizeWght.multiply(brokenPer)).divide(new BigDecimal(100.00));
				broken_qty.setValue(brokenQty);	
				
			}
			
			
				
			
			totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
					.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
					.add((BigDecimal)other_qty.getValue());
			total_deductn.setValue(totalDeduction);
			
			rcvedKG = (BigDecimal)rcvKg.getValue();
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(totalDeduction)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
		}
		else if(((String) name).equals("fungus"))
		{
			if(rcvedKG.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
				fungus.setValue(Env.ZERO);
				return;
			}
			
			if(bagsWght.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Number Of Bags Received Should Be Greater Than Zero.");
				fungus.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal fungusPer = (BigDecimal)fungus.getValue();
			
			
			
			if(fungusPer.compareTo(new BigDecimal(100.00)) == 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Excess Fungus Should Not Be Greater Than Hundred");
				fungus.setValue(Env.ZERO);
				return;
			}
			
			if(fungusPer.compareTo(Env.ZERO) != 1)
			{
				//FDialog.error(m_WindowNo, this, "Error","Excess Fungus Should Be Greater Than Zero");
				fungus.setValue(Env.ZERO);
				fungus_qty.setValue(Env.ZERO);
				//return;
			}
			else
			{
				BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
				BigDecimal fungusQty = (maizeWght.multiply(fungusPer)).divide(new BigDecimal(100.00));
				fungus_qty.setValue(fungusQty);	
				
			}
				
			
			totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
					.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
					.add((BigDecimal)other_qty.getValue());
			total_deductn.setValue(totalDeduction);
			
			rcvedKG = (BigDecimal)rcvKg.getValue();
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(totalDeduction)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
		}
		else if(((String) name).equals("other"))
		{
			if(rcvedKG.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
				other.setValue(Env.ZERO);
				return;
			}
			
			if(bagsWght.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Number Of Bags Received Should Be Greater Than Zero.");
				other.setValue(Env.ZERO);
				return;
			}
			
			BigDecimal otherPer = (BigDecimal)other.getValue();
			
			
			
			if(otherPer.compareTo(new BigDecimal(100.00)) == 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Other Percentage Should Not Be Greater Than Hundred");
				other.setValue(Env.ZERO);
				return;
			}
			
			if(otherPer.compareTo(Env.ZERO) != 1)
			{
				//FDialog.error(m_WindowNo, this, "Error","Other Percentage Should Be Greater Than Zero");
				other.setValue(Env.ZERO);
				other_qty.setValue(Env.ZERO);
				//return;
			}
			else
			{
				BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
				BigDecimal otherQty = (maizeWght.multiply(otherPer)).divide(new BigDecimal(100.00));
				other_qty.setValue(otherQty);		
			}
			
			
			
			totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
							.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
							.add((BigDecimal)other_qty.getValue());
			total_deductn.setValue(totalDeduction);
			
			rcvedKG = (BigDecimal)rcvKg.getValue();
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(totalDeduction)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
		}
		else if(((String) name).equals("total_deductn"))
		{
			if(rcvedKG.compareTo(Env.ZERO) != 1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
				return;
			}
			if(((BigDecimal)total_deductn.getValue()).compareTo(Env.ZERO) == 1)
			{
				if(rcvedKG.compareTo((BigDecimal)total_deductn.getValue()) == 1)
				{
					BigDecimal NetRcved = rcvedKG.subtract((BigDecimal)total_deductn.getValue());
					net_rcv.setValue(NetRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
			}
			
			
		}
		else if(((String) name).equals("net_rcv"))
		{
			
			
			if(((BigDecimal)net_rcv.getValue()).compareTo(Env.ZERO) == 1)
			{
				createMR.setVisible(true);
			}
			else
			{
				createMR.setVisible(false);
			}
			
			
			
		}
		
		
	}


	
	
	private void dynParameter() throws Exception 
	{
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
	}
	
	private void createSelectionPanel() 
	{
		Caption caption = new Caption("GATE ENTRY REGISTRATION");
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
		row1.appendCellChild(regNOlbl,1);
		row1.appendCellChild(regNoTextBox,1);
		regNoTextBox.setStyle("width:130px;height:16px;font-size: 15px;font-weight: bold;color:blue");
		regNoTextBox.addEventListener(Events.ON_CHANGE,this);
		
		row1.appendCellChild(orderlbl,1);
		row1.appendCellChild(orderValue,1);
		orderValue.setStyle("font-weight:bold;font-size: 13px");
		
		row1.appendCellChild(bplbl,1);
		row1.appendCellChild(bpValue,1);
		bpValue.setStyle("font-weight:bold;font-size: 13px");
		
		
		
		row1.appendCellChild(intimelbl,1);
		row1.appendCellChild(intimeValue,1);
		//orderValue.setStyle("font-weight:bold;font-size: 13px");
		
		row1 = rows.newRow();
		row1.appendCellChild(trucknolbl,1);
		row1.appendCellChild(trucknoValue,1);
		//bpValue.setStyle("font-weight:bold;font-size: 13px");
		
		row1.appendCellChild(challannolbl,1);
		row1.appendCellChild(challannoValue,1);
		
		
		
		row1.appendCellChild(gateregnolbl,1);
		row1.appendCellChild(gateregnoValue,1);

		row1.appendCellChild(cblbl,1);
		row1.appendCellChild(cb,1);
		cb.addActionListener(this);

		
		row1 = rows.newRow();

		row1.appendCellChild(wght1lbl,1);
		row1.appendCellChild(wght1TextBox.getComponent(),1);
		wght1TextBox.addValueChangeListener(this);
		wght1TextBox.setValue(Env.ZERO);
		wght1TextBox.setReadWrite(true);
		
		row1.appendCellChild(wght2lbl,1);
		row1.appendCellChild(wght2TextBox.getComponent(),1);
		wght2TextBox.addValueChangeListener(this);
		wght2TextBox.setValue(Env.ZERO);
		wght2TextBox.setReadWrite(true);
		
		
		row1.appendCellChild(wght3lbl,1);
		row1.appendCellChild(wght3TextBox.getComponent(),1);
		wght3TextBox.addValueChangeListener(this);
		wght3TextBox.setValue(Env.ZERO);
		wght3TextBox.setReadWrite(true);
		

		row1.appendCellChild(wght4lbl,1);
		row1.appendCellChild(wght4TextBox.getComponent(),1);
		wght4TextBox.addValueChangeListener(this);
		wght4TextBox.setValue(Env.ZERO);
		wght4TextBox.setReadWrite(true);
		
		
		row1 = rows.newRow();
		
		row1.appendCellChild(headbaglbl,1);
		row1.appendCellChild(bagsValue,1);
		
		row1.appendCellChild(weightlbl,1);
		row1.appendCellChild(weightValue,1);
		
		row1.appendCellChild(locLabel,1);
		row1.appendCellChild(locField,1);
		locField.setRows(1);
		locField.setMold("select");
		locField.setStyle("width:130px");
		locField.setDisabled(true);
		locField.addActionListener(this);
				

		grpSelectionPanel.appendChild(caption);
		confirmPanel.setEnabled("Ok", false);
		
		//caption = new Caption("Quality Control Certificate");
		
		
	}
	
	private void createMainPanel() 
	{
		grpSelectionPanel.setStyle("height:26%;width:100%; position:absolute; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);
		
		grpSelectProd.setStyle("height:25.3%; width:100%; position:absolute;top:26.5%;background:#F0FFF0 ;overflow:auto");
		form.appendChild(grpSelectProd);
		grpSelectProd.setVisible(false);
		
		grptotalPanel.setStyle("height:47.9%; width:100%;  position:absolute; top:52%; background:#FAF0E6; overflow:auto");
		form.appendChild(grptotalPanel);
		grptotalPanel.setVisible(false);

		/*
		grpinvoicelPanel.setStyle("height:17%; width:98%;  position:absolute; top:81%; background:#FAF0E6; overflow:auto");
		this.appendChild(grpinvoicelPanel);
		grpinvoicelPanel.setVisible(false);
		
		forwardButton.setStyle("height:5.5%; width:6%;position:absolute; left:70%;top:96%; overflow:auto;font-weight:bold;color:blue");
		this.appendChild(forwardButton);
		forwardButton.addActionListener(this);
		forwardButton.setEnabled(false);
		
		confirmPanel.setStyle("height:12px; width:12.5%;top:96%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		*/
	}
	
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if(source == bagsField)
		{

			bagsField_ID=0;								
			ListItem listitemproduct = bagsField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				bagsField_ID=Integer.valueOf( productFieldvalue+"").intValue();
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
			else if(bagsField_ID == 5)
			{
				bag = new BigDecimal(0);
			}
			
			BigDecimal weight = (((BigDecimal)rcvBags.getValue()).multiply(bag)).divide(new BigDecimal(1000.00));
			netWeight.setValue(weight);
			bagsWght = weight;
			
			
			BigDecimal drier_weight = (((BigDecimal)drier_rcvBags.getValue()).multiply(bag)).divide(new BigDecimal(1000.00));
			drier_rcvBagsWght.setValue(drier_weight);
			
			
			totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
					.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
					.add((BigDecimal)other_qty.getValue());
			
			total_deductn.setValue(totalDeduction);
			
			rcvedKG = (BigDecimal)rcvKg.getValue();
			if(rcvedKG.compareTo(Env.ZERO)==1)
			{
				if(rcvedKG.compareTo(totalDeduction)==1)
				{
					BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
					net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
					if(bagsWght.compareTo(Env.ZERO)==1)
					{
						createMR.setVisible(true);
					}
				}
				
				
			}
			
			BigDecimal totalwght_1 = Env.ZERO;
			
			if(((BigDecimal)wght3TextBox.getValue()).compareTo(Env.ZERO) == 1 && ((BigDecimal)wght4TextBox.getValue()).compareTo(Env.ZERO) == 1 )
			{
				if(((BigDecimal)wght3TextBox.getValue()).compareTo((BigDecimal)wght4TextBox.getValue()) > 0)
				{

					totalwght_1 = ((BigDecimal)wght3TextBox.getValue()).subtract((BigDecimal)wght4TextBox.getValue());
				}
			}
			
			drying_qty.setValue(totalwght_1.subtract((BigDecimal)drier_rcvBagsWght.getValue()));
			
			if(((BigDecimal)drying_qty.getValue()).compareTo(Env.ZERO) == 1)
			{
				getMoistureQty();
				
			}
			
			if(((BigDecimal)rcvKg.getValue()).compareTo(Env.ZERO) == 1)
			{
				//getMoistureQty();
				getDustQty();
				getBrokenQty();
				getOtherQty();
				getFungusQty();
			}
		}
		else if(source == locField)
		{

			ListItem listItembankAcc = locField.getSelectedItem();
			Object bankAccFieldvalue =null;
			KeyNamePair bankAccFieldvalueKeyNamePair = null;
			M_Locator_ID=0;

			if (listItembankAcc != null)
			{
				bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
				bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
			}
		
			
		}
		else if(source == dryingChargeField)
		{
			dryingCharge_ID=0;								
			ListItem listitemproduct = dryingChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				dryingCharge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			
		}
		else if(source ==  loadChargeField)
		{
			loadCharge_ID=0;								
			ListItem listitemproduct = loadChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				loadCharge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
		}
		else if(source == regNoTextBox) /* MPF No*/
		{
			String MpfValue=regNoTextBox.getValue();
			T_MPF_Registration_ID = getMpfID(MpfValue);
			if (T_MPF_Registration_ID > 0)
			{
				
					moisture.setValue(Env.ZERO);
					dust.setValue(Env.ZERO);
					fungus.setValue(Env.ZERO);
					broken.setValue(Env.ZERO);
					other.setValue(Env.ZERO);
					moisture_qty.setValue(Env.ZERO);
					dust_qty.setValue(Env.ZERO);
					fungus_qty.setValue(Env.ZERO);
					broken_qty.setValue(Env.ZERO);
					other_qty.setValue(Env.ZERO);
					rcvBags.setValue(Env.ZERO);
					rcvKg.setValue(Env.ZERO);
					netWeight.setValue(Env.ZERO);
					drier_rcvBags.setValue(Env.ZERO);
					drier_rcvBagsWght.setValue(Env.ZERO);
					drying_qty.setValue(Env.ZERO);
					net_rcv.setValue(Env.ZERO);
					regNoTextBox.setReadonly(true);
				
				X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
				if (mpf.getC_Order_ID() >0)
				{
					X_C_Order ordr =new X_C_Order(Env.getCtx(),mpf.getC_Order_ID(),null);
					orderValue.setValue(ordr.getDocumentNo());	
					
					C_Order_ID = mpf.getC_Order_ID();
					
					X_C_BPartner bp = new X_C_BPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
					bpValue.setValue(bp.getValue() + "-" +bp.getName());
					
					KeyNamePair[] toTrxOrgFieldKeyNamePair = getLocator(ordr.getM_Warehouse_ID());
					locField.removeAllItems();
					for (int i = 0; i < toTrxOrgFieldKeyNamePair.length; i++)
					{
						locField.appendItem(toTrxOrgFieldKeyNamePair[i].getName(), toTrxOrgFieldKeyNamePair[i]);
						
						if(mpf.getM_Locator_ID() != 0)
						{
							if(mpf.getM_Locator_ID() == toTrxOrgFieldKeyNamePair[i].getKey())
							{
								locField.setSelectedIndex(i);
							}
						}
					}
					locField.setDisabled(false);
					
					
					
				}
				
				int M_InOut_ID = 0;
				if((Integer)mpf.getM_InOut_ID() != 0)
				{
					M_InOut_ID = (Integer)mpf.getM_InOut_ID();
					MInOut mInout=new MInOut(Env.getCtx(), M_InOut_ID, null);
					locField.setDisabled(false);
					erpMR.setValue(mInout.getDocumentNo());
					//int C_Order_ID = mInout.getC_Order_ID();
					
					String docNo = getInvoiceDocNo(M_InOut_ID,null);
					mrInv.setValue(docNo);
				}
				
				if(mpf.getInTime() != null)
					intimeValue.setValue(mpf.getInTime().toString());
				if(mpf.getTruck_No() != null)
					trucknoValue.setValue(mpf.getTruck_No());
				if(mpf.getChallan_No() != null)
					challannoValue.setValue(mpf.getChallan_No());
				if(mpf.getRegistration_NO() != null)
					gateregnoValue.setValue(mpf.getRegistration_NO());
				
				if(mpf.IsComplete() != true && mrInv.getValue() != null)
				{
					
					forwardButton.setEnabled(true);
					
					
				}
				
				if(mpf.IsComplete() == true )
				{
					confirmPanel.setEnabled("Ok", false);
				}
				
				if(mpf.getloadcostmemo() !=null || mpf.getdrycostmemo() !=null)
				{
					confirmPanel.setEnabled("Ok", false);
					dryingChargeField.setEnabled(false);
					loadChargeField.setEnabled(false);
					loadCost.setReadWrite(true);
				}
				
				
				if(mpf.getWeight() != null)
					weightValue.setValue(mpf.getWeight().toString());
				
				if(mpf.getbags_weight() != null)
					netWeight.setValue((BigDecimal)mpf.getbags_weight());
				
				
				
				if(((BigDecimal)mpf.getTotal_Deduction()).compareTo(Env.ZERO) == 1)
					total_deductn.setValue((BigDecimal)mpf.getTotal_Deduction());
				
				if(((BigDecimal)mpf.getChallan_Bags()).compareTo(Env.ZERO) == 1)
					bagsValue.setValue(mpf.getChallan_Bags().toString());

				
				
				if(((BigDecimal)mpf.getWeight1()).compareTo(Env.ZERO) == 1)
					wght1TextBox.setValue((BigDecimal)mpf.getWeight1());
				
				if(((BigDecimal)mpf.getWeight2()).compareTo(Env.ZERO) == 1)
					wght2TextBox.setValue((BigDecimal)mpf.getWeight2());
				
				if(((BigDecimal)mpf.getWeight3()).compareTo(Env.ZERO) == 1)
					wght3TextBox.setValue((BigDecimal)mpf.getWeight3());
				
				if(((BigDecimal)mpf.getWeight4()).compareTo(Env.ZERO) == 1)
					wght4TextBox.setValue((BigDecimal)mpf.getWeight4());
				
				if(((BigDecimal)mpf.getNet_Rcved()).compareTo(Env.ZERO) == 1)
					net_rcv.setValue((BigDecimal)mpf.getNet_Rcved().setScale(2,BigDecimal.ROUND_HALF_UP));
				
				if(((BigDecimal)mpf.getnet_weight()).compareTo(Env.ZERO) == 1)
					rcvKg.setValue((BigDecimal)mpf.getnet_weight());
				
				
				if(((BigDecimal)mpf.getdrying_qty()).compareTo(Env.ZERO) == 1)
					drying_qty.setValue((BigDecimal)mpf.getdrying_qty());
				
				if(((BigDecimal)mpf.getreceived_bags()).compareTo(Env.ZERO) == 1)
					rcvBags.setValue((BigDecimal)mpf.getreceived_bags());
				
				if(((BigDecimal)mpf.getdrier_received_bags()).compareTo(Env.ZERO) == 1)
					drier_rcvBags.setValue((BigDecimal)mpf.getdrier_received_bags());
				
				if(((BigDecimal)mpf.getdrier_bags_weight()).compareTo(Env.ZERO) == 1)
					drier_rcvBagsWght.setValue((BigDecimal)mpf.getdrier_bags_weight());
				
				
				if(((BigDecimal)mpf.getbroken_qty()).compareTo(Env.ZERO) == 1)
					broken_qty.setValue((BigDecimal)mpf.getbroken_qty());
				
				if(((BigDecimal)mpf.getmoisture_qty()).compareTo(Env.ZERO) == 1)
					moisture_qty.setValue((BigDecimal)mpf.getmoisture_qty());
				
				if(((BigDecimal)mpf.getdust_qty()).compareTo(Env.ZERO) == 1)
					dust_qty.setValue((BigDecimal)mpf.getdust_qty());
				
				if(((BigDecimal)mpf.getfungus_qty()).compareTo(Env.ZERO) == 1)
					fungus_qty.setValue((BigDecimal)mpf.getfungus_qty());
				
				if(((BigDecimal)mpf.getother_qty()).compareTo(Env.ZERO) == 1)
					other_qty.setValue((BigDecimal)mpf.getother_qty());
				
				if(((BigDecimal)mpf.getloading_cost()).compareTo(Env.ZERO) == 1)
				{
					loadCost.setValue((BigDecimal)mpf.getloading_cost());
					loadCost.setReadWrite(false);
				}
				if(mpf.getloadcostmemo() !=null)
					dryingInv.setValue(mpf.getloadcostmemo().toString());
					
				if(mpf.getdrycostmemo() !=null)
					loadInv.setValue(mpf.getdrycostmemo().toString());
				
				if(mpf.getrejected_bags().compareTo(Env.ZERO) == 1)
					rejected_bags.setValue(mpf.getrejected_bags());
				
				cb.setSelected(mpf.IsDrier());
				
				
				
				
				if(M_InOut_ID >0)
				{
					wght1TextBox.setReadWrite(false);
					wght2TextBox.setReadWrite(false);
					wght3TextBox.setReadWrite(false);
					wght4TextBox.setReadWrite(false);
					bagsField.setEnabled(false);
					rcvBags.setReadWrite(false);
					
				}
				
				addProductLines(T_MPF_Registration_ID);
			}
			else
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Valid MPF No");
				regNoTextBox.setValue("");
				return;
				
			}
			
		}
		else if (source instanceof Checkbox )
		{
			Boolean state = cb.isChecked();
			if(state == true)
			{
				wght1lbl.setVisible(false);
				wght1TextBox.setVisible(false);
				
				wght2lbl.setVisible(false);
				wght2TextBox.setVisible(false);
				
				wght3lbl.setValue(" 1st Weight");
				wght4lbl.setValue(" 2nd Weight");
			}
			else
			{
				wght3lbl.setValue(" 3rd Weight");
				wght4lbl.setValue(" 4th Weight");
				
				wght1lbl.setVisible(true);
				wght1TextBox.setVisible(true);
				
				wght2lbl.setVisible(true);
				wght2TextBox.setVisible(true);
				
			}
		}
		else if(source == forwardButton)
		{
			sendToBilling();
			
			if(T_MPF_Registration_ID > 0)
			{
				X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
				if(mpf.IsComplete())
				{
					forwardButton.setEnabled(false);
					dryingChargeField.setEnabled(false);
					loadChargeField.setEnabled(false);
					confirmPanel.setEnabled("Ok", false);
				}
				
			}
			
			
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) 
		{
			//isComplete=false;
			move_isCheck();
		}
		else if(source instanceof Button)
		{
			Timestamp datedeposit = (Timestamp)trxDateField.getValue();
			if(datedeposit == null)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Received Date");
				return;
			}
			
			if(C_Order_ID > 0)
			{
				String givenProductList_msg="<br><b><font size=2>Confirm Material Receipt.</font></b><br><table border='1'>" +
						"<tr BGCOLOR='#E5E4E2'><td><font size=2>A. Net Weight As Per Truck Scale Slip (Weight Of Maize+Bags):"+rcvKg.getValue()+" kg</font></td></tr>" +
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2>"+bagslbl.getValue()+":"+netWeight.getValue() +" kg</font></td></tr>"+
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2> Less :  Excess Moisture "+moisture_qty.getValue() +" kg</font></td></tr>"+
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2> Less :  Excess Dust "+dust_qty.getValue() +" kg</font></td></tr>"+
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2> Less :  Excess Broken "+broken_qty.getValue() +" kg</font></td></tr>"+
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2> Less :  Excess Fungus "+fungus_qty.getValue() +" kg</font></td></tr>"+
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2> Less :  Foreign Particular "+other_qty.getValue() +" kg</font></td></tr>"+
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2> B. Total Deduction In Kg "+total_deductn.getValue() +" kg</font></td></tr>"+
						"<tr tr BGCOLOR='#E5E4E2'><td><font size=2> Net Received In Kg (A-B) "+net_rcv.getValue() +" kg</font></td></tr>";
				//bagslbl.setValue("Less :  Bags' weight deduction Bag X# of Bags " + rcvBags.getValue());
				givenProductList_msg=givenProductList_msg+"</table>";
				FDialog.ask(m_WindowNo, form,givenProductList_msg," Do you want to create MR?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
						if(result)
						{
						try {
							createMR();
						} catch (Exception e) {
							// TODO Auto-generated catch block
							e.printStackTrace();
						}
						if(erpMR.getValue() != null && !erpMR.getValue().equals(""))
						{
							
							rcvBags.setReadWrite(false);
							rcvKg.setReadWrite(false);
							netWeight.setReadWrite(false);
							moisture.setReadWrite(false);
							dust.setReadWrite(false);
							broken.setReadWrite(false);
							fungus.setReadWrite(false);
							other.setReadWrite(false);
							moisture_qty.setReadWrite(false);
							dust_qty.setReadWrite(false);
							broken_qty.setReadWrite(false);
							fungus_qty.setReadWrite(false);
							other_qty.setReadWrite(false);
							total_deductn.setReadWrite(false);
							net_rcv.setReadWrite(false);
							trxDateField.setReadWrite(false);
							createMR.setVisible(false);
							erpMR.setReadonly(true);
							locField.setEnabled(false);
							wght1TextBox.setReadWrite(false);
							wght2TextBox.setReadWrite(false);
							wght3TextBox.setReadWrite(false);
							wght4TextBox.setReadWrite(false);
							bagsField.setEnabled(false);	
							rcvBags.setReadWrite(false);
							//addInvDetail();
							forwardButton.setEnabled(true);
						}
					}
					}
					
						
					//}
				});
				
			}
		}

		else if(source == erpMR)
		{
			if(erpMR.getValue() != null && !erpMR.getValue().equals(""))
			{
				//addInvDetail();
				rcvBags.setReadWrite(false);
				rcvKg.setReadWrite(false);
				netWeight.setReadWrite(false);
				moisture.setReadWrite(false);
				dust.setReadWrite(false);
				broken.setReadWrite(false);
				fungus.setReadWrite(false);
				other.setReadWrite(false);
				moisture_qty.setReadWrite(false);
				dust_qty.setReadWrite(false);
				broken_qty.setReadWrite(false);
				fungus_qty.setReadWrite(false);
				other_qty.setReadWrite(false);
				total_deductn.setReadWrite(false);
				net_rcv.setReadWrite(false);
				trxDateField.setReadWrite(false);
				createMR.setVisible(false);
				erpMR.setReadonly(true);
				mrInv.setReadonly(true);
				locField.setEnabled(false);
				wght1TextBox.setReadWrite(false);
				wght2TextBox.setReadWrite(false);
				wght3TextBox.setReadWrite(false);
				wght4TextBox.setReadWrite(false);
				bagsField.setEnabled(false);
				rcvBags.setReadWrite(false);
				forwardButton.setEnabled(true);
			}
		}

	}
	
	private void move_isCheck() 
	{
		try
		{
			BigDecimal dryingCost = (((BigDecimal)drying_qty.getValue()).multiply(new BigDecimal(0.20))).setScale(2,BigDecimal.ROUND_HALF_UP);
			if (dryingCost.compareTo(Env.ZERO) <= 0)
			{
			
				if(dryingCharge_ID ==0)
				{
					FDialog.error(m_WindowNo, form, "Error","Please Select Charge For Drying Cost.");
					return;
				
				}
			
			}
			
			
		
			if(((BigDecimal)loadCost.getValue()).compareTo(Env.ZERO) ==1)
			{
				if(loadCharge_ID == 0)
				{
					FDialog.error(m_WindowNo, form, "Error","Please Select Charge For Load/Unload Cost.");
					return;
				}
			}
			
		if(T_MPF_Registration_ID > 0)
		{
			X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
			
			if(mpf.getloadcostmemo() !=null || mpf.getdrycostmemo() !=null)
			{
				confirmPanel.setEnabled("Ok", false);
			}
				
		}
			
			
		
		try {
			FDialog.ask(m_WindowNo, form,"Do You Want Create And Allocate Credit Memo With Respective Invoice?", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							//cmd_save();
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		}
		catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
		}
		
	}
	
	
	private KeyNamePair[] getLocator(int M_Warehoue_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select M_Locator_ID,value from M_Locator "
				   + " Where ad_client_id="+AD_Client_ID+" "
				   + " and M_Warehouse_ID="+M_Warehoue_ID+" "
				   + " and value not like '%Transit%' "
				   + " order by value ";


		return DB.getKeyNamePairs(sql,true);
	}
	
	boolean isSave = true;
	private void cmd_save() throws Exception 
	{
		info = "";
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WMPFCrMemo"), true);
			System.out.println("WMPFDetails.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			if (trx.isActive()) 
			{
				boolean isCheck = true;
				BigDecimal dryingCost = (((BigDecimal)drying_qty.getValue()).multiply(new BigDecimal(0.20))).setScale(2,BigDecimal.ROUND_HALF_UP);
				if (dryingCost.compareTo(Env.ZERO) == 1 && dryingCharge_ID > 0)
				{
					
					isCheck = CreateInvoice(dryingCharge_ID, dryingCost,"Drying Cost");
					
				}
				
				
				BigDecimal loadingCost = (BigDecimal)loadCost.getValue();
				if (loadingCost.compareTo(Env.ZERO) == 1 && loadCharge_ID > 0 && isCheck == true)
				{
					
					CreateInvoice(loadCharge_ID, loadingCost,"Loading Cost");
					
				}
				
				if(isCheck == true)
				{
					loadChargeField.setEnabled(false);
					dryingChargeField.setEnabled(false);
					loadCost.setReadWrite(false);
					
					
					
				}
				
				if (isCheck ==true) 
				{
					trx.commit();
				}
				else
				{
					isCheck = false;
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
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null)
				trx.close();		
		}	
		
	}
	
	private boolean sendToBilling()
	{
		info = "";
		Boolean IsCommit=true;
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WMPFSendToBill"), true);
			System.out.println("WMPFDetails.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			if (trx.isActive()) 
			{
				MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
				
				
				int Submitted_By_ID=Env.getAD_User_ID(Env.getCtx());
				Long beginTine = (new java.util.Date()).getTime();
				
				X_T_Bill_Checking billCheck=new X_T_Bill_Checking(Env.getCtx(),0,trx.getTrxName());
				Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
				
				MBPartner billbp=new MBPartner(Env.getCtx(),ordr.getC_BPartner_ID(),null);
				Timestamp expectDate=null;
				//if(billbp.isEmployee() == true)
				//{
					
					if(billbp.getC_PaymentTerm_ID() > 0)
					{
						MPaymentTerm pterm=new MPaymentTerm(Env.getCtx(),billbp.getC_PaymentTerm_ID(),null);
						expectDate=new Timestamp(DateTrx.getTime()+(pterm.getNetDays() * 24 * 60 * 60 * 1000));

					}
					else
					{
						expectDate=new Timestamp(DateTrx.getTime()+(10 * 24 * 60 * 60 * 1000));
					}
				//}
				
				
				billCheck.setC_Order_ID(C_Order_ID);
				billCheck.setB_Submit_date(DateTrx);
				billCheck.setE_Payment_date(expectDate);
				billCheck.setAD_Org_ID(ordr.getAD_Org_ID());
				billCheck.setBill_Number(beginTine.toString());	
				//billCheck.setM_Receipt(m_receipt);
				billCheck.setVat_Deduction("NA");
				billCheck.setsupplier_challan("NA");
				billCheck.setSubmitted_By_ID(Submitted_By_ID);
				billCheck.setAmount(totalInvoice);
				billCheck.setConfirm(true);
				billCheck.setC_BPartner_ID(ordr.getC_BPartner_ID());
                billCheck.setbillType("MPF Payment"); 
				if(billCheck.save()){
					info=info+" Bill No : "+beginTine.toString()+" is saved.";

						String challanNo=(String)challannoValue.getValue();
						int mr_ID=getMR(challanNo);
						int inv_id=C_Invoice_ID;
						
						X_T_Bill_MR billMR=new X_T_Bill_MR(Env.getCtx(),0,trx.getTrxName());
						billMR.setT_Bill_Checking_ID(billCheck.getT_Bill_Checking_ID());
						billMR.setDocumentNo(challanNo);
						billMR.setM_InOut_ID(mr_ID);
						billMR.setC_Invoice_ID(inv_id);
						
						if(!billMR.save()){
							info=info+" <br><font color=red>@ERROR@ Challan No : "+challanNo+" is not saved.</font>";
							IsCommit=false;
						}
						
					

				}
				else{
					info=info+"<br><font color=red> @ERROR@ Bill No : "+beginTine.toString()+" can not be saved.</font>";
					IsCommit=false;
				}
			}
			
			X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,trx.getTrxName());
			mpf.setIsComplete(true);
			IsCommit = mpf.save();
			
			if (IsCommit==true) 
			{
				trx.commit();
				FDialog.info(m_WindowNo, form, info);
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
				//info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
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
			//FDialog.info(m_WindowNo, this, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null)
				trx.close();		
		}
		
		return IsCommit;
	}
	
	
	private int getMR(String challan){
		int mr_ID=0;
		String sql = " SELECT r.M_InOut_ID " +
				 " FROM M_InOut r " +
				 " WHERE r.docstatus in ('CO','CL') " +
				 " and r.C_Order_ID = '"+C_Order_ID+"'" +
				 " and r.trackingno= '"+challan+"'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				mr_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return mr_ID;
	}
	
	private int getExcessQtyChargeID(String name)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int chargeID = 0;
		String sql = " Select C_Charge_ID,name from C_Charge where name like '"+name+"' "
				+ " and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					chargeID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return chargeID;
	
	}
	
	private boolean CreateInvoice(int chargeID,BigDecimal payAmt,String Type)
	{
		Boolean IsCommit=true;
		int C_DocType_ID = getInv_DocType();
		Timestamp DateTrx=(Timestamp)Env.getContextAsDate(Env.getCtx(), "#Date");
		
		MOrder ordr=new MOrder (Env.getCtx(),C_Order_ID,get_TrxName() );
		
		MInvoice invoice = new MInvoice (Env.getCtx(), 0,get_TrxName() );
		invoice.setDocStatus(invoice.DOCSTATUS_Drafted);
		invoice.setDocAction(invoice.DOCACTION_Complete);
		invoice.setDateInvoiced(DateTrx);
		invoice.setDateAcct(DateTrx);
		invoice.setC_DocType_ID(C_DocType_ID);
		invoice.setC_DocTypeTarget_ID(C_DocType_ID);
		invoice.setIsSOTrx(false);
		invoice.setC_BPartner_ID(ordr.getC_BPartner_ID());
		invoice.setM_PriceList_ID(ordr.getM_PriceList_ID());
		invoice.setPOReference(""+ordr.getDocumentNo());
		invoice.setDescription(" MPF Deduction : "+regNoTextBox.getValue());
		invoice.setAD_Org_ID(ordr.getAD_Org_ID());
		
		if (!invoice.save())
		{
			info=info+" Can not save MPF Deduction Invoice.";
			IsCommit=false;
			isSave=false;
		}
		else
		{
			//info=info+" Invoice : "+ invoice.getDocumentNo();
			
			MInvoiceLineExt invoiceline = new MInvoiceLineExt (invoice);
			
			invoiceline.setC_Charge_ID(chargeID);        					
			invoiceline.setQtyInvoiced(Env.ONE);
			invoiceline.setQtyEntered(Env.ONE);
			invoiceline.setPriceActual(payAmt);
			invoiceline.setPriceEntered(payAmt);
			invoiceline.setPriceLimit(payAmt);
			invoiceline.setDescription("MPF Bill Checking : ");
			invoiceline.setTDSexempted(true); //=====Added on 2022-07-02
			invoiceline.setVDSexempted(true); //=====Added on 2022-07-02

			if (!invoiceline.save()){
				info=info+" Can not save Invoice Line for Product.";
				IsCommit=false;
				isSave=false;
			}		
			

		}
		if(IsCommit == true)
		{
			
			boolean isProcessed=false;

			invoice.setDocAction(invoice.DOCACTION_Complete);
			isProcessed=invoice.processIt(invoice.DOCACTION_Complete);
			
			if(!isProcessed){
				IsCommit=false;
				isSave=false;
			}
			else
			{

				invoice.setDocStatus(invoice.DOCSTATUS_Completed);
				if(!invoice.save()) IsCommit=false;

				if(IsCommit !=false)
				{
						BigDecimal creditMemoAmt=payAmt;


						MInvoice billInv=new MInvoice(Env.getCtx(),C_Invoice_ID,get_TrxName());
						BigDecimal unallocatedAmt=billInv.getGrandTotal().subtract(getUnAllocatedAmount(C_Invoice_ID));
						BigDecimal writeOffAmt=Env.ZERO;

						BigDecimal alloc_amt=Env.ZERO;
					
						
						alloc_amt=creditMemoAmt;
						
					
						BigDecimal overUnderAmt=unallocatedAmt.subtract(alloc_amt);
						BigDecimal overUnderAmt1=payAmt.subtract(alloc_amt);
						
						MAllocationHdr alloc = new MAllocationHdr (Env.getCtx(),0,get_TrxName());
						alloc.setAD_Org_ID(billInv.getAD_Org_ID());
						alloc.setC_Currency_ID(322); //BDT
						alloc.setDateAcct(DateTrx);
						alloc.setDateTrx(DateTrx);
						boolean isAllocSave=alloc.save();
						if(!isAllocSave){
							info=info+"\n<font color=red size=3>Error :Allocation header not saved.</font>";
							IsCommit=false;
						}

						if(alloc!= null && alloc.getC_AllocationHdr_ID() >0 && IsCommit !=false){
							MAllocationLine aLine = new MAllocationLine (Env.getCtx(),0,get_TrxName());
							aLine.setAD_Org_ID(billInv.getAD_Org_ID());
							aLine.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
							aLine.setC_BPartner_ID(billInv.getC_BPartner_ID());
							aLine.setC_Invoice_ID(billInv.getC_Invoice_ID());
							aLine.setDateTrx(DateTrx);							
							aLine.setAmount(alloc_amt.negate());
							aLine.setWriteOffAmt(writeOffAmt.negate());
							aLine.setOverUnderAmt(overUnderAmt.negate());
						
							
							if(!aLine.save()){
								info=info+"\n<font color=red size=3>Error :Allocation Line not saved for invoice : "+billInv.getDocumentNo()+"</font>";
								IsCommit=false;
							}
						
							MAllocationLine aLine1 = new MAllocationLine (Env.getCtx(),0,get_TrxName());
							aLine1.setAD_Org_ID(invoice.getAD_Org_ID());
							aLine1.setC_AllocationHdr_ID(alloc.getC_AllocationHdr_ID());		
							aLine1.setC_BPartner_ID(invoice.getC_BPartner_ID());
							aLine1.setC_Invoice_ID(invoice.getC_Invoice_ID());
							aLine1.setDateTrx(DateTrx);							
							aLine1.setAmount(alloc_amt);
							aLine1.setWriteOffAmt(writeOffAmt);
							aLine1.setOverUnderAmt(overUnderAmt1);
						
							
							if(!aLine1.save()){
								info=info+"\n<font color=red size=3>Error :Allocation Line not saved for Deduction : "+invoice.getDocumentNo()+"</font>";
								IsCommit=false;
								isSave = false;
							}
						}
						if(alloc!= null && alloc.getC_AllocationHdr_ID() >0){
							String docstatus=alloc.completeIt();
							if(docstatus.equals(alloc.DOCSTATUS_Completed)){
								alloc.setDocStatus(docstatus);
								if(!alloc.save()){
									info=info+"Allocation header not saved";
									IsCommit=false;
									isSave = false;
								}
								
							}
							else{
								info=info+"\n<font color=red size=3>Error :Allocation not completed.</font>";
								IsCommit=false;
								isSave = false;
							}
						}
					//}
				}						
			
			}
		}
		
		return IsCommit;
	}
	
	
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
				
		pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
		try {
			rs = pstmt.executeQuery();
			while(rs.next()){
				if(rs.getBigDecimal(1) != null)
					alloacted=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return alloacted;
	}
	
	
	private int getInv_DocType(){
		int C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		try{
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='ARC' and isActive='Y' and AD_Client_ID="+AD_Client_ID;
			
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
	
	private BigDecimal getDeliveredQty()
	{

		BigDecimal deliveredQty=Env.ZERO;
		String sql = "select COALESCE(sum(movementqty),0) " +
				" from m_inoutline line " +
				" join m_inout mout on (mout.m_inout_id = line.m_inout_id)" +
				" where mout.c_order_id = " + C_Order_ID + 
				" and docstatus = 'CO'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				deliveredQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return deliveredQty;	
	}
	
	
	private BigDecimal getOrderedQty()
	{

		BigDecimal deliveredQty=Env.ZERO;
		String sql = "select COALESCE(sum(qtyordered),0) " +
				" from  "+
				" c_order ordr "+
				" join c_orderline line on (ordr.c_order_id = line.c_order_id)" +
				" where ordr.c_order_id = " + C_Order_ID + 
				" and m_product_id = 1003006 and ordr.docstatus = 'CO'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				deliveredQty=rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return deliveredQty;	
	}
	
	
	
	
	
	
	private void createMR() throws Exception 
	{
		if(M_Locator_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Locator");
			return;
		}
		
		Boolean IsCommit=true;
		try {
	      	trx = null;
			trx = Trx.get(Trx.createTrxName("MPFForm"), true);	 		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else 
	      	{ // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
	      	
	      	if (trx.isActive()) 
			{
	      		
	      		
	      		
	      		MOrder mOrder =new MOrder(Env.getCtx(),C_Order_ID, get_TrxName());
	      		Timestamp DateTrx = (Timestamp)trxDateField.getValue();
	      		
	      		 //checking for excess receiving qty,start
                //netRcved.setScale(0,RoundingMode.FLOOR)
                BigDecimal orderedQty = getOrderedQty();
                BigDecimal deliveredQty = Env.ZERO;
                deliveredQty = getDeliveredQty();
                BigDecimal excessQty = Env.ZERO;
                boolean isQtyExcess = false;
                int deductionChargeID = 0;
                BigDecimal qtyExcess = Env.ZERO;
                
                
                BigDecimal rcvingQty = (BigDecimal)net_rcv.getValue();
                //if (rcvingQty.compareTo(orderedQty)==1)
                //{
                	excessQty = orderedQty.multiply(new BigDecimal(.05));
                //}
                
               
                if(rcvingQty.compareTo((orderedQty.add(excessQty)).subtract(deliveredQty)) == 1)
                {
                	
                	
                	FDialog.error(m_WindowNo, form, "Error","You are receiving the excess qty than ordered."
                			+ "\n" +" You are only allowed to receive qty upto : " +orderedQty.add(excessQty).setScale(2,BigDecimal.ROUND_HALF_UP)
                			+ "\n" +" Already received qty: "+ deliveredQty
                			);
                	if (trx != null){
    					trx.close();
    					set_TrxName(null);
    				}
        			return;

               
                }
                else
                {
                	//BigDecimal allowedQty = (orderedQty.add(excessQty)).subtract(deliveredQty);
                	//if(allowedQty.compareTo(Env.ZERO) == 1)
                	//{
                		qtyExcess = (deliveredQty.add(rcvingQty)).subtract(orderedQty);
                	//}
                		if(qtyExcess.compareTo(Env.ZERO) == 1)
                		{
                			isQtyExcess = true;
                		}
                		if(isQtyExcess == true)
                		{
                			deductionChargeID = getExcessQtyChargeID("Deduction-Excess Quantity");
                			if(deductionChargeID == 0)
                			{
                				FDialog.error(m_WindowNo, form, "Error","Please Create Charge Named Deduction-Excess Quantity");
                				if (trx != null){
                					trx.close();
                					set_TrxName(null);
                				}
                				return;
                			}
                		}
                	
                }
                
                
                //end
	      		
	      		
	      		
	      		MOrderLine[] data= mOrder.getLines();
	      		BigDecimal qtyOrdered = Env.ZERO;
	      		int C_OrderLine_ID = 0;
	      		for(int i=0;i<data.length;i++)
	      		{
	      			if(data[i].getM_Product_ID()==1003006)
	      			{
	      				qtyOrdered = qtyOrdered.add(data[i].getQtyOrdered());
	      				C_OrderLine_ID = data[i].getC_OrderLine_ID();
	      			}
	      		}
	      		
	      		
	      		MInOut mInout=new MInOut(Env.getCtx(), 0, get_TrxName());
                mInout.setIsSOTrx(false);
                mInout.setDescription(mOrder.getDescription());
                mInout.setC_BPartner_ID(mOrder.getC_BPartner_ID());
                mInout.setC_BPartner_Location_ID(mOrder.getC_BPartner_Location_ID());
                mInout.setDocAction(mInout.DOCACTION_Complete);
                mInout.setIsApproved(true);
                mInout.setDeliveryRule(mOrder.DELIVERYRULE_Availability);
                mInout.setC_Order_ID(C_Order_ID);
                mInout.setSendEMail(false);

                mInout.setAD_Org_ID(mOrder.getAD_Org_ID());
                mInout.setM_Warehouse_ID(mOrder.getM_Warehouse_ID());
                mInout.setDateAcct(DateTrx);
                mInout.setMovementDate(DateTrx);
                mInout.setMovementType("V+");
                mInout.setC_DocType_ID(1000014);
                mInout.setDeliveryRule("A");
                mInout.setDeliveryViaRule("P");
                mInout.setFreightCostRule("I");
                mInout.setIsInDispute(false);
                mInout.setIsInTransit(false);
                mInout.setIsPrinted(false);
                mInout.setPriorityRule("5");
                mInout.setProcessed(false);
                mInout.setTrackingNo(challannoValue.getValue()); /*challannoValue*/
                boolean isSaveMR=mInout.save(); 
                
                if(!isSaveMR)
                {
                    IsCommit=false;
                    info=info+" MR not saved";
                }
                else
                {
                    info=info+" Material Receipt: "+mInout.getDocumentNo();
                    int LineNo=10;
                    
                    
                    MProduct mp = new MProduct(Env.getCtx(), 1003006, get_TrxName());
                    MInOutLine mInoutLine=new MInOutLine(mInout);
                    mInoutLine.setC_OrderLine_ID(C_OrderLine_ID);
                    mInoutLine.setAD_Org_ID(mOrder.getAD_Org_ID());
                    mInoutLine.setM_Product_ID(1003006); /*Maize Product ID*/
                    //mInoutLine.setM_AttributeSetInstance_ID(0);
                    mInoutLine.setQtyEntered(((BigDecimal)net_rcv.getValue()).setScale(2,BigDecimal.ROUND_HALF_UP));
                    mInoutLine.setMovementQty(((BigDecimal)net_rcv.getValue()).setScale(2,BigDecimal.ROUND_HALF_UP));
                    mInoutLine.setLine(LineNo);
                    mInoutLine.setIsInvoiced(false);
                    mInoutLine.setIsDescription(false);
                    mInoutLine.setM_Locator_ID(M_Locator_ID);
                    mInoutLine.setProcessed(false);
                    mInoutLine.setC_UOM_ID(mp.getC_UOM_ID());
                    mInoutLine.setM_AttributeSetInstance_ID(createAttributeset(mp,DateTrx,get_TrxName()));
                    //mInoutLine.setC_Project_ID(C_Project_ID);
                    //mInoutLine.setC_ProjectPhase_ID(block_ID);
                    boolean isSave_mInoutLineLine=mInoutLine.save();
                    if(!isSave_mInoutLineLine)
                    {
                        IsCommit=false;
                        info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.getDocumentNo()+ "(Line Not Saved) Not Completed.\n"+"" +
                        "The reason May be:"+Msg.translate(Env.getCtx(),mInout.getProcessMsg())+"\n Please Contact System Admin\n";
                    }
                }

                if(IsCommit == true)
                {
                    if(!info.contains("Error"))
                    {
                    	mInout.setDocAction(mInout.DOCACTION_Complete);
                        boolean isProcessed=false;
                        isProcessed=mInout.processIt(mInout.DOCACTION_Complete);
                        if(isProcessed)
                        {
                            if(!mInout.save())
                            {
                                IsCommit=false;
                                info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.getDocumentNo()+" Not Saved & Not Completed.\n"+"" +
                                "The reason May be:"+Msg.translate(Env.getCtx(),mInout.getProcessMsg())+"\n Please Contact System Admin\n";
                            }
                            
                            if(IsCommit == true)
                            {
                            	erpMR.setValue(mInout.getDocumentNo());
                            	
                            	
                            	//int C_Order_ID = mInout.getC_Order_ID();
            					String docNo = getInvoiceDocNo(mInout.getM_InOut_ID(),get_TrxName());
            					mrInv.setValue(docNo);
            					/*newly added code*/
            					if(docNo == null)
            					{
            						IsCommit =false;
            						info = info + "Invoice is not created.";
            						
            					}
            					else
            					{
            						MInvoice invMPF = new MInvoice(Env.getCtx(), C_Invoice_ID, get_TrxName()); 
            						if(!invMPF.getDocStatus().equals(invMPF.DOCSTATUS_Completed))
            						{
            							IsCommit =false;
                						info = info + "Invoice is not completed.";
            						}
            					}
            					
            					
            					/*end*/
            					//create cr memo to receive extra quantity start//
            					if(IsCommit == true)
	            				{
	            					if(isQtyExcess == true)
	            					{
	            						/*newly added date on 18-07-21*/
	            						if(qtyExcess.compareTo(rcvingQty) == 1)
	            						{
	            							qtyExcess = rcvingQty;
	            						}
	            						/*end*/
	            						BigDecimal excessQtyCost = ((qtyExcess).multiply(new BigDecimal(0.10))).setScale(2,BigDecimal.ROUND_HALF_UP);
	            						
	            						//CreateInvoice(deductionChargeID,excessQtyCost,docNo); /*Blocked as per instructions*/
	            						if(isSave == false)
	            						{
	            							//info = info + "Invoice is not completed.";
	            							IsCommit = false;
	            						}
	            					}
	            					
	            					//end
	                            	
	                            	//=======update T_MPF_Registration table========
	            					if(IsCommit == true)
		            					{
		                            	X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,get_TrxName());
		                            	mpf.setreceived_date((Timestamp)trxDateField.getValue());
		                            	mpf.setreceived_bags((BigDecimal)rcvBags.getValue());
		                            	mpf.setdrier_received_bags((BigDecimal)drier_rcvBags.getValue());
		                            	mpf.setdrier_bags_weight((BigDecimal)drier_rcvBagsWght.getValue());
		                           
		                            	mpf.setnet_weight((BigDecimal)rcvKg.getValue());
		                            	mpf.setbags_weight((BigDecimal)netWeight.getValue());
		                            	mpf.setM_InOut_ID(mInout.getM_InOut_ID());
		                            	mpf.setdrying_qty((BigDecimal)drying_qty.getValue());
		                            	mpf.setM_Locator_ID(M_Locator_ID);
		                            	Boolean state = cb.isChecked();
		                            	mpf.setIsDrier(state);
		                            	
		                            	mpf.setrejected_bags((BigDecimal)rejected_bags.getValue());
		                            
		                            	if(((BigDecimal)moisture.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setmoisture_percentage((BigDecimal)moisture.getValue());
		                            		mpf.setmoisture_qty((BigDecimal)moisture_qty.getValue());
		                            	}
		                            	if(((BigDecimal)dust.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setdust_percentage((BigDecimal)dust.getValue());
		                            		mpf.setdust_qty((BigDecimal)dust_qty.getValue());
		                            	}
		                            	if(((BigDecimal)broken.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setbroken_percentage((BigDecimal)broken.getValue());
		                            		mpf.setbroken_qty((BigDecimal)broken_qty.getValue());
		                            	}
		                            	if(((BigDecimal)fungus.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setfungus_percentage((BigDecimal)fungus.getValue());
		                            		mpf.setfungus_qty((BigDecimal)fungus_qty.getValue());
		                            	}
		                            	if(((BigDecimal)other.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setother_percentage((BigDecimal)other.getValue());
		                            		mpf.setother_qty((BigDecimal)other_qty.getValue());
		                            	}
		                            
		                            	if(weight1.compareTo(Env.ZERO)==1)
		                            	{
		                            		mpf.setWeight1(weight1);
		                            	}
		                            
		                            	if(weight2.compareTo(Env.ZERO)==1)
		                            	{
		                            		mpf.setWeight2(weight2);
		                            	}
		                            	if(weight3.compareTo(Env.ZERO)==1)
		                            	{
		                            		mpf.setWeight3(weight3);
		                            	}
		                            	if(weight4.compareTo(Env.ZERO)==1)
		                            	{
		                            		mpf.setWeight4(weight4);
		                            	}
		                            	
		                            	if(((BigDecimal)net_rcv.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setNet_Rcved(((BigDecimal)net_rcv.getValue()).setScale(2,BigDecimal.ROUND_HALF_UP));
		                            	}
		                            	
		                            	if(((BigDecimal)total_deductn.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setTotal_Deduction((BigDecimal)total_deductn.getValue());
		                            	}
		                            	
		                            	if(((BigDecimal)rcvBags.getValue()).compareTo(Env.ZERO) == 1)
		                            	{
		                            		mpf.setChallan_Bags((BigDecimal)rcvBags.getValue());
		                            	}
		                            	Date date= new Date();
		                            	 
		                            	long time = date.getTime();
		                            	Timestamp exitTime = new Timestamp(time);
		
		                            	//mpf.setExitTime(exitTime);
		                            	//mpf.setIsComplete(true);
		                            	
		                            	
		                            	if(!mpf.save())
		                            	{
		                            		IsCommit=false;
		                            	}
		            				}
	            				}
                            }
                        }
                        else
                        {
                            IsCommit=false;
                            info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.getDocumentNo()+" Not Saved & Not Completed.\n"+"" +
                            "The reason May be:"+Msg.translate(Env.getCtx(),mInout.getProcessMsg())+"\n Please Contact System Admin\n";
                        }
                        
                        if(IsCommit==true)
                        {
                        	
    						                              
    						try {
    							FDialog.ask(m_WindowNo, form,"Do You Want To ADD Attachment?", new Callback<Boolean>() {
    								
    								@Override
    								public void onCallback(Boolean result) 
    								{
    									boolean isok= true; 
    										if(result)
    										{

    			    							int AD_Table_ID=getAD_Table_ID();
    			    							int AD_Attachment_ID=0;
    			    							new WAttachment(m_WindowNo,AD_Attachment_ID,AD_Table_ID,mInout.getM_InOut_ID(),get_TrxName());									
    			    						
    										}else
    			    						{
    											isok = false;
    			    						}
    										
    										if(isok == true)
    			                            {
    			                            	int sms_no=0;
												try {
													sms_no = sendConfirmationSMS();
												} catch (SQLException e) {
													// TODO Auto-generated catch block
													e.printStackTrace();
												}
    			                    
    			        						if(sms_no > 0){
    			        							info=info+"</br> SMS is sent to Business Partner";
    			        						}
    			        						else{
    			        							info=info+"</br> SMS can not be sent.";
    			        						}
    			                            }
    										
    										 if (isok==true) 
    				                            {
    				            					
    				            					try {
    				            						trx.commit();
    				            						info = info +" MR Confirmed";
    				                					FDialog.info(m_WindowNo, form, info);
    				            					} 
    				            					catch (Exception e3) 
    				            					{
    				            						try
    				            						{
    				            							trx.rollback();
    				            						}
    				            						catch(Exception e1)
    				            						{
    				            							System.out.println("trx Rollback Excep"+e1.getMessage());
    				            						}
    				            						info = e3+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
    				            						FDialog.info(m_WindowNo, form, "trx Rollback Excep."+" Date Not Save. "+info);
    				            					}
    				            					

    				            				}
    				            				else 
    				            				{
    				            					//isSave = false;
    				            					try {
    				            						trx.rollback();
    				            					} catch (Exception e1) {
    				            						System.out.println("trx Rollback Excep"+ e1.getMessage());
    				            						FDialog.info(m_WindowNo, form, "info", info+ e1.getMessage());
    				            					}
    				            					System.out.println("Transaction has rollbacked");
    				            					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
    				            					FDialog.info(m_WindowNo, form, "info", info);
    				            				}
    								}
    							});
    						} catch (Exception e) {
    							// TODO: handle exception
    						}
    							
                        }
                        else //newly added code
                        {
                        	try {
            					trx.rollback();
            				} catch (Exception e1) {
            					System.out.println("Excep111" + e1.getMessage());
            				}
            				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
            				//isSave = false;
            				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
            				FDialog.info(m_WindowNo, form, "info", info);
                        }
                        
                    }
                } 
	      		
	      		
			}
	      	else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				//isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				FDialog.info(m_WindowNo, form, "info", info);
			}
	      	
		}
		catch (Exception e) 
		{
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			FDialog.info(m_WindowNo, form, "info", info);
		}
		finally 
		{
			if (trx != null)
				trx.close();
		}
	}
	
	
	private int getAD_Table_ID(){
		int AD_Table_ID=0; 
		String sql = "SELECT AD_Table_ID FROM AD_Table WHERE tablename like 'M_InOut'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Table_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return AD_Table_ID;
	}
	
	
	private int getMpfID(String MpfValue)
	{
		int T_MPF_Registration_ID = 0; 
		String sql=" Select T_MPF_Registration_ID from T_MPF_Registration where " +
				" mpf_no='"+MpfValue+"'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				T_MPF_Registration_ID=rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return T_MPF_Registration_ID;
	}
	
	
	
	public void addProductLines( int T_MPF_Registration_ID)
	{
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		} 
		
		if(testPropertyList.size() > 0)
		{
			testPropertyList.clear();
		}
		
		if(grptotalPanel != null)
		{
			grptotalPanel.getChildren().clear();
		}
		if(productListPanel1 != null)
		{
			productListPanel1.getChildren().clear();
		}
		
		
		
		
		
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		Rows detailRows = parameterLayout.newRows();
		Row detailColRow = null;
		Row detailRow = null;

		

		if(detailColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(detailRows !=null)
		{
			detailRows.getChildren().clear();
		} 

		
		detailColRow = detailRows.newRow();
		Label t1 = new Label("UNLOADING POINT");
		t1.setStyle("font-weight:bold");
		detailColRow.appendCellChild(t1,1);
		
		t1 = new Label("COMMENTS");
		t1.setStyle("font-weight:bold");
		detailColRow.appendCellChild(t1,1);
		
		detailRow = detailRows.newRow();
		detailRow.appendCellChild(unloadingPoint,1);
		unloadingPoint.setReadonly(true);
		//unloadingPoint.setHeight("90%");
		unloadingPoint.setHeight("100px");
		unloadingPoint.setMultiline(true);
		unloadingPoint.setStyle("color:blue");
		
		detailRow.appendCellChild(note,1);
		note.setReadonly(true);
		note.setHeight("100px");
		note.setMultiline(true);
		note.setStyle("color:blue");
		
		/*
		rows = parameterLayout.newRows();
		
		
		
		row1 = rows.newRow();
		
		row1.appendChild(new Label("UNLOADING POINT"));
		row1.appendChild(unloadingPoint);
		row1.setStyle("height:45%;");
		
		row1 = rows.newRow();
		
		row1.appendChild(new Label("COMMENTS"));
		row1.appendChild(note);
		row1.setStyle("height:45%;");
		*/
		
		
		
		
		productColRow = productRows.newRow();
		
		Label t = new Label("SL.");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("PARTICULARS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("STANDARD %");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("1ST TEST");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("2ND TEST");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("3RD TEST");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("FINAL RESULT ");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("DEVIATION %");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		//productColRow.appendChild(deviationValue);
		//deviationValue.setVisible(false);
		
		/*
		t = new Label("UNLOADING POINT");
		t.setStyle("font-weight:bold");
		productColRow.appendChild(t);
		
		t = new Label("UNLOADING POINT");
		t.setStyle("font-weight:bold");
		productColRow.appendChild(t);
		*/
		
		grpSelectProd.setVisible(true);
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "QUALITY CONTROL CERTIFICATE"));
		title.setStyle("font-weight:bold;color:black");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		
		
		
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:70%; width:73%; overflow:auto;position:absolute;");
		productListPanel.appendChild(productLayout);
		
		
		grpSelectProd.appendChild(qcDetailPanel);
		parameterLayout.setHeight("90%");
		parameterLayout.setVisible(true);
		qcDetailPanel.appendChild(parameterLayout);
		qcDetailPanel.setStyle("height:80%; width:25%;left:74% ;right:2%;overflow:auto;position:absolute;");
		
		
		testPropertyList=getTestProperty(T_MPF_Registration_ID);
		if (testPropertyList != null && testPropertyList.size() > 0) 
		{
			boolean isResult = true;
			for (int i = 0; i < testPropertyList.size(); i++) 
			{	
				Vector productLine = (Vector) testPropertyList.get(i);
				addDisplay(productLine);
				if(((String)productLine.get(4)).compareTo("P") != 0)
				{
					isResult = false;
				}
				
			}
			
			
			ArrayList testDetailList = new ArrayList();
			testDetailList = getDetail(T_MPF_Registration_ID);
			if (testDetailList != null && testDetailList.size() > 0)
			{
				String Note = "";
				String UnloadPoint = "";
				for (int i = 0; i < testDetailList.size(); i++) 
				{
					Vector productLine = (Vector) testDetailList.get(i);
					if(productLine.get(0) != null)
					{
						UnloadPoint = UnloadPoint+ " " +productLine.get(0);
					}
					
					if(productLine.get(1) != null)
					{
						Note = Note+ " "+productLine.get(1);
					}
					
					
				}
				
				if(Note != null)
				{
					note.setValue(Note);
				}
				if(UnloadPoint != null)
				{
					unloadingPoint.setValue(UnloadPoint);
				}
				
					
			}
			
			
			
			if(isResult == true)
			{
				isPassed = true;
				addRcvedDetail();
				if(erpMR.getValue() != null && !erpMR.getValue().equals(""))
				{
					//addInvDetail();
				}
			}
			
		}
		
		
	}
	
	private ArrayList getTestProperty(int T_MPF_Registration_ID) 
	{
		ArrayList data = new ArrayList();
		/*
		String sql=" Select ROW_NUMBER() over(order by test.name) ,test.name,lab_line.standard,testresult,status " +
				   " from LT_AnalysisLine lt_line " +
				   " join LT_Analysis lt on (lt.LT_Analysis_id = lt_line.LT_Analysis_id) " +
				   " join LT_SampleRegistration reg on (reg.LT_SampleRegistration_id = lt.LT_SampleRegistration_id) " +
				   " join lt_test_property test on (test.lt_test_property_id = lt_line.lt_test_property_id) " +
				   " join LT_labTestLine lab_line on (lab_line.lt_labtest_id = lt_line.lt_labtest_id and test.lt_test_property_id = lab_line.lt_test_property_id)" +
				   " WHERE reg.t_mpf_Registration_id = '"+T_MPF_Registration_ID+"' and lt.processed = 'Y' ";
		*/
		
		String sql= " Select ROW_NUMBER() over(order by name),name,standard,res, "+
				" status,split_part(standard, '%', 1) diff,test1,test2,test3 "+
				" FROM ("+ 
				" (Select test.name,lab_line.standard, "+
				" (testresult::numeric) res,status,"+
				" (SELECT count(LT_SampleRegistration_ID) from LT_SampleRegistration where t_mpf_Registration_id = '"+T_MPF_Registration_ID+"' ),test.lt_test_property_id  "+
				" from LT_AnalysisLine lt_line "+
				" join LT_Analysis lt on (lt.LT_Analysis_id = lt_line.LT_Analysis_id) "+
				" join LT_SampleRegistration reg on (reg.LT_SampleRegistration_id = lt.LT_SampleRegistration_id) "+ 
				" join lt_test_property  test on (test.lt_test_property_id = lt_line.lt_test_property_id) "+
				" join LT_labTestLine lab_line on (lab_line.lt_labtest_id = lt_line.lt_labtest_id and test.lt_test_property_id = lab_line.lt_test_property_id) " +
				" WHERE reg.t_mpf_Registration_id = '"+T_MPF_Registration_ID+"' and lt.processed = 'Y' and test.name  like 'Moisture%' " +
				" AND sample_count = " + 
				" (select max(sample_count) from LT_SampleRegistration reg where t_mpf_Registration_id = '"+T_MPF_Registration_ID+"') " +
				" AND (SELECT count(LT_SampleRegistration_ID) from LT_SampleRegistration reg where t_mpf_Registration_id = '"+T_MPF_Registration_ID+"' and reg.processed = 'Y') > 2)"+
				" union "+ 
				" (Select test.name,max(lab_line.standard) standard, " +
				" round(sum(testresult::numeric) /count(test.lt_test_property_id),2) res,status,0 as count,test.lt_test_property_id  " +
				" from LT_AnalysisLine lt_line " +
				" join LT_Analysis lt on (lt.LT_Analysis_id = lt_line.LT_Analysis_id) "+
				" join LT_SampleRegistration reg on (reg.LT_SampleRegistration_id = lt.LT_SampleRegistration_id) "+
				" join lt_test_property  test on (test.lt_test_property_id = lt_line.lt_test_property_id) " +
				" join LT_labTestLine lab_line on (lab_line.lt_labtest_id = lt_line.lt_labtest_id and test.lt_test_property_id = lab_line.lt_test_property_id) "+
				" WHERE reg.t_mpf_Registration_id = '"+T_MPF_Registration_ID+"' and lt.processed = 'Y' "+ 
				" and ((test.name like 'Moisture%' and (SELECT count(LT_SampleRegistration_ID) from LT_SampleRegistration reg where t_mpf_Registration_id = '"+T_MPF_Registration_ID+"' "+
				" and reg.processed = 'Y') <3 ) or (test.name not like 'Moisture%'))"+
				//" and test.name not like 'Moisture%' " +
				" Group By test.name,status,test.lt_test_property_id  " +
				" )) as a " +
				" left join " + 
				" (Select lt_test_property_ID,sum(case when sl=1 then testresult::numeric  end) as test1 " +
				" ,sum(case when sl=2 then testresult::numeric  end) as test2, sum(case when sl=3 then testresult::numeric  end) as test3" +
				" From (Select dense_rank() over (ORDER BY sample_count) as sl," +
				" test.name as testName,sample_count,testresult,test.lt_test_property_ID from  LT_AnalysisLine lt_line " +
				" join LT_Analysis lt on (lt.LT_Analysis_id = lt_line.LT_Analysis_id) " +
				" join LT_SampleRegistration reg on (reg.LT_SampleRegistration_id = lt.LT_SampleRegistration_id)" +
				" join lt_test_property  test on (test.lt_test_property_id = lt_line.lt_test_property_id) " +
				" join LT_labTestLine lab_line on (lab_line.lt_labtest_id = lt_line.lt_labtest_id and test.lt_test_property_id = lab_line.lt_test_property_id) "+
				" WHERE reg.t_mpf_Registration_id = '"+T_MPF_Registration_ID+"' and lt.processed = 'Y' "+
				" Group By test.name,sample_count,testresult,test.lt_test_property_ID" +
				" )a group by lt_test_property_ID"+
				" )as b on (a.lt_test_property_ID = b.lt_test_property_ID)"+
				" ";
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getString(5));
				line.add(rs.getString(6)); /*diff*/
				line.add(rs.getString(7)); /*test1*/
				line.add(rs.getString(8)); /*test2*/
				line.add(rs.getString(9)); /*test3*/
				data.add(line);
			}
			rs.close();
			pstmt.close();
			
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		
		
		return data;
		
	}
	
	
	private ArrayList getDetail(int T_MPF_Registration_ID) 
	{
		ArrayList data = new ArrayList();
		String sql=" select lt.unloading_point,note " +
				   " from LT_Analysis lt  " +
				   " join LT_SampleRegistration reg on (reg.LT_SampleRegistration_id = lt.LT_SampleRegistration_id) " +
				   " where reg.t_mpf_Registration_id =  '"+T_MPF_Registration_ID+"'  and lt.processed = 'Y' ";
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getString(1));
				line.add(rs.getString(2));
				data.add(line);
			}
		}
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data;
		
		
	}
	
	
	private void addDisplay(Vector productLine) 
	{
		productRow = productRows.newRow();
		
		
		String sl =""+productLine.get(0);
		Label prodlabel = new Label(sl);
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		
		//prodlabel = new Label(""+productLine.get(1));
		particularValue = new Label(""+productLine.get(1));
		particularValue.setStyle("font-size: 13px");
		productRow.appendCellChild(particularValue,1);
		
		
		prodlabel = new Label(""+productLine.get(2));
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		/*test1*/
		if(productLine.get(6) == null)
			prodlabel = new Label("");
		else
			prodlabel = new Label(""+productLine.get(6));
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		/*test2*/
		if(productLine.get(7) == null)
			prodlabel = new Label("");
		else
			prodlabel = new Label(""+productLine.get(7));
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		/*test3*/
		if(productLine.get(8) == null)
			prodlabel = new Label("");
		else
			prodlabel = new Label(""+productLine.get(8));
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		
		
		prodlabel = new Label(""+productLine.get(3));
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		
		
		if (productLine.get(5) != null)
		{
			String str = (String)productLine.get(5);
			Boolean isNumber = isNumeric(str.trim());
			if (isNumber == true)
			{
				BigDecimal Num = new BigDecimal(str);
				BigDecimal avgRes = Env.ZERO;
				if(productLine.get(3) != null)
				{
					Boolean check =  isNumeric(((String)productLine.get(3)).trim());
					if(check == true)
					{
						avgRes = new BigDecimal ((String)productLine.get(3));
					}
				}
				
				
				
				if(avgRes.compareTo(Num) > 0)
				{
					BigDecimal diff = avgRes.subtract(Num);
					prodlabel = new Label(""+diff);
					prodlabel.setStyle("font-size: 13px");
					productRow.appendCellChild(prodlabel,1);
					
					
					String particular = particularValue.getValue();
					if(particular != null)
					{
						if(particular.contains("Moisture")==true)
						{
							moisture.setValue(diff);
							//getMoistureQty();
						}	
						
						else if(particular.contains("Dust")==true)
						{
							dust.setValue(diff);
							//getDustQty();
						}
						
						else if(particular.contains("Fungus")==true)
						{
							fungus.setValue(diff);
							//getFungusQty();
						}
						
						else if(particular.contains("Broken")==true)
						{
							broken.setValue(diff);
							//getBrokenQty();
						}
						else
						{
							other.setValue(diff);
							//getOtherQty();
						}
					}
				}
				else
				{
					prodlabel = new Label(" ");
					prodlabel.setStyle("font-size: 13px");
					productRow.appendCellChild(prodlabel,1);
					
				}
			}
			
		}
		
	}
	
	public static boolean isNumeric(String str) 
	{ 
		 try {    
		    new BigDecimal(str);
		    return true;
		 } 
		 catch(NumberFormatException e)
		 {  
		    return false;  
		 }  
	}
	
	public void addRcvedDetail()
	{
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		
		grptotalPanel.setVisible(true);
		grptotalPanel.appendChild(productListPanel1);
		productListPanel1.setVisible(true);
		//parameterLayout.setHeight("100%");
		//parameterLayout.setHeight("100%");
		productListPanel1.setStyle("height:80%; width:98%; overflow:auto;position:absolute;");
		productListPanel1.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		Label t=new Label("Received Date");
		t.setStyle("font-weight: bold;color:blue");
		row1.appendCellChild(t,1);
		row1.appendCellChild(trxDateField.getComponent(),1);
		
		t=new Label("# Total Bags' Received");
		t.setStyle("font-weight: bold;color:blue");
		row1.appendCellChild(t,1);
		row1.appendCellChild(rcvBags.getComponent(),1);
		rcvBags.addValueChangeListener(this);
		rcvBags.setReadWrite(true);
		//rcvBags.setValue(Env.ZERO);
		row1.appendCellChild(new Label("Bag"),1);
		
		row1 = rows.newRow();
		t=new Label("Bags' Received For Drier");
		row1.appendCellChild(t,1);
		row1.appendCellChild(drier_rcvBags.getComponent(),1);
		drier_rcvBags.addValueChangeListener(this);
		drier_rcvBags.setReadWrite(true);
		//drier_rcvBags.setValue(Env.ZERO);
		
		
		t=new Label("Less : Drier Bags' weight deduction");
		row1.appendCellChild(t,1);
		row1.appendCellChild(drier_rcvBagsWght.getComponent(),1);
		drier_rcvBagsWght.addValueChangeListener(this);
		//drier_rcvBagsWght.setValue(Env.ZERO);
		
		
		row1 = rows.newRow();
		t=new Label("A. Net Weight As Per Truck Scale Slip (Weight Of Maize+Bags)");
		t.setStyle("font-weight: bold;color:blue");
		row1.appendCellChild(t,1);
		row1.appendCellChild(new Label(),1);
		row1.appendCellChild(new Label(),1);
		row1.appendCellChild(rcvKg.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		rcvKg.addValueChangeListener(this);
		rcvKg.setReadWrite(false);
		//rcvKg.setValue(Env.ZERO);
		
		
		row1 = rows.newRow();
		row1.appendCellChild(bagslbl,1);
		//BigDecimal deductnWeght = ((BigDecimal)rcvBags.getValue()).multiply(new BigDecimal(650.00));
		//row1.appendChild(new Label());
		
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
		list.add(new KeyNamePair(5, "0gm"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        supplierChallanPair=retValue;

		for (int i = 0; i < supplierChallanPair.length; i++)
		{
			bagsField.appendItem(supplierChallanPair[i].getName(), supplierChallanPair[i]);
		}
		
		if(C_Order_ID > 0)
		{
			MOrder ordr=new MOrder(Env.getCtx(),C_Order_ID,null);
			MOrg org = new MOrg(Env.getCtx(), ordr.getAD_Org_ID(), null);
			if(org.getName().contains("Gojaria FeedMill"))
			{
				bagsField.setSelectedIndex(5);
				bagsField_ID = 5;
			}
			else
			{
				bagsField.setSelectedIndex(1);
				bagsField_ID = 1;
				
			}
		}
		else
		{
			bagsField.setSelectedIndex(1);
			bagsField_ID = 1;
		}
		
		
		
		bagsField.addActionListener(this);
		
		row1.appendCellChild(bagsField,1);
		
		row1.appendCellChild(new Label(),1);
		row1.appendCellChild(netWeight.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		//netWeight.addValueChangeListener(this);
		//netWeight.setReadWrite(true);
		
		
		row1 = rows.newRow();
		t=new Label("Less :  Excess Moisture   ");
		row1.appendCellChild(t,1);
		row1.appendCellChild(moisture.getComponent(),1);
		row1.appendCellChild(new Label(" %		="),1);
		row1.appendCellChild(moisture_qty.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		moisture_qty.addValueChangeListener(this);
		moisture_qty.setReadWrite(false);
		moisture.setReadWrite(false);
		moisture.addValueChangeListener(this);
		//moisture_qty.setValue(Env.ZERO);
		//moisture.setValue(Env.ZERO);
		
		
		row1 = rows.newRow();
		t=new Label("Less :  Excess Dust   ");
		row1.appendCellChild(t,1);
		row1.appendCellChild(dust.getComponent(),1);
		row1.appendCellChild(new Label(" %		="),1);
		row1.appendCellChild(dust_qty.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		dust_qty.addValueChangeListener(this);
		dust_qty.setReadWrite(false);
		dust.setReadWrite(false);
		dust.addValueChangeListener(this);
		//dust.setValue(Env.ZERO);
		//dust_qty.setValue(Env.ZERO);
		
		row1 = rows.newRow();
		t=new Label("Less :  Excess Broken   ");
		row1.appendCellChild(t,1);
		row1.appendCellChild(broken.getComponent(),1);
		row1.appendCellChild(new Label(" %		="),1);
		row1.appendCellChild(broken_qty.getComponent(),1);
		row1.appendCellChild(new Label("Kg"));
		broken_qty.addValueChangeListener(this);
		broken_qty.setReadWrite(false);
		broken.setReadWrite(false);
		broken.addValueChangeListener(this);
		//broken.setValue(Env.ZERO);
		//broken_qty.setValue(Env.ZERO);
		
		
		row1 = rows.newRow();
		t=new Label("Less :  Excess Fungus   ");
		row1.appendCellChild(t,1);
		row1.appendCellChild(fungus.getComponent(),1);
		row1.appendCellChild(new Label(" %		="),1);
		row1.appendCellChild(fungus_qty.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		fungus_qty.addValueChangeListener(this);
		fungus_qty.setReadWrite(false);
		fungus.setReadWrite(false);
		fungus.addValueChangeListener(this);
		//fungus.setValue(Env.ZERO);
		//fungus_qty.setValue(Env.ZERO);
		
		
		
		row1 = rows.newRow();
		t=new Label("Less :  Foreign Particular   ");
		row1.appendCellChild(t,1);
		row1.appendCellChild(other.getComponent(),1);
		row1.appendCellChild(new Label(" %		="),1);
		row1.appendCellChild(other_qty.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		other_qty.addValueChangeListener(this);
		other_qty.setReadWrite(false);
		other.setReadWrite(false);
		other.addValueChangeListener(this);
		//other.setValue(Env.ZERO);
		//other_qty.setValue(Env.ZERO);
		
		
		row1 = rows.newRow();
		t=new Label("B. Total Deduction In Kg");
		t.setStyle("font-weight: bold;color:blue");
		row1.appendCellChild(t,1);
		row1.appendCellChild(new Label(),1);
		row1.appendCellChild(new Label(),1);
		row1.appendCellChild(total_deductn.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		total_deductn.addValueChangeListener(this);
		total_deductn.setReadWrite(false);
		//total_deductn.setValue(Env.ZERO);
		//total_deductn.setValue(Env.ZERO);
		
		
		row1 = rows.newRow();
		t=new Label("Net Received In Kg (A-B)");
		t.setStyle("font-weight: bold;color:blue");
		row1.appendCellChild(t,1);
		row1.appendCellChild(new Label(),1);
		
		row1.appendCellChild(createMR,1);
		createMR.setVisible(false);
		String tooltiptext="Press this button to Create MR.";
		createMR.setTooltiptext(tooltiptext);
		createMR.addActionListener(this);
		createMR.setWidth("150px");
		createMR.setStyle("font-weight:bold;color:blue");
		
		row1.appendCellChild(net_rcv.getComponent(),1);
		row1.appendCellChild(new Label("Kg"),1);
		net_rcv.addValueChangeListener(this);
		net_rcv.setReadWrite(false);
		//net_rcv.setValue(Env.ZERO);
		//net_rcv.setValue(Env.ZERO);
		
		
		row1 = rows.newRow();
		t=new Label("Rejected No Of Bags #");
		row1.appendCellChild(t,1);
		row1.appendCellChild(rejected_bags.getComponent(),1);
		rejected_bags.setReadWrite(true);
		
		
		t=new Label("ERP MRR #");
		row1.appendCellChild(t,1);
		row1.appendCellChild(erpMR,1);
		erpMR.addEventListener(Events.ON_CHANGE,this);
		erpMR.setReadonly(true);
		
		row1 = rows.newRow();
		t=new Label("Drying Qty");
		row1.appendCellChild(t,1);
		row1.appendCellChild(drying_qty.getComponent(),1);
		drying_qty.addValueChangeListener(this);
		//drying_qty.setValue(Env.ZERO);
		drying_qty.setReadWrite(false);
		//row1.appendChild(new Label("Kg"));
		
		
		t=new Label("ERP INV #");
		row1.appendCellChild(t,1);
		row1.appendCellChild(mrInv,1);
		mrInv.addEventListener(Events.ON_CHANGE,this);
		mrInv.setReadonly(true);
		
		

		//drier_rcvBagsWght.setReadWrite(true);
		
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "RECEIVED DETAIL-STORE DEPARTMENT"));
		title.setStyle("font-weight:bold;color:black");
		//grptotalPanel.getChildren().clear();
		grptotalPanel.appendChild(title);
		
		

	}
	
	BigDecimal totalInvoice = Env.ZERO;
	public void addInvDetail()
	{
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		
		
		
		grpinvoicelPanel.setVisible(true);
		grpinvoicelPanel.appendChild(invPanel);
		invPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setStyle("width:98%");
		//parameterLayout.setHeight("100%");
		
		invPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
				
		row1 = rows.newRow();
		row1.appendCellChild(new Label(" Net Received in Kg "),1);
		if(net_rcv != null)
		{
				
			if(((BigDecimal)net_rcv.getValue()).compareTo(Env.ZERO) == 1)
				row1.appendCellChild(new Label((((BigDecimal)net_rcv.getValue()).setScale(2,BigDecimal.ROUND_HALF_UP)).toString()),1);
			else
				row1.appendCellChild(new Label(),1);
		}
		
		
		row1.appendCellChild(new Label(" Rate Tk/Kg "),1);
		BigDecimal rate = getRate();
		row1.appendCellChild(new Label(rate.toString()),1);
		
		row1.appendCellChild(new Label(" Total Amount "),1);
		BigDecimal TotalAmt = Env.ZERO;
		if(rate.compareTo(Env.ZERO) == 1)
		{
			TotalAmt = (((BigDecimal)net_rcv.getValue()).setScale(2,BigDecimal.ROUND_HALF_UP)).multiply(rate);
			totalInvoice = TotalAmt;
		}
		row1.appendCellChild(new Label(TotalAmt.toString()),1);
		
		row1 = rows.newRow();
		row1.appendCellChild(new Label(" Less: Drying Cost @ .20/Kg"),1);
		
		if(((BigDecimal)drying_qty.getValue()).compareTo(Env.ZERO) == 1)
		{
			BigDecimal dryingCost = (((BigDecimal)drying_qty.getValue()).multiply(new BigDecimal(0.20))).setScale(2,BigDecimal.ROUND_HALF_UP);
			row1.appendCellChild(new Label(dryingCost.toString()),1);
		}
		else
		{
			row1.appendCellChild(new Label(),1);
		}
		
		
		row1.appendCellChild(new Label(" Charge"),1);
		row1.appendCellChild(dryingChargeField,1);
		//loadCost.setReadWrite(true);
		dryingChargeField.setRows(1);
		dryingChargeField.setMold("select");
		dryingChargeField.setStyle("width:120px");
		KeyNamePair[] dryingChargeFieldPair = getCharge("CORN");

		for (int i = 0; i < dryingChargeFieldPair.length; i++)
		{
			dryingChargeField.appendItem(dryingChargeFieldPair[i].getName(), dryingChargeFieldPair[i]);
		}
		dryingChargeField.addActionListener(this);
		BigDecimal dryingCost = (((BigDecimal)drying_qty.getValue()).multiply(new BigDecimal(0.20))).setScale(2,BigDecimal.ROUND_HALF_UP);
		if(dryingCost.compareTo(Env.ZERO) <= 0)
		{
			dryingChargeField.setDisabled(true);
		}
		
		
		row1.appendCellChild(new Label(" Credit Memo# "),1);
		row1.appendCellChild(dryingInv,1);
		dryingInv.setReadonly(true);
		
		
		row1 = rows.newRow();
		
		row1.appendCellChild(new Label(" Less: Load/Unload Cost (Rejected)"),1);
		row1.appendCellChild(loadCost.getComponent(),1);
		loadCost.setReadWrite(true);
		if (T_MPF_Registration_ID > 0)
		{
			X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
			loadCost.setValue((BigDecimal)mpf.getloading_cost());
			loadCost.setReadWrite(false);
			
		}
		else
		{
			loadCost.setValue(Env.ZERO);
			loadCost.setReadWrite(true);
		}
		
		row1.appendCellChild(new Label(" Charge"),1);
		row1.appendCellChild(loadChargeField,1);
		
		loadChargeField.setRows(1);
		loadChargeField.setMold("select");
		loadChargeField.setStyle("width:120px");
		KeyNamePair[] loadChargeFieldPair = getCharge("CORN");

		for (int i = 0; i < loadChargeFieldPair.length; i++)
		{
			loadChargeField.appendItem(loadChargeFieldPair[i].getName(), loadChargeFieldPair[i]);
		}
		loadChargeField.addActionListener(this);
		
		
		row1.appendCellChild(new Label(" Credit Memo# "),1);
		row1.appendCellChild(loadInv,1);
		loadInv.setReadonly(true);
		

		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "FEED MILL ACCOUNTS DEPARTMENT"));
		title.setStyle("font-weight:bold;color:black");
		//grptotalPanel.getChildren().clear();
		grpinvoicelPanel.appendChild(title);
		if(T_MPF_Registration_ID > 0)
		{
			X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,null);
			
			if(mpf.getloadcostmemo() !=null || mpf.getdrycostmemo() !=null)
			{
				confirmPanel.setEnabled("Ok", false);
				dryingChargeField.setEnabled(false);
				loadChargeField.setEnabled(false);
				loadCost.setReadWrite(true);
			}
			else
			{
				if(mpf.isActive() == true)
				{
					confirmPanel.setEnabled("Ok", false);
				}
				else	
					confirmPanel.setEnabled("Ok", true);
			}
				
		}
		
	}
	
	
	private KeyNamePair[] getCharge(String name)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select C_Charge_ID,name from C_Charge where to_tsvector('simple',name)@@ to_tsquery('simple','"+name.toLowerCase()+"') "+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'

		return DB.getKeyNamePairs(sql,true);
	}
	
	
	public BigDecimal getRate()
	{
		BigDecimal rate = Env.ZERO;
		String sql = " select pricelist from c_orderline line "
				   + " where C_Order_ID="+C_Order_ID+"";
		
		ResultSet rs=null;
		PreparedStatement pstmt=null;		
				
		pstmt = DB.prepareStatement(sql.toString(), null);
		try 
		{
			rs = pstmt.executeQuery();
			while(rs.next()){	
				if(rs.getBigDecimal(1) != null)
					rate=rs.getBigDecimal(1);
				//payList.add(C_Payment_ID);
			}
			rs.close();
			pstmt.close();
		} 
		catch (SQLException e) {
			e.printStackTrace();
		}
		return rate;
		
	}
	
	public void getMoistureQty()
	{
		/*
		if(rcvedKG.compareTo(Env.ZERO) != 1)
		{
			FDialog.error(m_WindowNo, this, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
			moisture.setValue(Env.ZERO);
			return;
		}
		
		if(bagsWght.compareTo(Env.ZERO) != 1)
		{
			FDialog.error(m_WindowNo, this, "Error","Please Enter Number Of Bags Received");
			moisture.setValue(Env.ZERO);
			return;
		}
		*/
		BigDecimal moisturePer = (BigDecimal)moisture.getValue();
		BigDecimal dryingQty = (BigDecimal)drying_qty.getValue();
		
		if(dryingQty.compareTo(Env.ZERO) != 1)
		{
			return;
		}
		
		/*
		if(moisturePer.compareTo(Env.ZERO) != 1)
		{
			FDialog.error(m_WindowNo, this, "Error","Excess Moisture Should Be Greater Than Zero");
			moisture.setValue(Env.ZERO);
			return;
		}
		*/
		
		if(moisturePer.compareTo(new BigDecimal(100.00)) == 1)
		{
			FDialog.error(m_WindowNo, form, "Error","Excess Moisture Should Not Be Greater Than Hundred");
			moisture.setValue(Env.ZERO);
			return;
		}
		
		if(moisturePer.compareTo(Env.ZERO) == 1 && dryingQty.compareTo(Env.ZERO) == 1)
		{
			//BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
			BigDecimal moistureQty = (dryingQty.multiply(moisturePer)).divide(new BigDecimal(100.00));
			moisture_qty.setValue(moistureQty);
		}
		else
		{
			moisture.setValue(Env.ZERO);
			moisture_qty.setValue(Env.ZERO);
		}
		
		
		totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
				.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
				.add((BigDecimal)other_qty.getValue());
		total_deductn.setValue(totalDeduction);
		
		rcvedKG = (BigDecimal)rcvKg.getValue();
		if(rcvedKG.compareTo(Env.ZERO)==1)
		{
			if(rcvedKG.compareTo(totalDeduction)==1)
			{
				BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
				net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
				if(bagsWght.compareTo(Env.ZERO)==1)
				{
					createMR.setVisible(true);
				}
			}
			
			
		}
		
	
	}
	
	public void getDustQty()
	{

		if(rcvedKG.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
			//dust.setValue(Env.ZERO);
			return;
		}
		
		/*
		
		if(bagsWght.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Please Enter Number Of Bags Received.");
			//dust.setValue(Env.ZERO);
			return;
		}
		*/
		
		BigDecimal dustPer = (BigDecimal)dust.getValue();
		
		
		
		if(dustPer.compareTo(new BigDecimal(100.00)) == 1)
		{
			FDialog.error(m_WindowNo, form, "Error","Excess Dust Should Not Be Greater Than Hundred");
			dust.setValue(Env.ZERO);
			return;
		}
		
		if(dustPer.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Excess Dust Should Be Greater Than Zero");
			dust.setValue(Env.ZERO);
			dust_qty.setValue(Env.ZERO);
			//return;
		}
		else
		{
			BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
			BigDecimal dustQty = (maizeWght.multiply(dustPer)).divide(new BigDecimal(100.00));
			dust_qty.setValue(dustQty);	
			
		}
		
			
		
		totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
				.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
				.add((BigDecimal)other_qty.getValue());
		total_deductn.setValue(totalDeduction);
		rcvedKG = (BigDecimal)rcvKg.getValue();
		if(rcvedKG.compareTo(Env.ZERO)==1)
		{
			if(rcvedKG.compareTo(totalDeduction)==1)
			{
				BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
				net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
				if(bagsWght.compareTo(Env.ZERO)==1)
				{
					createMR.setVisible(true);
				}
			}
			
			
		}
		
	
		
	}
	
	public void getBrokenQty()
	{

		if(rcvedKG.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
			//broken.setValue(Env.ZERO);
			return;
		}
		
		/*
		if(bagsWght.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Please Enter Number Of Bags Received.");
			//broken.setValue(Env.ZERO);
			return;
		}
		*/
		
		BigDecimal brokenPer = (BigDecimal)broken.getValue();
		
		
		
		if(brokenPer.compareTo(new BigDecimal(100.00)) == 1)
		{
			FDialog.error(m_WindowNo, form, "Error","Excess Broken Should Not Be Greater Than Hundred");
			broken.setValue(Env.ZERO);
			return;
		}
		
		if(brokenPer.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Excess Broken Should Be Greater Than Zero");
			broken.setValue(Env.ZERO);
			broken_qty.setValue(Env.ZERO);
			//return;
		}
		else
		{
			BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
			BigDecimal brokenQty = (maizeWght.multiply(brokenPer)).divide(new BigDecimal(100.00));
			broken_qty.setValue(brokenQty);	
			
		}
		
		
			
		
		totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
				.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
				.add((BigDecimal)other_qty.getValue());
		total_deductn.setValue(totalDeduction);
		
		rcvedKG = (BigDecimal)rcvKg.getValue();
		if(rcvedKG.compareTo(Env.ZERO)==1)
		{
			if(rcvedKG.compareTo(totalDeduction)==1)
			{
				BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
				net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
				if(bagsWght.compareTo(Env.ZERO)==1)
				{
					createMR.setVisible(true);
				}
			}
			
			
		}
		
	
		
	}
	
	public String getInvoiceDocNo(int M_InOut_ID ,String TrxName)
	{
		String docNo = null;
		String sql = " SELECT documentno,inv.C_Invoice_ID"
				+ " FROM C_Invoice inv"
				+ " Join C_InvoiceLine invl on (inv.c_invoice_id = invl.c_invoice_id)"
				+ " WHERE invl.m_inoutline_id = "
				+ " ( select M_InoutLine_ID from M_InoutLine WHERE M_InOut_ID = "+M_InOut_ID
				+ " )" ;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, TrxName);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				docNo = rs.getString(1);
				C_Invoice_ID = rs.getInt(2);
			}
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql, e);
			return e.getLocalizedMessage();
		}
		finally
		{
			DB.close(rs, pstmt);
		}
		return docNo;
	}
	
	
	public void getFungusQty()
	{

		if(rcvedKG.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
			//fungus.setValue(Env.ZERO);
			return;
		}
		
		/*
		if(bagsWght.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Number Of Bags Received Should Be Greater Than Zero.");
			//fungus.setValue(Env.ZERO);
			return;
		}
		*/
		
		BigDecimal fungusPer = (BigDecimal)fungus.getValue();
		
		
		
		if(fungusPer.compareTo(new BigDecimal(100.00)) == 1)
		{
			FDialog.error(m_WindowNo, form, "Error","Excess Fungus Should Not Be Greater Than Hundred");
			fungus.setValue(Env.ZERO);
			return;
		}
		
		if(fungusPer.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Excess Fungus Should Be Greater Than Zero");
			fungus.setValue(Env.ZERO);
			fungus_qty.setValue(Env.ZERO);
			//return;
		}
		else
		{
			BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
			BigDecimal fungusQty = (maizeWght.multiply(fungusPer)).divide(new BigDecimal(100.00));
			fungus_qty.setValue(fungusQty);	
			
		}
			
		
		totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
				.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
				.add((BigDecimal)other_qty.getValue());
		total_deductn.setValue(totalDeduction);
		
		rcvedKG = (BigDecimal)rcvKg.getValue();
		if(rcvedKG.compareTo(Env.ZERO)==1)
		{
			if(rcvedKG.compareTo(totalDeduction)==1)
			{
				BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
				net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
				if(bagsWght.compareTo(Env.ZERO)==1)
				{
					createMR.setVisible(true);
				}
			}
			
			
		}
		
	
		
	}
	
	public void getOtherQty()
	{

		if(rcvedKG.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Please At First Enter Net Weight As Per Truck Scale Slip.");
			//other.setValue(Env.ZERO);
			return;
		}
		
		if(bagsWght.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Number Of Bags Received Should Be Greater Than Zero.");
			//other.setValue(Env.ZERO);
			return;
		}
		
		BigDecimal otherPer = (BigDecimal)other.getValue();
		
		
		
		if(otherPer.compareTo(new BigDecimal(100.00)) == 1)
		{
			FDialog.error(m_WindowNo, form, "Error","Other Percentage Should Not Be Greater Than Hundred");
			other.setValue(Env.ZERO);
			return;
		}
		
		if(otherPer.compareTo(Env.ZERO) != 1)
		{
			//FDialog.error(m_WindowNo, this, "Error","Other Percentage Should Be Greater Than Zero");
			other.setValue(Env.ZERO);
			other_qty.setValue(Env.ZERO);
			//return;
		}
		else
		{
			BigDecimal maizeWght = rcvedKG.subtract(bagsWght);
			BigDecimal otherQty = (maizeWght.multiply(otherPer)).divide(new BigDecimal(100.00));
			other_qty.setValue(otherQty);		
		}
		
		
		
		totalDeduction = ((((bagsWght.add((BigDecimal)moisture_qty.getValue())).add((BigDecimal)dust_qty.getValue()))
						.add((BigDecimal)broken_qty.getValue())).add((BigDecimal)fungus_qty.getValue()))
						.add((BigDecimal)other_qty.getValue());
		total_deductn.setValue(totalDeduction);
		
		rcvedKG = (BigDecimal)rcvKg.getValue();
		if(rcvedKG.compareTo(Env.ZERO)==1)
		{
			if(rcvedKG.compareTo(totalDeduction)==1)
			{
				BigDecimal netRcved = rcvedKG.subtract(totalDeduction);
				net_rcv.setValue(netRcved.setScale(2,BigDecimal.ROUND_HALF_UP));
				if(bagsWght.compareTo(Env.ZERO)==1)
				{
					createMR.setVisible(true);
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
	
	//private final String URL = "jdbc:postgresql://172.16.253.241:5435/sms_29jan2020"; 
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; 
	public int sendConfirmationSMS() throws SQLException
	{
		
		String mobile_number=" ";
		String type="INFO";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String poNo="";
		String truckNo = "";
		String challanNo = "";
		
		
		
		MOrder mOrder =new MOrder(Env.getCtx(),C_Order_ID,null);
		X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),T_MPF_Registration_ID,get_TrxName());
		
		
		poNo = mOrder.getDocumentNo();
		
		StringBuffer sql1 = new StringBuffer("");
		sql1 = new StringBuffer("");
		sql1.append("SELECT bpl.Phone " +
		" FROM " +
		" C_BPartner_Location bpl " +
		" WHERE bpl.C_BPartner_ID=" +mOrder.getC_BPartner_ID()+
		" AND bpl.IsActive='Y' AND bpl.Phone IS NOT NULL AND bpl.Phone LIKE '+8801%' AND char_length(bpl.Phone) = 14 " +
		" AND bpl.AD_Client_ID = "+AD_Client_ID+" order by C_BPartner_Location_ID desc");
		
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next ())
				{
					mobile_number = rs.getString(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql1.toString(), e);
		}
		if(mobile_number.length()!=14){
			return 0;
		}

		//String sms_text= "Your Cheque is ready. Total Amount : " +getTotal;
		String sms_text= "PO-" +poNo+ ", Truck-" + mpf.getTruck_No() +
		" ,Challan-" + mpf.getChallan_No()  + ",T.Bags-" + mpf.getChallan_Bags()+ 
		" ,RCVBags-" + mpf.getreceived_bags() +
		" ,GWt-" + mpf.getnet_weight() + ",NetWt-" + mpf.getNet_Rcved() +
		" ,T.Fare-" +
		" ,L/UCost(Reject)-"+ mpf.getloading_cost()+
		" ,BagDeduct-" + mpf.getBags_Weight();
				  
		java.sql.Connection myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere");
		int table_ID=-1;
		int totalInsertno=-1;
		java.sql.Connection conn = null;
		java.sql.Statement st = null;
		try
		{
			String sql = "SELECT nextval('outbox_id_seq')";
			
			java.sql.Statement stmt = myRemote.createStatement();
			java.sql.ResultSet rset = stmt.executeQuery(sql);
			while(rset.next())
			{
				table_ID = rset.getInt(1);	
			}
			stmt=null;
			rset=null;
			Timestamp dateTrx =Env.getContextAsDate(Env.getCtx(), "#Date");
			if(myRemote != null) {
				st = myRemote.createStatement();
				sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\") " +
						"VALUES ("+table_ID+",'"+mobile_number+"','"+sms_text+"',TO_DATE('"+dateTrx+"','YYYY-MM-DD'),'"+type+"')";
				if(st != null)
					totalInsertno = st.executeUpdate(sql); 
			}
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		
		return totalInsertno;
	}
	
	public int createAttributeset(MProduct bproduct,Timestamp DateTrx, String trxname) {

        MAttributeSet mAttributeSet = bproduct.getAttributeSet();
        int M_AttributeSetInstance_ID = 0;
        MAttributeSetInstance new_mAttributeSetInstance = new MAttributeSetInstance(Env.getCtx(),
                M_AttributeSetInstance_ID, trxname);
        if (M_AttributeSetInstance_ID == 0 && mAttributeSet != null) {

            if (mAttributeSet.isGuaranteeDate()) {
                String desc = "MPF" +"_" + DateTrx.toString().substring(0, 11);

                MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, trxname);
                mAttributeSetInstance1.setDescription(desc);
                mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
                mAttributeSetInstance1.setGuaranteeDate(DateTrx);
                mAttributeSetInstance1.save();
                M_AttributeSetInstance_ID = mAttributeSetInstance1.getM_AttributeSetInstance_ID();

            } else {
              //  isCommit = false;
                info = info + "<font color=red>Error :AttributeSet: " + get_TrxName()
                        + " isGuaranteeDate should be mandatory in AttributeSet</font>";
            }
        }
        return M_AttributeSetInstance_ID;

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