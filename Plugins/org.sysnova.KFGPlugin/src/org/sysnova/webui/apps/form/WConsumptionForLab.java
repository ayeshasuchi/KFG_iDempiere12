package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.sysnova.webui.factory.ConsumptionForLab;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController; 
import org.adempiere.util.Callback;


public class WConsumptionForLab extends ConsumptionForLab implements IFormController, EventListener<Event>,ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	private static CLogger log = CLogger.getCLogger(WConsumptionForLab.class);
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();

	@Override
	public ADForm getForm() {
	return form;
	}

	
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private Label datelbl = new Label(" Date ");
	private WDateEditor trxDateField = new WDateEditor();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	private Label invlbl = new Label(" Invoice ");
	private Textbox invTextBox = new Textbox();
	
	private Label productlbl = new Label(" Product ");
	private Listbox productField = new Listbox();
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	
	int C_Invoice_ID = 0;
	int C_InvoiceLine_ID = 0;
	
	private WNumberEditor productEnteredAmt = new WNumberEditor("productEtrAmt", false, false, true, DisplayType.Quantity, "");
	ArrayList data = new ArrayList();
	ArrayList saveList = new ArrayList();
	
	public WConsumptionForLab() {
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
			confirmPanel.setEnabled("Ok", true);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}
	
//	@Override
//	protected void initForm() {
//		// TODO Auto-generated method stub
//		log.info("");
//		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
//		try
//		{
//			confirmPanel = new ConfirmPanel(true);
//			dynParameter();
//			createSelectionPanel();
//			createMainPanel();
//			confirmPanel.addActionListener(Events.ON_CLICK, this);
//			confirmPanel.setEnabled("Ok", true);
//		}
//		catch(Exception e)
//		{
//			log.log(Level.SEVERE, "", e);
//		}
//		
//	}
	
	private void dynParameter() throws Exception
	{
		trxDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
	}

	@Override
	public void valueChange(ValueChangeEvent evt) {
		// TODO Auto-generated method stub
		
	}
	
	public void onEvent(Event e) throws Exception 
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if(source == invTextBox) 
		{
			String invValue=invTextBox.getValue();
			getinvID(invValue);
			if(C_Invoice_ID == 0)
			{
				FDialog.error(m_WindowNo, form, "Error","Please Enter Valid Invoice Document");
				invTextBox.setValue("");
				return;
			}
			else
			{
				KeyNamePair[] keyNamePair = getProducts(C_Invoice_ID);
				productField.removeAllItems();
				for (int i = 0; i < keyNamePair.length; i++)
				{
					productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				
			}
			
			
		}
		else if(source == productField)
		{
			int invoiceLine_ID = 0;
			ListItem listitemLocator = productField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
				invoiceLine_ID=Integer.valueOf( locatorFieldvalue+"").intValue();
			}
			if(invoiceLine_ID > 0)
			{
				
				C_InvoiceLine_ID = invoiceLine_ID;
				addProductLines();
				
				MInvoiceLine invLine = new MInvoiceLine(Env.getCtx(), invoiceLine_ID, null);
				int productID = 0;
				productID = invLine.getM_Product_ID();
				getComponents(productID);
				
				if(data.size()>0)
				{
					for (int i = 0; i < data.size(); i++)
					{
						Vector productLine=(Vector)data.get(i);
						addDisplay(productLine);
					}
				}
				
			}
		}
		else if (source instanceof Button)
		{
			isCheck();
			
		}
	}
	
	private void isCheck()
	{
		try
		{
			boolean isAtLeastOneSelected=false;
			for (int i = 0; i < m_selectionList.size(); i++)
			{
				if (isSelectionSelected(m_selectionList.get(i)))
				{
					isAtLeastOneSelected=true;
					Vector productLine=(Vector)saveList.get(i);

					WNumberEditor aa =  ((WNumberEditor)productLine.get(1));
					BigDecimal actualEntered = ((BigDecimal)aa.getValue());
				
					if(actualEntered.compareTo(Env.ZERO) != 1)
					{
						FDialog.error(m_WindowNo, form, "Error", "Actual Should Be Greater Than Zero.");
						return;
					}
				
				}
			}
		
		if(!isAtLeastOneSelected)
		{
			
			FDialog.error(m_WindowNo, form, "Error", "No Record Has Been Selected.Please Select");
			return;

		}
		
		MInvoice minv = new MInvoice(Env.getCtx(), C_Invoice_ID, null);
		int M_Warehouse_ID = getWarehouse(minv.getAD_Org_ID());
		int M_Locator_ID = getLocator(M_Warehouse_ID);
		
		if(M_Warehouse_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "No Warehouse Exists In Organization.");
			return;
		}
		
		if(M_Locator_ID == 0)
		{
			FDialog.error(m_WindowNo, form, "Error", "No Locator Exists In Warehouse.");
			return;
		}
		
		boolean ask = FDialog.ask(m_WindowNo, form, "Do You Want To Create Internal Use?");
		if (ask) 
		{
			cmd_save();
		}
		
		}
		catch (Exception e1) {
			e1.printStackTrace();
			FDialog.error(m_WindowNo, form, "Error",""+e1.getMessage());
		}
		
	}
	
	boolean isSave = true;
	Trx trx = null;
	private String info = "";
	private String m_trxName = null;
	private void cmd_save() throws Exception 
	{
		info = "";
		try 
		{
			trx = null;
			trx = Trx.get(Trx.createTrxName("WConsumptionForLab"), true);
			System.out.println("WConsumptionForLab.java=====trx.getTrxName()::"+trx.getTrxName());
			System.out.println("IsTransaction Active: "+trx.isActive());		      	
	      	trx.start();
			if (trx.isActive()) 
			{
				MInvoice minv = new MInvoice(Env.getCtx(), C_Invoice_ID, trx.getTrxName());
				MInvoiceLine minvLine = new  MInvoiceLine(Env.getCtx(), C_InvoiceLine_ID, trx.getTrxName());
  				Timestamp DateTrx = (Timestamp)trxDateField.getValue();
				
  				int C_DocType_ID=getInternalUseDocType();//Added by shusmita on 2020-06-18
				MInventory mInventory=new MInventory(Env.getCtx(), 0, trx.getTrxName());
		      	mInventory.setAD_Org_ID(minv.getAD_Org_ID());
		      	int M_Warehouse_ID = getWarehouse(minv.getAD_Org_ID());
		      	mInventory.setM_Warehouse_ID(M_Warehouse_ID);
		      	mInventory.setMovementDate(DateTrx);
		      	mInventory.setC_DocType_ID(C_DocType_ID); /*MMI*///===1000023
		      	mInventory.setDocAction(mInventory.DOCACTION_Complete);
		      	mInventory.setIsApproved(true);
		      	mInventory.setDescription("Invoice : " +minv.getDocumentNo());
		      	mInventory.setProcessed(false);
		      	
		      	boolean isSaveSO=mInventory.save();
		      	int mInventory_ID=mInventory.get_ID();
		      	if(!isSaveSO)
				{
					info=info+"\n<font color=red size=3>Internal Use Not Saved .";
					isSave=false;
				}
		      	else
		      	{

			      	String internalUseDocNo_str=mInventory.getDocumentNo();
			      	
					info="Internal Use: "+internalUseDocNo_str;
					

					int LineNo=10;
					int M_Locator_ID = getLocator(M_Warehouse_ID);
		      		for (int i = 0; i < m_selectionList.size(); i++)
		      		{
		      			if (isSelectionSelected(m_selectionList.get(i)))
		      			{
		      				Vector productLine=(Vector)saveList.get(i);
		      				
		      				int consumeID = (Integer) productLine.get(0);
						
		      				WNumberEditor aa =  ((WNumberEditor)productLine.get(1));
		      				BigDecimal actualEntered = ((BigDecimal)aa.getValue());

		      				MProduct mp = new MProduct(Env.getCtx(),consumeID,null);
		      				
		      				MInventoryLine mInventoryLine=null;
							mInventoryLine=new MInventoryLine(Env.getCtx(),0,trx.getTrxName());
							boolean isSave_mInventoryLine=false;
							
							mInventoryLine.setM_Inventory_ID(mInventory_ID);
							mInventoryLine.setInventoryType("C");
							mInventoryLine.setAD_Org_ID(minv.getAD_Org_ID());
							mInventoryLine.setM_Product_ID(consumeID);
							mInventoryLine.setM_AttributeSetInstance_ID(0);
							
							mInventoryLine.setQtyInternalUse(actualEntered);
							mInventoryLine.setLine(LineNo);
							mInventoryLine.setM_Locator_ID(M_Locator_ID);
							mInventoryLine.setC_Charge_ID(1000175); /*Lab Expenses*/
							
							String descrip="From InvoiceLine : "+C_InvoiceLine_ID;
							mInventoryLine.setDescription(descrip);
							
							mInventoryLine.setProcessed(false);
							isSave_mInventoryLine=mInventoryLine.save();
							if(!isSave_mInventoryLine)
							{
								isSave=false;
								info=info+"\n<font color=red size=3>Error : Internal Use Line Not Saved .Product : "+mp.getValue()+" \n";
							}
							else
							{
								LineNo +=10;
							}
		      				
		      				
		      			}
		      		}
		      		
		      		if(mInventory_ID >0 && isSave!=false)
					{
						mInventory.setDocAction(mInventory.DOCACTION_Complete);
						boolean isProcessed=false;
						isProcessed=mInventory.processIt(mInventory.DOCACTION_Complete);
						if(!isProcessed)
						{	
							isSave=false;
							info=info+"\n<font color=red size=3>Error : Internal Use :"+mInventory.getDocumentNo()+" Not Saved & Not Completed.\n"+"" +
							"The reason May be:"+Msg.translate(Env.getCtx(),mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
						}
						else
						{
							//info="Internal Use No : "+internalUseDocNo_str+ "\n";	
							String Description = null;
							if(internalUseDocNo_str != null)
							{
								Description = "Internal Use No : "+internalUseDocNo_str+ "\n";	
							}
							minvLine.setDescription(Description);
							isSave = minvLine.save();
							if(isSave == false)
							{
								info=info + "\n<font color=red size=3>Error : Invoice Line Not Updated:";
								
							}
							
						}	
					}
		      		
		      		if(isSave){
						trx.commit();
		
						FDialog.info(m_WindowNo, form, " "+info);
						
					}
					else
					{
						try
						{
							trx.rollback();
							FDialog.error(m_WindowNo, form, "Rolled Back. "+info);
		
						}
						catch(Exception e1)
						{
							System.out.println("Excep111"+e1.getMessage());
						}
					}
		      	}
			}
			
		}
		catch (Exception e) 
		{

			isSave = false;
			System.out.println("Excep" + e.getMessage());
			System.out.println("Role backing ");
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("Excep111" + e1.getMessage());
			}
			//FDialog.info(m_WindowNo, form, info);
			System.out.println("Role backed ");
			info = info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>"+  e.getMessage();
			FDialog.info(m_WindowNo, form, "info", info);
			
		} 
		finally 
		{
			if (trx != null)
				trx.close();		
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
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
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
	
	private int getLocator(int M_Warehouse_ID)
	{
		int M_Locator_ID = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append(" select m_locator_id from m_locator where m_warehouse_id = " +M_Warehouse_ID
				  + " and ad_client_id=" +AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					M_Locator_ID=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return M_Locator_ID;
	}
	
	
	private int getWarehouse(int AD_Org_ID)
	{
		int m_warehouse_id = 0;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		

		sql = new StringBuffer("");
		sql.append("select m_warehouse_id from m_warehouse where ad_org_id = " +AD_Org_ID
				+ "and ad_client_id=" +AD_Client_ID);
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					m_warehouse_id=rs.getInt(1);

				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return m_warehouse_id;
	}
	
	private void addDisplay(Vector productLine) 
	{
		String Standard = (String) productLine.get(1);
		int consumeID = (Integer) productLine.get(2);
		int uom_ID = (Integer) productLine.get(3);
		
		productRow = productRows.newRow();
		
		Checkbox cb = new Checkbox();
		cb.setSelected(false);
		cb.setEnabled(true);
		cb.addActionListener(this);	
        //cb.setImage("/images/DeleteSelection16.png");
        m_selectionList.add(cb);
        productRow.appendCellChild(cb,1);
        
        
        String sl =""+productLine.get(0);
        Label prodlabel = new Label(sl);
		prodlabel.setStyle("font-size: 13px");
		productRow.appendCellChild(prodlabel,1);
		
		Label particularValue = null;
		if(uom_ID > 0)
		{
			MUOM uom = new MUOM(Env.getCtx(),uom_ID,null);
			particularValue = new Label(""+productLine.get(1)+ " " + uom.getName());
		}
		else
		{
			particularValue = new Label(""+productLine.get(1));
		}
			
		//Label particularValue = new Label(""+productLine.get(1));
		particularValue.setStyle("font-size: 13px");
		productRow.appendCellChild(particularValue,1);
		
		productEnteredAmt = new WNumberEditor();
		productRow.appendCellChild(productEnteredAmt.getComponent(),1);
		productEnteredAmt.setValue(new BigDecimal(Standard));
		productEnteredAmt.addValueChangeListener(this);
		Vector<Object> line = new Vector<Object>();
		
		line.add(consumeID);
		line.add(productEnteredAmt);
		saveList.add(line);
		
	}
	
	
	
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("INVOICE DETAILS");
		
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

		row1.appendCellChild(invlbl,1);
		row1.appendCellChild(invTextBox,2);
		invTextBox.setStyle("width:150px;height:16px;font-size: 15px;font-weight: bold;color:blue");
		invTextBox.addEventListener(Events.ON_CHANGE,this);
		
		row1.appendCellChild(productlbl,1);
		row1.appendCellChild(productField,2);
		productField.setRows(1);
		productField.setMold("select");
		productField.setName("selection");
		
		KeyNamePair[] productKeyNamePair = getProducts(C_Invoice_ID);
		for (int i = 0; i < productKeyNamePair.length; i++)
		{
			productField.appendItem(productKeyNamePair[i].getName(), productKeyNamePair[i]);
		}
		
		productField.setStyle("width:200px");
		productField.addEventListener(Events.ON_SELECT,this);
		
		
		
		row1.appendCellChild(datelbl,1);
		row1.appendCellChild(trxDateField.getComponent(),2);
		
		grpSelectionPanel.appendChild(caption);
		confirmPanel.setEnabled("Ok", false);
		
		addProductLines();
		
	}
	
	private void createMainPanel ()
	{
		
		grpSelectionPanel.setStyle("width:98%; left:0%; top:0%; overflow:auto; background:#ccffff");
		form.appendChild(grpSelectionPanel);
		
		grpSelectProd.setStyle("width:98%;height:60%; left:0%; top:11%; overflow:auto; background:#FAF0E6");
		form.appendChild(grpSelectProd);
		//grpSelectProd.setVisible(false);
		
		confirmPanel.setStyle("height:12px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		
	}
	Grid selectProdLayout = new Grid();
	Rows productRows = selectProdLayout.newRows();
	Row productColRow = null;
	Row productRow = null;
	private ArrayList m_selectionList = new ArrayList();
	Panel selectedProductListPanel = new Panel();
	
	
	public void addProductLines()
	{
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		} 
		
		if(m_selectionList.size() > 0)
		{
			m_selectionList.clear();
			
		}
		
		if(data.size() > 0)
		{
			data.clear();
		}
		
		
		productColRow = productRows.newRow();
		
		Label t = new Label("Select");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		
		t = new Label("Product");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("Standard");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		t = new Label("Actual");
		t.setStyle("font-weight:bold");
		productColRow.appendCellChild(t,1);
		
		grpSelectProd.setVisible(true);
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "INTERNAL USE"));
		title.setStyle("font-weight:bold;color:black");
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		
		grpSelectProd.appendChild(selectedProductListPanel);
		//selectedProductListPanel.setStyle("height:60%; width:59%; position:absolute;  overflow:auto;top:20%");
		selectedProductListPanel.appendChild(selectProdLayout);
	}
	
	private void getinvID(String invValue)
	{
		
		String sql=" select c_invoice_id from c_invoice where docstatus = 'CO'  " +
					" and ispaid = 'Y' and documentno = '"+invValue+"'";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
	
				C_Invoice_ID=rs.getInt(1);

			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
	}
	
	private KeyNamePair[] getProducts(int invId)
	{
		String sql = ""
			+" SELECT invl.c_invoiceline_id,invl.c_invoiceline_id || '-' || mp.name as product " 
			+" from c_invoice inv  " 
		    +" join c_invoiceline invl on (inv.c_invoice_id = invl.c_invoice_id)"
		    +" join m_product mp on (mp.m_product_id = invl.m_product_id) " 
			+" where docstatus = 'CO' and ispaid = 'Y' and (invl.description not like '%Internal Use No%' or invl.description is null) and inv.c_invoice_id = "+invId
			//+" order by name "
					;
		return DB.getKeyNamePairs(sql,true);
		
	}
	
	private ArrayList getComponents(int productId)
	{
		//ArrayList data = new ArrayList();
		String sql = ""
			+" select mp.name,standard,components.consume_prod_id,components.c_uom_id " 
			+" from t_consumed_components components  " 
		    +" join m_product mp on (components.consume_prod_id = mp.m_product_id)"
			+" where components.m_product_id =  "+productId
			//+" order by name "
					;
		try 
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				Vector<Object> line = new Vector<Object>();
				
				line.add(rs.getString(1));
				line.add(rs.getString(2));
				line.add(rs.getInt(3));
				line.add(rs.getInt(4));
				data.add(line);
			}
			rs.close();
			pstmt.close();
			
		} 
		catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;
		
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
	}


}
