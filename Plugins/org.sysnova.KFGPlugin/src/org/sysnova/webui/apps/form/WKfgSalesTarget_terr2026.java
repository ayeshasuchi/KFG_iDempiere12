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
 * @version v 1.0      25-02-2017
 * @Newly create Shanzida Nahid 	05-01-2026							*
								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
import org.sysnova.model.X_T_SalesTarget;
import org.sysnova.model.X_T_SupervisorAssignment;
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
import org.sysnova.model.X_T_TargetQty;
import org.sysnova.webui.factory.KfgSalesTarget_terr;


public class WKfgSalesTarget_terr2026 extends KfgSalesTarget_terr
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WKfgSalesTarget_terr2026.class);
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
	private ArrayList m_deleteList = new ArrayList();
	ArrayList dynamic_headers = new ArrayList();
	List<WNumberEditor> dynamic_headersQty = new ArrayList<>();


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
	
	//=========Added by Shanzida on 03-01-2026=============
	Label businesstypeLabel=new Label("Business Type");
	private Listbox businesstypeField = new Listbox();
	int T_BusinessType_ID =0;
	private boolean isLoading = false;
	//======== 2026-01-03 ========

	Button addBtn = null;

	int C_Region_ID = 0;
	int C_Period_ID = 0;
	int oldSalesOffice_id = 0;
	int copyperiodID = 0;

	public WKfgSalesTarget_terr2026() {
		// TODO Auto-generated method stub
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			confirmPanel.addActionListener(Events.ON_CLICK, this); //2026-02-19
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
		
		
		//=========2026-01-03 added by Shanzida===========	
		KeyNamePair[] businesstypeKeyNamePair = getBusinessType();
		businesstypeField.setRows(1);
		businesstypeField.setMold("select");
		businesstypeField.setWidth("150px");

		for (int i = 0; i < businesstypeKeyNamePair.length; i++)
		{
			businesstypeField.appendItem(businesstypeKeyNamePair[i].getName(), businesstypeKeyNamePair[i]);
		}	
		row1.appendCellChild(businesstypeLabel.rightAlign(), 1);
		businesstypeLabel.setStyle("font-weight: bold;color:#666699");
		row1.appendCellChild(businesstypeField, 2);
		businesstypeField.addEventListener(Events.ON_SELECT, this);
		//==================
		

		KeyNamePair[] regionKeyNamePair = getRegion(""+T_BusinessType_ID);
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
  
    private void recalcTotalSalesTargetQty() {

        for (Object obj : saveList) {
            Vector line = (Vector) obj;
            List<WNumberEditor> editors = (List<WNumberEditor>) line.get(1);
            Label totalQty = (Label) line.get(2);

            BigDecimal rowTotal = BigDecimal.ZERO;

            for (WNumberEditor editor : editors) {
                BigDecimal val = (BigDecimal) editor.getValue();
                if (val != null) {
                    rowTotal = rowTotal.add(val);
                }
            }
            totalQty.setValue(rowTotal.toString());
        }
    }

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();

		if (name != null && name.endsWith("Target")) {
		       recalcTotalSalesTargetQty();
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

		}
		//2026-01-03 added by Shanzida
		else if (source == businesstypeField) {
			T_BusinessType_ID = 0;
			ListItem listbusinesstype = businesstypeField.getSelectedItem();
			Object businesstypeFieldValue = null;
			KeyNamePair businesstypeFieldKeyNamePair = null;

			if (listbusinesstype != null) {
				businesstypeFieldKeyNamePair = (KeyNamePair) listbusinesstype.getValue();
				businesstypeFieldValue = businesstypeFieldKeyNamePair.getKey();
				T_BusinessType_ID = Integer.valueOf(businesstypeFieldValue + "").intValue();
				
				if(T_BusinessType_ID >0)
				{
					KeyNamePair[] keyNamePairRe = getRegion(""+T_BusinessType_ID);
					regionField.removeAllItems();
					C_Region_ID=0;
					if (keyNamePairRe != null && keyNamePairRe.length > 1) {
						for (int i = 0; i < keyNamePairRe.length; i++)
						{
							regionField.appendItem(keyNamePairRe[i].getName(), keyNamePairRe[i]);
							//addBPList();
						}
					}
			    }
				
				addBPList();

			}
		}
		//2026-01-03 end
		
		else if (source instanceof Checkbox || source instanceof Radio) {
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
				+ " and exists(select 1 from t_bp_incentive inc where inc.c_period_id = " + periodID + " and inc.T_BusinessType_ID="+T_BusinessType_ID+" ) ";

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

	private KeyNamePair[] getRegion(String BusinessType_ID) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = "" + "SELECT C_SalesRegion_ID,name  FROM  C_SalesRegion  "
				+ " WHERE isSummary='Y' and  isActive='Y'and AD_Client_ID=" + AD_Client_ID + " and T_BusinessType_id = "+BusinessType_ID+" order by name";

		return DB.getKeyNamePairs(sql, true);
	}

	private ArrayList getAssignedASO_List(int periodID, int BusinessTypeID) {

		ArrayList assignedASO_List = new ArrayList();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		//2026-01-07 added by Shanzida
		String sql = " Select  territory_ID,COALESCE((select stp.T_TargetQty_ID "
				+ "	from T_TargetQty stp  where tr.C_SalesRegion_ID=stp.C_SalesRegion_ID "
				+ "	and stp.c_period_id="+ periodID + " fetch first row only), 0) AS T_TargetQty_ID, "
				+ "	sof.AD_Org_ID,sof.name as salesOff,tr.name as territory "
				+ " from 	T_SalesOfficeAssign so   "
				+ "	join C_SalesRegion tr on (so.territory_ID=tr.C_SalesRegion_ID)  "
				+ "	join AD_Org sof on (sof.AD_Org_ID=so.salesOffice_ID)   "
				+ " WHERE 	so.isActive='Y'and so.AD_Client_ID="+ AD_Client_ID
				+ "	and (so.startdate::date=(Select max(rg.startdate::date) from T_SalesOfficeAssign rg where rg.C_SalesRegion_ID=so.C_SalesRegion_ID "
				+ " and rg.territory_ID=tr.C_SalesRegion_ID " //2026-04-20 added by shanzida
				+ "	and (rg.startdate <= (select startdate::date from c_period where c_period_id="+ periodID + " fetch first row only) "
				+ "	or (rg.startdate >= (select enddate::date from c_period where c_period_id="+ periodID + " fetch first row only))))) "
				+ " and tr.T_BusinessType_id = "+BusinessTypeID+" and so.C_SalesRegion_ID= " + C_Region_ID
				+ " order by salesOff,territory ";
		
		//end 2026-01-07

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
		if (m_deleteList.size() != 0) {
			m_deleteList.clear();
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
		if (dynamic_headers.size() != 0) {
			dynamic_headers.clear();
		}
		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		productColRow1 = productRows1.newRow();
		productColRow1.setStyle(
				"background-color: #e6e8fa  ;color:white; font-weight:bold;height:20px;border-bottom:none");

		Label t = new Label("Sl No");
		t.setStyle("font-weight:bold;color:#666699");
		productColRow1.appendCellChild(t);

		t = new Label("SalesOffice ");
		t.setStyle("font-weight:bold;color:#666699");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Territory");
		t.setStyle("font-weight:bold;color:#666699");
		productColRow1.appendCellChild(t, 2);
		
		//newly added by Shanzida 2026-01-03
		if (C_Region_ID > 0 && C_Period_ID > 0 && T_BusinessType_ID > 0) {
			dynamic_headers = getSalesTargetHeadersListLabel();
			
			for (int i = 0; i < dynamic_headers.size(); i++) {
				Vector headerline = (Vector) dynamic_headers.get(i);
			    String name = (String) headerline.get(2);
	
			    Label lbl = new Label(name + " Target");
			    lbl.setStyle("font-weight:bold;color:#666699");
			    productColRow1.appendCellChild(lbl, 2);
			}
		}
		t = new Label("Total SalesTarget");
		t.setStyle("font-weight:bold;color:#666699");
		productColRow1.appendCellChild(t, 2);
		
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:32px;width:99.5%;");
		grpSelectProd.appendChild(HeaderPanel);

		oldSalesOffice_id = 0;
		copyperiodID = 0;

		if (C_Region_ID > 0 && C_Period_ID > 0 && T_BusinessType_ID > 0) {

			salestarget_List = getAssignedASO_List(C_Period_ID,T_BusinessType_ID);

			for (int i = 0; i < salestarget_List.size(); i++) {
				Vector line = (Vector) salestarget_List.get(i);
				int territory_ID = (Integer) line.get(0);
				int t_salestarget_ID = (Integer) line.get(1);
				int salesOffice_ID = (Integer) line.get(2);

				if(t_salestarget_ID > 0) {
					loadScreenData(i,salesOffice_ID,C_Region_ID);
				}
				else {
					addDisplay(i + 1, territory_ID, t_salestarget_ID, salesOffice_ID);

				}
			}
		}
		grpSelectProd.setVisible(true);
		EmpListPanel.setStyle("height:99%;overflow:auto;width:99%");
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
	}
	
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	BigDecimal totalSalesTargetQty = Env.ZERO;
	Label totalQty = new Label("0");

	private void addDisplay(int slno, int territory_ID, int T_TargetQty_ID, int salesOffice_ID) {
		productRow = productRows.newRow();

		productRow.setHeight("0px");
		if(slno%2==0)
			productRow.setStyle( "background-color: #e6e8fa ;color:#e6e8fa; border:1%");
		else if(slno%2==1)
			productRow.setStyle("background-color: #F8F8FF ;color:#fafafa; border:1%" );
		
		Label slnoLabel = new Label("" + slno);
		productRow.appendCellChild(slnoLabel);
		Vector<Object> line = new Vector<Object>();
		line.add(territory_ID);
		X_T_TargetQty st = null;
		MSalesRegion tr = null;
		MOrg so = null;
		//BigDecimal totalSalesTarget = Env.ZERO;

		if (T_TargetQty_ID > 0) {
			st = new X_T_TargetQty(Env.getCtx(), T_TargetQty_ID, null);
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
		//newly added by Shanzida 2026-01-03
		
		List<WNumberEditor> rowEditors = new ArrayList<>();

		if (T_BusinessType_ID > 0) {
		    for (int i = 0; i < dynamic_headers.size(); i++) {
		        Vector headerline = (Vector) dynamic_headers.get(i);
		        int productType_ID = (Integer) headerline.get(0);
		        String name = (String) headerline.get(2);
		        WNumberEditor targetQty = new WNumberEditor(name + " Target", false, false, true, DisplayType.Amount, "");
		        targetQty.setValue(BigDecimal.ZERO);
		        targetQty.addValueChangeListener(this);
		        productRow.appendCellChild(targetQty.getComponent(), 2);
		        //line.add(targetQty);
		        targetQty.getComponent().setAttribute("productType_ID", productType_ID);
		        // optional (for debugging)
		        targetQty.getComponent().setAttribute("productType_Name", name);
		        rowEditors.add(targetQty);
		        BigDecimal bTarget = (BigDecimal) targetQty.getValue(); 
		        if (bTarget != null) {
		        	totalSalesTargetQty = totalSalesTargetQty.add(bTarget); 
		        }
		    }
		}
		//2026-01-03
		Label totalQty = new Label("0");
		productRow.appendCellChild(totalQty, 2);
		// store row data
		line.add(rowEditors);        // index 1
		line.add(totalQty);          // index 2
		line.add(T_TargetQty_ID);  // index 3
		saveList.add(line);
		// ===== RESET editors (important) =====
	    for (WNumberEditor editor : rowEditors) {
	        editor.setValue(Env.ZERO);
	    }
	    // ===== Load ONLY if territory already saved =====
	    if (T_TargetQty_ID > 0) {
	        loadSavedTargetQty(territory_ID, rowEditors, C_Period_ID, totalQty);
	    }
		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
	}

	private void isCheck() {
		boolean isAtLeastOneSelected = false;
		if (C_Period_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period.");
			return;
		}
		if (T_BusinessType_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Business Type.");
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
			if ( getProcessedPeriod(C_Period_ID) > 0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Incentive calculation is done for this period. Data can not be changed."
								+ " Please select another period.");
				return;
			}
		}

		/*
		 * boolean ask=FDialog.ask(m_WindowNo, form," Do you want to save ?"); if(ask) {
		 * cmd_save(); }
		 */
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

		X_T_TargetQty Salestarget = null;
		StringBuffer sql = new StringBuffer("");
		Boolean IsSave = false;
		Boolean IsCommit = true;

		if (C_Period_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Period.");
			return;
		}
		if (T_BusinessType_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Business Type.");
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
			trx = Trx.get(Trx.createTrxName("kfgDynamicTarget_terr"), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
				if (saveList != null && saveList.size() > 0) {
				for (int i = 0; i < saveList.size() && IsCommit; i++) {

				    Vector productLine = (Vector) saveList.get(i);
				    int terr_id = (Integer) productLine.get(0);
				    List<WNumberEditor> editors = (List<WNumberEditor>) productLine.get(1);

				    for (WNumberEditor editor : editors) {
				        BigDecimal bTarget = (BigDecimal) editor.getValue();
				        if (bTarget == null) {
				            bTarget = Env.ZERO;
				        }
				        // get dynamic header ID
				        int productType_ID = (Integer) editor.getComponent().getAttribute("productType_ID");
				        int recordID = getTargetQtyID(get_TrxName(),terr_id, productType_ID, C_Period_ID);
				        if (recordID > 0) {
				        	Salestarget = new X_T_TargetQty(Env.getCtx(), recordID, get_TrxName());
				        } else {
				        	Salestarget = new X_T_TargetQty(Env.getCtx(), 0, get_TrxName());
				        	Salestarget.setC_Period_ID(C_Period_ID);
				        	Salestarget.setC_SalesRegion_ID(terr_id);
				        	Salestarget.setT_BusinessType_ID(T_BusinessType_ID); 
				        	Salestarget.setT_BusinessProductType_ID(productType_ID); 
				        }
				        Salestarget.setTargetQty(bTarget);
				        IsSave = Salestarget.save();
						if (IsSave == false) {
							IsCommit = false;
						}
				    }
				}

			  }
			}
			if (IsCommit == true) {
				trx.commit();
				info = "Save Successfully";
				FDialog.info(m_WindowNo, form, "Message", info);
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
			if (trx != null)
				trx.close();
			trx = null;
		}
	}

	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub
		// m_selectionList.clear();
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				System.out.println(selected);
				if (selected == false) {

				}
			}
		}
		for (int i = 0; i < m_deleteList.size(); i++) {
			if (source == m_deleteList.get(i)) {
				if (isSelectionSelected(source)) {
					// boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want to Delete");
					try {
						FDialog.ask(m_WindowNo, form, "Do You Want to Delete", new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									try {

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
			}
		}
	}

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
	//2026-01-03 added by shanzida
	private ArrayList getSalesTargetHeadersListLabel() {
		ArrayList headers_List = new ArrayList<>();
	    int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

	    String sql = "select T_BusinessProductType_ID,T_BusinessType_ID,Name BusinessProductType from T_BusinessProductType where "
	    		+ "isactive='Y' and ad_client_id= ? and T_BusinessType_ID= ?";
	    PreparedStatement pstmt = null;
	    ResultSet rs = null;

		try {
			pstmt = DB.prepareStatement(sql, null);
	        pstmt.setInt(1, AD_Client_ID);
	        pstmt.setInt(2, T_BusinessType_ID);
	        rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt("T_BusinessProductType_ID"));
				line.add(rs.getInt("T_BusinessType_ID"));
				line.add(rs.getString("BusinessProductType"));
				headers_List.add(line);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return headers_List;
	}
	
	private KeyNamePair[] getBusinessType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+" select Distinct T_BusinessType_id,Name from T_BusinessType where isactive='Y' "
				+" and ad_client_id = " +AD_Client_ID
				+" order by name" ;
		return DB.getKeyNamePairs(sql, true);		
	}
	
	private int getTargetQtyID(String trx, int territoryID, int productTypeID, int periodID) {

	    String sql =
	        "SELECT T_TargetQty_ID " +
	        "FROM T_TargetQty " +
	        "WHERE C_SalesRegion_ID=? " +
	        "AND T_BusinessProductType_ID=? " +
	        "AND C_Period_ID=?";

	    int id = DB.getSQLValue(trx,sql,territoryID,productTypeID,periodID);
	    return id > 0 ? id : 0;
	}
	
	private void loadSavedTargetQty(int territoryID, List<WNumberEditor> rowEditors, int periodID, Label totalQty) {

	    isLoading = true;

	    String sql =
	        "SELECT tt.T_BusinessProductType_ID, tt.TargetQty " +
	        "FROM T_TargetQty tt join T_SalesOfficeAssign pp on (tt.C_SalesRegion_ID= pp.territory_ID) " +
	        "WHERE tt.C_SalesRegion_ID=? " +
	        "AND tt.C_Period_ID=? and tt.T_BusinessType_id = ? and pp.C_SalesRegion_ID=?";

	    PreparedStatement pstmt = null;
	    ResultSet rs = null;

	    try {
	        pstmt = DB.prepareStatement(sql, get_TrxName());
	        pstmt.setInt(1, territoryID);
	        pstmt.setInt(2, periodID);
	        pstmt.setInt(3, T_BusinessType_ID);
	        pstmt.setInt(4, C_Region_ID);
	        rs = pstmt.executeQuery();
	        BigDecimal rowTotal = BigDecimal.ZERO;
	        while (rs.next()) {
	            int productType_ID = rs.getInt(1);
	            BigDecimal qty = rs.getBigDecimal(2);
	            
	            for (WNumberEditor editor : rowEditors) {
	                int editorPT = (Integer) editor.getComponent().getAttribute("productType_ID");
	                if (editorPT == productType_ID) {
	                    editor.setValue(qty != null ? qty : Env.ZERO);
	                    if (qty != null) {
	                        rowTotal = rowTotal.add(qty);
	                    }
	                    //break;
	                }
	               
	            }
	            totalQty.setValue(rowTotal.toString());
	        }
	    }
	    catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        DB.close(rs, pstmt);
	        isLoading = false;
	    }
	}
	private List<Integer> getAllTerritories(int periodID ,int Region_ID) {

	    List<Integer> territories = new ArrayList<>();

	    String sql =
	        "SELECT DISTINCT C_SalesRegion_ID " +
	        "FROM ( " +
	        "   SELECT tt.C_SalesRegion_ID "
	        + "	           FROM T_TargetQty tt "
	        + "	           join T_SalesOfficeAssign pp on (tt.C_SalesRegion_ID= pp.territory_ID) "
	        + "	           WHERE tt.C_Period_ID=? and tt.T_BusinessType_id = ? and pp.C_SalesRegion_ID=?"
	        + "	UNION all" +
	        "   SELECT yy.C_SalesRegion_ID"
	        + "	           FROM C_SalesRegion yy"
	        + "	           join T_SalesOfficeAssign pp on (yy.C_SalesRegion_ID= pp.territory_ID)"
	        + "	           WHERE yy.IsActive='Y' and issummary = 'N' and pp.C_SalesRegion_ID=?"
	        + "	           and yy.T_BusinessType_id = ?" +
	        ") t " +
	        "ORDER BY C_SalesRegion_ID";

	    PreparedStatement pstmt = null;
	    ResultSet rs = null;

	    try {
	        pstmt = DB.prepareStatement(sql, null);
	        pstmt.setInt(1, periodID);
	        pstmt.setInt(2, T_BusinessType_ID);
	        pstmt.setInt(3, Region_ID);
	        pstmt.setInt(4, Region_ID);
	        pstmt.setInt(5, T_BusinessType_ID);
	        rs = pstmt.executeQuery();

	        while (rs.next()) {
	            territories.add(rs.getInt(1));
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        DB.close(rs, pstmt);
	    }

	    return territories;
	}
	private int getAnyTargetQtyID(int territoryID, int periodID, int Region_ID) {

	    String sql =
	        "SELECT MAX(tt.T_TargetQty_ID) " +
	        "FROM T_TargetQty tt join T_SalesOfficeAssign pp on (tt.C_SalesRegion_ID= pp.territory_ID) " +
	        "WHERE tt.C_SalesRegion_ID=? " +
	        "AND tt.C_Period_ID=? and tt.T_BusinessType_id = ? and pp.C_SalesRegion_ID=?";

	    int id = DB.getSQLValue(null, sql, territoryID, periodID, T_BusinessType_ID, Region_ID);

	    return id > 0 ? id : 0;
	}
	private void loadScreenData(int slno, int salesOffice_ID,int Region_ID) {

	    saveList.clear();
	    productRows.getChildren().clear();
	    oldSalesOffice_id = 0;
		copyperiodID = 0;

	    List<Integer> territoryList = getAllTerritories(C_Period_ID, Region_ID);

	    //int slno = 1;
//	    for (int terrID : territoryList) {
//
//	        int existingTargetQtyID = getAnyTargetQtyID(terrID, C_Period_ID, Region_ID);
//
//	        addDisplay((slno+1),terrID,existingTargetQtyID,  // >0 = saved, 0 = new
//	        		salesOffice_ID);
//	    }
	    for (int i = 0; i < territoryList.size(); i++) {
	        int terrID = territoryList.get(i);

	        int existingTargetQtyID =
	                getAnyTargetQtyID(terrID, C_Period_ID, Region_ID);

	        addDisplay(i+1,terrID,
	            existingTargetQtyID,  // >0 = saved, 0 = new
	            salesOffice_ID
	        );
	    }
	}


}
