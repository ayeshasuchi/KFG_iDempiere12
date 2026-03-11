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

/**
 * 	WProduction
 *  * This class represents the Production Form 
 *
 * The form is comprised of two parts.
 * The upper portion is used for design view
 * The lower portion is used for different functinalities.
 * 		1.Save m_production
 * 		2.Save m_productionplan
 * 		3.Save m_productionline
 * 		4.Run M_Production_Run process
 * 
 * 
 * @author	Muntasim Munim
 * @date	May 25 , 2008
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.Callback;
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
import org.sysnova.webui.editor.WAddProductEditor1;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MLocation;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MWarehouse;
import org.compiere.model.ProductCost;
import org.sysnova.model.X_T_Slaughtering;
import org.sysnova.model.X_T_SlaughteringDetails;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.libero.model.MPPOrder;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.sysnova.webui.factory.ShipmentforFeed;

public class WSlaughteringReProcess extends ShipmentforFeed implements IFormController, EventListener, ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WSlaughteringReProcess.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<WNumberEditor> m_qtyList = new ArrayList<WNumberEditor>();
	private ArrayList<WNumberEditor> m_qtypcs = new ArrayList<WNumberEditor>();
	private ArrayList<Textbox> batchList = new ArrayList<Textbox>();
	private ArrayList<WDateEditor> gundate = new ArrayList<WDateEditor>();
	
	/**	List of all products		*/
	//private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	ArrayList m_productList=new ArrayList();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MWindow                 */
	private GridWindow m_mWindow = null;
	/** MTab pointer            */
	private GridTab m_mTab = null;
	private MQuery m_staticQuery = null;
	
	/** Other parameters   */
	//10 may change
//	Trx trx = null;
//	String trxName="ProductionTrx";

	String trxName="SLP";
	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	
	GridField m_gridField=null;
	
	private Groupbox xtaProdMainPanel = new Groupbox();
	private Groupbox xtaProdSubPanel = new Groupbox();
    /** Button to add extra product*/
    private Button addbtn = new Button("Add Product");
    ArrayList extraProductList=new ArrayList();
    
    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Label wareHouseLabel = new Label();
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	int ad_warehouse_id=0;
	int lblnbr=1;
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	private String info="";
	int M_Production_ID=0;
	HashMap givenProductList_hm=new HashMap();
	int statusID=0; 
	boolean isSave=false; 
	boolean isEntered=false; 
	String versionNo="version:1 Rifat @ Sysnova 17 Jul 2020"; 
	HashMap  totalQtyMap=new HashMap ();
	
	private Label liveBirdLabel = new Label("Re-Process Name");
	private Label liveBirdNameLabel = new Label("--");
	private Label liveBirdQtyLabel = new Label("Avl Qty WIP Store(Kg)");
	private WNumberEditor liveBirdQty = new WNumberEditor();
	
	private Label recliveBirdQtyLabel = new Label("Receiving live Bird(Pcs)");
	private WNumberEditor recliveBirdQty = new WNumberEditor();
	private Label recliveBirdweightLabel = new Label("Re-Process Qty(KG)");
	private WNumberEditor recliveBirdweight = new WNumberEditor();
	private Label mortalitypcsLabel = new Label("Mortality(Pcs)");
	private WNumberEditor mortalitypcs = new WNumberEditor();
	private Label mortalitykgLabel = new Label("Mortality(Kg)");
	private WNumberEditor mortalitykg = new WNumberEditor();
	private Listbox processListField = new Listbox();
	public WSlaughteringReProcess()
	{
		log.info("");
		try
		{
			 Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 int m_M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID"); 
			 if(m_M_Warehouse_ID > 0){
				 MWarehouse wh=new MWarehouse(Env.getCtx(),m_M_Warehouse_ID,null);
				 String aa=wh.getName();
				 if(!wh.getName().contains("WIP WH")){
					FDialog.error(m_WindowNo, form, "Error", " Please Login with WIP WH Warehouse.");
					return;
				 }
			 }
			 else{
				FDialog.error(m_WindowNo, form, "Error", " Please Login with WIP WH Warehouse.");
				return;
			 }
			 createSelectionPanel();
			//	Center
			//createMainPanel();
			
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
		//sizeIt();
	}	//	init

	
	
	/**
	 * 	addXtraProductPanel
	 */
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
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
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Organization
		
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		
		liveBirdQty = new WNumberEditor ("liveBirdQty", false, false, true, DisplayType.Quantity, "");
		liveBirdQty.addValueChangeListener(this);
		liveBirdQty.setValue("0");
		recliveBirdQty = new WNumberEditor ("recliveBirdQty", false, false, true, DisplayType.Quantity, "");
		recliveBirdQty.addValueChangeListener(this);
		recliveBirdQty.setValue("0");
		recliveBirdweight = new WNumberEditor ("recliveBirdweight", false, false, true, DisplayType.Quantity, "");
		recliveBirdweight.addValueChangeListener(this);
		recliveBirdweight.setValue("0");
		mortalitypcs = new WNumberEditor ("mortalitypcs", false, false, true, DisplayType.Quantity, "");
		mortalitypcs.addValueChangeListener(this);
		mortalitypcs.setValue("0");
		mortalitykg = new WNumberEditor ("mortalitykg", false, false, true, DisplayType.Quantity, "");
		mortalitykg.addValueChangeListener(this);
		mortalitykg.setValue("0");
		
	//  Date set to Login Date
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		 int status_id=0;
		 for (int i = 0; i < orgLookup.getSize(); i++)
	     {
          Object obj = orgLookup.getElementAt(i);
          if (obj instanceof KeyNamePair)
          {
          	
              KeyNamePair lookupKNPair = (KeyNamePair) obj;
              int y=lookupKNPair.getKey();
              if(orgLookup.getSize()==2 && y!=-1)
              {
              	AD_Org_ID=lookupKNPair.getKey();
              }
              else
              {
              	//System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
              }
          }
	     }
		 
		 /*
		 if(AD_Org_ID!=0)
		 {
				KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
				if(keyNamePair!=null && keyNamePair.length==2)
				{
					status_id=2;
				}
				else
				{
					status_id=1;
				}
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 */

	}   //  dynParameter
	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	//private void createSelectionPanel (boolean order, boolean invoice, boolean project) //17 June 09
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Re-Procesing Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout =new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.appendCellChild(orgLabel,1);
		AD_Org_ID=Env.getAD_Org_ID(Env.getCtx());
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgField.getComponent(),3);
		
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		
		//row1.appendChild(recliveBirdQtyLabel);
		//row1.appendChild(recliveBirdQty.getComponent());
		
		row1 = rows.newRow();
		
		row1.appendCellChild(liveBirdLabel,1);
		//row1.appendChild(liveBirdNameLabel);
		
		processListField.setRows(1);
		processListField.setMold("select");
		KeyNamePair[] processListFieldKeyNamePair = getslaughteringreprocess();

		for (int i = 0; i < processListFieldKeyNamePair.length; i++)
		{
			processListField.appendItem(processListFieldKeyNamePair[i].getName(), processListFieldKeyNamePair[i]);

		}
		row1.appendCellChild(processListField,3);
		//processListField.setWidth("220px");
		processListField.addActionListener(this);
		
		
		
		//row1.appendChild(mortalitypcsLabel);
		//row1.appendChild(mortalitypcs.getComponent());
		
		//row1.appendChild(mortalitykgLabel);
		//row1.appendChild(mortalitykg.getComponent());

		row1 = rows.newRow();

		row1.appendCellChild(liveBirdQtyLabel,1);
		row1.appendCellChild(liveBirdQty.getComponent(),3);
		liveBirdQty.setReadWrite(false);
		
		row1.appendCellChild(recliveBirdweightLabel,1);
		row1.appendCellChild(recliveBirdweight.getComponent(),2);
		
		Grid parameterLayout2 = new Grid();
		//Grid parameterLayout2 = GridFactory.newGridLayout();
		parameterLayout2.setHeight("100%");
		//parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		
		row1 = rows.newRow();
		Label Desc =new Label();
		Desc.setValue("Description:");
		Desc.setStyle("");
		row1.appendCellChild(Desc,2);
		//descriptiont.setMultiline(true);
		row1.appendCellChild(descriptiont,10);
		descriptiont.setStyle("width:800px;left:0%");
		parameterLayout2.setVisible(true);
		
		/*
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendChild(lblQty);
		row1.appendChild(productQty);
		productQty.addEventListener(Events.ON_CHANGE, this);
		
		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendChild(lblProduct);
		row1.appendChild(productField);
		productField.addEventListener(Events.ON_SELECT, this);
		*/

//		parameterPanel.setStyle("collapsible='true'");
//		selectionPanel.appendChild(splitPane);
		
		//grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.setStyle(" background:#ccffff");
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", true);
		createMainPanel ();
	}	//	createSelectionPanel
	
	private KeyNamePair[] getslaughteringreprocess()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " select t_slaughteringreprocess_id,t.name from t_slaughteringreprocess t "+
				" join m_product p on (t.m_product_id=p.m_product_id)"+
				" WHERE t.isactive='Y' and p.isactive='Y'";

		return DB.getKeyNamePairs(sql,true);
	}

	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	
	private Textbox descriptiont = new Textbox();
	private KeyNamePair[] getProducts()
	{
		String sql = ""
			+"SELECT M_Product_ID, p.value||' '|| '['|| p.Name||'/'||uom.uomsymbol ||']'  from m_product p,m_product_category pc ,"
			+"c_uom uom WHERE p.IsActive='Y'  and   p.m_product_category_id =pc.m_product_category_id  and   p.c_uom_id=uom.c_uom_id  and "
			+"pc.m_product_category_id in  (  select m_product_category_id  from m_product_category   where  "
			+"name like 'Fertilizer FG'  )  ORDER BY p.m_product_category_id,p.value ";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getProducts

	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" AND value not like '%Godown%'"
					+" ORDER BY Value";
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	*///	getWareHouses
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" AND (value like '%-RawMaterials%' or value like '%-FinishedGoods%')"
					+" ORDER BY Value";	
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	*///	getWareHouses
	

	
	int issueM_Locator_ID=0;
	private int getWIPStoreLocators()
	{

		issueM_Locator_ID=0;
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		MWarehouse mh=new MWarehouse(Env.getCtx(),loginWarHouse,null);
		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT M_Locator_ID  FROM  M_Locator l "
				+ " join M_Warehouse w on (w.M_Warehouse_ID=l.M_Warehouse_ID)" +
				" WHERE  w.name like '%WIP WH%'"
				+ " AND l.value like '%WIP Store'"
				+ " AND w.Ad_org_id="+mh.getAD_Org_ID()
				+" AND l.isactive='Y' "
				+" "+
				"");
		System.out.println("isLineCreated sql::"+sql.toString());
		log.fine("isLineCreated SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					issueM_Locator_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return issueM_Locator_ID;
	
	}	//	end Rifat

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	public ArrayList getslaughteringData() // which product issue (movement)
	{
		m_productList.clear();
		StringBuffer sql = new StringBuffer("");
		sql.append(" Select 1,s.m_product_id,sd.m_product_id from T_slaughteringreprocess s "+
				" join T_SltrReprocessBOM sd on (s.T_slaughteringreprocess_ID=sd.T_slaughteringreprocess_ID)"+
				//" where s.ad_org_id="+AD_Org_ID+ // rifat block for KFIL Facory use same process
				" where s.isActive='Y'"+
				" AND s.T_slaughteringreprocess_ID="+T_slaughteringreprocess_ID
				+ " ");
		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getInt(3));
					m_productList.add(line);	
				      
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			//log.log(Level.SEVERE, sql.toString(), e);
		}
		return m_productList;		
	
	
	}
	
	private void displayhdr3(){
		productRow =productRows.newRow();
		
		Label hdr = new Label("");
		hdr.setStyle("font-weight: bold;color:#666699");
		//productRow.appendChild(hdr);
		hdr = new Label("(Code) Name");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,5);
		
		
		hdr = new Label("Output(KG)");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("Output(Pcs)");
		productRow.appendCellChild(hdr,2);
		hdr.setStyle("font-weight: bold;color:#666699");
		
		hdr = new Label("Batch No");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		
		hdr = new Label("Experity");
		productRow.appendCellChild(hdr,2);
		hdr.setStyle("font-weight: bold;color:#666699");
		
	}
	
	private void createMainPanel ()
	{
		log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		liveBirdNameLabel.setValue("--");
		liveBirdQty.setValue(0);
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		
		m_attributesetInsList.clear();  
		totalQtyMap.clear();
		givenProductList_hm.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		//grpSelectProd.setWidth("95%");
		grpSelectProd.setStyle("height:60%");//rifat
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute;overflow:auto");
		form.setBorder("normal");
		
		//Caption title = new Caption("Select Product  ");
		grpSelectProd.getChildren().clear();
		//grpSelectProd.appendChild(title);
		
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		m_qtyList.clear();
		m_qtypcs.clear();
		batchList.clear();
		gundate.clear();
		
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:99%; width:100%; overflow:auto");//rifat
		productListPanel.appendChild(productLayout);
		
		getslaughteringData();
		
		if(m_productList.size()>0 && T_slaughteringreprocess_ID>1)
		{
			displayhdr3();
			//int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			Vector productLine=(Vector)m_productList.get(0);
			int m_Product_ID1=Integer.valueOf( productLine.get(1)+"").intValue();
			MProduct m_product1 = new MProduct(Env.getCtx(), m_Product_ID1, get_TrxName());
			getWIPStoreLocators();
			BigDecimal isavl=avala_productQTY(m_Product_ID1,issueM_Locator_ID);
			liveBirdNameLabel.setValue(m_product1.getValue()+"-"+m_product1.getName());
			liveBirdQty.setValue(isavl);
		}
		
		if(m_productList.size()>0 && T_slaughteringreprocess_ID>1)
		{
			for(int i=0;i<m_productList.size();i++){
				
				productRow =productRows.newRow();
				Vector productLine=(Vector)m_productList.get(i);
				int m_Product_ID=Integer.valueOf( productLine.get(2)+"").intValue();
				m_product = new MProduct(Env.getCtx(), m_Product_ID, get_TrxName());
				
				Label label = new Label("("+m_product.getValue()+") "+m_product.getName());
				productRow.appendCellChild(label,5);
				
				WNumberEditor outputQty = new WNumberEditor();
				outputQty = new WNumberEditor("outputQty", false, false,true, DisplayType.Quantity, "");
				outputQty.setValue("0");
				m_qtyList.add(outputQty);
				productRow.appendCellChild(outputQty.getComponent(),2);
				
				WNumberEditor outputpcs = new WNumberEditor();
				outputpcs = new WNumberEditor("outputpcs", false, false,true, DisplayType.Quantity, "");
				outputpcs.setValue("0");
				m_qtypcs.add(outputpcs);
				productRow.appendCellChild(outputpcs.getComponent(),2);
				
				Textbox batch = new Textbox();
				batch.setValue("");
				batch.setStyle("text-align:right");
				batch.setWidth("120px");
				batchList.add(batch);
				productRow.appendCellChild(batch,2);
				
				WDateEditor dateField1 = new WDateEditor();
				gundate.add(dateField1);
				productRow.appendCellChild(dateField1.getComponent(),2);
			}
		}
		
		enableOK();
	}	//	createMainPanel

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	int T_slaughteringreprocess_ID=0;
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();

		//System.out.println("Event::"+source);
		
		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		//processListField
		else if (source == processListField)
		{
			dispose(); //23 Mar 10
			ListItem listitem_process = processListField.getSelectedItem();
			Object processListFieldvalue =null;
			KeyNamePair processListFieldKeyNamePair = null;
			T_slaughteringreprocess_ID=0;
			if (listitem_process != null)
			{
				processListFieldKeyNamePair = (KeyNamePair)listitem_process.getValue();
				processListFieldvalue= processListFieldKeyNamePair.getKey();
				T_slaughteringreprocess_ID=Integer.valueOf( processListFieldvalue+"").intValue();
			}
			createMainPanel();
			
		}
		
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			receive_check();
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed

	private Boolean check_avala_product(int m_pro_ID,BigDecimal qty,int m_Warehouse_ID){
		
		Boolean is_Ok=false;
		if(qty.compareTo(Env.ZERO)==0){
			return true;
		}
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" SELECT trunc(coalesce(sum(s.qtyonhand),0),6) AS QtyAvailable FROM M_Storageonhand s "+
				" WHERE s.M_Product_ID = " +m_pro_ID+
				" AND s.m_locator_id in "+
				" ("+issueM_Locator_ID+
				" ) AND s.M_AttributeSetInstance_ID > 0 AND trunc(s.qtyonhand,5)>0");

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
					if((cQty.compareTo(Env.ZERO)>-1)&&(cQty.compareTo(qty)>-1)){
							is_Ok=true;
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			//log.log(Level.SEVERE, sql.toString(), e);
		}
		//return cQty;
		if(!is_Ok){
			MProduct bproduct=new MProduct(Env.getCtx(),m_pro_ID,null);
			MLocator ll=new MLocator(Env.getCtx(),issueM_Locator_ID,null);
			
			MWarehouse mh=new MWarehouse(Env.getCtx(),ll.getM_Warehouse_ID(),null);
			
			FDialog.error(m_WindowNo,  "Error", "Not sufficient Product in "+mh.getName()
					+ "<br> Product Name: ("+bproduct.getValue()+") "+bproduct.getName()+""
							+ " <br><br>"
							+ "Re-Process Qty(KG)= "+qty
							+ " <br>Available Qty= "+cQty
							+ " <br>---------------------------"
							+ " <br> Shortage  Qty= "+qty.subtract(cQty));
		}
		
		return is_Ok;
		
	}
	private BigDecimal avala_productQTY(int m_pro_ID,int m_locator_id){
		
		BigDecimal avala_productQTY=Env.ZERO;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" SELECT trunc(coalesce(sum(s.qtyonhand),0),2) AS QtyAvailable FROM M_Storageonhand s "+
				" WHERE s.M_Product_ID = " +m_pro_ID+
				" AND s.m_locator_id in "+
				" ("+m_locator_id+
				" ) AND s.M_AttributeSetInstance_ID > 0 AND trunc(s.qtyonhand,5)>0");

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				if (rs.next())
				{
					avala_productQTY=rs.getBigDecimal(1);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			//log.log(Level.SEVERE, sql.toString(), e);
		}
		//return cQty;
		
		return avala_productQTY;
		
	}
	HashMap issue_qtyMap=new HashMap();
	HashMap produce_qtyMap=new HashMap();
	HashMap total_outputMap=new HashMap();
	HashMap total_inputMap=new HashMap();
	private void receive_check() throws Exception
	{
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			return ;
		}
		
		/*
		BigDecimal recliveBirdpcs=(BigDecimal)recliveBirdQty.getValue();
		if(recliveBirdpcs!=null){
			if(recliveBirdpcs.compareTo(Env.ZERO)!=1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Receiving live Bird(Pcs) not allow .");
				return;
			}
		}
		else{
			FDialog.error(m_WindowNo,  "Error", "Enter Receiving live Bird(Pcs) Qty");
			return;
		}*/
		
		BigDecimal recvQty=(BigDecimal)recliveBirdweight.getValue();
		if(recvQty!=null){
			if(recvQty.compareTo(Env.ZERO)!=1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Re-Process Qty(KG) not allow .");
				return;
			}
		}
		else{
			FDialog.error(m_WindowNo,  "Error", "Enter Re-Process Qty(KG)");
			return;
		}
		/*
		BigDecimal mortalitypcsqty=(BigDecimal)mortalitypcs.getValue();
		if(mortalitypcsqty!=null){
			if(mortalitypcsqty.compareTo(Env.ZERO)==-1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Mortality pcs not allow .");
				return;
			}
		}
		
		
		BigDecimal mortalitykgQty=(BigDecimal)mortalitykg.getValue();
		if(mortalitykgQty!=null){
			if(mortalitykgQty.compareTo(Env.ZERO)==-1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Mortality Kg not allow .");
				return;
			}
			
		}
		*/
		
		int m_ToLocator=getWIPStoreLocators();
		if(m_ToLocator <= 0)//less than or equl
		{
			FDialog.error(m_WindowNo, form, "error", "WIP WH Locator Not Found.");
			isEntered=false;// 29 July 09
			return;
		}
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		issue_qtyMap.clear();
		total_outputMap.clear();
		total_inputMap.clear();
		produce_qtyMap.clear();
		if(m_productList.size()>0)
		{
			Vector productLine10=(Vector)m_productList.get(0);
			int m_Product_ID1=Integer.valueOf( productLine10.get(1)+"").intValue();
			MProduct product = new MProduct(Env.getCtx(), m_Product_ID1, get_TrxName());
			if(!product.isStocked()){
				FDialog.error(m_WindowNo,  "Error", "Product IsStocked=N Not allaowd. <brProduct ("+product.getValue()+") "+product.getName());
				return ;
			}
			boolean isavl=check_avala_product(m_Product_ID1,recvQty,issueM_Locator_ID);
			if(isavl==false){
				return;
			}
			boolean isfound=false;
			if(!issue_qtyMap.containsKey(m_Product_ID1)){
				issue_qtyMap.put(m_Product_ID1, recvQty);
			}
			else{
				BigDecimal prevQty=(BigDecimal)issue_qtyMap.get(m_Product_ID1);
				BigDecimal reqQty1=recvQty.add(prevQty);
				issue_qtyMap.put(m_Product_ID1, reqQty1);
			}
			
			if(!total_inputMap.containsKey(m_Product_ID1)){
				total_inputMap.put(m_Product_ID1, recvQty);
			}
			int totserial=0;
			for(int i=0;i<m_productList.size();i++){
				
				Vector productLine=(Vector)m_productList.get(i);
				int m_Product_ID=Integer.valueOf( productLine.get(2)+"").intValue();
				MProduct product1 = new MProduct(Env.getCtx(), m_Product_ID, get_TrxName());
				if(!product1.isStocked()){
					FDialog.error(m_WindowNo,  "Error", "Product IsStocked=N Not allaowd. <brProduct ("+product1.getValue()+") "+product1.getName());
					return ;
				}
				MProduct m_conproduct = new MProduct(Env.getCtx(), m_Product_ID, get_TrxName());
				if(!m_conproduct.isStocked()){
					FDialog.error(m_WindowNo,  "Error", "Product IsStocked=N Not allaowd. <brProduct ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return ;
				}
				int m_consumeProduct=Integer.valueOf( productLine.get(1)+"").intValue();
				MProduct m_consumeProduct1 = new MProduct(Env.getCtx(), m_consumeProduct, get_TrxName());
				int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
				MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
				MAcctSchema as = acctschemas[0];
				if (m_consumeProduct1.get_ID() > 1) {
					String costingMethod = m_consumeProduct1.getCostingMethod(as);
					if (costingMethod == null) {

						FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
								+ m_consumeProduct1.getValue() + "-" + m_consumeProduct1.getName());
						return;
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

						FDialog.error(m_WindowNo, form, "Error",
								"COSTINGMETHOD_StandardCosting Mandatory For Product: "
										+ m_consumeProduct1.getValue() + "-" + m_consumeProduct1.getName());
						return;
					}
					int M_AttributeSet_ID = m_consumeProduct1.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {

						FDialog.error(m_WindowNo, form, "Error",
								"M_AttributeSet_ID setup Not Found For Product: " + m_consumeProduct1.getValue()
										+ "-" + m_consumeProduct1.getName() + " <br> Please contact with IT dept.");
						return;
					}
					if (m_consumeProduct1 != null && m_consumeProduct1.get_ID() > 1 && m_consumeProduct1.isItem()) {
						BigDecimal cost = getCurrentcost(m_consumeProduct1, null);
						if (cost.signum() != 1) {

							FDialog.error(m_WindowNo, form, "Error",
									"Product Standard Cost (Cost Element=Material) Not found. Product: "
											+ m_consumeProduct1.getValue() + "-" + m_consumeProduct1.getName());
							isEntered = false;// 29 July 09
							return;
						}
					}
				}
				
				BigDecimal outputQty=Env.ZERO;
				try {
					WNumberEditor outputQtyed = (WNumberEditor)m_qtyList.get(i);
					outputQty=(BigDecimal)outputQtyed.getValue();
				} catch (Exception e) {
					FDialog.error(m_WindowNo,  "Error", "Output(KG) not allow .<br> Product"
							+ " ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return;
				}
				
				
				if(outputQty==null || outputQty.signum()==0){
					continue;
				}
				if(outputQty.signum()==-1){
					FDialog.error(m_WindowNo,  "Error", "Negative/Zero Output(KG) not allow .<br> Product"
							+ " ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return;
				}
				isfound=true;
				
				WNumberEditor outputpcsed = (WNumberEditor)m_qtypcs.get(i);
				BigDecimal outputpcs=(BigDecimal)outputpcsed.getValue();
				
				Textbox batchno = (Textbox)batchList.get(i);
				String bac=batchno.getText();
				if(bac.length()<1){
					FDialog.error(m_WindowNo,  "Error", "Batch No not Found .<br> Product"
							+ " ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return;
				}
				
				
				WDateEditor dateField1 = (WDateEditor)gundate.get(i);
				Timestamp DateTrx = (Timestamp)dateField1.getValue();
				
				if(DateTrx==null){
					FDialog.error(m_WindowNo,  "Error", "Experity not Found .<br> Product"
							+ " ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return;
				}
				totserial=Integer.valueOf( productLine.get(0)+"").intValue();
				if(!issue_qtyMap.containsKey(m_Product_ID)){
					issue_qtyMap.put(m_Product_ID, outputQty);
				}
				else{
					BigDecimal prevQty=(BigDecimal)issue_qtyMap.get(m_Product_ID);
					BigDecimal reqQty1=outputQty.add(prevQty);
					issue_qtyMap.put(m_Product_ID, reqQty1);
				}
				
				if(!issue_qtyMap.containsKey(m_consumeProduct)){
					issue_qtyMap.put(m_consumeProduct, outputQty.negate());
				}
				else{
					BigDecimal prevQty=(BigDecimal)issue_qtyMap.get(m_consumeProduct);
					BigDecimal reqQty1=outputQty.negate().add(prevQty);
					issue_qtyMap.put(m_consumeProduct, reqQty1);
				}
				
				if(!produce_qtyMap.containsKey(m_Product_ID)){
					produce_qtyMap.put(m_Product_ID, outputQty);
				}
				else{
					BigDecimal prevQty=(BigDecimal)produce_qtyMap.get(m_Product_ID);
					BigDecimal reqQty1=outputQty.add(prevQty);
					produce_qtyMap.put(m_Product_ID, reqQty1);
				}
				
				
				
				int serial=Integer.valueOf( productLine.get(0)+"").intValue();
				if(!total_outputMap.containsKey(serial)){
					total_outputMap.put(serial, outputQty);
				}
				else{
					BigDecimal prevQty=(BigDecimal)total_outputMap.get(serial);
					BigDecimal reqQty1=outputQty.add(prevQty);
					total_outputMap.put(serial, reqQty1);
				}
				
				AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
				acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
				as = acctschemas[0];
				MProduct productCr = new MProduct(Env.getCtx(), m_Product_ID, null);
				if (productCr.get_ID() > 1) {
					String costingMethod = productCr.getCostingMethod(as);
					if (costingMethod == null) {

						FDialog.error(m_WindowNo, form, "Error", "No Costing Method For Product: "
								+ productCr.getValue() + "-" + productCr.getName());
						return;
					}
					if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)) {

						FDialog.error(m_WindowNo, form, "Error",
								"COSTINGMETHOD_StandardCosting Mandatory For Product: "
										+ productCr.getValue() + "-" + productCr.getName());
						return;
					}
					int M_AttributeSet_ID = productCr.getM_AttributeSet_ID();
					if (M_AttributeSet_ID < 1) {

						FDialog.error(m_WindowNo, form, "Error",
								"M_AttributeSet_ID setup Not Found For Product: " + productCr.getValue()
										+ "-" + productCr.getName() + " <br> Please contact with IT dept.");
						return;
					}
					if (productCr != null && productCr.get_ID() > 1 && productCr.isItem()) {
						BigDecimal cost = getCurrentcost(productCr, null);
						if (cost.signum() != 1) {

							FDialog.error(m_WindowNo, form, "Error",
									"Product Standard Cost (Cost Element=Material) Not found. Product: "
											+ productCr.getValue() + "-" + productCr.getName());
							isEntered = false;// 29 July 09
							return;
						}
					}
				}
				
				
			}
			if(!isfound){
				FDialog.error(m_WindowNo,  "Error", "No Receiving Output(KG) found");
				return;
			}
			if(totserial<1){
				FDialog.error(m_WindowNo,  "Error", "<font color=red> Should Be Enter at least One Chicken Parts Quantity</font>");
				return;
			}
			
		}
		else{
			FDialog.error(m_WindowNo,  "Error", "NO Receiving Product found");
			return;
		}
		
		Set entries = issue_qtyMap.entrySet();
		Iterator it = entries.iterator();
		while (it.hasNext()) 
		{
			Map.Entry entry = (Map.Entry) it.next();
			int Product_id=(Integer)(entry.getKey());
			BigDecimal MoveQty=(BigDecimal)issue_qtyMap.get(Product_id);
			//MProduct product = new MProduct(Env.getCtx(), Product_id, get_TrxName());
			if(MoveQty.signum()==-1){
				MProduct pr = new MProduct(Env.getCtx(), Product_id, get_TrxName());
				FDialog.error(m_WindowNo, "Error","Receiving Qty Mismatch<br>"
						+ " Product Name: "+pr.getValue()+"-"+pr.getName()+"<br> Mismatch Qty: "+MoveQty);
				return;
			}
		}
		
		try {
			FDialog.ask(m_WindowNo, form,"Receive Confirmation !!", "Do you want to save this process??", new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								save_Production1();
							} 
							catch (Exception e) {
							// TODO: handle exception
							}
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
	}
	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = m_product != null;
		if (OK)
		{
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			
		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   }
		}
		confirmPanel.setEnabled("Ok", true);
	}

	
	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		
	}	//	cmd_selection

	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}	//	isSelected


	
	private void save_Production1 () throws Exception
	{

		Timestamp DateTrx = (Timestamp)dateField.getValue();
		String shortage_msg1="";
		boolean isInsufficient=true;
		/*
		BigDecimal recliveBirdpcs=(BigDecimal)recliveBirdQty.getValue();
		if(recliveBirdpcs!=null){
			if(recliveBirdpcs.compareTo(Env.ZERO)!=1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Re-Process Qty(KG) not allow .");
				return;
			}
		}
		else{
			FDialog.error(m_WindowNo,  "Error", "Enter Re-Process Qty(KG) Qty");
			return;
		}*/
		
		BigDecimal recvQty=(BigDecimal)recliveBirdweight.getValue();
		if(recvQty!=null){
			if(recvQty.compareTo(Env.ZERO)!=1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Re-Process Qty(KG) not allow .");
				return;
			}
		}
		else{
			FDialog.error(m_WindowNo,  "Error", "Enter Re-Process Qty(KG) ");
			return;
		}
		/*
		BigDecimal mortalitypcsqty=(BigDecimal)mortalitypcs.getValue();
		if(mortalitypcsqty!=null){
			if(mortalitypcsqty.compareTo(Env.ZERO)==-1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Mortality pcs not allow .");
				return;
			}
		}
		
		
		BigDecimal mortalitykgQty=(BigDecimal)mortalitykg.getValue();
		if(mortalitykgQty!=null){
			if(mortalitykgQty.compareTo(Env.ZERO)==-1){
				FDialog.error(m_WindowNo,  "Error", "Negative/Zero Mortality Kg not allow .");
				return;
			}
			
		}*/
		
		
		int m_ToLocator=getWIPStoreLocators();
		if(m_ToLocator <= 0)//less than or equl
		{
			FDialog.error(m_WindowNo, form, "error", "WIP Store Locator Not Found.");
			isEntered=false;// 29 July 09
			return;
		}
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		issue_qtyMap.clear();
		total_outputMap.clear();
		total_inputMap.clear();
		produce_qtyMap.clear();
		if(m_productList.size()>0)
		{
			Vector productLine10=(Vector)m_productList.get(0);
			int m_Product_ID1=Integer.valueOf( productLine10.get(1)+"").intValue();
			boolean isavl=check_avala_product(m_Product_ID1,recvQty,issueM_Locator_ID);
			if(isavl==false){
				return;
			}
			boolean isfound=false;
			if(!issue_qtyMap.containsKey(m_Product_ID1)){
				issue_qtyMap.put(m_Product_ID1, recvQty);
			}
			else{
				BigDecimal prevQty=(BigDecimal)issue_qtyMap.get(m_Product_ID1);
				BigDecimal reqQty1=recvQty.add(prevQty);
				issue_qtyMap.put(m_Product_ID1, reqQty1);
			}
			
			if(!total_inputMap.containsKey(m_Product_ID1)){
				total_inputMap.put(m_Product_ID1, recvQty);
			}
			for(int i=0;i<m_productList.size();i++){
				
				Vector productLine=(Vector)m_productList.get(i);				
				int m_Product_ID=Integer.valueOf( productLine.get(2)+"").intValue();
				MProduct m_conproduct = new MProduct(Env.getCtx(), m_Product_ID, get_TrxName());
				int m_consumeProduct=Integer.valueOf( productLine.get(1)+"").intValue();
				
				WNumberEditor outputQtyed = (WNumberEditor)m_qtyList.get(i);
				BigDecimal outputQty=(BigDecimal)outputQtyed.getValue();
				
				if(outputQty==null || outputQty.signum()==0){
					continue;
				}
				if(outputQty.signum()==-1){
					FDialog.error(m_WindowNo,  "Error", "Negative/Zero Output(KG) not allow .<br> Product"
							+ " ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return;
				}
				isfound=true;
				
				WNumberEditor outputpcsed = (WNumberEditor)m_qtypcs.get(i);
				BigDecimal outputpcs=(BigDecimal)outputpcsed.getValue();
				
				Textbox batchno = (Textbox)batchList.get(i);
				String bac=batchno.getText();
				if(bac.length()<1){
					FDialog.error(m_WindowNo,  "Error", "Batch No not Found .<br> Product"
							+ " ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return;
				}
				
				
				WDateEditor dateField1 = (WDateEditor)gundate.get(i);
				Timestamp DateTrx1 = (Timestamp)dateField1.getValue();
				
				if(DateTrx1==null){
					FDialog.error(m_WindowNo,  "Error", "Experity not Found .<br> Product"
							+ " ("+m_conproduct.getValue()+") "+m_conproduct.getName());
					return;
				}
				
				if(!issue_qtyMap.containsKey(m_Product_ID)){
					issue_qtyMap.put(m_Product_ID, outputQty);
				}
				else{
					BigDecimal prevQty=(BigDecimal)issue_qtyMap.get(m_Product_ID);
					BigDecimal reqQty1=outputQty.add(prevQty);
					issue_qtyMap.put(m_Product_ID, reqQty1);
				}
				
				if(!issue_qtyMap.containsKey(m_consumeProduct)){
					issue_qtyMap.put(m_consumeProduct, outputQty.negate());
				}
				else{
					BigDecimal prevQty=(BigDecimal)issue_qtyMap.get(m_consumeProduct);
					BigDecimal reqQty1=outputQty.negate().add(prevQty);
					issue_qtyMap.put(m_consumeProduct, reqQty1);
				}
				
				if(!produce_qtyMap.containsKey(m_Product_ID)){
					produce_qtyMap.put(m_Product_ID, outputQty);
				}
				else{
					BigDecimal prevQty=(BigDecimal)produce_qtyMap.get(m_Product_ID);
					BigDecimal reqQty1=outputQty.add(prevQty);
					produce_qtyMap.put(m_Product_ID, reqQty1);
				}
				
				
				
				int serial=Integer.valueOf( productLine.get(0)+"").intValue();
				if(!total_outputMap.containsKey(serial)){
					total_outputMap.put(serial, outputQty);
				}
				else{
					BigDecimal prevQty=(BigDecimal)total_outputMap.get(serial);
					BigDecimal reqQty1=outputQty.add(prevQty);
					total_outputMap.put(serial, reqQty1);
				}
				
				
			}
			if(!isfound){
				FDialog.error(m_WindowNo,  "Error", "No Receiving Output(KG) found");
				return;
			}
			
		}
		else{
			FDialog.error(m_WindowNo,  "Error", "NO Receiving Product found");
			return;
		}
		if(!isInsufficient)
		{
			
		}
		else
		{
			

			info="";
			//save MProduction 
			M_Production_ID=0;
			Savepoint sp1 = null;
			X_T_Slaughtering slt=null;
			int T_Slaughtering_ID=0;
			Boolean iscommit=true;
			try
			{      	
				trx = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);		      	
		      	trx.start();
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Receive Not Save");
					return;
				}

		      	boolean FinalClose=true;
			   if(trx.isActive())
			   {
				//set_TrxName(trx.getTrxName());   
				
				
				int M_ProductionPlan_ID=0;
				int previousSerial=0;
				int totalSerial=0;
				MProduction mp=null;
				String DocNo="";
				ArrayList fifodata=new ArrayList();
					for(int i=0;i<m_productList.size() && iscommit;i++){
						M_ProductionPlan_ID=0;
						Vector productLine=(Vector)m_productList.get(i);				
						int m_Product_ID=Integer.valueOf( productLine.get(2)+"").intValue();
						MProduct m_conproduct = new MProduct(Env.getCtx(), m_Product_ID, get_TrxName());
						int m_consumeProduct=Integer.valueOf( productLine.get(1)+"").intValue();
						MProduct m_conproduct1 = new MProduct(Env.getCtx(), m_consumeProduct, get_TrxName());
						WNumberEditor outputQtyed = (WNumberEditor)m_qtyList.get(i);
						BigDecimal outputQty=(BigDecimal)outputQtyed.getValue();
						if(outputQty==null || outputQty.signum()==0){
							continue;
						}
						WNumberEditor outputpcsed = (WNumberEditor)m_qtypcs.get(i);
						BigDecimal outputpcs=(BigDecimal)outputpcsed.getValue();

						Textbox batchno = (Textbox)batchList.get(i);
						String bac=batchno.getText();
						WDateEditor dateField1 = (WDateEditor)gundate.get(i);
						Timestamp DateTrx1 = (Timestamp)dateField1.getValue();
						int serial=Integer.valueOf( productLine.get(0)+"").intValue();
						if(previousSerial!=serial && previousSerial!=0){
							if(mp !=null && iscommit==true )
							{	
								mp.setDocAction(mp.DOCACTION_Complete);
								//mp.setDocStatus(mp.DOCSTATUS_Completed);
								FinalClose=false;
								//String status = mp.completeIt();
								boolean status = mp.processIt(mp.DOCACTION_Complete);
								if(status==false){
									info="Error:"+info +Msg.translate(ctx,mp.getProcessMsg());
									info=info+"<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
									iscommit=false;
								}
								if(!mp.save())
								{
									iscommit=false;
									info=info+"Error :Not Saved Production";
								}
							}
							else{
								iscommit=false;
							}
						}
						if(previousSerial!=serial && iscommit){
							FinalClose=true;
							Timestamp now = new Timestamp(System.currentTimeMillis());
							mp=null;
							mp=new MProduction(Env.getCtx(),0,get_TrxName());
							String productionName="production-"+now;
							String descriptn= (String)descriptiont.getValue();
							mp.setDescription(descriptn+" "+now);
							mp.setName(productionName);
							mp.setMovementDate(DateTrx);
							mp.setAD_Org_ID(AD_Org_ID);
							mp.set_ValueOfColumn("IsCreated", true);
							//mp.setM_Product_ID(m_Product_ID);
							mp.setProductionQty(outputQty);
							mp.setIsUseProductionPlan(true);
							boolean isSaveProduction=mp.save();
							M_Production_ID=mp.getM_Production_ID();
							if(!isSaveProduction)
							{
								iscommit=false;
								info="Error :Not Saved Production";
							}
							else{
								previousSerial=serial;
								DocNo=DocNo+" <br>Document No: "+mp.getDocumentNo();
							}
							if(T_Slaughtering_ID<1){
								slt=new X_T_Slaughtering (Env.getCtx(),0,get_TrxName());
								slt.setDateConfirm(DateTrx);
								slt.setAD_Org_ID(AD_Org_ID);
								slt.setrecvlivebirdkg(recvQty);
								slt.setrecvlivebirdpcs(Env.ZERO);
								slt.setmortalitypcs(Env.ZERO);
								slt.setmortalitykg(Env.ZERO);
								slt.setM_Production_ID(M_Production_ID);
								String descriptn1= m_conproduct.getValue()+"-"+m_conproduct.getName();
								slt.setDescription(descriptn1);
								if(!slt.save())
								{
									iscommit=false;
									info=info+"Error :T_Slaughtering Not Saved Production";
								}
								else{
									T_Slaughtering_ID=slt.get_ID();
								}
								
							}
						}
						
						if(iscommit!=true){
							continue;
						}
						if(fifodata!=null && iscommit){
							if(fifodata.size()>0){
								Vector productAttributeSetInstance=(Vector)fifodata.get(0);
								int consumeItem=(Integer) productAttributeSetInstance.get(4);
								if(consumeItem!=m_consumeProduct){
									fifodata=new ArrayList();
									fifodata=getProductFifoAttribute(m_consumeProduct,issueM_Locator_ID);
								}	
							}
							else{
								fifodata=new ArrayList();
								fifodata=getProductFifoAttribute(m_consumeProduct,issueM_Locator_ID);
							}
						}
						else{
							fifodata=new ArrayList();
							fifodata=getProductFifoAttribute(m_consumeProduct,issueM_Locator_ID);
						}
						MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,get_TrxName());
						mprodPlan.setM_Production_ID(M_Production_ID);
						mprodPlan.setM_Product_ID(m_Product_ID);
						mprodPlan.setM_Locator_ID(m_ToLocator);
						mprodPlan.setAD_Org_ID(AD_Org_ID);
						mprodPlan.setLine(i+11);
						mprodPlan.setProductionQty(outputQty);
						boolean isSaveProductionPlan=mprodPlan.save();
						if(!isSaveProductionPlan){
							MProduct bproduct=new MProduct(Env.getCtx(),m_Product_ID,null);
							info=info+"Error :mprodPlan Not Saved.<br>Produce Product Name: "+bproduct.getName();
							iscommit=false;
						}
						X_T_SlaughteringDetails sltd=new X_T_SlaughteringDetails (Env.getCtx(),0,get_TrxName());
						sltd.setAD_Org_ID(AD_Org_ID);
						sltd.setM_Product_ID(m_Product_ID);
						sltd.setquantity(outputQty);
						sltd.setpcs(outputpcs);
						sltd.setT_Slaughtering_ID(T_Slaughtering_ID);
						if(!sltd.save())
						{
							iscommit=false;
							info=info+"Error :T_SlaughteringDetails Not Saved Production";
						}
						
						
						M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();
						MProductionLine mprodLine =null;
						int M_ProductionLine_ID=0;
						if(iscommit==true) 
						{
							MProduct product=new MProduct(Env.getCtx(),m_Product_ID,get_TrxName());
							/*
							int M_AttributeSetInstance_ID1 =0;
							MAttributeSet mAttributeSet=product.getAttributeSet();
							MAttributeSetInstance ats=new MAttributeSetInstance(Env.getCtx(), 0,get_TrxName());
							ats.setAD_Org_ID(AD_Org_ID);
							ats.setM_AttributeSet_ID(1000001);
							ats.setLot(bac);						      
							
							DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
							Date date = new Date(DateTrx1.getTime());
							SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");  
						    String strDate= formatter.format(date);
							ats.setGuaranteeDate(DateTrx1);
							ats.setDescription(bac+"_«"+bac+"»_"+strDate);
							boolean isSaveAttributeSetInstance = ats.save();
							if (!isSaveAttributeSetInstance) {
								MProduct bproduct=new MProduct(Env.getCtx(),m_Product_ID,null);
								iscommit=false;
								info=info+"Error :Attribute SetInstance Not Saved.<br>Produce Product Name: "+bproduct.getName();
							} 
							*/
							MAttributeSet mAttributeSet = product.getAttributeSet();
							MAttributeSetInstance mAttributeSetInstance1 = new MAttributeSetInstance(Env.getCtx(), 0, get_TrxName());
							String desc =bac+"_"+ DateTrx1.toString().substring(0, 10);
							mAttributeSetInstance1.setDescription(desc);
							mAttributeSetInstance1.setMAttributeSet(mAttributeSet);
							mAttributeSetInstance1.setGuaranteeDate(DateTrx1);
							boolean isSaveAttributeSetInstance =mAttributeSetInstance1.save();
							if (!isSaveAttributeSetInstance) {
								MProduct bproduct=new MProduct(Env.getCtx(),m_Product_ID,null);
								iscommit=false;
								info=info+"Error :Attribute SetInstance Not Saved.<br>Produce Product Name: "+bproduct.getName();
							} 
	
							mprodLine = new MProductionLine (Env.getCtx(),0,get_TrxName());
							mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
							mprodLine.setM_Product_ID(m_Product_ID);
							mprodLine.setM_Locator_ID(m_ToLocator);
							mprodLine.setAD_Org_ID(AD_Org_ID);
							mprodLine.setDescription("M_Production_ID="+M_Production_ID);
							mprodLine.setMovementQty(outputQty);
							mprodLine.setProcessed(false);
							mprodLine.setLine(10);
							//mprodLine.setM_Production_ID(M_Production_ID);
							
							int M_AttributeSetInstance_ID=mAttributeSetInstance1.get_ID();
							mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							if(!mprodLine.save()){
								MProduct bproduct=new MProduct(Env.getCtx(),m_Product_ID,null);
								iscommit=false;
								info=info+"Not Saved Productionline.<br>Produce Product Name: "+bproduct.getName();
							}
							BigDecimal tt=mprodLine.getMovementQty();
							System.out.println();
						}
						
						if(iscommit==true){
							BigDecimal inputQty=Env.ZERO;
							BigDecimal totinputQty=Env.ZERO;
							BigDecimal totOutputQty=Env.ZERO;
							if(total_inputMap.containsKey(m_consumeProduct)){
								totinputQty=(BigDecimal)total_inputMap.get(m_consumeProduct);
							}
							else{
								if(produce_qtyMap.containsKey(m_consumeProduct)){
									totinputQty=(BigDecimal)produce_qtyMap.get(m_consumeProduct);
									
								}
							}
							if(totinputQty.signum()<1){
								MProduct bproduct=new MProduct(Env.getCtx(),m_consumeProduct,get_TrxName());
								iscommit=false;
								info=info+"Input not Found <br>Consume Product Name: "+bproduct.getName();
							}
							
							if(total_outputMap.containsKey(serial)){
								totOutputQty=(BigDecimal)total_outputMap.get(serial);
								
							}
							inputQty=totinputQty.divide(totOutputQty, 6, BigDecimal.ROUND_HALF_UP);
							inputQty=inputQty.multiply(outputQty);
							
							BigDecimal totamt=Env.ZERO;
							BigDecimal confumptionPerLineqty=Env.ZERO;
							BigDecimal neededqty=inputQty;
							Boolean amt_ok=false;
							BigDecimal MovementQty=Env.ZERO;
							int count=2;
							if(fifodata.size()!=0){
								for(int j=0;(j<fifodata.size())&& (neededqty.compareTo(Env.ZERO)==1)&& iscommit!=false;j++)
								{
									Vector productAttributeSetInstance=(Vector)fifodata.get(j);
									BigDecimal getavlqty=(BigDecimal) productAttributeSetInstance.get(3);
									MProduct pr = new MProduct(Env.getCtx(), m_consumeProduct, get_TrxName());
									getavlqty=getavlqty.setScale(pr.getUOMPrecision(), BigDecimal.ROUND_HALF_UP);
									if(getavlqty.signum() == 0){
										continue;
									}
									if(getavlqty.compareTo(neededqty)==1){
										MovementQty=neededqty;
										neededqty=Env.ZERO;
										amt_ok=true;
										getavlqty=getavlqty.subtract(MovementQty);
										productAttributeSetInstance.set(3, getavlqty);
									}
									else{
										MovementQty=getavlqty;
										neededqty=neededqty.subtract(getavlqty);
										fifodata.remove(j);
										j--;
									}
									int M_AttributeSetInstance_ID=(Integer) productAttributeSetInstance.get(1);
									mprodLine = new MProductionLine (Env.getCtx(),0,get_TrxName()); 
									mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
									mprodLine.setM_Product_ID(m_consumeProduct);
									mprodLine.setM_Locator_ID(m_ToLocator);
									mprodLine.setAD_Org_ID(AD_Org_ID);
									mprodLine.setDescription("M_Production_ID="+M_Production_ID); 
									//mprodLine.setQtyUsed(MovementQty);
									mprodLine.setMovementQty(MovementQty.negate());
									confumptionPerLineqty=confumptionPerLineqty.add(MovementQty);
									mprodLine.setProcessed(false);
									mprodLine.setM_Production_ID(M_Production_ID);
									mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
									mprodLine.setLine((count)*10);
									count++;
									//mprodLine.setIsEndProduct(true);
									
									if (!mprodLine.save())
									{	
										MProduct bproduct=new MProduct(Env.getCtx(),m_consumeProduct,get_TrxName());
										iscommit=false;
										info=info+"Not Saved Productionline.<br>Consume Product Name: "+bproduct.getName();
									}
									BigDecimal tt=mprodLine.getMovementQty();
									//System.out.println();
								}
							}
						else{
							MProduct bproduct=new MProduct(Env.getCtx(),m_consumeProduct,get_TrxName());
							iscommit=false;
							info=info+"Not In inventory.<br>Consume Product Name: "+bproduct.getName();
						}
						if(neededqty.compareTo(Env.ZERO)!=0)
						{
							MProduct bproduct=new MProduct(Env.getCtx(),m_consumeProduct,get_TrxName());
							iscommit=false;
							info = info+"<br><font color=red> <br> During Production, Consume Product Not Avilable. "
									+ "<br> Consume Product Name: "+bproduct.getName()+""
											+ "<br> Qty Needed: "+neededqty
											+"</font>";
						}
						else if(confumptionPerLineqty.abs().compareTo(outputQty.abs())!=1)
						{
							
							MProduct prodproduct=new MProduct(Env.getCtx(),m_Product_ID,get_TrxName());
							MProduct bproduct=new MProduct(Env.getCtx(),m_consumeProduct,get_TrxName());
							iscommit=false;
							info = info+"<br><font color=red> <br> During Production, Consume Product Qty Should be grether then Produce Product"
									+ "<br> Produce Product Name: "+prodproduct.getName()
									+ "<br> Produce Product Qty: "+outputQty.abs()
									+ "<br> Consume Product Name: "+bproduct.getName()
									+ "<br> Consume Product Qty: "+confumptionPerLineqty.abs()
									+"</font>";
						}
					}
					
				  }
					if(mp !=null && iscommit==true && FinalClose)
					{	
						mp.setDocAction(mp.DOCACTION_Complete);
						//mp.setDocStatus(mp.DOCSTATUS_Completed);
						FinalClose=false;
						//String status = mp.completeIt();
						boolean status = mp.processIt(mp.DOCACTION_Complete);
						if(status==false){
							info="Error:"+info +Msg.translate(ctx,mp.getProcessMsg());
							info=info+"<font color=red> Error :Production id:"+M_Production_ID+" Not Saved.Plese Give entry Again.</font>";
							iscommit=false;
						}
						if(!mp.save())
						{
							iscommit=false;
							info="Error:"+info +Msg.translate(ctx,mp.getProcessMsg());
							info=info+"Error :Not Saved Production";
						}
					}
					else{
						iscommit=false;
					}
					if(previousSerial<1 && iscommit){
						iscommit=false;
						info = info+"<br><font color=red>Error: Should Be Enter Dressed Chicken And Product Parts Quantity</font>";
					}
					if(iscommit==false )
					{
						try {
							trx.rollback();
						}
						catch (Exception e1) {
							System.out.println("trx Rollback Excep"
									+ e1.getMessage());
						}
		
						info = info+"<br><font color=red>Error: Production Document Not Saved. Please try again.</font>";
		
					}
					else
					{
						iscommit=trx.commit();
						if(!iscommit){
							try {
								trx.rollback();
							}
							catch (Exception e1) {
								System.out.println("trx Rollback Excep"
										+ e1.getMessage());
								info ="<br><font color=red>Error:"+e1.getMessage()+"</font>";
							}
							info ="<br><font color=red>Error: Production Document Not Saved. Please try again.</font>";
						}
						else{
							info=info+" "+DocNo+" Save Successfully";
						}
						
						try 
						{
							SessionManager.getAppDesktop().closeActiveWindow();
						} 
						catch (Exception e3) 
						{
							System.out.println("Active Desktop closing exception e3:::"
									+ e3.getMessage());
						}
					}
			}
			else 
			{
				System.out.println("Error :Transaction "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			}
  
			}
			catch(Exception e)
			{
				System.out.println("feed production order exception "+e.getMessage());
				info="<br><font color=red> Error :Production id:"+M_Production_ID+" Not Saved. Plese Give entry Again.<br>"+e.getMessage()+"</font>";
				try {
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				
			}
			finally
			{
				FDialog.info(m_WindowNo, form, info);
				if(trx != null)
				  trx.close();
			}
			//System.out.print("isSaveProduction:::"+isSaveProduction+"---isSaveProductionPlan::"+isSaveProductionPlan+"---lineCount:::"+lineCount);
		}
		
	}

	/**************************************************************************
	 * 	clear XtaProdSubPanel
	 * 	Called when changing Product
	 */
	private void clearXtaProdSubPanel ()
	{
		//remove view
		xtaProdSubPanel.getChildren().clear();
		xtaProdSubPanel.invalidate();
		//remove elements of extraProductList 
		extraProductList.clear();
		enableOK();
	}	//	clearXtaProdSubPanel
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
	}   //  vetoableChange

	
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialProduction))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	private String isAvailableProducts() throws Exception
	{
		boolean isAvailable=true;
		//HashMap hm=new HashMap();
		HashMap hm=new HashMap();
		Vector v=new Vector();
		String isShortage="N";
		String productIdStr="";
		//HashMap totalQtyMap=new HashMap(); // 02 July 09 -----03 Sep 09
		totalQtyMap=new HashMap(); // 03 sep 
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				BigDecimal qty = null;//new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
				int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
				MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID_For_BOM,null);
				productIdStr=productIdStr+M_Product_ID_For_BOM+",";
					v=new Vector();
					v.add(0,bproduct.getValue());
					v.add(1,bproduct.getName());
					v.add(2,qty);
					
					v.add(3,Env.ZERO);//avl qty
					//v.add(4,""+Env.ZERO);//shortage qty
					//v.add(5,"N"); //is shortage

					v.add(4,""+qty.negate());//shortage qty
					
					//code change 10 May
					BigDecimal avlQty=Env.ZERO;
					BigDecimal givenQty=qty;
					BigDecimal shortageQty=avlQty.subtract(givenQty);
					if(shortageQty.compareTo(Env.ZERO)==-1)
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######if################----");
						isShortage="Y";
						//isAvailable=false;
					}
					else
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"#######else###############----");
						isShortage="N";
					}
					v.add(5,isShortage); //is shortage

				hm.put(""+M_Product_ID_For_BOM, v);
				
				// 02 July 09
				BigDecimal qty1=Env.ZERO;
				if(totalQtyMap.containsKey(""+M_Product_ID_For_BOM))
				{
				    String qtyStr=(String)totalQtyMap.get(""+M_Product_ID_For_BOM);
				    qty1=new BigDecimal(qtyStr);
				    qty1=qty.add(qty);
				}
				else
				{
					 qty1=qty;
				}
				totalQtyMap.put(""+M_Product_ID_For_BOM,""+qty1);								
			}
		}
		
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			for(int i=0;i<extraProductList.size();i++ )
			{
				Vector v_m=(Vector)extraProductList.get(i);
				if(v_m !=null)
				{
					String s="";
					BigDecimal extraQnty=Env.ZERO;
					Object productAttribute1Value=null;
					int productId=0;
					for (int k=0;k<v_m.size();k++)
					{
						if(k==2)
						{
							Textbox extraproductQty2 = new Textbox();
							extraproductQty2=(Textbox)v_m.get(k);
							extraQnty =new BigDecimal(extraproductQty2.getValue());
						}
						else if(k==4)
						{
							productId=Integer.parseInt((String)v_m.get(k));
						}
					}
					productIdStr=productIdStr+productId+",";
					MProduct bproduct=new MProduct(Env.getCtx(),productId,null);
					v=new Vector();
					v.add(0,bproduct.getValue());
					v.add(1,bproduct.getName());
					v.add(2,extraQnty);
					
					v.add(3,Env.ZERO); //avl qty
//					v.add(4,""+Env.ZERO); //shortage qty 
//					v.add(5,"N"); // is shortage
					//12 april code change
					v.add(4,""+extraQnty.negate()); //shortage qty
					
					//code change 10 May
					//v.add(5,"Y"); // is shortage
					BigDecimal avlQty=Env.ZERO;
					BigDecimal givenQty=extraQnty;
					BigDecimal shortageQty=avlQty.subtract(givenQty);
					if(shortageQty.compareTo(Env.ZERO)==-1)
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######if################----");
						isShortage="Y";
						//isAvailable=false;
					}
					else
					{
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"#######else###############----");
						isShortage="N";
					}
					v.add(5,isShortage); //is shortage
					

				hm.put(""+productId, v);

				// 02 July 09
				BigDecimal qty=Env.ZERO;
				if(totalQtyMap.containsKey(""+productId))
				{
				    String qtyStr=(String)totalQtyMap.get(""+productId);
				    qty=new BigDecimal(qtyStr);
				    qty=qty.add(extraQnty);
				}
				else
				{
					 qty=extraQnty;
				}
				totalQtyMap.put(""+productId,""+qty);								
					//System.out.println("s="+s+"-----extraQnty::"+extraQnty+"---productAttribute1Value::"+productAttribute1Value+"-----productId::---"+productId);
				}
			}
		}
		
		if(!productIdStr.equals(""))
		{
			productIdStr=productIdStr.substring(0, productIdStr.length()-1);
		}
		
		//System.out.println("hm1############################################::"+hm);
		
		int count=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
//		sql.append(
//				"SELECT"+ 
//				//-- Product
//				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
//				//--  Locator
//				" s.M_Locator_ID, "+// 4
//				//-- Storage
//				" s.QtyOnHand-s.QtyReserved AS QtyAvailable" +
//				" FROM M_Storage s"+
//				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
//				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
//				" WHERE " +
//				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
//				" AND s.M_Product_ID in ("+productIdStr+")" +
//				"order by p.Value"
//				);
		
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,"+  //1
				//-- Storage
				//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable" + //2
				" coalesce(sum(s.qtyonhand), 0) AS QtyAvailable" + //2  19 Nov 09
				" FROM M_Storage s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" WHERE " +
				"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
				" AND s.M_Product_ID in ("+productIdStr+")" +
				" group by s.M_Product_ID" 
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					count++;
					int product_id=rs.getInt(1);
					String avlQty_str=rs.getString(2);
					if(hm.containsKey(""+product_id))
					{
						//System.out.println("--match###############################----");
					    v=(Vector)hm.get(""+product_id);
					    BigDecimal avlQty=new BigDecimal(avlQty_str);
					    BigDecimal givenQty=(BigDecimal)v.get(2);
					    shortageQty=avlQty.subtract(givenQty);
						//v.add(3,productQty);
//					    v.add(3,avlQty);
//						v.add(4,""+shortageQty);
//					    v.add(5,isShortage);						
					    
					  //code change 10 May
					    v.set(3,avlQty);
						v.set(4,""+shortageQty);

						
						//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######################----");
						if(shortageQty.compareTo(Env.ZERO)==-1)
						{
							//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"######if################----");
							isShortage="Y";
							//isAvailable=false;
						}
						else
						{
							//System.out.println("--shortageQty.compareTo(Env.ZERO)::"+shortageQty.compareTo(Env.ZERO)+"#######else###############----");
							isShortage="N";
						}
						v.set(5,isShortage);						
						hm.put(""+product_id, v);
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		//System.out.println("isAvailable1::"+isAvailable);
		
		if(count==0)
		{
			isAvailable=false;
		}
		
		//System.out.println("isAvailable2::"+isAvailable);
		
		Iterator iterator = hm.keySet().iterator();
		while( iterator. hasNext() )
		{
			String key=(String)iterator.next();
			v=(Vector)hm.get(key);
			isShortage=(String)v.get(5);
			if(isShortage.equals("Y"))
			{
				isAvailable=false;
				break;
			}
		}
		
		//System.out.println("isAvailable3::"+isAvailable);
		//System.out.println("hm@@@@@@@@@@@@@@@@@@@@@@@@@@@@@::"+hm);
		
		String shortage_msg="";

		if(!isAvailable)
		{
			shortage_msg="<table border='1'><tr><td><font size=1>Product</font></td><td><font size=1>ShortageQty</font></td></tr>";
			//Iterator iterator = hm.keySet().iterator();
			iterator = hm.keySet().iterator();
			while( iterator. hasNext() )
			{
				String key=(String)iterator.next();
				v=(Vector)hm.get(key);
				isShortage=(String)v.get(5);
				if(isShortage.equals("Y"))
				{
					String prodValue=(String)v.get(0);
					String prodName=(String)v.get(1);
					BigDecimal givenQty=(BigDecimal)v.get(2); // 13 June 10
					String shortageQty_str=(String)v.get(4);
					if(shortageQty_str.equals("0"))
					{
						continue;
					}
					// 13 June 10
					if(givenQty.compareTo(Env.ZERO)==0)
					{
						System.out.println("givenQty.compareTo(Env.ZERO):::"+givenQty.compareTo(Env.ZERO));
						continue;
					}
					else
					{
						System.out.println("ELSEEE givenQty.compareTo(Env.ZERO):::"+givenQty.compareTo(Env.ZERO));
					}
					shortage_msg=shortage_msg+"<tr><td><font size=-2>"+prodValue+"["+prodName+"]</font></td><td><font size=-2>"+shortageQty_str+"</font></td></tr>";
				}
			}
			shortage_msg=shortage_msg+"</table>";
		}	
		//System.out.println("shortage_msg::"+shortage_msg);
		//return isAvailable;
		givenProductList_hm=hm;
		
		// 02 July 09
		if(shortage_msg.equals(""))
		{
			//System.out.println("IF shortage_msg.equals::"+shortage_msg.equals(""));
			shortage_msg=checkTotalQty(totalQtyMap);	
		}
		else
		{
			//System.out.println("ELSE shortage_msg.equals::"+shortage_msg.equals(""));
			// 13 June 10
			if(shortage_msg.equals("<table border='1'><tr><td><font size=1>Product</font></td><td><font size=1>ShortageQty</font></td></tr></table>"))
			{
				shortage_msg="";
			}

		}

		return shortage_msg;
	}	//
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	/*
	 *  @author Muntasim 
	 *  @date: 01 July 09
	 */
	private String checkTotalQty(HashMap hm) throws Exception
	{
		//System.out.println("checkTotalQty:hm::"+hm);
		String shortage_msg="";
		String productIdStr="";
		Iterator iterator = hm.keySet().iterator();
		while( iterator. hasNext() )
		{
			productIdStr=productIdStr+iterator.next()+",";
		}
		
		if(!productIdStr.equals("") && productIdStr.endsWith(","))
		{
			productIdStr=productIdStr.substring(0, productIdStr.length()-1);
		}
		if(!productIdStr.equals(""))
		{
			int count=0;
			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			sql = new StringBuffer("");
			sql.append(
					"SELECT"+ 
					//-- Product
					" s.M_Product_ID,"+  //1
					//-- Storage
					//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable" + //2
					" coalesce(sum(s.qtyonhand), 0) AS QtyAvailable" + //2  19 Nov 09
					" FROM M_Storage s"+
					" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
					" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
					" WHERE " +
					"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+" " +
					" AND s.M_Product_ID in ("+productIdStr+")" +
					" group by s.M_Product_ID" 
					);
			System.out.println("checkTotalQty sql.toString()$$$$$$$$$$$$::"+sql.toString());
			log.fine("InvSQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					BigDecimal shortageQty=Env.ZERO;
					shortage_msg="<table border='1'><tr BGCOLOR='#87AFC7'><td><font size=1>Product<font></td><td><font size=1>TotalRequiredQty</font></td><td><font size=1>ShortageQty</font></td></tr>";
					while (rs.next())
					{
						count++;
						int product_id=rs.getInt(1);
						String avlQty_str=rs.getString(2);
						//System.out.println("--avlQty_str::----"+avlQty_str);
						BigDecimal reqQty=Env.ZERO;
						BigDecimal avlQty=new BigDecimal(avlQty_str);
						if(hm.containsKey(""+product_id))
						{
							String reqQty_str=(String)hm.get(""+product_id);
						    reqQty=new BigDecimal(reqQty_str);
						}
						//13 June 10
						if(reqQty.compareTo(Env.ZERO)==1)
						{	
						    shortageQty=avlQty.subtract(reqQty);
							if(shortageQty.compareTo(Env.ZERO)==-1)
							{
								MProduct product=new MProduct(Env.getCtx(),product_id,null);
								String productValue=product.getValue();
								String prodName=product.getName();
								shortage_msg=shortage_msg+"<tr><td><font size=-2>"+productValue+"["+prodName+"]</font></td><td><font size=-2>"+reqQty+"</font></td><td><font size=-2>"+shortageQty+"</font></td></tr>";
							}
						}
					}
				rs.close();
				pstmt.close();
				shortage_msg=shortage_msg+"</table>";
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
		
		if(shortage_msg.equals("<table border='1'><tr BGCOLOR='#87AFC7'><td><font size=1>Product<font></td><td><font size=1>TotalRequiredQty</font></td><td><font size=1>ShortageQty</font></td></tr></table>"))
		{
			shortage_msg="";
		}
		//System.out.println("shortage_msg::"+shortage_msg);
		return shortage_msg;
	}	//
	
	
	/*
	 * Delete alll the records as an error has been occured.
	 */
	

	private boolean deleteAllRecords() throws Exception 
	{
		boolean retVal=false;
		String sql="";
		sql = " DELETE  FROM M_ProductionLine "
			+ " WHERE M_ProductionLine_ID in "
			+ "("+M_Production_ID+")";
		System.out.println("sql::"+sql);
		DB.executeUpdate(sql, null);
		sql = " DELETE  FROM M_ProductionPlan "
			+ " WHERE M_Production_ID in "
			+ "("+M_Production_ID+")";
		System.out.println("sql::"+sql);
		DB.executeUpdate(sql, null);
		sql = " DELETE  FROM M_Production "
			+ " WHERE M_Production_ID in "
			+ "("+M_Production_ID+")";
		System.out.println("sql::"+sql);
		DB.executeUpdate(sql, null);
		return retVal;
	}
	
	/**
	 *  Check if Line is created
	 *  
	 *  @author Muntasim
	 *  @date 01 Sep 09
	 */
	private boolean isLineCreated(int headerId) throws Exception
	{
		boolean isCreated=false;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT"+
				" m_productionline_id " +
				" from " +
				" m_productionline " +
				" where " +
				" m_productionplan_id " +
				"	in " +
				"	(select m_productionplan_id from  m_productionplan  " +
				"		where " +
				" 	M_Production_ID="+headerId+")" +
				"");
		System.out.println("isLineCreated sql::"+sql.toString());
		log.fine("isLineCreated SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					isCreated=true;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return isCreated;
	}
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	public ArrayList getProductFifoAttribute(int m_pro_ID,int issueM_Locator_ID)
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		ArrayList data=new ArrayList();
		data.clear();
		sql = new StringBuffer("");
		sql.append(" SELECT s.M_Locator_ID, s.M_AttributeSetInstance_ID, (select guaranteedate from M_AttributeSetInstance attr where attr.M_AttributeSetInstance_ID = s.M_AttributeSetInstance_ID) as guaranteedate, trunc(coalesce(s.qtyonhand,0),6) AS QtyAvailable"
				+ " FROM M_Storageonhand s "
				+" WHERE "
				+" s.M_Product_ID = " +m_pro_ID
				+" AND s.m_locator_id in("+issueM_Locator_ID+
				" )"
				+" and s.M_AttributeSetInstance_ID > 0 "
				+" AND trunc(s.qtyonhand,5)>0 "
				+" order by guaranteedate, M_AttributeSetInstance_ID");
		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if((rs.getBigDecimal(4)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getDate(3));
					line.add(rs.getBigDecimal(4));
					line.add(m_pro_ID);
					//System.out.println("request Product----------------------"+line);
					data.add(line);	
					}
				      
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			//log.log(Level.SEVERE, sql.toString(), e);
		}
	
		return data;
	}
	
	@Override
	public ADForm getForm() {
		// TODO Auto-generated method stub
		return form;
	}
	public BigDecimal getCurrentcost(MProduct mp, String trxName) {
		//
		int M_CostElement_ID = DB.getSQLValue(trxName,
				"SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="
						+ mp.getAD_Client_ID());
		if (M_CostElement_ID < 1) {
			FDialog.error(m_WindowNo, form, "Error", "Cost Element 'Material' Not Found");
			throw new AdempiereException(Msg.getMsg(trxName, "Cost Element 'Material' Not Found"));
		}
		BigDecimal cost = Env.ZERO;
		String sql = "select coalesce((currentcostprice+currentcostpricell),0) from M_cost" + " where  ad_client_id = "
				+ mp.getAD_Client_ID() + " and ad_org_id=" + AD_Org_ID + " and m_product_id= " + mp.getM_Product_ID()
				+ " and M_CostElement_ID=" + M_CostElement_ID;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql, trxName);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				cost = rs.getBigDecimal(1);
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		return cost;
	}
}
