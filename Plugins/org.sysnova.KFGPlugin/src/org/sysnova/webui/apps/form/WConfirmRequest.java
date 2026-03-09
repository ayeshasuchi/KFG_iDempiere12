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
 * @work- This form Update drafted movement Request for ice cream		*	
 * 		 and Frozen Food Production and Complete this document			*
 * 																		*
 * @author Rifatul Islam Him											*
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       jan 23 , 2013									*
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
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MWarehouse;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * unused packages
 * 
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPriceList;
import org.adempiere.webui.editor.WSearchEditor;
import org.apache.ecs.xhtml.button;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MPriceListVersion;
import org.compiere.print.ReportCtl;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MRole;
import org.compiere.print.ReportEngine;
//import org.compiere.process.InOutCreateInvoice;
import org.zkoss.zhtml.Messagebox;
import org.zkoss.zk.ui.Component;
import org.zkoss.zul.Caption;
 * */

public class WConfirmRequest extends ADForm implements EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WConfirmRequest.class);
	/**	List of all selectors		*/
	private ArrayList m_SelectList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList<Integer> deleteLineList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private WNumberEditor barCodeSearch = new WNumberEditor();
	private WNumberEditor productQty = new WNumberEditor();
	private Label QtyLabel = new Label("Qty:");
	private Label barCodeSearchLabel = new Label("BarCode:");
	private Label movementSearchLabel = new Label("Request Document No:");
	
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Label bpartnerLabel = new Label();
	private Label priceListLabel = new Label();
	private Label blank = new Label();
	private Label blank1 = new Label();
	private Label blank2 = new Label();
	private Label blank3 = new Label();
	private Label blank4 = new Label();
	private Label Desc = new Label();
	//private WSearchEditor movementSearch = null;
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectProd1 = new Groupbox();
	Panel allProductPanel = new Panel();
	Panel allProductPanel1 = new Panel();
	private Groupbox grptotalPanel = new Groupbox();
	private Button newOrder = new Button();
	private Button shipment = new Button("Shipment");
	private int AD_Org_ID=0;
	private int m_Movement_ID=0;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName=Trx.createTrxName("ConfrmProdReq");
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int M_Locator_ID=0;			
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	/**	List of Sales quantities		*/
	private ArrayList<Textbox>		m_SalesQtyList = new ArrayList<Textbox>();
	private ArrayList<Textbox>		shipmentQtyList = new ArrayList<Textbox>();

	private String info="";
	private Listbox locatorField = new Listbox();
	ArrayList productList =new ArrayList();
	ArrayList productList1 =new ArrayList();
	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private Button srcbtn = new Button();
	private Button voidbtn = new Button("Void");
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="versionNo 1.0 (November 18, 2013)-Rifat: No change anything for Frozen Food";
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
	
	/////////////////////////////////////////////////////////////
	
	private Date movementDate =new Date();
	private Button finfShipment = new Button(); 
	private ArrayList<WDateEditor>		enterDateList = new ArrayList<WDateEditor>();
	private ArrayList<Listbox>		shiftList = new ArrayList<Listbox>();
	Textbox movementSearch = new Textbox();
	public WConfirmRequest()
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
				 /**
				  * Rifat Added 19-16-2014
				  * User should not login With Wrong Warehouse
				  */
				 int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
				 MWarehouse wh=new MWarehouse(Env.getCtx(),loginWarHouse,null);
				 if(!wh.getName().endsWith("Raw Materials Store")){
					 String sms="You Need To Login With Right Warehouse"; 
					 FDialog.warn(m_WindowNo,sms, "Error");
					 return ;
						 
				 }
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
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		//Doc num
	//	int AD_Column_ID =3590;
	//	MLookup lookuporder = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
	//	movementSearch = new WSearchEditor("M_Movement_ID", true, false, true, lookuporder);
	//	movementSearch.addValueChangeListener(this);
		
		//movementSearch = new WNumberEditor ("M_Movement_ID", false, false, true, DisplayType.ID, "tyry");
		//movementSearch.addValueChangeListener(this);
		
		barCodeSearch = new WNumberEditor ("barCodeAmt", false, false, true, DisplayType.Quantity, "");
		barCodeSearch.addValueChangeListener(this);
		
		//Quantity
		productQty = new WNumberEditor("Qty", false, false, true, DisplayType.Quantity, "");
		productQty.addValueChangeListener(this);
		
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
    private Grid productgrid1 = new Grid();
	private Label SN = new Label();
	private Label PVALUE = new Label();
	private Label doclabel = new Label();
	private Label ODRQTY = new Label();
	private Label locatLabel = new Label();
	private Label CNL = new Label();
	private Label lotLabel = new Label();
	private Label shihtLabel = new Label();

	
	private void shipMentPanel (){

		SN.setValue("Line No");
		PVALUE.setValue("Product");
		locatLabel.setValue("Locator");
		lotLabel.setValue("Lot Number");
		ODRQTY.setValue("Qty");

	    //pRODUCT lINE WITH All Information
       
		//topRow = new Row();
		topRow = prows.newRow();

        topRow.appendChild(SN);
        SN.setStyle("font-weight: bold;color:#666699");
        topRow.appendChild(PVALUE);
        PVALUE.setStyle("font-weight: bold;color:#666699");
        topRow.appendChild(locatLabel);
        locatLabel.setStyle("font-weight: bold;color:#666699");
        topRow.appendChild(lotLabel);
        lotLabel.setStyle("font-weight: bold;color:#666699");
        topRow.appendChild(ODRQTY);
        ODRQTY.setStyle("font-weight: bold;color:#666699");

	}
	
	private void movementproductDisplay(Vector productLine )
	{
		topRow = prows.newRow();
		int lineno=(Integer) productLine.get(0);
		//lineno/=100;
		String line=String.valueOf(lineno);
		topRow.appendChild(new Label(line));
		String prod=String.valueOf(productLine.get(1));
		topRow.appendChild(new Label(prod));
		String loc=String.valueOf(productLine.get(2));
		topRow.appendChild(new Label(loc));
		String lot=String.valueOf(productLine.get(3));
		topRow.appendChild(new Label(lot));
		BigDecimal qqty=(BigDecimal) productLine.get(4);
		// qqty=qqty.setScale( BigDecimal.ROUND_HALF_UP);
		String qty=String.valueOf(qqty);
		topRow.appendChild(new Label(qty));

	}
	private void findMovement(){
	
		//createMainPanel();
		productList1=new ArrayList();
		m_SalesQtyList.clear();
		grpSelectProd.getChildren().clear();
		grpSelectProd1.getChildren().clear();
		if(prows!=null)
			prows.getChildren().clear();
		if(prows1!=null)
			prows1.getChildren().clear();
		if(topRow!=null)
			topRow.getChildren().clear();
		allProductPanel.getChildren().clear();
		allProductPanel1.getChildren().clear();
		allProductPanel.appendChild(productgrid);
		allProductPanel.setStyle("height:96%; width:96%;  position:absolute;  overflow:auto");
		grpSelectProd.appendChild(allProductPanel);
		shipMentPanel();
		enterDateList.clear();
		shiftList.clear();
		m_SelectList.clear();
		shipmentQtyList.clear();
		data.clear();
		productList.clear();
		productList1.clear();
		productdata=new ArrayList();
		productdata.clear();
		productList=getProductFormovement();
		boolean conf=false;
		
		for (int i = 0; i < productList.size(); i++)
		{
			conf=true;
			Vector productLine=(Vector)productList.get(i);
			System.out.println(productLine);
			movementproductDisplay(productLine);
			
		}	
		if(conf==false){
			
			FDialog.error(m_WindowNo, this, "Error", "No Drafted Movement Found ");
			barCodeSearch.setReadWrite(false);
			voidbtn.setEnabled(false);
			tooltiptextvoid="Enter movement Document number & Void Here.";
			voidbtn.setTooltiptext(tooltiptextvoid);
		}
		else{
			barCodeSearch.setReadWrite(true);
			voidbtn.setEnabled(true);
			tooltiptextvoid="Press Here to void Document No: "+documentno+" .";
			voidbtn.setTooltiptext(tooltiptextvoid);
			//Quantity
			
		}
		productQty.setReadWrite(false);
		
	}
		
	ArrayList data=new ArrayList();	
	String documentno="";
	public ArrayList getProductFormovement()
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		documentno =movementSearch.getValue();
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append("select ml.line,(p.value||'-'||p.name) as prod ,lo.value as locator,lot.name lot, ml.movementqty,ml.M_AttributeSetInstance_ID,ml.m_movementline_ID,p.m_product_ID,lo.m_locator_ID from m_movementline ml" +
				" JOIN m_movement m ON (m.m_movement_ID=ml.m_movement_ID) " +
				" JOIN m_locator lo ON (ml.m_locator_ID=lo.m_locator_ID)" +
				" JOIN m_product p ON (ml.m_product_ID=p.m_product_ID)" +
				" JOIN M_AttributeSetInstance a ON (ml.M_AttributeSetInstance_ID=a.M_AttributeSetInstance_ID)" +
				" JOIN m_lot lot ON (lot.m_lot_ID=a.m_lot_ID)" +
				" where ml.ad_org_ID=" +AD_Org_ID+
				" and m.isactive='Y' and m.AD_Client_ID= " +AD_Client_ID+
				" and m.docstatus='DR' and" +
				" m.documentno='" +documentno+
				"' order by line");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getString(2));
					line.add(rs.getString(3));
					line.add(rs.getString(4));
					line.add(rs.getBigDecimal(5));
					line.add(rs.getInt(6));
					line.add(0);
					line.add(rs.getInt(7));
					line.add(rs.getInt(8));
					line.add(rs.getInt(9));
					line.add(zero);
					System.out.println("movement Product----------------------"+line);
					data.add(line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
			return data;
		
	}

	Rows prows = productgrid.newRows();
	Rows prows1 = productgrid1.newRows();
	Row topRow = null;
	Row topRow1 = null;
	String tooltiptextvoid="Enter movement Document number & Void Here.";
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText("Request Confirm Date :");
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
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
		
		//dateField.addValueChangeListener(this);
		
		row1.appendChild(movementSearchLabel);
		row1.appendChild(movementSearch);
		
		String tooltiptext="Enter move Document number & Press Here.";
		srcbtn.setTooltiptext(tooltiptext);
		srcbtn.setStyle("height: 30px; width:50px; right:10px ");
		srcbtn.setImage(ThemeManager.getThemeResource("images/Find24.png"));
		row1.appendChild(srcbtn);
		srcbtn.setVisible(true); 
		srcbtn.addEventListener(Events.ON_CLICK, this);
		
		Label label = new Label();
		label = new Label("");
		row1.appendChild(label);
		row1 = rows.newRow();
		//Date
		row1.appendChild(dateLabel);
		row1.appendChild(dateField.getComponent());
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		//barCodeSearchLabel
		row1.appendChild(barCodeSearchLabel);
		row1.appendChild(barCodeSearch.getComponent());
		barCodeSearch.setReadWrite(false);
		tooltiptext="Scan barcode.";
		barCodeSearchLabel.setTooltiptext(tooltiptext);
		grpSelectionPanel.appendChild(selectionPanel);
		row1.appendChild(QtyLabel);
		productQty.setReadWrite(false);
		row1.appendChild(productQty.getComponent());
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
		
		grpSelectProd.setStyle("height:70%; width:46%;  position:absolute;  overflow:auto");
		this.appendChild(grpSelectProd);
		grpSelectProd1.setStyle("height:70%; width:46%; left:50%; position:absolute;  overflow:auto");
		this.appendChild(grpSelectProd1);
		voidbtn.setTooltiptext(tooltiptextvoid);
		voidbtn.setStyle("height: 33px; width:30px; right:1%; top:92.5%; position:absolute ");
		voidbtn.setImage("/images/Delete24.png");
		voidbtn.setVisible(true); 
		voidbtn.setEnabled(false);
		voidbtn.addEventListener(Events.ON_CLICK, this);
		this.appendChild(voidbtn);
		
		confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:92.5%; overflow:auto");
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
		grpSelectProd1.getChildren().clear();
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
			//confirmPanel.setEnabled("Ok", true);
				cmd_deletemoveline(source);
			
		}	//	JCheckBox or JRadioButton

		//	OK
		else if (source == srcbtn)
		{
			findMovement();
		}
		else if (source == voidbtn)
		{
			 if(getmovement_ID()==0){
					FDialog.error(m_WindowNo, this, "Error", "Document ID not found.");
				}
			 else{
				 boolean ask=FDialog.ask(m_WindowNo, this, "Confirm void. Document no: "+documentno);
					if(ask)
					{	
						voidMovement();
				
					}
			 }
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(productList1.size()!=0)
				movement__isCheck();	
			else{
				FDialog.error(m_WindowNo, this, "Error", "No record has been found.");
			}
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
	int p_M_PriceList_ID=0;
	
	private Boolean check_avala_product(int m_pro_ID,BigDecimal qty,int loc_id,int M_AttributeSetInst_ID){
		
		//MProduct bproduct=new MProduct(Env.getCtx(),m_product,null);
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		Boolean is_Ok=false;
		sql = new StringBuffer("");
	//	sql.append("SELECT coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end) ,0)  AS QtyAvailable "
		sql.append("SELECT coalesce(sum(case when s.qtyonhand is null then 0 else s.qtyonhand  end) ,0)  AS QtyAvailable "
					+"FROM  m_warehouse w "
					+"JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "
					+"JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID) "
					+"WHERE w.AD_Org_ID="  +AD_Org_ID
					+" AND w.AD_Client_ID=" + AD_Client_ID
					+" AND s.M_AttributeSetInstance_ID =" +M_AttributeSetInst_ID
					+" AND s.M_Product_ID =" +m_pro_ID
					+" AND l.m_locator_id="+loc_id 
					+"and s.M_AttributeSetInstance_ID !=0"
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
					cQty=rs.getBigDecimal(1);
					if((cQty.compareTo(Env.ZERO)==1)||(cQty.compareTo(qty)>-1)){
						is_Ok=true;
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//return cQty;
	
		
		return is_Ok;
		
	}
	private void movement__isCheck() {
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, this, "Error", isPeriodOpen);
			isEntered=false;
			return ;
		}

		if(getmovement_ID()==0){
			FDialog.error(m_WindowNo, this, "Error", "Document ID not found.");
			isEntered=false;
			return ;
		}
		
		if(productList1.size()!=0){
			
			for(int i=0;i<productList1.size();i++){
				Vector ProductLine=(Vector)productList1.get(i);
				MProduct bproductl=new MProduct(Env.getCtx(),(Integer)(ProductLine.get(1)),null);
				boolean isavl=check_avala_product((Integer)(ProductLine.get(1)),(BigDecimal)(ProductLine.get(3)),(Integer)(ProductLine.get(5)),(Integer)(ProductLine.get(4)));
				if(isavl==false){
					MProduct bproduct=new MProduct(Env.getCtx(),(Integer)(ProductLine.get(1)),null);
					FDialog.error(m_WindowNo, this, "Error", "Not sufficient Product in Inventory. <br> Product Name: "+bproduct);
					return;
				}
			}
		}
		
		if(productList1.size()!=0){
			System.out.println("");
			documentno =movementSearch.getValue();
			BigDecimal totalQty=Env.ZERO;
			String givenProductList_msg="<br><b><font size=2>Confirm Request Qty.</font></b><br><table border='1'>" +
					"<tr BGCOLOR='#FFFF00'><td><font size=1> "+"Document No:"+"</font></td><td colspan=2><font size=1>"+documentno+"</font></td></tr>" +
					"<tr tr BGCOLOR='#87AFC7'><td><font size=1>Product Code</font></td><td><font size=1>ProductName</font></td><td><font size=1>Qty</font></td></tr>";
			try 
			{
			for(int i=0;i<productList1.size();i++)
			{
				Vector ProductLine=(Vector)productList1.get(i);
				String string=String.valueOf(ProductLine.get(2));
				String[] parts = string.split("-");
				String part1 = parts[0]; 
				String part2 = parts[1];
				totalQty=totalQty.add((BigDecimal)(ProductLine.get(3)));
				givenProductList_msg=givenProductList_msg+"<tr><td><font size=-2>"+part1+"</font></td><td><font size=-2>"+part2+"</font></td><td><font size=-2>"+ProductLine.get(3)+"</font></td></tr>";
			}
			givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=-1>Total:</font></td><td><font size=-1>"+totalQty+"</font></td></tr>";
			givenProductList_msg=givenProductList_msg+"</table>";
		}
			catch (Exception e11) 
			{
				e11.printStackTrace();
				System.out.println("e11"+e11.getMessage());
			}
			
			if(totalQty.compareTo(Env.ZERO)!=1){
				FDialog.error(m_WindowNo, this, "Error", "Total Qty zero not allow .");
				return;
			}
			
			boolean ask=FDialog.ask(m_WindowNo, this, givenProductList_msg);
			if(ask)
			{	
				complete_movelent();
		
			}
		} 
	}

	
	/*
	 * 
	 */
	int getmovement_ID=0;
	private int getmovement_ID(){

		getmovement_ID=0;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append(
				"select m_movement_ID from  m_movement where documentno='"+documentno+
				"'");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				getmovement_ID=rs.getInt(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		

		return getmovement_ID;
	
	}
	
	private void complete_movelent(){

		try
		{
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen);
				isEntered=false;
				return ;
		}
			
			if(productList1.size()!=0){
				
				for(int i=0;i<productList1.size();i++){
					Vector ProductLine=(Vector)productList1.get(i);
					MProduct bproductl=new MProduct(Env.getCtx(),(Integer)(ProductLine.get(1)),null);
					boolean isavl=check_avala_product((Integer)(ProductLine.get(1)),(BigDecimal)(ProductLine.get(3)),(Integer)(ProductLine.get(5)),(Integer)(ProductLine.get(4)));
					if(isavl==false){
						MProduct bproduct=new MProduct(Env.getCtx(),m_productList.get(i),null);
						FDialog.error(m_WindowNo, this, "Error", "Not sufficient Product in Inventory. <br> Product Name: "+bproduct);
						return;
					}
				}
			}
			//  Organization
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			
			 for(int i=0;i<productList.size();i++)
			 {
				 Vector ProductLine=(Vector)productList.get(i);
				 boolean isfound=false;
				 for(int j=0;j<productList1.size();j++){
					 Vector ProductLine1=(Vector)productList1.get(j);
					 int line1=(Integer)(ProductLine.get(0));
					 int line2=(Integer)(ProductLine1.get(0));
					 if(line1==line2){
						 isfound=true;
						//ProductLine.set(10,Env.ONE);
						 ProductLine.set(10, (BigDecimal)(ProductLine.get(4)));
						 ProductLine.set(4, (BigDecimal)(ProductLine1.get(3)));
						 ProductLine.set(6, 1);
						 productList.set(i, ProductLine);
					 }
				 }
			 }
			 if(getmovement_ID()==0){
					FDialog.error(m_WindowNo, this, "Error", "Document ID not found.");
					isEntered=false;
					return ;
				}
			//===============================Save=============================
			Savepoint sp1=null;
			MMovement mMovement =null;
			boolean isProcessed=false;
			boolean isMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			int C_DocType_ID=0;
			int M_Movement_ID=0;
			int mMovementLine_LineNo=0;
			boolean isCommit=true;
			try{
				trx=null;
				trx = Trx.get(Trx.createTrxName(trxName), true);
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1");
				if(trx.isActive())
			     {
					set_TrxName(trx.getTrxName());
					mMovement = new MMovement (Env.getCtx(), getmovement_ID,get_TrxName());
					mMovement.setMovementDate(DateTrx);
					Boolean isSaveMO=mMovement.save();
					if(!isSaveMO)
					{
						isCommit=false;
					}
					else
					{
						isMovementCreated=true;
					}
					//==============---------------------------=====================================
					if(isCommit!=false)
					for(int i=0;i<productList.size() && isCommit!=false;i++)
					 {
						 Vector ProductLn=(Vector)productList.get(i);
						 int prd_id=(Integer) ProductLn.get(8);
						 int isDelete=(Integer) ProductLn.get(6);
						 int lineid=(Integer) ProductLn.get(7);
						 int loct=(Integer) ProductLn.get(9);
						 int productAttributeSetInstance_id=(Integer) ProductLn.get(5);
						 BigDecimal lineqty=(BigDecimal) ProductLn.get(4);
						 BigDecimal lineqtypre=(BigDecimal) ProductLn.get(10);
						 if(isDelete==0){
							 release_M_Storage_reserveQty(prd_id,loct,productAttributeSetInstance_id,lineqty);
						 }
						 else{
							 release_M_Storage_reserveQty(prd_id,loct,productAttributeSetInstance_id,lineqtypre);
						 }
						 if(isDelete==0){
							 	MMovementLine mMovementLine=null;	
								mMovementLine=new MMovementLine(Env.getCtx(), lineid,get_TrxName());
								mMovementLine.delete(true);
								boolean isSavemMovementLine=mMovementLine.save();
						 }
						 else{
						 	MMovementLine mMovementLine=null;	
							mMovementLine=new MMovementLine(Env.getCtx(), lineid,get_TrxName());
							mMovementLine.setMovementQty(lineqty);
							boolean isSavemMovementLine=mMovementLine.save();
							if(!isSavemMovementLine)
							{	isMovementCreated=false;
								isCommit=false;
							}
						 }
					 }
					if( isMovementCreated==true && isCommit!=false)
					{
						mMovement.setDocAction(mMovement.DOCACTION_Complete);
						isProcessed=true;
						isProcessed=mMovement.processIt(mMovement.DOCACTION_Complete);
						//all process
						if(!mMovement.save() || isProcessed!=true)
						{
							isProcessed=false;
							isCommit=false;
							info=info+"\n<font color=red size=3>Error : movement :"+documentno+ "(Line Not Saved) Not Completed.\n"+"" +
							"The reason May be:"+Msg.translate(ctx,mMovement.getProcessMsg())+"\n Please Contact System Admin\n";
						}
					}
					if(isCommit!=false){
						trx.getConnection().commit();
					}
					else
					{
						isCommit=false;
						System.out.println("Error");
						isSave=false;
						isProcessed=false;
						try
						{
							trx.getConnection().rollback(sp1);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
						//FDialog.error(m_WindowNo, this, "Error","Document Not Saved. Please try again"+info);
					}
			     }
				else
				{ // Transaction is not active
					isCommit=false;
					System.out.println("Transaction has rollbacked");
					info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
					isSave = false;
					info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";
				}
			  }//try
				catch (Exception e)
			   {
					isCommit=false;
					isMovementCreated=false;
				    System.out.println("Internal Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					isSave=false;
					isProcessed=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						trx.getConnection().rollback(sp1);
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(isCommit==false){
					   FDialog.error(m_WindowNo, this, "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   FDialog.info(m_WindowNo, this, "Save", "Request completed successfully.<br> Document NO: "+documentno);
					   SessionManager.getAppDesktop().closeActiveWindow();
					   
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	
		
	}
	
	private void voidMovement(){

		try
		{
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			String isPeriodOpen=isPeriodOpen();
			//  Organization
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 if(getmovement_ID()==0){
					FDialog.error(m_WindowNo, this, "Error", "Document ID not found.");
					isEntered=false;
					return ;
				}
			 if(productList.size()==0){
					FDialog.error(m_WindowNo, this, "Error", "No line found.");
					isEntered=false;
					return ;
				}
			 
			//===============================Save=============================
			Savepoint sp1=null;
			MMovement mMovement =null;
			boolean isProcessed=false;
			boolean isMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			int C_DocType_ID=0;
			int M_Movement_ID=0;
			int mMovementLine_LineNo=0;
			try{
				trx=null;
		      	trx = Trx.get(Trx.createTrxName(trxName), true);
		      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
		      	trx.getConnection().setAutoCommit(false);
		      	sp1=trx.setSavepoint("sp1");
				
				if(trx.isActive())
			     {	
					set_TrxName(trx.getTrxName());
					mMovement = new MMovement (Env.getCtx(), getmovement_ID,get_TrxName());
					mMovement.setMovementDate(DateTrx);
					
					Boolean isSaveMO=mMovement.save();

					if(!isSaveMO)
					{
						System.out.println("Movement not saved");
					}
					else
					{
						isMovementCreated=true;

					}
					
					//==============---------------------------=====================================
					if(isMovementCreated==true)
					for(int i=0;i<productList.size();i++)
					 {
						 Vector ProductLn=(Vector)productList.get(i);
						 int prd_id=(Integer) ProductLn.get(8);
						 int isDelete=(Integer) ProductLn.get(6);
						 int lineid=(Integer) ProductLn.get(7);
						 int loct=(Integer) ProductLn.get(9);
						 int productAttributeSetInstance_id=(Integer) ProductLn.get(5);
						 BigDecimal lineqty=(BigDecimal) ProductLn.get(4);
						 release_M_Storage_reserveQty(prd_id,loct,productAttributeSetInstance_id,lineqty);
					 }
					if( isMovementCreated==true)
					{
							mMovement.setDocAction(mMovement.DOCACTION_Void);
							isProcessed=true;
							isProcessed=mMovement.processIt(mMovement.DOCACTION_Void);
							//all process
							if(!mMovement.save()|| isProcessed!=true)
							{	isProcessed=false;
								System.out.println("SO Line not saved");
								info=info+"\n<font color=red size=3>Error : movement :"+documentno+ "(Line Not Saved) Not Completed.\n"+"" +
								"The reason May be:"+Msg.translate(ctx,mMovement.getProcessMsg())+"\n Please Contact System Admin\n";
							}
							else{
								trx.getConnection().commit();
							}		
					}
					else
					{
						try
						{
							trx.getConnection().rollback(sp1);
							System.out.println("Error");
							isSave=false;
							FDialog.error(m_WindowNo, this, "Error","Movement not saved when Voided."+info);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
			     }
			  }//try
				catch (Exception e)
			   {
					isMovementCreated=false;
				    System.out.println("Internal Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					isSave=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						trx.getConnection().rollback(sp1);
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(isProcessed==false){
					   FDialog.error(m_WindowNo, this, "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   FDialog.info(m_WindowNo, this, "Save", "Request void successfully.<br> Document NO: "+documentno);
					   SessionManager.getAppDesktop().closeActiveWindow();
					   
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	
		
	
	}
	
	/**
	 * release M_Storage() reserved Qty
	 */
	private void release_M_Storage_reserveQty(int m_pro_ID,int locat,int attribute_ID,BigDecimal linqty){
		
		//MProduct bproduct=new MProduct(Env.getCtx(),m_product,null);
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		/*StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("select qtyreserved from M_StorageOnhand where " +
					" m_product_id=" +m_pro_ID+
					" and ad_client_id=" +AD_Client_ID+
					" and m_locator_id=" +locat+
					" and m_attributesetinstance_id="+attribute_ID
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
			}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//return cQty;
	
		BigDecimal updateqTY=Env.ZERO;
		updateqTY=cQty.subtract(linqty);
		if(updateqTY.compareTo(Env.ZERO)==-1){
			 updateqTY=Env.ZERO;
		 }
		String sql1="update M_StorageOnhand set qtyreserved="+updateqTY+
					" where m_product_id="+m_pro_ID+
					" and ad_client_id=" +AD_Client_ID+
					" and m_locator_id=" +locat+
					" and m_attributesetinstance_id="+attribute_ID;

		int no = DB.executeUpdate(sql1, get_TrxName());
		
		//return cQty;
		*/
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

		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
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
	
	private void cmd_deletemoveline (Object source){
		

		for (int i = 0; i < m_SelectList.size(); i++)
		{
			if (source == m_SelectList.get(i))
			{
				Vector productLie1=(Vector)productdata.get(i);
				String discount_msg="<b><font size=3>Confirm to Delete Product .</font></b>";
				boolean ask=FDialog.ask(m_WindowNo, this, discount_msg);
				if(ask){
					productdata.remove(i);
					m_SelectList.remove(i);
				}

				grpSelectProd1.getChildren().clear();
				if(prows1!=null)
					prows1.getChildren().clear();
				if(topRow1!=null)
					topRow1.getChildren().clear();
				allProductPanel1.getChildren().clear();
				grpSelectProd1.appendChild(allProductPanel1);
				allProductPanel1.appendChild(productgrid1);
				//allProductPanel1.setStyle("height:90%; width:90%; position:absolute;  overflow:auto");
				allProductPanel1.setStyle("height:96%; width:96%;  position:absolute;  overflow:auto");
				if(productList1.size()!=0)
					moveDisplayPanel();
				//enterDateList.clear();
				m_SelectList.clear();
				
				for (int ii = 0; ii < productList1.size(); ii++)
				{
					Vector productLine1=(Vector)productList1.get(ii);
					productDisplay(productLine1);
				}	
				return;

			}
		}
		
	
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

	/*
	 * 
	 * getProduct
	 */
	int M_Product_ID=0;
	String pname="";
	int line_No=0;
	int m_locator_id=0;
	private void getProduct(int barcode){
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		M_Product_ID=0;
		pname="";
		line_No=0;
		m_locator_id=0;
		sql = new StringBuffer("");
		sql.append("select ml.m_product_ID,ml.line,(p.value||'-'||p.name) as prod ,ml.m_locator_id from m_movementline ml" +
				" JOIN m_movement m ON (m.m_movement_ID=ml.m_movement_ID) " +
				" JOIN m_locator lo ON (ml.m_locator_ID=lo.m_locator_ID)" +
				" JOIN m_product p ON (ml.m_product_ID=p.m_product_ID)" +
				" JOIN M_AttributeSetInstance a ON (ml.M_AttributeSetInstance_ID=a.M_AttributeSetInstance_ID)" +
				" JOIN m_lot lot ON (lot.m_lot_ID=a.m_lot_ID)" +
				" where ml.ad_org_ID=" +AD_Org_ID+
				" and m.isactive='Y' and m.AD_Client_ID= " +AD_Client_ID+
				" and m.docstatus='DR' and" +
				" m.documentno='" +documentno+
				"' and ml.m_attributesetinstance_ID="+barcode+
				" order by line");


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
					line_No=rs.getInt(2);
					pname=rs.getString(3);
					m_locator_id=rs.getInt(4);
					productQty.setValue(0);
					productQty.setReadWrite(true);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	
		if(M_Product_ID==0){
			productQty.setReadWrite(false);
			voidbtn.setEnabled(false);
			FDialog.error(m_WindowNo, this, "Error", "Product not found for this barcode. <br>");
			barCodeSearch.setValue(null);
		}
	
		
	}
	/*
	 * 
	 * 
	 */
	ArrayList productdata=new ArrayList();
	public ArrayList addProductinLine()
	{
		Vector<Object> line = new Vector<Object>();
		BigDecimal preQty=Env.ZERO;
		int sizelist=productdata.size();
		
		for (int i = 0; i < productdata.size(); i++)
		{
			Vector productLine1=(Vector)productList1.get(i);
			
			if((Integer) (productLine1.get(4))==getBarcode_Num){
				System.out.println(productLine1.get(4));
				preQty=(BigDecimal) productLine1.get(3);
				//productdata.remove(i);
				//sizelist=i;
			}
		}
		
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine1=(Vector)productList.get(i);
			
			if((Integer) (productLine1.get(5))==getBarcode_Num){
				BigDecimal tot=prodenterQty.add(preQty);
				BigDecimal pamt=(BigDecimal) (productLine1.get(4));
				if(tot.compareTo(pamt)==1){
					FDialog.error(m_WindowNo, this, "Error", "Product Quantity must be equle or less then request quantity. <br>");
					return productdata;
				}
			}
		}
		for (int i = 0; i < productdata.size(); i++)
		{
			Vector productLine1=(Vector)productList1.get(i);
			
			if((Integer) (productLine1.get(4))==getBarcode_Num){
				productdata.remove(i);
				sizelist=i;
			}
		}
		
		line.add(line_No);
		line.add(M_Product_ID);
		line.add(pname);
		line.add(prodenterQty.add(preQty));
		line.add(getBarcode_Num);
		line.add(m_locator_id);
		
		System.out.println("Display Product----------------------"+line);
		productdata.add(sizelist,line);

		return productdata;
		
	}

	/*
	 * 
	 * 
	 */
	private void moveDisplayPanel (){
		CNL.setValue("Delete");
		PVALUE.setValue("Product Name");
		ODRQTY.setValue("Quantity");
	    //pRODUCT lINE WITH All Information
       
		//topRow = new Row();
		topRow1 = prows1.newRow();
	    topRow1.appendChild(CNL);
	    CNL.setStyle("font-weight: bold;color:#666699");
        topRow1.appendChild(PVALUE);
        PVALUE.setStyle("font-weight: bold;color:#666699");
        topRow1.appendChild(ODRQTY);
        ODRQTY.setStyle("font-weight: bold;color:#666699");
   
	}
	/*
	 * 
	 * 
	 */
	private void productDisplay(Vector productLine )
	{
		topRow = prows1.newRow();
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_SelectList.add(cb);
		topRow.appendChild(cb);		
		String pname=String.valueOf(productLine.get(2));
		topRow.appendChild(new Label(pname));
		String qty=String.valueOf(productLine.get(3));
		topRow.appendChild(new Label(qty));

	}
	
	/*
	 * 
	 * Display Product
	 */
	private void displayProduct(){
		
		//createMainPanel();
		grpSelectProd1.getChildren().clear();
		if(prows1!=null){
			prows1.getChildren().clear();
		}
		if(topRow1!=null)
			topRow1.getChildren().clear();
		allProductPanel1.getChildren().clear();
		grpSelectProd1.appendChild(allProductPanel1);
		allProductPanel1.appendChild(productgrid1);
		//allProductPanel1.setStyle("height:90%; width:90%; position:absolute;  overflow:auto");
		allProductPanel1.setStyle("height:96%; width:96%;  position:absolute;  overflow:auto");
		moveDisplayPanel();
		//enterDateList.clear();
		m_SelectList.clear();
		productList1=addProductinLine();
		//allproduct.add(productList);
		for (int i = 0; i < productList1.size(); i++)
		{
			Vector productLine1=(Vector)productList1.get(i);
			productDisplay(productLine1);
		}	
	}
	
	private int getBarcode_Num=0;	
	BigDecimal prodenterQty=Env.ZERO;
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (value != null)
		{	
			if((""+name).equals("barCodeAmt"))
			{
				getBarcode_Num=0;
				try{
					getBarcode_Num=Integer.parseInt((""+value));
					getProduct(getBarcode_Num);
				}
				catch (Exception ex) {
					getBarcode_Num=0;
					barCodeSearch.setValue(null);
					productQty.setReadWrite(false);
					voidbtn.setEnabled(false);
					tooltiptextvoid="Enter movement Document number & Void Here.";
					FDialog.error(m_WindowNo, this, "Error", "Product not found for this barcode. <br>");
				}
				
			}
			if((""+name).equals("Qty"))
			{
				prodenterQty=new BigDecimal((""+value));
				if(prodenterQty.compareTo(Env.ZERO)==-1){
					FDialog.error(m_WindowNo, this, "Error", "Negetive or Zero Quantity is not allow. <br>");
				}
				else{
					displayProduct();
					barCodeSearch.setValue(null);
					productQty.setReadWrite(false);
				}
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
	
	private String isPeriodOpen() //throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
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
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	private String			m_trxName = null;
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

	
	
	

}