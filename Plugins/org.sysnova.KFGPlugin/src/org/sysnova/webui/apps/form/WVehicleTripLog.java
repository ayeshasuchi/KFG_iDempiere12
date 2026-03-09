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
 ***********************************************************************/
/**
 * Auth: Shyamal@sysnova.com 
 * on 23-02-14
 */

package org.sysnova.webui.apps.form;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;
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
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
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
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MRole;
import org.compiere.model.X_T_Vehicle_TripLog;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.VehicleTripLog;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;
import org.adempiere.webui.editor.WDatetimeEditor;


import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

//##################### Start: T20 ##################
/// unused packages
/*
import java.math.RoundingMode;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import org.compiere.grid.ed.VPAttribute1;
import org.compiere.model.MProduct;
import org.compiere.model.MMovement;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.adempiere.webui.editor.WDateEditor;
*/
//##################### END: T20 ##################

public class WVehicleTripLog extends VehicleTripLog implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WVehicleTripLog.class);
	/**	List of all selectors		*/
	private ArrayList m_SelectList = new ArrayList();
	
	/**	List of all quantities		*/
	//private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private WEditor pcatField;
	
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	private Label vehicleValLabel = new Label();
	private Listbox wareHouseField = new Listbox();
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectentry = new Groupbox();
	Panel allProductPanel = new Panel();
	private int AD_Org_ID=0;
	GridField m_gridField=null;
	//private WNumberEditor productQty = new WNumberEditor();
//	private TextArea des = new TextArea();
	private WEditor chargeSearch = null;
	////////////////////////////////////////////////////////////////////////
	/** Other parameters   */
	Trx trx = null;

	///////////////////////////////////////////////////////////////////////////////
	private String			m_trxName = null;
	Properties ctx = Env.getCtx();
	String trxName="TripLog";
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	
    //////////////////////////////////////////////
	private int M_Locator_ID=0;		
	private int M_Product_Category_ID=0;
	//private int getBarcode_Num=0;	
	
	/**	List of Sales quantities		*/
	private String info="";
	private Listbox locatorField = new Listbox();
	ArrayList productList =new ArrayList();
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Grid entryLayout = new Grid();
	Rows enRows = entryLayout.newRows();
	Row enRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	Panel entryListPanel = new Panel();
	int ad_warehouse_id=0;
	
	private Label dateLabel = new Label();
	//private Label productLabel = new Label("Product:");
	//private Label productname = new Label("");
	//private Label QtyLabel = new Label("Qty:");
	private Label chargeLabel = new Label("Charge:");
	private Label pcatLabel = new Label("Product Category:");
	//private Label descrip = new Label("Description");
	private WDatetimeEditor dateField = new WDatetimeEditor();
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
	
	//////shyamal//
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList<String> m_attributesetInsList = new ArrayList<String>();
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList<WNumberEditor>		m_MovQtyList = new ArrayList<WNumberEditor>();
	private ArrayList<Textbox>		m_DesList = new ArrayList<Textbox>();
	//private ArrayList	m_chargeList = new ArrayList();
	private Listbox ProductCategoryField = new Listbox();
	private int productCategory_ID=0;
	Row productRow=null;
	Row productColRow=null;
	
	private ArrayList m_ChargeList = new ArrayList();
	private Label descLabel = new Label();
	private Textbox descNote; 
	KeyNamePair[] chargeKeyNamePair =null;
	
	Textbox tripNoTextBox = new Textbox();
	private Label vehicststusLabel = new Label("Status");
	private Label vehicststusvalLabel = new Label();
	
	private Label vehicletypeLabel = new Label("Vehicle Type");
	private Label vehicletypeValLabel = new Label();
	
	private Label driverLabel = new Label("Driver");
	private Label drivervalLabel = new Label();
	
	private Label HeplerLabel = new Label("Hepler");
	private Label HeplervalLabel = new Label();
	
	private Label breakTimeLabel = new Label("Break Start Time");
	private Label breakTimevalLabel = new Label("");
	
	private Label breaklocLabel = new Label("Break Location");
	Textbox breaklocValTextBox = new Textbox();
	
	private Label breakendTimeLabel = new Label("End Time");
	private WDatetimeEditor dateendField = new WDatetimeEditor();
	//////
	public WVehicleTripLog()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 int StatusID =getStatusID();
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 createSelectionPanel();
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
	
	/*protected void initForm()
	{		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 int StatusID =getStatusID();
			 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			 createSelectionPanel();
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
	WPAttributeEditor1 productAttribute1=null;
	private GridTab m_mTab = null;
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		
		//Product Category
		MLookup pcat = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2020, DisplayType.TableDir);
		pcatField = new WTableDirEditor ("M_Product_Category_ID", false, false, true, pcat);
		pcatField.addValueChangeListener(this);
		
	///	M_Product_category_ID=Env.getContextAsInt(Env.getCtx(), "#M_Product_Category_ID");
		
		
		//  C_charge_ID
		//MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 9950, DisplayType.TableDir);
		//chargeSearch = new WTableDirEditor("C_Charge_ID", true, false, true, lookupBP);
		//chargeSearch.addValueChangeListener(this);
		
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
	

	/*
	 * 
	 * 
	 */
	public ArrayList productdata=new ArrayList();
	
	
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Trip Doc No");
		orgLabel.setTooltiptext(versionNo);
		dateLabel.setText("Date :");
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "Vehicle No"));
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);	
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		orgField.setReadWrite(true);
		orgField.setValue(AD_Org_ID);
		tripNoTextBox.setStyle("width:150px;Height:18px;font-weight: bold");
		tripNoTextBox.addEventListener(Events.ON_CHANGE, this);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(tripNoTextBox,1);
		
		
		vehicleValLabel.setValue("");
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(vehicleValLabel,1);
		vehicleValLabel.setStyle("width:150px;Height:18px;font-weight: bold");
		
		row1 = rows.newRow();
		row1.appendCellChild(vehicststusLabel,1);
		row1.appendCellChild(vehicststusvalLabel,1);
		row1.appendCellChild(vehicletypeLabel,1);
		row1.appendCellChild(vehicletypeValLabel,1);
		
		row1 = rows.newRow();
		row1.appendCellChild(driverLabel,1);
		row1.appendCellChild(drivervalLabel,1);
		row1.appendCellChild(HeplerLabel,1);
		row1.appendCellChild(HeplervalLabel,1);
		
		
		
		/*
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
		wareHouseField.setEnabled(true);
		row1.appendChild(wareHouseLabel);
		vehicleValLabel.setValue("");
		row1.appendChild(vehicleValLabel);
		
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
		
	
		row1 = rows.newRow();
		row1.appendChild(pcatLabel);
		row1.appendChild(pcatField.getComponent());
		pcatField.setReadWrite(true);
		//Date
		row1.appendChild(dateLabel);
		row1.appendChild(dateField.getComponent());
		dateField.addValueChangeListener(this);
		
		//charge
		
		//row1.appendChild(chargeLabel);
		//row1.appendChild(chargeSearch.getComponent());
		//chargeSearch.setReadWrite(true);
		
			
		//Description
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		grpSelectionPanel.appendChild(parameterPanel);
		rows = parameterLayout2.newRows();	
		row1 = rows.newRow();
		descLabel.setValue("Note:");
		desc = new Textbox();
		desc.setValue(""); 
		//desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendChild(descLabel);
		desc.setStyle("width:750px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendChild(desc);*/
		
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
		
		
		
		if(enRows !=null)
		{
			enRows.getChildren().clear();
		}

		if(enRow !=null)
		{
			enRow.getChildren().clear();
		}
		
		if(entryListPanel !=null)
		{
			entryListPanel.getChildren().clear();
		}
		
		enRow =enRows.newRow();
		
		enRow.appendCellChild(breakTimeLabel,1);
		enRow.appendCellChild(breakTimevalLabel,1);
		enRow.appendCellChild(dateField.getComponent(),1);
		
		breaklocValTextBox.setStyle("height:17px; width:200px");
		enRow.appendCellChild(breaklocLabel,1);
		enRow.appendCellChild(breaklocValTextBox,1);
		
		enRow.appendCellChild(breakendTimeLabel,1);
		enRow.appendCellChild(dateendField.getComponent(),1);
		
		grpSelectentry.getChildren().clear();
		grpSelectentry.appendChild(entryListPanel);
		//entryListPanel.setStyle("height:180px; width:100%; overflow:auto");
		entryListPanel.appendChild(entryLayout);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout2);
		grpSelectentry.appendChild(parameterPanel);
		rows = parameterLayout2.newRows();	
		row1 = rows.newRow();
		descLabel.setValue("Note:");
		descNote = new Textbox();
		descNote.setValue(""); 
		//desc.setWidth("250px");
		descNote.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		descNote.setStyle("width:750px;left:0%");
		parameterLayout2.setVisible(true);
		row1.appendCellChild(descNote,1);
		
		dateField.setReadWrite(false);
		breaklocValTextBox.setEnabled(false);
		dateendField.setReadWrite(false);
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	private void createMainPanel ()
	{

		System.out.println("createMainPanel()");
		productRow=null;
		data.clear();
		productList.clear();
		form.getChildren().clear();
		m_selectionList.clear();
		m_productList.clear();
		//m_qtyList.clear();
		//m_buttonGroups.clear();
		m_AvlQtyList.clear();
		m_attributesetInsList.clear();
		m_MovQtyList.clear();
		m_ChargeList.clear();
		summaryMap.clear();
		chargeKeyNamePair=null;
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(grpSelectentry);
		
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Trip History"));
		grpSelectProd.getChildren().clear();
		
		grpSelectProd.appendChild(title);
		
		//Object orgFieldValue = orgField.getValue();
		
	//	if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		//{
			
		//}		
		//else
		//{
			confirmPanel.setEnabled("Ok", true);
		//}

	}	//	createMainPanel

	
	public void addProductLines ()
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

		productList=getProductList();
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("Serial");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);

			t=new Label("Break Start");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Location");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);
			t=new Label("Break End");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Total Break (HH:mm:SS)");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);
			
			t=new Label("Note");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,1);

			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);

			for (int i = productList.size()-1; i >=0; i--)
			{
				Vector productLine=(Vector)productList.get(i);
				productRow =productRows.newRow();
				
				Label label = new Label("Break "+(i+1)+" :");
				productRow.appendCellChild(label,1);
				
				String startdate=(String)productLine.get(0); 
				label = new Label(startdate);
				productRow.appendCellChild(label,1);
				
				String loc=(String)productLine.get(1); 
				label = new Label(loc);
				productRow.appendCellChild(label,1);
				
				String enddate=(String)productLine.get(2); 
				label = new Label(enddate);
				productRow.appendCellChild(label,1);
				
				String time=(String)productLine.get(4); 
				label = new Label(time);
				productRow.appendCellChild(label,1);
				
				String note=(String)productLine.get(3); 
				label = new Label(note);
				productRow.appendCellChild(label,1);
			}

			//productListPanel.appendChild(summaryLayout);
		}
	}

	ArrayList data=new ArrayList();
	int T_Vehicle_TripLog_ID=0;
	public ArrayList getProductList()
	{
		IsstartTime=true;
		dateField.setVisible(true);
		T_Vehicle_TripLog_ID=0;
		breakTimevalLabel.setValue("");
		data.clear();
		String qryExt="";
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(	
		" select breaktime,breaklocation,datefinish,T_Vehicle_TripLog_ID,description,datefinish-breaktime from T_Vehicle_TripLog" +
		" where Vehicle_Trip_ID=" +Vehicle_Trip_ID+
		" order by breaktime");
		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				int count=0;
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    
					line.add(rs.getString(1));            
					line.add(rs.getString(2));      
					line.add(rs.getString(3));
					if(rs.getString(3)==null || rs.getString(3).length()<2){
						IsstartTime=false;
						T_Vehicle_TripLog_ID=rs.getInt(4);
						breaklocValTextBox.setValue(rs.getString(2));
						breakTimevalLabel.setValue(""+rs.getString(1));
					}
					line.add(rs.getString(5));
					line.add(rs.getString(6));
					data.add(line);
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

	
	
	String status="";
	String Vehicle_reg_no="";
	String Vehicle_type="";
	String driver="";
	String helper="";
	int Vehicle_info_ID=0;
	int Vehicle_Trip_ID=0;
	
	private void clearAll(){
		confirmPanel.setEnabled("Ok", false);
		status="";
		Vehicle_reg_no="";
		Vehicle_type="";
		driver="";
		helper="";
		Vehicle_info_ID=0;
		Vehicle_Trip_ID=0;
		dateField.setReadWrite(true);
		breaklocValTextBox.setEnabled(true);
		dateendField.setReadWrite(false);
		IsstartTime=true;
		T_Vehicle_TripLog_ID=0;
	}

	private void getTripInfo( String tripNo)
	{
		IsstartTime=true;
		dateField.setVisible(true);
		confirmPanel.setEnabled("Ok", false);
		status="";
		Vehicle_reg_no=" Vehicle Not Found";
		Vehicle_type="";
		driver="";
		helper="";
		Vehicle_info_ID=0;
		Vehicle_Trip_ID=0;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		StringBuffer sql = new StringBuffer("");
		sql = new StringBuffer("");
		sql.append(" select case when vt.process='N' then 'Running' else 'Trip Closed' end as status ," +
				"vi.Vehicle_reg_no,vi.Vehicle_type, bp.value||'-'||bp.name as driver," +
				" bp1.value||'-'||bp1.name as helper,vt.Vehicle_info_ID,Vehicle_Trip_ID from Vehicle_Trip vt" +
				" join Vehicle_info vi on (vi.Vehicle_info_ID=vt.Vehicle_info_ID)" +
				" join c_bpartner bp on (bp.c_bpartner_ID=vt.c_bpartner_ID)" +
				" left join c_bpartner bp1 on (bp1.c_bpartner_ID=vt.c_bpartnerhelper_ID)" +
				"  where vt.value='" +tripNo+"'"
				);
		////System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				if (rs.next())
				{
					
					status=rs.getString(1);
					if(status.compareTo("Running")==0){
						confirmPanel.setEnabled("Ok", true);
					}
					Vehicle_reg_no=rs.getString(2);
					Vehicle_type=rs.getString(3);
					driver=rs.getString(4);
					helper=rs.getString(5);
					Vehicle_info_ID=rs.getInt(6);
					Vehicle_Trip_ID=rs.getInt(7);
					
					 
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		//return cQty;
		
	}
	public void  relode(){

		dateField.setReadWrite(true);
		breaklocValTextBox.setEnabled(true);
		breaklocValTextBox.setValue("");
		descNote.setValue("");
		dateendField.setReadWrite(false);
		IsstartTime=true;
		String tripNo=tripNoTextBox.getValue();
		status="";
		Vehicle_reg_no="";
		Vehicle_type="";
		driver="";
		helper="";
		if(tripNo.length()<1){
			tripNoTextBox.setValue("");
			return;
		}
		getTripInfo(tripNo);
		vehicststusvalLabel.setValue(""+status);
		vehicletypeValLabel.setValue(""+Vehicle_type);
		drivervalLabel.setValue(""+driver);
		HeplervalLabel.setValue(""+helper);
		vehicleValLabel.setValue(""+Vehicle_reg_no);
		addProductLines();
		if(status.compareTo("Running")==0){
			if(IsstartTime){
				dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
				dateField.setVisible(true);
				breakTimevalLabel.setValue("");
				dateField.setReadWrite(true);
				breaklocValTextBox.setEnabled(true);
				dateendField.setReadWrite(false);
				dateendField.setValue(null);
				descNote.setEnabled(true);
			}
			else{
				dateendField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
				dateField.setVisible(false);
				dateField.setReadWrite(false);
				breaklocValTextBox.setEnabled(false);
				dateendField.setReadWrite(true);
				descNote.setEnabled(true);
			}
		}
		else{
			dateField.setVisible(true);
			breakTimevalLabel.setValue("");
			dateField.setReadWrite(false);
			dateField.setReadWrite(false);
			breaklocValTextBox.setEnabled(false);
			dateendField.setReadWrite(false);
			descNote.setEnabled(false);
		}
		
	}
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	KeyNamePair[] locatorKeyNamePair ;
	boolean IsstartTime=true;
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
		if (source == tripNoTextBox){
			relode();
			
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			try 
			{
				Timestamp DateTrx = (Timestamp)dateField.getValue();
				Timestamp dateend = (Timestamp)dateendField.getValue();
				if(T_Vehicle_TripLog_ID<1){
					if(DateTrx==null)
					{
						String isPeriodOpen="Break Start Time Not Found. <br>";
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
						return ;
					}
					
					String location=breaklocValTextBox.getValue();
					if (location == null ||  (location.length()<2)) {
						FDialog.error(m_WindowNo, form, "Error", "Enter location ");
						return ;
					}
				}
				else{
					if(dateend==null)
					{
						String isPeriodOpen="Break End Time Not Found. <br>";
						FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
						return ;
					}
				}
				
				if(Vehicle_info_ID<1){
					FDialog.error(m_WindowNo, form, "Error", "No Vehicle Found ");
					return ;
				}
				
				try {
					FDialog.ask(m_WindowNo, form,"", "Do You Want To Save ?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										triplog_save();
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
				catch (Exception e1) {
					
				}

//				boolean ask=FDialog.ask(m_WindowNo, form, "Confirmation?");
//				if(ask)
//				{	
//					triplog_save();
//				}
				
				
			} catch (Exception e1) 
			{
				e1.printStackTrace();
			}
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			try {
				FDialog.ask(m_WindowNo, form,"", "Are you sure you want to cancel this?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									SessionManager.getAppDesktop().closeActiveWindow();
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
					}
				});
			} 
			catch (Exception e1) {
				
			}
//			boolean ask=FDialog.ask(m_WindowNo, form, "Are you sure you want to cancel this ...?");
//			if(ask)
//			{	
//				SessionManager.getAppDesktop().closeActiveWindow();
//			}
			
			
		}
		else
		{
			System.out.println("AnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSEAnyThing ELSE");
			
			if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				//createMainPanel();
				enableOK();
			}
		}
	}	
	
	
//	String mInventory_DocNO="";
	private void triplog_save()throws Exception 
	{

		Timestamp DateTrx = (Timestamp)dateField.getValue();
		Timestamp dateend = (Timestamp)dateendField.getValue();
		String location=breaklocValTextBox.getValue();
		if(T_Vehicle_TripLog_ID<1){
			if(DateTrx==null)
			{
				String isPeriodOpen="Break Start Time Not Found. <br>";
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				return ;
			}
			
			
			if (location == null ||  (location.length()<2)) {
				FDialog.error(m_WindowNo, form, "Error", "Enter location ");
				return ;
			}
		}
		else{
			if(dateend==null)
			{
				String isPeriodOpen="Break End Time Not Found. <br>";
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				return ;
			}
		}
		if(Vehicle_info_ID<1){
			FDialog.error(m_WindowNo, form, "Error", "No Vehicle Found ");
			return ;
		}
	/////////	
		boolean iscommmit=true;
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			try
				{
					String description="";
					description=descNote.getValue();
					//for (int i = 0; i < m_selectionList.size(); i++)
					//{
					//if (isSelectionSelected(m_selectionList.get(i)))
					//{
						trx=null;
				       	trx = Trx.get(Trx.createTrxName(trxName), true);
				       	trx.start();
						if(trx.isActive())
					    {	
						     set_TrxName(trx.getTrxName());
						     X_T_Vehicle_TripLog re = new X_T_Vehicle_TripLog (Env.getCtx(), T_Vehicle_TripLog_ID ,get_TrxName());
						     if(T_Vehicle_TripLog_ID<1){
						    	 re.setVehicle_Trip_ID(Vehicle_Trip_ID);
							     re.setAD_Org_ID(AD_Org_ID);
							     re.setBreakTime(DateTrx);
							     re.setBreakLocation(location);
							     re.setDescription(description);
						     }
						     else{
						    	 re.setDateFinish(dateend);
						    	 re.setDescription(re.getDescription()+" "+description);
						     }
						     
						     if(!re.save())
						     {
						    	 iscommmit=false;
						     }
						     if(iscommmit)
						     {
								trx.commit();
								FDialog.info(m_WindowNo, form, "Document saved.");
								relode();
						     }
							else
							{
								trx.rollback();
							}
						     
						     
						  }
						else
						{ // Transaction is not active
							iscommmit=false;
							System.out.println("Transaction has rollbacked");
							info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
							info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";
						}
				}
			catch (Exception e)
			   {
					try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						
					}
					
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(trx != null) 
				   {
					   trx.close();
					   trx=null;
				   }
			   }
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
					
				}
				else
				{
					AD_Org_ID=0;
				}
			}
	
			if((""+name).equals("M_Locator_ID"))
			{
				M_Locator_ID=Integer.parseInt((""+value));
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
		//##################### Start: T20 ##################
		/// original code blocked
		//Clients.showBusy("Processing...", true);
		Clients.showBusy("Processing...");
		//##################### End: T20 ####################
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		//##################### Start: T20 ##################
		/// original code blocked
		//Clients.showBusy(null, false);
		Clients.showBusy(null);
		//##################### End: T20 ####################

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
	private KeyNamePair[] getCharges(String a)
	{
		String sql = ""
			+"SELECT C_Charge_ID,Name  FROM  C_Charge  " +
					" ORDER BY Name";	
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Charge", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getCharges
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx
	
	public String get_TrxName()
	{
		return m_trxName;
	}



}