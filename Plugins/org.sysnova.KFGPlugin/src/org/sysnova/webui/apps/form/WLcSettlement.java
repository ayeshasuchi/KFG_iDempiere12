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
import java.util.Iterator;
import java.util.List;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;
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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.panel.StatusBarPanel;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
//import org.apache.ecs.xhtml.button;
import org.compiere.acct.DocLine;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.I_C_OrderLine;
import org.compiere.model.LandedCostForAvgCost;
import org.compiere.model.MAccount;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MBPartner;
import org.compiere.model.MCost;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MPriceListVersion;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProductPricing;
import org.compiere.model.MQuery;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MRole;
import org.compiere.model.MWarehouse;
import org.compiere.model.ProductCost;
import org.compiere.model.Query;
import org.sysnova.model.X_T_BOLsettlement;
import org.compiere.model.X_T_Inv;
import org.compiere.model.X_T_Lc;
import org.sysnova.model.X_T_LcProvision;
import org.sysnova.model.X_T_Lcsettlement;
import org.compiere.print.ReportCtl;
import org.compiere.print.ReportEngine;
import org.compiere.process.InOutCreateInvoice;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
//import org.jboss.remoting.samples.transporter.serialization.Order;
import org.sysnova.webui.factory.LcSettlement;
import org.zkoss.zhtml.Messagebox;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.zkoss.zul.Separator;

public class WLcSettlement extends LcSettlement implements IFormController, EventListener , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WLcSettlement.class);
	/**	List of all selectors		*/
	private ArrayList m_InvoiceList = new ArrayList();
	private ArrayList BOL_InvoiceList = new ArrayList();
	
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
	private Label blNoTestBoxLabel = new Label("Bill of lading No:");
	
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
	//private WSearchEditor blNoTestBox = null;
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
	String trxName="LCSET";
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
	ArrayList ProvisionelementList =new ArrayList();
	ArrayList productPFIInvList =new ArrayList();
	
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
	String versionNo="versionNo 1.0 (November 18, 2013)-Rifat";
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
	Textbox blNoTestBox = new Textbox();
	
	private Label costDistLbl = new Label("Cost Distribution");

	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	public WLcSettlement()
	{		//log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 createSelectionPanel();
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
		barCodeSearch = new WNumberEditor ("barCodeAmt", false, false, true, DisplayType.Quantity, "");
		barCodeSearch.addValueChangeListener(this);
		//Quantity
		productQty = new WNumberEditor("Qty", false, false, true, DisplayType.Quantity, "");
		productQty.addValueChangeListener(this);
		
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
		 
		 
		 setOrgID(AD_Org_ID);// 11 Aug 09
	}   //  dynParameter
	private Grid PFIproductgrid = new Grid();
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
	private Label nam = new Label();
	private Label totLabel = new Label();
	private Label ODRQTY1 = new Label();
	private Label totLabel1 = new Label();
	private Label dd1 = new Label();
	private Label provamt = new Label();
	
	private Label SN1 = new Label();
	private Label dd11 = new Label();
	private Label totLabel11 = new Label();
	private Label lotLabel1 = new Label();
	private Label ODRQTY11 = new Label();
	private Label totLabelp = new Label();
	
	private void invDispPanel (){
		Label iLabel = new Label("Invoice For Full Lc");
		iLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight: bold; font-size:13px; color:#000066");
		pfitopRow = pfiprows.newRow();
		pfitopRow.setStyle("background-color:#ecc6c6");
		//pfitopRow.appendChild(iLabel);
		int d=8+fullLcItem.size()+1;
		//pfitopRow.setSpans(""+d);
		pfitopRow.appendCellChild(iLabel,d-1);
		
        SN1.setValue("Invoice");
		dd11.setValue("Date");
		totLabel11.setValue("Partner");
		lotLabel1.setValue("Items / Lc Elements");
		ODRQTY11.setValue("Qty");
		totLabelp.setValue("Amount");
        pfitopRow = pfiprows.newRow();
        SN.setValue("Cost Distribution");//Distribution
        
        pfitopRow.appendCellChild(SN1,1);
        SN1.setStyle("font-weight: bold;color:#666699");
        pfitopRow.appendCellChild(dd11,1);
        dd11.setStyle("font-weight: bold;color:#666699");
        pfitopRow.appendCellChild(totLabel11,2);//Partner
        totLabel11.setStyle("font-weight: bold;color:#666699");
        pfitopRow.appendCellChild(lotLabel1,2);//"Items / Lc Elements"
        lotLabel1.setStyle("font-weight: bold;color:#666699");
        pfitopRow.appendCellChild(totLabelp,1);
        totLabelp.setStyle("font-weight: bold;color:#666699");
        pfitopRow.appendCellChild(SN,1);
        SN.setStyle("font-weight: bold;color:#666699");
        for (int i = 0; i < fullLcItem.size(); i++){
        	Vector productLine=(Vector)fullLcItem.get(i);
			String Qty=String.valueOf(productLine.get(1));
			int M_Product_ID=(Integer) productLine.get(0);
			MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
			String name=bproduct.getValue()+"-"+bproduct.getName();
			if(name.length()>10)
				name = name.substring(0,10);
			Label pnamelbl = new Label(name+" Qty:"+Qty);
			pnamelbl.setTooltiptext(bproduct.getName());
			pnamelbl.setStyle("font-weight: bold;color:#666699");
	        pfitopRow.appendCellChild(pnamelbl,1);
        }
        /*
        for (int i = 0; i < BillofLaddata.size(); i++){
			Vector productLine=(Vector)BillofLaddata.get(i);
			String Qty=String.valueOf(productLine.get(2));
			int M_Product_ID=(Integer) productLine.get(1);
			MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);
			String name=bproduct.getValue()+"-"+bproduct.getName();
			if(name.length()>10)
				name = name.substring(0,10);
			Label pnamelbl = new Label(name+" Qty:"+Qty);
			pnamelbl.setTooltiptext(bproduct.getName());
			pnamelbl.setStyle("font-weight: bold;color:#666699");
	        pfitopRow.appendChild(pnamelbl);
		}
		*/
	}
	Listbox costDistField = new Listbox();
	BigDecimal TotalLcintransit=Env.ZERO;
	String predocumentNo="";
	Label invLabel = new Label();
	private ArrayList ProductAmtBoxList = new ArrayList();
	private ArrayList costDistList = new ArrayList();
	private ArrayList provisionAmtBoxList = new ArrayList();
	private void FullLCProvisionDisplay(Vector productLine )
	{
		pfitopRow = pfiprows.newRow();
		pfitopRow.setStyle("background-color:#e6faff");
		String documentNo1=String.valueOf(productLine.get(0));
		String dateacct=String.valueOf(productLine.get(1));
		String bp=String.valueOf(productLine.get(4));
		invLabel = new Label(documentNo1);
		invLabel.addEventListener(Events.ON_CLICK, this);
		invLabel.setStyle("cursor: pointer; text-decoration: underline;color:#FF0000");
		if(!predocumentNo.equals(documentNo1)){
			pfitopRow.appendCellChild(invLabel,1);
			pfitopRow.appendCellChild(new Label(dateacct),1);
			pfitopRow.appendCellChild(new Label(bp),2);
			predocumentNo=documentNo1;
			
		}
		else{
			pfitopRow.appendCellChild(new Label("''"),4);
			//int Spans=3;
			//pfitopRow.setSpans(""+Spans);
		}
		m_InvoiceList.add(invLabel);
		
		String mp=String.valueOf(productLine.get(6));
		pfitopRow.appendCellChild(new Label(mp),2);
		BigDecimal qtyinvoiced=(BigDecimal) productLine.get(7);
		//String qty=String.valueOf(qtyinvoiced);
		//pfitopRow.appendChild(new Label(qty).rightAlign());
		BigDecimal linetotalamt=(BigDecimal) productLine.get(8);
		String amt=String.valueOf(linetotalamt);
		
		Textbox movpartQty1 = new Textbox();
		movpartQty1.setReadonly(true);
		movpartQty1.setWidth("60px");
		movpartQty1.setValue(""+amt);
		movpartQty1.setStyle("text-align: right;");
		pfitopRow.appendCellChild(movpartQty1,1);
		provisionAmtBoxList.add(movpartQty1);
		
		//pfitopRow.appendChild(new Label(amt).rightAlign());
		//TotalLcintransit=TotalLcintransit.add(linetotalamt);
		
		costDistField = new Listbox();
		costDistField.setRows(1);
		costDistField.setMold("select");
		costDistField.setName("costDist");
		KeyNamePair[] costDistPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Costs"));
		list.add(new KeyNamePair(2, "Quantity"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        costDistPair=retValue;
		for (int i = 0; i < costDistPair.length; i++)
		{
			costDistField.appendItem(costDistPair[i].getName(), costDistPair[i]);
		}
		pfitopRow.appendCellChild(costDistField,1);
		costDistList.add(costDistField);
		//costDistField.addEventListener(Events.ON_CLICK, this);
		//timeField.addActionListener(this);
		costDistField.addEventListener(Events.ON_SELECT, this);
		
		for (int i = 0; i < fullLcItem.size(); i++){
			Textbox movpartQty = new Textbox();
			movpartQty.setReadonly(false);
			movpartQty.setWidth("60px");
			movpartQty.setValue("");
			movpartQty.setStyle("text-align: right;");
			pfitopRow.appendCellChild(movpartQty,1);
			ProductAmtBoxList.add(movpartQty);
		}
	}
	
	private boolean FullLCProvisionDisplay2ndTime(Vector productLine )
	{
		pfitopRow = pfiprows.newRow();
		pfitopRow.setStyle("background-color:#e6faff");
		String documentNo1=String.valueOf(productLine.get(0));
		String dateacct=String.valueOf(productLine.get(1));
		String bp=String.valueOf(productLine.get(4));
		invLabel = new Label(documentNo1);
		invLabel.addEventListener(Events.ON_CLICK, this);
		invLabel.setStyle("cursor: pointer; text-decoration: underline;color:#FF0000");
		if(!predocumentNo.equals(documentNo1)){
			pfitopRow.appendChild(invLabel);
			pfitopRow.appendChild(new Label(dateacct));
			pfitopRow.appendCellChild(new Label(bp),2);
			predocumentNo=documentNo1;
			
		}
		else{
			pfitopRow.appendChild(new Label("''"));
			int Spans=4;
			//pfitopRow.setSpans(""+Spans);
		}
		m_InvoiceList.add(invLabel);
		
		String mp=String.valueOf(productLine.get(6));
		pfitopRow.appendCellChild(new Label(mp),2);
		BigDecimal qtyinvoiced=(BigDecimal) productLine.get(7);
		//String qty=String.valueOf(qtyinvoiced);
		//pfitopRow.appendChild(new Label(qty).rightAlign());
		BigDecimal linetotalamt=(BigDecimal) productLine.get(8);
		String amt=String.valueOf(linetotalamt);
		
		Textbox movpartQty1 = new Textbox();
		movpartQty1.setReadonly(true);
		movpartQty1.setWidth("60px");
		movpartQty1.setValue(""+amt);
		movpartQty1.setStyle("text-align: right;");
		pfitopRow.appendChild(movpartQty1);
		provisionAmtBoxList.add(movpartQty1);
		
		//pfitopRow.appendChild(new Label(amt).rightAlign());
		//TotalLcintransit=TotalLcintransit.add(linetotalamt);
		String costDist=String.valueOf(productLine.get(12));
		costDistField = new Listbox();
		costDistField.setRows(1);
		costDistField.setMold("select");
		costDistField.setName("costDist");
		KeyNamePair[] costDistPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		if(costDist.compareTo("Costs")==0){
			list.add(new KeyNamePair(1, "Costs"));
			list.add(new KeyNamePair(1, "Quantity"));
			
		}
		else{
			list.add(new KeyNamePair(2, "Quantity"));
		}
		costDistField.setDisabled(true);
		//list.add (new KeyNamePair(-1, "-Select-"));
		//list.add(new KeyNamePair(1, "Costs"));
		//list.add(new KeyNamePair(2, "Quantity"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        costDistPair=retValue;
		for (int i = 0; i < costDistPair.length; i++)
		{
			costDistField.appendItem(costDistPair[i].getName(), costDistPair[i]);
		}
		
		pfitopRow.appendChild(costDistField);
		costDistList.add(costDistField);
		//costDistField.addEventListener(Events.ON_CLICK, this);
		//timeField.addActionListener(this);
		costDistField.addEventListener(Events.ON_SELECT, this);
		
		int c_InvoiceLine_ID=(Integer)productLine.get(11);
		
		////////////////////////////////////////////////
		for (int ii = 0; ii < fullLcItem.size(); ii++){
			Vector blLine=(Vector)fullLcItem.get(ii);
			int blproduct=(Integer)blLine.get(0);
			BigDecimal rate=(BigDecimal)(blLine.get(2));
			boolean isFound=false;
			if(prodMap.containsKey(c_InvoiceLine_ID))
			{
				ArrayList Lcsettlement=(ArrayList)prodMap.get(c_InvoiceLine_ID);
				for (int i = 0; i < Lcsettlement.size(); i++)
				{
					Vector settleLine=(Vector)Lcsettlement.get(i);
					int lc_product_ID=(Integer)settleLine.get(0);
					BigDecimal lcamt=(BigDecimal) settleLine.get(1);
					if(blproduct==lc_product_ID){
						Textbox movpartQty = new Textbox();
						movpartQty.setReadonly(true);
						movpartQty.setWidth("60px");
						movpartQty.setValue(""+lcamt);
						movpartQty.setStyle("text-align: right;");
						pfitopRow.appendChild(movpartQty);
						ProductAmtBoxList.add(movpartQty);
						isFound=true;
						break;
					}
				}
				if(!isFound) {
					Textbox movpartQty = new Textbox();
					movpartQty.setReadonly(true);
					movpartQty.setWidth("60px");
					movpartQty.setValue(""+Env.ZERO);
					movpartQty.setStyle("text-align: right;");
					pfitopRow.appendChild(movpartQty);
					ProductAmtBoxList.add(movpartQty);
				}
			}
			else{
				FDialog.error(m_WindowNo, form, "Error", "InvoiceLine Not Found For this Bill of lading.<br>"
						+ "c_InvoiceLine_ID="+c_InvoiceLine_ID);
				return false;
			}
			
		}
			
			
		/*	
			
			
			
		
		if(prodMap.containsKey(c_InvoiceLine_ID))
		{
			ArrayList Lcsettlement=(ArrayList)prodMap.get(c_InvoiceLine_ID);
			for (int i = 0; i < Lcsettlement.size(); i++)
			{
				Vector settleLine=(Vector)Lcsettlement.get(i);
				int lc_product_ID=(Integer)settleLine.get(0);
				BigDecimal lcamt=(BigDecimal) settleLine.get(1);
				
				for (int ii = 0; ii < fullLcItem.size(); ii++){
					Vector blLine=(Vector)fullLcItem.get(ii);
					int blproduct=(Integer)blLine.get(0);
					BigDecimal rate=(BigDecimal)(blLine.get(2));
					if(blproduct==lc_product_ID){
						Textbox movpartQty = new Textbox();
						movpartQty.setReadonly(true);
						movpartQty.setWidth("60px");
						movpartQty.setValue(""+lcamt);
						movpartQty.setStyle("text-align: right;");
						pfitopRow.appendChild(movpartQty);
						ProductAmtBoxList.add(movpartQty);
					}
					
					
				}
			}
		}
		else{
			FDialog.error(m_WindowNo, form, "Error", "InvoiceLine Not Found For this Bill of lading.<br>"
					+ "c_InvoiceLine_ID="+c_InvoiceLine_ID);
			return false;
		}
		
		*/
		
		return true;
	}
	
	private void ThisBolDisplay(Vector productLine )
	{
		pfitopRow = pfiprows.newRow();
		pfitopRow.setStyle("background-color:#f7ffe6");
		String documentNo1=String.valueOf(productLine.get(0));
		String dateacct=String.valueOf(productLine.get(1));
		String bp=String.valueOf(productLine.get(4));
		invLabel = new Label(documentNo1);
		invLabel.addEventListener(Events.ON_CLICK, this);
		invLabel.setStyle("cursor: pointer; text-decoration: underline;color:#FF0000");
		if(!predocumentNo.equals(documentNo1)){
			pfitopRow.appendCellChild(invLabel,1);
			
			pfitopRow.appendCellChild(new Label(dateacct),1);
			pfitopRow.appendCellChild(new Label(bp),2);
			predocumentNo=documentNo1;
		}
		else{
			pfitopRow.appendCellChild(new Label("''"),4);
			//int Spans=3;
			//pfitopRow.setSpans(""+Spans);
		}
		BOL_InvoiceList.add(invLabel);
		String mp=String.valueOf(productLine.get(6));
		MProduct bproduct=new MProduct(Env.getCtx(),(Integer)productLine.get(5),null);
		boolean isItem=false;
		if(bproduct.getProductType().equals(MProduct.PRODUCTTYPE_Item)){
			isItem=true;
			pfitopRow.appendCellChild(new Label("Item Cost"),2);
		}
		else if(bproduct.getProductType().equals(MProduct.PRODUCTTYPE_Asset)){
			isItem=true;
			pfitopRow.appendCellChild(new Label("Asset Cost"),2);
		}
		else{
			pfitopRow.appendCellChild(new Label(mp),2);
		}
		
		BigDecimal qtyinvoiced=(BigDecimal) productLine.get(7);
		//String qty=String.valueOf(qtyinvoiced);
		//pfitopRow.appendChild(new Label(qty).rightAlign());
		BigDecimal linetotalamt=(BigDecimal) productLine.get(8);
		String amt=String.valueOf(linetotalamt);
		Textbox movpartQty1 = new Textbox();
		movpartQty1.setReadonly(true);
		movpartQty1.setWidth("60px");
		movpartQty1.setValue(""+amt);
		movpartQty1.setStyle("text-align: right;");
		pfitopRow.appendCellChild(movpartQty1,1);
		provisionAmtBoxList.add(movpartQty1);
		//pfitopRow.appendChild(new Label(amt).rightAlign());
		//TotalLcintransit=TotalLcintransit.add(linetotalamt);
		
		costDistField = new Listbox();
		costDistField.setRows(1);
		costDistField.setMold("select");
		costDistField.setName("costDist");
		KeyNamePair[] costDistPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Costs"));
		list.add(new KeyNamePair(2, "Quantity"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        costDistPair=retValue;
		for (int i = 0; i < costDistPair.length; i++)
		{
			costDistField.appendItem(costDistPair[i].getName(), costDistPair[i]);
		}
		pfitopRow.appendCellChild(costDistField,1);
		costDistList.add(costDistField);
		if(isItem){
			costDistField.setEnabled(false);
		}
		costDistField.addEventListener(Events.ON_SELECT, this);
		for (int i = 0; i < fullLcItem.size(); i++){
			Textbox movpartQty = new Textbox();
			movpartQty.setReadonly(false);
			movpartQty.setWidth("60px");
			movpartQty.setValue("");
			movpartQty.setStyle("text-align: right;");
			pfitopRow.appendCellChild(movpartQty,1);
			ProductAmtBoxList.add(movpartQty);
			if(isItem){
				movpartQty.setReadonly(true);
				int product=(Integer)productLine.get(5);
				Vector blLine=(Vector)fullLcItem.get(i);
				int blproduct=(Integer)blLine.get(0);
				if(product==blproduct){
					movpartQty.setValue(""+linetotalamt);
				}
				else{
					movpartQty.setVisible(false);
				}
			}
			else{
				movpartQty.setVisible(false);
				Vector blLine1=(Vector)fullLcItem.get(i);
				int product=(Integer)blLine1.get(0);
				for (int j1 = 0; j1 < BillofLaddata.size(); j1++)
				{
					Vector blLine=(Vector)BillofLaddata.get(j1);
					int blproduct=(Integer)blLine.get(1);
					if(product==blproduct){
						movpartQty.setVisible(true);
						break;
					}
				}
			}
		}
	}
	
	String Precname="";
	private void ProvisionDisplay(Vector productLine )
	{
		pfitopRow = pfiprows.newRow();
		pfitopRow.setStyle("background-color:#f9f2ec");
		String cat=String.valueOf(productLine.get(4));
		pfitopRow.appendCellChild(new Label(""+cat),3);
		//int Spans=3;
		//pfitopRow.setSpans(""+Spans);
		
		String code=String.valueOf(productLine.get(1));
		String pname=String.valueOf(productLine.get(2));
		
		pfitopRow.appendCellChild(new Label(code+"-"+pname),3);
		
		Textbox movpartQty1 = new Textbox();
		movpartQty1.setReadonly(false);
		movpartQty1.setWidth("60px");
		movpartQty1.setValue("");
		movpartQty1.setStyle("text-align: right;");
		pfitopRow.appendChild(movpartQty1);
		provisionAmtBoxList.add(movpartQty1);
	
		Listbox costDistField = new Listbox();
		costDistField.setRows(1);
		costDistField.setMold("select");
		costDistField.setName("costDist");
		KeyNamePair[] costDistPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Costs"));
		list.add(new KeyNamePair(2, "Quantity"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        costDistPair=retValue;
		for (int i = 0; i < costDistPair.length; i++)
		{
			costDistField.appendItem(costDistPair[i].getName(), costDistPair[i]);
		}
		costDistField.addEventListener(Events.ON_SELECT, this);
		pfitopRow.appendChild(costDistField);
		costDistList.add(costDistField);
		for (int i = 0; i < fullLcItem.size(); i++){
			Textbox movpartQty = new Textbox();
			movpartQty.setReadonly(false);
			movpartQty.setWidth("60px");
			movpartQty.setValue("");
			movpartQty.setStyle("text-align: right;");
			pfitopRow.appendChild(movpartQty);
			ProductAmtBoxList.add(movpartQty);

			movpartQty.setVisible(false);
			Vector blLine1=(Vector)fullLcItem.get(i);
			int product=(Integer)blLine1.get(0);
			for (int j1 = 0; j1 < BillofLaddata.size(); j1++)
			{
				Vector blLine=(Vector)BillofLaddata.get(j1);
				int blproduct=(Integer)blLine.get(1);
				if(product==blproduct){
					movpartQty.setVisible(true);
					break;
				}
			}
		}
	}
	
	private void totalPFIDisplay( )
	{
		pfitopRow = pfiprows.newRow();
		Label itpay=new Label("Total Amount:");
		itpay.setStyle("color:#000066; font-size:12px;");
		Label itpayval=new Label(""+PFIService);
		itpayval.setStyle("color:#000066; font-size:11px;");
		pfitopRow.appendChild(new Label(""));
		pfitopRow.appendChild(new Label(""));
		pfitopRow.appendChild(new Label(""));
		pfitopRow.appendChild(itpay.rightAlign());
		//pfitopRow.appendChild(new Label(""));
		pfitopRow.appendChild(itpayval.rightAlign());
	}
	
	private void totalDisplay( )
	{
		Label iLabel = new Label("Total:");
		iLabel.setStyle("font-weight: bold; font-size:13px; color:#000066");
		pfitopRow = pfiprows.newRow();
		pfitopRow.setStyle("background-color:#ddddbb");
		pfitopRow.appendChild(iLabel.rightAlign());
		int d=6;
		//pfitopRow.setSpans(""+d);
		for (int i = 0; i < fullLcItem.size(); i++){
			Vector blLine1=(Vector)fullLcItem.get(i);
			int product=(Integer)blLine1.get(0);
			boolean isFound=false;
			Textbox movpartQty = new Textbox();
			movpartQty.setVisible(false);
			movpartQty.setWidth("60px");
			movpartQty.setValue("0.00");
			pfitopRow.appendChild(movpartQty);
			movpartQty.setReadonly(true);
			movpartQty.setStyle("font-weight: bold; font-size:12px; color:#000066");
			ProductAmtBoxList.add(movpartQty);
			for (int j1 = 0; j1 < BillofLaddata.size(); j1++)
			{
				Vector blLine=(Vector)BillofLaddata.get(j1);
				int blproduct=(Integer)blLine.get(1);
				if(product==blproduct){
					movpartQty.setVisible(true);
				}
			}
		}
		
		Label iLabel1 = new Label("Per Unit:");
		iLabel1.setStyle("font-weight: bold; font-size:13px; color:#000066");
		pfitopRow = pfiprows.newRow();
		pfitopRow.setStyle("background-color:#e6f2ff");
		pfitopRow.appendChild(iLabel1.rightAlign());
		int d1=6;
		//pfitopRow.setSpans(""+d1);
		for (int i = 0; i < fullLcItem.size(); i++){
			Vector blLine1=(Vector)fullLcItem.get(i);
			int product=(Integer)blLine1.get(0);
			boolean isFound=false;
			Textbox movpartQty = new Textbox();
			movpartQty.setVisible(false);
			movpartQty.setWidth("60px");
			movpartQty.setValue("0.00");
			pfitopRow.appendChild(movpartQty);
			ProductAmtBoxList.add(movpartQty);
			movpartQty.setReadonly(true);
			movpartQty.setStyle("font-weight: bold; font-size:12px; color:#000066");
			for (int j1 = 0; j1 < BillofLaddata.size(); j1++)
			{
				Vector blLine=(Vector)BillofLaddata.get(j1);
				int blproduct=(Integer)blLine.get(1);
				if(product==blproduct){
					movpartQty.setVisible(true);
				}
			}
		}
	}
	
	String docstatus="";
	String issettlement="";
	int C_order_Id=0;
	int c_doctype_id=0;
	int T_Lc_ID=0;
	int T_Inv_ID=0;
	private void findOrder()
	{
		T_Lc_ID=0;
		docstatus="";
		issettlement="";
		C_order_Id=0;
		c_doctype_id=0;
		T_Inv_ID=0;
		String blNo=blNoTestBox.getText();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" select o.docstatus,o.C_order_Id,inv.issettlement,c_doctype_id,lc.T_Lc_ID,T_Inv_ID from T_Inv inv "+
				" join T_Lc lc on (inv.T_lc_id=lc.T_lc_id) "+
				" join C_order o on (o.C_order_id=lc.C_order_id) "+
				" where inv.blno='"+blNo
				+ "' and o.AD_Client_ID="+AD_Client_ID
				);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					docstatus=rs.getString(1);
					C_order_Id=rs.getInt(2);
					issettlement=rs.getString(3);
					c_doctype_id=rs.getInt(4);
					T_Lc_ID=rs.getInt(5);
					T_Inv_ID=rs.getInt(6);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	Boolean isFristBOL=true;
	private void findPreviousBOL()
	{
		isFristBOL=true;
		String blNo=blNoTestBox.getText();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" Select T_Inv_ID from T_Inv where T_Lc_ID IN "
				+ "(select T_Lc_ID from T_Inv where T_Inv_ID="+T_Inv_ID
				+ ") and issettlement='Y'"
				);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					isFristBOL=false;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	BigDecimal LcTotalQty=Env.ZERO;
	BigDecimal LcTotalAmt=Env.ZERO;
	BigDecimal BOLTotalQty=Env.ZERO;
	BigDecimal BOLTotalAmt=Env.ZERO;
	ArrayList fullLcItem=new ArrayList();
	private boolean findOrderDetails()
	{
		BOLTotalQty=Env.ZERO;
		BOLTotalAmt=Env.ZERO;
		LcTotalQty=Env.ZERO;
		LcTotalAmt=Env.ZERO;
		boolean isOk=true;
		fullLcItem.clear();
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" Select M_Product_ID,round(qtyordered,2),priceactual,linenetamt,"
				+ " (select mp.value||'-'||mp.name from m_product mp where cl.m_product_id=mp.m_product_id) mp,"
				+ " c_Orderline_ID from c_Orderline cl"
				+ " where c_Order_ID="+C_order_Id +
				" Order by mp ");
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					{
						Vector<Object> line = new Vector<Object>();
						
						line.add(rs.getInt(1));
						line.add(rs.getBigDecimal(2));
						line.add(rs.getBigDecimal(3));
						line.add(rs.getBigDecimal(4));
						line.add(rs.getInt(6));
						LcTotalQty=LcTotalQty.add(rs.getBigDecimal(2));
						LcTotalAmt=LcTotalAmt.add(rs.getBigDecimal(4));
						fullLcItem.add(line);
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return isOk;
	}
	ArrayList BillofLaddata=new ArrayList();
	private void findBillofLadingDetails()
	{
		BillofLaddata.clear();
		BOLTotalQty=Env.ZERO;
		BOLTotalAmt=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		sql.append(" select T_InvLine_ID,m_Product_id,qty from T_InvLine where T_Inv_ID="+T_Inv_ID
				);
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getBigDecimal(3));
					BillofLaddata.add(line);
					BOLTotalQty=BOLTotalQty.add(rs.getBigDecimal(3));
					for (int i = 0; i < fullLcItem.size(); i++){
						Vector blLine=(Vector)fullLcItem.get(i);
						int blproduct=(Integer)blLine.get(0);
						BigDecimal rate=(BigDecimal)(blLine.get(2));
						if(blproduct==rs.getInt(2)){
							BOLTotalAmt=BOLTotalAmt.add(rate.multiply(rs.getBigDecimal(3)));
						}
					}
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	HashMap prodMap=new HashMap();
	HashMap ItemprodMap=new HashMap();
	HashMap journalMap=new HashMap();
	private void findMovement(){
		//createMainPanel();
		loadvalLabel.setValue("--");
		ProvisionelementList=new ArrayList();
		m_SalesQtyList.clear();
		grpSelectProd.getChildren().clear();
		grpSelectProd1.getChildren().clear();
		if(prows!=null)
			prows.getChildren().clear();
		if(prows1!=null)
			prows1.getChildren().clear();
		if(topRow!=null)
			topRow.getChildren().clear();
		if(pfitopRow!=null)
			pfitopRow.getChildren().clear();
		if(pfiprows!=null)
			pfiprows.getChildren().clear();
		BillofLaddata.clear();
		
		allProductPanel.getChildren().clear();
		allProductPanel1.getChildren().clear();
		enterDateList.clear();
		shiftList.clear();
		m_InvoiceList.clear();
		BOL_InvoiceList.clear();
		shipmentQtyList.clear();
		productList.clear();
		productPFIInvList.clear();
		provisionAmtList.clear();
		prodMap.clear();
		ItemprodMap.clear();
		docstatus="";
		isFristBOL=true;
		issettlement="";
		C_order_Id=0;
		T_Lc_ID=0;
		c_doctype_id=0;
		TotalLcintransit=Env.ZERO;
		fullLcItem.clear();
		//createMainPanel();
		grpSelectProd1.getChildren().clear();
		if(prows1!=null){
			prows1.getChildren().clear();
		}
		IsItemInvoice=false;
		LcTotalQty=Env.ZERO;
		LcTotalAmt=Env.ZERO;
		BOLTotalQty=Env.ZERO;
		BOLTotalAmt=Env.ZERO;
		if(topRow1!=null)
			topRow1.getChildren().clear();
		allProductPanel1.getChildren().clear();
		m_InvoiceList.clear();
		BOL_InvoiceList.clear();
		ProvisionelementList.clear();
		ProductAmtBoxList.clear();
		costDistList.clear();
		provisionAmtBoxList.clear();
		String poNO=blNoTestBox.getText();
		if(poNO==null || poNO.length()<2){
			return;
		}
		//Label iLabel = new Label("Invoice For Full Lc");
		//iLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight: bold; font-size:13px; color:#000066");
		//allProductPanel.appendChild(iLabel);
		//PFIproductgrid.setStyle(" position:absolute;  overflow:auto");
		allProductPanel.appendChild(PFIproductgrid);
		grpSelectProd.appendChild(allProductPanel);
		moveDisplayPanel();
		findOrder();
		if(C_order_Id<1){
			FDialog.error(m_WindowNo, form, "Error", "LC Order not found.");
			return;
		}
		if(!findOrderDetails()){
			return;
		}
		MDocType dt = MDocType.get(Env.getCtx(), c_doctype_id);
		if (!dt.getName().equals("L/C Purchase Order")){
			FDialog.error(m_WindowNo, form, "Error", "This Purchase Order is not L/C Purchase Order. Document Type Must be L/C Purchase Order" );
			return;
		}
		if(T_Lc_ID<1){
			FDialog.error(m_WindowNo, form, "Error", "LC Information Not found.");
			return;
		}
		if(!docstatus.endsWith("CO")){
			FDialog.error(m_WindowNo, form, "Error", "LC Order Document Status "+docstatus+" Not acceptable For Lc settlement");
			return;
		}
		if(issettlement.endsWith("Y")){
			FDialog.error(m_WindowNo, form, "Error", "Bill of lading Already Settled");
			return;
		}
		findBillofLadingDetails();
		if(BillofLaddata.size()<1){
			FDialog.error(m_WindowNo, form, "Error", " Bill of Lading data Not found.");
			return;
		}
		findPreviousBOL();
		//row1.setSpans("1,3,1,3");
		invDispPanel();
		predocumentNo="";
		if(isFristBOL){
			productPFIInvList=getProformainvoice();	
			for (int i = 0; i < productPFIInvList.size(); i++)
			{
				Vector productLine=(Vector)productPFIInvList.get(i);
				FullLCProvisionDisplay(productLine);
			}
		}
		else{
			productPFIInvList=getLCsettelment();	
			for (int i = 0; i < productPFIInvList.size(); i++)
			{
				Vector productLine=(Vector)productPFIInvList.get(i);
				boolean isOk=FullLCProvisionDisplay2ndTime(productLine);
				if(!isOk){
					return;
				}
			}
		}
			

		predocumentNo="";
		productList=getBOLInvoice();	
		
		
		if(productList.size()<1){
			FDialog.error(m_WindowNo, form, "Error", "No Invoice Found For this Bill of lading");
			return;
		}
		else if(!IsItemInvoice){
			FDialog.error(m_WindowNo, form, "Error", "Item/Product Invoice Not Found For this Bill of lading.<br>"
					+ "Only Service Invoice Found");
			return;
		}
		else{
			Label iLabel = new Label("Invoice For This Bill of lading ");
			iLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight: bold; font-size:13px; color:#000066");
			pfitopRow = pfiprows.newRow();
			pfitopRow.setStyle("background-color:#ecc6c6");
			
			int d=8;//+BillofLaddata.size()+1
			pfitopRow.appendCellChild(iLabel,d);
			//pfitopRow.setSpans(""+d);
			for (int i = 0; i < fullLcItem.size(); i++){
				Vector blLine1=(Vector)fullLcItem.get(i);
				int product=(Integer)blLine1.get(0);
				MProduct bproduct=new MProduct(Env.getCtx(),product,null);
				String name=bproduct.getValue()+"-"+bproduct.getName();
				if(name.length()>10)
					name = name.substring(0,10);
		        boolean isFound=false;
				for (int j1 = 0; j1 < BillofLaddata.size(); j1++)
				{
					Vector blLine=(Vector)BillofLaddata.get(j1);
					int blproduct=(Integer)blLine.get(1);
					if(product==blproduct){
						isFound=true;
						String Qty=String.valueOf(blLine.get(2));
						Label pnamelbl = new Label(name+" Qty:"+Qty);
						pnamelbl.setTooltiptext(bproduct.getName());
						pnamelbl.setStyle("font-weight: bold; font-size:11px; color:#000066");
						pfitopRow.appendCellChild(pnamelbl,1);
					}
				}
				if(!isFound){
					pfitopRow.appendCellChild(new Label(""),1);
				}
			}
		}
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			ThisBolDisplay(productLine);
		}
		
		ProvisionelementList=addProductinLine();
		Precname="";
		if(ProvisionelementList.size()<1){
			FDialog.error(m_WindowNo, form, "Error", "No Provision Account Found");
			return;
		}
		else{
			Label iLabel = new Label("Provision For This Bill of lading ");
			iLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight: bold; font-size:13px; color:#000066");
			pfitopRow = pfiprows.newRow();
			pfitopRow.setStyle("background-color:#ecc6c6");
			
			int d=8+fullLcItem.size()+1;
			//pfitopRow.setSpans(""+d);
			pfitopRow.appendCellChild(iLabel,d-1);
		}
		for (int i = 0; i < ProvisionelementList.size(); i++)
		{
			Vector productLine1=(Vector)ProvisionelementList.get(i);
			ProvisionDisplay(productLine1);
		}
		int windowsize=1200+8+fullLcItem.size()*80+1;
		PFIproductgrid.setStyle("width:"+windowsize+"px; position:absolute;  overflow:auto");
		//totalDisplay();
		
		//totalPFIDisplay();
	}
		
	
	String documentno="";
	BigDecimal totItem=Env.ZERO;
	BigDecimal totService=Env.ZERO;
	BigDecimal totProvitoalAmt=Env.ZERO;
	BigDecimal PFIService=Env.ZERO;
	boolean IsItemInvoice=false;
	public ArrayList getBOLInvoice()
	{
		PFIService=Env.ZERO;
		IsItemInvoice=false;
		ArrayList data=new ArrayList();	
		data.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" "+
				" ( select documentNo documentNo ,dateacct,"
				+ " (select producttype from m_product mp where invl.m_product_id=mp.m_product_id) producttype,"
				+ " inv.c_BPartner_ID c_BPartner_ID ,"
				+ " (select bp.value||'-'||bp.name from c_BPartner bp where inv.c_BPartner_ID=bp.c_BPartner_ID) bp,"
				+ " invl.m_product_id,"
				+ " (select mp.value||'-'||mp.name from m_product mp where invl.m_product_id=mp.m_product_id) mp,"
				+ " qtyinvoiced,"
				+ "       case when inv.c_currency_id=322 then round(linetotalamt,2) else round(linetotalamt*ConversionRate,2) end,inv.c_invoice_id c_invoice_id,invl.c_orderLIne_ID c_orderLIne_ID "
				+ " ,invl.c_invoiceline_ID from c_invoice inv " +
				" join c_invoiceline invl on (inv.c_invoice_id=invl.c_invoice_id) " +
				" where inv.AD_Client_ID="+AD_Client_ID+
				" and inv.T_Inv_ID="+T_Inv_ID+
				" and inv.docstatus in ('CO','CL') and (inv.T_proformainvoice_id<1 or inv.T_proformainvoice_id is null )" +
				" and inv.issotrx='N' " +
				" order by producttype,dateacct,documentNo) ");
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getString(1));
					line.add(rs.getDate(2));
					line.add(rs.getString(3));
					line.add(rs.getInt(4));
					line.add(rs.getString(5));
					line.add(rs.getInt(6));
					line.add(rs.getString(7));
					line.add(rs.getBigDecimal(8));
					line.add(rs.getBigDecimal(9));
					line.add(rs.getInt(10));
					line.add(rs.getInt(11));
					line.add(rs.getInt(12));
					
					//if(rs.getString(3).compareTo("I")==0){// rifat blocked
					if(rs.getString(3).compareTo("I")==0 || rs.getString(3).compareTo("A")==0){ // / rifat change to allow Asset
						IsItemInvoice=true;
					}

					data.add(line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		loadvalLabel();	
		return data;
		
	}
	public ArrayList getProformainvoice()
	{
		ArrayList data=new ArrayList();	
		totItem=Env.ZERO;
		totService=Env.ZERO;
		data.clear();
		totProvitoalAmt=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" select documentNo documentNo ,dateacct,"
				+ " (select producttype from m_product mp where invl.m_product_id=mp.m_product_id) producttype,"
				+ " inv.c_BPartner_ID c_BPartner_ID,"
				+ " (select bp.value||'-'||bp.name from c_BPartner bp where inv.c_BPartner_ID=bp.c_BPartner_ID) bp,"
				+ " invl.m_product_id,"
				+ " (select mp.value||'-'||mp.name from m_product mp where invl.m_product_id=mp.m_product_id) mp,"
				+ " qtyinvoiced,linetotalamt, inv.c_invoice_id c_invoice_id,invl.c_orderLIne_ID c_orderLIne_ID"
				+ " ,  invl.c_invoiceline_ID from T_Lc lc  " +
					" join c_invoice inv on (inv.T_proformainvoice_id=lc.T_proformainvoice_id) "+ 
					" join c_invoiceline invl on (inv.c_invoice_id=invl.c_invoice_id) " +
					" where  lc.c_order_Id="+C_order_Id
					+ " and inv.AD_Client_ID="+AD_Client_ID+
					" AND inv.docstatus in ('CO','CL') and inv.issotrx='N' " +
					" order by producttype,dateacct,documentNo  ");

			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getString(1));
					line.add(rs.getDate(2));
					line.add(rs.getString(3));
					line.add(rs.getInt(4));
					line.add(rs.getString(5));
					line.add(rs.getInt(6));
					line.add(rs.getString(7));
					line.add(rs.getBigDecimal(8));
					line.add(rs.getBigDecimal(9));
					line.add(rs.getInt(10));
					line.add(rs.getInt(11));
					line.add(rs.getInt(12));

					/*
					if(prodMap.containsKey(rs.getInt(6)))
					{
						BigDecimal totamt=(BigDecimal)prodMap.get(rs.getInt(6));
						totamt=totamt.add(rs.getBigDecimal(9));
						prodMap.put((rs.getInt(6)), totamt);
					}else{
						prodMap.put((rs.getInt(6)), rs.getBigDecimal(9));
					}
					*/
					data.add(line);
					//PFIService=PFIService.add(rs.getBigDecimal(9));
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		loadvalLabel();	
		return data;
		
	}
	public ArrayList getLCsettelment()
	{
		ArrayList data=new ArrayList();	
		totItem=Env.ZERO;
		totService=Env.ZERO;
		data.clear();
		totProvitoalAmt=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" select documentNo documentNo ,dateacct, "+
				" (select producttype from m_product mp where invl.m_product_id=mp.m_product_id) producttype,inv.c_BPartner_ID c_BPartner_ID, "+
				" (select bp.value||'-'||bp.name from c_BPartner bp where inv.c_BPartner_ID=bp.c_BPartner_ID) bp, "+
				" invl.m_product_id,(select mp.value||'-'||mp.name from m_product mp where invl.m_product_id=mp.m_product_id) mp, "+
				" qtyinvoiced,linetotalamt, inv.c_invoice_id c_invoice_id,ls.c_orderLIne_ID c_orderLIne_ID "+
				" , invl.c_invoiceline_ID ,ruletype ,"
				+ " round (invamt*(select qtyentered from c_orderLIne cl where ls.c_orderLIne_ID=cl.c_orderLIne_ID),2)"+
				" , (Select m_product_id from c_orderLIne cl where ls.c_orderLIne_ID=cl.c_orderLIne_ID) "
				+ "from T_lcSettlement ls "+
				" join c_invoiceLine invl on (ls.c_invoiceLine_Id=invl.c_invoiceLine_Id) "+
				" join c_invoice inv on (inv.c_invoice_Id=invl.c_invoice_Id) "+
				" where T_Lc_ID= "+T_Lc_ID+
				" and inv.docstatus in ('CO','CL') and inv.issotrx='N' "+
				" order by producttype,dateacct,documentNo");

			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					

					if(prodMap.containsKey(rs.getInt(12)))
					{
						ArrayList data1=(ArrayList)prodMap.get(rs.getInt(12));
						Vector<Object> line = new Vector<Object>();
						line.add(rs.getInt(15));//15
						line.add(rs.getBigDecimal(14));
						data1.add(line);
						prodMap.put((rs.getInt(12)), data1);
					}
					else{
						ArrayList data1=new ArrayList();	
						Vector<Object> line1 = new Vector<Object>();
						line1.add(rs.getInt(15));//15
						line1.add(rs.getBigDecimal(14));
						data1.add(line1);
						prodMap.put((rs.getInt(12)), data1);
						
						Vector<Object> line = new Vector<Object>();
						
						line.add(rs.getString(1));
						line.add(rs.getDate(2));
						line.add(rs.getString(3));
						line.add(rs.getInt(4));
						line.add(rs.getString(5));
						line.add(rs.getInt(6));
						line.add(rs.getString(7));
						line.add(rs.getBigDecimal(8));
						line.add(rs.getBigDecimal(9));
						line.add(rs.getInt(10));
						line.add(rs.getInt(11));
						line.add(rs.getInt(12));
						line.add(rs.getString(13));
						line.add(rs.getBigDecimal(14));
						line.add(rs.getInt(15));
						data.add(line);
					}
					
					
					//PFIService=PFIService.add(rs.getBigDecimal(9));
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		loadvalLabel();	
		return data;
		
	}

	Rows prows = productgrid.newRows();
	Rows prows1 = productgrid1.newRows();
	Rows pfiprows = PFIproductgrid.newRows();
	Row topRow = null;
	Row topRow1 = null;
	Row pfitopRow = null;
	private ArrayList<WNumberEditor> provisionAmtList = new ArrayList<WNumberEditor>();
	String tooltiptextvoid="Enter movement Document number & Void Here.";
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText("Settlement Date :");
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);	
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.appendChild(blNoTestBoxLabel);
		blNoTestBox.setStyle("width:150px;Height:18px;font-weight: bold;color:#FF0000");
		row1.appendChild(blNoTestBox);
		blNoTestBox.addEventListener(Events.ON_CHANGE, this);
		row1.appendChild(dateLabel);
		row1.appendChild(dateField.getComponent());
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		/*
		row1.appendChild(costDistLbl);
		costDistField.setRows(1);
		costDistField.setMold("select");
		costDistField.setName("costDist");
		KeyNamePair[] costDistPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Costs"));
		list.add(new KeyNamePair(2, "Quantity"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        costDistPair=retValue;
		for (int i = 0; i < costDistPair.length; i++)
		{
			costDistField.appendItem(costDistPair[i].getName(), costDistPair[i]);
		}
		row1.appendChild(costDistField);
		costDistField.addActionListener(this);
		costDistField.addEventListener(Events.ON_SELECT, this);
		*/
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private Label loadLabel = new Label("Total Weight (Kg/Lt):");
	private Label loadvalLabel = new Label("0.00");
	private void createMainPanel ()
	{
		
		form.getChildren().clear();
		
		m_InvoiceList.clear();//
		m_productList.clear();
		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; background:#ccffff;overflow:auto");
		form.appendChild(grpSelectionPanel);
		grpSelectProd.setStyle("height:77%; width:98%;  position:absolute;  overflow:auto");
		form.appendChild(grpSelectProd);
		//grpSelectProd1.setStyle("height:70%; width:46%; left:50%; position:absolute;  overflow:auto");
		//form.appendChild(grpSelectProd1);
		voidbtn.setTooltiptext(tooltiptextvoid);
		voidbtn.setStyle("height: 33px; width:30px; right:1%; top:92.5%; position:absolute ");
		voidbtn.setImage("/images/Delete24.png");
		voidbtn.setVisible(true); 
		voidbtn.setEnabled(false);
		voidbtn.addEventListener(Events.ON_CLICK, this);
		//confirmPanel.appendChild(loadvalLabel.rightAlign());
		//loadvalLabel.setStyle("font-weight: bold;color:#000066; font-size:15px; Left:1px;position:absolute");
		confirmPanel.setStyle("height:20%;width:90%;position:absolute; right:5%; top:92.5%; overflow:auto");
		form.appendChild(confirmPanel);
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

	
	int m_PO_Window_ID=-1;
	int	m_SO_Window_ID = -1;
	protected int getAD_Window_ID (String tableName, boolean isSOTrx)
	{
		m_SO_Window_ID=0;
		m_PO_Window_ID=0;
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		if (m_SO_Window_ID > 0)
			return m_SO_Window_ID;
		//
		String sql = "SELECT AD_Window_ID, PO_Window_ID FROM AD_Table WHERE TableName=?";
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			pstmt.setString(1, tableName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{
				m_SO_Window_ID = rs.getInt(1);
				m_PO_Window_ID = rs.getInt(2);
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (Exception e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		try
		{
			if (pstmt != null)
				pstmt.close();
			pstmt = null;
		}
		catch (Exception e)
		{
			pstmt = null;
		}
		//
		if (!isSOTrx && m_PO_Window_ID > 0)
			return m_PO_Window_ID;
		return m_SO_Window_ID;
	}	//	getAD_Window_ID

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
		if (source == blNoTestBox){
			findMovement();
		}
		else if (source instanceof Listbox){
			for (int i = 0; i < costDistList.size(); i++)
			{
				if (source == costDistList.get(i)){
					Listbox costDistField = (Listbox) costDistList.get(i);
					ListItem listitemcostDistField = costDistField.getSelectedItem();
					Object distFieldvalue =null;
					KeyNamePair distFieldKeyNamePair = null;
					if ( listitemcostDistField != null)
					{
						distFieldKeyNamePair = (KeyNamePair) listitemcostDistField.getValue();
						distFieldvalue= distFieldKeyNamePair.getKey();
						int costdist_ID=Integer.valueOf( distFieldvalue+"").intValue();
						if(costdist_ID!=0)
						{
							Textbox movpartQty1 = (Textbox) provisionAmtBoxList.get(i);
							String Amount=movpartQty1.getText();
							BigDecimal amount=Env.ZERO;
							try {
								amount= new BigDecimal(Amount);
							} 
							catch (Exception e2) {
								FDialog.error(m_WindowNo, form, "Error", "Value Error. Line No: "+(i+1));
								return;
								// TODO: handle exception
							}
							if(i<=productPFIInvList.size()){
								CalculateFullLc(costdist_ID,i,amount);
							}
							else {
								CalculateBOLAndProvisionInvoice(costdist_ID,i,amount);
							}
						}
					}	
				}
			}
		}
		else if (source instanceof Label){
			for (int i = 0; i < m_InvoiceList.size(); i++)
			{
				if (source == m_InvoiceList.get(i))
				{
					Vector ProductLine=(Vector)productPFIInvList.get(i);
					int C_Invoice_ID=(Integer)(ProductLine.get(9));
					if(C_Invoice_ID > 0){
						MQuery query = new MQuery("C_Invoice");
						query.addRestriction("C_Invoice_ID", MQuery.EQUAL, C_Invoice_ID);
						query.setRecordCount(1);
						int AD_WindowNo =getAD_Window_ID("C_Invoice", false);
						AEnv.zoom (AD_WindowNo, query);
					}
				}
			}
			for (int i = 0; i < BOL_InvoiceList.size(); i++)
			{
				if (source == BOL_InvoiceList.get(i))
				{
					Vector ProductLine=(Vector)productList.get(i);
					int C_Invoice_ID=(Integer)(ProductLine.get(9));
					if(C_Invoice_ID > 0){
						MQuery query = new MQuery("C_Invoice");
						query.addRestriction("C_Invoice_ID", MQuery.EQUAL, C_Invoice_ID);
						query.setRecordCount(1);
						int AD_WindowNo =getAD_Window_ID("C_Invoice", false);
						AEnv.zoom (AD_WindowNo, query);
					}
				}
			}//		
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			LC_isCheck();	
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			SessionManager.getAppDesktop().closeActiveWindow();
		}
		else
		{
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				createMainPanel();
				enableOK();
			}
		}
	}	
	
	
	private void CalculateBOLAndProvisionInvoice(int costDist_id,int s,BigDecimal totAllocationAmt) {
		int len=(fullLcItem.size())*s;
		int count=0;
		int productBOLCount=0;
		boolean isLast=false;
		BigDecimal totdistributedAmt=Env.ZERO;
		for (int i = len; i < len+(fullLcItem.size()); i++){
			Vector blLine=(Vector)fullLcItem.get(count);
			int blproduct=(Integer)blLine.get(0);
			BigDecimal rate=(BigDecimal)(blLine.get(2));
			for (int j1 = 0; j1 < BillofLaddata.size(); j1++){
				Vector blLine1=(Vector)BillofLaddata.get(j1);
				int blproduct1=(Integer)blLine1.get(1);
				if(blproduct1==blproduct){
					productBOLCount++;
					BigDecimal Qty=(BigDecimal)(blLine1.get(2));
					BigDecimal linetotalamt=Qty.multiply(rate);
					//BOLTotalQty=Env.ZERO;
					//BOLTotalAmt=Env.ZERO;
					if(productBOLCount==BillofLaddata.size()){
						isLast=true;
					}
					if(costDist_id==1)
					{
						BigDecimal percentageForThisItem=linetotalamt.divide(BOLTotalAmt, 10, BigDecimal.ROUND_HALF_UP);
						//BigDecimal CostElementAmount=totAllocationAmt.multiply(percentageForThisItem);
						BigDecimal CostElementAmount=Env.ZERO;
						if(isLast){
							CostElementAmount=totAllocationAmt.subtract(totdistributedAmt);
						}
						else{
							CostElementAmount=totAllocationAmt.multiply(percentageForThisItem);
							CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
						}
						//CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
						Textbox movpartQty = (Textbox) ProductAmtBoxList.get(i);
						movpartQty.setValue(""+CostElementAmount);
						totdistributedAmt=totdistributedAmt.add(CostElementAmount);
					}
					else if(costDist_id==2)
					{
						//list.add(new KeyNamePair(1, "Costs"));
						//list.add(new KeyNamePair(2, "Quantity"));
						BigDecimal percentageForThisItem=Qty.divide(BOLTotalQty, 10, BigDecimal.ROUND_HALF_UP);
						//BigDecimal CostElementAmount=totAllocationAmt.multiply(percentageForThisItem);
						BigDecimal CostElementAmount=Env.ZERO;
						if(isLast){
							CostElementAmount=totAllocationAmt.subtract(totdistributedAmt);
						}
						else{
							CostElementAmount=totAllocationAmt.multiply(percentageForThisItem);
							CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
						}
						//CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
						Textbox movpartQty = (Textbox) ProductAmtBoxList.get(i);
						movpartQty.setValue(""+CostElementAmount);
						totdistributedAmt=totdistributedAmt.add(CostElementAmount);
					}
					else
					{
						Textbox movpartQty = (Textbox) ProductAmtBoxList.get(i);
						movpartQty.setValue("");
					}
				}
			}
			count++;
		}
	}
	
	private void CalculateFullLc(int costDist_id,int s,BigDecimal totAllocationAmt) {
		
		int len=(fullLcItem.size())*s;
		int count=0;
		boolean isLast=false;
		BigDecimal totdistributedAmt=Env.ZERO;
		for (int i = len; i < len+(fullLcItem.size()); i++){
			if(i == len+fullLcItem.size()-1){
				isLast=true;
			}
			Vector blLine=(Vector)fullLcItem.get(count);
			BigDecimal Qty=(BigDecimal)(blLine.get(1));
			int blproduct=(Integer)blLine.get(0);
			BigDecimal rate=(BigDecimal)(blLine.get(2));
			BigDecimal linetotalamt=(BigDecimal)(blLine.get(3));
			Textbox movpartQty = (Textbox) ProductAmtBoxList.get(i);
			if(costDist_id==1)
			{
				//list.add(new KeyNamePair(1, "Costs"));
				//list.add(new KeyNamePair(2, "Quantity"));
				//LcTotalQty;
				//LcTotalAmt=LcTotalAmt.add(rs.getBigDecimal(4));
				
				BigDecimal percentageForThisItem=linetotalamt.divide(LcTotalAmt, 10, BigDecimal.ROUND_HALF_UP);
				BigDecimal CostElementAmount=Env.ZERO;
				if(isLast){
					CostElementAmount=totAllocationAmt.subtract(totdistributedAmt);
				}
				else{
					CostElementAmount=totAllocationAmt.multiply(percentageForThisItem);
					CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
				}
				//CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
				movpartQty.setValue(""+CostElementAmount);
				totdistributedAmt=totdistributedAmt.add(CostElementAmount);
			}
			else if(costDist_id==2)
			{
				//list.add(new KeyNamePair(1, "Costs"));
				//list.add(new KeyNamePair(2, "Quantity"));
				//LcTotalQty;
				//LcTotalAmt=LcTotalAmt.add(rs.getBigDecimal(4));
				
				BigDecimal percentageForThisItem=Qty.divide(LcTotalQty, 10, BigDecimal.ROUND_HALF_UP);
				//BigDecimal CostElementAmount=totAllocationAmt.multiply(percentageForThisItem);
				BigDecimal CostElementAmount=Env.ZERO;
				if(isLast){
					CostElementAmount=totAllocationAmt.subtract(totdistributedAmt);
				}
				else{
					CostElementAmount=totAllocationAmt.multiply(percentageForThisItem);
					CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
				}
				
				//CostElementAmount=CostElementAmount.setScale(2, BigDecimal.ROUND_UP);
				movpartQty.setValue(""+CostElementAmount);
				totdistributedAmt=totdistributedAmt.add(CostElementAmount);
			}
			else
			{
				movpartQty.setValue("");
			}
			count++;
		}
		
		
	}
	
	int p_M_InOut_ID=0;
	int p_M_PriceList_ID=0;
	private void LC_isCheck() {
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			return ;
		}

		if(!IsItemInvoice){
			FDialog.error(m_WindowNo, form, "Error", "Item/Product Invoice Not Found For this Bill of lading.<br>"
					+ "Only Service Invoice Found");
			return;
		}
		if(getc_period_id()<1){
			FDialog.error(m_WindowNo, form, "Error", "C_Period_ID not found.");
			return ;
		}
		
		if(productList.size()<1){
			FDialog.error(m_WindowNo, form, "Error", "In-Transit Accounts Detail not found.");
			return ;
		}
		
		if(ProvisionelementList.size()<1){
			FDialog.error(m_WindowNo, form, "Error", "Provision In-Transit Data not found.");
			isEntered=false;
			return ;
		}
		findOrder();
		if(C_order_Id<1){
			FDialog.error(m_WindowNo, form, "Error", "LC Order not found.");
			return;
		}
		MDocType dt = MDocType.get(Env.getCtx(), c_doctype_id);
		if (!dt.getName().equals("L/C Purchase Order")){
			FDialog.error(m_WindowNo, form, "Error", "This Purchase Order is not L/C Purchase Order. Document Type Must be L/C Purchase Order" );
			return;
		}

		if(!docstatus.endsWith("CO")){
			FDialog.error(m_WindowNo, form, "Error", "LC Order Document Status "+docstatus+" Not acceptable For Lc settlement");
			return;
		}
		if(issettlement.endsWith("Y")){
			FDialog.error(m_WindowNo, form, "Error", "Bill of lading Already Settled");
			return;
		}
		MOrder order = new MOrder (Env.getCtx(), C_order_Id, get_TrxName());
		int Account_ID=LandedCostForAvgCost.getptransit_acct(order,get_TrxName());
		if(Account_ID<1){
			FDialog.error(m_WindowNo, form, "Error", " p_transit_acct Value not found in C_AcctSchema_Default table");
			return ;
		}
		if(isFristBOL){
			for (int i = 0; i < productPFIInvList.size(); i++){
				Vector blcLine=(Vector)productPFIInvList.get(i);
				int lcproduct=(Integer)blcLine.get(5);
				int len=(fullLcItem.size())*i;
				int count=0;
				BigDecimal provisionAmt=Env.ZERO;
				BigDecimal ActualAmt=Env.ZERO;
				for (int j = len; j < len+(fullLcItem.size()); j++)
				{
					Vector blLine=(Vector)fullLcItem.get(count);
					int blproduct=(Integer)blLine.get(0);
					Textbox actualAmttxt = (Textbox) ProductAmtBoxList.get(j);
					String actualAmtval=actualAmttxt.getValue();
					if(actualAmtval.length()>0){
						try 
						{
							BigDecimal amt = new BigDecimal(actualAmtval);
							if (amt.compareTo(Env.ZERO) < 0) {
								MProduct bproduct=new MProduct(Env.getCtx(),blproduct,get_TrxName());
								FDialog.error(m_WindowNo, form, "Error", " Invoice For Full Lc <br> NegativeAmount Not allowed for \n LineNo: "+(i+1)
										+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
								return;
							}
							ActualAmt=ActualAmt.add(amt);
						}
						catch (Exception e) {
							MProduct bproduct=new MProduct(Env.getCtx(),blproduct,get_TrxName());
							FDialog.error(m_WindowNo, form, "Error", "Invoice For Full Lc <br> Amount Not allowed for \n LineNo: "+(i+1)
									+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
							return;
						}
					}				
					count++;
				}
				
				Textbox provisionAmttxt = (Textbox) provisionAmtBoxList.get(i);
				String provisionAmtval=provisionAmttxt.getValue();
				if(provisionAmtval.length()>0){
					try 
					{
						BigDecimal provisionamt = new BigDecimal(provisionAmtval);
						if (provisionamt.compareTo(Env.ZERO) < 0) {
							MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
							FDialog.error(m_WindowNo, form, "Error", "Invoice For Full Lc <br>NegativeAmount Not allowed for \n LineNo: "+(i+1)
									+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
							return;
						}
						provisionAmt=provisionamt;
					}
					catch (Exception e) {
						MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
						FDialog.error(m_WindowNo, form, "Error", "Invoice For Full Lc <br>Amount Not allowed for \n LineNo: "+(i+1)
								+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
						return;
					}
				}
				if(provisionAmt.compareTo(ActualAmt)!=0){
					FDialog.error(m_WindowNo, form, "Error", "Invoice For Full Lc <br>"
							+ "Total Amount And Distributed Amount Not Same For \n LineNo: "+(i+1)
							+" <br> Provision Amt  : "+provisionAmt
							+" <br> Distributed Amt: "+ActualAmt
							+" <br> --------------------------------------"
							+" <br> Difference: "+provisionAmt.subtract(ActualAmt));
					return;
				}
	
				/*
				int provision_acct=getAccount(lcproduct);
				if(provision_acct<1){
					MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
					FDialog.error(m_WindowNo, form, "Error", "Provision variance_acct Not Found For Product: "+bproduct.getValue()+"-"+bproduct.getName());
					return;
				}
				*/
			}
		}
		for (int i = 0; i < productList.size(); i++){
			Vector blcLine=(Vector)productList.get(i);
			int lcproduct=(Integer)blcLine.get(5);
			int len=(fullLcItem.size()*(productPFIInvList.size()+i));
			int count=0;
			BigDecimal provisionAmt=Env.ZERO;
			BigDecimal ActualAmt=Env.ZERO;
			for (int j = len; j < len+(fullLcItem.size()); j++)
			{
				Vector blLine=(Vector)fullLcItem.get(count);
				int blproduct=(Integer)blLine.get(0);
				Textbox actualAmttxt = (Textbox) ProductAmtBoxList.get(j);
				String actualAmtval=actualAmttxt.getValue();
				if(actualAmtval.length()>0){
					try 
					{
						BigDecimal amt = new BigDecimal(actualAmtval);
						if (amt.compareTo(Env.ZERO) < 0) {
							MProduct bproduct=new MProduct(Env.getCtx(),blproduct,get_TrxName());
							FDialog.error(m_WindowNo, form, "Error", "Invoice For This Bill of lading <br>NegativeAmount Not allowed for \n LineNo: "+(i+1)
									+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
							return;
						}
						ActualAmt=ActualAmt.add(amt);
					}
					catch (Exception e) {
						MProduct bproduct=new MProduct(Env.getCtx(),blproduct,get_TrxName());
						FDialog.error(m_WindowNo, form, "Error", "Invoice For This Bill of lading <br>Amount Not allowed for \n LineNo: "+(i+1)
								+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
						return;
					}
				}				
				count++;
			}
			Textbox provisionAmttxt = (Textbox) provisionAmtBoxList.get(productPFIInvList.size()+i);
			String provisionAmtval=provisionAmttxt.getValue();
			if(provisionAmtval.length()>0){
				try 
				{
					BigDecimal provisionamt = new BigDecimal(provisionAmtval);
					if (provisionamt.compareTo(Env.ZERO) < 0) {
						MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
						FDialog.error(m_WindowNo, form, "Error", "Invoice For This Bill of lading <br>NegativeAmount Not allowed for \n LineNo: "+(i+1)
								+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
						return;
					}
					provisionAmt=provisionamt;
				}
				catch (Exception e) {
					MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
					FDialog.error(m_WindowNo, form, "Error", "Invoice For This Bill of lading <br>Amount Not allowed for \n LineNo: "+(i+1)
							+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
					return;
				}
			}
			if(provisionAmt.compareTo(ActualAmt)!=0){
				FDialog.error(m_WindowNo, form, "Error", "Invoice For This Bill of lading "
						+ "<br>Total Amount And Distributed Amount Not Same For \n LineNo: "+(i+1)
						+" <br> Provision Amt  : "+provisionAmt
						+" <br> Distributed Amt: "+ActualAmt
						+" <br> --------------------------------------"
						+" <br> Difference: "+provisionAmt.subtract(ActualAmt));
				return;
			}
			/*
			int provision_acct=getAccount(lcproduct);
			if(provision_acct<1){
				MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
				FDialog.error(m_WindowNo, form, "Error", "Provision variance_acct Not Found For Product: "+bproduct.getValue()+"-"+bproduct.getName());
				return;
			}
			*/
		}
		for (int i = 0; i < ProvisionelementList.size(); i++){
			Vector blcLine=(Vector)ProvisionelementList.get(i);
			int lcproduct=(Integer)blcLine.get(3);
			int len=(fullLcItem.size()*(productList.size()+productPFIInvList.size()+i));
			int count=0;
			BigDecimal provisionAmt=Env.ZERO;
			BigDecimal ActualAmt=Env.ZERO;
			for (int j = len; j < len+(fullLcItem.size()); j++)
			{
				Vector blLine=(Vector)fullLcItem.get(count);
				int blproduct=(Integer)blLine.get(0);
				Textbox actualAmttxt = (Textbox) ProductAmtBoxList.get(j);
				String actualAmtval=actualAmttxt.getValue();
				if(actualAmtval.length()>0){
					try 
					{
						BigDecimal amt = new BigDecimal(actualAmtval);
						if (amt.compareTo(Env.ZERO) < 0) {
							MProduct bproduct=new MProduct(Env.getCtx(),blproduct,get_TrxName());
							FDialog.error(m_WindowNo, form, "Error", "Provision For This Bill of lading <br>NegativeAmount Not allowed for \n LineNo: "+(i+1)
									+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
							return;
						}
						ActualAmt=ActualAmt.add(amt);
					}
					catch (Exception e) {
						MProduct bproduct=new MProduct(Env.getCtx(),blproduct,get_TrxName());
						FDialog.error(m_WindowNo, form, "Error", "Provision For This Bill of lading <br>Amount Not allowed for \n LineNo: "+(i+1)
								+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
						return;
					}
				}				
				count++;
			}
			Textbox provisionAmttxt = (Textbox) provisionAmtBoxList.get(productList.size()+productPFIInvList.size()+i);
			String provisionAmtval=provisionAmttxt.getValue();
			if(provisionAmtval.length()>0){
				try 
				{
					BigDecimal provisionamt = new BigDecimal(provisionAmtval);
					if (provisionamt.compareTo(Env.ZERO) < 0) {
						MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
						FDialog.error(m_WindowNo, form, "Error", "Provision For This Bill of lading <br>NegativeAmount Not allowed for \n LineNo: "+(i+1)
								+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
						return;
					}
					provisionAmt=provisionamt;
				}
				catch (Exception e) {
					MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
					FDialog.error(m_WindowNo, form, "Error", "Provision For This Bill of lading <br>Amount Not allowed for \n LineNo: "+(i+1)
							+ "\n "+bproduct.getValue()+" "+bproduct.getName()+"");
					return;
				}
			}
			if(provisionAmt.compareTo(ActualAmt)!=0){
				FDialog.error(m_WindowNo, form, "Error", "Provision For This Bill of lading "
						+ "<br>Total Amount And Distributed Amount Not Same For \n LineNo: "+(i+1)
						+" <br> Provision Amt  : "+provisionAmt
						+" <br> Distributed Amt: "+ActualAmt
						+" <br> --------------------------------------"
						+" <br> Difference: "+provisionAmt.subtract(ActualAmt));
				return;
			}
			int provision_acct=getp_purchasepricevarianceAccount(lcproduct);
			if(provision_acct<1){
				MProduct bproduct=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
				FDialog.error(m_WindowNo, form, "Error", "Provision variance_acct Not Found For Product: "+bproduct.getValue()+"-"+bproduct.getName());
				return;
			}
		}
		documentno =blNoTestBox.getValue();
		BigDecimal totalQty=Env.ZERO;
		String givenProductList_msg="<br><b><font size=2>Confirm  In-Transit Amount.</font></b><br><table border='1'>" +
				"<tr BGCOLOR='#FFFF00'><td><font size=1> "+"Document No:"+"</font></td><td><font size=3>"+documentno+"</font></td></tr>" ;
		/*  "<tr tr BGCOLOR='#87AFC7'><td><font size=1>Name</font></td><td><font size=2>Total Amount (Tk)</font></td></tr>";
		givenProductList_msg=givenProductList_msg+"<tr><td><font size=2>Item payment:</font></td><td><font size=2>"+totItem+"</font></td></tr>";
		givenProductList_msg=givenProductList_msg+"<tr><td><font size=2>Lc Elements Payment:</font></td><td><font size=2>"+totService+"</font></td></tr>";
		givenProductList_msg=givenProductList_msg+"<tr><td><font size=3>Already In-Transit:</font></td><td><font size=3>"+totItem.add(totService)+"</font></td></tr>";
		givenProductList_msg=givenProductList_msg+"<tr><td><font size=2>Total Provision:</font></td><td><font size=2>"+totProvitoalAmt+"</font></td></tr>";
		givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td><font size=4>Grand Total:</font></td><td><font size=4>"+totProvitoalAmt.add(totItem.add(totService))+"</font></td></tr>";
		*/
		givenProductList_msg=givenProductList_msg+"</table>";
		/*boolean ask=FDialog.ask(m_WindowNo, form, givenProductList_msg);
		if(ask)
		{	
			complete_movelent();
		}*/
		
		try {
			FDialog.ask(m_WindowNo, form,givenProductList_msg, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							complete_movelent();
						}
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		
	}
	
	

	private void complete_movelent(){

		try
		{
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				return ;
			}

			/*
			if(productList.size()<1){
				FDialog.error(m_WindowNo, form, "Error", "In-Transit Accounts Detail not found.");
				return ;
			}
			
			if(ProvisionelementList.size()<1){
				FDialog.error(m_WindowNo, form, "Error", "Provision In-Transit Data not found.");
				isEntered=false;
				return ;
			}
			findOrder();
			if(C_order_Id<1){
				FDialog.error(m_WindowNo, form, "Error", "LC Order not found.");
				return;
			}
			MDocType dt = MDocType.get(Env.getCtx(), c_doctype_id);
			if (!dt.getName().equals("L/C Purchase Order")){
				FDialog.error(m_WindowNo, form, "Error", "This Purchase Order is not L/C Purchase Order. Document Type Must be L/C Purchase Order" );
				return;
			}

			if(!docstatus.endsWith("CO")){
				FDialog.error(m_WindowNo, form, "Error", "LC Order Document Status "+docstatus+" Not acceptable For Lc settlement");
				return;
			}
			if(issettlement.endsWith("Y")){
				FDialog.error(m_WindowNo, form, "Error", "LC Order Already Settled");
				return;
			}

			/*
			ListItem costDistSelection=costDistField.getSelectedItem();
			Object costDistFieldvalue =null;
			KeyNamePair costDistFieldKeyNamePair = null;
			int costDist_id=0;
			if (costDistSelection != null)
			{
				costDistFieldKeyNamePair  = (KeyNamePair)costDistSelection.getValue();
				costDistFieldvalue= costDistFieldKeyNamePair.getKey();
				costDist_id=Integer.valueOf( costDistFieldvalue+"").intValue();
				if((costDist_id == -1) )
				{
					FDialog.error(m_WindowNo, form, "Error", "Select Cost Distribution");
					return;
				}
			}
			
			if(totItem.signum()!=1){
				FDialog.error(m_WindowNo, form, "Error", "No Payment Found For LC Items.");
				return;
			}
			*/
			int C_Period_ID=getc_period_id();
			if(C_Period_ID<1){
				FDialog.error(m_WindowNo, form, "Error", "C_Period_ID not found.");
				return ;
			}
			
			MOrder order1 = new MOrder (Env.getCtx(), C_order_Id, get_TrxName());
			int transit_acct=LandedCostForAvgCost.getptransit_acct(order1,get_TrxName());
			if(transit_acct<1){
				FDialog.error(m_WindowNo, form, "Error", " p_transit_acct Value not found in C_AcctSchema_Default table");
				return ;
			}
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
			int costDist_id=0;
			try
			{
				trx = null;
				trx = Trx.get(Trx.createTrxName("LC"), true);		      	
		      	trx.start();
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else
		      	{ // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Data Not Save");
					return;
				}
				if(trx.isActive())
			    {
					MOrder order = new MOrder (Env.getCtx(), C_order_Id, get_TrxName());
					if(isFristBOL){
						for (int i = 0; i < productPFIInvList.size(); i++){
							Vector blcLine=(Vector)productPFIInvList.get(i);
							int lcproduct=(Integer)blcLine.get(5);
							
							int C_InvoiceLine_ID=(Integer)blcLine.get(11);
							int len=(fullLcItem.size())*i;
							int count=0;
							for (int j = len; j < len+(fullLcItem.size()); j++)
							{
								Vector blLine=(Vector)fullLcItem.get(count);
								int prod_id=(Integer)blLine.get(0);
								int c_orderLine_id=(Integer)blLine.get(4);
								Textbox actualAmttxt = (Textbox) ProductAmtBoxList.get(j);
								String actualAmtval=actualAmttxt.getValue();
								if(actualAmtval.length()>0){
									try 
									{
										BigDecimal amt = new BigDecimal(actualAmtval);
										
										
										Textbox elementamttxt = (Textbox) provisionAmtBoxList.get(i);
										String elementamttxtval=elementamttxt.getValue();
										BigDecimal elementamt = new BigDecimal(elementamttxtval);
										
										if(amt.signum()==1)
										{
											BigDecimal qty=(BigDecimal) blLine.get(1);
											BigDecimal invAmount=amt.divide(qty, 10,  BigDecimal.ROUND_HALF_UP);
											X_T_Lcsettlement lcset=new X_T_Lcsettlement(Env.getCtx(),0,get_TrxName());
											lcset.setM_Product_ID(prod_id);
											lcset.setAD_Org_ID(order.getAD_Org_ID());
											lcset.setT_LC_ID(T_Lc_ID);
											lcset.setelementamt(elementamt);
											lcset.setinvamt(invAmount);
											lcset.setC_OrderLine_ID(c_orderLine_id);
											lcset.setC_InvoiceLine_ID(C_InvoiceLine_ID);
											MProduct service=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
											String version=service.getVersionNo();
											if(version!=null && version.compareTo("1")==0){
												lcset.setIsCalculated(false);
											}
											else{
												lcset.setIsCalculated(true);
											}
											
											String RuleType="Not Selected";
											Listbox costDistField = (Listbox) costDistList.get(i);
											ListItem listitemcostDistField = costDistField.getSelectedItem();
											Object distFieldvalue =null;
											KeyNamePair distFieldKeyNamePair = null;
											if ( listitemcostDistField != null)
											{
												distFieldKeyNamePair = (KeyNamePair) listitemcostDistField.getValue();
												distFieldvalue= distFieldKeyNamePair.getKey();
												int costdist_ID=Integer.valueOf( distFieldvalue+"").intValue();
												if(costdist_ID==1){
													RuleType="Costs";
												}
												else if(costdist_ID==2){
													RuleType="Quantity";
												}
											}
											lcset.setRuleType(RuleType);
											
											Boolean isSaveMO=lcset.save();
											if(!isSaveMO)
											{
												isCommit=false;
												info=info+"\n<font color=red size=3>Error : X_T_Lcsettlement Line Not Saved.\n M_Product_ID="+prod_id;
											}
										}
									}
									catch (Exception e) {
										isCommit=false;
										info=info+"\n<font color=red size=3>Error : X_T_Lcsettlement Line Not Saved.\n"+e.getMessage();
									}
								}				
								count++;
							}
						}
				    }
					
					for (int i = 0; i < productList.size(); i++){
						Vector blcLine=(Vector)productList.get(i);
						int lcproduct=(Integer)blcLine.get(5);
						int C_InvoiceLine_ID=(Integer)blcLine.get(11);
						int len=(fullLcItem.size()*(productPFIInvList.size()+i));
						int count=0;
						BigDecimal provisionAmt=Env.ZERO;
						BigDecimal ActualAmt=Env.ZERO;
						for (int j = len; j < len+(fullLcItem.size()); j++)
						{
							Vector blLine=(Vector)fullLcItem.get(count);
							int blproduct=(Integer)blLine.get(0);
							int c_orderLine_id=(Integer)blLine.get(4);
							Textbox actualAmttxt = (Textbox) ProductAmtBoxList.get(j);
							String actualAmtval=actualAmttxt.getValue();
							if(actualAmtval.length()>0){
								try 
								{
									BigDecimal amt = new BigDecimal(actualAmtval);
									Textbox elementamttxt = (Textbox) provisionAmtBoxList.get(productPFIInvList.size()+i);
									String elementamttxtval=elementamttxt.getValue();
									BigDecimal elementamt = new BigDecimal(elementamttxtval);
									if(amt.signum()==1)
									{
										for (int j1 = 0; j1 < BillofLaddata.size(); j1++)
										{
											Vector blLine1=(Vector)BillofLaddata.get(j1);
											int blproduct1=(Integer)blLine1.get(1);
											if(blproduct==blproduct1){
												BigDecimal qty=(BigDecimal)blLine1.get(2);
												BigDecimal invAmount=amt.divide(qty, 10,  BigDecimal.ROUND_HALF_UP);
												X_T_BOLsettlement lcset=new X_T_BOLsettlement(Env.getCtx(),0,get_TrxName());
												lcset.setM_Product_ID(blproduct1);
												lcset.setAD_Org_ID(order.getAD_Org_ID());
												lcset.setT_Inv_ID(T_Inv_ID);
												lcset.setelementamt(elementamt);
												lcset.setinvamt(invAmount);
												lcset.setC_OrderLine_ID(c_orderLine_id);
												lcset.setC_InvoiceLine_ID(C_InvoiceLine_ID);
												
												String RuleType="Not Selected";
												Listbox costDistField = (Listbox) costDistList.get(productPFIInvList.size()+i);
												ListItem listitemcostDistField = costDistField.getSelectedItem();
												Object distFieldvalue =null;
												KeyNamePair distFieldKeyNamePair = null;
												if ( listitemcostDistField != null)
												{
													distFieldKeyNamePair = (KeyNamePair) listitemcostDistField.getValue();
													distFieldvalue= distFieldKeyNamePair.getKey();
													int costdist_ID=Integer.valueOf( distFieldvalue+"").intValue();
													if(costdist_ID==1){
														RuleType="Costs";
													}
													else if(costdist_ID==2){
														RuleType="Quantity";
													}
												}
												MProduct service=new MProduct(Env.getCtx(),lcproduct,get_TrxName());
												String version=service.getVersionNo();
												if(version!=null && version.compareTo("1")==0){
													lcset.setIsCalculated(false);
												}
												else{
													lcset.setIsCalculated(true);
												}
												lcset.setRuleType(RuleType);
												Boolean isSaveMO=lcset.save();
												if(!isSaveMO)
												{
													isCommit=false;
													info=info+"\n<font color=red size=3>Error : X_T_BOLsettlement Line Not Saved.\n M_Product_ID="+blproduct1;
												}
											}
										}
										
									}
									
								}
								catch (Exception e) {
									isCommit=false;
									info=info+"\n<font color=red size=3>Error : X_T_BOLsettlement Line Not Saved.\n"+e.getMessage();
								}
							}				
							count++;
						}
					}
					journalMap.clear();
					//BigDecimal totProvitoalAmtNow=Env.ZERO;
					boolean iscalculatedFound=false;
					for (int i = 0; i < ProvisionelementList.size(); i++){
						Vector blcLine=(Vector)ProvisionelementList.get(i);
						int M_ServiceProduct_ID=(Integer)blcLine.get(3);
						//int len1=(fullLcItem.size()*(productList.size()+productPFIInvList.size()+i));
						int len=(fullLcItem.size()*(productList.size()+productPFIInvList.size()+i));
						int count=0;
						BigDecimal provisionAmt=Env.ZERO;
						BigDecimal ActualAmt=Env.ZERO;
						for (int j = len; j < len+(fullLcItem.size()); j++)
						{
							Vector blLine=(Vector)fullLcItem.get(count);
							int blproduct=(Integer)blLine.get(0);
							Textbox actualAmttxt = (Textbox) ProductAmtBoxList.get(j);
							String actualAmtval=actualAmttxt.getValue();
							if(actualAmtval.length()>0){
								try 
								{
									BigDecimal invAmount = new BigDecimal(actualAmtval);
									Textbox elementamttxt = (Textbox) provisionAmtBoxList.get(productList.size()+productPFIInvList.size()+i);
									String elementamttxtval=elementamttxt.getValue();
									BigDecimal elementamt = new BigDecimal(elementamttxtval);
									
									if(invAmount.signum()==1)
									{
										for (int j1 = 0; j1 < BillofLaddata.size(); j1++)
										{
											Vector blLine1=(Vector)BillofLaddata.get(j1);
											int blproduct1=(Integer)blLine1.get(1);
											if(blproduct==blproduct1){
												BigDecimal qty=(BigDecimal)blLine1.get(2);
												BigDecimal provisionamt=invAmount.divide(qty, 10,  BigDecimal.ROUND_HALF_UP);
												X_T_LcProvision lcprov=new X_T_LcProvision (Env.getCtx(), 0,get_TrxName());
												lcprov.setM_Product_ID(blproduct1);
												lcprov.setM_ServiceProduct_ID(M_ServiceProduct_ID);
												lcprov.setProvAmt(provisionamt);
												lcprov.setAD_Org_ID(order.getAD_Org_ID());
												lcprov.setT_Inv_ID(T_Inv_ID);
												lcprov.setNote("DateTrx: "+DateTrx);
												lcprov.setelementamt(elementamt);
												String RuleType="Not Selected";
												Listbox costDistField = (Listbox) costDistList.get(productList.size()+productPFIInvList.size()+i);
												ListItem listitemcostDistField = costDistField.getSelectedItem();
												Object distFieldvalue =null;
												KeyNamePair distFieldKeyNamePair = null;
												if ( listitemcostDistField != null)
												{
													distFieldKeyNamePair = (KeyNamePair) listitemcostDistField.getValue();
													distFieldvalue= distFieldKeyNamePair.getKey();
													int costdist_ID=Integer.valueOf( distFieldvalue+"").intValue();
													if(costdist_ID==1){
														RuleType="Costs";
													}
													else if(costdist_ID==2){
														RuleType="Quantity";
													}
												}
												lcprov.setRuleType(RuleType);
												MProduct service=new MProduct(Env.getCtx(),M_ServiceProduct_ID,get_TrxName());
												String version=service.getVersionNo();
												if(version!=null && version.compareTo("1")==0){
													lcprov.setIsCalculated(false);
												}
												else{
													iscalculatedFound=true;
													lcprov.setIsCalculated(true);
												}
												Boolean isSaveMO=lcprov.save();
												if(!isSaveMO)
												{
													isCommit=false;
													info=info+"\n<font color=red size=3>Error : X_T_LcProvision Line Not Saved.\n";
												}
												if(journalMap.containsKey(M_ServiceProduct_ID) && isCommit)
												{
													BigDecimal totamt=(BigDecimal)journalMap.get(M_ServiceProduct_ID);
													totamt=totamt.add(invAmount);
													journalMap.put(M_ServiceProduct_ID, totamt);
												}
												else{
													journalMap.put(M_ServiceProduct_ID, invAmount);
												}
												//totProvitoalAmtNow=totProvitoalAmtNow.add(provisionamt);
											}
										}
										
									}
								}
								catch (Exception e) {
								}
							}				
							count++;
						}
					}
					if(isCommit){
						X_T_Inv Inv=new X_T_Inv(Env.getCtx(),T_Inv_ID,get_TrxName());
						Inv.setIssettlement(true);
						Inv.setNote(Inv.getNote()+" Settlement Date:"+DateTrx);
						Boolean isSavelc=Inv.save();
						if(!isSavelc)
						{
							isCommit=false;
							info=info+"\n<fo nt color=red size=3>Error : Under Shipment Not Updated.";
						}
					}
					if(isCommit && iscalculatedFound){
						X_T_Inv Inv=new X_T_Inv(Env.getCtx(),T_Inv_ID,get_TrxName());
						//MJournalBatch mJournalBatch=null;
						MJournal mJournal=null;
						MJournalLine mJournalLine=null;
						int setC_Currency_ID=322;
						int setC_AcctSchema_ID=1000000;
						int setC_ConversionType_ID=114;
						int setC_DocType_ID=1000000;
						int setGL_Category_ID=1000002;
						if(isCommit)
						{
						/*	mJournalBatch=new MJournalBatch(Env.getCtx(), 0, get_TrxName());
							mJournalBatch.setPostingType("A");
							mJournalBatch.setGL_Category_ID(setGL_Category_ID);//Standard
							mJournalBatch.setDateAcct(DateTrx);
							mJournalBatch.setDateDoc(DateTrx);
							mJournalBatch.setAD_Org_ID(order.getAD_Org_ID());
							mJournalBatch.setC_DocType_ID(setC_DocType_ID);//GL Journal
							mJournalBatch.setC_Period_ID(C_Period_ID);
							mJournalBatch.setC_Currency_ID(setC_Currency_ID);//322-BDT/
							//mJournalBatch.setC_AcctSchema_ID(setC_AcctSchema_ID);
							//mJournalBatch.setC_ConversionType_ID(setC_ConversionType_ID);
							mJournalBatch.setDescription(" Auto Journal For Lc Settlement. C_Order_ID: "+order.get_ID()+" And T_LC_ID="+T_Lc_ID+" BOL No: "+Inv.getDocumentNo());
					      	if(!mJournalBatch.save())
							{
					      		isCommit=false;
					      		info=info+"\n<font color=red size=3>Error : mJournalBatch Not Save.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mJournalBatch.getProcessMsg());
							}
					      	else{
					      		info=info+"mJournalBatch DocumentNo: "+mJournalBatch.getDocumentNo();
					      	}
					      	*/
							mJournal=new MJournal(Env.getCtx(), 0, get_TrxName());
					      	mJournal.setPostingType("A");
					      	mJournal.setGL_Category_ID(setGL_Category_ID);//Standard
							mJournal.setDateAcct(DateTrx);
							mJournal.setDateDoc(DateTrx);
							mJournal.setAD_Org_ID(order.getAD_Org_ID());
							mJournal.setC_DocType_ID(setC_DocType_ID);//GL Journal
							mJournal.setC_Period_ID(C_Period_ID);
							mJournal.setC_Currency_ID(setC_Currency_ID);//322-BDT/
							//mJournal.setGL_JournalBatch_ID(mJournalBatch.get_ID());
							
							mJournal.set_ValueOfColumn("C_Order_ID", C_order_Id);//rifat added requested by khused and shohorab vai
														
							mJournal.setC_AcctSchema_ID(setC_AcctSchema_ID);//KaziFarmsGroup UN/34 Taka
							//mJournal.setGL_Budget_ID(GL_Budget_ID);
							mJournal.setC_ConversionType_ID(setC_ConversionType_ID);
							mJournal.setDescription(" Auto Journal For Lc Settlement. C_Order_ID: "+order.get_ID()+" And T_LC_ID="+T_Lc_ID+" BOL No: "+Inv.getDocumentNo());
					      	boolean isSavemJournal=mJournal.save();
							if(!isSavemJournal)
							{
								isCommit=false;
					      		info=info+"\n<font color=red size=3>Error : mJournal Not Save.\n"+"" +
										"The reason May be:"+Msg.translate(ctx,mJournal.getProcessMsg());
							}
						}
						if(isCommit){
							int line=10;
							Iterator iterator = journalMap.keySet().iterator();
							while( iterator. hasNext() )
							{
								int M_Product_ID=(Integer)iterator.next();
								MProduct prod=new MProduct(Env.getCtx(),M_Product_ID,get_TrxName());
								String version=prod.getVersionNo();
								if(version!=null && version.compareTo("1")==0){//AIT,AT not posted in Journal
									continue;
								}								
								
								BigDecimal journalamt=(BigDecimal)journalMap.get(M_Product_ID);
								
								mJournalLine=new MJournalLine(mJournal);
								mJournalLine.setGL_Journal_ID(mJournal.get_ID());
								mJournalLine.setC_Currency_ID(setC_Currency_ID);
								mJournalLine.setC_ConversionType_ID(setC_ConversionType_ID);
								mJournalLine.setLine(line++);
								mJournalLine.setAD_Org_ID(order.getAD_Org_ID());
								mJournalLine.setC_ValidCombination_ID(transit_acct);
								mJournalLine.setDescription(" Auto Journal For BOL Settlement. M_Product_ID="+M_Product_ID);
								mJournalLine.setAmtSourceDr(journalamt);
								mJournalLine.setAmtAcctDr(journalamt);
								boolean isSavemJournalline=mJournalLine.save();
								if(!isSavemJournalline)
								{
									isCommit=false;
						      		info=info+"\n<font color=red size=3>Error : mJournalLine Not Save. m_Product: "+prod.getValue()+"-"+prod.getName();
								}
								int provision_acct=getp_purchasepricevarianceAccount(M_Product_ID);
								line=line+10;	
								MJournalLine mJournalLine1=null;
								mJournalLine1=new MJournalLine(mJournal);
								//mJournalLine1.setM_Product_ID(M_Product_ID);
								mJournalLine1.setGL_Journal_ID(mJournal.get_ID());
								mJournalLine1.setC_Currency_ID(setC_Currency_ID);
								mJournalLine1.setC_ConversionType_ID(setC_ConversionType_ID);
								mJournalLine1.setLine(line);
								mJournalLine1.setAD_Org_ID(order.getAD_Org_ID());
								mJournalLine1.setC_ValidCombination_ID(provision_acct);
								mJournalLine.setDescription(" Auto Journal For Lc Settlement. M_Product_ID="+M_Product_ID);
								mJournalLine1.setAmtSourceCr(journalamt);
								mJournalLine1.setAmtAcctCr(journalamt);
								boolean isSavemJournalline1=mJournalLine1.save();
								if(!isSavemJournalline1)
								{
									isCommit=false;
									info=info+"\n<font color=red size=3>Error : mJournalLine Not Save. m_Product: "+prod.getValue()+"-"+prod.getName();
								}
								line=line+10;	
						}
					}
					if(isCommit){
						mJournal.setDocStatus(mJournal.DOCSTATUS_Completed);
						mJournal.setDocAction(mJournal.DOCACTION_Close);
						mJournal.setProcessed(true);
						if(!mJournal.save())
						{
							isCommit=false;
				      		info=info+"\n<font color=red size=3>Error : mJournal Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mJournal.getProcessMsg());
						}
					}/*
					if(isCommit){
						mJournalBatch.setDocStatus(mJournal.DOCSTATUS_Completed);
						mJournalBatch.setDocAction(mJournal.DOCACTION_Close);
						mJournalBatch.setProcessed(true);
						if(!mJournalBatch.save())
						{
							isCommit=false;
				      		info=info+"\n<font color=red size=3>Error : mJournalBatch Not Completed.\n"+"" +
									"The reason May be:"+Msg.translate(ctx,mJournal.getProcessMsg());
						}
					}*/
			     }
				if(isCommit!=false){
					trx.commit();
				}
				else
				{
					isCommit=false;
					try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				}
			    }
				else
				{ // Transaction is not active
					isCommit=false;
					info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
					info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";
				}
			}
			catch (Exception e)
			{
				isCommit=false;
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				info="<br><font color=red>Error: Document Not Saved. Please try again."+e.getMessage()+"</font>";
		   }
		   finally{
			   if(trx != null) 
				   trx.close();
			   set_TrxName(null);
			   trx=null;
			   
			   if(isCommit==false){
				   FDialog.error(m_WindowNo, form, "Error", "Document not Save.Please try again. <br> "+info);
			   }
			   else{
				   FDialog.info(m_WindowNo, form, "Save", "Document completed successfully.<br>"+info);
				   SessionManager.getAppDesktop().closeActiveWindow();
			   }
		   }
		}
		catch (Exception e1) 
		{
			//e1.printStackTrace();
			if(trx != null) 
				   trx.close();
			set_TrxName(null);
			   trx=null;
		}
	}
	
	public int getp_purchasepricevarianceAccount(int m_M_Product_ID)
	{
		int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		String sql = "SELECT p_purchasepricevariance_acct "
			+ "FROM M_Product_Acct "
			+ "WHERE M_Product_ID=? AND AD_Client_ID=?";
		//
		int p_purchasepricevariance_acct = 0;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			pstmt.setInt(1, m_M_Product_ID);
			pstmt.setInt(2, AD_Client_ID);
			rs = pstmt.executeQuery();
			if (rs.next())
				p_purchasepricevariance_acct = rs.getInt(1);
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql, e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		return p_purchasepricevariance_acct;
	}
	
	/**************************************************************************
	 * 	Get Lines of Order
	 * 	@param whereClause where clause or null (starting with AND)
	 * 	@param orderClause order clause
	 * 	@return lines
	 */
	public MOrderLine[] getLines ()
	{
		String orderClause="";
		StringBuffer whereClauseFinal = new StringBuffer(MOrderLine.COLUMNNAME_C_Order_ID+"=? ");

		if (orderClause.length() == 0)
			orderClause = MOrderLine.COLUMNNAME_Line;
		//
		List<MOrderLine> list = new Query(Env.getCtx(), I_C_OrderLine.Table_Name, whereClauseFinal.toString(), get_TrxName())
										.setParameters(C_order_Id)
										.list();
		return list.toArray(new MOrderLine[list.size()]);		
	}	//	getLines
	
	private int getc_period_id(){
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		DateTrx.setHours(0);
		DateTrx.setMinutes(0);
		DateTrx.setSeconds(0);
		DateTrx.setNanos(0);
		int C_Period_ID=0;
		int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		String sql = 	" select c_period_id, name from c_period where" +
				" '" +DateTrx+
				"'::date between startdate and enddate" +
				" and ad_client_id = "+AD_Client_ID;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					C_Period_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (SQLException e)
		{
			FDialog.error(m_WindowNo, "C_Period_ID Not Found For Journal Entry. Date: "+DateTrx);
			return C_Period_ID;
		}
		return C_Period_ID;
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
	public ArrayList addProductinLine()
	{
		ArrayList productdata=new ArrayList();
		productdata.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(" select c.name,mp.value cod,mp.name mname,mp.M_product_ID,mp.group1 from M_product mp"
				+ " join c_uom u on (mp.c_uom_id=u.c_uom_id)"
				+ " join M_Product_Category c on (mp.M_Product_Category_id=c.M_Product_Category_id)"
				+ " where u.name='LC Expense' and mp.AD_Client_ID="+AD_Client_ID
				+ " order by cod");

			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getString(1));
					line.add(rs.getString(2));
					line.add(rs.getString(3));
					line.add(rs.getInt(4));
					line.add(rs.getString(5));
					productdata.add(line);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return productdata;
	}

	private void moveDisplayPanel ()
	{
		CNL.setValue("Category");
		PVALUE.setValue("Code");
		nam.setValue("Lc Elements");
		provamt.setValue("Already In-Transit");
		ODRQTY.setValue("Provisional Amt");
	    //pRODUCT lINE WITH All Information
		//topRow = new Row();
		topRow1 = prows1.newRow();
	    topRow1.appendChild(CNL);
	    CNL.setStyle("font-weight: bold;color:#666699");
        topRow1.appendChild(PVALUE);
        PVALUE.setStyle("font-weight: bold;color:#666699");
        topRow1.appendChild(nam.rightAlign());
        nam.setStyle("font-weight: bold;color:#666699");
        topRow1.appendChild(provamt.rightAlign());
        provamt.setStyle("font-weight: bold;color:#666699");
        topRow1.appendChild(ODRQTY);
        ODRQTY.setStyle("font-weight: bold;color:#666699");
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
			if((""+name).equals("productAmt")){
				UpdateTotalWeght();
			}
		}
	}   //  
	BigDecimal totalWeght=Env.ZERO;
	public void UpdateTotalWeght(){
		totProvitoalAmt=Env.ZERO;
		for (int i = 0; i < ProvisionelementList.size(); i++) {
			Vector productLine1=(Vector)ProvisionelementList.get(i);
			String pname=String.valueOf(productLine1.get(2));
			WNumberEditor provisionAmt = (WNumberEditor) provisionAmtList.get(i);
			BigDecimal provisionamt = (BigDecimal) provisionAmt.getValue();
			if (provisionamt == null) {
				continue;
			}

			if (provisionamt.compareTo(Env.ZERO) < 0) {
				FDialog.error(m_WindowNo, form, "Error", "Negative Provisional Amount Not allowed for \n "+pname+" \n Amount: "+provisionamt);
				provisionAmt.setValue(Env.ZERO);
				continue;
			}
			if (provisionamt.compareTo(Env.ZERO)!=1) {
				continue;
			}
			totProvitoalAmt=totProvitoalAmt.add(provisionamt);
		}
		loadvalLabel();
	}
	public void loadvalLabel(){
		loadvalLabel.setValue("Total Provision: "+totProvitoalAmt+" Tk");
	}
	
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
	public int getOrgID()
	{
		return orgID;
	}
	
	private String isPeriodOpen() //throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		DateTrx.setHours(0);
		DateTrx.setMinutes(0);
		DateTrx.setSeconds(0);
		DateTrx.setNanos(0);
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_GLJournal))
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
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}

}
