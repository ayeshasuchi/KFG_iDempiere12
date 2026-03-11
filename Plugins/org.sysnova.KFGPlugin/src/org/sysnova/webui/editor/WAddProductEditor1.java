package org.sysnova.webui.editor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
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
public class WAddProductEditor1 extends Window implements EventListener, ValueChangeListener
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
	public WAddProductEditor1 (GridWindow window,int windowNo,String title,Groupbox testPanel,ArrayList extraProductList,HashMap extraproductHashMap,boolean mappable,String postn,int locatnId)
	//public WAddProductEditor1(GridWindow window, int windowNo, String string,Groupbox xtaProdSubPanel, ArrayList extraProductList,Object object, boolean b, String string2, int locator_ID) 
		{
		super();
		//System.out.println("------WAddProductEditor----1---");
		parentWindow=window;
		m_WindowNo =windowNo ;
		testPanel_m=testPanel;
		extraProductList_m=extraProductList;
		
		
		extraproduct_hm=extraproductHashMap;
		canMap=mappable;
		position=postn;
		locationId=locatnId;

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

	
	public WAddProductEditor1 (GridWindow window,int windowNo,String title,Groupbox testPanel,ArrayList extraProductList,HashMap extraproductHashMap,boolean mappable,String postn,int locatnId,int adOrgId)
	{
		super();
		//System.out.println("------WAddProductEditor----1---");
		parentWindow=window;
		m_WindowNo =windowNo ;
		testPanel_m=testPanel;
		extraProductList_m=extraProductList;
		
		
		extraproduct_hm=extraproductHashMap;
		canMap=mappable;
		position=postn;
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

	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	
	private WSearchEditor productSearch = null;
	
	/**
	 *	Static component init
	 *  @throws Exception
	 */
	private void jbInit() throws Exception
	{
		//System.out.println("------WAddProductEditor----2 1  jbInit ---");
		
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
		
		boxProductQty.setWidth("100%");
		//boxProductQty.setWidths("50%, 50%, 50%, 50%");
		boxProductQty.appendChild(lblProduct);
		//boxProductQty.appendChild(productField);
		boxProductQty.appendChild(productSearch.getComponent());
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
		
		int AD_Column_ID = 1402;
		//String valcode= " M_Product.M_Product_ID in ( "+getfilterProduct()+" )";
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		/*MLookup lookupProduct = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID ,
				DisplayType.Search, Env.getLanguage(Env.getCtx()), "M_Product_ID", 0  ,
				false, "");*/
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		productSearch.addValueChangeListener(this);
	}   //  dynParameter
	
	private String getfilterProduct() {
		String sql = "	SELECT M_Product_ID "+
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
				   " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Feed' and ad_client_id = 1000000 "+
				   " UNION "+
				   " SELECT pc.m_product_category_id, pc.m_product_category_parent_id "+
				   " FROM included_m_product_category pcr, m_product_category pc "+
				   " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "+
			"	SELECT m_product_category_id "+
			"	FROM included_m_product_category) "+
			"	    ) "+
			"	    and p.IsActive='Y' "+
			"	ORDER BY p.m_product_category_id,p.value" ;
		return sql;
	}


	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	private KeyNamePair[] getProducts()
	{
		/**
		 * 
		String qryExt="";
		if(ad_Org_ID==1000049)
		{
			//GojariafeedSales
			qryExt=" or name like '%Broiler Feed%'" +
				   " or name like '%Commercial Layer Feed%'" +
				   "";
		}
		else if(ad_Org_ID==1000028)
		{
			//TakurgaonFeedSales
			qryExt="or name like '%Breeder Feed%'";
		}
		else
		{
			qryExt=" or name like '%Broiler Feed%'" +
			       " or name like '%Commercial Layer Feed%'" +
			       " or name like 'Fish Feed'" +
			       " or name like '%Breeder Feed%'";
		}

		String sql ="" 
			//+ " SELECT M_Product_ID, p.value||'  ['|| p.Name||'/'||uom.uomsymbol ||']'||'--'|| pc.value " 
			+ " SELECT M_Product_ID, p.value||'  ['|| p.Name||'/'||uom.uomsymbol ||']'"
			+ " from m_product p,m_product_category pc ,c_uom uom"
			+ " WHERE p.IsActive='Y' "
			+ " and  "
			+ " p.m_product_category_id =pc.m_product_category_id "
			+ " and  "
			+ " p.c_uom_id=uom.c_uom_id " 
			+ " and "
			+ " pc.m_product_category_id in "
			+ " ( "
			+ " select m_product_category_id " 
			+ " from m_product_category  "
			+ " where  "
			+ " name like '%Feed RM-%' " // 01 Dec 10 
			+qryExt
			+ " or name like '%Feed - Other Company%' "// 01 Dec 10
			+ " ) "
			+ " ORDER BY p.m_product_category_id,p.value ";
		System.out.println("getProducts::sql"+sql);
		
		*/
		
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
					   " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Feed' and ad_client_id = 1000000 "+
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
		
		
		//System.out.println("----actionOK--------1-----------");
		
		//chkProductAttribute();
		
		testPanel_m.getChildren().clear();
		//extraProductPanel.setWidth("80%"); //22-03-09
		//extraProductPanel.setHeight("100%");//22-03-09
		
		testPanel_m.appendChild(productListPanel);//22-03-09
		productListPanel.setStyle("height:200px; width:100%; overflow:auto");//22-03-09//rifat add
		productListPanel.appendChild(productLayout);//22-03-09
		
		if(m_product != null) {
			if(CheckProduct(m_product.getM_Product_ID()) <= 0) {
				productSearch.setValue(null);
				String msg= "Product : "+ m_product.getValue()+"- "+m_product.getName() +" is not Correct";
				FDialog.error(m_WindowNo, this, "Error", msg);
				dispose();
			}
		}
		
		v_m=new Vector();
		v_m.add(m_product.getName());// v[0]
		
		//System.out.println("----actionOK--------2-----------");

		Object productAttribute1Value = productAttribute1.getValue();
		//System.out.println("productAttribute1Value::"+productAttribute1Value+"productAttribute1Valuedisplay"+productAttribute1.getDisplay());
		if(productAttribute1.getDisplay() !=null && productAttribute1.getDisplay().equals(""))
		{
			//System.out.println("%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%"+productAttribute1Value);
		}
		
		v_m.add(productAttribute1.getDisplay());// v[1]
		Textbox extraproductQty = new Textbox();
		
		//System.out.println("----actionOK--------3--1---------");
		extraproductQty.setValue(productQty.getValue());
		//System.out.println("----actionOK--------3---2--------");
		v_m.add(extraproductQty);// v[2]
		
		
		v_m.add(productAttribute1Value); // v[3]
		int M_Product_ID=m_product.getM_Product_ID();
		v_m.add(""+M_Product_ID);
		
		extraProductList_m.add(v_m);  
		
		//System.out.println("------canMap::"+canMap);
		if(canMap)
		{	
			//System.out.println("------vprod dialog------extraproduct_hm::"+extraproduct_hm);
			if(extraproduct_hm.containsKey(position))
			{
				//System.out.println("------vprod dialog------containsKey--------");
				extraproduct_hm.remove(position);
				//System.out.println("------vprod dialog------3--2---extraproduct_hm------"+extraproduct_hm);
			}
			extraproduct_hm.put(position, extraProductList_m);
			//System.out.println("------vprod dialog------3--2--------extraproduct_hm-"+extraproduct_hm);
		}

		
		//System.out.println("------actionOK------3--3---------extraProductList_m::"+extraProductList_m);
		
		Hbox boxProductQty1 = new Hbox();

		Label l=new Label();

		if(extraProductList_m !=null && extraProductList_m.size()>0)
		{	
			for(int i=0;i<extraProductList_m.size();i++ )
			{
				//System.out.println("------actionOK------3--4---------i="+i);
				
				//System.out.println("------actionOK------3--4---1------extraProductList_m="+extraProductList_m);
				v_m=(Vector)extraProductList_m.get(i);
		
				if(v_m !=null)
				{
					boxProductQty1 = new Hbox();
					boxProductQty1.setWidth("100%");
 					boxProductQty1.setStyle("border: 1px outset;");
					
					productRow =productRows.newRow();//22-03-09
					
					//System.out.println("------actionOK------3--4---v_m:::"+v_m);
					String s="";
					for (int k=0;k<v_m.size();k++)
					{
						//System.out.println("---------chk------------k="+k);
						if(k>2)
						{
							continue;
						}
						if(k==2)
						{
							//System.out.println("---------chk1------------");
							Textbox extraproductQty2=(Textbox)v_m.get(k);
							//System.out.println("---------chk2------------extraproductQty2.getValue()::"+extraproductQty2.getValue());
							//System.out.println("---------chk3------------");
							//boxProductQty.appendChild(extraproductQty2);
							//boxProductQty1.appendChild(extraproductQty2);
							
							productRow.appendChild(extraproductQty2);//22-03-09
							//System.out.println("---------chk4------------");
						}
						else
						{
							//System.out.println("---------chk5------------");
							s=(String)v_m.get(k);
							//System.out.println("---------chk6------------s::"+s);
							l=new Label(s);
							//System.out.println("---------chk7------------");
							//boxProductQty.appendChild(l);
							//boxProductQty1.appendChild(l);
							productRow.appendChild(l);//22-03-09
							//System.out.println("---------chk8------------");
						}
					}//v_m.size() loop end
				}//v_m !=null
				//extraProductPanel.setStyle("background-color:blue;");
				//extraProductPanel.setStyle("background-color:#AFDCEC;");
			}//extraProductList_m.size()
		}//(extraProductList_m !=null
		//extraProductPanel.appendChild(boxProductQty);
		//extraProductPanel.appendChild(boxProductQty1);
		//System.out.println("----actionOK--------4---1--------");
		//extraProductPanel.appendChild(boxProductQty1);
		//testPanel_m.appendChild(extraProductPanel);
		//System.out.println("----actionOK--------4---2--------");
		sizeIt();
	}	//	actionOK


	public void onEvent(Event e) throws Exception 
	{
		// TODO Auto-generated method stub
		Object source = e.getTarget();
		//
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{ 
			//if(chkProductAttribute()) // ayesha for std cost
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
			
			//==ayesha for std cost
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
			//end for std cost
			
			//System.out.println("-------------e.getSource() == productField 3-----------------"+m_product.getM_Product_ID());
			//loadProductAttribueSet(m_product); //by ayesha for std cost
			//System.out.println("-------------e.getSource() == productField 4-----------------");
			
			reSize();
			//System.out.println("-------------e.getSource() == productField 7-----------------");
		}
		
		
	}


	
	public void valueChange(ValueChangeEvent evt) {
		
		String name = evt.getPropertyName();
		Object value = evt.getNewValue();
		if (name.equals("M_Product_ID"))
		{
			productSearch.setValue(value);

			if(value !=null)
			{
				int m_M_Product_ID = ((Integer)value).intValue();
				m_product = MProduct.get (Env.getCtx(), m_M_Product_ID);

				if(CheckProduct(m_M_Product_ID) <= 0) {
					productSearch.setValue(null);
					String msg= "Product : "+ m_product.getValue()+"- "+m_product.getName() +" is not Correct";
					FDialog.error(m_WindowNo, this, "Error", msg);
					dispose();
				}
				
				m_qty = new BigDecimal(productQty.getValue());
				
				
				//==ayesha for std cost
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
				//end for std cost
				
				//System.out.println("-------------e.getSource() == productField 3-----------------"+m_product.getM_Product_ID());
				//loadProductAttribueSet(m_product); //by ayesha for std cost
				//System.out.println("-------------e.getSource() == productField 4-----------------");
				
				reSize();
			}
		}
		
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
	
	private int  CheckProduct(int p_ID) {
		int M_Product_ID =0;
		String sql = "	SELECT M_Product_ID "+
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
				   " SELECT m_product_category_id, m_product_category_parent_id FROM m_product_category WHERE name = 'Feed' and ad_client_id = 1000000 "+
				   " UNION "+
				   " SELECT pc.m_product_category_id, pc.m_product_category_parent_id "+
				   " FROM included_m_product_category pcr, m_product_category pc "+
				   " WHERE pc.m_product_category_parent_id = pcr.m_product_category_id) "+
			"	SELECT m_product_category_id "+
			"	FROM included_m_product_category) "+
			"	    ) "+
			"	    and p.IsActive='Y' "
			+ " and p.M_product_ID = "+p_ID+
			"	ORDER BY p.m_product_category_id,p.value" ;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			BigDecimal shortageQty=Env.ZERO;
			while (rs.next())
			{
				M_Product_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return M_Product_ID;
	}
}	//	VLocatorDialog
