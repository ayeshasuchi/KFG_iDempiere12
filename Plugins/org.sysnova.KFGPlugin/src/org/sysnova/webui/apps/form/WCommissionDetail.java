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
 * @work- This form to select product from attribute set instance wise  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 18 , 2022									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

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
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MBPartner;
import org.compiere.model.MDocType;
import org.compiere.model.MOrg;

import org.compiere.model.MPeriod;
import org.compiere.model.MPriceList;
import org.compiere.model.MProduct;
import org.compiere.model.MUOM;
import org.compiere.model.MWarehouse;
//import org.compiere.model.X_T_SalesOrder;
//import org.compiere.model.X_T_SalesOrderLine;
import org.compiere.model.X_T_FeedComProvision;
import org.compiere.model.X_T_FeedComProvisionLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;

public class WCommissionDetail extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WCommissionDetail.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	//Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WProductAttributeList";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	//Panel totalPanel = new Panel();
	
	Grid grpAssetPanelLayout = new Grid();
	private Groupbox grpAssetPanel = new Groupbox();		
	Panel assetPanel = new Panel();
	Rows assetRows = grpAssetPanelLayout.newRows();
	Row assetRow=null;
	Row assetColRow=null;
	
	private ArrayList assetList = new ArrayList();
	private ArrayList assetQtyList = new ArrayList();
	
	//=====Schedule Info========
	private Label orgLabel = new Label();
	private Label orgField = new Label();

	//private WEditor orgField;
	
	private Label periodLabel = new Label("Period");
	private Label periodField = new Label();
	
	private Label comTypeLabel = new Label("Commission Type");
	private Label comTypeField = new Label();
	
	private Label comPerLabel = new Label("Commission Percent");
	private Label comPerField = new Label();
	
	private Label comAmtLabel = new Label("Commission Amount");
	private Label comAmtField = new Label();
	
	private Label salesAmtLabel = new Label("Sales Amount");
	private Label salesAmtField = new Label();
	
	private Label salesQtyLabel = new Label("Sales Qty");
	private Label salesQtyField = new Label();
	
	private Label bpartnerLabel = new Label("Customer");
	private Label bpartnerField = new Label();
	
	int T_FeedCommission_ID=0;
	int C_Activity_ID = 0;
	
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	//Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.00");

	private int	m_WindowNo;

	BigDecimal totalComAmt=Env.ZERO;

	/////////////////////////////////////////////////////////////
	
	public WCommissionDetail()
	{
	}

	public WCommissionDetail(int window_no,int feedCommission_ID,int activity_ID)
	{
		m_WindowNo=window_no;
		T_FeedCommission_ID=feedCommission_ID;
		C_Activity_ID=activity_ID;
	
		initForm();
		this.setHeight("80%");
		this.setWidth("80%");

		AEnv.showWindow(this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 ArrayList detail_List=getFeedComProvisionLine();
			 for(int i=0;i<detail_List.size();i++){
				 int T_FeedComProvisionLine_ID = (Integer)detail_List.get(i);
				 
				 addOrderLineDetail(i+1,T_FeedComProvisionLine_ID);

			 }
			 comAmtField.setValue(""+totalComAmt.setScale(4,BigDecimal.ROUND_HALF_UP));

			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getFeedComProvisionLine(){
		ArrayList data1=new ArrayList();

		String sql = "SELECT T_FeedComProvisionLine_ID from T_FeedComProvisionLine "
				+ " where T_FeedComProvision_ID = "+T_FeedCommission_ID
				+ " and (coalesce(calculatedComAmt,0)  > 0  or  coalesce(CommissionAmt,0) > 0 )";//===Added by Shusmita on 2025-07-17
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {				
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		finally {
			try {
				if(rs != null) {
					rs.close();
					rs = null;
				}
				if(pstmt != null) {
					pstmt.close();
					pstmt = null;
				}								
			}
			catch (SQLException e)
			{
				System.out.println("exp::"+e.getMessage());
			}
		}
		
		
		return data1;
	}
	
	
	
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
		orgLabel.setValue("Sales Office"); //17 June 09


		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		
		X_T_FeedComProvision cm=new X_T_FeedComProvision(Env.getCtx(),T_FeedCommission_ID, null);
		MPeriod prd= new MPeriod(Env.getCtx(),cm.getC_Period_ID(),null);
		MBPartner bp= new MBPartner(Env.getCtx(),cm.getC_BPartner_ID(),null);

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		row1.appendCellChild(periodLabel,1);
		periodLabel.setStyle("font-weight:bold");
		row1.appendCellChild(periodField,2);
		periodField.setValue(""+prd.getName());	
		
		row1.appendCellChild(bpartnerLabel,2);
		bpartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpartnerField,4);
		bpartnerField.setValue(bp.getValue()+"-"+bp.getName());	
		
		row1.appendCellChild(comTypeLabel,2);
		comTypeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(comTypeField,3);
		comTypeField.setValue(cm.getcommisionType());	
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(salesQtyLabel,1);
		salesQtyLabel.setStyle("font-weight:bold");
		row1.appendCellChild(salesQtyField,2);
		salesQtyField.setValue(""+cm.getCurrentQty().setScale(4,BigDecimal.ROUND_HALF_UP));			
		
		row1.appendCellChild(salesAmtLabel,2);
		salesAmtLabel.setStyle("font-weight:bold");
		row1.appendCellChild(salesAmtField,2);
		salesAmtField.setValue(""+cm.getSalesVolume().setScale(4,BigDecimal.ROUND_HALF_UP));	
		
		row1.appendCellChild(comPerLabel,2);
		comPerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(comPerField,1);
		comPerField.setValue(""+cm.getcomPercent().setScale(4,BigDecimal.ROUND_HALF_UP));
				
		row1.appendCellChild(comAmtLabel,2);
		comAmtLabel.setStyle("font-weight:bold");
		row1.appendCellChild(comAmtField,2);
		if(cm.getprovision_type().contains("AnnualCommissionProvision"))
			comAmtField.setValue(""+cm.getcalculatedComAmt().setScale(4,BigDecimal.ROUND_HALF_UP));
		else
			comAmtField.setValue(""+cm.getCommissionAmt().setScale(4,BigDecimal.ROUND_HALF_UP));
		
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("App Order");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("App Order Line List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:65%;width:100%;top:25%;position:absolute;background-color:#F5FFFA"); //overflow:auto;
		this.appendChild(grptotalPanel);
		 
		confirmPanel.setStyle("height:30px; width:12.5%;top:92.5%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	public void addOrderLine(){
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
		
		grptotalPanel.getChildren().clear();
		
		Caption title2 = new Caption("Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendChild(t);

		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Org");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);	
		
		t=new Label("Activity");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);		
		
		t=new Label("Sales Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Sales Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Commission Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Adjusted");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
	}
	private void addOrderLineDetail (int sl,int T_FeedComProvisionLine_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");

		X_T_FeedComProvision fd=new X_T_FeedComProvision (Env.getCtx(),T_FeedCommission_ID,null);
		X_T_FeedComProvisionLine fcl= new X_T_FeedComProvisionLine(Env.getCtx(),T_FeedComProvisionLine_ID,null);
		MOrg org= new MOrg(Env.getCtx(),fcl.getAD_OrgTrx_ID(),null);
		MActivity act=new MActivity(Env.getCtx(),fcl.getC_Activity_ID(),null);
		
		String aa="";
		
		//C_Activity_ID
		
		Checkbox cb = new Checkbox();
		boolean selected = true;			
		cb.setSelected(false);
		cb.setEnabled(false);
		cb.addActionListener(this);
		m_selectionList.add(cb);
		productColRow.appendCellChild(cb,1);
		
		if(C_Activity_ID <= 0) {
			cb.setStyle("background-color: green");
			cb.setSelected(true);
		}
		
		if(fcl.getC_Activity_ID() == C_Activity_ID) {
			cb.setSelected(true);
			cb.setStyle("background-color: green");

		}

        Label lineLabel=new Label(""+sl);
        productColRow.appendCellChild(lineLabel,1);
      
        productColRow.appendCellChild(new Label(org.getName()),3);
        productColRow.appendCellChild(new Label(act.getName()),2);
        productColRow.appendCellChild(new Label(""+fcl.getQty().setScale(2,BigDecimal.ROUND_HALF_UP)),2);
        productColRow.appendCellChild(new Label(""+fcl.getAmount().setScale(2,BigDecimal.ROUND_HALF_UP)),2);
        if(fd.getprovision_type().contains("AnnualCommissionProvision"))
        	productColRow.appendCellChild(new Label(""+fcl.getcalculatedComAmt().setScale(2,BigDecimal.ROUND_HALF_UP)),2);
        else
        	productColRow.appendCellChild(new Label(""+fcl.getCommissionAmt().setScale(2,BigDecimal.ROUND_HALF_UP)),2);
        
        if(fcl.isPaid()) {
            productColRow.appendCellChild(new Label("Yes"),1);
        }
        else {
        	productColRow.appendCellChild(new Label("No"),1);
        }
        
        totalComAmt=totalComAmt.add(fcl.getcalculatedComAmt());

	}	//	addDisplay
	
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	HashMap lineMap=new HashMap();
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			dispose();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}
	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int c_Order_ID=0;
	String approved="";

	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
    ArrayList dataList=new ArrayList();

	
	private void cmd_selection (Object source)
	{
		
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
	}
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();		
		Object source =e.getSource();
		
		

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
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_SalesOrder))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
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
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	
}
