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
 * @work- This form to select product from attribute set instance wise  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 18 , 2022									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.text.DecimalFormat;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MBillChecking;
import org.compiere.model.MDocType;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;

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

public class WBillManualTaxDeduction extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WBillManualTaxDeduction.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	//Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WProductAttributeList";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	Trx trx = null;
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	//Panel totalPanel = new Panel();
	
	Grid grpAssetPanelLayout = new Grid();
	private Groupbox grpAssetPanel = new Groupbox();		
	Panel assetPanel = new Panel();
	Rows assetRows = grpAssetPanelLayout.newRows();
	Row assetRow=null;
	Row assetColRow=null;
	
	private ArrayList assetList = new ArrayList();
	private ArrayList assetQtyList = new ArrayList();
	
	//=====Schedule Info========
	private Label orgLabel = new Label();
	private Label orgField = new Label();

	//private WEditor orgField;
	
	private Label chargeLabel = new Label("Product"); //Charge
	private Listbox chargeField = new Listbox();
	
	private Label sectionLabel = new Label("Section");
	private Listbox sectionField = new Listbox();	

	private Label bpartnerLabel = new Label("Customer");
	private Label bpartnerField = new Label();
	
	private Label billCheckLabel = new Label("Bill Check No");
	private Label billCheckField = new Label("");

	
	private Label deductedTaxAmtLabel = new Label("Deducted TAX Amount (Manual)");
	private WNumberEditor deductedTaxAmtField = new WNumberEditor("deductedTaxAmtField", false, false, true, DisplayType.Amount, "");
	
	 
	int T_BillChecking_ID=0;
	int C_Charge_ID=0;
	int section_ID=0;
	String sectionName="";
	
	int AD_Org_ID=0;
	int C_BPartner_ID=0;
	BigDecimal actualPayAmt=Env.ZERO;
	
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	//Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.00");
	
	HashMap hm=new HashMap();
	int M_Product_ID=0;
	BigDecimal reqQty=Env.ZERO;
	int M_Warehouse_ID=0;
	int M_Locator_ID=0;
	int C_Order_ID=0;
	private int	m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	ArrayList prevAssetMap = new ArrayList();
	
	ArrayList assetDataList = new ArrayList();

	int C_OrderLine_ID=0;
	String prodOwner="";
	
	int M_PriceList_ID=0;
	int M_Product_Category_ID=0;

	//==================================
	private ArrayList shipQtyList = new ArrayList();
	private ArrayList pTypeList = new ArrayList();
	private ArrayList remarkList = new ArrayList();
	private ArrayList ordrAvlList = new ArrayList();

	//===========For Test
	private final String URL = "jdbc:postgresql://172.16.253.241:5454/kfg_05mar2022"; 
	private final String db_user = "adempiere"; 
	private final String db_password = "adempiere";
	
	
	//===========For Live
	/*private final String URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String db_user = "appuser1"; 
	private final String db_password = "kfg@app@2022";*/
	
	//==========Salesorder Info================
	
	int salesOrdertmp=0;
	int userID = 0;
	String bpValue="";
	String orderdate=null;
	String ProductType="";
	BigDecimal grandtotal=Env.ZERO;
	int bp_ID=0;
	int activity_ID=0;
	int warehouse_ID=0;
	int org_ID=0;
	String isConfirmed="";
	String PriceListType="";


	/////////////////////////////////////////////////////////////
	
	public WBillManualTaxDeduction()
	{
	}

	public WBillManualTaxDeduction(int window_no,int billCheck_ID,ArrayList lMap)
	{
		m_WindowNo=window_no;
		T_BillChecking_ID=billCheck_ID;
		prevlineMap=lMap;
		//invoiceList=invList;
		initForm();
		this.setHeight("80%");
		this.setWidth("80%");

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
			 addOrderLine();
			 
			 for(int j=0;j<prevlineMap.size() ;j++)
			 {
				Vector line1=(Vector)prevlineMap.get(j);
				int p_charge_ID = (Integer)line1.get(0);
				String p_section_Name = (String)line1.get(1);
				int p_T_BillTaxDeduction_ID = (Integer)line1.get(2);
	        	BigDecimal p_taxAmt = (BigDecimal)line1.get(3);
	        	int section_ID = (Integer)line1.get(4);
		    	
		    	 addOrderLineDetail(j+1,p_taxAmt,p_charge_ID,p_section_Name,p_T_BillTaxDeduction_ID,section_ID);

			}

			//confirmPanel.addActionListener(Events.ON_CLICK, this);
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
					
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Sales Office"); //17 June 09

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
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

	    MBillChecking blchk=new MBillChecking(Env.getCtx(),T_BillChecking_ID,null);

		row1.appendCellChild(billCheckLabel,1);
		billCheckLabel.setStyle("font-weight:bold");
		row1.appendCellChild(billCheckField,1);
		billCheckField.setValue(""+blchk.getDocumentNo());		
		
		MBPartner bp= new MBPartner(Env.getCtx(),blchk.getC_BPartner_ID(),null);
		row1.appendCellChild(bpartnerLabel,1);
		bpartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpartnerField,3);
		bpartnerField.setValue(""+bp.getValue()+"-"+bp.getName());	
		
		row1=rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(chargeLabel,2);
		chargeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(chargeField,3);
		chargeField.addActionListener(this);
		chargeField.setWidth("98%");
		
		KeyNamePair[] chargeFieldKeyNamePair = getTaxCharge();
		chargeField.setRows(1);
		chargeField.setMold("select");
		
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
		}
		
		row1.appendCellChild(sectionLabel,2);
		sectionLabel.setStyle("font-weight:bold");
		row1.appendCellChild(sectionField,3);
		sectionField.addActionListener(this);
		sectionField.setWidth("98%");
		
		KeyNamePair[] sectionFieldKeyNamePair = getTaxSection();
		sectionField.setRows(1);
		sectionField.setMold("select");
		
		for (int i = 0; i < sectionFieldKeyNamePair.length; i++)
		{
			sectionField.appendItem(sectionFieldKeyNamePair[i].getName(), sectionFieldKeyNamePair[i]);
		}

		row1.appendCellChild(deductedTaxAmtLabel,2);
		deductedTaxAmtLabel.setStyle("font-weight:bold");
		row1.appendCellChild(deductedTaxAmtField.getComponent(),3);
		deductedTaxAmtField.addValueChangeListener(this);
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	private KeyNamePair[] getTaxCharge() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "";
		
			/*sql = " Select C_Charge_ID,name from C_Charge where isActive='Y' and"
					//+ " C_Charge_ID in(  1001781,1000425) "
					+ "  (name = 'Withholding Tax Payable- Vendors' \n" +
				//	+ "  (name = 'Withholding Tax Payable-Vendors' \n" + 
					" or name = 'Withholding Tax Payable-Directors Remuneration')  "
					+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
			*/
			
			sql = " Select M_Product_ID,name from M_Product where isActive='Y' and"
					//+ " C_Charge_ID in(  1001781,1000425) "
					+ "  (name = 'Withholding Tax Payable- Vendors' \n" +
				//	+ "  (name = 'Withholding Tax Payable-Vendors' \n" + 
					" or name = 'Withholding Tax Payable-Directors Remuneration')  "
					+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getTaxSection()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select " // distinct row_number() over (order by law),law "
				   + " T_TDS_ID,name ||'['||law||']'  as pname "
				   + " from t_tds tt  "
				   + " where isactive = 'Y' "
				   + " and AD_Client_ID="+AD_Client_ID
				   + " order by pname "
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("App Order");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("App Order Line List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:65%;width:100%;top:25%;position:absolute;background-color:#F5FFFA"); //overflow:auto;
		this.appendChild(grptotalPanel);
		 
		confirmPanel.setStyle("height:30px; width:12.5%;top:92.5%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	public void addOrderLine(){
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
		//m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		pTypeList.clear();
		remarkList.clear();
		ordrAvlList.clear();

		Caption title2 = new Caption("Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Section Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);	
		
		t=new Label("Service Product Name"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);		
		
		t=new Label("Deducted TAX Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Delete");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);

	}
	private void addOrderLineDetail (int sl,BigDecimal taxAmt,int p_charge_ID,String p_section_name
			,int T_BillTaxDeduction_ID,int section_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
	
		
		Vector line=new Vector();

		//MCharge ch= new MCharge(Env.getCtx(),p_charge_ID,null);
		MProduct ch= new MProduct(Env.getCtx(),p_charge_ID,null);


		String aa="";

        Label lineLabel=new Label(""+sl);
        productColRow.appendCellChild(lineLabel,1);
        productColRow.appendCellChild(new Label(p_section_name),3);
        productColRow.appendCellChild(new Label(ch.getName()),4);
        
		WNumberEditor taxAmtField = new WNumberEditor("taxAmtField", false, false, true, DisplayType.Amount, "");
		//taxAmtField.addValueChangeListener(this);
		taxAmtField.setValue(taxAmt);
        productColRow.appendCellChild(taxAmtField.getComponent(),2);       

		line.add(p_charge_ID);
		line.add(p_section_name);
		line.add(T_BillTaxDeduction_ID);
		line.add(taxAmtField);
		line.add(section_ID);

		invList.add(line);

	}	//	addDisplay


	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	HashMap lineMap=new HashMap();
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source == chargeField)
		{
			C_Charge_ID=0;
			ListItem listitemproduct = chargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				C_Charge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == sectionField)
		{
			sectionName="";
			section_ID=0;
			ListItem listitemproduct = sectionField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				section_ID=Integer.valueOf( productFieldvalue+"").intValue();
				sectionName=productFieldKeyNamePair.getName();
			}
		}
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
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
	
    ArrayList dataList=new ArrayList();

	private void payment_isCheck(){

		dataList.clear();
		
		for(int i=0;i<invList.size();i++) {
			Vector line = (Vector)invList.get(i);
			int charge_ID=(Integer)line.get(0);
			String section_Name=(String)line.get(1);
			int T_BillTaxDeduction_ID=(Integer)line.get(2);
			WNumberEditor taxBox=(WNumberEditor)line.get(3);
			int section_ID=(Integer)line.get(4);
			BigDecimal taxAmt = Env.ZERO;
			
			if(taxBox.getValue() != null) {
				taxAmt=(BigDecimal)taxBox.getValue();
			}
			if(taxAmt.compareTo(Env.ZERO) < 0) {
				FDialog.error(m_WindowNo, this, "Error","Deducted TAX Amount must be a positive value.");
				return;
			}

		}

		
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			
			int charge_ID=(Integer)line.get(0);
			String section_Name=(String)line.get(1);
			int T_BillTaxDeduction_ID=(Integer)line.get(2);
			WNumberEditor taxBox=(WNumberEditor)line.get(3);
			int section_ID=(Integer)line.get(4);
			BigDecimal taxAmt = Env.ZERO;
			
			if(taxBox.getValue() != null) {
				taxAmt=(BigDecimal)taxBox.getValue();
			}
			if(taxAmt.compareTo(Env.ZERO) < 0) {
				
			}
	    
	        boolean isPrevMapExist=false;
	        
        	if(prevlineMap != null && prevlineMap.size() > 0){
				for(int j=0;j<prevlineMap.size() ;j++){  
					Vector line1=(Vector)prevlineMap.get(j);
					int p_charge_ID = (Integer)line1.get(0);
					String p_section_Name = (String)line1.get(1);
					int p_T_BillTaxDeduction_ID = (Integer)line1.get(2);
		        	BigDecimal p_taxAmt = (BigDecimal)line1.get(3);
		        	if(p_charge_ID == charge_ID 
		        			&& p_section_Name.equals(section_Name) )
		        	{
		        		line1.set(3,taxAmt);		        		
		        		isPrevMapExist=true;
		        	}
		        	
				}
				
				if(isPrevMapExist == false) {
	        		Vector line2=new Vector();
		        	line2.add(charge_ID);
		        	line2.add(section_Name);
		        	line2.add(T_BillTaxDeduction_ID);
		        	line2.add(taxAmt);
		        	line2.add(section_ID);
		        	
		        	prevlineMap.add(line2);
	        		
	        	}
			}
        	else{
        		if(taxAmt.compareTo(Env.ZERO) > 0){
		        	Vector line1=new Vector();
		        	line1.add(charge_ID);
		        	line1.add(section_Name);
		        	line1.add(T_BillTaxDeduction_ID);
		        	line1.add(taxAmt);
		        	line1.add(section_ID);
		        	
		        	dataList.add(line1);
        		}
        	}	        
		}
		
		dispose();
		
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
		Object source =e.getSource();
		
		if(name.equals("deductedTaxAmtField")){
			BigDecimal deductedTaxAmount = Env.ZERO;
			if(deductedTaxAmtField.getValue() != null){
				deductedTaxAmount = (BigDecimal)deductedTaxAmtField.getValue();
			}
			
			if(deductedTaxAmount.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Deducted TAX Amount must be greater than ZERO.");
				return;
			}
			if(C_Charge_ID <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Please Enter Charge.");
				return;
			}
			if(section_ID <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Please Enter TAX Section.");
				return;
			}
			
			int sl=1;
			for(int i=0;i<invList.size();i++) {
				Vector line = (Vector)invList.get(i);
				int charge_ID=(Integer)line.get(0);
				String section_Name=(String)line.get(1);
				int section_ID=(Integer)line.get(2);
				
				if(charge_ID == C_Charge_ID && section_Name.equals(sectionName)) {
					FDialog.error(m_WindowNo, this, "Error","Line exist in the list for selected charge and section.");
					return;
				}
				
				sl=sl+1;
			}
			addOrderLineDetail(sl,deductedTaxAmount,C_Charge_ID,sectionName,0,section_ID);
			deductedTaxAmtField.setValue(null);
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
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_SalesOrder))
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
	public ArrayList getList(){
		return dataList; //lineMap;
	}
	
}
