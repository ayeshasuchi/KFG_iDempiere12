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
 * @work- This form to allocate advance payment with  invoice           *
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
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.sysnova.model.X_M_BID;
import org.compiere.model.X_M_Batch;
import org.sysnova.model.X_T_BID_Extend;
import org.sysnova.model.X_T_Bill_Checking;
import org.compiere.process.ProcessInfo;
import org.adempiere.exceptions.DBException;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Timebox;

public class WExtendBIDClosingTime extends Window
		implements IFormController, EventListener<Event>, ValueChangeListener {

	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WExtendBIDClosingTime.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "ExtendTime";

	int orgID = 0;
	int m_C_BPartner_ID = 0;

	private String info = "";

	Grid productLayout = new Grid();
	Panel parameterPanel = new Panel();

	// =====Schedule Info========
	private Label orgLabel = new Label();
	private WTableDirEditor orgField;

	int AD_Org_ID = 0;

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
	DecimalFormat df = new DecimalFormat();

	int C_Order_ID = 0;

	/////////////////////////////////////////////////////////////
	boolean isUpdated = false;
	private Textbox BID_textBox; // 12 Aug 09
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	private Label dateLabel1 = new Label();
	private WDatetimeEditor dateField1 = new WDatetimeEditor(); // 06 Oct 11 Muntasim

	Timebox dateTimeField = new Timebox(); // extended time

	String time11 = null;
	int login_User_ID = 0;

	int M_BID_ID = 0;
	java.sql.Date cdate1 = null;
	Timestamp minentry = null;

	private Textbox sms_textBox; // 12 Aug 09
	private Textbox desc_textBox; // 12 Aug 09
	private Label numberLabel = new Label();
	private NumberBox number_box = new NumberBox(false);
	private NumberBox number_box1 = new NumberBox(false);
	BigDecimal bid_offer_rate = Env.ZERO;

	private Textbox BID_productType;
	// private Textbox BID_location;

	Time ExtendedTime = null;
	Time DecisionDatetime = null;

	private Textbox exBox; // 12 Aug 09
	private Textbox BID_extTimeReason;

	 //private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms";
	// //test[have to be open]
	private final String URL = "jdbc:postgresql://172.16.253.22:5433/sms_15nov2022"; // test[have to be open]
	
	//====Added by Shusmita on 2024-05-18 
	private final String AppDB_URL = "jdbc:postgresql://172.16.253.22:5433/golocdb_23feb2026"; 
	private final String AppDB_user = "adempiere"; 
	private final String AppDB_password = "adempiere"; 
	
	/*
	private final String AppDB_URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String AppDB_user = "auctionapp"; 
	private final String AppDB_password = "auctionapp10";
	*/

	public WExtendBIDClosingTime() {
		initForm();		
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
			
			createMainPanel();
			createSelectionPanel();

			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	} // init

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		// Date set to Login Date
		// Org
		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		login_User_ID = Env.getAD_User_ID(Env.getCtx());

	} // dynParameter

	/**************************************************************************
	 * Create Selection Panel
	 */

	private void createSelectionPanel() {
		orgLabel.setValue("Org"); // 17 June 09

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

		Label t = new Label("BID No.");
		BID_textBox = new Textbox("");
		// BID_textBox.setWidth("400px");
		// BID_textBox.setHeight("50px");
		row1.appendCellChild(t.rightAlign(), 1);
		row1.appendCellChild(BID_textBox, 2);
		BID_textBox.addEventListener(Events.ON_CHANGE, this);

		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		row1.appendCellChild(orgLabel.rightAlign(), 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
		orgField.setReadWrite(false);

		t = new Label("ProductType");
		BID_productType = new Textbox("");
		row1.appendCellChild(t.rightAlign(), 1);
		row1.appendCellChild(BID_productType, 2);
		BID_productType.setReadonly(true);

		row1 = rows.newRow();


		numberLabel = new Label("Bid Qty");
		number_box.setValue("0");
		row1.appendCellChild(numberLabel.rightAlign(), 1);
		row1.appendCellChild(number_box, 2);
		number_box.setEnabled(false);

		numberLabel = new Label("Bid Offer Price");
		number_box1.setValue("0");
		row1.appendCellChild(numberLabel.rightAlign(), 1);
		row1.appendCellChild(number_box1, 2);
		number_box1.setEnabled(false);

		//row1 = rows.newRow();

		Label textLabel = new Label("SMS Text");
		sms_textBox = new Textbox("");
		// sms_textBox.setWidth("300px");
		sms_textBox.setHeight("50px");
		int maxLength = 200;
		sms_textBox.setMaxlength(maxLength);
		//row1.appendCellChild(textLabel.rightAlign(), 1);
		//row1.appendCellChild(sms_textBox, 4);
		sms_textBox.setReadonly(true);
		ZKUpdateUtil.setWidth(sms_textBox, "100%");

		textLabel = new Label("Bid Description:");
		desc_textBox = new Textbox("");
		desc_textBox.setWidth("400px");
		desc_textBox.setHeight("50px");
		row1.appendCellChild(textLabel.rightAlign(), 1);
		row1.appendCellChild(desc_textBox, 3);
		desc_textBox.setReadonly(true);
		ZKUpdateUtil.setWidth(desc_textBox, "100%");

		row1 = rows.newRow();

		dateLabel.setText(Msg.getMsg(Env.getCtx(), "SendingDate"));
		row1.appendCellChild(dateLabel.rightAlign(), 1);
		row1.appendCellChild(dateField.getComponent(), 2);
		dateField.setReadWrite(false);

		dateLabel1.setText(Msg.getMsg(Env.getCtx(), "ClosingDate"));
		row1.appendCellChild(dateLabel1.rightAlign(), 1);
		row1.appendCellChild(dateField1.getComponent(), 6);
		dateField1.setReadWrite(false);

		row1 = rows.newRow();
		// row1.setStyle("background-color: #f0f8ff ");
		t = new Label("Extend Time");
		t.setStyle(" color: green; font-weight: bold");
		row1.appendCellChild(t.rightAlign(), 1);
		row1.appendCellChild(dateTimeField, 2);
		dateTimeField.addEventListener(Events.ON_CHANGE, this);
		ZKUpdateUtil.setWidth(dateTimeField, "100%");

		t = new Label("Extend");
		exBox = new Textbox("");
		row1.appendCellChild(t.rightAlign(), 1);
		row1.appendCellChild(exBox, 2);
		exBox.setReadonly(true);

		t = new Label("Reason for Time Extension");
		t.setStyle(" color: green; font-weight: bold");
		row1.appendCellChild(t.rightAlign(), 2);
		BID_extTimeReason = new Textbox("");
		BID_extTimeReason.setWidth("400px");
		BID_extTimeReason.setHeight("50px");
		row1.appendCellChild(BID_extTimeReason, 2);
		ZKUpdateUtil.setWidth(BID_extTimeReason, "100%");

		confirmPanel.setEnabled("Ok", true);

	} // createSelectionPanel

	private Grid totalgrid = new Grid();
	Rows prows1 = totalgrid.newRows();
	Row topRow1 = null;

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.getChildren().clear();

		m_selectionList.clear();

		// grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%;
		// overflow:auto");
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");

		confirmPanel.setStyle("height:30px; width:20%;top:80%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);

	} // createMainPanel

	private ArrayList getAdvancePayment() {
		ArrayList payList = new ArrayList();
		int C_Payment_ID = 0;

		String sql = "Select C_Payment_ID from C_Payment "
				+ " where isAllocated='N' and docstatus in ('CO','CL') and C_Order_ID = " + C_Order_ID;

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		// pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Payment_ID = rs.getInt(1);
				payList.add(C_Payment_ID);
			}
			/*
			 * rs.close(); pstmt.close();
			 */
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return payList;
	}

	private ArrayList getAdvancePayment_BP(int bp_ID) {
		ArrayList payList = new ArrayList();
		int C_Payment_ID = 0;

		String sql = "Select C_Payment_ID from C_Payment "
				+ " where  isAllocated='N' and docstatus in ('CO','CL') and C_BPartner_ID = " + bp_ID;

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		// pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Payment_ID = rs.getInt(1);
				payList.add(C_Payment_ID);
			}
			/*
			 * rs.close(); pstmt.close();
			 */
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return payList;
	}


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
			// need to de-select the others in group

			//////////////////////////////// my enable okk
			enableOK();

		} // JCheckBox or JRadioButton

		else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			if (isEntered) {
				return;
			} else {
				isEntered = true;
			}
			payment_isCheck();

		} else if (source == BID_textBox) {

			M_BID_ID = 0;
			
			Timestamp dcdateTime = null;

			String bidno = "" + BID_textBox.getValue();
			
			String isConfirmed="N";

			if (bidno != null && !bidno.equals("null") && !bidno.isEmpty() && !bidno.isBlank()) {

				String sql = " select m_bid_ID , DecisionDate,coalesce(isConfirmed,'N') isConfirmed"
						+ " from m_bid where value ='" + bidno + "' "
						+ " and isactive ='Y' " + "";

				PreparedStatement pstmt = null;
				ResultSet rs = null;
				try {
					pstmt = DB.prepareStatement(sql, get_TrxName());
					rs = pstmt.executeQuery();
					while (rs.next()) {
						M_BID_ID = rs.getInt(1);
						DecisionDatetime = rs.getTime(2);
						dcdateTime = rs.getTimestamp(2);
						ExtendedTime = rs.getTime(2);
						isConfirmed=rs.getString(3);
					}
				} // try
				catch (SQLException ex) {
					throw new DBException(ex);
				} finally {
					DB.close(rs, pstmt);
					rs = null;
					pstmt = null;
				}

				if (M_BID_ID > 0) {
					X_M_BID bid = new X_M_BID(Env.getCtx(), M_BID_ID, null);

					Timestamp now = new Timestamp(System.currentTimeMillis());
					now = Util.removeTime(now);

					Timestamp dcdate = bid.getDecisionDate();
					dcdate = Util.removeTime(dcdate);

					int org_ID = bid.getAD_Org_ID();
					boolean isorgaccess = getOrgAccess(org_ID, login_User_ID);
					if (!isorgaccess) {
						clearheader();
						FDialog.error(m_WindowNo, form, "FillMandatory", "Org access not found.");
						return;
					}
					
					if(isConfirmed.equals("Y")){
						clearheader();
						FDialog.error(m_WindowNo, form, "FillMandatory", "Auction is already confirmed. This can not be extended");
						return;
					}

					Calendar calendar = Calendar.getInstance();
					if (!bid.getM_Product_Type().contains("MZ"))
					{
						//2 days 
						calendar = Calendar.getInstance();
					    calendar.add(Calendar.DATE, -2);
					    java.util.Date days_2 = calendar.getTime();
					    Timestamp days_2_t = new Timestamp(days_2.getTime()); 
					    
					    if (dcdate.before(days_2_t)) {
							clearheader();
							FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct BID no within 2 days");
							return;
						} 
					}else {
						//15 days 
						calendar = Calendar.getInstance();
					    calendar.add(Calendar.DATE, -15);
					    java.util.Date days_15 = calendar.getTime();
					    Timestamp days_15_t = new Timestamp(days_15.getTime()); 
					    
					    if (dcdate.before(days_15_t)) {
							clearheader();
							FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct BID no within 15 days");
							return;
						} 
					}
					
					
					/*
					if (!now.equals(dcdate)) {
						clearheader();

						FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct BID no with current date");
						return;
					} else {
					*/
						dateField1.setValue(bid.getDecisionDate());
						dateTimeField.setValue(DecisionDatetime);

						if (ExtendedTime != null) {

							Date CDate = new Date(dcdateTime.getTime());
							java.sql.Date cdate1 = new java.sql.Date(CDate.getTime());
							System.out.println(cdate1);

							String sminentry = null;
							sminentry = cdate1.toString() + " " + ExtendedTime;
							System.out.println(sminentry);
							Timestamp minentry = Timestamp.valueOf(sminentry);
							System.out.println(minentry);

							dateField1.setValue(minentry);
							dateTimeField.setValue(ExtendedTime);
						}

						orgField.setValue(bid.getAD_Org_ID());
						BID_productType.setValue(bid.getM_Product_Type());
						
						number_box.setValue(bid.getQty());
						number_box1.setValue(bid.getPriceoffer());
						String desc = "";

						if (bid.getDescription() != null) {
							
							desc = bid.getDescription();
							desc_textBox.setValue(desc);							
						} 

						bid_offer_rate = bid.getPriceoffer();

						sql = " select SendDate from m_bidline where m_bid_ID = " + M_BID_ID + " and isactive ='Y' "
								+ "";

						pstmt = null;
						rs = null;
						try {
							pstmt = DB.prepareStatement(sql, get_TrxName());
							rs = pstmt.executeQuery();
							while (rs.next()) {
								dateField.setValue(rs.getTimestamp(1));

							}
						} // try
						catch (SQLException ex) {
							throw new DBException(ex);
						} finally {
							DB.close(rs, pstmt);
							rs = null;
							pstmt = null;
						}
					//}
				}

			} else {

				clearheader();

				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct BID no");
				return;
			}
		} else if (source == dateTimeField) {
			// System.out.println("dateTimeField");
			// System.out.println(dateTimeField.getValue());
			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
			time11 = sdf.format(dateTimeField.getValue());

			// ============checking previous
			Timestamp ts = (Timestamp) dateField1.getValue();
			Date CDate = new Date(ts.getTime());
			java.sql.Date cdate1 = new java.sql.Date(CDate.getTime());
			//System.out.println(cdate1);

			if (time11 == null) {
				DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
				time11 = dateFormat.format(dateTimeField.getValue());
			}

			String sminentry = null;
			sminentry = cdate1.toString() + " " + time11;
			//System.out.println(sminentry);
			Timestamp minentry = Timestamp.valueOf(sminentry);
			//System.out.println(minentry);

			if (minentry.before(ts)) {
				dateTimeField.setValue(DecisionDatetime);

				if (ExtendedTime != null) {
					dateTimeField.setValue(ExtendedTime);
				}
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct Extended Time");
				return;
			}
			if (minentry.equals(ts)) {
				dateTimeField.setValue(DecisionDatetime);

				if (ExtendedTime != null) {
					dateTimeField.setValue(ExtendedTime);
				}
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct Extended Time");
				return;
			}

			String timeinwords = "";

			long duration = minentry.getTime() - ts.getTime();
			//System.out.println(formatDuration(duration));

			exBox.setValue("" + formatDuration(duration));

			// end
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
			// SessionManager.getAppDesktop().closeActiveWindow();
		}

	}

	private void clearheader() {

		M_BID_ID = 0;
		BID_textBox.setValue("");
		dateField1.setValue(null);
		dateTimeField.setValue(null);
		orgField.setValue(null);
		BID_productType.setValue("");
		// BID_location.setValue("");
		number_box.setValue(Env.ZERO);
		number_box1.setValue(Env.ZERO);
		desc_textBox.setValue("");
		dateField.setValue(null);
		exBox.setValue("");
		sms_textBox.setValue("");
	}

	private boolean getOrgAccess(int org_ID, int login_User_ID) {

		KeyNamePair[] getList = getorg(org_ID);
		for (int i = 0; i < getList.length; i++) {
			if (getList[i].getKey() > 0 && getList[i].getKey() == org_ID) {
				return true;
			}
		}

		return false;
	}

	/**
	 * Get Array of getCharges
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getorg(int AD_Org_ID) {
		String sql = "" + "SELECT AD_Org_ID,Name  FROM  AD_Org" + " ORDER BY Name" + "";
		// System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(sql, "AD_Org", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO),
				true);
	} // getCharges

	String contractNo = "";
	String docstatus = "";
	int c_bpartner_ID = 0;
	Date datestart = null;
	Date datefinish = null;
	int c_Order_ID = 0;
	String approved = "";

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

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	boolean isEntered = false;
	Timestamp senddate = null;

	private void payment_isCheck() {
		try {

			if (M_BID_ID <= 0) {

				FDialog.error(m_WindowNo, form, "Error", "Enter BID No.");
				isEntered = false;// 29 July 09
				return;
			}

			Timestamp ts = (Timestamp) dateField1.getValue();
			Date CDate = new Date(ts.getTime());
			cdate1 = new java.sql.Date(CDate.getTime());
			System.out.println(cdate1);

			if (time11 == null) {
				DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
				time11 = dateFormat.format(dateTimeField.getValue());
			}

			String sminentry = null;
			sminentry = cdate1.toString() + " " + time11;
			System.out.println(sminentry);
			minentry = Timestamp.valueOf(sminentry);
			System.out.println(minentry);

			SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
			time11 = sdf.format(dateTimeField.getValue());

			// ============checking previous

			if (minentry.before(ts)) {
				dateTimeField.setValue(DecisionDatetime);

				if (ExtendedTime != null) {
					dateTimeField.setValue(ExtendedTime);
				}
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct Extended Time");
				isEntered = false;// 29 July 09
				return;
			}
			if (minentry.equals(ts)) {
				dateTimeField.setValue(DecisionDatetime);

				if (ExtendedTime != null) {
					dateTimeField.setValue(ExtendedTime);
				}
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Correct Extended Time");
				isEntered = false;// 29 July 09
				return;
			}

			String reason = BID_extTimeReason.getValue();

			if (reason == null || reason.isEmpty()) {
				FDialog.error(m_WindowNo, form, "FillMandatory", "Enter Reason for Time Extension");
				isEntered = false;// 29 July 09
				return;
			}

			long startDateMilSec = minentry.getTime();

			try {

				FDialog.ask(m_WindowNo, form, "", " Do you want to extend time  ? ", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							payment_Save();

						} else {
							isEntered = false;
							return;
						}
					}
				});
			} catch (Exception e) {

			}

		}

		catch (Exception e1) {
			e1.printStackTrace();
		}

	}

	int paymentId = 0;
	int print_ID = 0;
	String locName = "";

	private void payment_Save() {
		boolean isCommit = true;
		Timestamp now = new Timestamp(System.currentTimeMillis());
		info = "";
		String sms_text = "";

		String closing_date = new SimpleDateFormat("dd-MMM-yyyy hh:mm a").format(minentry); // === Added by Shusmita to
																							// change date & time format
																							// on 03-09-2015

		//HashMap mobileList = getBP_Mobile_List(M_BID_ID);
		int mobile_count = 0;
		Timestamp senddate = (Timestamp) dateField.getValue();

		Timestamp DateTrx1 = (Timestamp) dateField1.getValue();
		Date CDate = new Date(DateTrx1.getTime());
		java.sql.Date cdate1 = new java.sql.Date(CDate.getTime());

		if (time11 == null) {
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			time11 = dateFormat.format(dateTimeField.getValue());
		}

		String sminentry = null;
		sminentry = cdate1.toString() + " " + time11;
		Timestamp minentry = Timestamp.valueOf(sminentry);

		String reason = BID_extTimeReason.getValue();
		
		Connection app_conn = null; //java.sql.DriverManager.getConnection(AppDB_URL,AppDB_user,AppDB_password);
		Statement pstmt = null;
		
		try
		{
			
			app_conn = java.sql.DriverManager.getConnection(AppDB_URL,AppDB_user,AppDB_password);
			app_conn.setAutoCommit(false);
			
        }
		catch (Exception e)
		{
			 System.out.println("Exception::"+e.getMessage());
			 try {
				app_conn = java.sql.DriverManager.getConnection(AppDB_URL,AppDB_user,AppDB_password);
				app_conn.setAutoCommit(false);
			 }
			 catch (Exception e1)
				{
					 System.out.println("Exception::"+e1.getMessage());
				}
		}

		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName("ExtendTime"), true);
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Time not extended");
				return;
			}
			if (trx.isActive()) {

				//if (mobileList != null && mobileList.size() > 0) {
					X_M_BID bid = new X_M_BID(Env.getCtx(), M_BID_ID, get_TrxName());

					// ==================== history
					X_T_BID_Extend BID_Extend = new X_T_BID_Extend(Env.getCtx(), 0, get_TrxName());
					BID_Extend.setDecisionDate(bid.getDecisionDate());
					BID_Extend.setDateTo(minentry);
					BID_Extend.setM_BID_ID(M_BID_ID);
					
					if (reason != null && !reason.isEmpty()) {
						BID_Extend.setDescription(reason);
					}

					if (!BID_Extend.save()) {
						isCommit = false;
						info = "BID closing time not extened.";
					}
					// end
					else {

						bid.setDecisionDate(minentry);
						bid.setProcessed(false);

						if (!bid.save()) {
							isCommit = false;
							info = "BID closing time not extened.";
						} else {
							
							//=== Added by Shusmita to insert into server-10 database for bidding App =====
							if(isCommit!=false) 
							{
								try
								{
									//app_conn = java.sql.DriverManager.getConnection(AppDB_URL,AppDB_user,AppDB_password);
									
									if(app_conn==null){
										isCommit=false;
								    	info=info+"\n Not Connected with the Ad Schedule database";
								    }
									pstmt = app_conn.createStatement();
									
									if(isCommit!=false) {
										app_conn.setAutoCommit(false);
										
										String app_query = " SELECT  M_BID_ID from M_BID \n" + 
												"  where M_BID_ID="+M_BID_ID ;
										
										Statement app_stmt_1 = null;
										ResultSet app_rs = null;
										
										app_stmt_1 = app_conn.createStatement(); ;
										app_rs = app_stmt_1.executeQuery(app_query);
										
										if (app_rs.next())
										{
											String SQL  = " Update M_BID  set DecisionDate = '"+minentry+"',Processed='N'" 
											    	+" where M_BID_ID = "+M_BID_ID;
									  									
											    int isSave=pstmt.executeUpdate(SQL); 
											    if(isSave<1){
											    	isCommit=false;
											    	info=info+"\n Not updated in Server-10 database.";
											    }
										}
										else
										{
									    	info=info+"\n Nothing to update in Server-10 database.";										    
										}
										app_stmt_1.close();
										app_rs.close();
									}
								    
								}
								catch (SQLException e)
								{
							    	isCommit=false;
									System.out.println("exp::"+e.getMessage());
								}

							}
							
							//=== End by Shusmita

							/*
							if (!bid.getM_Product_Type().contains("MZ"))
								sms_text = bid.getValue() + " " + bid.getM_Product_Type() + " " + bid.getQty() + " "
										+ bid_offer_rate + " by " + closing_date + " ";
							else  
								sms_text = bid.getValue().substring(4, 7) + " " + bid.getM_Product_Type() + " " + " by "
										+ closing_date + " ";
							 

							mobile_count = mobileList.size();
							Set set = mobileList.entrySet();
							// Get an iterator
							Iterator i = set.iterator();
							String customerMobNO = null;
							int count = 0;
							while (i.hasNext()) {
								Map.Entry me = (Map.Entry) i.next();
								//System.out.print(me.getKey() + ": ");
								//System.out.println(me.getValue());
								String bp_id_str = (String) me.getKey();
								int bp_id = Integer.parseInt(bp_id_str);
								String mobile_number = (String) me.getValue();
								String type = "BID";
								java.sql.Connection conn = null;
								java.sql.Statement st = null;
								int ID = -1;
								// Start SL10001
								// boolean isCommit=true;
								// End SL10001
								try
		            			{
		            				
		            				 
		            				String sql = "SELECT nextval('outbox_id_seq')";
		            				
		            				java.sql.Statement stmt = myRemote.createStatement();
		            				java.sql.ResultSet rset = stmt.executeQuery(sql);
		            				while(rset.next())
		            				{
		            				  ID = rset.getInt(1);	
		            				}
		            				stmt=null;
		            				rset=null;
		            				//ID = DB.getSQLValue(get_TrxName1(), sql);  // Disabled
		                           

		            				int no=-1;
		            				//conn = DB.getConnectionRW(true); //Disabled            				
//		            				if(conn != null)
//		            					st = conn.createStatement();
		            				
		            				if(myRemote != null) 
		            					st = myRemote.createStatement();
		            				
		            				sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\") " +
		            						"VALUES ("+ID+",'"+mobile_number+"','"+sms_text+"',TO_DATE('"+senddate+"','YYYY-MM-DD'),'"+type+"')";
		            				if(st != null)
		            					no = st.executeUpdate(sql); 
		            				//Start SL10001
		            				if(no < 1)
		            				{
		            					isCommit=false;            					
		            				}
		            				else{
		            					customerMobNO= customerMobNO+" , "+mobile_number;
		            				} // end SL1001
		            			}//try
		            			catch (Exception ex) 
		            			{
		            				log.warning(ex.getMessage());
		            				System.out.println("insert outbox exception :"+ex.getMessage());
		            			}
								
								if (isCommit) {
									count++;
								}
								 trx.commit(true);
							}
							if (bid != null)
								info = "Bid ID:" + bid.getValue() + "\n";
							info = info + count + " data inserted.";
							// Start SL10001
							if (customerMobNO == null)
								info = info + " And sms failer mobileNo list :" + customerMobNO;
							// end SL10001

							// while(i.hasNext()) end
							*/
						} // if(mobileList !=null && mobileList.size()>0) end
					}
				//}

				if (isCommit == true) {
					trx.commit();
					isSave = true;
					
			        app_conn.commit();


					FDialog.info(m_WindowNo, form, "Time extended.<br>" + info);

					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
				} else {
					isCommit = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep " + e1.getMessage());
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg = lastError + info
							+ "<br><font color=red><br>Error: Production not saved . Please try again.</font>";
					FDialog.error(m_WindowNo, "Error", "" + retMsg);
				}
			} else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "<font color=red>Error :Transaction: " + trx.getTrxName()
						+ " is unable to Active.Please try again.</font>";
				FDialog.error(m_WindowNo, "Error", info);
				isSave = false;
			}
		} catch (Exception ex) {
			System.out.println("production order exception " + ex.getMessage());
			info = info + "<font color=red> Error : BID Not updated.Plese Give entry Again.</font>" + ex.getMessage();
			FDialog.error(m_WindowNo, "Error", ex + "<br> " + info);
			isSave = false;
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
		} finally {
			if (trx != null)
				trx.close();
			try {
		        if(app_conn != null)
		        	app_conn.close();
		        if(pstmt != null)
		        	pstmt.close();
			}
			catch (Exception ea) {
				System.out.println("trx Rollback Excep" + ea.getMessage());
			}
		}

		try {
			SessionManager.getAppDesktop().closeActiveWindow();
		} catch (Exception e3) {
			System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
		}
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
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		if (name.equals("paidInvAmt")) {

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
	private String isPeriodOpen(Timestamp DateTrx) throws Exception {
		String isPeriodOpen = "";
		// Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private boolean isIntegerValue(BigDecimal bd) {
		boolean ret;

		try {
			bd.toBigIntegerExact();
			ret = true;
		} catch (ArithmeticException ex) {
			ret = false;
		}
		return ret;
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

	public boolean getUpdated() {
		return isUpdated;
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printPayment(int C_AlloocationHdr_ID, String C_Payment_ID) {

		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='Cheque Print Format With Allocation' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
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
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("C_AllocationHdr_ID");
			para.setP_Number(C_AlloocationHdr_ID);
			para.setInfo("C_AllocationHdr_ID");
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;

		m_pi = new ProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());

		try {
			trx1 = Trx.get(Trx.createTrxName(get_TrxName()), true);
			ReportStarter pp = new ReportStarter();
			boolean isprint = pp.startProcess(Env.getCtx(), m_pi, trx1);
			if (isprint) {
				// try {
				String updateSql = "Update C_Payment set isprinted='Y' where C_Payment_ID in (" + C_Payment_ID + ")";
				int a = DB.executeUpdate(updateSql);
				// } catch (Exception e) {
				// e.printStackTrace();
				// }
			} else {
				// try {
				String updateSql = "Update C_Payment set R_PnRef_DC='' where C_Payment_ID=" + C_Payment_ID;
				int a = DB.executeUpdate(updateSql);
				// } catch (Exception e) {
				// e.printStackTrace();
				// }

			}
			trx1.commit();
			trx1.close();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (trx1 != null) {
				trx1.close();
				trx1 = null;
			}
		}
		return true;
	}

	// ==============Added by Ayesha for CrMemo
	private void addCrMemoLine() {

	}

	private void addDisplayCrMemo(int crMemo_id) {

	}

	private ArrayList getCrMemo_BP(int bp_ID, int C_DocType_ID) {
		ArrayList CrList = new ArrayList();
		int C_Invoice_ID = 0;
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		String sql =

				"	select c_invoice_id from c_invoice "
						// +" where c_doctype_id in( select c_doctype_id from c_doctype where
						// docbasetype in ('ARC','APC') "
						+ "	where c_doctype_id = " + C_DocType_ID
						// +" and isActive='Y' and ad_client_id = "+AD_Client_ID+") "
						+ "	and ad_client_id = " + AD_Client_ID + " and docstatus in ('CO','CL') "
						+ "	and C_BPartner_ID = " + bp_ID;

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Invoice_ID = rs.getInt(1);
				CrList.add(C_Invoice_ID);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return CrList;
	}

	private ArrayList getCrMemo(int C_DocType_ID) {
		ArrayList CrList = new ArrayList();
		int C_Invoice_ID = 0;
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		String sql =

				"	select c_invoice_id from c_invoice "
						// +" where c_doctype_id in( select c_doctype_id from c_doctype where
						// docbasetype in ('ARC','APC') "
						+ "	where c_doctype_id = " + C_DocType_ID
						// +" and isActive='Y' and ad_client_id = "+AD_Client_ID+") "
						+ "	and ad_client_id = " + AD_Client_ID + " and docstatus in ('CO','CL') "
						+ " and C_Order_ID = " + C_Order_ID;

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				C_Invoice_ID = rs.getInt(1);
				CrList.add(C_Invoice_ID);
			}

		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return CrList;
	}

	private int getInv_DocType() {
		int C_DocType_ID = 0;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		try {
			String sql_chk = "Select C_DocType_ID from C_DocType where docbaseType='APC' and isActive='Y' and AD_Client_ID="
					+ AD_Client_ID;

			PreparedStatement pstmt1 = DB.prepareStatement(sql_chk.toString(), null);
			ResultSet rs1 = pstmt1.executeQuery();
			while (rs1.next()) {
				C_DocType_ID = rs1.getInt(1);
			}
			rs1.close();
			pstmt1.close();
		} catch (SQLException e1) {
			log.log(Level.SEVERE, "", e1);
		}

		return C_DocType_ID;
	}

	public static final String getDayName(final Date minentry, final java.util.Locale locale) {
		SimpleDateFormat df = new SimpleDateFormat("EEEE", locale);
		return df.format(minentry);
	}

	public HashMap getBP_Mobile_List(int BID_ID) {
		HashMap data = new HashMap();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append("SELECT" + " bp.c_bpartner_id, phone" + // 1,2,3
				" FROM " + " M_BIDLine pro" + " JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)"
				+ " JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id and bploc.isactive='Y') "
				+ " WHERE  pro.isActive='Y'" + " and pro.M_BID_ID =" + BID_ID + " " + "");

		// System.out.println("sales to agent getProductList1
		// sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String c_bpartner_id = rs.getString(1);
				String ph_no = rs.getString(2);
				if (ph_no != null && !ph_no.equals(""))
					data.put(c_bpartner_id, ph_no);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		// System.out.println("data::"+data);
		return data;
	}

	private KeyNamePair[] getLocation() {
		String sql = "" + " SELECT " +
		// " rl.name || '['|| rl.value ||']',AD_Ref_List_ID " +
				" AD_Ref_List_ID ,rl.value  " +
				// " AD_Ref_List_ID ,rl.value||'-'|| rl.name " +
				" FROM  AD_Reference r  " + " join AD_Ref_List rl on (rl.AD_Reference_id=r.AD_Reference_id)"
				+ " WHERE  " + " r.name ='BID_Partner_Location'" +
				// " r.AD_Reference_ID=279"+
				" ORDER BY rl.name"; // 17 June 09
		System.out.println("sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	}

	private static String formatDuration(long duration) {
		long hours = TimeUnit.MILLISECONDS.toHours(duration);
		long minutes = TimeUnit.MILLISECONDS.toMinutes(duration) % 60;
		long seconds = TimeUnit.MILLISECONDS.toSeconds(duration) % 60;
		long milliseconds = duration % 1000;
		// return String.format("%02d:%02d:%02d,%03d", hours, minutes, seconds,
		// milliseconds);
		return String.format("%02d:%02d:%02d ", hours, minutes, seconds);
	}

}
