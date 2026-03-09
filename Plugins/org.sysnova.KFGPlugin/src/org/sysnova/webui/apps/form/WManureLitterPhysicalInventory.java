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
 *  
 * @author	shyamal@sysnova.com on: 6-01-21
*/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Properties;
import java.util.logging.Level;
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
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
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
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

public class WManureLitterPhysicalInventory implements IFormController, EventListener<Event> , ValueChangeListener 
{
	///private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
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
	private static CLogger log = CLogger.getCLogger(WManureLitterPhysicalInventory.class);
	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	String trxName="KFGManureLitter";
	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	GridField m_gridField=null;
    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox locatorField = new Listbox();
	private Label wareHouseLabel = new Label();
	private int AD_Org_ID=0;
	private int M_Locator_ID=0;
	int ad_warehouse_id=0;
	
	private Label descriptionLabel = new Label();
	private Textbox description = new Textbox();
	
	Grid productLayout = GridFactory.newGridLayout();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	Panel productListPanel = new Panel();
	private String info="";
	int M_Inventory_ID=0;
	int statusID=0;
	boolean isSave=false;
	boolean isEntered=false;
	String versionNo="v 1.4.1 2010/12/21";
	
	public WManureLitterPhysicalInventory()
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
			//createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			form.appendChild(grpSelectionPanel);
			form.appendChild(grpSelectProd);
		 	form.setBorder("normal");
		 	enableOK();
			form.appendChild(confirmPanel);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}

	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
	}	//	dispose
	

	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 3660, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		
	//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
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
              }
              else
              {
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
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue(Msg.translate(Env.getCtx(), "M_Warehouse_ID"));
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));

		Caption caption = new Caption("Location Selection");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = GridFactory.newGridLayout();
		Grid parameterLayoutDesc = GridFactory.newGridLayout();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);
		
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
		
		KeyNamePair[] locatorKeyNamePair = getLocators("0");
		locatorField.setRows(1);
		locatorField.setMold("select");
		
		for (int i = 0; i < locatorKeyNamePair.length; i++)
		{
			locatorField.appendItem(locatorKeyNamePair[i].getName(), locatorKeyNamePair[i]);
		}

		row1.appendCellChild(locatorLabel,1);
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);

		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);

		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.addEventListener(Events.ON_CHANGE, this);

		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);

		parameterPanel.appendChild(parameterLayoutDesc);
		parameterLayoutDesc.setVisible(true);
		rows = parameterLayoutDesc.newRows();
		row1 = rows.newRow();
		descriptionLabel.setValue("Description");
		descriptionLabel.setTooltiptext("Description");
		description = new Textbox();
		description.setValue("");
		///description.setWidth("100%");
		description.setStyle("width:100%;left:100%");
		row1.appendCellChild(descriptionLabel,1);
		row1.appendCellChild(description,8);
		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		
		confirmPanel.setEnabled("Ok", false);
	}
	
	private void createSelectionPanel1()
	{
		
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);

		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = GridFactory.newGridLayout();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		row1 = rows.newRow();
		row1.appendCellChild(orgLabel,1);
		row1.appendCellChild(orgField.getComponent(),2);

		row1 = rows.newRow();		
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
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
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
		row1.appendCellChild(locatorField,2);
		locatorField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);

		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.addEventListener(Events.ON_CHANGE, this);

		
		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}

	private void createSelectionPanel2()
	{
		orgLabel.setValue("Org:");
		orgLabel.setTooltiptext(versionNo);
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		
		wareHouseLabel.setValue("WareHouse");
		Caption caption = new Caption("Location Selection");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = GridFactory.newGridLayout();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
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
		
		
		row1 = rows.newRow();
		row1.appendCellChild(dateLabel.rightAlign(),1);
		row1.appendCellChild(dateField.getComponent(),2);

		KeyNamePair[] locatorKeyNamePair = getLocators(""+wareHouseId);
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
		
		// 17 June 09 
		row1 = rows.newRow();		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		row1.appendCellChild(lblProduct,1);
		row1.appendCellChild(productField,2);
		productField.addEventListener(Events.ON_SELECT, this);

		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		row1.appendCellChild(lblQty,1);
		row1.appendCellChild(productQty,2);
		productQty.addEventListener(Events.ON_CHANGE, this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", false);
	}

	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	

	private KeyNamePair[] getProducts()
	{
		String sql ="" 
			+ " SELECT M_Product_ID, p.value||' '||p.Name " 
			+ " from m_product p WHERE p.IsActive='Y' and M_PartType_ID in(select M_PartType_ID from M_PartType where name ilike '%Physical%') " //p.value in('99448','99453') "
			+ " ORDER BY p.value ";
		System.out.println("getProducts::sql"+sql);
		
		return DB.getKeyNamePairs(sql, true);
	}	//	getProducts

	
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,Value  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" AND value not like '%Godown%'"
					+" ORDER BY Value";
			
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}
	
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	private KeyNamePair[] getLocators(String wareHouseId)
	{
		String sql = ""
			+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
					"WHERE  M_Warehouse_ID="+wareHouseId
					///+" AND value like '%-RawMaterials%'"
					+" ORDER BY Value";
			
		System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Locator", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}


	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == locatorField)
		{
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
				enableOK();
			}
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
					KeyNamePair[] keyNamePair = getLocators(""+ad_warehouse_id);
					locatorField.removeAllItems();
					for (int i = 0; i < keyNamePair.length; i++)
					{
						locatorField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		}
		//	Product / Qty
		else if (source == productField || source == productQty)
		{
			try
			{
				m_qty = new BigDecimal(productQty.getValue());
			}
			catch(Exception e1)
			{
				System.out.println("Exception:"+e1.getMessage());
				FDialog.error(m_WindowNo, form, "Error", "Give correct Qty Entry");
				isEntered=false;
				return;
			}

			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			
			///createMainPanel();
			enableOK();
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			if(isEntered)
			{
			  return;	
			}
			else
			{
				isEntered=true;	
			}
			
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
				isEntered=false;// 29 July 09
				return ;
			}
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			
			int M_Locator_ID =0;
			if(locatorFieldvalue !=null)
			{	
				M_Locator_ID = Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			if(M_Locator_ID <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "Select Locator.");
				isEntered=false;
				return;
			}
			ListItem productListitem = productField.getSelectedItem();
			KeyNamePair  productKeyNamePair= null;
			Object productFieldvalue =null;
			if (productListitem != null)
			{
				productKeyNamePair = (KeyNamePair)productListitem.getValue();
				productFieldvalue= productKeyNamePair.getKey();
			}

			int prod_id=0;
			if(productFieldvalue !=null)
			{	
				prod_id = Integer.valueOf( productFieldvalue+"").intValue();
			}
			if(prod_id <= 0)
			{
				FDialog.error(m_WindowNo, form, "FillMandatory", "select Feed to Produce.");
				isEntered=false;
				return;
			}
		   if (m_product != null && (orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
		   {
			   try 
			   {
						if(m_qty.compareTo(Env.ZERO)!=1)
						{
							FDialog.error(m_WindowNo, form, "Error", "Qty Can not be equal/less than Zero.");
							isEntered=false;
							return ;
						}
						try 
						{
							String givenProductList_msg="<br><b><font size=2>Confirm Physical Inventory Qty.</font></b><br><table border='1'>" +
									"<tr BGCOLOR='#FFFF00'><td colspan=2><font size=1>"+m_product.getValue()+"-"+m_product.getName()+"</font></td><td colspan=2><font size=1>Qty:"+m_qty+"</font></td></tr>";
							givenProductList_msg=givenProductList_msg+"</table>";
							try {
								FDialog.ask(m_WindowNo, form,givenProductList_msg, new Callback<Boolean>() {
									
									@Override
									public void onCallback(Boolean result) 
									{
											if(result)
											{
												if(!isSave)
												{	
													try {
														isSave=cmd_save();
													} catch (Exception e) {
														e.printStackTrace();
													}
												}
												else
												{
													info="Physical Inventory Already Saved.";
													FDialog.info(m_WindowNo, form, info);
												}
												///isEntered=false;
											}
											else
											{
												///isEntered=false;
												return ;
											}
											try
											{
												SessionManager.getAppDesktop().closeActiveWindow();
											}
											catch (Exception e3) 
											{
												System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
											}
											if(isSave)
											{	
												if(info !=null && !info.equals(""))
												{								
													FDialog.info(m_WindowNo, form, info);	
												}
											}
											else{
												if(info !=null && !info.equals(""))
												{
													FDialog.error(m_WindowNo, form, "Rollbacked:",info);info="";												
												}
											}
									}
								});
							} catch (Exception e2) {
								// TODO: handle exception
							}
						} catch (Exception e11) 
						{
							e11.printStackTrace();
							System.out.println("e11"+e11.getMessage());
						}
						catch(Error err)
						{
							System.out.println("err"+err.getMessage());
						}
				   } catch (Exception e1) 
				   {
					   e1.printStackTrace();
				   }
			   }
			   else
			   {
			   }
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed

	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = m_product != null;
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
			
		   if ((orgFieldValue != null && orgFieldValue.toString().length() > 0) && (locatorFieldvalue != null && locatorFieldvalue.toString().length() > 0))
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

	private boolean cmd_save() throws Exception
	{
		int inventoryID=save_PhysicalInventory();
		if(inventoryID>0) isSave=true;
		return isSave;
	}	//	cmd_save
	private int save_PhysicalInventory ()
	{
			Timestamp now = new Timestamp(System.currentTimeMillis());
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			//  Organization
			Object orgFieldvalue  = null;
			orgFieldvalue = orgField.getValue();
			int AD_Org_ID = Integer.valueOf( orgFieldvalue+"").intValue();

			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				M_Locator_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			
			//get product id
			ListItem listitem = productField.getSelectedItem();
			KeyNamePair pp = null;
			
			if (listitem != null)
				pp = (KeyNamePair)listitem.getValue();
			
			m_product = MProduct.get (Env.getCtx(), pp.getKey());
			int M_Product_ID=m_product.getM_Product_ID();
			
			String description1="";
			description1=new String(description.getValue());
			boolean isProcessed=false;
			try
			{
				trx = Trx.get(Trx.createTrxName(trxName), true);
				System.out.println("Physical Inventory for Manure and litter=====trx.getTrxName()::"+trx.getTrxName());
				System.out.println("IsTransaction Active: "+trx.isActive());		      	
		      	trx.start();
				System.out.println("IsTransaction Active: "+trx.isActive());
			   if(trx.isActive())
			   {
				set_TrxName(trx.getTrxName());   
				MInventory mi=new MInventory(Env.getCtx(),0,get_TrxName());
				mi.setAD_Org_ID(AD_Org_ID);
				mi.setM_Warehouse_ID(ad_warehouse_id);
				mi.setMovementDate(DateTrx);
				mi.setC_DocType_ID(1000023);
				mi.setDescription(description1);
				mi.setDocAction(mi.DOCACTION_Complete);
		      	mi.setIsApproved(true);
		      	mi.setProcessed(false);
				
				boolean isSavePI=mi.save();
				M_Inventory_ID=mi.getM_Inventory_ID();
				if(!isSavePI)
				{
					info="Error :Not Saved Physical Inventory";
				}
				else
				{
				String PIName="Phisical Inventory Document No: "+mi.getDocumentNo();
				info="["+PIName+"]";

				MInventoryLine mil = new MInventoryLine(Env.getCtx(),0,get_TrxName());
				mil.setM_Product_ID(M_Product_ID);
				mil.setM_Locator_ID(M_Locator_ID);
				mil.setM_Inventory_ID(M_Inventory_ID);
				mil.setAD_Org_ID(AD_Org_ID);
				mil.setQtyCount(m_qty);
				mil.setInventoryType("C");
				mil.setC_Charge_ID(1001516); /// "50252501-Other Inventory Adjustment"
				mil.setProcessed(false);
				mil.save();
		
				int M_InventoryLine_ID=mil.getM_InventoryLine_ID();
				System.out.println(M_InventoryLine_ID);
					if(mi.getM_Inventory_ID()>0 && mil.getM_InventoryLine_ID()>0)
					{
						isProcessed=mi.processIt(mi.DOCACTION_Complete);
						if(isProcessed)
						{
							if (!mi.save()) {
								trx.rollback();
								info = info
										+ "Not saved in inventory. try again !!! ";
							}
						}
						if(!isProcessed)
						{
							info="<font color=red> Error :Physical Inventory id:"+M_Inventory_ID+" Not Saved, May not have cost.</font>";
							isSave=false;
							try
							{
								trx.rollback();
							}
							catch(Exception e1)
							{
								System.out.println("trx Rollback Excep"+e1.getMessage());
							}
						}
						else
						{
							trx.commit();
							isSave=true;
						}
					}
			   }
			  }
			else {
				System.out.println("Error :Transaction "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";	
				}
  
			}
			catch(Exception e)
			{
				info="<font color=red> Error :Phisical Inventory ID:"+M_Inventory_ID+" Not Saved.Plese Give entry Again.</font>";
				isSave=false;
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				
			}
			finally
			{
				if(trx != null)
				  trx.close();
			}
		return M_Inventory_ID;
	}

	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		
		//System.out.println("value Change::"+value);
		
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
}