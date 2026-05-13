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

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.X_LT_Analysis;
import org.compiere.model.X_LT_AnalysisLine;
import org.compiere.model.X_LT_InLine;
import org.compiere.model.X_LT_Receiving;
import org.compiere.model.X_LT_SampleRegistration;
import org.compiere.model.X_LT_Supplier;
import org.compiere.model.X_LT_Test_Property;
import org.compiere.model.X_LT_Tester;
import org.compiere.model.X_LT_labTest;
import org.compiere.model.X_T_MPF_Registration;
import org.compiere.process.ProcessInfo;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.Analysis;
//import org.eevolution.model.MPPOrder;
//import org.eevolution.model.X_SY_PP_BatchAssignment;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

public class WCornAnalysis  implements IFormController, EventListener<Event>,ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/** Optional Transaction */
	private String m_trxName = null;

	/** Product to create BOMs from */
	private MProduct m_product;

	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCornAnalysis.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList numberBoxList = new ArrayList();
	private ArrayList bpList = new ArrayList();
	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	ArrayList attributeset = new ArrayList();
	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grptotalPanel = new Groupbox();

	// //////////////////////////////////////////////////////////////////////
	/** MTab pointer */
	private GridTab m_mTab = null;
	/** Other parameters */
	Trx trx = null;
	
	// /////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName = "Wanalysis"; // 18 Nov 09
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	GridField m_gridField = null;
	// ////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int productCategory_ID = 0;
	private int locatorTo_ID = 0;

	/** Line Counter */
	private int m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList m_locatorList = new ArrayList();

	/** List of Mov Qty quantities */
	private ArrayList<Textbox> m_MovQtyList = new ArrayList<Textbox>();
	private String info = "";

	private Listbox wareHouseField = new Listbox();

	ArrayList productList = new ArrayList();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Grid productLayout1 = new Grid();
	Rows productRows1 = productLayout1.newRows();

	Row productRow = null;
	Row productRow1 = null;
	Row productColRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Panel productListPanel1 = new Panel();
	int ad_warehouse_id = 0;

	//============================ Header Part ============================
	private Label sampleNOlbl = new Label();
	private Textbox sampleNoTextBox = new Textbox();
	private Textbox tokenNoTextBox = new Textbox();
	
	private Label unloadlbl = new Label("Token NO");
	private Textbox unloadTextBox = new Textbox();


	private Label mfgateLabel = new Label();
	private WDateEditor mgfdateFieldvalue = new WDateEditor();
	
	private Label testStartDateLabel = new Label("Test Start Date");
	private WDateEditor testStartDatevalue = new WDateEditor("testStartDate", true, false, true,null);
	
	private Label moveWarehouseLabel = new Label();
	private Listbox moveWarehouseField = new Listbox();
	
	private Label qcProdlbl = new Label(" Material Name ");
	private Label qcProdructValue = new Label("--");
	
	private Label qcuomlbl = new Label("Units of measurement");
	private Label qcuomValue = new Label("--");
	
	private Label qcRecordlbl = new Label(" Q/C Record No ");
	private Label qcRecordValue = new Label("--");
	
	private Label qcSampleqtylbl = new Label(" Sample Quantity");
	private Label qcSampleqtyValue = new Label("--");
	
	private Label testName = new Label(" Test Name");
	private Listbox testNameField = new Listbox();
	
	private Label gRN_No = new Label(" GRN No ");
	private Label gRN_Value = new Label();
	
	private Label sampledatelbl = new Label("Sampling Date");
	private Label sampledatevalue = new Label("--");
	
	private Label sampledQtylbl = new Label(" Suppiler Name");
	private Textbox bpTextBox = new Textbox();
	private Label sampleQtyvalue = new Label("1");
	
	private Label desValueLabel = new Label();
	private Textbox description = new Textbox();
	
	private Label totLabel = new Label();
	private Label totValueLabel = new Label();
	
	private Label potencyLabel = new Label("Potency");
	WNumberEditor potencyNumberEditor = new WNumberEditor();
	
	private Label expDateLabel = new Label("Exp Date");
	private WDateEditor expDatevalue = new WDateEditor();
	
	private Label testEndDateLabel = new Label("Test End Date");
	private WDateEditor testEndDatevalue = new WDateEditor();
	
	private Label statusLabel = new Label("Status");
	private Listbox statusField = new Listbox();
	
	ArrayList testPropertyList = new ArrayList();
	ArrayList actualQtylist = new ArrayList();
	
	private Label prevtestName = new Label("Previous Test Name");
	private Listbox prevtestNameField = new Listbox();
	
	
	private Label pccentrelabel = new Label("Organization");
	private Label pccentrevalue = new Label();
	

	int statusID = 0; 
	boolean isSave = false;
	boolean isEntered = false; 
	String versionNo = "v 2.1 2010/12/23"; 
	int anlysis_ID = 0;
	int prevTest_ID=0;


	Grid summaryLayout = GridFactory.newGridLayout();
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow = null;
	private HashMap summaryMap = new HashMap();
	int orgID = 0; // 11 Aug 09

	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List = new ArrayList();
	Label productLabel = new Label("Product:");
	int old_productCategory_ID = 0;

	DecimalFormat df = new DecimalFormat();
	Timestamp dateordered = null;
	
	
	
	

	// ///////////////////////////////////////////////////////////

	public WCornAnalysis() {

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			int StatusID = getStatusID();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo
	 *            window
	 * @param frame
	 *            parent frame
	 */

	//protected void initForm() {} // init

	/**
	 * Dispose
	 */
	public void dispose() {
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();

		if (m_selectionList != null)
			m_selectionList.clear();
		
		if (numberBoxList != null)
			numberBoxList.clear();
		
		if (bpList != null)
			bpList.clear();
		

		if (m_productList != null)
			m_productList.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
		
		if (grptotalPanel != null)
			grptotalPanel.getChildren().clear();
		
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception
	 *             if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		//mgfdateFieldvalue.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {
				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				}
			}
		}

		// if(AD_Org_ID!=0)
		if (AD_Org_ID > 0) {
			status_id = 2;
		} else {
			status_id = 0;
		}
		setStatusID(status_id);
		setOrgID(AD_Org_ID);

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		mfgateLabel.setText(Msg.getMsg(Env.getCtx(), "Mfg Date"));
		sampleNOlbl.setText(Msg.getMsg(Env.getCtx(), "Token NO"));
		totLabel.setText(Msg.getMsg(Env.getCtx(), "PO Total"));
		totValueLabel.setText(Msg.getMsg(Env.getCtx(), ""));
		desValueLabel.setText(Msg.getMsg(Env.getCtx(), ""));

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("QC Details");

		Rows rows = null;
		Row row1 = null;
		// Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		
		//row1.appendChild(ProductLbl);
		//row1.appendChild(productSearch.getComponent());
		row1 = rows.newRow();
		row1.appendCellChild(sampleNOlbl,1);
		row1.appendCellChild(tokenNoTextBox,1);
		tokenNoTextBox.setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold;color:blue");
		tokenNoTextBox.addEventListener(Events.ON_CHANGE,this);
		//sampleNoTextBox.setReadonly(true);
		
		//row1.appendChild(gRN_No);
		//row1.appendChild(gRN_Value);
		//gRN_Value.setStyle("font-weight:bold;font-size: 13px");
				
		//row1.appendChild(qcRecordlbl);
		//row1.appendChild(qcRecordValue);
		//qcRecordValue.setStyle("font-weight:bold;font-size: 13px");
		
		//row1=rows.newRow();
		
		row1.appendCellChild(qcProdlbl,1);
		row1.appendCellChild(qcProdructValue,1);
		qcProdructValue.setStyle("font-weight:bold;font-size: 13px");
		/*added by priyanka*/
		
		MProduct mProduct = new MProduct(ctx, 1003006, m_trxName);
		qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
		
		
		
		row1.appendCellChild(qcuomlbl,1);
		row1.appendCellChild(qcuomValue,1);
		qcuomValue.setStyle("font-size: 13px");
		qcuomValue.setValue(""+mProduct.getUOMSymbol());

		row1=rows.newRow();
		
		row1.appendCellChild(sampledQtylbl,1);
		row1.appendCellChild(bpTextBox,1);
		
		row1.appendCellChild(sampledatelbl,1);
		row1.appendCellChild(sampledatevalue,1);
		
		row1.appendCellChild(testStartDateLabel,1);		
		row1.appendCellChild(testStartDatevalue.getComponent(),1);
		//testStartDatevalue.setReadWrite(false);
		testStartDatevalue.addValueChangeListener(this);
		
		//row1.appendChild(qcSampleqtylbl);
		//row1.appendChild(qcSampleqtyValue);
		
		row1=rows.newRow();
		
		row1.appendCellChild(testName,1);
		testNameField.setRows(1);
		testNameField.setMold("select");
		testNameField.setWidth("150px");
		testNameField.setStyle("font-size: 13px");
		if(testStartDatevalue.getValue() != null)
		{
			KeyNamePair[] testKeyNamePair = getLabtest(0);
			for (int i = 0; i < testKeyNamePair.length; i++)
			{
				testNameField.appendItem(testKeyNamePair[i].getName(), testKeyNamePair[i]);
			}
		}
		row1.appendCellChild(testNameField,1);
		testNameField.addEventListener(Events.ON_SELECT, this);
		
		
		//row1.appendCellChild(prevtestName,1);
		prevtestNameField.setRows(1);
		prevtestNameField.setMold("select");
		prevtestNameField.setWidth("100px");
		prevtestNameField.setStyle("font-size: 13px");
		/*KeyNamePair[] prevtestKeyNamePair = getPrevLabtest();
		for (int i = 0; i < prevtestKeyNamePair.length; i++)
		{
			testNameField.appendItem(prevtestKeyNamePair[i].getName(), prevtestKeyNamePair[i]);
		}*/
		//row1.appendCellChild(prevtestNameField,1);
		//prevtestNameField.addEventListener(Events.ON_SELECT, this);
		
		
		int AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MOrg org = new MOrg(Env.getCtx(),AD_Org_ID,null);
		row1.appendCellChild(pccentrelabel,1);
		row1.appendCellChild(pccentrevalue,1);		
		pccentrevalue.setValue("" +org.getName());
		
		/*
		row1.appendCellChild(unloadlbl,1);
		unloadlbl.setVisible(false);
		row1.appendCellChild(unloadTextBox,1);
		unloadTextBox.setVisible(false);
		*/
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		Grid parameterLayout3 = new Grid();
		parameterLayout3.setHeight("100%");
		parameterPanel.appendChild(parameterLayout3);
		rows = parameterLayout3.newRows();

		row1 = rows.newRow();
		Label Desc = new Label();
		Desc.setValue("Remarks");
		Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		description.setMultiline(true);
		row1.appendCellChild(description,7);
		description.setStyle("width:950px;height:100%;left:0%");
		parameterLayout3.setVisible(true);

		// mainLayout
		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", true);
	} // createSelectionPanel

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		String sql = "" + "SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  "
				+ "WHERE  IsActive='Y' and AD_Org_ID=" + orgId + " ORDER BY Value";// 17 June 09

		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse",
						MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses
	
	private KeyNamePair[] getLabtest(int M_Product_ID) {
		String sql = "";
		if(M_Product_ID == 1003006 && testStartDatevalue.getValue() != null) /*added by priyanka*/
		{

			
			AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
			
			sql = "" +" Select Distinct lbt.LT_LabTest_ID,lbt.name from LT_ProductTest pt  join LT_LabTest lbt on (lbt.LT_LabTest_ID=pt.LT_LabTest_ID)  "
					+ " join LT_LabTestLine lbLine on (lbLine.LT_LabTest_ID = lbt.LT_LabTest_ID) "
					 +" WHERE 	lbt.processed='Y'  AND pt.isactive='Y' AND pt.M_Product_ID = 1003006  "
					 +" AND onspotstandard > 0.0"
					 +" AND (lbt.ad_org_id = " +AD_Org_ID
					 +" or lbt.ad_org_id =  " +AD_Org_ID 
					 +" or lbt.ad_org_id = 0 ) AND validfrom <= '" +testStartDatevalue.getValue() 
					 +"' "
					 ;
			
		}
		return DB.getKeyNamePairs(sql, true);
		
	} // getLabtest
	
	
	private KeyNamePair[] getPrevLabtest(int sampleRegistration_ID ) {
		String sql = "" +" select distinct a.LT_labTest_ID,t.name,t.value "
						+" from 	 LT_SampleRegistration s  "
						+" join lt_analysis a on(a.LT_SampleRegistration_ID=s.LT_SampleRegistration_ID) "
						+" join lt_labtest t on(a.LT_labTest_ID=t.LT_labTest_ID) "
						+" WHERE s.LT_SampleRegistration_ID="+sampleRegistration_ID
						+" order by a.LT_labTest_ID";

		return DB.getKeyNamePairs(sql, true);
		
	} // getPrevLabtest
	
	
	private Timestamp getOrderedDate(int sampleRegistration_ID )
	{
		String sql = "" +" select dateordered from  "
				+" LT_Receiving lt  "
				+" join c_order ordr on (ordr.c_order_id = lt.c_order_id::int) "
				+" where LT_SampleRegistration_ID= "+sampleRegistration_ID
				+" and m_product_id = 1003006";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				dateordered=rs.getTimestamp(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return dateordered;
	}
	
	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		// log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();
		numberBoxList.clear();
		bpList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_MovQtyList.clear();
		summaryMap.clear();

		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);
		
		grpSelectProd.setStyle("height:40%; width:98%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		
		grptotalPanel.setStyle("height:16%; top:79%; width:58%;  position:absolute;  overflow:auto");
		form.appendChild(grptotalPanel);
		
		
		confirmPanel.setStyle("height:30px; width:12.5%;position:absolute; right:10.5%;top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		
		m_productLine = 0;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0) {
				//addProductLines();
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	private void clearPanel() {
		//sampleNoTextBox.setValue("");
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		if (productRow1 != null) {
			productRow1.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
		
		if (productListPanel1 != null) {
			productListPanel1.getChildren().clear();
		}

		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}
		
		testPropertyList.clear();
		
		m_selectionList.clear();
		numberBoxList.clear();
		bpList.clear();
		
		testStartDatevalue.setValue(null);
		testEndDatevalue.setValue(null);
		testEndDatevalue.setReadWrite(true);
		statusField.setValue(null);
		statusField.setEnabled(false);

	}
	
	public void addProductLinesAnalisis(int lt_labTest_ID) {

		Vector productLine1 = (Vector) testanalisisList.get(0);
		String yesno =""+productLine1.get(11);
		
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		if (productRow1 != null) {
			productRow1.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
		if (productListPanel1 != null) {
			productListPanel1.getChildren().clear();
		}
		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}
		
		testPropertyList.clear();
		m_selectionList.clear();
		numberBoxList.clear();
		bpList.clear();
		productColRow = productRows.newRow();
		
		Label t = new Label("SELECT");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("TEST PARAMETERS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);

		t = new Label("RESULTS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);
		
		t = new Label("Tester Name");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,4);
		
		t = new Label("DETAILS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Results"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);

		testPropertyList=getTestProperty(lt_labTest_ID);
		
		
		testEndDatevalue.setReadWrite(true);
		expDatevalue.setReadWrite(true);
		
		Caption title1 = new Caption(Msg.getMsg(Env.getCtx(), "Summary"));
		grptotalPanel.getChildren().clear();
		grptotalPanel.appendChild(title1);

		grptotalPanel.appendChild(productListPanel1);
		productListPanel1.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel1.appendChild(productLayout1);
		
		//productRow1 = productRows1.newRow();
		//productRow1.appendChild(expDateLabel);
		//productRow1.appendChild(expDatevalue.getComponent());

		//productRow1.appendChild(potencyLabel);
		//productRow1.appendChild(potencyNumberEditor.getComponent());
		
		
		
		productRow1 = productRows1.newRow();
		productRow1.appendCellChild(testEndDateLabel,1);
		productRow1.appendCellChild(testEndDatevalue.getComponent(),1);
		
		statusField.removeAllItems();
		
		statusField.setRows(1);
		statusField.setMold("select");
		statusField.setName("time");
		KeyNamePair[] timePair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "Not Completed"));
		list1.add(new KeyNamePair(1, "Passed"));
		list1.add(new KeyNamePair(2, "Reject"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        timePair=retValue1;
		for (int i = 0; i < timePair.length; i++)
		{
			statusField.appendItem(timePair[i].getName(), timePair[i]);
		}
		statusField.setEnabled(false);
		int ok=1;
			if(yesno!=null){
			
			if(yesno.compareTo("P")==0){
				statusField.setSelectedIndex(1);
				statusField.setEnabled(false);
			}
			else if(yesno.compareTo("R")==0){
				statusField.setSelectedIndex(2);
				statusField.setEnabled(false);
			}
			else{
				ok=0;
			}
		}
		if(ok==1){
			testEndDatevalue.setReadWrite(false);
			expDatevalue.setReadWrite(false);
			confirmPanel.setEnabled("Ok", false);
		}
		LT_analysis_ID=0;
		if (testPropertyList != null && testPropertyList.size() > 0) {

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < testPropertyList.size(); i++) {			
				Vector productLine = (Vector) testPropertyList.get(i);
				addDisplayanalisis(productLine,ok);				
			}
		}
		productRow1.appendCellChild(statusLabel,1);
		productRow1.appendCellChild(statusField,1);
		
	} // addBOMLines
	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e
	 *            event
	 */
	int LT_SampleRegistration_ID=0;
	int lt_labTest_ID=0;
	ArrayList testanalisisList = new ArrayList();
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		Object orgFieldValue = orgField.getValue();
		
		if(source == tokenNoTextBox)
		{
			String tokenNo=tokenNoTextBox.getValue();
			int tokencount = 0;
			if((Timestamp) testStartDatevalue.getValue() != null && tokenNo != null )
				tokencount = getTokenCount(tokenNo);
			if(tokencount > 0)
			{
				String sms = "This token no is used already by today.So please use another one.";
				FDialog.warn(m_WindowNo, sms, "Error");
				tokenNoTextBox.setValue("");
				return;
				
			}
			else
			{
				int analysisID = getAnalysisID(tokenNo);
				if(analysisID > 0)
				{
					X_LT_Analysis anlysis = new X_LT_Analysis(Env.getCtx(),analysisID ,get_TrxName());
					int LT_SampleReg_ID = anlysis.getLT_SampleRegistration_ID();
					if(LT_SampleReg_ID > 1)
					{
						 
						LT_SampleRegistration_ID = LT_SampleReg_ID;
						X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
						
						MProduct mProduct=new MProduct(Env.getCtx(), 1003006, null);
						
						
						//added by priyANKA to check org
						if(samreg.getM_Product_ID() == 1003006) /*added by priyanka*/
						{
						int sample_Org_ID = samreg.getAD_Org_ID();
						//int login_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
						if(AD_Org_ID != sample_Org_ID)
						{
							String sms = "The Organization Of sample Registration And Login Organization Are Not Same.";
							FDialog.warn(m_WindowNo, sms, "Error");
							return;
						}
						}
						
						
						
						testNameField.removeAllItems();
						KeyNamePair[] testKeyNamePair = getLabtest(1003006);
						for (int i = 0; i < testKeyNamePair.length; i++)
						{
							testNameField.appendItem(testKeyNamePair[i].getName(), testKeyNamePair[i]);
						}
						
						prevtestNameField.removeAllItems();
						KeyNamePair[] prevtestKeyNamePair = getPrevLabtest(LT_SampleRegistration_ID);
						int lt_analysis_ID = 0;
						
						for (int i = 0; i < prevtestKeyNamePair.length; i++)
						{
							prevtestNameField.appendItem(prevtestKeyNamePair[i].getName(), prevtestKeyNamePair[i]);
							lt_analysis_ID = prevtestKeyNamePair[i].getKey();
						}
						
						/*added by priyanka*/
						X_LT_Analysis Analysis = new  X_LT_Analysis(Env.getCtx(), lt_analysis_ID, null);

						qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
						qcuomValue.setValue(""+mProduct.getUOMSymbol());

						sampledatevalue.setValue(""+samreg.getDate1());
						sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());
						
						mgfdateFieldvalue.setReadWrite(true);
						testStartDatevalue.setReadWrite(true);
						
						
						bpTextBox.setValue(anlysis.getNote().split("\\|\\|")[0]);
					
						
						
					}
					
				}
					
			}
			
			
		}
		else if(source == sampleNoTextBox)
		{
			confirmPanel.setEnabled("Ok", false);
			m_selectionList.clear();
			testanalisisList.clear();
			numberBoxList.clear();
			bpList.clear();
			statusField.removeAllItems();
			boolean error=false;
			testPropertyList.clear();
			testanalisisList.clear();
			mgfdateFieldvalue.setValue(null);
			testStartDatevalue.setValue(null);
			expDatevalue.setValue(null);
			testEndDatevalue.setValue(null);

			mgfdateFieldvalue.setReadWrite(false);
			testStartDatevalue.setReadWrite(false);
			String LT_SampleRegistration=sampleNoTextBox.getValue();
			lt_labTest_ID=0;
			LT_SampleRegistration_ID=0;
			potencyNumberEditor.setValue(null);
			potencyNumberEditor.setReadWrite(false);
			description.setValue(null);
			LT_SampleRegistration_ID=getbatchID(LT_SampleRegistration);
			LT_analysis_ID=0;
			
			if(LT_SampleRegistration_ID>1)
			{ 
				
				X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
				
				MProduct mProduct=new MProduct(Env.getCtx(), samreg.getM_Product_ID(), null);
				
				
				//added by priyANKA to check org
				if(samreg.getM_Product_ID() == 1003006) /*added by priyanka*/
				{
				int sample_Org_ID = samreg.getAD_Org_ID();
				//int login_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
				if(AD_Org_ID != sample_Org_ID)
				{
					String sms = "The Organization Of sample Registration And Login Organization Are Not Same.";
					FDialog.warn(m_WindowNo, sms, "Error");
					return;
				}
				}
				
				
				
				testNameField.removeAllItems();
				KeyNamePair[] testKeyNamePair = getLabtest(1003006);
				for (int i = 0; i < testKeyNamePair.length; i++)
				{
					testNameField.appendItem(testKeyNamePair[i].getName(), testKeyNamePair[i]);
				}
				
				prevtestNameField.removeAllItems();
				KeyNamePair[] prevtestKeyNamePair = getPrevLabtest(LT_SampleRegistration_ID);
				int lt_analysis_ID = 0;
				
				for (int i = 0; i < prevtestKeyNamePair.length; i++)
				{
					prevtestNameField.appendItem(prevtestKeyNamePair[i].getName(), prevtestKeyNamePair[i]);
					lt_analysis_ID = prevtestKeyNamePair[i].getKey();
				}
				
				/*added by priyanka*/
				X_LT_Analysis Analysis = new  X_LT_Analysis(Env.getCtx(), lt_analysis_ID, null);
				
				if(Analysis.getUnloading_Point() != null)
				{
					unloadTextBox.setValue(""+Analysis.getUnloading_Point());
				}
				
				if(samreg.getM_Product_ID() == 1003006) /*added by priyanka*/
				{
					unloadTextBox.setVisible(true);
					unloadlbl.setVisible(true);
				}
				
				/*end*/

				qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
				qcuomValue.setValue(""+mProduct.getUOMSymbol());

				sampledatevalue.setValue(""+samreg.getDate1());
				sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());
				
				mgfdateFieldvalue.setReadWrite(true);
				testStartDatevalue.setReadWrite(true);
			}
			else{
				//error=true;
				//FDialog.error(m_WindowNo, form, "Error","Please Enter A Valid QC Ref NO.");
				//clearPanel();
				//return;
			}
		}
		
		else if(source == prevtestNameField)
		{
			
			ListItem prevtestNamelist = prevtestNameField.getSelectedItem();
			Object prevtestNameFieldValue =null;
			KeyNamePair prevtestNameKeyNamePair = null;
			prevTest_ID=0;
			lt_labTest_ID=0;
			
			if (prevtestNamelist != null)
			{
				prevtestNameKeyNamePair = (KeyNamePair)prevtestNamelist.getValue();
				prevtestNameFieldValue= prevtestNameKeyNamePair.getKey();
				prevTest_ID=Integer.valueOf( prevtestNameFieldValue+"").intValue();		
			}
			
			if(prevTest_ID > 0){
				testNameField.setValue(null);
				testStartDatevalue.setValue(null);
				testEndDatevalue.setValue(null);
				testEndDatevalue.setReadWrite(true);
				statusField.setValue(null);
				statusField.setEnabled(false);
				LT_analysis_ID=0;

			}

			boolean error=false;
			String LT_SampleRegistration=sampleNoTextBox.getValue();
			testanalisisList=getAnalisisdetails(LT_SampleRegistration_ID,prevTest_ID);
			if(testanalisisList.size()>0){
				
				Vector productLine = (Vector) testanalisisList.get(0);
				int M_Product_ID = ((Integer) productLine.get(5)).intValue();
				String testtype =""+productLine.get(2);
				
				MProduct mProduct=new MProduct(Env.getCtx(), M_Product_ID, null);
				lt_labTest_ID=((Integer) productLine.get(4)).intValue();
				
				if(lt_labTest_ID<1){
					error=false;
					FDialog.error(m_WindowNo, form, "Error","Test not define for this product. Name: "+mProduct.getValue()+"-"+mProduct.getName());
					clearPanel();
					return;
				}
				else{
					try{
						String Classification=mProduct.getClassification();
						if(mProduct.getClassification() != null && mProduct.getClassification().compareTo("Active")==0){
							potencyNumberEditor.setReadWrite(true);
							potencyNumberEditor.setValue(""+((Integer) productLine.get(8)).intValue());
						}else{
							
						}
					}
					catch (Exception e11) {
						error=true;
						FDialog.error(m_WindowNo, form, "Error","Product Classification not found.");
						clearPanel();
						return;
					}
					X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
					int lT_receiving_ID=Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
					
					X_LT_labTest LT_labTest=new X_LT_labTest(Env.getCtx(), lt_labTest_ID, null);
					
					Timestamp dd=null;
					Date aa=(Date)productLine.get(12);

					aa=(Date)productLine.get(6);
					if(aa!=null){
						dd= new java.sql.Timestamp(aa.getTime());
						testStartDatevalue.setValue(dd);
					}
					aa=(Date)productLine.get(7);
					if(aa!=null){
						dd= new java.sql.Timestamp(aa.getTime());
						testEndDatevalue.setValue(dd);
					}
					description.setValue(""+productLine.get(13));
					
					String yesno =""+productLine.get(11);
					if(yesno!=null)
						confirmPanel.setEnabled("Ok", false);
					addProductLinesAnalisis(lt_labTest_ID);
				}
			}
			else{
				//clearPanel();
			}
		}
		
		
		else if(source == testNameField){
			
			boolean error=false;
			
			ListItem testNamelist = testNameField.getSelectedItem();
			Object testNameFieldValue =null;
			KeyNamePair testNameKeyNamePair = null;
			lt_labTest_ID=0;
			LT_analysis_ID=0;
			
			if (testNamelist != null)
			{
				testNameKeyNamePair = (KeyNamePair)testNamelist.getValue();
				testNameFieldValue= testNameKeyNamePair.getKey();
				lt_labTest_ID=Integer.valueOf( testNameFieldValue+"").intValue();		
			}
			
			if(lt_labTest_ID > 0){
			prevTest_ID=0;
			prevtestNameField.setValue(null);
			//testStartDatevalue.setValue(null);
			testEndDatevalue.setValue(null);
			testEndDatevalue.setReadWrite(true);
			statusField.setValue(null);
			statusField.setEnabled(false);
			
			if(sampletype.compareTo("1")==0){
				gRN_No.setValue("GRN No");
				X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
				int lT_receiving_ID=samreg.getLT_SampleRegistrationLine_ID().intValue();//Integer.valueOf();
				X_LT_Receiving LT_Receiving=new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
				MProduct mProduct=new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
				
				if(lt_labTest_ID<1){
					error=false;
					FDialog.error(m_WindowNo, form, "Error","Test not define for this product. Name: "+mProduct.getValue()+"-"+mProduct.getName());
					clearPanel();
					return;
				}
				else{

					X_LT_labTest LT_labTest=new X_LT_labTest(Env.getCtx(), lt_labTest_ID, null);
					
					qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
					qcuomValue.setValue(""+mProduct.getUOMSymbol());
					
					sampledatevalue.setValue(""+samreg.getDate1());
					sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());
					mgfdateFieldvalue.setReadWrite(true);
					testStartDatevalue.setReadWrite(true);
					
					addProductLines(LT_Receiving.getM_Product_ID());
					confirmPanel.setEnabled("Ok", true);
				}
			}
			else if(sampletype.compareTo("2")==0){
				gRN_No.setValue(" Batch No| Order No");
				X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
				int lT_inline_ID=samreg.getLT_SampleRegistrationLine_ID().intValue(); //Integer.valueOf();
				X_LT_InLine LT_InLine=new X_LT_InLine(Env.getCtx(), lT_inline_ID, null);
				MProduct mProduct=new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
				//lt_labTest_ID=getlabTestID(LT_InLine.getM_Product_ID());
				if(lt_labTest_ID<1){
					error=false;
					FDialog.error(m_WindowNo, form, "Error","Test not define for this product. Name: "+mProduct.getValue()+"-"+mProduct.getName());
					clearPanel();
					return;
				}
				else{
					try{
						String Classification=mProduct.getClassification();
						if(mProduct.getClassification() != null && mProduct.getClassification().compareTo("Active")==0){
							potencyNumberEditor.setReadWrite(true);
						}
					}
					catch (Exception e11) {
						error=true;
						FDialog.error(m_WindowNo, form, "Error","Product Classification not found.");
						clearPanel();
						return;
					}
					
					X_LT_labTest LT_labTest=new X_LT_labTest(Env.getCtx(), lt_labTest_ID, null);
					
					qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
					qcuomValue.setValue(""+mProduct.getUOMSymbol());
					//testNamevalue.setValue(""+LT_labTest.getName());
					
					//gRN_Value.setValue(""+LT_InLine.getSY_PP_BatchAssignment_ID()+"|"+LT_InLine.getOrderNo());
					sampledatevalue.setValue(""+samreg.getDate1());
					sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());

					mgfdateFieldvalue.setReadWrite(true);
					testStartDatevalue.setReadWrite(true);
					
					addProductLines(LT_InLine.getM_Product_ID());
					confirmPanel.setEnabled("Ok", true);
				}
			}
			else if(sampletype.compareTo("3")==0){
				gRN_No.setValue(" Batch No| Order No");
				X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
				int lT_inline_ID=samreg.getLT_SampleRegistrationLine_ID().intValue(); //Integer.valueOf();
				X_LT_Supplier LT_InLine=new X_LT_Supplier(Env.getCtx(), lT_inline_ID, null);
				MProduct mProduct=new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
				
				if(lt_labTest_ID<1){
					error=false;
					FDialog.error(m_WindowNo, form, "Error","Test not define for this product. Name: "+mProduct.getValue()+"-"+mProduct.getName());
					clearPanel();
					return;
				}
				else{
					try{
						String Classification=mProduct.getClassification();
						if(mProduct.getClassification() != null && mProduct.getClassification().compareTo("Active")==0){
							potencyNumberEditor.setReadWrite(true);
						}
					}
					catch (Exception e11) {
						error=true;
						FDialog.error(m_WindowNo, form, "Error","Product Classification not found.");
						clearPanel();
						return;
					}
					
					X_LT_labTest LT_labTest=new X_LT_labTest(Env.getCtx(), lt_labTest_ID, null);
					
					qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
					qcuomValue.setValue(""+mProduct.getUOMSymbol());
					
					sampledatevalue.setValue(""+samreg.getDate1());
					sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());

					mgfdateFieldvalue.setReadWrite(true);
					testStartDatevalue.setReadWrite(true);
					
					addProductLines(LT_InLine.getM_Product_ID());
					confirmPanel.setEnabled("Ok", true);
				}
			}
			else if(sampletype.compareTo("4")==0){
				gRN_No.setValue("GRN No");

				MProduct mProduct=new MProduct(Env.getCtx(),1003006, null);
				
					
				qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
				qcuomValue.setValue(""+mProduct.getUOMSymbol());
					
				//sampledatevalue.setValue(""+samreg.getDate1());
				//sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());
				mgfdateFieldvalue.setReadWrite(true);
				testStartDatevalue.setReadWrite(true);
					
				addProductLines(1003006);
				confirmPanel.setEnabled("Ok", true);

			}
			else{
				//error=true;
				//FDialog.error(m_WindowNo, form, "Error","Please Enter A Valid QC Ref NO.");
				//clearPanel();
				//return;
			}
			}
			else{
				//clearPanel();
			}
		}
		
		
		// Toggle Qty Enabled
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

			// //////////////////////////////my enable okk
			enableOK();

		} // JCheckBox or JRadioButton

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			
			if(isEntered == false){ //aaadded by priyanka/
				isEntered = true;
				analysis_isCheck();
			}
		}

		else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
				createMainPanel();
				enableOK();
			}
		}
	} // actionPerformed
	String sampletype="4";
	private int getbatchID(String LT_SampleRegistration){
		int batchID=0;
		sampletype="";
		String sql=" Select LT_SampleRegistration_ID,sampletype from LT_SampleRegistration where processed='Y' and " +
				" value='"+LT_SampleRegistration+"'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				batchID=rs.getInt(1);
				sampletype=rs.getString(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return batchID;
	}
	
	
	private int getTokenCount(String tokenNo){
		int batchID=0;
		Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
		String sql=" select LT_Analysis_ID from LT_Analysis "
				+ " where unloading_point =  '" + tokenNo + "'" 
				+ " and date1 =  '" + testStartDateTrx
				+ "' and ad_org_id = " + AD_Org_ID;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				batchID=rs.getInt(1);
				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return batchID;
	}
	
	
	private int getAnalysisID(String tokenNo){
		int batchID=0;

		String sql=" select LT_Analysis_ID from LT_Analysis "
				+ " where unloading_point =  '" + tokenNo + "'" 
				+ " and status is null ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				batchID=rs.getInt(1);
				
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return batchID;
	}
	
	
	
	private int getDateWisebatchID(String LT_SampleRegistration){
		int batchID=0;
		sampletype="";
		String sql=" Select LT_SampleRegistration_ID,sampletype from LT_SampleRegistration where processed='Y' and " +
				" value='"+LT_SampleRegistration+"'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				batchID=rs.getInt(1);
				sampletype=rs.getString(2);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return batchID;
	}
	
	private ArrayList getAnalisisdetails(int LT_SampleRegistration,int prevTestID){

		ArrayList data1 = new ArrayList();
				
				String sql=" select AL.LT_Test_Property_ID,tp.name," +
				  " case when tp.LT_Test_Property_type='10000004' then 'B' when tp.LT_Test_Property_type='10000003' then 'C' "+
				  " when tp.LT_Test_Property_type='10000005' then 'P' when tp.LT_Test_Property_type='10000002'then 'N' end as LT_Test_Property_type , "+
				/*" case when tp.LT_Test_Property_type='10000004' then al.boolean" +
				" when tp.LT_Test_Property_type='10000003' then al.testresult" +
				" when tp.LT_Test_Property_type='10000005' then  CAST(al.numberpercent AS char(20))" +
				" when tp.LT_Test_Property_type='10000002' then CAST(al.numberpercent AS char(20)) end as stand ," +*/
				" al.testresult as stand , "  +
				" a.LT_labTest_ID,a.m_product_ID,a.date1,a.dateto,0 as potency,null as guaranteedate,LT_Tester_ID,a.status as status,null as MFGDate,note as note" +
				",al.lt_analysis_ID,al.lt_analysisLine_ID from LT_SampleRegistration s " +
				" join lt_analysis a on(a.LT_SampleRegistration_ID=s.LT_SampleRegistration_ID)" +
				" left join lt_analysisLine al on(a.lt_analysis_ID=al.lt_analysis_ID and al.isactive='Y')" +
				" left join LT_Test_Property tp on (tp.LT_Test_Property_ID=al.LT_Test_Property_ID)" +
				" where s.LT_SampleRegistration_ID="+LT_SampleRegistration_ID+" and a.LT_labTest_ID="+prevTestID+
				" order by tp.LT_Test_Property_type"
				;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getString(2));
				line.add(rs.getString(3));
				line.add(rs.getString(4));
				line.add(rs.getInt(5));
				line.add(rs.getInt(6));
				line.add(rs.getDate(7));
				line.add(rs.getDate(8));
				line.add(rs.getInt(9));
				line.add(rs.getDate(10));
				line.add(rs.getInt(11));
				line.add(rs.getString(12));
				line.add(rs.getDate(13));
				line.add(rs.getString(14));
				line.add(rs.getInt(15));
				line.add(rs.getInt(16));
				data1.add(line);
			}
			rs.close();
			pstmt.close();
			
		} catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data1;
	}
	
	private int getlabTestID(int M_Product_ID){
		int lt_labTest_ID=0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql=" " +
				" Select l.lt_labTest_ID from M_Product m" +
				" join lt_labTest l on (l.lt_labTest_ID=m.lt_labTest_ID)" +
				" where l.AD_Client_ID=" +AD_Client_ID+
				" and m.M_Product_ID="+M_Product_ID+"";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				lt_labTest_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return lt_labTest_ID;
	}

	public void addProductLines( int m_Product_ID) {

		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		if (productRow1 != null) {
			productRow1.getChildren().clear();
		}

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
		if (productListPanel1 != null) {
			productListPanel1.getChildren().clear();
		}
		if (summaryRow != null) {
			summaryRow.getChildren().clear();
		}

		if (summaryRows != null) {
			summaryRows.getChildren().clear();
		}
		
		testPropertyList.clear();
		m_selectionList.clear();
		numberBoxList.clear();
		bpList.clear();
		productColRow = productRows.newRow();
		
		Label t = new Label("SELECT");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("TEST PARAMETERS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);
		
		t = new Label("SPECIFICATIONS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("RESULTS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);
		
		t = new Label("TESTER NAME");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,2);

		t = new Label("DETAILS");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,6);
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Results"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);

		testPropertyList=getTestPropertyforProduct(m_Product_ID);
		
		if (testPropertyList != null && testPropertyList.size() > 0) {

			BigDecimal total_AvlQty = Env.ZERO;
			for (int i = 0; i < testPropertyList.size(); i++) {			
				Vector productLine = (Vector) testPropertyList.get(i);
				addDisplay(productLine,i);				
			}
		}
		
		Caption title1 = new Caption(Msg.getMsg(Env.getCtx(), "Summary"));
		grptotalPanel.getChildren().clear();
		grptotalPanel.appendChild(title1);

		grptotalPanel.appendChild(productListPanel1);
		productListPanel1.setStyle("height:98%; width:100%; overflow:auto");
		productListPanel1.appendChild(productLayout1);
		
		//productRow1 = productRows1.newRow();
		//productRow1.appendChild(expDateLabel);
		//productRow1.appendChild(expDatevalue.getComponent());

		//productRow1.appendChild(potencyLabel);
		//productRow1.appendChild(potencyNumberEditor.getComponent());
		
		productRow1 = productRows1.newRow();
		productRow1.appendCellChild(testEndDateLabel,1);
		productRow1.appendCellChild(testEndDatevalue.getComponent(),1);
		
		statusField.removeAllItems();
		statusField.setRows(1);
		statusField.setMold("select");
		statusField.setName("time");
		KeyNamePair[] timePair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "Not Completed"));
		list1.add(new KeyNamePair(1, "Passed"));
		list1.add(new KeyNamePair(2, "Reject"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        timePair=retValue1;
		for (int i = 0; i < timePair.length; i++)
		{
			statusField.appendItem(timePair[i].getName(), timePair[i]);
		}
		
		productRow1.appendCellChild(statusLabel,1);
		productRow1.appendCellChild(statusField,1);
		
	} // addBOMLines
	
	private ArrayList getTestPropertyforProduct(int m_product_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append( " Select tp.LT_Test_Property_ID,tp.name," +
				  " case when tp.LT_Test_Property_type='10000004' then 'B' when tp.LT_Test_Property_type='10000003' then 'C' "+
				  " when tp.LT_Test_Property_type='10000005' then 'P' when tp.LT_Test_Property_type='10000002'then 'N' end as LT_Test_Property_type , "+
				 " ll.OnSpotStandard as stand," +
				"  0 as minvalue,0 as maxvalue , ll.standard as stand_old from lt_labtest l "+ //m_product p" +
				//" join lt_labtest l on (p.lt_labtest_ID=l.lt_labtest_ID)" +
				" join lt_labtestline ll on (ll.lt_labtest_ID=l.lt_labtest_ID)" +
				" join LT_Test_Property tp on (tp.LT_Test_Property_ID=ll.LT_Test_Property_ID)" +
				" where tp.isactive='Y' AND tp.AD_Client_ID="+AD_Client_ID +
				" and l.lt_labtest_ID="+lt_labTest_ID+
				//" and p.m_product_ID="+m_product_ID+
				" order by tp.LT_Test_Property_type"
				);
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
				line.add(rs.getBigDecimal(4));
				line.add(rs.getBigDecimal(5));
				line.add(rs.getBigDecimal(6));
				line.add(rs.getString(7));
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

	private ArrayList getTestProperty(int lt_labTest_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append( " Select tp.LT_Test_Property_ID,tp.name," +
				 " case when tp.LT_Test_Property_type='10000004' then 'B' when tp.LT_Test_Property_type='10000003' then 'C' "+
				  " when tp.LT_Test_Property_type='10000005' then 'P' when tp.LT_Test_Property_type='10000002'then 'N' end as LT_Test_Property_type , "+
				/*"case when tp.LT_Test_Property_type='10000004' then ll.boolean when tp.LT_Test_Property_type='10000003' then ll.standard" +
				" when tp.LT_Test_Property_type='10000005' then ll.minvalue||' to '||ll.maxvalue" +
				" when tp.LT_Test_Property_type='10000002'then ll.minvalue||' to '||ll.maxvalue end as stand" +*/
				"ll.standard as stand,0 as minvalue,0 as maxvalue" +
				" from lt_labtest l" +
				" join lt_labtestline ll on (ll.lt_labtest_ID=l.lt_labtest_ID)" +
				" join LT_Test_Property tp on (tp.LT_Test_Property_ID=ll.LT_Test_Property_ID)" +
				" where tp.isactive='Y' AND tp.AD_Client_ID="+AD_Client_ID +
				" and l.lt_labtest_ID="+lt_labTest_ID+
				" order by tp.LT_Test_Property_type"
				);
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
				line.add(rs.getBigDecimal(5));
				line.add(rs.getBigDecimal(6));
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
	
	private void addDisplay(Vector productLine ,int c) {
		
		productRow = productRows.newRow();
		
		//if(c%2==0)
		//productRow.setStyle("background:#FF99CC");
		//	else
		//productRow.setStyle("background:#99CC99");
		
		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);
		
		String lab =""+productLine.get(1);
		Label prodlabel = new Label(lab);
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,2);
		
		String lab1 =""+productLine.get(3);
		Label prodlabel1 = new Label(lab1);
		prodlabel1.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel1,1);
		
		String testtype =""+productLine.get(2);
		
		if(testtype.compareTo("P")==0 || testtype.compareTo("N")==0){
			WNumberEditor actualQty = new WNumberEditor();
			numberBoxList.add(actualQty);
			productRow.appendCellChild(actualQty.getComponent(),2);
			actualQty.setReadWrite(false);
		}
		if(testtype.compareTo("B")==0){
			Listbox timeField = new Listbox();
			timeField.setRows(1);
			timeField.setMold("select");
			timeField.setName("time");
			KeyNamePair[] timePair = null ;
			ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
			list1.add (new KeyNamePair(-1, "-Select-"));
			list1.add(new KeyNamePair(1, "Yes"));
			list1.add(new KeyNamePair(2, "No"));
	        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
	        list1.toArray(retValue1);
	        timePair=retValue1;
			for (int i = 0; i < timePair.length; i++)
			{
				timeField.appendItem(timePair[i].getName(), timePair[i]);
			}
			productRow.appendCellChild(timeField,2);
			numberBoxList.add(timeField);
			timeField.setEnabled(false);
			
		}
		if(testtype.compareTo("C")==0){
			Textbox des= new Textbox();
			des.setMultiline(true);
			des.setStyle("width:200px;height:20px;left:0%");
			numberBoxList.add(des);
			productRow.appendCellChild(des,2);
			des.setReadonly(true);
		}
		
		int loginUser_ID=Env.getAD_User_ID(Env.getCtx());
		MUser user=new MUser (Env.getCtx(),loginUser_ID,null);
		
		Listbox endLocField1 = new Listbox();
		KeyNamePair[] endLocKeyNamePair = getBP();
		endLocField1.setRows(1);
		endLocField1.setMold("select");
		
		for (int i = 0; i < endLocKeyNamePair.length; i++)
		{
			endLocField1.appendItem(endLocKeyNamePair[i].getName(), endLocKeyNamePair[i]);
			if(endLocKeyNamePair[i].getKey() !=-1)
			{
				int Id=endLocKeyNamePair[i].getKey();
				X_LT_Tester tester=new X_LT_Tester(Env.getCtx(),Id,null);
			/*	if(tester.getC_BPartner_ID()==user.getC_BPartner_ID()){
					endLocField1.setSelectedIndex(i);
				}
			 */	
				
			
				if(tester.getC_BPartner_ID()==user.getC_BPartner_ID())
				{
						endLocField1.setSelectedIndex(i);
				}
				

			}
			
		}
		bpList.add(endLocField1);
		endLocField1.setEnabled(false);
		productRow.appendCellChild(endLocField1,2);
		
		String detail2 =""+productLine.get(6);
		Textbox detailField= new Textbox();
		detailField.setValue(detail2);
		detailField.setStyle("width:950px;height:100%;left:0%");
		detailField.setReadonly(true);
		productRow.appendCellChild(detailField,6);
		
		
		
	
	} // addDisplay
	int LT_analysis_ID=0;
	private void addDisplayanalisis(Vector productLine ,int c) {
		
			productRow = productRows.newRow();
			
			//if(c%2==0)
			//productRow.setStyle("background:#FF99CC");
			//	else
			//productRow.setStyle("background:#99CC99");
			int found=-1;
			int lt_Test_Property_ID = ((Integer) productLine.get(0)).intValue();
			for (int i = 0; i < testanalisisList.size(); i++) {			
				Vector productLine1 = (Vector) testanalisisList.get(i);
				int LT_Test_Property_ID = ((Integer) productLine1.get(0)).intValue();
				if(LT_Test_Property_ID==lt_Test_Property_ID){
					found=i;
					LT_analysis_ID= ((Integer) productLine1.get(14)).intValue();
					int LT_analysisline_ID= ((Integer) productLine1.get(15)).intValue();
					productLine.add(6, LT_analysisline_ID);
				}
			}
			
			
			Checkbox cb = new Checkbox();
			boolean selected = true;			
			if(c==0)
				cb.setEnabled(true);
			else{
				cb.setEnabled(false);
			}
			cb.addActionListener(this);
			m_selectionList.add(cb);
			productRow.appendCellChild(cb,1);
			
			String lab =""+productLine.get(1);
			Label prodlabel = new Label(lab);
			prodlabel.setStyle("font-size: 13px");
			productRow.appendCellChild(prodlabel,2);
			
			String lab1 =""+productLine.get(3);
			Label prodlabel1 = new Label(lab1);
			prodlabel1.setStyle("font-size: 13px");
			productRow.appendCellChild(prodlabel1,1);
			
			String testtype =""+productLine.get(2);
			
			if(testtype.compareTo("P")==0 || testtype.compareTo("N")==0){
				WNumberEditor actualQty = new WNumberEditor();
				if(found >-1){
					Vector productLine1 = (Vector) testanalisisList.get(found);
					actualQty.setValue(""+ productLine1.get(3));
				}
				numberBoxList.add(actualQty);
				productRow.appendCellChild(actualQty.getComponent(),2);
				actualQty.setReadWrite(false);
			}
			if(testtype.compareTo("B")==0){
				Listbox timeField = new Listbox();
				timeField.setRows(1);
				timeField.setMold("select");
				timeField.setName("time");
				KeyNamePair[] timePair = null ;
				ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
				list1.add (new KeyNamePair(-1, "-Select-"));
				list1.add(new KeyNamePair(1, "Yes"));
				list1.add(new KeyNamePair(2, "No"));
		        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
		        list1.toArray(retValue1);
		        timePair=retValue1;
				for (int i = 0; i < timePair.length; i++)
				{
					timeField.appendItem(timePair[i].getName(), timePair[i]);
				}
				if(found >-1){
					Vector productLine1 = (Vector) testanalisisList.get(found);
					String val=(String) productLine1.get(3);
					if(val!=null)
					if(val.compareTo("Y")==0){
						timeField.setSelectedIndex(1);
					}
					if(val.compareTo("N")==0){
						timeField.setSelectedIndex(2);
					}
				}
				
				productRow.appendCellChild(timeField,2);
				numberBoxList.add(timeField);
				timeField.setEnabled(false);
				
			}
			if(testtype.compareTo("C")==0){
				Textbox des= new Textbox();
				des.setMultiline(true);
				des.setStyle("width:200px;height:20px;left:0%");
				numberBoxList.add(des);
				productRow.appendCellChild(des,2);
				des.setReadonly(true);
				if(found >-1){
					Vector productLine1 = (Vector) testanalisisList.get(found);
					String val=(String) productLine1.get(3);
					des.setValue(val);
				}
			}
			
			int loginUser_ID=Env.getAD_User_ID(Env.getCtx());
			MUser user=new MUser (Env.getCtx(),loginUser_ID,null);
			
			Listbox endLocField1 = new Listbox();
			KeyNamePair[] endLocKeyNamePair = getBP();
			endLocField1.setRows(1);
			endLocField1.setMold("select");
			int select=0;
			int lt_Tester_ID=0;
			if(found >-1){
				Vector productLine1 = (Vector) testanalisisList.get(found);
				lt_Tester_ID = ((Integer) productLine1.get(10)).intValue();
			}
			for (int i = 0; i < endLocKeyNamePair.length; i++)
			{
				endLocField1.appendItem(endLocKeyNamePair[i].getName(), endLocKeyNamePair[i]);
				if(endLocKeyNamePair[i].getKey() !=-1)
				{
					int Id=endLocKeyNamePair[i].getKey();
					if(Id==lt_Tester_ID){
						select=i;
					}
					if(found <=-1){
						X_LT_Tester tester=new X_LT_Tester(Env.getCtx(),Id,null);
						if(tester.getC_BPartner_ID()==user.getC_BPartner_ID()){
							endLocField1.setSelectedIndex(i);
						}
					}
				}
				
			}
			if(found >-1){
				endLocField1.setSelectedIndex(select);
			}
			bpList.add(endLocField1);
			endLocField1.setEnabled(false);
			productRow.appendCellChild(endLocField1,4);
			
		
	} // addDisplay
	
	private KeyNamePair[] getBP()
	{
		//added by priyanka
		int loginUser_ID=Env.getAD_User_ID(Env.getCtx());
		MUser user=new MUser (Env.getCtx(),loginUser_ID,null);
		X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
		
		MProduct mProduct=new MProduct(Env.getCtx(), 1003006, null);
		
		
		
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//added by priyANKA to check org
		String sql = null;
		if(mProduct.getM_Product_ID() == 1003006) /*added by priyanka*/
		{
			sql = ""
					+" select lt_tester_ID,name from lt_tester where isactive='Y' AND AD_Client_ID=" +AD_Client_ID+
					" AND lt_tester.C_BPartner_ID=" +user.getC_BPartner_ID()+
							" order by name ";
					
		}
		else
		{
			sql = ""
					+" select lt_tester_ID,name from lt_tester where isactive='Y' AND AD_Client_ID=" +AD_Client_ID+
							" order by name ";
		}
			
	
			
		System.out.println("sql ::: "+sql);
		return DB.getKeyNamePairs(sql, true);
		
	}	//	getEmployee
	

	/**
	 * 
	 * Enable/disable OK on selection
	 * 
	 */
	private void analysis_isCheck() {
		try {
			
			String batchNO = "";
			batchNO = (String) tokenNoTextBox.getValue();
			System.out.println(batchNO.length());
			if(batchNO.length()<1){
				FDialog.error(m_WindowNo, form, "Error","Please Enter Token NO.");
				isEntered = false;
				return;
			}

			if(((String)bpTextBox.getValue()).length()<1)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Supplier Details.");
				isEntered = false;
				return;
				
			}
			
			ListItem listitemTimeField = statusField.getSelectedItem();
			int syatus_ID=0;
			Object timeFieldvalue =null;
			KeyNamePair timeFieldKeyNamePair = null;
			if ( listitemTimeField != null)
			{
				timeFieldKeyNamePair = (KeyNamePair) listitemTimeField.getValue();
				timeFieldvalue= timeFieldKeyNamePair.getKey();
				syatus_ID=Integer.valueOf( timeFieldvalue+"").intValue();
			}	
			X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
			int lT_receiving_ID=Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
			MProduct mProduct=null;
			if(sampletype.compareTo("1")==0){
				X_LT_Receiving LT_Receiving=new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
				mProduct=new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
			}
			if(sampletype.compareTo("2")==0){
				X_LT_InLine LT_InLine=new X_LT_InLine(Env.getCtx(), lT_receiving_ID, null);
				mProduct=new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
			}
			if(sampletype.compareTo("3")==0){
				X_LT_Supplier LT_InLine=new X_LT_Supplier(Env.getCtx(), lT_receiving_ID, null);
				mProduct=new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
			}
			
			BigDecimal potencyamt=Env.ZERO;
			BigDecimal result=Env.ZERO;
			
			//Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
			Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
			//Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
			Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
			if(testStartDateTrx==null){
				FDialog.error(m_WindowNo, form, "Error","Test Start Date not found.");
				isEntered = false;
				return;
			}
			if(prevTest_ID<=0 && lt_labTest_ID <= 0){
				FDialog.error(m_WindowNo, form, "Error","Test Name not found.");
				isEntered = false;
				return;
			}
			if(syatus_ID>0){

				if(testendDateTrx==null){
					FDialog.error(m_WindowNo, form, "Error","Test End Date not found.");
					isEntered = false;
					return;
				}			
			}			
			
			boolean isselected=false;
			for(int i=0;i<testPropertyList.size();i++)
			{
				if (isSelectionSelected(m_selectionList.get(i))){
					isselected=true;
					Vector productLine = (Vector) testPropertyList.get(i);
					String testtype =""+productLine.get(2);
					String lab =""+productLine.get(1);
					String labstd =""+productLine.get(3);
					if(testtype.compareTo("P")==0 || testtype.compareTo("N")==0){
						WNumberEditor movQty = (WNumberEditor)numberBoxList.get(i);
						result=(BigDecimal) movQty.getValue();
						if(result==null){
							FDialog.error(m_WindowNo, form, "Error","Enter test result. Test Name: "+lab);
							isEntered = false;
							return;
						}						
					}
					if(testtype.compareTo("B")==0){
						Listbox timeField = new Listbox();
						timeField=(Listbox)numberBoxList.get(i);
						
						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int resultval=0;
						Object timeFieldvalue1 =null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if ( listitemTimeField1 != null)
						{
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1= timeFieldKeyNamePair1.getKey();
							resultval=Integer.valueOf( timeFieldvalue1+"").intValue();
						}
						if(resultval<1){
							FDialog.error(m_WindowNo, form, "Error","Enter test result. Test Name: "+lab);
							isEntered = false;
							return;
						}
						if(labstd.compareTo("Y")==0){
							if(resultval!=1){
								if(syatus_ID==1){
									FDialog.error(m_WindowNo, form, "Error","Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +"<br> So Status Passed not corrcet.");
									isEntered = false;
									return;
								}
								
								
								
								try {
									FDialog.ask(m_WindowNo, form, "Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
											" <br> press OK if continued!", new Callback<Boolean>() {
										
										@Override
										public void onCallback(Boolean result) 
										{
												if(result)
												{
													
												}else {

													isEntered = false;
													return;
												
												}
										}
									});
								} catch (Exception e) {
									// TODO: handle exception
								}
								
								
								
							}
						}
						if(labstd.compareTo("N")==0){
							if(resultval!=2){
								if(syatus_ID==1){
									FDialog.error(m_WindowNo, form, "Error","Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +"<br> So Status Passed not corrcet.");
									isEntered = false;
									return;
								}
								
								try {
									FDialog.ask(m_WindowNo, form,"Entered Result not satisfied SPECIFICATIONS limit.<br> Test Name: "+lab+"" +
											" <br> press OK if continued!", new Callback<Boolean>() {
										
										@Override
										public void onCallback(Boolean result) 
										{
												if(result)
												{
													
												}else
												{

													isEntered = false;
													return;
												
												}
										}
									});
								} catch (Exception e) {
									// TODO: handle exception
								}
								
							}
						}
					}
					if(testtype.compareTo("C")==0){
						Textbox des= new Textbox();
						des=(Textbox)numberBoxList.get(i);
						String val = "";
						val = (String) des.getValue();
						if(val!=null){
							if(val.length()<2){
								FDialog.error(m_WindowNo, form, "Error","enter test result. Test Name: "+lab);
								isEntered = false;
								return;
							}
						}
						else{
							FDialog.error(m_WindowNo, form, "Error","enter test result. Test Name: "+lab);
							isEntered = false;
							return;
						}
					}

					Listbox timeField = new Listbox();
					timeField=(Listbox)bpList.get(i);
					
					ListItem listitemTimeField1 = timeField.getSelectedItem();
					int bpval=0;
					Object timeFieldvalue1 =null;
					KeyNamePair timeFieldKeyNamePair1 = null;
					if ( listitemTimeField1 != null)
					{
						timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
						timeFieldvalue1= timeFieldKeyNamePair1.getKey();
						bpval=Integer.valueOf( timeFieldvalue1+"").intValue();
					}
					if(bpval<1){
						FDialog.error(m_WindowNo, form, "Error","Enter Tester Name. Test Name: "+lab);
						isEntered = false;
						return;
					}
					
				}
			}
			if(!isselected)
			{
				FDialog.error(m_WindowNo,form,"Error","<font color=red face=verdana> select at least one record. ");
				isEntered = false;
				return;
			}
			if(syatus_ID>0){

				String givenMovementList_msg = "<b><font size=3.5>Remaining TEST PARAMETERS. <br>If continued press Yes...</font></b>";
				givenMovementList_msg = givenMovementList_msg
				+ "<table border='1'>"
				+ "<tr>"
				+ "<td BGCOLOR='#FFA07A'><font size=2>TEST PARAMETERS</font></td>"
				+ "<td BGCOLOR='#FFA07A' colspan=2><font size=2>"+"SPECIFICATIONS"+"</font></td>"
				+ "</tr>";
				Boolean isenter=false;
				for(int i=0;i<testPropertyList.size();i++)
				{
					Vector productLine = (Vector) testPropertyList.get(i);
					String lab =""+productLine.get(1);
					String labstd =""+productLine.get(3);
					Listbox timeField = new Listbox();
					timeField=(Listbox)bpList.get(i);
					
					ListItem listitemTimeField1 = timeField.getSelectedItem();
					int bpval=0;
					Object timeFieldvalue1 =null;
					KeyNamePair timeFieldKeyNamePair1 = null;
					if ( listitemTimeField1 != null)
					{
						timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
						timeFieldvalue1= timeFieldKeyNamePair1.getKey();
						bpval=Integer.valueOf( timeFieldvalue1+"").intValue();
						if(bpval==-1){
							isenter=true;
							givenMovementList_msg = givenMovementList_msg
									//+ "<table border='1'>"
									+ "<tr>"
									+ "<td BGCOLOR='#339999'><font size=3>"+lab+"</font></td>"
									+ "<td BGCOLOR='#339999'><font size=3>"+labstd+"</font></td>"
									+ "</tr>";
						}
					}
				}
				if(isenter){
					
					
					try {
						FDialog.ask(m_WindowNo, form,""+givenMovementList_msg, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										
									}else
									{
										isEntered = false;
										return;
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
				}
			}
			
			
			try {
				FDialog.ask(m_WindowNo, form,"Are you want to save QC Test Result. <br> QC Ref NO "+batchNO, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try {
									cmd_saveanalysisagain();
								} catch (Exception e) {
									// TODO Auto-generated catch block
									e.printStackTrace();
								}
								isEntered = false;
							}
							else{
								isEntered = false;			
							}
							
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}

		} catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
		}

	}

	private void cmd_saveanalysisagain() throws Exception {
		
		
		String batchNO = "";
		batchNO = (String) tokenNoTextBox.getValue();
		System.out.println(batchNO.length());
		if(batchNO.length()<1){
			FDialog.error(m_WindowNo, form, "Error","Please Enter Token NO.");
			return;
		}
		if(((String)bpTextBox.getValue()).length()<1)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Supplier Details.");
			isEntered = false;
			return;
			
		}
		
		
		ListItem statusFieldlist = statusField.getSelectedItem();
		int syatus_ID=0;
		Object ststusvalue =null;
		KeyNamePair ststusFieldKeyNamePair = null;
		if ( statusFieldlist != null)
		{
			ststusFieldKeyNamePair = (KeyNamePair) statusFieldlist.getValue();
			ststusvalue= ststusFieldKeyNamePair.getKey();
			syatus_ID=Integer.valueOf( ststusvalue+"").intValue();
		}	
		X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
		int lT_receiving_ID=Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
		MProduct mProduct=null;
		if(sampletype.compareTo("1")==0){
			X_LT_Receiving LT_Receiving=new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
			mProduct=new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
		}
		if(sampletype.compareTo("2")==0){
			X_LT_InLine LT_InLine=new X_LT_InLine(Env.getCtx(), lT_receiving_ID, null);
			mProduct=new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
		}
		if(sampletype.compareTo("3")==0){
			X_LT_Supplier LT_InLine=new X_LT_Supplier(Env.getCtx(), lT_receiving_ID, null);
			mProduct=new MProduct(Env.getCtx(), LT_InLine.getM_Product_ID(), null);
		}
		if(prevTest_ID<=0 && lt_labTest_ID <= 0){
			FDialog.error(m_WindowNo, form, "Error","Test Name not found.");
			return;
		}
		//lt_labTest_ID=getlabTestID(mProduct.get_ID());
		BigDecimal potencyamt=Env.ZERO;
		BigDecimal result=Env.ZERO;
		
		//Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
		Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
		//Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
		Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
		
		if(syatus_ID>0){
			
			if(testStartDateTrx==null){
				FDialog.error(m_WindowNo, form, "Error","Test Start Date not found.");
				return;
			}

			if(testendDateTrx==null){
				FDialog.error(m_WindowNo, form, "Error","Test Start Date not found.");
				return;
			}
			
		}
		try{
			potencyamt=(BigDecimal) potencyNumberEditor.getValue();
		}
		catch (Exception e) {
			potencyamt=Env.ZERO;
			// TODO: handle exception
		}
		
		MMovement mMovement = null;
		X_LT_Analysis anlysis=null;
		X_LT_AnalysisLine anlysisLine=null;
		boolean isMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		Savepoint sp1 = null;
		anlysis_ID = 0;
		Boolean iscommit=true;
		iscommit=true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			trx.getConnection().setAutoCommit(false);
			sp1 = trx.setSavepoint("Cornsp1");
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName()); 
				
				generatesamplereg();
				
				anlysis= new X_LT_Analysis(Env.getCtx(), LT_analysis_ID,get_TrxName());

				String descriptn = bpTextBox.getValue() + " || OnSpotPo || " + " || TokenNo " + (String)tokenNoTextBox.getValue() + "|| "+(String)description.getValue();
				//anlysis.setmfgDate(mfgDateTrx);
				anlysis.setDate1(testStartDateTrx);
			//	anlysis.setGuaranteeDate(expDateTrx);
				anlysis.setDateTo(testendDateTrx);
				anlysis.setLT_SampleRegistration_ID(LT_SampleRegistration_ID);
				anlysis.setM_Product_ID(1003006);
				anlysis.setLT_labTest_ID(lt_labTest_ID);
			//	anlysis.setpotency(potencyamt);
				anlysis.setNote(descriptn);
				anlysis.setAD_Org_ID(AD_Org_ID);
				anlysis.setUnloading_Point((String)tokenNoTextBox.getValue());
				
				
				boolean isSavemMovement = anlysis.save();
				if (!isSavemMovement) {
					iscommit=false;
					info =  " anlysis not save.";
				} else {
					anlysis_ID = anlysis.get_ID();
				}
				info = info + " Analysis No: "+anlysis_ID;
				
				boolean isPass = true;
				for(int i=0;i<testPropertyList.size() && iscommit==true;i++)
				{
					if (isSelectionSelected(m_selectionList.get(i))){
						
						
						Vector productLine = (Vector) testPropertyList.get(i);
						int lt_testproperty_ID = ((Integer) productLine.get(0)).intValue();
						int anlysisLine_ID=0;
						try
						{
							anlysisLine_ID = ((Integer) productLine.get(6)).intValue();
						}
						catch (Exception e) {
							// TODO: handle exception
						}
						anlysisLine= new X_LT_AnalysisLine(Env.getCtx(), anlysisLine_ID,get_TrxName());
						anlysisLine.setLT_labTest_ID(lt_labTest_ID);
						anlysisLine.setAD_Org_ID(AD_Org_ID);
						anlysisLine.setLT_Analysis_ID(anlysis_ID);
						
						anlysisLine.setLT_Test_Property_ID(lt_testproperty_ID);
						
						String testtype =""+productLine.get(2);
						String lab =""+productLine.get(1);
						String labstd =""+productLine.get(3);
						BigDecimal stdlab_n = new BigDecimal(labstd);
						
						if(testtype.compareTo("P")==0 || testtype.compareTo("N")==0){
							WNumberEditor movQty = (WNumberEditor)numberBoxList.get(i);
							result=(BigDecimal) movQty.getValue();
							anlysisLine.setTestResult(""+result);
							anlysisLine.setOnSpotStandard(stdlab_n);
							/*added by priyanka to satisfy test result*/
							X_LT_Test_Property property = new X_LT_Test_Property(Env.getCtx(), lt_testproperty_ID,get_TrxName());
							BigDecimal stndardTO = Env.ZERO;
							if(((property.getName()).toLowerCase()).contains("moisture"))
							{
								stndardTO = new BigDecimal(20);
							}
							
							/*
							else if(((property.getName()).toLowerCase()).contains("dust"))
							{
								stndardTO = new BigDecimal(3);
							}
							
							else if(((property.getName()).toLowerCase()).contains("fungus"))
							{
								stndardTO = new BigDecimal(5);
							}
							
							else if(((property.getName()).toLowerCase()).contains("broken"))
							{
								stndardTO = new BigDecimal(5);
							}
							*/
							if(isPass)
							{
								
								
								if( stdlab_n.compareTo(result) == -1)
								{
									if(stndardTO.compareTo(Env.ZERO) == 1)
									{
										if( stndardTO.compareTo(result) == -1)
										{
											isPass = false;
										}
										
										
									}
									else
									{
										if(stndardTO.compareTo(Env.ZERO) == 0)
											isPass = false;
									}
									
								}
								
							}
							
							/*end*/
							
						}
						if(testtype.compareTo("B")==0){
							Listbox timeField = new Listbox();
							timeField=(Listbox)numberBoxList.get(i);
							
							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval=0;
							Object timeFieldvalue1 =null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if ( listitemTimeField1 != null)
							{
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1= timeFieldKeyNamePair1.getKey();
								resultval=Integer.valueOf( timeFieldvalue1+"").intValue();
							}
							if(resultval==2){
								anlysisLine.setTestResult("N");
							}
							else{
								anlysisLine.setTestResult("Y");
							}

						}
						if(testtype.compareTo("C")==0){
							Textbox des= new Textbox();
							des=(Textbox)numberBoxList.get(i);
							String val = "";
							val = (String) des.getValue();
							anlysisLine.setTestResult(val);
						}

						Listbox timeField = new Listbox();
						timeField=(Listbox)bpList.get(i);
						
						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval=0;
						Object timeFieldvalue1 =null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if ( listitemTimeField1 != null)
						{
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1= timeFieldKeyNamePair1.getKey();
							bpval=Integer.valueOf( timeFieldvalue1+"").intValue();
						}
						anlysisLine.setLT_Tester_ID(bpval);
						//anlysisLine.setLT_Tester_ID(1024606);
						if(syatus_ID>0){
							anlysisLine.setProcessed(true);
							
						}
						
						boolean isSavemMovementLine = anlysisLine.save();
						if (!isSavemMovementLine) {
							iscommit=false;
							info = info +"anlysisLine not saved";
						}
						
					}	
				}
				
				/*added by priyanka,March18,2019*/
				if(samreg.getT_MPF_Registration_ID() > 0 && iscommit==true)
				{
					BigDecimal SampleCount = Env.ZERO;
					X_T_MPF_Registration mpf =new X_T_MPF_Registration(Env.getCtx(),samreg.getT_MPF_Registration_ID(),null);
					if(mpf.getC_Order_ID() > 0)
					{
						SampleCount = getSampleNo(mpf.getC_Order_ID());
					}
					if(SampleCount.compareTo(Env.ZERO) == 1)
					{
						SampleCount = SampleCount.add(new BigDecimal(1.0));
					}
					else
					{
						SampleCount = Env.ONE;
					}
					samreg.setSample_Count(SampleCount);
					iscommit = samreg.save();
					
				}
				// start processes
				if (iscommit==true){
					if(isPass == true)
					{
						anlysis.setStatus("P");
						info = info + " Status : Passed" ;
					}
					else
					{
						anlysis.setStatus("R");
						info = info + " Status : Rejected" ;
					}
					anlysis.setProcessed(true);
					/*blocked by priyanka*/
					/*
					if(syatus_ID>0){
						if(syatus_ID==1)
							anlysis.setStatus("P");
						else
							anlysis.setStatus("R");
						anlysis.setProcessed(true);
					}
					*/
					boolean isSavemMovement1 = anlysis.save();
					if (!isSavemMovement1) {
						iscommit=false;
						info =  " anlysis not save.";
					} 
					
				}
				
				if (iscommit==true) {
					trx.getConnection().commit();
					try {
						SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}
					String in="<font color=blue face=verdana></font><br><font size=2 face=verdana>"+info+"</n>";
					isSave = true;
					/*boolean ask1=FDialog.ask(m_WindowNo, this, in);
					if(ask1)
					{	
						//printReport(mMovement.getDocumentNo());
					}*/
				}
				else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.getConnection().rollback(sp1);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
			} else { // Transaction is not active
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isSave = false;
			System.out.println("Excep" + e.getMessage());

			if (sp1 != null) {
				System.out.println("Role backing ");
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.info(m_WindowNo, form, info);
				System.out.println("Role backed ");
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				// return;
			}
		} finally {
			if (trx != null)
				trx.close();
			FDialog.info(m_WindowNo, form, "info", info);
		}
		
	}
	
	private int generatesamplereg()
	{
		
		if (trx.isActive()) 
		{
			X_LT_SampleRegistration reg = new X_LT_SampleRegistration(Env.getCtx(), 0,get_TrxName());
			reg.setSampleType("4");
			reg.setListDetails("10000018");
			reg.setNo_Of_Sample(Env.ONE);
			reg.setDate1((Timestamp) testStartDatevalue.getValue());
			reg.setProcessed(true);
			reg.setM_Product_ID(1003006);
			if(!reg.save())
			{
				isSave = false;
			}
			else
			{
				LT_SampleRegistration_ID = reg.get_ID();
				X_LT_Supplier supplier = new X_LT_Supplier(Env.getCtx(), 0,get_TrxName());
				supplier.setName("On Spot Purchase Token No: " +tokenNoTextBox.getValue());
				supplier.setM_Product_ID(1003006);
				supplier.setLT_SampleRegistration_ID(LT_SampleRegistration_ID);
				if(!supplier.save())
				{
					isSave = false;
				}
				
			}
			
			
			
		}
		return LT_SampleRegistration_ID;
	}
	
	/*Added By Priyanka*/
	private BigDecimal getSampleNo(int OrderId)
	{
		BigDecimal SampleCount = Env.ZERO;
		String sql=" select max(sample_count) from " +
				" LT_SampleRegistration smple "+
				" join t_mpf_registration mpf on (smple.t_mpf_registration_id = mpf.t_mpf_registration_ID) "+ 
				" where c_order_id = "+OrderId+"";
		
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				SampleCount=rs.getBigDecimal(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return SampleCount;
		
	}
	
	
	
	private void cmd_saveforanalysis() throws Exception {
		
		
		String batchNO = "";
		batchNO = (String) sampleNoTextBox.getValue();
		System.out.println(batchNO.length());
		if(batchNO.length()<1){
			FDialog.error(m_WindowNo, form, "Error","Please Enter Token NO.");
			return;
		}
		if(bpTextBox.getValue() == null)
		{
			FDialog.error(m_WindowNo, form, "Error","Please Enter Supplier Name.");
			isEntered = false;
			return;
			
		}
		
		ListItem statusFieldlist = statusField.getSelectedItem();
		int syatus_ID=0;
		Object ststusvalue =null;
		KeyNamePair ststusFieldKeyNamePair = null;
		if ( statusFieldlist != null)
		{
			ststusFieldKeyNamePair = (KeyNamePair) statusFieldlist.getValue();
			ststusvalue= ststusFieldKeyNamePair.getKey();
			syatus_ID=Integer.valueOf( ststusvalue+"").intValue();
		}	
		X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
		
		
		
		int lT_receiving_ID=Integer.valueOf(samreg.getLT_SampleRegistrationLine_ID().intValue());
		X_LT_Receiving LT_Receiving=new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, null);
		MProduct mProduct=new MProduct(Env.getCtx(), LT_Receiving.getM_Product_ID(), null);
		//lt_labTest_ID=getlabTestID(LT_Receiving.getM_Product_ID());
		BigDecimal potencyamt=Env.ZERO;
		BigDecimal result=Env.ZERO;
		
		Timestamp mfgDateTrx = (Timestamp) mgfdateFieldvalue.getValue();
		Timestamp testStartDateTrx = (Timestamp) testStartDatevalue.getValue();
		Timestamp expDateTrx = (Timestamp) expDatevalue.getValue();
		Timestamp testendDateTrx = (Timestamp) testEndDatevalue.getValue();
		if(syatus_ID>0){
			
			if(mfgDateTrx==null){
				FDialog.error(m_WindowNo, form, "Error","Mfg Date not found.");
				return;
			}
			
			if(testStartDateTrx==null){
				FDialog.error(m_WindowNo, form, "Error","Test Start Date not found.");
				return;
			}
			
			if(expDateTrx==null){
				FDialog.error(m_WindowNo, form, "Error","Test Start Date not found.");
				return;
			}
			
			if(testendDateTrx==null){
				FDialog.error(m_WindowNo, form, "Error","Test Start Date not found.");
				return;
			}
			
			try{
				String Classification=mProduct.getClassification();
				if(mProduct.getClassification().compareTo("Active")==0){
					potencyamt=(BigDecimal) potencyNumberEditor.getValue();
					if(potencyamt.compareTo(Env.ZERO)!=1){
						FDialog.error(m_WindowNo, form, "Error","Potency should be grater then zero.");
						return;
					}
				}
			}
			catch (Exception e11) {
				FDialog.error(m_WindowNo, form, "Error","Product Classification not found.");
				return;
			}
			
		}

		try{
			potencyamt=(BigDecimal) potencyNumberEditor.getValue();
		}
		catch (Exception e) {
			potencyamt=Env.ZERO;
			// TODO: handle exception
		}
		
		MMovement mMovement = null;
		X_LT_Analysis anlysis=null;
		X_LT_AnalysisLine anlysisLine=null;
		boolean isMovementCreated = false;
		BigDecimal TotalQty = Env.ZERO;
		BigDecimal TotalMovementQty = Env.ZERO;
		String productName = "";
		MProduct product1 = null;
		Savepoint sp1 = null;
		anlysis_ID = 0;
		Boolean iscommit=true;
		iscommit=true;
		info = "";
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			trx.getConnection().setAutoCommit(false);
			sp1 = trx.setSavepoint("Cornsp1");
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName()); 
				anlysis= new X_LT_Analysis(Env.getCtx(), 0,get_TrxName());

				String descriptn = bpTextBox.getValue() + " || OnSpotPo || " + " || TokenNo " + (String)tokenNoTextBox.getValue() + "|| "+(String)description.getValue();
				//anlysis.setmfgDate(mfgDateTrx);
				anlysis.setDate1(testStartDateTrx);
				//anlysis.setGuaranteeDate(expDateTrx);
				anlysis.setDateTo(testendDateTrx);
				anlysis.setLT_SampleRegistration_ID(LT_SampleRegistration_ID);
				anlysis.setM_Product_ID(1003006);
				anlysis.setLT_labTest_ID(lt_labTest_ID);
				//anlysis.setpotency(potencyamt);
				anlysis.setNote(descriptn);
				anlysis.setAD_Org_ID(AD_Org_ID);
				anlysis.setUnloading_Point((String)tokenNoTextBox.getValue());
				
				boolean isSavemMovement = anlysis.save();
				if (!isSavemMovement) {
					iscommit=false;
					info =  " anlysis not save.";
				} else {
					anlysis_ID = anlysis.get_ID();
				}
				info = info + " Analysis No: "+anlysis_ID;
				
				for(int i=0;i<testPropertyList.size() && iscommit==true;i++)
				{
					if (isSelectionSelected(m_selectionList.get(i))){
						
						anlysisLine= new X_LT_AnalysisLine(Env.getCtx(), 0,get_TrxName());
						anlysisLine.setLT_labTest_ID(lt_labTest_ID);
						anlysisLine.setAD_Org_ID(AD_Org_ID);
						anlysisLine.setLT_Analysis_ID(anlysis_ID);
						Vector productLine = (Vector) testPropertyList.get(i);
						int lt_testproperty_ID = ((Integer) productLine.get(0)).intValue();
						anlysisLine.setLT_Test_Property_ID(lt_testproperty_ID);
						
						String testtype =""+productLine.get(2);
						String lab =""+productLine.get(1);
						String labstd =""+productLine.get(3);
						if(testtype.compareTo("P")==0 || testtype.compareTo("N")==0){
							WNumberEditor movQty = (WNumberEditor)numberBoxList.get(i);
							result=(BigDecimal) movQty.getValue();
							//anlysisLine.setnumberpercent(result);
						}
						if(testtype.compareTo("B")==0){
							Listbox timeField = new Listbox();
							timeField=(Listbox)numberBoxList.get(i);
							
							ListItem listitemTimeField1 = timeField.getSelectedItem();
							int resultval=0;
							Object timeFieldvalue1 =null;
							KeyNamePair timeFieldKeyNamePair1 = null;
							if ( listitemTimeField1 != null)
							{
								timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
								timeFieldvalue1= timeFieldKeyNamePair1.getKey();
								resultval=Integer.valueOf( timeFieldvalue1+"").intValue();
							}
							if(resultval==2){
								//anlysisLine.setBoolean("N");
							}
							else{
								//anlysisLine.setBoolean("Y");
							}

						}
						if(testtype.compareTo("C")==0){
							Textbox des= new Textbox();
							des=(Textbox)numberBoxList.get(i);
							String val = "";
							val = (String) des.getValue();
							anlysisLine.setTestResult(val);
						}

						Listbox timeField = new Listbox();
						timeField=(Listbox)bpList.get(i);
						
						ListItem listitemTimeField1 = timeField.getSelectedItem();
						int bpval=0;
						Object timeFieldvalue1 =null;
						KeyNamePair timeFieldKeyNamePair1 = null;
						if ( listitemTimeField1 != null)
						{
							timeFieldKeyNamePair1 = (KeyNamePair) listitemTimeField1.getValue();
							timeFieldvalue1= timeFieldKeyNamePair1.getKey();
							bpval=Integer.valueOf( timeFieldvalue1+"").intValue();
						}
						anlysisLine.setLT_Tester_ID(bpval);
						if(syatus_ID>0){
							anlysisLine.setProcessed(true);
							
						}
						
						boolean isSavemMovementLine = anlysisLine.save();
						if (!isSavemMovementLine) {
							iscommit=false;
							info = info +"anlysisLine not saved";
						}
						
					}	
				}

				// start processes
				if (iscommit==true){
					if(syatus_ID>0){
						//if(syatus_ID==1)
							//anlysis.setStatus("P");
						//else
							//anlysis.setStatus("R");
						anlysis.setProcessed(true);
					}
					boolean isSavemMovement1 = anlysis.save();
					if (!isSavemMovement1) {
						iscommit=false;
						info =  " anlysis not save.";
					} 
				}
				
				if (iscommit==true) {
					trx.getConnection().commit();
					try {
						SessionManager.getAppDesktop().closeActiveWindow();
					} 
					catch (Exception e3) {
						System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
					}
					String in="<font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana>"+info+"</n>";
					isSave = true;
					
					
					try {
						FDialog.ask(m_WindowNo, form,in, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										//printReport(mMovement.getDocumentNo());
									}
							}
						});
					} catch (Exception e) {
						// TODO: handle exception
					}
					
				}
				else {
					System.out.println("Product Movement is not saved ");
					isSave = false;
					try {
						trx.getConnection().rollback(sp1);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep"+ e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";

				}
			} else { // Transaction is not active
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {

			isSave = false;
			System.out.println("Excep" + e.getMessage());

			if (sp1 != null) {
				System.out.println("Role backing ");
				try {
					trx.getConnection().rollback(sp1);
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.info(m_WindowNo, form, info);
				System.out.println("Role backed ");
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				// return;
			}
		} finally {
			if (trx != null)
				trx.close();
			FDialog.info(m_WindowNo, form, "info", info);
		}
		
	}
	ArrayList data = new ArrayList();
	private BigDecimal getAvailableQty(int M_Product_ID){
		
		data.clear();
		int M_Warehouse_ID = Env.getContextAsInt(Env.getCtx(),"#M_Warehouse_ID");
		BigDecimal avlblQty=Env.ZERO;
		String sql=" Select S.M_Attributesetinstance_ID,sum(qtyonhand),split_part(attr.description,'_',2) as potency,loc.M_Locator_ID" +
				   " from 	M_StorageOnHand s "+
				   " join M_Product p on (s.M_Product_ID=p.M_Product_ID) "+
				   " join m_Attributesetinstance attr on (attr.M_Attributesetinstance_ID=s.M_Attributesetinstance_ID) "+
				   " join M_Locator loc on (s.M_Locator_ID=loc.M_Locator_ID) "+
				   " join M_Warehouse wh on (wh.M_Warehouse_ID=loc.M_Warehouse_ID) "+
				   " where 	s.M_Product_ID="+M_Product_ID+
				   " and loc.M_Warehouse_ID = " +M_Warehouse_ID+
				   " and qtyonhand > 0 AND s.AD_Org_ID="+AD_Org_ID+
				   " group by s.M_Attributesetinstance_ID,attr.description,attr.guaranteedate,loc.M_Locator_ID "+
				   " order by attr.guaranteedate ";
		try 
		{
			System.out.println(sql.toString());
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) 
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				avlblQty=avlblQty.add(rs.getBigDecimal(2));
				if(rs.getString(3)==null)
					line.add("0");
				else
					line.add(rs.getString(3));
				line.add(rs.getInt(4));
				data.add(line);
			}
			rs.close();
			pstmt.close();			
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlblQty;
	}
	
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source
	 *            JCheckBox or JRadioButton
	 */

	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				
				
				Vector productLine = (Vector) testPropertyList.get(i);
				String testtype =""+productLine.get(2);
				
				if(testtype.compareTo("P")==0 || testtype.compareTo("N")==0){
					WNumberEditor movQty = (WNumberEditor)numberBoxList.get(i);
					movQty.setReadWrite(selected);	
				}
				if(testtype.compareTo("B")==0){
					Listbox timeField = new Listbox();
					timeField=(Listbox)numberBoxList.get(i);
					timeField.setEnabled(selected);
					
				}
				if(testtype.compareTo("C")==0){
					Textbox des= new Textbox();
					des=(Textbox)numberBoxList.get(i);
					des.setReadonly(!selected);
				}
				
				Listbox endLocField1 = (Listbox)bpList.get(i);
				endLocField1.setEnabled(selected);
				return;
				
			}
		}//
		//log.log(Level.SEVERE, "not found - " + source);
	}	//	cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source
	 *            CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	String mMovemenDocumentNo = "";

	

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e
	 *            event
	 */
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value == null) {
			AD_Org_ID = 0;
		} 
		else {
			if (((String) name).equals("AD_Org_ID")) {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
			}
			else if(((String) name).equals("testStartDate"))
			{

				String tokenNo=tokenNoTextBox.getValue();
				int tokencount = 0;
				if((Timestamp) testStartDatevalue.getValue() != null && tokenNo != null )
					tokencount = getTokenCount(tokenNo);
				if(tokencount > 0)
				{
					String sms = "This token no is used already by today.So please use another one.";
					FDialog.warn(m_WindowNo, sms, "Error");
					tokenNoTextBox.setValue("");
					return;
					
				}
				else
				{
					int analysisID = getAnalysisID(tokenNo);
					if(analysisID > 0)
					{
						X_LT_Analysis anlysis = new X_LT_Analysis(Env.getCtx(),analysisID ,get_TrxName());
						int LT_SampleReg_ID = anlysis.getLT_SampleRegistration_ID();
						if(LT_SampleReg_ID > 1)
						{
							 
							LT_SampleRegistration_ID = LT_SampleReg_ID;
							X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), LT_SampleRegistration_ID, null);
							
							MProduct mProduct=new MProduct(Env.getCtx(), 1003006, null);
							
							
							//added by priyANKA to check org
							if(samreg.getM_Product_ID() == 1003006) /*added by priyanka*/
							{
							int sample_Org_ID = samreg.getAD_Org_ID();
							//int login_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
							if(AD_Org_ID != sample_Org_ID)
							{
								String sms = "The Organization Of sample Registration And Login Organization Are Not Same.";
								FDialog.warn(m_WindowNo, sms, "Error");
								return;
							}
							}
							
							
							
							testNameField.removeAllItems();
							KeyNamePair[] testKeyNamePair = getLabtest(1003006);
							for (int i = 0; i < testKeyNamePair.length; i++)
							{
								testNameField.appendItem(testKeyNamePair[i].getName(), testKeyNamePair[i]);
							}
							
							prevtestNameField.removeAllItems();
							KeyNamePair[] prevtestKeyNamePair = getPrevLabtest(LT_SampleRegistration_ID);
							int lt_analysis_ID = 0;
							
							for (int i = 0; i < prevtestKeyNamePair.length; i++)
							{
								prevtestNameField.appendItem(prevtestKeyNamePair[i].getName(), prevtestKeyNamePair[i]);
								lt_analysis_ID = prevtestKeyNamePair[i].getKey();
							}
							
							/*added by priyanka*/
							X_LT_Analysis Analysis = new  X_LT_Analysis(Env.getCtx(), lt_analysis_ID, null);
							
							/*
							if(Analysis.getUnloading_Point() != null)
							{
								unloadTextBox.setValue(""+Analysis.getUnloading_Point());
							}
							
							if(samreg.getM_Product_ID() == 1003006) 
							{
								unloadTextBox.setVisible(true);
								unloadlbl.setVisible(true);
							}
							*/
							
							/*end*/

							qcProdructValue.setValue(""+mProduct.getValue()+"-"+mProduct.getName());
							qcuomValue.setValue(""+mProduct.getUOMSymbol());

							sampledatevalue.setValue(""+samreg.getDate1());
							sampleQtyvalue.setValue(""+samreg.getNo_Of_Sample());
							
							mgfdateFieldvalue.setReadWrite(true);
							testStartDatevalue.setReadWrite(true);
							
							bpTextBox.setValue(anlysis.getNote().split("\\|\\|")[0]);
							
							
							
						}
						
					}
						
				}
				
				testNameField.removeAllItems();
				KeyNamePair[] testKeyNamePair = getLabtest(1003006);
				for (int i = 0; i < testKeyNamePair.length; i++)
				{
					testNameField.appendItem(testKeyNamePair[i].getName(), testKeyNamePair[i]);
				}
			}
		}
	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi
	 *            process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi
	 *            result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 * @author Muntasim
	 * @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception {
		String isPeriodOpen = "";
		Timestamp DateTrx = (Timestamp) mgfdateFieldvalue.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx,MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";

		}
		return isPeriodOpen;
	}

	/*
	 * @date 17 June 09
	 */
	public int getStatusID() {
		return statusID;
	}

	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id) {
		statusID = status_id;
	}


	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID() {
		return orgID;
	}

	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	/*
	 * Muntasim 21 Dec 09
	 */
	public void clearSelection() {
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

		if (productListPanel != null) {
			productListPanel.getChildren().clear();
		}
	}

	/**
	 * Set Trx
	 * 
	 * @param trxName
	 *            transaction
	 */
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
	
	public int toLocator_ID() {
		//
		int loc_ID = 0;
		String sql = "select l.m_locator_ID from m_warehouse w join m_locator l on (l.m_warehouse_ID=w.m_warehouse_ID) where w.name='WIP WH' and l.value='GStore'";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) 
			{
				loc_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		return loc_ID;
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printChallan() {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='ResinIssueReport' ";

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
			para.setParameterName("DocumentNo");
			para.setP_String(mMovemenDocumentNo);
			para.setInfo(mMovemenDocumentNo);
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
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

}
