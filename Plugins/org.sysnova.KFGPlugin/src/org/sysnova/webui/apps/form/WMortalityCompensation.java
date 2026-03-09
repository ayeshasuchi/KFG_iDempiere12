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
 * @work- This form use to shipment full / partial for Feed				*	
 * 		  																*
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
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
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
import org.sysnova.webui.factory.MortalityCompensation;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


/*
//unused packages

import org.compiere.process.InOutCreateInvoice;
import org.zkoss.zul.Caption;
import org.adempiere.webui.editor.WSearchEditor;
import org.zkoss.zhtml.Messagebox;
import org.zkoss.zk.ui.Component;
import org.compiere.print.ReportCtl;
import org.apache.ecs.xhtml.button;
import org.compiere.print.ReportEngine;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProductPricing;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MOrgInfo;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MCost;
*/
public class WMortalityCompensation extends MortalityCompensation implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WMortalityCompensation.class);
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
	private Listbox wareHouseField = new Listbox();
	private WNumberEditor Qtyenter = new WNumberEditor();
	private WNumberEditor percent = new WNumberEditor();
	private WNumberEditor totalprice = new WNumberEditor();
	private WNumberEditor productQty = new WNumberEditor();
	private Label QtyLabel = new Label("Qty:");
	private Label barCodeSearchLabel = new Label("BarCode:");
	private Label movementSearchLabel = new Label("Shipment Doc No:");
	
	private Label locatorLabel = new Label("Locator");
	private Label wareHouseLabel = new Label("WareHouse");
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
	private Groupbox bpPanel = new Groupbox();
	private Button newOrder = new Button();
	private Button shipment = new Button("Shipment");
	private int AD_Org_ID=0;
	private int m_Movement_ID=0;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	//String trxName=Trx.createTrxName("KAgntSl5");
	String trxName=Trx.createTrxName("WmortCompensation");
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
	ArrayList totalqty =new ArrayList();
	ArrayList attributeset =new ArrayList();
	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	private Label shipdateLabel = new Label();
	private Label bpLabel = new Label("Business Partner :");
	private Label bpLabelname = new Label("");
	private Label orderLabel = new Label("Sales Order:");
	private Label orderLabelname = new Label("");
	private Label dd1Label = new Label("");
	private Label dd2Label = new Label("");
	private Button srcbtn = new Button();
	private Button voidbtn = new Button("Void");
	private WDateEditor shipmentdate = new WDateEditor();
	private WDateEditor dateField = new WDateEditor();
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="Sysnova @ Rifat 24 Nov 2015"; 
	int AD_Client_ID=0;
	int orgID=0; 
	boolean isEntered=false;
	int m_C_BPartner_ID=0;
	private String description;
	private Textbox textboxdescription = new Textbox();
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
	public WMortalityCompensation()
	{
		log.info("");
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
				AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
				int AD_OrgType_ID=AD_OrgType_ID();
				if(AD_OrgType_ID!=1000005){
					String sms="This Form aplicable for Sales Office only, <br> Please Login with Sales Office Organization"; 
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
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	/*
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
				AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
				int AD_OrgType_ID=AD_OrgType_ID();
				if(AD_OrgType_ID!=1000005){
					String sms="This Form aplicable for Sales Office only, <br> Please Login with Sales Office Organization"; 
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
	}*/	//	init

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
		//dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		//Doc num
	//	int AD_Column_ID =3590;
	//	MLookup lookuporder = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
	//	movementSearch = new WSearchEditor("M_Movement_ID", true, false, true, lookuporder);
	//	movementSearch.addValueChangeListener(this);
		
		//movementSearch = new WNumberEditor ("M_Movement_ID", false, false, true, DisplayType.ID, "tyry");
		//movementSearch.addValueChangeListener(this);
		
		
		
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
	private Label Sel = new Label();
	private Label PVALUE = new Label();
	private Label doclabel = new Label();
	private Label ODRQTY = new Label();
	private Label locatLabel = new Label();
	private Label CNL = new Label();
	private Label lotLabel = new Label();
	private Label lineamt = new Label();
	private Label shihtLabel = new Label();
	private Label totalLabel = new Label();
	private Label percentaceLabel = new Label();
	private Label lineLabel = new Label();
	private Label linetotLabel = new Label();
	

	
	private void shipMentPanel (){

		Sel.setValue("Select Line");
		PVALUE.setValue("Product");
		SN.setValue("Shipment Qty");
		ODRQTY.setValue("Price(Per Unit)");
		lotLabel.setValue("Compensation Qty");
		lineamt.setValue(" Compensation Price");
		totalLabel.setValue(" Total Compensation");
		percentaceLabel.setValue(" Percentage (%)");
		lineLabel.setValue("Line No");
		linetotLabel.setValue("Line Total");
		
		
	    //pRODUCT lINE WITH All Information
       
		//topRow = new Row();
		topRow = prows.newRow();
		
		
		
		
        topRow.appendCellChild(Sel,1);
        topRow.appendCellChild(lineLabel,1);
		lineLabel.setStyle("font-weight: bold;color:#666699");
       // Sel.setStyle("font-weight: bold;color:#666699");
       // topRow.appendChild(SN);
        Sel.setStyle("font-weight: bold;color:#666699");
        SN.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(PVALUE,1);
        PVALUE.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(SN,1);
        SN.setStyle("font-weight: bold;color:#666699");
        topRow.appendCellChild(ODRQTY,1);
        ODRQTY.setStyle("font-weight: bold;color:#666699");
      //  topRow.appendCellChild(ODRQTY,1);
     //   ODRQTY.setStyle("font-weight: bold;color:#666699");
        
        topRow.appendCellChild(linetotLabel,1);
        linetotLabel.setStyle("font-weight: bold;color:#666699");
        
        topRow.appendCellChild(lotLabel,1);
        lotLabel.setStyle("font-weight: bold;color:#666699");
        
        topRow.appendCellChild(percentaceLabel,1);
        percentaceLabel.setStyle("font-weight: bold;color:#666699");
        
        topRow.appendCellChild(totalLabel,1);
        totalLabel.setStyle("font-weight: bold;color:#666699");


	}
	private ArrayList m_selectionList = new ArrayList();
	Checkbox cb = new Checkbox();
	private ArrayList numberBox = new ArrayList();
	private ArrayList numbertotalBox = new ArrayList();
	private ArrayList percentBox = new ArrayList();
	private void movementproductDisplay(Vector productLine,int i )
	{
		topRow = prows.newRow();
		
		boolean selected = true;
		String title = "";
		cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		topRow.appendCellChild(cb,1);
		
		topRow.appendCellChild(new Label(""+(i+1)),1);
		//int lineno=(Integer) productLine.get(0);
		//lineno/=100;

		String prod=String.valueOf(productLine.get(0));
		topRow.appendCellChild(new Label(prod),1);
		
		BigDecimal qqty=(BigDecimal) productLine.get(2);
		//qqty=qqty.setScale( BigDecimal.ROUND_HALF_UP);
		String qty=String.valueOf(qqty);
		topRow.appendCellChild(new Label(qty),1);
		
		BigDecimal dqty=(BigDecimal) productLine.get(3);
		//dqty=dqty.setScale( BigDecimal.ROUND_HALF_UP);
		String dqtyy=String.valueOf(dqty);
		topRow.appendCellChild(new Label(dqtyy),1);
		topRow.appendCellChild(new Label(""+dqty.multiply(qqty)),1);
		
		Qtyenter = new WNumberEditor ("Qtyenter", false, false, true, DisplayType.Quantity, "");
		Qtyenter.addValueChangeListener(this);
		Qtyenter.setValue("0");
		numberBox.add(Qtyenter);
		Qtyenter.setReadWrite(false);
		topRow.appendCellChild(Qtyenter.getComponent(),1);
		
		percent = new WNumberEditor ("percent", false, false, true, DisplayType.Quantity, "");
		percent.addValueChangeListener(this);
		percent.setValue("100");
		percentBox.add(percent);
		percent.setReadWrite(false);
		topRow.appendCellChild(percent.getComponent(),1);
		
		totalprice = new WNumberEditor ("totalprice", false, false, true, DisplayType.Quantity, "");
		totalprice.addValueChangeListener(this);
		totalprice.setValue("0");
		numbertotalBox.add(totalprice);
		totalprice.setReadWrite(false);
		topRow.appendCellChild(totalprice.getComponent(),1);
		

	}
	private void findSalesOrder(){
	
		//createMainPanel();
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
		allProductPanel.setStyle("height:98%; width:98%;  position:absolute;  overflow:auto");
		grpSelectProd.appendChild(allProductPanel);
		shipMentPanel();
		m_selectionList.clear();
		numberBox.clear();
		percentBox.clear();
		numbertotalBox.clear();
		enterDateList.clear();
		shiftList.clear();
		m_SelectList.clear();
		shipmentQtyList.clear();
		data.clear();
		productList.clear();
		productdata=new ArrayList();
		productdata.clear();
		dateField.setReadWrite(false);
		bpLabelname.setValue("");
		orderLabelname.setValue("");
		shipmentdate.setValue(null);
		dateField.setValue(null);
		if(movementSearch.getValue().length()<1){
			return;
		}
		productList=getProductForShipment();
		boolean conf=false;
		
		for (int i = 0; i < productList.size(); i++)
		{
			conf=true;
			Vector productLine=(Vector)productList.get(i);
			System.out.println(productLine);
			movementproductDisplay(productLine,i);
			
		}	
		if(conf==false){
			bpLabelname.setValue("");
			shipmentdate.setValue(null);
			dateField.setValue(null);
			int statusID=0; 
			FDialog.error(m_WindowNo, form, "Error", "No Completed Shipment Found For this Organization");
		}
		
	}
		
	ArrayList data=new ArrayList();	
	String documentno="";
	public ArrayList getProductForShipment()
	{

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		documentno =movementSearch.getValue();
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append(" Select (p.value||'-'||p.name) as prod ,p.m_product_ID,round(ml.movementqty,1),round(cl.priceactual,2)," +
				" bp.name,bp.c_bpartner_ID,(m.movementdate),c.documentno,c.c_order_ID,m_inoutline_ID from m_inoutline ml" +
				" JOIN m_Inout m ON (m.m_Inout_ID=ml.m_Inout_ID)" +
				" JOIN c_orderLine cl ON (cl.c_orderLine_ID=ml.c_orderLine_ID)" +
				" JOIN c_order c ON (c.c_order_ID=cl.c_order_ID)" +
				" JOIN m_product p ON (ml.m_product_ID=p.m_product_ID)" +
				" JOIN c_bpartner bp ON ( bp.c_bpartner_ID=m.c_bpartner_ID)" +
				" WHERE m.AD_Client_ID= "+AD_Client_ID +
				" and m.docstatus='CO' and m.issotrx='Y' " +
				" and m.documentno='" +documentno+
				"' and m.m_warehouse_ID="+loginWarHouse +
				" order by ml.m_Inoutline_ID");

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
					
					line.add(rs.getString(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));
					line.add(rs.getBigDecimal(4));
					line.add(rs.getString(5));
					line.add(rs.getInt(6));
					line.add(rs.getTimestamp(7));
					line.add(rs.getString(8));
					line.add(rs.getInt(9));
					line.add(rs.getInt(10));
					data.add(line);
					
					dateField.setReadWrite(true);
					shipmentdate.setValue(rs.getTimestamp(7));
					dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
					bpLabelname.setValue(rs.getString(5));
					orderLabelname.setValue(rs.getString(8));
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

	
	public int AD_OrgType_ID()
	{
		int AD_OrgType_ID=0;
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append("select AD_OrgType_ID from AD_OrgInfo" +
				" where AD_Org_ID="+AD_Org_ID);

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_OrgType_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
			return AD_OrgType_ID;
		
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
		shipdateLabel.setText("Compensation Date :");
		dateLabel.setText("Shipment Date :");
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout =new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		row1.appendCellChild(movementSearchLabel,1);
		row1.appendCellChild(movementSearch,1);
		movementSearch.setStyle("width:150px;Height:18px;font-weight: bold;color:Blue");
		movementSearch.addEventListener(Events.ON_CHANGE, this);
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),1);
		
		
		//wareHouse
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select=0;
		int wareHouseId=0;
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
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
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,1);

		row1 = rows.newRow();

	
		
		dateField.setReadWrite(false);
		row1.appendCellChild(shipdateLabel,1);
		row1.appendCellChild(dateField.getComponent(),1);
		
		row1.appendCellChild(bpLabel,1);
		row1.appendCellChild(bpLabelname,1);
		
		row1.appendCellChild(orderLabel,1);
		row1.appendCellChild(orderLabelname,1);
		
		
		row1 = rows.newRow();
		shipmentdate.setReadWrite(false);
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(shipmentdate.getComponent(),1);
		

		Grid parameterLayout2 = GridFactory.newGridLayout();
		parameterLayout2.setHeight("100%");
		parameterPanel.appendChild(parameterLayout2);
		
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		
		Label Desc =new Label();
		Desc.setValue("Description");
		Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		textboxdescription.setMultiline(true);
		row1.appendCellChild(textboxdescription,7);
		textboxdescription.setStyle("width:900px;left:0%");
		parameterLayout2.setVisible(true);

		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					+" ORDER BY Value";	//17 June 09
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getLocators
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
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private void createMainPanel ()
	{
		
		form.getChildren().clear();
		
		m_SelectList.clear();//
		m_productList.clear();
		
		grpSelectionPanel.setStyle("width:100%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);
		//form.setTooltiptext("www.sysnova.com");
		
		grpSelectProd.setStyle("height:63%; width:100%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		//grpSelectProd1.setStyle("height:70%; width:24%; left:74%; position:absolute;  overflow:auto");
		//bpPanel.setStyle(" width:28%;  position:absolute; right:1%; overflow:auto");
		//form.appendChild(bpPanel);
		
		//grptotalPanel.setStyle(" width:28%;  position:absolute; right:1%; overflow:auto");
		//form.appendChild(grptotalPanel);
		
		confirmPanel.setStyle("height:20%;width:90%;position:absolute; left:0%; top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
		//form.setBorder("normal");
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
		confirmPanel.setEnabled("Ok", true);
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
				cmd_selectLine(source);
			
		}	//	JCheckBox or JRadioButton

		//	OK
		else if (source == movementSearch)
		{
			findSalesOrder();
		}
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
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(productList.size()!=0)
				shipment_isCheck();	
			else{
				FDialog.error(m_WindowNo, form, "Error", "No record has been found.");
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
	HashMap  totMap=new HashMap ();
	private Boolean check_avala_product(int m_pro_ID,BigDecimal qty){
		
		
		//MProduct bproduct=new MProduct(Env.getCtx(),m_product,null);
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		Boolean is_Ok=false;
		//attributeset
		sql = new StringBuffer("");
	//	sql.append("SELECT coalesce(sum(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end) ,0)  AS QtyAvailable "
		sql.append( "SELECT " +
				"coalesce(sum( s.qtyonhand ) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID)" +
				" JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				//" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +loginWarHouse +
				" AND l.M_Locator_ID=" + M_Locator_ID +
				//" and asi.M_AttributeSetInstance_ID!=0"+
				//"  and s.qtyonhand!=0 "+
				" group by s.M_Product_ID " +
				" ");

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
						if(qty.compareTo(cQty)!=1)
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
	
	
	private Boolean product_AttributeIns_ID(int m_pro_ID,BigDecimal qty){

		attributeset.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sqlExt1="";
		documentno =movementSearch.getValue();
		BigDecimal zero=Env.ZERO;
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,s.M_AttributeSetInstance_ID, " +
				"coalesce(sum(s.qtyonhand ) ,0)  AS QtyAvailable  " +
				"FROM  m_warehouse w JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) JOIN M_StorageOnhand s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				//" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				"WHERE w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +loginWarHouse +
				" AND l.M_Locator_ID=" +M_Locator_ID +
				" and s.M_AttributeSetInstance_ID!=0"+
			//	" and asi.M_AttributeSetInstance_ID!=0"+
			//	"  and s.qtyonhand!=0 "+
				" group by s.M_Locator_ID,s.M_AttributeSetInstance_ID " +
				"order by s.M_AttributeSetInstance_ID");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if((rs.getBigDecimal(3)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));
			
					System.out.println("order Product----------------------"+line);
					attributeset.add(line);
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return true;
	
	}
	
	private void shipment_isCheck() {


		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			isEntered=false;
			return ;
		}

		try{
			if(textboxdescription.getValue().length()<1){
	
				FDialog.error(m_WindowNo, form, "Error", "Write Description for Compensation");
				return ;
			}
		}
		catch (Exception e) {
			FDialog.error(m_WindowNo, form, "Error", "Write Description for Compensation");
			return ;
		}
		Vector ProductLine1=(Vector)productList.get(0);
		String givenProductList_msg="";
		givenProductList_msg="<br><b><font size=2>Confirm Compensation Details." +
		"</font></b><br><table border='3'><br>" +
		"<tr BGCOLOR='#FFFF00'><td><font size=2> "+"Shipment Document No:"+"</font></td><td colspan=2><font size=2>"+documentno+"</font></td></tr>" +
		"<tr BGCOLOR='#FFFF00'><td><font size=2> "+"Business Partner :"+
		"</font></td><td colspan=2><font size=2>"+String.valueOf(ProductLine1.get(4))+"</font></td></tr>" ;
		//"<tr tr BGCOLOR='#87AFC7'><td><font size=1>Product Code</font></td><td><font size=1>ProductName</font></td><td><font size=1>Qty</font></td></tr>";

		
		givenProductList_msg = givenProductList_msg
		+ "</table><br>"
		+ "<table border='1'>"
		+ "<tr>"
		+ "<td BGCOLOR='#C0C0C0'><font size=3> Compensation Qty</font></td>"
		+ "<td BGCOLOR='#33ccff'><font size=3> Percentage (%)</font></td>"
		+ "<td BGCOLOR='#33FFCC'><font size=3> Total Compensation</font></td>"
		+ "</tr>";
		
		Boolean isSelect=false;
		for (int i = 0; i < productList.size(); i++)
		{
			Vector ProductLine=(Vector)productList.get(i);

			if (isSelectionSelected(m_selectionList.get(i))){
				
				isSelect=true;
				WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
				BigDecimal movemntqty = (BigDecimal) movQty.getValue();
				Vector productLine=(Vector)productList.get(i);
				String prod=String.valueOf(productLine.get(0));
				BigDecimal qqty=(BigDecimal) productLine.get(2);
				BigDecimal price=(BigDecimal) productLine.get(3);
				WNumberEditor percentValue = (WNumberEditor)percentBox.get(i);
				BigDecimal percent1 = (BigDecimal) percentValue.getValue();
				WNumberEditor numberTotal = (WNumberEditor)numbertotalBox.get(i);;
				BigDecimal numbertotal = (BigDecimal) numberTotal.getValue();
				
				if (movemntqty == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please give the Compensation quantity.<br> Line No: "+(i+1));
					return;
				}
				
				if (movemntqty.compareTo(Env.ONE)<0) {
					FDialog.info(m_WindowNo, form,
							"The product quantity should be grater than Zero.<br> Line No: "+(i+1));

					return;
				}
				if (movemntqty.compareTo(qqty)==1) {
					FDialog.info(m_WindowNo, form,
							"The product quantity should be less than/equal with Shipment Qty." +
							"<br> Line No: "+(i+1));
					return;
				}
				if (percent1 == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please give Percentage (%).<br> Line No: "+(i+1));
					return;
				}
				
				if (percent1.compareTo(Env.ONE)<0) {
					FDialog.info(m_WindowNo, form,
							"Percentage should be grater than Zero.<br> Line No: "+(i+1));

					return;
				}
				if (percent1.compareTo(Env.ONEHUNDRED)==1) {
					FDialog.info(m_WindowNo, form,
							"Percentage should be less than/equal with ONEHUNDRED." +
							"<br> Line No: "+(i+1));
					return;
				}
				
				
				
				if (numbertotal == null) {
					FDialog.error(m_WindowNo, form, "Error",
							"Please give  Total Compensation .<br> Line No: "+(i+1));
					return;
				}
				
				if (numbertotal.compareTo(Env.ONE)<0) {
					FDialog.info(m_WindowNo, form,
							"Total Compensation should be grater than Zero.<br> Line No: "+(i+1));

					return;
				}
				if (numbertotal.compareTo(qqty.multiply(price))==1) {
					FDialog.info(m_WindowNo, form,
							"Total Compensation should be less than/equal with Line Total." +
							"<br> Line No: "+(i+1));
					return;
				}
				
				givenProductList_msg = givenProductList_msg + "<tr>"+
				"<td BGCOLOR='#C0C0C0'><font size=2><center><b>"+movemntqty+"</center></b></font></td>"+
				"<td BGCOLOR='#33ccff'><font size=2><center><b>"+percent1+"</center></b></font></td> " +
				"<td BGCOLOR='#33FFCC'><font size=2><center><b>"+numbertotal+"</center></b></font></td>";

			}
		}

		if(!isSelect){
			FDialog.error(m_WindowNo, form, "Error","Select Atleast One Record");
			return;
		}
		givenProductList_msg = givenProductList_msg + "</table>";
		
		
		try {
			FDialog.ask(m_WindowNo, form,"", ""+givenProductList_msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							try 
							{
								complete_mInout();
							} 
							catch (Exception e) {
							// TODO: handle exception
							}
						}
						else{
							return;
						}
				}
			});
		} 
		catch (Exception e) {
			
		}

		/*
		boolean ask=FDialog.ask(m_WindowNo, form, givenProductList_msg);
		if(ask)
		{	
			complete_mInout();
	
		}*/
		
		
		
	}
	private String m_trxName = null;
	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	/**
	 * Get Trx
	 * 
	 * @return transaction
	 */
	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	
	String mInoutDocNo_str="";
		private void complete_mInout(){

			String isPeriodOpen = isPeriodOpen();
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>"+ isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered = false;
				return;
			}
			
			Timestamp DateTrx = (Timestamp) dateField.getValue();
			//Timestamp DateTrx1 = (Timestamp)confirmDateField.getValue();


			String msg="";
			MInvoice mInvoice=null;
			int minvoiceId=0;
			MOrder order=null;
			Savepoint sp1 = null;
			boolean iscommit=true;
			int M_Inout_ID=0;
			try {
				trx = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);
				trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
				trx.getConnection().setAutoCommit(false);
				sp1 = trx.setSavepoint("sp1");
				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
			
					

					Vector productLine=(Vector)productList.get(0);
					int mBPartner_ID = ((Integer)productLine.get(5)).intValue();
					int order_ID = ((Integer)productLine.get(8)).intValue();
					MOrder m_order=new MOrder(Env.getCtx(), order_ID, get_TrxName());	
					
					MBPartner mBPartner=new MBPartner(Env.getCtx(), mBPartner_ID, get_TrxName());	
					mInvoice=new MInvoice(Env.getCtx(), 0, get_TrxName());	
					mInvoice.setIsSOTrx(true);
					mInvoice.setDescription(textboxdescription.getValue()+" || Mortality Compansation For Shipment No ="+documentno+" ");
					mInvoice.setBPartner(mBPartner);
					//mInout.setDocAction(mInout.DOCACTION_Complete);
					mInvoice.setIsApproved(true);
					//mInout.setDeliveryRule(order.DELIVERYRULE_Availability);
					mInvoice.setC_Order_ID(order_ID);
					mInvoice.setSendEMail(false);
					
					mInvoice.setAD_Org_ID(AD_Org_ID);
					//mInvoice.setM_Warehouse_ID(m_order.getM_Warehouse_ID());
					mInvoice.setDateAcct(DateTrx);
					mInvoice.setDateAcct(DateTrx);
					mInvoice.setM_PriceList_ID(m_order.getM_PriceList_ID());
					//mInout.setMovementType("C-");
					mInvoice.setC_DocType_ID(1000004);//3.5+3.6 same AR Credit Memo
					mInvoice.setC_DocTypeTarget_ID(1000004);
					mInvoice.setProcessed(false);
					//mInvoice.setC_Activity_ID(1000005); //====== Broiler
					mInvoice.setC_Activity_ID(m_order.getC_Activity_ID());
					mInvoice.setDocStatus(mInvoice.DOCSTATUS_Drafted);
					mInvoice.setDocAction(mInvoice.DOCACTION_Complete);

					boolean isSaveSO=mInvoice.save();
					if(isSaveSO)
					{
						minvoiceId=mInvoice.get_ID();
					}
					else
					{
						iscommit=false;
						System.out.println("Invoice Not Saved .");
						//info=info+"\n<font color=red size=3>Error : Shipment :"+mInout.getDocumentNo()+" Not Saved.\n";
						
					}
				
					//System.out.println("mSalesOrderId::"+minoutId);
					
					if(minvoiceId >0 && (iscommit != false))
					{	
						int LineNo=10;
						int createdLine = 0;

						for (int i = 0; i < productList.size(); i++)
						{
							Vector ProductLine=(Vector)productList.get(i);

							if (isSelectionSelected(m_selectionList.get(i)))
							{
	
								Vector productLine1=(Vector)productList.get(i);
								int shipmentline_ID = ((Integer)productLine1.get(8)).intValue();
								
								WNumberEditor numberTotal = (WNumberEditor)numbertotalBox.get(i);;
								BigDecimal numbertotal = (BigDecimal) numberTotal.getValue();
								
								WNumberEditor percentValue = (WNumberEditor)percentBox.get(i);
								BigDecimal percent = (BigDecimal) percentValue.getValue();

								WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
								BigDecimal movemntqty = (BigDecimal) movQty.getValue();
								
								String prod=String.valueOf(productLine.get(0));
								BigDecimal qqty=(BigDecimal) productLine.get(2);
								BigDecimal price=(BigDecimal) productLine.get(3);
								
								BigDecimal priceNow=numbertotal.divide(movemntqty,10, BigDecimal.ROUND_HALF_UP);
								
								MInvoiceLine mInvoiceLine=null;
								boolean isSave_mInoutLineLine=false;
								mInvoiceLine=new MInvoiceLine(mInvoice);
								
								mInvoiceLine.setAD_Org_ID(AD_Org_ID);							
								mInvoiceLine.setC_Charge_ID(1000208);//Replacement/Damage for Chicks
								mInvoiceLine.setM_AttributeSetInstance_ID(0);
								mInvoiceLine.setQtyEntered(movemntqty);
								mInvoiceLine.setQtyInvoiced(movemntqty);
								mInvoiceLine.setLine(LineNo);
								mInvoiceLine.setPriceActual(priceNow);
								mInvoiceLine.setPriceEntered(priceNow);
								mInvoiceLine.setPriceLimit(priceNow);
								
								mInvoiceLine.setDescription("(System Set) Shipment Qty= "+qqty+", Price(Per Unit)= "+price
										+", Compensation Qty= "+movemntqty+",  Percentage= "+percent+" (%) " +
												", M_InOUtLine_ID="+shipmentline_ID);
								isSave_mInoutLineLine=mInvoiceLine.save();
								if(!isSave_mInoutLineLine)
								{
									iscommit=false;
									//info=info+"\n<font color=red size=3>Error : Shipment Line of :"+mInout.getDocumentNo()+" Not Saved.\n";
							
								}
								else
								{
									LineNo +=10;
									createdLine +=1;
								}
							}
						}
					
					}

					if(mInvoice.get_ID() >0 && iscommit)
					{
						if(iscommit)
						{
							mInvoice.setDocAction(mInvoice.DOCACTION_Complete);
							boolean isProcessed=false;
							isProcessed=mInvoice.processIt(mInvoice.DOCACTION_Complete);
							if(isProcessed){
								mInvoice.setDocStatus("CO");
								if (!mInvoice.save()){
									iscommit=false;
									info=info+"<br>"+"\n<font color=red size=3>Error : invoice Not Saved & Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mInvoice.getProcessMsg())+"\n Please Contact System Admin\n";
								}
								
							}
							else{
								iscommit=false;
								info=info+"<br>"+"\n<font color=red size=3>Error : Cannot Processed Invoice.\n"+
								"The reason May be:"+Msg.translate(ctx,mInvoice.getProcessMsg())+"\n Please Contact System Admin\n";
							}
						}
							
					}
				
							
					if (iscommit==true){ 
						trx.getConnection().commit();
						try {
							SessionManager.getAppDesktop().closeActiveWindow();
						} 
						catch (Exception e3) {
							System.out.println("Active Desktop closing exception e3:::"+ e3.getMessage());
						}
						String in="<font color=blue face=verdana>Document Saved. Invoice Document No= "+mInvoice.getDocumentNo()+"</font><br><font size=2 face=verdana>"+info+"</n>";
						//boolean ask1=FDialog.ask(m_WindowNo, form, in);
						FDialog.info(m_WindowNo, form, in);
						
					}
					else {

						try {
							trx.getConnection().rollback(sp1);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep"+ e1.getMessage());
						}
						System.out.println("Transaction has rollbacked");
						info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
						FDialog.error(m_WindowNo, form, info);
					}
				} 
				else 
				{ // Transaction is not active
					try 
					{
						trx.getConnection().rollback(sp1);
					} catch (Exception e1) {
						System.out.println("Excep111" + e1.getMessage());
					}
					System.out.println("Error :Transaction: " + get_TrxName()+ " is unable to Active.Please try again.");
					isSave = false;
					info = info + "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again.</font>";
				}
			} catch (Exception e) {

				isSave = false;
				System.out.println("Excep" + e.getMessage());

				if (sp1 != null) {
					System.out.println("Role backing ");
					try {
						trx.getConnection().rollback(sp1);
					} catch (Exception e1) {
						System.out.println("Excep111" + e1.getMessage());
					}
					FDialog.info(m_WindowNo, form, info);
					System.out.println("Role backed ");
					info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					// return;
				}
			} finally {
				if (trx != null)
					trx.close();
			}
		}
	/**
	 * release M_Storage() reserved Qty
	 */
	
	private void clearAll(){
		createMainPanel();
		enterDateList.clear();
		shiftList.clear();
		m_SelectList.clear();
		productList.clear();
		confirmPanel.setEnabled("Ok", true);
		movementSearch.setValue("");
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
	
	private void cmd_selectLine (Object source){
		

		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (source == m_selectionList.get(i))
			{
				boolean selected = isSelectionSelected(source);
				WNumberEditor movQty = (WNumberEditor)numberBox.get(i);
				movQty.setReadWrite(selected);
				
				WNumberEditor movQty1 = (WNumberEditor)numbertotalBox.get(i);
				movQty1.setReadWrite(selected);
				
				WNumberEditor percent = (WNumberEditor)percentBox.get(i);
				percent.setReadWrite(selected);
				
				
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
	/*
	 * 
	 * 
	 */
	ArrayList productdata=new ArrayList();

	/*
	 * 
	 * Display Product
	 */
	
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
			//Qtyenter percent totalprice
			if (name.equals("Qtyenter"))
			{

				if(value !=null)
				{
					BigDecimal qty=(BigDecimal)value;
					
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{

							WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
							BigDecimal movemntqty = (BigDecimal) movQty.getValue();
							Vector productLine=(Vector)productList.get(i);
							String prod=String.valueOf(productLine.get(0));
							BigDecimal qqty=(BigDecimal) productLine.get(2);
							BigDecimal price=(BigDecimal) productLine.get(3);
							
							if (movemntqty == null) {
								FDialog.error(m_WindowNo, form, "Error",
										"Please give the Compensation quantity.<br> Line No: "+(i+1));
								return;
							}
							
							if (movemntqty.compareTo(Env.ONE)<0) {
								FDialog.info(m_WindowNo, form,
										"The product quantity should be grater than Zero.<br> Line No: "+(i+1));

								return;
							}
							if (movemntqty.compareTo(qqty)==1) {
								FDialog.info(m_WindowNo, form,
										"The product quantity should be less than/equal with Shipment Qty." +
										"<br> Line No: "+(i+1));
								return;
							}
							
							WNumberEditor percentValue = (WNumberEditor)percentBox.get(i);
							BigDecimal percent = (BigDecimal) percentValue.getValue();
							percent=percent.multiply(new BigDecimal(".01"));

							
							WNumberEditor numberTotal = (WNumberEditor)numbertotalBox.get(i);;
							numberTotal.setValue(percent.multiply(movemntqty).multiply(price).setScale(2, 2));

							//return;
						}
					}
					
				}
			}
			//Qtyenter percent totalprice
			if (name.equals("percent"))
			{

				if(value !=null)
				{
					BigDecimal qty=(BigDecimal)value;
					
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							
							WNumberEditor percentValue = (WNumberEditor)percentBox.get(i);
							BigDecimal percent = (BigDecimal) percentValue.getValue();

							WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
							BigDecimal movemntqty = (BigDecimal) movQty.getValue();
							Vector productLine=(Vector)productList.get(i);
							String prod=String.valueOf(productLine.get(0));
							BigDecimal qqty=(BigDecimal) productLine.get(2);
							BigDecimal price=(BigDecimal) productLine.get(3);
							
							if (percent == null) {
								FDialog.error(m_WindowNo, form, "Error",
										"Please give Percentage (%).<br> Line No: "+(i+1));
								return;
							}
							
							if (percent.compareTo(Env.ONE)<0) {
								FDialog.info(m_WindowNo, form,
										"Percentage should be grater than Zero.<br> Line No: "+(i+1));

								return;
							}
							if (percent.compareTo(Env.ONEHUNDRED)==1) {
								FDialog.info(m_WindowNo, form,
										"Percentage should be less than/equal with ONEHUNDRED." +
										"<br> Line No: "+(i+1));
								return;
							}
							
							
							percent=percent.multiply(new BigDecimal(".01"));

							
							WNumberEditor numberTotal = (WNumberEditor)numbertotalBox.get(i);;
							numberTotal.setValue(percent.multiply(movemntqty).multiply(price).setScale(2, 2));

							//return;
						}
					}
					
				}
			}
			//Qtyenter percent totalprice
			if (name.equals("totalprice"))
			{

				if(value !=null)
				{
					BigDecimal qty=(BigDecimal)value;
					
					for (int i = 0; i < m_selectionList.size(); i++)
					{
						if (isSelectionSelected(m_selectionList.get(i)))
						{
							
							WNumberEditor numberTotal = (WNumberEditor)numbertotalBox.get(i);;
							BigDecimal numbertotal = (BigDecimal) numberTotal.getValue();
							
							WNumberEditor percentValue = (WNumberEditor)percentBox.get(i);
							BigDecimal percent = (BigDecimal) percentValue.getValue();

							WNumberEditor movQty = (WNumberEditor) numberBox.get(i);
							BigDecimal movemntqty = (BigDecimal) movQty.getValue();
							Vector productLine=(Vector)productList.get(i);
							String prod=String.valueOf(productLine.get(0));
							BigDecimal qqty=(BigDecimal) productLine.get(2);
							BigDecimal price=(BigDecimal) productLine.get(3);
							
							if (numbertotal == null) {
								FDialog.error(m_WindowNo, form, "Error",
										"Please give  Total Compensation .<br> Line No: "+(i+1));
								return;
							}
							
							if (numbertotal.compareTo(Env.ONE)<0) {
								FDialog.info(m_WindowNo, form,
										"Total Compensation should be grater than Zero.<br> Line No: "+(i+1));

								return;
							}
							if (numbertotal.compareTo(qqty.multiply(price))==1) {
								FDialog.info(m_WindowNo, form,
										"Total Compensation should be less than/equal with Line Total." +
										"<br> Line No: "+(i+1));
								return;
							}
							
							
							//percent=percent.multiply(new BigDecimal(".01"));

							percentValue.setValue((numbertotal.multiply(Env.ONEHUNDRED)).divide(movemntqty.multiply(price),10, BigDecimal.ROUND_HALF_UP).setScale(2, 2));

							//return;
						}
					}
					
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

	
	
	

}
