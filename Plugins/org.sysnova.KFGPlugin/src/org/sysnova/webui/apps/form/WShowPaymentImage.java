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

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.logging.Level;
import javax.imageio.ImageIO;
import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.compiere.util.Trx;
import org.zkoss.util.media.AMedia;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Iframe;
import org.zkoss.zul.Radio;

import org.adempiere.webui.apps.AEnv;

public class WShowPaymentImage extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WShowPaymentImage.class);
	

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	Iframe preview = new Iframe();
	Trx trx = null;
	Properties ctx = Env.getCtx();

	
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

	//=====Schedule Info========

	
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
	
	HashMap hm=new HashMap();
	int M_Product_ID=0;
	BigDecimal reqQty=Env.ZERO;
	int M_Warehouse_ID=0;
	int M_Locator_ID=0;
	int C_Order_ID=0;
	private int	m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	ArrayList prevAssetMap = new ArrayList();
	
	ArrayList assetDataList = new ArrayList();

	int C_OrderLine_ID=0;
	String prodOwner="";
	
	int M_PriceList_ID=0;
	int M_Product_Category_ID=0;
	int T_App_Payment_ID=0;
	byte[] binaryData=null;

	/////////////////////////////////////////////////////////////
	
	public WShowPaymentImage()
	{
	}

	public WShowPaymentImage(int window_no,int tempPayment_ID, byte[] data)
	{
		m_WindowNo=window_no;
		T_App_Payment_ID=tempPayment_ID;
		binaryData=data;
		//prevlineMap=lMap;
		//invoiceList=invList;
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
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 createMainPanel();
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	

	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();
		
		Caption c1=new Caption("App Payment");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");
		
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

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

		Label TempOrdrLabel = new Label("APP Payment ID : "+T_App_Payment_ID);
	    row1.appendCellChild(TempOrdrLabel,1);
		TempOrdrLabel.setStyle("font-weight:bold");

		Label sizeLabel = new Label();
		//String mimeType = entry.getContentType();
		//byte[] data = app.getBinaryData();
		String unit = " KB";
	
		BigDecimal size = new BigDecimal(binaryData != null ? binaryData.length : 0);
		size = size.divide(new BigDecimal("1024"));
		if (size.compareTo(new BigDecimal("1024")) >= 0)
		{
			size = size.divide(new BigDecimal("1024"));
			unit = " MB";
		}
		size = size.setScale(2, RoundingMode.HALF_EVEN);
		sizeLabel.setText("Image Size : "+size.toPlainString() + unit);
		sizeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(sizeLabel,1);
		
		//MImage img= new MImage(Env.getCtx(), 1003073, unit);
		//data=img.getBinaryData();
		if(binaryData != null) {
			setAttribute(Window.MODE_KEY, Window.MODE_HIGHLIGHTED);
			this.appendChild(preview);
			AEnv.showWindow(this);
			//preview.setSrc(null);
			AMedia media = new AMedia("Image.JPEG", null,"image/jpeg", binaryData);
	
			preview.setContent(media);
			preview.setVisible(true);
			preview.invalidate();
			preview.setWidth("98%");
			preview.setHeight("80%");
		}
		
		if(binaryData != null)
		{
			BufferedImage imgg = null;
			try {
				ByteArrayInputStream ii=new ByteArrayInputStream(binaryData);
				imgg = ImageIO.read(ii);
			} catch (IOException e) {
			    e.printStackTrace();
			}
		}
		//drawPicture(img); 
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:92.5%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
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

}
