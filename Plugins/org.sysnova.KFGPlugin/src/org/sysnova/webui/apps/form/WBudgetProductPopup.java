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

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
//import org.sysnova.model.MOrderExt;
//import org.sysnova.model.MOrderLineExt;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
import org.adempiere.webui.apps.AEnv;

public class WBudgetProductPopup extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WBudgetProductPopup.class);

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WBillPaymentAndAllocation";

	Grid productLayout = new Grid();

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();


	int C_Bank_Account_ID = 0;
	int C_Activity_ID = 0;
	int AD_TrxOrg_ID = 0;
	int C_Invoice_ID = 0;
	int C_Charge_ID = 0;
	int AD_Org_ID = 0;
	int C_BPartner_ID = 0;
	BigDecimal actualPayAmt = Env.ZERO;

	int statusID = 0;
	boolean isSave = false;
	String versionNo = "";

	String sa;
	Textbox amnt = new Textbox();
	BigDecimal total = Env.ZERO;
	BigDecimal t = Env.ZERO;
	BigDecimal gt = Env.ZERO;
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");

	private int m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	
	
	
	//=============================new
	private BigDecimal totalDRAmount = Env.ZERO;
	private BigDecimal totalQty = Env.ZERO;
	private ArrayList bom_List = new ArrayList();
	private ArrayList qty_list_from_db = new ArrayList();
	
	private int costCenterID = 0;
	
	private WTableDirEditor productSearchField = null;
	private int parent_productID = 0;
		
	
	private WNumberEditor qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal parent_qty = BigDecimal.ZERO;
	
	private WNumberEditor DRAmountField = new WNumberEditor("DRAmountField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal DRAmount = BigDecimal.ZERO;
	
	private WTableDirEditor add_productSearchField = null;
	private int M_Product_ID = 0;
	
	private WNumberEditor add_qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal add_qty = BigDecimal.ZERO;
	
	private WNumberEditor add_DRAmountField = new WNumberEditor("DRAmountField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal add_DRAmount = BigDecimal.ZERO;
	
	private WNumberEditor add_CRAmountField = new WNumberEditor("CRAmountField", false, false, true, DisplayType.Quantity, "");
	private BigDecimal add_CRAmount = BigDecimal.ZERO;
	
	private WNumberEditor DRAmountLineField = null;
	private WNumberEditor CRAmountLineField = null;

	// ==================================
	private ArrayList shipQtyList = new ArrayList();

	/////////////////////////////////////////////////////////////

	public WBudgetProductPopup() {
	}

	public WBudgetProductPopup(int window_no, int prod_costcenter_ID, int prod_ID, BigDecimal qty, ArrayList bomLine) {
		m_WindowNo = window_no;
		costCenterID = prod_costcenter_ID;
		parent_productID = prod_ID;
		parent_qty = qty;
		bom_List = bomLine;
		
		prevlineMap = null;				

		// invoiceList=invList;
		initForm();
		this.setHeight("90%");
		this.setWidth("90%");

		AEnv.showWindow(this);
	}

	/**
	 * Initialize Panel
	 * 
	 * @param WindowNo window
	 * @param frame    parent frame
	 */

	protected void initForm() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			confirmPanel.addActionListener(Events.ON_CLICK, this);

			int StatusID = getStatusID();

			createMainPanel();
			createSelectionPanel();
			addLine();
			productSearchField.setValue(parent_productID);
			
			if(bom_List.size() <= 0) {
				bom_List = getBOMLine();
			}			
			addLineDetail();

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private void addtotal() {
		
		BigDecimal totalDrAmt = Env.ZERO;
		BigDecimal totalCrAmt = Env.ZERO;
				
		if(!bom_List.isEmpty()) {	
			for(int i = 0; i < bom_List.size(); i++) {
				Vector line = (Vector) bom_List.get(i);
				if(line.size() > 0) {
					
					BigDecimal drAmount = (BigDecimal) line.get(5);
					if(drAmount != null) {
						totalDrAmt = totalDrAmt.add(drAmount);
					}
																
					BigDecimal crAmount = (BigDecimal) line.get(6);
					if(crAmount != null) {
						totalCrAmt = totalCrAmt.add(crAmount);
					}					    										    															    
				}				
			}
		}
		BigDecimal totalAmt = totalCrAmt.subtract(totalDrAmt);
		totalDRAmount = totalAmt;
		totalQty = (BigDecimal) qtyField.getValue();
		DRAmountField.setValue(df.format(totalAmt));

	}//addtotal1
	
	public BigDecimal getTotalDRAmount() {
		return totalDRAmount;
	}
	
	public BigDecimal getTotalQty() {
		return totalQty;
	}
	
	private ArrayList getBOMLine() {
		
		qty_list_from_db.clear();
		ArrayList data1 = new ArrayList();
		String sql = "SELECT "
				+ "    p.M_Product_ID,"
				+ "    p.Value,"
				+ "    p.Name,"
				+ "    pbl.ComponentType,"
				+ "    pbl.QtyBOM"
				+ "    FROM PP_Product_BOM pob"
				+ "    JOIN PP_Product_BOMLine pbl ON pob.PP_Product_BOM_ID = pbl.PP_Product_BOM_ID"
				+ "    JOIN M_Product p ON p.M_Product_ID = pbl.M_Product_ID"
				+ "    WHERE pob.M_Product_ID = ?"
				+ "    AND pob.IsActive = 'Y'"
				+ "    AND pbl.IsActive = 'Y';"
				+ "";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			pstmt.setInt(1, parent_productID);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector l = new Vector();
				
				l.add(rs.getInt(1));       //0 PP_Product_BOM_ID
				l.add(rs.getString(2));    //1 value
				l.add(rs.getString(3));    //2 name
				l.add(rs.getString(4));    //3 ComponentType
				l.add(BigDecimal.ZERO);    //4 qty
				l.add(BigDecimal.ZERO);    //5 drAmount
				l.add(BigDecimal.ZERO);    //6 crAmount
				data1.add(l);
				qty_list_from_db.add(rs.getBigDecimal(5));
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		return data1;
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		
		int AD_Column_ID_prod = 1402;  //M_Product.M_Product_ID
		int refOfProd = 0;
		String ValidationCodeProd = "M_Product.isActive = 'Y' ";
		MLookup lookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID_prod, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Product_ID", refOfProd, false, ValidationCodeProd);

		productSearchField = new WTableDirEditor("M_Product_ID", true, false, true, lookup);
		productSearchField.addValueChangeListener(this);
		productSearchField.getComponent().addEventListener(Events.ON_CHANGING, this);
		productSearchField.getComponent().setAutocomplete(false);
		
		add_productSearchField = new WTableDirEditor("M_Product_ID", true, false, true, lookup);
		add_productSearchField.addValueChangeListener(this);
		add_productSearchField.getComponent().addEventListener(Events.ON_CHANGING, this);
		add_productSearchField.getComponent().setAutocomplete(false);
		

		df.setMinimumFractionDigits(2);
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
//		orgLabel.setValue("Org"); // 17 June 09

		Rows rows = null;
		Row row1 = null;

	    Groupbox grpFirstSection = new Groupbox();
	    Caption caption1 = new Caption("Parent Product Information");
	    caption1.setStyle("color: #003366; font-weight: bold; font-size: 14px;");
	    grpFirstSection.appendChild(caption1);
	    grpFirstSection.setStyle("background-color:#f0eeff; margin-bottom: 15px; border: 1px solid #ccc;");
	    
	    Grid parameterLayout1 = new Grid();
	    grpFirstSection.appendChild(parameterLayout1);
	    parameterLayout1.setHeight("100%");
	    
	    Rows rows1 = parameterLayout1.newRows();
	    row1 = rows1.newRow();
	    row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		
		Label t = new Label("Product");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row1.appendCellChild(productSearchField.getComponent(), 4);
		ZKUpdateUtil.setWidth(productSearchField.getComponent(), "100%");
		
		t = new Label("Qty");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");		
		row1.appendCellChild(qtyField.getComponent(), 4);
		qtyField.setValue(parent_qty);
		qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(qtyField.getComponent(), "100");
		
		t = new Label("DR Amount");
		row1.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");		
		row1.appendCellChild(DRAmountField.getComponent(), 4);
		DRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(DRAmountField.getComponent(), "100");
		
	    Groupbox grpSecondSection = new Groupbox();
	    Caption caption2 = new Caption("Additional Product Details");
	    caption2.setStyle("color: #006600; font-weight: bold; font-size: 10px;");
	    grpSecondSection.appendChild(caption2);
	    grpSecondSection.setStyle("background-color:#e6ffe6; border: 1px solid #ccc;");
	    
	    Grid parameterLayout2 = new Grid();
	    grpSecondSection.appendChild(parameterLayout2);
	    parameterLayout2.setHeight("100%");
	    
	    Rows rows2 = parameterLayout2.newRows();
	    Row row2 = rows2.newRow();
	    row2.setStyle("background-color:#d7ecff");
		
		t = new Label("Product");
		row2.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");
		row2.appendCellChild(add_productSearchField.getComponent(), 4);
		ZKUpdateUtil.setWidth(add_productSearchField.getComponent(), "100%");
		
		
		t = new Label("Qty");
		row2.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");		
		row2.appendCellChild(add_qtyField.getComponent(), 4);
		add_qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(add_qtyField.getComponent(), "100");
		
		t = new Label("DR Amount");
		row2.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");		
		row2.appendCellChild(add_DRAmountField.getComponent(), 4);
		add_DRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(add_DRAmountField.getComponent(), "100");
		
		t = new Label("Cr Amount");
		row2.appendCellChild(t, 4);
		t.setStyle("font-weight:bold");		
		row2.appendCellChild(add_CRAmountField.getComponent(), 4);
		add_CRAmountField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(add_CRAmountField.getComponent(), "100");
		
	    parameterPanel.appendChild(grpFirstSection);
	    parameterPanel.appendChild(grpSecondSection);
	    
	    grpSelectionPanel.appendChild(parameterPanel);
	    grpSelectionPanel.setVisible(true);
	    parameterPanel.setVisible(true);

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		shipQtyList.clear();
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Product");//Order
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Product Detail");//Order
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel
				.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);

		confirmPanel.setStyle("height:30px; width:12.5%;top:90%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	public void addLine() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		grptotalPanel.getChildren().clear();
		
		shipQtyList.clear();

		Caption title2 = new Caption("Product Line");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

//		Label t = new Label("Select");
//		t.setStyle("font-weight:bold;color:blue");
//		// productColRow.appendChild(t);

		Label t = new Label("Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Product");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);
		
		t = new Label("Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Dr Amt");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Cr Amt");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("EDIT");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("DELETE");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);		

	}
	private void updateQty() {
		
		for(int i = 0; i < qty_list_from_db.size(); i++) {
			BigDecimal db_qty = (BigDecimal) qty_list_from_db.get(i);
			Vector l = (Vector) bom_List.get(i);
			if(db_qty != null) {
				BigDecimal totalQty = db_qty.multiply(parent_qty);				
				l.set(4, totalQty);
			}else {
				l.set(4, BigDecimal.ZERO);
			}			
			bom_List.set(i, l);
		}
		
	}
	private void addLineDetail() {

		productRows.getChildren().clear();
		updateQty();
		addLine();
		for(int i = 0; i < bom_List.size(); i++) {
			productColRow = productRows.newRow();
			if (i % 2 == 0)
				productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
			else
				productColRow.setStyle("border-width:0.1px;background: #F5F5F5");		

			Vector line = new Vector();
			Vector l = (Vector) bom_List.get(i);
			DecimalFormat df = new DecimalFormat("#,##0.00");

			int productId = (int) l.get(0);
			BigDecimal rate = getRateByProductID(productId, costCenterID);
					
			
			String code = "";
			code = String.valueOf(l.get(1));
			Label lineLabel = new Label(code);
			productColRow.appendCellChild(lineLabel, 1);
			
			String name = String.valueOf(l.get(2));
			productColRow.appendCellChild(new Label(name), 3); 


			BigDecimal qty  = (BigDecimal) l.get(4);
			if(qty != null) {
				productColRow.appendCellChild(new Label(df.format(qty)), 1);
			}else {
				productColRow.appendCellChild(new Label(""), 1);
			}
			
			if(rate != null) {
				productColRow.appendCellChild(new Label(df.format(rate)), 1);
			}else {
				productColRow.appendCellChild(new Label(""), 1);
			}

			String componentType = (String) l.get(3);			
			
			DRAmountLineField = new WNumberEditor("DRAmountLineField_" + i, false, false, true, DisplayType.Amount, "");
			productColRow.appendCellChild(DRAmountLineField.getComponent(), 1);
			DRAmountLineField.setReadWrite(false);
			
			BigDecimal dramount = (BigDecimal) l.get(5);
			BigDecimal cramount = (BigDecimal) l.get(6);
			BigDecimal amount = Env.ZERO;
			if(dramount == null || cramount == null || dramount.compareTo(BigDecimal.ZERO) <= 0 && cramount.compareTo(BigDecimal.ZERO) <= 0) {
				amount = qty.multiply(rate).setScale(2, RoundingMode.HALF_UP);
			}
			
			if(dramount != null && dramount.compareTo(BigDecimal.ZERO) > 0) {
				DRAmountLineField.setValue(dramount);
				DRAmountLineField.setReadWrite(true);
			}
			if(componentType.equals("CP")) {
				DRAmountLineField.setValue(amount.setScale(2, RoundingMode.HALF_UP));
				DRAmountLineField.setReadWrite(true);
		    }
			
			CRAmountLineField = new WNumberEditor("CRAmountLineField_" + i, false, false, true, DisplayType.Amount, "");
			productColRow.appendCellChild(CRAmountLineField.getComponent(), 1);
			CRAmountLineField.setReadWrite(false);
			//BigDecimal cramount = (BigDecimal) l.get(6);
			
			
			if(cramount != null && cramount.compareTo(BigDecimal.ZERO) > 0) {
				CRAmountLineField.setValue(cramount);
				CRAmountLineField.setReadWrite(true);
			}
			if(componentType.equals("CO")) {
				CRAmountLineField.setValue(amount.setScale(2, RoundingMode.HALF_UP));
				CRAmountLineField.setReadWrite(true);
		    }
					
			Button editLineBtn = new Button();
		    editLineBtn.setId("editBtn_" + i);
		    editLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
		    editLineBtn.setIconSclass("z-icon-edit");	
		    
		    final int editIndex = i;
	        final Row currentRow = productColRow;
	        editLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, null, "Confirm Edit", 
	                            "Are you sure you want to Edit this line " + (editIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            editLine(editIndex, currentRow);	                        	
	                        }else {
	                        	return;
	                        }
	                    }
	                });
	            }
	        });
	        productColRow.appendCellChild(editLineBtn, 1);
		    
		    		    
		    Button deleteLineBtn = new Button();
	        deleteLineBtn.setId("deleteBtn_" + i);
	        deleteLineBtn.setStyle("background-color: #dc3545; color: white; border: none; padding: 5px 15px; border-radius: 4px; cursor: pointer; font-weight: bold;");
	        deleteLineBtn.setIconSclass("z-icon-trash");
	        
	        final int rowIndex = i;
	        
	        deleteLineBtn.addEventListener(Events.ON_CLICK, new EventListener<Event>() {
	            @Override
	            public void onEvent(Event event) throws Exception {

	                FDialog.ask(m_WindowNo, null, "Confirm Delete", 
	                            "Are you sure you want to delete this line " + (rowIndex + 1) + "?", 
	                            new Callback<Boolean>() {
	                    @Override
	                    public void onCallback(Boolean result) {
	                        if (result != null && result) {
	                            deleteLine(rowIndex, currentRow);
	                        }else {
	                        	return;
	                        }
	                    }
	                });
	            }
	        });
	        productColRow.appendCellChild(deleteLineBtn, 1);

	        addDrAndCrAmount(DRAmountLineField, CRAmountLineField, i);
		}		
		addtotal();
	} // addLineDetail
	
	private void editLine(int rowIndex, Row row) {
		try {
			if (rowIndex >= 0 && rowIndex < bom_List.size()) {
    			Vector line = (Vector) bom_List.get(rowIndex);
			  			
    			M_Product_ID = (int) line.get(0);
    			add_productSearchField.setValue(M_Product_ID);
    	           	        	        
    	        add_qty = (BigDecimal) line.get(4);
    	        add_qtyField.setValue(add_qty);
    	        
    	        add_DRAmount = (BigDecimal) line.get(5);
    	        add_DRAmountField.setValue(add_DRAmount);
    	        
    	        add_CRAmount = (BigDecimal) line.get(6);
    	        add_CRAmountField.setValue(add_CRAmount);
    	        
    	          			   			    			    			   			    			    			    		
    			
	        	bom_List.remove(rowIndex);	
	        	
	        		        		            	       		        		        	
	        }
		}catch(Exception e) {
			log.log(Level.SEVERE, "Error editin line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to edit line: " + e.getMessage());
		}
	}//editMoveLine
	private void deleteLine(int rowIndex, Row row) {//this function are used for both, separated by name
		
	    try {
	    	
	    	if (rowIndex >= 0 && rowIndex < bom_List.size()) {  
	    		bom_List.remove(rowIndex);
	        }
	    	if (rowIndex >= 0 && rowIndex < qty_list_from_db.size()) {  
	    		qty_list_from_db.remove(rowIndex);
	        }
	        // Remove row from UI
	        row.detach();	
	        addtotal();
	        
	    } catch (Exception e) {
	        log.log(Level.SEVERE, "Error deleting line", e);
	        FDialog.error(m_WindowNo, null, "Error", "Failed to delete line: " + e.getMessage());
	    }
	}//deleteLine
	
	private void addDrAndCrAmount(WNumberEditor DRAmountLineField, WNumberEditor CRAmountLineField, int index) {

			ValueChangeListener calculationListener = new ValueChangeListener() {
				@Override
				public void valueChange(ValueChangeEvent evt) {
					Object source = evt.getSource();
					if(source == DRAmountLineField) performAllCalculations(DRAmountLineField, CRAmountLineField, index);
					if(source == CRAmountLineField) performAllCalculations(DRAmountLineField, CRAmountLineField, index);
//					performAllCalculations(DRAmountLineField, CRAmountLineField, index);
					}
			};
			

			DRAmountLineField.addValueChangeListener(calculationListener);
			CRAmountLineField.addValueChangeListener(calculationListener);
	}//addCalculationListeners
	
	
	private void performAllCalculations(WNumberEditor DRAmountLineField, WNumberEditor CRAmountLineField, int index) {
		try {
			BigDecimal drAmount = BigDecimal.ZERO;
	        BigDecimal crAmount = BigDecimal.ZERO;
		
			Object drObj = DRAmountLineField.getValue();
	        Object crObj = CRAmountLineField.getValue();
	        
	        if (drObj != null)
	            drAmount = new BigDecimal(drObj.toString().replace(",", ""));

	        if (crObj != null)
	            crAmount = new BigDecimal(crObj.toString().replace(",", ""));
		
			if (drAmount == null) drAmount = BigDecimal.ZERO;
			if (crAmount == null) crAmount = BigDecimal.ZERO;
			
			Vector line = (Vector) bom_List.get(index);
			
			line.set(5, drAmount);
			line.set(6, crAmount);
			bom_List.set(index, line);
			addtotal();		
		
		} catch (Exception e) {
			log.log(Level.SEVERE, "Error in calculations for row " + index, e);
		}
  }//performAllCalculations
	
	

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	HashMap lineMap = new HashMap();

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton

		else if (source instanceof Label) {

		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			dispose();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			bom_List.clear();
			dispose();
		}
	}//onEvent

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */


	private void cmd_selection(Object source) {
	} // cmd_selection

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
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
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 * 
	 */

	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();
		MOrder ordr = new MOrder(Env.getCtx(), M_Product_ID, null);

		if(source == qtyField) {
			parent_qty = (BigDecimal) qtyField.getValue();
			if(parent_qty == null) parent_qty = BigDecimal.ZERO;
			addLineDetail();
		}
		if(source == add_productSearchField) {
			
			M_Product_ID = 0;
			if (value != null) {
				M_Product_ID = Integer.parseInt(value.toString());
			}
	
			boolean is_bom = isBOM(M_Product_ID);
			if(!is_bom) {
				FDialog.warn(m_WindowNo, null, "Message", "This is not BOM product.");			
	        	return;
			}			
		}else if(source == add_qtyField) {
			add_qty = (BigDecimal) add_qtyField.getValue();
			if(add_qty == null) add_qty = BigDecimal.ZERO;
		}
		else if(source == add_DRAmountField) {
			
			add_DRAmount = BigDecimal.ZERO;
			add_DRAmount = (BigDecimal) add_DRAmountField.getValue();
			add_CRAmount = BigDecimal.ZERO;
			
			if(add_DRAmount == null || add_CRAmount == null) {
				return;
			}
			if (add_CRAmount.compareTo(BigDecimal.ZERO) < 0 && add_DRAmount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, null, "FillMandatory", "Please Enter Credit Amount or Debit Amount.");
				return;
	        }
			if (add_qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, null, "FillMandatory", "Please Enter Qty");
				return;
	        }
	        
	        
	        int p_id = 0;
			String prodname = "";
			String va = "";
	        Object[] pObj = getIDandNameByID(M_Product_ID);
	        p_id = (int) pObj[0];
	        prodname = (String) pObj[1];
	        va = (String) pObj[2];
	        
	        if (p_id < 0) {
				FDialog.error(m_WindowNo, null, "FillMandatory", "Product ID is not Found");
				return;
	        }	        	        	      

	        Vector v = new Vector();
	        v.add(p_id);
	        v.add(va);
	        v.add(prodname);
	        v.add("");
	        v.add(add_qty);
	        v.add(add_DRAmount);
	        v.add(add_CRAmount);
	        
	        qty_list_from_db.add(add_qty);
	        bom_List.add(v);
	        
	        addLineDetail();
		}
		else if(source == add_CRAmountField) {
			add_CRAmount = BigDecimal.ZERO;
			add_CRAmount = (BigDecimal) add_CRAmountField.getValue();
			add_DRAmount = BigDecimal.ZERO;
			
			if(add_DRAmount == null || add_CRAmount == null) {
				return;
			}
			
			if (add_CRAmount.compareTo(BigDecimal.ZERO) < 0 && add_DRAmount.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, null, "FillMandatory", "Please Enter Credit Amount or Debit Amount.");
				return;
	        }
			if (add_qty.compareTo(BigDecimal.ZERO) < 0) {
				FDialog.error(m_WindowNo, null, "FillMandatory", "Please Enter Qty");
				return;
	        }
	        
	        
	        int p_id = 0;
			String prodname = "";
			String va = "";
	        Object[] pObj = getIDandNameByID(M_Product_ID);
	        p_id = (int) pObj[0];
	        prodname = (String) pObj[1];
	        va = (String) pObj[2];
	        
	        if (p_id < 0) {
				FDialog.error(m_WindowNo, null, "FillMandatory", "Product ID is not Found");
				return;
	        }	        	        	      
	        
//	        removeDuplicateExpenseLine(periodID, costCenterID, functionID, departmentID, COAID, chargeID, accname);

	        Vector v = new Vector();
	        v.add(p_id);
	        v.add(va);
	        v.add(prodname);
	        v.add("");
	        v.add(add_qty);
	        v.add(add_DRAmount);
	        v.add(add_CRAmount);
	        
	        bom_List.add(v);
	        
	        addLineDetail();
		}

	} // vetoableChange

	/**************************************************************************
	 * Lock User Interface. Called from the Worker before processing
	 * 
	 * @param pi process info
	 */
	public void lockUI() {
		Clients.showBusy("Processing...");
	} // lockUI

	/**
	 * Unlock User Interface. Called from the Worker when processing is done
	 * 
	 * @param pi result of execute ASync call
	 */
	public void unlockUI() {
		Clients.showBusy(null);
	} // unlockUI

	/**
	 * Check if the accounting period is opened/closed
	 * 
	 */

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

	/**
	 * Set Trx
	 * 
	 * @param trxName transaction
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

	public ArrayList getList() {

		return bom_List;
	}
	private boolean isBOM(int prodId) {
	    // Returns 1 if found, -1 if not found
	    int result = DB.getSQLValue(null, 
	        "SELECT 1 FROM M_Product WHERE IsBOM = 'Y' AND M_Product_ID = ?", prodId);
	    
	    return result == 1;
	}
//	private boolean isBOM(int prodId) {
//	    String sql = "SELECT 1 FROM M_Product WHERE IsBOM = 'Y' AND M_Product_ID = ?";
//
//	    try (PreparedStatement pstmt = DB.prepareStatement(sql, null)) {
//	        pstmt.setInt(1, prodId);
//
//	        try (ResultSet rs = pstmt.executeQuery()) {
//	            return rs.next(); // true if row exists
//	        }
//
//	    } catch (SQLException e) {
//	        log.log(Level.SEVERE, sql, e);
//	    }
//
//	    return false;
//	}//isBOM
	
	////get id and name when user select
	private Object[] getIDandNameByID(int ID) {
		
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		int id = 0;
		String name = "";
		String value = "";
	    String sql = "SELECT M_Product_ID, Name, Value FROM M_Product WHERE isBOM = 'Y' AND isActive='Y' AND AD_Client_ID = ?"
		          + " AND M_Product_ID = ?";
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;
	    try {
	    	pstmt = DB.prepareStatement(sql, null);
	    	pstmt.setInt(1, AD_Client_ID);
			pstmt.setInt(2, ID);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				id = rs.getInt(1);
				name = rs.getString(2);
				value = rs.getString(3);
			}
	    }catch(Exception e) {
	    	log.log(Level.SEVERE, sql, e);
			
	    }finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	    return new Object[] {id, name, value};
	}
	
	private BigDecimal getRateByProductID(int prod_id, int costCenterId) {
		
		DecimalFormat df = new DecimalFormat("#,##0.00");
										
//		String sql3 =
//    			"SELECT SUM(mc.CurrentCostPrice), SUM(mc.CurrentCostPriceLL) " +
//    			"FROM M_Product_Acct mpa " +
//    			"JOIN M_CostElement mce ON mpa.CostingMethod = mce.CostingMethod " +
//    			"JOIN M_Cost mc ON mc.M_CostElement_ID = mce.M_CostElement_ID " +
//    			"WHERE mpa.M_Product_ID = ? " +
//    			"AND mpa.CostingMethod <> 'I' " +
//    			"AND mc.IsActive='Y' " +
//    			"AND mce.IsActive='Y'";

    	String sql = " SELECT \n"
    			+ "    SUM(c.CurrentCostPrice) AS Total_CurrentCost,\n"
    			+ "    SUM(c.CurrentCostPriceLL) AS Total_CurrentCostLL\n"
    			+ " FROM M_Cost c\n"
    			+ " LEFT JOIN M_CostElement ce ON (c.M_CostElement_ID = ce.M_CostElement_ID)\n"   	
    			+ " WHERE ce.CostingMethod ='S' and c.m_product_id = ? and c.ad_org_id=? ";		
    	
    	PreparedStatement ps = null;
    	ResultSet rs = null;
    	try {		    	
	        
	        ps = DB.prepareStatement(sql, null);
			ps.setInt(1, prod_id);
			ps.setInt(2, costCenterId);
			rs = ps.executeQuery();

			BigDecimal totalCost = BigDecimal.ZERO;
			BigDecimal totalCostLL = BigDecimal.ZERO;
	        if (rs.next()) {
	        	totalCost   = rs.getBigDecimal(1);
	            totalCostLL = rs.getBigDecimal(2);	
	            
	            if (totalCost == null) totalCost = BigDecimal.ZERO;
                if (totalCostLL == null) totalCostLL = BigDecimal.ZERO;
	            
				BigDecimal total = totalCost.add(totalCostLL);
				return total;
			}
	        
	        if(totalCost == null) totalCost = BigDecimal.ZERO;
	        if(totalCostLL == null) totalCostLL = BigDecimal.ZERO;
	        
			BigDecimal total = totalCost.add(totalCostLL);
//			p_rateField.setValue(total);
			return total;

	    } catch (SQLException e) {
	        log.log(Level.SEVERE, sql, e);
	        return total;
	    }finally {
			DB.close(rs, ps);
			rs = null;
			ps = null;
		}    		
	    
	}//getRateByProductID
	
}