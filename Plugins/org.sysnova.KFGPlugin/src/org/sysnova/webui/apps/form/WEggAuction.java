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
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.logging.Level;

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
import org.adempiere.webui.editor.WDatetimeEditor;
import org.adempiere.webui.editor.WEditor;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MProduct;
import org.sysnova.model.X_M_BID;
import org.sysnova.model.X_M_BIDLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.SendSmsByType;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import org.compiere.util.DB;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


/*
 * 
 * This Send SMS By Type
 * @version v 1.0   2011/08/06 12:14 PM  Muntasim
 * 
 */
/**
 * Change
 * SL10001	@rifat Date 20 April 2014. Check Apostrophe "'" in sms siring. Because of if Apostrophe contain in sms text, it make error 
 * 										when sms text is save in Outbox table.
 */
public class WEggAuction extends SendSmsByType implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
     	
	private final String URL = "jdbc:postgresql://172.16.253.1:5432/sms"; //live[have to be open]
	//private final String URL = "jdbc:postgresql://172.16.253.22:5433/sms_15nov2022"; //test[have to be open]

	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

    
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WEggAuction.class);
	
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
	String trxName=Trx.createTrxName("KSendSms"); // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	//private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int productCategory_ID=0;
	private String productType = null;

	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList	m_locatorList = new ArrayList();
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	//private Listbox locatorField = new Listbox();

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
	
	private Label dateLabel1 = new Label();
	//private WDateEditor dateField1 = new WDateEditor();
	private WDatetimeEditor dateField1 = new WDatetimeEditor(); //06 Oct 11 Muntasim

	
	KeyNamePair[] locatorKeyNamePair ;
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v 1.1.0 2011/10/06"; //06 Oct 11 10.04 AM
	int M_Movement_ID=0; // 01 Sep 09
	private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Listbox productCategoryField = new Listbox();//08 Nov 09
	
	Grid summaryLayout = new Grid(); 
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow=null; 
	private HashMap summaryMap=new HashMap(); 
	//private Textbox desc; // 12 Aug 09
	private Textbox sms_textBox; // 12 Aug 09
	private Textbox desc_textBox; // 12 Aug 09
	String dbserver_ip="";
	java.sql.Connection con = null;
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private int AD_Org_ID=0;
	
	private Label dl_orgLabel = new Label();
	private WEditor dl_orgField;
	private int dl_AD_Org_ID=0;
	
	private Label farm_orgLabel = new Label();
	private WEditor farm_orgField;
	private int farm_AD_Org_ID=0;
	
	private Label numberLabel = new Label();
	private NumberBox number_box=new NumberBox(false); 
	private NumberBox number_box1=new NumberBox(false);
	private String m_trxName1 = null;
	BigDecimal bid_offer_rate=Env.ZERO;
	
	//====Added by Shusmita on 2024-05-18 
	/*private final String AppDB_URL = "jdbc:postgresql://172.16.253.22:5433/golocdb_08nov2023"; 
	private final String AppDB_user = "auctionapp"; 
	private final String AppDB_password = "auctionapp";*/
	
	private final String AppDB_URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String AppDB_user = "auctionapp"; 
	private final String AppDB_password = "auctionapp10";
	boolean isCommit=true;
	
	/////////////////////////////////////////////////////////////
	
	public WEggAuction()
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
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		 int status_id=0;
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
	     }
		//  Date set to Login Date
		//dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//dateField1.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//dateField1.getComponent().getTimebox().setStyle("placeholder:hrs:mins");
		
		/*DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm");
		Timestamp dd=new Timestamp(System.currentTimeMillis());
		System.out.println(dateFormat.format(dd));
		dateField1.setValue(dd);
		dateField1.getComponent().getTimebox().setPlaceholder("HH:mm");*/
		
		dateField.setValue(new Timestamp(System.currentTimeMillis()));
		dateField1.setValue(new Timestamp(System.currentTimeMillis()));

		MLookup dorgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		dl_orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		dl_orgField.addValueChangeListener(this);
		
		MLookup forgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		farm_orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, forgL);
		farm_orgField.addValueChangeListener(this);
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		Caption caption = new Caption("Bid Creation"); //01 Aug 09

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
		
		Label productCategoryLabel=new Label("Product Type");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = getProductTypes("0");
		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel.rightAlign(),1);
		row1.appendCellChild(productCategoryField,3);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		


		//Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Auction Date"));
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),3);
		
		row1 = rows.newRow();
		//product category
		
		orgLabel.setValue("Sales Location");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField.getComponent(),3);
		
		//Date
		dateLabel1.setText(Msg.getMsg(Env.getCtx(), "Auction Closing Time"));
		row1.appendCellChild(dateLabel1.rightAlign(),1);
		row1.appendCellChild(dateField1.getComponent(),3);

		row1 = rows.newRow();
		numberLabel=new Label("Salable Qty");
		number_box.setValue("0");
			
		//row1.appendCellChild(numberLabel.rightAlign(),1);
		//row1.appendCellChild(number_box,3);
		number_box.setVisible(false);

		dl_orgLabel.setValue("Delivery Location");
		dl_orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		//row1.appendCellChild(dl_orgLabel.rightAlign(),1);
		//row1.appendCellChild(dl_orgField.getComponent(),3);
		dl_orgField.setReadWrite(false);
		
		farm_orgLabel.setValue("Farm Name");
		//farm_orgLabel.setTooltiptext("Egg Farm"); // 04 Aug 09
		row1.appendCellChild(farm_orgLabel.rightAlign(),1);
		row1.appendCellChild(farm_orgField.getComponent(),3);
		
		row1 = rows.newRow();
		numberLabel=new Label("Offer Price");
		number_box1.setValue("0");
		row1.appendCellChild(numberLabel.rightAlign(),1);
		row1.appendCellChild(number_box1,3);
		number_box1.setVisible(false);	
		
		numberLabel=new Label("Salable Qty");
		number_box.setValue("0");
			
		row1.appendCellChild(numberLabel.rightAlign(),1);
		row1.appendCellChild(number_box,3);
		number_box.setVisible(false);

		Label textLabel = new Label("SMS Text");
		//You Are Invited for BID.Return SMS As:BidNumber<space>Type<space>Rate
		sms_textBox=new Textbox("");
		sms_textBox.setWidth("98%");
		sms_textBox.setHeight("50px");
		int maxLength=200;
		sms_textBox.setMaxlength(maxLength);
		//sms_textBox.addEventListener(Events.ON_CHANGE, this);
		//row1.appendCellChild(textLabel.rightAlign(),1);
		//row1.appendCellChild(sms_textBox,6);

		row1 = rows.newRow();
		textLabel = new Label("Auction Description:");
		desc_textBox=new Textbox("");
		desc_textBox.setWidth("98%");
		desc_textBox.setHeight("50px");
		//maxLength=100;
		//desc_textBox.setMaxlength(maxLength);
		//desc_textBox.addEventListener(Events.ON_CHANGE, this);
		row1.appendCellChild(textLabel.rightAlign(),1);
		row1.appendCellChild(desc_textBox,6);

		
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel

	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getProductTypes(String wareHouseId)
	{
		String sql = ""+
					" SELECT " +
					//" rl.name || '['|| rl.value ||']',AD_Ref_List_ID   " +
					" AD_Ref_List_ID ,rl.value||' ['||rl.name||']'  " +
					" FROM  AD_Reference r  " +
					" join AD_Ref_List rl on (rl.AD_Reference_id=r.AD_Reference_id)" +
					" WHERE  " +
					" r.name ='Auction_ProductType'" +
					//" r.AD_Reference_ID=279"+
					" ORDER BY rl.name";	//17 June 09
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
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsFromList.clear();
		m_locatorList.clear();
		m_MovQtyList.clear();
		m_attributesetInsList.clear();  //my codde 28 aug aded this line
		summaryMap.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");

		confirmPanel.setEnabled("Ok", true);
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
		addDisplay();
	}	//	addBOMLines

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay ()
	{
		productRow =productRows.newRow();
		
		Label label = new Label("Text");
		sms_textBox=new Textbox();
		sms_textBox.setWidth("250px");
		sms_textBox.setHeight("100px");
		productRow.appendCellChild(label.rightAlign(),1);
		sms_textBox=new Textbox ();
		productRow.appendCellChild(sms_textBox,1);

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
		KeyNamePair productCategoryFieldKeyNamePair = null;
		Object productCategoryFieldName =null;
		if (listitemProductCategory != null)
		{
			productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
			productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
			productCategoryFieldName=productCategoryFieldKeyNamePair.getName();
			productCategory_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
			productType = (String)productCategoryFieldName;
			
			if(productType.contains(" [")) {
				String[] tt=productType.split("\\[");
				productType=tt[0].split("\\ ")[0];
			}
			
			
			if(!productType.equals(new String("MZ")))
			{
				number_box.setVisible(true);
				number_box1.setVisible(true);
			}
			else
			{
				number_box.setVisible(false);
				number_box1.setVisible(false);
				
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
//			if (source == sms_textBox)
//			{
//				String sms_text="";
//				sms_text=new String(sms_textBox.getValue());
//				BigDecimal bid_qty=number_box.getValue();
//				sms_text="XXXXXX"+"[Qty:"+bid_qty+"]"+" "+sms_text;
//				sms_textBox.setTooltiptext("SMS Length "+sms_text.length());
//			}
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	
			//29 July 09
			/*if(isEntered)
			{
			  return;	
			}
			else
			{
				isEntered=true;	
			}*/
			try 
			{
				//26 Sep 11
				String sms_text="";
				sms_text=new String(sms_textBox.getValue());
				BigDecimal bid_qty=number_box.getValue();
				bid_offer_rate=Env.ZERO;
				bid_offer_rate=number_box1.getValue();				
				Timestamp DateTrx1 = (Timestamp)dateField1.getValue();

				String closing_date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(DateTrx1); //2011-10-06 09:51:12.0 as 06102011 09:51
				Timestamp sendingdate = new Timestamp(System.currentTimeMillis());
				long sendingsec= sendingdate.getTime();
				long closingsec=DateTrx1.getTime();				
				long diffsecondinMinutes= (closingsec-sendingsec)/(1000*60);
				BigDecimal minutes = new BigDecimal(diffsecondinMinutes);
				BigDecimal number30 = new BigDecimal(30);
				if(minutes.compareTo(number30)<=0) {					
					FDialog.error(m_WindowNo, form, "Error", "The closing time of the bid should be at least 30 minutes later than the starting time of the bid.");
					isEntered=false;// 29 July 09
					return ;
				}
				//end

				sms_text="XXXXXX"+" "+bid_qty+" "+" "+bid_offer_rate+" "+" "+closing_date+" "+sms_text;
				int maxLength = 300;
				if(sms_text!=null && sms_text.length()>maxLength)
				{
					FDialog.error(m_WindowNo, form, "Error", "SMS length is greater than 300");
					isEntered=false;// 29 July 09
					return ;
				}
				// Start SL10001
				if(sms_text.contains("'")){
					FDialog.error(m_WindowNo, form, "Apostrophe Error", " Please remove Apostrophe symbol (') from your Sms ");
					isEntered=false;
					return;
				}
				//End SL10001
				if(productCategory_ID <= 0)//less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select Product Type");
					isEntered=false;// 29 July 09
					return;
				}
				if(AD_Org_ID <= 0)//less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Sales Center.");
					isEntered=false;// 29 July 09
					return;
				}
				if(dl_AD_Org_ID <= 0)//less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Delivery Location.");
					isEntered=false;// 29 July 09
					return;
				}
				if(farm_AD_Org_ID <= 0)//less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Please Select Manufacturing Unit.");
					isEntered=false;// 29 July 09
					return;
				}
				/* if(bid_offer_rate.compareTo(Env.ZERO)<1 && !productType.contains("MZ"))//less than or equl
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "No Offer rate found or rate may be negetive");
					isEntered=false;// 29 July 09
					return;
				}*/
				
				Object product_typeName =null;
				ListItem listitem = productCategoryField.getSelectedItem();
				KeyNamePair product_typeKeyNamePair = null;
				product_type="";
				product_type_1="";
				
				if (listitem != null)
				{
					product_typeKeyNamePair = (KeyNamePair)listitem.getValue();
					product_typeName= product_typeKeyNamePair.getName();
				}
				if(product_typeName!=null)
				{
					product_type = product_typeName+"";
					if(product_type.contains(" [")) {
						String[] tt=product_type.split("\\[");
						product_type=tt[0].split("\\ ")[0];
					}
					product_type_1=product_typeName+"";
				}
				mobileList.clear();
				mobileList=getBP_Mobile_List(product_type);
				
				
				try {
					FDialog.ask(m_WindowNo, form,"", confirmation+"", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										// 12 July 09
										if(!isSave)
										{	
											cmd_save();
										}
										else
										{
											info="Record Already Saved.";
											FDialog.info(m_WindowNo, form, info);
										}
										isEntered=false;// 29 July 09
										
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
					// 12 July 09
					if(!isSave)
					{	
						cmd_save();
					}
					else
					{
						info="Record Already Saved.";
						FDialog.info(m_WindowNo, form, info);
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
			/*if(info !=null && !info.equals(""))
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
			}*/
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
	HashMap mobileList=new HashMap();
	String product_type="";
	String product_type_1="";

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		boolean OK = true;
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

				Textbox movQty = (Textbox)m_MovQtyList.get(i);
				movQty.setEnabled(selected);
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
	
	//private boolean isSave=false;
	private void cmd_save() throws Exception
	{
		//save_Move();
		save_message();
		//return isSave;
	}	//	cmd_save
	
	private void save_message() throws Exception
	{
		//get current timestamp
		Timestamp now = new Timestamp(System.currentTimeMillis());
		
		//  
		int mobile_count=0;
		/*
		Object product_typeName =null;
		ListItem listitem = productCategoryField.getSelectedItem();
		KeyNamePair product_typeKeyNamePair = null;
		String product_type="";
		String product_type_1="";
		
		if (listitem != null)
		{
			product_typeKeyNamePair = (KeyNamePair)listitem.getValue();
			product_typeName= product_typeKeyNamePair.getName();
		}
		if(product_typeName!=null)
		{
			product_type = product_typeName+"";
			if(product_type.contains(" [")) {
				String[] tt=product_type.split("\\[");
				product_type=tt[0].split("\\ ")[0];
			}
			product_type_1=product_typeName+"";
		}

		HashMap mobileList=getBP_Mobile_List(product_type);
		*/
		//Description
		String sms_text="";
		sms_text=new String(sms_textBox.getValue());
		String desc_text="";
		desc_text=new String(desc_textBox.getValue());
		BigDecimal bid_qty=number_box.getValue();
		BigDecimal bid_offer_rate=number_box1.getValue();
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		Timestamp DateTrx1 = (Timestamp)dateField1.getValue();
		//String closing_date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(DateTrx1); //2011-10-06 09:51:12.0 as 06102011 09:51  //===blocked by Shusmita on 03-09-2015
		String closing_date = new SimpleDateFormat("dd-MMM-yyyy hh:mm a").format(DateTrx1); //=== Added by Shusmita to change date & time format on 03-09-2015
		System.out.println("closing_date::"+closing_date);
		
		java.sql.Connection myRemote = null;
		
		//===Added by Shusmita
		Connection app_conn = null;
		Statement pstmt = null;
		//==End
		
		
		try {
			myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere");
			app_conn = java.sql.DriverManager.getConnection(AppDB_URL,AppDB_user,AppDB_password);
		}
		catch(Exception e) {
			System.out.println("Connection Exception : "+e.getStackTrace());
			if(myRemote != null)
				myRemote.close();
			if(app_conn != null)
				app_conn.close();
			try {
				myRemote = java.sql.DriverManager.getConnection(URL,"adempiere","adempiere");
				app_conn = java.sql.DriverManager.getConnection(AppDB_URL,AppDB_user,AppDB_password);
			}
			catch(Exception e1) {
				System.out.println("Connection Exception : "+e1.getStackTrace());
			}
		}
		try
		{
			trx = Trx.get(Trx.createTrxName(trxName), true); //30 Dec 10 Masud@Sysnova
			trx.start();
	      	if(trx.isActive())
		    {  
		      	set_TrxName1(trx.getTrxName());
			    String query="";			   
			    if(mobileList !=null && mobileList.size()>0)
			    {	
		            //Bid
		            X_M_BID bid=new X_M_BID(Env.getCtx(), 0, get_TrxName1());
		            bid.setName(""+now);
		            bid.setAD_Org_ID(AD_Org_ID);
		            bid.setDescription(desc_text);
		            bid.setM_Product_Type(product_type);
		            bid.setDecisionDate(DateTrx1);
		            bid.setQty(bid_qty);
		            bid.setPriceoffer(bid_offer_rate);
		            bid.setfarm_org_ID(farm_AD_Org_ID);
		            bid.setdelivery_org_ID(dl_AD_Org_ID);
		            
					if(!bid.save())
					{
						System.out.println("bid Not Saved.");
					}
					else
					{
						bid.setName(bid.getValue()+"("+bid.getName()+")");
						if(productType.contains("MZ"))
			            {
			            	bid.setMZBid_ID(bid.getValue().substring(4,7) + "MZ");
			            }
						if(!bid.save()) 
							isCommit=false;
						bid.getValue();
						
						MOrg sc=new MOrg(Env.getCtx(),AD_Org_ID,get_TrxName1());
						sms_text="App থেকে "+bid.getValue()+" নম্বর নিলামে আপনাকে অংশগ্রহণ করার জন্য আমন্ত্রন জানাচ্ছি ।\n"
								+"Kazi Farms.";
						
						//=== Added by Shusmita to insert into server-10 database for bidding App =====
						if(isCommit!=false) 
						{
							try
							{
								if(app_conn==null){
									isCommit=false;
							    	info=info+"\n Not Connected with the Ad Schedule database";
							    }
								pstmt = app_conn.createStatement();
								if(isCommit!=false) {
									app_conn.setAutoCommit(false);
								    
								    String SQL  = " INSERT INTO M_BID ( AD_Client_ID,M_BID_ID, AD_Org_ID,name,description"
								    		+ " ,M_Product_Type,DecisionDate,Qty,Priceoffer" //,BID_Partner_Location,MZBid_ID
								    		+ ",createdby,created,updatedby,updated,value,Processed,farm_org_ID,delivery_org_ID) "
								    		+ " VALUES (" 
								    		+bid.getAD_Client_ID()+
											", "+bid.getM_BID_ID()+
											", "+bid.getAD_Org_ID()+
											", '"+bid.getName()+"'" +
											", '" +bid.getDescription()+"'"+
											//", '" + bid.getM_Product_Type()+"'"+
											",'"+product_type_1+"'"+
											", '" +bid.getDecisionDate()+"'"+
											", " +bid.getQty()+
											", '" +bid.getPriceoffer()+"'"+
											//", '" +bid.getBID_Partner_Location()+"'"+
										//	", '" +bid.getMZBid_ID()+"'"+	
											","+bid.getCreatedBy()+",'"+bid.getCreated()+"'"+
											","+bid.getUpdatedBy()+",'"+bid.getUpdated()+"','"+bid.getValue()+"','N'"
											+","+bid.getfarm_org_ID()+","+bid.getdelivery_org_ID()
											+")";
						  
									//pstmt=app_conn.prepareStatement(SQL);
											
								    int isSave=pstmt.executeUpdate(SQL); 
								    if(isSave<1){
								    	isCommit=false;
								    	info=info+"\n Not inserted in Server-10 database.";
								    }
								}
							    
							}
							catch (SQLException e)
							{
						    	isCommit=false;
								System.out.println("exp::"+e.getMessage());
							}

						}
						
						//=== End by Shusmita	
					}
	
			    	mobile_count=mobileList.size();
	            	Set set = mobileList.entrySet();
	            	// Get an iterator
	            	Iterator i = set.iterator(); 
	            	String customerMobNO=null;
	            	int count=0;
	            	while(isCommit!=false && i.hasNext()) 
	            	{
	            		Map.Entry me = (Map.Entry)i.next();
	            		System.out.print(me.getKey() + ": ");
	            		System.out.println(me.getValue()); 
	            		String bp_id_str=(String)me.getKey();
	    				int bp_id=Integer.parseInt(bp_id_str);
	            		String mobile_number=(String)me.getValue();
	            		String type="EAuction";
            			java.sql.Connection conn = null;
            			java.sql.Statement st = null;
            			int ID=-1;
            			//Start SL10001
        				//boolean isCommit=true;
        				//End SL10001
            			try
            			{
            				
            				/*
            				 *  Masud @ Sysnova
            				 *  Dated: 24-Oct-2011
            				 */
            				String sql = "SELECT nextval('outbox_id_seq')";
            				
            				java.sql.Statement stmt = myRemote.createStatement();
            				java.sql.ResultSet rset = stmt.executeQuery(sql);
            				while(rset.next())
            				{
            				  ID = rset.getInt(1);	
            				}
            				stmt=null;
            				rset=null;
            				//ID = DB.getSQLValue(get_TrxName1(), sql);  // Disabled
                           

            				int no=-1;
            				//conn = DB.getConnectionRW(true); //Disabled            				
//            				if(conn != null)
//            					st = conn.createStatement();
            				
            				if(myRemote != null) 
            					st = myRemote.createStatement();
            				
            				sql = "INSERT INTO outbox (\"id\",\"number\",\"text\",\"insertdate\",\"type\",\"language\") " +
            						"VALUES ("+ID+",'"+mobile_number+"','"+sms_text+"',TO_DATE('"+DateTrx+"','YYYY-MM-DD'),'"+type+"','3')";
            				if(st != null)
            					no = st.executeUpdate(sql); 
            				//Start SL10001
            				if(no < 1)
            				{
            					isCommit=false;            					
            				}
            				else{
            					customerMobNO= customerMobNO+" , "+mobile_number;
            				} // end SL1001
            			}//try
            			catch (Exception ex) 
            			{
            				log.warning(ex.getMessage());
            				System.out.println("insert outbox exception :"+ex.getMessage());
            			}
	            		if(isCommit){
				            X_M_BIDLine bidLine=new X_M_BIDLine(Env.getCtx(), 0, get_TrxName1());
				            bidLine.setAD_Org_ID(AD_Org_ID);
							bidLine.setM_BID_ID(bid.get_ID());
							bidLine.setC_BPartner_ID(bp_id);
							bidLine.setRate(Env.ZERO);
							bidLine.setoutbox_id(ID);
							bidLine.setSendDate(DateTrx);
							if(!bidLine.save())
							{
								isCommit=false;
								customerMobNO= customerMobNO+" , "+mobile_number;
								String sql = "Delete from outbox where id= "+ID;
								st.executeUpdate(sql);  
							}
							//=== Added by Shusmita to insert into server-10 database for bidding App =====
							if(isCommit!=false) 
							{
								try
								{
									if(app_conn==null){
										isCommit=false;
								    	info=info+"\n Not Connected with the Ad Schedule database";
								    }
									
									if(isCommit!=false) {
										//app_conn.setAutoCommit(false);
									    
									    String SQL  = " INSERT INTO M_BIDLine ( AD_Client_ID,M_BIDLine_ID, AD_Org_ID,M_BID_ID"
									    		+ " ,C_BPartner_ID,Rate,outbox_id,SendDate"
									    		+ ",createdby,created,updatedby,updated) VALUES (" +
									    		" "+bidLine.getAD_Client_ID()+
												", "+bidLine.getM_BIDLine_ID()+
												", "+bidLine.getAD_Org_ID()+
												", "+bidLine.getM_BID_ID()+
												", "+bidLine.getC_BPartner_ID()+"" +
												", " +bidLine.getRate()+""+
												", " + bidLine.getoutbox_id()+""+
												", '"+bidLine.getSendDate()+"'"+
												","+bidLine.getCreatedBy()+",'"+bidLine.getCreated()+"'"+
												","+bidLine.getUpdatedBy()+",'"+bidLine.getUpdated()+"'"+
												")";
							  
										//pstmt=app_conn.prepareStatement(SQL);
												
									    int isSave=pstmt.executeUpdate(SQL); 
									    if(isSave<1){
									    	isCommit=false;
									    	info=info+"\n Not inserted in Server-10 database.";
									    }
									}
								    
								}
								catch (SQLException e)
								{
							    	isCommit=false;
									System.out.println("exp::"+e.getMessage());
								}

							}
							
							//=== End by Shusmita
							isSave=true;
	            		}
	            		if(isCommit){
							count++;
						}
	            		
	            		if(isCommit){
	            			trx.commit(true);
	            			app_conn.commit();
	            		}
						//trx.commit(true);
	            	}
	            	if(bid !=null)
						info="Bid ID:"+bid.getValue()+"\n";
					info=info+count +" data inserted." ;
					//Start SL10001
					if(customerMobNO==null)
						info=info+" And sms failer mobileNo list :" +customerMobNO;
					//end SL10001
					
	            	//while(i.hasNext())  end
			    }//if(mobileList !=null && mobileList.size()>0) end
		    }//if(trx.isActive()) end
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
	        if(myRemote != null) 
	          myRemote.close();
	        if(app_conn != null)
	        	app_conn.close();
	        if(pstmt != null)
	        	pstmt.close();
	        myRemote = null;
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
		/*if (value == null)
		{
			AD_Org_ID=0;
		}
		else
		{	
			//System.out.println("valueChange::value"+value);
			if(((String)name).equals("AD_Org_ID"))
			{
				//System.out.println("valueChange===value::||"+value+"||");
				if(value !="")
				{	
					AD_Org_ID=Integer.parseInt((""+value));
				}
				else
				{
					AD_Org_ID=0;
				}
				//System.out.println("valueChange===AD_Org_ID::"+AD_Org_ID);
			}
			else
			{
				//System.out.println("=======else1=======");
			}

			if((""+name).equals("M_Locator_ID"))
			{
				M_Locator_ID=Integer.parseInt((""+value));
			}
		}*/
		
		if(e.getSource() == orgField) {
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
				dl_AD_Org_ID=AD_Org_ID;
				dl_orgField.setValue(dl_AD_Org_ID);
			}
			else
			{
				AD_Org_ID=0;
			}
		}
		else if(e.getSource() == dl_orgField) {
			if(value !="")
			{	
				dl_AD_Org_ID=Integer.parseInt((""+value));
			}
			else
			{
				dl_AD_Org_ID=0;
			}
		}
		else if(e.getSource() == farm_orgField) {
			if(value !="")
			{	
				farm_AD_Org_ID=Integer.parseInt((""+value));
			}
			else
			{
				farm_AD_Org_ID=0;
			}
		}
		System.out.println("AD_Org_ID : "+AD_Org_ID+"<br> dl_AD_Org_ID : "+dl_AD_Org_ID);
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
		
		//dbserver_ip="192.168.152.162";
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
//                        logger.info("Where is your PostgreSQL JDBC Driver? " +
//					"Include in your library path!");
			e.printStackTrace();
			return con;
		}
            System.out.println("PostgreSQL JDBC Driver Registered!");
 	  try
           {
             String database_name = "smsd";
             String database_user = "smsd";
             String database_password = "smsd";

             String url="jdbc:postgresql://"+dbserver_ip+":5432/"+database_name;

             //con = DriverManager.getConnection(url,database_user, database_password);

            con = DriverManager.getConnection(
                    "jdbc:postgresql://192.168.152.162:5432/adempiere","adempiere", "adempiere");
             con.setAutoCommit(isAutoCommit);
		} catch (Exception e) {

			System.out.println("Connection Failed! Check output console");
			log.info("Connection Failed! Check output console");
//                        logger.info("Connection Failed! Check output console");
			e.printStackTrace();
			return con;
		}
 		if (con != null){
			System.out.println("You made it, take control your database now!");
		}else{
			System.out.println("Failed to make connection!");
			log.info("Failed to make connection!");
//			logger.info("Failed to make connection!");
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
		String cBPartnerIds="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		/*sql.append(
				"SELECT"+ 
				" bp.c_bpartner_id, phone"+  //1,2,3
				" FROM " +
				" M_BP_BID_Product pro" +
				" JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)" +
				" JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id and bploc.isactive='Y') "+
				" WHERE " +
				" m_producttype='"+product_type+"'" +
				" AND pro.isActive='Y'" + //06 Oct 11
				"");
		if(productType.equals(new String("MZ")))
			sql.append(" AND pro.AD_Org_ID ="+AD_Org_ID+" ");*/
		
		sql.append(
				" SELECT"+ 
				" distinct bp.c_bpartner_id, phone"+  //1,2,3
				" FROM " +
				" T_BIDBP pro" +
				" JOIN C_bpartner bp on (bp.c_bpartner_id=pro.c_bpartner_id)" +
				" JOIN c_bpartner_location bploc on (bp.c_bpartner_id=bploc.c_bpartner_id and bploc.isactive='Y') "+
				" WHERE " +
				" m_producttype='"+product_type+"' and pro.AD_Org_ID=" +AD_Org_ID+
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
					String ph_no=rs.getString(2);
					if(ph_no !=null && !ph_no.equals("")) {
						data.put(c_bpartner_id,ph_no);
						cBPartnerIds += (cBPartnerIds.isEmpty() ? "" : ",") + c_bpartner_id;
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//System.out.println("data::"+data);
		loadCreditAgeLimit();
		String C_Activity_ID=""; 
		if(product_type.compareTo("BR")==0) {
			C_Activity_ID="1000001,1000005";
		}
		else if (product_type.compareTo("EB")==0) {
			C_Activity_ID="1000009";
		}
		else {
			return data;
		}
		confirmation="<br><b><font size=4><center>Confirm! Do You Want To Save ?<center></font></b>"					
				+"<center><font size=1><center>Restricted Partner List</center></font></b></b>"
				+ "<table border='1'>" +
				"<tr BGCOLOR='#87AFC7'>"
				+ "<td><font size=2>Code</font></td>"
				+ "<td><font size=2>Name</font></td>"
				+ "<td><font size=2>UnAllocated</font></td>"
				+ "<td><font size=2>OldestInvoiceDate</font></td>"
				+ "</tr>";
		String sql1 = " SELECT "
                + " bp.C_BPartner_ID, "
                + " bploc.Phone, "
                + " bpg.C_BP_Group_ID, "
                + " STRING_AGG('DocumentNo: ' || i.DocumentNo "
                + " || ' DateAcct: ' || TO_CHAR(i.DateAcct, 'DD-MM-YYYY') "
                + " || ' InvoiceAmt: ' || i.GrandTotal::TEXT "
                + " || ' PayAmt: ' || AllocatedAmt::TEXT "
                + " || ' UnpaidAmt: ' || UnpaidAmt::TEXT, CHR(10) "
                + " ORDER BY i.DateAcct) AS InvoiceDetails, "
                + " SUM(UnpaidAmt) AS TotalUnpaidAmt, "
                + " MIN(i.DateInvoiced::Date) AS OldestInvoiceDate "
                + " FROM C_Invoice i "
                + " JOIN C_BPartner bp ON bp.C_BPartner_ID = i.C_BPartner_ID "
                + " JOIN C_BP_Group bpg ON bpg.C_BP_Group_ID = bp.C_BP_Group_ID "
                + " JOIN C_BPartner_Location bploc ON (bp.C_BPartner_ID = bploc.C_BPartner_ID AND bploc.IsActive = 'Y') "
                + " CROSS JOIN LATERAL ( "
                + "     SELECT COALESCE((SELECT SUM(al.Amount) "
                + "     FROM C_AllocationLine al "
                + "     JOIN C_AllocationHdr ah ON ah.C_AllocationHdr_ID = al.C_AllocationHdr_ID "
                + "     WHERE al.C_Invoice_ID = i.C_Invoice_ID "
                + "     AND ah.DocStatus = 'CO'), 0) AS AllocatedAmt "
                + " ) a "
                + " CROSS JOIN LATERAL ( "
                + "     SELECT i.GrandTotal - a.AllocatedAmt AS UnpaidAmt "
                + " ) u "
                + " WHERE i.IsSOTrx = 'Y' AND  i.C_Activity_ID IN (1000001,1000005,1000009) AND bp.C_BPartner_ID IN ("+cBPartnerIds
                + ") AND i.DocStatus = 'CO' "
                + " AND i.IsPaid = 'N' "
                + " AND bp.IsActive = 'Y' "
                + " AND bpg.IsActive = 'Y' "
                + " AND u.UnpaidAmt >= 1 "//egnore fraction
                + " AND EXISTS ( "
                + "     SELECT 1 FROM T_CreditCategory cc "
                + "     WHERE cc.C_BP_Group_ID = bp.C_BP_Group_ID "
                + "     AND cc.IsActive = 'Y' "
                + " ) "
                + " GROUP BY bp.C_BPartner_ID, bploc.Phone, bpg.C_BP_Group_ID "
                + " HAVING MIN(i.DateInvoiced) <= CURRENT_DATE - " + barredDayStartsFrom
                + " ORDER BY bp.C_BPartner_ID";

        int customerCount = 0;
        int smsRecordCount = 0;

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {

        	pstmt = DB.prepareStatement(sql1, null);
            rs = pstmt.executeQuery();

            while (rs.next()) {

                customerCount++;

                int bpartnerId = rs.getInt("C_BPartner_ID");
                String mobileNumber = rs.getString("Phone");
                String invoiceDetails = rs.getString("InvoiceDetails");
                BigDecimal totalUnpaidAmt = rs.getBigDecimal("TotalUnpaidAmt");
                java.sql.Date oldestInvoiceDate = rs.getDate("OldestInvoiceDate");

                if (mobileNumber == null || mobileNumber.trim().isEmpty()) {
                    continue;
                }

                if (oldestInvoiceDate == null) {
                    continue;
                }

                long creditAge = (System.currentTimeMillis() - oldestInvoiceDate.getTime()) / (1000 * 60 * 60 * 24);

                String smsText = null;

                if (creditAge > barredDayStartsFrom) {
                	data.remove(bpartnerId);
                	MBPartner bp= new MBPartner(Env.getCtx(), bpartnerId, null); 
                	 confirmation = confirmation + "<tr>" +
                     		"<td><font size=1>" + bp.getValue() + "</font></td>" +
                     		"<td><font size=1>" + bp.getName() + "</font></td>" +
                     		"<td><font size=1>" + totalUnpaidAmt.setScale(2, BigDecimal.ROUND_CEILING) + "</font></td>" +
                     		"<td><font size=1>" + oldestInvoiceDate + "</font></td>" +
                     		"</tr>";
                }  
            }

        } catch (SQLException e) {
        } finally {
            DB.close(rs, pstmt);
            rs = null;
            pstmt = null;

        }
        confirmation = confirmation + "</table>";
			
			
			
		return data;
	}
	String confirmation ="";
	private int smsStartDay;
    private int barredDayStartsFrom;
	
	 private boolean loadCreditAgeLimit() {
		smsStartDay=0;
		barredDayStartsFrom=0;
        String sql = " SELECT smsstartday ,barreddaystarts "
                + " FROM T_CreditAgeLimit "
                + " WHERE IsActive = 'Y' "
                + " ORDER BY T_CreditAgeLimit_ID ";

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {

            pstmt = DB.prepareStatement(sql, null);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                smsStartDay = rs.getInt("smsstartday");
                barredDayStartsFrom = rs.getInt("barreddaystarts");
                return true;
            }

        } catch (SQLException e) {

            log.log(Level.SEVERE, sql, e);

        } finally {

            DB.close(rs, pstmt);
            rs = null;
            pstmt = null;
        }

        return false;
	    }

	public int getStatusID()
	{
		return statusID;
	}
	
	public void setStatusID(int status_id)
	{
		statusID=status_id;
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
}
