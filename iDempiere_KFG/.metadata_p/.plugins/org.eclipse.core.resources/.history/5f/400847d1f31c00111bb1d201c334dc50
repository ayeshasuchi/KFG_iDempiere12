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
import org.adempiere.webui.editor.WAddProductEditor1;
import org.adempiere.webui.editor.WNumberEditor;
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
public class WAddProductEditorForChickProduction extends Window implements EventListener, ValueChangeListener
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
	public WAddProductEditorForChickProduction (int windowNo,String title ,int locatnId, int AD_Org_ID
			, ArrayList packagingProduct, ArrayList packagingMaterialList, String mainProduct_ID)
		{
		super();
		m_WindowNo =windowNo ;
		m_packagingProduct= packagingProduct;
		m_packagingMaterialList= packagingMaterialList;
		locationId=locatnId;
		m_AD_Org_ID= AD_Org_ID;
		m_mainProduct_ID =mainProduct_ID;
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

	
	
	private int				m_WindowNo;
	//
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WAddProductEditor1.class);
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
	int m_AD_Org_ID=0;
	String m_mainProduct_ID="";
	
	ArrayList m_packagingProduct= new ArrayList();
	ArrayList m_packagingMaterialList= new ArrayList();
	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	
	private Listbox BomproductField = new Listbox();
	
	int bom_ID =0;
	
	/**
	 *	Static component init
	 *  @throws Exception
	 */
	private void jbInit() throws Exception
	{
		//System.out.println("------WAddProductEditor----2 1  jbInit ---");
		
		if (productRows != null) {
			productRows.getChildren().clear();
		}

		if (productRow != null) {
			productRow.getChildren().clear();
		}
		
		
		BomproductField.setRows(1);
		BomproductField.setMold("select");

		KeyNamePair[] keyNamePair1 = getProducts1();
		
		//System.out.println("keyNamePair len"+keyNamePair.length);
		
		for (int i = 0; i < keyNamePair1.length; i++)
		{
			BomproductField.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
			
			if(keyNamePair1.length==2 && keyNamePair1[i].getKey() > 0) {
				BomproductField.setSelectedIndex(1);
				bom_ID = keyNamePair1[i].getKey();
			}
		}
		BomproductField.addEventListener(Events.ON_SELECT, this);
		
		productField.setRows(1);
		productField.setMold("select");

		KeyNamePair[] keyNamePair = getProducts();
		
		//System.out.println("keyNamePair len"+keyNamePair.length);
		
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
		
		Label lblbomProduct = new Label("Bom Product");
		
		boxProductQty.setWidth("60%");
		boxProductQty.setWidths("50%, 50%, 50%");
		
		boxProductQty.appendChild(lblbomProduct);
		boxProductQty.appendChild(BomproductField);
		
		boxProductQty.appendChild(lblProduct);
		boxProductQty.appendChild(productField);
		boxProductQty.appendChild(lblQty);
		boxProductQty.appendChild(productQty);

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
		//this.setWidth("400Px"); //11 feb
		//this.setAttribute("mode","modal");//blocked by Ayesha
	}	//	jbInit


	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	private void dynParameter() throws Exception
	{
		productAttribute1=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,M_AttributeSetInstance_ID);
		productAttribute1.setValue(0);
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
					   " where name like 'Packaging' "+
					   
						"	    ) "+
				"	    and p.IsActive='Y' "+
				"	ORDER BY p.value" ;
		return DB.getKeyNamePairs(sql, true);		
	}	//	getProducts

	private void loadProductAttribueSet(MProduct m_product)
	{
		//System.out.println("----------------VaddProd-------1--------------------");
		this.removeChild(productAttribute1.getComponent());

		if(m_product !=null)
		{	
			int M_Product_ID=m_product.getM_Product_ID();
			
			//System.out.println("----------------VaddProd-------2-------------------M_Product_ID"+M_Product_ID);
			MAttributeSet mAttributeSet=m_product.getAttributeSet();
			if(mAttributeSet !=null)
			{
				mAttributeInstance=new MAttributeInstance(Env.getCtx(),0,trxName);
				int M_AttributeSetInstance_ID=m_product.getM_AttributeSetInstance_ID();
				mAttributeInstance.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
				//System.out.println("----------------VaddProd-------3--------------------M_AttributeSetInstance_ID::"+M_AttributeSetInstance_ID);
				 int M_ProductBOM_ID=0;
				 
				 boolean mandatory=mAttributeSet.isMandatory();
				 mAttributeSet.getMAttributes(true);
				 boolean isReadOnly=false;
				 boolean isUpdateable=true;
				 MPAttributeLookup lookup=null;
				 lookup=new MPAttributeLookup(Env.getCtx(),m_WindowNo);

				 productAttribute1=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,M_AttributeSetInstance_ID);
				 int x=0;
				 productAttribute1.setValue(x);
				 //System.out.println("ffdssd2222");
				 this.appendChild(productAttribute1.getComponent());
			}
			else
			{
				//System.out.println("----------------VaddProd-------------mAttributeSet null--------------");	
			}
		}
		else
		{
			//System.out.println("----------------VaddProd-------4------m_product null--------------");
		}
	}

	/*************************************************************************/
	/**
	 * 	Size this Window
	 */
	private void reSize()
	{
		//	Frame
		//Dimension size = this.getPreferredSize();
		//this.setSize(size);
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
		
		//System.out.println("--11");
		//testPanel_m.setHeight("100%");
		extraProductPanel.setVisible(true);
		//System.out.println("--12");
		
		
//		Dimension size = parentWindow.getWindowSize();
//		parentWindow.setWindowSize(size);

		//java.io.StringWriter wr = new java.io.StringWriter();

		
		
		//	Frame
//		m_frame.pack();
//		Dimension size = m_frame.getPreferredSize();
//		m_frame.setSize(size);
	}	//	size

	/**
	 * 	OK - check for changes (save them) & Exit
	 */
	private void actionOK()
	{				
		if(m_packagingProduct.contains(m_product.getM_Product_ID())) {
			
			FDialog.error(m_WindowNo, "Error","Product Already exist ");
			return;			
		}
		
		if(bom_ID <=0) {
			FDialog.error(m_WindowNo, "Error","Bom Product not exists exist ");
			return;		
		}
		
		Vector ln= new Vector();						
		ln.add(m_product.getM_Product_ID());
		WNumberEditor qtyField = new WNumberEditor("qty", false, false, true, DisplayType.Quantity, "");;
		qtyField.setValue(new BigDecimal(productQty.getValue()));
		ln.add(qtyField);
		ln.add(bom_ID);
		ln.add(0);
		ln.add(0);
		m_packagingMaterialList.add(ln);
		m_packagingProduct.add(m_product.getM_Product_ID());
		
		
		sizeIt();
	}	//	actionOK


	public void onEvent(Event e) throws Exception 
	{
		// TODO Auto-generated method stub
		Object source = e.getTarget();
		//
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			//if(chkProductAttribute())//std cost
			//{	
				actionOK();
				dispose();
			//}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
		else if (source == productField)
		{
			//System.out.println("-------------e.getSource() == productField 1-----------------");
			//get product id
			m_qty = new BigDecimal(productQty.getValue());
			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			
			//std cost
			/*  check attribute product
		     *  @Date 09 Oct 2019
		     *  Sysnova @ Ayesha
		     */			
			if (m_product.getM_AttributeSet_ID() <=0)
			{				
				String msg= "Product : "+ m_product.getValue()+"- "+m_product.getName() +" is not an Attribute Product";
				FDialog.error(m_WindowNo, this, "Error", msg);
				dispose();

			} //Ayesha end check attribute product
			//std cost
			//System.out.println("-------------e.getSource() == productField 3-----------------"+m_product.getM_Product_ID());
			//loadProductAttribueSet(m_product);//std cost
			//System.out.println("-------------e.getSource() == productField 4-----------------");
			
			reSize();
			//System.out.println("-------------e.getSource() == productField 7-----------------");
		}
		else if(source == BomproductField) {
			ListItem listitemLocator = BomproductField.getSelectedItem();
			Object locatorFieldvalue = null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null) {
				locatorFieldKeyNamePair = (KeyNamePair) listitemLocator.getValue();
				locatorFieldvalue = locatorFieldKeyNamePair.getKey();
				bom_ID = Integer.valueOf(locatorFieldvalue + "").intValue();
				
			}

		}
		
		
	}


	
	public void valueChange(ValueChangeEvent evt) {
		// TODO Auto-generated method stub
		
	}
	
	
	/**
	 * 	Dispose
	 */
	
	public void dispose ()
	{
		this.detach();
	} // disp

	/**
	 * 	OK - check for ProductAttribute
	 */
	private boolean chkProductAttribute()
	{
		boolean retVal=false; 
		MAttributeSet mAttributeSet=m_product.getAttributeSet();
		 if(mAttributeSet !=null && mAttributeSet.isMandatoryAlways() && mAttributeSet.isInstanceAttribute())
		 {	 
			 	//System.out.println(mAttributeSet.toString()+"---------"+mAttributeSet.getMAttributes(true));
			 	if(productAttribute1.getDisplay() !=null)
				{
			 		if(productAttribute1.getDisplay().equals(""))
			 		{	
						FDialog.error(m_WindowNo, "FillMandatory","Attributeset Instance");
						retVal=false;
			 		}
			 		else
			 		{
			 			retVal=true;
			 		}
				}
		 }
		 else
		 {
			 //System.out.println("null");
			 retVal=true;
		 }
		 return retVal;
	}
	
	private KeyNamePair[] getProducts1()
	{
		
		String sql = "	SELECT M_Product_ID, p.value||'  ['|| p.Name||'/'||uom.uomsymbol ||']'"+
					 "	from "+
					 "   m_product p "+
					 "   join m_product_category pc on(p.m_product_category_id = pc.m_product_category_id) "+
					 "   join c_uom uom on(p.c_uom_id=uom.c_uom_id) "+
					" WHERE "+
					 "   M_Product_ID in ( "+m_mainProduct_ID+" )"
					 		//+ " and pc.name in ('BroilerPChick' ) "
					 		+ ""+
				"	    and p.IsActive='Y' "+
				"	ORDER BY p.value" ;
		return DB.getKeyNamePairs(sql, true);		
	}	//	getProducts
}	//	VLocatorDialog
