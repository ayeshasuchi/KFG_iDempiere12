/******************************************************************************
 * Copyright (C) 2008 Low Heng Sin  All Rights Reserved.                      *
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

package org.sysnova.webui.editor;



import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Vector;
import java.util.logging.Level;


import org.adempiere.webui.apps.AEnv;
import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WEditorPopupMenu;
import org.adempiere.webui.editor.WPAttributeEditor;
import org.adempiere.webui.event.ContextMenuEvent;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.compiere.model.GridTab;
import org.compiere.model.GridWindow;
import org.compiere.model.Lookup;
import org.compiere.util.CLogger;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Hbox;

//##################### Start: T20 ##################
// blocked for unused packages added from adempiere to idempiere
/*import org.compiere.grid.ed.VNumber;
 * 
import org.adempiere.webui.window.WPAttributeDialog;
import org.compiere.model.GridField;
import java.awt.Dimension;
import java.awt.GridLayout;
import org.compiere.model.GridWindowVO;
import org.adempiere.webui.event.ContextMenuListener;
import org.compiere.model.MAttributeSet;
import javax.swing.JPanel;
import org.compiere.model.MProduct;
import org.adempiere.webui.component.PAttributebox;
import org.compiere.swing.CLabel;*/
//##################### End: T20 ####################
/**
 * 
 * @author Muntasim
 *
 */
/**
 * 
 * @author Ayesha 
 * blocked window mode
 */
public class WViewExtraProductEditor extends Window implements EventListener, ValueChangeListener
{
	private static final String[] LISTENER_EVENTS = {Events.ON_CLICK, Events.ON_CHANGE};
	
	private static final CLogger log = CLogger.getCLogger(WViewExtraProductEditor.class);

	private int m_WindowNo;

	private Lookup m_mPAttribute;

	private int m_C_BPartner_ID;
	
	private WEditorPopupMenu	popupMenu;

	private Object m_value;

	private GridTab m_GridTab;
	
	private int						m_WindowNoParent;

	
	/**	No Instance Key					*/
	private static Integer		NO_INSTANCE = new Integer(0);
	
	///////////////////////////
	HashMap extraproduct_hm=new HashMap();
	String btnName="";
	int M_Locator_ID=0;

	
	private Panel southPanel = new Panel();
	private BorderLayout panelLayout = new BorderLayout();
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	Hbox boxProductQty1 = new Hbox();
	Label l=new Label();
	/**
	 *	Constructor
	 */
	public WViewExtraProductEditor(String title,int WindowNo,HashMap extraproductHashMap,String buttonName,int locatorId)
	{
		super();
		m_WindowNoParent = WindowNo;
		extraproduct_hm=extraproductHashMap;
		btnName=buttonName;
		M_Locator_ID=locatorId;
		try
		{
			dynInit();
			initComponents();
			createExtraProductPanel();
		}
		catch(Exception ex)
		{
			log.log(Level.SEVERE, "WPAttributeDialog" + ex);
			System.out.println("WPAttributeDialog" + ex);
		}
		
		AEnv.showWindow(this);
	}

	/** MWindow                 */
	private GridWindow m_mWindow = null;
	/** MTab pointer            */
	private GridTab m_mTab = null;

	/**
	 *  Dynamic Layout (Grid).
	 * 	Based on AD_Window: Material Transactions
	 */
	private void dynInit()
	{
	int AD_Window_ID = 0;		//	Hardcoded
	
	//============ Blocked by Shusmita on 22-08-2015 ================
	
	/*GridWindowVO wVO = AEnv.getMWindowVO (m_WindowNo, AD_Window_ID, 0);
	
	if (wVO == null)
		return;
	
	m_mWindow = new GridWindow (wVO);
	m_mTab = m_mWindow.getTab(0);
	m_mWindow.initTab(0);*/
	}
	
	
	private void initComponents() 
	{
		southPanel.appendChild(confirmPanel);
		confirmPanel.addActionListener(Events.ON_CLICK, this);
		this.appendChild(southPanel);
		this.setTitle("Add Extra product");
		this.setClosable(true);
		this.setBorder("normal");
		this.setWidth("400Px");
		//this.setAttribute("mode","modal"); //Ayesha blocked
			
	}
	
	private Groupbox xtaProdMainPanel = new Groupbox();
	private VerticalBox xtaProdSubPanel = new VerticalBox();
    /** Button to add extra product*/
    private Button addbtn = new Button("AddProduct");
    ArrayList extraProductList=new ArrayList();

	/**
	 * 	addXtraProductPanel
	 */
	public void createExtraProductPanel()
	{
		System.out.println("addXtraProductPanel---------------1");
		
		xtaProdMainPanel.getChildren().clear();
		xtaProdSubPanel.getChildren().clear();
		
		Caption caption = new Caption(Msg.translate(Env.getCtx(), "ExtraProduct"));
		xtaProdMainPanel.appendChild(caption);

		System.out.println("addXtraProductPanel---------------2");
		
		
		xtaProdMainPanel.setWidth("100%");
		
		xtaProdMainPanel.setTop("<b>ExtraProduct</b>");
		xtaProdMainPanel.appendChild(addbtn);
		addbtn.addEventListener(Events.ON_CLICK, this);
		getXtaProdSubPanel();
		xtaProdMainPanel.appendChild(xtaProdSubPanel);
		this.appendChild(xtaProdMainPanel);
		this.appendChild(confirmPanel);
		
		System.out.println("reloadXtraProduct---------------1");
		//reloadXtraProduct();
		System.out.println("reloadXtraProduct---------------2");
		
	}

	private void getXtaProdSubPanel ()
	{
		System.out.println("---WViewExtraProductEditor.-----------getXtaProdSubPanel---------btnName:::"+btnName);
		System.out.println("---WViewExtraProductEditor.-----------getXtaProdSubPanel---------extraproduct_hm:::"+extraproduct_hm);
		if(extraproduct_hm!=null && extraproduct_hm.containsKey(btnName))
		{
			System.out.println("---WViewExtraProductEditor.-----------getXtaProdSubPanel-----------containsKey(btnName)----------------");
			extraProductList=(ArrayList)extraproduct_hm.get(btnName);
			
			ArrayList list1=(ArrayList)extraproduct_hm.get("addButton-1");
			System.out.println("---VViewExtraProductDialog.-----addButton-1------list1"+list1);

			ArrayList list2=(ArrayList)extraproduct_hm.get("addButton-2");
			System.out.println("---VViewExtraProductDialog.-----addButton-2------list2"+list2);
			
		}
		else
		{
			System.out.println("---VViewExtraProductDialog.-----------getXtaProdSubPanel else---");
			ArrayList list1=(ArrayList)extraproduct_hm.get("addButton1");
			System.out.println("---VViewExtraProductDialog.---addButton1--------list1"+list1);
			
			list1=(ArrayList)extraproduct_hm.get("addButton-1");
			System.out.println("---VViewExtraProductDialog.-----addButton-1------list1"+list1);

		}
		
		
		System.out.println("Retriving all keys from the HashMap");

		Iterator iterator = extraproduct_hm.keySet().iterator();
		while( iterator. hasNext() )
		{
			System.out.println("iterator::"+ iterator.next() );
		}

		
		Panel extraProductPanel = new Panel();
		//extraProductPanel.setLayout(new GridLayout(0, 3));
		
		if(extraProductList !=null && extraProductList.size()>0)
		{	
			System.out.println("---WViewExtraProductEditor.-----------extraProductList="+extraProductList);
			for(int i=0;i<extraProductList.size();i++ )
			{
				System.out.println("---WViewExtraProductEditor.-----------i="+i);
				Vector v_m=(Vector)extraProductList.get(i);
				if(v_m !=null)
				{
					boxProductQty1 = new Hbox();
					boxProductQty1.setWidth("100%");
 					boxProductQty1.setStyle("border: 1px outset;");
					System.out.println("------actionOK------3--4---v_m:::"+v_m);
					String s="";
					for (int k=0;k<v_m.size();k++)
					{
						System.out.println("---------chk------------k="+k);
						if(k>2)
						{
							continue;
						}
						if(k==2)
						{
							System.out.println("---------chk1------------");
							Textbox extraproductQty2=(Textbox)v_m.get(k);
							System.out.println("---------chk2------------extraproductQty2.getValue()::"+extraproductQty2.getValue());
							System.out.println("---------chk3------------");
							boxProductQty1.appendChild(extraproductQty2);
							System.out.println("---------chk4------------");
						}
						else
						{
							System.out.println("---------chk5------------");
							s=(String)v_m.get(k);
							System.out.println("---------chk6------------s::"+s);
							l=new Label(s);
							System.out.println("---------chk7------------");
							boxProductQty1.appendChild(l);
							System.out.println("---------chk8------------");
						}
						extraProductPanel.appendChild(boxProductQty1);
					}//v_m.size() loop end
				}//v_m !=null
			}
		}
		xtaProdSubPanel.appendChild(extraProductPanel);
		System.out.println("----vprod dialog--------4---2--------");
//		Dimension size = this.getPreferredSize();
//		this.setSize(size);
//		xtaProdSubPanel.validate();
	}

	public void onMenu(ContextMenuEvent evt) {
		// TODO Auto-generated method stub
		
	}
	public void onEvent(Event e) throws Exception {
		// TODO Auto-generated method stub
		Object source = e.getTarget();
		if (source == addbtn)
		{
			System.out.println("addbtn-------------------------1");
			System.out.println("m_mWindow"+m_mWindow);
			WAddProductEditor wAddProductEditor=new WAddProductEditor(m_mWindow,m_WindowNo,"AddProduct",xtaProdSubPanel,extraProductList,extraproduct_hm,true,btnName,M_Locator_ID);
			System.out.println("addbtn-------------------------2");
			//addXtraProductPanel();
			createExtraProductPanel();
			System.out.println("addbtn-------------------------3");
		}

		if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
				dispose();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
	}
	public void valueChange(ValueChangeEvent evt) {
		// TODO Auto-generated method stub
		
	}
	
	/**************************************************************************
	 * 	clear XtaProdSubPanel
	 * 	Called when changing Product
	 */
	private void clearXtaProdSubPanel ()
	{
		//remove view
		xtaProdSubPanel.getChildren().clear();
		xtaProdSubPanel.invalidate();
		//remove elements of extraProductList 
		extraProductList.clear();
		//enableOK();
	}	//	clearXtaProdSubPanel
	
	/**
	 * 	Dispose
	 */
	
	public void dispose ()
	{
		this.detach();
	} // disp
}