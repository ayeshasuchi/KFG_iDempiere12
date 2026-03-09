package org.sysnova.webui.apps.form;

import java.util.List;
import java.util.Map;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WAddProductEditor1;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.KFGProductionProcess;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MDocType;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.MRole;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.X_T_ProductionData;
import org.compiere.model.X_T_Product_Issue;
import org.compiere.model.Query;
import org.libero.process.CreatePPOrderIssueAndReceipt;
import org.sysnova.webui.factory.BirdMovement;
import org.compiere.model.Query;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.wf.MWorkflow;
//import org.eevolution.model.MPPMRP;
//import org.eevolution.model.MPPOrder;
//import org.eevolution.model.MPPOrderBOMLine;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.eevolution.model.MPPProductPlanning;
import org.eevolution.model.X_PP_Product_Planning;
import org.libero.model.MPPOrder;
import org.zkoss.zk.ui.Component;
import org.zkoss.zk.ui.HtmlBasedComponent;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

// @Ayesha
public class WBirdMovement extends BirdMovement implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	/**	Optional Transaction		*/
	private String	m_trxName = null;		
	/**	Logger */
	private static CLogger log = CLogger.getCLogger(WBirdMovement.class);		
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();/**	List of from selection		*/
	private ArrayList m_selectionList_to = new ArrayList();	/**	List of all selections	for move	*/		
	private ArrayList m_qtyList = new ArrayList();		/**	List of from_loc quantities		*/
	private ArrayList m_qtyList_to = new ArrayList();		/**	List of to_loc quantities		*/	
	private ArrayList move_qtyList_to = new ArrayList();		/**	List of move quantities		*/
	private ArrayList total_qtyList = new ArrayList();		/**	List of to total quantities		*/
	private ArrayList from_production_id = new ArrayList();		/**	List of from production data		*/
	private ArrayList<Integer> Day_to = new ArrayList<Integer>();		/**	List of day in loc-2	*/
	private ArrayList Flock_to = new ArrayList();		/**	List of flock in loc-2	*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>(); 	/**	List of from MO products		*/	
	private ArrayList<String> ValueList = new ArrayList<String>(); 	/**	List of from MO products		*/	
	private ArrayList<Integer> m_productList_to = new ArrayList<Integer>(); 	/**	List of loc-2 MO products		*/
	private ArrayList<Integer> forderID = new ArrayList<Integer>(); 	/**	List of from MO id		*/
	private ArrayList<Integer> to_orderIDList = new ArrayList<Integer>(); 	/**	List of loc-2 MO products		*/	
	private ArrayList<Integer> from_attributesetList = new ArrayList<Integer>();/**	List of from attributesetinstance 		*/
	private ArrayList moveqtyList = new ArrayList();	/**	List of move quantities		*/	
	private ArrayList <Integer> from_DayList= new ArrayList<Integer> ();/**	List of day in loc-1	*/	
	private ArrayList <Integer> from_OrderList= new ArrayList<Integer> ();/**	List of day in loc-1	*/	
	private HashMap<Integer, Vector> From_MOData = new HashMap<Integer, Vector>();/**	List of from MO_Info	*/
	private HashMap<Integer, Vector> from_issueData=new HashMap<Integer, Vector>();/**	List of from issueData(first)		*/	
	private HashMap<Integer, Vector> to_issueData=new HashMap<Integer, Vector>();/**	List of loc-2 issueData(first)		*/
	//private ArrayList fdata2=new ArrayList();/**	List of all data of MO		*/	
	private ArrayList<String> From_Flock= new ArrayList<String>();/**	List of from flock	*/	
	private ArrayList data=new ArrayList();/**	List of all data of MO		*/
	private ArrayList data_to=new ArrayList();/**	List of all data of MO	in loc-2	*/	
	//private ArrayList Movedata=new ArrayList();/**	List of all data of MO		*/
	private ArrayList org=new ArrayList();
	private Button addButton=new Button("Add");	
	private HashMap<Integer, Integer> orderList = new HashMap<Integer, Integer>();
	//private ArrayList<Integer> orderList=new ArrayList<Integer>();	
	private ArrayList orderList_to=new ArrayList();		
	//private ArrayList<Vector> full_issueData=new ArrayList<Vector>();		
	private HashMap<Integer, Vector> MoveData=new HashMap<Integer, Vector>();		
	private HashMap<Integer, Vector> firstData=new HashMap<Integer, Vector>();	
	private String finishedProduct="";	
	private String MoveDataMsg="";	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();	
	private HashMap<Integer,Vector> To_locatorData = new HashMap<Integer,Vector>();
	
	private Vector To_locatorMOData = new Vector();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);	
	private VerticalBox selectionPanel = new VerticalBox();	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private WEditor orgField_to;
	private Groupbox MoveProdMainPanel = new Groupbox();
	private Groupbox MoveMainPanel = new Groupbox();		
	private Groupbox MoveProdSubPanel = new Groupbox();
	private Label locatorLabel = new Label();
	private Label locatorLabel_to = new Label();
	//private Label FlockLabel = new Label();
	private Groupbox grpSelectionPanel = new Groupbox();	
	private Groupbox grpSelectProd = new Groupbox();
	private Label orgLabel_to = new Label();	
	private String Product_ID="";
	
	ArrayList<Integer> Product_IDList = new ArrayList<Integer>();
	
	private String to_orderID="";	
	private Label From = new Label();
	private Label To = new Label();
	private String toLoc="";
	
	Row productColRow=null;
	MLookup lookupProduct=null;
	Panel productListPanel = new Panel();
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();	
	Grid MoveProductLayout = new Grid(); 
	Rows MoveProductRows = MoveProductLayout.newRows();	
	Grid MoveproductLayout = new Grid(); 
	Rows MoveproductRows = MoveproductLayout.newRows();
	////////////////////////////////////////////////////////////////////////
	/** MWindow                 */
	private GridWindow m_mWindow = null;	
	/** GridController          */
	//private ADTabpanel  m_gridController = null;
	/** MTab pointer            */
	private GridTab m_mTab = null;	
	
	Trx trx = null;	
	Properties ctx = Env.getCtx();	
	WPAttributeEditor1 productAttribute=null;	
	GridField m_gridField=null;	
    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();	
	private Listbox wareHouseField_to = new Listbox();
	private Listbox locatorField_to = new Listbox();	
	private Label wareHouseLabel = new Label();
	private Label wareHouseLabel_to = new Label();
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int ad_warehouse_id=0;	
	private int AD_Org_ID_to=0;
	private int M_Locator_ID_to=0;
	private int ad_warehouse_id_to=0;

	Row productRow=null;
	Row MoveProductRow=null;
	//Row MoveproductRow=null;
	//Groupbox MoveProductListPanel=new Groupbox();
	//Row DOCColRow=null;
	//Panel DOCListPanel = new Panel();
	private String info="";
	private String shortage_msg="";
	int M_Production_ID=0;
	int statusID=0; 
	boolean isSave=false;
	boolean is=false;
	boolean isEntered=false;	
	//	int week=0;
	String versionNo="v 1";
			//1.4.1 2010/12/21"; 
	
	/////////////////////////////////////////////////////////////
	
	public WBirdMovement()
	{
		log.info("");
		try
		{
			Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			
			int StatusID =getStatusID();
			System.out.println("StatusID::"+StatusID);
			 
			if(StatusID==0)
			{	 
				createSelectionPanel();
			}
			else if(StatusID==1)
			{
				createSelectionPanel1();	 
			}
			else if(StatusID==2)
			{
				createSelectionPanel2();
			}
			createMainPanel(); //Center
			// ToPanel();			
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
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();		
				
		if (m_selectionList != null)
			m_selectionList.clear();
		
		if (m_selectionList_to != null)
			m_selectionList_to.clear();
			
		if (m_productList != null)
			m_productList.clear();	
		
		if (m_productList_to != null)
			m_productList_to.clear();	
		
		if (productListPanel != null)
			productListPanel.getChildren().clear();	
		
		if (productRows != null)
			productRows.getChildren().clear();	
		
		if (productRow != null)
			productRow.getChildren().clear();	
						
		if (m_qtyList != null)
			m_qtyList.clear();
		
		if (m_qtyList_to != null)
			m_qtyList_to.clear();
		
		if (orderList != null)
			orderList.clear();
		
		if (orderList_to != null)
			orderList_to.clear();
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();		
		
		if (data != null)
			data.clear();
		
		if (data_to != null)
			data_to.clear();
		
		if (To_locatorData != null)
			To_locatorData.clear();
		
		if (from_DayList != null)
			from_DayList.clear();
		
		if (Flock_to != null)
			Flock_to.clear();		
		
		if (From_Flock!= null)
			From_Flock.clear();
		
		if (move_qtyList_to != null)
			move_qtyList_to.clear();
		
		if (total_qtyList != null)
			total_qtyList.clear();
		
		if (Day_to != null)
			Day_to.clear();
		 
		if (from_attributesetList != null)
			from_attributesetList.clear();
		
		if (moveqtyList != null)
			moveqtyList.clear();	
		
		if (MoveData !=null)
			MoveData.clear();
		
		if(firstData !=null)
			firstData.clear();

		if(to_issueData !=null)
			to_issueData.clear();			
	}	//	dispose
		
	
	/********************shed 2 dispose********************/
	
	public void dispose1()
	{
		
		for (int i=0;i<m_selectionList.size();i++)
		{
			Checkbox cb = (Checkbox) m_selectionList.get(i);			
			cb.setSelected(false);				
			Textbox t= (Textbox) moveqtyList.get(i);
			t.setValue("0");
			t.setEnabled(false);
		}
		
	/*	if(m_selectionList_to.size()>0)
		{
			for (int i=0;i<m_selectionList.size();i++)
			{
				Checkbox cb = (Checkbox) m_selectionList.get(i);			
				cb.setSelected(false);				
				Textbox t= (Textbox) moveqtyList.get(i);
				t.setValue("0");
				t.setEnabled(false);
			}
		}
	*/			
		if (data_to != null)
			data_to.clear();		
		
		if (m_selectionList_to != null)
			m_selectionList_to.clear();				
		
		if (m_productList_to != null)
			m_productList_to.clear();					
		
		if (m_qtyList_to != null)
			m_qtyList_to.clear();		
		
		if (orderList_to != null)
			orderList_to.clear();					
		
		if (data_to != null)
			data_to.clear();
		
		if (To_locatorData != null)
			To_locatorData.clear();
		
		if (MoveData != null)
			MoveData.clear();
					
		if(Flock_to != null)
			Flock_to.clear();
				
		if(move_qtyList_to != null)
			move_qtyList_to.clear();
		
		if(total_qtyList != null)
			total_qtyList.clear();
		
		if(Day_to != null)
			Day_to.clear();	
	}
	
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
				
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);  //  Organization	
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		org.add(orgField);
		orgField_to = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField_to.addValueChangeListener(this);
		org.add(orgField_to);
		
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));    // Date set to Login Date
		
		int status_id=0;
		
		for (int i = 0; i < orgLookup.getSize(); i++)
	    {
           Object obj = orgLookup.getElementAt(i);
          
           if (obj instanceof KeyNamePair)
           {         	
                KeyNamePair lookupKNPair = (KeyNamePair) obj;
                int y=lookupKNPair.getKey();
	            if(orgLookup.getSize()==2 && y!=-1)
	            {
	            	AD_Org_ID=lookupKNPair.getKey();
	            	  
	            	AD_Org_ID_to=lookupKNPair.getKey();
	            }
	            else
	            {
	              	//System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
	            }
          	}
	    }
		
		if(AD_Org_ID!=0)
		{
			KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
			
			if(keyNamePair!=null && keyNamePair.length==2)
			{
				status_id=2;
			}
			else
			{
				status_id=1;
			}
		}
		else
		{
			status_id=0; 
		}
		setStatusID(status_id);
	}   //  dynParameter
		
	/**************************************************************************
	 * 	Create Selection Panel
	 */	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization:");
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		From.setValue("From:");
		To.setValue("To:");
		orgLabel_to.setValue("Organization:");
		orgLabel_to.setTooltiptext(versionNo); 
		locatorLabel_to.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel_to.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
				
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
				
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("80%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
			
		/* from    */
		row1 = rows.newRow();
		
		row1.appendCellChild(From);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,1);
		wareHouseField.setWidth("200px");
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		locatorField.setWidth("200px");
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
				
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);				
		
		/* to    */
		row1 = rows.newRow();
		
		row1.appendCellChild(To);
		row1.appendCellChild(orgLabel_to,1);
		row1.appendCellChild(orgField_to.getComponent(),2);
		
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair1 = getWareHouses("0");
		wareHouseField_to.setRows(1);
		wareHouseField_to.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair1.length; i++)
		{
			wareHouseField_to.appendItem(wareHouseKeyNamePair1[i].getName(), wareHouseKeyNamePair1[i]);
		}
		row1.appendCellChild(wareHouseLabel_to,1);
		wareHouseField_to.setWidth("200px");
		row1.appendCellChild(wareHouseField_to,2);
		wareHouseField_to.addEventListener(Events.ON_SELECT, this);
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair1 = getLocators1("0");
		locatorField_to.setRows(1);
		locatorField_to.setMold("select");
		
		for (int i = 0; i < locatorKeyNamePair1.length; i++)
		{
			locatorField_to.appendItem(locatorKeyNamePair1[i].getName(), locatorKeyNamePair1[i]);
		}

		row1.appendCellChild(locatorLabel_to,1);
		locatorField_to.setWidth("200px");
		row1.appendCellChild(locatorField_to,2);
		locatorField_to.addEventListener(Events.ON_SELECT, this);

		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	
	private void createSelectionPanel1()
	{		
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		From.setValue("From:");
		To.setValue("To:");
		orgField_to.setReadWrite(false);
		orgField_to.setValue(AD_Org_ID_to);

		wareHouseLabel.setValue("WareHouse");
		orgLabel_to.setValue("Organization:");
		orgLabel_to.setTooltiptext(versionNo); 
		locatorLabel_to.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel_to.setValue("WareHouse");
		
		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("80%");		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();					
		/* from */
		row1 = rows.newRow();
		row1.appendCellChild(From);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
			
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		int wareHouseId=0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}	
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);			
			if(wareHouseKeyNamePair[1].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[1].getKey();
			}
		}
		row1.appendCellChild(wareHouseLabel,1);
		wareHouseField.setWidth("200px");
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
				
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}		
		if(locatorKeyNamePair!=null && locatorKeyNamePair.length >1)
		{	
			locatorField.setSelectedIndex(0);
		}
		row1.appendCellChild(locatorLabel,1);
		locatorField.setWidth("200px");
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		/*	row1 = rows.newRow();		
		row1.appendChild(dateLabel);
		row1.appendChild(dateField.getComponent()); */					
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);		
		/* to */
		row1 = rows.newRow();
		
		row1.appendCellChild(To);
		row1.appendCellChild(orgLabel_to,1);
		row1.appendCellChild(orgField_to.getComponent(),2);		
		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair1 = getWareHouses(""+AD_Org_ID_to);
		wareHouseField_to.setRows(1);
		wareHouseField_to.setMold("select");
		
		int wareHouseId1=0;		
		for (int i = 0; i < wareHouseKeyNamePair1.length; i++)
		{
			wareHouseField_to.appendItem(wareHouseKeyNamePair1[i].getName(), wareHouseKeyNamePair1[i]);
		}
		row1.appendCellChild(wareHouseLabel_to,1);
		wareHouseField_to.setWidth("200px");
		row1.appendCellChild(wareHouseField_to,2);
		wareHouseField_to.addEventListener(Events.ON_SELECT, this);
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair1 = getLocators1(""+wareHouseId1);
		locatorField_to.setRows(1);
		locatorField_to.setMold("select");
		for (int i = 0; i < locatorKeyNamePair1.length; i++)
		{
			locatorField_to.appendItem(locatorKeyNamePair1[i].getName(), locatorKeyNamePair1[i]);
		}

		row1.appendCellChild(locatorLabel_to,1);
		locatorField_to.setWidth("200px");
		row1.appendCellChild(locatorField_to,2);
		locatorField_to.addEventListener(Events.ON_SELECT, this);
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel1

			
	private void createSelectionPanel2()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		From.setValue("From:");
		To.setValue("To:");
		orgField_to.setReadWrite(false);
		orgField_to.setValue(AD_Org_ID_to);

		wareHouseLabel.setValue("WareHouse");
		orgLabel_to.setValue("Organization:");
		orgLabel_to.setTooltiptext(versionNo); 
		locatorLabel_to.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel_to.setValue("WareHouse");
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("80%");
		//parameterLayout.setHeight("100%");
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		/*   from */
		row1 = rows.newRow();
		row1.appendCellChild(From);
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int wareHouseId=0;
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				ad_warehouse_id=wareHouseId;
			}
		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		wareHouseField.setWidth("200px");
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
						
		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLocator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		locatorField.setWidth("200px");
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		/*	row1 = rows.newRow();		
		row1.appendChild(dateLabel);
		row1.appendChild(dateField.getComponent()); */
				
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		/* to */
		row1 = rows.newRow();
		
		row1.appendCellChild(To);
		row1.appendCellChild(orgLabel_to,1);
		row1.appendCellChild(orgField_to.getComponent(),2);

		//row1 = rows.newRow();
		KeyNamePair[] wareHouseKeyNamePair1 = getWareHouses(""+AD_Org_ID_to);
		wareHouseField_to.setRows(1);
		wareHouseField_to.setMold("select");		
		int wareHouseId1=0;
		for (int i = 0; i < wareHouseKeyNamePair1.length; i++)
		{
			wareHouseField_to.appendItem(wareHouseKeyNamePair1[i].getName(), wareHouseKeyNamePair1[i]);
			if(wareHouseKeyNamePair1[i].getKey() !=-1)
			{
				wareHouseId1=wareHouseKeyNamePair1[i].getKey();
				ad_warehouse_id_to=wareHouseId1;
			}
		}
		if(wareHouseKeyNamePair1!=null && wareHouseKeyNamePair1.length >1)
		{	
			wareHouseField_to.setSelectedIndex(1);
		}
		wareHouseField_to.setEnabled(false);
		row1.appendCellChild(wareHouseLabel_to,1);
		wareHouseField_to.setWidth("200px");
		row1.appendCellChild(wareHouseField_to,2);
		wareHouseField_to.addEventListener(Events.ON_SELECT, this);
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair1 = getLocators1(""+wareHouseId1);
		locatorField_to.setRows(1);
		locatorField_to.setMold("select");
		for (int i = 0; i < locatorKeyNamePair1.length; i++)
		{
			locatorField_to.appendItem(locatorKeyNamePair1[i].getName(), locatorKeyNamePair1[i]);
		}
		row1.appendCellChild(locatorLabel_to,1);
		locatorField_to.setWidth("200px");
		row1.appendCellChild(locatorField_to,2);
		locatorField_to.addEventListener(Events.ON_SELECT, this);	
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel2

		
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		log.config(": " + "Data Entry");
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_selectionList_to.clear();
		m_productList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		From_Flock.clear();
		from_DayList.clear();
		finishedProduct = "";	
		MoveData.clear();
		firstData.clear();
		data_to.clear();
		data.clear();
		from_issueData.clear();
		orderList.clear();
		moveqtyList.clear();	
		from_attributesetList.clear();
		Flock_to.clear();
		to_issueData.clear();
		To_locatorData.clear();
		
		grpSelectProd.setWidth("47%");
		grpSelectProd.setStyle("position:absolute; overflow:auto");
		ToPanel();   //issue product 				
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(MoveProdMainPanel);
		form.appendChild(confirmPanel);
		confirmPanel.setStyle("boder: normal;position:absolute; top:80%; left: 80%;soverflow:auto");		
		Caption title = new Caption("From");
		title.setStyle("font color='red'");
		
		if(grpSelectProd != null)
		{
			grpSelectProd.getChildren().clear();
		}		
		grpSelectProd.appendChild(title);
		
		if (M_Locator_ID  > 0 && ad_warehouse_id >0 && AD_Org_ID >0 )
		{	
			grpSelectProd.appendChild(title);
			display(M_Locator_ID,ad_warehouse_id,AD_Org_ID);
			enableOK();
		}		
	}	//	createMainPanel
	
	/**************************************************************************
	 * 	Create Extra product Panel.
	 */
	private void ToPanel() 
	{		
		if (MoveProductRows != null) 
		{
			MoveProductRows.getChildren().clear();
		}
		if (MoveProductRow != null) 
		{
			MoveProductRow.getChildren().clear();
		}
		if (MoveProdSubPanel != null)
		{
			MoveProdSubPanel.getChildren().clear();
		}
		if (MoveProdMainPanel != null)
		{
			MoveProdMainPanel.getChildren().clear();
		}
			
		MoveDataMsg="";
		MoveDataMsg=MoveDataMsg+"<b><font size=2><center>Issue Product</center></font></b>"
				+ "<table border='1'>" ;
							
		MoveProdMainPanel.getChildren().clear(); 			
		Caption title = new Caption("MoveData");
		title.setStyle("font color='green'");
		MoveProdMainPanel.appendChild(title);		
		form.appendChild(MoveProdMainPanel); 		
		//confirmPanel.setStyle("boder: normal;position:absolute; overflow:auto");
		//MoveProdMainPanel.setStyle(" font-style:oblique;position:absolute;left:52%; width:45%;top:22.2%; right:0.1%;overflow:auto;");
		MoveProdMainPanel.setStyle(" font-style:oblique;position:absolute;left:49%;width:49%; right:0.2%;overflow:auto;");		
		/*	Collection<Vector> values = To_locatorData.values(); //all values        
		//Creating an ArrayList of values 		
		ArrayList<Vector> data_to = new ArrayList<Vector>(values);
		MoveData=data_to;*/				
		/*if (M_Locator_ID_to  > 0 && ad_warehouse_id_to >0 && AD_Org_ID_to >0 && data_to.size()>0 )
		{				
			MoveProdMainPanel.appendChild(MoveProductLayout);		
			display_to(data_to);
			enableOK();
		}*/		
		if (M_Locator_ID_to  > 0 && ad_warehouse_id_to >0 && AD_Org_ID_to >0 && To_locatorData.size()>0)
		{				
			MoveProdMainPanel.appendChild(MoveProductLayout);			
			display(To_locatorData);
			enableOK();
		}				
	}

	private void display(HashMap<Integer, Vector> To_locatorData)
	{
		MoveProductRow= MoveProductRows.newRow();						
		MoveProductRow.setStyle("background-color:  #b3e5fc ;font-weight:bold;height:50px");
		MoveProductRow.appendCellChild( new Label("Manufacturing Order"),2);
		MoveProductRow.appendCellChild( new Label("Product"),1);				
		MoveProductRow.appendCellChild( new Label("Day"),1);
		MoveProductRow.appendCellChild( new Label("Flock"),1);
		MoveProductRow.appendCellChild( new Label("Available Qty"),1);
		MoveProductRow.appendCellChild( new Label("Move Qty"),1);
		MoveProductRow.appendCellChild( new Label("Total Qty"),1);
		
		
		TreeMap<Integer, Vector> sorted = new TreeMap<Integer, Vector> (); 
        sorted.putAll(To_locatorData); 
		
		Iterator hmIterator = sorted.entrySet().iterator(); 			  
	    while (hmIterator.hasNext()) 
	    {
	    	Map.Entry mapElement = (Map.Entry)hmIterator.next();
		    int m_product_id = Integer.valueOf(mapElement.getKey()+"").intValue();
		    MProduct product = new MProduct(Env.getCtx(),m_product_id, null);
		    
		    Vector toLocData= (Vector) mapElement.getValue();		    
			int  order_id = Integer.valueOf(toLocData.get(1)+"").intValue();
			int day = Integer.valueOf(toLocData.get(5)+"").intValue();
			String flock = toLocData.get(2)+"";
			int production_id = Integer.valueOf(toLocData.get(4)+"").intValue();
			BigDecimal availQty= (BigDecimal) toLocData.get(6);
			availQty= executeQuantityQuery(M_Locator_ID_to,ad_warehouse_id_to,AD_Org_ID_to,order_id,production_id,flock,m_product_id);		
			BigDecimal move= (BigDecimal) toLocData.get(7);
			BigDecimal tQty= availQty.add(move);

			MoveProductRow= MoveProductRows.newRow();	
			if(order_id>0 ) {
				MPPOrder order = new MPPOrder(Env.getCtx(),order_id, null);	
				Label labelorder = new Label(order.getDocumentNo());
				//labelorder.setWidth("30px");
				MoveProductRow.appendCellChild(labelorder,2); // mo	
			}
			else
			{
				Label labelorder = new Label("");
				//labelorder.setWidth("30px");
				MoveProductRow.appendCellChild(labelorder,2); // mo	
			}
			
			String value= product.getValue();				
			String pvalue = value.substring(0,(value.length())-3);					
			String str = String.format("%03d", day); 
			Label labelprod = new Label(pvalue+str);
			//labelprod.setWidth("30px");
			MoveProductRow.appendCellChild(labelprod,1); // product
		
			Label Day_to_loc = new Label();
			Day_to_loc.setValue(day+"");
			Day_to_loc.setWidth("30px");
			MoveProductRow.appendCellChild(Day_to_loc,1); //to_Day
			
			Label fl = new Label(flock+"");
			//fl.setWidth("30px");
			MoveProductRow.appendCellChild(fl,1); //flock
			Flock_to.add(fl);
			
			Label m_qty = new Label();				
			m_qty.setValue(availQty.setScale(0,BigDecimal.ROUND_UNNECESSARY)+"");				
			m_qty.setWidth("30px");
			MoveProductRow.appendCellChild(m_qty,1); //available qty
			
			Label moveQty = new Label();
			moveQty.setValue(move.setScale(0,BigDecimal.ROUND_UNNECESSARY)+"");
			moveQty.setWidth("30px");
			MoveProductRow.appendCellChild(moveQty,1); //move qty

			Label totalQty = new Label();
			totalQty.setValue(tQty.setScale(0,BigDecimal.ROUND_UNNECESSARY)+"");
			totalQty.setWidth("30px");
			MoveProductRow.appendCellChild(totalQty,1); //total qty
	    }
	}

	/**
	 * Display MO order
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 */


	private void display(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID)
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
		//productListPanel.setStyle("height:180px; width:100%; right:0.5%; overflow:auto");
		
		productListPanel.setStyle("width:100%; right:0.5%; overflow:auto");
		productListPanel.appendChild(productLayout);
		grpSelectProd.appendChild(productListPanel);		
		data.clear();
		From_MOData.clear();
		orderList.clear();
		
		executeFormLocatorQuery(m_Locator_ID,ad_warehouse_id,ad_Org_ID); 	
				
		if(data != null && data.size() > 0)
		{
			productRow =productRows.newRow();
			productRow.setStyle("background-color: #b3e5fc ; font-weight:bold;height:50px");//text-align:center;");  
			
			Label lbl = new Label("Select");
			//lbl.setWidth("15px");
			lbl.setStyle("font-weight:bold");
			productRow.appendCellChild(lbl,1);
			
			Label lblMO =new Label("Manufacturing Order");
			//lblMO.setWidth("20px");
			lblMO.setStyle("font-weight:bold");
			productRow.appendCellChild(lblMO,2);

			Label lblProduct =new Label("Product");
			//lblProduct.setWidth("40px");
			lblProduct.setStyle("font-weight:bold");
			productRow.appendCellChild(lblProduct,1);
			
			Label lblDay = new Label("Day");
			//lblDay.setWidth("30px");
			lblDay.setStyle("font-weight:bold");
			productRow.appendCellChild(lblDay,1);
			
			Label lblFlock = new Label("Flock");
			//lblFlock.setWidth("30px");
			lblFlock.setStyle("font-weight:bold");
			productRow.appendCellChild(lblFlock,1);
			
			Label lblAvailableQty = new Label("Available Qty");
			//lblAvailableQty.setWidth("30px");
			lblAvailableQty.setStyle("font-weight:bold");
			productRow.appendCellChild(lblAvailableQty,1);

			Label lblMove = new Label("Move Qty");
			//lblMove.setWidth("30px");
			lblMove.setStyle("font-weight:bold");
			productRow.appendCellChild(lblMove,1);
		
			for (int i = 0; i < data.size(); i++)
			{
				Vector productLine=(Vector)data.get(i);
				int prod_id= Integer.valueOf( productLine.get(0)+"").intValue();
				int order_id= Integer.valueOf( productLine.get(1)+"").intValue();
				int production_id= Integer.valueOf( productLine.get(5)+"").intValue();
				String flockNO = productLine.get(3)+"";				
				BigDecimal availableQty= executeQuantityQuery(m_Locator_ID,ad_warehouse_id,ad_Org_ID,order_id,production_id,flockNO,prod_id);
				addDisplay(productLine,availableQty.setScale(0));			
			}												
		}				
	}
	
	//@AvailableQty
	private BigDecimal executeQuantityQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID, int orderID, int production_id, String flock, int prod_id)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal Qty= Env.ZERO;
		
		String sql = "	select COALESCE(issue.qty,0),COALESCE(t.mortalityqty,0) "
					+"	from pp_order p "
					+"	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
					+"	join t_product_issue issue on(issue.t_productiondata_id=t.t_productiondata_id) "
					+"	where p.m_warehouse_id ="+ad_warehouse_id  
					+"	and p.ad_client_id="+AD_Client_ID+" and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id="+m_Locator_ID +" and t.description='FlockInitialization' " 
					+"	and p.pp_order_id= "+orderID+"	and t.isprocessed='N' and t.flock ='"+flock+ "' and t.m_product_id = "+prod_id
					+" 	and issue.description = 'FlockInitialization'";
		
		System.out.println("sql"+sql);		
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Qty= rs.getBigDecimal(1).subtract(rs.getBigDecimal(2));
			}			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		/******************** other quantity ,mortalityqty,saleQty, moveQty*************************/
		String sql2 =" select COALESCE(sum(mortalityqty),0), COALESCE(sum(saleqty),0), COALESCE(sum(movementqty),0) "
					+"	from pp_order p "
					+"	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
					+"	where p.m_warehouse_id ="+ad_warehouse_id  
					+"	and p.ad_client_id="+AD_Client_ID+" and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id= "+m_Locator_ID 
					+"	and p.pp_order_id="+ orderID 
					+"  and t.isprocessed='Y' "
					+"  and t.description != 'FlockInitialization' "
					+"  and t.flock ='"+flock+"' and t.m_product_id = "+prod_id;
				
		System.out.println("sql"+sql2);		
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql2.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(3).signum()<0 )
				{
					Qty =Qty.add(rs.getBigDecimal(3));
					Qty=Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2)));
				}
				else
				{
					Qty =Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2))).add(rs.getBigDecimal(3));
				}
			}			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}		
		return Qty;		
	}
	/**
	 * single MO Data
	 * @param productLine
	 */
	private void addDisplay(Vector productLine,BigDecimal Available_BirdQty)
	{				
		int prod_id= Integer.valueOf( productLine.get(0)+"").intValue();
		MProduct product = new MProduct(Env.getCtx(),prod_id,null);
		//	BigDecimal Available_BirdQty = (BigDecimal) productLine.get(2);
		int order_id= Integer.valueOf( productLine.get(1)+"").intValue();
		int from_Day =Integer.valueOf( productLine.get(2)+"").intValue();
		String flock=productLine.get(3)+"";		
		int attributesetinstance_id= Integer.valueOf( productLine.get(4)+"").intValue();		
		from_attributesetList.add(attributesetinstance_id);  //from attribute
		String value= product.getValue();
		
		productRow =productRows.newRow();	
				
		boolean selected = true;		
		Checkbox cb = new Checkbox();
		String groupName = String.valueOf(productLine.get(0));
		Radiogroup group = (Radiogroup)m_buttonGroups.get(groupName);
			
		if (group == null)
		{
			log.fine("ButtonGroup=" + groupName);
			group = new Radiogroup();
			m_buttonGroups.put(groupName, group);
			cb.setSelected(false);
			cb.setEnabled(true);
			cb.addActionListener(this);	
		}
		else
		{
			group.appendChild(cb);
			cb.setSelected(false);
			cb.setEnabled(true);
			cb.addActionListener(this);	
			selected = false;				
		}
		cb.addEventListener(Events.ON_CLICK, this);
		m_selectionList.add(cb);
		cb.setWidth("15px");
		productRow.appendCellChild(cb,1); //select
		
		MPPOrder order = new MPPOrder(Env.getCtx(),order_id, get_TrxName());
		Label labelorder = new Label(order.getDocumentNo());
		//labelorder.setWidth("20px");
		productRow.appendCellChild(labelorder,2); // from mo
		from_OrderList.add(order_id);
				
		String pvalue = value.substring(0, (value.length()) - 3);
		String str = String.format("%03d", from_Day);		
		Label labelprod = new Label(pvalue+str);
		//labelprod.setWidth("30px");
		productRow.appendCellChild(labelprod,1); // product
		m_productList.add(prod_id);
		ValueList.add(value);
		
		Label labelday = new Label(from_Day+"" );
		//labelday.setWidth("30px");
		productRow.appendCellChild(labelday,1); // from_Day
		from_DayList.add(from_Day);
		
		Label labelf = new Label(flock);
		//labelf.setWidth("30px");
		productRow.appendCellChild(labelf,1); // flock
		From_Flock.add(flock);
				
		Label m_qty = new Label();
		m_qty.setValue(Available_BirdQty.toString());
		m_qty.setWidth("30px");
		productRow.appendCellChild(m_qty,1); //available qty
		//m_qty.setReadonly(true);
		m_qtyList.add(m_qty);
				
		Textbox moveqty =  new Textbox();
		moveqty.setWidth("50px");
		moveqty.setEnabled(false);
		moveqty.setValue("0");
		productRow.appendCellChild(moveqty,1); //mortality		
		moveqty.addEventListener(Events.ON_OK, this);
		moveqty.addEventListener(Events.ON_CHANGE, this);
		moveqtyList.add(moveqty);	
	}

	/**  Find data of MO 
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 */
	private void executeFormLocatorQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID)
	{	
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Product_ID="";
		Product_IDList.clear();
		
		String sql = "select  t.m_product_id, t.pp_order_id, split_part(m.description,'_',1) as flock, t.m_attributesetinstance_id, "
					+"	t.t_productiondata_id, (select max(day) from  t_productiondata  "
					+"	where flock= t.flock and m_product_id =  t.m_product_id and pp_order_id= t.pp_order_id) as day"
					+"	from pp_order p join t_productiondata t on(p.pp_order_id=t.pp_order_id)  "
					+"	join  m_attributesetinstance m on( t.m_attributesetinstance_id= m.m_attributesetinstance_id) "
					+"	where p.m_warehouse_id ="+ad_warehouse_id
					+"	and p.docstatus ='CO' and p.isActive='Y' "
					+"	and p.ad_client_id= "+AD_Client_ID
					+"	and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id= "+m_Locator_ID
					+"	and  t.description='FlockInitialization'  and t.isprocessed='N' "
					+"	group by t.flock, p.pp_order_id, p.m_product_id, p.qtyordered,split_part(m.description,'_',1),t.t_productiondata_id "
					+"	order by t.flock,t.m_product_id ";
			
		System.out.println("MoveDataFromLocator_sql"+sql);
		
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				line.add(rs.getInt(1)); //m_prouct_id	0
				line.add(rs.getInt(2));//order_id	1
				line.add(rs.getInt(6));//from_Day	2
				line.add(rs.getString(3));//flock	3
				line.add(rs.getInt(4));//m_attributesetinstance_id	4
				line.add(rs.getInt(5));//t_productiondata_id		5
				Product_ID=Product_ID+rs.getInt(1)+","	;	
				
				Product_IDList.add(rs.getInt(1));
				
				data.add(line);					
			}
			if(!Product_ID.equals("")){
				Product_ID=Product_ID.substring(0, Product_ID.length()-1);
			}
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}				
	}
		
	/**  Find data of MO 
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 * @param m_product_id 
	 * @param fl 
	 * @param day2 
	 */
	private void executeQuery_to(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID,  int productIDList, int m_product_id)
	{	
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
					
		String sql = " select  t.m_product_id, t.pp_order_id, t.flock, t.m_attributesetinstance_id, "
					+"	t.t_productiondata_id,(select max(day) from  t_productiondata "
					+"	where flock= t.flock and m_product_id =  t.m_product_id and pp_order_id= t.pp_order_id) as day "
					+"	from pp_order p join t_productiondata t on(p.pp_order_id=t.pp_order_id)  "
					+"	where p.m_warehouse_id ="+ad_warehouse_id
					+"	and p.docstatus ='CO' "
					+"	and p.ad_client_id= "+AD_Client_ID
					+"	and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id= "+m_Locator_ID
					+"	and  t.description='FlockInitialization'  and t.isprocessed='N' "
					+"	and t.m_product_id = "+productIDList
					+"	order by t.m_product_id ";
		
		System.out.println("ToLocatorMove_sql"+sql);
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{			
				Vector<Object> line =new Vector<Object>();
				line.add(rs.getInt(1)); //product_id
				line.add(rs.getInt(2)); //order_id
				line.add(rs.getString(3)); //flock
				line.add(rs.getInt(4)); //m_attributesetInstance
				line.add(rs.getInt(5)); //t_productiondata
				line.add(rs.getInt(6));//day
				line.add(Env.ZERO);//avalQty
				line.add(Env.ZERO);//MoveQty
				To_locatorData.put(m_product_id,line); 
			}							
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}		
	}		
	
	
	
	
	/**  Find data of MO 
	 * @param m_Locator_ID
	 * @param ad_warehouse_id
	 * @param ad_Org_ID
	 * @param fl 
	 * @param day2 
	 */
	private int executeBomMO(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID,  int productID, String trxName)
	{	
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		int PP_Order_ID=0;
		
		String sql = " select  t.pp_order_id "
					+"	from pp_order p join t_productiondata t on(p.pp_order_id=t.pp_order_id)  "
					+"	where p.m_warehouse_id ="+ad_warehouse_id
					+"	and p.docstatus ='CO' "
					+"	and p.ad_client_id= "+AD_Client_ID
					+"	and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id= "+m_Locator_ID
					+"	and  t.description='FlockInitialization'  and t.isprocessed='N' "
					+"	and t.m_product_id = "+productID
					+"	order by t.m_product_id ";
		
		System.out.println("ToLocatorMove_sql"+sql);
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), trxName);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{						
				PP_Order_ID = rs.getInt(1); //order_id			
			}							
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return PP_Order_ID;
	}		
	
	/**
	 * Get value/product code from product_id
	 * @param prod_id
	 * 
	 */
	private String getvalue(int prod_id) 
	{		
		String value="";
		String sql = " select value from m_product where m_product_id="+prod_id;
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				value=rs.getString(1);					
			}			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}		
		return value;
	}

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);				
			enableOK();			
		}	//	JCheckBox or JRadioButton		
		else if (source == locatorField)
		{
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			locatorField_to.removeAllItems();
			wareHouseField_to.removeAllItems();
			Object value = "";
			orgField_to.setValue(value);
			dispose();
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();						
			}
			createMainPanel();
			enableOK();
		}
		else if (source == locatorField_to)
		{
			ListItem listitemLocator1 = locatorField_to.getSelectedItem();
			Object locatorFieldvalue1 =null;
			KeyNamePair locatorFieldKeyNamePair1 = null;		
			dispose1();
			if (listitemLocator1 != null)
			{
				locatorFieldKeyNamePair1 = (KeyNamePair)listitemLocator1.getValue();
				toLoc=locatorFieldKeyNamePair1.getName();
				locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
				M_Locator_ID_to=Integer.valueOf( locatorFieldvalue1+"").intValue();
						
			}	
			To_locatorData.clear();
			for(int i=0;i<Product_IDList.size();i++)
			{						
				int m_product_id= Product_IDList.get(i);
				MProduct product = new MProduct(Env.getCtx(),m_product_id, get_TrxName());	
				String Product_000 = product.getValue().substring(0, product.getValue().length()-3)+"000";							
				int bomlineProductID= getProductID(Product_000);	
				
				int bom_product_id= getBomProduct(bomlineProductID,null );
				
				executeQuery_to(M_Locator_ID_to,ad_warehouse_id_to,AD_Org_ID_to,bom_product_id,m_product_id);
			}						
			ToPanel();
			enableOK();
		}		
		else if (source == wareHouseField)
		{			
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorField.removeAllItems();
			//FlockField.removeAllItems();
			dispose();
			
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				if(ad_warehouse_id >0)
				{
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouse_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		}		
		else if (source == wareHouseField_to)
		{			
			ListItem listitemWareHouse1 = wareHouseField_to.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair1 = null;
			Object wareHouseFieldvalue1=null;
			locatorField_to.removeAllItems();
			//FlockField.removeAllItems();
			dispose1();
			
			if (listitemWareHouse1 != null)
			{
				wareHouseFieldKeyNamePair1 = (KeyNamePair)listitemWareHouse1.getValue();
				wareHouseFieldvalue1= wareHouseFieldKeyNamePair1.getKey();
				ad_warehouse_id_to=Integer.valueOf( wareHouseFieldvalue1+"").intValue();
				
				if(ad_warehouse_id_to >0)
				{
					KeyNamePair[] keyNamePair1 = getLocators1(""+ad_warehouse_id_to);
					locatorField_to.removeAllItems();
					for (int i = 0; i < keyNamePair1.length; i++)
					{
						locatorField_to.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
					}
				}
			}
		}						
		else if (source instanceof Textbox) 
		{			
			if ( moveqtyList.contains(source))
			{				
				int i= moveqtyList.indexOf(source);
				ListItem listitemLocator1 = locatorField_to.getSelectedItem();
				Object locatorFieldvalue1 =null;
				KeyNamePair locatorFieldKeyNamePair1 = null;                    
				if (listitemLocator1 != null)
				{
					locatorFieldKeyNamePair1 = (KeyNamePair)listitemLocator1.getValue();
					locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
					M_Locator_ID_to=Integer.valueOf( locatorFieldvalue1+"").intValue();
				}				
				if(M_Locator_ID_to <1)
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "select location for movement");
					return;
				}
										
				Textbox qty=(Textbox) moveqtyList.get(i);
				BigDecimal moveqty= new BigDecimal( qty.getValue());										
				Label fqty1=(Label) m_qtyList.get(i);
				BigDecimal fqty= new BigDecimal( fqty1.getValue()); //from available qty
					
				if(moveqty.compareTo(fqty)==1)
				{
					qty.setValue("");
					FDialog.error(m_WindowNo, form, "Move Qty should not be greater than Available Qty");
					return;
				}					
				if(moveqty.compareTo(Env.ZERO)==0)
				{
					qty.setValue("");
					FDialog.error(m_WindowNo, form, "Move Qty should not be 0");
					return;
				}
				int from_product_id=m_productList.get(i);
				MProduct Fproduct = new MProduct(Env.getCtx(),from_product_id, get_TrxName());		
				int from_order_id=from_OrderList.get(i);
				String from_flock= From_Flock.get(i);
				int from_day = from_DayList.get(i);
				BigDecimal From_availableQty = new BigDecimal(((Label)m_qtyList.get(i)).getValue());				
				String Product_000 = Fproduct.getValue().substring(0, Fproduct.getValue().length()-3)+"000";							
				int bomlineProductID= getProductID(Product_000);							
				int bomProductID= getBomProduct(bomlineProductID, null);
				int from_attributeset_id= from_attributesetList.get(i);
				
				if(To_locatorData.containsKey(from_product_id))
				{
					Vector toLocData = (Vector) To_locatorData.get(from_product_id);
					int  to_order_id = Integer.valueOf(toLocData.get(1)+"").intValue();
					int tday = Integer.valueOf(toLocData.get(5)+"").intValue();
					String to_flock = toLocData.get(2)+"";
					BigDecimal availableQty= (BigDecimal) toLocData.get(6);
					toLocData.set(7, moveqty);
					To_locatorData.put(from_product_id, toLocData);
					
					Vector line = new Vector();
					line.add(from_order_id);
					line.add(moveqty);
					line.add(From_availableQty);
					line.add(to_order_id);	
					line.add(from_flock);	
					line.add(availableQty);
					line.add(to_flock);		
					line.add(bomlineProductID);			
					line.add(bomProductID);	
					line.add(from_day);
					line.add(tday);
					line.add(from_attributeset_id);//11
					MoveData.put(from_product_id, line);					
				}
				else
				{
					Vector toLocData = new Vector();
					toLocData.add(from_product_id);
					toLocData.add(0);
					toLocData.add(from_flock);
					toLocData.add(0);
					toLocData.add(0);
					toLocData.add(from_day);
					toLocData.add(Env.ZERO);
					toLocData.add(moveqty);
					//toLocData.add(moveqty);
					To_locatorData.put(from_product_id, toLocData);
									
					Vector Moveinfo = new Vector();
					Moveinfo.add(from_order_id);
					Moveinfo.add(moveqty);
					Moveinfo.add(From_availableQty);
					Moveinfo.add(0);	
					Moveinfo.add(from_flock);
					Moveinfo.add(0);
					Moveinfo.add(from_flock);
					Moveinfo.add(bomlineProductID);			
					Moveinfo.add(bomProductID);	
					Moveinfo.add(from_day);
					Moveinfo.add(from_day);
					Moveinfo.add(from_attributeset_id);//11
					MoveData.put(from_product_id, Moveinfo);													
				}
				ToPanel();	
			}									
		}						
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{			
			if(isEntered==false) {
				isEntered=true;
				check();  //checkingStart
			}else
				return;
			
												
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed


	private void check() 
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
		
		ListItem listitemLocator1 = locatorField_to.getSelectedItem();
		Object locatorFieldvalue1 =null;
		KeyNamePair locatorFieldKeyNamePair1 = null;                    
		if (listitemLocator1 != null)
		{
			locatorFieldKeyNamePair1 = (KeyNamePair)listitemLocator1.getValue();
			locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
			M_Locator_ID_to=Integer.valueOf( locatorFieldvalue1+"").intValue();
		}				
		if(M_Locator_ID_to <1)
		{
			FDialog.error(m_WindowNo, form, "FillMandatory", "select location for movement");
			isEntered=false;
			return;
		}		
		String confirmation="<br><b><font size=2><center>Confirm Movement<center></font></b>"					
				+"<center><font size=1><center>Movement Data</center></font></b></b>"
				+ "<table border='1'>" +
				"<tr BGCOLOR='#87AFC7'>"
				+ "<td><font size=2>MO</font></td>"
				+ "<td><font size=2>Product</font></td>"
				+ "<td><font size=2>Locator</font></td>"
				+ "<td><font size=2>Available Qty </font></td>"
				+ "<td><font size=2>Movement Qty </font></td>"
				+ "</tr>";				 		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//for ( int i=0;i<m_selectionList_to.size();i++)
		for ( int location=0;location<m_selectionList.size();location++)
		{
			//int location=0;
			Vector moveInfo;
		/*	if(m_selectionList.contains(m_selectionList_to.get(i))){
				location=m_selectionList.indexOf(m_selectionList_to.get(i));
			}
			*/
			if(isSelectionSelected(m_selectionList.get(location)) ){	
				int product_id= m_productList.get(location); 
			
				if(MoveData.containsKey(product_id))
				{
					MProduct product = new MProduct(Env.getCtx(),product_id,null);				
					moveInfo= MoveData.get(product_id);
					BigDecimal t_avlQty =new BigDecimal( moveInfo.get(5)+"") ;//to_move qty
					BigDecimal t_moveQty =new BigDecimal( moveInfo.get(1)+"") ;//to_move qty
					int tday = Integer.valueOf(moveInfo.get(10)+"").intValue();
					
					
					MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), AD_Client_ID);
	                MAcctSchema as = acctschemas[0];
	                if(product.get_ID()>1) {
	                    String costingMethod = product.getCostingMethod(as);
	                    if (costingMethod == null)
	                    {
	                        throw new AdempiereException("No Costing Method For Product: "+product.getValue()+"-"+product.getName());
	                    }
	                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
	                        throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+product.getValue()+"-"+product.getName());
	                    }
	                    int M_AttributeSet_ID=product.getM_AttributeSet_ID();
	                    if(M_AttributeSet_ID<1) {
	                        throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+product.getValue()+"-"+product.getName()+" <br> Please contact with IT dept.");
	                    }
	                    if(product != null && product.get_ID()>1 && product.isItem()){
	                        BigDecimal cost=getCurrentcost(product,null);
	                        if(cost.signum()!=1 ){
	                            throw new AdempiereException("Product Standard Cost (Cost Element=Material) Not found. Product: " + product.getValue() + "-"+product.getName());
	                        }
	                    }
	                }
	                //Rifat End 
	                int product000ID = Integer.valueOf(moveInfo.get(7)+"").intValue();			
	                MProduct product2 = new MProduct(Env.getCtx(),product000ID,null);	
	                
	                
	                if(product2.get_ID()>1) {
	                    String costingMethod = product2.getCostingMethod(as);
	                    if (costingMethod == null)
	                    {
	                        throw new AdempiereException("No Costing Method For Product: "+product2.getValue()+"-"+product2.getName());
	                    }
	                    if (!MAcctSchema.COSTINGMETHOD_StandardCosting.equals(costingMethod)){
	                        throw new AdempiereException("COSTINGMETHOD_StandardCosting Mandatory For Product: "+product2.getValue()+"-"+product2.getName());
	                    }
	                    int M_AttributeSet_ID=product2.getM_AttributeSet_ID();
	                    if(M_AttributeSet_ID<1) {
	                        throw new AdempiereException("M_AttributeSet_ID setup Not Found For Product: "+product2.getValue()+"-"+product2.getName()+" <br> Please contact with IT dept.");
	                    }
	                    if(product2 != null && product2.get_ID()>1 && product2.isItem()){
	                        BigDecimal cost=getCurrentcost(product2,null);
	                        if(cost.signum()!=1 ){
	                            throw new AdempiereException("Product Standard Cost (Cost Element=Material) Not found. Product: " + product2.getValue() + "-"+product2.getName());
	                        }
	                    }
	                }
	                //Rifat End 
					if(t_moveQty.signum()<=0)					
					{
						FDialog.error(m_WindowNo, form, "Movement Qty cannot be 0");
						isEntered=false;
						return;
					}				
					if(t_moveQty.compareTo(t_avlQty)==1)					
					{
						//FDialog.error(m_WindowNo, form, "Movement Qty cannot be greater than available Qty");
						//return;
					}				
		    		int To_order_id = Integer.valueOf(moveInfo.get(3)+"").intValue();//to_order_id		    		
		    		MLocator lctr = new MLocator(Env.getCtx(),M_Locator_ID_to,null);
		    		MPPOrder order = new MPPOrder(Env.getCtx(),To_order_id,null);
		    		confirmation=confirmation+"<tr>";
		    		if(To_order_id>0){
						confirmation=confirmation+"<td><font size=1>"+order.getDocumentNo()+"</font></td>";
					}else{
						confirmation=confirmation+"<td><font size=1></font></td>";
	
		    		}
		    		String pvalue = product.getValue().substring(0, (product.getValue().length()) - 3);
					String str = String.format("%03d", tday); // 009
		    		
		    		
		    		confirmation=confirmation+ "<td><font size=1>"+(pvalue+str)+"</font></td>"				
							+ "<td><font size=1>"+lctr.getValue()+"</font></td>"
							+ "<td><font size=1>"+t_avlQty+"</font></td>"
							+ "<td><font size=1>"+t_moveQty+" </font></td>"	+ "</tr>";				
				}
			}
		}			
		confirmation=confirmation+"</table>";
			
		try {
			FDialog.ask(m_WindowNo, form,confirmation, new Callback<Boolean>() {
				
				@Override
				public void onCallback(Boolean result) 
				{
						if(result)
						{
							saveissue();
							isEntered=false;
						}else {
							isEntered=false;
							return;
						}
						if(isSave)
						{
							try	{
								SessionManager.getAppDesktop().closeActiveWindow();
							}catch (Exception e3) {
								System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
							}
						} 
				}
			});
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		/*
		boolean ask=FDialog.ask(m_WindowNo, form, confirmation);		
		if (ask){
			saveissue();
		}				
		if(isSave)
		{
			try	{
				SessionManager.getAppDesktop().closeActiveWindow();
			}catch (Exception e3) {
				System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
			}
		} 
		*/ 			
	}	
	/**
	 * save the extra product to the t_productiondata 
	 */
	
	private void saveissue()
	{		
		Boolean isCommit=true;
		Timestamp DateTrx = new Timestamp(System.currentTimeMillis());
		//Data extract stating...
		//Timestamp DateTrx = (Timestamp)dateField.getValue();		
		int AD_Org_ID = Integer.valueOf( orgField.getValue()+"").intValue();
		
		ListItem listitemLocator = locatorField.getSelectedItem();
		Object locatorFieldvalue =null;
		KeyNamePair locatorFieldKeyNamePair = null;                    
		if (listitemLocator != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
		}		
		int AD_Org_ID_to = Integer.valueOf( orgField.getValue()+"").intValue();
		
		ListItem listitemLocator1 = locatorField_to.getSelectedItem();
		Object locatorFieldvalue1 =null;
		KeyNamePair locatorFieldKeyNamePair1 = null;                    
		if (listitemLocator1 != null)
		{
			locatorFieldKeyNamePair1 = (KeyNamePair)listitemLocator1.getValue();			
			locatorFieldvalue1= locatorFieldKeyNamePair1.getKey();
			M_Locator_ID_to=Integer.valueOf( locatorFieldvalue1+"").intValue();
		}
		
		try 
		{			
			trx = null;
			trx = Trx.get(Trx.createTrxName("BirdMovement"), true);		      	
	      	trx.start();
	      	
	      	if (trx.isActive()) 
	      	{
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
	    		CreatePPOrderIssueAndReceipt crt=new CreatePPOrderIssueAndReceipt(); 
	    		//movement
	   /* 		MMovement mMovement = new MMovement (Env.getCtx(), 0, null);
				//description="EggMovement:"+now+"[From:"+locatorName_from+" To:"+locatorFieldName1+"]";
				mMovement.setDescription("BirdMovement: "+DateTrx+"[From:"+locatorFieldKeyNamePair.getName()+" To:"+locatorFieldKeyNamePair1.getName()+"]");
				int C_DocType_ID=1000022;//Material Movement 26 July 09
				mMovement.setC_DocType_ID(C_DocType_ID);
				mMovement.setApprovalAmt(Env.ZERO);
				mMovement.setAD_Org_ID(AD_Org_ID);
				mMovement.setMovementDate(DateTrx);
				boolean isSavemMovement=mMovement.save();
				if(!isSavemMovement)
				{
					System.out.println("Movement not saved");
					isCommit=false;
				}
				
	    		int cnt=0;
	    		*/
	    		if(MoveData.size()>0 && isCommit)
	    		{
	    			Iterator hmIterator = MoveData.entrySet().iterator(); 			  
				    while (hmIterator.hasNext() && isCommit) 
				    {
				    	Map.Entry mapElement = (Map.Entry)hmIterator.next();
				    	Vector productLine = (Vector) mapElement.getValue();
				    	int m_product_id = Integer.valueOf(mapElement.getKey()+"").intValue();
				    	BigDecimal t_moveQty = new BigDecimal( productLine.get(1)+"");//to_move qty
			    		int To_order_id = Integer.valueOf(productLine.get(3)+"").intValue();//to_order_id
			    		int from_order_id = Integer.valueOf(productLine.get(0)+"").intValue();//from_order_id	
						MPPOrder from_order = new MPPOrder(Env.getCtx(),from_order_id, get_TrxName());								
						BigDecimal From_availableQty = new BigDecimal( productLine.get(2)+"");	
						String f_flock=  productLine.get(4)+"";
						BigDecimal t_avalQty = new BigDecimal( productLine.get(5)+"");	
						String t_flock=  productLine.get(6)+"";
						int product000ID = Integer.valueOf(productLine.get(7)+"").intValue();
						int from_attr_id = Integer.valueOf(productLine.get(11)+"").intValue();//from_attr_id	
						BigDecimal day = new BigDecimal( productLine.get(9)+"");
													    		
			    		if(To_order_id==0){           //locator2 : M_Locator_ID_to
			    			To_order_id =saveMove(crt,m_product_id,t_moveQty,from_order_id,From_availableQty,DateTrx,from_order.getM_AttributeSetInstance_ID(),product000ID,day,get_TrxName(),f_flock);
			    			if(To_order_id <=0) {
			    				isCommit=false;
			    			}
			    		}else{
			    			MPPOrder to_order = new MPPOrder(Env.getCtx(),To_order_id, get_TrxName());
							MPPOrder.createMove( from_order, product000ID,M_Locator_ID,0,DateTrx,t_moveQty,From_availableQty.abs(),to_order,M_Locator_ID_to, 0,day); 	
			    		}				    		
			    		//for from loc			    		
			    		X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(),0, get_TrxName());									
				    	Production.setT_Date(DateTrx);
				    	Production.setM_Product_ID(m_product_id);
				    	Production.setQty(From_availableQty.subtract( t_moveQty));//availableqty     	
				    	Production.setAD_Org_ID(AD_Org_ID);			    						    	
				    	Production.setFlock(f_flock);
				    	Production.setMovementQty(t_moveQty.negate());
				    	Production.setDescription("Movement@"+DateTrx);
				    	Production.setisProcessed(true);
				    	//Production.setDay(0);?????????
				    	Production.setPP_Order_ID(from_order_id);
				    	Production.setM_Product000_ID(product000ID);
				    	//Production.setProductValue(value.substring(0,(value.length())-3) + "000");
				    	if(! Production.save()){
				    		isCommit=false;
				    	}
				    	
				    	//for to loc
				    	X_T_ProductionData Production2 = new X_T_ProductionData(Env.getCtx(),0, get_TrxName());									
				    	Production2.setT_Date(DateTrx);
				    	Production2.setAD_Org_ID(AD_Org_ID_to);
				    	Production2.setM_Product_ID(m_product_id);
				    	Production2.setQty(t_avalQty.add(t_moveQty));//availableqty 
				    	Production2.setFlock(t_flock);
				    	Production2.setMovementQty(t_moveQty);
				    	Production2.setDescription("Movement@"+DateTrx);
				    	Production2.setisProcessed(true);
				    	//Production2.setDay(0);
				    	Production2.setPP_Order_ID(To_order_id);
				    	Production.setM_Product000_ID(product000ID);
				    	//Production2.setProductValue(value.substring(0,(value.length())-3) + "000");
				    	if(isCommit) {
					    	if(!Production2.save()) {
					    		isCommit=false;
					    	}
				    	}
				    	
				  /*  	//movement line
				    	
				    	if(t_moveQty.compareTo(Env.ZERO)==1)
						{	
				    		MMovementLine mMovementLine=new MMovementLine(mMovement);
							mMovementLine.setM_Product_ID(product000ID);
							mMovementLine.setM_Locator_ID(M_Locator_ID);
							mMovementLine.setM_LocatorTo_ID(M_Locator_ID_to);
							mMovementLine.setM_AttributeSetInstance_ID(from_attr_id);
							mMovementLine.setM_AttributeSetInstanceTo_ID(from_attr_id);
							mMovementLine.setMovementQty(t_moveQty);
							mMovementLine.setAD_Org_ID(AD_Org_ID);
							boolean isSavemMovementLine=mMovementLine.save();
							if(!isSavemMovementLine)
							{
								System.out.println("MovementLine not saved");
								isCommit=false;
							}else {
								cnt++;
							}
						}
						*/
						
				    }			    				   		    				    						    		
		    	}
	    		
	    	/*	if(mMovement !=null && isCommit && cnt>0)
				{
	    			String status = mMovement.completeIt();
					mMovement.setDocStatus(status);
					if( !mMovement.save()) {
						isCommit=false;
					}
					
					if(status.equals("CO"))
					{
						info=info+"\nMovement: "+mMovement.getDocumentNo()+" Completed["+status+"]";
					}
					else
					{
						info=info+"\n <font color=red>Movement Not Completed["+status+"] </font>\n";
						isCommit=false;
					}
				}else {
					mMovement.delete(true);
					info="";
					isCommit=false;
				}
	    	*/
	    		if (isCommit==true)
				{					
					trx.commit();
					isSave=true;
					//FDialog.info(m_WindowNo,  form, "Production Saved.<br>"+getMo);
					FDialog.info(m_WindowNo,  form, "Movement Succesful."+info);
					
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
				}
				else 
				{
					isCommit=false; 
					try {
						trx.rollback();
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep "+ e1.getMessage());
					}
					String lastError = CLogger.retrieveErrorString("");
					String retMsg =lastError+"<br><font color=red><br>Movement not success. Please try again.</font>";
					FDialog.error(m_WindowNo,  "Error", ""+retMsg+"\n"+info);
				}	    		
		    }		    	
		    else
		    {
				System.out.println("Error :Transaction "+trx.getTrxName()+ " is unable to Active.Please try again.");
				info=info+"<font color=red>Error :Transaction: "+trx.getTrxName()+" is unable to Active.Please try again.</font>";	
				isSave = false;
			}
		}
		catch(Exception ex)
		{
			System.out.println("orderID order exception "+ex.getMessage());
			info="<font color=red> Movement not success.Plese Give entry Again.</font>";
			isSave=false;
			try{
				trx.rollback();
			}catch(Exception e1){
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}		
			FDialog.error(m_WindowNo,  "Error", ""+info+"\n"+ex.getMessage());
		}
		finally
		{
			if(trx != null)
			  trx.close();
		}			
	}
	
	private int getBomProduct(int bomlineProductID, String trxname) {
		int m_product_id=0;
		
		String sql = "select bom.m_product_id from "
					+"	pp_product_bom bom "
					+"	join pp_product_bomline line on(bom.pp_product_bom_id = line.pp_product_bom_id)"
					+"	where line.m_product_id="+bomlineProductID;
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement (sql, trxname);
			rs = pstmt.executeQuery ();
			while (rs.next ())
			{
				MProduct product = new MProduct(Env.getCtx(), rs.getInt(1),null);
				if(product.getValue().substring(3).equals("999") )
				{
					m_product_id=rs.getInt(1);		
				}				
			}
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}
		return m_product_id;
	}

	private BigDecimal executeQuantityQuery(int m_Locator_ID, int ad_warehouse_id, int ad_Org_ID, int orderID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal Qty= Env.ZERO;
		
		String sql = "	select COALESCE(issue.qty,0),COALESCE(t.mortalityqty,0) "
					+"	from pp_order p "
					+"	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
					+"	join t_product_issue issue on(issue.t_productiondata_id=t.t_productiondata_id) "
					+"	where p.m_warehouse_id ="+ad_warehouse_id  
					+"	and p.ad_client_id="+AD_Client_ID+" and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id="+m_Locator_ID +" and t.description='FlockInitialization' " 
					+"	and p.pp_order_id= "+orderID;
					
		System.out.println("sql"+sql);		
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Qty= rs.getBigDecimal(1).subtract(rs.getBigDecimal(2));
			}			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		/******************** other quantity ,mortalityqty,saleQty, moveQty*************************/
		String sql2 =" select COALESCE(sum(mortalityqty),0),COALESCE( sum(saleqty),0), COALESCE(sum(movementqty),0) "
					+"	from pp_order p "
					+"	join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
					+"	where p.m_warehouse_id ="+ad_warehouse_id  
					+"	and p.ad_client_id="+AD_Client_ID+" and p.AD_Org_ID= "+ad_Org_ID
					+"	and p.m_locator_id= "+m_Locator_ID 
					+"	and p.pp_order_id="+ orderID 
					+"  and t.isprocessed='Y' ";
				
		System.out.println("sql"+sql2);		
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql2.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(3).signum()<0 )
				{
					Qty =Qty.add(rs.getBigDecimal(3));
					Qty=Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2)));
				}
				else
				{
					Qty =Qty.subtract(rs.getBigDecimal(1).add(rs.getBigDecimal(2))).add(rs.getBigDecimal(3));
				}			
			}			
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}		
		return Qty;		
	}
	
	
	private int saveMove(CreatePPOrderIssueAndReceipt crt, int t_product_id, BigDecimal t_moveQty, int from_order_id, BigDecimal From_availableQty, Timestamp DateTrx ,int from_attributesetinstance_id, int product000ID, BigDecimal day, String trxName, String f_flock) {

		boolean isCommit=true;
		info="";
		shortage_msg="";
		int S_Resource_ID=0;
		int  PP_Order_ID=0;
		
		int bom_product_id= getBomProduct(product000ID,trxName );		
		PP_Order_ID = executeBomMO(M_Locator_ID_to,ad_warehouse_id_to,AD_Org_ID_to,bom_product_id,trxName);
		
		if(PP_Order_ID>0)
		{									
			MPPOrder to_order = new MPPOrder(Env.getCtx(),PP_Order_ID, trxName);			
			MPPOrder from_order = new MPPOrder(Env.getCtx(),from_order_id, trxName);			
			MPPOrder.createMove( from_order, product000ID,M_Locator_ID,0,DateTrx,t_moveQty,From_availableQty.abs(),to_order,M_Locator_ID_to, 0,day); 			
		}else
		{
			if(S_Resource_ID == 0) {
				S_Resource_ID=get_S_Resource_ID(bom_product_id);
			}
			
			MProduct product = new MProduct(Env.getCtx(), bom_product_id,trxName);
			
			MPPProductPlanning m_product_planning = null;
			m_product_planning = MPPProductPlanning.find(Env.getCtx() ,0,0, S_Resource_ID, product.getM_Product_ID(), trxName);
			
			if(m_product_planning==null){
				isCommit=false;
				info= "MRP Error while Checking For <br>Product ("+product.getValue()+") "+product.getName()+
						". Product Planning Not Found";
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			}
			if (m_product_planning.getPP_Product_BOM_ID() <= 0 )
			{
				isCommit=false;
				info=" Product Planning BOM Formula Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			}      
			if (m_product_planning.getAD_Workflow_ID() <= 0 )
			{
				isCommit=false;
				info = " Product Planning Workflow Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			} 
			MWorkflow wf= new MWorkflow(Env.getCtx(), m_product_planning.getAD_Workflow_ID(),get_TrxName());
			if (!wf.isValid())
			{
				info = " Product Workflow Not Valid For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			}
			if (m_product_planning.getPlanner_ID() <= 0)
			{
				isCommit=false;
				info = " Product Planning Planner Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			}
			/*	if(m_product_planning.getM_Warehouse_ID() <= 0)
			{
				isCommit=false;
				info = " Product Planning M_Warehouse_ID Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				return 0;
			} */
			if (m_product_planning.getS_Resource_ID() <= 0)
			{
				info = " Product Planning getS_Resource_ID Not Found For <br>Product ("+product.getValue()+") "+product.getName();
				isCommit=false;
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			}
			if (m_product_planning.getOrder_Policy() == null)
			{
				info = " Product Planning Order_Policy Not Fond For <br>Product ("+product.getValue()+") "+product.getName();
				isCommit=false;
				FDialog.error(m_WindowNo, "Error", info);
				return 0;		
			}
			if (!m_product_planning.getOrder_Policy().equals(X_PP_Product_Planning.ORDER_POLICY_FixedOrderQuantity))
			{
				info = " Product Planning ORDER_POLICY_FixedOrderQuantity Not set For <br>Product ("+product.getValue()+") "+product.getName();
				isCommit=false;
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			}
			if (t_moveQty.compareTo(Env.ZERO)!=1)
			{
				info = " Product Planning OrderQty Should be Grater than Zero"
						+ "For <br>Product ("+product.getValue()+") "+product.getName();
				isCommit=false;
				FDialog.error(m_WindowNo, "Error", info);
				return 0;
			}
			
			/*BigDecimal availableQty=checkqnty(t_product_id,AD_Org_ID_to,M_Locator_ID_to,ad_warehouse_id_to,from_attribute_id);
			if(availableQty.compareTo(t_moveQty)<0)
			{
				shortage_msg="<font color='red'>Insufficient inventory For <br>Product ("+product.getValue()+") "+product.getName()+",Can not continue.<br>Please Try Later.</font>";
			
				isCommit=false;
				FDialog.error(m_WindowNo, "Error", shortage_msg);
				return;
			}*/		
			
			PP_Order_ID=crt.create_PPOrder_Bird(trxName,bom_product_id,AD_Org_ID_to,ad_warehouse_id_to,
					M_Locator_ID_to,0,t_moveQty,DateTrx,from_attributesetinstance_id);
			
			
			/*PP_Order_ID=crt.create_PPOrder_Bird(trxName,t_product_id,AD_Org_ID_to,ad_warehouse_id_to,
					M_Locator_ID_to,0,t_moveQty,DateTrx,from_attributesetinstance_id);*/
			if(PP_Order_ID>0 && isCommit ) {
			/*	X_T_ProductionData Production = new X_T_ProductionData(Env.getCtx(),0, trxName);	
		    	Production.setDescription("FlockInitialization");
		    	Production.setT_Date(DateTrx);
		    	Production.setM_Product_ID(bom_product_id);
		    	Production.setQty(t_moveQty );//availableqty 
		    	Production.setMortalityQty(Env.ZERO );			    	
		    	Production.setAD_Org_ID(AD_Org_ID_to);			    						    	
		    	Production.setFlock(f_flock);
		    	Production.setMovementQty(Env.ZERO);
		    	Production.setSaleQty(Env.ZERO);
		    	Production.setisProcessed(false);
		    	Production.setDay(day.intValue());
		    	Production.setPP_Order_ID(PP_Order_ID);
		    	Production.setProductValue(product.getValue().substring(0, 3)+"000");
		    	Production.setM_Locator_ID(M_Locator_ID_to);
		    	Production.setM_AttributeSetInstance_ID(from_attributesetinstance_id);
		    	if(! Production.save()) {
		    		isCommit=false;
		    	}
			*/						
				//if(PP_Order_ID > 0 && isCommit)
				//{		
					MPPOrder to_order = new MPPOrder(Env.getCtx(),PP_Order_ID, trxName);
					MPPOrder from_order = new MPPOrder(Env.getCtx(),from_order_id, trxName);			
					MPPOrder.createMove( from_order, product000ID,M_Locator_ID,0,DateTrx,t_moveQty,From_availableQty.abs(),to_order,M_Locator_ID_to, 0,day); 
				//}	
			}
		}
		return PP_Order_ID;						    			
	}


	private BigDecimal getOtherQuantity(int product_id, int M_Locator_ID, int ad_warehouse_id, int AD_Org_ID, String flock,int pp_order_id)
	{
		BigDecimal qnty=Env.ZERO;	
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
				
		String sql ="select sum(t.mortalityqty), sum(t.movementqty),sum(t.saleqty) "
					+" from pp_order p join t_productiondata t on(p.pp_order_id=t.pp_order_id) "
					+"  where p.m_product_id = "+product_id+" and  p.m_warehouse_id ="+ad_warehouse_id 
			  	 	+"   and p.ad_client_id= "+AD_Client_ID 
			  	 	+"  and p.AD_Org_ID= "+AD_Org_ID+" and p.m_locator_id= "+M_Locator_ID+" and t.flock='"+flock+"'"
			  	 			+ " and t.pp_order_id="+pp_order_id;
						
		System.out.println("getQtyinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{					
				qnty= rs.getBigDecimal(1).add(rs.getBigDecimal(2).add(rs.getBigDecimal(3)));				      
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			  log.log(Level.SEVERE, sql.toString(), e);
		}	
		if(qnty==null){
			return Env.ZERO;	
		}
		return qnty;
	}

	private BigDecimal checkqnty(int xid, int  AD_Org_ID, int M_Locator_ID , int ad_warehouse_id,int attributeset_id) 
	{		
		BigDecimal qnty=Env.ZERO;
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql =" select sum(coalesce("
				+ " qtyonhand ,0)) AS avlQty "
				+ " from m_storage "
				+ " where m_product_id = "+xid
				+" and m_locator_id = "+M_Locator_ID
				+ " and ad_org_id = " +AD_Org_ID 
				+"  and m_attributesetinstance_id="+attributeset_id;		
		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			ResultSet rs = pstmt.executeQuery();
			if (rs.next())
			{					
				qnty= rs.getBigDecimal(1);				      
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			  log.log(Level.SEVERE, sql.toString(), e);
		}	
		if(qnty==null){
			return Env.ZERO;	
		}
		return qnty;				
	}
		
	private int get_S_Resource_ID(int prodid)
	{		
		int resource_id=0;
		String sql = "select s_resource_id from pp_product_planning where m_product_id ="+prodid;
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				resource_id = rs.getInt(1);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		return resource_id;
	}

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = ad_warehouse_id != 0;
		if (OK)
		{
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			
		    if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}			
		    if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null
		    		&& locatorFieldvalue.toString().length() > 0) && (MoveData.size()>0) && (M_Locator_ID_to>1))                           
		    {
			   OK=true;
		    }
		    else
		    {
			   OK=false;
		    }
		}
		confirmPanel.setEnabled("Ok", OK);
	}
		
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{		
		if ( m_selectionList.contains(source))
		{
			int i= m_selectionList.indexOf(source);
			int m_product_id= m_productList.get(i);
			
			if(isSelectionSelected(source))				
			{
				Textbox move= (Textbox) moveqtyList.get(i);
				//m_selectionList_to.add(source);				
				move.setEnabled(true);
			}							
			else
			{					
				Textbox move= (Textbox) moveqtyList.get(i);	
				move.setValue("0");
				move.setEnabled(false);
								
				To_locatorData.remove(m_product_id);
				MoveData.remove(m_product_id);					
										
				ToPanel();
				
				/*if (m_selectionList_to.contains(source)){
					m_selectionList_to.remove(source);
				}*/
			}						
		}		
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
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();  
		Object Source=  e.getSource();
		
		if(((String)name).equals("AD_Org_ID"))
		{			
			WTableDirEditor org1 =(WTableDirEditor) org.get(0) ;		
			WTableDirEditor org2 =(WTableDirEditor) org.get(1) ;
			
			if (Source == org1)
			{				
				if (value == null){
					AD_Org_ID=0;
				}else{
					AD_Org_ID=Integer.parseInt((""+value));
				}				
				KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
				wareHouseField.removeAllItems();
				locatorField.removeAllItems();				
				dispose();
				
				for (int i = 0; i < keyNamePair.length; i++)
				{
					wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}	
			}			
			if (Source == org2)
			{
				if (value == null){
					AD_Org_ID_to=0;
				}else{
					AD_Org_ID_to=Integer.parseInt((""+value));
				}				
				KeyNamePair[] keyNamePair1 = getWareHouses(""+AD_Org_ID_to);
				wareHouseField_to.removeAllItems();
				locatorField_to.removeAllItems();				
				//dispose1();			
				for (int i = 0; i < keyNamePair1.length; i++)
				{
					wareHouseField_to.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
				}	
			}			
		}		
	}   //  vetoableChange

	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId+" ORDER BY Value";
					
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+" select distinct( p.M_Locator_ID), l.value" + 
				" from t_productiondata t join pp_order p" + 
				" on(t.pp_order_id= p.pp_order_id)" + 
				" join m_locator l on(l.m_locator_id=p.m_locator_id)" + 
				" where  t.isProcessed ='N' and p.docstatus='CO' and p.isActive='Y' "+
				" and p.ad_client_id="+AD_Client_ID +" and p.m_warehouse_id="+wareHouseId				
				+" order by l.value";
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	
	private KeyNamePair[] getLocators1(String wareHouseId)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = ""
				+" SELECT m_locator_id,Value  FROM  m_locator  " 
				+" WHERE  m_warehouse_id="+wareHouseId+" and Value like '%Shed%' "
				+" and m_locator_id != "+M_Locator_ID +" ORDER BY Value  ";
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses
	
	
	private int getProductID(String pvalue) {		
		int id=0;		
		String sql = "SELECT  m_product_id FROM m_product  WHERE value='"+pvalue +"'" ;
		PreparedStatement pstmt = null;
		try
		{
			pstmt = DB.prepareStatement (sql, get_TrxName());
			ResultSet rs = pstmt.executeQuery ();
			if (rs.next ())
			{
				id = rs.getInt(1);
			}
			rs.close ();
			pstmt.close ();
			pstmt = null;
		}
		catch (Exception e)
		{
			System.out.println("sql Exception "+e.getMessage());
		}
		return id;
	}
	
	
	public int getStatusID()
	{
		return statusID;
	}
		
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}			
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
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
	public BigDecimal getCurrentcost(MProduct mp, String trxName) {
        //
        int M_CostElement_ID = DB.getSQLValue(trxName,
                "SELECT M_CostElement_ID FROM M_CostElement WHERE Name='Material' and AD_Client_ID="+mp.getAD_Client_ID());
        if(M_CostElement_ID<1) {
            throw new AdempiereException(Msg.getMsg(trxName, "Cost Element Material Not Found") );
        }
        BigDecimal cost=Env.ZERO;
        String sql = "select coalesce((currentcostprice+currentcostpricell),0) from M_cost"
                + " where  ad_client_id = "+mp.getAD_Client_ID()
                + " and ad_org_id="+AD_Org_ID
                + " and m_product_id= "+mp.getM_Product_ID()
                + " and M_CostElement_ID="+M_CostElement_ID;

        try {
            PreparedStatement pstmt = DB.prepareStatement(sql, trxName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next())
            {
                cost=rs.getBigDecimal(1);
            }
            rs.close();
            pstmt.close();
        } catch (SQLException e) {
            log.log(Level.SEVERE, sql, e);
        }
        return cost;
    } 
}