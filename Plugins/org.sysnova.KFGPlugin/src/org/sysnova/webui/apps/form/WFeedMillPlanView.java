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
import java.util.Map;
import java.util.Properties;
import java.util.Set;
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
import org.adempiere.webui.util.ZKUpdateUtil;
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
import org.compiere.model.MForecast;
import org.compiere.model.MForecastLine;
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
import org.compiere.model.Query;
import org.compiere.model.X_M_ForecastLine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.sysnova.model.X_T_FeedMillPlan;
import org.sysnova.model.X_T_FeedRequest;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.exceptions.DBException;
import org.sysnova.model.MPromotionReward;
import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;

/*
 * by ayesha
 */
public class WFeedMillPlanView extends Window implements EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;
	/** Optional Transaction */
	private String m_trxName = null;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFeedMillPlanView.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Groupbox grpSelectionPanel = new Groupbox();

	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName = "WFeedMillPlanView";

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
	private ArrayList m_feedMillList = new ArrayList();
	// ==================================
	private int m_period_ID = 0;
	int m_M_Forecast_ID = 0;
	/////////////////////////////////////////////////////////////

	public WFeedMillPlanView(int window_no, int period_ID, ArrayList feedMillList, int M_Forecast_ID) {
		m_WindowNo = window_no;
		m_period_ID = period_ID;
		m_feedMillList = feedMillList;
		m_M_Forecast_ID= M_Forecast_ID;
		//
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
	ArrayList billInv_List = new ArrayList();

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
			billInv_List = getRequestLine();
			for (int i = 0; i < billInv_List.size(); i++) {
				Vector line = (Vector) billInv_List.get(i);
				addOrderLineDetail(i + 1, line);
			}
			//
			addtotalpanel();

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
		
		//		
		if(m_M_Forecast_ID > 0) {
			confirmPanel.setEnabled("Ok", false);
		}else {
			confirmPanel.setEnabled("Ok", true);
		}
		//
	} // init

	private ArrayList getRequestLine() {
		ArrayList data1 = new ArrayList();

		String e_select = "";
		for (int i = 0; i < m_feedMillList.size(); i++) {
			Vector line = (Vector) m_feedMillList.get(i);
			int feedMill_ID = (Integer) line.get(0);
			//
			if(m_M_Forecast_ID > 0) {
				e_select = e_select + " , sum(case when tfr.AD_Org_ID = " + feedMill_ID
						+ " then round((Qty/1000),2) else 0 end ) as planQty_" + i;
			}else {
				e_select = e_select + " , sum(case when tfr.AD_Org_ID = " + feedMill_ID
						+ " then ForecastQty else 0 end ) as planQty_" + i;
			}
			
		}
		//
		String sql = "";
		
		if(m_M_Forecast_ID > 0) {
			sql =  "Select mpc.name" + e_select + " from M_ForecastLine tfr "	
					+ " join m_product mp on (mp.m_product_ID = tfr.m_product_ID ) "
					+ "join m_product_category mpc on(mp.m_product_category_ID = mpc.m_product_category_ID) "
					+ " where tfr.isActive='Y' " + " and tfr.C_Period_ID = " + m_period_ID + " group by mpc.name ";	
		}
		else {
			 sql =  "Select mpc.name" + e_select + " from T_FeedMillPlan tfr "	
				+ " join m_product mp on (mp.m_product_ID = tfr.m_product_ID ) "
				+ "join m_product_category mpc on(mp.m_product_category_ID = mpc.m_product_category_ID) "
				+ " where tfr.isActive='Y' " + " and tfr.C_Period_ID = " + m_period_ID + " group by mpc.name ";			
		}
		
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getString(1));
				//
				for (int i = 0; i < m_feedMillList.size(); i++) {
					line.add(rs.getBigDecimal(i + 2));
				}
				data1.add(line);
				//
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

		row1.appendCellChild(new Label(), 3);

		Label t = new Label("Period");
		row1.appendCellChild(t, 1);
		t.setStyle("font-weight:bold");

		MPeriod pr = new MPeriod(Env.getCtx(), m_period_ID, null);
		t = new Label(pr.getName());
		row1.appendCellChild(t, 2);
		t.setStyle("font-weight: bold; color: blue;");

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
		grptotalPanel
				.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);

		grpTotal.setStyle("height:8%;overflow:auto;position:absolute;width:99%;top:84%;");
		// this.appendChild(grpTotal);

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

		Caption title2 = new Caption("Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);

		productColRow = productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		// productColRow.appendChild(t);

		t = new Label("Product Category");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t, 3);

		for (int i = 0; i < m_feedMillList.size(); i++) {
			Vector line = (Vector) m_feedMillList.get(i);
			t = new Label("" + line.get(1) + " (MT)");
			productColRow.appendCellChild(t, 2);
			t.setStyle("font-weight:bold;color: blue;");
		}

	}

	private void addOrderLineDetail(int sl, Vector line) {
		productColRow = productRows.newRow();
		if (sl % 2 == 0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		Checkbox cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		// productColRow.appendChild(cb);

		String name = "" + line.get(0);

		String aa = "";

		aa = String.valueOf(name);
		Label t = new Label(aa);
		productColRow.appendCellChild(t, 3);

		BigDecimal planQty = Env.ZERO;
		for (int i = 0; i < m_feedMillList.size(); i++) {

			planQty = (BigDecimal) line.get(i + 1);
			Textbox qtyField = new Textbox(); // calculator take more space
			qtyField.setValue("" + planQty);
			productColRow.appendCellChild(qtyField, 2);
			ZKUpdateUtil.setWidth(qtyField, "100%");

			if (i % 2 == 0)
				qtyField.setStyle("font-weight:bold; background-color: #EDF4F2;text-align:right;");
			else
				qtyField.setStyle("font-weight:bold; background-color: #f4edef;text-align:right;");

			qtyField.setReadonly(true);
		}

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
			isCheck_Save();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
		}
	}

	// actionPerformed
	ArrayList saveDataList = new ArrayList();

	private void isCheck_Save() {

		try {

			boolean isAtLeastOneSelected = false;

			getForecastLine();
			if (saveDataList.size() <= 0) {
				FDialog.error(m_WindowNo, this, "Error", "No record has been found.Please click on Cancel to exit.");
				return;
			}

			//
			String givenMovementList_msg = "<b><font size=1>Confirm Forecast Qty.</font></b>";
			givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr BGCOLOR='#C0C0C0'>"
					+ " <td colspan=5><font size=1>Category</font></td>";
			//
			for (int i = 0; i < m_feedMillList.size(); i++) {
				Vector line = (Vector) m_feedMillList.get(i);
				givenMovementList_msg = givenMovementList_msg + "<td ><font size=1>" + line.get(1) + "</font></td>";
			}
			givenMovementList_msg = givenMovementList_msg + "</tr>";
			//
			BigDecimal planQty = Env.ZERO;
			for (int i = 0; i < billInv_List.size(); i++) {
				Vector line = (Vector) billInv_List.get(i);
				String name = "" + line.get(0);

				givenMovementList_msg = givenMovementList_msg + "<tr>"
						+ "<td colspan=5 BGCOLOR='#4E9258'><font size=-2>" + name + "</font></td>";

				for (int j = 0; j < m_feedMillList.size(); j++) {

					planQty = (BigDecimal) line.get(j + 1);
					givenMovementList_msg = givenMovementList_msg
							+ "<td style=\"background-color:#66FFCC; text-align: right;\" ><font size=-2>" + planQty
							+ "</font></td>";
				}

				givenMovementList_msg = givenMovementList_msg + "</tr>";
			}
			//

			givenMovementList_msg = givenMovementList_msg + "</td></tr>";
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

			try {
				FDialog.ask(m_WindowNo, this, givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							try {
								cmd_save();
							} catch (Exception e) {
								e.printStackTrace();
							}

						} else {
							return;
						}
					}

				});
			} catch (Exception e2) {
				// TODO: handle exception
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}
	}

	boolean isSave = false;

	private void cmd_save() {
		Timestamp now = new Timestamp(System.currentTimeMillis());
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		Object orgFieldvalue = null;
		MPeriod pr = new MPeriod(Env.getCtx(), m_period_ID, null);
		//
		isSave = true;
		info = "";
		//
		
		if (m_M_Forecast_ID <= 0) {
			String sql = "select mf.M_Forecast_ID from M_Forecast mf" + "  where mf.C_Year_ID = "
					+ pr.getC_Year_ID() + " fetch first row only ";
			m_M_Forecast_ID = DB.getSQLValue(null, sql);
		}
		
		//
		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			//
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else { // Transaction is not active
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, this, info + "<br>" + "Data Not Save");
				return;
			}
			//
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				//
				int M_Product_ID = 0;
				BigDecimal planQty = Env.ZERO;
				int T_FeedMillPlan_ID = 0;
				int M_Warehouse_ID = 0;
				MProduct product1 = null;
				String name = "";

				//
				MForecast forecast = null;
				//m_M_Forecast_ID = 0;
				//
				MForecastLine forecastLine = null;
				StringBuffer whereClause = new StringBuffer();
				//
				for (int i = 0; i < saveDataList.size(); i++) {
					//
					forecast = null;
					//m_M_Forecast_ID = 0;
					M_Product_ID = 0;
					//
					Vector line = (Vector) saveDataList.get(i);
					T_FeedMillPlan_ID = (Integer) line.get(0);
					M_Warehouse_ID = (Integer) line.get(1);
					//m_M_Forecast_ID = (Integer) line.get(2);
					X_T_FeedMillPlan planRec = new X_T_FeedMillPlan(Env.getCtx(), T_FeedMillPlan_ID, get_TrxName());
					product1 = new MProduct(Env.getCtx(), planRec.getM_Product_ID(), get_TrxName());
					
					if(product1.getValue().equals("3010")) {
						//System.out.println("duck feed");
					}
					
					String sql = "select m_product_id from m_product p "
							+ " where ref_m_product_id = "+planRec.getM_Product_ID()
							+" and product_org_id = "+planRec.getAD_Org_ID()
							+" and p.value like '%L' "
							+ " and (p.name not like 'TF %' and p.value not like '%-%')  " //trial field 
							+ "";
					int rec_ID = DB.getSQLValue(null, sql);
					if(rec_ID > 0) {
						M_Product_ID = rec_ID;
					}else {
						M_Product_ID = planRec.getM_Product_ID();
					}
					//
					if (m_M_Forecast_ID <= 0) {
						forecast = new MForecast(Env.getCtx(), m_M_Forecast_ID, get_TrxName());
						forecast.setName("Forecast: " + pr.getC_Year().getFiscalYear());
						forecast.setC_Calendar_ID(1000000);
						forecast.setC_Year_ID(pr.getC_Year_ID());
						forecast.set_ValueOfColumn("Forecast_Type", "M");
						forecast.setAD_Org_ID(0);
						// forecast valid from
						if (!forecast.save()) {
							isSave = false;
							info = info + "<font color=red>Error : Forecast not saved for Period " + pr.getName()
									+ ".</font>";
						} else {
							m_M_Forecast_ID = forecast.get_ID();
						}
					}
					//
					whereClause = new StringBuffer();
					whereClause.append(X_M_ForecastLine.COLUMNNAME_M_Forecast_ID).append("=? AND ")
							.append(X_M_ForecastLine.COLUMNNAME_C_Period_ID).append("=? AND ")
							.append(X_M_ForecastLine.COLUMNNAME_AD_Org_ID).append("=? AND ")
							.append(X_M_ForecastLine.COLUMNNAME_M_Product_ID).append("=? AND ")
							.append(X_M_ForecastLine.COLUMNNAME_M_Warehouse_ID).append("=? AND ")
							.append(X_M_ForecastLine.COLUMNNAME_DatePromised).append("=? AND ")
							.append(X_M_ForecastLine.COLUMNNAME_SalesRep_ID).append("= ? "); // AdminKFG
					//
					if (planRec.getForecastQty() != null) {
						forecastLine = new Query(Env.getCtx(), MForecastLine.Table_Name, whereClause.toString(),
								get_TrxName())
										.setClient_ID()
										.setParameters(new Object[] { m_M_Forecast_ID, pr.getC_Period_ID(),
												planRec.getAD_Org_ID(), M_Product_ID, M_Warehouse_ID,
												pr.getEndDate(), 1000000 // AdminKFG
										}).first();

						//
						if (forecastLine == null) {
							forecastLine = new MForecastLine(Env.getCtx(), 0, get_TrxName());
						}else {
							//save in log 
						}
						
						//													
						forecastLine.setM_Forecast_ID(m_M_Forecast_ID);
						forecastLine.setAD_Org_ID(planRec.getAD_Org_ID());
						forecastLine.setM_Product_ID(M_Product_ID);
						forecastLine.setM_Warehouse_ID(M_Warehouse_ID);
						forecastLine.setC_Period_ID(m_period_ID);
						forecastLine.setDatePromised(pr.getEndDate());
						forecastLine.setSalesRep_ID(1000000);
						forecastLine.setQty(planRec.getForecastQty().multiply(new BigDecimal(1000)));
 						//
						if (!forecastLine.save()) {
							isSave = false;
							info = info + "<font color=red>Error : Forecast Line not saved for product " + pr.getName()
									+ ".</font>";
						}else {
							
						}
					}
				}

				//
				if (isSave != false) {
					trx.commit();
					FDialog.error(m_WindowNo, this, "Message", "Saved Successfully");
					dispose();
				} else {
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
				}

			} else { // Transaction is not active
				isSave = false;
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}

		} // ====End of try block on 2016-03-24
		catch (Exception e) {
			try {
				trx.rollback();
				info = info + "Transaction Rolled Back.Could not save." + e;
				FDialog.error(m_WindowNo, this, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
				FDialog.error(m_WindowNo, this, "Message", info + e1.getMessage());
			}
		} finally {
			if (trx != null)
				trx.close();
		}
		System.out.println("WSundrySales run process 1 end\n\n\n\n\n\n======================================");
		isSave = true;
	}

	private void getForecastLine() {
		saveDataList.clear();
		MPeriod pr = new MPeriod(Env.getCtx(), m_period_ID, null);

		String sql = "Select tfr.T_FeedMillPlan_ID"
				+ " , (select mw.m_warehouse_ID  from m_warehouse mw where mw.ad_org_ID = tfr.ad_org_ID "
				+ " and mw.isactive ='Y' fetch first row only )"
				+ " , (select mf.M_Forecast_ID from M_Forecast mf"
				+ "  where mf.C_Year_ID = "+pr.getC_Year_ID()
				//+" and mf.AD_Org_ID = tfr.ad_org_ID "
				+ " fetch first row only "
						+ " ) M_Forecast_ID " 
				+ " from T_FeedMillPlan tfr "
				+ " join m_product mp on (mp.m_product_ID = tfr.m_product_ID ) "
				+ "join m_product_category mpc on(mp.m_product_category_ID = mpc.m_product_category_ID) "
				+ " where tfr.isActive='Y' and coalesce(tfr.ForecastQty,0) > 0 " + " and tfr.C_Period_ID = "
				+ m_period_ID + " ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1)); // 0 T_FeedMillPlan_ID
				line.add(rs.getInt(2)); // 1 m_warehouse_ID
				line.add(rs.getInt(3)); // 2 M_Forecast_ID
				saveDataList.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
	}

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
