package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.sysnova.model.MChallan;
import org.sysnova.model.MInvoiceLineExt;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MQuery;
import org.compiere.model.MUser;
import org.sysnova.model.X_T_Bill_Checking;
import org.sysnova.model.X_T_Challan;
import org.sysnova.model.X_T_ChallanLine;
import org.sysnova.model.X_T_ChallanLine_InvoiceLine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Html;
import org.zkoss.zul.Radio;

public class WChallanPreparationForm implements IFormController, EventListener<Event>, ValueChangeListener
{
	private static final long serialVersionUID = 1L;

	/** Optional Transaction */
	private String m_trxName = null;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();
	
	private static CLogger log = CLogger.getCLogger(WChallanPreparationForm.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpbillInfo = new Groupbox();
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	
	private Label challanTypelbl = new Label("Challan Type");
	private Listbox challanTypeField = new Listbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Listbox orgListBox = new Listbox();
	
	private Label binLabel = new Label();
	private Listbox binListBox = new Listbox();
	
	
	private Label taxSectionLabel = new Label("TDS Section");
	private Listbox taxSectionField = new Listbox();
	
	private Label tdsNameLabel = new Label("TDS Name");
	private Listbox tdsNameField = new Listbox();
	
	private Label dateFromLabel = new Label("Date From");
	private WDateEditor dateFromField = new WDateEditor();
	
	private Label dateToLabel = new Label("Date To");
	private WDateEditor dateToField = new WDateEditor();
	
	private Label bPLabel = new Label("Business Partner");
	private WSearchEditor bpartnerSearch = null;
	
	private Label forwardToLabel = new Label("Forward To");
	private Listbox forwardToField = new Listbox();
	
	private Label challanLabel = new Label("Challan");
	private Listbox challanField = new Listbox();
	
	int taxSectionID = 0;
	String taxLawName = null;
	String tdsName = null;
	int AD_Org_ID = 0;
	
	int binNumber = 0;
	String binName = null;
	
	Timestamp DateFrom;
	Timestamp DateTo;
	
	Row issueProductRow = null;
	Row issueProductColRow = null;
	
	Grid issueProductLayout = new Grid();
	Rows issueProductRows = issueProductLayout.newRows();
	
	private Label poLabel = new Label("PO");
	private Label poField= new Label();
	
	private Label billLabel = new Label("Bill Doc");
	private Label billField= new Label();
	
	private Label invLabel = new Label("Invoice");
	private Label invField= new Label();
	
	private ArrayList m_selectionList = new ArrayList();
	
	ArrayList tdsList = new ArrayList();
	
	Checkbox cb = new Checkbox();
	Checkbox cb_1 = new Checkbox();
	
	int challanTypeID = 0;
	int C_BPartner_ID = 0;
	int AD_User_ID=0;
	
	BigDecimal totalTaxAmt = Env.ZERO;
	int forwardTo_ID = 0;
	
	int C_DocType_ID=0;
	
	private ArrayList labelList = new ArrayList();
	
	HashMap vendorWiseMap = new HashMap();
	
	int SaveT_Challan_ID=0;
	
	Panel billPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productColRow = null;
	
	private Label lHistory = new Label("Comment");
	private Textbox fHistory = new Textbox();
	
	private Label answerLabel = new Label("VDS Description");
	private Listbox answerField= new Listbox();
	int vatDescID = 0;
	int voidID = 0;
	
	private Label optionLabel = new Label("Status");
	private Listbox optionField= new Listbox();
	
	
	public WChallanPreparationForm() 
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
	
	private void dynParameter() throws Exception 
	{
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerSearch.addValueChangeListener(this);

	}
	
	private void createSelectionPanel() 
	{
		Caption caption = new Caption("Search Parameters");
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
		row1.appendCellChild(challanTypelbl,2);
		row1.appendCellChild(challanTypeField,2);
		challanTypelbl.setStyle("font-weight:bold");
		challanTypeField.setRows(1);
		challanTypeField.setMold("select");
		challanTypeField.setStyle("width:98%");
		KeyNamePair[] supplierChallanPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "VDS Excluded"));
		list.add(new KeyNamePair(2, "VDS Included"));
		list.add(new KeyNamePair(3, "TDS Excluded"));
		list.add(new KeyNamePair(4, "TDS Included"));
		
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        supplierChallanPair=retValue;

		for (int i = 0; i < supplierChallanPair.length; i++)
		{
			challanTypeField.appendItem(supplierChallanPair[i].getName(), supplierChallanPair[i]);
		}
		challanTypeField.addActionListener(this);
		//challanTypeField.setStyle("width:130px;height:16px;font-size: 15px;font-weight: bold;color:blue");

		orgLabel.setValue("Organization");
		row1.appendCellChild(orgLabel,2);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgListBox,6);
		orgListBox.setRows(1);
		orgListBox.setMold("select");
		orgListBox.setStyle("width:98%");
		orgListBox.addActionListener(this);
		KeyNamePair[] orgListKeyNamePair = getOrgList();
		for (int i = 0; i < orgListKeyNamePair.length; i++)
		{
			orgListBox.appendItem(orgListKeyNamePair[i].getName(), orgListKeyNamePair[i]);
		}
		
		
		binLabel.setValue("BIN");
		row1.appendCellChild(binLabel,1);
		binLabel.setStyle("font-weight:bold");
		row1.appendCellChild(binListBox,6);
		binListBox.setRows(1);
		binListBox.setMold("select");
		binListBox.setStyle("width:98%");
		binListBox.addActionListener(this);
		KeyNamePair[] binListKeyNamePair = getBINList();
		for (int i = 0; i < binListKeyNamePair.length; i++)
		{
			binListBox.appendItem(binListKeyNamePair[i].getName(), binListKeyNamePair[i]);
		}
		
		row1.appendCellChild(bPLabel,2);
		bPLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpartnerSearch.getComponent(),4);

		row1 = rows.newRow();
		
		row1.appendCellChild(taxSectionLabel,1);
		row1.appendCellChild(taxSectionField,3);
		taxSectionLabel.setStyle("font-weight:bold");
		taxSectionField.setRows(1);
		taxSectionField.setMold("select");
		taxSectionField.setStyle("width:140px");
		taxSectionField.addActionListener(this);
		KeyNamePair[] taxSectionKeyNamePair = getTaxSection();
		for (int i = 0; i < taxSectionKeyNamePair.length; i++)
		{
			taxSectionField.appendItem(taxSectionKeyNamePair[i].getName(), taxSectionKeyNamePair[i]);
		}
		
		
		
		row1.appendCellChild(tdsNameLabel,1);
		row1.appendCellChild(tdsNameField,4);
		tdsNameField.setRows(1);
		tdsNameField.setMold("select");
		tdsNameField.setStyle("width:200px");
		tdsNameField.addActionListener(this);
		KeyNamePair[] tdsSectionKeyNamePair = getTDSName("");
		for (int i = 0; i < tdsSectionKeyNamePair.length; i++)
		{
			tdsNameField.appendItem(tdsSectionKeyNamePair[i].getName(), tdsSectionKeyNamePair[i]);
		}
		tdsNameLabel.setStyle("font-weight:bold");
		
		row1.appendCellChild(dateFromLabel,1);
		dateFromLabel.setStyle("font-weight:bold");
		row1.appendCellChild(dateFromField.getComponent(),3);
		dateFromField.addValueChangeListener(this);
		
		row1.appendCellChild(dateToLabel,1);
		dateToLabel.setStyle("font-weight:bold");
		row1.appendCellChild(dateToField.getComponent(),3);
		dateToField.addValueChangeListener(this);
		
		row1.appendCellChild(challanLabel,2);
		challanLabel.setStyle("font-weight:bold");
		row1.appendCellChild(challanField,2);
		challanField.setRows(1);
		challanField.setMold("select");
		challanField.setStyle("width:80px");
		challanField.addActionListener(this);
		
		
		
		row1.appendCellChild(forwardToLabel,2);
		forwardToLabel.setStyle("font-weight:bold");
		row1.appendCellChild(forwardToField,2);
		forwardToField.setRows(1);
		forwardToField.setMold("select");
		forwardToField.setStyle("width:100px");
		forwardToField.addActionListener(this);
		
		
		addProductLines();
		
		
		/**add history **/
		
		Caption title = new Caption("Other Information");
		grpbillInfo.getChildren().clear();
		grpbillInfo.appendChild(title);

		grpbillInfo.appendChild(billPanel);
		billPanel.setStyle("height:98%; width:100%; overflow:auto");
		billPanel.appendChild(productLayout);
		
		productColRow = productRows.newRow();
		productColRow.setStyle("background:#F5F5F5");
 		
		productColRow.appendCellChild(lHistory,1);
		productColRow.appendCellChild(fHistory,6);
		lHistory.setStyle("font-weight:bold");
		
		//fHistory.setContent ("<div style='width: 100%; height: 30px;overflow:auto; border: 1px solid #7F9DB9;'></div>");
		fHistory.setStyle("width: 100%;overflow:auto");
		
		
		productColRow = productRows.newRow();
		productColRow.appendCellChild(answerLabel,1);
		answerLabel.setStyle("font-weight:bold");

		productColRow.appendCellChild(answerField,2);
		answerField.setRows(1);
		answerField.setMold("select");
		ArrayList<KeyNamePair> alist = new ArrayList<KeyNamePair>();
		alist.add (new KeyNamePair(-1, "-Select-"));
		alist.add(new KeyNamePair(1, "Vat Deduction at Source from Supplier/ Service"));
		alist.add(new KeyNamePair(2, "Vat on Audit Fee"));
		alist.add(new KeyNamePair(3, "Vat on Consultancy Fee"));
		alist.add(new KeyNamePair(4, "Vat on House Rent"));
		alist.add(new KeyNamePair(5, "Vat on Legal Fee"));
		alist.add(new KeyNamePair(6, "Vat on Sales"));
		alist.add(new KeyNamePair(7, "Supplementary Duty on Sales"));
        KeyNamePair[] vdsValue = new KeyNamePair[alist.size()];
        alist.toArray(vdsValue);
		KeyNamePair[] answerKeyNamePair = vdsValue;

		for (int i = 0; i < answerKeyNamePair.length; i++)
		{
			answerField.appendItem(answerKeyNamePair[i].getName(), answerKeyNamePair[i]);
		}
		answerField.addActionListener(this);
		answerField.setWidth("300px");
		
		
		
		
		productColRow.appendCellChild(optionLabel,1);
		optionLabel.setStyle("font-weight:bold");
		optionField.setRows(1);
		optionField.setMold("select");
		ArrayList<KeyNamePair> oplist = new ArrayList<KeyNamePair>();
		oplist.add (new KeyNamePair(-1, "-Select-"));
		oplist.add(new KeyNamePair(1, "Void"));
		
        KeyNamePair[] opValue = new KeyNamePair[oplist.size()];
        oplist.toArray(opValue);
		KeyNamePair[] optnKeyNamePair = opValue;
		productColRow.appendCellChild(optionField,3);
		for (int i = 0; i < optnKeyNamePair.length; i++)
		{
			optionField.appendItem(optnKeyNamePair[i].getName(), optnKeyNamePair[i]);
		}
		optionField.addActionListener(this);
		optionField.setWidth("75px");
		optionField.setEnabled(false);
		
		
		grpSelectionPanel.appendChild(caption);
		confirmPanel.setEnabled("Ok", true);
		
	}
	
	private void createMainPanel() 
	{
		grpSelectionPanel.setStyle("height:20%;width:100%; position:absolute; left:0%; top:0%; background:#FAF0E6;overflow:auto");
		form.appendChild(grpSelectionPanel);
		
		grpSelectProd.setStyle("height:50%; width:100%; position:absolute;left:0%; top:21%;background:#F0FFF0 ;overflow:auto");
		form.appendChild(grpSelectProd);
		grpSelectProd.setVisible(true);
		
		grpbillInfo.setStyle("height:20%; width:100%; top:70%; position:absolute; background:#FAF0E6; overflow:auto");
		form.appendChild(grpbillInfo);
		
		confirmPanel.setStyle("height:3%; width:15%;position:absolute; left:86%;top:92%; overflow:auto");
		form.appendChild(confirmPanel);
		confirmPanel.setEnabled("Ok", true);
	}

	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		if (value == null) {
			AD_Org_ID = 0;
		} 
		else {
			
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
					addProductLines();
					if(AD_Org_ID > 0)
					{
						challanField.removeAllItems();
						KeyNamePair[] challanFieldKeyNamePair = getChallanList();
						
						for (int i = 0; i < challanFieldKeyNamePair.length; i++)
						{
							challanField.appendItem(challanFieldKeyNamePair[i].getName(), challanFieldKeyNamePair[i]);
						}
					}
					
					if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
					{
						//addProductLines();
						
						challanField.setEnabled(false);
						SaveT_Challan_ID = 0;
						if(tdsList.size() > 0)
							tdsList.clear();
						if(labelList.size() > 0)
							labelList.clear();
						
						tdsList = getTDSList();
						if (tdsList != null && tdsList.size() > 0) 
						{
							
							for (int i = 0; i < tdsList.size(); i++) 
							{
								Vector productLine = (Vector) tdsList.get(i);
								addDisplay(productLine,i);
							}
							if(totalTaxAmt.compareTo(Env.ZERO) == 1)
							{
								forwardTo_ID=0;
								forwardToField.removeAllItems();
								KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

								for (int i = 0; i < forwardToPair.length; i++)
								{
									forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
									
								}
							}
							
							
						}
						
					}
					
				} else {
					AD_Org_ID = 0;
				}
			}
			else if(((String) name).equals("C_BPartner_ID"))
			{
				if(source == bpartnerSearch) 
				{
					C_BPartner_ID = ((Integer) value).intValue();
					//if(C_BPartner_ID > 0)
					//{
						addProductLines();
						if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
						{
							//addProductLines();
							challanField.setEnabled(false);
							SaveT_Challan_ID = 0;
							if(tdsList.size() > 0)
								tdsList.clear();
							if(labelList.size() > 0)
								labelList.clear();
							tdsList = getTDSList();
							if (tdsList != null && tdsList.size() > 0) 
							{
								
								for (int i = 0; i < tdsList.size(); i++) 
								{
									Vector productLine = (Vector) tdsList.get(i);
									addDisplay(productLine,i);
								}
								if(totalTaxAmt.compareTo(Env.ZERO) == 1)
								{
									forwardTo_ID=0;
									forwardToField.removeAllItems();
									KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

									for (int i = 0; i < forwardToPair.length; i++)
									{
										forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
										
									}
								}
								
							}
							
						}
					//}
				}
				
			}
			else if(((String) name).equals("Date"))
			{
				DateFrom = (Timestamp) dateFromField.getValue();
				DateTo = (Timestamp) dateToField.getValue();
				addProductLines();
				if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
				{
					//addProductLines();
					challanField.setEnabled(false);
					SaveT_Challan_ID = 0;
					if(tdsList.size() > 0)
						tdsList.clear();
					if(labelList.size() > 0)
						labelList.clear();
					tdsList = getTDSList();
					if (tdsList != null && tdsList.size() > 0) 
					{
						
						for (int i = 0; i < tdsList.size(); i++) 
						{
							Vector productLine = (Vector) tdsList.get(i);
							addDisplay(productLine,i);
						}
						if(totalTaxAmt.compareTo(Env.ZERO) == 1)
						{
							forwardTo_ID=0;
							forwardToField.removeAllItems();
							KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

							for (int i = 0; i < forwardToPair.length; i++)
							{
								forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
								
							}
						}
						
					}
					
				}
				
			}
			
		}
		
	}
	
	private void addExistDisplay(Vector productLine, int i )
	{
		issueProductColRow =  issueProductRows.newRow();
		
		boolean selected = true;
		cb_1 = new Checkbox();
		cb_1.setSelected(false);
		cb_1.setEnabled(true);
		cb_1.addActionListener(this);
		m_selectionList.add(cb_1);
		issueProductColRow.appendCellChild(cb_1, 1);
		
		Label label = new Label(productLine.get(11)+"");
		issueProductColRow.appendCellChild(label, 1);
		
		
		billField = new Label(productLine.get(2)+"");
		issueProductColRow.appendCellChild(billField, 1);
		billField.addEventListener(Events.ON_CLICK, this);
		billField.setStyle("cursor: pointer; text-decoration: underline");
		labelList.add(billField);
		
		
		if(productLine.get(3) != null)
			poField = new Label(productLine.get(3)+"");
		else
			poField = new Label("");
		
		issueProductColRow.appendCellChild(poField, 1);
		
		
		
		invField = new Label(productLine.get(12)+"");
		issueProductColRow.appendCellChild(invField, 1);
		
		
		
		int T_Bill_Checking_ID =  (int) productLine.get(13);
		X_T_Bill_Checking checking = new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID, null);
		MOrg org = new MOrg(Env.getCtx(), checking.getAD_Org_ID(), null);
		label = new Label(org.getName()+"");
		issueProductColRow.appendCellChild(label, 1);
		
		
		
		label = new Label(productLine.get(6)+"");
		issueProductColRow.appendCellChild(label, 1);
		
		label = new Label(productLine.get(7)+"");
		issueProductColRow.appendCellChild(label, 1);
		
		
		if (challanTypeID == 3 || challanTypeID == 4)
		{
		if(productLine.get(0) != null)
			label = new Label(productLine.get(0)+"");
		else
			label = new Label("");
		issueProductColRow.appendCellChild(label, 1);
		
		
		if(productLine.get(1) != null)
			label = new Label(productLine.get(1)+"");
		else
			label = new Label("");
		issueProductColRow.appendCellChild(label, 1);
		}
		else if (challanTypeID == 1 || challanTypeID == 2)
		{
			label = new Label(productLine.get(15)+"");
			issueProductColRow.appendCellChild(label.rightAlign(), 1);
			
			
		}
		
		label = new Label("");

		WNumberEditor billEditor = new WNumberEditor();
		billEditor.setValue(productLine.get(9));
		billEditor.setReadWrite(false);
		issueProductColRow.appendCellChild(billEditor.getComponent(), 1);
		
		
		WNumberEditor taxEditor = new WNumberEditor();
		taxEditor.setValue(productLine.get(8));
		issueProductColRow.appendCellChild(taxEditor.getComponent(), 1);
		totalTaxAmt = totalTaxAmt.add(((BigDecimal)productLine.get(8)));
		
		label = new Label(productLine.get(10)+"");
		issueProductColRow.appendCellChild(label, 1);

	}
	
	private void addDisplay(Vector productLine, int i )
	{
		issueProductColRow =  issueProductRows.newRow();
		
		boolean selected = true;
		cb_1 = new Checkbox();
		cb_1.setSelected(false);
		cb_1.setEnabled(true);
		cb_1.addActionListener(this);
		m_selectionList.add(cb_1);
		issueProductColRow.appendCellChild(cb_1, 1);
		
		Label label = new Label(productLine.get(11)+"");
		issueProductColRow.appendCellChild(label, 1);
		
		
		billField = new Label(productLine.get(2)+"");
		issueProductColRow.appendCellChild(billField, 1);
		billField.addEventListener(Events.ON_CLICK, this);
		billField.setStyle("cursor: pointer; text-decoration: underline");
		labelList.add(billField);
		
		
		if(productLine.get(3) != null)
			poField = new Label(productLine.get(3)+"");
		else
			poField = new Label("");
		
		issueProductColRow.appendCellChild(poField, 1);
		
		
		
		invField = new Label(productLine.get(12)+"");
		issueProductColRow.appendCellChild(invField, 1);
		
		
		
		int T_Bill_Checking_ID =  (int) productLine.get(13);
		X_T_Bill_Checking checking = new X_T_Bill_Checking(Env.getCtx(),T_Bill_Checking_ID, null);
		MOrg org = new MOrg(Env.getCtx(), checking.getAD_Org_ID(), null);
		label = new Label(org.getName()+"");
		issueProductColRow.appendCellChild(label, 1);
		
		
		
		label = new Label(productLine.get(6)+"");
		issueProductColRow.appendCellChild(label, 1);
		
		label = new Label(productLine.get(7)+"");
		issueProductColRow.appendCellChild(label, 1);
		
		
		if (challanTypeID == 3 || challanTypeID == 4)
		{
		if(productLine.get(0) != null)
			label = new Label(productLine.get(0)+"");
		else
			label = new Label("");
		issueProductColRow.appendCellChild(label, 1);
		
		
		if(productLine.get(1) != null)
			label = new Label(productLine.get(1)+"");
		else
			label = new Label("");
		issueProductColRow.appendCellChild(label, 1);
		}
		else if (challanTypeID == 1 || challanTypeID == 2)
		{
			if(productLine.get(15) != null)
			{
				label = new Label(productLine.get(15)+"");
				
			}
			else
			{
				label = new Label("");
			}
			
			issueProductColRow.appendCellChild(label.rightAlign(), 1);
		}
		
		label = new Label("");

		WNumberEditor billEditor = new WNumberEditor();
		billEditor.setValue(productLine.get(9));
		//billEditor.setReadWrite(false);
		issueProductColRow.appendCellChild(billEditor.getComponent(), 1);
		
		
		WNumberEditor taxEditor = new WNumberEditor();
		taxEditor.setValue(productLine.get(8));
		issueProductColRow.appendCellChild(taxEditor.getComponent(), 1);
		totalTaxAmt = totalTaxAmt.add(((BigDecimal)productLine.get(8)));
		
		label = new Label(productLine.get(10)+"");
		issueProductColRow.appendCellChild(label, 1);

	}

	@Override
	public void onEvent(Event e) throws Exception {
		// TODO Auto-generated method stub
		log.config(e.getName());
		Object source = e.getTarget();
		if(source == taxSectionField)
		{
			taxSectionID = 0;
			taxLawName = null;
			ListItem listitemproduct = taxSectionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getName();
				taxLawName = productFieldvalue.toString();
				taxSectionID=Integer.valueOf( productFieldKeyNamePair.getKey()+"").intValue();
				
				if(taxLawName != null)
				{
					tdsNameField.removeAllItems();
					KeyNamePair[] tdsSectionKeyNamePair = getTDSName(taxLawName);
					for (int i = 0; i < tdsSectionKeyNamePair.length; i++)
					{
						tdsNameField.appendItem(tdsSectionKeyNamePair[i].getName(), tdsSectionKeyNamePair[i]);
					}
					
				}
				addProductLines();
				if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
				{
					//addProductLines();
					challanField.setEnabled(false);
					SaveT_Challan_ID = 0;
					if(tdsList.size() > 0)
						tdsList.clear();
					if(labelList.size() > 0)
						labelList.clear();
					tdsList = getTDSList();
					if (tdsList != null && tdsList.size() > 0) 
					{
						
						for (int i = 0; i < tdsList.size(); i++) 
						{
							Vector productLine = (Vector) tdsList.get(i);
							addDisplay(productLine,i);
						}
						if(totalTaxAmt.compareTo(Env.ZERO) == 1)
						{
							forwardTo_ID=0;
							forwardToField.removeAllItems();
							KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

							for (int i = 0; i < forwardToPair.length; i++)
							{
								forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
								
							}
						}
					}
					
				}
				
			}
		}
		else if (source == answerField){
			vatDescID=0;		
			ListItem listitemproduct = answerField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				vatDescID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
		}
		else if (source == optionField){
			voidID=0;		
			ListItem listitemproduct = optionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				voidID=Integer.valueOf( productFieldvalue+"").intValue();
			}	
		}
		else if(source == poLabel){ //poButton
			/*
			if(C_Order_ID > 0){
				MQuery query = new MQuery("C_Order");
				query.addRestriction("C_Order_ID", MQuery.EQUAL, C_Order_ID);
				query.setRecordCount(1);
				int AD_WindowNo =getAD_Window_ID("C_Order", false);
				AEnv.zoom (AD_WindowNo, query);
			}
			*/
		}
		else if (source instanceof Label)
		{
			for (int i = 0; i < labelList.size(); i++)
			{
				if(source == (Label)labelList.get(i))
				{
					Vector productLine = (Vector) tdsList.get(i);
					int billCheckingID = (int)productLine.get(13);
					if(billCheckingID > 0){
						MQuery query = new MQuery("T_Bill_Checking");
						query.addRestriction("T_Bill_Checking_ID", MQuery.EQUAL, billCheckingID);
						query.setRecordCount(1);
						int AD_WindowNo =getAD_Window_ID("T_Bill_Checking", false);
						AEnv.zoom (AD_WindowNo, query);
					}
				}
				
			}
			
			
		}
		else if(source == forwardToField)
		{

			forwardTo_ID=0;								
			ListItem listitemproduct = forwardToField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				forwardTo_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		
			
		}
		else if(source == tdsNameField)
		{
			tdsName = null;
			ListItem listitemproduct = tdsNameField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getName();
				tdsName = productFieldvalue.toString();
				addProductLines();
				if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
				{
					//addProductLines();
					challanField.setEnabled(false);
					SaveT_Challan_ID = 0;
					if(tdsList.size() > 0)
						tdsList.clear();
					if(labelList.size() > 0)
						labelList.clear();
					tdsList = getTDSList();
					if (tdsList != null && tdsList.size() > 0) 
					{
						
						for (int i = 0; i < tdsList.size(); i++) 
						{
							Vector productLine = (Vector) tdsList.get(i);
							addDisplay(productLine,i);
						}
						
						if(totalTaxAmt.compareTo(Env.ZERO) == 1)
						{
							forwardTo_ID=0;
							forwardToField.removeAllItems();
							KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

							for (int i = 0; i < forwardToPair.length; i++)
							{
								forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
								
							}
						}
						
					}
					
				}
			}
		}
		else if(source == challanTypeField)
		{
			challanTypeID = 0;
			ListItem listitemproduct = challanTypeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				challanTypeID=Integer.valueOf( productFieldKeyNamePair.getKey()+"").intValue();
				if(challanTypeID == 1 || challanTypeID == 2)
				{
					taxSectionField.setEnabled(false);
					tdsNameField.setEnabled(false);
					taxSectionField.setValue(null);
					tdsNameField.setValue(null);
					binListBox.setEnabled(true);
					answerField.setEnabled(true);
				
				}
				else if(challanTypeID == 3 || challanTypeID == 4)
				{
					taxSectionField.setEnabled(true);
					tdsNameField.setEnabled(true);
					binListBox.setEnabled(false);
					answerField.setEnabled(false);
				}
				else
				{
					taxSectionField.setEnabled(true);
					tdsNameField.setEnabled(true);
					taxSectionField.setValue(null);
					tdsNameField.setValue(null);
					answerField.setValue(null);
				}
				addProductLines();
				//if(AD_Org_ID > 0)
				//{
					challanField.removeAllItems();
					KeyNamePair[] challanFieldKeyNamePair = getChallanList();
					
					for (int i = 0; i < challanFieldKeyNamePair.length; i++)
					{
						challanField.appendItem(challanFieldKeyNamePair[i].getName(), challanFieldKeyNamePair[i]);
					}
				//}
				
				if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
				{
					challanField.setEnabled(false);
					SaveT_Challan_ID = 0;
					if(tdsList.size() > 0)
						tdsList.clear();
					if(labelList.size() > 0)
						labelList.clear();
					tdsList = getTDSList();
					if (tdsList != null && tdsList.size() > 0) 
					{
						
						for (int i = 0; i < tdsList.size(); i++) 
						{
							Vector productLine = (Vector) tdsList.get(i);
							addDisplay(productLine,i);
						}
						if(totalTaxAmt.compareTo(Env.ZERO) == 1)
						{
							forwardTo_ID=0;
							forwardToField.removeAllItems();
							KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

							for (int i = 0; i < forwardToPair.length; i++)
							{
								forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
								
							}
						}
						
					}
					
				}
			}
			
		}
		else if(source == binListBox)
		{
			binNumber = 0;
			binName = null;
			ListItem listitemproduct = binListBox.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				binNumber=Integer.valueOf( productFieldKeyNamePair.getKey()+"").intValue();
				//AD_Org_ID = binNumber;
				binName = productFieldKeyNamePair.getName();
			}
			addProductLines();
			if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
			{
				//addProductLines();
				challanField.setEnabled(false);
				SaveT_Challan_ID = 0;
				if(tdsList.size() > 0)
					tdsList.clear();
				if(labelList.size() > 0)
					labelList.clear();
				tdsList = getTDSList();
				if (tdsList != null && tdsList.size() > 0) 
				{
					
					for (int i = 0; i < tdsList.size(); i++) 
					{
						Vector productLine = (Vector) tdsList.get(i);
						addDisplay(productLine,i);
					}
					if(totalTaxAmt.compareTo(Env.ZERO) == 1)
					{
						forwardTo_ID=0;
						forwardToField.removeAllItems();
						KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

						for (int i = 0; i < forwardToPair.length; i++)
						{
							forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
							
						}
					}
					
				}
				
			}
			
		}
		else if(source == orgListBox)
		{
			AD_Org_ID = 0;
			ListItem listitemproduct = orgListBox.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				AD_Org_ID=Integer.valueOf( productFieldKeyNamePair.getKey()+"").intValue();
			}
			
			binListBox.removeAllItems();
			KeyNamePair[] binListKeyNamePair = getBINList();
			for (int i = 0; i < binListKeyNamePair.length; i++)
			{
				binListBox.appendItem(binListKeyNamePair[i].getName(), binListKeyNamePair[i]);
			}
			binNumber = 0;
			
			addProductLines();
			if(AD_Org_ID > 0)
			{
				challanField.removeAllItems();
				KeyNamePair[] challanFieldKeyNamePair = getChallanList();
				
				for (int i = 0; i < challanFieldKeyNamePair.length; i++)
				{
					challanField.appendItem(challanFieldKeyNamePair[i].getName(), challanFieldKeyNamePair[i]);
				}
			}
			if(DateFrom != null && DateTo != null && AD_Org_ID > 0)
			{
				
				
				challanField.setEnabled(false);
				SaveT_Challan_ID = 0;
				//addProductLines();
				if(tdsList.size() > 0)
					tdsList.clear();
				if(labelList.size() > 0)
					labelList.clear();
				tdsList = getTDSList();
				if (tdsList != null && tdsList.size() > 0) 
				{
					
					for (int i = 0; i < tdsList.size(); i++) 
					{
						Vector productLine = (Vector) tdsList.get(i);
						addDisplay(productLine,i);
					}
					
					if(totalTaxAmt.compareTo(Env.ZERO) == 1)
					{
						forwardTo_ID=0;
						forwardToField.removeAllItems();
						KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

						for (int i = 0; i < forwardToPair.length; i++)
						{
							forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
							
						}
					}
					
				}
				
			}
			
			
		}
		else if(source == challanField)
		{
			ListItem listitemproduct = challanField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				SaveT_Challan_ID = Integer.valueOf( productFieldKeyNamePair.getKey()+"").intValue();
				
				
			}
			if(SaveT_Challan_ID > 0)
			{
				if(tdsList.size() > 0)
					tdsList.clear();
				if(labelList.size() > 0)
					labelList.clear();
				
				
				
				tdsList = getTDSList();
				if (tdsList != null && tdsList.size() > 0) 
				{
					
					for (int i = 0; i < tdsList.size(); i++) 
					{
						Vector productLine = (Vector) tdsList.get(i);
						addDisplay(productLine,i);
					}
					if(totalTaxAmt.compareTo(Env.ZERO) == 1)
					{
						forwardTo_ID=0;
						forwardToField.removeAllItems();
						KeyNamePair[] forwardToPair = getForward(totalTaxAmt); 

						for (int i = 0; i < forwardToPair.length; i++)
						{
							forwardToField.appendItem(forwardToPair[i].getName(), forwardToPair[i]);
							
						}
					}
					
				}
				
				X_T_Challan challan = new X_T_Challan(Env.getCtx(), SaveT_Challan_ID, get_TrxName());
				
				answerField.setValue(challan.getVDSDesc());
				
				if(tdsList.size() > 0)
				{
					dateFromField.setReadWrite(false);
					dateToField.setReadWrite(false);
					taxSectionField.setEnabled(false);
					tdsNameField.setEnabled(false);
					binListBox.setEnabled(false);
					optionField.setEnabled(true);
					fHistory.setEnabled(true);
					answerField.setEnabled(true);
				}
				else
				{
					dateFromField.setReadWrite(true);
					dateToField.setReadWrite(true);
					taxSectionField.setEnabled(true);
					tdsNameField.setEnabled(true);
					binListBox.setEnabled(true);
					optionField.setEnabled(false);
					answerField.setEnabled(false);
				}

				
			}
			
			
		}
		else if (source instanceof Checkbox) 
		{
			if(source == cb)
			{
				if(isSelectionSelected(source))
					select_all(source);
				else
					deselect_all(source);

			}
			
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) 
		{
			isCheck();
		}
		
		
		
	}
	
	private void isCheck() 
	{
		try 
		{
			if(vendorWiseMap.size() > 0)
				vendorWiseMap.clear();
			
			getInv_DocType();
			
			/*
			if( forwardTo_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","Please Select Forward To.");
				return;
			}
			*/
			
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					
				}
			}
			
			if(!isAtLeastOneSelected )
			{
				if(SaveT_Challan_ID <= 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					return;
				}
			}
			
			if(challanTypeID <= 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Please select challan type.");
				return;
				
			}
			
			String msg1 = null;
			if((challanTypeID ==3 || challanTypeID ==4) && voidID <= 0)
			{
				if(SaveT_Challan_ID == 0)
				{
					if(taxLawName == null)
					{
						FDialog.error(m_WindowNo, form, "Error", "Please select TDS Section.");
						return;
					}
					
					if(taxLawName.length() <= 0)
					{
						FDialog.error(m_WindowNo, form, "Error", "Please select TDS Section.");
						return;
					}
				}
				
				if(C_DocType_ID == 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "No document type found named TDS Challan.");
					return;
				}
				msg1="<br><b><font size=1>Confirm TDS Challan Preparation Form.</font></b>";
				msg1=msg1 + "<br><b><font size=1>TDS Section : "+ taxLawName +"</font></b>";
		
			}
			else if((challanTypeID ==1 || challanTypeID ==2) && voidID <= 0)
			{
				
				if(vatDescID <= 0 && SaveT_Challan_ID == 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Please Select VDS Description.");
					return;
				}
				
				
				if(C_DocType_ID == 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "No document type found named VDS Challan.");
					return;
				}
				msg1="<br><b><font size=1>Confirm VDS Challan Preparation Form.</font></b>";
				msg1=msg1 + "<br><b><font size=1>BIN : "+ binName +"</font></b>";
			}
			
			String selectedMsg="";
			if(voidID == 1)
			{
				X_T_Challan challan = new X_T_Challan(Env.getCtx(), SaveT_Challan_ID, get_TrxName());
				if(fHistory.getValue()== null || fHistory.getValue()== "")
				{
					FDialog.error(m_WindowNo, form, "Error", "Please write down the reason.");
					return;
				
				}
				else
				{
					msg1 ="<br><b><font size=4>Void Challan : </font></b>" + challan.getDocumentNo(); 
				}
				selectedMsg=msg1+""+
						"<table border='1'>" +selectedMsg+"</table>" ;
			}
			
			
			else
			{
			
			selectedMsg=selectedMsg+"" +
					"<tr><td colspan=4>" +
					"<table border='1'>"+
					"<tr>" +
						"<td><font size=-2>Supplier Name</font></td>" +
						//"<td><font size=-2>Bill Doc</font></td>" +
						//"<td><font size=-2>Percentage(%)</font></td>" +
						"<td><font size=-2>Amount</font></td>" +
					"</tr>";
			BigDecimal totalAmt = Env.ZERO;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					Vector productLine = (Vector) tdsList.get(i);
					
					//MBPartner partner = new MBPartner(Env.getCtx(), (int)productLine.get(6), null);
					
					if(vendorWiseMap.containsKey(productLine.get(6)))
					{
						BigDecimal vendorAmt = ((BigDecimal)vendorWiseMap.get(productLine.get(6))).add((BigDecimal)productLine.get(8));
						vendorWiseMap.put((String)productLine.get(6), vendorAmt);
					}
					else
					{
						vendorWiseMap.put((String)productLine.get(6), productLine.get(8));
					}
					
					
					/*
					selectedMsg=selectedMsg+"" +
							"<tr>" +
								"<td><font size=-2>"+productLine.get(6)+""+"</font></td>" +
								"<td><font size=-2>"+productLine.get(2)+""+"</font></td>" +
								"<td><font size=-2>"+productLine.get(15)+""+"</font></td>" +
								"<td><font size=-2>"+productLine.get(8)+""+"</font></td>" +
							"</tr>" ;
					*/
					totalAmt = totalAmt.add((BigDecimal)productLine.get(8));
				}
			}
			
			Iterator hmIterator = vendorWiseMap.entrySet().iterator();
			
			while (hmIterator.hasNext()) {
				Map.Entry mapElement = (Map.Entry)hmIterator.next();
				
				selectedMsg=selectedMsg+"" +
						"<tr>" +
							"<td><font size=-2>"+mapElement.getKey()+""+"</font></td>" +
							//"<td><font size=-2>"+productLine.get(2)+""+"</font></td>" +
							//"<td><font size=-2>"+productLine.get(15)+""+"</font></td>" +
							"<td><font size=-2>"+mapElement.getValue()+""+"</font></td>" +
						"</tr>" ;
			}
			
			/*
			for (Object objectName : vendorWiseMap.entrySet())
			{
				selectedMsg=selectedMsg+"" +
						"<tr>" +
							"<td><font size=-2>"+objectName.toString()+""+"</font></td>" +
							//"<td><font size=-2>"+productLine.get(2)+""+"</font></td>" +
							//"<td><font size=-2>"+productLine.get(15)+""+"</font></td>" +
							"<td><font size=-2>"+vendorWiseMap.get(objectName)+""+"</font></td>" +
						"</tr>" ;
				
			}
			*/
			
			selectedMsg=selectedMsg+"" +
					"</table>" +
					"</td></tr>";
			
			msg1= msg1 + "<br><b><font size=1>Total Amount : "+totalAmt+"</font></b>";
					//"<tr tr BGCOLOR='#E5E4E2'><td><font size=1> Total Amount "+totalAmt +" </font></td></tr>";
			
			selectedMsg=msg1+""+
					"<table border='1'>" +selectedMsg+"</table>" ;
			
			
			}
			
			try {
				FDialog.ask(m_WindowNo, form,"", "" +selectedMsg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
									cmd_save();
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
							}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
			
			
			
		
		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
			
			confirmPanel.setEnabled("Ok", true);
		}
	}

	@Override
	public ADForm getForm() {
		// TODO Auto-generated method stub
		return form;
	}
	
	
	public void addProductLines()
	{
		if(issueProductColRow !=null)
		{
			issueProductColRow.getChildren().clear();
		}
		
		if(issueProductRows !=null)
		{
			issueProductRows.getChildren().clear();
		}
		
		m_selectionList.clear();
		
		
		issueProductColRow =  issueProductRows.newRow();

		
		cb = new Checkbox();
		cb.addActionListener(this);
		issueProductColRow.appendChild(cb);
		
		Label t = new Label("Serial No");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		//t = new Label("Bill Doc"); 
		issueProductColRow.appendCellChild(billLabel,1);
		billLabel.setStyle("cursor: pointer; text-decoration: underline; font-weight:bold");
		billLabel.addEventListener(Events.ON_CLICK, this);
		
		
		//t = new Label("PO Number");
		issueProductColRow.appendCellChild(poLabel,1);
		poLabel.setStyle("cursor: pointer; text-decoration: underline; font-weight:bold");
		//poLabel.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Invoice");
		issueProductColRow.appendCellChild(invLabel,1);
		invLabel.setStyle("cursor: pointer; text-decoration: underline; font-weight:bold");
		//invLabel.addEventListener(Events.ON_CLICK, this);
		
		//t = new Label("Bill Number");
		t = new Label("Org");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("Supplier Name");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("Product/Service");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		
		if(challanTypeID == 3 || challanTypeID == 4 )
		{
			t = new Label("TDS Name");
			t.setStyle("font-weight:bold");
			issueProductColRow.appendChild(t);
			
			t = new Label("TDS Section");
			t.setStyle("font-weight:bold");
			issueProductColRow.appendChild(t);
			
		}
		else
		{
			t = new Label("Percentage(%)");
			t.setStyle("font-weight:bold");
			issueProductColRow.appendChild(t);
		}
		

		t = new Label("Bill Value");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		if(challanTypeID == 1 || challanTypeID == 2)
			t = new Label("VDS Amount");
		else if(challanTypeID == 3 || challanTypeID == 4)
			t = new Label("TDS Amount");
		else
			t = new Label("Amount");
		
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		t = new Label("Bill Checked By");
		t.setStyle("font-weight:bold");
		issueProductColRow.appendChild(t);
		
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:95%; width:100%; overflow:auto");
		productListPanel.appendChild(issueProductLayout);
	}
	
	boolean isSave = true;
	Trx trx = null;
	private String info = "";

	
	private void cmd_save() throws Exception 
	{
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WChallanPreparationForm"), true);		      	
	      	trx.start();
			if (trx.isActive()) 
			{
				info = "";
				set_TrxName(trx.getTrxName());
				int T_Challan_ID = 0;
				X_T_Challan challan = null;
				
				
				
				if(SaveT_Challan_ID <= 0)
				{
					
					challan = new X_T_Challan(Env.getCtx(), 0, get_TrxName());

					challan.setAD_Org_ID(AD_Org_ID);
					challan.setDateFrom(DateFrom);
					challan.setDateTo(DateTo);
					challan.setC_DocType_ID(C_DocType_ID);
					String VDSDesc = "";
					if(vatDescID == 1)
					{
						VDSDesc = "Vat Deduction at Source from Supplier/ Service";
					}
					else if(vatDescID == 2)
					{
						VDSDesc= "Vat on Audit Fee";
					}
					else if(vatDescID == 3)
					{
						VDSDesc = "Vat on Consultancy Fee";
						
					}
					else if(vatDescID == 4)
					{
						VDSDesc= "Vat on House Rent";
					}
					else if(vatDescID == 5)
					{
						VDSDesc = "Vat on Legal Fee";
					}
					else if(vatDescID == 6)
					{
						VDSDesc = "Vat on Sales";
					}
					else if(vatDescID == 7)
					{
						VDSDesc = "Supplementary Duty on Sales";
					}
					challan.setVDSDesc(VDSDesc);
					if(fHistory.getValue()!= null)
					{
						challan.setDescription(fHistory.getValue());
					}
						
					
					if(binNumber > 0)
					{
						challan.setBin_Org_ID(binNumber);
						MOrg org = new MOrg(Env.getCtx(), binNumber, null);
						MOrgInfo orginfo = new MOrgInfo(org);
						if(orginfo != null)
						{
							/*
							if(orginfo.getVatID() != null)
								challan.setVatCode(orginfo.getVatID());
							if(orginfo.getTaxID() != null)
								challan.setTaxCode(orginfo.getTaxID());
							*/
						}
					}
					
					
					
					String ChallanType = "";
					if(challanTypeID ==1)
					{
						ChallanType = "VDS Excluded";
					}
					else if(challanTypeID ==2)
					{
						ChallanType = "VDS Included";
					}
					else if(challanTypeID ==3)
					{
						ChallanType = "TDS Excluded";
					}
					else if(challanTypeID ==4)
					{
						ChallanType = "TDS Included";
					}
					
					challan.setChallanType(ChallanType);
					challan.settaxLawName(taxLawName);
					challan.setSupervisor_ID(forwardTo_ID);
					
					if(binName != null)
						challan.setbinNumber(binName);
					if(!challan.save())
					{
						info=info+"<br><font color=red> @ERROR@ Challan can not be saved.</font>";
						isSave = false;
					}
					else
					{
						T_Challan_ID = challan.get_ID();
					}
				}
				else
				{
					T_Challan_ID = SaveT_Challan_ID;
					challan = new X_T_Challan(Env.getCtx(), T_Challan_ID, get_TrxName());
					if(voidID == 1)
					{
						challan.setDocStatus("VO");
						challan.setIsActive(false);
						if(!challan.save())
						{
							isSave = false;
							info=info+"<br><font color=red> @ERROR@ Challan can not be voided.</font>";
						}
					}
					
				}
				
				
				BigDecimal totalTDSAmt = Env.ZERO;
				for (int i = 0; i < m_selectionList.size() && isSave; i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
							Vector productLine = (Vector) tdsList.get(i);
							
							int T_ChallanLine_ID = (int)productLine.get(16);
							
						
							X_T_ChallanLine challanLine = new X_T_ChallanLine(Env.getCtx(), T_ChallanLine_ID, get_TrxName());
							if(T_ChallanLine_ID <= 0)
							{
								String aitHeadName = (String)productLine.get(0) + " & "+ (String)productLine.get(1);
								challanLine.setProductName((String)productLine.get(7));
								challanLine.setInvDoc((String)productLine.get(12));
								challanLine.setC_BPartner_ID((int)productLine.get(5));
								challanLine.setTaxAmt((BigDecimal)productLine.get(8));
								challanLine.setaitHeadName(aitHeadName);
								challanLine.setT_Bill_Checking_ID((int)productLine.get(13));
								challanLine.setpoName((String)productLine.get(3));
								challanLine.setT_Challan_ID(T_Challan_ID);
								challanLine.settdsName((String)productLine.get(0));
								challanLine.settdsSection((String)productLine.get(1));
							}
								challanLine.setchallan_percentage((BigDecimal)productLine.get(15));
								challanLine.setBillValue((BigDecimal)productLine.get(9));
							
							if(!challanLine.save())
							{
								info=info+"<br><font color=red> @ERROR@ Challan Line For Business Partner "+(String)productLine.get(6)+" can not be saved.</font>";
								isSave = false;
								
							}
							else
							{
								if(SaveT_Challan_ID == 0)
								{
									totalTDSAmt = totalTDSAmt.add((BigDecimal)productLine.get(8));
									String invoiceLineIDs = (String)productLine.get(14);
									invoiceLineIDs = invoiceLineIDs.replace("{", "");
									invoiceLineIDs = invoiceLineIDs.replace("}", "");
									List<String> lineList = new ArrayList<String>(Arrays.asList(invoiceLineIDs.split(",")));
									for(int j = 0; j < lineList.size() && isSave ;j++)
									{
										int C_InvoiceLine_ID = Integer.valueOf(lineList.get(j));
										
										if(C_InvoiceLine_ID > 0)
										{
											MInvoiceLineExt invLine = new MInvoiceLineExt(Env.getCtx(), C_InvoiceLine_ID, null);
											
											X_T_ChallanLine_InvoiceLine challanInvoiceLine = new X_T_ChallanLine_InvoiceLine(Env.getCtx(), 0, get_TrxName());
											challanInvoiceLine.setC_InvoiceLine_ID(C_InvoiceLine_ID);
											challanInvoiceLine.setM_Product_ID(invLine.getM_Product_ID());
											challanInvoiceLine.setLineNetAmt(invLine.getLineNetAmt());
											challanInvoiceLine.setT_ChallanLine_ID(challanLine.get_ID());
											if(challanTypeID ==1 || challanTypeID ==2)
											{
												challanInvoiceLine.setTaxAmt(invLine.getVatAmt());
											}
											else if(challanTypeID ==3 || challanTypeID ==4)
											{
												challanInvoiceLine.setTaxAmt(invLine.getTaxAmt());
											}
											
											if(!challanInvoiceLine.save())
											{
												info=info+"<br><font color=red> @ERROR@ Invoice Line "+C_InvoiceLine_ID+" can not be saved.</font>";
												isSave = false;
											}
										}
	
									}
								}
								
						}
							
							
							
						
					}
				}
				challan.setGrandTotal(totalTDSAmt);
				if(!challan.save())
				{
					info=info+"<br><font color=red> @ERROR@ Challan can not be updated with tds total.</font>";
					isSave = false;
				}
				else
				{
					info=info+"Challan DocumentNO: " + challan.getDocumentNo();
				}
				
				//==========Workflow===========
				if (isSave==true && forwardTo_ID > 0) 
				{
					int AD_Process_ID = getAD_Process_ID();
					int AD_Workflow_ID = getAD_WorkFlow_ID();
					
					MWorkflow workFlow=new MWorkflow(Env.getCtx(),AD_Workflow_ID,get_TrxName());
					
					ProcessInfo pi = new ProcessInfo ("", AD_Process_ID,workFlow.getAD_Table_ID(),T_Challan_ID);
    				MWFProcess mprocess=new MWFProcess(workFlow,pi,get_TrxName());
					
    				boolean processed=mprocess.startWork();
    				
    				if(processed == false ){
						info=info+"<br><font color=red> @ERROR@ Bill No : "+challan.getDocumentNo()+" can not be completed.</font>";
						isSave=false;
					}
					else{
						MUser usr=new MUser(Env.getCtx(),forwardTo_ID,get_TrxName());
						if(usr.getC_BPartner_ID() > 0){
							MBPartner bp =new MBPartner(Env.getCtx(),usr.getC_BPartner_ID(),get_TrxName());
							info=info+"<br> Challan DocumentNO : "+challan.getDocumentNo()+" is completed and forwarded to "+bp.getName()+" for approval.</font>";
						}
						else{
							info=info+"<br> Challan DocumentNO : "+challan.getDocumentNo()+" is completed and forwarded to "+usr.getName()+" for approval.</font>";
						}
					}
					
				}
				
				
				
				if (isSave==true) {
					trx.commit();
					
				}
				else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
					
					info = info +" <br><font color=red>Error: Transaction has rollbacked. Document Not Saved. Please try again.</font>";
					//FDialog.info(m_WindowNo, this, "info", info);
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
			set_TrxName(null);
			
				
			if(isSave) {
				FDialog.info(m_WindowNo, form, "info", info);
			}
			else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
			
			//
			
			binListBox.setValue(null);
			tdsNameField.setValue(null);
			taxSectionField.setValue(null);
			dateFromField.setValue(null);
			dateToField.setValue(null);
			binNumber = 0;
			DateFrom = null;
			DateTo = null;
			orgListBox.setValue(null);
			AD_Org_ID = 0;
			addProductLines();
			//
		}
		
	}
	
	
	private KeyNamePair[] getOrgList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select distinct ad_org_id,name from ad_org org  "
				   + " where name like '%Limited%' and "
				   + " AD_Client_ID="+AD_Client_ID
				   + " order by name "
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getChallanList()
	{
		//int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String whrQry = "";
		if(challanTypeID == 1 || challanTypeID == 2)
		{
			if(challanTypeID == 1 )
			{
				whrQry = whrQry + " and challantype = 'VDS Excluded' ";
			}
			else if(challanTypeID == 2)
			{
				whrQry = whrQry + " and challantype = 'VDS Included' ";
			}
			
			
		}
		else if (challanTypeID == 3 || challanTypeID == 4) 
		{
			if(challanTypeID == 3 )
			{
				whrQry = whrQry + " and challantype = 'TDS Excluded' ";
			}
			else if(challanTypeID == 4)
			{
				whrQry = whrQry + " and challantype = 'TDS Included' ";
			}
		}
		
		String sql = " select distinct tc.t_challan_id ,documentno  from t_challan tc   "
				   + " where "
				   //+ " ad_org_id = "+ AD_Org_ID
				   //+ " and "
				   + " docstatus in ('DR','NA')"
				   + " and isactive = 'Y' " 
				   + whrQry
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private KeyNamePair[] getBINList()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select  ao.ad_org_id ,vatid ||'-'|| replace(ao2.value, ' ', '') "
				   + " from ad_orginfo ao"
				   + " join ad_org ao2 on (ao2.ad_org_id = ao.ad_org_id)"
				   + " where parent_org(ao2.ad_org_id) = " +AD_Org_ID
				   + " and vatid is not null and ao2.name like '%Limited%' "
				   + " and ao2.AD_Client_ID="+AD_Client_ID
				   + " order by ao2.value"
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private KeyNamePair[] getTaxSection()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select distinct row_number() over (order by law),law from t_tds tt  "
				   + " where isactive = 'Y' "
				   + " and AD_Client_ID="+AD_Client_ID
				   + " group by law order by law "
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getTDSName(String Tax)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String whrQry = "";
		if(Tax != "")
		{
			whrQry = " and law like '" +Tax+"'";
		}
		

		String sql = " select distinct row_number() over (order by name),name from t_tds tt   "
				   + " where isactive = 'Y' "
				   + " and AD_Client_ID="+AD_Client_ID
				   + whrQry
				   + " group by name order by name "
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private ArrayList getTDSList() 
	{
		ArrayList data = new ArrayList();
		//Timestamp DateFrom = (Timestamp) dateFromField.getValue();
		//Timestamp DateTo = (Timestamp) dateToField.getValue();
		int query_org = 0;
		
		String whrQry = "";
		if(taxLawName != null)
		{
			if(taxLawName != "")
				whrQry = " AND tt.law = '"+taxLawName+"'";
		}
		if(tdsName != null)
		{
			if(tdsName != "")
				whrQry=  whrQry + " AND tt.name = '"+tdsName+"'";
		}
		if(C_BPartner_ID > 0)
		{
			whrQry=  whrQry + " AND ci.c_bpartner_id = "+C_BPartner_ID+"";
		}
		String sql = "";
		String filter = null;
		

		
		
		if((challanTypeID == 3 || challanTypeID == 4 ) && SaveT_Challan_ID == 0 )/*Tax*/
		{
			filter = null;
			if(challanTypeID == 3 )
			{
				whrQry = whrQry + " and tdsexcluding = 'Y' ";
				filter = "TDS Excluded";
			}
			else if(challanTypeID == 4)
			{
				whrQry = whrQry + " and tdsincluding = 'Y' ";
				filter = "TDS Included";
			}
			
			if(binNumber > 0)
			{
				//whrQry = whrQry + " and tbc.ad_org_id = " +binNumber; 
				query_org = binNumber;
			}
			else
			{
				query_org = AD_Org_ID;
			}
			
			sql=      " select string_agg(distinct tt.name, ',') as tdsName,tt.law tdsSection,tbc.documentno as bill_doc,"
					+ " (select documentno from c_order where c_order_id = tbc.c_order_id)  as PoNumber "
					+ " ,bill_number,bp.c_bpartner_id"
					+ " ,bp.value|| '-' || bp.name as bp, "
					+ " string_agg( Distinct mp.name, ',') product,"
					+ " ROUND(sum(abs(ci2.taxamt)),5) as taxamt"
					//+ ",ROUND(sum(COALESCE(ci.totallines,0.0)),5) as billValue,"
					+ ",ROUND(sum(COALESCE(ci.grandtotal,0.0)),5) as billValue,"
					+ " (select cb.name as name from ad_user au "
					+ " join c_bpartner cb on (cb.c_bpartner_id = au.c_bpartner_id) "
					+ " where ad_user_id = checked_by_id ) as billCheckedBy "
					+ " ,row_number() over (order by bp.name,bp.value,tt.law)"
					+ " ,string_agg(Distinct ci.documentno, ',') invDoc,tbc.t_bill_checking_id"
					+ " ,array_agg(ci2.c_invoiceline_id),0 as rate ,0"
					+ " from t_bill_checking tbc"
					+ " join c_payment cp on (tbc.c_payment_id = cp.c_payment_id) "
					+ " join t_bill_mr tbm on (tbm.t_bill_checking_id = tbc.t_bill_checking_id)"
					+ " join c_invoice ci on (tbm.c_invoice_id = ci.c_invoice_id) "
					+ " join c_bpartner bp on (ci.c_bpartner_id = bp.c_bpartner_id) "
					+ " join c_invoiceline ci2 on (ci2.c_invoice_id = ci.c_invoice_id) "
					+ " join m_product mp on (mp.m_product_id = ci2.m_product_id) "
					+ " join t_tds tt on (tt.t_tds_id = mp.t_tds_id) "
					+ " where tbc.docstatus in ('CO','CL') "
					+ " and cp.DateAcct between  '"+DateFrom+"' and '"+DateTo+"' " 
					+ " and parent_org(tbc.ad_org_id) = " + query_org
					/*
					+ " in " 
				    + " (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				    + " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+ query_org
				    + " UNION "
				    + " SELECT org.ad_org_id, org.parent_org_id "
				    + " FROM included_ad_orginfo orgr, ad_orginfo org "
				    + " WHERE orgr.ad_org_id = org.parent_org_id) "
				    + " SELECT ad_org_id "
				    + " FROM included_ad_orginfo) "	
				    */
					+  whrQry
					+ " and ci2.c_invoiceline_id not in "
					+ " (select c_invoiceline_id from t_challanline_invoiceline tci "
					+ " join t_challanline tc on (tc.t_challanline_id = tci.t_challanline_id) "
					+ " join t_challan tc2 on (tc2.t_challan_id = tc.t_challan_id) "
					+ " where tc2.docstatus in ('CO','CL','IN')"
					+ " and tc2.challantype = '" +filter
					+ "' ) "
					+ " and (Select AD_Org_ID from AD_user where AD_User_ID=tbc.checked_by_id)= "
					+ " (Select AD_Org_ID from AD_user where AD_User_ID="+AD_User_ID+") "
					+ " group by tbc.t_bill_checking_id,bp.value,bp.name,tt.law,bp.c_bpartner_id,tbc.t_bill_checking_id"
					+ " having sum(abs(ci2.taxamt)) != 0 "
					+ " order by bp.name,bp.value,tt.law"
					+ " ";
		}
		else if((challanTypeID == 1 || challanTypeID == 2 ) && SaveT_Challan_ID == 0 ) /*Vat*/
		{
			filter = null;
			if(challanTypeID == 1 )
			{
				whrQry = whrQry + " and vdsexcluding = 'Y' ";
				filter = "VDS Excluded";
			}
			else if(challanTypeID == 2)
			{
				whrQry = whrQry + " and vdsincluding = 'Y' ";
				filter = "VDS Included";
			}
			query_org = AD_Org_ID;
			
			sql=" select null as tdsName,null as tdsSection"
					+ " ,tbc.documentno as bill_doc,"
					+ " (select documentno from c_order where c_order_id = tbc.c_order_id)  as PoNumber "
					+ " ,bill_number,bp.c_bpartner_id,"
					+ " bp.value|| '-' || bp.name as bp, "
					+ " string_agg(Distinct mp.name, ',') product,"
					+ " ROUND(sum(abs(ci2.vatamt)),5) as taxamt"
					//+ ",ROUND(sum(COALESCE(ci.totallines,0.0)),5) as billValue ,"
					+ ",ROUND(sum(COALESCE(ci.grandtotal,0.0)),5) as billValue ,"
					+ " (select cb.name as name from ad_user au "
					+ " join c_bpartner cb on (cb.c_bpartner_id = au.c_bpartner_id) "
					+ " where ad_user_id = checked_by_id ) as billCheckedBy "
					+ " ,row_number() over (order by bp.name,bp.value)"
					+ " ,string_agg(Distinct ci.documentno, ',') invDoc,tbc.t_bill_checking_id"
					+ " ,array_agg(ci2.c_invoiceline_id) "
					+ " ,case when istariffrate = 'N' then vatrate end,0"
					+ " from t_bill_checking tbc "
					+ " join c_payment cp on (tbc.c_payment_id = cp.c_payment_id) "
					+ " join t_bill_mr tbm on (tbm.t_bill_checking_id = tbc.t_bill_checking_id)"
					+ " join c_invoice ci on (tbm.c_invoice_id = ci.c_invoice_id) "
					+ " join c_bpartner bp on (ci.c_bpartner_id = bp.c_bpartner_id) "
					+ " join c_invoiceline ci2 on (ci2.c_invoice_id = ci.c_invoice_id) "
					+ " join m_product mp on (mp.m_product_id = ci2.m_product_id) "
					+ " where tbc.docstatus in ('CO','CL') "
					+ " and cp.DateAcct between  '"+DateFrom+"' and '"+DateTo+"' " 
					+ " and parent_org(tbc.ad_org_id) = " + query_org
					/*
					+ "in " 
				    + " (WITH RECURSIVE included_ad_orginfo(ad_org_id, parent_org_id) AS ( "
				    + " SELECT ad_org_id, parent_org_id FROM ad_orginfo WHERE ad_org_id = "+ query_org
				    + " UNION "
				    + " SELECT org.ad_org_id, org.parent_org_id "
				    + " FROM included_ad_orginfo orgr, ad_orginfo org "
				    + " WHERE orgr.ad_org_id = org.parent_org_id) "
				    + " SELECT ad_org_id "
				    + " FROM included_ad_orginfo) "	
				    */
					+  whrQry
					+ " and ci2.c_invoiceline_id not in "
					+ " (select c_invoiceline_id from t_challanline_invoiceline tci "
					+ " join t_challanline tc on (tc.t_challanline_id = tci.t_challanline_id) "
					+ " join t_challan tc2 on (tc2.t_challan_id = tc.t_challan_id) "
					+ " where tc2.docstatus in ('CO','CL','IN')"
					+ " and tc2.challantype = '" +filter
					+ "' ) "
					+ " and (Select AD_Org_ID from AD_user where AD_User_ID=tbc.checked_by_id)= "
					+ " (Select AD_Org_ID from AD_user where AD_User_ID="+AD_User_ID+") "
					+ " group by tbc.t_bill_checking_id,bp.value,bp.name,bp.c_bpartner_id,tbc.t_bill_checking_id,istariffrate,vatrate "
					+ " having sum(abs(ci2.vatamt)) != 0 "
					+ " order by bp.name,bp.value"
					+ " ";
		}
		else if(SaveT_Challan_ID > 0 )
		{
			sql=" select tdsName,tdssection,tbc.documentno,tc2.poname,bill_number,tc2.c_bpartner_id,bp.name," +
				" tc2.productname,taxamt,billvalue, "+ 
				" (select cb.name as name from ad_user au"+ 
				" join c_bpartner cb on (cb.c_bpartner_id = au.c_bpartner_id)"+ 
				" where ad_user_id = checked_by_id ) as billCheckedBy "+ 
				" ,row_number() over (order by bp.name,bp.value),invdoc,tbc.t_bill_checking_id, "+ 
				" null,COALESCE(challan_percentage,0),tc2.t_challanline_id "+ 
				" from t_challan tc "+ 
				" join t_challanline tc2 on (tc.t_challan_id = tc2.t_challan_id)"+ 
				" join t_bill_checking tbc on (tc2.t_bill_checking_id = tbc.t_bill_checking_id)"+ 
				" join c_bpartner bp on (bp.c_bpartner_id = tc2.c_bpartner_id) "+ 
				" where tc2.t_challan_id = "+SaveT_Challan_ID+
				" order by bp.name,bp.value";
			
		}
		
		if(challanTypeID > 0)
		{
			try 
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					line.add(rs.getString(1)); //tdsName
					line.add(rs.getString(2)); //tdsSection
					line.add(rs.getString(3)); //bill_doc
					line.add(rs.getString(4)); //PoNumber
					line.add(rs.getString(5)); //bill_number
					line.add(rs.getInt(6)); //C_BPartner_ID
					line.add(rs.getString(7)); //bp
					line.add(rs.getString(8)); //product
					line.add(rs.getBigDecimal(9)); //taxamt
					line.add(rs.getBigDecimal(10)); //billValue
					line.add(rs.getString(11)); //billCheckedBy
					line.add(rs.getInt(12)); //rowNumber
					line.add(rs.getString(13)); //InvDoc
					line.add(rs.getInt(14)); //Bill Checking
					line.add(rs.getString(15)); //InvLineID
					line.add(rs.getBigDecimal(16)); //Vat Rate
					line.add(rs.getInt(17)); //ChallanLine
					data.add(line);
				}
			}
			catch (SQLException e) 
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		
		return data;
	}
	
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
	
	private void select_all (Object source)
	{
		
		for(int i = 0; i < m_selectionList.size(); i++)
		{
			source = (m_selectionList.get(i));
			((Checkbox)source).setSelected(true);
		}
	}
	
	
	private void deselect_all (Object source)
	{
		
		for(int i = 0; i < m_selectionList.size(); i++)
		{
			source = (m_selectionList.get(i));
			((Checkbox)source).setSelected(false);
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
	
	
	private KeyNamePair[] getForward (BigDecimal billAmount)
	{
		String docCheck = null;
		if(challanTypeID == 1 || challanTypeID == 2)
		{
			docCheck = "dt.name like 'VDS Challan'";
		}
		else if(challanTypeID == 3 || challanTypeID == 4)
		{
			docCheck = "dt.name like 'TDS Challan'";
		}
		String sql = "";
		//if(billAmount.compareTo(Env.ZERO) > 0){
			sql = " Select usr.AD_User_ID,case when  usr.C_BPartner_ID is null then usr.name else "
					+ "	(bp.value||'-'||bp.name||'-'||(case when jb.name is not null then jb.name else '' end)) "
					+ "	end as supervisor"
					+ " from T_DocWiseSupervisor ds"
					+ " join AD_User usr on (usr.AD_User_ID = ds.supervisor_id)"
					+ " join C_Doctype dt on (ds.C_Doctype_ID=dt.C_Doctype_ID) "
					+ " left join C_BPartner bp on (usr.C_BPartner_ID = bp.C_BPartner_id)"
					+ " left join HR_Employee emp on (emp.C_BPartner_ID=bp.C_BPartner_ID)"
					+ " left join HR_Job jb on (emp.HR_Job_ID=jb.HR_Job_ID) "
					+ " where ((limit_minamt is null and limit_maxamt is null) "
					+ " or (limit_minamt = 0.0 and limit_maxamt = 0.0) "
					+ " or ( "+billAmount+" between limit_minamt and limit_maxamt))"
					+ " and ds.isActive='Y' and "
					+ docCheck
					+ " and ds.ad_user_id= "+AD_User_ID
					;
					//+ " order by po.documentno ";
		//}
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private int getAD_Process_ID(){
		int AD_Process_ID=0; 
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name like 'Process_Challan_Bill' ";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_Process_ID;
	}
	
	private int getAD_WorkFlow_ID(){
		int AD_WorkFlow_ID=0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Challan_Bill' " ;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID=rs.getInt(1);
			}
			//rs.close();
			//pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return AD_WorkFlow_ID;
	}
	
	private int getInv_DocType(){
		C_DocType_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String docCheck = null;
		if(challanTypeID == 1 || challanTypeID == 2)
		{
			docCheck = "name like 'VDS Challan'";
		}
		else if(challanTypeID == 3 || challanTypeID == 4)
		{
			docCheck = "name like 'TDS Challan'";
		}
		
		try{
			String sql_chk = "Select C_DocType_ID from C_DocType where " + docCheck 
					+ " and isActive='Y' and AD_Client_ID="+AD_Client_ID;
			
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
	
	int m_PO_Window_ID=-1;
	int	m_SO_Window_ID = -1;

	protected int getAD_Window_ID (String tableName, boolean isSOTrx)
	{
		m_SO_Window_ID=0;
		m_PO_Window_ID=0;
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		if (m_SO_Window_ID > 0)
			return m_SO_Window_ID;
		//
		String sql = "SELECT AD_Window_ID, PO_Window_ID FROM AD_Table WHERE TableName=?";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setString(1, tableName);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				m_SO_Window_ID = rs.getInt(1);
				m_PO_Window_ID = rs.getInt(2);
			}
			//rs.close();
			//pstmt.close();
			//pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		return m_SO_Window_ID;
	}	//	getAD_Window_ID

	
}
