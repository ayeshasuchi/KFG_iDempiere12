package org.sysnova.webui.editor;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Vector;
import java.util.logging.Level;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Borderlayout;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Datebox;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAttribute;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MAttributeValue;
import org.compiere.model.MDocType;
import org.compiere.model.MLocator;
import org.compiere.model.MLot;
import org.compiere.model.MLotCtl;
import org.compiere.model.MProduct;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MSerNoCtl;
import org.compiere.model.X_M_MovementLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.DisplayType;

import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Center;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Menuitem;
import org.zkoss.zul.Menupopup;
import org.zkoss.zul.Radio;
import org.zkoss.zul.impl.InputElement;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;

public class WAddFishIssueProductDailyDataV2 extends Window implements EventListener, ValueChangeListener {
		
	ArrayList m_allissuelist = new ArrayList();
	private int m_WindowNo;
	private int m_orderId;
	private int m_M_Product_ID;
	private int production_id_h;
	private int m_WindowNoParent;
	private String day_h = "";
	private String flock_h = "";
	private int AD_Org_ID;
	private int M_Locator_ID;
	private int ad_warehouse_id;
	private ArrayList extraProductList = new ArrayList();
	private String task_h = "";
	private int AD_Column_ID = 1402;
	MLookup lookupProduct = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
	WSearchEditor productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
	Label avlqty = new Label();
	private int attribute_id = 0;
	private ArrayList issueprodList = new ArrayList();
	/** List of all extra issue products */
	private ArrayList prodLabelList = new ArrayList();
	/** List of all MO products quantities */
	private ArrayList issueqtyList = new ArrayList();
	/** List of issue products quantities */

	private ArrayList ProdQtyList = new ArrayList();
	// private ArrayList prodLabelList= new ArrayList();
	private ArrayList productIDList = new ArrayList();
	private ArrayList AttributeList = new ArrayList();
	/** List of attribute */
	private ArrayList AttributeValueList_h = new ArrayList();
	/** List of attribute value */
	private ArrayList AttributeidList_h = new ArrayList();
	/** List of attribute id */
	private String value_h = "";
	private HashMap<Integer, ArrayList> issueDataMap_h = new HashMap<Integer, ArrayList>();
	private String AttributeValue = "";
	private Borderlayout mainLayout = new Borderlayout();
	private Panel centerPanel = new Panel();
	private Grid centerLayout = new Grid();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private HashMap<Vector, ArrayList> EGG_IssueData_h = new HashMap<Vector, ArrayList>();
	/** Enter Product Attributes */
	private boolean m_productWindow = false;
	/** Change */
	private boolean m_changed = false;
	private CLogger log = CLogger.getCLogger(getClass());
	/** Row Counter */
	private int m_row = 0;
	/** List of Editors */
	private ArrayList<HtmlBasedComponent> m_editors = new ArrayList<HtmlBasedComponent>();
	/** Length of Instance value (40) */
	private static final int INSTANCE_VALUE_LENGTH = 40;

	private String m_columnName = null;
	
	private int  m_attr_ID = 0;
	
	private String m_type="";
	private int temp_ID =0;

	/**
	 * Layout
	 * 
	 * @throws Exception
	 */
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpEntryPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel entryPanel = new Panel();
	private Panel mainPanel = new Panel();
	private Panel southPanel = new Panel();
	Grid parameterLayout3 = new Grid();
	
	private Groupbox grpselectionEntryPanel = new Groupbox();
	Panel parameterPanel = new Panel();
	
	int selectm_M_Product_ID =0;
	
	private ArrayList selectextraProductList = new ArrayList();
	
	private Groupbox grpSelectexistingProd = new Groupbox();
	Panel productListexistingPanel = new Panel();
	Grid productexistingLayout = new Grid();
	Rows productexistingRows = productexistingLayout.newRows();
	Row productexistingRow = null;
	private boolean m_isMedicineStore = false;

	public WAddFishIssueProductDailyDataV2(int WindowNo, ArrayList extraProductList_h, int AD_Org_ID_h, int temp_ID_h,
			int ad_warehouse_id_h, int M_Product_ID, ArrayList allissuelist,boolean isMedicineStore) 
	{
		super();

		MProduct mproduct = new MProduct(Env.getCtx(), M_Product_ID, null);
		this.setTitle("Issue Product for " + mproduct.getValue() + "_" + mproduct.getName());
		this.setAttribute("modal", Boolean.TRUE);
		this.setBorder("normal");
		//this.setWidth("500px");
		//this.setHeight("300px");
		this.setSizable(true);

		log.config("stats");
		m_WindowNo = SessionManager.getAppDesktop().registerWindow(this);
		m_M_Product_ID = M_Product_ID;
		m_productWindow = true;
		m_WindowNoParent = WindowNo;
		extraProductList = extraProductList_h;
		// day_h=day;
		AD_Org_ID = AD_Org_ID_h;
		temp_ID = temp_ID_h;
		ad_warehouse_id = ad_warehouse_id_h;
		m_allissuelist = allissuelist;
		m_isMedicineStore = isMedicineStore;
 		 
		try {
			init();
		} catch (Exception ex) {
			log.log(Level.SEVERE, "VPAttributeDialog" + ex);
		}
		// Dynamic Init
		
		
		
		//if (!initAttributes()) {
			//dispose();
			//return;
		//}
		AEnv.showCenterScreen(this);
	} // VAddIssueProduct


	private void init() throws Exception {
		
		this.getChildren().clear();		
		
		this.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute; top:90%; left: 80%;overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.appendChild(grpSelectProd);
		this.appendChild(grpSelectexistingProd);

		confirmPanel.setVisible("Ok", true);
		confirmPanel.addActionListener(Events.ON_CLICK, this);
		
		this.setBorder("normal");
		this.setWidth("90%"); //11 feb
		this.setHeight("80%");
		this.setStyle("overflow:auto ");
		
		createselectionPanel();
		createMainPanel();
		existingIssuePanel();
		
	} // init

	private Listbox locatorField = new Listbox();
	private Label locatorLabel = new Label("Store");
	private Label productlbl = new Label(" Product ");
	private Listbox productField = new Listbox();
	private Label productuomlbl = new Label();
	private Label productavalQtylbl = new Label();
	private WNumberEditor issueQtyBox = new WNumberEditor();
	private Button addBtn = new Button("Add");
	
	private void createselectionPanel() {
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("80%");
		parameterPanel.appendChild(parameterLayout);
		
		Rows rows = null;
		Row row1 = null;
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("background-color:#FFF5EE");
		KeyNamePair[] locatorKeyNamePair = getLocators("" + ad_warehouse_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");

		for (int i = 0; i < locatorKeyNamePair.length; i++) {
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		//locatorField.setWidth("250px");
		ZKUpdateUtil.setHflex(locatorField, "true");
		locatorField.addEventListener(Events.ON_SELECT, this);
		row1.appendCellChild(locatorLabel, 1); //
		row1.appendCellChild(locatorField, 2);

		row1.appendCellChild(productlbl,1);
		row1.appendCellChild(productField,2);
		productField.setRows(1);
		productField.setMold("select");
		productField.setName("selection");
		
		KeyNamePair[] productKeyNamePair = getProductList(AD_Org_ID, M_Locator_ID);
		for (int i = 0; i < productKeyNamePair.length; i++)
		{
			productField.appendItem(productKeyNamePair[i].getName(), productKeyNamePair[i]);
		}
		
		ZKUpdateUtil.setHflex(productField, "true");
		productField.addEventListener(Events.ON_SELECT,this);

		Label t = new Label("UOM");
		row1.appendCellChild(t,1);
		row1.appendCellChild(productuomlbl,1);

		t = new Label("Available Qty");
		row1.appendCellChild(t,1);
		row1.appendCellChild(productavalQtylbl,2);
		
		t = new Label("Issue Qty");
		row1.appendCellChild(t,1);
		row1.appendCellChild(issueQtyBox.getComponent(),2);
		
		row1.appendCellChild(addBtn,1);	
		addBtn.addActionListener(this);
	}
	
	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;
	
	private void createMainPanel() {
		
		productListPanel.getChildren().clear();
		grpSelectProd.getChildren().clear();
  		grpSelectProd.setStyle("top:20%;height:40%;width:98%;position:absolute; overflow:auto");
						
		if (productRows != null) {
			productRows.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}
				
		productListPanel.setStyle("height:95%; width:100%; right:0.5%; overflow:auto");
		productListPanel.appendChild(productLayout);
		grpSelectProd.appendChild(productListPanel);
		
		productRow = productRows.newRow();
		productRow.setStyle("background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");
		Label l = new Label("Locator");
		l.setStyle("font-weight:bold");
		productRow.appendCellChild(l, 3);
		l = new Label("Product Code-Name:");
		l.setStyle("font-weight:bold");
		productRow.appendCellChild(l, 6);
		Label a1 = new Label("UOM:");
		a1.setStyle("font-weight:bold");
		productRow.appendCellChild(a1, 1);
		Label av = new Label("AvailQty:");
		av.setStyle("font-weight:bold");
		productRow.appendCellChild(av, 2);
		Label qty = new Label("IssueQty:");
		qty.setStyle("font-weight:bold");
		productRow.appendCellChild(qty, 2);

 		if (selectextraProductList != null && selectextraProductList.size() > 0) {
			for (int i = 0; i < selectextraProductList.size(); i++) {
				Vector productLine = (Vector) selectextraProductList.get(i);
				addDisplay(productLine);
			}
		}		
	}


	private void existingIssuePanel() {
		
		productListexistingPanel.getChildren().clear();
		grpSelectexistingProd.getChildren().clear();
 		grpSelectexistingProd.setStyle("top:60%;height:30%;width:98%;position:absolute; overflow:auto");

		if (productexistingRows != null) {
			productexistingRows.getChildren().clear();
		}
		if (productexistingRow != null) {
			productexistingRow.getChildren().clear();
		}
				
		productListexistingPanel.setStyle("height:95%; width:100%; right:0.5%; overflow:auto");
		productListexistingPanel.appendChild(productexistingLayout);
		grpSelectexistingProd.appendChild(productListexistingPanel);
		
		productexistingRow = productexistingRows.newRow();
		productexistingRow.setStyle("background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");
		
		Label l = new Label("Locator");
		l.setStyle("font-weight:bold");
		productexistingRow.appendCellChild(l, 3);		
		l = new Label("Product Code-Name:");
		l.setStyle("font-weight:bold");
		productexistingRow.appendCellChild(l, 6);
		Label a1 = new Label("UOM:");
		a1.setStyle("font-weight:bold");
		productexistingRow.appendCellChild(a1, 1);
		Label av = new Label("AvailQty:");
		av.setStyle("font-weight:bold");
		productexistingRow.appendCellChild(av, 2);
		Label qty = new Label("IssueQty:");
		qty.setStyle("font-weight:bold");
		productexistingRow.appendCellChild(qty, 2);

		if(temp_ID > 0) {
			for (int i = 0; i < extraProductList.size(); i++) {
				Vector productLine = (Vector) extraProductList.get(i);
				addDisplayExisting(productLine);
			}				
		}else {
			for (int i = 0; i < m_allissuelist.size(); i++) {
				Vector productLine = (Vector) m_allissuelist.get(i);
				addDisplayExisting(productLine);
			}
		}					
	}


	/**
	 * Dyanmic Init.
	 * 
	 * @return true if initialized
	 */
	Label UOMVal = new Label("");
	ArrayList productList = new ArrayList();

	
	public KeyNamePair[] getProductList(int AD_Org_ID, int M_Locator_ID) {
 
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = " select ms.M_Product_ID , mp.value||'_'||mp.name "
				+ " from m_storageonhand ms "
				+ " join m_product mp on (mp.m_product_ID = ms.M_product_ID) " 
				+ " where ms.m_locator_id = " + M_Locator_ID 
				+ " and ms.m_Product_id "
				+ " Not IN ( select m_Product_id from m_product where M_Product_Category_ID  in "
				+ " (select M_Product_Category_ID from M_Product_Category where M_Product_Category_parent_id "
				+ " in (select M_Product_Category_ID from M_Product_Category where name like 'Finished Goods' "
				+ " or name like 'Egg' Or name like 'Bird' or name like 'DOC'"
				+ " or name like 'Fish Parent'  or name like 'Fish Commercial'  "
				+ ")))"
				+ " Group by ms.M_Product_ID,mp.value||'_'||mp.name"
				+ "  having round(sum(qtyonhand),3)>0 "
				 ;
		
		return DB.getKeyNamePairs(sql,true);
	}

	private void addDisplay(Vector productLine) {

		productRow = productRows.newRow();
		
		int M_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
		int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
		MProduct m_Product = new MProduct(Env.getCtx(), M_Product_ID, null);
		BigDecimal Available_prodQty =  getAvailableQty(AD_Org_ID,loc_ID, M_Product_ID) ;
		
		MLocator loc = new MLocator(Env.getCtx(),loc_ID, null);
		Label l = new Label("" + loc.getValue() );
		productRow.appendCellChild(l, 3);
		
		l = new Label("" + m_Product.getValue() + "-" + m_Product.getName());
		productRow.appendCellChild(l, 6);
		
		l = new Label("" + m_Product.getC_UOM().getX12DE355());
		productRow.appendCellChild(l, 1);

		l = new Label("" + Available_prodQty);
		productRow.appendCellChild(l.rightAlign(), 2);

		WNumberEditor issueqtybox = (WNumberEditor) productLine.get(2);
		productRow.appendCellChild(issueqtybox.getComponent(), 2);
	}
	
	private void addDisplayExisting(Vector productLine) {

		productexistingRow = productexistingRows.newRow();
		
		int M_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
		int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
		MProduct m_Product = new MProduct(Env.getCtx(), M_Product_ID, null);
		BigDecimal Available_prodQty =  getAvailableQty(AD_Org_ID,loc_ID, M_Product_ID) ;
		
		MLocator loc = new MLocator(Env.getCtx(),loc_ID, null);
		Label l = new Label("" + loc.getValue() );
		productexistingRow.appendCellChild(l, 3);
		
		l = new Label("" + m_Product.getValue() + "-" + m_Product.getName());
		productexistingRow.appendCellChild(l, 6);
		
		l = new Label("" + m_Product.getC_UOM().getX12DE355());
		productexistingRow.appendCellChild(l, 1);

		l = new Label("" + Available_prodQty);
		productexistingRow.appendCellChild(l.rightAlign(), 2);

		WNumberEditor issueqtybox = (WNumberEditor) productLine.get(2);
		productexistingRow.appendCellChild(issueqtybox.getComponent(), 2);
		issueqtybox.setReadWrite(false);
	}

	/**
	 * dispose
	 */
	public void dispose() {
		UOMVal.setValue("");
		Env.clearWinContext(m_WindowNo);
		this.detach();
	} // dispose

	private BigDecimal getQuantity(int prod, int attribute_id, int aD_Org_ID, int m_Locator_ID) {
		BigDecimal quantity = Env.ZERO;

		String sql = " select coalesce(sum(coalesce( " + " qtyonhand ,0)),0) AS avlQty " + " from m_storageonhand "
				+ " where m_product_id = " + prod + " and m_locator_id = " + m_Locator_ID + " and ad_org_id ="
				+ aD_Org_ID + "  " + " and qtyonhand>0  and" + " m_attributesetinstance_id=" + attribute_id
				+ " group by m_attributesetinstance_id ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				quantity = rs.getBigDecimal(1);
			}
		} catch (Exception e) {
			System.out.println("sql Exception " + e.getMessage());
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return quantity;
	}

	/**
	 * Find attribute instances
	 * 
	 * @param m_product_id
	 * @param ad_org_id
	 * @param m_warehouse_id
	 * @param m_locator_id
	 * @return
	 */
	private KeyNamePair[] getAttribute(int m_product_id, int ad_org_id, int m_warehouse_id, int m_locator_id) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "select m.m_attributesetinstance_id, m.description " + " from m_attributesetinstance m "
				+ " join m_storageonhand s on (m.m_attributesetinstance_id = s.m_attributesetinstance_id) "
				+ "  where s.m_product_id=" + m_product_id + "  and s.m_locator_id=" + m_locator_id
				+ " and s.ad_client_id=" + AD_Client_ID + " and s.ad_org_id=" + ad_org_id
				+ " and s.qtyonhand>0 order by s.qtyonhand desc";

		System.out.println("sql" + sql);
		boolean optional = true;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		if (optional) {
			list.add(new KeyNamePair(-1, ""));
		}
		try {
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(new KeyNamePair(rs.getInt(1), rs.getString(2)));
			}
		} catch (Exception e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		KeyNamePair[] retValue = new KeyNamePair[list.size()];
		list.toArray(retValue);
		return retValue;
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();

		if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			for (int ii = 0; ii < selectextraProductList.size(); ii++) {
				Vector productLine = (Vector) selectextraProductList.get(ii);
				int selectM_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
				int selectloc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
				int selectmainProd_ID = Integer.valueOf(productLine.get(0) + "").intValue();
				WNumberEditor selectissueqtybox = (WNumberEditor) productLine.get(2);
				
				boolean isfound = false;
				for (int i = 0; i < extraProductList.size(); i++) {
					Vector productLine1 = (Vector) extraProductList.get(i);
					int existM_Product_ID = Integer.valueOf(productLine1.get(1) + "").intValue();
					int existloc_ID = Integer.valueOf(productLine1.get(4) + "").intValue();
					int existmainProd_ID = Integer.valueOf(productLine1.get(0) + "").intValue();
					
					if( existM_Product_ID == selectM_Product_ID && existloc_ID == selectloc_ID && existmainProd_ID == selectmainProd_ID ) {
						WNumberEditor issueqtybox = (WNumberEditor) productLine1.get(2);
						issueqtybox.setValue(""+((BigDecimal) issueqtybox.getValue()).add((BigDecimal) selectissueqtybox.getValue()));
						isfound= true;
						break;
					}				
				}
				
				if(!isfound) {
					extraProductList.add(productLine);
				}
			}

			dispose();
		} else if (source instanceof Textbox) {
			if (issueqtyList.contains(source)) {
				int loc = issueqtyList.indexOf(source);
				BigDecimal issueAvailQty = (BigDecimal) ProdQtyList.get(loc);
				int m_product_id = (Integer) productIDList.get(loc);
				MProduct mproduct = new MProduct(Env.getCtx(), m_product_id, null);
				Textbox issueqty = (Textbox) issueqtyList.get(loc);
				try {
					BigDecimal B = new BigDecimal(issueqty.getValue());
				} catch (Exception e2) {
					FDialog.error(m_WindowNo, this, "FillMandatory", "Issue quantity Should be Positive Number. "
							+ "<br>Product: " + mproduct.getValue() + "-" + mproduct.getName());
					issueqty.setValue("" + Env.ZERO);
					return;
				}
				BigDecimal issueQty = new BigDecimal(issueqty.getValue());
				if (issueQty.signum() == 1) {
					if (issueQty.compareTo(issueAvailQty) == 1) {
						FDialog.error(m_WindowNo, this, "FillMandatory",
								"Issue quantity should not greater than available quantity" + "<br>Product: "
										+ mproduct.getValue() + "-" + mproduct.getName());
						issueqty.setValue("" + Env.ZERO);
						return;
					}

				} else {
					if (issueQty.signum() == -1) {
						FDialog.error(m_WindowNo, this, "FillMandatory", "Issue quantity should not greater than Zero"
								+ "<br>Product: " + mproduct.getValue() + "-" + mproduct.getName());
						issueqty.setValue("" + Env.ZERO);
						return;
					}
				}

			}
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			dispose();
		}
		else if (source == addBtn) {
			
			if(selectm_M_Product_ID <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Issue product not found");
				return;
			}
			
			/*
			for (int i = 0; i < extraProductList.size(); i++) {
				Vector productLine = (Vector) extraProductList.get(i);
				int M_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
				int loc_ID = Integer.valueOf(productLine.get(4) + "").intValue();
				
				if( M_Product_ID == selectm_M_Product_ID && M_Locator_ID == loc_ID ) {
					FDialog.error(m_WindowNo, this, "FillMandatory", "Issue product already exists");
					return;
				}				
			}
			*/
			
			if(issueQtyBox.getValue() == null) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Issue qty not found");
				return;
			}
			
			BigDecimal issueQty = (BigDecimal) issueQtyBox.getValue();
			if(issueQty.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Issue qty not found");
				return;
			}
			
			BigDecimal avalQty =  getAvailableQty(AD_Org_ID,M_Locator_ID, selectm_M_Product_ID) ;
			if(issueQty.compareTo(avalQty) > 0) {
				FDialog.error(m_WindowNo, this, "FillMandatory", "Issue qty greater than available qty");
				return;
			}
			
			WNumberEditor prodissueQtyBox = new WNumberEditor();
			prodissueQtyBox.setValue(issueQty);
			Checkbox dl = new Checkbox();

			Vector<Object> line = new Vector<Object>();
			line.add(m_M_Product_ID); // finished product 0
			line.add(selectm_M_Product_ID); // issue product 1
			line.add(prodissueQtyBox); //2
			line.add(dl); //3
			line.add(M_Locator_ID); //4
			line.add(temp_ID); //5
			line.add(0); //6
			selectextraProductList.add(line);
			
			createMainPanel();
			
			issueQtyBox.setValue(null);
			selectm_M_Product_ID =0;
			productField.setValue(null);
			productavalQtylbl.setValue("");		
			
		}
		else if (source == locatorField) {
			M_Locator_ID =0;
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				M_Locator_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			productField.removeAllItems();
			selectm_M_Product_ID =0;
			KeyNamePair[] productKeyNamePair = getProductList(AD_Org_ID, M_Locator_ID);
			for (int i = 0; i < productKeyNamePair.length; i++)
			{
				productField.appendItem(productKeyNamePair[i].getName(), productKeyNamePair[i]);
			}
		}
		else if (source == productField) {
			selectm_M_Product_ID =0;
			ListItem listitemLocator = productField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				selectm_M_Product_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
			}
			
			if(selectm_M_Product_ID > 0) {
				MProduct p_product = new MProduct(Env.getCtx(), selectm_M_Product_ID, null);				
				BigDecimal avalQty =  getAvailableQty(AD_Org_ID,M_Locator_ID, selectm_M_Product_ID) ;
				productuomlbl.setValue(""+p_product.getUOMSymbol());
				//productavalQtylbl.setValue(""+avalQty);	
				productavalQtylbl.setValue(String.format("%.5f", avalQty));
			}
				
		}
	} // actionPerformed

	/**
	 * Value Changed
	 * 
	 * @return true if changed
	 */
	public boolean isChanged() {
		return m_changed;
	} // isChanged

	@Override
	public void valueChange(ValueChangeEvent e) {

	}

	public ArrayList getList() {
		return extraProductList; // lineMap;
	}
	
	public ArrayList getselectedList() {
		return selectextraProductList; // lineMap;
	}
	
	/**
	 * Get Array of getLocators
	 * 
	 * @return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId) {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String locvalue_sql = " ";
		if(m_isMedicineStore) {
			locvalue_sql = " and value like '%Medicine%'  ";
		}else {
			locvalue_sql = " and value like '%Production%'  ";
		}
	
		String sql = "" + " SELECT M_Locator_ID,Value "
						+ "	FROM  M_Locator  " 
						+ " WHERE  M_Warehouse_ID=" + wareHouseId + ""
						+  locvalue_sql
						+ " and isintransit ='N' "
						+ " order by value ";// +" and istransit ='N' ";

		return DB.getKeyNamePairs(sql, true);
	} // getWareHouses
	
	public BigDecimal getAvailableQty(int AD_Org_ID, int M_Locator_ID, int M_Product_ID) {
		ArrayList data = new ArrayList();

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		BigDecimal qty = Env.ZERO;

		String extq = "";
		MProduct p_product = new MProduct(Env.getCtx(), M_Product_ID, null);
		if (p_product.getM_AttributeSet_ID() > 0) {
			extq = extq + " and m_attributesetinstance_id >0 ";
		}
		
		sql.append( "SELECT coalesce(sum( s.qtyonhand) ,0) AS avlQty " + // 4
						" FROM M_StorageOnhand s" 
						+ " WHERE " 
						+ " s.AD_Org_ID=" + AD_Org_ID 
						+ " AND s.M_Locator_ID="+ M_Locator_ID + " " 
						+ " AND s.AD_Client_ID=" + AD_Client_ID + " and s.M_Product_ID = "+ M_Product_ID
						+ extq + " and qtyonhand > 0 " + "");
		
		System.out.println("Hacher movement sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			int count = 0;
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					qty = rs.getBigDecimal(1).setScale(5, BigDecimal.ROUND_HALF_UP);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return qty;
	}

} // WAddIssueProduct