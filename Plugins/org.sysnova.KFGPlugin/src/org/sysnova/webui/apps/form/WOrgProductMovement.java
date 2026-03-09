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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.util.Callback;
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
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.OrgProductMovement;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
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
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/*
 * 
 * This WOrganizationalProductMovement is for organization product Movement
 * @version v 1.0   2010/03/07 10:27 AM  Muntasim@Sysnova
 * @version v 1.1   2010/03/18 04:03 PM  Muntasim@Sysnova
 * @version v 2.0   2010/06/16 05:30 PM  Muntasim@Sysnova
 * @version v 2.1   2010/12/23 05:25 PM  Masud@Sysnova
 * 
 */
public class WOrgProductMovement extends OrgProductMovement implements IFormController,EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WOrgProductMovement.class);
	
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
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	private Label wareHouseLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	private Label descLabel = new Label();
	private Textbox desc; 
	String object_id="";
	
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer            */
	private GridTab m_mTab = null;
	/** Other parameters   */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="KOrgPrdMov"; // 18 Nov 09
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	private ArrayList<WPAttributeEditor1>	m_attributesetInsList = new ArrayList<WPAttributeEditor1>();
	WPAttributeEditor1 productAttribute=null;
	GridField m_gridField=null;
    //////////////////////////////////////////////
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	private int productCategory_ID=0;

	/**	Line Counter				*/
	private int			m_productLine = 0;
	private ArrayList<String> m_attributesetInsFromList = new ArrayList<String>();
	/**	List of Availavle Qty quantities		*/
	private ArrayList<String> m_AvlQtyList = new ArrayList<String>();
	private ArrayList	m_locatorList = new ArrayList();
	
	/**	List of Mov Qty quantities		*/
	private ArrayList<Textbox>		m_MovQtyList = new ArrayList<Textbox>();
	private String info="";
	
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();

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
	
	KeyNamePair[] locatorKeyNamePair ;
	int statusID=0; //17 june 09
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	//String versionNo="v 2.0 2010/06/16"; //16 Jun 10 05.30 PM
	String versionNo="v 2.1 2010/12/23"; // 23 Dec 10 05.25 PM
	int M_Movement_ID=0; // 01 Sep 09
	//private Listbox locatorField1 = new Listbox();//08 Nov 09
	private Label moveOrgLabel = new Label();
	private Listbox moveOrgField = new Listbox();

	private Listbox productCategoryField = new Listbox();//08 Nov 09
	
	Grid summaryLayout = new Grid(); 
	Rows summaryRows = summaryLayout.newRows();
	Row summaryRow=null; 
	private HashMap summaryMap=new HashMap();
	int orgID=0; //11 Aug 09
	
	private Listbox productField = new Listbox();//
	private ArrayList productField_ID_List=new ArrayList();
	Label productLabel=new Label("Product");
	int old_productCategory_ID=0;
	
	static String errorMsg = null;
	
	
	//===================Added by shusmita on 19-02-2019=================
	Label hatchDateLabel=new Label("Hatch Date");
	private Listbox hatchDateField = new Listbox();
	int hatch_Date_ID=0;
	
	
	/////////////////////////////////////////////////////////////
	
	public WOrgProductMovement()
	{

		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			//	Top Selection Panel
			 //17 June 09
			 int StatusID =getStatusID();
			 //System.out.println("StatusID::"+StatusID);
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
		//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		int status_id=0;
		
		String AD_Role_Name=Env.getContext(Env.getCtx(), "#AD_Role_Name");
		//System.out.println("AD_Role_Name"+AD_Role_Name);
		if(AD_Role_Name.startsWith("Organizational Inventory Move"))
		{
			String AD_User_ID=Env.getContext(Env.getCtx(), "#AD_User_ID");
		    StringBuffer sql = new StringBuffer("");
			try
			{
				sql.append(
						" SELECT AD_Org_ID"+ 
						" FROM AD_User"+
						" WHERE " +
						" AD_User_ID="+AD_User_ID+
						"");
				//System.out.println("getAD_Org_ID sql::"+sql.toString());
				log.fine("SQL=" + sql.toString());
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					AD_Org_ID=rs.getInt("AD_Org_ID");
				}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
			
			MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
			orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		}
		else
		{
			MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
			orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
			orgField.addValueChangeListener(this);
			//17 June 09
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
		 setOrgID(AD_Org_ID);// 11 Aug 09
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection"); //01 Aug 09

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
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("0");
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		
		//row1 = rows.newRow();
		//Date
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this);
		
		//product category
		Label productCategoryLabel=new Label("Product Category");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
		list.add(new KeyNamePair(2, "Other"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		productCategoryPair=retValue;

		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel,1);
		row1.appendCellChild(productCategoryField,2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		row1.setSpans("1,1,1,1,1,3");
		//=============Added by Shusmita on 19-02-2019
		 hatchDateField.setRows(1);
		 hatchDateField.setMold("select");
		 hatchDateField.setName("hatchDateField");
		KeyNamePair[] hatchDateFieldPair = null ;
		ArrayList<KeyNamePair> hatchDateFieldlist = new ArrayList<KeyNamePair>();
		hatchDateFieldlist.add (new KeyNamePair(-1, "-Select-"));
		hatchDateFieldlist.add(new KeyNamePair(1, "All"));
		hatchDateFieldlist.add(new KeyNamePair(2, "Day Old"));
		hatchDateFieldlist.add(new KeyNamePair(3, "Unsold"));
        KeyNamePair[] hatchDateFieldretValue = new KeyNamePair[hatchDateFieldlist.size()];
        hatchDateFieldlist.toArray(hatchDateFieldretValue);
        hatchDateFieldPair=hatchDateFieldretValue;

		for (int i = 0; i < hatchDateFieldPair.length; i++)
		{
			hatchDateField.appendItem(hatchDateFieldPair[i].getName(), hatchDateFieldPair[i]);
		}
		row1.appendCellChild(hatchDateLabel,1);
		row1.appendCellChild(hatchDateField,3);
		hatchDateField.addActionListener(this);
		//hatchDateField.addEventListener(Events.ON_SELECT, this);
		hatchDateField.setEnabled(false);
		
		//================End by shusmita
		
		//row1 = rows.newRow();
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		//06 Mar 10
		//add move to Organization		
		moveOrgLabel.setValue("MoveOrg");
		KeyNamePair[] orgKeyNamePair = getOrgWithGenStoreLocators();
		moveOrgField.setRows(1);
		moveOrgField.setMold("select");
		moveOrgField.setName("selectionOrg");
		
		for (int i = 0; i < orgKeyNamePair.length; i++)
		{
		    String whName = "";
		    String locName = "";
			StringTokenizer st = new StringTokenizer(orgKeyNamePair[i].getName(), " > ");
			if(st.hasMoreTokens()) 
			{
			    whName = st.nextToken();
			    locName = st.nextToken();
			}
			//moveOrgField.appendItem(orgName+"#"+whName, orgKeyNamePair[i]);
			if(orgKeyNamePair[i].getName().equals(""))
			{
				moveOrgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
			}
			else
			{
				moveOrgField.appendItem(whName, orgKeyNamePair[i]);	
			}
			moveOrgField.getItemAtIndex(i).setTooltiptext(locName);
			
		}
		moveOrgField.setTooltiptext("selected product will be moved to GStore of the selected movOrg");
		row1.appendCellChild(moveOrgLabel,1);
		row1.appendCellChild(moveOrgField,2);
		moveOrgField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();
		row1.setSpans("1,1,1,5");
		//product 
		productField.setRows(4);
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));

		KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		String tooltiptext="For Multiple product selection,press Ctrl and select";
		productField.setTooltiptext(tooltiptext);
		row1.appendCellChild(productLabel,1);
		row1.appendCellChild(productField,3);
		productLabel.setVisible(false);
		productField.setVisible(false);	
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setMultiple(true);

		row1 = rows.newRow();
		descLabel.setValue("Description");
		descLabel.setTooltiptext(versionNo);
		desc = new Textbox();
		desc.setValue("");
		desc.setWidth("250px");
		row1.appendCellChild(descLabel,1);
		row1.appendCellChild(desc,7);
		
		//==================Added by Shusmita on 2019-02-19
		orgLabel.setStyle("font-weight:bold;color:#666699");
		wareHouseLabel.setStyle("font-weight:bold;color:#666699");
		dateLabel.setStyle("font-weight:bold;color:#666699");
		productCategoryLabel.setStyle("font-weight:bold;color:#666699");
		hatchDateLabel.setStyle("font-weight:bold;color:#666699");
		locatorLabel.setStyle("font-weight:bold;color:#666699");
		moveOrgLabel.setStyle("font-weight:bold;color:#666699");
		productLabel.setStyle("font-weight:bold;color:#666699");
		descLabel.setStyle("font-weight:bold;color:#666699");
		
		productCategoryField.setWidth("100px");
		wareHouseField.setWidth("150px");
		hatchDateField.setWidth("150px");
		locatorField.setWidth("150px");
		desc.setWidth("500px");
		moveOrgField.setWidth("150px");
		productField.setWidth("300px");

		//================
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		

		//Description

	
		
		
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel

	/*
	 * @date 17 June 09
	 */
	
	private void createSelectionPanel1()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));

		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");//01 Aug 09
		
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
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);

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
			}

		}
		//
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
	
		
		//Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this);
		//product category
		Label productCategoryLabel=new Label("Product Category");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
		list.add(new KeyNamePair(2, "Other"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		productCategoryPair=retValue;

		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel,1);
		row1.appendCellChild(productCategoryField,2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		row1.setSpans("1,1,1,1,1,3");
		//=============Added by Shusmita on 19-02-2019
		 hatchDateField.setRows(1);
		 hatchDateField.setMold("select");
		 hatchDateField.setName("hatchDateField");
		KeyNamePair[] hatchDateFieldPair = null ;
		ArrayList<KeyNamePair> hatchDateFieldlist = new ArrayList<KeyNamePair>();
		hatchDateFieldlist.add (new KeyNamePair(-1, "-Select-"));
		hatchDateFieldlist.add(new KeyNamePair(1, "All"));
		hatchDateFieldlist.add(new KeyNamePair(2, "Day Old"));
		hatchDateFieldlist.add(new KeyNamePair(3, "Unsold"));
       KeyNamePair[] hatchDateFieldretValue = new KeyNamePair[hatchDateFieldlist.size()];
       hatchDateFieldlist.toArray(hatchDateFieldretValue);
       hatchDateFieldPair=hatchDateFieldretValue;

		for (int i = 0; i < hatchDateFieldPair.length; i++)
		{
			hatchDateField.appendItem(hatchDateFieldPair[i].getName(), hatchDateFieldPair[i]);
		}
		row1.appendCellChild(hatchDateLabel,1);
		row1.appendCellChild(hatchDateField,3);
		hatchDateField.addActionListener(this);
		//hatchDateField.addEventListener(Events.ON_SELECT, this);
		hatchDateField.setEnabled(false);
		//================End by shusmita
		
		//row1 = rows.newRow();
		
		locatorKeyNamePair = getLocators(""+wareHouseId);//17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		//06 Mar 10
		//add move to Organization		
		moveOrgLabel.setValue("MoveOrg");
		KeyNamePair[] orgKeyNamePair = getOrgWithGenStoreLocators();
		moveOrgField.setRows(1);
		moveOrgField.setMold("select");
		moveOrgField.setName("selectionLicator");
		
		for (int i = 0; i < orgKeyNamePair.length; i++)
		{
		    //String orgName = "";
		    String whName = "";
		    String locName = "";
			StringTokenizer st = new StringTokenizer(orgKeyNamePair[i].getName(), ">");
			if(st.hasMoreTokens()) 
			{
			    //orgName = st.nextToken();
			    whName = st.nextToken();
			    locName = st.nextToken();
			}
			//moveOrgField.appendItem(orgName+"#"+whName, orgKeyNamePair[i]);
			if(orgKeyNamePair[i].getName().equals(""))
			{
				moveOrgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
			}
			else
			{
				moveOrgField.appendItem(whName, orgKeyNamePair[i]);	
			}
			moveOrgField.getItemAtIndex(i).setTooltiptext(locName);
		}
		moveOrgField.setTooltiptext("selected product will be moved to GStore of the selected movOrg");
		row1.appendCellChild(moveOrgLabel,1);
		row1.appendCellChild(moveOrgField,2);
		
		moveOrgField.addEventListener(Events.ON_SELECT, this);


		row1 = rows.newRow();
		row1.setSpans("1,1,1,5");
		//product 
		productField.setRows(4);
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		String tooltiptext="For Multiple product selection,press Ctrl and select";
		productField.setTooltiptext(tooltiptext);
		row1.appendCellChild(productLabel,1);
		row1.appendCellChild(productField,3);
		productLabel.setVisible(false);
		productField.setVisible(false);	
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setMultiple(true);
		
		row1 = rows.newRow();
		descLabel.setValue("Description");
		descLabel.setTooltiptext(versionNo);
		desc = new Textbox();
		desc.setValue("");
		desc.setWidth("250px");
		desc.setMultiline(true);
		row1.appendCellChild(descLabel,1);
		row1.appendCellChild(desc,7);
		row1.setSpans("1,1,2,3");
		
		//==================Added by Shusmita on 2019-02-19
		orgLabel.setStyle("font-weight:bold;color:#666699");
		wareHouseLabel.setStyle("font-weight:bold;color:#666699");
		dateLabel.setStyle("font-weight:bold;color:#666699");
		productCategoryLabel.setStyle("font-weight:bold;color:#666699");
		hatchDateLabel.setStyle("font-weight:bold;color:#666699");
		locatorLabel.setStyle("font-weight:bold;color:#666699");
		moveOrgLabel.setStyle("font-weight:bold;color:#666699");
		productLabel.setStyle("font-weight:bold;color:#666699");
		descLabel.setStyle("font-weight:bold;color:#666699");
		
		productCategoryField.setWidth("100px");
		wareHouseField.setWidth("150px");
		hatchDateField.setWidth("150px");
		locatorField.setWidth("150px");
		desc.setWidth("500px");
		moveOrgField.setWidth("150px");
		productField.setWidth("300px");

		//================
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		//
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel1

	
	/*
	 * @date 17 June 09
	 */
	/**************************************************************************
	 * 	Create Selection Panel
	 */
	private void createSelectionPanel2()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo); // 04 Aug 09
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		
		//System.out.println("AD_Org_ID::"+AD_Org_ID);
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid(); //GridFactory.newGridLayout();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();

		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),3);
		orgLabel.setStyle("font-weight:bold;color:#666699");
		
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
				ad_warehouse_id=wareHouseId;//17 June 09
			}
		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(1);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		wareHouseField.setWidth("150px");
		wareHouseLabel.setStyle("font-weight:bold;color:#666699");
		
		//Date
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateLabel.setStyle("font-weight:bold;color:#666699");
		dateField.addValueChangeListener(this);

		//product category
		Label productCategoryLabel=new Label("Product Category");
		productCategoryField.setRows(1);
		productCategoryField.setMold("select");
		productCategoryField.setName("ProductCategory");
		KeyNamePair[] productCategoryPair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "Bird/Egg"));
		list.add(new KeyNamePair(2, "Other"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
		productCategoryPair=retValue;
		for (int i = 0; i < productCategoryPair.length; i++)
		{
			productCategoryField.appendItem(productCategoryPair[i].getName(), productCategoryPair[i]);
		}
		row1.appendCellChild(productCategoryLabel,1);
		row1.appendCellChild(productCategoryField,2);
		productCategoryField.addActionListener(this);
		productCategoryField.addEventListener(Events.ON_SELECT, this);
		productCategoryField.setWidth("100px");
		productCategoryLabel.setStyle("font-weight:bold;color:#666699");

		row1 = rows.newRow();
		row1.setSpans("1,1,1,1,1,3");
		//=============Added by Shusmita on 19-02-2019
		 hatchDateField.setRows(1);
		 hatchDateField.setMold("select");
		 hatchDateField.setName("hatchDateField");
		KeyNamePair[] hatchDateFieldPair = null ;
		ArrayList<KeyNamePair> hatchDateFieldlist = new ArrayList<KeyNamePair>();
		hatchDateFieldlist.add (new KeyNamePair(-1, "-Select-"));
		hatchDateFieldlist.add(new KeyNamePair(1, "All"));
		hatchDateFieldlist.add(new KeyNamePair(2, "Day Old"));
		hatchDateFieldlist.add(new KeyNamePair(3, "Unsold"));
		KeyNamePair[] hatchDateFieldretValue = new KeyNamePair[hatchDateFieldlist.size()];
		hatchDateFieldlist.toArray(hatchDateFieldretValue);
		hatchDateFieldPair=hatchDateFieldretValue;

		for (int i = 0; i < hatchDateFieldPair.length; i++)
		{
			hatchDateField.appendItem(hatchDateFieldPair[i].getName(), hatchDateFieldPair[i]);
		}
		row1.appendCellChild(hatchDateLabel,1);
		row1.appendCellChild(hatchDateField,3);
		hatchDateField.addActionListener(this);
		hatchDateField.setWidth("150px");
		//hatchDateField.addEventListener(Events.ON_SELECT, this);
		hatchDateLabel.setStyle("font-weight:bold;color:#666699");
		hatchDateField.setEnabled(false);
		//================End by shusmita
		
		
		locatorKeyNamePair = getLocators(""+wareHouseId); //17 June 09
		locatorField.setRows(1);
		locatorField.setMold("select");
		locatorField.setName("selectionLicator");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}
		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		locatorField.setWidth("150px");
		locatorLabel.setStyle("font-weight:bold;color:#666699");

		//06 Mar 10
		//add move to Organization		
		moveOrgLabel.setValue("MoveOrg");
		KeyNamePair[] orgKeyNamePair = getOrgWithGenStoreLocators();
		moveOrgField.setRows(1);
		moveOrgField.setMold("select");
		moveOrgField.setName("selectionLicator");
		for (int i = 0; i < orgKeyNamePair.length; i++)
		{
		    //String orgName = "";
		    String whName = "";
		    String locName = "";
			StringTokenizer st = new StringTokenizer(orgKeyNamePair[i].getName(), ">");
			if(st.hasMoreTokens()) 
			{
			    //orgName = st.nextToken();
			    whName = st.nextToken();
			    locName = st.nextToken();
			}
			if(orgKeyNamePair[i].getName().equals(""))
			{
				moveOrgField.appendItem(orgKeyNamePair[i].getName(), orgKeyNamePair[i]);
			}
			else
			{
				moveOrgField.appendItem(whName, orgKeyNamePair[i]);	
			}
			moveOrgField.getItemAtIndex(i).setTooltiptext(locName);
		}
		moveOrgField.setTooltiptext("selected product will be moved to GStore of the selected movOrg");
		row1.appendCellChild(moveOrgLabel,1);
		row1.appendCellChild(moveOrgField,2);
		moveOrgField.addEventListener(Events.ON_SELECT, this);
		moveOrgLabel.setStyle("font-weight:bold;color:#666699");

		//row1 = rows.newRow();
		row1 = rows.newRow();
		row1.setSpans("1,1,1,5");
		//product 
		productField.setRows(4);
		productField.setMold("select");
		productField.setName("Product");
		KeyNamePair[] productPair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(-1, "-Select-"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
		productPair=retValue1;

		for (int i = 0; i < productPair.length; i++)
		{
			productField.appendItem(productPair[i].getName(), productPair[i]);
		}
		String tooltiptext="For Multiple product selection,press Ctrl and select";
		productField.setTooltiptext(tooltiptext);
		row1.appendCellChild(productLabel,1);
		row1.appendCellChild(productField,3);
		productLabel.setVisible(false);
		productField.setVisible(false);	
		productField.addActionListener(this);
		productField.addEventListener(Events.ON_SELECT, this);
		productField.setMultiple(true);
		productLabel.setStyle("font-weight:bold;color:#666699");

		//row1 = rows.newRow();
		descLabel.setValue("Description");
		descLabel.setTooltiptext(versionNo);
		desc = new Textbox();
		desc.setValue("");
		desc.setWidth("500px");
		desc.setHeight("50px");
		row1.appendCellChild(descLabel,1);
		row1.appendCellChild(desc,7);
		desc.setMultiline(true);
		//row1.setSpans("1,1,1,1");
		descLabel.setStyle("font-weight:bold;color:#666699");
		
		moveOrgField.setWidth("150px");
		productField.setWidth("300px");
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		//mainLayout
		//	Enabled in ActionPerformed
		confirmPanel.setEnabled("Ok", false);
	}	//	createSelectionPanel2

	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";//17 June 09		
			
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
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
	}	//	getWareHouses

	private KeyNamePair[] getOrgWithGenStoreLocators()
	{
		// 16 june 10
		ListItem listitemWareHouse = wareHouseField.getSelectedItem();
		KeyNamePair wareHouseFieldKeyNamePair = null;
		Object wareHouseFieldvalue=null;
		if (listitemWareHouse != null)
		{
			wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
			wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
			ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
		}

		String sql = ""+
			" SELECT "+
			" M_Locator_ID, c.value||' > '||a.value"+ 
			" FROM "+
			" M_Locator a"+ 
			" join m_warehouse c on(a.m_warehouse_id = c.m_warehouse_id)"+ 
			" WHERE a.Value like '%-GStore%' "+
			" AND c.m_warehouse_id != " +ad_warehouse_id + 
			" order by c.value"
			;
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
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Products In Location"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		m_productLine=0;
		Object orgFieldValue = orgField.getValue();
		
		if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
		{
			if(AD_Org_ID >0 && M_Locator_ID >0)
			{	
				addProductLines(m_product, m_qty);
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

		//System.out.println("M_Locator_ID::"+M_Locator_ID);
		
		if(productCategory_ID==1 && M_Locator_ID >0) 
		{
			productList=this.getProductListWithAttribute(AD_Org_ID,M_Locator_ID);
		}
		else if(productCategory_ID==2 && M_Locator_ID >0)
		{
			productList=this.getProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);
		}
		
		if(productList !=null && productList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("Select");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("Product");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			if(productCategory_ID==1)
			{
				t=new Label("AttribFrom");
				t.setStyle("font-weight: bold;color:#666699");
				productColRow.appendCellChild(t,4);
			}
			t=new Label("AvlQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);

			t=new Label("MoveQty");
			t.setStyle("font-weight: bold;color:#666699");
			productColRow.appendCellChild(t,2);
			//productColRow.appendChild(t);
	
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			BigDecimal total_AvlQty=Env.ZERO;
			for (int i = 0; i < productList.size(); i++)
			{
				Vector productLine=(Vector)productList.get(i);
				addProductLine(productLine);
				if(productCategory_ID==1)
				{
					//11 Oct 09
					 String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					 BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					 if(m_AvlQty.signum()>-1)
					 {	 
						 total_AvlQty=total_AvlQty.add(m_AvlQty);
					 }
				}
			}
			if(productCategory_ID==1)
			{	
				summaryRow =summaryRows.newRow();
				Label a=new Label("GrandTotal:"+total_AvlQty);
				a.setStyle("color:green;font-size:10pt");
				summaryRow.appendChild(a);
				if(summaryMap !=null && summaryMap.size()>0)
				{	
					summaryRow=summaryRows.newRow();
					t=new Label("Total");
					t.setStyle("font-weight:bold");
					summaryRow.appendChild(t);
					
					Set entries = summaryMap.entrySet();
				    Iterator it = entries.iterator();
				    while (it.hasNext()) 
				    {
				      Map.Entry entry = (Map.Entry) it.next();
				      Vector v1=new Vector();
				      v1=(Vector)entry.getValue();
				      String prodVal=(String)v1.get(0);
				      BigDecimal qty1=(BigDecimal)v1.get(1);
				      summaryRow=summaryRows.newRow();
				      t=new Label(prodVal+"="+qty1+"");
				      t.setStyle("color:blue;font-size:10pt");
				      summaryRow.appendChild(t);
				    }
				}
				productListPanel.appendChild(summaryLayout);
			}
		}
	}	//	addBOMLines

	public ArrayList getProductListWithAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sqlExt1="";
		//System.out.println("productField_ID_List::"+productField_ID_List+"productField_ID_List.size()::"+productField_ID_List.size());
		if(productField_ID_List.size() >0)
		{
			Collections.sort(productField_ID_List);
			for (int i = 0; i < productField_ID_List.size(); i++)
			{
				
				//System.out.println("productField_ID_List.get("+i+")  "+productField_ID_List.get(i));
				String productFld_ID=(String)productField_ID_List.get(i);
				sqlExt1=" AND s.M_Product_ID ="+productFld_ID;
				
				//===============Added by Shusmita on 2019-02-19
				String hatchSqlExt="";
				Timestamp DateTrx = (Timestamp)dateField.getValue();
				if(hatch_Date_ID == 2){
					hatchSqlExt = " AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = to_date('"+DateTrx+"','YYYY-MM-DD') ";
				}
				if(hatch_Date_ID == 3){
					hatchSqlExt = " AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') < to_date('"+DateTrx+"','YYYY-MM-DD') ";
				}
				//=========End

					sql = new StringBuffer("");
					sql.append(
					"SELECT"+ 
					//-- Product
					" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
					//--  Locator
					" s.M_Locator_ID, "+// 4
					//-- Storage
					//" (coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable,"+ //5  19 Nov 09
					" (coalesce(s.qtyonhand, 0)) AS QtyAvailable,"+
					//-- Instance
					" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
					" FROM M_StorageOnhand s"+
					" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
					" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
					" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
					//get data by organization and location
					" WHERE " +
					" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
					"" +sqlExt1+
					"" +hatchSqlExt+ //==========Added by shusmita on 2019-02-19
					//get filter by product category Bird
					 " and p.M_Product_ID in"+ 
					"("+
					" select m_product_id from m_product p,m_product_category pc"+ 
					" where "+
					" p.m_product_category_id =pc.m_product_category_id and"+ 
					" (p.m_attributeset_id is not null or pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') ))"+
					" )" +
					 " AND  (s.QtyOnHand)!=0 " +
					 " order by p.Value" +
					"");

					
					//System.out.println("getProductListWithAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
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
								line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
								line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
								line.add(rs.getString(6));      //=================line4[attrib set from id]
								data.add(line);
								//23 Feb 10
								count++;
								//System.out.println("count:"+count);
								if(count==200)
									break;
							}
						rs.close();
						pstmt.close();
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}
			}
		}
		//System.out.println("data::"+data);
		return data;
	}

	/*
	 *  11 Nov 09 
	 */
	public ArrayList getProductListWithOutAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		//System.out.println("productField_ID_List::"+productField_ID_List+"productField_ID_List.size()::"+productField_ID_List.size());
		if(productField_ID_List.size() >0)
		{
			Collections.sort(productField_ID_List);
			for (int i = 0; i < productField_ID_List.size(); i++)
			{
				
				//System.out.println("productField_ID_List.get("+i+")  "+productField_ID_List.get(i));
				String productFld_ID=(String)productField_ID_List.get(i);
				sqlExt1=" AND s.M_Product_ID ="+productFld_ID;

				sql = new StringBuffer("");
				sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable"+ //5
				//" sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable" + //5  19 Nov 09
				" sum(coalesce(s.qtyonhand, 0)) AS QtyAvailable" +
				//-- Instance
				//" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				//" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				"" +sqlExt1+
				 " and p.M_Product_ID not in"+ 
					"("+
					" select m_product_id from m_product p,m_product_category pc"+ 
					" where "+
					" p.m_product_category_id =pc.m_product_category_id and"+ 
					//" pc.m_product_category_parent_id=(select m_product_category_id from m_product_category where name like '%Bird%')"+
					" (p.m_attributeset_id is not null or pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') ))"+
					" )" +
				 //" AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
				 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
				 " HAVING sum (s.QtyOnHand) !=0" +
				 " order by p.Value" +
				 "");
		
				//System.out.println("getProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
				log.fine("InvSQL=" + sql.toString());
					try
					{
						PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
						ResultSet rs = pstmt.executeQuery();
						while (rs.next())
						{
							Vector<Object> line = new Vector<Object>();
						    line.add(new Boolean(false));       //  line0-Selection===================0
							KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
							line.add(pp);                                                //===========line1[product key pair]
							line.add(rs.getString(5));      //  3-Qty available    		//================line2[available qty]
							data.add(line);
						}
					rs.close();
					pstmt.close();
				}
				catch (SQLException e)
				{
					log.log(Level.SEVERE, sql.toString(), e);
				}
			}
		}
		//System.out.println("data::"+data);
		return data;
	}

	
	/**
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		int productId=0;
		String attributesetInstanceFrom="";
		String availableQty="";
		String attributesetInstanceFromId="";
		KeyNamePair pp=(KeyNamePair)productLine.get(1);
		productId=pp.getKey();
		MProduct product = new MProduct(Env.getCtx(),productId,null);		
		if(productCategory_ID==1)
		{
			attributesetInstanceFrom=(String)productLine.get(2);
			availableQty=(String)productLine.get(3);
			attributesetInstanceFromId=(String)productLine.get(4);
			
			MAttributeSet mAttributeSet=product.getAttributeSet();
			if(mAttributeSet !=null)
			{	 
				mAttributeInstance=new MAttributeInstance(ctx,0,null);
				mAttributeInstance.setM_AttributeSetInstance_ID(product.getM_AttributeSetInstance_ID());
			}
		}
		else
		{
			availableQty=(String)productLine.get(2);
		}
		 if (product == null)
			return;
		
		addDisplay (product,attributesetInstanceFrom,attributesetInstanceFromId,availableQty,mAttributeInstance);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 *	@param parentM_Product_ID parent product
	 *	@param M_Product_ID product
	 *	@param bomType bom type
	 *	@param name name
	 *	@param lineQty qty
	 */

	private void addDisplay (MProduct product,String attributesetInstanceFrom,String attributesetInstanceFromId,String availableQty,MAttributeInstance mAttributeInstance)
	{
		productRow =productRows.newRow();
		//select 
		boolean selected = true;
		String title = "";
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);		
		m_selectionList.add(cb);
		productRow.appendCellChild(cb,1);

		//	Add to List & display
		int M_Product_ID=product.get_ID();
		String productName=product.getName();
		m_productList.add (new Integer(M_Product_ID));
		
		//add product Name

		Label label = new Label(product.getValue());
		label.setTooltiptext(product.getName());
		productRow.appendCellChild(label,2);

		if(productCategory_ID==1)
		{
			// add attrib from
			Label labelAttributesetInstanceFrom = new Label (attributesetInstanceFrom);
			//labelAttributesetInstanceFrom.setWidth("20px");
			
			productRow.appendCellChild(labelAttributesetInstanceFrom,4);
			m_attributesetInsFromList.add(attributesetInstanceFromId);
		}
		// add avl Qty
		Label labelAvailableQty= new Label (availableQty);
		productRow.appendCellChild(labelAvailableQty,2);
		m_AvlQtyList.add(availableQty);

		//add mov qty 
		Textbox movQty = new Textbox();
		movQty.setValue("0");
		movQty.setWidth("70px");
		movQty.setEnabled(selected);
		productRow.appendCellChild(movQty,2);
		m_MovQtyList.add(movQty);
		
		//Muntasim 27 May 09
		BigDecimal a=new BigDecimal(availableQty);
		if(a.signum()!=1)
		{
			cb.setEnabled(false);
			movQty.setEnabled(false);
		}
		else
		{
			if(productCategory_ID==1)
			{
				//14 Oct 09
				Vector v=new Vector();
				BigDecimal sumQty=Env.ZERO;
				BigDecimal qty2=new BigDecimal(availableQty);
				if(summaryMap.containsKey(""+M_Product_ID))
				{
					v=(Vector)summaryMap.get(""+M_Product_ID);
					BigDecimal qty1=Env.ZERO;
					qty1=(BigDecimal)v.get(1);
					sumQty=qty1.add(qty2);
					v.set(1,sumQty);
				}
				else
				{
					sumQty=qty2;
					v.add(0, product.getValue());
					v.add(1,sumQty);
					summaryMap.put(""+M_Product_ID, v);
				}
			}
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
		Object orgFieldValue = orgField.getValue();
		object_id=new String(desc.getValue());
		
		
		ListItem listitemProductCategory = productCategoryField.getSelectedItem();
		Object productCategoryFieldvalue =null;
		KeyNamePair productCategoryFieldKeyNamePair = null;
		
		if (listitemProductCategory != null)
		{
			productCategoryFieldKeyNamePair = (KeyNamePair)listitemProductCategory.getValue();
			productCategoryFieldvalue= productCategoryFieldKeyNamePair.getKey();
			productCategory_ID=Integer.valueOf( productCategoryFieldvalue+"").intValue();
			//if the category changed
			if(old_productCategory_ID!=productCategory_ID)
		    {
		    	productLabel.setVisible(false);
		    	productField.setVisible(false);
		    	productField.clearSelection();
		    	locatorField.clearSelection();
		    	clearSelection();
		    	M_Locator_ID=0;
		    }
			if(productCategory_ID == 2){
				//hatch_Date_ID=0;
				hatchDateField.setEnabled(false);
			}
			if(productCategory_ID == 1){
				hatchDateField.setEnabled(true);
			}
			old_productCategory_ID=productCategory_ID;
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
				
				productField.removeAllItems();
				KeyNamePair[] productPair = null ;
				ArrayList list1 = new ArrayList();
				list1.add (new KeyNamePair(-1, "-Select-"));
				ArrayList distinct_productList=new ArrayList();
				if(productCategory_ID==1 && M_Locator_ID >0) 
				{
					if(hatch_Date_ID <= 0){
						FDialog.error(m_WindowNo, form, "Error", " Please Select Hatch Date.");
						return;
					}
					distinct_productList=this.getDistinctProductListWithAttribute(AD_Org_ID,M_Locator_ID);
				}
				else if(productCategory_ID==2 && M_Locator_ID >0)
				{
					distinct_productList=this.getDistinctProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);
				}
				// combinig Arraylist
		        for(int a = 0; a < distinct_productList.size(); a++)
		        {
		    	   list1.add(distinct_productList.get(a));
		        }
		        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
				list1.toArray(retValue1);
				productPair=retValue1;
				for (int i = 0; i < productPair.length; i++)
				{
					productField.appendItem(productPair[i].getName(), productPair[i]);
				}
		    	productLabel.setVisible(true);
		    	productField.setVisible(true);

			}
		}
		
		//===================++Added by Shusmita on 19-02-2019
		
		else if (source == hatchDateField)
		{
			hatch_Date_ID=0;
	    	ListItem listitemhatchDateField =hatchDateField.getSelectedItem();
			Object hatchDateFieldvalue =null;
			KeyNamePair hatchDateFieldKeyNamePair = null;
			if (listitemhatchDateField != null)
			{
				hatchDateFieldKeyNamePair = (KeyNamePair)listitemhatchDateField.getValue();
				hatchDateFieldvalue= hatchDateFieldKeyNamePair.getKey();
				hatch_Date_ID=Integer.valueOf( hatchDateFieldvalue+"").intValue();
			}
			
			productField.removeAllItems();
			KeyNamePair[] productPair = null ;
			ArrayList list1 = new ArrayList();
			list1.add (new KeyNamePair(-1, "-Select-"));
			ArrayList distinct_productList=new ArrayList();
			if(productCategory_ID==1 && M_Locator_ID >0) 
			{
				if(hatch_Date_ID <= 0){
					FDialog.error(m_WindowNo, form, "Error", " Please Select Hatch Date.");
					return;
				}
				distinct_productList=this.getDistinctProductListWithAttribute(AD_Org_ID,M_Locator_ID);
			}
			else if(productCategory_ID==2 && M_Locator_ID >0)
			{
				distinct_productList=this.getDistinctProductListWithOutAttribute(AD_Org_ID,M_Locator_ID);
			}
			// combinig Arraylist
	        for(int a = 0; a < distinct_productList.size(); a++)
	        {
	    	   list1.add(distinct_productList.get(a));
	        }
	        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
			list1.toArray(retValue1);
			productPair=retValue1;
			for (int i = 0; i < productPair.length; i++)
			{
				productField.appendItem(productPair[i].getName(), productPair[i]);
			}
	    	productLabel.setVisible(true);
	    	productField.setVisible(true);
	    	clearSelection();
	    	m_selectionList.clear();
	    	
	    	//productLabel.setVisible(false);
	    	//productField.setVisible(false);
			/*productField.removeAllItems();
	    	productField.clearSelection();
	    	locatorField.clearSelection();
	    	clearSelection();
	    	M_Locator_ID=0;*/
		    
		}
		
		
		//=========End
		
		else if (source == productField)
		{
	    	productField_ID_List.clear();
	    	Set set=productField.getSelectedItems();
			Iterator iter = set.iterator();
			int x=0;
		    while (iter.hasNext()) 
		    {
		    	ListItem listitemProduct =(ListItem) iter.next();
				Object productFieldvalue =null;
				KeyNamePair productFieldKeyNamePair = null;
				if (listitemProduct != null)
				{
					productFieldKeyNamePair = (KeyNamePair)listitemProduct.getValue();
					productFieldvalue= productFieldKeyNamePair.getKey();
					int productField_ID=Integer.valueOf( productFieldvalue+"").intValue();
					productField_ID_List.add(""+productField_ID);
				}
		    }
			createMainPanel();
			enableOK();
		}
		else if (source == wareHouseField)
		{
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
			locatorField.removeAllItems();
			dispose();
			if (listitemWareHouse != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id=Integer.valueOf( wareHouseFieldvalue+"").intValue();
				
				if(ad_warehouse_id >0)
				{
					//Muntasim 23 May 09
					locatorKeyNamePair = getLocators(""+ad_warehouse_id);
					KeyNamePair[] keyNamePair = locatorKeyNamePair;
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
					//08 Nov 09
					moveOrgField.addEventListener(Events.ON_SELECT, this);
					KeyNamePair[] orgKeyNamePair = getOrgWithGenStoreLocators();
					moveOrgField.removeAllItems();
					KeyNamePair[] keyNamePair1 = orgKeyNamePair;
					moveOrgField.removeAllItems();
					for (int i = 0; i < keyNamePair1.length; i++)
					{
						moveOrgField.appendItem(keyNamePair1[i].getName(), keyNamePair1[i]);
					}
					moveOrgField.renderAll();
				}
				//dispose();
			}
		}
		//	OK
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
				//Muntasim 23 May 09
				String isPeriodOpen=isPeriodOpen();
				if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
				{
					isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
					isEntered=false;// 29 July 09
				//	return ;
				}

				BigDecimal TotalQty=Env.ZERO;
				BigDecimal TotalMovementQty=Env.ZERO;
				String productName="";
				MProduct product1=null; 
				String givenMovementList_msg="<b><font size=1>Confirm Movement Qty.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
						"<table border='1'>" +
							"<tr>" +
							    "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>";
							    if(productCategory_ID==1)
							    {
							    	givenMovementList_msg=givenMovementList_msg+"<td BGCOLOR='#87AFC7'><font size=1>AttribFrom</font></td>" ;
							    }
								givenMovementList_msg=givenMovementList_msg+"<td BGCOLOR='#4E9258'><font size=1>MoveToLoc</font></td>" +
								"<td BGCOLOR='#33ccff'><font size=1>AvlQty</font></td>" +
								"<td BGCOLOR='#33FFCC'><font size=1>MoveQty</font></td>" +
							"</tr>";
								
				HashMap moveMap=new HashMap(); //12 Oct 09				
				//validations
				boolean isAtLeastOneSelected=false;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						isAtLeastOneSelected=true;
						 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
						 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
						 productName=product1.getName();

						BigDecimal movementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
						TotalMovementQty=TotalMovementQty.add(movementQty);
						
						String m_AvlQty_str= (String)m_AvlQtyList.get(i);
						BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);

						TotalQty=Env.ZERO;
						TotalQty=TotalQty.add(movementQty);
						String mAttributeSetInstanceFromDesc="";
						if(productCategory_ID==1)
						{
							String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
							int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
	
							MAttributeSetInstance mAttributeSetInstanceFrom=new MAttributeSetInstance(ctx,m_attributesetInsFromId,null);
							mAttributeSetInstanceFromDesc=mAttributeSetInstanceFrom.getDescription();
						}
						//System.out.print("TotalQty::"+TotalQty+"TotalQty.compareTo(m_AvlQty)::"+TotalQty.compareTo(m_AvlQty));
						
						//if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
						if(movementQty.compareTo(m_AvlQty)==1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Movement qty must be less than/equal avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
							isEntered=false;// 29 July 09
							return;
						}
						if(movementQty.compareTo(Env.ZERO)<=0)
						{
							FDialog.error(m_WindowNo, form, "Error", "Movement qty can not be less than/equal Zero .["+product1.getName()+"-"+product1.getValue()+""+"]");
							isEntered=false;// 29 July 09
							return;
						}
						
						//  Locator
						Object locatorFieldvalue =null;
						ListItem listitem = locatorField.getSelectedItem();
						KeyNamePair locatorFieldKeyNamePair = null;
						int M_Locator_ID=0;
						if (listitem != null)
						{
							locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							locatorFieldvalue= locatorFieldKeyNamePair.getKey();
						}
						if(locatorFieldvalue!=null)
						{
							M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
						}

						if(locatorFieldvalue!=null)
						{
							M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
						}
						if(M_Locator_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select location From");
							isEntered=false;// 29 July 09
							return;
						}
						//  Locator To
						int M_LocatorTo_ID =0;
						Object moveOrgFieldvalue =null;
						ListItem moveOrgFieldvalueListitem = moveOrgField.getSelectedItem();
						KeyNamePair moveOrgKeyNamePair = null;
						if (moveOrgFieldvalueListitem != null)
						{
							moveOrgKeyNamePair = (KeyNamePair)moveOrgFieldvalueListitem.getValue();
							moveOrgFieldvalue= moveOrgKeyNamePair.getKey();
						}
						if(moveOrgFieldvalue!=null)
						{
							M_LocatorTo_ID = Integer.valueOf( moveOrgFieldvalue+"").intValue();
						}

						
						if(M_LocatorTo_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select org for movement");
							return;
						}

						if(M_Locator_ID==M_LocatorTo_ID)
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "location From  & location To Can not be same");
							isEntered=false;// 29 July 09
							return;
						}
						
					    //String orgName = "";
					    String whName = "";
					    String locName = "";
						StringTokenizer st = new StringTokenizer(moveOrgKeyNamePair.getName(), ">");
						while(st.hasMoreTokens()) 
						{
						    //orgName = st.nextToken();
						    whName = st.nextToken();
						    locName = st.nextToken();
						}

						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+productName+"["+product1.getValue()+"]"+"</font></td>" ;
									if(productCategory_ID==1)
									{	
										givenMovementList_msg=givenMovementList_msg+"" +"<td><font size=-2>"+mAttributeSetInstanceFromDesc+"</font></td>" ;
									}
									//givenMovementList_msg=givenMovementList_msg+"<td><font size=-2>"+orgName+"["+locName+"]"+"</font></td>" +
									givenMovementList_msg=givenMovementList_msg+"<td><font size=-2>["+locName+"]"+"</font></td>" +
									"<td><font size=-2>"+m_AvlQty+"</font></td>" +
									"<td><font size=-2>"+movementQty+"</font></td>" +
								    "</tr>";
									
									//12 Oct 09
									Vector v=new Vector();
									BigDecimal sumQty=Env.ZERO;
									BigDecimal qty2=movementQty;
									if(moveMap.containsKey(""+M_Product_ID1))
									{
										v=(Vector)moveMap.get(""+M_Product_ID1);
										BigDecimal qty1=Env.ZERO;
										qty1=(BigDecimal)v.get(1);
										sumQty=qty1.add(qty2);
										v.set(1,sumQty);
									}
									else
									{
										sumQty=qty2;
										v.add(0, product1.getValue());
										v.add(1,sumQty);
										moveMap.put(""+M_Product_ID1, v);
									}
					}
				}		
				//if no row selected		
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered=false;// 29 July 09
					return;
				}

				//12 Oct 09
				BigDecimal qty3=Env.ZERO;
				givenMovementList_msg=givenMovementList_msg+"<tr><td colspan=4>";
				Set entries = moveMap.entrySet();
			    Iterator it = entries.iterator();
			    while (it.hasNext()) 
			    {
			      Map.Entry entry = (Map.Entry) it.next();
			      Vector v1=new Vector();
			      v1=(Vector)entry.getValue();
			      String prodVal=(String)v1.get(0);
			      BigDecimal qty1=(BigDecimal)v1.get(1);
			      String str=prodVal+":"+qty1;
			      givenMovementList_msg=givenMovementList_msg+"" +
			      		"<tr >" +
			      		"<td BGCOLOR='#87AFC7'><font size=-2>"+prodVal+"</font></td>" +
			      		"<td BGCOLOR='#FFFF00'><font size=-2>"+qty1+"</font></td>" +
						"</tr>" 
					;
			      qty3=qty3.add(qty1);
			    }
			    givenMovementList_msg=givenMovementList_msg+"</td></tr>" ;
				 givenMovementList_msg=givenMovementList_msg+"" +
			 		"<tr>" +
			 			"<td ><font size=-2>GrantTotal:</font></td>" +
			 			"<td colspan=3><font size=-1><center>Product:<b>"+qty3+"</center></b></font></td>" +
			 		"</tr>" +
			 		"";

				givenMovementList_msg=givenMovementList_msg+"</table>";
				givenMovementList_msg=givenMovementList_msg+"<table>";
				
				
				
				
				try {
					FDialog.ask(m_WindowNo, form,givenMovementList_msg, new Callback<Boolean>() {
						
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
											
											if(isSave)
											{	
												if(info !=null && !info.equals(""))
												{
													//01 Sep 09				
													FDialog.info(m_WindowNo, form, info);	
												}
											}
											else{
												if(info !=null && !info.equals(""))
												{
													FDialog.error(m_WindowNo, form, "Rollbacked:",errorMsg);info="";												
												}
											}
											
											//
											try
											{
												SessionManager.getAppDesktop().closeActiveWindow();
											}
											catch (Exception e3) 
											{
												errorMsg=e3.getMessage();
												System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
											}
										}
										else
										{
											info="Record Already Saved.";
											FDialog.info(m_WindowNo, form, info);
										}
										isEntered=false;// 29 July 09
									
									} 
									catch (Exception e) {
									// TODO: handle exception
									}
								}
								else
								{
									isEntered=false;// 29 July 09
									return;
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
	}	//	actionPerformed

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
		save_Move();
		//return isSave;
	}	//	cmd_save
	
	
	private void save_Move() throws Exception
	{
		//20 Aug 09
		String shortage_msg1="";
		boolean isInsufficient=false;
		//checking for shortage of current product
		if(productCategory_ID==1)
		{
			shortage_msg1=isAvailableCurrentProducts(); // 11 Nov 09
		}
		else if(productCategory_ID==2)
		{
			shortage_msg1=isAvailableCurrentProducts1(); // 15 Nov 09
		}
		if(shortage_msg1!=null && !shortage_msg1.equals(""))
		{
			isInsufficient=true;
		}
		if(isInsufficient)
		{
			isEntered=false;// 29 July 09
			isSave=false;
			info=shortage_msg1;
		}
		else
		{
			//get current timestamp
			Timestamp now = new Timestamp(System.currentTimeMillis()); 
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();
			//  Locator
			Object locatorFieldvalue =null;
			ListItem listitem = locatorField.getSelectedItem();
			KeyNamePair locatorFieldKeyNamePair = null;
			int M_Locator_ID=0;
			if (listitem != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			if(locatorFieldvalue!=null)
			{
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			
			
			//  Locator To
			int M_LocatorTo_ID =0;
			Object moveOrgFieldvalue =null;
			ListItem moveOrgFieldvalueListitem = moveOrgField.getSelectedItem();
			KeyNamePair moveOrgKeyNamePair = null;
			if (moveOrgFieldvalueListitem != null)
			{
				moveOrgKeyNamePair = (KeyNamePair)moveOrgFieldvalueListitem.getValue();
				moveOrgFieldvalue= moveOrgKeyNamePair.getKey();
			}
			if(moveOrgFieldvalue!=null)
			{
				M_LocatorTo_ID = Integer.valueOf( moveOrgFieldvalue+"").intValue();
			}

			
			if(M_LocatorTo_ID <= 0)//less than or equl
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select org for movement");
				return;
			}


			Object wareHouseFieldvalue =null;
			ListItem wareHouse_listitem = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			int M_Warehouse_ID=0;
			if (wareHouse_listitem != null)
			{
				wareHouseFieldKeyNamePair = (KeyNamePair)wareHouse_listitem.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
			}
			if(wareHouseFieldvalue!=null)
			{
				M_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue+"").intValue();
			}
	
	
			MMovement mMovement =null;
			boolean isMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			M_Movement_ID=0; // 01Sep 09
			//validations
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					 int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
					 product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
					 productName=product1.getName();
	
					 BigDecimal movementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
					 TotalMovementQty=TotalMovementQty.add(movementQty);
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
	
					TotalQty=Env.ZERO;
					//System.out.print("TotalQty::"+TotalQty+"TotalQty.compareTo(m_AvlQty)::"+TotalQty.compareTo(m_AvlQty));
					//if (movement qty +candling qty + cracked qty +damaged qty) > avlQty
					if(TotalQty.compareTo(m_AvlQty)==1)
					{
						FDialog.error(m_WindowNo, form, "Error", "(movement qty) must be less than avlQty .["+product1.getName()+"-"+product1.getValue()+""+"]");
						return;
					}
				}
			}		
			//if no row selected		
			if(!isAtLeastOneSelected)
			{
				FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
				return;
			}
			//start saving
			try{
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("WOrgProductMovement.java=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
				
				if(trx.isActive())
			     {	
			     set_TrxName(trx.getTrxName());
			//	for all product lines
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					//insert product componenets
					BigDecimal MovementQty = new BigDecimal(((Textbox)m_MovQtyList.get(i)).getValue());
					int M_Product_ID = ((Integer)m_productList.get(i)).intValue();
					int M_AttributeSetInstance_ID=0;
					if(productCategory_ID==1)
					{
						String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
						M_AttributeSetInstance_ID = Integer.parseInt(m_attributesetInsFromId_str);
					}
					int M_AttributeSetInstanceTo_ID=0;
					M_AttributeSetInstanceTo_ID=M_AttributeSetInstance_ID;
					
					String m_AvlQty_str= (String)m_AvlQtyList.get(i);
					BigDecimal m_AvlQty=new BigDecimal(m_AvlQty_str);
					String description="";
					int C_DocType_ID=0;
					if(TotalMovementQty.compareTo(Env.ZERO)==1 && !isMovementCreated)
					{	
						mMovement = new MMovement (Env.getCtx(), 0, get_TrxName());
						description=desc.getValue();
						mMovement.setDescription(description);
						C_DocType_ID=1000022;//Material Movement
						mMovement.setMovementDate(DateTrx);
						mMovement.setC_DocType_ID(C_DocType_ID);
						mMovement.setApprovalAmt(Env.ZERO);
						mMovement.setAD_Org_ID(AD_Org_ID);
						boolean isSavemMovement=mMovement.save();
						if(!isSavemMovement)
						{
							System.out.println("Movement not saved");
						}
						else
						{
							//01 Sep 09
							M_Movement_ID=mMovement.get_ID();
						}
						info=info+"[MovementRef:"+mMovement.getDocumentNo()+"] \n";
						isMovementCreated=true;
					}
					
					String mMovemenDocumentNo="";
					if(mMovement !=null)
					{
						mMovemenDocumentNo=mMovement.getDocumentNo();
					}
					
					MMovementLine mMovementLine=null;
					if(MovementQty.compareTo(Env.ZERO)==1)
					{	
						mMovementLine=new MMovementLine(mMovement);
						mMovementLine.setM_Product_ID(M_Product_ID);
						mMovementLine.setM_Locator_ID(M_Locator_ID);
						if(productCategory_ID==1)
						{	
							mMovementLine.setM_AttributeSetInstance_ID(M_AttributeSetInstance_ID);
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
							mMovementLine.setM_AttributeSetInstanceTo_ID(M_AttributeSetInstanceTo_ID);
						}
						if(productCategory_ID==2)
						{	
							mMovementLine.setM_LocatorTo_ID(M_LocatorTo_ID);
							mMovementLine.setM_AttributeSetInstance_ID(0);
						}
						mMovementLine.setMovementQty(MovementQty);
						mMovementLine.setAD_Org_ID(AD_Org_ID);
						mMovementLine.setTargetQty(Env.ZERO);
						mMovementLine.setConfirmedQty(Env.ZERO);
						boolean isSavemMovementLine=mMovementLine.save();
						if(!isSavemMovementLine)
						{
							System.out.println("MovementLine not saved");
						}
					}
					int mMovementLine_LineNo=0;
					if(mMovementLine !=null)
					{
						mMovementLine_LineNo=mMovementLine.getLine();
					}
				}	//	line selected
			}	//	for all bom lines
	
			//start processes
			if(mMovement !=null)
			{	
				//01 Sep 09
				if(isMovementCreated)
				{	
					System.out.println("run process 1 start");
					String status = mMovement.completeIt();
					if(status.equals("IN")){
						errorMsg = "This could be current cost issue. Please check product's current cost & quantity.";
					}
					mMovement.setDocStatus(status);
					mMovement.save();
					System.out.println("run process 1 end\n\n\n\n\n\n======================================");
					isSave=true;
				}
				else
				{
					info="Error :Movement Not Saved";
					isSave=false;
				}
			}
			System.out.println("WOrgProductMovement.java=====before commite 11");
			// before commit....checking....
			if(mMovement.isProcessed() && mMovement.getDocStatus().equals(mMovement.DOCSTATUS_Completed))
			 {
				trx.commit();
			    isSave = true;
			    System.out.println("WOrgProductMovement.java=====commited 11");
			 }
			else
			{
				System.out.println("Organization Product Movement is not saved ");
				isSave=false;
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					errorMsg=e1.getMessage();
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";

			}
		   }
		   else { // Transaction is not active
			    System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
			}	
		  }catch (Exception e)
		   {
			  	errorMsg=e.getMessage();
			    System.out.println("Organization Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
				isSave=false;
				System.out.println("Excep"+e.getMessage());
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					errorMsg=e1.getMessage();
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				//No Production order created
				info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		   }
		   finally{
			   if(trx != null) trx.close();
		   }	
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
		//System.out.println("name::"+name);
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
			}
	
			if((""+name).equals("M_Locator_ID"))
			{
				M_Locator_ID=Integer.parseInt((""+value));
			}
			
			//============Added by Shusmita on 2019-02-19
			if((""+name).equals("Date"))
			{
				if(productCategory_ID == 1){
					/*productField.removeAllItems();
			    	productField.clearSelection();
			    	locatorField.clearSelection();
			    	clearSelection();
			    	M_Locator_ID=0;*/
			    	
			    	productField.removeAllItems();
					KeyNamePair[] productPair = null ;
					ArrayList list1 = new ArrayList();
					list1.add (new KeyNamePair(-1, "-Select-"));
					ArrayList distinct_productList=new ArrayList();
					if(productCategory_ID==1 && M_Locator_ID >0 && hatch_Date_ID > 0) 
					{
						distinct_productList=this.getDistinctProductListWithAttribute(AD_Org_ID,M_Locator_ID);
					}
					// combinig Arraylist
			        for(int a = 0; a < distinct_productList.size(); a++)
			        {
			    	   list1.add(distinct_productList.get(a));
			        }
			        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
					list1.toArray(retValue1);
					productPair=retValue1;
					for (int i = 0; i < productPair.length; i++)
					{
						productField.appendItem(productPair[i].getName(), productPair[i]);
					}
			    	productLabel.setVisible(true);
			    	productField.setVisible(true);
			    	clearSelection();
			    	m_selectionList.clear();
				}
		    	return;
			}
			//============End
			
			//productCategory_ID
		}

		KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
		wareHouseField.removeAllItems();
		locatorField.removeAllItems();
		dispose();
		for (int i = 0; i < keyNamePair.length; i++)
		{
			wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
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

	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 *  @author Muntasim
	 *  @date 23 May 09
	 */
	private String isPeriodOpen() throws Exception
	{
		//Muntasim 20 May
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	/*
	 * 19 Aug 09
	 * get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList1(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				//" s.QtyOnHand-s.QtyReserved AS QtyAvailable,"+ //5
				//" (coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable,"+ //5  19 Nov 09
				" (coalesce(s.qtyonhand, 0)) AS QtyAvailable,"+
				//-- Instance
				" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				// " AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
				 " order by p.Value" +
				"");
		//System.out.println("getProductList1 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(8));             //  2-attrib from     //=================line2[attrib set from]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					line.add(rs.getString(6));      //=================line4[attrib set from id]
					data.add(line);
					
					int productId=rs.getInt(1);
					String attributesetInstanceFromId=rs.getString(6);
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


	
	/*
	 * 19 Aug 09
	 * get all products with attribute set instance id and qty with zeros
	 */

	public ArrayList getProductList2(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				//-- Product
				" s.M_Product_ID,p.Value,p.Name,"+  //1,2,3
				//--  Locator
				" s.M_Locator_ID, "+// 4
				//-- Storage
				//" sum (s.QtyOnHand-s.QtyReserved) AS QtyAvailable"+ //5
				//" sum(coalesce(case when s.qtyreserved < 0 then s.qtyonhand else s.qtyonhand - s.qtyreserved end,0)) AS QtyAvailable" + //2  19 Nov 09
				" sum(coalesce(s.qtyonhand, 0)) AS QtyAvailable" +
				//-- Instance
				//" s.M_AttributeSetInstance_ID, asi.M_AttributeSet_ID,asi.description"+ //6,7,8
				" FROM M_StorageOnhand s"+
				" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
				" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
				//" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				//get data by organization and location
				" WHERE " +
				" s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
				// " AND  (s.QtyOnHand-s.QtyReserved)!=0 " +
				 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
				 " order by p.Value" +
				"");
		//System.out.println("getProductList2 sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));       //  line0-Selection===================0
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					line.add(pp);                                                //===========line1[product key pair]
					line.add(rs.getString(5));      //  3-Qty available    		//================line3[available qty]
					data.add(line);
					int productId=rs.getInt(1);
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

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts() throws Exception
	{
		HashMap hm=new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				String productName=product1.getValue();
				String m_attributesetInsFromId_str= (String)m_attributesetInsFromList.get(i);
				int m_attributesetInsFromId=Integer.parseInt(m_attributesetInsFromId_str);
				BigDecimal birdQty = Env.ZERO;
				String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				BigDecimal m_AvlQty=m_AvlQty=new BigDecimal(m_AvlQty_str);
				birdQty=m_AvlQty;
				String key=M_Product_ID1+"-"+m_attributesetInsFromId;
				hm.put(key, birdQty);
			}
		}
		
		String shortage_msg="";
		int productId=0;
		String attributesetInstanceFrom="";
		String availableQty_str="";
		String attributesetInstanceFromId="";
		BigDecimal availableQty=Env.ZERO;
		ArrayList productList=this.getProductList1(AD_Org_ID,M_Locator_ID);
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			String key1="";
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				productId=pp.getKey();
				attributesetInstanceFromId=(String)productLine.get(4);
				availableQty_str=(String)productLine.get(3);
				availableQty=new BigDecimal(availableQty_str);
				key1=productId+"-"+attributesetInstanceFromId;
			}
			if(hm.containsKey(key1))
			{
				BigDecimal availableQty1=(BigDecimal)hm.get(key1);
				if(availableQty.compareTo(availableQty1)<0)
				{
					shortage_msg="<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}
		return shortage_msg;
	}
	

	/*
	 * 19 Aug 09
	 * 
	 */
	private String isAvailableCurrentProducts1() throws Exception
	{
		HashMap hm=new HashMap();
		for (int i = 0; i < m_selectionList.size(); i++)
		{
			if (isSelectionSelected(m_selectionList.get(i)))
			{
				int M_Product_ID1 = ((Integer)m_productList.get(i)).intValue();
				MProduct product1 = new MProduct(Env.getCtx(),M_Product_ID1,null);
				String productName=product1.getValue();
				BigDecimal othersQty = Env.ZERO;
				String m_AvlQty_str= (String)m_AvlQtyList.get(i);
				BigDecimal m_AvlQty=m_AvlQty=new BigDecimal(m_AvlQty_str);
				othersQty=m_AvlQty;
				String key=""+M_Product_ID1;
				hm.put(key, othersQty);
			}
		}
		
		String shortage_msg="";
		int productId=0;
		String availableQty_str="";
		BigDecimal availableQty=Env.ZERO;
		ArrayList productList=this.getProductList2(AD_Org_ID,M_Locator_ID);
		for (int i = 0; i < productList.size(); i++)
		{
			Vector productLine=(Vector)productList.get(i);
			String key1="";
			for(int k=0;k<productLine.size();k++)
			{
				KeyNamePair pp=(KeyNamePair)productLine.get(1);
				productId=pp.getKey();
				availableQty_str=(String)productLine.get(2);
				availableQty=new BigDecimal(availableQty_str);
				key1=""+productId;
			}
			if(hm.containsKey(key1))
			{
				BigDecimal availableQty1=(BigDecimal)hm.get(key1);
				if(availableQty.compareTo(availableQty1)<0)
				{
					shortage_msg="<font color='red'>Insufficient inventory,Can not continue.<br>Please Try Later.</font>";
					break;
				}
			}
		}
		return shortage_msg;
	}

	/**
	 *  Check if Line is created
	 *  
	 *  @author Muntasim
	 *  @date 01 Sep 09
	 */
	private boolean isLineCreated(int headerId) throws Exception
	{
		boolean isCreated=false;

		StringBuffer sql = new StringBuffer("");
		sql.append(
				"SELECT"+ 
				" M_MovementLine_ID "+
				" FROM M_MovementLine"+
				" WHERE " +
				" M_Movement_ID="+headerId+"" +
				"");
		//System.out.println("isLineCreated sql::"+sql.toString());
		//log.fine("isLineCreated SQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next())
				{
					isCreated=true;
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return isCreated;
	}
	
	/*
	 * @date 01 Sep 09
	 * Delete alll the records as an error has been occured.
	 * 
	 */
	private boolean deleteAllRecords() throws Exception 
	{
		boolean retVal=false;
		try
		{
			String sql="";
			sql = " DELETE  FROM M_MovementLine "
				+ " WHERE M_Movement_ID in "
				+ "("+M_Movement_ID+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
			sql = " DELETE  FROM M_Movement"
				+ " WHERE M_Movement_ID in "
				+ "("+M_Movement_ID+")";
			System.out.println("sql::"+sql);
			DB.executeUpdate(sql, null);
		}
		catch (Exception e)
		{
			System.out.println(e.getMessage());
		}
		return retVal;
	}
	
	/*
	 * @date 11 Aug 09
	 */
	public int getOrgID()
	{
		return orgID;
	}
	
	/*
	 * @date 11 Aug 09
	 */
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
	
	/*
	 * Muntasim 
	 * 21 Dec 09
	 * 
	 */
	public void clearSelection()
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
		
		if(summaryRow !=null)
		{
			summaryRow.getChildren().clear();
		}
		
		if(summaryRows !=null)
		{
			summaryRows.getChildren().clear();
		}
		
		if(productListPanel !=null)
		{
			productListPanel.getChildren().clear();
		}
	}
	
	
	public ArrayList getDistinctProductListWithAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		//===============Added by Shusmita on 2019-02-19
		String hatchSqlExt="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if(hatch_Date_ID == 2){
			hatchSqlExt = " AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') = to_date('"+DateTrx+"','YYYY-MM-DD') ";
		}
		if(hatch_Date_ID == 3){
			hatchSqlExt = " AND to_date(split_part(asi.description,'_',7), 'DD-MM-YYYY') < to_date('"+DateTrx+"','YYYY-MM-DD') ";
		}
		//=========End
		
			sql = new StringBuffer("");
			sql.append(
			"SELECT"+ 
			//-- Product
			" distinct(s.M_Product_ID),p.Value"+  //1,2,3
			" FROM M_StorageOnhand s"+
			" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
			" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
			" LEFT OUTER JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
			//get data by organization and location
			" WHERE " +
			"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
			"" +hatchSqlExt+ //============Added by Shusmita on 2019-02-19
			//get filter by product category Bird
			 " and p.M_Product_ID in"+ 
			"("+
			" select m_product_id from m_product p,m_product_category pc"+ 
			" where "+
			" p.m_product_category_id =pc.m_product_category_id and"+ 
			" (p.m_attributeset_id is not null or pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') ))"+
			" )" +
			 " AND  (s.QtyOnHand)!=0 " +
			 " order by p.Value" +
			"");
			//System.out.println("getDistinctProductListWithAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
			//log.fine("InvSQL=" + sql.toString());
				try
				{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					int count=0; // 23 Feb 10
					while (rs.next())
					{
						KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
						data.add(pp);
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

	/*
	 *  11 Nov 09 
	 */
	public ArrayList getDistinctProductListWithOutAttribute(int AD_Org_ID,int M_Locator_ID)
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";

		sql = new StringBuffer("");
		sql.append(
		"SELECT"+ 
		//-- Product
		" distinct(s.M_Product_ID),p.value||'  ['|| p.Name ||']',p.Value"+  //1,2,3
		" FROM M_StorageOnhand s"+
		" INNER JOIN M_Locator l ON (s.M_Locator_ID=l.M_Locator_ID)"+
		" INNER JOIN M_Product p ON (s.M_Product_ID=p.M_Product_ID)"+
		//get data by organization and location
		" WHERE " +
		"s.AD_Org_ID="+AD_Org_ID+" AND s.M_Locator_ID="+M_Locator_ID+" AND s.AD_Client_ID="+AD_Client_ID+"" +
		 " and p.M_Product_ID not in"+ 
			"("+
			" select m_product_id from m_product p,m_product_category pc"+ 
			" where "+
			" p.m_product_category_id =pc.m_product_category_id and"+ 
			" (p.m_attributeset_id is not null or pc.m_product_category_parent_id in (select m_product_category_id from m_product_category where  ad_client_id="+AD_Client_ID+" and (name like 'Bird' or name like 'Egg') ))"+
			" )" +
		 " group by s.M_Product_ID,p.Value,p.Name,s.M_Locator_ID" +
		 " HAVING sum (s.QtyOnHand) !=0" +
		 " order by p.Value" +
		 "");

		//System.out.println("getDistinctProductListWithOutAttribute sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					KeyNamePair pp = new KeyNamePair(rs.getInt(1), rs.getString(2));//--product id,name
					data.add(pp);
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
}
