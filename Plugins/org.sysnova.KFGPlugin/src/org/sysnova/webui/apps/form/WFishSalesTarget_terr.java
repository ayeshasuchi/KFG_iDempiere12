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

/************************************************************************
 * 																		*
 * @work- This form is for giving Sales Target entry of Territory in    *
 *        specific period and region.                                   *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      25-02-2017								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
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
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MSalesRegion;
import org.compiere.model.X_T_FishSalesTarget;
import org.compiere.model.X_T_SupervisorAssignment;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.sysnova.webui.factory.KfgSalesTarget_terr;

public class WFishSalesTarget_terr extends KfgSalesTarget_terr
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WFishSalesTarget_terr.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	String versionNo = "v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[] BPList;
	Row LeaveColRow = null;

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();

	private ArrayList m_selectionList = new ArrayList();

	boolean isEntered = false;
	private String info = "";
	ArrayList saveList = new ArrayList();
	ArrayList salestarget_List = new ArrayList();

	Trx trx = null;

	Label periodLabel = new Label("Period");
	private Listbox periodField = new Listbox();

	Label regionLabel = new Label("Sales Region");
	private Listbox regionField = new Listbox();

	Label orgLabel = new Label("Organization");
	Listbox orgField = new Listbox();

	Button addBtn = null;

	int C_Region_ID = 0;
	int C_Period_ID = 0;
	int oldSalesOffice_id = 0;
	int copyperiodID = 0;

	public WFishSalesTarget_terr() {
		// TODO Auto-generated method stub
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);
			form.appendChild(grpSelectProd);
			grpSelectProd.setVisible(false);
			grpSelectProd.setStyle("height:74%;overflow:auto;width:98%");

			form.appendChild(confirmPanel);
			form.setBorder("normal");

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
	}

	private void createSelectionPanel() {
		Caption caption = new Caption("ASO");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		KeyNamePair[] PeriodKeyNamePair = getPeriod();
		periodField.setRows(1);
		periodField.setMold("select");
		periodField.setWidth("200px");

		for (int i = 0; i < PeriodKeyNamePair.length; i++) {
			periodField.appendItem(PeriodKeyNamePair[i].getName(), PeriodKeyNamePair[i]);
		}

		periodLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(periodLabel.rightAlign(), 1);
		row1.appendCellChild(periodField, 2);
		periodField.addEventListener(Events.ON_SELECT, this);

		KeyNamePair[] regionKeyNamePair = getRegion();
		regionField.setRows(1);
		regionField.setMold("select");
		regionField.setWidth("250px");

		for (int i = 0; i < regionKeyNamePair.length; i++) {
			regionField.appendItem(regionKeyNamePair[i].getName(), regionKeyNamePair[i]);
		}

		row1.appendCellChild(regionLabel.rightAlign(), 1);
		regionLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(regionField, 2);
		regionField.addEventListener(Events.ON_SELECT, this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		System.out.println(name+","+value);
		
		if (name.equals("BataFishTarget") || name.equals("RuiFishTarget") 
				|| name.equals("MrigelFishTarget") || name.equals("CatlaFishTarget") 
				|| name.equals("TilapiaFishTarget")
				) {
			
			BigDecimal totalSalesTarget = Env.ZERO;
			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				
				BigDecimal BataFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(1)).getValue());
				BigDecimal RuiFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(2)).getValue());
				BigDecimal MrigelFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(3)).getValue());
				BigDecimal CatlaFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(4)).getValue());
				BigDecimal TilapiaFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(5)).getValue());
				
				Label total = ((Label) productLine.get(6));
				
				totalSalesTarget = BataFishTarget.add(RuiFishTarget).add(MrigelFishTarget)
								.add(CatlaFishTarget).add(TilapiaFishTarget);
				total.setValue("" + totalSalesTarget);
			}
		}		
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == regionField) {
			C_Region_ID = 0;
			ListItem listRegion = regionField.getSelectedItem();
			Object regionFieldValue = null;
			KeyNamePair regionFieldKeyNamePair = null;

			if (listRegion != null) {
				regionFieldKeyNamePair = (KeyNamePair) listRegion.getValue();
				regionFieldValue = regionFieldKeyNamePair.getKey();
				C_Region_ID = Integer.valueOf(regionFieldValue + "").intValue();

				addBPList();

			}
		} else if (source == periodField) {
			C_Period_ID = 0;
			ListItem listPeriod = periodField.getSelectedItem();
			Object periodFieldValue = null;
			KeyNamePair periodFieldKeyNamePair = null;

			if (listPeriod != null) {
				periodFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				periodFieldValue = periodFieldKeyNamePair.getKey();
				C_Period_ID = Integer.valueOf(periodFieldValue + "").intValue();

				addBPList();
			}

		} else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// enableOK();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}

	private int getProcessedPeriod(int periodID) {

		int period_ID = 0;

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = "Select C_Period_ID from C_Period pr " + "where pr.C_Period_ID=" + periodID
				+ " and exists(select 1 from t_bp_incentive inc where inc.c_period_id = " + periodID + ") ";

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				period_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return period_ID;
	}

	private KeyNamePair[] getPeriod() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_Period_ID,name  FROM  C_Period  " + " WHERE AD_Client_ID=" + AD_Client_ID
				+ " order by c_year_id,periodno asc";

		return DB.getKeyNamePairs(sql, true);
	}

	private KeyNamePair[] getRegion() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_SalesRegion_ID,name  FROM  C_SalesRegion  "
				+ " WHERE isSummary='Y' and  isActive='Y'and AD_Client_ID=" + AD_Client_ID + " order by name";

		return DB.getKeyNamePairs(sql, true);
	}

	private ArrayList getAssignedASO_List(int periodID) {

		ArrayList assignedASO_List = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		String sql = "Select  territory_ID  "
				+ ",case when T_FishSalesTarget_ID is null then 0 else T_FishSalesTarget_ID end as T_FishSalesTarget_ID "
				+ ", sof.AD_Org_ID,sof.name as salesOff,tr.name as territory " 
				+ " from 	T_SalesOfficeAssign so  "
				+ " join C_SalesRegion sr on (so.C_SalesRegion_ID=sr.C_SalesRegion_ID) "
				+ " join C_SalesRegion tr on (so.territory_ID=tr.C_SalesRegion_ID)  "
				+ " join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID)  "
				+ " left join T_FishSalesTarget stp  on (tr.C_SalesRegion_ID=stp.C_SalesRegion_ID and stp.c_period_id="+ periodID + ") " 
				+ " WHERE 	so.isActive='Y'and so.AD_Client_ID=" + AD_Client_ID
				+ " and so.C_SalesRegion_ID= " + C_Region_ID + " order by salesOff,territory ";

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getInt(2));
				line.add(rs.getInt(3));
				assignedASO_List.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return assignedASO_List;
	}

	public void addBPList() {

		if (m_selectionList.size() != 0) {
			m_selectionList.clear();
		}
		 
		if (saveList.size() != 0) {
			saveList.clear();
		}
		if (EmpListPanel != null) {
			EmpListPanel.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}
		if (salestarget_List.size() != 0) {

			salestarget_List.clear();
		}

		LeaveColRow = productRows.newRow();

		Label t = new Label("Sl No");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t);

		t = new Label("SalesOffice ");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Territory");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Bata Fish Target");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Rui Fish Target");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Catla Fish Target");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Mrigel Fish Target");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Tilapia Fish Target");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);
		
		t = new Label("Total SalesTarget");
		t.setStyle("font-weight:bold;color:#666699");
		LeaveColRow.appendCellChild(t, 2);

		oldSalesOffice_id = 0;
		copyperiodID = 0;

		if (C_Region_ID > 0 && C_Period_ID > 0) {

			salestarget_List = getAssignedASO_List(C_Period_ID);

			for (int i = 0; i < salestarget_List.size(); i++) {
				Vector line = (Vector) salestarget_List.get(i);
				int territory_ID = (Integer) line.get(0);
				int T_FishSalesTarget_ID = (Integer) line.get(1);
				int salesOffice_ID = (Integer) line.get(2);

				addDisplay(i + 1, territory_ID, T_FishSalesTarget_ID, salesOffice_ID);
			}
		}
		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
	}

	private void addDisplay(int slno, int territory_ID, int T_FishSalesTarget_ID, int salesOffice_ID) {
		productRow = productRows.newRow();
		productRow.setHeight("0px");

		Label slnoLabel = new Label("" + slno);
		productRow.appendCellChild(slnoLabel);
		Vector<Object> line = new Vector<Object>();
		line.add(territory_ID); //0
		X_T_FishSalesTarget st = null;
		MSalesRegion tr = null;
		MOrg so = null;
		BigDecimal totalSalesTarget = Env.ZERO;

		if (T_FishSalesTarget_ID > 0) {
			st = new X_T_FishSalesTarget(Env.getCtx(), T_FishSalesTarget_ID, null);
		}

		so = new MOrg(Env.getCtx(), salesOffice_ID, null);
		tr = new MSalesRegion(Env.getCtx(), territory_ID, null);

		Label salesOffice = new Label();

		if (oldSalesOffice_id != so.getAD_Org_ID()) {
			salesOffice.setValue(so.getName());
			oldSalesOffice_id = so.getAD_Org_ID();
		} else
			salesOffice.setValue("");

		productRow.appendCellChild(salesOffice, 2);

		Label territory = new Label(tr.getName());
		productRow.appendCellChild(territory, 2);

		WNumberEditor BataFishTarget = new WNumberEditor("BataFishTarget", false, false, true, DisplayType.Amount, "");
		BataFishTarget.addValueChangeListener(this);
		productRow.appendCellChild(BataFishTarget.getComponent(), 2);
		line.add(BataFishTarget); //1

		WNumberEditor RuiFishTarget = new WNumberEditor("RuiFishTarget", false, false, true, DisplayType.Amount, "");
		RuiFishTarget.addValueChangeListener(this);
		productRow.appendCellChild(RuiFishTarget.getComponent(), 2);
		line.add(RuiFishTarget); //2

		WNumberEditor MrigelFishTarget = new WNumberEditor("MrigelFishTarget", false, false, true, DisplayType.Amount,"");
		MrigelFishTarget.addValueChangeListener(this);
		productRow.appendCellChild(MrigelFishTarget.getComponent(), 2);
		line.add(MrigelFishTarget); //3
				
		WNumberEditor CatlaFishTarget = new WNumberEditor("CatlaFishTarget", false, false, true, DisplayType.Amount,"");
		CatlaFishTarget.addValueChangeListener(this);
		productRow.appendCellChild(CatlaFishTarget.getComponent(), 2);
		line.add(CatlaFishTarget); //4

		WNumberEditor TilapiaFishTarget = new WNumberEditor("TilapiaFishTarget", false, false, true, DisplayType.Amount, "");
		TilapiaFishTarget.addValueChangeListener(this);
		productRow.appendCellChild(TilapiaFishTarget.getComponent(), 2);
		line.add(TilapiaFishTarget); //5
				
		MSalesRegion trr = new MSalesRegion(Env.getCtx(), C_Region_ID, null);

			BataFishTarget.setReadWrite(true);
			RuiFishTarget.setReadWrite(true);
			MrigelFishTarget.setReadWrite(true);
			CatlaFishTarget.setReadWrite(true);
			TilapiaFishTarget.setReadWrite(true);
		

		if (T_FishSalesTarget_ID > 0) {
			BataFishTarget.setValue(st.getBataFishTarget());
			RuiFishTarget.setValue(st.getRuiFishTarget());
			MrigelFishTarget.setValue(st.getMrigelFishTarget());
			CatlaFishTarget.setValue(st.getCatlaFishTarget());
			TilapiaFishTarget.setValue(st.getTilapiaFishTarget());

			totalSalesTarget = st.getBataFishTarget().add(st.getRuiFishTarget())
					.add(st.getMrigelFishTarget()).add(st.getCatlaFishTarget()).add(st.getTilapiaFishTarget())
					;
		} else {
			BataFishTarget.setValue(new BigDecimal(0));
			RuiFishTarget.setValue(new BigDecimal(0));
			MrigelFishTarget.setValue(new BigDecimal(0));
			CatlaFishTarget.setValue(new BigDecimal(0));
			TilapiaFishTarget.setValue(new BigDecimal(0));
			totalSalesTarget = Env.ZERO;
		}

		Label total = new Label("" + totalSalesTarget);
		productRow.appendCellChild(total, 2);
		line.add(total); //6
		line.add(T_FishSalesTarget_ID); //7
		
		saveList.add(line);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
	}

	private void isCheck() {
		boolean isAtLeastOneSelected = false;

		if (C_Period_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period.");
			return;
		}
		
		if (C_Region_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Region.");
			return;
		}
		if (saveList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		for (int i = 0; i < saveList.size(); i++) {
			Vector productLine = (Vector) saveList.get(i);
			int terr_id = (Integer) productLine.get(0);

			MSalesRegion trr = new MSalesRegion(Env.getCtx(), terr_id, null);

		}

		
		try {
			FDialog.ask(m_WindowNo, form, " Do you want to save ?", new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						try {
							cmd_save();
						} catch (Exception e) {
							// TODO: handle exception
						}
					}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
	}

	private void cmd_save() {
		// TODO Auto-generated method stub

		X_T_FishSalesTarget Salestarget = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;

		if (C_Period_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period.");
			return;
		}
		if (C_Region_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Region.");
			return;
		}
		if (saveList.size() <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
			return;
		}

		try {
			
			/*
			trx = Trx.get(Trx.createTrxName("kfgSalesTarget_terr"), true);
			System.out.println("WkfgSalesTarget_terr.java=====trx.getTrxName()::" + trx.getTrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
			trx.start();
			*/
			
			trx = null;
			trx = Trx.get(Trx.createTrxName("kfgSalesTarget_terr"), true);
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
				if (saveList != null && saveList.size() > 0) {
					for (int i = 0; i < saveList.size(); i++) {
						Vector productLine = (Vector) saveList.get(i);
						int terr_id = (Integer) productLine.get(0);
						
						BigDecimal BataFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(1)).getValue());
						BigDecimal RuiFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(2)).getValue());
						BigDecimal MrigelFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(3)).getValue());
						BigDecimal CatlaFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(4)).getValue());
						BigDecimal TilapiaFishTarget = (BigDecimal) (((WNumberEditor) productLine.get(5)).getValue());

						int T_FishSalesTarget_ID = (Integer) productLine.get(7);

						if (T_FishSalesTarget_ID > 0) {
							Salestarget = new X_T_FishSalesTarget(Env.getCtx(), T_FishSalesTarget_ID, get_TrxName());
						} else {
							Salestarget = new X_T_FishSalesTarget(Env.getCtx(), 0, get_TrxName());
							Salestarget.setC_Period_ID(C_Period_ID);
							Salestarget.setC_SalesRegion_ID(terr_id);
						}

						Salestarget.setBataFishTarget(BataFishTarget);
						Salestarget.setRuiFishTarget(RuiFishTarget);
						Salestarget.setMrigelFishTarget(MrigelFishTarget);
						Salestarget.setCatlaFishTarget(CatlaFishTarget);
						Salestarget.setTilapiaFishTarget(TilapiaFishTarget);

						IsSave = Salestarget.save();
						if (IsSave == false) {
							IsCommit = false;
						}
					}
				}
				
				//=commit
				
				if (IsCommit == true) {
					trx.commit();
					info = "Save Successfully";
					FDialog.error(m_WindowNo, form, "Message", info);
					SessionManager.getAppDesktop().closeActiveWindow();
				} else {
					System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = "Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}
			}
			else {
				System.out.println("Error :Transaction " + trx.getTrxName() + " is unable to Active.Please try again.");
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
				FDialog.error(m_WindowNo, "Error", "" + info);
				IsCommit = false;
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = "Transaction Rolled Back.Exception Found." + e.getMessage();
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
				if (selected == false) {
				}
			}
		}
	}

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
	} // isSelected

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	/** Optional Transaction */
	private String m_trxName = null;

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
}
