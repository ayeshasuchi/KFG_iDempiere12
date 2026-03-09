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

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Properties;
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
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.ChangeCharge;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Cash;
import org.compiere.acct.Doc_Inventory;
import org.compiere.acct.Doc_Invoice;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.X_C_Cash;
import org.compiere.model.X_C_Invoice;
import org.compiere.model.X_M_Inventory;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Language;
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
 * unused packages
import org.sfcommerce.jpaymentcomponent.messages.Status;
import org.zkoss.zkex.zul.Borderlayout;
import org.compiere.swing.CLabel;
import org.compiere.model.GridFieldVO;
import org.compiere.process.ProcessInfo;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
import org.zkoss.zul.Hbox;
import java.io.Reader;
import java.math.BigDecimal;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import javax.swing.JCheckBox;
import javax.swing.table.AbstractTableModel;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
//import org.adempiere.webui.component.WStatusBar;
import org.adempiere.webui.editor.WAddProductEditor;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WLocatorEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.compiere.model.MLocator;
import org.compiere.model.MLocatorLookup;
import org.compiere.apps.ADialog;
import org.compiere.model.GridTable;
import org.compiere.model.GridWindow;
import org.compiere.model.GridWindowVO;
import org.compiere.apps.ALayoutConstraint;
import org.zkoss.zul.Separator;
import org.compiere.util.NamePair;

import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.zkoss.zk.ui.DesktopUnavailableException;
import org.zkoss.zk.ui.Executions;
import org.compiere.model.X_C_DocType;
import org.compiere.model.I_C_DocType;
import org.compiere.model.PO;
import org.compiere.apps.ProcessCtl;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.adempiere.webui.panel.ADTabpanel;
import org.compiere.grid.ed.VAddProductDialog;
import org.compiere.grid.ed.VLocator;
import org.compiere.grid.ed.VNumber;
import org.compiere.grid.ed.VPAttribute1;
 * 
import org.compiere.model.MDocType;
 * */

/*
 * 
 * 
 * @version v 1.0   2011/03/16 04:21 PM  Muntasim
 * 
 */
public class WChangeCharge extends ChangeCharge implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();


	private static final String COLUMNNAME_C_DocType_ID = null;
	

	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WChangeCharge.class);



	private static Hashtable<Object, Object> s_cache;
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList m_ChargeList = new ArrayList();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private VerticalBox selectionPanel = new VerticalBox();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	private Groupbox grpSelectProd = new Groupbox();
	
	////////////////////////////////////////////////////////////////////////
	/** MTab pointer            */
	private GridTab m_mTab = null;
	/** Other parameters   */
	Trx trx = null;
	///////////////////////////////////////////////////////////////////////////////
	Properties ctx = Env.getCtx();
	String trxName="KChCrg"; //21 mar 11
	private String			m_trxName = null;
	
	GridField m_gridField=null;
    //////////////////////////////////////////////
	
	private int documentType_ID=0;
	

	/**	Line Counter				*/
	private int			m_object_id = 0;
	
	private ArrayList m_objlineidList = new ArrayList();
	ArrayList lineList =new ArrayList();
	private String info="";
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	
	Row productRow=null;
	Row productColRow=null;
	
	Panel parameterPanel = new Panel();
	Panel productListPanel = new Panel();
	
	KeyNamePair[] chargeKeyNamePair ;
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v 1.1.1 2011/03/21"; //21 Mar 11 09.50 AM
	private Listbox documentTypeField = new Listbox();//08 Nov 09
	private Textbox desc; 
	private Label descLabel = new Label();
	String object_id="";
	/////////////////////////////////////////////////////////////
	private WEditor orgField;
	private int AD_Org_ID=0;
	private Label orgLabel = new Label();
	
	 //by ayesha
	private ArrayList m_changeprodList = new ArrayList();
	MLookup lookupProduct = null;
	//end
	
	public WChangeCharge()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			createMainPanel();
			confirmPanel.addActionListener(Events.ON_CLICK, this);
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
		
		if (m_selectionList != null)
			m_selectionList.clear();
		
		if (m_ChargeList != null)
			m_ChargeList.clear();
		
		if (m_objlineidList != null)
			m_objlineidList.clear();

		if (m_productList != null)
			m_productList.clear();
		
		if (lineList != null)
			lineList.clear();
		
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

	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Organization
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		/// int status_id=0;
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
		 
		 String ValidationCode = " M_Product.isActive = 'Y'  and  M_Product.producttype='S' ";
		 lookupProduct =  MLookupFactory.get (Env.getCtx(), m_WindowNo,  1402, DisplayType.Search,
				 	Env.getLanguage(Env.getCtx()), "M_Product_ID", 0, false,  ValidationCode);
		 

	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */
	
	private void createSelectionPanel ()
	{
		Caption caption = new Caption("Selection"); //01 Aug 09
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
		///org
		orgLabel.setValue("Organization:"); //17 June 09
		if(AD_Org_ID>0){
			orgField.setReadWrite(false);
			orgField.setValue(AD_Org_ID);
		}
		row1 = rows.newRow();
		//row1.appendCellChild(orgLabel);
		row1.appendCellChild(orgLabel.rightAlign(),1);
		row1.appendCellChild(orgField.getComponent(),2);
		
		//Description
		row1 = rows.newRow();

		descLabel.setValue("Document ID:");
		descLabel.setTooltiptext(versionNo);
		desc = new Textbox();
		desc.setValue("");
		desc.setWidth("200px");
		row1.appendCellChild(descLabel.rightAlign(),1);
		row1.appendCellChild(desc,2);
		row1 = rows.newRow();
		//DocumentType
		Label documentTypeLabel=new Label("DocumentType:");
		documentTypeField.setRows(1);
		documentTypeField.setMold("select");
		documentTypeField.setName("DocumentType");
		KeyNamePair[] documentTypePair = null ;
		ArrayList<KeyNamePair> list = new ArrayList<KeyNamePair>();
		list.add (new KeyNamePair(-1, "-Select-"));
		list.add(new KeyNamePair(1, "InternalUse"));
		list.add(new KeyNamePair(2, "Invoice"));
		list.add(new KeyNamePair(3, "CashJournal"));
        KeyNamePair[] retValue = new KeyNamePair[list.size()];
        list.toArray(retValue);
        documentTypePair=retValue;

		for (int i = 0; i < documentTypePair.length; i++)
		{
			documentTypeField.appendItem(documentTypePair[i].getName(), documentTypePair[i]);
		}
		row1.appendCellChild(documentTypeLabel.rightAlign(),1);
		row1.appendCellChild(documentTypeField,2);
		documentTypeField.addActionListener(this);
		documentTypeField.addEventListener(Events.ON_SELECT, this);

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
	}	//	createSelectionPanel

	/**
	 * 	Get Array of getCharges
	 *	@return locators
	 */
	private KeyNamePair[] getCharges(String a)
	{
		String sql = ""
			+"SELECT C_Charge_ID,Name  FROM  C_Charge  " +
					" ORDER BY Name";	
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "C_Charge", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getCharges

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 * @throws SQLException 
	 */
	
	private void createMainPanel () throws SQLException
	{
		//log.config(": " + m_product);
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_ChargeList.clear();
		m_objlineidList.clear();
		m_productList.clear();
		lineList.clear();
		
		m_changeprodList.clear(); //by ayesha
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Lines Of the Document"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		addProductLines();
		confirmPanel.setEnabled("Ok", true);
	}	//	createMainPanel

	public void addProductLines () throws SQLException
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
		
		if(documentType_ID==1) 
		{
			lineList=this.getInventoryLineList();
		}
		else if(documentType_ID==2)
		{
			lineList=this.getInvoiceLineList();
		}
		else if(documentType_ID==3)
		{
			lineList=this.getCashLineList();
		}

		if(lineList !=null && lineList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("LineNo");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("Product");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("AttribsetIns");
			productColRow.appendCellChild(t,4);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("Charge");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("ChangeToCharge");
			productColRow.appendCellChild(t,4);
			t.setStyle("font-weight: bold;color:#666699");
			
			//==========by ayesha
			if(documentType_ID==2) {
				t=new Label("ChangeToProduct");
				productColRow.appendCellChild(t,2);
				t.setStyle("font-weight: bold;color:#666699");
			}
			//end
						
			grpSelectProd.appendChild(productListPanel);
			productListPanel.setStyle("height:180px; width:100%; overflow:auto");
			productListPanel.appendChild(productLayout);
			for (int i = 0; i < lineList.size(); i++)
			{
				Vector productLine=(Vector)lineList.get(i);
				addProductLine(productLine);
			}
		}
	}	
	public int DoctypeID = 0;
	public ArrayList getInventoryLineList() throws SQLException
	{
		acct_Date=null;
		DoctypeID=0;
		String period=null;
		boolean check = false;
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		" SELECT "+ 
		" inv.M_Inventory_ID,line,M_InventoryLine_ID,C_Charge_ID, " +
		" invline.M_Product_ID,max(p.Value),max(p.Name),asi.description,movementdate,inv.C_Doctype_id"+ 
		" from "+
		" M_Inventory inv  "+
		" join M_InventoryLine invline on (invline.M_Inventory_ID=inv.M_Inventory_ID) " +
		" JOIN M_Product p ON (invline.M_Product_ID=p.M_Product_ID)" +
		" LEFT OUTER JOIN M_AttributeSetInstance asi ON (invline.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID)"+
		" where inv.M_Inventory_ID = '"+object_id+"' and invline.ad_org_id="+AD_Org_ID+" " +
		" AND Posted='Y'" +
		" AND invline.inventorytype = 'C' "+
		" AND invline.c_charge_id is not NULL  "+
		" group by inv.M_Inventory_ID,line,M_InventoryLine_ID,C_Charge_ID,invline.M_Product_ID,asi.description,inv.C_Doctype_id "+
		"  order by  line"+
		"");
		System.out.println("getInventoryLineList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				m_object_id=0;
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					check = true;
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));
				    m_object_id=Integer.parseInt(rs.getString(1));
					line.add(rs.getString(1));         
					line.add(rs.getString(2));     
					line.add(rs.getString(3));      
					line.add(rs.getString(4));
					KeyNamePair pp = new KeyNamePair(rs.getInt(5), rs.getString(6));//--product id,name
					line.add(pp);                                                //===========line[product key pair]
					line.add(rs.getString(8));                //=================line[attrib set from]
					acct_Date = rs.getTimestamp(9);
					DoctypeID = rs.getInt(10);
					data.add(line);
				}
				if(check==false && AD_Org_ID>0)						//changed by priyanka
				{
					FDialog.error(m_WindowNo, form, "Select Right Doc No");
				}
				else if (check==false && AD_Org_ID==0)						//changed by priyanka
				{
					FDialog.error(m_WindowNo, form, "Select Organization");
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
	public Timestamp acct_Date = null;
	
	
	public ArrayList getInvoiceLineList() throws SQLException
	{
		acct_Date=null;
		DoctypeID=0;
		String period = null;
		boolean check = false;
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		" SELECT "+ 
		" inv.c_invoice_ID,line,c_invoiceLine_ID,invline.C_Charge_ID, "+  
		"  invline.M_Product_ID,max(p.Value),max(p.Name),asi.description,inv.dateacct,inv.c_doctype_id "+ 
		"  from  "+
		"  c_invoice inv "+  
		"  join c_invoiceLine invline on (invline.c_invoice_ID=inv.c_invoice_ID) "+  
		"  FULL JOIN M_Product p ON (invline.M_Product_ID=p.M_Product_ID)  "+
		"  LEFT OUTER JOIN M_AttributeSetInstance asi ON (invline.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) "+
		" where inv.c_invoice_ID = '"+object_id+"' and invline.ad_org_id="+AD_Org_ID+" " +
		"  AND Posted='Y'  "+
		//"  AND invline.c_charge_id is not NULL  "+
		"  AND (invline.c_charge_id is not NULL or p.producttype ='S') "+    //by ayesha
		"  group by inv.c_invoice_ID,line,c_invoiceLine_ID,invline.C_Charge_ID,invline.M_Product_ID,asi.description,inv.c_doctype_id " +
		"  order by  line"+ 
		"");
		System.out.println("getInvoiceLineList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				m_object_id=0;
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					check = true;
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));
				    m_object_id=Integer.parseInt(rs.getString(1));
					line.add(rs.getString(1));         
					line.add(rs.getString(2));     
					line.add(rs.getString(3));      
					line.add(rs.getString(4));
					KeyNamePair pp = new KeyNamePair(rs.getInt(5), rs.getString(6));//--product id,name
					line.add(pp);                                                //===========line[product key pair]
					line.add(rs.getString(8)); 
					acct_Date = rs.getTimestamp(9); 
					DoctypeID = rs.getInt(10);
					
					
					//=================line[attrib set from]

					data.add(line);
				}
				if(check==false && AD_Org_ID>0)						//changed by priyanka
				{
					FDialog.error(m_WindowNo, form, "Select Right Doc No");
				}
				else if (check==false && AD_Org_ID==0)						//changed by priyanka
				{
					FDialog.error(m_WindowNo, form, "Select Organization");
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
	

	public ArrayList getCashLineList() throws SQLException
	{
		acct_Date=null;
		DoctypeID=1000021;
		String period=null;
		boolean check1 = false;
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		" SELECT "+ 
		" cash.C_Cash_ID,line,cashline.C_CashLine_ID,cashline.C_Charge_ID, "+  
		" 0,'No Product','---','No ASI',cash.dateacct "+
		"  from  "+
		" C_Cash cash "+  
		" join C_CashLine cashline on (cashline.C_Cash_ID=cash.C_Cash_ID) "+  
		" where cash.C_Cash_ID = '"+object_id+"' and cashline.ad_org_id="+AD_Org_ID+" " +
		" AND Posted='Y'  "+
		" AND cashline.cashtype = 'C' "+
		" AND cashline.c_charge_id is not NULL  "+
		" group by cash.C_Cash_ID,cashline.C_CashLine_ID,line,C_CashLine_ID,cashline.C_Charge_ID "+
		"  order by  line"+
		"");
		System.out.println("getCashLineList sql.toString()$$$$$$$$$$$$::"+sql.toString());
		//log.fine("InvSQL=" + sql.toString());
			try
			{
				m_object_id=0;
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					check1 = true;
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));
				    m_object_id=Integer.parseInt(rs.getString(1));
					line.add(rs.getString(1));         
					line.add(rs.getString(2));     
					line.add(rs.getString(3));      
					line.add(rs.getString(4));
					KeyNamePair pp = new KeyNamePair(rs.getInt(5), rs.getString(6));//--product id,name
					line.add(pp);                                                //===========line[product key pair]
					line.add(rs.getString(8));                //=================line[attrib set from]
					acct_Date = rs.getTimestamp(9);
					data.add(line);
				}
				if(check1==false && AD_Org_ID>0) //changed by priyanka
				{
					FDialog.error(m_WindowNo, form, "Select Right Doc No");
				}
				else if (check1==false && AD_Org_ID==0)						//changed by shyamal
				{
					FDialog.error(m_WindowNo, form, "Select Organization");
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
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		String line="";
		String chargeId="";
		String objline_id="";
		String productName="";
		String attributesetInstance="";
		
		line=(String)productLine.get(2);
		objline_id=(String)productLine.get(3);
		chargeId=(String)productLine.get(4);
		KeyNamePair pp=(KeyNamePair)productLine.get(5);
		productName=pp.getName();
		int productid=Integer.parseInt(pp.getID());
		attributesetInstance=(String)productLine.get(6);
		
		addDisplay (line,objline_id,chargeId,productName,attributesetInstance,productid);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 */

	private void addDisplay (String line,String line_id,String chargeId,String productName,String attributesetInstance,int productid)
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
		Label label = new Label(line);
		productRow.appendCellChild(label,2);
		
		Label productNameLabel = new Label(productName);
		productRow.appendCellChild(productNameLabel,2);
		m_productList.add (new Integer(productid));

		Label labelAttributesetInstance = new Label (attributesetInstance);
		//labelAttributesetInstance.setWidth("20px");
		productRow.appendCellChild(labelAttributesetInstance,4);
		
		String chargeName="NoCharge";
		Listbox chargeField = new Listbox();
		chargeField.setRows(1);
		chargeField.setMold("select");
		chargeField.setName("selectionCharge");
		
		for (int i = 0; i < chargeKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeKeyNamePair[i].getName(), chargeKeyNamePair[i]);
			String a=""+chargeKeyNamePair[i].getID();
			if(a.equals(chargeId))
			{
				chargeName=chargeKeyNamePair[i].getName();
			}
		}
		
		Label label1 = new Label(chargeName);
		productRow.appendCellChild(label1,2);
		productRow.appendCellChild(chargeField,4);
		ZKUpdateUtil.setWidth(chargeField, "100%");
		m_ChargeList.add(chargeField);
		m_objlineidList.add(line_id);
		
		//==========by ayesha
		if(documentType_ID==2) {
			WSearchEditor  changeprodSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
			m_changeprodList.add(changeprodSearch);
			productRow.appendCellChild(changeprodSearch.getComponent(),2);
			ZKUpdateUtil.setWidth(changeprodSearch.getComponent(), "100%");
			//changeprodSearch.addValueChangeListener(this);
			
			if(chargeName.equals("NoCharge")) {
				changeprodSearch.setReadWrite(true);
				chargeField.setEnabled(false);
			}else {
				changeprodSearch.setReadWrite(false);
			}
		}
		//end
		
	}	//	addDisplay

	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		object_id=new String(desc.getValue());
		ListItem listitemDocumentType = documentTypeField.getSelectedItem();
		Object documentTypeFieldvalue =null;
		KeyNamePair documentTypeKeyNamePair = null;
		if (listitemDocumentType != null)
		{
			documentTypeKeyNamePair = (KeyNamePair)listitemDocumentType.getValue();
			documentTypeFieldvalue= documentTypeKeyNamePair.getKey();
			documentType_ID=Integer.valueOf( documentTypeFieldvalue+"").intValue();
		}
		
		//	Toggle Qty Enabled
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			enableOK();
		}	//	JCheckBox or JRadioButton
		else if (source == documentTypeField)
		{
			listitemDocumentType = documentTypeField.getSelectedItem();
			documentTypeFieldvalue =null;
			documentTypeKeyNamePair = null;
			
			if (listitemDocumentType != null)
			{
				documentTypeKeyNamePair = (KeyNamePair)listitemDocumentType.getValue();
				documentTypeFieldvalue= documentTypeKeyNamePair.getKey();
				documentType_ID=Integer.valueOf( documentTypeFieldvalue+"").intValue();
				if(documentType_ID==-1)
				{
					dispose();
				}
				else
				{
					if(!object_id.equals(""))
					{	
						chargeKeyNamePair = getCharges(""); //17 June 09
						createMainPanel();
						enableOK();
					}
				}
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
	
      
				//==------------------------
				if(object_id.equals(""))
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "No Document ID");
					isEntered=false;// 29 July 09
					return;	
				}

				if(documentType_ID==-1)
				{
					FDialog.error(m_WindowNo, form, "FillMandatory", "Plz select type");
					isEntered=false;// 29 July 09
					return;	
				}
				String isPeriodOpen= isPeriodOpen();
				if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
				{
					isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
					FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
					isEntered=false;
					return ;
				}
							
				String changeproductName="";
				
				String productName="";
				String productValue="";
				MProduct product1=null; 
				String givenMovementList_msg="<b><font size=1>Confirm Change Charge.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
					"<tr>" +
					    "<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"+
						"<td BGCOLOR='#33FFCC'><font size=1>ChangeCharge</font></td>" ;
				
						if(documentType_ID==2) {
							givenMovementList_msg=givenMovementList_msg+
									"<td BGCOLOR='#C0C0C0'><font size=1>Change Product</font></td>";
						}
				givenMovementList_msg=givenMovementList_msg+"</tr>";
			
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

						 Listbox chargeField = (Listbox)m_ChargeList.get(i);
						Object chargeFieldvalue =null;
						ListItem listitem = chargeField.getSelectedItem();
						KeyNamePair chargeFieldKeyNamePair = null;
						int C_Charge_ID=0;
						if (listitem != null)
						{
							chargeFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							chargeFieldvalue= chargeFieldKeyNamePair.getKey();
						}
						if(chargeFieldvalue!=null)
						{
							C_Charge_ID = Integer.valueOf( chargeFieldvalue+"").intValue();
						}
						if(C_Charge_ID <= 0)//less than or equl
						{
							//==========by ayesha
							if(documentType_ID==2) {
								if(M_Product_ID1 > 0) {
									WSearchEditor prodfield  =  (WSearchEditor) m_changeprodList.get(i);
									if(prodfield.getValue() == null) {
										FDialog.error(m_WindowNo, form, "FillMandatory", "select product to change");
										isEntered=false;// 29 July 09
										return;
									}else {
										int new_prod_ID= (Integer)prodfield.getValue();
										MProduct nproduct = new MProduct(Env.getCtx(),new_prod_ID,null);
										changeproductName = nproduct.getValue()+"_"+nproduct.getName();
										
										if(!nproduct.getProductType().equals("S")) {
											FDialog.error(m_WindowNo, form, "FillMandatory", "enter service product to change"+" [ "+productName+"]");
											isEntered=false;// 29 July 09
											return;
										}
									}
								}else {
									FDialog.error(m_WindowNo, form, "FillMandatory", "select charge to change");
									isEntered=false;// 29 July 09
									return;
								}
								
							}else {
							//==============end
							FDialog.error(m_WindowNo, form, "FillMandatory", "select charge to change");
							isEntered=false;// 29 July 09
							return;
							}
						}
						if(productName ==null || productName.equals("null"))
						{
							productName="No Product";
						}
						productValue=product1.getValue();
						if(productValue ==null || productValue.equals("null"))
						{
							productValue="---";
						}

						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" +
									"<td><font size=-2>"+productName+"["+productValue+"]"+"</font></td>" ;
									givenMovementList_msg=givenMovementList_msg+"<td><font size=-2>"+chargeFieldKeyNamePair.getName()+"</font></td>"; 
									if(documentType_ID==2) {
										givenMovementList_msg=givenMovementList_msg+
												"<td><font size=1>"+changeproductName+"</font></td>";
									}
									givenMovementList_msg=givenMovementList_msg+  "</tr>";
					}
				}		
				//if no row selected		
				if(!isAtLeastOneSelected)
				{
					FDialog.error(m_WindowNo, form, "Error", "No record has been selected.Please click on Cancel to exit.");
					isEntered=false;// 29 July 09
					return;
				}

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
											if(info !=null && !info.equals(""))
											{
												//01 Sep 09
												if(info.contains("Error"))
												{
													//deleteAllRecords();
												}
												try
												{
													SessionManager.getAppDesktop().closeActiveWindow();
												}
												catch (Exception e3) 
												{
													System.out.println("Active Desktop closing exception e3:::"+e3.getMessage());
												}
												finally
												{
													if(trx !=null)
													trx.close();
												}
												FDialog.info(m_WindowNo, form, info);	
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
			
				if(isSave)
				{	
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
			//if((orgFieldValue != null && orgFieldValue.toString().length() > 0))
			{
				System.out.println("=====================================ELSE============================================");
				//createMainPanel();
				//enableOK();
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
		boolean OK = true;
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
			}
		}
		//log.log(Level.SEVERE, "not found - " + source);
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
	
	private void cmd_save() throws Exception
	{
		
		if(documentType_ID==1) 
		{
			save1();
		}
		else if(documentType_ID==2)
		{
			save2();
		}
		else if(documentType_ID==3)
		{
			save3();
		}
	}	
	
	
	private void save1() throws Exception
	{
		MInventory mInventory=null;
		try
		{
			trx=null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setAutoCommit(false);
	      	trx.start();
			String description = "";
			if(trx.isActive())
			{
				set_TrxName(trx.getTrxName());	
				//start saving
				//	for all product lines
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						String  m_lineid_str= (String)m_objlineidList.get(i);
						int m_lineid=Integer.parseInt(m_lineid_str);
						Listbox chargeField = (Listbox)m_ChargeList.get(i);
						Object chargeFieldvalue =null;
						ListItem listitem = chargeField.getSelectedItem();
						KeyNamePair chargeFieldKeyNamePair = null;
						int C_Charge_ID=0;
						if (listitem != null)
						{
							chargeFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							chargeFieldvalue= chargeFieldKeyNamePair.getKey();
						}
						if(chargeFieldvalue!=null)
						{
							C_Charge_ID = Integer.valueOf( chargeFieldvalue+"").intValue();
						}
						//update charge
						MInventoryLine mInventoryLine=new MInventoryLine(Env.getCtx(), m_lineid, get_TrxName());
						mInventoryLine.setC_Charge_ID(C_Charge_ID);
						boolean isSaveLine=mInventoryLine.save();
						if(!isSaveLine)
						{
							System.out.println("Line not saved");
						}
					}	//	line selected
				}	//	for all lines
				//start processes
				mInventory=new MInventory(Env.getCtx(), m_object_id, get_TrxName());
				Doc_Inventory doc = this.getInventoryDoc(mInventory);
				boolean force=true;
				boolean repost=true;
				String postStr=doc.post(force, repost);
				if(!mInventory.save())
				{
					info=info+"Error :Document Not Reposted";
				}
				else
				{
					info=info+"<br><font size=4>Document["+m_object_id+"] Reposted.</font>";
				}
				 trx.commit(true);
				}
			}catch(Exception e)
			{
				System.out.println(":========Transaction rollbacking start=============");
				System.out.println("Document process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				info="<font color=red>Error: Document not posted .Please try again.</font>";
				System.out.println("Excep"+e.getMessage());
				info=info+ "Excep"+e.getMessage();
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
			}
			finally
			{
				set_TrxName(null);
			     if(trx != null)
			     {
		        	trx.close();
		     		trx = null;
			     }
			     mInventory = null;
			}		
	}	

	private void save2() throws Exception
	{
		MInvoice mInvoice=null;
		try
		{
			trx=null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setAutoCommit(false);
	      	trx.start();
			String description = "";
			if(trx.isActive())
			{
				set_TrxName(trx.getTrxName());	
				//start saving
				//	for all product lines
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						String  m_lineid_str= (String)m_objlineidList.get(i);
						int m_lineid=Integer.parseInt(m_lineid_str);
						Listbox chargeField = (Listbox)m_ChargeList.get(i);
						Object chargeFieldvalue =null;
						ListItem listitem = chargeField.getSelectedItem();
						KeyNamePair chargeFieldKeyNamePair = null;
						int C_Charge_ID=0;
						if (listitem != null)
						{
							chargeFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							chargeFieldvalue= chargeFieldKeyNamePair.getKey();
						}
						if(chargeFieldvalue!=null)
						{
							C_Charge_ID = Integer.valueOf( chargeFieldvalue+"").intValue();
						}
						//update charge
						MInvoiceLine mInvoiceLine=new MInvoiceLine(Env.getCtx(), m_lineid, get_TrxName());
						
						//============by ayesha
						//mInvoiceLine.setC_Charge_ID(C_Charge_ID);
						if(C_Charge_ID > 0) {
							mInvoiceLine.setC_Charge_ID(C_Charge_ID);
						}else {
							WSearchEditor prodfield  =  (WSearchEditor) m_changeprodList.get(i);
							int new_prod_ID= (Integer)prodfield.getValue();
							mInvoiceLine.setM_Product_ID(new_prod_ID);
						}					
						//end
						
						boolean isSaveLine=mInvoiceLine.save();
						if(!isSaveLine)
						{
							System.out.println("Line not saved");
						}
					}	//	line selected
				}	//	for all lines
				trx.commit(true);
				//start processes
				//MInvoice mInvoice=new MInvoice(Env.getCtx(), m_object_id, get_TrxName());
				//mInvoice=new MInvoice(Env.getCtx(), m_object_id, null);
				mInvoice=new MInvoice(Env.getCtx(), m_object_id, get_TrxName());
				Doc_Invoice doc = this.getInvoiceDoc(mInvoice);
				boolean force=true;
				boolean repost=true;
				String postStr=doc.post(force, repost);
				if(!mInvoice.save())
				{
					info=info+"Error :Document Not Reposted";
				}
				else
				{
					info=info+"<br><font size=4>Document["+m_object_id+"] Reposted.</font>";
				}
				 
				 //mInvoice = null;
				}
			}catch(Exception e)
			{
				System.out.println(":========Transaction rollbacking start=============");
				System.out.println("Document process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				info="<font color=red>Error: Document not posted .Please try again.</font>";
				System.out.println("Excep"+e.getMessage());
				info=info+"Excep"+e.getMessage();
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
			}
			finally
			{
				set_TrxName(null);
			     if(trx != null)
			     {
		        	trx.close();
		     		trx = null;
			     }
			     System.out.println("mInvoice.get_TrxName()::"+mInvoice.get_TrxName());
			     if(mInvoice.get_TrxName()!=null)
			     {	 
			    	 mInvoice.set_TrxName(null);
			     }
			     mInvoice=null;
			}		
	}	

	private void save3() throws Exception
	{
		MCash mCash=null;
		try
		{
			trx=null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setAutoCommit(false);
	      	trx.start();
			String description = "";
			if(trx.isActive())
			{
				set_TrxName(trx.getTrxName());	
				//start saving
				//	for all product lines
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						String  m_lineid_str= (String)m_objlineidList.get(i);
						int m_lineid=Integer.parseInt(m_lineid_str);
						Listbox chargeField = (Listbox)m_ChargeList.get(i);
						Object chargeFieldvalue =null;
						ListItem listitem = chargeField.getSelectedItem();
						KeyNamePair chargeFieldKeyNamePair = null;
						int C_Charge_ID=0;
						if (listitem != null)
						{
							chargeFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							chargeFieldvalue= chargeFieldKeyNamePair.getKey();
						}
						if(chargeFieldvalue!=null)
						{
							C_Charge_ID = Integer.valueOf( chargeFieldvalue+"").intValue();
						}
						String cash_type="";
						//update charge
						MCashLine mCashLine=new MCashLine(Env.getCtx(), m_lineid, get_TrxName());
						
						if(C_Charge_ID >0) 
							mCashLine.setCashType(mCashLine.CASHTYPE_Charge); // 03 July 11
						mCashLine.setC_Charge_ID(C_Charge_ID);
						boolean isSaveLine=mCashLine.save();
						if(!isSaveLine)
						{
							System.out.println("Line not saved");
						}
					}	//	line selected
				}	//	for all lines
				trx.commit(true);
				//start processes
				//MCash mCash=new MCash(Env.getCtx(), m_object_id, get_TrxName());
				//mCash=new MCash(Env.getCtx(), m_object_id, null);
				mCash=new MCash(Env.getCtx(), m_object_id, get_TrxName());
				Doc_Cash doc = this.getCashDoc(mCash);
				boolean force=true;
				boolean repost=true;
				String postStr=doc.post(force, repost);
				if(!mCash.save())
				{
					info=info+"Error :Document Not Reposted";
				}
				else
				{
					info=info+"<br><font size=4>Document["+m_object_id+"] Reposted.</font>";
				}
				 //trx.commit(true);
				 //mCash = null;
				}
			}catch(Exception e)
			{
				System.out.println(":========Transaction rollbacking start=============");
				System.out.println("Document process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				info="<font color=red>Error: Document not posted .Please try again.</font>";
				System.out.println("Excep"+e.getMessage());
				info=info+"Excep"+e.getMessage();
				try
				{
					trx.rollback();
				}
				catch(Exception e1)
				{
					System.out.println("trx Rollback Excep"+e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
			}
			finally
			{
				set_TrxName(null);
			     if(trx != null)
			     {
		        	trx.close();
		     		trx = null;
			     }
			     System.out.println("mCash.get_TrxName()::"+mCash.get_TrxName());
			     if(mCash.get_TrxName()!=null)
			     {	 
			    	 mCash.set_TrxName(null);
			     }
			     mCash=null;
			}		
	}	

	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	public void valueChange (ValueChangeEvent e)
	{
		//System.out.println("valueChange::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::");
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		if(((String)name).equals("AD_Org_ID"))
		{	
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
					
			}
		}				
		//System.out.println("name::"+name);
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
	 *  Check if the accounting period is opened/closed
	 *  
	 *  
	 */
	
	
private String isPeriodOpen() throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = acct_Date;
		MDocType dt = MDocType.get(ctx,DoctypeID );
		
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx,dt.getDocBaseType()))
		{
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

	

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	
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

	private Doc_Inventory getInventoryDoc(X_M_Inventory inventory)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(ctx, AD_Client_ID);
		
		//=================Ayesha 18/07/2020 using idempiere doc constructor
		////Doc_Inventory doc = (Doc_Inventory) Doc.get(ass, X_M_Inventory.Table_ID, inventory.getM_Inventory_ID(), false, inventory.get_TrxName());
		MAcctSchema as = ass[0];
		Doc_Inventory doc = (Doc_Inventory) Doc.get(as, X_M_Inventory.Table_ID, inventory.getM_Inventory_ID(),inventory.get_TrxName());
		//================Ayesha 18/07/2020
		return doc;
	}
	

	private Doc_Invoice getInvoiceDoc(X_C_Invoice invoice)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass =  MAcctSchema.getClientAcctSchema(ctx, AD_Client_ID);
		//=================Ayesha 28/06/2020 using idempiere doc constructor
		//Doc_Invoice doc = (Doc_Invoice) Doc.get(ass, X_C_Invoice.Table_ID, invoice.getC_Invoice_ID(), false, invoice.get_TrxName());
		MAcctSchema as = ass[0];
		Doc_Invoice doc = (Doc_Invoice) Doc.get(as, X_C_Invoice.Table_ID, invoice.getC_Invoice_ID(), invoice.get_TrxName());
		//================Ayesha 28/06/2020
		return doc;
	}
	
	private Doc_Cash getCashDoc(X_C_Cash cash)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass =  MAcctSchema.getClientAcctSchema(ctx, AD_Client_ID);
		//=================Ayesha 18/07/2020 using idempiere doc constructor
		//Doc_Cash doc = (Doc_Cash) Doc.get(ass, X_C_Cash.Table_ID, cash.getC_Cash_ID(), false, cash.get_TrxName());
		MAcctSchema as = ass[0];
		Doc_Cash doc = (Doc_Cash) Doc.get(as, X_C_Cash.Table_ID, cash.getC_Cash_ID(), cash.get_TrxName());
		//=================Ayesha 18/07/2020
		return doc;
	}


	/**
	 * Called by org.adempiere.webui.panel.ADForm.openForm(int)
	 * @return
	 */
	public ADForm getForm()
	{
		return form;
	}
	

}
