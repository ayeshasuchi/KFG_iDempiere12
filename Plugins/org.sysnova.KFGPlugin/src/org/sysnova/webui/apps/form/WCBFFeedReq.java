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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import javax.swing.filechooser.FileSystemView;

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
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.sysnova.webui.window.FDialog1;
import org.sysnova.model.CBFFeedScheduleQty;
import org.sysnova.model.C_KFG_org_parameters;
import org.compiere.model.GridField;
import org.sysnova.model.KfgDiscountCalc;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MBPartner;
import org.compiere.model.MColumn;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductCategory;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.X_AD_User;
import org.compiere.model.X_C_ElementValue;
import org.compiere.model.X_M_Batch;
import org.compiere.model.X_M_BatchLine;
import org.sysnova.model.X_T_Requisition;
import org.sysnova.model.X_T_RequisitionLine;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;
import org.compiere.util.Trx;
import org.sysnova.model.MHREmployee;
import org.sysnova.webui.factory.CBFSalesOrderForm;
import org.sysnova.webui.factory.SundrySales;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.exceptions.DBException;
import org.adempiere.util.Callback;

/*
	@Ayesha-101 
	1. 0-14 533g  ; Broiler Stater Gold ; 1040
	2. 15-28 1529g ; Broiler Grower Gold Pellet ; 1055
	3. 29-... ; Broiler Finisher Gold (will start from 153g ); 1060  
		for finisher subtract 29 from rearing day , for each day add 5g with default standard finisher feed 
		int iter_time = day-29;
	change to Bag 
	------------------------------------------------------------------	
	new change @10sep2025@
	1 -12 : 405g  ; Broiler Stater Gold ; 1040
	13-21 : 749g  ; Broiler Grower Gold Crumble ; 1050
	22-27 : 761g  ; Broiler Grower Gold Pellet ; 1055
	28-35 : 1326g ; Broiler Finisher Gold (will start from 147g ); 1060
		for finisher subtract 28 from rearing day , for each day add 5g with default standard finisher feed
		int iter_time = day-28;
	------------------------------------------------------------------
	new change @14jul2026@
	Starter/Grower/Finisher products and quantities are no longer hardcoded here at all. They are
	resolved dynamically from T_CBFFeedSchedule/T_CBFFeedScheduleLine by matching M_Product.Name
	(Starter/Grower/Finisher, "Starter" excludes "Pre-Starter"), summed day-wise; Finisher sums up
	to the batch's configured rearing period. Grower's old Crumble/Pellet split is removed - Grower
	is a single product/column now. Feed Type select list order: Starter, Grower, Finisher.
	------------------------------------------------------------------
	new change @27aug2026@
	Phase eligibility in getFarmerData() no longer comes from MAX(Day) of T_CBFFeedScheduleLine.
	A batch is now listed for a phase when the bird age (days since mb2.movementdate) is BETWEEN
	that phase's StartDay and EndDay in T_FeedRequisitionRule, for the batch's own
	T_CBFFeedSchedule (fallback to the active schedule); if that schedule has no rule row for the
	phase, no age restriction is applied. Feed quantities still resolve from T_CBFFeedScheduleLine.
*/

public class WCBFFeedReq extends CBFSalesOrderForm
		implements IFormController, EventListener<Event>, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	@Override
	public ADForm getForm() {
		return form;
	}

	/** Product to create BOMs from */
	private MProduct m_product;
	/** BOM Qty */
	private BigDecimal m_qty = Env.ONE;
	/** Logger */
	private static CLogger log = CLogger.getCLogger(WCBFFeedReq.class);

	/** List of all selectors */
	private ArrayList m_selectionList = new ArrayList();

	/** List of all quantities */
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();

	/** List of all products */
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();

	/** Alternative Group Lists */
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String, Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();

	private Label orgLabel = new Label();
	private WTableDirEditor orgField;
	private Label locatorLabel = new Label();
	private Label activityLabel = new Label(); // 09 Oct 13
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label descLabel = new Label();

	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();

	////////////////////////////////////////////////////////////////////////
	/** Other parameters */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	// String trxName=Trx.createTrxName("KAgntsundrySalesbyShusmita"); // 16 Nov 13
	String trxName = "KAgntsundrySalesbyShusmita"; // 16 Nov 13
	Boolean isSaveAll = true; // 16 Nov 13
	MAttributeInstance mAttributeInstance = null;
	int M_AttributeSetInstance_ID = 0;
	/** List of all m_attributesetInsList */
	private ArrayList<WPAttributeEditor1> m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute = null;

	GridField m_gridField = null;
	//////////////////////////////////////////////
	private int AD_Org_ID = 0;
	private int M_Locator_ID = 0;
	private int C_Activity_ID = 0;
	/** Line Counter */
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/** List of Availavle Qty quantities */
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/** List of Sales quantities */
	private ArrayList m_SalesQtyList = new ArrayList();
	private ArrayList m_SalesPriceList = new ArrayList();
	private String info = "";
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Listbox activityField = new Listbox(); // 09 Oct 13
	private WSearchEditor bpartnerSearch = null;
	private Listbox priceListField = new Listbox(); // 06 Aug 09
	ArrayList productList = new ArrayList();
	ArrayList saveList = new ArrayList();
	ArrayList TechnicalOfficerist = new ArrayList();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();

	Row productRow = null;
	Row productColRow = null;
	Row summaryRow = null;

	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id = 0;

	int statusID = 0; // 17 june 09
	boolean isSave = false; // 12 July 09
	String versionNo = "v 1.1.4beta 2010/05/23"; // 23 May 10 11.38 AM
	int AD_Client_ID = 0;// 10 Aug 09
	int orgID = 0; // 11 Aug 09
	boolean isEntered = false; // 29 July 09
	private String description;// 18 Aug 09
	private HashMap summaryMap = new HashMap(); // 12 Oct 09
	Grid summaryLayout = GridFactory.newGridLayout(); // 03 Nov 09
	Rows summaryRows = summaryLayout.newRows();// 03 Nov 09
	HashMap m_discountMap = new HashMap();
	private Listbox productCategoryField = new Listbox();// 08 Nov 09
	private int productCategory_ID = 0;

	///////////////////////////////
	private Textbox desc; // 12 Aug 09
	int old_productCategory_ID = 0;
	int m_C_BPartner_ID = 0;// 23 Mar 10
	private StatusBarPanel statusBar = new StatusBarPanel(); // 03 May 10
	/////////////////////////////////////////////////////////////

	BigDecimal markupValueforchicken = new BigDecimal(.15);
	BigDecimal markupValuefortray = new BigDecimal(.10);

	// =====Ayesha
	private Label BatchLabel = new Label("Batch");
	private Listbox BatchField = new Listbox();
	int M_Batch_ID = 0;
	int m_farmer_ID = 0;
	private WSearchEditor bpartnerSearch1 = null;
	private Label farmerLabel = new Label("Farmer");
	private ArrayList<Integer> MBatchLineList = new ArrayList<Integer>();

	private Label BirdQtyLabel = new Label("Bird Qty");
	protected WNumberEditor birdQtyField = null;
	private ArrayList m_BirdQtyList = new ArrayList();

	Button showEmptyFarmerButton = new Button("Show All Empty Farmer List");
	protected Label dateFromLabel = new Label("Requisition Date*");
	protected WDateEditor dateFromField = new WDateEditor("DateFrom", false, false, true,
			Msg.translate(Env.getCtx(), "DateFrom"));
	protected Label dateToLabel = new Label("End Date");
	protected WDateEditor dateToField = new WDateEditor("DateTo", false, false, true,
			Msg.translate(Env.getCtx(), "DateTo"));

	private Label BranchLabel = new Label("Branch");
	private Textbox BranchField = new Textbox();

	private ArrayList m_bplist = new ArrayList();

	Button AddFarmerButton = new Button("Add Farmer");

	private ArrayList m_StartDateList = new ArrayList();
	private ArrayList m_EndDateList = new ArrayList();

	int cnt = 0;

	/////////////////
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1 = null;

	private HashMap shedsizeData = new HashMap();

	// ========== No. of bird placable
	private BigDecimal minRange = new BigDecimal(1.1);
	private BigDecimal maxRange = new BigDecimal(1.5);
	private HashMap whMapData = new HashMap();

	private String cbf_chickCode = "399000";
	private int cbf_chick_ID = 0;

	private Label feedTypeLabel = new Label("Feed Type");
	private Listbox feedTypeField = new Listbox();
	//private int feedType = 0;
	private String feedType = "";
	CBFFeedScheduleQty feedScheduleMethod = null; //@14jul2026@ resolves Starter/Grower/Finisher products+qty from T_CBFFeedSchedule, no hardcoded feed codes
	ArrayList rearingList = new ArrayList();

	/////////////////////////////

	public WCBFFeedReq() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();

			int StatusID = getStatusID();
			createSelectionPanel();
			// Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * Dispose
	 */
	public void dispose() {
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();

		if (m_selectionList != null)
			m_selectionList.clear();

		if (m_productList != null)
			m_productList.clear();

		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_buttonGroups != null)
			m_buttonGroups.clear();

		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
	} // dispose

	/**
	 * Initialize Parameter fields
	 * 
	 * @throws Exception if Lookups cannot be initialized
	 */

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		// BPartner
		int AD_Column_ID = 2893;
		MLookup lookupbp = MLookupFactory.get(Env.getCtx(), form.getWindowNo(), AD_Column_ID, DisplayType.Search,
				Env.getLanguage(Env.getCtx()), "C_BPartner_ID", 0, true, " C_BPartner.IsActive='Y' "
						// + " AND C_BPartner.value like 'cbf%' "
						+ " AND exists(select 1 from T_Cbflinebp "
						+ " where c_bpartner_id = C_BPartner.C_BPartner_ID ) ");

		bpartnerSearch = new WSearchEditor("C_BPartner_ID", true, false, true, lookupbp);
		bpartnerSearch.addValueChangeListener(this);

		int status_id = 0;
		for (int i = 0; i < orgL.getSize(); i++) {
			Object obj = orgL.getElementAt(i);
			if (obj instanceof KeyNamePair) {

				KeyNamePair lookupKNPair = (KeyNamePair) obj;
				int y = lookupKNPair.getKey();
				if (orgL.getSize() == 2 && y != -1) {
					AD_Org_ID = lookupKNPair.getKey();
				} else {
					// System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
				}
			}
		}

		setStatusID(status_id);
		setOrgID(AD_Org_ID);// 11 Aug 09

		feedScheduleMethod = new CBFFeedScheduleQty(); //@14jul2026@
	} // dynParameter

	//@14jul2026@ phase resolution: name-based, no hardcoded product codes. Feed qty -> T_CBFFeedScheduleLine;
	//@27aug2026@ phase eligibility -> bird age BETWEEN T_FeedRequisitionRule.StartDay/EndDay (see phaseDayRangeSql)
	private static final String PRESTARTER_NAME_LIKE = "%pre-starter%";
	private static final String STARTER_NAME_LIKE = "%starter%";
	private static final String STARTER_EXCLUDE_LIKE = "%pre-starter%"; //"Starter" also matches "Pre-Starter"
	private static final String GROWER_NAME_LIKE = "%grower%";
	private static final String FINISHER_NAME_LIKE = "%finisher%";

	/** The batch's own T_CBFFeedSchedule_ID (picked at batch creation), 0 if it has none. */
	private int getScheduleIDForBatch(int batch_ID) {
		return new X_M_Batch(Env.getCtx(), batch_ID, null).getT_CBFFeedSchedule_ID();
	}

	/**
	 * @27aug2026@ SQL boolean fragment (correlated to the "mb" M_Batch / "mb2" M_Batchline aliases
	 * in getFarmerData()) that is true when the bird's current age (days since mb2.movementdate)
	 * falls BETWEEN the phase's StartDay and EndDay as defined in T_FeedRequisitionRule (phase
	 * matched by product name), for whichever schedule that specific batch (mb.T_CBFFeedSchedule_ID)
	 * was created under, falling back to the active schedule if the batch has none. If that
	 * schedule has no rule row for the phase, the fragment is true (no window configured -> no
	 * age restriction), preserving the previous "show everything" behaviour.
	 */
	private String phaseDayRangeSql(String namePattern, String excludePattern) {
		String ruleMatch = "SELECT 1 FROM T_FeedRequisitionRule r "
				+ "JOIN M_Product p ON p.M_Product_ID = r.M_Product_ID "
				+ "WHERE r.IsActive='Y' AND lower(p.Name) LIKE '" + namePattern + "'"
				+ (excludePattern != null ? " AND lower(p.Name) NOT LIKE '" + excludePattern + "'" : "")
				+ " AND r.T_CBFFeedSchedule_ID = COALESCE(mb.T_CBFFeedSchedule_ID, "
				+ "(SELECT T_CBFFeedSchedule_ID FROM T_CBFFeedSchedule WHERE IsActive='Y' AND ValidFrom<=now() "
				+ " ORDER BY ValidFrom DESC fetch first row only )) "
				+ "  and exists (select 1 FROM T_FeedRequisitionRule rul "
					+ " where "
					+ "   (DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp))  \n"
					+ " 			   BETWEEN COALESCE(rul.StartDay,0) and (COALESCE(rul.EndDay,0))   "
					+ " AND rul.T_CBFFeedSchedule_ID = COALESCE(mb.T_CBFFeedSchedule_ID, "
					+ "(SELECT T_CBFFeedSchedule_ID FROM T_CBFFeedSchedule WHERE IsActive='Y' AND ValidFrom<=now() "
					+ " ORDER BY ValidFrom DESC fetch first row only ))"
					+"  order by COALESCE(rul.EndDay,0) desc "
					+ " fetch first row only ) ";
										 
		return " EXISTS (" + ruleMatch
				+ " AND DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp) "
				+ "BETWEEN COALESCE(r.StartDay,0) AND COALESCE(r.EndDay,99999)) ";
	}

	private BigDecimal getStarterFeedQty(BigDecimal birdQty, int days, int scheduleID) {
		return feedScheduleMethod.getFeedQtyByName(get_TrxName(), birdQty, STARTER_NAME_LIKE, STARTER_EXCLUDE_LIKE, days, scheduleID);
	}

	private BigDecimal getGrowerFeedQty(BigDecimal birdQty, int days, int scheduleID) {
		return feedScheduleMethod.getFeedQtyByName(get_TrxName(), birdQty, GROWER_NAME_LIKE, null, days, scheduleID);
	}

	private BigDecimal getFinisherFeedQty(BigDecimal birdQty, int days, int scheduleID) {
		return feedScheduleMethod.getFeedQtyByName(get_TrxName(), birdQty, FINISHER_NAME_LIKE, null, days, scheduleID);
	}

	private java.util.List<CBFFeedScheduleQty.BatchOpeningFeedLine> getStarterFeedLines(BigDecimal birdQty,int days, int scheduleID) {
		return feedScheduleMethod.getFeedLinesByName(get_TrxName(), birdQty, STARTER_NAME_LIKE, STARTER_EXCLUDE_LIKE, days, scheduleID);
	}

	private java.util.List<CBFFeedScheduleQty.BatchOpeningFeedLine> getGrowerFeedLines(BigDecimal birdQty,int days, int scheduleID) {
		return feedScheduleMethod.getFeedLinesByName(get_TrxName(), birdQty, GROWER_NAME_LIKE, null, days, scheduleID);
	}

	private java.util.List<CBFFeedScheduleQty.BatchOpeningFeedLine> getFinisherFeedLines(BigDecimal birdQty, int days, int scheduleID) {
		return feedScheduleMethod.getFeedLinesByName(get_TrxName(), birdQty, FINISHER_NAME_LIKE, null, days, scheduleID);
	}

	/**************************************************************************
	 * Create Selection Panel
	 */
	private void createSelectionPanel() {
		orgLabel.setValue("Organization"); // 17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		bpartnerLabel.setValue("Bussiness Partner");

		Caption caption = new Caption("Location Selection");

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
		row1.setStyle("background: #E8F6F3");

		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "90%");

		feedTypeField.setRows(1);
		feedTypeField.setMold("select");
		feedTypeField.setStyle("width:90px");
		KeyNamePair[] feedTypeFieldPair = getfeedTypeFieldPair();
		
		/*
		ArrayList<KeyNamePair> list11 = new ArrayList<KeyNamePair>();
		list11.add(new KeyNamePair(-1, "-Select-"));
		list11.add(new KeyNamePair(3, "Starter")); // @14jul2026@ display order: Starter, Grower, Finisher
		list11.add(new KeyNamePair(1, "Grower"));
		list11.add(new KeyNamePair(2, "Finisher"));

		KeyNamePair[] retValue11 = new KeyNamePair[list11.size()];
		list11.toArray(retValue11);
		cashSelectionFieldPair = retValue11;
		*/
		
		for (int i = 0; i < feedTypeFieldPair.length; i++) {
			feedTypeField.appendItem(feedTypeFieldPair[i].getName(), feedTypeFieldPair[i]);
		}
		feedTypeField.addActionListener(this);

		row1.appendCellChild(feedTypeLabel, 1);
		row1.appendCellChild(feedTypeField, 2);
		ZKUpdateUtil.setWidth(feedTypeField, "90%");

		row1.appendCellChild(dateFromLabel, 1);
		row1.appendCellChild(dateFromField.getComponent(), 3);

		orgLabel.setStyle("font-weight: bold");
		orgLabel.setStyle("font-weight: bold");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		// Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	} // createSelectionPanel

	private KeyNamePair[] getfeedTypeFieldPair() {
		String sql = " SELECT\n"
				+ "    ROW_NUMBER() OVER (ORDER BY MAX(tc.day)) AS sl,\n"
				+ "    split_part(mp.name, ' ', 2) AS type,\n"
				+ "    MAX(tc.day) AS max_day\n"
				+ "FROM t_cbffeedscheduleline tc\n"
				+ "JOIN m_product mp ON (mp.m_product_id = tc.m_product_id)\n"
				+ " where  (lower(split_part(mp.name, ' ', 2)) not like 'bird' \n"
				+ " and lower(split_part(mp.name, ' ', 2)) not like 'pre-starter') "
				+ "GROUP BY split_part(mp.name, ' ', 2)\n"
				+ "ORDER BY max_day ";  

 		return DB.getKeyNamePairs( sql,  true);
	}

	/**************************************************************************
	 * Create Main Panel. Called when changing Product
	 */

	private void createMainPanel() {
		log.config(": " + m_product);
		form.getChildren().clear();

		m_selectionList.clear();

		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_SalesQtyList.clear();
		m_SalesPriceList.clear();
		m_attributesetInsList.clear(); // my codde 28 aug aded this line
		summaryMap.clear();
		MBatchLineList.clear();

		m_BirdQtyList.clear();
		m_bplist.clear();
		m_StartDateList.clear();
		m_EndDateList.clear();
		rearingList.clear();

		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		grpSelectProd.setStyle("height:50%; width:100%;position:absolute; overflow:auto");

		form.appendChild(confirmPanel);
		confirmPanel.setStyle("top:52%;right:4%");
		form.appendChild(statusBar);
		form.setBorder("normal");

		Caption title = new Caption("BP In Location");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		Object orgFieldValue = orgField.getValue();
		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			if (AD_Org_ID > 0 && feedType != null && !feedType.isEmpty()) {
				addProductLines(m_product, m_qty);
				confirmPanel.setEnabled("Ok", true);
			} else {
				confirmPanel.setEnabled("Ok", true);
			}
		} else {
			confirmPanel.setEnabled("Ok", true);
		}
	} // createMainPanel

	public void addProductLines(MProduct product, BigDecimal qty) {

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

		if (productRows1 != null) {
			productRows1.getChildren().clear();
		}

		saveList.clear();
		m_selectionList.clear();
		TechnicalOfficerist.clear();

		productList.clear();
		rearingList.clear();
		productList = getFarmerData();

		if (productList != null && productList.size() > 0) {
			productColRow = productRows1.newRow();
			productColRow.setStyle("background:#BEF0FB");

			Label t = new Label("Select");
			productColRow.appendCellChild(t, 1);

			t = new Label("Farmer");
			productColRow.appendCellChild(t, 3);

			t = new Label("Batch");
			productColRow.appendCellChild(t, 2);

			t = new Label("Batch Start Date");
			productColRow.appendCellChild(t, 2);

			t = new Label("Bird");
			productColRow.appendCellChild(t, 2);

			t = new Label("Bird Age (Days from Receive Date)");
			productColRow.appendCellChild(t, 2);

			t = new Label("Bird Received Qty (Pieces)");
			productColRow.appendCellChild(t, 2);

			t = new Label("Mortality Qty (Pieces)");
			productColRow.appendCellChild(t, 2);

			t = new Label("Bird OnHand Qty (Pieces)");
			productColRow.appendCellChild(t, 2);

			if (feedType.toLowerCase().contains("finisher")) {
				t = new Label("Rearing Period");
				productColRow.appendCellChild(t, 2);				
			}
			
			t = new Label("Required Feed Qty (Kg)");
			productColRow.appendCellChild(t, 2);

			t = new Label("Already Requested Qty (Kg)");
			productColRow.appendCellChild(t, 2);

			t = new Label("Final Feed Qty (Kg)");
			productColRow.appendCellChild(t, 2);

			// ========for extra panel
			HeaderPanel.appendChild(entryPanelLayout);
			HeaderPanel.setStyle("height:33px;width:99.5%;");
			grpSelectProd.appendChild(HeaderPanel);
			// end

			if (feedType.toLowerCase().contains("finisher")) {
				HeaderPanel.setStyle("height:40px;width:99.5%;");
			}

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:80%; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
//			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addDisplay(productLine, i);
			}
			log.fine("#" + productList.size());
		}
	} // addBOMLines

	/**
	 * Add Line to Display
	 * 
	 * @param parentM_Product_ID parent product
	 * @param M_Product_ID       product
	 * @param bomType            bom type
	 * @param name               name
	 * @param lineQty            qty
	 */
	String branchname = "";
	int Org_ID = 0;
	BigDecimal Feed_Qty = Env.ZERO;

	private void addDisplay(Vector productLine, int i) {

		int batch_ID = Integer.valueOf(productLine.get(0) + "").intValue();
		String farmer = "" + productLine.get(1);
		String batch = "" + productLine.get(2);
		String prodcode = "" + productLine.get(3);
		WNumberEditor birdageBox = (WNumberEditor) productLine.get(4);
		WNumberEditor qtyonhandBox = (WNumberEditor) productLine.get(5);
		BigDecimal requestBirdQty = (BigDecimal) qtyonhandBox.getValue();
		if (requestBirdQty == null)
			requestBirdQty = Env.ZERO;
		WNumberEditor mortalityqtyBox = (WNumberEditor) productLine.get(6);
		WNumberEditor daysBox = (WNumberEditor) productLine.get(7);
		int days = ((BigDecimal) daysBox.getValue()).intValue();
		WNumberEditor reqfeedQtyBox = (WNumberEditor) productLine.get(8);
		WNumberEditor moveQtyBox = (WNumberEditor) productLine.get(9);
		WNumberEditor sentQtyBox = (WNumberEditor) productLine.get(11);
		BigDecimal sentQty = (BigDecimal) sentQtyBox.getValue();
		if (sentQty == null)
			sentQty = Env.ZERO;
		WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(12);
		int tillDay =  ((BigDecimal) productLine.get(13)).intValue(); 

		X_M_Batch batch1 = new X_M_Batch(Env.getCtx(), batch_ID, null);
		
		//
		int scheduleID = getScheduleIDForBatch(batch_ID); //@14jul2026@ that batch's own Feed Schedule
		Feed_Qty = Env.ZERO;
		if (feedType.toLowerCase().contains("grower")) {
			Feed_Qty = getGrowerFeedQty(requestBirdQty, tillDay,scheduleID); //no Crumble/Pellet split, no hardcoded product code
		} else if (feedType.toLowerCase().contains("starter")) {
			Feed_Qty = getStarterFeedQty(requestBirdQty, tillDay, scheduleID);
		} else {
			Feed_Qty = getFinisherFeedQty(requestBirdQty, days, scheduleID); //till rearing period
		}

		if (Feed_Qty == null)
			Feed_Qty = Env.ZERO;
		
		BigDecimal finalFeedQty = Feed_Qty.subtract(sentQty);
		boolean IsShow = true;
		if(finalFeedQty != null && finalFeedQty.compareTo(Env.ZERO) < 1) {
			IsShow = false;
		}
			
		//

		productRow = productRows.newRow();

		boolean selected = true;
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		
		if(IsShow)
			productRow.appendCellChild(cb, 1);

		Label t = new Label(farmer);
		
		if(IsShow)
			productRow.appendCellChild(t, 3);

		t = new Label(batch);
		
		if(IsShow)
			productRow.appendCellChild(t, 2);

		t = new Label(batch1.getStartDate().toString().substring(0, 10));
		
		if(IsShow)
			productRow.appendCellChild(t, 2);

		t = new Label(prodcode);
		
		if(IsShow)
			productRow.appendCellChild(t, 2);

		if(IsShow)
			productRow.appendCellChild(birdageBox.getComponent(), 2);
		if(IsShow)
			productRow.appendCellChild(moveQtyBox.getComponent(), 2);
		if(IsShow)
			productRow.appendCellChild(mortalityqtyBox.getComponent(), 2);
		if(IsShow)
			productRow.appendCellChild(qtyonhandBox.getComponent(), 2);

		if (feedType.toLowerCase().contains("finisher") ) {
			if(IsShow)
				productRow.appendCellChild(daysBox.getComponent(), 2);
		}
		daysBox.addValueChangeListener(this);
		daysBox.setReadWrite(false);
		rearingList.add(days);
				
		reqfeedQtyBox.setValue(Feed_Qty);	
		
		if(IsShow)
			productRow.appendCellChild(reqfeedQtyBox.getComponent(), 2);
		if(IsShow)
			productRow.appendCellChild(sentQtyBox.getComponent(), 2); // already sent
		
		feedQtyBox.setValue(finalFeedQty);
		if(IsShow)
			productRow.appendCellChild(feedQtyBox.getComponent(), 2);

		birdageBox.setReadWrite(false);
		qtyonhandBox.setReadWrite(false);
		mortalityqtyBox.setReadWrite(false);
		reqfeedQtyBox.setReadWrite(false);
		moveQtyBox.setReadWrite(false);
		sentQtyBox.setReadWrite(false);
		feedQtyBox.setReadWrite(false);
		

	} // addDisplay

	/**************************************************************************
	 * Action Listener
	 * 
	 * @param e event
	 */
	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		Object orgFieldValue = orgField.getValue();
		if (orgFieldValue != null) {
			AD_Org_ID = Integer.valueOf(orgFieldValue + "").intValue();
			setOrgID(AD_Org_ID);
		}

		// Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			enableOK();
		} // JCheckBox or JRadioButton
		else if (source == feedTypeField) {

			ListItem listitemproduct = feedTypeField.getSelectedItem();
			Object productFieldvalue = null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null) {
				productFieldKeyNamePair = (KeyNamePair) listitemproduct.getValue();
				//productFieldvalue = productFieldKeyNamePair.getKey();
				//feedType = Integer.valueOf(productFieldvalue + "").intValue();
				feedType = productFieldKeyNamePair.getName();
 			}

			createMainPanel();
			enableOK();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {

			ischeck();

		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		} else {
			// ===========shed action

			for (int i = 0; i < saveList.size(); i++) {
				Vector productLine = (Vector) saveList.get(i);
				Listbox shedField = (Listbox) productLine.get(17);

				if (source == shedField) {

					int shed_ID = 0;
					Label shedsizeLbl = (Label) productLine.get(18);
					Label minBirdLbl = (Label) productLine.get(19);
					Label maxBirdLbl = (Label) productLine.get(20);

					ListItem listitemLocator = shedField.getSelectedItem();
					Object locatorFieldvalue = null;
					KeyNamePair locatorFieldKeyNamePair = null;
					if (listitemLocator != null) {
						locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
						locatorFieldvalue = locatorFieldKeyNamePair.getKey();
						shed_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
					}

					shedsizeLbl.setValue("");
					minBirdLbl.setValue("");
					maxBirdLbl.setValue("");

					if (shed_ID > 0) {
						BigDecimal farmsize = (BigDecimal) shedsizeData.get(shed_ID);
						if (farmsize == null)
							farmsize = Env.ZERO;
						BigDecimal min_birdQty = farmsize.divide(maxRange, 10, BigDecimal.ROUND_HALF_EVEN).setScale(0,
								BigDecimal.ROUND_HALF_EVEN);
						BigDecimal max_birdQty = farmsize.divide(minRange, 10, BigDecimal.ROUND_HALF_EVEN).setScale(0,
								BigDecimal.ROUND_HALF_EVEN);

						shedsizeLbl.setValue("" + farmsize);
						minBirdLbl.setValue("" + min_birdQty + "-" + max_birdQty);
						// maxBirdLbl.setValue(""+max_birdQty);

					}
				}
			}
		}
	} // actionPerformed

	private void ischeck() {

		try {

			if (AD_Org_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Select organization");
				isEntered = false;// 29 July 09
				return;
			}

			Timestamp DateTrx = (Timestamp) dateFromField.getValue();
			if (DateTrx == null) {
				FDialog.error(m_WindowNo, form, "Error", "Select Requisition date");
				isEntered = false;// 29 July 09
				return;
			}

			if (feedType  == null) {
				FDialog.error(m_WindowNo, form, "Error", "Select Feed Type");
				isEntered = false;// 29 July 09
				return;
			}

			String givenMovementList_msg = "";
			givenMovementList_msg = givenMovementList_msg + "" + "<table border='1'>" + "<tr>"
					+ "<td BGCOLOR='#E6F4F7' > Farmer </td>" + "<td BGCOLOR='#E6F4F7' > Batch </td>"
					+ "<td BGCOLOR='#E6F4F7' > Bird Age </td>" + "<td BGCOLOR='#E6F4F7' > No. Of Birds </td>";
			if (feedType.toLowerCase().contains("finisher")) {
				givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#E6F4F7' > Rearing Period </td>";
			}
			givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#E6F4F7' > Feed Qty </td>" + "</tr>";

			boolean isAtLeastOneSelected = false;
			for (int i = 0; i < productList.size(); i++) {
				if (isSelectionSelected(m_selectionList.get(i))) {
					isAtLeastOneSelected = true;
					Vector productLine = (Vector) productList.get(i);
					int batch_ID = Integer.valueOf(productLine.get(0) + "").intValue();
					String farmer = "" + productLine.get(1);
					String batch = "" + productLine.get(2);
					String prodcode = "" + productLine.get(3);
					WNumberEditor birdageBox = (WNumberEditor) productLine.get(4);
					WNumberEditor qtyonhandBox = (WNumberEditor) productLine.get(5);
					WNumberEditor mortalityqtyBox = (WNumberEditor) productLine.get(6);
					WNumberEditor daysBox = (WNumberEditor) productLine.get(7);
					WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(12);

					BigDecimal requestBirdQty = (BigDecimal) qtyonhandBox.getValue();
					if (requestBirdQty == null)
						requestBirdQty = Env.ZERO;

					int days = ((BigDecimal) daysBox.getValue()).intValue();

					BigDecimal feedQty = (BigDecimal) feedQtyBox.getValue();
					if (feedQty == null)
						feedQty = Env.ZERO;

					if (feedQty == null || feedQty.compareTo(Env.ZERO) != 1) {
						FDialog.error(m_WindowNo, form, "Error", "Feed Qty not found." + farmer);
						isEntered = false;// 29 July 09
						return;
					}
					//
					X_M_Batch batch1 = new X_M_Batch(Env.getCtx(), batch_ID, null);

					if (feedType.toLowerCase().contains("finisher")) {

						if (days <= 0) {
							FDialog.error(m_WindowNo, form, "Error", "Rearing Period not found for " + farmer);
							isEntered = false;// 29 July 09
							return;
						}

						/*
						 * if(batch1.isFinisherFeed()) { FDialog.error(m_WindowNo, form, "Error",
						 * "Finisher Feed request already done." +farmer); isEntered = false;// 29 July
						 * 09 return; }
						 */

						// =============check already requested qty
						WNumberEditor reqfeedQtyBox = (WNumberEditor) productLine.get(8);
						BigDecimal reqfeedQty = (BigDecimal) reqfeedQtyBox.getValue();
						if (reqfeedQty == null)
							reqfeedQty = Env.ZERO;

						BigDecimal alreadysentQty = getAlreadyRequestedQty(batch_ID);
						if (alreadysentQty == null)
							alreadysentQty = Env.ZERO;

						BigDecimal finalFeedQty = reqfeedQty.subtract(alreadysentQty);
						if (finalFeedQty == null)
							finalFeedQty = Env.ZERO;

						if (finalFeedQty.compareTo(feedQty) != 0) {
							FDialog.error(m_WindowNo, form, "Error", "Finisher Request qty mismatched for" + farmer
									+ "<br> Required feed Qty: " + reqfeedQty + "<br> Sent feed Qty: " + alreadysentQty
									+ "<br> Final feed Qty: " + finalFeedQty + "<br> Request feed Qty: " + feedQty);
							isEntered = false;
							return;
						}
						// end

					} else if (feedType.toLowerCase().contains("starter")) { // @12jul2026@
						if (batch1.isStarterFeed()) {
							//FDialog.error(m_WindowNo, form, "Error", "Starter Feed request already done." + farmer);
							//isEntered = false;// 29 July 09
							//return;
						}
					} else {
						if (batch1.isGrowerFeed()) {
							//FDialog.error(m_WindowNo, form, "Error", "Grower Feed request already done." + farmer);
							//isEntered = false;// 29 July 09
							//return;
						}
					}

					givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#E6F4F7' > " + farmer
							+ " </td>" + "<td BGCOLOR='#E6F4F7' > " + batch + " </td>" + "<td BGCOLOR='#E6F4F7' > "
							+ ((BigDecimal) birdageBox.getValue()).intValue() + " </td>" + "<td BGCOLOR='#E6F4F7' > "
							+ requestBirdQty + " </td>";

					if (feedType.toLowerCase().contains("finisher")) {
						givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#E6F4F7' > " + days + " </td>";
					}
					givenMovementList_msg = givenMovementList_msg + "<td BGCOLOR='#E6F4F7' > " + feedQty + " </td>"
							+ "</tr>";
				}
			}

			if (!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				isEntered = false;// 29 July 09
				return;
			}
			givenMovementList_msg = givenMovementList_msg + "</table>";
			givenMovementList_msg = givenMovementList_msg + "<table>"; // 19 Nov 09

			//@14jul2026@ resolved from T_CBFFeedSchedule, no hardcoded product codes
			String phaseNotFoundMsg = null;
			if (feedType.toLowerCase().contains("grower") && feedScheduleMethod.getProductIDsByName(get_TrxName(), GROWER_NAME_LIKE, null).isEmpty()) {
				phaseNotFoundMsg = "Grower Product not found in Feed Schedule";
			} else if (feedType.toLowerCase().contains("finisher") && feedScheduleMethod.getProductIDsByName(get_TrxName(), FINISHER_NAME_LIKE, null).isEmpty()) {
				phaseNotFoundMsg = "Finisher Product not found in Feed Schedule";
			} else if (feedType.toLowerCase().contains("starter") && !feedType.toLowerCase().contains("pre-starter") 
					 && feedScheduleMethod.getProductIDsByName(get_TrxName(), STARTER_NAME_LIKE, STARTER_EXCLUDE_LIKE).isEmpty()) {
				phaseNotFoundMsg = "Starter Product not found in Feed Schedule";
			}
			if (phaseNotFoundMsg != null) {
				FDialog.error(m_WindowNo, form, "Error", phaseNotFoundMsg);
				isEntered = false;
				return;
			}

			ad_warehouse_id = getFarmerWH(AD_Org_ID);
			if (ad_warehouse_id <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "Warehouse Not found");
				isEntered = false;
				return;
			}

			try {
				FDialog.ask(m_WindowNo, form, "Confirm Batch\n " + givenMovementList_msg, new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {

							try {
								cmd_save();
							} catch (Exception e) {
								e.printStackTrace();
							}

							isEntered = false;// 29 July 09
						} else {
							isEntered = false;// 29 July 09
							return;
						}
						if (isSave) {
							if (info != null && !info.equals("")) {
								try {
									SessionManager.getAppDesktop().closeActiveWindow();
								} catch (Exception e3) {
									System.out.println("Active Desktop closing exception e3:::" + e3.getMessage());
								}
								if (info.contains("Error")) {
									FDialog.error(m_WindowNo, form, "Error", info);
								} else {
									FDialog.info(m_WindowNo, form, info);

								}
							}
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

	private BigDecimal getAlreadyRequestedQty(int batch_ID) {

		BigDecimal qty = Env.ZERO;

		String sql = " select  sum(coalesce (case when tr2.isActive ='Y' then tr2.movementqty else 0 end,0)) movementqty \n"
				+ "	from 	\n" + "		t_requisition tr \n"
				+ "		join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)\n"
				+ "		join m_product mp on (mp.m_product_id = tr2.m_product_id)\n"
				+ "		join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)\n"
				+ "	where \n" + "		tr.m_batch_id = " + batch_ID + "\n"
				+ "		and mp.name like '%Finisher%' and mp.isactive ='Y' "
				// + " and tr2.isActive ='Y' \n"
				+ "		and mpc.m_product_category_parent_id =1000001\n"
				+ " 	and tr.docstatus in ('DR','CO') 				" + "	";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				qty = rs.getBigDecimal(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return qty;
	}

	/**
	 * Enable/disable OK on selection
	 * 
	 */
	private void enableOK() {
		// Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();

		Object locatorFieldvalue = null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null) {
			locatorFieldKeyNamePair = (KeyNamePair) listitem.getValue();
			locatorFieldvalue = locatorFieldKeyNamePair.getKey();
		}

		if ((orgFieldValue != null && orgFieldValue.toString().length() > 0)) {
			OK = true;
		} else {
			OK = false;
		}
		confirmPanel.setEnabled("Ok", OK);
	}

	/**
	 * Enable/disable qty based on selection
	 * 
	 * @param source JCheckBox or JRadioButton
	 */

	private void cmd_selection(Object source) {
		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				Vector productLine = (Vector) productList.get(i);
				WNumberEditor daysBox = (WNumberEditor) productLine.get(7);
				daysBox.setReadWrite(selected);
				return;
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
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
	} // isSelected

	/**************************************************************************
	 * Save Selection
	 * 
	 * @return true if saved
	 * @throws Exception
	 */

	// private boolean isSave=false;
	private void cmd_save() throws Exception {
		save_Sales();
	} // cmd_save

	String givenMovementList_msg = "";

	private void save_Sales() throws Exception {
		// get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		// get dated timestamp
		Timestamp DateTrx = (Timestamp) dateFromField.getValue();
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		// Organization
		Object orgFieldvalue = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf(orgFieldvalue + "").intValue();

		// Description
		isSaveAll = true;
		// for all product lines

		String requisitionData = "";
		int T_requisition_ID = 0;

		givenMovementList_msg = "";
		givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
				+ "<td BGCOLOR='#E6F4F7' > Farmer </td>" + "<td BGCOLOR='#E6F4F7' > Batch </td>"
				+ "<td BGCOLOR='#E6F4F7' > Requisition No </td>" + "</tr>";

		for (int i = 0; i < productList.size(); i++) {
			if (isSelectionSelected(m_selectionList.get(i))) {
				Vector productLine = (Vector) productList.get(i);
				int batch_ID = Integer.valueOf(productLine.get(0) + "").intValue();
				String farmer = "" + productLine.get(1);
				String batch = "" + productLine.get(2);
				String prodcode = "" + productLine.get(3);
				WNumberEditor birdageBox = (WNumberEditor) productLine.get(4);
				WNumberEditor qtyonhandBox = (WNumberEditor) productLine.get(5);
				WNumberEditor mortalityqtyBox = (WNumberEditor) productLine.get(6);
				WNumberEditor daysBox = (WNumberEditor) productLine.get(7);
				WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(12);

				BigDecimal requestBirdQty = (BigDecimal) qtyonhandBox.getValue();
				if (requestBirdQty == null)
					requestBirdQty = Env.ZERO;

				int days = ((BigDecimal) daysBox.getValue()).intValue();

				BigDecimal feedQty = (BigDecimal) feedQtyBox.getValue();
				if (feedQty == null)
					feedQty = Env.ZERO;

				if (feedQty == null || feedQty.compareTo(Env.ZERO) != 1) {
					FDialog.error(m_WindowNo, form, "Error", "Feed Qty not found." + farmer);
					isEntered = false;// 29 July 09
					return;
				}
				//
				X_M_Batch batch1 = new X_M_Batch(Env.getCtx(), batch_ID, null);

				if (feedType.toLowerCase().contains("finisher")) {

					if (days <= 0) {
						FDialog.error(m_WindowNo, form, "Error", "Rearing Period not found for " + farmer);
						isEntered = false;// 29 July 09
						return;
					}

					/*
					 * if(batch1.isFinisherFeed()) { FDialog.error(m_WindowNo, form, "Error",
					 * "Finisher Feed request already done." +farmer); isEntered = false;// 29 July
					 * 09 return; }
					 */

					// =============check already requested qty
					WNumberEditor reqfeedQtyBox = (WNumberEditor) productLine.get(8);
					BigDecimal reqfeedQty = (BigDecimal) reqfeedQtyBox.getValue();
					if (reqfeedQty == null)
						reqfeedQty = Env.ZERO;

					BigDecimal alreadysentQty = getAlreadyRequestedQty(batch_ID);
					if (alreadysentQty == null)
						alreadysentQty = Env.ZERO;

					BigDecimal finalFeedQty = reqfeedQty.subtract(alreadysentQty);
					if (finalFeedQty == null)
						finalFeedQty = Env.ZERO;

					if (finalFeedQty.compareTo(feedQty) != 0) {
						FDialog.error(m_WindowNo, form, "Error",
								"Finisher Request qty mismatched for" + farmer + "<br> Required feed Qty: " + reqfeedQty
										+ "<br> Sent feed Qty: " + alreadysentQty + "<br> Final feed Qty: "
										+ finalFeedQty + "<br> Request feed Qty: " + feedQty);
						isEntered = false;
						return;
					}
					// end

				} else if (feedType.toLowerCase().contains("starter") ) { // @12jul2026@
					if (batch1.isStarterFeed()) {
						//FDialog.error(m_WindowNo, form, "Error", "Starter Feed request already done." + farmer);
						//isEntered = false;// 29 July 09
						//return;
					}
				} else {
					if (batch1.isGrowerFeed()) {
						//FDialog.error(m_WindowNo, form, "Error", "Grower Feed request already done." + farmer);
						//isEntered = false;// 29 July 09
						//return;
					}
				}

			}
		}

		//
		BigDecimal finalFeedQty = Env.ZERO;
		//
		try {

			trx = null;
			trx = Trx.get(Trx.createTrxName("CBFFeedReq"), true);
			System.out.println("WCBFFeedReq.java=====trx.getTrxName()::" + get_TrxName());
			System.out.println("IsTransaction Active: " + trx.isActive());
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

				for (int i = 0; i < productList.size() && isSaveAll; i++) {
					if (isSelectionSelected(m_selectionList.get(i))) {
						
						finalFeedQty = Env.ZERO;
						
						Vector productLine = (Vector) productList.get(i);
						int batch_ID = Integer.valueOf(productLine.get(0) + "").intValue();
						X_M_Batch batch = new X_M_Batch(Env.getCtx(), batch_ID, get_TrxName());
						String farmer = "" + productLine.get(1);
						WNumberEditor birdageBox = (WNumberEditor) productLine.get(4);
						WNumberEditor qtyonhandBox = (WNumberEditor) productLine.get(5);
						WNumberEditor mortalityqtyBox = (WNumberEditor) productLine.get(6);
						WNumberEditor daysBox = (WNumberEditor) productLine.get(7);
						WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(12);

						BigDecimal requestBirdQty = (BigDecimal) qtyonhandBox.getValue();
						if (requestBirdQty == null)
							requestBirdQty = Env.ZERO;

						int days = ((BigDecimal) daysBox.getValue()).intValue();
						
						int tillDay =  ((BigDecimal) productLine.get(13)).intValue(); 

						BigDecimal feedQty = (BigDecimal) feedQtyBox.getValue();
						if (feedQty == null)
							feedQty = Env.ZERO;
						
						//
						BigDecimal sentQty = Env.ZERO;
						WNumberEditor sentQtyBox = (WNumberEditor) productLine.get(11);
						if(sentQtyBox.getValue() != null)
							sentQty = (BigDecimal) sentQtyBox.getValue();
						if (sentQty == null)
							sentQty = Env.ZERO;
						//

						if (feedQty.compareTo(Env.ZERO) == 1) {

							X_T_Requisition requisition = new X_T_Requisition(Env.getCtx(), 0, get_TrxName());
							requisition.setDescription("Requisition for ContractFarm. From Growing/Finisher From");
							requisition.setMovementDate(DateTrx);
							requisition.setAD_Org_ID(AD_Org_ID);
							requisition.setM_Warehouse_ID(ad_warehouse_id);
							requisition.setRecord_Type("Requisition");
							requisition.setDocStatus(requisition.DOCSTATUS_Drafted);
							requisition.setProcessed(false);
							requisition.setM_Batch_ID(batch_ID);
							requisition.setPriorityRule("1"); /// PRIORITYRULE_Urgent
							requisition.setDateRequired(DateTrx);
							boolean isSaverequisition = requisition.save();
							if (!isSaverequisition) {
								info = info + "Requisition not saved";
								isSaveAll = false;
							} else {
								T_requisition_ID = requisition.get_ID();

								//@14jul2026@ resolved from that batch's own T_CBFFeedSchedule; one requisition line per matched product
								int scheduleID = getScheduleIDForBatch(batch_ID);
								java.util.List<CBFFeedScheduleQty.BatchOpeningFeedLine> feedLines;
								if (feedType.toLowerCase().contains("grower")) {
									feedLines = getGrowerFeedLines(requestBirdQty, tillDay, scheduleID);
								} else if (feedType.toLowerCase().contains("starter") ) {
									feedLines = getStarterFeedLines(requestBirdQty, tillDay, scheduleID);
								} else {
									feedLines = getFinisherFeedLines(requestBirdQty, days, scheduleID);
								}

								
								
								boolean isSaverequisitionLine = false;
								for (CBFFeedScheduleQty.BatchOpeningFeedLine feedLine : feedLines) {
									finalFeedQty = feedLine.qty.subtract(sentQty); // as general product save in requisition , no chance of duplicate product ID 
									if (finalFeedQty.compareTo(Env.ZERO) == 1) {
										isSaverequisitionLine = createRequisitionLine(feedLine.productID, finalFeedQty,
												T_requisition_ID);
										if (!isSaverequisitionLine) {
											isSaveAll = false;
											info = info + "RequisitionLine not saved." + farmer;
										}
									}
								}
								//
								if (feedType.toLowerCase().contains("grower")) {
									batch.setIsGrowerFeed(true);
								} else if (feedType.toLowerCase().contains("starter") ) { // @12jul2026@
									batch.setIsStarterFeed(true);
								} else {
									batch.setIsFinisherFeed(true);
									batch.setDay(days);
								}

								if (!batch.save()) {
									isSaveAll = false;
									info = info + "Batch not saved." + farmer;
								}

								givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td BGCOLOR='#E6F4F7' > "
										+ farmer + " </td>" + "<td BGCOLOR='#E6F4F7' > " + batch.getValue() + " </td>"
										+ "<td BGCOLOR='#E6F4F7' > " + requisition.getDocumentNo() + " </td>" + "</tr>";

							}
						}
					}
				}

				givenMovementList_msg = givenMovementList_msg + "</table>";
				givenMovementList_msg = givenMovementList_msg + "<table>";

				if (isSaveAll) {
					trx.commit();// 01 July 10
					info = "";
					info = info + givenMovementList_msg;

				} else {
					isSave = false;
					isSaveAll = false;
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("Save point Exception:" + e1.getMessage());
						info = info + " Save point Exception:" + e1.getMessage();
					}
					System.out.println("Role backed ");
					info = info + "\n<font color=red>Error : Batch   Not Saved & Not Completed.</font>\n" + "";

				}
			} else // Tranasaction is not active
			{
				System.out.println("Error :Transaction " + get_TrxName() + " is unable to Active.Please try again.");
				isSave = false;
				isSaveAll = false;
				info = "<font color=red >Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again.</font>";
			}
		} catch (Exception e) {
			isSave = false;
			System.out.println("Intercompany bird sales Excep" + e.getMessage());
			info = info + "Intercompany bird sales Excep" + e.getMessage();
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			info = info + "\n<font color=red >Error: Batch  Not Saved & Not Completed.</font>\n" + "";

		} // catch end
		finally {
			if (trx != null) {
				trx.close();
			}
			trx = null; // 22 Feb 11
		}
		isSave = true;
	}

	private boolean createRequisitionLine(int product_ID, BigDecimal feedQty, int T_Requisition_ID) {

		boolean isRecSave = true;
		//
		X_T_RequisitionLine requisitionLine = new X_T_RequisitionLine(Env.getCtx(), 0, get_TrxName());
		requisitionLine.setT_Requisition_ID(T_Requisition_ID);
		requisitionLine.setM_Product_ID(product_ID);
		requisitionLine.setMovementQty(feedQty);
		requisitionLine.setAD_Org_ID(AD_Org_ID);
		requisitionLine.setProcessed(false);
		requisitionLine.setTransferQty(Env.ZERO);
		requisitionLine.setDescription("From Create Batch");
		boolean isSaverequisitionLine = requisitionLine.save();
		if (!isSaverequisitionLine) {
			isRecSave = false;
		}
		return isRecSave;
	}

	/**************************************************************************
	 * Property Listener
	 * 
	 * @param e event
	 */
	public void valueChange(ValueChangeEvent e) {

		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

		if (((String) name).equals("AD_Org_ID")) {

			if (value == null) {
				AD_Org_ID = 0;
			} else {
				if (value != "") {
					AD_Org_ID = Integer.parseInt(("" + value));
				} else {
					AD_Org_ID = 0;
				}
			}
			int StatusID = getStatusID();
			BranchField.setValue("");
			createMainPanel();
			enableOK();
		}

		if (name.equals("C_BPartner_ID")) {

		}

		for (int i = 0; i < productList.size(); i++) {
			Vector productLine = (Vector) productList.get(i);
			WNumberEditor daysBox = (WNumberEditor) productLine.get(7);

			if (source == daysBox) {

				int days = 0;

				if (daysBox.getValue() != null)
					days = ((BigDecimal) daysBox.getValue()).intValue();

				int old_days = (Integer) rearingList.get(i);
				/*
				 * if(days > 29 && days <= 35) {
				 * 
				 * }else { daysBox.setValue(""+old_days); FDialog.error(m_WindowNo, form,
				 * "Error", "Rearing period should be between 30 to 35. "); return; }
				 */
				if (days > 35) {
					daysBox.setValue("" + old_days);
					updateFinisherFeeddata(old_days, productLine);
					FDialog.error(m_WindowNo, form, "Error", "Rearing period should not greater than  35. ");
					return;
				}

				WNumberEditor qtyonhandBox = (WNumberEditor) productLine.get(5);
				BigDecimal requestBirdQty = (BigDecimal) qtyonhandBox.getValue();
				if (requestBirdQty == null)
					requestBirdQty = Env.ZERO;

				int batch_ID = Integer.valueOf(productLine.get(0) + "").intValue(); //@14jul2026@
				BigDecimal Feed_Qty = getFinisherFeedQty(requestBirdQty, days, getScheduleIDForBatch(batch_ID));
				if (Feed_Qty == null)
					Feed_Qty = Env.ZERO;

				WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(12);
				WNumberEditor reqfeedQtyBox = (WNumberEditor) productLine.get(8);
				// feedQtyBox.setValue(Feed_Qty);
				reqfeedQtyBox.setValue(Feed_Qty);
				WNumberEditor sentQtyBox = (WNumberEditor) productLine.get(11);
				BigDecimal sentQty = (BigDecimal) sentQtyBox.getValue();
				if (sentQty == null)
					sentQty = Env.ZERO;
				BigDecimal finalFeedQty = Feed_Qty.subtract(sentQty);
				feedQtyBox.setValue(finalFeedQty);
			}
		}

	} // vetoableChange

	private void updateFinisherFeeddata(int days, Vector productLine) {

		WNumberEditor qtyonhandBox = (WNumberEditor) productLine.get(5);
		BigDecimal requestBirdQty = (BigDecimal) qtyonhandBox.getValue();
		if (requestBirdQty == null)
			requestBirdQty = Env.ZERO;

		int batch_ID = Integer.valueOf(productLine.get(0) + "").intValue(); //@14jul2026@
		BigDecimal Feed_Qty = getFinisherFeedQty(requestBirdQty, days, getScheduleIDForBatch(batch_ID));
		if (Feed_Qty == null)
			Feed_Qty = Env.ZERO;

		WNumberEditor feedQtyBox = (WNumberEditor) productLine.get(12);
		WNumberEditor reqfeedQtyBox = (WNumberEditor) productLine.get(8);
		// feedQtyBox.setValue(Feed_Qty);
		reqfeedQtyBox.setValue(Feed_Qty);
		WNumberEditor sentQtyBox = (WNumberEditor) productLine.get(11);
		BigDecimal sentQty = (BigDecimal) sentQtyBox.getValue();
		if (sentQty == null)
			sentQty = Env.ZERO;
		BigDecimal finalFeedQty = Feed_Qty.subtract(sentQty);
		feedQtyBox.setValue(finalFeedQty);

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
	 * @date 17 Aug 09
	 */
	public String getDescription() {
		return description;
	}

	/*
	 * @date 17 Aug 09
	 */
	public void setDescription(String desc) {
		description = desc;
	}

	/*
	 * Muntasim 21 Dec 09
	 * 
	 */
	public void clearSelection() {
		// 21 March 10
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
	 * @param trxName transaction
	 */
	private String m_trxName = null;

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
		// ================= SameGrandParent

	private int getFarmerWH(int org_ID) {

		int rec_ID = 0;
		String sql = " select \n" + "		mw.m_warehouse_id \n" + "	from \n" + "		m_warehouse mw\n"
				+ "		join m_locator ml on (ml.m_warehouse_id= mw.m_warehouse_id)\n" + "	where \n"
				+ "		mw.ad_org_id =" + org_ID + "\n" + "		and ml.value like '%FarmerStore%'";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				rec_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return rec_ID;
	}

	private int getProductID(String cbf_chickCode) {

		int rec_ID = 0;
		String sql = " select \n" + "		m_product_ID \n" + "	from \n" + "		m_product \n" + "	where \n"
				+ "		isactive ='Y' " + "		and value like '" + cbf_chickCode + "'";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				rec_ID = rs.getInt(1);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return rec_ID;
	}

	private ArrayList getFarmerData() {

		ArrayList data = new ArrayList();

		String sql = "";

		if (feedType.toLowerCase().contains("grower") ) {
			sql = "select \n"
					+ "		mb.m_batch_id , cb.value||'_' ||cb.name farmer, mb.value batch, mp.value prodCode\n"
					+ " ,DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp)   birdAge "
					+ " , mb2.qtyonhand \n"
					+ "		, coalesce (mb2.mortalityqty ,0) mortalityqty, coalesce(mb.day,0) days \n"
					+ " , coalesce (mb2.movementqty ,0) movementqty " + ", 0 iftQty\n" 
 					+ "	, coalesce( (select sum(coalesce(tr2.movementqty,0)) \n" + "					from 	\n"
					+ "						t_requisition tr \n"
					+ "						join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)\n"
					+ "						join m_product mp on (mp.m_product_id = tr2.m_product_id)\n"
					+ "						join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)\n"
					+ "					where \n" + "						tr.m_batch_id = mb.m_batch_id\n"
					+ "						and lower(mp.name) like '"+GROWER_NAME_LIKE+"' and mp.isactive ='Y'\n"
					+ "						and mpc.m_product_category_parent_id =1000001\n"
					+ " 					and tr.docstatus in ('DR','CO') 				"
					+ "				),0) sentQty	" 
							+ "  , coalesce((select COALESCE(rul.EndDay,0) FROM T_FeedRequisitionRule rul  \n"
							+ " 			where  (DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp))   between  COALESCE(rul.StartDay,0) and (COALESCE(rul.EndDay,0)) \n"
							+ " 			AND rul.T_CBFFeedSchedule_ID = COALESCE(mb.T_CBFFeedSchedule_ID, (SELECT T_CBFFeedSchedule_ID FROM T_CBFFeedSchedule \n"
							+ " 			WHERE IsActive='Y' AND ValidFrom<=now()  ORDER BY ValidFrom DESC fetch first row only ))  order by COALESCE(rul.EndDay,0) desc  \n"
							+ " 			fetch first row only ),0) tillDaycalculation " 
					+ "	from \n"
					+ "		m_batch mb \n" + "		join c_bpartner cb on (cb.c_bpartner_id = mb.c_bpartner_id)\n"
					+ "		join m_batchline mb2 on (mb2.m_batch_id = mb.m_batch_id and mb2.moveproducttype ='Bird')\n"
					+ "		join m_product mp on (mp.m_product_id  = coalesce(mb2.last_producedproduct_id , mb2.m_product_id) )\n"
					+ "	where\n"
					+ " mb.isclosed ='N' and mb.isactive ='Y'\n" + "		and mb.ad_org_id  = " + AD_Org_ID + "\n"
					+ " 		and " + phaseDayRangeSql(GROWER_NAME_LIKE, null) + " "					
					+ " order by \n" + "			farmer, batch, birdage ";
		} else if (feedType.toLowerCase().contains("starter") ) { // @12jul2026@ Starter (11-20 day)

			sql = "select \n"
					+ "		mb.m_batch_id , cb.value||'_' ||cb.name farmer, mb.value batch, mp.value prodCode\n"
					+ " ,DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp)   birdAge "
					+ " , mb2.qtyonhand \n"
					+ "		, coalesce (mb2.mortalityqty ,0) mortalityqty, coalesce(mb.day,0) days \n"
					+ " , coalesce (mb2.movementqty ,0) movementqty " + ", 0 iftQty\n"
					+ "	, coalesce( (select sum(coalesce(tr2.movementqty,0)) \n" + "					from 	\n"
					+ "						t_requisition tr \n"
					+ "						join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)\n"
					+ "						join m_product mp on (mp.m_product_id = tr2.m_product_id)\n"
					+ "						join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)\n"
					+ "					where \n" + "						tr.m_batch_id = mb.m_batch_id\n"
					+ " 						AND lower(mp.Name) LIKE '" + STARTER_NAME_LIKE + "'"
					+ 							(STARTER_EXCLUDE_LIKE != null ? " AND lower(mp.Name) NOT LIKE '" + STARTER_EXCLUDE_LIKE + "'" : "")
					+ "  					and mp.isactive ='Y'\n"
					+ "						and mpc.m_product_category_parent_id =1000001\n"
					+ " 					and tr.docstatus in ('DR','CO') 				"
					+ "				),0) sentQty	" 
 					+ "  , coalesce((select COALESCE(rul.EndDay,0) FROM T_FeedRequisitionRule rul  \n"
					+ " 			where  (DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp))   between  COALESCE(rul.StartDay,0) and (COALESCE(rul.EndDay,0)) \n"
					+ " 			AND rul.T_CBFFeedSchedule_ID = COALESCE(mb.T_CBFFeedSchedule_ID, (SELECT T_CBFFeedSchedule_ID FROM T_CBFFeedSchedule \n"
					+ " 			WHERE IsActive='Y' AND ValidFrom<=now()  ORDER BY ValidFrom DESC fetch first row only ))  order by COALESCE(rul.EndDay,0) desc  \n"
					+ " 			fetch first row only ),0) tillDaycalculation " 
					+ "	from \n"
					+ "		m_batch mb \n" + "		join c_bpartner cb on (cb.c_bpartner_id = mb.c_bpartner_id)\n"
					+ "		join m_batchline mb2 on (mb2.m_batch_id = mb.m_batch_id and mb2.moveproducttype ='Bird')\n"
					+ "		join m_product mp on (mp.m_product_id  = coalesce(mb2.last_producedproduct_id , mb2.m_product_id) )\n"
					+ "	where\n"
					+ " mb.isclosed ='N' and mb.isactive ='Y'\n" + "		and mb.ad_org_id  = " + AD_Org_ID + "\n"
					+ " 		and " + phaseDayRangeSql(STARTER_NAME_LIKE, STARTER_EXCLUDE_LIKE) + " "				
					+ " order by \n" + "			farmer, batch, birdage ";
		} else if (feedType.toLowerCase().contains("finisher")) {

			sql = "select \n"
					+ "		mb.m_batch_id , cb.value||'_' ||cb.name farmer, mb.value batch, mp.value prodCode\n"
 					+ " ,DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp)   birdAge "
					+ " , mb2.qtyonhand \n"
					+ "		, coalesce (mb2.mortalityqty ,0) mortalityqty, coalesce(mb.day,0) days \n "
					+ " , coalesce (mb2.movementqty ,0) movementqty " + " , 0 iftQty\n"
					+ "	, coalesce( (select sum(coalesce(tr2.movementqty,0)) \n" + "					from 	\n"
					+ "						t_requisition tr \n"
					+ "						join t_requisitionline tr2 on (tr2.t_requisition_id = tr.t_requisition_id)\n"
					+ "						join m_product mp on (mp.m_product_id = tr2.m_product_id)\n"
					+ "						join m_product_category mpc on (mpc.m_product_category_id=mp.m_product_category_id)\n"
					+ "					where \n" + "						tr.m_batch_id = mb.m_batch_id\n"
					+ "						and lower(mp.name) like '"+FINISHER_NAME_LIKE+"' and mp.isactive ='Y'\n"
					+ "						and mpc.m_product_category_parent_id =1000001\n"
					+ " 					and tr.docstatus in ('DR','CO') 				"
					+ "				),0) sentQty	" 
					+ "  , coalesce((select COALESCE(rul.EndDay,0) FROM T_FeedRequisitionRule rul  \n"
					+ " 			where  (DATE_PART('day', now()::timestamp - mb2.movementdate::timestamp))   between  COALESCE(rul.StartDay,0) and (COALESCE(rul.EndDay,0)) \n"
					+ " 			AND rul.T_CBFFeedSchedule_ID = COALESCE(mb.T_CBFFeedSchedule_ID, (SELECT T_CBFFeedSchedule_ID FROM T_CBFFeedSchedule \n"
					+ " 			WHERE IsActive='Y' AND ValidFrom<=now()  ORDER BY ValidFrom DESC fetch first row only ))  order by COALESCE(rul.EndDay,0) desc  \n"
					+ " 			fetch first row only ),0) tillDaycalculation " 
					+ "	from \n" + "		m_batch mb \n"
					+ "		join c_bpartner cb on (cb.c_bpartner_id = mb.c_bpartner_id)\n"
					+ "		join m_batchline mb2 on (mb2.m_batch_id = mb.m_batch_id and mb2.moveproducttype ='Bird')\n"
					+ "		join m_product mp on (mp.m_product_id = coalesce(mb2.last_producedproduct_id , mb2.m_product_id) )\n"
					+ "	where\n"
 					+ " mb.isclosed ='N' and mb.isactive ='Y'\n" + "		and mb.ad_org_id  = " + AD_Org_ID + "\n"
 					+ " 		and " + phaseDayRangeSql(FINISHER_NAME_LIKE, null) + " "
					+ " order by \n" + "			farmer, batch, birdage ";

		}

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {

				WNumberEditor birdageBox = new WNumberEditor("birdageBox", false, false, false, DisplayType.Quantity,
						"birdageBox");
				birdageBox.setValue(rs.getBigDecimal(5));
				WNumberEditor qtyonhandBox = new WNumberEditor("qtyonhandBox", false, false, false,
						DisplayType.Quantity, "qtyonhandBox");
				qtyonhandBox.setValue(rs.getBigDecimal(6));
				WNumberEditor mortalityqtyBox = new WNumberEditor("mortalityqtyBox", false, false, false,
						DisplayType.Quantity, "mortalityqtyBox");
				mortalityqtyBox.setValue(rs.getBigDecimal(7));
				WNumberEditor daysBox = new WNumberEditor("daysBox", false, false, false, DisplayType.Quantity,
						"daysBox");
				daysBox.setValue(rs.getBigDecimal(8));
				WNumberEditor reqfeedQtyBox = new WNumberEditor("reqfeedQtyBox", false, false, false,
						DisplayType.Quantity, "reqfeedQtyBox");

				WNumberEditor moveQtyBox = new WNumberEditor("moveQtyBox", false, false, false, DisplayType.Quantity,
						"moveQtyBox");
				moveQtyBox.setValue(rs.getBigDecimal(9));

				WNumberEditor iftQtyBox = new WNumberEditor("iftQtyBox", false, false, false, DisplayType.Quantity,
						"iftQtyBox");

				WNumberEditor sentQtyBox = new WNumberEditor("sentQtyBox", false, false, false, DisplayType.Quantity,
						"sentQtyBox");
				sentQtyBox.setValue(rs.getBigDecimal(11));

				WNumberEditor feedQtyBox = new WNumberEditor("feedQtyBox", false, false, false, DisplayType.Quantity,
						"feedQtyBox"); // Starter/Grower/Finisher, resolved from T_CBFFeedSchedule

				Vector line = new Vector();
				line.add(rs.getInt(1)); // m_batch_id 0
				line.add(rs.getString(2)); // farmer 1
				line.add(rs.getString(3)); // batch 2
				line.add(rs.getString(4)); // prodcode 3
				line.add(birdageBox); // birdage 4
				line.add(qtyonhandBox); // qtyonhand 5
				line.add(mortalityqtyBox); // mortalityqty 6
				line.add(daysBox); // days 7
				line.add(reqfeedQtyBox); // feedQtyBox 8
				line.add(moveQtyBox); // moveQtyBox 9
				line.add(iftQtyBox); // iftQtyBox 10
				line.add(sentQtyBox); // sentQtyBox 11
				line.add(feedQtyBox); // feedQtyBox 12
				//
 				line.add(rs.getBigDecimal(12)); //tillDaycalculation 13 
				//
				data.add(line);
			}
		} // try
		catch (SQLException ex) {
			throw new DBException(ex);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return data;
	}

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

	// end

}