package org.sysnova.webui.apps.form;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;

import org.compiere.model.MAttachment;
import org.compiere.model.MBankAccount;
import org.compiere.model.MLookup;
import org.compiere.model.MOrg;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MUser;
import org.compiere.model.X_T_Gas_Cylinder;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WEmptyGasCylinderCalculation extends EditBillInvoiceFinancing implements IFormController,EventListener,ValueChangeListener 
{

	
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	public ADForm getForm()
	{
		return form;
	}
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WEmptyGasCylinderCalculation.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null;
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	private StatusBarPanel statusBar = new StatusBarPanel(); 
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();
	
	Trx trx = null;
	private String			m_trxName = null;
	
	private Label orgLabel = new Label("Organization");
	private WEditor orgField;
	private Label orgFieldLabel = new Label("");
	int AD_Org_ID=0;
	int AD_Client_ID=0;
	int statusID=0;
	int updateIndex= -1;
	
	private Label ProductLabel = new Label("Product");
	private Listbox productField = new Listbox();
	int M_Product_ID=0;
	ArrayList productList = new ArrayList();
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	private Label DateLabel = new Label("Date");
	private WDateEditor dateField = new WDateEditor();
	
	private Label MovementTypeLabel = new Label("Movement Type");
	private Listbox movementTypeField = new Listbox();
	String movementtypeFieldvalue="";
	
	private Label QuantityLabel = new Label("Quantity"); 
	private WNumberEditor quantityField = new WNumberEditor();
	private BigDecimal qty = Env.ZERO;
	private ArrayList<String> m_QtyList = new ArrayList<String>();
	
	private Label usingCyLabel = new Label("Using Cylinder"); 
	private Textbox usingCyTextBox = new Textbox();
	private ArrayList<String> using_CyList = new ArrayList<String>();
	private BigDecimal using_Cy = Env.ZERO;
	
	private Label onHandQtyLabel = new Label("On Hand Qty"); 
	private Textbox onHandQtyTextBox = new Textbox();
	private ArrayList<String> onhand_QtyList = new ArrayList<String>();
	private BigDecimal onhand_qty = Env.ZERO;
	
	private Label ToOrgLabel = new Label("To Organization");
	private Listbox toOrgField = new Listbox();
	int AD_ToOrg_ID=0;
	
	private Label ToCBPartnerLabel = new Label("To Supplier");
	private WSearchEditor tocbpartnerField= null;
	int c_bpartner_id=0;

	private Label noteLabel = new Label("Note");
	private Textbox noteTextBox = new Textbox();
	
	private Label driverNameLabel = new Label("Driver Name");
	private Textbox driverNameTextBox = new Textbox();
	
	private Label mobilenoLabel = new Label("Moblie No.");
	private Textbox mobilenoTextBox = new Textbox();
	
	private Button addbtn = new Button();
	
	private String info="";
	boolean isSave = false;
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList m_deleteList = new ArrayList();
	private ArrayList m_editoptionList = new ArrayList();
	
	private Groupbox grpSelectProd = new Groupbox();
	Panel productListPanel = new Panel();
	
	public WEmptyGasCylinderCalculation() {
		// TODO Auto-generated method stub
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
		    dynParameter();
			 int StatusID =getStatusID();
			 System.out.println("StatusID::"+StatusID);
			 
			 if(StatusID==0)
			 {
				 String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }
			 else{
				 createSelectionPanel();
				 createMainPanel();
				 confirmPanel.addActionListener(Events.ON_CLICK, this);
			 }
		 }
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
		
	}
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
	    //  Date set to Login Date
	    dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));	

	   //Org
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		tocbpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		tocbpartnerField.addValueChangeListener(this);
		
		//toOrgField = new WTableDirEditor ("AD_ToOrg_ID", false, false, true,orgL);
		//toOrgField.addValueChangeListener(this);
		
		int status_id=0;
		 if(AD_Org_ID!=0)
		 {
				
				status_id=1;
				
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
	  }

	private void createMainPanel()
	{
		form.getChildren().clear();
		Caption c1=new Caption("Select");
		c1.setStyle("font-weight: bold;background:#b8cbbe");
		grpSelectionPanel.appendChild(c1);
        grpSelectionPanel.setStyle("background:#b8cbbe; overflow:auto");
		form.appendChild(grpSelectionPanel);
	
		Caption c2=new Caption("ProductList");
		c2.setStyle("font-weight: bold;background:#b8cbbe");
		grpSelectProd.appendChild(c2);
		grpSelectProd.setStyle("background:#b8cbbe; overflow:auto");
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.appendChild(statusBar);
		form.setBorder("normal");
		confirmPanel.setStyle("height:15px; width:14%;position:absolute; left:86%;top:93.5%; overflow:auto");
		confirmPanel.setEnabled("Ok", true);
		
		m_deleteList.clear();
		m_selectionList.clear();
		m_editoptionList.clear();
		productList.clear();
		m_QtyList.clear();
		using_CyList.clear();
		onhand_QtyList.clear();
		m_productList.clear();
		M_Product_ID = 0;
		qty=Env.ZERO;
		using_Cy=Env.ZERO;
		onhand_qty=Env.ZERO;
		updateIndex= -1;
	    AD_ToOrg_ID= 0;
	    c_bpartner_id=0;
	    movementtypeFieldvalue="";
	}
	private void createSelectionPanel() {

		// TODO Auto-generated method stub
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
		
		row1.setStyle("border-width:0.1px;background-color :#FCEDDA");
		
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-size:12px;font-weight:bold");
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		MOrg org=new MOrg(Env.getCtx(),AD_Org_ID,null);
		orgFieldLabel.setValue(org.getName());
		row1.appendCellChild(orgFieldLabel,6);
		ZKUpdateUtil.setWidth(orgFieldLabel, "100%");
		
		row1.appendCellChild(DateLabel,1);
		DateLabel.setStyle("font-size:12px;font-weight:bold");
		row1.appendCellChild(dateField.getComponent(),3);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#FCEDDA");
		
		row1.appendCellChild(MovementTypeLabel,1);
		MovementTypeLabel.setStyle("font-size:12px;font-weight:bold");
		movementTypeField.setRows(1);
		movementTypeField.setMold("select");
		movementTypeField.setStyle("width:98%");
		KeyNamePair[] movementTypePair = null ;
		ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
		//list2.add (new KeyNamePair(-1, "-Select-"));
		list2.add(new KeyNamePair(-1, "In"));
		list2.add(new KeyNamePair(1, "Return"));
		list2.add(new KeyNamePair(2, "Movement"));

        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
        list2.toArray(retValue2);
        movementTypePair=retValue2;

		for (int i = 0; i < movementTypePair.length; i++)
		{
			movementTypeField.appendItem(movementTypePair[i].getName(),movementTypePair[i]);
		}
		row1.appendCellChild(movementTypeField,3);
		ZKUpdateUtil.setWidth(movementTypeField, "100%");
		movementTypeField.addActionListener(this);
		
		row1.appendCellChild(ToOrgLabel,1);
		ToOrgLabel.setStyle("font-size:12px;font-weight:bold; overflow:auto");
		toOrgField.setStyle("width:98%");
		KeyNamePair[] orgtoNamePair = gettoorgName();
		toOrgField.setRows(1);
		toOrgField.setMold("select");
		for (int i = 0; i < orgtoNamePair.length; i++)
		{
			toOrgField.appendItem(orgtoNamePair[i].getName(),orgtoNamePair[i]);
		}
		toOrgField.addActionListener(this);
		row1.appendCellChild(toOrgField,2);
		toOrgField.setEnabled(false);
		ZKUpdateUtil.setWidth(toOrgField, "100%");
		
		row1.appendCellChild(ToCBPartnerLabel,1);
		ToCBPartnerLabel.setStyle("font-weight:bold;font-size:12px");
		row1.appendCellChild(tocbpartnerField.getComponent(),3);
		ZKUpdateUtil.setWidth(tocbpartnerField.getComponent(), "100%");
		tocbpartnerField.setReadWrite(false);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#FCEDDA");
		
	    row1.appendCellChild(driverNameLabel,1);
	    driverNameLabel.setStyle("font-size:12px;font-weight:bold");
		row1.appendCellChild(driverNameTextBox,3);
		driverNameTextBox.setStyle("width:98%");
		ZKUpdateUtil.setWidth(driverNameTextBox, "100%");
		
		row1.appendCellChild(mobilenoLabel,1);
		mobilenoLabel.setStyle("font-size:12px;font-weight:bold");
		row1.appendCellChild(mobilenoTextBox,2);
		//mobilenoTextBox.setStyle("width:98%");
		ZKUpdateUtil.setWidth(mobilenoTextBox, "100%");

		row1.appendCellChild(noteLabel,1);
		noteLabel.setStyle("font-size:12px;font-weight:bold;");
		row1.appendCellChild(noteTextBox,3);
		noteTextBox.setMultiline(true);
		ZKUpdateUtil.setWidth(noteTextBox, "100%");
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#FCEDDA");
		
		row1.appendCellChild(ProductLabel,1);
		ProductLabel.setStyle("font-size:12px;font-weight:bold");
		productField.setStyle("width:98%");
		KeyNamePair[] productNamePair = getproductName();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < productNamePair.length; i++)
		{
			productField.appendItem(productNamePair[i].getName(),productNamePair[i]);
		}
		productField.addActionListener(this);
		row1.appendCellChild(productField,3);
		ZKUpdateUtil.setWidth(productField, "100%");
		
		row1.appendCellChild(usingCyLabel,1);
		usingCyLabel.setStyle("font-size:12px;font-weight:bold");
		row1.appendCellChild(usingCyTextBox,1);
		usingCyTextBox.setReadonly(true);
		ZKUpdateUtil.setWidth(usingCyTextBox, "100%");
		
		row1.appendCellChild(onHandQtyLabel,1);
		onHandQtyLabel.setStyle("font-size:12px;font-weight:bold");
		row1.appendCellChild(onHandQtyTextBox,1);
		onHandQtyTextBox.setReadonly(true);
		ZKUpdateUtil.setWidth(onHandQtyTextBox, "100%");
		
		row1.appendCellChild(QuantityLabel,1);
		QuantityLabel.setStyle("font-size:12px;font-weight:bold");
		row1.appendCellChild(quantityField.getComponent(),1);
		ZKUpdateUtil.setWidth(quantityField.getComponent(), "100%");
		quantityField.addValueChangeListener(this);
		
		addbtn.setLabel("ADD");
		row1.appendCellChild(addbtn,1);
		addbtn.addActionListener(this);
	}
	private void createMainPanel1() {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}
		productColRow = productRows.newRow();

		Label t = new Label("select");
		t.setStyle("font-size:13px;font-weight:bold;color:#317773");
		productColRow.appendCellChild(t, 1);

		t = new Label("Product");
		t.setStyle("font-size:13px;font-weight:bold;color:#317773");
		productColRow.appendCellChild(t, 2);
		
		t = new Label("Using Cylinder");
		t.setStyle("font-size:13px;font-weight:bold;color:#317773");
		productColRow.appendCellChild(t, 1);
		
		t = new Label("On Hand Qty");
		t.setStyle("font-size:13px;font-weight:bold;color:#317773");
		productColRow.appendCellChild(t, 1);
		
		t = new Label("Quantity");
		t.setStyle("font-size:13px;font-weight:bold;color:#317773");
		productColRow.appendCellChild(t, 1);

		t = new Label("Delete");
		t.setStyle("font-size:13px;font-weight:bold;color:#317773");
		productColRow.appendCellChild(t, 1);
		
		t = new Label("Edit");
		t.setStyle("font-size:13px;font-weight:bold;color:#317773");
		productColRow.appendCellChild(t, 1);
		
		grpSelectProd.appendChild(productListPanel);
	    //productListPanel.setStyle("height:180px; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);
		if (updateIndex==-1)
		{
			getproductQtyName(M_Product_ID);
		}
		
		if(m_selectionList.size() > 0)
		{
			m_selectionList.clear();
		}
		if(m_deleteList.size() > 0)
		{
			m_deleteList.clear();
		}

		if(m_editoptionList.size() > 0)
		{
			m_editoptionList.clear();
		}
		
		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			addProductLine1(productLine, i);
		}

	}
	private KeyNamePair[] gettoorgName()
	{
		int Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		String sql = ""
			+"SELECT AD_Org_ID,name  FROM  AD_Org  " +
					" WHERE isactive ='Y' and ad_client_id="+Client_ID
					+" ORDER BY name";
					
		return DB.getKeyNamePairs(sql, true);
	}
	private KeyNamePair[] getproductName()
	{
		String sql = ""
			+"SELECT m_product_id,value||'_'||name  FROM  m_product  " +
					" WHERE versionno ='Gas Cylinder' and isactive='Y' "
					+" ORDER BY name";
					
		return DB.getKeyNamePairs(sql, true);
	}
	
	private BigDecimal getProductusingCy(int Product_ID,int org_id)
	{
		BigDecimal u_singCyqty=Env.ZERO;
		String sql = ""
				+"SELECT sum(case when movementtype like 'Using' then coalesce(qty,0) else 0 end) as usingqty FROM  t_gas_cylinder" +
						" WHERE m_product_id ="+Product_ID
						+" and ad_org_id="+org_id;
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				u_singCyqty=rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
				
		if(u_singCyqty==null)
		{
			u_singCyqty =Env.ZERO;
		}
				
		return u_singCyqty;
	}
	
	private BigDecimal getProductonhandqty(int Product_ID,int org_id)
	{
		BigDecimal on_handqty=Env.ZERO;
		String sql = ""
				+"SELECT sum(coalesce(qty,0)-(case when movementtype like 'Using' then coalesce(qty,0) else 0 end)) as qty FROM  t_gas_cylinder" +
						" WHERE m_product_id ="+Product_ID
						+" and ad_org_id="+org_id;
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				on_handqty=rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
				
		if(on_handqty==null)
		{
			on_handqty =Env.ZERO;
		}
				
		return on_handqty;
	}
	
	private void getproductQtyName(int product_id)
	{
		String Qty = ""+(BigDecimal) quantityField.getValue();
		String using_Cyquantity =""+using_Cy.intValue();
		String onhandquantity =""+onhand_qty.intValue();
		String sql = ""
			+"SELECT m_product_id,name  FROM  m_product" +
					" WHERE m_product_id ="+product_id
					+" ORDER BY name";
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector line=new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(Qty);
				line.add(using_Cyquantity);
				line.add(onhandquantity);
				productList.add(line);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
					
	}
	
	
	private void clear(){
	}
	@Override
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
		System.out.println("value Change::"+value);
		qty = (BigDecimal) quantityField.getValue();
		
		if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				tocbpartnerField.setValue(value);
				c_bpartner_id= ((Integer)value).intValue();
			}
			else {
				c_bpartner_id=0;
			}
		}
		/*if (name.equals("AD_ToOrg_ID"))
		{
			if(value !=null)
			{
				toOrgField.setValue(value);
				AD_ToOrg_ID= ((Integer)value).intValue();
			}	else {
				AD_ToOrg_ID=0;
			}
		}*/
		
	}
	
	public int getStatusID()
	{
		return statusID;
	}
	
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}

	@Override
	public void onEvent(Event e) throws Exception {
		// TODO Auto-generated method stub
 		log.config(e.getName());
		Object source = e.getTarget();
		if(source == productField)
		{
			M_Product_ID=0;
			using_Cy=Env.ZERO;
			onhand_qty=Env.ZERO;
			ListItem listitemprod =productField.getSelectedItem();
			KeyNamePair productFieldKeyNamePair = null;
			Object productFieldvalue=null;
			
			if (listitemprod != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemprod.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				M_Product_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}

			if (M_Product_ID <= 0) {
				productField.setValue("");
				FDialog.error(m_WindowNo, form, "Error", "Enter Correct Product");
				return;
			}
			using_Cy= getProductusingCy(M_Product_ID,AD_Org_ID);
			usingCyTextBox.setValue(""+using_Cy.intValue());
			
			onhand_qty= getProductonhandqty(M_Product_ID,AD_Org_ID);
			onHandQtyTextBox.setValue(""+onhand_qty.intValue());
			
		}
		else if (source == movementTypeField)
		{
			movementtypeFieldvalue="";
	    	AD_Client_ID=0;
	    	AD_ToOrg_ID=0;
	    	c_bpartner_id=0;
	    	
	    	ListItem listitemmovementtype = movementTypeField.getSelectedItem();
	    	Object mmovementtypeFieldvalue=null;
	    	if (listitemmovementtype!=null)
	    	{
	    		mmovementtypeFieldvalue=listitemmovementtype.getValue();
	    		movementtypeFieldvalue=mmovementtypeFieldvalue.toString();
	    		
	    	}
    		if(movementtypeFieldvalue.equals("Movement"))
    		{
    			toOrgField.setVisible(true);
    			toOrgField.setEnabled(true);
    			tocbpartnerField.setVisible(false);
    			tocbpartnerField.setReadWrite(false);
    			tocbpartnerField.setValue(null);
    			c_bpartner_id=0;
    		}else if(movementtypeFieldvalue.equals("Return"))
    		{
    			tocbpartnerField.setVisible(true);
    			tocbpartnerField.setReadWrite(true);
    			toOrgField.setVisible(false);
    			toOrgField.setEnabled(false);
    			toOrgField.setValue(null);
    			AD_ToOrg_ID=0;
    		}else
    		{
    			AD_ToOrg_ID=0;
    			toOrgField.setEnabled(false);
    			toOrgField.setVisible(false);
    			toOrgField.setValue(null);
    			c_bpartner_id=0;
    			tocbpartnerField.setReadWrite(false);
    			tocbpartnerField.setVisible(false);
    			tocbpartnerField.setValue(null);
    		}
    		
			
		}
		else if(source == toOrgField)
		{
			AD_ToOrg_ID=0;
			ListItem listitemorgto =toOrgField.getSelectedItem();
			KeyNamePair orgtoFieldKeyNamePair = null;
			Object orgtoFieldvalue=null;
			
			if (listitemorgto != null)
			{
				orgtoFieldKeyNamePair = (KeyNamePair)listitemorgto.getValue();
				orgtoFieldvalue= orgtoFieldKeyNamePair.getKey();
				AD_ToOrg_ID=Integer.valueOf( orgtoFieldvalue+"").intValue();
			}
			if (AD_ToOrg_ID <= 0) {
				toOrgField.setValue("");
				FDialog.error(m_WindowNo, form, "Error", "Enter Correct Organization");
				return;
			}
			
		}
		else if(m_editoptionList.contains(source))
		{
			int loc = m_editoptionList.indexOf(source);
			updateIndex = loc;
			Vector productLine = (Vector) productList.get(loc);
			
			int product_Id = (Integer)   productLine.get(0);
			M_Product_ID=product_Id;
			MProduct product = new MProduct(Env.getCtx(), product_Id, null);
			String mpcodename=""+product.getValue()+"_"+product.getName();
			productField.setValue(mpcodename);
			
			String using_cyqty = "" +using_CyList.get(loc);
			using_Cy=new BigDecimal(using_cyqty);
			String editusingcyqty= "" +using_Cy.intValue();
			usingCyTextBox.setValue(editusingcyqty);
			
			String onha_ndqty = "" +onhand_QtyList.get(loc);
			onhand_qty=new BigDecimal(onha_ndqty);
			String editonhandqty= "" +onhand_qty.intValue();
			onHandQtyTextBox.setValue(editonhandqty);
	
			String lineqty = "" +productLine.get(2);
			quantityField.setValue(lineqty);
			qty=new BigDecimal(lineqty);
			
			productList.remove(loc);
			m_productList.remove(loc);
			m_QtyList.remove(loc);
			using_CyList.remove(loc);
			onhand_QtyList.remove(loc);
			m_deleteList.remove(loc);
			m_selectionList.remove(loc);
			m_editoptionList.remove(loc);
			createMainPanel1();
			addbtn.setLabel("Update");

		}
		else if (source == addbtn) {
			updateIndex=-1;
			addbtn.setLabel("Add");
			int usingCy_quantity = using_Cy.intValue();
			int onhand_quantity = onhand_qty.intValue();
			
			if (M_Product_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Select Product");
				return;
		}
			if (qty==Env.ZERO || qty==null||qty.intValue()<= 0||qty.compareTo(Env.ZERO) <= 0||qty.scale() > 0)
			{
				if (qty==null||qty==Env.ZERO)
				{
					FDialog.error(m_WindowNo, form, "Error", "Quantity not found.");
					return;
				}else if(qty.scale() > 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Qty contains a fraction.");
					return;
				}
				else
				{
					FDialog.error(m_WindowNo, form, "Error", "Quantity Must Be Greater Than Zero.");
					return;
				}
				
			}
			if (movementtypeFieldvalue.equals("Movement"))
			{
				if(AD_ToOrg_ID== AD_Org_ID)
				{
					FDialog.error(m_WindowNo, form, "Error", "Please Don't Move to Same Organization,change ToOrganization,Where You Want to Move.");
					return;	
				}
				if(AD_ToOrg_ID<= 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "To Organization not found.");
					return;	
				}
				if(qty.intValue()>onhand_quantity)
				{
					FDialog.error(m_WindowNo, form, "Error", "The Product does not have enough onhand quantity for movement,Quantity must be less than or equal onhand quantity.");
					return;
					
				}
			}else if (movementtypeFieldvalue.equals("Return"))
			{
				if(c_bpartner_id<= 0)
				{
					FDialog.error(m_WindowNo, form, "Error", "Supplier To not found.");
					return;	
				}
				if(qty.intValue()>onhand_quantity)
				{
					FDialog.error(m_WindowNo, form, "Error", "The Product does not have enough onhand quantity for return,Quantity must be less than or equal onhand quantity.");
					return;
					
				}
			}else
			{
				if(qty.intValue()>usingCy_quantity)
				{
					FDialog.error(m_WindowNo, form, "Error", "The Product does not have enough using cylinder for In,Quantity must be less than or equal using cylinder.");
					return;
					
				}
				
			}
			
			if (M_Product_ID > 0) {

				if (m_productList.contains(M_Product_ID)) {
					try {
						FDialog.ask(m_WindowNo, form, "Product already exist,Do you want to Replace?", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									for (int i = 0; i < productList.size(); i++) {
										Vector productLine = (Vector) productList.get(i);
										int productId=0;
										productId = (Integer)   productLine.get(0);

										if (productId==M_Product_ID)
										{
											productList.remove(i);
											m_productList.remove(i);
											m_QtyList.remove(i);
											using_CyList.remove(i);
											onhand_QtyList.remove(i);
											m_deleteList.remove(i);
											m_selectionList.remove(i);
											m_editoptionList.remove(i);
											
										}
									}

									createMainPanel1();
									m_productList.add(new Integer(M_Product_ID));
									m_QtyList.add(""+(BigDecimal)qty);
									using_CyList.add(""+(BigDecimal)using_Cy);
									onhand_QtyList.add(""+(BigDecimal)onhand_qty);
									M_Product_ID = 0;
									using_Cy=Env.ZERO;
									onhand_qty=Env.ZERO;
									qty=Env.ZERO;
									updateIndex=-1;
									usingCyTextBox.setValue("");
									onHandQtyTextBox.setValue("");
									productField.setValue("");
									quantityField.setValue(null);
									
								} else {
									return;	
								}
							}
						});
					} catch (Exception e2) {
						// TODO: handle exception
					}
				}else
				{
					createMainPanel1();
					m_productList.add(new Integer(M_Product_ID));
					m_QtyList.add(""+(BigDecimal)qty);
					using_CyList.add(""+(BigDecimal)using_Cy);
					onhand_QtyList.add(""+(BigDecimal)onhand_qty);
					M_Product_ID = 0;
					using_Cy=Env.ZERO;
					onhand_qty=Env.ZERO;
					qty=Env.ZERO;
					updateIndex=-1;
					productField.setValue("");
					usingCyTextBox.setValue("");
					onHandQtyTextBox.setValue("");
					quantityField.setValue(null);
					
				}

			} 
		}
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// need to de-select the others in group
			if (source instanceof Radio) {
				// find Button Group
				Iterator it = m_buttonGroups.values().iterator();

				while (it.hasNext()) {
					Radiogroup group = (Radiogroup) it.next();
					Enumeration en = (Enumeration) group.getChildren();

					while (en.hasMoreElements()) {
						// We found the group
						if (source == en.nextElement()) {
							Enumeration info = (Enumeration) group.getChildren();

							while (info.hasMoreElements()) {
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}

		} // JCheckBox or JRadioButton
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			gascylindercalculation_isCheck();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} 
		
	}
	
	
	private void addProductLine1(Vector productLine, int i) {
		int productId = 0;
		String Qty = "";
		String cy_usingquantity = "";
		String on_handquantity = "";
		
		productId = (Integer)   productLine.get(0);
		MProduct product = new MProduct(Env.getCtx(), productId, null);
		Qty = ""+productLine.get(2);
		cy_usingquantity = ""+productLine.get(3);
		on_handquantity = ""+productLine.get(4);
		
		if (product == null)
			return;
		addDisplay1(product,cy_usingquantity,on_handquantity,Qty,i);
	}
	private void addDisplay1(MProduct product,String cy_usingquantity,String on_handquantity,String Qty, int i) {

		productRow = productRows.newRow();
		

		boolean selected = true;
		Checkbox cb = new  Checkbox();
		cb.setSelected(true);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb, 1);

		// Add to List & display
		int M_Product_ID = product.get_ID();
		String productName = product.getName();
		//m_productList.add(new Integer(M_Product_ID));

		// add product Name
		String pname = product.getValue() + "-" + productName;
		Label label = new Label(pname);
		// Label label = new Label(product.getValue());
		label.setTooltiptext(productName);
		productRow.appendCellChild(label, 2);
		
		// add  usingcy
		Label labelusingcyquantity = new Label(cy_usingquantity);
		labelusingcyquantity.setTooltiptext("Using Cylinder:  " + cy_usingquantity); // 11 May 10
		productRow.appendCellChild(labelusingcyquantity, 1);
		
		// add  onhandQty
		Label labelon_handquantity = new Label(on_handquantity);
		labelon_handquantity.setTooltiptext("On Hand Quantity:  " + on_handquantity); // 11 May 10
		productRow.appendCellChild(labelon_handquantity, 1);
		
		// add  Qty
		Label labelQty = new Label(Qty);
		labelQty.setTooltiptext("Quantity:  " + Qty); // 11 May 10
		productRow.appendCellChild(labelQty, 1);		
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		m_deleteList.add(db);
		productRow.appendCellChild(db, 1);
		
		Button editbtn = new Button("Edit");
		editbtn.setStyle("font-weight: bold;color: blue ; ");
		editbtn.addActionListener(this);
		m_editoptionList.add(editbtn);
		productRow.appendCellChild(editbtn, 1);
	
	} 
	
	private void cmd_selection(Object source) {

		if (m_deleteList.contains(source)) {
			int loc = m_deleteList.indexOf(source);

			try {
				FDialog.ask(m_WindowNo, form, "Do you want to delete?", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							m_selectionList.remove(loc);
							m_deleteList.remove(loc);
							m_editoptionList.remove(loc);
							productList.remove(loc);
							m_QtyList.remove(loc);
							using_CyList.remove(loc);
							onhand_QtyList.remove(loc);
							m_productList.remove(loc);
							createMainPanel1();
							//enableOK();

						} else {
							Checkbox db = (Checkbox) m_deleteList.get(loc);
							db.setSelected(false);
						}
					}
				});
			} catch (Exception e2) {
				// TODO: handle exception
			}

		}

		log.log(Level.SEVERE, "not found - " + source);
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
	
	}//	isSelected
	
	private void gascylindercalculation_isCheck() {
		int AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
		if (AD_Org_ID<=0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Organization not found.");
			return;
		}

		if(productList.size()<=0 && m_productList.size()<=0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Please Add Product Properly,Product not found.");
			return;
		}
		if (m_QtyList.size()<=0)
		{
			FDialog.error(m_WindowNo, form, "Error", "Quantity not found.");
			return;
		}
		
		 for (String QtyList : m_QtyList) {
	        	int quantit_y = Integer.parseInt(QtyList);
	           if(quantit_y<0)
	           {
	        	   FDialog.error(m_WindowNo, form, "Error", "QuantityList Must Be Greater Than Zero.");
	        	   return;
	           }
	        }
		
		if (movementtypeFieldvalue.equals("Movement"))
		{
			if(AD_ToOrg_ID== AD_Org_ID)
			{
				FDialog.error(m_WindowNo, form, "Error", "Please Don't Move to Same Organization,change ToOrganization,Where You Want to Move.");
				return;	
			}
			
			if(AD_ToOrg_ID<= 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "To Organization not found.");
				return;	
			}
	        for (int i = 0; i < m_productList.size(); i++) {
	        	if (isSelectionSelected(m_selectionList.get(i)))
		    	{
		        	String  Movequantityvalue = m_QtyList.get(i);
		        	BigDecimal Movelistqty = new BigDecimal(Movequantityvalue);
		        	String  Moveonhand_Qtyvalue = onhand_QtyList.get(i);
		        	BigDecimal Movelistonhand_Qty = new BigDecimal(Moveonhand_Qtyvalue);
		           if(Movelistqty.compareTo(Movelistonhand_Qty) > 0)
		           {
		        	   int m_productList_id=m_productList.get(i);
		        	   MProduct product = new MProduct(Env.getCtx(), m_productList_id, null);
		        	   String mpcodename=""+product.getValue()+"_"+product.getName();
					   FDialog.error(m_WindowNo, form, "Error,"+mpcodename+ " does not have enough onhand quantity for movement,Quantity must be less than or equal onhand quantity(onhand quantity :"+Movelistonhand_Qty.intValue()+").");
						return;
						
					}
	        		
		    	}
	        }

		}else if (movementtypeFieldvalue.equals("Return"))
		{
			if(c_bpartner_id<= 0)
			{
				FDialog.error(m_WindowNo, form, "Error", "Supplier To not found.");
				return;	
			}
	        for (int i = 0; i < m_productList.size(); i++) {
	        	if (isSelectionSelected(m_selectionList.get(i)))
		    	{
		        	String  quantityvalue = m_QtyList.get(i);
		        	BigDecimal listqty = new BigDecimal(quantityvalue);
		        	String  onhand_Qtyvalue = onhand_QtyList.get(i);
		        	BigDecimal listonhand_Qty = new BigDecimal(onhand_Qtyvalue);
		           if(listqty.compareTo(listonhand_Qty) > 0)
		           {
		        	   int rm_productList_id=m_productList.get(i);
		        	   MProduct rproduct = new MProduct(Env.getCtx(), rm_productList_id, null);
		        	   String rmpcodename=""+rproduct.getValue()+"_"+rproduct.getName();
					   FDialog.error(m_WindowNo, form, "Error,"+rmpcodename+ " does not have enough onhand quantity for return,Quantity must be less than or equal onhand quantity(onhand quantity :"+listonhand_Qty.intValue()+").");
						return;
						
					}
	        		
		    	}
	        }
		}else
		{
	        for (int i = 0; i < m_productList.size(); i++) {
	        	if (isSelectionSelected(m_selectionList.get(i)))
		    	{
		        	String  usingquantityvalue = m_QtyList.get(i);
		        	BigDecimal usinglistqty = new BigDecimal(usingquantityvalue);
		        	String  using_Cyvalue = using_CyList.get(i);
		        	BigDecimal listusing_Cy_Qty = new BigDecimal(using_Cyvalue);
		           if(usinglistqty.compareTo(listusing_Cy_Qty) > 0)
		           {
		        	   int cy_productList_id=m_productList.get(i);
		        	   MProduct cyproduct = new MProduct(Env.getCtx(), cy_productList_id, null);
		        	   String cypcodename=""+cyproduct.getValue()+"_"+cyproduct.getName();
					   FDialog.error(m_WindowNo, form, "Error,"+cypcodename+ " does not have enough using cylinder for In,Quantity must be less than or equal using cylinder(Using Cylinder :"+listusing_Cy_Qty.intValue()+").");
						return;
						
					}
	        		
		    	}
	        }
			
		}
		
		
			try 
			{

				FDialog.ask(m_WindowNo, form,"", "Do you want to save ?", new Callback<Boolean>() {
					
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
			// TODO: handle exception
			}
		
	}
	private void cmd_save() throws Exception{
		Boolean iscommit=true;
		info = "";
		try
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("EGCCalculation"), true);
			System.out.println("WEmptyGasCylinderCalculation.java=====trx.getTrxName()::"+get_TrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}
			if (trx.isActive()) {
			    
			    for(int i = 0; i < m_productList.size(); i++)
			    {
			    	if (isSelectionSelected(m_selectionList.get(i)))
			    	{

				    	BigDecimal mvqty= Env.ZERO;
				    	mvqty=new BigDecimal(m_QtyList.get(i));	
				    	String movementType="" +movementTypeField.getValue(); 
				    	
					    if(movementType.equals("Movement") || movementType.equals("In"))
					    {
					    	for (int j=0;j<2;j++)
					    	{
					    		X_T_Gas_Cylinder GasCylinder=new X_T_Gas_Cylinder(Env.getCtx(),0,get_TrxName());
					    		if (j==0)
					    		{
							    	GasCylinder.setAD_Org_ID(AD_Org_ID);
							    	GasCylinder.setM_Product_ID(m_productList.get(i));
								    Timestamp assign_Date=(Timestamp)dateField.getValue();
								    GasCylinder.setDate1(assign_Date);
								    if (movementType.equals("Movement"))
								    {
								    	GasCylinder.setMovementType(movementType);
								    	GasCylinder.setAD_OrgTo_ID(AD_ToOrg_ID);
								    }else
								    {
								    	GasCylinder.setMovementType("Using");
								    }
								    GasCylinder.setQty(mvqty.multiply(new BigDecimal(-1)));
								    String driverName=driverNameTextBox.getValue();
								    GasCylinder.setDriverName(driverName);
								    String mobileno=mobilenoTextBox.getValue();
								    GasCylinder.setMobileNumber(mobileno);
								    String note=noteTextBox.getValue();
								    GasCylinder.setNote(note);
								    
					    			
					    		}else
					    		{
								    if (movementType.equals("Movement"))
								    {
								    	GasCylinder.setAD_Org_ID(AD_ToOrg_ID);
								    	GasCylinder.setMovementType(movementType);
								    	GasCylinder.setAD_OrgTo_ID(AD_Org_ID);
								    }else
								    {
								    	GasCylinder.setAD_Org_ID(AD_Org_ID);
								    	GasCylinder.setMovementType(movementType);
								    	
								    }
							    	GasCylinder.setM_Product_ID(m_productList.get(i));
								    Timestamp assign_Date=(Timestamp)dateField.getValue();
								    GasCylinder.setDate1(assign_Date);
								    GasCylinder.setQty(mvqty);
								    String driverName=driverNameTextBox.getValue();
								    GasCylinder.setDriverName(driverName);
								    String mobileno=mobilenoTextBox.getValue();
								    GasCylinder.setMobileNumber(mobileno);
								    String note=noteTextBox.getValue();
								    GasCylinder.setNote(note);
								    
					    			
					    		}
					    		
								if(!GasCylinder.save()){
									info=info+"<br><font color=red> @ERROR@ Gas_Cylinder No : "+GasCylinder.getT_Gas_Cylinder_ID()+" can not be saved.</font>";
									iscommit=false;
								}	
					    	}
					    	
					    }
					    else
					    {
					    	X_T_Gas_Cylinder GasCylinder=new X_T_Gas_Cylinder(Env.getCtx(),0,get_TrxName());
					    	GasCylinder.setAD_Org_ID(AD_Org_ID);
					    	GasCylinder.setM_Product_ID(m_productList.get(i));
						    Timestamp assign_Date=(Timestamp)dateField.getValue();
						    GasCylinder.setDate1(assign_Date);
						    GasCylinder.setMovementType(movementType);
						    GasCylinder.setQty(mvqty.multiply(new BigDecimal(-1)));
						    GasCylinder.setC_BPartner_ID(c_bpartner_id);
						    String driverName=driverNameTextBox.getValue();
						    GasCylinder.setDriverName(driverName);
						    String mobileno=mobilenoTextBox.getValue();
						    GasCylinder.setMobileNumber(mobileno);
						    String note=noteTextBox.getValue();
						    GasCylinder.setNote(note);
						    
							if(!GasCylinder.save()){
								info=info+"<br><font color=red> @ERROR@ Gas_Cylinder No : "+GasCylinder.getT_Gas_Cylinder_ID()+" can not be saved.</font>";
								iscommit=false;
							}  
					    }	    
				    
			    	}
			    }
				
				if (iscommit==true) {
					trx.commit();
					try {
						clear();
						//SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}					
					//FDialog.info(m_WindowNo, this, "Assignement Saved Successfully.");

				}
				else {
					isSave = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
						//FDialog.info(m_WindowNo, this, "info", info+ e1.getMessage());
					}
					//System.out.println("Transaction has rollbacked");
					iscommit=false;
					info =info+ "<br><font color=red>Error: Transaction has rollbacked. Document Not Saved. Please try again.</font>";
					//FDialog.info(m_WindowNo, this, "info", info);
				}
		    
			}else { // Transaction is not active
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				//System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				iscommit=false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				//FDialog.info(m_WindowNo, this, "info", info);
			}
		}catch(Exception e)
		{
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			iscommit=false;
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
	
		}
		finally
		{
			if (trx != null)
				trx.close();
			
			set_TrxName(null);
			if(iscommit) {
				FDialog.info(m_WindowNo, form, "Saved Successfully.");
				SessionManager.getAppDesktop().closeActiveWindow();
			}
			else {
				FDialog.error(m_WindowNo, form, "Error", info);
			}
		}
		
	}
	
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
