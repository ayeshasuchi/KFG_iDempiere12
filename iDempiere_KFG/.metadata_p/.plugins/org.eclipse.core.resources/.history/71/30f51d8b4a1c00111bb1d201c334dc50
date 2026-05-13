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
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPaymentTerm;
import org.compiere.model.MQuery;
import org.compiere.model.MRequisition;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWindow;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_LT_Analysis;
import org.compiere.model.X_LT_AnalysisLine;
import org.compiere.model.X_T_Bill_Checking;
import org.compiere.model.X_T_Bill_MR;
import org.compiere.model.X_T_MPF_Registration;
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


public class WAnalysisToCornPO implements IFormController, EventListener<Event>,ValueChangeListener
{

	private static CLogger log = CLogger.getCLogger(WAnalysisToCornPO.class);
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
	
	private Listbox orgField = null;
	private Listbox wareHouseField = null;
	private WSearchEditor bpartnerSearch = null;
	
	private WSearchEditor reqSearch = null;
	
	private WDateEditor orderDateField = new WDateEditor();
	
	private WNumberEditor quantityField = null;
	//private WNumberEditor rcvquantityField = null;
	private WNumberEditor priceField = null;
	
	
	public WAnalysisToCornPO() 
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
					createPO(productLine);
					if(isEntered  == true)
						addReceiveLines();
					
					if(C_Order_ID > 0)
					{
						/*
						MQuery query = new MQuery("C_Order");
						query.addRestriction("C_Order_ID", MQuery.EQUAL, C_Order_ID);
						query.setRecordCount(1);
						int AD_WindowNo =getAD_Window_ID("C_Order", false);
						int LT_Analysis_ID = (int) productLine.get(0);
						X_LT_Analysis anlysis= new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID,get_TrxName());
						anlysis.setC_Order_ID(C_Order_ID);
						if(anlysis.save())
							AEnv.zoom (AD_WindowNo, query);
							
						MQuery query = new MQuery("C_Order");
						query.addRestriction("C_Order_ID", MQuery.EQUAL, C_Order_ID);
						query.setRecordCount(1);
						int AD_WindowNo =getAD_Window_ID("C_Order", false);
						int LT_Analysis_ID = (int) productLine.get(0);
						X_LT_Analysis anlysis= new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID,get_TrxName());
						anlysis.setC_Order_ID(C_Order_ID);
						if(anlysis.save())
							AEnv.zoom (AD_WindowNo, query);
						*/
						
						
						
					}
				
				}
				
				
			}
		}
		else if(source instanceof Listbox)
		{
			for(int i=0;i<saveList.size();i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				Listbox orgBox = (Listbox)productLine.get(6);
				if(source == orgBox)
				{
					int AD_Org_ID=0;
					ListItem listitemOrg = (ListItem)orgBox.getSelectedItem();
					Object orgFieldvalue =null;
					KeyNamePair warehouseFieldKeyNamePair = null;
					if (listitemOrg != null)
					{
						warehouseFieldKeyNamePair = (KeyNamePair)listitemOrg.getValue();
						orgFieldvalue= warehouseFieldKeyNamePair.getKey();
						AD_Org_ID=Integer.valueOf( orgFieldvalue+"").intValue();
					}
					
					
					Listbox warehouseBox = (Listbox)productLine.get(1);
					KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
					warehouseBox.removeAllItems();
					for (int j = 0; j < keyNamePair.length; j++)
					{
						warehouseBox.appendItem(keyNamePair[j].getName(), keyNamePair[j]);
					}


					
					/*
					ListItem listItembankAcc = orgField.getSelectedItem();
					Object bankAccFieldvalue =null;
					KeyNamePair bankAccFieldvalueKeyNamePair = null;
					int AD_Org_ID=0;

					if (listItembankAcc != null)
					{
						bankAccFieldvalueKeyNamePair = (KeyNamePair)listItembankAcc.getValue();
						bankAccFieldvalue= bankAccFieldvalueKeyNamePair.getKey();
						AD_Org_ID=Integer.valueOf( bankAccFieldvalue+"").intValue();
					}
					*/
					
				}
			}
			
		}
	}
	
	Boolean icommit = true;
	Boolean isEntered = true;
	private String createPO(Vector line)
	{
	
		int M_Warehouse_ID = 0;
		int AD_Org_ID = 0;
		int C_BPartner_ID = 0;
		int M_Requisition_ID = 0;
		int LT_Analysis_ID = 0;
		info = "";
		isEntered = true;
		
		
		
		LT_Analysis_ID = (int) line.get(0);
		X_LT_Analysis anlysis= new X_LT_Analysis(Env.getCtx(), LT_Analysis_ID,get_TrxName());
		
		
		Listbox orgBox = (Listbox)line.get(6);
		ListItem listitemOrg = (ListItem)orgBox.getSelectedItem();
		Object orgFieldvalue =null;
		KeyNamePair orgFieldKeyNamePair = null;
		if (listitemOrg != null)
		{
			orgFieldKeyNamePair = (KeyNamePair)listitemOrg.getValue();
			orgFieldvalue= orgFieldKeyNamePair.getKey();
			AD_Org_ID=Integer.valueOf( orgFieldvalue+"").intValue();
		}
		if(AD_Org_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please select organization.");
			isEntered = false;
			return "";
		}
		
		
		
		
		
		Listbox warehouseBox = (Listbox)line.get(1);
		ListItem listitemWarehouse = (ListItem)warehouseBox.getSelectedItem();
		Object warehouseFieldvalue =null;
		KeyNamePair warehouseFieldKeyNamePair = null;
		if (listitemWarehouse != null)
		{
			warehouseFieldKeyNamePair = (KeyNamePair)listitemWarehouse.getValue();
			warehouseFieldvalue= warehouseFieldKeyNamePair.getKey();
			M_Warehouse_ID=Integer.valueOf( warehouseFieldvalue+"").intValue();
		}
		if(M_Warehouse_ID <= 0)
		{
			FDialog.error(m_WindowNo, form, "Error","Please select warehouse.");
			isEntered = false;
			return "";
		}
		
		
		WSearchEditor bpSearch = (WSearchEditor)line.get(2);
		if(bpSearch.getValue() != null)
		{
			C_BPartner_ID = (int) bpSearch.getValue();
		}
		else
		{
			FDialog.error(m_WindowNo, form, "Error","Please select business partner.");
			isEntered = false;
			return "";
		}
		
		WSearchEditor reqSearch = (WSearchEditor)line.get(7);
		if(reqSearch.getValue() != null)
		{
			M_Requisition_ID = (int) reqSearch.getValue();
		}
		else
		{
			FDialog.error(m_WindowNo, form, "Error","Please Select Requisition.");
			isEntered = false;
			return "";
		}
		
		
		
		
		
		WDateEditor dateeditor = (WDateEditor)line.get(3);
		if((Timestamp) dateeditor.getValue() == null)
		{
			FDialog.error(m_WindowNo, form, "Error","Please select date.");
			isEntered = false;
			return "";
		}
		
		
		WNumberEditor qtyeditor = (WNumberEditor)line.get(4);
		if(qtyeditor.getValue() == null)
		{
			FDialog.error(m_WindowNo, form, "Error","Please enter quantity.");
			isEntered = false;
			return "";
		}
		BigDecimal qty = (BigDecimal) qtyeditor.getValue();
		if(qty.compareTo(Env.ZERO) != 1 )
		{
			FDialog.error(m_WindowNo, form, "Error","Quantity should be greater than zero.");
			isEntered = false;
			return "";
		}

		WNumberEditor priceeditor = (WNumberEditor)line.get(5);
		if(priceeditor.getValue() == null)
		{
			FDialog.error(m_WindowNo, form, "Error","Please enter price.");
			isEntered = false;
			return "";
		}
		BigDecimal price = (BigDecimal) priceeditor.getValue();
		if(price.compareTo(Env.ZERO) != 1 )
		{
			FDialog.error(m_WindowNo, form, "Error","Price should be greaer than zero.");
			isEntered = false;
			return "";
		}
		
		
		
		MRequisition  req = new MRequisition(Env.getCtx(), M_Requisition_ID, get_TrxName());
		
				
		//int AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");		
		
		MOrder poOrdr = new MOrder(Env.getCtx(), 0, get_TrxName());
		poOrdr.setAD_Org_ID(AD_Org_ID);
		poOrdr.setM_Warehouse_ID(M_Warehouse_ID);
		poOrdr.setC_BPartner_ID(C_BPartner_ID);
		poOrdr.setDateOrdered((Timestamp) dateeditor.getValue());
		poOrdr.setDescription(anlysis.getNote());
		poOrdr.setIsSOTrx(false);
		poOrdr.setC_DocType_ID(1000016);
		poOrdr.setC_DocTypeTarget_ID(1000016);
		poOrdr.setPOReference(req.getDocumentNo());
		if(!poOrdr.save())
		{
			info=info+" <br><font color=red>@ERROR@ PO is not create for Analysis No : "+anlysis.getLT_Analysis_ID()+".</font>";
			FDialog.error(m_WindowNo, form, "Error",info);
			return info;
			
		}
		else
		{
			BigDecimal lineNetAmt = Env.ZERO;
			BigDecimal grandTotal  = Env.ZERO;
			C_Order_ID = poOrdr.get_ID();
			MOrderLine mOrderLine=null;
			mOrderLine=new MOrderLine(poOrdr);
			mOrderLine.setAD_Org_ID(AD_Org_ID);
			mOrderLine.setM_Product_ID(1003006);
			mOrderLine.setM_AttributeSetInstance_ID(0);
			mOrderLine.setQty(qty);
			mOrderLine.setLine(10);
			mOrderLine.setM_Warehouse_ID(M_Warehouse_ID);
			mOrderLine.setPrice(price);
			mOrderLine.setPriceActual(price);
			mOrderLine.setPriceList(price);
			mOrderLine.setPriceLimit(price);
			mOrderLine.setC_Tax_ID(1000005);
			if(!mOrderLine.save())
			{
				icommit=false;
				//System.out.println("SO Line not saved yyy");
				info=info+"\n<font color=red size=3>Error : PurchaseOrder :"+poOrdr.getDocumentNo()+ "(Line Not Saved) Not Completed.\n"+"" +
				"The reason May be:"+Msg.translate(Env.getCtx(),poOrdr.getProcessMsg())+"\n Please Contact System Admin\n";
			}
			else
			{
				lineNetAmt=mOrderLine.getLineNetAmt();
				grandTotal=grandTotal.add(lineNetAmt);
				if(grandTotal.compareTo(Env.ZERO)>0)
				{
					poOrdr.setGrandTotal(grandTotal);	
					if(poOrdr.save())
					{
						poOrdr.setDocAction(MOrder.DOCACTION_Complete);
						poOrdr.processIt(MOrder.DOCACTION_Complete);
						if(!poOrdr.save())
						{	
							
							icommit=false;
						}
						
					}
				}
				
			}
			
			
		}
		
		if(icommit == true)
		{
			anlysis.setC_Order_ID(C_Order_ID);
			if(!anlysis.save())
			{
				icommit=false;
				info=info+"\n Analysis Not Updated";
			}
		}
		if(icommit==false)
		{
			FDialog.error(m_WindowNo, form, "Information",info);
			return "";
		}
		else
		{
			FDialog.info(m_WindowNo, form, "Information","Order completed. PO No: " + poOrdr.getDocumentNo());
			return "";
		}
		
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
	

	
	@Override
	public void valueChange(ValueChangeEvent e) 
	{
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);
		/*
		if(((String)name).equals("quantityField"))
		{
			for(int i = 0; i< saveList.size() ; i++)
			{
				Vector productLine=(Vector)saveList.get(i);
				WNumberEditor qtyeditor = (WNumberEditor)productLine.get(4);
				if(qtyeditor.getValue() == null)
				{
					return;
				}
				BigDecimal qty = (BigDecimal) qtyeditor.getValue();
				if(qty.compareTo(Env.ZERO) != 1 )
				{
					FDialog.error(m_WindowNo, form, "Error","Quantity should be greater than zero.");
					isEntered = false;
					return;
				}
				
				Vector billLine = (Vector)bill_List.get(i);
				int temp_ID = (int) billLine.get(0);
				ArrayList AnalysisLines = getAnalysisLines(temp_ID);
				if(AnalysisLines.size() > 0)
				{
					for(int j = 0; j < AnalysisLines.size() ; j++)
					{
						int lt_analysisline_id = (int) AnalysisLines.get(j);
						X_LT_AnalysisLine aline = new X_LT_AnalysisLine(Env.getCtx(),lt_analysisline_id,null);
						BigDecimal testResult = new BigDecimal(aline.getTestResult());
						if(testResult.compareTo(Env.ZERO) == 1)
						{
							
							
						}
						
						
					}
				}
				
			}
			
		}
		*/
		
	}
	
	
	private ArrayList getAnalysisLines(int M_Analysis_ID)
	{
		ArrayList AnalysisLines = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT lt_analysisline_id FROM lt_analysisline WHERE lt_analysis_id = " +M_Analysis_ID);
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

		
		t = new Label("Supplier Details");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Requisition");
		t.setStyle("font-weight:bold;color=blue");
		rcvProductColRow.appendCellChild(t,2);
		
		/*
		t = new Label("Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		*/
		
		
		t = new Label("Organization");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Warehouse");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Business Partner");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("PO Date");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		t = new Label("Quantity");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		
		/*
		t = new Label("Net Received Qty");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,1);
		*/
		
		t = new Label("Price");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		

		t = new Label("Create PO");
		t.setStyle("font-weight:bold");
		rcvProductColRow.appendCellChild(t,2);
		
		grpReceivePanel.getChildren().clear();

		grpReceivePanel.appendChild(rcvDataListPanel);
		rcvDataListPanel.setStyle("height:98%; width:100%; overflow:auto");
		rcvDataListPanel.appendChild(rcvProductLayout);

		String title1="Passed Test Information";
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), title1));
		grpReceivePanel.appendChild(title);
		
		bill_List=getALLResult();
		for(int i=0;i<bill_List.size();i++){
			Vector productLine = (Vector)bill_List.get(i);
			int temp_ID = (int) productLine.get(0);
			if(temp_ID > 0)
				addExistDisplay(productLine);
		}
	}
	
	private ArrayList getALLResult(){
		ArrayList data1=new ArrayList();
		int AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");

		String sql = " select lt_analysis_id,SPLIT_PART(note, '||', 1),date1 "
				+ " from lt_analysis where status = 'P' "
				+ " and note like '%OnSpotPo%' and C_Order_ID is null " 
				//+ " and ad_org_id = " + AD_Org_ID
				+ " ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getDate(3));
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
		
		
		X_LT_Analysis anlysis = new X_LT_Analysis(Env.getCtx(),temp_ID ,get_TrxName());
		

		
		
		Label mpfNO = new Label("" + temp_ID);
		rcvProductColRow.appendCellChild(mpfNO,1);
			
		Label tokenNO = new Label("" + anlysis.getUnloading_Point());
		rcvProductColRow.appendCellChild(tokenNO,1);
		
		
		Label to_Account = new Label(""+(String) productLine.get(1));
		rcvProductColRow.appendCellChild(to_Account,2);
		

		
		
		MLookup lookupREQ = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 11477, DisplayType.Search);
		reqSearch = new WSearchEditor("M_Requisition_ID", true, false, true, lookupREQ);
		rcvProductColRow.appendCellChild(reqSearch.getComponent(),2);
		
		
		//Label bpdetails = new Label("" + productLine.get(2));
		//rcvProductColRow.appendCellChild(bpdetails,1);
		
		orgField  = new Listbox();
		orgField.setRows(1);
		orgField.setMold("select");
		KeyNamePair[] orgkeyNamePair = getOrganizations();
		orgField.removeAllItems();
		for (int i = 0; i < orgkeyNamePair.length; i++)
		{
			orgField.appendItem(orgkeyNamePair[i].getName(), orgkeyNamePair[i]);
		}
		rcvProductColRow.appendCellChild(orgField,2);
		orgField.addEventListener(Events.ON_SELECT, this);
		orgField.setWidth("100%");
		
		
		
		
		wareHouseField = new Listbox();
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		KeyNamePair[] keyNamePair = getWareHouses("0");
		wareHouseField.removeAllItems();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		rcvProductColRow.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setWidth("100%");
		
		
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		rcvProductColRow.appendCellChild(bpartnerSearch.getComponent(),2);
		
		
		orderDateField = new WDateEditor("editDateFinish", true, false, true,null);
		rcvProductColRow.appendCellChild(orderDateField.getComponent(),2);
		
		
		
		quantityField = new WNumberEditor();
		rcvProductColRow.appendCellChild(quantityField.getComponent(),2);
		quantityField.addValueChangeListener(this);
		
		/*
		rcvquantityField = new WNumberEditor();
		rcvProductColRow.appendCellChild(rcvquantityField.getComponent(),1);
		rcvquantityField.setReadWrite(false);
		*/
		
		priceField = new WNumberEditor();
		rcvProductColRow.appendCellChild(priceField.getComponent(),2);
		
		
		line.add(temp_ID);
		line.add(wareHouseField);
		line.add(bpartnerSearch);
		line.add(orderDateField);
		line.add(quantityField);
		line.add(priceField);
		line.add(orgField);
		line.add(reqSearch);
		//line.add(rcvquantityField);

		
		
		Button createPaymentButton=new Button("Create PO");
		rcvProductColRow.appendCellChild(createPaymentButton,2);
		String tooltiptext="Press this button to create po";
		createPaymentButton.setTooltiptext(tooltiptext);
		createPaymentButton.addActionListener(this);
		createPaymentButton.setWidth("100px");
		createPaymentButton.setStyle("font-weight:bold;color:blue");;
		button_List.add(createPaymentButton);
		saveList.add(line);
	}
	
	
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getOrganizations()
	{
		String sql = ""
			+"SELECT AD_Org_ID,name  FROM  AD_Org  "
				  // +" WHERE name like '%Feed%' and  name like '%Mill%' "
				   +" ORDER BY name";//17 June 09
			
//		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "AD_Org", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	
	
	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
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
