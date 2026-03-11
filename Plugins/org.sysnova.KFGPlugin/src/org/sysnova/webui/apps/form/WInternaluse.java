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

/***********************************************************************
 * 																		*
 * @work- This form use for Internaluse on ice cream					*
 * 																		*
 * @author Rifatul Islam Him											*
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       jan 28 , 2013 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
 
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MPeriod;
import org.compiere.model.MRole;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.model.MInventoryLineExt;
import org.sysnova.webui.editor.WPAttributeEditor1;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 
import org.compiere.process.InOutCreateInvoice;
import org.python.parser.ast.boolopType;
import org.zkoss.zul.Caption;
import org.zkoss.zhtml.Messagebox;
import org.compiere.model.GridFieldVO;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInterestArea;
*/

public class WInternaluse extends ADForm implements EventListener<Event>, ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInternaluse.class);
	/**	List of all selectors		*/
	private ArrayList m_SelectList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	Panel allProductPanel = new Panel();
	private int AD_Org_ID=0;
	GridField m_gridField=null;
	private WNumberEditor barCodeSearch = new WNumberEditor();
	private WNumberEditor productQty = new WNumberEditor();
	private WEditor chargeSearch = null;
	private Textbox descriptiont = new Textbox();
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName=Trx.createTrxName("KAgntSl5");
	String trxName=Trx.createTrxName("WInternaluse");
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	
    //////////////////////////////////////////////
	private int M_Locator_ID=0;		
	private int getBarcode_Num=0;	
	
	/**	List of Sales quantities		*/
	private String info="";
	private Listbox locatorField = new Listbox();
	ArrayList productList =new ArrayList();
	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private Label barCodeSearchLabel = new Label("BarCode:");
	private Label productLabel = new Label("Product:");
	private Label productname = new Label("");
	private Label QtyLabel = new Label("Qty:");
	private Label chargeLabel = new Label("Charge:");
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="Sysnova"; 
	int AD_Client_ID=0;
	int orgID=0; 
	boolean isEntered=false; 
	private String description;
	private HashMap summaryMap=new HashMap(); 
	Grid summaryLayout = GridFactory.newGridLayout(); 
	Rows summaryRows = summaryLayout.newRows();
	private StatusBarPanel statusBar = new StatusBarPanel(); 
	private boolean isSalseOrder=false;
	private boolean isShipment=false;
	WPAttributeEditor1 productAttribute=null;
	/////////////////////////////////////////////////////////////
	
	private Date movementDate =new Date();
	private Button finfShipment = new Button(); 
	private ArrayList<WDateEditor>		enterDateList = new ArrayList<WDateEditor>();
	private ArrayList<Listbox>		shiftList = new ArrayList<Listbox>();
	public WInternaluse()
	{
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	protected void initForm()
	{		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 int StatusID =getStatusID();
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 if(StatusID==0)
			 {
				 String sms="Don't Login with * Organization"; 
				FDialog.warn(m_WindowNo,sms, "Error");
				return ;
				 
			 }
			 else{
				 createSelectionPanel();

			 }
			//	Center
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	WPAttributeEditor1 productAttribute1=null;
	private GridTab m_mTab = null;
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		//barCodeSearch
		barCodeSearch = new WNumberEditor ("barCodeAmt", false, false, true, DisplayType.Quantity, "");
		barCodeSearch.addValueChangeListener(this);
		
		
		//  C_charge_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 9950, DisplayType.TableDir);
		chargeSearch = new WTableDirEditor("C_Charge_ID", true, false, true, lookupBP);
		chargeSearch.addValueChangeListener(this);
		
		//Quantity
		productQty = new WNumberEditor("Qty", false, false, true, DisplayType.Quantity, "");
		productQty.addValueChangeListener(this);
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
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
          }
	     }
		 
		 //if(AD_Org_ID!=0)
		 if(AD_Org_ID > 0 )
		 {
			 status_id=2;
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);// 11 Aug 09
	}   //  dynParameter
	
    private Grid productgrid = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label doclabel = new Label();
	private Label ODRQTY = new Label();
	private Label CNL = new Label();

	
	private void internalUseDisplayPanel (){
		CNL.setValue("Delete");
		doclabel.setValue("Product Name");
		SN.setValue("Expiry Date");
		PVALUE.setValue("Charge name");
		ODRQTY.setValue("Quantity");
	    //pRODUCT lINE WITH All Information
       
		//topRow = new Row();
		topRow = prows.newRow();
	    topRow.appendChild(CNL);
	    CNL.setStyle("font-weight: bold;color:#666699");
	    topRow.appendChild(doclabel);
	    doclabel.setStyle("font-weight: bold;color:#666699");
        topRow.appendChild(SN);
        SN.setStyle("font-weight: bold;color:#666699");
        topRow.appendChild(PVALUE);
        PVALUE.setStyle("font-weight: bold;color:#666699");
        topRow.appendChild(ODRQTY);
        ODRQTY.setStyle("font-weight: bold;color:#666699");
   
	}
	
	private void productDisplay(Vector productLine )
	{
		topRow = prows.newRow();
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_SelectList.add(cb);
		topRow.appendChild(cb);
		String pname=String.valueOf(productLine.get(1));
		topRow.appendChild(new Label(pname));
		String guaranteedate=String.valueOf(productLine.get(2));
		topRow.appendChild(new Label(guaranteedate));
		String chargeNmae=String.valueOf(productLine.get(4));
		topRow.appendChild(new Label(chargeNmae));
		String qty=String.valueOf(productLine.get(5));
		topRow.appendChild(new Label(qty));

	}
	private void displayProduct(){
	
		//createMainPanel();
		grpSelectProd.getChildren().clear();
		if(prows!=null)
			prows.getChildren().clear();
		if(topRow!=null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		grpSelectProd.appendChild(allProductPanel);
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:90%; width:98%;  position:absolute;  overflow:auto");
		internalUseDisplayPanel();
		enterDateList.clear();
		m_SelectList.clear();
		productList=addProductinLine();
		//allproduct.add(productList);
		for (int i = 0; i < productList.size(); i++)
		{
			//ArrayList productLine=(ArrayList) productList.get(i);
			//System.out.println(productLine);
			Vector productLine1=(Vector)productList.get(i);
			productDisplay(productLine1);
		}	
	}
	/*
	 * 
	 * 
	 */
	public ArrayList productdata=new ArrayList();
	
	public ArrayList addProductinLine()
	{
		Vector<Object> line = new Vector<Object>();
		
		line.add(M_Product_ID);
		line.add(product_Name);
		line.add(guaranteedate);
		line.add(C_Charge_ID);
		getChatgeID();
		line.add(Charge_Name);
		line.add(prodQty);
		line.add(getBarcode_Num);
		System.out.println("Display Product----------------------"+line);
		productdata.add(line);

		return productdata;
		
	}

	Rows prows = productgrid.newRows();
	Row topRow = null;
	
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Orgnization");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText("Date :");
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);	
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendChild(orgLabel);
		row1.appendChild(orgField.getComponent());
		
		//wareHouse
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select=0;
		int wareHouseId=0;
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				if(loginWarHouse==wareHouseId){
					ad_warehouse_id=wareHouseId;
					select=i;
				}
			}

		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(select);
		}
		wareHouseField.setEnabled(false);
		row1.appendChild(wareHouseLabel);
		row1.appendChild(wareHouseField);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		//lOCATOR
		
		KeyNamePair[] locatorKeyNamePair = getLocators(ad_warehouse_id);
		locatorField.setRows(1);
		locatorField.setMold("select");
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendChild(locatorLabel);
		row1.appendChild(locatorField);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		//Date
		row1.appendChild(dateLabel);
		row1.appendChild(dateField.getComponent());
		//dateField.setValue(null);
		dateField.addValueChangeListener(this);
		
		row1 = rows.newRow();
		row1.appendChild(barCodeSearchLabel);
		row1.appendChild(barCodeSearch.getComponent());
		String tooltiptext="Scan barcode.";
		barCodeSearchLabel.setTooltiptext(tooltiptext);
		
		row1.appendChild(productLabel);
		row1.appendChild(productname);
		
		row1.appendChild(chargeLabel);
		row1.appendChild(chargeSearch.getComponent());
		chargeSearch.setReadWrite(false);
		
		row1.appendChild(QtyLabel);
		productQty.setReadWrite(false);
		row1.appendChild(productQty.getComponent());
		
		Grid parameterLayout2 = new Grid();
		//Grid parameterLayout2 = GridFactory.newGridLayout();
		parameterLayout2.setHeight("100%");
		//parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		
		row1 = rows.newRow();
		row1 = rows.newRow();
		Label Desc =new Label();
		Desc.setValue("Description:");
		Desc.setStyle("");
		row1.appendChild(Desc);
		descriptiont.setMultiline(true);
		row1.appendChild(descriptiont);
		descriptiont.setStyle("width:950px;left:0%");
		parameterLayout2.setVisible(true);
		
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private void createMainPanel ()
	{
		
		this.getChildren().clear();
		
		m_SelectList.clear();//
		m_productList.clear();
		
		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto");
		this.appendChild(grpSelectionPanel);
		//this.setTooltiptext("www.sysnova.com");
		
		grpSelectProd.setStyle("height:70%; width:98%;  position:absolute;  overflow:auto");
		this.appendChild(grpSelectProd);
		confirmPanel.setStyle("height:20%; width:98%;position:absolute; left:0%; top:92.5%; overflow:auto");
		this.appendChild(confirmPanel);
		//this.setBorder("normal");
		Grid parameterLayout1 = GridFactory.newGridLayout();
		parameterPanel.setVisible(true);
		parameterLayout1.setHeight("100%");
		parameterLayout1.setHeight("100%");
		confirmPanel.appendChild(parameterLayout1);
		parameterLayout1.setVisible(true);
		Rows rows = parameterLayout1.newRows();
		Row row1 = rows.newRow();
		grpSelectProd.getChildren().clear();
		Object orgFieldValue = orgField.getValue();
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				confirmPanel.setEnabled("Ok", true);
			}
			else
			{
				confirmPanel.setEnabled("Ok", true);
			}
		}		
		else
		{
			confirmPanel.setEnabled("Ok", true);
		}
	}	//	createMainPanel


	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(int wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value";	
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		Object orgFieldValue = orgField.getValue();
		if(orgFieldValue !=null)
		{
			AD_Org_ID=Integer.valueOf( orgFieldValue+"").intValue();
			setOrgID(AD_Org_ID);
		}
		if (source instanceof Checkbox)
		{
			confirmPanel.setEnabled("Ok", true);
				cmd_DeleteLine(source);
			
		}	//	JCheckBox or JRadioButton

		else if (source == locatorField)
		{
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
			}
		}
		//	OK
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(productdata.size()!=0)
				saveIntenalUse__isCheck();	
			
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
			System.out.println("AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");
			
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				enableOK();
			}
		}
	}	
	int p_M_InOut_ID=0;
	int M_Product_ID=0;
	String Charge_Name="";
	String product_Name="";
	Date guaranteedate=new Date();
	private void getChatgeID(){

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append( "select name from C_charge where C_Charge_id="+C_Charge_ID
				+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Charge_Name=rs.getString(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	
	}
	private void getProduct(int barcode){
		
		M_Product_ID=0;
		product_Name="";
		guaranteedate=new Date();
		productQty.setReadWrite(false);
		chargeSearch.setReadWrite(false);
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append( "select mp.m_product_id,(mp.value||'-'||mp.name) as product ,a.guaranteedate from m_lot s "
				+"join m_attributesetinstance a on (a.m_lot_id=s.m_lot_id) "
				+"join M_product mp on (mp.M_product_id=s.M_product_id) "
				+"where a.m_attributesetinstance_ID="+barcode
				+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					M_Product_ID=rs.getInt(1);
					product_Name=rs.getString(2);
					guaranteedate=rs.getDate(3);
					productQty.setValue(0);
					chargeSearch.setReadWrite(true);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	
		if(M_Product_ID!=0){
			productname.setStyle("font-weight: bold;color:#666699");
			productname.setValue(product_Name);
		}
		else{
			productname.setValue(product_Name);
			productQty.setReadWrite(false);
			chargeSearch.setReadWrite(false);
			FDialog.error(m_WindowNo, this, "Error", "Product not found for this barcode. <br>");
		}
	
		barCodeSearch.setValue(null);
	}
	/*
	 * Check all is ok
	 * 
	 */
	
	private void saveIntenalUse__isCheck() {
		
		
		try 
		{
		
			String isDateEnter="";
			boolean isAtLeastOneSelected=false;

			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen);
				isEntered=false;
				return ;
			}
			
			int M_LocatorTo_ID =0;
			M_LocatorTo_ID=M_Locator_ID;
			
			if(M_LocatorTo_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, this, "FillMandatory", "select locator");
				isEntered=false;
				return;
			}
			if(productList.size()==0){
				FDialog.error(m_WindowNo, this, "Mandatory", "No Internal use line Found.");
				isEntered=false;
				return;
			}
			for (int i = 0; i < productList.size(); i++){
				Vector internaluse_ProductLine=(Vector)productList.get(i);
				int pID=(Integer) (internaluse_ProductLine.get(0));
				BigDecimal isQty=(BigDecimal) (internaluse_ProductLine.get(5));
				Boolean check_Productavl=check_ProductValidity(pID,isQty);
				if(check_Productavl==false){
					FDialog.error(m_WindowNo, this, "Error", "Product is not available  <br> "+internaluse_ProductLine.get(1));
					isEntered=false;
					return;
				}
				
			}
				
			String discount_msg="<b><font size=3>Confirm to Save.</font></b>";
			boolean ask=FDialog.ask(m_WindowNo, this, discount_msg);
			if(ask)
			{	
				internalUse_Save();
			}
			
			else
			{
				isEntered=false;
				return;
			}

		} catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	
	}
	
	String mInventory_DocNO="";
	private void internalUse_Save(){
		
		mInventory_DocNO="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int mInventory_ID=0;
		boolean isProcessed=false;
		try
		{
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
			
			Object wareHouseFieldvalue =null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
			
			
			
			boolean isInternalUseCreated=false;

			int rmaId=0;
			Savepoint sp1=null;
			try
				{
						boolean isAtLeastOneSelected=false;
						String description="";
						
						MInventory mInventory=null;
						String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
						int M_Product_ID = 0;
						boolean isSaveSO=false;
						for (int i = 0; i < productList.size(); i++){
							Vector internaluse_ProductLine=(Vector)productList.get(i);
							int pID=(Integer) (internaluse_ProductLine.get(0));
							BigDecimal isQty=(BigDecimal) (internaluse_ProductLine.get(5));
							Boolean check_Productavl=check_ProductValidity(pID,isQty);
							if(check_Productavl==false){
								FDialog.error(m_WindowNo, this, "Error", "Product is not available  <br> "+internaluse_ProductLine.get(1));
								isEntered=false;
								return;
							}
							
						}
						if(productList!=null)
						{
					      	trx=null;
					      	trx = Trx.get(Trx.createTrxName(trxName), true);
					      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
					      	trx.getConnection().setAutoCommit(false);
					      	sp1=trx.setSavepoint("sp1");
					      	String desc="..";
					      	int C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
					      	
					      	mInventory=new MInventory(Env.getCtx(), 0, trx.getTrxName());
					      	mInventory.setAD_Org_ID(AD_Org_ID);
					      	mInventory.setM_Warehouse_ID(M_Warehouse_ID);
					      	mInventory.setMovementDate(DateTrx);
					      	mInventory.setC_DocType_ID(C_DocType_ID); //=====1000023
					      	mInventory.setDocAction(mInventory.DOCACTION_Complete);
					      	mInventory.setIsApproved(true);
					      	String descriptn="";
					      	descriptn= (String)descriptiont.getValue();
					      	mInventory.setDescription(descriptn+" "+desc);
					      	mInventory.setProcessed(false);
							isSaveSO=mInventory.save();
							mInventory_ID=mInventory.get_ID();

							if(!isSaveSO)
							{
								System.out.println("Internal Use not saved");
							}
							else
							{
								isInternalUseCreated=true;
								mInventory_ID=mInventory.get_ID();
								mInventory_DocNO=mInventory.getDocumentNo();
								info=info+mInventory_DocNO;
								
								
							}
							int LineNo=10;
							int createdLine=0;
						if(isSaveSO){
							
							
							for (int i = 0; i < productList.size(); i++)
							{		
									Vector internaluse_ProductLine=(Vector)productList.get(i);
								//	MInventory mInventory=null;
									
									MInventoryLineExt mInventoryLine=null;
									mInventoryLine=new MInventoryLineExt(mInventory);
									boolean isSave_mInventoryLine=false;
									
									mInventoryLine.setM_Inventory_ID(mInventory_ID);
									mInventoryLine.setInventoryType("C");
									mInventoryLine.setAD_Org_ID(AD_Org_ID);
									String Prduct_ID= String.valueOf(internaluse_ProductLine.get(0));
									mInventoryLine.setM_Product_ID(Integer.parseInt(Prduct_ID));
									
									String m_AttributeSetInstance_ID= String.valueOf(internaluse_ProductLine.get(6));
									mInventoryLine.setM_AttributeSetInstance_ID(Integer.parseInt(m_AttributeSetInstance_ID));
									
									mInventoryLine.setQtyInternalUse((BigDecimal) internaluse_ProductLine.get(5));
									mInventoryLine.setLine(LineNo);
									mInventoryLine.setM_Locator_ID(M_Locator_ID);
									mInventoryLine.setAD_Org_ID(AD_Org_ID);
									
									String C_Charge_ID= String.valueOf(internaluse_ProductLine.get(3));
									mInventoryLine.setC_Charge_ID(Integer.parseInt(C_Charge_ID));
									
									String descrip="System generated";
									mInventoryLine.setDescription(descrip);
									
									mInventoryLine.setProcessed(false);
									isSave_mInventoryLine=mInventoryLine.save();
									info="";
									if(!isSave_mInventoryLine)
									{
										System.out.println(" Line not saved yyy");
										info=info+"\n<font color=red size=3>Error : Internaluse :"+mInventory_DocNO+ "(Line Not Saved) Not Completed.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
									}
									else
									{
										LineNo +=10;
										createdLine +=1;
									}


									if(!isSave_mInventoryLine)
									{
										System.out.println(" Line not saved");
										info=info+"\n<font color=red size=3>Error : SalesOrder :"+mInventory_DocNO+ "(Line Not Saved) Not Completed.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
									}
									
									
								
								
							}
						}
						}
						if(mInventory_ID >0)
						{
									mInventory.setDocAction(mInventory.DOCACTION_Complete);
									isProcessed=false;
									isProcessed=mInventory.processIt(MOrder.DOCACTION_Complete);
									//all process
									if(!mInventory.save())
									{	
										System.out.println("SO Line not saved");
										info=info+"\n<font color=red size=3>Error : SalesOrder :"+mInventory_DocNO+ "(Line Not Saved) Not Completed.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
									}
								
									else
									{
										isProcessed=true;
										clearAll();
									}
									
						}
						else
						{
							System.out.println("Error");
							isSave=false;
							FDialog.error(m_WindowNo, this, "Error",""+info);
						}
						//start processes
						System.out.println("Shipment run process 1 start");
						System.out.println("Shipment run process 1 end\n\n\n\n\n\n======================================");
						trx.getConnection().commit();
						if(isProcessed==true)
							FDialog.info(m_WindowNo, this, "Internal use Completed Successfully.<br> Document NO: "+mInventory_DocNO);
				}
			catch(Exception ex)
			{
				isSave=false;

				if(sp1 !=null)
				{
					System.out.println("Role backing ");
					try
					{
						trx.getConnection().rollback(sp1);
					}
					catch(Exception e1)
					{
						System.out.println("Excep111"+e1.getMessage());
					}
					FDialog.error(m_WindowNo, this, "not saved"+info);
					System.out.println("Role backed ");
					//return;
				}
				else{
					FDialog.error(m_WindowNo, this, "not saved."+info);
				}
			}
			//isSave=true;
			
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	
		
	}
	
	//Added by shusmita on 2020-06-18
	private int getInternalUseDocType()
	{
		int doctype_ID=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" SELECT C_DocType_ID from C_DocType where docbasetype='MMI' and docsubtypeinv='IU' "
				+ " and ad_client_id ="+AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(),null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				doctype_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
			System.out.println("exp"+e.getMessage());
		}
			

		return doctype_ID;
	  }	
	
	private void clearAll(){
		createMainPanel();
		enterDateList.clear();
		shiftList.clear();
		m_SelectList.clear();
		productList.clear();
		confirmPanel.setEnabled("Ok", true);
	}
	boolean IsSOTrx=false;
	String MovementType="";

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		Object orgFieldValue = orgField.getValue();
		
		Object locatorFieldvalue =null;
		ListItem listitem = locatorField.getSelectedItem();
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitem != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
		}

		  
		confirmPanel.setEnabled("Ok", true);
	}
	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialPhysicalInventory))
		{
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	private Boolean check_ProductValidity(int pid, BigDecimal isQty){

		BigDecimal isAvlQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		sql = new StringBuffer("");
		sql.append( "SELECT coalesce(sum(s.qtyonhand ) ,0)  AS QtyAvailable  FROM M_StorageOnhand s "
			+ "WHERE s.M_Product_ID="+pid	//	1
			+ " AND s.M_Locator_ID="+M_Locator_ID 
			+"");

		System.out.println("get Qty on hand sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					isAvlQty=rs.getBigDecimal(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		if(isAvlQty.compareTo(isQty)==-1){
			return false;
		}
		return true;
	
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_DeleteLine (Object source){
		
		for (int i = 0; i < m_SelectList.size(); i++)
		{
			if (source == m_SelectList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				String delete_msg="<b><font size=3>Confirm to Delete product .</font></b>";
				boolean ask=FDialog.ask(m_WindowNo, this, delete_msg);
				if(ask)
				{	
					m_SelectList.clear();
					productdata.remove(i);
					grpSelectProd.getChildren().clear();
					if(prows!=null)
						prows.getChildren().clear();
					if(topRow!=null)
						topRow.getChildren().clear();
					allProductPanel.getChildren().clear();
					grpSelectProd.appendChild(allProductPanel);
					allProductPanel.appendChild(productgrid);
					allProductPanel.setStyle("height:90%; width:98%;  position:absolute;  overflow:auto");
					if(productList.size()!=0){
						internalUseDisplayPanel();
					}
					for (int j = 0; j < productList.size(); j++)
					{
						Vector productLine=(Vector)productList.get(j);
						productDisplay(productLine);
					}	
				}
				
				return;

			}
		}
		log.log(Level.SEVERE, "not found - " + source);
	
	}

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
	 *  Property Listener
	 *  @param e event
	 */
	int C_Charge_ID=0;
	BigDecimal prodQty=Env.ZERO;
	public void valueChange (ValueChangeEvent e)
	{
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		//if(e.notify())
		if (value != null)
		{	
			if((""+name).equals("barCodeAmt"))
			{
				getBarcode_Num=0;
				try{
					getBarcode_Num=Integer.parseInt((""+value));
					Boolean isTrue=true;
					for (int i = 0; i < productList.size(); i++){
						Vector internaluse_ProductLine=(Vector)productList.get(i);
						int m_AttributeSetInstance_ID=(Integer) (internaluse_ProductLine.get(6));

						if(m_AttributeSetInstance_ID==getBarcode_Num){
							FDialog.error(m_WindowNo, this, "Error", "This Barcode Details already exist <br> Try new one or Delete product <br> "+internaluse_ProductLine.get(1));
							isTrue=false;
							getBarcode_Num=0;
							productname.setValue("");
							barCodeSearch.setValue(null);
							productQty.setReadWrite(false);
							chargeSearch.setReadWrite(false);
						}
						
					}
					if(isTrue==true)
						getProduct(getBarcode_Num);
				}
				catch (Exception ex) {
					getBarcode_Num=0;
					productname.setValue("");
					barCodeSearch.setValue(null);
					productQty.setReadWrite(false);
					chargeSearch.setReadWrite(false);
					FDialog.error(m_WindowNo, this, "Error", "Product not found for this barcode. <br>");
				}
				
			}
			if((""+name).equals("Qty"))
			{
				prodQty=new BigDecimal((""+value));
				if(prodQty.compareTo(Env.ZERO)==0){
					FDialog.error(m_WindowNo, this, "Error", "Zero Quantity is not allow. <br>");
				}
				if(prodQty.compareTo(Env.ZERO)==-1){
					FDialog.error(m_WindowNo, this, "Error", "Negative Quantity is not allow. <br>");
				}
				else{
					displayProduct();
					barCodeSearch.setValue(null);
					chargeSearch.setValue(null);
					productQty.setReadWrite(false);
					productname.setValue("");
					chargeSearch.setReadWrite(false);
				}
			}
			if((""+name).equals("C_Charge_ID"))
			{
				C_Charge_ID=0;
				C_Charge_ID=Integer.parseInt((""+value));
				productQty.setReadWrite(true);
			}
			
		}
		
			
		
	}   //  
	/*
	 * Display Grand total 
	 * 
	 */
	
	private GridWindow m_mWindow = null;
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

	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * 
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	

	/*
	 *
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * 
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}

	
	/*
	 * Get description
	 */
	public String getDescription()
	{
		return description;
	}
	
	/*
	 * set description
	 */
	public void setDescription(String desc)
	{
		description=desc;
	}

	
	
	

}