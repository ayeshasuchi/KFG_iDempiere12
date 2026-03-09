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
import java.util.ArrayList;
import java.util.HashMap;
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
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.sysnova.webui.factory.ChangeBankInpayment;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.acct.Doc;
import org.compiere.acct.Doc_Payment;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MBankAccount;
import org.compiere.model.MPayment;
import org.compiere.model.MProduct;
import org.compiere.model.X_C_Payment;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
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
 * unused packages
 * 
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.compiere.swing.CLabel;
import org.compiere.apps.ADialog;
import org.compiere.acct.Doc_Cash;
import org.compiere.acct.Doc_Inventory;
import org.compiere.acct.Doc_Invoice;
import org.compiere.model.GridFieldVO;
import org.compiere.apps.ALayoutConstraint;
import org.compiere.apps.ProcessCtl;
import org.compiere.grid.ed.VAddProductDialog;
import org.compiere.model.X_M_Inventory;
import org.compiere.process.ProcessInfo;
//import org.adempiere.webui.component.WStatusBar;
import org.adempiere.webui.editor.WAddProductEditor;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import javax.swing.JCheckBox;
import javax.swing.table.AbstractTableModel;

import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.editor.WLocatorEditor;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.editor.WPAttributeEditor1;
import org.adempiere.webui.editor.WTableDirEditor;
import org.compiere.util.DisplayType;
import org.compiere.util.NamePair;
//import org.zkforge.yuiext.grid.Column;
//import org.zkforge.yuiext.grid.Columns;
//import org.zkforge.yuiext.grid.Grid;
//import org.zkforge.yuiext.grid.Row;
//import org.zkforge.yuiext.grid.Rows;
import org.zkoss.zk.ui.DesktopUnavailableException;
import org.zkoss.zk.ui.Executions;
import org.zkoss.zul.Borderlayout;
import org.zkoss.zul.Hbox;
import org.zkoss.zul.Separator;
import org.compiere.grid.ed.VLocator;
import org.compiere.grid.ed.VNumber;
import org.compiere.grid.ed.VPAttribute1;
import org.adempiere.webui.panel.ADTabpanel;
import org.compiere.model.MProductBOM;
import org.compiere.model.MProduction;
import org.compiere.model.MProductionLine;
import org.compiere.model.MProductionPlan;
import org.compiere.model.MQuery;
import org.compiere.model.GridTable;
import org.compiere.model.GridWindow;
import org.compiere.model.GridWindowVO;
import org.compiere.model.MRole;
import org.compiere.model.X_C_Cash;
import org.compiere.model.X_C_Invoice;
import org.compiere.model.MCash;
import org.compiere.model.MCashLine;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLocator;
import org.compiere.model.MLocatorLookup;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMovement;
import org.compiere.model.MMovementLine;
import org.compiere.model.MPAttributeLookup;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MAttributeSet;
import org.compiere.model.MAttributeSetInstance;
 * */
/*
 * 
 * 
 * @version v 1.0   2011/07/23 04:00 PM  Muntasim
 * @version v 1.1.2 2011/07/24 05:11 PM  Muntasim
 * 
 */
public class WChangeBankInpayment extends ChangeBankInpayment implements IFormController, EventListener<Event> , ValueChangeListener 
{
	private static final long serialVersionUID = 1L;
	
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WChangeBankInpayment.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	/**	List of all products		*/
	//private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	private ArrayList m_bankAccList = new ArrayList();
	private ArrayList m_isAllocatedList = new ArrayList();
	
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
	String trxName="KChBnkAcc"; 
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
	
	KeyNamePair[] bankAccKeyNamePair ;
	boolean isSave=false; //12 July 09
	boolean isEntered=false; // 29 July 09
	String versionNo="v 1.1.2 2011/07/24"; //24 Jul 11 05.11 PM
	private Listbox documentTypeField = new Listbox();//08 Nov 09
	private Textbox desc; 
	private Label descLabel = new Label();
	String object_id="";
	/////////////////////////////////////////////////////////////
	
	public WChangeBankInpayment()
	{
		
		form.setTitle("ChangeToBankAccount");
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
		
		if (m_bankAccList != null)
			m_bankAccList.clear();

		if (m_isAllocatedList != null)
			m_isAllocatedList.clear();

		
		if (m_objlineidList != null)
			m_objlineidList.clear();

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
		
		row1 = rows.newRow();
		//Description
		descLabel.setValue("Document ID:");
		descLabel.setTooltiptext(versionNo);
		desc = new Textbox();
		desc.setValue("");
		desc.setWidth("250px");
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
		list.add(new KeyNamePair(1, "Payment"));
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
	private KeyNamePair[] getBankAccounts(String a)
	{
		String sql = ""
			+"SELECT C_BankAccount_ID,  " +
			 		" b.Name || '-'|| b.routingno ||'_' || a.accountno  " +
					" FROM  C_BankAccount  a" +
					" join C_Bank b on ( b.C_Bank_ID =a.C_Bank_ID )" +
					" where a.ad_client_id=1000000" +
					" ORDER BY b.Name,a.accountno";	
		//System.out.println("sql"+sql);
		return DB.getKeyNamePairs(sql, true);
	}	//	getCharges

	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		//log.config(": " + m_product);
		//System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_bankAccList.clear();
		m_objlineidList.clear();
		m_isAllocatedList.clear();
		//m_productList.clear();
		lineList.clear();
		
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		form.appendChild(confirmPanel);
		form.setBorder("normal");
		
		Caption title = new Caption(Msg.getMsg(Env.getCtx(), "Document"));
		grpSelectProd.getChildren().clear();
		grpSelectProd.appendChild(title);
		addProductLines();
		confirmPanel.setEnabled("Ok", true);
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
		
		if(documentType_ID==1) 
		{
			lineList=this.getPaymentList();
		}

		if(lineList !=null && lineList.size()>0)
		{
			productColRow =productRows.newRow();
			
			Label t=new Label("select");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");

			t=new Label("DocumentNo");
			productColRow.appendCellChild(t,1);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("BpName");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("PayAmt");
			productColRow.appendCellChild(t,2);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("BankAccount");
			productColRow.appendCellChild(t,3);
			t.setStyle("font-weight: bold;color:#666699");
			
			t=new Label("ChangeToBank");
			productColRow.appendCellChild(t,4);
			t.setStyle("font-weight: bold;color:#666699");
			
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

	public ArrayList getPaymentList()
	{
		ArrayList data=new ArrayList();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(
		" SELECT "+ 
		" C_payment_ID,c.documentno,d.name,b.Name || '-'|| b.routingno ||'_' || a.accountno,c.C_BankAccount_ID" +
		" ,payamt,isallocated " +
		" from "+
		" C_payment c   "+
		" join c_bpartner d on (d.c_bpartner_id=c.c_bpartner_id) " +
		" join C_BankAccount a on ( c.C_BankAccount_ID =a.C_BankAccount_ID ) " +
		" join C_Bank b on ( b.C_Bank_ID =a.C_Bank_ID )"+
		" where c.C_payment_ID = '"+object_id+"' " +
		" AND c.Posted='Y'" +
		" AND c.DocStatus='CO'" +
		" AND c.isreconciled='N'" +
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
					Vector<Object> line = new Vector<Object>();
				    line.add(new Boolean(false));
				    m_object_id=Integer.parseInt(rs.getString(1));
					line.add(rs.getString(1));         
					line.add(rs.getString(2));     
					line.add(rs.getString(3));      
					line.add(rs.getString(4));
					line.add(rs.getString(5));
					line.add(rs.getString(6));
					line.add(rs.getString(7));
					//KeyNamePair pp = new KeyNamePair(rs.getInt(5), rs.getString(6));//--product id,name
					//line.add(pp);                                                //===========line[product key pair]
					//line.add(rs.getString(8));                //=================line[attrib set from]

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


	/**
	 * 	Add ProductLine to this.
	 * 	Calls addProductLines if added product 
	 * 	@param Vector ProductLine
	 * 	
	 */
	private void addProductLine (Vector productLine)
	{
		String paymentId="";
		String docNo="";
		String bpName="";
		String bankAccount="";
		String bankAccount_id_str="";
		String payamt="";
		String isAllocated="";
		
		paymentId=(String)productLine.get(1);
		docNo=(String)productLine.get(2);
		bpName=(String)productLine.get(3);
		bankAccount=(String)productLine.get(4);
		bankAccount_id_str=(String)productLine.get(5);
		int bankAccount_id=Integer.parseInt(bankAccount_id_str);
		payamt=(String)productLine.get(6);
		isAllocated=(String)productLine.get(7);
		
		
		addDisplay (paymentId,docNo,bpName,bankAccount,bankAccount_id,payamt,isAllocated);
	}	//	addProductLine

	/**
	 * 	Add Line to Display
	 */

	private void addDisplay (String paymentId,String docNo,String bpName,String bankAccount,int bankAccount_id,String payamt,String isAllocated)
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
		Label label = new Label(docNo);
		productRow.appendCellChild(label,1);
		
		Label bpNameLabel = new Label(bpName);
		productRow.appendCellChild(bpNameLabel,2);
		
		Label payamtLabel = new Label(payamt);
		productRow.appendCellChild(payamtLabel,2);

		String bankAccName="NoBank";
		Listbox bankAccField = new Listbox();
		bankAccField.setRows(1);
		bankAccField.setMold("select");
		bankAccField.setName("selectionCharge");
		
		for (int i = 0; i < bankAccKeyNamePair.length; i++)
		{
			
			bankAccField.appendItem(bankAccKeyNamePair[i].getName(), bankAccKeyNamePair[i]);
			String a=""+bankAccKeyNamePair[i].getID();
			if(a.equals(""+bankAccount_id))
			{
				bankAccName=bankAccKeyNamePair[i].getName();
			}
		}
		
		//Label label1 = new Label(chargeName);
		Label label1 = new Label(bankAccount);
		
		productRow.appendCellChild(label1,3);
		productRow.appendCellChild(bankAccField,4);
		m_bankAccList.add(bankAccField);
		m_objlineidList.add(paymentId);
		m_isAllocatedList.add(isAllocated);//24 july 11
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
						bankAccKeyNamePair = getBankAccounts(""); //17 June 09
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
				
				String productName="";
				String productValue="";
				MProduct product1=null; 
				String givenMovementList_msg="<b><font size=1>Confirm Change Bank.</font></b>";
				givenMovementList_msg=givenMovementList_msg+"<br>" +
				"<table border='1'>" +
					"<tr>" +
					    //"<td BGCOLOR='#C0C0C0'><font size=1>Product</font></td>"+
						"<td BGCOLOR='#33FFCC'><font size=1>ChangeBankAcc</font></td>" +
					"</tr>";
			
				//validations
				boolean isAtLeastOneSelected=false;
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						isAtLeastOneSelected=true;

						Listbox bankAccField = (Listbox)m_bankAccList.get(i);
						Object bankAccFieldvalue =null;
						ListItem listitem = bankAccField.getSelectedItem();
						KeyNamePair bankAccFieldKeyNamePair = null;
						int C_BankAccount_ID=0;
						if (listitem != null)
						{
							bankAccFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							bankAccFieldvalue= bankAccFieldKeyNamePair.getKey();
						}
						if(bankAccFieldvalue!=null)
						{
							C_BankAccount_ID = Integer.valueOf( bankAccFieldvalue+"").intValue();
						}
						
						if(C_BankAccount_ID <= 0)//less than or equl
						{
							FDialog.error(m_WindowNo, form, "FillMandatory", "select Bank Account to change");
							isEntered=false;// 29 July 09
							return;
						}
						if(productName ==null || productName.equals("null"))
						{
							productName="No Product";
						}

						//24 july 11
						String isAllocated = (String)m_isAllocatedList.get(i);
						if(isAllocated !=null && isAllocated.equals("Y"))
						{
							MBankAccount mBankAccount= new MBankAccount(Env.getCtx(), C_BankAccount_ID, null);
							MPayment mPayment=new MPayment(Env.getCtx(), m_object_id, null);
							if(mPayment.getAD_Org_ID() != mBankAccount.getAD_Org_ID())
							{
								FDialog.error(m_WindowNo, form, "Error", "Payment is Allocated.Payment organization and Bank organization can not be different.");
								isEntered=false;// 29 July 09
								return;
							}
						}
						
						givenMovementList_msg=givenMovementList_msg+"" +
								"<tr>" 
									//"<td><font size=-2>"+productName+"["+productValue+"]"+"</font></td>" 
								;
									givenMovementList_msg=givenMovementList_msg+"<td><font size=-2>"+bankAccFieldKeyNamePair.getName()+"</font></td>" +
								    "</tr>"; 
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
	}	
	
	
	private void save1() throws Exception
	{
		MPayment mPayment=null;
		
		try
		{
			trx=null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.getConnection().setAutoCommit(false);
	      	trx.start();
			String description = "";
			if(trx.isActive())
			{
				set_TrxName1(trx.getTrxName());	
				//start saving
				//	for all product lines
				for (int i = 0; i < m_selectionList.size(); i++)
				{
					if (isSelectionSelected(m_selectionList.get(i)))
					{
						String  m_lineid_str= (String)m_objlineidList.get(i);
						int m_lineid=Integer.parseInt(m_lineid_str);
						Listbox bankAccField = (Listbox)m_bankAccList.get(i);
						
						String  isAllocated= (String)m_isAllocatedList.get(i);
						
						Object bankAccFieldvalue =null;
						ListItem listitem = bankAccField.getSelectedItem();
						KeyNamePair chargeFieldKeyNamePair = null;
						int C_BankAccount_ID=0;
						int ad_org_id=0;
						if (listitem != null)
						{
							chargeFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							bankAccFieldvalue= chargeFieldKeyNamePair.getKey();
						}
						if(bankAccFieldvalue!=null)
						{
							C_BankAccount_ID = Integer.valueOf( bankAccFieldvalue+"").intValue();
							MBankAccount mBankAccount= new MBankAccount(Env.getCtx(), C_BankAccount_ID, get_TrxName1());
							ad_org_id=mBankAccount.getAD_Org_ID();//24 july 11
						}
						//update charge
						mPayment=new MPayment(Env.getCtx(), m_object_id, get_TrxName1());
						mPayment.setC_BankAccount_ID(C_BankAccount_ID);
						if(ad_org_id !=0) //24 july 11
							mPayment.setAD_Org_ID(ad_org_id);
						boolean isSaveLine=mPayment.save();
						if(!isSaveLine)
						{
							System.out.println("not saved");
						}
					}	//	line selected
				}	//	for all lines
				//start processes
				trx.commit(true); // 24 July 11 changed for locking in database
//				SELECT * from pg_locks where granted = 'f';
//				SELECT * from pg_locks where granted = 't';
//				select
//				pg_stat_activity.datname,pg_class.relname,--pg_locks.transaction, 
//				pg_locks.mode, pg_locks.granted,pg_stat_activity.usename,substr(pg_stat_activity.current_query,1,30), 
//				pg_stat_activity.query_start, age(now(),pg_stat_activity.query_start) as "age", pg_stat_activity.procpid 
//				from pg_stat_activity,pg_locks 
//				left outer join pg_class on (pg_locks.relation = pg_class.oid)  
//				where pg_locks.pid=pg_stat_activity.procpid 
//				AND pg_locks.granted = 't'
//				order by query_start;
				
				Doc_Payment doc = this.getPaymentDoc(mPayment);
				boolean force=true;
				boolean repost=true;
				String postStr=doc.post(force, repost);
				if(!mPayment.save())
				{
					info=info+"Error :Document Not Reposted";
				}
				else
				{
					info=info+"<br><font size=4>Document ID["+m_object_id+"] Reposted.</font>";
				}
				 trx.commit(true);
				}
			}catch(Exception e)
			{
				System.out.println(":========Transaction rollbacking start=============");
				System.out.println("Document process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage()+"\nStackTrace:"+e.getStackTrace());
				info="<font color=red>Error: Document not posted .Please try again.</font>";
				System.out.println("Excep"+e.getMessage());
				info=info+ "Excep:"+e.getMessage();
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
				set_TrxName1(null);
			     if(trx != null)
			     {
		        	trx.close();
		     		trx = null;
			     }
			     mPayment = null;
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
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	
	public void set_TrxName1 (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName1()
	{
		return m_trxName;
	}	//	getTrx

	private Doc_Payment getPaymentDoc(X_C_Payment payment)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		// Get Account Schemas to create MCostDetail
		MAcctSchema[] ass = MAcctSchema.getClientAcctSchema(ctx, AD_Client_ID);
		//Doc_Payment doc = (Doc_Payment) Doc.get(ass, X_C_Payment.Table_ID, payment.getC_Payment_ID(), false, payment.get_TrxName());
		Doc_Payment doc = (Doc_Payment) Doc.get(ass, X_C_Payment.Table_ID, payment.getC_Payment_ID(), false, get_TrxName1());
		//Doc_Payment doc = (Doc_Payment) Doc.get(ass, X_C_Payment.Table_ID, payment.getC_Payment_ID(), false, null);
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
