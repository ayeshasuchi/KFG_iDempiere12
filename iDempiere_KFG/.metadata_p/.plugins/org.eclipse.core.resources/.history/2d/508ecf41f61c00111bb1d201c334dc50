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

import java.math.BigDecimal;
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
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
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
import org.compiere.util.Trx;
import org.sysnova.model.X_T_FeedRequest;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.model.MPromotionReward;
import org.adempiere.webui.apps.AEnv;

/*
 * by ayesha
 */
public class WFeedReqLineView extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFeedReqLineView.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	
	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WFeedReqLineView";

	int orgID = 0;
	int m_C_BPartner_ID = 0;

	private String info = "";

	Grid productLayout = new Grid();

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

  	private int m_WindowNo;
 
	// ==================================
 	//
	private int m_location_ID = 0;
	private int m_feedMill_ID = 0;
	private int m_period_ID = 0;
	private int M_Product_Category_ID = 0;
	/////////////////////////////////////////////////////////////

	public WFeedReqLineView(int window_no, int location_ID, int feedMill_ID, int period_ID, int  Product_Category_ID) {
		m_WindowNo = window_no;
		m_location_ID = location_ID;
		m_feedMill_ID = feedMill_ID;
		m_period_ID = period_ID;
		M_Product_Category_ID = Product_Category_ID;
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
			//
			createMainPanel();
			createSelectionPanel();
			addOrderLine();
			ArrayList billInv_List = getRequestLine();
			for (int i = 0; i < billInv_List.size(); i++) {
				int bill_MR_ID = (Integer) billInv_List.get(i);
				addOrderLineDetail(i + 1, bill_MR_ID);
			}
			//
			addtotalpanel();

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	private ArrayList getRequestLine() {
		ArrayList data1 = new ArrayList();

		String sql = "Select tfr.T_FeedRequest_ID "
				+ " from T_FeedRequest tfr "
				+ " join m_product mp on (mp.m_product_ID = tfr.m_product_ID )"
				+ " where tfr.AD_Org_ID = " + m_location_ID
					+ " and tfr.isActive='Y' "
					+ "  and tfr.IsWaitingForVetting ='N' and tfr.IsApproved ='Y'  "
					+ " and tfr.C_Period_ID = "+m_period_ID 
					+" and mp.M_Product_Category_ID = "+M_Product_Category_ID
				+ " order by mp.value ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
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
	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
 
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

		MOrg location = new MOrg(Env.getCtx(), m_location_ID, null);
		
		row1.appendCellChild(new Label(), 3);
		
		Label t = new Label("Location");
		row1.appendCellChild(t,1);
		t.setStyle("font-weight:bold");

		t = new Label(location.getName());
		row1.appendCellChild(t,2);
 		 
		row1.appendCellChild(new Label(), 3);
		
		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		this.getChildren().clear();

		m_selectionList.clear();
 
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");

		Caption c1 = new Caption("Location");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Product");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);

		grpTotal.setStyle("height:8%;overflow:auto;position:absolute;width:99%;top:84%;");
		//this.appendChild(grpTotal);

		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	public void addOrderLine() {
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
		m_selectionList.clear();
		 
		totalAmt = Env.ZERO;

		Caption title2 = new Caption("Requisition Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		productColRow.appendCellChild(new Label(), 3);
		
		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendChild(t);
	 
		t = new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		t = new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 1);

		t = new Label("Demand Qty");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 1);
		t.setStyle("font-weight:bold;color:blue");
		
		t = new Label("Assigned FeedMill");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t, 3);
		t.setStyle("font-weight:bold;color:blue;text-align: center;");
 		
		productColRow.appendCellChild(new Label(), 3);
	}

	private void addOrderLineDetail(int sl, int T_FeedRequest_ID) {
		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		
		productColRow.appendCellChild(new Label(), 3);
		
		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);
		// m_selectionList.add(cb);
		// productColRow.appendChild(cb);

		X_T_FeedRequest feedReq = new X_T_FeedRequest(Env.getCtx(), T_FeedRequest_ID, null);
 		MProduct mp = new MProduct(Env.getCtx(), feedReq.getM_Product_ID(), null);

		String aa = "";

		aa = String.valueOf(mp.getValue());
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 1);
		
		if(feedReq.getAD_OrgTo_ID() <= 0) {
			t.setStyle("color: blue;");
		}

		aa = String.valueOf(mp.getName());
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);
		
		if(feedReq.getAD_OrgTo_ID() <= 0) {
			t.setStyle("color: blue;");
		}

		MUOM uom = new MUOM(Env.getCtx(), mp.getC_UOM_ID(), null);
		aa = String.valueOf(uom.getUOMSymbol());
		t = new Label(aa);
		t.setStyle("text-align: center");
		productColRow.appendCellChild(t, 1);
		
		if(feedReq.getAD_OrgTo_ID() <= 0) {
			t.setStyle("color: blue;text-align: center;");
		}
		 
		aa = "" + feedReq.getTargetQty();
		t = new Label(aa);
		productColRow.appendCellChild(t.rightAlign(), 1);
		
		if(feedReq.getAD_OrgTo_ID() <= 0) {
			t.setStyle("color: blue;");
		}
		
		aa = "";	
		if(feedReq.getAD_OrgTo_ID() > 0) {
			MOrg feedMill = new MOrg(Env.getCtx(),feedReq.getAD_OrgTo_ID(), null);
			aa = feedMill.getName();
		}
		t = new Label(aa);
		productColRow.appendCellChild(t, 3);	
		t.setStyle("font-weight:bold;text-align: center; color: green;");
		
		productColRow.appendCellChild(new Label(), 3);
	 
	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
 
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			dispose();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
 		}
	}
 
	// actionPerformed

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}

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
	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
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

	public void setOrgID(int org_id) {
		orgID = org_id;
	}

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	BigDecimal tamtl = Env.ZERO;
	BigDecimal vatamtl = Env.ZERO;
	BigDecimal tvatamtl = Env.ZERO;

	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalvatField = new Label();
	private Label TotaltvatField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	// ===============================================

	private void addtotalpanel() {
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 13);
		TotalRow.appendCellChild(TotalField.rightAlign(), 1);
		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");
	}
}
