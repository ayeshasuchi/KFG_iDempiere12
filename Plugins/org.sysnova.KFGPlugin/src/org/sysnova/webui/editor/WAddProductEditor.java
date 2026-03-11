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
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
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
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Hbox;

/**
 *	Dialog to enter Warehouse Locator Info
 *
 *  @author 	muntasim
 *  @version 	$Id: WAddProductEditor.java,v 1.2 2008/08/20 10am 
 */
public class WAddProductEditor extends Window implements EventListener, ValueChangeListener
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
	public WAddProductEditor (GridWindow window,int windowNo,String title,VerticalBox testPanel,ArrayList extraProductList,HashMap extraproductHashMap,boolean mappable,String postn,int locatnId)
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

	private int				m_WindowNo;
	//
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WAddProductEditor.class);
	//
	private VerticalBox panel = new VerticalBox();
	
	private Panel mainPanel = new Panel();
	private Panel southPanel = new Panel();
	private BorderLayout panelLayout = new BorderLayout();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private BorderLayout southLayout = new BorderLayout();
	private  FlowLayout flowLayout = new FlowLayout();
	
	VerticalBox testPanel_m;
	
	Vector v_m=new Vector();
	ArrayList extraProductList_m=new ArrayList();
	VerticalBox extraProductPanel = new VerticalBox();
	
	private Listbox productCategoryField = new Listbox(); //Shusmita
	private Listbox productField = new Listbox();
	private WSearchEditor productSearch = null;  //====Added by shusmita on 20-08-15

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
	 int M_Product_Category_ID=0;   //Shusmita
	 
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

	
	/**
	 *	Static component init
	 *  @throws Exception
	 */
	private void jbInit() throws Exception
	{
		//System.out.println("------WAddProductEditor----2 1  jbInit ---");
		
		/*productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		KeyNamePair[] keyNamePair1 = getProductCategory();	 //Shusmita	
		
		for (int i = 0; i < keyNamePair1.length; i++)
		{
			productCategoryField.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
		}
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		
		productField.setRows(1);
		productField.setMold("select");

		//KeyNamePair[] keyNamePair = getProducts(); //blocked by Shusmita
		KeyNamePair[] keyNamePair = getProductsByCategory(0); //Shusmita
		
		//System.out.println("keyNamePair len"+keyNamePair.length);
		
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}*/
		
		Hbox boxProductQty = new Hbox();
		
		Label lblProductCategory = new Label(Msg.translate(Env.getCtx(), "Product Category")); //Shusmita
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		
		//===========Added by Shusmita on 20-08-15======
		Hbox boxProductQty1 = new Hbox();
		boxProductQty1.setWidth("400px");
		//boxProductQty1.setWidths("20%,100%,100%,30%");

		boxProductQty1.appendChild(lblProduct);
		//boxProductQty1.appendChild(productField);
		boxProductQty1.appendChild(productSearch.getComponent());
		this.appendChild(boxProductQty1);
		

		productQty.setValue("1");
		//productField.addEventListener(Events.ON_SELECT, this);
		productQty.addEventListener(Events.ON_CHANGE, this);
		
		Hbox boxProductQty2 = new Hbox();
		boxProductQty2.setWidth("340px");
		boxProductQty2.setHeight("10px");
		this.appendChild(boxProductQty2);

		//===========End by Shusmita on 20-08-15======

		
		productQty.setValue("1");
		//productField.addEventListener(Events.ON_SELECT, this);
		productQty.addEventListener(Events.ON_CHANGE, this);
		boxProductQty.setWidth("340px");

		//boxProductQty.setWidth("100%");
		//boxProductQty.setWidths("30%, 30%, 10%, 30%");
		//boxProductQty.appendChild(lblProductCategory); //Shusmita
		//boxProductQty.appendChild(productCategoryField); //Shusmita
		//boxProductQty.appendChild(lblProduct); //blocked by Shusmita
		//boxProductQty.appendChild(productField); //blocked by Shusmita
		boxProductQty.appendChild(lblQty);
		boxProductQty.appendChild(productQty);

		//System.out.println("------WAddProductEditor----2--jbInit-2");
		
		this.appendChild(boxProductQty);
		
		//Added by Shusmita
		/*Hbox boxProductQty1 = new Hbox();
		boxProductQty1.setWidth("100%");
		boxProductQty1.setWidths("0%,0%");
		boxProductQty1.appendChild(lblProduct);
		boxProductQty1.appendChild(productField);
		this.appendChild(boxProductQty1);*/
		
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
		
		//M_Product
		int AD_Column_ID = 1402;       
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		productSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		productSearch.addValueChangeListener(this);
		
	}   //  dynParameter
	
	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	/*private KeyNamePair[] getProducts()
	{
//		String sql = "SELECT M_Product_ID, Name "
//			+ "FROM M_Product "
//			+ "WHERE IsActive='Y' "
//			+ "ORDER BY Name";

		String sql ="" 
			+ " SELECT M_Product_ID, p.value||'  ['|| p.Name||'/'||uom.uomsymbol ||']' " 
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
			+ " name like 'Breeder Feed' " 
			+ " or name like 'Vaccine' " 
			+ " or name like 'Medicine' " 
			+ " or name like 'Chemical' "
			+ " or name like 'Disinfectant' "
			+ " or name like 'Shed Others' "  // 25 July 09
			+ " or name like 'Broiler Feed' "  // 15 Nov 09
			+ " or name like '%Commercial Layer Feed' "  // 14 Sep 10
			//+ " or name like 'General' "
			+ " ) "
			+ " ORDER BY p.m_product_category_id,p.value ";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
		//Muntasim 7 jan
//		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
//			sql, "M_Product", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
		
	}	//	getProducts
	*/
	
	//Added by Shusmita
/*	private KeyNamePair[] getProductsByCategory(int ProductCategory_ID)
	{

		String sql ="" 
			+ " SELECT M_Product_ID, p.value||'  ['|| p.Name||'/'||uom.uomsymbol ||']' " 
			+ " from m_product p,m_product_category pc ,c_uom uom"
			+ " WHERE p.IsActive='Y' "
			+ " and  "
			+ " p.m_product_category_id =pc.m_product_category_id "
			+ " and  "
			+ " p.c_uom_id=uom.c_uom_id " 
			+ " and "
			+ " pc.m_product_category_id = "+ProductCategory_ID			
			+ " ORDER BY p.m_product_category_id,p.value ";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
		
	}*/	//	getProducts
	
	//Added by Shusmita
/*	private KeyNamePair[] getProductCategory()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = "Select M_Product_Category_ID,name from M_Product_Category where" +
				" (name like 'Breeder Feed' or name like 'Vaccine' or name like 'Medicine' or name like 'Chemical' or name like 'Disinfectant' " +
				" or name like 'Shed Others' or name like 'Broiler Feed' or name like '%Commercial Layer Feed'  or name like 'Gas'  or name like 'Oil') " +
				" and isActive='Y' and AD_Client_ID="+AD_Client_ID+" order by Name";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getProductCategory Instance
	*/
	
	//==============Added by Shusmita on 20-08-15 =============
	
	private boolean getListedProductCategory( int m_M_Product_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		boolean isChecked=false;
		String sql ="" 
			+ " SELECT pc.m_product_category_id " 
			+ " from m_product p,m_product_category pc "
			+ " WHERE p.IsActive='Y' and p.M_Product_ID="+m_M_Product_ID
			+ " and  "
			+ " p.m_product_category_id =pc.m_product_category_id "
			+" and (pc.name like 'Breeder Feed' or pc.name like 'Vaccine' or pc.name like 'Medicine' or pc.name like 'Chemical' or pc.name like 'Disinfectant' " 
			+" or pc.name like 'Shed Others' or pc.name like 'General' or pc.name like 'Broiler Feed' or pc.name like '%Commercial Layer Feed'  or pc.name like 'Gas'  or pc.name like 'Oil') " 
			;
		System.out.println("getProducts::sql"+sql);
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				isChecked=true;
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return isChecked;
	}	//	getListedProductCategory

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
		
		System.out.println("--11");
		testPanel_m.setHeight("100%");
		extraProductPanel.setVisible(true);
		System.out.println("--12");
		
		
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
		extraProductPanel.setWidth("80%");
		extraProductPanel.setHeight("100%");
		
		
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
		
		System.out.println("------canMap::"+canMap);
		if(canMap)
		{	
			System.out.println("------vprod dialog------extraproduct_hm::"+extraproduct_hm);
			if(extraproduct_hm.containsKey(position))
			{
				System.out.println("------vprod dialog------containsKey--------");
				extraproduct_hm.remove(position);
				System.out.println("------vprod dialog------3--2---extraproduct_hm------"+extraproduct_hm);
			}
			extraproduct_hm.put(position, extraProductList_m);
			System.out.println("------vprod dialog------3--2--------extraproduct_hm-"+extraproduct_hm);
		}

		
		System.out.println("------actionOK------3--3---------extraProductList_m::"+extraProductList_m);
		
		Hbox boxProductQty1 = new Hbox();

		Label l=new Label();

		if(extraProductList_m !=null && extraProductList_m.size()>0)
		{	
			for(int i=0;i<extraProductList_m.size();i++ )
			{
				System.out.println("------actionOK------3--4---------i="+i);
				
				System.out.println("------actionOK------3--4---1------extraProductList_m="+extraProductList_m);
				v_m=(Vector)extraProductList_m.get(i);
		
				if(v_m !=null)
				{
					boxProductQty1 = new Hbox();
					boxProductQty1.setWidth("100%");
 					boxProductQty1.setStyle("border: 1px outset;");
					System.out.println("------actionOK------3--4---v_m:::"+v_m);
					String s="";
					for (int k=0;k<v_m.size();k++)
					{
						System.out.println("---------chk------------k="+k);
						if(k>2)
						{
							continue;
						}
						if(k==2)
						{
							System.out.println("---------chk1------------");
							Textbox extraproductQty2=(Textbox)v_m.get(k);
							//System.out.println("---------chk2------------extraproductQty2.getValue()::"+extraproductQty2.getValue());
							//System.out.println("---------chk3------------");
							//boxProductQty.appendChild(extraproductQty2);
							boxProductQty1.appendChild(extraproductQty2);
							//System.out.println("---------chk4------------");
						}
						else
						{
							System.out.println("---------chk5------------");
							s=(String)v_m.get(k);
							//System.out.println("---------chk6------------s::"+s);
							l=new Label(s);
							//System.out.println("---------chk7------------");
							//boxProductQty.appendChild(l);
							boxProductQty1.appendChild(l);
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
		System.out.println("----actionOK--------4---1--------");
		extraProductPanel.appendChild(boxProductQty1);
		testPanel_m.appendChild(extraProductPanel);
		System.out.println("----actionOK--------4---2--------");
		sizeIt();
	}	//	actionOK


	public void onEvent(Event e) throws Exception 
	{
		// TODO Auto-generated method stub
		Object source = e.getTarget();
		//
		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(m_product != null){
				if(chkProductAttribute())
				{	
					actionOK();
					dispose();
				}
			}
			else{
				FDialog.error(m_WindowNo, "FillMandatory","Please choose product");
				return;
			}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
		
		//Added by Shusmita
		/*else if (source == productCategoryField)
		{
			M_Product_Category_ID=0;
			ListItem listitemProductCategory =  productCategoryField.getSelectedItem();
			KeyNamePair productCategoryFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			productField.removeAllItems();
			productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
			wareHouseFieldvalue= productCategoryFieldKeyNamePair.getKey();
			M_Product_Category_ID=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			
			if(M_Product_Category_ID >0)
			{
				KeyNamePair[] keyNamePair = getProductsByCategory(M_Product_Category_ID);
				productField.removeAllItems();
				for (int i = 0; i < keyNamePair.length; i++)
				{
					productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
			}
		}*/
		
		/*else if (source == productField)
		{
			//System.out.println("-------------e.getSource() == productField 1-----------------");
			//get product id
			m_qty = new BigDecimal(productQty.getValue());
			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			
			
			//System.out.println("-------------e.getSource() == productField 3-----------------"+m_product.getM_Product_ID());
			loadProductAttribueSet(m_product);
			//System.out.println("-------------e.getSource() == productField 4-----------------");
			
			reSize();
			//System.out.println("-------------e.getSource() == productField 7-----------------");
		}*/
		
		
	}


	
	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (name.equals("M_Product_ID"))
		{
			productSearch.setValue(value);

			if(value !=null)
			{
				int m_M_Product_ID = ((Integer)value).intValue();		
				
				boolean isCorrect=getListedProductCategory(m_M_Product_ID);

				if(isCorrect)
				{
					m_qty = new BigDecimal(productQty.getValue());
					ListItem listitem = productField.getSelectedItem();
					KeyNamePair pp = null;
					if (listitem != null)
						pp = (KeyNamePair)listitem.getValue();
					m_product = MProduct.get (Env.getCtx(), m_M_Product_ID);
					
					
					//System.out.println("-------------e.getSource() == productField 3-----------------"+m_product.getM_Product_ID());
					loadProductAttribueSet(m_product);
					//System.out.println("-------------e.getSource() == productField 4-----------------");
					
					reSize();
					//System.out.println("-------------e.getSource() == productField 7-----------------");
				}
				else{
					FDialog.error(m_WindowNo, this, "Error", "Selected product is not in listed Category");
					productSearch.setValue(null);
					m_product=null;
					return;
				}
				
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
}	//	VLocatorDialog
