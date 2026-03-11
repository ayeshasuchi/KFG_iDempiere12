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
package org.sysnova.webui.apps.form;

import static org.compiere.model.SystemIDs.COLUMN_C_INVOICE_C_BPARTNER_ID;
import static org.compiere.model.SystemIDs.COLUMN_C_INVOICE_C_CURRENCY_ID;
import static org.compiere.model.SystemIDs.COLUMN_C_PERIOD_AD_ORG_ID;
import static org.compiere.model.SystemIDs.COLUMN_FACT_ACCT_M_PRODUCT_ID;
import static org.compiere.model.SystemIDs.COLUMN_M_PRODUCT_M_ATTRIBUTESETINSTANCE_ID;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.util.Callback;
import org.adempiere.webui.acct.WAcctViewer;
import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.Combobox;
import org.adempiere.webui.component.DocumentLink;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.GridFactory;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListModelTable;
import org.adempiere.webui.component.ListboxFactory;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.WListbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.WTableModelEvent;
import org.adempiere.webui.event.WTableModelListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.apps.form.Allocation;
import org.compiere.minigrid.IMiniTable;
import org.compiere.model.GridField;
import org.compiere.model.GridFieldVO;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MClient;
import org.compiere.model.MColumn;
import org.compiere.model.MCostElement;
import org.compiere.model.MCostVariance;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MJournal;
import org.compiere.model.MJournalBatch;
import org.compiere.model.MJournalLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPaySelectionCheck;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MStorageOnHand;
import org.compiere.model.MTab;
import org.compiere.model.MUOM;
import org.compiere.model.MWindow;
import org.compiere.model.X_T_CostVariance;
import org.compiere.process.DocAction;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.TimeUtil;
import org.compiere.util.Trx;
import org.compiere.util.TrxRunnable;
import org.compiere.util.Util;
import org.sysnova.webui.factory.Batchcloseing;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Center;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Hlayout;
import org.zkoss.zul.Messagebox;
import org.zkoss.zul.North;
import org.zkoss.zul.Separator;
import org.zkoss.zul.South;
import org.zkoss.zul.Space;




//public class WAllocation extends Allocation
	//implements IFormController, EventListener<Event>, WTableModelListener, ValueChangeListener
public class WBatchCloseing extends Batchcloseing implements IFormController, EventListener, ValueChangeListener,WTableModelListener

	{

	private CustomForm form = new CustomForm();

	/**
	 * Hard code Part
	 */
	int Exchange_Rate_Variance=0;
	int Invoice_price_variance=0;
	int Rate_Variance=0;
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame frame
	 */
	public WBatchCloseing()
	{
		Env.setContext(Env.getCtx(), form.getWindowNo(), "IsSOTrx", "N");   //  defaults to no
		try
		{
			dynInit();
			Invoice_price_variance=getC_ElementValue("Invoice Price Variance Inventory");
			if(Invoice_price_variance<1){
				FDialog.error(m_WindowNo, "C_ElementValue Named 'Invoice price' variance Not Found");
				return ;
			}
			Exchange_Rate_Variance=getM_CostElement("Exchange Rate Variance");
			if(Exchange_Rate_Variance<1){
				FDialog.error(m_WindowNo, "M_CostElement Named Exchange 'Rate Variance' Not Found");
				return ;
			}
			Rate_Variance=getcostclearing_acct(Exchange_Rate_Variance);
			if(Rate_Variance<1){
				FDialog.error(m_WindowNo, "costclearing_acct Not Found for Exchange M_CostElement 'Rate Variance' ");
				return ;
			}
			zkInit();
			getAccountData();
			southPanel.appendChild(new Separator());
			southPanel.appendChild(statusBar);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private int getC_ElementValue(String Name){
		int value=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select C_ElementValue_ID from C_ElementValue"
				+ " where ad_client_id="+AD_Client_ID
				+ " and isActive='Y' AND Name='"+Name
				+"' ");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					value=rs.getInt(1);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return value;
	}
	
	private int getM_CostElement(String Name){
		int value=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select M_CostElement_ID from M_CostElement"
				+ " where ad_client_id="+AD_Client_ID
				+ " and isActive='Y' AND Name='"+Name
				+"' ");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					value=rs.getInt(1);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return value;
	}
	
	private int getcostclearing_acct(int id){
		int value=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select e.C_ElementValue_ID from   M_CostElement_Acct ce"
				+ " join c_validcombination v on (ce.costclearing_acct=v.c_validcombination_id)"
				+ " join C_ElementValue e on (e.C_ElementValue_ID=v.account_id)"
				+ " where  ce.isActive='Y' AND ce.M_CostElement_ID="+id);

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					value=rs.getInt(1);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return value;
	}
	
	private int getinventoryclearing_acct(int M_InOutLine_ID){
		int value=0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select e.C_ElementValue_ID from M_InOutLine ml"
				+ " join m_Product_Acct a on (ml.M_Product_ID=a.M_Product_ID)"
				+ " join c_validcombination v on (a.p_inventoryclearing_acct=v.c_validcombination_id)"
				+ " join C_ElementValue e on (e.C_ElementValue_ID=v.account_id)"
				+ "  where ml.M_InOutLine_ID="+M_InOutLine_ID);

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					value=rs.getInt(1);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return value;
	}
	
	
	
	//
	private Borderlayout mainLayout = new Borderlayout();
	private Panel parameterPanel = new Panel();
	private Panel allocationPanel = new Panel();
	private Grid parameterLayout = GridFactory.newGridLayout();
	private Label bpartnerLabel = new Label();
	private WSearchEditor bpartnerSearch = null;
	private WPAttributeEditor attrributeSearch = null;
	private Label mProductLabel = new Label();
	private Label minoutLabel = new Label("MR No");
	private WSearchEditor mProductSearch = null;
	private WSearchEditor minoutSearch = null;
	private WListbox varianceTable = ListboxFactory.newDataTable();
	private WListbox costElementTable = ListboxFactory.newDataTable();
	private Borderlayout infoPanel = new Borderlayout();
	private Panel paymentPanel = new Panel();
	private Panel invoicePanel = new Panel();
	private Label paymentLabel = new Label();
	private Label invoiceLabel = new Label();
	private Borderlayout paymentLayout = new Borderlayout();
	private Borderlayout invoiceLayout = new Borderlayout();
	private Label paymentInfo = new Label();
	private Label invoiceInfo = new Label();
	private Grid allocationLayout = GridFactory.newGridLayout();
	private Label differenceLabel = new Label();
	private Textbox differenceField = new Textbox();
	private Button processButton = new Button();
	private Button refreshButton = new Button();
	private Label currencyLabel = new Label();
	private WTableDirEditor currencyPick = null;
	private Checkbox multiCurrency = new Checkbox();
	private Label chargeLabel = new Label();
	private WTableDirEditor chargePick = null;
	private Label DocTypeLabel = new Label();
	private WTableDirEditor DocTypePick = null;
	private Label errorLabel = new Label();
	private Hlayout statusBar = new Hlayout();
	private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();
	private Label attrributeLabel = new Label("Lot No");
	private Checkbox autoWriteOff = new Checkbox();
	private Label organizationLabel = new Label();
	private WTableDirEditor organizationPick;
	private Combobox lotPickcombo = new Combobox();
	private Panel southPanel = new Panel();
	public DecimalFormat format = DisplayType.getNumberFormat(DisplayType.Amount);
	private Label qtyLabel = new Label("Quantity:");
	private Label qtyValueLabel = new Label("0.00");
	private Label mrDateLabel = new Label("MR Date");
	private Label mrDateValueLabel = new Label("--");
	private Label poNoLabel = new Label("PO No");
	private Label poNoValueLabel = new Label("--");
	/**
	 *  Static Init
	 *  @throws Exception
	 */
	private void zkInit() throws Exception
	{
		//
		form.appendChild(mainLayout);
		ZKUpdateUtil.setWidth(mainLayout, "99%");
		ZKUpdateUtil.setHeight(mainLayout, "100%");
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Date"));
		mProductLabel.setText(Msg.getMsg(Env.getCtx(), "Product"));
		//autoWriteOff.setSelected(false);
		//autoWriteOff.setText(Msg.getMsg(Env.getCtx(), "AutoWriteOff", true));
		//autoWriteOff.setTooltiptext(Msg.getMsg(Env.getCtx(), "AutoWriteOff", false));
		//
		parameterPanel.appendChild(parameterLayout);
		allocationPanel.appendChild(allocationLayout);
		
		paymentLabel.setText(" " + Msg.translate(Env.getCtx(), "Standard vs Actual"));
		invoiceLabel.setText(" " + Msg.translate(Env.getCtx(), "Purchase Variance Summary"));
		paymentPanel.appendChild(paymentLayout);
		invoicePanel.appendChild(invoiceLayout);
		invoiceInfo.setText(".");
		paymentInfo.setText(".");
		chargeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_Charge_ID"));
		DocTypeLabel.setText(" " + Msg.translate(Env.getCtx(), "C_DocType_ID"));	
		differenceLabel.setText(Msg.getMsg(Env.getCtx(), "Batch Status"));
		differenceField.setText("No Data");
		differenceField.setReadonly(true);
		differenceField.setStyle("text-align: right");
		processButton.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Process")));
		processButton.addActionListener(this);
		//refreshButton.setLabel(Util.cleanAmp(Msg.getMsg(Env.getCtx(), "Refresh")));
		refreshButton.addActionListener(this);
		refreshButton.setAutodisable("self");
		//currencyLabel.setText(Msg.translate(Env.getCtx(), "C_Currency_ID"));
		//multiCurrency.setText(Msg.getMsg(Env.getCtx(), "MultiCurrency"));
		multiCurrency.addActionListener(this);
		errorLabel.setText("");
		
		//organizationLabel.setText(Msg.translate(Env.getCtx(), "AD_Org_ID"));
		
		North north = new North();
		north.setStyle("border: none");
		mainLayout.appendChild(north);
		north.appendChild(parameterPanel);
		
		Rows rows = null;
		Row row = null;
		
		ZKUpdateUtil.setWidth(parameterLayout, "98%");
		rows = parameterLayout.newRows();
		row = rows.newRow();
		
		row.appendCellChild(minoutLabel.rightAlign());
		ZKUpdateUtil.setHflex(minoutSearch.getComponent(), "true");
		row.appendCellChild(minoutSearch.getComponent(),2);
		minoutSearch.showMenu();
		
		Hbox box = new Hbox();
		row.appendCellChild(attrributeLabel.rightAlign());
		row.appendCellChild((lotPickcombo),3);
		
		row.appendCellChild(mProductLabel.rightAlign());
		ZKUpdateUtil.setHflex(mProductSearch.getComponent(), "true");
		row.appendCellChild(mProductSearch.getComponent(),2);
		mProductSearch.showMenu();
		mProductSearch.setReadWrite(true);
		mProductSearch.setReadWrite(false);
		
		
		row = rows.newRow();

		row.appendCellChild(mrDateLabel.rightAlign(),1);
		row.appendCellChild(mrDateValueLabel.rightAlign(),2);
		
		row.appendCellChild(qtyLabel.rightAlign(),1);
		row.appendCellChild(qtyValueLabel.rightAlign(),2);
		
		row.appendCellChild(poNoLabel.rightAlign(),2);
		row.appendCellChild(poNoValueLabel.rightAlign(),2);
		
		South south = new South();
		south.setStyle("border: none");
		mainLayout.appendChild(south);
		south.appendChild(southPanel);
		southPanel.appendChild(allocationPanel);
		allocationPanel.appendChild(allocationLayout);
		ZKUpdateUtil.setHflex(allocationLayout, "min");
		rows = allocationLayout.newRows();
		row = rows.newRow();
		row.appendCellChild(new Space(),3);		
		row.appendCellChild(new Space(),3);	
		row.appendCellChild(differenceLabel.rightAlign());
		//row.appendCellChild(errorLabel.rightAlign());
		ZKUpdateUtil.setHflex(differenceField, "true");
		row.appendCellChild(differenceField);

		row.appendChild(dateLabel.rightAlign());
		row.appendChild(dateField.getComponent());
		
		ZKUpdateUtil.setHflex(processButton, "true");
		row.appendCellChild(processButton,2);
		
		row.appendCellChild(errorLabel);
		//row = rows.newRow();
		//row.appendCellChild(errorLabel.rightAlign());
		//errorLabel.setStyle("font-weight: bold;color:red");
		
		
		paymentPanel.appendChild(paymentLayout);
		ZKUpdateUtil.setWidth(paymentPanel, "100%");
		ZKUpdateUtil.setHeight(paymentPanel, "100%");
		ZKUpdateUtil.setWidth(paymentLayout, "100%");
		ZKUpdateUtil.setHeight(paymentLayout, "100%");
		paymentLayout.setStyle("border: none");
		
		invoicePanel.appendChild(invoiceLayout);
		ZKUpdateUtil.setWidth(invoicePanel, "100%");
		ZKUpdateUtil.setHeight(invoicePanel, "100%");
		ZKUpdateUtil.setWidth(invoiceLayout, "100%");
		ZKUpdateUtil.setHeight(invoiceLayout, "100%");
		invoiceLayout.setStyle("border: none");
		
		north = new North();
		north.setStyle("border: none");
		paymentLayout.appendChild(north);
		north.appendChild(paymentLabel);
		south = new South();
		south.setStyle("border: none");
		paymentLayout.appendChild(south);
		south.appendChild(paymentInfo.rightAlign());
		Center center = new Center();
		paymentLayout.appendChild(center);
		center.appendChild(costElementTable);
		ZKUpdateUtil.setWidth(costElementTable, "99%");
		//ZKUpdateUtil.setHeight(costElementTable, "150%");
		center.setStyle("border: none");
		
		north = new North();
		north.setStyle("border: none");
		invoiceLayout.appendChild(north);
		north.appendChild(invoiceLabel);
		south = new South();
		south.setStyle("border: none");
		invoiceLayout.appendChild(south);
		south.appendChild(invoiceInfo.rightAlign());
		center = new Center();
		invoiceLayout.appendChild(center);
		center.appendChild(varianceTable);
		ZKUpdateUtil.setWidth(varianceTable, "99%");
		//ZKUpdateUtil.setHeight(varianceTable, "99%");
		center.setStyle("border: none");
		//
		center = new Center();
		mainLayout.appendChild(center);
		center.appendChild(infoPanel);
		ZKUpdateUtil.setHflex(infoPanel, "1");
		ZKUpdateUtil.setVflex(infoPanel, "1");
		
		infoPanel.setStyle("border: none");
		ZKUpdateUtil.setWidth(infoPanel, "100%");
		ZKUpdateUtil.setHeight(infoPanel, "100%");
		
		north = new North();
		north.setStyle("border: none");
		ZKUpdateUtil.setHeight(north, "49%");
		infoPanel.appendChild(north);
		north.appendChild(paymentPanel);
		north.setSplittable(true);
		center = new Center();
		center.setStyle("border: none");
		infoPanel.appendChild(center);
		center.appendChild(invoicePanel);
		ZKUpdateUtil.setHflex(invoicePanel, "1");
		ZKUpdateUtil.setVflex(invoicePanel, "1");
	}   //  jbInit

	/**
	 *  Dynamic Init (prepare dynamic fields)
	 *  @throws Exception if Lookups cannot be initialized
	 */
	public void dynInit() throws Exception
	{
		//  Currency
		lotPickcombo.addEventListener(Events.ON_CHANGE, this);
		
		
		
		int AD_Column_ID = COLUMN_FACT_ACCT_M_PRODUCT_ID;        //  COLUMN_C_INVOICELINE_M_PRODUCT_ID = 3840;
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID, DisplayType.Search);
		mProductSearch = new WSearchEditor("M_Product_ID", false, false, true, lookupProduct);
		mProductSearch.addValueChangeListener(this);

		AD_Column_ID = 3538;        //  M_InOut_ID = 3840;
		MLookup lookupM_InOut = MLookupFactory.get (Env.getCtx(), form.getWindowNo(), 0, AD_Column_ID, DisplayType.Search);
		minoutSearch = new WSearchEditor("M_InOut_ID", false, false, true, lookupM_InOut);
		minoutSearch.addValueChangeListener(this);
		
		
		//  Date set to Login Date
		Calendar cal = Calendar.getInstance();
		cal.setTime(Env.getContextAsDate(Env.getCtx(), "#Date"));
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		dateField.setValue(new Timestamp(cal.getTimeInMillis()));
		differenceField.setText(" No Data");
		
		
			
	}   //  dynInit
	
	/**************************************************************************
	 *  Action Listener.
	 *  - MultiCurrency
	 *  - Allocate
	 *  @param e event
	 */
	int lotPickcomboID=0;
	public void onEvent(Event e)
	{
		log.config("");
		//	Allocate
		if (e.getTarget().equals(lotPickcombo))
		{
			lotPickcomboID=0;
			String lotdes=lotPickcombo.getText();
			lotPickcomboID=lotPickcombo.getSelectedIndex();
			System.out.println("");
			Vector line=(Vector)infodata.get(lotPickcomboID);
			int M_Product_ID=(Integer) (line.get(6));
			mProductSearch.setValue(M_Product_ID);
			Env.setContext(Env.getCtx(), m_WindowNo, "M_Product_ID", M_Product_ID);
			
			BigDecimal isQty=(BigDecimal) (line.get(3));
			int c_Orderline_ID=(Integer) (line.get(5));
			MOrderLine oline=new MOrderLine(Env.getCtx(), c_Orderline_ID, null);
			int C_UOM_ID=oline.getC_UOM_ID();
			MUOM uom=new MUOM(Env.getCtx(), C_UOM_ID, null);
			qtyValueLabel.setValue(""+isQty+" "+uom.getUOMSymbol());
			
			mrDateValueLabel.setValue(""+(line.get(7)));
			int c_Order_ID=(Integer) (line.get(4));
			MOrder order=new MOrder(Env.getCtx(), c_Order_ID, null);
			poNoValueLabel.setValue(""+order.getDocumentNo());
			
			int M_InOutLine_ID=(Integer) (line.get(8));
			getVarianceData((Integer) (line.get(1)),order.getAD_Org_ID(),M_Product_ID);
			AD_Org_ID=order.getAD_Org_ID();
			if(Product_Inventory_Clearing_Acct<1){
				FDialog.error(m_WindowNo, "Product Inventory Clearing Acct Not Found");
				processButton.setEnabled(false);
				return ;
			}
			setcostelement( (Integer) (line.get(0)), M_InOutLine_ID);
			if(String.valueOf(line.get(9)).compareTo("N")==0){
				differenceField.setText(" Not Closed");
				processButton.setEnabled(true);
				Calendar cal = Calendar.getInstance();
				cal.setTime(Env.getContextAsDate(Env.getCtx(), "#Date"));
				cal.set(Calendar.HOUR_OF_DAY, 0);
				cal.set(Calendar.MINUTE, 0);
				cal.set(Calendar.SECOND, 0);
				cal.set(Calendar.MILLISECOND, 0);
				dateField.setValue(new Timestamp(cal.getTimeInMillis()));
				dateField.setReadWrite(true);
			}
			else
			{
				differenceField.setText("Closed");
				processButton.setEnabled(false);
				dateField.setValue(null);
				dateField.setReadWrite(false);
			}
			if(isok==false){
				processButton.setEnabled(false);
			}
			
		}
		else if (e.getTarget().equals(processButton))
		{
			
			
			batchcloseSave();
								
		}
		else if (e.getTarget().equals(refreshButton))
		{
			//loadBPartner();
		}
	}   //  actionPerformed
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
	int C_Period_ID=0;
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName=Trx.createTrxName("BL");
	public void batchcloseSave(){

		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if(infodata.size()==0){
			FDialog.warn(form.getWindowNo(), " No Batch Data Found");
			return;
		}
		try {
			String isPeriodOpen=isPeriodOpen();
			if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
			{
				isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
				FDialog.error(m_WindowNo, isPeriodOpen);
				return ;
			}
		} catch (Exception e) {
			// TODO: handle exception
		}
		
		C_Period_ID=0;
		String sql = 	" select c_period_id, name from c_period where" +
				" '" +DateTrx+
				"'::date between startdate and enddate" +
				" and ad_client_id = "+AD_Client_ID;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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
			return;
		}
		if(C_Period_ID<1){
			FDialog.error(m_WindowNo, "C_Period_ID Not Found For Journal Entry. Date: "+DateTrx);
			return;
		}
		if(costdata.size()<2){
			FDialog.error(m_WindowNo, "All Data Not Posted. Try 7 minutes later ");
			return;
		}
		
		int setC_DocType_ID = DB.getSQLValueEx(null,
				"SELECT C_DocType_ID FROM C_DocType "
				+ "WHERE AD_Client_ID=? AND Name='GL Journal' AND IsActive=?"
				+ "",  AD_Client_ID, true);
		
		//int setGL_Category_ID=1000000;
		int setGL_Category_ID = DB.getSQLValueEx(null,
				"SELECT GL_Category_ID FROM GL_Category "
				+ "WHERE AD_Client_ID=? AND Name='Manual' AND IsActive=?"
				+ "",  AD_Client_ID, true);
		
		if(setC_DocType_ID<2){
			FDialog.error(m_WindowNo, "C_DocType_ID Not Found");
			return;
		}
		if(setGL_Category_ID<2){
			FDialog.error(m_WindowNo, "setGL_Category_ID Not Found");
			return;
		}
		boolean ismJournal=false;
		for (int i = 0; i < costdata.size(); i++)
		{
			
			Vector costline=(Vector)costdata.get(i);
			BigDecimal mrtotal=(BigDecimal) (costline.get(1));
			BigDecimal variance=(BigDecimal) (costline.get(6));
			String element_Name=String.valueOf(costline.get(0));
			if(element_Name.compareTo("Invoice Price")!=0)//Invoice Price variance already set journal during Matching
				if(mrtotal.compareTo(variance)!=0){
					ismJournal=true;
					break;
				}
			
		}
		if(ismJournal){
			try {
				FDialog.ask(m_WindowNo, form,"Confirmation!!", " Some Standard/Actual Cost Not Entered."
						+ "<br> Will System Create GL Journal For Actual Cost?", new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									batchclosed();
								
								} 
								catch (Exception e) {
								// TODO: handle exception
								}
							}
							
						
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
		}	
		if(!ismJournal){
			try {
				try {
					FDialog.ask(m_WindowNo, form,"Confirmation!!", "System did not set any Additional GL Journal for this Material Receipt Line."
							+ "<br> Batch Close Confirmation?", new Callback<Boolean>() {
						
						@Override
						public void onCallback(Boolean result) 
						{
								if(result)
								{
									try 
									{
										MRLineclosed();
									
									} 
									catch (Exception e) {
									// TODO: handle exception
									}
								}
								
							
						}
					});
				} catch (Exception e) {
					// TODO: handle exception
				}
				
				
			} catch (Exception e) {
				// TODO: handle exception
			}
			
		}
	}
	public void MRLineclosed() throws SQLException{
		String retMsg="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		//Savepoint sp1=null;
		trx=null;
		
		try{
			commitok=true;
			
			/*
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
			trx.getConnection().setAutoCommit(false);
			sp1 = trx.setSavepoint("sp1");
			*/
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		retMsg=retMsg+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, retMsg+"<br>"+"Batch close Not Save");
				return;
			}
	      	
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
				retMsg = retMsg + "<font color=red>Error :Transaction: "
						+ get_TrxName()
						+ " is unable to Active.Please try again.</font>";
				return;
			}
	      	
			Vector line1=(Vector)infodata.get(lotPickcomboID);
			int M_Product_ID=((Integer)line1.get(6)).intValue();
			int M_InOutLine_ID=((Integer)line1.get(8)).intValue();
			MInOutLine oline=new MInOutLine(Env.getCtx(), M_InOutLine_ID, null);
			MInOut m= new MInOut(Env.getCtx(), oline.getM_InOut_ID(), null);
			BigDecimal isQty=(BigDecimal) (line1.get(3));
			if (commitok==true){
				oline.set_ValueOfColumn("isBatchclosing", true);
				//oline.setisBatchclosing(true);
				if(!oline.save())
				{
					commitok=false;
					retMsg="MR Line Not Updated";
				}
			}
			if (commitok==true)
			{
				updateQtyOnhand();
			}
			if (commitok==true)
			{
				//trx.getConnection().commit();
				trx.commit();
				SessionManager.getAppDesktop().closeActiveWindow();
				FDialog.info(m_WindowNo, form, "Batch Closed Successfully");
			}
			else {
				try {
					//trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep"
							+ e1.getMessage());
				}
				retMsg =retMsg+"<br><font color=red>Error: Plan Document Not Saved. Please try again.</font>";

			}
		}
		catch (Exception e) {
			//if (sp1 != null) 
			{
				try {
					//trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				FDialog.error(m_WindowNo, retMsg);
				retMsg = retMsg+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				// return;
			}
		} finally {
			if (trx != null)
				trx.close();
		}
		
	}
	
	boolean commitok=true;
	/**
	 * Set Trx
	 * 
	 * @param trxName
	 *            transaction
	 */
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
	String retMsg="";
	public void batchclosed() throws SQLException{
		retMsg="";
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		//Savepoint sp1=null;
		trx=null;
		
		try{
			commitok=true;
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		retMsg=retMsg+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, retMsg+"<br>"+"batch Close Not Save");
				return;
			}
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
				retMsg = retMsg + "<font color=red>Error :Transaction: "
						+ get_TrxName()
						+ " is unable to Active.Please try again.</font>";
				return;
			}
	      	
			MJournalBatch mJournalBatch=null;
			MJournal mJournal=null;
			MJournalLine mJournalLine=null;
			
			Vector line1=(Vector)infodata.get(lotPickcomboID);
			int M_Product_ID=((Integer)line1.get(6)).intValue();
			int M_InOutLine_ID=((Integer)line1.get(8)).intValue();
			MInOutLine oline=new MInOutLine(Env.getCtx(), M_InOutLine_ID, get_TrxName());
			MInOut m= new MInOut(Env.getCtx(), oline.getM_InOut_ID(), get_TrxName());
			BigDecimal isQty=(BigDecimal) (line1.get(3));
			
			
			int setC_Currency_ID=322;
			MAcctSchema[] acctschemas = MAcctSchema.getClientAcctSchema(Env.getCtx(), oline.getAD_Client_ID());
			MAcctSchema as = acctschemas[0];
			//int setC_AcctSchema_ID=1000000;
			int setC_AcctSchema_ID=as.getC_AcctSchema_ID();
			int setC_ConversionType_ID=114;
			
			//int setC_DocType_ID=1000000;
			int setC_DocType_ID = DB.getSQLValueEx(null,
					"SELECT C_DocType_ID FROM C_DocType "
					+ "WHERE AD_Client_ID=? AND Name='GL Journal' AND IsActive=?"
					+ "",  oline.getAD_Client_ID(), true);
			
			//int setGL_Category_ID=1000000;
			int setGL_Category_ID = DB.getSQLValueEx(null,
					"SELECT GL_Category_ID FROM GL_Category "
					+ "WHERE AD_Client_ID=? AND Name='Manual' AND IsActive=?"
					+ "",  oline.getAD_Client_ID(), true);
			if(commitok){
				mJournal=new MJournal(Env.getCtx(), 0, get_TrxName());
		      	mJournal.setPostingType("A");
		      	mJournal.setGL_Category_ID(setGL_Category_ID);//Standard
				mJournal.setDateAcct(DateTrx);
				mJournal.setDateDoc(DateTrx);
				mJournal.setAD_Org_ID(AD_Org_ID);
				mJournal.setC_DocType_ID(setC_DocType_ID);//GL Journal
				mJournal.setC_Period_ID(C_Period_ID);
				mJournal.setC_Currency_ID(setC_Currency_ID);//322-BDT/
				//mJournal.setGL_JournalBatch_ID(mJournalBatch.get_ID());
				mJournal.setC_AcctSchema_ID(setC_AcctSchema_ID);//KaziFarmsGroup UN/34 Taka
				//mJournal.setGL_Budget_ID(GL_Budget_ID);
				mJournal.setC_ConversionType_ID(setC_ConversionType_ID);
				mJournal.setDescription(" Auto Journal For Batch Closing. MR Document: "+m.getDocumentNo()+" MR Line_ID="+M_InOutLine_ID);
		      	boolean isSavemJournal=mJournal.save();
				if(!isSavemJournal)
				{
					commitok=false;
					String lastError = CLogger.retrieveErrorString("");
					retMsg="mJournal Not Saved"+lastError;
				}
			}
			
			
			Vector<Vector<Object>> data = new Vector<Vector<Object>>();;
			
			BigDecimal StdTotal=Env.ZERO;
			BigDecimal actTotal=Env.ZERO;
			int line=10;
			for (int i = 0; i < costdata.size()  && commitok; i++)
			{
				
				Vector costline=(Vector)costdata.get(i);
				
				int account_ID = ((Integer)costline.get(8)).intValue();
				BigDecimal mrtotal=(BigDecimal) (costline.get(1));
				BigDecimal variance=(BigDecimal) (costline.get(6));
				String element_Name=String.valueOf(costline.get(0));
				if(element_Name.compareTo("Invoice Price")!=0)//Invoice Price variance already set journal during Matching
					if(mrtotal.compareTo(variance)!=0){
						try {
							line+=9;
							
							int costclearing_acct = ((Integer)costline.get(9)).intValue();
							int costvariance_acct = ((Integer)costline.get(10)).intValue();
							int m_costelementvariance_ID = ((Integer)costline.get(11)).intValue();
						 	mJournalLine=new MJournalLine(mJournal);
							mJournalLine.setGL_Journal_ID(mJournal.get_ID());
							mJournalLine.setM_Product_ID(M_Product_ID);
							mJournalLine.setC_Currency_ID(setC_Currency_ID);
							mJournalLine.setC_ConversionType_ID(setC_ConversionType_ID);
							mJournalLine.setLine(line++);
							mJournalLine.setAD_Org_ID(AD_Org_ID);
							mJournalLine.setC_ValidCombination_ID(costclearing_acct);
							mJournalLine.setDescription(" Auto Journal For Batch Closing. MR Document: "+m.getDocumentNo()+" MR Line_ID="+M_InOutLine_ID);
							mJournalLine.setAmtSourceDr(mrtotal.subtract(variance));
							mJournalLine.setAmtAcctDr(mrtotal.subtract(variance));
							if(m.getC_Activity_ID()>1)
								mJournalLine.setC_Activity_ID(m.getC_Activity_ID());
							boolean isSavemJournalline=mJournalLine.save();
							if(!isSavemJournalline)
							{
								commitok=false;
								String lastError = CLogger.retrieveErrorString("");
								retMsg="Journal line not saved"+lastError;
							}
							
							MJournalLine mJournalLine1=null;
							mJournalLine1=new MJournalLine(mJournal);
							mJournalLine1.setM_Product_ID(M_Product_ID);
							mJournalLine1.setGL_Journal_ID(mJournal.get_ID());
							mJournalLine1.setC_Currency_ID(setC_Currency_ID);
							mJournalLine1.setC_ConversionType_ID(setC_ConversionType_ID);
							mJournalLine1.setLine(line++);
							mJournalLine1.setAD_Org_ID(AD_Org_ID);
							mJournalLine1.setC_ValidCombination_ID(costvariance_acct);
							mJournalLine1.setDescription("provision Account Adjustment");
							mJournalLine1.setAmtSourceCr(mrtotal.subtract(variance));
							mJournalLine1.setAmtAcctCr(mrtotal.subtract(variance));
							if(m.getC_Activity_ID()>1)
								mJournalLine1.setC_Activity_ID(m.getC_Activity_ID());
							boolean isSavemJournalline1=mJournalLine1.save();
							if(!isSavemJournalline1)
							{
								commitok=false;
								String lastError = CLogger.retrieveErrorString("");
								retMsg="Journal line not saved"+lastError;
							}
							
							//BigDecimal newCurrentqty=isQty;
							//BigDecimal totalcostprice=mrtotal.negate();
							//BigDecimal currentcostprice=totalcostprice.divide(newCurrentqty, 12, BigDecimal.ROUND_HALF_UP);
							
						} catch (Exception e) {
							commitok=false;
							// TODO: handle exception
						}
					}
				
			}
			if(commitok){
				mJournal.setDocStatus(mJournal.DOCSTATUS_Completed);
				mJournal.setDocAction(mJournal.DOCACTION_Close);
				mJournal.setProcessed(true);
				//mJournal.setPosted(true);
				if(!mJournal.save())
				{
					commitok=false;
					String lastError = CLogger.retrieveErrorString("");
					retMsg="Journal not completed"+lastError;
				}
			}
			
			if (commitok==true){
				oline.set_ValueOfColumn("isBatchclosing", true);
				//oline.setisBatchclosing(true);
				if(!oline.save())
				{
					commitok=false;
					String lastError = CLogger.retrieveErrorString("");
					retMsg="MR Line Not Updated"+lastError;
				}
			}
			if (commitok==true)
			{
				updateQtyOnhand();
			}
			
			if (commitok==true)
			{
				//trx.getConnection().commit();
				trx.commit();
				SessionManager.getAppDesktop().closeActiveWindow();
				FDialog.info(m_WindowNo, form, "Batch Closed Successfully. <br>Journal DocumentNo :"+mJournal.getDocumentNo());
			}
			else {
				try {
					//trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep"
							+ e1.getMessage());
				}
				String lastError = CLogger.retrieveErrorString("");
				retMsg =lastError+retMsg+"<br><font color=red>Error:Document Not Saved. Please try again.</font>";
				FDialog.info(m_WindowNo, form, retMsg);
			}
		}
		catch (Exception e) {
			//if (sp1 != null) 
			{
				try {
					//trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("Excep111" + e1.getMessage());
				}
				String lastError = CLogger.retrieveErrorString("");
				FDialog.error(m_WindowNo, retMsg+lastError);
				retMsg = retMsg+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				FDialog.info(m_WindowNo, form, retMsg);
				// return;
			}
		} finally {
			if (trx != null)
				trx.close();
		}
		
	}
	public void updateQtyOnhand(){
		updateT_CostVariance();
		if (commitok!=true){
			return;
		}
		
		try {
			Vector line1=(Vector)infodata.get(lotPickcomboID);
			int M_Product_ID=((Integer)line1.get(6)).intValue();
			MProduct product=new MProduct(Env.getCtx(), M_Product_ID, get_TrxName());
			int M_InOutLine_ID=((Integer)line1.get(8)).intValue();
			MInOutLine sLine=new MInOutLine(Env.getCtx(), M_InOutLine_ID, get_TrxName());
			MInOut m= new MInOut(Env.getCtx(), sLine.getM_InOut_ID(), get_TrxName());
			BigDecimal isQty=(BigDecimal) (line1.get(3));
			
			Timestamp dateMPolicy= null;
			MStorageOnHand[] storages = null;
			
			if(isQty.compareTo(Env.ZERO) > 0){
				storages = MStorageOnHand.getWarehouse(Env.getCtx(), 0,
						sLine.getM_Product_ID(), sLine.getM_AttributeSetInstance_ID(), null,
						MClient.MMPOLICY_FiFo.equals(product.getMMPolicy()), false,
						sLine.getM_Locator_ID(), get_TrxName());
			}
			if (dateMPolicy == null && storages.length > 0)
				dateMPolicy = storages[0].getDateMaterialPolicy();
			
			if (!MStorageOnHand.removeNotClosingQty(Env.getCtx(), m.getM_Warehouse_ID(),
					sLine.getM_Locator_ID(),
					sLine.getM_Product_ID(),
					sLine.getM_AttributeSetInstance_ID(),
					isQty,dateMPolicy,get_TrxName()))
			{
				commitok=false;
				String lastError = CLogger.retrieveErrorString("");
				retMsg = "Cannot correct Inventory OnHand [" + product.getValue() + "] - " + lastError;
			}

		} catch (Exception e1) {
			commitok=false;
			String lastError = CLogger.retrieveErrorString("");
			retMsg = "" +e1.getMessage();
		}
		
		
	}
	
	public void updateT_CostVariance(){
		
		Vector line1=(Vector)infodata.get(lotPickcomboID);
		int M_Product_ID=((Integer)line1.get(6)).intValue();
		int M_InOutLine_ID=((Integer)line1.get(8)).intValue();
		MInOutLine oline=new MInOutLine(Env.getCtx(), M_InOutLine_ID, null);
		MInOut m= new MInOut(Env.getCtx(), oline.getM_InOut_ID(), null);
		BigDecimal isQty=(BigDecimal) (line1.get(3));
		
		//int setC_Currency_ID=322;
		//int setC_AcctSchema_ID=1000000;
		//int setC_ConversionType_ID=114;
		//int setC_DocType_ID=1000000;
		//int setGL_Category_ID=1000000;
		
		for (int i = 0; i < costdata.size(); i++)
		{
			
			Vector costline=(Vector)costdata.get(i);
			BigDecimal mrtotal=(BigDecimal) (costline.get(1));
			BigDecimal actTotal=(BigDecimal) (costline.get(6));
			int m_costelementvariance_ID = ((Integer)costline.get(11)).intValue();
			BigDecimal newCurrentqty=isQty;
			BigDecimal totalcostprice=mrtotal.subtract(actTotal);
			BigDecimal currentcostprice=totalcostprice.divide(newCurrentqty, 12, BigDecimal.ROUND_HALF_UP);
			if(totalcostprice.signum()!=0){
				if(m_costelementvariance_ID>1 && totalcostprice.signum()!=0){ // no record.
					
					MCostVariance mCostVariance=new MCostVariance (Env.getCtx(), 0, get_TrxName());	
					String retValue=mCostVariance.Savecostvariance_average(get_TrxName(), AD_Org_ID,
							currentcostprice.negate(),newCurrentqty, oline.getM_AttributeSetInstance_ID(),
							m_costelementvariance_ID, M_Product_ID);
					/*
					String retValue=mCostVariance.Savecostvariance_average(get_TrxName(), AD_Client_ID, AD_Org_ID,
							setC_AcctSchema_ID, cl.getCostingMethod(), AD_User_ID, totalcostprice, newCurrentqty,
							currentcostprice.negate(), Env.ZERO, newCurrentqty, oline.getM_AttributeSetInstance_ID(),
							m_costelementvariance_ID, as.getM_CostType_ID(), M_Product_ID, AD_User_ID);
					*/
					if(retValue.compareTo("@OK@")!=0){
						MCostElement cl=new MCostElement(Env.getCtx(), m_costelementvariance_ID, get_TrxName());
						commitok=false;
						String lastError = CLogger.retrieveErrorString("");
						retMsg=cl.getName()+" not Saved <br>"+retValue;
						return;
					}
					/*
					X_T_CostVariance cv=new X_T_CostVariance (Env.getCtx(), 0, get_TrxName());			
					cv.setAD_Org_ID(AD_Org_ID);
					cv.setC_AcctSchema_ID(setC_AcctSchema_ID);
					MAcctSchema as=new MAcctSchema (Env.getCtx(), setC_AcctSchema_ID, get_TrxName());
					cv.setM_CostType_ID(as.getM_CostType_ID());
					cv.setM_CostElement_ID(m_costelementvariance_ID);
					cv.setM_Product_ID(M_Product_ID);
					cv.setM_AttributeSetInstance_ID(oline.getM_AttributeSetInstance_ID());
					cv.setCurrentQty(newCurrentqty);
					cv.setCurrentCostPrice(currentcostprice.negate());
					cv.setCurrentCostPriceLL(Env.ZERO);
					cv.setCumulatedQty(newCurrentqty);
					cv.setCumulatedAmt(totalcostprice.negate());
					if(!cv.save()){
						commitok=false;
						String lastError = CLogger.retrieveErrorString("");
						retMsg="Variance not Saved"+lastError;
						return;
					}
					*/
					
				}
				else{
					commitok=false;
					String lastError = CLogger.retrieveErrorString("");
					retMsg="m_costelementvariance_ID  not Saved. m_costelementvariance_ID="+m_costelementvariance_ID+" <br> Error"+lastError;
					return;
				}
			}
		}
		
	}
	/**
	 *  Table Model Listener.
	 *  - Recalculate Totals
	 *  @param e event
	 */
	public void tableChanged(WTableModelEvent e)
	{
		boolean isUpdate = (e.getType() == WTableModelEvent.CONTENTS_CHANGED);
		//  Not a table update

		
		int row = e.getFirstRow();
		int col = e.getColumn();
	
		if (row < 0)
			return;
		
		boolean isInvoice = (e.getModel().equals(varianceTable.getModel()));
		boolean isAutoWriteOff = autoWriteOff.isSelected();
		
		String msg = null;
		
		//render row
		ListModelTable model = isInvoice ? varianceTable.getModel() : costElementTable.getModel(); 
		model.updateComponent(row);

	}   //  tableChanged
	
	/**
	 *  Vetoable Change Listener.
	 *  - Business Partner
	 *  - Currency
	 * 	- Date
	 *  @param e event
	 */
	int m_AD_Org_ID=0;
	int m_C_Charge_ID=0;
	int m_C_DocType_ID=0;
	int m_C_BPartner_ID=0;
	int m_C_Currency_ID=0;
	int M_InOut_ID=0;
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if (log.isLoggable(Level.CONFIG)) log.config(name + "=" + value);
		if (value == null && (!name.equals("C_Charge_ID")||!name.equals("C_DocType_ID") ))
			return;
		
		if (name.equals("M_InOut_ID") )
		{
			M_InOut_ID = value!=null? ((Integer) value).intValue() : 0;
			
			if(M_InOut_ID>1)
				setAttribute();
		}
		//		Charge


	}   //  vetoableChange
	ArrayList infodata =new ArrayList();
	int Product_Inventory_Clearing_Acct=0;
	int AD_Org_ID=0;
	private void setAttribute() {
		AD_Org_ID=0;
		infodata.clear();
		lotPickcombo.removeAllItems();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select m.M_InOut_ID,att.M_attributesetinstance_ID,att.description,"
				+ "round (ml.qtyentered,5),m.c_order_ID,ml.c_orderline_ID,ml.m_product_ID,m.dateacct,ml.M_InOutLine_ID,ml.isBatchclosing from M_InOut m "+
					" join M_InOutLine ml on (m.M_InOut_ID=ml.M_InOut_ID)"+
					" join M_attributesetinstance att on (att.M_attributesetinstance_ID=ml.M_attributesetinstance_ID)"+
					" where m.docstatus='CO' and m.M_InOut_ID="+M_InOut_ID
				+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();	
					
					int M_InOutLine_ID11=rs.getInt(9);
					MInOutLine mlin=new MInOutLine(Env.getCtx(), M_InOutLine_ID11, null);
					if(mlin.getM_Product_ID()<1){
						continue;
					}
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getString(3));
					line.add(rs.getBigDecimal(4));
					line.add(rs.getInt(5));
					line.add(rs.getInt(6));
					line.add(rs.getInt(7));
					line.add(rs.getDate(8));
					line.add(rs.getInt(9));
					line.add(rs.getString(10));
					System.out.println("Display Product----------------------"+line);
					infodata.add(line);
					lotPickcombo.appendItem(""+rs.getString(3),i);
					if(i==1){
						errorLabel.setText("");
						lotPickcombo.setSelectedIndex(0);
						int M_Product_ID=rs.getInt(7);
						mProductSearch.setValue(M_Product_ID);
						Env.setContext(Env.getCtx(), m_WindowNo, "M_Product_ID", M_Product_ID);
						int c_Orderline_ID=rs.getInt(6);
						MOrderLine oline=new MOrderLine(Env.getCtx(), c_Orderline_ID, null);
						int C_UOM_ID=oline.getC_UOM_ID();
						MUOM uom=new MUOM(Env.getCtx(), C_UOM_ID, null);
						qtyValueLabel.setValue(""+rs.getBigDecimal(4)+" "+uom.getUOMSymbol());
						mrDateValueLabel.setValue(""+rs.getDate(8));
						int c_Order_ID=rs.getInt(5);
						MOrder order=new MOrder(Env.getCtx(), c_Order_ID, null);
						poNoValueLabel.setValue(""+order.getDocumentNo());
						int M_InOutLine_ID=rs.getInt(9);
						getVarianceData(rs.getInt(2),order.getAD_Org_ID(),M_Product_ID);
						AD_Org_ID=order.getAD_Org_ID();
						Product_Inventory_Clearing_Acct=getinventoryclearing_acct(M_InOutLine_ID);
						if(Product_Inventory_Clearing_Acct<1){
							FDialog.error(m_WindowNo, "Product Inventory Clearing Acct Not Found");
							errorLabel.setValue("Product Inventory Clearing Acct Not Found");
							processButton.setEnabled(false);
							return ;
						}
						setcostelement( rs.getInt(1), M_InOutLine_ID);
						if(rs.getString(10).compareTo("N")==0){
							differenceField.setText(" Not Closed");
							processButton.setEnabled(true);
							Calendar cal = Calendar.getInstance();
							cal.setTime(Env.getContextAsDate(Env.getCtx(), "#Date"));
							cal.set(Calendar.HOUR_OF_DAY, 0);
							cal.set(Calendar.MINUTE, 0);
							cal.set(Calendar.SECOND, 0);
							cal.set(Calendar.MILLISECOND, 0);
							dateField.setValue(new Timestamp(cal.getTimeInMillis()));
							dateField.setReadWrite(true);
						}
						else
						{
							differenceField.setText("Closed");
							processButton.setEnabled(false);
							dateField.setValue(null);
							dateField.setReadWrite(false);
						}
						if(isok==false){
							processButton.setEnabled(false);
						}
					}
					i++;
				}
			rs.close();
			pstmt.close();
			
			//FDialog.ask(form.getWindowNo(), form, "dfgdfgdfgdfgdfg");
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	Vector<Vector<Object>> costdata = new Vector<Vector<Object>>();
	BigDecimal costTotal=Env.ZERO;
	boolean isok=true;
	private void setcostelement(int M_InOut_ID, int M_InOutLine_ID) {

		HashMap notfoundelement=new HashMap();
		HashMap costdataMap=new HashMap();
		errorLabel.setText("");
		costdata.clear();
		costTotal=Env.ZERO;
		isok=true;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Vector v=(Vector)infodata.get(lotPickcomboID);
		BigDecimal isQty=(BigDecimal) (v.get(3));
		//sql.append( "	( select case when e.name='Not invoiced receipts' then 'Invoice Price' else "
		sql.append( "	( select case when e.name='Not Invoiced Receipts' then 'Invoice Price' else "
				+	" e.name end ,amtsourcecr,"
				+ " m.value||'_'||m.name,"
				+ " bp.value||'_'||bp.name,e.C_ElementValue_ID from Fact_Acct f "+
					"	join  C_ElementValue e on (e.C_ElementValue_ID=f.account_id) "+
					"	left join  M_product m on (m.M_product_ID=f.M_product_ID) "+
					"	left join  c_Bpartner bp on (bp.c_Bpartner_ID=f.c_Bpartner_ID) "+
					"	where f.ad_table_id=319 and f.record_id="+M_InOut_ID+
					"	and f.line_id="+M_InOutLine_ID+
					"	and amtsourcecr>0 "+
					"	order by Fact_Acct_id ) "
					+" UNION ALL( " +
					" select case when e.name='Rate Variance' then 'Exchange Rate' else e.name  end,0.00,' ', ' ',e.C_ElementValue_ID" +
					" from    M_CostElement c" +
					" join M_CostElement_Acct ce on (c.M_CostElement_ID=ce.M_CostElement_ID)" +
					" join c_validcombination v on (ce.costclearing_acct=v.c_validcombination_id)" +
					" join C_ElementValue e on (e.C_ElementValue_ID=v.account_id)" +
					" where  c.M_CostElement_ID="+Exchange_Rate_Variance+
					"  )" );

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();	
					line.add(rs.getString(1));
					line.add(rs.getBigDecimal(2));
					line.add(rs.getString(3));
					line.add(rs.getString(4));
					line.add(rs.getInt(5));
					//loadActualData(rs.getInt(5));
					Boolean isFound=false;
					Vector materialLine=null;
					for (int i = 0; i < accountData.size(); i++)
					{
						Vector line1=(Vector)accountData.get(i);
						int account_ID = ((Integer)line1.get(0)).intValue();
						int elementvariance_id = ((Integer)line1.get(8)).intValue();
						int costclearing_acct = ((Integer)line1.get(1)).intValue();
						int costvariance_acct = ((Integer)line1.get(3)).intValue();
						int m_costelementvariance_ID = ((Integer)line1.get(8)).intValue();
						if(account_ID==rs.getInt(5)){
							boolean isEnter=false;
							/*
							for (int ii = 0; ii < VarianceData.size(); ii++){
								Vector vLine=(Vector)VarianceData.get(ii);
								int element_id = ((Integer)vLine.get(1)).intValue();
								if(elementvariance_id==element_id){
									
									int varaccount_ID = ((Integer)line1.get(2)).intValue();
									BigDecimal amt=(BigDecimal)vLine.get(0);
									amt=amt.multiply(isQty);
									System.out.println("----"+rs.getBigDecimal(2));
									amt=amt.add(rs.getBigDecimal(2));
									String mat=String.valueOf(line1.get(7));
									line.add(varaccount_ID);
									line.add(amt);
									line.add(mat);
									line.add(111);// cost found
									line.add(costclearing_acct);
									line.add(costvariance_acct);
									line.add(m_costelementvariance_ID);
									
									if(!costdataMap.containsKey(m_costelementvariance_ID)){
										costdataMap.put(m_costelementvariance_ID, 1);
									}
									isEnter=true;
									break;
								}
							}
							*/
							if(isEnter==false){
								int varaccount_ID = ((Integer)line1.get(2)).intValue();
								String mat=String.valueOf(line1.get(7));
								BigDecimal amt=null;
								if(varaccount_ID==Invoice_price_variance){
									amt=findInvoiceAmt(account_ID,M_InOutLine_ID);
									if(amt.compareTo(Env.ZERO)==0){
										FDialog.error(m_WindowNo, "Invoice/Matched Invoice Not Posted");
										isok=false;
									}
								}
								else if(varaccount_ID==Rate_Variance){//Exchange_Rate_Variance
									amt=findratevarianceAmt(account_ID,M_InOutLine_ID);
								}
								else
								{
									int m_costelement_ID=((Integer)line1.get(4)).intValue();
									amt=findothervarianceAmt(m_costelement_ID,M_InOutLine_ID);
								}
								if(costfound)
								{
									line.add(varaccount_ID);
									line.add(amt);
									line.add(mat);
									line.add(111);// cost found
									line.add(costclearing_acct);
									line.add(costvariance_acct);
									line.add(m_costelementvariance_ID);
								}
								else{
									line.add(varaccount_ID);
									line.add(Env.ZERO);
									mat=String.valueOf(line1.get(7));
									line.add(mat);
									line.add(-999);// cost Not found
									line.add(costclearing_acct);
									line.add(costvariance_acct);
									line.add(m_costelementvariance_ID);
								}
								if(!notfoundelement.containsKey(varaccount_ID)){
									notfoundelement.put(varaccount_ID, 1);
								}
							}
							isFound=true;
							break;
						}
						else{
							String mat=String.valueOf(line1.get(5));
							if(mat.compareTo("Material")==0){
								materialLine=(Vector)accountData.get(i);
							}
						}
					}
					if(isFound==false){
						int account_ID = ((Integer)materialLine.get(2)).intValue();
						BigDecimal amt=findratevarianceAmt(account_ID,M_InOutLine_ID);
						String mat=String.valueOf(materialLine.get(7));
						int varianceaccount_ID = ((Integer)materialLine.get(3)).intValue();
						int costclearing_acct = ((Integer)materialLine.get(1)).intValue();
						int costvariance_acct = ((Integer)materialLine.get(3)).intValue();
						int m_costelementvariance_ID = ((Integer)materialLine.get(8)).intValue();
						line.add(account_ID);
						line.add(amt);
						line.add(mat);
						line.add(111);// cost found
						line.add(costclearing_acct);
						line.add(costvariance_acct);
						line.add(m_costelementvariance_ID);
						if(!notfoundelement.containsKey(account_ID)){
							notfoundelement.put(account_ID, 1);
						}
					}
					costdata.add(line);
					costTotal=costTotal.add(rs.getBigDecimal(2));
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		dateLabel.setVisible(true);
		dateField.setVisible(true);
		if(VarianceData.size()<1){
			for (int i = 0; i < accountData.size(); i++)
			{
				Vector line1=(Vector)accountData.get(i);
				int varaccount_ID = ((Integer)line1.get(2)).intValue();
				if(!notfoundelement.containsKey(varaccount_ID)){
					int costelment_id = ((Integer)line1.get(4)).intValue();
					BigDecimal amt=findothervarianceAmt(costelment_id,M_InOutLine_ID);
					if(amt.signum()==1){
						MInOutLine oline=new MInOutLine(Env.getCtx(), M_InOutLine_ID, null);
						MCostElement cl=new MCostElement(Env.getCtx(), costelment_id, null);
						
						Vector<Object> line = new Vector<Object>();	
						line.add(cl.getName());
						line.add(Env.ZERO);
						line.add(oline.getM_Product().getValue()+"_"+oline.getM_Product().getName());
						line.add("BP");
						line.add(costelment_id);
						
						line.add(varaccount_ID);
						String mat=String.valueOf(line1.get(7));
						int elementvariance_id = ((Integer)line1.get(8)).intValue();
						int costclearing_acct = ((Integer)line1.get(1)).intValue();
						int costvariance_acct = ((Integer)line1.get(3)).intValue();
						int m_costelementvariance_ID = ((Integer)line1.get(8)).intValue();
						
						line.add(amt);
						line.add(mat);
						line.add(111);// cost found
						line.add(costclearing_acct);
						line.add(costvariance_acct);
						line.add(m_costelementvariance_ID);
						costdata.add(line);
						
					}
					
				}
			}
			
		}
		else{
			
			for (int i1 = 0; i1 < VarianceData.size(); i1++)
			{
				Vector vLine=(Vector)VarianceData.get(i1);
				int element_id = ((Integer)vLine.get(1)).intValue();
				
				if(!costdataMap.containsKey(element_id)){
					for (int i = 0; i < accountData.size(); i++)
					{
						Vector line1=(Vector)accountData.get(i);
						int varaccount_ID = ((Integer)line1.get(8)).intValue();
						if(element_id==varaccount_ID){
							BigDecimal amt=(BigDecimal)vLine.get(0);
							
							int costelment_id = ((Integer)line1.get(4)).intValue();
							MInOutLine oline=new MInOutLine(Env.getCtx(), M_InOutLine_ID, null);
							amt=amt.multiply(oline.getMovementQty());
							MCostElement cl=new MCostElement(Env.getCtx(), costelment_id, null);
							Vector<Object> line = new Vector<Object>();	
							line.add(cl.getName());
							line.add(Env.ZERO);
							line.add(oline.getM_Product().getValue()+"_"+oline.getM_Product().getName());
							line.add("BP");
							line.add(costelment_id);
							
							line.add(varaccount_ID);
							String mat=String.valueOf(line1.get(7));
							int elementvariance_id = ((Integer)line1.get(8)).intValue();
							int costclearing_acct = ((Integer)line1.get(1)).intValue();
							int costvariance_acct = ((Integer)line1.get(3)).intValue();
							int m_costelementvariance_ID = ((Integer)line1.get(8)).intValue();
							
							line.add(amt);
							line.add(mat);
							line.add(111);// cost found
							line.add(costclearing_acct);
							line.add(costvariance_acct);
							line.add(m_costelementvariance_ID);
							costdata.add(line);
							dateLabel.setVisible(false);
							dateField.setVisible(false);
						}
						//int element_id = ((Integer)vLine.get(1)).intValue();
						
					}
					
				}
			}
		}
		
		if(costdata.size()>0){
			
			loadstdvsActual();
		}
	}
	Vector<Vector<Object>> VarianceData = new Vector<Vector<Object>>();
	private void getVarianceData(int M_attributesetinstance_ID,int AD_Org_ID,int M_Product_ID){
		VarianceData.clear();
		/*
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select currentcostprice,M_CostElement_ID from  T_CostVariance"
				+ " where ad_org_id="+AD_Org_ID
				+ " and m_product_ID="+M_Product_ID
				+ " and m_AttributeSetInstance_ID="+M_attributesetinstance_ID
				+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();	
					line.add(rs.getBigDecimal(1));
					line.add(rs.getInt(2));
					VarianceData.add(line);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		*/
		
	}
	boolean costfound=false;
	private BigDecimal findratevarianceAmt(int account_ID,int M_InOutLine_ID){
		
		costfound=false;
		BigDecimal amt=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		/*sql.append( "select COALESCE(sum(amtsourcedr-amtsourcecr)*-1,0) from Fact_Acct f "+
				" join  C_ElementValue e on (e.C_ElementValue_ID=f.account_id)"+
				" left join  M_product m on (m.M_product_ID=f.M_product_ID)"+
				" left join  c_Bpartner bp on (bp.c_Bpartner_ID=f.c_Bpartner_ID)"+
				" where f.ad_table_id=472 and f.record_id in (select M_MatchInv_ID from"+ 
				" M_MatchInv where M_InOutLine_ID="+M_InOutLine_ID
				+ ") and f.account_id= "+account_ID
				+""); */
		
		//======reduce time
		sql.append(" select COALESCE(sum(amtsourcedr-amtsourcecr)*-1,0) "
			+"	from "
			+"	Fact_Acct f "
			+" where "
			+"	f.ad_table_id=472 "
			+"	and f.record_id = ANY((select array(select M_MatchInv_ID from M_MatchInv where M_InOutLine_ID="+M_InOutLine_ID+"))::numeric[]) " 
			+"	and f.account_id= "+account_ID+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
		try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					amt=rs.getBigDecimal(1);
					if(amt!=null)
						costfound=true;
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
			return amt;
	}
	
	private BigDecimal findothervarianceAmt(int account_ID,int M_InOutLine_ID){
		
		costfound=false;
		BigDecimal amt=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select COALESCE(sum(amt),0) from C_LandedCostAllocation a "+
				" join c_invoiceline cl on (cl.c_invoiceline_id=a.c_invoiceline_id) "+
				" join c_invoice cc on (cc.c_invoice_id=cl.c_invoice_id) "+
				" where a.M_InOutLine_ID="+M_InOutLine_ID
				+ " and cc.docstatus in ('CO','CL')"
				//+ " and posted='Y'"
				+ " and a.m_costelement_ID="+account_ID
				+ " ");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
		try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					amt=rs.getBigDecimal(1);
					if(amt!=null)
						costfound=true;
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
			return amt;
	}
	
	private BigDecimal findInvoiceAmt(int account_ID,int M_InOutLine_ID){
		
		costfound=false;
		BigDecimal amt=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		//=================Ayesha reducing time
		/*sql.append( " select sum(case when f.c_currency_id!=322 then COALESCE((amtsourcedr-amtsourcecr) * conversionrate,0) "
				+ " else COALESCE((amtsourcedr-amtsourcecr),0) end)*-1 "+
				" from Fact_Acct f "+
				" join  M_MatchInv minvo on (minvo.M_MatchInv_ID=f.record_id) "+
				" join  C_invoiceline il on (minvo.C_INVOICEline_ID=il.C_INVOICEline_ID) "+
				" join  C_invoice i on (i.C_invoice_ID=il.C_invoice_ID) "+
				" where i.docstatus IN ('CO','CL') AND f.ad_table_id=472  "+
				" AND minvo.M_InOutLine_ID="+M_InOutLine_ID
				+ " and account_Id in ("+Rate_Variance
				+ ","+Product_Inventory_Clearing_Acct
				+ ")");
		*/
		
		sql.append("	select " 
				+"	sum(case when f.c_currency_id!=322 then COALESCE((amtsourcedr-amtsourcecr) * conversionrate,0) "
				+"	else COALESCE((amtsourcedr-amtsourcecr),0) end)*-1 "
				+" from "
				+"	Fact_Acct f "
				+"	join M_MatchInv minvo on (minvo.M_MatchInv_ID=f.record_id) "
				+"	join C_invoiceline il on (minvo.C_INVOICEline_ID=il.C_INVOICEline_ID) "
				+"	join C_invoice i on (i.C_invoice_ID=il.C_invoice_ID) "
				+" where "
				+"	f.ad_table_id=472 "
				+"	and f.record_id =ANY((select array(select M_MatchInv_ID from M_MatchInv minvo where minvo.M_InOutLine_ID = "+M_InOutLine_ID+"))::numeric[]) "
				+"	and account_Id in ("+Rate_Variance
							+ ","+Product_Inventory_Clearing_Acct
							+ ")"
				+"	and i.docstatus IN ('CO','CL')" );
		//=================Ayesha
		

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
		try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					amt=rs.getBigDecimal(1);
					if(amt!=null)
						costfound=true;
					else{
						amt=Env.ZERO;
					}
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
			return amt;
	}
	Vector<Vector<Object>> accountData = new Vector<Vector<Object>>();
	
	private void getAccountData(){
		accountData.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql.append( " select COALESCE(v.account_ID,0),COALESCE(c.costclearing_acct,0),COALESCE(vv.account_ID,0), "+
					" COALESCE(c.costvariance_acct,0),c.M_CostElement_ID,cm.name,c.M_CostElement_Acct_ID,(ce.value||'_'||ce.name),COALESCE(m_costelementvariance_ID,0) from M_CostElement_Acct c "+
					" join M_CostElement cm on (cm.M_CostElement_ID=c.M_CostElement_ID) "+
					" left join c_validcombination v on (v.c_validcombination_ID=c.costclearing_acct) "+
					" left join c_validcombination vv on (vv.c_validcombination_ID=c.costvariance_acct) "+
					" left join  C_ElementValue ce on (ce. C_ElementValue_ID=vv.account_ID) "+
					" where c.AD_Client_ID= "+AD_Client_ID
				+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				int i=1;
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();	
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getInt(3));
					line.add(rs.getInt(4));
					line.add(rs.getInt(5));
					line.add(rs.getString(6));
					line.add(rs.getInt(7));
					line.add(rs.getString(8));
					line.add(rs.getInt(9));
					accountData.add(line);
					
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
	}
	private void loadstdvsActual()
	{
		//checkBPartner();
		
		Vector<Vector<Object>> data = new Vector<Vector<Object>>();;
		Vector line1=(Vector)infodata.get(lotPickcomboID);
		BigDecimal isQty=(BigDecimal) (line1.get(3));
		BigDecimal StdTotal=Env.ZERO;
		BigDecimal actTotal=Env.ZERO;
		BigDecimal grandactTotal=Env.ZERO;
		for (int i = 0; i < costdata.size(); i++)
		{
			Vector costline=(Vector)costdata.get(i);
			Vector<Object> line = new Vector<Object>();
			
			
			BigDecimal mrtotal=(BigDecimal) (costline.get(1));
			BigDecimal actTotal1=(BigDecimal) (costline.get(6));
			if(mrtotal.signum()==0 && actTotal1.signum()==0)
				continue;
			line.add(String.valueOf(costline.get(0)));
			line.add(mrtotal.divide(isQty, RoundingMode.HALF_UP));
			line.add(mrtotal);
			StdTotal=StdTotal.add(mrtotal);
			int account_ID = ((Integer)costline.get(8)).intValue();
			if(account_ID!=-999){
				try {
					BigDecimal variance=Env.ZERO;
					actTotal=(BigDecimal) (costline.get(6));
					grandactTotal=grandactTotal.add(actTotal);
					line.add(actTotal.divide(isQty,10, RoundingMode.HALF_UP));
					//System.out.println(actTotal+"/  " +isQty+" :::"+actTotal.divide(isQty, BigDecimal.ROUND_HALF_UP));//---stop
					line.add(actTotal);
					//actTotal=actTotal.add(mrtotal.add(variance));
					
					line.add(mrtotal.subtract(actTotal).divide(isQty, RoundingMode.HALF_UP));
					line.add(mrtotal.subtract(actTotal));
					
					//line.add(actTotal.divide(isQty, RoundingMode.HALF_UP).negate());
					//line.add(variance.negate());
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			else{
				
				line.add("--");
				line.add("No Cost");
				line.add("--");
				line.add("--");
			}
			data.add(line);
		}
		if(grandactTotal.signum()!=0)
			paymentInfo.setText("Standard Total= "+StdTotal.setScale(2, RoundingMode.HALF_UP)+"  Per Qty= "+StdTotal.divide(isQty, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP)+" Actual Total="+grandactTotal.setScale(2, RoundingMode.HALF_UP)+"  Per Qty= "+grandactTotal.divide(isQty, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP));
		else
			paymentInfo.setText("Standard Total= "+StdTotal.setScale(2, RoundingMode.HALF_UP)+"  Per Qty= "+StdTotal.divide(isQty, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP)+" Actual Total="+grandactTotal.setScale(2, RoundingMode.HALF_UP)+"  Per Qty= 0");
		
		paymentInfo.setStyle("font-weight: bold;color:#666699");
		invoiceInfo.setStyle("font-weight: bold;color:#666699");
		Vector<String> columnNames = getstdvsactualColumnNames();
		
		costElementTable.clear();
		
		//  Remove previous listeners
		costElementTable.getModel().removeTableModelListener(this);
		
		//  Set Model
		ListModelTable modelP = new ListModelTable(data);
		modelP.addTableModelListener(this);
		
		costElementTable.setData(modelP, columnNames);
		setcostElementColumnClass(costElementTable);
		
		// Purchase Variance-------------------------------------
		
		//data = getInvoiceData(multiCurrency.isSelected(), dateField.getValue(), varianceTable);
		data.clear();
		BigDecimal varianceTotal=Env.ZERO;
		for (int i = 0; i < costdata.size(); i++)
		{
			Vector costline=(Vector)costdata.get(i);
			Vector<Object> line = new Vector<Object>();
			int account_ID = ((Integer)costline.get(8)).intValue();
			BigDecimal mrtotal=(BigDecimal) (costline.get(1));
			BigDecimal actTotal1=(BigDecimal) (costline.get(6));
			if(mrtotal.signum()==0 && actTotal1.signum()==0)
				continue;
			
			line.add(String.valueOf(costline.get(7)));
			
			if(account_ID!=-999){
				try {
					BigDecimal variance=Env.ZERO;
					actTotal=(BigDecimal) (costline.get(6));
					
					line.add(mrtotal.subtract(actTotal).divide(isQty, RoundingMode.HALF_UP));
					line.add(mrtotal.subtract(actTotal));
					varianceTotal=mrtotal.subtract(actTotal).divide(isQty, RoundingMode.HALF_UP);
				} catch (Exception e) {
					// TODO: handle exception
				}
			}
			else{
				line.add("--");
				line.add("No Cost");
			}
			data.add(line);
		}
		
		if(grandactTotal.signum()!=0)
			invoiceInfo.setText( "Variance Total: "+(StdTotal.subtract(grandactTotal)).setScale(2, RoundingMode.HALF_UP)+" Variance Per Unit: "+(StdTotal.subtract(grandactTotal)).divide(isQty, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP));
		else
			invoiceInfo.setText( "Variance Total: "+(StdTotal).setScale(2, RoundingMode.HALF_UP)+"Variance Per Unit: "+StdTotal.divide(isQty, RoundingMode.HALF_UP).setScale(2, RoundingMode.HALF_UP));
		columnNames = getInvoiceColumnNames();
		varianceTable.clear();
		
		//  Remove previous listeners
		varianceTable.getModel().removeTableModelListener(this);
		
		//  Set Model
		ListModelTable modelI = new ListModelTable(data);
		modelI.addTableModelListener(this);
		varianceTable.setData(modelI, columnNames);
		setInvoiceColumnClass(varianceTable, multiCurrency.isSelected());
		//
		
		//calculate(multiCurrency.isSelected());
		
		//  Calculate Totals
		//calculate();
			
		
		statusBar.getChildren().clear();
	}   //  loadBPartner
	public Timestamp allocDate = null;

	//  Index	changed if multi-currency
	private int         i_payment = 7;
	//
	private int         i_open = 6;
	private int         i_discount = 7;
	private int         i_writeOff = 8; 
	private int         i_applied = 9;
	private int 		i_overUnder = 10;
//	private int			i_multiplier = 10;
	private int         m_noInvoices = 0;
	private int         m_noPayments = 0;
	public BigDecimal	totalInv = Env.ZERO;
	public BigDecimal 	totalPay = Env.ZERO;
	public BigDecimal	totalDiff = Env.ZERO;
	
	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	
	public Vector<String> getstdvsactualColumnNames()
	{	
		//  Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add(Msg.getMsg(Env.getCtx(), "Account/Cost Element"));
		columnNames.add(Msg.translate(Env.getCtx(), "Standard Per Unit"));
		columnNames.add(Msg.translate(Env.getCtx(), "Standard Total"));
		columnNames.add(Msg.translate(Env.getCtx(), "Actual Per Unit"));
		columnNames.add(Msg.translate(Env.getCtx(), "Actual Total"));
		columnNames.add(Msg.translate(Env.getCtx(), "Variance Per Unit"));
		columnNames.add(Msg.translate(Env.getCtx(), "Variance Total"));
		
		return columnNames;
	}
	public void setcostElementColumnClass(IMiniTable costElementTable)
	{
		int i = 0;
		costElementTable.setColumnClass(i++, String.class, true);
		costElementTable.setColumnClass(i++, BigDecimal.class, true); 
		costElementTable.setColumnClass(i++, BigDecimal.class, true); 
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.setColumnClass(i++, String.class, true); 
		costElementTable.autoSize();
	}

	public Vector<String> getInvoiceColumnNames()
	{
		//  Header Info
		Vector<String> columnNames = new Vector<String>();
		columnNames.add(Msg.getMsg(Env.getCtx(), "Account/Cost Element"));
		columnNames.add(Msg.translate(Env.getCtx(), "Variance Per Unit"));
		columnNames.add(Msg.translate(Env.getCtx(), "Variance Total"));

		
		return columnNames;
	}
	public void setInvoiceColumnClass(IMiniTable varianceTable, boolean isMultiCurrency)
	{
		int i = 0;
		varianceTable.setColumnClass(i++, String.class, true);
		varianceTable.setColumnClass(i++, String.class, true);
		varianceTable.setColumnClass(i++, String.class, true);
		//varianceTable.autoSize();
	}

}   //  VAllocation