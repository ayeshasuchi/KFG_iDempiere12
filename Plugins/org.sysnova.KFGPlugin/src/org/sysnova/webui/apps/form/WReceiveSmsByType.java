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
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import javax.swing.text.StyledEditorKit.BoldAction;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.NumberBox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrderLine;
import org.compiere.model.MProduct;
import org.compiere.model.MWindow;
import org.compiere.model.X_C_BPartner;
import org.compiere.model.X_C_Order;
import org.compiere.model.X_C_OrderLine;
import org.sysnova.model.MOrderExt;
import org.sysnova.model.MOrderLineExt;
import org.sysnova.model.X_M_BID;
import org.sysnova.model.X_M_BIDLine;
import org.compiere.model.X_M_Product;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.sysnova.webui.factory.ReceiveSmsByType;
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
import org.adempiere.util.Callback;


/*
 * 
 * This WReceiveSMS 
 * @version v 1.0   2011/08/06 12:14 PM  Muntasim
 * 
 */
public class WReceiveSmsByType extends ReceiveSmsByType implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms";  /*real server*/
	 
	//private final String URL = "jdbc:postgresql://172.16.253.240:5432/sms";
	//private final String URL = "jdbc:postgresql://172.16.253.240:5432/sms_31aug2016";

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WReceiveSmsByType.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	//private Label orgLabel = new Label();
	//private WEditor orgField;
	private Label locatorLabel = new Label();
	//private Label wareHouseLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer            */
	private GridTab m_mTab = null;
	/** Other parameters   */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName="InternalProductMovement";
	String trxName=Trx.createTrxName("KRsms"); // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	//private int AD_Org_ID=0;
	private int M_Bid_ID=0;
	private int productCategory_ID=0;
	private String productType="";
	private String smsTextForDesc="";
	

	/**	Line Counter				*/
	private int			m_productLine = 0;
	//private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	private ArrayList<String> m_BidlineIdList = new ArrayList<String>();
	private ArrayList<Textbox> m_order_id_List = new ArrayList<Textbox>();
	private ArrayList<NumberBox> m_order_qty_List = new ArrayList<NumberBox>();
	private ArrayList<Textbox> remarks_List = new ArrayList<Textbox>();
	private HashMap m_order_id_map = new HashMap();
	private ArrayList<NumberBox> additional_List = new ArrayList<NumberBox>();
	//private ArrayList<NumberBox> price_List = new ArrayList<NumberBox>();
	private ArrayList bp_List = new ArrayList();
	private ArrayList price_List = new ArrayList();
	
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList	m_locatorList = new ArrayList();
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox bidInfoField = new Listbox();

	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	
	KeyNamePair[] bidKeyNamePair ;
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isBeforeSave = false;
	boolean isEntered=false; // 29 July 09
	String versionNo="v 1.1.0 2011/10/06"; //06 Oct 11 12.32 PM
	int M_Movement_ID=0; // 01 Sep 09
	private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Listbox productCategoryField = new Listbox();//08 Nov 09
	
	Grid summaryLayout = new Grid(); 
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow=null; 
	private HashMap summaryMap=new HashMap(); 
	private Textbox order_no; // 12 Aug 09
	private Textbox remarks;
	String dbserver_ip="";
	java.sql.Connection con = null;
	private Button addButton=new Button("Add");
	private Button sendButton=new Button("Send");
	private Button POButton=new Button("Purchase");
	
	private Label orgLabel = new Label();
	//private WEditor orgField;
	private Listbox orgField = new Listbox();
	private int AD_Org_ID=0;
	
	private Label numberLabel = new Label();
	private NumberBox number_box=new NumberBox(true); 
	private String m_trxName1 = null;
	public String m_bid_value = null;
	
	private NumberBox additional_box=new NumberBox(true);
	private NumberBox price_box=new NumberBox(true);
	//private NumberBox negotiateprice_box=new NumberBox(true);
	private NumberBox negotiateprice_box=new NumberBox(false);
	private WNumberEditor negotiateprice=new WNumberEditor();
	
	private Label reqNOLabel = new Label();
	private Textbox reqNO =new Textbox();
	private Textbox desc_textBox = new Textbox("");
	
	//==========Added by shusmita on 05-11-2017===============
	
	private WNumberEditor approvedRate=new WNumberEditor();
	private WNumberEditor salableQty=new WNumberEditor();
	
	//===========End by Shusmita
	
	//private WDateEditor dateField = new WDateEditor();
	/////////////////////////////////////////////////////////////
	
	public WReceiveSmsByType()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");

	      	
			 confirmPanel = new ConfirmPanel(true);
			 try {
				dynParameter();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			//	Top Selection Panel
			 createSelectionPanel();
			//	Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	/*
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");

	      	
			 confirmPanel = new ConfirmPanel(true);
			 try {
				dynParameter();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			//	Top Selection Panel
			 createSelectionPanel();
			//	Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
	}*/	//	init

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		
		if (m_selectionList != null)
			m_selectionList.clear();
		
		if(price_List != null)
			price_List.clear();
		
		if (m_productList != null)
			m_productList.clear();
		
		if (m_qtyList != null)
			m_qtyList.clear();

		if (m_BidlineIdList != null)
			m_BidlineIdList.clear();

		if (m_order_id_List != null)
			m_order_id_List.clear();
		
		
		
		if (additional_List != null)
			additional_List.clear();
		

		if (m_order_qty_List != null)
			m_order_qty_List.clear();
		
		if (m_order_id_map != null)
			m_order_id_map.clear();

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
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		//orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		//orgField.addValueChangeListener(this);
		/* 
		for (int i = 0; i < orgL.getSize(); i++)
	     {
            Object obj = orgL.getElementAt(i);
            if (obj instanceof KeyNamePair)
            {
            	
                KeyNamePair lookupKNPair = (KeyNamePair) obj;
                int y=lookupKNPair.getKey();
                if(orgL.getSize()==2 && y!=-1)
                {
                	AD_Org_ID=lookupKNPair.getKey();
                }
                else
                {
                	//System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
                }
            }
	     }*/
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		//locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		locatorLabel.setValue("BidInfo");
		String tooltiptext="Bid Name [Bid ID-Processed/NonProcessed ]";
		locatorLabel.setTooltiptext(tooltiptext);
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		orgLabel.setText("Organization");
		Caption caption = new Caption("Bid Selection"); //01 Aug 09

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
		//row1.setSpans("1,2,1,3");

		//product category
		Label productCategoryLabel=new Label("ProductType:");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = getProductTypes("0");
		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel.rightAlign(),2);
		row1.appendCellChild(productCategoryField,4);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		
		//Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Promise Date"));
		row1.appendCellChild(dateLabel.rightAlign(),2);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.setReadWrite(false);
		
		row1 = rows.newRow();
		//row1.setSpans("1,2,1,3");

		//row1.appendCellChild(orgLabel,1);
		//row1.appendChild(orgField.getComponent());
		KeyNamePair[] orgKeyNamePair = getOrg(productType);
		orgField.setRows(1);
		orgField.setMold("select");
		orgField.setName("selectionLicator");
		
		for (int i = 0; i < orgKeyNamePair.length; i++)
		{
			orgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
		}

		row1.appendCellChild(orgLabel.rightAlign(),2);
		row1.appendCellChild(orgField,4);
		orgField.addEventListener(Events.ON_SELECT, this);
		
		
		reqNOLabel.setText(Msg.getMsg(Env.getCtx(), "Requsition NO"));
		row1.appendCellChild(reqNOLabel.rightAlign(),2);
		row1.appendCellChild(reqNO,2);
		reqNO.setReadonly(true);
		
		
		
		row1 = rows.newRow();
	//	row1.setSpans("1,2,1,3");
		KeyNamePair[] locatorKeyNamePair = getBidInfo("0","");
		bidInfoField.setRows(1);
		bidInfoField.setMold("select");
		bidInfoField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			bidInfoField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel.rightAlign(),2);
		row1.appendCellChild(bidInfoField,4);
		bidInfoField.addEventListener(Events.ON_SELECT, this);
		
		Label textLabel = new Label("Purchase Standard(Terms and Condition)");
		desc_textBox=new Textbox("");
		desc_textBox.setWidth("300px");
		desc_textBox.setHeight("50px");
		desc_textBox.setMultiline(true);
		row1.appendCellChild(textLabel.rightAlign(),2);
		row1.appendCellChild(desc_textBox,5);
		desc_textBox.setReadonly(true);
		
		row1 = rows.newRow();
		//row1.setSpans("1,2,1,3");
		
		String btnText="addButton1";
		addButton=new Button("Process Received SMS");
		addButton.setName(btnText);
		row1.appendCellChild(addButton,2);
		String tooltiptext1="Process the Received SMS from biddders to  Bid table with recieve date and rate";
		addButton.setTooltiptext(tooltiptext1);
		addButton.setEnabled(false);
		addButton.addActionListener(this);
		
		
		
		textLabel = new Label("Negotiated Price");
		row1.appendCellChild(textLabel.rightAlign(),2);
		row1.appendCellChild(negotiateprice.getComponent(),2);
		negotiateprice.addValueChangeListener(this);
		negotiateprice.setReadWrite(false);
		
		textLabel = new Label("Approved Rate");
		row1.appendCellChild(textLabel.rightAlign(),2);
		row1.appendCellChild(approvedRate.getComponent(),2);
		//approvedRate.addValueChangeListener(this);
		//approvedRate.setReadWrite(false);
		
		textLabel = new Label("Salable Qty");
		row1.appendCellChild(textLabel.rightAlign(),1);
		row1.appendCellChild(salableQty.getComponent(),2);
		//approvedRate.addValueChangeListener(this);
		//salableQty.setReadWrite(false);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	
	
	private KeyNamePair[] getOrg(String productType)
	{
		String sql="";
		if(productType !=null && !productType.equals("") && productType.equals("MZ"))
		{
				sql = ""+
					" SELECT " +
					" AD_Org_ID,name " +
					" FROM  AD_Org " +
					" WHERE AD_Org_ID IN (1000261,1000049,1000134,1000141)"+
					" ORDER BY name";	
					  //" ORDER BY decisiondate";
				
		}
		else
		{
			sql="";
			sql = ""+
					" SELECT " +
					" AD_Org_ID,name " +
					" FROM  AD_Org " +
					" ORDER BY name";
			
		}
		System.out.println("sql"+sql);	
					
		return DB.getKeyNamePairs(sql, true);	
	}
	
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getProductTypes(String wareHouseId)
	{
		String sql = ""+
					" SELECT " +
					//" rl.name || '['|| rl.value ||']',AD_Ref_List_ID   " +
					" AD_Ref_List_ID ,rl.value  " +
					" FROM  AD_Reference r  " +
					" join AD_Ref_List rl on (rl.AD_Reference_id=r.AD_Reference_id)" +
					" WHERE  " +
					" r.name ='M_Product_Type'" +
					//" r.AD_Reference_ID=279"+
					" ORDER BY rl.name";	//17 June 09
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);	
	}	//	getWareHouses

	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getBidInfo(String orgId,String productType)
	{
		String ext="";
		if(productType !=null && !productType.equals(""))
				ext=" AND m_product_type='"+productType+"'";
		String sql = ""+
					" SELECT " +
					//" M_BID_ID,name || '['|| value ||'-' || processed ||']'   " +
					" M_BID_ID,decisiondate || '['|| value ||'-' || processed ||']'   " +
					" FROM  M_BID " +
					" WHERE AD_Org_ID="+orgId+
					  ext +
					" ORDER BY M_BID_ID DESC";	
					  //" ORDER BY decisiondate";
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);	
	}	//	getWareHouses

	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_order_id_List.clear();
		additional_List.clear();
		m_order_qty_List.clear();
		m_BidlineIdList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		
		String btnText="sendButton1";
		sendButton=new Button("Send Confirmation SMS");
		sendButton.setName(btnText);
		String tooltiptext1="Send SMS to biddders";
		sendButton.setTooltiptext(tooltiptext1);
		sendButton.setEnabled(false);
		sendButton.addActionListener(this);
		
		btnText="createButton1";
		POButton=new Button("Create PO");
		POButton.setName(btnText);
		tooltiptext1="Create Purchase Order";
		POButton.setTooltiptext(tooltiptext1);
		POButton.setEnabled(false);
		POButton.addActionListener(this);
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		form.appendChild(sendButton);
		form.appendChild(POButton);
		
		grpSelectProd.getChildren().clear();
		if(M_Bid_ID >0)
		{	
			Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Received SMS Information"));
			grpSelectProd.appendChild(title);
		}
		m_productLine=0;
		
		if(M_Bid_ID >0)
		{	
			addProductLines(m_product, m_qty);
			confirmPanel.setEnabled("Ok", true);
		}
		else
		{
			confirmPanel.setEnabled("Ok", false);
		}
	}	//	createMainPanel

	
	public void addProductLines (MProduct product, BigDecimal qty)
	{
		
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

		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}

		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("height:180px; width:100%; overflow:auto");
		productListPanel.appendChild(productLayout);
		
		if(M_Bid_ID>0) 
		{
			productList=getBidList(M_Bid_ID);
		}
		
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("Sl.");
			if(productType.equals("MZ"))
				productColRow.appendCellChild(t,1);
			
			t=new Label("Select");
			productColRow.appendCellChild(t,1);
			
			t=new Label("BP Name");
			productColRow.appendCellChild(t,1);
			t=new Label("Receive Date");
			productColRow.appendCellChild(t,1);
			t=new Label("Order No");
			productColRow.appendCellChild(t,1);
			t=new Label("Ordered Qty");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Additional Qty");
			if(!productType.equals("MZ"))
				productColRow.appendCellChild(t,1);
			
			//----------added by priyanka---------//
			t=new Label("Price");
			if(productType.equals("MZ"))
				productColRow.appendCellChild(t,1);
			
			t=new Label("Negotiated Price");
			if(productType.equals("MZ"))
				productColRow.appendCellChild(t,1);
			
			
			t=new Label("Remarks");
			productColRow.appendCellChild(t,1);
			
			//--------------end----------------------//
			
			
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				int bpId=0;
				String bpName="";
				String m_bidline_id_str="";
				String receivedate="";
				String qtytoorder="";
				String additionalqty = "";
				String rate="";
				String negotiatedPrice = "";
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				bpId=pp.getKey();
				X_C_BPartner CBPartner =new X_C_BPartner(Env.getCtx(), bpId, get_TrxName1());
				bpName= CBPartner.getValue() + " " +pp.getName();
				m_bidline_id_str=(String)productLine.get(2);
				receivedate=(String)productLine.get(3);
				qtytoorder=(String)productLine.get(4);
				rate=(String)productLine.get(5);
				String help = (String)productLine.get(6);
				int sent_outbox_id = (Integer)productLine.get(7);
				additionalqty = (String)productLine.get(8);
				int c_order_id = (Integer)productLine.get(9);
				negotiatedPrice = (String)productLine.get(10);
				String rowNo = (String)productLine.get(11);
				addDisplay(m_bidline_id_str,bpName,receivedate,qtytoorder,rate,help,sent_outbox_id,additionalqty,bpId,c_order_id,negotiatedPrice,rowNo);
			}
		}
	}	//	addBOMLines

	/**
	 * 	Add Line to Display
	 */

	private void addDisplay (String m_bidline_id_str,String bpName,String receivedate,String qtytoorder,String rate,
			String help,int sent_outbox_id,String additionalqty,int bpId,int c_order_id,
			String negotiatedPrice,String rowNo)
	{
		productRow =productRows.newRow();
		//select 
		boolean selected = true;
		String title = "";
		
		Label label = new Label(rowNo);
		label.setTooltiptext(rowNo);
		if(productType.equals("MZ"))
			productRow.appendCellChild(label,1);
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);

		label = new Label(bpName);
		label.setTooltiptext(bpName);
		productRow.appendCellChild(label,1);
		bp_List.add(bpId);
		
		label = new Label(receivedate);
		label.setTooltiptext(receivedate);
		productRow.appendCellChild(label,1);

		String order_id_str="";
		if(m_order_id_map.containsKey(m_bidline_id_str))
			order_id_str=(String)m_order_id_map.get(m_bidline_id_str);
		
		if(c_order_id != 0)
		{
			X_C_Order Order=new X_C_Order(Env.getCtx(), c_order_id, get_TrxName1());
			order_id_str = Order.getDocumentNo();
		}
		
		order_no=new Textbox();
		order_no.setValue(order_id_str);
		order_no.setWidth("70px");
		order_no.setStyle("color: blue;font-weight:bold;");
		order_no.setTooltiptext("Order No");
		m_order_id_List.add(order_no);
		productRow.appendCellChild(order_no,1);
		
		//number_box=new NumberBox(true);
		number_box=new NumberBox(false);
		//number_box.setValue("0");
		number_box.setValue(qtytoorder);
		number_box.setStyle("color: blue;font-weight:bold;");
		number_box.setTooltiptext("Ordered Qty");
		m_order_qty_List.add(number_box);
		productRow.appendCellChild(number_box,1);
		m_BidlineIdList.add(m_bidline_id_str);
		
		/*********Newly added additional box***********/
		//additional_box =new NumberBox(true);
		additional_box =new NumberBox(false);
		additional_box.setValue(additionalqty);
		additional_box.setStyle("color: blue;font-weight:bold;");
		additional_box.setTooltiptext("Additional Qty");
		additional_List.add(additional_box);
		if(!productType.equals("MZ"))
		{
			productRow.appendCellChild(additional_box,1);
		}
		
		
		//price_box = new NumberBox(true);
		price_box = new NumberBox(false);
		price_box.setValue(rate);
		price_box.setStyle("color: blue;font-weight:bold;");
		price_box.setTooltiptext("Offered Price");
		//price_List.add(price_box);
		if(productType.equals("MZ"))
		{
			productRow.appendCellChild(price_box,1);
			price_box.setEnabled(false);
		}
			
		
		//negotiateprice_box = new NumberBox(true);
		negotiateprice_box = new NumberBox(false);
		negotiateprice_box.setValue(negotiatedPrice);
		negotiateprice_box.setStyle("color: blue;font-weight:bold;");
		negotiateprice_box.setTooltiptext("Negotiated Price");
		price_List.add(negotiateprice_box);
		if(productType.equals("MZ"))
		{
			productRow.appendCellChild(negotiateprice_box,1);
			
		}
		
		
		
		if(help == null)
			help = "";
		
		
		remarks=new Textbox();
		remarks.setValue(help);
		remarks.setWidth("90px");
		remarks.setStyle("color: blue;font-weight:bold;");
		remarks.setTooltiptext("Remarks");
		remarks_List.add(remarks);
		productRow.appendCellChild(remarks,1);
		
		
		
		
		if(receivedate ==null || (receivedate !=null && receivedate.equals("")) || (receivedate !=null && receivedate.equals("null"))) //06 Oct 11
		{
			//========added by shusmita on 07-11-2017

			X_M_BIDLine bidline=new X_M_BIDLine(Env.getCtx(),Integer.parseInt(m_bidline_id_str),null);
			String bptype=getBidListBP_type(M_Bid_ID,Integer.parseInt(m_bidline_id_str));
			
			if(bptype != null && bptype.equals("2")){
				
			}
			else{
				if(bidline.getDescription() != null && !bidline.getDescription().equals("")){
					
				}
				else{ 
		//========End by shusmita on 07-11-2017
					cb.setEnabled(false);
					number_box.setEnabled(false); 
					order_no.setEnabled(false);
					remarks.setEnabled(false);
				}
			}
		}
		else
		{
			cb.setEnabled(true);	
		}
		
		if(c_order_id != 0)
		{
			cb.setEnabled(false);
			order_no.setReadonly(true);
			number_box.setEnabled(false); 
			price_box.setEnabled(false);
			remarks.setEnabled(false);
			additional_box.setEnabled(false);
			negotiateprice_box.setEnabled(false);
			
		}
		
		if(sent_outbox_id != 0)
		{
			//cb.setEnabled(false);
			number_box.setEnabled(false);
			remarks.setEnabled(false); 
			order_no.setEnabled(true);
		}

	}	//	addDisplay

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		ListItem listitemProductCategory = productCategoryField.getSelectedItem();
		Object productCategoryFieldvalue =null;
		Object productCategoryFieldName =null;
		KeyNamePair productCategoryFieldKeyNamePair = null;
		if (listitemProductCategory != null)
		{
			productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
			productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
			productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
			productCategory_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
			productType=(String)productCategoryFieldName;
			
			if(productType.equals(new String("MZ")))
			{
				dateField.setReadWrite(true);
				reqNO.setReadonly(false);
				negotiateprice.setReadWrite(true);
				desc_textBox.setReadonly(false);
			}
			else
			{
				
				dateField.setReadWrite(false);
				reqNO.setReadonly(true);
				//negotiateprice.setEnabled(false);
				negotiateprice.setReadWrite(false);
				desc_textBox.setReadonly(true);
			}
		}
		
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
		else if (source == productCategoryField)
		{
			dispose();
			listitemProductCategory = productCategoryField.getSelectedItem();
			productCategoryFieldvalue =null;
			productCategoryFieldKeyNamePair = null;
			if (listitemProductCategory != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
				productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
				productCategory_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
				productType=(String)productCategoryFieldName;
			}
			
			if(productType.contains("MZ"))
			{
				KeyNamePair[] orgKeyNamePair = getOrg(productType);
				orgField.removeAllItems();
				orgField.setRows(1);
				orgField.setMold("select");
				orgField.setName("selectionLicator");
				
				for (int i = 0; i < orgKeyNamePair.length; i++)
				{
					orgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
				}
				orgField.renderAll();
				

			}
			else
			{
				orgField.removeAllItems();
				KeyNamePair[] orgKeyNamePair = getOrg(productType);
				orgField.setRows(1);
				orgField.setMold("select");
				orgField.setName("selectionLicator");
				
				for (int i = 0; i < orgKeyNamePair.length; i++)
				{
					orgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
				}
				orgField.renderAll();
				
			}
			
			
			bidInfoField.removeAllItems();
			if(productCategory_ID >0)
			{
				//Muntasim 23 May 09
				bidKeyNamePair = getBidInfo(""+AD_Org_ID,productType);
				KeyNamePair[] keyNamePair = bidKeyNamePair;
				bidInfoField.removeAllItems();
				for (int i = 0; i < keyNamePair.length; i++)
				{
					bidInfoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				bidInfoField.renderAll();
			}
			negotiateprice.setValue(Env.ZERO);
		}
		else if (source == orgField) //added by priyanka
		{
			dispose();
			listitemProductCategory = orgField.getSelectedItem();
			productCategoryFieldvalue =null;
			productCategoryFieldKeyNamePair = null;
			if (listitemProductCategory != null)
			{
				productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
				productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
				productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
				AD_Org_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
				//productType=(String)productCategoryFieldName;
			}
			
			bidInfoField.removeAllItems();
			if(productCategory_ID >0)
			{
				
				bidKeyNamePair = getBidInfo(""+AD_Org_ID,productType);
				KeyNamePair[] keyNamePair = bidKeyNamePair;
				bidInfoField.removeAllItems();
				for (int i = 0; i < keyNamePair.length; i++)
				{
					bidInfoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				bidInfoField.renderAll();
			}
			
		}
		
		else if (source == bidInfoField)
		{
			ListItem listitemLocator = bidInfoField.getSelectedItem();
			Object bidInfoFieldvalue =null;
			Object bidInfoFieldName =null;
			KeyNamePair bidInfoFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				bidInfoFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				bidInfoFieldvalue= bidInfoFieldKeyNamePair.getKey();
				bidInfoFieldName=bidInfoFieldKeyNamePair.getName();
				M_Bid_ID=Integer.valueOf( bidInfoFieldvalue+"").intValue();
				if(M_Bid_ID>0)
				{	
					//=========Added by shusmita on 05-11-2017
					X_M_BID mbd=new X_M_BID(Env.getCtx(),M_Bid_ID,null);
					
					salableQty.setValue(mbd.getsalableQty());
					approvedRate.setValue(mbd.getapprovedRate());
					
					//=========End
					
					String isProcessed="";
					try
					{
						int token_count=0;
						String part2="";
					    StringTokenizer st1 = new StringTokenizer(""+bidInfoFieldName, "[");
					    while (st1.hasMoreElements()) 
					    {
				            String token = st1.nextToken();
				            if(token_count==1)
				            	part2=token;
				            System.out.println("Token1 = " + token+"token_count:"+token_count);
				            token_count++;
				        }
					    token_count=0;
					    
					    if(part2 !=null && !part2.equals(""))
					    {	
						    st1 = new StringTokenizer(""+part2, "-");
						    while (st1.hasMoreElements()) 
						    {
					            String token = st1.nextToken();
					            if(token_count==0)
					            	m_bid_value=token;
					            if(token_count==1)
					            	isProcessed=token;
					            System.out.println("Token2 = " + token+"token_count:"+token_count);
					            token_count++;
					        }
						    System.out.println("isProcessed::"+isProcessed);
						    if(isProcessed !=null && !isProcessed.equals("") && isProcessed.endsWith("]"))
						    {
						    	isProcessed=isProcessed.substring(0,1);
						    	System.out.println("isProcessed::"+isProcessed);
						    }
					    }
					}catch(Exception e1)
					{
						System.out.println("Exception e1::Finding isProcessed is not found"+e1.getMessage());	
					}
				    
				    if(isProcessed !=null && isProcessed.equals("Y"))
				    {
				    	createMainPanel();
				    	enableOK();
				    	addButton.setEnabled(false);
				    	//sendButton.setEnabled(true);
				    	if(!productType.equals("MZ"))
				    	{
					    	sendButton.setEnabled(true);
				    	}
					    if(productType.equals("MZ"))
					    {
					    	POButton.setEnabled(true);
					    	sendButton.setEnabled(false);
					    }
				    }
				    else if(isProcessed !=null && isProcessed.equals("N"))
				    {
				    	
				    	
				    	addButton.setEnabled(true);
				    	dispose();
				    }
				    //createMainPanel();
				}
				else
				{
					dispose();
				}
			}
		}
		else if (source instanceof Button)
		{
			String btnName="";
			Button btn=(Button)source;
			btnName=btn.getName();
			
			//----------------priyanka------------------------//
			/***************send msg,Sep 7*******************/
			if(btnName !=null && btnName.equals("sendButton1"))
			{
				try 
				{
					boolean isAtLeastOneSelected=false;
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							isAtLeastOneSelected=true;
							Textbox t1 = (Textbox)m_order_id_List.get(i);
						}
					}
					//if no row selected		
					if(!isAtLeastOneSelected)
					{
						FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
						return;
					}

					
					
					try {
						FDialog.ask(m_WindowNo, form,"Do u want to send?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{	
										// 12 July 09
										if(isBeforeSave == true)
										{
											if(isSave == true)
											{
												try {
													cmd_save();
												} catch (Exception e) {
													// TODO Auto-generated catch block
													e.printStackTrace();
												}
												if(isSave == true)
												{
													try {
														send_message();
													} catch (Exception e) {
														// TODO Auto-generated catch block
														e.printStackTrace();
													}
												}
											}
										}
										else
										{
											if(!isSave)
											{	
												try {
													cmd_save();
												} catch (Exception e) {
													// TODO Auto-generated catch block
													e.printStackTrace();
												}
												if(isSave == true && isBeforeSave == true)
												{
													try {
														send_message();
													} catch (Exception e) {
														// TODO Auto-generated catch block
														e.printStackTrace();
													}
												}
											}
											
										}

									}
									else
									{
										return;
									}
									

									
									
									if(isSave)
									{	
									}
									
							}
						});
					} catch (Exception e2) {
						// TODO: handle exception
					}
					
					
				} catch (Exception e1) 
				{
					e1.printStackTrace();
				}
				if(info !=null && !info.equals(""))
				{
					//01 Sep 09
					if(info.contains("Error"))
					{
						
					}
					try
					{
						SessionManager.getAppDesktop().closeActiveWindow();
					}
					catch (Exception e3) 
					{
						System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
					}
					finally
					{
						if(trx !=null)
						trx.close();
					}
					FDialog.info(m_WindowNo, form, info);	
				}
				
				
			}
			
			if(btnName !=null && btnName.equals("createButton1"))
			{
				try
				{
					boolean isAtLeastOneSelected=false;
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							isAtLeastOneSelected=true;
							Textbox t1 = (Textbox)m_order_id_List.get(i);
						}
					}
					//if no row selected		
					if(!isAtLeastOneSelected)
					{
						FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
						return;
					}
					
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)) )
						{
							NumberBox n1 = (NumberBox)m_order_qty_List.get(i);
							//NumberBox PriceBox = (NumberBox)price_List.get(i);
							if(n1.getValue().compareTo(Env.ZERO) < 1)
							{
								FDialog.error(m_WindowNo, form, "Error", "Ordered Quantity Should Greater Than Zero.");
								return;
							}
						}
					}
					
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							//NumberBox n1 = (NumberBox)m_order_qty_List.get(i);
							NumberBox PriceBox = (NumberBox)price_List.get(i);
							System.out.println(PriceBox.getValue());
							if(PriceBox.getValue().compareTo(Env.ZERO) < 1)
							{
								FDialog.error(m_WindowNo, form, "Error", "Price Should Greater Than Zero.");
								return;
							}
						}
					}
					
				
					
					try {
						FDialog.ask(m_WindowNo, form,"Do u want to Create Purchase Order?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										//if(isSave == true)
										//{
											try {
												cmd_save();
											} catch (Exception e) {
												// TODO Auto-generated catch block
												e.printStackTrace();
											}
											if(isSave == true)
											{
												
												try {
													createPO();
												} catch (Exception e) {
													// TODO Auto-generated catch block
													e.printStackTrace();
												}
											}
										//}
										
									}
									else
									{
										return;
									}
							}
						});
					} catch (Exception e2) {
						// TODO: handle exception
					}
					
					
					
				} 
				catch (Exception e1) 
				{
					e1.printStackTrace();
				}
				if(info !=null && !info.equals(""))
				{
					//01 Sep 09
					if(info.contains("Error"))
					{
						
					}
					try
					{
						SessionManager.getAppDesktop().closeActiveWindow();
					}
					catch (Exception e3) 
					{
						System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
					}
					finally
					{
						if(trx !=null)
						trx.close();
					}
					FDialog.info(m_WindowNo, form, info);	
				}
			}
			
			/********end*************/
			
			if(btnName !=null && btnName.equals("addButton1"))
			{
				System.out.println("addButton1");
			
				
				try {
					FDialog.ask(m_WindowNo, form,"Are You sure you want to process sms?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									
									insert_data();
								
								}
								
								if(info !=null && !info.equals(""))
								{
									//01 Sep 09
									if(info.contains("Error"))
									{
										
									}
									try
									{
										SessionManager.getAppDesktop().closeActiveWindow();
									}
									catch (Exception e3) 
									{
										System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
									}
									finally
									{
										if(trx !=null)
										trx.close();
									}
									FDialog.info(m_WindowNo, form, info);	
								}
						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}
				
			}
			
			
			if(btnName !=null && btnName.equals("btnOk"))
			{
				//29 July 09
				if(isEntered)
				{
				  return;	
				}
				else
				{
					isEntered=true;	
				}
				try 
				{
					boolean isAtLeastOneSelected=false;
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							isAtLeastOneSelected=true;
							Textbox t1 = (Textbox)m_order_id_List.get(i);
							

						}
					}
					//if no row selected		
					if(!isAtLeastOneSelected)
					{
						FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
						isEntered=false;// 29 July 09
						return;
					}

				
					
					try {
						FDialog.ask(m_WindowNo, form,"Do u want to save?", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										
										// 12 July 09
										isSave = false;
										if(!isSave)
										{	
											try {
												cmd_save();
											} catch (Exception e) {
												// TODO Auto-generated catch block
												e.printStackTrace();
											}
										}
										else
										{
											info="Record Already Saved.";
											FDialog.info(m_WindowNo, form, info);
											isEntered=false;
											return;
											
										}
										isEntered=false;// 29 July 09
									
									}
									else
									{
										isEntered=false;// 29 July 09
										return;
									}
									
									if(isSave)
									{	
									}
							}
						});
					} catch (Exception e2) {
						// TODO: handle exception
					}
					
					
					
				} catch (Exception e1) 
				{
					e1.printStackTrace();
				}
				if(info !=null && !info.equals(""))
				{
					//01 Sep 09
					if(info.contains("Error"))
					{
						
					}
					try
					{
						//SessionManager.getAppDesktop().closeActiveWindow();
					}
					catch (Exception e3) 
					{
						System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
					}
					finally
					{
						if(trx !=null)
						trx.close();
					}
					FDialog.info(m_WindowNo, form, info);	
				}
			}
			
			else if(btnName !=null && btnName.equals("btnCancel"))
			{
				SessionManager.getAppDesktop().closeActiveWindow();
			}
		}
		else if (source == bidInfoField)
		{
			ListItem listitemLocator = bidInfoField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Bid_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
				createMainPanel();
				enableOK();
			}
		}

		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
			//29 July 09
			if(isEntered)
			{
			  return;	
			}
			else
			{
				isEntered=true;	
			}
			try 
			{
				
				try {
					FDialog.ask(m_WindowNo, form,"", "Do You Want To Save ?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										// 7 sep 2016
										isSave = false;
										if(!isSave)
										{	
											cmd_save();
										}
										else
										{
											info="Record Already Saved.";
											FDialog.info(m_WindowNo, form, info);
											isEntered=false;
											return;
										}
										isEntered=false;// 29 July 09
									} 
									catch (Exception e) {
									// TODO: handle exception
									}
								}
								else{
									isEntered=false;// 29 July 09
									return;
								}
						}
					});
				} 
				catch (Exception e1) {
					
				}

				
				/*
				boolean ask=FDialog.ask(m_WindowNo, form, "Do u want to save?");
				if(ask)
				{	
					// 7 sep 2016
					isSave = false;
					if(!isSave)
					{	
						cmd_save();
					}
					else
					{
						info="Record Already Saved.";
						FDialog.info(m_WindowNo, form, info);
						isEntered=false;
						return;
					}
					isEntered=false;// 29 July 09
				}
				else
				{
					isEntered=false;// 29 July 09
					return;
				}*/
				
				if(isSave)
				{	
				}
			} catch (Exception e1) 
			{
				e1.printStackTrace();
			}
			if(info !=null && !info.equals(""))
			{
				//01 Sep 09
				if(info.contains("Error"))
				{
					
				}
				try
				{
					SessionManager.getAppDesktop().closeActiveWindow();
				}
				catch (Exception e3) 
				{
					System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
				}
				finally
				{
					if(trx !=null)
					trx.close();
				}
				FDialog.info(m_WindowNo, form, info);	
			}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
				createMainPanel();
				enableOK();
		}
	}	//	actionPerformed
	
	//----------------priyanka-----------------//
	
	private Integer getC_BPartner_Location_ID(int C_BPartner_ID) throws SQLException
	{
		Integer C_BPartner_Location_ID = 0;
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT C_BPartner_Location_ID From C_BPartner_Location "
				    +" Where C_BPartner_ID = "+C_BPartner_ID+"");
		
		PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName1()); //====Added by shusmita on 23-05-2019  get_TrxName1() instead of null
		ResultSet rset = pstmt.executeQuery();
		if(rset.next())
		{
			C_BPartner_Location_ID = rset.getInt(1);
		}
		rset.close();
		pstmt.close();
		
		
		return  C_BPartner_Location_ID;
		
	}
	
	
	private Integer getWarehouseID(int AD_Org_ID) throws SQLException
	{
		int M_Warehouse_ID = 0;
		StringBuffer sql = new StringBuffer("");
		
		sql.append( "SELECT M_Warehouse_ID From  M_Warehouse WHERE AD_Org_ID = "+AD_Org_ID+""
					//+ " where name like '%WH%' "
					+ "");
				
		PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
		ResultSet rset = pstmt.executeQuery();
		if(rset.next())
		{
			M_Warehouse_ID = rset.getInt(1);
		}
		rset.close();
		pstmt.close();
		
		return M_Warehouse_ID;
		
	}
	
	private void createPO() throws Exception
	{

		try
		{
			int M_Warehouse_ID = getWarehouseID(AD_Org_ID);
			Boolean isOrder = false;
			Boolean isOrdrLine = false;
			Boolean isOrderCommit = true;
			int poCount = 0;
			String desc_text="";
			desc_text=new String(desc_textBox.getValue());
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			String reqNo = "";
			reqNo=new String(reqNO.getValue());
			Timestamp daterequired = get_reqdaterequired(reqNo);
			java.util.Date date = new java.util.Date();
			
			System.out.println(new Timestamp(date.getTime()));
			
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			if(trx.isActive())
			{
				set_TrxName1(trx.getTrxName());//==========Added by shusmita on 23-05-2019
				for (int i = 0; i < m_selectionList.size() && isOrderCommit == true; i++  )
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						String bidline_id_str = (String)m_BidlineIdList.get(i);
						Integer C_Order_ID = 0;
						System.out.println(AD_Org_ID);
						Integer C_BPartner_ID = (Integer)bp_List.get(i);
						//X_C_BPartner BPartner=new X_C_BPartner(Env.getCtx(), C_BPartner_ID, get_TrxName1());
						Integer C_BPartner_Location_ID = getC_BPartner_Location_ID(C_BPartner_ID);
						
						
						/*Make Order*/
						MOrderExt Order=new MOrderExt(Env.getCtx(), 0, get_TrxName1());
						Order.setAD_Org_ID(AD_Org_ID);
						Order.setM_Warehouse_ID(M_Warehouse_ID);
						Order.setC_BPartner_ID(C_BPartner_ID);
						Order.setC_DocType_ID(1000016);
						Order.setC_DocTypeTarget_ID(1000016);
						Order.setC_PaymentTerm_ID(1000000);
						Order.setC_BPartner_Location_ID(C_BPartner_Location_ID);
						Order.setIsSOTrx(false);
						Order.setDocAction("CO");
						Order.setDocStatus("DR");
						Order.setDateOrdered(new Timestamp(date.getTime()));
						Order.setDateAcct(new Timestamp(date.getTime()));
						Order.setDatePromised(DateTrx);
						Order.setC_Currency_ID(322);
						Order.setDescription("BID: " +m_bid_value.substring(4,7));
						Order.setPaymentRule("P");
						Order.setInvoiceRule("D");
						Order.setDeliveryRule("A");
						Order.setFreightCostRule("I");
						Order.setDeliveryViaRule("P");
						Order.setPriorityRule("5");
						Order.setM_PriceList_ID(1000002);
						if(reqNo != null)
						{
							Order.setPOReference(reqNo);
							Order.setreqRecvDate(daterequired);
							
						}
						
						isOrder = Order.save();
						
						if(isOrder == true)
						{
							C_Order_ID = Order.getC_Order_ID();
						}
						else
						{
							//isSave = false;
							isOrderCommit = false;
						}
						
						if(C_Order_ID > 0 && isOrder==true && isOrderCommit == true )
						{
							X_M_Product MProduct=new X_M_Product(Env.getCtx(), 1003006, get_TrxName1());
							MOrderLineExt OrderLine=new MOrderLineExt(Env.getCtx(), 0, get_TrxName1());
							NumberBox n1 = (NumberBox)m_order_qty_List.get(i);
							NumberBox PriceBox = (NumberBox)price_List.get(i);
							BigDecimal LineNetAmt = (n1.getValue()).multiply(PriceBox.getValue());
							
							OrderLine.setM_Product_ID(1003006); //corn,102
							OrderLine.setLine(10);
							OrderLine.setAD_Org_ID(AD_Org_ID);
							OrderLine.setC_UOM_ID(MProduct.getC_UOM_ID());
							OrderLine.setQtyOrdered(n1.getValue());
							OrderLine.setQtyDelivered(Env.ZERO); //=====  n1.getValue() changed by shusmita
							OrderLine.setQtyInvoiced(Env.ZERO);  //=====  n1.getValue() changed by shusmita
							OrderLine.setPriceActual(PriceBox.getValue());
							OrderLine.setPriceList(PriceBox.getValue());
							OrderLine.setPriceCost(PriceBox.getValue());
							OrderLine.setLineNetAmt(LineNetAmt);
							OrderLine.setC_Order_ID(C_Order_ID);
							OrderLine.setDateOrdered(new Timestamp(date.getTime()));
							OrderLine.setM_Warehouse_ID(M_Warehouse_ID);
							OrderLine.setC_BPartner_ID(C_BPartner_ID);
							OrderLine.setC_BPartner_Location_ID(C_BPartner_Location_ID);
							OrderLine.setC_Currency_ID(322);
							
							OrderLine.setDatePromised(DateTrx);
							OrderLine.setDateInvoiced(new Timestamp(date.getTime()));
							OrderLine.setQtyEntered(n1.getValue());
							OrderLine.setPriceEntered(PriceBox.getValue());
							if(desc_text != null)
								OrderLine.setDescription(desc_text);
							//OrderLine.setC_Tax_ID(1000005);
							OrderLine.setC_Tax_ID(1000001);	//Updated by Shohorab on 21-Mar-2018 to "Non ait"
							//OrderLine.setC_Tax_ID(1000005);	//Updated by Shohorab on 18-Sep-2019 to "VAT & AIT Excluded"
							OrderLine.setIsNoOtherCost(true);
							isOrdrLine = OrderLine.save();
							
							if(isOrdrLine == true)
							{
								Order.setTotalLines(LineNetAmt);
								Order.setGrandTotal(LineNetAmt);
								isOrdrLine = Order.save();
								
								if(isOrdrLine == true)
								{
									int bidline_id=Integer.parseInt(bidline_id_str);
									X_M_BIDLine bidLine=new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());
									bidLine.setC_Order_ID(C_Order_ID);
									isOrdrLine = bidLine.save();
								}
							}
							
							if(isOrdrLine == false)
							{
								isOrderCommit = false;
								//isSave = false;
							}
							else
							{
								poCount++;
							}
							
							
						}
						
						
					}
				}
				if(isOrderCommit == true )
				{
					
					trx.commit(true);
					info = info + poCount + " Purchase Order Created.";
				}
				else
				{
					trx.rollback();
					info = info + " No Purchase Order Created.";
				}
				
			}
		}
		catch(Exception e1)
		{
			System.out.println("exp"+e1.getMessage()+""+e1.getStackTrace());
			isSave=false;
			trx.rollback();
			info = info + " No Purchase Order Created.";
		}
		finally
		{
	        if(trx != null)
	        	trx.close();
	        trx = null;
	        set_TrxName1(null);
		}
		
		
	}
	
	
	
	private void send_message() throws Exception
	{
		
		try
		{
			trx = Trx.get(Trx.createTrxName(trxName), true); 
			trx.start();
			boolean newmsg = false;
			boolean isCommit=true;
	      	if(trx.isActive())
		    {  
			    set_TrxName1(trx.getTrxName());
				//start saving
				//	for all product lines
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						String bidline_id_str = (String)m_BidlineIdList.get(i);
						int bidline_id=Integer.parseInt(bidline_id_str);
						X_M_BIDLine bidLine=new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());
						
						if(bidLine.getsent_outbox_id() <= 0)
						{
							int C_BPartner_ID = bidLine.getC_BPartner_ID();
							String Ph_NO = getBP_Mobile(productType,C_BPartner_ID);
							//===Ayesha for rate in message
						    X_M_BID mbid=new X_M_BID(Env.getCtx(),bidLine.getM_BID_ID(),get_TrxName1());
							BigDecimal approved_rate=Env.ZERO;
							String sms_text="";
							if(approvedRate.getValue() != null){
						    	approved_rate=(BigDecimal)approvedRate.getValue();
						    }
							
							if(approved_rate.compareTo(Env.ZERO)==1) {
								 sms_text="Confirmed " +bidLine.getQtyToOrder() +"@"+approved_rate+
									//	" against " +bidLine.getM_BID_ID();
								 		" against " +mbid.getValue();
							}else {															
							 sms_text="Confirmed " +bidLine.getQtyToOrder() +
							//end		 
							//String sms_text="Confirmed " +bidLine.getQtyToOrder() +
							//" against " +bidLine.getM_BID_ID();
							 " against " +mbid.getValue();
							}
							
							String type="BID";
							
							DateFormat df = new SimpleDateFormat("dd/MM/yy HH:mm:ss");
							Date dNow = new Date( );
							
	            			java.sql.Connection conn = null;
	            			java.sql.Statement st = null;
	            			int ID=-1;
	        				
	        				java.sql.Connection myRemote = null;
	        				//myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere"); //=======blocked by shusmita on 23-05-2019
	        				try
	            			{
		        				myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere"); //=======added by shusmita on 23-05-2019
		        				
		        				if(myRemote != null) {  //=======added by shusmita on 23-05-2019
		            				String sql = "SELECT nextval('outbox_id_seq')";
		            				
		            				//String sql = "select nextval('public.outbox_id_seq'::regclass)";
			
		            				java.sql.Statement stmt = myRemote.createStatement();
		            				java.sql.ResultSet rset = stmt.executeQuery(sql);
		            				while(rset.next())
		            				{
		            				  ID = rset.getInt(1);	
		            				}
		            				stmt=null;
		            				rset=null;
	
		            				int no=-1;
		            				if(myRemote != null) 
		            					st = myRemote.createStatement();
		            				
		            				sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\") " +
		            						"VALUES ("+ID+",'"+Ph_NO+"','"+sms_text+"',TO_DATE('"+df.format(dNow)+"','YYYY-MM-DD'),'"+type+"')";
		            				if(st != null)
		            					no = st.executeUpdate(sql); 
		            				
		            				
		            				if(no < 1)
		            				{
		            					isCommit=false;            					
		            				}
		            				else{
		            					bidLine.setsent_outbox_id(ID);
		            					if(!bidLine.save())
		        						{
		            						isCommit=false; 
		        						}
		            					//customerMobNO= customerMobNO+" , "+mobile_number;
		            				} // end SL1001
		            				newmsg = true; 
			        			}  //=======added by shusmita on 23-05-2019
	            			}//try
	            			catch (Exception ex) 
	            			{
	            				log.warning(ex.getMessage());
	            				System.out.println("insert outbox exception :"+ex.getMessage());
	            			}
	        				
	        				//=======added by shusmita on 23-05-2019
	        				finally{
	        					if(st != null){
	        						st.close();
	        						st=null;
	        					}
	        					if(myRemote != null){
	        						myRemote.close();
	        						myRemote=null;
	        					}
	        				}
	        				//=======End by Shusmita on 23-05-2019
							
						}


					}
				}
		    }
			if(newmsg == true)
			{
				info="Message Sent.";
			}
			else
			{
				info="No New Message to Send.";
			}
			if(isCommit==true)
				isSave=true;
			if(isCommit==true & isSave==true)
			{
				trx.commit(true);
				
			}
		}
		catch(Exception e)
		{
			System.out.println("exp"+e.getMessage()+""+e.getStackTrace());
			isSave=false;
			trx.rollback();
			info=" No Message Sent.";
		}
		finally
		{
	        if(trx != null)
	        	trx.close();
	        trx = null;
	        set_TrxName1(null);
		}
		
		
	}
	
	
	public String getBP_Mobile(String product_type,int C_BPartner_ID)
	{
		HashMap data=new HashMap();
		StringBuffer sql = new StringBuffer("");
		
		String ph_no = "";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" bp.c_bpartner_id,phone"+  //1,2,3
				" FROM " +
				" M_BP_BID_Product pro" +
				" JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)" +
				" JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id) "+
				" WHERE " +
				" m_producttype='"+product_type+"' " +
				" AND bp.c_bpartner_id = "+C_BPartner_ID+" " +
				" AND pro.isActive='Y'" + //06 Oct 11
				"");
				
		//System.out.println("sales to agent getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					String c_bpartner_id=rs.getString(1);
					ph_no=rs.getString(2);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("data::"+data);
		return ph_no;
	}

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		
		
		Object locatorFieldvalue =null;
		ListItem listitem = bidInfoField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
		}

		   if (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0)
		   {
			   OK=true;
		   }
		   else
		   {
			   OK=false;
		   }
		confirmPanel.setEnabled("Ok", OK);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
//		for (int i = 0; i < m_selectionList.size(); i++)
//		{
//			if (source == m_selectionList.get(i))
//			{
//				boolean selected = isSelectionSelected(source);
//
//				//Textbox movQty = (Textbox)m_MovQtyList.get(i);
//				///movQty.setEnabled(selected);
//				return;
//			}
//		}
//		log.log(Level.SEVERE, "not found - " + source);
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
	
	//private boolean isSave=false;
	private void cmd_save() throws Exception
	{
		save_message();
	}	//	cmd_save
	
	private void save_message() throws Exception
	{
		//  
		int mobile_count=0;
		Object product_typeName =null;
		ListItem listitem = productCategoryField.getSelectedItem();
		KeyNamePair product_typeKeyNamePair = null;
		String product_type="";
		int M_Locator_ID=0;
		boolean isCommit=true;
		
		if (listitem != null)
		{
			product_typeKeyNamePair = (KeyNamePair)listitem.getValue();
			product_typeName= product_typeKeyNamePair.getName();
		}
		if(product_typeName!=null)
		{
			product_type = product_typeName+"";
		}
		try
		{
			trx = Trx.get(Trx.createTrxName(trxName), true); //30 Dec 10 Masud@Sysnova
			trx.start();
	      	if(trx.isActive())
		    {  
			    set_TrxName1(trx.getTrxName());
				//start saving
				//	for all product lines
			    
				//=========Added by shusmita on 05-11-2017

				BigDecimal approved_rate=Env.ZERO;
				BigDecimal salable_Qty=Env.ZERO;
				
			    if(approvedRate.getValue() != null){
			    	approved_rate=(BigDecimal)approvedRate.getValue();
			    }
			    if(salableQty.getValue() != null){
			    	salable_Qty=(BigDecimal)salableQty.getValue();
			    }
			    
			    X_M_BID mbid=new X_M_BID(Env.getCtx(),M_Bid_ID,get_TrxName1());
			    mbid.setsalableQty(salable_Qty);
			    mbid.setapprovedRate(approved_rate);
			    if(!mbid.save()){
					System.out.println("bid Not Saved.");
					isCommit=false;
			    }
				//=========Added by shusmita on 05-11-2017

			    
				for (int i = 0; i < m_selectionList.size() && (isCommit!=false); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						String bidline_id_str = (String)m_BidlineIdList.get(i);
						int bidline_id=Integer.parseInt(bidline_id_str);
						X_M_BIDLine bidLine=new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());
						
						Textbox t1 = (Textbox)m_order_id_List.get(i);
						NumberBox n1 = (NumberBox)m_order_qty_List.get(i);
						String order_str="";
						order_str = t1.getValue();
						NumberBox n2 = (NumberBox)additional_List.get(i);
						
						NumberBox price =  (NumberBox)price_List.get(i);
						
						
						//-----------remarks save-------------//
						Textbox r1 = (Textbox)remarks_List.get(i);
						String remarks = r1.getValue();
						//------------------------------------//
						System.out.println(order_str);
						if(order_str != "")
						{
							int orderId=Integer.parseInt(order_str);
							bidLine.setC_Order_ID(orderId);
						}
			            
			            bidLine.setHelp(remarks);
			            //bidLine.setQty(n1.getValue());
			            bidLine.setQtyToOrder(n1.getValue());// 06 Oct 11
			            bidLine.setAdditionalQty(n2.getValue());
			            //bidLine.setRate(price.getValue());
			            bidLine.setNegotiatePrice(price.getValue());
						if(!bidLine.save())
						{
							System.out.println("bidline Not Saved.");
							isCommit=false;
						}
					}
				}
		    }
	      	
	      	if(isCommit!=false){
	      		isSave=true;
				info="data updated.";
				trx.commit(true);
				if(isSave == true)
					isBeforeSave = true;
	      	}
	      	else{
				isSave=false;
				trx.rollback();
				info=" Rolled Back. No data inserted.";
	      	}
			
		}
		catch(Exception e)
		{
			System.out.println("exp"+e.getMessage()+""+e.getStackTrace());
			isSave=false;
			trx.rollback();
			info=" No data inserted.";
		}
		finally
		{
	        if(trx != null)
	        	trx.close();
	        trx = null;
	        set_TrxName1(null);
		}	
	}
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		System.out.println("name::"+name);
		if (value == null)
		{
			AD_Org_ID=0;
		}
		else
		{	
			if(((String)name).equals("AD_Org_ID"))
			{
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
				}
				else
				{
					AD_Org_ID=0;
				}
				dispose();
				bidInfoField.removeAllItems();
				
				if(AD_Org_ID > 0&& productCategory_ID >0)
				{
					//Muntasim 23 May 09
					bidKeyNamePair = getBidInfo(""+AD_Org_ID,productType);
					KeyNamePair[] keyNamePair = bidKeyNamePair;
					bidInfoField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						bidInfoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					bidInfoField.renderAll();
				}
			}
	
			if((""+name).equals("M_Locator_ID"))
			{
				M_Bid_ID=Integer.parseInt((""+value));
			}
			
			if((""+name).equals("Number"))
			{
				BigDecimal price = (BigDecimal)value ;
				//negotiateprice_box.setValue(price);
				for(int i = 0;i< price_List.size();i++)
				{
					NumberBox nm=(NumberBox)price_List.get(i);
					Textbox Order = (Textbox)m_order_id_List.get(i);
					System.out.println(Order.getValue());
					if(Order.getValue() == "")
						nm.setValue(price);
					//price_List.set(i, price);
					
				}
				//addProductLines(m_product, m_qty);
			}
				
				
//			KeyNamePair[] keyNamePair = getBidInfo(""+AD_Org_ID);
//			locatorField.removeAllItems();
//			dispose();
//			for (int i = 0; i < keyNamePair.length; i++)
//			{
//				locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
//			}
//			productLayout.renderAll();
		}
	}   //  vetoableChange
	
	
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI
	
	
	public Connection getConnection(boolean isAutoCommit)
	{
		
		dbserver_ip="192.168.152.181";
            System.out.println("-------- PostgreSQL " +
				"JDBC Connection Testing ------------");
 		try 
 		{
 			Class.forName("org.postgresql.Driver");
                    
 		} 
 		catch (ClassNotFoundException e) 
 		{

			System.out.println("Where is your PostgreSQL JDBC Driver? " +
					"Include in your library path!");
                        log.info("Where is your PostgreSQL JDBC Driver? " +
					"Include in your library path!");
			e.printStackTrace();
			return con;
		}
            System.out.println("PostgreSQL JDBC Driver Registered!");
 	  try
           {
             //String database_name = "smsd";
             //String database_user = "smsd";
             //String database_password = "smsd";

             String database_name = "adempiere";
             String database_user = "adempiere";
             String database_password = "adempiere";

             
             String url="jdbc:postgresql://"+dbserver_ip+":5432/"+database_name;
             con = DriverManager.getConnection(url,database_user, database_password);

//            con = DriverManager.getConnection(
//                    "jdbc:postgresql://192.168.152.181:5432/adempiere","adempiere", "adempiere");
             con.setAutoCommit(isAutoCommit);
		} catch (Exception e) {

			System.out.println("Connection Failed! Check output console");
			  log.info("Connection Failed! Check output console");
                        //logger.info("Connection Failed! Check output console");
			e.printStackTrace();
			return con;
		}
 		if (con != null){
			System.out.println("You made it, take control your database now!");
		}else{
			System.out.println("Failed to make connection!");
			log.info("Failed to make connection!");
			//logger.info("Failed to make connection!");
		}
		return con;
	}

	
	/*
	 * 19 Aug 09
	 * get all products with attribute set instance id and qty with zeros
	 */

	public HashMap getBP_Mobile_List(String product_type)
	{
		HashMap data=new HashMap();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
//				"SELECT"+ 
//				" mobilenumber,pro.c_bpartner_id"+  //1,2,3
//				" FROM " +
//				" M_BP_BID_Product pro" +
//				" JOIN M_BID_BP bp on (bp.c_bpartner_id=pro.c_bpartner_id)"+
//				" WHERE " +
//				" m_producttype='"+product_type+"'" +
//				"");
				"SELECT"+ 
				" phone,bp.c_bpartner_id"+  //1,2,3
				" FROM " +
				" M_BP_BID_Product pro" +
				" JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)" +
				" JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id) "+
				" WHERE " +
				" pro.isactive='Y' "+ 
				" AND m_producttype='"+product_type+"'" +
				"");
		//System.out.println("sales to agent getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					String ph_no=rs.getString(1);
					String c_bpartner_id=rs.getString(2);
					data.put(ph_no, c_bpartner_id);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("data::"+data);
		return data;
	}
	
	public void insert_data()
	{
		HashMap bidLine_List=getBidLine_List(M_Bid_ID);
		Timestamp closing_date =get_ClosingDate(M_Bid_ID); // 06 Oct 11
		ArrayList data=new ArrayList();
		ResultSet rs=null;
		PreparedStatement pstmt=null;
		java.sql.Connection conn = null;
		java.sql.Statement statement = null;
		java.sql.Connection myRemote = null;
		try
		{
			
			myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere"); 
			
			//conn = DB.getConnectionRW(true);
			String query="";
	        //query = "SELECT ID, number,text,smsdate FROM INBOX where text like '%"+M_Bid_ID+"%' ";
			if(!productType.equals("MZ"))
			{
				query = " SELECT " +
						" ID, number,text,smsdate " +
						" FROM INBOX " +
						" where " +
						" text like '%"+m_bid_value+"%' " +
						" AND smsdate <= '" +closing_date+ "'"+ // 06 Oct 11
						" order by number,smsdate"; //06 Oct 11
				
			}
			else
			{
				//String mzproductType = m_bid_value.substring(4,7) + "MZ";
				query = " SELECT " +
						" ID, number,text,smsdate " +
						" FROM INBOX " +
						" where " +
						" text like '"+m_bid_value.substring(4,7)+"%' and UPPER(text) like '%MZ%' " +
						" AND smsdate >= '" +closing_date+ "'::date-90"+ // 11Apr2018 added by Shohorab, Reply is limited to 90 days back to closing_date.
						" AND smsdate <= '" +closing_date+ "'"+ // 06 Oct 11
						" order by number,smsdate"; //06 Oct 11
				
			}
			
	        System.out.println("query::"+query);
	        //pstmt = DB.prepareStatement(query.toString(), null);
			//rs = pstmt.executeQuery();
	        /*
	         * Masud @ Sysnova
	         * Dated: 24-Oct-2011
	         *  
	         */
//			if(conn != null)
//				statement = conn.createStatement(); // Disabled
	        
	        if(myRemote != null)
				statement = myRemote.createStatement(); 
	        
	        rs=statement.executeQuery(query);
	        while (rs.next())
	        {
	        	Vector<Object> line = new Vector<Object>();
	        	line.add(rs.getString(1));
	        	line.add(rs.getString(2));
	        	line.add(rs.getString(3));
	        	line.add(rs.getTimestamp(4));
	        	data.add(line);
	        }		
        }
		catch (Exception e)
		{
			 System.out.println("Exception::"+e.getMessage());
		}
		finally
		{
			try 
			{
				if(rs !=null)
					rs.close();
				if(pstmt !=null)
					pstmt.close();
				if(conn !=null)
					conn=null;
				if(myRemote!=null)
					myRemote.close();
				myRemote = null;
				
			} 		
			catch (Exception e) 
			{
				 System.out.println("SQL Exception::"+e.getMessage());
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		
			
		try
		{
			trxName="KFGPrcessSMS";
			trx = Trx.get(Trx.createTrxName(trxName), true); 
			trx.start();
	      	if(trx.isActive())
		    {  
			    set_TrxName1(trx.getTrxName());
				//String product_type="C";
				HashMap hm=getBP_Mobile_List(productType);
				int  count_insert=0;
				int count_insert1=0;
				String inbox_id_str="",ph_no="",sms_text="";
				Timestamp receive_date=null;
				int m_bid_id=0;
				for (int i = 0; i < data.size(); i++)
				{
 					Vector v=(Vector)data.get(i);
					inbox_id_str=(String)v.get(0);
					ph_no=(String)v.get(1);
					//sms_text=(String)v.get(2);
					String sms_text1=(String)v.get(2);
					sms_text = sms_text1.replaceAll("[\\-\\+\\^:/]"," ") ;
					smsTextForDesc="";
					smsTextForDesc=sms_text;
					receive_date=(Timestamp)v.get(3);
					if(hm.containsKey(ph_no))
					{
						String token="";
						String bid_id_str="",bid_type="",bid_qty_str="",rate_str="";
						int tokenCount=0;
						try
						{
							StringTokenizer st = new StringTokenizer(sms_text, " ");
					      	while(st.hasMoreTokens()) 
					      	{
					      		token= st.nextToken();
					      		if(tokenCount==0)
					      		{	
					      			bid_id_str=token;
					      		}
					      		if(tokenCount==1)
					      		{	
					      			bid_type=token;
					      			try{
					      			if(bid_type !=null && !bid_type.equals(""))
					      			{
					      				bid_type=bid_type.toUpperCase();
					      			}
					      			}catch(Exception exp)
					      			{
					      				System.out.println("bid_type toUpperCase exception");
					      			}
					      		}
					      		if(tokenCount==2 && !productType.equals("MZ"))
					      		{	
					      		String	bid_qty_str1=token;
					      		bid_qty_str=bid_qty_str1.replaceAll(",","");
					      		}
					      		else
					      		{
					      			if(tokenCount==2 && productType.equals("MZ"))
					      				rate_str=token;
					      		}
					      		if(tokenCount==3)
					      		{	
					      			rate_str=token;
					      		}
					      		tokenCount++;
					      	}
						}
						catch (Exception tokenExp)
						{
							 System.out.println("Exception Tokenizing::"+tokenExp.getMessage());
						}
		
						String bp_id_str=(String)hm.get(ph_no);
						String bidline_id_str=(String)bidLine_List.get(bp_id_str);
						if(bidline_id_str==null) continue;  ///added by shyamal on 04-05-2017
						int bidline_id=Integer.parseInt(bidline_id_str);
						int inbox_id=Integer.parseInt(inbox_id_str);
						int bp_id=Integer.parseInt(bp_id_str);
						X_M_BIDLine bidLine=new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());
						//if(bidLine_List.containsKey(bp_id_str) && bid_id_str.equals(""+M_Bid_ID))
						//if(bidLine_List.containsKey(bp_id_str) && bid_id_str.equals(""+m_bid_value) && tokenCount>2 && !rate_str.equals("")) 
						if(bidLine_List.containsKey(bp_id_str) && bid_id_str.equals(""+m_bid_value) && tokenCount>3 && !rate_str.equals("") && bid_type.equals(productType) && !productType.equals("MZ")) //06 Oct 11
						{	
							BigDecimal rate=Env.ZERO;
							Exception e=null;
							//String bidline_id_str=(String)bidLine_List.get(bp_id_str);
							//int bidline_id=Integer.parseInt(bidline_id_str);
							//int bp_id=Integer.parseInt(bp_id_str);
							//int bid_id=Integer.parseInt(bid_id_str);
							//int inbox_id=Integer.parseInt(inbox_id_str);
							// rate=new BigDecimal(rate_str);
							 try{
								rate=new BigDecimal(rate_str);
								}
								catch (Exception e1) {
									// TODO: handle exception
									e=e1;
								}
								finally{
								if(e!=null)
								{
									//continue;
									rate=Env.ZERO;
								}
								}
							//X_M_BIDLine bidLine=new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());
							BigDecimal bid_qty=Env.ZERO;
							m_bid_id=bidLine.getM_BID_ID();
							
							 try{
								 bid_qty=new BigDecimal(bid_qty_str);
									}
									catch (Exception e1) {
										// TODO: handle exception
										e=e1;
									}
									finally{
									if(e!=null)
									{
										//continue;
										bid_qty=Env.ZERO;
										
									}
									}
							
							bidLine.setQty(bid_qty);
							bidLine.setRate(rate);
							bidLine.setReceiveDate(receive_date);
							bidLine.setinbox_id(inbox_id);
							bidLine.setDescription(smsTextForDesc);
							if(!bidLine.save())
							{
								System.out.println("Not Saved.");
							}
							else
							{
								count_insert++;
							}
						}//bidLine_List end
						else if(bidLine_List.containsKey(bp_id_str) && bid_id_str.equals(""+m_bid_value.substring(4,7)) && tokenCount>2 && !rate_str.equals("") && bid_type.equals(productType) && productType.equals("MZ"))
						{
							
							BigDecimal rate=Env.ZERO;
							Exception e=null;
							
							 try{
								rate=new BigDecimal(rate_str);
								}
								catch (Exception e1) {
									// TODO: handle exception
									e=e1;
								}
								finally{
								if(e!=null)
								{
									//continue;
									rate=Env.ZERO;
								}
								}
							//X_M_BIDLine bidLine=new X_M_BIDLine(Env.getCtx(), bidline_id, get_TrxName1());
							BigDecimal bid_qty=Env.ZERO;
							m_bid_id=bidLine.getM_BID_ID();
							
							/*
							 try{
								 bid_qty=new BigDecimal(bid_qty_str);
									}
									catch (Exception e1) {
										// TODO: handle exception
										e=e1;
									}
									finally{
									if(e!=null)
									{
										//continue;
										bid_qty=Env.ZERO;
										
									}
									}
							 */
							
							bidLine.setQty(bid_qty);
							bidLine.setRate(rate);
							bidLine.setReceiveDate(receive_date);
							bidLine.setinbox_id(inbox_id);
							bidLine.setDescription(smsTextForDesc);
							if(!bidLine.save())
							{
								System.out.println("Not Saved.");
							}
							else
							{
								count_insert++;
							}
						
							
						}
						else
						{
							System.out.println("Invalid Data");
							bidLine.setinbox_id(inbox_id);
							bidLine.setDescription(smsTextForDesc);
							if(!bidLine.save())
							{
								System.out.println("Not Saved.");
							}
							else
							{
								count_insert1++;
							}
							
							
						}
					}//hm.containsKey(ph_no)
				}// for data.size()
				if(m_bid_id >0 && count_insert >0)
				{	
					X_M_BID bid=new X_M_BID(Env.getCtx(), m_bid_id, get_TrxName1());
					bid.setProcessed(true);
					if(!bid.save())
					{
						System.out.println("bid Not Saved.");
					}
				}
				info="Total bid rate inserted: " +count_insert ;
				System.out.println("Total invalid bid rate inserted: "+count_insert1 );
				
				isSave=true;
				trx.commit(true);
		    }//if(trx.isActive())
		}
		catch(Exception e)
		{
			System.out.println("exp"+e.getMessage()+""+e.getStackTrace());
			isSave=false;
			trx.rollback();
			info=" No data inserted.";
		}
		finally
		{
	        if(trx != null)
	        	trx.close();
	        trx = null;
	        set_TrxName1(null);
		}	
	}

	public ArrayList getBidList(int M_Bid_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		"SELECT"+ 
		//-- Product
		" a.c_bpartner_id,bp.name,m_bidline_id,receivedate," +
		" COALESCE(qtytoorder,0) as qtytoorder,rate" +
		" ,help,sent_outbox_id,COALESCE(additionalqty,0) as additionalqty,a.c_order_id"
		+ " ,COALESCE(negotiateprice,0) as negotiateprice "  //1,2,3
		+ " ,ROW_NUMBER() over(order by rate) " +
		" FROM m_bidline a"+
		" join c_bpartner bp on(a.c_bpartner_id=bp.c_bpartner_id)"+
		" WHERE " +
		" m_bid_id="+M_Bid_ID+" AND a.AD_Client_ID="+AD_Client_ID+"" +
		" Order by rate "+
		"");
		System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int count=0; // 23 Feb 10
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(3));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(4));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(5));      //=================line4[attrib set from id]
					line.add(rs.getString(6));		//===rate
					line.add(rs.getString(7));		//---remarks----//
					line.add(rs.getInt(8));			//sent_outbox_id
					line.add(rs.getString(9));		//additional qty
					line.add(rs.getInt(10));
					line.add(rs.getString(11));
					line.add(rs.getString(12));
					data.add(line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		System.out.println("data::"+data);
		return data;
	}

	public String getBidListBP_type(int M_Bid_ID,int M_BidLine_ID)
	{
		StringBuffer sql = new StringBuffer("");
		String bp_type="1";
		
		sql = new StringBuffer("");
		sql.append(
		" Select bidBp.partner_type from m_bid bid" +
		" join m_bidline bidl on (bid.m_bid_id=bidl.m_bid_id) " +
		" join c_bpartner bp on (bp.c_bpartner_id=bidl.c_bpartner_id)" +
		" join M_BP_BID_Product bidBp on (bidBp.c_bpartner_id=bidl.c_bpartner_id and bidBp.m_producttype=bid.m_product_type)" +
		" where	bid.m_bid_id="+M_Bid_ID+" and bidl.m_bidline_ID="+M_BidLine_ID+ 
		"");
		//System.out.println("getBidListBP_type sql.toString()$$$$$$$$$$$$::"+sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					bp_type=rs.getString(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return bp_type;
	}
	
	public void set_TrxName1 (String trxName1)
	{
		m_trxName1 = trxName1;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName1()
	{
		return m_trxName1;
	}	//	getTrx

	
	/*
	 * 19 Aug 09
	 * get all products with attribute set instance id and qty with zeros
	 */

	public HashMap getBidLine_List(int bid_id)
	{
		HashMap data=new HashMap();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" c_bpartner_id,m_bidline_id,c_order_id"+  //1,2,3
				" FROM " +
				" m_bidline" +
				" WHERE " +
				" m_bid_id=" +bid_id+
				"");
				
		//System.out.println("sales to agent getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					String c_bpartner_id=rs.getString(1);
					String bidline_id=rs.getString(2);
					String c_order_id=rs.getString(3);
					data.put(c_bpartner_id,bidline_id);
					if(c_order_id !=null && c_order_id.equals(""))
						m_order_id_map.put(bidline_id,c_order_id);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("data::"+data);
		return data;
	}

	public Timestamp get_ClosingDate(int M_Bid_ID)
	{
		Timestamp closing_date=null;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(
				" SELECT " +
				" decisiondate   " +
				" FROM  M_BID " +
				" WHERE M_BID_ID="+M_Bid_ID+
				"");
		System.out.println("decisiondate sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					closing_date=rs.getTimestamp(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("data::"+data);
		return closing_date;
	}
	
	public Timestamp get_reqdaterequired(String reqNo)
	{
		Timestamp closing_date=null;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(
				" SELECT " +
				" daterequired   " +
				" FROM M_Requisition " +
				" WHERE documentno= '"+reqNo+"'"+
				"");
		System.out.println("get_reqdaterequired sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					closing_date=rs.getTimestamp(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("data::"+data);
		return closing_date;
	}
}
