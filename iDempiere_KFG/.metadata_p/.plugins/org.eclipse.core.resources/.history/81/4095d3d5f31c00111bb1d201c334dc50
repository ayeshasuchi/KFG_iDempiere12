package org.sysnova.webui.editor;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Util;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;

/**
 *	Dialog to enter Warehouse Locator Info
 *
 *  @author 	muntasim
 *  @version 	$Id: WAddProductEditor.java,v 1.2 2008/08/20 10am 
 */
public class WAddProductEditorForConversion extends Window implements EventListener, ValueChangeListener
{
	/**
	 *	Constructor
	 *  @param frame frame
	 *  @param title title
	 *  @param mLocator locator
	 *  @param M_Locator_ID locator id
	 * 	@param mandatory mandatory
	 * 	@param only_Warehouse_ID of not 0 restrict warehouse
	 */
	
	//public WAddProductEditor (GridWindow window,int windowNo,String title,VerticalBox testPanel,ArrayList extraProductList)
	//public WAddProductEditor1 (GridWindow window,int windowNo,String title,VerticalBox testPanel,ArrayList extraProductList,HashMap extraproductHashMap,boolean mappable,String postn,int locatnId)
	public WAddProductEditorForConversion (int windowNo,String title,BigDecimal ConvertedQty, int locatnId,int adOrgId)
	//public WAddProductEditor1(GridWindow window, int windowNo, String string,Groupbox xtaProdSubPanel, ArrayList extraProductList,Object object, boolean b, String string2, int locator_ID) 
		{
		super();
		//System.out.println("------WAddProductEditor----1---");
		
		m_WindowNo =windowNo ;
		
		m_ConvertedQty=ConvertedQty;
		locationId=locatnId;
		ad_Org_ID=adOrgId;

		try
		{
			//System.out.println("------WAddProductEditor----2---");
			dynParameter();
			jbInit();
			//System.out.println("------WAddProductEditor----3---");
			setClosable(true);
			//System.out.println("------WAddProductEditor----4---");
		}
		catch(Exception ex)
		{
			log.log(Level.SEVERE, "WAddProductEditor", ex);
		}
		AEnv.showWindow(this);
	}	//	VLocatorDialog

	private BigDecimal m_ConvertedQty=Env.ZERO;
	
	
	
	private int				m_WindowNo;
	//
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WAddProductEditorForConversion.class);
	//
	private VerticalBox panel = new VerticalBox();
	
	private Panel mainPanel = new Panel();
	private Panel southPanel = new Panel();
	private BorderLayout panelLayout = new BorderLayout();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private BorderLayout southLayout = new BorderLayout();
	private  FlowLayout flowLayout = new FlowLayout();
	
	//VerticalBox testPanel_m;
	Groupbox testPanel_m;
	
	
	Vector v_m=new Vector();
	ArrayList extraProductList_m=new ArrayList();
	VerticalBox extraProductPanel = new VerticalBox();
	
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();

	private GridTab m_mTab = null;
	Properties ctx = Env.getCtx();

	private BigDecimal m_qty = Env.ONE;
	private GridWindow parentWindow = null;
	
	 int tabNo=0;
	 int ad_Window_ID=8418;
	 int ad_Tab_ID=0;
	 int M_Product_ID=0;
	 int M_ProductBOM_ID=0;
	 int M_AttributeSetInstance_ID=0;
	 int ad_Org_ID=0;
	 
	 GridFieldVO vo = new GridFieldVO (ctx, m_WindowNo, tabNo,ad_Window_ID,ad_Tab_ID, true);
	 GridField gf=new GridField(vo);
	 Hbox boxProductQty = new Hbox();

	////////////////////////////////////////
	WPAttributeEditor1 productAttribute1=null;
	private MProduct 	m_product;
	MAttributeInstance mAttributeInstance=null;
	String trxName="AddProductTrx";
	
	HashMap extraproduct_hm=new HashMap();
	boolean canMap=false;
	String position="";
	int locationId=0;

	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	
	/**
	 *	Static component init
	 *  @throws Exception
	 */
	
	private WSearchEditor productSearch = null;
	
	
	private void jbInit() throws Exception
	{
		//System.out.println("------WAddProductEditor----2 1  jbInit ---");
		
		
		
		/*
		productField.setRows(1);
		productField.setMold("select");

		KeyNamePair[] keyNamePair = getProducts();
		
		//System.out.println("keyNamePair len"+keyNamePair.length);
		
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		*/
		Hbox boxProductQty = new Hbox();
		
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		Label lblAttribute = new Label(Msg.translate(Env.getCtx(), "M_AttributesetInstance_ID"));
		//productQty.setValue("1");
		//productField.addEventListener(Events.ON_SELECT, this);
		//productQty.addEventListener(Events.ON_CHANGE, this);
		
		boxProductQty.setWidth("100%");
		//boxProductQty.setWidths("50%, 50%, 50%, 50%");
		boxProductQty.appendChild(lblProduct);
		boxProductQty.appendChild(productSearch.getComponent());
		boxProductQty.appendChild(lblAttribute);
		boxProductQty.appendChild(productAttribute1.getComponent());

		//System.out.println("------WAddProductEditor----2--jbInit-2");
		
		this.appendChild(boxProductQty);
		
		panel.setAlign(BorderLayout.CENTER);
		//
		//System.out.println("------WAddProductEditor----2--jbInit-3");
		southPanel.appendChild(confirmPanel);
		//System.out.println("------WAddProductEditor----2--jbInit-4");
		confirmPanel.addActionListener(Events.ON_CLICK, this);
		
		this.appendChild(southPanel);
		this.setTitle("Add Extra product");
		this.setClosable(true);
		this.setBorder("normal");
		this.setWidth("50%"); //11 feb
		//this.setAttribute("mode","modal");//blocked by Ayesha
	}	//	jbInit


	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	private void dynParameter() throws Exception
	{
		productAttribute1=new WPAttributeEditor1(m_mTab,gf,0,0,0);
		productAttribute1.setValue(0);
		
		//WPAttributeEditor2 productAttribute_1=new WPAttributeEditor2(m_mTab_1, gf_1, 0, 0,0);
		int AD_Column_ID = 1402;       
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);		
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		productSearch.addValueChangeListener(this);
	}   //  dynParameter
	
	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	private KeyNamePair[] getProducts()
	{
		
		
		String sql = "	SELECT M_Product_ID, p.value||'  ['|| p.Name||'/'||uom.uomsymbol ||']'"+
					 "	from "+
					 "   m_product p "+
					 "   join m_product_category pc on(p.m_product_category_id = pc.m_product_category_id) "+
					 "   join c_uom uom on(p.c_uom_id=uom.c_uom_id) "+
					" WHERE "+
					 "   p.m_product_category_id in( "+
					  "  select m_product_category_id "+
					   " from m_product_category "+
					   " where name like 'Feed RM-%' "+
					   " UNION "+
					    "(WITH RECURSIVE included_m_product_category(m_product_category_id, m_product_category_parent_id) AS ( "+
					   " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name in( 'Bird', 'ParentBird') and ad_client_id = 1000000 "+
					   " UNION "+
					   " SELECT pc.m_product_category_id, pc.m_product_category_parent_id "+
					   " FROM included_m_product_category pcr, m_product_category pc "+
					   " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "+
				"	SELECT m_product_category_id "+
				"	FROM included_m_product_category) "+
				"	    ) "+
				"	    and p.IsActive='Y' "+
				"	ORDER BY p.m_product_category_id,p.value" ;
		return DB.getKeyNamePairs(sql, true);
		//Muntasim 7 jan
//		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
//			sql, "M_Product", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
		
	}	//	getProducts

	private void loadProductAttribueSet(MProduct m_product)
	{
		
	}

	/*************************************************************************/
	/**
	 * 	Size this Window
	 */
	private void reSize()
	{
		
	}	//	size
	

	/**
	 *	KeyListener - nop
	 *  @param e event
	 */
	public void keyPressed(KeyEvent e)
	{}
	/**
	 *	KeyListener
	 *  @param e event
	 */
	public void keyReleased(KeyEvent e)
	{
	}
	/**
	 *	KeyListener - nop
	 *  @param e event
	 */
	public void keyTyped(KeyEvent e)
	{}

	/**
	 * 	Size Window
	 */
	private void sizeIt()
	{
		
	}	//	size

	/**
	 * 	OK - check for changes (save them) & Exit
	 */
	
	
	private void actionOK()
	{
		extraproduct_hm.clear();
				
		Object  m_attributesetInsValue1 = (Object)(productAttribute1).getValue();		
		if(m_attributesetInsValue1 !=null)
		{	
			M_AttributeSetInstance_ID = Integer.valueOf( m_attributesetInsValue1+"").intValue();
			
		}else {
			M_AttributeSetInstance_ID=0;
		}
				
		Vector line =new Vector();
		line.add(m_M_Product_ID);
		line.add(M_AttributeSetInstance_ID);
		line.add(m_ConvertedQty);
		Timestamp moveDate= new Timestamp(System.currentTimeMillis());
		moveDate=Util.removeTime(moveDate);
		line.add(moveDate);
		Checkbox db = new Checkbox();
		line.add(db);
		
		String key = m_M_Product_ID+"_"+M_AttributeSetInstance_ID;
				
		//extraproduct_hm.put(m_M_Product_ID, line);
		extraproduct_hm.put(key, line);
	
	}	//	actionOK
	
	
	public HashMap getList() {
		return extraproduct_hm;
	}


	public void onEvent(Event e) throws Exception 
	{
		// TODO Auto-generated method stub
		Object source = e.getTarget();
		//
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
				
				actionOK();
				dispose();
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
		
		else if (source == productField)
		{
			
		}
		
		
	}

	int m_M_Product_ID =0;	
	public void valueChange(ValueChangeEvent evt) {
		// TODO Auto-generated method stub
		String name = evt.getPropertyName();
		Object value = evt.getNewValue();
		if (name.equals("M_Product_ID"))
		{
			productSearch.setValue(value);

			if(value !=null)
			{
				m_M_Product_ID = ((Integer)value).intValue();		
				
			}else {
				m_M_Product_ID =0;
			}	
			productAttribute1.setM_Product_ID(m_M_Product_ID);
			//reSize();
		}
	}
	
	
	/**
	 * 	Dispose
	 */
	
	public void dispose ()
	{
		this.detach();
	} // disp

	
}	//	VLocatorDialog
