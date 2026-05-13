/******************************************************************************
 * Copyright (C) 2009 Low Heng Sin                                            *
 * Copyright (C) 2009 Idalica Corporation                                     *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 *****************************************************************************/

/**
 * Shyamal 0n 25-11-14: To make MR faster for select PO.
 * Related files for this changes:
 * client.src.org.compiere.grid:CreateFrom.java, VCreateFromInvoiceUI.java, VCreateFromShipmentUI.java
 * zkwebui forms: WCreateFromShipmentUI.java, WCreateFromInvoiceUI.java.
 * org.compiere.model.MLocatorLookup.java
 */

package org.adempiere.webui.apps.form;

import java.sql.Timestamp;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.apps.form.WCreateFromWindow;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
//import org.compiere.grid.CreateFromRequisition;
import org.compiere.model.GridTab;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.util.CLogger;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.grid.CreateFromRequisition;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;

/**
 * 
 * @author Shyamal on 24-05-2017
 *
 */

public class WCreateFromRequisitionRFQ extends CreateFromRequisition implements EventListener<Event>, ValueChangeListener
{
	private WCreateFromWindow window;
	
	public WCreateFromRequisitionRFQ(GridTab tab) 
	{
		super(tab);
		log.info(getGridTab().toString());
		
		window = new WCreateFromWindow(this, getGridTab().getWindowNo());
		
		p_WindowNo = getGridTab().getWindowNo();

		try
		{
			if (!dynInit())
				return;
			zkInit();
			setInitOK(true);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
			setInitOK(false);
		}
		AEnv.showWindow(window);
	}
	
	/** Window No               */
	private int p_WindowNo;

	/**	Logger			*/
	private CLogger log =CLogger.getCLogger(WCreateFromRequisitionRFQ.class);
			//CLogger.getCLogger(getClass());
			

    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Label dateLabel1 = new Label();
	private WDateEditor dateField1 = new WDateEditor();
	
	protected Label ProductLabel = new Label();
	protected WEditor ProductField;
	
	private Timestamp dateFrom = null;
	private Timestamp dateTo = null;
	
	private int M_Product_ID = 0;
	private Textbox RequisitionNoField = new Textbox();
	private Label RequisitionNoLabel = new Label();
    
	/**
	 *  Dynamic Init
	 *  @throws Exception if Lookups cannot be initialized
	 *  @return true if initialized
	 */
	public boolean dynInit() throws Exception
	{
		log.config("");
		
		super.dynInit();
		
		window.setTitle(getTitle());
		
		RequisitionNoField.setWidth("150px");
		RequisitionNoField.addEventListener(Events.ON_CHANGE, this);

		///dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		dateField=new WDateEditor("dateFrom", true, false, true,null);
		///dateField1.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		dateField1=new WDateEditor("dateTo", true, false, true,null);
		
		initProduct();
		ProductField.addValueChangeListener(this);
		return true;
	}   //  dynInit
	
	protected void zkInit() throws Exception
	{
		RequisitionNoLabel.setValue("Requisition No");
    	dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date From"));
    	dateLabel1.setText(Msg.getMsg(Env.getCtx(), "Date To"));
    	ProductLabel.setText(Msg.getElement(Env.getCtx(), "M_Product_ID"));

		Borderlayout parameterLayout = new Borderlayout();
		parameterLayout.setHeight("110px");
		parameterLayout.setWidth("100%");
    	Panel parameterPanel = window.getParameterPanel();
		parameterPanel.appendChild(parameterLayout);
		
		Grid parameterStdLayout = GridFactory.newGridLayout();
    	Panel parameterStdPanel = new Panel();
		parameterStdPanel.appendChild(parameterStdLayout);

		Center center = new Center();
		parameterLayout.appendChild(center);
		center.appendChild(parameterStdPanel);
		
		parameterStdPanel.appendChild(parameterStdLayout);
		Rows rows = (Rows) parameterStdLayout.newRows();
		Row row = rows.newRow();
        row = rows.newRow();
        
       
        row.appendCellChild(dateLabel.rightAlign(),1);
    	row.appendCellChild(dateField.getComponent(),1);
    	dateField.addValueChangeListener(this);
    	
    	row.appendCellChild(dateLabel1.rightAlign(),1);
    	row.appendCellChild(dateField1.getComponent(),1);
    	dateField1.addValueChangeListener(this);
    	
    	Row row1 = rows.newRow();
    	row1 = rows.newRow();
 		row1.appendCellChild(RequisitionNoLabel,1);
 		row1.appendCellChild(RequisitionNoField,1);
         
    	row1.appendCellChild(ProductLabel.rightAlign(),1);
    	if (ProductField != null)
			row1.appendCellChild(ProductField.getComponent(),1);
	}

	private boolean 	m_actionActive = false;
	
	/**
	 *  Action Listener
	 *  @param e event
	 * @throws Exception 
	 */
	int C_Order_ID=0;
	String ReqDocNo="";
	public void onEvent(Event e) throws Exception
	{
		
Object source = e.getTarget();
		
		if((source == RequisitionNoField))
		{
			ReqDocNo = RequisitionNoField.getValue().trim();
			loadRequisition(ReqDocNo, M_Product_ID, dateFrom, dateTo);
		
		}
	}
	

	/**
	 *  Change Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		log.config(e.getPropertyName() + "=" + e.getNewValue());

		//  BPartner - load Order/Invoice/Shipment
		if (e.getPropertyName().equals("M_Product_ID"))
		{
			M_Product_ID = Integer.parseInt((""+e.getNewValue()));
		}
		else if(e.getPropertyName().equals("dateFrom"))
		{
			dateFrom = (Timestamp)dateField.getValue();
		}
		else if(e.getPropertyName().equals("dateTo"))
		{
			dateTo = (Timestamp)dateField1.getValue();
		}
		if(dateFrom!=null && dateTo!=null)
		loadRequisition(ReqDocNo, M_Product_ID, dateFrom, dateTo);
		window.tableChanged(null);
	}   //  vetoableChange
	
	
	protected void initProduct () throws Exception
	{
		//  load product
		int AD_Column_ID = 1402;
		MLookup lookup = MLookupFactory.get (Env.getCtx(), p_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		ProductField = new WSearchEditor ("M_Product_ID", true, false, true, lookup);
		//
		int M_Product_ID = Env.getContextAsInt(Env.getCtx(), p_WindowNo, "M_Product_ID");
		ProductField.setValue(new Integer(M_Product_ID));

	}   //  initProduct


	protected void loadRequisition (String RequisitionNoField, int M_Product_ID, Timestamp dateFrom, Timestamp dateTo)
	{
		loadTableOIS(getRequisitionData(RequisitionNoField, M_Product_ID, dateFrom, dateTo));
	}
	
	
	/**
	 *  Load Order/Invoice/Shipment data into Table
	 *  @param data data
	 */
	protected void loadTableOIS (Vector<?> data)
	{
		window.getWListbox().clear();
		
		//  Remove previous listeners
		window.getWListbox().getModel().removeTableModelListener(window);
		//  Set Model
		ListModelTable model = new ListModelTable(data);
		model.addTableModelListener(window);
		window.getWListbox().setData(model, getOISColumnNames());
		//
		
		configureMiniTable(window.getWListbox());
	}   //  loadOrder
	
	public void showWindow()
	{
		window.setVisible(true);
	}
	
	public void closeWindow()
	{
		window.dispose();
	}
	
	@Override
	public Object getWindow() {
		return window;
	}
}