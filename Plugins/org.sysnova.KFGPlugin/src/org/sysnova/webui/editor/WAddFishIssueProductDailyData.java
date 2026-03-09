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
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MAttribute;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MAttributeValue;
import org.compiere.model.MDocType;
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

public class WAddFishIssueProductDailyData extends Window implements EventListener, ValueChangeListener {
	/**
	 * Add IssueProduct Dialog
	 * 
	 * @param M_Product_ID
	 * @param order_id
	 * @param Date
	 * @param value
	 * @param extraProductList
	 * @param WindowNo
	 * @param AD_Org_ID_h
	 * @param M_Locator_ID_h
	 * @param ad_warehouse_id_h
	 * @param day
	 * @param task              (indicate which process-> data entry or approval)
	 * @param eGG_IssueData
	 */
	/*
	 * public WAddStatistics (int M_AttributeSetInstance_ID, int M_Product_ID, int
	 * C_BPartner_ID, boolean productWindow, int AD_Column_ID, int WindowNo)
	 */

	public WAddFishIssueProductDailyData(int WindowNo, ArrayList extraProductList, int AD_Org_ID_h, int M_Locator_ID_h,
			int ad_warehouse_id_h, int M_Product_ID, ArrayList allissuelist, int attr_ID
			, String type)// , HashMap<Integer, ArrayList>
																			// issueDataMap)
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
		// m_orderId=order_id;
		m_productWindow = true;
		m_WindowNoParent = WindowNo;
		extraProductList_h = extraProductList;
		// day_h=day;
		AD_Org_ID = AD_Org_ID_h;
		M_Locator_ID = M_Locator_ID_h;
		ad_warehouse_id = ad_warehouse_id_h;
		m_allissuelist = allissuelist;
		m_attr_ID =attr_ID;
		m_type=type;
		// task_h=task;
		// value_h=value;
		// flock_h=flock;
		// EGG_IssueData_h=EGG_IssueData;
		// =production_id;
		try {
			init();
		} catch (Exception ex) {
			log.log(Level.SEVERE, "VPAttributeDialog" + ex);
		}
		// Dynamic Init
		if (!initAttributes()) {
			dispose();
			return;
		}
		AEnv.showCenterScreen(this);
	} // VAddIssueProduct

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
	private ArrayList extraProductList_h = new ArrayList();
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

	Grid productLayout = new Grid();
	Rows productRows = null;//centerLayout.newRows();
	Row productRow = null;
	private String m_columnName = null;
	
	private int  m_attr_ID = 0;
	
	private String m_type="";

	/**
	 * Layout
	 * 
	 * @throws Exception
	 */
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpEntryPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel parameterPanel = new Panel();
	Panel entryPanel = new Panel();
	private Panel mainPanel = new Panel();
	private Panel southPanel = new Panel();
	Grid parameterLayout3 = new Grid();
	private void init() throws Exception {
		/*
		mainLayout.setParent(this);
		mainLayout.setWidth("100%");

		Center center = new Center();
		center.setParent(mainLayout);
		center.setFlex(true);
		centerLayout.setStyle("height:80%; width:99%; right:0.5%; overflow:auto");
		center.appendChild(centerPanel);

		centerPanel.appendChild(centerLayout);
		centerPanel.appendChild(confirmPanel);

		confirmPanel.addActionListener(Events.ON_CLICK, this);
		*/
		this.getChildren().clear();		
		parameterLayout3.setStyle(" overflow:auto");
		grpEntryPanel.appendChild(entryPanel);
		entryPanel.appendChild(parameterLayout3);
		productRows = parameterLayout3.newRows();
		
		parameterLayout3.setVisible(true);
		//row1 = rows.newRow();

		grpEntryPanel.appendChild(confirmPanel);
		
		//account
		grpEntryPanel.setStyle("background:#ccffff");
		entryPanel.setStyle("height:10%; width:100%;   overflow:auto");
		this.appendChild(grpEntryPanel);
		this.appendChild(southPanel);
		
		//entryPanel.appendChild(grpSelectProd);
		//grpSelectProd.setStyle("height:50%; width:99%;overflow:auto ");
		grpEntryPanel.setStyle("height:85%; width:99%;overflow:auto ");
		entryPanel.setStyle("height:98%; width:99%;overflow:auto ");
		

		this.appendChild(confirmPanel);
		confirmPanel.setVisible("Ok", true);
		confirmPanel.addActionListener(Events.ON_CLICK, this);
		
		
		//this.setTitle("Daily Manufacturing Order");
		//this.setClosable(true);
		this.setBorder("normal");
		this.setWidth("60%"); //11 feb
		this.setHeight("70%");
		this.setStyle("overflow:auto ");
	} // init

	/**
	 * Dyanmic Init.
	 * 
	 * @return true if initialized
	 */
	Label UOMVal = new Label("");
	ArrayList productList = new ArrayList();

	public ArrayList getProductList(int AD_Org_ID, int M_Locator_ID, int prod_ID, int attr_ID) {
		ArrayList data = new ArrayList();
		StringBuffer sql = new StringBuffer("");

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		
		sql.append(" select round(sum(coalesce(" + " qtyonhand ,0)),3) AS avlQty,M_Product_ID "
				+ " from m_storageonhand " + " " + " where " 
				+ " ad_org_id = "+ AD_Org_ID 
				+ " AND m_locator_id = " + M_Locator_ID 
				//+ " and m_attributesetinstance_id>1 "
				+ " and m_Product_id Not "
				+ "IN ( select m_Product_id from m_product where M_Product_Category_ID  in "
				+ "(select M_Product_Category_ID from M_Product_Category where M_Product_Category_parent_id "
				+ "in (select M_Product_Category_ID from M_Product_Category where name like 'Finished Goods' "
				+ "or name like 'Egg' Or name like 'Bird' or name like 'DOC'"
				+ " or name like 'Fish Parent'  or name like 'Fish Commercial'  "
				+ ")))"
				//+" and   m_product_ID != "+prod_ID+" "
				//+" and ( m_attributesetinstance_id != "+attr_ID+" and m_product_ID != "+prod_ID+") "
				+ " Group by M_Product_ID having round(sum(qtyonhand),3)>0 "
		/*
		 * + " Union " +" select round(sum(coalesce(" +
		 * " qtyonhand ,0)),3) AS avlQty,M_Product_ID " + " from m_storageonhand " + " "
		 * + " where " + " ad_org_id = "+ AD_Org_ID + " AND m_locator_id = " +
		 * M_Locator_ID //+ " and m_attributesetinstance_id>1 " +
		 * " and m_Product_id Not IN ( select m_Product_id from m_product where M_Product_Category_ID  in (select M_Product_Category_ID from M_Product_Category where M_Product_Category_parent_id in (select M_Product_Category_ID from M_Product_Category where name like 'Finished Goods' or name like 'Egg' Or name like 'Bird' or name like 'DOC')))"
		 * +" and   m_product_ID = "+prod_ID
		 * //+" and m_attributesetinstance_id != "+attr_ID+""
		 * //+" and ( m_attributesetinstance_id != "+attr_ID+" and m_product_ID != "
		 * +prod_ID+") " + " Group by M_Product_ID having round(sum(qtyonhand),3)>0 "
		 */
				
				);
		
		/*
		 * sql.append(" select round(sum(coalesce(" +
		 * " qtyonhand ,0)),3) AS avlQty,M_Product_ID " + " from m_storageonhand " + " "
		 * + " where " + " ad_org_id = "+ AD_Org_ID + " AND m_locator_id = " +
		 * M_Locator_ID //+ " and m_attributesetinstance_id>1 " +
		 * " and m_Product_id Not IN ( select m_Product_id from m_product where M_Product_Category_ID  in (select M_Product_Category_ID from M_Product_Category where M_Product_Category_parent_id in (select M_Product_Category_ID from M_Product_Category where name like 'Finished Goods' or name like 'Egg' Or name like 'Bird' or name like 'DOC')))"
		 * +" and   m_product_ID != "+prod_ID+" "
		 * //+" and ( m_attributesetinstance_id != "+attr_ID+" and m_product_ID != "
		 * +prod_ID+") " + " Group by M_Product_ID having round(sum(qtyonhand),3)>0 " +
		 * " Union " +" select round(sum(coalesce(" +
		 * " qtyonhand ,0)),3) AS avlQty,M_Product_ID " + " from m_storageonhand " + " "
		 * + " where " + " ad_org_id = "+ AD_Org_ID + " AND m_locator_id = " +
		 * M_Locator_ID //+ " and m_attributesetinstance_id>1 " +
		 * " and m_Product_id Not IN ( select m_Product_id from m_product where M_Product_Category_ID  in (select M_Product_Category_ID from M_Product_Category where M_Product_Category_parent_id in (select M_Product_Category_ID from M_Product_Category where name like 'Finished Goods' or name like 'Egg' Or name like 'Bird' or name like 'DOC')))"
		 * +" and   m_product_ID = "+prod_ID
		 * //+" and m_attributesetinstance_id != "+attr_ID+""
		 * //+" and ( m_attributesetinstance_id != "+attr_ID+" and m_product_ID != "
		 * +prod_ID+") " + " Group by M_Product_ID having round(sum(qtyonhand),3)>0 "
		 * 
		 * );
		 */

		System.out.println("getProductList sql.toString()$$$$$$$$$$$$::" + sql.toString());
		log.fine("InvSQL=" + sql.toString());
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {
								
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getBigDecimal(1));
				line.add(rs.getInt(2));
				data.add(line);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}

		// System.out.println("data::"+data);
		return data;
	}

	private boolean initAttributes() {
		productRow = productRows.newRow();
		productRow
				.setStyle("background-color: #b3e5fc ;color:#800000; font-weight:bold;height:20px;border-bottom:none");
		Label l = new Label("Product Code-Name:");
		l.setStyle("font-weight:bold");
		// l.setWidth("30px");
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

		issueqtyList.clear();
		ProdQtyList.clear();
		productIDList.clear();
		prodLabelList.clear();
		productList = getProductList(AD_Org_ID, M_Locator_ID, m_M_Product_ID, m_attr_ID);
		if (productList != null && productList.size() > 0) {
			for (int i = 0; i < productList.size(); i++) {
				Vector productLine = (Vector) productList.get(i);
				addDisplay(productLine);
			}
		}
		for (int j = 0; j < m_allissuelist.size(); j++) // for same product replace the quantity to last
		{
			ArrayList list = (ArrayList) m_allissuelist.get(j);
			for (int k = 0; k < list.size(); k++) // for same product replace the quantity to last
			{
				Vector productLine = (Vector) list.get(k);
				int xid = Integer.valueOf(productLine.get(1) + "").intValue();
				int fishProduct_ID = Integer.valueOf(productLine.get(0) + "").intValue();
				BigDecimal qnty = (BigDecimal) productLine.get(2);
				int loc_ID = Integer.valueOf(productLine.get(8) + "").intValue();
				for (int ll = 0; ll < productIDList.size(); ll++) // for same product replace the quantity to last
				{
					int prod_ID = Integer.valueOf(productIDList.get(ll) + "").intValue();
				//	if (prod_ID == xid && birdProduct_ID == m_M_Product_ID) // already exist
					if(m_type.equals("EGG")) {
						
						if (prod_ID == xid && loc_ID == M_Locator_ID && fishProduct_ID == m_M_Product_ID) // already exist
						{
							Textbox qty2 = (Textbox) issueqtyList.get(ll);
							qty2.setValue(""+qnty);
	
						} else if (prod_ID == xid) {
							BigDecimal issueAvailQty = (BigDecimal) ProdQtyList.get(ll);
							issueAvailQty = issueAvailQty.subtract(qnty);
							ProdQtyList.set(ll, issueAvailQty);
							Label lb = (Label) prodLabelList.get(ll);
							lb.setValue("" + issueAvailQty);
						}
						
					}else {
					
						if (prod_ID == xid && loc_ID == M_Locator_ID) // already exist
						{
							Textbox qty2 = (Textbox) issueqtyList.get(ll);
							qty2.setValue(""+qnty);
	
						} else if (prod_ID == xid) {
							BigDecimal issueAvailQty = (BigDecimal) ProdQtyList.get(ll);
							issueAvailQty = issueAvailQty.subtract(qnty);
							ProdQtyList.set(ll, issueAvailQty);
							Label lb = (Label) prodLabelList.get(ll);
							lb.setValue("" + issueAvailQty);
						}
					}
				}

			}

		}

		return true;
	} // initAttribute

	private void addDisplay(Vector productLine) {

		productRow = productRows.newRow();
		int M_Product_ID = Integer.valueOf(productLine.get(1) + "").intValue();
		MProduct m_Product = new MProduct(Env.getCtx(), M_Product_ID, null);
		BigDecimal Available_prodQty = (BigDecimal) productLine.get(0);
		Label l = new Label("" + m_Product.getValue() + "-" + m_Product.getName());
		productRow.appendCellChild(l, 6);
		productIDList.add(M_Product_ID);
		l = new Label("" + m_Product.getC_UOM().getX12DE355());
		productRow.appendCellChild(l, 1);

		l = new Label("" + Available_prodQty);
		productRow.appendCellChild(l.rightAlign(), 2);
		ProdQtyList.add(Available_prodQty);
		prodLabelList.add(l);

		Textbox issueqty = new Textbox();
		issueqty.setWidth("80px");
		productRow.appendCellChild(issueqty, 2);
		issueqty.setValue("" + Env.ZERO);
		issueqty.setEnabled(true);// issueqty
		issueqty.addEventListener(Events.ON_OK, this);
		issueqty.addEventListener(Events.ON_CHANGE, this);
		issueqtyList.add(issueqty);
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
			for (int ii = 0; ii < issueqtyList.size(); ii++) {
				Textbox issueqty = (Textbox) issueqtyList.get(ii);
				BigDecimal issueQty = new BigDecimal(issueqty.getValue());
				
				int prod_ID = (int) productIDList.get(ii);
				boolean isdone = false;
				// ===============================
				for (int j = 0; j < extraProductList_h.size(); j++) // for same product replace the quantity to last
				{
					Vector productLine = (Vector) extraProductList_h.get(j);
					int xid = Integer.valueOf(productLine.get(1) + "").intValue();
					String attribute = productLine.get(3) + "";
					BigDecimal qnty = (BigDecimal) productLine.get(2);
					int loc_ID = Integer.valueOf(productLine.get(8) + "").intValue();
					int fishProduct_ID = Integer.valueOf(productLine.get(0) + "").intValue();

					if(m_type.equals("EGG")) {
						if (prod_ID == xid && loc_ID == M_Locator_ID 
								 && fishProduct_ID == m_M_Product_ID) // already exist
						{
							productLine.set(2, issueQty);
							extraProductList_h.set(j, productLine);
							isdone = true;
							break;
						}
					}else {
					
						if (prod_ID == xid && loc_ID == M_Locator_ID) // already exist
						{
							productLine.set(2, issueQty);
							extraProductList_h.set(j, productLine);
							isdone = true;
							break;
						}
					}
				}

				if (!isdone) {
					if (issueQty.signum() != 1) {
						continue;
					}

					Vector<Object> line = new Vector<Object>();
					line.add(m_M_Product_ID); // finished product
					line.add(prod_ID); // issue product
					line.add(issueQty);
					line.add(AttributeValue);
					line.add(attribute_id);
					Checkbox dl = new Checkbox();
					line.add(dl);
					line.add(0);
					line.add(0);
					line.add(M_Locator_ID);
					extraProductList_h.add(line);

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
		return extraProductList_h; // lineMap;
	}

} // WAddIssueProduct