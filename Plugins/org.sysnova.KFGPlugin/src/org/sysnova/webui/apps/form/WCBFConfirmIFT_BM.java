package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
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
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.CBFCalculateFeedQty;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPriceList;
import org.compiere.model.MProduct;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.X_M_Batch;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.EditBillInvoiceFinancing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WCBFConfirmIFT_BM extends EditBillInvoiceFinancing
		implements IFormController, EventListener, ValueChangeListener {

	private static final long serialVersionUID = 1L;

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCBFConfirmIFT_BM.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);

	private Label salesRepLabel = new Label("Sales Rep");
	private WSearchEditor salesRepField = null;

	private Label rsmRepLabel = new Label("RSM");
	private WSearchEditor rsmRepField = null;

	private Label trxDateFromLabel = new Label("From Date");
	private WDateEditor trxDateFromField = new WDateEditor();

	private Label trxDateToLabel = new Label("To Date");
	private WDateEditor trxDateToField = new WDateEditor();

	private Groupbox grpSelectionPanel = new Groupbox();

	private Groupbox grptotalPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	private Label orgLabel = new Label("Org");
	private Listbox orgField = new Listbox();
	// private WEditor orgField;
	int org_ID = 0;

	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	int C_Activity_ID = 0;

	private ArrayList orderList = new ArrayList();

	int AD_Org_ID = 0;
	int AD_User_ID = 0;

	String usr_duplicacy = "";

	ArrayList btnList = new ArrayList();
	HashMap ll = new HashMap();

	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	// ===========For Test
/*
	private final String URL = "jdbc:postgresql://172.16.253.22:5433/ws_15nov2023";
	private final String db_user = "adempiere";
	private final String db_password = "adempiere";
*/
	// ===========For Live
	 
	 private final String URL = "jdbc:postgresql://172.16.253.10:5432/adempiere";
	 private final String db_user = "adempiere";
     private final String db_password = "adempierews";
	 
	String access_org_IDs = "";
	private Button ReloadBtn = new Button("Reload");

	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * 
	 * @return
	 */
	public ADForm getForm() {
		return form;
	}

	public WCBFConfirmIFT_BM() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			access_org_IDs = "";
			access_org_IDs = getOrgAccess();
			createMainPanel();
			createSelectionPanel();
			viewRequestData();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}

	}

	private void viewRequestData() {
		orderList = getSalesOrder_android();
		addOrder();
		for (int i = 0; i < orderList.size(); i++) {
			Vector orderLine = (Vector) orderList.get(i);
			addOrderLine(orderLine);
		}
	}

	@Override
	public void valueChange(ValueChangeEvent e) {
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (source == trxDateFromField || source == trxDateToField) {
			viewRequestData();
		}
	}

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		AD_User_ID = Env.getAD_User_ID(Env.getCtx());
	}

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

		AD_Org_ID = Env.getAD_Org_ID(Env.getCtx());

		row1.appendChild(orgLabel);
		row1.appendCellChild(orgField, 3);
		orgField.setWidth("98%");
		orgField.addActionListener(this);

		KeyNamePair[] orgFieldKeyNamePair = getOrg();
		orgField.setRows(1);
		orgField.setMold("select");
		orgField.setName("selectionOrg");

		for (int i = 0; i < orgFieldKeyNamePair.length; i++) {
			orgField.appendItem(orgFieldKeyNamePair[i].getName(), orgFieldKeyNamePair[i]);
		}

		row1.appendCellChild(trxDateFromLabel, 1);
		row1.appendCellChild(trxDateFromField.getComponent(), 2);
		trxDateFromField.addValueChangeListener(this);

		row1.appendCellChild(trxDateToLabel, 1);
		row1.appendCellChild(trxDateToField.getComponent(), 2);
		trxDateToField.addValueChangeListener(this);

		row1.appendCellChild(ReloadBtn, 1);
		ReloadBtn.addActionListener(this);
		ReloadBtn.setStyle("font-weight:bold; color:green");

	}

	private KeyNamePair[] getOrg() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select AD_Org_ID,name from AD_Org " + " where isActive='Y' and ad_client_id=" + AD_Client_ID
				+ " " + " and AD_Org_ID in (" + access_org_IDs + ")" + " order by name ";

		return DB.getKeyNamePairs(sql, true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		form.appendChild(grpSelectionPanel);
		form.setTooltiptext("www.sysnova.com");
		m_selectionList.clear();
		saveList.clear();

		Caption c1 = new Caption("Select");
		grpSelectionPanel.appendChild(c1);
		form.appendChild(grpSelectionPanel);

		Caption title2 = new Caption("Intermidate Order Details");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:70%; width:99%;position:absolute;");// overflow:auto");
		form.appendChild(grptotalPanel);

		confirmPanel.setStyle("height:30px; width:12.5%;top:92%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
	}

	private ArrayList getSalesOrder_android() {

		ArrayList tsalesOrderlist = new ArrayList();
		String dd1 = null;
		String dd2 = null;
		String sql = " ";

		int loginOrg_ID = Env.getAD_Org_ID(Env.getCtx());

		String extra_cond = "";

		if (org_ID > 0) {
			extra_cond = extra_cond + " and tci.ad_org_ID = " + org_ID + "  ";
		}
		if (trxDateFromField.getValue() != null) {
			extra_cond = extra_cond + " and cast(tci.movementdate as date)  >= cast('" + trxDateFromField.getValue()
					+ "' as date) ";
		}
		if (trxDateToField.getValue() != null) {
			extra_cond = extra_cond + " and cast(ts.movementdate as date)  <= cast('" + trxDateToField.getValue()
					+ "' as date) ";
		}

		sql = " select " + "	tci.t_cbf_ift_id , tci.from_m_batch_id ,tci.to_m_batch_id , tci.movementdate  "
				+ "	,coalesce(tci.starter_qty,0) , coalesce(tci.grower_qty,0) ,coalesce(tci.finisher_qty,0)"
				+ " , coalesce(tci.paidamt,0) , tci.transferby_code,tci.ad_org_ID, BA_processed_date  "				
				+ "FROM " + "    t_cbf_ift tci " + "where  " + "	tci.processed ='N' and BA_approved ='Y' "
				+ " and tci.bm_approved ='N' and tci.Bm_processed_date is null " + extra_cond
				+ "  order by tci.t_cbf_ift_id ";

		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1 = null;
		ResultSet rs = null;

		try {

			try {
				myRemote = java.sql.DriverManager.getConnection(URL, db_user, db_password);
			}catch (Exception e) {
				myRemote = java.sql.DriverManager.getConnection(URL, db_user, db_password);
			}

			if (myRemote != null) {
				pstmt1 = myRemote.prepareStatement(sql.toString());
				rs = pstmt1.executeQuery();

				while (rs.next()) {
					Vector line = new Vector();

					line.add(rs.getInt(1)); // t_cbf_ift_id
					line.add(rs.getInt(2)); // from_m_batch_id
					line.add(rs.getInt(3)); // to_m_batch_id
					line.add(rs.getTimestamp(4)); // movementdate
					WNumberEditor starter_qtyfield = new WNumberEditor();
					starter_qtyfield.setValue("" + rs.getBigDecimal(5));
					line.add(starter_qtyfield); // starter_qty
					WNumberEditor grower_qtyfield = new WNumberEditor();
					grower_qtyfield.setValue("" + rs.getBigDecimal(6));
					line.add(grower_qtyfield); // grower_qty
					WNumberEditor finisher_qtyfield = new WNumberEditor();
					finisher_qtyfield.setValue("" + rs.getBigDecimal(7));
					line.add(finisher_qtyfield); // finisher_qty
					line.add(rs.getBigDecimal(8)); // paidamt
					line.add(rs.getString(9)); // transferby_code paidBy
					line.add(rs.getInt(10)); // ad_org_ID
					line.add(rs.getTimestamp(11)); // BA_processed_date
					tsalesOrderlist.add(line);
				}
			}
		} catch (SQLException e) {
			System.out.println("exp::" + e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			try {
				if (rs != null)
					rs.close();
				if (pstmt1 != null)
					pstmt1.close();
				if (myRemote != null)
					myRemote.close();
			} catch (SQLException e) {
				System.out.println("exp::" + e.getMessage());
			}
		}
		return tsalesOrderlist;
	}

	private String getOrgAccess() {
		String org_IDs = "";

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		StringBuffer sql = new StringBuffer("");
		sql.append("Select AD_org_ID,name\n" + "\n" + "from AD_Org\n" + "where AD_Client_ID = " + AD_Client_ID + "\n"
				+ " and AD_Org_ID in ((Select AD_org_ID From adempiere.AD_Role_OrgAccess\n"
				+ "where isActive='Y' and AD_Role_ID in (Select AD_Role_ID From adempiere.AD_User_Roles "
				+ " where AD_User_ID=" + AD_User_ID + "\n" + "and isActive='Y'))\n" + "union\n"
				+ "(Select AD_org_ID from adempiere.AD_User_OrgAccess where AD_User_ID=" + AD_User_ID
				+ " and isActive='Y'))");
		;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (org_IDs.equals("")) {
					org_IDs = "" + rs.getInt(1);
				} else {
					org_IDs = org_IDs + "," + rs.getInt(1);
				}
			}

			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return org_IDs;
	}

	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow = null;
	Row productColRow = null;
	Panel summaryListPanel = new Panel();

	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;
	
	public void addOrder() {
		if (productColRow != null) {
			productColRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productColRow1 != null) {
			productColRow1.getChildren().clear();
		}
		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();

		btnList.clear();
		m_selectionList.clear();
		saveList.clear();

		Caption title2 = new Caption("IFT Request");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		
		// ========for extra panel
		HeaderPanel.getChildren().clear();
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:32px;width:99.5%;");
		grptotalPanel.appendChild(HeaderPanel);
		// end
				
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:90%; width:99%;overflow:auto");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		//productColRow = productRows.newRow();
		productColRow1 = productRows1.newRow();
		productColRow1.setStyle("background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");

		Label t = new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 1);

		t = new Label("Organization");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("From Batch");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Farmer");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("To Batch");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Farmer");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 3);

		t = new Label("Request Date");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Starter");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Grower");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Finisher");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Paid Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Paid By");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Approve");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Reason");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

		t = new Label("Show Detail");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t, 2);

	}

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (source == orgField) {
			org_ID = 0;
			ListItem listItemOrg = orgField.getSelectedItem();
			Object orgFieldvalue = null;
			KeyNamePair orgFieldKeyNamePair = null;
			if (listItemOrg != null) {
				orgFieldKeyNamePair = (KeyNamePair) listItemOrg.getValue();
				orgFieldvalue = orgFieldKeyNamePair.getKey();
				org_ID = Integer.valueOf(orgFieldvalue + "").intValue();
			}

			viewRequestData();
		} else if (source instanceof Checkbox) {
			cmd_selectionOrder(source);
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			order_isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else if (source instanceof Button) {
			if (source == ReloadBtn) {
				viewRequestData();
			} else {

				for (int i = 0; i < saveList.size(); i++) {
					Vector line = (Vector) saveList.get(i);
					int tmp_request_ID = (Integer) line.get(0);
					int from_m_batch_id = (Integer) line.get(1);
					int to_m_batch_id = (Integer) line.get(2);

					Button detailBtn = (Button) btnList.get(i);

					if (source == detailBtn) {
						if (!isSelectionSelected(m_selectionList.get(i))) {
							FDialog.error(m_WindowNo, form, "FillMandatory", " Record Not Selected ");
							return;
						}
						if (from_m_batch_id > 0 && to_m_batch_id > 0) {
							
							X_M_Batch batchFrom = new X_M_Batch(Env.getCtx(), from_m_batch_id, null);
							X_M_Batch batchTo = new X_M_Batch(Env.getCtx(), to_m_batch_id, null);
							
							if(batchFrom.isClosed()) {
								FDialog.error(m_WindowNo, form, "FillMandatory", "From batch closed. ["+batchFrom.getValue()+"]");
								return;
							}
							if(batchTo.isClosed()) {
								FDialog.error(m_WindowNo, form, "FillMandatory", "To batch closed. ["+batchTo.getValue()+"]");
								return;
							}

							WCBFViewIFT ss = new WCBFViewIFT(m_WindowNo, from_m_batch_id, to_m_batch_id);
							ss.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener<Event>() {

								@Override
								public void onEvent(Event event) throws Exception {

								}
							});
						}
					}
				}
			}
		}
	}

	private void order_isCheck() {
		String givenMovementList_msg = "<b><font size=1>Confirm Approval</font></b>";

		givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'> " + "<tr>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>From Batch</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>To Batch</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Request Date</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Starter</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Grower</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=1>Finisher</font></td>" + "</tr>";

		CBFCalculateFeedQty feedmethod = new CBFCalculateFeedQty();
		BigDecimal receivedQty = null;
		BigDecimal elligible_Qty = null;
		BigDecimal maxAllowedQty = null;
		BigDecimal requestedQty = null;
		Timestamp now = new Timestamp(System.currentTimeMillis());
		
		if (m_selectionList != null) {
			if (m_selectionList.size() != 0) {
				boolean isSelect = false;
				boolean isfeedQtyfound = false;
				for (int i = 0; i < m_selectionList.size(); i++) {
					if (isSelectionSelected((Checkbox) m_selectionList.get(i))) {
						isSelect = true;
						isfeedQtyfound = false;
						
						Vector line = (Vector) saveList.get(i);
						int tmp_request_ID = (Integer) line.get(0);
						int from_m_batch_id = (Integer) line.get(1);
						int to_m_batch_id = (Integer) line.get(2);
						Timestamp movementdate = (Timestamp) line.get(3);
						WNumberEditor starter_qtyfield = (WNumberEditor) line.get(4);
						WNumberEditor grower_qtyfield = (WNumberEditor) line.get(5);
						WNumberEditor finisher_qtyfield = (WNumberEditor) line.get(6);
						BigDecimal starter_qty = (BigDecimal) starter_qtyfield.getValue();
						BigDecimal grower_qty = (BigDecimal) grower_qtyfield.getValue();
						BigDecimal finisher_qty = (BigDecimal) finisher_qtyfield.getValue();
						BigDecimal paidamt = (BigDecimal) line.get(7);
						int org_ID = (Integer) line.get(9);

						if(from_m_batch_id <= 0 || to_m_batch_id <= 0 ) {
							FDialog.error(m_WindowNo, form, "Error", "From Batch/ To Batch not found.");
							return;
						}
						
						X_M_Batch frombatch = new X_M_Batch(Env.getCtx(), from_m_batch_id, null);
						X_M_Batch tobatch = new X_M_Batch(Env.getCtx(), to_m_batch_id, null);
						MOrg org = new MOrg(Env.getCtx(), org_ID, null);
						
						if(frombatch.getT_CBF_Shed_ID() > 0 && tobatch.getT_CBF_Shed_ID() > 0) {
							if(frombatch.getT_CBF_Shed_ID() == tobatch.getT_CBF_Shed_ID() ) {
								FDialog.error(m_WindowNo, form, "Error", "Same Shed ID ["+frombatch.getValue()+" to "+tobatch.getValue()+"]");
								return;
							}
						}
						
						//close batch checking
						if(frombatch.isClosed()) {				
							FDialog.error(m_WindowNo, form, "Error", "From Batch is closed.["+frombatch.getValue()+" to "+tobatch.getValue()+"]");
							return;
						}
						
						if(tobatch.isClosed()) {				
							FDialog.error(m_WindowNo, form, "Error", "To Batch is closed.["+frombatch.getValue()+" to "+tobatch.getValue()+"]");
							return;
						}	

						if (starter_qty.compareTo(Env.ZERO) == 1 || grower_qty.compareTo(Env.ZERO) == 1
								|| finisher_qty.compareTo(Env.ZERO) == 1) {
							isfeedQtyfound = true;
						}
						
						if (isfeedQtyfound == false) {
							FDialog.error(m_WindowNo, form, "Error", "No valid request has been Found. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]");
							return;
						}

						Listbox approveBox = (Listbox) line.get(11); //10
						int approve_rec_ID = 0;
						String approved = "";
						ListItem listitemproduct = approveBox.getSelectedItem();
						Object productFieldvalue = null;
						KeyNamePair productFieldKeyNamePair = null;
						if (listitemproduct != null) {
							productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
							productFieldvalue = productFieldKeyNamePair.getKey();
							approve_rec_ID = Integer.valueOf(productFieldvalue + "").intValue();
						}

						if (approve_rec_ID <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Select approve status; [" + frombatch.getValue()
									+ " to " + tobatch.getValue() + "]");
							return;
						}
						if (approve_rec_ID == 2) {

							Textbox reasonBox = (Textbox) line.get(12);
							String reason = reasonBox.getValue();
							if (reason == null || reason.isEmpty()) {
								FDialog.error(m_WindowNo, form, "Error",
										"provide reason; [" + frombatch.getValue() + " to " + tobatch.getValue() + "]");
								return;
							}
						}
						
						if (approve_rec_ID == 1) {
							
							//more than 2 days
							Timestamp BA_processed_date = (Timestamp) line.get(10);
					        long diffInMillis = now.getTime() - BA_processed_date.getTime();
							long diffInDays = diffInMillis / (24 * 60 * 60 * 1000);
							
							if(diffInDays > 1) {
								FDialog.error(m_WindowNo, form, "Error", "request Pending more than 2 days ["+frombatch.getValue()+" to "+tobatch.getValue()+"]");
								return;
							}
							
							//qty checking@25mar2025
							BigDecimal oldstarter_qty = (BigDecimal) line.get(13);
							BigDecimal oldgrower_qty = (BigDecimal)  line.get(14);
							BigDecimal oldfinisher_qty = (BigDecimal)  line.get(15);
							
							
							//end
							
							Vector to_batchData = getAvailBirdFeedQty(to_m_batch_id);
							BigDecimal availableBirdQty = (BigDecimal) to_batchData.get(0);
							BigDecimal moveBirdQty = (BigDecimal) to_batchData.get(7);
							
							if (starter_qty.compareTo(Env.ZERO) == 1 ) {
	
								if(starter_qty.compareTo(oldstarter_qty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Starter Qty is not correct. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nOld Qty :"+oldstarter_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nNew Qty :"+starter_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}
								
								ArrayList productList = getproduct_ID_by_type(from_m_batch_id, "starter");
	
								if (productList.size() <= 0) {
									FDialog.error(m_WindowNo, form, "Error", "Starter productList not found. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]");
									return;
								}
								
								//to batch
								//get allowed Qty 
								elligible_Qty = feedmethod.getFeedQty(null, moveBirdQty, "Starter", 0); //elligible_Qty = feedmethod.getFeedQty(null, availableBirdQty, "Starter", 0);
								receivedQty = (BigDecimal) to_batchData.get(8);
								maxAllowedQty = elligible_Qty.subtract(receivedQty);
								
								if(maxAllowedQty.compareTo(Env.ZERO) <= 0)
									maxAllowedQty = Env.ZERO;
								
								if(starter_qty.compareTo(from_totalAvalQty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Starter Qty is not available. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nAvailable Qty :"+from_totalAvalQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nRequested Quantity: "+starter_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}
								
								if(starter_qty.compareTo(maxAllowedQty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Starter Qty is not correct. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nElligible Qty :"+elligible_Qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nReceived Qty :"+receivedQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nMaximum IFT Allowable Quantity: "+maxAllowedQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nRequested Quantity: "+starter_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}								
							}
	
							if (grower_qty.compareTo(Env.ZERO) == 1 ) {
	
								if(grower_qty.compareTo(oldgrower_qty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Grower Qty is not correct. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nOld Qty :"+oldgrower_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nNew Qty :"+grower_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}
								
								ArrayList productList = getproduct_ID_by_type(from_m_batch_id, "grower");
	
								if (productList.size() <= 0) {
									FDialog.error(m_WindowNo, form, "Error", "Grower productList not found. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]");
									return;
								} 
								
								//to batch
								//get allowed Qty 
								elligible_Qty = feedmethod.getFeedQty(null, availableBirdQty, "Grower", 0);
								receivedQty = (BigDecimal) to_batchData.get(9);
								maxAllowedQty = elligible_Qty.subtract(receivedQty);
								
								if(maxAllowedQty.compareTo(Env.ZERO) <= 0)
									maxAllowedQty = Env.ZERO;
								
								if(grower_qty.compareTo(from_totalAvalQty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Starter Qty is not available. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nAvailable Qty :"+from_totalAvalQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nRequested Quantity: "+grower_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}
								
								if(grower_qty.compareTo(maxAllowedQty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Grower Qty is not correct. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nElligible Qty :"+elligible_Qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nReceived Qty :"+receivedQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nMaximum IFT Allowable Quantity: "+maxAllowedQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nRequested Quantity: "+grower_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}	
								
							}
	
							if (finisher_qty.compareTo(Env.ZERO) == 1 ) {
								
								if(finisher_qty.compareTo(oldfinisher_qty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Finisher Qty is not correct. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nOld Qty :"+oldfinisher_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nNew Qty :"+finisher_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}
	
								ArrayList productList = getproduct_ID_by_type(from_m_batch_id, "finisher");
	
								if (productList.size() <= 0) {
									FDialog.error(m_WindowNo, form, "Error", "Finisher productList not found. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]");
									return;
								} 
								
								//get allowed Qty 
								elligible_Qty = feedmethod.getFeedQty(null, availableBirdQty, "Finisher", tobatch.getDay());
								receivedQty = (BigDecimal) to_batchData.get(10);
								maxAllowedQty = elligible_Qty.subtract(receivedQty);
								
								if(maxAllowedQty.compareTo(Env.ZERO) <= 0)
									maxAllowedQty = Env.ZERO;
								
								if(finisher_qty.compareTo(from_totalAvalQty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Starter Qty is not available. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nAvailable Qty :"+from_totalAvalQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nRequested Quantity: "+finisher_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}
								
								if(finisher_qty.compareTo(maxAllowedQty) == 1) {
									FDialog.error(m_WindowNo, form, "Error", "Finisher Qty is not correct. [" + frombatch.getValue() + " to " + tobatch.getValue() + "]"
											+ "\nElligible Qty :"+elligible_Qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nReceived Qty :"+receivedQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nMaximum IFT Allowable Quantity: "+maxAllowedQty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "\nRequested Quantity: "+finisher_qty.setScale(2,BigDecimal.ROUND_HALF_EVEN)
											+ "");
									return;
								}	
							}
													
							givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=-2>"
									+ frombatch.getValue() + "</font></td>" + "<td><font size=-2>" + tobatch.getValue()
									+ "</font></td>" + "<td><font size=-2>" + movementdate.toString().substring(0, 10)
									+ "</font></td>" + "<td><font size=-2>" + starter_qty + "</font></td>"
									+ "<td><font size=-2>" + grower_qty + "</font></td>" + "<td><font size=-2>"
									+ finisher_qty + "</font></td>" + "</tr>";
							
						}

					}
				}
				givenMovementList_msg = givenMovementList_msg + "</table>";
				givenMovementList_msg = givenMovementList_msg + "<table>";
				if (isSelect == false) {
					FDialog.error(m_WindowNo, form, "Error", "No record has been Found.");
					return;
				}


				try {
					FDialog.ask(m_WindowNo, form, "", givenMovementList_msg, new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {
								cmd_save();
							} else {
								return;
							}
						}
					});
				} catch (Exception e) {
				}
			} else {
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
			}
		}
	}

	Trx trx = null;
	int C_DocType_ID = 0;
	int M_PriceList_ID = 0;
	String info = "";
	String global_Info = "";

	private void cmd_save() {
		info = "";
		global_Info = "";
		
		java.sql.Connection myRemote = null;
		PreparedStatement pstmt1 = null;

		try {
			
			int totalOrder = 0;
			int createdOrder = 0;
			int notCreatedOrder = 0;
			boolean isCommit = true;
			for (int i = 0; i < m_selectionList.size(); i++) {
				if (isSelectionSelected((Checkbox) m_selectionList.get(i))) {
					isCommit = true;
					Vector line = (Vector) saveList.get(i);
					int tmp_request_ID = (Integer) line.get(0);
					WNumberEditor starter_qtyfield = (WNumberEditor) line.get(4);
					WNumberEditor grower_qtyfield = (WNumberEditor) line.get(5);
					WNumberEditor finisher_qtyfield = (WNumberEditor) line.get(6);
					BigDecimal starter_qty = (BigDecimal) starter_qtyfield.getValue();
					BigDecimal grower_qty = (BigDecimal) grower_qtyfield.getValue();
					BigDecimal finisher_qty = (BigDecimal) finisher_qtyfield.getValue();

					Listbox approveBox = (Listbox) line.get(11);
					int approve_rec_ID = 0;
					String approved = "";
					ListItem listitemproduct = approveBox.getSelectedItem();
					Object productFieldvalue = null;
					KeyNamePair productFieldKeyNamePair = null;
					if (listitemproduct != null) {
						productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
						productFieldvalue = productFieldKeyNamePair.getKey();
						approve_rec_ID = Integer.valueOf(productFieldvalue + "").intValue();
					}

					if (approve_rec_ID == 1) {
						approved = "Y";
					} else {
						approved = "N";
					}

					Textbox reasonBox = (Textbox) line.get(12);
					String reason = reasonBox.getValue();

					myRemote = java.sql.DriverManager.getConnection(URL, db_user, db_password);
					myRemote.setAutoCommit(false);

					if (myRemote != null) {
						String sql = " Update t_cbf_ift set " + " BM_approved='" + approved + "'"
								+ " , BM_processed_date= now() " + " , BM_User_ID =   " + AD_User_ID
								+ " , BM_reason =   '" + reason + "' " + " , starter_qty= " + starter_qty
								+ " ,grower_qty = " + grower_qty + ", finisher_qty = " + finisher_qty
								+ " where  t_cbf_ift_ID = " + tmp_request_ID;

						pstmt1 = myRemote.prepareStatement(sql.toString());
						int a = pstmt1.executeUpdate();

						if (a <= 0) {
							isCommit = false;
							info = info + " <br> t_cbf_ift not updated. t_cbf_ift_ID :" + tmp_request_ID + "";
						} else {
						
						}
					}

					if (isCommit == true)
						createdOrder = createdOrder + 1;
					
					if (isCommit != false) {
						myRemote.commit();	
						
						if(global_Info.length() > 1) {
							global_Info = global_Info+","+tmp_request_ID;
						}else {
							global_Info =""+ tmp_request_ID;
						}
					} else {
						System.out.println(":========Transaction rollbacking start=============");
						try {
							myRemote.rollback();
							info = "Transaction Rolled Back.Could not save.";
							//FDialog.error(m_WindowNo, form, "Message", info + "Not Created Order : " + notCreatedOrder);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
							//FDialog.error(m_WindowNo, form, "Message",
									//info + "Not Created Order : " + notCreatedOrder + e1.getMessage());
						}
					}
				}
			}				
			viewRequestData();
			FDialog.info(m_WindowNo, form, "Message",info + "\n" + global_Info + " Proccessed Record : " + createdOrder);		
						
		} catch (Exception e) {
			e.printStackTrace();
			try {
				//trx.rollback();
				myRemote.rollback();
				info = "Transaction Rolled Back.Exception Found." + e.getMessage();
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			
			try {
				if (pstmt1 != null) {
					pstmt1.close();
					pstmt1 = null;
				}
				if (myRemote != null) {
					myRemote.close();
					myRemote = null;
				}
			} catch (SQLException e) {
				System.out.println("exp::" + e.getMessage());
			}
		}
	}

	private BigDecimal checkAvlQty(int m_pro_ID, int warehouse_id) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " + " FROM  m_warehouse w "
				+ " JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "
				+ " JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" + "WHERE w.AD_Org_ID= " + AD_Org_ID
				+ " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID =" + m_pro_ID + " AND l.m_warehouse_id="
				+ warehouse_id + " and lower(l.value) not like '%replacement%'" + " and s.qtyonhand > 0 ");

		System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					avlQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;

	}

	/**
	 * for Delete Seals order
	 * 
	 * @param source JCheckBox
	 */

	private void cmd_selectionOrder(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {

		}

	}

	private ArrayList m_selectionList = new ArrayList();
	private ArrayList deleteList = new ArrayList();
	private ArrayList saveList = new ArrayList();

	private void addOrderLine(Vector line) {
		productColRow = productRows.newRow();

		int tmp_request_ID = (Integer) line.get(0);
		int from_m_batch_id = (Integer) line.get(1);
		int to_m_batch_id = (Integer) line.get(2);
		Timestamp movementdate = (Timestamp) line.get(3);
		WNumberEditor starter_qtyfield = (WNumberEditor) line.get(4);
		WNumberEditor grower_qtyfield = (WNumberEditor) line.get(5);
		WNumberEditor finisher_qtyfield = (WNumberEditor) line.get(6);
		BigDecimal starter_qty = (BigDecimal) starter_qtyfield.getValue();
		BigDecimal grower_qty = (BigDecimal) grower_qtyfield.getValue();
		BigDecimal finisher_qty = (BigDecimal) finisher_qtyfield.getValue();
		BigDecimal paidamt = (BigDecimal) line.get(7);
		MBPartner bp = MBPartner.get(Env.getCtx(), "" + line.get(8));
		int org_ID = (Integer) line.get(9);

		Checkbox cb = new Checkbox();
		boolean selected = true;
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb, 1);

		X_M_Batch frombatch = new X_M_Batch(Env.getCtx(), from_m_batch_id, null);
		X_M_Batch tobatch = new X_M_Batch(Env.getCtx(), to_m_batch_id, null);
		MOrg org = new MOrg(Env.getCtx(), org_ID, null);

		String paidByName = "";
		if (bp != null) {
			paidByName = bp.getValue();
		}

		productColRow.appendCellChild(new Label("" + org.getName()), 3);
		productColRow.appendCellChild(new Label("" + frombatch.getValue()), 2);
		productColRow.appendCellChild(
				new Label("" + frombatch.getC_BPartner().getValue() + "_" + frombatch.getC_BPartner().getName()), 3);
		productColRow.appendCellChild(new Label("" + tobatch.getValue()), 2);
		productColRow.appendCellChild(
				new Label("" + tobatch.getC_BPartner().getValue() + "_" + tobatch.getC_BPartner().getName()), 3);
		productColRow.appendCellChild(new Label("" + movementdate.toString().substring(0, 10)), 2);
		productColRow.appendCellChild(starter_qtyfield.getComponent(), 2);
		productColRow.appendCellChild(grower_qtyfield.getComponent(), 2);
		productColRow.appendCellChild(finisher_qtyfield.getComponent(), 2);
		productColRow.appendCellChild(new Label("" + paidamt), 2);
		productColRow.appendCellChild(new Label("" + paidByName), 2);

		Listbox approvebox = new Listbox();
		approvebox.setRows(1);
		approvebox.setMold("select");
		KeyNamePair[] SelectionFieldPair = null;
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add(new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(1, "Yes"));
		list11.add(new KeyNamePair(2, "No"));
		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
		list11.toArray(retValue11);
		SelectionFieldPair = retValue11;

		for (int i = 0; i < SelectionFieldPair.length; i++) {
			approvebox.appendItem(SelectionFieldPair[i].getName(), SelectionFieldPair[i]);
		}
		approvebox.addActionListener(this);
		productColRow.appendCellChild(approvebox, 2);

		Textbox reasonBox = new Textbox();
		productColRow.appendCellChild(reasonBox, 2);
		ZKUpdateUtil.setWidth(reasonBox, "100%");

		Button detailBtn = new Button("Details");
		detailBtn.setTooltiptext("Press this button to see");
		detailBtn.addEventListener(Events.ON_CLICK, this);
		detailBtn.setImage(ThemeManager.getThemeResource("images/Zoom16.png"));
		detailBtn.setStyle("height: 10px; width:98%;font-size:12px;font-weight:bold;color:#380000");
		productColRow.appendCellChild(detailBtn, 2);
		btnList.add(detailBtn);

		Vector savedata = line;
		savedata.add(approvebox); //11
		savedata.add(reasonBox); //12
		
		savedata.add(starter_qty); //13
		savedata.add(grower_qty); //14	
		savedata.add(finisher_qty); //15
		saveList.add(savedata);

		if(starter_qtyfield.getValue() == null || ( (BigDecimal) starter_qtyfield.getValue()).compareTo(Env.ZERO) <= 0 ) {
			starter_qtyfield.setReadWrite(false);
		}
		if(grower_qtyfield.getValue() == null || ( (BigDecimal) grower_qtyfield.getValue()).compareTo(Env.ZERO) <= 0 ) {
			grower_qtyfield.setReadWrite(false);
		}
		if(finisher_qtyfield.getValue() == null || ( (BigDecimal) finisher_qtyfield.getValue()).compareTo(Env.ZERO) <= 0  ) {
			finisher_qtyfield.setReadWrite(false);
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

	BigDecimal from_totalAvalQty = Env.ZERO;
	private ArrayList getproduct_ID_by_type(int from_m_batch_id, String pType) {
		from_totalAvalQty = Env.ZERO;
		ArrayList productList = new ArrayList();

		String sql = " select  " + "	mp.m_product_id , coalesce (sum(mb.qtyonhand),0) qtyonhand "
				+ " from m_batchline mb  " + "	join m_product mp on (mp.m_product_id= mb.m_product_id) " + " where  "
				+ "	mb.m_batch_id = " + from_m_batch_id
				+ "	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )  "
				+ "	and exists (select 1 from m_product_category mpc  "
				+ "				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id) "
				+ "	and lower(mp.name) like '%" + pType + "%' " + " group by  " + "	mp.m_product_id " + " having  "
				+ "	coalesce (sum(mb.qtyonhand),0) > 0";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				Vector line = new Vector();
				line.add(rs.getInt(1));
				line.add(rs.getBigDecimal(2));
				productList.add(line);
				
				from_totalAvalQty = from_totalAvalQty.add(rs.getBigDecimal(2));

			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return productList;
	}
	
	//@30 oct 2024
	private Vector getAvailBirdFeedQty(int m_batch_id) {
		Vector line = new Vector();
		
		String sql = " select "
				+ "	coalesce((select coalesce(bline.qtyonhand,0) "
				+ " from m_batchline bline "
				+ " where bline.m_batch_ID =  "+m_batch_id
				+ " and bline.moveproducttype = 'Bird' and bline.isActive = 'Y'),0) birdQty"
				+ "  , coalesce((select  coalesce (sum(mb.qtyonhand),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%starter%'),0) starterQty "
				+ "  , coalesce((select  coalesce (sum(mb.qtyonhand),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%grower%'),0) growerQty "
				+ "  , coalesce((select  coalesce (sum(mb.qtyonhand),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%finisher%'),0) finisherQty "
				/*
				+ " 	,coalesce(( select coalesce (sum(tr2.movementqty),0)   "
				+ "				from 	 "
				+ "					t_requisition tr   "
				+ "					join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)  "
				+ "					join m_product mp on (mp.m_product_id = tr2.m_product_id)  "
				+ "					join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)  "
				+ "				where  \n"
				+ "					tr.m_batch_id = "+m_batch_id
				+ "					and lower(mp.name) like '%starter%' and mp.isactive ='Y'  "
				+ "					and mpc.m_product_category_parent_id =1000001 ),0) starterrequestedQty "
				+ " 	,coalesce(( select coalesce (sum(tr2.movementqty),0)   "
				+ "				from 	 "
				+ "					t_requisition tr   "
				+ "					join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)  "
				+ "					join m_product mp on (mp.m_product_id = tr2.m_product_id)  "
				+ "					join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)  "
				+ "				where  \n"
				+ "					tr.m_batch_id = "+m_batch_id
				+ "					and lower(mp.name) like '%grower%' and mp.isactive ='Y'  "
				+ "					and mpc.m_product_category_parent_id =1000001 ),0) growerrequestedQty"
				+ " 	,coalesce(( select coalesce (sum(tr2.movementqty),0)   "
				+ "				from 	 "
				+ "					t_requisition tr   "
				+ "					join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)  "
				+ "					join m_product mp on (mp.m_product_id = tr2.m_product_id)  "
				+ "					join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)  "
				+ "				where  \n"
				+ "					tr.m_batch_id = "+m_batch_id
				+ "					and lower(mp.name) like '%finisher%' and mp.isactive ='Y'  "
				+ "					and mpc.m_product_category_parent_id =1000001 ),0) finisherrequestedQty"
				*/
				//23mar2025
				+ " ,0,0,0 "
				+ " 	,coalesce((select coalesce(bline.movementQty,0) "
				+ " from m_batchline bline "
				+ " where bline.m_batch_ID =  "+m_batch_id
				+ " and bline.moveproducttype = 'Bird' and bline.isActive = 'Y'),0) birdmoveQty "
				+ "  , coalesce((select  coalesce (sum(mb.movementQty),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%starter%'),0) starterRcvQty "
				+ "  , coalesce((select  coalesce (sum(mb.movementQty),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%grower%'),0) growerRcvQty "
				+ "  , coalesce((select  coalesce (sum(mb.movementQty),0)   "
				+ "	from m_batchline mb 	join m_product mp on (mp.m_product_id= mb.m_product_id)  where  mb.m_batch_id =  "+m_batch_id
				+ "				 	and mb.moveproducttype not in('Bird', 'GC', 'Adjustment', 'Meat', 'Sale','MeatMove' ,'Challan' )    "
				+ "				 	and exists (select 1 from m_product_category mpc    "
				+ "				 				where lower(name) like '%feed%' and mp.m_product_category_id =  mpc.m_product_category_id)  "
				+ "				 	and lower(mp.name) like '%finisher%'),0) finisherRcvQty "
				//end 23mar2025
				+ " from m_batch batch "
				+ " where batch.m_batch_ID = "+m_batch_id;

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, null);
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	line.add(rs.getBigDecimal(1)); //birdQty
            	line.add(rs.getBigDecimal(2)); //starterQty
            	line.add(rs.getBigDecimal(3)); //growerQty
            	line.add(rs.getBigDecimal(4)); //finisherQty
            	line.add(rs.getBigDecimal(5)); //starterrequestedQty
            	line.add(rs.getBigDecimal(6)); //growerrequestedQty
            	line.add(rs.getBigDecimal(7)); //finisherrequestedQty
            	line.add(rs.getBigDecimal(8)); //birdmoveQty
            	line.add(rs.getBigDecimal(9)); //starterRcvQty
            	line.add(rs.getBigDecimal(10)); //growerRcvQty
            	line.add(rs.getBigDecimal(11)); //finisherRcvQty
            	//dataList.add(line);
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        }         
        return line;
	}

}
