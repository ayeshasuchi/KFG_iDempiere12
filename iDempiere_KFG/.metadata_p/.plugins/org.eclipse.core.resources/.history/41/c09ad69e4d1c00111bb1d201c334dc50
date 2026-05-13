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
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import javax.swing.table.AbstractTableModel;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
//import org.adempiere.webui.component.WStatusBar;
import org.adempiere.webui.editor.WAddProductEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WLocatorEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.adwindow.ADTabpanel;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.compiere.apps.ADialog;
//import org.compiere.apps.ProcessCtl;
//import org.compiere.grid.ed.VAddProductDialog;
//import org.compiere.grid.ed.VNumber;
//import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridTable;
import org.compiere.model.GridWindow;
import org.compiere.model.GridWindowVO;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MLocator;
import org.compiere.model.MLocatorLookup;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.NamePair;
import org.compiere.util.Trx;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.sysnova.webui.factory.Production;
//import org.zkforge.yuiext.grid.Column;
//import org.zkforge.yuiext.grid.Columns;
//import org.zkforge.yuiext.grid.Grid;
//import org.zkforge.yuiext.grid.Row;
//import org.zkforge.yuiext.grid.Rows;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
//mport org.zkoss.zkex.zul.Center;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.zkoss.zul.Separator;



public class WProduction extends Production implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Window No					*/
	//private int m_WindowNo = 0;
	//public int m_WindowNo = 0;

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Line Counter				*/
	private int m_bomLine = 0;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WProduction.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private static final int WINDOW_WIDTH = 600;	//	width of the window
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private WLocatorEditor locatorField;

	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MWindow                 */
	private GridWindow m_mWindow = null;
	
	/** GridController          */
//	private Grid m_gridController = new Grid();
//	private Columns columns = new Columns();
//	private Rows rows = new Rows();
	private ADTabpanel  m_gridController = null;
	
	/** MTab pointer            */
	private GridTab m_mTab = null;

	private MQuery m_staticQuery = null;
	
	//private WStatusBar statusBar = new WStatusBar();
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="ProductionTrx";
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	//private ArrayList<VPAttribute1>	m_attributesetInsList = new ArrayList<VPAttribute1>();
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	
	GridField m_gridField=null;
	
	private Groupbox xtaProdMainPanel = new Groupbox();
	//private Groupbox xtaProdSubPanel = new Groupbox();
	private VerticalBox xtaProdSubPanel = new VerticalBox();
    /** Button to add extra product*/
    private Button addbtn = new Button("AddProduct");
    ArrayList extraProductList=new ArrayList();
	
	/////////////////////////////////////////////////////////////
	
	public WProduction()
	{
		log.info("");
		//m_WindowNo = WindowNo;
		try
		{
			 //this.setStyle("overflow:scroll");
			form.setWidth("100%");
			form.setHeight("100%");
			form.setStyle("width: 100%; height: 100%; overflow:auto");
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			createSelectionPanel(true, true, true);
			//	Center
			createMainPanel();
			dynInit();
			
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}
	
	
	
	/**
	 * 	addXtraProductPanel
	 */
	public void addXtraProductPanel()
	{
		//System.out.println("addXtraProductPanel---------------1");
		xtaProdMainPanel.getChildren().clear();
		Caption caption = new Caption(Msg.translate(Env.getCtx(), "ExtraProduct"));
		xtaProdMainPanel.appendChild(caption);

		//System.out.println("addXtraProductPanel---------------2");
		
		
		xtaProdMainPanel.setWidth("100%");
		
		xtaProdMainPanel.setTop("<b>ExtraProduct</b>");
		xtaProdMainPanel.appendChild(addbtn);
		addbtn.addEventListener(Events.ON_CLICK, this);
		
		form.appendChild(xtaProdMainPanel);
		
		
		//this.appendChild(new Separator());
		form.appendChild(confirmPanel);
		//this.appendChild(new Separator());

		
		
		//System.out.println("reloadXtraProduct---------------1");
		reloadXtraProduct();
		//System.out.println("reloadXtraProduct---------------2");
		
	}

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		
		selectionPanel = null;
		
		if (m_selectionList != null)
			m_selectionList.clear();
		
		m_selectionList = null;
		
		if (m_productList != null)
			m_productList.clear();
		
		m_productList = null;
		
		if (m_qtyList != null)
			m_qtyList.clear();
		
		m_qtyList = null;
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		m_buttonGroups = null;
		
		orgField = null;
		locatorField = null;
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
		//  Locator
		MLocatorLookup locatorLookup = new MLocatorLookup(ctx, m_WindowNo);
		//locatorField = new WLocatorEditor ("M_Locator_ID", false, false, true, locatorLookup);
		locatorField = new WLocatorEditor ("M_Locator_ID", false, false, true, locatorLookup, m_WindowNo);
		//locatorField.addValueChangeListner(this);
	}   //  dynParameter

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	
	public void valueChange(ValueChangeEvent evt) 
	{
	}

	/**
	 *  Dynamic Layout (Grid).
	 * 	Based on AD_Window: Material Transactions
	 */
	private void dynInit()
	{
		m_staticQuery = new MQuery();
		m_staticQuery.addRestriction("AD_Client_ID", MQuery.EQUAL, Env.getAD_Client_ID(Env.getCtx()));
		int AD_Window_ID = 0;		//	Hardcoded
		GridWindowVO wVO = AEnv.getMWindowVO (m_WindowNo, AD_Window_ID, 0);
		
		if (wVO == null)
			return;
		
		m_mWindow = new GridWindow (wVO);
		m_mTab = m_mWindow.getTab(0);
		m_mWindow.initTab(0);
		
		//populateGrid();
		
		
		m_gridController = new ADTabpanel();
		m_gridController.init(null, m_WindowNo, m_mTab, m_mWindow);
		m_gridController.switchRowPresentation();
		//Center center = new Center();
		//mainLayout.appendChild(center);
		//center.setFlex(true);
		//center.appendChild(m_gridController);
		
		m_mTab.setQuery(MQuery.getEqualQuery("1", "2"));
		m_mTab.query(false);
		//statusBar.setStatusLine(" ", false);
		//statusBar.setStatusDB(" ");
	}   //  dynInit


	/*
	private void populateGrid()
	{
		m_gridController.getChildren().clear();
		m_gridController.appendChild(columns);
		m_gridController.appendChild(rows);
		
		columns.getChildren().clear();
		
		Column column = new Column();
		
		AbstractTableModel tableModel = m_mTab.getTableModel();
    	GridField[] gridfields = ((GridTable)tableModel).getFields();
    	
    	for (int i = 0; i < gridfields.length; i++)
    	{
    		if (gridfields[i].isDisplayed())
    		{
    			column = new Column(gridfields[i].getHeader());
    			columns.appendChild(column);
    		}
    	}
    	
	   	rows.getChildren().clear();
    	for (int i = 0; i < tableModel.getRowCount(); i++)
    	{
    		Row row = new Row();
    		
			for (int j = 0; j < tableModel.getColumnCount(); j++)
    		{
				org.zkforge.yuiext.grid.Label lab = new org.zkforge.yuiext.grid.Label();
				
    			Label label = new Label("");
    			
    			if (!gridfields[j].isDisplayed())
    				break;
    			
    			Object obj = tableModel.getValueAt(i, j);
    			
    			if (obj != null)
    			{
	    			if (tableModel.getColumnClass(j).equals(String.class))
	    			{
	    				label.setValue(obj.toString());
	    			}
	    			else if (tableModel.getColumnClass(j).equals(BigDecimal.class))
	    			{
	    				label.setValue(obj.toString());
	    			}
	    			else if (tableModel.getColumnClass(j).equals(Integer.class))
	    			{
	    				if (gridfields[j].isLookup())
	    				{
	    					MLookup lookup = MLookupFactory.get(Env.getCtx(), super.m_windowNo,
	    							0, gridfields[j].getAD_Column_ID(), gridfields[j].getDisplayType());
	    					
	    					NamePair namepair = lookup.get(obj);
	    					
	    					if (namepair != null)
	    						label.setValue(namepair.getName());
	    					else
	    						label.setValue("");
	    				}
	    			}
	    			else if (tableModel.getColumnClass(j).equals(Timestamp.class))
	    			{
	    				SimpleDateFormat dateFormat = DisplayType.getDateFormat(DisplayType.Date);
	    				label.setValue(dateFormat.format((Timestamp)obj));
	    			}
	    			else
	    				label.setValue("Missing Class");
    			}
    			
    			lab = new org.zkforge.yuiext.grid.Label(label.getValue());
    			 row.appendChild(lab);
    		}
    		rows.appendChild(row);
    	}
	}
	
	*/

	/**************************************************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	private void createSelectionPanel (boolean order, boolean invoice, boolean project)
	{
		orgLabel.setValue(Msg.translate(Env.getCtx(), "AD_Org_ID"));
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		Caption caption = new Caption(Msg.translate(Env.getCtx(), "Selection"));

		Hbox boxOrg = new Hbox();
		boxOrg.setWidth("100%");
		boxOrg.setWidths("35%, 75%");
		boxOrg.appendChild(orgLabel);
		boxOrg.appendChild(orgField.getComponent());

		Hbox boxLocator = new Hbox();
		boxLocator.setWidth("100%");
		boxLocator.setWidths("35%, 75%");
		boxLocator.appendChild(locatorLabel);
		boxLocator.appendChild(locatorField.getComponent());

		VerticalBox boxCol1 = new VerticalBox();
		boxCol1.setWidth("100%");
		boxCol1.setWidths("35%,40%,25%");
		boxCol1.appendChild(boxOrg);
		boxCol1.appendChild(boxLocator);
		selectionPanel.appendChild(boxCol1);

		grpSelectionPanel.setWidth("100%");
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		productField.setRows(1);
		productField.setMold("select");

		KeyNamePair[] keyNamePair = getProducts();
		
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		
		Hbox boxProductQty = new Hbox();
		
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		productField.addEventListener(Events.ON_SELECT, this);
		productQty.addEventListener(Events.ON_CHANGE, this);
		
		boxProductQty.setWidth("100%");
		boxProductQty.setWidths("30%, 30%, 10%, 30%");
		boxProductQty.appendChild(lblProduct);
		boxProductQty.appendChild(productField);
		boxProductQty.appendChild(lblQty);
		boxProductQty.appendChild(productQty);
		
		selectionPanel.appendChild(boxProductQty);
		
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	
	private KeyNamePair[] getProducts()
	{
		String sql = "SELECT M_Product_ID, Name "
			+ "FROM M_Product "
			+ "WHERE IsBOM='Y' AND IsVerified='Y' AND IsActive='Y' "
			+ "ORDER BY Name";
	
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Product", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getProducts
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		log.config(": " + m_product);
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		
		
		form.appendChild(new Separator());
		form.appendChild(grpSelectionPanel);
		form.appendChild(new Separator());
		form.appendChild(grpSelectProd);
		form.appendChild(new Separator());
		
		addXtraProductPanel();
		
		//this.appendChild(new Separator());
		//this.appendChild(confirmPanel);
		//this.appendChild(new Separator());
		form.setBorder("normal");
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "SelectProduct"));

		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		
		if (m_product != null && m_product.get_ID() > 0)
		{
			title.setLabel(m_product.getName());
			
			if (m_product.getDescription() != null && m_product.getDescription().length() > 0)
				;//this.setsetToolTipText(m_product.getDescription());
			
			m_bomLine = 0;
			addBOMLines(m_product, m_qty);
		}

		Object orgFieldValue = orgField.getValue();
	    if (orgFieldValue != null && orgFieldValue.toString().length() > 0)
	    {
	    	//System.out.println("---------orgFieldValue------->>>>>"+orgFieldValue);
	    }
		Object locatorFieldvalue = locatorField.getValue();
		if (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)
		{
			//System.out.println("---------locatorFieldvalue------->>>>>"+locatorFieldvalue);
		}
	}	//	createMainPanel

	/**
	 * 	Add BOM Lines to this.
	 * 	Called recursively
	 * 	@param product product
	 * 	@param qty quantity
	 */
	
	private void addBOMLines (MProduct product, BigDecimal qty)
	{
		///MProductBOM[] bomLines = MProductBOM.getBOMLines(product);
	///////////////////shyamal
	int bomID=MPPProductBOM.getBOMSearchKey(product);
	MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, product.get_TrxName());
	MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
	/////end////////////
		
		for (int i = 0; i < bomLines.length; i++)
		{
			grpSelectProd.appendChild(new Separator());
			addBOMLine (bomLines[i], qty);
			grpSelectProd.appendChild(new Separator());
		}
		
		log.fine("#" + bomLines.length);
	}	//	addBOMLines

	/**
	 * 	Add BOM Line to this.
	 * 	Calls addBOMLines if added product is a BOM
	 * 	@param line BOM Line
	 * 	@param qty quantity
	 */
/*	block by shyamal
	private void addBOMLine (MProductBOM line, BigDecimal qty)
	{
		log.fine(line.toString());
		String bomType = line.getBOMType();
		
		if (bomType == null)
			bomType = MProductBOM.BOMTYPE_StandardPart;
		//
		BigDecimal lineQty = line.getBOMQty().multiply(qty);
		MProduct product = line.getProduct();
		
		if (product == null)
			return;
		
		 //System.out.println("---------aa------product name:::--"+product.getName());
		 
		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 //VPAttribute1 productAttribute=null;
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,trxName);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		 }
		//System.out.println("---------aa--1------"+product.getM_AttributeSetInstance_ID());
		//System.out.println("---------aa--2------"+mAttributeInstance);
		addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getM_ProductBOM_ID(),mAttributeInstance);
	*/	
		/*
		if (product.isBOM() && product.isVerified())
			addBOMLines (product, lineQty);		//	recursive
		else
			addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty);
			*/
///	}	//	addBOMLine

	//change by shyamal for 360
	private void addBOMLine (MPPProductBOMLine line, BigDecimal qty)
	{
		log.fine(line.toString());
		int BomID = line.getPP_Product_BOM_ID();
		MPPProductBOM bom=new MPPProductBOM(line.getCtx(), BomID, line.get_TrxName());
		
		String bomType = bom.getBOMType();
		
		if (bomType == null)
			bomType = MProductBOM.BOMTYPE_StandardPart;
		//
		BigDecimal lineQty = line.getQtyBOM().multiply(qty);
		MProduct product = line.getProduct();
		
		if (product == null)
			return;
		
		 //System.out.println("---------aa------product name:::--"+product.getName());
		 
		 MAttributeSet mAttributeSet=product.getAttributeSet();
		 //VPAttribute1 productAttribute=null;
		 if(mAttributeSet !=null)
		 {	 
			mAttributeInstance=new MAttributeInstance(ctx,0,trxName);
			mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
		 }
		//System.out.println("---------aa--1------"+product.getM_AttributeSetInstance_ID());
		//System.out.println("---------aa--2------"+mAttributeInstance);
		addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty,line.getPP_Product_BOMLine_ID(),mAttributeInstance);
		
		/*
		if (product.isBOM() && product.isVerified())
			addBOMLines (product, lineQty);		//	recursive
		else
			addDisplay (line.getM_Product_ID(),product.getM_Product_ID(), bomType, product.getName(), lineQty);
			*/
	}	//	addBOMLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */
	
	//private void addDisplay (int parentM_Product_ID,int M_Product_ID, String bomType, String name, BigDecimal lineQty)
	private void addDisplay (int parentM_Product_ID,
			int M_Product_ID, String bomType, String name, BigDecimal lineQty,int M_ProductBOM_ID,MAttributeInstance mAttributeInstance)
	{
		log.fine("M_Product_ID=" + M_Product_ID + ",Type=" + bomType + ",Name=" + name + ",Qty=" + lineQty);
		
		//System.out.println("addDisplay=====M_Product_ID=" + M_Product_ID + ",Type=" + bomType + ",Name=" + name + ",Qty=" + lineQty);
		
		boolean selected = true;
		
		Hbox boxQty = new Hbox();
		boxQty.setWidth("100%");
		boxQty.setWidths("10%, 40%, 50%");
		
		if (MProductBOM.BOMTYPE_StandardPart.equals(bomType))
		{
			String title = "";
			Checkbox cb = new Checkbox();
			cb.setLabel(title);
			cb.setChecked(true);
			cb.setEnabled(false);

			m_selectionList.add(cb);
			boxQty.appendChild(cb);
		}
		else if (MProductBOM.BOMTYPE_OptionalPart.equals(bomType))
		{
			String title = Msg.getMsg(Env.getCtx(), "Optional");
			Checkbox cb = new Checkbox();
			cb.setLabel(title);
			cb.setChecked(false);
			selected = false;
			cb.addEventListener(Events.ON_CHECK, this);
			
			m_selectionList.add(cb);
			boxQty.appendChild(cb);
		}
		else	//	Alternative
		{
			String title = Msg.getMsg(Env.getCtx(), "Alternative") + " " + bomType;
			Radio b = new Radio();
			b.setLabel(title);
			String groupName = String.valueOf(parentM_Product_ID) + "_" + bomType;
			Radiogroup group = (Radiogroup)m_buttonGroups.get(groupName);
			
			if (group == null)
			{
				log.fine("ButtonGroup=" + groupName);
				group = new Radiogroup();
				m_buttonGroups.put(groupName, group);
				group.appendChild(b);
				b.setSelected(true);		//	select first one
			}
			else
			{
				group.appendChild(b);
				b.setSelected(false);
				selected = false;
			}
			b.addEventListener(Events.ON_CLICK, this);
			m_selectionList.add(b);
			boxQty.appendChild(b);
		}
		
		//	Add to List & display
		m_productList.add (new Integer(M_Product_ID));
		Textbox qty = new Textbox();
		qty.setValue(lineQty.toString());
		qty.setEnabled(selected);
		m_qtyList.add(qty);
		
		Label label = new Label(name);
		
		boxQty.appendChild(label);
		boxQty.appendChild(qty);
		
		
		
		 //Get product for the attribute set
		 MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
		 //System.out.println("bproductName"+bproduct.getName());
		 MAttributeSet mAttributeSet1=bproduct.getAttributeSet();
		 //VPAttribute1 productAttribute=null;
		 WPAttributeEditor1 productAttribute=null;
		 
		 int M_AttributeSet_ID=0;
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute())
		 {
			 M_AttributeSet_ID=mAttributeSet1.getM_AttributeSet_ID();
			 if(M_AttributeSet_ID !=0)
			 {	 
				 if(mAttributeInstance !=null)
				 {
					 M_AttributeSetInstance_ID=mAttributeInstance.getM_AttributeSetInstance_ID();
					 //System.out.println("M_AttributeSet_ID:::"+M_AttributeSet_ID+"M_Product_ID:::"+M_Product_ID+"M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);

					 boolean mandatory=mAttributeSet1.isMandatory();
					 mAttributeSet1.getMAttributes(true);
					 boolean isReadOnly=false;
					 boolean isUpdateable=true;
					 MPAttributeLookup lookup=null;
					 lookup=new MPAttributeLookup(ctx,m_WindowNo);
					 //productAttribute=new VPAttribute1(mandatory,isReadOnly,isUpdateable,m_WindowNo,lookup,M_Product_ID,M_ProductBOM_ID,M_AttributeSetInstance_ID);
					 
					 //GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, 0, 0, 0, false);
					 m_WindowNo=2;
					 int tabNo=0;
					 int ad_Window_ID=8418;
					 int ad_Tab_ID=0;
					 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, tabNo,ad_Window_ID,ad_Tab_ID, true);
					 GridField gf=new GridField(vo);
					 //productAttribute=new WPAttributeEditor1(m_mTab,gf);
					 
					 productAttribute=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,M_AttributeSetInstance_ID);
					 
					 //productAttribute.setName("m_attributeset_id");
					 //productAttribute.setValue(M_ProductBOM_ID);
					 //my codee 7 aug
					 //System.out.println("ffdssd"+productAttribute.getValue());
					 //int x=0;  //26 aug block
					 //productAttribute.setValue(x); 26 aug block
					 
					 int x=0;  //28 aug  opennnn 
					 productAttribute.setValue(x); 

					 
					 //System.out.println("ffdssd2222");
				 }
			 }
		 }
		 else
		 {
//			 MPAttributeLookup lookup=null;
//			 lookup=new MPAttributeLookup(ctx,m_WindowNo);
//			 productAttribute=new VPAttribute1(false,true,false,m_WindowNo,lookup,0,0,0);
//			 productAttribute.setValue(Env.ZERO);
			 
			 //System.out.println("1111111");
			 int x=0;
			 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, 0, 0, 0, false);
			 GridField gf=new GridField(vo);;
			 productAttribute=new WPAttributeEditor1(m_mTab,gf,0,0,0);
			 
			 productAttribute.setValue(x); 
			 //System.out.println("2222222");
		 }
		 //this.add(label);
		 
		 //System.out.println("productAttribute.getValue():::"+productAttribute.getValue());
		 
		 m_attributesetInsList.add(productAttribute);
		 if(mAttributeSet1 !=null && mAttributeSet1.isMandatoryAlways() && mAttributeSet1.isInstanceAttribute() && M_AttributeSet_ID !=0)
		 {	 
			 //this.add(productAttribute);
			 boxQty.appendChild(productAttribute.getComponent());
		 }
		 else
		 {
			 //this.add(new Label(""));
			 boxQty.appendChild(new Label(""));
		 }


		 boxQty.appendChild(qty);
		

		grpSelectProd.appendChild(boxQty);
	}	//	addDisplay

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();

		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			if (source instanceof Radio)
			{
				//	find Button Group
				Iterator it = m_buttonGroups.values().iterator();
				
				while (it.hasNext())
				{
					Radiogroup group = (Radiogroup)it.next();
					Enumeration en = (Enumeration) group.getChildren();
				
					while (en.hasMoreElements())
					{
						//	We found the group
						if (source == en.nextElement())
						{
							Enumeration info = (Enumeration) group.getChildren();
							
							while (info.hasMoreElements())
							{
								Object infoObj = info.nextElement();
								if (source != infoObj)
									cmd_selection(infoObj);
							}
						}
					}
				}
			}
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		//	Product / Qty
		else if (source == productField || source == productQty)
		{
			m_qty = new BigDecimal(productQty.getValue());
			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			
			Object orgFieldValue = orgField.getValue();
			Object locatorFieldvalue = locatorField.getValue();

			createMainPanel();
			clearXtaProdSubPanel();
			////////////////////////////////my enable okk
			enableOK();
		}
		if (source == addbtn)
		{
			//System.out.println("addbtn-------------------------1");
			//VAddProductDialog ld = new VAddProductDialog(this,"AddProduct",xtaProdSubPanel,extraProductList);
			//System.out.println("m_mWindow"+m_mWindow);
			//WAddProductEditor WAddProductEditor=new WAddProductEditor(m_windowNo,"AddProduct",xtaProdSubPanel,extraProductList);
			//WAddProductEditor WAddProductEditor=new WAddProductEditor(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList);
			//System.out.println("addbtn-------------------------2");
			//addXtraProductPanel();
			//System.out.println("addbtn-------------------------3");
			
			Object orgFieldValue = orgField.getValue();
			Object locatorFieldvalue = locatorField.getValue();
		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
		   {
				int M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
				WAddProductEditor WAddProductEditor=new WAddProductEditor(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList,null,false,"",M_Locator_ID);
				addXtraProductPanel();
		   }
		}
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			boolean isSave=false;
			Object orgFieldValue = orgField.getValue();
			Object locatorFieldvalue = locatorField.getValue();

			//System.out.println("confirmPanel.getButton(Ok)");
				
			   if (m_product != null && (orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
			   {
				   try 
				   {
						///MProductBOM[] bomLines = MProductBOM.getBOMLines(m_product);
						///////////////////shyamal
						int bomID=MPPProductBOM.getBOMSearchKey(m_product);
						MPPProductBOM bom=new MPPProductBOM(Env.getCtx(), bomID, m_product.get_TrxName());
						MPPProductBOMLine[] bomLines = MPPProductBOMLine.getBOMLines(bom);
						/////end////////////
						for (int i = 0; i < bomLines.length; i++)
						{
							//System.out.println("i:::"+i);
							 MProduct product = bomLines[i].getProduct();
							 MAttributeSet mAttributeSet=product.getAttributeSet();
							 if(mAttributeSet !=null && mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute())
							 {	 
								 	//System.out.println(mAttributeSet.toString()+"---------"+mAttributeSet.getMAttributes(true));
									Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
									//System.out.println("m_attributesetInsValue::"+m_attributesetInsValue);
									int M_AttributeSetInstance_ID =0;
									if(m_attributesetInsValue != null)
									{
										M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
									}
									else
									{
										//System.out.println("m_attributesetInsValue is NULL");
									}
										//System.out.println("------i:::"+i+"---m_attributesetInsValue*****"+m_attributesetInsValue);
										if(M_AttributeSetInstance_ID ==0)
										{
											FDialog.error(m_WindowNo, "FillMandatory","Attributeset Instance for product "+product.getName());
											return;
										}
									//}
							 }
							 else
							 {
								 //System.out.println("null");	 
							 }
						}
						isSave=cmd_save();	
						
						
						
						
						////////////////////////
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
											//VNumber extraproductQty2 = new VNumber();
											//extraproductQty2=(VNumber)v_m.get(k);
											Textbox extraproductQty2 = new Textbox();
											extraproductQty2=(Textbox)v_m.get(k);
											//extraQnty = (BigDecimal)extraproductQty2.getValue();
											extraQnty =new BigDecimal(extraproductQty2.getValue());
										}
										else if(k==3)
										{
											
											productAttribute1Value=(Object)v_m.get(k);
										}
										else if(k==4)
										{
											productId=Integer.parseInt((String)v_m.get(k));
										}
										else
										{
											s=(String)v_m.get(k);
										}
									}
									//System.out.println("s="+s+"-----extraQnty::"+extraQnty+"---productAttribute1Value::"+productAttribute1Value+"-----productId::---"+productId);
								}
							}
						}

						
						
						
						
						
						/////////////////////////
						
						
						
						
						
						
						
						
						
						//System.out.println("isSave::"+isSave);
						//SessionManager.getAppDesktop().removeWindow();
                                                SessionManager.getAppDesktop().closeActiveWindow();

				   } catch (Exception e1) 
				   {
					   e1.printStackTrace();
				   }
				   //System.out.println("-------------------okkkkkkkkkk---------------------isSave:::---"+isSave);
			   }
			   else
			   {
				   //System.out.println("-----------------not--okkkkkkkkkk------------------------");
			   }
			   
			
			/*
			boolean isSave=cmd_save();
			System.out.println("isSave::"+isSave);
			if (isSave)
			{
				//SessionManager.getAppDesktop().removeWindow();
			        SessionManager.getAppDesktop().closeActiveWindow();

			}
			*/
			
//			isSave=cmd_save();
//			System.out.println("isSave::"+isSave);
//			SessionManager.getAppDesktop().removeWindow();

		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			//SessionManager.getAppDesktop().removeWindow();
		        SessionManager.getAppDesktop().closeActiveWindow();

		}
			
		
		/*
		//	Enable OK
		boolean OK = m_product != null;
		
		if (OK)
		{

		}
		
		confirmPanel.setEnabled("Ok", OK);
		*/
		
	}	//	actionPerformed

	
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
			Object locatorFieldvalue = locatorField.getValue();
			
		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   }
		}
		//confirmPanel.getOKButton().setEnabled(OK);
		confirmPanel.setEnabled("Ok", OK);
	}

	
	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				Textbox qty = (Textbox)m_qtyList.get(i);
				qty.setEnabled(selected);
				return;
			}
		}
		log.log(Level.SEVERE, "not found - " + source);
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

	/**************************************************************************
	 * 	Save Selection
	 * 	@return true if saved
	 * @throws Exception 
	 */
	
	
	private boolean cmd_save() throws Exception
	{
		boolean isSave=false;
		int M_Production_ID=save_Production();
		boolean runProcess=run_process(M_Production_ID);
		return isSave;
	}	//	cmd_save
	
	private int save_Production () throws Exception
	{
		//get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		//  Organization
		Object orgFieldvalue  = null;
		orgFieldvalue = orgField.getValue();
		int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
		//System.out.println("orgFieldvalue::"+orgFieldvalue+"---AD_Org_ID::"+AD_Org_ID);
		//  Locator
		Object locatorFieldvalue  = null;
		locatorFieldvalue = locatorField.getValue();
		int M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();

//		MLocator mlocator = (MLocator)locatorField.getValue();
//		//System.out.println("locatorFieldvalue::"+locatorField.getValue()+">>>mlocator.getM_Locator_ID()"+mlocator.getM_Locator_ID());
//		if (mlocator == null || mlocator.getM_Locator_ID()/*.intValue()*/ == 0) 
//		{
//			return -1;
//		}
//		int M_Locator_ID = mlocator.getM_Locator_ID();

		//get product id
		ListItem listitem = productField.getSelectedItem();
		KeyNamePair pp = null;
		
		if (listitem != null)
			pp = (KeyNamePair)listitem.getValue();
		
		m_product = MProduct.get (Env.getCtx(), pp.getKey());
		int M_Product_ID=m_product.getM_Product_ID();
		
		//save MProduction 
		int M_Production_ID=0;
		MProduction mp=new MProduction(Env.getCtx(),M_Production_ID,null);
		mp.setName("production-"+now);
		mp.setMovementDate(now);
		mp.setIsCreated(true);
		mp.setAD_Org_ID(AD_Org_ID);
		boolean isSaveProduction=mp.save();
//		M_Production_ID=mp.1
//		 ();
		M_Production_ID=mp.getM_Production_ID();
		
		//save MProductionPlan
		int M_ProductionPlan_ID=0;
		int productionPlanLine=0;  //Ayesha--03/07/2020
		MProductionPlan mprodPlan = new MProductionPlan (Env.getCtx(),M_ProductionPlan_ID,null);
		mprodPlan.setM_Production_ID(M_Production_ID);
		mprodPlan.setM_Product_ID(M_Product_ID);
		mprodPlan.setM_Locator_ID(M_Locator_ID);
		mprodPlan.setAD_Org_ID(AD_Org_ID);
		//start Ayesha--03/07/2020
		productionPlanLine=productionPlanLine+10;
		mprodPlan.setLine(productionPlanLine);
		//end ayesha--03/07/2020
		m_qty = new BigDecimal(productQty.getValue());
		mprodPlan.setProductionQty(m_qty);
		boolean isSaveProductionPlan=mprodPlan.save();
		M_ProductionPlan_ID=mprodPlan.getM_ProductionPlan_ID();

		//save MProductionLine
		int lineCount = 0;
		int Line=0;
		//insert product to be produced
		int M_ProductionLine_ID=0;
		MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
		mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
		mprodLine.setM_Product_ID(M_Product_ID);
		mprodLine.setM_Locator_ID(M_Locator_ID);
		mprodLine.setAD_Org_ID(AD_Org_ID);
		mprodLine.setMovementQty(m_qty);
		mprodLine.setProcessed(false);
		Line=Line+100;
		mprodLine.setLine(Line);
		mprodLine.save();

		//	for all bom lines
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				//insert product componenets
				BigDecimal qty = new BigDecimal(((Textbox)m_qtyList.get(i)).getValue());
				int M_Product_ID_For_BOM = ((Integer)m_productList.get(i)).intValue();
				//insert attribute set
				Object m_attributesetInsValue = (Object)((WPAttributeEditor1)m_attributesetInsList.get(i)).getValue();
				int M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue+"").intValue();
				
				//	Create Line
				M_ProductionLine_ID=0;
				mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
				mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
				mprodLine.setM_Product_ID(M_Product_ID_For_BOM);
				mprodLine.setM_Locator_ID(M_Locator_ID);
				mprodLine.setAD_Org_ID(AD_Org_ID);
				mprodLine.setMovementQty(qty.negate());
				mprodLine.setProcessed(false);
				mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
				Line=Line+100;
				mprodLine.setLine(Line);
				
				if (mprodLine.save())
				{	
					lineCount++;
				}
				else
				{
					log.log(Level.SEVERE, "Line not saved");
					System.out.println("Line not saved");
				}
				
			}	//	line selected
		}	//	for all bom lines

		//Save extra productline
		boolean isSaveXraProduct=save_extraProduct(M_ProductionPlan_ID,M_Locator_ID,AD_Org_ID,Line);

		
		//System.out.print("isSaveProduction:::"+isSaveProduction+"---isSaveProductionPlan::"+isSaveProductionPlan+"---lineCount:::"+lineCount);
		return M_Production_ID;
	}	

	@SuppressWarnings("deprecation")
	private boolean run_process (int M_Production_ID)
	{
		//  Prepare Process 
		int AD_Proces_ID = 137;	//	M_Production Run process
		MPInstance instance = new MPInstance(Env.getCtx(), AD_Proces_ID, 0);
		if (!instance.save())
		{
			return false;
		}
		ProcessInfo pi = new ProcessInfo ("WProduction", AD_Proces_ID);
		pi.setAD_PInstance_ID (instance.getAD_PInstance_ID());
		pi.setAD_User_ID (Env.getAD_User_ID(Env.getCtx()));
		pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		pi.setRecord_ID(M_Production_ID);
		
		MPInstancePara ip = new MPInstancePara(instance, 10);
		ip.setParameter("Selection","Y");
		
		if (!ip.save())
		{
			String msg = "No Parameter added";  //  not translated
			log.log(Level.SEVERE, msg);
			return false;
		}
			//	Execute Process
//		ProcessCtl worker = new ProcessCtl(null, m_WindowNo, pi, trx);
//		worker.start();    
		return true;
	}	//	run_process
	
	
	public void reloadXtraProduct()
	{
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			xtaProdMainPanel.appendChild(xtaProdSubPanel);
			xtaProdSubPanel.setWidth("100%");
			xtaProdSubPanel.setHeight("100%");
		}
	}
	
	private boolean save_extraProduct(int M_ProductionPlan_ID,int M_Locator_ID,int AD_Org_ID,int Line)
	{
		int Line1=Line;
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			for(int i=0;i<extraProductList.size();i++ )
			{
				Vector v_m=(Vector)extraProductList.get(i);
				if(v_m !=null)
				{
					String s="";
					String productName="";
					int productId=0;
					BigDecimal extraQnty=Env.ZERO;
					Object productAttribute1Value=null;
					int M_AttributeSetInstance_ID=0;
					for (int k=0;k<v_m.size();k++)
					{
						if(k==2)
						{
//							VNumber extraproductQty2 = new VNumber();
//							extraproductQty2=(VNumber)v_m.get(k);
//							extraQnty = (BigDecimal)extraproductQty2.getValue();
							
							Textbox extraproductQty=(Textbox)v_m.get(k);
							String extraQnty_str=extraproductQty.getValue(); 
							extraQnty=new BigDecimal(extraQnty_str);
						}
						else if(k==3)
						{
							productAttribute1Value=(Object)v_m.get(k);
							M_AttributeSetInstance_ID= Integer.valueOf( productAttribute1Value+"").intValue();
						}
						else if(k==4)
						{
							productId=Integer.parseInt((String)v_m.get(k));
						}
						else
						{
							s=(String)v_m.get(k);
						}
					}//v_m.size() for loop end
					
					//	Create Line for extra product
					int M_ProductionLine_ID=0;
					MProductionLine mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
					mprodLine = new MProductionLine (Env.getCtx(),M_ProductionLine_ID,null);
					mprodLine.setM_ProductionPlan_ID(M_ProductionPlan_ID);
					mprodLine.setM_Product_ID(productId);
					mprodLine.setM_Locator_ID(M_Locator_ID);
					mprodLine.setMovementQty(extraQnty.negate());
					mprodLine.setProcessed(false);
					mprodLine.setAD_Org_ID(AD_Org_ID);
					if(M_AttributeSetInstance_ID !=0)
					{
						mprodLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
					}
					Line1=Line1+100;
					mprodLine.setLine(Line1);
					mprodLine.save();
					
					//System.out.println("saveExtraProduct :::s="+s+"-----extraQnty::"+extraQnty+"---productAttribute1Value::"+productAttribute1Value+"--------");
				}//v_m !=null if loop end
			}//extraProductList.size() for loop end
		}//extraProductList !=null if loop end
		return true;
	}	// save_extraProduct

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
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

}
