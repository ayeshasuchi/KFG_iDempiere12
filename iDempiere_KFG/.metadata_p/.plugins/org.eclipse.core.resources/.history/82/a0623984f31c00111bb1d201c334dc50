
package org.adempiere.webui.editor;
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
import java.util.StringTokenizer;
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
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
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
public class WAddIcecreamProductEditor extends Window implements EventListener, ValueChangeListener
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
	//public WAddIcecreamProductEditor (GridWindow window,int windowNo,String title,VerticalBox testPanel,ArrayList extraProductList,HashMap extraproductHashMap,boolean mappable,String postn,int locatnId)
	public WAddIcecreamProductEditor (GridWindow window,int windowNo,String title,Groupbox testPanel,ArrayList extraProductList,HashMap extraproductHashMap,boolean mappable,String postn,int locatnId)
	//public WAddIcecreamProductEditor(GridWindow window, int windowNo, String string,Groupbox xtaProdSubPanel, ArrayList extraProductList,Object object, boolean b, String string2, int locator_ID) 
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

	
	public WAddIcecreamProductEditor (GridWindow window,int windowNo,String title,Groupbox testPanel,ArrayList extraProductList,HashMap extraproductHashMap,boolean mappable,String postn,int locatnId,int adOrgId)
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
	private static CLogger log = CLogger.getCLogger(WAddIcecreamProductEditor.class);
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
	
	private Listbox attributeField = new Listbox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	ArrayList avlQtyList=new ArrayList();
	  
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
	 int attributeSetInstance_ID=0;
	 int ad_Org_ID=0;
	 boolean flag=false;
	 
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
	Label lblProduct = new Label();
	Label lblQty = new Label();
	Label lblAtb = new Label();
	/**
	 *	Static component init
	 *  @throws Exception
	 */
	private void jbInit() //throws Exception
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
		
		
		attributeField.setRows(1);
		attributeField.setMold("select");
		KeyNamePair[] keyNamePair1 = getAttributeSetInstance(0,0,0);
		
		//System.out.println("keyNamePair len"+keyNamePair.length);
		
		for (int i = 0; i < keyNamePair1.length; i++)
		{
			attributeField.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
		}	
		
		Hbox boxProductQty = new Hbox();
		
		lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
	 	lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
	 	lblAtb =new Label(Msg.translate(Env.getCtx(), "Attributeset Instance"));
		
		productQty.setValue("1");
		productField.addEventListener(Events.ON_SELECT, this);
		productQty.addEventListener(Events.ON_CHANGE, this);
		
		boxProductQty.setWidth("100%");
		//boxProductQty.setWidths("30%, 30%, 10%, 30%");
		boxProductQty.appendChild(lblProduct);
		boxProductQty.appendChild(productField);
		boxProductQty.appendChild(lblQty);
		boxProductQty.appendChild(productQty);	
		//boxProductQty.appendChild(lblAtb);	
		//boxProductQty.appendChild(attributeField);
		//System.out.println("------WAddProductEditor----2--jbInit-2");
		this.appendChild(boxProductQty);
		
		panel.setAlign(BorderLayout.CENTER);
		//productAttribute1.setVisible(flag);
		//this.appendChild(productAttribute1.getComponent());
		//this.appendChild(panel);
		
		this.appendChild(lblAtb);	
		this.appendChild(attributeField);
		//System.out.println("------WAddProductEditor----2--jbInit-3");
		southPanel.appendChild(confirmPanel);
		//System.out.println("------WAddProductEditor----2--jbInit-4");
		confirmPanel.addActionListener(Events.ON_CLICK, this);
		
		this.appendChild(southPanel);
		this.setTitle("Add Extra product");
		this.setClosable(true);
		this.setBorder("normal");
		//this.setWidth("800Px"); //11 feb
		//this.setHeight("120px");
		//this.setAttribute("mode","modal"); //blocked by Ayesha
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
		String sql = "SELECT M_Product_ID, p.value||' '|| '['|| p.Name||'/'||uom.uomsymbol ||']'  from m_product p,m_product_category pc ," +
		"c_uom uom WHERE p.IsActive='Y'  and   p.m_product_category_id =pc.m_product_category_id  and  p.c_uom_id=uom.c_uom_id " +
		"and pc.m_product_category_id in ( select m_product_category_id from m_product_category " +
		"where m_product_category_parent_id in (select m_product_category_id  from m_product_category  " +
		"where name like 'Ice cream MIX' ) ) ORDER BY p.m_product_category_id,p.value ";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);


		
	}	//	getProducts
	
	private KeyNamePair[] getAttributeSetInstance(int loc_id,int ad_org_id,int m_prd_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = "SELECT s.M_AttributeSetInstance_ID,asi.description  ||'   '||'['||'AvlQty = '||"+ 
					" sum(coalesce(s.qtyonhand ,0))||']' AS DescriptnAndQtyAvailable"+
					//" FROM M_Storage s  JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+  //Ayesha
					" FROM M_StorageOnHand s  JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
					"  JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" +
					"  JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)"+
					" WHERE s.AD_Org_ID="+ad_org_id+" AND l.M_Locator_ID="+loc_id+" AND s.AD_Client_ID="+AD_Client_ID +
					" AND p.m_product_id="+m_prd_id+
					" and p.M_Product_ID in ( select m_product_id from m_product p,m_product_category pc  " +				
					" where p.m_product_category_id =pc.m_product_category_id and "+
					" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where "+
					" (name like 'Ice cream MIX') ) )"+
					" AND  asi.m_attributeset_id !=0  " +
					" group by  s.M_AttributeSetInstance_ID,asi.guaranteedate,asi.description,p.Value"+
					" Having sum (s.QtyOnHand) > 0"+
					" order by p.Value,asi.guaranteedate";
		
		
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getAttributeSet Instance
	
	private ArrayList getAttributeSetInstance1(int loc_id,int ad_org_id,int m_prd_id)
	{
		ArrayList data=new ArrayList();
		data.clear();
		//StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "SELECT s.M_AttributeSetInstance_ID,"+ 
					"sum(coalesce( s.qtyonhand ,0)) AS QtyAvailable"+
					//" FROM M_Storage s  JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+  //Ayesha
					" FROM M_StorageOnHand s  JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
					"  JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)" +
					"  JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)"+
					"WHERE s.AD_Org_ID="+ad_org_id+" AND l.M_Locator_ID="+loc_id+"" +
					" AND s.AD_Client_ID="+AD_Client_ID +
					" AND p.m_product_id="+m_prd_id+
					" and p.M_Product_ID in ( select m_product_id from m_product p,m_product_category pc  " +				
					" where p.m_product_category_id =pc.m_product_category_id and"+
					" pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where " +
					" (name like 'Ice cream MIX') ) )"+
					"AND  asi.m_attributeset_id !=0  " +
					" group by  s.M_AttributeSetInstance_ID,asi.description,p.Value"+
					" Having sum (s.QtyOnHand) > 0"+
					" order by p.Value";
		
		//
		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if((rs.getBigDecimal(2)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getBigDecimal(2));
					//System.out.println("Bom Product avl & s.M_Attributesetinstance_ID ----------------------"+line);
					data.add(line);		
					}
				        ////
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return  data;	
		
	}	

	private void loadProductAttribueSet(MProduct m_product)
	{
		//System.out.println("----------------VaddProd-------1--------------------");
		//this.removeChild(productAttribute1.getComponent());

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
				 //lookup=new MPAttributeLookup(Env.getCtx(),m_WindowNo);

				// productAttribute1=new WPAttributeEditor1(m_mTab,gf,M_Product_ID,M_ProductBOM_ID,M_AttributeSetInstance_ID);
				 
					//int M_Product_ID1=m_product.getM_Product_ID();
				 	attributeField.removeAllItems();
					attributeField.setRows(1);
					attributeField.setMold("select");
					KeyNamePair[] keyNamePair1 = getAttributeSetInstance(locationId,ad_Org_ID,M_Product_ID);
					
					//System.out.println("keyNamePair len"+keyNamePair.length);
					
					for (int i = 0; i < keyNamePair1.length; i++)
					{
						attributeField.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
					}				
				
				 //int x=0;
				// productAttribute1.setValue(x);
				 //System.out.println("ffdssd2222");
				 //flag=true;
				// lblProduct.setValue("");
				// lblQty.setValue("");
				// lblAtb.setValue("");			
				// productField.removeAllItems();
				// jbInit();
				 //this.appendChild(productAttribute1.getComponent());
				 //productAttribute1.setVisible(true);
				
				 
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
		productListPanel.setStyle("height:145px; width:100%; overflow:auto");//22-03-09
		productListPanel.appendChild(productLayout);//22-03-09
		
		
		v_m=new Vector();
		v_m.add(m_product.getName());// v[0]
		
		//System.out.println("----actionOK--------2-----------");
		//Object productAttribute1Value = productAttribute1.getValue();
		Object productAttribute1Value = attributeField.getSelectedItem();
		//System.out.println("productAttribute1Value::"+productAttribute1Value+"productAttribute1Valuedisplay"+productAttribute1.getDisplay());
		if(productAttribute1.getDisplay() !=null && productAttribute1.getDisplay().equals(""))
		{
			//System.out.println("%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%"+productAttribute1Value);
		}
		
		ListItem listitem2= attributeField.getSelectedItem();
		Object attributeFieldvalue =null;
		KeyNamePair attributeFieldKeyNamePair = null;
		if (listitem2 != null)
		{
			attributeFieldKeyNamePair = (KeyNamePair)listitem2.getValue();
			attributeFieldvalue= attributeFieldKeyNamePair.getKey();
			attributeSetInstance_ID=Integer.valueOf( attributeFieldvalue+"").intValue();
		}
		
		
		v_m.add(attributeFieldKeyNamePair.getName());
		//v_m.add(productAttribute1.getDisplay());// v[1]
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
					boxProductQty1.setWidths("40%,20%,40%");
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
			ListItem listitem3= attributeField.getSelectedItem();
			Object attributeFieldvalue =null;
			KeyNamePair productCategoryFieldKeyNamePair = null;
			int atb_id=0;
			if (listitem3 != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitem3.getValue();
				attributeFieldvalue= productCategoryFieldKeyNamePair.getKey();
				atb_id=Integer.valueOf( attributeFieldvalue+"").intValue();
			
				
			if(atb_id <= 0)
			{
				FDialog.error(m_WindowNo, "FillMandatory","Attributeset Instance");
				return;
			}
			}
			//if(atb_id > 0)
			//{
				int M_Product_ID=m_product.getM_Product_ID();
				BigDecimal avQty=Env.ZERO;
				int atbId=0;
				/*
			 	m_qty = new BigDecimal(productQty.getValue());
				
				avlQtyList=getAttributeSetInstance1(locationId,ad_Org_ID,M_Product_ID);
				for(int i=0;i<avlQtyList.size();i++)
				{
					Vector qty=(Vector)avlQtyList.get(i);
					atbId=(Integer)qty.get(0);
				
					if(atbId==atb_id)
					{
						avQty=(BigDecimal)qty.get(1);	
					}
				}
				if(m_qty.compareTo(avQty)==1)
				{
					FDialog.error(m_WindowNo, this, "Error", "Consume quantity must be less than/equal available quantity");
					return;
				}
				*/
			//}
			//	else
				{
					if(chkProductAttribute())
					{	
						actionOK();
						dispose();
					}
				}
			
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
			
			
			//System.out.println("-------------e.getSource() == productField 3-----------------"+m_product.getM_Product_ID());
			loadProductAttribueSet(m_product);
			//System.out.println("-------------e.getSource() == productField 4-----------------");
			
			reSize();
			//System.out.println("-------------e.getSource() == productField 7-----------------");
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

			 		
			ListItem listitem3= attributeField.getSelectedItem();
			Object attributeFieldvalue =null;
			KeyNamePair productCategoryFieldKeyNamePair = null;
			int atb_id=0;
			if (listitem3 != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitem3.getValue();
				attributeFieldvalue= productCategoryFieldKeyNamePair.getKey();
				atb_id=Integer.valueOf( attributeFieldvalue+"").intValue();
			
			if(atb_id <= 0)
			{
				FDialog.error(m_WindowNo, "FillMandatory","Attributeset Instance");
				retVal=false;
			}
			}
			
			int M_Product_ID=m_product.getM_Product_ID();
			BigDecimal avQty=Env.ZERO;
			int atbId=0;
			m_qty = new BigDecimal(productQty.getValue());
			avlQtyList=getAttributeSetInstance1(locationId,ad_Org_ID,M_Product_ID);
			for(int i=0;i<avlQtyList.size();i++)
			{
				Vector qty=(Vector)avlQtyList.get(i);
				 atbId=(Integer)qty.get(0);
				
				if(atbId==atb_id)
				{
					 avQty=(BigDecimal)qty.get(1);	
				}
			}
			if(m_qty.compareTo(avQty)==1)
			{
				FDialog.error(m_WindowNo, this, "Error", "Consume quantity  must be less than/equal available quantity");
				retVal=false;
			}
		
			 else
			 {
			 	retVal=true;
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
